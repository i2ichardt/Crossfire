package com.example.slingpuck

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.SlingPuckSettings
import com.example.model.SlingPuckVariant
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class SlingPuckSoundEvent {
  STRETCH,
  SLING_RELEASE,
  PUCK_CLACK,
  GATE_PASS,
  ROUND_WIN,
}

data class SlingPuckItem(
  val id: Int,
  val x: Float,
  val y: Float,
  val isGrabbedByP1: Boolean,
  val isGrabbedByP2: Boolean,
)

data class SlingPuckSnapshot(
  val p1Rounds: Int = 0,
  val p2Rounds: Int = 0,
  val targetRounds: Int = 3,
  val p1RemainingCount: Int = 5,
  val p2RemainingCount: Int = 5,
  val p1GrabbedPos: Pair<Float, Float>? = null,
  val p2GrabbedPos: Pair<Float, Float>? = null,
  val pucks: List<SlingPuckItem> = emptyList(),
  val roundBanner: String = "",
  val winnerIsP1: Boolean? = null,
)

class SlingPuckEngine(initialSettings: SlingPuckSettings = SlingPuckSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val WORLD_W = 1.0f
    const val WORLD_H = 1.54f
    const val BOARD_LEFT = 0.05f
    const val BOARD_RIGHT = 0.95f
    const val BOARD_TOP = 0.05f
    const val BOARD_BOTTOM = 1.49f
    const val MID_Y = 0.77f
    const val WALL_HALF_H = 0.022f
    const val PUCK_RADIUS = 0.042f
    const val P1_BAND_Y = 1.32f
    const val P2_BAND_Y = 0.22f
    const val BAND_ANCHOR_LEFT = 0.06f
    const val BAND_ANCHOR_RIGHT = 0.94f
    const val FRICTION = 1.15f
    const val SLING_LAUNCH_GAIN = 22.0f
    const val MAX_LAUNCH_SPEED = 3.25f
  }

  private class MutablePuck(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var grabbedByP1: Boolean = false,
    var grabbedByP2: Boolean = false,
  )

  private var settings = initialSettings
  private val pucks = ArrayList<MutablePuck>(14)
  private var p1Rounds = 0
  private var p2Rounds = 0
  private var roundResetTimer = 0f
  private var roundBanner = ""
  private var winnerIsP1: Boolean? = null

  private var cpuPullTimer = 0f
  private var cpuAimTargetX = 0.50f
  private var cpuHoldingPuckId: Int? = null
  private var cpuWaitTimer = 0.55f
  private val rng = Random(System.nanoTime())

  var snapshot: SlingPuckSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: SlingPuckSettings) {
    val countChanged = newSettings.pucksPerSide != settings.pucksPerSide
    settings = newSettings
    if (countChanged) {
      setupRoundPucks()
    }
    publish()
  }

  fun resetMatch(newSettings: SlingPuckSettings = settings) {
    settings = newSettings
    p1Rounds = 0
    p2Rounds = 0
    roundResetTimer = 0f
    roundBanner = ""
    winnerIsP1 = null
    cpuHoldingPuckId = null
    cpuWaitTimer = 0.65f
    setupRoundPucks()
    publish()
  }

  private fun setupRoundPucks() {
    pucks.clear()
    cpuHoldingPuckId = null
    val count = settings.pucksPerSide.coerceIn(3, 6)
    var id = 1
    // Place P1 pucks cleanly on bottom half
    for (i in 0 until count) {
      val frac = (i + 1f) / (count + 1f)
      val x = 0.14f + frac * 0.72f
      val y = 1.03f + (i % 2) * 0.12f
      pucks.add(MutablePuck(id++, x, y))
    }
    // Place P2 pucks cleanly on top half
    for (i in 0 until count) {
      val frac = (i + 1f) / (count + 1f)
      val x = 0.14f + frac * 0.72f
      val y = 0.51f - (i % 2) * 0.12f
      pucks.add(MutablePuck(id++, x, y))
    }
  }

  fun grabPuck(isP1: Boolean, wx: Float, wy: Float, events: MutableList<SlingPuckSoundEvent>): Int? {
    if (winnerIsP1 != null || roundResetTimer > 0f) return null
    val validHalf = if (isP1) wy > MID_Y + WALL_HALF_H else wy < MID_Y - WALL_HALF_H
    if (!validHalf) return null

    val candidate =
      pucks
        .filter { p ->
          !p.grabbedByP1 &&
            !p.grabbedByP2 &&
            (if (isP1) p.y > MID_Y else p.y < MID_Y)
        }
        .filter { p -> hypot(p.x - wx, p.y - wy) <= 0.16f }
        .minByOrNull { p -> hypot(p.x - wx, p.y - wy) }
        ?: return null

    if (isP1) candidate.grabbedByP1 = true else candidate.grabbedByP2 = true
    candidate.vx = 0f
    candidate.vy = 0f
    events.add(SlingPuckSoundEvent.STRETCH)
    dragGrabbedPuck(isP1, candidate.id, wx, wy)
    return candidate.id
  }

  fun dragGrabbedPuck(isP1: Boolean, puckId: Int, wx: Float, wy: Float) {
    val p = pucks.firstOrNull { it.id == puckId } ?: return
    if (isP1 && !p.grabbedByP1) return
    if (!isP1 && !p.grabbedByP2) return

    p.x = wx.coerceIn(BOARD_LEFT + PUCK_RADIUS, BOARD_RIGHT - PUCK_RADIUS)
    p.y =
      if (isP1) {
        wy.coerceIn(MID_Y + WALL_HALF_H + PUCK_RADIUS * 1.2f, BOARD_BOTTOM - PUCK_RADIUS)
      } else {
        wy.coerceIn(BOARD_TOP + PUCK_RADIUS, MID_Y - WALL_HALF_H - PUCK_RADIUS * 1.2f)
      }
    p.vx = 0f
    p.vy = 0f
    publish()
  }

  fun releaseGrabbedPuck(isP1: Boolean, puckId: Int, events: MutableList<SlingPuckSoundEvent>) {
    val p = pucks.firstOrNull { it.id == puckId } ?: return
    if (isP1 && !p.grabbedByP1) return
    if (!isP1 && !p.grabbedByP2) return

    p.grabbedByP1 = false
    p.grabbedByP2 = false

    val bandY = if (isP1) P1_BAND_Y else P2_BAND_Y
    val stretchY = if (isP1) p.y - bandY else bandY - p.y
    if (stretchY > 0.015f) {
      val anchorX = 0.50f + (0.50f - p.x) * 0.45f
      val dx = anchorX - p.x
      val dy = bandY - p.y
      var vx = dx * SLING_LAUNCH_GAIN
      var vy = dy * SLING_LAUNCH_GAIN
      val mag = hypot(vx, vy)
      if (mag > MAX_LAUNCH_SPEED) {
        val sc = MAX_LAUNCH_SPEED / mag
        vx *= sc
        vy *= sc
      }
      p.vx = vx
      p.vy = vy
      events.add(SlingPuckSoundEvent.SLING_RELEASE)
    }
    publish()
  }

  fun step(dt: Float, events: MutableList<SlingPuckSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    if (roundResetTimer > 0f) {
      roundResetTimer -= dt
      if (roundResetTimer <= 0f) {
        roundBanner = ""
        if (p1Rounds >= settings.targetRounds || p2Rounds >= settings.targetRounds) {
          winnerIsP1 = p1Rounds >= settings.targetRounds
        } else {
          setupRoundPucks()
        }
      }
      publish()
      return winnerIsP1 != null
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpuAi(dt, events)
    }

    stepPhysics(dt, events)

    val p1Left = pucks.count { it.y > MID_Y }
    val p2Left = pucks.count { it.y <= MID_Y }
    if (p1Left == 0 || p2Left == 0) {
      val p1WonRound = p1Left == 0
      if (p1WonRound) p1Rounds++ else p2Rounds++
      roundBanner =
        when {
          p1WonRound -> "P1 CLEARS BOARD!"
          settings.gameMode == GameMode.ONE_PLAYER_CPU -> "CPU CLEARS BOARD!"
          else -> "P2 CLEARS BOARD!"
        }
      roundResetTimer = 1.45f
      cpuHoldingPuckId = null
      events.add(SlingPuckSoundEvent.ROUND_WIN)
    }

    publish()
    return winnerIsP1 != null
  }

  private fun stepCpuAi(dt: Float, events: MutableList<SlingPuckSoundEvent>) {
    val heldId = cpuHoldingPuckId
    if (heldId != null) {
      val p = pucks.firstOrNull { it.id == heldId && it.grabbedByP2 }
      if (p == null) {
        cpuHoldingPuckId = null
        return
      }
      cpuPullTimer -= dt
      val desiredPullX = (0.50f - (cpuAimTargetX - 0.50f) * 1.15f).coerceIn(0.18f, 0.82f)
      val desiredPullY = 0.085f
      p.x += (desiredPullX - p.x) * (10f * dt).coerceAtMost(1f)
      p.y += (desiredPullY - p.y) * (10f * dt).coerceAtMost(1f)
      if (cpuPullTimer <= 0f) {
        releaseGrabbedPuck(isP1 = false, puckId = heldId, events = events)
        cpuHoldingPuckId = null
        cpuWaitTimer =
          when (settings.cpuDifficulty) {
            CpuDifficulty.ROOKIE -> 0.90f
            CpuDifficulty.CHALLENGER -> 0.45f
            CpuDifficulty.ACE -> 0.22f
          }
      }
      return
    }

    cpuWaitTimer -= dt
    if (cpuWaitTimer <= 0f) {
      val topPucks = pucks.filter { it.y < MID_Y - WALL_HALF_H && !it.grabbedByP1 && !it.grabbedByP2 }
      val target = topPucks.randomOrNull(rng) ?: return
      target.grabbedByP2 = true
      target.vx = 0f
      target.vy = 0f
      cpuHoldingPuckId = target.id
      val gateTarget =
        if (settings.variant == SlingPuckVariant.CLASSIC_GATE) {
          0.50f
        } else {
          if (rng.nextBoolean()) 0.24f else 0.76f
        }
      val jitter =
        when (settings.cpuDifficulty) {
          CpuDifficulty.ROOKIE -> 0.11f
          CpuDifficulty.CHALLENGER -> 0.045f
          CpuDifficulty.ACE -> 0.015f
        }
      cpuAimTargetX = gateTarget + (rng.nextFloat() - 0.5f) * jitter * 2f
      cpuPullTimer =
        when (settings.cpuDifficulty) {
          CpuDifficulty.ROOKIE -> 0.55f
          CpuDifficulty.CHALLENGER -> 0.36f
          CpuDifficulty.ACE -> 0.22f
        }
    }
  }

  private fun gateRanges(): List<ClosedFloatingPointRange<Float>> =
    if (settings.variant == SlingPuckVariant.CLASSIC_GATE) {
      listOf(0.375f..0.625f)
    } else {
      listOf(0.14f..0.34f, 0.66f..0.86f)
    }

  private fun dividerSegments(): List<Pair<Float, Float>> =
    if (settings.variant == SlingPuckVariant.CLASSIC_GATE) {
      listOf(BOARD_LEFT to 0.375f, 0.625f to BOARD_RIGHT)
    } else {
      listOf(BOARD_LEFT to 0.14f, 0.34f to 0.66f, 0.86f to BOARD_RIGHT)
    }

  private fun stepPhysics(dt: Float, events: MutableList<SlingPuckSoundEvent>) {
    val drag = (1f - FRICTION * dt).coerceAtLeast(0f)
    val segs = dividerSegments()

    for (p in pucks) {
      if (p.grabbedByP1 || p.grabbedByP2) continue
      val prevY = p.y
      p.x += p.vx * dt
      p.y += p.vy * dt
      p.vx *= drag
      p.vy *= drag
      if (hypot(p.vx, p.vy) < 0.02f) {
        p.vx = 0f
        p.vy = 0f
      }

      if ((prevY < MID_Y && p.y >= MID_Y) || (prevY > MID_Y && p.y <= MID_Y)) {
        events.add(SlingPuckSoundEvent.GATE_PASS)
      }

      // Outer wooden frame walls
      if (p.x - PUCK_RADIUS < BOARD_LEFT) {
        p.x = BOARD_LEFT + PUCK_RADIUS
        p.vx = abs(p.vx) * 0.82f
      } else if (p.x + PUCK_RADIUS > BOARD_RIGHT) {
        p.x = BOARD_RIGHT - PUCK_RADIUS
        p.vx = -abs(p.vx) * 0.82f
      }
      if (p.y - PUCK_RADIUS < BOARD_TOP) {
        p.y = BOARD_TOP + PUCK_RADIUS
        p.vy = abs(p.vy) * 0.82f
      } else if (p.y + PUCK_RADIUS > BOARD_BOTTOM) {
        p.y = BOARD_BOTTOM - PUCK_RADIUS
        p.vy = -abs(p.vy) * 0.82f
      }

      // Center divider bridge segments
      val bridgeTop = MID_Y - WALL_HALF_H
      val bridgeBot = MID_Y + WALL_HALF_H
      for ((sLeft, sRight) in segs) {
        val nearX = p.x.coerceIn(sLeft, sRight)
        val nearY = p.y.coerceIn(bridgeTop, bridgeBot)
        val dx = p.x - nearX
        val dy = p.y - nearY
        val dist = hypot(dx, dy)
        if (dist < PUCK_RADIUS) {
          if (dist > 1e-4f) {
            val nx = dx / dist
            val ny = dy / dist
            p.x = nearX + nx * PUCK_RADIUS
            p.y = nearY + ny * PUCK_RADIUS
            val vn = p.vx * nx + p.vy * ny
            if (vn < 0f) {
              p.vx -= 1.82f * vn * nx
              p.vy -= 1.82f * vn * ny
              if (abs(vn) > 0.12f) events.add(SlingPuckSoundEvent.PUCK_CLACK)
            }
          } else {
            p.y = if (p.y < MID_Y) bridgeTop - PUCK_RADIUS else bridgeBot + PUCK_RADIUS
            p.vy *= -0.82f
          }
        }
      }
    }

    // Puck-to-puck elastic collisions
    val minDist = PUCK_RADIUS * 2f
    for (i in pucks.indices) {
      val a = pucks[i]
      for (j in i + 1 until pucks.size) {
        val b = pucks[j]
        val dx = b.x - a.x
        val dy = b.y - a.y
        val dist = hypot(dx, dy)
        if (dist < minDist && dist > 1e-5f) {
          val nx = dx / dist
          val ny = dy / dist
          val overlap = minDist - dist
          val aFixed = a.grabbedByP1 || a.grabbedByP2
          val bFixed = b.grabbedByP1 || b.grabbedByP2
          when {
            !aFixed && !bFixed -> {
              a.x -= nx * overlap * 0.5f; a.y -= ny * overlap * 0.5f
              b.x += nx * overlap * 0.5f; b.y += ny * overlap * 0.5f
              val rvx = b.vx - a.vx
              val rvy = b.vy - a.vy
              val vn = rvx * nx + rvy * ny
              if (vn < 0f) {
                val imp = -(1f + 0.88f) * vn * 0.5f
                a.vx -= imp * nx; a.vy -= imp * ny
                b.vx += imp * nx; b.vy += imp * ny
                if (abs(vn) > 0.12f) events.add(SlingPuckSoundEvent.PUCK_CLACK)
              }
            }
            aFixed && !bFixed -> {
              b.x += nx * overlap; b.y += ny * overlap
            }
            !aFixed && bFixed -> {
              a.x -= nx * overlap; a.y -= ny * overlap
            }
          }
        }
      }
    }
  }

  private fun buildSnapshot(): SlingPuckSnapshot {
    val g1 = pucks.firstOrNull { it.grabbedByP1 }?.let { it.x to it.y }
    val g2 = pucks.firstOrNull { it.grabbedByP2 }?.let { it.x to it.y }
    return SlingPuckSnapshot(
      p1Rounds = p1Rounds,
      p2Rounds = p2Rounds,
      targetRounds = settings.targetRounds,
      p1RemainingCount = pucks.count { it.y > MID_Y },
      p2RemainingCount = pucks.count { it.y <= MID_Y },
      p1GrabbedPos = g1,
      p2GrabbedPos = g2,
      pucks = pucks.map { SlingPuckItem(it.id, it.x, it.y, it.grabbedByP1, it.grabbedByP2) },
      roundBanner = roundBanner,
      winnerIsP1 = winnerIsP1,
    )
  }

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
