package com.example.engine

import com.example.model.GoalGuardWidth
import com.example.model.MatchSettings
import com.example.model.PlayfieldId
import com.example.model.PuckSetup
import com.example.model.PuckShape
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class PhysicsEngine(initialSettings: MatchSettings = MatchSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    private const val CELEBRATION_DURATION_SEC = 1.45f
    private const val INV_SQRT2 = 0.70710677f
  }

  private var settings: MatchSettings = initialSettings
  private var nextBearingId = 1

  var p1Turret = TurretState(ammoCount = ArenaGeometry.TOTAL_BEARINGS_PER_PLAYER)
    private set

  var p2Turret = TurretState(ammoCount = ArenaGeometry.TOTAL_BEARINGS_PER_PLAYER)
    private set

  val bearings = mutableListOf<BallBearing>()
  val pucks = mutableListOf<Puck>()
  val obstacles = mutableListOf<Obstacle>()
  val sparks = mutableListOf<SparkParticle>()
  val shockRings = mutableListOf<ShockRing>()

  var goalCelebration = GoalCelebrationState()
    private set

  var metrics = MatchMetrics()
    private set

  var screenShake: Float = 0f
    private set

  var p1FireHeld: Boolean = false
  var p2FireHeld: Boolean = false

  private var p1ScoreTriggered = false
  private var p2ScoreTriggered = false
  private var currentRallyLastSide: Boolean? = null

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: MatchSettings) {
    settings = newSettings
    nextBearingId = 1
    bearings.clear()
    sparks.clear()
    shockRings.clear()
    p1Turret = TurretState(ammoCount = ArenaGeometry.TOTAL_BEARINGS_PER_PLAYER)
    p2Turret = TurretState(ammoCount = ArenaGeometry.TOTAL_BEARINGS_PER_PLAYER)
    goalCelebration = GoalCelebrationState()
    metrics = MatchMetrics()
    screenShake = 0f
    p1FireHeld = false
    p2FireHeld = false
    p1ScoreTriggered = false
    p2ScoreTriggered = false
    currentRallyLastSide = null
    rebuildObstacles(newSettings.playfield)
    spawnCenterPucks(newSettings.puckSetup)
  }

  fun updateLiveSettings(newSettings: MatchSettings) {
    val playfieldChanged = settings.playfield != newSettings.playfield
    val puckSetupChanged = settings.puckSetup != newSettings.puckSetup
    settings = newSettings
    if (playfieldChanged) {
      rebuildObstacles(newSettings.playfield)
      spawnCenterPucks(newSettings.puckSetup)
      // Gently clear any active bearings out of newly placed obstacle interiors
      for (b in bearings) {
        if (b.state == BearingState.ON_COURT) {
          resolveBearingObstacles(b, events = null)
        }
      }
    } else if (puckSetupChanged) {
      spawnCenterPucks(newSettings.puckSetup)
    }
  }

  private fun rebuildObstacles(playfieldId: PlayfieldId) {
    obstacles.clear()
    obstacles.addAll(PlayfieldLayouts.obstaclesFor(playfieldId))
  }

  fun spawnCenterPucks(puckSetup: PuckSetup) {
    pucks.clear()
    when (puckSetup) {
      PuckSetup.DUAL_PUCKS -> {
        pucks.add(
          Puck(
            id = 1,
            shape = PuckShape.STAR,
            x = ArenaGeometry.CENTER_X - 0.088f,
            y = ArenaGeometry.CENTER_Y,
            vx = 0f,
            vy = 0f,
            radius = 0.050f,
            mass = 3.1f,
          )
        )
        pucks.add(
          Puck(
            id = 2,
            shape = PuckShape.TRIANGLE,
            x = ArenaGeometry.CENTER_X + 0.088f,
            y = ArenaGeometry.CENTER_Y,
            vx = 0f,
            vy = 0f,
            radius = 0.047f,
            mass = 2.6f,
          )
        )
      }
      PuckSetup.SINGLE_POWER_PUCK -> {
        pucks.add(
          Puck(
            id = 1,
            shape = PuckShape.STAR,
            x = ArenaGeometry.CENTER_X,
            y = ArenaGeometry.CENTER_Y,
            vx = 0f,
            vy = 0f,
            radius = 0.066f,
            mass = 4.4f,
          )
        )
      }
    }
    // Ensure pucks do not overlap a center obstacle (e.g., if Diamond Chicane or Twin Pillars)
    for (p in pucks) {
      resolvePuckObstacles(p, events = null)
    }
  }

  fun setP1TargetAngle(angleDeg: Float) {
    val clamped = angleDeg.coerceIn(-ArenaGeometry.MAX_AIM_ANGLE_DEG, ArenaGeometry.MAX_AIM_ANGLE_DEG)
    p1Turret = p1Turret.copy(targetAngleDeg = clamped)
  }

  fun setP2TargetAngle(angleDeg: Float) {
    val clamped = angleDeg.coerceIn(-ArenaGeometry.MAX_AIM_ANGLE_DEG, ArenaGeometry.MAX_AIM_ANGLE_DEG)
    p2Turret = p2Turret.copy(targetAngleDeg = clamped)
  }

  fun tryFire(isP1: Boolean, events: MutableList<PhysicsSoundEvent>): Boolean {
    if (goalCelebration.active) return false
    val turret = if (isP1) p1Turret else p2Turret
    if (turret.cooldownRemainingSec > 0f || turret.ammoCount <= 0) return false

    val rad = turret.angleDeg * (PI.toFloat() / 180f)
    val dirX = if (isP1) sin(rad) else -sin(rad)
    val dirY = if (isP1) -cos(rad) else cos(rad)
    val muzzleX = ArenaGeometry.CENTER_X + dirX * 0.082f
    val muzzleY = (if (isP1) ArenaGeometry.P1_TURRET_Y else ArenaGeometry.P2_TURRET_Y) + dirY * 0.082f

    val bearing =
      BallBearing(
        id = nextBearingId++,
        x = muzzleX,
        y = muzzleY,
        vx = dirX * ArenaGeometry.BEARING_SPEED,
        vy = dirY * ArenaGeometry.BEARING_SPEED,
        ownerIsP1 = isP1,
        state = BearingState.ON_COURT,
        muzzleGraceSec = 0.14f,
      )
    bearings.add(bearing)

    if (isP1) {
      p1Turret =
        p1Turret.copy(
          ammoCount = p1Turret.ammoCount - 1,
          cooldownRemainingSec = ArenaGeometry.FIRE_COOLDOWN_SEC,
          recoilProgress = 1f,
        )
      metrics = metrics.copy(p1ShotsFired = metrics.p1ShotsFired + 1)
    } else {
      p2Turret =
        p2Turret.copy(
          ammoCount = p2Turret.ammoCount - 1,
          cooldownRemainingSec = ArenaGeometry.FIRE_COOLDOWN_SEC,
          recoilProgress = 1f,
        )
      metrics = metrics.copy(p2ShotsFired = metrics.p2ShotsFired + 1)
    }

    // Muzzle flash sparks
    repeat(5) {
      val spread = (Random.nextFloat() - 0.5f) * 0.7f
      val spd = 0.35f + Random.nextFloat() * 0.45f
      val sx = dirX * cos(spread) - dirY * sin(spread)
      val sy = dirX * sin(spread) + dirY * cos(spread)
      sparks.add(
        SparkParticle(
          x = muzzleX,
          y = muzzleY,
          vx = sx * spd,
          vy = sy * spd,
          life = 0.16f,
          maxLife = 0.16f,
          isP1Color = isP1,
        )
      )
    }

    events.add(PhysicsSoundEvent.ShotFired(isP1))
    return true
  }

  /**
   * Advances simulation by 1 fixed 120Hz step (1/120 s).
   * Returns true if a match-winning goal just completed its celebration.
   */
  fun step(events: MutableList<PhysicsSoundEvent>): Boolean {
    val dt = FIXED_DT
    var matchCompleted = false

    // Decay screen shake & obstacle flash timers
    screenShake = max(0f, screenShake - dt * 2.8f)
    for (i in obstacles.indices) {
      when (val obs = obstacles[i]) {
        is Obstacle.Circle -> if (obs.flashTimer > 0f) obs.flashTimer = max(0f, obs.flashTimer - dt)
        is Obstacle.Capsule -> if (obs.flashTimer > 0f) obs.flashTimer = max(0f, obs.flashTimer - dt)
      }
    }

    // Update particles & shock rings at normal speed
    updateParticlesAndRings(dt)

    if (goalCelebration.active) {
      val newRem = goalCelebration.remainingSec - dt
      // Slow-motion physics at 0.22x time scale during celebration
      val slowDt = dt * 0.22f
      stepMotion(slowDt, events = null, detectGoals = false)
      if (newRem <= 0f) {
        goalCelebration = GoalCelebrationState()
        val p1Won = metrics.p1Score >= settings.targetGoalLimit
        val p2Won = metrics.p2Score >= settings.targetGoalLimit
        if (p1Won || p2Won) {
          matchCompleted = true
        } else {
          spawnCenterPucks(settings.puckSetup)
          p1ScoreTriggered = false
          p2ScoreTriggered = false
        }
      } else {
        goalCelebration = goalCelebration.copy(remainingSec = newRem)
      }
      return matchCompleted
    }

    metrics = metrics.copy(elapsedMatchSec = metrics.elapsedMatchSec + dt)

    // Swivel turrets smoothly toward target angle
    p1Turret = stepTurret(p1Turret, dt)
    p2Turret = stepTurret(p2Turret, dt)

    if (p1FireHeld) tryFire(isP1 = true, events = events)
    if (p2FireHeld) tryFire(isP1 = false, events = events)

    stepMotion(dt, events = events, detectGoals = true)
    return false
  }

  private fun stepTurret(t: TurretState, dt: Float): TurretState {
    val diff = t.targetAngleDeg - t.angleDeg
    val maxDelta = ArenaGeometry.TURRET_SWIVEL_DEG_PER_SEC * dt
    val newAngle =
      if (abs(diff) <= maxDelta) t.targetAngleDeg
      else t.angleDeg + if (diff > 0f) maxDelta else -maxDelta
    return t.copy(
      angleDeg = newAngle,
      cooldownRemainingSec = max(0f, t.cooldownRemainingSec - dt),
      recoilProgress = max(0f, t.recoilProgress - dt * 8.5f),
    )
  }

  private fun stepMotion(
    dt: Float,
    events: MutableList<PhysicsSoundEvent>?,
    detectGoals: Boolean,
  ) {
    val bearingDamp = exp(-0.82f * dt)
    val puckDamp = exp(-1.12f * dt)
    val spinDamp = exp(-1.45f * dt)

    // Move pucks
    for (p in pucks) {
      p.x += p.vx * dt
      p.y += p.vy * dt
      p.vx *= puckDamp
      p.vy *= puckDamp
      p.angleRad += p.angularVelocity * dt
      p.angularVelocity *= spinDamp
      if (abs(p.vx) < 0.002f && abs(p.vy) < 0.002f) {
        p.vx = 0f
        p.vy = 0f
      }
    }

    // Move bearings & handle gutter capture / reload
    val toRemove = ArrayList<Int>()
    for (idx in bearings.indices) {
      val b = bearings[idx]
      b.trailX = b.x
      b.trailY = b.y
      if (b.muzzleGraceSec > 0f) b.muzzleGraceSec = max(0f, b.muzzleGraceSec - dt)

      if (b.state == BearingState.ON_COURT) {
        b.x += b.vx * dt
        b.y += b.vy * dt
        b.vx *= bearingDamp
        b.vy *= bearingDamp

        val speed = hypot(b.vx, b.vy)
        // Subtle crown slope when bearing nearly stalls in mid-court so all 40 bearings keep circulating
        if (speed < 0.14f && b.muzzleGraceSec <= 0f) {
          val pushDir = if (b.x < ArenaGeometry.CENTER_X) -1f else 1f
          b.vx += pushDir * 0.24f * dt
        }

        // Capture into left/right side return gutters when slow near edges
        if (b.muzzleGraceSec <= 0f && speed < 0.36f) {
          if (b.x <= ArenaGeometry.COURT_LEFT + ArenaGeometry.BEARING_RADIUS + 0.012f) {
            b.state = BearingState.IN_GUTTER
            b.gutterSide = -1
            b.vx = 0f
          } else if (b.x >= ArenaGeometry.COURT_RIGHT - ArenaGeometry.BEARING_RADIUS - 0.012f) {
            b.state = BearingState.IN_GUTTER
            b.gutterSide = 1
            b.vx = 0f
          }
        }

        // End trough capture if a bearing slips straight into top or bottom goal end trough
        if (b.muzzleGraceSec <= 0f) {
          if (b.y < ArenaGeometry.TOP_GOAL_Y - 0.01f) {
            reloadBearingToPlayer(isP1 = false, events = events)
            toRemove.add(idx)
          } else if (b.y > ArenaGeometry.BOTTOM_GOAL_Y + 0.01f) {
            reloadBearingToPlayer(isP1 = true, events = events)
            toRemove.add(idx)
          }
        }
      } else {
        // IN_GUTTER: smoothly center in gutter channel & accelerate toward nearest end trough
        val targetX =
          if (b.gutterSide < 0) ArenaGeometry.LEFT_GUTTER_X else ArenaGeometry.RIGHT_GUTTER_X
        b.x += (targetX - b.x) * min(1f, 18f * dt)
        val slopeAccel = if (b.y < ArenaGeometry.CENTER_Y) -1.55f else 1.55f
        b.vy = (b.vy + slopeAccel * dt).coerceIn(-1.25f, 1.25f)
        b.y += b.vy * dt

        if (b.y < ArenaGeometry.TOP_GOAL_Y) {
          reloadBearingToPlayer(isP1 = false, events = events)
          toRemove.add(idx)
        } else if (b.y > ArenaGeometry.BOTTOM_GOAL_Y) {
          reloadBearingToPlayer(isP1 = true, events = events)
          toRemove.add(idx)
        }
      }
    }

    for (i in toRemove.indices.reversed()) {
      bearings.removeAt(toRemove[i])
    }

    // Court boundaries, 45° beveled corners, goal guards, and obstacles
    for (b in bearings) {
      if (b.state == BearingState.ON_COURT) {
        resolveCircleCourtWalls(
          x = b.x,
          y = b.y,
          vx = b.vx,
          vy = b.vy,
          radius = ArenaGeometry.BEARING_RADIUS,
          restitution = 0.80f,
          ignoreOwnEndWall = b.muzzleGraceSec > 0f,
        ) { nx, ny, nvx, nvy ->
          b.x = nx
          b.y = ny
          b.vx = nvx
          b.vy = nvy
        }
        resolveBearingObstacles(b, events)
      }
    }

    for (p in pucks) {
      resolveCircleCourtWalls(
        x = p.x,
        y = p.y,
        vx = p.vx,
        vy = p.vy,
        radius = p.radius,
        restitution = 0.82f,
        ignoreOwnEndWall = false,
      ) { nx, ny, nvx, nvy ->
        p.x = nx
        p.y = ny
        p.vx = nvx
        p.vy = nvy
      }
      resolvePuckObstacles(p, events)
    }

    // Circle-to-circle collisions: Bearing <-> Bearing
    val onCourtBearings = bearings.filter { it.state == BearingState.ON_COURT }
    for (i in 0 until onCourtBearings.size) {
      val a = onCourtBearings[i]
      for (j in i + 1 until onCourtBearings.size) {
        val b = onCourtBearings[j]
        val dx = b.x - a.x
        val dy = b.y - a.y
        val minDist = ArenaGeometry.BEARING_RADIUS * 2f
        val distSq = dx * dx + dy * dy
        if (distSq < minDist * minDist && distSq > 1e-9f) {
          val dist = sqrt(distSq)
          val nx = dx / dist
          val ny = dy / dist
          val overlap = (minDist - dist) * 0.5f
          a.x -= nx * overlap
          a.y -= ny * overlap
          b.x += nx * overlap
          b.y += ny * overlap

          val rvx = b.vx - a.vx
          val rvy = b.vy - a.vy
          val velAlongNormal = rvx * nx + rvy * ny
          if (velAlongNormal < 0f) {
            val impulse = -(1f + 0.90f) * velAlongNormal * 0.5f
            a.vx -= impulse * nx
            a.vy -= impulse * ny
            b.vx += impulse * nx
            b.vy += impulse * ny
            if (events != null && abs(velAlongNormal) > 0.32f) {
              events.add(PhysicsSoundEvent.BearingClack(min(1f, abs(velAlongNormal) / 2.2f)))
            }
          }
        }
      }
    }

    // Bearing <-> Puck collisions (with tangential angular spin torque)
    for (b in onCourtBearings) {
      for (p in pucks) {
        val dx = p.x - b.x
        val dy = p.y - b.y
        val minDist = ArenaGeometry.BEARING_RADIUS + p.radius
        val distSq = dx * dx + dy * dy
        if (distSq < minDist * minDist && distSq > 1e-9f) {
          val dist = sqrt(distSq)
          val nx = dx / dist
          val ny = dy / dist
          val overlap = minDist - dist
          val invMassB = 1f
          val invMassP = 1f / p.mass
          val totalInv = invMassB + invMassP

          b.x -= nx * overlap * (invMassB / totalInv)
          b.y -= ny * overlap * (invMassB / totalInv)
          p.x += nx * overlap * (invMassP / totalInv)
          p.y += ny * overlap * (invMassP / totalInv)

          val rvx = p.vx - b.vx
          val rvy = p.vy - b.vy
          val velAlongNormal = rvx * nx + rvy * ny
          if (velAlongNormal < 0f) {
            val restitution = 0.88f
            val j = -(1f + restitution) * velAlongNormal / totalInv
            b.vx -= j * invMassB * nx
            b.vy -= j * invMassB * ny
            p.vx += j * invMassP * nx
            p.vy += j * invMassP * ny

            // Tangential spin torque for Star / Triangle pucks
            val tx = -ny
            val ty = nx
            val relTangential = rvx * tx + rvy * ty
            val torqueScale = if (p.shape == PuckShape.TRIANGLE) 18f else 13f
            p.angularVelocity =
              (p.angularVelocity - relTangential * torqueScale / p.mass).coerceIn(-22f, 22f)

            val impactSpeed = abs(velAlongNormal)
            if (impactSpeed > 0.25f) {
              p.lastHitByP1 = b.ownerIsP1
              if (events != null) {
                if (b.ownerIsP1) {
                  metrics = metrics.copy(p1PuckHits = metrics.p1PuckHits + 1)
                } else {
                  metrics = metrics.copy(p2PuckHits = metrics.p2PuckHits + 1)
                }
                if (currentRallyLastSide != b.ownerIsP1) {
                  currentRallyLastSide = b.ownerIsP1
                  val nextRally = metrics.currentRallyHits + 1
                  metrics =
                    metrics.copy(
                      currentRallyHits = nextRally,
                      longestRallyHits = max(metrics.longestRallyHits, nextRally),
                    )
                }
                events.add(
                  PhysicsSoundEvent.PuckClang(
                    isStar = p.shape == PuckShape.STAR,
                    intensity = min(1f, impactSpeed / 2.2f),
                    isP1Hit = b.ownerIsP1,
                  )
                )
              }
              spawnSparks(
                cx = b.x + nx * ArenaGeometry.BEARING_RADIUS,
                cy = b.y + ny * ArenaGeometry.BEARING_RADIUS,
                count = 7,
                isP1Color = b.ownerIsP1,
                isHotGold = true,
              )
            }
          }
        }
      }
    }

    // Puck <-> Puck collisions
    for (i in 0 until pucks.size) {
      for (j in i + 1 until pucks.size) {
        val a = pucks[i]
        val b = pucks[j]
        val dx = b.x - a.x
        val dy = b.y - a.y
        val minDist = a.radius + b.radius
        val distSq = dx * dx + dy * dy
        if (distSq < minDist * minDist && distSq > 1e-9f) {
          val dist = sqrt(distSq)
          val nx = dx / dist
          val ny = dy / dist
          val overlap = minDist - dist
          val invA = 1f / a.mass
          val invB = 1f / b.mass
          val totalInv = invA + invB
          a.x -= nx * overlap * (invA / totalInv)
          a.y -= ny * overlap * (invA / totalInv)
          b.x += nx * overlap * (invB / totalInv)
          b.y += ny * overlap * (invB / totalInv)

          val rvx = b.vx - a.vx
          val rvy = b.vy - a.vy
          val velAlongNormal = rvx * nx + rvy * ny
          if (velAlongNormal < 0f) {
            val impulse = -(1f + 0.90f) * velAlongNormal / totalInv
            a.vx -= impulse * invA * nx
            a.vy -= impulse * invA * ny
            b.vx += impulse * invB * nx
            b.vy += impulse * invB * ny

            val tx = -ny
            val ty = nx
            val relTan = rvx * tx + rvy * ty
            a.angularVelocity = (a.angularVelocity + relTan * 5f).coerceIn(-18f, 18f)
            b.angularVelocity = (b.angularVelocity - relTan * 5f).coerceIn(-18f, 18f)

            if (events != null && abs(velAlongNormal) > 0.2f) {
              events.add(
                PhysicsSoundEvent.PuckClang(
                  isStar = true,
                  intensity = min(1f, abs(velAlongNormal) / 1.4f),
                  isP1Hit = null,
                )
              )
              spawnSparks(
                cx = a.x + nx * a.radius,
                cy = a.y + ny * a.radius,
                count = 10,
                isP1Color = true,
                isHotGold = true,
              )
            }
          }
        }
      }
    }

    // Goal Detection
    if (detectGoals) {
      val halfMouth = settings.goalGuardWidth.halfMouthWidth
      val goalLeft = ArenaGeometry.CENTER_X - halfMouth
      val goalRight = ArenaGeometry.CENTER_X + halfMouth
      for (p in pucks) {
        val insideMouth = p.x > goalLeft && p.x < goalRight
        if (insideMouth && p.y + p.radius * 0.45f < ArenaGeometry.TOP_GOAL_Y && !p1ScoreTriggered) {
          p1ScoreTriggered = true
          triggerGoal(byP1 = true, goalX = p.x, goalY = ArenaGeometry.TOP_GOAL_Y, events = events)
          break
        } else if (
          insideMouth && p.y - p.radius * 0.45f > ArenaGeometry.BOTTOM_GOAL_Y && !p2ScoreTriggered
        ) {
          p2ScoreTriggered = true
          triggerGoal(
            byP1 = false,
            goalX = p.x,
            goalY = ArenaGeometry.BOTTOM_GOAL_Y,
            events = events,
          )
          break
        }
      }
    }
  }

  private fun triggerGoal(
    byP1: Boolean,
    goalX: Float,
    goalY: Float,
    events: MutableList<PhysicsSoundEvent>?,
  ) {
    metrics =
      metrics.copy(
        p1Score = if (byP1) metrics.p1Score + 1 else metrics.p1Score,
        p2Score = if (!byP1) metrics.p2Score + 1 else metrics.p2Score,
        currentRallyHits = 0,
      )
    currentRallyLastSide = null
    goalCelebration =
      GoalCelebrationState(
        active = true,
        scoredByP1 = byP1,
        remainingSec = CELEBRATION_DURATION_SEC,
        goalX = goalX,
        goalY = goalY,
      )
    screenShake = 1.0f
    shockRings.add(
      ShockRing(
        x = goalX,
        y = goalY,
        radius = 0.04f,
        maxRadius = 0.55f,
        life = 0.75f,
        maxLife = 0.75f,
        colorType = if (byP1) 0 else 1,
      )
    )
    spawnSparks(cx = goalX, cy = goalY, count = 26, isP1Color = byP1, isHotGold = true)
    events?.add(PhysicsSoundEvent.GoalScored(byP1))
  }

  private fun reloadBearingToPlayer(isP1: Boolean, events: MutableList<PhysicsSoundEvent>?) {
    if (isP1) {
      p1Turret = p1Turret.copy(ammoCount = p1Turret.ammoCount + 1)
    } else {
      p2Turret = p2Turret.copy(ammoCount = p2Turret.ammoCount + 1)
    }
    events?.add(PhysicsSoundEvent.GutterReload(isP1))
  }

  private inline fun resolveCircleCourtWalls(
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    radius: Float,
    restitution: Float,
    ignoreOwnEndWall: Boolean,
    apply: (Float, Float, Float, Float) -> Unit,
  ) {
    var nx = x
    var ny = y
    var nvx = vx
    var nvy = vy

    // Left & Right side walls
    if (nx - radius < ArenaGeometry.COURT_LEFT) {
      nx = ArenaGeometry.COURT_LEFT + radius
      if (nvx < 0f) nvx = -nvx * restitution
    } else if (nx + radius > ArenaGeometry.COURT_RIGHT) {
      nx = ArenaGeometry.COURT_RIGHT - radius
      if (nvx > 0f) nvx = -nvx * restitution
    }

    // 45° Corner Bevel Deflectors
    val bevel = ArenaGeometry.BEVEL_SIZE
    // Top-left bevel: point (COURT_LEFT, TOP_GOAL_Y + bevel), inward normal (+1/sqrt2, +1/sqrt2)
    resolveBevelPlane(
      nx, ny, nvx, nvy, radius, restitution,
      px = ArenaGeometry.COURT_LEFT,
      py = ArenaGeometry.TOP_GOAL_Y + bevel,
      normX = INV_SQRT2,
      normY = INV_SQRT2,
    ) { ax, ay, avx, avy -> nx = ax; ny = ay; nvx = avx; nvy = avy }

    // Top-right bevel: point (COURT_RIGHT, TOP_GOAL_Y + bevel), inward normal (-1/sqrt2, +1/sqrt2)
    resolveBevelPlane(
      nx, ny, nvx, nvy, radius, restitution,
      px = ArenaGeometry.COURT_RIGHT,
      py = ArenaGeometry.TOP_GOAL_Y + bevel,
      normX = -INV_SQRT2,
      normY = INV_SQRT2,
    ) { ax, ay, avx, avy -> nx = ax; ny = ay; nvx = avx; nvy = avy }

    // Bottom-left bevel: point (COURT_LEFT, BOTTOM_GOAL_Y - bevel), inward normal (+1/sqrt2, -1/sqrt2)
    resolveBevelPlane(
      nx, ny, nvx, nvy, radius, restitution,
      px = ArenaGeometry.COURT_LEFT,
      py = ArenaGeometry.BOTTOM_GOAL_Y - bevel,
      normX = INV_SQRT2,
      normY = -INV_SQRT2,
    ) { ax, ay, avx, avy -> nx = ax; ny = ay; nvx = avx; nvy = avy }

    // Bottom-right bevel: point (COURT_RIGHT, BOTTOM_GOAL_Y - bevel), inward normal (-1/sqrt2, -1/sqrt2)
    resolveBevelPlane(
      nx, ny, nvx, nvy, radius, restitution,
      px = ArenaGeometry.COURT_RIGHT,
      py = ArenaGeometry.BOTTOM_GOAL_Y - bevel,
      normX = -INV_SQRT2,
      normY = -INV_SQRT2,
    ) { ax, ay, avx, avy -> nx = ax; ny = ay; nvx = avx; nvy = avy }

    // Goal Guard Bumpers with rounded Goal-Post corners
    if (!ignoreOwnEndWall) {
      val halfMouth = settings.goalGuardWidth.halfMouthWidth
      val goalLeft = ArenaGeometry.CENTER_X - halfMouth
      val goalRight = ArenaGeometry.CENTER_X + halfMouth
      val gr = ArenaGeometry.GOAL_GUARD_RADIUS

      // Top Left & Top Right goal guards
      resolveCircleCapsuleCollision(
        nx, ny, nvx, nvy, radius,
        ArenaGeometry.COURT_LEFT, ArenaGeometry.TOP_GOAL_Y, goalLeft, ArenaGeometry.TOP_GOAL_Y,
        gr, restitution,
      ) { ax, ay, avx, avy, _ -> nx = ax; ny = ay; nvx = avx; nvy = avy }

      resolveCircleCapsuleCollision(
        nx, ny, nvx, nvy, radius,
        goalRight, ArenaGeometry.TOP_GOAL_Y, ArenaGeometry.COURT_RIGHT, ArenaGeometry.TOP_GOAL_Y,
        gr, restitution,
      ) { ax, ay, avx, avy, _ -> nx = ax; ny = ay; nvx = avx; nvy = avy }

      // Bottom Left & Bottom Right goal guards
      resolveCircleCapsuleCollision(
        nx, ny, nvx, nvy, radius,
        ArenaGeometry.COURT_LEFT, ArenaGeometry.BOTTOM_GOAL_Y, goalLeft, ArenaGeometry.BOTTOM_GOAL_Y,
        gr, restitution,
      ) { ax, ay, avx, avy, _ -> nx = ax; ny = ay; nvx = avx; nvy = avy }

      resolveCircleCapsuleCollision(
        nx, ny, nvx, nvy, radius,
        goalRight, ArenaGeometry.BOTTOM_GOAL_Y, ArenaGeometry.COURT_RIGHT, ArenaGeometry.BOTTOM_GOAL_Y,
        gr, restitution,
      ) { ax, ay, avx, avy, _ -> nx = ax; ny = ay; nvx = avx; nvy = avy }
    }

    apply(nx, ny, nvx, nvy)
  }

  private inline fun resolveBevelPlane(
    x: Float,
    y: Float,
    vx: Float,
    vy: Float,
    radius: Float,
    restitution: Float,
    px: Float,
    py: Float,
    normX: Float,
    normY: Float,
    apply: (Float, Float, Float, Float) -> Unit,
  ) {
    val signedDist = (x - px) * normX + (y - py) * normY
    if (signedDist < radius) {
      val push = radius - signedDist
      val nx = x + normX * push
      val ny = y + normY * push
      val vn = vx * normX + vy * normY
      if (vn < 0f) {
        val nvx = vx - (1f + restitution) * vn * normX
        val nvy = vy - (1f + restitution) * vn * normY
        apply(nx, ny, nvx, nvy)
      } else {
        apply(nx, ny, vx, vy)
      }
    }
  }

  private fun resolveBearingObstacles(
    b: BallBearing,
    events: MutableList<PhysicsSoundEvent>?,
  ) {
    for (obs in obstacles) {
      when (obs) {
        is Obstacle.Circle -> {
          val dx = b.x - obs.x
          val dy = b.y - obs.y
          val minDist = ArenaGeometry.BEARING_RADIUS + obs.radius
          val distSq = dx * dx + dy * dy
          if (distSq < minDist * minDist && distSq > 1e-9f) {
            val dist = sqrt(distSq)
            val nx = dx / dist
            val ny = dy / dist
            b.x = obs.x + nx * minDist
            b.y = obs.y + ny * minDist
            val vn = b.vx * nx + b.vy * ny
            if (vn < 0f) {
              val rest = if (obs.isBumper) 1.05f else 0.85f
              b.vx -= (1f + rest) * vn * nx
              b.vy -= (1f + rest) * vn * ny
              if (obs.isBumper) {
                b.vx += nx * 0.65f
                b.vy += ny * 0.65f
                val spd = hypot(b.vx, b.vy)
                if (spd > 2.65f) {
                  b.vx = b.vx / spd * 2.65f
                  b.vy = b.vy / spd * 2.65f
                }
                triggerBumperEffects(obs, b.x, b.y, b.ownerIsP1, abs(vn), events)
              } else {
                obs.flashTimer = 0.14f
                if (events != null && abs(vn) > 0.35f) {
                  events.add(PhysicsSoundEvent.BearingClack(min(1f, abs(vn) / 2.2f)))
                  spawnSparks(obs.x + nx * obs.radius, obs.y + ny * obs.radius, 4, b.ownerIsP1)
                }
              }
            }
          }
        }
        is Obstacle.Capsule -> {
          resolveCircleCapsuleCollision(
            b.x, b.y, b.vx, b.vy, ArenaGeometry.BEARING_RADIUS,
            obs.x1, obs.y1, obs.x2, obs.y2, obs.radius, 0.85f,
          ) { nx, ny, nvx, nvy, hitSpeed ->
            b.x = nx
            b.y = ny
            b.vx = nvx
            b.vy = nvy
            if (hitSpeed > 0.25f) {
              obs.flashTimer = 0.14f
              if (events != null) {
                events.add(PhysicsSoundEvent.BearingClack(min(1f, hitSpeed / 2.2f)))
                spawnSparks(nx, ny, 4, b.ownerIsP1)
              }
            }
          }
        }
      }
    }
  }

  private fun resolvePuckObstacles(
    p: Puck,
    events: MutableList<PhysicsSoundEvent>?,
  ) {
    for (obs in obstacles) {
      when (obs) {
        is Obstacle.Circle -> {
          val dx = p.x - obs.x
          val dy = p.y - obs.y
          val minDist = p.radius + obs.radius
          val distSq = dx * dx + dy * dy
          if (distSq < minDist * minDist && distSq > 1e-9f) {
            val dist = sqrt(distSq)
            val nx = dx / dist
            val ny = dy / dist
            p.x = obs.x + nx * minDist
            p.y = obs.y + ny * minDist
            val vn = p.vx * nx + p.vy * ny
            if (vn < 0f) {
              val rest = if (obs.isBumper) 1.15f else 0.85f
              p.vx -= (1f + rest) * vn * nx
              p.vy -= (1f + rest) * vn * ny
              if (obs.isBumper) {
                p.vx += nx * 0.52f
                p.vy += ny * 0.52f
                triggerBumperEffects(obs, p.x, p.y, p.lastHitByP1 ?: true, abs(vn), events)
              } else if (abs(vn) > 0.2f) {
                obs.flashTimer = 0.16f
                events?.add(
                  PhysicsSoundEvent.PuckClang(
                    isStar = p.shape == PuckShape.STAR,
                    intensity = min(1f, abs(vn) / 1.5f),
                    isP1Hit = p.lastHitByP1,
                  )
                )
              }
            }
          }
        }
        is Obstacle.Capsule -> {
          resolveCircleCapsuleCollision(
            p.x, p.y, p.vx, p.vy, p.radius,
            obs.x1, obs.y1, obs.x2, obs.y2, obs.radius, 0.84f,
          ) { nx, ny, nvx, nvy, hitSpeed ->
            p.x = nx
            p.y = ny
            p.vx = nvx
            p.vy = nvy
            if (hitSpeed > 0.18f) {
              obs.flashTimer = 0.16f
              events?.add(
                PhysicsSoundEvent.PuckClang(
                  isStar = p.shape == PuckShape.STAR,
                  intensity = min(1f, hitSpeed / 1.4f),
                  isP1Hit = p.lastHitByP1,
                )
              )
            }
          }
        }
      }
    }
  }

  private fun triggerBumperEffects(
    obs: Obstacle.Circle,
    hitX: Float,
    hitY: Float,
    isP1Color: Boolean,
    hitSpeed: Float,
    events: MutableList<PhysicsSoundEvent>?,
  ) {
    obs.flashTimer = 0.26f
    screenShake = max(screenShake, min(0.55f, 0.22f + hitSpeed * 0.2f))
    shockRings.add(
      ShockRing(
        x = obs.x,
        y = obs.y,
        radius = obs.radius,
        maxRadius = obs.radius + 0.14f,
        life = 0.30f,
        maxLife = 0.30f,
        colorType = 2,
      )
    )
    spawnSparks(hitX, hitY, 9, isP1Color, isHotGold = true)
    events?.add(PhysicsSoundEvent.BumperKick(min(1f, 0.45f + hitSpeed * 0.4f)))
  }

  private inline fun resolveCircleCapsuleCollision(
    cx: Float,
    cy: Float,
    vx: Float,
    vy: Float,
    circleRadius: Float,
    x1: Float,
    y1: Float,
    x2: Float,
    y2: Float,
    capsuleRadius: Float,
    restitution: Float,
    apply: (Float, Float, Float, Float, Float) -> Unit,
  ) {
    val segX = x2 - x1
    val segY = y2 - y1
    val segLenSq = segX * segX + segY * segY
    val t =
      if (segLenSq > 1e-9f) (((cx - x1) * segX + (cy - y1) * segY) / segLenSq).coerceIn(0f, 1f)
      else 0f
    val closestX = x1 + segX * t
    val closestY = y1 + segY * t
    val dx = cx - closestX
    val dy = cy - closestY
    val minDist = circleRadius + capsuleRadius
    val distSq = dx * dx + dy * dy
    if (distSq < minDist * minDist && distSq > 1e-9f) {
      val dist = sqrt(distSq)
      val nx = dx / dist
      val ny = dy / dist
      val posX = closestX + nx * minDist
      val posY = closestY + ny * minDist
      val vn = vx * nx + vy * ny
      if (vn < 0f) {
        val nvx = vx - (1f + restitution) * vn * nx
        val nvy = vy - (1f + restitution) * vn * ny
        apply(posX, posY, nvx, nvy, abs(vn))
      } else {
        apply(posX, posY, vx, vy, 0f)
      }
    }
  }

  private fun spawnSparks(
    cx: Float,
    cy: Float,
    count: Int,
    isP1Color: Boolean,
    isHotGold: Boolean = false,
  ) {
    repeat(count) {
      val angle = Random.nextFloat() * 2f * PI.toFloat()
      val spd = 0.25f + Random.nextFloat() * 0.85f
      val life = 0.14f + Random.nextFloat() * 0.18f
      sparks.add(
        SparkParticle(
          x = cx,
          y = cy,
          vx = cos(angle) * spd,
          vy = sin(angle) * spd,
          life = life,
          maxLife = life,
          isP1Color = isP1Color,
          isHotGold = isHotGold && Random.nextFloat() < 0.45f,
        )
      )
    }
  }

  private fun updateParticlesAndRings(dt: Float) {
    val sparkIt = sparks.iterator()
    while (sparkIt.hasNext()) {
      val s = sparkIt.next()
      s.x += s.vx * dt
      s.y += s.vy * dt
      s.vx *= 0.94f
      s.vy *= 0.94f
      s.life -= dt
      if (s.life <= 0f) sparkIt.remove()
    }
    val ringIt = shockRings.iterator()
    while (ringIt.hasNext()) {
      val r = ringIt.next()
      r.life -= dt
      val progress = 1f - (r.life / r.maxLife).coerceIn(0f, 1f)
      r.radius = r.radius + (r.maxRadius - r.radius) * min(1f, dt * 8f + progress * 0.08f)
      if (r.life <= 0f) ringIt.remove()
    }
  }

  fun snapshot(cpuStatusLabel: String = "TRACKING"): ArenaSnapshot =
    ArenaSnapshot(
      p1Turret = p1Turret,
      p2Turret = p2Turret,
      bearings = bearings.map { it.copy() },
      pucks = pucks.map { it.copy() },
      obstacles =
        obstacles.map {
          when (it) {
            is Obstacle.Circle -> it.copy()
            is Obstacle.Capsule -> it.copy()
          }
        },
      sparks = sparks.map { it.copy() },
      shockRings = shockRings.map { it.copy() },
      goalCelebration = goalCelebration,
      metrics = metrics,
      screenShake = screenShake,
      cpuStatusLabel = cpuStatusLabel,
    )
}
