package com.example.kingguard

import com.example.model.GameMode
import com.example.model.KingGuardSettings
import com.example.model.KingGuardVariant
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class KingGuardSoundEvent {
  SWORD_SLASH,
  ENEMY_KILL,
  KING_HIT,
  UPGRADE_READY,
  UPGRADE_PICKED,
  WAVE_CLEAR,
  VICTORY,
  DEFEAT,
}

enum class KingEnemyKind(
  val label: String,
  val baseHp: Float,
  val speed: Float,
  val radius: Float,
  val kingDmg: Int,
  val scoreValue: Int,
) {
  GOBLIN("Goblin Raider", 22f, 0.145f, 0.025f, 4, 25),
  SKELETON("Bone Runner", 34f, 0.165f, 0.027f, 6, 40),
  ORC_BRUTE("Orc Brute", 72f, 0.095f, 0.036f, 10, 75),
  WARLORD("Dread Warlord", 220f, 0.075f, 0.050f, 16, 250),
}

enum class KingUpgradeType(
  val title: String,
  val badge: String,
  val description: String,
  val accentHex: Long,
) {
  WHIRLWIND_EDGE("Whirlwind Edge", "DMG +35%", "Wider cleave arc and +35% hero blade damage.", 0xFF38BDF8),
  HASTE_AURA("Quicksilver Haste", "SPD +22%", "Heroes move 14% faster and swing 22% quicker.", 0xFF22D3EE),
  CROSSBOW_VOLLEY("Royal Crossbow", "AUTO BOLT", "Auto-fire piercing bolts at distant raiders.", 0xFFFACC15),
  ORBITING_SHIELDS("Paladin Shields", "ORBIT +2", "Holy shields orbit each knight, bashing foes.", 0xFF34D399),
  ARC_LIGHTNING("Storm Arc", "CHAIN ZAP", "Every other slash unleashes chain lightning.", 0xFFA78BFA),
  KING_MENDING("Royal Apothecary", "+35 HP / +20 SHD", "Heals the King (+35 HP) & adds +20 Fortification.", 0xFF4ADE80),
  THRONE_BALLISTA("Throne Ballista", "KEEP TURRET", "Upgrades the King's keep to auto-snipe threats.", 0xFFF97316),
  TITAN_CLEAVE("Titan Cleave", "KNOCKBACK+", "Heavy impact slams enemies back away from Keep.", 0xFFFB7185),
}

data class KingHeroSnapshot(
  val isP1: Boolean,
  val x: Float,
  val y: Float,
  val facingAngleRad: Float,
  val slashFlash: Float,
  val shieldOrbAngleRad: Float,
)

data class KingEnemySnapshot(
  val id: Int,
  val kind: KingEnemyKind,
  val x: Float,
  val y: Float,
  val hp: Float,
  val maxHp: Float,
  val hitFlash: Float,
)

data class KingBoltSnapshot(
  val x: Float,
  val y: Float,
  val isGold: Boolean,
)

data class KingSlashSnapshot(
  val x: Float,
  val y: Float,
  val angleRad: Float,
  val radius: Float,
  val isP1: Boolean,
  val alpha: Float,
)

data class KingLightningSnapshot(
  val x1: Float,
  val y1: Float,
  val x2: Float,
  val y2: Float,
  val alpha: Float,
)

data class KingGuardSnapshot(
  val heroes: List<KingHeroSnapshot> = emptyList(),
  val enemies: List<KingEnemySnapshot> = emptyList(),
  val bolts: List<KingBoltSnapshot> = emptyList(),
  val slashes: List<KingSlashSnapshot> = emptyList(),
  val lightnings: List<KingLightningSnapshot> = emptyList(),
  val kingHp: Int = 100,
  val kingMaxHp: Int = 100,
  val kingShield: Int = 0,
  val kingHitFlash: Float = 0f,
  val waveNumber: Int = 1,
  val targetWaves: Int = 8,
  val killsTotal: Int = 0,
  val killsTowardUpgrade: Int = 0,
  val killsNeededForUpgrade: Int = 7,
  val upgradeLevel: Int = 1,
  val upgradeDraftActive: Boolean = false,
  val draftPickerIsP1: Boolean = true,
  val draftOptions: List<KingUpgradeType> = emptyList(),
  val shieldCountPerHero: Int = 0,
  val score: Int = 0,
  val waveBannerSec: Float = 0f,
  val statusBanner: String = "DEFEND THE KING!",
  val matchEnded: Boolean = false,
  val coOpVictory: Boolean = false,
)

private class MutableHero(
  val isP1: Boolean,
  var x: Float,
  var y: Float,
) {
  var inDx = 0f
  var inDy = 0f
  var facingRad = if (isP1) -PI.toFloat() / 2f else PI.toFloat() / 2f
  var attackCd = 0f
  var boltCd = 0f
  var attackCounter = 0
  var slashFlash = 0f
  var shieldAngle = 0f
  var shieldHitCd = 0f
}

private class MutableEnemy(
  val id: Int,
  val kind: KingEnemyKind,
  var x: Float,
  var y: Float,
  var hp: Float,
  val maxHp: Float,
  val speed: Float,
) {
  var attackCd = 0f
  var hitFlash = 0f
  var vxKnock = 0f
  var vyKnock = 0f
}

private class MutableBolt(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var dmg: Float,
  var pierce: Int,
  val isGold: Boolean,
  var life: Float = 1.6f,
)

private class MutableSlash(
  val x: Float,
  val y: Float,
  val angleRad: Float,
  val radius: Float,
  val isP1: Boolean,
  var life: Float = 0.22f,
)

private class MutableLightning(
  val x1: Float,
  val y1: Float,
  val x2: Float,
  val y2: Float,
  var life: Float = 0.20f,
)

class KingGuardEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val ARENA_W = 1.0f
    const val ARENA_H = 1.15f
    const val KING_X = 0.50f
    const val KING_Y = 0.575f
    const val THRONE_RADIUS = 0.088f
    const val HERO_RADIUS = 0.032f
  }

  private var settings = KingGuardSettings()
  private var rng = Random(1L)

  private val p1Hero = MutableHero(true, 0.50f, 0.78f)
  private val p2Hero = MutableHero(false, 0.50f, 0.37f)

  private val enemies = ArrayList<MutableEnemy>()
  private val bolts = ArrayList<MutableBolt>()
  private val slashes = ArrayList<MutableSlash>()
  private val lightnings = ArrayList<MutableLightning>()

  private var nextEnemyId = 1
  private var kingHp = 100
  private var kingMaxHp = 100
  private var kingShield = 0
  private var kingHitFlash = 0f

  private var waveNumber = 1
  private var enemiesToSpawnInWave = 8
  private var spawnTimer = 0.4f
  private var wavePauseTimer = 0f
  private var waveBannerSec = 1.6f
  private var throneTurretCd = 0f

  private var killsTotal = 0
  private var killsTowardUpgrade = 0
  private var killsNeededForUpgrade = 7
  private var upgradeLevel = 1
  private var score = 0

  // Upgrade stacks
  private var dmgMult = 1.0f
  private var speedMult = 1.0f
  private var slashRangeMult = 1.0f
  private var knockbackMult = 1.0f
  private var crossbowLevel = 0
  private var shieldCount = 0
  private var lightningLevel = 0
  private var ballistaLevel = 0

  private var upgradeDraftActive = false
  private var draftPickerIsP1 = true
  private var draftOptions: List<KingUpgradeType> = emptyList()

  private var matchEnded = false
  private var coOpVictory = false
  private var statusBanner = "WAVE 1 · DEFEND THE KING!"

  var snapshot: KingGuardSnapshot = KingGuardSnapshot()
    private set

  init {
    resetMatch(KingGuardSettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: KingGuardSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: KingGuardSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)

    p1Hero.x = 0.50f
    p1Hero.y = 0.78f
    p1Hero.inDx = 0f
    p1Hero.inDy = 0f
    p1Hero.facingRad = -PI.toFloat() / 2f
    p1Hero.attackCd = 0f
    p1Hero.boltCd = 0f
    p1Hero.attackCounter = 0
    p1Hero.slashFlash = 0f
    p1Hero.shieldAngle = 0f
    p1Hero.shieldHitCd = 0f

    p2Hero.x = 0.50f
    p2Hero.y = 0.37f
    p2Hero.inDx = 0f
    p2Hero.inDy = 0f
    p2Hero.facingRad = PI.toFloat() / 2f
    p2Hero.attackCd = 0f
    p2Hero.boltCd = 0f
    p2Hero.attackCounter = 0
    p2Hero.slashFlash = 0f
    p2Hero.shieldAngle = PI.toFloat()
    p2Hero.shieldHitCd = 0f

    enemies.clear()
    bolts.clear()
    slashes.clear()
    lightnings.clear()
    nextEnemyId = 1

    kingMaxHp = settings.kingMaxHp
    kingHp = kingMaxHp
    kingShield = 15
    kingHitFlash = 0f

    waveNumber = 1
    enemiesToSpawnInWave = 8
    spawnTimer = 0.35f
    wavePauseTimer = 0f
    waveBannerSec = 1.6f
    throneTurretCd = 0f

    killsTotal = 0
    killsTowardUpgrade = 0
    killsNeededForUpgrade = 7
    upgradeLevel = 1
    score = 0

    dmgMult = 1.0f
    speedMult = 1.0f
    slashRangeMult = 1.0f
    knockbackMult = 1.0f
    crossbowLevel = 0
    shieldCount = 0
    lightningLevel = 0
    ballistaLevel = 0

    upgradeDraftActive = false
    draftPickerIsP1 = true
    draftOptions = emptyList()
    matchEnded = false
    coOpVictory = false
    statusBanner = "WAVE 1 · DEFEND THE KING!"
    snapshot = buildSnapshot()
  }

  fun setKnightInput(isP1: Boolean, dx: Float, dy: Float) {
    val h = if (isP1) p1Hero else p2Hero
    val len = hypot(dx, dy)
    if (len > 1f) {
      h.inDx = dx / len
      h.inDy = dy / len
    } else {
      h.inDx = dx
      h.inDy = dy
    }
  }

  fun pickUpgrade(optionIndex: Int, outEvents: MutableList<KingGuardSoundEvent>): Boolean {
    if (!upgradeDraftActive || optionIndex !in draftOptions.indices) return false
    val chosen = draftOptions[optionIndex]
    applyUpgrade(chosen)
    upgradeDraftActive = false
    draftOptions = emptyList()
    upgradeLevel++
    killsTowardUpgrade = 0
    killsNeededForUpgrade = (6 + upgradeLevel * 3).coerceAtMost(24)
    if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      draftPickerIsP1 = !draftPickerIsP1
    }
    statusBanner = "${chosen.title.uppercase()} EQUIPPED!"
    outEvents.add(KingGuardSoundEvent.UPGRADE_PICKED)
    snapshot = buildSnapshot()
    return true
  }

  private fun applyUpgrade(u: KingUpgradeType) {
    when (u) {
      KingUpgradeType.WHIRLWIND_EDGE -> {
        dmgMult += 0.35f
        slashRangeMult += 0.16f
      }
      KingUpgradeType.HASTE_AURA -> {
        speedMult += 0.22f
      }
      KingUpgradeType.CROSSBOW_VOLLEY -> {
        crossbowLevel++
      }
      KingUpgradeType.ORBITING_SHIELDS -> {
        shieldCount = (shieldCount + 2).coerceAtMost(6)
      }
      KingUpgradeType.ARC_LIGHTNING -> {
        lightningLevel++
      }
      KingUpgradeType.KING_MENDING -> {
        kingHp = (kingHp + 35).coerceAtMost(kingMaxHp)
        kingShield = (kingShield + 20).coerceAtMost(60)
      }
      KingUpgradeType.THRONE_BALLISTA -> {
        ballistaLevel++
      }
      KingUpgradeType.TITAN_CLEAVE -> {
        knockbackMult += 0.55f
        dmgMult += 0.15f
      }
    }
  }

  fun step(dt: Float, outEvents: MutableList<KingGuardSoundEvent>): Boolean {
    if (matchEnded) return true
    if (upgradeDraftActive) {
      snapshot = buildSnapshot()
      return false
    }

    if (kingHitFlash > 0f) kingHitFlash = max(0f, kingHitFlash - dt)
    if (waveBannerSec > 0f) waveBannerSec = max(0f, waveBannerSec - dt)

    // Decay visual slashes & lightnings
    slashes.forEach { it.life -= dt }
    slashes.removeAll { it.life <= 0f }
    lightnings.forEach { it.life -= dt }
    lightnings.removeAll { it.life <= 0f }

    // Spawn enemies for current wave
    if (wavePauseTimer > 0f) {
      wavePauseTimer -= dt
      if (wavePauseTimer <= 0f) {
        waveNumber++
        enemiesToSpawnInWave = 7 + waveNumber * 4
        spawnTimer = 0.25f
        waveBannerSec = 1.6f
        statusBanner = "WAVE $waveNumber INCOMING!"
      }
    } else if (enemiesToSpawnInWave > 0) {
      spawnTimer -= dt
      if (spawnTimer <= 0f) {
        spawnWaveEnemy()
        enemiesToSpawnInWave--
        val baseInterval = (1.15f - waveNumber * 0.08f).coerceAtLeast(0.32f)
        spawnTimer = baseInterval * (0.75f + rng.nextFloat() * 0.45f)
      }
    } else if (enemies.isEmpty()) {
      outEvents.add(KingGuardSoundEvent.WAVE_CLEAR)
      if (settings.variant == KingGuardVariant.SIEGE_8_WAVES && waveNumber >= settings.variant.targetWaves) {
        coOpVictory = true
        matchEnded = true
        statusBanner = "CASTLE SAVED! THE KING TRIUMPHS!"
        outEvents.add(KingGuardSoundEvent.VICTORY)
        snapshot = buildSnapshot()
        return true
      } else {
        wavePauseTimer = 1.35f
        statusBanner = "WAVE $waveNumber CLEARED!"
      }
    }

    // Update P1 hero and P2 (Human Co-Op OR AI Co-Op Knight)
    updateHero(p1Hero, dt, outEvents)
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      updateAiPartnerSteering()
    }
    updateHero(p2Hero, dt, outEvents)

    // Update King's Keep Ballista Turret if upgraded
    if (ballistaLevel > 0) {
      throneTurretCd -= dt
      if (throneTurretCd <= 0f && enemies.isNotEmpty()) {
        val target = enemies.minByOrNull { hypot(it.x - KING_X, it.y - KING_Y) }
        if (target != null) {
          val dx = target.x - KING_X
          val dy = target.y - KING_Y
          val dist = hypot(dx, dy).coerceAtLeast(0.01f)
          val spd = 0.85f
          bolts.add(
            MutableBolt(
              x = KING_X + (dx / dist) * (THRONE_RADIUS * 0.8f),
              y = KING_Y + (dy / dist) * (THRONE_RADIUS * 0.8f),
              vx = (dx / dist) * spd,
              vy = (dy / dist) * spd,
              dmg = 24f + ballistaLevel * 12f,
              pierce = 1 + ballistaLevel / 2,
              isGold = true,
            ),
          )
          throneTurretCd = (0.95f - ballistaLevel * 0.14f).coerceAtLeast(0.32f)
        }
      }
    }

    // Update bolts
    updateBolts(dt, outEvents)

    // Update enemies & check castle attacks
    updateEnemies(dt, outEvents)

    // Check Upgrade Draft trigger!
    if (!matchEnded && !upgradeDraftActive && killsTowardUpgrade >= killsNeededForUpgrade) {
      triggerUpgradeDraft(outEvents)
    }

    snapshot = buildSnapshot()
    return matchEnded
  }

  private fun updateAiPartnerSteering() {
    val diff = settings.cpuDifficulty
    val aggroDist = diff.lerp(0.26f, 0.65f)
    val threat =
      enemies.minByOrNull {
        val distToKing = hypot(it.x - KING_X, it.y - KING_Y)
        val distToSelf = hypot(it.x - p2Hero.x, it.y - p2Hero.y)
        distToKing * 0.72f + distToSelf * 0.28f
      }
    if (threat != null && hypot(threat.x - KING_X, threat.y - KING_Y) < aggroDist) {
      val dx = threat.x - p2Hero.x
      val dy = threat.y - p2Hero.y
      val dist = hypot(dx, dy)
      val stopDist = 0.085f
      if (dist > stopDist) {
        val scale = diff.lerp(0.55f, 0.98f)
        p2Hero.inDx = (dx / dist) * scale
        p2Hero.inDy = (dy / dist) * scale
      } else {
        p2Hero.inDx = 0f
        p2Hero.inDy = 0f
      }
    } else {
      // Orbit patrol upper courtyard flank near King
      val gx = 0.50f
      val gy = 0.37f
      val dx = gx - p2Hero.x
      val dy = gy - p2Hero.y
      val dist = hypot(dx, dy)
      if (dist > 0.03f) {
        p2Hero.inDx = (dx / dist) * 0.65f
        p2Hero.inDy = (dy / dist) * 0.65f
      } else {
        p2Hero.inDx = 0f
        p2Hero.inDy = 0f
      }
    }
  }

  private fun updateHero(hero: MutableHero, dt: Float, outEvents: MutableList<KingGuardSoundEvent>) {
    val heroMoveSpeed = 0.30f * (1f + (speedMult - 1f) * 0.55f)
    if (hypot(hero.inDx, hero.inDy) > 0.04f) {
      hero.x += hero.inDx * heroMoveSpeed * dt
      hero.y += hero.inDy * heroMoveSpeed * dt
      hero.facingRad = atan2(hero.inDy, hero.inDx)
    }

    // Clamp courtyard perimeter & push out of central throne keep
    val pad = HERO_RADIUS + 0.02f
    hero.x = hero.x.coerceIn(pad, ARENA_W - pad)
    hero.y = hero.y.coerceIn(pad, ARENA_H - pad)
    val kdx = hero.x - KING_X
    val kdy = hero.y - KING_Y
    val kdist = hypot(kdx, kdy)
    val minKeepDist = THRONE_RADIUS + HERO_RADIUS
    if (kdist < minKeepDist) {
      val nx = if (kdist > 0.001f) kdx / kdist else 0f
      val ny = if (kdist > 0.001f) kdy / kdist else 1f
      hero.x = KING_X + nx * minKeepDist
      hero.y = KING_Y + ny * minKeepDist
    }

    if (hero.slashFlash > 0f) hero.slashFlash = max(0f, hero.slashFlash - dt)
    if (hero.attackCd > 0f) hero.attackCd -= dt
    if (hero.boltCd > 0f) hero.boltCd -= dt
    if (hero.shieldHitCd > 0f) hero.shieldHitCd -= dt

    // Orbiting Paladin Shields
    if (shieldCount > 0) {
      hero.shieldAngle = (hero.shieldAngle + dt * 3.8f) % (2f * PI.toFloat())
      val orbitR = 0.095f
      if (hero.shieldHitCd <= 0f) {
        for (i in 0 until shieldCount) {
          val a = hero.shieldAngle + i * (2f * PI.toFloat() / shieldCount)
          val sx = hero.x + cos(a) * orbitR
          val sy = hero.y + sin(a) * orbitR
          val hitEnemy = enemies.firstOrNull { hypot(it.x - sx, it.y - sy) < it.kind.radius + 0.032f }
          if (hitEnemy != null) {
            damageEnemy(hitEnemy, 18f * dmgMult, sx, sy, 0.24f * knockbackMult, outEvents)
            hero.shieldHitCd = 0.22f
            break
          }
        }
      }
    }

    // Auto Melee Cleave toward nearest threat in range!
    val cleaveRange = 0.168f * slashRangeMult
    if (hero.attackCd <= 0f) {
      val nearest = enemies.minByOrNull { hypot(it.x - hero.x, it.y - hero.y) }
      if (nearest != null && hypot(nearest.x - hero.x, nearest.y - hero.y) <= cleaveRange + nearest.kind.radius) {
        val atkAngle = atan2(nearest.y - hero.y, nearest.x - hero.x)
        hero.facingRad = atkAngle
        hero.slashFlash = 0.18f
        hero.attackCd = (0.50f / speedMult).coerceAtLeast(0.18f)
        hero.attackCounter++
        slashes.add(MutableSlash(hero.x, hero.y, atkAngle, cleaveRange, hero.isP1))
        outEvents.add(KingGuardSoundEvent.SWORD_SLASH)

        val targetsInReach =
          enemies.filter { e ->
            val d = hypot(e.x - hero.x, e.y - hero.y)
            if (d > cleaveRange + e.kind.radius) return@filter false
            val angDiff = kotlin.math.abs(normalizeAngle(atan2(e.y - hero.y, e.x - hero.x) - atkAngle))
            angDiff <= 1.25f || d <= HERO_RADIUS + e.kind.radius + 0.03f
          }
        for (e in targetsInReach) {
          damageEnemy(e, 26f * dmgMult, hero.x, hero.y, 0.28f * knockbackMult, outEvents)
        }

        // Storm Arc Chain Lightning
        if (lightningLevel > 0 && hero.attackCounter % 2 == 0) {
          val chainTargets =
            enemies
              .sortedBy { hypot(it.x - hero.x, it.y - hero.y) }
              .take(1 + lightningLevel * 2)
          var px = hero.x
          var py = hero.y
          for (ct in chainTargets) {
            if (hypot(ct.x - px, ct.y - py) <= 0.34f) {
              lightnings.add(MutableLightning(px, py, ct.x, ct.y))
              damageEnemy(ct, 18f * dmgMult * (1f + 0.25f * lightningLevel), px, py, 0.10f, outEvents)
              px = ct.x
              py = ct.y
            }
          }
        }
      }
    }

    // Auto Crossbow Bolts if unlocked
    if (crossbowLevel > 0 && hero.boltCd <= 0f && enemies.isNotEmpty()) {
      val target = enemies.minByOrNull { hypot(it.x - hero.x, it.y - hero.y) }
      if (target != null) {
        val dx = target.x - hero.x
        val dy = target.y - hero.y
        val dist = hypot(dx, dy).coerceAtLeast(0.01f)
        val boltSpd = 0.78f
        bolts.add(
          MutableBolt(
            x = hero.x,
            y = hero.y,
            vx = (dx / dist) * boltSpd,
            vy = (dy / dist) * boltSpd,
            dmg = 22f * dmgMult + crossbowLevel * 8f,
            pierce = crossbowLevel,
            isGold = false,
          ),
        )
        hero.boltCd = (0.85f / speedMult - crossbowLevel * 0.08f).coerceAtLeast(0.28f)
      }
    }
  }

  private fun updateBolts(dt: Float, outEvents: MutableList<KingGuardSoundEvent>) {
    val iter = bolts.iterator()
    while (iter.hasNext()) {
      val b = iter.next()
      b.x += b.vx * dt
      b.y += b.vy * dt
      b.life -= dt
      if (b.life <= 0f || b.x < -0.05f || b.x > ARENA_W + 0.05f || b.y < -0.05f || b.y > ARENA_H + 0.05f) {
        iter.remove()
        continue
      }
      val hit = enemies.firstOrNull { hypot(it.x - b.x, it.y - b.y) < it.kind.radius + 0.020f }
      if (hit != null) {
        damageEnemy(hit, b.dmg, b.x, b.y, 0.14f * knockbackMult, outEvents)
        b.pierce--
        if (b.pierce <= 0) iter.remove()
      }
    }
  }

  private fun updateEnemies(dt: Float, outEvents: MutableList<KingGuardSoundEvent>) {
    val iter = enemies.iterator()
    while (iter.hasNext()) {
      val e = iter.next()
      if (e.hp <= 0f) {
        iter.remove()
        continue
      }
      if (e.hitFlash > 0f) e.hitFlash = max(0f, e.hitFlash - dt)
      if (e.attackCd > 0f) e.attackCd -= dt

      // Apply knockback decay
      e.x += e.vxKnock * dt
      e.y += e.vyKnock * dt
      e.vxKnock *= 0.84f
      e.vyKnock *= 0.84f

      // March toward the central King!
      val dx = KING_X - e.x
      val dy = KING_Y - e.y
      val dist = hypot(dx, dy).coerceAtLeast(0.001f)
      val stopDist = THRONE_RADIUS + e.kind.radius * 0.9f
      if (dist > stopDist) {
        e.x += (dx / dist) * e.speed * dt
        e.y += (dy / dist) * e.speed * dt
      } else if (e.attackCd <= 0f) {
        // Strike the King's keep!
        var remDmg = e.kind.kingDmg
        if (kingShield > 0) {
          val absorbed = min(kingShield, remDmg)
          kingShield -= absorbed
          remDmg -= absorbed
        }
        if (remDmg > 0) {
          kingHp = max(0, kingHp - remDmg)
        }
        kingHitFlash = 0.25f
        e.attackCd = 1.05f
        // Slight recoil away from throne
        e.vxKnock -= (dx / dist) * 0.18f
        e.vyKnock -= (dy / dist) * 0.18f
        outEvents.add(KingGuardSoundEvent.KING_HIT)

        if (kingHp <= 0) {
          matchEnded = true
          coOpVictory = false
          statusBanner = "THE THRONE FELL ON WAVE $waveNumber!"
          outEvents.add(KingGuardSoundEvent.DEFEAT)
          return
        }
      }
    }
  }

  private fun damageEnemy(
    e: MutableEnemy,
    dmg: Float,
    srcX: Float,
    srcY: Float,
    knockSpeed: Float,
    outEvents: MutableList<KingGuardSoundEvent>,
  ) {
    if (e.hp <= 0f) return
    e.hp -= dmg
    e.hitFlash = 0.14f
    val dx = e.x - srcX
    val dy = e.y - srcY
    val d = hypot(dx, dy).coerceAtLeast(0.001f)
    e.vxKnock += (dx / d) * knockSpeed
    e.vyKnock += (dy / d) * knockSpeed
    if (e.hp <= 0f) {
      killsTotal++
      killsTowardUpgrade++
      score += e.kind.scoreValue
      outEvents.add(KingGuardSoundEvent.ENEMY_KILL)
    }
  }

  private fun spawnWaveEnemy() {
    val side = rng.nextInt(4)
    val margin = 0.04f
    val (sx, sy) =
      when (side) {
        0 -> rng.nextFloat() * ARENA_W to -margin // Top gate
        1 -> rng.nextFloat() * ARENA_W to ARENA_H + margin // Bottom gate
        2 -> -margin to rng.nextFloat() * ARENA_H // Left gate
        else -> ARENA_W + margin to rng.nextFloat() * ARENA_H // Right gate
      }
    val kind =
      when {
        waveNumber >= 4 && waveNumber % 4 == 0 && enemiesToSpawnInWave == 1 -> KingEnemyKind.WARLORD
        waveNumber >= 3 && rng.nextFloat() < 0.22f -> KingEnemyKind.ORC_BRUTE
        waveNumber >= 2 && rng.nextFloat() < 0.45f -> KingEnemyKind.SKELETON
        else -> KingEnemyKind.GOBLIN
      }
    val waveHpScale = 1f + (waveNumber - 1) * 0.22f
    val waveSpdScale = 1f + (waveNumber - 1) * 0.04f
    val hp = kind.baseHp * waveHpScale
    enemies.add(
      MutableEnemy(
        id = nextEnemyId++,
        kind = kind,
        x = sx,
        y = sy,
        hp = hp,
        maxHp = hp,
        speed = kind.speed * waveSpdScale,
      ),
    )
  }

  private fun triggerUpgradeDraft(outEvents: MutableList<KingGuardSoundEvent>) {
    upgradeDraftActive = true
    draftOptions = KingUpgradeType.entries.shuffled(rng).take(3)
    statusBanner = "UPGRADE READY · PICK 1 OF 3!"
    outEvents.add(KingGuardSoundEvent.UPGRADE_READY)
  }

  private fun normalizeAngle(a: Float): Float {
    var r = a
    while (r > PI.toFloat()) r -= 2f * PI.toFloat()
    while (r < -PI.toFloat()) r += 2f * PI.toFloat()
    return r
  }

  private fun buildSnapshot(): KingGuardSnapshot =
    KingGuardSnapshot(
      heroes =
        listOf(
          KingHeroSnapshot(p1Hero.isP1, p1Hero.x, p1Hero.y, p1Hero.facingRad, p1Hero.slashFlash, p1Hero.shieldAngle),
          KingHeroSnapshot(p2Hero.isP1, p2Hero.x, p2Hero.y, p2Hero.facingRad, p2Hero.slashFlash, p2Hero.shieldAngle),
        ),
      enemies = enemies.map { KingEnemySnapshot(it.id, it.kind, it.x, it.y, it.hp.coerceAtLeast(0f), it.maxHp, it.hitFlash) },
      bolts = bolts.map { KingBoltSnapshot(it.x, it.y, it.isGold) },
      slashes = slashes.map { KingSlashSnapshot(it.x, it.y, it.angleRad, it.radius, it.isP1, (it.life / 0.22f).coerceIn(0f, 1f)) },
      lightnings = lightnings.map { KingLightningSnapshot(it.x1, it.y1, it.x2, it.y2, (it.life / 0.20f).coerceIn(0f, 1f)) },
      kingHp = kingHp,
      kingMaxHp = kingMaxHp,
      kingShield = kingShield,
      kingHitFlash = kingHitFlash,
      waveNumber = waveNumber,
      targetWaves = settings.variant.targetWaves,
      killsTotal = killsTotal,
      killsTowardUpgrade = killsTowardUpgrade,
      killsNeededForUpgrade = killsNeededForUpgrade,
      upgradeLevel = upgradeLevel,
      upgradeDraftActive = upgradeDraftActive,
      draftPickerIsP1 = draftPickerIsP1,
      draftOptions = draftOptions,
      shieldCountPerHero = shieldCount,
      score = score,
      waveBannerSec = waveBannerSec,
      statusBanner = statusBanner,
      matchEnded = matchEnded,
      coOpVictory = coOpVictory,
    )
}
