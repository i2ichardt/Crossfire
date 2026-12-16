package com.example.asteroids

import com.example.model.AsteroidsSettings
import com.example.model.AsteroidsVariant
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class AsteroidsEvent {
  LASER_P1,
  LASER_P2,
  ROCK_SPLIT_LARGE,
  ROCK_SPLIT_MED,
  ROCK_SPLIT_SMALL,
  UFO_DESTROYED,
  SHIP_CRASH,
  EXTRA_LIFE,
  WAVE_CLEAR,
  MATCH_FINISHED,
}

data class ShipState(
  val player: Int, // 1 or 2
  val x: Float,
  val y: Float,
  val vx: Float = 0f,
  val vy: Float = 0f,
  val angleRad: Float = -PI.toFloat() / 2f,
  val thrusting: Boolean = false,
  val invulnTimer: Float = 2.2f,
  val fireCooldown: Float = 0f,
  val respawnTimer: Float = 0f, // > 0 while exploding/respawning
  val score: Int = 0,
  val deaths: Int = 0,
) {
  val isAlive: Boolean get() = respawnTimer <= 0f
}

data class AsteroidEntity(
  val id: Int,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float,
  val tier: Int, // 3 = Large, 2 = Medium, 1 = Small
  val rotRad: Float,
  val rotSpeed: Float,
  val shapeOffsets: List<Float>, // 9 radial multipliers for jagged rock polygon
)

data class LaserBolt(
  val id: Int,
  val owner: Int, // 1 = P1, 2 = P2, 0 = UFO
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val lifeSec: Float,
)

data class UfoEntity(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float = 0.038f,
  val fireTimer: Float = 1.6f,
)

data class SpaceSpark(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val life: Float,
  val maxLife: Float,
  val ownerTint: Int, // 1=P1, 2=P2, 0=Rock/White, -1=Red Penalty
)

data class FloatingCallout(
  val x: Float,
  val y: Float,
  val text: String,
  val life: Float,
  val ownerTint: Int, // 1=P1, 2=P2, -1=Penalty Red, 3=Gold
)

data class AsteroidsSnapshot(
  val variant: AsteroidsVariant = AsteroidsVariant.COOP_SURVIVAL,
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val ship1: ShipState = ShipState(1, 0.35f, 0.62f, angleRad = -PI.toFloat() / 2f),
  val ship2: ShipState = ShipState(2, 0.65f, 0.38f, angleRad = PI.toFloat() / 2f),
  val asteroids: List<AsteroidEntity> = emptyList(),
  val lasers: List<LaserBolt> = emptyList(),
  val ufo: UfoEntity? = null,
  val sparks: List<SpaceSpark> = emptyList(),
  val callouts: List<FloatingCallout> = emptyList(),
  val wave: Int = 1,
  val coopScore: Int = 0,
  val sharedLives: Int = 5,
  val maxSharedLives: Int = 5,
  val targetScore: Int = 5000,
  val deathPenalty: Int = 250,
  val rocksDestroyed: Int = 0,
  val elapsedSec: Float = 0f,
  val isMatchOver: Boolean = false,
  val winnerPlayer: Int? = null, // 1 = P1, 2 = P2/CPU, 0 = Co-Op finished
)

/**
 * Shared-screen 2-player Asteroids physics engine (normalized world [0..1] × [0..1] with toroidal wrap-around).
 * Supports Co-Op High Score (shared lives pool) & Competitive Score Race (first to target score, deaths subtract points).
 */
class AsteroidsEngine(
  private val random: Random = Random.Default,
  private val onEvent: (AsteroidsEvent) -> Unit = {},
) {
  companion object {
    const val SHIP_RADIUS = 0.028f
    const val SHIP_THRUST_ACCEL = 0.56f
    const val SHIP_MAX_SPEED = 0.44f
    const val SHIP_DRAG = 0.72f
    const val LASER_SPEED = 0.88f
    const val LASER_LIFE = 0.92f
    const val FIRE_INTERVAL = 0.21f
    const val EXTRA_LIFE_STEP = 5000
  }

  private var settings = AsteroidsSettings()
  private var nextId = 1

  // Mutable live state
  private var ship1 = ShipState(1, 0.35f, 0.64f)
  private var ship2 = ShipState(2, 0.65f, 0.36f)
  private val asteroids = mutableListOf<AsteroidEntity>()
  private val lasers = mutableListOf<LaserBolt>()
  private var ufo: UfoEntity? = null
  private val sparks = mutableListOf<SpaceSpark>()
  private val callouts = mutableListOf<FloatingCallout>()

  private var wave = 1
  private var coopScore = 0
  private var nextExtraLifeAt = EXTRA_LIFE_STEP
  private var sharedLives = 5
  private var rocksDestroyed = 0
  private var elapsedSec = 0f
  private var ufoSpawnCooldown = 14f
  private var waveClearPause = 0f
  private var isMatchOver = false
  private var winnerPlayer: Int? = null

  // Real-time player inputs (updated from touch pads)
  private var p1StickX = 0f
  private var p1StickY = 0f
  private var p1FireHeld = false
  private var p2StickX = 0f
  private var p2StickY = 0f
  private var p2FireHeld = false

  var snapshot: AsteroidsSnapshot = AsteroidsSnapshot()
    private set

  fun startMatch(newSettings: AsteroidsSettings) {
    settings = newSettings
    nextId = 1
    asteroids.clear()
    lasers.clear()
    sparks.clear()
    callouts.clear()
    ufo = null

    wave = 1
    coopScore = 0
    nextExtraLifeAt = EXTRA_LIFE_STEP
    sharedLives = settings.sharedLives
    rocksDestroyed = 0
    elapsedSec = 0f
    ufoSpawnCooldown = 13f
    waveClearPause = 0f
    isMatchOver = false
    winnerPlayer = null

    p1StickX = 0f; p1StickY = 0f; p1FireHeld = false
    p2StickX = 0f; p2StickY = 0f; p2FireHeld = false

    ship1 = ShipState(1, x = 0.38f, y = 0.68f, angleRad = -PI.toFloat() / 2f, invulnTimer = 2.4f)
    ship2 = ShipState(2, x = 0.62f, y = 0.32f, angleRad = PI.toFloat() / 2f, invulnTimer = 2.4f)

    spawnWave(1)
    publishSnapshot()
  }

  fun setPlayerStick(player: Int, dx: Float, dy: Float) {
    val mag = hypot(dx, dy)
    val clampedX = if (mag > 1f) dx / mag else dx
    val clampedY = if (mag > 1f) dy / mag else dy
    if (player == 1) {
      p1StickX = clampedX
      p1StickY = clampedY
    } else {
      p2StickX = clampedX
      p2StickY = clampedY
    }
  }

  fun setPlayerFire(player: Int, firing: Boolean) {
    if (player == 1) p1FireHeld = firing else p2FireHeld = firing
  }

  fun step(dtRaw: Float) {
    if (isMatchOver) return
    val dt = dtRaw.coerceIn(0f, 0.04f)
    if (dt <= 0f) return
    elapsedSec += dt

    // Compute CPU autopilot for Ship 2 if 1P vs CPU
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      updateCpuPilot()
    }

    // Update both ships in the shared field
    ship1 = updateShip(ship1, p1StickX, p1StickY, p1FireHeld, dt)
    ship2 = updateShip(ship2, p2StickX, p2StickY, p2FireHeld, dt)

    // Update lasers
    val laserIter = lasers.iterator()
    while (laserIter.hasNext()) {
      val b = laserIter.next()
      val newLife = b.lifeSec - dt
      if (newLife <= 0f) {
        laserIter.remove()
      } else {
        val nx = wrap01(b.x + b.vx * dt)
        val ny = wrap01(b.y + b.vy * dt)
        val idx = lasers.indexOf(b)
        if (idx >= 0) lasers[idx] = b.copy(x = nx, y = ny, lifeSec = newLife)
      }
    }

    // Update asteroids
    for (i in asteroids.indices) {
      val a = asteroids[i]
      asteroids[i] =
        a.copy(
          x = wrap01(a.x + a.vx * dt),
          y = wrap01(a.y + a.vy * dt),
          rotRad = a.rotRad + a.rotSpeed * dt,
        )
    }

    // Update UFO
    updateUfo(dt)

    // Collisions: Player lasers vs Asteroids & UFO
    resolveLaserCollisions()

    // Collisions: Ships vs Asteroids, UFO & UFO Lasers
    resolveShipHazards()

    // Update particles & floating callouts
    for (i in sparks.indices.reversed()) {
      val s = sparks[i]
      val nl = s.life - dt
      if (nl <= 0f) sparks.removeAt(i)
      else sparks[i] = s.copy(x = wrap01(s.x + s.vx * dt), y = wrap01(s.y + s.vy * dt), life = nl)
    }
    for (i in callouts.indices.reversed()) {
      val c = callouts[i]
      val nl = c.life - dt
      if (nl <= 0f) callouts.removeAt(i)
      else callouts[i] = c.copy(y = (c.y - 0.045f * dt).coerceAtLeast(0.04f), life = nl)
    }

    // Check wave completion
    if (!isMatchOver && asteroids.isEmpty() && ufo == null) {
      waveClearPause += dt
      if (waveClearPause >= 1.15f) {
        waveClearPause = 0f
        wave++
        spawnWave(wave)
        callouts += FloatingCallout(0.5f, 0.48f, "WAVE $wave!", 1.5f, 3)
        onEvent(AsteroidsEvent.WAVE_CLEAR)
      }
    }

    publishSnapshot()
  }

  private fun updateShip(
    ship: ShipState,
    stickX: Float,
    stickY: Float,
    fireHeld: Boolean,
    dt: Float,
  ): ShipState {
    if (ship.respawnTimer > 0f) {
      val rem = (ship.respawnTimer - dt).coerceAtLeast(0f)
      if (rem == 0f) {
        // Respawn safely near home side with brief invulnerability
        val spawnX = if (ship.player == 1) 0.36f else 0.64f
        val spawnY = if (ship.player == 1) 0.68f else 0.32f
        val spawnAngle = if (ship.player == 1) -PI.toFloat() / 2f else PI.toFloat() / 2f
        return ship.copy(
          x = spawnX,
          y = spawnY,
          vx = 0f,
          vy = 0f,
          angleRad = spawnAngle,
          thrusting = false,
          invulnTimer = 2.4f,
          respawnTimer = 0f,
        )
      }
      return ship.copy(respawnTimer = rem, thrusting = false)
    }

    var angle = ship.angleRad
    var vx = ship.vx
    var vy = ship.vy
    val stickMag = hypot(stickX, stickY)
    val isThrusting = stickMag > 0.16f

    if (isThrusting) {
      val targetAngle = atan2(stickY, stickX)
      val diff = normalizeAngle(targetAngle - angle)
      val turnRate = 9.5f * dt
      angle = normalizeAngle(angle + diff.coerceIn(-turnRate, turnRate))
      val thrustPower = ((stickMag - 0.12f) / 0.88f).coerceIn(0.25f, 1f)
      vx += cos(angle) * SHIP_THRUST_ACCEL * thrustPower * dt
      vy += sin(angle) * SHIP_THRUST_ACCEL * thrustPower * dt
    }

    // Smooth space drag + clamp top speed
    val dragFactor = (1f - SHIP_DRAG * dt).coerceIn(0.85f, 1f)
    vx *= dragFactor
    vy *= dragFactor
    val speed = hypot(vx, vy)
    if (speed > SHIP_MAX_SPEED) {
      val scale = SHIP_MAX_SPEED / speed
      vx *= scale
      vy *= scale
    }

    val nx = wrap01(ship.x + vx * dt)
    val ny = wrap01(ship.y + vy * dt)
    val nextInvuln = (ship.invulnTimer - dt).coerceAtLeast(0f)
    var nextFireCd = (ship.fireCooldown - dt).coerceAtLeast(0f)

    if (fireHeld && nextFireCd <= 0f) {
      val ownActive = lasers.count { it.owner == ship.player }
      if (ownActive < 5) {
        val noseX = wrap01(nx + cos(angle) * (SHIP_RADIUS + 0.01f))
        val noseY = wrap01(ny + sin(angle) * (SHIP_RADIUS + 0.01f))
        lasers +=
          LaserBolt(
            id = nextId++,
            owner = ship.player,
            x = noseX,
            y = noseY,
            vx = cos(angle) * LASER_SPEED + vx * 0.35f,
            vy = sin(angle) * LASER_SPEED + vy * 0.35f,
            lifeSec = LASER_LIFE,
          )
        nextFireCd = FIRE_INTERVAL
        onEvent(if (ship.player == 1) AsteroidsEvent.LASER_P1 else AsteroidsEvent.LASER_P2)
      }
    }

    return ship.copy(
      x = nx,
      y = ny,
      vx = vx,
      vy = vy,
      angleRad = angle,
      thrusting = isThrusting,
      invulnTimer = nextInvuln,
      fireCooldown = nextFireCd,
    )
  }

  private fun updateUfo(dt: Float) {
    val activeUfo = ufo
    if (activeUfo == null) {
      ufoSpawnCooldown -= dt
      if (ufoSpawnCooldown <= 0f && asteroids.isNotEmpty()) {
        val fromLeft = random.nextBoolean()
        val startX = if (fromLeft) 0.02f else 0.98f
        val startY = 0.22f + random.nextFloat() * 0.56f
        val speed = 0.14f + (wave * 0.012f).coerceAtMost(0.10f)
        ufo = UfoEntity(x = startX, y = startY, vx = if (fromLeft) speed else -speed, vy = (random.nextFloat() - 0.5f) * 0.07f, fireTimer = 1.4f)
        ufoSpawnCooldown = (15f - wave * 0.7f).coerceAtLeast(8.5f)
      }
    } else {
      val nx = activeUfo.x + activeUfo.vx * dt
      val ny = wrap01(activeUfo.y + activeUfo.vy * dt)
      if (nx < -0.05f || nx > 1.05f) {
        ufo = null
      } else {
        var nextFire = activeUfo.fireTimer - dt
        if (nextFire <= 0f) {
          nextFire = (2.1f - wave * 0.08f).coerceAtLeast(1.1f)
          // Aim at nearest living ship
          val target =
            when {
              ship1.isAlive && !ship2.isAlive -> ship1
              ship2.isAlive && !ship1.isAlive -> ship2
              else -> if (wrapDist(activeUfo.x, activeUfo.y, ship1.x, ship1.y) < wrapDist(activeUfo.x, activeUfo.y, ship2.x, ship2.y)) ship1 else ship2
            }
          val aim = atan2(target.y - ny, target.x - nx) + (random.nextFloat() - 0.5f) * 0.35f
          lasers += LaserBolt(nextId++, owner = 0, x = nx, y = ny, vx = cos(aim) * 0.46f, vy = sin(aim) * 0.46f, lifeSec = 1.25f)
        }
        ufo = activeUfo.copy(x = nx, y = ny, fireTimer = nextFire)
      }
    }
  }

  private fun resolveLaserCollisions() {
    val removeLasers = mutableSetOf<Int>()
    val removeAsteroids = mutableSetOf<Int>()
    val spawnedChildren = mutableListOf<AsteroidEntity>()

    for (bolt in lasers) {
      if (bolt.owner == 0) continue // UFO bolts don't shatter rocks
      // Check UFO hit first
      val activeUfo = ufo
      if (activeUfo != null && wrapDist(bolt.x, bolt.y, activeUfo.x, activeUfo.y) <= activeUfo.radius + 0.012f) {
        removeLasers += bolt.id
        ufo = null
        spawnBurst(activeUfo.x, activeUfo.y, 16, bolt.owner)
        awardPoints(bolt.owner, 500, activeUfo.x, activeUfo.y)
        onEvent(AsteroidsEvent.UFO_DESTROYED)
        continue
      }

      // Check asteroids
      for (rock in asteroids) {
        if (rock.id in removeAsteroids) continue
        if (wrapDist(bolt.x, bolt.y, rock.x, rock.y) <= rock.radius + 0.012f) {
          removeLasers += bolt.id
          removeAsteroids += rock.id
          rocksDestroyed++

          val pts =
            when (rock.tier) {
              3 -> 100
              2 -> 150
              else -> 250
            }
          awardPoints(bolt.owner, pts, rock.x, rock.y)
          spawnBurst(rock.x, rock.y, 6 + rock.tier * 3, bolt.owner)

          onEvent(
            when (rock.tier) {
              3 -> AsteroidsEvent.ROCK_SPLIT_LARGE
              2 -> AsteroidsEvent.ROCK_SPLIT_MED
              else -> AsteroidsEvent.ROCK_SPLIT_SMALL
            },
          )

          // Split into 2 smaller rocks!
          if (rock.tier > 1) {
            val nextTier = rock.tier - 1
            val childRadius = if (nextTier == 2) 0.044f else 0.025f
            val baseAngle = atan2(rock.vy, rock.vx)
            val baseSpeed = hypot(rock.vx, rock.vy)
            for (side in listOf(-1f, 1f)) {
              val ang = baseAngle + side * (0.55f + random.nextFloat() * 0.55f)
              val spd = (baseSpeed * 1.28f + 0.045f).coerceAtMost(0.32f)
              spawnedChildren +=
                createRock(
                  x = wrap01(rock.x + cos(ang) * childRadius * 0.5f),
                  y = wrap01(rock.y + sin(ang) * childRadius * 0.5f),
                  vx = cos(ang) * spd,
                  vy = sin(ang) * spd,
                  tier = nextTier,
                )
            }
          }
          break
        }
      }
    }

    if (removeLasers.isNotEmpty()) lasers.removeAll { it.id in removeLasers }
    if (removeAsteroids.isNotEmpty()) asteroids.removeAll { it.id in removeAsteroids }
    if (spawnedChildren.isNotEmpty()) asteroids.addAll(spawnedChildren)
  }

  private fun resolveShipHazards() {
    if (isMatchOver) return
    checkShipHit(ship1)?.let { hitShip -> ship1 = hitShip }
    if (isMatchOver) return
    checkShipHit(ship2)?.let { hitShip -> ship2 = hitShip }
  }

  private fun checkShipHit(ship: ShipState): ShipState? {
    if (!ship.isAlive || ship.invulnTimer > 0f) return null

    var collided = false
    for (rock in asteroids) {
      if (wrapDist(ship.x, ship.y, rock.x, rock.y) <= rock.radius + SHIP_RADIUS * 0.85f) {
        collided = true
        break
      }
    }
    val activeUfo = ufo
    if (!collided && activeUfo != null && wrapDist(ship.x, ship.y, activeUfo.x, activeUfo.y) <= activeUfo.radius + SHIP_RADIUS) {
      collided = true
    }
    if (!collided) {
      val hitBolt = lasers.firstOrNull { it.owner == 0 && wrapDist(ship.x, ship.y, it.x, it.y) <= SHIP_RADIUS + 0.01f }
      if (hitBolt != null) {
        lasers.remove(hitBolt)
        collided = true
      }
    }

    if (!collided) return null

    spawnBurst(ship.x, ship.y, 18, -1)
    onEvent(AsteroidsEvent.SHIP_CRASH)

    if (settings.variant == AsteroidsVariant.COOP_SURVIVAL) {
      sharedLives = (sharedLives - 1).coerceAtLeast(0)
      callouts += FloatingCallout(ship.x, ship.y, "-1 LIFE!", 1.3f, -1)
      if (sharedLives <= 0) {
        isMatchOver = true
        winnerPlayer = 0
        onEvent(AsteroidsEvent.MATCH_FINISHED)
        return ship.copy(deaths = ship.deaths + 1, respawnTimer = 99f, thrusting = false)
      }
      return ship.copy(deaths = ship.deaths + 1, respawnTimer = 1.4f, thrusting = false)
    } else {
      // Competitive Race: subtract deathPenalty from player's total score (clamped >= 0)
      val newScore = (ship.score - settings.deathPenalty).coerceAtLeast(0)
      callouts += FloatingCallout(ship.x, ship.y, "-${settings.deathPenalty} PTS!", 1.4f, -1)
      return ship.copy(
        score = newScore,
        deaths = ship.deaths + 1,
        respawnTimer = 1.35f,
        thrusting = false,
      )
    }
  }

  private fun awardPoints(player: Int, pts: Int, x: Float, y: Float) {
    if (isMatchOver) return
    if (player == 1) {
      ship1 = ship1.copy(score = ship1.score + pts)
    } else {
      ship2 = ship2.copy(score = ship2.score + pts)
    }
    callouts += FloatingCallout(x, y, "+$pts", 0.95f, player)

    if (settings.variant == AsteroidsVariant.COOP_SURVIVAL) {
      coopScore += pts
      if (coopScore >= nextExtraLifeAt) {
        nextExtraLifeAt += EXTRA_LIFE_STEP
        sharedLives = (sharedLives + 1).coerceAtMost(9)
        callouts += FloatingCallout(0.5f, 0.42f, "+1 SHARED LIFE!", 1.6f, 3)
        onEvent(AsteroidsEvent.EXTRA_LIFE)
      }
    } else {
      val goal = settings.targetScore.points
      if (ship1.score >= goal) {
        isMatchOver = true
        winnerPlayer = 1
        onEvent(AsteroidsEvent.MATCH_FINISHED)
      } else if (ship2.score >= goal) {
        isMatchOver = true
        winnerPlayer = 2
        onEvent(AsteroidsEvent.MATCH_FINISHED)
      }
    }
  }

  private fun spawnWave(waveNum: Int) {
    val count = (4 + waveNum).coerceAtMost(10)
    val speedScale = 1f + (waveNum - 1) * 0.11f
    repeat(count) {
      // Keep newly spawned rocks safely away from both ships
      var rx: Float
      var ry: Float
      var attempts = 0
      do {
        rx = random.nextFloat()
        ry = random.nextFloat()
        attempts++
      } while (
        attempts < 25 &&
        (wrapDist(rx, ry, ship1.x, ship1.y) < 0.22f || wrapDist(rx, ry, ship2.x, ship2.y) < 0.22f)
      )
      val ang = random.nextFloat() * 2f * PI.toFloat()
      val spd = (0.075f + random.nextFloat() * 0.065f) * speedScale
      asteroids += createRock(rx, ry, cos(ang) * spd, sin(ang) * spd, tier = 3)
    }
  }

  private fun createRock(x: Float, y: Float, vx: Float, vy: Float, tier: Int): AsteroidEntity {
    val radius =
      when (tier) {
        3 -> 0.068f
        2 -> 0.044f
        else -> 0.025f
      }
    val offsets = List(9) { 0.78f + random.nextFloat() * 0.40f }
    return AsteroidEntity(
      id = nextId++,
      x = x,
      y = y,
      vx = vx,
      vy = vy,
      radius = radius,
      tier = tier,
      rotRad = random.nextFloat() * 2f * PI.toFloat(),
      rotSpeed = (random.nextFloat() - 0.5f) * 2.2f,
      shapeOffsets = offsets,
    )
  }

  private fun spawnBurst(x: Float, y: Float, count: Int, tint: Int) {
    repeat(count) {
      val ang = random.nextFloat() * 2f * PI.toFloat()
      val spd = 0.08f + random.nextFloat() * 0.28f
      val life = 0.28f + random.nextFloat() * 0.35f
      sparks += SpaceSpark(x, y, cos(ang) * spd, sin(ang) * spd, life, life, tint)
    }
  }

  private fun updateCpuPilot() {
    if (!ship2.isAlive) {
      p2StickX = 0f; p2StickY = 0f; p2FireHeld = false
      return
    }
    val skill = settings.cpuDifficulty.skill // 0..1

    // Priority 1: Evade any nearby threatening asteroid!
    val threat = asteroids.minByOrNull { wrapDist(ship2.x, ship2.y, it.x, it.y) - it.radius }
    if (threat != null) {
      val dist = wrapDist(ship2.x, ship2.y, threat.x, threat.y)
      if (dist < threat.radius + 0.16f) {
        val awayX = wrapDelta(threat.x, ship2.x)
        val awayY = wrapDelta(threat.y, ship2.y)
        val mag = hypot(awayX, awayY).coerceAtLeast(0.001f)
        p2StickX = awayX / mag
        p2StickY = awayY / mag
        p2FireHeld = false
        return
      }
    }

    // Priority 2: Aim at UFO or nearest asteroid and shoot!
    val activeUfo = ufo
    val targetX: Float
    val targetY: Float
    if (activeUfo != null && wrapDist(ship2.x, ship2.y, activeUfo.x, activeUfo.y) < 0.52f) {
      targetX = activeUfo.x
      targetY = activeUfo.y
    } else if (threat != null) {
      targetX = threat.x
      targetY = threat.y
    } else {
      p2StickX = 0f; p2StickY = 0f; p2FireHeld = false
      return
    }

    val dx = wrapDelta(ship2.x, targetX)
    val dy = wrapDelta(ship2.y, targetY)
    val dist = hypot(dx, dy).coerceAtLeast(0.001f)
    val aimAngle = atan2(dy, dx)
    val angleErr = kotlin.math.abs(normalizeAngle(aimAngle - ship2.angleRad))
    val thrustScale = if (dist > 0.30f) 0.55f else 0.24f
    p2StickX = (dx / dist) * thrustScale
    p2StickY = (dy / dist) * thrustScale
    val fireTol = 0.38f - skill * 0.16f
    p2FireHeld = angleErr < fireTol && random.nextFloat() < (0.45f + skill * 0.50f)
  }

  private fun publishSnapshot() {
    snapshot =
      AsteroidsSnapshot(
        variant = settings.variant,
        gameMode = settings.gameMode,
        ship1 = ship1,
        ship2 = ship2,
        asteroids = asteroids.toList(),
        lasers = lasers.toList(),
        ufo = ufo,
        sparks = sparks.toList(),
        callouts = callouts.toList(),
        wave = wave,
        coopScore = coopScore,
        sharedLives = sharedLives,
        maxSharedLives = settings.sharedLives,
        targetScore = settings.targetScore.points,
        deathPenalty = settings.deathPenalty,
        rocksDestroyed = rocksDestroyed,
        elapsedSec = elapsedSec,
        isMatchOver = isMatchOver,
        winnerPlayer = winnerPlayer,
      )
  }

  private fun wrap01(v: Float): Float {
    var r = v % 1f
    if (r < 0f) r += 1f
    return r
  }

  private fun wrapDelta(from: Float, to: Float): Float {
    var d = to - from
    if (d > 0.5f) d -= 1f
    if (d < -0.5f) d += 1f
    return d
  }

  private fun wrapDist(x1: Float, y1: Float, x2: Float, y2: Float): Float =
    hypot(wrapDelta(x1, x2), wrapDelta(y1, y2))

  private fun normalizeAngle(a: Float): Float {
    var r = a
    val twoPi = (2.0 * PI).toFloat()
    while (r > PI) r -= twoPi
    while (r < -PI) r += twoPi
    return r
  }
}
