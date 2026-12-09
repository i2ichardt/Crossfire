package com.example.gallery

import com.example.model.CpuDifficulty
import com.example.model.GallerySettings
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.random.Random

enum class GallerySoundEvent {
  GUN_FIRE,
  TARGET_HIT,
  GOLDEN_HIT,
  PENALTY_HIT,
  DRY_CLICK,
}

enum class GalleryTargetKind(val points: Int, val radius: Float) {
  DUCK_OR_BOTTLE(100, 0.068f),
  BULLSEYE_OR_STAR(250, 0.056f),
  GOLDEN_PRIZE(500, 0.048f),
  BOMB_PENALTY(-150, 0.060f),
}

data class GalleryTargetSnapshot(
  val id: Int,
  val laneRow: Int, // 0=top shelf, 1=mid shelf, 2=bot shelf
  val x: Float,
  val y: Float,
  val radius: Float,
  val kind: GalleryTargetKind,
  val knockedDown: Boolean,
  val flipProgress: Float,
  val facingRight: Boolean,
)

data class GalleryPopupSnapshot(
  val x: Float,
  val y: Float,
  val text: String,
  val alpha: Float,
  val isP1: Boolean,
  val isPenalty: Boolean,
)

data class GalleryRangeSnapshot(
  val targets: List<GalleryTargetSnapshot>,
  val popups: List<GalleryPopupSnapshot>,
  val muzzleFlashX: Float?,
  val muzzleFlashY: Float?,
  val muzzleFlashTimer: Float,
)

data class GallerySnapshot(
  val variant: GalleryVariant = GalleryVariant.CARNIVAL_DUCKS,
  val winRule: GalleryWinRule = GalleryWinRule.TIMED,
  val p1Score: Int = 0,
  val p2Score: Int = 0,
  val p1ShotsLeft: Int = 20,
  val p2ShotsLeft: Int = 20,
  val p1Streak: Int = 0,
  val p2Streak: Int = 0,
  val timeLeftSec: Float = 45f,
  val timeMaxSec: Float = 45f,
  val primaryRange: GalleryRangeSnapshot = GalleryRangeSnapshot(emptyList(), emptyList(), null, null, 0f),
  val rivalRange: GalleryRangeSnapshot? = null,
  val statusBanner: String = "AIM & TAP TARGETS TO SCORE!",
  val winnerIsP1: Boolean? = null,
)

private class MutableTarget(
  val id: Int,
  val laneRow: Int,
  var x: Float,
  val y: Float,
  var vx: Float,
  val kind: GalleryTargetKind,
) {
  var knockedDown: Boolean = false
  var flipTimer: Float = 0f
  var respawnDelay: Float = 0f
}

private class MutablePopup(
  val x: Float,
  var y: Float,
  val text: String,
  var life: Float,
  val maxLife: Float,
  val isP1: Boolean,
  val isPenalty: Boolean,
)

private class MutableRange(
  private val rng: Random,
) {
  val targets = ArrayList<MutableTarget>(18)
  val popups = ArrayList<MutablePopup>(12)
  var nextTargetId = 1
  var flashX: Float? = null
  var flashY: Float? = null
  var flashTimer: Float = 0f

  fun populateInitialShelves() {
    targets.clear()
    popups.clear()
    nextTargetId = 1
    flashX = null
    flashY = null
    flashTimer = 0f
    // 3 shelves at y = 0.24f, 0.50f, 0.76f
    val shelfYs = floatArrayOf(0.24f, 0.50f, 0.76f)
    val shelfSpeeds = floatArrayOf(0.32f, -0.44f, 0.56f)
    for (row in 0 until 3) {
      val count = 4
      for (i in 0 until count) {
        val x = 0.14f + i * 0.26f
        val kind = rollTargetKind(row, i)
        targets.add(MutableTarget(nextTargetId++, row, x, shelfYs[row], shelfSpeeds[row], kind))
      }
    }
  }

  private fun rollTargetKind(row: Int, slot: Int): GalleryTargetKind {
    val r = rng.nextInt(100)
    return when {
      r < 12 -> GalleryTargetKind.BOMB_PENALTY
      r < 24 -> GalleryTargetKind.GOLDEN_PRIZE
      r < 54 -> GalleryTargetKind.BULLSEYE_OR_STAR
      else -> GalleryTargetKind.DUCK_OR_BOTTLE
    }
  }

  fun step(dt: Float) {
    flashTimer = max(0f, flashTimer - dt)
    if (flashTimer <= 0f) {
      flashX = null
      flashY = null
    }

    val pIter = popups.iterator()
    while (pIter.hasNext()) {
      val p = pIter.next()
      p.y -= 0.14f * dt
      p.life -= dt
      if (p.life <= 0f) pIter.remove()
    }

    for (t in targets) {
      t.x += t.vx * dt
      if (t.vx > 0f && t.x > 1.12f) {
        t.x = -0.12f
        if (t.knockedDown) {
          t.knockedDown = false
          t.flipTimer = 0f
        }
      } else if (t.vx < 0f && t.x < -0.12f) {
        t.x = 1.12f
        if (t.knockedDown) {
          t.knockedDown = false
          t.flipTimer = 0f
        }
      }

      if (t.knockedDown) {
        t.flipTimer = (t.flipTimer + dt * 5.2f).coerceAtMost(1f)
        t.respawnDelay -= dt
        if (t.respawnDelay <= 0f) {
          t.knockedDown = false
          t.flipTimer = 0f
        }
      }
    }
  }

  fun toSnapshot(): GalleryRangeSnapshot =
    GalleryRangeSnapshot(
      targets =
        targets.map {
          GalleryTargetSnapshot(
            id = it.id,
            laneRow = it.laneRow,
            x = it.x,
            y = it.y,
            radius = it.kind.radius,
            kind = it.kind,
            knockedDown = it.knockedDown,
            flipProgress = it.flipTimer,
            facingRight = it.vx >= 0f,
          )
        },
      popups =
        popups.map {
          GalleryPopupSnapshot(
            x = it.x,
            y = it.y,
            text = it.text,
            alpha = (it.life / it.maxLife).coerceIn(0f, 1f),
            isP1 = it.isP1,
            isPenalty = it.isPenalty,
          )
        },
      muzzleFlashX = flashX,
      muzzleFlashY = flashY,
      muzzleFlashTimer = flashTimer,
    )
}

class GalleryEngine {
  companion object {
    const val FIXED_DT = 1f / 90f
    const val RANGE_W = 1.0f
    const val RANGE_H = 1.0f
    private const val FIRE_COOLDOWN_SEC = 0.16f
  }

  private var settings = GallerySettings()
  private var rng = Random(System.currentTimeMillis())

  private var primary = MutableRange(rng)
  private var rival: MutableRange? = null

  private var p1Score = 0
  private var p2Score = 0
  private var p1ShotsLeft = 20
  private var p2ShotsLeft = 20
  private var p1Cooldown = 0f
  private var p2Cooldown = 0f
  private var p1Streak = 0
  private var p2Streak = 0
  private var timeLeftSec = 45f
  private var cpuFireTimer = 0.7f
  private var statusBanner = "SHOOT TARGETS — DODGE PENALTIES!"
  private var winnerIsP1: Boolean? = null

  var snapshot: GallerySnapshot = buildSnapshot()
    private set

  init {
    resetMatch(GallerySettings(), seed = 1L)
  }

  fun resetMatch(newSettings: GallerySettings, seed: Long = System.currentTimeMillis()) {
    settings = newSettings
    rng = Random(seed)
    p1Score = 0
    p2Score = 0
    p1ShotsLeft = newSettings.maxShots
    p2ShotsLeft = newSettings.maxShots
    p1Cooldown = 0f
    p2Cooldown = 0f
    p1Streak = 0
    p2Streak = 0
    timeLeftSec = newSettings.roundTimeSec.toFloat()
    winnerIsP1 = null
    cpuFireTimer = computeCpuDelay()

    primary = MutableRange(Random(seed + 11L)).apply { populateInitialShelves() }
    rival =
      if (newSettings.variant == GalleryVariant.SHARED_SHOWDOWN) {
        null
      } else {
        // Identical initial shelf layout for synchronized split-screen fairness
        MutableRange(Random(seed + 11L)).apply { populateInitialShelves() }
      }

    statusBanner =
      if (newSettings.winRule == GalleryWinRule.TIMED) {
        "HIGH SCORE IN ${newSettings.roundTimeSec}s WINS!"
      } else {
        "HIGH SCORE IN ${newSettings.maxShots} SHOTS WINS!"
      }
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: GallerySettings) {
    val variantChanged = newSettings.variant != settings.variant || newSettings.winRule != settings.winRule
    settings = newSettings
    if (variantChanged && winnerIsP1 == null) {
      resetMatch(newSettings)
    } else {
      snapshot = buildSnapshot()
    }
  }

  fun fireShot(
    isP1: Boolean,
    normX: Float,
    normY: Float,
    outEvents: MutableList<GallerySoundEvent>,
  ): Boolean {
    if (winnerIsP1 != null) return false

    if (isP1) {
      if (p1Cooldown > 0f) return false
      if (settings.winRule == GalleryWinRule.SHOT_LIMIT && p1ShotsLeft <= 0) {
        outEvents.add(GallerySoundEvent.DRY_CLICK)
        return false
      }
      p1Cooldown = FIRE_COOLDOWN_SEC
      if (settings.winRule == GalleryWinRule.SHOT_LIMIT) p1ShotsLeft--
    } else {
      if (p2Cooldown > 0f) return false
      if (settings.winRule == GalleryWinRule.SHOT_LIMIT && p2ShotsLeft <= 0) {
        outEvents.add(GallerySoundEvent.DRY_CLICK)
        return false
      }
      p2Cooldown = FIRE_COOLDOWN_SEC
      if (settings.winRule == GalleryWinRule.SHOT_LIMIT) p2ShotsLeft--
    }

    val nx = normX.coerceIn(0f, 1f)
    val ny = normY.coerceIn(0f, 1f)
    val range = if (isP1) primary else (rival ?: primary)
    range.flashX = nx
    range.flashY = ny
    range.flashTimer = 0.14f
    outEvents.add(GallerySoundEvent.GUN_FIRE)

    // Find upright target closest to shot center within hit radius
    val hit =
      range.targets
        .filter { !it.knockedDown && it.x in 0.02f..0.98f }
        .filter { hypot(it.x - nx, it.y - ny) <= it.kind.radius * 1.25f }
        .minByOrNull { hypot(it.x - nx, it.y - ny) }

    if (hit != null) {
      hit.knockedDown = true
      hit.flipTimer = 0f
      hit.respawnDelay = 2.6f

      if (hit.kind == GalleryTargetKind.BOMB_PENALTY) {
        if (isP1) {
          p1Streak = 0
          p1Score = max(0, p1Score + hit.kind.points)
        } else {
          p2Streak = 0
          p2Score = max(0, p2Score + hit.kind.points)
        }
        range.popups.add(MutablePopup(hit.x, hit.y, "${hit.kind.points}", 0.75f, 0.75f, isP1, isPenalty = true))
        outEvents.add(GallerySoundEvent.PENALTY_HIT)
      } else {
        val streak =
          if (isP1) {
            p1Streak++
            p1Streak
          } else {
            p2Streak++
            p2Streak
          }
        val mult = when {
          streak >= 5 -> 2.0f
          streak >= 3 -> 1.5f
          else -> 1.0f
        }
        val pts = (hit.kind.points * mult).toInt()
        if (isP1) p1Score += pts else p2Score += pts
        range.popups.add(MutablePopup(hit.x, hit.y, "+$pts", 0.75f, 0.75f, isP1, isPenalty = false))
        outEvents.add(
          if (hit.kind == GalleryTargetKind.GOLDEN_PRIZE) GallerySoundEvent.GOLDEN_HIT
          else GallerySoundEvent.TARGET_HIT,
        )
      }
    } else {
      if (isP1) p1Streak = 0 else p2Streak = 0
    }

    if (settings.winRule == GalleryWinRule.SHOT_LIMIT && p1ShotsLeft <= 0 && p2ShotsLeft <= 0) {
      concludeByScore()
    }
    snapshot = buildSnapshot()
    return true
  }

  private fun concludeByScore() {
    winnerIsP1 = p1Score >= p2Score
    val opp = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
    statusBanner =
      when {
        p1Score > p2Score -> "P1 TOP SHARPSHOOTER ($p1Score – $p2Score)!"
        p2Score > p1Score -> "$opp TOP SHARPSHOOTER ($p2Score – $p1Score)!"
        else -> "DEAD HEAT TIEBREAKER — P1 TAKES IT ($p1Score PTS)!"
      }
  }

  fun step(dt: Float, outEvents: MutableList<GallerySoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    p1Cooldown = max(0f, p1Cooldown - dt)
    p2Cooldown = max(0f, p2Cooldown - dt)
    primary.step(dt)
    rival?.step(dt)

    if (settings.winRule == GalleryWinRule.TIMED) {
      timeLeftSec = max(0f, timeLeftSec - dt)
      if (timeLeftSec <= 0f) {
        concludeByScore()
        snapshot = buildSnapshot()
        return true
      }
    }

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      val canShoot = settings.winRule != GalleryWinRule.SHOT_LIMIT || p2ShotsLeft > 0
      if (canShoot) {
        cpuFireTimer -= dt
        if (cpuFireTimer <= 0f) {
          cpuFireTimer = computeCpuDelay()
          performCpuShot(outEvents)
        }
      }
    }

    snapshot = buildSnapshot()
    return winnerIsP1 != null
  }

  private fun computeCpuDelay(): Float =
    when (settings.cpuDifficulty) {
      CpuDifficulty.ROOKIE -> 0.92f + rng.nextFloat() * 0.35f
      CpuDifficulty.CHALLENGER -> 0.58f + rng.nextFloat() * 0.25f
      CpuDifficulty.ACE -> 0.34f + rng.nextFloat() * 0.16f
    }

  private fun performCpuShot(outEvents: MutableList<GallerySoundEvent>) {
    val range = rival ?: primary
    val goodTargets =
      range.targets.filter {
        !it.knockedDown && it.kind != GalleryTargetKind.BOMB_PENALTY && it.x in 0.08f..0.92f
      }
    if (goodTargets.isEmpty()) return
    val target =
      if (settings.cpuDifficulty == CpuDifficulty.ACE) {
        goodTargets.maxByOrNull { it.kind.points } ?: goodTargets.first()
      } else {
        goodTargets[rng.nextInt(goodTargets.size)]
      }

    val jitter =
      when (settings.cpuDifficulty) {
        CpuDifficulty.ROOKIE -> 0.085f
        CpuDifficulty.CHALLENGER -> 0.042f
        CpuDifficulty.ACE -> 0.015f
      }
    val sx = target.x + (rng.nextFloat() * 2f - 1f) * jitter
    val sy = target.y + (rng.nextFloat() * 2f - 1f) * jitter
    fireShot(isP1 = false, normX = sx, normY = sy, outEvents = outEvents)
  }

  private fun buildSnapshot(): GallerySnapshot =
    GallerySnapshot(
      variant = settings.variant,
      winRule = settings.winRule,
      p1Score = p1Score,
      p2Score = p2Score,
      p1ShotsLeft = p1ShotsLeft,
      p2ShotsLeft = p2ShotsLeft,
      p1Streak = p1Streak,
      p2Streak = p2Streak,
      timeLeftSec = timeLeftSec,
      timeMaxSec = settings.roundTimeSec.toFloat(),
      primaryRange = primary.toSnapshot(),
      rivalRange = rival?.toSnapshot(),
      statusBanner = statusBanner,
      winnerIsP1 = winnerIsP1,
    )
}
