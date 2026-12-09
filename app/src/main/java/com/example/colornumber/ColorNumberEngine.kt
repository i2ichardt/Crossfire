package com.example.colornumber

import com.example.model.ColorArtTemplate
import com.example.model.ColorNumberSettings
import com.example.model.ColorNumberVariant
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import kotlin.math.max
import kotlin.random.Random

enum class ColorNumberSoundEvent {
  PAINT_POP,
  COLOR_COMPLETE,
  WRONG_TAP,
}

data class ColorCanvasSnapshot(
  val dim: Int = 10,
  val targetNumbers: List<Int> = emptyList(),
  val paintedByPlayer: List<Int> = emptyList(), // 0 = unpainted, 1 = P1, 2 = P2/CPU
  val paintedCount: Int = 0,
  val totalCells: Int = 100,
  val remainingPerColor: List<Int> = emptyList(), // index 0 -> color #1
  val lastErrorCell: Int? = null,
  val errorFlashTimer: Float = 0f,
) {
  val progressPct: Int get() = if (totalCells == 0) 0 else ((paintedCount * 100f) / totalCells).toInt()
}

data class ColorPainterSnapshot(
  val selectedColor: Int = 1,
  val score: Int = 0,
  val combo: Int = 0,
  val paintedCount: Int = 0,
  val mistakes: Int = 0,
)

data class ColorNumberSnapshot(
  val variant: ColorNumberVariant = ColorNumberVariant.COMPETITIVE_RACE,
  val template: ColorArtTemplate = ColorArtTemplate.SAILBOAT,
  val timeLeftSec: Float = 75f,
  val elapsedSec: Float = 0f,
  val p1Painter: ColorPainterSnapshot = ColorPainterSnapshot(),
  val p2Painter: ColorPainterSnapshot = ColorPainterSnapshot(),
  val primaryCanvas: ColorCanvasSnapshot = ColorCanvasSnapshot(),
  val rivalCanvas: ColorCanvasSnapshot? = null, // non-null in COMPETITIVE_RACE
  val statusBanner: String = "PICK A COLOR NUMBER & PAINT!",
  val winnerIsP1: Boolean? = null, // Competitive winner; in COOP_MURAL: true = cleared, false = timed out
)

private class MutableColorCanvas(
  val template: ColorArtTemplate,
) {
  val dim: Int = template.dim
  val targets: IntArray = template.cellNumbers()
  val paintedBy = IntArray(dim * dim) // 0 = unpainted, 1 = P1, 2 = P2
  var paintedCount: Int = 0
  var lastErrorCell: Int? = null
  var errorFlashTimer: Float = 0f

  fun reset() {
    paintedBy.fill(0)
    paintedCount = 0
    lastErrorCell = null
    errorFlashTimer = 0f
  }

  fun isComplete(): Boolean = paintedCount >= targets.size

  fun remainingFor(colorNum: Int): Int {
    var rem = 0
    for (i in targets.indices) {
      if (targets[i] == colorNum && paintedBy[i] == 0) rem++
    }
    return rem
  }

  fun toSnapshot(): ColorCanvasSnapshot {
    val remList = template.swatches.map { sw -> remainingFor(sw.number) }
    return ColorCanvasSnapshot(
      dim = dim,
      targetNumbers = targets.toList(),
      paintedByPlayer = paintedBy.toList(),
      paintedCount = paintedCount,
      totalCells = targets.size,
      remainingPerColor = remList,
      lastErrorCell = lastErrorCell,
      errorFlashTimer = errorFlashTimer,
    )
  }
}

private class MutablePainterState(
  var selectedColor: Int = 1,
) {
  var score: Int = 0
  var combo: Int = 0
  var paintedCount: Int = 0
  var mistakes: Int = 0

  fun reset(startColor: Int = 1) {
    selectedColor = startColor
    score = 0
    combo = 0
    paintedCount = 0
    mistakes = 0
  }

  fun toSnapshot(): ColorPainterSnapshot =
    ColorPainterSnapshot(
      selectedColor = selectedColor,
      score = score,
      combo = combo,
      paintedCount = paintedCount,
      mistakes = mistakes,
    )
}

class ColorNumberEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
  }

  private var settings = ColorNumberSettings()
  private var rng = Random(1L)

  private var primaryCanvas = MutableColorCanvas(ColorArtTemplate.SAILBOAT)
  private var rivalCanvas: MutableColorCanvas? = null

  private val p1State = MutablePainterState(1)
  private val p2State = MutablePainterState(1)

  private var timeLeftSec = 75f
  private var elapsedSec = 0f
  private var cpuPaintTimer = 0.45f
  private var statusBanner = "SELECT A NUMBERED COLOR & TAP OR DRAG TO PAINT!"
  private var winnerIsP1: Boolean? = null

  var snapshot: ColorNumberSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(ColorNumberSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: ColorNumberSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    primaryCanvas = MutableColorCanvas(newSettings.template)
    rivalCanvas =
      if (newSettings.variant == ColorNumberVariant.COMPETITIVE_RACE) {
        MutableColorCanvas(newSettings.template)
      } else {
        null
      }

    p1State.reset(1)
    p2State.reset(if (newSettings.variant == ColorNumberVariant.COOP_MURAL) 4 else 1)

    timeLeftSec = newSettings.coOpTimeSec.toFloat()
    elapsedSec = 0f
    cpuPaintTimer = computeCpuDelay()
    winnerIsP1 = null

    statusBanner =
      if (newSettings.variant == ColorNumberVariant.COMPETITIVE_RACE) {
        "FIRST TO FINISH '${newSettings.template.displayName.uppercase()}' WINS!"
      } else {
        "TEAM UP TO FINISH '${newSettings.template.displayName.uppercase()}' IN ${newSettings.coOpTimeSec}s!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: ColorNumberSettings) {
    val resetNeeded =
      newSettings.variant != settings.variant ||
        newSettings.template != settings.template ||
        newSettings.coOpTimeSec != settings.coOpTimeSec
    settings = newSettings
    if (resetNeeded && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  fun selectColor(isP1: Boolean, colorNumber: Int) {
    if (winnerIsP1 != null) return
    val maxColors = settings.template.swatches.size
    val clamped = colorNumber.coerceIn(1, maxColors)
    if (isP1) p1State.selectedColor = clamped else p2State.selectedColor = clamped
    snapshot = buildSnapshot()
  }

  fun paintCell(
    isP1: Boolean,
    cellIndex: Int,
    isDragStroke: Boolean,
    outEvents: MutableList<ColorNumberSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null) return false
    val canvas = if (isP1) primaryCanvas else (rivalCanvas ?: primaryCanvas)
    if (cellIndex !in canvas.targets.indices) return false
    if (canvas.paintedBy[cellIndex] != 0) return false

    val painter = if (isP1) p1State else p2State
    val targetNum = canvas.targets[cellIndex]

    if (targetNum != painter.selectedColor) {
      if (!isDragStroke) {
        painter.combo = 0
        painter.mistakes++
        painter.score = max(0, painter.score - 5)
        canvas.lastErrorCell = cellIndex
        canvas.errorFlashTimer = 0.40f
        outEvents.add(ColorNumberSoundEvent.WRONG_TAP)
        statusBanner = "${if (isP1) "P1" else oppLabel()} MISSED #$targetNum!"
        snapshot = buildSnapshot()
      }
      return false
    }

    canvas.paintedBy[cellIndex] = if (isP1) 1 else 2
    canvas.paintedCount++
    painter.paintedCount++
    painter.combo++

    val comboBonus = if (painter.combo >= 5) 5 else 0
    val colorDone = canvas.remainingFor(targetNum) == 0
    val finishColorBonus = if (colorDone) 15 else 0
    painter.score += 10 + comboBonus + finishColorBonus

    if (colorDone) {
      outEvents.add(ColorNumberSoundEvent.COLOR_COMPLETE)
      autoAdvanceSelectedColor(painter, canvas)
      statusBanner = "COLOR #$targetNum COMPLETED!"
    } else {
      outEvents.add(ColorNumberSoundEvent.PAINT_POP)
    }

    checkCompletion()
    snapshot = buildSnapshot()
    return true
  }

  private fun autoAdvanceSelectedColor(painter: MutablePainterState, canvas: MutableColorCanvas) {
    val maxC = settings.template.swatches.size
    for (offset in 1..maxC) {
      val cand = ((painter.selectedColor - 1 + offset) % maxC) + 1
      if (canvas.remainingFor(cand) > 0) {
        painter.selectedColor = cand
        return
      }
    }
  }

  private fun checkCompletion(): Boolean {
    if (settings.variant == ColorNumberVariant.COMPETITIVE_RACE) {
      if (primaryCanvas.isComplete()) {
        winnerIsP1 = true
        statusBanner = "P1 COMPLETED '${settings.template.displayName.uppercase()}' FIRST!"
        return true
      }
      val rCanvas = rivalCanvas
      if (rCanvas != null && rCanvas.isComplete()) {
        winnerIsP1 = false
        statusBanner = "${oppLabel()} COMPLETED '${settings.template.displayName.uppercase()}' FIRST!"
        return true
      }
    } else {
      if (primaryCanvas.isComplete()) {
        winnerIsP1 = true
        val timeBonus = (timeLeftSec * 4f).toInt()
        p1State.score += timeBonus / 2
        p2State.score += timeBonus / 2
        statusBanner = "MASTERPIECE COMPLETE! (+$timeBonus TIME BONUS)"
        return true
      }
    }
    return false
  }

  fun step(dt: Float, outEvents: MutableList<ColorNumberSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    elapsedSec += dt
    if (primaryCanvas.errorFlashTimer > 0f) {
      primaryCanvas.errorFlashTimer = max(0f, primaryCanvas.errorFlashTimer - dt)
    }
    rivalCanvas?.let { rc ->
      if (rc.errorFlashTimer > 0f) {
        rc.errorFlashTimer = max(0f, rc.errorFlashTimer - dt)
      }
    }

    if (settings.variant == ColorNumberVariant.COOP_MURAL) {
      timeLeftSec = max(0f, timeLeftSec - dt)
      if (timeLeftSec <= 0f) {
        winnerIsP1 = false
        statusBanner = "STUDIO CLOCK EXPIRED — ${primaryCanvas.toSnapshot().progressPct}% PAINTED!"
        snapshot = buildSnapshot()
        return true
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuPaintTimer -= dt
      if (cpuPaintTimer <= 0f) {
        cpuPaintTimer = computeCpuDelay()
        stepCpuPainter(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.62f + rng.nextFloat() * 0.22f
      CpuDifficulty.CHALLENGER -> 0.40f + rng.nextFloat() * 0.14f
      CpuDifficulty.ACE -> 0.24f + rng.nextFloat() * 0.08f
    }

  private fun stepCpuPainter(outEvents: MutableList<ColorNumberSoundEvent>) {
    val canvas = rivalCanvas ?: primaryCanvas
    if (canvas.isComplete()) return

    // Ensure CPU selects an incomplete color (preferring colors not currently selected by P1 in Co-Op!)
    if (canvas.remainingFor(p2State.selectedColor) == 0) {
      val choices =
        settings.template.swatches
          .map { it.number }
          .filter { canvas.remainingFor(it) > 0 }
      if (choices.isEmpty()) return
      val preferred =
        if (settings.variant == ColorNumberVariant.COOP_MURAL) {
          choices.firstOrNull { it != p1State.selectedColor } ?: choices.first()
        } else {
          choices[rng.nextInt(choices.size)]
        }
      p2State.selectedColor = preferred
    }

    val matchingIndices = ArrayList<Int>(24)
    for (i in canvas.targets.indices) {
      if (canvas.paintedBy[i] == 0 && canvas.targets[i] == p2State.selectedColor) {
        matchingIndices.add(i)
      }
    }
    if (matchingIndices.isEmpty()) return

    // Rookie occasionally taps an adjacent mismatched cell
    if (settings.cpuDifficulty == CpuDifficulty.ROOKIE && rng.nextFloat() < 0.09f) {
      val wrongCandidates = canvas.targets.indices.filter { canvas.paintedBy[it] == 0 && canvas.targets[it] != p2State.selectedColor }
      if (wrongCandidates.isNotEmpty()) {
        paintCell(isP1 = false, cellIndex = wrongCandidates[rng.nextInt(wrongCandidates.size)], isDragStroke = false, outEvents = outEvents)
        return
      }
    }

    val chosen = matchingIndices[rng.nextInt(matchingIndices.size)]
    paintCell(isP1 = false, cellIndex = chosen, isDragStroke = false, outEvents = outEvents)
  }

  private fun oppLabel(): String =
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

  private fun buildSnapshot(): ColorNumberSnapshot =
    ColorNumberSnapshot(
      variant = settings.variant,
      template = settings.template,
      timeLeftSec = timeLeftSec,
      elapsedSec = elapsedSec,
      p1Painter = p1State.toSnapshot(),
      p2Painter = p2State.toSnapshot(),
      primaryCanvas = primaryCanvas.toSnapshot(),
      rivalCanvas = rivalCanvas?.toSnapshot(),
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}
