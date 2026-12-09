package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.colornumber.ColorNumberEngine
import com.example.colornumber.ColorNumberSnapshot
import com.example.colornumber.ColorNumberSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.ColorArtTemplate
import com.example.model.ColorNumberPaletteId
import com.example.model.ColorNumberSettings
import com.example.model.ColorNumberStats
import com.example.model.ColorNumberVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ColorNumberViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<ColorNumberSettings> =
    repo.colorNumberSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ColorNumberSettings(),
    )

  val stats: StateFlow<ColorNumberStats> =
    repo.colorNumberStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ColorNumberStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = ColorNumberEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<ColorNumberSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<ColorNumberSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.colorNumberSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: ColorNumberSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveColorNumberSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: ColorNumberPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: ColorNumberVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveTemplate(template: ColorArtTemplate) {
    val updated = settings.value.copy(template = template)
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
    viewModelScope.launch { repo.saveColorNumberSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: ColorNumberSettings) {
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

  fun onSelectColor(isP1: Boolean, colorNumber: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.selectColor(isP1, colorNumber)
    _snapshot.value = engine.snapshot
  }

  fun onPaintCell(isP1: Boolean, cellIndex: Int, isDragStroke: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<ColorNumberSoundEvent>()
    engine.paintCell(isP1, cellIndex, isDragStroke, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= ColorNumberEngine.FIXED_DT) {
      if (engine.step(ColorNumberEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= ColorNumberEngine.FIXED_DT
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
      val cellsTotal = snap.p1Painter.paintedCount + snap.p2Painter.paintedCount
      viewModelScope.launch {
        repo.recordColorNumberResult(
          variant = snap.variant,
          winnerIsP1 = w,
          gameMode = settings.value.gameMode,
          cellsPaintedInMatch = cellsTotal,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<ColorNumberSoundEvent>) {
    for (ev in events) {
      when (ev) {
        ColorNumberSoundEvent.PAINT_POP -> {
          soundEngine.playPaintPop()
          hapticEngine.tickBearingClack()
        }
        ColorNumberSoundEvent.COLOR_COMPLETE -> {
          soundEngine.playColorComplete()
          hapticEngine.paddleBounce(0.8f)
        }
        ColorNumberSoundEvent.WRONG_TAP -> {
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
