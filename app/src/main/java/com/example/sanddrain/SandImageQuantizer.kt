package com.example.sanddrain

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Converts any arbitrary RGB pixel grid or Android [Bitmap] into a 4-color, 16-tone
 * Sand Sieve board (`54 x 64`, with 4 headroom rows at the top and `54 x 60` art rows).
 *
 * Uses deterministic perceptually weighted K-Means++ clustering to pick 4 vivid,
 * well-separated sand valve colors and assigns each grain a 0..3 luminance micro-shade
 * so recognizable details (eyes, outlines, highlights) survive at 54x60 resolution.
 */
object SandImageQuantizer {
  const val DEFAULT_COLS = SandDrainEngine.COLS
  const val DEFAULT_ROWS = SandDrainEngine.ROWS
  const val HEADROOM_ROWS = 4
  const val ART_ROWS = DEFAULT_ROWS - HEADROOM_ROWS

  // Subtle 2x2 Bayer threshold offsets to give smooth gradients a natural sand-grain look
  private val BAYER_2X2 = floatArrayOf(-5.5f, 3.5f, 4.5f, -3.5f)

  fun bitmapToSandArt(
    bitmap: Bitmap,
    title: String,
    query: String,
    sourceName: String,
  ): Pair<QuantizedSandArt, Bitmap> {
    val artBitmap = centerCropAndScale(bitmap, DEFAULT_COLS, ART_ROWS)
    val previewBitmap = centerCropAndScale(bitmap, DEFAULT_COLS * 3, ART_ROWS * 3)

    val argb = IntArray(DEFAULT_COLS * ART_ROWS)
    artBitmap.getPixels(argb, 0, DEFAULT_COLS, 0, 0, DEFAULT_COLS, ART_ROWS)
    if (artBitmap !== bitmap) {
      artBitmap.recycle()
    }

    val quantized =
      quantizeRgbGridToSand(
        argbPixels = argb,
        width = DEFAULT_COLS,
        height = ART_ROWS,
        totalRows = DEFAULT_ROWS,
        headroomRows = HEADROOM_ROWS,
        title = title,
        query = query,
        sourceName = sourceName,
      )
    return quantized to previewBitmap
  }

  private fun centerCropAndScale(src: Bitmap, targetW: Int, targetH: Int): Bitmap {
    val srcW = src.width.coerceAtLeast(1)
    val srcH = src.height.coerceAtLeast(1)
    val targetAspect = targetW.toFloat() / targetH.toFloat()
    val srcAspect = srcW.toFloat() / srcH.toFloat()

    val cropRect =
      if (srcAspect > targetAspect) {
        val newW = (srcH * targetAspect).roundToInt().coerceIn(1, srcW)
        val left = (srcW - newW) / 2
        Rect(left, 0, left + newW, srcH)
      } else {
        val newH = (srcW / targetAspect).roundToInt().coerceIn(1, srcH)
        val top = (srcH - newH) / 2
        Rect(0, top, srcW, top + newH)
      }

    val out = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(src, cropRect, Rect(0, 0, targetW, targetH), paint)
    return out
  }

  /**
   * Pure Kotlin quantizer (unit-testable on JVM without Android graphics dependencies).
   */
  fun quantizeRgbGridToSand(
    argbPixels: IntArray,
    width: Int = DEFAULT_COLS,
    height: Int = ART_ROWS,
    totalRows: Int = DEFAULT_ROWS,
    headroomRows: Int = HEADROOM_ROWS,
    title: String = "Web Art",
    query: String = "",
    sourceName: String = "Web",
  ): QuantizedSandArt {
    require(argbPixels.size == width * height) {
      "Expected ${width * height} pixels, got ${argbPixels.size}"
    }

    // Collect opaque pixels for clustering
    val opaqueIndices = IntArray(argbPixels.size)
    var opaqueCount = 0
    for (i in argbPixels.indices) {
      val a = (argbPixels[i] ushr 24) and 0xFF
      if (a >= 64) {
        opaqueIndices[opaqueCount++] = i
      }
    }

    val fallbackPalette =
      intArrayOf(
        0xFF00E5FF.toInt(),
        0xFFFACC15.toInt(),
        0xFFFF4D6D.toInt(),
        0xFF10B981.toInt(),
      )

    if (opaqueCount == 0) {
      val cells = IntArray(width * totalRows) { -1 }
      val shades = IntArray(width * totalRows) { 1 }
      return QuantizedSandArt(
        cols = width,
        rows = totalRows,
        cells = cells,
        shades = shades,
        paletteArgb = fallbackPalette,
        title = title,
        query = query,
        sourceName = sourceName,
      )
    }

    // Extract RGB arrays for fast iteration
    val rs = FloatArray(opaqueCount)
    val gs = FloatArray(opaqueCount)
    val bs = FloatArray(opaqueCount)
    for (k in 0 until opaqueCount) {
      val px = argbPixels[opaqueIndices[k]]
      rs[k] = ((px ushr 16) and 0xFF).toFloat()
      gs[k] = ((px ushr 8) and 0xFF).toFloat()
      bs[k] = (px and 0xFF).toFloat()
    }

    // Deterministic K-Means++ centroid initialization (k = 4)
    val cR = FloatArray(4)
    val cG = FloatArray(4)
    val cB = FloatArray(4)

    // Seed 0: pick the most colorful (highest chroma) mid-bright pixel so focal subjects anchor a cluster
    var seed0 = 0
    var bestScore = -1f
    for (k in 0 until opaqueCount) {
      val r = rs[k]
      val g = gs[k]
      val b = bs[k]
      val chroma = max(r, max(g, b)) - min(r, min(g, b))
      val luma = luminance(r, g, b)
      val midBonus = 1f - kotlin.math.abs(luma - 135f) / 160f
      val score = chroma * 1.4f + midBonus * 40f
      if (score > bestScore) {
        bestScore = score
        seed0 = k
      }
    }
    cR[0] = rs[seed0]
    cG[0] = gs[seed0]
    cB[0] = bs[seed0]

    // Seeds 1..3: deterministically pick the pixel with maximum minimum perceptual distance
    val minDist = FloatArray(opaqueCount) { Float.MAX_VALUE }
    for (ci in 1..3) {
      val prevR = cR[ci - 1]
      val prevG = cG[ci - 1]
      val prevB = cB[ci - 1]
      var farthestIdx = 0
      var farthestDist = -1f
      for (k in 0 until opaqueCount) {
        val d = perceptualDistSq(rs[k], gs[k], bs[k], prevR, prevG, prevB)
        if (d < minDist[k]) minDist[k] = d
        if (minDist[k] > farthestDist) {
          farthestDist = minDist[k]
          farthestIdx = k
        }
      }
      cR[ci] = rs[farthestIdx]
      cG[ci] = gs[farthestIdx]
      cB[ci] = bs[farthestIdx]
    }

    // Run 14 iterations of K-Means refinement
    val sumR = FloatArray(4)
    val sumG = FloatArray(4)
    val sumB = FloatArray(4)
    val counts = IntArray(4)
    val assignments = IntArray(opaqueCount)

    repeat(14) {
      sumR.fill(0f)
      sumG.fill(0f)
      sumB.fill(0f)
      counts.fill(0)

      for (k in 0 until opaqueCount) {
        val r = rs[k]
        val g = gs[k]
        val b = bs[k]
        var bestC = 0
        var bestD = perceptualDistSq(r, g, b, cR[0], cG[0], cB[0])
        for (c in 1..3) {
          val d = perceptualDistSq(r, g, b, cR[c], cG[c], cB[c])
          if (d < bestD) {
            bestD = d
            bestC = c
          }
        }
        assignments[k] = bestC
        sumR[bestC] += r
        sumG[bestC] += g
        sumB[bestC] += b
        counts[bestC]++
      }

      for (c in 0..3) {
        if (counts[c] > 0) {
          cR[c] = sumR[c] / counts[c]
          cG[c] = sumG[c] / counts[c]
          cB[c] = sumB[c] / counts[c]
        }
      }
    }

    // Sort clusters from warmest/brightest to deepest so the 4 valve buttons feel harmoniously ordered
    val order =
      (0..3).sortedByDescending { idx ->
        val l = luminance(cR[idx], cG[idx], cB[idx])
        val chroma = max(cR[idx], max(cG[idx], cB[idx])) - min(cR[idx], min(cG[idx], cB[idx]))
        l * 0.7f + chroma * 0.3f
      }

    val sortedR = FloatArray(4)
    val sortedG = FloatArray(4)
    val sortedB = FloatArray(4)
    val rawLuma = FloatArray(4)
    val paletteArgb = IntArray(4)

    for (newIdx in 0..3) {
      val oldIdx = order[newIdx]
      val r = cR[oldIdx]
      val g = cG[oldIdx]
      val b = cB[oldIdx]
      sortedR[newIdx] = r
      sortedG[newIdx] = g
      sortedB[newIdx] = b
      rawLuma[newIdx] = luminance(r, g, b)

      // Gently lift near-black clusters so dark sand grains stay visible inside the dark glass vessel
      val displayR = liftDarkChannel(r)
      val displayG = liftDarkChannel(g)
      val displayB = liftDarkChannel(b)
      paletteArgb[newIdx] = packArgb(displayR, displayG, displayB)
    }

    // Populate the full board (top `headroomRows` stay empty = -1, art fills `headroomRows until totalRows`)
    val cells = IntArray(width * totalRows) { -1 }
    val shades = IntArray(width * totalRows) { 1 }

    for (y in 0 until height) {
      val boardY = y + headroomRows
      if (boardY !in 0 until totalRows) continue
      val srcRow = y * width
      val dstRow = boardY * width
      for (x in 0 until width) {
        val px = argbPixels[srcRow + x]
        val a = (px ushr 24) and 0xFF
        if (a < 64) {
          cells[dstRow + x] = -1
          continue
        }
        val r = ((px ushr 16) and 0xFF).toFloat()
        val g = ((px ushr 8) and 0xFF).toFloat()
        val b = (px and 0xFF).toFloat()

        // Slight Bayer dither on luminance helps preserve tonal transitions across 4 clusters
        val bayer = BAYER_2X2[((y and 1) shl 1) or (x and 1)]
        val dr = (r + bayer).coerceIn(0f, 255f)
        val dg = (g + bayer).coerceIn(0f, 255f)
        val db = (b + bayer).coerceIn(0f, 255f)

        var bestC = 0
        var bestD = perceptualDistSq(dr, dg, db, sortedR[0], sortedG[0], sortedB[0])
        for (c in 1..3) {
          val d = perceptualDistSq(dr, dg, db, sortedR[c], sortedG[c], sortedB[c])
          if (d < bestD) {
            bestD = d
            bestC = c
          }
        }
        cells[dstRow + x] = bestC

        // Assign micro-shade (0 = highlight, 1 = base, 2 = shadow, 3 = deep crevice) from true pixel luminance delta
        val deltaLuma = luminance(r, g, b) - rawLuma[bestC] + bayer * 0.65f
        shades[dstRow + x] =
          when {
            deltaLuma > 20f -> 0
            deltaLuma >= -14f -> 1
            deltaLuma >= -38f -> 2
            else -> 3
          }
      }
    }

    return QuantizedSandArt(
      cols = width,
      rows = totalRows,
      cells = cells,
      shades = shades,
      paletteArgb = paletteArgb,
      title = title,
      query = query,
      sourceName = sourceName,
    )
  }

  private fun perceptualDistSq(
    r1: Float,
    g1: Float,
    b1: Float,
    r2: Float,
    g2: Float,
    b2: Float,
  ): Float {
    val rMean = (r1 + r2) * 0.5f
    val dr = r1 - r2
    val dg = g1 - g2
    val db = b1 - b2
    val wr = 2f + rMean / 256f
    val wb = 2f + (255f - rMean) / 256f
    return wr * dr * dr + 4f * dg * dg + wb * db * db
  }

  private fun luminance(r: Float, g: Float, b: Float): Float = 0.299f * r + 0.587f * g + 0.114f * b

  private fun liftDarkChannel(v: Float): Int =
    (v * 0.88f + 26f).coerceIn(24f, 255f).roundToInt()

  private fun packArgb(r: Int, g: Int, b: Int): Int =
    (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)
}
