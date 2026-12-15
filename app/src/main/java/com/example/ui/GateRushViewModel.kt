package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.gaterush3d.GateRushEngine
import com.example.gaterush3d.GateRushSnapshot
import com.example.gaterush3d.GateRushSoundEvent
import com.example.model.GameMode
import com.example.model.GateRushCourseLength
import com.example.model.GateRushPaletteId
import com.example.model.GateRushSettings
import com.example.model.GateRushStats
import com.example.model.GateRushVariant
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GateRushViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<GateRushSettings> =
    repo.gateRushSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = GateRushSettings(),
    )

  val stats: StateFlow<GateRushStats> =
    repo.gateRushStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = GateRushStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = GateRushEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<GateRushSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<GateRushSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.gateRushSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: GateRushSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveGateRushSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: GateRushPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: GateRushVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveCourseLength(courseLength: GateRushCourseLength) {
    val updated = settings.value.copy(courseLength = courseLength)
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
    viewModelScope.launch { repo.saveGateRushSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: GateRushSettings) {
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

  fun onMoveInput(isP1: Boolean, moveAxis: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setPlayerMoveInput(isP1, moveAxis)
  }

  fun onDirectTargetX(isP1: Boolean, targetX: Float?) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setPlayerDirectTargetX(isP1, targetX)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= GateRushEngine.FIXED_DT) {
      if (engine.step(GateRushEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= GateRushEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winnerIsP1 = snap.winnerIsP1
    if (winnerIsP1 != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      val peakArmy = maxOf(snap.p1.units, snap.p2.units)
      viewModelScope.launch {
        repo.recordGateRushResult(
          winnerIsP1 = winnerIsP1,
          gameMode = settings.value.gameMode,
          peakArmyCount = peakArmy,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<GateRushSoundEvent>) {
    var bossHitPlayed = false
    for (ev in events) {
      when (ev) {
        GateRushSoundEvent.GATE_GOOD -> {
          soundEngine.playGateGood()
          hapticEngine.tickBearingClack()
        }
        GateRushSoundEvent.GATE_BAD -> {
          soundEngine.playGateBad()
          hapticEngine.heavyImpact()
        }
        GateRushSoundEvent.GATE_STICK_UPGRADE -> {
          soundEngine.playUpgradeDraftReady()
          hapticEngine.tickShot()
        }
        GateRushSoundEvent.SPIKE_HIT -> {
          soundEngine.playGateBad()
          hapticEngine.heavyImpact()
        }
        GateRushSoundEvent.BOSS_HIT -> if (!bossHitPlayed) {
          bossHitPlayed = true
          soundEngine.playSwordSlash()
        }
        GateRushSoundEvent.BOSS_SLAM -> {
          soundEngine.playKingDamaged()
          hapticEngine.heavyImpact()
        }
        GateRushSoundEvent.BOSS_DEFEATED -> {
          soundEngine.playPuzzleSolve()
          hapticEngine.goalCelebration()
        }
        GateRushSoundEvent.CLASH_HIT -> {
          soundEngine.playSwordSlash()
          hapticEngine.tickBearingClack()
        }
        GateRushSoundEvent.PLAYER_ELIMINATED -> {
          soundEngine.playMontySkullTrap()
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
