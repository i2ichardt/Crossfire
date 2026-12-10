package com.example.boardgames

import com.example.model.BoardGameSettings
import com.example.model.CpuDifficulty
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

data class CheckersMove(
  val fromRow: Int,
  val fromCol: Int,
  val toRow: Int,
  val toCol: Int,
  val capturedRow: Int? = null,
  val capturedCol: Int? = null,
) {
  val isCapture: Boolean get() = capturedRow != null
}

data class CheckersSnapshot(
  val board: List<Int> = List(64) { 0 }, // 0=empty, 1=P1 pawn, 2=P2 pawn, 3=P1 king, 4=P2 king
  val currentPlayer: Int = 1,
  val selectedCell: Pair<Int, Int>? = null,
  val validTargets: Set<Pair<Int, Int>> = emptySet(),
  val mandatoryCaptureActive: Boolean = false,
  val mustContinueFrom: Pair<Int, Int>? = null,
  val p1Captures: Int = 0,
  val p2Captures: Int = 0,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val roundNumber: Int = 1,
  val roundWinner: Int? = null, // 1 or 2
  val matchWinnerIsP1: Boolean? = null,
  val lastMoveFrom: Pair<Int, Int>? = null,
  val lastMoveTo: Pair<Int, Int>? = null,
)

class CheckersEngine {
  companion object {
    const val SIZE = 8
    const val EMPTY = 0
    const val P1_PAWN = 1
    const val P2_PAWN = 2
    const val P1_KING = 3
    const val P2_KING = 4

    fun ownerOf(piece: Int): Int =
      when (piece) {
        P1_PAWN, P1_KING -> 1
        P2_PAWN, P2_KING -> 2
        else -> 0
      }

    fun isKing(piece: Int): Boolean = piece == P1_KING || piece == P2_KING
  }

  private val board = IntArray(SIZE * SIZE)
  private var settings = BoardGameSettings()
  private var currentPlayer = 1
  private var selectedCell: Pair<Int, Int>? = null
  private var mustContinueFrom: Pair<Int, Int>? = null
  private var p1Captures = 0
  private var p2Captures = 0
  private var p1Score = 0
  private var p2Score = 0
  private var roundNumber = 1
  private var roundWinner: Int? = null
  private var matchWinnerIsP1: Boolean? = null
  private var lastMoveFrom: Pair<Int, Int>? = null
  private var lastMoveTo: Pair<Int, Int>? = null

  var snapshot: CheckersSnapshot = CheckersSnapshot()
    private set

  fun resetMatch(newSettings: BoardGameSettings) {
    settings = newSettings
    p1Score = 0
    p2Score = 0
    roundNumber = 1
    resetBoardOnly()
  }

  fun nextRound() {
    roundNumber++
    resetBoardOnly()
  }

  private fun resetBoardOnly() {
    board.fill(EMPTY)
    for (r in 0..2) {
      for (c in 0 until SIZE) {
        if ((r + c) % 2 == 1) board[r * SIZE + c] = P2_PAWN
      }
    }
    for (r in 5..7) {
      for (c in 0 until SIZE) {
        if ((r + c) % 2 == 1) board[r * SIZE + c] = P1_PAWN
      }
    }
    currentPlayer = if (roundNumber % 2 == 1) 1 else 2
    selectedCell = null
    mustContinueFrom = null
    p1Captures = 0
    p2Captures = 0
    roundWinner = null
    matchWinnerIsP1 = null
    lastMoveFrom = null
    lastMoveTo = null
    publish()
  }

  fun tapCell(row: Int, col: Int): MoveOutcome {
    if (roundWinner != null || matchWinnerIsP1 != null) return MoveOutcome.IGNORED
    if (row !in 0 until SIZE || col !in 0 until SIZE) return MoveOutcome.IGNORED

    val legal = legalMovesFor(board, currentPlayer, mustContinueFrom)
    val selected = selectedCell

    if (selected != null) {
      val chosen = legal.firstOrNull {
        it.fromRow == selected.first && it.fromCol == selected.second && it.toRow == row && it.toCol == col
      }
      if (chosen != null) {
        return applyMove(chosen)
      }
    }

    // Can we select this cell?
    if (mustContinueFrom == null) {
      val piece = board[row * SIZE + col]
      if (ownerOf(piece) == currentPlayer && legal.any { it.fromRow == row && it.fromCol == col }) {
        selectedCell = row to col
        publish()
        return MoveOutcome.SELECTED
      } else if (selectedCell != null) {
        selectedCell = null
        publish()
      }
    }
    return MoveOutcome.IGNORED
  }

  enum class MoveOutcome { IGNORED, SELECTED, MOVED, CAPTURED, WON_ROUND }

  fun executeMove(move: CheckersMove): MoveOutcome {
    if (roundWinner != null || matchWinnerIsP1 != null) return MoveOutcome.IGNORED
    val legal = legalMovesFor(board, currentPlayer, mustContinueFrom)
    if (move !in legal) return MoveOutcome.IGNORED
    return applyMove(move)
  }

  private fun applyMove(move: CheckersMove): MoveOutcome {
    val movingPiece = board[move.fromRow * SIZE + move.fromCol]
    board[move.fromRow * SIZE + move.fromCol] = EMPTY

    val crowned =
      (movingPiece == P1_PAWN && move.toRow == 0) ||
        (movingPiece == P2_PAWN && move.toRow == SIZE - 1)
    val finalPiece =
      when {
        movingPiece == P1_PAWN && move.toRow == 0 -> P1_KING
        movingPiece == P2_PAWN && move.toRow == SIZE - 1 -> P2_KING
        else -> movingPiece
      }
    board[move.toRow * SIZE + move.toCol] = finalPiece

    if (move.capturedRow != null && move.capturedCol != null) {
      board[move.capturedRow * SIZE + move.capturedCol] = EMPTY
      if (currentPlayer == 1) p1Captures++ else p2Captures++
    }

    lastMoveFrom = move.fromRow to move.fromCol
    lastMoveTo = move.toRow to move.toCol

    // Multi-jump check (only if capture just occurred AND piece did not just crown)
    if (move.isCapture && !crowned) {
      val followUpJumps = jumpsFrom(board, move.toRow, move.toCol, currentPlayer)
      if (followUpJumps.isNotEmpty()) {
        mustContinueFrom = move.toRow to move.toCol
        selectedCell = mustContinueFrom
        publish()
        return MoveOutcome.CAPTURED
      }
    }

    mustContinueFrom = null
    selectedCell = null

    val nextPlayer = if (currentPlayer == 1) 2 else 1
    val opponentMoves = legalMovesFor(board, nextPlayer, null)
    if (opponentMoves.isEmpty()) {
      roundWinner = currentPlayer
      if (currentPlayer == 1) p1Score++ else p2Score++
      val winsNeeded = (settings.targetRounds + 1) / 2
      if (p1Score >= winsNeeded) matchWinnerIsP1 = true
      else if (p2Score >= winsNeeded) matchWinnerIsP1 = false
      publish()
      return MoveOutcome.WON_ROUND
    }

    currentPlayer = nextPlayer
    publish()
    return if (move.isCapture) MoveOutcome.CAPTURED else MoveOutcome.MOVED
  }

  fun chooseCpuMove(): CheckersMove? {
    val legal = legalMovesFor(board, currentPlayer, mustContinueFrom)
    if (legal.isEmpty()) return null
    if (legal.size == 1) return legal.first()

    val level = settings.cpuDifficulty.level
    if (level <= 3) {
      return if (level == 3 && kotlin.random.Random.nextFloat() < 0.35f) bestMoveMinimax(depth = 1) else legal.random()
    }
    if (level == 4 && kotlin.random.Random.nextFloat() < 0.45f) {
      return legal.random()
    }
    val depth =
      when {
        level <= 5 -> 2
        level <= 8 -> 3
        else -> 4
      }
    return bestMoveMinimax(depth = depth)
  }

  private fun bestMoveMinimax(depth: Int): CheckersMove {
    val legal = legalMovesFor(board, currentPlayer, mustContinueFrom)
    var bestMove = legal.first()
    var bestVal = Int.MIN_VALUE
    for (m in legal) {
      val nextBoard = board.copyOf()
      val nextTurn = simulateMove(nextBoard, m, currentPlayer)
      val score =
        minimax(
          b = nextBoard,
          turn = nextTurn.first,
          contFrom = nextTurn.second,
          depth = depth - 1,
          alphaIn = Int.MIN_VALUE + 1000,
          betaIn = Int.MAX_VALUE - 1000,
        )
      if (score > bestVal) {
        bestVal = score
        bestMove = m
      }
    }
    return bestMove
  }

  private fun minimax(
    b: IntArray,
    turn: Int,
    contFrom: Pair<Int, Int>?,
    depth: Int,
    alphaIn: Int,
    betaIn: Int,
  ): Int {
    val legal = legalMovesFor(b, turn, contFrom)
    if (legal.isEmpty()) {
      return if (turn == 2) -50_000 - depth * 50 else 50_000 + depth * 50
    }
    if (depth <= 0) return evaluate(b)

    var alpha = alphaIn
    var beta = betaIn
    if (turn == 2) {
      var best = Int.MIN_VALUE
      for (m in legal) {
        val copy = b.copyOf()
        val (nt, cf) = simulateMove(copy, m, turn)
        val sc = minimax(copy, nt, cf, if (cf != null) depth else depth - 1, alpha, beta)
        best = max(best, sc)
        alpha = max(alpha, sc)
        if (beta <= alpha) break
      }
      return best
    } else {
      var best = Int.MAX_VALUE
      for (m in legal) {
        val copy = b.copyOf()
        val (nt, cf) = simulateMove(copy, m, turn)
        val sc = minimax(copy, nt, cf, if (cf != null) depth else depth - 1, alpha, beta)
        best = min(best, sc)
        beta = min(beta, sc)
        if (beta <= alpha) break
      }
      return best
    }
  }

  private fun simulateMove(b: IntArray, m: CheckersMove, player: Int): Pair<Int, Pair<Int, Int>?> {
    val piece = b[m.fromRow * SIZE + m.fromCol]
    b[m.fromRow * SIZE + m.fromCol] = EMPTY
    val crowned = (piece == P1_PAWN && m.toRow == 0) || (piece == P2_PAWN && m.toRow == SIZE - 1)
    val finalPiece =
      when {
        piece == P1_PAWN && m.toRow == 0 -> P1_KING
        piece == P2_PAWN && m.toRow == SIZE - 1 -> P2_KING
        else -> piece
      }
    b[m.toRow * SIZE + m.toCol] = finalPiece
    if (m.capturedRow != null && m.capturedCol != null) {
      b[m.capturedRow * SIZE + m.capturedCol] = EMPTY
      if (!crowned && jumpsFrom(b, m.toRow, m.toCol, player).isNotEmpty()) {
        return player to (m.toRow to m.toCol)
      }
    }
    return (if (player == 1) 2 else 1) to null
  }

  private fun evaluate(b: IntArray): Int {
    var score = 0
    for (r in 0 until SIZE) {
      for (c in 0 until SIZE) {
        val p = b[r * SIZE + c]
        if (p == EMPTY) continue
        val centerBonus = if (c in 2..5 && r in 2..5) 4 else 0
        when (p) {
          P2_PAWN -> score += 100 + r * 7 + centerBonus
          P2_KING -> score += 175 + centerBonus * 2
          P1_PAWN -> score -= 100 + (7 - r) * 7 + centerBonus
          P1_KING -> score -= 175 + centerBonus * 2
        }
      }
    }
    return score
  }

  private fun legalMovesFor(b: IntArray, player: Int, forcedFrom: Pair<Int, Int>?): List<CheckersMove> {
    if (forcedFrom != null) {
      return jumpsFrom(b, forcedFrom.first, forcedFrom.second, player)
    }
    val jumps = ArrayList<CheckersMove>()
    for (r in 0 until SIZE) {
      for (c in 0 until SIZE) {
        if (ownerOf(b[r * SIZE + c]) == player) {
          jumps += jumpsFrom(b, r, c, player)
        }
      }
    }
    if (jumps.isNotEmpty()) return jumps

    val slides = ArrayList<CheckersMove>()
    for (r in 0 until SIZE) {
      for (c in 0 until SIZE) {
        val piece = b[r * SIZE + c]
        if (ownerOf(piece) != player) continue
        val rowDirs = rowDirsFor(piece)
        for (dr in rowDirs) {
          for (dc in intArrayOf(-1, 1)) {
            val nr = r + dr
            val nc = c + dc
            if (nr in 0 until SIZE && nc in 0 until SIZE && b[nr * SIZE + nc] == EMPTY) {
              slides += CheckersMove(r, c, nr, nc)
            }
          }
        }
      }
    }
    return slides
  }

  private fun jumpsFrom(b: IntArray, r: Int, c: Int, player: Int): List<CheckersMove> {
    val piece = b[r * SIZE + c]
    if (ownerOf(piece) != player) return emptyList()
    val jumps = ArrayList<CheckersMove>(4)
    val opp = if (player == 1) 2 else 1
    for (dr in rowDirsFor(piece)) {
      for (dc in intArrayOf(-1, 1)) {
        val mr = r + dr
        val mc = c + dc
        val lr = r + 2 * dr
        val lc = c + 2 * dc
        if (lr in 0 until SIZE && lc in 0 until SIZE && abs(lr - r) == 2) {
          if (ownerOf(b[mr * SIZE + mc]) == opp && b[lr * SIZE + lc] == EMPTY) {
            jumps += CheckersMove(r, c, lr, lc, mr, mc)
          }
        }
      }
    }
    return jumps
  }

  private fun rowDirsFor(piece: Int): IntArray =
    when (piece) {
      P1_PAWN -> intArrayOf(-1)
      P2_PAWN -> intArrayOf(1)
      P1_KING, P2_KING -> intArrayOf(-1, 1)
      else -> intArrayOf()
    }

  private fun publish() {
    val legal = legalMovesFor(board, currentPlayer, mustContinueFrom)
    val mandatory = legal.any { it.isCapture }
    val sel = selectedCell
    val targets =
      if (sel != null) {
        legal.filter { it.fromRow == sel.first && it.fromCol == sel.second }
          .map { it.toRow to it.toCol }
          .toSet()
      } else {
        emptySet()
      }
    snapshot =
      CheckersSnapshot(
        board = board.toList(),
        currentPlayer = currentPlayer,
        selectedCell = sel,
        validTargets = targets,
        mandatoryCaptureActive = mandatory,
        mustContinueFrom = mustContinueFrom,
        p1Captures = p1Captures,
        p2Captures = p2Captures,
        p1Score = p1Score,
        p2Score = p2Score,
        roundNumber = roundNumber,
        roundWinner = roundWinner,
        matchWinnerIsP1 = matchWinnerIsP1,
        lastMoveFrom = lastMoveFrom,
        lastMoveTo = lastMoveTo,
      )
  }
}
