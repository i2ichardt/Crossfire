package com.example.frogger

import com.example.model.CpuDifficulty
import com.example.model.FroggerSettings
import com.example.model.FroggerVariant
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

enum class FroggerSoundEvent {
  FROG_HOP,
  FROG_SPLASH,
  PAD_GOAL,
}

enum class FroggerLaneKind {
  GOAL_P1,
  SAFE_BANK,
  RIVER_LOGS,
  HIGHWAY,
}

enum class VehicleKind {
  SPORT_CAR,
  TRUCK,
  RACER,
}

data class FroggerMoverSnapshot(
  val x: Float, // in grid column units [0..COLS]
  val row: Int,
  val width: Float,
  val vx: Float,
  val isLog: Boolean,
  val vehicleKind: VehicleKind,
)

data class FrogSnapshot(
  val x: Float, // fractional column [0..COLS-1]
  val row: Int,
  val facingUp: Boolean,
  val aliveRespawnTimer: Float,
  val hopAnimTimer: Float,
)

data class FroggerGoalPadSnapshot(
  val col: Int,
  val filled: Boolean,
)

data class FroggerSnapshot(
  val variant: FroggerVariant = FroggerVariant.RIVER_AND_ROAD,
  val p1Frog: FrogSnapshot = FrogSnapshot(5f, 11, true, 0f, 0f),
  val p2Frog: FrogSnapshot = FrogSnapshot(5f, 1, false, 0f, 0f),
  val p1GoalPads: List<FroggerGoalPadSnapshot> = emptyList(),
  val p2GoalPads: List<FroggerGoalPadSnapshot> = emptyList(),
  val movers: List<FroggerMoverSnapshot> = emptyList(),
  val p1Scored: Int = 0,
  val p2Scored: Int = 0,
  val targetFrogs: Int = 3,
  val statusBanner: String = "RACE TO THE OPPOSITE LILY PADS!",
  val winnerIsP1: Boolean? = null,
)

private class MutableMover(
  var x: Float,
  val row: Int,
  val width: Float,
  val vx: Float,
  val isLog: Boolean,
  val vehicleKind: VehicleKind,
)

private class MutableFrog(
  var x: Float,
  var row: Int,
  val facingUp: Boolean,
) {
  var respawnTimer: Float = 0f
  var hopTimer: Float = 0f
}

class FroggerEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val COLS = 11
    const val ROWS = 13

    val ROW_KINDS =
      listOf(
        FroggerLaneKind.GOAL_P1,    // 0: P1 top goal lily pads
        FroggerLaneKind.SAFE_BANK,  // 1: P2 start bank
        FroggerLaneKind.RIVER_LOGS, // 2
        FroggerLaneKind.RIVER_LOGS, // 3
        FroggerLaneKind.HIGHWAY,    // 4
        FroggerLaneKind.HIGHWAY,    // 5
        FroggerLaneKind.SAFE_BANK,  // 6: Center median safe zone
        FroggerLaneKind.HIGHWAY,    // 7
        FroggerLaneKind.HIGHWAY,    // 8
        FroggerLaneKind.RIVER_LOGS, // 9
        FroggerLaneKind.RIVER_LOGS, // 10
        FroggerLaneKind.SAFE_BANK,  // 11: P1 start bank
        FroggerLaneKind.GOAL_P1,    // 12: P2 bottom goal lily pads
      )

    fun goalColsForTarget(target: Int): List<Int> =
      if (target >= 5) listOf(1, 3, 5, 7, 9) else listOf(2, 5, 8)
  }

  private var settings = FroggerSettings()
  private var rng = Random(1L)

  private val movers = ArrayList<MutableMover>(36)
  private var p1Frog = MutableFrog(5f, 11, facingUp = true)
  private var p2Frog = MutableFrog(5f, 1, facingUp = false)

  private var goalCols = listOf(2, 5, 8)
  private var p1Filled = BooleanArray(3)
  private var p2Filled = BooleanArray(3)

  private var cpuHopTimer = 0.35f
  private var statusBanner = "HOP TO THE OPPOSITE BANK!"
  private var winnerIsP1: Boolean? = null

  var snapshot: FroggerSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(FroggerSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: FroggerSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    goalCols = goalColsForTarget(newSettings.targetFrogs)
    p1Filled = BooleanArray(goalCols.size)
    p2Filled = BooleanArray(goalCols.size)

    p1Frog = MutableFrog(5f, 11, facingUp = true)
    p2Frog = MutableFrog(5f, 1, facingUp = false)
    cpuHopTimer = computeCpuDelay()
    winnerIsP1 = null

    populateSymmetricLanes(newSettings.variant == FroggerVariant.TURBO_CROSSING)
    statusBanner = "GET ALL ${goalCols.size} FROGS ACROSS FIRST!"
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: FroggerSettings) {
    val resetNeeded = newSettings.variant != settings.variant || newSettings.targetFrogs != settings.targetFrogs
    settings = newSettings
    if (resetNeeded && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  private fun populateSymmetricLanes(turbo: Boolean) {
    movers.clear()
    val mult = if (turbo) 1.42f else 1.0f

    // Symmetric lanes around row 6!
    // River rows: 2 & 10 (Logs right/left), 3 & 9 (Logs opposite)
    spawnLane(row = 2, count = 3, width = 2.6f, vx = 1.45f * mult, isLog = true, VehicleKind.SPORT_CAR)
    spawnLane(row = 10, count = 3, width = 2.6f, vx = -1.45f * mult, isLog = true, VehicleKind.SPORT_CAR)

    spawnLane(row = 3, count = 3, width = 2.2f, vx = -1.90f * mult, isLog = true, VehicleKind.SPORT_CAR)
    spawnLane(row = 9, count = 3, width = 2.2f, vx = 1.90f * mult, isLog = true, VehicleKind.SPORT_CAR)

    // Highway rows: 4 & 8 (Trucks), 5 & 7 (Racers/Cars)
    spawnLane(row = 4, count = 3, width = 1.75f, vx = 2.15f * mult, isLog = false, VehicleKind.TRUCK)
    spawnLane(row = 8, count = 3, width = 1.75f, vx = -2.15f * mult, isLog = false, VehicleKind.TRUCK)

    spawnLane(row = 5, count = 3, width = 1.15f, vx = -2.65f * mult, isLog = false, VehicleKind.RACER)
    spawnLane(row = 7, count = 3, width = 1.15f, vx = 2.65f * mult, isLog = false, VehicleKind.RACER)
  }

  private fun spawnLane(
    row: Int,
    count: Int,
    width: Float,
    vx: Float,
    isLog: Boolean,
    vehicleKind: VehicleKind,
  ) {
    val span = COLS + 4f
    val step = span / count
    val offset = rng.nextFloat() * 1.5f
    for (i in 0 until count) {
      val x = ((i * step + offset) % span) - 2f
      movers.add(MutableMover(x, row, width, vx, isLog, vehicleKind))
    }
  }

  fun hop(
    isP1: Boolean,
    dx: Int,
    dy: Int,
    outEvents: MutableList<FroggerSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null) return false
    val frog = if (isP1) p1Frog else p2Frog
    if (frog.respawnTimer > 0f) return false

    val nextRow = (frog.row + dy).coerceIn(0, ROWS - 1)
    val baseCol = frog.x.roundToInt()
    val nextCol = (baseCol + dx).coerceIn(0, COLS - 1)

    // Check Goal Pad row entry
    if (isP1 && nextRow == 0) {
      val padIdx = findNearestEmptyPad(nextCol, p1Filled) ?: return false
      p1Filled[padIdx] = true
      outEvents.add(FroggerSoundEvent.PAD_GOAL)
      val count = p1Filled.count { it }
      if (count >= goalCols.size) {
        winnerIsP1 = true
        statusBanner = "P1 LANDED ALL ${goalCols.size} FROGS FIRST!"
      } else {
        p1Frog = MutableFrog(5f, 11, facingUp = true)
        statusBanner = "P1 SCORED FROG $count/${goalCols.size}!"
      }
      snapshot = buildSnapshot()
      return true
    }

    if (!isP1 && nextRow == ROWS - 1) {
      val padIdx = findNearestEmptyPad(nextCol, p2Filled) ?: return false
      p2Filled[padIdx] = true
      outEvents.add(FroggerSoundEvent.PAD_GOAL)
      val count = p2Filled.count { it }
      val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      if (count >= goalCols.size) {
        winnerIsP1 = false
        statusBanner = "$opp LANDED ALL ${goalCols.size} FROGS FIRST!"
      } else {
        p2Frog = MutableFrog(5f, 1, facingUp = false)
        statusBanner = "$opp SCORED FROG $count/${goalCols.size}!"
      }
      snapshot = buildSnapshot()
      return true
    }

    // Prevent entering opponent's goal pad row
    if (isP1 && nextRow == ROWS - 1) return false
    if (!isP1 && nextRow == 0) return false

    frog.x = nextCol.toFloat()
    frog.row = nextRow
    frog.hopTimer = 0.14f
    outEvents.add(FroggerSoundEvent.FROG_HOP)

    checkHazardImmediate(isP1, frog, outEvents)
    snapshot = buildSnapshot()
    return true
  }

  private fun findNearestEmptyPad(col: Int, filled: BooleanArray): Int? {
    var bestIdx: Int? = null
    var bestDist = Int.MAX_VALUE
    goalCols.forEachIndexed { idx, padCol ->
      val d = abs(padCol - col)
      if (!filled[idx] && d <= 1 && d < bestDist) {
        bestDist = d
        bestIdx = idx
      }
    }
    return bestIdx
  }

  private fun checkHazardImmediate(
    isP1: Boolean,
    frog: MutableFrog,
    outEvents: MutableList<FroggerSoundEvent>,
  ) {
    val kind = ROW_KINDS[frog.row]
    val cx = frog.x + 0.5f
    if (kind == FroggerLaneKind.HIGHWAY) {
      val hit = movers.any { m -> m.row == frog.row && cx in (m.x - 0.20f)..(m.x + m.width + 0.20f) }
      if (hit) splashFrog(isP1, frog, outEvents)
    } else if (kind == FroggerLaneKind.RIVER_LOGS) {
      val onLog = movers.any { m -> m.row == frog.row && cx in (m.x - 0.15f)..(m.x + m.width + 0.15f) }
      if (!onLog) splashFrog(isP1, frog, outEvents)
    }
  }

  private fun splashFrog(
    isP1: Boolean,
    frog: MutableFrog,
    outEvents: MutableList<FroggerSoundEvent>,
  ) {
    frog.x = 5f
    frog.row = if (isP1) 11 else 1
    frog.respawnTimer = 0.45f
    outEvents.add(FroggerSoundEvent.FROG_SPLASH)
  }

  fun step(dt: Float, outEvents: MutableList<FroggerSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    val span = COLS + 4f
    for (m in movers) {
      m.x += m.vx * dt
      if (m.vx > 0f && m.x > COLS + 2f) {
        m.x -= span
      } else if (m.vx < 0f && m.x + m.width < -2f) {
        m.x += span
      }
    }

    stepFrog(isP1 = true, p1Frog, dt, outEvents)
    stepFrog(isP1 = false, p2Frog, dt, outEvents)

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && p2Frog.respawnTimer <= 0f) {
      cpuHopTimer -= dt
      if (cpuHopTimer <= 0f) {
        cpuHopTimer = computeCpuDelay()
        stepCpuHop(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun stepFrog(
    isP1: Boolean,
    frog: MutableFrog,
    dt: Float,
    outEvents: MutableList<FroggerSoundEvent>,
  ) {
    frog.hopTimer = max(0f, frog.hopTimer - dt)
    if (frog.respawnTimer > 0f) {
      frog.respawnTimer = max(0f, frog.respawnTimer - dt)
      return
    }
    val kind = ROW_KINDS[frog.row]
    val cx = frog.x + 0.5f
    when (kind) {
      FroggerLaneKind.HIGHWAY -> {
        val hit = movers.any { m -> m.row == frog.row && cx in (m.x - 0.18f)..(m.x + m.width + 0.18f) }
        if (hit) splashFrog(isP1, frog, outEvents)
      }
      FroggerLaneKind.RIVER_LOGS -> {
        val log = movers.firstOrNull { m -> m.row == frog.row && cx in (m.x - 0.18f)..(m.x + m.width + 0.18f) }
        if (log == null) {
          splashFrog(isP1, frog, outEvents)
        } else {
          frog.x += log.vx * dt
          if (frog.x < -0.35f || frog.x > COLS - 0.65f) {
            splashFrog(isP1, frog, outEvents)
          }
        }
      }
      else -> Unit
    }
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.52f + rng.nextFloat() * 0.25f
      CpuDifficulty.CHALLENGER -> 0.34f + rng.nextFloat() * 0.15f
      CpuDifficulty.ACE -> 0.21f + rng.nextFloat() * 0.08f
    }

  private fun stepCpuHop(outEvents: MutableList<FroggerSoundEvent>) {
    val curCol = p2Frog.x.roundToInt().coerceIn(0, COLS - 1)
    val curRow = p2Frog.row
    val targetIdx = p2Filled.indexOfFirst { !it }.coerceAtLeast(0)
    val targetCol = goalCols[targetIdx]

    // If at row 11, hop straight into goal row 12 if aligned, or shift toward targetCol
    if (curRow == 11) {
      if (abs(curCol - targetCol) <= 1) {
        hop(isP1 = false, dx = 0, dy = 1, outEvents = outEvents)
      } else {
        val dx = if (targetCol > curCol) 1 else -1
        hop(isP1 = false, dx = dx, dy = 0, outEvents = outEvents)
      }
      return
    }

    val forwardRow = (curRow + 1).coerceAtMost(ROWS - 1)
    if (isCellSafe(curCol, forwardRow)) {
      hop(isP1 = false, dx = 0, dy = 1, outEvents = outEvents)
    } else {
      val prefDx = if (targetCol > curCol) 1 else -1
      val altDx = -prefDx
      val c1 = (curCol + prefDx).coerceIn(0, COLS - 1)
      val c2 = (curCol + altDx).coerceIn(0, COLS - 1)
      if (c1 != curCol && isCellSafe(c1, curRow)) {
        hop(isP1 = false, dx = prefDx, dy = 0, outEvents = outEvents)
      } else if (c2 != curCol && isCellSafe(c2, curRow)) {
        hop(isP1 = false, dx = altDx, dy = 0, outEvents = outEvents)
      }
    }
  }

  private fun isCellSafe(col: Int, row: Int): Boolean {
    val cx = col + 0.5f
    return when (ROW_KINDS[row]) {
      FroggerLaneKind.HIGHWAY ->
        movers.none { m ->
          if (m.row != row) false
          else {
            val futureX = m.x + m.vx * 0.18f
            cx in (futureX - 0.35f)..(futureX + m.width + 0.35f) ||
              cx in (m.x - 0.25f)..(m.x + m.width + 0.25f)
          }
        }
      FroggerLaneKind.RIVER_LOGS ->
        movers.any { m ->
          if (m.row != row) false
          else {
            val futureX = m.x + m.vx * 0.14f
            cx in (futureX + 0.1f)..(futureX + m.width - 0.1f)
          }
        }
      else -> true
    }
  }

  private fun buildSnapshot(): FroggerSnapshot =
    FroggerSnapshot(
      variant = settings.variant,
      p1Frog = FrogSnapshot(p1Frog.x, p1Frog.row, p1Frog.facingUp, p1Frog.respawnTimer, p1Frog.hopTimer),
      p2Frog = FrogSnapshot(p2Frog.x, p2Frog.row, p2Frog.facingUp, p2Frog.respawnTimer, p2Frog.hopTimer),
      p1GoalPads = goalCols.mapIndexed { i, col -> FroggerGoalPadSnapshot(col, p1Filled[i]) },
      p2GoalPads = goalCols.mapIndexed { i, col -> FroggerGoalPadSnapshot(col, p2Filled[i]) },
      movers = movers.map { FroggerMoverSnapshot(it.x, it.row, it.width, it.vx, it.isLog, it.vehicleKind) },
      p1Scored = p1Filled.count { it },
      p2Scored = p2Filled.count { it },
      targetFrogs = goalCols.size,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}
