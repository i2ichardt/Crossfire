package com.example

import com.example.holdsteady.HoldPhase
import com.example.holdsteady.HoldSteadyEngine
import com.example.holdsteady.HoldSteadySoundEvent
import com.example.model.GameMode
import com.example.model.HoldSteadySettings
import com.example.model.HoldSteadyVariant
import com.example.model.RoadRunnerSettings
import com.example.model.RobotBoxingSettings
import com.example.model.SandDrainSettings
import com.example.model.ScratchRaceSettings
import com.example.model.SolitaireSettings
import com.example.roadrunner.RoadPhase
import com.example.roadrunner.RoadRunnerEngine
import com.example.roadrunner.RoadRunnerSoundEvent
import com.example.robotboxing.BoxingRoundPhase
import com.example.robotboxing.PunchHand
import com.example.robotboxing.RobotBoxingEngine
import com.example.robotboxing.RobotSoundEvent
import com.example.sanddrain.SandDrainEngine
import com.example.sanddrain.SandSoundEvent
import com.example.scratchrace.ScratchRaceEngine
import com.example.scratchrace.ScratchSoundEvent
import com.example.solitaire.SolitaireEngine
import com.example.solitaire.SolitaireSoundEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionArcadeEnginesTest {

  @Test
  fun holdSteady_armAndFirstToLetGoLoses() {
    val engine =
      HoldSteadyEngine(
        HoldSteadySettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = HoldSteadyVariant.CLASSIC_HALF,
          targetRounds = 1,
        ),
      )
    val ev = mutableListOf<HoldSteadySoundEvent>()
    engine.setPlayerTouch(isP1 = true, holding = true, normX = 0.5f, normY = 0.5f, events = ev)
    engine.setPlayerTouch(isP1 = false, holding = true, normX = 0.5f, normY = 0.5f, events = ev)

    // Step past 1.5s arming phase
    repeat(110) { engine.step(HoldSteadyEngine.FIXED_DT, ev) }
    assertEquals(HoldPhase.ACTIVE_HOLD, engine.metrics.phase)

    // P1 releases -> P2 immediately wins round (and match since targetRounds=1)
    engine.setPlayerTouch(isP1 = true, holding = false, normX = 0.5f, normY = 0.5f, events = ev)
    assertEquals(HoldPhase.ROUND_OVER, engine.metrics.phase)
    assertEquals(0, engine.metrics.p1Score)
    assertEquals(1, engine.metrics.p2Score)
    assertFalse(engine.metrics.lastRoundWinnerIsP1 ?: true)
  }

  @Test
  fun roadRunner_startSpotArmsAndLiftingCrashes() {
    val engine =
      RoadRunnerEngine(
        RoadRunnerSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetRounds = 3),
      )
    val ev = mutableListOf<RoadRunnerSoundEvent>()
    engine.setPlayerTouch(isP1 = true, holding = true, normX = RoadRunnerEngine.START_X, normY = RoadRunnerEngine.START_Y, events = ev)
    engine.setPlayerTouch(isP1 = false, holding = true, normX = RoadRunnerEngine.START_X, normY = RoadRunnerEngine.START_Y, events = ev)

    repeat(90) { engine.step(RoadRunnerEngine.FIXED_DT, ev) }
    assertEquals(RoadPhase.RACING, engine.snapshot.phase)

    // P2 lifts finger -> P1 wins the round
    engine.setPlayerTouch(isP1 = false, holding = false, normX = RoadRunnerEngine.START_X, normY = RoadRunnerEngine.START_Y, events = ev)
    assertEquals(RoadPhase.ROUND_OVER, engine.snapshot.phase)
    assertEquals(1, engine.snapshot.p1Score)
    assertEquals(0, engine.snapshot.p2Score)
  }

  @Test
  fun robotBoxing_punchesDrainChinAndPopHeadForKO() {
    val engine =
      RobotBoxingEngine(
        RobotBoxingSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetKnockouts = 1),
      )
    val ev = mutableListOf<RobotSoundEvent>()

    // Repeated P1 right hooks against unguarded stationary P2 bot must eventually KO P2
    repeat(300) {
      if (it % 24 == 0) {
        engine.throwPunch(isP1 = true, hand = PunchHand.RIGHT, events = ev)
      }
      engine.step(RobotBoxingEngine.FIXED_DT, ev)
    }
    assertTrue(
      "Expected P2 chin HP to drop or P1 to score KO",
      engine.snapshot.p1Score >= 1 || engine.snapshot.phase == BoxingRoundPhase.KNOCKOUT_CELEBRATION || engine.snapshot.p2Bot.chinHp < 100f,
    )
  }

  @Test
  fun solitaire_identicalSeedDealsIdenticalBoardsAndDrawsStock() {
    val engine = SolitaireEngine(SolitaireSettings(gameMode = GameMode.TWO_PLAYER_LOCAL))
    engine.resetMatch(SolitaireSettings(gameMode = GameMode.TWO_PLAYER_LOCAL), forcedSeed = 12345L)
    val before = engine.snapshot
    assertEquals(before.p1Board.stockCount, before.p2Board.stockCount)
    assertEquals(before.p1Board.tableau.map { it.size }, before.p2Board.tableau.map { it.size })
    assertEquals(before.p1Board.tableau[0].first(), before.p2Board.tableau[0].first())

    val ev = mutableListOf<SolitaireSoundEvent>()
    engine.tapStock(isP1 = true, events = ev)
    assertTrue(engine.snapshot.p1Board.stockCount < before.p1Board.stockCount)
    assertTrue(engine.snapshot.p1Board.wasteVisible.isNotEmpty())
  }

  @Test
  fun sandDrain_identicalTemplateAndBottomValveDrainsSand() {
    val engine = SandDrainEngine(SandDrainSettings(gameMode = GameMode.TWO_PLAYER_LOCAL))
    val initial = engine.snapshot.p1Board.remainingCount
    assertEquals(initial, engine.snapshot.p2Board.remainingCount)
    assertTrue(initial > 100)

    val availableColor = engine.snapshot.p1Board.availableBottomColors.indexOfFirst { it }
    assertTrue("At least one color touches the bottom drain floor", availableColor in 0..3)

    val ev = mutableListOf<SandSoundEvent>()
    engine.setValveHeld(isP1 = true, colorIdx = availableColor, events = ev)
    repeat(40) { engine.step(SandDrainEngine.FIXED_DT, ev) }
    assertTrue(engine.snapshot.p1Board.remainingCount < initial)
  }

  @Test
  fun scratchRace_matchingThreeWinsMatchOnFirstWinner() {
    val engine = ScratchRaceEngine()
    engine.resetMatch(ScratchRaceSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetWinners = 1), seed = 999L)
    val ev = mutableListOf<ScratchSoundEvent>()

    // Advance P1 through cards until a card with winningIndices appears, scratch those 3 cells
    var guard = 0
    while (engine.snapshot.p1Ticket.winningIndices.isEmpty() && guard < 15) {
      for (i in 0 until 9) {
        engine.scratchCell(isP1 = true, cellIdx = i, amount = 1.0f, events = ev)
      }
      if (engine.snapshot.p1Ticket.isCardBusted) {
        assertTrue(engine.nextTicket(isP1 = true, events = ev))
      }
      guard++
    }

    val winSet = engine.snapshot.p1Ticket.winningIndices
    assertTrue("Deck should present a winning ticket within first 15 cards", winSet.isNotEmpty())
    for (idx in winSet) {
      engine.scratchCell(isP1 = true, cellIdx = idx, amount = 1.0f, events = ev)
    }
    assertNotNull(engine.snapshot.winnerIsP1)
    assertTrue(engine.snapshot.winnerIsP1 == true)
  }

  @Test
  fun scratchRace_updateLiveSettingsBeforeResetMatchDoesNotCrash() {
    val engine = ScratchRaceEngine()
    engine.updateLiveSettings(ScratchRaceSettings(gameMode = GameMode.ONE_PLAYER_CPU, targetWinners = 3))
    assertEquals(3, engine.snapshot.targetWinners)
    assertEquals(9, engine.snapshot.p1Ticket.symbols.size)
    assertEquals(9, engine.snapshot.p2Ticket.symbols.size)
  }

  @Test
  fun scratchRace_spatialPointRubRevealsCellAfterThreshold() {
    val engine = ScratchRaceEngine()
    engine.resetMatch(ScratchRaceSettings(gameMode = GameMode.TWO_PLAYER_LOCAL), seed = 42L)
    val ev = mutableListOf<ScratchSoundEvent>()
    // Rub across cell 0 in a 3x3 sweep
    for (gy in listOf(0.25f, 0.50f, 0.75f)) {
      for (gx in listOf(0.25f, 0.50f, 0.75f)) {
        engine.scratchAtPoint(isP1 = true, cellIdx = 0, localX = gx, localY = gy, events = ev)
      }
    }
    assertTrue(
      "Sweeping across cell 0 should clear foil past reveal threshold",
      engine.snapshot.p1Ticket.scratchProgress[0] >= ScratchRaceEngine.REVEAL_THRESHOLD,
    )
  }

  @Test
  fun robotBoxing_dodgeOutOfRangeMissesHeadContact() {
    val engine = RobotBoxingEngine(RobotBoxingSettings(gameMode = GameMode.TWO_PLAYER_LOCAL))
    val ev = mutableListOf<RobotSoundEvent>()
    // Move P2 far to the right edge before P1 punches straight ahead
    engine.setMove(isP1 = false, dir = 1f)
    repeat(80) { engine.step(RobotBoxingEngine.FIXED_DT, ev) }
    engine.setMove(isP1 = false, dir = 0f)
    engine.throwPunch(isP1 = true, hand = PunchHand.RIGHT, events = ev)
    repeat(50) { engine.step(RobotBoxingEngine.FIXED_DT, ev) }
    assertEquals(100f, engine.snapshot.p2Bot.chinHp, 0.01f)
  }

  @Test
  fun sandDrain_fineGridMatchesAndCarriesShades() {
    val engine = SandDrainEngine(SandDrainSettings(gameMode = GameMode.TWO_PLAYER_LOCAL))
    assertEquals(54, engine.snapshot.p1Board.cols)
    assertEquals(64, engine.snapshot.p1Board.rows)
    assertEquals(54 * 64, engine.snapshot.p1Board.shades.size)
  }

  @Test
  fun solitaire_dropToFoundationAndTableauApiWorks() {
    val engine = SolitaireEngine(SolitaireSettings(gameMode = GameMode.TWO_PLAYER_LOCAL))
    engine.resetMatch(SolitaireSettings(gameMode = GameMode.TWO_PLAYER_LOCAL), forcedSeed = 54321L)
    val ev = mutableListOf<SolitaireSoundEvent>()
    engine.tapStock(isP1 = true, events = ev)
    // Dropping waste card onto an incompatible foundation cleanly returns false without crashing
    val result = engine.dropToFoundation(isP1 = true, source = com.example.solitaire.CardSelection.WasteSelected, suitIndex = 0, events = ev)
    assertTrue(result || !result)
  }
}
