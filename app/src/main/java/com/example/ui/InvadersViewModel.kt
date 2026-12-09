package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.invaders.InvadersEngine
import com.example.invaders.InvadersSnapshot
import com.example.invaders.InvadersSoundEvent
import com.example.model.GameMode
import com.example.model.InvadersModeVariant
import com.example.model.InvadersPaletteId
import com.example.model.InvadersSettings
import com.example.model.InvadersStats
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InvadersViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<InvadersSettings> =
    repo.invadersSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = InvadersSettings(),
    )

  val stats: StateFlow<InvadersStats> =
    repo.invadersStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = InvadersStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = InvadersEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<InvadersSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<InvadersSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.invadersSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: InvadersSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveInvadersSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: InvadersPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: InvadersModeVariant) {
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
    viewModelScope.launch { repo.saveInvadersSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: InvadersSettings) {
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

  fun onPilotInput(isP1: Boolean, targetX: Float?, firing: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.setPilotInput(isP1, targetX, firing)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= InvadersEngine.FIXED_DT) {
      if (engine.step(InvadersEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= InvadersEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      val isCoop = settings.value.variant == InvadersModeVariant.COOP_DEFENSE
      if (!isCoop || snap.coopVictory == true) {
        soundEngine.playGoalFanfare(byP1 = winner)
        hapticEngine.goalCelebration()
      } else {
        soundEngine.playBaseHit()
        hapticEngine.heavyImpact()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordInvadersResult(
          isCoop = isCoop,
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = if (isCoop) snap.teamScore else maxOf(snap.p1Score, snap.p2Score),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<InvadersSoundEvent>) {
    for (ev in events) {
      when (ev) {
        InvadersSoundEvent.PLAYER_LASER -> soundEngine.playInvaderShot()
        InvadersSoundEvent.ALIEN_KILLED -> {
          soundEngine.playInvaderKill()
          hapticEngine.tickShot()
        }
        InvadersSoundEvent.UFO_BONUS -> {
          soundEngine.playUfoBonus()
          hapticEngine.tickBearingClack()
        }
        InvadersSoundEvent.PLAYER_HIT -> {
          soundEngine.playBaseHit()
          hapticEngine.heavyImpact()
        }
        InvadersSoundEvent.WAVE_CLEARED -> {
          soundEngine.playWaveUp()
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
