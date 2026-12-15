package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.lawnmower.LawnMowerEngine
import com.example.lawnmower.LawnMowerSnapshot
import com.example.lawnmower.LawnMowerSoundEvent
import com.example.model.GameMode
import com.example.model.LawnMowerPaletteId
import com.example.model.LawnMowerSettings
import com.example.model.LawnMowerStats
import com.example.model.LawnMowerVariant
import com.example.model.LawnYardLayout
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LawnMowerViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<LawnMowerSettings> =
    repo.lawnMowerSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = LawnMowerSettings(),
    )

  val stats: StateFlow<LawnMowerStats> =
    repo.lawnMowerStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = LawnMowerStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = LawnMowerEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<LawnMowerSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<LawnMowerSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.lawnMowerSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: LawnMowerSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveLawnMowerSettings(newSettings) }
  }

  fun updateLiveVariant(variant: LawnMowerVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveLayout(layout: LawnYardLayout) {
    val updated = settings.value.copy(layout = layout)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLivePalette(paletteId: LawnMowerPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveLawnMowerSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: LawnMowerSettings) {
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

  fun onMoveInput(isP1: Boolean, dx: Float, dy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setMoveInput(isP1, dx, dy)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= LawnMowerEngine.FIXED_DT) {
      if (engine.step(LawnMowerEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= LawnMowerEngine.FIXED_DT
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
        repo.recordLawnMowerResult(
          isCoop = snap.isCoop,
          coopVictory = snap.coopVictory == true,
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          coveragePct = snap.totalMowedPct,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<LawnMowerSoundEvent>) {
    for (ev in events) {
      when (ev) {
        LawnMowerSoundEvent.MOW_SWATH -> soundEngine.playMowerTrim()
        LawnMowerSoundEvent.TURBO_PICKUP -> {
          soundEngine.playGateGood()
          hapticEngine.heavyImpact()
        }
        LawnMowerSoundEvent.OBSTACLE_BUMP -> {
          soundEngine.playGolfBank()
          hapticEngine.paddleBounce(0.35f)
        }
        LawnMowerSoundEvent.COOP_CLEAR -> {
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
