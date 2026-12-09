package com.example.fooskick

import com.example.model.CpuDifficulty
import com.example.model.FoosKickSettings
import com.example.model.FoosKickVariant
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class FoosKickSoundEvent {
  POCKET_DROP,
  KICK_SHOT,
  MISS_CLICK,
  WALL_BOUNCE,
  GOAL_SCORED,
}

data class FoosPocketSnapshot(
  val index: Int,
  val row: Int,
  val col: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  val occupiedBallId: Int?,
  val kickFlashTimer: Float,
  val lastKickedByP1: Boolean?,
)

data class FoosBallSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float,
  val spinDeg: Float,
  val pocketIndex: Int?,
  val kickedByP1: Boolean?,
)

data class FoosKickSnapshot(
  val variant: FoosKickVariant = FoosKickVariant.DUAL_AXIS,
  val pockets: List<FoosPocketSnapshot> = emptyList(),
  val balls: List<FoosBallSnapshot> = emptyList(),
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val targetScore: Int = 5,
  val p1RowCooldowns: List<Float> = List(4) { 0f },
  val p2RowCooldowns: List<Float> = List(4) { 0f },
  val p1ColCooldowns: List<Float> = List(3) { 0f },
  val p2ColCooldowns: List<Float> = List(3) { 0f },
  val activeRowsWithBall: List<Boolean> = List(4) { false },
  val activeColsWithBall: List<Boolean> = List(3) { false },
  val totalKicksWon: Int = 0,
  val goalBanner: String = "",
  val goalFlashTimer: Float = 0f,
  val winnerIsP1: Boolean? = null,
)

private class MutablePocket(
  val index: Int,
  val row: Int,
  val col: Int,
  val x: Float,
  val y: Float,
) {
  var occupiedBallId: Int? = null
  var kickFlashTimer: Float = 0f
  var lastKickedByP1: Boolean? = null
}

private class MutableBall(
  val id: Int,
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
) {
  var pocketIndex: Int? = null
  var lastExitedPocket: Int = -1
  var exitGraceTimer: Float = 0f
  var spinDeg: Float = 0f
  var kickedByP1: Boolean? = null
  var stallTimer: Float = 0f
  var cpuReactTimer: Float = 0f
  var cpuAssigned: Boolean = false
}

class FoosKickEngine {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val FIELD_W = 1.0f
    const val FIELD_H = 1.38f
    const val ROWS = 4
    const val COLS = 3
    const val GOAL_HALF_W = 0.21f
    const val GOAL_DEPTH = 0.055f
    const val POCKET_RADIUS = 0.056f
    const val BALL_RADIUS = 0.032f
    const val MAX_BALL_SPEED = 2.05f
    const val CAPTURE_SPEED_LIMIT = 1.12f
    const val MISS_COOLDOWN_SEC = 0.42f
  }

  private var settings = FoosKickSettings()
  private var rng = Random(System.currentTimeMillis())

  private val pockets = ArrayList<MutablePocket>(ROWS * COLS)
  private val balls = ArrayList<MutableBall>(4)
  private val p1RowCooldowns = FloatArray(ROWS)
  private val p2RowCooldowns = FloatArray(ROWS)
  private val p1ColCooldowns = FloatArray(COLS)
  private val p2ColCooldowns = FloatArray(COLS)

  private var p1Score = 0
  private var p2Score = 0
  private var totalKicksWon = 0
  private var goalBanner = "HIT YOUR ROW OR COL FIRST TO KICK!"
  private var goalFlashTimer = 0f
  private var resetServeTimer = 0f
  private var winnerIsP1: Boolean? = null
  private var nextBallId = 1

  var snapshot: FoosKickSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(FoosKickSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: FoosKickSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    p1Score = 0
    p2Score = 0
    totalKicksWon = 0
    winnerIsP1 = null
    goalFlashTimer = 0f
    resetServeTimer = 0f
    nextBallId = 1
    p1RowCooldowns.fill(0f)
    p2RowCooldowns.fill(0f)
    p1ColCooldowns.fill(0f)
    p2ColCooldowns.fill(0f)

    buildPockets()
    spawnInitialBalls()
    goalBanner =
      when (settings.variant) {
        FoosKickVariant.DUAL_AXIS -> "RACE BOTH ROW RAIL & COL BUTTONS!"
        FoosKickVariant.SIDE_RAIL_ROWS -> "HIT YOUR SIDE ROW BUTTON FIRST TO KICK!"
        FoosKickVariant.END_LANES_COLS -> "HIT YOUR END COLUMN BUTTON FIRST TO KICK!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: FoosKickSettings) {
    val ballCountChanged = newSettings.ballCount != settings.ballCount
    settings = newSettings
    if (ballCountChanged && winnerIsP1 == null) {
      syncBallCount()
    }
    snapshot = buildSnapshot()
  }

  private fun buildPockets() {
    pockets.clear()
    val colXs = floatArrayOf(0.20f, 0.50f, 0.80f)
    val rowYs = floatArrayOf(0.24f, 0.52f, 0.86f, 1.14f)
    var idx = 0
    for (r in 0 until ROWS) {
      for (c in 0 until COLS) {
        pockets.add(MutablePocket(index = idx++, row = r, col = c, x = colXs[c], y = rowYs[r]))
      }
    }
  }

  private fun spawnInitialBalls() {
    balls.clear()
    for (p in pockets) {
      p.occupiedBallId = null
      p.kickFlashTimer = 0f
      p.lastKickedByP1 = null
    }
    val count = settings.ballCount.coerceIn(1, 3)
    repeat(count) { i ->
      spawnOneBall(dropOffset = i)
    }
  }

  private fun syncBallCount() {
    val desired = settings.ballCount.coerceIn(1, 3)
    while (balls.size < desired) {
      spawnOneBall(dropOffset = balls.size)
    }
    while (balls.size > desired) {
      val removed = balls.removeAt(balls.lastIndex)
      removed.pocketIndex?.let { idx ->
        if (idx in pockets.indices && pockets[idx].occupiedBallId == removed.id) {
          pockets[idx].occupiedBallId = null
        }
      }
    }
  }

  private fun spawnOneBall(dropOffset: Int) {
    val startX = 0.50f + (dropOffset - 1) * 0.14f + (rng.nextFloat() - 0.5f) * 0.05f
    val startY = FIELD_H * 0.50f + (rng.nextFloat() - 0.5f) * 0.06f
    val angle = (rng.nextFloat() * 2f * PI).toFloat()
    val spd = 0.42f + rng.nextFloat() * 0.22f
    balls.add(
      MutableBall(
        id = nextBallId++,
        x = startX.coerceIn(0.18f, FIELD_W - 0.18f),
        y = startY,
        vx = cos(angle) * spd,
        vy = sin(angle) * spd,
      ),
    )
  }

  /**
   * Player presses a Row Kicker button (0..3 from Top toward Bottom).
   */
  fun pressRowButton(isP1: Boolean, row: Int, outEvents: MutableList<FoosKickSoundEvent>): Boolean {
    if (winnerIsP1 != null || row !in 0 until ROWS) return false
    if (settings.variant == FoosKickVariant.END_LANES_COLS) return false
    val cds = if (isP1) p1RowCooldowns else p2RowCooldowns
    if (cds[row] > 0f) return false

    // Find a ball currently pocketed in this row (prioritize ball closest to opponent goal)
    val matchingPockets =
      pockets.filter { it.row == row && it.occupiedBallId != null }
        .sortedBy { if (isP1) it.row else -it.row }

    if (matchingPockets.isEmpty()) {
      cds[row] = MISS_COOLDOWN_SEC
      outEvents.add(FoosKickSoundEvent.MISS_CLICK)
      snapshot = buildSnapshot()
      return false
    }

    var kickedAny = false
    for (p in matchingPockets) {
      if (kickPocketBall(p, byP1 = isP1, outEvents = outEvents)) {
        kickedAny = true
      }
    }
    snapshot = buildSnapshot()
    return kickedAny
  }

  /**
   * Player presses a Column Kicker button (0=Left, 1=Center, 2=Right).
   */
  fun pressColButton(isP1: Boolean, col: Int, outEvents: MutableList<FoosKickSoundEvent>): Boolean {
    if (winnerIsP1 != null || col !in 0 until COLS) return false
    if (settings.variant == FoosKickVariant.SIDE_RAIL_ROWS) return false
    val cds = if (isP1) p1ColCooldowns else p2ColCooldowns
    if (cds[col] > 0f) return false

    val matchingPockets =
      pockets.filter { it.col == col && it.occupiedBallId != null }
        .sortedBy { if (isP1) it.row else -it.row }

    if (matchingPockets.isEmpty()) {
      cds[col] = MISS_COOLDOWN_SEC
      outEvents.add(FoosKickSoundEvent.MISS_CLICK)
      snapshot = buildSnapshot()
      return false
    }

    var kickedAny = false
    for (p in matchingPockets) {
      if (kickPocketBall(p, byP1 = isP1, outEvents = outEvents)) {
        kickedAny = true
      }
    }
    snapshot = buildSnapshot()
    return kickedAny
  }

  private fun kickPocketBall(
    pocket: MutablePocket,
    byP1: Boolean,
    outEvents: MutableList<FoosKickSoundEvent>,
  ): Boolean {
    val ballId = pocket.occupiedBallId ?: return false
    val ball = balls.firstOrNull { it.id == ballId } ?: run {
      pocket.occupiedBallId = null
      return false
    }

    pocket.occupiedBallId = null
    pocket.kickFlashTimer = 0.28f
    pocket.lastKickedByP1 = byP1
    totalKicksWon++

    // Aim toward the opponent's goal mouth with realistic angle variation
    val targetGoalY = if (byP1) GOAL_DEPTH * 0.4f else FIELD_H - GOAL_DEPTH * 0.4f
    val spreadX = (rng.nextFloat() * 2f - 1f) * 0.14f
    val targetGoalX = 0.50f + spreadX

    val dx = targetGoalX - pocket.x
    val dy = targetGoalY - pocket.y
    val dist = hypot(dx, dy).coerceAtLeast(0.05f)

    // Kicking from closer rows yields crisper goal-bound shots; back rows boom deep downfield
    val rowsToGoal = if (byP1) pocket.row else (ROWS - 1 - pocket.row)
    val basePower =
      when (rowsToGoal) {
        0 -> 1.56f
        1 -> 1.44f
        2 -> 1.36f
        else -> 1.28f
      } + rng.nextFloat() * 0.16f

    ball.pocketIndex = null
    ball.lastExitedPocket = pocket.index
    ball.exitGraceTimer = 0.22f
    ball.stallTimer = 0f
    ball.kickedByP1 = byP1
    ball.cpuAssigned = false
    ball.vx = (dx / dist) * basePower
    ball.vy = (dy / dist) * basePower

    // Push slightly outside capture core along launch vector
    ball.x = pocket.x + (dx / dist) * (POCKET_RADIUS * 0.48f)
    ball.y = pocket.y + (dy / dist) * (POCKET_RADIUS * 0.48f)

    outEvents.add(FoosKickSoundEvent.KICK_SHOT)
    return true
  }

  fun step(dt: Float, outEvents: MutableList<FoosKickSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    goalFlashTimer = max(0f, goalFlashTimer - dt)
    for (i in 0 until ROWS) {
      p1RowCooldowns[i] = max(0f, p1RowCooldowns[i] - dt)
      p2RowCooldowns[i] = max(0f, p2RowCooldowns[i] - dt)
    }
    for (c in 0 until COLS) {
      p1ColCooldowns[c] = max(0f, p1ColCooldowns[c] - dt)
      p2ColCooldowns[c] = max(0f, p2ColCooldowns[c] - dt)
    }
    for (p in pockets) {
      p.kickFlashTimer = max(0f, p.kickFlashTimer - dt)
    }

    if (resetServeTimer > 0f) {
      resetServeTimer = max(0f, resetServeTimer - dt)
      if (resetServeTimer <= 0f) {
        goalBanner = "PLAY ON!"
      }
    }

    // CPU reaction check for pocketed balls
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      updateCpuReactions(dt, outEvents)
    }

    // Step balls
    val scoredList = mutableListOf<Pair<MutableBall, Boolean>>() // ball, scoredByP1
    for (ball in balls) {
      if (ball.pocketIndex != null) continue

      ball.exitGraceTimer = max(0f, ball.exitGraceTimer - dt)

      // 1) Continuous contoured basin gravity pull toward nearest empty hole or goal mouth
      // Guaranteeing balls NEVER remain stranded anywhere on the field!
      applyContouredFieldSlope(ball, dt)

      // 2) Rolling friction
      val damp = exp(-0.82f * dt)
      ball.vx *= damp
      ball.vy *= damp

      val spd = hypot(ball.vx, ball.vy)
      if (spd > MAX_BALL_SPEED) {
        val sc = MAX_BALL_SPEED / spd
        ball.vx *= sc
        ball.vy *= sc
      }

      ball.x += ball.vx * dt
      ball.y += ball.vy * dt
      ball.spinDeg = (ball.spinDeg + spd * 420f * dt) % 360f

      // 3) Check Goals FIRST before clamping end walls
      val goalResult = checkGoalAndWalls(ball, outEvents)
      if (goalResult != null) {
        scoredList.add(ball to goalResult)
        continue
      }

      // 4) Check Pocket Capture
      checkPocketCapture(ball, outEvents)

      // 5) Anti-Stall Failsafe: if somehow below 0.08 speed for 0.28s, inject direct roll to closest empty hole
      if (ball.pocketIndex == null && hypot(ball.vx, ball.vy) < 0.08f) {
        ball.stallTimer += dt
        if (ball.stallTimer >= 0.28f) {
          val (tx, ty) = findBestFunnelTarget(ball)
          val dx = tx - ball.x
          val dy = ty - ball.y
          val d = hypot(dx, dy).coerceAtLeast(0.001f)
          ball.vx += (dx / d) * 0.42f
          ball.vy += (dy / d) * 0.42f
          ball.stallTimer = 0f
        }
      } else {
        ball.stallTimer = 0f
      }
    }

    // 6) Ball-to-ball elastic collisions for multi-ball mode
    for (i in 0 until balls.size) {
      val a = balls[i]
      if (a.pocketIndex != null) continue
      for (j in i + 1 until balls.size) {
        val b = balls[j]
        if (b.pocketIndex != null) continue
        val dx = b.x - a.x
        val dy = b.y - a.y
        val dist = hypot(dx, dy)
        val minDist = BALL_RADIUS * 2f
        if (dist < minDist && dist > 1e-5f) {
          val nx = dx / dist
          val ny = dy / dist
          val pen = (minDist - dist) * 0.5f
          a.x -= nx * pen
          a.y -= ny * pen
          b.x += nx * pen
          b.y += ny * pen
          val rvx = b.vx - a.vx
          val rvy = b.vy - a.vy
          val vn = rvx * nx + rvy * ny
          if (vn < 0f) {
            val jImp = -0.88f * vn
            a.vx -= jImp * nx
            a.vy -= jImp * ny
            b.vx += jImp * nx
            b.vy += jImp * ny
            outEvents.add(FoosKickSoundEvent.WALL_BOUNCE)
          }
        }
      }
    }

    // Process goals
    for ((ball, scoredByP1) in scoredList) {
      if (winnerIsP1 != null) break
      if (scoredByP1) {
        p1Score++
        goalBanner = "GOAL! PLAYER 1 SCORES!"
      } else {
        p2Score++
        val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"
        goalBanner = "GOAL! $opp SCORES!"
      }
      goalFlashTimer = 1.1f
      resetServeTimer = 0.7f
      outEvents.add(FoosKickSoundEvent.GOAL_SCORED)

      if (p1Score >= settings.targetScore) {
        winnerIsP1 = true
      } else if (p2Score >= settings.targetScore) {
        winnerIsP1 = false
      } else {
        // Re-drop scored ball cleanly from midfield drop chute
        ball.x = 0.50f + (rng.nextFloat() - 0.5f) * 0.14f
        ball.y = FIELD_H * 0.50f + (rng.nextFloat() - 0.5f) * 0.08f
        val ang = (rng.nextFloat() * 2f * PI).toFloat()
        val spd = 0.45f + rng.nextFloat() * 0.20f
        ball.vx = cos(ang) * spd
        ball.vy = sin(ang) * spd
        ball.pocketIndex = null
        ball.lastExitedPocket = -1
        ball.exitGraceTimer = 0f
        ball.kickedByP1 = null
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun applyContouredFieldSlope(ball: MutableBall, dt: Float) {
    val (tx, ty) = findBestFunnelTarget(ball)
    val dx = tx - ball.x
    val dy = ty - ball.y
    val dist = hypot(dx, dy).coerceAtLeast(0.001f)

    // Stronger lip slope as ball nears a pocket dimple, always non-zero across the whole table
    val slopeAccel = if (dist < POCKET_RADIUS * 2.1f) 1.45f else 0.72f
    ball.vx += (dx / dist) * slopeAccel * dt
    ball.vy += (dy / dist) * slopeAccel * dt

    // Subtle contoured corner banks pushing corner balls back toward center goal crease or nearest corner pocket
    if ((ball.y < 0.14f || ball.y > FIELD_H - 0.14f) && abs(ball.x - 0.50f) > GOAL_HALF_W) {
      val bankSignX = if (ball.x < 0.50f) 1f else -1f
      val bankSignY = if (ball.y < 0.14f) 1f else -1f
      ball.vx += bankSignX * 0.65f * dt
      ball.vy += bankSignY * 0.35f * dt
    }
  }

  private fun findBestFunnelTarget(ball: MutableBall): Pair<Float, Float> {
    // If ball is squarely lined up inside the upper/lower goal crease beyond the front/back row,
    // funnel toward that goal mouth so crease shots trickle across the line!
    if (ball.y < 0.16f && abs(ball.x - 0.50f) < GOAL_HALF_W * 0.92f) {
      return 0.50f to 0.0f
    }
    if (ball.y > FIELD_H - 0.16f && abs(ball.x - 0.50f) < GOAL_HALF_W * 0.92f) {
      return 0.50f to FIELD_H
    }

    // Otherwise funnel toward the closest open (unoccupied) kicker pocket
    var bestX = 0.50f
    var bestY = FIELD_H * 0.5f
    var bestDist = Float.MAX_VALUE
    for (p in pockets) {
      if (p.occupiedBallId != null) continue
      if (ball.exitGraceTimer > 0f && p.index == ball.lastExitedPocket) continue
      val d = hypot(p.x - ball.x, p.y - ball.y)
      if (d < bestDist) {
        bestDist = d
        bestX = p.x
        bestY = p.y
      }
    }
    return bestX to bestY
  }

  private fun checkGoalAndWalls(
    ball: MutableBall,
    outEvents: MutableList<FoosKickSoundEvent>,
  ): Boolean? {
    // Left / Right side rails
    if (ball.x - BALL_RADIUS < 0f) {
      ball.x = BALL_RADIUS
      if (ball.vx < 0f) {
        ball.vx = abs(ball.vx) * 0.78f
        outEvents.add(FoosKickSoundEvent.WALL_BOUNCE)
      }
    } else if (ball.x + BALL_RADIUS > FIELD_W) {
      ball.x = FIELD_W - BALL_RADIUS
      if (ball.vx > 0f) {
        ball.vx = -abs(ball.vx) * 0.78f
        outEvents.add(FoosKickSoundEvent.WALL_BOUNCE)
      }
    }

    val insideGoalMouth = abs(ball.x - 0.50f) <= (GOAL_HALF_W - BALL_RADIUS * 0.45f)

    // Top end (P2 goal: P1 scores!)
    if (ball.y - BALL_RADIUS < 0f) {
      if (insideGoalMouth) {
        return true // P1 scored!
      } else {
        ball.y = BALL_RADIUS
        if (ball.vy < 0f) {
          ball.vy = abs(ball.vy) * 0.78f
          // Angled corner bevel kicks ball inward slightly
          ball.vx += (0.50f - ball.x) * 0.35f
          outEvents.add(FoosKickSoundEvent.WALL_BOUNCE)
        }
      }
    }

    // Bottom end (P1 goal: P2 scores!)
    if (ball.y + BALL_RADIUS > FIELD_H) {
      if (insideGoalMouth) {
        return false // P2 scored!
      } else {
        ball.y = FIELD_H - BALL_RADIUS
        if (ball.vy > 0f) {
          ball.vy = -abs(ball.vy) * 0.78f
          ball.vx += (0.50f - ball.x) * 0.35f
          outEvents.add(FoosKickSoundEvent.WALL_BOUNCE)
        }
      }
    }

    return null
  }

  private fun checkPocketCapture(
    ball: MutableBall,
    outEvents: MutableList<FoosKickSoundEvent>,
  ) {
    val spd = hypot(ball.vx, ball.vy)
    for (p in pockets) {
      if (p.occupiedBallId != null) continue
      if (ball.exitGraceTimer > 0f && p.index == ball.lastExitedPocket) continue
      val d = hypot(p.x - ball.x, p.y - ball.y)
      if (d < POCKET_RADIUS * 0.68f && spd < CAPTURE_SPEED_LIMIT) {
        p.occupiedBallId = ball.id
        ball.pocketIndex = p.index
        ball.x = p.x
        ball.y = p.y
        ball.vx = 0f
        ball.vy = 0f
        ball.cpuAssigned = false
        ball.cpuReactTimer = computeCpuDelaySec(p.row)
        outEvents.add(FoosKickSoundEvent.POCKET_DROP)
        break
      }
    }
  }

  private fun computeCpuDelaySec(row: Int): Float {
    val base =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.56f
        CpuDifficulty.CHALLENGER -> 0.35f
        CpuDifficulty.ACE -> 0.21f
      }
    val jitter = rng.nextFloat() * (if (settings.cpuDifficulty == CpuDifficulty.ACE) 0.11f else 0.22f)
    // CPU reacts slightly faster on pockets closer to its own defense
    val rowMod = if (row == 0) -0.04f else 0f
    return (base + jitter + rowMod).coerceAtLeast(0.16f)
  }

  private fun updateCpuReactions(dt: Float, outEvents: MutableList<FoosKickSoundEvent>) {
    for (ball in balls) {
      val pIdx = ball.pocketIndex ?: continue
      val pocket = pockets.getOrNull(pIdx) ?: continue
      if (!ball.cpuAssigned) {
        ball.cpuAssigned = true
        ball.cpuReactTimer = computeCpuDelaySec(pocket.row)
      }
      ball.cpuReactTimer -= dt
      if (ball.cpuReactTimer <= 0f) {
        when (settings.variant) {
          FoosKickVariant.SIDE_RAIL_ROWS -> pressRowButton(isP1 = false, row = pocket.row, outEvents = outEvents)
          FoosKickVariant.END_LANES_COLS -> pressColButton(isP1 = false, col = pocket.col, outEvents = outEvents)
          FoosKickVariant.DUAL_AXIS -> {
            if (rng.nextBoolean()) {
              if (!pressRowButton(isP1 = false, row = pocket.row, outEvents = outEvents)) {
                pressColButton(isP1 = false, col = pocket.col, outEvents = outEvents)
              }
            } else {
              if (!pressColButton(isP1 = false, col = pocket.col, outEvents = outEvents)) {
                pressRowButton(isP1 = false, row = pocket.row, outEvents = outEvents)
              }
            }
          }
        }
      }
    }
  }

  private fun buildSnapshot(): FoosKickSnapshot {
    val activeRows = MutableList(ROWS) { false }
    val activeCols = MutableList(COLS) { false }
    for (p in pockets) {
      if (p.occupiedBallId != null) {
        activeRows[p.row] = true
        activeCols[p.col] = true
      }
    }
    return FoosKickSnapshot(
      variant = settings.variant,
      pockets =
        pockets.map {
          FoosPocketSnapshot(
            index = it.index,
            row = it.row,
            col = it.col,
            x = it.x,
            y = it.y,
            radius = POCKET_RADIUS,
            occupiedBallId = it.occupiedBallId,
            kickFlashTimer = it.kickFlashTimer,
            lastKickedByP1 = it.lastKickedByP1,
          )
        },
      balls =
        balls.map {
          FoosBallSnapshot(
            id = it.id,
            x = it.x,
            y = it.y,
            vx = it.vx,
            vy = it.vy,
            radius = BALL_RADIUS,
            spinDeg = it.spinDeg,
            pocketIndex = it.pocketIndex,
            kickedByP1 = it.kickedByP1,
          )
        },
      p1Score = p1Score,
      p2Score = p2Score,
      targetScore = settings.targetScore,
      p1RowCooldowns = p1RowCooldowns.toList(),
      p2RowCooldowns = p2RowCooldowns.toList(),
      p1ColCooldowns = p1ColCooldowns.toList(),
      p2ColCooldowns = p2ColCooldowns.toList(),
      activeRowsWithBall = activeRows,
      activeColsWithBall = activeCols,
      totalKicksWon = totalKicksWon,
      goalBanner = goalBanner,
      goalFlashTimer = goalFlashTimer,
      winnerIsP1 = winnerIsP1,
    )
  }
}
