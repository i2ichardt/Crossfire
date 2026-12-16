package com.example.hangman

import com.example.model.HangmanPlayStyle
import com.example.model.HangmanSettings
import com.example.model.HangmanWordSource
import kotlin.random.Random

enum class HangmanPhase {
  HOST_ENTRY,
  PASS_TO_PLAYERS,
  PLAYING,
  ROUND_WON,
  ROUND_LOST,
  MATCH_OVER,
}

enum class HangmanEvent {
  LETTER_HIT,
  LETTER_MISS,
  HINT_REVEALED,
  ROUND_SOLVED,
  ROUND_HUNG,
  MATCH_FINISHED,
}

data class HangmanSnapshot(
  val phase: HangmanPhase = HangmanPhase.PLAYING,
  val wordSource: HangmanWordSource = HangmanWordSource.CPU_CATEGORY,
  val playStyle: HangmanPlayStyle = HangmanPlayStyle.COMPETITIVE_2P,
  val categoryLabel: String = "Animals",
  val secretWord: String = "ELEPHANT",
  val guessedLetters: Set<Char> = emptySet(),
  val wrongLetters: List<Char> = emptyList(),
  val maxWrong: Int = 6,
  val currentRound: Int = 1,
  val targetRounds: Int = 3,
  val activePlayer: Int = 1, // 1 or 2
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val wordsSolvedCount: Int = 0,
  val wordsMissedCount: Int = 0,
  val currentStreak: Int = 0,
  val bestStreakInMatch: Int = 0,
  val hintsRemaining: Int = 2,
  val lastGuessedChar: Char? = null,
  val lastGuessWasHit: Boolean? = null,
  val statusBanner: String = "Pick a letter to begin!",
  val winnerPlayer: Int? = null, // 1 = P1, 2 = P2, 0 = Tie/Team Win, -1 = Lost
) {
  val wrongCount: Int get() = wrongLetters.size

  val isWordRevealed: Boolean
    get() = secretWord.all { ch -> !ch.isLetter() || ch in guessedLetters }

  val maskedChars: List<Char?>
    get() =
      secretWord.map { ch ->
        when {
          !ch.isLetter() -> ch
          ch in guessedLetters || phase == HangmanPhase.ROUND_LOST || phase == HangmanPhase.ROUND_WON || phase == HangmanPhase.MATCH_OVER -> ch
          else -> null
        }
      }
}

class HangmanEngine(
  private val random: Random = Random.Default,
  private val onEvent: (HangmanEvent) -> Unit = {},
) {
  private var settings = HangmanSettings()
  private val usedCpuWords = mutableSetOf<String>()

  var snapshot: HangmanSnapshot = HangmanSnapshot()
    private set

  fun startMatch(newSettings: HangmanSettings) {
    settings = newSettings
    usedCpuWords.clear()
    val startPhase =
      if (settings.wordSource == HangmanWordSource.HOST_CUSTOM) {
        HangmanPhase.HOST_ENTRY
      } else {
        HangmanPhase.PLAYING
      }

    if (startPhase == HangmanPhase.HOST_ENTRY) {
      snapshot =
        HangmanSnapshot(
          phase = HangmanPhase.HOST_ENTRY,
          wordSource = settings.wordSource,
          playStyle = settings.playStyle,
          categoryLabel = "",
          secretWord = "",
          currentRound = 1,
          targetRounds = settings.targetRounds,
          activePlayer = 1,
          hintsRemaining = if (settings.hintsEnabled) 2 else 0,
          statusBanner = "Host: Set the secret category & word!",
        )
    } else {
      val word = HangmanWordBank.pickRandomWord(settings.category, usedCpuWords, random)
      usedCpuWords += word
      snapshot =
        HangmanSnapshot(
          phase = HangmanPhase.PLAYING,
          wordSource = settings.wordSource,
          playStyle = settings.playStyle,
          categoryLabel = settings.category.displayName,
          secretWord = word,
          currentRound = 1,
          targetRounds = settings.targetRounds,
          activePlayer = 1,
          hintsRemaining = if (settings.hintsEnabled) 2 else 0,
          statusBanner = initialPlayBanner(settings.playStyle, 1),
        )
    }
  }

  /**
   * Called by the non-playing Game Host to lock in a custom Category and Secret Word/Phrase.
   * Returns null on success or a user-friendly validation error string.
   */
  fun submitHostWord(rawCategory: String, rawWord: String): String? {
    val cleanCategory = rawCategory.trim().replace(Regex("\\s+"), " ")
    val cleanWord =
      rawWord
        .trim()
        .uppercase()
        .replace(Regex("[^A-Z\\s'-]"), "")
        .replace(Regex("\\s+"), " ")
    val letterCount = cleanWord.count { it.isLetter() }
    if (cleanCategory.isEmpty()) return "Please enter a category (e.g., Movies, Inside Jokes)."
    if (letterCount < 2) return "Secret word must have at least 2 letters (A–Z)."
    if (cleanWord.length > 26) return "Keep the word or phrase to 26 characters or fewer."

    snapshot =
      snapshot.copy(
        phase = HangmanPhase.PASS_TO_PLAYERS,
        categoryLabel = cleanCategory,
        secretWord = cleanWord,
        guessedLetters = emptySet(),
        wrongLetters = emptyList(),
        lastGuessedChar = null,
        lastGuessWasHit = null,
        hintsRemaining = if (settings.hintsEnabled) 2 else 0,
        statusBanner = "Word locked! Hand the device to the players.",
      )
    return null
  }

  fun beginFromHostHandoff() {
    if (snapshot.phase != HangmanPhase.PASS_TO_PLAYERS) return
    snapshot =
      snapshot.copy(
        phase = HangmanPhase.PLAYING,
        statusBanner = initialPlayBanner(snapshot.playStyle, snapshot.activePlayer),
      )
  }

  fun guessLetter(rawChar: Char) {
    if (snapshot.phase != HangmanPhase.PLAYING) return
    val ch = rawChar.uppercaseChar()
    if (ch !in 'A'..'Z') return
    if (ch in snapshot.guessedLetters) return

    val updatedGuessed = snapshot.guessedLetters + ch
    val occurrences = snapshot.secretWord.count { it == ch }
    if (occurrences > 0) {
      val pts = occurrences * 100
      var p1 = snapshot.p1Score
      var p2 = snapshot.p2Score
      if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
        if (snapshot.activePlayer == 1) p1 += pts else p2 += pts
      } else {
        p1 += pts
      }

      val nowRevealed = snapshot.secretWord.all { c -> !c.isLetter() || c in updatedGuessed }
      if (nowRevealed) {
        val solveBonus = 250 + (snapshot.maxWrong - snapshot.wrongCount) * 50
        if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
          if (snapshot.activePlayer == 1) p1 += solveBonus else p2 += solveBonus
        } else {
          p1 += solveBonus
        }
        val newStreak = snapshot.currentStreak + 1
        val bestStreak = maxOf(snapshot.bestStreakInMatch, newStreak)
        val solvedTotal = snapshot.wordsSolvedCount + 1
        val isFinalRound = snapshot.currentRound >= snapshot.targetRounds
        val solverLabel =
          when (snapshot.playStyle) {
            HangmanPlayStyle.SOLO -> "You solved it! +$solveBonus bonus"
            HangmanPlayStyle.COOP_2P -> "Team saved the stickman! +$solveBonus"
            HangmanPlayStyle.COMPETITIVE_2P -> "P${snapshot.activePlayer} solved it! +$solveBonus"
          }
        snapshot =
          snapshot.copy(
            phase = if (isFinalRound) HangmanPhase.MATCH_OVER else HangmanPhase.ROUND_WON,
            guessedLetters = updatedGuessed,
            p1Score = p1,
            p2Score = p2,
            wordsSolvedCount = solvedTotal,
            currentStreak = newStreak,
            bestStreakInMatch = bestStreak,
            lastGuessedChar = ch,
            lastGuessWasHit = true,
            statusBanner = solverLabel,
            winnerPlayer = if (isFinalRound) computeMatchWinner(p1, p2, solvedTotal, snapshot.wordsMissedCount) else null,
          )
        onEvent(HangmanEvent.ROUND_SOLVED)
        if (isFinalRound) onEvent(HangmanEvent.MATCH_FINISHED)
      } else {
        val turnMsg =
          when (snapshot.playStyle) {
            HangmanPlayStyle.COMPETITIVE_2P -> "P${snapshot.activePlayer} found ${occurrences}× $ch (+$pts)! Go again!"
            else -> "Nice! Found ${occurrences}× $ch (+$pts)"
          }
        snapshot =
          snapshot.copy(
            guessedLetters = updatedGuessed,
            p1Score = p1,
            p2Score = p2,
            lastGuessedChar = ch,
            lastGuessWasHit = true,
            statusBanner = turnMsg,
          )
        onEvent(HangmanEvent.LETTER_HIT)
      }
    } else {
      val updatedWrong = snapshot.wrongLetters + ch
      val nextPlayer =
        if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
          if (snapshot.activePlayer == 1) 2 else 1
        } else {
          snapshot.activePlayer
        }
      if (updatedWrong.size >= snapshot.maxWrong) {
        val missedTotal = snapshot.wordsMissedCount + 1
        val isFinalRound = snapshot.currentRound >= snapshot.targetRounds
        snapshot =
          snapshot.copy(
            phase = if (isFinalRound) HangmanPhase.MATCH_OVER else HangmanPhase.ROUND_LOST,
            guessedLetters = updatedGuessed,
            wrongLetters = updatedWrong,
            wordsMissedCount = missedTotal,
            currentStreak = 0,
            lastGuessedChar = ch,
            lastGuessWasHit = false,
            statusBanner = "Out of guesses! Word was ${snapshot.secretWord}",
            winnerPlayer =
              if (isFinalRound) {
                computeMatchWinner(snapshot.p1Score, snapshot.p2Score, snapshot.wordsSolvedCount, missedTotal)
              } else {
                null
              },
          )
        onEvent(HangmanEvent.ROUND_HUNG)
        if (isFinalRound) onEvent(HangmanEvent.MATCH_FINISHED)
      } else {
        val left = snapshot.maxWrong - updatedWrong.size
        val missMsg =
          when (snapshot.playStyle) {
            HangmanPlayStyle.COMPETITIVE_2P -> "No '$ch'! Turn passes to P$nextPlayer ($left tries left)"
            else -> "No '$ch' in the word — $left tries left"
          }
        snapshot =
          snapshot.copy(
            guessedLetters = updatedGuessed,
            wrongLetters = updatedWrong,
            activePlayer = nextPlayer,
            lastGuessedChar = ch,
            lastGuessWasHit = false,
            statusBanner = missMsg,
          )
        onEvent(HangmanEvent.LETTER_MISS)
      }
    }
  }

  /** Allows a player to attempt solving the entire secret word at once. */
  fun attemptSolveWord(rawGuess: String) {
    if (snapshot.phase != HangmanPhase.PLAYING) return
    val normalizedGuess =
      rawGuess.trim().uppercase().replace(Regex("[^A-Z\\s'-]"), "").replace(Regex("\\s+"), " ")
    if (normalizedGuess.isEmpty()) return

    if (normalizedGuess == snapshot.secretWord) {
      val allLetters = snapshot.secretWord.filter { it.isLetter() }.toSet()
      val remainingCount = (allLetters - snapshot.guessedLetters).size
      val solveBonus = 300 + remainingCount * 100 + (snapshot.maxWrong - snapshot.wrongCount) * 50
      var p1 = snapshot.p1Score
      var p2 = snapshot.p2Score
      if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
        if (snapshot.activePlayer == 1) p1 += solveBonus else p2 += solveBonus
      } else {
        p1 += solveBonus
      }
      val newStreak = snapshot.currentStreak + 1
      val bestStreak = maxOf(snapshot.bestStreakInMatch, newStreak)
      val solvedTotal = snapshot.wordsSolvedCount + 1
      val isFinalRound = snapshot.currentRound >= snapshot.targetRounds
      snapshot =
        snapshot.copy(
          phase = if (isFinalRound) HangmanPhase.MATCH_OVER else HangmanPhase.ROUND_WON,
          guessedLetters = snapshot.guessedLetters + allLetters,
          p1Score = p1,
          p2Score = p2,
          wordsSolvedCount = solvedTotal,
          currentStreak = newStreak,
          bestStreakInMatch = bestStreak,
          lastGuessWasHit = true,
          statusBanner =
            if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
              "P${snapshot.activePlayer} NAILED IT! +$solveBonus"
            } else {
              "BRILLIANT SOLVE! +$solveBonus"
            },
          winnerPlayer = if (isFinalRound) computeMatchWinner(p1, p2, solvedTotal, snapshot.wordsMissedCount) else null,
        )
      onEvent(HangmanEvent.ROUND_SOLVED)
      if (isFinalRound) onEvent(HangmanEvent.MATCH_FINISHED)
    } else {
      // Wrong full-word guess costs 1 strike (marked with '!') and passes turn in 2P Versus.
      val updatedWrong = snapshot.wrongLetters + '!'
      val nextPlayer =
        if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
          if (snapshot.activePlayer == 1) 2 else 1
        } else {
          snapshot.activePlayer
        }
      if (updatedWrong.size >= snapshot.maxWrong) {
        val missedTotal = snapshot.wordsMissedCount + 1
        val isFinalRound = snapshot.currentRound >= snapshot.targetRounds
        snapshot =
          snapshot.copy(
            phase = if (isFinalRound) HangmanPhase.MATCH_OVER else HangmanPhase.ROUND_LOST,
            wrongLetters = updatedWrong,
            wordsMissedCount = missedTotal,
            currentStreak = 0,
            lastGuessWasHit = false,
            statusBanner = "Wrong solve! Word was ${snapshot.secretWord}",
            winnerPlayer =
              if (isFinalRound) {
                computeMatchWinner(snapshot.p1Score, snapshot.p2Score, snapshot.wordsSolvedCount, missedTotal)
              } else {
                null
              },
          )
        onEvent(HangmanEvent.ROUND_HUNG)
        if (isFinalRound) onEvent(HangmanEvent.MATCH_FINISHED)
      } else {
        snapshot =
          snapshot.copy(
            wrongLetters = updatedWrong,
            activePlayer = nextPlayer,
            lastGuessWasHit = false,
            statusBanner =
              if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
                "Wrong solve! Strike added — P$nextPlayer's turn!"
              } else {
                "Not quite! 1 strike added (${snapshot.maxWrong - updatedWrong.size} left)"
              },
          )
        onEvent(HangmanEvent.LETTER_MISS)
      }
    }
  }

  /** Reveals one unguessed letter from the word as a hint (no points awarded for the hinted letter). */
  fun useHint() {
    if (snapshot.phase != HangmanPhase.PLAYING || snapshot.hintsRemaining <= 0) return
    val unguessed = snapshot.secretWord.filter { it.isLetter() && it !in snapshot.guessedLetters }.toList()
    if (unguessed.isEmpty()) return
    val chosen = unguessed[random.nextInt(unguessed.size)]
    val updatedGuessed = snapshot.guessedLetters + chosen
    val nowRevealed = snapshot.secretWord.all { c -> !c.isLetter() || c in updatedGuessed }
    if (nowRevealed) {
      val solvedTotal = snapshot.wordsSolvedCount + 1
      val isFinalRound = snapshot.currentRound >= snapshot.targetRounds
      snapshot =
        snapshot.copy(
          phase = if (isFinalRound) HangmanPhase.MATCH_OVER else HangmanPhase.ROUND_WON,
          guessedLetters = updatedGuessed,
          hintsRemaining = snapshot.hintsRemaining - 1,
          wordsSolvedCount = solvedTotal,
          lastGuessedChar = chosen,
          lastGuessWasHit = true,
          statusBanner = "Hint revealed '$chosen' — word complete!",
          winnerPlayer =
            if (isFinalRound) {
              computeMatchWinner(snapshot.p1Score, snapshot.p2Score, solvedTotal, snapshot.wordsMissedCount)
            } else {
              null
            },
        )
      onEvent(HangmanEvent.ROUND_SOLVED)
      if (isFinalRound) onEvent(HangmanEvent.MATCH_FINISHED)
    } else {
      snapshot =
        snapshot.copy(
          guessedLetters = updatedGuessed,
          hintsRemaining = snapshot.hintsRemaining - 1,
          lastGuessedChar = chosen,
          lastGuessWasHit = true,
          statusBanner = "Hint revealed the letter '$chosen'!",
        )
      onEvent(HangmanEvent.HINT_REVEALED)
    }
  }

  fun advanceToNextRound() {
    if (snapshot.phase != HangmanPhase.ROUND_WON && snapshot.phase != HangmanPhase.ROUND_LOST) return
    val nextRound = snapshot.currentRound + 1
    val nextStarter = if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
      if (nextRound % 2 == 1) 1 else 2
    } else {
      1
    }
    if (settings.wordSource == HangmanWordSource.HOST_CUSTOM) {
      snapshot =
        snapshot.copy(
          phase = HangmanPhase.HOST_ENTRY,
          categoryLabel = "",
          secretWord = "",
          guessedLetters = emptySet(),
          wrongLetters = emptyList(),
          currentRound = nextRound,
          activePlayer = nextStarter,
          hintsRemaining = if (settings.hintsEnabled) 2 else 0,
          lastGuessedChar = null,
          lastGuessWasHit = null,
          statusBanner = "Host: Set Round $nextRound's secret category & word!",
        )
    } else {
      val word = HangmanWordBank.pickRandomWord(settings.category, usedCpuWords, random)
      usedCpuWords += word
      snapshot =
        snapshot.copy(
          phase = HangmanPhase.PLAYING,
          categoryLabel = settings.category.displayName,
          secretWord = word,
          guessedLetters = emptySet(),
          wrongLetters = emptyList(),
          currentRound = nextRound,
          activePlayer = nextStarter,
          hintsRemaining = if (settings.hintsEnabled) 2 else 0,
          lastGuessedChar = null,
          lastGuessWasHit = null,
          statusBanner = initialPlayBanner(snapshot.playStyle, nextStarter),
        )
    }
  }

  private fun initialPlayBanner(style: HangmanPlayStyle, starter: Int): String =
    when (style) {
      HangmanPlayStyle.SOLO -> "Guess letters before 6 misses!"
      HangmanPlayStyle.COOP_2P -> "Work together to save the stickman!"
      HangmanPlayStyle.COMPETITIVE_2P -> "Player $starter's turn — guess a letter!"
    }

  private fun computeMatchWinner(p1: Int, p2: Int, solved: Int, missed: Int): Int =
    when (settings.playStyle) {
      HangmanPlayStyle.COMPETITIVE_2P ->
        when {
          p1 > p2 -> 1
          p2 > p1 -> 2
          else -> 0
        }
      HangmanPlayStyle.SOLO, HangmanPlayStyle.COOP_2P -> if (solved >= missed && solved > 0) 1 else -1
    }
}
