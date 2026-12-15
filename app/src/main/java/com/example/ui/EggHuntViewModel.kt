package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.egghunt.EggHuntEngine
import com.example.egghunt.EggHuntSnapshot
import com.example.egghunt.EggHuntSoundEvent
import com.example.model.EggHuntCount
import com.example.model.EggHuntPaletteId
import com.example.model.EggHuntSettings
import com.example.model.EggHuntStats
import com.example.model.EggHuntVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EggHuntViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<EggHuntSettings> =
    repo.eggHuntSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = EggHuntSettings(),
    )

  val stats: StateFlow<EggHuntStats> =
    repo.eggHuntStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = EggHuntStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = EggHuntEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<EggHuntSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<EggHuntSoundEvent>(10)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.eggHuntSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: EggHuntSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveEggHuntSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: EggHuntPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: EggHuntVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveEggCount(eggCount: EggHuntCount) {
    val updated = settings.value.copy(eggCount = eggCount)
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
    viewModelScope.launch { repo.saveEggHuntSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: EggHuntSettings) {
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

  fun onMoveInput(isP1: Boolean, dx: Float, dy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setPlayerInput(isP1, dx, dy)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= EggHuntEngine.FIXED_DT) {
      if (engine.step(EggHuntEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= EggHuntEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winnerIsP1 = snap.winnerIsP1
    if (winnerIsP1 != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      val totalFound = snap.p1.eggsCollected + snap.p2.eggsCollected
      val bestHaul = maxOf(snap.p1.eggsCollected, snap.p2.eggsCollected)
      viewModelScope.launch {
        repo.recordEggHuntResult(
          winnerIsP1 = winnerIsP1,
          gameMode = settings.value.gameMode,
          totalEggsFoundInMatch = totalFound,
          bestPlayerHaulInMatch = bestHaul,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<EggHuntSoundEvent>) {
    var revealedPlayed = false
    var hotPlayed = false
    for (ev in events) {
      when (ev) {
        EggHuntSoundEvent.EGG_REVEALED -> if (!revealedPlayed) {
          revealedPlayed = true
          soundEngine.playEggReveal()
        }
        EggHuntSoundEvent.EGG_COLLECTED -> {
          soundEngine.playEggCollect(isGolden = false)
          hapticEngine.tickShot()
        }
        EggHuntSoundEvent.GOLDEN_EGG_COLLECTED -> {
          soundEngine.playEggCollect(isGolden = true)
          hapticEngine.goalCelebration()
        }
        EggHuntSoundEvent.BOOST_COLLECTED -> {
          soundEngine.playMemoryMatch(2)
          hapticEngine.tickShot()
        }
        EggHuntSoundEvent.PROXIMITY_HOT -> if (!hotPlayed) {
          hotPlayed = true
          soundEngine.playProximityHot()
          hapticEngine.tickBearingClack()
        }
        EggHuntSoundEvent.OVERTIME_TRIGGERED -> {
          soundEngine.playUpgradeDraftReady()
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
