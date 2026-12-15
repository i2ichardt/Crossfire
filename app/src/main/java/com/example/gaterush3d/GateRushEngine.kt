package com.example.gaterush3d

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.GateRushCourseLength
import com.example.model.GateRushSettings
import com.example.model.GateRushVariant
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class GateOperation {
  ADD,
  SUBTRACT,
  MULTIPLY,
  DIVIDE,
  STICK_ADD,
  STICK_MULT,
}

enum class GateSide {
  LEFT,
  RIGHT,
}

enum class RunnerPhase {
  RUNNING,
  BOSS_FIGHT,
  BOSS_CLEARED,
  FINAL_CLASH,
  ELIMINATED,
}

enum class GateRushSoundEvent {
  GATE_GOOD,
  GATE_BAD,
  GATE_STICK_UPGRADE,
  SPIKE_HIT,
  BOSS_HIT,
  BOSS_SLAM,
  BOSS_DEFEATED,
  CLASH_HIT,
  PLAYER_ELIMINATED,
}

data class GateOption(
  val side: GateSide,
  val op: GateOperation,
  val value: Int,
  val label: String,
  val isPositive: Boolean,
  val isStickUpgrade: Boolean,
) {
  fun applyUnits(current: Int): Int {
    return when (op) {
      GateOperation.ADD -> current + value
      GateOperation.SUBTRACT -> (current - value).coerceAtLeast(0)
      GateOperation.MULTIPLY -> (current * value).coerceAtMost(999)
      GateOperation.DIVIDE -> if (current <= 0) 0 else max(1, current / value)
      GateOperation.STICK_ADD,
      GateOperation.STICK_MULT -> current
    }
  }

  fun applyStick(current: Int): Int {
    return when (op) {
      GateOperation.STICK_ADD -> (current + value).coerceAtMost(24)
      GateOperation.STICK_MULT -> (current * value).coerceAtMost(24)
      else -> current
    }
  }
}

data class GateRow(
  val index: Int,
  val z: Float,
  val left: GateOption,
  val right: GateOption,
)

data class SpikeBarrier(
  val id: Int,
  val z: Float,
  val xCenter: Float,
  val halfWidth: Float,
)

data class BurstParticle3D(
  val x: Float,
  val y: Float,
  val z: Float,
  val isGood: Boolean,
  val alpha: Float,
)

data class RunnerTrackSnapshot(
  val isP1: Boolean,
  val x: Float,
  val z: Float,
  val bossZ: Float,
  val progressFraction: Float,
  val units: Int,
  val stickLevel: Int,
  val stickWeaponName: String,
  val phase: RunnerPhase,
  val bossHp: Float,
  val bossMaxHp: Float,
  val bossWindup: Float,
  val bossFlashAlpha: Float,
  val hitFlashAlpha: Float,
  val gateFlashLabel: String,
  val gateFlashPositive: Boolean,
  val gateFlashAlpha: Float,
  val nextRowIndex: Int,
  val upcomingRows: List<GateRow>,
  val upcomingSpikes: List<SpikeBarrier>,
  val particles: List<BurstParticle3D>,
)

data class GateRushSnapshot(
  val variant: GateRushVariant = GateRushVariant.STICK_AND_SQUAD,
  val courseLength: GateRushCourseLength = GateRushCourseLength.STANDARD,
  val elapsedSec: Float = 0f,
  val p1: RunnerTrackSnapshot = emptyRunner(true),
  val p2: RunnerTrackSnapshot = emptyRunner(false),
  val bannerMessage: String = "STEER THROUGH GREEN & GOLD GATES!",
  val winnerIsP1: Boolean? = null,
) {
  companion object {
    private fun emptyRunner(isP1: Boolean): RunnerTrackSnapshot {
      return RunnerTrackSnapshot(
        isP1 = isP1,
        x = 0f,
        z = 0f,
        bossZ = 100f,
        progressFraction = 0f,
        units = 3,
        stickLevel = 1,
        stickWeaponName = "Oak Stick",
        phase = RunnerPhase.RUNNING,
        bossHp = 420f,
        bossMaxHp = 420f,
        bossWindup = 0f,
        bossFlashAlpha = 0f,
        hitFlashAlpha = 0f,
        gateFlashLabel = "",
        gateFlashPositive = true,
        gateFlashAlpha = 0f,
        nextRowIndex = 0,
        upcomingRows = emptyList(),
        upcomingSpikes = emptyList(),
        particles = emptyList(),
      )
    }
  }
}

private data class ParticleMut(
  var x: Float,
  var y: Float,
  var z: Float,
  var vx: Float,
  var vy: Float,
  var vz: Float,
  var isGood: Boolean,
  var life: Float,
  var maxLife: Float,
)

private class RunnerState(val isP1: Boolean) {
  var x: Float = 0f
  var z: Float = 0f
  var units: Int = 3
  var stickLevel: Int = 1
  var phase: RunnerPhase = RunnerPhase.RUNNING
  var bossHp: Float = 420f
  var bossMaxHp: Float = 420f
  var bossSlamTimer: Float = 0f
  var bossAttackTimer: Float = 0f
  var bossFlashTimer: Float = 0f
  var hitFlashTimer: Float = 0f
  var gateFlashLabel: String = ""
  var gateFlashPositive: Boolean = true
  var gateFlashTimer: Float = 0f
  var nextRowIndex: Int = 0
  val hitSpikeIds = HashSet<Int>()

  var moveAxis: Float = 0f
  var directTargetX: Float? = null

  // CPU planner
  var cpuChoiceRow: Int = -1
  var cpuChosenTargetX: Float = 0f

  val particles = ArrayList<ParticleMut>(24)
}

class GateRushEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val BRIDGE_HALF_WIDTH = 0.92f
    const val ROW_SPACING = 8.4f
    const val FIRST_ROW_Z = 10.5f
    const val BOSS_OFFSET_AFTER_LAST_ROW = 9.5f
    const val RUN_SPEED = 7.4f
    const val LATERAL_SPEED = 2.85f
    const val BOSS_SLAM_INTERVAL = 1.05f
    const val CLASH_TICK_INTERVAL = 0.14f

    fun stickNameFor(level: Int): String {
      return when {
        level <= 1 -> "Oak Stick"
        level <= 3 -> "Iron Club"
        level <= 6 -> "Steel Halberd"
        level <= 11 -> "Plasma Glaive"
        else -> "Titan Blade"
      }
    }
  }

  private var settings = GateRushSettings()
  private var rng = Random(1337L)

  private var gateRows: List<GateRow> = emptyList()
  private var spikeBarriers: List<SpikeBarrier> = emptyList()
  private var bossZ: Float = 100f

  private var p1 = RunnerState(true)
  private var p2 = RunnerState(false)

  private var elapsedSec: Float = 0f
  private var clashTickTimer: Float = 0f
  private var bannerMessage: String = "STEER THROUGH GREEN & GOLD GATES!"
  private var winnerIsP1: Boolean? = null

  var snapshot: GateRushSnapshot = GateRushSnapshot()
    private set

  fun resetMatch(newSettings: GateRushSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    elapsedSec = 0f
    clashTickTimer = 0f
    winnerIsP1 = null
    bannerMessage = "STEER THROUGH GREEN & GOLD GATES!"

    buildCourse(newSettings.courseLength, newSettings.variant)

    p1 = RunnerState(true).apply {
      units = 3
      stickLevel = 1
      bossMaxHp = newSettings.courseLength.bossMaxHp
      bossHp = bossMaxHp
    }
    p2 = RunnerState(false).apply {
      units = 3
      stickLevel = 1
      bossMaxHp = newSettings.courseLength.bossMaxHp
      bossHp = bossMaxHp
    }
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: GateRushSettings) {
    settings = newSettings
  }

  fun setPlayerMoveInput(isP1: Boolean, moveAxis: Float) {
    val target = if (isP1) p1 else p2
    target.moveAxis = moveAxis.coerceIn(-1f, 1f)
  }

  fun setPlayerDirectTargetX(isP1: Boolean, targetX: Float?) {
    val target = if (isP1) p1 else p2
    target.directTargetX = targetX?.coerceIn(-BRIDGE_HALF_WIDTH, BRIDGE_HALF_WIDTH)
  }

  private fun buildCourse(courseLength: GateRushCourseLength, variant: GateRushVariant) {
    val rows = ArrayList<GateRow>(courseLength.rowCount)
    val spikes = ArrayList<SpikeBarrier>(courseLength.rowCount)
    val count = courseLength.rowCount

    for (i in 0 until count) {
      val z = FIRST_ROW_Z + i * ROW_SPACING
      val goodOnLeft = rng.nextBoolean()
      val isStickRow = variant == GateRushVariant.STICK_AND_SQUAD && (i == 2 || i == 6 || i == 10 || i == 14 || (i > 1 && rng.nextFloat() < 0.24f))

      val goodOption: GateOption
      val badOrLesserOption: GateOption

      if (isStickRow) {
        val stickMult = i >= 6 && rng.nextFloat() < 0.35f
        goodOption =
          if (stickMult) {
            GateOption(
              side = if (goodOnLeft) GateSide.LEFT else GateSide.RIGHT,
              op = GateOperation.STICK_MULT,
              value = 2,
              label = "STICK ×2",
              isPositive = true,
              isStickUpgrade = true,
            )
          } else {
            val addVal = if (i < 5) 1 else 2
            GateOption(
              side = if (goodOnLeft) GateSide.LEFT else GateSide.RIGHT,
              op = GateOperation.STICK_ADD,
              value = addVal,
              label = "STICK +$addVal",
              isPositive = true,
              isStickUpgrade = true,
            )
          }

        // Pair Stick upgrade either with squad add or mild trap
        badOrLesserOption =
          if (rng.nextFloat() < 0.45f) {
            val addUnits = 4 + (i / 3) * 2
            GateOption(
              side = if (goodOnLeft) GateSide.RIGHT else GateSide.LEFT,
              op = GateOperation.ADD,
              value = addUnits,
              label = "+$addUnits",
              isPositive = true,
              isStickUpgrade = false,
            )
          } else {
            val subVal = 2 + (i / 3) * 2
            GateOption(
              side = if (goodOnLeft) GateSide.RIGHT else GateSide.LEFT,
              op = GateOperation.SUBTRACT,
              value = subVal,
              label = "-$subVal",
              isPositive = false,
              isStickUpgrade = false,
            )
          }
      } else {
        // Crowd gate row
        val useMult = i == 0 || (rng.nextFloat() < 0.46f)
        goodOption =
          if (useMult) {
            val mult = if (i >= 5 && rng.nextFloat() < 0.28f) 3 else 2
            GateOption(
              side = if (goodOnLeft) GateSide.LEFT else GateSide.RIGHT,
              op = GateOperation.MULTIPLY,
              value = mult,
              label = "×$mult",
              isPositive = true,
              isStickUpgrade = false,
            )
          } else {
            val addVal = 4 + (i * 1.4f).roundToInt()
            GateOption(
              side = if (goodOnLeft) GateSide.LEFT else GateSide.RIGHT,
              op = GateOperation.ADD,
              value = addVal,
              label = "+$addVal",
              isPositive = true,
              isStickUpgrade = false,
            )
          }

        val badRoll = rng.nextFloat()
        badOrLesserOption =
          when {
            badRoll < 0.44f -> {
              val div = if (i >= 8 && rng.nextFloat() < 0.25f) 3 else 2
              GateOption(
                side = if (goodOnLeft) GateSide.RIGHT else GateSide.LEFT,
                op = GateOperation.DIVIDE,
                value = div,
                label = "÷$div",
                isPositive = false,
                isStickUpgrade = false,
              )
            }
            badRoll < 0.84f -> {
              val subVal = max(2, 3 + i + rng.nextInt(4))
              GateOption(
                side = if (goodOnLeft) GateSide.RIGHT else GateSide.LEFT,
                op = GateOperation.SUBTRACT,
                value = subVal,
                label = "-$subVal",
                isPositive = false,
                isStickUpgrade = false,
              )
            }
            else -> {
              val smallAdd = 2 + i / 2
              GateOption(
                side = if (goodOnLeft) GateSide.RIGHT else GateSide.LEFT,
                op = GateOperation.ADD,
                value = smallAdd,
                label = "+$smallAdd",
                isPositive = true,
                isStickUpgrade = false,
              )
            }
          }
      }

      val left = if (goodOnLeft) goodOption else badOrLesserOption
      val right = if (goodOnLeft) badOrLesserOption else goodOption
      rows.add(GateRow(index = i, z = z, left = left, right = right))

      // Add an intermediate spike obstacle between selected rows
      if (i > 0 && i < count - 1 && (i % 2 == 1 || rng.nextFloat() < 0.45f)) {
        val laneRoll = rng.nextInt(3)
        val cx =
          when (laneRoll) {
            0 -> -0.52f
            1 -> 0f
            else -> 0.52f
          }
        spikes.add(
          SpikeBarrier(
            id = i,
            z = z + ROW_SPACING * 0.48f,
            xCenter = cx,
            halfWidth = 0.26f,
          )
        )
      }
    }

    gateRows = rows
    spikeBarriers = spikes
    bossZ = FIRST_ROW_Z + (count - 1) * ROW_SPACING + BOSS_OFFSET_AFTER_LAST_ROW
  }

  /**
   * Advances simulation by dt seconds. Returns true if match finished.
   */
  fun step(dt: Float, events: MutableList<GateRushSoundEvent>? = null): Boolean {
    if (winnerIsP1 != null) return true

    elapsedSec += dt

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && p2.phase == RunnerPhase.RUNNING) {
      updateCpuSteering(p2)
    }

    stepRunner(p1, dt, events)
    stepRunner(p2, dt, events)

    // Check immediate elimination
    if (p1.phase == RunnerPhase.ELIMINATED && p2.phase != RunnerPhase.ELIMINATED) {
      winnerIsP1 = false
      bannerMessage = "${if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"} IS LAST ONE STANDING!"
      publishSnapshot()
      return true
    }
    if (p2.phase == RunnerPhase.ELIMINATED && p1.phase != RunnerPhase.ELIMINATED) {
      winnerIsP1 = true
      bannerMessage = "PLAYER 1 IS LAST ONE STANDING!"
      publishSnapshot()
      return true
    }
    if (p1.phase == RunnerPhase.ELIMINATED && p2.phase == RunnerPhase.ELIMINATED) {
      // Tie-break by furthest progress or power if simultaneous wipeout
      winnerIsP1 = (p1.z + p1.stickLevel) >= (p2.z + p2.stickLevel)
      bannerMessage = "DOUBLE WIPEOUT! FURTHEST SURVIVOR WINS!"
      publishSnapshot()
      return true
    }

    // If both beat their Bosses, trigger Final Clash showdown!
    if (p1.phase == RunnerPhase.BOSS_CLEARED && p2.phase == RunnerPhase.BOSS_CLEARED) {
      p1.phase = RunnerPhase.FINAL_CLASH
      p2.phase = RunnerPhase.FINAL_CLASH
      clashTickTimer = 0.1f
      bannerMessage = "FINAL ARMY CLASH! LAST ONE STANDING WINS!"
    }

    if (p1.phase == RunnerPhase.FINAL_CLASH && p2.phase == RunnerPhase.FINAL_CLASH) {
      clashTickTimer -= dt
      if (clashTickTimer <= 0f) {
        clashTickTimer = CLASH_TICK_INTERVAL
        val p1Strike = max(1, (1f + p1.stickLevel * 0.40f + p1.units * 0.08f).roundToInt())
        val p2Strike = max(1, (1f + p2.stickLevel * 0.40f + p2.units * 0.08f).roundToInt())
        p1.units = (p1.units - p2Strike).coerceAtLeast(0)
        p2.units = (p2.units - p1Strike).coerceAtLeast(0)
        p1.hitFlashTimer = 0.14f
        p2.hitFlashTimer = 0.14f
        spawnBurst(p1, 0f, 0.7f, bossZ, isGood = false, count = 4)
        spawnBurst(p2, 0f, 0.7f, bossZ, isGood = false, count = 4)
        events?.add(GateRushSoundEvent.CLASH_HIT)

        if (p1.units <= 0 && p2.units <= 0) {
          val p1Score = p1.stickLevel * 10 + (p1.bossMaxHp - p1.bossHp).toInt()
          val p2Score = p2.stickLevel * 10 + (p2.bossMaxHp - p2.bossHp).toInt()
          winnerIsP1 = p1Score >= p2Score
          bannerMessage = if (winnerIsP1 == true) "PLAYER 1 TAKES FINAL CLASH!" else "${oppTag()} TAKES FINAL CLASH!"
          publishSnapshot()
          return true
        } else if (p1.units <= 0) {
          p1.phase = RunnerPhase.ELIMINATED
          winnerIsP1 = false
          events?.add(GateRushSoundEvent.PLAYER_ELIMINATED)
          bannerMessage = "${oppTag()} WINS FINAL CLASH!"
          publishSnapshot()
          return true
        } else if (p2.units <= 0) {
          p2.phase = RunnerPhase.ELIMINATED
          winnerIsP1 = true
          events?.add(GateRushSoundEvent.PLAYER_ELIMINATED)
          bannerMessage = "PLAYER 1 WINS FINAL CLASH!"
          publishSnapshot()
          return true
        }
      }
    }

    publishSnapshot()
    return winnerIsP1 != null
  }

  private fun oppTag(): String = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"

  private fun stepRunner(
    r: RunnerState,
    dt: Float,
    events: MutableList<GateRushSoundEvent>?,
  ) {
    // Decay visual timers & step 3D particles
    if (r.bossFlashTimer > 0f) r.bossFlashTimer = (r.bossFlashTimer - dt).coerceAtLeast(0f)
    if (r.hitFlashTimer > 0f) r.hitFlashTimer = (r.hitFlashTimer - dt).coerceAtLeast(0f)
    if (r.gateFlashTimer > 0f) r.gateFlashTimer = (r.gateFlashTimer - dt).coerceAtLeast(0f)
    stepParticles(r, dt)

    when (r.phase) {
      RunnerPhase.RUNNING -> {
        // Lateral steering
        val targetX = r.directTargetX
        if (targetX != null) {
          val dx = targetX - r.x
          val maxStep = LATERAL_SPEED * 1.45f * dt
          r.x += dx.coerceIn(-maxStep, maxStep)
        } else if (abs(r.moveAxis) > 0.02f) {
          r.x += r.moveAxis * LATERAL_SPEED * dt
        }
        r.x = r.x.coerceIn(-BRIDGE_HALF_WIDTH, BRIDGE_HALF_WIDTH)

        // Auto-run forward
        val speedBoost = 1f + (r.z / bossZ) * 0.12f
        r.z += RUN_SPEED * speedBoost * dt

        // Check gate crossing
        while (r.nextRowIndex < gateRows.size && r.z >= gateRows[r.nextRowIndex].z) {
          val row = gateRows[r.nextRowIndex]
          val chosen = if (r.x < 0f) row.left else row.right
          r.units = chosen.applyUnits(r.units)
          r.stickLevel = chosen.applyStick(r.stickLevel)
          r.gateFlashLabel = chosen.label
          r.gateFlashPositive = chosen.isPositive
          r.gateFlashTimer = 0.72f

          if (chosen.isStickUpgrade) {
            spawnBurst(r, r.x, 1.0f, row.z, isGood = true, count = 10)
            events?.add(GateRushSoundEvent.GATE_STICK_UPGRADE)
          } else if (chosen.isPositive) {
            spawnBurst(r, r.x, 0.8f, row.z, isGood = true, count = 8)
            events?.add(GateRushSoundEvent.GATE_GOOD)
          } else {
            r.hitFlashTimer = 0.30f
            spawnBurst(r, r.x, 0.8f, row.z, isGood = false, count = 8)
            events?.add(GateRushSoundEvent.GATE_BAD)
          }

          r.nextRowIndex++

          if (r.units <= 0) {
            r.units = 0
            r.phase = RunnerPhase.ELIMINATED
            events?.add(GateRushSoundEvent.PLAYER_ELIMINATED)
            return
          }
        }

        // Check spike barriers
        for (sp in spikeBarriers) {
          if (sp.id in r.hitSpikeIds) continue
          if (abs(r.z - sp.z) <= 0.45f && abs(r.x - sp.xCenter) <= sp.halfWidth + 0.14f) {
            r.hitSpikeIds.add(sp.id)
            val loss = max(1, (r.units * 0.22f).roundToInt().coerceAtMost(5))
            r.units = (r.units - loss).coerceAtLeast(0)
            r.hitFlashTimer = 0.32f
            r.gateFlashLabel = "SPIKE -$loss"
            r.gateFlashPositive = false
            r.gateFlashTimer = 0.65f
            spawnBurst(r, r.x, 0.5f, sp.z, isGood = false, count = 7)
            events?.add(GateRushSoundEvent.SPIKE_HIT)
            if (r.units <= 0) {
              r.phase = RunnerPhase.ELIMINATED
              events?.add(GateRushSoundEvent.PLAYER_ELIMINATED)
              return
            }
          }
        }

        // Enter Boss Platform
        if (r.z >= bossZ) {
          r.z = bossZ
          r.x = 0f
          r.phase = RunnerPhase.BOSS_FIGHT
          r.bossAttackTimer = 0.18f
          r.bossSlamTimer = BOSS_SLAM_INTERVAL
          bannerMessage = "BOSS CLASH! LAST ARMY STANDING WINS!"
        }
      }

      RunnerPhase.BOSS_FIGHT -> {
        r.x += (0f - r.x) * (dt * 6f).coerceIn(0f, 1f)
        // Squad + Hero strikes Boss
        r.bossAttackTimer -= dt
        if (r.bossAttackTimer <= 0f) {
          r.bossAttackTimer = 0.18f
          val squadDps = (r.units * (1f + (r.stickLevel - 1) * 0.42f)) + (2.5f + r.stickLevel * 1.4f)
          val tickDamage = squadDps * 0.46f
          r.bossHp = (r.bossHp - tickDamage).coerceAtLeast(0f)
          r.bossFlashTimer = 0.10f
          spawnBurst(r, (rng.nextFloat() - 0.5f) * 0.7f, 1.3f, bossZ + 1.2f, isGood = true, count = 3)
          events?.add(GateRushSoundEvent.BOSS_HIT)

          if (r.bossHp <= 0f) {
            r.bossHp = 0f
            r.phase = RunnerPhase.BOSS_CLEARED
            spawnBurst(r, 0f, 1.6f, bossZ + 1.4f, isGood = true, count = 16)
            events?.add(GateRushSoundEvent.BOSS_DEFEATED)
            return
          }
        }

        // Boss ground slam retaliates against frontline minions
        r.bossSlamTimer -= dt
        if (r.bossSlamTimer <= 0f) {
          r.bossSlamTimer = BOSS_SLAM_INTERVAL
          val slamKills = max(1, (1 + (r.bossMaxHp / 260f).toInt()) - (r.stickLevel / 6))
          r.units = (r.units - slamKills).coerceAtLeast(0)
          r.hitFlashTimer = 0.25f
          spawnBurst(r, 0f, 0.5f, bossZ + 0.4f, isGood = false, count = 9)
          events?.add(GateRushSoundEvent.BOSS_SLAM)
          if (r.units <= 0) {
            r.units = 0
            r.phase = RunnerPhase.ELIMINATED
            events?.add(GateRushSoundEvent.PLAYER_ELIMINATED)
          }
        }
      }

      RunnerPhase.BOSS_CLEARED,
      RunnerPhase.FINAL_CLASH,
      RunnerPhase.ELIMINATED -> Unit
    }
  }

  private fun updateCpuSteering(cpu: RunnerState) {
    val nextRow = gateRows.getOrNull(cpu.nextRowIndex)
    if (nextRow != null && cpu.cpuChoiceRow != nextRow.index) {
      cpu.cpuChoiceRow = nextRow.index
      val leftScore = evaluateGateScore(cpu, nextRow.left)
      val rightScore = evaluateGateScore(cpu, nextRow.right)

      val optimalSide = if (leftScore >= rightScore) GateSide.LEFT else GateSide.RIGHT
      val accuracy = settings.cpuDifficulty.lerp(0.45f, 0.98f)
      val pickedSide =
        if (rng.nextFloat() < accuracy) optimalSide
        else if (optimalSide == GateSide.LEFT) GateSide.RIGHT else GateSide.LEFT

      cpu.cpuChosenTargetX = if (pickedSide == GateSide.LEFT) -0.48f else 0.48f
    }

    var targetX = cpu.cpuChosenTargetX
    // Dodge nearby spike barriers based on CPU skill
    val dodgeChance = settings.cpuDifficulty.lerp(0.22f, 0.96f)
    val nextSpike = spikeBarriers.firstOrNull { it.z > cpu.z && it.z - cpu.z < 5.0f && it.id !in cpu.hitSpikeIds }
    if (nextSpike != null && abs(targetX - nextSpike.xCenter) < nextSpike.halfWidth + 0.20f) {
      val deterministicCheck = (sin(nextSpike.id * 17.3f) + 1f) * 0.5f
      if (deterministicCheck < dodgeChance) {
        targetX = if (nextSpike.xCenter <= 0f) 0.58f else -0.58f
      }
    }

    val diff = targetX - cpu.x
    val speedFactor = settings.cpuDifficulty.lerp(0.54f, 1.05f)
    cpu.directTargetX = null
    cpu.moveAxis = (diff * 2.4f).coerceIn(-speedFactor, speedFactor)
  }

  private fun evaluateGateScore(r: RunnerState, gate: GateOption): Float {
    val u = gate.applyUnits(r.units)
    val s = gate.applyStick(r.stickLevel)
    return u * (1f + s * 0.48f)
  }

  private fun spawnBurst(r: RunnerState, x: Float, y: Float, z: Float, isGood: Boolean, count: Int) {
    repeat(count) {
      if (r.particles.size >= 28) r.particles.removeAt(0)
      r.particles.add(
        ParticleMut(
          x = x + (rng.nextFloat() - 0.5f) * 0.45f,
          y = y + rng.nextFloat() * 0.35f,
          z = z + (rng.nextFloat() - 0.5f) * 0.4f,
          vx = (rng.nextFloat() - 0.5f) * 2.4f,
          vy = 1.8f + rng.nextFloat() * 2.2f,
          vz = (rng.nextFloat() - 0.5f) * 1.6f,
          isGood = isGood,
          life = 0.45f,
          maxLife = 0.45f,
        )
      )
    }
  }

  private fun stepParticles(r: RunnerState, dt: Float) {
    val it = r.particles.iterator()
    while (it.hasNext()) {
      val p = it.next()
      p.life -= dt
      if (p.life <= 0f) {
        it.remove()
      } else {
        p.x += p.vx * dt
        p.y += p.vy * dt
        p.z += p.vz * dt
        p.vy -= 5.5f * dt
      }
    }
  }

  private fun toRunnerSnapshot(r: RunnerState): RunnerTrackSnapshot {
    val lookAhead = 36f
    val visibleRows = gateRows.filter { it.z >= r.z - 1.0f && it.z <= r.z + lookAhead }
    val visibleSpikes = spikeBarriers.filter { it.z >= r.z - 0.8f && it.z <= r.z + lookAhead }
    val windup =
      if (r.phase == RunnerPhase.BOSS_FIGHT) {
        (1f - (r.bossSlamTimer / BOSS_SLAM_INTERVAL)).coerceIn(0f, 1f)
      } else {
        0f
      }

    return RunnerTrackSnapshot(
      isP1 = r.isP1,
      x = r.x,
      z = r.z,
      bossZ = bossZ,
      progressFraction = (r.z / bossZ).coerceIn(0f, 1f),
      units = r.units,
      stickLevel = r.stickLevel,
      stickWeaponName = stickNameFor(r.stickLevel),
      phase = r.phase,
      bossHp = r.bossHp,
      bossMaxHp = r.bossMaxHp,
      bossWindup = windup,
      bossFlashAlpha = (r.bossFlashTimer / 0.10f).coerceIn(0f, 1f),
      hitFlashAlpha = (r.hitFlashTimer / 0.30f).coerceIn(0f, 1f),
      gateFlashLabel = r.gateFlashLabel,
      gateFlashPositive = r.gateFlashPositive,
      gateFlashAlpha = (r.gateFlashTimer / 0.72f).coerceIn(0f, 1f),
      nextRowIndex = r.nextRowIndex,
      upcomingRows = visibleRows,
      upcomingSpikes = visibleSpikes,
      particles =
        r.particles.map { p ->
          BurstParticle3D(
            x = p.x,
            y = p.y,
            z = p.z,
            isGood = p.isGood,
            alpha = (p.life / p.maxLife).coerceIn(0f, 1f),
          )
        },
    )
  }

  private fun publishSnapshot() {
    snapshot =
      GateRushSnapshot(
        variant = settings.variant,
        courseLength = settings.courseLength,
        elapsedSec = elapsedSec,
        p1 = toRunnerSnapshot(p1),
        p2 = toRunnerSnapshot(p2),
        bannerMessage = bannerMessage,
        winnerIsP1 = winnerIsP1,
      )
  }
}
