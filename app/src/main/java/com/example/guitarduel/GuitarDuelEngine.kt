package com.example.guitarduel

import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.GuitarChartDifficulty
import com.example.model.GuitarDuelSettings
import com.example.model.GuitarTrackId
import kotlin.math.abs
import kotlin.random.Random

sealed class GuitarSoundEvent {
  data class HitNote(val freqHz: Float, val sustain: Boolean, val streak: Int) : GuitarSoundEvent()
  data object MissNote : GuitarSoundEvent()
  data object SongFinish : GuitarSoundEvent()
}

enum class HitJudgment(val label: String) {
  NONE(""),
  PERFECT("PERFECT!"),
  GREAT("GREAT!"),
  GOOD("GOOD"),
  MISS("MISS"),
}

data class ChartNote(
  val id: Int,
  val lane: Int,
  val hitTimeSec: Float,
  val sustainSec: Float,
  val freqHz: Float,
)

data class VisibleHighwayNote(
  val id: Int,
  val lane: Int,
  val progressY: Float,
  val tailLengthY: Float,
  val isSustainActive: Boolean,
)

data class PlayerHighwaySnapshot(
  val score: Int = 0,
  val combo: Int = 0,
  val multiplier: Int = 1,
  val bestStreak: Int = 0,
  val notesHit: Int = 0,
  val totalNotes: Int = 0,
  val accuracyPct: Int = 100,
  val lastJudgment: HitJudgment = HitJudgment.NONE,
  val judgmentAgeSec: Float = 1f,
  val pressedLanes: List<Boolean> = listOf(false, false, false, false),
  val flashLanes: List<Float> = listOf(0f, 0f, 0f, 0f),
  val visibleNotes: List<VisibleHighwayNote> = emptyList(),
)

data class GuitarDuelSnapshot(
  val track: GuitarTrackId = GuitarTrackId.NEON_OVERDRIVE,
  val songTimeSec: Float = 0f,
  val songDurationSec: Float = 38f,
  val songProgress: Float = 0f,
  val p1: PlayerHighwaySnapshot = PlayerHighwaySnapshot(),
  val p2: PlayerHighwaySnapshot = PlayerHighwaySnapshot(),
  val winnerIsP1: Boolean? = null,
)

class GuitarDuelEngine {
  companion object {
    const val FIXED_DT = 1f / 60f
    const val LANE_COUNT = 4
    const val LEAD_TIME_SEC = 1.45f
    const val STRIKE_Y = 0.84f
    const val PERFECT_WINDOW = 0.068f
    const val GREAT_WINDOW = 0.130f
    const val GOOD_WINDOW = 0.195f

    private val ROCK_SCALE_HZ =
      floatArrayOf(
        164.81f, // E3
        196.00f, // G3
        220.00f, // A3
        246.94f, // B3
        293.66f, // D4
        329.63f, // E4
        392.00f, // G4
        440.00f, // A4
        493.88f, // B4
        587.33f, // D5
        659.25f, // E5
      )
  }

  private class TrackPlayerState(chartSize: Int) {
    val hitFlags = BooleanArray(chartSize)
    val missedFlags = BooleanArray(chartSize)
    val sustainAwarded = BooleanArray(chartSize)
    var activeSustainNoteIdx: Int? = null
    val pressedLanes = BooleanArray(LANE_COUNT)
    val flashLanes = FloatArray(LANE_COUNT)
    var score = 0
    var combo = 0
    var bestStreak = 0
    var notesHit = 0
    var notesJudged = 0
    var lastJudgment = HitJudgment.NONE
    var judgmentAgeSec = 1f
  }

  private var settings = GuitarDuelSettings()
  private var chart: List<ChartNote> = emptyList()
  private var p1State = TrackPlayerState(0)
  private var p2State = TrackPlayerState(0)
  private var songTimeSec = -0.8f
  private var songDurationSec = 38f
  private var cpuRng = Random(42L)
  private val cpuScheduledAttempted = BooleanArray(512)
  private var winnerIsP1: Boolean? = null

  var snapshot: GuitarDuelSnapshot = GuitarDuelSnapshot()
    private set

  fun resetMatch(newSettings: GuitarDuelSettings, seed: Long = 101L) {
    settings = newSettings
    chart = buildChart(newSettings.trackId, newSettings.chartDifficulty)
    p1State = TrackPlayerState(chart.size)
    p2State = TrackPlayerState(chart.size)
    songTimeSec = -0.75f
    songDurationSec = newSettings.trackId.durationSec
    cpuRng = Random(seed)
    cpuScheduledAttempted.fill(false)
    winnerIsP1 = null
    publishSnapshot()
  }

  fun updateLiveSettings(newSettings: GuitarDuelSettings) {
    settings = newSettings
  }

  fun setLanePressed(isP1: Boolean, lane: Int, pressed: Boolean, events: MutableList<GuitarSoundEvent>) {
    if (winnerIsP1 != null || lane !in 0 until LANE_COUNT) return
    val st = if (isP1) p1State else p2State
    val wasPressed = st.pressedLanes[lane]
    st.pressedLanes[lane] = pressed

    if (pressed && !wasPressed) {
      attemptHitOnLane(st, lane, emitSound = isP1 || settings.gameMode == GameMode.TWO_PLAYER_LOCAL, events = events)
    } else if (!pressed) {
      val sIdx = st.activeSustainNoteIdx
      if (sIdx != null && chart[sIdx].lane == lane) {
        st.activeSustainNoteIdx = null
      }
    }
    publishSnapshot()
  }

  private fun attemptHitOnLane(
    st: TrackPlayerState,
    lane: Int,
    emitSound: Boolean,
    events: MutableList<GuitarSoundEvent>,
  ) {
    var bestIdx = -1
    var bestDelta = Float.MAX_VALUE

    for (i in chart.indices) {
      if (st.hitFlags[i] || st.missedFlags[i]) continue
      val n = chart[i]
      if (n.lane != lane) continue
      val delta = abs(n.hitTimeSec - songTimeSec)
      if (delta <= GOOD_WINDOW && delta < bestDelta) {
        bestDelta = delta
        bestIdx = i
      }
      if (n.hitTimeSec - songTimeSec > GOOD_WINDOW) break
    }

    if (bestIdx >= 0) {
      val note = chart[bestIdx]
      st.hitFlags[bestIdx] = true
      st.notesHit++
      st.notesJudged++
      st.combo++
      if (st.combo > st.bestStreak) st.bestStreak = st.combo
      val mult = multiplierFor(st.combo)
      val judgment =
        when {
          bestDelta <= PERFECT_WINDOW -> HitJudgment.PERFECT
          bestDelta <= GREAT_WINDOW -> HitJudgment.GREAT
          else -> HitJudgment.GOOD
        }
      val basePts =
        when (judgment) {
          HitJudgment.PERFECT -> 100
          HitJudgment.GREAT -> 65
          else -> 35
        }
      st.score += basePts * mult
      st.lastJudgment = judgment
      st.judgmentAgeSec = 0f
      st.flashLanes[lane] = 1f
      if (note.sustainSec > 0.1f) {
        st.activeSustainNoteIdx = bestIdx
      }
      if (emitSound) {
        events.add(GuitarSoundEvent.HitNote(note.freqHz, note.sustainSec > 0.1f, st.combo))
      }
    } else {
      // Wild overstrum when nothing is near the strike bar
      st.combo = 0
      st.lastJudgment = HitJudgment.MISS
      st.judgmentAgeSec = 0f
      if (emitSound) events.add(GuitarSoundEvent.MissNote)
    }
  }

  fun step(dt: Float, events: MutableList<GuitarSoundEvent>): Boolean {
    if (winnerIsP1 != null) return true

    songTimeSec += dt

    if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
      stepCpu(settings.cpuDifficulty, events)
    }

    stepPlayerHighway(p1State, dt, emitMissSound = true, events = events)
    stepPlayerHighway(p2State, dt, emitMissSound = settings.gameMode == GameMode.TWO_PLAYER_LOCAL, events = events)

    if (songTimeSec >= songDurationSec + 0.6f) {
      winnerIsP1 =
        when {
          p1State.score > p2State.score -> true
          p2State.score > p1State.score -> false
          p1State.bestStreak >= p2State.bestStreak -> true
          else -> false
        }
      events.add(GuitarSoundEvent.SongFinish)
    }

    publishSnapshot()
    return winnerIsP1 != null
  }

  private fun stepPlayerHighway(
    st: TrackPlayerState,
    dt: Float,
    emitMissSound: Boolean,
    events: MutableList<GuitarSoundEvent>,
  ) {
    st.judgmentAgeSec += dt
    for (l in 0 until LANE_COUNT) {
      if (st.flashLanes[l] > 0f) st.flashLanes[l] = (st.flashLanes[l] - dt * 4.5f).coerceAtLeast(0f)
    }

    // Sustain bonus tracking
    val sIdx = st.activeSustainNoteIdx
    if (sIdx != null) {
      val note = chart[sIdx]
      if (st.pressedLanes[note.lane] && songTimeSec <= note.hitTimeSec + note.sustainSec) {
        st.flashLanes[note.lane] = 0.75f
        st.score += (dt * 95f * multiplierFor(st.combo)).toInt().coerceAtLeast(1)
      } else {
        st.activeSustainNoteIdx = null
      }
    }

    // Check missed notes passing strike zone
    for (i in chart.indices) {
      if (st.hitFlags[i] || st.missedFlags[i]) continue
      val n = chart[i]
      if (songTimeSec - n.hitTimeSec > GOOD_WINDOW) {
        st.missedFlags[i] = true
        st.notesJudged++
        st.combo = 0
        st.lastJudgment = HitJudgment.MISS
        st.judgmentAgeSec = 0f
        if (emitMissSound) events.add(GuitarSoundEvent.MissNote)
      }
      if (n.hitTimeSec - songTimeSec > GOOD_WINDOW) break
    }
  }

  private fun stepCpu(diff: CpuDifficulty, events: MutableList<GuitarSoundEvent>) {
    // Release holds that finished
    for (l in 0 until LANE_COUNT) p2State.pressedLanes[l] = false
    p2State.activeSustainNoteIdx?.let { idx ->
      val n = chart[idx]
      if (songTimeSec <= n.hitTimeSec + n.sustainSec) {
        p2State.pressedLanes[n.lane] = true
      } else {
        p2State.activeSustainNoteIdx = null
      }
    }

    val hitChance = diff.lerp(0.56f, 0.97f)
    val timingSpread = diff.lerp(0.15f, 0.025f)

    for (i in chart.indices) {
      if (i >= cpuScheduledAttempted.size) break
      val n = chart[i]
      if (cpuScheduledAttempted[i] || p2State.hitFlags[i] || p2State.missedFlags[i]) continue
      if (songTimeSec >= n.hitTimeSec - 0.02f && songTimeSec <= n.hitTimeSec + 0.09f) {
        cpuScheduledAttempted[i] = true
        if (cpuRng.nextFloat() <= hitChance) {
          val err = cpuRng.nextFloat() * timingSpread
          p2State.hitFlags[i] = true
          p2State.notesHit++
          p2State.notesJudged++
          p2State.combo++
          if (p2State.combo > p2State.bestStreak) p2State.bestStreak = p2State.combo
          val mult = multiplierFor(p2State.combo)
          val j =
            when {
              err <= PERFECT_WINDOW -> HitJudgment.PERFECT
              err <= GREAT_WINDOW -> HitJudgment.GREAT
              else -> HitJudgment.GOOD
            }
          p2State.score += (if (j == HitJudgment.PERFECT) 100 else if (j == HitJudgment.GREAT) 65 else 35) * mult
          p2State.lastJudgment = j
          p2State.judgmentAgeSec = 0f
          p2State.flashLanes[n.lane] = 1f
          p2State.pressedLanes[n.lane] = true
          if (n.sustainSec > 0.1f) p2State.activeSustainNoteIdx = i
        }
      }
      if (n.hitTimeSec > songTimeSec + 0.2f) break
    }
  }

  private fun multiplierFor(combo: Int): Int =
    when {
      combo >= 30 -> 4
      combo >= 20 -> 3
      combo >= 10 -> 2
      else -> 1
    }

  private fun buildChart(track: GuitarTrackId, difficulty: GuitarChartDifficulty): List<ChartNote> {
    val beatSec = 60f / track.bpm
    val stepSec = beatSec * difficulty.stepBeats
    val r = Random(track.ordinal * 9973L + difficulty.ordinal * 313L)
    val notes = ArrayList<ChartNote>(256)
    var id = 1
    var t = 1.2f
    var lastLane = 0

    // Riff motif patterns that sound musical on the scale
    val motif =
      when (track) {
        GuitarTrackId.NEON_OVERDRIVE -> intArrayOf(0, 1, 2, 1, 3, 2, 1, 0)
        GuitarTrackId.BLUES_THUNDER -> intArrayOf(0, 0, 2, 3, 2, 1, 0, 2)
        GuitarTrackId.DRAGON_SHRED -> intArrayOf(0, 2, 1, 3, 2, 0, 3, 1)
      }
    var stepIdx = 0

    while (t < track.durationSec - 1.5f) {
      val beatNum = stepIdx
      val placeNote =
        when (difficulty) {
          GuitarChartDifficulty.WARMUP -> beatNum % 2 == 0 || r.nextFloat() < 0.35f
          GuitarChartDifficulty.ROCKER -> beatNum % 2 == 0 || r.nextFloat() < 0.55f
          GuitarChartDifficulty.SHRED -> beatNum % 2 == 0 || r.nextFloat() < 0.80f
        }

      if (placeNote) {
        val lane =
          if (stepIdx % 4 == 0) {
            motif[(stepIdx / 2) % motif.size]
          } else {
            val cand = (lastLane + if (r.nextBoolean()) 1 else -1).mod(LANE_COUNT)
            cand
          }
        lastLane = lane
        val isSustain = difficulty != GuitarChartDifficulty.SHRED && stepIdx % 8 == 0
        val sustain = if (isSustain) beatSec * 0.85f else 0f
        val pitchIdx = (lane * 2 + (stepIdx / 4) % 4).coerceIn(0, ROCK_SCALE_HZ.lastIndex)
        notes.add(ChartNote(id = id++, lane = lane, hitTimeSec = t, sustainSec = sustain, freqHz = ROCK_SCALE_HZ[pitchIdx]))

        // Power chords on downbeats in Rocker/Shred
        if (difficulty.allowChords && !isSustain && stepIdx % 8 == 4 && r.nextFloat() < (if (difficulty == GuitarChartDifficulty.SHRED) 0.55f else 0.30f)) {
          val secondLane = (lane + 2) % LANE_COUNT
          val pitch2 = (pitchIdx + 2).coerceIn(0, ROCK_SCALE_HZ.lastIndex)
          notes.add(ChartNote(id = id++, lane = secondLane, hitTimeSec = t, sustainSec = 0f, freqHz = ROCK_SCALE_HZ[pitch2]))
        }

        if (isSustain) {
          t += sustain + stepSec * 0.5f
          stepIdx += 2
          continue
        }
      }
      t += stepSec
      stepIdx++
    }
    return notes
  }

  private fun publishSnapshot() {
    snapshot =
      GuitarDuelSnapshot(
        track = settings.trackId,
        songTimeSec = songTimeSec,
        songDurationSec = songDurationSec,
        songProgress = (songTimeSec / songDurationSec).coerceIn(0f, 1f),
        p1 = toHighwaySnapshot(p1State),
        p2 = toHighwaySnapshot(p2State),
        winnerIsP1 = winnerIsP1,
      )
  }

  private fun toHighwaySnapshot(st: TrackPlayerState): PlayerHighwaySnapshot {
    val visible = ArrayList<VisibleHighwayNote>(32)
    for (i in chart.indices) {
      if (st.hitFlags[i] && st.activeSustainNoteIdx != i) continue
      if (st.missedFlags[i]) continue
      val n = chart[i]
      val timeUntilHit = n.hitTimeSec - songTimeSec
      if (timeUntilHit > LEAD_TIME_SEC) break
      if (timeUntilHit + n.sustainSec < -GOOD_WINDOW) continue
      val frac = 1f - (timeUntilHit / LEAD_TIME_SEC)
      val y = frac * STRIKE_Y
      val tailY = (n.sustainSec / LEAD_TIME_SEC) * STRIKE_Y
      visible.add(
        VisibleHighwayNote(
          id = n.id,
          lane = n.lane,
          progressY = y,
          tailLengthY = tailY,
          isSustainActive = st.activeSustainNoteIdx == i,
        )
      )
    }

    val acc =
      if (st.notesJudged == 0) 100
      else ((st.notesHit * 100f) / st.notesJudged).toInt().coerceIn(0, 100)

    return PlayerHighwaySnapshot(
      score = st.score,
      combo = st.combo,
      multiplier = multiplierFor(st.combo),
      bestStreak = st.bestStreak,
      notesHit = st.notesHit,
      totalNotes = chart.size,
      accuracyPct = acc,
      lastJudgment = st.lastJudgment,
      judgmentAgeSec = st.judgmentAgeSec,
      pressedLanes = st.pressedLanes.toList(),
      flashLanes = st.flashLanes.toList(),
      visibleNotes = visible,
    )
  }
}
