package com.example.ui.textures

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.PlayfieldId
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PlayfieldTextureCache {
  private val cache = mutableMapOf<PlayfieldId, ImageBitmap>()

  suspend fun getOrGenerateAll(): Map<PlayfieldId, ImageBitmap> =
    withContext(Dispatchers.Default) {
      synchronized(cache) {
        if (cache.size == PlayfieldId.entries.size) {
          return@withContext cache.toMap()
        }
      }
      val built = mutableMapOf<PlayfieldId, ImageBitmap>()
      for (id in PlayfieldId.entries) {
        val existing = synchronized(cache) { cache[id] }
        built[id] = existing ?: generatePlayfieldTexture(id).asImageBitmap()
      }
      synchronized(cache) {
        cache.putAll(built)
        cache.toMap()
      }
    }

  private fun generatePlayfieldTexture(playfieldId: PlayfieldId): Bitmap {
    val width = 480
    val height = 710
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val rng = Random(playfieldId.ordinal * 9173 + 42)

    when (playfieldId) {
      PlayfieldId.CLASSIC_COURT -> drawCarbonWeave(canvas, width, height, rng)
      PlayfieldId.TWIN_PILLARS -> drawBrushedTitanium(canvas, width, height, rng)
      PlayfieldId.DIAMOND_CHICANE -> drawTacticalGrid(canvas, width, height, rng)
      PlayfieldId.FORTRESS_GATES -> drawVolcanicBasalt(canvas, width, height, rng)
      PlayfieldId.BUMPER_PIT -> drawArcadeWoodgrain(canvas, width, height, rng)
    }

    // Subtle overhead arena spotlight vignette + brushed edge bevel for PBR depth
    val vignette =
      Paint().apply {
        shader =
          RadialGradient(
            width * 0.46f,
            height * 0.42f,
            height * 0.64f,
            intArrayOf(
              Color.argb(38, 255, 255, 255),
              Color.argb(0, 0, 0, 0),
              Color.argb(145, 0, 0, 0),
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignette)

    // Machined metallic perimeter bevel & corner hex bolts
    val hiEdge = Paint().apply {
      style = Paint.Style.STROKE
      strokeWidth = 3f
      color = Color.argb(46, 255, 255, 255)
    }
    val loEdge = Paint().apply {
      style = Paint.Style.STROKE
      strokeWidth = 4f
      color = Color.argb(95, 0, 0, 0)
    }
    canvas.drawLine(0f, 2f, width.toFloat(), 2f, hiEdge)
    canvas.drawLine(2f, 0f, 2f, height.toFloat(), hiEdge)
    canvas.drawLine(0f, height - 2f, width.toFloat(), height - 2f, loEdge)
    canvas.drawLine(width - 2f, 0f, width - 2f, height.toFloat(), loEdge)

    val boltPaint = Paint().apply { isAntiAlias = true }
    val boltPositions = listOf(18f to 18f, width - 18f to 18f, 18f to height - 18f, width - 18f to height - 18f)
    for ((bx, by) in boltPositions) {
      boltPaint.color = Color.argb(120, 0, 0, 0)
      canvas.drawCircle(bx + 1.2f, by + 1.5f, 5.5f, boltPaint)
      boltPaint.color = Color.argb(140, 185, 200, 220)
      canvas.drawCircle(bx, by, 5f, boltPaint)
      boltPaint.color = Color.argb(180, 255, 255, 255)
      canvas.drawCircle(bx - 1.4f, by - 1.4f, 1.8f, boltPaint)
    }
    return bmp
  }

  private fun drawCarbonWeave(canvas: Canvas, w: Int, h: Int, rng: Random) {
    canvas.drawColor(Color.rgb(20, 24, 34))
    val cell = 12f
    val lightPaint = Paint().apply { isAntiAlias = false }
    val darkPaint = Paint().apply { isAntiAlias = false }
    var row = 0
    var y = 0f
    while (y < h) {
      var col = 0
      var x = 0f
      while (x < w) {
        val phase = (row + col) % 4
        val tone = if (phase < 2) 34 else 22
        val jitter = rng.nextInt(-2, 3)
        lightPaint.color = Color.rgb(tone + jitter, tone + 4 + jitter, tone + 12 + jitter)
        darkPaint.color = Color.rgb(14, 17, 25)
        canvas.drawRect(x, y, x + cell - 1f, y + cell - 1f, lightPaint)
        // Diagonal fiber highlight
        if (phase == 0) {
          darkPaint.color = Color.argb(40, 255, 255, 255)
          canvas.drawRect(x + 1f, y + 1f, x + cell * 0.55f, y + 2.5f, darkPaint)
        }
        x += cell
        col++
      }
      y += cell
      row++
    }
  }

  private fun drawBrushedTitanium(canvas: Canvas, w: Int, h: Int, rng: Random) {
    val bgPaint =
      Paint().apply {
        shader =
          LinearGradient(
            0f,
            0f,
            w.toFloat(),
            h.toFloat(),
            intArrayOf(Color.rgb(44, 51, 61), Color.rgb(66, 76, 89), Color.rgb(38, 44, 53)),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    val streakPaint = Paint().apply { strokeWidth = 1.2f }
    for (i in 0 until 900) {
      val sy = rng.nextFloat() * h
      val sx = rng.nextFloat() * w
      val len = 45f + rng.nextFloat() * 140f
      val bright = rng.nextBoolean()
      streakPaint.color =
        if (bright) Color.argb(rng.nextInt(14, 34), 220, 232, 245)
        else Color.argb(rng.nextInt(14, 30), 12, 16, 22)
      canvas.drawLine(sx, sy, sx + len, sy + (rng.nextFloat() - 0.5f) * 3f, streakPaint)
    }

    // Machined alloy seam lines
    val seamPaint =
      Paint().apply {
        color = Color.argb(45, 10, 14, 20)
        strokeWidth = 2f
      }
    canvas.drawLine(0f, h * 0.25f, w.toFloat(), h * 0.25f, seamPaint)
    canvas.drawLine(0f, h * 0.75f, w.toFloat(), h * 0.75f, seamPaint)
  }

  private fun drawTacticalGrid(canvas: Canvas, w: Int, h: Int, rng: Random) {
    canvas.drawColor(Color.rgb(12, 27, 48))

    val minorGrid =
      Paint().apply {
        color = Color.argb(28, 120, 200, 255)
        strokeWidth = 1f
      }
    val majorGrid =
      Paint().apply {
        color = Color.argb(60, 140, 220, 255)
        strokeWidth = 1.4f
      }

    val step = 24f
    var x = 0f
    var idx = 0
    while (x <= w) {
      canvas.drawLine(x, 0f, x, h.toFloat(), if (idx % 4 == 0) majorGrid else minorGrid)
      x += step
      idx++
    }
    var y = 0f
    idx = 0
    while (y <= h) {
      canvas.drawLine(0f, y, w.toFloat(), y, if (idx % 4 == 0) majorGrid else minorGrid)
      y += step
      idx++
    }

    // Technical reticle arcs
    val ringPaint =
      Paint().apply {
        style = Paint.Style.STROKE
        color = Color.argb(42, 160, 230, 255)
        strokeWidth = 1.3f
      }
    canvas.drawCircle(w * 0.5f, h * 0.5f, 115f, ringPaint)
    canvas.drawCircle(w * 0.5f, h * 0.5f, 195f, ringPaint)

    // Subtle sensor flecks
    val dotPaint = Paint().apply { color = Color.argb(35, 180, 240, 255) }
    repeat(180) {
      canvas.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h, 1.2f, dotPaint)
    }
  }

  private fun drawVolcanicBasalt(canvas: Canvas, w: Int, h: Int, rng: Random) {
    canvas.drawColor(Color.rgb(29, 25, 28))

    // Mineral stone mottling
    val patchPaint = Paint().apply { isAntiAlias = true }
    repeat(260) {
      val px = rng.nextFloat() * w
      val py = rng.nextFloat() * h
      val r = 14f + rng.nextFloat() * 44f
      val shade = rng.nextInt(18, 48)
      patchPaint.color = Color.argb(36, shade + 6, shade, shade + 2)
      canvas.drawCircle(px, py, r, patchPaint)
    }

    // Basalt fracture veins
    val crackPaint =
      Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        isAntiAlias = true
      }
    repeat(32) {
      var cx = rng.nextFloat() * w
      var cy = rng.nextFloat() * h
      var angle = rng.nextFloat() * 2f * PI.toFloat()
      crackPaint.color = Color.argb(65, 10, 8, 10)
      for (seg in 0 until 8) {
        angle += (rng.nextFloat() - 0.5f) * 0.9f
        val len = 14f + rng.nextFloat() * 24f
        val nx = cx + cos(angle) * len
        val ny = cy + sin(angle) * len
        canvas.drawLine(cx, cy, nx, ny, crackPaint)
        cx = nx
        cy = ny
      }
    }

    // Subtle mineral crystal specks
    val speckPaint = Paint()
    repeat(420) {
      val bright = rng.nextInt(60, 120)
      speckPaint.color = Color.argb(38, bright, bright - 6, bright - 4)
      canvas.drawRect(
        rng.nextFloat() * w,
        rng.nextFloat() * h,
        rng.nextFloat() * 2f + 1f,
        rng.nextFloat() * 2f + 1f,
        speckPaint,
      )
    }
  }

  private fun drawArcadeWoodgrain(canvas: Canvas, w: Int, h: Int, rng: Random) {
    // Warm maple/lacquer base planks
    val plankCount = 6
    val plankWidth = w.toFloat() / plankCount
    val plankPaint = Paint()
    for (p in 0 until plankCount) {
      val baseR = 92 + rng.nextInt(-10, 12)
      val baseG = 60 + rng.nextInt(-7, 9)
      val baseB = 36 + rng.nextInt(-5, 6)
      plankPaint.color = Color.rgb(baseR, baseG, baseB)
      canvas.drawRect(p * plankWidth, 0f, (p + 1) * plankWidth, h.toFloat(), plankPaint)
    }

    // Organic woodgrain rings along each plank
    val grainPaint =
      Paint().apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.3f
        isAntiAlias = true
      }
    for (p in 0 until plankCount) {
      val centerX = (p + 0.5f) * plankWidth
      val phase = rng.nextFloat() * 10f
      for (line in 0 until 18) {
        val offset = (line - 9) * (plankWidth / 18f)
        grainPaint.color =
          if (line % 2 == 0) Color.argb(38, 42, 24, 12) else Color.argb(26, 165, 118, 72)
        var prevX = centerX + offset
        var prevY = 0f
        var y = 16f
        while (y <= h) {
          val wave = sin(y * 0.022f + phase + line * 0.3f) * 4.5f
          val nx = (centerX + offset + wave).coerceIn(p * plankWidth + 1f, (p + 1) * plankWidth - 1f)
          canvas.drawLine(prevX, prevY, nx, y, grainPaint)
          prevX = nx
          prevY = y
          y += 16f
        }
      }
      // Plank seam
      val seam = Paint().apply { color = Color.argb(80, 26, 14, 8); strokeWidth = 2f }
      canvas.drawLine(p * plankWidth, 0f, p * plankWidth, h.toFloat(), seam)
    }

    // Glossy arcade clear-coat sheen
    val sheen =
      Paint().apply {
        shader =
          LinearGradient(
            0f,
            0f,
            w.toFloat(),
            h.toFloat(),
            intArrayOf(
              Color.argb(36, 255, 245, 220),
              Color.argb(0, 255, 245, 220),
              Color.argb(26, 255, 235, 190),
            ),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), sheen)
  }
}
