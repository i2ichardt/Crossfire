package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SlideGridSize
import com.example.model.SlidePuzzlePaletteId
import com.example.model.SlidePuzzleSettings
import com.example.model.SlidePuzzleStats
import com.example.model.SlidePuzzleVariant
import com.example.slidepuzzle.SlidePuzzleEngine
import com.example.slidepuzzle.SlidePuzzleSnapshot
import com.example.slidepuzzle.SlideSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SlidePuzzleViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SlidePuzzleSettings> =
    repo.slidePuzzleSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SlidePuzzleSettings(),
    )

  val stats: StateFlow<SlidePuzzleStats> =
    repo.slidePuzzleStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SlidePuzzleStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = SlidePuzzleEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SlidePuzzleSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SlideSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.slidePuzzleSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SlidePuzzleSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSlidePuzzleSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: SlidePuzzlePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: SlidePuzzleVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveGridSize(size: SlideGridSize) {
    val updated = settings.value.copy(gridSize = size)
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
    viewModelScope.launch { repo.saveSlidePuzzleSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: SlidePuzzleSettings) {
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

  fun onTapCell(isP1: Boolean, cellIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<SlideSoundEvent>()
    engine.tapCell(isP1, cellIndex, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun onSwipeCell(isP1: Boolean, cellIndex: Int, dx: Float, dy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<SlideSoundEvent>()
    engine.swipeCell(isP1, cellIndex, dx, dy, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= SlidePuzzleEngine.FIXED_DT) {
      if (engine.step(SlidePuzzleEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= SlidePuzzleEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkMatchEnd()
  }

  private fun checkMatchEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordSlidePuzzleResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          puzzlesSolvedInMatch = snap.totalPuzzlesSolved,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SlideSoundEvent>) {
    for (ev in events) {
      when (ev) {
        SlideSoundEvent.TILE_SLIDE -> {
          soundEngine.playTileSlide()
          hapticEngine.tickShot()
        }
        SlideSoundEvent.BOARD_SOLVED -> {
          soundEngine.playPuzzleSolve()
          hapticEngine.paddleBounce(0.85f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
