package com.example.combat

import com.example.model.CpuDifficulty
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class CombatCpuAi {
  companion object {
    private const val CELL = 0.02f
    private const val GRID_W = 50 // 1.00 / 0.02
    private const val GRID_H = 64 // 1.28 / 0.02
  }

  private var fireDelaySec = 0f
  private var navTimerSec = 0f
  private var cachedTargetAngle: Float? = null

  // Stuck detection & recovery
  private var stuckCheckTimerSec = 0f
  private var lastCheckX = 0f
  private var lastCheckY = 0f
  private var unstickTimerSec = 0f
  private var unstickAngle = 0f

  // Grid navigation cache
  private var cachedWallsRef: List<WallRect>? = null
  private var cachedWallsSize = -1
  private val blocked = BooleanArray(GRID_W * GRID_H)
  private val nextCell = IntArray(GRID_W * GRID_H)
  private var lastGoalCell = -1

  var statusLabel: String = "PATROL"
    private set

  fun reset() {
    fireDelaySec = 0f
    navTimerSec = 0f
    cachedTargetAngle = null
    stuckCheckTimerSec = 0f
    lastCheckX = 0f
    lastCheckY = 0f
    unstickTimerSec = 0f
    unstickAngle = 0f
    lastGoalCell = -1
    statusLabel = "PATROL"
  }

  fun update(
    engine: CombatEngine,
    difficulty: CpuDifficulty,
    ricochetEnabled: Boolean,
    dt: Float,
    events: MutableList<CombatSoundEvent>,
  ) {
    val cpu = engine.p2Tank
    val target = engine.p1Tank
    if (cpu.hitSpinSec > 0f || target.hitSpinSec > 0f) {
      engine.setStickInput(isP1 = false, localX = 0f, localY = 0f, mag = 0f)
      unstickTimerSec = 0f
      stuckCheckTimerSec = 0f
      statusLabel = "STANDBY"
      return
    }

    fireDelaySec = (fireDelaySec - dt).coerceAtLeast(0f)
    navTimerSec = (navTimerSec - dt).coerceAtLeast(0f)

    // Rebuild walkability grid if maze changed
    if (cachedWallsRef !== engine.walls || cachedWallsSize != engine.walls.size) {
      rebuildWalkabilityGrid(engine.walls)
      cachedWallsRef = engine.walls
      cachedWallsSize = engine.walls.size
      lastGoalCell = -1
    }

    // Track progress to detect if pinned against a wall or corner
    stuckCheckTimerSec += dt
    if (lastCheckX == 0f && lastCheckY == 0f) {
      lastCheckX = cpu.x
      lastCheckY = cpu.y
    } else if (stuckCheckTimerSec >= 0.45f) {
      val moved = hypot(cpu.x - lastCheckX, cpu.y - lastCheckY)
      lastCheckX = cpu.x
      lastCheckY = cpu.y
      stuckCheckTimerSec = 0f
      if (moved < 0.014f && unstickTimerSec <= 0f) {
        unstickTimerSec = 0.70f
        unstickAngle = pickBestOpenAngle(cpu.x, cpu.y, cpu.angleRad, engine.walls)
      }
    }

    val dx = target.x - cpu.x
    val dy = target.y - cpu.y
    val distToTarget = hypot(dx, dy).coerceAtLeast(0.01f)
    val directAngle = atan2(dx, -dy)
    val hasClearLos = hasClearTankSight(cpu.x, cpu.y, target.x, target.y, engine.walls)

    var desiredAngle: Float
    var driveMag = 0.94f

    if (unstickTimerSec > 0f) {
      unstickTimerSec -= dt
      statusLabel = "UNSTICK"
      desiredAngle = unstickAngle
      driveMag = 1.0f
    } else if (hasClearLos && distToTarget < 0.48f) {
      statusLabel = "LOCKED"
      desiredAngle = directAngle
      driveMag = if (distToTarget < 0.24f) 0.40f else 0.82f
    } else {
      // Follow 8-directional BFS flow field around maze walls
      if (navTimerSec <= 0f || cachedTargetAngle == null) {
        navTimerSec = 0.16f
        cachedTargetAngle = computeBfsDirection(cpu.x, cpu.y, target.x, target.y)
      }
      desiredAngle = cachedTargetAngle ?: directAngle
      statusLabel = if (hasClearLos) "LOCKED" else "NAVIGATE"

      // Blend whisker clearance only if an obstacle is immediately touching front arc
      val forwardClear = sweepClearance(cpu.x, cpu.y, desiredAngle, engine.walls)
      if (forwardClear < 0.065f) {
        val leftAngle = desiredAngle - 0.55f
        val rightAngle = desiredAngle + 0.55f
        val leftClear = sweepClearance(cpu.x, cpu.y, leftAngle, engine.walls)
        val rightClear = sweepClearance(cpu.x, cpu.y, rightAngle, engine.walls)
        desiredAngle = if (leftClear >= rightClear) leftAngle else rightAngle
      }
    }

    // Dodge incoming enemy shells on Challenger & Ace only if dodge direction is open
    if (difficulty != CpuDifficulty.ROOKIE && unstickTimerSec <= 0f) {
      val incoming =
        engine.shells.firstOrNull { s ->
          s.ownerIsP1 && hypot(s.x - cpu.x, s.y - cpu.y) < 0.26f
        }
      if (incoming != null) {
        val perpA = atan2(incoming.vx, -incoming.vy) + PI.toFloat() * 0.5f
        val perpB = perpA + PI.toFloat()
        val clearA = sweepClearance(cpu.x, cpu.y, perpA, engine.walls)
        val clearB = sweepClearance(cpu.x, cpu.y, perpB, engine.walls)
        if (maxOf(clearA, clearB) > 0.10f) {
          statusLabel = "EVADE"
          desiredAngle = if (clearA >= clearB) perpA else perpB
          driveMag = 1.0f
        }
      }
    }

    // Convert desired world direction into P2's rotated local stick vector (local = -world)
    val wx = sin(desiredAngle)
    val wy = -cos(desiredAngle)
    engine.setStickInput(isP1 = false, localX = -wx, localY = -wy, mag = driveMag)

    // Decide whether to fire
    val angleErr = abs(normalizeAngle(directAngle - cpu.angleRad))
    val fireThreshold =
      when (difficulty) {
        CpuDifficulty.ROOKIE -> 0.35f
        CpuDifficulty.CHALLENGER -> 0.22f
        CpuDifficulty.ACE -> 0.14f
      }

    val forwardShotClear = rayWallDistance(cpu.x, cpu.y, cpu.angleRad, engine.walls)
    val shouldFireDirect = hasClearLos && angleErr < fireThreshold
    val shouldFireBank =
      ricochetEnabled &&
        difficulty == CpuDifficulty.ACE &&
        !hasClearLos &&
        angleErr < 0.55f &&
        forwardShotClear > 0.16f

    if ((shouldFireDirect || shouldFireBank) && fireDelaySec <= 0f) {
      if (engine.tryFire(isP1 = false, events = events)) {
        fireDelaySec =
          when (difficulty) {
            CpuDifficulty.ROOKIE -> 0.65f + Random.nextFloat() * 0.45f
            CpuDifficulty.CHALLENGER -> 0.36f + Random.nextFloat() * 0.22f
            CpuDifficulty.ACE -> 0.28f
          }
      }
    }
  }

  private fun rebuildWalkabilityGrid(walls: List<WallRect>) {
    val pad = CombatGeometry.TANK_RADIUS + 0.005f
    for (gy in 0 until GRID_H) {
      val wy = (gy + 0.5f) * CELL
      for (gx in 0 until GRID_W) {
        val wx = (gx + 0.5f) * CELL
        var hit = false
        for (w in walls) {
          val cx = wx.coerceIn(w.left, w.right)
          val cy = wy.coerceIn(w.top, w.bottom)
          val dx = wx - cx
          val dy = wy - cy
          if (dx * dx + dy * dy < pad * pad) {
            hit = true
            break
          }
        }
        blocked[gy * GRID_W + gx] = hit
      }
    }
  }

  private fun computeBfsDirection(sx: Float, sy: Float, tx: Float, ty: Float): Float? {
    val startCell = nearestWalkableCell(sx, sy) ?: return null
    val goalCell = nearestWalkableCell(tx, ty) ?: return null

    if (goalCell != lastGoalCell) {
      // Run BFS backward from goalCell so every cell stores `nextCell` pointing toward goal
      nextCell.fill(-1)
      val queue = IntArray(GRID_W * GRID_H)
      var head = 0
      var tail = 0
      nextCell[goalCell] = goalCell
      queue[tail++] = goalCell

      val dirs = intArrayOf(0, -1, 0, 1, -1, 0, 1, 0, -1, -1, 1, -1, -1, 1, 1, 1)
      while (head < tail) {
        val curr = queue[head++]
        val cx = curr % GRID_W
        val cy = curr / GRID_W
        var i = 0
        while (i < dirs.size) {
          val dx = dirs[i]
          val dy = dirs[i + 1]
          i += 2
          val nx = cx + dx
          val ny = cy + dy
          if (nx !in 0 until GRID_W || ny !in 0 until GRID_H) continue
          val nIdx = ny * GRID_W + nx
          if (blocked[nIdx] || nextCell[nIdx] != -1) continue
          if (dx != 0 && dy != 0) {
            if (blocked[cy * GRID_W + nx] || blocked[ny * GRID_W + cx]) continue
          }
          nextCell[nIdx] = curr
          queue[tail++] = nIdx
        }
      }
      lastGoalCell = goalCell
    }

    if (nextCell[startCell] == -1) return null

    // Look 3 steps ahead along the shortest path for smooth corner rounding
    var hop = startCell
    repeat(3) {
      val next = nextCell[hop]
      if (next != -1 && next != hop) hop = next
    }
    val wx = (hop % GRID_W + 0.5f) * CELL
    val wy = (hop / GRID_W + 0.5f) * CELL
    return atan2(wx - sx, -(wy - sy))
  }

  private fun nearestWalkableCell(wx: Float, wy: Float): Int? {
    val gx0 = (wx / CELL).toInt().coerceIn(0, GRID_W - 1)
    val gy0 = (wy / CELL).toInt().coerceIn(0, GRID_H - 1)
    val idx0 = gy0 * GRID_W + gx0
    if (!blocked[idx0]) return idx0
    for (r in 1..4) {
      for (dy in -r..r) {
        for (dx in -r..r) {
          val nx = gx0 + dx
          val ny = gy0 + dy
          if (nx in 0 until GRID_W && ny in 0 until GRID_H) {
            val idx = ny * GRID_W + nx
            if (!blocked[idx]) return idx
          }
        }
      }
    }
    return null
  }

  private fun pickBestOpenAngle(ox: Float, oy: Float, currentAngle: Float, walls: List<WallRect>): Float {
    var bestAngle = currentAngle + PI.toFloat() * 0.75f
    var bestScore = -1f
    for (k in 0 until 12) {
      val ang = currentAngle + (k.toFloat() / 12f) * 2f * PI.toFloat()
      val clear = sweepClearance(ox, oy, ang, walls)
      // Slight preference for turning away from current stuck heading
      val turnBonus = abs(normalizeAngle(ang - currentAngle)) * 0.02f
      val score = clear + turnBonus + Random.nextFloat() * 0.015f
      if (score > bestScore) {
        bestScore = score
        bestAngle = ang
      }
    }
    return bestAngle
  }

  private fun sweepClearance(ox: Float, oy: Float, angleRad: Float, walls: List<WallRect>): Float {
    val dx = sin(angleRad)
    val dy = -cos(angleRad)
    val pad = CombatGeometry.TANK_RADIUS + 0.004f
    val step = 0.02f
    var dist = step
    while (dist <= 0.30f) {
      val px = ox + dx * dist
      val py = oy + dy * dist
      for (w in walls) {
        val cx = px.coerceIn(w.left, w.right)
        val cy = py.coerceIn(w.top, w.bottom)
        val ddx = px - cx
        val ddy = py - cy
        if (ddx * ddx + ddy * ddy < pad * pad) {
          return dist
        }
      }
      dist += step
    }
    return 0.30f
  }

  private fun hasClearTankSight(
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    walls: List<WallRect>,
  ): Boolean {
    val steps = 18
    for (i in 1 until steps) {
      val t = i.toFloat() / steps.toFloat()
      val px = x1 + (x2 - x1) * t
      val py = y1 + (y2 - y1) * t
      for (w in walls) {
        if (px >= w.left && px <= w.right && py >= w.top && py <= w.bottom) {
          return false
        }
      }
    }
    return true
  }

  private fun rayWallDistance(
    ox: Float,
    oy: Float,
    angleRad: Float,
    walls: List<WallRect>,
  ): Float {
    val dx = sin(angleRad)
    val dy = -cos(angleRad)
    val step = 0.025f
    var dist = step
    while (dist <= 0.30f) {
      val px = ox + dx * dist
      val py = oy + dy * dist
      for (w in walls) {
        if (px >= w.left && px <= w.right && py >= w.top && py <= w.bottom) {
          return dist
        }
      }
      dist += step
    }
    return 0.30f
  }

  private fun normalizeAngle(rad: Float): Float {
    var a = rad
    while (a > PI.toFloat()) a -= 2f * PI.toFloat()
    while (a < -PI.toFloat()) a += 2f * PI.toFloat()
    return a
  }
}
