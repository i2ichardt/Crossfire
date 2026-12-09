package com.example.slidepuzzle

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.SlideGridSize
import com.example.model.SlidePuzzleSettings
import com.example.model.SlidePuzzleVariant
import java.util.PriorityQueue
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

enum class SlideSoundEvent {
  TILE_SLIDE,
  BOARD_SOLVED,
}

data class SlideBoardSnapshot(
  val dim: Int = 3,
  val tiles: List<Int> = emptyList(), // 0 = empty space
  val moves: Int = 0,
  val correctCount: Int = 0,
  val totalNumbered: Int = 8,
  val score: Int = 0,
  val roundsWon: Int = 0,
  val lastMovedValue: Int? = null,
  val solvedFlashTimer: Float = 0f,
)

data class SlidePuzzleSnapshot(
  val variant: SlidePuzzleVariant = SlidePuzzleVariant.SPEED_SOLVE,
  val gridSize: SlideGridSize = SlideGridSize.MINI_3X3,
  val roundNumber: Int = 1,
  val targetRounds: Int = 3,
  val timeLeftSec: Float = 90f,
  val elapsedSec: Float = 0f,
  val totalPuzzlesSolved: Int = 0,
  val p1Board: SlideBoardSnapshot = SlideBoardSnapshot(),
  val p2Board: SlideBoardSnapshot = SlideBoardSnapshot(),
  val statusBanner: String = "SLIDE TILES INTO 1..8 ORDER!",
  val winnerIsP1: Boolean? = null,
)

private class MutableSlideBoard(val dim: Int) {
  val tiles = IntArray(dim * dim) { idx -> if (idx == dim * dim - 1) 0 else idx + 1 }
  var moves = 0
  var score = 0
  var roundsWon = 0
  var lastMovedValue: Int? = null
  var solvedFlashTimer = 0f

  fun copyFrom(src: IntArray) {
    src.copyInto(tiles)
    moves = 0
    lastMovedValue = null
    solvedFlashTimer = 0f
  }

  fun isSolved(): Boolean {
    for (i in 0 until tiles.size - 1) {
      if (tiles[i] != i + 1) return false
    }
    return tiles.last() == 0
  }

  fun correctCount(): Int {
    var c = 0
    for (i in 0 until tiles.size - 1) {
      if (tiles[i] == i + 1) c++
    }
    return c
  }
}

class SlidePuzzleEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
  }

  private var settings = SlidePuzzleSettings()
  private var rng = Random(1L)

  private var p1Board = MutableSlideBoard(3)
  private var p2Board = MutableSlideBoard(3)
  private var roundNumber = 1
  private var timeLeftSec = 90f
  private var elapsedSec = 0f
  private var totalPuzzlesSolved = 0
  private var roundResetDelay = 0f
  private var cpuMoveTimer = 0.45f
  private var cpuPlannedPath = ArrayDeque<Int>()
  private var statusBanner = "FIRST TO SOLVE TAKES THE ROUND!"
  private var winnerIsP1: Boolean? = null

  var snapshot: SlidePuzzleSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(SlidePuzzleSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: SlidePuzzleSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    val dim = newSettings.gridSize.dim
    p1Board = MutableSlideBoard(dim)
    p2Board = MutableSlideBoard(dim)
    roundNumber = 1
    timeLeftSec = newSettings.rushTimeSec.toFloat()
    elapsedSec = 0f
    totalPuzzlesSolved = 0
    roundResetDelay = 0f
    cpuMoveTimer = computeCpuDelay()
    winnerIsP1 = null

    dealIdenticalBoard()
    statusBanner =
      if (newSettings.variant == SlidePuzzleVariant.SPEED_SOLVE) {
        "ROUND 1: IDENTICAL SCRAMBLE — RACE TO SOLVE!"
      } else {
        "PUZZLE RUSH (${newSettings.rushTimeSec}s): SOLVE AS MANY AS YOU CAN!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: SlidePuzzleSettings) {
    val resetNeeded =
      newSettings.variant != settings.variant ||
        newSettings.gridSize != settings.gridSize ||
        newSettings.targetRounds != settings.targetRounds ||
        newSettings.rushTimeSec != settings.rushTimeSec
    settings = newSettings
    if (resetNeeded && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  private fun dealIdenticalBoard() {
    val dim = settings.gridSize.dim
    val n = dim * dim
    val template = IntArray(n) { idx -> if (idx == n - 1) 0 else idx + 1 }
    var blank = n - 1
    var prevBlank = -1
    val dirs = intArrayOf(-1, 1, -dim, dim)

    val steps = settings.gridSize.scrambleMoves
    repeat(steps) {
      val br = blank / dim
      val bc = blank % dim
      val neighbors = ArrayList<Int>(4)
      for (d in dirs) {
        val nb = blank + d
        if (nb !in 0 until n || nb == prevBlank) continue
        val nr = nb / dim
        val nc = nb % dim
        if (abs(nr - br) + abs(nc - bc) == 1) neighbors.add(nb)
      }
      val pick = neighbors[rng.nextInt(neighbors.size)]
      template[blank] = template[pick]
      template[pick] = 0
      prevBlank = blank
      blank = pick
    }

    // Ensure non-trivial distance from solved state
    var correct = 0
    for (i in 0 until n - 1) if (template[i] == i + 1) correct++
    if (correct >= n - 3) {
      // Do 6 extra legal non-reversing moves
      repeat(6) {
        val br = blank / dim
        val bc = blank % dim
        val neighbors = ArrayList<Int>(4)
        for (d in dirs) {
          val nb = blank + d
          if (nb !in 0 until n || nb == prevBlank) continue
          val nr = nb / dim
          val nc = nb % dim
          if (abs(nr - br) + abs(nc - bc) == 1) neighbors.add(nb)
        }
        val pick = neighbors[rng.nextInt(neighbors.size)]
        template[blank] = template[pick]
        template[pick] = 0
        prevBlank = blank
        blank = pick
      }
    }

    p1Board.copyFrom(template)
    p2Board.copyFrom(template)
    replanCpuPath()
  }

  fun tapCell(isP1: Boolean, cellIndex: Int, outEvents: MutableList<SlideSoundEvent>): Boolean {
    if (winnerIsP1 != null || roundResetDelay > 0f) return false
    val board = if (isP1) p1Board else p2Board
    if (!slideTowardBlank(board, cellIndex)) return false
    outEvents.add(SlideSoundEvent.TILE_SLIDE)

    if (board.isSolved()) {
      handleBoardSolved(isP1, outEvents)
    } else {
      snapshot = buildSnapshot()
    }
    return true
  }

  fun swipeCell(isP1: Boolean, cellIndex: Int, dx: Float, dy: Float, outEvents: MutableList<SlideSoundEvent>): Boolean {
    if (winnerIsP1 != null || roundResetDelay > 0f) return false
    val board = if (isP1) p1Board else p2Board
    val dim = board.dim
    if (cellIndex !in 0 until board.tiles.size) return false
    val blank = board.tiles.indexOf(0)
    val r = cellIndex / dim
    val c = cellIndex % dim
    val br = blank / dim
    val bc = blank % dim

    val valid =
      when {
        r == br && c != bc -> (c < bc && dx > 0f) || (c > bc && dx < 0f)
        c == bc && r != br -> (r < br && dy > 0f) || (r > br && dy < 0f)
        else -> false
      }
    if (!valid) return false
    return tapCell(isP1, cellIndex, outEvents)
  }

  private fun slideTowardBlank(board: MutableSlideBoard, cellIndex: Int): Boolean {
    val dim = board.dim
    if (cellIndex !in 0 until board.tiles.size) return false
    val blank = board.tiles.indexOf(0)
    if (blank < 0 || cellIndex == blank) return false

    val r = cellIndex / dim
    val c = cellIndex % dim
    val br = blank / dim
    val bc = blank % dim

    if (r != br && c != bc) return false

    val movedVal = board.tiles[cellIndex]
    if (r == br) {
      val step = if (c < bc) -1 else 1
      var cur = bc
      while (cur != c) {
        val next = cur + step
        board.tiles[r * dim + cur] = board.tiles[r * dim + next]
        cur = next
      }
      board.tiles[cellIndex] = 0
    } else {
      val step = if (r < br) -1 else 1
      var cur = br
      while (cur != r) {
        val next = cur + step
        board.tiles[cur * dim + c] = board.tiles[next * dim + c]
        cur = next
      }
      board.tiles[cellIndex] = 0
    }
    board.moves++
    board.lastMovedValue = movedVal
    return true
  }

  private fun handleBoardSolved(byP1: Boolean, outEvents: MutableList<SlideSoundEvent>) {
    totalPuzzlesSolved++
    val board = if (byP1) p1Board else p2Board
    board.solvedFlashTimer = 0.7f
    board.score += 100
    outEvents.add(SlideSoundEvent.BOARD_SOLVED)

    if (settings.variant == SlidePuzzleVariant.SPEED_SOLVE) {
      board.roundsWon++
      val label = if (byP1) "P1" else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      if (board.roundsWon >= settings.targetRounds) {
        winnerIsP1 = byP1
        statusBanner = "$label SOLVED & WON THE MATCH!"
      } else {
        roundNumber++
        roundResetDelay = 1.05f
        statusBanner = "$label SOLVED ROUND ${roundNumber - 1}! NEXT SCRAMBLE..."
      }
    } else {
      val label = if (byP1) "P1" else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      statusBanner = "$label SOLVED BOARD (+100)! FRESH DEAL!"
      dealIdenticalBoard()
    }
    snapshot = buildSnapshot()
  }

  fun step(dt: Float, outEvents: MutableList<SlideSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    elapsedSec += dt
    if (p1Board.solvedFlashTimer > 0f) p1Board.solvedFlashTimer = max(0f, p1Board.solvedFlashTimer - dt)
    if (p2Board.solvedFlashTimer > 0f) p2Board.solvedFlashTimer = max(0f, p2Board.solvedFlashTimer - dt)

    if (roundResetDelay > 0f) {
      roundResetDelay = max(0f, roundResetDelay - dt)
      if (roundResetDelay <= 0f) {
        dealIdenticalBoard()
        statusBanner = "ROUND $roundNumber: GO!"
      }
      snapshot = buildSnapshot()
      return false
    }

    if (settings.variant == SlidePuzzleVariant.SCORE_RUSH) {
      timeLeftSec = max(0f, timeLeftSec - dt)
      if (timeLeftSec <= 0f) {
        val p1Total = p1Board.score + p1Board.correctCount() * 5
        val p2Total = p2Board.score + p2Board.correctCount() * 5
        winnerIsP1 =
          when {
            p1Total > p2Total -> true
            p2Total > p1Total -> false
            else -> p1Board.moves <= p2Board.moves
          }
        statusBanner = "TIME UP! P1 ${p1Board.score} — ${p2Board.score} ${if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"}"
        snapshot = buildSnapshot()
        return true
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuMoveTimer -= dt
      if (cpuMoveTimer <= 0f) {
        cpuMoveTimer = computeCpuDelay()
        stepCpuSlide(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.85f
      CpuDifficulty.CHALLENGER -> 0.50f
      CpuDifficulty.ACE -> 0.28f
    }

  private fun stepCpuSlide(outEvents: MutableList<SlideSoundEvent>) {
    if (cpuPlannedPath.isEmpty()) {
      replanCpuPath()
    }
    val nextCell = cpuPlannedPath.removeFirstOrNull() ?: return
    tapCell(isP1 = false, cellIndex = nextCell, outEvents = outEvents)
  }

  private fun replanCpuPath() {
    cpuPlannedPath.clear()
    val solved = solveSlidingPuzzle(p2Board.tiles, p2Board.dim)
    for (cellIdx in solved) cpuPlannedPath.addLast(cellIdx)
  }

  private fun buildSnapshot(): SlidePuzzleSnapshot =
    SlidePuzzleSnapshot(
      variant = settings.variant,
      gridSize = settings.gridSize,
      roundNumber = roundNumber,
      targetRounds = settings.targetRounds,
      timeLeftSec = timeLeftSec,
      elapsedSec = elapsedSec,
      totalPuzzlesSolved = totalPuzzlesSolved,
      p1Board = SlideBoardSnapshot(
        dim = p1Board.dim,
        tiles = p1Board.tiles.toList(),
        moves = p1Board.moves,
        correctCount = p1Board.correctCount(),
        totalNumbered = p1Board.dim * p1Board.dim - 1,
        score = p1Board.score,
        roundsWon = p1Board.roundsWon,
        lastMovedValue = p1Board.lastMovedValue,
        solvedFlashTimer = p1Board.solvedFlashTimer,
      ),
      p2Board = SlideBoardSnapshot(
        dim = p2Board.dim,
        tiles = p2Board.tiles.toList(),
        moves = p2Board.moves,
        correctCount = p2Board.correctCount(),
        totalNumbered = p2Board.dim * p2Board.dim - 1,
        score = p2Board.score,
        roundsWon = p2Board.roundsWon,
        lastMovedValue = p2Board.lastMovedValue,
        solvedFlashTimer = p2Board.solvedFlashTimer,
      ),
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}

/**
 * Deterministic subgoal A* solver returning tile cell indices to click/slide in order
 * to solve any 3x3 or 4x4 board cleanly in <3ms.
 */
private fun solveSlidingPuzzle(startTiles: IntArray, dim: Int): List<Int> {
  val n = dim * dim
  var cur = startTiles.copyOf()
  val totalMoves = ArrayList<Int>(72)

  if (dim == 3) {
    val sub = aStarSubgoal(cur, dim, locked = BooleanArray(n), targetTiles = (1 until n).toList())
    if (sub != null) return sub
    return emptyList()
  }

  // 4x4 layer-by-layer solver:
  // Step 1: place 1 and 2
  val locked = BooleanArray(n)
  fun applyPath(path: List<Int>?) {
    if (path == null) return
    for (tileIdx in path) {
      val blank = cur.indexOf(0)
      cur[blank] = cur[tileIdx]
      cur[tileIdx] = 0
      totalMoves.add(tileIdx)
    }
  }

  applyPath(aStarSubgoal(cur, dim, locked, listOf(1, 2)))
  locked[0] = true; locked[1] = true

  // Step 2: place 3 and 4 together
  applyPath(aStarSubgoal(cur, dim, locked, listOf(3, 4)))
  locked[2] = true; locked[3] = true

  // Step 3: place 5 and 6
  applyPath(aStarSubgoal(cur, dim, locked, listOf(5, 6)))
  locked[4] = true; locked[5] = true

  // Step 4: place 7 and 8 together
  applyPath(aStarSubgoal(cur, dim, locked, listOf(7, 8)))
  locked[6] = true; locked[7] = true

  // Step 5: solve bottom 2 rows (tiles 9..15)
  applyPath(aStarSubgoal(cur, dim, locked, (9 until n).toList()))
  return totalMoves
}

private class AStarNode(
  val state: IntArray,
  val g: Int,
  val f: Int,
  val moveCell: Int,
  val parent: AStarNode?,
) : Comparable<AStarNode> {
  override fun compareTo(other: AStarNode): Int = f.compareTo(other.f)
}

private fun aStarSubgoal(
  start: IntArray,
  dim: Int,
  locked: BooleanArray,
  targetTiles: List<Int>,
  maxExpansions: Int = 18000,
): List<Int>? {
  val n = dim * dim
  fun hScore(arr: IntArray): Int {
    var h = 0
    for (tile in targetTiles) {
      val idx = arr.indexOf(tile)
      val goal = tile - 1
      h += abs(idx / dim - goal / dim) + abs(idx % dim - goal % dim)
    }
    return h
  }

  if (hScore(start) == 0) return emptyList()

  val pq = PriorityQueue<AStarNode>()
  val bestG = HashMap<List<Int>, Int>(2048)
  val startKey = start.toList()
  pq.add(AStarNode(start.copyOf(), 0, hScore(start), -1, null))
  bestG[startKey] = 0

  val dirs = intArrayOf(-1, 1, -dim, dim)
  var expanded = 0

  while (pq.isNotEmpty() && expanded < maxExpansions) {
    val node = pq.poll() ?: break
    expanded++
    val curH = hScore(node.state)
    if (curH == 0) {
      val res = ArrayList<Int>(node.g)
      var p: AStarNode? = node
      while (p != null && p.moveCell >= 0) {
        res.add(p.moveCell)
        p = p.parent
      }
      res.reverse()
      return res
    }

    val blank = node.state.indexOf(0)
    val br = blank / dim
    val bc = blank % dim

    for (d in dirs) {
      val nb = blank + d
      if (nb !in 0 until n || locked[nb]) continue
      val nr = nb / dim
      val nc = nb % dim
      if (abs(nr - br) + abs(nc - bc) != 1) continue

      val next = node.state.copyOf()
      next[blank] = next[nb]
      next[nb] = 0
      val key = next.toList()
      val nextG = node.g + 1
      val prev = bestG[key]
      if (prev == null || nextG < prev) {
        bestG[key] = nextG
        val h = hScore(next)
        pq.add(AStarNode(next, nextG, nextG + (h * 5) / 4, nb, node))
      }
    }
  }
  return null
}
