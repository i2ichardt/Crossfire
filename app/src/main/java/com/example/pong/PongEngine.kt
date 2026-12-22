package com.example.pong

import com.example.model.PongMode
import com.example.model.PongSettings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

/**
 * High-precision 120Hz Pong simulation engine operating in normalized court space:
 * - X in [0f, 1f] (left wall -> right wall)
 * - Y in [0f, 1f] (top P2/CPU/Wall edge -> bottom P1 edge)
 */
class PongEngine(initialSettings: PongSettings = PongSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val P1_Y = 0.915f
    const val P2_Y = 0.085f
    const val PADDLE_THICKNESS = 0.024f
    const val BASE_PADDLE_HALF_W = 0.130f
    const val WIDE_PADDLE_HALF_W = 0.185f
    const val BALL_RADIUS = 0.021f
    const val BASE_BALL_SPEED = 0.64f
    const val MAX_BALL_SPEED = 1.48f
    private const val POWERUP_RADIUS = 0.040f
    private const val MAX_TRAIL_POINTS = 14
  }

  private class MutableBall(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var spin: Float = 0f,
    var lastHitByP1: Boolean? = null,
    val trail: ArrayDeque<PongTrailPoint> = ArrayDeque(MAX_TRAIL_POINTS + 2),
  )

  private class MutablePowerUp(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    val type: PongPowerUpType,
    var lifeSec: Float,
    var pulsePhase: Float = 0f,
  )

  private class MutableSpark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val radius: Float,
    val colorTag: Int,
  )

  private class MutableRing(
    val x: Float,
    val y: Float,
    var age: Float,
    val duration: Float,
    val colorTag: Int,
  )

  private var settings = initialSettings
  private val rng = Random(System.nanoTime())

  private var p1X = 0.5f
  private var p2X = 0.5f
  private var p1TargetX = 0.5f
  private var p2TargetX = 0.5f
  private var p1Vx = 0f
  private var p2Vx = 0f

  private var p1HitFlash = 0f
  private var p2HitFlash = 0f
  private var p1WideSec = 0f
  private var p2WideSec = 0f
  private var p1ShieldCharges = 0
  private var p2ShieldCharges = 0

  private var p1Score = 0
  private var p2Score = 0
  private var rallyCount = 0
  private var bestRallyInMatch = 0
  private var soloPoints = 0
  private var soloLives = 3

  private var servePauseSec = 0.75f
  private var serveForP1 = true
  private var hitStopSec = 0f
  private var shakeAmount = 0f
  private var goalBannerText = ""
  private var goalBannerSec = 0f
  private var goalBannerByP1 = true

  private var powerUpSpawnTimer = 5.5f
  private var nextEntityId = 1

  // Solo Rally moving bonus wall target along top wall
  private var wallTargetX = 0.5f
  private var wallTargetVx = 0.24f
  private var wallTargetHalfW = 0.14f
  private var wallTargetFlash = 0f

  // CPU tracking state
  private var cpuAimError = 0f
  private var cpuErrorTimer = 0f

  private val balls = ArrayList<MutableBall>(4)
  private val powerUps = ArrayList<MutablePowerUp>(3)
  private val sparks = ArrayList<MutableSpark>(64)
  private val rings = ArrayList<MutableRing>(12)

  private var elapsedSec = 0f
  private var winnerIsP1: Boolean? = null

  var snapshot = PongSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: PongSettings) {
    settings = newSettings
    p1X = 0.5f
    p2X = 0.5f
    p1TargetX = 0.5f
    p2TargetX = 0.5f
    p1Vx = 0f
    p2Vx = 0f
    p1HitFlash = 0f
    p2HitFlash = 0f
    p1WideSec = 0f
    p2WideSec = 0f
    p1ShieldCharges = 0
    p2ShieldCharges = 0
    p1Score = 0
    p2Score = 0
    rallyCount = 0
    bestRallyInMatch = 0
    soloPoints = 0
    soloLives = 3
    elapsedSec = 0f
    winnerIsP1 = null
    hitStopSec = 0f
    shakeAmount = 0f
    goalBannerText = ""
    goalBannerSec = 0f
    powerUpSpawnTimer = 5.0f
    wallTargetX = 0.5f
    wallTargetVx = 0.24f
    wallTargetHalfW = 0.14f
    wallTargetFlash = 0f
    cpuAimError = 0f
    cpuErrorTimer = 0f
    balls.clear()
    powerUps.clear()
    sparks.clear()
    rings.clear()

    queueServe(towardP1 = true)
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: PongSettings) {
    settings = newSettings
  }

  fun setPaddleTarget(isP1: Boolean, normX: Float) {
    val halfW = if (isP1) currentP1HalfWidth() else currentP2HalfWidth()
    val clamped = normX.coerceIn(halfW + 0.015f, 1f - halfW - 0.015f)
    if (isP1) {
      p1TargetX = clamped
    } else if (settings.mode == PongMode.TWO_PLAYER_LOCAL) {
      p2TargetX = clamped
    }
  }

  private fun currentP1HalfWidth(): Float = if (p1WideSec > 0f) WIDE_PADDLE_HALF_W else BASE_PADDLE_HALF_W

  private fun currentP2HalfWidth(): Float = if (p2WideSec > 0f) WIDE_PADDLE_HALF_W else BASE_PADDLE_HALF_W

  private fun queueServe(towardP1: Boolean) {
    balls.clear()
    rallyCount = 0
    serveForP1 = towardP1
    servePauseSec = 0.72f
    val angleDeg = (rng.nextFloat() * 34f - 17f) // Slight serve angle off vertical
    val rad = angleDeg * (PI / 180.0)
    val speed = BASE_BALL_SPEED
    val vx = (sin(rad) * speed).toFloat()
    val vy = (cos(rad) * speed).toFloat() * (if (towardP1) 1f else -1f)
    balls.add(
      MutableBall(
        id = nextEntityId++,
        x = 0.5f,
        y = 0.5f,
        vx = vx,
        vy = vy,
        spin = 0f,
        lastHitByP1 = null,
      )
    )
  }

  fun step(dt: Float, events: MutableList<PongSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dt

    // Decay visual timers
    p1HitFlash = (p1HitFlash - dt * 4.5f).coerceAtLeast(0f)
    p2HitFlash = (p2HitFlash - dt * 4.5f).coerceAtLeast(0f)
    wallTargetFlash = (wallTargetFlash - dt * 4.0f).coerceAtLeast(0f)
    shakeAmount = (shakeAmount - dt * 3.8f).coerceAtLeast(0f)
    if (goalBannerSec > 0f) goalBannerSec = (goalBannerSec - dt).coerceAtLeast(0f)
    if (p1WideSec > 0f) p1WideSec = (p1WideSec - dt).coerceAtLeast(0f)
    if (p2WideSec > 0f) p2WideSec = (p2WideSec - dt).coerceAtLeast(0f)

    stepParticles(dt)
    stepPaddles(dt)

    if (settings.mode == PongMode.SOLO_RALLY) {
      stepSoloWallTarget(dt)
    }

    if (hitStopSec > 0f) {
      hitStopSec = (hitStopSec - dt).coerceAtLeast(0f)
      publishSnapshot()
      return false
    }

    if (servePauseSec > 0f) {
      servePauseSec = (servePauseSec - dt).coerceAtLeast(0f)
      publishSnapshot()
      return false
    }

    if (settings.powerUpsEnabled) {
      stepPowerUps(dt)
    }

    stepBalls(dt, events)
    publishSnapshot()
    return winnerIsP1 != null
  }

  private fun stepPaddles(dt: Float) {
    // Smooth snappy P1 follow
    val p1Half = currentP1HalfWidth()
    val prevP1 = p1X
    val p1MaxDelta = 3.2f * dt
    val diff1 = (p1TargetX.coerceIn(p1Half + 0.015f, 1f - p1Half - 0.015f) - p1X)
    p1X += diff1.coerceIn(-p1MaxDelta, p1MaxDelta)
    p1Vx = (p1X - prevP1) / dt.coerceAtLeast(0.0001f)

    // Top paddle: 2P human or adaptive CPU
    if (settings.mode == PongMode.TWO_PLAYER_LOCAL) {
      val p2Half = currentP2HalfWidth()
      val prevP2 = p2X
      val p2MaxDelta = 3.2f * dt
      val diff2 = (p2TargetX.coerceIn(p2Half + 0.015f, 1f - p2Half - 0.015f) - p2X)
      p2X += diff2.coerceIn(-p2MaxDelta, p2MaxDelta)
      p2Vx = (p2X - prevP2) / dt.coerceAtLeast(0.0001f)
    } else if (settings.mode == PongMode.ONE_PLAYER_CPU) {
      stepCpuPaddle(dt)
    }
  }

  private fun stepCpuPaddle(dt: Float) {
    val diff = settings.cpuDifficulty
    val maxSpeed = diff.lerp(0.62f, 1.55f)
    val errorAmplitude = diff.lerp(0.11f, 0.012f)
    val predictionWeight = diff.lerp(0.15f, 0.95f)

    cpuErrorTimer -= dt
    if (cpuErrorTimer <= 0f) {
      cpuErrorTimer = diff.lerp(0.45f, 0.18f)
      cpuAimError = (rng.nextFloat() * 2f - 1f) * errorAmplitude
    }

    // Track the most threatening ball heading toward CPU (vy < 0)
    val threat =
      balls
        .filter { it.vy < 0f }
        .minByOrNull { it.y }
        ?: balls.minByOrNull { it.y }

    val desiredX =
      if (threat != null && threat.vy < 0f) {
        val timeToReach = ((P2_Y - threat.y) / threat.vy).coerceIn(0f, 1.4f)
        val rawPredictedX = threat.x + threat.vx * timeToReach * predictionWeight
        // Fold reflections cleanly into [0, 1]
        val reflectedX = foldReflection(rawPredictedX)
        reflectedX + cpuAimError
      } else {
        // Gently drift toward center between volleys
        0.5f + cpuAimError * 0.4f
      }

    val halfW = currentP2HalfWidth()
    val clampedTarget = desiredX.coerceIn(halfW + 0.015f, 1f - halfW - 0.015f)
    val prevP2 = p2X
    val delta = clampedTarget - p2X
    val maxStep = maxSpeed * dt
    p2X += delta.coerceIn(-maxStep, maxStep)
    p2Vx = (p2X - prevP2) / dt.coerceAtLeast(0.0001f)
  }

  private fun foldReflection(rawX: Float): Float {
    var x = rawX
    var safety = 0
    while ((x < 0f || x > 1f) && safety < 6) {
      if (x < 0f) x = -x
      if (x > 1f) x = 2f - x
      safety++
    }
    return x.coerceIn(0.05f, 0.95f)
  }

  private fun stepSoloWallTarget(dt: Float) {
    wallTargetX += wallTargetVx * dt
    if (wallTargetX - wallTargetHalfW < 0.06f) {
      wallTargetX = 0.06f + wallTargetHalfW
      wallTargetVx = abs(wallTargetVx)
    } else if (wallTargetX + wallTargetHalfW > 0.94f) {
      wallTargetX = 0.94f - wallTargetHalfW
      wallTargetVx = -abs(wallTargetVx)
    }
  }

  private fun stepPowerUps(dt: Float) {
    powerUpSpawnTimer -= dt
    if (powerUpSpawnTimer <= 0f && powerUps.size < 2 && rallyCount >= 1) {
      powerUpSpawnTimer = 6.2f + rng.nextFloat() * 3.5f
      val types = PongPowerUpType.entries
      val chosen = types[rng.nextInt(types.size)]
      val spawnX = 0.20f + rng.nextFloat() * 0.60f
      val spawnY = 0.36f + rng.nextFloat() * 0.28f
      val driftVx = (if (rng.nextBoolean()) 1f else -1f) * (0.04f + rng.nextFloat() * 0.05f)
      powerUps.add(
        MutablePowerUp(
          id = nextEntityId++,
          x = spawnX,
          y = spawnY,
          vx = driftVx,
          type = chosen,
          lifeSec = 10.5f,
        )
      )
    }

    val iter = powerUps.iterator()
    while (iter.hasNext()) {
      val p = iter.next()
      p.lifeSec -= dt
      p.pulsePhase += dt * 5.2f
      p.x += p.vx * dt
      if (p.x < 0.14f) {
        p.x = 0.14f
        p.vx = abs(p.vx)
      } else if (p.x > 0.86f) {
        p.x = 0.86f
        p.vx = -abs(p.vx)
      }
      if (p.lifeSec <= 0f) iter.remove()
    }
  }

  private fun stepBalls(dt: Float, events: MutableList<PongSoundEvent>) {
    var scoredByP1: Boolean? = null
    var soloLostBall = false
    val ballsToSpawn = ArrayList<MutableBall>(2)
    val ballsToRemove = ArrayList<MutableBall>(2)

    for (b in balls) {
      // Apply curved Magnus spin force perpendicular to vertical flight
      b.vx += b.spin * dt * 0.65f
      b.spin *= (1f - dt * 1.15f).coerceAtLeast(0f)

      val prevY = b.y
      b.x += b.vx * dt
      b.y += b.vy * dt

      // Record motion trail
      b.trail.addLast(PongTrailPoint(b.x, b.y))
      while (b.trail.size > MAX_TRAIL_POINTS) b.trail.removeFirst()

      // Left / Right walls
      if (b.x - BALL_RADIUS <= 0f) {
        b.x = BALL_RADIUS
        b.vx = abs(b.vx)
        b.spin *= -0.5f
        emitSparks(b.x, b.y, 7, 0)
        events.add(PongSoundEvent.WallBounce((speedOf(b) / MAX_BALL_SPEED).coerceIn(0.35f, 1f)))
      } else if (b.x + BALL_RADIUS >= 1f) {
        b.x = 1f - BALL_RADIUS
        b.vx = -abs(b.vx)
        b.spin *= -0.5f
        emitSparks(b.x, b.y, 7, 0)
        events.add(PongSoundEvent.WallBounce((speedOf(b) / MAX_BALL_SPEED).coerceIn(0.35f, 1f)))
      }

      // Bottom P1 Paddle collision
      val p1Top = P1_Y - PADDLE_THICKNESS * 0.5f
      val p1Half = currentP1HalfWidth()
      if (b.vy > 0f && prevY + BALL_RADIUS <= p1Top + 0.025f && b.y + BALL_RADIUS >= p1Top && b.y - BALL_RADIUS <= P1_Y + PADDLE_THICKNESS) {
        val hitDx = b.x - p1X
        if (abs(hitDx) <= p1Half + BALL_RADIUS * 0.92f) {
          bounceOffPaddle(b, isP1 = true, hitDx = hitDx, paddleHalfW = p1Half, paddleVx = p1Vx, events = events)
        }
      }

      // Top edge: Solo plasma wall OR P2/CPU paddle
      if (settings.mode == PongMode.SOLO_RALLY) {
        val topWallY = 0.065f
        if (b.vy < 0f && b.y - BALL_RADIUS <= topWallY) {
          b.y = topWallY + BALL_RADIUS
          b.vy = abs(b.vy)
          val hitBonus = abs(b.x - wallTargetX) <= wallTargetHalfW + BALL_RADIUS
          if (hitBonus) {
            wallTargetFlash = 1f
            soloPoints += 50 + rallyCount * 5
            shakeAmount = (shakeAmount + 0.25f).coerceAtMost(1f)
            emitSparks(b.x, topWallY, 16, 3)
            rings.add(MutableRing(b.x, topWallY, 0f, 0.36f, 3))
            events.add(PongSoundEvent.BonusTargetHit)
          } else {
            emitSparks(b.x, topWallY, 8, 2)
            events.add(PongSoundEvent.WallBounce(0.75f))
          }
        }
      } else {
        val p2Bot = P2_Y + PADDLE_THICKNESS * 0.5f
        val p2Half = currentP2HalfWidth()
        if (b.vy < 0f && prevY - BALL_RADIUS >= p2Bot - 0.025f && b.y - BALL_RADIUS <= p2Bot && b.y + BALL_RADIUS >= P2_Y - PADDLE_THICKNESS) {
          val hitDx = b.x - p2X
          if (abs(hitDx) <= p2Half + BALL_RADIUS * 0.92f) {
            bounceOffPaddle(b, isP1 = false, hitDx = hitDx, paddleHalfW = p2Half, paddleVx = p2Vx, events = events)
          }
        }
      }

      // Power-Up Orb pickups
      if (settings.powerUpsEnabled && powerUps.isNotEmpty()) {
        val pIter = powerUps.iterator()
        while (pIter.hasNext()) {
          val pu = pIter.next()
          val d = hypot(b.x - pu.x, b.y - pu.y)
          if (d <= BALL_RADIUS + POWERUP_RADIUS) {
            pIter.remove()
            applyPowerUp(pu, b, ballsToSpawn, events)
          }
        }
      }

      // Goal line checks (with Shield check!)
      if (b.y - BALL_RADIUS > 1.02f) {
        if (p1ShieldCharges > 0) {
          p1ShieldCharges--
          b.y = 0.98f - BALL_RADIUS
          b.vy = -abs(b.vy).coerceAtLeast(BASE_BALL_SPEED)
          shakeAmount = (shakeAmount + 0.35f).coerceAtMost(1f)
          emitSparks(b.x, 0.98f, 18, 1)
          rings.add(MutableRing(b.x, 0.98f, 0f, 0.4f, 1))
          events.add(PongSoundEvent.ShieldBlock)
        } else {
          ballsToRemove.add(b)
          if (settings.mode == PongMode.SOLO_RALLY) {
            soloLostBall = true
          } else {
            scoredByP1 = false
          }
        }
      } else if (settings.mode != PongMode.SOLO_RALLY && b.y + BALL_RADIUS < -0.02f) {
        if (p2ShieldCharges > 0) {
          p2ShieldCharges--
          b.y = 0.02f + BALL_RADIUS
          b.vy = abs(b.vy).coerceAtLeast(BASE_BALL_SPEED)
          shakeAmount = (shakeAmount + 0.35f).coerceAtMost(1f)
          emitSparks(b.x, 0.02f, 18, 2)
          rings.add(MutableRing(b.x, 0.02f, 0f, 0.4f, 2))
          events.add(PongSoundEvent.ShieldBlock)
        } else {
          ballsToRemove.add(b)
          scoredByP1 = true
        }
      }
    }

    if (ballsToSpawn.isNotEmpty()) balls.addAll(ballsToSpawn)
    if (ballsToRemove.isNotEmpty()) balls.removeAll(ballsToRemove.toSet())

    // Handle scoring / life loss
    if (settings.mode == PongMode.SOLO_RALLY) {
      if (soloLostBall && balls.isEmpty()) {
        soloLives = (soloLives - 1).coerceAtLeast(0)
        shakeAmount = 0.75f
        events.add(PongSoundEvent.PointScored(byP1 = false))
        if (soloLives <= 0) {
          winnerIsP1 = true // Match complete for solo high-score
        } else {
          goalBannerText = "LIVES LEFT: $soloLives"
          goalBannerSec = 1.15f
          goalBannerByP1 = false
          queueServe(towardP1 = true)
        }
      }
    } else if (scoredByP1 != null) {
      val p1Scored = scoredByP1
      if (p1Scored) p1Score++ else p2Score++
      shakeAmount = 0.7f
      goalBannerByP1 = p1Scored
      goalBannerText =
        if (p1Scored) "PLAYER 1 SCORES!"
        else if (settings.mode == PongMode.TWO_PLAYER_LOCAL) "PLAYER 2 SCORES!"
        else "CPU SCORES!"
      goalBannerSec = 1.15f
      events.add(PongSoundEvent.PointScored(byP1 = p1Scored))

      val target = settings.targetScore.points
      if (p1Score >= target) {
        winnerIsP1 = true
      } else if (p2Score >= target) {
        winnerIsP1 = false
      } else if (balls.isEmpty()) {
        queueServe(towardP1 = !p1Scored)
      }
    }
  }

  private fun bounceOffPaddle(
    b: MutableBall,
    isP1: Boolean,
    hitDx: Float,
    paddleHalfW: Float,
    paddleVx: Float,
    events: MutableList<PongSoundEvent>,
  ) {
    val normOffset = (hitDx / paddleHalfW).coerceIn(-1f, 1f)
    val maxBounceRad = 60.0 * (PI / 180.0)
    val angle = normOffset * maxBounceRad

    rallyCount++
    if (rallyCount > bestRallyInMatch) bestRallyInMatch = rallyCount
    if (settings.mode == PongMode.SOLO_RALLY && isP1) {
      soloPoints += 10 + (rallyCount * 2)
    }

    val curSpeed = speedOf(b)
    val nextSpeed = (curSpeed * 1.048f + 0.015f).coerceIn(BASE_BALL_SPEED, MAX_BALL_SPEED)

    b.vx = (sin(angle) * nextSpeed).toFloat() + paddleVx * 0.14f
    // Ensure vertical speed stays crisp and never flattens horizontally
    val minVy = nextSpeed * 0.42f
    val computedVy = (cos(angle) * nextSpeed).toFloat().coerceAtLeast(minVy)
    b.vy = if (isP1) -computedVy else computedVy
    b.y =
      if (isP1) P1_Y - PADDLE_THICKNESS * 0.5f - BALL_RADIUS - 0.002f
      else P2_Y + PADDLE_THICKNESS * 0.5f + BALL_RADIUS + 0.002f

    // Curve spin from paddle glide velocity
    b.spin = (paddleVx * 0.45f).coerceIn(-1.1f, 1.1f)
    b.lastHitByP1 = isP1

    if (isP1) p1HitFlash = 1f else p2HitFlash = 1f
    val intensity = ((nextSpeed - BASE_BALL_SPEED) / (MAX_BALL_SPEED - BASE_BALL_SPEED)).coerceIn(0f, 1f)
    if (intensity > 0.55f) {
      hitStopSec = 0.022f
      shakeAmount = (shakeAmount + 0.25f * intensity).coerceAtMost(0.8f)
    }
    emitSparks(b.x, b.y, 10 + (intensity * 10).toInt(), if (isP1) 1 else 2)
    rings.add(MutableRing(b.x, b.y, 0f, 0.28f, if (isP1) 1 else 2))
    events.add(PongSoundEvent.PaddleHit(isP1 = isP1, intensity = 0.45f + intensity * 0.55f))
  }

  private fun applyPowerUp(
    pu: MutablePowerUp,
    triggerBall: MutableBall,
    ballsToSpawn: MutableList<MutableBall>,
    events: MutableList<PongSoundEvent>,
  ) {
    val ownerIsP1 =
      if (settings.mode == PongMode.SOLO_RALLY) true
      else triggerBall.lastHitByP1 ?: (triggerBall.vy < 0f)

    when (pu.type) {
      PongPowerUpType.WIDE_PADDLE -> {
        if (ownerIsP1) p1WideSec = 8.5f else p2WideSec = 8.5f
      }
      PongPowerUpType.HYPER_BALL -> {
        val cur = speedOf(triggerBall).coerceAtLeast(0.1f)
        val boosted = (cur * 1.28f).coerceAtMost(MAX_BALL_SPEED)
        triggerBall.vx = triggerBall.vx / cur * boosted
        triggerBall.vy = triggerBall.vy / cur * boosted
      }
      PongPowerUpType.MULTI_BALL -> {
        if (balls.size + ballsToSpawn.size < 3) {
          ballsToSpawn.add(
            MutableBall(
              id = nextEntityId++,
              x = triggerBall.x,
              y = triggerBall.y,
              vx = -triggerBall.vx * 0.92f + (if (triggerBall.vx >= 0f) -0.14f else 0.14f),
              vy = triggerBall.vy,
              spin = -triggerBall.spin,
              lastHitByP1 = triggerBall.lastHitByP1,
            )
          )
        }
      }
      PongPowerUpType.GOAL_SHIELD -> {
        if (ownerIsP1) p1ShieldCharges = (p1ShieldCharges + 1).coerceAtMost(2)
        else p2ShieldCharges = (p2ShieldCharges + 1).coerceAtMost(2)
      }
    }

    emitSparks(pu.x, pu.y, 16, 3)
    rings.add(MutableRing(pu.x, pu.y, 0f, 0.36f, 3))
    events.add(PongSoundEvent.PowerUpPickup)
  }

  private fun emitSparks(x: Float, y: Float, count: Int, colorTag: Int) {
    repeat(count) {
      if (sparks.size >= 84) sparks.removeAt(0)
      val ang = rng.nextFloat() * 6.2831855f
      val spd = 0.15f + rng.nextFloat() * 0.55f
      val maxL = 0.20f + rng.nextFloat() * 0.25f
      sparks.add(
        MutableSpark(
          x = x,
          y = y,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd,
          life = maxL,
          maxLife = maxL,
          radius = 0.004f + rng.nextFloat() * 0.006f,
          colorTag = colorTag,
        )
      )
    }
  }

  private fun stepParticles(dt: Float) {
    val sIter = sparks.iterator()
    while (sIter.hasNext()) {
      val s = sIter.next()
      s.life -= dt
      s.x += s.vx * dt
      s.y += s.vy * dt
      s.vx *= (1f - dt * 3.5f).coerceAtLeast(0f)
      s.vy *= (1f - dt * 3.5f).coerceAtLeast(0f)
      if (s.life <= 0f) sIter.remove()
    }

    val rIter = rings.iterator()
    while (rIter.hasNext()) {
      val r = rIter.next()
      r.age += dt
      if (r.age >= r.duration) rIter.remove()
    }
  }

  private fun speedOf(b: MutableBall): Float = hypot(b.vx, b.vy)

  private fun publishSnapshot() {
    snapshot =
      PongSnapshot(
        p1X = p1X,
        p2X = p2X,
        p1HalfWidth = currentP1HalfWidth(),
        p2HalfWidth = currentP2HalfWidth(),
        p1HitFlash = p1HitFlash,
        p2HitFlash = p2HitFlash,
        p1ShieldCharges = p1ShieldCharges,
        p2ShieldCharges = p2ShieldCharges,
        p1WideSec = p1WideSec,
        p2WideSec = p2WideSec,
        p1Score = p1Score,
        p2Score = p2Score,
        rallyCount = rallyCount,
        bestRallyInMatch = bestRallyInMatch,
        soloPoints = soloPoints,
        soloLives = soloLives,
        servePauseSec = servePauseSec,
        serveForP1 = serveForP1,
        shakeAmount = shakeAmount,
        goalBannerText = goalBannerText,
        goalBannerSec = goalBannerSec,
        goalBannerByP1 = goalBannerByP1,
        balls =
          balls.map { b ->
            val ratio = ((speedOf(b) - BASE_BALL_SPEED) / (MAX_BALL_SPEED - BASE_BALL_SPEED)).coerceIn(0f, 1f)
            PongBallSnapshot(
              id = b.id,
              x = b.x,
              y = b.y,
              vx = b.vx,
              vy = b.vy,
              radius = BALL_RADIUS,
              speedRatio = ratio,
              spin = b.spin,
              lastHitByP1 = b.lastHitByP1,
              trail = b.trail.toList(),
            )
          },
        powerUps =
          powerUps.map { p ->
            PongPowerUpSnapshot(
              id = p.id,
              x = p.x,
              y = p.y,
              radius = POWERUP_RADIUS,
              type = p.type,
              pulsePhase = p.pulsePhase,
            )
          },
        sparks =
          sparks.map { s ->
            PongSparkSnapshot(
              x = s.x,
              y = s.y,
              lifeFrac = (s.life / s.maxLife).coerceIn(0f, 1f),
              radius = s.radius,
              colorTag = s.colorTag,
            )
          },
        rings =
          rings.map { r ->
            PongRingSnapshot(
              x = r.x,
              y = r.y,
              progress = (r.age / r.duration).coerceIn(0f, 1f),
              colorTag = r.colorTag,
            )
          },
        soloWallTarget =
          if (settings.mode == PongMode.SOLO_RALLY) {
            PongWallTargetSnapshot(
              x = wallTargetX,
              halfWidth = wallTargetHalfW,
              hitFlash = wallTargetFlash,
            )
          } else {
            null
          },
        elapsedSec = elapsedSec,
        winnerIsP1 = winnerIsP1,
      )
  }
}
