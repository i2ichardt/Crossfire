package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.fooskick.FoosKickEngine
import com.example.fooskick.FoosKickSnapshot
import com.example.fooskick.FoosKickSoundEvent
import com.example.model.FoosKickPaletteId
import com.example.model.FoosKickSettings
import com.example.model.FoosKickStats
import com.example.model.FoosKickVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FoosKickViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FoosKickSettings> =
    repo.foosKickSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FoosKickSettings(),
    )

  val stats: StateFlow<FoosKickStats> =
    repo.foosKickStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FoosKickStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FoosKickEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FoosKickSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<FoosKickSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.foosKickSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FoosKickSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFoosKickSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: FoosKickPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: FoosKickVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveBalls(ballCount: Int) {
    updateSettings(settings.value.copy(ballCount = ballCount.coerceIn(1, 3)))
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveFoosKickSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FoosKickSettings) {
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

  fun onPressRow(isP1: Boolean, row: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<FoosKickSoundEvent>()
    engine.pressRowButton(isP1 = isP1, row = row, outEvents = ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onPressCol(isP1: Boolean, col: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<FoosKickSoundEvent>()
    engine.pressColButton(isP1 = isP1, col = col, outEvents = ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FoosKickEngine.FIXED_DT) {
      if (engine.step(FoosKickEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FoosKickEngine.FIXED_DT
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
        repo.recordFoosKickResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          kicksWonInMatch = snap.totalKicksWon,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<FoosKickSoundEvent>) {
    for (ev in events) {
      when (ev) {
        FoosKickSoundEvent.POCKET_DROP -> {
          soundEngine.playFoosPocketDrop()
          hapticEngine.tickShot()
        }
        FoosKickSoundEvent.KICK_SHOT -> {
          soundEngine.playFoosSpringKick()
          hapticEngine.heavyImpact()
        }
        FoosKickSoundEvent.MISS_CLICK -> {
          soundEngine.playFoosDryClick()
        }
        FoosKickSoundEvent.WALL_BOUNCE -> {
          soundEngine.playBearingClack(0.55f)
        }
        FoosKickSoundEvent.GOAL_SCORED -> {
          soundEngine.playGoalFanfare(byP1 = true)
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
