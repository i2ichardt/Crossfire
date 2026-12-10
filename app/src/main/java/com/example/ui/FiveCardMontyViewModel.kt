package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.FiveCardMontySettings
import com.example.model.FiveCardMontyStats
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.MontyMatchFormat
import com.example.model.MontyPaletteId
import com.example.model.MontyTurnMode
import com.example.model.MontyVariant
import com.example.monty.FiveCardMontyEngine
import com.example.monty.FiveCardMontySnapshot
import com.example.monty.MontySoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FiveCardMontyViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<FiveCardMontySettings> =
    repo.fiveCardMontySettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FiveCardMontySettings(),
    )

  val stats: StateFlow<FiveCardMontyStats> =
    repo.fiveCardMontyStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = FiveCardMontyStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = FiveCardMontyEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<FiveCardMontySnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<MontySoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.fiveCardMontySettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: FiveCardMontySettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveFiveCardMontySettings(newSettings) }
  }

  fun updateLivePalette(paletteId: MontyPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveTurnMode(turnMode: MontyTurnMode) {
    updateSettings(settings.value.copy(turnMode = turnMode))
  }

  fun updateLiveFormat(format: MontyMatchFormat) {
    val updated = settings.value.copy(matchFormat = format)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveVariant(variant: MontyVariant) {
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
    viewModelScope.launch { repo.saveFiveCardMontySettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: FiveCardMontySettings) {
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

  fun onPickSlot(slotIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<MontySoundEvent>()
    engine.pickSlot(slotIndex, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= FiveCardMontyEngine.FIXED_DT) {
      if (engine.step(FiveCardMontyEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= FiveCardMontyEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkMatchEnd()
  }

  private fun checkMatchEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val wSeat = snap.winnerSeat
    if (wSeat != null && _screenState.value == MatchScreen.PLAYING) {
      val winner = snap.players.firstOrNull { it.seatIndex == wSeat }
      soundEngine.playGoalFanfare(byP1 = winner?.isP1 == true)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordFiveCardMontyResult(
          winnerIsP1 = winner?.isP1 == true,
          winnerIsHumanP2 = winner?.isHumanP2 == true,
          eliminationsInMatch = snap.eliminationsCount,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<MontySoundEvent>) {
    for (ev in events) {
      when (ev) {
        MontySoundEvent.CARD_DEAL -> soundEngine.playMemoryFlip()
        MontySoundEvent.SWAP_WHOOSH -> soundEngine.playMontyShuffleWhoosh()
        MontySoundEvent.PICK_SAFE -> {
          soundEngine.playMemoryMatch(1)
          hapticEngine.tickBearingClack()
        }
        MontySoundEvent.PICK_QUEEN -> {
          soundEngine.playMontyQueenReveal()
          hapticEngine.paddleBounce(0.75f)
        }
        MontySoundEvent.PICK_SKULL -> {
          soundEngine.playMontySkullTrap()
          hapticEngine.paddleBounce(0.95f)
        }
        MontySoundEvent.PLAYER_ELIMINATED -> {
          soundEngine.playReleaseBuzzer()
          hapticEngine.goalCelebration()
        }
        MontySoundEvent.WINNER_CROWNED -> soundEngine.playCheckeredFlag()
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
