package com.example.skeeball

import com.example.model.GameMode
import com.example.model.SkeeballSettings
import com.example.model.SkeeballVariant
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

sealed class SkeeballSoundEvent {
  data object BALL_LAUNCH : SkeeballSoundEvent()
  data object RIM_CLACK : SkeeballSoundEvent()
  data object RAIL_BOUNCE : SkeeballSoundEvent()
  data class SCORE(val points: Int, val isP1: Boolean) : SkeeballSoundEvent()
}

data class SkeeballHole(
  val id: Int,
  val x: Float, // 0..1 lane width
  val y: Float, // 0..1.50 lane height (target zone is 0.08..0.60)
  val radius: Float,
  val points: Int,
  val isCornerJackpot: Boolean = false,
)

data class SkeeballPopup(
  val x: Float,
  val y: Float,
  val text: String,
  val isJackpot: Boolean,
  val alpha: Float,
)

data class SkeeballLaneSnapshot(
  val score: Int = 0,
  val ballsLeft: Int = 9,
  val ballsRolled: Int = 0,
  val hundredPockets: Int = 0,
  val ballX: Float = 0.50f,
  val ballY: Float = 1.34f,
  val ballZ: Float = 0f, // 0 = on wood ramp, >0 = airborne arc over jump lip
  val ballRolling: Boolean = false,
  val lastHitHoleId: Int = -1,
  val lastHitFlash: Float = 0f,
  val lastScoreText: String = "",
  val popup: SkeeballPopup? = null,
)

data class SkeeballSnapshot(
  val p1: SkeeballLaneSnapshot = SkeeballLaneSnapshot(),
  val p2: SkeeballLaneSnapshot = SkeeballLaneSnapshot(),
  val activePlayerIsP1: Boolean = true,
  val volleyBallsLeft: Int = 3,
  val timeRemainingSec: Float = 45f,
  val isTimedBlitz: Boolean = false,
  val isSplitRace: Boolean = false,
  val turnPauseActive: Boolean = false,
  val statusBanner: String = "PLAYER 1 · ROLL!",
  val winnerIsP1: Boolean? = null,
  val matchEndedTie: Boolean = false,
)

private class MutableLane(val isP1: Boolean) {
  var score = 0
  var ballsLeft = 9
  var ballsRolled = 0
  var hundredPockets = 0
  var ballX = 0.50f
  var ballY = SkeeballEngine.LAUNCH_Y
  var ballZ = 0f
  var vx = 0f
  var vy = 0f
  var vz = 0f
  var rolling = false
  var airborne = false
  var settledTimer = 0f
  var lastHitHoleId = -1
  var lastHitFlash = 0f
  var lastScoreText = ""
  var popupX = 0.5f
  var popupY = 0.35f
  var popupText = ""
  var popupJackpot = false
  var popupTimer = 0f

  fun reset(totalBalls: Int) {
    score = 0
    ballsLeft = totalBalls
    ballsRolled = 0
    hundredPockets = 0
    resetBall()
    lastHitHoleId = -1
    lastHitFlash = 0f
    lastScoreText = ""
    popupTimer = 0f
  }

  fun resetBall() {
    ballX = 0.50f
    ballY = SkeeballEngine.LAUNCH_Y
    ballZ = 0f
    vx = 0f
    vy = 0f
    vz = 0f
    rolling = false
    airborne = false
    settledTimer = 0f
  }

  fun toSnapshot(): SkeeballLaneSnapshot =
    SkeeballLaneSnapshot(
      score = score,
      ballsLeft = ballsLeft,
      ballsRolled = ballsRolled,
      hundredPockets = hundredPockets,
      ballX = ballX,
      ballY = ballY,
      ballZ = ballZ,
      ballRolling = rolling,
      lastHitHoleId = lastHitHoleId,
      lastHitFlash = lastHitFlash,
      lastScoreText = lastScoreText,
      popup =
        if (popupTimer > 0f) {
          SkeeballPopup(popupX, popupY - (1f - popupTimer) * 0.08f, popupText, popupJackpot, popupTimer.coerceIn(0f, 1f))
        } else {
          null
        },
    )
}

class SkeeballEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val LANE_W = 1.0f
    const val LANE_H = 1.50f
    const val RAIL_L = 0.11f
    const val RAIL_R = 0.89f
    const val RAMP_LIP_Y = 0.72f
    const val LAUNCH_Y = 1.34f
    const val BALL_R = 0.036f
    const val MIN_LAUNCH_SPEED = 0.95f
    const val MAX_LAUNCH_SPEED = 2.65f
    const val VOLLEY_SIZE = 3

    // Classic Boardwalk Skeeball scoring holes (top-left & top-right 100s + center column 50/40/30/20/10)
    val HOLES: List<SkeeballHole> = listOf(
      SkeeballHole(id = 1001, x = 0.23f, y = 0.17f, radius = 0.062f, points = 100, isCornerJackpot = true),
      SkeeballHole(id = 1002, x = 0.77f, y = 0.17f, radius = 0.062f, points = 100, isCornerJackpot = true),
      SkeeballHole(id = 50, x = 0.50f, y = 0.19f, radius = 0.066f, points = 50),
      SkeeballHole(id = 40, x = 0.50f, y = 0.30f, radius = 0.074f, points = 40),
      SkeeballHole(id = 30, x = 0.50f, y = 0.42f, radius = 0.084f, points = 30),
      SkeeballHole(id = 20, x = 0.50f, y = 0.54f, radius = 0.094f, points = 20),
      SkeeballHole(id = 10, x = 0.50f, y = 0.64f, radius = 0.250f, points = 10),
    )
  }

  private var settings = SkeeballSettings()
  private var rng = Random(1L)

  private val p1 = MutableLane(isP1 = true)
  private val p2 = MutableLane(isP1 = false)

  private var activePlayerIsP1 = true
  private var volleyBallsLeft = VOLLEY_SIZE
  private var timeRemainingSec = 45f
  private var turnPauseTimer = 0f
  private var cpuCooldownP2 = 0.7f
  private var statusBanner = "PLAYER 1 · ROLL!"
  private var winnerIsP1: Boolean? = null
  private var matchEndedTie = false

  var snapshot: SkeeballSnapshot = SkeeballSnapshot()
    private set

  init {
    resetMatch(SkeeballSettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: SkeeballSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: SkeeballSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    val balls = settings.format.ballsPerPlayer
    p1.reset(balls)
    p2.reset(balls)
    activePlayerIsP1 = true
    volleyBallsLeft = min(VOLLEY_SIZE, balls)
    timeRemainingSec = settings.format.timeLimitSec.toFloat()
    turnPauseTimer = 0f
    cpuCooldownP2 = settings.cpuDifficulty.lerp(1.15f, 0.52f)
    winnerIsP1 = null
    matchEndedTie = false
    statusBanner =
      if (isSplitRace()) {
        if (settings.format.isTimedBlitz) "45s SKEEBALL BLITZ · ROLL!" else "HEAD-TO-HEAD · ROLL!"
      } else {
        "PLAYER 1 · 3 BALLS THIS TURN"
      }
    snapshot = buildSnapshot()
  }

  private fun isSplitRace(): Boolean =
    settings.variant == SkeeballVariant.SPLIT_RACE || settings.format.isTimedBlitz

  fun setLaunchX(isP1: Boolean, xNorm: Float) {
    if (winnerIsP1 != null || matchEndedTie) return
    if (!isSplitRace() && (activePlayerIsP1 != isP1 || turnPauseTimer > 0f)) return
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    val lane = if (isP1) p1 else p2
    if (lane.rolling) return
    lane.ballX = xNorm.coerceIn(RAIL_L + BALL_R + 0.02f, RAIL_R - BALL_R - 0.02f)
    snapshot = buildSnapshot()
  }

  fun launchBall(
    isP1: Boolean,
    dirX: Float,
    dirY: Float,
    power01: Float,
    startXNorm: Float? = null,
    outEvents: MutableList<SkeeballSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return false
    if (!isSplitRace() && (activePlayerIsP1 != isP1 || turnPauseTimer > 0f)) return false
    if (!isP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return false
    val lane = if (isP1) p1 else p2
    if (lane.rolling) return false
    if (!settings.format.isTimedBlitz && lane.ballsLeft <= 0) return false
    if (startXNorm != null) {
      lane.ballX = startXNorm.coerceIn(RAIL_L + BALL_R + 0.02f, RAIL_R - BALL_R - 0.02f)
    }
    return executeLaunch(lane, dirX, dirY, power01, outEvents)
  }

  private fun executeLaunch(
    lane: MutableLane,
    dirX: Float,
    dirY: Float,
    power01: Float,
    outEvents: MutableList<SkeeballSoundEvent>,
  ): Boolean {
    val safeDy = if (dirY > -0.25f) -0.60f else dirY
    val mag = hypot(dirX, safeDy)
    if (mag < 0.001f) return false
    val pwr = power01.coerceIn(0f, 1f)
    if (pwr < 0.08f) return false

    val nx = (dirX / mag).coerceIn(-0.62f, 0.62f)
    val ny = -kotlin.math.sqrt(max(0.08f, 1f - nx * nx))
    val spd = MIN_LAUNCH_SPEED + (MAX_LAUNCH_SPEED - MIN_LAUNCH_SPEED) * pwr

    lane.ballY = LAUNCH_Y
    lane.ballZ = 0f
    lane.vx = nx * spd
    lane.vy = ny * spd
    lane.vz = 0f
    lane.rolling = true
    lane.airborne = false
    lane.settledTimer = 0f
    if (!settings.format.isTimedBlitz) {
      lane.ballsLeft = (lane.ballsLeft - 1).coerceAtLeast(0)
    }
    lane.ballsRolled++
    outEvents.add(SkeeballSoundEvent.BALL_LAUNCH)
    snapshot = buildSnapshot()
    return true
  }

  fun step(dt: Float, outEvents: MutableList<SkeeballSoundEvent>): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return true

    // Decay popups and flashes
    for (lane in listOf(p1, p2)) {
      if (lane.lastHitFlash > 0f) lane.lastHitFlash = (lane.lastHitFlash - dt * 2.2f).coerceAtLeast(0f)
      if (lane.popupTimer > 0f) lane.popupTimer = (lane.popupTimer - dt * 1.15f).coerceAtLeast(0f)
    }

    if (settings.format.isTimedBlitz) {
      timeRemainingSec = (timeRemainingSec - dt).coerceAtLeast(0f)
      if (timeRemainingSec <= 0f && !p1.rolling && !p2.rolling) {
        finishMatch()
        snapshot = buildSnapshot()
        return true
      }
    }

    if (!isSplitRace() && turnPauseTimer > 0f) {
      turnPauseTimer -= dt
      if (turnPauseTimer <= 0f) {
        advanceTurnAfterPause()
      }
      snapshot = buildSnapshot()
      return winnerIsP1 != null || matchEndedTie
    }

    // Step rolling balls
    val p1Scored = if (p1.rolling) stepLaneBall(p1, dt, outEvents) else false
    val p2Scored = if (p2.rolling) stepLaneBall(p2, dt, outEvents) else false

    if (isSplitRace()) {
      // CPU rolls continuously in Split Race
      if (settings.gameMode == GameMode.ONE_PLAYER_CPU && !p2.rolling && (settings.format.isTimedBlitz || p2.ballsLeft > 0)) {
        if (!settings.format.isTimedBlitz || timeRemainingSec > 0.3f) {
          cpuCooldownP2 -= dt
          if (cpuCooldownP2 <= 0f) {
            performCpuRoll(p2, outEvents)
            cpuCooldownP2 = settings.cpuDifficulty.lerp(1.25f, 0.42f) + rng.nextFloat() * 0.25f
          }
        }
      }
      if (!settings.format.isTimedBlitz && p1.ballsLeft <= 0 && p2.ballsLeft <= 0 && !p1.rolling && !p2.rolling) {
        finishMatch()
      }
    } else {
      // Turn-based full-screen flip mode
      if (p1Scored || p2Scored) {
        handleTurnBallComplete()
      } else if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU && !p2.rolling && turnPauseTimer <= 0f) {
        cpuCooldownP2 -= dt
        if (cpuCooldownP2 <= 0f) {
          performCpuRoll(p2, outEvents)
          cpuCooldownP2 = settings.cpuDifficulty.lerp(0.90f, 0.38f)
        }
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null || matchEndedTie
  }

  private fun stepLaneBall(lane: MutableLane, dt: Float, outEvents: MutableList<SkeeballSoundEvent>): Boolean {
    val subSteps = 2
    val sdt = dt / subSteps

    for (s in 0 until subSteps) {
      // Friction on ramp vs airborne flight over jump lip
      if (!lane.airborne) {
        lane.ballX += lane.vx * sdt
        lane.ballY += lane.vy * sdt
        // Slight uphill gravity slows ball on wooden ramp
        lane.vy += 0.38f * sdt

        // Wooden side rail bank bounces (allows trick shots into 100-pt corner pockets!)
        if (lane.ballX < RAIL_L + BALL_R) {
          lane.ballX = RAIL_L + BALL_R
          lane.vx = abs(lane.vx) * 0.82f
          outEvents.add(SkeeballSoundEvent.RAIL_BOUNCE)
        } else if (lane.ballX > RAIL_R - BALL_R) {
          lane.ballX = RAIL_R - BALL_R
          lane.vx = -abs(lane.vx) * 0.82f
          outEvents.add(SkeeballSoundEvent.RAIL_BOUNCE)
        }

        // Did ball stall before reaching the ramp lip?
        if (lane.vy >= -0.05f && lane.ballY > RAMP_LIP_Y) {
          // Rolled short -> gutter/trough 0 pts
          scoreLaneBall(lane, points = 0, holeId = -1, outEvents = outEvents)
          return true
        }

        // Crossed the curved launch ramp lip -> launch airborne into the target ring deck!
        if (lane.ballY <= RAMP_LIP_Y) {
          lane.airborne = true
          val launchSpd = abs(lane.vy)
          // Launch vertical arc scaled by speed so faster throws reach upper 50/100 pockets!
          lane.vz = (0.72f + launchSpd * 0.56f).coerceIn(0.68f, 2.05f)
          lane.vy *= 0.62f
          lane.vx *= 0.86f
        }
      } else {
        lane.ballX += lane.vx * sdt
        lane.ballY += lane.vy * sdt
        lane.ballZ += lane.vz * sdt
        lane.vz -= 2.95f * sdt

        // Target cabinet side & backstop walls
        if (lane.ballX < RAIL_L + BALL_R) {
          lane.ballX = RAIL_L + BALL_R
          lane.vx = abs(lane.vx) * 0.65f
          outEvents.add(SkeeballSoundEvent.RAIL_BOUNCE)
        } else if (lane.ballX > RAIL_R - BALL_R) {
          lane.ballX = RAIL_R - BALL_R
          lane.vx = -abs(lane.vx) * 0.65f
          outEvents.add(SkeeballSoundEvent.RAIL_BOUNCE)
        }
        if (lane.ballY < 0.08f) {
          lane.ballY = 0.08f
          lane.vy = abs(lane.vy) * 0.45f
          outEvents.add(SkeeballSoundEvent.RIM_CLACK)
        }

        // Ball lands on target board (z <= 0)
        if (lane.ballZ <= 0f) {
          lane.ballZ = 0f
          // Check high-value scoring holes first (100, 50, 40, 30, 20) then 10-pt outer catch ring
          val scoredHole = findHoleAt(lane.ballX, lane.ballY)
          if (scoredHole != null) {
            scoreLaneBall(lane, scoredHole.points, scoredHole.id, outEvents)
            return true
          }

          // Clipped a raised ring rim — brief realistic bounce before settling into nearest cup!
          if (abs(lane.vz) > 0.32f && lane.settledTimer < 0.35f) {
            lane.vz = abs(lane.vz) * 0.42f
            lane.vx *= 0.62f
            lane.vy = (lane.vy * 0.55f + 0.14f)
            lane.settledTimer += 0.14f
            outEvents.add(SkeeballSoundEvent.RIM_CLACK)
          } else {
            // Settles into outer 10-point trough
            val pts = if (lane.ballY <= RAMP_LIP_Y + 0.04f) 10 else 0
            scoreLaneBall(lane, pts, if (pts == 10) 10 else -1, outEvents)
            return true
          }
        }
      }
    }
    return false
  }

  private fun findHoleAt(x: Float, y: Float): SkeeballHole? {
    // Check specific inner holes first (100s, 50, 40, 30, 20)
    for (h in HOLES) {
      if (h.points == 10) continue
      val d = hypot(x - h.x, y - h.y)
      if (d <= h.radius * 0.92f) return h
    }
    // Outer 10-point bowl covers lower target board
    if (y in 0.10f..RAMP_LIP_Y) return HOLES.last()
    return null
  }

  private fun scoreLaneBall(
    lane: MutableLane,
    points: Int,
    holeId: Int,
    outEvents: MutableList<SkeeballSoundEvent>,
  ) {
    lane.score += points
    if (points == 100) lane.hundredPockets++
    lane.lastHitHoleId = holeId
    lane.lastHitFlash = 1f
    lane.lastScoreText = if (points > 0) "+$points" else "SHORT!"
    lane.popupX = lane.ballX
    lane.popupY = lane.ballY.coerceIn(0.14f, 0.78f)
    lane.popupText = if (points == 100) "JACKPOT +100!" else if (points > 0) "+$points PTS" else "MISS"
    lane.popupJackpot = points >= 50
    lane.popupTimer = 1f
    lane.resetBall()
    outEvents.add(SkeeballSoundEvent.SCORE(points, lane.isP1))
    if (!isSplitRace()) {
      val label = if (lane.isP1) "PLAYER 1" else oppLabel()
      statusBanner = if (points == 100) "$label · 100 PT JACKPOT!" else if (points > 0) "$label SCORED +$points!" else "$label · SHORT ROLL"
    }
  }

  private fun handleTurnBallComplete() {
    volleyBallsLeft--
    val activeLane = if (activePlayerIsP1) p1 else p2
    if (p1.ballsLeft <= 0 && p2.ballsLeft <= 0) {
      turnPauseTimer = 0.85f
      return
    }
    if (volleyBallsLeft <= 0 || activeLane.ballsLeft <= 0) {
      turnPauseTimer = 0.95f
    } else {
      val label = if (activePlayerIsP1) "PLAYER 1" else oppLabel()
      statusBanner = "$label · $volleyBallsLeft BALL${if (volleyBallsLeft == 1) "" else "S"} LEFT IN TURN"
    }
  }

  private fun advanceTurnAfterPause() {
    if (p1.ballsLeft <= 0 && p2.ballsLeft <= 0) {
      finishMatch()
      return
    }
    // Switch to the other player if they still have balls left
    if (activePlayerIsP1 && p2.ballsLeft > 0) {
      activePlayerIsP1 = false
    } else if (!activePlayerIsP1 && p1.ballsLeft > 0) {
      activePlayerIsP1 = true
    }
    val nextLane = if (activePlayerIsP1) p1 else p2
    volleyBallsLeft = min(VOLLEY_SIZE, nextLane.ballsLeft)
    val label = if (activePlayerIsP1) "PLAYER 1" else oppLabel()
    statusBanner = "$label · $volleyBallsLeft BALL${if (volleyBallsLeft == 1) "" else "S"} TO ROLL"
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuCooldownP2 = settings.cpuDifficulty.lerp(0.95f, 0.45f)
    }
  }

  private fun finishMatch() {
    when {
      p1.score > p2.score -> {
        winnerIsP1 = true
        statusBanner = "PLAYER 1 WINS ${p1.score} – ${p2.score}!"
      }
      p2.score > p1.score -> {
        winnerIsP1 = false
        statusBanner = "${oppLabel()} WINS ${p2.score} – ${p1.score}!"
      }
      else -> {
        matchEndedTie = true
        statusBanner = "TIE GAME AT ${p1.score} PTS!"
      }
    }
  }

  private fun performCpuRoll(lane: MutableLane, outEvents: MutableList<SkeeballSoundEvent>) {
    val diff = settings.cpuDifficulty
    // Higher skill CPU aims for 100-pt corner pockets or 50-pt center
    val aimCorner = rng.nextFloat() < diff.lerp(0.15f, 0.72f)
    val targetHole =
      if (aimCorner) {
        if (rng.nextBoolean()) HOLES[0] else HOLES[1]
      } else {
        if (rng.nextFloat() < diff.lerp(0.30f, 0.85f)) HOLES[2] else HOLES[3]
      }
    lane.ballX = (targetHole.x * 0.55f + 0.50f * 0.45f + (rng.nextFloat() * 0.10f - 0.05f)).coerceIn(RAIL_L + 0.08f, RAIL_R - 0.08f)
    val aimErrX = (rng.nextFloat() * 2f - 1f) * diff.lerp(0.24f, 0.025f)
    val dx = (targetHole.x - lane.ballX) * 0.85f + aimErrX
    val dy = -1.0f
    // Calibrated launch power to land near targetHole.y
    val idealPower =
      when (targetHole.points) {
        100 -> 0.82f
        50 -> 0.77f
        40 -> 0.64f
        else -> 0.52f
      }
    val pwrErr = (rng.nextFloat() * 2f - 1f) * diff.lerp(0.22f, 0.032f)
    executeLaunch(lane, dx, dy, (idealPower + pwrErr).coerceIn(0.32f, 0.96f), outEvents)
  }

  fun computePreview(startX: Float, dirX: Float, dirY: Float, power01: Float): List<Pair<Float, Float>> {
    val safeDy = if (dirY > -0.25f) -0.60f else dirY
    val mag = hypot(dirX, safeDy)
    if (mag < 0.001f || power01 < 0.08f) return emptyList()
    val nx = (dirX / mag).coerceIn(-0.62f, 0.62f)
    val ny = -kotlin.math.sqrt(max(0.08f, 1f - nx * nx))
    val spd = MIN_LAUNCH_SPEED + (MAX_LAUNCH_SPEED - MIN_LAUNCH_SPEED) * power01.coerceIn(0f, 1f)
    var x = startX.coerceIn(RAIL_L + BALL_R, RAIL_R - BALL_R)
    var y = LAUNCH_Y
    var vx = nx * spd
    var vy = ny * spd
    val pts = ArrayList<Pair<Float, Float>>(16)
    pts.add(x to y)
    val stepDt = 0.028f
    for (i in 0 until 15) {
      x += vx * stepDt
      y += vy * stepDt
      vy += 0.38f * stepDt
      if (x < RAIL_L + BALL_R) { x = RAIL_L + BALL_R; vx = abs(vx) * 0.82f }
      if (x > RAIL_R - BALL_R) { x = RAIL_R - BALL_R; vx = -abs(vx) * 0.82f }
      pts.add(x to y)
      if (y <= RAMP_LIP_Y) break
    }
    return pts
  }

  private fun oppLabel(): String = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"

  private fun buildSnapshot(): SkeeballSnapshot =
    SkeeballSnapshot(
      p1 = p1.toSnapshot(),
      p2 = p2.toSnapshot(),
      activePlayerIsP1 = activePlayerIsP1,
      volleyBallsLeft = volleyBallsLeft,
      timeRemainingSec = timeRemainingSec,
      isTimedBlitz = settings.format.isTimedBlitz,
      isSplitRace = isSplitRace(),
      turnPauseActive = turnPauseTimer > 0f,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
      matchEndedTie = matchEndedTie,
    )
}
