package com.example.holdsteady

enum class HoldPhase {
  WAITING_FOR_HOLD,
  ARMING,
  ACTIVE_HOLD,
  ROUND_OVER,
}

sealed interface HoldSteadySoundEvent {
  data object PlayerLocked : HoldSteadySoundEvent

  data class Heartbeat(val intensity: Float) : HoldSteadySoundEvent

  data object ReleaseBuzzer : HoldSteadySoundEvent

  data object RoundVictory : HoldSteadySoundEvent
}

data class HoldSteadyMetrics(
  val phase: HoldPhase = HoldPhase.WAITING_FOR_HOLD,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val roundsToWin: Int = 2,
  val currentRound: Int = 1,
  val roundElapsedSec: Float = 0f,
  val longestHoldSec: Float = 0f,
  val armingProgress: Float = 0f,
  val p1Holding: Boolean = false,
  val p2Holding: Boolean = false,
  val p1TouchX: Float = 0.5f, // Normalized within half [0..1]
  val p1TouchY: Float = 0.5f,
  val p2TouchX: Float = 0.5f,
  val p2TouchY: Float = 0.5f,
  val p1PadX: Float = 0.5f, // Drifting target pad center [0..1]
  val p1PadY: Float = 0.5f,
  val p2PadX: Float = 0.5f,
  val p2PadY: Float = 0.5f,
  val padRadius: Float = 0.24f,
  val lastRoundWinnerIsP1: Boolean? = null,
  val lastLoserReason: String? = null,
  val bluffText: String? = null,
)
