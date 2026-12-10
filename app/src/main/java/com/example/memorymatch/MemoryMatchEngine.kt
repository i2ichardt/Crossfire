package com.example.memorymatch

import com.example.model.GameMode
import com.example.model.MemoryGridTier
import com.example.model.MemoryMatchSettings
import com.example.model.MemoryMatchVariant
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

enum class MemorySoundEvent {
  CARD_FLIP,
  PAIR_MATCH,
  PAIR_MISMATCH,
  BOARD_CLEARED,
}

enum class MemorySymbol(
  val label: String,
  val colorHex: Long,
  val isVariantTwin: Boolean = false,
) {
  STAR("Star", 0xFFFACC15, false),
  HEART("Heart", 0xFFEF4444, false),
  SUN("Sun", 0xFFF97316, false),
  MOON("Moon", 0xFF38BDF8, false),
  DIAMOND("Gem", 0xFF22D3EE, false),
  CLOVER("Clover", 0xFF22C55E, false),
  BOLT("Bolt", 0xFFA855F7, false),
  CROWN("Crown", 0xFFEAB308, false),
  // Variant twins for Adult 4x5 & Master 4x6 tiers
  STAR_RING("Nova Star", 0xFFFDE047, true),
  HEART_TWIN("Twin Heart", 0xFFF43F5E, true),
  DIAMOND_CORE("Prism Gem", 0xFF06B6D4, true),
  BOLT_RING("Arc Bolt", 0xFFC084FC, true),
}

data class MemoryCardSnapshot(
  val index: Int,
  val symbol: MemorySymbol,
  val faceUp: Boolean,
  val matched: Boolean,
  val matchedByP1: Boolean?,
)

data class MemoryMatchSnapshot(
  val tier: MemoryGridTier = MemoryGridTier.CLASSIC_4X4,
  val variant: MemoryMatchVariant = MemoryMatchVariant.CLASSIC_PAIRS,
  val cols: Int = 4,
  val rows: Int = 4,
  val cards: List<MemoryCardSnapshot> = emptyList(),
  val activePlayerIsP1: Boolean = true,
  val p1Pairs: Int = 0,
  val p2Pairs: Int = 0,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val p1Streak: Int = 0,
  val p2Streak: Int = 0,
  val pairsRemaining: Int = 8,
  val peekRemainingSec: Float = 0f,
  val mismatchLockActive: Boolean = false,
  val totalPairsFound: Int = 0,
  val statusBanner: String = "FLIP 2 MATCHING CARDS!",
  val winnerIsP1: Boolean? = null,
  val matchEndedTie: Boolean = false,
)

private class MutableCard(
  val index: Int,
  val symbol: MemorySymbol,
) {
  var faceUp = false
  var matched = false
  var matchedByP1: Boolean? = null
}

class MemoryMatchEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val OPENING_PEEK_SEC = 2.2f
  }

  private var settings = MemoryMatchSettings()
  private var rng = Random(1L)

  private val cards = ArrayList<MutableCard>(24)
  private var firstFlipIdx: Int? = null
  private var secondFlipIdx: Int? = null
  private var mismatchTimer = 0f
  private var peekTimer = 0f
  private var cpuThinkTimer = 0f
  private var activePlayerIsP1 = true

  private var p1Pairs = 0
  private var p2Pairs = 0
  private var p1Score = 0
  private var p2Score = 0
  private var p1Streak = 0
  private var p2Streak = 0
  private var totalPairsFound = 0

  // CPU working memory of card index -> symbol (bounded & noisy based on CpuDifficulty)
  private val cpuMemory = ArrayList<Pair<Int, MemorySymbol>>()

  private var statusBanner = "FLIP 2 MATCHING CARDS!"
  private var winnerIsP1: Boolean? = null
  private var matchEndedTie = false

  var snapshot: MemoryMatchSnapshot = MemoryMatchSnapshot()
    private set

  init {
    resetMatch(MemoryMatchSettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: MemoryMatchSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: MemoryMatchSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    val tier = settings.gridTier
    val pairCount = (tier.cols * tier.rows) / 2

    val pool =
      if (tier.lookalikeSymbols) {
        // Prioritize lookalike twins alongside core symbols so adult tiers genuinely challenge pattern recall
        val twins = MemorySymbol.entries.filter { it.isVariantTwin }
        val base = MemorySymbol.entries.filter { !it.isVariantTwin }.shuffled(rng)
        (twins + base).take(pairCount)
      } else {
        MemorySymbol.entries.filter { !it.isVariantTwin }.shuffled(rng).take(pairCount)
      }

    val deckSymbols = (pool + pool).shuffled(rng)
    cards.clear()
    deckSymbols.forEachIndexed { idx, sym ->
      cards.add(
        MutableCard(idx, sym).apply {
          faceUp = settings.openingPeek
        },
      )
    }

    firstFlipIdx = null
    secondFlipIdx = null
    mismatchTimer = 0f
    peekTimer = if (settings.openingPeek) OPENING_PEEK_SEC else 0f
    cpuThinkTimer = 0f
    activePlayerIsP1 = true
    p1Pairs = 0
    p2Pairs = 0
    p1Score = 0
    p2Score = 0
    p1Streak = 0
    p2Streak = 0
    totalPairsFound = 0
    cpuMemory.clear()
    winnerIsP1 = null
    matchEndedTie = false
    statusBanner =
      if (settings.openingPeek) "MEMORIZE THE CARDS!"
      else "PLAYER 1 · FLIP A CARD!"
    snapshot = buildSnapshot()
  }

  fun tapCard(cardIndex: Int, outEvents: MutableList<MemorySoundEvent>): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return false
    if (peekTimer > 0f || mismatchTimer > 0f) return false
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return false
    return performFlip(cardIndex, outEvents)
  }

  private fun performFlip(cardIndex: Int, outEvents: MutableList<MemorySoundEvent>): Boolean {
    if (cardIndex !in cards.indices) return false
    val card = cards[cardIndex]
    if (card.matched || card.faceUp) return false

    card.faceUp = true
    recordInCpuMemory(card.index, card.symbol)
    outEvents.add(MemorySoundEvent.CARD_FLIP)

    val first = firstFlipIdx
    if (first == null) {
      firstFlipIdx = cardIndex
      statusBanner = "${activeLabel()} · PICK A MATCH!"
      snapshot = buildSnapshot()
      return true
    }

    secondFlipIdx = cardIndex
    val firstCard = cards[first]
    if (firstCard.symbol == card.symbol) {
      // Matched pair!
      firstCard.matched = true
      card.matched = true
      firstCard.matchedByP1 = activePlayerIsP1
      card.matchedByP1 = activePlayerIsP1
      firstFlipIdx = null
      secondFlipIdx = null
      totalPairsFound++
      purgeMatchedFromCpuMemory(firstCard.index, card.index)

      if (activePlayerIsP1) {
        p1Pairs++
        p1Streak++
        p1Score += if (settings.variant == MemoryMatchVariant.COMBO_POINTS) 100 * p1Streak else 1
      } else {
        p2Pairs++
        p2Streak++
        p2Score += if (settings.variant == MemoryMatchVariant.COMBO_POINTS) 100 * p2Streak else 1
      }

      outEvents.add(MemorySoundEvent.PAIR_MATCH)

      if (cards.all { it.matched }) {
        finishMatch(outEvents)
      } else {
        val streakVal = if (activePlayerIsP1) p1Streak else p2Streak
        statusBanner =
          if (streakVal >= 2) "${activeLabel()} ${streakVal}x STREAK · GO AGAIN!"
          else "${activeLabel()} MATCHED A PAIR · GO AGAIN!"
        if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
          cpuThinkTimer = settings.cpuDifficulty.lerp(0.75f, 0.34f)
        }
      }
    } else {
      // Mismatch -> hold open briefly then flip back & switch turns
      if (activePlayerIsP1) p1Streak = 0 else p2Streak = 0
      mismatchTimer = settings.gridTier.mismatchRevealSec
      statusBanner = "NO MATCH! REMEMBER THOSE SPOTS"
      outEvents.add(MemorySoundEvent.PAIR_MISMATCH)
    }

    snapshot = buildSnapshot()
    return true
  }

  fun step(dt: Float, outEvents: MutableList<MemorySoundEvent>): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return true

    if (peekTimer > 0f) {
      peekTimer -= dt
      if (peekTimer <= 0f) {
        peekTimer = 0f
        cards.forEach { if (!it.matched) it.faceUp = false }
        statusBanner = "${activeLabel()} · FLIP 2 CARDS!"
      }
      snapshot = buildSnapshot()
      return false
    }

    if (mismatchTimer > 0f) {
      mismatchTimer -= dt
      if (mismatchTimer <= 0f) {
        mismatchTimer = 0f
        firstFlipIdx?.let { idx -> if (!cards[idx].matched) cards[idx].faceUp = false }
        secondFlipIdx?.let { idx -> if (!cards[idx].matched) cards[idx].faceUp = false }
        firstFlipIdx = null
        secondFlipIdx = null
        activePlayerIsP1 = !activePlayerIsP1
        statusBanner = "${activeLabel()}'S TURN!"
        if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
          cpuThinkTimer = settings.cpuDifficulty.lerp(0.85f, 0.38f)
        }
      }
      snapshot = buildSnapshot()
      return false
    }

    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuThinkTimer -= dt
      if (cpuThinkTimer <= 0f) {
        performCpuStep(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null || matchEndedTie
  }

  private fun performCpuStep(outEvents: MutableList<MemorySoundEvent>) {
    val diff = settings.cpuDifficulty
    val recallChance = diff.lerp(0.16f, 0.98f)
    val unseen = cards.filter { !it.matched && !it.faceUp }
    if (unseen.isEmpty()) return

    val first = firstFlipIdx
    if (first == null) {
      // Check if CPU remembers any complete pair
      val rememberedPair = findRememberedPairInCpuMemory()
      if (rememberedPair != null && rng.nextFloat() < recallChance) {
        performFlip(rememberedPair.first, outEvents)
      } else {
        // Flip an unknown card (prefer unremembered if smart!)
        val unremembered = unseen.filter { c -> cpuMemory.none { it.first == c.index } }
        val pool = if (unremembered.isNotEmpty() && rng.nextFloat() < recallChance) unremembered else unseen
        performFlip(pool[rng.nextInt(pool.size)].index, outEvents)
      }
      cpuThinkTimer = diff.lerp(0.68f, 0.32f)
    } else {
      val firstSymbol = cards[first].symbol
      val knownMatch = cpuMemory.firstOrNull { it.first != first && it.second == firstSymbol && !cards[it.first].matched }
      val pickIdx =
        if (knownMatch != null && rng.nextFloat() < recallChance) {
          knownMatch.first
        } else {
          val avoidKnownWrong = unseen.filter { c ->
            val mem = cpuMemory.firstOrNull { it.first == c.index }
            mem == null || mem.second == firstSymbol
          }
          val pool = if (avoidKnownWrong.isNotEmpty() && rng.nextFloat() < recallChance) avoidKnownWrong else unseen
          pool[rng.nextInt(pool.size)].index
        }
      performFlip(pickIdx, outEvents)
    }
  }

  private fun recordInCpuMemory(index: Int, symbol: MemorySymbol) {
    cpuMemory.removeAll { it.first == index }
    cpuMemory.add(index to symbol)
    val maxMem = settings.cpuDifficulty.lerp(2f, 24f).roundToInt().coerceAtLeast(2)
    while (cpuMemory.size > maxMem) {
      cpuMemory.removeAt(0)
    }
  }

  private fun purgeMatchedFromCpuMemory(i1: Int, i2: Int) {
    cpuMemory.removeAll { it.first == i1 || it.first == i2 }
  }

  private fun findRememberedPairInCpuMemory(): Pair<Int, Int>? {
    for (i in 0 until cpuMemory.size) {
      val (idx1, sym1) = cpuMemory[i]
      if (cards[idx1].matched || cards[idx1].faceUp) continue
      for (j in i + 1 until cpuMemory.size) {
        val (idx2, sym2) = cpuMemory[j]
        if (sym1 == sym2 && !cards[idx2].matched && !cards[idx2].faceUp) {
          return idx1 to idx2
        }
      }
    }
    return null
  }

  private fun finishMatch(outEvents: MutableList<MemorySoundEvent>) {
    outEvents.add(MemorySoundEvent.BOARD_CLEARED)
    when {
      p1Score > p2Score -> {
        winnerIsP1 = true
        statusBanner = "PLAYER 1 WINS THE DECK!"
      }
      p2Score > p1Score -> {
        winnerIsP1 = false
        statusBanner = "${if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"} WINS THE DECK!"
      }
      else -> {
        matchEndedTie = true
        statusBanner = "EVEN SPLIT! TIE MATCH!"
      }
    }
  }

  private fun activeLabel(): String =
    if (activePlayerIsP1) "PLAYER 1" else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"

  private fun buildSnapshot(): MemoryMatchSnapshot {
    val tier = settings.gridTier
    val pairsLeft = cards.count { !it.matched } / 2
    return MemoryMatchSnapshot(
      tier = tier,
      variant = settings.variant,
      cols = tier.cols,
      rows = tier.rows,
      cards = cards.map { MemoryCardSnapshot(it.index, it.symbol, it.faceUp, it.matched, it.matchedByP1) },
      activePlayerIsP1 = activePlayerIsP1,
      p1Pairs = p1Pairs,
      p2Pairs = p2Pairs,
      p1Score = p1Score,
      p2Score = p2Score,
      p1Streak = p1Streak,
      p2Streak = p2Streak,
      pairsRemaining = pairsLeft,
      peekRemainingSec = max(0f, peekTimer),
      mismatchLockActive = mismatchTimer > 0f,
      totalPairsFound = totalPairsFound,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
      matchEndedTie = matchEndedTie,
    )
  }
}
