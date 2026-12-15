package com.example.floordrop

import com.example.model.CpuDifficulty
import com.example.model.FloorDropSettings
import com.example.model.FloorDropVariant
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

enum class FloorSoundEvent {
  TILE_CRACK,
  TILE_DROP,
  TILE_RISE,
  STAR_PICKUP,
  PLAYER_FALL,
  WAVE_UP,
  PLAYER_ELIMINATED,
}

enum class TilePhase {
  SOLID,
  WARNING,
  FALLEN,
}

data class FloorTileSnapshot(
  val row: Int,
  val col: Int,
  val phase: TilePhase,
  val warningProgress: Float,
  val dropAnimProgress: Float,
  val hasBonusStar: Boolean,
)

data class FloorRunnerSnapshot(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val lives: Int,
  val maxLives: Int,
  val invulnSec: Float,
  val fallAnimSec: Float,
  val score: Int,
  val alive: Boolean,
)

data class FloorDropSnapshot(
  val cols: Int = 6,
  val rows: Int = 6,
  val tiles: List<FloorTileSnapshot> = emptyList(),
  val p1: FloorRunnerSnapshot = FloorRunnerSnapshot(1.5f, 4.5f, 0f, 0f, 3, 3, 0f, 0f, 0, true),
  val p2: FloorRunnerSnapshot = FloorRunnerSnapshot(4.5f, 1.5f, 0f, 0f, 3, 3, 0f, 0f, 0, true),
  val elapsedSec: Float = 0f,
  val waveNumber: Int = 1,
  val solidCount: Int = 36,
  val winnerIsP1: Boolean? = null,
)

class FloorDropEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val RUNNER_SPEED = 3.65f
    const val RUNNER_ACCEL = 22f
    const val INVULN_SEC = 1.25f
    const val FALL_PAUSE_SEC = 0.45f
  }

  private class TileState(val row: Int, val col: Int) {
    var phase = TilePhase.SOLID
    var timerSec = 0f
    var durationSec = 1f
    var hasBonusStar = false
  }

  private class RunnerState(
    var x: Float,
    var y: Float,
    var lives: Int,
    val maxLives: Int,
  ) {
    var vx = 0f
    var vy = 0f
    var inputX = 0f
    var inputY = 0f
    var invulnSec = 0f
    var fallAnimSec = 0f
    var score = 0
    var lastRow = y.toInt()
    var lastCol = x.toInt()
    val alive: Boolean
      get() = lives > 0
  }

  private var settings = FloorDropSettings()
  private var rng = Random(99L)
  private var cols = 6
  private var rows = 6
  private var tiles: Array<Array<TileState>> = emptyArray()
  private var p1 = RunnerState(1.5f, 4.5f, 3, 3)
  private var p2 = RunnerState(4.5f, 1.5f, 3, 3)

  private var elapsedSec = 0f
  private var waveNumber = 1
  private var dropWaveCooldown = 0.85f
  private var starCooldown = 3.5f
  private var cpuThinkTimer = 0f
  private var cpuInputX = 0f
  private var cpuInputY = 0f
  private var winnerIsP1: Boolean? = null

  var snapshot: FloorDropSnapshot = FloorDropSnapshot()
    private set

  fun resetMatch(newSettings: FloorDropSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    cols = newSettings.gridSize.cols
    rows = newSettings.gridSize.rows
    tiles = Array(rows) { r -> Array(cols) { c -> TileState(r, c) } }

    val lives = newSettings.startingLives.coerceIn(1, 5)
    p1 = RunnerState(x = 1.5f.coerceAtMost(cols - 0.5f), y = (rows - 1.5f).coerceAtLeast(0.5f), lives = lives, maxLives = lives)
    p2 = RunnerState(x = (cols - 1.5f).coerceAtLeast(0.5f), y = 1.5f.coerceAtMost(rows - 0.5f), lives = lives, maxLives = lives)

    elapsedSec = 0f
    waveNumber = 1
    dropWaveCooldown = 0.75f
    starCooldown = 3.0f
    cpuThinkTimer = 0f
    cpuInputX = 0f
    cpuInputY = 0f
    winnerIsP1 = null

    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: FloorDropSettings) {
    settings = newSettings
  }

  fun setPlayerInput(isP1: Boolean, dx: Float, dy: Float) {
    val runner = if (isP1) p1 else p2
    val len = hypot(dx, dy)
    if (len > 1f) {
      runner.inputX = dx / len
      runner.inputY = dy / len
    } else {
      runner.inputX = dx.coerceIn(-1f, 1f)
      runner.inputY = dy.coerceIn(-1f, 1f)
    }
  }

  fun step(dt: Float, events: MutableList<FloorSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    elapsedSec += dt
    val nextWave = 1 + (elapsedSec / 10f).toInt()
    if (nextWave > waveNumber) {
      waveNumber = nextWave
      events.add(FloorSoundEvent.WAVE_UP)
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpu(dt, settings.cpuDifficulty)
    }

    stepTiles(dt, events)
    stepRunner(p1, dt, events)
    stepRunner(p2, dt, events)

    // Bonus star spawn
    starCooldown -= dt
    if (starCooldown <= 0f) {
      starCooldown = 4.2f
      spawnBonusStar()
    }

    evaluateWinner()
    publishSnapshot()
    return winnerIsP1 != null
  }

  private fun stepTiles(dt: Float, events: MutableList<FloorSoundEvent>) {
    var crackedCount = 0
    var droppedCount = 0
    var risenCount = 0

    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val t = tiles[r][c]
        when (t.phase) {
          TilePhase.SOLID -> Unit
          TilePhase.WARNING -> {
            t.timerSec += dt
            if (t.timerSec >= t.durationSec) {
              t.phase = TilePhase.FALLEN
              t.timerSec = 0f
              t.durationSec = (2.8f - (waveNumber - 1) * 0.12f).coerceAtLeast(1.75f)
              t.hasBonusStar = false
              droppedCount++
            }
          }
          TilePhase.FALLEN -> {
            t.timerSec += dt
            if (t.timerSec >= t.durationSec) {
              t.phase = TilePhase.SOLID
              t.timerSec = 0f
              risenCount++
            }
          }
        }
      }
    }

    // Trigger random waves of falling floor tiles
    dropWaveCooldown -= dt
    if (dropWaveCooldown <= 0f) {
      val total = rows * cols
      val solidList = ArrayList<TileState>(total)
      for (r in 0 until rows) {
        for (c in 0 until cols) {
          if (tiles[r][c].phase == TilePhase.SOLID) solidList.add(tiles[r][c])
        }
      }

      // Keep at least ~28% of tiles solid/safe so players always have safe destinations to move toward
      val minSafe = (total * 0.28f).toInt().coerceAtLeast(3)
      val maxDropThisWave = (solidList.size - minSafe).coerceAtLeast(0)
      val desiredDrops = (2 + waveNumber + (total / 12)).coerceAtMost(maxDropThisWave)
      val warnTime = (1.28f - (waveNumber - 1) * 0.08f).coerceAtLeast(0.68f)

      if (desiredDrops > 0) {
        solidList.shuffle(rng)
        for (i in 0 until desiredDrops) {
          val tile = solidList[i]
          tile.phase = TilePhase.WARNING
          tile.timerSec = 0f
          tile.durationSec = warnTime
          crackedCount++
        }
      }

      dropWaveCooldown = (1.32f - (waveNumber - 1) * 0.085f).coerceAtLeast(0.62f)
    }

    if (crackedCount > 0) events.add(FloorSoundEvent.TILE_CRACK)
    if (droppedCount > 0) events.add(FloorSoundEvent.TILE_DROP)
    if (risenCount > 0) events.add(FloorSoundEvent.TILE_RISE)
  }

  private fun stepRunner(r: RunnerState, dt: Float, events: MutableList<FloorSoundEvent>) {
    if (!r.alive) return

    if (r.fallAnimSec > 0f) {
      r.fallAnimSec = (r.fallAnimSec - dt).coerceAtLeast(0f)
      if (r.fallAnimSec == 0f) {
        respawnOnSafeTile(r)
      }
      return
    }

    if (r.invulnSec > 0f) {
      r.invulnSec = (r.invulnSec - dt).coerceAtLeast(0f)
    }

    val targetVx = r.inputX * RUNNER_SPEED
    val targetVy = r.inputY * RUNNER_SPEED
    val maxStep = RUNNER_ACCEL * dt
    r.vx += (targetVx - r.vx).coerceIn(-maxStep, maxStep)
    r.vy += (targetVy - r.vy).coerceIn(-maxStep, maxStep)

    r.x = (r.x + r.vx * dt).coerceIn(0.24f, cols - 0.24f)
    r.y = (r.y + r.vy * dt).coerceIn(0.24f, rows - 0.24f)
    r.score += (dt * 10f).toInt().coerceAtLeast(1)

    val row = r.y.toInt().coerceIn(0, rows - 1)
    val col = r.x.toInt().coerceIn(0, cols - 1)

    // In Crumble Trail mode, stepping off a tile cracks the previous tile
    if (settings.variant == FloorDropVariant.CRUMBLE_TRAIL && (row != r.lastRow || col != r.lastCol)) {
      val prevTile = tiles[r.lastRow.coerceIn(0, rows - 1)][r.lastCol.coerceIn(0, cols - 1)]
      if (prevTile.phase == TilePhase.SOLID && countSolidTiles() > 4) {
        prevTile.phase = TilePhase.WARNING
        prevTile.timerSec = 0f
        prevTile.durationSec = 0.65f
        events.add(FloorSoundEvent.TILE_CRACK)
      }
    }
    r.lastRow = row
    r.lastCol = col

    val currentTile = tiles[row][col]
    if (currentTile.hasBonusStar) {
      currentTile.hasBonusStar = false
      r.score += 60
      events.add(FloorSoundEvent.STAR_PICKUP)
    }

    // Check if floor fell out underneath player!
    if (currentTile.phase == TilePhase.FALLEN && r.invulnSec <= 0f) {
      r.lives = (r.lives - 1).coerceAtLeast(0)
      r.vx = 0f
      r.vy = 0f
      if (r.lives == 0) {
        events.add(FloorSoundEvent.PLAYER_ELIMINATED)
      } else {
        r.fallAnimSec = FALL_PAUSE_SEC
        r.invulnSec = INVULN_SEC + FALL_PAUSE_SEC
        events.add(FloorSoundEvent.PLAYER_FALL)
      }
    }
  }

  private fun respawnOnSafeTile(r: RunnerState) {
    val safe = mutableListOf<TileState>()
    for (row in 0 until rows) {
      for (col in 0 until cols) {
        if (tiles[row][col].phase == TilePhase.SOLID) safe.add(tiles[row][col])
      }
    }
    val chosen =
      safe.firstOrNull()
        ?: run {
          // Force-restore center tile if every tile happens to be mid-fall
          val cr = rows / 2
          val cc = cols / 2
          tiles[cr][cc].phase = TilePhase.SOLID
          tiles[cr][cc].timerSec = 0f
          tiles[cr][cc]
        }
    r.x = chosen.col + 0.5f
    r.y = chosen.row + 0.5f
    r.lastRow = chosen.row
    r.lastCol = chosen.col
  }

  private fun spawnBonusStar() {
    val candidates = mutableListOf<TileState>()
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val t = tiles[r][c]
        if (t.phase == TilePhase.SOLID && !t.hasBonusStar) candidates.add(t)
      }
    }
    if (candidates.isNotEmpty()) {
      candidates[rng.nextInt(candidates.size)].hasBonusStar = true
    }
  }

  private fun countSolidTiles(): Int {
    var count = 0
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        if (tiles[r][c].phase == TilePhase.SOLID) count++
      }
    }
    return count
  }

  private fun stepCpu(dt: Float, diff: CpuDifficulty) {
    if (!p2.alive || p2.fallAnimSec > 0f) {
      cpuInputX = 0f
      cpuInputY = 0f
      return
    }

    cpuThinkTimer -= dt
    if (cpuThinkTimer <= 0f) {
      cpuThinkTimer = diff.lerp(0.40f, 0.07f)

      val curRow = p2.y.toInt().coerceIn(0, rows - 1)
      val curCol = p2.x.toInt().coerceIn(0, cols - 1)
      val currentTile = tiles[curRow][curCol]

      var bestScore = -Float.MAX_VALUE
      var targetX = p2.x
      var targetY = p2.y
      val noiseMag = diff.lerp(2.6f, 0.08f)

      for (r in 0 until rows) {
        for (c in 0 until cols) {
          val t = tiles[r][c]
          if (t.phase == TilePhase.FALLEN) continue
          val dist = hypot((c + 0.5f) - p2.x, (r + 0.5f) - p2.y)
          var safety =
            when (t.phase) {
              TilePhase.SOLID -> 12f
              TilePhase.WARNING -> 2.5f - (t.timerSec / t.durationSec) * 14f
              TilePhase.FALLEN -> -100f
            }
          // Count safe neighbors so CPU doesn't trap itself on an isolated island
          var safeNeighbors = 0
          for (dr in -1..1) {
            for (dc in -1..1) {
              if (dr == 0 && dc == 0) continue
              val nr = r + dr
              val nc = c + dc
              if (nr in 0 until rows && nc in 0 until cols && tiles[nr][nc].phase == TilePhase.SOLID) {
                safeNeighbors++
              }
            }
          }
          safety += safeNeighbors * diff.lerp(0.2f, 1.3f)
          if (t.hasBonusStar) safety += diff.lerp(0.3f, 2.2f)
          // Prefer closer tiles and avoid lingering on warning tiles
          safety -= dist * 1.45f
          if (currentTile.phase == TilePhase.SOLID && r == curRow && c == curCol) {
            safety += 1.2f
          }
          safety += (rng.nextFloat() - 0.5f) * noiseMag

          if (safety > bestScore) {
            bestScore = safety
            targetX = c + 0.5f
            targetY = r + 0.5f
          }
        }
      }

      val dx = targetX - p2.x
      val dy = targetY - p2.y
      val len = hypot(dx, dy)
      if (len < 0.14f) {
        cpuInputX = 0f
        cpuInputY = 0f
      } else {
        cpuInputX = dx / len
        cpuInputY = dy / len
      }
    }

    p2.inputX = cpuInputX
    p2.inputY = cpuInputY
  }

  private fun evaluateWinner() {
    if (!p1.alive || !p2.alive) {
      winnerIsP1 =
        when {
          p1.alive && !p2.alive -> true
          p2.alive && !p1.alive -> false
          else -> p1.score >= p2.score
        }
    }
  }

  private fun publishSnapshot() {
    val flatTiles = ArrayList<FloorTileSnapshot>(rows * cols)
    var solid = 0
    for (r in 0 until rows) {
      for (c in 0 until cols) {
        val t = tiles[r][c]
        if (t.phase == TilePhase.SOLID) solid++
        flatTiles.add(
          FloorTileSnapshot(
            row = r,
            col = c,
            phase = t.phase,
            warningProgress = if (t.phase == TilePhase.WARNING) (t.timerSec / t.durationSec).coerceIn(0f, 1f) else 0f,
            dropAnimProgress = if (t.phase == TilePhase.FALLEN) (t.timerSec / 0.25f).coerceIn(0f, 1f) else 0f,
            hasBonusStar = t.hasBonusStar,
          )
        )
      }
    }
    snapshot =
      FloorDropSnapshot(
        cols = cols,
        rows = rows,
        tiles = flatTiles,
        p1 = p1.toSnapshot(),
        p2 = p2.toSnapshot(),
        elapsedSec = elapsedSec,
        waveNumber = waveNumber,
        solidCount = solid,
        winnerIsP1 = winnerIsP1,
      )
  }

  private fun RunnerState.toSnapshot(): FloorRunnerSnapshot =
    FloorRunnerSnapshot(
      x = x,
      y = y,
      vx = vx,
      vy = vy,
      lives = lives,
      maxLives = maxLives,
      invulnSec = invulnSec,
      fallAnimSec = fallAnimSec,
      score = score,
      alive = alive,
    )
}
