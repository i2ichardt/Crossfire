package com.example.engine

import com.example.model.PuckShape

enum class BearingState {
  ON_COURT,
  IN_GUTTER,
}

data class BallBearing(
  val id: Int,
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  val ownerIsP1: Boolean,
  var state: BearingState = BearingState.ON_COURT,
  var gutterSide: Int = 0, // -1 = left, +1 = right
  var muzzleGraceSec: Float = 0.16f,
  var trailX: Float = x,
  var trailY: Float = y,
)

data class Puck(
  val id: Int,
  val shape: PuckShape,
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  val radius: Float,
  val mass: Float,
  var angleRad: Float = 0f,
  var angularVelocity: Float = 0f,
  var lastHitByP1: Boolean? = null,
)

sealed interface Obstacle {
  val id: Int
  val flashTimer: Float

  data class Circle(
    override val id: Int,
    val x: Float,
    val y: Float,
    val radius: Float,
    val isBumper: Boolean = false,
    override var flashTimer: Float = 0f,
  ) : Obstacle

  data class Capsule(
    override val id: Int,
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val radius: Float,
    override var flashTimer: Float = 0f,
  ) : Obstacle
}

data class SparkParticle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var life: Float,
  val maxLife: Float,
  val isP1Color: Boolean,
  val isHotGold: Boolean = false,
)

data class ShockRing(
  var x: Float,
  var y: Float,
  var radius: Float,
  val maxRadius: Float,
  var life: Float,
  val maxLife: Float,
  val colorType: Int, // 0 = P1, 1 = P2, 2 = bumper/gold
)

data class GoalCelebrationState(
  val active: Boolean = false,
  val scoredByP1: Boolean = true,
  val remainingSec: Float = 0f,
  val goalX: Float = 0.5f,
  val goalY: Float = 0.105f,
)

data class TurretState(
  val angleDeg: Float = 0f, // -68f..+68f from player's own perspective
  val targetAngleDeg: Float = 0f,
  val cooldownRemainingSec: Float = 0f,
  val recoilProgress: Float = 0f, // 1f immediately on fire -> decays to 0f
  val ammoCount: Int = 20,
)

sealed interface PhysicsSoundEvent {
  data class ShotFired(val isP1: Boolean) : PhysicsSoundEvent

  data class BearingClack(val intensity: Float) : PhysicsSoundEvent

  data class PuckClang(val isStar: Boolean, val intensity: Float, val isP1Hit: Boolean?) :
    PhysicsSoundEvent

  data class BumperKick(val intensity: Float) : PhysicsSoundEvent

  data class GutterReload(val isP1: Boolean) : PhysicsSoundEvent

  data class GoalScored(val byP1: Boolean) : PhysicsSoundEvent
}

data class MatchMetrics(
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val p1ShotsFired: Int = 0,
  val p2ShotsFired: Int = 0,
  val p1PuckHits: Int = 0,
  val p2PuckHits: Int = 0,
  val currentRallyHits: Int = 0,
  val longestRallyHits: Int = 0,
  val elapsedMatchSec: Float = 0f,
)

data class ArenaSnapshot(
  val p1Turret: TurretState = TurretState(),
  val p2Turret: TurretState = TurretState(),
  val bearings: List<BallBearing> = emptyList(),
  val pucks: List<Puck> = emptyList(),
  val obstacles: List<Obstacle> = emptyList(),
  val sparks: List<SparkParticle> = emptyList(),
  val shockRings: List<ShockRing> = emptyList(),
  val goalCelebration: GoalCelebrationState = GoalCelebrationState(),
  val metrics: MatchMetrics = MatchMetrics(),
  val screenShake: Float = 0f,
  val cpuStatusLabel: String = "TRACKING",
)
