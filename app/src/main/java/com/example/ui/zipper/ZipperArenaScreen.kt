package com.example.ui.zipper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.ZipperPaletteId
import com.example.model.ZipperSettings
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import com.example.zipper.ZipperItemSnapshot
import com.example.zipper.ZipperPlayerFieldSnapshot
import com.example.zipper.ZipperSnapshot
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

@Composable
fun ZipperArenaScreen(
  settings: ZipperSettings,
  snapshot: ZipperSnapshot,
  onBeginDrag: (isP1: Boolean, normX: Float, normY: Float) -> Unit,
  onDragMove: (isP1: Boolean, normX: Float, normY: Float) -> Unit,
  onEndDrag: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.fabricDark, pal.fabricLight)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top player / CPU fabric field (rotated 180° in 2P Face-Off so zippers mirror cleanly!)
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ZipperPlayerHud(
          label = oppLabel,
          unzippedCount = snapshot.p2Field.unzippedCount,
          accent = pal.p2Color,
        )
        ZipperFabricCanvas(
          field = snapshot.p2Field,
          palette = pal,
          accent = pal.p2Color,
          interactive = isTwoPlayer,
          testTag = "zipper_p2_stage",
          onBeginDrag = { nx, ny -> onBeginDrag(false, nx, ny) },
          onDragMove = { nx, ny -> onDragMove(false, nx, ny) },
          onEndDrag = { onEndDrag(false) },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }

      ZipperCenterHud(
        snapshot = snapshot,
        palette = pal,
        onPauseClick = onPauseClick,
      )

      // Bottom P1 fabric field
      Column(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ZipperPlayerHud(
          label = "P1",
          unzippedCount = snapshot.p1Field.unzippedCount,
          accent = pal.p1Color,
        )
        ZipperFabricCanvas(
          field = snapshot.p1Field,
          palette = pal,
          accent = pal.p1Color,
          interactive = true,
          testTag = "zipper_p1_stage",
          onBeginDrag = { nx, ny -> onBeginDrag(true, nx, ny) },
          onDragMove = { nx, ny -> onDragMove(true, nx, ny) },
          onEndDrag = { onEndDrag(true) },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun ZipperPlayerHud(
  label: String,
  unzippedCount: Int,
  accent: Color,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.45f))
        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("$label · $unzippedCount UNZIPPED", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = accent)
    Text("DRAG PULL TAB ALONG TRACK", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFCBD5E1))
  }
}

@Composable
private fun ZipperCenterHud(
  snapshot: ZipperSnapshot,
  palette: ZipperPaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.58f))
        .border(1.dp, palette.pullTabGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      String.format(Locale.US, "%.1fs", snapshot.timeLeftSec),
      style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
      color = palette.pullTabGold,
    )
    Text(
      snapshot.statusBanner,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = Color(0xFFE2E8F0),
      maxLines = 1,
      modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("zipper_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Zipper Blitz", tint = Color.White)
    }
  }
}

@Composable
private fun ZipperFabricCanvas(
  field: ZipperPlayerFieldSnapshot,
  palette: ZipperPaletteId,
  accent: Color,
  interactive: Boolean,
  testTag: String,
  onBeginDrag: (normX: Float, normY: Float) -> Unit,
  onDragMove: (normX: Float, normY: Float) -> Unit,
  onEndDrag: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.verticalGradient(listOf(palette.fabricLight, palette.fabricDark)))
        .border(2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .then(
          if (interactive) {
            Modifier.pointerInput(Unit) {
              detectDragGestures(
                onDragStart = { off ->
                  onBeginDrag(off.x / size.width.toFloat(), off.y / size.height.toFloat())
                },
                onDrag = { change, _ ->
                  change.consume()
                  onDragMove(change.position.x / size.width.toFloat(), change.position.y / size.height.toFloat())
                },
                onDragEnd = onEndDrag,
                onDragCancel = onEndDrag,
              )
            }
          } else {
            Modifier
          },
        )
        .testTag(testTag),
  ) {
    Canvas(Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Subtle stitched denim/fabric weave lines
      val stitch = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
      drawRoundRect(
        color = palette.pullTabGold.copy(alpha = 0.22f),
        topLeft = Offset(10f, 10f),
        size = Size(max(1f, w - 20f), max(1f, h - 20f)),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 2.5f, pathEffect = stitch),
      )

      // Draw completed zippers under active ones
      field.zippers.sortedBy { if (it.completed) 0 else 1 }.forEach { z ->
        drawZipperTrack(z, palette, accent, textMeasurer)
      }

      // Floating +1 popups
      field.popups.forEach { pop ->
        val layout =
          textMeasurer.measure(
            pop.text,
            TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Black, color = palette.pullTabGold.copy(alpha = pop.alpha)),
          )
        drawText(
          layout,
          topLeft =
            Offset(
              (pop.x * w - layout.size.width * 0.5f).coerceIn(4f, max(4f, w - layout.size.width - 4f)),
              (pop.y * h - layout.size.height * 0.5f).coerceIn(4f, max(4f, h - layout.size.height - 4f)),
            ),
        )
      }
    }
  }
}

private fun DrawScope.drawZipperTrack(
  z: ZipperItemSnapshot,
  palette: ZipperPaletteId,
  accent: Color,
  textMeasurer: TextMeasurer,
) {
  val w = size.width
  val h = size.height
  val sx = z.startX * w
  val sy = z.startY * h
  val ex = z.endX * w
  val ey = z.endY * h

  val dx = ex - sx
  val dy = ey - sy
  val len = max(1f, hypot(dx, dy))
  val ux = dx / len
  val uy = dy / len
  // Perpendicular normal vector
  val nx = -uy
  val ny = ux

  val sliderDist = z.progress * len
  val kx = sx + ux * sliderDist
  val ky = sy + uy * sliderDist
  val alpha = z.fadeAlpha

  val spreadHalf = size.minDimension * 0.052f
  val closedGap = size.minDimension * 0.011f

  // Revealed bright under-fabric V-opening behind slider
  if (z.progress > 0.02f) {
    val openPath = Path().apply {
      moveTo(sx + nx * spreadHalf, sy + ny * spreadHalf)
      lineTo(kx, ky)
      lineTo(sx - nx * spreadHalf, sy - ny * spreadHalf)
      close()
    }
    drawPath(openPath, palette.underFabric.copy(alpha = 0.86f * alpha))
  }

  // Dark backing seam ahead of slider
  drawLine(
    color = Color.Black.copy(alpha = 0.55f * alpha),
    start = Offset(kx, ky),
    end = Offset(ex, ey),
    strokeWidth = size.minDimension * 0.032f,
    cap = StrokeCap.Round,
  )

  // Individual metallic teeth along both sides (separated behind slider, interlocked ahead)
  val toothSpacing = max(10f, len / 18f)
  val toothCount = (len / toothSpacing).toInt().coerceIn(8, 22)
  val toothLen = size.minDimension * 0.018f
  val toothThick = max(3f, toothSpacing * 0.42f)

  for (i in 0..toothCount) {
    val t = i.toFloat() / toothCount
    val dist = t * len
    val bx = sx + ux * dist
    val by = sy + uy * dist

    if (dist < sliderDist) {
      val openFrac = ((sliderDist - dist) / max(1f, sliderDist)).coerceIn(0f, 1f)
      val offset = closedGap + spreadHalf * (0.25f + 0.75f * openFrac)
      // Left separated tooth
      drawLine(
        palette.teethMetal.copy(alpha = alpha),
        Offset(bx + nx * offset, by + ny * offset),
        Offset(bx + nx * (offset - toothLen), by + ny * (offset - toothLen)),
        toothThick,
      )
      // Right separated tooth
      drawLine(
        palette.teethMetal.copy(alpha = alpha),
        Offset(bx - nx * offset, by - ny * offset),
        Offset(bx - nx * (offset - toothLen), by - ny * (offset - toothLen)),
        toothThick,
      )
    } else {
      val stagger = if (i % 2 == 0) 1f else -1f
      val p1 = Offset(bx + nx * stagger * closedGap, by + ny * stagger * closedGap)
      val p2 = Offset(bx - nx * stagger * closedGap * 0.4f, by - ny * stagger * closedGap * 0.4f)
      drawLine(palette.teethMetal.copy(alpha = alpha), p1, p2, toothThick)
    }
  }

  // Direction guide chevron near end if not completed
  if (!z.completed) {
    val angle = atan2(dy, dx)
    val tipX = ex + ux * 6f
    val tipY = ey + uy * 6f
    val wing = 11f
    val c1 = Offset(tipX - cos(angle - 0.55f) * wing, tipY - sin(angle - 0.55f) * wing)
    val c2 = Offset(tipX - cos(angle + 0.55f) * wing, tipY - sin(angle + 0.55f) * wing)
    drawLine(accent.copy(alpha = 0.65f), Offset(tipX, tipY), c1, 3f, StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.65f), Offset(tipX, tipY), c2, 3f, StrokeCap.Round)
  }

  // Order badge (#1, #2, ...) at zipper start so identical sequence is visually obvious
  val badgeLbl =
    textMeasurer.measure(
      "#${z.orderIndex + 1}",
      TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.75f * alpha)),
    )
  drawText(
    badgeLbl,
    topLeft = Offset((sx - badgeLbl.size.width * 0.5f).coerceIn(2f, w - 24f), (sy - badgeLbl.size.height - 8f).coerceIn(2f, h - 20f)),
  )

  // Metallic zipper slider & pull-tab
  if (!z.completed) {
    val tabR = size.minDimension * 0.044f
    if (z.isGrabbed) {
      drawCircle(accent.copy(alpha = 0.30f), tabR * 1.45f, Offset(kx, ky))
    }
    // Slider carriage body
    drawCircle(Color(0xFF0F172A), tabR * 0.88f, Offset(kx, ky))
    drawCircle(palette.pullTabGold, tabR * 0.88f, Offset(kx, ky), style = Stroke(3.2f))
    // Pull tab ring trailing behind
    val px = kx - ux * tabR * 0.9f
    val py = ky - uy * tabR * 0.9f
    drawLine(palette.pullTabGold, Offset(kx, ky), Offset(px, py), 5f, StrokeCap.Round)
    drawCircle(accent, tabR * 0.42f, Offset(px, py))
  }
}
