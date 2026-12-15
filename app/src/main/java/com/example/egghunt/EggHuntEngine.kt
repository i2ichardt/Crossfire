package com.example.egghunt

import com.example.model.EggHuntSettings
import com.example.model.EggHuntVariant
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class EggProximityLevel(
  val label: String,
  val bars: Int,
) {
  NONE("DONE", 0),
  COLD("COLD", 1),
  COOL("COOL", 2),
  WARM("WARM", 3),
  HOT("HOT!", 4),
  BURNING("RIGHT HERE!", 5),
}

enum class EggPatternKind {
  ZIGZAG,
  POLKA,
  STRIPES,
  GOLDEN_CROWN,
}

enum class EggHuntSoundEvent {
  EGG_REVEALED,
  EGG_COLLECTED,
  GOLDEN_EGG_COLLECTED,
  BOOST_COLLECTED,
  PROXIMITY_HOT,
  OVERTIME_TRIGGERED,
}

data class HiddenEggSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val isGolden: Boolean,
  val pattern: EggPatternKind,
  val colorIndex: Int,
  val revealed: Boolean,
  val revealAnim: Float, // 0..1 pop-in scale
  val collected: Boolean,
)

data class GardenCoverSnapshot(
  val x: Float,
  val y: Float,
  val radius: Float,
  val isFlowerPatch: Boolean,
)

data class CarrotBoostSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val active: Boolean,
)

data class EggPopupSnapshot(
  val x: Float,
  val y: Float,
  val text: String,
  val isP1: Boolean,
  val isGolden: Boolean,
  val alpha: Float,
)

data class EggHunterSnapshot(
  val isP1: Boolean,
  val x: Float,
  val y: Float,
  val facingAngleRad: Float,
  val eggsCollected: Int,
  val score: Int,
  val goldenFound: Int,
  val nearestEggDist: Float,
  val proximity: EggProximityLevel,
  val speedBoostSec: Float,
)

data class EggHuntSnapshot(
  val variant: EggHuntVariant = EggHuntVariant.CLASSIC_HUNT,
  val elapsedSec: Float = 0f,
  val remainingSec: Float = 60f,
  val overtime: Boolean = false,
  val totalEggs: Int = 21,
  val remainingEggs: Int = 21,
  val eggs: List<HiddenEggSnapshot> = emptyList(),
  val covers: List<GardenCoverSnapshot> = emptyList(),
  val boosts: List<CarrotBoostSnapshot> = emptyList(),
  val popups: List<EggPopupSnapshot> = emptyList(),
  val p1: EggHunterSnapshot = emptyHunter(true),
  val p2: EggHunterSnapshot = emptyHunter(false),
  val bannerText: String = "WALK NEAR HIDDEN EGGS TO REVEAL THEM!",
  val winnerIsP1: Boolean? = null,
) {
  companion object {
    private fun emptyHunter(isP1: Boolean) =
      EggHunterSnapshot(
        isP1 = isP1,
        x = 0.5f,
        y = if (isP1) 0.84f else 0.16f,
        facingAngleRad = if (isP1) -PI.toFloat() / 2f else PI.toFloat() / 2f,
        eggsCollected = 0,
        score = 0,
        goldenFound = 0,
        nearestEggDist = 0.5f,
        proximity = EggProximityLevel.COLD,
        speedBoostSec = 0f,
      )
  }
}

private class EggEntity(
  val id: Int,
  val x: Float,
  val y: Float,
  val isGolden: Boolean,
  val pattern: EggPatternKind,
  val colorIndex: Int,
) {
  var revealed: Boolean = false
  var revealAnim: Float = 0f
  var collected: Boolean = false
}

private class BoostEntity(
  val id: Int,
  var x: Float,
  var y: Float,
  var active: Boolean = true,
  var respawnTimer: Float = 0f,
)

private class PopupEntity(
  val x: Float,
  val y: Float,
  val text: String,
  val isP1: Boolean,
  val isGolden: Boolean,
  var timer: Float = 0.95f,
)

private class HunterState(
  val isP1: Boolean,
  var x: Float,
  var y: Float,
  var facingAngleRad: Float,
) {
  var vx: Float = 0f
  var vy: Float = 0f
  var inputX: Float = 0f
  var inputY: Float = 0f
  var eggsCollected: Int = 0
  var score: Int = 0
  var goldenFound: Int = 0
  var nearestEggDist: Float = 1f
  var proximity: EggProximityLevel = EggProximityLevel.COLD
  var prevProximity: EggProximityLevel = EggProximityLevel.COLD
  var speedBoostSec: Float = 0f

  // CPU exploration state (no cheating: searches using proximity heat + revealed sight)
  var cpuWaypointX: Float = 0.5f
  var cpuWaypointY: Float = 0.5f
  var cpuReevalTimer: Float = 0f
  var cpuLastDistSample: Float = 1f
}

class EggHuntEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val ARENA_MIN = 0.06f
    const val ARENA_MAX = 0.94f
    const val HUNTER_RADIUS = 0.036f
    const val BASE_SPEED = 0.36f
    const val BOOST_MULTIPLIER = 1.48f
    const val REVEAL_RADIUS = 0.148f
    const val COLLECT_RADIUS = 0.060f

    const val DIST_BURNING = 0.115f
    const val DIST_HOT = 0.185f
    const val DIST_WARM = 0.285f
    const val DIST_COOL = 0.410f

    fun classifyProximity(dist: Float, hasAnyEggs: Boolean): EggProximityLevel {
      if (!hasAnyEggs) return EggProximityLevel.NONE
      return when {
        dist <= DIST_BURNING -> EggProximityLevel.BURNING
        dist <= DIST_HOT -> EggProximityLevel.HOT
        dist <= DIST_WARM -> EggProximityLevel.WARM
        dist <= DIST_COOL -> EggProximityLevel.COOL
        else -> EggProximityLevel.COLD
      }
    }
  }

  private var settings = EggHuntSettings()
  private var rng = Random(2026L)

  private val eggs = mutableListOf<EggEntity>()
  private val covers = mutableListOf<GardenCoverSnapshot>()
  private val boosts = mutableListOf<BoostEntity>()
  private val popups = mutableListOf<PopupEntity>()

  private var p1 = HunterState(true, 0.5f, 0.85f, -PI.toFloat() / 2f)
  private var p2 = HunterState(false, 0.5f, 0.15f, PI.toFloat() / 2f)

  private var elapsedSec: Float = 0f
  private var remainingSec: Float = 60f
  private var overtime: Boolean = false
  private var bannerText: String = "WALK NEAR HIDDEN EGGS TO REVEAL THEM!"
  private var winnerIsP1: Boolean? = null
  private var nextEggId = 1

  var snapshot: EggHuntSnapshot = EggHuntSnapshot()
    private set

  fun resetMatch(newSettings: EggHuntSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    elapsedSec = 0f
    remainingSec = newSettings.timeLimitSec.toFloat().coerceAtLeast(15f)
    overtime = false
    bannerText = "WALK NEAR HIDDEN EGGS TO REVEAL THEM!"
    winnerIsP1 = null
    nextEggId = 1

    p1 = HunterState(true, 0.5f, 0.85f, -PI.toFloat() / 2f)
    p2 = HunterState(false, 0.5f, 0.15f, PI.toFloat() / 2f)

    buildGardenCovers()
    spawnHiddenEggs(newSettings.eggCount.count, newSettings.variant)
    spawnCarrotBoosts(newSettings.variant)
    popups.clear()

    updateProximityMetrics(p1, null)
    updateProximityMetrics(p2, null)
    pickNextCpuWaypoint(p2)
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: EggHuntSettings) {
    settings = newSettings
  }

  fun setPlayerInput(isP1: Boolean, dx: Float, dy: Float) {
    val h = if (isP1) p1 else p2
    val len = hypot(dx, dy)
    if (len > 1f) {
      h.inputX = dx / len
      h.inputY = dy / len
    } else {
      h.inputX = dx.coerceIn(-1f, 1f)
      h.inputY = dy.coerceIn(-1f, 1f)
    }
  }

  fun step(dt: Float, events: MutableList<EggHuntSoundEvent>? = null): Boolean {
    if (winnerIsP1 != null) return true

    elapsedSec += dt
    if (!overtime) {
      remainingSec = (remainingSec - dt).coerceAtLeast(0f)
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpuInput(p2, dt)
    }

    stepHunterMovement(p1, dt)
    stepHunterMovement(p2, dt)

    // Update boost pickups & respawns
    for (b in boosts) {
      if (!b.active) {
        b.respawnTimer -= dt
        if (b.respawnTimer <= 0f) {
          b.active = true
        }
      } else {
        checkBoostPickup(p1, b, events)
        if (b.active) checkBoostPickup(p2, b, events)
      }
    }

    // Reveal & collect eggs
    var newlyRevealed = false
    for (egg in eggs) {
      if (egg.collected) continue

      val d1 = hypot(p1.x - egg.x, p1.y - egg.y)
      val d2 = hypot(p2.x - egg.x, p2.y - egg.y)

      if (!egg.revealed && (d1 <= REVEAL_RADIUS || d2 <= REVEAL_RADIUS)) {
        egg.revealed = true
        newlyRevealed = true
      }
      if (egg.revealed && egg.revealAnim < 1f) {
        egg.revealAnim = (egg.revealAnim + dt * 5.2f).coerceAtMost(1f)
      }

      // Collection (if both reach on exact same frame, closer hunter gets it)
      val hit1 = d1 <= COLLECT_RADIUS
      val hit2 = d2 <= COLLECT_RADIUS
      if (hit1 || hit2) {
        val toP1 = hit1 && (!hit2 || d1 <= d2)
        collectEgg(if (toP1) p1 else p2, egg, events)
      }
    }

    if (newlyRevealed) {
      events?.add(EggHuntSoundEvent.EGG_REVEALED)
    }

    // Update popups
    val popIt = popups.iterator()
    while (popIt.hasNext()) {
      val p = popIt.next()
      p.timer -= dt
      if (p.timer <= 0f) popIt.remove()
    }

    // Update proximity hot/cold indicators for both players
    updateProximityMetrics(p1, events)
    updateProximityMetrics(p2, null)

    // Check win / time limit / overtime conditions
    val remainingCount = eggs.count { !it.collected }
    if (remainingCount == 0) {
      if (p1.score != p2.score) {
        winnerIsP1 = p1.score > p2.score
        bannerText =
          if (winnerIsP1 == true) "PLAYER 1 WINS THE HUNT!"
          else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU WINS THE HUNT!"
          else "PLAYER 2 WINS THE HUNT!"
        publishSnapshot()
        return true
      } else {
        // Exact tie after all eggs collected: spawn 1 Final Golden Tiebreaker Egg!
        overtime = true
        spawnTiebreakerEgg()
        bannerText = "TIE! GOLDEN TIEBREAKER EGG HIDDEN!"
        events?.add(EggHuntSoundEvent.OVERTIME_TRIGGERED)
        updateProximityMetrics(p1, null)
        updateProximityMetrics(p2, null)
      }
    } else if (!overtime && remainingSec <= 0f) {
      if (p1.score != p2.score) {
        winnerIsP1 = p1.score > p2.score
        bannerText =
          if (winnerIsP1 == true) "TIME UP — PLAYER 1 WINS!"
          else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "TIME UP — CPU WINS!"
          else "TIME UP — PLAYER 2 WINS!"
        publishSnapshot()
        return true
      } else {
        overtime = true
        bannerText = "OVERTIME! NEXT EGG WINS!"
        events?.add(EggHuntSoundEvent.OVERTIME_TRIGGERED)
      }
    }

    publishSnapshot()
    return false
  }

  private fun collectEgg(
    hunter: HunterState,
    egg: EggEntity,
    events: MutableList<EggHuntSoundEvent>?,
  ) {
    egg.collected = true
    egg.revealed = true
    val pts = if (egg.isGolden) 2 else 1
    hunter.eggsCollected += 1
    hunter.score += pts
    if (egg.isGolden) hunter.goldenFound += 1

    popups.add(
      PopupEntity(
        x = egg.x,
        y = egg.y,
        text = if (egg.isGolden) "+2 GOLDEN!" else "+1 EGG!",
        isP1 = hunter.isP1,
        isGolden = egg.isGolden,
      )
    )
    events?.add(if (egg.isGolden) EggHuntSoundEvent.GOLDEN_EGG_COLLECTED else EggHuntSoundEvent.EGG_COLLECTED)
    if (overtime) {
      bannerText = "GOLDEN POINT COLLECTED!"
    }
  }

  private fun checkBoostPickup(
    hunter: HunterState,
    boost: BoostEntity,
    events: MutableList<EggHuntSoundEvent>?,
  ) {
    if (hypot(hunter.x - boost.x, hunter.y - boost.y) <= COLLECT_RADIUS + 0.01f) {
      boost.active = false
      boost.respawnTimer = 8.5f
      hunter.speedBoostSec = 3.5f
      popups.add(PopupEntity(boost.x, boost.y, "SPRINT!", hunter.isP1, isGolden = false))
      events?.add(EggHuntSoundEvent.BOOST_COLLECTED)
    }
  }

  private fun stepHunterMovement(h: HunterState, dt: Float) {
    if (h.speedBoostSec > 0f) {
      h.speedBoostSec = (h.speedBoostSec - dt).coerceAtLeast(0f)
    }
    val speed = BASE_SPEED * (if (h.speedBoostSec > 0f) BOOST_MULTIPLIER else 1f)
    val targetVx = h.inputX * speed
    val targetVy = h.inputY * speed
    val blend = (dt * 16f).coerceIn(0f, 1f)
    h.vx += (targetVx - h.vx) * blend
    h.vy += (targetVy - h.vy) * blend

    h.x = (h.x + h.vx * dt).coerceIn(ARENA_MIN, ARENA_MAX)
    h.y = (h.y + h.vy * dt).coerceAtMost(ARENA_MAX).coerceAtLeast(ARENA_MIN)

    // Smooth deflection around flower beds & bushes so players weave naturally
    for (c in covers) {
      if (c.isFlowerPatch) continue
      val dx = h.x - c.x
      val dy = h.y - c.y
      val dist = hypot(dx, dy)
      val minSep = c.radius * 0.72f + HUNTER_RADIUS
      if (dist < minSep) {
        if (dist > 0.0001f) {
          val push = (minSep - dist)
          h.x = (h.x + (dx / dist) * push).coerceIn(ARENA_MIN, ARENA_MAX)
          h.y = (h.y + (dy / dist) * push).coerceIn(ARENA_MIN, ARENA_MAX)
        } else {
          h.x = (h.x + minSep).coerceIn(ARENA_MIN, ARENA_MAX)
        }
      }
    }

    if (hypot(h.vx, h.vy) > 0.025f) {
      h.facingAngleRad = atan2(h.vy, h.vx)
    }
  }

  private fun updateProximityMetrics(
    h: HunterState,
    events: MutableList<EggHuntSoundEvent>?,
  ) {
    var bestDist = Float.MAX_VALUE
    var anyLeft = false
    for (egg in eggs) {
      if (egg.collected) continue
      anyLeft = true
      val d = hypot(h.x - egg.x, h.y - egg.y)
      if (d < bestDist) bestDist = d
    }
    h.nearestEggDist = if (anyLeft) bestDist else 0f
    h.prevProximity = h.proximity
    h.proximity = classifyProximity(h.nearestEggDist, anyLeft)

    if (events != null &&
      h.isP1 &&
      (h.proximity == EggProximityLevel.HOT || h.proximity == EggProximityLevel.BURNING) &&
      h.prevProximity.bars < h.proximity.bars
    ) {
      events.add(EggHuntSoundEvent.PROXIMITY_HOT)
    }
  }

  private fun stepCpuInput(cpu: HunterState, dt: Float) {
    // Fair AI:
    // 1. If any egg is already REVEALED on screen (within sight range scaled by difficulty), go grab it!
    val sightRange = settings.cpuDifficulty.lerp(0.24f, 0.56f)
    val nearestVisible =
      eggs
        .asSequence()
        .filter { !it.collected && it.revealed }
        .map { it to hypot(it.x - cpu.x, it.y - cpu.y) }
        .filter { it.second <= sightRange }
        .minByOrNull { it.second }
        ?.first

    val speedScale = settings.cpuDifficulty.lerp(0.62f, 0.96f)

    if (nearestVisible != null) {
      val dx = nearestVisible.x - cpu.x
      val dy = nearestVisible.y - cpu.y
      val len = hypot(dx, dy).coerceAtLeast(0.001f)
      cpu.inputX = (dx / len) * speedScale
      cpu.inputY = (dy / len) * speedScale
      return
    }

    // 2. Otherwise use non-cheating "Hot/Cold" patrol searching:
    // Move toward current exploration waypoint; if getting colder or reached waypoint, pick a new angle/spot
    cpu.cpuReevalTimer -= dt
    val distToWaypoint = hypot(cpu.cpuWaypointX - cpu.x, cpu.cpuWaypointY - cpu.y)
    val gettingColder = cpu.nearestEggDist > cpu.cpuLastDistSample + 0.035f
    if (distToWaypoint < 0.055f || cpu.cpuReevalTimer <= 0f || (gettingColder && rng.nextFloat() < settings.cpuDifficulty.lerp(0.25f, 0.78f))) {
      pickNextCpuWaypoint(cpu)
      cpu.cpuLastDistSample = cpu.nearestEggDist
    } else if (cpu.nearestEggDist < cpu.cpuLastDistSample) {
      cpu.cpuLastDistSample = cpu.nearestEggDist
    }

    val dx = cpu.cpuWaypointX - cpu.x
    val dy = cpu.cpuWaypointY - cpu.y
    val len = hypot(dx, dy).coerceAtLeast(0.001f)
    cpu.inputX = (dx / len) * speedScale
    cpu.inputY = (dy / len) * speedScale
  }

  private fun pickNextCpuWaypoint(cpu: HunterState) {
    val stepSpan = when (cpu.proximity) {
      EggProximityLevel.BURNING, EggProximityLevel.HOT -> 0.14f
      EggProximityLevel.WARM -> 0.22f
      else -> 0.34f
    }
    val angle = rng.nextFloat() * (2f * PI.toFloat())
    cpu.cpuWaypointX = (cpu.x + cos(angle) * stepSpan).coerceIn(0.11f, 0.89f)
    cpu.cpuWaypointY = (cpu.y + sin(angle) * stepSpan).coerceIn(0.11f, 0.89f)
    cpu.cpuReevalTimer = settings.cpuDifficulty.lerp(1.45f, 0.65f)
  }

  private fun buildGardenCovers() {
    covers.clear()
    // Symmetric balanced garden bushes (solid low hedges) & decorative flower beds (walkable)
    covers += GardenCoverSnapshot(0.24f, 0.32f, 0.055f, isFlowerPatch = false)
    covers += GardenCoverSnapshot(0.76f, 0.68f, 0.055f, isFlowerPatch = false)
    covers += GardenCoverSnapshot(0.76f, 0.32f, 0.055f, isFlowerPatch = false)
    covers += GardenCoverSnapshot(0.24f, 0.68f, 0.055f, isFlowerPatch = false)
    covers += GardenCoverSnapshot(0.50f, 0.50f, 0.062f, isFlowerPatch = true)
    covers += GardenCoverSnapshot(0.18f, 0.50f, 0.052f, isFlowerPatch = true)
    covers += GardenCoverSnapshot(0.82f, 0.50f, 0.052f, isFlowerPatch = true)
  }

  private fun spawnHiddenEggs(totalCount: Int, variant: EggHuntVariant) {
    eggs.clear()
    val goldenCount = if (variant == EggHuntVariant.GOLDEN_BLITZ) maxOf(3, totalCount / 5) else 0
    val patterns = listOf(EggPatternKind.ZIGZAG, EggPatternKind.POLKA, EggPatternKind.STRIPES)

    var placed = 0
    var attempts = 0
    while (placed < totalCount && attempts < 2000) {
      attempts++
      val ex = 0.10f + rng.nextFloat() * 0.80f
      val ey = 0.10f + rng.nextFloat() * 0.80f

      // Keep away from immediate starting spawns so first step isn't an instant freebie
      if (hypot(ex - p1.x, ey - p1.y) < 0.17f) continue
      if (hypot(ex - p2.x, ey - p2.y) < 0.17f) continue

      // Keep out of solid hedge centers
      val insideSolid = covers.any { !it.isFlowerPatch && hypot(ex - it.x, ey - it.y) < it.radius * 0.88f }
      if (insideSolid) continue

      // Spread eggs out cleanly
      val tooCloseToOther = eggs.any { hypot(ex - it.x, ey - it.y) < 0.095f }
      if (tooCloseToOther && attempts < 1400) continue

      val isGolden = placed < goldenCount
      eggs +=
        EggEntity(
          id = nextEggId++,
          x = ex,
          y = ey,
          isGolden = isGolden,
          pattern = if (isGolden) EggPatternKind.GOLDEN_CROWN else patterns[placed % patterns.size],
          colorIndex = placed % 5,
        )
      placed++
    }
  }

  private fun spawnTiebreakerEgg() {
    eggs +=
      EggEntity(
        id = nextEggId++,
        x = 0.50f + (rng.nextFloat() - 0.5f) * 0.36f,
        y = 0.50f + (rng.nextFloat() - 0.5f) * 0.24f,
        isGolden = true,
        pattern = EggPatternKind.GOLDEN_CROWN,
        colorIndex = 0,
      )
  }

  private fun spawnCarrotBoosts(variant: EggHuntVariant) {
    boosts.clear()
    if (variant == EggHuntVariant.GOLDEN_BLITZ) {
      boosts += BoostEntity(1, 0.16f, 0.50f, active = true)
      boosts += BoostEntity(2, 0.84f, 0.50f, active = true)
    }
  }

  private fun publishSnapshot() {
    snapshot =
      EggHuntSnapshot(
        variant = settings.variant,
        elapsedSec = elapsedSec,
        remainingSec = remainingSec,
        overtime = overtime,
        totalEggs = eggs.size,
        remainingEggs = eggs.count { !it.collected },
        eggs =
          eggs.map {
            HiddenEggSnapshot(
              id = it.id,
              x = it.x,
              y = it.y,
              isGolden = it.isGolden,
              pattern = it.pattern,
              colorIndex = it.colorIndex,
              revealed = it.revealed,
              revealAnim = it.revealAnim,
              collected = it.collected,
            )
          },
        covers = covers.toList(),
        boosts = boosts.map { CarrotBoostSnapshot(it.id, it.x, it.y, it.active) },
        popups = popups.map { EggPopupSnapshot(it.x, it.y, it.text, it.isP1, it.isGolden, (it.timer / 0.95f).coerceIn(0f, 1f)) },
        p1 = toHunterSnapshot(p1),
        p2 = toHunterSnapshot(p2),
        bannerText = bannerText,
        winnerIsP1 = winnerIsP1,
      )
  }

  private fun toHunterSnapshot(h: HunterState): EggHunterSnapshot {
    return EggHunterSnapshot(
      isP1 = h.isP1,
      x = h.x,
      y = h.y,
      facingAngleRad = h.facingAngleRad,
      eggsCollected = h.eggsCollected,
      score = h.score,
      goldenFound = h.goldenFound,
      nearestEggDist = h.nearestEggDist,
      proximity = h.proximity,
      speedBoostSec = h.speedBoostSec,
    )
  }
}
