package com.example.lawnmower

import com.example.model.GameMode
import com.example.model.LawnMowerSettings
import com.example.model.LawnMowerVariant
import com.example.model.LawnYardLayout
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class LawnMowerSoundEvent {
  MOW_SWATH,
  TURBO_PICKUP,
  OBSTACLE_BUMP,
  COOP_CLEAR,
}

data class MowerSnapshot(
  val x: Float,
  val y: Float,
  val angleRad: Float,
  val turboSec: Float,
  val tilesMowed: Int,
  val bladePhase: Float,
)

data class FuelCanSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
)

data class GrassParticle(
  val x: Float,
  val y: Float,
  val alpha: Float,
  val isP1: Boolean,
)

data class LawnMowerSnapshot(
  val cols: Int = LawnMowerEngine.COLS,
  val rows: Int = LawnMowerEngine.ROWS,
  val grid: ByteArray = ByteArray(LawnMowerEngine.COLS * LawnMowerEngine.ROWS), // -1=obstacle, 0=tall, 1=p1, 2=p2
  val p1: MowerSnapshot = MowerSnapshot(0.5f, 1.25f, -1.57f, 0f, 0, 0f),
  val p2: MowerSnapshot = MowerSnapshot(0.5f, 0.25f, 1.57f, 0f, 0, 0f),
  val fuelCans: List<FuelCanSnapshot> = emptyList(),
  val particles: List<GrassParticle> = emptyList(),
  val totalMowable: Int = 1,
  val p1Mowed: Int = 0,
  val p2Mowed: Int = 0,
  val totalMowedPct: Int = 0,
  val coopTargetPct: Int = 96,
  val timeRemainingSec: Float = 60f,
  val isCoop: Boolean = false,
  val coopVictory: Boolean? = null, // non-null when Co-op ends
  val winnerIsP1: Boolean? = null, // non-null when Competitive has winner
  val matchEndedTie: Boolean = false,
  val statusBanner: String = "MOW THE MOST GRASS!",
)

private class MutableMower(val isP1: Boolean) {
  var x = 0.5f
  var y = 0.75f
  var angleRad = if (isP1) -1.5708f else 1.5708f
  var inputX = 0f
  var inputY = 0f
  var turboSec = 0f
  var tilesMowed = 0
  var bladePhase = 0f
  var cpuTargetCol = -1
  var cpuTargetRow = -1
  var cpuRetargetTimer = 0f

  fun toSnapshot(): MowerSnapshot = MowerSnapshot(x, y, angleRad, turboSec, tilesMowed, bladePhase)
}

private class MutableParticle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var life: Float,
  val isP1: Boolean,
)

class LawnMowerEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val WORLD_W = 1.0f
    const val WORLD_H = 1.38f
    const val COLS = 24
    const val ROWS = 33
    const val CELL_W = WORLD_W / COLS
    const val CELL_H = WORLD_H / ROWS
    const val MOWER_RADIUS = 0.036f
    const val BASE_SPEED = 0.34f
    const val TURBO_SPEED = 0.52f
    const val COOP_TARGET_PCT = 96
    const val COMPETITIVE_WIN_PCT = 51

    const val TILE_OBSTACLE: Byte = -1
    const val TILE_TALL: Byte = 0
    const val TILE_P1: Byte = 1
    const val TILE_P2: Byte = 2
  }

  private var settings = LawnMowerSettings()
  private var rng = Random(1L)

  private val grid = ByteArray(COLS * ROWS)
  private val p1 = MutableMower(isP1 = true)
  private val p2 = MutableMower(isP1 = false)
  private val fuelCans = ArrayList<FuelCanSnapshot>(3)
  private val particles = ArrayList<MutableParticle>(48)

  private var nextFuelId = 1
  private var fuelSpawnTimer = 6f
  private var totalMowable = 1
  private var timeRemainingSec = 60f
  private var mowSoundCooldown = 0f
  private var bumpCooldown = 0f
  private var statusBanner = "MOW THE MOST GRASS!"
  private var coopVictory: Boolean? = null
  private var winnerIsP1: Boolean? = null
  private var matchEndedTie = false

  var snapshot: LawnMowerSnapshot = LawnMowerSnapshot()
    private set

  init {
    resetMatch(LawnMowerSettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: LawnMowerSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: LawnMowerSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    grid.fill(TILE_TALL)
    applyObstacles(settings.layout)

    totalMowable = grid.count { it == TILE_TALL }.coerceAtLeast(1)
    p1.apply {
      x = 0.50f; y = WORLD_H - 0.14f; angleRad = -1.5708f
      inputX = 0f; inputY = 0f; turboSec = 0f; tilesMowed = 0; bladePhase = 0f
      cpuTargetCol = -1; cpuTargetRow = -1; cpuRetargetTimer = 0f
    }
    p2.apply {
      x = 0.50f; y = 0.14f; angleRad = 1.5708f
      inputX = 0f; inputY = 0f; turboSec = 0f; tilesMowed = 0; bladePhase = 0f
      cpuTargetCol = -1; cpuTargetRow = -1; cpuRetargetTimer = 0f
    }
    fuelCans.clear()
    particles.clear()
    nextFuelId = 1
    fuelSpawnTimer = 5.5f
    timeRemainingSec = settings.timeLimitSec.toFloat()
    mowSoundCooldown = 0f
    bumpCooldown = 0f
    coopVictory = null
    winnerIsP1 = null
    matchEndedTie = false
    statusBanner =
      if (settings.variant == LawnMowerVariant.COOP_YARD_BLITZ) {
        "CO-OP: MOW $COOP_TARGET_PCT% BEFORE TIME RUNS OUT!"
      } else {
        "COMPETITIVE: FIRST TO $COMPETITIVE_WIN_PCT% OR MOST GRASS WINS!"
      }

    // Cut initial starting pad under each mower
    mowUnder(p1, mutableListOf())
    mowUnder(p2, mutableListOf())
    snapshot = buildSnapshot()
  }

  private fun applyObstacles(layout: LawnYardLayout) {
    fun rectObs(c0: Int, r0: Int, c1: Int, r1: Int) {
      for (r in r0.coerceIn(0, ROWS - 1)..r1.coerceIn(0, ROWS - 1)) {
        for (c in c0.coerceIn(0, COLS - 1)..c1.coerceIn(0, COLS - 1)) {
          grid[r * COLS + c] = TILE_OBSTACLE
        }
      }
    }
    when (layout) {
      LawnYardLayout.SUBURBAN_LAWN -> {
        // Center birdbath
        rectObs(10, 15, 13, 17)
        // Symmetrical left/right flowerbeds
        rectObs(3, 8, 5, 11)
        rectObs(18, 8, 20, 11)
        rectObs(3, 21, 5, 24)
        rectObs(18, 21, 20, 24)
      }
      LawnYardLayout.GARDEN_ESTATE -> {
        // Hedge walls creating fun mowing corridors
        rectObs(4, 10, 9, 11)
        rectObs(14, 10, 19, 11)
        rectObs(4, 21, 9, 22)
        rectObs(14, 21, 19, 22)
        rectObs(11, 14, 12, 18)
      }
      LawnYardLayout.OPEN_MEADOW -> {
        // Just 4 corner shade trees
        rectObs(5, 9, 6, 10)
        rectObs(17, 9, 18, 10)
        rectObs(5, 22, 6, 23)
        rectObs(17, 22, 18, 23)
      }
    }
  }

  fun setMoveInput(isP1: Boolean, dx: Float, dy: Float) {
    if (isMatchFinished()) return
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    val m = if (isP1) p1 else p2
    val mag = hypot(dx, dy)
    if (mag > 1f) {
      m.inputX = dx / mag
      m.inputY = dy / mag
    } else {
      m.inputX = dx
      m.inputY = dy
    }
  }

  private fun isMatchFinished(): Boolean =
    winnerIsP1 != null || matchEndedTie || coopVictory != null

  fun step(dt: Float, outEvents: MutableList<LawnMowerSoundEvent>): Boolean {
    if (isMatchFinished()) return true

    timeRemainingSec = (timeRemainingSec - dt).coerceAtLeast(0f)
    if (mowSoundCooldown > 0f) mowSoundCooldown -= dt
    if (bumpCooldown > 0f) bumpCooldown -= dt

    // Spawn turbo fuel cans periodically
    fuelSpawnTimer -= dt
    if (fuelSpawnTimer <= 0f && fuelCans.size < 2) {
      spawnFuelCan()
      fuelSpawnTimer = 8.5f
    }

    // Update CPU mower if 1P vs CPU (or 1P + CPU Co-Op Partner!)
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      updateCpuInput(p2, dt)
    }

    stepMower(p1, dt, outEvents)
    stepMower(p2, dt, outEvents)
    resolveMowerBump(outEvents)
    stepParticles(dt)

    // Check victory / completion
    val mowedTotal = p1.tilesMowed + p2.tilesMowed
    val pct = ((mowedTotal * 100f) / totalMowable).toInt().coerceIn(0, 100)

    if (settings.variant == LawnMowerVariant.COOP_YARD_BLITZ) {
      if (pct >= COOP_TARGET_PCT) {
        coopVictory = true
        statusBanner = "YARD CLEARED ($pct%) WITH ${timeRemainingSec.toInt()}s LEFT!"
        outEvents.add(LawnMowerSoundEvent.COOP_CLEAR)
      } else if (timeRemainingSec <= 0f) {
        coopVictory = false
        statusBanner = "TIME UP! MOWED $pct% / $COOP_TARGET_PCT%"
      }
    } else {
      val p1Pct = pctOf(p1.tilesMowed)
      val p2Pct = pctOf(p2.tilesMowed)
      val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"
      when {
        p1Pct >= COMPETITIVE_WIN_PCT -> {
          winnerIsP1 = true
          statusBanner = "PLAYER 1 CLINCHES $p1Pct% — VICTORY!"
        }
        p2Pct >= COMPETITIVE_WIN_PCT -> {
          winnerIsP1 = false
          statusBanner = "$opp CLINCHES $p2Pct% — VICTORY!"
        }
        mowedTotal >= totalMowable || timeRemainingSec <= 0f -> {
          when {
            p1.tilesMowed > p2.tilesMowed -> {
              winnerIsP1 = true
              statusBanner = "PLAYER 1 WINS ($p1Pct% VS $p2Pct%)!"
            }
            p2.tilesMowed > p1.tilesMowed -> {
              winnerIsP1 = false
              statusBanner = "$opp WINS ($p2Pct% VS $p1Pct%)!"
            }
            else -> {
              matchEndedTie = true
              statusBanner = "DEAD HEAT TIE AT $p1Pct% EACH!"
            }
          }
        }
      }
    }

    snapshot = buildSnapshot()
    return isMatchFinished()
  }

  private fun pctOf(tiles: Int): Int = ((tiles * 100f) / totalMowable).toInt().coerceIn(0, 100)

  private fun stepMower(m: MutableMower, dt: Float, outEvents: MutableList<LawnMowerSoundEvent>) {
    if (m.turboSec > 0f) m.turboSec = (m.turboSec - dt).coerceAtLeast(0f)
    m.bladePhase += dt * (if (m.turboSec > 0f) 34f else 22f)

    val mag = hypot(m.inputX, m.inputY)
    if (mag > 0.08f) {
      val speed = (if (m.turboSec > 0f) TURBO_SPEED else BASE_SPEED) * mag.coerceAtMost(1f)
      val nx = m.inputX / mag
      val ny = m.inputY / mag
      m.angleRad = atan2(ny, nx)

      val tryX = (m.x + nx * speed * dt).coerceIn(MOWER_RADIUS, WORLD_W - MOWER_RADIUS)
      val tryY = (m.y + ny * speed * dt).coerceIn(MOWER_RADIUS, WORLD_H - MOWER_RADIUS)

      if (!collidesObstacle(tryX, m.y)) m.x = tryX
      if (!collidesObstacle(m.x, tryY)) m.y = tryY

      mowUnder(m, outEvents)
    }

    // Check fuel can pickup
    val iter = fuelCans.iterator()
    while (iter.hasNext()) {
      val fc = iter.next()
      if (hypot(m.x - fc.x, m.y - fc.y) <= MOWER_RADIUS + 0.036f) {
        m.turboSec = 4.5f
        iter.remove()
        outEvents.add(LawnMowerSoundEvent.TURBO_PICKUP)
      }
    }
  }

  private fun collidesObstacle(px: Float, py: Float): Boolean {
    val r = MOWER_RADIUS * 0.78f
    val cMin = ((px - r) / CELL_W).toInt().coerceIn(0, COLS - 1)
    val cMax = ((px + r) / CELL_W).toInt().coerceIn(0, COLS - 1)
    val rMin = ((py - r) / CELL_H).toInt().coerceIn(0, ROWS - 1)
    val rMax = ((py + r) / CELL_H).toInt().coerceIn(0, ROWS - 1)
    for (row in rMin..rMax) {
      for (col in cMin..cMax) {
        if (grid[row * COLS + col] == TILE_OBSTACLE) return true
      }
    }
    return false
  }

  private fun mowUnder(m: MutableMower, outEvents: MutableList<LawnMowerSoundEvent>) {
    // Turbo fuel widens cutting deck slightly!
    val cutR = if (m.turboSec > 0f) MOWER_RADIUS * 1.48f else MOWER_RADIUS * 1.08f
    val cMin = ((m.x - cutR) / CELL_W).toInt().coerceIn(0, COLS - 1)
    val cMax = ((m.x + cutR) / CELL_W).toInt().coerceIn(0, COLS - 1)
    val rMin = ((m.y - cutR) / CELL_H).toInt().coerceIn(0, ROWS - 1)
    val rMax = ((m.y + cutR) / CELL_H).toInt().coerceIn(0, ROWS - 1)
    val claim = if (m.isP1) TILE_P1 else TILE_P2
    var newlyCut = 0
    for (row in rMin..rMax) {
      for (col in cMin..cMax) {
        val idx = row * COLS + col
        if (grid[idx] == TILE_TALL) {
          val cx = (col + 0.5f) * CELL_W
          val cy = (row + 0.5f) * CELL_H
          if (hypot(cx - m.x, cy - m.y) <= cutR + CELL_W * 0.35f) {
            grid[idx] = claim
            m.tilesMowed++
            newlyCut++
            if (particles.size < 46) {
              val ang = m.angleRad + 3.14f + (rng.nextFloat() * 1.4f - 0.7f)
              val spd = 0.08f + rng.nextFloat() * 0.14f
              particles.add(MutableParticle(cx, cy, cos(ang) * spd, sin(ang) * spd, 0.45f, m.isP1))
            }
          }
        }
      }
    }
    if (newlyCut > 0 && mowSoundCooldown <= 0f) {
      outEvents.add(LawnMowerSoundEvent.MOW_SWATH)
      mowSoundCooldown = 0.16f
    }
  }

  private fun resolveMowerBump(outEvents: MutableList<LawnMowerSoundEvent>) {
    val dx = p2.x - p1.x
    val dy = p2.y - p1.y
    val minD = MOWER_RADIUS * 2.0f
    val d = hypot(dx, dy)
    if (d < minD && d > 1e-4f) {
      val nx = dx / d
      val ny = dy / d
      val push = (minD - d) * 0.5f
      val nx1 = (p1.x - nx * push).coerceIn(MOWER_RADIUS, WORLD_W - MOWER_RADIUS)
      val ny1 = (p1.y - ny * push).coerceIn(MOWER_RADIUS, WORLD_H - MOWER_RADIUS)
      val nx2 = (p2.x + nx * push).coerceIn(MOWER_RADIUS, WORLD_W - MOWER_RADIUS)
      val ny2 = (p2.y + ny * push).coerceIn(MOWER_RADIUS, WORLD_H - MOWER_RADIUS)
      if (!collidesObstacle(nx1, ny1)) { p1.x = nx1; p1.y = ny1 }
      if (!collidesObstacle(nx2, ny2)) { p2.x = nx2; p2.y = ny2 }
      if (bumpCooldown <= 0f) {
        outEvents.add(LawnMowerSoundEvent.OBSTACLE_BUMP)
        bumpCooldown = 0.35f
      }
    }
  }

  private fun spawnFuelCan() {
    repeat(20) {
      val col = rng.nextInt(2, COLS - 2)
      val row = rng.nextInt(3, ROWS - 3)
      if (grid[row * COLS + col] != TILE_OBSTACLE) {
        val fx = (col + 0.5f) * CELL_W
        val fy = (row + 0.5f) * CELL_H
        if (hypot(fx - p1.x, fy - p1.y) > 0.18f && hypot(fx - p2.x, fy - p2.y) > 0.18f) {
          fuelCans.add(FuelCanSnapshot(nextFuelId++, fx, fy))
          return
        }
      }
    }
  }

  private fun updateCpuInput(cpu: MutableMower, dt: Float) {
    val diff = settings.cpuDifficulty
    cpu.cpuRetargetTimer -= dt
    val curIdx = if (cpu.cpuTargetRow in 0 until ROWS && cpu.cpuTargetCol in 0 until COLS) {
      cpu.cpuTargetRow * COLS + cpu.cpuTargetCol
    } else -1

    if (cpu.cpuRetargetTimer <= 0f || curIdx < 0 || grid[curIdx] != TILE_TALL) {
      // Find nearest tall grass cluster (or nearby fuel can at higher skill!)
      var bestDist = Float.MAX_VALUE
      var bestC = -1
      var bestR = -1

      // Check fuel cans first if skilled
      if (fuelCans.isNotEmpty() && rng.nextFloat() < diff.lerp(0.2f, 0.85f)) {
        val fc = fuelCans.minByOrNull { hypot(it.x - cpu.x, it.y - cpu.y) }
        if (fc != null && hypot(fc.x - cpu.x, fc.y - cpu.y) < 0.45f) {
          bestC = (fc.x / CELL_W).toInt().coerceIn(0, COLS - 1)
          bestR = (fc.y / CELL_H).toInt().coerceIn(0, ROWS - 1)
          bestDist = 0f
        }
      }

      if (bestC < 0) {
        for (r in 0 until ROWS) {
          for (c in 0 until COLS) {
            if (grid[r * COLS + c] == TILE_TALL) {
              val cx = (c + 0.5f) * CELL_W
              val cy = (r + 0.5f) * CELL_H
              val d = hypot(cx - cpu.x, cy - cpu.y)
              // In Co-op, prefer grass far from P1 so partners split the yard smartly!
              val coopBonus =
                if (settings.variant == LawnMowerVariant.COOP_YARD_BLITZ) {
                  -min(0.22f, hypot(cx - p1.x, cy - p1.y) * 0.25f)
                } else 0f
              val score = d + coopBonus + rng.nextFloat() * diff.lerp(0.28f, 0.02f)
              if (score < bestDist) {
                bestDist = score
                bestC = c
                bestR = r
              }
            }
          }
        }
      }
      cpu.cpuTargetCol = bestC
      cpu.cpuTargetRow = bestR
      cpu.cpuRetargetTimer = diff.lerp(0.75f, 0.18f)
    }

    if (cpu.cpuTargetCol >= 0 && cpu.cpuTargetRow >= 0) {
      val tx = (cpu.cpuTargetCol + 0.5f) * CELL_W
      val ty = (cpu.cpuTargetRow + 0.5f) * CELL_H
      val dx = tx - cpu.x
      val dy = ty - cpu.y
      val d = hypot(dx, dy)
      if (d > 0.005f) {
        val throttle = diff.lerp(0.68f, 1.0f)
        cpu.inputX = (dx / d) * throttle
        cpu.inputY = (dy / d) * throttle
      }
    } else {
      cpu.inputX = 0f
      cpu.inputY = 0f
    }
  }

  private fun stepParticles(dt: Float) {
    val iter = particles.iterator()
    while (iter.hasNext()) {
      val pt = iter.next()
      pt.x += pt.vx * dt
      pt.y += pt.vy * dt
      pt.life -= dt
      if (pt.life <= 0f) iter.remove()
    }
  }

  private fun buildSnapshot(): LawnMowerSnapshot {
    val mowedTotal = p1.tilesMowed + p2.tilesMowed
    val pct = ((mowedTotal * 100f) / totalMowable).toInt().coerceIn(0, 100)
    return LawnMowerSnapshot(
      cols = COLS,
      rows = ROWS,
      grid = grid.copyOf(),
      p1 = p1.toSnapshot(),
      p2 = p2.toSnapshot(),
      fuelCans = fuelCans.toList(),
      particles = particles.map { GrassParticle(it.x, it.y, (it.life / 0.45f).coerceIn(0f, 1f), it.isP1) },
      totalMowable = totalMowable,
      p1Mowed = p1.tilesMowed,
      p2Mowed = p2.tilesMowed,
      totalMowedPct = pct,
      coopTargetPct = COOP_TARGET_PCT,
      timeRemainingSec = timeRemainingSec,
      isCoop = settings.variant == LawnMowerVariant.COOP_YARD_BLITZ,
      coopVictory = coopVictory,
      winnerIsP1 = winnerIsP1,
      matchEndedTie = matchEndedTie,
      statusBanner = statusBanner,
    )
  }
}
