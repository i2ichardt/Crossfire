package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SkeeballFormat
import com.example.model.SkeeballPaletteId
import com.example.model.SkeeballSettings
import com.example.model.SkeeballStats
import com.example.model.SkeeballVariant
import com.example.skeeball.SkeeballEngine
import com.example.skeeball.SkeeballSnapshot
import com.example.skeeball.SkeeballSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class SkeeballViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SkeeballSettings> =
    repo.skeeballSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SkeeballSettings(),
    )

  val stats: StateFlow<SkeeballStats> =
    repo.skeeballStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SkeeballStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = SkeeballEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SkeeballSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SkeeballSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.skeeballSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SkeeballSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSkeeballSettings(newSettings) }
  }

  fun updateLiveVariant(variant: SkeeballVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveFormat(format: SkeeballFormat) {
    val updated = settings.value.copy(format = format)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLivePalette(paletteId: SkeeballPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveSkeeballSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: SkeeballSettings) {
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

  fun onSetLaunchX(isP1: Boolean, xNorm: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setLaunchX(isP1, xNorm)
    _snapshot.value = engine.snapshot
  }

  fun onLaunchBall(isP1: Boolean, dirX: Float, dirY: Float, power01: Float, startXNorm: Float? = null) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<SkeeballSoundEvent>()
    engine.launchBall(isP1, dirX, dirY, power01, startXNorm, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= SkeeballEngine.FIXED_DT) {
      if (engine.step(SkeeballEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= SkeeballEngine.FIXED_DT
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
        repo.recordSkeeballResult(
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = max(snap.p1.score, snap.p2.score),
          hundredPocketsInMatch = snap.p1.hundredPockets + snap.p2.hundredPockets,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SkeeballSoundEvent>) {
    for (ev in events) {
      when (ev) {
        SkeeballSoundEvent.BALL_LAUNCH -> {
          soundEngine.playSkeeballRoll()
          hapticEngine.tickBearingClack()
        }
        SkeeballSoundEvent.RIM_CLACK -> {
          soundEngine.playSkeeballRimClack()
          hapticEngine.paddleBounce(0.35f)
        }
        SkeeballSoundEvent.RAIL_BOUNCE -> {
          soundEngine.playGolfBank()
          hapticEngine.paddleBounce(0.28f)
        }
        is SkeeballSoundEvent.SCORE -> {
          soundEngine.playSkeeballScore(ev.points)
          if (ev.points >= 100) hapticEngine.goalCelebration()
          else if (ev.points >= 40) hapticEngine.heavyImpact()
          else if (ev.points > 0) hapticEngine.paddleBounce(0.45f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
