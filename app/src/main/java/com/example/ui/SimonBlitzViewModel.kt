package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SimonBlitzPaletteId
import com.example.model.SimonBlitzSettings
import com.example.model.SimonBlitzStats
import com.example.model.SimonBlitzVariant
import com.example.simonblitz.SimonBlitzEngine
import com.example.simonblitz.SimonBlitzSnapshot
import com.example.simonblitz.SimonSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SimonBlitzViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SimonBlitzSettings> =
    repo.simonBlitzSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SimonBlitzSettings(),
    )

  val stats: StateFlow<SimonBlitzStats> =
    repo.simonBlitzStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SimonBlitzStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = SimonBlitzEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SimonBlitzSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SimonSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.simonBlitzSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SimonBlitzSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSimonBlitzSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: SimonBlitzPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: SimonBlitzVariant) {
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
    viewModelScope.launch { repo.saveSimonBlitzSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: SimonBlitzSettings) {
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

  fun onTapPad(isP1: Boolean, padIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.tapPad(isP1, padIndex, frameEvents)
    dispatchEvents(frameEvents)
    checkVictoryAndSync()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= SimonBlitzEngine.FIXED_DT) {
      if (engine.step(SimonBlitzEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= SimonBlitzEngine.FIXED_DT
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
        repo.recordSimonBlitzResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          bestChainInMatch = snap.bestChain,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SimonSoundEvent>) {
    for (ev in events) {
      when (ev) {
        is SimonSoundEvent.PadFlash -> {
          soundEngine.playSimonPad(ev.padIndex)
          hapticEngine.tickShot()
        }
        SimonSoundEvent.BuzzError -> {
          soundEngine.playSimonBuzz()
          hapticEngine.heavyImpact()
        }
        SimonSoundEvent.RoundWon -> {
          soundEngine.playFlagpoleClear()
          hapticEngine.tickBearingClack()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
