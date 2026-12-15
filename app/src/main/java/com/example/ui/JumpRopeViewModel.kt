package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.jumprope.JumpRopeEngine
import com.example.jumprope.JumpRopeSnapshot
import com.example.jumprope.JumpRopeSoundEvent
import com.example.model.GameMode
import com.example.model.JumpRopePaletteId
import com.example.model.JumpRopeSettings
import com.example.model.JumpRopeStats
import com.example.model.JumpRopeTempo
import com.example.model.JumpRopeVariant
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JumpRopeViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<JumpRopeSettings> =
    repo.jumpRopeSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = JumpRopeSettings(),
    )

  val stats: StateFlow<JumpRopeStats> =
    repo.jumpRopeStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = JumpRopeStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = JumpRopeEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<JumpRopeSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<JumpRopeSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.jumpRopeSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: JumpRopeSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveJumpRopeSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: JumpRopePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: JumpRopeVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveTempo(tempo: JumpRopeTempo) {
    val updated = settings.value.copy(tempo = tempo)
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
    viewModelScope.launch { repo.saveJumpRopeSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: JumpRopeSettings) {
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

  fun onJumpPress(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.requestJump(isP1)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= JumpRopeEngine.FIXED_DT) {
      if (engine.step(JumpRopeEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= JumpRopeEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winnerIsP1 = snap.winnerIsP1
    if (winnerIsP1 != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      val bestStreak = maxOf(snap.p1.streak, snap.p2.streak, snap.p1.jumpsCleared, snap.p2.jumpsCleared)
      viewModelScope.launch {
        repo.recordJumpRopeResult(
          winnerIsP1 = winnerIsP1,
          gameMode = settings.value.gameMode,
          bestStreakInMatch = bestStreak,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<JumpRopeSoundEvent>) {
    var clearPlayed = false
    for (ev in events) {
      when (ev) {
        JumpRopeSoundEvent.ROPE_WHOOSH -> soundEngine.playRopeWhoosh()
        JumpRopeSoundEvent.JUMP_LAUNCH -> soundEngine.playRopeJump()
        JumpRopeSoundEvent.JUMP_CLEAR -> if (!clearPlayed) {
          clearPlayed = true
          soundEngine.playTileSlide()
          hapticEngine.tickBearingClack()
        }
        JumpRopeSoundEvent.PERFECT_JUMP -> {
          soundEngine.playMemoryMatch(2)
          hapticEngine.tickShot()
        }
        JumpRopeSoundEvent.TWIST_ALERT -> {
          soundEngine.playUpgradeDraftReady()
          hapticEngine.tickShot()
        }
        JumpRopeSoundEvent.ROPE_TRIP -> {
          soundEngine.playRopeTrip()
          hapticEngine.heavyImpact()
        }
        JumpRopeSoundEvent.PLAYER_ELIMINATED -> {
          soundEngine.playMontySkullTrap()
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
