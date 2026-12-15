package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.floordrop.FloorDropEngine
import com.example.floordrop.FloorDropSnapshot
import com.example.floordrop.FloorSoundEvent
import com.example.model.FloorDropPaletteId
import com.example.model.FloorDropSettings
import com.example.model.FloorDropStats
import com.example.model.FloorDropVariant
import com.example.model.FloorGridSize
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FloorDropViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FloorDropSettings> =
    repo.floorDropSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FloorDropSettings(),
    )

  val stats: StateFlow<FloorDropStats> =
    repo.floorDropStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FloorDropStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FloorDropEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FloorDropSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<FloorSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.floorDropSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FloorDropSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFloorDropSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: FloorDropPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: FloorDropVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveGridSize(gridSize: FloorGridSize) {
    val updated = settings.value.copy(gridSize = gridSize)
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
    viewModelScope.launch { repo.saveFloorDropSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FloorDropSettings) {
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
    engine.setPlayerInput(isP1, dx, dy)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FloorDropEngine.FIXED_DT) {
      if (engine.step(FloorDropEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FloorDropEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winnerIsP1 = snap.winnerIsP1
    if (winnerIsP1 != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordFloorDropResult(
          winnerIsP1 = winnerIsP1,
          gameMode = settings.value.gameMode,
          survivalSec = snap.elapsedSec.toInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<FloorSoundEvent>) {
    for (ev in events) {
      when (ev) {
        FloorSoundEvent.TILE_CRACK -> soundEngine.playTileSlide()
        FloorSoundEvent.TILE_DROP -> soundEngine.playGolfBank()
        FloorSoundEvent.TILE_RISE -> soundEngine.playPaintPop()
        FloorSoundEvent.STAR_PICKUP -> {
          soundEngine.playMemoryMatch(2)
          hapticEngine.tickBearingClack()
        }
        FloorSoundEvent.PLAYER_FALL -> {
          soundEngine.playBowlGutter()
          hapticEngine.heavyImpact()
        }
        FloorSoundEvent.WAVE_UP -> soundEngine.playUpgradeDraftReady()
        FloorSoundEvent.PLAYER_ELIMINATED -> {
          soundEngine.playBombFuseBoom()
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
