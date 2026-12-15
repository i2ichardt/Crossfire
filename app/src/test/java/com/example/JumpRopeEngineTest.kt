package com.example

import com.example.jumprope.JumpRopeEngine
import com.example.jumprope.JumpRopeSoundEvent
import com.example.jumprope.RopeTwistState
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.JumpRopeSettings
import com.example.model.JumpRopeTempo
import com.example.model.JumpRopeVariant
import kotlin.math.PI
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class JumpRopeEngineTest {

  @Test
  fun jumpClearsRopeSweepWhileIdleJumperTripsUntilLastStandingWins() {
    val engine = JumpRopeEngine()
    engine.resetMatch(
      JumpRopeSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = JumpRopeVariant.CLASSIC_RAMP,
        tempo = JumpRopeTempo.ARCADE,
        startingLives = 2,
      ),
      seed = 42L,
    )

    val ev = mutableListOf<JumpRopeSoundEvent>()
    var sawAirborne = false
    var sawP1Clear = false

    // P1 jumps just before the rope sweeps through PI; P2 stays grounded and trips out
    for (i in 0 until 900) {
      val s = engine.snapshot
      if (s.ropeDirection > 0 && s.ropePhaseRad in 1.65f..2.65f && s.p1.isGrounded) {
        engine.requestJump(isP1 = true)
      }
      val done = engine.step(JumpRopeEngine.FIXED_DT, ev)
      if (engine.snapshot.p1.heightY > 0.1f) sawAirborne = true
      if (engine.snapshot.p1.jumpsCleared > 0) sawP1Clear = true
      if (done) break
    }

    assertTrue("Pressing jump should launch jumper airborne", sawAirborne)
    assertTrue("Well-timed jump should clear rope sweep", sawP1Clear)
    assertTrue(
      "Jump clear or perfect event should fire",
      ev.contains(JumpRopeSoundEvent.JUMP_CLEAR) || ev.contains(JumpRopeSoundEvent.PERFECT_JUMP),
    )
    assertTrue("Idle jumper should trip and lose lives", ev.contains(JumpRopeSoundEvent.ROPE_TRIP))
    assertEquals("Active P1 should be crowned Last Jumper Standing", true, engine.snapshot.winnerIsP1)
  }

  @Test
  fun doubleTwistReversesSpinEscalatesRpmAndBeatsRookieCpu() {
    val engine = JumpRopeEngine()
    engine.resetMatch(
      JumpRopeSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = JumpRopeVariant.DOUBLE_DUTCH_TWIST,
        tempo = JumpRopeTempo.WARMUP,
        startingLives = 3,
        cpuDifficulty = CpuDifficulty.ROOKIE,
      ),
      seed = 101L,
    )

    val startRpm = engine.snapshot.currentRpm
    val ev = mutableListOf<JumpRopeSoundEvent>()
    var maxRpmSeen = startRpm
    var sawDirectionReverse = false
    var sawTwistState = false

    for (i in 0 until 4500) {
      val s = engine.snapshot
      maxRpmSeen = maxOf(maxRpmSeen, s.currentRpm)
      if (s.ropeDirection < 0) sawDirectionReverse = true
      if (s.twistState != RopeTwistState.NORMAL) sawTwistState = true

      // Time P1 jump ~0.20s before rope reaches bottom sweep PI in either direction
      val omega = (s.currentRpm / 60f) * (2.0 * PI).toFloat()
      val leadRad = (0.20f * omega).coerceIn(0.32f, 1.45f)
      val triggerPhase = if (s.ropeDirection > 0) PI.toFloat() - leadRad else PI.toFloat() + leadRad
      if (s.p1.isGrounded && abs(s.ropePhaseRad - triggerPhase) < 0.25f) {
        engine.requestJump(isP1 = true)
      }

      if (engine.step(JumpRopeEngine.FIXED_DT, ev)) break
    }

    assertTrue("Rope RPM should escalate as revolutions progress", maxRpmSeen > startRpm + 10f)
    assertTrue("Double Twist should trigger twist alert or spin reversal", sawTwistState || sawDirectionReverse)
    assertNotNull("Match should conclude with a winner", engine.snapshot.winnerIsP1)
    assertEquals("Well-timed P1 should defeat Rookie CPU", true, engine.snapshot.winnerIsP1)
  }
}
