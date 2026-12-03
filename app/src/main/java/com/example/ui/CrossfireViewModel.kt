package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.engine.ArenaSnapshot
import com.example.engine.CpuAiController
import com.example.engine.PhysicsEngine
import com.example.engine.PhysicsSoundEvent
import com.example.model.ArenaTheme
import com.example.model.GameMode
import com.example.model.LifetimeStats
import com.example.model.MatchScreen
import com.example.model.MatchSettings
import com.example.model.PlayfieldId
import com.example.ui.textures.PlayfieldTextureCache
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CrossfireViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<MatchSettings> =
    repo.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MatchSettings(),
    )

  val stats: StateFlow<LifetimeStats> =
    repo.statsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = LifetimeStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _countdownText = MutableStateFlow("3")
  val countdownText: StateFlow<String> = _countdownText.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private val _textures = MutableStateFlow<Map<PlayfieldId, ImageBitmap>>(emptyMap())
  val textures: StateFlow<Map<PlayfieldId, ImageBitmap>> = _textures.asStateFlow()

  val physicsEngine = PhysicsEngine()
  val cpuAi = CpuAiController()

  private val _arenaSnapshot = MutableStateFlow(physicsEngine.snapshot())
  val arenaSnapshot: StateFlow<ArenaSnapshot> = _arenaSnapshot.asStateFlow()

  private var countdownJob: Job? = null
  private val frameEvents = ArrayList<PhysicsSoundEvent>(16)

  init {
    viewModelScope.launch {
      _textures.value = PlayfieldTextureCache.getOrGenerateAll()
    }
    viewModelScope.launch {
      repo.settingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        physicsEngine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: MatchSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    physicsEngine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSettings(newSettings) }
  }

  fun updateLiveTheme(theme: ArenaTheme) {
    updateSettings(settings.value.copy(arenaTheme = theme))
  }

  fun updateLivePlayfield(playfieldId: PlayfieldId) {
    updateSettings(settings.value.copy(playfield = playfieldId))
    _arenaSnapshot.value = physicsEngine.snapshot(cpuAi.statusLabel)
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(matchSettings: MatchSettings) {
    countdownJob?.cancel()
    soundEngine.start()
    physicsEngine.resetMatch(matchSettings)
    cpuAi.reset()
    _arenaSnapshot.value = physicsEngine.snapshot("READY")
    _screenState.value = MatchScreen.COUNTDOWN

    countdownJob =
      viewModelScope.launch {
        val steps = listOf("3", "2", "1", "FIRE!")
        for (step in steps) {
          _countdownText.value = step
          soundEngine.playCountdownTone(isGo = step == "FIRE!")
          delay(if (step == "FIRE!") 450L else 700L)
          if (_screenState.value != MatchScreen.COUNTDOWN) return@launch
        }
        _screenState.value = MatchScreen.PLAYING
      }
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING || _screenState.value == MatchScreen.COUNTDOWN) {
      countdownJob?.cancel()
      physicsEngine.p1FireHeld = false
      physicsEngine.p2FireHeld = false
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
    physicsEngine.p1FireHeld = false
    physicsEngine.p2FireHeld = false
    _screenState.value = MatchScreen.LOBBY
  }

  fun onP1Aim(angleDeg: Float) {
    physicsEngine.setP1TargetAngle(angleDeg)
  }

  fun onP1FireDown() {
    if (_screenState.value != MatchScreen.PLAYING) return
    physicsEngine.p1FireHeld = true
    frameEvents.clear()
    if (physicsEngine.tryFire(isP1 = true, events = frameEvents)) {
      dispatchEvents(frameEvents)
    }
  }

  fun onP1FireUp() {
    physicsEngine.p1FireHeld = false
  }

  fun onP2Aim(angleDeg: Float) {
    if (settings.value.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      physicsEngine.setP2TargetAngle(angleDeg)
    }
  }

  fun onP2FireDown() {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    physicsEngine.p2FireHeld = true
    frameEvents.clear()
    if (physicsEngine.tryFire(isP1 = false, events = frameEvents)) {
      dispatchEvents(frameEvents)
    }
  }

  fun onP2FireUp() {
    physicsEngine.p2FireHeld = false
  }

  private var accumulatorSec = 0f

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clampedDelta = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clampedDelta
    val currentSettings = settings.value
    var matchEnded = false

    frameEvents.clear()
    while (accumulatorSec >= PhysicsEngine.FIXED_DT) {
      if (currentSettings.gameMode == GameMode.ONE_PLAYER_CPU) {
        cpuAi.update(
          engine = physicsEngine,
          difficulty = currentSettings.cpuDifficulty,
          dt = PhysicsEngine.FIXED_DT,
          events = frameEvents,
        )
      }
      if (physicsEngine.step(frameEvents)) {
        matchEnded = true
      }
      accumulatorSec -= PhysicsEngine.FIXED_DT
    }

    dispatchEvents(frameEvents)
    _arenaSnapshot.value = physicsEngine.snapshot(cpuAi.statusLabel)

    if (matchEnded) {
      physicsEngine.p1FireHeld = false
      physicsEngine.p2FireHeld = false
      _screenState.value = MatchScreen.VICTORY
      val m = physicsEngine.metrics
      val winnerIsP1 = m.p1Score >= m.p2Score
      viewModelScope.launch {
        repo.recordMatchResult(
          winnerIsP1 = winnerIsP1,
          gameMode = currentSettings.gameMode,
          totalGoalsInMatch = m.p1Score + m.p2Score,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<PhysicsSoundEvent>) {
    var clackPlayed = false
    for (ev in events) {
      when (ev) {
        is PhysicsSoundEvent.ShotFired -> {
          soundEngine.playShot(ev.isP1)
          hapticEngine.tickShot()
        }
        is PhysicsSoundEvent.BearingClack -> {
          if (!clackPlayed) {
            soundEngine.playBearingClack(ev.intensity)
            clackPlayed = true
          }
        }
        is PhysicsSoundEvent.PuckClang -> {
          soundEngine.playPuckClang(ev.isStar, ev.intensity)
          if (ev.intensity > 0.45f) hapticEngine.heavyImpact()
        }
        is PhysicsSoundEvent.BumperKick -> {
          soundEngine.playBumperKick(ev.intensity)
          hapticEngine.heavyImpact()
        }
        is PhysicsSoundEvent.GutterReload -> {
          soundEngine.playGutterReload()
        }
        is PhysicsSoundEvent.GoalScored -> {
          soundEngine.playGoalFanfare(ev.byP1)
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
