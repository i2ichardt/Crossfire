package com.example.basedefense

import com.example.model.BaseDefenseMapId
import com.example.model.BaseDefenseSettings
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

object BaseDefenseGeometry {
  const val WIDTH = 1.0f
  const val HEIGHT = 1.38f
  const val MID_Y = 0.69f
  const val P2_BASE_Y = 0.115f
  const val P1_BASE_Y = 1.265f
}

class BaseDefenseEngine(initialSettings: BaseDefenseSettings = BaseDefenseSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
  }

  private var settings: BaseDefenseSettings = initialSettings
  private var nextEnemyId = 1

  val enemies = mutableListOf<BaseEnemy>()
  val barriers = mutableListOf<DefenseBarrier>()
  val pylons = mutableListOf<DefensePylon>()
  val zaps = mutableListOf<TapZapEffect>()
  val sparks = mutableListOf<DefenseSpark>()

  var metrics = BaseDefenseMetrics()
    private set

  var screenShake = 0f
    private set

  var waveBannerText: String? = null
    private set

  var waveBannerTimerSec = 0f
    private set

  private var spawnTimerSec = 0.4f
  private var cpuZapCooldownSec = 0.5f

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: BaseDefenseSettings) {
    settings = newSettings
    nextEnemyId = 1
    enemies.clear()
    zaps.clear()
    sparks.clear()
    loadMapObstacles(newSettings.mapId)
    metrics =
      BaseDefenseMetrics(
        p1Hp = newSettings.baseMaxHp,
        p2Hp = newSettings.baseMaxHp,
        maxHp = newSettings.baseMaxHp,
      )
    screenShake = 0f
    waveBannerText = "WAVE 1"
    waveBannerTimerSec = 1.4f
    spawnTimerSec = 0.35f
    cpuZapCooldownSec = 0.55f
  }

  fun updateLiveSettings(newSettings: BaseDefenseSettings) {
    val mapChanged = settings.mapId != newSettings.mapId
    settings = newSettings
    if (mapChanged) {
      loadMapObstacles(newSettings.mapId)
    }
  }

  private fun loadMapObstacles(mapId: BaseDefenseMapId) {
    barriers.clear()
    pylons.clear()
    when (mapId) {
      BaseDefenseMapId.OPEN_RIFT -> Unit
      BaseDefenseMapId.TWIN_LANES -> {
        barriers.add(DefenseBarrier(0.45f, 0.32f, 0.55f, 0.52f))
        barriers.add(DefenseBarrier(0.45f, 0.86f, 0.55f, 1.06f))
      }
      BaseDefenseMapId.CENTER_PYLONS -> {
        pylons.add(DefensePylon(0.29f, 0.44f, 0.045f))
        pylons.add(DefensePylon(0.71f, 0.44f, 0.045f))
        pylons.add(DefensePylon(0.29f, 0.94f, 0.045f))
        pylons.add(DefensePylon(0.71f, 0.94f, 0.045f))
      }
    }
  }

  /**
   * Handles a player tap at normalized arena coordinates `(nx, ny)`.
   * Returns true if an enemy was struck/killed.
   */
  fun handleTap(nx: Float, ny: Float, events: MutableList<BaseDefenseSoundEvent>): Boolean {
    if (metrics.p1Hp <= 0 || metrics.p2Hp <= 0) return false

    val isP1Tap =
      if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
        true
      } else {
        ny >= BaseDefenseGeometry.MID_Y
      }

    val fromX = 0.50f
    val fromY = if (isP1Tap) BaseDefenseGeometry.P1_BASE_Y else BaseDefenseGeometry.P2_BASE_Y

    val candidate =
      enemies
        .filter { it.targetIsP1 == isP1Tap }
        .map { it to hypot(it.x - nx, it.y - ny) }
        .filter { (e, dist) -> dist <= e.radius + 0.065f }
        .minByOrNull { it.second }
        ?.first

    if (candidate == null) {
      zaps.add(TapZapEffect(fromX, fromY, nx, ny, isP1 = isP1Tap, hitEnemy = false, life = 0.16f, maxLife = 0.16f))
      return false
    }

    zaps.add(
      TapZapEffect(
        fromX = fromX,
        fromY = fromY,
        toX = candidate.x,
        toY = candidate.y,
        isP1 = isP1Tap,
        hitEnemy = true,
        life = 0.22f,
        maxLife = 0.22f,
      )
    )

    candidate.hp -= 1
    candidate.hitFlashSec = 0.16f

    if (candidate.hp <= 0) {
      enemies.remove(candidate)
      spawnSparks(candidate.x, candidate.y, count = 12, isP1Color = isP1Tap, isRiftColor = false)
      metrics =
        if (isP1Tap) metrics.copy(p1Kills = metrics.p1Kills + 1)
        else metrics.copy(p2Kills = metrics.p2Kills + 1)
      events.add(BaseDefenseSoundEvent.EnemyKilled)
    } else {
      spawnSparks(candidate.x, candidate.y, count = 5, isP1Color = isP1Tap, isRiftColor = true)
      events.add(BaseDefenseSoundEvent.ArmorHit)
    }
    return true
  }

  /**
   * Advances simulation by 1/120s. Returns true if either player's base reaches 0 HP.
   */
  fun step(events: MutableList<BaseDefenseSoundEvent>): Boolean {
    val dt = FIXED_DT
    val newElapsed = metrics.elapsedSec + dt
    val newWave = (1 + (newElapsed / 14f).toInt()).coerceAtLeast(1)
    if (newWave > metrics.waveLevel) {
      waveBannerText = "WAVE $newWave · SURGE!"
      waveBannerTimerSec = 1.6f
      events.add(BaseDefenseSoundEvent.WaveUp)
    }

    metrics =
      metrics.copy(
        elapsedSec = newElapsed,
        waveLevel = newWave,
        p1HitFlashSec = max(0f, metrics.p1HitFlashSec - dt),
        p2HitFlashSec = max(0f, metrics.p2HitFlashSec - dt),
      )

    screenShake = max(0f, screenShake - dt * 2.5f)
    if (waveBannerTimerSec > 0f) {
      waveBannerTimerSec = max(0f, waveBannerTimerSec - dt)
      if (waveBannerTimerSec <= 0f) waveBannerText = null
    }

    // Spawn mirrored enemy pair from middle rift
    spawnTimerSec -= dt
    if (spawnTimerSec <= 0f) {
      spawnSymmetricPair(newWave)
      val baseInterval = (1.28f - (newWave - 1) * 0.11f).coerceAtLeast(0.42f)
      spawnTimerSec = baseInterval * (0.85f + Random.nextFloat() * 0.30f)
    }

    // CPU Defender AI in 1P mode
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpuDefender(dt, events)
    }

    // Advance enemies & check base breaches
    val it = enemies.iterator()
    while (it.hasNext()) {
      val e = it.next()
      e.ageSec += dt
      e.hitFlashSec = max(0f, e.hitFlashSec - dt)

      val dirY = if (e.targetIsP1) 1f else -1f
      e.y += dirY * e.speed * dt

      if (e.type == EnemyType.RUSHER) {
        val targetX = (e.baseX + sin(e.ageSec * 5.2f + e.weavePhase) * 0.085f)
        e.x += (targetX - e.x) * min(1f, 7f * dt)
      }

      // Steer around barriers & pylons smoothly
      for (b in barriers) {
        if (e.y + e.radius > b.top && e.y - e.radius < b.bottom && e.x + e.radius > b.left && e.x - e.radius < b.right) {
          val midB = (b.left + b.right) * 0.5f
          if (e.x < midB) e.x = b.left - e.radius else e.x = b.right + e.radius
        }
      }
      for (p in pylons) {
        val dx = e.x - p.x
        val dy = e.y - p.y
        val minDist = p.radius + e.radius
        val dSq = dx * dx + dy * dy
        if (dSq < minDist * minDist && dSq > 1e-6f) {
          val d = kotlin.math.sqrt(dSq)
          e.x += (dx / d) * (minDist - d)
          e.y += (dy / d) * (minDist - d)
        }
      }
      e.x = e.x.coerceIn(e.radius + 0.02f, BaseDefenseGeometry.WIDTH - e.radius - 0.02f)

      // Check base arrival
      if (e.targetIsP1 && e.y >= BaseDefenseGeometry.P1_BASE_Y) {
        it.remove()
        metrics =
          metrics.copy(
            p1Hp = max(0, metrics.p1Hp - e.damage),
            p1HitFlashSec = 0.35f,
          )
        screenShake = 0.85f
        spawnSparks(e.x, BaseDefenseGeometry.P1_BASE_Y, count = 16, isP1Color = true, isRiftColor = true)
        events.add(BaseDefenseSoundEvent.BaseHit)
      } else if (!e.targetIsP1 && e.y <= BaseDefenseGeometry.P2_BASE_Y) {
        it.remove()
        metrics =
          metrics.copy(
            p2Hp = max(0, metrics.p2Hp - e.damage),
            p2HitFlashSec = 0.35f,
          )
        screenShake = 0.85f
        spawnSparks(e.x, BaseDefenseGeometry.P2_BASE_Y, count = 16, isP1Color = false, isRiftColor = true)
        events.add(BaseDefenseSoundEvent.BaseHit)
      }
    }

    updateEffects(dt)

    return metrics.p1Hp <= 0 || metrics.p2Hp <= 0
  }

  private fun spawnSymmetricPair(waveLevel: Int) {
    val roll = Random.nextFloat()
    val type =
      when {
        waveLevel >= 2 && roll < (0.18f + waveLevel * 0.03f).coerceAtMost(0.36f) -> EnemyType.BRUISER
        roll > 0.65f -> EnemyType.RUSHER
        else -> EnemyType.SCOUT
      }

    var spawnX = 0.12f + Random.nextFloat() * 0.76f
    if (settings.mapId == BaseDefenseMapId.TWIN_LANES && abs(spawnX - 0.50f) < 0.09f) {
      spawnX = if (spawnX < 0.50f) 0.36f else 0.64f
    }

    val speedScale = 1f + (waveLevel - 1) * 0.085f
    val hpBonus = if (type == EnemyType.BRUISER && waveLevel >= 4) 1 else 0
    val hp = type.hp + hpBonus
    val phase = Random.nextFloat() * 2f * PI.toFloat()

    // P1-bound (bottom)
    enemies.add(
      BaseEnemy(
        id = nextEnemyId++,
        type = type,
        targetIsP1 = true,
        x = spawnX,
        y = BaseDefenseGeometry.MID_Y + 0.015f,
        baseX = spawnX,
        hp = hp,
        maxHp = hp,
        speed = type.baseSpeed * speedScale,
        radius = type.radius,
        damage = type.damage,
        weavePhase = phase,
      )
    )
    // P2-bound (top)
    enemies.add(
      BaseEnemy(
        id = nextEnemyId++,
        type = type,
        targetIsP1 = false,
        x = spawnX,
        y = BaseDefenseGeometry.MID_Y - 0.015f,
        baseX = spawnX,
        hp = hp,
        maxHp = hp,
        speed = type.baseSpeed * speedScale,
        radius = type.radius,
        damage = type.damage,
        weavePhase = phase,
      )
    )

    spawnSparks(spawnX, BaseDefenseGeometry.MID_Y, count = 4, isP1Color = false, isRiftColor = true)
  }

  private fun stepCpuDefender(dt: Float, events: MutableList<BaseDefenseSoundEvent>) {
    cpuZapCooldownSec -= dt
    if (cpuZapCooldownSec > 0f) return

    val cpuTargets = enemies.filter { !it.targetIsP1 }
    if (cpuTargets.isEmpty()) {
      cpuZapCooldownSec = 0.18f
      return
    }

    // Target enemy closest to breaching P2 top base
    val closest = cpuTargets.minByOrNull { it.y } ?: return
    val baseDelay =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.72f
        CpuDifficulty.CHALLENGER -> 0.49f
        CpuDifficulty.ACE -> 0.34f
      }
    cpuZapCooldownSec = baseDelay * (0.82f + Random.nextFloat() * 0.36f)

    // Simulate tap on the target (Rookie occasionally misses slightly in heavy swarms)
    val missChance =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> if (cpuTargets.size > 3) 0.22f else 0.08f
        CpuDifficulty.CHALLENGER -> 0.06f
        CpuDifficulty.ACE -> 0.01f
      }
    val tx =
      if (Random.nextFloat() < missChance) closest.x + 0.14f else closest.x
    val ty = closest.y

    val fromX = 0.50f
    val fromY = BaseDefenseGeometry.P2_BASE_Y
    val hit = hypot(closest.x - tx, closest.y - ty) <= closest.radius + 0.06f
    zaps.add(TapZapEffect(fromX, fromY, tx, ty, isP1 = false, hitEnemy = hit, life = 0.20f, maxLife = 0.20f))

    if (hit) {
      closest.hp -= 1
      closest.hitFlashSec = 0.15f
      if (closest.hp <= 0) {
        enemies.remove(closest)
        spawnSparks(closest.x, closest.y, count = 10, isP1Color = false, isRiftColor = false)
        metrics = metrics.copy(p2Kills = metrics.p2Kills + 1)
        events.add(BaseDefenseSoundEvent.EnemyKilled)
      } else {
        spawnSparks(closest.x, closest.y, count = 4, isP1Color = false, isRiftColor = true)
        events.add(BaseDefenseSoundEvent.ArmorHit)
      }
    }
  }

  private fun spawnSparks(
    cx: Float,
    cy: Float,
    count: Int,
    isP1Color: Boolean,
    isRiftColor: Boolean,
  ) {
    repeat(count) {
      val ang = Random.nextFloat() * 2f * PI.toFloat()
      val spd = 0.14f + Random.nextFloat() * 0.42f
      val life = 0.18f + Random.nextFloat() * 0.24f
      sparks.add(
        DefenseSpark(
          x = cx,
          y = cy,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd,
          life = life,
          maxLife = life,
          isP1Color = isP1Color,
          isRiftColor = isRiftColor,
        )
      )
    }
  }

  private fun updateEffects(dt: Float) {
    val zIt = zaps.iterator()
    while (zIt.hasNext()) {
      val z = zIt.next()
      z.life -= dt
      if (z.life <= 0f) zIt.remove()
    }
    val sIt = sparks.iterator()
    while (sIt.hasNext()) {
      val s = sIt.next()
      s.x += s.vx * dt
      s.y += s.vy * dt
      s.vx *= 0.93f
      s.vy *= 0.93f
      s.life -= dt
      if (s.life <= 0f) sIt.remove()
    }
  }

  fun snapshot(): BaseDefenseSnapshot =
    BaseDefenseSnapshot(
      enemies = enemies.map { it.copy() },
      barriers = barriers.toList(),
      pylons = pylons.toList(),
      zaps = zaps.map { it.copy() },
      sparks = sparks.map { it.copy() },
      metrics = metrics,
      screenShake = screenShake,
      waveBannerText = waveBannerText,
      waveBannerTimerSec = waveBannerTimerSec,
    )
}
