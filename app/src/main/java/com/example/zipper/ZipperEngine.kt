package com.example.zipper

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.ZipperSettings
import com.example.model.ZipperVariant
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class ZipperSoundEvent {
  TOOTH_TICK,
  ZIP_COMPLETE,
}

data class ZipperBlueprint(
  val orderIndex: Int,
  val startX: Float,
  val startY: Float,
  val endX: Float,
  val endY: Float,
)

data class ZipperItemSnapshot(
  val id: Int,
  val orderIndex: Int,
  val startX: Float,
  val startY: Float,
  val endX: Float,
  val endY: Float,
  val progress: Float,
  val completed: Boolean,
  val fadeAlpha: Float,
  val isGrabbed: Boolean,
)

data class ZipperPopupSnapshot(
  val x: Float,
  val y: Float,
  val text: String,
  val alpha: Float,
)

data class ZipperPlayerFieldSnapshot(
  val zippers: List<ZipperItemSnapshot>,
  val popups: List<ZipperPopupSnapshot>,
  val unzippedCount: Int,
  val nextOrderIndex: Int,
)

data class ZipperSnapshot(
  val variant: ZipperVariant = ZipperVariant.SYNCHRONIZED_WAVES,
  val p1Field: ZipperPlayerFieldSnapshot = ZipperPlayerFieldSnapshot(emptyList(), emptyList(), 0, 0),
  val p2Field: ZipperPlayerFieldSnapshot = ZipperPlayerFieldSnapshot(emptyList(), emptyList(), 0, 0),
  val timeLeftSec: Float = 45f,
  val timeMaxSec: Float = 45f,
  val statusBanner: String = "DRAG ZIPPERS OPEN!",
  val winnerIsP1: Boolean? = null,
)

private class MutableZipper(
  val blueprint: ZipperBlueprint,
) {
  val id: Int get() = blueprint.orderIndex
  var progress: Float = 0f
  var lastToothBucket: Int = 0
  var completed: Boolean = false
  var fadeTimer: Float = 0.42f
  var ageSec: Float = 0f
}

private class MutableZipPopup(
  val x: Float,
  var y: Float,
  val text: String,
  var life: Float = 0.65f,
  val maxLife: Float = 0.65f,
)

private class MutableZipField {
  val zippers = ArrayList<MutableZipper>(8)
  val popups = ArrayList<MutableZipPopup>(8)
  var unzippedCount: Int = 0
  var nextOrderIndex: Int = 0
  var activeDragId: Int? = null
  var cpuReactionCooldown: Float = 0.25f

  fun reset() {
    zippers.clear()
    popups.clear()
    unzippedCount = 0
    nextOrderIndex = 0
    activeDragId = null
    cpuReactionCooldown = 0.25f
  }

  fun toSnapshot(): ZipperPlayerFieldSnapshot =
    ZipperPlayerFieldSnapshot(
      zippers =
        zippers.map { z ->
          ZipperItemSnapshot(
            id = z.id,
            orderIndex = z.blueprint.orderIndex,
            startX = z.blueprint.startX,
            startY = z.blueprint.startY,
            endX = z.blueprint.endX,
            endY = z.blueprint.endY,
            progress = z.progress,
            completed = z.completed,
            fadeAlpha = if (z.completed) (z.fadeTimer / 0.42f).coerceIn(0f, 1f) else 1f,
            isGrabbed = activeDragId == z.id && !z.completed,
          )
        },
      popups =
        popups.map { p ->
          ZipperPopupSnapshot(
            x = p.x,
            y = p.y,
            text = p.text,
            alpha = (p.life / p.maxLife).coerceIn(0f, 1f),
          )
        },
      unzippedCount = unzippedCount,
      nextOrderIndex = nextOrderIndex,
    )
}

class ZipperEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    private const val WAVE_INTERVAL_SEC = 1.15f
    private const val MAX_VISIBLE_WAVE_ZIPPERS = 4
    private const val QUEUE_VISIBLE_SLOTS = 2
    private const val COMPLETION_THRESHOLD = 0.88f
  }

  private var settings = ZipperSettings()
  private var rng = Random(1L)
  private val sharedBlueprints = ArrayList<ZipperBlueprint>(96)

  private val p1Field = MutableZipField()
  private val p2Field = MutableZipField()

  private var timeLeftSec = 45f
  private var waveSpawnTimer = 0f
  private var nextGlobalWaveIndex = 0
  private var statusBanner = "UNZIP IDENTICAL ZIPPERS FASTEST!"
  private var winnerIsP1: Boolean? = null

  var snapshot: ZipperSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(ZipperSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: ZipperSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    sharedBlueprints.clear()
    ensureBlueprintsUpTo(64)

    p1Field.reset()
    p2Field.reset()
    timeLeftSec = newSettings.roundTimeSec.toFloat()
    waveSpawnTimer = WAVE_INTERVAL_SEC
    nextGlobalWaveIndex = 0
    winnerIsP1 = null

    when (newSettings.variant) {
      ZipperVariant.SYNCHRONIZED_WAVES -> {
        spawnWaveToBothSides()
        spawnWaveToBothSides()
      }
      ZipperVariant.SHARED_QUEUE -> {
        repeat(QUEUE_VISIBLE_SLOTS) {
          spawnNextInQueue(p1Field)
          spawnNextInQueue(p2Field)
        }
      }
    }

    statusBanner = "UNZIP THE MOST IN ${newSettings.roundTimeSec}s!"
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: ZipperSettings) {
    val resetNeeded = newSettings.variant != settings.variant || newSettings.roundTimeSec != settings.roundTimeSec
    settings = newSettings
    if (resetNeeded && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  fun getSharedBlueprint(orderIndex: Int): ZipperBlueprint {
    ensureBlueprintsUpTo(orderIndex + 8)
    return sharedBlueprints[orderIndex]
  }

  private fun ensureBlueprintsUpTo(minCount: Int) {
    while (sharedBlueprints.size <= minCount) {
      val idx = sharedBlueprints.size
      // Place center within safe interior bounds, avoiding overlap with recent 2 blueprints
      var bestCx = 0.50f
      var bestCy = 0.50f
      var bestAngle = 90f
      var bestLen = 0.42f
      repeat(10) { attempt ->
        val cx = 0.28f + rng.nextFloat() * 0.44f
        val cy = 0.28f + rng.nextFloat() * 0.44f
        val angleOptions = floatArrayOf(90f, 90f, 65f, 115f, 0f, 180f, -90f)
        val angleDeg = angleOptions[rng.nextInt(angleOptions.size)]
        val len = 0.36f + rng.nextFloat() * 0.12f
        val rad = Math.toRadians(angleDeg.toDouble())
        val halfDx = (cos(rad) * len * 0.5).toFloat()
        val halfDy = (sin(rad) * len * 0.5).toFloat()
        val sx = cx - halfDx
        val sy = cy - halfDy
        val ex = cx + halfDx
        val ey = cy + halfDy
        val inBounds = sx in 0.10f..0.90f && ex in 0.10f..0.90f && sy in 0.12f..0.88f && ey in 0.12f..0.88f
        val wellSpaced =
          sharedBlueprints.takeLast(2).all { prev ->
            val pcx = (prev.startX + prev.endX) * 0.5f
            val pcy = (prev.startY + prev.endY) * 0.5f
            hypot(cx - pcx, cy - pcy) >= 0.22f
          }
        if (inBounds && (wellSpaced || attempt == 9)) {
          bestCx = cx
          bestCy = cy
          bestAngle = angleDeg
          bestLen = len
          return@repeat
        }
      }
      val rad = Math.toRadians(bestAngle.toDouble())
      val halfDx = (cos(rad) * bestLen * 0.5).toFloat()
      val halfDy = (sin(rad) * bestLen * 0.5).toFloat()
      sharedBlueprints.add(
        ZipperBlueprint(
          orderIndex = idx,
          startX = (bestCx - halfDx).coerceIn(0.10f, 0.90f),
          startY = (bestCy - halfDy).coerceIn(0.12f, 0.88f),
          endX = (bestCx + halfDx).coerceIn(0.10f, 0.90f),
          endY = (bestCy + halfDy).coerceIn(0.12f, 0.88f),
        ),
      )
    }
  }

  private fun spawnWaveToBothSides() {
    val bp = getSharedBlueprint(nextGlobalWaveIndex++)
    addZipperToField(p1Field, bp)
    addZipperToField(p2Field, bp)
  }

  private fun spawnNextInQueue(field: MutableZipField) {
    val bp = getSharedBlueprint(field.nextOrderIndex)
    addZipperToField(field, bp)
  }

  private fun addZipperToField(field: MutableZipField, bp: ZipperBlueprint) {
    // Cap visible uncompleted zippers in wave mode by dropping oldest incomplete if crowded
    val openCount = field.zippers.count { !it.completed }
    if (openCount >= MAX_VISIBLE_WAVE_ZIPPERS) {
      val oldest = field.zippers.firstOrNull { !it.completed && it.id != field.activeDragId }
      if (oldest != null) field.zippers.remove(oldest)
    }
    field.zippers.add(MutableZipper(bp))
    field.nextOrderIndex = bp.orderIndex + 1
  }

  fun beginDrag(
    isP1: Boolean,
    normX: Float,
    normY: Float,
    outEvents: MutableList<ZipperSoundEvent>,
  ) {
    if (winnerIsP1 != null) return
    val field = if (isP1) p1Field else p2Field
    val open = field.zippers.filter { !it.completed }
    if (open.isEmpty()) return

    // Prefer touching near the current slider pull-tab; fallback to zipper track
    val chosen =
      open
        .map { z ->
          val sx = z.blueprint.startX + (z.blueprint.endX - z.blueprint.startX) * z.progress
          val sy = z.blueprint.startY + (z.blueprint.endY - z.blueprint.startY) * z.progress
          val knobDist = hypot(normX - sx, normY - sy)
          val segDist = pointToSegmentDist(normX, normY, z.blueprint.startX, z.blueprint.startY, z.blueprint.endX, z.blueprint.endY)
          Triple(z, knobDist, segDist)
        }
        .filter { (_, knobDist, segDist) -> knobDist <= 0.19f || segDist <= 0.12f }
        .minByOrNull { (_, knobDist, segDist) -> min(knobDist, segDist + 0.04f) }
        ?.first

    field.activeDragId = chosen?.id
    if (chosen != null) {
      updateZipProgress(field, chosen, normX, normY, outEvents)
    }
    snapshot = buildSnapshot()
  }

  fun dragMove(
    isP1: Boolean,
    normX: Float,
    normY: Float,
    outEvents: MutableList<ZipperSoundEvent>,
  ) {
    if (winnerIsP1 != null) return
    val field = if (isP1) p1Field else p2Field
    val id = field.activeDragId ?: return
    val zipper = field.zippers.firstOrNull { it.id == id && !it.completed } ?: return
    updateZipProgress(field, zipper, normX, normY, outEvents)
    snapshot = buildSnapshot()
  }

  fun endDrag(isP1: Boolean) {
    val field = if (isP1) p1Field else p2Field
    field.activeDragId = null
    snapshot = buildSnapshot()
  }

  private fun updateZipProgress(
    field: MutableZipField,
    zipper: MutableZipper,
    normX: Float,
    normY: Float,
    outEvents: MutableList<ZipperSoundEvent>,
  ) {
    val bp = zipper.blueprint
    val dx = bp.endX - bp.startX
    val dy = bp.endY - bp.startY
    val lenSq = dx * dx + dy * dy
    if (lenSq <= 0.0001f) return
    val proj = (((normX - bp.startX) * dx + (normY - bp.startY) * dy) / lenSq).coerceIn(0f, 1f)
    advanceZipperTo(field, zipper, proj, outEvents)
  }

  private fun advanceZipperTo(
    field: MutableZipField,
    zipper: MutableZipper,
    targetProgress: Float,
    outEvents: MutableList<ZipperSoundEvent>,
  ) {
    if (zipper.completed) return
    // Smoothly allow pulling toward target without snapping backward accidentally on lift
    zipper.progress = max(zipper.progress, targetProgress.coerceIn(0f, 1f))
    val bucket = (zipper.progress * 6f).toInt()
    if (bucket > zipper.lastToothBucket && zipper.progress < COMPLETION_THRESHOLD) {
      zipper.lastToothBucket = bucket
      outEvents.add(ZipperSoundEvent.TOOTH_TICK)
    }

    if (zipper.progress >= COMPLETION_THRESHOLD) {
      zipper.progress = 1f
      zipper.completed = true
      field.unzippedCount++
      if (field.activeDragId == zipper.id) field.activeDragId = null
      field.popups.add(
        MutableZipPopup(
          x = (zipper.blueprint.startX + zipper.blueprint.endX) * 0.5f,
          y = (zipper.blueprint.startY + zipper.blueprint.endY) * 0.5f,
          text = "+1 UNZIPPED!",
        ),
      )
      outEvents.add(ZipperSoundEvent.ZIP_COMPLETE)

      if (settings.variant == ZipperVariant.SHARED_QUEUE) {
        spawnNextInQueue(field)
      }
    }
  }

  fun step(dt: Float, outEvents: MutableList<ZipperSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    timeLeftSec = max(0f, timeLeftSec - dt)
    if (timeLeftSec <= 0f) {
      concludeMatch()
      snapshot = buildSnapshot()
      return true
    }

    stepField(p1Field, dt)
    stepField(p2Field, dt)

    if (settings.variant == ZipperVariant.SYNCHRONIZED_WAVES) {
      waveSpawnTimer -= dt
      val bothCaughtUp = p1Field.zippers.none { !it.completed } && p2Field.zippers.none { !it.completed }
      if (waveSpawnTimer <= 0f || bothCaughtUp) {
        waveSpawnTimer = WAVE_INTERVAL_SEC
        spawnWaveToBothSides()
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpu(dt, outEvents)
    }

    snapshot = buildSnapshot()
    return false
  }

  private fun stepField(field: MutableZipField, dt: Float) {
    val zIter = field.zippers.iterator()
    while (zIter.hasNext()) {
      val z = zIter.next()
      z.ageSec += dt
      if (z.completed) {
        z.fadeTimer -= dt
        if (z.fadeTimer <= 0f) zIter.remove()
      }
    }
    val pIter = field.popups.iterator()
    while (pIter.hasNext()) {
      val p = pIter.next()
      p.y -= 0.14f * dt
      p.life -= dt
      if (p.life <= 0f) pIter.remove()
    }
  }

  private fun stepCpu(dt: Float, outEvents: MutableList<ZipperSoundEvent>) {
    val targetZipper = p2Field.zippers.firstOrNull { !it.completed } ?: return
    val minAge =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.42f
        CpuDifficulty.CHALLENGER -> 0.24f
        CpuDifficulty.ACE -> 0.12f
      }
    if (targetZipper.ageSec < minAge) return

    val zipSpeed =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.78f
        CpuDifficulty.CHALLENGER -> 1.18f
        CpuDifficulty.ACE -> 1.65f
      }
    advanceZipperTo(p2Field, targetZipper, targetZipper.progress + zipSpeed * dt, outEvents)
  }

  private fun concludeMatch() {
    val p1 = p1Field.unzippedCount
    val p2 = p2Field.unzippedCount
    winnerIsP1 = p1 >= p2
    val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
    statusBanner =
      when {
        p1 > p2 -> "P1 ZIP CHAMPION ($p1 – $p2)!"
        p2 > p1 -> "$opp ZIP CHAMPION ($p2 – $p1)!"
        else -> "TIEBREAKER — P1 TAKES IT ($p1 EACH)!"
      }
  }

  private fun pointToSegmentDist(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    val lenSq = dx * dx + dy * dy
    if (lenSq <= 0.00001f) return hypot(px - x1, py - y1)
    val t = (((px - x1) * dx + (py - y1) * dy) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (x1 + dx * t), py - (y1 + dy * t))
  }

  private fun buildSnapshot(): ZipperSnapshot =
    ZipperSnapshot(
      variant = settings.variant,
      p1Field = p1Field.toSnapshot(),
      p2Field = p2Field.toSnapshot(),
      timeLeftSec = timeLeftSec,
      timeMaxSec = settings.roundTimeSec.toFloat(),
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}
