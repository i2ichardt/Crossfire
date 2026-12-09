package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.combat.CombatCpuAi
import com.example.combat.CombatEngine
import com.example.combat.CombatSnapshot
import com.example.combat.CombatSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.CombatMapId
import com.example.model.CombatPaletteId
import com.example.model.CombatSettings
import com.example.model.CombatStats
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CombatViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<CombatSettings> =
    repo.combatSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CombatSettings(),
    )

  val stats: StateFlow<CombatStats> =
    repo.combatStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CombatStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _countdownText = MutableStateFlow("3")
  val countdownText: StateFlow<String> = _countdownText.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val combatEngine = CombatEngine()
  val cpuAi = CombatCpuAi()

  private val _combatSnapshot = MutableStateFlow(combatEngine.snapshot())
  val combatSnapshot: StateFlow<CombatSnapshot> = _combatSnapshot.asStateFlow()

  private var countdownJob: Job? = null
  private val frameEvents = ArrayList<CombatSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.combatSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        combatEngine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: CombatSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    combatEngine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveCombatSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: CombatPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveMap(mapId: CombatMapId) {
    updateSettings(settings.value.copy(mapId = mapId))
    _combatSnapshot.value = combatEngine.snapshot(cpuAi.statusLabel)
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveCombatSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(matchSettings: CombatSettings) {
    countdownJob?.cancel()
    accumulatorSec = 0f
    soundEngine.start()
    combatEngine.resetMatch(matchSettings)
    cpuAi.reset()
    _combatSnapshot.value = combatEngine.snapshot("READY")
    _screenState.value = MatchScreen.COUNTDOWN

    countdownJob =
      viewModelScope.launch {
        val steps = listOf("3", "2", "1", "FIGHT!")
        for (step in steps) {
          _countdownText.value = step
          soundEngine.playCountdownTone(isGo = step == "FIGHT!")
          delay(if (step == "FIGHT!") 450L else 680L)
          if (_screenState.value != MatchScreen.COUNTDOWN) return@launch
        }
        _screenState.value = MatchScreen.PLAYING
      }
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING || _screenState.value == MatchScreen.COUNTDOWN) {
      countdownJob?.cancel()
      combatEngine.p1FireHeld = false
      combatEngine.p2FireHeld = false
      combatEngine.setStickInput(isP1 = true, localX = 0f, localY = 0f, mag = 0f)
      combatEngine.setStickInput(isP1 = false, localX = 0f, localY = 0f, mag = 0f)
      _screenState.value = MatchScreen.PAUSED
    }
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    countdownJob?.cancel()
    combatEngine.p1FireHeld = false
    combatEngine.p2FireHeld = false
    combatEngine.setStickInput(isP1 = true, localX = 0f, localY = 0f, mag = 0f)
    combatEngine.setStickInput(isP1 = false, localX = 0f, localY = 0f, mag = 0f)
    _screenState.value = MatchScreen.LOBBY
  }

  fun onP1Stick(localX: Float, localY: Float, mag: Float) {
    combatEngine.setStickInput(isP1 = true, localX = localX, localY = localY, mag = mag)
  }

  fun onP1FireDown() {
    if (_screenState.value != MatchScreen.PLAYING) return
    combatEngine.p1FireHeld = true
    frameEvents.clear()
    if (combatEngine.tryFire(isP1 = true, events = frameEvents)) {
      dispatchEvents(frameEvents)
    }
  }

  fun onP1FireUp() {
    combatEngine.p1FireHeld = false
  }

  fun onP2Stick(localX: Float, localY: Float, mag: Float) {
    if (settings.value.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      combatEngine.setStickInput(isP1 = false, localX = localX, localY = localY, mag = mag)
    }
  }

  fun onP2FireDown() {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    combatEngine.p2FireHeld = true
    frameEvents.clear()
    if (combatEngine.tryFire(isP1 = false, events = frameEvents)) {
      dispatchEvents(frameEvents)
    }
  }

  fun onP2FireUp() {
    combatEngine.p2FireHeld = false
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clampedDelta = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clampedDelta
    val currentSettings = settings.value
    var matchEnded = false

    frameEvents.clear()
    while (accumulatorSec >= CombatEngine.FIXED_DT) {
      if (currentSettings.gameMode == GameMode.ONE_PLAYER_CPU) {
        cpuAi.update(
          engine = combatEngine,
          difficulty = currentSettings.cpuDifficulty,
          ricochetEnabled = currentSettings.ricochetEnabled,
          dt = CombatEngine.FIXED_DT,
          events = frameEvents,
        )
      }
      if (combatEngine.step(frameEvents)) {
        matchEnded = true
      }
      accumulatorSec -= CombatEngine.FIXED_DT
    }

    dispatchEvents(frameEvents)
    _combatSnapshot.value = combatEngine.snapshot(cpuAi.statusLabel)

    if (matchEnded) {
      combatEngine.p1FireHeld = false
      combatEngine.p2FireHeld = false
      _screenState.value = MatchScreen.VICTORY
      val m = combatEngine.metrics
      val winnerIsP1 = m.p1Score >= m.p2Score
      viewModelScope.launch {
        repo.recordCombatResult(
          winnerIsP1 = winnerIsP1,
          gameMode = currentSettings.gameMode,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<CombatSoundEvent>) {
    for (ev in events) {
      when (ev) {
        CombatSoundEvent.TankFire -> {
          soundEngine.playTankFire()
          hapticEngine.tickShot()
        }
        CombatSoundEvent.ShellRicochet -> {
          soundEngine.playTankRicochet()
        }
        CombatSoundEvent.TankExplosion -> {
          soundEngine.playTankExplosion()
          hapticEngine.goalCelebration()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
