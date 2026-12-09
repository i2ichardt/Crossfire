package com.example.plumberdash

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.PlumberDashSettings
import com.example.model.PlumberWorldVariant
import kotlin.math.abs
import kotlin.random.Random

enum class PlumberDashSoundEvent {
  JUMP,
  SPIN_JUMP,
  COIN,
  BLOCK_BUMP,
  STOMP,
  STUMBLE,
  LEVEL_CLEAR,
}

enum class PlatformKind {
  GROUND,
  PIPE,
  BRICK,
  QUESTION_BLOCK,
  USED_BLOCK,
}

data class PlumberPlatform(
  val id: Int,
  val kind: PlatformKind,
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
)

data class PlumberCoin(
  val id: Int,
  val x: Float,
  val y: Float,
  val collected: Boolean,
)

data class PlumberEnemy(
  val id: Int,
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
  val alive: Boolean,
)

data class PlumberParticle(
  val x: Float,
  val y: Float,
  val alpha: Float,
  val isGold: Boolean,
)

data class PlumberLaneSnapshot(
  val levelsCleared: Int = 0,
  val currentLevelNumber: Int = 1,
  val levelProgress: Float = 0f,
  val coins: Int = 0,
  val playerX: Float = 0.6f,
  val playerY: Float = 0.67f,
  val playerVy: Float = 0f,
  val isGrounded: Boolean = true,
  val boostActive: Boolean = false,
  val stumbleFlash: Float = 0f,
  val runCycle: Float = 0f,
  val flagX: Float = 18.5f,
  val platforms: List<PlumberPlatform> = emptyList(),
  val visibleCoins: List<PlumberCoin> = emptyList(),
  val enemies: List<PlumberEnemy> = emptyList(),
  val particles: List<PlumberParticle> = emptyList(),
)

data class PlumberDashSnapshot(
  val targetLevels: Int = 3,
  val p1Lane: PlumberLaneSnapshot = PlumberLaneSnapshot(),
  val p2Lane: PlumberLaneSnapshot = PlumberLaneSnapshot(),
  val winnerIsP1: Boolean? = null,
)

class PlumberDashEngine(initialSettings: PlumberDashSettings = PlumberDashSettings()) {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val VIEW_W = 2.40f
    const val VIEW_H = 1.00f
    const val GROUND_Y = 0.80f
    const val PLAYER_W = 0.095f
    const val PLAYER_H = 0.135f
    const val GRAVITY = 4.65f
    const val JUMP_VEL = -1.78f
    const val SPIN_VEL = -1.36f
    const val PIT_SAFE_MARGIN = 0.54f
  }

  private class MutablePlatform(
    val id: Int,
    var kind: PlatformKind,
    val x: Float,
    var y: Float,
    val w: Float,
    val h: Float,
    var bumpOffset: Float = 0f,
  )

  private class MutableCoin(
    val id: Int,
    val x: Float,
    val y: Float,
    var collected: Boolean = false,
  )

  private class MutableEnemy(
    val id: Int,
    var x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    var vx: Float,
    val minX: Float,
    val maxX: Float,
    var alive: Boolean = true,
  )

  private class MutableParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val isGold: Boolean,
  )

  private class LaneState {
    var levelsCleared = 0
    var coins = 0
    var playerX = 0.55f
    var playerY = GROUND_Y - PLAYER_H
    var playerVy = 0f
    var isGrounded = true
    var usedDoubleJump = false
    var jumpHeld = false
    var coyoteTimer = 0f
    var jumpBuffer = 0f
    var boostTimer = 0f
    var stumbleTimer = 0f
    var runCycle = 0f
    var lastSafeX = 0.55f
    var flagX = 18.5f
    var wallBlockedTimer = 0f
    val platforms = ArrayList<MutablePlatform>(48)
    val coinList = ArrayList<MutableCoin>(48)
    val enemies = ArrayList<MutableEnemy>(20)
    val particles = ArrayList<MutableParticle>(24)
  }

  private var settings = initialSettings
  private val p1 = LaneState()
  private val p2 = LaneState()
  private var matchSeed = System.nanoTime()
  private var winnerIsP1: Boolean? = null
  private var cpuReactionCooldown = 0f
  private val rng = Random(System.nanoTime())

  var snapshot: PlumberDashSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: PlumberDashSettings) {
    val variantChanged = newSettings.variant != settings.variant
    settings = newSettings
    if (variantChanged) {
      generateLevel(p1, matchSeed + p1.levelsCleared * 7919L)
      generateLevel(p2, matchSeed + p2.levelsCleared * 7919L)
    }
    publish()
  }

  fun resetMatch(newSettings: PlumberDashSettings = settings, seed: Long = System.nanoTime()) {
    settings = newSettings
    matchSeed = seed
    winnerIsP1 = null
    cpuReactionCooldown = 0f
    p1.levelsCleared = 0
    p1.coins = 0
    p2.levelsCleared = 0
    p2.coins = 0
    generateLevel(p1, matchSeed)
    generateLevel(p2, matchSeed)
    publish()
  }

  private fun generateLevel(lane: LaneState, levelSeed: Long) {
    val r = Random(levelSeed)
    lane.platforms.clear()
    lane.coinList.clear()
    lane.enemies.clear()
    lane.particles.clear()

    lane.playerX = 0.45f
    lane.playerY = GROUND_Y - PLAYER_H
    lane.playerVy = 0f
    lane.isGrounded = true
    lane.usedDoubleJump = false
    lane.jumpHeld = false
    lane.coyoteTimer = 0.1f
    lane.jumpBuffer = 0f
    lane.boostTimer = 0f
    lane.stumbleTimer = 0f
    lane.wallBlockedTimer = 0f
    lane.lastSafeX = 0.45f

    var platId = 1
    var coinId = 1
    var enemyId = 1

    val levelLength =
      when (settings.variant) {
        PlumberWorldVariant.OVERWORLD_RUN -> 17.5f
        PlumberWorldVariant.CASTLE_SPRINT -> 19.5f
        PlumberWorldVariant.SKY_PIPES -> 18.5f
      }
    lane.flagX = levelLength

    // Safe start runway
    var segStart = 0f
    var cursor = 1.65f

    fun flushGround(endX: Float) {
      if (endX > segStart + 0.1f) {
        lane.platforms.add(
          MutablePlatform(platId++, PlatformKind.GROUND, segStart, GROUND_Y, endX - segStart, VIEW_H - GROUND_Y),
        )
      }
    }

    while (cursor < levelLength - 1.6f) {
      val featureRoll = r.nextFloat()
      when {
        // 1) Pit Gap with Coin Arc & optional bridge above
        featureRoll < 0.28f -> {
          flushGround(cursor)
          val gapW =
            when (settings.variant) {
              PlumberWorldVariant.OVERWORLD_RUN -> 0.34f + r.nextFloat() * 0.13f
              PlumberWorldVariant.CASTLE_SPRINT -> 0.38f + r.nextFloat() * 0.16f
              PlumberWorldVariant.SKY_PIPES -> 0.36f + r.nextFloat() * 0.14f
            }
          // Coin arc over pit
          for (ci in 0..2) {
            val cx = cursor + gapW * (0.20f + ci * 0.30f)
            val cy = GROUND_Y - 0.24f - (if (ci == 1) 0.08f else 0f)
            lane.coinList.add(MutableCoin(coinId++, cx, cy))
          }
          // Optional upper brick bridge on Sky variant
          if (settings.variant == PlumberWorldVariant.SKY_PIPES && r.nextFloat() < 0.55f) {
            lane.platforms.add(
              MutablePlatform(platId++, PlatformKind.BRICK, cursor - 0.05f, GROUND_Y - 0.34f, gapW + 0.10f, 0.065f),
            )
          }
          cursor += gapW
          segStart = cursor
          cursor += 0.72f + r.nextFloat() * 0.35f
        }

        // 2) Green Warp Pipe obstacle + coin above
        featureRoll < 0.56f -> {
          val pipeH =
            when (settings.variant) {
              PlumberWorldVariant.SKY_PIPES -> 0.18f + r.nextFloat() * 0.12f
              else -> 0.15f + r.nextFloat() * 0.10f
            }
          val pipeW = 0.15f
          lane.platforms.add(MutablePlatform(platId++, PlatformKind.PIPE, cursor, GROUND_Y - pipeH, pipeW, pipeH))
          lane.coinList.add(MutableCoin(coinId++, cursor + pipeW * 0.5f, GROUND_Y - pipeH - 0.14f))
          cursor += pipeW + 0.58f + r.nextFloat() * 0.34f
        }

        // 3) Floating Brick & ?-Block Trio + patrolling Mushroom enemy underneath
        featureRoll < 0.84f -> {
          val blockY = GROUND_Y - (0.31f + r.nextFloat() * 0.05f)
          val count = 3 + r.nextInt(2)
          val bw = 0.12f
          for (bi in 0 until count) {
            val kind = if (bi == 1 || (count == 4 && bi == 2 && r.nextBoolean())) PlatformKind.QUESTION_BLOCK else PlatformKind.BRICK
            val bx = cursor + bi * bw
            lane.platforms.add(MutablePlatform(platId++, kind, bx, blockY, bw, 0.068f))
            if (bi % 2 == 0) {
              lane.coinList.add(MutableCoin(coinId++, bx + bw * 0.5f, blockY - 0.09f))
            }
          }
          // Patrol enemy under or right after the blocks
          val patrolMin = (cursor - 0.10f).coerceAtLeast(segStart + 0.12f)
          val patrolMax = cursor + count * bw + 0.25f
          lane.enemies.add(
            MutableEnemy(
              id = enemyId++,
              x = cursor + count * bw * 0.5f,
              y = GROUND_Y - 0.085f,
              w = 0.085f,
              h = 0.085f,
              vx = -0.25f,
              minX = patrolMin,
              maxX = patrolMax,
            ),
          )
          cursor += count * bw + 0.55f + r.nextFloat() * 0.30f
        }

        // 4) Staircase / Double-decker Enemy Sprint
        else -> {
          val ex = cursor + 0.22f
          lane.enemies.add(
            MutableEnemy(
              id = enemyId++,
              x = ex,
              y = GROUND_Y - 0.085f,
              w = 0.085f,
              h = 0.085f,
              vx = -0.28f,
              minX = (ex - 0.25f).coerceAtLeast(segStart + 0.10f),
              maxX = ex + 0.35f,
            ),
          )
          lane.platforms.add(MutablePlatform(platId++, PlatformKind.QUESTION_BLOCK, cursor + 0.16f, GROUND_Y - 0.32f, 0.13f, 0.068f))
          lane.coinList.add(MutableCoin(coinId++, cursor + 0.50f, GROUND_Y - 0.12f))
          cursor += 0.85f + r.nextFloat() * 0.30f
        }
      }
    }

    // Final castle finish runway
    flushGround(levelLength + 2.2f)
  }

  fun onJumpDown(isP1: Boolean, events: MutableList<PlumberDashSoundEvent>) {
    if (winnerIsP1 != null) return
    val lane = if (isP1) p1 else p2
    lane.jumpHeld = true
    lane.jumpBuffer = 0.11f
    tryTriggerJump(lane, events)
  }

  fun onJumpUp(isP1: Boolean) {
    val lane = if (isP1) p1 else p2
    lane.jumpHeld = false
    if (lane.playerVy < -0.60f) {
      lane.playerVy *= 0.56f
    }
  }

  private fun tryTriggerJump(lane: LaneState, events: MutableList<PlumberDashSoundEvent>): Boolean {
    if (lane.isGrounded || lane.coyoteTimer > 0f) {
      lane.playerVy = JUMP_VEL
      lane.isGrounded = false
      lane.coyoteTimer = 0f
      lane.jumpBuffer = 0f
      events.add(PlumberDashSoundEvent.JUMP)
      return true
    }
    if (!lane.usedDoubleJump) {
      lane.playerVy = SPIN_VEL
      lane.usedDoubleJump = true
      lane.jumpBuffer = 0f
      spawnBurst(lane, lane.playerX + PLAYER_W * 0.5f, lane.playerY + PLAYER_H, isGold = false)
      events.add(PlumberDashSoundEvent.SPIN_JUMP)
      return true
    }
    return false
  }

  fun step(dt: Float, events: MutableList<PlumberDashSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpu(dt, events)
    }

    stepLane(p1, isP1 = true, dt = dt, events = events)
    if (winnerIsP1 == null) {
      stepLane(p2, isP1 = false, dt = dt, events = events)
    }

    publish()
    return winnerIsP1 != null
  }

  private fun stepCpu(dt: Float, events: MutableList<PlumberDashSoundEvent>) {
    cpuReactionCooldown = (cpuReactionCooldown - dt).coerceAtLeast(0f)
    if (cpuReactionCooldown > 0f) return

    val px = p2.playerX
    val right = px + PLAYER_W
    val lookDist =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.24f
        CpuDifficulty.CHALLENGER -> 0.31f
        CpuDifficulty.ACE -> 0.36f
      }

    // Check if there is a pit ahead (no ground segment covers right + 0.14f)
    val groundAheadX = right + 0.13f
    val hasGroundAhead = p2.platforms.any {
      it.kind == PlatformKind.GROUND && groundAheadX in it.x..(it.x + it.w)
    }

    // Check if there is a pipe or enemy ahead
    val hazardAhead =
      p2.platforms.any {
        it.kind == PlatformKind.PIPE && it.x > px && it.x < right + lookDist
      } ||
        p2.enemies.any {
          it.alive && it.x > px && it.x < right + lookDist && abs(it.y - p2.playerY) < 0.20f
        }

    // Ace CPU also jumps up to hit nearby ?-blocks overhead
    val qBlockAbove =
      settings.cpuDifficulty == CpuDifficulty.ACE &&
        p2.isGrounded &&
        p2.platforms.any {
          it.kind == PlatformKind.QUESTION_BLOCK &&
            abs((it.x + it.w * 0.5f) - (px + PLAYER_W * 0.5f)) < 0.14f &&
            it.y < p2.playerY
        }

    val skipChance =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.18f
        CpuDifficulty.CHALLENGER -> 0.05f
        CpuDifficulty.ACE -> 0f
      }

    if ((!hasGroundAhead && p2.isGrounded) || hazardAhead || qBlockAbove) {
      if (rng.nextFloat() >= skipChance) {
        tryTriggerJump(p2, events)
        cpuReactionCooldown =
          when (settings.cpuDifficulty) {
            CpuDifficulty.ROOKIE -> 0.30f
            CpuDifficulty.CHALLENGER -> 0.18f
            CpuDifficulty.ACE -> 0.10f
          }
      }
    }
  }

  private fun stepLane(
    lane: LaneState,
    isP1: Boolean,
    dt: Float,
    events: MutableList<PlumberDashSoundEvent>,
  ) {
    if (lane.boostTimer > 0f) lane.boostTimer = (lane.boostTimer - dt).coerceAtLeast(0f)
    if (lane.stumbleTimer > 0f) lane.stumbleTimer = (lane.stumbleTimer - dt).coerceAtLeast(0f)
    if (lane.coyoteTimer > 0f) lane.coyoteTimer = (lane.coyoteTimer - dt).coerceAtLeast(0f)
    if (lane.jumpBuffer > 0f) {
      lane.jumpBuffer = (lane.jumpBuffer - dt).coerceAtLeast(0f)
      if (lane.isGrounded) {
        tryTriggerJump(lane, events)
      }
    }

    // Update particles & bumped ?-blocks
    val pIter = lane.particles.iterator()
    while (pIter.hasNext()) {
      val pt = pIter.next()
      pt.x += pt.vx * dt
      pt.y += pt.vy * dt
      pt.vy += 1.6f * dt
      pt.life -= dt
      if (pt.life <= 0f) pIter.remove()
    }
    for (plat in lane.platforms) {
      if (plat.bumpOffset > 0f) {
        plat.bumpOffset = (plat.bumpOffset - dt * 0.18f).coerceAtLeast(0f)
      }
    }

    // Base forward auto-run speed
    val baseSpeed =
      when (settings.variant) {
        PlumberWorldVariant.OVERWORLD_RUN -> 0.96f
        PlumberWorldVariant.CASTLE_SPRINT -> 1.10f
        PlumberWorldVariant.SKY_PIPES -> 1.02f
      }
    val speedMult =
      when {
        lane.stumbleTimer > 0f -> 0.42f
        lane.boostTimer > 0f -> 1.30f
        else -> 1f
      }
    val runVx = baseSpeed * speedMult

    // 1) Horizontal movement + wall collision (e.g. front face of green pipes)
    val prevX = lane.playerX
    lane.playerX += runVx * dt
    lane.runCycle += runVx * dt * 11f

    var blockedByPipe = false
    for (plat in lane.platforms) {
      if (plat.kind == PlatformKind.PIPE || plat.kind == PlatformKind.GROUND) {
        val vOverlap = lane.playerY + PLAYER_H > plat.y + 0.015f && lane.playerY < plat.y + plat.h - 0.01f
        val hOverlap = lane.playerX + PLAYER_W > plat.x && lane.playerX < plat.x + plat.w
        if (vOverlap && hOverlap && prevX + PLAYER_W <= plat.x + 0.025f) {
          lane.playerX = plat.x - PLAYER_W
          blockedByPipe = true
        }
      }
    }
    if (blockedByPipe) {
      lane.wallBlockedTimer += dt
      // Gentle auto-hop assist after pressing against a pipe for 0.45s so players never softlock
      if (lane.wallBlockedTimer > 0.45f && lane.isGrounded) {
        lane.wallBlockedTimer = 0f
        tryTriggerJump(lane, events)
      }
    } else {
      lane.wallBlockedTimer = 0f
    }

    // 2) Vertical movement & landing/head-bump checks
    val prevBottom = lane.playerY + PLAYER_H
    val prevTop = lane.playerY
    lane.playerVy += GRAVITY * dt
    lane.playerY += lane.playerVy * dt

    var landed = false
    for (plat in lane.platforms) {
      val hOverlap = lane.playerX + PLAYER_W - 0.012f > plat.x && lane.playerX + 0.012f < plat.x + plat.w
      if (!hOverlap) continue

      // Landing on top surface
      if (lane.playerVy >= 0f && prevBottom <= plat.y + 0.028f && lane.playerY + PLAYER_H >= plat.y) {
        lane.playerY = plat.y - PLAYER_H
        lane.playerVy = 0f
        landed = true
        if (plat.kind == PlatformKind.GROUND) {
          val minSafe = plat.x + 0.04f
          val maxSafe = plat.x + plat.w - PLAYER_W - PIT_SAFE_MARGIN
          var candidate =
            if (maxSafe >= minSafe) {
              lane.playerX.coerceIn(minSafe, maxSafe)
            } else {
              minSafe
            }
          val overlappingPipe =
            lane.platforms.firstOrNull { p ->
              p.kind == PlatformKind.PIPE &&
                candidate + PLAYER_W > p.x - 0.04f &&
                candidate < p.x + p.w + 0.02f
            }
          if (overlappingPipe != null) {
            candidate =
              if (lane.playerX >= overlappingPipe.x + overlappingPipe.w) {
                (overlappingPipe.x + overlappingPipe.w + 0.04f).coerceAtMost((plat.x + plat.w - PLAYER_W - 0.40f).coerceAtLeast(minSafe))
              } else {
                (overlappingPipe.x - PLAYER_W - 0.08f).coerceAtLeast(minSafe)
              }
          }
          lane.lastSafeX = candidate
        }
      } else if (lane.playerVy < 0f && (plat.kind == PlatformKind.BRICK || plat.kind == PlatformKind.QUESTION_BLOCK || plat.kind == PlatformKind.USED_BLOCK)) {
        // Head-bump floating block from below!
        val platBottom = plat.y + plat.h
        if (prevTop >= platBottom - 0.028f && lane.playerY <= platBottom) {
          lane.playerY = platBottom
          lane.playerVy = 0.15f
          plat.bumpOffset = 0.035f
          if (plat.kind == PlatformKind.QUESTION_BLOCK) {
            plat.kind = PlatformKind.USED_BLOCK
            lane.coins++
            lane.boostTimer = 1.65f
            spawnBurst(lane, plat.x + plat.w * 0.5f, plat.y - 0.03f, isGold = true)
            events.add(PlumberDashSoundEvent.BLOCK_BUMP)
          } else {
            events.add(PlumberDashSoundEvent.BLOCK_BUMP)
          }
        }
      }
    }

    if (landed) {
      lane.isGrounded = true
      lane.usedDoubleJump = false
      lane.coyoteTimer = 0.095f
    } else {
      lane.isGrounded = false
    }

    // 3) Pit fall check -> respawn at last safe ledge with stumble time loss
    if (lane.playerY > VIEW_H + 0.12f) {
      lane.playerX = lane.lastSafeX
      lane.playerY = GROUND_Y - PLAYER_H
      lane.playerVy = 0f
      lane.isGrounded = true
      lane.usedDoubleJump = false
      lane.stumbleTimer = 0.70f
      lane.boostTimer = 0f
      spawnBurst(lane, lane.playerX + PLAYER_W * 0.5f, lane.playerY + PLAYER_H * 0.5f, isGold = false)
      events.add(PlumberDashSoundEvent.STUMBLE)
    }

    // 4) Collect coins
    val pcx = lane.playerX + PLAYER_W * 0.5f
    val pcy = lane.playerY + PLAYER_H * 0.5f
    for (c in lane.coinList) {
      if (c.collected) continue
      if (abs(c.x - pcx) < 0.075f && abs(c.y - pcy) < 0.095f) {
        c.collected = true
        lane.coins++
        if (lane.coins % 5 == 0) {
          lane.boostTimer = maxOf(lane.boostTimer, 1.15f)
        }
        spawnBurst(lane, c.x, c.y, isGold = true)
        events.add(PlumberDashSoundEvent.COIN)
      }
    }

    // 5) Patrol & collide with Mushroom enemies (stomp vs side-hit)
    for (e in lane.enemies) {
      if (!e.alive) continue
      e.x += e.vx * dt
      if (e.x < e.minX) {
        e.x = e.minX
        e.vx = abs(e.vx)
      } else if (e.x + e.w > e.maxX) {
        e.x = e.maxX - e.w
        e.vx = -abs(e.vx)
      }

      val hHit = lane.playerX + PLAYER_W - 0.01f > e.x && lane.playerX + 0.01f < e.x + e.w
      val vHit = lane.playerY + PLAYER_H > e.y && lane.playerY < e.y + e.h
      if (hHit && vHit) {
        val isStomp = lane.playerVy > 0f && prevBottom <= e.y + e.h * 0.58f
        if (isStomp) {
          e.alive = false
          lane.playerVy = JUMP_VEL * 0.65f
          lane.usedDoubleJump = false
          lane.coins++
          spawnBurst(lane, e.x + e.w * 0.5f, e.y + e.h * 0.5f, isGold = true)
          events.add(PlumberDashSoundEvent.STOMP)
        } else if (lane.stumbleTimer <= 0f) {
          e.alive = false
          lane.stumbleTimer = 0.60f
          lane.boostTimer = 0f
          lane.playerVy = -0.55f
          spawnBurst(lane, e.x + e.w * 0.5f, e.y + e.h * 0.5f, isGold = false)
          events.add(PlumberDashSoundEvent.STUMBLE)
        }
      }
    }

    // 6) Check Flagpole completion -> first to complete 3 (targetLevels) randomized levels wins!
    if (lane.playerX + PLAYER_W * 0.5f >= lane.flagX) {
      lane.levelsCleared++
      events.add(PlumberDashSoundEvent.LEVEL_CLEAR)
      if (lane.levelsCleared >= settings.targetLevels) {
        winnerIsP1 = isP1
      } else {
        generateLevel(lane, matchSeed + lane.levelsCleared * 7919L)
      }
    }
  }

  private fun spawnBurst(lane: LaneState, x: Float, y: Float, isGold: Boolean) {
    repeat(6) { idx ->
      val vx = (idx - 2.5f) * 0.22f
      val vy = -0.35f - (idx % 3) * 0.16f
      lane.particles.add(MutableParticle(x, y, vx, vy, 0.36f, 0.36f, isGold))
    }
  }

  private fun LaneState.toSnapshot(): PlumberLaneSnapshot {
    val camMin = playerX - 0.65f
    val camMax = playerX + 2.35f
    return PlumberLaneSnapshot(
      levelsCleared = levelsCleared,
      currentLevelNumber = (levelsCleared + 1).coerceAtMost(settings.targetLevels),
      levelProgress = (playerX / flagX.coerceAtLeast(1f)).coerceIn(0f, 1f),
      coins = coins,
      playerX = playerX,
      playerY = playerY,
      playerVy = playerVy,
      isGrounded = isGrounded,
      boostActive = boostTimer > 0f,
      stumbleFlash = stumbleTimer,
      runCycle = runCycle,
      flagX = flagX,
      platforms =
        platforms
          .filter { it.x + it.w >= camMin && it.x <= camMax }
          .map { PlumberPlatform(it.id, it.kind, it.x, it.y - it.bumpOffset, it.w, it.h) },
      visibleCoins =
        coinList
          .filter { !it.collected && it.x >= camMin && it.x <= camMax }
          .map { PlumberCoin(it.id, it.x, it.y, it.collected) },
      enemies =
        enemies
          .filter { it.alive && it.x + it.w >= camMin && it.x <= camMax }
          .map { PlumberEnemy(it.id, it.x, it.y, it.w, it.h, it.alive) },
      particles =
        particles.map { PlumberParticle(it.x, it.y, (it.life / it.maxLife).coerceIn(0f, 1f), it.isGold) },
    )
  }

  private fun buildSnapshot(): PlumberDashSnapshot {
    return PlumberDashSnapshot(
      targetLevels = settings.targetLevels,
      p1Lane = p1.toSnapshot(),
      p2Lane = p2.toSnapshot(),
      winnerIsP1 = winnerIsP1,
    )
  }

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
