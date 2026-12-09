package com.example.robotboxing

enum class PunchHand {
  LEFT,
  RIGHT,
}

enum class BoxingRoundPhase {
  FIGHTING,
  KNOCKOUT_CELEBRATION,
}

data class RobotSpark(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val life: Float,
  val maxLife: Float,
  val isGold: Boolean,
)

data class BotSnapshot(
  val xOffset: Float = 0f, // -0.28..+0.28 relative to center
  val chinHp: Float = 100f,
  val maxChinHp: Float = 100f,
  val guardMeter: Float = 1f,
  val isGuarding: Boolean = false,
  val leftPunchExtend: Float = 0f, // 0..1
  val rightPunchExtend: Float = 0f, // 0..1
  val headTilt: Float = 0f, // -1..+1
  val springStretch: Float = 0f, // 0..1+ (pops > 1 on KO)
  val headPopped: Boolean = false,
  val headPopFlight: Float = 0f, // 0..1 animated pop height
  val isVulnerable: Boolean = false,
)

sealed interface RobotSoundEvent {
  data object PunchWhoosh : RobotSoundEvent

  data object BlockClang : RobotSoundEvent

  data class ChinHit(val heavy: Boolean) : RobotSoundEvent

  data object HeadPop : RobotSoundEvent
}

data class RobotBoxingSnapshot(
  val phase: BoxingRoundPhase = BoxingRoundPhase.FIGHTING,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val kosToWin: Int = 2,
  val currentRound: Int = 1,
  val roundElapsedSec: Float = 0f,
  val p1Bot: BotSnapshot = BotSnapshot(),
  val p2Bot: BotSnapshot = BotSnapshot(),
  val sparks: List<RobotSpark> = emptyList(),
  val ringShake: Float = 0f,
  val bannerText: String? = null,
  val lastKoWinnerIsP1: Boolean? = null,
  val p1LandedPunches: Int = 0,
  val p1ThrownPunches: Int = 0,
)
