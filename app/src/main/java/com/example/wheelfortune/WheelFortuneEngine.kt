package com.example.wheelfortune

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.WheelFortuneSettings
import com.example.model.WheelWedge
import com.example.model.WheelWedgeType
import com.example.model.WheelWedges
import kotlin.math.abs
import kotlin.math.floor
import kotlin.random.Random

enum class WheelTurnPhase {
  CHOOSE_ACTION,
  SPINNING,
  PICK_CONSONANT,
  BUY_VOWEL,
  ROUND_OVER,
  MATCH_OVER,
}

enum class WheelEvent {
  PEG_TICK,
  WEDGE_CASH,
  WEDGE_BANKRUPT,
  WEDGE_LOSE_TURN,
  WEDGE_SPECIAL,
  LETTER_HIT,
  LETTER_MISS,
  ROUND_SOLVED,
  MATCH_FINISHED,
}

data class WheelFortuneSnapshot(
  val phase: WheelTurnPhase = WheelTurnPhase.CHOOSE_ACTION,
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val categoryLabel: String = "Phrase",
  val phrase: String = "SPINNING THE BIG WHEEL",
  val boardRows: List<List<Char?>> = WheelPuzzleBank.layoutPuzzleBoard("SPINNING THE BIG WHEEL"),
  val revealedLetters: Set<Char> = emptySet(),
  val usedLetters: Set<Char> = emptySet(),
  val activePlayer: Int = 1, // 1 = P1, 2 = P2 / CPU
  val p1RoundBank: Int = 0,
  val p2RoundBank: Int = 0,
  val p1TotalBank: Int = 0,
  val p2TotalBank: Int = 0,
  val currentRound: Int = 1,
  val targetRounds: Int = 3,
  val wheelAngleDeg: Float = 0f,
  val wheelAngularVel: Float = 0f,
  val flapperKick: Float = 0f,
  val currentWedge: WheelWedge = WheelWedges.standard24.first(),
  val activeWedgeValue: Int = 0,
  val isFreePlayActive: Boolean = false,
  val lastGuessedLetter: Char? = null,
  val statusBanner: String = "Spin the wheel, buy a vowel, or solve!",
  val puzzlesSolvedByHumans: Int = 0,
  val roundWinner: Int? = null,
  val matchWinner: Int? = null, // 1 = P1, 2 = P2/CPU, 0 = Tie
) {
  val activeRoundBank: Int get() = if (activePlayer == 1) p1RoundBank else p2RoundBank
  val isCpuTurn: Boolean get() = gameMode == GameMode.ONE_PLAYER_CPU && activePlayer == 2

  val unguessedVowelsRemaining: Boolean
    get() = VOWELS.any { it !in usedLetters && it in phrase }

  val unguessedConsonantsRemaining: Boolean
    get() = CONSONANTS.any { it !in usedLetters && it in phrase }

  val canBuyVowel: Boolean
    get() = phase == WheelTurnPhase.CHOOSE_ACTION && !isCpuTurn && activeRoundBank >= VOWEL_COST && VOWELS.any { it !in usedLetters }

  val canSpin: Boolean
    get() = phase == WheelTurnPhase.CHOOSE_ACTION && !isCpuTurn

  companion object {
    const val VOWEL_COST = 250
    const val HOUSE_MIN_WIN = 1000
    val VOWELS = setOf('A', 'E', 'I', 'O', 'U')
    val CONSONANTS = ('A'..'Z').filterNot { it in VOWELS }.toSet()
  }
}

class WheelFortuneEngine(
  private val random: Random = Random.Default,
  private val onEvent: (WheelEvent, Int) -> Unit = { _, _ -> },
) {
  private var settings = WheelFortuneSettings()
  private val usedPhrases = mutableSetOf<String>()
  private val wedges = WheelWedges.standard24
  private val wedgeAngle = 360f / wedges.size

  private var lastPegIndex = 0
  private var cpuThinkTimer = 0f

  var snapshot: WheelFortuneSnapshot = WheelFortuneSnapshot()
    private set

  fun startMatch(newSettings: WheelFortuneSettings) {
    settings = newSettings
    usedPhrases.clear()
    val puzzle = WheelPuzzleBank.pickRandomPuzzle(settings.category, usedPhrases, random)
    usedPhrases += puzzle.phrase
    val initialAngle = random.nextFloat() * 360f
    lastPegIndex = wedgeIndexForAngle(initialAngle)
    cpuThinkTimer = 0f

    snapshot =
      WheelFortuneSnapshot(
        phase = WheelTurnPhase.CHOOSE_ACTION,
        gameMode = settings.gameMode,
        categoryLabel = puzzle.category.displayName,
        phrase = puzzle.phrase,
        boardRows = WheelPuzzleBank.layoutPuzzleBoard(puzzle.phrase),
        revealedLetters = emptySet(),
        usedLetters = emptySet(),
        activePlayer = 1,
        p1RoundBank = 0,
        p2RoundBank = 0,
        p1TotalBank = 0,
        p2TotalBank = 0,
        currentRound = 1,
        targetRounds = settings.targetRounds,
        wheelAngleDeg = initialAngle,
        wheelAngularVel = 0f,
        flapperKick = 0f,
        currentWedge = wedges[lastPegIndex],
        activeWedgeValue = 0,
        isFreePlayActive = false,
        statusBanner = "P1: Spin the wheel or solve the puzzle!",
        puzzlesSolvedByHumans = 0,
        roundWinner = null,
        matchWinner = null,
      )
  }

  /** Starts a physical momentum spin (from either tapping SPIN or flicking the wheel). */
  fun spinWheel(powerFraction: Float = 0.72f) {
    if (snapshot.phase != WheelTurnPhase.CHOOSE_ACTION) return
    val clampedPower = powerFraction.coerceIn(0.35f, 1.0f)
    val initialVel = 460f + clampedPower * 420f + random.nextFloat() * 140f
    snapshot =
      snapshot.copy(
        phase = WheelTurnPhase.SPINNING,
        wheelAngularVel = initialVel,
        isFreePlayActive = false,
        statusBanner = "${playerName(snapshot.activePlayer)} spins the wheel!",
      )
  }

  fun enterBuyVowelMode() {
    if (snapshot.phase != WheelTurnPhase.CHOOSE_ACTION) return
    if (snapshot.activeRoundBank < WheelFortuneSnapshot.VOWEL_COST) return
    if (WheelFortuneSnapshot.VOWELS.none { it !in snapshot.usedLetters }) return
    snapshot =
      snapshot.copy(
        phase = WheelTurnPhase.BUY_VOWEL,
        statusBanner = "${playerName(snapshot.activePlayer)}: Pick a vowel ($250)",
      )
  }

  fun cancelBuyVowelMode() {
    if (snapshot.phase != WheelTurnPhase.BUY_VOWEL) return
    snapshot =
      snapshot.copy(
        phase = WheelTurnPhase.CHOOSE_ACTION,
        statusBanner = "${playerName(snapshot.activePlayer)}: Spin, buy a vowel, or solve!",
      )
  }

  fun guessLetter(rawChar: Char) {
    val ch = rawChar.uppercaseChar()
    if (ch !in 'A'..'Z' || ch in snapshot.usedLetters) return

    when (snapshot.phase) {
      WheelTurnPhase.PICK_CONSONANT -> {
        val isVowel = ch in WheelFortuneSnapshot.VOWELS
        if (isVowel && !snapshot.isFreePlayActive) return
        resolveLetterGuess(ch, isVowelPurchase = false)
      }
      WheelTurnPhase.BUY_VOWEL -> {
        if (ch !in WheelFortuneSnapshot.VOWELS) return
        if (snapshot.activeRoundBank < WheelFortuneSnapshot.VOWEL_COST) return
        resolveLetterGuess(ch, isVowelPurchase = true)
      }
      else -> return
    }
  }

  fun attemptSolve(rawGuess: String) {
    if (snapshot.phase != WheelTurnPhase.CHOOSE_ACTION && snapshot.phase != WheelTurnPhase.PICK_CONSONANT && snapshot.phase != WheelTurnPhase.BUY_VOWEL) return
    val normGuess = rawGuess.trim().uppercase().replace(Regex("[^A-Z0-9'\\s]"), "").replace(Regex("\\s+"), " ")
    val normTarget = snapshot.phrase.trim().uppercase().replace(Regex("[^A-Z0-9'\\s]"), "").replace(Regex("\\s+"), " ")
    if (normGuess.isEmpty()) return

    if (normGuess == normTarget) {
      completeRoundWin(snapshot.activePlayer, "${playerName(snapshot.activePlayer)} SOLVED IT!")
    } else {
      val next = oppositePlayer(snapshot.activePlayer)
      snapshot =
        snapshot.copy(
          phase = WheelTurnPhase.CHOOSE_ACTION,
          activePlayer = next,
          isFreePlayActive = false,
          statusBanner = "Wrong solve! Turn passes to ${playerName(next)}.",
        )
      cpuThinkTimer = 0.85f
      onEvent(WheelEvent.LETTER_MISS, 0)
    }
  }

  fun advanceToNextRound() {
    if (snapshot.phase != WheelTurnPhase.ROUND_OVER) return
    val nextRound = snapshot.currentRound + 1
    val puzzle = WheelPuzzleBank.pickRandomPuzzle(settings.category, usedPhrases, random)
    usedPhrases += puzzle.phrase
    val nextStarter = if (nextRound % 2 == 1) 1 else 2

    snapshot =
      snapshot.copy(
        phase = WheelTurnPhase.CHOOSE_ACTION,
        categoryLabel = puzzle.category.displayName,
        phrase = puzzle.phrase,
        boardRows = WheelPuzzleBank.layoutPuzzleBoard(puzzle.phrase),
        revealedLetters = emptySet(),
        usedLetters = emptySet(),
        activePlayer = nextStarter,
        p1RoundBank = 0,
        p2RoundBank = 0,
        currentRound = nextRound,
        activeWedgeValue = 0,
        isFreePlayActive = false,
        lastGuessedLetter = null,
        roundWinner = null,
        statusBanner = "Round $nextRound — ${playerName(nextStarter)} starts!",
      )
    cpuThinkTimer = 0.85f
  }

  fun step(dtRaw: Float) {
    val dt = dtRaw.coerceIn(0f, 0.05f)
    if (dt <= 0f) return

    // Decay flapper deflection smoothly every frame
    var kick = (snapshot.flapperKick - dt * 6.5f).coerceAtLeast(0f)

    if (snapshot.phase == WheelTurnPhase.SPINNING) {
      val vel = snapshot.wheelAngularVel
      val newAngle = (snapshot.wheelAngleDeg + vel * dt) % 360f
      // Realistic wheel drag: gentle air drag + steady peg resistance
      val decel = 92f + vel * 0.42f
      val nextVel = (vel - decel * dt).coerceAtLeast(0f)
      val pegIdx = wedgeIndexForAngle(newAngle)
      if (pegIdx != lastPegIndex) {
        lastPegIndex = pegIdx
        kick = 1f
        val speedRatio = (nextVel / 650f).coerceIn(0f, 1f)
        onEvent(WheelEvent.PEG_TICK, (speedRatio * 100).toInt())
      }

      val wedge = wedges[pegIdx]
      if (nextVel <= 1.2f) {
        resolveLandedWedge(newAngle, wedge)
      } else {
        snapshot =
          snapshot.copy(
            wheelAngleDeg = newAngle,
            wheelAngularVel = nextVel,
            flapperKick = kick,
            currentWedge = wedge,
          )
      }
      return
    }

    if (kick != snapshot.flapperKick) {
      snapshot = snapshot.copy(flapperKick = kick)
    }

    // Automated CPU Turn AI when in 1P vs CPU mode
    if (snapshot.isCpuTurn && (snapshot.phase == WheelTurnPhase.CHOOSE_ACTION || snapshot.phase == WheelTurnPhase.PICK_CONSONANT)) {
      cpuThinkTimer -= dt
      if (cpuThinkTimer <= 0f) {
        performCpuStep()
      }
    }
  }

  private fun resolveLandedWedge(finalAngle: Float, wedge: WheelWedge) {
    val active = snapshot.activePlayer
    when (wedge.type) {
      WheelWedgeType.BANKRUPT -> {
        val next = oppositePlayer(active)
        snapshot =
          snapshot.copy(
            phase = WheelTurnPhase.CHOOSE_ACTION,
            wheelAngleDeg = finalAngle,
            wheelAngularVel = 0f,
            flapperKick = 0f,
            currentWedge = wedge,
            p1RoundBank = if (active == 1) 0 else snapshot.p1RoundBank,
            p2RoundBank = if (active == 2) 0 else snapshot.p2RoundBank,
            activePlayer = next,
            activeWedgeValue = 0,
            isFreePlayActive = false,
            statusBanner = "BANKRUPT! ${playerName(active)} loses round cash. ${playerName(next)}'s turn!",
          )
        cpuThinkTimer = 1.0f
        onEvent(WheelEvent.WEDGE_BANKRUPT, 0)
      }
      WheelWedgeType.LOSE_TURN -> {
        val next = oppositePlayer(active)
        snapshot =
          snapshot.copy(
            phase = WheelTurnPhase.CHOOSE_ACTION,
            wheelAngleDeg = finalAngle,
            wheelAngularVel = 0f,
            flapperKick = 0f,
            currentWedge = wedge,
            activePlayer = next,
            activeWedgeValue = 0,
            isFreePlayActive = false,
            statusBanner = "LOSE A TURN! ${playerName(next)} is up!",
          )
        cpuThinkTimer = 0.95f
        onEvent(WheelEvent.WEDGE_LOSE_TURN, 0)
      }
      WheelWedgeType.FREE_PLAY -> {
        snapshot =
          snapshot.copy(
            phase = WheelTurnPhase.PICK_CONSONANT,
            wheelAngleDeg = finalAngle,
            wheelAngularVel = 0f,
            flapperKick = 0f,
            currentWedge = wedge,
            activeWedgeValue = wedge.value,
            isFreePlayActive = true,
            statusBanner = "FREE PLAY ($500)! Pick ANY letter safely!",
          )
        cpuThinkTimer = 0.85f
        onEvent(WheelEvent.WEDGE_SPECIAL, wedge.value)
      }
      WheelWedgeType.WILD, WheelWedgeType.MYSTERY, WheelWedgeType.CASH -> {
        val bonusText =
          when (wedge.type) {
            WheelWedgeType.MYSTERY -> "MYSTERY $1,000! Pick a consonant!"
            WheelWedgeType.WILD -> "WILD $750! Pick a consonant!"
            else -> "${wedge.label}! Pick a consonant!"
          }
        snapshot =
          snapshot.copy(
            phase = WheelTurnPhase.PICK_CONSONANT,
            wheelAngleDeg = finalAngle,
            wheelAngularVel = 0f,
            flapperKick = 0f,
            currentWedge = wedge,
            activeWedgeValue = wedge.value,
            isFreePlayActive = false,
            statusBanner = "${playerName(active)} landed on $bonusText",
          )
        cpuThinkTimer = 0.85f
        onEvent(if (wedge.type == WheelWedgeType.CASH) WheelEvent.WEDGE_CASH else WheelEvent.WEDGE_SPECIAL, wedge.value)
      }
    }
  }

  private fun resolveLetterGuess(ch: Char, isVowelPurchase: Boolean) {
    val active = snapshot.activePlayer
    val occurrences = snapshot.phrase.count { it == ch }
    val updatedUsed = snapshot.usedLetters + ch
    val updatedRevealed = if (occurrences > 0) snapshot.revealedLetters + ch else snapshot.revealedLetters

    var p1Bank = snapshot.p1RoundBank
    var p2Bank = snapshot.p2RoundBank
    if (isVowelPurchase) {
      if (active == 1) p1Bank = (p1Bank - WheelFortuneSnapshot.VOWEL_COST).coerceAtLeast(0)
      else p2Bank = (p2Bank - WheelFortuneSnapshot.VOWEL_COST).coerceAtLeast(0)
    }

    if (occurrences > 0) {
      val earned = if (isVowelPurchase) 0 else snapshot.activeWedgeValue * occurrences
      if (active == 1) p1Bank += earned else p2Bank += earned

      // Check if every letter in the phrase is now revealed
      val allRevealed = snapshot.phrase.all { c -> !c.isLetter() || c in updatedRevealed }
      if (allRevealed) {
        snapshot =
          snapshot.copy(
            usedLetters = updatedUsed,
            revealedLetters = updatedRevealed,
            p1RoundBank = p1Bank,
            p2RoundBank = p2Bank,
            lastGuessedLetter = ch,
          )
        completeRoundWin(active, "${playerName(active)} completed the board!")
      } else {
        val gainText = if (earned > 0) " (+$$earned)" else ""
        snapshot =
          snapshot.copy(
            phase = WheelTurnPhase.CHOOSE_ACTION,
            usedLetters = updatedUsed,
            revealedLetters = updatedRevealed,
            p1RoundBank = p1Bank,
            p2RoundBank = p2Bank,
            isFreePlayActive = false,
            lastGuessedLetter = ch,
            statusBanner = "${occurrences}× $ch!$gainText ${playerName(active)}, spin, buy vowel, or solve!",
          )
        cpuThinkTimer = 0.90f
        onEvent(WheelEvent.LETTER_HIT, occurrences)
      }
    } else {
      val keepTurn = snapshot.isFreePlayActive
      val next = if (keepTurn) active else oppositePlayer(active)
      snapshot =
        snapshot.copy(
          phase = WheelTurnPhase.CHOOSE_ACTION,
          usedLetters = updatedUsed,
          p1RoundBank = p1Bank,
          p2RoundBank = p2Bank,
          activePlayer = next,
          isFreePlayActive = false,
          lastGuessedLetter = ch,
          statusBanner =
            if (keepTurn) {
              "No '$ch' — FREE PLAY saves your turn, ${playerName(active)}!"
            } else {
              "Sorry, no '$ch'! Turn passes to ${playerName(next)}."
            },
        )
      cpuThinkTimer = 0.95f
      onEvent(WheelEvent.LETTER_MISS, 0)
    }
  }

  private fun completeRoundWin(winner: Int, headline: String) {
    val allLetters = snapshot.phrase.filter { it.isLetter() }.toSet()
    val p1Award = if (winner == 1) maxOf(snapshot.p1RoundBank, WheelFortuneSnapshot.HOUSE_MIN_WIN) else 0
    val p2Award = if (winner == 2) maxOf(snapshot.p2RoundBank, WheelFortuneSnapshot.HOUSE_MIN_WIN) else 0
    val newP1Total = snapshot.p1TotalBank + p1Award
    val newP2Total = snapshot.p2TotalBank + p2Award
    val humanSolvedIncrement = if (winner == 1 || settings.gameMode == GameMode.TWO_PLAYER_LOCAL) 1 else 0
    val isFinalRound = snapshot.currentRound >= snapshot.targetRounds

    val matchWinner =
      if (isFinalRound) {
        when {
          newP1Total > newP2Total -> 1
          newP2Total > newP1Total -> 2
          else -> 0
        }
      } else {
        null
      }

    snapshot =
      snapshot.copy(
        phase = if (isFinalRound) WheelTurnPhase.MATCH_OVER else WheelTurnPhase.ROUND_OVER,
        revealedLetters = snapshot.revealedLetters + allLetters,
        p1TotalBank = newP1Total,
        p2TotalBank = newP2Total,
        isFreePlayActive = false,
        roundWinner = winner,
        matchWinner = matchWinner,
        puzzlesSolvedByHumans = snapshot.puzzlesSolvedByHumans + humanSolvedIncrement,
        statusBanner = "$headline Banked $${if (winner == 1) p1Award else p2Award}!",
      )
    onEvent(WheelEvent.ROUND_SOLVED, if (winner == 1) p1Award else p2Award)
    if (isFinalRound) {
      onEvent(WheelEvent.MATCH_FINISHED, maxOf(newP1Total, newP2Total))
    }
  }

  private fun performCpuStep() {
    val phraseLetters = snapshot.phrase.filter { it.isLetter() }.toSet()
    val revealedCount = phraseLetters.count { it in snapshot.revealedLetters }
    val revealRatio = if (phraseLetters.isEmpty()) 1f else revealedCount.toFloat() / phraseLetters.size.toFloat()

    if (snapshot.phase == WheelTurnPhase.CHOOSE_ACTION) {
      val solveThreshold = settings.cpuDifficulty.lerp(atLevel1 = 0.88f, atLevel10 = 0.56f)
      // Solve if board is mostly revealed or no consonants left
      if (revealRatio >= solveThreshold || !snapshot.unguessedConsonantsRemaining) {
        if (random.nextFloat() < 0.88f || revealRatio >= 0.9f) {
          attemptSolve(snapshot.phrase)
          return
        }
      }
      // Sometimes buy a vowel if CPU has enough cash
      val unguessedVowels = WheelFortuneSnapshot.VOWELS.filter { it !in snapshot.usedLetters }
      if (snapshot.p2RoundBank >= 600 && unguessedVowels.isNotEmpty() && random.nextFloat() < 0.30f) {
        enterBuyVowelMode()
        val pick = unguessedVowels.firstOrNull { it in snapshot.phrase } ?: unguessedVowels.first()
        guessLetter(pick)
        return
      }
      spinWheel(0.55f + random.nextFloat() * 0.42f)
    } else if (snapshot.phase == WheelTurnPhase.PICK_CONSONANT) {
      val commonOrder = listOf('R', 'S', 'T', 'L', 'N', 'C', 'D', 'M', 'P', 'H', 'G', 'B', 'F', 'W', 'Y', 'K', 'V', 'J', 'X', 'Q', 'Z')
      val available = commonOrder.filter { it !in snapshot.usedLetters }
      val smartChance = settings.cpuDifficulty.lerp(atLevel1 = 0.35f, atLevel10 = 0.86f)
      val inPhrase = available.filter { it in snapshot.phrase }
      val chosen =
        if (inPhrase.isNotEmpty() && random.nextFloat() < smartChance) {
          inPhrase[random.nextInt(minOf(3, inPhrase.size))]
        } else if (available.isNotEmpty()) {
          available[random.nextInt(minOf(6, available.size))]
        } else {
          ('A'..'Z').firstOrNull { it !in snapshot.usedLetters } ?: return
        }
      guessLetter(chosen)
    }
  }

  /**
   * Computes which wedge is under the top 12-o'clock pointer given current clockwise rotation [angleDeg].
   */
  fun wedgeIndexForAngle(angleDeg: Float): Int {
    val norm = ((angleDeg % 360f) + 360f) % 360f
    // Pointer sits at top (270 deg in screen coordinates). Rotating wheel clockwise by norm moves
    // wedge i from start angle (i * wedgeAngle) to (i * wedgeAngle + norm).
    val pointerLocal = ((360f - norm) % 360f + 360f) % 360f
    return floor(pointerLocal / wedgeAngle).toInt().coerceIn(0, wedges.lastIndex)
  }

  private fun oppositePlayer(p: Int): Int = if (p == 1) 2 else 1

  private fun playerName(p: Int): String =
    when {
      p == 1 -> "P1"
      settings.gameMode == GameMode.ONE_PLAYER_CPU -> "CPU"
      else -> "P2"
    }
}
