package com.example.bossbarrage

import com.example.model.BossArenaVariant
import com.example.model.BossBarrageSettings
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class BossSoundEvent {
  BOSS_VOLLEY,
  LASER_CHARGE,
  LASER_FIRE,
  WALL_BOUNCE,
  PLAYER_GRAZE,
  PLAYER_HIT,
  PHASE_ESCALATE,
  PLAYER_ELIMINATED,
}

enum class BossProjectileKind {
  PLASMA_ORB,
  AIMED_BOLT,
  RICOCHET_METEOR,
  CURTAIN_ORB,
}

enum class BossPatternKind(val label: String) {
  FAN_BURST("TWIN FAN VOLLEY"),
  SPIRAL_HELIX("HELIX BARRAGE"),
  LASER_CROSS("ORBITAL LASERS"),
  RICOCHET_METEORS("RICOCHET METEORS"),
  CURTAIN_GATE("GAUNTLET GATES"),
}

data class BossProjectileSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  val kind: BossProjectileKind,
  val bouncesLeft: Int,
)

data class BossLaserSnapshot(
  val id: Int,
  val x: Float,
  val halfWidth: Float,
  val yStart: Float,
  val yEnd: Float,
  val warningProgress: Float,
  val isActive: Boolean,
)

data class BossSparkSnapshot(
  val x: Float,
  val y: Float,
  val lifeProgress: Float,
  val isHit: Boolean,
)

data class BossFighterSnapshot(
  val x: Float,
  val y: Float,
  val moveAxis: Float,
  val lives: Int,
  val maxLives: Int,
  val invulnSec: Float,
  val score: Int,
  val grazeCount: Int,
  val alive: Boolean,
)

data class BossChamberSnapshot(
  val bossX: Float,
  val bossY: Float,
  val bossCharge: Float,
  val activePattern: BossPatternKind,
  val projectiles: List<BossProjectileSnapshot>,
  val lasers: List<BossLaserSnapshot>,
  val sparks: List<BossSparkSnapshot>,
  val p1: BossFighterSnapshot?,
  val p2: BossFighterSnapshot?,
)

data class BossBarrageSnapshot(
  val variant: BossArenaVariant = BossArenaVariant.CENTRAL_TITAN,
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val elapsedSec: Float = 0f,
  val waveNumber: Int = 1,
  val bossHpDisplayRatio: Float = 1f,
  val activePatternLabel: String = BossPatternKind.FAN_BURST.label,
  val primaryChamber: BossChamberSnapshot =
    BossChamberSnapshot(
      bossX = 0.5f,
      bossY = 0.5f,
      bossCharge = 0f,
      activePattern = BossPatternKind.FAN_BURST,
      projectiles = emptyList(),
      lasers = emptyList(),
      sparks = emptyList(),
      p1 = BossFighterSnapshot(0.5f, 0.89f, 0f, 3, 3, 0f, 0, 0, true),
      p2 = BossFighterSnapshot(0.5f, 0.11f, 0f, 3, 3, 0f, 0, 0, true),
    ),
  val rivalChamber: BossChamberSnapshot? = null,
  val p1Lives: Int = 3,
  val p2Lives: Int = 3,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val winnerIsP1: Boolean? = null,
)

class BossBarrageEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val MIN_X = 0.075f
    const val MAX_X = 0.925f
    const val PLAYER_VISUAL_RADIUS = 0.036f
    const val PLAYER_HITBOX_RADIUS = 0.018f
    const val GRAZE_RADIUS = 0.056f
    const val PLAYER_MAX_SPEED = 0.64f
    const val PLAYER_ACCEL = 5.4f
    const val INVULN_DURATION = 1.15f
  }

  private data class FighterState(
    var x: Float,
    val y: Float,
    var vx: Float = 0f,
    var inputAxis: Float = 0f,
    var directTargetX: Float? = null,
    var lives: Int,
    val maxLives: Int,
    var invulnSec: Float = 0f,
    var score: Int = 0,
    var grazeCount: Int = 0,
    val grazedProjectileIds: HashSet<Int> = HashSet(),
  ) {
    val alive: Boolean
      get() = lives > 0
  }

  private data class ProjectileState(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val kind: BossProjectileKind,
    var bouncesLeft: Int = 0,
  )

  private data class LaserState(
    val id: Int,
    val x: Float,
    val halfWidth: Float,
    val yStart: Float,
    val yEnd: Float,
    var timerSec: Float,
    val warningDurationSec: Float,
    val activeDurationSec: Float,
    var firedSoundSent: Boolean = false,
  ) {
    val isActive: Boolean
      get() = timerSec >= warningDurationSec
    val isExpired: Boolean
      get() = timerSec >= warningDurationSec + activeDurationSec
  }

  private data class SparkState(
    var x: Float,
    var y: Float,
    var ageSec: Float = 0f,
    val durationSec: Float = 0.34f,
    val isHit: Boolean,
  )

  private class ChamberState(
    val hasP1: Boolean,
    val hasP2: Boolean,
    val centralBoss: Boolean,
    startingLives: Int,
  ) {
    var bossX = 0.5f
    val bossY = if (centralBoss) 0.50f else 0.135f
    var bossPhaseTime = 0f
    var bossCharge = 0f
    var attackCooldown = 0.55f
    var spiralAngle = 0f
    var gateGapX = 0.28f
    var patternIndex = 0
    var patternTimer = 0f
    var nextProjId = 1
    var nextLaserId = 1

    val p1: FighterState? =
      if (hasP1) FighterState(x = 0.5f, y = if (centralBoss) 0.89f else 0.88f, lives = startingLives, maxLives = startingLives)
      else null

    val p2: FighterState? =
      if (hasP2) FighterState(x = 0.5f, y = if (centralBoss) 0.11f else 0.88f, lives = startingLives, maxLives = startingLives)
      else null

    val projectiles = ArrayList<ProjectileState>(96)
    val lasers = ArrayList<LaserState>(8)
    val sparks = ArrayList<SparkState>(24)
  }

  private var settings = BossBarrageSettings()
  private var rng = Random(1337L)
  private var elapsedSec = 0f
  private var waveNumber = 1
  private var winnerIsP1: Boolean? = null

  private var primaryChamber = ChamberState(hasP1 = true, hasP2 = true, centralBoss = true, startingLives = 3)
  private var rivalChamber: ChamberState? = null

  // CPU controller state
  private var cpuReactionTimer = 0f
  private var cpuChosenAxis = 0f

  var snapshot: BossBarrageSnapshot = BossBarrageSnapshot()
    private set

  fun resetMatch(newSettings: BossBarrageSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    elapsedSec = 0f
    waveNumber = 1
    winnerIsP1 = null
    cpuReactionTimer = 0f
    cpuChosenAxis = 0f

    val lives = newSettings.startingLives.coerceIn(1, 5)
    if (newSettings.variant == BossArenaVariant.CENTRAL_TITAN) {
      primaryChamber = ChamberState(hasP1 = true, hasP2 = true, centralBoss = true, startingLives = lives)
      rivalChamber = null
    } else {
      primaryChamber = ChamberState(hasP1 = true, hasP2 = false, centralBoss = false, startingLives = lives)
      rivalChamber = ChamberState(hasP1 = false, hasP2 = true, centralBoss = false, startingLives = lives)
    }
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: BossBarrageSettings) {
    settings = newSettings
  }

  fun setPlayerMoveInput(isP1: Boolean, moveAxis: Float) {
    val fighter = findFighter(isP1) ?: return
    fighter.directTargetX = null
    fighter.inputAxis = moveAxis.coerceIn(-1f, 1f)
  }

  fun setPlayerDirectTargetX(isP1: Boolean, targetX: Float?) {
    val fighter = findFighter(isP1) ?: return
    fighter.directTargetX = targetX?.coerceIn(MIN_X, MAX_X)
    if (targetX == null) {
      fighter.inputAxis = 0f
    }
  }

  private fun findFighter(isP1: Boolean): FighterState? =
    if (settings.variant == BossArenaVariant.CENTRAL_TITAN) {
      if (isP1) primaryChamber.p1 else primaryChamber.p2
    } else {
      if (isP1) primaryChamber.p1 else rivalChamber?.p2
    }

  fun step(dt: Float, events: MutableList<BossSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    elapsedSec += dt
    val newWave = 1 + (elapsedSec / 9.5f).toInt()
    if (newWave > waveNumber) {
      waveNumber = newWave
      events.add(BossSoundEvent.PHASE_ESCALATE)
    }

    // Update CPU opponent if in 1P vs CPU mode
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpu(dt, settings.cpuDifficulty)
    }

    // Use a shared sub-seed per step in Twin Chambers so both chambers spawn identical bullet patterns
    val chamberSeed = rng.nextLong()
    stepChamber(primaryChamber, dt, Random(chamberSeed), emitAudio = true, events = events)
    rivalChamber?.let { rival ->
      stepChamber(rival, dt, Random(chamberSeed), emitAudio = false, events = events)
    }

    evaluateElimination(events)
    publishSnapshot()
    return winnerIsP1 != null
  }

  private fun stepChamber(
    ch: ChamberState,
    dt: Float,
    patternRng: Random,
    emitAudio: Boolean,
    events: MutableList<BossSoundEvent>,
  ) {
    val speedMult = settings.speedTier.speedMult * (1f + ((waveNumber - 1) * 0.065f).coerceAtMost(0.58f))

    // Boss horizontal patrol
    ch.bossPhaseTime += dt * (0.72f + (waveNumber - 1) * 0.06f)
    ch.bossX = 0.5f + sin(ch.bossPhaseTime * 1.15f) * 0.24f

    // Cycle attack patterns cleanly
    ch.patternTimer += dt
    val patternDuration = (5.4f - (waveNumber - 1) * 0.16f).coerceAtLeast(3.4f)
    if (ch.patternTimer >= patternDuration) {
      ch.patternTimer = 0f
      ch.patternIndex = (ch.patternIndex + 1) % BossPatternKind.entries.size
      ch.attackCooldown = 0.35f
    }
    val activePattern = BossPatternKind.entries[ch.patternIndex]

    // Update fighters
    ch.p1?.let { stepFighter(it, dt) }
    ch.p2?.let { stepFighter(it, dt) }

    // Boss attack scheduler
    ch.attackCooldown -= dt * speedMult
    ch.bossCharge = (1f - (ch.attackCooldown / 0.65f)).coerceIn(0f, 1f)
    if (ch.attackCooldown <= 0f) {
      spawnPatternVolley(ch, activePattern, speedMult, patternRng, emitAudio, events)
    }

    // Move projectiles & bounce off left/right side rails
    val pIter = ch.projectiles.iterator()
    while (pIter.hasNext()) {
      val p = pIter.next()
      p.x += p.vx * dt
      p.y += p.vy * dt

      if (p.x - p.radius < MIN_X && p.vx < 0f) {
        if (p.bouncesLeft > 0) {
          p.x = MIN_X + p.radius
          p.vx = abs(p.vx)
          p.bouncesLeft--
          if (emitAudio) events.add(BossSoundEvent.WALL_BOUNCE)
        } else {
          pIter.remove()
          continue
        }
      } else if (p.x + p.radius > MAX_X && p.vx > 0f) {
        if (p.bouncesLeft > 0) {
          p.x = MAX_X - p.radius
          p.vx = -abs(p.vx)
          p.bouncesLeft--
          if (emitAudio) events.add(BossSoundEvent.WALL_BOUNCE)
        } else {
          pIter.remove()
          continue
        }
      }

      if (p.y < -0.06f || p.y > 1.06f) {
        pIter.remove()
      }
    }

    // Update telegraph lasers
    val lIter = ch.lasers.iterator()
    while (lIter.hasNext()) {
      val l = lIter.next()
      l.timerSec += dt
      if (l.isActive && !l.firedSoundSent) {
        l.firedSoundSent = true
        if (emitAudio) events.add(BossSoundEvent.LASER_FIRE)
      }
      if (l.isExpired) {
        lIter.remove()
      }
    }

    // Update sparks
    val sIter = ch.sparks.iterator()
    while (sIter.hasNext()) {
      val s = sIter.next()
      s.ageSec += dt
      if (s.ageSec >= s.durationSec) sIter.remove()
    }

    // Collisions & graze for living fighters
    ch.p1?.let { checkFighterCollisions(ch, it, dt, events) }
    ch.p2?.let { checkFighterCollisions(ch, it, dt, events) }
  }

  private fun stepFighter(f: FighterState, dt: Float) {
    if (!f.alive) return
    if (f.invulnSec > 0f) {
      f.invulnSec = (f.invulnSec - dt).coerceAtLeast(0f)
    }

    val desiredAxis =
      f.directTargetX?.let { tx ->
        val diff = tx - f.x
        when {
          abs(diff) <= 0.008f -> 0f
          else -> (diff / 0.045f).coerceIn(-1f, 1f)
        }
      } ?: f.inputAxis

    val targetVx = desiredAxis * PLAYER_MAX_SPEED
    val deltaV = targetVx - f.vx
    val maxStep = PLAYER_ACCEL * dt
    f.vx += deltaV.coerceIn(-maxStep, maxStep)

    f.x = (f.x + f.vx * dt).coerceIn(MIN_X + PLAYER_VISUAL_RADIUS * 0.45f, MAX_X - PLAYER_VISUAL_RADIUS * 0.45f)
    if (f.x <= MIN_X + PLAYER_VISUAL_RADIUS * 0.46f && f.vx < 0f) f.vx = 0f
    if (f.x >= MAX_X - PLAYER_VISUAL_RADIUS * 0.46f && f.vx > 0f) f.vx = 0f

    // Survival tick points
    f.score += (dt * 12f).toInt().coerceAtLeast(1)
  }

  private fun spawnPatternVolley(
    ch: ChamberState,
    pattern: BossPatternKind,
    speedMult: Float,
    patternRng: Random,
    emitAudio: Boolean,
    events: MutableList<BossSoundEvent>,
  ) {
    when (pattern) {
      BossPatternKind.FAN_BURST -> {
        val count = (5 + (waveNumber - 1) / 2).coerceAtMost(8)
        val spreadRad = 1.05f
        val baseSpeed = 0.34f * speedMult
        for (i in 0 until count) {
          val frac = if (count <= 1) 0f else (i / (count - 1).toFloat()) * 2f - 1f
          val ang = frac * spreadRad * 0.5f
          val vx = sin(ang) * baseSpeed
          val vy = cos(ang) * baseSpeed
          emitSymmetricProjectile(ch, ch.bossX, ch.bossY, vx, vy, 0.017f, BossProjectileKind.PLASMA_ORB, bounces = 0)
        }
        // Plus aimed shot toward each living fighter in this chamber
        spawnAimedShot(ch, baseSpeed * 1.15f)
        if (emitAudio) events.add(BossSoundEvent.BOSS_VOLLEY)
        ch.attackCooldown = 0.78f
      }

      BossPatternKind.SPIRAL_HELIX -> {
        ch.spiralAngle += 0.52f
        val speed = 0.31f * speedMult
        for (arm in 0..1) {
          val ang = ch.spiralAngle + arm * PI.toFloat()
          val vx = sin(ang) * speed * 0.78f
          val vy = abs(cos(ang)) * speed * 0.68f + 0.14f * speedMult
          emitSymmetricProjectile(ch, ch.bossX, ch.bossY, vx, vy, 0.016f, BossProjectileKind.PLASMA_ORB, bounces = 0)
        }
        if (emitAudio) events.add(BossSoundEvent.BOSS_VOLLEY)
        ch.attackCooldown = 0.22f
      }

      BossPatternKind.LASER_CROSS -> {
        val beamCount = if (waveNumber >= 3) 3 else 2
        val halfW = (0.044f - (waveNumber - 1) * 0.002f).coerceAtLeast(0.032f)
        for (i in 0 until beamCount) {
          val lx =
            if (i == 0 && ch.p1 != null) {
              (ch.p1.x + (patternRng.nextFloat() - 0.5f) * 0.08f).coerceIn(MIN_X + 0.05f, MAX_X - 0.05f)
            } else {
              patternRng.nextFloat() * (MAX_X - MIN_X - 0.10f) + MIN_X + 0.05f
            }
          val y0 = if (ch.centralBoss) 0f else ch.bossY
          val y1 = 1f
          ch.lasers.add(
            LaserState(
              id = ch.nextLaserId++,
              x = lx,
              halfWidth = halfW,
              yStart = y0,
              yEnd = y1,
              timerSec = 0f,
              warningDurationSec = (0.86f / speedMult.coerceAtMost(1.25f)).coerceAtLeast(0.55f),
              activeDurationSec = 0.44f,
            )
          )
        }
        // Accompanying side orb pair so players don't camp edges
        emitSymmetricProjectile(ch, ch.bossX, ch.bossY, -0.14f * speedMult, 0.29f * speedMult, 0.016f, BossProjectileKind.AIMED_BOLT, 0)
        emitSymmetricProjectile(ch, ch.bossX, ch.bossY, 0.14f * speedMult, 0.29f * speedMult, 0.016f, BossProjectileKind.AIMED_BOLT, 0)
        if (emitAudio) events.add(BossSoundEvent.LASER_CHARGE)
        ch.attackCooldown = 1.25f
      }

      BossPatternKind.RICOCHET_METEORS -> {
        val count = 3
        val speed = 0.36f * speedMult
        for (i in 0 until count) {
          val dir = if ((i + waveNumber) % 2 == 0) 1f else -1f
          val vx = dir * (0.24f + i * 0.06f) * speedMult
          val vy = (0.24f + (count - i) * 0.03f) * speedMult
          emitSymmetricProjectile(ch, ch.bossX, ch.bossY, vx, vy, 0.022f, BossProjectileKind.RICOCHET_METEOR, bounces = 1)
        }
        if (emitAudio) events.add(BossSoundEvent.BOSS_VOLLEY)
        ch.attackCooldown = 0.72f
      }

      BossPatternKind.CURTAIN_GATE -> {
        // Flip safe gap side each pulse so players must move left <-> right actively!
        ch.gateGapX =
          if (ch.gateGapX < 0.5f) {
            0.54f + patternRng.nextFloat() * 0.25f
          } else {
            0.20f + patternRng.nextFloat() * 0.25f
          }
        val gapHalf = (0.095f - (waveNumber - 1) * 0.004f).coerceAtLeast(0.070f)
        val cols = 11
        val vy = 0.30f * speedMult
        for (c in 0 until cols) {
          val px = MIN_X + 0.025f + (MAX_X - MIN_X - 0.05f) * (c / (cols - 1).toFloat())
          if (abs(px - ch.gateGapX) > gapHalf) {
            emitSymmetricProjectile(ch, px, ch.bossY, 0f, vy, 0.017f, BossProjectileKind.CURTAIN_ORB, bounces = 0)
          }
        }
        if (emitAudio) events.add(BossSoundEvent.BOSS_VOLLEY)
        ch.attackCooldown = 1.05f
      }
    }
  }

  private fun spawnAimedShot(ch: ChamberState, speed: Float) {
    ch.p1?.takeIf { it.alive }?.let { f ->
      val dx = f.x - ch.bossX
      val dy = abs(f.y - ch.bossY).coerceAtLeast(0.15f)
      val len = hypot(dx, dy)
      val vx = (dx / len) * speed
      val vy = (dy / len) * speed
      ch.projectiles.add(
        ProjectileState(
          id = ch.nextProjId++,
          x = ch.bossX,
          y = ch.bossY,
          vx = vx,
          vy = vy,
          radius = 0.018f,
          kind = BossProjectileKind.AIMED_BOLT,
        )
      )
    }
    ch.p2?.takeIf { it.alive }?.let { f ->
      val dx = f.x - ch.bossX
      val dy = if (ch.centralBoss) -abs(f.y - ch.bossY).coerceAtLeast(0.15f) else abs(f.y - ch.bossY).coerceAtLeast(0.15f)
      val len = hypot(dx, abs(dy))
      val vx = (dx / len) * speed
      val vy = (dy / len) * speed
      ch.projectiles.add(
        ProjectileState(
          id = ch.nextProjId++,
          x = ch.bossX,
          y = ch.bossY,
          vx = vx,
          vy = vy,
          radius = 0.018f,
          kind = BossProjectileKind.AIMED_BOLT,
        )
      )
    }
  }

  private fun emitSymmetricProjectile(
    ch: ChamberState,
    x: Float,
    y: Float,
    vx: Float,
    vyDown: Float,
    radius: Float,
    kind: BossProjectileKind,
    bounces: Int,
  ) {
    val vy = abs(vyDown)
    if (ch.centralBoss) {
      // Bottom wave toward P1
      ch.projectiles.add(
        ProjectileState(
          id = ch.nextProjId++,
          x = x,
          y = y + 0.02f,
          vx = vx,
          vy = vy,
          radius = radius,
          kind = kind,
          bouncesLeft = bounces,
        )
      )
      // Mirrored top wave toward P2
      ch.projectiles.add(
        ProjectileState(
          id = ch.nextProjId++,
          x = x,
          y = y - 0.02f,
          vx = vx,
          vy = -vy,
          radius = radius,
          kind = kind,
          bouncesLeft = bounces,
        )
      )
    } else {
      ch.projectiles.add(
        ProjectileState(
          id = ch.nextProjId++,
          x = x,
          y = y + 0.02f,
          vx = vx,
          vy = vy,
          radius = radius,
          kind = kind,
          bouncesLeft = bounces,
        )
      )
    }
  }

  private fun checkFighterCollisions(
    ch: ChamberState,
    fighter: FighterState,
    dt: Float,
    events: MutableList<BossSoundEvent>,
  ) {
    if (!fighter.alive) return

    var tookHitThisStep = false

    val iter = ch.projectiles.iterator()
    while (iter.hasNext()) {
      val p = iter.next()
      val d = hypot(p.x - fighter.x, p.y - fighter.y)
      if (fighter.invulnSec <= 0f && d <= p.radius + PLAYER_HITBOX_RADIUS) {
        tookHitThisStep = true
        iter.remove()
        break
      } else if (d <= p.radius + GRAZE_RADIUS && fighter.grazedProjectileIds.add(p.id)) {
        fighter.grazeCount++
        fighter.score += 15
        ch.sparks.add(SparkState(x = (fighter.x + p.x) * 0.5f, y = (fighter.y + p.y) * 0.5f, isHit = false))
        events.add(BossSoundEvent.PLAYER_GRAZE)
      }
    }

    if (!tookHitThisStep && fighter.invulnSec <= 0f) {
      for (l in ch.lasers) {
        if (l.isActive && fighter.y in l.yStart..l.yEnd) {
          if (abs(fighter.x - l.x) <= l.halfWidth + PLAYER_HITBOX_RADIUS * 0.7f) {
            tookHitThisStep = true
            break
          }
        }
      }
    }

    if (tookHitThisStep) {
      fighter.lives = (fighter.lives - 1).coerceAtLeast(0)
      fighter.invulnSec = INVULN_DURATION
      ch.sparks.add(SparkState(x = fighter.x, y = fighter.y, durationSec = 0.45f, isHit = true))
      if (fighter.lives == 0) {
        events.add(BossSoundEvent.PLAYER_ELIMINATED)
      } else {
        events.add(BossSoundEvent.PLAYER_HIT)
      }
    }
  }

  private fun evaluateElimination(events: MutableList<BossSoundEvent>) {
    val p1 = primaryChamber.p1 ?: return
    val p2 = if (settings.variant == BossArenaVariant.CENTRAL_TITAN) primaryChamber.p2 else rivalChamber?.p2
    if (p2 == null) return

    if (!p1.alive || !p2.alive) {
      winnerIsP1 =
        when {
          p1.alive && !p2.alive -> true
          p2.alive && !p1.alive -> false
          else -> p1.score >= p2.score
        }
    }
  }

  private fun stepCpu(dt: Float, diff: CpuDifficulty) {
    val cpuChamber = if (settings.variant == BossArenaVariant.CENTRAL_TITAN) primaryChamber else rivalChamber ?: return
    val cpu = cpuChamber.p2 ?: return
    if (!cpu.alive) return

    cpu.directTargetX = null
    cpuReactionTimer -= dt
    if (cpuReactionTimer <= 0f) {
      cpuReactionTimer = diff.lerp(0.36f, 0.045f)

      // Evaluate candidate horizontal positions and pick the safest one
      val candidates = 15
      var bestX = cpu.x
      var lowestDanger = Float.MAX_VALUE
      val lookaheadSec = diff.lerp(0.45f, 1.05f)
      val jitter = diff.lerp(0.24f, 0.008f)

      for (i in 0 until candidates) {
        val cx = MIN_X + 0.03f + (MAX_X - MIN_X - 0.06f) * (i / (candidates - 1).toFloat())
        var danger = abs(cx - 0.5f) * 0.08f + abs(cx - cpu.x) * 0.14f

        for (p in cpuChamber.projectiles) {
          // Project projectile forward to see if it crosses CPU Y
          val dy = cpu.y - p.y
          if (p.vy != 0f) {
            val timeToY = dy / p.vy
            if (timeToY in -0.05f..lookaheadSec) {
              val futureX = (p.x + p.vx * timeToY).coerceIn(MIN_X, MAX_X)
              val distX = abs(futureX - cx)
              val safeBand = p.radius + PLAYER_HITBOX_RADIUS + 0.048f
              if (distX < safeBand) {
                danger += (safeBand - distX) * (18f / (0.18f + timeToY.coerceAtLeast(0f)))
              }
            }
          }
          val nowDist = hypot(p.x - cx, p.y - cpu.y)
          if (nowDist < 0.11f) {
            danger += (0.11f - nowDist) * 20f
          }
        }

        for (l in cpuChamber.lasers) {
          if (cpu.y in l.yStart..l.yEnd) {
            val distL = abs(cx - l.x)
            val laserMargin = l.halfWidth + PLAYER_HITBOX_RADIUS + 0.045f
            if (distL < laserMargin) {
              danger += (laserMargin - distL) * (if (l.isActive) 65f else 35f)
            }
          }
        }

        // Low-difficulty noise causes occasional sub-optimal dodges
        danger += (rng.nextFloat() - 0.5f) * jitter
        if (danger < lowestDanger) {
          lowestDanger = danger
          bestX = cx
        }
      }

      val delta = bestX - cpu.x
      cpuChosenAxis =
        when {
          abs(delta) < 0.015f -> 0f
          delta > 0f -> (delta / 0.07f).coerceIn(0.35f, 1f)
          else -> (delta / 0.07f).coerceIn(-1f, -0.35f)
        }
    }

    cpu.inputAxis = cpuChosenAxis
  }

  private fun publishSnapshot() {
    val p1 = primaryChamber.p1
    val p2 = if (settings.variant == BossArenaVariant.CENTRAL_TITAN) primaryChamber.p2 else rivalChamber?.p2
    val activePattern = BossPatternKind.entries[primaryChamber.patternIndex]
    snapshot =
      BossBarrageSnapshot(
        variant = settings.variant,
        gameMode = settings.gameMode,
        elapsedSec = elapsedSec,
        waveNumber = waveNumber,
        bossHpDisplayRatio = (1f - ((waveNumber - 1) * 0.12f)).coerceIn(0.15f, 1f),
        activePatternLabel = activePattern.label,
        primaryChamber = toChamberSnapshot(primaryChamber),
        rivalChamber = rivalChamber?.let { toChamberSnapshot(it) },
        p1Lives = p1?.lives ?: 0,
        p2Lives = p2?.lives ?: 0,
        p1Score = p1?.score ?: 0,
        p2Score = p2?.score ?: 0,
        winnerIsP1 = winnerIsP1,
      )
  }

  private fun toChamberSnapshot(ch: ChamberState): BossChamberSnapshot =
    BossChamberSnapshot(
      bossX = ch.bossX,
      bossY = ch.bossY,
      bossCharge = ch.bossCharge,
      activePattern = BossPatternKind.entries[ch.patternIndex],
      projectiles = ch.projectiles.map { BossProjectileSnapshot(it.id, it.x, it.y, it.radius, it.kind, it.bouncesLeft) },
      lasers =
        ch.lasers.map {
          BossLaserSnapshot(
            id = it.id,
            x = it.x,
            halfWidth = it.halfWidth,
            yStart = it.yStart,
            yEnd = it.yEnd,
            warningProgress = (it.timerSec / it.warningDurationSec).coerceIn(0f, 1f),
            isActive = it.isActive,
          )
        },
      sparks = ch.sparks.map { SparkStateSnapshot(it) },
      p1 = ch.p1?.toFighterSnapshot(),
      p2 = ch.p2?.toFighterSnapshot(),
    )

  private fun SparkStateSnapshot(s: SparkState): BossSparkSnapshot =
    BossSparkSnapshot(
      x = s.x,
      y = s.y,
      lifeProgress = (s.ageSec / s.durationSec).coerceIn(0f, 1f),
      isHit = s.isHit,
    )

  private fun FighterState.toFighterSnapshot(): BossFighterSnapshot =
    BossFighterSnapshot(
      x = x,
      y = y,
      moveAxis = (vx / PLAYER_MAX_SPEED).coerceIn(-1f, 1f),
      lives = lives,
      maxLives = maxLives,
      invulnSec = invulnSec,
      score = score,
      grazeCount = grazeCount,
      alive = alive,
    )
}
