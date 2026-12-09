package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.MotoCrossPaletteId
import com.example.model.MotoCrossSettings
import com.example.model.MotoCrossStats
import com.example.model.MotoCrossTrackVariant
import com.example.motocross.MotoCrossEngine
import com.example.motocross.MotoCrossSnapshot
import com.example.motocross.MotoSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MotoCrossViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<MotoCrossSettings> =
    repo.motoCrossSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MotoCrossSettings(),
    )

  val stats: StateFlow<MotoCrossStats> =
    repo.motoCrossStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MotoCrossStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = MotoCrossEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<MotoCrossSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<MotoSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.motoCrossSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: MotoCrossSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveMotoCrossSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: MotoCrossPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: MotoCrossTrackVariant) {
    val updated = settings.value.copy(variant = variant)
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
    viewModelScope.launch { repo.saveMotoCrossSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: MotoCrossSettings) {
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

  fun onShiftLane(isP1: Boolean, delta: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.shiftLane(isP1, delta)
    _snapshot.value = engine.snapshot
  }

  fun onControlsChanged(
    isP1: Boolean,
    gas: Boolean? = null,
    turbo: Boolean? = null,
    wheelie: Boolean? = null,
  ) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.setControls(isP1, gas, turbo, wheelie)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= MotoCrossEngine.FIXED_DT) {
      if (engine.step(MotoCrossEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= MotoCrossEngine.FIXED_DT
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
        repo.recordMotoCrossResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          raceTenthsSec = (snap.elapsedSec * 10f).roundToInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<MotoSoundEvent>) {
    for (ev in events) {
      when (ev) {
        MotoSoundEvent.JUMP_LAUNCH -> {
          soundEngine.playMotoJump()
          hapticEngine.tickShot()
        }
        MotoSoundEvent.CLEAN_LANDING -> {
          soundEngine.playCoinPickup()
          hapticEngine.tickBearingClack()
        }
        MotoSoundEvent.COOL_STRIP -> {
          soundEngine.playMotoCoolBoost()
          hapticEngine.tickShot()
        }
        MotoSoundEvent.OVERHEAT_WARN -> {
          soundEngine.playMotoOverheat()
          hapticEngine.heavyImpact()
        }
        MotoSoundEvent.STUMBLE_CRASH -> {
          soundEngine.playPlayerStumble()
          hapticEngine.heavyImpact()
        }
        MotoSoundEvent.LAP_COMPLETE -> {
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
