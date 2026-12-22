package com.example.pong

import com.example.model.PongMode
import com.example.model.PongSettings
import com.example.model.PongTargetScore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PongEngineTest {
  @Test
  fun paddleReturnIncrementsRallyAndMaintainsBounds() {
    val engine =
      PongEngine(
        PongSettings(
          mode = PongMode.ONE_PLAYER_CPU,
          targetScore = PongTargetScore.FIVE,
          powerUpsEnabled = true,
        )
      )
    val events = ArrayList<PongSoundEvent>()

    // Track ball actively with P1 paddle for 12 seconds of simulated play
    var paddleHits = 0
    repeat(12 * 120) {
      val ball = engine.snapshot.balls.firstOrNull()
      if (ball != null) {
        engine.setPaddleTarget(isP1 = true, normX = ball.x)
      }
      events.clear()
      engine.step(PongEngine.FIXED_DT, events)
      paddleHits += events.count { it is PongSoundEvent.PaddleHit }
    }

    assertTrue("Expected live paddle hits during rally", paddleHits > 0)
    assertTrue("Expected bestRallyInMatch > 0", engine.snapshot.bestRallyInMatch > 0)
    assertTrue("P1 paddle stayed inside court", engine.snapshot.p1X in 0.05f..0.95f)
    assertTrue("CPU paddle stayed inside court", engine.snapshot.p2X in 0.05f..0.95f)
  }

  @Test
  fun soloRallyScoresPointsAndEndsWhenLivesDepleted() {
    val engine =
      PongEngine(
        PongSettings(
          mode = PongMode.SOLO_RALLY,
          powerUpsEnabled = false,
        )
      )
    val events = ArrayList<PongSoundEvent>()

    // Park P1 paddle far off to the left corner so balls pass and drain all 3 lives cleanly
    engine.setPaddleTarget(isP1 = true, normX = 0.02f)
    var finished = false
    repeat(25 * 120) {
      events.clear()
      if (engine.step(PongEngine.FIXED_DT, events)) {
        finished = true
        return@repeat
      }
    }

    assertTrue("Expected solo game to finish after losing 3 lives", finished)
    assertEquals(0, engine.snapshot.soloLives)
    assertNotNull(engine.snapshot.winnerIsP1)
  }
}
