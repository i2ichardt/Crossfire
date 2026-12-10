package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.bowling.BowlingEngine
import com.example.bowling.BowlingSnapshot
import com.example.bowling.BowlingSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.BowlingFrameCount
import com.example.model.BowlingPaletteId
import com.example.model.BowlingSettings
import com.example.model.BowlingStats
import com.example.model.BowlingTurnMode
import com.example.model.BowlingVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class BowlingViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<BowlingSettings> =
    repo.bowlingSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BowlingSettings(),
    )

  val stats: StateFlow<BowlingStats> =
    repo.bowlingStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BowlingStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = BowlingEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<BowlingSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<BowlingSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.bowlingSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: BowlingSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveBowlingSettings(newSettings) }
  }

  fun updateLiveTurnMode(turnMode: BowlingTurnMode) {
    updateSettings(settings.value.copy(turnMode = turnMode))
  }

  fun updateLivePalette(paletteId: BowlingPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: BowlingVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveFrameCount(frameCount: BowlingFrameCount) {
    val updated = settings.value.copy(frameCount = frameCount)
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
    viewModelScope.launch { repo.saveBowlingSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: BowlingSettings) {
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

  fun onSetApproachX(xNorm: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setApproachX(xNorm)
    _snapshot.value = engine.snapshot
  }

  fun onSetSpinHook(spin: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setSpinHook(spin)
    _snapshot.value = engine.snapshot
  }

  fun onThrowBall(dirX: Float, dirY: Float, power01: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<BowlingSoundEvent>()
    engine.throwBall(dirX, dirY, power01, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= BowlingEngine.FIXED_DT) {
      if (engine.step(BowlingEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= BowlingEngine.FIXED_DT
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
        repo.recordBowlingResult(
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          strikesInMatch = snap.p1Strikes + snap.p2Strikes,
          bestScoreInMatch = max(snap.p1Score, snap.p2Score),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<BowlingSoundEvent>) {
    for (ev in events) {
      when (ev) {
        BowlingSoundEvent.BALL_RELEASE -> {
          soundEngine.playBowlRelease()
          hapticEngine.tickBearingClack()
        }
        BowlingSoundEvent.PIN_CRASH -> {
          soundEngine.playBowlPinCrash(7)
          hapticEngine.heavyImpact()
        }
        BowlingSoundEvent.GUTTER_BALL -> {
          soundEngine.playBowlGutter()
          hapticEngine.paddleBounce(0.3f)
        }
        BowlingSoundEvent.BUMPER_BOUNCE -> {
          soundEngine.playGolfBank()
          hapticEngine.paddleBounce(0.45f)
        }
        BowlingSoundEvent.STRIKE -> {
          soundEngine.playGoalFanfare(byP1 = true)
          hapticEngine.goalCelebration()
        }
        BowlingSoundEvent.SPARE -> {
          soundEngine.playLaserGoal()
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
