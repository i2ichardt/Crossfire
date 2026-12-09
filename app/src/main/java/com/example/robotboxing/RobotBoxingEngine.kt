package com.example.robotboxing

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.RobotBoxingSettings
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class RobotBoxingEngine(initialSettings: RobotBoxingSettings = RobotBoxingSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    private const val MAX_X = 0.27f
    private const val WEAVE_SPEED = 0.52f
    private const val KO_CELEBRATION_SEC = 2.0f
  }

  private class MutableBot(
    var x: Float = 0f,
    var moveDir: Float = 0f, // -1 left, 0 idle, +1 right
    var chinHp: Float = 100f,
    var maxChinHp: Float = 100f,
    var guardMeter: Float = 1f,
    var guardHeld: Boolean = false,
    var leftTimer: Float = 0f,
    var leftDuration: Float = 0.24f,
    var leftHitChecked: Boolean = false,
    var rightTimer: Float = 0f,
    var rightDuration: Float = 0.33f,
    var rightHitChecked: Boolean = false,
    var headTilt: Float = 0f,
    var springStretch: Float = 0f,
    var headPopped: Boolean = false,
    var headPopFlight: Float = 0f,
    var recoveryTimer: Float = 0f, // open window for counter-punch after whiff
  ) {
    fun isGuardingNow(): Boolean = guardHeld && guardMeter > 0.06f && leftTimer <= 0f && rightTimer <= 0f && !headPopped
  }

  private var settings = initialSettings
  private var p1 = MutableBot()
  private var p2 = MutableBot()
  private var phase = BoxingRoundPhase.FIGHTING
  private var p1Score = 0
  private var p2Score = 0
  private var kosToWin = 2
  private var currentRound = 1
  private var roundElapsedSec = 0f
  private var koTimerSec = 0f
  private var ringShake = 0f
  private var bannerText: String? = null
  private var bannerTimer = 0f
  private var lastKoWinnerIsP1: Boolean? = null
  private var p1LandedPunches = 0
  private var p1ThrownPunches = 0
  private val sparks = ArrayList<RobotSpark>(48)

  private var cpuDecisionTimer = 0f
  private var cpuDesiredX = 0f
  private var cpuGuardTimer = 0f
  private var cpuAttackCooldown = 0.7f
  private val rng = Random(77)

  var snapshot = RobotBoxingSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: RobotBoxingSettings) {
    settings = newSettings
    kosToWin = (newSettings.targetKnockouts / 2) + 1
    p1Score = 0
    p2Score = 0
    currentRound = 1
    p1LandedPunches = 0
    p1ThrownPunches = 0
    lastKoWinnerIsP1 = null
    startRound()
  }

  fun updateLiveSettings(newSettings: RobotBoxingSettings) {
    settings = newSettings
  }

  private fun startRound() {
    val hp = settings.variant.maxChinHp
    p1 = MutableBot(chinHp = hp, maxChinHp = hp)
    p2 = MutableBot(chinHp = hp, maxChinHp = hp)
    phase = BoxingRoundPhase.FIGHTING
    roundElapsedSec = 0f
    koTimerSec = 0f
    ringShake = 0f
    bannerText = "FIGHT!"
    bannerTimer = 1.0f
    sparks.clear()
    cpuDecisionTimer = 0f
    cpuDesiredX = 0f
    cpuGuardTimer = 0f
    cpuAttackCooldown = 0.65f
    publishSnapshot()
  }

  fun setMove(isP1: Boolean, dir: Float) {
    val bot = if (isP1) p1 else p2
    bot.moveDir = dir.coerceIn(-1f, 1f)
  }

  fun setGuard(isP1: Boolean, held: Boolean) {
    val bot = if (isP1) p1 else p2
    bot.guardHeld = held
  }

  fun throwPunch(isP1: Boolean, hand: PunchHand, events: MutableList<RobotSoundEvent>) {
    if (phase != BoxingRoundPhase.FIGHTING) return
    val bot = if (isP1) p1 else p2
    if (bot.headPopped || bot.leftTimer > 0f || bot.rightTimer > 0f) return
    val speedMult = settings.variant.punchSpeedMult
    when (hand) {
      PunchHand.LEFT -> {
        bot.leftDuration = 0.24f / speedMult
        bot.leftTimer = bot.leftDuration
        bot.leftHitChecked = false
      }
      PunchHand.RIGHT -> {
        bot.rightDuration = 0.34f / speedMult
        bot.rightTimer = bot.rightDuration
        bot.rightHitChecked = false
      }
    }
    if (isP1) p1ThrownPunches++
    events.add(RobotSoundEvent.PunchWhoosh)
  }

  /**
   * Steps simulation by `dt` seconds. Returns true if match victory achieved.
   */
  fun step(dt: Float, events: MutableList<RobotSoundEvent>): Boolean {
    if (bannerTimer > 0f) {
      bannerTimer -= dt
      if (bannerTimer <= 0f) bannerText = null
    }
    ringShake = (ringShake - dt * 2.8f).coerceAtLeast(0f)

    // Update sparks
    val sit = sparks.iterator()
    while (sit.hasNext()) {
      val s = sit.next()
      val nl = s.life - dt
      if (nl <= 0f) {
        sit.remove()
      } else {
        val idx = sparks.indexOf(s)
        sparks[idx] = s.copy(x = s.x + s.vx * dt, y = s.y + s.vy * dt, life = nl)
      }
    }

    if (phase == BoxingRoundPhase.KNOCKOUT_CELEBRATION) {
      koTimerSec -= dt
      if (p1.headPopped) p1.headPopFlight = (p1.headPopFlight + dt * 2.4f).coerceAtMost(1f)
      if (p2.headPopped) p2.headPopFlight = (p2.headPopFlight + dt * 2.4f).coerceAtMost(1f)
      publishSnapshot()
      if (koTimerSec <= 0f) {
        if (p1Score >= kosToWin || p2Score >= kosToWin) {
          return true
        }
        currentRound++
        startRound()
      }
      return false
    }

    roundElapsedSec += dt

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpuAi(dt, events)
    }

    stepBot(p1, dt)
    stepBot(p2, dt)

    // Evaluate punch impacts at peak extension
    checkPunchImpact(attackerIsP1 = true, attacker = p1, defender = p2, events = events)
    if (phase == BoxingRoundPhase.FIGHTING) {
      checkPunchImpact(attackerIsP1 = false, attacker = p2, defender = p1, events = events)
    }

    publishSnapshot()
    return false
  }

  private fun stepBot(bot: MutableBot, dt: Float) {
    // Weave laterally (slower while guarding)
    val speed = if (bot.isGuardingNow()) WEAVE_SPEED * 0.45f else WEAVE_SPEED
    bot.x = (bot.x + bot.moveDir * speed * dt).coerceIn(-MAX_X, MAX_X)

    // Guard meter drain / regen
    if (bot.isGuardingNow()) {
      bot.guardMeter = (bot.guardMeter - dt * 0.30f).coerceAtLeast(0f)
    } else {
      bot.guardMeter = (bot.guardMeter + dt * 0.24f).coerceAtMost(1f)
    }

    if (bot.leftTimer > 0f) bot.leftTimer = (bot.leftTimer - dt).coerceAtLeast(0f)
    if (bot.rightTimer > 0f) bot.rightTimer = (bot.rightTimer - dt).coerceAtLeast(0f)
    if (bot.recoveryTimer > 0f) bot.recoveryTimer = (bot.recoveryTimer - dt).coerceAtLeast(0f)

    // Decay spring stretch & head tilt
    bot.headTilt *= (1f - (dt * 7.5f).coerceAtMost(0.9f))
    if (!bot.headPopped) {
      bot.springStretch = (bot.springStretch - dt * 1.4f).coerceAtLeast(0f)
    }
  }

  private fun checkPunchImpact(
    attackerIsP1: Boolean,
    attacker: MutableBot,
    defender: MutableBot,
    events: MutableList<RobotSoundEvent>,
  ) {
    // Active contact window around peak extension (prog 0.40..0.58)
    if (attacker.leftTimer > 0f && !attacker.leftHitChecked) {
      val prog = 1f - (attacker.leftTimer / attacker.leftDuration)
      if (prog in 0.40f..0.58f) {
        if (resolveStrike(attackerIsP1, attacker, defender, hand = PunchHand.LEFT, events = events)) {
          attacker.leftHitChecked = true
        }
      } else if (prog > 0.58f) {
        attacker.leftHitChecked = true
        attacker.recoveryTimer = 0.38f
      }
    }
    if (phase == BoxingRoundPhase.FIGHTING && attacker.rightTimer > 0f && !attacker.rightHitChecked) {
      val prog = 1f - (attacker.rightTimer / attacker.rightDuration)
      if (prog in 0.42f..0.60f) {
        if (resolveStrike(attackerIsP1, attacker, defender, hand = PunchHand.RIGHT, events = events)) {
          attacker.rightHitChecked = true
        }
      } else if (prog > 0.60f) {
        attacker.rightHitChecked = true
        attacker.recoveryTimer = 0.44f
      }
    }
  }

  private fun resolveStrike(
    attackerIsP1: Boolean,
    attacker: MutableBot,
    defender: MutableBot,
    hand: PunchHand,
    events: MutableList<RobotSoundEvent>,
  ): Boolean {
    // Matches visual head half-width (0.068) + glove radius (0.054) with clean contact margin
    val reachWidth = if (hand == PunchHand.LEFT) 0.125f else 0.132f
    val dx = abs(attacker.x - defender.x)
    if (dx > reachWidth) {
      return false
    }

    if (attackerIsP1) p1LandedPunches++

    val baseDmg = if (hand == PunchHand.LEFT) 11f else 18f
    val isCounter = defender.recoveryTimer > 0f
    val mult = settings.variant.damageMult * (if (isCounter) 1.55f else 1f)
    val hitY = if (attackerIsP1) 0.31f else 0.69f
    val hitX = 0.5f + (defender.x * 0.7f + attacker.x * 0.3f)

    if (defender.isGuardingNow()) {
      // Blocked! Small chip damage on power cross, zero on light jab
      val chip = if (hand == PunchHand.RIGHT) 3.5f else 1.0f
      defender.chinHp = (defender.chinHp - chip).coerceAtLeast(1f)
      defender.guardMeter = (defender.guardMeter - 0.22f).coerceAtLeast(0f)
      spawnSparks(hitX, hitY, count = 6, gold = false)
      events.add(RobotSoundEvent.BlockClang)
    } else {
      val dmg = baseDmg * mult
      defender.chinHp = (defender.chinHp - dmg).coerceAtLeast(0f)
      defender.headTilt = if (hand == PunchHand.LEFT) 0.85f else -1.0f
      defender.springStretch = (1f - defender.chinHp / defender.maxChinHp).coerceIn(0.15f, 1f)
      ringShake = if (hand == PunchHand.RIGHT || isCounter) 0.75f else 0.45f
      spawnSparks(hitX, hitY, count = if (isCounter) 14 else 9, gold = isCounter || hand == PunchHand.RIGHT)
      events.add(RobotSoundEvent.ChinHit(heavy = hand == PunchHand.RIGHT || isCounter))

      if (isCounter) {
        bannerText = "COUNTER HIT!"
        bannerTimer = 0.85f
      }

      if (defender.chinHp <= 0f) {
        defender.headPopped = true
        defender.headPopFlight = 0.05f
        defender.springStretch = 1.6f
        phase = BoxingRoundPhase.KNOCKOUT_CELEBRATION
        koTimerSec = KO_CELEBRATION_SEC
        lastKoWinnerIsP1 = attackerIsP1
        if (attackerIsP1) p1Score++ else p2Score++
        bannerText = "BLOCK KNOCKED OFF!"
        bannerTimer = KO_CELEBRATION_SEC
        ringShake = 1.0f
        spawnSparks(hitX, hitY, count = 24, gold = true)
        events.add(RobotSoundEvent.HeadPop)
      }
    }
    return true
  }

  private fun stepCpuAi(dt: Float, events: MutableList<RobotSoundEvent>) {
    cpuDecisionTimer -= dt
    cpuAttackCooldown -= dt
    if (cpuGuardTimer > 0f) {
      cpuGuardTimer -= dt
      p2.guardHeld = true
    } else {
      p2.guardHeld = false
    }

    val (reactChance, decisionInterval, attackPeriod) =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> Triple(0.22f, 0.55f, 0.95f)
        CpuDifficulty.CHALLENGER -> Triple(0.50f, 0.34f, 0.62f)
        CpuDifficulty.ACE -> Triple(0.76f, 0.22f, 0.42f)
      }

    // Reactive block/dodge if player throws punch nearby
    if ((p1.leftTimer > 0f || p1.rightTimer > 0f) && abs(p1.x - p2.x) < 0.145f && cpuGuardTimer <= 0f) {
      if (rng.nextFloat() < reactChance) {
        if (rng.nextBoolean() && p2.guardMeter > 0.25f) {
          cpuGuardTimer = 0.32f
        } else {
          cpuDesiredX = (if (p1.x >= 0f) -0.22f else 0.22f)
        }
      }
    }

    if (cpuDecisionTimer <= 0f) {
      cpuDecisionTimer = decisionInterval
      // Line up with player or weave slightly
      cpuDesiredX = (p1.x + (rng.nextFloat() - 0.5f) * 0.10f).coerceIn(-MAX_X, MAX_X)
    }

    val dx = cpuDesiredX - p2.x
    p2.moveDir =
      when {
        dx > 0.03f -> 1f
        dx < -0.03f -> -1f
        else -> 0f
      }

    if (cpuAttackCooldown <= 0f && abs(p1.x - p2.x) < 0.135f && !p2.guardHeld) {
      val hand = if (p1.recoveryTimer > 0f || rng.nextFloat() < 0.40f) PunchHand.RIGHT else PunchHand.LEFT
      throwPunch(isP1 = false, hand = hand, events = events)
      cpuAttackCooldown = attackPeriod + rng.nextFloat() * 0.32f
    }
  }

  private fun spawnSparks(x: Float, y: Float, count: Int, gold: Boolean) {
    for (i in 0 until count) {
      val ang = rng.nextFloat() * (2f * Math.PI.toFloat())
      val spd = 0.25f + rng.nextFloat() * 0.45f
      sparks.add(
        RobotSpark(
          x = x,
          y = y,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd,
          life = 0.35f,
          maxLife = 0.35f,
          isGold = gold,
        )
      )
    }
  }

  private fun punchExtension(timer: Float, duration: Float): Float {
    if (timer <= 0f || duration <= 0f) return 0f
    val prog = 1f - (timer / duration)
    return if (prog < 0.48f) (prog / 0.48f) else (1f - (prog - 0.48f) / 0.52f).coerceIn(0f, 1f)
  }

  private fun publishSnapshot() {
    snapshot =
      RobotBoxingSnapshot(
        phase = phase,
        p1Score = p1Score,
        p2Score = p2Score,
        kosToWin = kosToWin,
        currentRound = currentRound,
        roundElapsedSec = roundElapsedSec,
        p1Bot =
          BotSnapshot(
            xOffset = p1.x,
            chinHp = p1.chinHp,
            maxChinHp = p1.maxChinHp,
            guardMeter = p1.guardMeter,
            isGuarding = p1.isGuardingNow(),
            leftPunchExtend = punchExtension(p1.leftTimer, p1.leftDuration),
            rightPunchExtend = punchExtension(p1.rightTimer, p1.rightDuration),
            headTilt = p1.headTilt,
            springStretch = p1.springStretch,
            headPopped = p1.headPopped,
            headPopFlight = p1.headPopFlight,
            isVulnerable = p1.recoveryTimer > 0f,
          ),
        p2Bot =
          BotSnapshot(
            xOffset = p2.x,
            chinHp = p2.chinHp,
            maxChinHp = p2.maxChinHp,
            guardMeter = p2.guardMeter,
            isGuarding = p2.isGuardingNow(),
            leftPunchExtend = punchExtension(p2.leftTimer, p2.leftDuration),
            rightPunchExtend = punchExtension(p2.rightTimer, p2.rightDuration),
            headTilt = p2.headTilt,
            springStretch = p2.springStretch,
            headPopped = p2.headPopped,
            headPopFlight = p2.headPopFlight,
            isVulnerable = p2.recoveryTimer > 0f,
          ),
        sparks = sparks.toList(),
        ringShake = ringShake,
        bannerText = bannerText,
        lastKoWinnerIsP1 = lastKoWinnerIsP1,
        p1LandedPunches = p1LandedPunches,
        p1ThrownPunches = p1ThrownPunches,
      )
  }
}
