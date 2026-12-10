package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.memorymatch.MemoryMatchEngine
import com.example.memorymatch.MemoryMatchSnapshot
import com.example.memorymatch.MemorySoundEvent
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.MemoryGridTier
import com.example.model.MemoryMatchSettings
import com.example.model.MemoryMatchStats
import com.example.model.MemoryMatchVariant
import com.example.model.MemoryPaletteId
import com.example.model.MemoryTurnMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MemoryMatchViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<MemoryMatchSettings> =
    repo.memoryMatchSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MemoryMatchSettings(),
    )

  val stats: StateFlow<MemoryMatchStats> =
    repo.memoryMatchStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MemoryMatchStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = MemoryMatchEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<MemoryMatchSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<MemorySoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.memoryMatchSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: MemoryMatchSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveMemoryMatchSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: MemoryPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveTurnMode(turnMode: MemoryTurnMode) {
    updateSettings(settings.value.copy(turnMode = turnMode))
  }

  fun updateLiveTier(tier: MemoryGridTier) {
    val updated = settings.value.copy(gridTier = tier)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveVariant(variant: MemoryMatchVariant) {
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
    viewModelScope.launch { repo.saveMemoryMatchSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: MemoryMatchSettings) {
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

  fun onTapCard(cardIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<MemorySoundEvent>()
    engine.tapCard(cardIndex, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= MemoryMatchEngine.FIXED_DT) {
      if (engine.step(MemoryMatchEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= MemoryMatchEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkMatchEnd()
  }

  private fun checkMatchEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    if ((snap.winnerIsP1 != null || snap.matchEndedTie) && _screenState.value == MatchScreen.PLAYING) {
      if (snap.winnerIsP1 != null) {
        soundEngine.playGoalFanfare(byP1 = snap.winnerIsP1)
        hapticEngine.goalCelebration()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordMemoryMatchResult(
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          pairsFoundInMatch = snap.totalPairsFound,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<MemorySoundEvent>) {
    for (ev in events) {
      when (ev) {
        MemorySoundEvent.CARD_FLIP -> {
          soundEngine.playMemoryFlip()
          hapticEngine.tickBearingClack()
        }
        MemorySoundEvent.PAIR_MATCH -> {
          val streak = maxOf(engine.snapshot.p1Streak, engine.snapshot.p2Streak, 1)
          soundEngine.playMemoryMatch(streak)
          hapticEngine.paddleBounce(0.75f)
        }
        MemorySoundEvent.PAIR_MISMATCH -> {
          soundEngine.playMemoryMismatch()
          hapticEngine.paddleBounce(0.25f)
        }
        MemorySoundEvent.BOARD_CLEARED -> {
          soundEngine.playPuzzleSolve()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
