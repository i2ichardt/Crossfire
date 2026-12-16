package com.example

import com.example.asteroids.AsteroidsEngine
import com.example.model.AsteroidsSettings
import com.example.model.AsteroidsTargetScore
import com.example.model.AsteroidsVariant
import com.example.model.GameMode
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AsteroidsEngineTest {

  @Test
  fun coopModeInitializesSharedLivesAndBothShipsInSameSpace() {
    val engine = AsteroidsEngine(Random(11))
    engine.startMatch(
      AsteroidsSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = AsteroidsVariant.COOP_SURVIVAL,
        sharedLives = 5,
      ),
    )

    val snap = engine.snapshot
    assertEquals(5, snap.sharedLives)
    assertEquals(1, snap.wave)
    assertTrue("Asteroids should spawn on wave 1", snap.asteroids.size >= 5)
    assertTrue(snap.ship1.isAlive && snap.ship2.isAlive)

    // Both ships can steer & fire simultaneously in the shared space
    engine.setPlayerStick(1, 0f, -1f)
    engine.setPlayerFire(1, true)
    engine.setPlayerStick(2, 0f, 1f)
    engine.setPlayerFire(2, true)
    repeat(12) { engine.step(0.025f) }

    val after = engine.snapshot
    assertTrue("Both players should have fired laser bolts in shared space", after.lasers.any { it.owner == 1 } && after.lasers.any { it.owner == 2 })
    assertFalse(after.isMatchOver)
  }

  @Test
  fun competitiveModeTracksTargetScoreAndDeathPenaltyConfig() {
    val engine = AsteroidsEngine(Random(23))
    engine.startMatch(
      AsteroidsSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = AsteroidsVariant.COMPETITIVE_RACE,
        targetScore = AsteroidsTargetScore.QUICK_2500,
        deathPenalty = 250,
      ),
    )

    assertEquals(2500, engine.snapshot.targetScore)
    assertEquals(250, engine.snapshot.deathPenalty)
    // Run CPU pilot for several frames and verify simulation stays stable
    repeat(80) { engine.step(0.03f) }
    assertTrue(engine.snapshot.elapsedSec > 2f)
  }
}
