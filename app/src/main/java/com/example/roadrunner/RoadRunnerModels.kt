package com.example.roadrunner

enum class RoadPhase {
  WAITING_FOR_START,
  ARMING,
  RACING,
  ROUND_OVER,
}

enum class RoadObstacleKind {
  CONE,
  BARRIER,
  SPIKE,
}

data class RoadObstacle(
  val id: Int,
  val s: Float,
  val laneOffsetRatio: Float,
  val kind: RoadObstacleKind,
  val radius: Float,
)

data class RoadObstacleRender(
  val id: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  val kind: RoadObstacleKind,
)

sealed interface RoadRunnerSoundEvent {
  data object SpotLocked : RoadRunnerSoundEvent

  data object StartHorn : RoadRunnerSoundEvent

  data object PassedObstacle : RoadRunnerSoundEvent

  data object Crashed : RoadRunnerSoundEvent
}

data class RoadRunnerSnapshot(
  val phase: RoadPhase = RoadPhase.WAITING_FOR_START,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val roundsToWin: Int = 2,
  val currentRound: Int = 1,
  val armingProgress: Float = 0f,
  val roundElapsedSec: Float = 0f,
  val bestSurvivalSec: Float = 0f,
  val currentSpeed: Float = 0.44f,
  val roadDistance: Float = 0f,
  val roadHalfWidth: Float = 0.185f,
  val p1Holding: Boolean = false,
  val p2Holding: Boolean = false,
  val p1OnStartSpot: Boolean = false,
  val p2OnStartSpot: Boolean = false,
  val p1X: Float = 0.5f,
  val p1Y: Float = 0.72f,
  val p2X: Float = 0.5f,
  val p2Y: Float = 0.72f,
  val p1CenterPath: List<Pair<Float, Float>> = emptyList(),
  val obstacles: List<RoadObstacleRender> = emptyList(),
  val lastRoundWinnerIsP1: Boolean? = null,
  val lastCrashReason: String? = null,
  val crashX: Float = 0.5f,
  val crashY: Float = 0.72f,
  val crashFlashAlpha: Float = 0f,
)
