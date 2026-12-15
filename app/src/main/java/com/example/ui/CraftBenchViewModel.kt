package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.craftbench.CraftBenchEngine
import com.example.craftbench.CraftBenchSnapshot
import com.example.craftbench.CraftMaterial
import com.example.craftbench.CraftSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.CraftBenchSettings
import com.example.model.CraftBenchStats
import com.example.model.CraftHintMode
import com.example.model.CraftOrderCount
import com.example.model.CraftPaletteId
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CraftBenchViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<CraftBenchSettings> =
    repo.craftBenchSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CraftBenchSettings(),
    )

  val stats: StateFlow<CraftBenchStats> =
    repo.craftBenchStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CraftBenchStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = CraftBenchEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<CraftBenchSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<CraftSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.craftBenchSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: CraftBenchSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveCraftBenchSettings(newSettings) }
  }

  fun updateLiveHintMode(mode: CraftHintMode) {
    updateSettings(settings.value.copy(hintMode = mode))
  }

  fun updateLiveOrderCount(count: CraftOrderCount) {
    val updated = settings.value.copy(orderCount = count)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLivePalette(pal: CraftPaletteId) {
    updateSettings(settings.value.copy(paletteId = pal))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveCraftBenchSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: CraftBenchSettings) {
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

  fun onPlaceMaterial(isP1: Boolean, slotIndex: Int, material: CraftMaterial) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<CraftSoundEvent>()
    engine.placeMaterial(isP1, slotIndex, material, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onMoveSlot(isP1: Boolean, fromSlot: Int, toSlot: Int?) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<CraftSoundEvent>()
    engine.moveSlot(isP1, fromSlot, toSlot, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onClearSlot(isP1: Boolean, slotIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<CraftSoundEvent>()
    engine.clearSlot(isP1, slotIndex, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onClearBench(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<CraftSoundEvent>()
    engine.clearBench(isP1, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onAttemptCraft(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<CraftSoundEvent>()
    engine.attemptCraft(isP1, ev)
    dispatchEvents(ev)
    checkEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= CraftBenchEngine.FIXED_DT) {
      if (engine.step(CraftBenchEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= CraftBenchEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkEnd()
  }

  private fun checkEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordCraftBenchResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          itemsCraftedInMatch = snap.p1.currentOrderIndex + snap.p2.currentOrderIndex,
          elapsedSec = snap.elapsedSec.toInt().coerceAtLeast(1),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<CraftSoundEvent>) {
    for (ev in events) {
      when (ev) {
        CraftSoundEvent.PLACE_ITEM -> {
          soundEngine.playCraftPlace()
          hapticEngine.tickBearingClack()
        }
        CraftSoundEvent.REMOVE_ITEM -> {
          soundEngine.playChessMove()
          hapticEngine.tickBearingClack()
        }
        CraftSoundEvent.CRAFT_SUCCESS -> {
          soundEngine.playCraftSuccess()
          hapticEngine.heavyImpact()
        }
        CraftSoundEvent.CRAFT_WRONG -> {
          soundEngine.playGateBad()
          hapticEngine.paddleBounce(0.4f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
