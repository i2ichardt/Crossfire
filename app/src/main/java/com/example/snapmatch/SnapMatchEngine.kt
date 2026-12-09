package com.example.snapmatch

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.SnapMatchSettings
import com.example.model.SnapMatchVariant
import kotlin.random.Random

enum class SnapIconKind {
  STAR,
  HEART,
  DIAMOND,
  BOLT,
  CROWN,
  ROCKET,
  MOON,
  SUN,
  SHIELD,
  ANCHOR,
  TREFOIL,
  HOURGLASS,
}

enum class SnapTint(val argb: Long) {
  GOLD(0xFFFACC15),
  CORAL(0xFFF43F5E),
  CYAN(0xFF22D3EE),
  EMERALD(0xFF34D399),
  VIOLET(0xFFA78BFA),
  ORANGE(0xFFFB923C),
}

enum class SnapPhase {
  GET_READY,
  LIVE_HUNT,
  ROUND_CLAIMED,
}

enum class SnapSoundEvent {
  CARD_DEAL,
  SNAP_CLAIMED,
  WRONG_BUZZ,
}

data class SnapCard(
  val icon: SnapIconKind,
  val tint: SnapTint,
  val rotationDeg: Float,
  val isMatch: Boolean,
)

data class SnapMatchSnapshot(
  val phase: SnapPhase = SnapPhase.GET_READY,
  val roundNumber: Int = 1,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val targetCard: SnapCard = SnapCard(SnapIconKind.STAR, SnapTint.GOLD, 0f, true),
  val p1Deck: List<SnapCard> = emptyList(),
  val p2Deck: List<SnapCard> = emptyList(),
  val p1LockTimer: Float = 0f,
  val p2LockTimer: Float = 0f,
  val p1Streak: Int = 0,
  val p2Streak: Int = 0,
  val fastestSnapMs: Int = 0,
  val bannerText: String = "GET READY!",
  val winnerIsP1: Boolean? = null,
)

class SnapMatchEngine(initialSettings: SnapMatchSettings = SnapMatchSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    private const val LOCKOUT_PENALTY_SEC = 0.85f
  }

  private var settings = initialSettings
  private var phase = SnapPhase.GET_READY
  private var phaseTimer = 0.45f
  private var roundElapsedSec = 0f

  private var roundNumber = 1
  private var p1Score = 0
  private var p2Score = 0
  private var p1Streak = 0
  private var p2Streak = 0
  private var fastestSnapMs = 0

  private var targetCard = SnapCard(SnapIconKind.STAR, SnapTint.GOLD, 0f, true)
  private var p1Deck = emptyList<SnapCard>()
  private var p2Deck = emptyList<SnapCard>()

  private var p1LockTimer = 0f
  private var p2LockTimer = 0f

  private var cpuReactionTimer = 0f
  private var cpuWillMissFirst = false

  private var bannerText = "MATCH THE CENTER IMAGE!"
  private var winnerIsP1: Boolean? = null

  private val rng = Random(System.nanoTime())

  var snapshot: SnapMatchSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: SnapMatchSettings) {
    val varChanged = newSettings.variant != settings.variant
    settings = newSettings
    if (varChanged && winnerIsP1 == null) {
      dealRound()
    }
    publish()
  }

  fun resetMatch(newSettings: SnapMatchSettings = settings) {
    settings = newSettings
    roundNumber = 1
    p1Score = 0
    p2Score = 0
    p1Streak = 0
    p2Streak = 0
    fastestSnapMs = 0
    p1LockTimer = 0f
    p2LockTimer = 0f
    winnerIsP1 = null
    dealRound()
    publish()
  }

  private fun dealRound() {
    val allIcons = SnapIconKind.entries.toList()
    val allTints = SnapTint.entries.toList()
    val targetIcon = allIcons[rng.nextInt(allIcons.size)]
    val targetTint =
      if (settings.variant == SnapMatchVariant.COLOR_TRAP) {
        allTints[rng.nextInt(allTints.size)]
      } else {
        // Distinct tint per icon in Quick Snap & 9-Grid so every symbol keeps a bright signature color
        allTints[targetIcon.ordinal % allTints.size]
      }
    targetCard = SnapCard(targetIcon, targetTint, 0f, true)

    val deckSize = if (settings.variant == SnapMatchVariant.BLITZ_9) 9 else 6
    p1Deck = buildPlayerDeck(targetIcon, targetTint, deckSize)
    p2Deck = buildPlayerDeck(targetIcon, targetTint, deckSize)

    p1LockTimer = 0f
    p2LockTimer = 0f
    roundElapsedSec = 0f
    phase = SnapPhase.GET_READY
    phaseTimer = 0.40f
    bannerText =
      when (settings.variant) {
        SnapMatchVariant.COLOR_TRAP -> "MATCH SHAPE + COLOR!"
        SnapMatchVariant.BLITZ_9 -> "FASTEST 9-GRID SNAP!"
        SnapMatchVariant.CLASSIC_SNAP -> "FIRST TO TAP MATCH WINS!"
      }

    val baseCpuSec =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 1.35f + rng.nextFloat() * 0.55f
        CpuDifficulty.CHALLENGER -> 0.86f + rng.nextFloat() * 0.35f
        CpuDifficulty.ACE -> 0.54f + rng.nextFloat() * 0.22f
      }
    val sizeAdjust = if (deckSize == 9) 0.16f else 0f
    cpuReactionTimer = baseCpuSec + sizeAdjust
    cpuWillMissFirst =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> rng.nextFloat() < 0.22f
        CpuDifficulty.CHALLENGER -> rng.nextFloat() < 0.08f
        CpuDifficulty.ACE -> false
      }
  }

  private fun buildPlayerDeck(
    targetIcon: SnapIconKind,
    targetTint: SnapTint,
    deckSize: Int,
  ): List<SnapCard> {
    val list = ArrayList<SnapCard>(deckSize)
    val rot = if (settings.variant == SnapMatchVariant.BLITZ_9) (rng.nextInt(4) * 45 - 60).toFloat() else 0f
    list.add(SnapCard(targetIcon, targetTint, rot, isMatch = true))

    val otherIcons = SnapIconKind.entries.filter { it != targetIcon }.shuffled(rng)
    val otherTints = SnapTint.entries.filter { it != targetTint }.shuffled(rng)

    var iconIdx = 0
    while (list.size < deckSize) {
      val decRot = if (settings.variant == SnapMatchVariant.BLITZ_9) (rng.nextInt(6) * 30 - 75).toFloat() else 0f
      if (settings.variant == SnapMatchVariant.COLOR_TRAP && list.size <= 2) {
        // Add same icon with wrong tint, and right tint with wrong icon!
        if (list.size == 1) {
          list.add(SnapCard(targetIcon, otherTints[0], decRot, isMatch = false))
        } else {
          list.add(SnapCard(otherIcons[iconIdx++], targetTint, decRot, isMatch = false))
        }
      } else {
        val ic = otherIcons[iconIdx % otherIcons.size]
        iconIdx++
        val tn =
          if (settings.variant == SnapMatchVariant.COLOR_TRAP) {
            SnapTint.entries[rng.nextInt(SnapTint.entries.size)]
          } else {
            SnapTint.entries[ic.ordinal % SnapTint.entries.size]
          }
        if (ic == targetIcon && tn == targetTint) continue
        list.add(SnapCard(ic, tn, decRot, isMatch = false))
      }
    }
    list.shuffle(rng)
    return list
  }

  fun tapCard(isP1: Boolean, index: Int, events: MutableList<SnapSoundEvent>) {
    if (winnerIsP1 != null || phase != SnapPhase.LIVE_HUNT) return
    val deck = if (isP1) p1Deck else p2Deck
    if (index !in deck.indices) return

    if (isP1 && p1LockTimer > 0f) return
    if (!isP1 && p2LockTimer > 0f) return

    val card = deck[index]
    if (card.isMatch) {
      val reactMs = (roundElapsedSec * 1000f).toInt().coerceAtLeast(50)
      if (isP1 && (fastestSnapMs == 0 || reactMs < fastestSnapMs)) {
        fastestSnapMs = reactMs
      }
      if (isP1) {
        p1Score++
        p1Streak++
        p2Streak = 0
        bannerText = "P1 SNAP! (${reactMs}ms)"
      } else {
        p2Score++
        p2Streak++
        p1Streak = 0
        val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
        bannerText = "$opp SNAP! (${reactMs}ms)"
      }
      events.add(SnapSoundEvent.SNAP_CLAIMED)

      if (p1Score >= settings.targetPoints) {
        winnerIsP1 = true
      } else if (p2Score >= settings.targetPoints) {
        winnerIsP1 = false
      } else {
        phase = SnapPhase.ROUND_CLAIMED
        phaseTimer = 0.72f
      }
    } else {
      if (isP1) {
        p1LockTimer = LOCKOUT_PENALTY_SEC
        p1Streak = 0
        bannerText = "P1 MISSED — LOCKED!"
      } else {
        p2LockTimer = LOCKOUT_PENALTY_SEC
        p2Streak = 0
        val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
        bannerText = "$opp MISSED — LOCKED!"
      }
      events.add(SnapSoundEvent.WRONG_BUZZ)
    }

    publish()
  }

  fun step(dt: Float, events: MutableList<SnapSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    p1LockTimer = (p1LockTimer - dt).coerceAtLeast(0f)
    p2LockTimer = (p2LockTimer - dt).coerceAtLeast(0f)

    when (phase) {
      SnapPhase.GET_READY -> {
        phaseTimer -= dt
        if (phaseTimer <= 0f) {
          phase = SnapPhase.LIVE_HUNT
          roundElapsedSec = 0f
          events.add(SnapSoundEvent.CARD_DEAL)
        }
      }

      SnapPhase.LIVE_HUNT -> {
        roundElapsedSec += dt
        if (settings.gameMode == GameMode.ONE_PLAYER_CPU && p2LockTimer <= 0f) {
          cpuReactionTimer -= dt
          if (cpuReactionTimer <= 0f) {
            if (cpuWillMissFirst) {
              cpuWillMissFirst = false
              val wrongIdx = p2Deck.indexOfFirst { !it.isMatch }.coerceAtLeast(0)
              cpuReactionTimer = 0.55f
              tapCard(isP1 = false, index = wrongIdx, events = events)
            } else {
              val matchIdx = p2Deck.indexOfFirst { it.isMatch }.coerceAtLeast(0)
              tapCard(isP1 = false, index = matchIdx, events = events)
            }
          }
        }
      }

      SnapPhase.ROUND_CLAIMED -> {
        phaseTimer -= dt
        if (phaseTimer <= 0f) {
          roundNumber++
          dealRound()
        }
      }
    }

    publish()
    return winnerIsP1 != null
  }

  private fun buildSnapshot(): SnapMatchSnapshot =
    SnapMatchSnapshot(
      phase = phase,
      roundNumber = roundNumber,
      p1Score = p1Score,
      p2Score = p2Score,
      targetCard = targetCard,
      p1Deck = p1Deck,
      p2Deck = p2Deck,
      p1LockTimer = p1LockTimer,
      p2LockTimer = p2LockTimer,
      p1Streak = p1Streak,
      p2Streak = p2Streak,
      fastestSnapMs = fastestSnapMs,
      bannerText = bannerText,
      winnerIsP1 = winnerIsP1,
    )

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
