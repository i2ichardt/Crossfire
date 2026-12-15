package com.example.craftbench

import com.example.model.CraftBenchSettings
import com.example.model.GameMode
import kotlin.random.Random

enum class CraftSoundEvent {
  PLACE_ITEM,
  REMOVE_ITEM,
  CRAFT_SUCCESS,
  CRAFT_WRONG,
}

enum class CraftMaterial(val displayName: String, val shortLabel: String) {
  PLANK("Wood Plank", "PLANK"),
  STICK("Wood Stick", "STICK"),
  COBBLE("Cobblestone", "STONE"),
  IRON("Iron Ingot", "IRON"),
  DIAMOND("Diamond", "DIAM"),
  COAL("Coal", "COAL"),
  GOLD("Gold Ingot", "GOLD"),
  REDSTONE("Redstone", "REDST"),
  STRING("String", "STRNG"),
  WOOL("Wool", "WOOL"),
}

data class CraftRecipe(
  val id: String,
  val displayName: String,
  /** Canonical 3x3 grid (length 9, row-major). Trailing/leading empty rows & cols are shift-matched automatically! */
  val pattern: List<CraftMaterial?>,
  val iconKind: CraftIconKind,
) {
  /** Compact bounding box of non-null cells for shift-invariant crafting-bench matching. */
  val normalizedBox: NormalizedPattern by lazy { normalizeGrid(pattern) }
  val requiredMaterials: Set<CraftMaterial> by lazy { pattern.filterNotNull().toSet() }
}

enum class CraftIconKind {
  WOOD_PICKAXE,
  IRON_PICKAXE,
  DIAMOND_SWORD,
  STONE_AXE,
  IRON_SHOVEL,
  TORCH,
  CHEST,
  FURNACE,
  CRAFT_TABLE,
  IRON_HELMET,
  IRON_BOOTS,
  WOOD_DOOR,
  BUCKET,
  COMPASS,
  CLOCK,
  BOW,
  BED,
  LADDER,
  GOLD_HOE,
  SHIELD_SIGN,
}

data class NormalizedPattern(
  val width: Int,
  val height: Int,
  val cells: List<CraftMaterial?>,
)

internal fun normalizeGrid(grid: List<CraftMaterial?>): NormalizedPattern {
  var minR = 3
  var maxR = -1
  var minC = 3
  var maxC = -1
  for (r in 0..2) {
    for (c in 0..2) {
      if (grid[r * 3 + c] != null) {
        if (r < minR) minR = r
        if (r > maxR) maxR = r
        if (c < minC) minC = c
        if (c > maxC) maxC = c
      }
    }
  }
  if (maxR < minR) return NormalizedPattern(0, 0, emptyList())
  val w = maxC - minC + 1
  val h = maxR - minR + 1
  val out = ArrayList<CraftMaterial?>(w * h)
  for (r in minR..maxR) {
    for (c in minC..maxC) {
      out.add(grid[r * 3 + c])
    }
  }
  return NormalizedPattern(w, h, out)
}

object CraftRecipeBook {
  private val P = CraftMaterial.PLANK
  private val S = CraftMaterial.STICK
  private val C = CraftMaterial.COBBLE
  private val I = CraftMaterial.IRON
  private val D = CraftMaterial.DIAMOND
  private val K = CraftMaterial.COAL
  private val G = CraftMaterial.GOLD
  private val R = CraftMaterial.REDSTONE
  private val T = CraftMaterial.STRING
  private val W = CraftMaterial.WOOL
  private val _n: CraftMaterial? = null

  val allRecipes: List<CraftRecipe> =
    listOf(
      CraftRecipe(
        id = "wood_pickaxe",
        displayName = "Wooden Pickaxe",
        pattern = listOf(P, P, P, _n, S, _n, _n, S, _n),
        iconKind = CraftIconKind.WOOD_PICKAXE,
      ),
      CraftRecipe(
        id = "iron_pickaxe",
        displayName = "Iron Pickaxe",
        pattern = listOf(I, I, I, _n, S, _n, _n, S, _n),
        iconKind = CraftIconKind.IRON_PICKAXE,
      ),
      CraftRecipe(
        id = "diamond_sword",
        displayName = "Diamond Sword",
        pattern = listOf(_n, D, _n, _n, D, _n, _n, S, _n),
        iconKind = CraftIconKind.DIAMOND_SWORD,
      ),
      CraftRecipe(
        id = "stone_axe",
        displayName = "Stone Axe",
        pattern = listOf(C, C, _n, C, S, _n, _n, S, _n),
        iconKind = CraftIconKind.STONE_AXE,
      ),
      CraftRecipe(
        id = "iron_shovel",
        displayName = "Iron Shovel",
        pattern = listOf(_n, I, _n, _n, S, _n, _n, S, _n),
        iconKind = CraftIconKind.IRON_SHOVEL,
      ),
      CraftRecipe(
        id = "torch",
        displayName = "Torch",
        pattern = listOf(_n, K, _n, _n, S, _n, _n, _n, _n),
        iconKind = CraftIconKind.TORCH,
      ),
      CraftRecipe(
        id = "chest",
        displayName = "Wooden Chest",
        pattern = listOf(P, P, P, P, _n, P, P, P, P),
        iconKind = CraftIconKind.CHEST,
      ),
      CraftRecipe(
        id = "furnace",
        displayName = "Stone Furnace",
        pattern = listOf(C, C, C, C, _n, C, C, C, C),
        iconKind = CraftIconKind.FURNACE,
      ),
      CraftRecipe(
        id = "craft_table",
        displayName = "Crafting Table",
        pattern = listOf(P, P, _n, P, P, _n, _n, _n, _n),
        iconKind = CraftIconKind.CRAFT_TABLE,
      ),
      CraftRecipe(
        id = "iron_helmet",
        displayName = "Iron Helmet",
        pattern = listOf(I, I, I, I, _n, I, _n, _n, _n),
        iconKind = CraftIconKind.IRON_HELMET,
      ),
      CraftRecipe(
        id = "iron_boots",
        displayName = "Iron Boots",
        pattern = listOf(_n, _n, _n, I, _n, I, I, _n, I),
        iconKind = CraftIconKind.IRON_BOOTS,
      ),
      CraftRecipe(
        id = "wood_door",
        displayName = "Oak Door",
        pattern = listOf(P, P, _n, P, P, _n, P, P, _n),
        iconKind = CraftIconKind.WOOD_DOOR,
      ),
      CraftRecipe(
        id = "bucket",
        displayName = "Iron Bucket",
        pattern = listOf(_n, _n, _n, I, _n, I, _n, I, _n),
        iconKind = CraftIconKind.BUCKET,
      ),
      CraftRecipe(
        id = "compass",
        displayName = "Compass",
        pattern = listOf(_n, I, _n, I, R, I, _n, I, _n),
        iconKind = CraftIconKind.COMPASS,
      ),
      CraftRecipe(
        id = "clock",
        displayName = "Gold Clock",
        pattern = listOf(_n, G, _n, G, R, G, _n, G, _n),
        iconKind = CraftIconKind.CLOCK,
      ),
      CraftRecipe(
        id = "bow",
        displayName = "Archer Bow",
        pattern = listOf(_n, S, T, S, _n, T, _n, S, T),
        iconKind = CraftIconKind.BOW,
      ),
      CraftRecipe(
        id = "bed",
        displayName = "Cozy Bed",
        pattern = listOf(_n, _n, _n, W, W, W, P, P, P),
        iconKind = CraftIconKind.BED,
      ),
      CraftRecipe(
        id = "ladder",
        displayName = "Wood Ladder",
        pattern = listOf(S, _n, S, S, S, S, S, _n, S),
        iconKind = CraftIconKind.LADDER,
      ),
      CraftRecipe(
        id = "gold_hoe",
        displayName = "Golden Hoe",
        pattern = listOf(G, G, _n, _n, S, _n, _n, S, _n),
        iconKind = CraftIconKind.GOLD_HOE,
      ),
      CraftRecipe(
        id = "oak_sign",
        displayName = "Wood Sign",
        pattern = listOf(P, P, P, P, P, P, _n, S, _n),
        iconKind = CraftIconKind.SHIELD_SIGN,
      ),
    )

  /** Checks if a player's 3x3 bench matches the target recipe (allowing shifts & horizontal mirror for asymmetrical tools like Axe/Hoe/Bow!). */
  fun matchesRecipe(grid: List<CraftMaterial?>, recipe: CraftRecipe): Boolean {
    val norm = normalizeGrid(grid)
    if (norm == recipe.normalizedBox) return true
    // Allow horizontal flip (e.g. facing Axe or Bow left or right, just like classic crafting benches!)
    if (norm.width == recipe.normalizedBox.width && norm.height == recipe.normalizedBox.height) {
      val mirrored = ArrayList<CraftMaterial?>(norm.cells.size)
      for (r in 0 until norm.height) {
        for (c in (norm.width - 1) downTo 0) {
          mirrored.add(norm.cells[r * norm.width + c])
        }
      }
      if (mirrored == recipe.normalizedBox.cells) return true
    }
    return false
  }
}

data class CrafterBenchSnapshot(
  val isP1: Boolean,
  val grid: List<CraftMaterial?> = List(9) { null },
  val currentOrderIndex: Int = 0,
  val totalOrders: Int = 8,
  val currentRecipe: CraftRecipe = CraftRecipeBook.allRecipes.first(),
  val trayMaterials: List<CraftMaterial> = CraftMaterial.entries.take(6),
  val canCraftNow: Boolean = false,
  val feedbackText: String = "",
  val feedbackGood: Boolean = true,
  val feedbackAlpha: Float = 0f,
)

data class CraftBenchSnapshot(
  val p1: CrafterBenchSnapshot = CrafterBenchSnapshot(isP1 = true),
  val p2: CrafterBenchSnapshot = CrafterBenchSnapshot(isP1 = false),
  val elapsedSec: Float = 0f,
  val winnerIsP1: Boolean? = null,
)

private class MutableBench(val isP1: Boolean) {
  val grid = arrayOfNulls<CraftMaterial>(9)
  var orderIdx = 0
  var tray = emptyList<CraftMaterial>()
  var feedbackText = ""
  var feedbackGood = true
  var feedbackAlpha = 0f
  var cpuTimer = 0.6f

  fun clearGrid() {
    grid.fill(null)
  }
}

class CraftBenchEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
  }

  private var settings = CraftBenchSettings()
  private var rng = Random(1L)
  private var orderQueue: List<CraftRecipe> = CraftRecipeBook.allRecipes.take(8)

  private val p1 = MutableBench(isP1 = true)
  private val p2 = MutableBench(isP1 = false)
  private var elapsedSec = 0f
  private var winnerIsP1: Boolean? = null

  var snapshot: CraftBenchSnapshot = CraftBenchSnapshot()
    private set

  init {
    resetMatch(CraftBenchSettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: CraftBenchSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: CraftBenchSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    val count = settings.orderCount.count.coerceIn(1, CraftRecipeBook.allRecipes.size)
    // Both players receive the EXACT SAME shuffled sequence of crafting orders!
    orderQueue = CraftRecipeBook.allRecipes.shuffled(rng).take(count)

    p1.apply {
      clearGrid()
      orderIdx = 0
      tray = buildTrayFor(orderQueue[0], seed + 17L)
      feedbackText = ""
      feedbackAlpha = 0f
    }
    p2.apply {
      clearGrid()
      orderIdx = 0
      tray = buildTrayFor(orderQueue[0], seed + 17L)
      feedbackText = ""
      feedbackAlpha = 0f
      cpuTimer = 0.75f
    }

    elapsedSec = 0f
    winnerIsP1 = null
    snapshot = buildSnapshot()
  }

  private fun buildTrayFor(recipe: CraftRecipe, traySeed: Long): List<CraftMaterial> {
    val localRng = Random(traySeed)
    val needed = recipe.requiredMaterials.toMutableList()
    val extras = CraftMaterial.entries.filter { it !in needed }.shuffled(localRng)
    val targetTraySize = 6
    for (ex in extras) {
      if (needed.size >= targetTraySize) break
      needed.add(ex)
    }
    return needed.sortedBy { it.ordinal }
  }

  fun placeMaterial(isP1: Boolean, slotIndex: Int, material: CraftMaterial, outEvents: MutableList<CraftSoundEvent>) {
    if (winnerIsP1 != null) return
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    if (slotIndex !in 0..8) return
    val b = if (isP1) p1 else p2
    b.grid[slotIndex] = material
    outEvents.add(CraftSoundEvent.PLACE_ITEM)
    snapshot = buildSnapshot()
  }

  fun moveSlot(isP1: Boolean, fromSlot: Int, toSlot: Int?, outEvents: MutableList<CraftSoundEvent>) {
    if (winnerIsP1 != null) return
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    if (fromSlot !in 0..8) return
    val b = if (isP1) p1 else p2
    val item = b.grid[fromSlot] ?: return
    if (toSlot == null || toSlot !in 0..8) {
      b.grid[fromSlot] = null
      outEvents.add(CraftSoundEvent.REMOVE_ITEM)
    } else if (toSlot != fromSlot) {
      val prev = b.grid[toSlot]
      b.grid[toSlot] = item
      b.grid[fromSlot] = prev
      outEvents.add(CraftSoundEvent.PLACE_ITEM)
    }
    snapshot = buildSnapshot()
  }

  fun clearSlot(isP1: Boolean, slotIndex: Int, outEvents: MutableList<CraftSoundEvent>) {
    if (winnerIsP1 != null) return
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    if (slotIndex !in 0..8) return
    val b = if (isP1) p1 else p2
    if (b.grid[slotIndex] != null) {
      b.grid[slotIndex] = null
      outEvents.add(CraftSoundEvent.REMOVE_ITEM)
      snapshot = buildSnapshot()
    }
  }

  fun clearBench(isP1: Boolean, outEvents: MutableList<CraftSoundEvent>) {
    if (winnerIsP1 != null) return
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    val b = if (isP1) p1 else p2
    if (b.grid.any { it != null }) {
      b.clearGrid()
      outEvents.add(CraftSoundEvent.REMOVE_ITEM)
      snapshot = buildSnapshot()
    }
  }

  fun attemptCraft(isP1: Boolean, outEvents: MutableList<CraftSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return false
    return executeCraft(if (isP1) p1 else p2, outEvents)
  }

  private fun executeCraft(b: MutableBench, outEvents: MutableList<CraftSoundEvent>): Boolean {
    val recipe = orderQueue.getOrNull(b.orderIdx) ?: return false
    if (CraftRecipeBook.matchesRecipe(b.grid.toList(), recipe)) {
      outEvents.add(CraftSoundEvent.CRAFT_SUCCESS)
      b.clearGrid()
      b.orderIdx++
      b.feedbackText = "CRAFTED ${recipe.displayName.uppercase()}!"
      b.feedbackGood = true
      b.feedbackAlpha = 1f

      if (b.orderIdx >= orderQueue.size) {
        winnerIsP1 = b.isP1
        snapshot = buildSnapshot()
        return true
      } else {
        val nextRec = orderQueue[b.orderIdx]
        b.tray = buildTrayFor(nextRec, b.orderIdx * 997L + nextRec.id.hashCode())
      }
    } else {
      outEvents.add(CraftSoundEvent.CRAFT_WRONG)
      b.feedbackText = "WRONG PATTERN — CHECK SLOTS!"
      b.feedbackGood = false
      b.feedbackAlpha = 1f
    }
    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  fun step(dt: Float, outEvents: MutableList<CraftSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dt

    if (p1.feedbackAlpha > 0f) p1.feedbackAlpha = (p1.feedbackAlpha - dt * 0.85f).coerceAtLeast(0f)
    if (p2.feedbackAlpha > 0f) p2.feedbackAlpha = (p2.feedbackAlpha - dt * 0.85f).coerceAtLeast(0f)

    // CPU opponent places ingredients onto its live 3x3 grid and clicks Craft!
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpuCrafter(dt, outEvents)
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun stepCpuCrafter(dt: Float, outEvents: MutableList<CraftSoundEvent>) {
    p2.cpuTimer -= dt
    if (p2.cpuTimer > 0f) return

    val diff = settings.cpuDifficulty
    val recipe = orderQueue.getOrNull(p2.orderIdx) ?: return
    val target = recipe.pattern

    // If grid already matches, click Craft!
    if (CraftRecipeBook.matchesRecipe(p2.grid.toList(), recipe)) {
      executeCraft(p2, outEvents)
      p2.cpuTimer = diff.lerp(1.45f, 0.36f)
      return
    }

    // Find any mismatched slot and fix or fill it
    val wrongSlots = (0..8).filter { p2.grid[it] != target[it] }
    if (wrongSlots.isNotEmpty()) {
      val slot = wrongSlots.first()
      // At low difficulty, occasionally place a decoy item that it has to correct later
      val blunderChance = diff.lerp(0.22f, 0.0f)
      if (target[slot] != null && p2.grid[slot] == null && rng.nextFloat() < blunderChance) {
        p2.grid[slot] = p2.tray.random(rng)
      } else {
        p2.grid[slot] = target[slot]
      }
      outEvents.add(CraftSoundEvent.PLACE_ITEM)
      p2.cpuTimer = diff.lerp(1.18f, 0.24f)
    }
  }

  private fun buildBenchSnap(b: MutableBench): CrafterBenchSnapshot {
    val rec = orderQueue.getOrNull(b.orderIdx) ?: orderQueue.last()
    val gridList = b.grid.toList()
    return CrafterBenchSnapshot(
      isP1 = b.isP1,
      grid = gridList,
      currentOrderIndex = b.orderIdx.coerceAtMost(orderQueue.size),
      totalOrders = orderQueue.size,
      currentRecipe = rec,
      trayMaterials = b.tray,
      canCraftNow = b.orderIdx < orderQueue.size && CraftRecipeBook.matchesRecipe(gridList, rec),
      feedbackText = b.feedbackText,
      feedbackGood = b.feedbackGood,
      feedbackAlpha = b.feedbackAlpha,
    )
  }

  private fun buildSnapshot(): CraftBenchSnapshot =
    CraftBenchSnapshot(
      p1 = buildBenchSnap(p1),
      p2 = buildBenchSnap(p2),
      elapsedSec = elapsedSec,
      winnerIsP1 = winnerIsP1,
    )
}
