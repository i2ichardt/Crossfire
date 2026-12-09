package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.holdsteady.HoldSteadyEngine
import com.example.holdsteady.HoldSteadyMetrics
import com.example.holdsteady.HoldSteadySoundEvent
import com.example.model.GameMode
import com.example.model.HoldSteadyPaletteId
import com.example.model.HoldSteadySettings
import com.example.model.HoldSteadyStats
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class HoldSteadyViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<HoldSteadySettings> =
    repo.holdSteadySettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = HoldSteadySettings(),
    )

  val stats: StateFlow<HoldSteadyStats> =
    repo.holdSteadyStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = HoldSteadyStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = HoldSteadyEngine()

  private val _metrics = MutableStateFlow(engine.metrics)
  val metrics: StateFlow<HoldSteadyMetrics> = _metrics.asStateFlow()

  private val frameEvents = ArrayList<HoldSteadySoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.holdSteadySettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: HoldSteadySettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveHoldSteadySettings(newSettings) }
  }

  fun updateLivePalette(paletteId: HoldSteadyPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveHoldSteadySettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(matchSettings: HoldSteadySettings) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(matchSettings)
    _metrics.value = engine.metrics
    _screenState.value = MatchScreen.PLAYING
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING) {
      _screenState.value = MatchScreen.PAUSED
    }
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    _screenState.value = MatchScreen.LOBBY
  }

  fun onP1Touch(holding: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    frameEvents.clear()
    engine.setPlayerTouch(isP1 = true, holding = holding, normX = normX, normY = normY, events = frameEvents)
    dispatchEvents(frameEvents)
    _metrics.value = engine.metrics
  }

  fun onP2Touch(holding: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.setPlayerTouch(isP1 = false, holding = holding, normX = normX, normY = normY, events = frameEvents)
    dispatchEvents(frameEvents)
    _metrics.value = engine.metrics
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    val currentSettings = settings.value
    var matchEnded = false

    frameEvents.clear()
    while (accumulatorSec >= HoldSteadyEngine.FIXED_DT) {
      if (engine.step(HoldSteadyEngine.FIXED_DT, frameEvents)) {
        matchEnded = true
        break
      }
      accumulatorSec -= HoldSteadyEngine.FIXED_DT
    }

    dispatchEvents(frameEvents)
    _metrics.value = engine.metrics

    if (matchEnded) {
      val m = engine.metrics
      val winnerIsP1 = m.p1Score >= m.p2Score
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordHoldSteadyResult(
          winnerIsP1 = winnerIsP1,
          gameMode = currentSettings.gameMode,
          longestHoldSec = m.longestHoldSec.roundToInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<HoldSteadySoundEvent>) {
    for (ev in events) {
      when (ev) {
        HoldSteadySoundEvent.PlayerLocked -> {
          soundEngine.playHoldLockBeep()
          hapticEngine.tickShot()
        }
        is HoldSteadySoundEvent.Heartbeat -> {
          soundEngine.playHeartbeatPulse(ev.intensity)
        }
        HoldSteadySoundEvent.ReleaseBuzzer -> {
          soundEngine.playReleaseBuzzer()
          hapticEngine.heavyImpact()
        }
        HoldSteadySoundEvent.RoundVictory -> {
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
