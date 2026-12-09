package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SolitaireDrawMode
import com.example.model.SolitairePaletteId
import com.example.model.SolitaireSettings
import com.example.model.SolitaireStats
import com.example.solitaire.SolitaireEngine
import com.example.solitaire.SolitaireRaceSnapshot
import com.example.solitaire.SolitaireSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class SolitaireViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SolitaireSettings> =
    repo.solitaireSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SolitaireSettings(),
    )

  val stats: StateFlow<SolitaireStats> =
    repo.solitaireStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SolitaireStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = SolitaireEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SolitaireRaceSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SolitaireSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.solitaireSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SolitaireSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSolitaireSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: SolitairePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveDrawMode(drawMode: SolitaireDrawMode) {
    val updated = settings.value.copy(drawMode = drawMode)
    updateSettings(updated)
    engine.resetMatch(updated)
    _snapshot.value = engine.snapshot
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveSolitaireSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(matchSettings: SolitaireSettings) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(matchSettings)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING) {
      _screenState.value = MatchScreen.PAUSED
    }
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    _screenState.value = MatchScreen.LOBBY
  }

  fun onTapStock(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.tapStock(isP1, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onTapWaste(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.tapWaste(isP1, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onTapFoundation(isP1: Boolean, suitIdx: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.tapFoundation(isP1, suitIdx, frameEvents)
    dispatchEvents(frameEvents)
    checkVictoryTransition()
  }

  fun onTapTableau(isP1: Boolean, col: Int, cardIdx: Int?) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.tapTableau(isP1, col, cardIdx, frameEvents)
    dispatchEvents(frameEvents)
    checkVictoryTransition()
  }

  fun onDropToFoundation(isP1: Boolean, source: com.example.solitaire.CardSelection, suitIdx: Int): Boolean {
    if (_screenState.value != MatchScreen.PLAYING) return false
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return false
    frameEvents.clear()
    val moved = engine.dropToFoundation(isP1, source, suitIdx, frameEvents)
    if (moved) {
      dispatchEvents(frameEvents)
      checkVictoryTransition()
    }
    return moved
  }

  fun onDropToTableau(isP1: Boolean, source: com.example.solitaire.CardSelection, destCol: Int): Boolean {
    if (_screenState.value != MatchScreen.PLAYING) return false
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return false
    frameEvents.clear()
    val moved = engine.dropToTableau(isP1, source, destCol, frameEvents)
    if (moved) {
      dispatchEvents(frameEvents)
      checkVictoryTransition()
    }
    return moved
  }

  fun onAutoFinish(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.triggerAutoFinish(isP1)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= SolitaireEngine.FIXED_DT) {
      if (engine.step(SolitaireEngine.FIXED_DT, frameEvents)) {
        break
      }
      accumulatorSec -= SolitaireEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkVictoryTransition()
  }

  private fun checkVictoryTransition() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordSolitaireResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          clearTimeSec = snap.elapsedSec.roundToInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SolitaireSoundEvent>) {
    for (ev in events) {
      when (ev) {
        SolitaireSoundEvent.CardFlip -> {
          soundEngine.playCardFlip()
          hapticEngine.tickBearingClack()
        }
        SolitaireSoundEvent.CardPlace -> {
          soundEngine.playCardPlace()
          hapticEngine.tickShot()
        }
        SolitaireSoundEvent.FoundationUp -> {
          soundEngine.playFoundationUp()
          hapticEngine.tickShot()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
