package com.example

import com.example.egghunt.EggHuntEngine
import com.example.egghunt.EggHuntSoundEvent
import com.example.egghunt.EggProximityLevel
import com.example.model.CpuDifficulty
import com.example.model.EggHuntCount
import com.example.model.EggHuntSettings
import com.example.model.EggHuntVariant
import com.example.model.GameMode
import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EggHuntEngineTest {

  @Test
  fun eggsStayHiddenUntilNearUpdateProximityAndCollectAllToWin() {
    val engine = EggHuntEngine()
    engine.resetMatch(
      EggHuntSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = EggHuntVariant.CLASSIC_HUNT,
        eggCount = EggHuntCount.QUICK_15,
        timeLimitSec = 90,
      ),
      seed = 42L,
    )

    val initial = engine.snapshot
    assertEquals(15, initial.totalEggs)
    assertTrue("All eggs should start hidden far from spawns", initial.eggs.none { it.revealed })

    // Verify proximity level mapping across distances
    assertEquals(EggProximityLevel.COLD, EggHuntEngine.classifyProximity(0.55f, true))
    assertEquals(EggProximityLevel.COOL, EggHuntEngine.classifyProximity(0.35f, true))
    assertEquals(EggProximityLevel.WARM, EggHuntEngine.classifyProximity(0.24f, true))
    assertEquals(EggProximityLevel.HOT, EggHuntEngine.classifyProximity(0.15f, true))
    assertEquals(EggProximityLevel.BURNING, EggHuntEngine.classifyProximity(0.08f, true))

    // Steer P1 sequentially toward every uncollected egg (P2 stays idle)
    val ev = mutableListOf<EggHuntSoundEvent>()
    var sawReveal = false
    for (stepIdx in 0 until 7200) {
      val s = engine.snapshot
      if (s.eggs.any { it.revealed && !it.collected }) sawReveal = true
      val target =
        s.eggs
          .filter { !it.collected }
          .minByOrNull { hypot(it.x - s.p1.x, it.y - s.p1.y) }
      if (target != null) {
        val dx = target.x - s.p1.x
        val dy = target.y - s.p1.y
        val d = hypot(dx, dy).coerceAtLeast(0.001f)
        // Slight perpendicular steer around solid hedges if velocity stalls
        val perp = if ((stepIdx / 30) % 2 == 0) 0.28f else -0.28f
        engine.setPlayerInput(true, dx / d - (dy / d) * perp, dy / d + (dx / d) * perp)
      }
      if (engine.step(EggHuntEngine.FIXED_DT, ev)) break
    }

    assertTrue("Eggs should reveal when hunter walks near them", sawReveal)
    assertTrue("Reveal and collect events should fire", ev.contains(EggHuntSoundEvent.EGG_REVEALED) && ev.contains(EggHuntSoundEvent.EGG_COLLECTED))
    assertEquals(0, engine.snapshot.remainingEggs)
    assertEquals(15, engine.snapshot.p1.eggsCollected)
    assertEquals(true, engine.snapshot.winnerIsP1)
  }

  @Test
  fun timeLimitExpirationCrownsLeaderWithMostEggsCollected() {
    val engine = EggHuntEngine()
    engine.resetMatch(
      EggHuntSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = EggHuntVariant.GOLDEN_BLITZ,
        eggCount = EggHuntCount.STANDARD_21,
        timeLimitSec = 15,
        cpuDifficulty = CpuDifficulty.ROOKIE,
      ),
      seed = 123L,
    )

    val ev = mutableListOf<EggHuntSoundEvent>()
    // Have P1 collect 1 egg quickly, or race Rookie CPU, then wait out the 15s timer
    var p1TargetMode = true
    for (i in 0 until 1200) {
      val s = engine.snapshot
      if (p1TargetMode && s.p1.eggsCollected >= s.p2.eggsCollected + 4) {
        p1TargetMode = false
        engine.setPlayerInput(true, 0f, 0f)
      } else if (p1TargetMode) {
        val target =
          s.eggs
            .filter { !it.collected }
            .minByOrNull { hypot(it.x - s.p1.x, it.y - s.p1.y) }
        if (target != null) {
          val dx = target.x - s.p1.x
          val dy = target.y - s.p1.y
          val d = hypot(dx, dy).coerceAtLeast(0.001f)
          engine.setPlayerInput(true, dx / d, dy / d)
        }
      }
      if (engine.step(EggHuntEngine.FIXED_DT, ev)) break
    }

    assertNotNull("Match should finish when time limit expires or all eggs found", engine.snapshot.winnerIsP1)
    assertFalse("Golden Blitz should spawn Golden Eggs", engine.snapshot.eggs.none { it.isGolden })
    assertEquals(engine.snapshot.p1.score > engine.snapshot.p2.score, engine.snapshot.winnerIsP1)
  }
}
