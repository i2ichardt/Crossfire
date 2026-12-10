package com.example.bowling

import com.example.model.BowlingSettings
import com.example.model.BowlingVariant
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

enum class BowlingSoundEvent {
  BALL_RELEASE,
  PIN_CRASH,
  GUTTER_BALL,
  BUMPER_BOUNCE,
  STRIKE,
  SPARE,
}

data class BowlingPinSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val standing: Boolean,
  val fallenAlpha: Float,
  val tiltDeg: Float,
)

data class BowlingFrameCell(
  val frameNumber: Int,
  val roll1: String,
  val roll2: String,
  val roll3: String,
  val cumulativeScore: Int?,
)

data class BowlingSnapshot(
  val totalFrames: Int = 5,
  val currentFrame: Int = 1,
  val currentRollInFrame: Int = 1,
  val activePlayerIsP1: Boolean = true,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val p1Frames: List<BowlingFrameCell> = emptyList(),
  val p2Frames: List<BowlingFrameCell> = emptyList(),
  val p1Strikes: Int = 0,
  val p2Strikes: Int = 0,
  val ballX: Float = 0.50f,
  val ballY: Float = 1.32f,
  val ballRolling: Boolean = false,
  val ballInGutter: Boolean = false,
  val approachX: Float = 0.50f,
  val spinHook: Float = 0f, // -1f (hook left) .. +1f (hook right)
  val pins: List<BowlingPinSnapshot> = emptyList(),
  val standingCount: Int = 10,
  val framePauseActive: Boolean = false,
  val statusBanner: String = "PLAYER 1 · FRAME 1",
  val winnerIsP1: Boolean? = null,
  val matchEndedTie: Boolean = false,
)

private class MutablePin(
  val id: Int,
  val homeX: Float,
  val homeY: Float,
) {
  var x = homeX
  var y = homeY
  var vx = 0f
  var vy = 0f
  var knocked = false
  var tiltDeg = 0f
  var spinRate = 0f
  var fallenAlpha = 1f

  fun resetToHome() {
    x = homeX; y = homeY
    vx = 0f; vy = 0f
    knocked = false
    tiltDeg = 0f
    spinRate = 0f
    fallenAlpha = 1f
  }
}

private class BowlerCardState(val maxFrames: Int) {
  val rolls = ArrayList<Int>(maxFrames * 2 + 3)
  var currentFrameIdx = 0 // 0-based
  var firstRollInFrame: Int? = null
  var secondRollInFrame: Int? = null // used only on final frame
  var finished = false
  var strikes = 0

  fun reset(frames: Int) {
    rolls.clear()
    currentFrameIdx = 0
    firstRollInFrame = null
    secondRollInFrame = null
    finished = false
    strikes = 0
  }

  /** Records a roll and returns true if this bowler's current frame turn has ended. */
  fun recordRoll(pinsDown: Int): Boolean {
    if (finished) return true
    val p = pinsDown.coerceIn(0, 10)
    rolls.add(p)
    if (p == 10 && firstRollInFrame == null) strikes++

    val isLastFrame = currentFrameIdx == maxFrames - 1
    if (!isLastFrame) {
      val r1 = firstRollInFrame
      if (r1 == null) {
        if (p == 10) {
          currentFrameIdx++
          return true
        } else {
          firstRollInFrame = p
          return false
        }
      } else {
        firstRollInFrame = null
        currentFrameIdx++
        return true
      }
    } else {
      // Final frame supports 10th-frame bonus ball on Strike or Spare
      val r1 = firstRollInFrame
      val r2 = secondRollInFrame
      if (r1 == null) {
        firstRollInFrame = p
        return false
      } else if (r2 == null) {
        secondRollInFrame = p
        return if (r1 == 10 || r1 + p == 10) {
          false // bonus 3rd ball earned!
        } else {
          finished = true
          true
        }
      } else {
        finished = true
        return true
      }
    }
  }

  fun needsFullRackOnNextRoll(): Boolean {
    val isLastFrame = currentFrameIdx == maxFrames - 1
    if (!isLastFrame) return firstRollInFrame == null
    val r1 = firstRollInFrame
    val r2 = secondRollInFrame
    return when {
      r1 == null -> true
      r2 == null -> r1 == 10
      else -> r2 == 10 || (r1 < 10 && r1 + r2 == 10)
    }
  }

  fun rollNumberInFrame(): Int =
    when {
      firstRollInFrame == null -> 1
      secondRollInFrame == null -> 2
      else -> 3
    }

  fun computeFrames(): Pair<List<BowlingFrameCell>, Int> {
    val cells = ArrayList<BowlingFrameCell>(maxFrames)
    var idx = 0
    var runningTotal = 0
    var allScoresKnown = true

    for (f in 0 until maxFrames) {
      val isLast = f == maxFrames - 1
      if (idx >= rolls.size) {
        cells.add(BowlingFrameCell(f + 1, "", "", "", null))
        continue
      }
      if (!isLast) {
        val r1 = rolls[idx]
        if (r1 == 10) {
          val bonus1 = rolls.getOrNull(idx + 1)
          val bonus2 = rolls.getOrNull(idx + 2)
          val score =
            if (bonus1 != null && bonus2 != null && allScoresKnown) {
              runningTotal += 10 + bonus1 + bonus2
              runningTotal
            } else {
              allScoresKnown = false
              null
            }
          cells.add(BowlingFrameCell(f + 1, "X", "", "", score))
          idx += 1
        } else {
          val r2 = rolls.getOrNull(idx + 1)
          val s1 = formatPin(r1)
          val s2 =
            when {
              r2 == null -> ""
              r1 + r2 == 10 -> "/"
              else -> formatPin(r2)
            }
          val score =
            if (r2 != null && allScoresKnown) {
              if (r1 + r2 == 10) {
                val b = rolls.getOrNull(idx + 2)
                if (b != null) {
                  runningTotal += 10 + b
                  runningTotal
                } else {
                  allScoresKnown = false
                  null
                }
              } else {
                runningTotal += r1 + r2
                runningTotal
              }
            } else {
              allScoresKnown = false
              null
            }
          cells.add(BowlingFrameCell(f + 1, s1, s2, "", score))
          idx += 2
        }
      } else {
        val r1 = rolls.getOrNull(idx)
        val r2 = rolls.getOrNull(idx + 1)
        val r3 = rolls.getOrNull(idx + 2)
        val s1 = r1?.let { if (it == 10) "X" else formatPin(it) } ?: ""
        val s2 =
          when {
            r2 == null || r1 == null -> ""
            r1 == 10 && r2 == 10 -> "X"
            r1 < 10 && r1 + r2 == 10 -> "/"
            else -> formatPin(r2)
          }
        val s3 =
          when {
            r3 == null || r2 == null || r1 == null -> ""
            r3 == 10 && (r2 == 10 || (r1 < 10 && r1 + r2 == 10)) -> "X"
            r1 == 10 && r2 < 10 && r2 + r3 == 10 -> "/"
            else -> formatPin(r3)
          }
        val frameComplete =
          r1 != null && r2 != null && (if (r1 == 10 || r1 + r2 == 10) r3 != null else true)
        val score =
          if (frameComplete && allScoresKnown) {
            runningTotal += (r1 ?: 0) + (r2 ?: 0) + (r3 ?: 0)
            runningTotal
          } else {
            null
          }
        cells.add(BowlingFrameCell(f + 1, s1, s2, s3, score))
        idx += 3
      }
    }
    return cells to runningTotal
  }

  private fun formatPin(v: Int): String = if (v == 0) "-" else v.toString()
}

class BowlingEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val LANE_W = 1.0f
    const val LANE_H = 1.56f
    const val GUTTER_L = 0.145f
    const val GUTTER_R = 0.855f
    const val APPROACH_Y = 1.32f
    const val BALL_RADIUS = 0.044f
    const val PIN_RADIUS = 0.023f
    const val MIN_ROLL_SPEED = 1.15f
    const val MAX_ROLL_SPEED = 2.55f

    private val PIN_COORDS: List<Pair<Float, Float>> = listOf(
      0.500f to 0.345f, // 1 head pin
      0.438f to 0.285f, // 2
      0.562f to 0.285f, // 3
      0.376f to 0.225f, // 4
      0.500f to 0.225f, // 5
      0.624f to 0.225f, // 6
      0.314f to 0.165f, // 7
      0.438f to 0.165f, // 8
      0.562f to 0.165f, // 9
      0.686f to 0.165f, // 10
    )
  }

  private var settings = BowlingSettings()
  private var rng = Random(1L)

  private val pins = ArrayList<MutablePin>(10)
  private var p1Card = BowlerCardState(5)
  private var p2Card = BowlerCardState(5)

  private var activePlayerIsP1 = true
  private var approachX = 0.50f
  private var spinHook = 0f
  private var ballX = 0.50f
  private var ballY = APPROACH_Y
  private var ballVx = 0f
  private var ballVy = 0f
  private var ballRolling = false
  private var ballInGutter = false
  private var rollPinHitsPlayed = false
  private var knockedBeforeRoll = 0
  private var rollSettleTimer = 0f
  private var turnPauseTimer = 0f
  private var cpuThinkTimer = 0f

  private var statusBanner = "PLAYER 1 · FRAME 1"
  private var winnerIsP1: Boolean? = null
  private var matchEndedTie = false

  var snapshot: BowlingSnapshot = BowlingSnapshot()
    private set

  init {
    PIN_COORDS.forEachIndexed { idx, (px, py) -> pins.add(MutablePin(idx + 1, px, py)) }
    resetMatch(BowlingSettings(), seed = 1L)
  }

  fun updateLiveSettings(newSettings: BowlingSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: BowlingSettings, seed: Long = System.nanoTime()) {
    settings = newSettings
    rng = Random(seed)
    val frames = settings.frameCount.frames
    p1Card = BowlerCardState(frames)
    p2Card = BowlerCardState(frames)
    activePlayerIsP1 = true
    approachX = 0.50f
    spinHook = 0f
    resetRackFull()
    resetBallToApproach()
    rollSettleTimer = 0f
    turnPauseTimer = 0f
    cpuThinkTimer = 0f
    winnerIsP1 = null
    matchEndedTie = false
    statusBanner = "PLAYER 1 · FRAME 1"
    snapshot = buildSnapshot()
  }

  private fun resetRackFull() {
    pins.forEach { it.resetToHome() }
  }

  private fun clearKnockedPinsFromDeck() {
    // Remaining standing pins stay put for ball 2 spare attempt
    pins.forEach { p ->
      if (p.knocked) {
        p.fallenAlpha = 0f
        p.vx = 0f
        p.vy = 0f
      }
    }
  }

  private fun resetBallToApproach() {
    ballX = approachX
    ballY = APPROACH_Y
    ballVx = 0f
    ballVy = 0f
    ballRolling = false
    ballInGutter = false
    rollPinHitsPlayed = false
  }

  fun setApproachX(xNorm: Float) {
    if (ballRolling || turnPauseTimer > 0f || winnerIsP1 != null || matchEndedTie) return
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    approachX = xNorm.coerceIn(GUTTER_L + BALL_RADIUS + 0.02f, GUTTER_R - BALL_RADIUS - 0.02f)
    ballX = approachX
    snapshot = buildSnapshot()
  }

  fun setSpinHook(spin: Float) {
    if (ballRolling || turnPauseTimer > 0f || winnerIsP1 != null || matchEndedTie) return
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return
    spinHook = spin.coerceIn(-1f, 1f)
    snapshot = buildSnapshot()
  }

  fun throwBall(
    dirX: Float,
    dirY: Float,
    power01: Float,
    outEvents: MutableList<BowlingSoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return false
    if (ballRolling || turnPauseTimer > 0f) return false
    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) return false
    return executeThrow(dirX, dirY, power01, spinHook, outEvents)
  }

  private fun executeThrow(
    dirX: Float,
    dirY: Float,
    power01: Float,
    spin: Float,
    outEvents: MutableList<BowlingSoundEvent>,
  ): Boolean {
    // Ensure ball always rolls forward up the lane (negative Y)
    val safeDy = if (dirY > -0.25f) -0.55f else dirY
    val mag = hypot(dirX, safeDy)
    if (mag < 0.001f) return false
    val pwr = power01.coerceIn(0f, 1f)
    if (pwr < 0.08f) return false

    val nx = (dirX / mag).coerceIn(-0.65f, 0.65f)
    val ny = -sqrtOfOneMinus(nx)
    val spd = MIN_ROLL_SPEED + (MAX_ROLL_SPEED - MIN_ROLL_SPEED) * pwr

    spinHook = spin.coerceIn(-1f, 1f)
    ballX = approachX
    ballY = APPROACH_Y
    ballVx = nx * spd
    ballVy = ny * spd
    ballRolling = true
    ballInGutter = false
    rollPinHitsPlayed = false
    rollSettleTimer = 0f
    knockedBeforeRoll = pins.count { it.knocked }
    outEvents.add(BowlingSoundEvent.BALL_RELEASE)
    statusBanner = "${activeLabel()} ROLLING!"
    snapshot = buildSnapshot()
    return true
  }

  private fun sqrtOfOneMinus(nx: Float): Float =
    kotlin.math.sqrt(max(0.05f, 1f - nx * nx))

  fun step(dt: Float, outEvents: MutableList<BowlingSoundEvent>): Boolean {
    if (winnerIsP1 != null || matchEndedTie) return true

    if (turnPauseTimer > 0f) {
      turnPauseTimer -= dt
      if (turnPauseTimer <= 0f) {
        prepareNextRollOrTurn()
      }
      snapshot = buildSnapshot()
      return winnerIsP1 != null || matchEndedTie
    }

    if (ballRolling) {
      stepBallAndPins(dt, outEvents)
    } else if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuThinkTimer -= dt
      if (cpuThinkTimer <= 0f) {
        performCpuRoll(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null || matchEndedTie
  }

  private fun stepBallAndPins(dt: Float, outEvents: MutableList<BowlingSoundEvent>) {
    val subSteps = 2
    val sdt = dt / subSteps

    for (s in 0 until subSteps) {
      // Ball moves down lane until past pin deck backstop
      if (ballY > 0.04f) {
        if (!ballInGutter && ballY < 0.86f) {
          // Dry back-end oil friction engages hook curve!
          ballVx += spinHook * 0.72f * sdt
        }
        ballX += ballVx * sdt
        ballY += ballVy * sdt

        // Gutter or Bumper Rails
        val railL = GUTTER_L + BALL_RADIUS
        val railR = GUTTER_R - BALL_RADIUS
        if (settings.variant == BowlingVariant.BUMPER_ARCADE) {
          if (ballX < railL) {
            ballX = railL
            ballVx = abs(ballVx) * 0.88f
            outEvents.add(BowlingSoundEvent.BUMPER_BOUNCE)
          } else if (ballX > railR) {
            ballX = railR
            ballVx = -abs(ballVx) * 0.88f
            outEvents.add(BowlingSoundEvent.BUMPER_BOUNCE)
          }
        } else {
          if (!ballInGutter && (ballX < GUTTER_L + 0.008f || ballX > GUTTER_R - 0.008f)) {
            ballInGutter = true
            val isLeft = ballX < 0.5f
            ballX = if (isLeft) GUTTER_L * 0.5f else (1f + GUTTER_R) * 0.5f
            ballVx = 0f
            ballVy = min(ballVy, -1.6f)
            outEvents.add(BowlingSoundEvent.GUTTER_BALL)
            statusBanner = "GUTTER BALL!"
          } else if (ballInGutter) {
            val isLeft = ballX < 0.5f
            ballX = if (isLeft) GUTTER_L * 0.5f else (1f + GUTTER_R) * 0.5f
            ballVx = 0f
          }
        }

        // Ball vs standing/falling pins
        if (!ballInGutter) {
          for (pin in pins) {
            if (pin.fallenAlpha <= 0f) continue
            val dx = pin.x - ballX
            val dy = pin.y - ballY
            val minDist = BALL_RADIUS + PIN_RADIUS
            val d = hypot(dx, dy)
            if (d < minDist && d > 1e-5f) {
              val nx = dx / d
              val ny = dy / d
              val push = minDist - d
              pin.x += nx * push * 0.85f
              pin.y += ny * push * 0.85f
              ballX -= nx * push * 0.15f
              ballY -= ny * push * 0.15f

              val ballSpd = hypot(ballVx, ballVy)
              val impact = max(0.85f, ballSpd)
              pin.vx += nx * impact * 1.18f + ballVx * 0.35f
              pin.vy += ny * impact * 1.18f + ballVy * 0.35f
              if (!pin.knocked) {
                pin.knocked = true
                pin.spinRate = ((nx * 420f) + (rng.nextFloat() * 140f - 70f))
              }
              // Deflect ball slightly based on hit angle & mass ratio
              ballVx -= nx * 0.24f
              ballVy *= 0.94f

              if (!rollPinHitsPlayed) {
                rollPinHitsPlayed = true
                outEvents.add(BowlingSoundEvent.PIN_CRASH)
              }
            }
          }
        }
      }

      // Pin-to-pin collisions & pin motion
      for (i in pins.indices) {
        val p = pins[i]
        if (p.fallenAlpha <= 0f) continue
        if (p.knocked || hypot(p.vx, p.vy) > 0.02f) {
          p.x += p.vx * sdt
          p.y += p.vy * sdt
          p.tiltDeg = (p.tiltDeg + p.spinRate * sdt).coerceIn(-105f, 105f)
          p.vx *= (1f - 1.9f * sdt).coerceAtLeast(0f)
          p.vy *= (1f - 1.9f * sdt).coerceAtLeast(0f)

          // Pin bounces off side deck walls
          if (p.x < GUTTER_L + PIN_RADIUS) {
            p.x = GUTTER_L + PIN_RADIUS
            p.vx = abs(p.vx) * 0.72f
          } else if (p.x > GUTTER_R - PIN_RADIUS) {
            p.x = GUTTER_R - PIN_RADIUS
            p.vx = -abs(p.vx) * 0.72f
          }
        }
      }

      for (i in 0 until pins.size) {
        val a = pins[i]
        if (a.fallenAlpha <= 0f) continue
        for (j in i + 1 until pins.size) {
          val b = pins[j]
          if (b.fallenAlpha <= 0f) continue
          val dx = b.x - a.x
          val dy = b.y - a.y
          val minD = PIN_RADIUS * 2.02f
          val d = hypot(dx, dy)
          if (d < minD && d > 1e-5f) {
            val nx = dx / d
            val ny = dy / d
            val overlap = (minD - d) * 0.5f
            a.x -= nx * overlap
            a.y -= ny * overlap
            b.x += nx * overlap
            b.y += ny * overlap

            val rvx = b.vx - a.vx
            val rvy = b.vy - a.vy
            val vn = rvx * nx + rvy * ny
            if (vn < 0f) {
              val jImp = -0.90f * vn
              a.vx -= jImp * nx
              a.vy -= jImp * ny
              b.vx += jImp * nx
              b.vy += jImp * ny
              if (!a.knocked && hypot(a.vx, a.vy) > 0.14f) {
                a.knocked = true
                a.spinRate = rng.nextFloat() * 320f - 160f
              }
              if (!b.knocked && hypot(b.vx, b.vy) > 0.14f) {
                b.knocked = true
                b.spinRate = rng.nextFloat() * 320f - 160f
              }
            }
          }
        }
      }
    }

    // Check if ball cleared pin pit and pins settled
    if (ballY <= 0.04f) {
      rollSettleTimer += dt
      val anyFastPin = pins.any { it.fallenAlpha > 0f && hypot(it.vx, it.vy) > 0.14f }
      if ((!anyFastPin && rollSettleTimer >= 0.45f) || rollSettleTimer >= 1.25f) {
        finishRoll(outEvents)
      }
    }
  }

  private fun finishRoll(outEvents: MutableList<BowlingSoundEvent>) {
    ballRolling = false
    val totalKnocked = pins.count { it.knocked }
    val pinsThisRoll = (totalKnocked - knockedBeforeRoll).coerceIn(0, 10)
    val card = if (activePlayerIsP1) p1Card else p2Card
    val wasRoll1 = card.rollNumberInFrame() == 1
    val frameEnded = card.recordRoll(pinsThisRoll)

    if (wasRoll1 && pinsThisRoll == 10) {
      outEvents.add(BowlingSoundEvent.STRIKE)
      statusBanner = "${activeLabel()} · STRIKE! X"
    } else if (!wasRoll1 && totalKnocked == 10) {
      outEvents.add(BowlingSoundEvent.SPARE)
      statusBanner = "${activeLabel()} · SPARE! /"
    } else if (pinsThisRoll == 0 && !ballInGutter) {
      statusBanner = "${activeLabel()} · MISS"
    } else {
      statusBanner = "${activeLabel()} KNOCKED $pinsThisRoll PIN${if (pinsThisRoll == 1) "" else "S"}"
    }

    // Store whether this roll ended the frame inside turnPauseTimer flow
    turnPauseTimer = if (frameEnded) 1.05f else 0.72f
    lastRollEndedFrame = frameEnded
  }

  private var lastRollEndedFrame = false

  private fun prepareNextRollOrTurn() {
    if (p1Card.finished && p2Card.finished) {
      val s1 = p1Card.computeFrames().second
      val s2 = p2Card.computeFrames().second
      when {
        s1 > s2 -> {
          winnerIsP1 = true
          statusBanner = "PLAYER 1 WINS $s1 TO $s2!"
        }
        s2 > s1 -> {
          winnerIsP1 = false
          statusBanner = "${if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"} WINS $s2 TO $s1!"
        }
        else -> {
          matchEndedTie = true
          statusBanner = "TIE GAME AT $s1 PTS!"
        }
      }
      return
    }

    if (lastRollEndedFrame) {
      // Switch active bowler if other player has frames left
      if (activePlayerIsP1 && !p2Card.finished) {
        activePlayerIsP1 = false
      } else if (!activePlayerIsP1 && !p1Card.finished) {
        activePlayerIsP1 = true
      }
      resetRackFull()
    } else {
      val activeCard = if (activePlayerIsP1) p1Card else p2Card
      if (activeCard.needsFullRackOnNextRoll()) {
        resetRackFull()
      } else {
        clearKnockedPinsFromDeck()
      }
    }

    resetBallToApproach()
    val activeCard = if (activePlayerIsP1) p1Card else p2Card
    val frameNum = min(settings.frameCount.frames, activeCard.currentFrameIdx + 1)
    statusBanner = "${activeLabel()} · FRAME $frameNum BALL ${activeCard.rollNumberInFrame()}"

    if (!activePlayerIsP1 && settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuThinkTimer = settings.cpuDifficulty.lerp(0.95f, 0.42f)
    }
  }

  private fun performCpuRoll(outEvents: MutableList<BowlingSoundEvent>) {
    val standingPins = pins.filter { !it.knocked }
    val targetX =
      if (standingPins.size == 10) {
        0.528f // Classic 1-3 pocket
      } else if (standingPins.isNotEmpty()) {
        standingPins.map { it.homeX }.average().toFloat()
      } else {
        0.50f
      }

    val diff = settings.cpuDifficulty
    val lateralErr = (rng.nextFloat() * 2f - 1f) * diff.lerp(0.18f, 0.014f)
    val chosenApproach = (targetX + (rng.nextFloat() * 0.14f - 0.07f) * diff.lerp(1f, 0.25f))
      .coerceIn(GUTTER_L + BALL_RADIUS + 0.02f, GUTTER_R - BALL_RADIUS - 0.02f)
    approachX = chosenApproach

    val aimError = (rng.nextFloat() * 2f - 1f) * diff.lerp(0.24f, 0.015f)
    val idealSpin = if (chosenApproach > targetX) -0.45f else if (chosenApproach < targetX) 0.45f else 0f
    val spin = (idealSpin * diff.lerp(0.15f, 1.0f)).coerceIn(-1f, 1f)
    val dx = ((targetX + lateralErr) - chosenApproach) * 0.72f + aimError
    val dy = -1.0f
    val power = diff.lerp(0.55f, 0.88f) + (rng.nextFloat() * 0.16f - 0.08f)

    executeThrow(dx, dy, power.coerceIn(0.45f, 0.96f), spin, outEvents)
  }

  fun computeRollPreview(
    dirX: Float,
    dirY: Float,
    power01: Float,
  ): List<Pair<Float, Float>> {
    val safeDy = if (dirY > -0.25f) -0.55f else dirY
    val mag = hypot(dirX, safeDy)
    if (mag < 0.001f || power01 < 0.08f) return emptyList()
    val nx = (dirX / mag).coerceIn(-0.65f, 0.65f)
    val ny = -sqrtOfOneMinus(nx)
    val spd = MIN_ROLL_SPEED + (MAX_ROLL_SPEED - MIN_ROLL_SPEED) * power01.coerceIn(0f, 1f)
    var px = approachX
    var py = APPROACH_Y
    var vx = nx * spd
    var vy = ny * spd
    val pts = ArrayList<Pair<Float, Float>>(20)
    pts.add(px to py)
    val stepDt = 0.032f
    for (i in 0 until 18) {
      if (py < 0.86f) vx += spinHook * 0.72f * stepDt
      px += vx * stepDt
      py += vy * stepDt
      if (settings.variant == BowlingVariant.BUMPER_ARCADE) {
        if (px < GUTTER_L + BALL_RADIUS) { px = GUTTER_L + BALL_RADIUS; vx = abs(vx) * 0.88f }
        if (px > GUTTER_R - BALL_RADIUS) { px = GUTTER_R - BALL_RADIUS; vx = -abs(vx) * 0.88f }
      }
      pts.add(px to py)
      if (py < 0.25f) break
    }
    return pts
  }

  private fun activeLabel(): String =
    if (activePlayerIsP1) "PLAYER 1" else if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"

  private fun buildSnapshot(): BowlingSnapshot {
    val (p1Cells, p1Tot) = p1Card.computeFrames()
    val (p2Cells, p2Tot) = p2Card.computeFrames()
    val activeCard = if (activePlayerIsP1) p1Card else p2Card
    return BowlingSnapshot(
      totalFrames = settings.frameCount.frames,
      currentFrame = min(settings.frameCount.frames, activeCard.currentFrameIdx + 1),
      currentRollInFrame = activeCard.rollNumberInFrame(),
      activePlayerIsP1 = activePlayerIsP1,
      p1Score = p1Tot,
      p2Score = p2Tot,
      p1Frames = p1Cells,
      p2Frames = p2Cells,
      p1Strikes = p1Card.strikes,
      p2Strikes = p2Card.strikes,
      ballX = ballX,
      ballY = ballY,
      ballRolling = ballRolling,
      ballInGutter = ballInGutter,
      approachX = approachX,
      spinHook = spinHook,
      pins = pins.map { BowlingPinSnapshot(it.id, it.x, it.y, !it.knocked, it.fallenAlpha, it.tiltDeg) },
      standingCount = pins.count { !it.knocked },
      framePauseActive = turnPauseTimer > 0f,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
      matchEndedTie = matchEndedTie,
    )
  }
}
