package com.example.nascar

import com.example.model.NascarTrackId
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

object NascarGeometry {
  const val WIDTH = 1.0f
  const val HEIGHT = 1.24f
  const val CAR_HALF_LEN = 0.032f
  const val CAR_HALF_WID = 0.017f

  // Pit lane occupies inside apron along frontstretch (s near Start/Finish 0.0)
  const val PIT_ENTRY_START_S = 0.78f
  const val PIT_EXIT_END_S = 0.20f
  const val PIT_BOX_START_S = 0.895f
  const val PIT_BOX_END_S = 0.975f
  const val PIT_MIN_D = -1.52f
  const val PIT_WALL_D = -0.98f
}

class OvalTrack(val trackId: NascarTrackId) {
  val samples: List<TrackSample>
  val totalLength: Float

  init {
    val rawPoints = buildRawLoop(trackId, count = 480)
    // Compute cumulative arc length
    val cumDist = FloatArray(rawPoints.size + 1)
    for (i in rawPoints.indices) {
      val a = rawPoints[i]
      val b = rawPoints[(i + 1) % rawPoints.size]
      cumDist[i + 1] = cumDist[i] + hypot(b.first - a.first, b.second - a.second)
    }
    totalLength = cumDist.last()

    // Resample to 512 uniform arc-length samples
    val n = 512
    val uniformPts = ArrayList<Pair<Float, Float>>(n)
    var rawIdx = 0
    for (k in 0 until n) {
      val target = (k.toFloat() / n.toFloat()) * totalLength
      while (rawIdx < rawPoints.size - 1 && cumDist[rawIdx + 1] < target) {
        rawIdx++
      }
      val segLen = (cumDist[rawIdx + 1] - cumDist[rawIdx]).coerceAtLeast(1e-6f)
      val t = ((target - cumDist[rawIdx]) / segLen).coerceIn(0f, 1f)
      val p0 = rawPoints[rawIdx]
      val p1 = rawPoints[(rawIdx + 1) % rawPoints.size]
      uniformPts.add(
        (p0.first + (p1.first - p0.first) * t) to (p0.second + (p1.second - p0.second) * t)
      )
    }

    val halfW =
      when (trackId) {
        NascarTrackId.DAYTONA_TRI_OVAL -> 0.105f
        NascarTrackId.BRISTOL_BULLRING -> 0.114f
        NascarTrackId.DARLINGTON_EGG -> 0.106f
      }

    val list = ArrayList<TrackSample>(n)
    for (i in 0 until n) {
      val prev = uniformPts[(i - 1 + n) % n]
      val curr = uniformPts[i]
      val next = uniformPts[(i + 1) % n]
      val dx = next.first - prev.first
      val dy = next.second - prev.second
      val len = hypot(dx, dy).coerceAtLeast(1e-6f)
      val tx = dx / len
      val ty = dy / len
      // Outward normal for counter-clockwise loop
      val nx = -ty
      val ny = tx

      // Estimate curvature from turning angle
      val vx1 = curr.first - prev.first
      val vy1 = curr.second - prev.second
      val vx2 = next.first - curr.first
      val vy2 = next.second - curr.second
      val a1 = atan2(vy1, vx1)
      val a2 = atan2(vy2, vx2)
      var da = a2 - a1
      while (da > PI.toFloat()) da -= 2f * PI.toFloat()
      while (da < -PI.toFloat()) da += 2f * PI.toFloat()
      val curv = abs(da) / (totalLength / n)

      list.add(
        TrackSample(
          x = curr.first,
          y = curr.second,
          tx = tx,
          ty = ty,
          nx = nx,
          ny = ny,
          halfWidth = halfW,
          curvature = curv,
        )
      )
    }
    samples = list
  }

  fun sampleAt(s: Float): TrackSample {
    val wrapped = wrapS(s)
    val idx = (wrapped * samples.size).toInt().coerceIn(0, samples.size - 1)
    return samples[idx]
  }

  fun worldPosition(s: Float, d: Float): Pair<Float, Float> {
    val wrapped = wrapS(s)
    val fIdx = wrapped * samples.size
    val i0 = fIdx.toInt().coerceIn(0, samples.size - 1)
    val i1 = (i0 + 1) % samples.size
    val frac = fIdx - i0
    val a = samples[i0]
    val b = samples[i1]
    val cx = a.x + (b.x - a.x) * frac
    val cy = a.y + (b.y - a.y) * frac
    val nx = a.nx + (b.nx - a.nx) * frac
    val ny = a.ny + (b.ny - a.ny) * frac
    val nLen = hypot(nx, ny).coerceAtLeast(1e-5f)
    val wx = cx + (nx / nLen) * d * a.halfWidth
    val wy = cy + (ny / nLen) * d * a.halfWidth
    return wx to wy
  }

  fun isInPitZone(s: Float): Boolean {
    val w = wrapS(s)
    return w >= NascarGeometry.PIT_ENTRY_START_S || w <= NascarGeometry.PIT_EXIT_END_S
  }

  fun isInPitEntryOrExitOpen(s: Float): Boolean {
    val w = wrapS(s)
    return (w in NascarGeometry.PIT_ENTRY_START_S..0.885f) ||
      (w in 0.03f..NascarGeometry.PIT_EXIT_END_S)
  }

  fun isInPitBox(s: Float): Boolean {
    val w = wrapS(s)
    return w in NascarGeometry.PIT_BOX_START_S..NascarGeometry.PIT_BOX_END_S
  }

  companion object {
    fun wrapS(s: Float): Float {
      var v = s % 1f
      if (v < 0f) v += 1f
      return v
    }

    private fun buildRawLoop(trackId: NascarTrackId, count: Int): List<Pair<Float, Float>> {
      val cx = 0.515f // Shifted slightly right so Pit Lane on inside frontstretch has clean room
      val cy = 0.62f
      val pts = ArrayList<Pair<Float, Float>>(count)

      for (i in 0 until count) {
        // Angle theta = 0 at right straightaway midpoint (Start/Finish), decreasing for CCW on screen (-Y = up)
        val theta = -2f * PI.toFloat() * (i.toFloat() / count.toFloat())
        val c = cos(theta)
        val s = sin(theta)

        val (x, y) =
          when (trackId) {
            NascarTrackId.DAYTONA_TRI_OVAL -> {
              // Stadium squircle with tri-oval frontstretch dogleg on right (+X)
              val rx = 0.305f
              val ry = 0.455f
              val baseX = cx + sign(c) * abs(c).pow(0.76f) * rx
              val baseY = cy + sign(s) * abs(s).pow(0.84f) * ry
              val frontBulge = if (c > 0.4f && abs(s) < 0.6f) {
                val factor = (1f - (abs(s) / 0.6f)).coerceIn(0f, 1f)
                0.042f * factor * factor
              } else 0f
              (baseX + frontBulge) to baseY
            }

            NascarTrackId.BRISTOL_BULLRING -> {
              // Compact wide bullring bowl
              val rx = 0.315f
              val ry = 0.415f
              val baseX = cx + sign(c) * abs(c).pow(0.88f) * rx
              val baseY = cy + sign(s) * abs(s).pow(0.88f) * ry
              baseX to baseY
            }

            NascarTrackId.DARLINGTON_EGG -> {
              // Tighter top Turns 1-2 (s < 0 -> y < cy), wider sweeping bottom Turns 3-4 (s > 0)
              val rxTop = 0.245f
              val rxBot = 0.345f
              val blend = ((s + 1f) * 0.5f).coerceIn(0f, 1f)
              val rx = rxTop + (rxBot - rxTop) * blend
              val ry = 0.455f
              val baseX = cx + sign(c) * abs(c).pow(0.80f) * rx
              val baseY = cy + sign(s) * abs(s).pow(0.84f) * ry
              baseX to baseY
            }
          }
        pts.add(x to y)
      }
      return pts
    }
  }
}

object NascarTrackRegistry {
  private val cache = mutableMapOf<NascarTrackId, OvalTrack>()

  fun get(trackId: NascarTrackId): OvalTrack =
    cache.getOrPut(trackId) { OvalTrack(trackId) }
}
