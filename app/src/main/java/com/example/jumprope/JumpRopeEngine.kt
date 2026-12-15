package com.example.jumprope

import com.example.model.GameMode
import com.example.model.JumpRopeSettings
import com.example.model.JumpRopeVariant
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class RopeTwistState {
  NORMAL,
  SURGE_FAST,
  REVERSE_WARNING,
}

enum class JumpRopeSoundEvent {
  ROPE_WHOOSH,
  JUMP_LAUNCH,
  JUMP_CLEAR,
  PERFECT_JUMP,
  TWIST_ALERT,
  ROPE_TRIP,
  PLAYER_ELIMINATED,
}

data class RopeJumperSnapshot(
  val isP1: Boolean,
  val heightY: Float,
  val isGrounded: Boolean,
  val lives: Int,
  val jumpsCleared: Int,
  val perfectCount: Int,
  val streak: Int,
  val score: Int,
  val invulnAlpha: Float,
  val calloutText: String,
  val calloutGood: Boolean,
  val calloutAlpha: Float,
  val alive: Boolean,
)

data class JumpRopeSnapshot(
  val variant: JumpRopeVariant = JumpRopeVariant.DOUBLE_DUTCH_TWIST,
  val elapsedSec: Float = 0f,
  val ropePhaseRad: Float = 0f,
  val ropeHeightNorm: Float = 1f, // -1 = bottom floor sweep, +1 = high overhead
  val ropeInFront: Boolean = false,
  val ropeDirection: Int = 1,
  val currentRpm: Float = 72f,
  val twistState: RopeTwistState = RopeTwistState.NORMAL,
  val bannerText: String = "TAP JUMP BEFORE THE ROPE SWEEPS!",
  val p1: RopeJumperSnapshot = emptyJumper(true),
  val p2: RopeJumperSnapshot = emptyJumper(false),
  val winnerIsP1: Boolean? = null,
) {
  companion object {
    private fun emptyJumper(isP1: Boolean) =
      RopeJumperSnapshot(
        isP1 = isP1,
        heightY = 0f,
        isGrounded = true,
        lives = 3,
        jumpsCleared = 0,
        perfectCount = 0,
        streak = 0,
        score = 0,
        invulnAlpha = 0f,
        calloutText = "",
        calloutGood = true,
        calloutAlpha = 0f,
        alive = true,
      )
  }
}

private class JumperState(val isP1: Boolean) {
  var heightY: Float = 0f
  var vy: Float = 0f
  var jumpBufferTimer: Float = 0f
  var lives: Int = 3
  var jumpsCleared: Int = 0
  var perfectCount: Int = 0
  var streak: Int = 0
  var bestStreak: Int = 0
  var score: Int = 0
  var invulnTimer: Float = 0f
  var calloutText: String = ""
  var calloutGood: Boolean = true
  var calloutTimer: Float = 0f
  var alive: Boolean = true
  var clearedThisSweep: Boolean = false

  // CPU planner per revolution
  var cpuScheduledReactionOffset: Float = 0f
  var cpuTriggeredThisRev: Boolean = false
}

class JumpRopeEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val JUMP_VELOCITY = 2.75f
    const val GRAVITY = -11.4f
    const val CLEAR_MIN_HEIGHT = 0.14f
    const val PERFECT_MAX_HEIGHT = 0.46f
    const val INVULN_DURATION = 0.85f
    const val JUMP_BUFFER_SEC = 0.11f
    private const val TWO_PI = (2.0 * PI).toFloat()
  }

  private var settings = JumpRopeSettings()
  private var rng = Random(2026L)

  private var p1 = JumperState(true)
  private var p2 = JumperState(false)

  private var elapsedSec: Float = 0f
  // Phase convention:
  // phase = 0 -> overhead (+1)
  // phase = PI -> bottom floor sweep (-1)
  // Using cos(phase): +1 at 0, 0 at PI/2 (descending front), -1 at PI (bottom floor), 0 at 3PI/2 (rising back)
  private var ropePhaseRad: Float = 0.45f
  private var ropeDirection: Int = 1 // +1 forward, -1 reverse
  private var currentRpm: Float = 72f
  private var revolutionsCompleted: Int = 0
  private var twistState: RopeTwistState = RopeTwistState.NORMAL
  private var twistTimer: Float = 0f
  private var bannerText: String = "TAP JUMP BEFORE THE ROPE SWEEPS!"
  private var whooshFiredThisRev: Boolean = false
  private var sweepCheckedThisRev: Boolean = false
  private var winnerIsP1: Boolean? = null

  var snapshot: JumpRopeSnapshot = JumpRopeSnapshot()
    private set

  fun resetMatch(newSettings: JumpRopeSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    elapsedSec = 0f
    ropePhaseRad = 0.45f
    ropeDirection = 1
    currentRpm = newSettings.tempo.startRpm
    revolutionsCompleted = 0
    twistState = RopeTwistState.NORMAL
    twistTimer = 0f
    bannerText = "TAP JUMP BEFORE THE ROPE SWEEPS!"
    whooshFiredThisRev = false
    sweepCheckedThisRev = false
    winnerIsP1 = null

    p1 = JumperState(true).apply { lives = newSettings.startingLives }
    p2 = JumperState(false).apply { lives = newSettings.startingLives }
    scheduleCpuJump(p2)
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: JumpRopeSettings) {
    settings = newSettings
  }

  fun requestJump(isP1: Boolean) {
    if (winnerIsP1 != null) return
    val j = if (isP1) p1 else p2
    if (!j.alive) return
    j.jumpBufferTimer = JUMP_BUFFER_SEC
  }

  /**
   * Advances jump rope physics by dt seconds. Returns true if match is decided.
   */
  fun step(dt: Float, events: MutableList<JumpRopeSoundEvent>? = null): Boolean {
    if (winnerIsP1 != null) return true

    elapsedSec += dt

    // Step twist state timers
    if (twistTimer > 0f) {
      twistTimer -= dt
      if (twistTimer <= 0f) {
        if (twistState == RopeTwistState.REVERSE_WARNING) {
          ropeDirection = -ropeDirection
          bannerText = if (ropeDirection < 0) "REVERSE SPIN!" else "FORWARD SPIN!"
          events?.add(GateSoundHelper.twistAlert())
        } else {
          bannerText = "KEEP JUMPING!"
        }
        twistState = RopeTwistState.NORMAL
      }
    }

    // Smooth RPM acceleration
    val rampRate = 1.65f + (revolutionsCompleted * 0.04f)
    val baseRpm = (settings.tempo.startRpm + elapsedSec * rampRate).coerceAtMost(settings.tempo.maxRpm)
    val effectiveRpm =
      when (twistState) {
        RopeTwistState.SURGE_FAST -> (baseRpm * 1.24f).coerceAtMost(settings.tempo.maxRpm + 22f)
        RopeTwistState.REVERSE_WARNING -> baseRpm * 0.88f
        RopeTwistState.NORMAL -> baseRpm
      }
    currentRpm = effectiveRpm

    // CPU AI evaluation before updating phase
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && p2.alive) {
      updateCpuLogic(p2, effectiveRpm)
    }

    // Advance jumpers vertically
    stepJumperPhysics(p1, dt, events)
    stepJumperPhysics(p2, dt, events)

    // Advance rope phase
    val omega = (effectiveRpm / 60f) * TWO_PI * ropeDirection
    val prevPhase = ropePhaseRad
    ropePhaseRad += omega * dt

    // Wrap [0, 2*PI) and detect new revolution boundaries
    if (ropePhaseRad >= TWO_PI) {
      ropePhaseRad -= TWO_PI
      onNewRevolution(events)
    } else if (ropePhaseRad < 0f) {
      ropePhaseRad += TWO_PI
      onNewRevolution(events)
    }

    // Whoosh sound when rope approaches ground (phase passing PI/2 or 3PI/2 downward)
    val distFromBottom = abs(ropePhaseRad - PI.toFloat())
    if (!whooshFiredThisRev && distFromBottom < 1.1f && distFromBottom > 0.35f) {
      whooshFiredThisRev = true
      events?.add(JumpRopeSoundEvent.ROPE_WHOOSH)
    }

    // Detect crossing PI (bottom sweep!)
    val crossedBottom =
      if (ropeDirection > 0) {
        prevPhase < PI.toFloat() && ropePhaseRad >= PI.toFloat()
      } else {
        prevPhase > PI.toFloat() && ropePhaseRad <= PI.toFloat()
      }

    if (crossedBottom && !sweepCheckedThisRev) {
      sweepCheckedThisRev = true
      evaluateRopeSweep(p1, events)
      evaluateRopeSweep(p2, events)
    }

    // Check Last One Standing
    if (!p1.alive && p2.alive) {
      winnerIsP1 = false
      bannerText = "${if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"} IS LAST JUMPER STANDING!"
      publishSnapshot()
      return true
    }
    if (!p2.alive && p1.alive) {
      winnerIsP1 = true
      bannerText = "PLAYER 1 IS LAST JUMPER STANDING!"
      publishSnapshot()
      return true
    }
    if (!p1.alive && !p2.alive) {
      winnerIsP1 = p1.score >= p2.score
      bannerText = "DOUBLE TRIP! HIGHEST SCORE WINS!"
      publishSnapshot()
      return true
    }

    publishSnapshot()
    return false
  }

  private object GateSoundHelper {
    fun twistAlert() = JumpRopeSoundEvent.TWIST_ALERT
  }

  private fun onNewRevolution(events: MutableList<JumpRopeSoundEvent>?) {
    revolutionsCompleted++
    whooshFiredThisRev = false
    sweepCheckedThisRev = false
    p1.clearedThisSweep = false
    p2.clearedThisSweep = false
    p2.cpuTriggeredThisRev = false
    scheduleCpuJump(p2)

    if (settings.variant == JumpRopeVariant.DOUBLE_DUTCH_TWIST && revolutionsCompleted > 2 && revolutionsCompleted % 5 == 0) {
      val roll = rng.nextFloat()
      if (roll < 0.52f) {
        twistState = RopeTwistState.REVERSE_WARNING
        twistTimer = 0.42f
        bannerText = "WATCH OUT — SPIN REVERSING!"
        events?.add(JumpRopeSoundEvent.TWIST_ALERT)
      } else {
        twistState = RopeTwistState.SURGE_FAST
        twistTimer = 2.2f
        bannerText = "SPEED SURGE!"
        events?.add(JumpRopeSoundEvent.TWIST_ALERT)
      }
    }
  }

  private fun stepJumperPhysics(
    j: JumperState,
    dt: Float,
    events: MutableList<JumpRopeSoundEvent>?,
  ) {
    if (j.invulnTimer > 0f) j.invulnTimer = (j.invulnTimer - dt).coerceAtLeast(0f)
    if (j.calloutTimer > 0f) j.calloutTimer = (j.calloutTimer - dt).coerceAtLeast(0f)
    if (j.jumpBufferTimer > 0f) j.jumpBufferTimer = (j.jumpBufferTimer - dt).coerceAtLeast(0f)

    if (j.heightY <= 0.001f && j.vy <= 0f && j.jumpBufferTimer > 0f && j.alive) {
      j.vy = JUMP_VELOCITY
      j.heightY = 0.01f
      j.jumpBufferTimer = 0f
      events?.add(JumpRopeSoundEvent.JUMP_LAUNCH)
    }

    if (j.heightY > 0f || j.vy > 0f) {
      j.heightY += j.vy * dt
      j.vy += GRAVITY * dt
      if (j.heightY <= 0f) {
        j.heightY = 0f
        j.vy = 0f
      }
    }
  }

  private fun evaluateRopeSweep(
    j: JumperState,
    events: MutableList<JumpRopeSoundEvent>?,
  ) {
    if (!j.alive || j.clearedThisSweep) return
    j.clearedThisSweep = true

    if (j.heightY >= CLEAR_MIN_HEIGHT) {
      j.jumpsCleared++
      j.streak++
      if (j.streak > j.bestStreak) j.bestStreak = j.streak
      val isPerfect = j.heightY <= PERFECT_MAX_HEIGHT && j.vy <= 0.45f
      if (isPerfect) {
        j.perfectCount++
        j.score += 20 + j.streak * 2
        j.calloutText = "PERFECT!"
        j.calloutGood = true
        j.calloutTimer = 0.65f
        events?.add(JumpRopeSoundEvent.PERFECT_JUMP)
      } else {
        j.score += 10 + j.streak
        j.calloutText = "+1"
        j.calloutGood = true
        j.calloutTimer = 0.45f
        events?.add(JumpRopeSoundEvent.JUMP_CLEAR)
      }
    } else if (j.invulnTimer <= 0f) {
      // Tripped on rope!
      j.lives = (j.lives - 1).coerceAtLeast(0)
      j.streak = 0
      j.invulnTimer = INVULN_DURATION
      j.calloutText = if (j.lives <= 0) "OUT!" else "TRIP! -1 ♥"
      j.calloutGood = false
      j.calloutTimer = 0.78f
      events?.add(JumpRopeSoundEvent.ROPE_TRIP)
      if (j.lives <= 0) {
        j.alive = false
        events?.add(JumpRopeSoundEvent.PLAYER_ELIMINATED)
      }
    }
  }

  private fun scheduleCpuJump(cpu: JumperState) {
    val jitterSpan = settings.cpuDifficulty.lerp(0.24f, 0.025f)
    val errorRate = settings.cpuDifficulty.lerp(0.28f, 0.015f)
    val missThisRev = rng.nextFloat() < errorRate && revolutionsCompleted >= 2
    cpu.cpuScheduledReactionOffset =
      if (missThisRev) {
        // Jump noticeably too late or too early
        if (rng.nextBoolean()) -0.45f else 0.55f
      } else {
        (rng.nextFloat() * 2f - 1f) * jitterSpan
      }
  }

  private fun updateCpuLogic(cpu: JumperState, rpm: Float) {
    if (cpu.cpuTriggeredThisRev) return
    val omega = (rpm / 60f) * TWO_PI
    // Optimal time to jump before reaching PI is ~0.22s (mid-peak during sweep)
    val desiredLeadRad = (0.21f * omega).coerceIn(0.32f, 1.45f)
    val targetPhase =
      if (ropeDirection > 0) {
        PI.toFloat() - desiredLeadRad + cpu.cpuScheduledReactionOffset
      } else {
        PI.toFloat() + desiredLeadRad - cpu.cpuScheduledReactionOffset
      }

    val shouldTrigger =
      if (ropeDirection > 0) {
        ropePhaseRad >= targetPhase && ropePhaseRad < PI.toFloat() + 0.35f
      } else {
        ropePhaseRad <= targetPhase && ropePhaseRad > PI.toFloat() - 0.35f
      }

    if (shouldTrigger) {
      cpu.cpuTriggeredThisRev = true
      requestJump(isP1 = false)
    }
  }

  private fun toSnapshot(j: JumperState): RopeJumperSnapshot {
    return RopeJumperSnapshot(
      isP1 = j.isP1,
      heightY = j.heightY,
      isGrounded = j.heightY <= 0.005f,
      lives = j.lives,
      jumpsCleared = j.jumpsCleared,
      perfectCount = j.perfectCount,
      streak = j.streak,
      score = j.score,
      invulnAlpha = (j.invulnTimer / INVULN_DURATION).coerceIn(0f, 1f),
      calloutText = j.calloutText,
      calloutGood = j.calloutGood,
      calloutAlpha = (j.calloutTimer / 0.72f).coerceIn(0f, 1f),
      alive = j.alive,
    )
  }

  private fun publishSnapshot() {
    val heightNorm = cos(ropePhaseRad) // +1 overhead, -1 floor
    val inFront = sin(ropePhaseRad) >= 0f
    snapshot =
      JumpRopeSnapshot(
        variant = settings.variant,
        elapsedSec = elapsedSec,
        ropePhaseRad = ropePhaseRad,
        ropeHeightNorm = heightNorm,
        ropeInFront = inFront,
        ropeDirection = ropeDirection,
        currentRpm = currentRpm,
        twistState = twistState,
        bannerText = bannerText,
        p1 = toSnapshot(p1),
        p2 = toSnapshot(p2),
        winnerIsP1 = winnerIsP1,
      )
  }
}
