package com.example.suite.coop

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared App Store-quality 2.5D illustrated Canvas art kit used BOTH inside the
 * 12 amusement-park co-op games AND inside their Hub picker icons so every icon
 * faithfully matches its live in-game artwork.
 */
object CoopArtKit {

  fun DrawScope.drawCloud(center: Offset, scale: Float, alpha: Float = 0.85f) {
    val c = Color.White.copy(alpha = alpha)
    drawCircle(c, 22f * scale, center + Offset(-20f * scale, 4f * scale))
    drawCircle(c, 28f * scale, center)
    drawCircle(c, 20f * scale, center + Offset(22f * scale, 5f * scale))
    drawRoundRect(
      c,
      Offset(center.x - 36f * scale, center.y + 2f * scale),
      Size(72f * scale, 22f * scale),
      CornerRadius(12f * scale, 12f * scale),
    )
  }

  fun DrawScope.drawStarSparkle(center: Offset, r: Float, color: Color) {
    val p =
      Path().apply {
        moveTo(center.x, center.y - r)
        quadraticTo(center.x + r * 0.18f, center.y - r * 0.18f, center.x + r, center.y)
        quadraticTo(center.x + r * 0.18f, center.y + r * 0.18f, center.x, center.y + r)
        quadraticTo(center.x - r * 0.18f, center.y + r * 0.18f, center.x - r, center.y)
        quadraticTo(center.x - r * 0.18f, center.y - r * 0.18f, center.x, center.y - r)
        close()
      }
    drawPath(p, color)
  }

  fun DrawScope.drawBuntingGarland(y: Float, count: Int = 9) {
    val cols = listOf(Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF38BDF8), Color(0xFFEC4899), Color(0xFF4ADE80))
    val step = size.width / count
    drawLine(Color.White.copy(alpha = 0.7f), Offset(0f, y), Offset(size.width, y), 2.5f)
    for (i in 0 until count) {
      val sx = i * step
      val p =
        Path().apply {
          moveTo(sx + 2f, y)
          lineTo(sx + step - 2f, y)
          lineTo(sx + step * 0.5f, y + step * 0.52f)
          close()
        }
      drawPath(p, cols[i % cols.size])
    }
  }

  // 1. Canoe Raiders
  fun DrawScope.drawCanoeBoat(center: Offset, scale: Float, angleDeg: Float = 0f, flash: Boolean = false) {
    rotate(angleDeg, pivot = center) {
      // Soft water shadow
      val shadow =
        Path().apply {
          moveTo(center.x, center.y - 58f * scale)
          quadraticTo(center.x + 34f * scale, center.y, center.x, center.y + 58f * scale)
          quadraticTo(center.x - 34f * scale, center.y, center.x, center.y - 58f * scale)
          close()
        }
      drawPath(shadow, Color(0xFF032338).copy(alpha = 0.45f))
      // Hull
      val hull =
        Path().apply {
          moveTo(center.x, center.y - 54f * scale)
          quadraticTo(center.x + 32f * scale, center.y - 4f * scale, center.x, center.y + 54f * scale)
          quadraticTo(center.x - 32f * scale, center.y - 4f * scale, center.x, center.y - 54f * scale)
          close()
        }
      drawPath(
        hull,
        if (flash) Brush.verticalGradient(listOf(Color.White, Color(0xFFFDE047)))
        else Brush.horizontalGradient(listOf(Color(0xFFC2410C), Color(0xFFF97316), Color(0xFFFDBA74), Color(0xFFC2410C))),
      )
      drawPath(hull, Color(0xFF7C2D12), style = Stroke(3.2f * scale))
      // Wooden benches
      drawRoundRect(Color(0xFF92400E), Offset(center.x - 18f * scale, center.y - 20f * scale), Size(36f * scale, 8f * scale), CornerRadius(4f * scale))
      drawRoundRect(Color(0xFF92400E), Offset(center.x - 18f * scale, center.y + 12f * scale), Size(36f * scale, 8f * scale), CornerRadius(4f * scale))
      // Paddles
      drawLine(Color(0xFFFDE68A), Offset(center.x - 16f * scale, center.y - 16f * scale), Offset(center.x - 42f * scale, center.y + 4f * scale), 5f * scale, StrokeCap.Round)
      drawCircle(Color(0xFF38BDF8), 9f * scale, Offset(center.x - 42f * scale, center.y + 4f * scale))
      drawLine(Color(0xFFFDE68A), Offset(center.x + 16f * scale, center.y + 16f * scale), Offset(center.x + 42f * scale, center.y + 34f * scale), 5f * scale, StrokeCap.Round)
      drawCircle(Color(0xFFFACC15), 9f * scale, Offset(center.x + 42f * scale, center.y + 34f * scale))
      // Two kids' helmets
      drawCircle(Color(0xFF0284C7), 13f * scale, Offset(center.x, center.y - 18f * scale))
      drawCircle(Color(0xFFBAE6FD), 5f * scale, Offset(center.x - 3f * scale, center.y - 22f * scale))
      drawCircle(Color(0xFFEAB308), 13f * scale, Offset(center.x, center.y + 16f * scale))
      drawCircle(Color(0xFFFEF08A), 5f * scale, Offset(center.x - 3f * scale, center.y + 12f * scale))
    }
  }

  fun DrawScope.drawRubberDuck(center: Offset, r: Float) {
    drawCircle(Color(0xFF032338).copy(alpha = 0.25f), r * 1.05f, center + Offset(0f, r * 0.22f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFCA8A04)), center - Offset(r * 0.25f, r * 0.25f), r * 1.4f), r, center)
    drawCircle(Color(0xFF854D0E), r, center, style = Stroke(2f))
    // Wing highlight
    drawArc(Color(0xFFEAB308), 10f, 160f, false, Offset(center.x - r * 0.65f, center.y - r * 0.1f), Size(r * 0.9f, r * 0.65f), style = Stroke(r * 0.22f, cap = StrokeCap.Round))
    // Orange beak & cute eye
    drawRoundRect(Color(0xFFF97316), Offset(center.x + r * 0.55f, center.y - r * 0.28f), Size(r * 0.55f, r * 0.34f), CornerRadius(r * 0.2f))
    drawCircle(Color(0xFF0F172A), r * 0.13f, Offset(center.x + r * 0.28f, center.y - r * 0.28f))
    drawCircle(Color.White, r * 0.05f, Offset(center.x + r * 0.32f, center.y - r * 0.32f))
  }

  fun DrawScope.drawRiverBoulder(center: Offset, r: Float) {
    drawCircle(Color.White.copy(alpha = 0.45f), r * 1.18f, center, style = Stroke(r * 0.14f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF1E293B)), center - Offset(r * 0.3f, r * 0.3f), r * 1.4f), r, center)
    drawCircle(Color(0xFF0F172A), r, center, style = Stroke(2.2f))
    drawCircle(Color(0xFFCBD5E1).copy(alpha = 0.55f), r * 0.28f, center - Offset(r * 0.32f, r * 0.30f))
  }

  // 2. Giant Robot Walk
  fun DrawScope.drawMascotRobot(center: Offset, scale: Float, leftLift: Float = 0f, rightLift: Float = 0f, wobbleDeg: Float = 0f) {
    rotate(wobbleDeg, pivot = center + Offset(0f, 38f * scale)) {
      // Left leg
      drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFF86EFAC), Color(0xFF22C55E), Color(0xFF15803D))),
        Offset(center.x - 42f * scale, center.y + (16f + leftLift) * scale),
        Size(30f * scale, 62f * scale),
        CornerRadius(10f * scale),
      )
      drawRoundRect(Color(0xFF14532D), Offset(center.x - 46f * scale, center.y + (66f + leftLift) * scale), Size(38f * scale, 18f * scale), CornerRadius(8f * scale))
      // Right leg
      drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFFF9A8D4), Color(0xFFEC4899), Color(0xFFBE185D))),
        Offset(center.x + 12f * scale, center.y + (16f + rightLift) * scale),
        Size(30f * scale, 62f * scale),
        CornerRadius(10f * scale),
      )
      drawRoundRect(Color(0xFF831843), Offset(center.x + 8f * scale, center.y + (66f + rightLift) * scale), Size(38f * scale, 18f * scale), CornerRadius(8f * scale))
      // Torso
      val bodyRect = Offset(center.x - 54f * scale, center.y - 44f * scale)
      drawRoundRect(
        Brush.linearGradient(listOf(Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFF0C4A6E)), start = bodyRect, end = bodyRect + Offset(108f * scale, 70f * scale)),
        bodyRect,
        Size(108f * scale, 72f * scale),
        CornerRadius(20f * scale),
      )
      drawRoundRect(Color(0xFF082F49), bodyRect, Size(108f * scale, 72f * scale), CornerRadius(20f * scale), style = Stroke(3f * scale))
      // Chest gauge
      drawRoundRect(Color(0xFF0F172A), Offset(center.x - 32f * scale, center.y - 26f * scale), Size(64f * scale, 34f * scale), CornerRadius(10f * scale))
      drawCircle(Color(0xFF4ADE80), 8f * scale, Offset(center.x - 14f * scale, center.y - 9f * scale))
      drawCircle(Color(0xFFFACC15), 8f * scale, Offset(center.x + 14f * scale, center.y - 9f * scale))
      // Head & Antenna
      drawLine(Color(0xFFFDE047), Offset(center.x, center.y - 94f * scale), Offset(center.x, center.y - 116f * scale), 4f * scale, StrokeCap.Round)
      drawCircle(Color(0xFFEF4444), 9f * scale, Offset(center.x, center.y - 118f * scale))
      val headRect = Offset(center.x - 42f * scale, center.y - 96f * scale)
      drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFCA8A04))),
        headRect,
        Size(84f * scale, 56f * scale),
        CornerRadius(18f * scale),
      )
      drawRoundRect(Color(0xFF713F12), headRect, Size(84f * scale, 56f * scale), CornerRadius(18f * scale), style = Stroke(3f * scale))
      // Goofy expressive eyes + grin
      drawCircle(Color.White, 12f * scale, Offset(center.x - 17f * scale, center.y - 72f * scale))
      drawCircle(Color.White, 12f * scale, Offset(center.x + 17f * scale, center.y - 72f * scale))
      drawCircle(Color(0xFF0F172A), 6f * scale, Offset(center.x - 15f * scale, center.y - 72f * scale))
      drawCircle(Color(0xFF0F172A), 6f * scale, Offset(center.x + 15f * scale, center.y - 72f * scale))
      drawArc(Color(0xFF713F12), 15f, 150f, false, Offset(center.x - 18f * scale, center.y - 62f * scale), Size(36f * scale, 16f * scale), style = Stroke(3.5f * scale, cap = StrokeCap.Round))
    }
  }

  // 3. Parachute Catch
  fun DrawScope.drawParachutePrize(center: Offset, scale: Float, canopyColor: Color) {
    // Canopy strings
    drawLine(Color.White.copy(alpha = 0.85f), center + Offset(-26f * scale, -14f * scale), center + Offset(-5f * scale, 12f * scale), 2f * scale)
    drawLine(Color.White.copy(alpha = 0.85f), center + Offset(26f * scale, -14f * scale), center + Offset(5f * scale, 12f * scale), 2f * scale)
    drawLine(Color.White.copy(alpha = 0.85f), center + Offset(0f, -18f * scale), center + Offset(0f, 12f * scale), 2f * scale)
    // Dome canopy
    drawArc(canopyColor, 180f, 180f, true, Offset(center.x - 32f * scale, center.y - 44f * scale), Size(64f * scale, 56f * scale))
    drawArc(Color.White.copy(alpha = 0.55f), 205f, 45f, true, Offset(center.x - 32f * scale, center.y - 44f * scale), Size(64f * scale, 56f * scale))
    drawArc(Color(0xFF0F172A).copy(alpha = 0.3f), 180f, 180f, false, Offset(center.x - 32f * scale, center.y - 44f * scale), Size(64f * scale, 56f * scale), style = Stroke(2.2f * scale))
    // Cute teddy/star plushie box
    drawRoundRect(
      Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))),
      Offset(center.x - 16f * scale, center.y + 8f * scale),
      Size(32f * scale, 26f * scale),
      CornerRadius(8f * scale),
    )
    drawRect(Color(0xFFEF4444), Offset(center.x - 4f * scale, center.y + 8f * scale), Size(8f * scale, 26f * scale))
    drawCircle(Color(0xFFEF4444), 5f * scale, Offset(center.x, center.y + 6f * scale))
  }

  fun DrawScope.drawCartoonAnvil(center: Offset, scale: Float) {
    val p =
      Path().apply {
        moveTo(center.x - 28f * scale, center.y - 12f * scale)
        lineTo(center.x + 28f * scale, center.y - 12f * scale)
        lineTo(center.x + 18f * scale, center.y + 2f * scale)
        lineTo(center.x + 24f * scale, center.y + 18f * scale)
        lineTo(center.x - 24f * scale, center.y + 18f * scale)
        lineTo(center.x - 18f * scale, center.y + 2f * scale)
        close()
      }
    drawPath(p, Brush.verticalGradient(listOf(Color(0xFF64748B), Color(0xFF1E293B), Color(0xFF020617))))
    drawPath(p, Color(0xFF94A3B8), style = Stroke(2f * scale))
    drawCircle(Color(0xFFEF4444), 5f * scale, center + Offset(0f, 3f * scale))
  }

  // 4. Keepy-Uppy Glossy Balloon
  fun DrawScope.drawGlossyBalloon(center: Offset, r: Float, color: Color) {
    // Curved string
    val s =
      Path().apply {
        moveTo(center.x, center.y + r * 1.02f)
        quadraticTo(center.x + r * 0.25f, center.y + r * 1.45f, center.x - r * 0.1f, center.y + r * 1.85f)
      }
    drawPath(s, Color.White.copy(alpha = 0.85f), style = Stroke(2.6f, cap = StrokeCap.Round))
    // Shadow
    drawCircle(Color.Black.copy(alpha = 0.18f), r, center + Offset(3f, 6f))
    // Balloon body
    drawCircle(
      Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), color, color.copy(alpha = 0.85f)), center - Offset(r * 0.35f, r * 0.35f), r * 1.4f),
      r,
      center,
    )
    // Specular shine oval
    drawOval(Color.White.copy(alpha = 0.55f), Offset(center.x - r * 0.52f, center.y - r * 0.58f), Size(r * 0.42f, r * 0.24f))
    // Knot
    drawCircle(color, r * 0.16f, center + Offset(0f, r * 1.02f))
  }

  // 5. Coaster Cart
  fun DrawScope.drawCoasterCart(center: Offset, scale: Float, deg: Float = 0f) {
    rotate(deg, pivot = center) {
      // Passengers cheering
      drawCircle(Color(0xFFFACC15), 14f * scale, Offset(center.x - 18f * scale, center.y - 34f * scale))
      drawCircle(Color(0xFF0F172A), 3f * scale, Offset(center.x - 21f * scale, center.y - 36f * scale))
      drawCircle(Color(0xFF0F172A), 3f * scale, Offset(center.x - 14f * scale, center.y - 36f * scale))
      drawCircle(Color(0xFF38BDF8), 14f * scale, Offset(center.x + 18f * scale, center.y - 34f * scale))
      drawCircle(Color(0xFF0F172A), 3f * scale, Offset(center.x + 14f * scale, center.y - 36f * scale))
      drawCircle(Color(0xFF0F172A), 3f * scale, Offset(center.x + 21f * scale, center.y - 36f * scale))
      // Glossy red cart
      val bodyTop = Offset(center.x - 46f * scale, center.y - 24f * scale)
      drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFFFCA5A5), Color(0xFFEF4444), Color(0xFF991B1B))),
        bodyTop,
        Size(92f * scale, 36f * scale),
        CornerRadius(12f * scale),
      )
      drawRoundRect(Color(0xFFFACC15), Offset(center.x - 40f * scale, center.y - 12f * scale), Size(80f * scale, 7f * scale), CornerRadius(3f * scale))
      drawRoundRect(Color(0xFF450A0A), bodyTop, Size(92f * scale, 36f * scale), CornerRadius(12f * scale), style = Stroke(3f * scale))
      // Wheels
      listOf(-26f, 26f).forEach { dx ->
        drawCircle(Color(0xFF1E293B), 13f * scale, Offset(center.x + dx * scale, center.y + 14f * scale))
        drawCircle(Color(0xFFE2E8F0), 6f * scale, Offset(center.x + dx * scale, center.y + 14f * scale))
      }
    }
  }

  // 6. Ice Cream Cone & Scoops
  fun DrawScope.drawWaffleCone(topCenter: Offset, width: Float, height: Float) {
    val p =
      Path().apply {
        moveTo(topCenter.x - width * 0.5f, topCenter.y)
        lineTo(topCenter.x + width * 0.5f, topCenter.y)
        lineTo(topCenter.x, topCenter.y + height)
        close()
      }
    drawPath(p, Brush.horizontalGradient(listOf(Color(0xFFB45309), Color(0xFFF59E0B), Color(0xFFD97706))))
    drawPath(p, Color(0xFF78350F), style = Stroke(2.4f, join = StrokeJoin.Round))
    drawLine(Color(0xFF92400E).copy(alpha = 0.5f), Offset(topCenter.x - width * 0.28f, topCenter.y + height * 0.1f), Offset(topCenter.x + width * 0.12f, topCenter.y + height * 0.65f), 2f)
    drawLine(Color(0xFF92400E).copy(alpha = 0.5f), Offset(topCenter.x + width * 0.28f, topCenter.y + height * 0.1f), Offset(topCenter.x - width * 0.12f, topCenter.y + height * 0.65f), 2f)
  }

  fun DrawScope.drawIceCreamScoop(center: Offset, r: Float, color: Color) {
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.75f), color, color), center - Offset(r * 0.25f, r * 0.25f), r * 1.4f), r, center)
    drawCircle(Color.White.copy(alpha = 0.55f), r * 0.26f, center - Offset(r * 0.35f, r * 0.32f))
    // Sprinkles
    drawLine(Color(0xFFFACC15), center + Offset(-r * 0.2f, -r * 0.1f), center + Offset(r * 0.05f, -r * 0.2f), 3f, StrokeCap.Round)
    drawLine(Color(0xFF38BDF8), center + Offset(r * 0.15f, r * 0.12f), center + Offset(r * 0.32f, -r * 0.04f), 3f, StrokeCap.Round)
  }

  // 7. Firework Burst
  fun DrawScope.drawFireworkBurstArt(center: Offset, maxR: Float, color: Color, progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val rad = maxR * (0.25f + progress * 0.75f)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = alpha * 0.8f), color.copy(alpha = alpha * 0.3f), Color.Transparent), center, rad), rad, center)
    for (i in 0 until 12) {
      val a = (i * 30.0) * PI / 180.0
      val p1 = Offset(center.x + (cos(a) * rad * 0.35f).toFloat(), center.y + (sin(a) * rad * 0.35f).toFloat())
      val p2 = Offset(center.x + (cos(a) * rad).toFloat(), center.y + (sin(a) * rad).toFloat())
      drawLine(color.copy(alpha = alpha), p1, p2, 5.5f * (1f - progress * 0.4f), StrokeCap.Round)
      drawCircle(Color.White.copy(alpha = alpha), 4.5f, p2)
    }
  }

  // 8. Popcorn / Snack Box
  fun DrawScope.drawPopcornBox(center: Offset, scale: Float) {
    // Fluffy popcorn puffs
    listOf(-12f to -18f, 0f to -24f, 12f to -18f, -6f to -12f, 8f to -12f).forEach { (dx, dy) ->
      drawCircle(Color(0xFFFEF08A), 9f * scale, center + Offset(dx * scale, dy * scale))
      drawCircle(Color(0xFFFDE047), 4f * scale, center + Offset((dx - 2f) * scale, (dy - 2f) * scale))
    }
    // Red & white striped tub
    val top = Offset(center.x - 18f * scale, center.y - 10f * scale)
    drawRoundRect(Color.White, top, Size(36f * scale, 34f * scale), CornerRadius(6f * scale))
    drawRect(Color(0xFFEF4444), Offset(top.x + 5f * scale, top.y), Size(7f * scale, 34f * scale))
    drawRect(Color(0xFFEF4444), Offset(top.x + 22f * scale, top.y), Size(7f * scale, 34f * scale))
    drawRoundRect(Color(0xFF991B1B), top, Size(36f * scale, 34f * scale), CornerRadius(6f * scale), style = Stroke(2.2f * scale))
  }

  // 9. Cute Haunted Ghost
  fun DrawScope.drawCuteGhost(center: Offset, scale: Float, tint: Color) {
    val p =
      Path().apply {
        moveTo(center.x - 28f * scale, center.y + 24f * scale)
        lineTo(center.x - 28f * scale, center.y - 4f * scale)
        quadraticTo(center.x - 28f * scale, center.y - 36f * scale, center.x, center.y - 36f * scale)
        quadraticTo(center.x + 28f * scale, center.y - 36f * scale, center.x + 28f * scale, center.y - 4f * scale)
        lineTo(center.x + 28f * scale, center.y + 24f * scale)
        quadraticTo(center.x + 18f * scale, center.y + 12f * scale, center.x + 10f * scale, center.y + 24f * scale)
        quadraticTo(center.x, center.y + 12f * scale, center.x - 10f * scale, center.y + 24f * scale)
        quadraticTo(center.x - 18f * scale, center.y + 12f * scale, center.x - 28f * scale, center.y + 24f * scale)
        close()
      }
    drawPath(p, Brush.verticalGradient(listOf(Color.White, tint)))
    drawPath(p, Color(0xFF1E293B).copy(alpha = 0.35f), style = Stroke(2.2f * scale))
    // Big friendly eyes & rosy cheeks
    drawCircle(Color(0xFF0F172A), 6f * scale, center + Offset(-10f * scale, -8f * scale))
    drawCircle(Color(0xFF0F172A), 6f * scale, center + Offset(10f * scale, -8f * scale))
    drawCircle(Color.White, 2.2f * scale, center + Offset(-8f * scale, -10f * scale))
    drawCircle(Color.White, 2.2f * scale, center + Offset(12f * scale, -10f * scale))
    drawCircle(Color(0xFFF472B6).copy(alpha = 0.55f), 5f * scale, center + Offset(-16f * scale, 2f * scale))
    drawCircle(Color(0xFFF472B6).copy(alpha = 0.55f), 5f * scale, center + Offset(16f * scale, 2f * scale))
  }

  // 10. Toy Park Train Engine
  fun DrawScope.drawToyTrain(center: Offset, scale: Float) {
    // Puff smoke
    drawCircle(Color.White.copy(alpha = 0.72f), 11f * scale, center + Offset(26f * scale, -52f * scale))
    drawCircle(Color.White.copy(alpha = 0.5f), 15f * scale, center + Offset(8f * scale, -64f * scale))
    // Cab
    drawRoundRect(Color(0xFFEF4444), Offset(center.x - 42f * scale, center.y - 42f * scale), Size(38f * scale, 46f * scale), CornerRadius(8f * scale))
    drawRoundRect(Color(0xFFBAE6FD), Offset(center.x - 35f * scale, center.y - 34f * scale), Size(24f * scale, 18f * scale), CornerRadius(4f * scale))
    // Boiler
    drawRoundRect(
      Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFCA8A04))),
      Offset(center.x - 8f * scale, center.y - 26f * scale),
      Size(52f * scale, 30f * scale),
      CornerRadius(10f * scale),
    )
    // Smokestack
    drawRoundRect(Color(0xFF1E293B), Offset(center.x + 18f * scale, center.y - 44f * scale), Size(16f * scale, 20f * scale), CornerRadius(4f * scale))
    // Wheels
    listOf(-24f, 6f, 30f).forEach { dx ->
      drawCircle(Color(0xFF0F172A), 12f * scale, center + Offset(dx * scale, 6f * scale))
      drawCircle(Color(0xFFFACC15), 5f * scale, center + Offset(dx * scale, 6f * scale))
    }
  }

  // 11. Yellow Submarine
  fun DrawScope.drawYellowSub(center: Offset, scale: Float) {
    // Periscope tower
    drawRoundRect(Color(0xFFEAB308), Offset(center.x - 14f * scale, center.y - 36f * scale), Size(28f * scale, 20f * scale), CornerRadius(8f * scale))
    drawLine(Color(0xFF713F12), Offset(center.x + 2f * scale, center.y - 36f * scale), Offset(center.x + 2f * scale, center.y - 48f * scale), 5f * scale, StrokeCap.Round)
    drawLine(Color(0xFF713F12), Offset(center.x + 2f * scale, center.y - 48f * scale), Offset(center.x + 14f * scale, center.y - 48f * scale), 5f * scale, StrokeCap.Round)
    // Propeller
    drawRoundRect(Color(0xFFF97316), Offset(center.x - 54f * scale, center.y - 16f * scale), Size(10f * scale, 32f * scale), CornerRadius(4f * scale))
    // Main hull
    val top = Offset(center.x - 46f * scale, center.y - 22f * scale)
    drawRoundRect(
      Brush.verticalGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFCA8A04))),
      top,
      Size(92f * scale, 44f * scale),
      CornerRadius(22f * scale),
    )
    drawRoundRect(Color(0xFF713F12), top, Size(92f * scale, 44f * scale), CornerRadius(22f * scale), style = Stroke(2.8f * scale))
    // Portholes
    listOf(-18f, 6f, 28f).forEach { dx ->
      drawCircle(Color(0xFF0369A1), 9f * scale, center + Offset(dx * scale, 0f))
      drawCircle(Color(0xFFBAE6FD), 3.5f * scale, center + Offset((dx - 2.5f) * scale, -2.5f * scale))
    }
  }

  // 12. Parade Drum & Cymbal
  fun DrawScope.drawParadeDrum(center: Offset, r: Float, accent: Color) {
    drawCircle(Color.Black.copy(alpha = 0.25f), r, center + Offset(0f, 5f))
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0), accent), center - Offset(r * 0.25f, r * 0.25f), r * 1.3f), r, center)
    drawCircle(accent, r, center, style = Stroke(r * 0.24f))
    drawStarSparkle(center, r * 0.42f, accent)
  }
}
