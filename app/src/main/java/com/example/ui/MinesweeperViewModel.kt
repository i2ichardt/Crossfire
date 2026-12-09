package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.minesweeper.MineSoundEvent
import com.example.minesweeper.MinesweeperEngine
import com.example.minesweeper.MinesweeperSnapshot
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.MinesweeperGridSize
import com.example.model.MinesweeperPaletteId
import com.example.model.MinesweeperSettings
import com.example.model.MinesweeperStats
import com.example.model.MinesweeperVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MinesweeperViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<MinesweeperSettings> =
    repo.minesweeperSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MinesweeperSettings(),
    )

  val stats: StateFlow<MinesweeperStats> =
    repo.minesweeperStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MinesweeperStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private val _p1FlagMode = MutableStateFlow(false)
  val p1FlagMode: StateFlow<Boolean> = _p1FlagMode.asStateFlow()

  private val _p2FlagMode = MutableStateFlow(false)
  val p2FlagMode: StateFlow<Boolean> = _p2FlagMode.asStateFlow()

  val engine = MinesweeperEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<MinesweeperSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<MineSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.minesweeperSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: MinesweeperSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveMinesweeperSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: MinesweeperPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: MinesweeperVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveSize(gridSize: MinesweeperGridSize) {
    val updated = settings.value.copy(gridSize = gridSize)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun toggleFlagMode(isP1: Boolean) {
    if (isP1) _p1FlagMode.value = !_p1FlagMode.value
    else _p2FlagMode.value = !_p2FlagMode.value
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveMinesweeperSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: MinesweeperSettings) {
    accumulatorSec = 0f
    _p1FlagMode.value = false
    _p2FlagMode.value = false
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

  fun onCellTap(isP1: Boolean, cellIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val flagMode = if (isP1) _p1FlagMode.value else _p2FlagMode.value
    val ev = mutableListOf<MineSoundEvent>()
    if (flagMode) {
      val cell = (if (isP1) engine.snapshot.p1Board else engine.snapshot.p2Board).cells.getOrNull(cellIndex)
      if (cell != null && !cell.isRevealed) {
        engine.toggleFlag(isP1, cellIndex, ev)
      } else {
        // Tapping an already-revealed number even in flag mode performs smart chord!
        engine.digCell(isP1, cellIndex, ev)
      }
    } else {
      engine.digCell(isP1, cellIndex, ev)
    }
    dispatchEvents(ev)
    checkVictoryAfterAction()
  }

  fun onCellLongPress(isP1: Boolean, cellIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<MineSoundEvent>()
    engine.toggleFlag(isP1, cellIndex, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= MinesweeperEngine.FIXED_DT) {
      if (engine.step(MinesweeperEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= MinesweeperEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkVictoryAfterAction()
  }

  private fun checkVictoryAfterAction() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      val cleared = snap.p1Board.roundsWon + snap.p2Board.roundsWon
      viewModelScope.launch {
        repo.recordMinesweeperResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          boardsClearedInMatch = cleared,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<MineSoundEvent>) {
    for (ev in events) {
      when (ev) {
        MineSoundEvent.DIG_TILE -> soundEngine.playMineDig()
        MineSoundEvent.FLOOD_CLEAR -> {
          soundEngine.playMineFlood()
          hapticEngine.tickShot()
        }
        MineSoundEvent.FLAG_TOGGLE -> {
          soundEngine.playMineFlag()
          hapticEngine.tickShot()
        }
        MineSoundEvent.MINE_EXPLODE -> {
          soundEngine.playMineBoom()
          hapticEngine.heavyImpact()
        }
        MineSoundEvent.BOARD_CLEARED -> {
          soundEngine.playGoalFanfare(byP1 = true)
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
