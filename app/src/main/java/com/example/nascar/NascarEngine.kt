package com.example.nascar

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.NascarFuelMix
import com.example.model.NascarSettings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class NascarEngine(initialSettings: NascarSettings = NascarSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    private const val MAX_RACE_SPEED = 0.45f // ~1 lap every ~6.5 sec at full speed
    private const val PIT_SPEED_LIMIT = 0.20f
    private const val EMPTY_LIMP_SPEED = 0.12f
    private const val ACCEL_RATE = 0.34f
    private const val BRAKE_RATE = 0.58f
    private const val COAST_DRAG = 0.085f
    private const val LATERAL_RESPONSE = 2.6f
    private const val BASE_FUEL_BURN_PER_SEC = 2.25f // ~15% per lap at Rich full throttle
    private const val REFUEL_RATE_PER_SEC = 42.0f // ~2.4s empty-to-full pit stop
  }

  private var settings: NascarSettings = initialSettings
  var track: OvalTrack = NascarTrackRegistry.get(initialSettings.trackId)
    private set

  val cars = mutableListOf<CarState>()
  val sparks = mutableListOf<SparkParticle>()

  var metrics = NascarMetrics()
    private set

  var screenShake = 0f
    private set

  var lapBannerText: String? = null
    private set

  var lapBannerTimerSec = 0f
    private set

  private var pitAudioTickSec = 0f
  private var finishCounter = 0

  init {
    resetRace(initialSettings)
  }

  fun resetRace(newSettings: NascarSettings) {
    settings = newSettings
    track = NascarTrackRegistry.get(newSettings.trackId)
    cars.clear()
    sparks.clear()
    finishCounter = 0
    screenShake = 0f
    lapBannerText = null
    lapBannerTimerSec = 0f
    pitAudioTickSec = 0f

    val twoPlayer = newSettings.gameMode == GameMode.TWO_PLAYER_LOCAL
    val numbers = listOf("01", "24", "48", "18", "11", "88")
    val aiSkills =
      when (newSettings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> listOf(0.89f, 0.87f, 0.85f, 0.83f, 0.81f)
        CpuDifficulty.CHALLENGER -> listOf(0.95f, 0.93f, 0.91f, 0.89f, 0.87f)
        CpuDifficulty.ACE -> listOf(1.00f, 0.98f, 0.96f, 0.94f, 0.92f)
      }

    // 6-car double-file rolling start behind Start/Finish line
    for (idx in 0 until 6) {
      val id = idx + 1
      val isP1 = id == 1
      val isP2 = id == 2 && twoPlayer
      val isHuman = isP1 || isP2
      val row = idx / 2
      val col = idx % 2
      val startS = OvalTrack.wrapS(0.97f - row * 0.036f)
      val startD = if (col == 0) -0.34f else 0.34f

      val car =
        CarState(
          id = id,
          carNumber = numbers[idx],
          isHuman = isHuman,
          isP1 = isP1,
          isP2 = isP2,
          s = startS,
          d = startD,
          speed = 0f,
          fuel = 100f,
          lap = 1,
          totalProgress = -(1f - startS),
          aiTargetLane = if (col == 0) -0.30f else 0.30f,
          aiSkill = if (idx == 0) 1f else aiSkills[(idx - 1).coerceIn(0, aiSkills.lastIndex)],
          aiPitTargetFuel = 78f + Random.nextFloat() * 18f,
        )
      syncCarWorldTransform(car)
      cars.add(car)
    }
    updateMetrics()
  }

  fun updateLiveSettings(newSettings: NascarSettings) {
    val trackChanged = settings.trackId != newSettings.trackId
    settings = newSettings
    if (trackChanged) {
      resetRace(newSettings)
    }
  }

  fun p1Car(): CarState = cars.first { it.isP1 }

  fun p2CarOrNull(): CarState? = cars.firstOrNull { it.isP2 }

  fun setPlayerSteer(isP1: Boolean, steer: Float) {
    val car = if (isP1) p1Car() else p2CarOrNull() ?: return
    car.steerInput = steer.coerceIn(-1f, 1f)
  }

  fun setPlayerThrottle(isP1: Boolean, held: Boolean) {
    val car = if (isP1) p1Car() else p2CarOrNull() ?: return
    car.throttleHeld = held
  }

  fun setPlayerBrake(isP1: Boolean, held: Boolean) {
    val car = if (isP1) p1Car() else p2CarOrNull() ?: return
    car.brakeHeld = held
  }

  fun toggleFuelMix(isP1: Boolean) {
    val car = if (isP1) p1Car() else p2CarOrNull() ?: return
    car.fuelMix =
      if (car.fuelMix == NascarFuelMix.RICH) NascarFuelMix.ECO else NascarFuelMix.RICH
  }

  /**
   * Steps simulation by 1/120s. Returns true if race finished (checkered flag for all human drivers).
   */
  fun step(events: MutableList<NascarSoundEvent>): Boolean {
    val dt = FIXED_DT
    metrics = metrics.copy(elapsedSec = metrics.elapsedSec + dt)
    screenShake = max(0f, screenShake - dt * 2.5f)
    if (lapBannerTimerSec > 0f) {
      lapBannerTimerSec = max(0f, lapBannerTimerSec - dt)
      if (lapBannerTimerSec <= 0f) lapBannerText = null
    }
    pitAudioTickSec = max(0f, pitAudioTickSec - dt)
    updateSparks(dt)

    for (car in cars) {
      if (!car.isHuman) {
        updateAiDriver(car, dt)
      }
      stepCar(car, dt, events)
    }

    resolveCarCollisions(events)
    updateMetrics()

    // Check if human race is complete
    val humans = cars.filter { it.isHuman }
    if (humans.isNotEmpty() && humans.all { it.finished }) {
      events.add(NascarSoundEvent.CheckeredFlag)
      return true
    }
    return false
  }

  private fun updateAiDriver(car: CarState, dt: Float) {
    if (car.finished) {
      car.throttleHeld = false
      car.brakeHeld = true
      car.steerInput = 0f
      return
    }

    val lapsRemaining = (settings.totalLaps - car.lap + 1).coerceAtLeast(1)
    val estFuelNeeded = lapsRemaining * 14.5f * settings.fuelMode.burnMultiplier
    val wantsPit =
      !car.isRefueling &&
        car.pitExitCooldownSec <= 0f &&
        car.fuel < min(26f, estFuelNeeded * 0.85f) &&
        lapsRemaining >= 2

    if (car.isRefueling) {
      // Wait until target fuel reached, then mash throttle
      if (car.fuel >= car.aiPitTargetFuel || car.fuel >= 99f) {
        car.throttleHeld = true
        car.brakeHeld = false
      } else {
        car.throttleHeld = false
        car.brakeHeld = false
      }
      car.steerInput = 0f
      return
    }

    if (wantsPit && track.isInPitZone(car.s)) {
      car.aiTargetLane = -1.24f
    } else if (car.inPitLane) {
      // Exiting pit lane back onto track
      car.aiTargetLane = if (car.s in 0.03f..NascarGeometry.PIT_EXIT_END_S) -0.4f else -1.22f
    } else {
      // Check car directly ahead for drafting or overtaking
      val ahead = findCarAhead(car, maxDeltaS = 0.08f)
      if (ahead != null && abs(ahead.d - car.d) < 0.28f) {
        // Attempt pass inside or outside
        car.aiTargetLane = if (ahead.d > 0f) -0.52f else 0.52f
      } else {
        // Subtle groove drift in turns
        val sample = track.sampleAt(car.s)
        car.aiTargetLane = if (sample.curvature > 2.0f) -0.28f else 0.05f
      }
    }

    val laneErr = (car.aiTargetLane - car.d).coerceIn(-1f, 1f)
    car.steerInput = (laneErr * 2.2f).coerceIn(-1f, 1f)
    car.fuelMix =
      if (car.fuel < estFuelNeeded && !wantsPit && lapsRemaining <= 3) NascarFuelMix.ECO
      else NascarFuelMix.RICH
    car.throttleHeld = true
    car.brakeHeld = false
  }

  private fun stepCar(car: CarState, dt: Float, events: MutableList<NascarSoundEvent>) {
    car.pitExitCooldownSec = max(0f, car.pitExitCooldownSec - dt)
    car.scrapeCooldownSec = max(0f, car.scrapeCooldownSec - dt)
    car.currentLapTimeSec += dt

    if (car.finished) {
      car.speed = max(0f, car.speed - BRAKE_RATE * 0.5f * dt)
      val ds = (car.speed * dt) / track.totalLength
      car.s = OvalTrack.wrapS(car.s + ds)
      syncCarWorldTransform(car)
      return
    }

    // Detect pit lane & pit box state
    val inPitZone = track.isInPitZone(car.s)
    car.inPitLane = inPitZone && car.d < NascarGeometry.PIT_WALL_D
    car.inPitBox = car.inPitLane && track.isInPitBox(car.s)

    // Auto-catch pit stop inside pit box
    if (car.inPitBox && !car.isRefueling && car.pitExitCooldownSec <= 0f && car.fuel < 98.5f) {
      car.isRefueling = true
      car.pitHoldElapsedSec = 0f
      car.speed = 0f
      car.lateralVel = 0f
      car.pitStops += 1
    }

    if (car.isRefueling) {
      car.pitHoldElapsedSec += dt
      car.speed = 0f
      car.lateralVel = 0f
      car.fuel = min(100f, car.fuel + REFUEL_RATE_PER_SEC * dt)
      if (car.fuel > 25f) car.lowFuelAlerted = false

      if (car.isHuman && pitAudioTickSec <= 0f) {
        events.add(NascarSoundEvent.PitRefuelTick)
        pitAudioTickSec = 0.22f
      }

      val playerWantsEarlyExit = car.isHuman && car.throttleHeld && car.pitHoldElapsedSec > 0.35f
      if (car.fuel >= 99.8f || playerWantsEarlyExit) {
        car.isRefueling = false
        car.pitExitCooldownSec = 2.6f
        car.speed = PIT_SPEED_LIMIT * 0.72f
      }
      syncCarWorldTransform(car)
      return
    }

    // Slipstream / drafting detection
    val carAhead = findCarAhead(car, maxDeltaS = 0.085f)
    car.isDrafting =
      carAhead != null && !car.inPitLane && abs(carAhead.d - car.d) < 0.26f && car.speed > 0.16f

    // Speed & fuel consumption
    val sample = track.sampleAt(car.s)
    val cornerPenalty =
      (1f - (sample.curvature * 0.022f * max(0f, abs(car.d) - 0.1f))).coerceIn(0.86f, 1f)
    val skillScale = if (car.isHuman) 1f else car.aiSkill
    val draftBoost = if (car.isDrafting) 1.085f else 1f

    val maxAllowedSpeed =
      when {
        car.fuel <= 0.01f -> EMPTY_LIMP_SPEED
        car.inPitLane -> PIT_SPEED_LIMIT
        else -> MAX_RACE_SPEED * car.fuelMix.powerMult * draftBoost * cornerPenalty * skillScale
      }

    when {
      car.brakeHeld -> {
        car.speed = max(0f, car.speed - BRAKE_RATE * dt)
      }
      car.throttleHeld -> {
        if (car.speed < maxAllowedSpeed) {
          val accel = if (car.fuel <= 0.01f) ACCEL_RATE * 0.4f else ACCEL_RATE * car.fuelMix.powerMult
          car.speed = min(maxAllowedSpeed, car.speed + accel * dt)
        } else {
          car.speed = max(maxAllowedSpeed, car.speed - COAST_DRAG * 1.6f * dt)
        }
      }
      else -> {
        car.speed = max(0f, car.speed - COAST_DRAG * dt)
      }
    }

    // Fuel burn physics (throttle + mix + drafting savings)
    if (car.fuel > 0f && car.speed > 0.02f) {
      val throttleLoad =
        when {
          car.brakeHeld -> 0.04f
          car.throttleHeld -> 1.0f
          else -> 0.14f // Coasting saves fuel dramatically!
        }
      val draftSavings = if (car.isDrafting) 0.75f else 1.0f
      val burnRate =
        BASE_FUEL_BURN_PER_SEC *
          settings.fuelMode.burnMultiplier *
          car.fuelMix.burnMult *
          throttleLoad *
          draftSavings
      car.fuel = max(0f, car.fuel - burnRate * dt)

      if (car.isHuman && !car.lowFuelAlerted && car.fuel <= 20f) {
        car.lowFuelAlerted = true
        events.add(NascarSoundEvent.LowFuelBeep)
      }
    }

    // Lateral steering across lanes
    val steerAuthority = (0.35f + 0.65f * (car.speed / MAX_RACE_SPEED).coerceIn(0f, 1f))
    val targetLatVel = car.steerInput * 1.45f * steerAuthority
    car.lateralVel += (targetLatVel - car.lateralVel) * min(1f, LATERAL_RESPONSE * 4f * dt)
    car.d += car.lateralVel * dt

    // Wall & pit-apron boundary constraints
    if (car.d > 0.90f) {
      if (car.isHuman && car.lateralVel > 0.25f && car.scrapeCooldownSec <= 0f) {
        screenShake = max(screenShake, 0.45f)
        car.scrapeCooldownSec = 0.28f
        spawnSparks(car.x, car.y, count = 7, isGold = true)
        events.add(NascarSoundEvent.WallScrape)
      }
      car.d = 0.90f
      car.lateralVel = min(0f, car.lateralVel)
      car.speed *= (1f - 0.25f * dt)
    }

    val minDAllowed =
      if (inPitZone && (car.inPitLane || track.isInPitEntryOrExitOpen(car.s))) {
        NascarGeometry.PIT_MIN_D
      } else {
        -0.90f
      }

    if (car.d < minDAllowed) {
      car.d = minDAllowed
      car.lateralVel = max(0f, car.lateralVel)
    } else if (
      car.d < -0.92f &&
        !track.isInPitEntryOrExitOpen(car.s) &&
        !car.inPitLane &&
        inPitZone
    ) {
      // Prevent jumping pit wall sideways outside pit entry/exit
      car.d = -0.92f
      car.lateralVel = max(0f, car.lateralVel)
    }

    // Advance progress s & detect Start/Finish lap crossing
    val prevS = car.s
    val ds = (car.speed * dt) / track.totalLength
    val nextRaw = prevS + ds
    if (nextRaw >= 1f && car.totalProgress > 0.15f) {
      car.s = nextRaw - 1f
      if (car.currentLapTimeSec > 2.0f) {
        if (car.bestLapTimeSec == 0f || car.currentLapTimeSec < car.bestLapTimeSec) {
          car.bestLapTimeSec = car.currentLapTimeSec
        }
      }
      car.currentLapTimeSec = 0f

      if (car.lap >= settings.totalLaps) {
        car.finished = true
        finishCounter += 1
        car.finishOrder = finishCounter
      } else {
        car.lap += 1
        if (car.isP1) {
          val isFinal = car.lap == settings.totalLaps
          lapBannerText = if (isFinal) "WHITE FLAG · FINAL LAP!" else "LAP ${car.lap} / ${settings.totalLaps}"
          lapBannerTimerSec = 1.6f
          events.add(NascarSoundEvent.LapComplete(isFinal))
        }
      }
    } else {
      car.s = OvalTrack.wrapS(nextRaw)
    }

    car.totalProgress =
      if (car.totalProgress < 0f && prevS > 0.5f && car.s > 0.5f) {
        -(1f - car.s)
      } else {
        (car.lap - 1) + car.s
      }

    syncCarWorldTransform(car)
  }

  private fun findCarAhead(car: CarState, maxDeltaS: Float): CarState? {
    var best: CarState? = null
    var bestDelta = maxDeltaS
    for (other in cars) {
      if (other.id == car.id) continue
      val delta = OvalTrack.wrapS(other.s - car.s)
      if (delta in 0.014f..bestDelta) {
        bestDelta = delta
        best = other
      }
    }
    return best
  }

  private fun resolveCarCollisions(events: MutableList<NascarSoundEvent>) {
    for (i in cars.indices) {
      for (j in i + 1 until cars.size) {
        val a = cars[i]
        val b = cars[j]
        if (a.isRefueling || b.isRefueling) continue
        val ds = signedDeltaS(a.s, b.s)
        val dd = b.d - a.d
        if (abs(ds) < 0.017f && abs(dd) < 0.24f) {
          val pushD = if (dd >= 0f) 0.12f else -0.12f
          a.d = (a.d - pushD).coerceIn(-1.45f, 0.90f)
          b.d = (b.d + pushD).coerceIn(-1.45f, 0.90f)
          if ((a.isHuman || b.isHuman) && a.scrapeCooldownSec <= 0f) {
            a.scrapeCooldownSec = 0.35f
            b.scrapeCooldownSec = 0.35f
            spawnSparks((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f, count = 6, isGold = false)
            events.add(NascarSoundEvent.WallScrape)
          }
        }
      }
    }
  }

  private fun signedDeltaS(fromS: Float, toS: Float): Float {
    var d = toS - fromS
    if (d > 0.5f) d -= 1f
    if (d < -0.5f) d += 1f
    return d
  }

  private fun syncCarWorldTransform(car: CarState) {
    val (wx, wy) = track.worldPosition(car.s, car.d)
    car.x = wx
    car.y = wy
    val sample = track.sampleAt(car.s)
    val baseHeading = atan2(sample.tx, -sample.ty)
    val yawOffset = (car.steerInput * 0.16f + car.lateralVel * 0.10f).coerceIn(-0.34f, 0.34f)
    car.angleRad = baseHeading + yawOffset
  }

  private fun spawnSparks(cx: Float, cy: Float, count: Int, isGold: Boolean) {
    repeat(count) {
      val ang = Random.nextFloat() * 2f * PI.toFloat()
      val spd = 0.14f + Random.nextFloat() * 0.38f
      val life = 0.18f + Random.nextFloat() * 0.22f
      sparks.add(
        SparkParticle(
          x = cx,
          y = cy,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd,
          life = life,
          maxLife = life,
          isGold = isGold,
        )
      )
    }
  }

  private fun updateSparks(dt: Float) {
    val it = sparks.iterator()
    while (it.hasNext()) {
      val sp = it.next()
      sp.x += sp.vx * dt
      sp.y += sp.vy * dt
      sp.vx *= 0.92f
      sp.vy *= 0.92f
      sp.life -= dt
      if (sp.life <= 0f) it.remove()
    }
  }

  private fun updateMetrics() {
    val sorted =
      cars.sortedWith(
        compareBy<CarState> { if (it.finished) 0 else 1 }
          .thenBy { if (it.finished) it.finishOrder else 0 }
          .thenByDescending { it.totalProgress }
      )
    val p1 = p1Car()
    val p2 = p2CarOrNull()
    val p1Pos = sorted.indexOfFirst { it.id == 1 } + 1
    val p2Pos = if (p2 != null) sorted.indexOfFirst { it.id == 2 } + 1 else 2
    val leader = sorted.first()

    metrics =
      metrics.copy(
        p1Pos = p1Pos.coerceAtLeast(1),
        p2Pos = p2Pos.coerceAtLeast(1),
        totalCars = cars.size,
        p1Lap = p1.lap,
        p2Lap = p2?.lap ?: 1,
        p1PitStops = p1.pitStops,
        p2PitStops = p2?.pitStops ?: 0,
        p1BestLapSec = p1.bestLapTimeSec,
        p2BestLapSec = p2?.bestLapTimeSec ?: 0f,
        leaderLap = leader.lap,
        winnerId = leader.id,
      )
  }

  fun standings(): List<CarState> =
    cars.sortedWith(
      compareBy<CarState> { if (it.finished) 0 else 1 }
        .thenBy { if (it.finished) it.finishOrder else 0 }
        .thenByDescending { it.totalProgress }
    )

  fun snapshot(): NascarSnapshot =
    NascarSnapshot(
      cars = cars.map { it.copy() },
      sparks = sparks.map { it.copy() },
      metrics = metrics,
      screenShake = screenShake,
      lapBannerText = lapBannerText,
      lapBannerTimerSec = lapBannerTimerSec,
    )
}
