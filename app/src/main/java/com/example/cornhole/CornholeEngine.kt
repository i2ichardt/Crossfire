package com.example.cornhole

import com.example.model.CornholeSettings
import com.example.model.CornholeVariant
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class CornholePhase {
  AIMING,
  BAG_IN_MOTION,
  ROUND_SCORING,
  MATCH_OVER,
}

enum class CornholeSoundEvent {
  TOSS_BAG,
  WOOD_THUD,
  TURF_THUD,
  BAG_BUMP,
  CORNHOLE_SINK,
  ROUND_SCORED,
}

data class BeanbagState(
  val id: Int,
  val isP1: Boolean,
  val x: Float,
  val y: Float,
  val z: Float,
  val angleDeg: Float,
  val inHole: Boolean,
  val onBoard: Boolean,
)

data class CornholeSnapshot(
  val phase: CornholePhase = CornholePhase.AIMING,
  val roundNumber: Int = 1,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val p1FramePts: Int = 0,
  val p2FramePts: Int = 0,
  val p1BagsLeft: Int = 4,
  val p2BagsLeft: Int = 4,
  val activeIsP1: Boolean = true,
  val readyBagX: Float = 0.50f,
  val readyBagY: Float = 1.32f,
  val boardX: Float = 0.50f,
  val boardY: Float = 0.75f,
  val bags: List<BeanbagState> = emptyList(),
  val totalCornholes: Int = 0,
  val bannerText: String = "",
  val winnerIsP1: Boolean? = null,
)

class CornholeEngine(initialSettings: CornholeSettings = CornholeSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val WORLD_W = 1.0f
    const val WORLD_H = 1.50f
    const val BOARD_W = 0.48f
    const val BOARD_H = 0.54f
    const val BOARD_Y = 0.75f
    const val HOLE_RADIUS = 0.066f
    const val BAG_RADIUS = 0.040f
    const val BAGS_PER_FRAME = 4
    const val P1_LAUNCH_Y = 1.32f
    const val P2_LAUNCH_Y = 0.18f

    const val GRAVITY_Z = 2.60f
    const val WOOD_FRICTION = 3.15f
    const val TURF_FRICTION = 5.40f
    const val MIN_THROW_SPEED = 0.28f
    const val MAX_THROW_SPEED = 1.65f

    fun initialVz(speed: Float): Float = 0.38f + speed * 0.42f

    fun predictLanding(startX: Float, startY: Float, vx: Float, vy: Float): Pair<Float, Float> {
      val spd = hypot(vx, vy)
      if (spd < 0.01f) return startX to startY
      val clamped = spd.coerceIn(MIN_THROW_SPEED, MAX_THROW_SPEED)
      val scale = clamped / spd
      val cvx = vx * scale
      val cvy = vy * scale
      val vz0 = initialVz(clamped)
      val flyTime = (2f * vz0) / GRAVITY_Z
      val lx = (startX + cvx * flyTime * 0.96f).coerceIn(0.06f, WORLD_W - 0.06f)
      val ly = (startY + cvy * flyTime * 0.96f).coerceIn(0.06f, WORLD_H - 0.06f)
      return lx to ly
    }
  }

  private data class MutableBag(
    val id: Int,
    val isP1: Boolean,
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var vz: Float,
    var angleDeg: Float,
    var spinRate: Float,
    var landedOnce: Boolean = false,
    var inHole: Boolean = false,
  )

  private var settings = initialSettings
  private var phase = CornholePhase.AIMING
  private var roundNumber = 1
  private var p1Score = 0
  private var p2Score = 0
  private var p1BagsLeft = BAGS_PER_FRAME
  private var p2BagsLeft = BAGS_PER_FRAME
  private var activeIsP1 = true
  private var firstStarterP1 = true
  private var readyBagX = 0.50f
  private var boardX = 0.50f
  private var driftPhase = 0f
  private var nextBagId = 1
  private var totalCornholes = 0
  private var cpuThinkTimer = 0f
  private var roundScoringTimer = 0f
  private var bannerText = ""
  private var winnerIsP1: Boolean? = null

  private val bags = ArrayList<MutableBag>(10)
  private val rng = Random(System.nanoTime())

  var snapshot: CornholeSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: CornholeSettings) {
    settings = newSettings
    if (settings.variant != CornholeVariant.DRIFTING_BOARD) {
      boardX = 0.50f
    }
    publish()
  }

  fun resetMatch(newSettings: CornholeSettings = settings) {
    settings = newSettings
    roundNumber = 1
    p1Score = 0
    p2Score = 0
    firstStarterP1 = true
    totalCornholes = 0
    nextBagId = 1
    boardX = 0.50f
    driftPhase = 0f
    winnerIsP1 = null
    bannerText = ""
    startFrame(starterIsP1 = true)
    publish()
  }

  private fun startFrame(starterIsP1: Boolean) {
    bags.clear()
    p1BagsLeft = BAGS_PER_FRAME
    p2BagsLeft = BAGS_PER_FRAME
    activeIsP1 = starterIsP1
    readyBagX = 0.50f
    phase = CornholePhase.AIMING
    if (settings.variant == CornholeVariant.DRIFTING_BOARD) {
      driftPhase += 1.35f
      boardX = 0.50f + sin(driftPhase) * 0.14f
    } else {
      boardX = 0.50f
    }
    cpuThinkTimer = if (!activeIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) 0.55f else 0f
    bannerText = ""
  }

  fun slideReadyBag(isP1: Boolean, normX: Float) {
    if (phase != CornholePhase.AIMING || isP1 != activeIsP1) return
    readyBagX = normX.coerceIn(0.16f, 0.84f)
    publish()
  }

  fun launchBag(isP1: Boolean, rawVx: Float, rawVy: Float, events: MutableList<CornholeSoundEvent>): Boolean {
    if (phase != CornholePhase.AIMING || isP1 != activeIsP1) return false

    // Enforce forward throw toward the board
    val dy = if (isP1) -abs(rawVy) else abs(rawVy)
    val mag = hypot(rawVx, dy)
    if (mag < MIN_THROW_SPEED) return false

    val clamped = mag.coerceIn(MIN_THROW_SPEED, MAX_THROW_SPEED)
    val scale = clamped / mag
    val vx = rawVx * scale
    val vy = dy * scale
    val vz = initialVz(clamped)

    val startY = if (isP1) P1_LAUNCH_Y else P2_LAUNCH_Y
    bags.add(
      MutableBag(
        id = nextBagId++,
        isP1 = isP1,
        x = readyBagX,
        y = startY,
        z = 0.02f,
        vx = vx,
        vy = vy,
        vz = vz,
        angleDeg = rng.nextFloat() * 360f,
        spinRate = (rng.nextFloat() - 0.5f) * 260f,
      ),
    )

    if (isP1) p1BagsLeft-- else p2BagsLeft--
    phase = CornholePhase.BAG_IN_MOTION
    events.add(CornholeSoundEvent.TOSS_BAG)
    publish()
    return true
  }

  private fun isOnBoard(x: Float, y: Float): Boolean {
    val halfW = BOARD_W * 0.5f
    val halfH = BOARD_H * 0.5f
    return x in (boardX - halfW)..(boardX + halfW) && y in (BOARD_Y - halfH)..(BOARD_Y + halfH)
  }

  private fun computeFramePoints(): Pair<Int, Int> {
    var p1 = 0
    var p2 = 0
    for (b in bags) {
      val pts =
        when {
          b.inHole -> 3
          isOnBoard(b.x, b.y) -> 1
          else -> 0
        }
      if (b.isP1) p1 += pts else p2 += pts
    }
    return p1 to p2
  }

  fun step(dt: Float, events: MutableList<CornholeSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    when (phase) {
      CornholePhase.AIMING -> {
        if (!activeIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
          cpuThinkTimer -= dt
          if (cpuThinkTimer <= 0f) {
            performCpuThrow(events)
          }
        }
      }

      CornholePhase.BAG_IN_MOTION -> {
        var anyMoving = false

        for (b in bags) {
          if (b.inHole) continue

          if (b.z > 0f || b.vz > 0f) {
            // Airborne flight
            b.x += b.vx * dt
            b.y += b.vy * dt
            b.vx *= (1f - 0.08f * dt)
            b.vy *= (1f - 0.08f * dt)
            b.vz -= GRAVITY_Z * dt
            b.z += b.vz * dt
            b.angleDeg = (b.angleDeg + b.spinRate * dt) % 360f

            if (b.z <= 0f) {
              b.z = 0f
              val onWood = isOnBoard(b.x, b.y)
              val holeDist = hypot(b.x - boardX, b.y - BOARD_Y)
              if (holeDist <= HOLE_RADIUS * 0.80f && hypot(b.vx, b.vy) < 1.35f) {
                // Clean swish straight into the cornhole!
                b.inHole = true
                b.x = boardX
                b.y = BOARD_Y
                b.vx = 0f
                b.vy = 0f
                b.vz = 0f
                totalCornholes++
                events.add(CornholeSoundEvent.CORNHOLE_SINK)
              } else {
                if (!b.landedOnce) {
                  b.landedOnce = true
                  events.add(if (onWood) CornholeSoundEvent.WOOD_THUD else CornholeSoundEvent.TURF_THUD)
                }
                // Small soft beanbag settle bounce
                if (abs(b.vz) > 0.35f) {
                  b.vz = -b.vz * 0.14f
                } else {
                  b.vz = 0f
                }
                // Slightly dampen horizontal velocity upon hitting wood/turf
                b.vx *= if (onWood) 0.72f else 0.45f
                b.vy *= if (onWood) 0.72f else 0.45f
                b.spinRate *= 0.25f
              }
            }
            anyMoving = true
          } else {
            // Sliding across wood or grass
            val onWood = isOnBoard(b.x, b.y)
            val friction = if (onWood) WOOD_FRICTION else TURF_FRICTION
            b.x += b.vx * dt
            b.y += b.vy * dt
            val spd = hypot(b.vx, b.vy)
            if (spd > 0.005f) {
              val drop = friction * dt
              if (spd <= drop) {
                b.vx = 0f
                b.vy = 0f
              } else {
                val factor = (spd - drop) / spd
                b.vx *= factor
                b.vy *= factor
                anyMoving = true
              }
            } else {
              b.vx = 0f
              b.vy = 0f
            }

            // Clamp inside court boundaries
            val margin = BAG_RADIUS + 0.03f
            if (b.x < margin) {
              b.x = margin; b.vx = abs(b.vx) * 0.3f
            } else if (b.x > WORLD_W - margin) {
              b.x = WORLD_W - margin; b.vx = -abs(b.vx) * 0.3f
            }
            if (b.y < margin) {
              b.y = margin; b.vy = abs(b.vy) * 0.3f
            } else if (b.y > WORLD_H - margin) {
              b.y = WORLD_H - margin; b.vy = -abs(b.vy) * 0.3f
            }

            // Check slide into Cornhole!
            val holeDist = hypot(b.x - boardX, b.y - BOARD_Y)
            if (holeDist <= HOLE_RADIUS * 0.84f && hypot(b.vx, b.vy) < 1.25f) {
              b.inHole = true
              b.x = boardX
              b.y = BOARD_Y
              b.vx = 0f
              b.vy = 0f
              totalCornholes++
              events.add(CornholeSoundEvent.CORNHOLE_SINK)
            }
          }
        }

        // Grounded bag-to-bag collisions (knock opponent off or push blocker into hole!)
        for (i in 0 until bags.size) {
          val a = bags[i]
          if (a.inHole || a.z > 0.035f) continue
          for (j in i + 1 until bags.size) {
            val b = bags[j]
            if (b.inHole || b.z > 0.035f) continue
            val dx = b.x - a.x
            val dy = b.y - a.y
            val dist = hypot(dx, dy)
            val minDist = BAG_RADIUS * 1.92f
            if (dist < minDist && dist > 0.0001f) {
              val nx = dx / dist
              val ny = dy / dist
              val overlap = (minDist - dist) * 0.5f
              a.x -= nx * overlap
              a.y -= ny * overlap
              b.x += nx * overlap
              b.y += ny * overlap
              val rvx = b.vx - a.vx
              val rvy = b.vy - a.vy
              val relNorm = rvx * nx + rvy * ny
              if (relNorm < 0f) {
                val impulse = -relNorm * 0.68f
                a.vx -= impulse * nx
                a.vy -= impulse * ny
                b.vx += impulse * nx
                b.vy += impulse * ny
                if (abs(relNorm) > 0.16f) events.add(CornholeSoundEvent.BAG_BUMP)
                anyMoving = true
              }
            }
          }
        }

        if (!anyMoving) {
          advanceTurnOrScoreFrame(events)
        }
      }

      CornholePhase.ROUND_SCORING -> {
        roundScoringTimer -= dt
        if (roundScoringTimer <= 0f) {
          roundNumber++
          firstStarterP1 = !firstStarterP1
          startFrame(starterIsP1 = firstStarterP1)
        }
      }

      CornholePhase.MATCH_OVER -> Unit
    }

    publish()
    return winnerIsP1 != null
  }

  private fun advanceTurnOrScoreFrame(events: MutableList<CornholeSoundEvent>) {
    if (p1BagsLeft == 0 && p2BagsLeft == 0) {
      // Score the frame
      val (p1Pts, p2Pts) = computeFramePoints()
      val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      if (settings.variant == CornholeVariant.TAILGATE) {
        p1Score += p1Pts
        p2Score += p2Pts
        bannerText = "FRAME $roundNumber: P1 +$p1Pts · $oppLabel +$p2Pts"
      } else {
        val diff = p1Pts - p2Pts
        when {
          diff > 0 -> {
            p1Score += diff
            bannerText = "P1 NETS +$diff PTS! ($p1Pts–$p2Pts)"
          }
          diff < 0 -> {
            p2Score += -diff
            bannerText = "$oppLabel NETS +${-diff} PTS! ($p2Pts–$p1Pts)"
          }
          else -> {
            bannerText = "PUSH! ($p1Pts–$p2Pts)"
          }
        }
      }
      events.add(CornholeSoundEvent.ROUND_SCORED)

      val target = settings.targetScore
      if ((p1Score >= target || p2Score >= target) && p1Score != p2Score) {
        winnerIsP1 = p1Score > p2Score
        phase = CornholePhase.MATCH_OVER
      } else {
        phase = CornholePhase.ROUND_SCORING
        roundScoringTimer = 1.45f
      }
    } else {
      val nextIsP1 =
        when {
          activeIsP1 && p2BagsLeft > 0 -> false
          !activeIsP1 && p1BagsLeft > 0 -> true
          p1BagsLeft > 0 -> true
          else -> false
        }
      activeIsP1 = nextIsP1
      readyBagX = 0.50f
      if (settings.variant == CornholeVariant.DRIFTING_BOARD) {
        driftPhase += 0.45f
        boardX = 0.50f + sin(driftPhase) * 0.14f
      }
      phase = CornholePhase.AIMING
      cpuThinkTimer = if (!activeIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) 0.55f else 0f
    }
  }

  private fun performCpuThrow(events: MutableList<CornholeSoundEvent>) {
    val aimSpreadX =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.11f
        CpuDifficulty.CHALLENGER -> 0.055f
        CpuDifficulty.ACE -> 0.022f
      }
    val speedSpread =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.18f
        CpuDifficulty.CHALLENGER -> 0.09f
        CpuDifficulty.ACE -> 0.04f
      }

    // Target either the hole or slightly short of the hole so it slides in
    val targetX = boardX + (rng.nextFloat() * 2f - 1f) * aimSpreadX
    val targetY = BOARD_Y - 0.04f + (rng.nextFloat() * 2f - 1f) * speedSpread * 0.4f
    readyBagX = (boardX + (rng.nextFloat() - 0.5f) * 0.14f).coerceIn(0.24f, 0.76f)

    // Choose velocity magnitude that lands around targetY
    val dx = targetX - readyBagX
    val dy = targetY - P2_LAUNCH_Y
    val d = hypot(dx, dy).coerceAtLeast(0.2f)
    // With vz0 = 0.38 + s * 0.42 and g = 2.60, distance ~ s * 2*(0.38 + 0.42*s)/2.60 + slide
    // s ~ 0.80 produces ~0.55 total reach nicely.
    val desiredSpd = (0.78f + (rng.nextFloat() * 2f - 1f) * speedSpread).coerceIn(0.55f, 1.05f)
    launchBag(
      isP1 = false,
      rawVx = (dx / d) * desiredSpd,
      rawVy = (dy / d) * desiredSpd,
      events = events,
    )
  }

  private fun buildSnapshot(): CornholeSnapshot {
    val (p1Pts, p2Pts) = computeFramePoints()
    val stateList =
      bags.map { b ->
        BeanbagState(
          id = b.id,
          isP1 = b.isP1,
          x = b.x,
          y = b.y,
          z = b.z,
          angleDeg = b.angleDeg,
          inHole = b.inHole,
          onBoard = !b.inHole && b.z <= 0.01f && isOnBoard(b.x, b.y),
        )
      }
    return CornholeSnapshot(
      phase = phase,
      roundNumber = roundNumber,
      p1Score = p1Score,
      p2Score = p2Score,
      p1FramePts = p1Pts,
      p2FramePts = p2Pts,
      p1BagsLeft = p1BagsLeft,
      p2BagsLeft = p2BagsLeft,
      activeIsP1 = activeIsP1,
      readyBagX = readyBagX,
      readyBagY = if (activeIsP1) P1_LAUNCH_Y else P2_LAUNCH_Y,
      boardX = boardX,
      boardY = BOARD_Y,
      bags = stateList,
      totalCornholes = totalCornholes,
      bannerText = bannerText,
      winnerIsP1 = winnerIsP1,
    )
  }

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
