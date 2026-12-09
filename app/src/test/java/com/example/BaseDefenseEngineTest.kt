package com.example

import com.example.basedefense.BaseDefenseEngine
import com.example.basedefense.BaseDefenseSoundEvent
import com.example.model.BaseDefenseSettings
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BaseDefenseEngineTest {

  @Test
  fun symmetricEnemies_spawnFromMiddleAndMarchTowardBothBases() {
    val engine = BaseDefenseEngine(BaseDefenseSettings(gameMode = GameMode.TWO_PLAYER_LOCAL))
    val events = mutableListOf<BaseDefenseSoundEvent>()

    repeat(120) { engine.step(events) }

    val p1Bound = engine.enemies.filter { it.targetIsP1 }
    val p2Bound = engine.enemies.filter { !it.targetIsP1 }
    assertTrue("P1-bound enemies should spawn from middle", p1Bound.isNotEmpty())
    assertTrue("P2-bound enemies should spawn symmetrically", p2Bound.isNotEmpty())
    assertTrue(p1Bound.all { it.y > 0.69f })
    assertTrue(p2Bound.all { it.y < 0.69f })
  }

  @Test
  fun tappingEnemy_killsItAndAwardsKillCount() {
    val engine = BaseDefenseEngine(BaseDefenseSettings(gameMode = GameMode.TWO_PLAYER_LOCAL))
    val events = mutableListOf<BaseDefenseSoundEvent>()

    repeat(120) { engine.step(events) }
    val targetP1 = engine.enemies.first { it.targetIsP1 }

    // Tap twice in case a Bruiser spawned (at most 2 HP on wave 1)
    engine.handleTap(targetP1.x, targetP1.y, events)
    if (targetP1.hp > 0) {
      engine.handleTap(targetP1.x, targetP1.y, events)
    }

    assertEquals(1, engine.metrics.p1Kills)
    assertTrue(events.any { it is BaseDefenseSoundEvent.EnemyKilled })
  }

  @Test
  fun undefendedBase_losesHpAndEndsMatchWhenZero() {
    val engine =
      BaseDefenseEngine(BaseDefenseSettings(gameMode = GameMode.ONE_PLAYER_CPU, baseMaxHp = 5, cpuDifficulty = CpuDifficulty.ACE))
    val events = mutableListOf<BaseDefenseSoundEvent>()

    var ended = false
    // P1 does not tap while enemies march down; CPU defends top -> P1 base must breach first
    repeat(1800) {
      if (engine.step(events)) {
        ended = true
        return@repeat
      }
    }

    assertTrue("Match must end when undefended base hits 0 HP", ended)
    assertEquals(0, engine.metrics.p1Hp)
    assertTrue("CPU surviving longer should win with remaining HP", engine.metrics.p2Hp > 0)
  }
}
