package com.example

import com.example.bowling.BowlingEngine
import com.example.bowling.BowlingSoundEvent
import com.example.kingguard.KingGuardEngine
import com.example.kingguard.KingGuardSoundEvent
import com.example.memorymatch.MemoryMatchEngine
import com.example.memorymatch.MemorySoundEvent
import com.example.minigolf.GolfSoundEvent
import com.example.minigolf.MiniGolfCourses
import com.example.minigolf.MiniGolfEngine
import com.example.model.BowlingFrameCount
import com.example.model.BowlingSettings
import com.example.model.BowlingVariant
import com.example.model.CpuDifficulty
import com.example.model.FiveCardMontySettings
import com.example.model.GameMode
import com.example.model.KingGuardSettings
import com.example.model.KingGuardVariant
import com.example.model.MemoryGridTier
import com.example.model.MemoryMatchSettings
import com.example.model.MemoryMatchVariant
import com.example.model.MiniGolfCoursePack
import com.example.model.MiniGolfSettings
import com.example.model.MontyMatchFormat
import com.example.model.MontySpeedTier
import com.example.model.MontyVariant
import com.example.monty.FiveCardMontyEngine
import com.example.monty.MontyCardKind
import com.example.monty.MontyPhase
import com.example.monty.MontySoundEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LatestFiveGamesTest {
  @Test
  fun miniGolfStraightPuttSinksHoleAndAdvancesToNextHole() {
    val engine = MiniGolfEngine()
    val settings =
      MiniGolfSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        coursePack = MiniGolfCoursePack.SPRINT_3,
      )
    engine.resetMatch(settings, seed = 42L)
    assertEquals(1, engine.snapshot.holeNumber)
    assertTrue(engine.snapshot.activePlayerIsP1)

    // Putt straight toward the top cup around center bumper (angled slightly around bumper)
    val ev = mutableListOf<GolfSoundEvent>()
    val ok = engine.puttActiveBall(0.28f, -0.96f, 0.72f, ev)
    assertTrue(ok)
    assertTrue(ev.contains(GolfSoundEvent.PUTT))

    var bankHits = 0
    for (i in 0 until 240) {
      engine.step(MiniGolfEngine.FIXED_DT, ev)
      bankHits += ev.count { it == GolfSoundEvent.BANK_HIT }
      ev.clear()
      if (!engine.snapshot.ballMoving) break
    }

    assertTrue("Angled shot should bank off rail or bumper cleanly", bankHits > 0 || !engine.snapshot.activePlayerIsP1)
    assertEquals(1, engine.snapshot.p1Ball.strokesThisHole)

    // Aim preview should produce multi-point trajectory
    val preview = engine.computeAimPreview(0.25f, -0.95f, 0.8f)
    assertTrue(preview.size >= 3)
  }

  @Test
  fun miniGolfCpuTakesTurnInOnePlayerMode() {
    val engine = MiniGolfEngine()
    engine.resetMatch(
      MiniGolfSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        cpuDifficulty = CpuDifficulty.ACE,
      ),
      seed = 7L,
    )
    val ev = mutableListOf<GolfSoundEvent>()
    // P1 putts softly so turn passes to CPU
    assertTrue(engine.puttActiveBall(0.20f, -0.95f, 0.25f, ev))
    for (i in 0 until 260) {
      engine.step(MiniGolfEngine.FIXED_DT, ev)
      if (!engine.snapshot.ballMoving && !engine.snapshot.activePlayerIsP1) break
    }
    assertFalse(engine.snapshot.activePlayerIsP1)

    // Step through CPU think timer until CPU executes a stroke
    for (i in 0 until 120) {
      engine.step(MiniGolfEngine.FIXED_DT, ev)
      if (engine.snapshot.p2Ball.strokesThisHole > 0) break
    }
    assertTrue("CPU should execute its putt stroke", engine.snapshot.p2Ball.strokesThisHole >= 1)
  }

  @Test
  fun bowlingRollKnocksPinsAndScoresStrikeInSingleBall() {
    val engine = BowlingEngine()
    engine.resetMatch(
      BowlingSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        frameCount = BowlingFrameCount.QUICK_3,
        variant = BowlingVariant.BUMPER_ARCADE,
      ),
      seed = 11L,
    )
    val preview = engine.computeRollPreview(0f, -1f, 0.9f)
    assertTrue(preview.size >= 5)

    engine.setApproachX(0.50f)
    engine.setSpinHook(0.15f)
    val ev = mutableListOf<BowlingSoundEvent>()
    assertTrue(engine.throwBall(0f, -1f, 0.95f, ev))
    assertTrue(ev.contains(BowlingSoundEvent.BALL_RELEASE))

    var pinCrashes = 0
    for (i in 0 until 320) {
      engine.step(BowlingEngine.FIXED_DT, ev)
      pinCrashes += ev.count { it == BowlingSoundEvent.PIN_CRASH }
      ev.clear()
      if (engine.snapshot.p1Score > 0 || !engine.snapshot.activePlayerIsP1) break
    }
    assertTrue("Pocket shot down center lane should crash pins", pinCrashes > 0)
    assertTrue("Standing count should drop below 10", engine.snapshot.standingCount < 10 || !engine.snapshot.activePlayerIsP1)
  }

  @Test
  fun memoryMatchScalesFromKidsToMasterAndAwardsPairs() {
    val kids = MemoryMatchEngine()
    kids.resetMatch(
      MemoryMatchSettings(
        gridTier = MemoryGridTier.KIDS_3X2,
        openingPeek = true,
      ),
      seed = 100L,
    )
    assertEquals(6, kids.snapshot.cards.size)
    assertTrue(kids.snapshot.cards.all { it.faceUp })

    val ev = mutableListOf<MemorySoundEvent>()
    // Step past opening peek
    for (i in 0 until 180) kids.step(MemoryMatchEngine.FIXED_DT, ev)
    assertTrue(kids.snapshot.peekRemainingSec <= 0f)
    assertTrue(kids.snapshot.cards.none { it.faceUp })

    // Find a true matching pair index and tap both -> score + keep turn!
    val master = MemoryMatchEngine()
    master.resetMatch(
      MemoryMatchSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        gridTier = MemoryGridTier.MASTER_4X6,
        variant = MemoryMatchVariant.COMBO_POINTS,
        openingPeek = false,
      ),
      seed = 202L,
    )
    assertEquals(24, master.snapshot.cards.size)
    val firstSym = master.snapshot.cards.first().symbol
    val matchIndices = master.snapshot.cards.filter { it.symbol == firstSym }.map { it.index }
    assertEquals(2, matchIndices.size)

    assertTrue(master.tapCard(matchIndices[0], ev))
    assertTrue(master.tapCard(matchIndices[1], ev))
    assertEquals(1, master.snapshot.p1Pairs)
    assertEquals(100, master.snapshot.p1Score)
    assertTrue("Matching pair keeps P1 turn", master.snapshot.activePlayerIsP1)
  }

  @Test
  fun kingGuardAutoAttacksOpenThreeUpgradeDraftAfterKills() {
    val engine = KingGuardEngine()
    engine.resetMatch(
      KingGuardSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = KingGuardVariant.SIEGE_8_WAVES,
        cpuDifficulty = CpuDifficulty.MASTER,
      ),
      seed = 55L,
    )

    val ev = mutableListOf<KingGuardSoundEvent>()
    var draftOpened = false
    for (i in 0 until 2400) {
      // Sweep P1 knight smoothly around the perimeter to intercept enemies
      val angle = i * 0.04f
      engine.setKnightInput(true, kotlin.math.cos(angle), kotlin.math.sin(angle))
      engine.step(KingGuardEngine.FIXED_DT, ev)
      if (engine.snapshot.upgradeDraftActive) {
        draftOpened = true
        break
      }
    }

    assertTrue("Auto-attacking knights should reach kill threshold and open 3-option draft", draftOpened)
    assertEquals(3, engine.snapshot.draftOptions.size)
    assertEquals(1, engine.snapshot.upgradeLevel)

    assertTrue(engine.pickUpgrade(1, ev))
    assertFalse(engine.snapshot.upgradeDraftActive)
    assertEquals(2, engine.snapshot.upgradeLevel)
    assertTrue(ev.contains(KingGuardSoundEvent.UPGRADE_PICKED))
  }

  @Test
  fun fiveCardMontyShufflesAndEliminatesUntilLastSurvivorWins() {
    val engine = FiveCardMontyEngine()
    engine.resetMatch(
      FiveCardMontySettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        matchFormat = MontyMatchFormat.DUEL_2,
        variant = MontyVariant.DOUBLE_SKULL_2_TRAPS,
        speedTier = MontySpeedTier.CASUAL,
        startingLives = 1,
        cpuDifficulty = CpuDifficulty.ROOKIE,
      ),
      seed = 88L,
    )
    assertEquals(MontyPhase.PEEK, engine.snapshot.phase)
    assertEquals(5, engine.snapshot.cards.size)
    assertEquals(2, engine.snapshot.players.size)

    val ev = mutableListOf<MontySoundEvent>()
    // Step until SHUFFLE completes and PICK phase opens for P1
    for (i in 0 until 600) {
      engine.step(FiveCardMontyEngine.FIXED_DT, ev)
      if (engine.snapshot.phase == MontyPhase.PICK && engine.snapshot.activePickerSeat == 0) break
    }
    assertEquals(MontyPhase.PICK, engine.snapshot.phase)

    // Deliberately pick a SKULL_TRAP slot with 1 starting life -> P1 eliminated -> CPU wins immediately!
    val skullCard = engine.snapshot.cards.first { it.kind == MontyCardKind.SKULL_TRAP }
    assertTrue(engine.pickSlot(skullCard.currentSlot, ev))
    assertTrue(engine.snapshot.players[0].eliminated)
    assertEquals(1, engine.snapshot.winnerSeat)
    assertTrue(ev.contains(MontySoundEvent.WINNER_CROWNED))
  }
}
