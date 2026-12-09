package com.example.flicksoccer

import com.example.model.CpuDifficulty
import com.example.model.FlickSoccerModeVariant
import com.example.model.FlickSoccerSettings
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class FlickSoccerSoundEvent {
  FLICK,
  DISC_KICK,
  WALL_BOUNCE,
  GOAL,
}

data class SoccerStriker(
  val index: Int,
  val isP1: Boolean,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val readyToFlick: Boolean,
)

data class FlickSoccerSnapshot(
  val p1Goals: Int = 0,
  val p2Goals: Int = 0,
  val targetGoals: Int = 3,
  val activeTurnIsP1: Boolean = true,
  val turnSettling: Boolean = false,
  val ballX: Float = 0.50f,
  val ballY: Float = 0.75f,
  val ballVx: Float = 0f,
  val ballVy: Float = 0f,
  val strikers: List<SoccerStriker> = emptyList(),
  val goalBanner: String = "",
  val winnerIsP1: Boolean? = null,
)

class FlickSoccerEngine(initialSettings: FlickSoccerSettings = FlickSoccerSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val WORLD_W = 1.0f
    const val WORLD_H = 1.50f
    const val PITCH_LEFT = 0.045f
    const val PITCH_RIGHT = 0.955f
    const val PITCH_TOP = 0.09f
    const val PITCH_BOTTOM = 1.41f
    const val GOAL_LEFT = 0.32f
    const val GOAL_RIGHT = 0.68f
    const val STRIKER_RADIUS = 0.052f
    const val BALL_RADIUS = 0.036f
    const val STRIKER_MASS = 2.4f
    const val BALL_MASS = 1.0f
    const val FRICTION = 2.05f
    const val BALL_FRICTION = 1.15f
    const val MAX_FLICK_SPEED = 2.55f
    const val MIN_FLICK_SPEED = 0.18f
  }

  private class MutableStriker(
    val index: Int,
    val isP1: Boolean,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var cooldown: Float = 0f,
  )

  private var settings = initialSettings
  private var p1Goals = 0
  private var p2Goals = 0
  private var activeTurnIsP1 = true
  private var turnShotTaken = false
  private var turnSettleTimer = 0f
  private var goalPauseTimer = 0f
  private var goalBanner = ""
  private var winnerIsP1: Boolean? = null

  private var ballX = 0.50f
  private var ballY = 0.75f
  private var ballVx = 0f
  private var ballVy = 0f

  private val strikers = ArrayList<MutableStriker>(6)
  private var cpuCooldown = 0.7f
  private val rng = Random(System.nanoTime())

  var snapshot: FlickSoccerSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: FlickSoccerSettings) {
    settings = newSettings
    publish()
  }

  fun resetMatch(newSettings: FlickSoccerSettings = settings) {
    settings = newSettings
    p1Goals = 0
    p2Goals = 0
    activeTurnIsP1 = true
    turnShotTaken = false
    turnSettleTimer = 0f
    goalPauseTimer = 0f
    goalBanner = ""
    winnerIsP1 = null
    cpuCooldown = 0.65f
    resetKickoffPositions()
    publish()
  }

  private fun resetKickoffPositions() {
    ballX = 0.50f
    ballY = 0.75f
    ballVx = 0f
    ballVy = 0f
    strikers.clear()
    // P1 bottom half
    strikers.add(MutableStriker(0, true, 0.50f, 1.27f))
    strikers.add(MutableStriker(1, true, 0.27f, 1.01f))
    strikers.add(MutableStriker(2, true, 0.73f, 1.01f))
    // P2 top half
    strikers.add(MutableStriker(3, false, 0.50f, 0.23f))
    strikers.add(MutableStriker(4, false, 0.27f, 0.49f))
    strikers.add(MutableStriker(5, false, 0.73f, 0.49f))
  }

  fun flickStriker(
    isP1: Boolean,
    strikerIndex: Int,
    vx: Float,
    vy: Float,
    events: MutableList<FlickSoccerSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null || goalPauseTimer > 0f) return false
    val st = strikers.firstOrNull { it.index == strikerIndex && it.isP1 == isP1 } ?: return false

    if (settings.variant == FlickSoccerModeVariant.CLASSIC_TURNS) {
      if (activeTurnIsP1 != isP1 || turnShotTaken) return false
    } else {
      if (st.cooldown > 0f || hypot(st.vx, st.vy) > 0.25f) return false
    }

    val mag = hypot(vx, vy)
    if (mag < MIN_FLICK_SPEED) return false
    val clamped = mag.coerceAtMost(MAX_FLICK_SPEED)
    val scale = clamped / mag
    st.vx = vx * scale
    st.vy = vy * scale
    st.cooldown = 0.55f

    if (settings.variant == FlickSoccerModeVariant.CLASSIC_TURNS) {
      turnShotTaken = true
      turnSettleTimer = 2.0f
    }

    events.add(FlickSoccerSoundEvent.FLICK)
    publish()
    return true
  }

  fun step(dt: Float, events: MutableList<FlickSoccerSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    if (goalPauseTimer > 0f) {
      goalPauseTimer -= dt
      if (goalPauseTimer <= 0f) {
        goalBanner = ""
        if (p1Goals >= settings.targetGoals || p2Goals >= settings.targetGoals) {
          winnerIsP1 = p1Goals >= settings.targetGoals
        } else {
          resetKickoffPositions()
          turnShotTaken = false
          cpuCooldown = 0.65f
        }
      }
      publish()
      return winnerIsP1 != null
    }

    for (s in strikers) {
      if (s.cooldown > 0f) s.cooldown = (s.cooldown - dt).coerceAtLeast(0f)
    }

    // CPU turn/blitz logic
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      val shouldCpuAct =
        if (settings.variant == FlickSoccerModeVariant.CLASSIC_TURNS) {
          !activeTurnIsP1 && !turnShotTaken
        } else {
          cpuCooldown -= dt
          cpuCooldown <= 0f
        }
      if (shouldCpuAct) {
        performCpuFlick(events)
      }
    }

    stepPhysics(dt, events)

    if (settings.variant == FlickSoccerModeVariant.CLASSIC_TURNS && turnShotTaken) {
      turnSettleTimer -= dt
      if (turnSettleTimer <= 0f || allBodiesStopped()) {
        // Hard-stop residual slow crawl
        for (s in strikers) {
          if (hypot(s.vx, s.vy) < 0.08f) {
            s.vx = 0f
            s.vy = 0f
          }
        }
        if (hypot(ballVx, ballVy) < 0.08f) {
          ballVx = 0f
          ballVy = 0f
        }
        turnShotTaken = false
        activeTurnIsP1 = !activeTurnIsP1
        cpuCooldown = 0.45f
      }
    }

    publish()
    return winnerIsP1 != null
  }

  private fun performCpuFlick(events: MutableList<FlickSoccerSoundEvent>) {
    val readyCpu =
      strikers.filter { !it.isP1 && (settings.variant == FlickSoccerModeVariant.CLASSIC_TURNS || (it.cooldown <= 0f && hypot(it.vx, it.vy) <= 0.22f)) }
    if (readyCpu.isEmpty()) return

    val targetGoalX = 0.50f
    val targetGoalY = PITCH_BOTTOM + 0.03f
    val chosen =
      readyCpu.minByOrNull { s ->
        // Prefer strikers positioned above the ball so they can drive it downward toward P1's goal
        val d = hypot(s.x - ballX, s.y - ballY)
        val penalty = if (s.y > ballY + 0.05f) 0.45f else 0f
        d + penalty
      } ?: readyCpu.first()

    val aimPointX: Float
    val aimPointY: Float
    if (chosen.y <= ballY + 0.04f) {
      // Aim through the back of the ball toward P1's goal mouth
      val bgx = targetGoalX - ballX
      val bgy = targetGoalY - ballY
      val bgLen = hypot(bgx, bgy).coerceAtLeast(0.05f)
      aimPointX = ballX - (bgx / bgLen) * (BALL_RADIUS * 0.35f)
      aimPointY = ballY - (bgy / bgLen) * (BALL_RADIUS * 0.35f)
    } else {
      // Bank or sweep back behind ball
      aimPointX = if (chosen.x < ballX) ballX - 0.14f else ballX + 0.14f
      aimPointY = (ballY - 0.18f).coerceAtLeast(PITCH_TOP + 0.08f)
    }

    val dx = aimPointX - chosen.x
    val dy = aimPointY - chosen.y
    val dist = hypot(dx, dy).coerceAtLeast(0.05f)
    val jitter =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.24f
        CpuDifficulty.CHALLENGER -> 0.10f
        CpuDifficulty.ACE -> 0.03f
      }
    val ang = atan2(dy, dx) + (rng.nextFloat() - 0.5f) * jitter * 2f
    val speed = ((dist * 3.1f) + 0.85f).coerceIn(1.05f, MAX_FLICK_SPEED)

    flickStriker(isP1 = false, strikerIndex = chosen.index, vx = cos(ang) * speed, vy = sin(ang) * speed, events = events)
    cpuCooldown =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 1.15f
        CpuDifficulty.CHALLENGER -> 0.72f
        CpuDifficulty.ACE -> 0.48f
      }
  }

  private fun stepPhysics(dt: Float, events: MutableList<FlickSoccerSoundEvent>) {
    val sDrag = (1f - FRICTION * dt).coerceAtLeast(0f)
    val bDrag = (1f - BALL_FRICTION * dt).coerceAtLeast(0f)

    // Move & wall bounce strikers
    for (s in strikers) {
      s.x += s.vx * dt
      s.y += s.vy * dt
      s.vx *= sDrag
      s.vy *= sDrag
      if (hypot(s.vx, s.vy) < 0.02f) {
        s.vx = 0f
        s.vy = 0f
      }
      if (s.x - STRIKER_RADIUS < PITCH_LEFT) {
        s.x = PITCH_LEFT + STRIKER_RADIUS
        s.vx = abs(s.vx) * 0.82f
      } else if (s.x + STRIKER_RADIUS > PITCH_RIGHT) {
        s.x = PITCH_RIGHT - STRIKER_RADIUS
        s.vx = -abs(s.vx) * 0.82f
      }
      if (s.y - STRIKER_RADIUS < PITCH_TOP) {
        s.y = PITCH_TOP + STRIKER_RADIUS
        s.vy = abs(s.vy) * 0.82f
      } else if (s.y + STRIKER_RADIUS > PITCH_BOTTOM) {
        s.y = PITCH_BOTTOM - STRIKER_RADIUS
        s.vy = -abs(s.vy) * 0.82f
      }
    }

    // Move ball & check goals
    ballX += ballVx * dt
    ballY += ballVy * dt
    ballVx *= bDrag
    ballVy *= bDrag
    if (hypot(ballVx, ballVy) < 0.02f) {
      ballVx = 0f
      ballVy = 0f
    }

    if (ballX - BALL_RADIUS < PITCH_LEFT) {
      ballX = PITCH_LEFT + BALL_RADIUS
      ballVx = abs(ballVx) * 0.88f
      events.add(FlickSoccerSoundEvent.WALL_BOUNCE)
    } else if (ballX + BALL_RADIUS > PITCH_RIGHT) {
      ballX = PITCH_RIGHT - BALL_RADIUS
      ballVx = -abs(ballVx) * 0.88f
      events.add(FlickSoccerSoundEvent.WALL_BOUNCE)
    }

    // Corner bevels (keep ball from getting wedged in corners)
    val bevel = 0.085f
    if (ballX - PITCH_LEFT + (ballY - PITCH_TOP) < bevel && ballY < PITCH_TOP + bevel) {
      ballVx += 0.25f
      ballVy += 0.25f
    } else if (PITCH_RIGHT - ballX + (ballY - PITCH_TOP) < bevel && ballY < PITCH_TOP + bevel) {
      ballVx -= 0.25f
      ballVy += 0.25f
    } else if (ballX - PITCH_LEFT + (PITCH_BOTTOM - ballY) < bevel && ballY > PITCH_BOTTOM - bevel) {
      ballVx += 0.25f
      ballVy -= 0.25f
    } else if (PITCH_RIGHT - ballX + (PITCH_BOTTOM - ballY) < bevel && ballY > PITCH_BOTTOM - bevel) {
      ballVx -= 0.25f
      ballVy -= 0.25f
    }

    // Top goal check (P1 scores!)
    val inGoalMouth = ballX in (GOAL_LEFT + BALL_RADIUS * 0.3f)..(GOAL_RIGHT - BALL_RADIUS * 0.3f)
    if (ballY - BALL_RADIUS < PITCH_TOP) {
      if (inGoalMouth) {
        p1Goals++
        goalPauseTimer = 1.45f
        goalBanner = "PLAYER 1 GOAL!"
        activeTurnIsP1 = false
        events.add(FlickSoccerSoundEvent.GOAL)
        return
      } else {
        ballY = PITCH_TOP + BALL_RADIUS
        ballVy = abs(ballVy) * 0.88f
        events.add(FlickSoccerSoundEvent.WALL_BOUNCE)
      }
    }
    if (ballY + BALL_RADIUS > PITCH_BOTTOM) {
      if (inGoalMouth) {
        p2Goals++
        goalPauseTimer = 1.45f
        goalBanner = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU GOAL!" else "PLAYER 2 GOAL!"
        activeTurnIsP1 = true
        events.add(FlickSoccerSoundEvent.GOAL)
        return
      } else {
        ballY = PITCH_BOTTOM - BALL_RADIUS
        ballVy = -abs(ballVy) * 0.88f
        events.add(FlickSoccerSoundEvent.WALL_BOUNCE)
      }
    }

    // Striker <-> Striker collisions
    val sDistMin = STRIKER_RADIUS * 2f
    for (i in strikers.indices) {
      val a = strikers[i]
      for (j in i + 1 until strikers.size) {
        val b = strikers[j]
        val dx = b.x - a.x
        val dy = b.y - a.y
        val dist = hypot(dx, dy)
        if (dist < sDistMin && dist > 1e-5f) {
          val nx = dx / dist
          val ny = dy / dist
          val overlap = (sDistMin - dist) * 0.5f
          a.x -= nx * overlap
          a.y -= ny * overlap
          b.x += nx * overlap
          b.y += ny * overlap
          val rvx = b.vx - a.vx
          val rvy = b.vy - a.vy
          val vn = rvx * nx + rvy * ny
          if (vn < 0f) {
            val imp = -(1f + 0.85f) * vn * 0.5f
            a.vx -= imp * nx
            a.vy -= imp * ny
            b.vx += imp * nx
            b.vy += imp * ny
            if (abs(vn) > 0.1f) events.add(FlickSoccerSoundEvent.DISC_KICK)
          }
        }
      }
    }

    // Striker <-> Ball collisions
    val sbMin = STRIKER_RADIUS + BALL_RADIUS
    for (s in strikers) {
      val dx = ballX - s.x
      val dy = ballY - s.y
      val dist = hypot(dx, dy)
      if (dist < sbMin && dist > 1e-5f) {
        val nx = dx / dist
        val ny = dy / dist
        val overlap = sbMin - dist
        s.x -= nx * overlap * 0.25f
        s.y -= ny * overlap * 0.25f
        ballX += nx * overlap * 0.75f
        ballY += ny * overlap * 0.75f

        val rvx = ballVx - s.vx
        val rvy = ballVy - s.vy
        val vn = rvx * nx + rvy * ny
        if (vn < 0f) {
          val restitution = 0.94f
          val invMassSum = (1f / STRIKER_MASS) + (1f / BALL_MASS)
          val jImp = -(1f + restitution) * vn / invMassSum
          s.vx -= (jImp / STRIKER_MASS) * nx
          s.vy -= (jImp / STRIKER_MASS) * ny
          ballVx += (jImp / BALL_MASS) * nx
          ballVy += (jImp / BALL_MASS) * ny
          events.add(FlickSoccerSoundEvent.DISC_KICK)
        }
      }
    }
  }

  private fun allBodiesStopped(): Boolean {
    if (hypot(ballVx, ballVy) > 0.045f) return false
    return strikers.all { hypot(it.vx, it.vy) <= 0.045f }
  }

  private fun buildSnapshot(): FlickSoccerSnapshot {
    return FlickSoccerSnapshot(
      p1Goals = p1Goals,
      p2Goals = p2Goals,
      targetGoals = settings.targetGoals,
      activeTurnIsP1 = activeTurnIsP1,
      turnSettling = turnShotTaken,
      ballX = ballX,
      ballY = ballY,
      ballVx = ballVx,
      ballVy = ballVy,
      strikers =
        strikers.map { s ->
          val ready =
            if (settings.variant == FlickSoccerModeVariant.CLASSIC_TURNS) {
              activeTurnIsP1 == s.isP1 && !turnShotTaken
            } else {
              s.cooldown <= 0f && hypot(s.vx, s.vy) <= 0.22f
            }
          SoccerStriker(s.index, s.isP1, s.x, s.y, s.vx, s.vy, ready)
        },
      goalBanner = goalBanner,
      winnerIsP1 = winnerIsP1,
    )
  }

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
