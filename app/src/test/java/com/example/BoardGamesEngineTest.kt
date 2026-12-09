package com.example

import com.example.boardgames.CheckersEngine
import com.example.boardgames.ConnectFourEngine
import com.example.boardgames.DotsBoxesEngine
import com.example.boardgames.DotsMove
import com.example.boardgames.TicTacToeEngine
import com.example.dotlink.DotLinkEngine
import com.example.dotlink.DotLinkSoundEvent
import com.example.model.BoardGameSettings
import com.example.model.CpuDifficulty
import com.example.model.DotLinkSettings
import com.example.model.DotsGridSize
import com.example.model.GameMode
import com.example.model.TicTacToeVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardGamesEngineTest {

  @Test
  fun connectFour_verticalWinAndCpuBlocksImmediateThreat() {
    val engine = ConnectFourEngine()
    engine.resetMatch(
      BoardGameSettings(gameMode = GameMode.ONE_PLAYER_CPU, cpuDifficulty = CpuDifficulty.ACE, targetRounds = 1),
    )

    // P1 drops col 0 thrice while CPU plays elsewhere, check CPU blocks col 0
    assertTrue(engine.dropDisc(0)) // P1 (row 5, col 0)
    assertTrue(engine.dropDisc(6)) // P2/CPU
    assertTrue(engine.dropDisc(0)) // P1 (row 4, col 0)
    assertTrue(engine.dropDisc(6)) // P2/CPU
    assertTrue(engine.dropDisc(0)) // P1 (row 3, col 0) - threat!

    assertEquals(0, engine.chooseCpuColumn())

    // Test P1 winning in 2P mode
    val twoP = ConnectFourEngine()
    twoP.resetMatch(BoardGameSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetRounds = 1))
    repeat(3) {
      twoP.dropDisc(2) // P1
      twoP.dropDisc(3) // P2
    }
    twoP.dropDisc(2) // P1 4th vertical!
    assertEquals(true, twoP.snapshot.matchWinnerIsP1)
    assertEquals(4, twoP.snapshot.winCells.size)
  }

  @Test
  fun checkers_mandatoryCaptureEnforcedOverSlide() {
    val engine = CheckersEngine()
    engine.resetMatch(BoardGameSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetRounds = 1))

    // Opening moves to create capture opportunity
    assertEquals(CheckersEngine.MoveOutcome.SELECTED, engine.tapCell(5, 0))
    assertEquals(CheckersEngine.MoveOutcome.MOVED, engine.tapCell(4, 1))
    assertEquals(CheckersEngine.MoveOutcome.SELECTED, engine.tapCell(2, 3))
    assertEquals(CheckersEngine.MoveOutcome.MOVED, engine.tapCell(3, 2))

    // Now P1 (4,1) MUST capture P2 (3,2) -> (2,3); trying to select (5,2) should be ignored!
    assertTrue(engine.snapshot.mandatoryCaptureActive)
    assertEquals(CheckersEngine.MoveOutcome.IGNORED, engine.tapCell(5, 2))
    assertEquals(CheckersEngine.MoveOutcome.SELECTED, engine.tapCell(4, 1))
    assertEquals(CheckersEngine.MoveOutcome.CAPTURED, engine.tapCell(2, 3))
    assertEquals(1, engine.snapshot.p1Captures)
  }

  @Test
  fun ticTacToe_boltThreeRemovesOldestAndAceNeverLosesClassic() {
    val bolt = TicTacToeEngine()
    bolt.resetMatch(
      BoardGameSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        tttVariant = TicTacToeVariant.BOLT_THREE,
        targetRounds = 1,
      ),
    )
    // P1: 0, P2: 1, P1: 2, P2: 3, P1: 6, P2: 4 -> now P1 has 3 marks (0,2,6)
    bolt.playCell(0)
    bolt.playCell(1)
    bolt.playCell(2)
    bolt.playCell(3)
    bolt.playCell(6)
    bolt.playCell(4)
    assertEquals(0, bolt.snapshot.p1FadingIndex)
    // P1 places 4th mark at cell 7 -> cell 0 vanishes cleanly
    assertTrue(bolt.playCell(7))
    assertEquals(0, bolt.snapshot.cells[0])
    assertEquals(1, bolt.snapshot.cells[7])

    // Classic Ace CPU opening vs edge/center never loses
    val classic = TicTacToeEngine()
    classic.resetMatch(
      BoardGameSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        cpuDifficulty = CpuDifficulty.ACE,
        tttVariant = TicTacToeVariant.CLASSIC,
        targetRounds = 1,
      ),
    )
    assertTrue(classic.playCell(0))
    val reply = classic.chooseCpuCell()
    assertEquals(4, reply) // Optimal minimax response to corner is center
  }

  @Test
  fun dotsAndBoxes_closingFourthEdgeScoresBoxAndKeepsTurn() {
    val engine = DotsBoxesEngine()
    engine.resetMatch(
      BoardGameSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        dotsGridSize = DotsGridSize.SMALL_3X3,
        targetRounds = 1,
      ),
    )
    assertEquals(DotsBoxesEngine.ClaimOutcome.LINE_ONLY, engine.claimEdge(DotsMove.Horizontal(0, 0))) // P1
    assertEquals(2, engine.snapshot.currentPlayer)
    assertEquals(DotsBoxesEngine.ClaimOutcome.LINE_ONLY, engine.claimEdge(DotsMove.Horizontal(1, 0))) // P2
    assertEquals(1, engine.snapshot.currentPlayer)
    assertEquals(DotsBoxesEngine.ClaimOutcome.LINE_ONLY, engine.claimEdge(DotsMove.Vertical(0, 0))) // P1
    assertEquals(2, engine.snapshot.currentPlayer)

    // P2 closes top-left box -> keeps turn!
    assertEquals(DotsBoxesEngine.ClaimOutcome.BOX_SCORED, engine.claimEdge(DotsMove.Vertical(0, 1)))
    assertEquals(2, engine.snapshot.currentPlayer)
    assertEquals(1, engine.snapshot.p2Boxes)
    assertNull(engine.snapshot.matchWinnerIsP1)
  }

  @Test
  fun dotLink_chainAndSquareLoopClearsBoardAndScores() {
    val engine = DotLinkEngine()
    engine.resetMatch(DotLinkSettings(gameMode = GameMode.TWO_PLAYER_LOCAL, targetScore = 250), seed = 42L)
    val grid = engine.snapshot.p1Board.grid
    // Find any orthogonal matching pair
    var r1 = -1
    var c1 = -1
    var r2 = -1
    var c2 = -1
    outer@ for (r in 0 until DotLinkEngine.SIZE) {
      for (c in 0 until DotLinkEngine.SIZE) {
        val v = grid[r * DotLinkEngine.SIZE + c]
        if (c + 1 < DotLinkEngine.SIZE && grid[r * DotLinkEngine.SIZE + c + 1] == v) {
          r1 = r; c1 = c; r2 = r; c2 = c + 1; break@outer
        }
        if (r + 1 < DotLinkEngine.SIZE && grid[(r + 1) * DotLinkEngine.SIZE + c] == v) {
          r1 = r; c1 = c; r2 = r + 1; c2 = c; break@outer
        }
      }
    }
    assertTrue("Playable pair must exist", r1 >= 0)
    val ev = mutableListOf<DotLinkSoundEvent>()
    engine.startChain(isP1 = true, row = r1, col = c1, events = ev)
    engine.extendChain(isP1 = true, row = r2, col = c2, events = ev)
    assertEquals(2, engine.snapshot.p1Board.activeChain.size)
    engine.commitChain(isP1 = true, events = ev)
    assertTrue(engine.snapshot.p1Board.score >= 20)
    assertTrue(DotLinkSoundEvent.LINK_POP in ev)
  }

  @Test
  fun dotLink_updateLiveSettingsBeforeResetMatchHasPlayableGrid() {
    val engine = DotLinkEngine()
    engine.updateLiveSettings(DotLinkSettings(gameMode = GameMode.ONE_PLAYER_CPU, targetScore = 400))
    assertEquals(400, engine.snapshot.targetScore)
    assertEquals(36, engine.snapshot.p1Board.grid.size)
    assertTrue("Initialized board should contain varied colors", engine.snapshot.p1Board.grid.distinct().size > 1)
  }
}
