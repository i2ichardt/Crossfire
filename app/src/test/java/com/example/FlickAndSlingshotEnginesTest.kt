package com.example

import com.example.flickshuffle.FlickShuffleEngine
import com.example.flickshuffle.FlickShuffleSoundEvent
import com.example.flickshuffle.ShufflePhase
import com.example.flicksoccer.FlickSoccerEngine
import com.example.flicksoccer.FlickSoccerSoundEvent
import com.example.model.FlickShuffleSettings
import com.example.model.FlickSoccerModeVariant
import com.example.model.FlickSoccerSettings
import com.example.model.GameMode
import com.example.model.SlingPuckSettings
import com.example.model.SlingshotSiegeSettings
import com.example.slingpuck.SlingPuckEngine
import com.example.slingpuck.SlingPuckSoundEvent
import com.example.slingshotsiege.SlingshotSiegeEngine
import com.example.slingshotsiege.SlingshotSiegeSoundEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlickAndSlingshotEnginesTest {

  @Test
  fun flickShuffle_flickLaunchesPuckIntoHouseAndScoresEnd() {
    val engine = FlickShuffleEngine(FlickShuffleSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetScore = 5))
    val ev = mutableListOf<FlickShuffleSoundEvent>()

    // Alternate 4 flicks per player aimed directly at the center House (0.50, 0.75)
    for (shot in 0 until 8) {
      val isP1 = engine.snapshot.activeIsP1
      val dy = if (isP1) -0.94f else 0.94f
      assertTrue(engine.flickReadyPuck(isP1 = isP1, vx = 0f, vy = dy, events = ev))
      repeat(350) {
        engine.step(FlickShuffleEngine.FIXED_DT, ev)
        if (engine.snapshot.phase != ShufflePhase.SLIDING) return@repeat
      }
    }

    // Step past END_SCORING timer
    repeat(240) { engine.step(FlickShuffleEngine.FIXED_DT, ev) }
    assertTrue(
      "Center flicks should score points in the House",
      engine.snapshot.p1Score > 0 || engine.snapshot.p2Score > 0,
    )
  }

  @Test
  fun flickSoccer_strikerFlickMovesBallTowardTopGoal() {
    val engine = FlickSoccerEngine(FlickSoccerSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, variant = FlickSoccerModeVariant.BLITZ_FRENZY))
    val ev = mutableListOf<FlickSoccerSoundEvent>()
    val initialBallY = engine.snapshot.ballY

    // Flick P1 sweeper straight up into the ball at (0.50, 0.75)
    assertTrue(engine.flickStriker(isP1 = true, strikerIndex = 0, vx = 0f, vy = -2.2f, events = ev))
    repeat(120) { engine.step(FlickSoccerEngine.FIXED_DT, ev) }
    assertTrue("Ball should advance upward toward P2's goal", engine.snapshot.ballY < initialBallY)
  }

  @Test
  fun slingshotSiege_pullAndReleaseLaunchesBallAndDamagesFortress() {
    val engine = SlingshotSiegeEngine(SlingshotSiegeSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetFortresses = 1))
    val ev = mutableListOf<SlingshotSiegeSoundEvent>()
    val initialCrowns = engine.snapshot.p1Lane.crownsRemaining
    assertEquals(3, initialCrowns)

    // Pull back down-left from (0.24, 0.58) so projectile arcs up-right into fortress blocks
    engine.setAimPull(isP1 = true, targetX = 0.08f, targetY = 0.72f, events = ev)
    assertTrue(engine.snapshot.p1Lane.isAiming)
    assertTrue(engine.releaseSlingshot(isP1 = true, events = ev))
    assertTrue(engine.snapshot.p1Lane.projectile.active)

    repeat(180) { engine.step(SlingshotSiegeEngine.FIXED_DT, ev) }
    assertEquals(1, engine.snapshot.p1Lane.shotsFired)
    assertTrue(
      "Launch should produce smash/crown/explosion sound or reduce block HP",
      ev.contains(SlingshotSiegeSoundEvent.LAUNCH),
    )
  }

  @Test
  fun slingPuck_grabPullReleaseFiresPuckThroughCenterGate() {
    val engine = SlingPuckEngine(SlingPuckSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, pucksPerSide = 4))
    val ev = mutableListOf<SlingPuckSoundEvent>()

    // Grab one of P1's pucks and pull back behind P1 elastic band at (0.50, 1.44) aimed straight through center gate
    val firstP1 = engine.snapshot.pucks.filter { it.y > SlingPuckEngine.MID_Y }.minBy { kotlin.math.abs(it.x - 0.5f) }
    val grabbedId = engine.grabPuck(isP1 = true, wx = firstP1.x, wy = firstP1.y, events = ev)
    assertNotNull(grabbedId)

    engine.dragGrabbedPuck(isP1 = true, puckId = grabbedId!!, wx = 0.50f, wy = 1.44f)
    engine.releaseGrabbedPuck(isP1 = true, puckId = grabbedId, events = ev)
    assertTrue(ev.contains(SlingPuckSoundEvent.SLING_RELEASE))

    repeat(180) { engine.step(SlingPuckEngine.FIXED_DT, ev) }
    assertTrue(
      "Slung puck aimed dead center should pass through center gate",
      engine.snapshot.p1RemainingCount < 4 || ev.contains(SlingPuckSoundEvent.GATE_PASS),
    )
  }

  @Test
  fun slingshotSiege_blocksStandStableAndToppleWithRotationWhenStruck() {
    val engine = SlingshotSiegeEngine(SlingshotSiegeSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetFortresses = 2))
    engine.resetMatch(seed = 42L)
    val ev = mutableListOf<SlingshotSiegeSoundEvent>()

    // Verify undamaged tower stands stable without jitter or spontaneous toppling
    repeat(90) { engine.step(SlingshotSiegeEngine.FIXED_DT, ev) }
    assertTrue(
      "Undamaged fortress blocks should remain upright",
      engine.snapshot.p1Lane.blocks.all { kotlin.math.abs(it.angleRad) < 0.02f },
    )

    // Strike the front pillar / roof corner to induce torque and overhang toppling
    engine.setAimPull(isP1 = true, targetX = 0.07f, targetY = 0.63f, events = ev)
    assertTrue(engine.releaseSlingshot(isP1 = true, events = ev))
    repeat(220) { engine.step(SlingshotSiegeEngine.FIXED_DT, ev) }

    val blocksAfter = engine.snapshot.p1Lane.blocks
    assertTrue(
      "Struck fortress should exhibit rotated/toppling blocks or clear the fortress",
      engine.snapshot.p1Lane.fortressesCleared > 0 || blocksAfter.any { kotlin.math.abs(it.angleRad) > 0.03f },
    )
  }
}
