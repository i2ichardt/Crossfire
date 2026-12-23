package com.example.suite

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

/**
 * Shared App Store-quality 2.5D Canvas drawing helpers for the Wave 1 & Wave 2
 * arcade, racing, sports, board, and party suite games.
 */
object SuiteArtKit {

  fun DrawScope.drawGlossyOrb(center: Offset, r: Float, base: Color, rim: Color = Color.White.copy(alpha = 0.55f)) {
    drawCircle(Color.Black.copy(alpha = 0.28f), r, center + Offset(2f, 4f))
    drawCircle(
      Brush.radialGradient(
        listOf(Color.White.copy(alpha = 0.85f), base, base.copy(alpha = 0.88f)),
        center - Offset(r * 0.30f, r * 0.30f),
        r * 1.45f,
      ),
      r,
      center,
    )
    drawCircle(rim, r, center, style = Stroke(1.8f))
    drawOval(Color.White.copy(alpha = 0.45f), Offset(center.x - r * 0.48f, center.y - r * 0.54f), Size(r * 0.44f, r * 0.22f))
  }

  fun DrawScope.drawGlossyBrick(topLeft: Offset, size: Size, color: Color) {
    drawRoundRect(Color.Black.copy(alpha = 0.28f), topLeft + Offset(0f, 3f), size, CornerRadius(7f))
    drawRoundRect(
      Brush.verticalGradient(listOf(color.copy(alpha = 1f), color.copy(alpha = 0.82f)), startY = topLeft.y, endY = topLeft.y + size.height),
      topLeft,
      size,
      CornerRadius(7f),
    )
    drawRoundRect(
      Color.White.copy(alpha = 0.38f),
      Offset(topLeft.x + 3f, topLeft.y + 2f),
      Size((size.width - 6f).coerceAtLeast(2f), (size.height * 0.34f).coerceAtLeast(2f)),
      CornerRadius(5f),
    )
    drawRoundRect(Color.White.copy(alpha = 0.22f), topLeft, size, CornerRadius(7f), style = Stroke(1.5f))
  }

  fun DrawScope.drawNeonGridBg(step: Float = 44f, tint: Color = Color(0xFF38BDF8), alpha: Float = 0.10f) {
    var x = 0f
    while (x <= size.width) {
      drawLine(tint.copy(alpha = alpha), Offset(x, 0f), Offset(x, size.height), 1.5f)
      x += step
    }
    var y = 0f
    while (y <= size.height) {
      drawLine(tint.copy(alpha = alpha), Offset(0f, y), Offset(size.width, y), 1.5f)
      y += step
    }
  }

  fun DrawScope.drawChromeBumper(center: Offset, r: Float, color: Color, flash: Boolean = false) {
    drawCircle(color.copy(alpha = if (flash) 0.55f else 0.24f), r * 1.42f, center)
    drawCircle(Brush.radialGradient(listOf(Color.White, color, Color(0xFF0F172A)), center - Offset(r * 0.25f, r * 0.25f), r * 1.35f), r, center)
    drawCircle(Color(0xFFE2E8F0), r, center, style = Stroke(3.5f))
    drawCircle(Color.White.copy(alpha = 0.85f), r * 0.42f, center, style = Stroke(2.2f))
  }

  fun DrawScope.drawTopDownCar(center: Offset, w: Float, h: Float, bodyColor: Color, angleDeg: Float = 0f) {
    rotate(angleDeg, center) {
      val tl = Offset(center.x - w * 0.5f, center.y - h * 0.5f)
      // Shadow
      drawRoundRect(Color.Black.copy(alpha = 0.35f), tl + Offset(4f, 6f), Size(w, h), CornerRadius(w * 0.28f))
      // Wheels
      val ww = w * 0.22f
      val wh = h * 0.24f
      listOf(
        Offset(tl.x - ww * 0.4f, tl.y + h * 0.14f),
        Offset(tl.x + w - ww * 0.6f, tl.y + h * 0.14f),
        Offset(tl.x - ww * 0.4f, tl.y + h * 0.62f),
        Offset(tl.x + w - ww * 0.6f, tl.y + h * 0.62f),
      ).forEach { drawRoundRect(Color(0xFF0F172A), it, Size(ww, wh), CornerRadius(3f)) }
      // Chassis
      drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.3f), bodyColor, bodyColor), startY = tl.y, endY = tl.y + h), tl, Size(w, h), CornerRadius(w * 0.28f))
      // Racing stripe
      drawRect(Color.White.copy(alpha = 0.65f), Offset(center.x - w * 0.08f, tl.y + 3f), Size(w * 0.16f, h - 6f))
      // Windshield
      drawRoundRect(Color(0xFFBAE6FD), Offset(tl.x + w * 0.16f, tl.y + h * 0.26f), Size(w * 0.68f, h * 0.22f), CornerRadius(w * 0.14f))
      // Headlight glow
      drawCircle(Color(0xFFFEF08A), w * 0.09f, Offset(tl.x + w * 0.24f, tl.y + h * 0.08f))
      drawCircle(Color(0xFFFEF08A), w * 0.09f, Offset(tl.x + w * 0.76f, tl.y + h * 0.08f))
      drawRoundRect(Color.Black.copy(alpha = 0.35f), tl, Size(w, h), CornerRadius(w * 0.28f), style = Stroke(2f))
    }
  }

  fun DrawScope.drawGlossyMallet(center: Offset, r: Float, color: Color) {
    drawCircle(color.copy(alpha = 0.24f), r * 1.25f, center)
    drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.75f), color, color.copy(alpha = 0.85f)), center - Offset(r * 0.25f, r * 0.25f), r * 1.4f), r, center)
    drawCircle(Color.White.copy(alpha = 0.8f), r, center, style = Stroke(3f))
    drawCircle(color.copy(alpha = 0.9f), r * 0.48f, center)
    drawCircle(Color.White.copy(alpha = 0.85f), r * 0.48f, center, style = Stroke(2.2f))
  }

  fun DrawScope.drawArcadeStar(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
      moveTo(center.x, center.y - r)
      quadraticTo(center.x + r * 0.2f, center.y - r * 0.2f, center.x + r, center.y)
      quadraticTo(center.x + r * 0.2f, center.y + r * 0.2f, center.x, center.y + r)
      quadraticTo(center.x - r * 0.2f, center.y + r * 0.2f, center.x - r, center.y)
      quadraticTo(center.x - r * 0.2f, center.y - r * 0.2f, center.x, center.y - r)
      close()
    }
    drawPath(p, color)
  }

  fun DrawScope.drawWovenRopeLine(start: Offset, end: Offset, thickness: Float = 18f) {
    drawLine(Color(0xFF451A03), start + Offset(0f, 3f), end + Offset(0f, 3f), thickness + 4f, StrokeCap.Round)
    drawLine(Color(0xFFD97706), start, end, thickness, StrokeCap.Round)
    drawLine(Color(0xFFFDE68A), start - Offset(0f, thickness * 0.16f), end - Offset(0f, thickness * 0.16f), thickness * 0.35f, StrokeCap.Round)
  }
}
