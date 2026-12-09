package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.RedLightPaletteId
import com.example.model.RedLightSettings
import com.example.model.RedLightStats
import com.example.model.RedLightVariant
import com.example.redlight.RedLightEngine
import com.example.redlight.RedLightSnapshot
import com.example.redlight.RedLightSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RedLightViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<RedLightSettings> =
    repo.redLightSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = RedLightSettings(),
    )

  val stats: StateFlow<RedLightStats> =
    repo.redLightStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = RedLightStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = RedLightEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<RedLightSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<RedLightSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.redLightSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: RedLightSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveRedLightSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: RedLightPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: RedLightVariant) {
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
    viewModelScope.launch { repo.saveRedLightSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: RedLightSettings) {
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

  fun onHoldChanged(isP1: Boolean, held: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.setHolding(isP1, held)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= RedLightEngine.FIXED_DT) {
      if (engine.step(RedLightEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= RedLightEngine.FIXED_DT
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
        repo.recordRedLightResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          caughtCountInMatch = snap.caughtCountTotal,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<RedLightSoundEvent>) {
    for (ev in events) {
      when (ev) {
        RedLightSoundEvent.GREEN_LIGHT -> {
          soundEngine.playGreenLightChime()
          hapticEngine.tickShot()
        }
        RedLightSoundEvent.YELLOW_WARN -> {
          soundEngine.playYellowWarnBeep()
        }
        RedLightSoundEvent.RED_SNAP -> {
          soundEngine.playRedLightSnap()
          hapticEngine.tickBearingClack()
        }
        RedLightSoundEvent.PLAYER_CAUGHT -> {
          soundEngine.playRedLaserCaught()
          hapticEngine.heavyImpact()
        }
        RedLightSoundEvent.ROUND_WON -> {
          soundEngine.playFlagpoleClear()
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
