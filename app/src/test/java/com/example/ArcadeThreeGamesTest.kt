package com.example

import com.example.bossbarrage.BossBarrageEngine
import com.example.bossbarrage.BossSoundEvent
import com.example.floordrop.FloorDropEngine
import com.example.floordrop.FloorSoundEvent
import com.example.floordrop.TilePhase
import com.example.guitarduel.GuitarDuelEngine
import com.example.guitarduel.GuitarSoundEvent
import com.example.guitarduel.HitJudgment
import com.example.model.BossArenaVariant
import com.example.model.BossBarrageSettings
import com.example.model.BossFightSpeed
import com.example.model.CpuDifficulty
import com.example.model.FloorDropSettings
import com.example.model.FloorDropVariant
import com.example.model.FloorGridSize
import com.example.model.GameMode
import com.example.model.GuitarChartDifficulty
import com.example.model.GuitarDuelSettings
import com.example.model.GuitarTrackId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArcadeThreeGamesTest {

  @Test
  fun bossBarrageLeftRightDodgeStaysBoundedAndCrownsLastStanding() {
    val engine = BossBarrageEngine()
    engine.resetMatch(
      BossBarrageSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = BossArenaVariant.CENTRAL_TITAN,
        speedTier = BossFightSpeed.BULLET_STORM,
        startingLives = 1,
      ),
      seed = 42L,
    )

    val ev = mutableListOf<BossSoundEvent>()
    val startX = engine.snapshot.primaryChamber.p1!!.x

    // Hold Left -> P1 moves left and stays within rail bounds
    engine.setPlayerMoveInput(isP1 = true, moveAxis = -1f)
    for (i in 0 until 90) {
      engine.step(BossBarrageEngine.FIXED_DT, ev)
      if (engine.snapshot.winnerIsP1 != null) break
    }
    val afterLeftX = engine.snapshot.primaryChamber.p1!!.x
    assertTrue("P1 should move left from $startX -> $afterLeftX", afterLeftX < startX || engine.snapshot.winnerIsP1 != null)
    assertTrue("P1 must stay >= MIN_X", afterLeftX >= BossBarrageEngine.MIN_X)

    // Hold Right -> P1 moves right and stays within rail bounds
    engine.resetMatch(
      BossBarrageSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = BossArenaVariant.TWIN_CHAMBERS,
        speedTier = BossFightSpeed.OVERDRIVE,
        startingLives = 2,
      ),
      seed = 77L,
    )
    assertNotNull("Twin Chambers should populate rivalChamber", engine.snapshot.rivalChamber)

    engine.setPlayerMoveInput(isP1 = true, moveAxis = 1f)
    for (i in 0 until 45) {
      engine.step(BossBarrageEngine.FIXED_DT, ev)
    }
    val movedRightX = engine.snapshot.primaryChamber.p1!!.x
    assertTrue("P1 should steer right ($movedRightX > 0.5f)", movedRightX > 0.55f)
    assertTrue("P1 must stay <= MAX_X", movedRightX <= BossBarrageEngine.MAX_X)

    // Direct slide steering
    engine.setPlayerDirectTargetX(isP1 = true, targetX = 0.25f)
    for (i in 0 until 60) {
      engine.step(BossBarrageEngine.FIXED_DT, ev)
    }
    assertTrue("Direct slide should bring P1 near 0.25f", kotlin.math.abs(engine.snapshot.primaryChamber.p1!!.x - 0.25f) < 0.08f)

    // Keep standing still until one player is eliminated with 1 life
    engine.resetMatch(
      BossBarrageSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = BossArenaVariant.CENTRAL_TITAN,
        speedTier = BossFightSpeed.BULLET_STORM,
        startingLives = 1,
        cpuDifficulty = CpuDifficulty.ACE,
      ),
      seed = 99L,
    )
    ev.clear()
    for (i in 0 until 1800) {
      engine.step(BossBarrageEngine.FIXED_DT, ev)
      if (engine.snapshot.winnerIsP1 != null) break
    }
    assertNotNull("Boss barrage should crown a last-one-standing winner", engine.snapshot.winnerIsP1)
    assertTrue(ev.contains(BossSoundEvent.PLAYER_ELIMINATED))
  }

  @Test
  fun floorDropTilesCrackFallAndEliminateRunnerWhoStandsOnVoid() {
    val engine = FloorDropEngine()
    engine.resetMatch(
      FloorDropSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = FloorDropVariant.CRUMBLE_TRAIL,
        gridSize = FloorGridSize.GRID_5X5,
        startingLives = 1,
      ),
      seed = 123L,
    )
    assertEquals(25, engine.snapshot.tiles.size)
    assertEquals(25, engine.snapshot.solidCount)

    val ev = mutableListOf<FloorSoundEvent>()
    // Move P1 across floor -> Crumble Trail cracks stepped-off tile
    engine.setPlayerInput(isP1 = true, dx = 1f, dy = 0f)
    for (i in 0 until 60) {
      engine.step(FloorDropEngine.FIXED_DT, ev)
    }
    assertTrue("Stepping off tiles should emit crack events", ev.contains(FloorSoundEvent.TILE_CRACK))
    assertTrue(
      "At least some tiles should warn or drop while keeping >=28% safe",
      engine.snapshot.tiles.any { it.phase != TilePhase.SOLID },
    )

    // Stop moving and step until P1 or P2 falls into abyss
    engine.setPlayerInput(isP1 = true, dx = 0f, dy = 0f)
    for (i in 0 until 1200) {
      engine.step(FloorDropEngine.FIXED_DT, ev)
      if (engine.snapshot.winnerIsP1 != null) break
    }
    assertNotNull("Trapfloor Run should crown winner after a runner falls with 1 life", engine.snapshot.winnerIsP1)
    assertTrue(ev.contains(FloorSoundEvent.TILE_DROP))
    assertTrue(ev.contains(FloorSoundEvent.PLAYER_ELIMINATED))
  }

  @Test
  fun guitarDuelHitsNotesBuildsComboAndFinishesWithWinner() {
    val engine = GuitarDuelEngine()
    engine.resetMatch(
      GuitarDuelSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        trackId = GuitarTrackId.DRAGON_SHRED,
        chartDifficulty = GuitarChartDifficulty.ROCKER,
        cpuDifficulty = CpuDifficulty.ROOKIE,
      ),
      seed = 55L,
    )

    val ev = mutableListOf<GuitarSoundEvent>()
    val hitAttempted = HashSet<Int>()
    var sawHitJudgment = false
    var maxCombo = 0

    val totalSteps = ((GuitarTrackId.DRAGON_SHRED.durationSec + 2f) / GuitarDuelEngine.FIXED_DT).toInt()
    for (step in 0..totalSteps) {
      engine.step(GuitarDuelEngine.FIXED_DT, ev)

      // Whenever a visible note crosses near STRIKE_Y, tap its lane cleanly
      val p1 = engine.snapshot.p1
      if (p1.combo > maxCombo) maxCombo = p1.combo
      if (p1.lastJudgment == HitJudgment.PERFECT || p1.lastJudgment == HitJudgment.GREAT) {
        sawHitJudgment = true
      }

      for (note in p1.visibleNotes) {
        if (!note.isSustainActive && note.id !in hitAttempted && kotlin.math.abs(note.progressY - GuitarDuelEngine.STRIKE_Y) <= 0.03f) {
          hitAttempted.add(note.id)
          engine.setLanePressed(isP1 = true, lane = note.lane, pressed = true, events = ev)
          if (note.tailLengthY <= 0.01f) {
            engine.setLanePressed(isP1 = true, lane = note.lane, pressed = false, events = ev)
          }
        }
      }

      if (engine.snapshot.winnerIsP1 != null) break
    }

    assertTrue("P1 hitting notes on the strike bar should land PERFECT/GREAT judgments", sawHitJudgment)
    assertTrue("Hitting consecutive notes should build combo >= 5 (got $maxCombo)", maxCombo >= 5)
    assertTrue("P1 should accumulate positive score (${engine.snapshot.p1.score})", engine.snapshot.p1.score > 500)
    assertTrue("Should emit HitNote guitar riff audio events", ev.any { it is GuitarSoundEvent.HitNote })
    assertEquals("Accurate P1 shred should defeat Rookie CPU", true, engine.snapshot.winnerIsP1)
  }
}
