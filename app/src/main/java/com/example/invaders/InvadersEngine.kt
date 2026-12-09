package com.example.invaders

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.InvadersModeVariant
import com.example.model.InvadersSettings
import kotlin.math.abs
import kotlin.random.Random

enum class InvadersSoundEvent {
  PLAYER_LASER,
  ALIEN_KILLED,
  UFO_BONUS,
  PLAYER_HIT,
  WAVE_CLEARED,
}

data class AlienSnapshot(
  val id: Int,
  val tier: Int, // 0=Squid(30), 1=Crab(20), 2=Octopus(10), 3=BonusRaider(40)
  val x: Float,
  val y: Float,
)

data class BoltSnapshot(
  val x: Float,
  val y: Float,
  val isEnemy: Boolean,
  val fromP1: Boolean,
)

data class BunkerCellSnapshot(
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
  val hp: Int,
)

data class SectorSnapshot(
  val wave: Int,
  val aliens: List<AlienSnapshot>,
  val bolts: List<BoltSnapshot>,
  val bunkers: List<BunkerCellSnapshot>,
  val ufoX: Float?,
  val animFrame: Int,
  val p1X: Float,
  val p1Lives: Int,
  val p2X: Float,
  val p2Lives: Int,
  val invulnP1: Float,
  val invulnP2: Float,
)

data class InvadersSnapshot(
  val variant: InvadersModeVariant = InvadersModeVariant.VERSUS_DUEL,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val teamScore: Int = 0,
  val currentWave: Int = 1,
  val targetWaves: Int = 3,
  val primarySector: SectorSnapshot = SectorSnapshot(1, emptyList(), emptyList(), emptyList(), null, 0, 0.35f, 3, 0.65f, 3, 0f, 0f),
  val rivalSector: SectorSnapshot? = null,
  val statusBanner: String = "",
  val coopVictory: Boolean? = null,
  val winnerIsP1: Boolean? = null,
)

class InvadersEngine(initialSettings: InvadersSettings = InvadersSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val SECTOR_W = 1.0f
    const val SECTOR_H = 0.85f
    const val ALIEN_W = 0.068f
    const val ALIEN_H = 0.048f
    const val SHIP_W = 0.088f
    const val SHIP_Y = 0.77f
    const val BUNKER_Y = 0.65f
    const val FIRE_COOLDOWN = 0.28f
    const val SHIP_SPEED = 0.86f
  }

  private data class MutableAlien(
    val id: Int,
    val tier: Int,
    var x: Float,
    var y: Float,
  )

  private data class MutableBolt(
    var x: Float,
    var y: Float,
    var vy: Float,
    val isEnemy: Boolean,
    val fromP1: Boolean,
  )

  private data class MutableBunkerCell(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    var hp: Int = 3,
  )

  private inner class SectorState {
    var wave = 1
    val aliens = ArrayList<MutableAlien>(44)
    val bolts = ArrayList<MutableBolt>(24)
    val bunkers = ArrayList<MutableBunkerCell>(36)
    var dir = 1f
    var marchTimer = 0f
    var animFrame = 0
    var enemyFireTimer = 0.9f
    var ufoX: Float? = null
    var ufoDir = 1f
    var ufoSpawnTimer = 7.5f
    var nextAlienId = 1

    var p1X = 0.35f
    var p1TargetX: Float? = null
    var p1Firing = false
    var p1Cooldown = 0f
    var p1Lives = 3
    var p1Invuln = 0f

    var p2X = 0.65f
    var p2TargetX: Float? = null
    var p2Firing = false
    var p2Cooldown = 0f
    var p2Lives = 3
    var p2Invuln = 0f

    var breached = false

    fun spawnBunkers() {
      bunkers.clear()
      val centers = listOf(0.18f, 0.40f, 0.60f, 0.82f)
      val cellW = 0.036f
      val cellH = 0.022f
      for (cx in centers) {
        for (r in 0..1) {
          for (c in -1..1) {
            if (r == 1 && c == 0) continue // arch doorway under bunker
            bunkers.add(
              MutableBunkerCell(
                x = cx + c * cellW - cellW * 0.5f,
                y = BUNKER_Y + r * cellH,
                w = cellW,
                h = cellH,
                hp = 3,
              ),
            )
          }
        }
      }
    }

    fun spawnWave(waveNum: Int) {
      wave = waveNum
      aliens.clear()
      bolts.clear()
      dir = 1f
      marchTimer = 0f
      val cols = 7
      val rows = 4
      val startX = 0.14f
      val stepX = 0.115f
      val startY = (0.11f + (waveNum - 1) * 0.025f).coerceAtMost(0.22f)
      val stepY = 0.072f
      for (r in 0 until rows) {
        val tier = when (r) {
          0 -> 0
          1 -> 1
          else -> 2
        }
        for (c in 0 until cols) {
          aliens.add(MutableAlien(nextAlienId++, tier, startX + c * stepX, startY + r * stepY))
        }
      }
      enemyFireTimer = 0.9f
    }

    fun spawnBonusRaider() {
      val rx = 0.14f + rng.nextFloat() * 0.72f
      aliens.add(MutableAlien(nextAlienId++, 3, rx, 0.08f))
    }

    fun toSnapshot(): SectorSnapshot =
      SectorSnapshot(
        wave = wave,
        aliens = aliens.map { AlienSnapshot(it.id, it.tier, it.x, it.y) },
        bolts = bolts.map { BoltSnapshot(it.x, it.y, it.isEnemy, it.fromP1) },
        bunkers = bunkers.filter { it.hp > 0 }.map { BunkerCellSnapshot(it.x, it.y, it.w, it.h, it.hp) },
        ufoX = ufoX,
        animFrame = animFrame,
        p1X = p1X,
        p1Lives = p1Lives,
        p2X = p2X,
        p2Lives = p2Lives,
        invulnP1 = p1Invuln,
        invulnP2 = p2Invuln,
      )
  }

  private var settings = initialSettings
  private var primary = SectorState()
  private var rival: SectorState? = null

  private var p1Score = 0
  private var p2Score = 0
  private var currentWave = 1
  private var statusBanner = ""
  private var coopVictory: Boolean? = null
  private var winnerIsP1: Boolean? = null

  private val rng = Random(System.nanoTime())

  var snapshot: InvadersSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: InvadersSettings) {
    val variantChanged = newSettings.variant != settings.variant
    settings = newSettings
    if (variantChanged && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      publish()
    }
  }

  fun resetMatch(newSettings: InvadersSettings = settings) {
    settings = newSettings
    p1Score = 0
    p2Score = 0
    currentWave = 1
    coopVictory = null
    winnerIsP1 = null
    statusBanner =
      when (settings.variant) {
        InvadersModeVariant.COOP_DEFENSE -> "CO-OP SQUAD — DEFEND WAVE 1!"
        InvadersModeVariant.VERSUS_DUEL -> "VERSUS RAID — WAVE 1!"
        InvadersModeVariant.SCORE_RACE -> "SCORE HUNTER — WAVE 1!"
      }

    primary = SectorState().apply {
      if (settings.variant == InvadersModeVariant.VERSUS_DUEL) {
        p1X = 0.50f
        p2Lives = 0
      } else {
        p1X = 0.30f
        p2X = 0.70f
      }
      spawnBunkers()
      spawnWave(1)
    }

    rival =
      if (settings.variant == InvadersModeVariant.VERSUS_DUEL) {
        SectorState().apply {
          p2X = 0.50f
          p1Lives = 0
          spawnBunkers()
          spawnWave(1)
        }
      } else {
        null
      }

    publish()
  }

  fun setPilotInput(isP1: Boolean, targetX: Float?, firing: Boolean) {
    if (winnerIsP1 != null) return
    if (isP1) {
      primary.p1TargetX = targetX?.coerceIn(0.06f, 0.94f)
      primary.p1Firing = firing
    } else {
      val targetSector = rival ?: primary
      targetSector.p2TargetX = targetX?.coerceIn(0.06f, 0.94f)
      targetSector.p2Firing = firing
    }
  }

  private fun updateCpuPilot(sector: SectorState, isPrimarySharedField: Boolean, dt: Float) {
    if (sector.p2Lives <= 0) return
    // Dodge closest incoming enemy bolt if threatening ship X
    val incoming =
      sector.bolts
        .filter { it.isEnemy && it.y > 0.45f && abs(it.x - sector.p2X) < 0.08f }
        .minByOrNull { SHIP_Y - it.y }

    val speedSkill =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.65f
        CpuDifficulty.CHALLENGER -> 0.85f
        CpuDifficulty.ACE -> 1.0f
      }

    val desiredX: Float =
      if (incoming != null && settings.cpuDifficulty != CpuDifficulty.ROOKIE) {
        if (incoming.x < sector.p2X) (sector.p2X + 0.14f).coerceAtMost(0.92f)
        else (sector.p2X - 0.14f).coerceAtLeast(0.08f)
      } else if (sector.ufoX != null && settings.cpuDifficulty != CpuDifficulty.ROOKIE) {
        sector.ufoX!!
      } else {
        val targetAlien =
          if (isPrimarySharedField) {
            sector.aliens.maxByOrNull { it.y * 2f + (1f - abs(it.x - sector.p2X)) }
          } else {
            sector.aliens.minByOrNull { abs(it.x - sector.p2X) + (0.9f - it.y) * 0.4f }
          }
        targetAlien?.x ?: 0.5f
      }

    val dx = desiredX - sector.p2X
    if (abs(dx) > 0.01f) {
      val step = dx.coerceIn(-SHIP_SPEED * speedSkill * dt, SHIP_SPEED * speedSkill * dt)
      sector.p2X = (sector.p2X + step).coerceIn(0.06f, 0.94f)
    }

    val fireChance =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.45f
        CpuDifficulty.CHALLENGER -> 0.78f
        CpuDifficulty.ACE -> 0.98f
      }
    sector.p2Firing = (sector.aliens.isNotEmpty() || sector.ufoX != null) && rng.nextFloat() < fireChance
  }

  private fun stepSector(
    sec: SectorState,
    hasP1Ship: Boolean,
    hasP2Ship: Boolean,
    sendRaiderTo: SectorState?,
    dt: Float,
    events: MutableList<InvadersSoundEvent>,
  ) {
    sec.p1Invuln = (sec.p1Invuln - dt).coerceAtLeast(0f)
    sec.p2Invuln = (sec.p2Invuln - dt).coerceAtLeast(0f)
    sec.p1Cooldown = (sec.p1Cooldown - dt).coerceAtLeast(0f)
    sec.p2Cooldown = (sec.p2Cooldown - dt).coerceAtLeast(0f)

    // Move P1 ship smoothly toward touch X
    if (hasP1Ship && sec.p1Lives > 0) {
      sec.p1TargetX?.let { tx ->
        val dx = tx - sec.p1X
        val maxStep = SHIP_SPEED * dt
        sec.p1X = (sec.p1X + dx.coerceIn(-maxStep, maxStep)).coerceIn(0.06f, 0.94f)
      }
      if (sec.p1Firing && sec.p1Cooldown <= 0f) {
        sec.bolts.add(MutableBolt(sec.p1X, SHIP_Y - 0.03f, vy = -1.25f, isEnemy = false, fromP1 = true))
        sec.p1Cooldown = FIRE_COOLDOWN
        events.add(InvadersSoundEvent.PLAYER_LASER)
      }
    }

    // Move P2 ship
    if (hasP2Ship && sec.p2Lives > 0) {
      sec.p2TargetX?.let { tx ->
        val dx = tx - sec.p2X
        val maxStep = SHIP_SPEED * dt
        sec.p2X = (sec.p2X + dx.coerceIn(-maxStep, maxStep)).coerceIn(0.06f, 0.94f)
      }
      if (sec.p2Firing && sec.p2Cooldown <= 0f) {
        sec.bolts.add(MutableBolt(sec.p2X, SHIP_Y - 0.03f, vy = -1.25f, isEnemy = false, fromP1 = false))
        sec.p2Cooldown = FIRE_COOLDOWN
        events.add(InvadersSoundEvent.PLAYER_LASER)
      }
    }

    // Mystery UFO
    if (sec.ufoX == null) {
      sec.ufoSpawnTimer -= dt
      if (sec.ufoSpawnTimer <= 0f) {
        sec.ufoDir = if (rng.nextBoolean()) 1f else -1f
        sec.ufoX = if (sec.ufoDir > 0f) 0.02f else 0.98f
        sec.ufoSpawnTimer = 8.5f + rng.nextFloat() * 4f
      }
    } else {
      val nx = sec.ufoX!! + sec.ufoDir * 0.28f * dt
      sec.ufoX = if (nx in -0.05f..1.05f) nx else null
    }

    // Marching aliens (faster as fewer remain!)
    if (sec.aliens.isNotEmpty()) {
      val ratio = sec.aliens.size / 28f
      val stepInterval = (0.12f + ratio * 0.42f) / (1f + (sec.wave - 1) * 0.14f)
      sec.marchTimer += dt
      if (sec.marchTimer >= stepInterval) {
        sec.marchTimer = 0f
        sec.animFrame = 1 - sec.animFrame
        val stepDx = sec.dir * 0.024f
        var hitEdge = false
        for (a in sec.aliens) {
          val nx = a.x + stepDx
          if (nx < 0.06f || nx > 0.94f) hitEdge = true
        }
        if (hitEdge) {
          sec.dir = -sec.dir
          for (a in sec.aliens) {
            a.y += 0.032f
            if (a.y >= BUNKER_Y - 0.02f) sec.breached = true
          }
        } else {
          for (a in sec.aliens) a.x += stepDx
        }
      }

      // Enemy firing
      sec.enemyFireTimer -= dt
      if (sec.enemyFireTimer <= 0f) {
        sec.enemyFireTimer = (0.85f - (sec.wave - 1) * 0.12f).coerceAtLeast(0.35f) + rng.nextFloat() * 0.55f
        val shooter = sec.aliens[rng.nextInt(sec.aliens.size)]
        sec.bolts.add(MutableBolt(shooter.x, shooter.y + 0.025f, vy = 0.62f, isEnemy = true, fromP1 = false))
      }
    }

    // Update bolts & collisions
    val boltIter = sec.bolts.iterator()
    while (boltIter.hasNext()) {
      val b = boltIter.next()
      b.y += b.vy * dt
      if (b.y < -0.04f || b.y > SECTOR_H + 0.04f) {
        boltIter.remove()
        continue
      }

      // Bunkers absorb both player & enemy shots
      var consumed = false
      for (cell in sec.bunkers) {
        if (cell.hp > 0 && b.x in cell.x..(cell.x + cell.w) && b.y in cell.y..(cell.y + cell.h)) {
          cell.hp--
          consumed = true
          break
        }
      }
      if (consumed) {
        boltIter.remove()
        continue
      }

      if (!b.isEnemy) {
        // Check Mystery UFO
        val ux = sec.ufoX
        if (ux != null && abs(b.x - ux) < 0.055f && abs(b.y - 0.055f) < 0.035f) {
          sec.ufoX = null
          if (b.fromP1) p1Score += 100 else p2Score += 100
          events.add(InvadersSoundEvent.UFO_BONUS)
          sendRaiderTo?.spawnBonusRaider()
          boltIter.remove()
          continue
        }

        // Check aliens
        var hitIdx = -1
        for (i in 0 until sec.aliens.size) {
          val a = sec.aliens[i]
          if (abs(b.x - a.x) < ALIEN_W * 0.55f && abs(b.y - a.y) < ALIEN_H * 0.55f) {
            hitIdx = i
            break
          }
        }
        if (hitIdx >= 0) {
          val killed = sec.aliens.removeAt(hitIdx)
          val pts =
            when (killed.tier) {
              0 -> 30
              1 -> 20
              3 -> 40
              else -> 10
            }
          if (b.fromP1) p1Score += pts else p2Score += pts
          if (killed.tier == 0 && sendRaiderTo != null && rng.nextFloat() < 0.35f) {
            sendRaiderTo.spawnBonusRaider()
          }
          events.add(InvadersSoundEvent.ALIEN_KILLED)
          boltIter.remove()
          continue
        }
      } else {
        // Enemy bolt hits P1 or P2 ship
        if (hasP1Ship && sec.p1Lives > 0 && sec.p1Invuln <= 0f && abs(b.x - sec.p1X) < SHIP_W * 0.48f && abs(b.y - SHIP_Y) < 0.035f) {
          sec.p1Lives--
          sec.p1Invuln = 1.15f
          events.add(InvadersSoundEvent.PLAYER_HIT)
          boltIter.remove()
          continue
        }
        if (hasP2Ship && sec.p2Lives > 0 && sec.p2Invuln <= 0f && abs(b.x - sec.p2X) < SHIP_W * 0.48f && abs(b.y - SHIP_Y) < 0.035f) {
          sec.p2Lives--
          sec.p2Invuln = 1.15f
          events.add(InvadersSoundEvent.PLAYER_HIT)
          boltIter.remove()
          continue
        }
      }
    }
  }

  fun step(dt: Float, events: MutableList<InvadersSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    val rivalSec = rival
    when (settings.variant) {
      InvadersModeVariant.VERSUS_DUEL -> {
        if (rivalSec != null) {
          if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
            updateCpuPilot(rivalSec, isPrimarySharedField = false, dt = dt)
          }
          stepSector(primary, hasP1Ship = true, hasP2Ship = false, sendRaiderTo = rivalSec, dt = dt, events = events)
          stepSector(rivalSec, hasP1Ship = false, hasP2Ship = true, sendRaiderTo = primary, dt = dt, events = events)

          if (primary.aliens.isEmpty()) {
            if (primary.wave >= settings.targetWaves) {
              winnerIsP1 = true
              statusBanner = "P1 CLEARED ALL ${settings.targetWaves} WAVES!"
            } else {
              primary.spawnWave(primary.wave + 1)
              currentWave = maxOf(currentWave, primary.wave)
              events.add(InvadersSoundEvent.WAVE_CLEARED)
            }
          }
          if (winnerIsP1 == null && rivalSec.aliens.isEmpty()) {
            val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
            if (rivalSec.wave >= settings.targetWaves) {
              winnerIsP1 = false
              statusBanner = "$opp CLEARED ALL ${settings.targetWaves} WAVES!"
            } else {
              rivalSec.spawnWave(rivalSec.wave + 1)
              currentWave = maxOf(currentWave, rivalSec.wave)
              events.add(InvadersSoundEvent.WAVE_CLEARED)
            }
          }

          if (winnerIsP1 == null) {
            val p1Dead = primary.p1Lives <= 0 || primary.breached
            val p2Dead = rivalSec.p2Lives <= 0 || rivalSec.breached
            if (p1Dead && p2Dead) {
              winnerIsP1 = p1Score >= p2Score
              statusBanner = "DOUBLE BREACH — HIGHEST SCORE WINS!"
            } else if (p1Dead) {
              winnerIsP1 = false
              statusBanner = "P1 SECTOR OVERRUN!"
            } else if (p2Dead) {
              winnerIsP1 = true
              val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
              statusBanner = "$opp SECTOR OVERRUN!"
            }
          }
        }
      }

      InvadersModeVariant.COOP_DEFENSE -> {
        if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
          updateCpuPilot(primary, isPrimarySharedField = true, dt = dt)
        }
        stepSector(primary, hasP1Ship = true, hasP2Ship = true, sendRaiderTo = null, dt = dt, events = events)

        if (primary.aliens.isEmpty()) {
          if (primary.wave >= settings.targetWaves) {
            coopVictory = true
            winnerIsP1 = true
            statusBanner = "EARTH SAVED — ALL ${settings.targetWaves} WAVES CLEARED!"
          } else {
            primary.spawnWave(primary.wave + 1)
            currentWave = primary.wave
            statusBanner = "WAVE $currentWave INCOMING!"
            events.add(InvadersSoundEvent.WAVE_CLEARED)
          }
        } else if (primary.breached || (primary.p1Lives <= 0 && primary.p2Lives <= 0)) {
          coopVictory = false
          winnerIsP1 = false
          statusBanner = "EARTH OVERRUN — SQUAD DEFEATED!"
        }
      }

      InvadersModeVariant.SCORE_RACE -> {
        if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
          updateCpuPilot(primary, isPrimarySharedField = true, dt = dt)
        }
        stepSector(primary, hasP1Ship = true, hasP2Ship = true, sendRaiderTo = null, dt = dt, events = events)

        if (primary.aliens.isEmpty()) {
          if (primary.wave >= settings.targetWaves) {
            winnerIsP1 = p1Score >= p2Score
            statusBanner = "SWARM CLEARED — ${if (p1Score >= p2Score) "P1" else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"} TOP GUN!"
          } else {
            primary.spawnWave(primary.wave + 1)
            currentWave = primary.wave
            events.add(InvadersSoundEvent.WAVE_CLEARED)
          }
        } else if (primary.breached || (primary.p1Lives <= 0 && primary.p2Lives <= 0)) {
          winnerIsP1 =
            when {
              primary.p1Lives > 0 && primary.p2Lives <= 0 -> true
              primary.p2Lives > 0 && primary.p1Lives <= 0 -> false
              else -> p1Score >= p2Score
            }
          statusBanner = "INVASION ENDED — HIGH SCORE DECIDES!"
        }
      }
    }

    publish()
    return winnerIsP1 != null
  }

  private fun buildSnapshot(): InvadersSnapshot =
    InvadersSnapshot(
      variant = settings.variant,
      p1Score = p1Score,
      p2Score = p2Score,
      teamScore = p1Score + p2Score,
      currentWave = currentWave,
      targetWaves = settings.targetWaves,
      primarySector = primary.toSnapshot(),
      rivalSector = rival?.toSnapshot(),
      statusBanner = statusBanner,
      coopVictory = coopVictory,
      winnerIsP1 = winnerIsP1,
    )

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
