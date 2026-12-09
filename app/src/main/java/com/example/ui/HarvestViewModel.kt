package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.harvest.CropKind
import com.example.harvest.FarmTool
import com.example.harvest.HarvestEngine
import com.example.harvest.HarvestSnapshot
import com.example.harvest.HarvestSoundEvent
import com.example.model.GameMode
import com.example.model.HarvestPaletteId
import com.example.model.HarvestSettings
import com.example.model.HarvestStats
import com.example.model.HarvestVariant
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HarvestViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<HarvestSettings> =
    repo.harvestSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = HarvestSettings(),
    )

  val stats: StateFlow<HarvestStats> =
    repo.harvestStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = HarvestStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = HarvestEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<HarvestSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<HarvestSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.harvestSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: HarvestSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveHarvestSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: HarvestPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: HarvestVariant) {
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
    viewModelScope.launch { repo.saveHarvestSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: HarvestSettings) {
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

  fun onSelectP1Seed(crop: CropKind) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.selectP1Seed(crop)
    _snapshot.value = engine.snapshot
  }

  fun onSelectP2Tool(tool: FarmTool) {
    if (_screenState.value != MatchScreen.PLAYING || settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.selectP2Tool(tool)
    _snapshot.value = engine.snapshot
  }

  fun onRefillWater() {
    if (_screenState.value != MatchScreen.PLAYING || settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<HarvestSoundEvent>()
    engine.refillWaterTank(ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onTapPlot(index: Int, asP2: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<HarvestSoundEvent>()
    if (asP2 && settings.value.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      engine.p2TapPlot(index, ev)
    } else {
      engine.p1TapPlot(index, ev)
    }
    dispatchEvents(ev)
    checkHarvestEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= HarvestEngine.FIXED_DT) {
      if (engine.step(HarvestEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= HarvestEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkHarvestEnd()
  }

  private fun checkHarvestEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val cleared = snap.harvestCleared
    if (cleared != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = cleared)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordHarvestResult(
          quotasClearedInMatch = snap.quotasCleared,
          cropsHarvested = snap.totalHarvested,
          score = snap.score,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<HarvestSoundEvent>) {
    for (ev in events) {
      when (ev) {
        HarvestSoundEvent.PLANT_SEED -> {
          soundEngine.playMineDig()
          hapticEngine.tickShot()
        }
        HarvestSoundEvent.WATER_POUR -> soundEngine.playFarmWater()
        HarvestSoundEvent.SHOO_CROW -> {
          soundEngine.playFlickSwipe(0.6f)
          hapticEngine.tickShot()
        }
        HarvestSoundEvent.HARVEST_CROP -> {
          soundEngine.playFarmHarvest()
          hapticEngine.paddleBounce(0.75f)
        }
        HarvestSoundEvent.QUOTA_CLEARED -> {
          soundEngine.playPuzzleSolve()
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
