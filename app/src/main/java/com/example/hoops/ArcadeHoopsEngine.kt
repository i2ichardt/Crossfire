package com.example.hoops

import com.example.model.ArcadeHoopsSettings
import com.example.model.GameMode
import com.example.model.HoopsVariant
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan
import kotlin.random.Random

enum class HoopsSoundEvent {
  LAUNCH,
  SWISH,
  BASKET_BANK,
  RIM_CLANK,
  BACKBOARD_THUD,
  BUZZER,
}

enum class BallPhase {
  FLIGHT_TO_HOOP,
  SWISH_DROP,
  RIM_RATTLE_IN,
  BOUNCE_OUT,
}

data class HoopsBallState(
  val id: Int,
  val x: Float,
  val y: Float,
  val z: Float, // 0f at launcher -> 1f at hoop plane -> >1f dropping behind front rim
  val scale: Float,
  val spinDeg: Float,
  val isMoneyBall: Boolean,
  val phase: BallPhase,
  val alpha: Float = 1f,
)

data class HoopsPopup(
  val id: Int,
  val x: Float,
  val y: Float,
  val text: String,
  val isGold: Boolean,
  val life: Float, // 1f -> 0f
)

data class HoopsParticle(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val life: Float,
  val isGold: Boolean,
)

data class HoopsCabinetState(
  val score: Int = 0,
  val makes: Int = 0,
  val attempts: Int = 0,
  val swishes: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val hoopX: Float = 0.50f,
  val arrowAngleDeg: Float = 0f,
  val nextIsMoneyBall: Boolean = false,
  val shotsUntilMoney: Int = 4,
  val launchCooldownFrac: Float = 0f,
  val netRipple: Float = 0f,
  val backboardFlash: Float = 0f,
  val rimShake: Float = 0f,
  val launchRecoil: Float = 0f,
  val balls: List<HoopsBallState> = emptyList(),
  val popups: List<HoopsPopup> = emptyList(),
  val particles: List<HoopsParticle> = emptyList(),
)

data class ArcadeHoopsSnapshot(
  val p1: HoopsCabinetState = HoopsCabinetState(),
  val p2: HoopsCabinetState = HoopsCabinetState(),
  val remainingSec: Float = 60f,
  val totalSec: Float = 60f,
  val isClutchTime: Boolean = false,
  val winnerIsP1: Boolean? = null,
  val isTie: Boolean = false,
  val elapsedSec: Float = 0f,
)

class ArcadeHoopsEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val LAUNCHER_X = 0.50f
    const val LAUNCHER_Y = 0.87f
    const val HOOP_Y = 0.30f
    const val MAX_ARROW_DEG = 34f
    const val RIM_HALF_WIDTH = 0.095f
    const val BACKBOARD_HALF_WIDTH = 0.24f
    const val FLIGHT_DURATION_SEC = 0.64f
    const val LAUNCH_COOLDOWN_SEC = 0.24f
    const val MAX_ACTIVE_BALLS = 4
  }

  private class MutableBall(
    val id: Int,
    var x: Float,
    var y: Float,
    var z: Float,
    var vx: Float,
    var vy: Float,
    var spinDeg: Float,
    val spinVel: Float,
    val isMoneyBall: Boolean,
    var phase: BallPhase = BallPhase.FLIGHT_TO_HOOP,
    var flightT: Float = 0f,
    var phaseTimer: Float = 0f,
    val startX: Float = LAUNCHER_X,
    val targetXAtHoop: Float = LAUNCHER_X,
    var alpha: Float = 1f,
  )

  private class MutablePopup(
    val id: Int,
    var x: Float,
    var y: Float,
    val text: String,
    val isGold: Boolean,
    var life: Float = 1f,
  )

  private class MutableParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float = 1f,
    val isGold: Boolean,
  )

  private class MutableCabinet {
    var score = 0
    var makes = 0
    var attempts = 0
    var swishes = 0
    var streak = 0
    var bestStreak = 0
    var shotCounter = 0
    var arrowAngleDeg = 0f
    var arrowDir = 1f
    var launchCooldown = 0f
    var netRipple = 0f
    var backboardFlash = 0f
    var rimShake = 0f
    var launchRecoil = 0f
    val balls = mutableListOf<MutableBall>()
    val popups = mutableListOf<MutablePopup>()
    val particles = mutableListOf<MutableParticle>()
  }

  private var settings = ArcadeHoopsSettings()
  private var rng = Random(System.nanoTime())
  private var nextBallId = 1
  private var nextPopupId = 1

  private val p1 = MutableCabinet()
  private val p2 = MutableCabinet()

  private var hoopX = 0.50f
  private var hoopPhase = 0f
  private var remainingSec = 60f
  private var totalSec = 60f
  private var elapsedSec = 0f
  private var matchOver = false
  private var winnerIsP1: Boolean? = null
  private var isTie = false

  // CPU shooter state
  private var cpuCooldown = 0.55f
  private var cpuAimJitterDeg = 0f

  var snapshot: ArcadeHoopsSnapshot = ArcadeHoopsSnapshot()
    private set

  fun updateLiveSettings(newSettings: ArcadeHoopsSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: ArcadeHoopsSettings) {
    settings = newSettings
    rng = Random(System.nanoTime())
    nextBallId = 1
    nextPopupId = 1
    resetCabinet(p1, startDir = 1f, startAngle = -14f)
    resetCabinet(p2, startDir = -1f, startAngle = 14f)
    hoopX = 0.50f
    hoopPhase = 0f
    totalSec = newSettings.timerOption.seconds.toFloat()
    remainingSec = totalSec
    elapsedSec = 0f
    matchOver = false
    winnerIsP1 = null
    isTie = false
    cpuCooldown = 0.65f
    cpuAimJitterDeg = rollCpuJitter()
    snapshot = buildSnapshot()
  }

  private fun resetCabinet(c: MutableCabinet, startDir: Float, startAngle: Float) {
    c.score = 0
    c.makes = 0
    c.attempts = 0
    c.swishes = 0
    c.streak = 0
    c.bestStreak = 0
    c.shotCounter = 0
    c.arrowAngleDeg = startAngle
    c.arrowDir = startDir
    c.launchCooldown = 0f
    c.netRipple = 0f
    c.backboardFlash = 0f
    c.rimShake = 0f
    c.launchRecoil = 0f
    c.balls.clear()
    c.popups.clear()
    c.particles.clear()
  }

  private fun moneyBallInterval(): Int =
    if (settings.variant == HoopsVariant.MONEY_BLITZ) 3 else 5

  private fun arrowSweepSpeed(): Float {
    val base = settings.speedTier.arrowSpeedDegPerSec
    val variantMult = if (settings.variant == HoopsVariant.MONEY_BLITZ) 1.22f else 1.0f
    val clutchMult = if (remainingSec <= 15f) 1.12f else 1.0f
    return base * variantMult * clutchMult
  }

  private fun targetXForAngle(angleDeg: Float): Float {
    val rad = angleDeg * (PI / 180.0)
    // Maps -34°..+34° cleanly across x in ~0.12..0.88 at the hoop plane
    return (LAUNCHER_X + (tan(rad) * 0.56).toFloat()).coerceIn(0.08f, 0.92f)
  }

  fun launchBall(isP1: Boolean, events: MutableList<HoopsSoundEvent>): Boolean {
    if (matchOver || remainingSec <= 0f) return false
    val cab = if (isP1) p1 else p2
    if (cab.launchCooldown > 0f) return false
    if (cab.balls.count { it.phase == BallPhase.FLIGHT_TO_HOOP } >= MAX_ACTIVE_BALLS) return false

    cab.shotCounter++
    cab.attempts++
    cab.launchCooldown = LAUNCH_COOLDOWN_SEC
    cab.launchRecoil = 1f

    val isMoney = (cab.shotCounter % moneyBallInterval()) == 0
    val targetX = targetXForAngle(cab.arrowAngleDeg)
    val spinVel = (if (cab.arrowAngleDeg >= 0f) 420f else -420f) + rng.nextFloat() * 90f - 45f

    cab.balls.add(
      MutableBall(
        id = nextBallId++,
        x = LAUNCHER_X,
        y = LAUNCHER_Y,
        z = 0f,
        vx = 0f,
        vy = 0f,
        spinDeg = rng.nextFloat() * 360f,
        spinVel = spinVel,
        isMoneyBall = isMoney,
        startX = LAUNCHER_X,
        targetXAtHoop = targetX,
      ),
    )
    events.add(HoopsSoundEvent.LAUNCH)
    return true
  }

  fun step(dt: Float, events: MutableList<HoopsSoundEvent>): Boolean {
    if (matchOver) return true

    elapsedSec += dt
    val prevRem = remainingSec
    remainingSec = (remainingSec - dt).coerceAtLeast(0f)

    // Update hoop lateral motion (identical for both players so the duel is 100% fair!)
    val shouldMoveHoop =
      settings.variant == HoopsVariant.MOVING_HOOP ||
        settings.variant == HoopsVariant.MONEY_BLITZ ||
        remainingSec <= 15f
    if (shouldMoveHoop) {
      val angularVel =
        when (settings.variant) {
          HoopsVariant.MOVING_HOOP -> if (remainingSec <= 15f) 1.55f else 1.18f
          HoopsVariant.MONEY_BLITZ -> if (remainingSec <= 15f) 1.65f else 1.25f
          HoopsVariant.CLASSIC_ARCADE -> 1.12f
        }
      val amplitude = if (settings.variant == HoopsVariant.CLASSIC_ARCADE) 0.20f else 0.23f
      hoopPhase += dt * angularVel
      hoopX = 0.50f + sin(hoopPhase) * amplitude
    } else {
      hoopX += (0.50f - hoopX) * (dt * 6f).coerceAtMost(1f)
    }

    // Update oscillating direction arrows
    val sweepSpeed = arrowSweepSpeed()
    stepArrow(p1, dt, sweepSpeed)
    stepArrow(p2, dt, sweepSpeed)

    // CPU shooter AI in 1P mode
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && remainingSec > 0.15f) {
      stepCpuShooter(dt, events)
    }

    // Step balls, popups, particles & cabinet timers
    stepCabinet(p1, dt, events)
    stepCabinet(p2, dt, events)

    // End match once timer hits 0 AND all in-flight buzzer-beater balls resolve!
    if (remainingSec <= 0f) {
      if (prevRem > 0f) {
        events.add(HoopsSoundEvent.BUZZER)
      }
      val anyInFlight =
        p1.balls.any { it.phase == BallPhase.FLIGHT_TO_HOOP || it.phase == BallPhase.RIM_RATTLE_IN } ||
          p2.balls.any { it.phase == BallPhase.FLIGHT_TO_HOOP || it.phase == BallPhase.RIM_RATTLE_IN }
      if (!anyInFlight) {
        matchOver = true
        when {
          p1.score > p2.score -> {
            winnerIsP1 = true
            isTie = false
          }
          p2.score > p1.score -> {
            winnerIsP1 = false
            isTie = false
          }
          else -> {
            winnerIsP1 = null
            isTie = true
          }
        }
      }
    }

    snapshot = buildSnapshot()
    return matchOver
  }

  private fun stepArrow(cab: MutableCabinet, dt: Float, sweepSpeed: Float) {
    cab.arrowAngleDeg += cab.arrowDir * sweepSpeed * dt
    if (cab.arrowAngleDeg >= MAX_ARROW_DEG) {
      cab.arrowAngleDeg = MAX_ARROW_DEG
      cab.arrowDir = -1f
    } else if (cab.arrowAngleDeg <= -MAX_ARROW_DEG) {
      cab.arrowAngleDeg = -MAX_ARROW_DEG
      cab.arrowDir = 1f
    }
  }

  private fun rollCpuJitter(): Float {
    val tier = settings.cpuDifficulty.level // 1..10
    val maxErrDeg = (11.5f - tier * 0.92f).coerceIn(1.6f, 11.0f)
    return (rng.nextFloat() * 2f - 1f) * maxErrDeg
  }

  private fun stepCpuShooter(dt: Float, events: MutableList<HoopsSoundEvent>) {
    cpuCooldown -= dt
    if (cpuCooldown > 0f || p2.launchCooldown > 0f) return

    // Predict where the hoop will be when the ball arrives (~0.64s later)
    val shouldMove =
      settings.variant == HoopsVariant.MOVING_HOOP ||
        settings.variant == HoopsVariant.MONEY_BLITZ ||
        remainingSec <= 15f
    val predictedHoopX =
      if (shouldMove) {
        val angularVel =
          when (settings.variant) {
            HoopsVariant.MOVING_HOOP -> if (remainingSec <= 15f) 1.55f else 1.18f
            HoopsVariant.MONEY_BLITZ -> if (remainingSec <= 15f) 1.65f else 1.25f
            HoopsVariant.CLASSIC_ARCADE -> 1.12f
          }
        val amplitude = if (settings.variant == HoopsVariant.CLASSIC_ARCADE) 0.20f else 0.23f
        val leadWeight = (0.35f + settings.cpuDifficulty.level * 0.065f).coerceIn(0.35f, 1.0f)
        0.50f + sin(hoopPhase + angularVel * FLIGHT_DURATION_SEC * leadWeight) * amplitude
      } else {
        hoopX
      }

    val aimedX = targetXForAngle(p2.arrowAngleDeg)
    val desiredX = (predictedHoopX + cpuAimJitterDeg * 0.0085f).coerceIn(0.15f, 0.85f)
    val tolerance = (0.042f - settings.cpuDifficulty.level * 0.0022f).coerceIn(0.018f, 0.042f)

    if (abs(aimedX - desiredX) <= tolerance) {
      if (launchBall(isP1 = false, events = events)) {
        val baseDelay = (1.10f - settings.cpuDifficulty.level * 0.072f).coerceIn(0.34f, 1.05f)
        cpuCooldown = baseDelay + rng.nextFloat() * 0.22f
        cpuAimJitterDeg = rollCpuJitter()
      }
    }
  }

  private fun stepCabinet(cab: MutableCabinet, dt: Float, events: MutableList<HoopsSoundEvent>) {
    if (cab.launchCooldown > 0f) cab.launchCooldown = (cab.launchCooldown - dt).coerceAtLeast(0f)
    if (cab.netRipple > 0f) cab.netRipple = (cab.netRipple - dt * 2.4f).coerceAtLeast(0f)
    if (cab.backboardFlash > 0f) cab.backboardFlash = (cab.backboardFlash - dt * 3.8f).coerceAtLeast(0f)
    if (cab.rimShake > 0f) cab.rimShake = (cab.rimShake - dt * 4.5f).coerceAtLeast(0f)
    if (cab.launchRecoil > 0f) cab.launchRecoil = (cab.launchRecoil - dt * 6.0f).coerceAtLeast(0f)

    val clutchActive = remainingSec <= 15f
    val ballIter = cab.balls.iterator()
    while (ballIter.hasNext()) {
      val b = ballIter.next()
      b.spinDeg = (b.spinDeg + b.spinVel * dt) % 360f

      when (b.phase) {
        BallPhase.FLIGHT_TO_HOOP -> {
          b.flightT += dt / FLIGHT_DURATION_SEC
          val t = b.flightT.coerceIn(0f, 1f)
          b.z = t
          b.x = b.startX + (b.targetXAtHoop - b.startX) * t
          // High arcade shooting arc peaking near y = 0.105f around t = 0.58 and descending into HOOP_Y at t = 1f
          val linearY = LAUNCHER_Y + (HOOP_Y - LAUNCHER_Y) * t
          val arcLift = 4f * t * (1f - t) * 0.34f
          b.y = linearY - arcLift

          if (b.flightT >= 1f) {
            resolveArrivalAtHoop(cab, b, clutchActive, events)
          }
        }

        BallPhase.SWISH_DROP -> {
          b.phaseTimer += dt
          b.x += (hoopX - b.x) * (dt * 12f).coerceAtMost(1f)
          b.vy += 2.6f * dt
          b.y += b.vy * dt
          b.z = 1.06f
          b.alpha = (1f - (b.phaseTimer - 0.24f) / 0.28f).coerceIn(0f, 1f)
          if (b.phaseTimer >= 0.52f || b.y > 0.72f) ballIter.remove()
        }

        BallPhase.RIM_RATTLE_IN -> {
          b.phaseTimer += dt
          if (b.phaseTimer < 0.16f) {
            // Brief hop off the rim/backboard before falling cleanly into the hoop
            val hopT = b.phaseTimer / 0.16f
            b.x += (hoopX - b.x) * (dt * 10f).coerceAtMost(1f)
            b.y = HOOP_Y - sin(hopT * PI.toFloat()) * 0.055f
          } else {
            b.x += (hoopX - b.x) * (dt * 12f).coerceAtMost(1f)
            b.vy += 2.5f * dt
            b.y += b.vy * dt
            b.z = 1.06f
            b.alpha = (1f - (b.phaseTimer - 0.38f) / 0.26f).coerceIn(0f, 1f)
            if (b.phaseTimer >= 0.64f || b.y > 0.72f) ballIter.remove()
          }
        }

        BallPhase.BOUNCE_OUT -> {
          b.phaseTimer += dt
          b.x += b.vx * dt
          b.vy += 2.3f * dt
          b.y += b.vy * dt
          b.z = (b.z - dt * 0.35f).coerceAtLeast(0.45f)
          b.alpha = (1f - (b.phaseTimer - 0.28f) / 0.32f).coerceIn(0f, 1f)
          if (b.phaseTimer >= 0.62f || b.y > 0.92f) ballIter.remove()
        }
      }
    }

    val popIter = cab.popups.iterator()
    while (popIter.hasNext()) {
      val p = popIter.next()
      p.y -= dt * 0.14f
      p.life -= dt * 1.15f
      if (p.life <= 0f) popIter.remove()
    }

    val partIter = cab.particles.iterator()
    while (partIter.hasNext()) {
      val pt = partIter.next()
      pt.x += pt.vx * dt
      pt.vy += 1.4f * dt
      pt.y += pt.vy * dt
      pt.life -= dt * 1.9f
      if (pt.life <= 0f) partIter.remove()
    }
  }

  private fun resolveArrivalAtHoop(
    cab: MutableCabinet,
    b: MutableBall,
    clutchActive: Boolean,
    events: MutableList<HoopsSoundEvent>,
  ) {
    val dx = b.x - hoopX
    val absDx = abs(dx)

    when {
      absDx <= RIM_HALF_WIDTH * 0.56f -> {
        // Clean SWISH!
        b.phase = BallPhase.SWISH_DROP
        b.vy = 0.28f
        b.z = 1.05f
        cab.makes++
        cab.swishes++
        cab.streak++
        if (cab.streak > cab.bestStreak) cab.bestStreak = cab.streak
        cab.netRipple = 1.0f

        val basePts = 3 // 2 base + 1 swish bonus
        val moneyPts = if (b.isMoneyBall) basePts * 2 else basePts
        val streakBonus = if (cab.streak >= 3) 1 else 0
        val clutchBonus = if (clutchActive) 1 else 0
        val total = moneyPts + streakBonus + clutchBonus
        cab.score += total

        val label =
          when {
            b.isMoneyBall -> "MONEY SWISH +$total!"
            cab.streak >= 3 -> "ON FIRE +$total!"
            else -> "SWISH +$total!"
          }
        spawnPopup(cab, hoopX, HOOP_Y - 0.06f, label, isGold = true)
        spawnCelebrationParticles(cab, hoopX, HOOP_Y + 0.03f, count = 14, isGold = true)
        events.add(HoopsSoundEvent.SWISH)
      }

      absDx <= RIM_HALF_WIDTH * 0.94f -> {
        // Bank / Rim rattle-in basket!
        b.phase = BallPhase.RIM_RATTLE_IN
        b.vy = 0.16f
        b.z = 1.02f
        cab.makes++
        cab.streak++
        if (cab.streak > cab.bestStreak) cab.bestStreak = cab.streak
        cab.netRipple = 0.80f
        cab.rimShake = 0.75f
        cab.backboardFlash = 0.75f

        val basePts = 2
        val moneyPts = if (b.isMoneyBall) basePts * 2 else basePts
        val streakBonus = if (cab.streak >= 3) 1 else 0
        val clutchBonus = if (clutchActive) 1 else 0
        val total = moneyPts + streakBonus + clutchBonus
        cab.score += total

        val label =
          when {
            b.isMoneyBall -> "MONEY +$total!"
            cab.streak >= 3 -> "HOT +$total!"
            else -> "+$total"
          }
        spawnPopup(cab, hoopX, HOOP_Y - 0.05f, label, isGold = b.isMoneyBall || cab.streak >= 3)
        spawnCelebrationParticles(cab, hoopX, HOOP_Y + 0.02f, count = 9, isGold = b.isMoneyBall)
        events.add(HoopsSoundEvent.BASKET_BANK)
      }

      absDx <= RIM_HALF_WIDTH * 1.55f -> {
        // Rim lip clank out!
        b.phase = BallPhase.BOUNCE_OUT
        b.vx = (if (dx >= 0f) 0.42f else -0.42f) + rng.nextFloat() * 0.12f - 0.06f
        b.vy = -0.36f
        cab.streak = 0
        cab.rimShake = 1.0f
        spawnPopup(cab, b.x, HOOP_Y - 0.04f, "RIM OUT", isGold = false)
        events.add(HoopsSoundEvent.RIM_CLANK)
      }

      absDx <= BACKBOARD_HALF_WIDTH -> {
        // Backboard glass brick rebound
        b.phase = BallPhase.BOUNCE_OUT
        b.vx = (if (dx >= 0f) 0.25f else -0.25f)
        b.vy = -0.22f
        cab.streak = 0
        cab.backboardFlash = 1.0f
        events.add(HoopsSoundEvent.BACKBOARD_THUD)
      }

      else -> {
        // Wide miss / airball
        b.phase = BallPhase.BOUNCE_OUT
        b.vx = if (dx >= 0f) 0.16f else -0.16f
        b.vy = 0.08f
        cab.streak = 0
      }
    }
  }

  private fun spawnPopup(cab: MutableCabinet, x: Float, y: Float, text: String, isGold: Boolean) {
    cab.popups.add(MutablePopup(nextPopupId++, x.coerceIn(0.18f, 0.82f), y, text, isGold))
  }

  private fun spawnCelebrationParticles(
    cab: MutableCabinet,
    cx: Float,
    cy: Float,
    count: Int,
    isGold: Boolean,
  ) {
    repeat(count) {
      val ang = rng.nextFloat() * (2f * PI.toFloat())
      val spd = 0.22f + rng.nextFloat() * 0.42f
      cab.particles.add(
        MutableParticle(
          x = cx,
          y = cy,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd - 0.18f,
          life = 0.7f + rng.nextFloat() * 0.3f,
          isGold = isGold || (it % 2 == 0),
        ),
      )
    }
  }

  private fun buildCabinetSnapshot(cab: MutableCabinet): HoopsCabinetState {
    val interval = moneyBallInterval()
    val nextShotNum = cab.shotCounter + 1
    val nextMoney = (nextShotNum % interval) == 0
    val remToMoney = interval - (nextShotNum % interval)
    return HoopsCabinetState(
      score = cab.score,
      makes = cab.makes,
      attempts = cab.attempts,
      swishes = cab.swishes,
      streak = cab.streak,
      bestStreak = cab.bestStreak,
      hoopX = hoopX,
      arrowAngleDeg = cab.arrowAngleDeg,
      nextIsMoneyBall = nextMoney,
      shotsUntilMoney = if (nextMoney) 0 else remToMoney,
      launchCooldownFrac = (cab.launchCooldown / LAUNCH_COOLDOWN_SEC).coerceIn(0f, 1f),
      netRipple = cab.netRipple,
      backboardFlash = cab.backboardFlash,
      rimShake = cab.rimShake,
      launchRecoil = cab.launchRecoil,
      balls =
        cab.balls.map { b ->
          val scale = (1.0f - b.z.coerceIn(0f, 1f) * 0.36f).coerceIn(0.60f, 1.05f)
          HoopsBallState(
            id = b.id,
            x = b.x,
            y = b.y,
            z = b.z,
            scale = scale,
            spinDeg = b.spinDeg,
            isMoneyBall = b.isMoneyBall,
            phase = b.phase,
            alpha = b.alpha,
          )
        },
      popups =
        cab.popups.map { p ->
          HoopsPopup(p.id, p.x, p.y, p.text, p.isGold, p.life.coerceIn(0f, 1f))
        },
      particles =
        cab.particles.map { pt ->
          HoopsParticle(pt.x, pt.y, pt.vx, pt.vy, pt.life.coerceIn(0f, 1f), pt.isGold)
        },
    )
  }

  private fun buildSnapshot(): ArcadeHoopsSnapshot =
    ArcadeHoopsSnapshot(
      p1 = buildCabinetSnapshot(p1),
      p2 = buildCabinetSnapshot(p2),
      remainingSec = remainingSec,
      totalSec = totalSec,
      isClutchTime = remainingSec <= 15f && remainingSec > 0f,
      winnerIsP1 = winnerIsP1,
      isTie = isTie,
      elapsedSec = elapsedSec,
    )
}
