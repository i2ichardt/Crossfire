package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.cornhole.CornholeEngine
import com.example.cornhole.CornholeSnapshot
import com.example.cornhole.CornholeSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.CornholeControlMode
import com.example.model.CornholePaletteId
import com.example.model.CornholeSettings
import com.example.model.CornholeStats
import com.example.model.CornholeVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CornholeViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<CornholeSettings> =
    repo.cornholeSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CornholeSettings(),
    )

  val stats: StateFlow<CornholeStats> =
    repo.cornholeStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CornholeStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = CornholeEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<CornholeSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<CornholeSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.cornholeSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: CornholeSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveCornholeSettings(newSettings) }
  }

  fun updateLiveControlMode(controlMode: CornholeControlMode) {
    updateSettings(settings.value.copy(controlMode = controlMode))
  }

  fun updateLivePalette(paletteId: CornholePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: CornholeVariant) {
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
    viewModelScope.launch { repo.saveCornholeSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: CornholeSettings) {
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

  fun onSlideReadyBag(isP1: Boolean, normX: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.slideReadyBag(isP1, normX)
    _snapshot.value = engine.snapshot
  }

  fun onLaunchBag(isP1: Boolean, vx: Float, vy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.launchBag(isP1, vx, vy, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= CornholeEngine.FIXED_DT) {
      if (engine.step(CornholeEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= CornholeEngine.FIXED_DT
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
        repo.recordCornholeResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          cornholesInMatch = snap.totalCornholes,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<CornholeSoundEvent>) {
    for (ev in events) {
      when (ev) {
        CornholeSoundEvent.TOSS_BAG -> {
          if (settings.value.controlMode == CornholeControlMode.SLINGSHOT) {
            soundEngine.playSlingshotSnap(0.75f)
          } else {
            soundEngine.playFlickSwipe(0.75f)
          }
          hapticEngine.tickShot()
        }
        CornholeSoundEvent.WOOD_THUD -> {
          soundEngine.playBeanbagThud(onWood = true)
          hapticEngine.tickBearingClack()
        }
        CornholeSoundEvent.TURF_THUD -> soundEngine.playBeanbagThud(onWood = false)
        CornholeSoundEvent.BAG_BUMP -> soundEngine.playWoodPuckClack(0.4f)
        CornholeSoundEvent.CORNHOLE_SINK -> {
          soundEngine.playCornholeSink()
          hapticEngine.heavyImpact()
        }
        CornholeSoundEvent.ROUND_SCORED -> {
          soundEngine.playBoxComplete()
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
