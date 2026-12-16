package com.example

import com.example.balloonarchery.BalloonArcheryEngine
import com.example.balloonarchery.BalloonMatchPhase
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.BalloonArcherySettings
import com.example.model.BalloonKind
import com.example.model.BalloonMultiplayerMode
import com.example.model.BalloonPlayerSetup
import com.example.model.BalloonRoundDuration
import com.example.model.GameMode
import com.example.model.LeaderboardCatalog
import kotlin.math.atan2
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BalloonArcheryAndLeaderboardTest {

  @Before
  fun setup() {
    LeaderboardStore.resetForTests()
  }

  @Test
  fun balloonKinds_haveSixColoredTiersWithAscendingPoints() {
    val tiers = BalloonKind.entries
    assertEquals(6, tiers.size)
    assertEquals(listOf(10, 25, 50, 100, 200, 350), tiers.map { it.points })
    assertEquals(6, tiers.map { it.fillColor }.distinct().size)
  }

  @Test
  fun splitScreenMode_balloonsFloatUpwardExitTopAndArrowsPopForPoints() {
    val engine = BalloonArcheryEngine()
    val settings =
      BalloonArcherySettings(
        multiplayerMode = BalloonMultiplayerMode.SPLIT_SCREEN,
        playerSetup = BalloonPlayerSetup.TWO_PLAYER_LOCAL,
        roundDuration = BalloonRoundDuration.SEC_45,
      )
    engine.startMatch(settings, seed = 2026L)

    assertEquals(BalloonMatchPhase.PLAYING_SPLIT, engine.snapshot.phase)
    assertTrue("P1 starts with staggered opening balloons", engine.snapshot.p1.balloons.isNotEmpty())
    assertTrue("P2 starts with identical seeded balloons", engine.snapshot.p2.balloons.isNotEmpty())
    assertEquals(
      engine.snapshot.p1.balloons.map { it.kind },
      engine.snapshot.p2.balloons.map { it.kind },
    )

    // Verify balloons float upward (y decreases) and eventually escape off the top of the screen
    val initialFirst = engine.snapshot.p1.balloons.first()
    engine.step(0.05f)
    val afterStep = engine.snapshot.p1.balloons.first { it.id == initialFirst.id }
    assertTrue("Balloon y must decrease as it floats upward", afterStep.y < initialFirst.y)

    // Aim P1's bow straight at an active balloon and fire several high-power arrows until a pop registers
    var popped = false
    for (frame in 0 until 200) {
      val target = engine.snapshot.p1.balloons.firstOrNull { it.y in 0.25f..0.75f }
      if (target != null && engine.snapshot.p1.reloadCooldown <= 0f) {
        val dx = target.x - BalloonArcheryEngine.BOW_X
        val dy = (target.y - 0.08f) - BalloonArcheryEngine.BOW_Y
        val angle = atan2(dy, dx)
        engine.releaseArrow(playerIndex = 1, angleRad = angle, power = 1.0f)
      }
      engine.step(0.04f)
      if (engine.snapshot.p1.score > 0) {
        popped = true
        break
      }
    }
    assertTrue("Firing aimed arrows should pop balloons and award points", popped)
    assertTrue("Popped balloon count should increment", engine.snapshot.p1.poppedCount > 0)

    // Run until match timer expires so balloons escape and highest score wins
    var safety = 0
    while (engine.snapshot.phase != BalloonMatchPhase.FINISHED && safety < 2500) {
      engine.step(0.05f)
      safety++
    }
    assertEquals(BalloonMatchPhase.FINISHED, engine.snapshot.phase)
    assertTrue("Unpopped balloons float off the top of the screen", engine.snapshot.p2.escapedCount > 0)
    assertEquals("Higher score (P1) must win", 1, engine.snapshot.winnerPlayer)
  }

  @Test
  fun turnBasedMode_transitionsThroughHandoffAndCpuFastForward() {
    val engine = BalloonArcheryEngine()
    val settings =
      BalloonArcherySettings(
        multiplayerMode = BalloonMultiplayerMode.TURN_BASED,
        playerSetup = BalloonPlayerSetup.ONE_PLAYER_CPU,
        roundDuration = BalloonRoundDuration.SEC_45,
      )
    engine.startMatch(settings, seed = 999L)
    assertEquals(BalloonMatchPhase.PLAYING_P1_TURN, engine.snapshot.phase)

    // Fast-step P1's turn to completion
    var steps = 0
    while (engine.snapshot.phase == BalloonMatchPhase.PLAYING_P1_TURN && steps < 1500) {
      engine.step(0.05f)
      steps++
    }
    assertEquals(BalloonMatchPhase.HANDOFF_TO_P2, engine.snapshot.phase)

    // Fast-forward CPU turn -> should transition to FINISHED and score points for CPU
    engine.fastForwardCpuTurn()
    assertEquals(BalloonMatchPhase.FINISHED, engine.snapshot.phase)
    assertTrue("CPU archer should pop balloons during its turn", engine.snapshot.p2.score > 0)
    assertEquals("CPU with higher score must win", 2, engine.snapshot.winnerPlayer)
  }

  @Test
  fun leaderboardCatalog_coversEveryPlayableGameInArcadeHub() {
    val playableGames = ArcadeGame.entries.filter { it != ArcadeGame.PICKER }
    assertTrue("Should cover all 63 arcade games", playableGames.size >= 63)
    for (game in playableGames) {
      val spec = LeaderboardCatalog.specFor(game)
      assertTrue("Primary label must not be blank for $game", spec.primaryLabel.isNotBlank())
      assertTrue("Formatted score must not be blank for $game", spec.format(1250).isNotBlank())
    }
  }

  @Test
  fun leaderboardStore_ranksTopTenDescendingAndSupportsLowerIsBetter() {
    LeaderboardStore.updatePlayerNames("ARCHER_ONE", "ROBIN_HOOD")
    assertEquals("ARCHER_ONE", LeaderboardStore.p1Name)
    assertEquals("ROBIN_HOOD", LeaderboardStore.p2Name)

    // Insert 12 scores into Balloon Archery -> only Top 10 retained, sorted descending
    for (i in 1..12) {
      LeaderboardStore.recordScore(
        game = ArcadeGame.BALLOON_ARCHERY,
        playerName = "P$i",
        score = i * 100,
        modeTag = "SPLIT 2P",
        timestampMs = 1000L + i,
      )
    }
    val board = LeaderboardStore.entriesFor(ArcadeGame.BALLOON_ARCHERY)
    assertEquals(10, board.size)
    assertEquals(1200, board.first().score)
    assertEquals(300, board.last().score)
    assertNotNull(LeaderboardStore.latestBanner)
    assertTrue(LeaderboardStore.latestBanner!!.isNewRecord)

    // Lower-is-better test (Solitaire Race fastest clear time in seconds)
    LeaderboardStore.recordScore(ArcadeGame.SOLITAIRE_RACE, "A", 95, "1P", timestampMs = 10L)
    LeaderboardStore.recordScore(ArcadeGame.SOLITAIRE_RACE, "B", 42, "1P", timestampMs = 20L)
    LeaderboardStore.recordScore(ArcadeGame.SOLITAIRE_RACE, "C", 68, "1P", timestampMs = 30L)
    val solitaire = LeaderboardStore.entriesFor(ArcadeGame.SOLITAIRE_RACE)
    assertEquals(listOf(42, 68, 95), solitaire.map { it.score })

    // Dual scores records both players and clearGame removes entries
    LeaderboardStore.recordDualScores(
      game = ArcadeGame.ARCADE_HOOPS,
      p1Score = 44,
      p2Score = 58,
      isP2Human = true,
      modeTag = "2P LOCAL",
    )
    val hoops = LeaderboardStore.entriesFor(ArcadeGame.ARCADE_HOOPS)
    assertEquals(2, hoops.size)
    assertEquals("ROBIN_HOOD", hoops.first().playerName)
    assertEquals(58, hoops.first().score)

    // recordMatchWinner maps to custom names
    val rank =
      LeaderboardStore.recordMatchWinner(
        game = ArcadeGame.ASTEROIDS,
        winnerIsP1 = true,
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        score = 4500,
      )
    assertEquals(1, rank)
    assertEquals("ARCHER_ONE", LeaderboardStore.topEntry(ArcadeGame.ASTEROIDS)?.playerName)

    LeaderboardStore.clearGame(ArcadeGame.ARCADE_HOOPS)
    assertNull(LeaderboardStore.topEntry(ArcadeGame.ARCADE_HOOPS))
  }
}
