package com.example.combat

data class WallRect(
  val left: Float,
  val top: Float,
  val right: Float,
  val bottom: Float,
)

data class TankState(
  val isP1: Boolean,
  var x: Float,
  var y: Float,
  var angleRad: Float,
  var stickX: Float = 0f,
  var stickY: Float = 0f,
  var stickMag: Float = 0f,
  var cooldownSec: Float = 0f,
  var recoil: Float = 0f,
  var hitSpinSec: Float = 0f,
  var revealTimerSec: Float = 1.0f, // Used in Invisible Tanks mode
)

data class TankShell(
  val id: Int,
  val ownerIsP1: Boolean,
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var bouncesRemaining: Int,
  var lifeSec: Float = 4.0f,
)

data class PixelParticle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var life: Float,
  val maxLife: Float,
  val isP1Color: Boolean,
  val isWallColor: Boolean = false,
)

data class CombatMetrics(
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val p1ShotsFired: Int = 0,
  val p2ShotsFired: Int = 0,
  val p1DirectHits: Int = 0,
  val p2DirectHits: Int = 0,
  val p1RicochetKills: Int = 0,
  val p2RicochetKills: Int = 0,
  val elapsedSec: Float = 0f,
)

sealed interface CombatSoundEvent {
  data object TankFire : CombatSoundEvent

  data object ShellRicochet : CombatSoundEvent

  data object TankExplosion : CombatSoundEvent
}

data class CombatSnapshot(
  val p1Tank: TankState,
  val p2Tank: TankState,
  val shells: List<TankShell>,
  val walls: List<WallRect>,
  val particles: List<PixelParticle>,
  val metrics: CombatMetrics,
  val screenShake: Float,
  val roundFlashSec: Float,
  val lastScorerIsP1: Boolean?,
  val cpuStatusLabel: String = "PATROL",
)
