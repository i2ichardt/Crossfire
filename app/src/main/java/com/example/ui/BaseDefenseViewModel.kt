package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.basedefense.BaseDefenseEngine
import com.example.basedefense.BaseDefenseSnapshot
import com.example.basedefense.BaseDefenseSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.BaseDefenseMapId
import com.example.model.BaseDefensePaletteId
import com.example.model.BaseDefenseSettings
import com.example.model.BaseDefenseStats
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
import kotlin.math.roundToInt

class BaseDefenseViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<BaseDefenseSettings> =
    repo.baseDefenseSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BaseDefenseSettings(),
    )

  val stats: StateFlow<BaseDefenseStats> =
    repo.baseDefenseStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BaseDefenseStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _countdownText = MutableStateFlow("3")
  val countdownText: StateFlow<String> = _countdownText.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = BaseDefenseEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot())
  val snapshot: StateFlow<BaseDefenseSnapshot> = _snapshot.asStateFlow()

  private var countdownJob: Job? = null
  private val frameEvents = ArrayList<BaseDefenseSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.baseDefenseSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: BaseDefenseSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveBaseDefenseSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: BaseDefensePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveMap(mapId: BaseDefenseMapId) {
    updateSettings(settings.value.copy(mapId = mapId))
    _snapshot.value = engine.snapshot()
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveBaseDefenseSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(matchSettings: BaseDefenseSettings) {
    countdownJob?.cancel()
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(matchSettings)
    _snapshot.value = engine.snapshot()
    _screenState.value = MatchScreen.COUNTDOWN

    countdownJob =
      viewModelScope.launch {
        val steps = listOf("3", "2", "1", "DEFEND!")
        for (step in steps) {
          _countdownText.value = step
          soundEngine.playCountdownTone(isGo = step == "DEFEND!")
          delay(if (step == "DEFEND!") 450L else 650L)
          if (_screenState.value != MatchScreen.COUNTDOWN) return@launch
        }
        _screenState.value = MatchScreen.PLAYING
      }
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING || _screenState.value == MatchScreen.COUNTDOWN) {
      countdownJob?.cancel()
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
    _screenState.value = MatchScreen.LOBBY
  }

  fun onArenaTap(nx: Float, ny: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    frameEvents.clear()
    engine.handleTap(nx, ny, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clampedDelta = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clampedDelta
    val currentSettings = settings.value
    var matchEnded = false

    frameEvents.clear()
    while (accumulatorSec >= BaseDefenseEngine.FIXED_DT) {
      if (engine.step(frameEvents)) {
        matchEnded = true
        break
      }
      accumulatorSec -= BaseDefenseEngine.FIXED_DT
    }

    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot()

    if (matchEnded) {
      val m = engine.metrics
      val winnerIsP1 = if (m.p1Hp != m.p2Hp) m.p1Hp > m.p2Hp else m.p1Kills >= m.p2Kills
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordBaseDefenseResult(
          winnerIsP1 = winnerIsP1,
          gameMode = currentSettings.gameMode,
          survivalSec = m.elapsedSec.roundToInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<BaseDefenseSoundEvent>) {
    for (ev in events) {
      when (ev) {
        BaseDefenseSoundEvent.EnemyKilled -> {
          soundEngine.playLaserZap()
          hapticEngine.tickShot()
        }
        BaseDefenseSoundEvent.ArmorHit -> {
          soundEngine.playArmorHit()
          hapticEngine.tickShot()
        }
        BaseDefenseSoundEvent.BaseHit -> {
          soundEngine.playBaseHit()
          hapticEngine.heavyImpact()
        }
        BaseDefenseSoundEvent.WaveUp -> {
          soundEngine.playWaveUp()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
