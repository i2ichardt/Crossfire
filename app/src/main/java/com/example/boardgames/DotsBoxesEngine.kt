package com.example.boardgames

import com.example.model.BoardGameSettings
import com.example.model.CpuDifficulty
import com.example.model.DotsGridSize

sealed interface DotsMove {
  data class Horizontal(val row: Int, val col: Int) : DotsMove
  data class Vertical(val row: Int, val col: Int) : DotsMove
}

data class DotsBoxesSnapshot(
  val gridBoxes: Int = 4, // N x N boxes
  val hEdges: List<Int> = List(20) { 0 }, // (N+1) * N
  val vEdges: List<Int> = List(20) { 0 }, // N * (N+1)
  val boxes: List<Int> = List(16) { 0 }, // N * N
  val currentPlayer: Int = 1,
  val p1Boxes: Int = 0,
  val p2Boxes: Int = 0,
  val p1Rounds: Int = 0,
  val p2Rounds: Int = 0,
  val roundNumber: Int = 1,
  val lastMove: DotsMove? = null,
  val roundWinner: Int? = null, // 1, 2, or 0 for draw
  val matchWinnerIsP1: Boolean? = null,
)

class DotsBoxesEngine {
  private var settings = BoardGameSettings()
  private var n = DotsGridSize.CLASSIC_4X4.boxes
  private var hEdges = IntArray((n + 1) * n)
  private var vEdges = IntArray(n * (n + 1))
  private var boxes = IntArray(n * n)
  private var currentPlayer = 1
  private var p1Boxes = 0
  private var p2Boxes = 0
  private var p1Rounds = 0
  private var p2Rounds = 0
  private var roundNumber = 1
  private var lastMove: DotsMove? = null
  private var roundWinner: Int? = null
  private var matchWinnerIsP1: Boolean? = null

  var snapshot: DotsBoxesSnapshot = DotsBoxesSnapshot()
    private set

  fun resetMatch(newSettings: BoardGameSettings) {
    settings = newSettings
    n = newSettings.dotsGridSize.boxes
    p1Rounds = 0
    p2Rounds = 0
    roundNumber = 1
    resetBoardOnly()
  }

  fun nextRound() {
    roundNumber++
    resetBoardOnly()
  }

  private fun resetBoardOnly() {
    hEdges = IntArray((n + 1) * n)
    vEdges = IntArray(n * (n + 1))
    boxes = IntArray(n * n)
    currentPlayer = if (roundNumber % 2 == 1) 1 else 2
    p1Boxes = 0
    p2Boxes = 0
    lastMove = null
    roundWinner = null
    matchWinnerIsP1 = null
    publish()
  }

  enum class ClaimOutcome { IGNORED, LINE_ONLY, BOX_SCORED, ROUND_FINISHED }

  fun claimEdge(move: DotsMove): ClaimOutcome {
    if (roundWinner != null || matchWinnerIsP1 != null) return ClaimOutcome.IGNORED
    when (move) {
      is DotsMove.Horizontal -> {
        if (move.row !in 0..n || move.col !in 0 until n) return ClaimOutcome.IGNORED
        val idx = move.row * n + move.col
        if (hEdges[idx] != 0) return ClaimOutcome.IGNORED
        hEdges[idx] = currentPlayer
      }
      is DotsMove.Vertical -> {
        if (move.row !in 0 until n || move.col !in 0..n) return ClaimOutcome.IGNORED
        val idx = move.row * (n + 1) + move.col
        if (vEdges[idx] != 0) return ClaimOutcome.IGNORED
        vEdges[idx] = currentPlayer
      }
    }
    lastMove = move

    var scored = 0
    for (r in 0 until n) {
      for (c in 0 until n) {
        if (boxes[r * n + c] == 0 && boxEdgeCount(r, c) == 4) {
          boxes[r * n + c] = currentPlayer
          scored++
          if (currentPlayer == 1) p1Boxes++ else p2Boxes++
        }
      }
    }

    if (p1Boxes + p2Boxes == n * n) {
      roundWinner =
        when {
          p1Boxes > p2Boxes -> 1
          p2Boxes > p1Boxes -> 2
          else -> 0
        }
      if (roundWinner == 1) p1Rounds++
      else if (roundWinner == 2) p2Rounds++

      val winsNeeded = (settings.targetRounds + 1) / 2
      if (p1Rounds >= winsNeeded) matchWinnerIsP1 = true
      else if (p2Rounds >= winsNeeded) matchWinnerIsP1 = false

      publish()
      return ClaimOutcome.ROUND_FINISHED
    }

    if (scored == 0) {
      currentPlayer = if (currentPlayer == 1) 2 else 1
    }
    publish()
    return if (scored > 0) ClaimOutcome.BOX_SCORED else ClaimOutcome.LINE_ONLY
  }

  fun chooseCpuMove(): DotsMove? {
    val all = availableMoves()
    if (all.isEmpty()) return null

    if (settings.cpuDifficulty == CpuDifficulty.ROOKIE) {
      val scoring = all.filter { completesBox(it) }
      return scoring.randomOrNull() ?: all.random()
    }

    // 1. Always capture any 3-sided box
    val scoring = all.filter { completesBox(it) }
    if (scoring.isNotEmpty()) return scoring.first()

    // 2. Pick safe moves that do NOT create a 3-sided box for opponent
    val safe = all.filter { !createsThirdSide(it) }
    if (safe.isNotEmpty()) return safe.random()

    // 3. Forced sacrifice: on ACE pick move that concedes the smallest chain
    if (settings.cpuDifficulty == CpuDifficulty.ACE) {
      return all.minByOrNull { sacrificeSize(it) } ?: all.first()
    }
    return all.random()
  }

  private fun availableMoves(): List<DotsMove> {
    val list = ArrayList<DotsMove>()
    for (r in 0..n) {
      for (c in 0 until n) {
        if (hEdges[r * n + c] == 0) list += DotsMove.Horizontal(r, c)
      }
    }
    for (r in 0 until n) {
      for (c in 0..n) {
        if (vEdges[r * (n + 1) + c] == 0) list += DotsMove.Vertical(r, c)
      }
    }
    return list
  }

  private fun boxEdgeCount(r: Int, c: Int): Int {
    var count = 0
    if (hEdges[r * n + c] != 0) count++
    if (hEdges[(r + 1) * n + c] != 0) count++
    if (vEdges[r * (n + 1) + c] != 0) count++
    if (vEdges[r * (n + 1) + (c + 1)] != 0) count++
    return count
  }

  private fun adjacentBoxes(move: DotsMove): List<Pair<Int, Int>> =
    when (move) {
      is DotsMove.Horizontal ->
        buildList {
          if (move.row > 0) add(move.row - 1 to move.col)
          if (move.row < n) add(move.row to move.col)
        }
      is DotsMove.Vertical ->
        buildList {
          if (move.col > 0) add(move.row to move.col - 1)
          if (move.col < n) add(move.row to move.col)
        }
    }

  private fun completesBox(move: DotsMove): Boolean =
    adjacentBoxes(move).any { (r, c) -> boxEdgeCount(r, c) == 3 }

  private fun createsThirdSide(move: DotsMove): Boolean =
    adjacentBoxes(move).any { (r, c) -> boxEdgeCount(r, c) == 2 }

  private fun sacrificeSize(move: DotsMove): Int {
    val hCopy = hEdges.copyOf()
    val vCopy = vEdges.copyOf()
    when (move) {
      is DotsMove.Horizontal -> hCopy[move.row * n + move.col] = 2
      is DotsMove.Vertical -> vCopy[move.row * (n + 1) + move.col] = 2
    }
    // Count greedy chain length opponent can claim immediately
    var conceded = 0
    var progress = true
    while (progress) {
      progress = false
      for (r in 0 until n) {
        for (c in 0 until n) {
          val cnt =
            (if (hCopy[r * n + c] != 0) 1 else 0) +
              (if (hCopy[(r + 1) * n + c] != 0) 1 else 0) +
              (if (vCopy[r * (n + 1) + c] != 0) 1 else 0) +
              (if (vCopy[r * (n + 1) + c + 1] != 0) 1 else 0)
          if (cnt == 3) {
            hCopy[r * n + c] = 1
            hCopy[(r + 1) * n + c] = 1
            vCopy[r * (n + 1) + c] = 1
            vCopy[r * (n + 1) + c + 1] = 1
            conceded++
            progress = true
          }
        }
      }
    }
    return conceded
  }

  private fun publish() {
    snapshot =
      DotsBoxesSnapshot(
        gridBoxes = n,
        hEdges = hEdges.toList(),
        vEdges = vEdges.toList(),
        boxes = boxes.toList(),
        currentPlayer = currentPlayer,
        p1Boxes = p1Boxes,
        p2Boxes = p2Boxes,
        p1Rounds = p1Rounds,
        p2Rounds = p2Rounds,
        roundNumber = roundNumber,
        lastMove = lastMove,
        roundWinner = roundWinner,
        matchWinnerIsP1 = matchWinnerIsP1,
      )
  }
}
