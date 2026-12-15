package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.flappy.FlappyEngine
import com.example.flappy.FlappySnapshot
import com.example.flappy.FlappySoundEvent
import com.example.model.FlappyCoopGoal
import com.example.model.FlappyPaletteId
import com.example.model.FlappySettings
import com.example.model.FlappySpeedTier
import com.example.model.FlappyStats
import com.example.model.FlappyVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class FlappyViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FlappySettings> =
    repo.flappySettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FlappySettings(),
    )

  val stats: StateFlow<FlappyStats> =
    repo.flappyStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FlappyStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FlappyEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FlappySnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<FlappySoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.flappySettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FlappySettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFlappySettings(newSettings) }
  }

  fun updateLiveVariant(variant: FlappyVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveSpeed(speed: FlappySpeedTier) {
    val updated = settings.value.copy(speedTier = speed)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveCoopGoal(goal: FlappyCoopGoal) {
    val updated = settings.value.copy(coopGoal = goal)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLivePalette(pal: FlappyPaletteId) {
    updateSettings(settings.value.copy(paletteId = pal))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveFlappySettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FlappySettings) {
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

  fun onFlap(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<FlappySoundEvent>()
    engine.flap(isP1, ev)
    dispatchEvents(ev)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FlappyEngine.FIXED_DT) {
      if (engine.step(FlappyEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FlappyEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val finished = snap.winnerIsP1 != null || snap.matchEndedTie || snap.coopVictory != null
    if (finished && _screenState.value == MatchScreen.PLAYING) {
      if (snap.coopVictory == true || snap.winnerIsP1 != null) {
        soundEngine.playGoalFanfare(byP1 = snap.winnerIsP1 ?: true)
        hapticEngine.goalCelebration()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordFlappyResult(
          isCoop = snap.isCoop,
          coopVictory = snap.coopVictory == true,
          coopGatesCleared = snap.coopGatesCleared,
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = max(snap.p1.score, snap.p2.score),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<FlappySoundEvent>) {
    for (ev in events) {
      when (ev) {
        FlappySoundEvent.FLAP -> {
          soundEngine.playFlappyWing()
          hapticEngine.tickBearingClack()
        }
        FlappySoundEvent.GATE_CLEAR -> {
          soundEngine.playGateGood()
          hapticEngine.paddleBounce(0.32f)
        }
        FlappySoundEvent.BIRD_CRASH -> {
          soundEngine.playRopeTrip()
          hapticEngine.heavyImpact()
        }
        FlappySoundEvent.COOP_VICTORY -> {
          soundEngine.playGoalFanfare(byP1 = true)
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
