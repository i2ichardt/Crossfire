package com.example.derby

import com.example.model.CpuDifficulty
import com.example.model.DerbySettings
import com.example.model.GameMode
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

enum class DerbySoundEvent {
  GATE_BELL,
  BET_LOCKED,
  RACE_FINISH,
}

enum class DerbyPhase {
  STUDY,
  BETTING,
  RACING,
  RACE_RESULT,
}

enum class HorseSpecialty(val label: String) {
  SPRINTER("Sprinter"),
  MUDDER("Mudder"),
  CLOSER("Closer"),
  PACER("Pacer"),
}

data class DerbyHorseSnapshot(
  val laneIndex: Int,
  val name: String,
  val specialty: String,
  val oddsMult: Int,
  val progress: Float,
  val stridePhase: Float,
  val finishRank: Int?, // 1..4 once crossed
)

data class DerbyPlayerBetSnapshot(
  val bankroll: Int,
  val selectedHorse: Int?,
  val wagerAmount: Int,
  val locked: Boolean,
  val lastDelta: Int,
)

data class DerbySnapshot(
  val phase: DerbyPhase = DerbyPhase.STUDY,
  val raceNumber: Int = 1,
  val totalRaces: Int = 3,
  val phaseTimeLeftSec: Float = 15f,
  val phaseTimeMaxSec: Float = 15f,
  val horses: List<DerbyHorseSnapshot> = emptyList(),
  val clues: List<String> = emptyList(),
  val p1: DerbyPlayerBetSnapshot = DerbyPlayerBetSnapshot(500, null, 100, false, 0),
  val p2: DerbyPlayerBetSnapshot = DerbyPlayerBetSnapshot(500, null, 100, false, 0),
  val lastWinnerHorseIndex: Int? = null,
  val statusBanner: String = "STUDY THE CLUES!",
  val winnerIsP1: Boolean? = null,
)

private class ClueSpec(
  val text: String,
  val testRankOfHorse: (IntArray) -> Boolean,
)

private class MutableHorse(
  val laneIndex: Int,
  val name: String,
  val specialty: HorseSpecialty,
  val oddsMult: Int,
  val trueRank: Int, // 0=1st, 1=2nd, 2=3rd, 3=4th
  val midRaceSurge: Float,
) {
  var progress: Float = 0f
  var stridePhase: Float = laneIndex * 1.1f
  var finishRank: Int? = null
}

private class MutableDerbyPlayer {
  var bankroll: Int = 500
  var selectedHorse: Int? = null
  var wagerAmount: Int = 100
  var locked: Boolean = false
  var lastDelta: Int = 0
}

class DerbyEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val STARTING_BANKROLL = 500
    const val MIN_FREE_BANKROLL = 50
    private const val RACE_DURATION_SEC = 5.2f
    private const val RESULT_DURATION_SEC = 3.2f

    private val HORSE_NAMES =
      listOf(
        "Thunderbolt",
        "Velvet Comet",
        "Silver Arrow",
        "Copper Baron",
        "Midnight Dash",
        "Golden Briar",
        "Crimson Fox",
        "Emerald Stride",
        "Iron Duke",
        "Lucky Clover",
        "Starlight",
        "Storm Chaser",
      )

    private val ALL_PERMS_4: List<IntArray> = buildList {
      val arr = intArrayOf(0, 1, 2, 3)
      fun permute(k: Int) {
        if (k == 4) {
          add(arr.clone())
          return
        }
        for (i in k until 4) {
          val t = arr[k]; arr[k] = arr[i]; arr[i] = t
          permute(k + 1)
          val t2 = arr[k]; arr[k] = arr[i]; arr[i] = t2
        }
      }
      permute(0)
    }
  }

  private var settings = DerbySettings()
  private var rng = Random(1L)

  private var phase = DerbyPhase.STUDY
  private var raceNumber = 1
  private var phaseTimer = 15f
  private var phaseMax = 15f
  private var raceElapsed = 0f

  private val horses = ArrayList<MutableHorse>(4)
  private var clues: List<String> = emptyList()
  private var expectedWinnerIdx = 0

  private val p1 = MutableDerbyPlayer()
  private val p2 = MutableDerbyPlayer()
  private var lastWinnerHorseIndex: Int? = null
  private var statusBanner = "STUDY THE CLUES TO FIND THE WINNER!"
  private var winnerIsP1: Boolean? = null

  var snapshot: DerbySnapshot = buildSnapshot()
    private set

  init {
    resetMatch(DerbySettings(), seed = 1L)
  }

  fun resetMatch(newSettings: DerbySettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    p1.apply { bankroll = STARTING_BANKROLL; selectedHorse = null; wagerAmount = 100; locked = false; lastDelta = 0 }
    p2.apply { bankroll = STARTING_BANKROLL; selectedHorse = null; wagerAmount = 100; locked = false; lastDelta = 0 }
    raceNumber = 1
    lastWinnerHorseIndex = null
    winnerIsP1 = null
    setupRace(1)
  }

  fun updateLiveSettings(newSettings: DerbySettings) {
    val resetNeeded =
      newSettings.studyTimeSec != settings.studyTimeSec ||
        newSettings.betTimeSec != settings.betTimeSec ||
        newSettings.targetRaces != settings.targetRaces
    settings = newSettings
    if (resetNeeded && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  private fun setupRace(num: Int) {
    raceNumber = num
    horses.clear()
    val pickedNames = HORSE_NAMES.shuffled(rng).take(4)
    val specs = HorseSpecialty.entries.shuffled(rng)
    val oddsPool = listOf(2, 3, 3, 4).shuffled(rng)
    val trueRanks = listOf(0, 1, 2, 3).shuffled(rng)

    for (lane in 0 until 4) {
      horses.add(
        MutableHorse(
          laneIndex = lane,
          name = pickedNames[lane],
          specialty = specs[lane],
          oddsMult = oddsPool[lane],
          trueRank = trueRanks[lane],
          midRaceSurge = (rng.nextFloat() - 0.5f) * 0.14f,
        ),
      )
    }
    expectedWinnerIdx = horses.first { it.trueRank == 0 }.laneIndex
    clues = generateUniqueWinnerPuzzle(horses)

    p1.selectedHorse = null
    p1.wagerAmount = minOf(100, p1.bankroll)
    p1.locked = false
    p1.lastDelta = 0

    p2.selectedHorse = null
    p2.wagerAmount = minOf(100, p2.bankroll)
    p2.locked = false
    p2.lastDelta = 0

    phase = DerbyPhase.STUDY
    phaseTimer = settings.studyTimeSec.toFloat()
    phaseMax = phaseTimer
    raceElapsed = 0f
    statusBanner = "RACE $raceNumber/${settings.targetRaces}: STUDY CLUES!"
    snapshot = buildSnapshot()
  }

  private fun generateUniqueWinnerPuzzle(raceHorses: List<MutableHorse>): List<String> {
    val byRank = raceHorses.sortedBy { it.trueRank }
    val w1 = byRank[0]
    val w2 = byRank[1]
    val w3 = byRank[2]
    val w4 = byRank[3]

    val rankOf = IntArray(4) { i -> raceHorses[i].trueRank }
    val candidates = ArrayList<ClueSpec>()

    // 1. Top-2 exclusions using lane/specialty indirection
    candidates.add(
      ClueSpec(
        text = "The ${w3.specialty.label} (#${w3.laneIndex + 1} ${w3.name}) will NOT finish in the top 2.",
        testRankOfHorse = { r -> r[w3.laneIndex] >= 2 },
      ),
    )
    candidates.add(
      ClueSpec(
        text = "Lane #${w4.laneIndex + 1} (${w4.name}) misses the top 2 podium today.",
        testRankOfHorse = { r -> r[w4.laneIndex] >= 2 },
      ),
    )
    candidates.add(
      ClueSpec(
        text = "Neither ${w3.name} nor the ${w4.specialty.label} takes 1st place.",
        testRankOfHorse = { r -> r[w3.laneIndex] != 0 && r[w4.laneIndex] != 0 },
      ),
    )

    // 2. Pairwise relative clues
    candidates.add(
      ClueSpec(
        text = "${w1.name} finishes ahead of the ${w2.specialty.label} (${w2.name}).",
        testRankOfHorse = { r -> r[w1.laneIndex] < r[w2.laneIndex] },
      ),
    )
    candidates.add(
      ClueSpec(
        text = "Lane #${w2.laneIndex + 1} outruns ${w3.name} cleanly.",
        testRankOfHorse = { r -> r[w2.laneIndex] < r[w3.laneIndex] },
      ),
    )
    candidates.add(
      ClueSpec(
        text = "${w3.name} crosses the wire ahead of #${w4.laneIndex + 1} ${w4.name}.",
        testRankOfHorse = { r -> r[w3.laneIndex] < r[w4.laneIndex] },
      ),
    )
    candidates.add(
      ClueSpec(
        text = "The ${w1.specialty.label} defeats ${w3.name} on this track.",
        testRankOfHorse = { r -> r[w1.laneIndex] < r[w3.laneIndex] },
      ),
    )
    candidates.add(
      ClueSpec(
        text = "The ${w2.specialty.label} trails behind #${w1.laneIndex + 1} but finishes directly ahead of ${w3.name}.",
        testRankOfHorse = { r -> r[w1.laneIndex] < r[w2.laneIndex] && r[w2.laneIndex] + 1 == r[w3.laneIndex] },
      ),
    )

    // 3. Odd/Even gate clue
    val winnerEvenLane = (w1.laneIndex + 1) % 2 == 0
    candidates.add(
      ClueSpec(
        text = if (winnerEvenLane) {
          "The expected winner breaks from an EVEN gate (#2 or #4)."
        } else {
          "The expected winner breaks from an ODD gate (#1 or #3)."
        },
        testRankOfHorse = { r ->
          val winHorse = r.indexOfFirst { it == 0 }
          ((winHorse + 1) % 2 == 0) == winnerEvenLane
        },
      ),
    )

    // Verify candidate validity & greedily assemble minimal non-trivial 4-clue puzzle
    val validCandidates = candidates.filter { it.testRankOfHorse(rankOf) }.shuffled(rng)
    val selected = ArrayList<ClueSpec>()

    fun winningHorsesUnder(specs: List<ClueSpec>): Set<Int> {
      val winners = HashSet<Int>()
      for (perm in ALL_PERMS_4) {
        if (specs.all { it.testRankOfHorse(perm) }) {
          winners.add(perm.indexOfFirst { it == 0 })
        }
      }
      return winners
    }

    for (c in validCandidates) {
      selected.add(c)
      val possible = winningHorsesUnder(selected)
      if (possible.size == 1 && selected.size >= 4) break
    }

    // Fallback safety if 4 clues still allow multiple winners
    if (winningHorsesUnder(selected).size != 1) {
      for (c in validCandidates) {
        if (!selected.contains(c)) selected.add(c)
        if (winningHorsesUnder(selected).size == 1) break
      }
    }

    // Prune redundant clues while keeping >= 4 clues and unique expected winner
    var i = selected.lastIndex
    while (i >= 0 && selected.size > 4) {
      val candidateRemoved = selected.toMutableList().apply { removeAt(i) }
      if (winningHorsesUnder(candidateRemoved).size == 1) {
        selected.removeAt(i)
      }
      i--
    }

    return selected.map { it.text }
  }

  fun selectHorse(isP1: Boolean, horseIndex: Int) {
    if (winnerIsP1 != null || phase != DerbyPhase.BETTING) return
    val p = if (isP1) p1 else p2
    if (p.locked) return
    p.selectedHorse = horseIndex.coerceIn(0, 3)
    snapshot = buildSnapshot()
  }

  fun selectWager(isP1: Boolean, amount: Int) {
    if (winnerIsP1 != null || phase != DerbyPhase.BETTING) return
    val p = if (isP1) p1 else p2
    if (p.locked) return
    p.wagerAmount = amount.coerceIn(MIN_FREE_BANKROLL.coerceAtMost(p.bankroll), p.bankroll)
    snapshot = buildSnapshot()
  }

  fun lockBet(isP1: Boolean, outEvents: MutableList<DerbySoundEvent>): Boolean {
    if (winnerIsP1 != null || phase != DerbyPhase.BETTING) return false
    val p = if (isP1) p1 else p2
    if (p.locked || p.selectedHorse == null) return false
    p.wagerAmount = p.wagerAmount.coerceIn(1, p.bankroll)
    p.locked = true
    outEvents.add(DerbySoundEvent.BET_LOCKED)
    if (p1.locked && p2.locked) {
      startRace(outEvents)
    } else {
      snapshot = buildSnapshot()
    }
    return true
  }

  private fun enterBettingPhase(outEvents: MutableList<DerbySoundEvent>) {
    phase = DerbyPhase.BETTING
    phaseTimer = settings.betTimeSec.toFloat()
    phaseMax = phaseTimer
    statusBanner = "CLUES LOCKED! PICK HORSE & WAGER!"
    outEvents.add(DerbySoundEvent.GATE_BELL)
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      performCpuBet(outEvents)
    }
    snapshot = buildSnapshot()
  }

  private fun performCpuBet(outEvents: MutableList<DerbySoundEvent>) {
    val solveProb =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.45f
        CpuDifficulty.CHALLENGER -> 0.72f
        CpuDifficulty.ACE -> 0.94f
      }
    val pick =
      if (rng.nextFloat() < solveProb) {
        expectedWinnerIdx
      } else {
        (0..3).filter { it != expectedWinnerIdx }[rng.nextInt(3)]
      }
    val wagerFrac =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.25f
        CpuDifficulty.CHALLENGER -> 0.40f
        CpuDifficulty.ACE -> 0.60f
      }
    p2.selectedHorse = pick
    p2.wagerAmount = max(MIN_FREE_BANKROLL, ((p2.bankroll * wagerFrac) / 50f).toInt() * 50).coerceAtMost(p2.bankroll)
    p2.locked = true
    outEvents.add(DerbySoundEvent.BET_LOCKED)
  }

  private fun startRace(outEvents: MutableList<DerbySoundEvent>) {
    // Auto-lock selected picks or assign 0-wager pass if player didn't pick in time
    listOf(p1, p2).forEach { p ->
      if (!p.locked) {
        if (p.selectedHorse != null) {
          p.wagerAmount = p.wagerAmount.coerceIn(1, p.bankroll)
        } else {
          p.wagerAmount = 0
        }
        p.locked = true
      }
    }
    phase = DerbyPhase.RACING
    phaseTimer = RACE_DURATION_SEC
    phaseMax = RACE_DURATION_SEC
    raceElapsed = 0f
    statusBanner = "AND THEY'RE OFF!"
    outEvents.add(DerbySoundEvent.GATE_BELL)
    snapshot = buildSnapshot()
  }

  fun step(dt: Float, outEvents: MutableList<DerbySoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    when (phase) {
      DerbyPhase.STUDY -> {
        phaseTimer = max(0f, phaseTimer - dt)
        if (phaseTimer <= 0f) {
          enterBettingPhase(outEvents)
        }
      }

      DerbyPhase.BETTING -> {
        phaseTimer = max(0f, phaseTimer - dt)
        if (phaseTimer <= 0f) {
          startRace(outEvents)
        }
      }

      DerbyPhase.RACING -> {
        raceElapsed += dt
        phaseTimer = max(0f, RACE_DURATION_SEC - raceElapsed)
        val t = (raceElapsed / RACE_DURATION_SEC).coerceIn(0f, 1f)
        for (h in horses) {
          val rankFinishTarget =
            when (h.trueRank) {
              0 -> 1.03f
              1 -> 0.95f
              2 -> 0.88f
              else -> 0.80f
            }
          val midArc = sin(t * PI.toFloat()) * h.midRaceSurge
          h.progress = (t * rankFinishTarget + midArc).coerceIn(0f, 1.05f)
          h.stridePhase += dt * (11f - h.trueRank * 0.4f)
          if (h.progress >= 1.0f && h.finishRank == null) {
            h.finishRank = h.trueRank + 1
          }
        }
        if (raceElapsed >= RACE_DURATION_SEC) {
          settleRace(outEvents)
        }
      }

      DerbyPhase.RACE_RESULT -> {
        phaseTimer = max(0f, phaseTimer - dt)
        if (phaseTimer <= 0f) {
          if (raceNumber >= settings.targetRaces) {
            concludeMatch()
            snapshot = buildSnapshot()
            return true
          } else {
            setupRace(raceNumber + 1)
          }
        }
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun settleRace(outEvents: MutableList<DerbySoundEvent>) {
    val winnerHorse = horses[expectedWinnerIdx]
    lastWinnerHorseIndex = expectedWinnerIdx

    listOf(p1, p2).forEach { p ->
      if (p.selectedHorse != null && p.wagerAmount > 0) {
        if (p.selectedHorse == expectedWinnerIdx) {
          val profit = p.wagerAmount * (winnerHorse.oddsMult - 1)
          p.bankroll += profit
          p.lastDelta = profit
        } else {
          p.bankroll = max(MIN_FREE_BANKROLL, p.bankroll - p.wagerAmount)
          p.lastDelta = -p.wagerAmount
        }
      } else {
        p.lastDelta = 0
      }
    }

    phase = DerbyPhase.RACE_RESULT
    phaseTimer = RESULT_DURATION_SEC
    phaseMax = RESULT_DURATION_SEC
    statusBanner = "#${winnerHorse.laneIndex + 1} ${winnerHorse.name.uppercase()} WINS (${winnerHorse.oddsMult}x)!"
    outEvents.add(DerbySoundEvent.RACE_FINISH)
  }

  private fun concludeMatch() {
    winnerIsP1 = p1.bankroll >= p2.bankroll
    val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
    statusBanner =
      when {
        p1.bankroll > p2.bankroll -> "P1 DERBY CHAMPION (${p1.bankroll} – ${p2.bankroll} PTS)!"
        p2.bankroll > p1.bankroll -> "$opp DERBY CHAMPION (${p2.bankroll} – ${p1.bankroll} PTS)!"
        else -> "TIEBREAKER — P1 TAKES IT (${p1.bankroll} PTS)!"
      }
  }

  private fun buildSnapshot(): DerbySnapshot =
    DerbySnapshot(
      phase = phase,
      raceNumber = raceNumber,
      totalRaces = settings.targetRaces,
      phaseTimeLeftSec = phaseTimer,
      phaseTimeMaxSec = phaseMax,
      horses =
        horses.map { h ->
          DerbyHorseSnapshot(
            laneIndex = h.laneIndex,
            name = h.name,
            specialty = h.specialty.label,
            oddsMult = h.oddsMult,
            progress = h.progress,
            stridePhase = h.stridePhase,
            finishRank = h.finishRank,
          )
        },
      clues = clues,
      p1 = DerbyPlayerBetSnapshot(p1.bankroll, p1.selectedHorse, p1.wagerAmount, p1.locked, p1.lastDelta),
      p2 = DerbyPlayerBetSnapshot(p2.bankroll, p2.selectedHorse, p2.wagerAmount, p2.locked, p2.lastDelta),
      lastWinnerHorseIndex = lastWinnerHorseIndex,
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}
