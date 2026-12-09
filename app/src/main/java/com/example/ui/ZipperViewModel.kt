package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.ZipperPaletteId
import com.example.model.ZipperSettings
import com.example.model.ZipperStats
import com.example.model.ZipperVariant
import com.example.zipper.ZipperEngine
import com.example.zipper.ZipperSnapshot
import com.example.zipper.ZipperSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ZipperViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<ZipperSettings> =
    repo.zipperSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ZipperSettings(),
    )

  val stats: StateFlow<ZipperStats> =
    repo.zipperStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ZipperStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = ZipperEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<ZipperSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<ZipperSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.zipperSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: ZipperSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveZipperSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: ZipperPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: ZipperVariant) {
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
    viewModelScope.launch { repo.saveZipperSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: ZipperSettings) {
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

  fun onBeginDrag(isP1: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<ZipperSoundEvent>()
    engine.beginDrag(isP1, normX, normY, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onDragMove(isP1: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<ZipperSoundEvent>()
    engine.dragMove(isP1, normX, normY, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun onEndDrag(isP1: Boolean) {
    engine.endDrag(isP1)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= ZipperEngine.FIXED_DT) {
      if (engine.step(ZipperEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= ZipperEngine.FIXED_DT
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
      val totalUnzipped = snap.p1Field.unzippedCount + snap.p2Field.unzippedCount
      viewModelScope.launch {
        repo.recordZipperResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          totalUnzippedInMatch = totalUnzipped,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<ZipperSoundEvent>) {
    for (ev in events) {
      when (ev) {
        ZipperSoundEvent.TOOTH_TICK -> {
          soundEngine.playZipTooth()
          hapticEngine.tickShot()
        }
        ZipperSoundEvent.ZIP_COMPLETE -> {
          soundEngine.playZipComplete()
          hapticEngine.paddleBounce(0.75f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
