package com.example.balloonarchery

import com.example.model.BalloonArcherySettings
import com.example.model.BalloonKind
import com.example.model.BalloonMultiplayerMode
import com.example.model.BalloonPlayerSetup
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class BalloonEvent {
  BOW_RELEASE_P1,
  BOW_RELEASE_P2,
  BALLOON_POP,
  MULTI_POP_COMBO,
  STAR_BALLOON_POP,
  TURN_HANDOFF,
  MATCH_FINISHED,
}

enum class BalloonMatchPhase {
  PLAYING_SPLIT,
  PLAYING_P1_TURN,
  HANDOFF_TO_P2,
  PLAYING_P2_TURN,
  FINISHED,
}

data class FloatingBalloon(
  val id: Int,
  val kind: BalloonKind,
  val baseX: Float,
  val x: Float,
  val y: Float,
  val vy: Float,
  val swayFreq: Float,
  val swayPhase: Float,
  val age: Float,
  val popped: Boolean = false,
)

data class FlyingArrow(
  val id: Int,
  val x: Float,
  val y: Float,
  val vx: Float,
  val vy: Float,
  val angleRad: Float,
  val power: Float,
  val maxPierce: Int,
  val hitsCount: Int = 0,
  val hitBalloonIds: Set<Int> = emptySet(),
)

data class BalloonPopBurst(
  val x: Float,
  val y: Float,
  val kind: BalloonKind,
  val age: Float,
  val maxAge: Float = 0.42f,
)

data class BalloonCallout(
  val text: String,
  val x: Float,
  val y: Float,
  val kind: BalloonKind,
  val isCombo: Boolean = false,
  val age: Float = 0f,
  val maxAge: Float = 0.95f,
)

data class BalloonCourtSnapshot(
  val playerIndex: Int,
  val score: Int = 0,
  val poppedCount: Int = 0,
  val escapedCount: Int = 0,
  val arrowsFired: Int = 0,
  val bestMultiPop: Int = 0,
  val bowAngleRad: Float = -0.22f,
  val drawPower: Float = 0f,
  val isDrawing: Boolean = false,
  val reloadCooldown: Float = 0f,
  val windVelocity: Float = 0f,
  val balloons: List<FloatingBalloon> = emptyList(),
  val arrows: List<FlyingArrow> = emptyList(),
  val bursts: List<BalloonPopBurst> = emptyList(),
  val callouts: List<BalloonCallout> = emptyList(),
)

data class BalloonArcherySnapshot(
  val phase: BalloonMatchPhase = BalloonMatchPhase.PLAYING_SPLIT,
  val timeRemainingSec: Float = 60f,
  val totalDurationSec: Float = 60f,
  val p1: BalloonCourtSnapshot = BalloonCourtSnapshot(playerIndex = 1),
  val p2: BalloonCourtSnapshot = BalloonCourtSnapshot(playerIndex = 2),
  val winnerPlayer: Int? = null,
  val lastPopPoints: Int = 0,
  val lastPopCombo: Int = 1,
)

/**
 * Pure Kotlin real-time archery & floating-balloon physics engine supporting:
 * - Split-Screen 2P simultaneous play (1P vs CPU or 2P Local)
 * - Turn-Based full-screen play (P1 completes full round, passes to P2/CPU on identical balloon waves)
 * - Solo Highscore Chase
 *
 * Normalized court coordinates: x in [0..1] (bow on left at x=0.09, y=0.54),
 * y in [0..1] (0=top, 1=bottom). Balloons spawn at y=1.08 and float upward out of the screen (y < -0.10).
 */
class BalloonArcheryEngine(
  private val onEvent: (BalloonEvent, Int, Int) -> Unit = { _, _, _ -> },
) {
  companion object {
    const val BOW_X = 0.09f
    const val BOW_Y = 0.54f
    const val MIN_ANGLE = -0.96f // ~-55 deg upward
    const val MAX_ANGLE = 0.72f  // ~+41 deg downward
    private const val ARROW_GRAVITY = 0.44f
    private const val ARROW_SPEED_MIN = 0.92f
    private const val ARROW_SPEED_MAX = 1.68f
    private const val RELOAD_TIME = 0.17f
  }

  private var cfg = BalloonArcherySettings()
  private var matchSeed = 1337L
  private var phase = BalloonMatchPhase.PLAYING_SPLIT
  private var timeRemaining = 60f
  private var totalDuration = 60f
  private var lastPopPoints = 0
  private var lastPopCombo = 1

  private class MutableCourt(val playerIndex: Int) {
    var score = 0
    var poppedCount = 0
    var escapedCount = 0
    var arrowsFired = 0
    var bestMultiPop = 0
    var bowAngleRad = -0.22f
    var drawPower = 0f
    var isDrawing = false
    var reloadCooldown = 0f
    var elapsed = 0f
    var spawnTimer = 0.15f
    var flurryTimer = 11.5f
    var windVelocity = 0f
    var nextBalloonId = 1
    var nextArrowId = 1
    var rng = Random(1L)

    // CPU state
    var cpuThinkTimer = 0.35f
    var cpuTargetAngle = -0.2f
    var cpuDesiredPower = 0.75f

    val balloons = mutableListOf<FloatingBalloon>()
    val arrows = mutableListOf<FlyingArrow>()
    val bursts = mutableListOf<BalloonPopBurst>()
    val callouts = mutableListOf<BalloonCallout>()

    fun reset(seed: Long) {
      score = 0
      poppedCount = 0
      escapedCount = 0
      arrowsFired = 0
      bestMultiPop = 0
      bowAngleRad = -0.22f
      drawPower = 0f
      isDrawing = false
      reloadCooldown = 0f
      elapsed = 0f
      spawnTimer = 0.10f
      flurryTimer = 11.0f
      windVelocity = 0f
      nextBalloonId = 1
      nextArrowId = 1
      rng = Random(seed)
      cpuThinkTimer = 0.30f
      cpuTargetAngle = -0.20f
      cpuDesiredPower = 0.78f
      balloons.clear()
      arrows.clear()
      bursts.clear()
      callouts.clear()
      // Seed 4 staggered opening balloons immediately so action starts frame 1
      repeat(4) { idx ->
        spawnBalloon(initialY = 0.72f + idx * 0.12f)
      }
    }

    fun spawnBalloon(initialY: Float = 1.09f) {
      val kind = pickKind()
      val baseX = 0.27f + rng.nextFloat() * 0.66f
      val speed = kind.speedMin + rng.nextFloat() * (kind.speedMax - kind.speedMin)
      val swayFreq = 1.4f + rng.nextFloat() * 1.9f
      val swayPhase = rng.nextFloat() * (2f * PI.toFloat())
      balloons.add(
        FloatingBalloon(
          id = nextBalloonId++,
          kind = kind,
          baseX = baseX,
          x = baseX,
          y = initialY,
          vy = speed,
          swayFreq = swayFreq,
          swayPhase = swayPhase,
          age = 0f,
        )
      )
    }

    private fun pickKind(): BalloonKind {
      val totalWeight = BalloonKind.entries.sumOf { it.spawnWeight }
      var roll = rng.nextInt(totalWeight)
      for (k in BalloonKind.entries) {
        roll -= k.spawnWeight
        if (roll < 0) return k
      }
      return BalloonKind.RED
    }

    fun toSnapshot(): BalloonCourtSnapshot =
      BalloonCourtSnapshot(
        playerIndex = playerIndex,
        score = score,
        poppedCount = poppedCount,
        escapedCount = escapedCount,
        arrowsFired = arrowsFired,
        bestMultiPop = bestMultiPop,
        bowAngleRad = bowAngleRad,
        drawPower = drawPower,
        isDrawing = isDrawing,
        reloadCooldown = reloadCooldown,
        windVelocity = windVelocity,
        balloons = balloons.toList(),
        arrows = arrows.toList(),
        bursts = bursts.toList(),
        callouts = callouts.toList(),
      )
  }

  private val court1 = MutableCourt(1)
  private val court2 = MutableCourt(2)

  var snapshot: BalloonArcherySnapshot = buildSnapshot()
    private set

  fun startMatch(settings: BalloonArcherySettings, seed: Long = System.nanoTime()) {
    cfg = settings
    matchSeed = seed
    totalDuration = settings.roundDuration.seconds.toFloat()
    timeRemaining = totalDuration
    lastPopPoints = 0
    lastPopCombo = 1
    court1.reset(matchSeed)
    court2.reset(matchSeed)

    phase =
      when {
        settings.playerSetup == BalloonPlayerSetup.SOLO_HIGHSCORE -> BalloonMatchPhase.PLAYING_P1_TURN
        settings.multiplayerMode == BalloonMultiplayerMode.SPLIT_SCREEN -> BalloonMatchPhase.PLAYING_SPLIT
        else -> BalloonMatchPhase.PLAYING_P1_TURN
      }
    snapshot = buildSnapshot()
  }

  /** Called in Turn-Based mode when P2 (or CPU) starts their turn after P1 finishes. */
  fun startSecondPlayerTurn() {
    if (phase != BalloonMatchPhase.HANDOFF_TO_P2) return
    timeRemaining = totalDuration
    court2.reset(matchSeed)
    phase = BalloonMatchPhase.PLAYING_P2_TURN
    snapshot = buildSnapshot()
  }

  /** Fast-forwards CPU's turn in 1P vs CPU Turn-Based mode if the player taps "Skip CPU Turn". */
  fun fastForwardCpuTurn() {
    if (phase != BalloonMatchPhase.PLAYING_P2_TURN && phase != BalloonMatchPhase.HANDOFF_TO_P2) return
    if (cfg.playerSetup != BalloonPlayerSetup.ONE_PLAYER_CPU) return
    if (phase == BalloonMatchPhase.HANDOFF_TO_P2) {
      startSecondPlayerTurn()
    }
    var safety = 0
    while (phase == BalloonMatchPhase.PLAYING_P2_TURN && safety < 5000) {
      stepInternal(0.05f, emitAudio = false)
      safety++
    }
    snapshot = buildSnapshot()
  }

  /** Updates bow aim angle & pull tension while player drags on their archery lane. */
  fun updateBowAim(playerIndex: Int, angleRad: Float, drawPower: Float, drawing: Boolean) {
    val court = activeHumanCourt(playerIndex) ?: return
    court.bowAngleRad = angleRad.coerceIn(MIN_ANGLE, MAX_ANGLE)
    court.drawPower = drawPower.coerceIn(0f, 1f)
    court.isDrawing = drawing
    snapshot = buildSnapshot()
  }

  /** Releases an arrow from the player's bow with current angle & tension. */
  fun releaseArrow(playerIndex: Int, angleRad: Float, power: Float) {
    val court = activeHumanCourt(playerIndex) ?: return
    court.bowAngleRad = angleRad.coerceIn(MIN_ANGLE, MAX_ANGLE)
    court.isDrawing = false
    court.drawPower = 0f
    fireArrowFromCourt(court, court.bowAngleRad, power.coerceIn(0.32f, 1f), emitAudio = true)
    snapshot = buildSnapshot()
  }

  private fun activeHumanCourt(playerIndex: Int): MutableCourt? =
    when (phase) {
      BalloonMatchPhase.PLAYING_SPLIT -> {
        if (playerIndex == 1) court1
        else if (playerIndex == 2 && cfg.playerSetup == BalloonPlayerSetup.TWO_PLAYER_LOCAL) court2
        else null
      }
      BalloonMatchPhase.PLAYING_P1_TURN -> if (playerIndex == 1) court1 else null
      BalloonMatchPhase.PLAYING_P2_TURN ->
        if (playerIndex == 2 && cfg.playerSetup == BalloonPlayerSetup.TWO_PLAYER_LOCAL) court2 else null
      else -> null
    }

  fun step(dtRaw: Float) {
    if (phase == BalloonMatchPhase.HANDOFF_TO_P2 || phase == BalloonMatchPhase.FINISHED) return
    val dt = dtRaw.coerceIn(0.001f, 0.05f)
    stepInternal(dt, emitAudio = true)
    snapshot = buildSnapshot()
  }

  private fun stepInternal(dt: Float, emitAudio: Boolean) {
    timeRemaining = max(0f, timeRemaining - dt)

    when (phase) {
      BalloonMatchPhase.PLAYING_SPLIT -> {
        stepCourt(court1, dt, isCpu = false, emitAudio = emitAudio)
        stepCourt(court2, dt, isCpu = cfg.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU, emitAudio = emitAudio)
        if (timeRemaining <= 0f) {
          phase = BalloonMatchPhase.FINISHED
          onEvent(BalloonEvent.MATCH_FINISHED, 0, 1)
        }
      }
      BalloonMatchPhase.PLAYING_P1_TURN -> {
        stepCourt(court1, dt, isCpu = false, emitAudio = emitAudio)
        if (timeRemaining <= 0f) {
          if (cfg.playerSetup == BalloonPlayerSetup.SOLO_HIGHSCORE) {
            phase = BalloonMatchPhase.FINISHED
            onEvent(BalloonEvent.MATCH_FINISHED, 0, 1)
          } else {
            phase = BalloonMatchPhase.HANDOFF_TO_P2
            onEvent(BalloonEvent.TURN_HANDOFF, court1.score, 1)
          }
        }
      }
      BalloonMatchPhase.PLAYING_P2_TURN -> {
        stepCourt(court2, dt, isCpu = cfg.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU, emitAudio = emitAudio)
        if (timeRemaining <= 0f) {
          phase = BalloonMatchPhase.FINISHED
          onEvent(BalloonEvent.MATCH_FINISHED, 0, 1)
        }
      }
      else -> Unit
    }
  }

  private fun stepCourt(court: MutableCourt, dt: Float, isCpu: Boolean, emitAudio: Boolean) {
    court.elapsed += dt
    if (court.reloadCooldown > 0f) {
      court.reloadCooldown = max(0f, court.reloadCooldown - dt)
    }

    // Gentle optional wind oscillation
    court.windVelocity =
      if (cfg.windEnabled) sin(court.elapsed * 0.65f) * 0.055f else 0f

    // Spawn balloons steadily, getting livelier as the clock ticks down
    court.spawnTimer -= dt
    val progress = (court.elapsed / max(1f, totalDuration)).coerceIn(0f, 1f)
    if (court.spawnTimer <= 0f && court.balloons.size < 14) {
      court.spawnBalloon()
      val baseInterval = 0.88f - progress * 0.30f
      court.spawnTimer = baseInterval * (0.78f + court.rng.nextFloat() * 0.44f)
    }

    // Periodic bonus balloon flurry every ~12 seconds
    court.flurryTimer -= dt
    if (court.flurryTimer <= 0f) {
      repeat(3) { idx ->
        if (court.balloons.size < 16) {
          court.spawnBalloon(initialY = 1.07f + idx * 0.06f)
        }
      }
      court.flurryTimer = 11.5f
    }

    // Update balloons floating up & out of screen
    val bIter = court.balloons.listIterator()
    while (bIter.hasNext()) {
      val b = bIter.next()
      val newAge = b.age + dt
      val newY = b.y - b.vy * dt
      val sway = sin(newAge * b.swayFreq + b.swayPhase) * b.kind.swayAmp
      val newX = (b.baseX + sway + court.windVelocity * newAge).coerceIn(0.22f, 0.96f)
      if (newY < -0.11f) {
        court.escapedCount++
        bIter.remove()
      } else {
        bIter.set(b.copy(x = newX, y = newY, age = newAge))
      }
    }

    // CPU archer logic
    if (isCpu) {
      stepCpuArcher(court, dt, emitAudio)
    }

    // Update flying arrows & check collisions with floating balloons
    val aIter = court.arrows.listIterator()
    while (aIter.hasNext()) {
      var arrow = aIter.next()
      val nextVx = arrow.vx + court.windVelocity * 0.35f * dt
      val nextVy = arrow.vy + ARROW_GRAVITY * dt
      val nextX = arrow.x + nextVx * dt
      val nextY = arrow.y + nextVy * dt
      val nextAngle = atan2(nextVy, nextVx)

      // Tip of arrow collision check against all live balloons
      var hits = arrow.hitsCount
      val hitIds = arrow.hitBalloonIds.toMutableSet()
      val poppedIter = court.balloons.listIterator()
      while (poppedIter.hasNext() && hits < arrow.maxPierce) {
        val b = poppedIter.next()
        if (b.id in hitIds) continue
        // Elliptical balloon body check (balloons are slightly taller ovals)
        val dx = (nextX - b.x) / (b.kind.radiusNorm * 1.15f)
        val dy = (nextY - b.y) / (b.kind.radiusNorm * 1.32f)
        if (dx * dx + dy * dy <= 1.0f) {
          hits++
          hitIds.add(b.id)
          poppedIter.remove()
          onBalloonPopped(court, b, hits, emitAudio)
        }
      }

      if (hits >= arrow.maxPierce || nextX > 1.12f || nextX < -0.05f || nextY > 1.18f || nextY < -0.22f) {
        aIter.remove()
      } else {
        arrow = arrow.copy(x = nextX, y = nextY, vx = nextVx, vy = nextVy, angleRad = nextAngle, hitsCount = hits, hitBalloonIds = hitIds)
        aIter.set(arrow)
      }
    }

    // Age bursts & floating score callouts
    val burstIter = court.bursts.listIterator()
    while (burstIter.hasNext()) {
      val b = burstIter.next()
      val na = b.age + dt
      if (na >= b.maxAge) burstIter.remove() else burstIter.set(b.copy(age = na))
    }
    val callIter = court.callouts.listIterator()
    while (callIter.hasNext()) {
      val c = callIter.next()
      val na = c.age + dt
      if (na >= c.maxAge) callIter.remove() else callIter.set(c.copy(age = na, y = c.y - 0.12f * dt))
    }
  }

  private fun onBalloonPopped(court: MutableCourt, b: FloatingBalloon, arrowHitCombo: Int, emitAudio: Boolean) {
    val comboBonus =
      when {
        arrowHitCombo >= 3 -> 60
        arrowHitCombo == 2 -> 25
        else -> 0
      }
    val totalPts = b.kind.points + comboBonus
    court.score += totalPts
    court.poppedCount++
    if (arrowHitCombo > court.bestMultiPop) court.bestMultiPop = arrowHitCombo
    lastPopPoints = b.kind.points
    lastPopCombo = arrowHitCombo

    court.bursts.add(BalloonPopBurst(x = b.x, y = b.y, kind = b.kind, age = 0f))
    val label =
      when {
        arrowHitCombo >= 3 -> "+${b.kind.points} · 3× SKEWER +60!"
        arrowHitCombo == 2 -> "+${b.kind.points} · 2× POP +25!"
        b.kind == BalloonKind.RAINBOW -> "+350 STAR!"
        b.kind == BalloonKind.GOLD -> "+200 GOLD!"
        else -> "+${b.kind.points}"
      }
    court.callouts.add(BalloonCallout(text = label, x = b.x, y = b.y - 0.03f, kind = b.kind, isCombo = arrowHitCombo >= 2 || b.kind.points >= 200))

    if (emitAudio) {
      val ev =
        when {
          b.kind == BalloonKind.RAINBOW -> BalloonEvent.STAR_BALLOON_POP
          arrowHitCombo >= 2 -> BalloonEvent.MULTI_POP_COMBO
          else -> BalloonEvent.BALLOON_POP
        }
      onEvent(ev, b.kind.points, arrowHitCombo)
    }
  }

  private fun fireArrowFromCourt(court: MutableCourt, angleRad: Float, power: Float, emitAudio: Boolean) {
    if (court.reloadCooldown > 0f) return
    val speed = ARROW_SPEED_MIN + (ARROW_SPEED_MAX - ARROW_SPEED_MIN) * power
    val vx = cos(angleRad) * speed
    val vy = sin(angleRad) * speed
    val maxPierce = if (power >= 0.72f) 3 else 2
    val spawnX = BOW_X + cos(angleRad) * 0.055f
    val spawnY = BOW_Y + sin(angleRad) * 0.055f
    court.arrows.add(
      FlyingArrow(
        id = court.nextArrowId++,
        x = spawnX,
        y = spawnY,
        vx = vx,
        vy = vy,
        angleRad = angleRad,
        power = power,
        maxPierce = maxPierce,
      )
    )
    court.arrowsFired++
    court.reloadCooldown = RELOAD_TIME
    if (emitAudio) {
      val ev = if (court.playerIndex == 1) BalloonEvent.BOW_RELEASE_P1 else BalloonEvent.BOW_RELEASE_P2
      onEvent(ev, (power * 100).toInt(), 1)
    }
  }

  private fun stepCpuArcher(court: MutableCourt, dt: Float, emitAudio: Boolean) {
    val diff = cfg.cpuDifficulty
    val shotInterval = diff.lerp(1.45f, 0.42f)
    val aimJitter = diff.lerp(0.18f, 0.022f)
    val skill = diff.skill

    // Smoothly rotate bow toward target angle
    val angleDiff = court.cpuTargetAngle - court.bowAngleRad
    court.bowAngleRad += angleDiff * min(1f, dt * 8f)

    court.cpuThinkTimer -= dt
    if (court.cpuThinkTimer <= 0.25f && court.balloons.isNotEmpty()) {
      court.isDrawing = true
      court.drawPower = min(court.cpuDesiredPower, court.drawPower + dt * 2.8f)
    }

    if (court.cpuThinkTimer <= 0f) {
      // Pick the most appealing live balloon on screen
      val candidates = court.balloons.filter { it.y in 0.14f..0.96f && it.x > 0.24f }
      val target =
        candidates.maxByOrNull { b ->
          val valueWeight = b.kind.points.toFloat() * (0.4f + skill * 0.9f)
          val proximityBonus = (1f - abs(b.y - 0.48f)) * 90f
          valueWeight + proximityBonus
        }

      if (target != null) {
        val power = (0.68f + skill * 0.28f).coerceIn(0.6f, 0.98f)
        val speed = ARROW_SPEED_MIN + (ARROW_SPEED_MAX - ARROW_SPEED_MIN) * power
        val dx = target.x - BOW_X
        val approxTime = dx / max(0.35f, speed * 0.88f)
        val predictedY = target.y - target.vy * approxTime
        val gravityComp = 0.5f * ARROW_GRAVITY * approxTime * approxTime
        val aimY = predictedY - gravityComp
        val rawAngle = atan2(aimY - BOW_Y, dx)
        val jitter = (court.rng.nextFloat() * 2f - 1f) * aimJitter
        court.cpuTargetAngle = (rawAngle + jitter).coerceIn(MIN_ANGLE, MAX_ANGLE)
        court.bowAngleRad = court.cpuTargetAngle
        court.cpuDesiredPower = power
        court.isDrawing = false
        court.drawPower = 0f
        fireArrowFromCourt(court, court.bowAngleRad, power, emitAudio)
      }
      court.cpuThinkTimer = shotInterval * (0.78f + court.rng.nextFloat() * 0.45f)
    }
  }

  private fun buildSnapshot(): BalloonArcherySnapshot {
    val winner =
      if (phase == BalloonMatchPhase.FINISHED) {
        when {
          cfg.playerSetup == BalloonPlayerSetup.SOLO_HIGHSCORE -> 1
          court1.score > court2.score -> 1
          court2.score > court1.score -> 2
          else -> null
        }
      } else {
        null
      }
    return BalloonArcherySnapshot(
      phase = phase,
      timeRemainingSec = timeRemaining,
      totalDurationSec = totalDuration,
      p1 = court1.toSnapshot(),
      p2 = court2.toSnapshot(),
      winnerPlayer = winner,
      lastPopPoints = lastPopPoints,
      lastPopCombo = lastPopCombo,
    )
  }
}
