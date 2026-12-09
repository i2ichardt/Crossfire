package com.example.simonblitz

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.SimonBlitzSettings
import com.example.model.SimonBlitzVariant
import kotlin.random.Random

enum class SimonPhase {
  INTRO_PAUSE,
  SHOWING,
  INPUT_RACE,
  ROUND_RESULT,
}

sealed interface SimonSoundEvent {
  data class PadFlash(val padIndex: Int) : SimonSoundEvent
  data object BuzzError : SimonSoundEvent
  data object RoundWon : SimonSoundEvent
}

data class SimonBlitzSnapshot(
  val phase: SimonPhase = SimonPhase.INTRO_PAUSE,
  val roundNumber: Int = 1,
  val p1Rounds: Int = 0,
  val p2Rounds: Int = 0,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val bestChain: Int = 0,
  val sequenceLength: Int = 3,
  val p1Step: Int = 0,
  val p2Step: Int = 0,
  val p1Failed: Boolean = false,
  val p2Failed: Boolean = false,
  val activeCenterPad: Int? = null,
  val activeP1Pad: Int? = null,
  val activeP2Pad: Int? = null,
  val timerLeft: Float = 0f,
  val timerMax: Float = 1f,
  val isReverse: Boolean = false,
  val bannerText: String = "WATCH THE PATTERN!",
  val winnerIsP1: Boolean? = null,
)

class SimonBlitzEngine(initialSettings: SimonBlitzSettings = SimonBlitzSettings()) {
  companion object {
    const val FIXED_DT = 1f / 120f
    private const val INITIAL_SEQ_LEN = 3
  }

  private var settings = initialSettings
  private var phase = SimonPhase.INTRO_PAUSE
  private var phaseTimer = 0.55f

  private var roundNumber = 1
  private var p1Rounds = 0
  private var p2Rounds = 0
  private var p1Score = 0
  private var p2Score = 0
  private var bestChain = 0

  private val sequence = ArrayList<Int>(16)
  private val expectedSequence = ArrayList<Int>(16)

  private var showIndex = 0
  private var showLit = false
  private var showStepTimer = 0f

  private var timerLeft = 0f
  private var timerMax = 5f

  private var p1Step = 0
  private var p2Step = 0
  private var p1Failed = false
  private var p2Failed = false

  private var activeCenterPad: Int? = null
  private var activeP1Pad: Int? = null
  private var activeP1PadTimer = 0f
  private var activeP2Pad: Int? = null
  private var activeP2PadTimer = 0f

  private var cpuStepTimer = 0f
  private var cpuWillBlunderAtStep = -1

  private var bannerText = "GET READY!"
  private var winnerIsP1: Boolean? = null

  private val rng = Random(System.nanoTime())

  var snapshot: SimonBlitzSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(initialSettings)
  }

  fun updateLiveSettings(newSettings: SimonBlitzSettings) {
    val variantChanged = newSettings.variant != settings.variant
    settings = newSettings
    if (variantChanged) {
      rebuildExpectedSequence()
    }
    publish()
  }

  fun resetMatch(newSettings: SimonBlitzSettings = settings) {
    settings = newSettings
    roundNumber = 1
    p1Rounds = 0
    p2Rounds = 0
    p1Score = 0
    p2Score = 0
    bestChain = 0
    winnerIsP1 = null
    sequence.clear()
    repeat(INITIAL_SEQ_LEN) { sequence.add(rng.nextInt(4)) }
    startRound()
    publish()
  }

  private fun rebuildExpectedSequence() {
    expectedSequence.clear()
    if (settings.variant == SimonBlitzVariant.REVERSE_ECHO) {
      for (i in sequence.indices.reversed()) expectedSequence.add(sequence[i])
    } else {
      expectedSequence.addAll(sequence)
    }
  }

  private fun startRound() {
    rebuildExpectedSequence()
    phase = SimonPhase.INTRO_PAUSE
    phaseTimer = 0.55f
    showIndex = 0
    showLit = false
    showStepTimer = 0f
    p1Step = 0
    p2Step = 0
    p1Failed = false
    p2Failed = false
    activeCenterPad = null
    activeP1Pad = null
    activeP2Pad = null
    val baseTime = if (settings.variant == SimonBlitzVariant.KNOCKOUT_STREAK) 2.6f else 3.6f
    val perStep = if (settings.variant == SimonBlitzVariant.KNOCKOUT_STREAK) 0.52f else 0.72f
    timerMax = baseTime + expectedSequence.size * perStep
    timerLeft = timerMax
    bannerText = if (settings.variant == SimonBlitzVariant.REVERSE_ECHO) "WATCH PATTERN (REVERSE IT!)" else "WATCH THE SEQUENCE!"
  }

  private fun enterShowing(events: MutableList<SimonSoundEvent>) {
    phase = SimonPhase.SHOWING
    showIndex = 0
    showLit = true
    val litDur = (0.40f - (roundNumber - 1) * 0.025f).coerceAtLeast(0.22f)
    showStepTimer = litDur
    activeCenterPad = sequence[0]
    events.add(SimonSoundEvent.PadFlash(sequence[0]))
  }

  private fun enterInputRace() {
    phase = SimonPhase.INPUT_RACE
    activeCenterPad = null
    bannerText =
      if (settings.variant == SimonBlitzVariant.REVERSE_ECHO) {
        "ECHO IN REVERSE!"
      } else {
        "RACE THE CLOCK — ECHO NOW!"
      }
    cpuStepTimer =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.54f
        CpuDifficulty.CHALLENGER -> 0.36f
        CpuDifficulty.ACE -> 0.24f
      }
    val errChance =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.28f
        CpuDifficulty.CHALLENGER -> 0.14f
        CpuDifficulty.ACE -> 0.04f
      }
    cpuWillBlunderAtStep =
      if (rng.nextFloat() < errChance) rng.nextInt(expectedSequence.size) else -1
  }

  fun tapPad(isP1: Boolean, padIndex: Int, events: MutableList<SimonSoundEvent>) {
    if (winnerIsP1 != null || phase != SimonPhase.INPUT_RACE) return
    val idx = padIndex.coerceIn(0, 3)

    if (isP1) {
      if (p1Failed || p1Step >= expectedSequence.size) return
      activeP1Pad = idx
      activeP1PadTimer = 0.20f
      if (idx == expectedSequence[p1Step]) {
        p1Step++
        p1Score += 10
        bestChain = maxOf(bestChain, p1Step)
        events.add(SimonSoundEvent.PadFlash(idx))
        if (p1Step >= expectedSequence.size) {
          val speedBonus = (timerLeft * 20f).toInt().coerceAtLeast(5)
          p1Score += speedBonus
          finishRound(winnerIsP1 = true, msg = "P1 FASTEST ECHO (+$speedBonus PTS)!", growSequence = true, events = events)
        }
      } else {
        p1Failed = true
        events.add(SimonSoundEvent.BuzzError)
        bannerText = "P1 BUZZED OUT!"
        if (p2Failed) {
          finishRound(winnerIsP1 = null, msg = "BOTH MISSED — REPLAY PATTERN!", growSequence = false, events = events)
        } else {
          val rival = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
          finishRound(winnerIsP1 = false, msg = "P1 BUZZED — $rival STEALS ROUND!", growSequence = true, events = events)
        }
      }
    } else {
      if (p2Failed || p2Step >= expectedSequence.size) return
      activeP2Pad = idx
      activeP2PadTimer = 0.20f
      if (idx == expectedSequence[p2Step]) {
        p2Step++
        p2Score += 10
        bestChain = maxOf(bestChain, p2Step)
        events.add(SimonSoundEvent.PadFlash(idx))
        if (p2Step >= expectedSequence.size) {
          val speedBonus = (timerLeft * 20f).toInt().coerceAtLeast(5)
          p2Score += speedBonus
          val rival = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
          finishRound(winnerIsP1 = false, msg = "$rival FASTEST ECHO (+$speedBonus PTS)!", growSequence = true, events = events)
        }
      } else {
        p2Failed = true
        events.add(SimonSoundEvent.BuzzError)
        val rival = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
        bannerText = "$rival BUZZED OUT!"
        if (p1Failed) {
          finishRound(winnerIsP1 = null, msg = "BOTH MISSED — REPLAY PATTERN!", growSequence = false, events = events)
        } else {
          finishRound(winnerIsP1 = true, msg = "$rival BUZZED — P1 STEALS ROUND!", growSequence = true, events = events)
        }
      }
    }
    publish()
  }

  private fun finishRound(
    winnerIsP1: Boolean?,
    msg: String,
    growSequence: Boolean,
    events: MutableList<SimonSoundEvent>,
  ) {
    phase = SimonPhase.ROUND_RESULT
    phaseTimer = 1.15f
    bannerText = msg
    if (winnerIsP1 == true) {
      p1Rounds++
      events.add(SimonSoundEvent.RoundWon)
    } else if (winnerIsP1 == false) {
      p2Rounds++
      events.add(SimonSoundEvent.RoundWon)
    }

    if (p1Rounds >= settings.targetRounds) {
      this.winnerIsP1 = true
    } else if (p2Rounds >= settings.targetRounds) {
      this.winnerIsP1 = false
    } else if (growSequence) {
      sequence.add(rng.nextInt(4))
    }
  }

  fun step(dt: Float, events: MutableList<SimonSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    if (activeP1PadTimer > 0f) {
      activeP1PadTimer -= dt
      if (activeP1PadTimer <= 0f) activeP1Pad = null
    }
    if (activeP2PadTimer > 0f) {
      activeP2PadTimer -= dt
      if (activeP2PadTimer <= 0f) activeP2Pad = null
    }

    when (phase) {
      SimonPhase.INTRO_PAUSE -> {
        phaseTimer -= dt
        if (phaseTimer <= 0f) enterShowing(events)
      }

      SimonPhase.SHOWING -> {
        showStepTimer -= dt
        if (showStepTimer <= 0f) {
          val litDur = (0.38f - (roundNumber - 1) * 0.022f).coerceAtLeast(0.20f)
          val gapDur = (0.14f - (roundNumber - 1) * 0.008f).coerceAtLeast(0.08f)
          if (showLit) {
            showLit = false
            activeCenterPad = null
            showStepTimer = gapDur
          } else {
            showIndex++
            if (showIndex >= sequence.size) {
              enterInputRace()
            } else {
              showLit = true
              val pad = sequence[showIndex]
              activeCenterPad = pad
              showStepTimer = litDur
              events.add(SimonSoundEvent.PadFlash(pad))
            }
          }
        }
      }

      SimonPhase.INPUT_RACE -> {
        timerLeft = (timerLeft - dt).coerceAtLeast(0f)

        // CPU Echo input
        if (settings.gameMode == GameMode.ONE_PLAYER_CPU && !p2Failed && p2Step < expectedSequence.size) {
          cpuStepTimer -= dt
          if (cpuStepTimer <= 0f) {
            val baseInterval =
              when (settings.cpuDifficulty) {
                CpuDifficulty.ROOKIE -> 0.56f
                CpuDifficulty.CHALLENGER -> 0.36f
                CpuDifficulty.ACE -> 0.24f
              }
            cpuStepTimer = (baseInterval * (0.85f + rng.nextFloat() * 0.35f)).coerceAtLeast(0.16f)
            val intended = expectedSequence[p2Step]
            val chosen =
              if (p2Step == cpuWillBlunderAtStep) {
                (intended + 1 + rng.nextInt(3)) % 4
              } else {
                intended
              }
            tapPad(isP1 = false, padIndex = chosen, events = events)
            if (phase != SimonPhase.INPUT_RACE) {
              publish()
              return winnerIsP1 != null
            }
          }
        }

        if (timerLeft <= 0f) {
          events.add(SimonSoundEvent.BuzzError)
          val winner: Boolean? =
            when {
              p1Step > p2Step -> true
              p2Step > p1Step -> false
              else -> null
            }
          val msg =
            when (winner) {
              true -> "TIME UP — P1 LED ON PROGRESS!"
              false -> {
                val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
                "TIME UP — $opp LED ON PROGRESS!"
              }
              null -> "TIME UP — TIE! REPLAY PATTERN!"
            }
          finishRound(winnerIsP1 = winner, msg = msg, growSequence = winner != null, events = events)
        }
      }

      SimonPhase.ROUND_RESULT -> {
        phaseTimer -= dt
        if (phaseTimer <= 0f) {
          roundNumber++
          startRound()
        }
      }
    }

    publish()
    return winnerIsP1 != null
  }

  private fun buildSnapshot(): SimonBlitzSnapshot =
    SimonBlitzSnapshot(
      phase = phase,
      roundNumber = roundNumber,
      p1Rounds = p1Rounds,
      p2Rounds = p2Rounds,
      p1Score = p1Score,
      p2Score = p2Score,
      bestChain = bestChain,
      sequenceLength = sequence.size,
      p1Step = p1Step,
      p2Step = p2Step,
      p1Failed = p1Failed,
      p2Failed = p2Failed,
      activeCenterPad = activeCenterPad,
      activeP1Pad = activeP1Pad,
      activeP2Pad = activeP2Pad,
      timerLeft = timerLeft,
      timerMax = timerMax,
      isReverse = settings.variant == SimonBlitzVariant.REVERSE_ECHO,
      bannerText = bannerText,
      winnerIsP1 = winnerIsP1,
    )

  private fun publish() {
    snapshot = buildSnapshot()
  }
}
