package com.example.solitaire

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.SolitaireSettings
import kotlin.random.Random

class SolitaireEngine(initialSettings: SolitaireSettings = SolitaireSettings()) {
  companion object {
    const val FIXED_DT = 1f / 30f
  }

  private class MutableBoard {
    val stock = ArrayList<PlayingCard>(24)
    val waste = ArrayList<PlayingCard>(24)
    val foundations = Array(4) { ArrayList<PlayingCard>(13) }
    val tableau = Array(7) { ArrayList<PlayingCard>(18) }
    var selection: CardSelection? = null
    var movesCount = 0
    var autoFinishing = false

    fun clearedCount(): Int = foundations.sumOf { it.size }

    fun canAutoFinish(): Boolean {
      if (clearedCount() >= 52) return false
      if (stock.isNotEmpty() || waste.size > 1) return false
      return tableau.all { col -> col.all { it.faceUp } }
    }

    fun toSnapshot(): SolitaireBoardSnapshot =
      SolitaireBoardSnapshot(
        stockCount = stock.size,
        wasteVisible = waste.takeLast(3),
        foundations = foundations.map { it.lastOrNull() },
        foundationCounts = foundations.map { it.size },
        tableau = tableau.map { it.toList() },
        selection = selection,
        clearedCount = clearedCount(),
        movesCount = movesCount,
        canAutoFinish = canAutoFinish(),
      )
  }

  private var settings = initialSettings
  private var p1 = MutableBoard()
  private var p2 = MutableBoard()
  private var elapsedSec = 0f
  private var winnerIsP1: Boolean? = null
  private var dealSeed = 0L

  private var cpuTimer = 0f
  private var cpuIdleCycles = 0
  private var autoFinishTimer = 0f

  var snapshot = SolitaireRaceSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: SolitaireSettings, forcedSeed: Long? = null) {
    settings = newSettings
    dealSeed = forcedSeed ?: System.nanoTime()
    val deck = createShuffledDeck(dealSeed)
    p1 = dealBoard(deck)
    p2 = dealBoard(deck)
    elapsedSec = 0f
    winnerIsP1 = null
    cpuTimer = 0.6f
    cpuIdleCycles = 0
    autoFinishTimer = 0f
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: SolitaireSettings) {
    settings = newSettings
  }

  private fun createShuffledDeck(seed: Long): List<PlayingCard> {
    val cards = ArrayList<PlayingCard>(52)
    var id = 1
    for (suit in CardSuit.entries) {
      for (rank in 1..13) {
        cards.add(PlayingCard(id = id++, suit = suit, rank = rank, faceUp = false))
      }
    }
    cards.shuffle(Random(seed))
    return cards
  }

  private fun dealBoard(deck: List<PlayingCard>): MutableBoard {
    val b = MutableBoard()
    var idx = 0
    for (col in 0 until 7) {
      for (row in 0..col) {
        val c = deck[idx++]
        b.tableau[col].add(c.copy(faceUp = row == col))
      }
    }
    while (idx < deck.size) {
      b.stock.add(deck[idx++].copy(faceUp = false))
    }
    return b
  }

  fun tapStock(isP1: Boolean, events: MutableList<SolitaireSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    b.selection = null
    if (b.stock.isNotEmpty()) {
      val n = minOf(settings.drawMode.drawCount, b.stock.size)
      repeat(n) {
        val top = b.stock.removeAt(b.stock.lastIndex)
        b.waste.add(top.copy(faceUp = true))
      }
      b.movesCount++
      events.add(SolitaireSoundEvent.CardFlip)
    } else if (b.waste.isNotEmpty()) {
      while (b.waste.isNotEmpty()) {
        val c = b.waste.removeAt(b.waste.lastIndex)
        b.stock.add(c.copy(faceUp = false))
      }
      b.movesCount++
      events.add(SolitaireSoundEvent.CardFlip)
    }
    publishSnapshot()
  }

  fun tapWaste(isP1: Boolean, events: MutableList<SolitaireSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    if (b.waste.isEmpty()) {
      b.selection = null
      publishSnapshot()
      return
    }
    if (b.selection == CardSelection.WasteSelected) {
      // Second tap on Waste: smart auto-send to Foundation or Tableau
      if (!tryAutoSendWaste(b, isP1, events)) {
        b.selection = null
      }
    } else {
      b.selection = CardSelection.WasteSelected
    }
    publishSnapshot()
  }

  fun tapFoundation(isP1: Boolean, suitIndex: Int, events: MutableList<SolitaireSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    val sel = b.selection ?: return
    val targetSuit = CardSuit.entries[suitIndex]
    val moved =
      when (sel) {
        CardSelection.WasteSelected -> {
          val card = b.waste.lastOrNull()
          if (card != null && card.suit == targetSuit && canPlaceOnFoundation(card, b.foundations[suitIndex])) {
            b.waste.removeAt(b.waste.lastIndex)
            b.foundations[suitIndex].add(card)
            true
          } else {
            false
          }
        }
        is CardSelection.TableauSelected -> {
          val colList = b.tableau[sel.col]
          if (sel.cardIndex == colList.lastIndex) {
            val card = colList.lastOrNull()
            if (card != null && card.suit == targetSuit && canPlaceOnFoundation(card, b.foundations[suitIndex])) {
              colList.removeAt(colList.lastIndex)
              flipTopIfNeeded(colList)
              b.foundations[suitIndex].add(card)
              true
            } else {
              false
            }
          } else {
            false
          }
        }
      }
    if (moved) {
      b.selection = null
      b.movesCount++
      events.add(SolitaireSoundEvent.FoundationUp)
      checkVictory(isP1, b)
    } else {
      b.selection = null
    }
    publishSnapshot()
  }

  fun tapTableau(isP1: Boolean, col: Int, cardIndex: Int?, events: MutableList<SolitaireSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    val targetList = b.tableau[col]
    val currentSel = b.selection

    // Empty column tap
    if (targetList.isEmpty()) {
      if (currentSel != null) {
        tryMoveSelectionToTableau(b, currentSel, col, events)
      }
      publishSnapshot()
      return
    }

    val tappedIdx = (cardIndex ?: targetList.lastIndex).coerceIn(0, targetList.lastIndex)
    val tappedCard = targetList[tappedIdx]
    if (!tappedCard.faceUp) {
      b.selection = null
      publishSnapshot()
      return
    }

    // If tapping the exact selected card again -> smart auto-send!
    if (currentSel is CardSelection.TableauSelected && currentSel.col == col && currentSel.cardIndex == tappedIdx) {
      if (!tryAutoSendTableau(b, isP1, col, tappedIdx, events)) {
        b.selection = null
      }
      publishSnapshot()
      return
    }

    // If something else was already selected, try moving it onto this column
    if (currentSel != null) {
      if (tryMoveSelectionToTableau(b, currentSel, col, events)) {
        publishSnapshot()
        return
      }
    }

    // Otherwise select this face-up card/stack
    b.selection = CardSelection.TableauSelected(col = col, cardIndex = tappedIdx)
    publishSnapshot()
  }

  fun dropToFoundation(
    isP1: Boolean,
    source: CardSelection,
    suitIndex: Int,
    events: MutableList<SolitaireSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null) return false
    if (suitIndex !in 0 until CardSuit.entries.size) return false
    val b = if (isP1) p1 else p2
    val targetSuit = CardSuit.entries[suitIndex]
    val moved =
      when (source) {
        CardSelection.WasteSelected -> {
          val card = b.waste.lastOrNull()
          if (card != null && card.suit == targetSuit && canPlaceOnFoundation(card, b.foundations[suitIndex])) {
            b.waste.removeAt(b.waste.lastIndex)
            b.foundations[suitIndex].add(card)
            true
          } else {
            false
          }
        }
        is CardSelection.TableauSelected -> {
          val colList = b.tableau.getOrNull(source.col) ?: return false
          if (source.cardIndex == colList.lastIndex) {
            val card = colList.lastOrNull()
            if (card != null && card.suit == targetSuit && canPlaceOnFoundation(card, b.foundations[suitIndex])) {
              colList.removeAt(colList.lastIndex)
              flipTopIfNeeded(colList)
              b.foundations[suitIndex].add(card)
              true
            } else {
              false
            }
          } else {
            false
          }
        }
      }
    if (moved) {
      b.selection = null
      b.movesCount++
      events.add(SolitaireSoundEvent.FoundationUp)
      checkVictory(isP1, b)
      publishSnapshot()
    }
    return moved
  }

  fun dropToTableau(
    isP1: Boolean,
    source: CardSelection,
    destCol: Int,
    events: MutableList<SolitaireSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null) return false
    if (destCol !in 0 until 7) return false
    val b = if (isP1) p1 else p2
    val moved = tryMoveSelectionToTableau(b, source, destCol, events)
    if (moved) {
      publishSnapshot()
    }
    return moved
  }

  fun triggerAutoFinish(isP1: Boolean) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    if (b.canAutoFinish()) {
      b.autoFinishing = true
      b.selection = null
    }
  }

  private fun tryAutoSendWaste(
    b: MutableBoard,
    isP1: Boolean,
    events: MutableList<SolitaireSoundEvent>,
  ): Boolean {
    val card = b.waste.lastOrNull() ?: return false
    val fIdx = card.suit.ordinal
    if (canPlaceOnFoundation(card, b.foundations[fIdx])) {
      b.waste.removeAt(b.waste.lastIndex)
      b.foundations[fIdx].add(card)
      b.selection = null
      b.movesCount++
      events.add(SolitaireSoundEvent.FoundationUp)
      checkVictory(isP1, b)
      return true
    }
    for (destCol in 0 until 7) {
      if (canPlaceOnTableau(card, b.tableau[destCol])) {
        b.waste.removeAt(b.waste.lastIndex)
        b.tableau[destCol].add(card)
        b.selection = null
        b.movesCount++
        events.add(SolitaireSoundEvent.CardPlace)
        return true
      }
    }
    return false
  }

  private fun tryAutoSendTableau(
    b: MutableBoard,
    isP1: Boolean,
    col: Int,
    cardIndex: Int,
    events: MutableList<SolitaireSoundEvent>,
  ): Boolean {
    val srcList = b.tableau[col]
    val card = srcList.getOrNull(cardIndex) ?: return false

    // Single top card -> try Foundation first
    if (cardIndex == srcList.lastIndex) {
      val fIdx = card.suit.ordinal
      if (canPlaceOnFoundation(card, b.foundations[fIdx])) {
        srcList.removeAt(srcList.lastIndex)
        flipTopIfNeeded(srcList)
        b.foundations[fIdx].add(card)
        b.selection = null
        b.movesCount++
        events.add(SolitaireSoundEvent.FoundationUp)
        checkVictory(isP1, b)
        return true
      }
    }

    // Try moving stack to another Tableau column (prefer non-empty first)
    for (destCol in 0 until 7) {
      if (destCol == col || b.tableau[destCol].isEmpty()) continue
      if (canPlaceOnTableau(card, b.tableau[destCol])) {
        moveStack(srcList, cardIndex, b.tableau[destCol])
        b.selection = null
        b.movesCount++
        events.add(SolitaireSoundEvent.CardPlace)
        return true
      }
    }
    if (card.rank == 13 && cardIndex > 0) {
      for (destCol in 0 until 7) {
        if (destCol == col || b.tableau[destCol].isNotEmpty()) continue
        moveStack(srcList, cardIndex, b.tableau[destCol])
        b.selection = null
        b.movesCount++
        events.add(SolitaireSoundEvent.CardPlace)
        return true
      }
    }
    return false
  }

  private fun tryMoveSelectionToTableau(
    b: MutableBoard,
    sel: CardSelection,
    destCol: Int,
    events: MutableList<SolitaireSoundEvent>,
  ): Boolean {
    val destList = b.tableau[destCol]
    when (sel) {
      CardSelection.WasteSelected -> {
        val card = b.waste.lastOrNull() ?: return false
        if (canPlaceOnTableau(card, destList)) {
          b.waste.removeAt(b.waste.lastIndex)
          destList.add(card)
          b.selection = null
          b.movesCount++
          events.add(SolitaireSoundEvent.CardPlace)
          return true
        }
      }
      is CardSelection.TableauSelected -> {
        if (sel.col == destCol) return false
        val srcList = b.tableau[sel.col]
        val card = srcList.getOrNull(sel.cardIndex) ?: return false
        if (canPlaceOnTableau(card, destList)) {
          moveStack(srcList, sel.cardIndex, destList)
          b.selection = null
          b.movesCount++
          events.add(SolitaireSoundEvent.CardPlace)
          return true
        }
      }
    }
    return false
  }

  private fun moveStack(src: MutableList<PlayingCard>, fromIdx: Int, dest: MutableList<PlayingCard>) {
    val slice = src.subList(fromIdx, src.size).toList()
    for (i in src.lastIndex downTo fromIdx) {
      src.removeAt(i)
    }
    dest.addAll(slice)
    flipTopIfNeeded(src)
  }

  private fun flipTopIfNeeded(col: MutableList<PlayingCard>) {
    if (col.isNotEmpty() && !col.last().faceUp) {
      col[col.lastIndex] = col.last().copy(faceUp = true)
    }
  }

  private fun canPlaceOnFoundation(card: PlayingCard, pile: List<PlayingCard>): Boolean {
    val top = pile.lastOrNull()
    return if (top == null) card.rank == 1 else card.suit == top.suit && card.rank == top.rank + 1
  }

  private fun canPlaceOnTableau(card: PlayingCard, pile: List<PlayingCard>): Boolean {
    val top = pile.lastOrNull()
    return if (top == null) {
      card.rank == 13
    } else {
      top.faceUp && top.suit.isRed != card.suit.isRed && card.rank == top.rank - 1
    }
  }

  private fun checkVictory(isP1: Boolean, b: MutableBoard) {
    if (b.clearedCount() >= 52 && winnerIsP1 == null) {
      winnerIsP1 = isP1
    }
  }

  /**
   * Steps timers, auto-finish animations, and CPU solver. Returns true when a player wins.
   */
  fun step(dt: Float, events: MutableList<SolitaireSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dt

    // Handle Auto-Finish cascade for any board with autoFinishing enabled
    autoFinishTimer += dt
    if (autoFinishTimer >= 0.09f) {
      autoFinishTimer = 0f
      if (p1.autoFinishing) stepAutoFinishBoard(isP1 = true, p1, events)
      if (winnerIsP1 == null && p2.autoFinishing) stepAutoFinishBoard(isP1 = false, p2, events)
    }

    // Step CPU solver in 1P mode
    if (winnerIsP1 == null && settings.gameMode == GameMode.ONE_PLAYER_CPU && !p2.autoFinishing) {
      val interval =
        when (settings.cpuDifficulty) {
          CpuDifficulty.ROOKIE -> 1.55f
          CpuDifficulty.CHALLENGER -> 0.88f
          CpuDifficulty.ACE -> 0.44f
        }
      cpuTimer -= dt
      if (cpuTimer <= 0f) {
        cpuTimer = interval
        stepCpuSolver(events)
      }
    }

    publishSnapshot()
    return winnerIsP1 != null
  }

  private fun stepAutoFinishBoard(
    isP1: Boolean,
    b: MutableBoard,
    events: MutableList<SolitaireSoundEvent>,
  ) {
    val wasteTop = b.waste.lastOrNull()
    if (wasteTop != null && canPlaceOnFoundation(wasteTop, b.foundations[wasteTop.suit.ordinal])) {
      b.waste.removeAt(b.waste.lastIndex)
      b.foundations[wasteTop.suit.ordinal].add(wasteTop)
      b.movesCount++
      events.add(SolitaireSoundEvent.FoundationUp)
      checkVictory(isP1, b)
      return
    }
    var bestCol = -1
    var lowestRank = 99
    for (col in 0 until 7) {
      val top = b.tableau[col].lastOrNull() ?: continue
      if (canPlaceOnFoundation(top, b.foundations[top.suit.ordinal]) && top.rank < lowestRank) {
        lowestRank = top.rank
        bestCol = col
      }
    }
    if (bestCol >= 0) {
      val card = b.tableau[bestCol].removeAt(b.tableau[bestCol].lastIndex)
      b.foundations[card.suit.ordinal].add(card)
      b.movesCount++
      events.add(SolitaireSoundEvent.FoundationUp)
      checkVictory(isP1, b)
    } else {
      b.autoFinishing = false
    }
  }

  private fun stepCpuSolver(events: MutableList<SolitaireSoundEvent>) {
    if (p2.canAutoFinish()) {
      p2.autoFinishing = true
      return
    }

    // 1. Move any Tableau top card to Foundation if clearly helpful (rank <= 2 or unlocks face-down card or safe)
    for (col in 0 until 7) {
      val colList = p2.tableau[col]
      val top = colList.lastOrNull() ?: continue
      val fPile = p2.foundations[top.suit.ordinal]
      if (canPlaceOnFoundation(top, fPile) && (top.rank <= 2 || colList.size == 1 || !colList[colList.lastIndex - 1].faceUp || isSafeForFoundation(p2, top))) {
        colList.removeAt(colList.lastIndex)
        flipTopIfNeeded(colList)
        fPile.add(top)
        p2.movesCount++
        cpuIdleCycles = 0
        events.add(SolitaireSoundEvent.FoundationUp)
        checkVictory(isP1 = false, p2)
        return
      }
    }

    // 2. Move Waste top card to Foundation
    val wasteTop = p2.waste.lastOrNull()
    if (wasteTop != null) {
      val fPile = p2.foundations[wasteTop.suit.ordinal]
      if (canPlaceOnFoundation(wasteTop, fPile) && (wasteTop.rank <= 2 || isSafeForFoundation(p2, wasteTop))) {
        p2.waste.removeAt(p2.waste.lastIndex)
        fPile.add(wasteTop)
        p2.movesCount++
        cpuIdleCycles = 0
        events.add(SolitaireSoundEvent.FoundationUp)
        checkVictory(isP1 = false, p2)
        return
      }
    }

    // 3. Move Tableau stack that reveals a face-down card or frees an empty slot for a waiting King
    val kingWaiting =
      (wasteTop?.rank == 13) ||
        p2.tableau.any { col -> col.indexOfFirst { it.faceUp && it.rank == 13 } > 0 }

    for (srcCol in 0 until 7) {
      val srcList = p2.tableau[srcCol]
      val firstFaceUp = srcList.indexOfFirst { it.faceUp }
      if (firstFaceUp < 0) continue
      val movingHead = srcList[firstFaceUp]
      val uncoversHidden = firstFaceUp > 0
      val freesEmptyForKing = firstFaceUp == 0 && movingHead.rank != 13 && kingWaiting
      if (!uncoversHidden && !freesEmptyForKing) continue

      for (destCol in 0 until 7) {
        if (destCol == srcCol) continue
        if (canPlaceOnTableau(movingHead, p2.tableau[destCol])) {
          moveStack(srcList, firstFaceUp, p2.tableau[destCol])
          p2.movesCount++
          cpuIdleCycles = 0
          events.add(SolitaireSoundEvent.CardPlace)
          return
        }
      }
    }

    // 4. Move Waste card onto Tableau
    if (wasteTop != null) {
      for (destCol in 0 until 7) {
        if (canPlaceOnTableau(wasteTop, p2.tableau[destCol])) {
          p2.waste.removeAt(p2.waste.lastIndex)
          p2.tableau[destCol].add(wasteTop)
          p2.movesCount++
          cpuIdleCycles = 0
          events.add(SolitaireSoundEvent.CardPlace)
          return
        }
      }
    }

    // 5. Fallback: push any Foundation-eligible card if CPU cycled stock without progress
    if (cpuIdleCycles > p2.stock.size + p2.waste.size + 1) {
      for (col in 0 until 7) {
        val top = p2.tableau[col].lastOrNull() ?: continue
        val fPile = p2.foundations[top.suit.ordinal]
        if (canPlaceOnFoundation(top, fPile)) {
          p2.tableau[col].removeAt(p2.tableau[col].lastIndex)
          flipTopIfNeeded(p2.tableau[col])
          fPile.add(top)
          p2.movesCount++
          cpuIdleCycles = 0
          events.add(SolitaireSoundEvent.FoundationUp)
          checkVictory(isP1 = false, p2)
          return
        }
      }
      if (wasteTop != null && canPlaceOnFoundation(wasteTop, p2.foundations[wasteTop.suit.ordinal])) {
        p2.waste.removeAt(p2.waste.lastIndex)
        p2.foundations[wasteTop.suit.ordinal].add(wasteTop)
        p2.movesCount++
        cpuIdleCycles = 0
        events.add(SolitaireSoundEvent.FoundationUp)
        checkVictory(isP1 = false, p2)
        return
      }
    }

    // 6. Tap Stock
    if (p2.stock.isNotEmpty() || p2.waste.isNotEmpty()) {
      cpuIdleCycles++
      tapStock(isP1 = false, events = events)
    }
  }

  private fun isSafeForFoundation(b: MutableBoard, card: PlayingCard): Boolean {
    if (card.rank <= 2) return true
    val oppIndices =
      if (card.suit.isRed) listOf(CardSuit.SPADES.ordinal, CardSuit.CLUBS.ordinal)
      else listOf(CardSuit.HEARTS.ordinal, CardSuit.DIAMONDS.ordinal)
    return oppIndices.all { (b.foundations[it].lastOrNull()?.rank ?: 0) >= card.rank - 1 }
  }

  private fun publishSnapshot() {
    snapshot =
      SolitaireRaceSnapshot(
        p1Board = p1.toSnapshot(),
        p2Board = p2.toSnapshot(),
        elapsedSec = elapsedSec,
        winnerIsP1 = winnerIsP1,
        dealSeed = dealSeed,
      )
  }
}
