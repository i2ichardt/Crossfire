package com.example

import com.example.hangman.HangmanEngine
import com.example.hangman.HangmanPhase
import com.example.hangman.HangmanWordBank
import com.example.model.GameMode
import com.example.model.HangmanCategory
import com.example.model.HangmanPlayStyle
import com.example.model.HangmanSettings
import com.example.model.HangmanWordSource
import com.example.model.WheelFortuneSettings
import com.example.model.WheelPuzzleCategory
import com.example.model.WheelWedges
import com.example.wheelfortune.WheelFortuneEngine
import com.example.wheelfortune.WheelPuzzleBank
import com.example.wheelfortune.WheelTurnPhase
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HangmanAndWheelTests {

  @Test
  fun hangmanCategoriesEachHaveExactly50UniqueWords() {
    for (category in HangmanCategory.entries) {
      val list = HangmanWordBank.wordsByCategory[category]
      assertNotNull("Missing word bank for $category", list)
      assertEquals("Category $category must contain 50 words", 50, list!!.size)
      assertEquals("Category $category must have 50 unique words", 50, list.distinct().size)
      assertTrue("All words in $category must be uppercase letters", list.all { w -> w.length >= 4 && w.all { it in 'A'..'Z' } })
    }
  }

  @Test
  fun hangmanHostCustomWordFlowWorksEndToEnd() {
    val engine = HangmanEngine(Random(42))
    engine.startMatch(
      HangmanSettings(
        wordSource = HangmanWordSource.HOST_CUSTOM,
        playStyle = HangmanPlayStyle.COMPETITIVE_2P,
        targetRounds = 1,
      ),
    )
    assertEquals(HangmanPhase.HOST_ENTRY, engine.snapshot.phase)

    // Validation rejects blank category or too-short word
    assertNotNull(engine.submitHostWord("", "PIZZA"))
    assertNotNull(engine.submitHostWord("Food", "A"))

    // Valid host submission moves to privacy handoff shield
    assertNull(engine.submitHostWord("Family Movies", "SPACE JAM"))
    assertEquals(HangmanPhase.PASS_TO_PLAYERS, engine.snapshot.phase)
    assertEquals("Family Movies", engine.snapshot.categoryLabel)
    assertEquals("SPACE JAM", engine.snapshot.secretWord)

    // Players tap ready
    engine.beginFromHostHandoff()
    assertEquals(HangmanPhase.PLAYING, engine.snapshot.phase)

    // Correct letter keeps P1 turn & scores points
    engine.guessLetter('A')
    assertEquals(1, engine.snapshot.activePlayer)
    assertEquals(200, engine.snapshot.p1Score)

    // Wrong letter passes turn to P2 and increments wrong count
    engine.guessLetter('Z')
    assertEquals(2, engine.snapshot.activePlayer)
    assertEquals(1, engine.snapshot.wrongCount)

    // Full-word solve finishes the 1-round match
    engine.attemptSolveWord("space jam")
    assertEquals(HangmanPhase.MATCH_OVER, engine.snapshot.phase)
    assertEquals(1, engine.snapshot.wordsSolvedCount)
  }

  @Test
  fun wheelOfFortuneBoardLayoutAndSpinLoopWork() {
    assertEquals(24, WheelWedges.standard24.size)
    assertTrue(WheelPuzzleBank.puzzles.size >= 70)

    // Verify every puzzle lays out cleanly across 4 rows (12, 14, 14, 12)
    for (puzzle in WheelPuzzleBank.puzzles) {
      val rows = WheelPuzzleBank.layoutPuzzleBoard(puzzle.phrase)
      assertEquals(4, rows.size)
      assertEquals(12, rows[0].size)
      assertEquals(14, rows[1].size)
      assertEquals(14, rows[2].size)
      assertEquals(12, rows[3].size)
    }

    val engine = WheelFortuneEngine(Random(7))
    engine.startMatch(
      WheelFortuneSettings(
        gameMode = GameMode.TWO_PLAYER_LOCAL,
        category = WheelPuzzleCategory.PHRASE,
        targetRounds = 1,
      ),
    )
    assertEquals(WheelTurnPhase.CHOOSE_ACTION, engine.snapshot.phase)

    // Spin the wheel and step physics until it stops
    engine.spinWheel(0.8f)
    assertEquals(WheelTurnPhase.SPINNING, engine.snapshot.phase)
    var steps = 0
    while (engine.snapshot.phase == WheelTurnPhase.SPINNING && steps < 600) {
      engine.step(0.02f)
      steps++
    }
    assertTrue("Wheel should settle within 12 seconds of simulated physics", engine.snapshot.phase != WheelTurnPhase.SPINNING)

    // Solving the exact phrase wins the round and awards at least the $1,000 house minimum
    val phrase = engine.snapshot.phrase
    engine.attemptSolve(phrase)
    assertEquals(WheelTurnPhase.MATCH_OVER, engine.snapshot.phase)
    val winnerBank = if (engine.snapshot.roundWinner == 1) engine.snapshot.p1TotalBank else engine.snapshot.p2TotalBank
    assertTrue("Winner should bank at least $1000", winnerBank >= 1000)
  }
}
