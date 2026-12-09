package com.example.ui.nascar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.model.NascarPaletteId
import com.example.model.NascarTrackId
import com.example.nascar.CarState
import com.example.nascar.NascarGeometry
import com.example.nascar.NascarSnapshot
import com.example.nascar.NascarTrackRegistry
import com.example.nascar.OvalTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NascarCanvas(
  trackId: NascarTrackId,
  palette: NascarPaletteId,
  snapshot: NascarSnapshot,
  modifier: Modifier = Modifier,
) {
  val track = remember(trackId) { NascarTrackRegistry.get(trackId) }
  val textMeasurer = rememberTextMeasurer()

  val aiColors = remember(palette) {
    listOf(
      Color(0xFFF97316), // #24 Flame Orange (when #2 isn't P2)
      Color(0xFFEAB308), // #48 Gold
      Color(0xFF22C55E), // #18 Lime
      Color(0xFFD946EF), // #11 Magenta
      Color(0xFFEF4444), // #88 Crimson
    )
  }

  Canvas(
    modifier =
      modifier
        .fillMaxSize()
        .clipToBounds()
        .background(palette.stadiumBg)
  ) {
    val unit = minOf(size.width / NascarGeometry.WIDTH, size.height / NascarGeometry.HEIGHT)
    val ox = (size.width - NascarGeometry.WIDTH * unit) * 0.5f
    val oy = (size.height - NascarGeometry.HEIGHT * unit) * 0.5f

    val shake = snapshot.screenShake
    val shakeX = if (shake > 0.01f) (Random.nextFloat() - 0.5f) * shake * 10f else 0f
    val shakeY = if (shake > 0.01f) (Random.nextFloat() - 0.5f) * shake * 10f else 0f

    fun sx(nx: Float) = ox + nx * unit + shakeX
    fun sy(ny: Float) = oy + ny * unit + shakeY

    // 1. Stadium outer grass & infield oval
    drawRect(
      color = palette.infieldColor.copy(alpha = 0.52f),
      topLeft = Offset(sx(0f), sy(0f)),
      size = Size(NascarGeometry.WIDTH * unit, NascarGeometry.HEIGHT * unit),
    )

    // 2. Pit Lane Apron Ribbon along frontstretch (s in [0.78..1.0] & [0.0..0.20])
    drawPitApron(track, palette, unit, ::sx, ::sy)

    // 3. Main Asphalt Track Surface + Outer SAFER Barrier + Rubbered Groove
    drawTrackLoop(track, palette, unit, ::sx, ::sy)

    // 4. Start/Finish Checkered Strip at s = 0
    drawStartFinishLine(track, unit, ::sx, ::sy)

    // 5. Highlighted Pit Box Stall (pulses amber/green when P1 or P2 is low on fuel)
    val anyLowFuel = snapshot.cars.any { it.isHuman && it.fuel < 26f }
    drawPitBox(track, palette, anyLowFuel, unit, ::sx, ::sy, textMeasurer)

    // 6. Stock Cars (draft ribbons + car chassis + roof number)
    val sortedForRender = snapshot.cars.sortedBy { if (it.isHuman) 1 else 0 }
    for (car in sortedForRender) {
      val carColor =
        when {
          car.isP1 -> palette.p1CarColor
          car.isP2 -> palette.p2CarColor
          else -> aiColors[(car.id - 2).coerceIn(0, aiColors.lastIndex)]
        }
      drawStockCar(car, carColor, unit, ::sx, ::sy, textMeasurer)
    }

    // 7. Sparks from wall rubs / pack contact
    for (sp in snapshot.sparks) {
      val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
      val c = if (sp.isGold) Color(0xFFFDE047) else Color(0xFFFF6B35)
      drawCircle(
        color = c.copy(alpha = alpha),
        radius = (2.2f + alpha * 1.8f) * (unit / 420f).coerceIn(0.6f, 1.5f),
        center = Offset(sx(sp.x), sy(sp.y)),
      )
    }
  }
}

private fun DrawScope.drawPitApron(
  track: OvalTrack,
  palette: NascarPaletteId,
  unit: Float,
  sx: (Float) -> Float,
  sy: (Float) -> Float,
) {
  val pitPath = Path()
  val steps = 80
  val startS = NascarGeometry.PIT_ENTRY_START_S
  val span = (1f - startS) + NascarGeometry.PIT_EXIT_END_S
  // Outer edge of pit lane (d = -0.96) -> inner edge (d = -1.52)
  for (i in 0..steps) {
    val s = OvalTrack.wrapS(startS + (i.toFloat() / steps) * span)
    val (px, py) = track.worldPosition(s, -0.94f)
    if (i == 0) pitPath.moveTo(sx(px), sy(py)) else pitPath.lineTo(sx(px), sy(py))
  }
  for (i in steps downTo 0) {
    val s = OvalTrack.wrapS(startS + (i.toFloat() / steps) * span)
    val (px, py) = track.worldPosition(s, NascarGeometry.PIT_MIN_D - 0.04f)
    pitPath.lineTo(sx(px), sy(py))
  }
  pitPath.close()
  drawPath(pitPath, color = palette.asphaltColor.copy(alpha = 0.88f))

  // Dashed yellow pit-road commitment line
  val divider = Path()
  for (i in 0..steps) {
    val s = OvalTrack.wrapS(startS + (i.toFloat() / steps) * span)
    val (px, py) = track.worldPosition(s, NascarGeometry.PIT_WALL_D)
    if (i == 0) divider.moveTo(sx(px), sy(py)) else divider.lineTo(sx(px), sy(py))
  }
  drawPath(
    divider,
    color = Color(0xFFFACC15).copy(alpha = 0.78f),
    style =
      Stroke(
        width = 0.008f * unit,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.025f * unit, 0.018f * unit)),
      ),
  )
}

private fun DrawScope.drawTrackLoop(
  track: OvalTrack,
  palette: NascarPaletteId,
  unit: Float,
  sx: (Float) -> Float,
  sy: (Float) -> Float,
) {
  val n = track.samples.size
  val step = 4
  val centerPath = Path()
  val groovePath = Path()
  val outerPath = Path()
  val innerPath = Path()

  for (i in 0 until n step step) {
    val s = i.toFloat() / n.toFloat()
    val (cx, cy) = track.worldPosition(s, 0f)
    val (gx, gy) = track.worldPosition(s, -0.25f)
    val (ox, oy) = track.worldPosition(s, 1.0f)
    val (ix, iy) = track.worldPosition(s, -1.0f)
    if (i == 0) {
      centerPath.moveTo(sx(cx), sy(cy))
      groovePath.moveTo(sx(gx), sy(gy))
      outerPath.moveTo(sx(ox), sy(oy))
      innerPath.moveTo(sx(ix), sy(iy))
    } else {
      centerPath.lineTo(sx(cx), sy(cy))
      groovePath.lineTo(sx(gx), sy(gy))
      outerPath.lineTo(sx(ox), sy(oy))
      innerPath.lineTo(sx(ix), sy(iy))
    }
  }
  centerPath.close()
  groovePath.close()
  outerPath.close()
  innerPath.close()

  val trackStrokeWidth = track.samples.first().halfWidth * 2.0f * unit

  // Outer SAFER barrier glow & main track asphalt
  drawPath(
    path = centerPath,
    color = palette.wallAccent,
    style = Stroke(width = trackStrokeWidth + 0.020f * unit, join = StrokeJoin.Round),
  )
  drawPath(
    path = centerPath,
    color = palette.asphaltColor,
    style = Stroke(width = trackStrokeWidth, join = StrokeJoin.Round),
  )

  // Darker rubbered-in racing groove
  drawPath(
    path = groovePath,
    color = Color.Black.copy(alpha = 0.24f),
    style = Stroke(width = trackStrokeWidth * 0.42f, join = StrokeJoin.Round),
  )

  // Subtle dashed lane line at center
  drawPath(
    path = centerPath,
    color = Color.White.copy(alpha = 0.22f),
    style =
      Stroke(
        width = 0.005f * unit,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.03f * unit, 0.03f * unit)),
      ),
  )

  // Red/white corner rumble strips & crisp white apron edge
  drawPath(
    path = outerPath,
    color = Color.White.copy(alpha = 0.72f),
    style = Stroke(width = 0.007f * unit, join = StrokeJoin.Round),
  )
  drawPath(
    path = innerPath,
    color = Color.White.copy(alpha = 0.55f),
    style = Stroke(width = 0.006f * unit, join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawStartFinishLine(
  track: OvalTrack,
  unit: Float,
  sx: (Float) -> Float,
  sy: (Float) -> Float,
) {
  val sample = track.sampleAt(0f)
  val cols = 8
  val dStart = -0.98f
  val dEnd = 0.98f
  val stepD = (dEnd - dStart) / cols
  val stripLen = 0.022f * unit

  for (c in 0 until cols) {
    val dMid = dStart + (c + 0.5f) * stepD
    val (px, py) = track.worldPosition(0f, dMid)
    val segW = stepD * sample.halfWidth * unit
    val angDeg = (kotlin.math.atan2(sample.tx, -sample.ty) * 180f / PI.toFloat())
    rotate(degrees = angDeg, pivot = Offset(sx(px), sy(py))) {
      drawRect(
        color = if (c % 2 == 0) Color.White else Color(0xFF111827),
        topLeft = Offset(sx(px) - segW * 0.5f, sy(py) - stripLen * 0.5f),
        size = Size(segW, stripLen * 0.5f),
      )
      drawRect(
        color = if (c % 2 == 0) Color(0xFF111827) else Color.White,
        topLeft = Offset(sx(px) - segW * 0.5f, sy(py)),
        size = Size(segW, stripLen * 0.5f),
      )
    }
  }
}

private fun DrawScope.drawPitBox(
  track: OvalTrack,
  palette: NascarPaletteId,
  highlight: Boolean,
  unit: Float,
  sx: (Float) -> Float,
  sy: (Float) -> Float,
  textMeasurer: TextMeasurer,
) {
  val midS = (NascarGeometry.PIT_BOX_START_S + NascarGeometry.PIT_BOX_END_S) * 0.5f
  val (bx, by) = track.worldPosition(midS, -1.26f)
  val boxW = 0.056f * unit
  val boxH = 0.095f * unit
  val sample = track.sampleAt(midS)
  val angDeg = (kotlin.math.atan2(sample.tx, -sample.ty) * 180f / PI.toFloat())
  val boxColor = if (highlight) Color(0xFF22C55E) else palette.wallAccent

  rotate(degrees = angDeg, pivot = Offset(sx(bx), sy(by))) {
    drawRoundRect(
      color = boxColor.copy(alpha = if (highlight) 0.34f else 0.18f),
      topLeft = Offset(sx(bx) - boxW * 0.5f, sy(by) - boxH * 0.5f),
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
      color = boxColor,
      topLeft = Offset(sx(bx) - boxW * 0.5f, sy(by) - boxH * 0.5f),
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(4f, 4f),
      style = Stroke(width = if (highlight) 2.5f else 1.5f),
    )
  }

  val label = textMeasurer.measure(
    text = "PIT",
    style = TextStyle(color = boxColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
  )
  drawText(
    textLayoutResult = label,
    topLeft = Offset(sx(bx) - label.size.width * 0.5f, sy(by) - label.size.height * 0.5f),
  )
}

private fun DrawScope.drawStockCar(
  car: CarState,
  carColor: Color,
  unit: Float,
  sx: (Float) -> Float,
  sy: (Float) -> Float,
  textMeasurer: TextMeasurer,
) {
  val cx = sx(car.x)
  val cy = sy(car.y)
  val carW = NascarGeometry.CAR_HALF_WID * 2f * unit
  val carL = NascarGeometry.CAR_HALF_LEN * 2f * unit
  val deg = car.angleRad * 180f / PI.toFloat()

  // Drafting slipstream air streaks behind car
  if (car.isDrafting) {
    rotate(degrees = deg, pivot = Offset(cx, cy)) {
      val draftAlpha = 0.55f
      drawLine(
        color = Color.White.copy(alpha = draftAlpha),
        start = Offset(cx - carW * 0.48f, cy - carL * 0.65f),
        end = Offset(cx - carW * 0.48f, cy + carL * 0.62f),
        strokeWidth = 2.0f,
        cap = StrokeCap.Round,
      )
      drawLine(
        color = Color.White.copy(alpha = draftAlpha),
        start = Offset(cx + carW * 0.48f, cy - carL * 0.65f),
        end = Offset(cx + carW * 0.48f, cy + carL * 0.62f),
        strokeWidth = 2.0f,
        cap = StrokeCap.Round,
      )
    }
  }

  rotate(degrees = deg, pivot = Offset(cx, cy)) {
    // Drop shadow
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.48f),
      topLeft = Offset(cx - carW * 0.5f + 2f, cy - carL * 0.5f + 2f),
      size = Size(carW, carL),
      cornerRadius = CornerRadius(carW * 0.25f, carW * 0.25f),
    )

    // Chassis body
    drawRoundRect(
      color = carColor,
      topLeft = Offset(cx - carW * 0.5f, cy - carL * 0.5f),
      size = Size(carW, carL),
      cornerRadius = CornerRadius(carW * 0.28f, carW * 0.28f),
    )

    // Hood racing stripe
    drawRect(
      color = Color.White.copy(alpha = 0.28f),
      topLeft = Offset(cx - carW * 0.16f, cy - carL * 0.46f),
      size = Size(carW * 0.32f, carL * 0.30f),
    )

    // Front & rear dark windshields
    drawRoundRect(
      color = Color(0xFF0F172A),
      topLeft = Offset(cx - carW * 0.36f, cy - carL * 0.22f),
      size = Size(carW * 0.72f, carL * 0.44f),
      cornerRadius = CornerRadius(3f, 3f),
    )

    // Roof square for car number
    drawRect(
      color = carColor,
      topLeft = Offset(cx - carW * 0.28f, cy - carL * 0.10f),
      size = Size(carW * 0.56f, carL * 0.26f),
    )

    // Rear spoiler bar
    drawRect(
      color = Color(0xFF111827),
      topLeft = Offset(cx - carW * 0.46f, cy + carL * 0.40f),
      size = Size(carW * 0.92f, carL * 0.09f),
    )

    // Glowing red brake lights when braking or low-fuel hazard pulse
    val hazardPulse = car.fuel < 20f && (sin(car.currentLapTimeSec * 12f) > 0f)
    if (car.brakeHeld || hazardPulse) {
      val lightColor = if (car.brakeHeld) Color(0xFFFF1E1E) else Color(0xFFFACC15)
      drawCircle(lightColor, radius = carW * 0.12f, center = Offset(cx - carW * 0.30f, cy + carL * 0.47f))
      drawCircle(lightColor, radius = carW * 0.12f, center = Offset(cx + carW * 0.30f, cy + carL * 0.47f))
    }

    // Human indicator crisp border
    if (car.isHuman) {
      drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - carW * 0.5f, cy - carL * 0.5f),
        size = Size(carW, carL),
        cornerRadius = CornerRadius(carW * 0.28f, carW * 0.28f),
        style = Stroke(width = 1.6f),
      )
    }
  }

  // Subtle roof number upright over human cars
  if (car.isHuman) {
    val numLayout =
      textMeasurer.measure(
        text = car.carNumber,
        style = TextStyle(color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black),
      )
    drawText(
      textLayoutResult = numLayout,
      topLeft = Offset(cx - numLayout.size.width * 0.5f, cy - numLayout.size.height * 0.5f),
    )
  }
}
