package com.example

import com.example.gaterush3d.GateRushEngine
import com.example.gaterush3d.GateRushSoundEvent
import com.example.gaterush3d.RunnerPhase
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.GateRushCourseLength
import com.example.model.GateRushSettings
import com.example.model.GateRushVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GateRush3DEngineTest {

  @Test
  fun autoRunAppliesPositiveAndStickGatesAndStaysInBridgeBounds() {
    val engine = GateRushEngine()
    engine.resetMatch(
      GateRushSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = GateRushVariant.STICK_AND_SQUAD,
        courseLength = GateRushCourseLength.SPRINT,
      ),
      seed = 42L,
    )

    val ev = mutableListOf<GateRushSoundEvent>()
    val startZ = engine.snapshot.p1.z

    // Steer smartly toward each upcoming positive gate until reaching Boss platform
    var sawBossFight = false
    for (i in 0 until 2400) {
      val p1 = engine.snapshot.p1
      val nextRow = p1.upcomingRows.firstOrNull { it.index == p1.nextRowIndex }
      if (nextRow != null && p1.phase == RunnerPhase.RUNNING) {
        val leftVal = nextRow.left.applyUnits(p1.units) * (1f + nextRow.left.applyStick(p1.stickLevel) * 0.45f)
        val rightVal = nextRow.right.applyUnits(p1.units) * (1f + nextRow.right.applyStick(p1.stickLevel) * 0.45f)
        engine.setPlayerDirectTargetX(true, if (leftVal >= rightVal) -0.45f else 0.45f)
      }

      engine.step(GateRushEngine.FIXED_DT, ev)
      assertTrue("Runner X must remain on bridge", kotlin.math.abs(engine.snapshot.p1.x) <= GateRushEngine.BRIDGE_HALF_WIDTH + 0.001f)

      if (engine.snapshot.p1.phase == RunnerPhase.BOSS_FIGHT) {
        sawBossFight = true
      }
      if (engine.snapshot.winnerIsP1 != null) break
    }

    assertTrue("Auto-runner should advance along Z", engine.snapshot.p1.z > startZ)
    assertTrue("Smart steering should collect positive or stick gates", ev.contains(GateRushSoundEvent.GATE_GOOD) || ev.contains(GateRushSoundEvent.GATE_STICK_UPGRADE))
    assertTrue("Runner should reach the 3D Boss Fight at end of bridge", sawBossFight || engine.snapshot.p1.phase == RunnerPhase.BOSS_CLEARED || engine.snapshot.winnerIsP1 != null)
  }

  @Test
  fun smartGatePickerDefeatsRookieCpuInLastOneStandingClash() {
    val engine = GateRushEngine()
    engine.resetMatch(
      GateRushSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = GateRushVariant.CROWD_MULTIPLY,
        courseLength = GateRushCourseLength.SPRINT,
        cpuDifficulty = CpuDifficulty.ROOKIE,
      ),
      seed = 101L,
    )

    val ev = mutableListOf<GateRushSoundEvent>()
    // P1 picks optimal gates; P2 Rookie CPU picks imperfectly; P2 holds bad gates? Let's verify natural race or P1 beats Rookie CPU
    for (i in 0 until 3600) {
      val p1 = engine.snapshot.p1
      val nextRow = p1.upcomingRows.firstOrNull { it.index == p1.nextRowIndex }
      if (nextRow != null && p1.phase == RunnerPhase.RUNNING) {
        val leftVal = nextRow.left.applyUnits(p1.units)
        val rightVal = nextRow.right.applyUnits(p1.units)
        var target = if (leftVal >= rightVal) -0.48f else 0.48f
        val spike = p1.upcomingSpikes.firstOrNull { it.z > p1.z && it.z - p1.z < 4.5f }
        if (spike != null && kotlin.math.abs(target - spike.xCenter) < spike.halfWidth + 0.2f) {
          target = if (spike.xCenter <= 0f) 0.56f else -0.56f
        }
        engine.setPlayerDirectTargetX(true, target)
      }
      if (engine.step(GateRushEngine.FIXED_DT, ev)) break
    }

    assertNotNull("Match should end with a Last-One-Standing winner", engine.snapshot.winnerIsP1)
    assertEquals("Optimal P1 runner should defeat Rookie CPU", true, engine.snapshot.winnerIsP1)
  }
}
