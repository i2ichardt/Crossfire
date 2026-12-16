package com.example.coinpusher

import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherVariant
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class PusherSoundEvent {
  COIN_DROP,
  COIN_COLLECT,
  BONUS_COLLECT,
  TOWER_TOPPLE,
  CARD_COLLECT,
  BONUS_GATE_HIT,
  COIN_SHOWER,
  GUARD_WALLS_UP,
}

enum class PusherTokenKind {
  STANDARD,
  GOLD_2X,
  MEGA_COIN,
  BUMPER_WALL,
  COIN_SHOWER,
}

enum class PrizeCardSuit(
  val label: String,
  val shortTag: String,
  val colorHex: Long,
) {
  DRAGON("Dragon", "DRG", 0xFFEF4444),
  CROWN("Crown", "CRN", 0xFFFACC15),
  ROCKET("Rocket", "RKT", 0xFF38BDF8),
  GEM("Crystal", "GEM", 0xFFA855F7),
  STAR("Nova", "STR", 0xFF22C55E),
  TROPHY("Trophy", "TRP", 0xFFFB923C),
}

data class PusherCoinState(
  val id: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  val kind: PusherTokenKind,
  val onShelf: Boolean,
  val dropProgress: Float, // 0f = falling from chute, 1f = settled on deck/shelf
)

data class PusherTowerState(
  val id: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  val stackHeight: Int, // 4..8 coins high
  val tiltDeg: Float,
)

data class PusherCardState(
  val id: Int,
  val x: Float,
  val y: Float,
  val angleDeg: Float,
  val suit: PrizeCardSuit,
)

data class PusherPopup(
  val id: Int,
  val x: Float,
  val y: Float,
  val text: String,
  val isGold: Boolean,
  val life: Float,
)

data class PusherSpark(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val life: Float,
  val colorHex: Long,
)

data class CoinPusherCabinetState(
  val score: Int = 0,
  val coinReserve: Int = 45,
  val towersToppled: Int = 0,
  val cardsCollected: Set<PrizeCardSuit> = emptySet(),
  val completedSets: Int = 0,
  val shelfY: Float = 0.34f,
  val bonusGateX: Float = 0.50f,
  val guardWallsSec: Float = 0f,
  val megaCharge: Int = 0, // 0..5 hits to unlock a free Mega Drop!
  val megaReady: Boolean = false,
  val showerBannerSec: Float = 0f,
  val lastDropX: Float = 0.50f,
  val dropCooldownFrac: Float = 0f,
  val coins: List<PusherCoinState> = emptyList(),
  val towers: List<PusherTowerState> = emptyList(),
  val cards: List<PusherCardState> = emptyList(),
  val popups: List<PusherPopup> = emptyList(),
  val sparks: List<PusherSpark> = emptyList(),
)

data class CoinPusherSnapshot(
  val p1: CoinPusherCabinetState = CoinPusherCabinetState(),
  val p2: CoinPusherCabinetState = CoinPusherCabinetState(),
  val activeSetSuits: List<PrizeCardSuit> = PrizeCardSuit.entries.take(4),
  val towerWinTarget: Int = 5,
  val remainingSec: Float = 90f,
  val totalSec: Float = 90f,
  val winnerIsP1: Boolean? = null,
  val isTie: Boolean = false,
  val winReason: String = "",
)

class CoinPusherEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val SHELF_BACK_Y = 0.24f
    const val SHELF_FRONT_Y = 0.44f
    const val FRONT_EDGE_Y = 0.90f
    const val SIDE_GUTTER_START_Y = 0.68f
    const val COIN_RADIUS = 0.044f
    const val MEGA_RADIUS = 0.068f
    const val TOWER_RADIUS = 0.056f
    const val CARD_RADIUS = 0.060f
    const val BONUS_GATE_HALF_W = 0.115f
    const val TOWER_TOPPLE_GOAL = 5
    const val DROP_COOLDOWN_SEC = 0.16f
    const val MAX_COINS_PER_DECK = 68
  }

  private class MutableCoin(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val radius: Float,
    val mass: Float,
    val kind: PusherTokenKind,
    var onShelf: Boolean = false,
    var dropProgress: Float = 1f,
  )

  private class MutableTower(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val radius: Float = TOWER_RADIUS,
    val mass: Float = 3.2f,
    val stackHeight: Int,
    var tiltDeg: Float = 0f,
  )

  private class MutableCard(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angleDeg: Float,
    val suit: PrizeCardSuit,
  )

  private class MutablePopup(
    val id: Int,
    var x: Float,
    var y: Float,
    val text: String,
    val isGold: Boolean,
    var life: Float = 1f,
  )

  private class MutableSpark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float = 1f,
    val colorHex: Long,
  )

  private class MutableCabinet {
    var score = 0
    var coinReserve = 45
    var rechargeTimer = 0f
    var towersToppled = 0
    val cardsCollected = mutableSetOf<PrizeCardSuit>()
    var completedSets = 0
    var guardWallsSec = 0f
    var megaCharge = 0
    var showerQueue = 0
    var showerTick = 0f
    var showerBannerSec = 0f
    var lastDropX = 0.50f
    var dropCooldown = 0f
    var nextTowerSpawnSec = 14f
    var nextCardSpawnSec = 9f
    val coins = mutableListOf<MutableCoin>()
    val towers = mutableListOf<MutableTower>()
    val cards = mutableListOf<MutableCard>()
    val popups = mutableListOf<MutablePopup>()
    val sparks = mutableListOf<MutableSpark>()
  }

  private var settings = CoinPusherSettings()
  private var rng = Random(System.nanoTime())
  private var nextEntityId = 1

  private val p1 = MutableCabinet()
  private val p2 = MutableCabinet()

  private var shelfPhase = 0f
  private var shelfY = 0.34f
  private var prevShelfY = 0.34f
  private var bonusGatePhase = 0f
  private var bonusGateX = 0.50f

  private var remainingSec = 90f
  private var totalSec = 90f
  private var matchOver = false
  private var winnerIsP1: Boolean? = null
  private var isTie = false
  private var winReason = ""

  private var cpuDropTimer = 0.65f

  var snapshot: CoinPusherSnapshot = CoinPusherSnapshot()
    private set

  fun updateLiveSettings(newSettings: CoinPusherSettings) {
    settings = newSettings
  }

  private fun activeSuits(): List<PrizeCardSuit> =
    PrizeCardSuit.entries.take(settings.cardGoal.setSize)

  fun resetMatch(newSettings: CoinPusherSettings) {
    settings = newSettings
    val seed = System.nanoTime()
    rng = Random(seed)
    nextEntityId = 1
    shelfPhase = 0f
    shelfY = 0.34f
    prevShelfY = 0.34f
    bonusGatePhase = 0f
    bonusGateX = 0.50f

    totalSec = newSettings.duration.seconds.toFloat()
    remainingSec = totalSec
    matchOver = false
    winnerIsP1 = null
    isTie = false
    winReason = ""
    cpuDropTimer = 0.55f

    // Seed both cabinets identically using the exact same deterministic seed for a 100% fair duel!
    resetCabinet(p1, Random(seed xor 0x5A5A5A5AL))
    resetCabinet(p2, Random(seed xor 0x5A5A5A5AL))

    snapshot = buildSnapshot()
  }

  private fun resetCabinet(cab: MutableCabinet, deckRng: Random) {
    cab.score = 0
    cab.coinReserve = 45
    cab.rechargeTimer = 0f
    cab.towersToppled = 0
    cab.cardsCollected.clear()
    cab.completedSets = 0
    cab.guardWallsSec = 0f
    cab.megaCharge = 0
    cab.showerQueue = 0
    cab.showerTick = 0f
    cab.showerBannerSec = 0f
    cab.lastDropX = 0.50f
    cab.dropCooldown = 0f
    cab.nextTowerSpawnSec = if (settings.variant == CoinPusherVariant.TOWER_TOPPLE) 8f else 15f
    cab.nextCardSpawnSec = if (settings.variant == CoinPusherVariant.CARD_SETS) 6f else 12f
    cab.coins.clear()
    cab.towers.clear()
    cab.cards.clear()
    cab.popups.clear()
    cab.sparks.clear()

    // Pre-populate a lush, inviting arcade coin bed across the deck!
    val rows = 5
    val cols = 7
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val baseX = 0.14f + c * 0.12f + (deckRng.nextFloat() - 0.5f) * 0.03f
        val baseY = 0.45f + r * 0.095f + (deckRng.nextFloat() - 0.5f) * 0.025f
        val roll = deckRng.nextFloat()
        val kind =
          when {
            r == 3 && c == 3 -> PusherTokenKind.GOLD_2X
            r == 2 && c == 1 -> PusherTokenKind.BUMPER_WALL
            r == 2 && c == 5 -> PusherTokenKind.COIN_SHOWER
            roll < 0.14f -> PusherTokenKind.GOLD_2X
            else -> PusherTokenKind.STANDARD
          }
        cab.coins.add(
          MutableCoin(
            id = nextEntityId++,
            x = baseX.coerceIn(0.11f, 0.89f),
            y = baseY.coerceIn(0.42f, 0.86f),
            radius = COIN_RADIUS,
            mass = 1.0f,
            kind = kind,
            onShelf = false,
            dropProgress = 1f,
          ),
        )
      }
    }

    // Add initial Coin Towers near the mid-front deck
    val towerCount = if (settings.variant == CoinPusherVariant.TOWER_TOPPLE) 3 else 2
    val towerXs = if (towerCount == 3) listOf(0.24f, 0.50f, 0.76f) else listOf(0.30f, 0.70f)
    towerXs.forEachIndexed { idx, tx ->
      val h = if (settings.variant == CoinPusherVariant.TOWER_TOPPLE) 6 + (idx % 3) else 5 + (idx % 2) * 2
      cab.towers.add(
        MutableTower(
          id = nextEntityId++,
          x = tx,
          y = 0.62f + (idx % 2) * 0.08f,
          stackHeight = h,
        ),
      )
    }

    // Add initial Collectible Foil Prize Cards
    val suits = activeSuits()
    val cardCount = if (settings.variant == CoinPusherVariant.CARD_SETS) min(3, suits.size) else 2
    for (i in 0 until cardCount) {
      val cx = 0.25f + i * (0.50f / max(1, cardCount - 1))
      cab.cards.add(
        MutableCard(
          id = nextEntityId++,
          x = if (cardCount == 1) 0.50f else cx,
          y = 0.54f + (i % 2) * 0.14f,
          angleDeg = -10f + i * 10f,
          suit = suits[i % suits.size],
        ),
      )
    }
  }

  fun dropCoin(isP1: Boolean, normX: Float, useMega: Boolean, events: MutableList<PusherSoundEvent>): Boolean {
    if (matchOver || remainingSec <= 0f) return false
    val cab = if (isP1) p1 else p2
    if (cab.dropCooldown > 0f) return false
    if (useMega && cab.megaCharge < 5) return false
    if (!useMega && cab.coinReserve <= 0) return false

    val clampedX = normX.coerceIn(0.11f, 0.89f)
    cab.lastDropX = clampedX
    cab.dropCooldown = DROP_COOLDOWN_SEC

    val kind =
      if (useMega) {
        cab.megaCharge = 0
        PusherTokenKind.MEGA_COIN
      } else {
        cab.coinReserve--
        if (rng.nextFloat() < 0.12f) PusherTokenKind.GOLD_2X else PusherTokenKind.STANDARD
      }

    // Check if the drop passed cleanly through the sweeping Bonus Gate!
    val hitBonusGate = abs(clampedX - bonusGateX) <= BONUS_GATE_HALF_W
    if (hitBonusGate) {
      cab.megaCharge = (cab.megaCharge + 1).coerceAtMost(5)
      events.add(PusherSoundEvent.BONUS_GATE_HIT)
      triggerBonusGateReward(cab, clampedX, events)
    }

    spawnCoinAtChute(cab, clampedX, kind)
    events.add(PusherSoundEvent.COIN_DROP)
    return true
  }

  private fun triggerBonusGateReward(
    cab: MutableCabinet,
    x: Float,
    events: MutableList<PusherSoundEvent>,
  ) {
    val roll = rng.nextInt(4)
    when (roll) {
      0 -> {
        // Bonus Gold 2x coin drops right alongside
        spawnCoinAtChute(cab, (x + 0.05f).coerceIn(0.12f, 0.88f), PusherTokenKind.GOLD_2X)
        spawnPopup(cab, x, 0.18f, "GATE BONUS: 2× GOLD!", true)
      }
      1 -> {
        // Raise side guard walls for 7s!
        cab.guardWallsSec = max(cab.guardWallsSec, 7.5f)
        spawnPopup(cab, x, 0.18f, "GATE BONUS: GUARD RAILS!", true)
        events.add(PusherSoundEvent.GUARD_WALLS_UP)
      }
      2 -> {
        // Drop a mini 4-coin tower or missing prize card!
        if (settings.variant == CoinPusherVariant.CARD_SETS && cab.cards.size < 4) {
          spawnNeededCard(cab, x)
          spawnPopup(cab, x, 0.18f, "GATE BONUS: PRIZE CARD!", true)
        } else if (cab.towers.size < 4) {
          cab.towers.add(MutableTower(nextEntityId++, x.coerceIn(0.18f, 0.82f), shelfY + 0.04f, stackHeight = 5))
          spawnPopup(cab, x, 0.18f, "GATE BONUS: COIN TOWER!", true)
        } else {
          cab.coinReserve += 3
          spawnPopup(cab, x, 0.18f, "GATE BONUS: +3 COINS!", true)
        }
      }
      else -> {
        // Mini 4-coin shower!
        cab.showerQueue += 4
        cab.showerBannerSec = 2.4f
        spawnPopup(cab, x, 0.18f, "GATE BONUS: COIN RAIN!", true)
        events.add(PusherSoundEvent.COIN_SHOWER)
      }
    }
    spawnSparks(cab, x, 0.18f, 0xFFFACC15, 8)
  }

  private fun spawnCoinAtChute(cab: MutableCabinet, x: Float, kind: PusherTokenKind) {
    // Keep total coins capped smoothly for crisp 60Hz performance
    if (cab.coins.size >= MAX_COINS_PER_DECK) {
      val idx = cab.coins.indexOfFirst { it.kind == PusherTokenKind.STANDARD && it.y < 0.55f }
      if (idx >= 0) cab.coins.removeAt(idx)
    }
    val isMega = kind == PusherTokenKind.MEGA_COIN
    cab.coins.add(
      MutableCoin(
        id = nextEntityId++,
        x = x.coerceIn(0.11f, 0.89f),
        y = (shelfY - 0.04f).coerceIn(0.18f, 0.40f),
        vx = (rng.nextFloat() - 0.5f) * 0.06f,
        vy = 0.24f,
        radius = if (isMega) MEGA_RADIUS else COIN_RADIUS,
        mass = if (isMega) 3.4f else 1.0f,
        kind = kind,
        onShelf = true,
        dropProgress = 0f,
      ),
    )
  }

  private fun spawnNeededCard(cab: MutableCabinet, preferredX: Float) {
    val suits = activeSuits()
    val onDeck = cab.cards.map { it.suit }.toSet()
    val missing = suits.filter { it !in cab.cardsCollected && it !in onDeck }
    val suit = missing.firstOrNull() ?: suits.filter { it !in onDeck }.randomOrNull(rng) ?: suits.random(rng)
    cab.cards.add(
      MutableCard(
        id = nextEntityId++,
        x = preferredX.coerceIn(0.18f, 0.82f),
        y = (shelfY + 0.05f).coerceIn(0.32f, 0.48f),
        angleDeg = (rng.nextFloat() - 0.5f) * 18f,
        suit = suit,
      ),
    )
  }

  fun step(dt: Float, events: MutableList<PusherSoundEvent>): Boolean {
    if (matchOver) return true

    remainingSec = (remainingSec - dt).coerceAtLeast(0f)

    // Synchronized reciprocating mechanical pusher shelf & sweeping bonus gate
    prevShelfY = shelfY
    shelfPhase += dt * 2.15f
    shelfY = (SHELF_BACK_Y + SHELF_FRONT_Y) * 0.5f + sin(shelfPhase) * ((SHELF_FRONT_Y - SHELF_BACK_Y) * 0.5f)
    val shelfVelY = (shelfY - prevShelfY) / dt

    bonusGatePhase += dt * 1.35f
    bonusGateX = 0.50f + sin(bonusGatePhase) * 0.30f

    // CPU Rival dropper in 1P mode
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && remainingSec > 0.1f) {
      stepCpuDropper(dt, events)
    }

    // Step physics on both cabinets
    stepCabinet(p1, isP1 = true, dt = dt, shelfVelY = shelfVelY, events = events)
    stepCabinet(p2, isP1 = false, dt = dt, shelfVelY = shelfVelY, events = events)

    // Check immediate win conditions (Card Sets / Tower Topple) or Timer expiry
    checkMatchEnd()

    snapshot = buildSnapshot()
    return matchOver
  }

  private fun stepCpuDropper(dt: Float, events: MutableList<PusherSoundEvent>) {
    cpuDropTimer -= dt
    if (cpuDropTimer > 0f || p2.dropCooldown > 0f) return
    if (p2.coinReserve <= 0 && p2.megaCharge < 5) return

    val lvl = settings.cpuDifficulty.level // 1..10
    val useMega = p2.megaCharge >= 5

    // Pick high-value column to push: missing cards (Card Sets), towers (Tower Topple), or bonus tokens / gate
    val targetX =
      when {
        settings.variant == CoinPusherVariant.CARD_SETS && p2.cards.isNotEmpty() -> {
          val bestCard =
            p2.cards.firstOrNull { it.suit !in p2.cardsCollected } ?: p2.cards.maxByOrNull { it.y }
          bestCard?.x ?: bonusGateX
        }
        settings.variant == CoinPusherVariant.TOWER_TOPPLE && p2.towers.isNotEmpty() -> {
          p2.towers.maxByOrNull { it.y }?.x ?: bonusGateX
        }
        rng.nextFloat() < (0.28f + lvl * 0.045f) -> bonusGateX
        p2.towers.isNotEmpty() && rng.nextFloat() < 0.55f -> p2.towers.maxByOrNull { it.y }?.x ?: 0.50f
        p2.cards.isNotEmpty() && rng.nextFloat() < 0.55f -> p2.cards.maxByOrNull { it.y }?.x ?: 0.50f
        else -> 0.22f + rng.nextFloat() * 0.56f
      }

    val jitter = (0.14f - lvl * 0.011f).coerceIn(0.02f, 0.13f)
    val dropX = (targetX + (rng.nextFloat() * 2f - 1f) * jitter).coerceIn(0.12f, 0.88f)
    dropCoin(isP1 = false, normX = dropX, useMega = useMega, events = events)

    val pace = (0.98f - lvl * 0.068f).coerceIn(0.28f, 0.95f)
    cpuDropTimer = pace + rng.nextFloat() * 0.22f
  }

  private fun stepCabinet(
    cab: MutableCabinet,
    isP1: Boolean,
    dt: Float,
    shelfVelY: Float,
    events: MutableList<PusherSoundEvent>,
  ) {
    if (cab.dropCooldown > 0f) cab.dropCooldown = (cab.dropCooldown - dt).coerceAtLeast(0f)
    if (cab.guardWallsSec > 0f) cab.guardWallsSec = (cab.guardWallsSec - dt).coerceAtLeast(0f)
    if (cab.showerBannerSec > 0f) cab.showerBannerSec = (cab.showerBannerSec - dt).coerceAtLeast(0f)

    // Gentle reserve recharge so players never get permanently stuck at 0 coins
    if (cab.coinReserve < 20) {
      cab.rechargeTimer += dt
      if (cab.rechargeTimer >= 1.8f) {
        cab.rechargeTimer = 0f
        cab.coinReserve++
      }
    } else {
      cab.rechargeTimer = 0f
    }

    // Coin shower rain spawner
    if (cab.showerQueue > 0) {
      cab.showerTick -= dt
      if (cab.showerTick <= 0f) {
        cab.showerTick = 0.13f
        cab.showerQueue--
        val sx = 0.16f + rng.nextFloat() * 0.68f
        val sKind = if (rng.nextFloat() < 0.25f) PusherTokenKind.GOLD_2X else PusherTokenKind.STANDARD
        spawnCoinAtChute(cab, sx, sKind)
        events.add(PusherSoundEvent.COIN_DROP)
      }
    }

    // Periodic fresh Coin Tower & Foil Card spawns to keep the deck packed with exciting targets!
    cab.nextTowerSpawnSec -= dt
    if (cab.nextTowerSpawnSec <= 0f) {
      cab.nextTowerSpawnSec = if (settings.variant == CoinPusherVariant.TOWER_TOPPLE) 7.5f else 15f
      val maxTowers = if (settings.variant == CoinPusherVariant.TOWER_TOPPLE) 4 else 2
      if (cab.towers.size < maxTowers) {
        val tx = 0.20f + rng.nextFloat() * 0.60f
        val h = if (settings.variant == CoinPusherVariant.TOWER_TOPPLE) 6 + rng.nextInt(3) else 4 + rng.nextInt(4)
        cab.towers.add(MutableTower(nextEntityId++, tx, shelfY + 0.04f, stackHeight = h))
      }
    }

    cab.nextCardSpawnSec -= dt
    if (cab.nextCardSpawnSec <= 0f) {
      cab.nextCardSpawnSec = if (settings.variant == CoinPusherVariant.CARD_SETS) 5.5f else 13f
      val maxCards = if (settings.variant == CoinPusherVariant.CARD_SETS) 4 else 2
      if (cab.cards.size < maxCards) {
        spawnNeededCard(cab, 0.20f + rng.nextFloat() * 0.60f)
      }
    }

    // 1. Integrate velocities, friction & pusher shelf interaction
    val friction = (1f - dt * 7.5f).coerceIn(0.65f, 0.96f)
    for (c in cab.coins) {
      if (c.dropProgress < 1f) {
        c.dropProgress = (c.dropProgress + dt * 4.8f).coerceAtMost(1f)
      }
      if (c.y <= shelfY + c.radius * 0.35f) {
        c.onShelf = true
        // Rides on the moving upper shelf until shoved past shelfY
        if (shelfVelY > 0f) {
          c.y += shelfVelY * dt * 0.92f
        } else {
          // Back wall prevents coins from being dragged behind SHELF_BACK_Y
          c.y = max(c.y, SHELF_BACK_Y - 0.02f)
        }
      } else {
        c.onShelf = false
        // Pusher front lip pushes coins directly in front of shelfY!
        if (shelfVelY > 0f && c.y - c.radius < shelfY) {
          c.y = shelfY + c.radius
          c.vy = max(c.vy, shelfVelY * 0.85f)
        }
      }

      c.x += c.vx * dt
      c.y += c.vy * dt
      c.vx *= friction
      c.vy *= friction

      // Keep inside side walls (unless in side loss gutters when guards are down)
      val inGutterZone = c.y > SIDE_GUTTER_START_Y && cab.guardWallsSec <= 0f
      if (!inGutterZone) {
        if (c.x < 0.07f + c.radius) { c.x = 0.07f + c.radius; c.vx = abs(c.vx) * 0.35f }
        if (c.x > 0.93f - c.radius) { c.x = 0.93f - c.radius; c.vx = -abs(c.vx) * 0.35f }
      }
      if (c.y < 0.16f) c.y = 0.16f
    }

    for (t in cab.towers) {
      if (shelfVelY > 0f && t.y - t.radius < shelfY) {
        t.y = shelfY + t.radius
        t.vy = max(t.vy, shelfVelY * 0.65f)
      }
      t.x += t.vx * dt
      t.y += t.vy * dt
      t.vx *= friction
      t.vy *= friction
      if (t.x < 0.12f) { t.x = 0.12f; t.vx = abs(t.vx) * 0.3f }
      if (t.x > 0.88f) { t.x = 0.88f; t.vx = -abs(t.vx) * 0.3f }
      // Tower wobbles more nervously as it nears the front edge!
      val edgeDanger = ((t.y - 0.72f) / (FRONT_EDGE_Y - 0.72f)).coerceIn(0f, 1f)
      t.tiltDeg = sin(shelfPhase * 3.5f + t.id) * (2.5f + edgeDanger * 16f)
    }

    for (card in cab.cards) {
      if (shelfVelY > 0f && card.y - CARD_RADIUS < shelfY) {
        card.y = shelfY + CARD_RADIUS
        card.vy = max(card.vy, shelfVelY * 0.75f)
      }
      card.x += card.vx * dt
      card.y += card.vy * dt
      card.vx *= friction
      card.vy *= friction
      if (card.x < 0.13f) { card.x = 0.13f; card.vx = abs(card.vx) * 0.3f }
      if (card.x > 0.87f) { card.x = 0.87f; card.vx = -abs(card.vx) * 0.3f }
    }

    // 2. Iterative 2D Disc-Collision Cascade (3 passes for crisp chain-reaction shoving!)
    repeat(3) {
      resolveCoinCollisions(cab)
      resolveTowerAndCardPushes(cab)
    }

    // 3. Collect items pushed over Front Prize Edge (y >= FRONT_EDGE_Y) or lost to Side Gutters.
    // Defer collection callbacks until after iteration completes so spawning bonus tokens
    // into cab.coins / cab.towers / cab.cards never triggers ConcurrentModificationException.
    val collectedCoins = ArrayList<MutableCoin>(4)
    val cIter = cab.coins.iterator()
    while (cIter.hasNext()) {
      val c = cIter.next()
      val inSideGutter = cab.guardWallsSec <= 0f && c.y > SIDE_GUTTER_START_Y && (c.x < 0.045f || c.x > 0.955f)
      if (inSideGutter) {
        cIter.remove()
        continue
      }
      if (c.y >= FRONT_EDGE_Y) {
        cIter.remove()
        collectedCoins.add(c)
      }
    }
    for (c in collectedCoins) {
      onCoinCollected(cab, c, events)
    }

    val toppledTowers = ArrayList<MutableTower>(2)
    val tIter = cab.towers.iterator()
    while (tIter.hasNext()) {
      val t = tIter.next()
      if (t.y >= FRONT_EDGE_Y - 0.01f) {
        tIter.remove()
        toppledTowers.add(t)
      }
    }
    for (t in toppledTowers) {
      onTowerToppled(cab, t, events)
    }

    val collectedCards = ArrayList<MutableCard>(2)
    val cardIter = cab.cards.iterator()
    while (cardIter.hasNext()) {
      val card = cardIter.next()
      if (card.y >= FRONT_EDGE_Y - 0.01f) {
        cardIter.remove()
        collectedCards.add(card)
      }
    }
    for (card in collectedCards) {
      onCardCollected(cab, card, events)
    }

    // 4. Update popups & sparks
    val pIter = cab.popups.iterator()
    while (pIter.hasNext()) {
      val p = pIter.next()
      p.y -= dt * 0.14f
      p.life -= dt * 1.05f
      if (p.life <= 0f) pIter.remove()
    }
    val sIter = cab.sparks.iterator()
    while (sIter.hasNext()) {
      val s = sIter.next()
      s.x += s.vx * dt
      s.y += s.vy * dt
      s.vy += 1.2f * dt
      s.life -= dt * 1.8f
      if (s.life <= 0f) sIter.remove()
    }
  }

  private fun resolveCoinCollisions(cab: MutableCabinet) {
    val list = cab.coins
    val n = list.size
    for (i in 0 until n) {
      val a = list[i]
      for (j in i + 1 until n) {
        val b = list[j]
        val dx = b.x - a.x
        val dy = b.y - a.y
        val minDist = (a.radius + b.radius) * 0.94f
        val distSq = dx * dx + dy * dy
        if (distSq < minDist * minDist && distSq > 1e-7f) {
          val dist = hypot(dx, dy)
          val overlap = minDist - dist
          val nx = dx / dist
          val ny = dy / dist
          val totalMass = a.mass + b.mass
          val aShare = b.mass / totalMass
          val bShare = a.mass / totalMass

          a.x -= nx * overlap * aShare
          a.y -= ny * overlap * aShare
          b.x += nx * overlap * bShare
          b.y += ny * overlap * bShare

          // Forward push impulse bias so piles cascade briskly toward the front prize ledge!
          if (ny > 0.15f) {
            b.vy = max(b.vy, a.vy * 0.72f + 0.04f)
          } else if (ny < -0.15f) {
            a.vy = max(a.vy, b.vy * 0.72f + 0.04f)
          }
        }
      }
    }
  }

  private fun resolveTowerAndCardPushes(cab: MutableCabinet) {
    // Coins push Towers
    for (t in cab.towers) {
      for (c in cab.coins) {
        val dx = t.x - c.x
        val dy = t.y - c.y
        val minDist = (t.radius + c.radius) * 0.96f
        val distSq = dx * dx + dy * dy
        if (distSq < minDist * minDist && distSq > 1e-7f) {
          val dist = hypot(dx, dy)
          val overlap = minDist - dist
          val nx = dx / dist
          val ny = dy / dist
          val tShare = c.mass / (t.mass + c.mass)
          val cShare = t.mass / (t.mass + c.mass)
          t.x += nx * overlap * tShare
          t.y += ny * overlap * tShare
          c.x -= nx * overlap * cShare
          c.y -= ny * overlap * cShare
          if (ny > 0f) t.vy = max(t.vy, 0.05f * c.mass)
        }
      }
    }

    // Coins push Foil Prize Cards
    for (card in cab.cards) {
      for (c in cab.coins) {
        val dx = card.x - c.x
        val dy = card.y - c.y
        val minDist = (CARD_RADIUS + c.radius) * 0.92f
        val distSq = dx * dx + dy * dy
        if (distSq < minDist * minDist && distSq > 1e-7f) {
          val dist = hypot(dx, dy)
          val overlap = minDist - dist
          val nx = dx / dist
          val ny = dy / dist
          card.x += nx * overlap * 0.55f
          card.y += ny * overlap * 0.55f
          c.x -= nx * overlap * 0.45f
          c.y -= ny * overlap * 0.45f
          card.angleDeg = (card.angleDeg + nx * 1.4f).coerceIn(-28f, 28f)
          if (ny > 0f) card.vy = max(card.vy, 0.06f * c.mass)
        }
      }
    }
  }

  private fun onCoinCollected(
    cab: MutableCabinet,
    c: MutableCoin,
    events: MutableList<PusherSoundEvent>,
  ) {
    when (c.kind) {
      PusherTokenKind.STANDARD -> {
        cab.score += 10
        cab.coinReserve += 1
        spawnSparks(cab, c.x, FRONT_EDGE_Y - 0.02f, 0xFFFACC15, 4)
        events.add(PusherSoundEvent.COIN_COLLECT)
      }
      PusherTokenKind.GOLD_2X -> {
        cab.score += 30
        cab.coinReserve += 2
        spawnPopup(cab, c.x, FRONT_EDGE_Y - 0.05f, "2× GOLD +30!", true)
        spawnSparks(cab, c.x, FRONT_EDGE_Y - 0.02f, 0xFFFDE047, 9)
        events.add(PusherSoundEvent.BONUS_COLLECT)
      }
      PusherTokenKind.MEGA_COIN -> {
        cab.score += 60
        cab.coinReserve += 3
        spawnPopup(cab, c.x, FRONT_EDGE_Y - 0.06f, "MEGA COIN +60!", true)
        spawnSparks(cab, c.x, FRONT_EDGE_Y - 0.02f, 0xFF38BDF8, 12)
        events.add(PusherSoundEvent.BONUS_COLLECT)
      }
      PusherTokenKind.BUMPER_WALL -> {
        cab.score += 25
        cab.guardWallsSec = max(cab.guardWallsSec, 10f)
        spawnPopup(cab, c.x, FRONT_EDGE_Y - 0.06f, "GUARD RAILS 10s!", true)
        spawnSparks(cab, c.x, FRONT_EDGE_Y - 0.02f, 0xFF22D3EE, 10)
        events.add(PusherSoundEvent.GUARD_WALLS_UP)
      }
      PusherTokenKind.COIN_SHOWER -> {
        cab.score += 40
        cab.showerQueue += 8
        cab.showerBannerSec = 3.0f
        spawnPopup(cab, c.x, FRONT_EDGE_Y - 0.06f, "COIN SHOWER!", true)
        spawnSparks(cab, c.x, FRONT_EDGE_Y - 0.02f, 0xFFE879F9, 12)
        events.add(PusherSoundEvent.COIN_SHOWER)
      }
    }
    // Periodically spawn special bonus tokens onto the back shelf so the machine stays lively!
    if (rng.nextFloat() < 0.09f) {
      val bonusKind =
        when (rng.nextInt(3)) {
          0 -> PusherTokenKind.BUMPER_WALL
          1 -> PusherTokenKind.COIN_SHOWER
          else -> PusherTokenKind.GOLD_2X
        }
      spawnCoinAtChute(cab, 0.22f + rng.nextFloat() * 0.56f, bonusKind)
    }
  }

  private fun onTowerToppled(
    cab: MutableCabinet,
    t: MutableTower,
    events: MutableList<PusherSoundEvent>,
  ) {
    cab.towersToppled++
    val pts = t.stackHeight * 25
    val coinsBack = t.stackHeight
    cab.score += pts
    cab.coinReserve += coinsBack
    spawnPopup(cab, t.x, FRONT_EDGE_Y - 0.08f, "TOWER ×${t.stackHeight}! +$pts", true)
    spawnSparks(cab, t.x, FRONT_EDGE_Y - 0.03f, 0xFFFACC15, 16)
    events.add(PusherSoundEvent.TOWER_TOPPLE)
  }

  private fun onCardCollected(
    cab: MutableCabinet,
    card: MutableCard,
    events: MutableList<PusherSoundEvent>,
  ) {
    val isNew = cab.cardsCollected.add(card.suit)
    val pts = if (isNew) 120 else 60
    cab.score += pts
    cab.coinReserve += 3
    val neededSuits = activeSuits()
    val setComplete = neededSuits.all { it in cab.cardsCollected }
    if (setComplete) {
      cab.completedSets++
      cab.score += 300
      spawnPopup(cab, card.x, FRONT_EDGE_Y - 0.08f, "FULL SET! +300", true)
      if (settings.variant != CoinPusherVariant.CARD_SETS) {
        cab.cardsCollected.clear()
      }
    } else {
      val tag = if (isNew) "${card.suit.label.uppercase()} CARD!" else "${card.suit.label} +$pts"
      spawnPopup(cab, card.x, FRONT_EDGE_Y - 0.07f, tag, true)
    }
    spawnSparks(cab, card.x, FRONT_EDGE_Y - 0.03f, card.suit.colorHex, 14)
    events.add(PusherSoundEvent.CARD_COLLECT)
  }

  private fun checkMatchEnd() {
    val neededSuits = activeSuits()

    // Instant victory in CARD_SETS mode when a player completes their full set!
    if (settings.variant == CoinPusherVariant.CARD_SETS) {
      val p1Full = neededSuits.all { it in p1.cardsCollected }
      val p2Full = neededSuits.all { it in p2.cardsCollected }
      if (p1Full || p2Full) {
        matchOver = true
        when {
          p1Full && !p2Full -> {
            winnerIsP1 = true
            winReason = "Completed the ${neededSuits.size}-Card Set first!"
          }
          p2Full && !p1Full -> {
            winnerIsP1 = false
            winReason = "Completed the ${neededSuits.size}-Card Set first!"
          }
          else -> resolveByScore("Both completed the Card Set!")
        }
        return
      }
    }

    // Instant victory in TOWER_TOPPLE mode when a player topples 5 Coin Towers!
    if (settings.variant == CoinPusherVariant.TOWER_TOPPLE) {
      val p1Done = p1.towersToppled >= TOWER_TOPPLE_GOAL
      val p2Done = p2.towersToppled >= TOWER_TOPPLE_GOAL
      if (p1Done || p2Done) {
        matchOver = true
        when {
          p1Done && !p2Done -> {
            winnerIsP1 = true
            winReason = "Toppled $TOWER_TOPPLE_GOAL Coin Towers first!"
          }
          p2Done && !p1Done -> {
            winnerIsP1 = false
            winReason = "Toppled $TOWER_TOPPLE_GOAL Coin Towers first!"
          }
          else -> resolveByScore("Both toppled $TOWER_TOPPLE_GOAL Towers!")
        }
        return
      }
    }

    // Time expired
    if (remainingSec <= 0f) {
      matchOver = true
      if (settings.variant == CoinPusherVariant.CARD_SETS && p1.cardsCollected.size != p2.cardsCollected.size) {
        winnerIsP1 = p1.cardsCollected.size > p2.cardsCollected.size
        winReason = "Collected more Prize Cards (${max(p1.cardsCollected.size, p2.cardsCollected.size)}/${neededSuits.size})!"
      } else if (settings.variant == CoinPusherVariant.TOWER_TOPPLE && p1.towersToppled != p2.towersToppled) {
        winnerIsP1 = p1.towersToppled > p2.towersToppled
        winReason = "Toppled more Coin Towers (${max(p1.towersToppled, p2.towersToppled)})!"
      } else {
        resolveByScore("Final Arcade Score")
      }
    }
  }

  private fun resolveByScore(reason: String) {
    when {
      p1.score > p2.score -> {
        winnerIsP1 = true
        isTie = false
        winReason = reason
      }
      p2.score > p1.score -> {
        winnerIsP1 = false
        isTie = false
        winReason = reason
      }
      else -> {
        winnerIsP1 = null
        isTie = true
        winReason = "Dead-even arcade tie!"
      }
    }
  }

  private fun spawnPopup(cab: MutableCabinet, x: Float, y: Float, text: String, isGold: Boolean) {
    cab.popups.add(MutablePopup(nextEntityId++, x.coerceIn(0.20f, 0.80f), y, text, isGold))
  }

  private fun spawnSparks(cab: MutableCabinet, x: Float, y: Float, colorHex: Long, count: Int) {
    repeat(count) {
      val ang = rng.nextFloat() * (2f * PI.toFloat())
      val spd = 0.18f + rng.nextFloat() * 0.36f
      cab.sparks.add(MutableSpark(x, y, cos(ang) * spd, sin(ang) * spd - 0.16f, 0.7f + rng.nextFloat() * 0.3f, colorHex))
    }
  }

  private fun buildCabinetSnapshot(cab: MutableCabinet): CoinPusherCabinetState =
    CoinPusherCabinetState(
      score = cab.score,
      coinReserve = cab.coinReserve,
      towersToppled = cab.towersToppled,
      cardsCollected = cab.cardsCollected.toSet(),
      completedSets = cab.completedSets,
      shelfY = shelfY,
      bonusGateX = bonusGateX,
      guardWallsSec = cab.guardWallsSec,
      megaCharge = cab.megaCharge,
      megaReady = cab.megaCharge >= 5,
      showerBannerSec = cab.showerBannerSec,
      lastDropX = cab.lastDropX,
      dropCooldownFrac = (cab.dropCooldown / DROP_COOLDOWN_SEC).coerceIn(0f, 1f),
      coins = cab.coins.map { PusherCoinState(it.id, it.x, it.y, it.radius, it.kind, it.onShelf, it.dropProgress) },
      towers = cab.towers.map { PusherTowerState(it.id, it.x, it.y, it.radius, it.stackHeight, it.tiltDeg) },
      cards = cab.cards.map { PusherCardState(it.id, it.x, it.y, it.angleDeg, it.suit) },
      popups = cab.popups.map { PusherPopup(it.id, it.x, it.y, it.text, it.isGold, it.life.coerceIn(0f, 1f)) },
      sparks = cab.sparks.map { PusherSpark(it.x, it.y, it.vx, it.vy, it.life.coerceIn(0f, 1f), it.colorHex) },
    )

  private fun buildSnapshot(): CoinPusherSnapshot =
    CoinPusherSnapshot(
      p1 = buildCabinetSnapshot(p1),
      p2 = buildCabinetSnapshot(p2),
      activeSetSuits = activeSuits(),
      towerWinTarget = TOWER_TOPPLE_GOAL,
      remainingSec = remainingSec,
      totalSec = totalSec,
      winnerIsP1 = winnerIsP1,
      isTie = isTie,
      winReason = winReason,
    )
}
