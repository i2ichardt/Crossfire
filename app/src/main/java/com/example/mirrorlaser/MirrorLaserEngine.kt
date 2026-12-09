package com.example.mirrorlaser

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.MirrorGridSize
import com.example.model.MirrorLaserSettings
import com.example.model.MirrorLaserVariant
import kotlin.math.max
import kotlin.random.Random

enum class MirrorSoundEvent {
  MIRROR_FLIP,
  BEAM_GOAL,
}

enum class BeamDir(val dr: Int, val dc: Int) {
  UP(-1, 0),
  RIGHT(0, 1),
  DOWN(1, 0),
  LEFT(0, -1),
}

enum class OpticalCellKind {
  EMPTY,
  WALL,
  EMITTER,
  GOAL,
  MIRROR_SLASH,     // /
  MIRROR_BACKSLASH, // \
}

data class BeamPoint(
  val x: Float, // grid column coordinates [0..dim]
  val y: Float, // grid row coordinates [0..dim]
)

data class MirrorBoardSnapshot(
  val dim: Int = 5,
  val cells: List<OpticalCellKind> = emptyList(),
  val emitterDir: BeamDir = BeamDir.RIGHT,
  val beamPath: List<BeamPoint> = emptyList(),
  val hitsGoal: Boolean = false,
  val moves: Int = 0,
  val score: Int = 0,
  val roundsWon: Int = 0,
  val solvedFlashTimer: Float = 0f,
)

data class MirrorLaserSnapshot(
  val variant: MirrorLaserVariant = MirrorLaserVariant.OPTIC_SPRINT,
  val gridSize: MirrorGridSize = MirrorGridSize.LAB_5X5,
  val roundNumber: Int = 1,
  val targetRounds: Int = 3,
  val timeLeftSec: Float = 75f,
  val totalSolved: Int = 0,
  val p1Board: MirrorBoardSnapshot = MirrorBoardSnapshot(),
  val p2Board: MirrorBoardSnapshot = MirrorBoardSnapshot(),
  val statusBanner: String = "TAP MIRRORS TO BOUNCE THE LASER TO THE GOAL!",
  val winnerIsP1: Boolean? = null,
)

private class MutableOpticalBoard(val dim: Int) {
  val cells = Array(dim * dim) { OpticalCellKind.EMPTY }
  var emitterDir = BeamDir.RIGHT
  var beamPath: List<BeamPoint> = emptyList()
  var hitsGoal: Boolean = false
  var moves: Int = 0
  var score: Int = 0
  var roundsWon: Int = 0
  var solvedFlashTimer: Float = 0f

  fun copyPuzzleFrom(src: Array<OpticalCellKind>, dir: BeamDir) {
    src.copyInto(cells)
    emitterDir = dir
    moves = 0
    solvedFlashTimer = 0f
    recomputeBeam()
  }

  fun recomputeBeam() {
    val trace = traceOpticalBeam(dim, cells, emitterDir)
    beamPath = trace.points
    hitsGoal = trace.hitsGoal
  }

  fun toSnapshot(): MirrorBoardSnapshot =
    MirrorBoardSnapshot(
      dim = dim,
      cells = cells.toList(),
      emitterDir = emitterDir,
      beamPath = beamPath,
      hitsGoal = hitsGoal,
      moves = moves,
      score = score,
      roundsWon = roundsWon,
      solvedFlashTimer = solvedFlashTimer,
    )
}

private data class BeamTraceResult(
  val points: List<BeamPoint>,
  val hitsGoal: Boolean,
  val visitedCells: Set<Int>,
)

private fun traceOpticalBeam(
  dim: Int,
  cells: Array<OpticalCellKind>,
  emitterDir: BeamDir,
): BeamTraceResult {
  val emitterIdx = cells.indexOfFirst { it == OpticalCellKind.EMITTER }
  if (emitterIdx < 0) return BeamTraceResult(emptyList(), false, emptySet())

  var r = emitterIdx / dim
  var c = emitterIdx % dim
  var dr = emitterDir.dr
  var dc = emitterDir.dc

  val pts = ArrayList<BeamPoint>(dim * 3)
  val visitedCells = HashSet<Int>(dim * 3)
  val visitedStates = HashSet<Int>(dim * 4)
  pts.add(BeamPoint(c + 0.5f, r + 0.5f))
  visitedCells.add(emitterIdx)

  var hitsGoal = false
  var steps = 0
  val maxSteps = dim * dim * 3
  while (steps < maxSteps) {
    steps++
    r += dr
    c += dc
    if (r !in 0 until dim || c !in 0 until dim) {
      val edgeX = (c - dc * 0.5f + 0.5f).coerceIn(0f, dim.toFloat())
      val edgeY = (r - dr * 0.5f + 0.5f).coerceIn(0f, dim.toFloat())
      pts.add(BeamPoint(edgeX, edgeY))
      break
    }

    val idx = r * dim + c
    val dirCode = when {
      dr == -1 -> 0
      dc == 1 -> 1
      dr == 1 -> 2
      else -> 3
    }
    val stateKey = idx * 4 + dirCode
    if (!visitedStates.add(stateKey)) break

    visitedCells.add(idx)
    pts.add(BeamPoint(c + 0.5f, r + 0.5f))

    when (cells[idx]) {
      OpticalCellKind.EMPTY -> Unit
      OpticalCellKind.WALL, OpticalCellKind.EMITTER -> break
      OpticalCellKind.GOAL -> {
        hitsGoal = true
        break
      }
      OpticalCellKind.MIRROR_SLASH -> {
        val ndr = -dc
        val ndc = -dr
        dr = ndr
        dc = ndc
      }
      OpticalCellKind.MIRROR_BACKSLASH -> {
        val ndr = dc
        val ndc = dr
        dr = ndr
        dc = ndc
      }
    }
  }
  return BeamTraceResult(pts, hitsGoal, visitedCells)
}

class MirrorLaserEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
  }

  private var settings = MirrorLaserSettings()
  private var rng = Random(1L)

  private var p1Board = MutableOpticalBoard(5)
  private var p2Board = MutableOpticalBoard(5)
  private var roundNumber = 1
  private var timeLeftSec = 75f
  private var totalSolved = 0
  private var roundDelayTimer = 0f
  private var cpuTapTimer = 0.6f
  private val cpuTapPlan = ArrayDeque<Int>()
  private var statusBanner = "TAP MIRRORS TO GUIDE THE LASER INTO THE GOAL!"
  private var winnerIsP1: Boolean? = null

  var snapshot: MirrorLaserSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(MirrorLaserSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: MirrorLaserSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    val dim = newSettings.gridSize.dim
    p1Board = MutableOpticalBoard(dim)
    p2Board = MutableOpticalBoard(dim)
    roundNumber = 1
    timeLeftSec = newSettings.rushTimeSec.toFloat()
    totalSolved = 0
    roundDelayTimer = 0f
    cpuTapTimer = computeCpuDelay()
    winnerIsP1 = null

    dealIdenticalPuzzle()
    statusBanner =
      if (newSettings.variant == MirrorLaserVariant.OPTIC_SPRINT) {
        "ROUND 1: AIM MIRRORS TO HIT THE GOAL FIRST!"
      } else {
        "PHOTON RUSH (${newSettings.rushTimeSec}s): SOLVE THE MOST OPTIC GRIDS!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: MirrorLaserSettings) {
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

  fun tapCell(isP1: Boolean, cellIndex: Int, outEvents: MutableList<MirrorSoundEvent>): Boolean {
    if (winnerIsP1 != null || roundDelayTimer > 0f) return false
    val board = if (isP1) p1Board else p2Board
    if (cellIndex !in board.cells.indices) return false

    val cur = board.cells[cellIndex]
    val next =
      when (cur) {
        OpticalCellKind.MIRROR_SLASH -> OpticalCellKind.MIRROR_BACKSLASH
        OpticalCellKind.MIRROR_BACKSLASH -> OpticalCellKind.MIRROR_SLASH
        else -> return false
      }
    board.cells[cellIndex] = next
    board.moves++
    board.recomputeBeam()
    outEvents.add(MirrorSoundEvent.MIRROR_FLIP)

    if (board.hitsGoal) {
      handleBoardSolved(isP1, outEvents)
    } else {
      snapshot = buildSnapshot()
    }
    return true
  }

  private fun handleBoardSolved(byP1: Boolean, outEvents: MutableList<MirrorSoundEvent>) {
    totalSolved++
    val board = if (byP1) p1Board else p2Board
    board.solvedFlashTimer = 0.75f
    board.score += 100
    outEvents.add(MirrorSoundEvent.BEAM_GOAL)

    val label = if (byP1) "P1" else oppLabel()
    if (settings.variant == MirrorLaserVariant.OPTIC_SPRINT) {
      board.roundsWon++
      if (board.roundsWon >= settings.targetRounds) {
        winnerIsP1 = byP1
        statusBanner = "$label AIMED THE WINNING LASER!"
      } else {
        roundNumber++
        roundDelayTimer = 1.0f
        statusBanner = "$label HIT THE PRISM! NEXT OPTIC GRID..."
      }
    } else {
      statusBanner = "$label LOCKED GOAL (+100)! NEW LASER GRID!"
      dealIdenticalPuzzle()
    }
    snapshot = buildSnapshot()
  }

  fun step(dt: Float, outEvents: MutableList<MirrorSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    if (p1Board.solvedFlashTimer > 0f) p1Board.solvedFlashTimer = max(0f, p1Board.solvedFlashTimer - dt)
    if (p2Board.solvedFlashTimer > 0f) p2Board.solvedFlashTimer = max(0f, p2Board.solvedFlashTimer - dt)

    if (roundDelayTimer > 0f) {
      roundDelayTimer = max(0f, roundDelayTimer - dt)
      if (roundDelayTimer <= 0f) {
        dealIdenticalPuzzle()
        statusBanner = "ROUND $roundNumber: AIM MIRRORS!"
      }
      snapshot = buildSnapshot()
      return false
    }

    if (settings.variant == MirrorLaserVariant.PHOTON_RUSH) {
      timeLeftSec = max(0f, timeLeftSec - dt)
      if (timeLeftSec <= 0f) {
        winnerIsP1 =
          when {
            p1Board.score > p2Board.score -> true
            p2Board.score > p1Board.score -> false
            else -> p1Board.moves <= p2Board.moves
          }
        statusBanner = "TIME UP! P1 ${p1Board.score} — ${p2Board.score} ${oppLabel()}"
        snapshot = buildSnapshot()
        return true
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuTapTimer -= dt
      if (cpuTapTimer <= 0f) {
        cpuTapTimer = computeCpuDelay()
        stepCpuMirror(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.92f + rng.nextFloat() * 0.25f
      CpuDifficulty.CHALLENGER -> 0.56f + rng.nextFloat() * 0.16f
      CpuDifficulty.ACE -> 0.32f + rng.nextFloat() * 0.10f
    }

  private fun stepCpuMirror(outEvents: MutableList<MirrorSoundEvent>) {
    if (cpuTapPlan.isEmpty()) {
      replanCpuTaps()
    }
    if (settings.cpuDifficulty == CpuDifficulty.ROOKIE && rng.nextFloat() < 0.14f) {
      val mirrors = p2Board.cells.indices.filter {
        p2Board.cells[it] == OpticalCellKind.MIRROR_SLASH || p2Board.cells[it] == OpticalCellKind.MIRROR_BACKSLASH
      }
      if (mirrors.isNotEmpty()) {
        tapCell(isP1 = false, cellIndex = mirrors[rng.nextInt(mirrors.size)], outEvents = outEvents)
        cpuTapPlan.clear()
        return
      }
    }
    val nextMirror = cpuTapPlan.removeFirstOrNull() ?: return
    tapCell(isP1 = false, cellIndex = nextMirror, outEvents = outEvents)
  }

  private fun replanCpuTaps() {
    cpuTapPlan.clear()
    val solvedMoves = solveMirrorBoardBfs(p2Board.dim, p2Board.cells, p2Board.emitterDir)
    for (m in solvedMoves) cpuTapPlan.addLast(m)
  }

  private fun dealIdenticalPuzzle() {
    val dim = settings.gridSize.dim
    val (grid, dir) = generateSolvablePuzzle(dim)
    p1Board.copyPuzzleFrom(grid, dir)
    p2Board.copyPuzzleFrom(grid, dir)
    replanCpuTaps()
  }

  private fun generateSolvablePuzzle(dim: Int): Pair<Array<OpticalCellKind>, BeamDir> {
    val targetMirrors = if (dim == 5) 4 else 5

    for (attempt in 0 until 60) {
      val grid = Array(dim * dim) { OpticalCellKind.EMPTY }
      val used = HashSet<Int>()

      // Choose random start on perimeter facing inward
      val edge = rng.nextInt(4)
      var r: Int
      var c: Int
      var dir: BeamDir
      when (edge) {
        0 -> { r = 0; c = 1 + rng.nextInt(dim - 2); dir = BeamDir.DOWN }
        1 -> { r = dim - 1; c = 1 + rng.nextInt(dim - 2); dir = BeamDir.UP }
        2 -> { r = 1 + rng.nextInt(dim - 2); c = 0; dir = BeamDir.RIGHT }
        else -> { r = 1 + rng.nextInt(dim - 2); c = dim - 1; dir = BeamDir.LEFT }
      }
      val startDir = dir
      val emitterIdx = r * dim + c
      grid[emitterIdx] = OpticalCellKind.EMITTER
      used.add(emitterIdx)

      val pathMirrors = ArrayList<Int>(6)
      var validWalk = true

      // Walk & place mirrors
      for (turn in 0 until targetMirrors) {
        val candidates = ArrayList<Pair<Int, Int>>()
        var tr = r + dir.dr
        var tc = c + dir.dc
        while (tr in 0 until dim && tc in 0 until dim) {
          val tidx = tr * dim + tc
          if (tidx in used) break
          // Avoid trapping next step on perimeter facing out if not last segment
          if (turn == targetMirrors - 1 || (tr in 0 until dim && tc in 0 until dim)) {
            candidates.add(tr to tc)
          }
          tr += dir.dr
          tc += dir.dc
        }
        if (candidates.isEmpty()) {
          validWalk = false
          break
        }
        // Prefer interior turn cells so we have room to turn either way
        val interior = candidates.filter { (rr, cc) -> rr in 1 until (dim - 1) || cc in 1 until (dim - 1) }
        val pool = if (interior.isNotEmpty()) interior else candidates
        val (mr, mc) = pool[rng.nextInt(pool.size)]

        // Mark intermediate traveled cells as used so we don't block our own path with future mirrors/walls
        var wr = r + dir.dr
        var wc = c + dir.dc
        while (wr != mr || wc != mc) {
          used.add(wr * dim + wc)
          wr += dir.dr
          wc += dcOrZero(dir)
        }
        val mIdx = mr * dim + mc
        used.add(mIdx)

        // Pick turn (left or right) that keeps at least 1 cell inside the board
        val leftDir = turnLeft(dir)
        val rightDir = turnRight(dir)
        val canLeft = (mr + leftDir.dr) in 0 until dim && (mc + leftDir.dc) in 0 until dim && ((mr + leftDir.dr) * dim + (mc + leftDir.dc)) !in used
        val canRight = (mr + rightDir.dr) in 0 until dim && (mc + rightDir.dc) in 0 until dim && ((mr + rightDir.dr) * dim + (mc + rightDir.dc)) !in used
        val nextDir =
          when {
            canLeft && canRight -> if (rng.nextBoolean()) leftDir else rightDir
            canLeft -> leftDir
            canRight -> rightDir
            else -> {
              validWalk = false
              break
            }
          }

        grid[mIdx] = mirrorForTurn(dir, nextDir)
        pathMirrors.add(mIdx)
        r = mr
        c = mc
        dir = nextDir
      }

      if (!validWalk || pathMirrors.size < 3) continue

      // Place GOAL along final ray
      val goalCandidates = ArrayList<Pair<Int, Int>>()
      var gr = r + dir.dr
      var gc = c + dir.dc
      while (gr in 0 until dim && gc in 0 until dim) {
        val gidx = gr * dim + gc
        if (gidx in used) break
        goalCandidates.add(gr to gc)
        gr += dir.dr
        gc += dir.dc
      }
      if (goalCandidates.isEmpty()) continue
      val (goalR, goalC) = goalCandidates[goalCandidates.size - 1]
      val goalIdx = goalR * dim + goalC
      grid[goalIdx] = OpticalCellKind.GOAL
      used.add(goalIdx)
      // Mark final corridor used
      var fr = r + dir.dr
      var fc = c + dir.dc
      while (fr != goalR || fc != goalC) {
        used.add(fr * dim + fc)
        fr += dir.dr
        fc += dir.dc
      }

      val solutionTrace = traceOpticalBeam(dim, grid, startDir)
      if (!solutionTrace.hitsGoal) continue

      // Add 2..3 extra decoy mirrors and 2 walls on unused cells off the solution beam
      val freeCells =
        (0 until dim * dim)
          .filter { it !in used && it !in solutionTrace.visitedCells }
          .shuffled(rng)
      var freePtr = 0
      val decoyCount = if (dim == 5) 2 else 3
      val decoyMirrors = ArrayList<Int>(decoyCount)
      repeat(decoyCount) {
        if (freePtr < freeCells.size) {
          val cell = freeCells[freePtr++]
          grid[cell] = if (rng.nextBoolean()) OpticalCellKind.MIRROR_SLASH else OpticalCellKind.MIRROR_BACKSLASH
          decoyMirrors.add(cell)
        }
      }
      val wallCount = if (dim == 5) 2 else 3
      repeat(wallCount) {
        if (freePtr < freeCells.size) {
          grid[freeCells[freePtr++]] = OpticalCellKind.WALL
        }
      }

      // Scramble at least 2 solution mirrors and ensure initial trace does NOT already solve!
      val scrambled = grid.copyOf()
      val toFlipCount = minOf(pathMirrors.size, 2 + rng.nextInt(pathMirrors.size - 1))
      for (mIdx in pathMirrors.shuffled(rng).take(toFlipCount)) {
        scrambled[mIdx] = flipMirror(scrambled[mIdx])
      }
      if (traceOpticalBeam(dim, scrambled, startDir).hitsGoal) {
        // Flip one more solution mirror
        val extra = pathMirrors.firstOrNull { scrambled[it] == grid[it] } ?: pathMirrors.first()
        scrambled[extra] = flipMirror(scrambled[extra])
      }
      if (!traceOpticalBeam(dim, scrambled, startDir).hitsGoal) {
        return scrambled to startDir
      }
    }

    // Deterministic guaranteed fallback puzzle if RNG loop ever exhausted
    val fallback = Array(dim * dim) { OpticalCellKind.EMPTY }
    fallback[0] = OpticalCellKind.EMITTER
    fallback[dim - 1] = OpticalCellKind.MIRROR_SLASH // wrong (needs \)
    fallback[(dim - 1) * dim + (dim - 1)] = OpticalCellKind.MIRROR_BACKSLASH // wrong (needs /)
    fallback[(dim - 1) * dim + 1] = OpticalCellKind.MIRROR_SLASH // wrong (needs \)
    fallback[1 * dim + 1] = OpticalCellKind.GOAL
    fallback[1 * dim + 2] = OpticalCellKind.WALL
    fallback[2 * dim + 2] = OpticalCellKind.WALL
    return fallback to BeamDir.RIGHT
  }

  private fun dcOrZero(d: BeamDir): Int = d.dc

  private fun turnLeft(d: BeamDir): BeamDir =
    when (d) {
      BeamDir.UP -> BeamDir.LEFT
      BeamDir.LEFT -> BeamDir.DOWN
      BeamDir.DOWN -> BeamDir.RIGHT
      BeamDir.RIGHT -> BeamDir.UP
    }

  private fun turnRight(d: BeamDir): BeamDir =
    when (d) {
      BeamDir.UP -> BeamDir.RIGHT
      BeamDir.RIGHT -> BeamDir.DOWN
      BeamDir.DOWN -> BeamDir.LEFT
      BeamDir.LEFT -> BeamDir.UP
    }

  private fun mirrorForTurn(inDir: BeamDir, outDir: BeamDir): OpticalCellKind =
    if (-inDir.dc == outDir.dr && -inDir.dr == outDir.dc) {
      OpticalCellKind.MIRROR_SLASH
    } else {
      OpticalCellKind.MIRROR_BACKSLASH
    }

  private fun flipMirror(k: OpticalCellKind): OpticalCellKind =
    if (k == OpticalCellKind.MIRROR_SLASH) OpticalCellKind.MIRROR_BACKSLASH else OpticalCellKind.MIRROR_SLASH

  private fun oppLabel(): String =
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

  private fun buildSnapshot(): MirrorLaserSnapshot =
    MirrorLaserSnapshot(
      variant = settings.variant,
      gridSize = settings.gridSize,
      roundNumber = roundNumber,
      targetRounds = settings.targetRounds,
      timeLeftSec = timeLeftSec,
      totalSolved = totalSolved,
      p1Board = p1Board.toSnapshot(),
      p2Board = p2Board.toSnapshot(),
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}

/**
 * Shortest-tap BFS solver across mirror flip bitmask (up to ~12 mirrors -> < 1ms).
 */
private fun solveMirrorBoardBfs(
  dim: Int,
  cells: Array<OpticalCellKind>,
  emitterDir: BeamDir,
): List<Int> {
  val mirrorIndices =
    cells.indices.filter {
      cells[it] == OpticalCellKind.MIRROR_SLASH || cells[it] == OpticalCellKind.MIRROR_BACKSLASH
    }
  if (mirrorIndices.isEmpty() || mirrorIndices.size > 14) return emptyList()

  val mCount = mirrorIndices.size
  val startMask = 0
  val queue = ArrayDeque<Int>()
  val parentMask = HashMap<Int, Int>(256)
  val flippedMirrorBit = HashMap<Int, Int>(256)

  queue.addLast(startMask)
  parentMask[startMask] = -1

  val work = cells.copyOf()
  var goalMask: Int? = null

  var expansions = 0
  while (queue.isNotEmpty() && expansions < 4096) {
    val mask = queue.removeFirst()
    expansions++

    // Materialize mask
    for (bit in 0 until mCount) {
      val idx = mirrorIndices[bit]
      val base = cells[idx]
      val flipped = ((mask ushr bit) and 1) == 1
      work[idx] =
        if (!flipped) base
        else if (base == OpticalCellKind.MIRROR_SLASH) OpticalCellKind.MIRROR_BACKSLASH
        else OpticalCellKind.MIRROR_SLASH
    }

    if (traceOpticalBeam(dim, work, emitterDir).hitsGoal) {
      goalMask = mask
      break
    }

    for (bit in 0 until mCount) {
      val nextMask = mask xor (1 shl bit)
      if (!parentMask.containsKey(nextMask)) {
        parentMask[nextMask] = mask
        flippedMirrorBit[nextMask] = bit
        queue.addLast(nextMask)
      }
    }
  }

  val found = goalMask ?: return emptyList()
  val taps = ArrayList<Int>(8)
  var cur = found
  while (cur != startMask) {
    val bit = flippedMirrorBit[cur] ?: break
    taps.add(mirrorIndices[bit])
    cur = parentMask[cur] ?: break
  }
  taps.reverse()
  return taps
}
