package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SnapMatchPaletteId
import com.example.model.SnapMatchSettings
import com.example.model.SnapMatchStats
import com.example.model.SnapMatchVariant
import com.example.snapmatch.SnapMatchEngine
import com.example.snapmatch.SnapMatchSnapshot
import com.example.snapmatch.SnapSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SnapMatchViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SnapMatchSettings> =
    repo.snapMatchSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SnapMatchSettings(),
    )

  val stats: StateFlow<SnapMatchStats> =
    repo.snapMatchStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SnapMatchStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = SnapMatchEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SnapMatchSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SnapSoundEvent>(6)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.snapMatchSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SnapMatchSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSnapMatchSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: SnapMatchPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: SnapMatchVariant) {
    updateSettings(settings.value.copy(variant = variant))
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveSnapMatchSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: SnapMatchSettings) {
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

  fun onTapCard(isP1: Boolean, index: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.tapCard(isP1, index, frameEvents)
    dispatchEvents(frameEvents)
    checkVictoryAndSync()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= SnapMatchEngine.FIXED_DT) {
      if (engine.step(SnapMatchEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= SnapMatchEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkVictoryAndSync()
  }

  private fun checkVictoryAndSync() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordSnapMatchResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          fastestSnapMs = snap.fastestSnapMs,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SnapSoundEvent>) {
    for (ev in events) {
      when (ev) {
        SnapSoundEvent.CARD_DEAL -> soundEngine.playCardFlip()
        SnapSoundEvent.SNAP_CLAIMED -> {
          soundEngine.playSnapClaimed()
          hapticEngine.tickShot()
        }
        SnapSoundEvent.WRONG_BUZZ -> {
          soundEngine.playSimonBuzz()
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
