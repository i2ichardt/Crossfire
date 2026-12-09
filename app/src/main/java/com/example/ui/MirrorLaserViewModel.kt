package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.mirrorlaser.MirrorLaserEngine
import com.example.mirrorlaser.MirrorLaserSnapshot
import com.example.mirrorlaser.MirrorSoundEvent
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.MirrorGridSize
import com.example.model.MirrorLaserPaletteId
import com.example.model.MirrorLaserSettings
import com.example.model.MirrorLaserStats
import com.example.model.MirrorLaserVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MirrorLaserViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<MirrorLaserSettings> =
    repo.mirrorLaserSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MirrorLaserSettings(),
    )

  val stats: StateFlow<MirrorLaserStats> =
    repo.mirrorLaserStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MirrorLaserStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = MirrorLaserEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<MirrorLaserSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<MirrorSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.mirrorLaserSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: MirrorLaserSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveMirrorLaserSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: MirrorLaserPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: MirrorLaserVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveGridSize(gridSize: MirrorGridSize) {
    val updated = settings.value.copy(gridSize = gridSize)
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
    viewModelScope.launch { repo.saveMirrorLaserSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: MirrorLaserSettings) {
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

  fun onTapCell(isP1: Boolean, cellIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<MirrorSoundEvent>()
    engine.tapCell(isP1, cellIndex, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= MirrorLaserEngine.FIXED_DT) {
      if (engine.step(MirrorLaserEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= MirrorLaserEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkMatchEnd()
  }

  private fun checkMatchEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val w = snap.winnerIsP1
    if (w != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = w)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordMirrorLaserResult(
          winnerIsP1 = w,
          gameMode = settings.value.gameMode,
          beamsSolvedInMatch = snap.totalSolved,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<MirrorSoundEvent>) {
    for (ev in events) {
      when (ev) {
        MirrorSoundEvent.MIRROR_FLIP -> {
          soundEngine.playMirrorFlip()
          hapticEngine.tickBearingClack()
        }
        MirrorSoundEvent.BEAM_GOAL -> {
          soundEngine.playLaserGoal()
          hapticEngine.paddleBounce(0.9f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
