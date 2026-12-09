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
import com.example.model.GallerySettings
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.MinesweeperGridSize
import com.example.model.MinesweeperSettings
import com.example.model.MinesweeperVariant
import kotlin.math.abs
import kotlin.math.hypot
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
}
