package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.flicksoccer.FlickSoccerEngine
import com.example.flicksoccer.FlickSoccerSnapshot
import com.example.flicksoccer.FlickSoccerSoundEvent
import com.example.model.FlickSoccerModeVariant
import com.example.model.FlickSoccerPaletteId
import com.example.model.FlickSoccerSettings
import com.example.model.FlickSoccerStats
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FlickSoccerViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FlickSoccerSettings> =
    repo.flickSoccerSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FlickSoccerSettings(),
    )

  val stats: StateFlow<FlickSoccerStats> =
    repo.flickSoccerStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FlickSoccerStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FlickSoccerEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FlickSoccerSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<FlickSoccerSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.flickSoccerSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FlickSoccerSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFlickSoccerSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: FlickSoccerPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: FlickSoccerModeVariant) {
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
    viewModelScope.launch { repo.saveFlickSoccerSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FlickSoccerSettings) {
    accumulatorSec = 0f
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

  fun onFlickStriker(isP1: Boolean, strikerIndex: Int, vx: Float, vy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    if (engine.flickStriker(isP1, strikerIndex, vx, vy, frameEvents)) {
      dispatchEvents(frameEvents)
      _snapshot.value = engine.snapshot
    }
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FlickSoccerEngine.FIXED_DT) {
      if (engine.step(FlickSoccerEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FlickSoccerEngine.FIXED_DT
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
        repo.recordFlickSoccerResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          goalsInMatch = snap.p1Goals + snap.p2Goals,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<FlickSoccerSoundEvent>) {
    for (ev in events) {
      when (ev) {
        FlickSoccerSoundEvent.FLICK -> {
          soundEngine.playFlickSwipe(0.85f)
          hapticEngine.tickShot()
        }
        FlickSoccerSoundEvent.DISC_KICK -> {
          soundEngine.playWoodPuckClack(0.85f)
          hapticEngine.tickBearingClack()
        }
        FlickSoccerSoundEvent.WALL_BOUNCE -> {
          soundEngine.playBumperKick(0.5f)
        }
        FlickSoccerSoundEvent.GOAL -> {
          soundEngine.playGoalFanfare(byP1 = true)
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
