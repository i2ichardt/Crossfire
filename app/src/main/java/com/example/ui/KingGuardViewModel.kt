package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.kingguard.KingGuardEngine
import com.example.kingguard.KingGuardSnapshot
import com.example.kingguard.KingGuardSoundEvent
import com.example.model.GameMode
import com.example.model.KingGuardPaletteId
import com.example.model.KingGuardSettings
import com.example.model.KingGuardStats
import com.example.model.KingGuardVariant
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KingGuardViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<KingGuardSettings> =
    repo.kingGuardSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = KingGuardSettings(),
    )

  val stats: StateFlow<KingGuardStats> =
    repo.kingGuardStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = KingGuardStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = KingGuardEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<KingGuardSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<KingGuardSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.kingGuardSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: KingGuardSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveKingGuardSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: KingGuardPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: KingGuardVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewRun(updated)
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveKingGuardSettings(updated) }
    startNewRun(updated)
  }

  fun restartMatch() {
    startNewRun(settings.value)
  }

  private fun startNewRun(s: KingGuardSettings) {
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

  fun onKnightInput(isP1: Boolean, dx: Float, dy: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setKnightInput(isP1, dx, dy)
  }

  fun onPickUpgrade(optionIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<KingGuardSoundEvent>()
    engine.pickUpgrade(optionIndex, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= KingGuardEngine.FIXED_DT) {
      if (engine.step(KingGuardEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= KingGuardEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkRunEnd()
  }

  private fun checkRunEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    if (snap.matchEnded && _screenState.value == MatchScreen.PLAYING) {
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordKingGuardResult(
          victory = snap.coOpVictory,
          killsInRun = snap.killsTotal,
          waveReached = snap.waveNumber,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<KingGuardSoundEvent>) {
    for (ev in events) {
      when (ev) {
        KingGuardSoundEvent.SWORD_SLASH -> soundEngine.playSwordSlash()
        KingGuardSoundEvent.ENEMY_KILL -> soundEngine.playEnemyStomp()
        KingGuardSoundEvent.KING_HIT -> {
          soundEngine.playKingDamaged()
          hapticEngine.paddleBounce(0.6f)
        }
        KingGuardSoundEvent.UPGRADE_READY -> {
          soundEngine.playUpgradeDraftReady()
          hapticEngine.goalCelebration()
        }
        KingGuardSoundEvent.UPGRADE_PICKED -> {
          soundEngine.playMemoryMatch(2)
          hapticEngine.tickBearingClack()
        }
        KingGuardSoundEvent.WAVE_CLEAR -> soundEngine.playWaveUp()
        KingGuardSoundEvent.VICTORY -> {
          soundEngine.playGoalFanfare(byP1 = true)
          hapticEngine.goalCelebration()
        }
        KingGuardSoundEvent.DEFEAT -> {
          soundEngine.playReleaseBuzzer()
          hapticEngine.paddleBounce(1.0f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
