package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.dotlink.DotLinkEngine
import com.example.dotlink.DotLinkRaceSnapshot
import com.example.dotlink.DotLinkSoundEvent
import com.example.model.BoardPaletteId
import com.example.model.DotLinkSettings
import com.example.model.DotLinkStats
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DotLinkViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<DotLinkSettings> =
    repo.dotLinkSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = DotLinkSettings(),
    )

  val stats: StateFlow<DotLinkStats> =
    repo.dotLinkStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = DotLinkStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = DotLinkEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<DotLinkRaceSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<DotLinkSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.dotLinkSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: DotLinkSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveDotLinkSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: BoardPaletteId) {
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
    viewModelScope.launch { repo.saveDotLinkSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: DotLinkSettings) {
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

  fun onStartChain(isP1: Boolean, row: Int, col: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.startChain(isP1, row, col, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onExtendChain(isP1: Boolean, row: Int, col: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.extendChain(isP1, row, col, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onCommitChain(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.commitChain(isP1, frameEvents)
    dispatchEvents(frameEvents)
    checkVictory()
  }

  fun onCancelChain(isP1: Boolean) {
    engine.cancelChain(isP1)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= DotLinkEngine.FIXED_DT) {
      if (engine.step(DotLinkEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= DotLinkEngine.FIXED_DT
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
        repo.recordDotLinkResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          bestChainInMatch = maxOf(snap.p1Board.bestChain, snap.p2Board.bestChain),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<DotLinkSoundEvent>) {
    for (ev in events) {
      when (ev) {
        DotLinkSoundEvent.CHAIN_TICK -> {
          soundEngine.playBearingClack(0.3f)
          hapticEngine.tickBearingClack()
        }
        DotLinkSoundEvent.LINK_POP -> {
          soundEngine.playBoxComplete()
          hapticEngine.tickShot()
        }
        DotLinkSoundEvent.SQUARE_BOMB -> {
          soundEngine.playCheckeredFlag()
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
