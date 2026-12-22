package com.example.pong

enum class PongPowerUpType(
  val shortTag: String,
  val displayName: String,
) {
  WIDE_PADDLE("WIDE", "Wide Paddle"),
  HYPER_BALL("HYPER", "Hyper Smash"),
  MULTI_BALL("2X", "Multi-Ball"),
  GOAL_SHIELD("SHLD", "Goal Shield"),
}

data class PongTrailPoint(
  val x: Float,
  val y: Float,
)

data class PongBallSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float,
  val speedRatio: Float, // 0f = base speed, 1f = blazing max speed
  val spin: Float,
  val lastHitByP1: Boolean?,
  val trail: List<PongTrailPoint>,
)

data class PongPowerUpSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  val type: PongPowerUpType,
  val pulsePhase: Float,
)

data class PongSparkSnapshot(
  val x: Float,
  val y: Float,
  val lifeFrac: Float,
  val radius: Float,
  val colorTag: Int, // 0 = white/ball, 1 = p1, 2 = p2, 3 = gold
)

data class PongRingSnapshot(
  val x: Float,
  val y: Float,
  val progress: Float, // 0..1
  val colorTag: Int,
)

data class PongWallTargetSnapshot(
  val x: Float,
  val halfWidth: Float,
  val hitFlash: Float,
)

sealed interface PongSoundEvent {
  data class PaddleHit(val isP1: Boolean, val intensity: Float) : PongSoundEvent

  data class WallBounce(val intensity: Float) : PongSoundEvent

  data class PointScored(val byP1: Boolean) : PongSoundEvent

  data object PowerUpPickup : PongSoundEvent

  data object ShieldBlock : PongSoundEvent

  data object BonusTargetHit : PongSoundEvent
}

data class PongSnapshot(
  val p1X: Float = 0.5f,
  val p2X: Float = 0.5f,
  val p1HalfWidth: Float = 0.135f,
  val p2HalfWidth: Float = 0.135f,
  val p1HitFlash: Float = 0f,
  val p2HitFlash: Float = 0f,
  val p1ShieldCharges: Int = 0,
  val p2ShieldCharges: Int = 0,
  val p1WideSec: Float = 0f,
  val p2WideSec: Float = 0f,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val rallyCount: Int = 0,
  val bestRallyInMatch: Int = 0,
  val soloPoints: Int = 0,
  val soloLives: Int = 3,
  val servePauseSec: Float = 0f,
  val serveForP1: Boolean = true,
  val shakeAmount: Float = 0f,
  val goalBannerText: String = "",
  val goalBannerSec: Float = 0f,
  val goalBannerByP1: Boolean = true,
  val balls: List<PongBallSnapshot> = emptyList(),
  val powerUps: List<PongPowerUpSnapshot> = emptyList(),
  val sparks: List<PongSparkSnapshot> = emptyList(),
  val rings: List<PongRingSnapshot> = emptyList(),
  val soloWallTarget: PongWallTargetSnapshot? = null,
  val elapsedSec: Float = 0f,
  val winnerIsP1: Boolean? = null,
)
