package com.example.dotlink

import com.example.model.CpuDifficulty
import com.example.model.DotLinkSettings
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.random.Random

enum class DotLinkSoundEvent {
  CHAIN_TICK,
  LINK_POP,
  SQUARE_BOMB,
}

data class DotLinkBoardSnapshot(
  val grid: List<Int> = List(36) { 0 }, // 6x6 colors 0..4
  val activeChain: List<Int> = emptyList(), // cell indices 0..35
  val activeColor: Int? = null,
  val isLoopClosed: Boolean = false,
  val score: Int = 0,
  val bestChain: Int = 0,
  val lastBurstBanner: String = "",
)

data class DotLinkRaceSnapshot(
  val p1Board: DotLinkBoardSnapshot = DotLinkBoardSnapshot(),
  val p2Board: DotLinkBoardSnapshot = DotLinkBoardSnapshot(),
  val targetScore: Int = 250,
  val elapsedSec: Float = 0f,
  val winnerIsP1: Boolean? = null,
)

class DotLinkEngine {
  companion object {
    const val SIZE = 6
    const val NUM_COLORS = 5
    const val FIXED_DT = 1f / 30f
  }

  private class BoardState {
    val grid = IntArray(SIZE * SIZE)
    val chain = ArrayList<Int>(16)
    var loopClosed = false
    var score = 0
    var bestChain = 0
    var lastBurstBanner = ""
    var bannerTimer = 0f
  }

  private val p1 = BoardState()
  private val p2 = BoardState()
  private var settings = DotLinkSettings()
  private var elapsedSec = 0f
  private var winnerIsP1: Boolean? = null
  private var cpuCooldown = 0.9f
  private var cpuPreviewTimer = 0f
  private var cpuPlannedChain: List<Int> = emptyList()
  private var cpuPlannedLoop = false
  private var rng = Random(System.currentTimeMillis())

  var snapshot: DotLinkRaceSnapshot = DotLinkRaceSnapshot()
    private set

  init {
    resetMatch(DotLinkSettings())
  }

  fun resetMatch(newSettings: DotLinkSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    elapsedSec = 0f
    winnerIsP1 = null
    cpuCooldown = 0.85f
    cpuPreviewTimer = 0f
    cpuPlannedChain = emptyList()
    cpuPlannedLoop = false

    val sharedInit = IntArray(SIZE * SIZE) { rng.nextInt(NUM_COLORS) }
    sharedInit.copyInto(p1.grid)
    sharedInit.copyInto(p2.grid)
    ensurePlayable(p1.grid)
    p1.grid.copyInto(p2.grid)

    for (b in arrayOf(p1, p2)) {
      b.chain.clear()
      b.loopClosed = false
      b.score = 0
      b.bestChain = 0
      b.lastBurstBanner = ""
      b.bannerTimer = 0f
    }
    publish()
  }

  fun updateLiveSettings(newSettings: DotLinkSettings) {
    settings = newSettings
    publish()
  }

  fun startChain(isP1: Boolean, row: Int, col: Int, events: MutableList<DotLinkSoundEvent>) {
    if (winnerIsP1 != null) return
    if (row !in 0 until SIZE || col !in 0 until SIZE) return
    val b = if (isP1) p1 else p2
    b.chain.clear()
    b.loopClosed = false
    b.chain.add(row * SIZE + col)
    events += DotLinkSoundEvent.CHAIN_TICK
    publish()
  }

  fun extendChain(isP1: Boolean, row: Int, col: Int, events: MutableList<DotLinkSoundEvent>) {
    if (winnerIsP1 != null) return
    if (row !in 0 until SIZE || col !in 0 until SIZE) return
    val b = if (isP1) p1 else p2
    if (b.chain.isEmpty()) return

    val idx = row * SIZE + col
    val lastIdx = b.chain.last()
    if (idx == lastIdx) return

    val lastR = lastIdx / SIZE
    val lastC = lastIdx % SIZE
    if (abs(row - lastR) + abs(col - lastC) != 1) return

    val targetColor = b.grid[b.chain.first()]
    if (b.grid[idx] != targetColor) return

    // Backtrack if moving back to second-to-last dot
    if (b.chain.size >= 2 && idx == b.chain[b.chain.size - 2]) {
      b.chain.removeAt(b.chain.size - 1)
      b.loopClosed = false
      events += DotLinkSoundEvent.CHAIN_TICK
      publish()
      return
    }

    // Check if closing a loop onto an earlier dot in the chain
    val existingPos = b.chain.indexOf(idx)
    if (existingPos >= 0) {
      if (b.chain.size >= 4 && existingPos <= b.chain.size - 3 && !b.loopClosed) {
        b.loopClosed = true
        events += DotLinkSoundEvent.CHAIN_TICK
        publish()
      }
      return
    }

    if (!b.loopClosed) {
      b.chain.add(idx)
      events += DotLinkSoundEvent.CHAIN_TICK
      publish()
    }
  }

  fun commitChain(isP1: Boolean, events: MutableList<DotLinkSoundEvent>) {
    if (winnerIsP1 != null) return
    val b = if (isP1) p1 else p2
    if (b.chain.size >= 2) {
      resolveChain(b, isP1, events)
    } else {
      b.chain.clear()
      b.loopClosed = false
    }
    publish()
  }

  fun cancelChain(isP1: Boolean) {
    val b = if (isP1) p1 else p2
    b.chain.clear()
    b.loopClosed = false
    publish()
  }

  fun step(dtSec: Float, events: MutableList<DotLinkSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dtSec

    for (b in arrayOf(p1, p2)) {
      if (b.bannerTimer > 0f) {
        b.bannerTimer -= dtSec
        if (b.bannerTimer <= 0f) b.lastBurstBanner = ""
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpu(dtSec, events)
    }

    publish()
    return winnerIsP1 != null
  }

  private fun stepCpu(dtSec: Float, events: MutableList<DotLinkSoundEvent>) {
    if (cpuPreviewTimer > 0f) {
      cpuPreviewTimer -= dtSec
      if (cpuPreviewTimer <= 0f && cpuPlannedChain.size >= 2) {
        p2.chain.clear()
        p2.chain.addAll(cpuPlannedChain)
        p2.loopClosed = cpuPlannedLoop
        resolveChain(p2, isP1 = false, events = events)
        cpuPlannedChain = emptyList()
        cpuPlannedLoop = false
        cpuCooldown = cpuInterval()
      }
      return
    }

    cpuCooldown -= dtSec
    if (cpuCooldown <= 0f) {
      val plan = findBestCpuChain(p2.grid)
      if (plan.first.size >= 2) {
        cpuPlannedChain = plan.first
        cpuPlannedLoop = plan.second
        p2.chain.clear()
        p2.chain.addAll(cpuPlannedChain)
        p2.loopClosed = cpuPlannedLoop
        cpuPreviewTimer = 0.28f
      } else {
        ensurePlayable(p2.grid)
        cpuCooldown = 0.4f
      }
    }
  }

  private fun cpuInterval(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 2.1f
      CpuDifficulty.CHALLENGER -> 1.35f
      CpuDifficulty.ACE -> 0.85f
    }

  private fun findBestCpuChain(grid: IntArray): Pair<List<Int>, Boolean> {
    // Find all 4-cell square loops first
    val loopCandidates = ArrayList<List<Int>>()
    for (r in 0 until SIZE - 1) {
      for (c in 0 until SIZE - 1) {
        val a = r * SIZE + c
        val b = r * SIZE + c + 1
        val d = (r + 1) * SIZE + c + 1
        val e = (r + 1) * SIZE + c
        val col = grid[a]
        if (grid[b] == col && grid[d] == col && grid[e] == col) {
          loopCandidates += listOf(a, b, d, e)
        }
      }
    }
    if (loopCandidates.isNotEmpty() && settings.cpuDifficulty != CpuDifficulty.ROOKIE) {
      return loopCandidates.first() to true
    }

    // Greedy DFS from random cells for longest matching chain
    var bestChain: List<Int> = emptyList()
    val tries =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 5
        CpuDifficulty.CHALLENGER -> 14
        CpuDifficulty.ACE -> 36
      }
    for (i in 0 until tries) {
      val start = if (settings.cpuDifficulty == CpuDifficulty.ACE) i % (SIZE * SIZE) else rng.nextInt(SIZE * SIZE)
      val built = greedyWalk(grid, start, maxLen = if (settings.cpuDifficulty == CpuDifficulty.ROOKIE) 4 else 10)
      if (built.size > bestChain.size) {
        bestChain = built
      }
    }
    return bestChain to false
  }

  private fun greedyWalk(grid: IntArray, start: Int, maxLen: Int): List<Int> {
    val color = grid[start]
    val path = ArrayList<Int>(maxLen)
    val visited = BooleanArray(SIZE * SIZE)
    var curr = start
    path.add(curr)
    visited[curr] = true

    while (path.size < maxLen) {
      val r = curr / SIZE
      val c = curr % SIZE
      val neighbors = ArrayList<Int>(4)
      if (r > 0) neighbors.add((r - 1) * SIZE + c)
      if (r < SIZE - 1) neighbors.add((r + 1) * SIZE + c)
      if (c > 0) neighbors.add(r * SIZE + c - 1)
      if (c < SIZE - 1) neighbors.add(r * SIZE + c + 1)
      val next = neighbors.firstOrNull { !visited[it] && grid[it] == color } ?: break
      visited[next] = true
      path.add(next)
      curr = next
    }
    return path
  }

  private fun resolveChain(b: BoardState, isP1: Boolean, events: MutableList<DotLinkSoundEvent>) {
    val color = b.grid[b.chain.first()]
    var cleared = 0
    if (b.loopClosed) {
      for (i in b.grid.indices) {
        if (b.grid[i] == color) {
          b.grid[i] = -1
          cleared++
        }
      }
      val pts = cleared * 15 + 35
      b.score += pts
      b.lastBurstBanner = "SQUARE BOMB! +$pts"
      b.bannerTimer = 1.1f
      events += DotLinkSoundEvent.SQUARE_BOMB
    } else {
      for (idx in b.chain) {
        if (b.grid[idx] != -1) {
          b.grid[idx] = -1
          cleared++
        }
      }
      val pts = cleared * 10 + maxOf(0, cleared - 3) * 6
      b.score += pts
      b.lastBurstBanner = "${cleared}× LINK! +$pts"
      b.bannerTimer = 0.85f
      events += DotLinkSoundEvent.LINK_POP
    }

    if (cleared > b.bestChain) b.bestChain = cleared
    b.chain.clear()
    b.loopClosed = false

    // Gravity collapse & refill
    for (c in 0 until SIZE) {
      var writeRow = SIZE - 1
      for (r in SIZE - 1 downTo 0) {
        val v = b.grid[r * SIZE + c]
        if (v >= 0) {
          b.grid[writeRow * SIZE + c] = v
          writeRow--
        }
      }
      while (writeRow >= 0) {
        b.grid[writeRow * SIZE + c] = rng.nextInt(NUM_COLORS)
        writeRow--
      }
    }
    ensurePlayable(b.grid)

    if (b.score >= settings.targetScore && winnerIsP1 == null) {
      winnerIsP1 = isP1
    }
  }

  private fun ensurePlayable(grid: IntArray) {
    for (r in 0 until SIZE) {
      for (c in 0 until SIZE) {
        val v = grid[r * SIZE + c]
        if (r + 1 < SIZE && grid[(r + 1) * SIZE + c] == v) return
        if (c + 1 < SIZE && grid[r * SIZE + c + 1] == v) return
      }
    }
    // Guarantee at least one adjacent pair
    grid[14] = grid[15]
  }

  private fun publish() {
    snapshot =
      DotLinkRaceSnapshot(
        p1Board =
          DotLinkBoardSnapshot(
            grid = p1.grid.toList(),
            activeChain = p1.chain.toList(),
            activeColor = p1.chain.firstOrNull()?.let { p1.grid[it] },
            isLoopClosed = p1.loopClosed,
            score = p1.score,
            bestChain = p1.bestChain,
            lastBurstBanner = p1.lastBurstBanner,
          ),
        p2Board =
          DotLinkBoardSnapshot(
            grid = p2.grid.toList(),
            activeChain = p2.chain.toList(),
            activeColor = p2.chain.firstOrNull()?.let { p2.grid[it] },
            isLoopClosed = p2.loopClosed,
            score = p2.score,
            bestChain = p2.bestChain,
            lastBurstBanner = p2.lastBurstBanner,
          ),
        targetScore = settings.targetScore,
        elapsedSec = elapsedSec,
        winnerIsP1 = winnerIsP1,
      )
  }
}
