package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.derby.DerbyEngine
import com.example.derby.DerbySnapshot
import com.example.derby.DerbySoundEvent
import com.example.model.DerbyPaletteId
import com.example.model.DerbySettings
import com.example.model.DerbyStats
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class DerbyViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<DerbySettings> =
    repo.derbySettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = DerbySettings(),
    )

  val stats: StateFlow<DerbyStats> =
    repo.derbyStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = DerbyStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = DerbyEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<DerbySnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<DerbySoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.derbySettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: DerbySettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveDerbySettings(newSettings) }
  }

  fun updateLivePalette(paletteId: DerbyPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveDerbySettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: DerbySettings) {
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

  fun onSelectHorse(isP1: Boolean, horseIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.selectHorse(isP1, horseIndex)
    _snapshot.value = engine.snapshot
  }

  fun onSelectWager(isP1: Boolean, amount: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.selectWager(isP1, amount)
    _snapshot.value = engine.snapshot
  }

  fun onLockBet(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<DerbySoundEvent>()
    engine.lockBet(isP1, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= DerbyEngine.FIXED_DT) {
      if (engine.step(DerbyEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= DerbyEngine.FIXED_DT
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
      val bestBank = max(snap.p1.bankroll, snap.p2.bankroll)
      viewModelScope.launch {
        repo.recordDerbyResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          bestBankroll = bestBank,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<DerbySoundEvent>) {
    for (ev in events) {
      when (ev) {
        DerbySoundEvent.GATE_BELL -> {
          soundEngine.playDerbyGateBell()
          hapticEngine.tickShot()
        }
        DerbySoundEvent.BET_LOCKED -> {
          soundEngine.playDerbyBetLock()
          hapticEngine.tickShot()
        }
        DerbySoundEvent.RACE_FINISH -> {
          soundEngine.playGalleryBellHit(isGolden = true)
          hapticEngine.paddleBounce(0.8f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
