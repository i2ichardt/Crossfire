package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.WoodenMazeBoardId
import com.example.model.WoodenMazePaletteId
import com.example.model.WoodenMazeSettings
import com.example.model.WoodenMazeStats
import com.example.model.WoodenMazeVariant
import com.example.woodenmaze.MazeSoundEvent
import com.example.woodenmaze.WoodenMazeEngine
import com.example.woodenmaze.WoodenMazeSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WoodenMazeViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<WoodenMazeSettings> =
    repo.woodenMazeSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = WoodenMazeSettings(),
    )

  val stats: StateFlow<WoodenMazeStats> =
    repo.woodenMazeStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = WoodenMazeStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = WoodenMazeEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<WoodenMazeSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<MazeSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.woodenMazeSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: WoodenMazeSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveWoodenMazeSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: WoodenMazePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: WoodenMazeVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveBoard(boardId: WoodenMazeBoardId) {
    val updated = settings.value.copy(boardId = boardId)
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
    viewModelScope.launch { repo.saveWoodenMazeSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: WoodenMazeSettings) {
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

  fun onCompetitiveTilt(isP1: Boolean, tiltX: Float?, tiltY: Float?) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.setCompetitiveTilt(isP1, tiltX, tiltY)
  }

  fun onCoopAxisTilt(isXAxis: Boolean, value: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isXAxis && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.setCoopAxisTilt(isXAxis, value)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= WoodenMazeEngine.FIXED_DT) {
      if (engine.step(WoodenMazeEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= WoodenMazeEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      val isCoop = settings.value.variant == WoodenMazeVariant.COOP_AXIS
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordWoodenMazeResult(
          isCoop = isCoop,
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          coopClearsInMatch = snap.coopClearsInMatch,
          dropsInMatch = snap.totalDropsInMatch,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<MazeSoundEvent>) {
    for (ev in events) {
      when (ev) {
        MazeSoundEvent.WALL_CLACK -> {
          soundEngine.playMazeWoodTap(0.55f)
          hapticEngine.tickShot()
        }
        MazeSoundEvent.HOLE_DROP -> {
          soundEngine.playMazeHoleDrop()
          hapticEngine.heavyImpact()
        }
        MazeSoundEvent.GOAL_SINK -> {
          soundEngine.playMazeCupSink()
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
