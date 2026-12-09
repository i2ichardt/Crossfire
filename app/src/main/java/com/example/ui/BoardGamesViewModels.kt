package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.boardgames.CheckersEngine
import com.example.boardgames.CheckersSnapshot
import com.example.boardgames.ConnectFourEngine
import com.example.boardgames.ConnectFourSnapshot
import com.example.boardgames.DotsBoxesEngine
import com.example.boardgames.DotsBoxesSnapshot
import com.example.boardgames.DotsMove
import com.example.boardgames.TicTacToeEngine
import com.example.boardgames.TicTacToeSnapshot
import com.example.data.PreferencesRepository
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.BoardPaletteId
import com.example.model.DotsGridSize
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.TicTacToeVariant
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

open class BaseBoardViewModel(
  application: Application,
  private val prefix: String,
) : AndroidViewModel(application) {
  protected val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<BoardGameSettings> =
    repo.boardSettingsFlow(prefix).stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BoardGameSettings(),
    )

  val stats: StateFlow<BoardGameStats> =
    repo.boardStatsFlow(prefix).stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BoardGameStats(),
    )

  protected val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  protected var turnJob: Job? = null

  init {
    viewModelScope.launch {
      repo.boardSettingsFlow(prefix).collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
      }
    }
  }

  open fun updateSettings(newSettings: BoardGameSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    viewModelScope.launch { repo.saveBoardSettings(prefix, newSettings) }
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

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING) {
      turnJob?.cancel()
      _screenState.value = MatchScreen.PAUSED
    }
  }

  open fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    turnJob?.cancel()
    _screenState.value = MatchScreen.LOBBY
  }

  override fun onCleared() {
    super.onCleared()
    turnJob?.cancel()
    soundEngine.release()
  }
}

class ConnectFourViewModel(application: Application) : BaseBoardViewModel(application, "cf4") {
  private val engine = ConnectFourEngine()
  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<ConnectFourSnapshot> = _snapshot.asStateFlow()

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    updateSettings(updated)
    startMatch(updated)
  }

  fun restartMatch() {
    startMatch(settings.value)
  }

  private fun startMatch(s: BoardGameSettings) {
    turnJob?.cancel()
    soundEngine.start()
    engine.resetMatch(s)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
    scheduleAutoWorkIfNeeded()
  }

  override fun resumeMatch() {
    super.resumeMatch()
    scheduleAutoWorkIfNeeded()
  }

  fun onColumnTap(col: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val snap = _snapshot.value
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) return
    if (engine.dropDisc(col)) {
      soundEngine.playDiscDrop()
      hapticEngine.tickShot()
      onPostMove()
    }
  }

  private fun onPostMove() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.matchWinnerIsP1
    if (winner != null) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordBoardResult("cf4", winnerIsP1 = winner, gameMode = settings.value.gameMode)
      }
      return
    }
    scheduleAutoWorkIfNeeded()
  }

  private fun scheduleAutoWorkIfNeeded() {
    turnJob?.cancel()
    val snap = _snapshot.value
    if (_screenState.value != MatchScreen.PLAYING) return
    if (snap.winCells.isNotEmpty() || snap.roundDraw) {
      turnJob =
        viewModelScope.launch {
          delay(1250L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          engine.nextRound()
          _snapshot.value = engine.snapshot
          scheduleAutoWorkIfNeeded()
        }
      return
    }
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) {
      turnJob =
        viewModelScope.launch {
          delay(360L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          val col = engine.chooseCpuColumn()
          if (col >= 0 && engine.dropDisc(col)) {
            soundEngine.playDiscDrop()
            hapticEngine.tickShot()
            onPostMove()
          }
        }
    }
  }
}

class CheckersViewModel(application: Application) : BaseBoardViewModel(application, "chk") {
  private val engine = CheckersEngine()
  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<CheckersSnapshot> = _snapshot.asStateFlow()

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    updateSettings(updated)
    startMatch(updated)
  }

  fun restartMatch() {
    startMatch(settings.value)
  }

  private fun startMatch(s: BoardGameSettings) {
    turnJob?.cancel()
    soundEngine.start()
    engine.resetMatch(s)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
    scheduleAutoWorkIfNeeded()
  }

  override fun resumeMatch() {
    super.resumeMatch()
    scheduleAutoWorkIfNeeded()
  }

  fun onCellTap(row: Int, col: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val snap = _snapshot.value
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) return
    when (engine.tapCell(row, col)) {
      CheckersEngine.MoveOutcome.IGNORED -> Unit
      CheckersEngine.MoveOutcome.SELECTED -> {
        soundEngine.playBearingClack(0.35f)
        _snapshot.value = engine.snapshot
      }
      CheckersEngine.MoveOutcome.MOVED -> {
        soundEngine.playPieceSlide()
        hapticEngine.tickShot()
        onPostMove()
      }
      CheckersEngine.MoveOutcome.CAPTURED,
      CheckersEngine.MoveOutcome.WON_ROUND -> {
        soundEngine.playPuckClang(isStar = true, intensity = 0.8f)
        hapticEngine.heavyImpact()
        onPostMove()
      }
    }
  }

  private fun onPostMove() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.matchWinnerIsP1
    if (winner != null) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordBoardResult("chk", winnerIsP1 = winner, gameMode = settings.value.gameMode)
      }
      return
    }
    scheduleAutoWorkIfNeeded()
  }

  private fun scheduleAutoWorkIfNeeded() {
    turnJob?.cancel()
    val snap = _snapshot.value
    if (_screenState.value != MatchScreen.PLAYING) return
    if (snap.roundWinner != null) {
      turnJob =
        viewModelScope.launch {
          delay(1250L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          engine.nextRound()
          _snapshot.value = engine.snapshot
          scheduleAutoWorkIfNeeded()
        }
      return
    }
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) {
      turnJob =
        viewModelScope.launch {
          delay(420L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          val move = engine.chooseCpuMove() ?: return@launch
          when (engine.executeMove(move)) {
            CheckersEngine.MoveOutcome.MOVED -> {
              soundEngine.playPieceSlide()
              hapticEngine.tickShot()
              onPostMove()
            }
            CheckersEngine.MoveOutcome.CAPTURED,
            CheckersEngine.MoveOutcome.WON_ROUND -> {
              soundEngine.playPuckClang(isStar = true, intensity = 0.8f)
              hapticEngine.heavyImpact()
              onPostMove()
            }
            else -> Unit
          }
        }
    }
  }
}

class TicTacToeViewModel(application: Application) : BaseBoardViewModel(application, "ttt") {
  private val engine = TicTacToeEngine()
  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<TicTacToeSnapshot> = _snapshot.asStateFlow()

  fun updateLiveVariant(variant: TicTacToeVariant) {
    val updated = settings.value.copy(tttVariant = variant)
    updateSettings(updated)
    if (_screenState.value != MatchScreen.LOBBY) {
      startMatch(updated)
    }
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    updateSettings(updated)
    startMatch(updated)
  }

  fun restartMatch() {
    startMatch(settings.value)
  }

  private fun startMatch(s: BoardGameSettings) {
    turnJob?.cancel()
    soundEngine.start()
    engine.resetMatch(s)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
    scheduleAutoWorkIfNeeded()
  }

  override fun resumeMatch() {
    super.resumeMatch()
    scheduleAutoWorkIfNeeded()
  }

  fun onCellTap(idx: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val snap = _snapshot.value
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) return
    if (engine.playCell(idx)) {
      soundEngine.playPieceSlide()
      hapticEngine.tickShot()
      onPostMove()
    }
  }

  private fun onPostMove() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.matchWinnerIsP1
    if (winner != null) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordBoardResult("ttt", winnerIsP1 = winner, gameMode = settings.value.gameMode)
      }
      return
    }
    scheduleAutoWorkIfNeeded()
  }

  private fun scheduleAutoWorkIfNeeded() {
    turnJob?.cancel()
    val snap = _snapshot.value
    if (_screenState.value != MatchScreen.PLAYING) return
    if (snap.winLine.isNotEmpty() || snap.roundDraw) {
      turnJob =
        viewModelScope.launch {
          delay(1150L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          engine.nextRound()
          _snapshot.value = engine.snapshot
          scheduleAutoWorkIfNeeded()
        }
      return
    }
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) {
      turnJob =
        viewModelScope.launch {
          delay(350L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          val idx = engine.chooseCpuCell()
          if (idx >= 0 && engine.playCell(idx)) {
            soundEngine.playPieceSlide()
            hapticEngine.tickShot()
            onPostMove()
          }
        }
    }
  }
}

class DotsBoxesViewModel(application: Application) : BaseBoardViewModel(application, "dab") {
  private val engine = DotsBoxesEngine()
  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<DotsBoxesSnapshot> = _snapshot.asStateFlow()

  fun updateLiveGridSize(size: DotsGridSize) {
    val updated = settings.value.copy(dotsGridSize = size)
    updateSettings(updated)
    if (_screenState.value != MatchScreen.LOBBY) {
      startMatch(updated)
    }
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    updateSettings(updated)
    startMatch(updated)
  }

  fun restartMatch() {
    startMatch(settings.value)
  }

  private fun startMatch(s: BoardGameSettings) {
    turnJob?.cancel()
    soundEngine.start()
    engine.resetMatch(s)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
    scheduleAutoWorkIfNeeded()
  }

  override fun resumeMatch() {
    super.resumeMatch()
    scheduleAutoWorkIfNeeded()
  }

  fun onEdgeTap(move: DotsMove) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val snap = _snapshot.value
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) return
    handleClaim(move)
  }

  private fun handleClaim(move: DotsMove) {
    when (engine.claimEdge(move)) {
      DotsBoxesEngine.ClaimOutcome.IGNORED -> Unit
      DotsBoxesEngine.ClaimOutcome.LINE_ONLY -> {
        soundEngine.playPieceSlide()
        hapticEngine.tickShot()
        onPostMove()
      }
      DotsBoxesEngine.ClaimOutcome.BOX_SCORED,
      DotsBoxesEngine.ClaimOutcome.ROUND_FINISHED -> {
        soundEngine.playBoxComplete()
        hapticEngine.heavyImpact()
        onPostMove()
      }
    }
  }

  private fun onPostMove() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.matchWinnerIsP1
    if (winner != null) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordBoardResult("dab", winnerIsP1 = winner, gameMode = settings.value.gameMode)
      }
      return
    }
    scheduleAutoWorkIfNeeded()
  }

  private fun scheduleAutoWorkIfNeeded() {
    turnJob?.cancel()
    val snap = _snapshot.value
    if (_screenState.value != MatchScreen.PLAYING) return
    if (snap.roundWinner != null) {
      turnJob =
        viewModelScope.launch {
          delay(1250L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          engine.nextRound()
          _snapshot.value = engine.snapshot
          scheduleAutoWorkIfNeeded()
        }
      return
    }
    if (settings.value.gameMode == GameMode.ONE_PLAYER_CPU && snap.currentPlayer == 2) {
      turnJob =
        viewModelScope.launch {
          delay(360L)
          if (_screenState.value != MatchScreen.PLAYING) return@launch
          val move = engine.chooseCpuMove() ?: return@launch
          handleClaim(move)
        }
    }
  }
}
