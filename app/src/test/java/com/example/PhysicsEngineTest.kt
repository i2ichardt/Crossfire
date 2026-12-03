package com.example

import com.example.engine.CpuAiController
import com.example.engine.PhysicsEngine
import com.example.engine.PhysicsSoundEvent
import com.example.model.CpuDifficulty
import com.example.model.MatchSettings
import com.example.model.PlayfieldId
import com.example.model.PuckSetup
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhysicsEngineTest {
  @Test
  fun `40 ball supply is conserved across firing and gutter reload`() {
    val engine = PhysicsEngine(MatchSettings())
    val events = mutableListOf<PhysicsSoundEvent>()
    assertEquals(20, engine.p1Turret.ammoCount)
    assertEquals(20, engine.p2Turret.ammoCount)

    engine.setP1TargetAngle(48f)
    repeat(120) { engine.step(events) }
    assertTrue(engine.tryFire(isP1 = true, events = events))
    assertEquals(19, engine.p1Turret.ammoCount)
    assertEquals(1, engine.bearings.size)

    // Simulate 8 seconds (960 steps) so bearing loses momentum, enters side gutter, and reloads
    repeat(960) { engine.step(events) }
    val totalSupply = engine.p1Turret.ammoCount + engine.p2Turret.ammoCount + engine.bearings.size
    assertEquals(40, totalSupply)
    assertEquals(0, engine.bearings.size)
  }

  @Test
  fun `off-center shot imparts puck velocity and angular spin torque`() {
    val engine = PhysicsEngine(MatchSettings(puckSetup = PuckSetup.SINGLE_POWER_PUCK))
    val events = mutableListOf<PhysicsSoundEvent>()
    engine.setP1TargetAngle(2.2f)
    repeat(30) { engine.step(events) }
    engine.tryFire(isP1 = true, events = events)
    repeat(90) { engine.step(events) }

    val puck = engine.pucks.first()
    assertTrue("Puck should move upward toward P2 goal", puck.vy < 0f || puck.y < 0.74f)
    assertTrue("Puck should acquire angular spin torque", abs(puck.angularVelocity) > 0.01f)
  }

  @Test
  fun `live playfield switch recenters pucks safely`() {
    val engine = PhysicsEngine(MatchSettings(playfield = PlayfieldId.CLASSIC_COURT))
    engine.pucks.first().x = 0.22f
    engine.pucks.first().y = 0.30f

    engine.updateLiveSettings(MatchSettings(playfield = PlayfieldId.TWIN_PILLARS))
    val puck = engine.pucks.first()
    assertEquals(0.74f, puck.y, 0.01f)
    assertEquals(2, engine.obstacles.size)
  }

  @Test
  fun `challenger cpu deflects around blocking pillar`() {
    val engine = PhysicsEngine(
      MatchSettings(
        playfield = PlayfieldId.DIAMOND_CHICANE,
        puckSetup = PuckSetup.SINGLE_POWER_PUCK,
      )
    )
    // Diamond Chicane has a center pylon at (0.50, 0.47) directly between CPU turret (0.50, 0.068) and center puck (0.50, 0.74)
    val ai = CpuAiController()
    val events = mutableListOf<PhysicsSoundEvent>()
    repeat(20) {
      ai.update(engine, CpuDifficulty.ACE, PhysicsEngine.FIXED_DT, events)
      engine.step(events)
    }
    assertTrue("Ace CPU should deflect aim around blocking pylon", abs(engine.p2Turret.targetAngleDeg) > 4f)
  }
}
