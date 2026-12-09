package com.example.holdsteady

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.HoldSteadySettings
import com.example.model.HoldSteadyVariant
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

class HoldSteadyEngine(initialSettings: HoldSteadySettings = HoldSteadySettings()) {
  companion object {
    const val FIXED_DT = 1f / 60f
    private const val ARMING_DURATION_SEC = 1.5f
    private const val ROUND_OVER_DURATION_SEC = 2.0f
  }

  private var settings: HoldSteadySettings = initialSettings
  var metrics = HoldSteadyMetrics()
    private set

  private var armingTimerSec = 0f
  private var roundOverTimerSec = 0f
  private var heartbeatTimerSec = 0f
  private var bluffTimerSec = 3.0f
  private var bluffVisibleSec = 0f
  private var cpuReleaseAtSec = 10f
  private var padPhase = 0f

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: HoldSteadySettings) {
    settings = newSettings
    val winsNeeded = (newSettings.targetRounds / 2) + 1
    metrics =
      HoldSteadyMetrics(
        phase = HoldPhase.WAITING_FOR_HOLD,
        roundsToWin = winsNeeded,
        currentRound = 1,
      )
    armingTimerSec = 0f
    roundOverTimerSec = 0f
    heartbeatTimerSec = 0f
    bluffTimerSec = 3.2f
    bluffVisibleSec = 0f
    padPhase = 0f
    rollCpuStamina()
  }

  fun updateLiveSettings(newSettings: HoldSteadySettings) {
    settings = newSettings
  }

  private fun rollCpuStamina() {
    cpuReleaseAtSec =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 5.0f + Random.nextFloat() * 6.0f
        CpuDifficulty.CHALLENGER -> 9.0f + Random.nextFloat() * 9.0f
        CpuDifficulty.ACE -> 14.0f + Random.nextFloat() * 14.0f
      }
  }

  fun setPlayerTouch(
    isP1: Boolean,
    holding: Boolean,
    normX: Float,
    normY: Float,
    events: MutableList<HoldSteadySoundEvent>,
  ) {
    val prev = if (isP1) metrics.p1Holding else metrics.p2Holding
    if (holding && !prev && metrics.phase == HoldPhase.WAITING_FOR_HOLD) {
      events.add(HoldSteadySoundEvent.PlayerLocked)
    }

    metrics =
      if (isP1) {
        metrics.copy(
          p1Holding = holding,
          p1TouchX = normX.coerceIn(0f, 1f),
          p1TouchY = normY.coerceIn(0f, 1f),
        )
      } else {
        metrics.copy(
          p2Holding = holding,
          p2TouchX = normX.coerceIn(0f, 1f),
          p2TouchY = normY.coerceIn(0f, 1f),
        )
      }

    // Immediate loss detection if released during active standoff
    if (metrics.phase == HoldPhase.ACTIVE_HOLD && !holding) {
      triggerRoundLoss(
        loserIsP1 = isP1,
        reason = if (isP1) "P1 LET GO!" else "P2 LET GO!",
        events = events,
      )
    }
  }

  /**
   * Steps simulation by `dt` seconds. Returns true if match-winning score reached.
   */
  fun step(dt: Float, events: MutableList<HoldSteadySoundEvent>): Boolean {
    // In 1P mode, CPU mirrors readiness & holds until its stamina expires
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      val cpuShouldHold =
        when (metrics.phase) {
          HoldPhase.WAITING_FOR_HOLD, HoldPhase.ARMING -> metrics.p1Holding
          HoldPhase.ACTIVE_HOLD -> metrics.roundElapsedSec < cpuReleaseAtSec
          HoldPhase.ROUND_OVER -> false
        }
      if (metrics.p2Holding != cpuShouldHold) {
        metrics = metrics.copy(p2Holding = cpuShouldHold, p2TouchX = metrics.p2PadX, p2TouchY = metrics.p2PadY)
      }
    }

    when (metrics.phase) {
      HoldPhase.WAITING_FOR_HOLD -> {
        resetPadPositions()
        if (metrics.p1Holding && metrics.p2Holding && bothInsidePadsIfRequired()) {
          armingTimerSec = 0f
          metrics = metrics.copy(phase = HoldPhase.ARMING, armingProgress = 0f, bluffText = null)
        }
      }

      HoldPhase.ARMING -> {
        if (!metrics.p1Holding || !metrics.p2Holding || !bothInsidePadsIfRequired()) {
          armingTimerSec = 0f
          metrics = metrics.copy(phase = HoldPhase.WAITING_FOR_HOLD, armingProgress = 0f)
        } else {
          armingTimerSec += dt
          val prog = (armingTimerSec / ARMING_DURATION_SEC).coerceIn(0f, 1f)
          metrics = metrics.copy(armingProgress = prog)
          if (armingTimerSec >= ARMING_DURATION_SEC) {
            heartbeatTimerSec = 0.6f
            bluffTimerSec = 2.6f + Random.nextFloat() * 2.5f
            bluffVisibleSec = 0f
            metrics =
              metrics.copy(
                phase = HoldPhase.ACTIVE_HOLD,
                roundElapsedSec = 0f,
                armingProgress = 1f,
              )
            events.add(HoldSteadySoundEvent.PlayerLocked)
          }
        }
      }

      HoldPhase.ACTIVE_HOLD -> {
        val elapsed = metrics.roundElapsedSec + dt
        val best = max(metrics.longestHoldSec, elapsed)

        // Move drifting target pad if variant is DRIFTING_PAD
        if (settings.variant == HoldSteadyVariant.DRIFTING_PAD) {
          val speedScale = 0.75f + (elapsed * 0.045f).coerceAtMost(1.3f)
          padPhase += dt * speedScale
          val p1x = 0.50f + cos(padPhase * 1.3f) * 0.27f
          val p1y = 0.50f + sin(padPhase * 0.9f) * 0.24f
          val p2x = 0.50f + cos(padPhase * 1.3f + PI.toFloat()) * 0.27f
          val p2y = 0.50f + sin(padPhase * 0.9f + PI.toFloat()) * 0.24f
          val radius = (0.24f - elapsed * 0.004f).coerceAtLeast(0.14f)
          metrics =
            metrics.copy(
              p1PadX = p1x,
              p1PadY = p1y,
              p2PadX = p2x,
              p2PadY = p2y,
              padRadius = radius,
            )
          if (settings.gameMode == GameMode.ONE_PLAYER_CPU && metrics.p2Holding) {
            metrics = metrics.copy(p2TouchX = p2x, p2TouchY = p2y)
          }
        }

        // Bluff prompts if enabled
        if (settings.bluffsEnabled) {
          if (bluffVisibleSec > 0f) {
            bluffVisibleSec -= dt
            if (bluffVisibleSec <= 0f) {
              metrics = metrics.copy(bluffText = null)
            }
          } else {
            bluffTimerSec -= dt
            if (bluffTimerSec <= 0f) {
              val bluffs = listOf("RELEASE NOW!... JUST KIDDING!", "LIFT TO WIN!... NOPE!", "SWAP HANDS? NO!", "DON'T FLINCH!")
              metrics = metrics.copy(bluffText = bluffs[Random.nextInt(bluffs.size)])
              bluffVisibleSec = 1.4f
              bluffTimerSec = 2.8f + Random.nextFloat() * 3.2f
            }
          }
        }

        // Tense heartbeat audio cue
        heartbeatTimerSec -= dt
        if (heartbeatTimerSec <= 0f) {
          val intensity = (elapsed / 20f).coerceIn(0f, 1f)
          events.add(HoldSteadySoundEvent.Heartbeat(intensity))
          heartbeatTimerSec = (0.85f - intensity * 0.48f).coerceAtLeast(0.32f)
        }

        metrics = metrics.copy(roundElapsedSec = elapsed, longestHoldSec = best)

        // Check hold failure (release or outside drifting pad)
        val p1Failed = !metrics.p1Holding || (settings.variant == HoldSteadyVariant.DRIFTING_PAD && !isInsidePad(isP1 = true))
        val p2Failed = !metrics.p2Holding || (settings.variant == HoldSteadyVariant.DRIFTING_PAD && !isInsidePad(isP1 = false))

        when {
          p1Failed && !p2Failed -> {
            triggerRoundLoss(
              loserIsP1 = true,
              reason = if (!metrics.p1Holding) "P1 LET GO!" else "P1 LEFT TARGET!",
              events = events,
            )
          }
          p2Failed && !p1Failed -> {
            val opp = if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) "P2" else "CPU"
            triggerRoundLoss(
              loserIsP1 = false,
              reason = if (!metrics.p2Holding) "$opp LET GO!" else "$opp LEFT TARGET!",
              events = events,
            )
          }
          p1Failed && p2Failed -> {
            triggerRoundLoss(loserIsP1 = true, reason = "BOTH RELEASED!", events = events)
          }
        }
      }

      HoldPhase.ROUND_OVER -> {
        roundOverTimerSec -= dt
        if (roundOverTimerSec <= 0f) {
          if (metrics.p1Score >= metrics.roundsToWin || metrics.p2Score >= metrics.roundsToWin) {
            return true
          }
          padPhase = 0f
          resetPadPositions()
          rollCpuStamina()
          metrics =
            metrics.copy(
              phase = HoldPhase.WAITING_FOR_HOLD,
              currentRound = metrics.currentRound + 1,
              roundElapsedSec = 0f,
              armingProgress = 0f,
              lastRoundWinnerIsP1 = null,
              lastLoserReason = null,
              bluffText = null,
            )
        }
      }
    }
    return false
  }

  private fun triggerRoundLoss(
    loserIsP1: Boolean,
    reason: String,
    events: MutableList<HoldSteadySoundEvent>,
  ) {
    val winnerIsP1 = !loserIsP1
    val newP1 = if (winnerIsP1) metrics.p1Score + 1 else metrics.p1Score
    val newP2 = if (!winnerIsP1) metrics.p2Score + 1 else metrics.p2Score
    roundOverTimerSec = ROUND_OVER_DURATION_SEC
    metrics =
      metrics.copy(
        phase = HoldPhase.ROUND_OVER,
        p1Score = newP1,
        p2Score = newP2,
        lastRoundWinnerIsP1 = winnerIsP1,
        lastLoserReason = reason,
        bluffText = null,
      )
    events.add(HoldSteadySoundEvent.ReleaseBuzzer)
    events.add(HoldSteadySoundEvent.RoundVictory)
  }

  private fun resetPadPositions() {
    if (metrics.p1PadX != 0.5f || metrics.p1PadY != 0.5f || metrics.padRadius != 0.24f) {
      metrics =
        metrics.copy(
          p1PadX = 0.5f,
          p1PadY = 0.5f,
          p2PadX = 0.5f,
          p2PadY = 0.5f,
          padRadius = 0.24f,
        )
    }
  }

  private fun bothInsidePadsIfRequired(): Boolean {
    if (settings.variant == HoldSteadyVariant.CLASSIC_HALF) return true
    return isInsidePad(isP1 = true) && isInsidePad(isP1 = false)
  }

  private fun isInsidePad(isP1: Boolean): Boolean {
    val tx = if (isP1) metrics.p1TouchX else metrics.p2TouchX
    val ty = if (isP1) metrics.p1TouchY else metrics.p2TouchY
    val px = if (isP1) metrics.p1PadX else metrics.p2PadX
    val py = if (isP1) metrics.p1PadY else metrics.p2PadY
    return hypot(tx - px, ty - py) <= metrics.padRadius + 0.04f
  }
}
