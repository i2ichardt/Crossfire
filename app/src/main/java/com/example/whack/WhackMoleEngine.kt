package com.example.whack

import com.example.model.GameMode
import com.example.model.WhackMoleSettings
import com.example.model.WhackVariant
import kotlin.math.max
import kotlin.random.Random

enum class WhackSoundEvent {
  HIT_NORMAL,
  HIT_GOLDEN,
  HIT_ARMOR_CRACK,
  HIT_BOSS_KO,
  HIT_BOMB,
  MISS_THUD,
}

enum class MoleKind {
  NORMAL,
  GOLDEN,
  HELMET,
  SPEEDY,
  BOSS_MOLE,
  BOMB,
}

data class MoleHoleState(
  val index: Int,
  val kind: MoleKind? = null,
  val popFrac: Float = 0f, // 0f hidden -> 1f fully emerged
  val hp: Int = 0,
  val maxHp: Int = 1,
  val whackedFlash: Float = 0f, // >0f shows dizzy stars / bonk splat
  val bombFlash: Float = 0f,
  val lastHitByP1: Boolean = true,
)

data class WhackPopup(
  val id: Int,
  val holeIndex: Int,
  val text: String,
  val isGood: Boolean,
  val isGold: Boolean,
  val life: Float,
)

data class WhackPlayerBoard(
  val score: Int = 0,
  val whacks: Int = 0,
  val streak: Int = 0,
  val bestStreak: Int = 0,
  val multiplier: Int = 1,
  val holes: List<MoleHoleState> = List(9) { MoleHoleState(it) },
  val popups: List<WhackPopup> = emptyList(),
)

data class WhackMoleSnapshot(
  val isCoop: Boolean = false,
  val p1: WhackPlayerBoard = WhackPlayerBoard(),
  val p2: WhackPlayerBoard = WhackPlayerBoard(),
  // Co-Op shared 12-hole board (4 rows x 3 cols)
  val coopHoles: List<MoleHoleState> = List(12) { MoleHoleState(it) },
  val coopPopups: List<WhackPopup> = emptyList(),
  val coopScore: Int = 0,
  val coopTarget: Int = 750,
  val coopStreak: Int = 0,
  val coopBestStreak: Int = 0,
  val coopP1Hits: Int = 0,
  val coopP2Hits: Int = 0,
  val coopBossesDefeated: Int = 0,
  val remainingSec: Float = 60f,
  val totalSec: Float = 60f,
  val winnerIsP1: Boolean? = null,
  val isTie: Boolean = false,
  val coopVictory: Boolean? = null,
)

class WhackMoleEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
  }

  private class MutableHole(val index: Int) {
    var kind: MoleKind? = null
    var timer = 0f
    var duration = 1f
    var hp = 0
    var maxHp = 1
    var whackedFlash = 0f
    var bombFlash = 0f
    var lastHitByP1 = true
    var active = false

    fun clear() {
      kind = null
      timer = 0f
      duration = 1f
      hp = 0
      maxHp = 1
      active = false
    }

    fun popFrac(): Float {
      if (!active || kind == null) return 0f
      val t = timer
      val rise = 0.14f
      val fall = 0.16f
      return when {
        t < rise -> (t / rise).coerceIn(0f, 1f)
        t > duration - fall -> ((duration - t) / fall).coerceIn(0f, 1f)
        else -> 1f
      }
    }
  }

  private class MutablePopup(
    val id: Int,
    val holeIndex: Int,
    val text: String,
    val isGood: Boolean,
    val isGold: Boolean,
    var life: Float = 1f,
  )

  private class MutableBoard(holeCount: Int) {
    var score = 0
    var whacks = 0
    var streak = 0
    var bestStreak = 0
    val holes = List(holeCount) { MutableHole(it) }
    val popups = mutableListOf<MutablePopup>()
  }

  private var settings = WhackMoleSettings()
  private var rng = Random(System.nanoTime())
  private var nextPopupId = 1

  private val p1Board = MutableBoard(9)
  private val p2Board = MutableBoard(9)
  private val coopBoard = MutableBoard(12)
  private var coopP1Hits = 0
  private var coopP2Hits = 0
  private var coopBossesDefeated = 0

  private var spawnTimer = 0.45f
  private var coopBossCooldown = 10f
  private var remainingSec = 60f
  private var totalSec = 60f
  private var matchOver = false
  private var winnerIsP1: Boolean? = null
  private var isTie = false
  private var coopVictory: Boolean? = null

  private var cpuReactTimer = 0.45f

  var snapshot: WhackMoleSnapshot = WhackMoleSnapshot()
    private set

  fun updateLiveSettings(newSettings: WhackMoleSettings) {
    settings = newSettings
  }

  fun resetMatch(newSettings: WhackMoleSettings) {
    settings = newSettings
    rng = Random(System.nanoTime())
    nextPopupId = 1
    resetBoard(p1Board)
    resetBoard(p2Board)
    resetBoard(coopBoard)
    coopP1Hits = 0
    coopP2Hits = 0
    coopBossesDefeated = 0
    spawnTimer = 0.35f
    coopBossCooldown = 9f
    totalSec = newSettings.timerOption.seconds.toFloat()
    remainingSec = totalSec
    matchOver = false
    winnerIsP1 = null
    isTie = false
    coopVictory = null
    cpuReactTimer = 0.40f
    snapshot = buildSnapshot()
  }

  private fun resetBoard(b: MutableBoard) {
    b.score = 0
    b.whacks = 0
    b.streak = 0
    b.bestStreak = 0
    b.holes.forEach { h ->
      h.clear()
      h.whackedFlash = 0f
      h.bombFlash = 0f
    }
    b.popups.clear()
  }

  private fun multiplierFor(streak: Int): Int =
    when {
      streak >= 10 -> 3
      streak >= 5 -> 2
      else -> 1
    }

  fun whackCompetitive(isP1: Boolean, holeIndex: Int, events: MutableList<WhackSoundEvent>) {
    if (matchOver || settings.variant != WhackVariant.COMPETITIVE_DUEL) return
    val board = if (isP1) p1Board else p2Board
    if (holeIndex !in board.holes.indices) return
    processWhack(board, holeIndex, isP1 = isP1, isCoop = false, events = events)
  }

  fun whackCoop(holeIndex: Int, isP1: Boolean, events: MutableList<WhackSoundEvent>) {
    if (matchOver || settings.variant != WhackVariant.COOP_TEAM) return
    if (holeIndex !in coopBoard.holes.indices) return
    processWhack(coopBoard, holeIndex, isP1 = isP1, isCoop = true, events = events)
  }

  private fun processWhack(
    board: MutableBoard,
    holeIndex: Int,
    isP1: Boolean,
    isCoop: Boolean,
    events: MutableList<WhackSoundEvent>,
  ) {
    val hole = board.holes[holeIndex]
    val kind = hole.kind
    if (!hole.active || kind == null || hole.popFrac() < 0.15f) {
      events.add(WhackSoundEvent.MISS_THUD)
      return
    }

    hole.lastHitByP1 = isP1
    if (kind == MoleKind.BOMB) {
      hole.clear()
      hole.bombFlash = 1f
      board.score = (board.score - 25).coerceAtLeast(0)
      board.streak = 0
      board.popups.add(MutablePopup(nextPopupId++, holeIndex, "BOOM -25!", isGood = false, isGold = false))
      events.add(WhackSoundEvent.HIT_BOMB)
      return
    }

    hole.hp--
    if (hole.hp > 0) {
      // Cracked Helmet or damaged Boss Mole!
      hole.whackedFlash = 0.65f
      val msg = if (kind == MoleKind.BOSS_MOLE) "SMASH! (${hole.hp} HP)" else "CRACK!"
      board.popups.add(MutablePopup(nextPopupId++, holeIndex, msg, isGood = true, isGold = false))
      events.add(WhackSoundEvent.HIT_ARMOR_CRACK)
      if (isCoop) {
        if (isP1) coopP1Hits++ else coopP2Hits++
      }
      return
    }

    // Mole defeated!
    hole.clear()
    hole.whackedFlash = 1f
    board.whacks++
    board.streak++
    if (board.streak > board.bestStreak) board.bestStreak = board.streak
    if (isCoop) {
      if (isP1) coopP1Hits++ else coopP2Hits++
      if (kind == MoleKind.BOSS_MOLE) coopBossesDefeated++
    }

    val mult = multiplierFor(board.streak)
    val basePts =
      when (kind) {
        MoleKind.NORMAL -> 10
        MoleKind.SPEEDY -> 25
        MoleKind.GOLDEN -> 30
        MoleKind.HELMET -> 35
        MoleKind.BOSS_MOLE -> 80
        MoleKind.BOMB -> 0
      }
    val pts = if (kind == MoleKind.BOSS_MOLE) basePts + (mult - 1) * 20 else basePts * mult
    board.score += pts

    val label =
      when (kind) {
        MoleKind.BOSS_MOLE -> "BOSS KO! +$pts"
        MoleKind.GOLDEN -> "GOLD +$pts!"
        MoleKind.HELMET -> "SMASH +$pts!"
        MoleKind.SPEEDY -> "FAST +$pts!"
        else -> if (mult > 1) "×$mult +$pts" else "+$pts"
      }
    val isGold = kind == MoleKind.GOLDEN || kind == MoleKind.BOSS_MOLE || mult >= 2
    board.popups.add(MutablePopup(nextPopupId++, holeIndex, label, isGood = true, isGold = isGold))

    events.add(
      when (kind) {
        MoleKind.BOSS_MOLE -> WhackSoundEvent.HIT_BOSS_KO
        MoleKind.GOLDEN -> WhackSoundEvent.HIT_GOLDEN
        else -> WhackSoundEvent.HIT_NORMAL
      },
    )
  }

  fun step(dt: Float, events: MutableList<WhackSoundEvent>): Boolean {
    if (matchOver) return true

    remainingSec = (remainingSec - dt).coerceAtLeast(0f)
    val elapsedFrac = (1f - remainingSec / totalSec).coerceIn(0f, 1f)
    val paceMult = settings.speedTier.speedMult * (1f + elapsedFrac * 0.45f)

    if (settings.variant == WhackVariant.COOP_TEAM) {
      stepCoopWave(dt, paceMult)
      stepBoardHoles(coopBoard, dt)
      if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
        stepCpuCoopPartner(dt, events)
      }
      // Check Co-Op goal victory or time expiry
      if (coopBoard.score >= settings.coopGoal.targetScore) {
        matchOver = true
        coopVictory = true
      } else if (remainingSec <= 0f) {
        matchOver = true
        coopVictory = false
      }
    } else {
      stepCompetitiveWave(dt, paceMult)
      stepBoardHoles(p1Board, dt)
      stepBoardHoles(p2Board, dt)
      if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
        stepCpuCompetitiveRival(dt, events)
      }
      if (remainingSec <= 0f) {
        matchOver = true
        when {
          p1Board.score > p2Board.score -> { winnerIsP1 = true; isTie = false }
          p2Board.score > p1Board.score -> { winnerIsP1 = false; isTie = false }
          else -> { winnerIsP1 = null; isTie = true }
        }
      }
    }

    snapshot = buildSnapshot()
    return matchOver
  }

  private fun pickMoleKind(allowBoss: Boolean): MoleKind {
    if (allowBoss) return MoleKind.BOSS_MOLE
    val r = rng.nextFloat()
    return when {
      r < 0.13f -> MoleKind.BOMB
      r < 0.25f -> MoleKind.GOLDEN
      r < 0.40f -> MoleKind.HELMET
      r < 0.54f -> MoleKind.SPEEDY
      else -> MoleKind.NORMAL
    }
  }

  private fun durationFor(kind: MoleKind, paceMult: Float): Float {
    val base =
      when (kind) {
        MoleKind.NORMAL -> 1.55f
        MoleKind.GOLDEN -> 1.15f
        MoleKind.HELMET -> 2.15f
        MoleKind.SPEEDY -> 0.95f
        MoleKind.BOSS_MOLE -> 3.80f
        MoleKind.BOMB -> 1.50f
      }
    return (base / paceMult).coerceIn(0.68f, 3.80f)
  }

  private fun hpFor(kind: MoleKind): Int =
    when (kind) {
      MoleKind.HELMET -> 2
      MoleKind.BOSS_MOLE -> 5
      else -> 1
    }

  private fun stepCompetitiveWave(dt: Float, paceMult: Float) {
    spawnTimer -= dt
    if (spawnTimer > 0f) return
    spawnTimer = (0.72f / paceMult).coerceIn(0.28f, 0.85f)

    // Pick a hole index that is free on BOTH cabinets so P1 and P2 get 100% identical waves!
    val freeIndices = (0..8).filter { !p1Board.holes[it].active && !p2Board.holes[it].active }
    val idx = freeIndices.randomOrNull(rng) ?: return
    val kind = pickMoleKind(allowBoss = false)
    val dur = durationFor(kind, paceMult)
    val hp = hpFor(kind)
    spawnIntoHole(p1Board.holes[idx], kind, dur, hp)
    spawnIntoHole(p2Board.holes[idx], kind, dur, hp)
  }

  private fun stepCoopWave(dt: Float, paceMult: Float) {
    coopBossCooldown -= dt
    spawnTimer -= dt
    if (spawnTimer > 0f) return
    spawnTimer = (0.50f / paceMult).coerceIn(0.20f, 0.62f)

    val free = coopBoard.holes.filter { !it.active }
    if (free.isEmpty()) return
    val hole = free.random(rng)
    val spawnBoss = coopBossCooldown <= 0f && coopBoard.holes.none { it.active && it.kind == MoleKind.BOSS_MOLE }
    if (spawnBoss) coopBossCooldown = 12f

    val kind = pickMoleKind(allowBoss = spawnBoss)
    spawnIntoHole(hole, kind, durationFor(kind, paceMult), hpFor(kind))
  }

  private fun spawnIntoHole(h: MutableHole, kind: MoleKind, duration: Float, hp: Int) {
    h.kind = kind
    h.timer = 0f
    h.duration = duration
    h.hp = hp
    h.maxHp = hp
    h.active = true
  }

  private fun stepBoardHoles(board: MutableBoard, dt: Float) {
    for (h in board.holes) {
      if (h.whackedFlash > 0f) h.whackedFlash = (h.whackedFlash - dt * 3.0f).coerceAtLeast(0f)
      if (h.bombFlash > 0f) h.bombFlash = (h.bombFlash - dt * 2.4f).coerceAtLeast(0f)
      if (h.active) {
        h.timer += dt
        if (h.timer >= h.duration) {
          // Missed a non-bomb mole breaks streak!
          if (h.kind != null && h.kind != MoleKind.BOMB) {
            board.streak = 0
          }
          h.clear()
        }
      }
    }
    val iter = board.popups.iterator()
    while (iter.hasNext()) {
      val p = iter.next()
      p.life -= dt * 1.45f
      if (p.life <= 0f) iter.remove()
    }
  }

  private fun stepCpuCompetitiveRival(dt: Float, events: MutableList<WhackSoundEvent>) {
    cpuReactTimer -= dt
    if (cpuReactTimer > 0f) return
    val lvl = settings.cpuDifficulty.level // 1..10
    val delay = (0.76f - lvl * 0.056f).coerceIn(0.18f, 0.72f)
    cpuReactTimer = delay + rng.nextFloat() * 0.14f

    val targets = p2Board.holes.filter { it.active && it.popFrac() >= 0.45f }
    if (targets.isEmpty()) return

    val bombMistakeProb = (0.14f - lvl * 0.012f).coerceIn(0.01f, 0.13f)
    val chosen =
      if (rng.nextFloat() < bombMistakeProb) {
        targets.random(rng)
      } else {
        targets
          .filter { it.kind != MoleKind.BOMB }
          .maxByOrNull {
            when (it.kind) {
              MoleKind.GOLDEN -> 4
              MoleKind.HELMET -> 3
              MoleKind.SPEEDY -> 2
              else -> 1
            }
          }
      }
    if (chosen != null) {
      processWhack(p2Board, chosen.index, isP1 = false, isCoop = false, events = events)
    }
  }

  private fun stepCpuCoopPartner(dt: Float, events: MutableList<WhackSoundEvent>) {
    cpuReactTimer -= dt
    if (cpuReactTimer > 0f) return
    val lvl = settings.cpuDifficulty.level
    val delay = (0.68f - lvl * 0.048f).coerceIn(0.18f, 0.65f)
    cpuReactTimer = delay + rng.nextFloat() * 0.12f

    val targets = coopBoard.holes.filter { it.active && it.kind != MoleKind.BOMB && it.popFrac() >= 0.35f }
    val best =
      targets.maxByOrNull {
        when (it.kind) {
          MoleKind.BOSS_MOLE -> 5
          MoleKind.GOLDEN -> 4
          MoleKind.HELMET -> 3
          MoleKind.SPEEDY -> 2
          else -> 1
        }
      }
    if (best != null) {
      processWhack(coopBoard, best.index, isP1 = false, isCoop = true, events = events)
    }
  }

  private fun snapshotHole(h: MutableHole): MoleHoleState =
    MoleHoleState(
      index = h.index,
      kind = h.kind,
      popFrac = h.popFrac(),
      hp = h.hp,
      maxHp = h.maxHp,
      whackedFlash = h.whackedFlash,
      bombFlash = h.bombFlash,
      lastHitByP1 = h.lastHitByP1,
    )

  private fun snapshotBoard(b: MutableBoard): WhackPlayerBoard =
    WhackPlayerBoard(
      score = b.score,
      whacks = b.whacks,
      streak = b.streak,
      bestStreak = b.bestStreak,
      multiplier = multiplierFor(b.streak),
      holes = b.holes.map { snapshotHole(it) },
      popups = b.popups.map { WhackPopup(it.id, it.holeIndex, it.text, it.isGood, it.isGold, it.life.coerceIn(0f, 1f)) },
    )

  private fun buildSnapshot(): WhackMoleSnapshot =
    WhackMoleSnapshot(
      isCoop = settings.variant == WhackVariant.COOP_TEAM,
      p1 = snapshotBoard(p1Board),
      p2 = snapshotBoard(p2Board),
      coopHoles = coopBoard.holes.map { snapshotHole(it) },
      coopPopups = coopBoard.popups.map { WhackPopup(it.id, it.holeIndex, it.text, it.isGood, it.isGold, it.life.coerceIn(0f, 1f)) },
      coopScore = coopBoard.score,
      coopTarget = settings.coopGoal.targetScore,
      coopStreak = coopBoard.streak,
      coopBestStreak = coopBoard.bestStreak,
      coopP1Hits = coopP1Hits,
      coopP2Hits = coopP2Hits,
      coopBossesDefeated = coopBossesDefeated,
      remainingSec = remainingSec,
      totalSec = totalSec,
      winnerIsP1 = winnerIsP1,
      isTie = isTie,
      coopVictory = coopVictory,
    )
}
