package com.example.motocross

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.MotoCrossSettings
import com.example.model.MotoCrossTrackVariant
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class MotoSoundEvent {
  JUMP_LAUNCH,
  CLEAN_LANDING,
  COOL_STRIP,
  OVERHEAT_WARN,
  STUMBLE_CRASH,
  LAP_COMPLETE,
}

enum class MotoObstacleKind {
  RAMP_SMALL,
  RAMP_BIG,
  MUD_PATCH,
  HURDLE_BAR,
  COOL_STRIP,
}

data class MotoTrackFeature(
  val id: Int,
  val dist: Float,
  val length: Float,
  val laneStart: Int, // inclusive 0..3
  val laneEnd: Int,   // inclusive 0..3
  val kind: MotoObstacleKind,
)

data class MotoRiderSnapshot(
  val dist: Float,
  val totalProgressDist: Float,
  val lap: Int,
  val lane: Int,
  val visualLaneX: Float,
  val z: Float,
  val pitch: Float, // -1f = wheelie nose-up, 0 = flat, +1 = nose-down
  val speed: Float,
  val heat: Float,
  val overheated: Boolean,
  val stumbleTimer: Float,
  val boostTimer: Float,
  val gasHeld: Boolean,
  val turboHeld: Boolean,
  val wheelieHeld: Boolean,
  val statusText: String,
)

data class MotoCrossSnapshot(
  val trackLength: Float,
  val targetLaps: Int,
  val features: List<MotoTrackFeature>,
  val p1: MotoRiderSnapshot,
  val p2: MotoRiderSnapshot,
  val elapsedSec: Float = 0f,
  val winnerIsP1: Boolean? = null,
)

private class MutableMotoRider(
  var lane: Int,
) {
  var dist: Float = 0f
  var totalDist: Float = 0f
  var lap: Int = 1
  var visualLaneX: Float = lane.toFloat()
  var z: Float = 0f
  var vz: Float = 0f
  var pitch: Float = 0f
  var speed: Float = 0f
  var heat: Float = 0f
  var overheatedTimer: Float = 0f
  var stumbleTimer: Float = 0f
  var boostTimer: Float = 0f
  var statusText: String = "READY"
  var statusTimer: Float = 0f

  var gasHeld: Boolean = false
  var turboHeld: Boolean = false
  var wheelieHeld: Boolean = false

  var lastTriggeredFeatureId: Int = -1
  var aiDecisionTimer: Float = 0f

  fun toSnapshot(): MotoRiderSnapshot =
    MotoRiderSnapshot(
      dist = dist,
      totalProgressDist = totalDist,
      lap = lap,
      lane = lane,
      visualLaneX = visualLaneX,
      z = z,
      pitch = pitch,
      speed = speed,
      heat = heat,
      overheated = overheatedTimer > 0f,
      stumbleTimer = stumbleTimer,
      boostTimer = boostTimer,
      gasHeld = gasHeld,
      turboHeld = turboHeld,
      wheelieHeld = wheelieHeld,
      statusText = if (statusTimer > 0f) statusText else "",
    )
}

class MotoCrossEngine {
  companion object {
    const val FIXED_DT = 1f / 120f
    const val LANES = 4
    const val TRACK_LENGTH = 56f
    const val NORMAL_TOP_SPEED = 6.2f
    const val TURBO_TOP_SPEED = 9.4f
    const val BOOST_BONUS_SPEED = 1.8f
    const val GRAVITY_Z = 9.8f
  }

  private var settings = MotoCrossSettings()
  private var rng = Random(System.currentTimeMillis())
  private var features: List<MotoTrackFeature> = emptyList()

  private var p1 = MutableMotoRider(lane = 1)
  private var p2 = MutableMotoRider(lane = 2)
  private var elapsedSec = 0f
  private var winnerIsP1: Boolean? = null

  var snapshot: MotoCrossSnapshot = buildSnapshot()
    private set

  fun resetMatch(newSettings: MotoCrossSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    elapsedSec = 0f
    winnerIsP1 = null
    features = buildTrackFeatures(newSettings.variant, rng)
    p1 = MutableMotoRider(lane = 1)
    p2 = MutableMotoRider(lane = 2)
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: MotoCrossSettings) {
    settings = newSettings
    snapshot = buildSnapshot()
  }

  fun shiftLane(isP1: Boolean, delta: Int) {
    val r = if (isP1) p1 else p2
    if (r.stumbleTimer > 0f) return
    r.lane = (r.lane + delta).coerceIn(0, LANES - 1)
  }

  fun setControls(isP1: Boolean, gas: Boolean? = null, turbo: Boolean? = null, wheelie: Boolean? = null) {
    val r = if (isP1) p1 else p2
    if (gas != null) r.gasHeld = gas
    if (turbo != null) r.turboHeld = turbo
    if (wheelie != null) r.wheelieHeld = wheelie
  }

  fun step(dt: Float, outEvents: MutableList<MotoSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true
    elapsedSec += dt

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      updateCpuRider(p2, dt)
    }

    stepRider(p1, p2, dt, emitSound = true, outEvents = outEvents)
    stepRider(p2, p1, dt, emitSound = false, outEvents = outEvents)

    // Rider-to-rider bump check when occupying close track distance & same lane
    val distBetween = abs(p1.dist - p2.dist)
    if (distBetween < 0.65f && abs(p1.visualLaneX - p2.visualLaneX) < 0.42f && abs(p1.z - p2.z) < 0.35f) {
      // Slightly faster trailing rider bumps or nudges side-by-side
      if (p1.dist < p2.dist && p1.speed > p2.speed + 0.8f && p2.stumbleTimer <= 0f) {
        p2.stumbleTimer = 0.65f
        p2.speed *= 0.35f
        p2.statusText = "BUMPED!"
        p2.statusTimer = 0.8f
        outEvents.add(MotoSoundEvent.STUMBLE_CRASH)
      } else if (p2.dist < p1.dist && p2.speed > p1.speed + 0.8f && p1.stumbleTimer <= 0f) {
        p1.stumbleTimer = 0.65f
        p1.speed *= 0.35f
        p1.statusText = "BUMPED!"
        p1.statusTimer = 0.8f
        outEvents.add(MotoSoundEvent.STUMBLE_CRASH)
      }
    }

    val targetTotal = TRACK_LENGTH * settings.targetLaps
    val p1Done = p1.totalDist >= targetTotal
    val p2Done = p2.totalDist >= targetTotal
    if (p1Done || p2Done) {
      winnerIsP1 = p1.totalDist >= p2.totalDist
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun stepRider(
    r: MutableMotoRider,
    other: MutableMotoRider,
    dt: Float,
    emitSound: Boolean,
    outEvents: MutableList<MotoSoundEvent>,
  ) {
    r.statusTimer = max(0f, r.statusTimer - dt)
    r.boostTimer = max(0f, r.boostTimer - dt)
    r.visualLaneX += (r.lane.toFloat() - r.visualLaneX) * min(1f, 13f * dt)

    if (r.stumbleTimer > 0f) {
      r.stumbleTimer = max(0f, r.stumbleTimer - dt)
      r.speed = 0f
      r.z = 0f
      r.vz = 0f
      r.pitch = 0f
      r.heat = max(0f, r.heat - 0.55f * dt)
      return
    }

    if (r.overheatedTimer > 0f) {
      r.overheatedTimer = max(0f, r.overheatedTimer - dt)
      r.speed *= exp(-2.4f * dt)
      r.heat = (r.overheatedTimer / 1.7f).coerceIn(0f, 1f)
    } else {
      // Acceleration & heat build
      val turboActive = r.turboHeld
      val gasActive = r.gasHeld || turboActive
      if (turboActive && r.z <= 0.01f) {
        r.heat += 0.48f * dt
        if (r.heat >= 1f) {
          r.heat = 1f
          r.overheatedTimer = 1.7f
          r.statusText = "OVERHEAT!"
          r.statusTimer = 1.6f
          if (emitSound) outEvents.add(MotoSoundEvent.OVERHEAT_WARN)
        }
      } else if (turboActive) {
        r.heat = max(0f, r.heat - 0.05f * dt)
      } else {
        r.heat = max(0f, r.heat - 0.26f * dt)
      }

      if (r.overheatedTimer <= 0f) {
        val baseTop = if (turboActive) TURBO_TOP_SPEED else if (gasActive) NORMAL_TOP_SPEED else 0f
        val topSpeed = baseTop + if (r.boostTimer > 0f) BOOST_BONUS_SPEED else 0f
        if (gasActive && r.z <= 0.02f) {
          val accel = if (turboActive) 7.5f else 5.2f
          r.speed = min(topSpeed, r.speed + accel * dt)
        } else if (r.z <= 0.02f) {
          r.speed = max(0f, r.speed - 3.8f * dt)
        }
      }
    }

    // Air & Pitch physics
    if (r.z > 0f || r.vz > 0f) {
      r.vz -= GRAVITY_Z * dt
      r.z += r.vz * dt
      // Wheelie button pulls nose up (-), releasing gently noses forward (+)
      val pitchDelta = if (r.wheelieHeld) -2.1f else 0.72f
      r.pitch = (r.pitch + pitchDelta * dt).coerceIn(-0.95f, 0.95f)

      if (r.z <= 0f) {
        r.z = 0f
        r.vz = 0f
        if (abs(r.pitch) > 0.44f) {
          // Bad landing angle -> NES wipeout!
          r.stumbleTimer = 1.15f
          r.speed = 0f
          r.statusText = "WIPEOUT!"
          r.statusTimer = 1.15f
          if (emitSound) outEvents.add(MotoSoundEvent.STUMBLE_CRASH)
        } else {
          // Clean smooth landing -> mini turbo burst!
          r.boostTimer = 0.75f
          r.statusText = "CLEAN LANDING!"
          r.statusTimer = 0.75f
          if (emitSound) outEvents.add(MotoSoundEvent.CLEAN_LANDING)
        }
        r.pitch = 0f
      }
    } else {
      // On ground: holding wheelie pops front wheel up to hop hurdles
      val targetPitch = if (r.wheelieHeld && r.speed > 1.2f) -0.58f else 0f
      r.pitch += (targetPitch - r.pitch) * min(1f, 10f * dt)
    }

    // Advance forward along shared track
    val prevDist = r.dist
    r.dist += r.speed * dt
    r.totalDist += r.speed * dt

    if (r.dist >= TRACK_LENGTH) {
      r.dist -= TRACK_LENGTH
      r.lap++
      r.lastTriggeredFeatureId = -1
      r.statusText = "LAP ${r.lap}/${settings.targetLaps}!"
      r.statusTimer = 1.1f
      if (emitSound) outEvents.add(MotoSoundEvent.LAP_COMPLETE)
    }

    // Check features overlapping rider's lane and track window
    for (f in features) {
      if (r.lane !in f.laneStart..f.laneEnd) continue
      val inRange = r.dist >= f.dist && r.dist <= f.dist + f.length
      if (!inRange) continue

      when (f.kind) {
        MotoObstacleKind.RAMP_SMALL, MotoObstacleKind.RAMP_BIG -> {
          if (r.z <= 0.05f && r.lastTriggeredFeatureId != f.id && r.speed > 2.0f) {
            r.lastTriggeredFeatureId = f.id
            val power = if (f.kind == MotoObstacleKind.RAMP_BIG) 0.72f else 0.50f
            r.vz = max(2.4f, r.speed * power)
            r.z = 0.06f
            r.pitch = -0.24f
            if (emitSound) outEvents.add(MotoSoundEvent.JUMP_LAUNCH)
          }
        }
        MotoObstacleKind.COOL_STRIP -> {
          if (r.z <= 0.08f && r.lastTriggeredFeatureId != f.id) {
            r.lastTriggeredFeatureId = f.id
            r.heat = max(0f, r.heat - 0.58f)
            r.boostTimer = max(r.boostTimer, 0.55f)
            r.statusText = "COOL BOOST!"
            r.statusTimer = 0.75f
            if (emitSound) outEvents.add(MotoSoundEvent.COOL_STRIP)
          }
        }
        MotoObstacleKind.MUD_PATCH -> {
          if (r.z <= 0.04f) {
            r.speed *= exp(-2.9f * dt)
          }
        }
        MotoObstacleKind.HURDLE_BAR -> {
          if (r.z <= 0.14f && r.lastTriggeredFeatureId != f.id) {
            r.lastTriggeredFeatureId = f.id
            if (r.pitch < -0.32f) {
              // Popped wheelie over the hurdle!
              r.vz = 2.0f
              r.z = 0.08f
              r.statusText = "HURDLE HOP!"
              r.statusTimer = 0.65f
              if (emitSound) outEvents.add(MotoSoundEvent.JUMP_LAUNCH)
            } else {
              r.stumbleTimer = 0.95f
              r.speed = 0f
              r.statusText = "TRIPPED!"
              r.statusTimer = 0.95f
              if (emitSound) outEvents.add(MotoSoundEvent.STUMBLE_CRASH)
            }
          }
        }
      }
    }

    // Also allow crossing finish cleanly if prevDist didn't trigger feature
    if (prevDist > r.dist) {
      r.lastTriggeredFeatureId = -1
    }
  }

  private fun updateCpuRider(cpu: MutableMotoRider, dt: Float) {
    cpu.aiDecisionTimer -= dt
    val lookAheadDist = 2.6f

    // Determine desired lane based on upcoming feature
    if (cpu.aiDecisionTimer <= 0f) {
      cpu.aiDecisionTimer =
        when (settings.cpuDifficulty) {
          CpuDifficulty.ROOKIE -> 0.36f
          CpuDifficulty.CHALLENGER -> 0.22f
          CpuDifficulty.ACE -> 0.12f
        }

      val upcoming =
        features.filter { f ->
          val dd = (f.dist - cpu.dist).let { if (it < 0f) it + TRACK_LENGTH else it }
          dd in 0.15f..lookAheadDist
        }

      var bestLane = cpu.lane
      var bestScore = -999f
      for (candLane in 0 until LANES) {
        var score = -abs(candLane - cpu.lane) * 0.4f
        for (f in upcoming) {
          if (candLane in f.laneStart..f.laneEnd) {
            score +=
              when (f.kind) {
                MotoObstacleKind.COOL_STRIP -> if (cpu.heat > 0.38f) 6.5f else 1.5f
                MotoObstacleKind.RAMP_BIG -> 2.8f
                MotoObstacleKind.RAMP_SMALL -> 2.0f
                MotoObstacleKind.MUD_PATCH -> -5.5f
                MotoObstacleKind.HURDLE_BAR -> -4.0f
              }
          }
        }
        if (score > bestScore) {
          bestScore = score
          bestLane = candLane
        }
      }
      if (bestLane > cpu.lane) cpu.lane++ else if (bestLane < cpu.lane) cpu.lane--
    }

    cpu.gasHeld = true
    val heatCap =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.58f
        CpuDifficulty.CHALLENGER -> 0.78f
        CpuDifficulty.ACE -> 0.90f
      }
    cpu.turboHeld = cpu.overheatedTimer <= 0f && cpu.heat < heatCap

    // Mid-air attitude leveling
    if (cpu.z > 0.02f) {
      cpu.wheelieHeld = cpu.pitch > 0.08f
    } else {
      val hurdleClose =
        features.any {
          it.kind == MotoObstacleKind.HURDLE_BAR &&
            cpu.lane in it.laneStart..it.laneEnd &&
            (it.dist - cpu.dist) in 0.1f..1.1f
        }
      cpu.wheelieHeld = hurdleClose
    }
  }

  private fun buildTrackFeatures(variant: MotoCrossTrackVariant, rng: Random): List<MotoTrackFeature> {
    val list = mutableListOf<MotoTrackFeature>()
    var id = 1
    when (variant) {
      MotoCrossTrackVariant.TRACK_ONE -> {
        list.add(MotoTrackFeature(id++, 4.5f, 1.1f, 0, 3, MotoObstacleKind.RAMP_SMALL))
        list.add(MotoTrackFeature(id++, 9.5f, 1.3f, 2, 3, MotoObstacleKind.MUD_PATCH))
        list.add(MotoTrackFeature(id++, 10.2f, 1.1f, 0, 0, MotoObstacleKind.COOL_STRIP))
        list.add(MotoTrackFeature(id++, 14.5f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
        list.add(MotoTrackFeature(id++, 19.5f, 0.4f, 1, 2, MotoObstacleKind.HURDLE_BAR))
        list.add(MotoTrackFeature(id++, 24.0f, 1.2f, 3, 3, MotoObstacleKind.COOL_STRIP))
        list.add(MotoTrackFeature(id++, 25.0f, 1.3f, 0, 1, MotoObstacleKind.MUD_PATCH))
        list.add(MotoTrackFeature(id++, 29.5f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
        list.add(MotoTrackFeature(id++, 35.0f, 1.1f, 1, 1, MotoObstacleKind.COOL_STRIP))
        list.add(MotoTrackFeature(id++, 36.5f, 0.4f, 0, 3, MotoObstacleKind.HURDLE_BAR))
        list.add(MotoTrackFeature(id++, 41.5f, 1.1f, 0, 3, MotoObstacleKind.RAMP_SMALL))
        list.add(MotoTrackFeature(id++, 46.5f, 1.3f, 0, 2, MotoObstacleKind.MUD_PATCH))
        list.add(MotoTrackFeature(id++, 47.0f, 1.2f, 3, 3, MotoObstacleKind.COOL_STRIP))
        list.add(MotoTrackFeature(id++, 51.0f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
      }

      MotoCrossTrackVariant.TRACK_TWO -> {
        list.add(MotoTrackFeature(id++, 4.0f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
        list.add(MotoTrackFeature(id++, 9.0f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
        list.add(MotoTrackFeature(id++, 13.5f, 1.1f, 2, 2, MotoObstacleKind.COOL_STRIP))
        list.add(MotoTrackFeature(id++, 15.0f, 1.3f, 0, 1, MotoObstacleKind.MUD_PATCH))
        list.add(MotoTrackFeature(id++, 19.5f, 0.4f, 0, 3, MotoObstacleKind.HURDLE_BAR))
        list.add(MotoTrackFeature(id++, 24.0f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
        list.add(MotoTrackFeature(id++, 28.5f, 1.2f, 0, 0, MotoObstacleKind.COOL_STRIP))
        list.add(MotoTrackFeature(id++, 31.0f, 1.3f, 2, 3, MotoObstacleKind.MUD_PATCH))
        list.add(MotoTrackFeature(id++, 35.5f, 1.1f, 0, 3, MotoObstacleKind.RAMP_SMALL))
        list.add(MotoTrackFeature(id++, 40.0f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
        list.add(MotoTrackFeature(id++, 45.0f, 0.4f, 1, 3, MotoObstacleKind.HURDLE_BAR))
        list.add(MotoTrackFeature(id++, 46.0f, 1.1f, 0, 0, MotoObstacleKind.COOL_STRIP))
        list.add(MotoTrackFeature(id++, 50.5f, 1.5f, 0, 3, MotoObstacleKind.RAMP_BIG))
      }

      MotoCrossTrackVariant.TRACK_RANDOM -> {
        var cursor = 4.2f
        while (cursor < TRACK_LENGTH - 3.8f) {
          val roll = rng.nextInt(100)
          when {
            roll < 30 -> {
              list.add(MotoTrackFeature(id++, cursor, 1.45f, 0, 3, MotoObstacleKind.RAMP_BIG))
              cursor += 5.2f
            }
            roll < 52 -> {
              list.add(MotoTrackFeature(id++, cursor, 1.1f, 0, 3, MotoObstacleKind.RAMP_SMALL))
              cursor += 4.6f
            }
            roll < 72 -> {
              val coolLane = rng.nextInt(LANES)
              val mudStart = if (coolLane <= 1) 2 else 0
              list.add(MotoTrackFeature(id++, cursor, 1.2f, coolLane, coolLane, MotoObstacleKind.COOL_STRIP))
              list.add(MotoTrackFeature(id++, cursor + 0.5f, 1.3f, mudStart, mudStart + 1, MotoObstacleKind.MUD_PATCH))
              cursor += 4.8f
            }
            else -> {
              val hStart = rng.nextInt(2)
              list.add(MotoTrackFeature(id++, cursor, 0.4f, hStart, hStart + 2, MotoObstacleKind.HURDLE_BAR))
              cursor += 4.2f
            }
          }
        }
      }
    }
    return list
  }

  private fun buildSnapshot(): MotoCrossSnapshot =
    MotoCrossSnapshot(
      trackLength = TRACK_LENGTH,
      targetLaps = settings.targetLaps,
      features = features,
      p1 = p1.toSnapshot(),
      p2 = p2.toSnapshot(),
      elapsedSec = elapsedSec,
      winnerIsP1 = winnerIsP1,
    )
}
