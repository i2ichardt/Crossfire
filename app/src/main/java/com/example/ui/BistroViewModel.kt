package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.bistro.BistroEngine
import com.example.bistro.BistroSnapshot
import com.example.bistro.BistroSoundEvent
import com.example.bistro.KitchenItem
import com.example.data.PreferencesRepository
import com.example.model.BistroPaletteId
import com.example.model.BistroSettings
import com.example.model.BistroStats
import com.example.model.BistroVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BistroViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  private val _settings = MutableStateFlow(BistroSettings())
  val settings: StateFlow<BistroSettings> = _settings.asStateFlow()

  val stats: StateFlow<BistroStats> =
    repo.bistroStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BistroStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = BistroEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<BistroSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<BistroSoundEvent>(8)
  private var accumulatorSec = 0f
  private var hasLocalOverride = false

  init {
    viewModelScope.launch {
      repo.bistroSettingsFlow.collect { s ->
        if (!hasLocalOverride) {
          _settings.value = s
          soundEngine.enabled = s.soundEnabled
          hapticEngine.enabled = s.hapticsEnabled
          engine.updateLiveSettings(s)
          _snapshot.value = engine.snapshot
        }
      }
    }
  }

  fun updateSettings(newSettings: BistroSettings) {
    hasLocalOverride = true
    _settings.value = newSettings
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    _snapshot.value = engine.snapshot
    viewModelScope.launch { repo.saveBistroSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: BistroPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: BistroVariant) {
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
    hasLocalOverride = true
    val updated = _settings.value.copy(gameMode = mode)
    _settings.value = updated
    viewModelScope.launch { repo.saveBistroSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(_settings.value)
  }

  private fun startNewMatch(s: BistroSettings) {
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

  fun onP2Grab(item: KitchenItem) {
    if (_screenState.value != MatchScreen.PLAYING || settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<BistroSoundEvent>()
    engine.p2GrabItem(item, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onP2Grill() {
    if (_screenState.value != MatchScreen.PLAYING || settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<BistroSoundEvent>()
    engine.p2InteractGrill(ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onP1Grab(item: KitchenItem) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.p1GrabItem(item)
    hapticEngine.tickShot()
    _snapshot.value = engine.snapshot
  }

  fun onP1Grill() {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<BistroSoundEvent>()
    engine.p1InteractGrill(ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onP1Chop(raw: KitchenItem) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<BistroSoundEvent>()
    engine.p1InteractChop(raw, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onInteractPass(isP1: Boolean, slotIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && _settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.interactPassSlot(isP1, slotIndex)
    _snapshot.value = engine.snapshot
  }

  fun onAddToPlate(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && _settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.addToPlate(isP1)
    hapticEngine.tickShot()
    _snapshot.value = engine.snapshot
  }

  fun onClearHandOrPlate(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && _settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.clearHeldOrPlate(isP1)
    _snapshot.value = engine.snapshot
  }

  fun onClearHeldOnly(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && _settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.clearHeldOnly(isP1)
    _snapshot.value = engine.snapshot
  }

  fun onClearPlateOnly() {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.clearPlateOnly()
    _snapshot.value = engine.snapshot
  }

  fun onServePlate() {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<BistroSoundEvent>()
    engine.servePlate(ev)
    dispatchEvents(ev)
    checkShiftEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= BistroEngine.FIXED_DT) {
      if (engine.step(BistroEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= BistroEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkShiftEnd()
  }

  private fun checkShiftEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val cleared = snap.shiftCleared
    if (cleared != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = cleared)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordBistroResult(
          shiftCleared = cleared,
          ordersServed = snap.ordersServed,
          score = snap.score,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<BistroSoundEvent>) {
    for (ev in events) {
      when (ev) {
        BistroSoundEvent.CHOP_SLICE -> {
          soundEngine.playKitchenChop()
          hapticEngine.tickShot()
        }
        BistroSoundEvent.GRILL_SIZZLE -> soundEngine.playKitchenSizzle()
        BistroSoundEvent.SERVE_BELL -> {
          soundEngine.playKitchenServeBell()
          hapticEngine.paddleBounce(0.85f)
        }
        BistroSoundEvent.TICKET_EXPIRE -> {
          soundEngine.playGalleryPenalty()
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
