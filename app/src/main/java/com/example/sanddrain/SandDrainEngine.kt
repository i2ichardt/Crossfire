package com.example.sanddrain

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.SandDrainSettings
import com.example.model.SandPictureId
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class SandDrainEngine(initialSettings: SandDrainSettings = SandDrainSettings()) {
  companion object {
    const val COLS = 54
    const val ROWS = 64
    const val FIXED_DT = 1f / 60f
    private const val DRAIN_ZONE_ROWS = 7
    private const val SHAKE_COOLDOWN_SEC = 2.0f
  }

  private class MutableSandBoard {
    val cells = IntArray(COLS * ROWS) { -1 }
    val shades = IntArray(COLS * ROWS) { 1 }
    var initialTotal = 1
    var activeValve: Int? = null
    var pouring = false
    var drainAccumulator = 0f
    var jamTimer = 0f
    var shakeCooldown = 0f
    var scanFlip = false

    fun remainingCount(): Int {
      var c = 0
      for (v in cells) if (v >= 0) c++
      return c
    }

    fun bottomColorMask(): BooleanArray {
      val mask = BooleanArray(4)
      val startY = (ROWS - DRAIN_ZONE_ROWS).coerceAtLeast(0)
      for (y in startY until ROWS) {
        val rowOff = y * COLS
        for (x in 0 until COLS) {
          val v = cells[rowOff + x]
          if (v in 0..3) mask[v] = true
        }
      }
      return mask
    }

    fun toSnapshot(): SandBoardSnapshot =
      SandBoardSnapshot(
        cols = COLS,
        rows = ROWS,
        cells = cells.copyOf(),
        shades = shades.copyOf(),
        initialTotal = initialTotal,
        remainingCount = remainingCount(),
        activeValveColor = activeValve,
        pouringActive = pouring,
        jamFlashSec = jamTimer,
        shakeCooldownFrac = (shakeCooldown / SHAKE_COOLDOWN_SEC).coerceIn(0f, 1f),
        availableBottomColors = bottomColorMask(),
      )
  }

  private var settings = initialSettings
  private var p1 = MutableSandBoard()
  private var p2 = MutableSandBoard()
  private var elapsedSec = 0f
  private var winnerIsP1: Boolean? = null
  private var pourSoundTimer = 0f

  private var cpuDecisionTimer = 0f
  private val rng = Random(101)
  private var activeCustomArt: QuantizedSandArt? = null

  var snapshot = SandDrainSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: SandDrainSettings, customArt: QuantizedSandArt? = activeCustomArt) {
    settings = newSettings
    if (customArt != null) {
      activeCustomArt = customArt
    }
    val useCustom = newSettings.pictureId == SandPictureId.WEB_SEARCH && activeCustomArt != null
    val (templateCells, templateShades) =
      if (useCustom) {
        val art = activeCustomArt!!
        art.cells to art.shades
      } else {
        generatePictureGrid(newSettings.pictureId)
      }
    val count = templateCells.count { it >= 0 }.coerceAtLeast(1)

    p1 = MutableSandBoard().apply {
      templateCells.copyInto(cells)
      templateShades.copyInto(shades)
      initialTotal = count
    }
    p2 = MutableSandBoard().apply {
      templateCells.copyInto(cells)
      templateShades.copyInto(shades)
      initialTotal = count
    }
    elapsedSec = 0f
    winnerIsP1 = null
    pourSoundTimer = 0f
    cpuDecisionTimer = 0.45f
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: SandDrainSettings) {
    settings = newSettings
  }

  private fun generatePictureGrid(pictureId: SandPictureId): Pair<IntArray, IntArray> {
    val g = IntArray(COLS * ROWS) { -1 }
    val s = IntArray(COLS * ROWS) { 1 }
    val artRng = Random(pictureId.ordinal * 997 + 42)

    for (y in 4 until ROWS) {
      for (x in 0 until COLS) {
        val idx = y * COLS + x
        val dither = artRng.nextFloat()
        g[idx] =
          when (pictureId) {
            SandPictureId.NEON_SUNSET -> {
              val dxSun = x - 26.5f
              val dySun = y - 18.5f
              val dSun = hypot(dxSun, dySun)
              val peakA = 32f - abs(x - 15f) * 0.72f + sin(x * 0.4f) * 1.4f
              val peakB = 30f - abs(x - 39f) * 0.78f + sin(x * 0.5f) * 1.3f
              val mountainTop = minOf(peakA, peakB).coerceAtLeast(18f)
              val seaTop = 37f + sin(x * 0.35f) * 1.1f
              val duneTop = 51f + sin(x * 0.22f + 0.8f) * 2.2f

              when {
                y < 6 + (sin(x * 0.3f) * 1.5f).toInt() -> -1
                dSun <= 7.2f -> 1 // Glowing gold sun core
                dSun <= 9.6f && dither < 0.65f -> 1 // Sun corona feathering
                y < mountainTop -> {
                  // Horizon sky with wispy cloud ribbon
                  val inCloud = (y in 11..13 && x in 7..16) || (y in 14..16 && x in 38..48)
                  if (inCloud && dither < 0.75f) 1 else 2
                }
                y < seaTop -> {
                  // Mountain slopes with sunlit rim
                  if (y < mountainTop + 2.2f) 0 else 3
                }
                y < duneTop -> {
                  // Ocean with golden shimmer reflection beneath sun
                  val shimmer = abs(x - 26.5f) < (5.5f - (y - seaTop) * 0.15f) && ((x + y * 2) % 3 == 0)
                  if (shimmer) 1 else 0
                }
                else -> {
                  // Layered sunset beach sand strata
                  val band = ((y - duneTop + sin(x * 0.28f) * 1.6f) / 3.4f).toInt()
                  when (band % 3) {
                    0 -> 1
                    1 -> 2
                    else -> 3
                  }
                }
              }
            }
            SandPictureId.ARCADE_CREST -> {
              val cx = abs(x - 26.5f)
              val cy = y - 33f
              val diamond = cx + abs(cy)
              val wingBand = y in 16..42 && cx in 9f..25f && ((y + (cx * 0.45f).toInt()) % 5 < 3)
              val starLeft = hypot(x - 9.5f, y - 11.5f) <= 2.6f
              val starRight = hypot(x - 43.5f, y - 11.5f) <= 2.6f
              val pedestal = y >= 50 + sin(x * 0.25f) * 1.8f

              when {
                y < 5 + (abs(x - 26.5f) * 0.12f).toInt() -> -1
                starLeft || starRight -> 1
                diamond <= 5.5f -> 2 // Inner ruby core
                diamond <= 10.5f -> 1 // Gold bevel frame
                diamond <= 15.0f -> 0 // Cyan shield aura
                wingBand -> if (cx > 17f) 0 else 3 // Emerald & cyan wings
                pedestal -> if ((x / 3 + y / 2) % 2 == 0) 1 else 2
                else -> 3
              }
            }
            SandPictureId.VOLCANO_OASIS -> {
              val cx = x - 26.5f
              val swirl = sin(y * 0.35f) * 1.8f
              val plumeW = (22f - y) * 0.48f + 1.5f
              val inPlume = y in 5..21 && abs(cx - swirl) < plumeW
              val mainCone = y >= 20 && abs(cx) < (y - 17f) * 0.78f
              val sideConeL = y >= 27 && abs(x - 10f) < (y - 24f) * 0.75f
              val sideConeR = y >= 29 && abs(x - 44f) < (y - 26f) * 0.72f
              val lavaStream = y in 21..46 && (abs(cx - sin(y * 0.4f) * 2.2f) < 1.9f || abs(cx + 3.5f - (y - 21f) * 0.22f) < 1.4f)
              val oasisY = 50f + sin(x * 0.24f) * 2.0f

              when {
                y < 5 -> -1
                inPlume -> if (abs(cx - swirl) < plumeW * 0.45f || dither < 0.35f) 0 else 2
                lavaStream && mainCone -> 0 // Glowing lava veins
                mainCone || sideConeL || sideConeR -> if (y < 24 && abs(cx) < 4f) 0 else 2
                y >= oasisY && abs(cx) < 16f -> if ((x + y) % 5 == 0) 3 else 0 // Turquoise & emerald lagoon
                y >= oasisY -> 3 // Oasis palms/shore
                else -> 1 // Warm golden dunes
              }
            }
            SandPictureId.WEB_SEARCH -> {
              // Fallback geometric craft mosaic if WEB_SEARCH starts before an image is loaded
              val cx = x - 26.5f
              val cy = y - 34f
              val dist = hypot(cx, cy)
              when {
                y < 6 -> -1
                dist < 8f -> 1
                dist < 16f -> 2
                (x / 6 + y / 6) % 2 == 0 -> 0
                else -> 3
              }
            }
          }

        // Assign subtle grain micro-shade (0 = sparkle highlight, 1 = standard, 2 = warm shadow, 3 = deep grain)
        s[idx] =
          when {
            dither < 0.18f -> 0
            dither < 0.62f -> 1
            dither < 0.88f -> 2
            else -> 3
          }
      }
    }
    return g to s
  }

  fun setValveHeld(isP1: Boolean, colorIdx: Int?, events: MutableList<SandSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    if (colorIdx == null) {
      b.activeValve = null
      b.pouring = false
      return
    }
    if (b.jamTimer > 0f) return
    b.activeValve = colorIdx
    val mask = b.bottomColorMask()
    if (!mask[colorIdx]) {
      // Opened a valve with no matching sand touching the drain floor -> brief jam sputter
      b.jamTimer = 0.28f
      b.activeValve = null
      b.pouring = false
      events.add(SandSoundEvent.ValveJam)
    } else {
      b.pouring = true
    }
  }

  fun tapCanvasCell(isP1: Boolean, normX: Float, normY: Float, events: MutableList<SandSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    val gx = (normX * COLS).toInt().coerceIn(0, COLS - 1)
    val gy = (normY * ROWS).toInt().coerceIn(0, ROWS - 1)

    // Stir local sand pocket slightly so trapped grains settle
    stirPocket(b, gx, gy)

    // If user taps on a colored grain in or near the bottom drain zone, auto-drain that color!
    val tappedColor = b.cells[gy * COLS + gx]
    if (tappedColor in 0..3 && gy >= ROWS - 14 && b.bottomColorMask()[tappedColor]) {
      setValveHeld(isP1, tappedColor, events)
    }
  }

  fun triggerShake(isP1: Boolean, events: MutableList<SandSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    if (b.shakeCooldown > 0f) return
    b.shakeCooldown = SHAKE_COOLDOWN_SEC
    // Avalanche & settle grains horizontally across the lower half
    repeat(4) { stepSandGravity(b) }
    for (y in ROWS - 1 downTo 2) {
      for (x in 1 until COLS - 1) {
        val idx = y * COLS + x
        val c = b.cells[idx]
        if (c >= 0 && b.cells[idx - 1] == -1 && rng.nextBoolean()) {
          b.cells[idx - 1] = c
          b.shades[idx - 1] = b.shades[idx]
          b.cells[idx] = -1
        } else if (c >= 0 && b.cells[idx + 1] == -1 && rng.nextBoolean()) {
          b.cells[idx + 1] = c
          b.shades[idx + 1] = b.shades[idx]
          b.cells[idx] = -1
        }
      }
    }
    events.add(SandSoundEvent.ShakeUsed)
    publishSnapshot()
  }

  private fun stirPocket(b: MutableSandBoard, cx: Int, cy: Int) {
    for (dy in -2..2) {
      for (dx in -2..2) {
        val x = cx + dx
        val y = cy + dy
        if (x in 1 until COLS - 1 && y in 0 until ROWS - 1) {
          val idx = y * COLS + x
          val below = (y + 1) * COLS + x + (if (rng.nextBoolean()) 1 else -1)
          if (b.cells[idx] >= 0 && b.cells[below] == -1) {
            b.cells[below] = b.cells[idx]
            b.shades[below] = b.shades[idx]
            b.cells[idx] = -1
          }
        }
      }
    }
  }

  fun step(dt: Float, events: MutableList<SandSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dt
    pourSoundTimer = (pourSoundTimer - dt).coerceAtLeast(0f)

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpuAi(dt, events)
    }

    stepBoard(p1, dt, events)
    stepBoard(p2, dt, events)

    val p1Left = p1.remainingCount()
    val p2Left = p2.remainingCount()
    if (p1Left == 0 && p2Left > 0) {
      winnerIsP1 = true
    } else if (p2Left == 0 && p1Left > 0) {
      winnerIsP1 = false
    } else if (p1Left == 0 && p2Left == 0) {
      winnerIsP1 = true
    }

    publishSnapshot()
    return winnerIsP1 != null
  }

  private fun stepBoard(b: MutableSandBoard, dt: Float, events: MutableList<SandSoundEvent>) {
    if (b.jamTimer > 0f) b.jamTimer = (b.jamTimer - dt).coerceAtLeast(0f)
    if (b.shakeCooldown > 0f) b.shakeCooldown = (b.shakeCooldown - dt).coerceAtLeast(0f)

    stepSandGravity(b)

    val active = b.activeValve
    if (active != null && b.jamTimer <= 0f) {
      // Drain matching sand from bottom drain zone at ~190 fine grains/sec
      b.drainAccumulator += dt * 190f
      val grainsToDrain = b.drainAccumulator.toInt()
      if (grainsToDrain > 0) {
        b.drainAccumulator -= grainsToDrain
        var drainedAny = false
        repeat(grainsToDrain) {
          if (drainOneGrainOfColor(b, active)) {
            drainedAny = true
          }
        }
        b.pouring = drainedAny
        if (drainedAny && pourSoundTimer <= 0f) {
          pourSoundTimer = 0.08f
          events.add(SandSoundEvent.SandPour)
        }
      }
    } else {
      b.pouring = false
    }
  }

  private fun stepSandGravity(b: MutableSandBoard) {
    b.scanFlip = !b.scanFlip
    for (y in ROWS - 2 downTo 0) {
      val rowOff = y * COLS
      val nextOff = (y + 1) * COLS
      for (stepX in 0 until COLS) {
        val x = if (b.scanFlip) stepX else (COLS - 1 - stepX)
        val src = rowOff + x
        val c = b.cells[src]
        if (c < 0) continue
        val below = nextOff + x
        if (b.cells[below] == -1) {
          b.cells[below] = c
          b.shades[below] = b.shades[src]
          b.cells[src] = -1
        } else {
          val dirFirst = if ((x + y + (if (b.scanFlip) 1 else 0)) % 2 == 0) -1 else 1
          val nx1 = x + dirFirst
          val nx2 = x - dirFirst
          if (nx1 in 0 until COLS && b.cells[nextOff + nx1] == -1) {
            b.cells[nextOff + nx1] = c
            b.shades[nextOff + nx1] = b.shades[src]
            b.cells[src] = -1
          } else if (nx2 in 0 until COLS && b.cells[nextOff + nx2] == -1) {
            b.cells[nextOff + nx2] = c
            b.shades[nextOff + nx2] = b.shades[src]
            b.cells[src] = -1
          }
        }
      }
    }
  }

  private fun drainOneGrainOfColor(b: MutableSandBoard, colorIdx: Int): Boolean {
    val startY = (ROWS - DRAIN_ZONE_ROWS).coerceAtLeast(0)
    // Prefer draining from bottommost row upward, center-outward
    for (y in ROWS - 1 downTo startY) {
      val rowOff = y * COLS
      val mid = COLS / 2
      for (d in 0 until COLS) {
        val x = if (d % 2 == 0) mid + d / 2 else mid - (d + 1) / 2
        if (x in 0 until COLS && b.cells[rowOff + x] == colorIdx) {
          b.cells[rowOff + x] = -1
          return true
        }
      }
    }
    return false
  }

  private fun stepCpuAi(dt: Float, events: MutableList<SandSoundEvent>) {
    cpuDecisionTimer -= dt
    val cur = p2.activeValve
    val bottomMask = p2.bottomColorMask()
    val stillValid = cur != null && bottomMask[cur]

    if (stillValid && cpuDecisionTimer > 0f) return

    val switchDelay = settings.cpuDifficulty.lerp(1.40f, 0.20f)
    if (cpuDecisionTimer > 0f) return
    cpuDecisionTimer = switchDelay

    // Count colors inside the bottom drain zone and pick the richest valid one
    val counts = IntArray(4)
    val startY = (ROWS - DRAIN_ZONE_ROWS).coerceAtLeast(0)
    for (y in startY until ROWS) {
      val rowOff = y * COLS
      for (x in 0 until COLS) {
        val c = p2.cells[rowOff + x]
        if (c in 0..3) counts[c]++
      }
    }

    var bestColor: Int? = null
    var bestCount = 0
    for (c in 0..3) {
      if (counts[c] > bestCount) {
        bestCount = counts[c]
        bestColor = c
      }
    }

    if (bestColor != null) {
      setValveHeld(isP1 = false, colorIdx = bestColor, events = events)
    } else if (p2.remainingCount() > 0) {
      triggerShake(isP1 = false, events = events)
    }
  }

  private fun publishSnapshot() {
    val custom = if (settings.pictureId == SandPictureId.WEB_SEARCH) activeCustomArt else null
    snapshot =
      SandDrainSnapshot(
        p1Board = p1.toSnapshot(),
        p2Board = p2.toSnapshot(),
        elapsedSec = elapsedSec,
        winnerIsP1 = winnerIsP1,
        customSandColorsArgb = custom?.paletteArgb?.copyOf(),
        pictureTitle = custom?.title ?: settings.pictureId.displayName,
      )
  }
}
