package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.fruitslice.FruitSliceEngine
import com.example.fruitslice.FruitSliceSnapshot
import com.example.fruitslice.FruitSliceSoundEvent
import com.example.model.FruitSlicePaletteId
import com.example.model.FruitSliceSettings
import com.example.model.FruitSliceStats
import com.example.model.FruitSliceVariant
import com.example.model.FruitSliceWinRule
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class FruitSliceViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FruitSliceSettings> =
    repo.fruitSliceSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FruitSliceSettings(),
    )

  val stats: StateFlow<FruitSliceStats> =
    repo.fruitSliceStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FruitSliceStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FruitSliceEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FruitSliceSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<FruitSliceSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.fruitSliceSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FruitSliceSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFruitSliceSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: FruitSlicePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: FruitSliceVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveWinRule(winRule: FruitSliceWinRule) {
    val updated = settings.value.copy(winRule = winRule)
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
    viewModelScope.launch { repo.saveFruitSliceSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FruitSliceSettings) {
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

  fun onSliceSegment(isP1: Boolean, x0: Float, y0: Float, x1: Float, y1: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<FruitSliceSoundEvent>()
    engine.sliceSegment(isP1, x0, y0, x1, y1, ev)
    dispatchEvents(ev)
    checkVictory()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FruitSliceEngine.FIXED_DT) {
      if (engine.step(FruitSliceEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FruitSliceEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkVictory()
  }

  private fun checkVictory() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      val bestScore = max(snap.p1Score, snap.p2Score)
      viewModelScope.launch {
        repo.recordFruitSliceResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = bestScore,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<FruitSliceSoundEvent>) {
    for (ev in events) {
      when (ev) {
        FruitSliceSoundEvent.BLADE_WHOOSH -> soundEngine.playBladeWhoosh()
        FruitSliceSoundEvent.FRUIT_SPLAT -> {
          soundEngine.playFruitSplat(isComboOrGold = false)
          hapticEngine.tickShot()
        }
        FruitSliceSoundEvent.COMBO_OR_GOLD_SPLAT -> {
          soundEngine.playFruitSplat(isComboOrGold = true)
          hapticEngine.paddleBounce(0.85f)
        }
        FruitSliceSoundEvent.BOMB_BOOM -> {
          soundEngine.playBombFuseBoom()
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
