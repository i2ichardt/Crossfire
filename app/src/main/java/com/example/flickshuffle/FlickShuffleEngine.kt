package com.example.flickshuffle

import com.example.model.CpuDifficulty
import com.example.model.FlickShuffleSettings
import com.example.model.FlickShuffleVariant
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class ShufflePhase {
  AIMING,
  SLIDING,
  END_SCORING,
  MATCH_OVER,
}

enum class FlickShuffleSoundEvent {
  FLICK,
  PUCK_HIT,
  WALL_BOUNCE,
  GUTTER_DROP,
  END_SCORE,
}

data class ShufflePuck(
  val id: Int,
  val isP1: Boolean,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val zonePoints: Int,
)

data class ShuffleBumpPin(
  val x: Float,
  val y: Float,
  val radius: Float,
  val flash: Float,
)

data class FlickShuffleSnapshot(
  val phase: ShufflePhase = ShufflePhase.AIMING,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val endNumber: Int = 1,
  val p1PucksLeft: Int = 4,
  val p2PucksLeft: Int = 4,
  val activeIsP1: Boolean = true,
  val readyPuckX: Float = 0.5f,
  val readyPuckY: Float = 1.32f,
  val pucks: List<ShufflePuck> = emptyList(),
  val bumpers: List<ShuffleBumpPin> = emptyList(),
  val lastEndP1Gain: Int = 0,
  val lastEndP2Gain: Int = 0,
  val lastEndBullseyesP1: Int = 0,
  val bannerText: String = "",
  val winnerIsP1: Boolean? = null,
)

class FlickShuffleEngine(initialSettings: FlickShuffleSettings = FlickShuffleSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val WORLD_W = 1.0f
    const val WORLD_H = 1.50f
    const val PUCK_RADIUS = 0.044f
    const val HOUSE_X = 0.50f
    const val HOUSE_Y = 0.75f
    const val RING_1 = 0.34f
    const val RING_2 = 0.24f
    const val RING_3 = 0.14f
    const val RING_BULL = 0.062f
    const val PUCKS_PER_END = 4
    const val FRICTION_DRAG = 1.65f
    const val MAX_FLICK_SPEED = 2.45f
    const val MIN_FLICK_SPEED = 0.22f
    const val P1_LAUNCH_Y = 1.32f
    const val P2_LAUNCH_Y = 0.18f
  }

  private data class MutablePuck(
    val id: Int,
    val isP1: Boolean,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
  )

  private data class MutableBumper(
    val x: Float,
    val y: Float,
    val radius: Float,
    var flash: Float = 0f,
  )

  private var settings = initialSettings
  private var phase = ShufflePhase.AIMING
  private var p1Score = 0
  private var p2Score = 0
  private var endNumber = 1
  private var p1PucksLeft = PUCKS_PER_END
  private var p2PucksLeft = PUCKS_PER_END
  private var activeIsP1 = true
  private var firstStarterP1 = true
  private var readyPuckX = 0.50f
  private var nextPuckId = 1
  private var cpuThinkTimer = 0f
  private var endScoringTimer = 0f
  private var lastEndP1Gain = 0
  private var lastEndP2Gain = 0
  private var lastEndBullseyesP1 = 0
  private var bannerText = ""
  private var winnerIsP1: Boolean? = null

  private val activePucks = ArrayList<MutablePuck>(12)
  private val bumpers = ArrayList<MutableBumper>(4)
  private val rng = Random(System.nanoTime())

  var snapshot: FlickShuffleSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: FlickShuffleSettings) {
    val variantChanged = newSettings.variant != settings.variant
    settings = newSettings
    if (variantChanged) {
      setupBumpers()
    }
    publish()
  }

  fun resetMatch(newSettings: FlickShuffleSettings = settings) {
    settings = newSettings
    p1Score = 0
    p2Score = 0
    endNumber = 1
    firstStarterP1 = true
    winnerIsP1 = null
    bannerText = ""
    lastEndP1Gain = 0
    lastEndP2Gain = 0
    lastEndBullseyesP1 = 0
    nextPuckId = 1
    setupBumpers()
    startEnd(starterIsP1 = true)
    publish()
  }

  private fun setupBumpers() {
    bumpers.clear()
    if (settings.variant == FlickShuffleVariant.BUMPER_CARROM) {
      bumpers.add(MutableBumper(0.21f, HOUSE_Y, 0.042f))
      bumpers.add(MutableBumper(0.79f, HOUSE_Y, 0.042f))
    }
  }

  private fun startEnd(starterIsP1: Boolean) {
    activePucks.clear()
    p1PucksLeft = PUCKS_PER_END
    p2PucksLeft = PUCKS_PER_END
    activeIsP1 = starterIsP1
    readyPuckX = 0.50f
    phase = ShufflePhase.AIMING
    cpuThinkTimer = 0.45f
    bannerText = "END $endNumber"
  }

  fun slideReadyPuck(isP1: Boolean, normX: Float) {
    if (phase != ShufflePhase.AIMING || activeIsP1 != isP1) return
    readyPuckX = normX.coerceIn(0.16f, 0.84f)
    publish()
  }

  fun flickReadyPuck(
    isP1: Boolean,
    vx: Float,
    vy: Float,
    events: MutableList<FlickShuffleSoundEvent>,
  ): Boolean {
    if (phase != ShufflePhase.AIMING || activeIsP1 != isP1) return false
    val towardHouse = if (isP1) vy < -0.10f else vy > 0.10f
    if (!towardHouse) return false

    val mag = hypot(vx, vy)
    if (mag < MIN_FLICK_SPEED) return false

    val clampedMag = mag.coerceAtMost(MAX_FLICK_SPEED)
    val scale = clampedMag / mag
    val launchY = if (isP1) P1_LAUNCH_Y else P2_LAUNCH_Y

    activePucks.add(
      MutablePuck(
        id = nextPuckId++,
        isP1 = isP1,
        x = readyPuckX,
        y = launchY,
        vx = vx * scale,
        vy = vy * scale,
      ),
    )
    if (isP1) p1PucksLeft = (p1PucksLeft - 1).coerceAtLeast(0)
    else p2PucksLeft = (p2PucksLeft - 1).coerceAtLeast(0)

    phase = ShufflePhase.SLIDING
    bannerText = ""
    events.add(FlickShuffleSoundEvent.FLICK)
    publish()
    return true
  }

  fun step(dt: Float, events: MutableList<FlickShuffleSoundEvent>): Boolean {
    for (b in bumpers) {
      if (b.flash > 0f) b.flash = (b.flash - dt * 4f).coerceAtLeast(0f)
    }

    when (phase) {
      ShufflePhase.MATCH_OVER -> return true
      ShufflePhase.AIMING -> {
        if (!activeIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
          cpuThinkTimer -= dt
          if (cpuThinkTimer <= 0f) {
            executeCpuFlick(events)
          }
        }
      }
      ShufflePhase.SLIDING -> {
        stepSlidingPhysics(dt, events)
        if (allPucksStopped()) {
          advanceTurnOrEnd(events)
        }
      }
      ShufflePhase.END_SCORING -> {
        endScoringTimer -= dt
        if (endScoringTimer <= 0f) {
          if (p1Score >= settings.targetScore || p2Score >= settings.targetScore) {
            if (p1Score != p2Score) {
              winnerIsP1 = p1Score > p2Score
              phase = ShufflePhase.MATCH_OVER
            } else {
              endNumber++
              firstStarterP1 = !firstStarterP1
              startEnd(firstStarterP1)
            }
          } else {
            endNumber++
            firstStarterP1 = !firstStarterP1
            startEnd(firstStarterP1)
          }
        }
      }
    }

    publish()
    return phase == ShufflePhase.MATCH_OVER
  }

  private fun executeCpuFlick(events: MutableList<FlickShuffleSoundEvent>) {
    // Pick a target: knock an opponent's high-scoring puck or aim near center bullseye
    val p1Targets = activePucks.filter { it.isP1 }.sortedByDescending { zonePointsAt(it.x, it.y) }
    var targetX = HOUSE_X
    var targetY = HOUSE_Y

    val diff = settings.cpuDifficulty
    val aggressiveKnockout = p1Targets.isNotEmpty() && (zonePointsAt(p1Targets.first().x, p1Targets.first().y) >= 3 || rng.nextFloat() < 0.55f)
    if (aggressiveKnockout) {
      val tgt = p1Targets.first()
      targetX = tgt.x
      targetY = tgt.y
    } else {
      targetX = HOUSE_X + (rng.nextFloat() - 0.5f) * 0.08f
      targetY = HOUSE_Y + (rng.nextFloat() - 0.5f) * 0.08f
    }

    readyPuckX = (targetX + (rng.nextFloat() - 0.5f) * 0.14f).coerceIn(0.24f, 0.76f)
    val dx = targetX - readyPuckX
    val dy = targetY - P2_LAUNCH_Y
    val dist = hypot(dx, dy).coerceAtLeast(0.1f)
    // Under exponential friction dv/dt = -k*v, stopping distance = v0 / k.
    // Slightly overshoot on knockout shots.
    val desiredDist = if (aggressiveKnockout) dist + 0.14f else dist
    val baseSpeed = (desiredDist * FRICTION_DRAG).coerceIn(0.75f, MAX_FLICK_SPEED)
    val jitterScale =
      when (diff) {
        CpuDifficulty.ROOKIE -> 0.18f
        CpuDifficulty.CHALLENGER -> 0.08f
        CpuDifficulty.ACE -> 0.025f
      }
    val ang = kotlin.math.atan2(dy, dx) + (rng.nextFloat() - 0.5f) * jitterScale * 2f
    val speed = (baseSpeed * (1f + (rng.nextFloat() - 0.5f) * jitterScale)).coerceIn(0.6f, MAX_FLICK_SPEED)

    flickReadyPuck(isP1 = false, vx = cos(ang) * speed, vy = sin(ang) * speed, events = events)
  }

  private fun stepSlidingPhysics(dt: Float, events: MutableList<FlickShuffleSoundEvent>) {
    val dragFactor = (1f - FRICTION_DRAG * dt).coerceAtLeast(0f)
    val toRemove = ArrayList<MutablePuck>(2)

    val leftBound = if (settings.variant == FlickShuffleVariant.CURLING_HOUSE) 0.08f else 0.055f
    val rightBound = if (settings.variant == FlickShuffleVariant.CURLING_HOUSE) 0.92f else 0.945f
    val topBound = 0.05f
    val bottomBound = WORLD_H - 0.05f

    for (p in activePucks) {
      p.x += p.vx * dt
      p.y += p.vy * dt
      p.vx *= dragFactor
      p.vy *= dragFactor
      if (hypot(p.vx, p.vy) < 0.022f) {
        p.vx = 0f
        p.vy = 0f
      }

      if (settings.variant == FlickShuffleVariant.CURLING_HOUSE) {
        if (p.x < leftBound || p.x > rightBound || p.y < topBound || p.y > bottomBound) {
          toRemove.add(p)
          events.add(FlickShuffleSoundEvent.GUTTER_DROP)
        }
      } else {
        if (p.x - PUCK_RADIUS < leftBound) {
          p.x = leftBound + PUCK_RADIUS
          p.vx = abs(p.vx) * 0.85f
          events.add(FlickShuffleSoundEvent.WALL_BOUNCE)
        } else if (p.x + PUCK_RADIUS > rightBound) {
          p.x = rightBound - PUCK_RADIUS
          p.vx = -abs(p.vx) * 0.85f
          events.add(FlickShuffleSoundEvent.WALL_BOUNCE)
        }
        if (p.y - PUCK_RADIUS < topBound) {
          p.y = topBound + PUCK_RADIUS
          p.vy = abs(p.vy) * 0.85f
          events.add(FlickShuffleSoundEvent.WALL_BOUNCE)
        } else if (p.y + PUCK_RADIUS > bottomBound) {
          p.y = bottomBound - PUCK_RADIUS
          p.vy = -abs(p.vy) * 0.85f
          events.add(FlickShuffleSoundEvent.WALL_BOUNCE)
        }
      }
    }
    if (toRemove.isNotEmpty()) {
      activePucks.removeAll(toRemove.toSet())
    }

    // Bumper pin collisions
    for (p in activePucks) {
      for (b in bumpers) {
        val dx = p.x - b.x
        val dy = p.y - b.y
        val dist = hypot(dx, dy)
        val minDist = PUCK_RADIUS + b.radius
        if (dist < minDist && dist > 1e-4f) {
          val nx = dx / dist
          val ny = dy / dist
          p.x = b.x + nx * minDist
          p.y = b.y + ny * minDist
          val vn = p.vx * nx + p.vy * ny
          if (vn < 0f) {
            p.vx -= 1.92f * vn * nx
            p.vy -= 1.92f * vn * ny
            b.flash = 1f
            events.add(FlickShuffleSoundEvent.WALL_BOUNCE)
          }
        }
      }
    }

    // Puck-to-puck elastic collisions
    val n = activePucks.size
    val minDist = PUCK_RADIUS * 2f
    for (i in 0 until n) {
      val a = activePucks[i]
      for (j in i + 1 until n) {
        val b = activePucks[j]
        val dx = b.x - a.x
        val dy = b.y - a.y
        val dist = hypot(dx, dy)
        if (dist < minDist && dist > 1e-5f) {
          val nx = dx / dist
          val ny = dy / dist
          val overlap = (minDist - dist) * 0.5f
          a.x -= nx * overlap
          a.y -= ny * overlap
          b.x += nx * overlap
          b.y += ny * overlap

          val rvx = b.vx - a.vx
          val rvy = b.vy - a.vy
          val velAlongNormal = rvx * nx + rvy * ny
          if (velAlongNormal < 0f) {
            val restitution = 0.88f
            val jImp = -(1f + restitution) * velAlongNormal * 0.5f
            a.vx -= jImp * nx
            a.vy -= jImp * ny
            b.vx += jImp * nx
            b.vy += jImp * ny
            if (abs(velAlongNormal) > 0.08f) {
              events.add(FlickShuffleSoundEvent.PUCK_HIT)
            }
          }
        }
      }
    }
  }

  private fun allPucksStopped(): Boolean = activePucks.all { it.vx == 0f && it.vy == 0f }

  private fun advanceTurnOrEnd(events: MutableList<FlickShuffleSoundEvent>) {
    if (p1PucksLeft == 0 && p2PucksLeft == 0) {
      var p1Gain = 0
      var p2Gain = 0
      var p1Bulls = 0
      for (p in activePucks) {
        val pts = zonePointsAt(p.x, p.y)
        if (p.isP1) {
          p1Gain += pts
          if (pts == 5) p1Bulls++
        } else {
          p2Gain += pts
        }
      }
      p1Score += p1Gain
      p2Score += p2Gain
      lastEndP1Gain = p1Gain
      lastEndP2Gain = p2Gain
      lastEndBullseyesP1 = p1Bulls
      phase = ShufflePhase.END_SCORING
      endScoringTimer = 1.65f
      bannerText = "END $endNumber: P1 +$p1Gain · ${if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"} +$p2Gain"
      events.add(FlickShuffleSoundEvent.END_SCORE)
      return
    }

    val nextIsP1 =
      when {
        activeIsP1 && p2PucksLeft > 0 -> false
        !activeIsP1 && p1PucksLeft > 0 -> true
        p1PucksLeft > 0 -> true
        else -> false
      }
    activeIsP1 = nextIsP1
    readyPuckX = 0.50f
    phase = ShufflePhase.AIMING
    cpuThinkTimer = 0.45f
  }

  fun zonePointsAt(x: Float, y: Float): Int {
    val d = hypot(x - HOUSE_X, y - HOUSE_Y)
    return when {
      d <= RING_BULL -> 5
      d <= RING_3 -> 3
      d <= RING_2 -> 2
      d <= RING_1 -> 1
      else -> 0
    }
  }

  private fun buildSnapshot(): FlickShuffleSnapshot {
    return FlickShuffleSnapshot(
      phase = phase,
      p1Score = p1Score,
      p2Score = p2Score,
      endNumber = endNumber,
      p1PucksLeft = p1PucksLeft,
      p2PucksLeft = p2PucksLeft,
      activeIsP1 = activeIsP1,
      readyPuckX = readyPuckX,
      readyPuckY = if (activeIsP1) P1_LAUNCH_Y else P2_LAUNCH_Y,
      pucks =
        activePucks.map {
          ShufflePuck(
            id = it.id,
            isP1 = it.isP1,
            x = it.x,
            y = it.y,
            vx = it.vx,
            vy = it.vy,
            zonePoints = zonePointsAt(it.x, it.y),
          )
        },
      bumpers = bumpers.map { ShuffleBumpPin(it.x, it.y, it.radius, it.flash) },
      lastEndP1Gain = lastEndP1Gain,
      lastEndP2Gain = lastEndP2Gain,
      lastEndBullseyesP1 = lastEndBullseyesP1,
      bannerText = bannerText,
      winnerIsP1 = winnerIsP1,
    )
  }

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
