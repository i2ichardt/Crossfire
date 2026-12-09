package com.example.minesweeper

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.MinesweeperGridSize
import com.example.model.MinesweeperSettings
import com.example.model.MinesweeperVariant
import kotlin.random.Random

enum class MineSoundEvent {
  DIG_TILE,
  FLOOD_CLEAR,
  FLAG_TOGGLE,
  MINE_EXPLODE,
  BOARD_CLEARED,
}

data class MineCellSnapshot(
  val index: Int,
  val isRevealed: Boolean,
  val isFlagged: Boolean,
  val isMine: Boolean,
  val adjacentMines: Int,
  val detonated: Boolean,
)

data class MineBoardSnapshot(
  val cols: Int,
  val rows: Int,
  val mineCount: Int,
  val safeTotal: Int,
  val safeRevealed: Int,
  val flagsPlaced: Int,
  val score: Int,
  val roundsWon: Int,
  val stunTimer: Float,
  val exploded: Boolean,
  val cells: List<MineCellSnapshot>,
)

data class MinesweeperSnapshot(
  val variant: MinesweeperVariant = MinesweeperVariant.CLASSIC_RACE,
  val roundNumber: Int = 1,
  val targetRounds: Int = 3,
  val p1Board: MineBoardSnapshot,
  val p2Board: MineBoardSnapshot,
  val elapsedSec: Float = 0f,
  val statusBanner: String = "TAP TO DIG · LONG-PRESS OR FLAG TO MARK MINES!",
  val winnerIsP1: Boolean? = null,
)

private class MutableMineCell(
  val index: Int,
  var isMine: Boolean = false,
  var adjacent: Int = 0,
  var revealed: Boolean = false,
  var flagged: Boolean = false,
  var detonated: Boolean = false,
)

private class MutableMineBoard(
  val cols: Int,
  val rows: Int,
  val mineCount: Int,
) {
  val cells = Array(cols * rows) { MutableMineCell(it) }
  var safeTotal: Int = cols * rows - mineCount
  var safeRevealed: Int = 0
  var flagsPlaced: Int = 0
  var score: Int = 0
  var roundsWon: Int = 0
  var stunTimer: Float = 0f
  var exploded: Boolean = false

  fun loadTemplate(mineFlags: BooleanArray, adjCounts: IntArray, safeStartIdx: Int) {
    safeRevealed = 0
    flagsPlaced = 0
    score = 0
    stunTimer = 0f
    exploded = false
    for (i in cells.indices) {
      val c = cells[i]
      c.isMine = mineFlags[i]
      c.adjacent = adjCounts[i]
      c.revealed = false
      c.flagged = false
      c.detonated = false
    }
    // Fair symmetrical opening cascade at guaranteed 0-adjacent cell
    revealFlood(safeStartIdx)
  }

  fun neighbors(idx: Int): List<Int> {
    val cx = idx % cols
    val cy = idx / cols
    val list = ArrayList<Int>(8)
    for (dy in -1..1) {
      for (dx in -1..1) {
        if (dx == 0 && dy == 0) continue
        val nx = cx + dx
        val ny = cy + dy
        if (nx in 0 until cols && ny in 0 until rows) {
          list.add(ny * cols + nx)
        }
      }
    }
    return list
  }

  fun revealFlood(startIdx: Int): Int {
    val start = cells[startIdx]
    if (start.revealed || start.flagged || start.isMine) return 0
    var newlyRevealed = 0
    val queue = ArrayDeque<Int>()
    queue.addLast(startIdx)
    start.revealed = true
    safeRevealed++
    newlyRevealed++

    while (queue.isNotEmpty()) {
      val cur = queue.removeFirst()
      if (cells[cur].adjacent != 0) continue
      for (n in neighbors(cur)) {
        val nc = cells[n]
        if (!nc.revealed && !nc.flagged && !nc.isMine) {
          nc.revealed = true
          safeRevealed++
          newlyRevealed++
          if (nc.adjacent == 0) {
            queue.addLast(n)
          }
        }
      }
    }
    return newlyRevealed
  }

  fun toSnapshot(): MineBoardSnapshot =
    MineBoardSnapshot(
      cols = cols,
      rows = rows,
      mineCount = mineCount,
      safeTotal = safeTotal,
      safeRevealed = safeRevealed,
      flagsPlaced = flagsPlaced,
      score = score,
      roundsWon = roundsWon,
      stunTimer = stunTimer,
      exploded = exploded,
      cells =
        cells.map {
          MineCellSnapshot(
            index = it.index,
            isRevealed = it.revealed,
            isFlagged = it.flagged,
            isMine = it.isMine,
            adjacentMines = it.adjacent,
            detonated = it.detonated,
          )
        },
    )
}

class MinesweeperEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    private const val MINE_STUN_SEC = 2.4f
  }

  private var settings = MinesweeperSettings()
  private var rng = Random(System.currentTimeMillis())

  private var p1Board = MutableMineBoard(10, 10, 16)
  private var p2Board = MutableMineBoard(10, 10, 16)

  private var roundNumber = 1
  private var roundOverTimer = 0f
  private var elapsedSec = 0f
  private var cpuThinkTimer = 0.5f
  private var statusBanner = "RACE TO CLEAR ALL SAFE TILES!"
  private var winnerIsP1: Boolean? = null

  var snapshot: MinesweeperSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(MinesweeperSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: MinesweeperSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    roundNumber = 1
    roundOverTimer = 0f
    elapsedSec = 0f
    winnerIsP1 = null
    p1Board = MutableMineBoard(newSettings.gridSize.cols, newSettings.gridSize.rows, newSettings.gridSize.mineCount)
    p2Board = MutableMineBoard(newSettings.gridSize.cols, newSettings.gridSize.rows, newSettings.gridSize.mineCount)
    dealSymmetricalRound()
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: MinesweeperSettings) {
    val needsNewBoard = newSettings.gridSize != settings.gridSize
    settings = newSettings
    if (needsNewBoard && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  private fun dealSymmetricalRound() {
    val g = settings.gridSize
    val total = g.cols * g.rows
    val safeStartIdx = (g.rows / 2) * g.cols + (g.cols / 2)
    val startRow = safeStartIdx / g.cols
    val startCol = safeStartIdx % g.cols

    // Keep the 3x3 zone around safeStartIdx completely mine-free so initial flood is clean & fair
    val eligible =
      (0 until total).filter { idx ->
        val r = idx / g.cols
        val c = idx % g.cols
        kotlin.math.abs(r - startRow) > 1 || kotlin.math.abs(c - startCol) > 1
      }.shuffled(rng)

    val mineFlags = BooleanArray(total)
    for (i in 0 until g.mineCount.coerceAtMost(eligible.size)) {
      mineFlags[eligible[i]] = true
    }

    val adjCounts = IntArray(total)
    for (idx in 0 until total) {
      if (mineFlags[idx]) continue
      val r = idx / g.cols
      val c = idx % g.cols
      var count = 0
      for (dy in -1..1) {
        for (dx in -1..1) {
          if (dx == 0 && dy == 0) continue
          val nr = r + dy
          val nc = c + dx
          if (nr in 0 until g.rows && nc in 0 until g.cols && mineFlags[nr * g.cols + nc]) {
            count++
          }
        }
      }
      adjCounts[idx] = count
    }

    p1Board.loadTemplate(mineFlags, adjCounts, safeStartIdx)
    p2Board.loadTemplate(mineFlags, adjCounts, safeStartIdx)
    roundOverTimer = 0f
    cpuThinkTimer = computeCpuThinkInterval()
    statusBanner =
      when (settings.variant) {
        MinesweeperVariant.CLASSIC_RACE -> "ROUND $roundNumber — CLEAR SAFE TILES FIRST!"
        MinesweeperVariant.SUDDEN_DETONATE -> "ROUND $roundNumber — ONE MINE & YOU'RE OUT!"
        MinesweeperVariant.FLAG_BLITZ -> "ROUND $roundNumber — FLAG & FLOOD FOR POINTS!"
      }
  }

  fun digCell(isP1: Boolean, cellIndex: Int, outEvents: MutableList<MineSoundEvent>) {
    if (winnerIsP1 != null || roundOverTimer > 0f) return
    val board = if (isP1) p1Board else p2Board
    val rival = if (isP1) p2Board else p1Board
    if (board.stunTimer > 0f || board.exploded || cellIndex !in board.cells.indices) return

    val cell = board.cells[cellIndex]
    if (cell.flagged) return

    if (cell.revealed) {
      // Smart Chording: if flagged neighbor count matches cell.adjacent, dig all unflagged hidden neighbors!
      if (cell.adjacent > 0) {
        val neigh = board.neighbors(cellIndex)
        val flagCount = neigh.count { board.cells[it].flagged }
        if (flagCount == cell.adjacent) {
          for (nIdx in neigh) {
            val nCell = board.cells[nIdx]
            if (!nCell.revealed && !nCell.flagged) {
              digSingleUnrevealed(board, rival, isP1, nIdx, outEvents)
              if (winnerIsP1 != null || roundOverTimer > 0f) break
            }
          }
        }
      }
    } else {
      digSingleUnrevealed(board, rival, isP1, cellIndex, outEvents)
    }

    snapshot = buildSnapshot()
  }

  private fun digSingleUnrevealed(
    board: MutableMineBoard,
    rival: MutableMineBoard,
    isP1: Boolean,
    cellIndex: Int,
    outEvents: MutableList<MineSoundEvent>,
  ) {
    val cell = board.cells[cellIndex]
    if (cell.revealed || cell.flagged) return
    val pName = if (isP1) "P1" else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

    if (cell.isMine) {
      cell.revealed = true
      cell.detonated = true
      outEvents.add(MineSoundEvent.MINE_EXPLODE)
      if (settings.variant == MinesweeperVariant.SUDDEN_DETONATE) {
        board.exploded = true
        // Reveal all mines on the exploded board
        for (c in board.cells) {
          if (c.isMine) c.revealed = true
        }
        awardRound(p1Won = !isP1, msg = "$pName HIT A MINE! ${if (!isP1) "P1" else "RIVAL"} TAKES ROUND!", outEvents = outEvents)
      } else {
        board.stunTimer = MINE_STUN_SEC
        board.score = (board.score - 20).coerceAtLeast(0)
        statusBanner = "$pName HIT A MINE! FROZEN 2.4s"
      }
    } else {
      val opened = board.revealFlood(cellIndex)
      board.score += opened * 4 + (if (opened > 3) 8 else 0)
      outEvents.add(if (opened > 2) MineSoundEvent.FLOOD_CLEAR else MineSoundEvent.DIG_TILE)
      if (board.safeRevealed >= board.safeTotal) {
        board.score += 50
        outEvents.add(MineSoundEvent.BOARD_CLEARED)
        val p1WonRound =
          if (settings.variant == MinesweeperVariant.FLAG_BLITZ) {
            if (board.score == rival.score) isP1 else (if (isP1) board.score > rival.score else rival.score > board.score)
          } else {
            isP1
          }
        awardRound(p1Won = p1WonRound, msg = "$pName SWEPT THE BOARD!", outEvents = outEvents)
      }
    }
  }

  fun toggleFlag(isP1: Boolean, cellIndex: Int, outEvents: MutableList<MineSoundEvent>) {
    if (winnerIsP1 != null || roundOverTimer > 0f) return
    val board = if (isP1) p1Board else p2Board
    if (board.stunTimer > 0f || board.exploded || cellIndex !in board.cells.indices) return
    val cell = board.cells[cellIndex]
    if (cell.revealed) return
    cell.flagged = !cell.flagged
    if (cell.flagged) {
      board.flagsPlaced++
      if (cell.isMine && settings.variant == MinesweeperVariant.FLAG_BLITZ) board.score += 3
    } else {
      board.flagsPlaced = (board.flagsPlaced - 1).coerceAtLeast(0)
    }
    outEvents.add(MineSoundEvent.FLAG_TOGGLE)
    snapshot = buildSnapshot()
  }

  private fun awardRound(p1Won: Boolean, msg: String, outEvents: MutableList<MineSoundEvent>) {
    if (p1Won) p1Board.roundsWon++ else p2Board.roundsWon++
    statusBanner = msg
    if (p1Board.roundsWon >= settings.targetRounds) {
      winnerIsP1 = true
    } else if (p2Board.roundsWon >= settings.targetRounds) {
      winnerIsP1 = false
    } else {
      roundOverTimer = 1.45f
    }
  }

  fun step(dt: Float, outEvents: MutableList<MineSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dt

    p1Board.stunTimer = (p1Board.stunTimer - dt).coerceAtLeast(0f)
    p2Board.stunTimer = (p2Board.stunTimer - dt).coerceAtLeast(0f)

    if (roundOverTimer > 0f) {
      roundOverTimer -= dt
      if (roundOverTimer <= 0f) {
        roundNumber++
        dealSymmetricalRound()
      }
      snapshot = buildSnapshot()
      return winnerIsP1 != null
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && p2Board.stunTimer <= 0f && !p2Board.exploded) {
      cpuThinkTimer -= dt
      if (cpuThinkTimer <= 0f) {
        cpuThinkTimer = computeCpuThinkInterval()
        performCpuMove(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun computeCpuThinkInterval(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.85f
      CpuDifficulty.CHALLENGER -> 0.50f
      CpuDifficulty.ACE -> 0.28f
    }

  private fun performCpuMove(outEvents: MutableList<MineSoundEvent>) {
    val b = p2Board
    // 1. Flag guaranteed mines and dig guaranteed safe neighbors around revealed numbers
    val blunderChance =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.14f
        CpuDifficulty.CHALLENGER -> 0.04f
        CpuDifficulty.ACE -> 0.0f
      }
    if (rng.nextFloat() < blunderChance) {
      val hidden = b.cells.filter { !it.revealed && !it.flagged }
      if (hidden.isNotEmpty()) {
        digCell(isP1 = false, cellIndex = hidden[rng.nextInt(hidden.size)].index, outEvents = outEvents)
        return
      }
    }

    for (cell in b.cells) {
      if (!cell.revealed || cell.adjacent <= 0) continue
      val neigh = b.neighbors(cell.index)
      val unrevealedUnflagged = neigh.filter { !b.cells[it].revealed && !b.cells[it].flagged }
      val flaggedCount = neigh.count { b.cells[it].flagged }

      // All remaining unrevealed neighbors must be mines -> flag one
      if (unrevealedUnflagged.isNotEmpty() && flaggedCount + unrevealedUnflagged.size == cell.adjacent) {
        toggleFlag(isP1 = false, cellIndex = unrevealedUnflagged.first(), outEvents = outEvents)
        return
      }
      // All mines around this cell are flagged -> dig first safe neighbor!
      if (unrevealedUnflagged.isNotEmpty() && flaggedCount == cell.adjacent) {
        digCell(isP1 = false, cellIndex = unrevealedUnflagged.first(), outEvents = outEvents)
        return
      }
    }

    // 2. Fallback educated move: prefer safe frontier cell or safe guess on higher difficulty
    val safeHidden = b.cells.filter { !it.revealed && !it.flagged && !it.isMine }
    val allHidden = b.cells.filter { !it.revealed && !it.flagged }
    val pick =
      if (settings.cpuDifficulty == CpuDifficulty.ACE && safeHidden.isNotEmpty()) {
        safeHidden[rng.nextInt(safeHidden.size)]
      } else if (allHidden.isNotEmpty()) {
        allHidden[rng.nextInt(allHidden.size)]
      } else {
        null
      }
    if (pick != null) {
      digCell(isP1 = false, cellIndex = pick.index, outEvents = outEvents)
    }
  }

  private fun buildSnapshot(): MinesweeperSnapshot =
    MinesweeperSnapshot(
      variant = settings.variant,
      roundNumber = roundNumber,
      targetRounds = settings.targetRounds,
      p1Board = p1Board.toSnapshot(),
      p2Board = p2Board.toSnapshot(),
      elapsedSec = elapsedSec,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}
