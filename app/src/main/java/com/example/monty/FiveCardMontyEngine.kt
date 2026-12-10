package com.example.monty

import com.example.model.FiveCardMontySettings
import com.example.model.GameMode
import com.example.model.MontyVariant
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

enum class MontySoundEvent {
  CARD_DEAL,
  SWAP_WHOOSH,
  PICK_SAFE,
  PICK_QUEEN,
  PICK_SKULL,
  PLAYER_ELIMINATED,
  WINNER_CROWNED,
}

enum class MontyCardKind(val label: String) {
  ROYAL_QUEEN("QUEEN"),
  SAFE_GEM("SAFE"),
  SKULL_TRAP("SKULL"),
}

enum class MontyPhase {
  PEEK,
  SHUFFLE,
  PICK,
  REVEAL_PICK,
  ROUND_CLEAR,
}

data class MontyPlayerSnapshot(
  val seatIndex: Int,
  val name: String,
  val isHuman: Boolean,
  val isP1: Boolean,
  val isHumanP2: Boolean,
  val lives: Int,
  val maxLives: Int,
  val hasShield: Boolean,
  val score: Int,
  val eliminated: Boolean,
  val pickedThisRound: Boolean,
)

data class MontyCardSnapshot(
  val cardId: Int,
  val currentSlot: Int,
  val visualX01: Float,
  val visualYArc: Float,
  val kind: MontyCardKind,
  val faceUp: Boolean,
  val pickedBySeat: Int?,
)

data class FiveCardMontySnapshot(
  val phase: MontyPhase = MontyPhase.PEEK,
  val roundNumber: Int = 1,
  val players: List<MontyPlayerSnapshot> = emptyList(),
  val cards: List<MontyCardSnapshot> = emptyList(),
  val activePickerSeat: Int = 0,
  val phaseTimerSec: Float = 0f,
  val swapsRemaining: Int = 0,
  val eliminationsCount: Int = 0,
  val statusBanner: String = "MEMORIZE THE 5 CARDS!",
  val winnerSeat: Int? = null,
)

private class MutableMontyPlayer(
  val seatIndex: Int,
  val name: String,
  val isHuman: Boolean,
  val isP1: Boolean,
  val isHumanP2: Boolean,
  var lives: Int,
  val maxLives: Int,
) {
  var hasShield = false
  var score = 0
  var eliminated = false
  var pickedThisRound = false
  // CPU belief of slot -> cardId it thinks is there
  val cpuBelievedSlotToKind = arrayOfNulls<MontyCardKind>(5)
}

private class MutableMontyCard(
  val cardId: Int,
  val kind: MontyCardKind,
  var slot: Int,
) {
  var visualX01 = slotX(slot)
  var visualYArc = 0f
  var faceUp = true
  var pickedBySeat: Int? = null
}

private fun slotX(slot: Int): Float = 0.10f + slot * 0.20f

class FiveCardMontyEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
  }

  private var settings = FiveCardMontySettings()
  private var rng = Random(1L)

  private val players = ArrayList<MutableMontyPlayer>(4)
  private val cards = ArrayList<MutableMontyCard>(5)

  private var phase = MontyPhase.PEEK
  private var roundNumber = 1
  private var phaseTimerSec = 0f
  private var swapsRemaining = 0
  private var swapFromSlot = 0
  private var swapToSlot = 1
  private var swapProgress = 0f
  private var swapDirSign = 1f

  private var activePickerPos = 0
  private var cpuThinkTimer = 0f
  private var eliminationsCount = 0
  private var statusBanner = "MEMORIZE THE 5 CARDS!"
  private var winnerSeat: Int? = null

  var snapshot: FiveCardMontySnapshot = FiveCardMontySnapshot()
    private set

  init {
    resetMatch(FiveCardMontySettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: FiveCardMontySettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: FiveCardMontySettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)

    players.clear()
    val lives = settings.startingLives
    val seatCount = settings.matchFormat.seatCount
    players.add(MutableMontyPlayer(0, "PLAYER 1", isHuman = true, isP1 = true, isHumanP2 = false, lives = lives, maxLives = lives))
    if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      players.add(MutableMontyPlayer(1, "PLAYER 2", isHuman = true, isP1 = false, isHumanP2 = true, lives = lives, maxLives = lives))
    } else {
      players.add(MutableMontyPlayer(1, "CPU 1", isHuman = false, isP1 = false, isHumanP2 = false, lives = lives, maxLives = lives))
    }
    if (seatCount >= 4) {
      players.add(MutableMontyPlayer(2, "CPU ${if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) 1 else 2}", isHuman = false, isP1 = false, isHumanP2 = false, lives = lives, maxLives = lives))
      players.add(MutableMontyPlayer(3, "CPU ${if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) 2 else 3}", isHuman = false, isP1 = false, isHumanP2 = false, lives = lives, maxLives = lives))
    }

    roundNumber = 1
    eliminationsCount = 0
    winnerSeat = null
    startRound()
  }

  private fun startRound() {
    players.forEach { it.pickedThisRound = false }
    val trapCount = settings.variant.trapCount
    val kinds = buildList {
      add(MontyCardKind.ROYAL_QUEEN)
      repeat(trapCount) { add(MontyCardKind.SKULL_TRAP) }
      while (size < 5) add(MontyCardKind.SAFE_GEM)
    }.shuffled(rng)

    cards.clear()
    kinds.forEachIndexed { slot, kind ->
      cards.add(MutableMontyCard(cardId = slot, kind = kind, slot = slot))
    }

    // Initialize CPU observation during PEEK
    val peekAcc = settings.cpuDifficulty.lerp(0.45f, 0.99f)
    for (p in players) {
      if (!p.isHuman) {
        for (s in 0 until 5) {
          p.cpuBelievedSlotToKind[s] =
            if (rng.nextFloat() < peekAcc) cards.first { it.slot == s }.kind else null
        }
      }
    }

    phase = MontyPhase.PEEK
    phaseTimerSec = settings.speedTier.peekSec
    swapsRemaining = settings.speedTier.swapsPerRound + ((roundNumber - 1) / 2).coerceAtMost(4)
    swapProgress = 0f
    activePickerPos = nextAliveSeatFrom((roundNumber - 1) % players.size)
    statusBanner = "ROUND $roundNumber · WATCH THE SKULLS!"
    snapshot = buildSnapshot()
  }

  fun pickSlot(slotIndex: Int, outEvents: MutableList<MontySoundEvent>): Boolean {
    if (winnerSeat != null || phase != MontyPhase.PICK) return false
    val picker = players.getOrNull(activePickerPos) ?: return false
    if (!picker.isHuman) return false
    return executePick(picker, slotIndex, outEvents)
  }

  private fun executePick(
    picker: MutableMontyPlayer,
    slotIndex: Int,
    outEvents: MutableList<MontySoundEvent>,
  ): Boolean {
    val card = cards.firstOrNull { it.slot == slotIndex } ?: return false
    if (card.pickedBySeat != null) return false

    card.faceUp = true
    card.pickedBySeat = picker.seatIndex
    picker.pickedThisRound = true

    when (card.kind) {
      MontyCardKind.SAFE_GEM -> {
        picker.score += 50
        statusBanner = "${picker.name} FOUND A SAFE GEM! (+50)"
        outEvents.add(MontySoundEvent.PICK_SAFE)
      }
      MontyCardKind.ROYAL_QUEEN -> {
        if (!picker.hasShield) {
          picker.hasShield = true
          picker.score += 150
          statusBanner = "${picker.name} DREW THE QUEEN! (+SHIELD)"
        } else {
          picker.score += 250
          statusBanner = "${picker.name} ROYAL QUEEN BONUS! (+250)"
        }
        outEvents.add(MontySoundEvent.PICK_QUEEN)
      }
      MontyCardKind.SKULL_TRAP -> {
        if (picker.hasShield) {
          picker.hasShield = false
          statusBanner = "${picker.name}'S SHIELD BLOCKED A SKULL!"
          outEvents.add(MontySoundEvent.PICK_SAFE)
        } else {
          picker.lives = max(0, picker.lives - 1)
          outEvents.add(MontySoundEvent.PICK_SKULL)
          if (picker.lives <= 0) {
            picker.eliminated = true
            eliminationsCount++
            statusBanner = "${picker.name} ELIMINATED BY SKULL!"
            outEvents.add(MontySoundEvent.PLAYER_ELIMINATED)
          } else {
            statusBanner = "${picker.name} HIT A SKULL! (${picker.lives} ❤️ LEFT)"
          }
        }
      }
    }

    val survivors = players.filter { !it.eliminated }
    if (survivors.size <= 1) {
      val champ = survivors.firstOrNull() ?: picker
      winnerSeat = champ.seatIndex
      statusBanner = "${champ.name} IS LAST ONE STANDING!"
      outEvents.add(MontySoundEvent.WINNER_CROWNED)
      snapshot = buildSnapshot()
      return true
    }

    phase = MontyPhase.REVEAL_PICK
    phaseTimerSec = 0.90f
    snapshot = buildSnapshot()
    return true
  }

  fun step(dt: Float, outEvents: MutableList<MontySoundEvent>): Boolean {
    if (winnerSeat != null) return true

    when (phase) {
      MontyPhase.PEEK -> {
        phaseTimerSec -= dt
        if (phaseTimerSec <= 0f) {
          cards.forEach { it.faceUp = false }
          beginNextSwap(outEvents)
        }
      }
      MontyPhase.SHUFFLE -> {
        val swapDur = settings.speedTier.swapSec
        swapProgress += dt / swapDur
        if (swapProgress >= 1f) {
          completeCurrentSwap()
          if (swapsRemaining > 0) {
            beginNextSwap(outEvents)
          } else {
            phase = MontyPhase.PICK
            activePickerPos = nextUnpickedAliveSeatFrom((roundNumber - 1) % players.size) ?: 0
            val p = players[activePickerPos]
            statusBanner = "${p.name}'S TURN · PICK A CARD!"
            if (!p.isHuman) {
              cpuThinkTimer = settings.cpuDifficulty.lerp(0.85f, 0.42f)
            }
          }
        } else {
          val smooth = swapProgress * swapProgress * (3f - 2f * swapProgress)
          val cA = cards.first { it.slot == swapFromSlot }
          val cB = cards.first { it.slot == swapToSlot }
          val arc = sin(PI.toFloat() * swapProgress) * 0.28f * swapDirSign
          cA.visualX01 = slotX(swapFromSlot) + (slotX(swapToSlot) - slotX(swapFromSlot)) * smooth
          cA.visualYArc = arc
          cB.visualX01 = slotX(swapToSlot) + (slotX(swapFromSlot) - slotX(swapToSlot)) * smooth
          cB.visualYArc = -arc
        }
      }
      MontyPhase.PICK -> {
        val active = players.getOrNull(activePickerPos)
        if (active != null && !active.isHuman && !active.eliminated) {
          cpuThinkTimer -= dt
          if (cpuThinkTimer <= 0f) {
            performCpuPick(active, outEvents)
          }
        }
      }
      MontyPhase.REVEAL_PICK -> {
        phaseTimerSec -= dt
        if (phaseTimerSec <= 0f) {
          val nextSeat = nextUnpickedAliveSeatFrom((activePickerPos + 1) % players.size)
          if (nextSeat != null) {
            activePickerPos = nextSeat
            phase = MontyPhase.PICK
            val p = players[activePickerPos]
            statusBanner = "${p.name}'S TURN · PICK A CARD!"
            if (!p.isHuman) {
              cpuThinkTimer = settings.cpuDifficulty.lerp(0.80f, 0.38f)
            }
          } else {
            // Everyone picked this round -> briefly reveal remaining unpicked cards
            cards.forEach { it.faceUp = true }
            phase = MontyPhase.ROUND_CLEAR
            phaseTimerSec = 1.05f
            statusBanner = "ROUND $roundNumber CLEAR · NEXT HAND..."
          }
        }
      }
      MontyPhase.ROUND_CLEAR -> {
        phaseTimerSec -= dt
        if (phaseTimerSec <= 0f) {
          roundNumber++
          outEvents.add(MontySoundEvent.CARD_DEAL)
          startRound()
        }
      }
    }

    snapshot = buildSnapshot()
    return winnerSeat != null
  }

  private fun beginNextSwap(outEvents: MutableList<MontySoundEvent>) {
    phase = MontyPhase.SHUFFLE
    swapsRemaining--
    swapProgress = 0f
    swapFromSlot = rng.nextInt(5)
    do {
      swapToSlot = rng.nextInt(5)
    } while (swapToSlot == swapFromSlot)
    swapDirSign = if (rng.nextBoolean()) 1f else -1f
    statusBanner = "SHUFFLING... KEEP YOUR EYES PEELED!"
    outEvents.add(MontySoundEvent.SWAP_WHOOSH)
  }

  private fun completeCurrentSwap() {
    val cA = cards.first { it.slot == swapFromSlot }
    val cB = cards.first { it.slot == swapToSlot }
    cA.slot = swapToSlot
    cB.slot = swapFromSlot
    cards.forEach {
      it.visualX01 = slotX(it.slot)
      it.visualYArc = 0f
    }

    // Update CPU beliefs with difficulty-scaled tracking accuracy
    val trackAcc = settings.cpuDifficulty.lerp(0.28f, 0.97f)
    for (p in players) {
      if (!p.isHuman) {
        if (rng.nextFloat() < trackAcc) {
          val tmp = p.cpuBelievedSlotToKind[swapFromSlot]
          p.cpuBelievedSlotToKind[swapFromSlot] = p.cpuBelievedSlotToKind[swapToSlot]
          p.cpuBelievedSlotToKind[swapToSlot] = tmp
        } else if (rng.nextFloat() < 0.45f) {
          // Dropped track of one or both swapped slots
          p.cpuBelievedSlotToKind[swapFromSlot] = null
          p.cpuBelievedSlotToKind[swapToSlot] = null
        }
      }
    }
  }

  private fun performCpuPick(cpu: MutableMontyPlayer, outEvents: MutableList<MontySoundEvent>) {
    val availableSlots = cards.filter { it.pickedBySeat == null }.map { it.slot }
    if (availableSlots.isEmpty()) return

    val smartChance = settings.cpuDifficulty.lerp(0.22f, 0.96f)
    val chosenSlot =
      if (rng.nextFloat() < smartChance) {
        val queenSlot = availableSlots.firstOrNull { cpu.cpuBelievedSlotToKind[it] == MontyCardKind.ROYAL_QUEEN }
        val safeSlots = availableSlots.filter { cpu.cpuBelievedSlotToKind[it] == MontyCardKind.SAFE_GEM }
        val nonSkullSlots = availableSlots.filter { cpu.cpuBelievedSlotToKind[it] != MontyCardKind.SKULL_TRAP }
        when {
          queenSlot != null -> queenSlot
          safeSlots.isNotEmpty() -> safeSlots[rng.nextInt(safeSlots.size)]
          nonSkullSlots.isNotEmpty() -> nonSkullSlots[rng.nextInt(nonSkullSlots.size)]
          else -> availableSlots[rng.nextInt(availableSlots.size)]
        }
      } else {
        availableSlots[rng.nextInt(availableSlots.size)]
      }

    executePick(cpu, chosenSlot, outEvents)
  }

  private fun nextAliveSeatFrom(startIdx: Int): Int {
    for (offset in 0 until players.size) {
      val idx = (startIdx + offset) % players.size
      if (!players[idx].eliminated) return idx
    }
    return 0
  }

  private fun nextUnpickedAliveSeatFrom(startIdx: Int): Int? {
    for (offset in 0 until players.size) {
      val idx = (startIdx + offset) % players.size
      val p = players[idx]
      if (!p.eliminated && !p.pickedThisRound) return idx
    }
    return null
  }

  private fun buildSnapshot(): FiveCardMontySnapshot =
    FiveCardMontySnapshot(
      phase = phase,
      roundNumber = roundNumber,
      players =
        players.map {
          MontyPlayerSnapshot(
            seatIndex = it.seatIndex,
            name = it.name,
            isHuman = it.isHuman,
            isP1 = it.isP1,
            isHumanP2 = it.isHumanP2,
            lives = it.lives,
            maxLives = it.maxLives,
            hasShield = it.hasShield,
            score = it.score,
            eliminated = it.eliminated,
            pickedThisRound = it.pickedThisRound,
          )
        },
      cards =
        cards.map {
          MontyCardSnapshot(
            cardId = it.cardId,
            currentSlot = it.slot,
            visualX01 = it.visualX01,
            visualYArc = it.visualYArc,
            kind = it.kind,
            faceUp = it.faceUp,
            pickedBySeat = it.pickedBySeat,
          )
        },
      activePickerSeat = activePickerPos,
      phaseTimerSec = phaseTimerSec,
      swapsRemaining = swapsRemaining,
      eliminationsCount = eliminationsCount,
      statusBanner = statusBanner,
      winnerSeat = winnerSeat,
    )
}
