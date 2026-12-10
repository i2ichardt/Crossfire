package com.example.minigolf

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.MiniGolfCoursePack
import com.example.model.MiniGolfScoringRule
import com.example.model.MiniGolfSettings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class GolfSoundEvent {
  PUTT,
  BANK_HIT,
  CUP_DROP,
  HOLE_IN_ONE,
  WATER_SPLASH,
}

data class GolfRect(
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
)

data class GolfWallSegment(
  val x1: Float,
  val y1: Float,
  val x2: Float,
  val y2: Float,
)

data class GolfBumper(
  val x: Float,
  val y: Float,
  val radius: Float,
)

data class GolfBoostRamp(
  val rect: GolfRect,
  val ax: Float,
  val ay: Float,
)

data class GolfMovingGate(
  val centerX: Float,
  val centerY: Float,
  val w: Float,
  val h: Float,
  val amplitudeX: Float,
  val speedRad: Float,
  val phase: Float = 0f,
)

data class GolfHoleLayout(
  val holeNumber: Int,
  val name: String,
  val par: Int,
  val teeX: Float,
  val teeY: Float,
  val cupX: Float,
  val cupY: Float,
  val walls: List<GolfRect> = emptyList(),
  val segments: List<GolfWallSegment> = emptyList(),
  val bumpers: List<GolfBumper> = emptyList(),
  val sandTraps: List<GolfRect> = emptyList(),
  val waterHazards: List<GolfRect> = emptyList(),
  val boostRamps: List<GolfBoostRamp> = emptyList(),
  val movingGates: List<GolfMovingGate> = emptyList(),
)

data class GolfBallSnapshot(
  val x: Float = 0.5f,
  val y: Float = 1.28f,
  val vx: Float = 0f,
  val vy: Float = 0f,
  val holed: Boolean = false,
  val strokesThisHole: Int = 0,
  val inSand: Boolean = false,
  val splashTimer: Float = 0f,
  val cupDropAnim: Float = 0f,
)

data class MiniGolfSnapshot(
  val holeNumber: Int = 1,
  val totalHoles: Int = 6,
  val holeName: String = "Warmup Straight",
  val par: Int = 2,
  val layout: GolfHoleLayout = MiniGolfCourses.allHoles.first(),
  val gateRects: List<GolfRect> = emptyList(),
  val p1Ball: GolfBallSnapshot = GolfBallSnapshot(),
  val p2Ball: GolfBallSnapshot = GolfBallSnapshot(),
  val p1TotalStrokes: Int = 0,
  val p2TotalStrokes: Int = 0,
  val p1TotalParDiff: Int = 0,
  val p2TotalParDiff: Int = 0,
  val p1HolesWon: Int = 0,
  val p2HolesWon: Int = 0,
  val p1HoleScores: List<Int> = emptyList(),
  val p2HoleScores: List<Int> = emptyList(),
  val activePlayerIsP1: Boolean = true,
  val ballMoving: Boolean = false,
  val holeCompletePause: Boolean = false,
  val holesInOneCount: Int = 0,
  val statusBanner: String = "PLAYER 1 TO PUTT",
  val winnerIsP1: Boolean? = null,
  val matchEndedTie: Boolean = false,
)

object MiniGolfCourses {
  const val WORLD_W = 1.0f
  const val WORLD_H = 1.48f
  const val MARGIN = 0.055f

  val allHoles: List<GolfHoleLayout> = listOf(
    // 1. Warmup Straight (Par 2)
    GolfHoleLayout(
      holeNumber = 1,
      name = "Warmup Straight",
      par = 2,
      teeX = 0.50f,
      teeY = 1.28f,
      cupX = 0.50f,
      cupY = 0.20f,
      segments = listOf(
        GolfWallSegment(MARGIN, 0.22f, 0.22f, MARGIN),
        GolfWallSegment(1f - MARGIN, 0.22f, 1f - 0.22f, MARGIN),
      ),
      bumpers = listOf(
        GolfBumper(0.50f, 0.72f, 0.048f),
      ),
    ),
    // 2. Bank Alley (Par 2)
    GolfHoleLayout(
      holeNumber = 2,
      name = "Bank Alley",
      par = 2,
      teeX = 0.26f,
      teeY = 1.28f,
      cupX = 0.76f,
      cupY = 0.24f,
      walls = listOf(
        GolfRect(0.45f, 0.54f, 0.50f, 0.08f),
      ),
      segments = listOf(
        GolfWallSegment(MARGIN, 0.24f, 0.26f, MARGIN),
        GolfWallSegment(1f - MARGIN, 1.32f, 1f - 0.22f, 1.425f),
      ),
      sandTraps = listOf(
        GolfRect(0.58f, 0.14f, 0.30f, 0.22f),
      ),
    ),
    // 3. Twin Lagoons (Par 3)
    GolfHoleLayout(
      holeNumber = 3,
      name = "Twin Lagoons",
      par = 3,
      teeX = 0.50f,
      teeY = 1.30f,
      cupX = 0.50f,
      cupY = 0.19f,
      waterHazards = listOf(
        GolfRect(MARGIN, 0.58f, 0.27f, 0.34f),
        GolfRect(1f - MARGIN - 0.27f, 0.58f, 0.27f, 0.34f),
      ),
      boostRamps = listOf(
        GolfBoostRamp(GolfRect(0.42f, 0.62f, 0.16f, 0.26f), ax = 0f, ay = -1.65f),
      ),
      sandTraps = listOf(
        GolfRect(0.14f, 0.14f, 0.20f, 0.16f),
        GolfRect(0.66f, 0.14f, 0.20f, 0.16f),
      ),
    ),
    // 4. Windmill Gate (Par 3)
    GolfHoleLayout(
      holeNumber = 4,
      name = "Windmill Gate",
      par = 3,
      teeX = 0.50f,
      teeY = 1.30f,
      cupX = 0.50f,
      cupY = 0.18f,
      walls = listOf(
        GolfRect(MARGIN, 0.68f, 0.24f, 0.07f),
        GolfRect(1f - MARGIN - 0.24f, 0.68f, 0.24f, 0.07f),
      ),
      movingGates = listOf(
        GolfMovingGate(centerX = 0.50f, centerY = 0.715f, w = 0.18f, h = 0.055f, amplitudeX = 0.16f, speedRad = 2.1f),
      ),
      sandTraps = listOf(
        GolfRect(0.32f, 0.08f, 0.36f, 0.06f),
      ),
      segments = listOf(
        GolfWallSegment(MARGIN, 0.24f, 0.24f, MARGIN),
        GolfWallSegment(1f - MARGIN, 0.24f, 0.76f, MARGIN),
      ),
    ),
    // 5. Diamond Island (Par 3)
    GolfHoleLayout(
      holeNumber = 5,
      name = "Diamond Island",
      par = 3,
      teeX = 0.50f,
      teeY = 1.30f,
      cupX = 0.50f,
      cupY = 0.20f,
      segments = listOf(
        GolfWallSegment(0.50f, 0.54f, 0.68f, 0.74f),
        GolfWallSegment(0.68f, 0.74f, 0.50f, 0.94f),
        GolfWallSegment(0.50f, 0.94f, 0.32f, 0.74f),
        GolfWallSegment(0.32f, 0.74f, 0.50f, 0.54f),
      ),
      boostRamps = listOf(
        GolfBoostRamp(GolfRect(0.11f, 0.62f, 0.15f, 0.24f), ax = 0f, ay = -1.55f),
      ),
      sandTraps = listOf(
        GolfRect(0.73f, 0.62f, 0.17f, 0.24f),
      ),
    ),
    // 6. S-Curve Chicane (Par 3)
    GolfHoleLayout(
      holeNumber = 6,
      name = "S-Curve Chicane",
      par = 3,
      teeX = 0.22f,
      teeY = 1.28f,
      cupX = 0.78f,
      cupY = 0.20f,
      walls = listOf(
        GolfRect(MARGIN, 0.92f, 0.52f, 0.065f),
        GolfRect(0.42f, 0.48f, 0.525f, 0.065f),
      ),
      sandTraps = listOf(
        GolfRect(0.14f, 0.56f, 0.24f, 0.20f),
      ),
      segments = listOf(
        GolfWallSegment(1f - MARGIN, 1.12f, 0.78f, 1.425f),
        GolfWallSegment(MARGIN, 0.24f, 0.25f, MARGIN),
      ),
    ),
    // 7. Water Skip (Par 3)
    GolfHoleLayout(
      holeNumber = 7,
      name = "Water Skip",
      par = 3,
      teeX = 0.50f,
      teeY = 1.32f,
      cupX = 0.50f,
      cupY = 0.18f,
      waterHazards = listOf(
        GolfRect(MARGIN, 0.72f, 0.18f, 0.22f),
        GolfRect(0.38f, 0.72f, 0.24f, 0.22f),
        GolfRect(1f - MARGIN - 0.18f, 0.72f, 0.18f, 0.22f),
      ),
      boostRamps = listOf(
        GolfBoostRamp(GolfRect(0.245f, 0.73f, 0.125f, 0.20f), ax = 0f, ay = -1.75f),
        GolfBoostRamp(GolfRect(0.630f, 0.73f, 0.125f, 0.20f), ax = 0f, ay = -1.75f),
      ),
      bumpers = listOf(
        GolfBumper(0.50f, 0.42f, 0.045f),
      ),
    ),
    // 8. Pinball Parlor (Par 4)
    GolfHoleLayout(
      holeNumber = 8,
      name = "Pinball Parlor",
      par = 4,
      teeX = 0.50f,
      teeY = 1.32f,
      cupX = 0.50f,
      cupY = 0.19f,
      bumpers = listOf(
        GolfBumper(0.32f, 0.92f, 0.046f),
        GolfBumper(0.68f, 0.92f, 0.046f),
        GolfBumper(0.50f, 0.66f, 0.052f),
      ),
      movingGates = listOf(
        GolfMovingGate(centerX = 0.50f, centerY = 0.41f, w = 0.22f, h = 0.05f, amplitudeX = 0.20f, speedRad = 2.4f, phase = 0.9f),
      ),
      sandTraps = listOf(
        GolfRect(0.10f, 0.24f, 0.18f, 0.22f),
        GolfRect(0.72f, 0.24f, 0.18f, 0.22f),
      ),
    ),
    // 9. Championship Gauntlet (Par 4)
    GolfHoleLayout(
      holeNumber = 9,
      name = "Grand Finale",
      par = 4,
      teeX = 0.22f,
      teeY = 1.32f,
      cupX = 0.78f,
      cupY = 0.19f,
      waterHazards = listOf(
        GolfRect(0.58f, 0.96f, 0.365f, 0.20f),
      ),
      walls = listOf(
        GolfRect(MARGIN, 0.70f, 0.44f, 0.06f),
      ),
      movingGates = listOf(
        GolfMovingGate(centerX = 0.68f, centerY = 0.47f, w = 0.18f, h = 0.05f, amplitudeX = 0.18f, speedRad = 2.6f),
      ),
      boostRamps = listOf(
        GolfBoostRamp(GolfRect(0.14f, 0.26f, 0.22f, 0.14f), ax = 1.50f, ay = -0.50f),
      ),
      sandTraps = listOf(
        GolfRect(0.46f, 0.12f, 0.16f, 0.22f),
      ),
      segments = listOf(
        GolfWallSegment(MARGIN, 0.24f, 0.26f, MARGIN),
        GolfWallSegment(1f - MARGIN, 0.22f, 0.76f, MARGIN),
      ),
    ),
  )
}

private class MutableGolfBall {
  var x = 0.5f
  var y = 1.28f
  var vx = 0f
  var vy = 0f
  var safeX = 0.5f
  var safeY = 1.28f
  var holed = false
  var strokes = 0
  var inSand = false
  var splashTimer = 0f
  var cupDropAnim = 0f

  fun reset(tx: Float, ty: Float) {
    x = tx
    y = ty
    safeX = tx
    safeY = ty
    vx = 0f
    vy = 0f
    holed = false
    strokes = 0
    inSand = false
    splashTimer = 0f
    cupDropAnim = 0f
  }

  fun toSnapshot(): GolfBallSnapshot =
    GolfBallSnapshot(
      x = x,
      y = y,
      vx = vx,
      vy = vy,
      holed = holed,
      strokesThisHole = strokes,
      inSand = inSand,
      splashTimer = splashTimer,
      cupDropAnim = cupDropAnim,
    )
}

class MiniGolfEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val BALL_RADIUS = 0.024f
    const val CUP_RADIUS = 0.036f
    const val MAX_PUTT_SPEED = 1.92f
    const val MIN_PUTT_SPEED = 0.16f
    const val STOP_SPEED = 0.025f
    const val MAX_STROKES_PER_HOLE = 8
  }

  private var settings = MiniGolfSettings()
  private var rng = Random(1L)

  private var holeIndex = 0
  private var elapsedSec = 0f
  private var activePlayerIsP1 = true
  private var honorIsP1 = true
  private var ballMoving = false
  private var settleTimer = 0f
  private var holePauseTimer = 0f
  private var cpuThinkTimer = 0f
  private var holesInOneCount = 0

  private val p1Ball = MutableGolfBall()
  private val p2Ball = MutableGolfBall()
  private var p1TotalStrokes = 0
  private var p2TotalStrokes = 0
  private var totalParPlayed = 0
  private var p1HolesWon = 0
  private var p2HolesWon = 0
  private val p1HoleScores = ArrayList<Int>(9)
  private val p2HoleScores = ArrayList<Int>(9)

  private var statusBanner = "PLAYER 1 TO PUTT"
  private var winnerIsP1: Boolean? = null
  private var matchEndedTie = false

  var snapshot: MiniGolfSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(MiniGolfSettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: MiniGolfSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: MiniGolfSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    holeIndex = 0
    elapsedSec = 0f
    honorIsP1 = true
    activePlayerIsP1 = true
    ballMoving = false
    settleTimer = 0f
    holePauseTimer = 0f
    cpuThinkTimer = 0f
    holesInOneCount = 0
    p1TotalStrokes = 0
    p2TotalStrokes = 0
    totalParPlayed = 0
    p1HolesWon = 0
    p2HolesWon = 0
    p1HoleScores.clear()
    p2HoleScores.clear()
    winnerIsP1 = null
    matchEndedTie = false
    setupCurrentHole()
    snapshot = buildSnapshot()
  }

  private fun currentLayout(): GolfHoleLayout =
    MiniGolfCourses.allHoles[holeIndex.coerceIn(0, MiniGolfCourses.allHoles.lastIndex)]

  private fun setupCurrentHole() {
    val hole = currentLayout()
    // Offset tee positions slightly side-by-side so P1 & P2 don't overlap on tee
    p1Ball.reset(hole.teeX - 0.036f, hole.teeY)
    p2Ball.reset(hole.teeX + 0.036f, hole.teeY)
    activePlayerIsP1 = honorIsP1
    ballMoving = false
    settleTimer = 0f
    holePauseTimer = 0f
    val who = playerLabel(activePlayerIsP1)
    statusBanner = "HOLE ${hole.holeNumber}: ${hole.name.uppercase()} · $who UP"
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuThinkTimer = settings.cpuDifficulty.lerp(0.95f, 0.42f)
    }
  }

  private fun playerLabel(isP1: Boolean): String =
    if (isP1) "PLAYER 1" else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"

  fun puttActiveBall(
    dirX: Float,
    dirY: Float,
    power01: Float,
    outEvents: MutableList<GolfSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return false
    if (ballMoving || holePauseTimer > 0f) return false
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return false
    return executePutt(activePlayerIsP1, dirX, dirY, power01, outEvents)
  }

  private fun executePutt(
    isP1: Boolean,
    dirX: Float,
    dirY: Float,
    power01: Float,
    outEvents: MutableList<GolfSoundEvent>,
  ): Boolean {
    val ball = if (isP1) p1Ball else p2Ball
    if (ball.holed) return false
    val mag = hypot(dirX, dirY)
    if (mag < 0.001f) return false
    val clampedPower = power01.coerceIn(0f, 1f)
    if (clampedPower < 0.05f) return false

    val nx = dirX / mag
    val ny = dirY / mag
    val speed = MIN_PUTT_SPEED + (MAX_PUTT_SPEED - MIN_PUTT_SPEED) * clampedPower

    ball.safeX = ball.x
    ball.safeY = ball.y
    ball.vx = nx * speed
    ball.vy = ny * speed
    ball.strokes++
    ballMoving = true
    settleTimer = 0f
    statusBanner = "${playerLabel(isP1)} STROKE #${ball.strokes}"
    outEvents.add(GolfSoundEvent.PUTT)
    snapshot = buildSnapshot()
    return true
  }

  fun step(dt: Float, outEvents: MutableList<GolfSoundEvent>): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return true

    elapsedSec += dt
    if (p1Ball.splashTimer > 0f) p1Ball.splashTimer = max(0f, p1Ball.splashTimer - dt)
    if (p2Ball.splashTimer > 0f) p2Ball.splashTimer = max(0f, p2Ball.splashTimer - dt)
    if (p1Ball.holed && p1Ball.cupDropAnim < 1f) p1Ball.cupDropAnim = min(1f, p1Ball.cupDropAnim + dt * 4f)
    if (p2Ball.holed && p2Ball.cupDropAnim < 1f) p2Ball.cupDropAnim = min(1f, p2Ball.cupDropAnim + dt * 4f)

    if (holePauseTimer > 0f) {
      holePauseTimer -= dt
      if (holePauseTimer <= 0f) {
        advanceToNextHoleOrFinish()
      }
      snapshot = buildSnapshot()
      return winnerIsP1 != null || matchEndedTie
    }

    val hole = currentLayout()
    val gates = currentGateRects(hole)

    if (ballMoving) {
      stepBallPhysics(p1Ball, hole, gates, outEvents, dt)
      stepBallPhysics(p2Ball, hole, gates, outEvents, dt)
      resolveBallToBallCollision(outEvents)

      val p1Moving = !p1Ball.holed && hypot(p1Ball.vx, p1Ball.vy) > STOP_SPEED
      val p2Moving = !p2Ball.holed && hypot(p2Ball.vx, p2Ball.vy) > STOP_SPEED
      if (!p1Moving && !p2Moving) {
        p1Ball.vx = 0f; p1Ball.vy = 0f
        p2Ball.vx = 0f; p2Ball.vy = 0f
        settleTimer += dt
        if (settleTimer >= 0.24f) {
          ballMoving = false
          onTurnSettled()
        }
      } else {
        settleTimer = 0f
      }
    } else if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuThinkTimer -= dt
      if (cpuThinkTimer <= 0f) {
        performCpuPutt(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null || matchEndedTie
  }

  private fun currentGateRects(hole: GolfHoleLayout): List<GolfRect> =
    hole.movingGates.map { g ->
      val cx = g.centerX + sin(elapsedSec * g.speedRad + g.phase) * g.amplitudeX
      GolfRect(cx - g.w * 0.5f, g.centerY - g.h * 0.5f, g.w, g.h)
    }

  private fun stepBallPhysics(
    ball: MutableGolfBall,
    hole: GolfHoleLayout,
    gates: List<GolfRect>,
    outEvents: MutableList<GolfSoundEvent>,
    dt: Float,
  ) {
    if (ball.holed) return
    val speed = hypot(ball.vx, ball.vy)
    if (speed <= 0.0001f) return

    // Sub-step twice for tunnel-proof rail bounces
    val subSteps = 2
    val sdt = dt / subSteps
    for (s in 0 until subSteps) {
      ball.x += ball.vx * sdt
      ball.y += ball.vy * sdt

      // Boost ramps apply gentle acceleration
      for (ramp in hole.boostRamps) {
        if (pointInRect(ball.x, ball.y, ramp.rect)) {
          ball.vx += ramp.ax * sdt
          ball.vy += ramp.ay * sdt
        }
      }

      // Outer course perimeter walls
      val minX = MiniGolfCourses.MARGIN + BALL_RADIUS
      val maxX = MiniGolfCourses.WORLD_W - MiniGolfCourses.MARGIN - BALL_RADIUS
      val minY = MiniGolfCourses.MARGIN + BALL_RADIUS
      val maxY = MiniGolfCourses.WORLD_H - MiniGolfCourses.MARGIN - BALL_RADIUS
      if (ball.x < minX) {
        ball.x = minX; ball.vx = abs(ball.vx) * 0.86f; outEvents.add(GolfSoundEvent.BANK_HIT)
      } else if (ball.x > maxX) {
        ball.x = maxX; ball.vx = -abs(ball.vx) * 0.86f; outEvents.add(GolfSoundEvent.BANK_HIT)
      }
      if (ball.y < minY) {
        ball.y = minY; ball.vy = abs(ball.vy) * 0.86f; outEvents.add(GolfSoundEvent.BANK_HIT)
      } else if (ball.y > maxY) {
        ball.y = maxY; ball.vy = -abs(ball.vy) * 0.86f; outEvents.add(GolfSoundEvent.BANK_HIT)
      }

      // Rectangular obstacles & moving gates
      for (rect in hole.walls) {
        collideBallRect(ball, rect, restitution = 0.84f, outEvents = outEvents)
      }
      for (gate in gates) {
        collideBallRect(ball, gate, restitution = 0.90f, outEvents = outEvents)
      }

      // Angled wall segments (45° deflectors & islands)
      for (seg in hole.segments) {
        collideBallSegment(ball, seg, restitution = 0.86f, outEvents = outEvents)
      }

      // Circular bouncy bumpers
      for (bumper in hole.bumpers) {
        collideBallCircle(ball, bumper.x, bumper.y, bumper.radius, restitution = 1.08f, outEvents = outEvents)
      }

      // Water hazard check
      for (water in hole.waterHazards) {
        if (pointInRect(ball.x, ball.y, water)) {
          ball.x = ball.safeX
          ball.y = ball.safeY
          ball.vx = 0f
          ball.vy = 0f
          ball.strokes = min(MAX_STROKES_PER_HOLE, ball.strokes + 1)
          ball.splashTimer = 0.9f
          outEvents.add(GolfSoundEvent.WATER_SPLASH)
          statusBanner = "SPLASH! +1 PENALTY STROKE"
          return
        }
      }

      // Cup check
      val dxCup = hole.cupX - ball.x
      val dyCup = hole.cupY - ball.y
      val dCup = hypot(dxCup, dyCup)
      if (dCup <= CUP_RADIUS) {
        val curSpeed = hypot(ball.vx, ball.vy)
        if (curSpeed <= 1.28f || dCup <= CUP_RADIUS * 0.56f) {
          ball.holed = true
          ball.x = hole.cupX
          ball.y = hole.cupY
          ball.vx = 0f
          ball.vy = 0f
          ball.cupDropAnim = 0f
          if (ball.strokes == 1) {
            holesInOneCount++
            outEvents.add(GolfSoundEvent.HOLE_IN_ONE)
            statusBanner = "ACE! HOLE IN ONE!"
          } else {
            outEvents.add(GolfSoundEvent.CUP_DROP)
            statusBanner = scoreCallout(ball.strokes, hole.par)
          }
          return
        } else {
          // Lip-out tug slightly alters trajectory when moving too fast
          val perpX = -dyCup / max(0.001f, dCup)
          val perpY = dxCup / max(0.001f, dCup)
          ball.vx = ball.vx * 0.85f + perpX * 0.18f
          ball.vy = ball.vy * 0.85f + perpY * 0.18f
        }
      }
    }

    // Check sand trap status & turf rolling friction
    ball.inSand = hole.sandTraps.any { pointInRect(ball.x, ball.y, it) }
    val curSpd = hypot(ball.vx, ball.vy)
    if (curSpd > 0.0001f) {
      val decel = if (ball.inSand) 2.25f else 0.72f
      val nextSpd = max(0f, curSpd - decel * dt)
      val scale = nextSpd / curSpd
      ball.vx *= scale
      ball.vy *= scale
    }
    if (hypot(ball.vx, ball.vy) < STOP_SPEED) {
      ball.vx = 0f
      ball.vy = 0f
    }
  }

  private fun resolveBallToBallCollision(outEvents: MutableList<GolfSoundEvent>) {
    if (p1Ball.holed || p2Ball.holed) return
    val dx = p2Ball.x - p1Ball.x
    val dy = p2Ball.y - p1Ball.y
    val dist = hypot(dx, dy)
    val minDist = BALL_RADIUS * 2f
    if (dist in 0.0001f..minDist) {
      val nx = dx / dist
      val ny = dy / dist
      val overlap = minDist - dist
      p1Ball.x -= nx * overlap * 0.5f
      p1Ball.y -= ny * overlap * 0.5f
      p2Ball.x += nx * overlap * 0.5f
      p2Ball.y += ny * overlap * 0.5f

      val rvx = p2Ball.vx - p1Ball.vx
      val rvy = p2Ball.vy - p1Ball.vy
      val vn = rvx * nx + rvy * ny
      if (vn < 0f) {
        val j = -0.92f * vn
        p1Ball.vx -= j * nx
        p1Ball.vy -= j * ny
        p2Ball.vx += j * nx
        p2Ball.vy += j * ny
        outEvents.add(GolfSoundEvent.BANK_HIT)
      }
    }
  }

  private fun collideBallRect(
    ball: MutableGolfBall,
    rect: GolfRect,
    restitution: Float,
    outEvents: MutableList<GolfSoundEvent>,
  ) {
    val closestX = ball.x.coerceIn(rect.x, rect.x + rect.w)
    val closestY = ball.y.coerceIn(rect.y, rect.y + rect.h)
    val dx = ball.x - closestX
    val dy = ball.y - closestY
    val dSq = dx * dx + dy * dy
    if (dSq >= BALL_RADIUS * BALL_RADIUS) return

    val d = sqrt(dSq)
    val nx: Float
    val ny: Float
    val pen: Float
    if (d > 0.0001f) {
      nx = dx / d
      ny = dy / d
      pen = BALL_RADIUS - d
    } else {
      val leftPen = abs(ball.x - rect.x)
      val rightPen = abs(rect.x + rect.w - ball.x)
      val topPen = abs(ball.y - rect.y)
      val botPen = abs(rect.y + rect.h - ball.y)
      val m = min(min(leftPen, rightPen), min(topPen, botPen))
      when (m) {
        leftPen -> { nx = -1f; ny = 0f }
        rightPen -> { nx = 1f; ny = 0f }
        topPen -> { nx = 0f; ny = -1f }
        else -> { nx = 0f; ny = 1f }
      }
      pen = BALL_RADIUS + m
    }
    ball.x += nx * pen
    ball.y += ny * pen
    val vn = ball.vx * nx + ball.vy * ny
    if (vn < 0f) {
      ball.vx -= (1f + restitution) * vn * nx
      ball.vy -= (1f + restitution) * vn * ny
      outEvents.add(GolfSoundEvent.BANK_HIT)
    }
  }

  private fun collideBallSegment(
    ball: MutableGolfBall,
    seg: GolfWallSegment,
    restitution: Float,
    outEvents: MutableList<GolfSoundEvent>,
  ) {
    val sx = seg.x2 - seg.x1
    val sy = seg.y2 - seg.y1
    val lenSq = sx * sx + sy * sy
    if (lenSq < 1e-6f) return
    val t = (((ball.x - seg.x1) * sx + (ball.y - seg.y1) * sy) / lenSq).coerceIn(0f, 1f)
    val px = seg.x1 + sx * t
    val py = seg.y1 + sy * t
    val dx = ball.x - px
    val dy = ball.y - py
    val d = hypot(dx, dy)
    if (d >= BALL_RADIUS || d < 1e-5f) return
    val nx = dx / d
    val ny = dy / d
    ball.x += nx * (BALL_RADIUS - d)
    ball.y += ny * (BALL_RADIUS - d)
    val vn = ball.vx * nx + ball.vy * ny
    if (vn < 0f) {
      ball.vx -= (1f + restitution) * vn * nx
      ball.vy -= (1f + restitution) * vn * ny
      outEvents.add(GolfSoundEvent.BANK_HIT)
    }
  }

  private fun collideBallCircle(
    ball: MutableGolfBall,
    cx: Float,
    cy: Float,
    r: Float,
    restitution: Float,
    outEvents: MutableList<GolfSoundEvent>,
  ) {
    val dx = ball.x - cx
    val dy = ball.y - cy
    val minDist = BALL_RADIUS + r
    val d = hypot(dx, dy)
    if (d >= minDist || d < 1e-5f) return
    val nx = dx / d
    val ny = dy / d
    ball.x += nx * (minDist - d)
    ball.y += ny * (minDist - d)
    val vn = ball.vx * nx + ball.vy * ny
    if (vn < 0f) {
      ball.vx -= (1f + restitution) * vn * nx
      ball.vy -= (1f + restitution) * vn * ny
      outEvents.add(GolfSoundEvent.BANK_HIT)
    }
  }

  private fun pointInRect(x: Float, y: Float, rect: GolfRect): Boolean =
    x >= rect.x && x <= rect.x + rect.w && y >= rect.y && y <= rect.y + rect.h

  private fun onTurnSettled() {
    val hole = currentLayout()
    // Cap max strokes per hole so nobody ever gets softlocked on an awkward obstacle
    if (!p1Ball.holed && p1Ball.strokes >= MAX_STROKES_PER_HOLE) {
      p1Ball.holed = true
      p1Ball.x = hole.cupX
      p1Ball.y = hole.cupY
    }
    if (!p2Ball.holed && p2Ball.strokes >= MAX_STROKES_PER_HOLE) {
      p2Ball.holed = true
      p2Ball.x = hole.cupX
      p2Ball.y = hole.cupY
    }

    if (p1Ball.holed && p2Ball.holed) {
      // Record hole results
      p1TotalStrokes += p1Ball.strokes
      p2TotalStrokes += p2Ball.strokes
      totalParPlayed += hole.par
      p1HoleScores.add(p1Ball.strokes)
      p2HoleScores.add(p2Ball.strokes)
      if (p1Ball.strokes < p2Ball.strokes) {
        p1HolesWon++
        honorIsP1 = true
      } else if (p2Ball.strokes < p1Ball.strokes) {
        p2HolesWon++
        honorIsP1 = false
      } else {
        honorIsP1 = !honorIsP1
      }
      holePauseTimer = 1.45f
      statusBanner =
        when {
          p1Ball.strokes < p2Ball.strokes -> "HOLE ${hole.holeNumber} COMPLETE · P1 (${p1Ball.strokes} vs ${p2Ball.strokes})"
          p2Ball.strokes < p1Ball.strokes -> "HOLE ${hole.holeNumber} COMPLETE · ${playerLabel(false)} (${p2Ball.strokes} vs ${p1Ball.strokes})"
          else -> "HOLE ${hole.holeNumber} HALVED (${p1Ball.strokes} — ${p2Ball.strokes})"
        }
      return
    }

    // Choose next active player: whoever isn't holed, or furthest from the cup!
    activePlayerIsP1 =
      when {
        p1Ball.holed -> false
        p2Ball.holed -> true
        else -> {
          val d1 = hypot(hole.cupX - p1Ball.x, hole.cupY - p1Ball.y)
          val d2 = hypot(hole.cupX - p2Ball.x, hole.cupY - p2Ball.y)
          // If both just teed off or roughly equidistant, alternate cleanly
          if (p1Ball.strokes == 0 && p2Ball.strokes > 0) true
          else if (p2Ball.strokes == 0 && p1Ball.strokes > 0) false
          else d1 >= d2
        }
      }

    statusBanner = "${playerLabel(activePlayerIsP1)}'S TURN"
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuThinkTimer = settings.cpuDifficulty.lerp(0.95f, 0.38f)
    }
  }

  private fun advanceToNextHoleOrFinish() {
    val totalHoles = settings.coursePack.holeCount
    if (holeIndex + 1 >= totalHoles) {
      when (settings.scoringRule) {
        MiniGolfScoringRule.STROKE_PLAY -> {
          when {
            p1TotalStrokes < p2TotalStrokes -> winnerIsP1 = true
            p2TotalStrokes < p1TotalStrokes -> winnerIsP1 = false
            else -> matchEndedTie = true
          }
        }
        MiniGolfScoringRule.MATCH_PLAY -> {
          when {
            p1HolesWon > p2HolesWon -> winnerIsP1 = true
            p2HolesWon > p1HolesWon -> winnerIsP1 = false
            p1TotalStrokes < p2TotalStrokes -> winnerIsP1 = true
            p2TotalStrokes < p1TotalStrokes -> winnerIsP1 = false
            else -> matchEndedTie = true
          }
        }
      }
      statusBanner =
        when (winnerIsP1) {
          true -> "PLAYER 1 TAKES THE TROPHY!"
          false -> "${playerLabel(false)} WINS THE MATCH!"
          null -> "MATCH TIED EVEN!"
        }
    } else {
      holeIndex++
      setupCurrentHole()
    }
  }

  private fun performCpuPutt(outEvents: MutableList<GolfSoundEvent>) {
    val hole = currentLayout()
    val bx = p2Ball.x
    val by = p2Ball.y

    // Evaluate direct shot + bank shots + lane layups using lightweight rollout
    val directAngle = atan2(hole.cupY - by, hole.cupX - bx)
    val directDist = hypot(hole.cupX - bx, hole.cupY - by)
    val candidateAngles = ArrayList<Float>(15)
    candidateAngles.add(directAngle)
    for (degOff in listOf(-12f, 12f, -26f, 26f, -42f, 42f, -62f, 62f)) {
      candidateAngles.add(directAngle + (degOff * PI.toFloat() / 180f))
    }
    // Also sample left/right rail bank targets
    candidateAngles.add(atan2((hole.cupY + by) * 0.5f - by, MiniGolfCourses.MARGIN - bx))
    candidateAngles.add(atan2((hole.cupY + by) * 0.5f - by, (1f - MiniGolfCourses.MARGIN) - bx))

    var bestAngle = directAngle
    var bestPower = (directDist / 0.85f).coerceIn(0.22f, 0.92f)
    var bestScore = Float.MAX_VALUE

    for (ang in candidateAngles) {
      for (pwr in listOf(0.45f, 0.72f, 0.94f)) {
        val score = evaluateCandidateShot(hole, bx, by, cos(ang), sin(ang), pwr)
        if (score < bestScore) {
          bestScore = score
          bestAngle = ang
          bestPower = pwr
        }
      }
    }

    val diff = settings.cpuDifficulty
    val angleNoise = (rng.nextFloat() * 2f - 1f) * diff.lerp(0.32f, 0.015f)
    val powerNoise = (rng.nextFloat() * 2f - 1f) * diff.lerp(0.26f, 0.025f)
    val finalAngle = bestAngle + angleNoise
    val finalPower = (bestPower + powerNoise).coerceIn(0.14f, 0.98f)
    executePutt(false, cos(finalAngle), sin(finalAngle), finalPower, outEvents)
  }

  private fun evaluateCandidateShot(
    hole: GolfHoleLayout,
    startX: Float,
    startY: Float,
    dx: Float,
    dy: Float,
    power01: Float,
  ): Float {
    val simBall = MutableGolfBall().apply {
      x = startX; y = startY; safeX = startX; safeY = startY
      val spd = MIN_PUTT_SPEED + (MAX_PUTT_SPEED - MIN_PUTT_SPEED) * power01
      vx = dx * spd; vy = dy * spd
    }
    val dummyEvents = ArrayList<GolfSoundEvent>(4)
    val gates = currentGateRects(hole)
    var penalty = 0f
    var steps = 0
    while (steps < 135 && !simBall.holed && hypot(simBall.vx, simBall.vy) > STOP_SPEED) {
      stepBallPhysics(simBall, hole, gates, dummyEvents, FIXED_DT * 2f)
      if (dummyEvents.contains(GolfSoundEvent.WATER_SPLASH)) {
        penalty += 3.5f
        break
      }
      steps++
    }
    if (simBall.holed) return -2.0f + steps * 0.002f
    if (simBall.inSand) penalty += 0.28f
    return hypot(hole.cupX - simBall.x, hole.cupY - simBall.y) + penalty
  }

  fun computeAimPreview(
    dirX: Float,
    dirY: Float,
    power01: Float,
  ): List<Pair<Float, Float>> {
    val mag = hypot(dirX, dirY)
    if (mag < 0.001f || power01 < 0.05f) return emptyList()
    val ball = if (activePlayerIsP1) p1Ball else p2Ball
    val hole = currentLayout()
    val nx = dirX / mag
    val ny = dirY / mag
    val maxRay = 0.24f + power01.coerceIn(0f, 1f) * 0.42f

    var px = ball.x
    var py = ball.y
    var vx = nx
    var vy = ny
    val pts = ArrayList<Pair<Float, Float>>(24)
    pts.add(px to py)

    var traveled = 0f
    val stepLen = 0.022f
    var bounced = false
    while (traveled < maxRay) {
      val nxPos = px + vx * stepLen
      val nyPos = py + vy * stepLen
      var hit = false
      if (nxPos <= MiniGolfCourses.MARGIN + BALL_RADIUS || nxPos >= MiniGolfCourses.WORLD_W - MiniGolfCourses.MARGIN - BALL_RADIUS) {
        vx = -vx; hit = true
      } else if (nyPos <= MiniGolfCourses.MARGIN + BALL_RADIUS || nyPos >= MiniGolfCourses.WORLD_H - MiniGolfCourses.MARGIN - BALL_RADIUS) {
        vy = -vy; hit = true
      } else {
        for (w in hole.walls) {
          if (nxPos >= w.x - BALL_RADIUS && nxPos <= w.x + w.w + BALL_RADIUS &&
            nyPos >= w.y - BALL_RADIUS && nyPos <= w.y + w.h + BALL_RADIUS
          ) {
            if (px < w.x - BALL_RADIUS || px > w.x + w.w + BALL_RADIUS) vx = -vx else vy = -vy
            hit = true
            break
          }
        }
      }
      if (hit) {
        if (bounced) break
        bounced = true
        pts.add(px to py)
      } else {
        px = nxPos
        py = nyPos
        pts.add(px to py)
      }
      traveled += stepLen
    }
    return pts
  }

  private fun scoreCallout(strokes: Int, par: Int): String =
    when {
      strokes == 1 -> "ACE! HOLE IN ONE!"
      strokes <= par - 2 -> "EAGLE!"
      strokes == par - 1 -> "BIRDIE!"
      strokes == par -> "PAR"
      strokes == par + 1 -> "BOGEY"
      else -> "+${strokes - par} OVER PAR"
    }

  private fun buildSnapshot(): MiniGolfSnapshot {
    val hole = currentLayout()
    return MiniGolfSnapshot(
      holeNumber = hole.holeNumber,
      totalHoles = settings.coursePack.holeCount,
      holeName = hole.name,
      par = hole.par,
      layout = hole,
      gateRects = currentGateRects(hole),
      p1Ball = p1Ball.toSnapshot(),
      p2Ball = p2Ball.toSnapshot(),
      p1TotalStrokes = p1TotalStrokes,
      p2TotalStrokes = p2TotalStrokes,
      p1TotalParDiff = p1TotalStrokes - totalParPlayed,
      p2TotalParDiff = p2TotalStrokes - totalParPlayed,
      p1HolesWon = p1HolesWon,
      p2HolesWon = p2HolesWon,
      p1HoleScores = p1HoleScores.toList(),
      p2HoleScores = p2HoleScores.toList(),
      activePlayerIsP1 = activePlayerIsP1,
      ballMoving = ballMoving,
      holeCompletePause = holePauseTimer > 0f,
      holesInOneCount = holesInOneCount,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
      matchEndedTie = matchEndedTie,
    )
  }
}
