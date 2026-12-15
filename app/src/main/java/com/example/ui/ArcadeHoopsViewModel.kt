package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.hoops.ArcadeHoopsEngine
import com.example.hoops.ArcadeHoopsSnapshot
import com.example.hoops.HoopsSoundEvent
import com.example.model.ArcadeHoopsSettings
import com.example.model.ArcadeHoopsStats
import com.example.model.GameMode
import com.example.model.HoopsPaletteId
import com.example.model.HoopsSpeedTier
import com.example.model.HoopsTimerOption
import com.example.model.HoopsVariant
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class ArcadeHoopsViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<ArcadeHoopsSettings> =
    repo.arcadeHoopsSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ArcadeHoopsSettings(),
    )

  val stats: StateFlow<ArcadeHoopsStats> =
    repo.arcadeHoopsStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ArcadeHoopsStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = ArcadeHoopsEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<ArcadeHoopsSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<HoopsSoundEvent>(10)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.arcadeHoopsSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: ArcadeHoopsSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveArcadeHoopsSettings(newSettings) }
  }

  fun updateLiveVariant(variant: HoopsVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveSpeed(speed: HoopsSpeedTier) {
    val updated = settings.value.copy(speedTier = speed)
    updateSettings(updated)
  }

  fun updateLiveTimer(timer: HoopsTimerOption) {
    val updated = settings.value.copy(timerOption = timer)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLivePalette(pal: HoopsPaletteId) {
    updateSettings(settings.value.copy(paletteId = pal))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveArcadeHoopsSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: ArcadeHoopsSettings) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(s)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING) _screenState.value = MatchScreen.PAUSED
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) _screenState.value = MatchScreen.PLAYING
  }

  fun returnToLobby() {
    _screenState.value = MatchScreen.LOBBY
  }

  fun onLaunchBall(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<HoopsSoundEvent>()
    if (engine.launchBall(isP1, ev)) {
      dispatchEvents(ev)
    }
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= ArcadeHoopsEngine.FIXED_DT) {
      if (engine.step(ArcadeHoopsEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= ArcadeHoopsEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val finished = snap.winnerIsP1 != null || snap.isTie
    if (finished && _screenState.value == MatchScreen.PLAYING) {
      if (snap.winnerIsP1 != null) {
        soundEngine.playGoalFanfare(byP1 = snap.winnerIsP1)
        hapticEngine.goalCelebration()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordArcadeHoopsResult(
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = max(snap.p1.score, snap.p2.score),
          swishesInMatch = snap.p1.swishes + snap.p2.swishes,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<HoopsSoundEvent>) {
    for (ev in events) {
      when (ev) {
        HoopsSoundEvent.LAUNCH -> {
          soundEngine.playHoopsLaunch()
          hapticEngine.tickBearingClack()
        }
        HoopsSoundEvent.SWISH -> {
          soundEngine.playHoopsSwish()
          hapticEngine.heavyImpact()
        }
        HoopsSoundEvent.BASKET_BANK -> {
          soundEngine.playSkeeballScore(40)
          hapticEngine.paddleBounce(0.55f)
        }
        HoopsSoundEvent.RIM_CLANK -> {
          soundEngine.playHoopsRimClank()
          hapticEngine.paddleBounce(0.35f)
        }
        HoopsSoundEvent.BACKBOARD_THUD -> {
          soundEngine.playChessMove()
        }
        HoopsSoundEvent.BUZZER -> {
          soundEngine.playGateBad()
          hapticEngine.heavyImpact()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
