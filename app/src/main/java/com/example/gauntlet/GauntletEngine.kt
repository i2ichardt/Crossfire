package com.example.gauntlet

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.GauntletCourseVariant
import com.example.model.GauntletSettings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class GauntletSoundEvent {
  STEPPED_OFF,
  KNOCKED_OFF,
  FINISHED_COURSE,
}

data class MazeSegment(
  val left: Float,
  val top: Float,
  val right: Float,
  val bottom: Float,
)

data class CoursePoint(
  val x: Float,
  val y: Float,
)

enum class HazardKind {
  SLIDER,
  PENDULUM,
  SPINNER,
}

data class MazeHazardSnapshot(
  val kind: HazardKind,
  val x: Float,
  val y: Float,
  val x2: Float,
  val y2: Float,
  val radius: Float,
)

data class GauntletRunnerSnapshot(
  val x: Float,
  val y: Float,
  val progress: Float,
  val bestProgress: Float,
  val fallsCount: Int,
  val flashTimer: Float,
  val flashLabel: String,
  val finished: Boolean,
)

data class GauntletSnapshot(
  val p1: GauntletRunnerSnapshot = GauntletRunnerSnapshot(0.12f, 0.36f, 0f, 0f, 0, 0f, "", false),
  val p2: GauntletRunnerSnapshot = GauntletRunnerSnapshot(0.12f, 0.36f, 0f, 0f, 0, 0f, "", false),
  val segments: List<MazeSegment> = emptyList(),
  val hazards: List<MazeHazardSnapshot> = emptyList(),
  val finishX: Float = 1.56f,
  val finishY: Float = 0.36f,
  val finishRadius: Float = 0.068f,
  val timeLeftSec: Float = 45f,
  val timeMaxSec: Float = 45f,
  val totalResets: Int = 0,
  val winnerIsP1: Boolean? = null,
  val finishReason: String = "",
)

class GauntletEngine(initialSettings: GauntletSettings = GauntletSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val WORLD_W = 1.72f
    const val WORLD_H = 0.72f
    const val START_X = 0.12f
    const val START_Y = 0.36f
    const val FINISH_X = 1.58f
    const val FINISH_Y = 0.36f
    const val FINISH_RADIUS = 0.065f
    const val PLAYER_RADIUS = 0.025f
    const val WALK_SPEED = 0.36f
  }

  private data class MutableHazard(
    val kind: HazardKind,
    val baseX: Float,
    val baseY: Float,
    val rangeX: Float,
    val rangeY: Float,
    val armLen: Float,
    val radius: Float,
    val speed: Float,
    var phase: Float,
    var curX: Float = baseX,
    var curY: Float = baseY,
    var curX2: Float = baseX,
    var curY2: Float = baseY,
  )

  private class RunnerState {
    var x = START_X
    var y = START_Y
    var stickX = 0f
    var stickY = 0f
    var progress = 0f
    var bestProgress = 0f
    var fallsCount = 0
    var flashTimer = 0f
    var flashLabel = ""
    var finished = false
    var cpuWaypointIdx = 1
    var cpuJitter = 0f

    fun resetToStart(label: String) {
      x = START_X
      y = START_Y
      progress = 0f
      fallsCount++
      flashTimer = 0.75f
      flashLabel = label
      cpuWaypointIdx = 1
    }
  }

  private var settings = initialSettings
  private val p1 = RunnerState()
  private val p2 = RunnerState()
  private val segments = ArrayList<MazeSegment>(18)
  private val waypoints = ArrayList<CoursePoint>(12)
  private val hazards = ArrayList<MutableHazard>(12)

  private var timeLeftSec = 45f
  private var totalResets = 0
  private var winnerIsP1: Boolean? = null
  private var finishReason = ""
  private var rng = Random(System.nanoTime())

  var snapshot: GauntletSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: GauntletSettings) {
    val variantChanged = newSettings.variant != settings.variant
    settings = newSettings
    if (variantChanged && winnerIsP1 == null) {
      generateCourse()
      p1.resetToStart("")
      p1.fallsCount = 0
      p2.resetToStart("")
      p2.fallsCount = 0
    }
    publish()
  }

  fun resetMatch(newSettings: GauntletSettings = settings) {
    settings = newSettings
    rng = Random(System.nanoTime())
    timeLeftSec = settings.roundTimeSec.toFloat()
    totalResets = 0
    winnerIsP1 = null
    finishReason = ""
    generateCourse()
    resetRunnerFresh(p1)
    resetRunnerFresh(p2)
    updateHazards(0f)
    publish()
  }

  private fun resetRunnerFresh(r: RunnerState) {
    r.x = START_X
    r.y = START_Y
    r.stickX = 0f
    r.stickY = 0f
    r.progress = 0f
    r.bestProgress = 0f
    r.fallsCount = 0
    r.flashTimer = 0f
    r.flashLabel = ""
    r.finished = false
    r.cpuWaypointIdx = 1
    r.cpuJitter = 0f
  }

  private fun generateCourse() {
    segments.clear()
    waypoints.clear()
    hazards.clear()

    val halfW =
      when (settings.variant) {
        GauntletCourseVariant.SERPENTINE -> 0.056f
        GauntletCourseVariant.CATWALK -> 0.042f
        GauntletCourseVariant.BLITZ_GAUNTLET -> 0.049f
      }

    // Start & Finish pads
    segments.add(MazeSegment(START_X - 0.075f, START_Y - 0.09f, START_X + 0.075f, START_Y + 0.09f))

    val pts = ArrayList<CoursePoint>()
    pts.add(CoursePoint(START_X, START_Y))

    val cols = listOf(0.32f, 0.56f, 0.80f, 1.06f, 1.32f)
    var curY = START_Y
    for ((idx, cx) in cols.withIndex()) {
      pts.add(CoursePoint(cx, curY))
      val nextY =
        if (idx == cols.lastIndex) {
          FINISH_Y
        } else {
          val goUp = if (idx % 2 == 0) rng.nextBoolean() || curY > 0.42f else curY > 0.36f
          val rawY = if (goUp) 0.14f + rng.nextFloat() * 0.12f else 0.46f + rng.nextFloat() * 0.12f
          rawY.coerceIn(0.13f, WORLD_H - 0.13f)
        }
      if (abs(nextY - curY) > 0.05f) {
        pts.add(CoursePoint(cx, nextY))
        curY = nextY
      }
    }
    pts.add(CoursePoint(FINISH_X, FINISH_Y))
    waypoints.addAll(pts)

    // Convert consecutive waypoints into connected axis-aligned walkway segments
    for (i in 0 until pts.lastIndex) {
      val a = pts[i]
      val b = pts[i + 1]
      val l = min(a.x, b.x) - halfW
      val r = max(a.x, b.x) + halfW
      val t = min(a.y, b.y) - halfW
      val bot = max(a.y, b.y) + halfW
      segments.add(MazeSegment(l, t, r, bot))
    }

    // Add optional dead-end / shortcut hazard island in Blitz mode
    if (settings.variant == GauntletCourseVariant.BLITZ_GAUNTLET) {
      val midX = 0.80f
      segments.add(MazeSegment(midX - 0.08f, 0.24f, midX + 0.08f, 0.48f))
    }

    // Finish pad
    segments.add(MazeSegment(FINISH_X - 0.075f, FINISH_Y - 0.09f, FINISH_X + 0.075f, FINISH_Y + 0.09f))

    // Spawn hazards along middle corridors (skipping safe Start & Finish pads)
    val speedMult =
      when (settings.variant) {
        GauntletCourseVariant.SERPENTINE -> 1.0f
        GauntletCourseVariant.CATWALK -> 1.15f
        GauntletCourseVariant.BLITZ_GAUNTLET -> 1.32f
      }
    val sliderPositions = listOf(0.42f, 0.68f, 0.94f, 1.20f, 1.44f)
    for ((idx, hx) in sliderPositions.withIndex()) {
      // Find a waypoint Y near hx
      val nearest = pts.minByOrNull { abs(it.x - hx) } ?: CoursePoint(hx, 0.36f)
      val kind =
        when {
          idx % 3 == 0 -> HazardKind.PENDULUM
          idx % 3 == 1 -> HazardKind.SLIDER
          settings.variant == GauntletCourseVariant.BLITZ_GAUNTLET -> HazardKind.SPINNER
          else -> HazardKind.SLIDER
        }
      when (kind) {
        HazardKind.SLIDER -> {
          hazards.add(
            MutableHazard(
              kind = HazardKind.SLIDER,
              baseX = hx,
              baseY = nearest.y.coerceIn(0.20f, WORLD_H - 0.20f),
              rangeX = 0.0f,
              rangeY = 0.13f,
              armLen = 0f,
              radius = 0.028f,
              speed = (2.1f + (idx % 2) * 0.6f) * speedMult,
              phase = idx * 1.3f,
            ),
          )
        }
        HazardKind.PENDULUM -> {
          hazards.add(
            MutableHazard(
              kind = HazardKind.PENDULUM,
              baseX = hx,
              baseY = nearest.y,
              rangeX = 0f,
              rangeY = 0f,
              armLen = 0.12f,
              radius = 0.022f,
              speed = (2.4f + idx * 0.2f) * speedMult,
              phase = idx * 0.9f,
            ),
          )
        }
        HazardKind.SPINNER -> {
          hazards.add(
            MutableHazard(
              kind = HazardKind.SPINNER,
              baseX = hx,
              baseY = nearest.y,
              rangeX = 0f,
              rangeY = 0f,
              armLen = 0.11f,
              radius = 0.018f,
              speed = 2.8f * speedMult,
              phase = idx * 1.1f,
            ),
          )
        }
      }
    }
  }

  fun setStick(isP1: Boolean, dx: Float, dy: Float) {
    val mag = hypot(dx, dy)
    val nx = if (mag > 1f) dx / mag else dx
    val ny = if (mag > 1f) dy / mag else dy
    if (isP1) {
      p1.stickX = nx
      p1.stickY = ny
    } else {
      p2.stickX = nx
      p2.stickY = ny
    }
  }

  private fun isInsideMaze(x: Float, y: Float): Boolean {
    for (s in segments) {
      if (x >= s.left && x <= s.right && y >= s.top && y <= s.bottom) return true
    }
    return false
  }

  private fun distToSegment(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
    val vx = bx - ax
    val vy = by - ay
    val lenSq = vx * vx + vy * vy
    if (lenSq < 0.00001f) return hypot(px - ax, py - ay)
    val t = (((px - ax) * vx + (py - ay) * vy) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (ax + vx * t), py - (ay + vy * t))
  }

  private fun updateHazards(dt: Float) {
    for (h in hazards) {
      h.phase += h.speed * dt
      when (h.kind) {
        HazardKind.SLIDER -> {
          h.curX = h.baseX + sin(h.phase) * h.rangeX
          h.curY = h.baseY + sin(h.phase) * h.rangeY
          h.curX2 = h.curX
          h.curY2 = h.curY
        }
        HazardKind.PENDULUM -> {
          val ang = sin(h.phase) * (PI.toFloat() * 0.48f)
          h.curX = h.baseX
          h.curY = h.baseY - 0.12f
          h.curX2 = h.curX + sin(ang) * h.armLen
          h.curY2 = h.curY + cos(ang) * h.armLen
        }
        HazardKind.SPINNER -> {
          val c = cos(h.phase) * h.armLen
          val s = sin(h.phase) * h.armLen
          h.curX = h.baseX - c
          h.curY = h.baseY - s
          h.curX2 = h.baseX + c
          h.curY2 = h.baseY + s
        }
      }
    }
  }

  private fun hitsAnyHazard(x: Float, y: Float): Boolean {
    for (h in hazards) {
      when (h.kind) {
        HazardKind.SLIDER -> {
          if (hypot(x - h.curX, y - h.curY) < PLAYER_RADIUS + h.radius) return true
        }
        HazardKind.PENDULUM -> {
          // Ball + arm bar check
          if (hypot(x - h.curX2, y - h.curY2) < PLAYER_RADIUS + h.radius * 1.15f) return true
          if (distToSegment(x, y, h.curX, h.curY, h.curX2, h.curY2) < PLAYER_RADIUS + h.radius * 0.55f) return true
        }
        HazardKind.SPINNER -> {
          if (distToSegment(x, y, h.curX, h.curY, h.curX2, h.curY2) < PLAYER_RADIUS + h.radius) return true
        }
      }
    }
    return false
  }

  private fun updateCpuControl(dt: Float) {
    if (waypoints.isEmpty()) return
    val idx = p2.cpuWaypointIdx.coerceIn(0, waypoints.lastIndex)
    val wp = waypoints[idx]
    val dx = wp.x - p2.x
    val dy = wp.y - p2.y
    val d = hypot(dx, dy)
    if (d < 0.032f && idx < waypoints.lastIndex) {
      p2.cpuWaypointIdx++
    }

    // Look slightly ahead for oncoming hazards; pause or slow on higher CPU difficulties
    val lookX = p2.x + (if (d > 0.001f) dx / d else 1f) * 0.075f
    val lookY = p2.y + (if (d > 0.001f) dy / d else 0f) * 0.075f
    val dangerAhead = hitsAnyHazard(lookX, lookY)
    val cautionRate =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.45f
        CpuDifficulty.CHALLENGER -> 0.80f
        CpuDifficulty.ACE -> 0.98f
      }
    val shouldPause = dangerAhead && rng.nextFloat() < cautionRate

    p2.cpuJitter += dt * 4.5f
    val jitterAmt =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.24f
        CpuDifficulty.CHALLENGER -> 0.10f
        CpuDifficulty.ACE -> 0.03f
      }
    val speedScale =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.72f
        CpuDifficulty.CHALLENGER -> 0.86f
        CpuDifficulty.ACE -> 0.98f
      }

    if (shouldPause || d < 0.005f) {
      p2.stickX = 0f
      p2.stickY = 0f
    } else {
      val vx = (dx / d) * speedScale + sin(p2.cpuJitter) * jitterAmt
      val vy = (dy / d) * speedScale + cos(p2.cpuJitter * 1.3f) * jitterAmt
      val mag = hypot(vx, vy).coerceAtLeast(1f)
      p2.stickX = vx / mag
      p2.stickY = vy / mag
    }
  }

  private fun stepRunner(r: RunnerState, dt: Float, events: MutableList<GauntletSoundEvent>) {
    r.flashTimer = (r.flashTimer - dt).coerceAtLeast(0f)
    r.x = (r.x + r.stickX * WALK_SPEED * dt).coerceIn(0.03f, WORLD_W - 0.03f)
    r.y = (r.y + r.stickY * WALK_SPEED * dt).coerceIn(0.03f, WORLD_H - 0.03f)

    // Check finish zone first
    if (hypot(r.x - FINISH_X, r.y - FINISH_Y) <= FINISH_RADIUS) {
      r.progress = 1f
      r.bestProgress = 1f
      r.finished = true
      events.add(GauntletSoundEvent.FINISHED_COURSE)
      return
    }

    // Check stepped off path!
    if (!isInsideMaze(r.x, r.y)) {
      totalResets++
      r.resetToStart("FELL OFF PATH!")
      events.add(GauntletSoundEvent.STEPPED_OFF)
      return
    }

    // Check obstacle collision!
    if (hitsAnyHazard(r.x, r.y)) {
      totalResets++
      r.resetToStart("KNOCKED OFF!")
      events.add(GauntletSoundEvent.KNOCKED_OFF)
      return
    }

    val p = ((r.x - START_X) / (FINISH_X - START_X)).coerceIn(0f, 0.99f)
    r.progress = p
    if (p > r.bestProgress) r.bestProgress = p
  }

  fun step(dt: Float, events: MutableList<GauntletSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    timeLeftSec = (timeLeftSec - dt).coerceAtLeast(0f)
    updateHazards(dt)

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      updateCpuControl(dt)
    }

    stepRunner(p1, dt, events)
    if (!p1.finished) {
      stepRunner(p2, dt, events)
    }

    if (p1.finished) {
      winnerIsP1 = true
      finishReason = "P1 FINISHED THE GAUNTLET!"
    } else if (p2.finished) {
      winnerIsP1 = false
      val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      finishReason = "$opp FINISHED THE GAUNTLET!"
    } else if (timeLeftSec <= 0f) {
      // Time expired: furthest player wins (tie-breaker: best progress, then fewer falls)
      val p1Key = p1.progress * 1000f + p1.bestProgress * 10f - p1.fallsCount * 0.01f
      val p2Key = p2.progress * 1000f + p2.bestProgress * 10f - p2.fallsCount * 0.01f
      winnerIsP1 = p1Key >= p2Key
      val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      finishReason =
        if (winnerIsP1 == true) {
          "TIME UP — P1 FURTHEST (${(p1.progress * 100).toInt()}% vs ${(p2.progress * 100).toInt()}%)!"
        } else {
          "TIME UP — $opp FURTHEST (${(p2.progress * 100).toInt()}% vs ${(p1.progress * 100).toInt()}%)!"
        }
    }

    publish()
    return winnerIsP1 != null
  }

  private fun buildSnapshot(): GauntletSnapshot =
    GauntletSnapshot(
      p1 =
        GauntletRunnerSnapshot(
          x = p1.x,
          y = p1.y,
          progress = p1.progress,
          bestProgress = p1.bestProgress,
          fallsCount = p1.fallsCount,
          flashTimer = p1.flashTimer,
          flashLabel = p1.flashLabel,
          finished = p1.finished,
        ),
      p2 =
        GauntletRunnerSnapshot(
          x = p2.x,
          y = p2.y,
          progress = p2.progress,
          bestProgress = p2.bestProgress,
          fallsCount = p2.fallsCount,
          flashTimer = p2.flashTimer,
          flashLabel = p2.flashLabel,
          finished = p2.finished,
        ),
      segments = segments.toList(),
      hazards =
        hazards.map {
          MazeHazardSnapshot(
            kind = it.kind,
            x = it.curX,
            y = it.curY,
            x2 = it.curX2,
            y2 = it.curY2,
            radius = it.radius,
          )
        },
      finishX = FINISH_X,
      finishY = FINISH_Y,
      finishRadius = FINISH_RADIUS,
      timeLeftSec = timeLeftSec,
      timeMaxSec = settings.roundTimeSec.toFloat(),
      totalResets = totalResets,
      winnerIsP1 = winnerIsP1,
      finishReason = finishReason,
    )

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
