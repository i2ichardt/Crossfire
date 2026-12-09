package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.frogger.FroggerEngine
import com.example.frogger.FroggerSnapshot
import com.example.frogger.FroggerSoundEvent
import com.example.model.FroggerPaletteId
import com.example.model.FroggerSettings
import com.example.model.FroggerStats
import com.example.model.FroggerVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FroggerViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FroggerSettings> =
    repo.froggerSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FroggerSettings(),
    )

  val stats: StateFlow<FroggerStats> =
    repo.froggerStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FroggerStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FroggerEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FroggerSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<FroggerSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.froggerSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FroggerSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFroggerSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: FroggerPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: FroggerVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveFroggerSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FroggerSettings) {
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

  fun onHop(isP1: Boolean, dx: Int, dy: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<FroggerSoundEvent>()
    engine.hop(isP1, dx, dy, ev)
    dispatchEvents(ev)
    checkVictory()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FroggerEngine.FIXED_DT) {
      if (engine.step(FroggerEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FroggerEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkVictory()
  }

  private fun checkVictory() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      val totalCrossings = snap.p1Scored + snap.p2Scored
      viewModelScope.launch {
        repo.recordFroggerResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          totalCrossingsInMatch = totalCrossings,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<FroggerSoundEvent>) {
    for (ev in events) {
      when (ev) {
        FroggerSoundEvent.FROG_HOP -> {
          soundEngine.playFrogHop()
          hapticEngine.tickShot()
        }
        FroggerSoundEvent.FROG_SPLASH -> {
          soundEngine.playFrogSplash()
          hapticEngine.heavyImpact()
        }
        FroggerSoundEvent.PAD_GOAL -> {
          soundEngine.playFrogPadGoal()
          hapticEngine.paddleBounce(0.9f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
