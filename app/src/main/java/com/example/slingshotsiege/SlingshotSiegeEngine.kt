package com.example.slingshotsiege

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.SiegeFortressVariant
import com.example.model.SlingshotSiegeSettings
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class BlockMaterial(val maxHp: Float) {
  WOOD(55f),
  STONE(115f),
  GLASS(28f),
  TNT(22f),
  CROWN(24f),
}

enum class SlingshotSiegeSoundEvent {
  STRETCH,
  LAUNCH,
  WOOD_SMASH,
  TNT_BOOM,
  CROWN_POP,
  FORTRESS_CLEAR,
}

data class SiegeBlock(
  val id: Int,
  val material: BlockMaterial,
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
  val hpRatio: Float,
  val angleRad: Float = 0f,
)

data class SiegeProjectile(
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val radius: Float,
  val active: Boolean,
)

data class SiegeParticle(
  val x: Float,
  val y: Float,
  val radius: Float,
  val alpha: Float,
  val isExplosion: Boolean,
)

data class SiegeLaneSnapshot(
  val fortressesCleared: Int = 0,
  val crownsRemaining: Int = 3,
  val shotsFired: Int = 0,
  val isAiming: Boolean = false,
  val pullX: Float = 0.24f,
  val pullY: Float = 0.60f,
  val projectile: SiegeProjectile = SiegeProjectile(0.24f, 0.60f, 0f, 0f, 0.038f, false),
  val blocks: List<SiegeBlock> = emptyList(),
  val particles: List<SiegeParticle> = emptyList(),
)

data class SlingshotSiegeSnapshot(
  val targetFortresses: Int = 3,
  val p1Lane: SiegeLaneSnapshot = SiegeLaneSnapshot(),
  val p2Lane: SiegeLaneSnapshot = SiegeLaneSnapshot(),
  val winnerIsP1: Boolean? = null,
)

class SlingshotSiegeEngine(initialSettings: SlingshotSiegeSettings = SlingshotSiegeSettings()) {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val LANE_W = 1.60f
    const val LANE_H = 0.88f
    const val GROUND_Y = 0.78f
    const val SLING_X = 0.24f
    const val SLING_Y = 0.58f
    const val MAX_PULL = 0.19f
    const val LAUNCH_MULT = 11.4f
    const val GRAVITY = 2.05f
    const val BALL_RADIUS = 0.036f
  }

  private class MutableBlock(
    val id: Int,
    val material: BlockMaterial,
    var x: Float,
    var y: Float,
    val w: Float,
    val h: Float,
    var hp: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var angle: Float = 0f,
    var angVel: Float = 0f,
  ) {
    val cx: Float get() = x + w * 0.5f
    val cy: Float get() = y + h * 0.5f
    val hw: Float get() = w * 0.5f
    val hh: Float get() = h * 0.5f
    val diagRadius: Float = hypot(w * 0.5f, h * 0.5f)
    val mass: Float =
      (w * h * 260f * when (material) {
        BlockMaterial.STONE -> 2.8f
        BlockMaterial.WOOD -> 1.35f
        BlockMaterial.TNT -> 1.25f
        BlockMaterial.CROWN -> 1.15f
        BlockMaterial.GLASS -> 0.90f
      }).coerceAtLeast(0.45f)
    val invMass: Float = 1f / mass
    val inertia: Float = (mass * (w * w + h * h) / 12f).coerceAtLeast(0.0012f)
    val invInertia: Float = 1f / inertia
  }

  private class MutableParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var life: Float,
    val maxLife: Float,
    val isExplosion: Boolean,
  )

  private class LaneState {
    var fortressesCleared = 0
    var shotsFired = 0
    var isAiming = false
    var pullX = SLING_X
    var pullY = SLING_Y
    var projActive = false
    var projX = SLING_X
    var projY = SLING_Y
    var projVx = 0f
    var projVy = 0f
    var flightTimer = 0f
    var reloadCooldown = 0f
    var nextBlockId = 1
    val blocks = ArrayList<MutableBlock>(24)
    val particles = ArrayList<MutableParticle>(32)
  }

  private var settings = initialSettings
  private val p1 = LaneState()
  private val p2 = LaneState()
  private var matchSeed = System.nanoTime()
  private var cpuCooldown = 0.9f
  private var winnerIsP1: Boolean? = null
  private val rng = Random(System.nanoTime())

  var snapshot: SlingshotSiegeSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: SlingshotSiegeSettings) {
    val variantChanged = newSettings.variant != settings.variant
    settings = newSettings
    if (variantChanged) {
      buildFortress(p1, matchSeed + p1.fortressesCleared * 31L)
      buildFortress(p2, matchSeed + p2.fortressesCleared * 31L)
    }
    publish()
  }

  fun resetMatch(newSettings: SlingshotSiegeSettings = settings, seed: Long = System.nanoTime()) {
    settings = newSettings
    matchSeed = seed
    winnerIsP1 = null
    cpuCooldown = 0.85f
    resetLane(p1, matchSeed)
    resetLane(p2, matchSeed)
    publish()
  }

  private fun resetLane(lane: LaneState, seed: Long) {
    lane.fortressesCleared = 0
    lane.shotsFired = 0
    lane.isAiming = false
    lane.pullX = SLING_X
    lane.pullY = SLING_Y
    lane.projActive = false
    lane.projX = SLING_X
    lane.projY = SLING_Y
    lane.projVx = 0f
    lane.projVy = 0f
    lane.flightTimer = 0f
    lane.reloadCooldown = 0f
    lane.particles.clear()
    buildFortress(lane, seed)
  }

  private fun buildFortress(lane: LaneState, seed: Long) {
    lane.blocks.clear()
    lane.nextBlockId = 1
    lane.projActive = false
    lane.projX = SLING_X
    lane.projY = SLING_Y
    val r = Random(seed)
    val base = 0.90f + r.nextFloat() * 0.08f
    val y0 = GROUND_Y

    fun add(mat: BlockMaterial, x: Float, y: Float, w: Float, h: Float) {
      lane.blocks.add(MutableBlock(lane.nextBlockId++, mat, x, y, w, h, mat.maxHp))
    }

    when (settings.variant) {
      SiegeFortressVariant.TIMBER_KEEP -> {
        // Two wooden pillar towers + roof + 3 crowns
        add(BlockMaterial.WOOD, base, y0 - 0.16f, 0.055f, 0.16f)
        add(BlockMaterial.WOOD, base + 0.17f, y0 - 0.16f, 0.055f, 0.16f)
        add(BlockMaterial.WOOD, base - 0.02f, y0 - 0.21f, 0.265f, 0.05f)
        add(BlockMaterial.CROWN, base + 0.075f, y0 - 0.075f, 0.075f, 0.075f)

        add(BlockMaterial.GLASS, base + 0.27f, y0 - 0.15f, 0.05f, 0.15f)
        add(BlockMaterial.WOOD, base + 0.44f, y0 - 0.15f, 0.055f, 0.15f)
        add(BlockMaterial.WOOD, base + 0.26f, y0 - 0.20f, 0.25f, 0.05f)
        add(BlockMaterial.CROWN, base + 0.345f, y0 - 0.075f, 0.075f, 0.075f)

        // Upper crown pedestal
        add(BlockMaterial.WOOD, base + 0.05f, y0 - 0.34f, 0.05f, 0.13f)
        add(BlockMaterial.WOOD, base + 0.16f, y0 - 0.34f, 0.05f, 0.13f)
        add(BlockMaterial.WOOD, base + 0.04f, y0 - 0.385f, 0.18f, 0.045f)
        add(BlockMaterial.CROWN, base + 0.092f, y0 - 0.285f, 0.075f, 0.075f)
      }

      SiegeFortressVariant.TNT_CITADEL -> {
        add(BlockMaterial.STONE, base, y0 - 0.17f, 0.06f, 0.17f)
        add(BlockMaterial.TNT, base + 0.08f, y0 - 0.08f, 0.08f, 0.08f)
        add(BlockMaterial.CROWN, base + 0.18f, y0 - 0.075f, 0.075f, 0.075f)
        add(BlockMaterial.STONE, base + 0.27f, y0 - 0.17f, 0.06f, 0.17f)
        add(BlockMaterial.WOOD, base - 0.01f, y0 - 0.22f, 0.35f, 0.05f)

        add(BlockMaterial.TNT, base + 0.37f, y0 - 0.08f, 0.08f, 0.08f)
        add(BlockMaterial.CROWN, base + 0.46f, y0 - 0.075f, 0.075f, 0.075f)
        add(BlockMaterial.GLASS, base + 0.545f, y0 - 0.16f, 0.05f, 0.16f)

        add(BlockMaterial.GLASS, base + 0.08f, y0 - 0.34f, 0.048f, 0.12f)
        add(BlockMaterial.GLASS, base + 0.22f, y0 - 0.34f, 0.048f, 0.12f)
        add(BlockMaterial.CROWN, base + 0.13f, y0 - 0.295f, 0.075f, 0.075f)
        add(BlockMaterial.WOOD, base + 0.06f, y0 - 0.385f, 0.22f, 0.045f)
      }

      SiegeFortressVariant.CRYSTAL_SPIRE -> {
        add(BlockMaterial.GLASS, base, y0 - 0.155f, 0.05f, 0.155f)
        add(BlockMaterial.GLASS, base + 0.16f, y0 - 0.155f, 0.05f, 0.155f)
        add(BlockMaterial.CROWN, base + 0.068f, y0 - 0.075f, 0.075f, 0.075f)
        add(BlockMaterial.WOOD, base - 0.01f, y0 - 0.20f, 0.23f, 0.045f)

        add(BlockMaterial.STONE, base + 0.26f, y0 - 0.155f, 0.055f, 0.155f)
        add(BlockMaterial.TNT, base + 0.34f, y0 - 0.08f, 0.075f, 0.08f)
        add(BlockMaterial.CROWN, base + 0.43f, y0 - 0.075f, 0.075f, 0.075f)
        add(BlockMaterial.GLASS, base + 0.52f, y0 - 0.155f, 0.05f, 0.155f)
        add(BlockMaterial.WOOD, base + 0.25f, y0 - 0.20f, 0.33f, 0.045f)

        add(BlockMaterial.GLASS, base + 0.12f, y0 - 0.33f, 0.05f, 0.13f)
        add(BlockMaterial.GLASS, base + 0.28f, y0 - 0.33f, 0.05f, 0.13f)
        add(BlockMaterial.CROWN, base + 0.188f, y0 - 0.275f, 0.075f, 0.075f)
        add(BlockMaterial.STONE, base + 0.10f, y0 - 0.375f, 0.24f, 0.045f)
      }
    }
  }

  fun setAimPull(isP1: Boolean, targetX: Float, targetY: Float, events: MutableList<SlingshotSiegeSoundEvent>) {
    if (winnerIsP1 != null) return
    val lane = if (isP1) p1 else p2
    if (lane.projActive || lane.reloadCooldown > 0f) return

    val dx = targetX - SLING_X
    val dy = targetY - SLING_Y
    val dist = hypot(dx, dy).coerceAtLeast(1e-4f)
    val clamped = dist.coerceAtMost(MAX_PULL)
    if (!lane.isAiming) events.add(SlingshotSiegeSoundEvent.STRETCH)
    lane.isAiming = true
    lane.pullX = SLING_X + (dx / dist) * clamped
    lane.pullY = SLING_Y + (dy / dist) * clamped
    publish()
  }

  fun releaseSlingshot(isP1: Boolean, events: MutableList<SlingshotSiegeSoundEvent>): Boolean {
    if (winnerIsP1 != null) return false
    val lane = if (isP1) p1 else p2
    if (!lane.isAiming || lane.projActive) {
      lane.isAiming = false
      return false
    }
    lane.isAiming = false
    val dx = SLING_X - lane.pullX
    val dy = SLING_Y - lane.pullY
    val pullDist = hypot(dx, dy)
    if (pullDist < 0.025f) {
      lane.pullX = SLING_X
      lane.pullY = SLING_Y
      publish()
      return false
    }
    lane.projActive = true
    lane.projX = lane.pullX
    lane.projY = lane.pullY
    lane.projVx = dx * LAUNCH_MULT
    lane.projVy = dy * LAUNCH_MULT
    lane.flightTimer = 0f
    lane.shotsFired++
    lane.pullX = SLING_X
    lane.pullY = SLING_Y
    events.add(SlingshotSiegeSoundEvent.LAUNCH)
    publish()
    return true
  }

  fun step(dt: Float, events: MutableList<SlingshotSiegeSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && !p2.projActive && p2.reloadCooldown <= 0f) {
      cpuCooldown -= dt
      if (cpuCooldown <= 0f) {
        executeCpuShot(events)
      }
    }

    stepLane(p1, isP1 = true, dt = dt, events = events)
    stepLane(p2, isP1 = false, dt = dt, events = events)

    publish()
    return winnerIsP1 != null
  }

  private fun executeCpuShot(events: MutableList<SlingshotSiegeSoundEvent>) {
    val target =
      p2.blocks.firstOrNull { it.material == BlockMaterial.TNT }
        ?: p2.blocks.firstOrNull { it.material == BlockMaterial.CROWN }
        ?: p2.blocks.firstOrNull()
    if (target == null) return

    val tx = target.x + target.w * 0.5f
    val ty = target.y + target.h * 0.5f
    val dx = tx - SLING_X
    val dy = ty - SLING_Y
    // Choose a high-arc flight time ~0.72s to compute exact ballistic velocity
    val flightT = 0.68f + (dx * 0.14f)
    val reqVx = dx / flightT
    val reqVy = (dy - 0.5f * GRAVITY * flightT * flightT) / flightT
    val jitter =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.22f
        CpuDifficulty.CHALLENGER -> 0.09f
        CpuDifficulty.ACE -> 0.025f
      }
    val jVx = reqVx * (1f + (rng.nextFloat() - 0.5f) * jitter)
    val jVy = reqVy * (1f + (rng.nextFloat() - 0.5f) * jitter)

    val pullDx = (-jVx / LAUNCH_MULT)
    val pullDy = (-jVy / LAUNCH_MULT)
    val pullLen = hypot(pullDx, pullDy).coerceAtLeast(0.05f)
    val clamped = pullLen.coerceAtMost(MAX_PULL)
    p2.isAiming = true
    p2.pullX = SLING_X + (pullDx / pullLen) * clamped
    p2.pullY = SLING_Y + (pullDy / pullLen) * clamped
    releaseSlingshot(isP1 = false, events = events)

    cpuCooldown =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 1.35f
        CpuDifficulty.CHALLENGER -> 0.85f
        CpuDifficulty.ACE -> 0.50f
      }
  }

  private fun stepLane(
    lane: LaneState,
    isP1: Boolean,
    dt: Float,
    events: MutableList<SlingshotSiegeSoundEvent>,
  ) {
    if (lane.reloadCooldown > 0f) {
      lane.reloadCooldown = (lane.reloadCooldown - dt).coerceAtLeast(0f)
    }

    // Update particles
    val pIter = lane.particles.iterator()
    while (pIter.hasNext()) {
      val pt = pIter.next()
      pt.x += pt.vx * dt
      pt.y += pt.vy * dt
      pt.vy += GRAVITY * 0.5f * dt
      pt.life -= dt
      if (pt.life <= 0f) pIter.remove()
    }

    // Projectile motion & collisions
    if (lane.projActive) {
      lane.flightTimer += dt
      lane.projVy += GRAVITY * dt
      lane.projX += lane.projVx * dt
      lane.projY += lane.projVy * dt

      // Ground bounce
      if (lane.projY + BALL_RADIUS >= GROUND_Y) {
        lane.projY = GROUND_Y - BALL_RADIUS
        lane.projVy = -abs(lane.projVy) * 0.45f
        lane.projVx *= 0.72f
        if (abs(lane.projVy) < 0.14f) lane.projVy = 0f
      }

      // Rotated-OBB vs Ball collisions with linear + rotational impulse
      for (b in lane.blocks) {
        val ca = cos(b.angle)
        val sa = sin(b.angle)
        val relX = lane.projX - b.cx
        val relY = lane.projY - b.cy
        // Transform into block local coordinates
        val lx = relX * ca + relY * sa
        val ly = -relX * sa + relY * ca
        val nearLx = lx.coerceIn(-b.hw, b.hw)
        val nearLy = ly.coerceIn(-b.hh, b.hh)
        val dlx = lx - nearLx
        val dly = ly - nearLy
        val dist = hypot(dlx, dly)
        if (dist < BALL_RADIUS) {
          val nLocalX: Float
          val nLocalY: Float
          if (dist > 1e-4f) {
            nLocalX = dlx / dist
            nLocalY = dly / dist
          } else {
            val penX = b.hw - abs(lx)
            val penY = b.hh - abs(ly)
            if (penX < penY) {
              nLocalX = if (lx >= 0f) 1f else -1f
              nLocalY = 0f
            } else {
              nLocalX = 0f
              nLocalY = if (ly >= 0f) 1f else -1f
            }
          }
          // Normal pointing from block toward ball in world coords
          val nwx = nLocalX * ca - nLocalY * sa
          val nwy = nLocalX * sa + nLocalY * ca
          val cpX = b.cx + nearLx * ca - nearLy * sa
          val cpY = b.cy + nearLx * sa + nearLy * ca

          val speed = hypot(lane.projVx, lane.projVy)
          val dmg = (speed * 46f).coerceAtLeast(18f)
          b.hp -= dmg

          // Compute impulse along inward normal (-nwx, -nwy) applied to block
          val ballMass = 1.9f
          val invBallMass = 1f / ballMass
          val rx = cpX - b.cx
          val ry = cpY - b.cy
          val vBlockAtPtX = b.vx - b.angVel * ry
          val vBlockAtPtY = b.vy + b.angVel * rx
          val rvx = lane.projVx - vBlockAtPtX
          val rvy = lane.projVy - vBlockAtPtY
          val vn = rvx * (-nwx) + rvy * (-nwy)
          if (vn > 0f) {
            val rCrossN = rx * (-nwy) - ry * (-nwx)
            val denom = invBallMass + b.invMass + rCrossN * rCrossN * b.invInertia
            val j = (1.32f * vn / denom).coerceAtLeast(0.15f)
            val jx = j * (-nwx)
            val jy = j * (-nwy)
            b.vx += jx * b.invMass
            b.vy += jy * b.invMass
            b.angVel += (rx * jy - ry * jx) * b.invInertia

            val glassShatterPass = b.material == BlockMaterial.GLASS && b.hp <= 0f
            if (!glassShatterPass) {
              lane.projVx -= jx * invBallMass * 0.72f
              lane.projVy -= jy * invBallMass * 0.72f
            } else {
              lane.projVx *= 0.85f
              lane.projVy *= 0.85f
            }
          }

          // Separate projectile out of block overlap so it doesn't stick inside
          if (b.material != BlockMaterial.GLASS || b.hp > 0f) {
            val pen = (BALL_RADIUS - dist).coerceAtLeast(0f)
            lane.projX += nwx * pen
            lane.projY += nwy * pen
          }

          spawnDebris(lane, cpX, cpY, isExplosion = false)
          events.add(SlingshotSiegeSoundEvent.WOOD_SMASH)
        }
      }

      val speedNow = hypot(lane.projVx, lane.projVy)
      if (lane.projX > LANE_W + 0.12f || lane.projX < -0.12f || lane.flightTimer > 2.75f || (lane.projY + BALL_RADIUS >= GROUND_Y - 0.005f && speedNow < 0.16f)) {
        lane.projActive = false
        lane.projX = SLING_X
        lane.projY = SLING_Y
        lane.reloadCooldown = 0.22f
      }
    }

    // 2D rigid-body physics substeps: gravity, OBB contacts, sequential impulse, toppling & crush damage
    stepBlocksPhysics(lane, dt)

    // Destroy dead blocks & handle TNT chain blasts!
    val toRemove = ArrayList<MutableBlock>(8)
    val tntCenters = ArrayList<Pair<Float, Float>>(2)
    for (b in lane.blocks) {
      if (b.hp <= 0f || b.x > LANE_W + 0.25f || b.x + b.w < -0.25f) {
        toRemove.add(b)
        val cx = b.cx
        val cy = b.cy
        if (b.material == BlockMaterial.TNT) {
          tntCenters.add(cx to cy)
          spawnDebris(lane, cx, cy, isExplosion = true)
          events.add(SlingshotSiegeSoundEvent.TNT_BOOM)
        } else if (b.material == BlockMaterial.CROWN) {
          spawnDebris(lane, cx, cy, isExplosion = true)
          events.add(SlingshotSiegeSoundEvent.CROWN_POP)
        } else {
          spawnDebris(lane, cx, cy, isExplosion = false)
        }
      }
    }
    if (toRemove.isNotEmpty()) {
      lane.blocks.removeAll(toRemove.toSet())
    }
    for ((tx, ty) in tntCenters) {
      for (other in lane.blocks) {
        val ox = other.cx
        val oy = other.cy
        val d = hypot(ox - tx, oy - ty)
        if (d < 0.30f) {
          val falloff = 1f - d / 0.30f
          other.hp -= falloff * 105f
          val nx = (ox - tx) / d.coerceAtLeast(0.02f)
          val ny = (oy - ty) / d.coerceAtLeast(0.02f)
          other.vx += nx * 0.95f * falloff
          other.vy += (ny * 0.80f - 0.42f) * falloff
          other.angVel += (nx * 4.5f - ny * 2.0f) * falloff
        }
      }
    }

    // Check if all Crown targets in this fortress were crushed
    val crownsLeft = lane.blocks.count { it.material == BlockMaterial.CROWN }
    if (crownsLeft == 0) {
      lane.fortressesCleared++
      events.add(SlingshotSiegeSoundEvent.FORTRESS_CLEAR)
      if (lane.fortressesCleared >= settings.targetFortresses) {
        winnerIsP1 = isP1
      } else {
        buildFortress(lane, matchSeed + lane.fortressesCleared * 31L)
      }
    }
  }

  private class SolverContact(
    val a: MutableBlock?, // null = ground
    val b: MutableBlock,
    val nx: Float, // unit normal from A -> B
    val ny: Float,
    val px: Float,
    val py: Float,
    val pen: Float,
    val normalMass: Float,
    val tangentMass: Float,
    val velocityBias: Float,
    var accJn: Float = 0f,
    var accJt: Float = 0f,
  )

  private fun stepBlocksPhysics(lane: LaneState, dt: Float) {
    if (lane.blocks.isEmpty()) return
    val substeps = 2
    val subDt = dt / substeps
    val contacts = ArrayList<SolverContact>(32)
    val maxImpactSpeedById = HashMap<Int, Float>(lane.blocks.size)

    repeat(substeps) {
      contacts.clear()

      // 1) Apply gravity & mild damping
      for (b in lane.blocks) {
        b.vy += GRAVITY * subDt
        b.vx *= (1f - 0.5f * subDt).coerceAtLeast(0f)
        b.angVel *= (1f - 1.2f * subDt).coerceAtLeast(0f)
      }

      // 2) Generate Ground contacts (4 corners of rotated OBB vs GROUND_Y)
      for (b in lane.blocks) {
        val ca = cos(b.angle)
        val sa = sin(b.angle)
        val udx = b.hw * ca
        val udy = b.hw * sa
        val vdx = -b.hh * sa
        val vdy = b.hh * ca
        val cx = b.cx
        val cy = b.cy
        for (sx in -1..1 step 2) {
          for (sy in -1..1 step 2) {
            val px = cx + sx * udx + sy * vdx
            val py = cy + sx * udy + sy * vdy
            val pen = py - GROUND_Y
            if (pen > -0.0005f) {
              addContact(contacts, maxImpactSpeedById, a = null, b = b, nx = 0f, ny = -1f, px = px, py = GROUND_Y, pen = pen.coerceAtLeast(0f))
            }
          }
        }
      }

      // 3) Generate Block-to-Block OBB contacts
      val nBlocks = lane.blocks.size
      for (i in 0 until nBlocks) {
        val a = lane.blocks[i]
        for (j in i + 1 until nBlocks) {
          val b = lane.blocks[j]
          if (hypot(a.cx - b.cx, a.cy - b.cy) > a.diagRadius + b.diagRadius + 0.004f) continue
          collideObbPair(a, b, contacts, maxImpactSpeedById)
        }
      }

      // 4) Sequential Impulse Velocity Solver (Coulomb friction + non-penetration)
      val mu = 0.56f
      repeat(8) {
        for (c in contacts) {
          val a = c.a
          val b = c.b
          val rAx = if (a != null) c.px - a.cx else 0f
          val rAy = if (a != null) c.py - a.cy else 0f
          val rBx = c.px - b.cx
          val rBy = c.py - b.cy

          // Tangent impulse (friction)
          val tx = -c.ny
          val ty = c.nx
          var vAx = if (a != null) a.vx - a.angVel * rAy else 0f
          var vAy = if (a != null) a.vy + a.angVel * rAx else 0f
          var vBx = b.vx - b.angVel * rBy
          var vBy = b.vy + b.angVel * rBx
          val vt = (vBx - vAx) * tx + (vBy - vAy) * ty
          val lambdaT = c.tangentMass * (-vt)
          val maxF = mu * c.accJn
          val newJt = (c.accJt + lambdaT).coerceIn(-maxF, maxF)
          val dJt = newJt - c.accJt
          c.accJt = newJt
          val fJx = dJt * tx
          val fJy = dJt * ty
          b.vx += fJx * b.invMass
          b.vy += fJy * b.invMass
          b.angVel += (rBx * fJy - rBy * fJx) * b.invInertia
          if (a != null) {
            a.vx -= fJx * a.invMass
            a.vy -= fJy * a.invMass
            a.angVel -= (rAx * fJy - rAy * fJx) * a.invInertia
          }

          // Normal impulse
          vAx = if (a != null) a.vx - a.angVel * rAy else 0f
          vAy = if (a != null) a.vy + a.angVel * rAx else 0f
          vBx = b.vx - b.angVel * rBy
          vBy = b.vy + b.angVel * rBx
          val vn = (vBx - vAx) * c.nx + (vBy - vAy) * c.ny
          val lambdaN = c.normalMass * (-vn + c.velocityBias)
          val newJn = (c.accJn + lambdaN).coerceAtLeast(0f)
          val dJn = newJn - c.accJn
          c.accJn = newJn
          val nJx = dJn * c.nx
          val nJy = dJn * c.ny
          b.vx += nJx * b.invMass
          b.vy += nJy * b.invMass
          b.angVel += (rBx * nJy - rBy * nJx) * b.invInertia
          if (a != null) {
            a.vx -= nJx * a.invMass
            a.vy -= nJy * a.invMass
            a.angVel -= (rAx * nJy - rAy * nJx) * a.invInertia
          }
        }
      }

      // 5) Integrate positions & angles
      for (b in lane.blocks) {
        if (abs(b.vx) < 0.006f && abs(b.vy) < 0.006f && abs(b.angVel) < 0.03f) {
          b.vx *= 0.7f
          b.vy *= 0.7f
          b.angVel *= 0.7f
        }
        b.x += b.vx * subDt
        b.y += b.vy * subDt
        b.angle += b.angVel * subDt
      }

      // 6) Gentle split position correction to keep stacks crisp without adding bounce energy
      val slop = 0.0006f
      val percent = 0.36f
      for (c in contacts) {
        val excess = (c.pen - slop).coerceAtLeast(0f)
        if (excess <= 0f) continue
        val a = c.a
        val b = c.b
        val totalInvM = (a?.invMass ?: 0f) + b.invMass
        if (totalInvM <= 0f) continue
        val corr = percent * excess / totalInvM
        b.x += corr * b.invMass * c.nx
        b.y += corr * b.invMass * c.ny
        if (a != null) {
          a.x -= corr * a.invMass * c.nx
          a.y -= corr * a.invMass * c.ny
        }
      }
    }

    // Apply crush damage once per step based on peak impact speed
    for (b in lane.blocks) {
      val impact = maxImpactSpeedById[b.id] ?: 0f
      if (impact > 0.42f) {
        val fragility =
          when (b.material) {
            BlockMaterial.CROWN, BlockMaterial.GLASS, BlockMaterial.TNT -> 1.45f
            BlockMaterial.WOOD -> 1.0f
            BlockMaterial.STONE -> 0.70f
          }
        b.hp -= (impact - 0.32f) * 38f * fragility
      }
    }
  }

  private fun addContact(
    out: ArrayList<SolverContact>,
    maxImpactSpeedById: HashMap<Int, Float>,
    a: MutableBlock?,
    b: MutableBlock,
    nx: Float,
    ny: Float,
    px: Float,
    py: Float,
    pen: Float,
  ) {
    val invMA = a?.invMass ?: 0f
    val invIA = a?.invInertia ?: 0f
    val rAx = if (a != null) px - a.cx else 0f
    val rAy = if (a != null) py - a.cy else 0f
    val rBx = px - b.cx
    val rBy = py - b.cy

    val rnA = rAx * ny - rAy * nx
    val rnB = rBx * ny - rBy * nx
    val kN = invMA + b.invMass + invIA * rnA * rnA + b.invInertia * rnB * rnB
    val normalMass = if (kN > 1e-6f) 1f / kN else 0f

    val tx = -ny
    val ty = nx
    val rtA = rAx * ty - rAy * tx
    val rtB = rBx * ty - rBy * tx
    val kT = invMA + b.invMass + invIA * rtA * rtA + b.invInertia * rtB * rtB
    val tangentMass = if (kT > 1e-6f) 1f / kT else 0f

    val vAx = if (a != null) a.vx - a.angVel * rAy else 0f
    val vAy = if (a != null) a.vy + a.angVel * rAx else 0f
    val vBx = b.vx - b.angVel * rBy
    val vBy = b.vy + b.angVel * rBx
    val vn0 = (vBx - vAx) * nx + (vBy - vAy) * ny
    val approachSpeed = -vn0
    if (approachSpeed > 0.30f) {
      maxImpactSpeedById[b.id] = maxOf(maxImpactSpeedById[b.id] ?: 0f, approachSpeed)
      if (a != null) {
        maxImpactSpeedById[a.id] = maxOf(maxImpactSpeedById[a.id] ?: 0f, approachSpeed)
      }
    }
    val velocityBias = if (vn0 < -0.45f) -0.14f * vn0 else 0f

    out.add(
      SolverContact(
        a = a,
        b = b,
        nx = nx,
        ny = ny,
        px = px,
        py = py,
        pen = pen,
        normalMass = normalMass,
        tangentMass = tangentMass,
        velocityBias = velocityBias,
      ),
    )
  }

  private fun collideObbPair(
    a: MutableBlock,
    b: MutableBlock,
    out: ArrayList<SolverContact>,
    maxImpactSpeedById: HashMap<Int, Float>,
  ) {
    val ca = cos(a.angle)
    val sa = sin(a.angle)
    val cb = cos(b.angle)
    val sb = sin(b.angle)

    val aUx = ca
    val aUy = sa
    val aVx = -sa
    val aVy = ca

    val bUx = cb
    val bUy = sb
    val bVx = -sb
    val bVy = cb

    val dx = b.cx - a.cx
    val dy = b.cy - a.cy

    var bestOverlap = Float.MAX_VALUE
    var bestNx = 0f
    var bestNy = 0f

    fun testAxis(ax: Float, ay: Float): Boolean {
      val dist = dx * ax + dy * ay
      val rA = a.hw * abs(aUx * ax + aUy * ay) + a.hh * abs(aVx * ax + aVy * ay)
      val rB = b.hw * abs(bUx * ax + bUy * ay) + b.hh * abs(bVx * ax + bVy * ay)
      val overlap = rA + rB - abs(dist)
      if (overlap <= -0.0005f) return false
      if (overlap < bestOverlap) {
        bestOverlap = overlap
        if (dist >= 0f) {
          bestNx = ax
          bestNy = ay
        } else {
          bestNx = -ax
          bestNy = -ay
        }
      }
      return true
    }

    if (!testAxis(aUx, aUy)) return
    if (!testAxis(aVx, aVy)) return
    if (!testAxis(bUx, bUy)) return
    if (!testAxis(bVx, bVy)) return

    // Pick reference face between A and B
    val dotAU = abs(aUx * bestNx + aUy * bestNy)
    val dotAV = abs(aVx * bestNx + aVy * bestNy)
    val dotBU = abs(bUx * bestNx + bUy * bestNy)
    val dotBV = abs(bVx * bestNx + bVy * bestNy)

    val maxA = maxOf(dotAU, dotAV)
    val maxB = maxOf(dotBU, dotBV)
    val refIsA = maxA >= maxB - 0.001f

    val refCenterX: Float
    val refCenterY: Float
    val refFaceNx: Float
    val refFaceNy: Float
    val refTx: Float
    val refTy: Float
    val refHalfT: Float
    val incBody: MutableBlock
    val incUx: Float
    val incUy: Float
    val incVx: Float
    val incVy: Float

    if (refIsA) {
      incBody = b
      incUx = bUx
      incUy = bUy
      incVx = bVx
      incVy = bVy
      if (dotAU >= dotAV) {
        val sign = if (aUx * bestNx + aUy * bestNy >= 0f) 1f else -1f
        refFaceNx = aUx * sign
        refFaceNy = aUy * sign
        refTx = -refFaceNy
        refTy = refFaceNx
        refCenterX = a.cx + refFaceNx * a.hw
        refCenterY = a.cy + refFaceNy * a.hw
        refHalfT = a.hh
      } else {
        val sign = if (aVx * bestNx + aVy * bestNy >= 0f) 1f else -1f
        refFaceNx = aVx * sign
        refFaceNy = aVy * sign
        refTx = -refFaceNy
        refTy = refFaceNx
        refCenterX = a.cx + refFaceNx * a.hh
        refCenterY = a.cy + refFaceNy * a.hh
        refHalfT = a.hw
      }
    } else {
      incBody = a
      incUx = aUx
      incUy = aUy
      incVx = aVx
      incVy = aVy
      val targetNx = -bestNx
      val targetNy = -bestNy
      if (dotBU >= dotBV) {
        val sign = if (bUx * targetNx + bUy * targetNy >= 0f) 1f else -1f
        refFaceNx = bUx * sign
        refFaceNy = bUy * sign
        refTx = -refFaceNy
        refTy = refFaceNx
        refCenterX = b.cx + refFaceNx * b.hw
        refCenterY = b.cy + refFaceNy * b.hw
        refHalfT = b.hh
      } else {
        val sign = if (bVx * targetNx + bVy * targetNy >= 0f) 1f else -1f
        refFaceNx = bVx * sign
        refFaceNy = bVy * sign
        refTx = -refFaceNy
        refTy = refFaceNx
        refCenterX = b.cx + refFaceNx * b.hh
        refCenterY = b.cy + refFaceNy * b.hh
        refHalfT = b.hw
      }
    }

    // Incident face on incBody most anti-aligned with refFaceN
    val dU = incUx * refFaceNx + incUy * refFaceNy
    val dV = incVx * refFaceNx + incVy * refFaceNy
    var p0x: Float
    var p0y: Float
    var p1x: Float
    var p1y: Float
    if (abs(dU) >= abs(dV)) {
      val s = if (dU > 0f) -1f else 1f
      val fnx = incUx * s
      val fny = incUy * s
      val fcx = incBody.cx + fnx * incBody.hw
      val fcy = incBody.cy + fny * incBody.hw
      p0x = fcx - incVx * incBody.hh
      p0y = fcy - incVy * incBody.hh
      p1x = fcx + incVx * incBody.hh
      p1y = fcy + incVy * incBody.hh
    } else {
      val s = if (dV > 0f) -1f else 1f
      val fnx = incVx * s
      val fny = incVy * s
      val fcx = incBody.cx + fnx * incBody.hh
      val fcy = incBody.cy + fny * incBody.hh
      p0x = fcx - incUx * incBody.hw
      p0y = fcy - incUy * incBody.hw
      p1x = fcx + incUx * incBody.hw
      p1y = fcy + incUy * incBody.hw
    }

    // Clip incident segment [p0, p1] against refFace side planes (-refHalfT <= t <= +refHalfT)
    val t0 = (p0x - refCenterX) * refTx + (p0y - refCenterY) * refTy
    val t1 = (p1x - refCenterX) * refTx + (p1y - refCenterY) * refTy

    fun clipSide(bound: Float, keepGreater: Boolean) {
      val cur0 = (p0x - refCenterX) * refTx + (p0y - refCenterY) * refTy
      val cur1 = (p1x - refCenterX) * refTx + (p1y - refCenterY) * refTy
      val d0 = if (keepGreater) cur0 - bound else bound - cur0
      val d1 = if (keepGreater) cur1 - bound else bound - cur1
      if (d0 * d1 < 0f) {
        val alpha = d0 / (d0 - d1)
        val ix = p0x + (p1x - p0x) * alpha
        val iy = p0y + (p1y - p0y) * alpha
        if (d0 < 0f) {
          p0x = ix
          p0y = iy
        } else {
          p1x = ix
          p1y = iy
        }
      }
    }

    if (t0 < -refHalfT && t1 < -refHalfT) return
    if (t0 > refHalfT && t1 > refHalfT) return
    clipSide(-refHalfT, keepGreater = true)
    clipSide(refHalfT, keepGreater = false)

    val pen0 = (refCenterX - p0x) * refFaceNx + (refCenterY - p0y) * refFaceNy
    val pen1 = (refCenterX - p1x) * refFaceNx + (refCenterY - p1y) * refFaceNy
    if (pen0 >= -0.0005f) {
      addContact(out, maxImpactSpeedById, a, b, bestNx, bestNy, p0x, p0y, pen0.coerceAtLeast(0f))
    }
    if (pen1 >= -0.0005f && hypot(p1x - p0x, p1y - p0y) > 0.003f) {
      addContact(out, maxImpactSpeedById, a, b, bestNx, bestNy, p1x, p1y, pen1.coerceAtLeast(0f))
    }
  }

  private fun spawnDebris(lane: LaneState, x: Float, y: Float, isExplosion: Boolean) {
    val count = if (isExplosion) 10 else 4
    repeat(count) {
      val ang = rng.nextFloat() * 6.283f
      val spd = if (isExplosion) 0.35f + rng.nextFloat() * 0.75f else 0.15f + rng.nextFloat() * 0.35f
      lane.particles.add(
        MutableParticle(
          x = x,
          y = y,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd - 0.15f,
          radius = if (isExplosion) 0.018f else 0.011f,
          life = 0.48f,
          maxLife = 0.48f,
          isExplosion = isExplosion,
        ),
      )
    }
  }

  private fun LaneState.toSnapshot(): SiegeLaneSnapshot {
    return SiegeLaneSnapshot(
      fortressesCleared = fortressesCleared,
      crownsRemaining = blocks.count { it.material == BlockMaterial.CROWN },
      shotsFired = shotsFired,
      isAiming = isAiming,
      pullX = pullX,
      pullY = pullY,
      projectile = SiegeProjectile(projX, projY, projVx, projVy, BALL_RADIUS, projActive),
      blocks = blocks.map { SiegeBlock(it.id, it.material, it.x, it.y, it.w, it.h, (it.hp / it.material.maxHp).coerceIn(0f, 1f), it.angle) },
      particles = particles.map { SiegeParticle(it.x, it.y, it.radius, (it.life / it.maxLife).coerceIn(0f, 1f), it.isExplosion) },
    )
  }

  private fun buildSnapshot(): SlingshotSiegeSnapshot {
    return SlingshotSiegeSnapshot(
      targetFortresses = settings.targetFortresses,
      p1Lane = p1.toSnapshot(),
      p2Lane = p2.toSnapshot(),
      winnerIsP1 = winnerIsP1,
    )
  }

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
