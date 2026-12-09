package com.example.nascar

import com.example.model.NascarFuelMix

data class TrackSample(
  val x: Float,
  val y: Float,
  val tx: Float, // Unit forward tangent (counter-clockwise)
  val ty: Float,
  val nx: Float, // Unit outward normal (-ty, tx)
  val ny: Float,
  val halfWidth: Float,
  val curvature: Float,
)

data class CarState(
  val id: Int, // 1 = P1, 2 = P2 (or AI #2), 3..6 = AI Pack
  val carNumber: String,
  val isHuman: Boolean,
  val isP1: Boolean,
  val isP2: Boolean,
  var s: Float, // Normalized [0, 1) arc-length progress around track
  var d: Float, // Lateral offset: -1 = inside edge, 0 = centerline, +1 = outer wall
  var x: Float = 0f,
  var y: Float = 0f,
  var angleRad: Float = 0f,
  var speed: Float = 0f,
  var lateralVel: Float = 0f,
  var fuel: Float = 100f, // 0..100 %
  var fuelMix: NascarFuelMix = NascarFuelMix.RICH,
  var lap: Int = 1,
  var totalProgress: Float = 0f, // (lap - 1) + s, used for live standings
  var steerInput: Float = 0f, // -1 (left/inside) .. +1 (right/outside)
  var throttleHeld: Boolean = false,
  var brakeHeld: Boolean = false,
  var isDrafting: Boolean = false,
  var inPitLane: Boolean = false,
  var inPitBox: Boolean = false,
  var isRefueling: Boolean = false,
  var pitExitCooldownSec: Float = 0f,
  var pitHoldElapsedSec: Float = 0f,
  var pitStops: Int = 0,
  var currentLapTimeSec: Float = 0f,
  var bestLapTimeSec: Float = 0f,
  var finished: Boolean = false,
  var finishOrder: Int = 0,
  var lowFuelAlerted: Boolean = false,
  var scrapeCooldownSec: Float = 0f,
  var aiTargetLane: Float = 0f,
  var aiSkill: Float = 1f,
  var aiPitTargetFuel: Float = 85f,
)

data class SparkParticle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var life: Float,
  val maxLife: Float,
  val isGold: Boolean = true,
)

data class NascarMetrics(
  val p1Pos: Int = 1,
  val p2Pos: Int = 2,
  val totalCars: Int = 6,
  val p1Lap: Int = 1,
  val p2Lap: Int = 1,
  val p1PitStops: Int = 0,
  val p2PitStops: Int = 0,
  val p1BestLapSec: Float = 0f,
  val p2BestLapSec: Float = 0f,
  val elapsedSec: Float = 0f,
  val leaderLap: Int = 1,
  val winnerId: Int = 0,
)

sealed interface NascarSoundEvent {
  data class LapComplete(val isFinalLap: Boolean) : NascarSoundEvent

  data object PitRefuelTick : NascarSoundEvent

  data object LowFuelBeep : NascarSoundEvent

  data object WallScrape : NascarSoundEvent

  data object CheckeredFlag : NascarSoundEvent
}

data class NascarSnapshot(
  val cars: List<CarState>,
  val sparks: List<SparkParticle>,
  val metrics: NascarMetrics,
  val screenShake: Float,
  val lapBannerText: String?,
  val lapBannerTimerSec: Float,
)
