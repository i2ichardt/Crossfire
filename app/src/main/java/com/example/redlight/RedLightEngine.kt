package com.example.redlight

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.RedLightSettings
import com.example.model.RedLightVariant
import kotlin.math.abs
import kotlin.random.Random

enum class LightState {
  GREEN,
  AMBER,
  RED,
  ROUND_OVER,
}

enum class RedLightSoundEvent {
  GREEN_LIGHT,
  YELLOW_WARN,
  RED_SNAP,
  PLAYER_CAUGHT,
  ROUND_WON,
}

data class RedLightSnapshot(
  val lightState: LightState = LightState.GREEN,
  val roundNumber: Int = 1,
  val p1Rounds: Int = 0,
  val p2Rounds: Int = 0,
  val p1Progress: Float = 0f,
  val p2Progress: Float = 0f,
  val p1Speed: Float = 0f,
  val p2Speed: Float = 0f,
  val p1Holding: Boolean = false,
  val p2Holding: Boolean = false,
  val p1StunTimer: Float = 0f,
  val p2StunTimer: Float = 0f,
  val p1CaughtFlash: Float = 0f,
  val p2CaughtFlash: Float = 0f,
  val caughtCountTotal: Int = 0,
  val scanSweepPhase: Float = 0f,
  val statusBanner: String = "HOLD TO SPRINT!",
  val winnerIsP1: Boolean? = null,
)

class RedLightEngine(initialSettings: RedLightSettings = RedLightSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    private const val MAX_SPRINT_SPEED = 0.23f
    private const val ACCEL = 0.92f
    private const val BRAKE_DECEL = 1.65f
    private const val RED_GRACE_SEC = 0.16f
    private const val MOVE_THRESHOLD = 0.042f
    private const val KNOCKBACK_PENALTY = 0.28f
    private const val STUN_DURATION = 0.75f
  }

  private var settings = initialSettings
  private var lightState = LightState.GREEN
  private var stateTimer = 2.0f
  private var redGraceTimer = 0f
  private var roundOverTimer = 0f

  private var roundNumber = 1
  private var p1Rounds = 0
  private var p2Rounds = 0

  private var p1Progress = 0f
  private var p2Progress = 0f
  private var p1Speed = 0f
  private var p2Speed = 0f
  private var p1Holding = false
  private var p2Holding = false
  private var p1Stun = 0f
  private var p2Stun = 0f
  private var p1CaughtFlash = 0f
  private var p2CaughtFlash = 0f
  private var caughtCountTotal = 0
  private var scanSweepPhase = 0f
  private var statusBanner = "GREEN LIGHT — SPRINT!"
  private var winnerIsP1: Boolean? = null

  private var cpuReactDelay = 0.18f
  private var cpuWillMistake = false
  private var cpuMistakeTimer = 0f

  private val rng = Random(System.nanoTime())

  var snapshot: RedLightSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: RedLightSettings) {
    settings = newSettings
    publish()
  }

  fun resetMatch(newSettings: RedLightSettings = settings) {
    settings = newSettings
    roundNumber = 1
    p1Rounds = 0
    p2Rounds = 0
    caughtCountTotal = 0
    winnerIsP1 = null
    startRound()
    publish()
  }

  private fun startRound() {
    p1Progress = 0f
    p2Progress = 0f
    p1Speed = 0f
    p2Speed = 0f
    p1Holding = false
    p2Holding = false
    p1Stun = 0f
    p2Stun = 0f
    p1CaughtFlash = 0f
    p2CaughtFlash = 0f
    enterGreenLight(emitList = null)
  }

  fun setHolding(isP1: Boolean, held: Boolean) {
    if (winnerIsP1 != null || lightState == LightState.ROUND_OVER) return
    if (isP1) p1Holding = held else p2Holding = held
    publish()
  }

  private fun enterGreenLight(emitList: MutableList<RedLightSoundEvent>?) {
    lightState = LightState.GREEN
    val fast = settings.variant == RedLightVariant.FAKEOUT_FRENZY
    stateTimer = if (fast) 1.05f + rng.nextFloat() * 1.45f else 1.45f + rng.nextFloat() * 1.85f
    statusBanner = "GREEN LIGHT — HOLD TO SPRINT!"
    cpuWillMistake = false
    emitList?.add(RedLightSoundEvent.GREEN_LIGHT)
  }

  private fun enterAmberLight(emitList: MutableList<RedLightSoundEvent>?) {
    lightState = LightState.AMBER
    val fast = settings.variant == RedLightVariant.FAKEOUT_FRENZY
    stateTimer = if (fast) 0.25f + rng.nextFloat() * 0.18f else 0.40f + rng.nextFloat() * 0.20f
    statusBanner = "WATCH OUT — FREEZE SOON!"
    cpuReactDelay =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.28f + rng.nextFloat() * 0.22f
        CpuDifficulty.CHALLENGER -> 0.16f + rng.nextFloat() * 0.14f
        CpuDifficulty.ACE -> 0.08f + rng.nextFloat() * 0.09f
      }
    cpuWillMistake =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> rng.nextFloat() < 0.26f
        CpuDifficulty.CHALLENGER -> rng.nextFloat() < 0.10f
        CpuDifficulty.ACE -> rng.nextFloat() < 0.03f
      }
    cpuMistakeTimer = 0.22f
    emitList?.add(RedLightSoundEvent.YELLOW_WARN)
  }

  private fun enterRedLight(emitList: MutableList<RedLightSoundEvent>?) {
    lightState = LightState.RED
    redGraceTimer = RED_GRACE_SEC
    stateTimer = 1.15f + rng.nextFloat() * 1.05f
    scanSweepPhase = 0f
    statusBanner = "RED LIGHT — DON'T MOVE!"
    emitList?.add(RedLightSoundEvent.RED_SNAP)
  }

  private fun awardRound(p1Won: Boolean, reason: String, events: MutableList<RedLightSoundEvent>) {
    if (p1Won) p1Rounds++ else p2Rounds++
    lightState = LightState.ROUND_OVER
    roundOverTimer = 1.25f
    p1Holding = false
    p2Holding = false
    statusBanner = reason
    events.add(RedLightSoundEvent.ROUND_WON)
    if (p1Rounds >= settings.targetRounds) {
      winnerIsP1 = true
    } else if (p2Rounds >= settings.targetRounds) {
      winnerIsP1 = false
    }
  }

  fun step(dt: Float, events: MutableList<RedLightSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    p1CaughtFlash = (p1CaughtFlash - dt).coerceAtLeast(0f)
    p2CaughtFlash = (p2CaughtFlash - dt).coerceAtLeast(0f)

    if (lightState == LightState.ROUND_OVER) {
      roundOverTimer -= dt
      if (roundOverTimer <= 0f) {
        roundNumber++
        startRound()
      }
      publish()
      return winnerIsP1 != null
    }

    // CPU Runner AI
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      p2Holding =
        when (lightState) {
          LightState.GREEN -> p2Stun <= 0f
          LightState.AMBER -> {
            cpuReactDelay -= dt
            cpuReactDelay > 0f && p2Stun <= 0f
          }
          LightState.RED -> {
            if (cpuWillMistake && cpuMistakeTimer > 0f) {
              cpuMistakeTimer -= dt
              true
            } else {
              false
            }
          }
          LightState.ROUND_OVER -> false
        }
    }

    // Light state timer progression
    stateTimer -= dt
    when (lightState) {
      LightState.GREEN -> {
        if (stateTimer <= 0f) enterAmberLight(events)
      }
      LightState.AMBER -> {
        if (stateTimer <= 0f) {
          val doFakeout = settings.variant == RedLightVariant.FAKEOUT_FRENZY && rng.nextFloat() < 0.30f
          if (doFakeout) enterGreenLight(events) else enterRedLight(events)
        }
      }
      LightState.RED -> {
        scanSweepPhase += dt * 4.2f
        redGraceTimer = (redGraceTimer - dt).coerceAtLeast(0f)
        if (stateTimer <= 0f) enterGreenLight(events)
      }
      LightState.ROUND_OVER -> Unit
    }

    // Advance P1 and P2 movement with inertia
    val speedMult = if (settings.variant == RedLightVariant.FAKEOUT_FRENZY) 1.18f else 1.0f
    val maxSpd = MAX_SPRINT_SPEED * speedMult

    p1Stun = (p1Stun - dt).coerceAtLeast(0f)
    p2Stun = (p2Stun - dt).coerceAtLeast(0f)

    p1Speed =
      if (p1Stun <= 0f && p1Holding) {
        (p1Speed + ACCEL * speedMult * dt).coerceAtMost(maxSpd)
      } else {
        (p1Speed - BRAKE_DECEL * dt).coerceAtLeast(0f)
      }

    p2Speed =
      if (p2Stun <= 0f && p2Holding) {
        (p2Speed + ACCEL * speedMult * dt).coerceAtMost(maxSpd)
      } else {
        (p2Speed - BRAKE_DECEL * dt).coerceAtLeast(0f)
      }

    p1Progress = (p1Progress + p1Speed * dt).coerceIn(0f, 1f)
    p2Progress = (p2Progress + p2Speed * dt).coerceIn(0f, 1f)

    // Check finish line first
    if (p1Progress >= 1f && p2Progress >= 1f) {
      awardRound(p1Won = true, reason = "PHOTO FINISH — P1 CROSSES FIRST!", events = events)
      publish()
      return winnerIsP1 != null
    } else if (p1Progress >= 1f) {
      awardRound(p1Won = true, reason = "P1 REACHED THE FINISH LINE!", events = events)
      publish()
      return winnerIsP1 != null
    } else if (p2Progress >= 1f) {
      val name = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      awardRound(p1Won = false, reason = "$name REACHED THE FINISH LINE!", events = events)
      publish()
      return winnerIsP1 != null
    }

    // Check RED LIGHT motion detection after reaction grace window
    if (lightState == LightState.RED && redGraceTimer <= 0f) {
      val p1Moving = p1Stun <= 0f && (p1Holding || abs(p1Speed) > MOVE_THRESHOLD)
      val p2Moving = p2Stun <= 0f && (p2Holding || abs(p2Speed) > MOVE_THRESHOLD)

      if (settings.variant == RedLightVariant.SUDDEN_OUT) {
        when {
          p1Moving && p2Moving -> {
            caughtCountTotal += 2
            p1CaughtFlash = 0.6f
            p2CaughtFlash = 0.6f
            p1Stun = STUN_DURATION
            p2Stun = STUN_DURATION
            events.add(RedLightSoundEvent.PLAYER_CAUGHT)
            statusBanner = "BOTH TWITCHED — KEEP RUNNING!"
          }
          p1Moving -> {
            caughtCountTotal++
            p1CaughtFlash = 0.8f
            events.add(RedLightSoundEvent.PLAYER_CAUGHT)
            val name = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
            awardRound(p1Won = false, reason = "P1 CAUGHT MOVING — $name TAKES ROUND!", events = events)
          }
          p2Moving -> {
            caughtCountTotal++
            p2CaughtFlash = 0.8f
            events.add(RedLightSoundEvent.PLAYER_CAUGHT)
            val name = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
            awardRound(p1Won = true, reason = "$name CAUGHT MOVING — P1 TAKES ROUND!", events = events)
          }
        }
      } else {
        if (p1Moving) {
          caughtCountTotal++
          p1Progress = (p1Progress - KNOCKBACK_PENALTY).coerceAtLeast(0f)
          p1Speed = 0f
          p1Holding = false
          p1Stun = STUN_DURATION
          p1CaughtFlash = 0.55f
          statusBanner = "P1 ZAPPED BY LASER (-28%)!"
          events.add(RedLightSoundEvent.PLAYER_CAUGHT)
        }
        if (p2Moving) {
          caughtCountTotal++
          p2Progress = (p2Progress - KNOCKBACK_PENALTY).coerceAtLeast(0f)
          p2Speed = 0f
          p2Holding = false
          p2Stun = STUN_DURATION
          p2CaughtFlash = 0.55f
          val name = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
          statusBanner = "$name ZAPPED BY LASER (-28%)!"
          events.add(RedLightSoundEvent.PLAYER_CAUGHT)
        }
      }
    }

    publish()
    return winnerIsP1 != null
  }

  private fun buildSnapshot(): RedLightSnapshot =
    RedLightSnapshot(
      lightState = lightState,
      roundNumber = roundNumber,
      p1Rounds = p1Rounds,
      p2Rounds = p2Rounds,
      p1Progress = p1Progress,
      p2Progress = p2Progress,
      p1Speed = p1Speed,
      p2Speed = p2Speed,
      p1Holding = p1Holding,
      p2Holding = p2Holding,
      p1StunTimer = p1Stun,
      p2StunTimer = p2Stun,
      p1CaughtFlash = p1CaughtFlash,
      p2CaughtFlash = p2CaughtFlash,
      caughtCountTotal = caughtCountTotal,
      scanSweepPhase = scanSweepPhase,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
