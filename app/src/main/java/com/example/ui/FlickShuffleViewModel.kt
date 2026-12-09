package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.flickshuffle.FlickShuffleEngine
import com.example.flickshuffle.FlickShuffleSnapshot
import com.example.flickshuffle.FlickShuffleSoundEvent
import com.example.model.FlickShufflePaletteId
import com.example.model.FlickShuffleSettings
import com.example.model.FlickShuffleStats
import com.example.model.FlickShuffleVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlickShuffleViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FlickShuffleSettings> =
    repo.flickShuffleSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FlickShuffleSettings(),
    )

  val stats: StateFlow<FlickShuffleStats> =
    repo.flickShuffleStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FlickShuffleStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FlickShuffleEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FlickShuffleSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<FlickShuffleSoundEvent>(8)
  private var accumulatorSec = 0f
  private var bullseyesThisMatch = 0

  init {
    viewModelScope.launch {
      repo.flickShuffleSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FlickShuffleSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFlickShuffleSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: FlickShufflePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: FlickShuffleVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveFlickShuffleSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FlickShuffleSettings) {
    accumulatorSec = 0f
    bullseyesThisMatch = 0
    soundEngine.start()
    engine.resetMatch(s)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING) {
      _screenState.value = MatchScreen.PAUSED
    }
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    _screenState.value = MatchScreen.LOBBY
  }

  fun onSlideReadyPuck(isP1: Boolean, normX: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.slideReadyPuck(isP1, normX)
    _snapshot.value = engine.snapshot
  }

  fun onFlickReadyPuck(isP1: Boolean, vx: Float, vy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    if (engine.flickReadyPuck(isP1, vx, vy, frameEvents)) {
      dispatchEvents(frameEvents)
      _snapshot.value = engine.snapshot
    }
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FlickShuffleEngine.FIXED_DT) {
      if (engine.step(FlickShuffleEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FlickShuffleEngine.FIXED_DT
    }
    if (frameEvents.contains(FlickShuffleSoundEvent.END_SCORE)) {
      bullseyesThisMatch += engine.snapshot.lastEndBullseyesP1
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordFlickShuffleResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          bullseyesInMatch = bullseyesThisMatch,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<FlickShuffleSoundEvent>) {
    for (ev in events) {
      when (ev) {
        FlickShuffleSoundEvent.FLICK -> {
          soundEngine.playFlickSwipe(0.8f)
          hapticEngine.tickShot()
        }
        FlickShuffleSoundEvent.PUCK_HIT -> {
          soundEngine.playWoodPuckClack(0.75f)
          hapticEngine.tickBearingClack()
        }
        FlickShuffleSoundEvent.WALL_BOUNCE -> {
          soundEngine.playBumperKick(0.55f)
        }
        FlickShuffleSoundEvent.GUTTER_DROP -> {
          soundEngine.playGutterReload()
        }
        FlickShuffleSoundEvent.END_SCORE -> {
          soundEngine.playBoxComplete()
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
