package com.example.engine

import com.example.model.CpuDifficulty
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

class CpuAiController {
  private var decisionTimerSec = 0f
  private var currentJitterRad = 0f
  private var burstCooldownSec = 0f
  var statusLabel: String = "TRACKING"
    private set

  fun reset() {
    decisionTimerSec = 0f
    currentJitterRad = 0f
    burstCooldownSec = 0f
    statusLabel = "TRACKING"
  }

  fun update(
    engine: PhysicsEngine,
    difficulty: CpuDifficulty,
    dt: Float,
    events: MutableList<PhysicsSoundEvent>,
  ) {
    if (engine.goalCelebration.active || engine.pucks.isEmpty()) {
      engine.p2FireHeld = false
      statusLabel = "HOLD"
      return
    }

    decisionTimerSec -= dt
    burstCooldownSec = max(0f, burstCooldownSec - dt)

    val cpuAmmo = engine.p2Turret.ammoCount
    if (cpuAmmo <= 0) {
      engine.p2FireHeld = false
      statusLabel = "RELOADING"
      return
    }

    // Evaluate highest-priority puck: urgent defense if near CPU goal (y < 0.56f), else center attack
    val targetPuck =
      engine.pucks.minByOrNull { puck ->
        val dangerWeight = if (puck.y < 0.56f) puck.y * 0.45f else puck.y
        val centerBonus = abs(puck.x - ArenaGeometry.CENTER_X) * 0.25f
        dangerWeight + centerBonus
      } ?: return

    val urgentDefense = targetPuck.y < 0.52f || (targetPuck.vy < -0.25f && targetPuck.y < 0.78f)
    statusLabel =
      when {
        urgentDefense -> "INTERCEPT"
        cpuAmmo <= 3 -> "CONSERVE"
        else -> "ATTACK"
      }

    val turretX = ArenaGeometry.CENTER_X
    val turretY = ArenaGeometry.P2_TURRET_Y

    // Lead moving puck based on bearing travel time
    val dist = hypot(targetPuck.x - turretX, targetPuck.y - turretY)
    val travelTime = (dist / ArenaGeometry.BEARING_SPEED) * difficulty.leadFactor
    var aimPointX = (targetPuck.x + targetPuck.vx * travelTime).coerceIn(0.10f, 0.90f)
    var aimPointY = (targetPuck.y + targetPuck.vy * travelTime).coerceIn(0.18f, 1.30f)

    // Aim slightly toward the side of the puck that pushes it toward P1's goal (bottom)
    val desiredPushX = (ArenaGeometry.CENTER_X - aimPointX) * 0.14f
    aimPointX = (aimPointX - desiredPushX * 0.5f).coerceIn(0.09f, 0.91f)

    var desiredAngleDeg = vectorToP2AngleDeg(aimPointX - turretX, aimPointY - turretY)

    // On Challenger and Ace, check if circular mid-court obstacles block line of fire
    if (difficulty.obstacleAvoidance) {
      val deflected =
        findUnblockedAngleIfBlocked(
          turretX = turretX,
          turretY = turretY,
          targetX = aimPointX,
          targetY = aimPointY,
          baseAngleDeg = desiredAngleDeg,
          obstacles = engine.obstacles,
        )
      if (deflected != null) {
        desiredAngleDeg = deflected
        statusLabel = "BANKING"
      }
    }

    if (decisionTimerSec <= 0f) {
      decisionTimerSec = difficulty.reactionIntervalSec
      currentJitterRad = (Random.nextFloat() * 2f - 1f) * difficulty.aimJitterRad
    }

    val finalAngleDeg =
      (desiredAngleDeg + currentJitterRad * (180f / PI.toFloat())).coerceIn(
        -ArenaGeometry.MAX_AIM_ANGLE_DEG,
        ArenaGeometry.MAX_AIM_ANGLE_DEG,
      )
    engine.setP2TargetAngle(finalAngleDeg)

    // Ammo discipline & cadence
    val aligned = abs(engine.p2Turret.angleDeg - finalAngleDeg) < if (urgentDefense) 14f else 8f
    val minAmmoToFire =
      when {
        urgentDefense -> 1
        difficulty == CpuDifficulty.ROOKIE -> 4
        difficulty == CpuDifficulty.CHALLENGER -> 3
        else -> 2
      }

    if (aligned && cpuAmmo >= minAmmoToFire && burstCooldownSec <= 0f) {
      if (engine.tryFire(isP1 = false, events = events)) {
        val jitterDelay =
          when (difficulty) {
            CpuDifficulty.ROOKIE -> 0.12f + Random.nextFloat() * 0.18f
            CpuDifficulty.CHALLENGER -> 0.04f + Random.nextFloat() * 0.08f
            CpuDifficulty.ACE -> if (urgentDefense) 0f else 0.02f
          }
        burstCooldownSec = max(difficulty.minFireIntervalSec, ArenaGeometry.FIRE_COOLDOWN_SEC + jitterDelay)
      }
    }
    engine.p2FireHeld = false
  }

  private fun vectorToP2AngleDeg(dx: Float, dy: Float): Float {
    // P2 world direction: dx = -sin(rad), dy = cos(rad)
    val rad = atan2(-dx, max(0.05f, dy))
    return (rad * (180f / PI.toFloat())).coerceIn(
      -ArenaGeometry.MAX_AIM_ANGLE_DEG,
      ArenaGeometry.MAX_AIM_ANGLE_DEG,
    )
  }

  private fun findUnblockedAngleIfBlocked(
    turretX: Float,
    turretY: Float,
    targetX: Float,
    targetY: Float,
    baseAngleDeg: Float,
    obstacles: List<Obstacle>,
  ): Float? {
    val baseRad = baseAngleDeg * (PI.toFloat() / 180f)
    val dirX = -sin(baseRad)
    val dirY = cos(baseRad)
    val targetDist = hypot(targetX - turretX, targetY - turretY)

    if (!isRayBlocked(turretX, turretY, dirX, dirY, targetDist, obstacles)) {
      return null
    }

    // Try deflecting outward around obstacle in 6-degree increments, or banking off side rail
    for (step in 1..8) {
      val offsetDeg = step * 6.5f
      val leftCandidate = (baseAngleDeg - offsetDeg).coerceIn(-66f, 66f)
      val rightCandidate = (baseAngleDeg + offsetDeg).coerceIn(-66f, 66f)

      val lRad = leftCandidate * (PI.toFloat() / 180f)
      if (!isRayBlocked(turretX, turretY, -sin(lRad), cos(lRad), targetDist * 0.9f, obstacles)) {
        return leftCandidate
      }
      val rRad = rightCandidate * (PI.toFloat() / 180f)
      if (!isRayBlocked(turretX, turretY, -sin(rRad), cos(rRad), targetDist * 0.9f, obstacles)) {
        return rightCandidate
      }
    }
    return null
  }

  private fun isRayBlocked(
    ox: Float,
    oy: Float,
    dx: Float,
    dy: Float,
    maxDist: Float,
    obstacles: List<Obstacle>,
  ): Boolean {
    val clearance = ArenaGeometry.BEARING_RADIUS + 0.012f
    for (obs in obstacles) {
      if (obs is Obstacle.Circle) {
        val toObsX = obs.x - ox
        val toObsY = obs.y - oy
        val proj = toObsX * dx + toObsY * dy
        if (proj > 0.05f && proj < maxDist) {
          val perpDist = abs(toObsX * (-dy) + toObsY * dx)
          if (perpDist < obs.radius + clearance) return true
        }
      }
    }
    return false
  }
}
