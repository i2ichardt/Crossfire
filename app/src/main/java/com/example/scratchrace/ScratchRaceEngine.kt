package com.example.scratchrace

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.ScratchRaceSettings
import kotlin.math.hypot
import kotlin.random.Random

enum class ScratchSoundEvent {
  FOIL_SCRATCH,
  DUD_FLIP,
  TICKET_WINNER,
}

data class ScratchTicketSnapshot(
  val ticketNumber: Int = 1,
  val symbols: List<Int> = List(9) { 0 }, // 0..6 symbol indices
  val scratchProgress: List<Float> = List(9) { 0f }, // 0f..1f per cell
  val winningIndices: Set<Int> = emptySet(), // non-empty when 3 matching cells revealed (or on card)
  val revealedWinningLine: Set<Int> = emptySet(),
  val isCardBusted: Boolean = false,
  val isCardWon: Boolean = false,
  val winningTicketsFound: Int = 0,
  val statusBanner: String = "SCRATCH TO REVEAL!",
)

data class ScratchRaceSnapshot(
  val p1Ticket: ScratchTicketSnapshot = ScratchTicketSnapshot(),
  val p2Ticket: ScratchTicketSnapshot = ScratchTicketSnapshot(),
  val targetWinners: Int = 1,
  val elapsedSec: Float = 0f,
  val winnerIsP1: Boolean? = null,
)

class ScratchRaceEngine {
  companion object {
    const val CELLS = 9
    const val NUM_SYMBOLS = 7
    const val REVEAL_THRESHOLD = 0.58f
    const val FIXED_DT = 1f / 30f
    private const val MASK_GRID = 10
    private const val MASK_SIZE = MASK_GRID * MASK_GRID
  }

  private class PlayerScratchState {
    var deckIdx = 0
    val scratch = FloatArray(CELLS)
    val eraseMasks = Array(CELLS) { BooleanArray(MASK_SIZE) }
    var winnersFound = 0
    var winPauseTimer = 0f
    var banner = "SCRATCH FOIL TO REVEAL!"
    var lastSoundStep = 0f
  }

  private val deck = ArrayList<Pair<IntArray, Set<Int>>>(80)
  private val p1 = PlayerScratchState()
  private val p2 = PlayerScratchState()
  private var settings = ScratchRaceSettings()
  private var elapsedSec = 0f
  private var winnerIsP1: Boolean? = null
  private var cpuCellIdx = 0
  private var cpuWaitTimer = 0f

  var snapshot: ScratchRaceSnapshot = ScratchRaceSnapshot()
    private set

  init {
    resetMatch(ScratchRaceSettings())
  }

  fun resetMatch(newSettings: ScratchRaceSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    val rng = Random(seed)
    deck.clear()
    // Build identical fair ticket deck for both players; ensure periodic guaranteed winners
    var streakWithoutWinner = 0
    for (i in 0 until 80) {
      val forceWin = streakWithoutWinner >= 4 || (i == 2 && rng.nextFloat() < 0.45f)
      val makeWinner = forceWin || rng.nextFloat() < 0.26f
      if (makeWinner) {
        deck += generateWinningTicket(rng)
        streakWithoutWinner = 0
      } else {
        deck += generateDudTicket(rng)
        streakWithoutWinner++
      }
    }

    for (ps in arrayOf(p1, p2)) {
      ps.deckIdx = 0
      ps.scratch.fill(0f)
      for (m in ps.eraseMasks) m.fill(false)
      ps.winnersFound = 0
      ps.winPauseTimer = 0f
      ps.banner = "SCRATCH FOIL TO REVEAL!"
      ps.lastSoundStep = 0f
    }
    elapsedSec = 0f
    winnerIsP1 = null
    cpuCellIdx = 0
    cpuWaitTimer = 0.3f
    publish()
  }

  fun updateLiveSettings(newSettings: ScratchRaceSettings) {
    settings = newSettings
    publish()
  }

  fun scratchAtPoint(
    isP1: Boolean,
    cellIdx: Int,
    localX: Float,
    localY: Float,
    brushRadius: Float = 0.25f,
    events: MutableList<ScratchSoundEvent>,
  ) {
    if (winnerIsP1 != null) return
    if (cellIdx !in 0 until CELLS) return
    val ps = if (isP1) p1 else p2
    if (ps.winPauseTimer > 0f) return

    val prev = ps.scratch[cellIdx]
    if (prev >= 1f) return

    val mask = ps.eraseMasks[cellIdx]
    val lx = localX.coerceIn(0f, 1f)
    val ly = localY.coerceIn(0f, 1f)
    var newlyErased = 0
    var totalErased = 0
    for (gy in 0 until MASK_GRID) {
      val cy = (gy + 0.5f) / MASK_GRID
      for (gx in 0 until MASK_GRID) {
        val mIdx = gy * MASK_GRID + gx
        if (!mask[mIdx]) {
          val cx = (gx + 0.5f) / MASK_GRID
          if (hypot(cx - lx, cy - ly) <= brushRadius) {
            mask[mIdx] = true
            newlyErased++
            totalErased++
          }
        } else {
          totalErased++
        }
      }
    }

    if (newlyErased == 0) return
    val next = (totalErased.toFloat() / MASK_SIZE).coerceIn(0f, 1f)
    ps.scratch[cellIdx] = maxOf(prev, next)

    ps.lastSoundStep += (ps.scratch[cellIdx] - prev)
    if (ps.lastSoundStep >= 0.28f) {
      ps.lastSoundStep = 0f
      events += ScratchSoundEvent.FOIL_SCRATCH
    }

    evaluateCardState(ps, isP1, events)
    publish()
  }

  fun scratchCell(isP1: Boolean, cellIdx: Int, amount: Float, events: MutableList<ScratchSoundEvent>) {
    if (winnerIsP1 != null) return
    if (cellIdx !in 0 until CELLS) return
    val ps = if (isP1) p1 else p2
    if (ps.winPauseTimer > 0f) return

    val prev = ps.scratch[cellIdx]
    if (prev >= 1f) return
    val next = (prev + amount).coerceIn(0f, 1f)
    ps.scratch[cellIdx] = next
    val targetMaskCount = (next * MASK_SIZE).toInt().coerceIn(0, MASK_SIZE)
    val mask = ps.eraseMasks[cellIdx]
    for (i in 0 until targetMaskCount) mask[i] = true

    ps.lastSoundStep += (next - prev)
    if (ps.lastSoundStep >= 0.35f) {
      ps.lastSoundStep = 0f
      events += ScratchSoundEvent.FOIL_SCRATCH
    }

    evaluateCardState(ps, isP1, events)
    publish()
  }

  fun nextTicket(isP1: Boolean, events: MutableList<ScratchSoundEvent>): Boolean {
    if (winnerIsP1 != null) return false
    val ps = if (isP1) p1 else p2
    if (ps.winPauseTimer > 0f) return false

    val (syms, _) = ticketAt(ps.deckIdx)
    val canStillWin = canStillWin(syms, ps.scratch)
    val revealedCount = ps.scratch.count { it >= REVEAL_THRESHOLD }
    if (revealedCount < CELLS && canStillWin) return false

    advanceTicket(ps)
    events += ScratchSoundEvent.DUD_FLIP
    publish()
    return true
  }

  fun step(dtSec: Float, events: MutableList<ScratchSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dtSec

    for ((idx, ps) in arrayOf(p1, p2).withIndex()) {
      if (ps.winPauseTimer > 0f) {
        ps.winPauseTimer -= dtSec
        if (ps.winPauseTimer <= 0f && winnerIsP1 == null) {
          advanceTicket(ps)
          if (idx == 1) {
            cpuCellIdx = 0
            cpuWaitTimer = 0.35f
          }
        }
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && winnerIsP1 == null && p2.winPauseTimer <= 0f) {
      stepCpu(dtSec, events)
    }

    publish()
    return winnerIsP1 != null
  }

  private fun stepCpu(dtSec: Float, events: MutableList<ScratchSoundEvent>) {
    val (syms, _) = ticketAt(p2.deckIdx)
    if (!canStillWin(syms, p2.scratch) || p2.scratch.all { it >= REVEAL_THRESHOLD }) {
      cpuWaitTimer -= dtSec
      if (cpuWaitTimer <= 0f) {
        advanceTicket(p2)
        cpuCellIdx = 0
        cpuWaitTimer = cpuReactDelay()
      }
      return
    }

    val rate =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 1.15f
        CpuDifficulty.CHALLENGER -> 1.85f
        CpuDifficulty.ACE -> 2.75f
      }
    while (cpuCellIdx < CELLS && p2.scratch[cpuCellIdx] >= REVEAL_THRESHOLD) {
      cpuCellIdx++
    }
    if (cpuCellIdx < CELLS) {
      p2.scratch[cpuCellIdx] = (p2.scratch[cpuCellIdx] + rate * dtSec).coerceAtMost(1f)
      if (p2.scratch[cpuCellIdx] >= REVEAL_THRESHOLD) {
        cpuCellIdx++
        evaluateCardState(p2, isP1 = false, events = events)
        if (!canStillWin(syms, p2.scratch) || p2.scratch.all { it >= REVEAL_THRESHOLD }) {
          cpuWaitTimer = cpuReactDelay()
        }
      }
    }
  }

  private fun cpuReactDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.65f
      CpuDifficulty.CHALLENGER -> 0.38f
      CpuDifficulty.ACE -> 0.18f
    }

  private fun evaluateCardState(
    ps: PlayerScratchState,
    isP1: Boolean,
    events: MutableList<ScratchSoundEvent>,
  ) {
    val (_, winIndices) = ticketAt(ps.deckIdx)
    if (winIndices.isNotEmpty() && winIndices.all { ps.scratch[it] >= REVEAL_THRESHOLD }) {
      // Reveal whole card cleanly on win
      ps.scratch.fill(1f)
      ps.winnersFound++
      ps.banner = "WINNER FOUND!"
      events += ScratchSoundEvent.TICKET_WINNER
      if (ps.winnersFound >= settings.targetWinners) {
        winnerIsP1 = isP1
      } else {
        ps.winPauseTimer = 1.0f
      }
      return
    }

    val (syms, _) = ticketAt(ps.deckIdx)
    if (!canStillWin(syms, ps.scratch) || ps.scratch.all { it >= REVEAL_THRESHOLD }) {
      ps.banner = "NO MATCH — TAP NEXT!"
    }
  }

  private fun advanceTicket(ps: PlayerScratchState) {
    ps.deckIdx++
    ps.scratch.fill(0f)
    for (m in ps.eraseMasks) m.fill(false)
    ps.banner = "SCRATCH FOIL TO REVEAL!"
  }

  private fun canStillWin(syms: IntArray, scratch: FloatArray): Boolean {
    val counts = IntArray(NUM_SYMBOLS)
    var unrevealed = 0
    for (i in 0 until CELLS) {
      if (scratch[i] >= REVEAL_THRESHOLD) {
        counts[syms[i]]++
      } else {
        unrevealed++
      }
    }
    for (s in 0 until NUM_SYMBOLS) {
      if (counts[s] + unrevealed >= 3) return true
    }
    return false
  }

  private fun ticketAt(index: Int): Pair<IntArray, Set<Int>> {
    if (deck.isEmpty()) resetMatch(settings)
    return deck[index % deck.size]
  }

  private fun generateWinningTicket(rng: Random): Pair<IntArray, Set<Int>> {
    val winSym = rng.nextInt(NUM_SYMBOLS)
    val others = (0 until NUM_SYMBOLS).filter { it != winSym }.shuffled(rng)
    val list = ArrayList<Int>(CELLS)
    repeat(3) { list += winSym }
    // Add 3 pairs of other symbols so ONLY winSym has 3 matching
    list += others[0]; list += others[0]
    list += others[1]; list += others[1]
    list += others[2]; list += others[2]
    list.shuffle(rng)
    val arr = list.toIntArray()
    val winIndices = arr.indices.filter { arr[it] == winSym }.toSet()
    return arr to winIndices
  }

  private fun generateDudTicket(rng: Random): Pair<IntArray, Set<Int>> {
    // At most 2 of any symbol
    val pool = ArrayList<Int>(CELLS)
    val order = (0 until NUM_SYMBOLS).shuffled(rng)
    for (i in 0 until 4) {
      pool += order[i]
      pool += order[i]
    }
    pool += order[4]
    pool.shuffle(rng)
    return pool.toIntArray() to emptySet()
  }

  private fun buildSnapshot(ps: PlayerScratchState): ScratchTicketSnapshot {
    val (syms, winIndices) = ticketAt(ps.deckIdx)
    val revealedWin = if (winIndices.isNotEmpty() && winIndices.all { ps.scratch[it] >= REVEAL_THRESHOLD }) winIndices else emptySet()
    val isWon = revealedWin.isNotEmpty()
    val isBusted = !isWon && (!canStillWin(syms, ps.scratch) || ps.scratch.all { it >= REVEAL_THRESHOLD })
    return ScratchTicketSnapshot(
      ticketNumber = ps.deckIdx + 1,
      symbols = syms.toList(),
      scratchProgress = ps.scratch.toList(),
      winningIndices = winIndices,
      revealedWinningLine = revealedWin,
      isCardBusted = isBusted,
      isCardWon = isWon,
      winningTicketsFound = ps.winnersFound,
      statusBanner = ps.banner,
    )
  }

  private fun publish() {
    snapshot =
      ScratchRaceSnapshot(
        p1Ticket = buildSnapshot(p1),
        p2Ticket = buildSnapshot(p2),
        targetWinners = settings.targetWinners,
        elapsedSec = elapsedSec,
        winnerIsP1 = winnerIsP1,
      )
  }
}
