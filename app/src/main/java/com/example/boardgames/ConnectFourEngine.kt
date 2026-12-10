package com.example.boardgames

import com.example.model.BoardGameSettings
import com.example.model.CpuDifficulty
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class ConnectFourSnapshot(
  val rows: Int = 6,
  val cols: Int = 7,
  val grid: List<Int> = List(42) { 0 }, // 0=empty, 1=P1, 2=P2/CPU
  val currentPlayer: Int = 1,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val roundNumber: Int = 1,
  val lastMove: Pair<Int, Int>? = null,
  val winCells: Set<Pair<Int, Int>> = emptySet(),
  val roundDraw: Boolean = false,
  val matchWinnerIsP1: Boolean? = null,
)

class ConnectFourEngine {
  companion object {
    const val ROWS = 6
    const val COLS = 7
    private val COL_ORDER = intArrayOf(3, 2, 4, 1, 5, 0, 6)
  }

  private val board = IntArray(ROWS * COLS)
  private var settings = BoardGameSettings()
  private var currentPlayer = 1
  private var startingPlayer = 1
  private var p1Score = 0
  private var p2Score = 0
  private var roundNumber = 1
  private var lastMove: Pair<Int, Int>? = null
  private var winCells: Set<Pair<Int, Int>> = emptySet()
  private var roundDraw = false
  private var matchWinnerIsP1: Boolean? = null

  var snapshot: ConnectFourSnapshot = ConnectFourSnapshot()
    private set

  fun resetMatch(newSettings: BoardGameSettings) {
    settings = newSettings
    startingPlayer = 1
    p1Score = 0
    p2Score = 0
    roundNumber = 1
    resetBoardOnly()
  }

  fun nextRound() {
    roundNumber++
    startingPlayer = if (roundNumber % 2 == 1) 1 else 2
    resetBoardOnly()
  }

  private fun resetBoardOnly() {
    board.fill(0)
    currentPlayer = startingPlayer
    lastMove = null
    winCells = emptySet()
    roundDraw = false
    matchWinnerIsP1 = null
    publish()
  }

  fun canDrop(col: Int): Boolean {
    if (col !in 0 until COLS) return false
    if (winCells.isNotEmpty() || roundDraw || matchWinnerIsP1 != null) return false
    return board[col] == 0
  }

  fun dropDisc(col: Int): Boolean {
    if (!canDrop(col)) return false
    var targetRow = -1
    for (r in ROWS - 1 downTo 0) {
      if (board[r * COLS + col] == 0) {
        targetRow = r
        break
      }
    }
    if (targetRow < 0) return false

    board[targetRow * COLS + col] = currentPlayer
    lastMove = targetRow to col

    val won = findWinCells(board, currentPlayer)
    if (won.isNotEmpty()) {
      winCells = won
      if (currentPlayer == 1) p1Score++ else p2Score++
      val winsNeeded = (settings.targetRounds + 1) / 2
      if (p1Score >= winsNeeded) {
        matchWinnerIsP1 = true
      } else if (p2Score >= winsNeeded) {
        matchWinnerIsP1 = false
      }
    } else if (isBoardFull(board)) {
      roundDraw = true
    } else {
      currentPlayer = if (currentPlayer == 1) 2 else 1
    }
    publish()
    return true
  }

  fun chooseCpuColumn(): Int {
    val valid = COL_ORDER.filter { canDrop(it) }
    if (valid.isEmpty()) return -1
    val cpu = 2
    val human = 1

    val level = settings.cpuDifficulty.level
    if (level <= 4) {
      val winCol = findImmediateWin(board, cpu)
      if (winCol != -1 && Random.nextFloat() < settings.cpuDifficulty.lerp(0.45f, 0.90f)) return winCol
      val blockCol = findImmediateWin(board, human)
      if (blockCol != -1 && Random.nextFloat() < settings.cpuDifficulty.lerp(0.20f, 0.70f)) return blockCol
      return if (level == 4 && Random.nextFloat() < 0.45f) bestColumnMinimax(depth = 1) else valid.random()
    }
    findImmediateWin(board, cpu).takeIf { it != -1 }?.let { return it }
    if (level >= 6 || Random.nextFloat() < 0.85f) {
      findImmediateWin(board, human).takeIf { it != -1 }?.let { return it }
    }
    val depth =
      when {
        level <= 5 -> 2
        level <= 7 -> 3
        level <= 9 -> 4
        else -> 5
      }
    return bestColumnMinimax(depth = depth)
  }

  private fun bestColumnMinimax(depth: Int): Int {
    val copy = board.copyOf()
    var bestCol = COL_ORDER.first { copy[it] == 0 }
    var bestVal = Int.MIN_VALUE
    for (col in COL_ORDER) {
      val row = dropRow(copy, col)
      if (row < 0) continue
      copy[row * COLS + col] = 2
      val score = minimax(copy, depth - 1, Int.MIN_VALUE + 1000, Int.MAX_VALUE - 1000, maximizing = false)
      copy[row * COLS + col] = 0
      if (score > bestVal) {
        bestVal = score
        bestCol = col
      }
    }
    return bestCol
  }

  private fun minimax(b: IntArray, depth: Int, alphaIn: Int, betaIn: Int, maximizing: Boolean): Int {
    if (hasWin(b, 2)) return 100_000 + depth * 100
    if (hasWin(b, 1)) return -100_000 - depth * 100
    if (isBoardFull(b) || depth == 0) return evaluateBoard(b)

    var alpha = alphaIn
    var beta = betaIn
    if (maximizing) {
      var maxEval = Int.MIN_VALUE
      for (col in COL_ORDER) {
        val row = dropRow(b, col)
        if (row < 0) continue
        b[row * COLS + col] = 2
        val eval = minimax(b, depth - 1, alpha, beta, false)
        b[row * COLS + col] = 0
        maxEval = max(maxEval, eval)
        alpha = max(alpha, eval)
        if (beta <= alpha) break
      }
      return maxEval
    } else {
      var minEval = Int.MAX_VALUE
      for (col in COL_ORDER) {
        val row = dropRow(b, col)
        if (row < 0) continue
        b[row * COLS + col] = 1
        val eval = minimax(b, depth - 1, alpha, beta, true)
        b[row * COLS + col] = 0
        minEval = min(minEval, eval)
        beta = min(beta, eval)
        if (beta <= alpha) break
      }
      return minEval
    }
  }

  private fun evaluateBoard(b: IntArray): Int {
    var score = 0
    // Center column preference
    for (r in 0 until ROWS) {
      when (b[r * COLS + 3]) {
        2 -> score += 12
        1 -> score -= 12
      }
    }
    // Score all 4-cell windows
    // Horizontal
    for (r in 0 until ROWS) {
      for (c in 0..COLS - 4) {
        score += scoreWindow(b[r * COLS + c], b[r * COLS + c + 1], b[r * COLS + c + 2], b[r * COLS + c + 3])
      }
    }
    // Vertical
    for (r in 0..ROWS - 4) {
      for (c in 0 until COLS) {
        score += scoreWindow(b[r * COLS + c], b[(r + 1) * COLS + c], b[(r + 2) * COLS + c], b[(r + 3) * COLS + c])
      }
    }
    // Diag down-right
    for (r in 0..ROWS - 4) {
      for (c in 0..COLS - 4) {
        score += scoreWindow(
          b[r * COLS + c],
          b[(r + 1) * COLS + c + 1],
          b[(r + 2) * COLS + c + 2],
          b[(r + 3) * COLS + c + 3],
        )
      }
    }
    // Diag up-right
    for (r in 3 until ROWS) {
      for (c in 0..COLS - 4) {
        score += scoreWindow(
          b[r * COLS + c],
          b[(r - 1) * COLS + c + 1],
          b[(r - 2) * COLS + c + 2],
          b[(r - 3) * COLS + c + 3],
        )
      }
    }
    return score
  }

  private fun scoreWindow(a: Int, b: Int, c: Int, d: Int): Int {
    var cpu = 0
    var hum = 0
    var empty = 0
    when (a) { 2 -> cpu++; 1 -> hum++; else -> empty++ }
    when (b) { 2 -> cpu++; 1 -> hum++; else -> empty++ }
    when (c) { 2 -> cpu++; 1 -> hum++; else -> empty++ }
    when (d) { 2 -> cpu++; 1 -> hum++; else -> empty++ }
    if (cpu > 0 && hum > 0) return 0
    return when {
      cpu == 4 -> 5000
      cpu == 3 && empty == 1 -> 55
      cpu == 2 && empty == 2 -> 10
      hum == 4 -> -5000
      hum == 3 && empty == 1 -> -65
      hum == 2 && empty == 2 -> -10
      else -> 0
    }
  }

  private fun findImmediateWin(b: IntArray, player: Int): Int {
    for (col in COL_ORDER) {
      val r = dropRow(b, col)
      if (r >= 0) {
        b[r * COLS + col] = player
        val won = hasWin(b, player)
        b[r * COLS + col] = 0
        if (won) return col
      }
    }
    return -1
  }

  private fun dropRow(b: IntArray, col: Int): Int {
    for (r in ROWS - 1 downTo 0) {
      if (b[r * COLS + col] == 0) return r
    }
    return -1
  }

  private fun isBoardFull(b: IntArray): Boolean {
    for (c in 0 until COLS) if (b[c] == 0) return false
    return true
  }

  private fun hasWin(b: IntArray, p: Int): Boolean {
    // Horizontal
    for (r in 0 until ROWS) {
      for (c in 0..COLS - 4) {
        val idx = r * COLS + c
        if (b[idx] == p && b[idx + 1] == p && b[idx + 2] == p && b[idx + 3] == p) return true
      }
    }
    // Vertical
    for (r in 0..ROWS - 4) {
      for (c in 0 until COLS) {
        val idx = r * COLS + c
        if (b[idx] == p && b[idx + COLS] == p && b[idx + 2 * COLS] == p && b[idx + 3 * COLS] == p) return true
      }
    }
    // Diag down-right
    for (r in 0..ROWS - 4) {
      for (c in 0..COLS - 4) {
        if (
          b[r * COLS + c] == p &&
          b[(r + 1) * COLS + c + 1] == p &&
          b[(r + 2) * COLS + c + 2] == p &&
          b[(r + 3) * COLS + c + 3] == p
        ) return true
      }
    }
    // Diag up-right
    for (r in 3 until ROWS) {
      for (c in 0..COLS - 4) {
        if (
          b[r * COLS + c] == p &&
          b[(r - 1) * COLS + c + 1] == p &&
          b[(r - 2) * COLS + c + 2] == p &&
          b[(r - 3) * COLS + c + 3] == p
        ) return true
      }
    }
    return false
  }

  private fun findWinCells(b: IntArray, p: Int): Set<Pair<Int, Int>> {
    val cells = HashSet<Pair<Int, Int>>()
    for (r in 0 until ROWS) {
      for (c in 0..COLS - 4) {
        val idx = r * COLS + c
        if (b[idx] == p && b[idx + 1] == p && b[idx + 2] == p && b[idx + 3] == p) {
          for (k in 0..3) cells += (r to c + k)
        }
      }
    }
    for (r in 0..ROWS - 4) {
      for (c in 0 until COLS) {
        val idx = r * COLS + c
        if (b[idx] == p && b[idx + COLS] == p && b[idx + 2 * COLS] == p && b[idx + 3 * COLS] == p) {
          for (k in 0..3) cells += (r + k to c)
        }
      }
    }
    for (r in 0..ROWS - 4) {
      for (c in 0..COLS - 4) {
        if (
          b[r * COLS + c] == p &&
          b[(r + 1) * COLS + c + 1] == p &&
          b[(r + 2) * COLS + c + 2] == p &&
          b[(r + 3) * COLS + c + 3] == p
        ) {
          for (k in 0..3) cells += (r + k to c + k)
        }
      }
    }
    for (r in 3 until ROWS) {
      for (c in 0..COLS - 4) {
        if (
          b[r * COLS + c] == p &&
          b[(r - 1) * COLS + c + 1] == p &&
          b[(r - 2) * COLS + c + 2] == p &&
          b[(r - 3) * COLS + c + 3] == p
        ) {
          for (k in 0..3) cells += (r - k to c + k)
        }
      }
    }
    return cells
  }

  private fun publish() {
    snapshot =
      ConnectFourSnapshot(
        rows = ROWS,
        cols = COLS,
        grid = board.toList(),
        currentPlayer = currentPlayer,
        p1Score = p1Score,
        p2Score = p2Score,
        roundNumber = roundNumber,
        lastMove = lastMove,
        winCells = winCells,
        roundDraw = roundDraw,
        matchWinnerIsP1 = matchWinnerIsP1,
      )
  }
}
