package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SlingPuckPaletteId
import com.example.model.SlingPuckSettings
import com.example.model.SlingPuckStats
import com.example.model.SlingPuckVariant
import com.example.slingpuck.SlingPuckEngine
import com.example.slingpuck.SlingPuckSnapshot
import com.example.slingpuck.SlingPuckSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SlingPuckViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SlingPuckSettings> =
    repo.slingPuckSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SlingPuckSettings(),
    )

  val stats: StateFlow<SlingPuckStats> =
    repo.slingPuckStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SlingPuckStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = SlingPuckEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SlingPuckSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SlingPuckSoundEvent>(8)
  private var accumulatorSec = 0f
  private var shotsSlungThisMatch = 0

  init {
    viewModelScope.launch {
      repo.slingPuckSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SlingPuckSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSlingPuckSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: SlingPuckPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: SlingPuckVariant) {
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
    viewModelScope.launch { repo.saveSlingPuckSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: SlingPuckSettings) {
    accumulatorSec = 0f
    shotsSlungThisMatch = 0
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

  fun onGrabPuck(isP1: Boolean, wx: Float, wy: Float): Int? {
    if (_screenState.value != MatchScreen.PLAYING) return null
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return null
    frameEvents.clear()
    val id = engine.grabPuck(isP1, wx, wy, frameEvents)
    if (id != null) {
      dispatchEvents(frameEvents)
      _snapshot.value = engine.snapshot
    }
    return id
  }

  fun onDragPuck(isP1: Boolean, puckId: Int, wx: Float, wy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.dragGrabbedPuck(isP1, puckId, wx, wy)
    _snapshot.value = engine.snapshot
  }

  fun onReleasePuck(isP1: Boolean, puckId: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    frameEvents.clear()
    engine.releaseGrabbedPuck(isP1, puckId, frameEvents)
    if (frameEvents.contains(SlingPuckSoundEvent.SLING_RELEASE)) {
      shotsSlungThisMatch++
    }
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= SlingPuckEngine.FIXED_DT) {
      if (engine.step(SlingPuckEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= SlingPuckEngine.FIXED_DT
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
        repo.recordSlingPuckResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          shotsInMatch = shotsSlungThisMatch,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SlingPuckSoundEvent>) {
    for (ev in events) {
      when (ev) {
        SlingPuckSoundEvent.STRETCH -> soundEngine.playSlingshotStretch()
        SlingPuckSoundEvent.SLING_RELEASE -> {
          soundEngine.playSlingshotSnap(0.85f)
          hapticEngine.tickShot()
        }
        SlingPuckSoundEvent.PUCK_CLACK -> {
          soundEngine.playWoodPuckClack(0.75f)
          hapticEngine.tickBearingClack()
        }
        SlingPuckSoundEvent.GATE_PASS -> {
          soundEngine.playDiscDrop()
        }
        SlingPuckSoundEvent.ROUND_WIN -> {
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
