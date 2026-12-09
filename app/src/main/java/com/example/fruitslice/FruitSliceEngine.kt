package com.example.fruitslice

import com.example.model.CpuDifficulty
import com.example.model.FruitSliceSettings
import com.example.model.FruitSliceVariant
import com.example.model.FruitSliceWinRule
import com.example.model.GameMode
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

enum class FruitSliceSoundEvent {
  BLADE_WHOOSH,
  FRUIT_SPLAT,
  COMBO_OR_GOLD_SPLAT,
  BOMB_BOOM,
}

enum class FruitKind(val points: Int, val radius: Float, val isHazard: Boolean = false) {
  WATERMELON(3, 0.072f),
  ORANGE(2, 0.056f),
  APPLE(2, 0.054f),
  PINEAPPLE(4, 0.066f),
  DRAGON_STAR(8, 0.058f),
  BOMB(-10, 0.062f, isHazard = true),
}

data class FruitItemSnapshot(
  val id: Int,
  val x: Float,
  val y: Float,
  val radius: Float,
  val angleRad: Float,
  val kind: FruitKind,
)

data class SlicedHalfSnapshot(
  val x: Float,
  val y: Float,
  val radius: Float,
  val angleRad: Float,
  val cutAngleRad: Float,
  val isLeftHalf: Boolean,
  val kind: FruitKind,
  val alpha: Float,
)

data class JuiceDropSnapshot(
  val x: Float,
  val y: Float,
  val radius: Float,
  val kind: FruitKind,
  val alpha: Float,
)

data class BladeSegmentSnapshot(
  val x0: Float,
  val y0: Float,
  val x1: Float,
  val y1: Float,
  val alpha: Float,
  val isP1: Boolean,
)

data class FruitPopupSnapshot(
  val x: Float,
  val y: Float,
  val text: String,
  val alpha: Float,
  val isP1: Boolean,
  val isPenalty: Boolean,
)

data class FruitBoardSnapshot(
  val fruits: List<FruitItemSnapshot>,
  val halves: List<SlicedHalfSnapshot>,
  val drops: List<JuiceDropSnapshot>,
  val blades: List<BladeSegmentSnapshot>,
  val popups: List<FruitPopupSnapshot>,
)

data class FruitSliceSnapshot(
  val variant: FruitSliceVariant = FruitSliceVariant.SPLIT_DOJO,
  val winRule: FruitSliceWinRule = FruitSliceWinRule.TIMED_RUSH,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val p1Lives: Int = 3,
  val p2Lives: Int = 3,
  val p1Combo: Int = 0,
  val p2Combo: Int = 0,
  val timeLeftSec: Float = 45f,
  val primaryBoard: FruitBoardSnapshot = FruitBoardSnapshot(emptyList(), emptyList(), emptyList(), emptyList(), emptyList()),
  val rivalBoard: FruitBoardSnapshot? = null,
  val statusBanner: String = "SWIPE TO SLICE FRUIT!",
  val winnerIsP1: Boolean? = null,
)

private class MutableFruit(
  val id: Int,
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var angleRad: Float,
  val angularVel: Float,
  val kind: FruitKind,
) {
  var enteredView: Boolean = false
  var sliced: Boolean = false
}

private class MutableHalf(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var angleRad: Float,
  val angularVel: Float,
  val cutAngleRad: Float,
  val isLeftHalf: Boolean,
  val kind: FruitKind,
  var life: Float = 0.85f,
  val maxLife: Float = 0.85f,
)

private class MutableDrop(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  val radius: Float,
  val kind: FruitKind,
  var life: Float = 0.45f,
  val maxLife: Float = 0.45f,
)

private class MutableBladeSeg(
  val x0: Float,
  val y0: Float,
  val x1: Float,
  val y1: Float,
  val isP1: Boolean,
  var life: Float = 0.18f,
  val maxLife: Float = 0.18f,
)

private class MutableFruitPopup(
  val x: Float,
  var y: Float,
  val text: String,
  val isP1: Boolean,
  val isPenalty: Boolean,
  var life: Float = 0.72f,
  val maxLife: Float = 0.72f,
)

private class MutableDojoBoard(
  private val rng: Random,
) {
  val fruits = ArrayList<MutableFruit>(20)
  val halves = ArrayList<MutableHalf>(24)
  val drops = ArrayList<MutableDrop>(48)
  val blades = ArrayList<MutableBladeSeg>(32)
  val popups = ArrayList<MutableFruitPopup>(12)
  var nextId = 1

  fun clear() {
    fruits.clear()
    halves.clear()
    drops.clear()
    blades.clear()
    popups.clear()
    nextId = 1
  }

  fun spawnWave(allowBombs: Boolean) {
    val count = 2 + rng.nextInt(3) // 2..4 items per toss
    for (i in 0 until count) {
      val x = 0.18f + rng.nextFloat() * 0.64f
      val y = 1.04f + i * 0.05f
      val vx = (0.50f - x) * 0.42f + (rng.nextFloat() * 2f - 1f) * 0.18f
      val vy = -(1.20f + rng.nextFloat() * 0.24f)
      val angVel = (rng.nextFloat() * 2f - 1f) * 3.8f
      val kind = rollKind(allowBombs && i > 0)
      fruits.add(MutableFruit(nextId++, x, y, vx, vy, rng.nextFloat() * 6.28f, angVel, kind))
    }
  }

  private fun rollKind(canBomb: Boolean): FruitKind {
    val r = rng.nextInt(100)
    return when {
      canBomb && r < 14 -> FruitKind.BOMB
      r < 22 -> FruitKind.DRAGON_STAR
      r < 42 -> FruitKind.PINEAPPLE
      r < 64 -> FruitKind.WATERMELON
      r < 82 -> FruitKind.ORANGE
      else -> FruitKind.APPLE
    }
  }

  fun step(
    dt: Float,
    gravity: Float,
    onFruitMissed: (MutableFruit) -> Unit,
  ) {
    val fIter = fruits.iterator()
    while (fIter.hasNext()) {
      val f = fIter.next()
      f.x += f.vx * dt
      f.y += f.vy * dt
      f.vy += gravity * dt
      f.angleRad += f.angularVel * dt
      if (f.y < 0.96f) f.enteredView = true
      if (f.enteredView && f.vy > 0f && f.y > 1.12f) {
        if (!f.sliced && !f.kind.isHazard) {
          onFruitMissed(f)
        }
        fIter.remove()
      }
    }

    val hIter = halves.iterator()
    while (hIter.hasNext()) {
      val h = hIter.next()
      h.x += h.vx * dt
      h.y += h.vy * dt
      h.vy += gravity * dt
      h.angleRad += h.angularVel * dt
      h.life -= dt
      if (h.life <= 0f || h.y > 1.18f) hIter.remove()
    }

    val dIter = drops.iterator()
    while (dIter.hasNext()) {
      val d = dIter.next()
      d.x += d.vx * dt
      d.y += d.vy * dt
      d.vy += gravity * 0.7f * dt
      d.life -= dt
      if (d.life <= 0f) dIter.remove()
    }

    val bIter = blades.iterator()
    while (bIter.hasNext()) {
      val b = bIter.next()
      b.life -= dt
      if (b.life <= 0f) bIter.remove()
    }

    val pIter = popups.iterator()
    while (pIter.hasNext()) {
      val p = pIter.next()
      p.y -= 0.14f * dt
      p.life -= dt
      if (p.life <= 0f) pIter.remove()
    }
  }

  fun spawnJuiceDrops(x: Float, y: Float, kind: FruitKind) {
    val count = if (kind.isHazard) 10 else 8
    for (i in 0 until count) {
      val ang = (i.toFloat() / count) * 6.283f + (rng.nextFloat() - 0.5f) * 0.4f
      val spd = 0.22f + rng.nextFloat() * 0.34f
      drops.add(
        MutableDrop(
          x = x,
          y = y,
          vx = cos(ang) * spd,
          vy = sin(ang) * spd - 0.12f,
          radius = 0.011f + rng.nextFloat() * 0.012f,
          kind = kind,
        ),
      )
    }
  }

  fun toSnapshot(): FruitBoardSnapshot =
    FruitBoardSnapshot(
      fruits =
        fruits.filter { !it.sliced }.map { f ->
          FruitItemSnapshot(f.id, f.x, f.y, f.kind.radius, f.angleRad, f.kind)
        },
      halves =
        halves.map { h ->
          SlicedHalfSnapshot(
            x = h.x,
            y = h.y,
            radius = h.kind.radius,
            angleRad = h.angleRad,
            cutAngleRad = h.cutAngleRad,
            isLeftHalf = h.isLeftHalf,
            kind = h.kind,
            alpha = (h.life / h.maxLife).coerceIn(0f, 1f),
          )
        },
      drops =
        drops.map { d ->
          JuiceDropSnapshot(d.x, d.y, d.radius, d.kind, (d.life / d.maxLife).coerceIn(0f, 1f))
        },
      blades =
        blades.map { b ->
          BladeSegmentSnapshot(b.x0, b.y0, b.x1, b.y1, (b.life / b.maxLife).coerceIn(0f, 1f), b.isP1)
        },
      popups =
        popups.map { p ->
          FruitPopupSnapshot(p.x, p.y, p.text, (p.life / p.maxLife).coerceIn(0f, 1f), p.isP1, p.isPenalty)
        },
    )
}

class FruitSliceEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    private const val GRAVITY = 1.15f
    private const val WAVE_INTERVAL_SEC = 1.48f
  }

  private var settings = FruitSliceSettings()
  private var rng = Random(1L)

  private var primary = MutableDojoBoard(rng)
  private var rival: MutableDojoBoard? = null

  private var p1Score = 0
  private var p2Score = 0
  private var p1Lives = 3
  private var p2Lives = 3
  private var p1Combo = 0
  private var p2Combo = 0
  private var p1ComboTimer = 0f
  private var p2ComboTimer = 0f
  private var p1WhooshCd = 0f
  private var p2WhooshCd = 0f

  private var timeLeftSec = 45f
  private var waveTimer = 0.45f
  private var cpuSliceTimer = 0.6f
  private var statusBanner = "SLICE FRUIT — DODGE BOMBS!"
  private var winnerIsP1: Boolean? = null

  var snapshot: FruitSliceSnapshot = buildSnapshot()
    private set

  init {
    resetMatch(FruitSliceSettings(), seed = 1L)
  }

  fun resetMatch(newSettings: FruitSliceSettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    p1Score = 0
    p2Score = 0
    p1Lives = 3
    p2Lives = 3
    p1Combo = 0
    p2Combo = 0
    p1ComboTimer = 0f
    p2ComboTimer = 0f
    p1WhooshCd = 0f
    p2WhooshCd = 0f
    timeLeftSec = newSettings.roundTimeSec.toFloat()
    waveTimer = 1.35f
    cpuSliceTimer = computeCpuDelay()
    winnerIsP1 = null

    primary = MutableDojoBoard(Random(seed + 23L)).apply {
      spawnWave(allowBombs = false)
    }
    rival =
      if (newSettings.variant == FruitSliceVariant.SHARED_CLASH) {
        null
      } else {
        MutableDojoBoard(Random(seed + 23L)).apply {
          spawnWave(allowBombs = false)
        }
      }

    statusBanner =
      if (newSettings.winRule == FruitSliceWinRule.TIMED_RUSH) {
        "HIGH SCORE IN ${newSettings.roundTimeSec}s WINS!"
      } else {
        "3 LIVES EACH — DON'T MISS OR HIT BOMBS!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: FruitSliceSettings) {
    val resetNeeded =
      newSettings.variant != settings.variant ||
        newSettings.winRule != settings.winRule ||
        newSettings.roundTimeSec != settings.roundTimeSec
    settings = newSettings
    if (resetNeeded && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  fun sliceSegment(
    isP1: Boolean,
    x0: Float,
    y0: Float,
    x1: Float,
    y1: Float,
    outEvents: MutableList<FruitSliceSoundEvent>,
  ) {
    if (winnerIsP1 != null) return
    val ax = x0.coerceIn(0f, 1f)
    val ay = y0.coerceIn(0f, 1f)
    val bx = x1.coerceIn(0f, 1f)
    val by = y1.coerceIn(0f, 1f)

    val segLen = hypot(bx - ax, by - ay)
    val board = if (isP1) primary else (rival ?: primary)
    board.blades.add(MutableBladeSeg(ax, ay, bx, by, isP1))
    if (segLen < 0.010f) {
      snapshot = buildSnapshot()
      return
    }

    if (isP1 && p1WhooshCd <= 0f) {
      p1WhooshCd = 0.22f
      outEvents.add(FruitSliceSoundEvent.BLADE_WHOOSH)
    } else if (!isP1 && p2WhooshCd <= 0f) {
      p2WhooshCd = 0.22f
      outEvents.add(FruitSliceSoundEvent.BLADE_WHOOSH)
    }

    val cutAngle = atan2(by - ay, bx - ax)
    val perpX = -sin(cutAngle)
    val perpY = cos(cutAngle)

    var anySliced = false
    for (fruit in board.fruits) {
      if (fruit.sliced) continue
      val dist = pointToSegmentDist(fruit.x, fruit.y, ax, ay, bx, by)
      if (dist <= fruit.kind.radius * 1.18f) {
        fruit.sliced = true
        anySliced = true
        board.spawnJuiceDrops(fruit.x, fruit.y, fruit.kind)

        if (fruit.kind.isHazard) {
          if (isP1) {
            p1Combo = 0
            p1ComboTimer = 0f
            p1Score = max(0, p1Score + fruit.kind.points)
            if (settings.winRule == FruitSliceWinRule.THREE_STRIKES) p1Lives--
          } else {
            p2Combo = 0
            p2ComboTimer = 0f
            p2Score = max(0, p2Score + fruit.kind.points)
            if (settings.winRule == FruitSliceWinRule.THREE_STRIKES) p2Lives--
          }
          val popText = if (settings.winRule == FruitSliceWinRule.THREE_STRIKES) "-1 LIFE!" else "${fruit.kind.points}"
          board.popups.add(MutableFruitPopup(fruit.x, fruit.y, popText, isP1, isPenalty = true))
          outEvents.add(FruitSliceSoundEvent.BOMB_BOOM)
        } else {
          // Spawn 2 separating halves
          val sepSpeed = 0.16f
          board.halves.add(
            MutableHalf(
              x = fruit.x - perpX * 0.015f,
              y = fruit.y - perpY * 0.015f,
              vx = fruit.vx - perpX * sepSpeed,
              vy = fruit.vy - perpY * sepSpeed - 0.08f,
              angleRad = fruit.angleRad,
              angularVel = -3.4f,
              cutAngleRad = cutAngle,
              isLeftHalf = true,
              kind = fruit.kind,
            ),
          )
          board.halves.add(
            MutableHalf(
              x = fruit.x + perpX * 0.015f,
              y = fruit.y + perpY * 0.015f,
              vx = fruit.vx + perpX * sepSpeed,
              vy = fruit.vy + perpY * sepSpeed - 0.08f,
              angleRad = fruit.angleRad,
              angularVel = 3.4f,
              cutAngleRad = cutAngle,
              isLeftHalf = false,
              kind = fruit.kind,
            ),
          )

          val combo =
            if (isP1) {
              p1Combo++
              p1ComboTimer = 0.26f
              p1Combo
            } else {
              p2Combo++
              p2ComboTimer = 0.26f
              p2Combo
            }
          val bonus = if (combo >= 3) combo else 0
          val gained = fruit.kind.points + bonus
          if (isP1) p1Score += gained else p2Score += gained

          val label =
            when {
              combo >= 3 -> "${combo}x +$gained!"
              else -> "+$gained"
            }
          board.popups.add(MutableFruitPopup(fruit.x, fruit.y, label, isP1, isPenalty = false))
          outEvents.add(
            if (combo >= 3 || fruit.kind == FruitKind.DRAGON_STAR) FruitSliceSoundEvent.COMBO_OR_GOLD_SPLAT
            else FruitSliceSoundEvent.FRUIT_SPLAT,
          )
        }
      }
    }

    if (anySliced) {
      board.fruits.removeAll { it.sliced }
      checkLivesVictory()
    }
    snapshot = buildSnapshot()
  }

  fun step(dt: Float, outEvents: MutableList<FruitSliceSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    p1WhooshCd = max(0f, p1WhooshCd - dt)
    p2WhooshCd = max(0f, p2WhooshCd - dt)

    if (p1ComboTimer > 0f) {
      p1ComboTimer -= dt
      if (p1ComboTimer <= 0f) p1Combo = 0
    }
    if (p2ComboTimer > 0f) {
      p2ComboTimer -= dt
      if (p2ComboTimer <= 0f) p2Combo = 0
    }

    primary.step(dt, GRAVITY) { missed ->
      if (settings.winRule == FruitSliceWinRule.THREE_STRIKES && rival != null) {
        p1Lives--
        primary.popups.add(MutableFruitPopup(missed.x.coerceIn(0.1f, 0.9f), 0.90f, "MISS -1", isP1 = true, isPenalty = true))
      }
    }
    rival?.step(dt, GRAVITY) { missed ->
      if (settings.winRule == FruitSliceWinRule.THREE_STRIKES) {
        p2Lives--
        rival?.popups?.add(MutableFruitPopup(missed.x.coerceIn(0.1f, 0.9f), 0.90f, "MISS -1", isP1 = false, isPenalty = true))
      }
    }

    if (checkLivesVictory()) {
      snapshot = buildSnapshot()
      return true
    }

    waveTimer -= dt
    if (waveTimer <= 0f) {
      waveTimer = WAVE_INTERVAL_SEC
      val allowBombs = true
      primary.spawnWave(allowBombs)
      rival?.spawnWave(allowBombs)
    }

    if (settings.winRule == FruitSliceWinRule.TIMED_RUSH) {
      timeLeftSec = max(0f, timeLeftSec - dt)
      if (timeLeftSec <= 0f) {
        concludeByScore()
        snapshot = buildSnapshot()
        return true
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      cpuSliceTimer -= dt
      if (cpuSliceTimer <= 0f) {
        cpuSliceTimer = computeCpuDelay()
        performCpuSlice(outEvents)
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun checkLivesVictory(): Boolean {
    if (settings.winRule != FruitSliceWinRule.THREE_STRIKES) return false
    if (p1Lives <= 0 && p2Lives <= 0) {
      concludeByScore()
      return true
    }
    if (p1Lives <= 0) {
      winnerIsP1 = false
      val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
      statusBanner = "$opp SURVIVED ($p2Score – $p1Score)!"
      return true
    }
    if (p2Lives <= 0) {
      winnerIsP1 = true
      statusBanner = "P1 NINJA SURVIVOR ($p1Score – $p2Score)!"
      return true
    }
    return false
  }

  private fun concludeByScore() {
    winnerIsP1 = p1Score >= p2Score
    val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
    statusBanner =
      when {
        p1Score > p2Score -> "P1 MASTER BLADE ($p1Score – $p2Score)!"
        p2Score > p1Score -> "$opp MASTER BLADE ($p2Score – $p1Score)!"
        else -> "TIEBREAKER — P1 TAKES IT ($p1Score PTS)!"
      }
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.65f + rng.nextFloat() * 0.28f
      CpuDifficulty.CHALLENGER -> 0.40f + rng.nextFloat() * 0.18f
      CpuDifficulty.ACE -> 0.24f + rng.nextFloat() * 0.12f
    }

  private fun performCpuSlice(outEvents: MutableList<FruitSliceSoundEvent>) {
    val board = rival ?: primary
    val targets =
      board.fruits.filter { !it.sliced && !it.kind.isHazard && it.y in 0.14f..0.78f && it.x in 0.08f..0.92f }
    if (targets.isEmpty()) return

    val chosen =
      if (settings.cpuDifficulty == CpuDifficulty.ACE) {
        targets.maxByOrNull { it.kind.points } ?: targets.first()
      } else {
        targets[rng.nextInt(targets.size)]
      }

    // Small chance Rookie accidentally hits nearby bomb or whiffs slightly
    val whiff = settings.cpuDifficulty == CpuDifficulty.ROOKIE && rng.nextFloat() < 0.18f
    val dx = 0.09f
    val dy = if (rng.nextBoolean()) 0.07f else -0.07f
    val ox = if (whiff) 0.09f else 0f
    sliceSegment(
      isP1 = false,
      x0 = chosen.x - dx + ox,
      y0 = chosen.y - dy,
      x1 = chosen.x + dx + ox,
      y1 = chosen.y + dy,
      outEvents = outEvents,
    )
  }

  private fun pointToSegmentDist(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
    val dx = x2 - x1
    val dy = y2 - y1
    val lenSq = dx * dx + dy * dy
    if (lenSq <= 0.00001f) return hypot(px - x1, py - y1)
    val t = (((px - x1) * dx + (py - y1) * dy) / lenSq).coerceIn(0f, 1f)
    return hypot(px - (x1 + dx * t), py - (y1 + dy * t))
  }

  private fun buildSnapshot(): FruitSliceSnapshot =
    FruitSliceSnapshot(
      variant = settings.variant,
      winRule = settings.winRule,
      p1Score = p1Score,
      p2Score = p2Score,
      p1Lives = p1Lives,
      p2Lives = p2Lives,
      p1Combo = p1Combo,
      p2Combo = p2Combo,
      timeLeftSec = timeLeftSec,
      primaryBoard = primary.toSnapshot(),
      rivalBoard = rival?.toSnapshot(),
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}
