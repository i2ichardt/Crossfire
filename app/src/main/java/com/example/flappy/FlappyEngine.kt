package com.example.flappy

import com.example.model.FlappySettings
import com.example.model.FlappyVariant
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class FlappySoundEvent {
  FLAP,
  GATE_CLEAR,
  BIRD_CRASH,
  COOP_VICTORY,
}

/**
 * Defines which bird(s) must thread a pipe column:
 * - COMPETITIVE: Standard solid pipe in Competitive split-lane mode.
 * - BOTH_SHARED: Co-Op solid gold-trimmed pipe with one shared opening both birds fly through together.
 * - SPLIT_DUAL: Co-Op solid pipe with TWO color-coded openings (P1 Cyan & P2 Rose) threaded simultaneously.
 * - P1_ONLY: Co-Op Cyan holographic pipe — ONLY P1 must thread the gap; P2 phases safely right through!
 * - P2_ONLY: Co-Op Rose holographic pipe — ONLY P2 must thread the gap; P1 phases safely right through!
 */
enum class PipeGateType(val shortBadge: String) {
  COMPETITIVE(""),
  BOTH_SHARED("BOTH"),
  SPLIT_DUAL("SPLIT"),
  P1_ONLY("P1 ONLY"),
  P2_ONLY("P2 ONLY"),
}

data class PipeSnapshot(
  val id: Int,
  val x: Float, // normalized 0..1.35 across lane width
  val width: Float,
  val gateType: PipeGateType,
  val p1GapCenterY: Float, // valid for COMPETITIVE, BOTH_SHARED, SPLIT_DUAL, P1_ONLY
  val p1GapHalfH: Float,
  val p2GapCenterY: Float, // valid for BOTH_SHARED, SPLIT_DUAL, P2_ONLY
  val p2GapHalfH: Float,
  val p1Passed: Boolean,
  val p2Passed: Boolean,
)

data class BirdSnapshot(
  val isP1: Boolean,
  val x: Float,
  val y: Float,
  val vy: Float,
  val wingPhase: Float,
  val lives: Int,
  val score: Int,
  val alive: Boolean,
  val invulnSec: Float,
)

data class FlappySnapshot(
  val isCoop: Boolean = false,
  val p1: BirdSnapshot = BirdSnapshot(true, 0.24f, 0.45f, 0f, 0f, 3, 0, true, 0f),
  val p2: BirdSnapshot = BirdSnapshot(false, 0.24f, 0.55f, 0f, 0f, 3, 0, true, 0f),
  val p1Pipes: List<PipeSnapshot> = emptyList(),
  val p2Pipes: List<PipeSnapshot> = emptyList(), // in Co-Op, same shared list as p1Pipes
  val sharedLives: Int = 3,
  val maxLives: Int = 3,
  val coopGatesCleared: Int = 0,
  val coopTargetGates: Int = 15,
  val scrollOffset: Float = 0f,
  val bannerText: String = "TAP TO FLAP!",
  val winnerIsP1: Boolean? = null,
  val matchEndedTie: Boolean = false,
  val coopVictory: Boolean? = null,
)

private class MutableBird(val isP1: Boolean) {
  var x = 0.24f
  var y = 0.46f
  var vy = 0f
  var wingPhase = 0f
  var lives = 3
  var score = 0
  var alive = true
  var invulnSec = 0f
  var cpuCooldown = 0f

  fun toSnapshot(): BirdSnapshot = BirdSnapshot(isP1, x, y, vy, wingPhase, lives, score, alive, invulnSec)
}

private class MutablePipe(
  val id: Int,
  var x: Float,
  val width: Float,
  val gateType: PipeGateType,
  val p1GapCenterY: Float,
  val p1GapHalfH: Float,
  val p2GapCenterY: Float,
  val p2GapHalfH: Float,
) {
  var p1Passed = false
  var p2Passed = false
  var coopCounted = false

  fun toSnapshot(): PipeSnapshot =
    PipeSnapshot(id, x, width, gateType, p1GapCenterY, p1GapHalfH, p2GapCenterY, p2GapHalfH, p1Passed, p2Passed)
}

class FlappyEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val BIRD_X_P1 = 0.23f
    const val BIRD_X_P2_COMP = 0.23f
    const val BIRD_X_P2_COOP = 0.30f // Slight horizontal offset in Co-Op so both birds stay clearly visible!
    const val BIRD_RADIUS = 0.030f
    const val PIPE_WIDTH = 0.115f
    const val FLOOR_Y = 0.90f
    const val CEIL_Y = 0.05f
    const val PIPE_SPACING_COMP = 0.48f
    const val PIPE_SPACING_COOP = 0.56f
  }

  private var settings = FlappySettings()
  private var rng = Random(1L)

  private val p1 = MutableBird(isP1 = true)
  private val p2 = MutableBird(isP1 = false)
  private val p1Pipes = ArrayList<MutablePipe>(8)
  private val p2Pipes = ArrayList<MutablePipe>(8)

  private var nextPipeId = 1
  private var sharedLives = 3
  private var coopGatesCleared = 0
  private var scrollOffset = 0f
  private var bannerText = "TAP TO FLAP!"
  private var winnerIsP1: Boolean? = null
  private var matchEndedTie = false
  private var coopVictory: Boolean? = null
  private var graceSec = 1.15f
  private var pipeWaveCount = 0

  var snapshot: FlappySnapshot = FlappySnapshot()
    private set

  init {
    resetMatch(FlappySettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: FlappySettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: FlappySettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    val isCoop = settings.variant == FlappyVariant.COOP_GATES

    p1.apply {
      x = BIRD_X_P1
      y = if (isCoop) 0.42f else 0.46f
      vy = 0f
      wingPhase = 0f
      lives = settings.startingLives
      score = 0
      alive = true
      invulnSec = 0f
      cpuCooldown = 0f
    }
    p2.apply {
      x = if (isCoop) BIRD_X_P2_COOP else BIRD_X_P2_COMP
      y = if (isCoop) 0.54f else 0.46f
      vy = 0f
      wingPhase = 1.8f
      lives = settings.startingLives
      score = 0
      alive = true
      invulnSec = 0f
      cpuCooldown = 0f
    }

    p1Pipes.clear()
    p2Pipes.clear()
    nextPipeId = 1
    pipeWaveCount = 0
    sharedLives = if (isCoop) max(3, settings.startingLives) else settings.startingLives
    coopGatesCleared = 0
    scrollOffset = 0f
    graceSec = 0.85f
    winnerIsP1 = null
    matchEndedTie = false
    coopVictory = null
    bannerText =
      if (isCoop) {
        val goal = settings.coopGoal.targetGates
        if (goal > 0) "CO-OP: THREAD $goal MATCHING GATES TOGETHER!" else "CO-OP ENDLESS: MATCH EVERY GATE!"
      } else {
        "TAP TO FLAP! OUTLAST YOUR RIVAL!"
      }

    // Seed initial 3 upcoming pipe columns
    val spacing = if (isCoop) PIPE_SPACING_COOP else PIPE_SPACING_COMP
    for (i in 0..2) {
      spawnPipeColumn(startX = 1.08f + i * spacing)
    }

    snapshot = buildSnapshot()
  }

  private fun isFinished(): Boolean = winnerIsP1 != null || matchEndedTie || coopVictory != null

  fun flap(isP1: Boolean, outEvents: MutableList<FlappySoundEvent>) {
    if (isFinished()) return
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    val b = if (isP1) p1 else p2
    if (!b.alive) return
    b.vy = settings.speedTier.flapVel
    b.wingPhase = 0f
    graceSec = 0f
    outEvents.add(FlappySoundEvent.FLAP)
  }

  fun step(dt: Float, outEvents: MutableList<FlappySoundEvent>): Boolean {
    if (isFinished()) return true

    val isCoop = settings.variant == FlappyVariant.COOP_GATES
    val speed = settings.speedTier.scrollSpeed
    scrollOffset = (scrollOffset + speed * dt) % 1f
    if (graceSec > 0f) graceSec = (graceSec - dt).coerceAtLeast(0f)

    // CPU steering (Competitive rival OR Co-Op partner!)
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && p2.alive) {
      stepCpuFlap(p2, if (isCoop) p1Pipes else p2Pipes, dt, outEvents)
    }

    stepBirdPhysics(p1, dt)
    stepBirdPhysics(p2, dt)

    // Scroll pipes & spawn next column
    val spacing = if (isCoop) PIPE_SPACING_COOP else PIPE_SPACING_COMP
    for (p in p1Pipes) p.x -= speed * dt
    if (!isCoop) {
      for (p in p2Pipes) p.x -= speed * dt
    }

    p1Pipes.removeAll { it.x + it.width < -0.15f }
    if (!isCoop) p2Pipes.removeAll { it.x + it.width < -0.15f }

    val rightmostX = p1Pipes.maxOfOrNull { it.x } ?: 0f
    if (rightmostX < 1.25f) {
      spawnPipeColumn(startX = max(1.12f, rightmostX + spacing))
    }

    // Evaluate collisions & gate clears
    if (isCoop) {
      evaluateCoopStep(outEvents)
    } else {
      evaluateCompetitiveStep(outEvents)
    }

    snapshot = buildSnapshot()
    return isFinished()
  }

  private fun stepBirdPhysics(b: MutableBird, dt: Float) {
    if (!b.alive) return
    if (b.invulnSec > 0f) b.invulnSec = (b.invulnSec - dt).coerceAtLeast(0f)
    b.wingPhase += dt * (if (b.vy < 0f) 24f else 11f)

    if (graceSec > 0f) {
      // Gentle hover bob before first tap / during opening beat
      b.vy = 0f
      return
    }

    b.vy = (b.vy + settings.speedTier.gravity * dt).coerceIn(-0.90f, 1.05f)
    b.y += b.vy * dt
  }

  private fun evaluateCompetitiveStep(outEvents: MutableList<FlappySoundEvent>) {
    checkBirdLane(p1, p1Pipes, isCoop = false, outEvents = outEvents)
    checkBirdLane(p2, p2Pipes, isCoop = false, outEvents = outEvents)

    if (!p1.alive && !p2.alive) {
      when {
        p1.score > p2.score -> {
          winnerIsP1 = true
          bannerText = "PLAYER 1 WINS (${p1.score}–${p2.score})!"
        }
        p2.score > p1.score -> {
          winnerIsP1 = false
          val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"
          bannerText = "$opp WINS (${p2.score}–${p1.score})!"
        }
        else -> {
          matchEndedTie = true
          bannerText = "TIE CRASH AT ${p1.score} GATES!"
        }
      }
    } else if (!p1.alive) {
      winnerIsP1 = false
      val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"
      bannerText = "$opp OUTLASTS PLAYER 1!"
    } else if (!p2.alive) {
      winnerIsP1 = true
      bannerText = "PLAYER 1 OUTLASTS RIVAL!"
    }
  }

  private fun evaluateCoopStep(outEvents: MutableList<FlappySoundEvent>) {
    checkBirdLane(p1, p1Pipes, isCoop = true, outEvents = outEvents)
    checkBirdLane(p2, p1Pipes, isCoop = true, outEvents = outEvents)

    // Count completed Co-Op gates once every required player for that pipe has passed its trailing edge
    for (pipe in p1Pipes) {
      if (pipe.coopCounted) continue
      val passedAllRequired =
        when (pipe.gateType) {
          PipeGateType.P1_ONLY -> pipe.p1Passed
          PipeGateType.P2_ONLY -> pipe.p2Passed
          PipeGateType.BOTH_SHARED, PipeGateType.SPLIT_DUAL, PipeGateType.COMPETITIVE -> pipe.p1Passed && pipe.p2Passed
        }
      if (passedAllRequired) {
        pipe.coopCounted = true
        coopGatesCleared++
        p1.score = coopGatesCleared
        p2.score = coopGatesCleared
        outEvents.add(FlappySoundEvent.GATE_CLEAR)
        bannerText =
          when (pipe.gateType) {
            PipeGateType.BOTH_SHARED -> "SYNC CLEAR! ($coopGatesCleared)"
            PipeGateType.SPLIT_DUAL -> "DUAL SPLIT CLEAR! ($coopGatesCleared)"
            PipeGateType.P1_ONLY -> "P1 SOLO GATE CLEAR! ($coopGatesCleared)"
            PipeGateType.P2_ONLY -> "P2 SOLO GATE CLEAR! ($coopGatesCleared)"
            PipeGateType.COMPETITIVE -> "CLEAR!"
          }
      }
    }

    val goal = settings.coopGoal.targetGates
    if (sharedLives <= 0) {
      coopVictory = false
      bannerText = "TEAM DOWN AT $coopGatesCleared GATES!"
    } else if (goal > 0 && coopGatesCleared >= goal) {
      coopVictory = true
      bannerText = "TEAM VICTORY! $coopGatesCleared/$goal GATES!"
      outEvents.add(FlappySoundEvent.COOP_VICTORY)
    }
  }

  private fun checkBirdLane(
    bird: MutableBird,
    pipes: List<MutablePipe>,
    isCoop: Boolean,
    outEvents: MutableList<FlappySoundEvent>,
  ) {
    if (!bird.alive) return

    // Floor or ceiling contact
    if (bird.y + BIRD_RADIUS >= FLOOR_Y || bird.y - BIRD_RADIUS <= CEIL_Y) {
      bird.y = bird.y.coerceIn(CEIL_Y + BIRD_RADIUS + 0.02f, FLOOR_Y - BIRD_RADIUS - 0.02f)
      bird.vy = if (bird.y > 0.5f) settings.speedTier.flapVel * 0.72f else 0.14f
      applyBirdHit(bird, isCoop, outEvents)
    }

    // Pipe collisions & passing
    for (pipe in pipes) {
      val appliesToBird =
        when (pipe.gateType) {
          PipeGateType.P1_ONLY -> bird.isP1
          PipeGateType.P2_ONLY -> !bird.isP1
          PipeGateType.COMPETITIVE, PipeGateType.BOTH_SHARED, PipeGateType.SPLIT_DUAL -> true
        }
      if (!appliesToBird) continue

      val gapCenter = if (bird.isP1) pipe.p1GapCenterY else pipe.p2GapCenterY
      val gapHalf = if (bird.isP1) pipe.p1GapHalfH else pipe.p2GapHalfH
      val pipeLeft = pipe.x
      val pipeRight = pipe.x + pipe.width

      // Overlap check horizontally
      if (bird.x + BIRD_RADIUS * 0.85f > pipeLeft && bird.x - BIRD_RADIUS * 0.85f < pipeRight) {
        val inGap = (bird.y - BIRD_RADIUS * 0.78f >= gapCenter - gapHalf) &&
          (bird.y + BIRD_RADIUS * 0.78f <= gapCenter + gapHalf)
        if (!inGap) {
          // Gentle guide toward gap center on hit so player recovers smoothly when they have hearts left
          bird.y = bird.y + (gapCenter - bird.y) * 0.35f
          bird.vy = -0.22f
          applyBirdHit(bird, isCoop, outEvents)
        }
      }

      // Passing check
      val alreadyPassed = if (bird.isP1) pipe.p1Passed else pipe.p2Passed
      if (!alreadyPassed && bird.x > pipeRight) {
        if (bird.isP1) pipe.p1Passed = true else pipe.p2Passed = true
        if (!isCoop) {
          bird.score++
          outEvents.add(FlappySoundEvent.GATE_CLEAR)
        }
      }
    }
  }

  private fun applyBirdHit(bird: MutableBird, isCoop: Boolean, outEvents: MutableList<FlappySoundEvent>) {
    if (bird.invulnSec > 0f) return
    outEvents.add(FlappySoundEvent.BIRD_CRASH)
    if (isCoop) {
      sharedLives = (sharedLives - 1).coerceAtLeast(0)
      bird.invulnSec = 1.35f
      p1.lives = sharedLives
      p2.lives = sharedLives
      bannerText =
        if (sharedLives > 0) "${if (bird.isP1) "P1" else "P2"} CLIPPED A PIPE! $sharedLives ♥ LEFT"
        else "OUT OF TEAM HEARTS!"
    } else {
      bird.lives = (bird.lives - 1).coerceAtLeast(0)
      if (bird.lives <= 0) {
        bird.alive = false
      } else {
        bird.invulnSec = 1.25f
      }
    }
  }

  private fun spawnPipeColumn(startX: Float) {
    val isCoop = settings.variant == FlappyVariant.COOP_GATES
    val scale = settings.speedTier.gapScale
    pipeWaveCount++

    if (!isCoop) {
      val halfH = (0.145f * scale).coerceIn(0.115f, 0.175f)
      val center = rng.nextFloat() * (FLOOR_Y - CEIL_Y - halfH * 2f - 0.14f) + (CEIL_Y + halfH + 0.07f)
      val id = nextPipeId++
      p1Pipes.add(MutablePipe(id, startX, PIPE_WIDTH, PipeGateType.COMPETITIVE, center, halfH, center, halfH))
      p2Pipes.add(MutablePipe(id, startX, PIPE_WIDTH, PipeGateType.COMPETITIVE, center, halfH, center, halfH))
      return
    }

    // Co-Op Gate variety! Ensures players regularly experience solo gates AND simultaneous gates (both shared & split)!
    val gateType =
      when (pipeWaveCount) {
        1 -> PipeGateType.BOTH_SHARED // Friendly opener together
        2 -> PipeGateType.P1_ONLY // Teach P1 solo gate
        3 -> PipeGateType.P2_ONLY // Teach P2 solo gate
        4 -> PipeGateType.SPLIT_DUAL // Teach simultaneous split gaps!
        else -> {
          val roll = rng.nextInt(100)
          when {
            roll < 30 -> PipeGateType.BOTH_SHARED
            roll < 62 -> PipeGateType.SPLIT_DUAL
            roll < 81 -> PipeGateType.P1_ONLY
            else -> PipeGateType.P2_ONLY
          }
        }
      }

    val id = nextPipeId++
    when (gateType) {
      PipeGateType.BOTH_SHARED -> {
        val halfH = (0.165f * scale).coerceIn(0.135f, 0.195f)
        val center = rng.nextFloat() * (FLOOR_Y - CEIL_Y - halfH * 2f - 0.14f) + (CEIL_Y + halfH + 0.07f)
        p1Pipes.add(MutablePipe(id, startX, PIPE_WIDTH, gateType, center, halfH, center, halfH))
      }
      PipeGateType.P1_ONLY, PipeGateType.P2_ONLY -> {
        val halfH = (0.140f * scale).coerceIn(0.112f, 0.170f)
        val center = rng.nextFloat() * (FLOOR_Y - CEIL_Y - halfH * 2f - 0.14f) + (CEIL_Y + halfH + 0.07f)
        p1Pipes.add(MutablePipe(id, startX, PIPE_WIDTH, gateType, center, halfH, center, halfH))
      }
      PipeGateType.SPLIT_DUAL -> {
        // Two clearly separated color-coded gaps stacked vertically!
        val halfH = (0.118f * scale).coerceIn(0.100f, 0.138f)
        val upperCenter = 0.23f + rng.nextFloat() * 0.08f
        val lowerCenter = 0.65f + rng.nextFloat() * 0.08f
        val p1OnTop = rng.nextBoolean()
        val p1C = if (p1OnTop) upperCenter else lowerCenter
        val p2C = if (p1OnTop) lowerCenter else upperCenter
        p1Pipes.add(MutablePipe(id, startX, PIPE_WIDTH, gateType, p1C, halfH, p2C, halfH))
      }
      PipeGateType.COMPETITIVE -> Unit
    }
  }

  private fun stepCpuFlap(
    cpu: MutableBird,
    pipes: List<MutablePipe>,
    dt: Float,
    outEvents: MutableList<FlappySoundEvent>,
  ) {
    if (graceSec > 0f) return
    if (cpu.cpuCooldown > 0f) {
      cpu.cpuCooldown -= dt
      return
    }
    val diff = settings.cpuDifficulty
    // Find nearest upcoming pipe relevant to P2
    val nextPipe =
      pipes
        .filter { it.x + it.width > cpu.x - BIRD_RADIUS }
        .firstOrNull {
          it.gateType != PipeGateType.P1_ONLY
        }

    val targetY = nextPipe?.p2GapCenterY ?: 0.48f
    val jitter = diff.lerp(0.085f, 0.008f)
    val errorOffset = (rng.nextFloat() * 2f - 1f) * jitter
    val desiredY = (targetY + errorOffset + 0.028f).coerceIn(CEIL_Y + 0.08f, FLOOR_Y - 0.08f)

    // Flap if bird is falling below target or nearing floor
    val predictedY = cpu.y + cpu.vy * 0.08f
    if (predictedY > desiredY || cpu.y > FLOOR_Y - 0.11f) {
      cpu.vy = settings.speedTier.flapVel
      cpu.wingPhase = 0f
      cpu.cpuCooldown = diff.lerp(0.24f, 0.10f)
      // Don't spam flap audio for CPU on every tick unless desired; light quiet flap feel
    }
  }

  private fun buildSnapshot(): FlappySnapshot {
    val isCoop = settings.variant == FlappyVariant.COOP_GATES
    val p1List = p1Pipes.map { it.toSnapshot() }
    val p2List = if (isCoop) p1List else p2Pipes.map { it.toSnapshot() }
    return FlappySnapshot(
      isCoop = isCoop,
      p1 = p1.toSnapshot(),
      p2 = p2.toSnapshot(),
      p1Pipes = p1List,
      p2Pipes = p2List,
      sharedLives = sharedLives,
      maxLives = if (isCoop) max(3, settings.startingLives) else settings.startingLives,
      coopGatesCleared = coopGatesCleared,
      coopTargetGates = settings.coopGoal.targetGates,
      scrollOffset = scrollOffset,
      bannerText = bannerText,
      winnerIsP1 = winnerIsP1,
      matchEndedTie = matchEndedTie,
      coopVictory = coopVictory,
    )
  }
}
