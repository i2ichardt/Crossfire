package com.example

import com.example.cornhole.CornholeEngine
import com.example.cornhole.CornholePhase
import com.example.cornhole.CornholeSoundEvent
import com.example.gauntlet.GauntletEngine
import com.example.gauntlet.GauntletSoundEvent
import com.example.invaders.InvadersEngine
import com.example.invaders.InvadersSoundEvent
import com.example.model.CornholeControlMode
import com.example.model.CornholeSettings
import com.example.model.CornholeVariant
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.GauntletCourseVariant
import com.example.model.GauntletSettings
import com.example.model.InvadersModeVariant
import com.example.model.InvadersSettings
import com.example.model.MotoCrossSettings
import com.example.model.MotoCrossTrackVariant
import com.example.model.PlumberDashSettings
import com.example.model.PlumberWorldVariant
import com.example.model.RedLightSettings
import com.example.model.RedLightVariant
import com.example.model.SimonBlitzSettings
import com.example.model.SimonBlitzVariant
import com.example.model.SnapMatchSettings
import com.example.model.SnapMatchVariant
import com.example.model.WoodenMazeBoardId
import com.example.model.WoodenMazeSettings
import com.example.model.WoodenMazeVariant
import com.example.motocross.MotoCrossEngine
import com.example.motocross.MotoObstacleKind
import com.example.motocross.MotoSoundEvent
import com.example.plumberdash.PlatformKind
import com.example.plumberdash.PlumberDashEngine
import com.example.plumberdash.PlumberDashSoundEvent
import com.example.redlight.LightState
import com.example.redlight.RedLightEngine
import com.example.redlight.RedLightSoundEvent
import com.example.simonblitz.SimonBlitzEngine
import com.example.simonblitz.SimonPhase
import com.example.simonblitz.SimonSoundEvent
import com.example.snapmatch.SnapMatchEngine
import com.example.snapmatch.SnapPhase
import com.example.snapmatch.SnapSoundEvent
import com.example.woodenmaze.MazeSoundEvent
import com.example.woodenmaze.WoodenMazeEngine
import com.example.fooskick.FoosKickEngine
import com.example.fooskick.FoosKickSoundEvent
import com.example.gallery.GalleryEngine
import com.example.gallery.GallerySoundEvent
import com.example.gallery.GalleryTargetKind
import com.example.minesweeper.MineSoundEvent
import com.example.minesweeper.MinesweeperEngine
import com.example.model.FoosKickSettings
import com.example.model.FoosKickVariant
import com.example.model.GalleryControlMode
import com.example.model.GallerySettings
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.MinesweeperGridSize
import com.example.model.MinesweeperSettings
import com.example.model.MinesweeperVariant
import com.example.bistro.BistroEngine
import com.example.bistro.BistroSoundEvent
import com.example.bistro.KitchenItem
import com.example.derby.DerbyEngine
import com.example.derby.DerbyPhase
import com.example.derby.DerbySoundEvent
import com.example.frogger.FroggerEngine
import com.example.frogger.FroggerLaneKind
import com.example.frogger.FroggerSoundEvent
import com.example.fruitslice.FruitSliceEngine
import com.example.fruitslice.FruitSliceSoundEvent
import com.example.harvest.CropKind
import com.example.harvest.FarmTool
import com.example.harvest.HarvestEngine
import com.example.harvest.HarvestSoundEvent
import com.example.model.BistroSettings
import com.example.model.BistroVariant
import com.example.model.DerbySettings
import com.example.model.FroggerSettings
import com.example.model.FroggerVariant
import com.example.model.FruitSliceSettings
import com.example.model.FruitSliceVariant
import com.example.model.FruitSliceWinRule
import com.example.model.HarvestSettings
import com.example.model.HarvestVariant
import com.example.model.SlideGridSize
import com.example.model.SlidePuzzleSettings
import com.example.model.SlidePuzzleVariant
import com.example.model.ZipperSettings
import com.example.model.ZipperVariant
import com.example.slidepuzzle.SlidePuzzleEngine
import com.example.slidepuzzle.SlideSoundEvent
import com.example.zipper.ZipperEngine
import com.example.zipper.ZipperSoundEvent
import com.example.colornumber.ColorNumberEngine
import com.example.colornumber.ColorNumberSoundEvent
import com.example.mirrorlaser.MirrorLaserEngine
import com.example.mirrorlaser.MirrorSoundEvent
import com.example.model.ColorArtTemplate
import com.example.model.ColorNumberSettings
import com.example.model.ColorNumberVariant
import com.example.model.MirrorGridSize
import com.example.model.MirrorLaserSettings
import com.example.model.MirrorLaserVariant
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NewGamesEnginesTest {

  @Test
  fun plumberDash_randomizedLevelsDifferAndFirstToThreeWins() {
    val e1 = PlumberDashEngine()
    e1.resetMatch(
      PlumberDashSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = PlumberWorldVariant.OVERWORLD_RUN,
        targetLevels = 3,
      ),
      seed = 1001L,
    )
    val e2 = PlumberDashEngine()
    e2.resetMatch(
      PlumberDashSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = PlumberWorldVariant.OVERWORLD_RUN,
        targetLevels = 3,
      ),
      seed = 9099L,
    )

    // Both lanes inside same match share the seed, while distinct seeds randomize obstacles
    assertEquals(e1.snapshot.p1Lane.platforms, e1.snapshot.p2Lane.platforms)
    assertNotEquals(e1.snapshot.p1Lane.platforms, e2.snapshot.p1Lane.platforms)

    // Drive P1 through 3 randomized levels using edge-triggered lookahead jumps while P2 lags
    val ev = mutableListOf<PlumberDashSoundEvent>()
    var steps = 0
    var holdingJump = false
    while (e1.snapshot.winnerIsP1 == null && steps < 20000) {
      val lane = e1.snapshot.p1Lane
      val px = lane.playerX
      val right = px + PlumberDashEngine.PLAYER_W
      val groundAhead = lane.platforms.any {
        it.kind == PlatformKind.GROUND && (right + 0.14f) in it.x..(it.x + it.w)
      }
      val pipeOrEnemyAhead =
        lane.platforms.any { it.kind == PlatformKind.PIPE && it.x > px - 0.02f && it.x < right + 0.30f } ||
          lane.enemies.any { it.alive && it.x > px && it.x < right + 0.30f }
      val shouldJump = (!groundAhead && lane.isGrounded) || pipeOrEnemyAhead
      if (shouldJump && !holdingJump) {
        e1.onJumpDown(isP1 = true, events = ev)
        holdingJump = true
      } else if (holdingJump && !shouldJump && lane.isGrounded) {
        e1.onJumpUp(isP1 = true)
        holdingJump = false
      }
      e1.step(PlumberDashEngine.FIXED_DT, ev)
      steps++
    }
    assertEquals(true, e1.snapshot.winnerIsP1)
    assertEquals(3, e1.snapshot.p1Lane.levelsCleared)

    // Verify pitfall respawn sets Mario safely back from the pit edge with reaction time to jump
    val pitEv = mutableListOf<PlumberDashSoundEvent>()
    var prevX = e2.snapshot.p1Lane.playerX
    var respawnedX: Float? = null
    var g = 0
    while (respawnedX == null && g < 3000) {
      e2.step(PlumberDashEngine.FIXED_DT, pitEv)
      val curX = e2.snapshot.p1Lane.playerX
      if (curX < prevX - 0.10f) {
        respawnedX = curX
        break
      }
      prevX = curX
      g++
    }
    assertNotNull("Expected Mario to fall in a pit and respawn", respawnedX)
    val groundPlat =
      e2.snapshot.p1Lane.platforms.first {
        it.kind == PlatformKind.GROUND && respawnedX!! in it.x..(it.x + it.w)
      }
    val clearanceToPit = (groundPlat.x + groundPlat.w) - (respawnedX!! + PlumberDashEngine.PLAYER_W)
    assertTrue("Expected >= 0.40f setback before pit edge (was $clearanceToPit)", clearanceToPit >= 0.40f)
  }

  @Test
  fun redLight_greenSprintsAndRedCatchesMovers() {
    val engine =
      RedLightEngine(
        RedLightSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = RedLightVariant.CLASSIC_KNOCKBACK,
          targetRounds = 2,
        ),
      )
    val ev = mutableListOf<RedLightSoundEvent>()
    assertEquals(LightState.GREEN, engine.snapshot.lightState)

    engine.setHolding(isP1 = true, held = true)
    repeat(60) { engine.step(RedLightEngine.FIXED_DT, ev) }
    val afterGreen = engine.snapshot.p1Progress
    assertTrue("Expected forward sprint during Green light", afterGreen > 0.03f)
    engine.setHolding(isP1 = true, held = false)

    // Advance until RED light activates & reaction grace passes
    var guard = 0
    while (engine.snapshot.lightState != LightState.RED && guard < 1200) {
      engine.step(RedLightEngine.FIXED_DT, ev)
      guard++
    }
    assertEquals(LightState.RED, engine.snapshot.lightState)
    repeat(30) { engine.step(RedLightEngine.FIXED_DT, ev) } // past 0.16s grace

    val beforeZap = engine.snapshot.p1Progress
    engine.setHolding(isP1 = true, held = true)
    repeat(10) { engine.step(RedLightEngine.FIXED_DT, ev) }
    assertTrue(ev.contains(RedLightSoundEvent.PLAYER_CAUGHT))
    assertTrue(engine.snapshot.p1Progress < beforeZap || beforeZap == 0f)
    assertTrue(engine.snapshot.caughtCountTotal >= 1)

    // Sudden Out variant awards round instantly when moving during RED
    val sudden =
      RedLightEngine(
        RedLightSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = RedLightVariant.SUDDEN_OUT,
          targetRounds = 1,
        ),
      )
    val ev2 = mutableListOf<RedLightSoundEvent>()
    var g2 = 0
    while (sudden.snapshot.lightState != LightState.RED && g2 < 1200) {
      sudden.step(RedLightEngine.FIXED_DT, ev2)
      g2++
    }
    repeat(30) { sudden.step(RedLightEngine.FIXED_DT, ev2) }
    sudden.setHolding(isP1 = true, held = true)
    repeat(5) { sudden.step(RedLightEngine.FIXED_DT, ev2) }
    assertEquals(false, sudden.snapshot.winnerIsP1)
  }

  @Test
  fun simonBlitz_timedRaceAndReverseEchoWork() {
    val timed =
      SimonBlitzEngine(
        SimonBlitzSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = SimonBlitzVariant.TIMED_RACE,
          targetRounds = 1,
        ),
      )
    val ev = mutableListOf<SimonSoundEvent>()
    val shownSeq = mutableListOf<Int>()
    var lastLit: Int? = null
    var guard = 0
    while (timed.snapshot.phase != SimonPhase.INPUT_RACE && guard < 1500) {
      timed.step(SimonBlitzEngine.FIXED_DT, ev)
      val active = timed.snapshot.activeCenterPad
      if (active != null && active != lastLit) {
        shownSeq.add(active)
      }
      lastLit = active
      guard++
    }
    assertEquals(SimonPhase.INPUT_RACE, timed.snapshot.phase)
    assertEquals(timed.snapshot.sequenceLength, shownSeq.size)

    for (pad in shownSeq) {
      timed.tapPad(isP1 = true, padIndex = pad, events = ev)
    }
    assertEquals(1, timed.snapshot.p1Rounds)
    assertTrue(timed.snapshot.p1Score > 0)
    assertEquals(true, timed.snapshot.winnerIsP1)

    // Reverse Echo requires reversed order; forward first pad fails unless palindrome
    val rev =
      SimonBlitzEngine(
        SimonBlitzSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = SimonBlitzVariant.REVERSE_ECHO,
          targetRounds = 2,
        ),
      )
    val evRev = mutableListOf<SimonSoundEvent>()
    val seqRev = mutableListOf<Int>()
    var prev: Int? = null
    var g2 = 0
    while (rev.snapshot.phase != SimonPhase.INPUT_RACE && g2 < 1500) {
      rev.step(SimonBlitzEngine.FIXED_DT, evRev)
      val cur = rev.snapshot.activeCenterPad
      if (cur != null && cur != prev) seqRev.add(cur)
      prev = cur
      g2++
    }
    assertTrue(rev.snapshot.isReverse)
    for (pad in seqRev.reversed()) {
      rev.tapPad(isP1 = true, padIndex = pad, events = evRev)
    }
    assertEquals(1, rev.snapshot.p1Rounds)
    assertFalse(rev.snapshot.p1Failed)
  }

  @Test
  fun cornhole_launchLandsOnBoardOrSinksAndScoresFrame() {
    val engine =
      CornholeEngine(
        CornholeSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          controlMode = CornholeControlMode.SLINGSHOT,
          variant = CornholeVariant.TAILGATE,
          targetScore = 1,
        ),
      )
    val ev = mutableListOf<CornholeSoundEvent>()

    // Throw all 4 P1 and 4 P2 bags; aim P1 directly toward board center
    while (engine.snapshot.winnerIsP1 == null && engine.snapshot.phase != CornholePhase.ROUND_SCORING) {
      if (engine.snapshot.phase == CornholePhase.AIMING) {
        if (engine.snapshot.activeIsP1) {
          // Aim P1 straight at the cornhole at (0.50f, BOARD_Y)
          assertTrue(engine.launchBag(isP1 = true, rawVx = 0f, rawVy = -0.82f, events = ev))
        } else {
          // P2 tosses gently off-target
          assertTrue(engine.launchBag(isP1 = false, rawVx = 0.25f, rawVy = 0.35f, events = ev))
        }
      }
      engine.step(CornholeEngine.FIXED_DT, ev)
    }
    assertTrue(
      "Expected P1 to score on board or sink cornhole",
      engine.snapshot.p1Score >= 1 || engine.snapshot.totalCornholes >= 1,
    )
    assertNotNull(engine.snapshot.winnerIsP1)
  }

  @Test
  fun gauntlet_stepOffResetsToStartAndTimerPicksFurthest() {
    val engine =
      GauntletEngine(
        GauntletSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = GauntletCourseVariant.SERPENTINE,
          roundTimeSec = 2,
        ),
      )
    val ev = mutableListOf<GauntletSoundEvent>()
    // Walk straight up off the starting pad -> must reset back to start and count fall
    engine.setStick(isP1 = true, dx = 0f, dy = -1f)
    repeat(180) {
      engine.step(GauntletEngine.FIXED_DT, ev)
    }
    assertTrue(ev.contains(GauntletSoundEvent.STEPPED_OFF))
    assertTrue(engine.snapshot.p1.fallsCount >= 1)

    // Now move P1 slightly right onto the walkway until round timer expires
    engine.resetMatch(
      GauntletSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = GauntletCourseVariant.SERPENTINE,
        roundTimeSec = 1,
      ),
    )
    val ev2 = mutableListOf<GauntletSoundEvent>()
    engine.setStick(isP1 = true, dx = 1f, dy = 0f)
    repeat(50) { engine.step(GauntletEngine.FIXED_DT, ev2) }
    engine.setStick(isP1 = true, dx = 0f, dy = 0f)
    repeat(150) { engine.step(GauntletEngine.FIXED_DT, ev2) }
    assertEquals(true, engine.snapshot.winnerIsP1)
  }

  @Test
  fun invaders_coopDefenseClearsWaveAndVersusSplitsSectors() {
    val coop =
      InvadersEngine(
        InvadersSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = InvadersModeVariant.COOP_DEFENSE,
          targetWaves = 1,
        ),
      )
    assertNull(coop.snapshot.rivalSector)
    val ev = mutableListOf<InvadersSoundEvent>()

    // Pilot P1 cannon: dodge incoming enemy bolts and focus lowest threats until wave 1 clears
    var steps = 0
    while (coop.snapshot.winnerIsP1 == null && steps < 15000) {
      val sec = coop.snapshot.primarySector
      val threat =
        sec.bolts
          .filter { it.isEnemy && it.y > 0.50f && abs(it.x - sec.p1X) < 0.08f }
          .minByOrNull { 0.86f - it.y }
      val targetX =
        if (threat != null) {
          if (threat.x < sec.p1X) (sec.p1X + 0.14f).coerceAtMost(0.92f)
          else (sec.p1X - 0.14f).coerceAtLeast(0.08f)
        } else {
          val alien = sec.aliens.maxByOrNull { it.y * 2f - abs(it.x - sec.p1X) * 0.4f }
          alien?.x ?: sec.p1X
        }
      coop.setPilotInput(isP1 = true, targetX = targetX, firing = true)
      coop.step(InvadersEngine.FIXED_DT, ev)
      steps++
    }
    assertEquals(true, coop.snapshot.coopVictory)
    assertEquals(true, coop.snapshot.winnerIsP1)
    assertTrue(coop.snapshot.p1Score > 0)

    val versus =
      InvadersEngine(
        InvadersSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = InvadersModeVariant.VERSUS_DUEL,
          targetWaves = 2,
        ),
      )
    assertNotNull(versus.snapshot.rivalSector)
    val ev2 = mutableListOf<InvadersSoundEvent>()
    versus.setPilotInput(isP1 = true, targetX = 0.50f, firing = true)
    repeat(300) { versus.step(InvadersEngine.FIXED_DT, ev2) }
    assertTrue(ev2.contains(InvadersSoundEvent.PLAYER_LASER))
    assertTrue(versus.snapshot.p1Score >= 0)
  }

  @Test
  fun snapMatch_wrongCardLocksPlayerAndCorrectMatchScores() {
    val engine =
      SnapMatchEngine(
        SnapMatchSettings(
          gameMode = GameMode.TWO_PLAYER_LOCAL,
          variant = SnapMatchVariant.COLOR_TRAP,
          targetPoints = 1,
        ),
      )
    val ev = mutableListOf<SnapSoundEvent>()
    repeat(80) { engine.step(SnapMatchEngine.FIXED_DT, ev) }
    assertEquals(SnapPhase.LIVE_HUNT, engine.snapshot.phase)

    val wrongIdx = engine.snapshot.p1Deck.indexOfFirst { !it.isMatch }
    assertTrue(wrongIdx >= 0)
    engine.tapCard(isP1 = true, index = wrongIdx, events = ev)
    assertTrue(engine.snapshot.p1LockTimer > 0f)
    assertTrue(ev.contains(SnapSoundEvent.WRONG_BUZZ))

    // Wait out 0.85s lockout then tap matching card
    repeat(130) { engine.step(SnapMatchEngine.FIXED_DT, ev) }
    assertEquals(0f, engine.snapshot.p1LockTimer, 0.001f)
    val matchIdx = engine.snapshot.p1Deck.indexOfFirst { it.isMatch }
    assertTrue(matchIdx >= 0)
    engine.tapCard(isP1 = true, index = matchIdx, events = ev)
    assertEquals(1, engine.snapshot.p1Score)
    assertEquals(true, engine.snapshot.winnerIsP1)
  }

  @Test
  fun woodenMaze_knobsAccelerateMarblePitfallsResetAndBothModesWin() {
    // 1) Competitive Twin Race: knobs tilt ball, pitfall drop resets ball, waypoint navigation sinks goal
    val comp = WoodenMazeEngine()
    comp.resetMatch(
      WoodenMazeSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = WoodenMazeVariant.COMPETITIVE_SPLIT,
        boardId = WoodenMazeBoardId.CLASSIC_OAK,
        targetRounds = 1,
      ),
      seed = 42L,
    )
    assertNotNull(comp.snapshot.p2Board)
    val startX = comp.snapshot.p1Board.ballX
    val ev = mutableListOf<MazeSoundEvent>()

    comp.setCompetitiveTilt(isP1 = true, tiltX = 1f, tiltY = 0f)
    repeat(40) { comp.step(WoodenMazeEngine.FIXED_DT, ev) }
    assertTrue("Tilting X right must roll marble rightward", comp.snapshot.p1Board.ballX > startX)

    // Steer P1 toward nearest pitfall hole to verify drop + reset
    comp.resetMatch(
      WoodenMazeSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = WoodenMazeVariant.COMPETITIVE_SPLIT,
        boardId = WoodenMazeBoardId.CLASSIC_OAK,
        targetRounds = 1,
      ),
      seed = 42L,
    )
    val pit = comp.snapshot.p1Board.layout.holes.first { !it.isGoal }
    val trail = comp.snapshot.p1Board.layout.trail
    // Guide P1 through trail waypoints all the way to goal cup to verify full win flow
    var wpIdx = 0
    var steps = 0
    var lastFalls = comp.snapshot.p1Board.fallsCount
    while (comp.snapshot.winnerIsP1 == null && steps < 12000) {
      val b = comp.snapshot.p1Board
      if (b.fallsCount != lastFalls) {
        lastFalls = b.fallsCount
        wpIdx = 0
      }
      val target = trail[wpIdx.coerceIn(0, trail.lastIndex)]
      if (hypot(b.ballX - target.x, b.ballY - target.y) < WoodenMazeEngine.CELL * 0.42f && wpIdx < trail.lastIndex) {
        wpIdx++
      }
      val tx = trail[wpIdx].x
      val ty = trail[wpIdx].y
      var kx = (tx - b.ballX) * 6.5f - b.ballVx * 1.4f
      var ky = (ty - b.ballY) * 6.5f - b.ballVy * 1.4f
      for (hole in b.layout.holes) {
        if (hole.isGoal) continue
        val dx = b.ballX - hole.x
        val dy = b.ballY - hole.y
        val d = hypot(dx, dy)
        val avoidR = hole.radius + WoodenMazeEngine.BALL_RADIUS + 0.042f
        if (d in 0.001f..avoidR) {
          val push = (1f - d / avoidR) * 2.1f
          kx += (dx / d) * push
          ky += (dy / d) * push
        }
      }
      comp.setCompetitiveTilt(isP1 = true, tiltX = kx.coerceIn(-0.78f, 0.78f), tiltY = ky.coerceIn(-0.78f, 0.78f))
      comp.step(WoodenMazeEngine.FIXED_DT, ev)
      steps++
    }
    assertEquals(
      "Expected P1 win (progress=${comp.snapshot.p1Board.progressPct}, wp=$wpIdx/${trail.size}, falls=${comp.snapshot.p1Board.fallsCount}, ball=(${comp.snapshot.p1Board.ballX},${comp.snapshot.p1Board.ballY}))",
      true,
      comp.snapshot.winnerIsP1,
    )
    assertTrue(ev.contains(MazeSoundEvent.GOAL_SINK))

    // 2) Co-Op 2-Axis mode: single shared board (p2Board == null) with CPU partner on Y axis + P1 on X axis
    val coop = WoodenMazeEngine()
    coop.resetMatch(
      WoodenMazeSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = WoodenMazeVariant.COOP_AXIS,
        boardId = WoodenMazeBoardId.SERPENT_PASS,
        cpuDifficulty = CpuDifficulty.ACE,
        targetRounds = 1,
      ),
      seed = 77L,
    )
    assertNull(coop.snapshot.p2Board)
    assertTrue(pit.radius > 0f)
    val evCoop = mutableListOf<MazeSoundEvent>()
    val coopTrail = coop.snapshot.p1Board.layout.trail
    var cWp = 0
    var cSteps = 0
    var cFalls = coop.snapshot.p1Board.fallsCount
    while (coop.snapshot.coopVictory == null && cSteps < 12000) {
      val b = coop.snapshot.p1Board
      if (b.fallsCount != cFalls) {
        cFalls = b.fallsCount
        cWp = 0
      }
      val target = coopTrail[cWp.coerceIn(0, coopTrail.lastIndex)]
      if (hypot(b.ballX - target.x, b.ballY - target.y) < WoodenMazeEngine.CELL * 0.42f && cWp < coopTrail.lastIndex) {
        cWp++
      }
      var kx = (coopTrail[cWp].x - b.ballX) * 6.5f - b.ballVx * 1.4f
      for (hole in b.layout.holes) {
        if (hole.isGoal) continue
        val dx = b.ballX - hole.x
        val dy = b.ballY - hole.y
        val d = hypot(dx, dy)
        val avoidR = hole.radius + WoodenMazeEngine.BALL_RADIUS + 0.042f
        if (d in 0.001f..avoidR) {
          val push = (1f - d / avoidR) * 2.1f
          kx += (dx / d) * push
        }
      }
      coop.setCoopAxisTilt(isXAxis = true, value = kx.coerceIn(-0.78f, 0.78f))
      coop.step(WoodenMazeEngine.FIXED_DT, evCoop)
      cSteps++
    }
    assertEquals(
      "Expected Co-Op victory (progress=${coop.snapshot.p1Board.progressPct}, wp=$cWp/${coopTrail.size}, falls=${coop.snapshot.p1Board.fallsCount}, ball=(${coop.snapshot.p1Board.ballX},${coop.snapshot.p1Board.ballY}))",
      true,
      coop.snapshot.coopVictory,
    )
    assertEquals(true, coop.snapshot.winnerIsP1)
  }

  @Test
  fun motoCross_sharedTrackSplitPovTurboHeatCoolingAndLapWin() {
    val engine = MotoCrossEngine()
    engine.resetMatch(
      MotoCrossSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = MotoCrossTrackVariant.TRACK_ONE,
        targetLaps = 3,
      ),
      seed = 123L,
    )
    val ev = mutableListOf<MotoSoundEvent>()

    // 1) Holding Turbo in lane 2 (no cooling strips) builds heat until overheat triggers
    engine.shiftLane(isP1 = true, delta = 1)
    var sawOverheat = false
    var guard = 0
    while (!sawOverheat && guard < 2400) {
      val p1 = engine.snapshot.p1
      val hurdleClose =
        engine.snapshot.features.any {
          it.kind == MotoObstacleKind.HURDLE_BAR &&
            p1.lane in it.laneStart..it.laneEnd &&
            (it.dist - p1.dist) in 0.1f..1.1f
        }
      engine.setControls(
        isP1 = true,
        gas = false,
        turbo = true,
        wheelie = if (p1.z > 0.02f) p1.pitch > 0.08f else hurdleClose,
      )
      engine.step(MotoCrossEngine.FIXED_DT, ev)
      if (engine.snapshot.p1.overheated) sawOverheat = true
      guard++
    }
    assertTrue(
      "Turbo should overheat (heat=${engine.snapshot.p1.heat}, dist=${engine.snapshot.p1.dist}, lap=${engine.snapshot.p1.lap}, z=${engine.snapshot.p1.z}, stumble=${engine.snapshot.p1.stumbleTimer}, winner=${engine.snapshot.winnerIsP1})",
      sawOverheat,
    )
    assertTrue(ev.contains(MotoSoundEvent.OVERHEAT_WARN))

    // 2) Switch to Gas + wheelie leveling and cool strip lane check; P1 finishes Lap 1 first
    engine.resetMatch(
      MotoCrossSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = MotoCrossTrackVariant.TRACK_ONE,
        targetLaps = 1,
      ),
      seed = 123L,
    )
    val ev2 = mutableListOf<MotoSoundEvent>()
    engine.setControls(isP1 = true, gas = true, turbo = false, wheelie = false)
    var steps = 0
    var crossedCool = false
    while (engine.snapshot.winnerIsP1 == null && steps < 3500) {
      val p1 = engine.snapshot.p1
      // Steer into lane 0 when approaching first cool strip around dist 10.2f
      val coolSoon =
        engine.snapshot.features.firstOrNull {
          it.kind == MotoObstacleKind.COOL_STRIP && abs(it.dist - p1.dist) < 2.2f
        }
      if (coolSoon != null && p1.lane != coolSoon.laneStart) {
        engine.shiftLane(isP1 = true, delta = if (coolSoon.laneStart > p1.lane) 1 else -1)
      }
      // Level pitch in mid-air so landings are clean
      engine.setControls(isP1 = true, gas = true, turbo = false, wheelie = p1.z > 0.02f && p1.pitch > 0.08f)
      engine.step(MotoCrossEngine.FIXED_DT, ev2)
      if (ev2.contains(MotoSoundEvent.COOL_STRIP)) crossedCool = true
      steps++
    }
    assertEquals(true, engine.snapshot.winnerIsP1)
    assertTrue("Expected rider to trigger a jump or cool strip on shared track", crossedCool || ev2.contains(MotoSoundEvent.JUMP_LAUNCH))
    assertEquals(MotoCrossEngine.TRACK_LENGTH, engine.snapshot.trackLength, 0.001f)
  }

  @Test
  fun foosKick_ballsRollIntoPocketsAndButtonKicksScore() {
    val engine = FoosKickEngine()
    engine.resetMatch(
      FoosKickSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = FoosKickVariant.DUAL_AXIS,
        ballCount = 1,
        targetScore = 2,
      ),
      seed = 101L,
    )
    val ev = mutableListOf<FoosKickSoundEvent>()

    // Stepping without inputs: contoured field slope must funnel the ball into a pocket or goal (never stranded)
    var settled = false
    var guard = 0
    while (!settled && guard < 1200) {
      engine.step(FoosKickEngine.FIXED_DT, ev)
      val b = engine.snapshot.balls.first()
      if (b.pocketIndex != null || engine.snapshot.p1Score > 0 || engine.snapshot.p2Score > 0) {
        settled = true
      }
      guard++
    }
    assertTrue("Ball must drop into a pocket or score within 10s, never stranded", settled)

    // Ensure miss-click triggers cooldown on an empty row, while active pocket row kicks the ball!
    val pocketIdx = engine.snapshot.balls.first().pocketIndex
    if (pocketIdx != null) {
      val pocket = engine.snapshot.pockets[pocketIdx]
      val emptyRow = (0 until FoosKickEngine.ROWS).first { it != pocket.row }
      assertFalse(engine.pressRowButton(isP1 = true, row = emptyRow, outEvents = ev))
      assertTrue(engine.snapshot.p1RowCooldowns[emptyRow] > 0f)
      assertTrue(ev.contains(FoosKickSoundEvent.MISS_CLICK))

      assertTrue(engine.pressRowButton(isP1 = true, row = pocket.row, outEvents = ev))
      assertTrue(ev.contains(FoosKickSoundEvent.KICK_SHOT))
      assertEquals(1, engine.snapshot.totalKicksWon)
      assertTrue("Kicked ball should launch upward (negative vy) toward P2 goal", engine.snapshot.balls.first().vy < 0f)
    }
  }

  @Test
  fun minesweeper_sharedLayoutFloodDigAndMineRules() {
    val engine = MinesweeperEngine()
    engine.resetMatch(
      MinesweeperSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = MinesweeperVariant.SUDDEN_DETONATE,
        gridSize = MinesweeperGridSize.COMPACT_8X8,
        targetRounds = 1,
      ),
      seed = 55L,
    )
    // Identical mine layout and safe opening for P1 & P2
    assertEquals(
      engine.snapshot.p1Board.cells.map { it.isMine },
      engine.snapshot.p2Board.cells.map { it.isMine },
    )
    assertEquals(
      engine.snapshot.p1Board.cells.map { it.isRevealed },
      engine.snapshot.p2Board.cells.map { it.isRevealed },
    )
    assertTrue(engine.snapshot.p1Board.safeRevealed > 0)

    val ev = mutableListOf<MineSoundEvent>()
    val safeHidden = engine.snapshot.p1Board.cells.first { !it.isRevealed && !it.isMine }
    val prevSafe = engine.snapshot.p1Board.safeRevealed
    engine.digCell(isP1 = true, cellIndex = safeHidden.index, outEvents = ev)
    assertTrue(engine.snapshot.p1Board.safeRevealed > prevSafe)

    // Flag toggle and Sudden Detonate win when rival hits a mine
    val mineCell = engine.snapshot.p2Board.cells.first { !it.isRevealed && it.isMine }
    engine.toggleFlag(isP1 = true, cellIndex = mineCell.index, outEvents = ev)
    assertTrue(engine.snapshot.p1Board.cells[mineCell.index].isFlagged)

    engine.digCell(isP1 = false, cellIndex = mineCell.index, outEvents = ev)
    assertTrue(ev.contains(MineSoundEvent.MINE_EXPLODE))
    assertEquals(true, engine.snapshot.winnerIsP1)
  }

  @Test
  fun gallery_shotLimitAndTimedScoringWithPenalty() {
    val shotEngine = GalleryEngine()
    shotEngine.resetMatch(
      GallerySettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        winRule = GalleryWinRule.SHOT_LIMIT,
        variant = GalleryVariant.WESTERN_SALOON,
        maxShots = 2,
      ),
      seed = 77L,
    )
    val ev = mutableListOf<GallerySoundEvent>()
    // Step slightly so targets settle cleanly inside bounds
    repeat(10) { shotEngine.step(GalleryEngine.FIXED_DT, ev) }

    val prize =
      shotEngine.snapshot.primaryRange.targets.first {
        !it.knockedDown && it.kind != GalleryTargetKind.BOMB_PENALTY && it.x in 0.1f..0.9f
      }
    assertTrue(shotEngine.fireShot(isP1 = true, normX = prize.x, normY = prize.y, outEvents = ev))
    assertTrue(shotEngine.snapshot.p1Score >= 100)
    assertEquals(1, shotEngine.snapshot.p1Streak)
    assertEquals(1, shotEngine.snapshot.p1ShotsLeft)

    // Cool down P1 fire delay then hit bomb penalty
    repeat(25) { shotEngine.step(GalleryEngine.FIXED_DT, ev) }
    val bomb =
      shotEngine.snapshot.primaryRange.targets.firstOrNull {
        !it.knockedDown && it.kind == GalleryTargetKind.BOMB_PENALTY && it.x in 0.08f..0.92f
      }
    if (bomb != null) {
      val beforePenalty = shotEngine.snapshot.p1Score
      shotEngine.fireShot(isP1 = true, normX = bomb.x, normY = bomb.y, outEvents = ev)
      assertTrue(ev.contains(GallerySoundEvent.PENALTY_HIT))
      assertEquals(0, shotEngine.snapshot.p1Streak)
      assertTrue(shotEngine.snapshot.p1Score <= beforePenalty)
    } else {
      shotEngine.fireShot(isP1 = true, normX = 0.02f, normY = 0.10f, outEvents = ev)
    }

    // Fire P2's 2 shots (missing in corner) -> P1 wins by higher score once all shots spent
    shotEngine.fireShot(isP1 = false, normX = 0.01f, normY = 0.95f, outEvents = ev)
    repeat(25) { shotEngine.step(GalleryEngine.FIXED_DT, ev) }
    shotEngine.fireShot(isP1 = false, normX = 0.01f, normY = 0.95f, outEvents = ev)
    assertNotNull(shotEngine.snapshot.winnerIsP1)

    // Timed Rush ends when countdown hits 0
    val timed = GalleryEngine()
    timed.resetMatch(
      GallerySettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        winRule = GalleryWinRule.TIMED,
        variant = GalleryVariant.CARNIVAL_DUCKS,
        roundTimeSec = 1,
      ),
      seed = 88L,
    )
    val evTimed = mutableListOf<GallerySoundEvent>()
    repeat(120) { timed.step(GalleryEngine.FIXED_DT, evTimed) }
    assertNotNull(timed.snapshot.winnerIsP1)
  }

  @Test
  fun gallery_fixedGunShootsStraightProjectilesAndWaitsForInFlightShots() {
    val fixed = GalleryEngine()
    fixed.resetMatch(
      GallerySettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        winRule = GalleryWinRule.SHOT_LIMIT,
        variant = GalleryVariant.CARNIVAL_DUCKS,
        controlMode = GalleryControlMode.FIXED_CANNON,
        maxShots = 1,
      ),
      seed = 42L,
    )
    val ev = mutableListOf<GallerySoundEvent>()

    // Step until a non-bomb target is predicted to cross x = 0.50f when the projectile arrives
    var alignedStep = 0
    var firedAtTarget = false
    while (alignedStep < 600 && !firedAtTarget) {
      val readyTarget =
        fixed.snapshot.primaryRange.targets.firstOrNull { t ->
          if (t.knockedDown || t.kind == GalleryTargetKind.BOMB_PENALTY) return@firstOrNull false
          val vx =
            when (t.laneRow) {
              0 -> 0.32f
              1 -> -0.44f
              else -> 0.56f
            }
          val travelTime = (GalleryEngine.GUN_BOTTOM_Y - t.y) / GalleryEngine.PROJECTILE_SPEED
          val predX = t.x + vx * travelTime
          abs(predX - GalleryEngine.SPLIT_GUN_X) < 0.025f
        }
      if (readyTarget != null) {
        assertTrue(fixed.fireStraightShot(isP1 = true, outEvents = ev))
        firedAtTarget = true
      } else {
        fixed.step(GalleryEngine.FIXED_DT, ev)
        alignedStep++
      }
    }
    assertTrue("Should align with a scoring target along x=0.50", firedAtTarget)
    assertEquals(1, fixed.snapshot.primaryRange.projectiles.size)
    assertEquals(GalleryEngine.SPLIT_GUN_X, fixed.snapshot.primaryRange.projectiles.first().x, 0.001f)

    // P2 also fires their only shot; match should NOT end while P1's projectile is still in flight
    assertTrue(fixed.fireStraightShot(isP1 = false, outEvents = ev))
    assertEquals(null, fixed.snapshot.winnerIsP1)

    // Step simulation until projectiles collide or exit; P1 must hit and then match concludes
    var guard = 0
    while (fixed.snapshot.winnerIsP1 == null && guard < 200) {
      fixed.step(GalleryEngine.FIXED_DT, ev)
      guard++
    }
    assertNotNull("Match should conclude once all in-flight projectiles resolve", fixed.snapshot.winnerIsP1)
    assertTrue("Timed straight projectile should score on crossing target", fixed.snapshot.p1Score >= 100)
  }

  @Test
  fun zipper_identicalOrderedBlueprintsAndDraggingUnzipsToWin() {
    val engine = ZipperEngine()
    engine.resetMatch(
      ZipperSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = ZipperVariant.SHARED_QUEUE,
        roundTimeSec = 10,
      ),
      seed = 303L,
    )

    // Both players start with identical zippers in identical order and coordinates
    assertEquals(engine.snapshot.p1Field.zippers.size, engine.snapshot.p2Field.zippers.size)
    assertEquals(
      engine.snapshot.p1Field.zippers.map { listOf(it.orderIndex, it.startX, it.startY, it.endX, it.endY) },
      engine.snapshot.p2Field.zippers.map { listOf(it.orderIndex, it.startX, it.startY, it.endX, it.endY) },
    )

    val ev = mutableListOf<ZipperSoundEvent>()
    val first = engine.snapshot.p1Field.zippers.first()
    engine.beginDrag(isP1 = true, normX = first.startX, normY = first.startY, outEvents = ev)
    engine.dragMove(
      isP1 = true,
      normX = (first.startX + first.endX) * 0.5f,
      normY = (first.startY + first.endY) * 0.5f,
      outEvents = ev,
    )
    engine.dragMove(isP1 = true, normX = first.endX, normY = first.endY, outEvents = ev)
    engine.endDrag(isP1 = true)

    assertEquals(1, engine.snapshot.p1Field.unzippedCount)
    assertEquals(0, engine.snapshot.p2Field.unzippedCount)
    assertTrue(ev.contains(ZipperSoundEvent.ZIP_COMPLETE))

    // In SHARED_QUEUE, finishing orderIndex=0 spawns orderIndex=2 matching shared blueprint 2
    val bp2 = engine.getSharedBlueprint(2)
    val p1New = engine.snapshot.p1Field.zippers.firstOrNull { it.orderIndex == 2 }
    assertNotNull(p1New)
    assertEquals(bp2.startX, p1New!!.startX, 0.0001f)
    assertEquals(bp2.startY, p1New.startY, 0.0001f)

    // Advance time until round finishes -> P1 wins 1-0
    var guard = 0
    while (engine.snapshot.winnerIsP1 == null && guard < 1200) {
      engine.step(ZipperEngine.FIXED_DT, ev)
      guard++
    }
    assertEquals(true, engine.snapshot.winnerIsP1)
  }

  @Test
  fun fruitSlice_splitDojoSyncSlashScoresAndTimedFinishes() {
    val engine = FruitSliceEngine()
    engine.resetMatch(
      FruitSliceSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = FruitSliceVariant.SPLIT_DOJO,
        winRule = FruitSliceWinRule.TIMED_RUSH,
        roundTimeSec = 10,
      ),
      seed = 404L,
    )
    val p1Fruits = engine.snapshot.primaryBoard.fruits
    val p2Fruits = engine.snapshot.rivalBoard!!.fruits
    assertEquals(p1Fruits.map { it.kind }, p2Fruits.map { it.kind })
    assertEquals(p1Fruits.map { it.x }, p2Fruits.map { it.x })

    val ev = mutableListOf<FruitSliceSoundEvent>()
    var slashed = false
    var guard = 0
    while (!slashed && guard < 300) {
      val fruit =
        engine.snapshot.primaryBoard.fruits.firstOrNull {
          !it.kind.isHazard && it.y in 0.25f..0.75f && it.x in 0.15f..0.85f
        }
      if (fruit != null) {
        engine.sliceSegment(
          isP1 = true,
          x0 = fruit.x - 0.08f,
          y0 = fruit.y - 0.06f,
          x1 = fruit.x + 0.08f,
          y1 = fruit.y + 0.06f,
          outEvents = ev,
        )
        slashed = true
      } else {
        engine.step(FruitSliceEngine.FIXED_DT, ev)
        guard++
      }
    }
    assertTrue("Expected non-bomb fruit to enter slice zone", slashed)
    assertTrue(engine.snapshot.p1Score > 0)
    assertTrue(engine.snapshot.primaryBoard.halves.size >= 2)
    assertTrue(
      ev.contains(FruitSliceSoundEvent.FRUIT_SPLAT) ||
        ev.contains(FruitSliceSoundEvent.COMBO_OR_GOLD_SPLAT),
    )

    var g2 = 0
    while (engine.snapshot.winnerIsP1 == null && g2 < 1500) {
      engine.step(FruitSliceEngine.FIXED_DT, ev)
      g2++
    }
    assertEquals(true, engine.snapshot.winnerIsP1)
  }

  @Test
  fun derby_logicPuzzleSolvesTimedPhasesAndConcludesMatch() {
    val engine = DerbyEngine()
    engine.resetMatch(
      DerbySettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        studyTimeSec = 2,
        betTimeSec = 2,
        targetRaces = 1,
      ),
      seed = 505L,
    )
    assertEquals(DerbyPhase.STUDY, engine.snapshot.phase)
    assertTrue("Expected at least 4 logic clues", engine.snapshot.clues.size >= 4)
    assertEquals(4, engine.snapshot.horses.size)

    val ev = mutableListOf<DerbySoundEvent>()
    var guard = 0
    while (engine.snapshot.phase == DerbyPhase.STUDY && guard < 400) {
      engine.step(DerbyEngine.FIXED_DT, ev)
      guard++
    }
    assertEquals(DerbyPhase.BETTING, engine.snapshot.phase)
    assertTrue(ev.contains(DerbySoundEvent.GATE_BELL))

    engine.selectHorse(isP1 = true, horseIndex = 0)
    engine.selectWager(isP1 = true, amount = 200)
    assertTrue(engine.lockBet(isP1 = true, outEvents = ev))

    engine.selectHorse(isP1 = false, horseIndex = 1)
    engine.selectWager(isP1 = false, amount = 100)
    assertTrue(engine.lockBet(isP1 = false, outEvents = ev))

    // Locking both bets transitions straight into RACING
    assertEquals(DerbyPhase.RACING, engine.snapshot.phase)

    var g2 = 0
    while (engine.snapshot.winnerIsP1 == null && g2 < 1500) {
      engine.step(DerbyEngine.FIXED_DT, ev)
      g2++
    }
    assertNotNull(engine.snapshot.winnerIsP1)
    assertNotNull(engine.snapshot.lastWinnerHorseIndex)
    assertTrue(ev.contains(DerbySoundEvent.RACE_FINISH))
  }

  @Test
  fun frogger_oppositeStartsAndFirstToCrossAllFrogsWins() {
    val engine = FroggerEngine()
    engine.resetMatch(
      FroggerSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = FroggerVariant.RIVER_AND_ROAD,
        targetFrogs = 3,
      ),
      seed = 606L,
    )
    assertEquals(11, engine.snapshot.p1Frog.row)
    assertEquals(1, engine.snapshot.p2Frog.row)
    assertTrue(engine.snapshot.p1Frog.facingUp)
    assertFalse(engine.snapshot.p2Frog.facingUp)

    val ev = mutableListOf<FroggerSoundEvent>()
    var steps = 0
    while (engine.snapshot.winnerIsP1 == null && steps < 8000) {
      val frog = engine.snapshot.p1Frog
      if (frog.aliveRespawnTimer <= 0f) {
        val curCol = frog.x.roundToInt().coerceIn(0, FroggerEngine.COLS - 1)
        val curRow = frog.row
        if (curRow == 1) {
          val emptyPads = engine.snapshot.p1GoalPads.filter { !it.filled }
          val targetCol = emptyPads.first().col
          if (abs(curCol - targetCol) <= 1) {
            engine.hop(isP1 = true, dx = 0, dy = -1, outEvents = ev)
          } else {
            val dx = if (targetCol > curCol) 1 else -1
            engine.hop(isP1 = true, dx = dx, dy = 0, outEvents = ev)
          }
        } else {
          val nextRow = (curRow - 1).coerceAtLeast(1)
          val cx = frog.x + 0.5f
          val kind = FroggerEngine.ROW_KINDS[nextRow]
          val safeAhead =
            when (kind) {
              FroggerLaneKind.HIGHWAY ->
                engine.snapshot.movers.none { m ->
                  m.row == nextRow &&
                    (cx in (m.x - 0.45f)..(m.x + m.width + 0.45f) ||
                      cx in (m.x + m.vx * 0.15f - 0.45f)..(m.x + m.vx * 0.15f + m.width + 0.45f))
                }
              FroggerLaneKind.RIVER_LOGS ->
                engine.snapshot.movers.any { m ->
                  val fx = m.x + m.vx * 0.10f
                  m.row == nextRow && cx in (fx + 0.25f)..(fx + m.width - 0.25f)
                }
              else -> true
            }
          if (safeAhead) {
            engine.hop(isP1 = true, dx = 0, dy = -1, outEvents = ev)
          }
        }
      }
      engine.step(FroggerEngine.FIXED_DT, ev)
      steps++
    }
    assertEquals(true, engine.snapshot.winnerIsP1)
    assertEquals(3, engine.snapshot.p1Scored)
    assertTrue(ev.contains(FroggerSoundEvent.PAD_GOAL))
  }

  @Test
  fun bistro_coopPrepAndServeFulfillOrderShift() {
    val engine = BistroEngine()
    engine.resetMatch(
      BistroSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = BistroVariant.ORDER_SHIFT,
        targetOrders = 1,
      ),
      seed = 707L,
    )
    val ticket = engine.snapshot.orders.first()
    val ev = mutableListOf<BistroSoundEvent>()

    for (ing in ticket.recipe.ingredients) {
      when (ing) {
        KitchenItem.BUN, KitchenItem.CHEESE -> {
          engine.p2GrabItem(ing, ev)
          engine.addToPlate(isP1 = false)
        }
        KitchenItem.COOKED_PATTY -> {
          engine.p2InteractGrill(ev)
          repeat(220) { engine.step(BistroEngine.FIXED_DT, ev) }
          engine.p2InteractGrill(ev)
          engine.addToPlate(isP1 = false)
        }
        KitchenItem.CHOPPED_LETTUCE -> {
          engine.p1InteractChop(KitchenItem.LETTUCE, ev)
          repeat(100) { engine.step(BistroEngine.FIXED_DT, ev) }
          engine.p1InteractChop(KitchenItem.LETTUCE, ev)
          engine.addToPlate(isP1 = true)
        }
        KitchenItem.CHOPPED_TOMATO -> {
          engine.p1InteractChop(KitchenItem.TOMATO, ev)
          repeat(100) { engine.step(BistroEngine.FIXED_DT, ev) }
          engine.p1InteractChop(KitchenItem.TOMATO, ev)
          engine.addToPlate(isP1 = true)
        }
        else -> Unit
      }
    }

    assertEquals(ticket.id, engine.snapshot.matchingOrderId)
    assertTrue(engine.servePlate(ev))
    assertEquals(1, engine.snapshot.ordersServed)
    assertEquals(true, engine.snapshot.shiftCleared)
    assertTrue(engine.snapshot.score >= ticket.recipe.basePoints)
    assertTrue(ev.contains(BistroSoundEvent.SERVE_BELL))
  }

  @Test
  fun harvest_coopSowWaterAndHarvestClearsSeasonQuota() {
    val engine = HarvestEngine()
    engine.resetMatch(
      HarvestSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = HarvestVariant.SEASON_QUOTAS,
        seasonTimeSec = 120,
      ),
      seed = 808L,
    )
    val ev = mutableListOf<HarvestSoundEvent>()
    assertEquals(1, engine.snapshot.season)

    // Season 1 needs 3 Wheat + 2 Carrot; plant plots 0..2 Wheat and 3..4 Carrot, water all 5
    engine.selectP1Seed(CropKind.WHEAT)
    for (i in 0..2) {
      assertTrue(engine.p1TapPlot(i, ev))
      assertTrue(engine.p2TapPlot(i, ev))
    }
    engine.selectP1Seed(CropKind.CARROT)
    for (i in 3..4) {
      assertTrue(engine.p1TapPlot(i, ev))
      assertTrue(engine.p2TapPlot(i, ev))
    }

    var guard = 0
    while (engine.snapshot.quotasCleared == 0 && guard < 2000) {
      engine.step(HarvestEngine.FIXED_DT, ev)
      // Keep plots watered, shoo any crow, harvest when ripe
      engine.snapshot.plots.take(5).forEach { p ->
        if (p.hasCrow) engine.p1TapPlot(p.index, ev)
        if (p.isRipe) {
          engine.p1TapPlot(p.index, ev)
        } else if (p.crop != null && p.moisture < 0.4f) {
          if (engine.snapshot.waterTank == 0) engine.refillWaterTank(ev)
          engine.selectP2Tool(FarmTool.WATER)
          engine.p2TapPlot(p.index, ev)
        }
      }
      guard++
    }
    assertEquals(1, engine.snapshot.quotasCleared)
    assertEquals(2, engine.snapshot.season)
    assertEquals(5, engine.snapshot.totalHarvested)
    assertTrue(ev.contains(HarvestSoundEvent.QUOTA_CLEARED))
  }

  @Test
  fun slidePuzzle_identicalScrambleMultiSlideAndAStarCpuSolves() {
    val engine = SlidePuzzleEngine()
    engine.resetMatch(
      SlidePuzzleSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = SlidePuzzleVariant.SPEED_SOLVE,
        gridSize = SlideGridSize.MINI_3X3,
        cpuDifficulty = com.example.model.CpuDifficulty.ACE,
        targetRounds = 1,
      ),
      seed = 909L,
    )
    assertEquals(engine.snapshot.p1Board.tiles, engine.snapshot.p2Board.tiles)
    assertTrue(engine.snapshot.p1Board.correctCount < 8)

    // P1 slides a tile on same row/col as blank
    val blankIdx = engine.snapshot.p1Board.tiles.indexOf(0)
    val br = blankIdx / 3
    val bc = blankIdx % 3
    val slideIdx = if (bc > 0) br * 3 else br * 3 + 2
    val ev = mutableListOf<SlideSoundEvent>()
    assertTrue(engine.tapCell(isP1 = true, cellIndex = slideIdx, outEvents = ev))
    assertEquals(1, engine.snapshot.p1Board.moves)
    assertTrue(ev.contains(SlideSoundEvent.TILE_SLIDE))

    // Step until CPU A* solver finishes 3x3 board
    var guard = 0
    while (engine.snapshot.winnerIsP1 == null && guard < 4000) {
      engine.step(SlidePuzzleEngine.FIXED_DT, ev)
      guard++
    }
    assertEquals(false, engine.snapshot.winnerIsP1)
    assertEquals(1, engine.snapshot.p2Board.roundsWon)
    assertTrue(ev.contains(SlideSoundEvent.BOARD_SOLVED))

    // Verify 4x4 board deals identically and CPU plans/moves without stalling
    engine.resetMatch(
      SlidePuzzleSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = SlidePuzzleVariant.SPEED_SOLVE,
        gridSize = SlideGridSize.CLASSIC_4X4,
        cpuDifficulty = com.example.model.CpuDifficulty.ACE,
        targetRounds = 1,
      ),
      seed = 910L,
    )
    assertEquals(16, engine.snapshot.p1Board.tiles.size)
    assertEquals(engine.snapshot.p1Board.tiles, engine.snapshot.p2Board.tiles)
    val ev4 = mutableListOf<SlideSoundEvent>()
    repeat(120) { engine.step(SlidePuzzleEngine.FIXED_DT, ev4) }
    assertTrue("Expected 4x4 CPU solver to execute moves", engine.snapshot.p2Board.moves > 0)
  }

  @Test
  fun colorNumber_competitiveAndCoopPaintingScoreAndComplete() {
    // 1) Competitive mode: P1 & P2 have independent identical canvases; wrong tap breaks streak & deducts; painting 100% wins
    val comp = ColorNumberEngine()
    comp.resetMatch(
      ColorNumberSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        variant = ColorNumberVariant.COMPETITIVE_RACE,
        template = ColorArtTemplate.SAILBOAT,
      ),
      seed = 1001L,
    )
    assertNotNull(comp.snapshot.rivalCanvas)
    assertEquals(100, comp.snapshot.primaryCanvas.totalCells)
    assertEquals(comp.snapshot.primaryCanvas.targetNumbers, comp.snapshot.rivalCanvas!!.targetNumbers)

    val ev = mutableListOf<ColorNumberSoundEvent>()
    // Tap a cell matching color 2 while color 1 is selected -> mistake & penalty
    val c2Idx = comp.snapshot.primaryCanvas.targetNumbers.indexOfFirst { it == 2 }
    assertTrue(c2Idx >= 0)
    assertFalse(comp.paintCell(isP1 = true, cellIndex = c2Idx, isDragStroke = false, outEvents = ev))
    assertEquals(1, comp.snapshot.p1Painter.mistakes)
    assertTrue(ev.contains(ColorNumberSoundEvent.WRONG_TAP))

    // Paint every cell on P1's canvas by selecting each target color -> P1 wins at 100%
    for (idx in comp.snapshot.primaryCanvas.targetNumbers.indices) {
      val num = comp.snapshot.primaryCanvas.targetNumbers[idx]
      comp.selectColor(isP1 = true, colorNumber = num)
      assertTrue(comp.paintCell(isP1 = true, cellIndex = idx, isDragStroke = false, outEvents = ev))
    }
    assertEquals(true, comp.snapshot.winnerIsP1)
    assertEquals(100, comp.snapshot.primaryCanvas.progressPct)
    assertTrue(ev.contains(ColorNumberSoundEvent.COLOR_COMPLETE))

    // 2) Co-Op Mural mode: single shared canvas (rivalCanvas == null), Studio Bot paints alongside P1
    val coop = ColorNumberEngine()
    coop.resetMatch(
      ColorNumberSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = ColorNumberVariant.COOP_MURAL,
        template = ColorArtTemplate.ROCKET,
        cpuDifficulty = CpuDifficulty.ACE,
        coOpTimeSec = 75,
      ),
      seed = 1002L,
    )
    assertNull(coop.snapshot.rivalCanvas)
    val evCoop = mutableListOf<ColorNumberSoundEvent>()
    repeat(180) { coop.step(ColorNumberEngine.FIXED_DT, evCoop) }
    assertTrue("Expected Studio Bot to paint cells in Co-Op", coop.snapshot.p2Painter.paintedCount > 0)

    // P1 paints remaining unpainted cells to finish the shared mural before timer expires
    for (idx in coop.snapshot.primaryCanvas.targetNumbers.indices) {
      if (coop.snapshot.winnerIsP1 != null) break
      if (coop.snapshot.primaryCanvas.paintedByPlayer[idx] == 0) {
        val num = coop.snapshot.primaryCanvas.targetNumbers[idx]
        coop.selectColor(isP1 = true, colorNumber = num)
        coop.paintCell(isP1 = true, cellIndex = idx, isDragStroke = false, outEvents = evCoop)
      }
    }
    assertEquals(true, coop.snapshot.winnerIsP1)
    assertEquals(100, coop.snapshot.primaryCanvas.progressPct)
  }

  @Test
  fun mirrorLaser_beamReflectsSolvesAndStartsUnsolved() {
    val engine = MirrorLaserEngine()
    engine.resetMatch(
      MirrorLaserSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = MirrorLaserVariant.OPTIC_SPRINT,
        gridSize = MirrorGridSize.LAB_5X5,
        cpuDifficulty = CpuDifficulty.ACE,
        targetRounds = 1,
      ),
      seed = 1101L,
    )
    assertFalse("Initial dealt puzzle must start unsolved", engine.snapshot.p1Board.hitsGoal)
    assertEquals(engine.snapshot.p1Board.cells, engine.snapshot.p2Board.cells)
    assertEquals(engine.snapshot.p1Board.emitterDir, engine.snapshot.p2Board.emitterDir)
    assertTrue("Emitter should cast a multi-point beam immediately", engine.snapshot.p1Board.beamPath.size >= 2)

    val ev = mutableListOf<MirrorSoundEvent>()
    var guard = 0
    while (engine.snapshot.winnerIsP1 == null && guard < 3000) {
      engine.step(MirrorLaserEngine.FIXED_DT, ev)
      guard++
    }
    assertEquals(false, engine.snapshot.winnerIsP1)
    assertEquals(1, engine.snapshot.p2Board.roundsWon)
    assertTrue(ev.contains(MirrorSoundEvent.MIRROR_FLIP))
    assertTrue(ev.contains(MirrorSoundEvent.BEAM_GOAL))

    // Also verify 6x6 Photon Rush deals validly and completes when timer expires
    val rush = MirrorLaserEngine()
    rush.resetMatch(
      MirrorLaserSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = MirrorLaserVariant.PHOTON_RUSH,
        gridSize = MirrorGridSize.PRISM_6X6,
        cpuDifficulty = CpuDifficulty.ACE,
        rushTimeSec = 2,
      ),
      seed = 1102L,
    )
    assertEquals(6, rush.snapshot.p1Board.dim)
    assertFalse(rush.snapshot.p1Board.hitsGoal)
    val evRush = mutableListOf<MirrorSoundEvent>()
    var g2 = 0
    while (rush.snapshot.winnerIsP1 == null && g2 < 600) {
      rush.step(MirrorLaserEngine.FIXED_DT, evRush)
      g2++
    }
    assertNotNull(rush.snapshot.winnerIsP1)
  }

  @Test
  fun bistro_singlePlayerFullKitchenAndClearActions() {
    val engine = BistroEngine()
    engine.resetMatch(
      BistroSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = BistroVariant.ORDER_SHIFT,
        cpuDifficulty = CpuDifficulty.ROOKIE,
        targetOrders = 1,
      ),
      seed = 711L,
    )
    assertEquals(GameMode.ONE_PLAYER_CPU, engine.snapshot.gameMode)
    assertTrue(engine.snapshot.sousChefStatus.isNotBlank())

    val ev = mutableListOf<BistroSoundEvent>()
    // 1P can grab Bun directly and clear hand with clearHeldOnly
    engine.p1GrabItem(KitchenItem.BUN)
    assertEquals(KitchenItem.BUN, engine.snapshot.p1Held)
    engine.clearHeldOnly(isP1 = true)
    assertNull(engine.snapshot.p1Held)

    // Grab Bun again, plate it, then clearPlateOnly without affecting held item
    engine.p1GrabItem(KitchenItem.BUN)
    engine.addToPlate(isP1 = true)
    assertEquals(listOf(KitchenItem.BUN), engine.snapshot.plateItems)
    engine.p1GrabItem(KitchenItem.CHEESE)
    engine.clearPlateOnly()
    assertTrue(engine.snapshot.plateItems.isEmpty())
    assertEquals(KitchenItem.CHEESE, engine.snapshot.p1Held)
    engine.clearHeldOnly(isP1 = true)

    // Verify 1P can operate the grill directly when grill finishes cooking
    engine.p1InteractGrill(ev)
    var gWait = 0
    while (!engine.snapshot.grill.ready && gWait < 220) {
      engine.step(BistroEngine.FIXED_DT, ev)
      gWait++
    }
    assertTrue(engine.snapshot.grill.ready)
    engine.p1InteractGrill(ev)
    assertEquals(KitchenItem.COOKED_PATTY, engine.snapshot.p1Held)
    engine.clearHeldOnly(isP1 = true)
    engine.clearPlateOnly()

    // Complete first order from P1 side in 1P mode (skipping items already plated by Sous Chef)
    val ticket = engine.snapshot.orders.first()
    for (ing in ticket.recipe.ingredients) {
      if (engine.snapshot.plateItems.contains(ing)) continue
      when (ing) {
        KitchenItem.BUN, KitchenItem.CHEESE -> {
          engine.p1GrabItem(ing)
          engine.addToPlate(isP1 = true)
        }
        KitchenItem.COOKED_PATTY -> {
          if (!engine.snapshot.grill.ready && engine.snapshot.grill.activeItem == null) {
            engine.p1InteractGrill(ev)
          }
          var pGuard = 0
          while (!engine.snapshot.grill.ready && !engine.snapshot.plateItems.contains(KitchenItem.COOKED_PATTY) && pGuard < 220) {
            engine.step(BistroEngine.FIXED_DT, ev)
            pGuard++
          }
          if (!engine.snapshot.plateItems.contains(KitchenItem.COOKED_PATTY) && engine.snapshot.grill.ready) {
            engine.p1InteractGrill(ev)
            engine.addToPlate(isP1 = true)
          }
        }
        KitchenItem.CHOPPED_LETTUCE -> {
          engine.p1InteractChop(KitchenItem.LETTUCE, ev)
          var cGuard = 0
          while (!engine.snapshot.chopBoard.ready && cGuard < 110) {
            engine.step(BistroEngine.FIXED_DT, ev)
            cGuard++
          }
          engine.p1InteractChop(KitchenItem.LETTUCE, ev)
          engine.addToPlate(isP1 = true)
        }
        KitchenItem.CHOPPED_TOMATO -> {
          engine.p1InteractChop(KitchenItem.TOMATO, ev)
          var cGuard = 0
          while (!engine.snapshot.chopBoard.ready && cGuard < 110) {
            engine.step(BistroEngine.FIXED_DT, ev)
            cGuard++
          }
          engine.p1InteractChop(KitchenItem.TOMATO, ev)
          engine.addToPlate(isP1 = true)
        }
        else -> Unit
      }
    }
    assertEquals(ticket.id, engine.snapshot.matchingOrderId)
    assertTrue(engine.servePlate(ev))
    assertEquals(1, engine.snapshot.ordersServed)
    assertEquals(true, engine.snapshot.shiftCleared)
  }
}
