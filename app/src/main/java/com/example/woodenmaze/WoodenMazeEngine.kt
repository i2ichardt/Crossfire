package com.example.woodenmaze

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.WoodenMazeBoardId
import com.example.model.WoodenMazeSettings
import com.example.model.WoodenMazeVariant
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class MazeSoundEvent {
  WALL_CLACK,
  HOLE_DROP,
  GOAL_SINK,
}

data class MazeWallRect(
  val left: Float,
  val top: Float,
  val right: Float,
  val bottom: Float,
)

data class MazeHole(
  val x: Float,
  val y: Float,
  val radius: Float,
  val isGoal: Boolean = false,
)

data class MazeTrailNode(
  val x: Float,
  val y: Float,
  val stepNumber: Int,
)

data class MazeBoardLayout(
  val walls: List<MazeWallRect>,
  val holes: List<MazeHole>,
  val trail: List<MazeTrailNode>,
  val startX: Float,
  val startY: Float,
  val goalX: Float,
  val goalY: Float,
)

data class MazeBoardStateSnapshot(
  val layout: MazeBoardLayout,
  val ballX: Float,
  val ballY: Float,
  val ballVx: Float,
  val ballVy: Float,
  val tiltX: Float,
  val tiltY: Float,
  val fallingKind: Int, // 0 = rolling, 1 = pitfall drop, 2 = goal sink
  val fallProgress: Float,
  val fallTargetX: Float,
  val fallTargetY: Float,
  val fallsCount: Int,
  val roundsCleared: Int,
  val progressPct: Float,
)

data class WoodenMazeSnapshot(
  val variant: WoodenMazeVariant = WoodenMazeVariant.COMPETITIVE_SPLIT,
  val p1Board: MazeBoardStateSnapshot,
  val p2Board: MazeBoardStateSnapshot? = null,
  val targetRounds: Int = 3,
  val roundIndex: Int = 1,
  val totalDropsInMatch: Int = 0,
  val coopClearsInMatch: Int = 0,
  val elapsedSec: Float = 0f,
  val statusBanner: String = "TILT THE KNOBS TO GUIDE THE MARBLE!",
  val winnerIsP1: Boolean? = null,
  val coopVictory: Boolean? = null,
)

private class MutableMarbleBoard(
  var layout: MazeBoardLayout,
) {
  var ballX: Float = layout.startX
  var ballY: Float = layout.startY
  var ballVx: Float = 0f
  var ballVy: Float = 0f
  var tiltX: Float = 0f
  var tiltY: Float = 0f
  var targetTiltX: Float = 0f
  var targetTiltY: Float = 0f
  var fallingKind: Int = 0
  var fallTimer: Float = 0f
  var fallTargetX: Float = 0f
  var fallTargetY: Float = 0f
  var fallsCount: Int = 0
  var roundsCleared: Int = 0
  var waypointIndex: Int = 1
  var clackCooldown: Float = 0f

  fun resetBallToStart() {
    ballX = layout.startX
    ballY = layout.startY
    ballVx = 0f
    ballVy = 0f
    fallingKind = 0
    fallTimer = 0f
    waypointIndex = 1
  }

  fun loadLayout(newLayout: MazeBoardLayout) {
    layout = newLayout
    resetBallToStart()
  }

  fun computeProgressPct(): Float {
    val tr = layout.trail
    if (tr.size < 2) return 0f
    var bestIdx = 0
    var bestDist = Float.MAX_VALUE
    for (i in tr.indices) {
      val d = hypot(ballX - tr[i].x, ballY - tr[i].y)
      if (d < bestDist) {
        bestDist = d
        bestIdx = i
      }
    }
    return (bestIdx.toFloat() / (tr.size - 1).toFloat()).coerceIn(0f, 1f)
  }

  fun toSnapshot(): MazeBoardStateSnapshot =
    MazeBoardStateSnapshot(
      layout = layout,
      ballX = ballX,
      ballY = ballY,
      ballVx = ballVx,
      ballVy = ballVy,
      tiltX = tiltX,
      tiltY = tiltY,
      fallingKind = fallingKind,
      fallProgress =
        when (fallingKind) {
          1 -> (fallTimer / PIT_DROP_DUR).coerceIn(0f, 1f)
          2 -> (fallTimer / GOAL_SINK_DUR).coerceIn(0f, 1f)
          else -> 0f
        },
      fallTargetX = fallTargetX,
      fallTargetY = fallTargetY,
      fallsCount = fallsCount,
      roundsCleared = roundsCleared,
      progressPct = computeProgressPct(),
    )

  companion object {
    const val PIT_DROP_DUR = 0.58f
    const val GOAL_SINK_DUR = 0.65f
  }
}

class WoodenMazeEngine {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val BOARD_W = 1.0f
    const val BOARD_H = 5f / 7f // Exact 7x5 square grid aspect
    const val COLS = 7
    const val ROWS = 5
    const val CELL = 1f / 7f
    const val BALL_RADIUS = 0.024f
    const val PIT_RADIUS = 0.032f
    const val GOAL_RADIUS = 0.036f
    const val GRAVITY_ACCEL = 1.85f
    const val MAX_SPEED = 0.88f
    const val WALL_HALF_THICK = 0.0085f
  }

  private var settings = WoodenMazeSettings()
  private var rng = Random(System.currentTimeMillis())

  private var p1Board = MutableMarbleBoard(buildMazeLayout(WoodenMazeBoardId.CLASSIC_OAK, false, 1, rng))
  private var p2Board: MutableMarbleBoard? = null

  private var roundIndex = 1
  private var totalDropsInMatch = 0
  private var coopClearsInMatch = 0
  private var elapsedSec = 0f
  private var statusBanner = "TILT THE KNOBS TO GUIDE THE MARBLE!"
  private var winnerIsP1: Boolean? = null
  private var coopVictory: Boolean? = null

  var snapshot: WoodenMazeSnapshot = buildSnapshot()
    private set

  fun resetMatch(newSettings: WoodenMazeSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    roundIndex = 1
    totalDropsInMatch = 0
    coopClearsInMatch = 0
    elapsedSec = 0f
    winnerIsP1 = null
    coopVictory = null

    val extraHazards = settings.variant == WoodenMazeVariant.HAZARD_BLITZ
    val baseLayout = buildMazeLayout(settings.boardId, extraHazards, roundIndex, rng)

    p1Board = MutableMarbleBoard(baseLayout)
    p2Board =
      if (settings.variant == WoodenMazeVariant.COOP_AXIS) {
        null
      } else {
        // Mirror / twin copy of exact same maze so competitive duel is completely fair
        MutableMarbleBoard(baseLayout)
      }

    statusBanner =
      when (settings.variant) {
        WoodenMazeVariant.COOP_AXIS ->
          if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
            "CO-OP: YOU TILT X (◀▶) · CPU TILTS Y (▲▼)"
          } else {
            "CO-OP: P1 TILTS X (◀▶) · P2 TILTS Y (▲▼)"
          }
        WoodenMazeVariant.COMPETITIVE_SPLIT -> "TILT BOTH KNOBS — FIRST TO SINK THE CUP WINS!"
        WoodenMazeVariant.HAZARD_BLITZ -> "PITFALL PRO — DODGE THE HOLES & SINK FIRST!"
      }

    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: WoodenMazeSettings) {
    settings = newSettings
    snapshot = buildSnapshot()
  }

  /**
   * Competitive input: player controls both X and Y tilt knobs on their board.
   */
  fun setCompetitiveTilt(isP1: Boolean, tiltX: Float?, tiltY: Float?) {
    if (settings.variant == WoodenMazeVariant.COOP_AXIS) return
    val board = if (isP1) p1Board else p2Board ?: return
    if (tiltX != null) board.targetTiltX = tiltX.coerceIn(-1f, 1f)
    if (tiltY != null) board.targetTiltY = tiltY.coerceIn(-1f, 1f)
  }

  /**
   * Co-Op 2-Axis input: P1 controls X axis (tiltX), P2 controls Y axis (tiltY).
   */
  fun setCoopAxisTilt(isXAxis: Boolean, value: Float) {
    if (settings.variant != WoodenMazeVariant.COOP_AXIS) return
    val clamped = value.coerceIn(-1f, 1f)
    if (isXAxis) {
      p1Board.targetTiltX = clamped
    } else {
      p1Board.targetTiltY = clamped
    }
  }

  /**
   * Advances simulation by [dt]. Returns true if match has ended.
   */
  fun step(dt: Float, outEvents: MutableList<MazeSoundEvent>): Boolean {
    if (winnerIsP1 != null || coopVictory != null) return true
    elapsedSec += dt

    if (settings.variant == WoodenMazeVariant.COOP_AXIS) {
      if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
        updateCoopCpuYPartner(p1Board, dt)
      }
      val goalHit = stepSingleBoard(p1Board, dt, outEvents)
      if (goalHit) {
        coopClearsInMatch++
        if (coopClearsInMatch >= settings.targetRounds) {
          coopVictory = true
          winnerIsP1 = true
          statusBanner = "TEAMWORK VICTORY! ${settings.targetRounds} MAZES CLEARED!"
        } else {
          roundIndex++
          val nextLayout = buildMazeLayout(settings.boardId, false, roundIndex, rng)
          p1Board.loadLayout(nextLayout)
          statusBanner = "CUP SUNK! NEXT CO-OP BOARD ($coopClearsInMatch/${settings.targetRounds})"
        }
      }
    } else {
      // Competitive modes: P1 board + P2/CPU board
      val p2 = p2Board
      if (p2 != null && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
        updateCompetitiveCpuBoard(p2, dt)
      }

      val p1Sunk = stepSingleBoard(p1Board, dt, outEvents)
      val p2Sunk = if (p2 != null) stepSingleBoard(p2, dt, mutableListOf()) else false

      if (p1Sunk || p2Sunk) {
        val roundP1 = p1Sunk && !p2Sunk
        if (roundP1) {
          p1Board.roundsCleared++
        } else {
          p2?.let { it.roundsCleared++ }
        }

        val p2Clears = p2?.roundsCleared ?: 0
        if (p1Board.roundsCleared >= settings.targetRounds) {
          winnerIsP1 = true
          statusBanner = "PLAYER 1 WINS ${p1Board.roundsCleared}-${p2Clears}!"
        } else if (p2Clears >= settings.targetRounds) {
          winnerIsP1 = false
          statusBanner = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU WINS $p2Clears-${p1Board.roundsCleared}!" else "PLAYER 2 WINS $p2Clears-${p1Board.roundsCleared}!"
        } else {
          roundIndex++
          val extraHazards = settings.variant == WoodenMazeVariant.HAZARD_BLITZ
          val nextLayout = buildMazeLayout(settings.boardId, extraHazards, roundIndex, rng)
          p1Board.loadLayout(nextLayout)
          p2?.loadLayout(nextLayout)
          statusBanner =
            if (roundP1) "P1 TOOK ROUND ${roundIndex - 1}! NEW MAZE..."
            else "${if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"} TOOK ROUND ${roundIndex - 1}! NEW MAZE..."
        }
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null || coopVictory != null
  }

  private fun stepSingleBoard(
    b: MutableMarbleBoard,
    dt: Float,
    outEvents: MutableList<MazeSoundEvent>,
  ): Boolean {
    b.clackCooldown = max(0f, b.clackCooldown - dt)

    // Smooth rotary knob mechanical lag toward target tilt
    val tiltRate = 11f * dt
    b.tiltX += (b.targetTiltX - b.tiltX) * min(1f, tiltRate)
    b.tiltY += (b.targetTiltY - b.tiltY) * min(1f, tiltRate)

    if (b.fallingKind != 0) {
      b.fallTimer += dt
      // Slide marble smoothly toward center of hole as it drops
      b.ballX += (b.fallTargetX - b.ballX) * min(1f, 14f * dt)
      b.ballY += (b.fallTargetY - b.ballY) * min(1f, 14f * dt)
      if (b.fallingKind == 1 && b.fallTimer >= MutableMarbleBoard.PIT_DROP_DUR) {
        b.resetBallToStart()
      } else if (b.fallingKind == 2 && b.fallTimer >= MutableMarbleBoard.GOAL_SINK_DUR) {
        return true
      }
      return false
    }

    // Gravity acceleration from board tilt
    b.ballVx += b.tiltX * GRAVITY_ACCEL * dt
    b.ballVy += b.tiltY * GRAVITY_ACCEL * dt

    // Slight countersunk rim pull around holes
    for (hole in b.layout.holes) {
      val dx = hole.x - b.ballX
      val dy = hole.y - b.ballY
      val dist = hypot(dx, dy)
      val lipOuter = hole.radius * 1.18f
      if (dist in 0.0001f..lipOuter) {
        val rimFactor = (1f - dist / lipOuter) * (if (hole.isGoal) 0.95f else 0.55f)
        b.ballVx += (dx / dist) * rimFactor * dt
        b.ballVy += (dy / dist) * rimFactor * dt
      }
    }

    // Rolling wood friction
    val damp = exp(-2.05f * dt)
    b.ballVx *= damp
    b.ballVy *= damp

    val spd = hypot(b.ballVx, b.ballVy)
    if (spd > MAX_SPEED) {
      val sc = MAX_SPEED / spd
      b.ballVx *= sc
      b.ballVy *= sc
    }

    // Substep integration (2 substeps at 120Hz -> zero tunneling through thin wooden dividers)
    val subDt = dt * 0.5f
    repeat(2) {
      b.ballX += b.ballVx * subDt
      b.ballY += b.ballVy * subDt
      resolveWallsAndBounds(b, outEvents)
    }

    // Check holes after collision resolution
    for (hole in b.layout.holes) {
      val dx = hole.x - b.ballX
      val dy = hole.y - b.ballY
      val dist = hypot(dx, dy)
      val captureRadius = if (hole.isGoal) hole.radius * 0.85f else hole.radius * 0.72f
      if (dist < captureRadius) {
        b.fallingKind = if (hole.isGoal) 2 else 1
        b.fallTimer = 0f
        b.fallTargetX = hole.x
        b.fallTargetY = hole.y
        b.ballVx = 0f
        b.ballVy = 0f
        if (hole.isGoal) {
          outEvents.add(MazeSoundEvent.GOAL_SINK)
        } else {
          b.fallsCount++
          totalDropsInMatch++
          outEvents.add(MazeSoundEvent.HOLE_DROP)
        }
        break
      }
    }

    return false
  }

  private fun resolveWallsAndBounds(
    b: MutableMarbleBoard,
    outEvents: MutableList<MazeSoundEvent>,
  ) {
    val margin = BALL_RADIUS + 0.012f
    if (b.ballX < margin) {
      b.ballX = margin
      if (b.ballVx < -0.10f && b.clackCooldown <= 0f) {
        outEvents.add(MazeSoundEvent.WALL_CLACK)
        b.clackCooldown = 0.08f
      }
      b.ballVx = abs(b.ballVx) * 0.36f
    } else if (b.ballX > BOARD_W - margin) {
      b.ballX = BOARD_W - margin
      if (b.ballVx > 0.10f && b.clackCooldown <= 0f) {
        outEvents.add(MazeSoundEvent.WALL_CLACK)
        b.clackCooldown = 0.08f
      }
      b.ballVx = -abs(b.ballVx) * 0.36f
    }

    if (b.ballY < margin) {
      b.ballY = margin
      if (b.ballVy < -0.10f && b.clackCooldown <= 0f) {
        outEvents.add(MazeSoundEvent.WALL_CLACK)
        b.clackCooldown = 0.08f
      }
      b.ballVy = abs(b.ballVy) * 0.36f
    } else if (b.ballY > BOARD_H - margin) {
      b.ballY = BOARD_H - margin
      if (b.ballVy > 0.10f && b.clackCooldown <= 0f) {
        outEvents.add(MazeSoundEvent.WALL_CLACK)
        b.clackCooldown = 0.08f
      }
      b.ballVy = -abs(b.ballVy) * 0.36f
    }

    // Interior wooden divider walls
    for (w in b.layout.walls) {
      val closestX = b.ballX.coerceIn(w.left, w.right)
      val closestY = b.ballY.coerceIn(w.top, w.bottom)
      val dx = b.ballX - closestX
      val dy = b.ballY - closestY
      val distSq = dx * dx + dy * dy
      if (distSq < BALL_RADIUS * BALL_RADIUS) {
        if (distSq > 1e-8f) {
          val dist = kotlin.math.sqrt(distSq)
          val nx = dx / dist
          val ny = dy / dist
          val pen = BALL_RADIUS - dist
          b.ballX += nx * pen
          b.ballY += ny * pen
          val vn = b.ballVx * nx + b.ballVy * ny
          if (vn < 0f) {
            if (vn < -0.14f && b.clackCooldown <= 0f) {
              outEvents.add(MazeSoundEvent.WALL_CLACK)
              b.clackCooldown = 0.08f
            }
            b.ballVx -= (1f + 0.36f) * vn * nx
            b.ballVy -= (1f + 0.36f) * vn * ny
          }
        } else {
          // Ball center deeply inside rect edge -> push out shortest axis
          val penL = b.ballX - w.left
          val penR = w.right - b.ballX
          val penT = b.ballY - w.top
          val penB = w.bottom - b.ballY
          val minP = minOf(penL, penR, penT, penB)
          when (minP) {
            penL -> {
              b.ballX = w.left - BALL_RADIUS
              b.ballVx = -abs(b.ballVx) * 0.36f
            }
            penR -> {
              b.ballX = w.right + BALL_RADIUS
              b.ballVx = abs(b.ballVx) * 0.36f
            }
            penT -> {
              b.ballY = w.top - BALL_RADIUS
              b.ballVy = -abs(b.ballVy) * 0.36f
            }
            else -> {
              b.ballY = w.bottom + BALL_RADIUS
              b.ballVy = abs(b.ballVy) * 0.36f
            }
          }
        }
      }
    }
  }

  private fun advanceWaypointTarget(b: MutableMarbleBoard): Pair<Float, Float> {
    val tr = b.layout.trail
    if (tr.isEmpty()) return b.layout.goalX to b.layout.goalY
    b.waypointIndex = b.waypointIndex.coerceIn(0, tr.lastIndex)
    val wp = tr[b.waypointIndex]
    if (hypot(b.ballX - wp.x, b.ballY - wp.y) < CELL * 0.42f && b.waypointIndex < tr.lastIndex) {
      b.waypointIndex++
    }
    val target = tr[b.waypointIndex]
    return target.x to target.y
  }

  private fun updateCompetitiveCpuBoard(b: MutableMarbleBoard, dt: Float) {
    if (b.fallingKind != 0) {
      b.targetTiltX = 0f
      b.targetTiltY = 0f
      return
    }
    val (tx, ty) = advanceWaypointTarget(b)
    val (kp, kd, cap) =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> Triple(4.2f, 0.9f, 0.42f)
        CpuDifficulty.CHALLENGER -> Triple(6.4f, 1.3f, 0.65f)
        CpuDifficulty.ACE -> Triple(8.8f, 1.7f, 0.88f)
      }

    var ax = (tx - b.ballX) * kp - b.ballVx * kd
    var ay = (ty - b.ballY) * kp - b.ballVy * kd

    // Hole repulsion steering bias so smart CPU curves gently around pitfalls
    for (hole in b.layout.holes) {
      if (hole.isGoal) continue
      val dx = b.ballX - hole.x
      val dy = b.ballY - hole.y
      val d = hypot(dx, dy)
      val avoidR = hole.radius + BALL_RADIUS + 0.036f
      if (d in 0.001f..avoidR) {
        val push = (1f - d / avoidR) * 1.15f
        ax += (dx / d) * push
        ay += (dy / d) * push
      }
    }

    b.targetTiltX = ax.coerceIn(-cap, cap)
    b.targetTiltY = ay.coerceIn(-cap, cap)
  }

  private fun updateCoopCpuYPartner(b: MutableMarbleBoard, dt: Float) {
    if (b.fallingKind != 0) {
      b.targetTiltY = 0f
      return
    }
    val (_, ty) = advanceWaypointTarget(b)
    val (kp, kd, cap) =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> Triple(5.5f, 1.1f, 0.55f)
        CpuDifficulty.CHALLENGER -> Triple(7.5f, 1.4f, 0.78f)
        CpuDifficulty.ACE -> Triple(9.5f, 1.75f, 0.92f)
      }
    var ay = (ty - b.ballY) * kp - b.ballVy * kd
    // Repel vertically away from dangerous pitfall holes close in X
    for (hole in b.layout.holes) {
      if (hole.isGoal) continue
      if (abs(b.ballX - hole.x) < hole.radius + BALL_RADIUS + 0.025f) {
        val dy = b.ballY - hole.y
        if (abs(dy) < hole.radius + BALL_RADIUS + 0.045f) {
          ay += (if (dy >= 0f) 1f else -1f) * 0.65f
        }
      }
    }
    b.targetTiltY = ay.coerceIn(-cap, cap)
  }

  private fun buildSnapshot(): WoodenMazeSnapshot =
    WoodenMazeSnapshot(
      variant = settings.variant,
      p1Board = p1Board.toSnapshot(),
      p2Board = p2Board?.toSnapshot(),
      targetRounds = settings.targetRounds,
      roundIndex = roundIndex,
      totalDropsInMatch = totalDropsInMatch,
      coopClearsInMatch = coopClearsInMatch,
      elapsedSec = elapsedSec,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
      coopVictory = coopVictory,
    )

  /**
   * Builds a crisp 7x5 wooden labyrinth with guaranteed wall openings, numbered breadcrumb trail,
   * strategically offset pitfall holes, and brass goal cup.
   */
  private fun buildMazeLayout(
    boardId: WoodenMazeBoardId,
    extraHazards: Boolean,
    roundSeed: Int,
    rng: Random,
  ): MazeBoardLayout {
    // Wall bitmask per cell: 1=Top, 2=Right, 4=Bottom, 8=Left (initially all closed = 15)
    val hWalls = Array(ROWS + 1) { BooleanArray(COLS) { true } }
    val vWalls = Array(ROWS) { BooleanArray(COLS + 1) { true } }

    fun carvePassage(c1: Int, r1: Int, c2: Int, r2: Int) {
      if (c2 == c1 + 1 && r2 == r1) vWalls[r1][c1 + 1] = false
      else if (c2 == c1 - 1 && r2 == r1) vWalls[r1][c1] = false
      else if (r2 == r1 + 1 && c2 == c1) hWalls[r1 + 1][c1] = false
      else if (r2 == r1 - 1 && c2 == c1) hWalls[r1][c1] = false
    }

    val solutionCells = mutableListOf<Pair<Int, Int>>()

    when (boardId) {
      WoodenMazeBoardId.CLASSIC_OAK -> {
        // Classic winding maze around the outer edge & back through center
        val scriptedPath =
          listOf(
            0 to 4, 1 to 4, 2 to 4, 2 to 3, 1 to 3, 0 to 3, 0 to 2, 0 to 1, 0 to 0,
            1 to 0, 2 to 0, 2 to 1, 1 to 1, 1 to 2, 2 to 2, 3 to 2, 3 to 1, 3 to 0,
            4 to 0, 5 to 0, 5 to 1, 4 to 1, 4 to 2, 4 to 3, 3 to 3, 3 to 4, 4 to 4,
            5 to 4, 6 to 4, 6 to 3, 5 to 3, 5 to 2, 6 to 2, 6 to 1, 6 to 0,
          )
        for (i in 0 until scriptedPath.lastIndex) {
          val (c1, r1) = scriptedPath[i]
          val (c2, r2) = scriptedPath[i + 1]
          carvePassage(c1, r1, c2, r2)
        }
        // Include full corridor cell sequence so trail & CPU steering never cut across walls
        solutionCells.addAll(scriptedPath)
      }

      WoodenMazeBoardId.SERPENT_PASS -> {
        // Tight vertical & horizontal switchbacks with dead-end decoy branches
        val serpent =
          listOf(
            0 to 4, 0 to 3, 0 to 2, 0 to 1, 0 to 0,
            1 to 0, 1 to 1, 1 to 2, 1 to 3, 2 to 3,
            2 to 2, 2 to 1, 2 to 0, 3 to 0, 3 to 1,
            3 to 2, 3 to 3, 3 to 4, 4 to 4, 4 to 3,
            4 to 2, 4 to 1, 4 to 0, 5 to 0, 5 to 1,
            5 to 2, 5 to 3, 5 to 4, 6 to 4, 6 to 3,
            6 to 2, 6 to 1, 6 to 0,
          )
        for (i in 0 until serpent.lastIndex) {
          carvePassage(serpent[i].first, serpent[i].second, serpent[i + 1].first, serpent[i + 1].second)
        }
        // Also open 2 decoy loops/pockets for visual challenge
        carvePassage(0, 4, 1, 4)
        carvePassage(1, 4, 2, 4)
        solutionCells.addAll(serpent)
      }

      WoodenMazeBoardId.RANDOM_WORKSHOP -> {
        val localRng = Random(rng.nextLong() + roundSeed * 101L)
        val visited = Array(ROWS) { BooleanArray(COLS) }
        val stack = ArrayDeque<Pair<Int, Int>>()
        val parent = HashMap<Pair<Int, Int>, Pair<Int, Int>?>()
        val start = 0 to (ROWS - 1)
        val goal = (COLS - 1) to 0
        visited[start.second][start.first] = true
        stack.addLast(start)
        parent[start] = null

        val dirs = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
        while (stack.isNotEmpty()) {
          val cur = stack.last()
          val neighbors =
            dirs.map { (dc, dr) -> (cur.first + dc) to (cur.second + dr) }
              .filter { (nc, nr) -> nc in 0 until COLS && nr in 0 until ROWS && !visited[nr][nc] }
              .shuffled(localRng)
          if (neighbors.isEmpty()) {
            stack.removeLast()
          } else {
            val nxt = neighbors.first()
            visited[nxt.second][nxt.first] = true
            carvePassage(cur.first, cur.second, nxt.first, nxt.second)
            parent[nxt] = cur
            stack.addLast(nxt)
          }
        }
        // Reconstruct solution from start to goal
        val rev = mutableListOf<Pair<Int, Int>>()
        var curr: Pair<Int, Int>? = goal
        while (curr != null) {
          rev.add(curr)
          curr = parent[curr]
        }
        rev.reverse()
        solutionCells.addAll(rev)
      }
    }

    // Build concrete MazeWallRect segments (excluding outer boundary which is handled cleanly in resolveWallsAndBounds)
    val walls = mutableListOf<MazeWallRect>()
    // Horizontal interior walls (rows 1..ROWS-1)
    for (r in 1 until ROWS) {
      var c = 0
      while (c < COLS) {
        if (hWalls[r][c]) {
          val startC = c
          while (c < COLS && hWalls[r][c]) c++
          walls.add(
            MazeWallRect(
              left = startC * CELL - WALL_HALF_THICK,
              top = r * CELL - WALL_HALF_THICK,
              right = c * CELL + WALL_HALF_THICK,
              bottom = r * CELL + WALL_HALF_THICK,
            ),
          )
        } else {
          c++
        }
      }
    }
    // Vertical interior walls (cols 1..COLS-1)
    for (c in 1 until COLS) {
      var r = 0
      while (r < ROWS) {
        if (vWalls[r][c]) {
          val startR = r
          while (r < ROWS && vWalls[r][c]) r++
          walls.add(
            MazeWallRect(
              left = c * CELL - WALL_HALF_THICK,
              top = startR * CELL - WALL_HALF_THICK,
              right = c * CELL + WALL_HALF_THICK,
              bottom = r * CELL + WALL_HALF_THICK,
            ),
          )
        } else {
          r++
        }
      }
    }

    val startX = 0.5f * CELL
    val startY = (ROWS - 0.5f) * CELL
    val goalX = (COLS - 0.5f) * CELL
    val goalY = 0.5f * CELL

    // Build smooth trail waypoints slightly biased away from holes
    val holes = mutableListOf<MazeHole>()
    val candidateHoleSlots = mutableListOf<Pair<Float, Float>>()

    if (boardId == WoodenMazeBoardId.CLASSIC_OAK) {
      candidateHoleSlots.addAll(
        listOf(
          Pair(1.18f * CELL, 4.22f * CELL),
          Pair(0.22f * CELL, 2.75f * CELL),
          Pair(0.76f * CELL, 0.78f * CELL),
          Pair(2.22f * CELL, 0.22f * CELL),
          Pair(1.78f * CELL, 1.78f * CELL),
          Pair(3.22f * CELL, 1.22f * CELL),
          Pair(4.78f * CELL, 0.22f * CELL),
          Pair(4.22f * CELL, 2.22f * CELL),
          Pair(3.22f * CELL, 3.78f * CELL),
          Pair(5.78f * CELL, 4.22f * CELL),
          Pair(5.22f * CELL, 2.78f * CELL),
          Pair(6.22f * CELL, 1.22f * CELL),
        ),
      )
    } else if (boardId == WoodenMazeBoardId.SERPENT_PASS) {
      candidateHoleSlots.addAll(
        listOf(
          Pair(0.75f * CELL, 3.22f * CELL),
          Pair(0.22f * CELL, 1.22f * CELL),
          Pair(1.75f * CELL, 0.78f * CELL),
          Pair(1.22f * CELL, 2.78f * CELL),
          Pair(2.75f * CELL, 2.22f * CELL),
          Pair(2.22f * CELL, 0.78f * CELL),
          Pair(3.75f * CELL, 1.78f * CELL),
          Pair(3.22f * CELL, 3.78f * CELL),
          Pair(4.75f * CELL, 2.78f * CELL),
          Pair(4.22f * CELL, 0.78f * CELL),
          Pair(5.75f * CELL, 3.22f * CELL),
          Pair(6.22f * CELL, 1.78f * CELL),
        ),
      )
    } else {
      // Procedural offset pitfalls placed on interior grid cells excluding Start and Goal
      for (r in 0 until ROWS) {
        for (c in 0 until COLS) {
          if ((c == 0 && r == ROWS - 1) || (c == COLS - 1 && r == 0)) continue
          if ((c + r) % 2 == 1 || (extraHazards && (c * 3 + r) % 3 == 0)) {
            val ox = if ((c + r) % 2 == 0) 0.26f else -0.26f
            val oy = if (r % 2 == 0) 0.26f else -0.26f
            candidateHoleSlots.add(Pair((c + 0.5f + ox) * CELL, (r + 0.5f + oy) * CELL))
          }
        }
      }
    }

    val targetHoles = if (extraHazards) 13 else 9
    for ((hx, hy) in candidateHoleSlots) {
      if (holes.size >= targetHoles) break
      val dStart = hypot(hx - startX, hy - startY)
      val dGoal = hypot(hx - goalX, hy - goalY)
      if (dStart < CELL * 0.95f || dGoal < CELL * 0.9f) continue
      // Ensure hole stays clearly inside board & not overlapping existing hole
      if (hx < PIT_RADIUS + 0.02f || hx > BOARD_W - PIT_RADIUS - 0.02f) continue
      if (hy < PIT_RADIUS + 0.02f || hy > BOARD_H - PIT_RADIUS - 0.02f) continue
      val overlapsHole = holes.any { hypot(it.x - hx, it.y - hy) < PIT_RADIUS * 2.8f }
      if (!overlapsHole) {
        holes.add(MazeHole(hx, hy, PIT_RADIUS, isGoal = false))
      }
    }

    // Add the Brass Goal Cup at the end
    holes.add(MazeHole(goalX, goalY, GOAL_RADIUS, isGoal = true))

    val trail =
      solutionCells.mapIndexed { idx, (c, r) ->
        MazeTrailNode(
          x = (c + 0.5f) * CELL,
          y = (r + 0.5f) * CELL,
          stepNumber = idx + 1,
        )
      }

    return MazeBoardLayout(
      walls = walls,
      holes = holes,
      trail = trail,
      startX = startX,
      startY = startY,
      goalX = goalX,
      goalY = goalY,
    )
  }
}
