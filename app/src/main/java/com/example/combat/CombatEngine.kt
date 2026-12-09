package com.example.combat

import com.example.model.CombatSettings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class CombatEngine(initialSettings: CombatSettings = CombatSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    private const val TANK_SPEED = 0.175f
    private const val TANK_TURN_RAD_PER_SEC = 3.4f
    private const val SHELL_SPEED = 0.94f
    private const val FIRE_COOLDOWN_SEC = 0.28f
    private const val MAX_ACTIVE_SHELLS_PER_TANK = 2
    private const val HIT_SPIN_DURATION_SEC = 1.15f
  }

  private var settings: CombatSettings = initialSettings
  private var nextShellId = 1

  var p1Tank = createSpawnTank(isP1 = true)
    private set

  var p2Tank = createSpawnTank(isP1 = false)
    private set

  val shells = mutableListOf<TankShell>()
  val walls = mutableListOf<WallRect>()
  val particles = mutableListOf<PixelParticle>()

  var metrics = CombatMetrics()
    private set

  var screenShake = 0f
    private set

  var roundFlashSec = 0f
    private set

  var lastScorerIsP1: Boolean? = null
    private set

  var p1FireHeld = false
  var p2FireHeld = false

  private var hitPendingResetSec = 0f

  init {
    resetMatch(initialSettings)
  }

  private fun createSpawnTank(isP1: Boolean): TankState =
    if (isP1) {
      TankState(
        isP1 = true,
        x = CombatGeometry.P1_SPAWN_X,
        y = CombatGeometry.P1_SPAWN_Y,
        angleRad = 0f,
      )
    } else {
      TankState(
        isP1 = false,
        x = CombatGeometry.P2_SPAWN_X,
        y = CombatGeometry.P2_SPAWN_Y,
        angleRad = PI.toFloat(),
      )
    }

  fun resetMatch(newSettings: CombatSettings) {
    settings = newSettings
    nextShellId = 1
    shells.clear()
    particles.clear()
    walls.clear()
    walls.addAll(CombatMaps.wallsFor(newSettings.mapId))
    p1Tank = createSpawnTank(isP1 = true)
    p2Tank = createSpawnTank(isP1 = false)
    metrics = CombatMetrics()
    screenShake = 0f
    roundFlashSec = 0f
    lastScorerIsP1 = null
    hitPendingResetSec = 0f
    p1FireHeld = false
    p2FireHeld = false
  }

  fun updateLiveSettings(newSettings: CombatSettings) {
    val mapChanged = settings.mapId != newSettings.mapId
    settings = newSettings
    if (mapChanged) {
      walls.clear()
      walls.addAll(CombatMaps.wallsFor(newSettings.mapId))
      respawnTanks()
      shells.clear()
    }
  }

  private fun respawnTanks() {
    p1Tank = createSpawnTank(isP1 = true)
    p2Tank = createSpawnTank(isP1 = false)
  }

  fun setStickInput(isP1: Boolean, localX: Float, localY: Float, mag: Float) {
    val tank = if (isP1) p1Tank else p2Tank
    if (isP1) {
      tank.stickX = localX
      tank.stickY = localY
    } else {
      // Top deck is rotated 180°, so local stick vectors map inverted into world space
      tank.stickX = -localX
      tank.stickY = -localY
    }
    tank.stickMag = mag.coerceIn(0f, 1f)
  }

  fun tryFire(isP1: Boolean, events: MutableList<CombatSoundEvent>): Boolean {
    if (hitPendingResetSec > 0f) return false
    val tank = if (isP1) p1Tank else p2Tank
    if (tank.cooldownSec > 0f || tank.hitSpinSec > 0f) return false
    val activeCount = shells.count { it.ownerIsP1 == isP1 }
    if (activeCount >= MAX_ACTIVE_SHELLS_PER_TANK) return false

    val dirX = sin(tank.angleRad)
    val dirY = -cos(tank.angleRad)
    val muzzleX = tank.x + dirX * (CombatGeometry.TANK_RADIUS + 0.014f)
    val muzzleY = tank.y + dirY * (CombatGeometry.TANK_RADIUS + 0.014f)

    // Don't spawn inside a wall if pressed flush against it
    val bounces = if (settings.ricochetEnabled) 3 else 0
    shells.add(
      TankShell(
        id = nextShellId++,
        ownerIsP1 = isP1,
        x = muzzleX,
        y = muzzleY,
        vx = dirX * SHELL_SPEED,
        vy = dirY * SHELL_SPEED,
        bouncesRemaining = bounces,
      )
    )

    tank.cooldownSec = FIRE_COOLDOWN_SEC
    tank.recoil = 1f
    tank.revealTimerSec = 0.55f
    if (isP1) {
      metrics = metrics.copy(p1ShotsFired = metrics.p1ShotsFired + 1)
    } else {
      metrics = metrics.copy(p2ShotsFired = metrics.p2ShotsFired + 1)
    }
    spawnPixelBurst(muzzleX, muzzleY, count = 4, isP1Color = isP1, isWallColor = false)
    events.add(CombatSoundEvent.TankFire)
    return true
  }

  /**
   * Advances simulation by 1/120s. Returns true if match-winning target score was reached.
   */
  fun step(events: MutableList<CombatSoundEvent>): Boolean {
    val dt = FIXED_DT
    screenShake = max(0f, screenShake - dt * 2.5f)
    roundFlashSec = max(0f, roundFlashSec - dt)
    updateParticles(dt)

    if (hitPendingResetSec > 0f) {
      hitPendingResetSec -= dt
      if (p1Tank.hitSpinSec > 0f) {
        p1Tank.hitSpinSec = max(0f, p1Tank.hitSpinSec - dt)
        p1Tank.angleRad += 18f * dt
      }
      if (p2Tank.hitSpinSec > 0f) {
        p2Tank.hitSpinSec = max(0f, p2Tank.hitSpinSec - dt)
        p2Tank.angleRad += 18f * dt
      }
      if (hitPendingResetSec <= 0f) {
        if (metrics.p1Score >= settings.targetScore || metrics.p2Score >= settings.targetScore) {
          return true
        }
        respawnTanks()
      }
      return false
    }

    metrics = metrics.copy(elapsedSec = metrics.elapsedSec + dt)

    stepTank(p1Tank, dt)
    stepTank(p2Tank, dt)
    resolveTankVsTank()

    if (p1FireHeld) tryFire(isP1 = true, events = events)
    if (p2FireHeld) tryFire(isP1 = false, events = events)

    stepShells(dt, events)
    return false
  }

  private fun stepTank(tank: TankState, dt: Float) {
    tank.cooldownSec = max(0f, tank.cooldownSec - dt)
    tank.recoil = max(0f, tank.recoil - dt * 7f)
    tank.revealTimerSec = max(0f, tank.revealTimerSec - dt)

    if (tank.stickMag > 0.14f) {
      val desiredAngle = atan2(tank.stickX, -tank.stickY)
      val diff = normalizeAngle(desiredAngle - tank.angleRad)
      val maxTurn = TANK_TURN_RAD_PER_SEC * dt
      if (abs(diff) <= maxTurn) {
        tank.angleRad = desiredAngle
      } else {
        tank.angleRad = normalizeAngle(tank.angleRad + if (diff > 0f) maxTurn else -maxTurn)
      }

      // Drive forward when facing toward stick; pivot cleanly in place when turning > 90° away from a wall
      val align = cos(diff).coerceAtLeast(0f)
      val speed = TANK_SPEED * tank.stickMag * align
      tank.x += sin(tank.angleRad) * speed * dt
      tank.y += -cos(tank.angleRad) * speed * dt
    }

    // Smooth wall sliding collision
    for (w in walls) {
      val closestX = tank.x.coerceIn(w.left, w.right)
      val closestY = tank.y.coerceIn(w.top, w.bottom)
      val dx = tank.x - closestX
      val dy = tank.y - closestY
      val distSq = dx * dx + dy * dy
      val r = CombatGeometry.TANK_RADIUS
      if (distSq < r * r) {
        if (distSq > 1e-8f) {
          val dist = sqrt(distSq)
          val push = r - dist
          tank.x += (dx / dist) * push
          tank.y += (dy / dist) * push
        } else {
          // Center inside rect fallback
          val toLeft = abs(tank.x - w.left)
          val toRight = abs(w.right - tank.x)
          val toTop = abs(tank.y - w.top)
          val toBottom = abs(w.bottom - tank.y)
          val minSide = min(min(toLeft, toRight), min(toTop, toBottom))
          when (minSide) {
            toLeft -> tank.x = w.left - r
            toRight -> tank.x = w.right + r
            toTop -> tank.y = w.top - r
            else -> tank.y = w.bottom + r
          }
        }
        tank.revealTimerSec = max(tank.revealTimerSec, 0.25f)
      }
    }
  }

  private fun resolveTankVsTank() {
    val dx = p2Tank.x - p1Tank.x
    val dy = p2Tank.y - p1Tank.y
    val minDist = CombatGeometry.TANK_RADIUS * 2f
    val distSq = dx * dx + dy * dy
    if (distSq < minDist * minDist && distSq > 1e-8f) {
      val dist = sqrt(distSq)
      val nx = dx / dist
      val ny = dy / dist
      val overlap = (minDist - dist) * 0.5f
      p1Tank.x -= nx * overlap
      p1Tank.y -= ny * overlap
      p2Tank.x += nx * overlap
      p2Tank.y += ny * overlap
      p1Tank.revealTimerSec = max(p1Tank.revealTimerSec, 0.35f)
      p2Tank.revealTimerSec = max(p2Tank.revealTimerSec, 0.35f)
    }
  }

  private fun stepShells(dt: Float, events: MutableList<CombatSoundEvent>) {
    val it = shells.iterator()
    while (it.hasNext()) {
      val s = it.next()
      s.lifeSec -= dt
      if (s.lifeSec <= 0f) {
        it.remove()
        continue
      }

      // Move X then check wall bounce
      s.x += s.vx * dt
      var hitWall = false
      for (w in walls) {
        if (circleIntersectsRect(s.x, s.y, CombatGeometry.SHELL_RADIUS, w)) {
          if (s.bouncesRemaining > 0) {
            s.x -= s.vx * dt
            s.vx = -s.vx
            s.bouncesRemaining--
            hitWall = true
            spawnPixelBurst(s.x, s.y, 4, s.ownerIsP1, isWallColor = true)
            events.add(CombatSoundEvent.ShellRicochet)
          } else {
            spawnPixelBurst(s.x, s.y, 5, s.ownerIsP1, isWallColor = true)
            it.remove()
            hitWall = true
          }
          break
        }
      }
      if (hitWall && !settings.ricochetEnabled) continue
      if (hitWall && s.bouncesRemaining < 0) continue

      // Move Y then check wall bounce
      s.y += s.vy * dt
      for (w in walls) {
        if (circleIntersectsRect(s.x, s.y, CombatGeometry.SHELL_RADIUS, w)) {
          if (s.bouncesRemaining > 0) {
            s.y -= s.vy * dt
            s.vy = -s.vy
            s.bouncesRemaining--
            spawnPixelBurst(s.x, s.y, 4, s.ownerIsP1, isWallColor = true)
            events.add(CombatSoundEvent.ShellRicochet)
          } else {
            spawnPixelBurst(s.x, s.y, 5, s.ownerIsP1, isWallColor = true)
            it.remove()
          }
          break
        }
      }

      // Check hit against enemy tank
      val target = if (s.ownerIsP1) p2Tank else p1Tank
      val hitDist = CombatGeometry.TANK_RADIUS + CombatGeometry.SHELL_RADIUS
      if (hypot(s.x - target.x, s.y - target.y) <= hitDist) {
        val isRicochet =
          (settings.ricochetEnabled && s.bouncesRemaining < 3)
        triggerTankHit(
          scoredByP1 = s.ownerIsP1,
          hitTank = target,
          wasRicochet = isRicochet,
          events = events,
        )
        break
      }
    }
  }

  private fun triggerTankHit(
    scoredByP1: Boolean,
    hitTank: TankState,
    wasRicochet: Boolean,
    events: MutableList<CombatSoundEvent>,
  ) {
    hitTank.hitSpinSec = HIT_SPIN_DURATION_SEC
    hitTank.revealTimerSec = HIT_SPIN_DURATION_SEC
    hitPendingResetSec = HIT_SPIN_DURATION_SEC
    roundFlashSec = 0.38f
    screenShake = 1.0f
    lastScorerIsP1 = scoredByP1
    shells.clear()

    metrics =
      metrics.copy(
        p1Score = if (scoredByP1) metrics.p1Score + 1 else metrics.p1Score,
        p2Score = if (!scoredByP1) metrics.p2Score + 1 else metrics.p2Score,
        p1DirectHits = if (scoredByP1) metrics.p1DirectHits + 1 else metrics.p1DirectHits,
        p2DirectHits = if (!scoredByP1) metrics.p2DirectHits + 1 else metrics.p2DirectHits,
        p1RicochetKills =
          if (scoredByP1 && wasRicochet) metrics.p1RicochetKills + 1 else metrics.p1RicochetKills,
        p2RicochetKills =
          if (!scoredByP1 && wasRicochet) metrics.p2RicochetKills + 1 else metrics.p2RicochetKills,
      )

    spawnPixelBurst(hitTank.x, hitTank.y, count = 24, isP1Color = !hitTank.isP1, isWallColor = false)
    spawnPixelBurst(hitTank.x, hitTank.y, count = 12, isP1Color = hitTank.isP1, isWallColor = true)
    events.add(CombatSoundEvent.TankExplosion)
  }

  private fun circleIntersectsRect(cx: Float, cy: Float, r: Float, rect: WallRect): Boolean {
    val closestX = cx.coerceIn(rect.left, rect.right)
    val closestY = cy.coerceIn(rect.top, rect.bottom)
    val dx = cx - closestX
    val dy = cy - closestY
    return dx * dx + dy * dy < r * r
  }

  private fun spawnPixelBurst(
    cx: Float,
    cy: Float,
    count: Int,
    isP1Color: Boolean,
    isWallColor: Boolean,
  ) {
    repeat(count) {
      val ang = Random.nextFloat() * 2f * PI.toFloat()
      val spd = 0.16f + Random.nextFloat() * 0.55f
      val life = 0.20f + Random.nextFloat() * 0.30f
      particles.add(
        PixelParticle(
          x = cx,
          y = cy,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd,
          life = life,
          maxLife = life,
          isP1Color = isP1Color,
          isWallColor = isWallColor,
        )
      )
    }
  }

  private fun updateParticles(dt: Float) {
    val it = particles.iterator()
    while (it.hasNext()) {
      val p = it.next()
      p.x += p.vx * dt
      p.y += p.vy * dt
      p.vx *= 0.94f
      p.vy *= 0.94f
      p.life -= dt
      if (p.life <= 0f) it.remove()
    }
  }

  private fun normalizeAngle(rad: Float): Float {
    var a = rad
    while (a > PI.toFloat()) a -= 2f * PI.toFloat()
    while (a < -PI.toFloat()) a += 2f * PI.toFloat()
    return a
  }

  fun snapshot(cpuStatusLabel: String = "PATROL"): CombatSnapshot =
    CombatSnapshot(
      p1Tank = p1Tank.copy(),
      p2Tank = p2Tank.copy(),
      shells = shells.map { it.copy() },
      walls = walls.toList(),
      particles = particles.map { it.copy() },
      metrics = metrics,
      screenShake = screenShake,
      roundFlashSec = roundFlashSec,
      lastScorerIsP1 = lastScorerIsP1,
      cpuStatusLabel = cpuStatusLabel,
    )
}
