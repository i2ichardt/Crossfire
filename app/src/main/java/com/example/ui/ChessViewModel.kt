package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.chess.ChessEndReason
import com.example.chess.ChessEngine
import com.example.chess.ChessPieceType
import com.example.chess.ChessSnapshot
import com.example.chess.ChessSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.ChessPaletteId
import com.example.model.ChessSettings
import com.example.model.ChessStats
import com.example.model.ChessTimeControl
import com.example.model.ChessTurnView
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChessViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<ChessSettings> =
    repo.chessSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ChessSettings(),
    )

  val stats: StateFlow<ChessStats> =
    repo.chessStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ChessStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = ChessEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<ChessSnapshot> = _snapshot.asStateFlow()

  private var cpuJob: Job? = null
  private var resultRecorded = false

  init {
    viewModelScope.launch {
      repo.chessSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
        _snapshot.value = engine.snapshot
      }
    }
  }

  fun updateSettings(newSettings: ChessSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    _snapshot.value = engine.snapshot
    viewModelScope.launch { repo.saveChessSettings(newSettings) }
  }

  fun updateLiveTimeControl(tc: ChessTimeControl) {
    val updated = settings.value.copy(timeControl = tc)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveTurnView(tv: ChessTurnView) {
    updateSettings(settings.value.copy(turnView = tv))
  }

  fun updateLivePalette(pal: ChessPaletteId) {
    updateSettings(settings.value.copy(paletteId = pal))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveChessSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: ChessSettings) {
    cpuJob?.cancel()
    resultRecorded = false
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
      maybeScheduleCpuMove()
    }
  }

  fun returnToLobby() {
    cpuJob?.cancel()
    _screenState.value = MatchScreen.LOBBY
  }

  fun onTapSquare(square: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val events = mutableListOf<ChessSoundEvent>()
    engine.tapSquare(square, events)
    dispatchEvents(events)
    syncAndCheckEnd()
    maybeScheduleCpuMove()
  }

  fun onChoosePromotion(pieceType: ChessPieceType) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val events = mutableListOf<ChessSoundEvent>()
    engine.choosePromotion(pieceType, events)
    dispatchEvents(events)
    syncAndCheckEnd()
    maybeScheduleCpuMove()
  }

  fun onCancelPromotion() {
    engine.cancelPromotion()
    _snapshot.value = engine.snapshot
  }

  fun onUndoMove() {
    if (_screenState.value != MatchScreen.PLAYING) return
    cpuJob?.cancel()
    if (engine.undoLastMove()) {
      soundEngine.playChessMove()
      hapticEngine.tickBearingClack()
      _snapshot.value = engine.snapshot
    }
  }

  fun onResign() {
    if (_screenState.value != MatchScreen.PLAYING && _screenState.value != MatchScreen.PAUSED) return
    cpuJob?.cancel()
    engine.resignCurrentPlayer()
    syncAndCheckEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    if (engine.tickClock(clamped)) {
      syncAndCheckEnd()
    } else {
      _snapshot.value = engine.snapshot
    }
  }

  private fun maybeScheduleCpuMove() {
    if (_screenState.value != MatchScreen.PLAYING) return
    val task = engine.createAiSearchTask() ?: return
    if (cpuJob?.isActive == true) return
    engine.setCpuThinking(true)
    _snapshot.value = engine.snapshot

    cpuJob =
      viewModelScope.launch {
        val (boardCopy, difficulty) = task
        val startMs = System.currentTimeMillis()
        val chosen =
          withContext(Dispatchers.Default) {
            ChessEngine.computeBestMove(boardCopy, difficulty)
          }
        val elapsed = System.currentTimeMillis() - startMs
        val targetDelayMs = 360L
        if (elapsed < targetDelayMs) delay(targetDelayMs - elapsed)

        if (_screenState.value != MatchScreen.PLAYING) {
          engine.setCpuThinking(false)
          _snapshot.value = engine.snapshot
          return@launch
        }
        val events = mutableListOf<ChessSoundEvent>()
        if (chosen != null) {
          engine.applyCpuMove(chosen, events)
        } else {
          engine.setCpuThinking(false)
        }
        dispatchEvents(events)
        syncAndCheckEnd()
      }
  }

  private fun syncAndCheckEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    if ((snap.winnerIsWhite != null || snap.isDraw) && !resultRecorded) {
      resultRecorded = true
      if (snap.winnerIsWhite != null) {
        soundEngine.playGoalFanfare(byP1 = snap.winnerIsWhite)
        hapticEngine.goalCelebration()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordChessResult(
          winnerIsWhite = snap.winnerIsWhite,
          isDraw = snap.isDraw,
          isCheckmate = snap.endReason == ChessEndReason.CHECKMATE,
          gameMode = settings.value.gameMode,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<ChessSoundEvent>) {
    for (ev in events) {
      when (ev) {
        ChessSoundEvent.MOVE, ChessSoundEvent.CASTLE -> {
          soundEngine.playChessMove()
          hapticEngine.tickBearingClack()
        }
        ChessSoundEvent.CAPTURE, ChessSoundEvent.PROMOTION -> {
          soundEngine.playChessCapture()
          hapticEngine.heavyImpact()
        }
        ChessSoundEvent.CHECK -> {
          soundEngine.playChessCheck()
          hapticEngine.heavyImpact()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    cpuJob?.cancel()
    soundEngine.release()
  }
}
