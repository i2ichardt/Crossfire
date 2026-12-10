package com.example.boardgames

import com.example.model.BoardGameSettings
import com.example.model.CpuDifficulty
import com.example.model.TicTacToeVariant
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

data class TicTacToeSnapshot(
  val cells: List<Int> = List(9) { 0 },
  val currentPlayer: Int = 1,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val roundNumber: Int = 1,
  val winLine: Set<Int> = emptySet(),
  val roundDraw: Boolean = false,
  val p1FadingIndex: Int? = null,
  val p2FadingIndex: Int? = null,
  val matchWinnerIsP1: Boolean? = null,
)

class TicTacToeEngine {
  companion object {
    private val WIN_LINES =
      arrayOf(
        intArrayOf(0, 1, 2),
        intArrayOf(3, 4, 5),
        intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6),
        intArrayOf(1, 4, 7),
        intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8),
        intArrayOf(2, 4, 6),
      )
    private val PRIORITY = intArrayOf(4, 0, 2, 6, 8, 1, 3, 5, 7)
  }

  private val board = IntArray(9)
  private val p1Queue = ArrayDeque<Int>()
  private val p2Queue = ArrayDeque<Int>()
  private var settings = BoardGameSettings()
  private var currentPlayer = 1
  private var p1Score = 0
  private var p2Score = 0
  private var roundNumber = 1
  private var winLine: Set<Int> = emptySet()
  private var roundDraw = false
  private var matchWinnerIsP1: Boolean? = null

  var snapshot: TicTacToeSnapshot = TicTacToeSnapshot()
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
    board.fill(0)
    p1Queue.clear()
    p2Queue.clear()
    currentPlayer = if (roundNumber % 2 == 1) 1 else 2
    winLine = emptySet()
    roundDraw = false
    matchWinnerIsP1 = null
    publish()
  }

  fun playCell(idx: Int): Boolean {
    if (idx !in 0 until 9) return false
    if (winLine.isNotEmpty() || roundDraw || matchWinnerIsP1 != null) return false
    if (board[idx] != 0) return false

    if (settings.tttVariant == TicTacToeVariant.BOLT_THREE) {
      val q = if (currentPlayer == 1) p1Queue else p2Queue
      if (q.size >= 3) {
        val oldest = q.removeFirst()
        board[oldest] = 0
      }
      q.addLast(idx)
    }
    board[idx] = currentPlayer

    val line = findWinLine(board, currentPlayer)
    if (line.isNotEmpty()) {
      winLine = line
      if (currentPlayer == 1) p1Score++ else p2Score++
      val winsNeeded = (settings.targetRounds + 1) / 2
      if (p1Score >= winsNeeded) matchWinnerIsP1 = true
      else if (p2Score >= winsNeeded) matchWinnerIsP1 = false
    } else if (settings.tttVariant == TicTacToeVariant.CLASSIC && board.none { it == 0 }) {
      roundDraw = true
    } else {
      currentPlayer = if (currentPlayer == 1) 2 else 1
    }
    publish()
    return true
  }

  fun chooseCpuCell(): Int {
    val empty = PRIORITY.filter { board[it] == 0 }
    if (empty.isEmpty()) return -1

    val level = settings.cpuDifficulty.level
    if (settings.tttVariant == TicTacToeVariant.BOLT_THREE) {
      return chooseBoltThreeMove(empty)
    }

    if (level <= 2) {
      if (Random.nextFloat() < settings.cpuDifficulty.lerp(0.15f, 0.30f)) {
        findImmediateWin(board, 2)?.let { return it }
      }
      return empty.random()
    }
    if (level <= 4) {
      if (Random.nextFloat() < settings.cpuDifficulty.lerp(0.45f, 0.70f)) {
        findImmediateWin(board, 2)?.let { return it }
      }
      if (Random.nextFloat() < settings.cpuDifficulty.lerp(0.20f, 0.50f)) {
        findImmediateWin(board, 1)?.let { return it }
      }
      return empty.random()
    }
    findImmediateWin(board, 2)?.let { return it }
    if (Random.nextFloat() < settings.cpuDifficulty.lerp(0.55f, 1.0f)) {
      findImmediateWin(board, 1)?.let { return it }
    }
    val minimaxProb = settings.cpuDifficulty.lerp(0.30f, 1.0f)
    return if (level >= 9 || Random.nextFloat() < minimaxProb) bestClassicMinimax(board) else empty.random()
  }

  private fun findImmediateWin(b: IntArray, player: Int): Int? {
    for (idx in PRIORITY) {
      if (b[idx] == 0) {
        b[idx] = player
        val won = findWinLine(b, player).isNotEmpty()
        b[idx] = 0
        if (won) return idx
      }
    }
    return null
  }

  private fun bestClassicMinimax(b: IntArray): Int {
    var bestIdx = PRIORITY.first { b[it] == 0 }
    var bestVal = Int.MIN_VALUE
    for (idx in PRIORITY) {
      if (b[idx] != 0) continue
      b[idx] = 2
      val score = classicMinimax(b, maximizing = false, depth = 0)
      b[idx] = 0
      if (score > bestVal) {
        bestVal = score
        bestIdx = idx
      }
    }
    return bestIdx
  }

  private fun classicMinimax(b: IntArray, maximizing: Boolean, depth: Int): Int {
    if (findWinLine(b, 2).isNotEmpty()) return 100 - depth
    if (findWinLine(b, 1).isNotEmpty()) return depth - 100
    if (b.none { it == 0 }) return 0

    return if (maximizing) {
      var best = Int.MIN_VALUE
      for (idx in PRIORITY) {
        if (b[idx] != 0) continue
        b[idx] = 2
        best = max(best, classicMinimax(b, false, depth + 1))
        b[idx] = 0
      }
      best
    } else {
      var best = Int.MAX_VALUE
      for (idx in PRIORITY) {
        if (b[idx] != 0) continue
        b[idx] = 1
        best = min(best, classicMinimax(b, true, depth + 1))
        b[idx] = 0
      }
      best
    }
  }

  private fun chooseBoltThreeMove(empty: List<Int>): Int {
    val level = settings.cpuDifficulty.level
    if (level <= 3) return empty.random()
    val maxDepth =
      when {
        level <= 5 -> 2
        level <= 8 -> 3
        else -> 5
      }
    var bestIdx = empty.first()
    var bestScore = Int.MIN_VALUE
    for (idx in empty) {
      val bCopy = board.copyOf()
      val q1 = ArrayDeque(p1Queue)
      val q2 = ArrayDeque(p2Queue)
      if (q2.size >= 3) bCopy[q2.removeFirst()] = 0
      q2.addLast(idx)
      bCopy[idx] = 2
      val sc = boltMinimax(bCopy, q1, q2, maximizing = false, depth = maxDepth)
      if (sc > bestScore) {
        bestScore = sc
        bestIdx = idx
      }
    }
    return bestIdx
  }

  private fun boltMinimax(
    b: IntArray,
    q1: ArrayDeque<Int>,
    q2: ArrayDeque<Int>,
    maximizing: Boolean,
    depth: Int,
  ): Int {
    if (findWinLine(b, 2).isNotEmpty()) return 100 + depth
    if (findWinLine(b, 1).isNotEmpty()) return -100 - depth
    if (depth <= 0) return 0

    if (maximizing) {
      var best = Int.MIN_VALUE
      for (idx in PRIORITY) {
        if (b[idx] != 0) continue
        val bc = b.copyOf()
        val nq2 = ArrayDeque(q2)
        if (nq2.size >= 3) bc[nq2.removeFirst()] = 0
        nq2.addLast(idx)
        bc[idx] = 2
        best = max(best, boltMinimax(bc, q1, nq2, false, depth - 1))
      }
      return best
    } else {
      var best = Int.MAX_VALUE
      for (idx in PRIORITY) {
        if (b[idx] != 0) continue
        val bc = b.copyOf()
        val nq1 = ArrayDeque(q1)
        if (nq1.size >= 3) bc[nq1.removeFirst()] = 0
        nq1.addLast(idx)
        bc[idx] = 1
        best = min(best, boltMinimax(bc, nq1, q2, true, depth - 1))
      }
      return best
    }
  }

  private fun findWinLine(b: IntArray, player: Int): Set<Int> {
    for (line in WIN_LINES) {
      if (b[line[0]] == player && b[line[1]] == player && b[line[2]] == player) {
        return line.toSet()
      }
    }
    return emptySet()
  }

  private fun publish() {
    snapshot =
      TicTacToeSnapshot(
        cells = board.toList(),
        currentPlayer = currentPlayer,
        p1Score = p1Score,
        p2Score = p2Score,
        roundNumber = roundNumber,
        winLine = winLine,
        roundDraw = roundDraw,
        p1FadingIndex =
          if (settings.tttVariant == TicTacToeVariant.BOLT_THREE && p1Queue.size == 3) p1Queue.first() else null,
        p2FadingIndex =
          if (settings.tttVariant == TicTacToeVariant.BOLT_THREE && p2Queue.size == 3) p2Queue.first() else null,
        matchWinnerIsP1 = matchWinnerIsP1,
      )
  }
}
