package com.example.bistro

import com.example.model.BistroSettings
import com.example.model.BistroVariant
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import kotlin.math.max
import kotlin.random.Random

enum class BistroSoundEvent {
  CHOP_SLICE,
  GRILL_SIZZLE,
  SERVE_BELL,
  TICKET_EXPIRE,
}

enum class KitchenItem(val label: String, val shortTag: String, val chipLabel: String) {
  BUN("Bun", "BUN", "Bun"),
  RAW_PATTY("Raw Patty", "RAW", "Raw"),
  COOKED_PATTY("Patty", "PAT", "Patty"),
  CHEESE("Cheese", "CHZ", "Cheese"),
  LETTUCE("Lettuce", "LET", "Lettuce"),
  CHOPPED_LETTUCE("Chopped Lettuce", "CH-LET", "Lettuce"),
  TOMATO("Tomato", "TOM", "Tomato"),
  CHOPPED_TOMATO("Chopped Tomato", "CH-TOM", "Tomato"),
}

enum class BistroRecipe(
  val title: String,
  val basePoints: Int,
  val ingredients: List<KitchenItem>,
) {
  CLASSIC_BURGER(
    "Classic Burger",
    100,
    listOf(KitchenItem.BUN, KitchenItem.COOKED_PATTY, KitchenItem.CHOPPED_LETTUCE),
  ),
  CHEESE_DELUXE(
    "Double Melt",
    130,
    listOf(KitchenItem.BUN, KitchenItem.COOKED_PATTY, KitchenItem.CHEESE, KitchenItem.CHOPPED_TOMATO),
  ),
  TOMATO_BURGER(
    "Bistro Burger",
    110,
    listOf(KitchenItem.BUN, KitchenItem.COOKED_PATTY, KitchenItem.CHOPPED_TOMATO),
  ),
  MELT_WICH(
    "Garden Melt",
    95,
    listOf(KitchenItem.BUN, KitchenItem.CHEESE, KitchenItem.CHOPPED_LETTUCE),
  ),
}

data class OrderTicketSnapshot(
  val id: Int,
  val recipe: BistroRecipe,
  val timeLeftSec: Float,
  val maxTimeSec: Float,
)

data class StationTimerSnapshot(
  val activeItem: KitchenItem?,
  val progress: Float, // 0..1
  val ready: Boolean,
)

data class BistroSnapshot(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: BistroVariant = BistroVariant.DINNER_RUSH,
  val score: Int = 0,
  val ordersServed: Int = 0,
  val targetOrders: Int = 8,
  val missedTickets: Int = 0,
  val streak: Int = 0,
  val timeLeftSec: Float = 90f,
  val p1Held: KitchenItem? = null,
  val p2Held: KitchenItem? = null,
  val passSlots: List<KitchenItem?> = listOf(null, null),
  val plateItems: List<KitchenItem> = emptyList(),
  val matchingOrderId: Int? = null,
  val grill: StationTimerSnapshot = StationTimerSnapshot(null, 0f, false),
  val chopBoard: StationTimerSnapshot = StationTimerSnapshot(null, 0f, false),
  val orders: List<OrderTicketSnapshot> = emptyList(),
  val sousChefStatus: String = "Ready at Grill & Pantry",
  val statusBanner: String = "PREP TOGETHER & PLATE ORDERS!",
  val shiftCleared: Boolean? = null,
)

private class MutableTicket(
  val id: Int,
  val recipe: BistroRecipe,
  var timeLeftSec: Float,
  val maxTimeSec: Float,
)

class BistroEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    private const val GRILL_COOK_SEC = 2.0f
    private const val CHOP_SEC = 0.85f
    private const val MAX_ORDERS = 3
    private const val MAX_MISSED_IN_SHIFT = 3
  }

  private var settings = BistroSettings()
  private var rng = Random(1L)

  private var score = 0
  private var ordersServed = 0
  private var missedTickets = 0
  private var streak = 0
  private var timeLeftSec = 90f

  private var p1Held: KitchenItem? = null
  private var p2Held: KitchenItem? = null
  private val passSlots = arrayOf<KitchenItem?>(null, null)
  private val plateItems = ArrayList<KitchenItem>(5)

  private var grillCooking = false
  private var grillProgress = 0f
  private var grillReady = false

  private var chopItem: KitchenItem? = null
  private var chopProgress = 0f
  private var chopReady = false

  private val orders = ArrayList<MutableTicket>(4)
  private var nextOrderId = 1
  private var orderSpawnTimer = 2.2f
  private var cpuActionTimer = 0.7f
  private var sousChefStatus = "Ready at Grill & Pantry"
  private var statusBanner = "TEAM UP TO FULFILL ORDERS!"
  private var shiftCleared: Boolean? = null

  var snapshot: BistroSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(BistroSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: BistroSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    score = 0
    ordersServed = 0
    missedTickets = 0
    streak = 0
    timeLeftSec = newSettings.shiftTimeSec.toFloat()
    p1Held = null
    p2Held = null
    passSlots[0] = null
    passSlots[1] = null
    plateItems.clear()
    grillCooking = false
    grillProgress = 0f
    grillReady = false
    chopItem = null
    chopProgress = 0f
    chopReady = false
    orders.clear()
    nextOrderId = 1
    orderSpawnTimer = 2.8f
    cpuActionTimer = computeCpuDelay()
    sousChefStatus = "Ready to help!"
    shiftCleared = null

    spawnOrderTicket()
    spawnOrderTicket()
    statusBanner =
      if (newSettings.variant == BistroVariant.DINNER_RUSH) {
        "TAP INGREDIENTS, ADD TO PLATE & SERVE!"
      } else {
        "SERVE ${newSettings.targetOrders} ORDERS TOGETHER!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: BistroSettings) {
    val resetNeeded =
      newSettings.variant != settings.variant ||
        newSettings.shiftTimeSec != settings.shiftTimeSec ||
        newSettings.targetOrders != settings.targetOrders
    settings = newSettings
    if (resetNeeded && shiftCleared == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  private fun spawnOrderTicket() {
    if (orders.size >= MAX_ORDERS) return
    val rec = BistroRecipe.entries[rng.nextInt(BistroRecipe.entries.size)]
    val life = 24f + rec.ingredients.size * 3.5f
    orders.add(MutableTicket(nextOrderId++, rec, life, life))
  }

  // --- P2 Side Actions (Grill, Bun, Cheese) ---
  fun p2GrabItem(item: KitchenItem, outEvents: MutableList<BistroSoundEvent>) {
    if (shiftCleared != null) return
    p2Held = item
    snapshot = buildSnapshot()
  }

  fun p2InteractGrill(outEvents: MutableList<BistroSoundEvent>) {
    if (shiftCleared != null) return
    when {
      grillReady -> {
        p2Held = KitchenItem.COOKED_PATTY
        grillCooking = false
        grillProgress = 0f
        grillReady = false
      }
      !grillCooking -> {
        grillCooking = true
        grillProgress = 0f
        grillReady = false
        outEvents.add(BistroSoundEvent.GRILL_SIZZLE)
      }
    }
    snapshot = buildSnapshot()
  }

  // --- P1 Solo-Helper Actions (used in 1P mode so P1 can work any station directly) ---
  fun p1GrabItem(item: KitchenItem) {
    if (shiftCleared != null || settings.gameMode != GameMode.ONE_PLAYER_CPU) return
    p1Held = item
    snapshot = buildSnapshot()
  }

  fun p1InteractGrill(outEvents: MutableList<BistroSoundEvent>) {
    if (shiftCleared != null || settings.gameMode != GameMode.ONE_PLAYER_CPU) return
    when {
      grillReady -> {
        p1Held = KitchenItem.COOKED_PATTY
        grillCooking = false
        grillProgress = 0f
        grillReady = false
      }
      !grillCooking -> {
        grillCooking = true
        grillProgress = 0f
        grillReady = false
        outEvents.add(BistroSoundEvent.GRILL_SIZZLE)
      }
    }
    snapshot = buildSnapshot()
  }

  // --- P1 Side Actions (Chop Lettuce, Chop Tomato) ---
  fun p1InteractChop(rawItem: KitchenItem, outEvents: MutableList<BistroSoundEvent>) {
    if (shiftCleared != null) return
    val cookedOut = if (rawItem == KitchenItem.LETTUCE) KitchenItem.CHOPPED_LETTUCE else KitchenItem.CHOPPED_TOMATO
    when {
      chopReady && chopItem == rawItem -> {
        p1Held = cookedOut
        chopItem = null
        chopProgress = 0f
        chopReady = false
      }
      chopItem == null -> {
        chopItem = rawItem
        chopProgress = 0f
        chopReady = false
        outEvents.add(BistroSoundEvent.CHOP_SLICE)
      }
      chopReady -> {
        // Grab whichever finished item is sitting on board
        val finished = if (chopItem == KitchenItem.LETTUCE) KitchenItem.CHOPPED_LETTUCE else KitchenItem.CHOPPED_TOMATO
        p1Held = finished
        chopItem = rawItem
        chopProgress = 0f
        chopReady = false
        outEvents.add(BistroSoundEvent.CHOP_SLICE)
      }
    }
    snapshot = buildSnapshot()
  }

  // --- Shared Actions: Pass Counter, Plating, Serving, Clearing ---
  fun interactPassSlot(isP1: Boolean, slotIndex: Int) {
    if (shiftCleared != null || slotIndex !in 0..1) return
    val held = if (isP1) p1Held else p2Held
    val slot = passSlots[slotIndex]
    if (held != null && slot == null) {
      passSlots[slotIndex] = held
      if (isP1) p1Held = null else p2Held = null
    } else if (held == null && slot != null) {
      if (isP1) p1Held = slot else p2Held = slot
      passSlots[slotIndex] = null
    } else if (held != null && slot != null) {
      passSlots[slotIndex] = held
      if (isP1) p1Held = slot else p2Held = slot
    }
    snapshot = buildSnapshot()
  }

  fun addToPlate(isP1: Boolean) {
    if (shiftCleared != null) return
    val held = (if (isP1) p1Held else p2Held) ?: return
    if (plateItems.size < 5 && !plateItems.contains(held)) {
      plateItems.add(held)
      if (isP1) p1Held = null else p2Held = null
    }
    snapshot = buildSnapshot()
  }

  fun clearHeldOrPlate(isP1: Boolean) {
    if (shiftCleared != null) return
    val held = if (isP1) p1Held else p2Held
    if (held != null) {
      if (isP1) p1Held = null else p2Held = null
    } else {
      plateItems.clear()
    }
    snapshot = buildSnapshot()
  }

  fun clearHeldOnly(isP1: Boolean) {
    if (shiftCleared != null) return
    if (isP1) p1Held = null else p2Held = null
    snapshot = buildSnapshot()
  }

  fun clearPlateOnly() {
    if (shiftCleared != null) return
    plateItems.clear()
    snapshot = buildSnapshot()
  }

  fun servePlate(outEvents: MutableList<BistroSoundEvent>): Boolean {
    if (shiftCleared != null) return false
    val match = findMatchingTicket() ?: return false
    orders.remove(match)
    plateItems.clear()
    ordersServed++
    streak++
    val tip = (streak.coerceAtMost(5) - 1) * 15
    val pts = match.recipe.basePoints + tip
    score += pts
    statusBanner = "SERVED ${match.recipe.title.uppercase()} (+$pts)!"
    outEvents.add(BistroSoundEvent.SERVE_BELL)

    if (settings.variant == BistroVariant.ORDER_SHIFT && ordersServed >= settings.targetOrders) {
      shiftCleared = true
      statusBanner = "SHIFT COMPLETE! ALL ${settings.targetOrders} ORDERS SERVED!"
    } else if (orders.isEmpty()) {
      spawnOrderTicket()
    }
    snapshot = buildSnapshot()
    return true
  }

  private fun findMatchingTicket(): MutableTicket? {
    val plateSet = plateItems.toSet()
    return orders.firstOrNull { t ->
      t.recipe.ingredients.size == plateItems.size && t.recipe.ingredients.toSet() == plateSet
    }
  }

  fun step(dt: Float, outEvents: MutableList<BistroSoundEvent>): Boolean {
    if (shiftCleared != null) return true

    if (grillCooking && !grillReady) {
      grillProgress = (grillProgress + dt / GRILL_COOK_SEC).coerceAtMost(1f)
      if (grillProgress >= 1f) {
        grillReady = true
        outEvents.add(BistroSoundEvent.GRILL_SIZZLE)
      }
    }

    if (chopItem != null && !chopReady) {
      chopProgress = (chopProgress + dt / CHOP_SEC).coerceAtMost(1f)
      if (chopProgress >= 1f) {
        chopReady = true
        outEvents.add(BistroSoundEvent.CHOP_SLICE)
      }
    }

    val tIter = orders.iterator()
    while (tIter.hasNext()) {
      val t = tIter.next()
      t.timeLeftSec -= dt
      if (t.timeLeftSec <= 0f) {
        tIter.remove()
        missedTickets++
        streak = 0
        outEvents.add(BistroSoundEvent.TICKET_EXPIRE)
        statusBanner = "ORDER EXPIRED! HURRY TEAM!"
        if (settings.variant == BistroVariant.ORDER_SHIFT && missedTickets >= MAX_MISSED_IN_SHIFT) {
          shiftCleared = false
          statusBanner = "TOO MANY MISSED ORDERS ($ordersServed/${settings.targetOrders})!"
          snapshot = buildSnapshot()
          return true
        }
      }
    }

    orderSpawnTimer -= dt
    if (orderSpawnTimer <= 0f || orders.isEmpty()) {
      orderSpawnTimer = 5.5f
      spawnOrderTicket()
    }

    if (settings.variant == BistroVariant.DINNER_RUSH) {
      timeLeftSec = max(0f, timeLeftSec - dt)
      if (timeLeftSec <= 0f) {
        shiftCleared = score >= 300
        statusBanner = "DINNER RUSH FINISHED — $ordersServed ORDERS ($score PTS)!"
        snapshot = buildSnapshot()
        return true
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuActionTimer -= dt
      if (cpuActionTimer <= 0f) {
        cpuActionTimer = computeCpuDelay()
        stepSousChefCpu(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return shiftCleared != null
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 1.15f
      CpuDifficulty.CHALLENGER -> 0.72f
      CpuDifficulty.ACE -> 0.42f
    }

  private fun stepSousChefCpu(outEvents: MutableList<BistroSoundEvent>) {
    val active = orders.firstOrNull() ?: return
    val p2StationItems = setOf(KitchenItem.BUN, KitchenItem.COOKED_PATTY, KitchenItem.CHEESE)
    val neededForPlate = active.recipe.ingredients.filter { it in p2StationItems && !plateItems.contains(it) }

    // If holding something needed on the plate, plate it directly!
    val held = p2Held
    if (held != null && neededForPlate.contains(held)) {
      addToPlate(isP1 = false)
      sousChefStatus = "Plated ${held.chipLabel}"
      return
    }

    // Grab cooked patty if ready
    if (grillReady && neededForPlate.contains(KitchenItem.COOKED_PATTY)) {
      p2InteractGrill(outEvents)
      sousChefStatus = "Grabbed Patty"
      return
    }

    // Start grill if cooked patty is needed and grill is idle
    if (!grillCooking && !grillReady && neededForPlate.contains(KitchenItem.COOKED_PATTY)) {
      p2InteractGrill(outEvents)
      sousChefStatus = "Grilling Patty..."
      return
    }

    // Grab Bun or Cheese if needed
    val nextInstant = neededForPlate.firstOrNull { it == KitchenItem.BUN || it == KitchenItem.CHEESE }
    if (nextInstant != null) {
      p2GrabItem(nextInstant, outEvents)
      sousChefStatus = "Grabbed ${nextInstant.chipLabel}"
      return
    }

    // If plate already matches an order and P1 hasn't rung bell, Sous-Chef rings serve bell on Challenger/Ace!
    if (findMatchingTicket() != null && settings.cpuDifficulty != CpuDifficulty.ROOKIE) {
      servePlate(outEvents)
      sousChefStatus = "Served Dish!"
      return
    }

    sousChefStatus = if (grillCooking) "Watching Grill..." else "Waiting on Veggies"
  }

  private fun buildSnapshot(): BistroSnapshot {
    val grillSnap =
      when {
        grillReady -> StationTimerSnapshot(KitchenItem.COOKED_PATTY, 1f, true)
        grillCooking -> StationTimerSnapshot(KitchenItem.RAW_PATTY, grillProgress, false)
        else -> StationTimerSnapshot(null, 0f, false)
      }
    val chopSnap =
      when {
        chopItem == null -> StationTimerSnapshot(null, 0f, false)
        chopReady ->
          StationTimerSnapshot(
            if (chopItem == KitchenItem.LETTUCE) KitchenItem.CHOPPED_LETTUCE else KitchenItem.CHOPPED_TOMATO,
            1f,
            true,
          )
        else -> StationTimerSnapshot(chopItem, chopProgress, false)
      }

    return BistroSnapshot(
      gameMode = settings.gameMode,
      variant = settings.variant,
      score = score,
      ordersServed = ordersServed,
      targetOrders = settings.targetOrders,
      missedTickets = missedTickets,
      streak = streak,
      timeLeftSec = timeLeftSec,
      p1Held = p1Held,
      p2Held = p2Held,
      passSlots = passSlots.toList(),
      plateItems = plateItems.toList(),
      matchingOrderId = findMatchingTicket()?.id,
      grill = grillSnap,
      chopBoard = chopSnap,
      orders = orders.map { OrderTicketSnapshot(it.id, it.recipe, it.timeLeftSec, it.maxTimeSec) },
      sousChefStatus = sousChefStatus,
      statusBanner = statusBanner,
      shiftCleared = shiftCleared,
    )
  }
}
