package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.ScratchDeckTheme
import com.example.model.ScratchPaletteId
import com.example.model.ScratchRaceSettings
import com.example.model.ScratchRaceStats
import com.example.scratchrace.ScratchRaceEngine
import com.example.scratchrace.ScratchRaceSnapshot
import com.example.scratchrace.ScratchSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScratchRaceViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<ScratchRaceSettings> =
    repo.scratchRaceSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ScratchRaceSettings(),
    )

  val stats: StateFlow<ScratchRaceStats> =
    repo.scratchRaceStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ScratchRaceStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = ScratchRaceEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<ScratchRaceSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<ScratchSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.scratchRaceSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: ScratchRaceSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveScratchRaceSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: ScratchPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveDeck(deckTheme: ScratchDeckTheme) {
    val updated = settings.value.copy(deckTheme = deckTheme)
    updateSettings(updated)
    if (_screenState.value != MatchScreen.LOBBY) {
      startNewMatch(updated)
    }
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveScratchRaceSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: ScratchRaceSettings) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(s)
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

  fun onScratchCell(isP1: Boolean, cellIdx: Int, amount: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.scratchCell(isP1, cellIdx, amount, frameEvents)
    dispatchEvents(frameEvents)
    checkVictory()
  }

  fun onScratchPoint(isP1: Boolean, cellIdx: Int, localX: Float, localY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.scratchAtPoint(isP1, cellIdx, localX, localY, events = frameEvents)
    dispatchEvents(frameEvents)
    checkVictory()
  }

  fun onNextTicket(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    if (engine.nextTicket(isP1, frameEvents)) {
      dispatchEvents(frameEvents)
      _snapshot.value = engine.snapshot
    }
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= ScratchRaceEngine.FIXED_DT) {
      if (engine.step(ScratchRaceEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= ScratchRaceEngine.FIXED_DT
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
      viewModelScope.launch {
        repo.recordScratchRaceResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          ticketsScratchedInMatch = snap.p1Ticket.ticketNumber + snap.p2Ticket.ticketNumber,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<ScratchSoundEvent>) {
    for (ev in events) {
      when (ev) {
        ScratchSoundEvent.FOIL_SCRATCH -> {
          soundEngine.playScratchShhh()
          hapticEngine.tickBearingClack()
        }
        ScratchSoundEvent.DUD_FLIP -> {
          soundEngine.playTicketDudFlip()
          hapticEngine.tickShot()
        }
        ScratchSoundEvent.TICKET_WINNER -> {
          soundEngine.playTicketWinnerFanfare()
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
