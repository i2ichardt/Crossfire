package com.example.basedefense

enum class EnemyType(
  val radius: Float,
  val baseSpeed: Float,
  val hp: Int,
  val damage: Int,
) {
  SCOUT(radius = 0.036f, baseSpeed = 0.21f, hp = 1, damage = 1),
  RUSHER(radius = 0.033f, baseSpeed = 0.26f, hp = 1, damage = 1),
  BRUISER(radius = 0.048f, baseSpeed = 0.145f, hp = 2, damage = 2),
}

data class BaseEnemy(
  val id: Int,
  val type: EnemyType,
  val targetIsP1: Boolean, // true = marches down toward P1 bottom base; false = up toward P2 top base
  var x: Float,
  var y: Float,
  val baseX: Float,
  var hp: Int,
  val maxHp: Int,
  val speed: Float,
  val radius: Float,
  val damage: Int,
  var ageSec: Float = 0f,
  var hitFlashSec: Float = 0f,
  val weavePhase: Float = 0f,
)

data class DefenseBarrier(
  val left: Float,
  val top: Float,
  val right: Float,
  val bottom: Float,
)

data class DefensePylon(
  val x: Float,
  val y: Float,
  val radius: Float,
)

data class TapZapEffect(
  val fromX: Float,
  val fromY: Float,
  val toX: Float,
  val toY: Float,
  val isP1: Boolean,
  val hitEnemy: Boolean,
  var life: Float,
  val maxLife: Float = 0.20f,
)

data class DefenseSpark(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var life: Float,
  val maxLife: Float,
  val isP1Color: Boolean,
  val isRiftColor: Boolean = false,
)

data class BaseDefenseMetrics(
  val p1Hp: Int = 10,
  val p2Hp: Int = 10,
  val maxHp: Int = 10,
  val p1Kills: Int = 0,
  val p2Kills: Int = 0,
  val waveLevel: Int = 1,
  val elapsedSec: Float = 0f,
  val p1HitFlashSec: Float = 0f,
  val p2HitFlashSec: Float = 0f,
)

sealed interface BaseDefenseSoundEvent {
  data object EnemyKilled : BaseDefenseSoundEvent

  data object ArmorHit : BaseDefenseSoundEvent

  data object BaseHit : BaseDefenseSoundEvent

  data object WaveUp : BaseDefenseSoundEvent
}

data class BaseDefenseSnapshot(
  val enemies: List<BaseEnemy>,
  val barriers: List<DefenseBarrier>,
  val pylons: List<DefensePylon>,
  val zaps: List<TapZapEffect>,
  val sparks: List<DefenseSpark>,
  val metrics: BaseDefenseMetrics,
  val screenShake: Float,
  val waveBannerText: String?,
  val waveBannerTimerSec: Float,
)
