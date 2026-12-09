package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SiegeFortressVariant
import com.example.model.SlingshotSiegePaletteId
import com.example.model.SlingshotSiegeSettings
import com.example.model.SlingshotSiegeStats
import com.example.slingshotsiege.SlingshotSiegeEngine
import com.example.slingshotsiege.SlingshotSiegeSnapshot
import com.example.slingshotsiege.SlingshotSiegeSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SlingshotSiegeViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SlingshotSiegeSettings> =
    repo.slingshotSiegeSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SlingshotSiegeSettings(),
    )

  val stats: StateFlow<SlingshotSiegeStats> =
    repo.slingshotSiegeStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SlingshotSiegeStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = SlingshotSiegeEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SlingshotSiegeSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SlingshotSiegeSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.slingshotSiegeSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SlingshotSiegeSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSlingshotSiegeSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: SlingshotSiegePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: SiegeFortressVariant) {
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
    viewModelScope.launch { repo.saveSlingshotSiegeSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: SlingshotSiegeSettings) {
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

  fun onAimPull(isP1: Boolean, worldX: Float, worldY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.setAimPull(isP1, worldX, worldY, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onReleaseSlingshot(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    if (engine.releaseSlingshot(isP1, frameEvents)) {
      dispatchEvents(frameEvents)
      _snapshot.value = engine.snapshot
    }
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= SlingshotSiegeEngine.FIXED_DT) {
      if (engine.step(SlingshotSiegeEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= SlingshotSiegeEngine.FIXED_DT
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
        repo.recordSlingshotSiegeResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          fortressesInMatch = snap.p1Lane.fortressesCleared + snap.p2Lane.fortressesCleared,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SlingshotSiegeSoundEvent>) {
    for (ev in events) {
      when (ev) {
        SlingshotSiegeSoundEvent.STRETCH -> soundEngine.playSlingshotStretch()
        SlingshotSiegeSoundEvent.LAUNCH -> {
          soundEngine.playSlingshotSnap(0.9f)
          hapticEngine.tickShot()
        }
        SlingshotSiegeSoundEvent.WOOD_SMASH -> {
          soundEngine.playBlockSmash(heavy = false)
          hapticEngine.tickBearingClack()
        }
        SlingshotSiegeSoundEvent.TNT_BOOM -> {
          soundEngine.playTntExplosion()
          hapticEngine.heavyImpact()
        }
        SlingshotSiegeSoundEvent.CROWN_POP -> {
          soundEngine.playBoxComplete()
          hapticEngine.tickShot()
        }
        SlingshotSiegeSoundEvent.FORTRESS_CLEAR -> {
          soundEngine.playTicketWinnerFanfare()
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
