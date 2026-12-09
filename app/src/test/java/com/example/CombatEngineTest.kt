package com.example

import com.example.combat.CombatCpuAi
import com.example.combat.CombatEngine
import com.example.combat.CombatGeometry
import com.example.combat.CombatSoundEvent
import com.example.model.CombatMapId
import com.example.model.CombatSettings
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CombatEngineTest {

  @Test
  fun classicMaze_boundsAndMovementStayInsideWalls() {
    val engine = CombatEngine(CombatSettings(mapId = CombatMapId.CLASSIC_MAZE))
    val events = mutableListOf<CombatSoundEvent>()
    val startY = engine.p1Tank.y
    // Drive downward toward outer border wall
    engine.setStickInput(isP1 = true, localX = 0f, localY = 1f, mag = 1f)
    repeat(180) { engine.step(events) }

    assertTrue(engine.p1Tank.y >= startY)
    assertTrue(engine.p1Tank.y <= CombatGeometry.HEIGHT - CombatGeometry.BORDER - CombatGeometry.TANK_RADIUS + 0.01f)
  }

  @Test
  fun ricochetMode_bouncesShellsOffWalls_whileNonRicochetDestroysOnWall() {
    val ricochetEngine =
      CombatEngine(CombatSettings(mapId = CombatMapId.OPEN_FIELD, ricochetEnabled = true))
    val events = mutableListOf<CombatSoundEvent>()
    // Aim P1 slightly right and fire toward top/right wall
    ricochetEngine.p1Tank.angleRad = 0.6f
    assertTrue(ricochetEngine.tryFire(isP1 = true, events = events))
    assertEquals(3, ricochetEngine.shells.first().bouncesRemaining)

    repeat(300) { ricochetEngine.step(events) }
    assertTrue(events.any { it is CombatSoundEvent.ShellRicochet })

    val noBounceEngine =
      CombatEngine(CombatSettings(mapId = CombatMapId.OPEN_FIELD, ricochetEnabled = false))
    val noBounceEvents = mutableListOf<CombatSoundEvent>()
    noBounceEngine.p1Tank.angleRad = 0.4f
    assertTrue(noBounceEngine.tryFire(isP1 = true, events = noBounceEvents))
    assertEquals(0, noBounceEngine.shells.first().bouncesRemaining)
    repeat(300) { noBounceEngine.step(noBounceEvents) }
    assertTrue(noBounceEvents.none { it is CombatSoundEvent.ShellRicochet })
  }

  @Test
  fun directShellHit_scoresPointAndRespawnsTanks() {
    val engine = CombatEngine(CombatSettings(mapId = CombatMapId.OPEN_FIELD, targetScore = 5))
    val events = mutableListOf<CombatSoundEvent>()
    // Place P2 directly ahead of P1
    engine.p2Tank.x = engine.p1Tank.x
    engine.p2Tank.y = engine.p1Tank.y - 0.25f
    engine.p1Tank.angleRad = 0f

    assertTrue(engine.tryFire(isP1 = true, events = events))
    repeat(240) { engine.step(events) }

    assertEquals(1, engine.metrics.p1Score)
    assertEquals(1, engine.metrics.p1DirectHits)
    assertTrue(events.any { it is CombatSoundEvent.TankExplosion })
  }

  @Test
  fun cpuAi_drivesAndFiresWhenLineOfSightClear() {
    val engine = CombatEngine(CombatSettings(gameMode = GameMode.ONE_PLAYER_CPU, mapId = CombatMapId.OPEN_FIELD))
    val ai = CombatCpuAi()
    val events = mutableListOf<CombatSoundEvent>()

    repeat(240) {
      ai.update(
        engine = engine,
        difficulty = CpuDifficulty.ACE,
        ricochetEnabled = true,
        dt = CombatEngine.FIXED_DT,
        events = events,
      )
      engine.step(events)
    }

    assertTrue(engine.metrics.p2ShotsFired > 0)
  }

  @Test
  fun cpuAi_navigatesOutOfClassicMazeSpawnWithoutGettingStuck() {
    val engine =
      CombatEngine(
        CombatSettings(gameMode = GameMode.ONE_PLAYER_CPU, mapId = CombatMapId.CLASSIC_MAZE)
      )
    val ai = CombatCpuAi()
    val events = mutableListOf<CombatSoundEvent>()
    val startY = engine.p2Tank.y

    // Run 6 seconds (720 ticks at 120Hz) — CPU must escape the top C-shield bracket cleanly
    repeat(720) {
      ai.update(
        engine = engine,
        difficulty = CpuDifficulty.CHALLENGER,
        ricochetEnabled = true,
        dt = CombatEngine.FIXED_DT,
        events = events,
      )
      engine.step(events)
    }

    assertTrue(
      "CPU tank should navigate around C-shield into mid-court (y=${engine.p2Tank.y}, startY=$startY)",
      engine.p2Tank.y > 0.28f,
    )
  }
}
