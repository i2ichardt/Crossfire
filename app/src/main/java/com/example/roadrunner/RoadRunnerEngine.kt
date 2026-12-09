package com.example.roadrunner

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.RoadRunnerSettings
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

class RoadRunnerEngine(initialSettings: RoadRunnerSettings = RoadRunnerSettings()) {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val START_X = 0.50f
    const val START_Y = 0.72f
    const val START_SPOT_RADIUS = 0.115f
    const val FINGER_RADIUS = 0.030f
    private const val ARMING_DURATION_SEC = 1.25f
    private const val ROUND_OVER_DURATION_SEC = 2.1f
  }

  private var settings: RoadRunnerSettings = initialSettings
  private var snapshotState = RoadRunnerSnapshot()
  val snapshot: RoadRunnerSnapshot
    get() = snapshotState

  private var armingTimerSec = 0f
  private var roundOverTimerSec = 0f
  private var roadDistance = 0f
  private var seedPhase = 0f
  private var nextObstacleS = 1.65f
  private var nextObstacleId = 1
  private val activeObstacles = ArrayList<RoadObstacle>(16)
  private val passedObstacleIds = HashSet<Int>()
  private var rng = Random(42)

  private var cpuMistakeTimer = 0f

  init {
    resetMatch(initialSettings)
  }

  fun resetMatch(newSettings: RoadRunnerSettings) {
    settings = newSettings
    val winsNeeded = (newSettings.targetRounds / 2) + 1
    snapshotState =
      RoadRunnerSnapshot(
        phase = RoadPhase.WAITING_FOR_START,
        roundsToWin = winsNeeded,
        currentRound = 1,
        roadHalfWidth = newSettings.courseId.roadHalfWidth,
        currentSpeed = newSettings.courseId.baseSpeed,
      )
    prepareRound(roundNumber = 1, p1Score = 0, p2Score = 0, bestSec = 0f)
  }

  fun updateLiveSettings(newSettings: RoadRunnerSettings) {
    settings = newSettings
  }

  private fun prepareRound(roundNumber: Int, p1Score: Int, p2Score: Int, bestSec: Float) {
    armingTimerSec = 0f
    roundOverTimerSec = 0f
    roadDistance = 0f
    rng = Random(System.nanoTime().toInt() xor (roundNumber * 7919))
    seedPhase = rng.nextFloat() * (2f * PI.toFloat())
    nextObstacleS = 1.65f
    nextObstacleId = 1
    activeObstacles.clear()
    passedObstacleIds.clear()
    cpuMistakeTimer = 0f
    snapshotState =
      RoadRunnerSnapshot(
        phase = RoadPhase.WAITING_FOR_START,
        p1Score = p1Score,
        p2Score = p2Score,
        roundsToWin = (settings.targetRounds / 2) + 1,
        currentRound = roundNumber,
        armingProgress = 0f,
        roundElapsedSec = 0f,
        bestSurvivalSec = bestSec,
        currentSpeed = settings.courseId.baseSpeed,
        roadDistance = 0f,
        roadHalfWidth = settings.courseId.roadHalfWidth,
        p1Holding = false,
        p2Holding = false,
        p1OnStartSpot = false,
        p2OnStartSpot = false,
        p1X = START_X,
        p1Y = START_Y,
        p2X = START_X,
        p2Y = START_Y,
        p1CenterPath = buildCenterPath(),
        obstacles = emptyList(),
      )
  }

  fun setPlayerTouch(
    isP1: Boolean,
    holding: Boolean,
    normX: Float,
    normY: Float,
    events: MutableList<RoadRunnerSoundEvent>,
  ) {
    val cx = normX.coerceIn(0f, 1f)
    val cy = normY.coerceIn(0f, 1f)
    val onSpot = holding && hypot(cx - START_X, cy - START_Y) <= START_SPOT_RADIUS

    val prevOnSpot = if (isP1) snapshotState.p1OnStartSpot else snapshotState.p2OnStartSpot
    if (snapshotState.phase == RoadPhase.WAITING_FOR_START && onSpot && !prevOnSpot) {
      events.add(RoadRunnerSoundEvent.SpotLocked)
    }

    snapshotState =
      if (isP1) {
        snapshotState.copy(
          p1Holding = holding,
          p1OnStartSpot = onSpot,
          p1X = if (holding) cx else snapshotState.p1X,
          p1Y = if (holding) cy else snapshotState.p1Y,
        )
      } else {
        snapshotState.copy(
          p2Holding = holding,
          p2OnStartSpot = onSpot,
          p2X = if (holding) cx else snapshotState.p2X,
          p2Y = if (holding) cy else snapshotState.p2Y,
        )
      }

    // Immediate elimination if player lifts their finger during RACING
    if (snapshotState.phase == RoadPhase.RACING && !holding) {
      val label = if (isP1) "P1" else "P2"
      triggerRoundLoss(
        loserIsP1 = isP1,
        reason = "$label LIFTED FINGER!",
        crashX = if (isP1) snapshotState.p1X else snapshotState.p2X,
        crashY = if (isP1) snapshotState.p1Y else snapshotState.p2Y,
        events = events,
      )
    }
  }

  fun roadCenterX(worldS: Float): Float {
    val course = settings.courseId
    if (worldS <= 1.05f) return 0.50f
    val blend = ((worldS - 1.05f) / 0.85f).coerceIn(0f, 1f)
    val smooth = blend * blend * (3f - 2f * blend)
    val d = worldS - 1.05f
    val wave = sin(d * 2.15f + seedPhase) * 0.68f + sin(d * 4.10f + seedPhase * 1.7f) * 0.32f
    val margin = course.roadHalfWidth + 0.055f
    return (0.50f + smooth * wave * course.curveAmp).coerceIn(margin, 1f - margin)
  }

  private fun buildCenterPath(): List<Pair<Float, Float>> {
    val steps = 36
    val pts = ArrayList<Pair<Float, Float>>(steps + 1)
    for (i in 0..steps) {
      val y = i.toFloat() / steps.toFloat()
      val s = roadDistance + (1f - y)
      pts.add(roadCenterX(s) to y)
    }
    return pts
  }

  private fun spawnObstaclesAhead() {
    val horizonS = roadDistance + 1.45f
    val course = settings.courseId
    while (nextObstacleS <= horizonS) {
      val kindRoll = rng.nextFloat()
      val kind =
        when {
          kindRoll < 0.45f -> RoadObstacleKind.CONE
          kindRoll < 0.80f -> RoadObstacleKind.BARRIER
          else -> RoadObstacleKind.SPIKE
        }
      val radius =
        when (kind) {
          RoadObstacleKind.CONE -> 0.033f
          RoadObstacleKind.BARRIER -> 0.042f
          RoadObstacleKind.SPIKE -> 0.038f
        }
      // Pick left, center, or right lane offset so at least one side always remains wide open
      val laneChoices = floatArrayOf(-0.62f, -0.22f, 0.22f, 0.62f)
      val offsetRatio = laneChoices[rng.nextInt(laneChoices.size)]
      activeObstacles.add(
        RoadObstacle(
          id = nextObstacleId++,
          s = nextObstacleS,
          laneOffsetRatio = offsetRatio,
          kind = kind,
          radius = radius,
        )
      )
      val gapJitter = (rng.nextFloat() - 0.5f) * 0.18f
      nextObstacleS += (course.obstacleGap + gapJitter).coerceAtLeast(0.52f)
    }
  }

  private fun buildObstacleRenders(): List<RoadObstacleRender> {
    val hw = settings.courseId.roadHalfWidth
    val renders = ArrayList<RoadObstacleRender>(activeObstacles.size)
    for (obs in activeObstacles) {
      val y = 1f - (obs.s - roadDistance)
      if (y in -0.15f..1.15f) {
        val x = roadCenterX(obs.s) + obs.laneOffsetRatio * hw
        renders.add(
          RoadObstacleRender(
            id = obs.id,
            x = x,
            y = y,
            radius = obs.radius,
            kind = obs.kind,
          )
        )
      }
    }
    return renders
  }

  /**
   * Advances simulation by `dt` seconds. Returns true if match-winning score is reached.
   */
  fun step(dt: Float, events: MutableList<RoadRunnerSoundEvent>): Boolean {
    // In 1P mode, CPU auto-locks onto its starting spot whenever P1 does
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      when (snapshotState.phase) {
        RoadPhase.WAITING_FOR_START, RoadPhase.ARMING -> {
          val cpuReady = snapshotState.p1OnStartSpot
          if (snapshotState.p2Holding != cpuReady || snapshotState.p2OnStartSpot != cpuReady) {
            snapshotState =
              snapshotState.copy(
                p2Holding = cpuReady,
                p2OnStartSpot = cpuReady,
                p2X = START_X,
                p2Y = START_Y,
              )
          }
        }
        RoadPhase.RACING -> stepCpuSteer(dt)
        RoadPhase.ROUND_OVER -> Unit
      }
    }

    when (snapshotState.phase) {
      RoadPhase.WAITING_FOR_START -> {
        if (snapshotState.p1OnStartSpot && snapshotState.p2OnStartSpot) {
          armingTimerSec = 0f
          snapshotState = snapshotState.copy(phase = RoadPhase.ARMING, armingProgress = 0f)
        }
      }

      RoadPhase.ARMING -> {
        if (!snapshotState.p1OnStartSpot || !snapshotState.p2OnStartSpot) {
          armingTimerSec = 0f
          snapshotState = snapshotState.copy(phase = RoadPhase.WAITING_FOR_START, armingProgress = 0f)
        } else {
          armingTimerSec += dt
          val prog = (armingTimerSec / ARMING_DURATION_SEC).coerceIn(0f, 1f)
          snapshotState = snapshotState.copy(armingProgress = prog)
          if (armingTimerSec >= ARMING_DURATION_SEC) {
            events.add(RoadRunnerSoundEvent.StartHorn)
            snapshotState =
              snapshotState.copy(
                phase = RoadPhase.RACING,
                armingProgress = 1f,
                roundElapsedSec = 0f,
              )
          }
        }
      }

      RoadPhase.RACING -> {
        val elapsed = snapshotState.roundElapsedSec + dt
        val course = settings.courseId
        val speed = (course.baseSpeed + elapsed * course.speedRamp).coerceAtMost(course.baseSpeed * 2.15f)
        roadDistance += speed * dt
        spawnObstaclesAhead()

        // Clean up off-screen obstacles and chime when player clears one
        val it = activeObstacles.iterator()
        while (it.hasNext()) {
          val obs = it.next()
          val oy = 1f - (obs.s - roadDistance)
          if (oy > snapshotState.p1Y + 0.08f && !passedObstacleIds.contains(obs.id)) {
            passedObstacleIds.add(obs.id)
            events.add(RoadRunnerSoundEvent.PassedObstacle)
          }
          if (oy > 1.25f) {
            it.remove()
          }
        }

        val renders = buildObstacleRenders()
        val path = buildCenterPath()
        val best = max(snapshotState.bestSurvivalSec, elapsed)

        snapshotState =
          snapshotState.copy(
            roundElapsedSec = elapsed,
            bestSurvivalSec = best,
            currentSpeed = speed,
            roadDistance = roadDistance,
            roadHalfWidth = course.roadHalfWidth,
            p1CenterPath = path,
            obstacles = renders,
          )

        val p1Failure = evaluateFailure(isP1 = true, renders = renders)
        val p2Failure = evaluateFailure(isP1 = false, renders = renders)

        when {
          p1Failure != null && p2Failure == null -> {
            triggerRoundLoss(
              loserIsP1 = true,
              reason = "P1 $p1Failure",
              crashX = snapshotState.p1X,
              crashY = snapshotState.p1Y,
              events = events,
            )
          }
          p2Failure != null && p1Failure == null -> {
            val label = if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) "P2" else "CPU"
            triggerRoundLoss(
              loserIsP1 = false,
              reason = "$label $p2Failure",
              crashX = snapshotState.p2X,
              crashY = snapshotState.p2Y,
              events = events,
            )
          }
          p1Failure != null && p2Failure != null -> {
            triggerRoundLoss(
              loserIsP1 = true,
              reason = "DOUBLE CRASH!",
              crashX = snapshotState.p1X,
              crashY = snapshotState.p1Y,
              events = events,
            )
          }
        }
      }

      RoadPhase.ROUND_OVER -> {
        roundOverTimerSec -= dt
        val flash = (roundOverTimerSec / ROUND_OVER_DURATION_SEC).coerceIn(0f, 1f)
        snapshotState = snapshotState.copy(crashFlashAlpha = flash)
        if (roundOverTimerSec <= 0f) {
          if (snapshotState.p1Score >= snapshotState.roundsToWin || snapshotState.p2Score >= snapshotState.roundsToWin) {
            return true
          }
          prepareRound(
            roundNumber = snapshotState.currentRound + 1,
            p1Score = snapshotState.p1Score,
            p2Score = snapshotState.p2Score,
            bestSec = snapshotState.bestSurvivalSec,
          )
        }
      }
    }
    return false
  }

  private fun stepCpuSteer(dt: Float) {
    val hw = settings.courseId.roadHalfWidth
    val cpuY = START_Y
    val sAtCpu = roadDistance + (1f - cpuY)
    val roadX = roadCenterX(sAtCpu)

    // Find closest ahead obstacle on CPU's track
    var dodgeOffset = 0f
    var closestDist = Float.MAX_VALUE
    for (obs in activeObstacles) {
      val oy = 1f - (obs.s - roadDistance)
      if (oy in 0.32f..(cpuY + 0.04f)) {
        val dist = cpuY - oy
        if (dist < closestDist) {
          closestDist = dist
          val ox = roadCenterX(obs.s) + obs.laneOffsetRatio * hw
          if (abs(ox - snapshotState.p2X) < obs.radius + FINGER_RADIUS + 0.045f) {
            dodgeOffset = if (obs.laneOffsetRatio >= 0f) -hw * 0.56f else hw * 0.56f
          }
        }
      }
    }

    cpuMistakeTimer += dt
    val (steerRate, wanderAmp, slipStartSec) =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> Triple(3.2f, 0.046f, 9.5f)
        CpuDifficulty.CHALLENGER -> Triple(5.5f, 0.020f, 17.0f)
        CpuDifficulty.ACE -> Triple(8.4f, 0.007f, 28.0f)
      }

    // Gradual fatigue drift after slipStartSec so CPU can be outlasted fairly
    val fatigue = ((snapshotState.roundElapsedSec - slipStartSec) * 0.015f).coerceAtLeast(0f)
    val wander = sin(cpuMistakeTimer * 3.7f) * (wanderAmp + fatigue)
    val targetX = roadX + dodgeOffset + wander
    val newX = (snapshotState.p2X + (targetX - snapshotState.p2X) * (steerRate * dt).coerceAtMost(1f)).coerceIn(0f, 1f)
    snapshotState = snapshotState.copy(p2Holding = true, p2X = newX, p2Y = cpuY)
  }

  private fun evaluateFailure(isP1: Boolean, renders: List<RoadObstacleRender>): String? {
    val holding = if (isP1) snapshotState.p1Holding else snapshotState.p2Holding
    if (!holding) return "LIFTED FINGER!"

    val px = if (isP1) snapshotState.p1X else snapshotState.p2X
    val py = if (isP1) snapshotState.p1Y else snapshotState.p2Y
    val s = roadDistance + (1f - py)
    val cx = roadCenterX(s)
    val hw = settings.courseId.roadHalfWidth

    if (abs(px - cx) > hw + 0.006f) {
      return "RAN OFF ROAD!"
    }

    for (obs in renders) {
      if (hypot(px - obs.x, py - obs.y) < FINGER_RADIUS + obs.radius) {
        return "HIT OBSTACLE!"
      }
    }
    return null
  }

  private fun triggerRoundLoss(
    loserIsP1: Boolean,
    reason: String,
    crashX: Float,
    crashY: Float,
    events: MutableList<RoadRunnerSoundEvent>,
  ) {
    val winnerIsP1 = !loserIsP1
    val newP1 = if (winnerIsP1) snapshotState.p1Score + 1 else snapshotState.p1Score
    val newP2 = if (!winnerIsP1) snapshotState.p2Score + 1 else snapshotState.p2Score
    roundOverTimerSec = ROUND_OVER_DURATION_SEC
    snapshotState =
      snapshotState.copy(
        phase = RoadPhase.ROUND_OVER,
        p1Score = newP1,
        p2Score = newP2,
        lastRoundWinnerIsP1 = winnerIsP1,
        lastCrashReason = reason,
        crashX = crashX,
        crashY = crashY,
        crashFlashAlpha = 1f,
      )
    events.add(RoadRunnerSoundEvent.Crashed)
  }
}
