package com.example.ui.fruitslice

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fruitslice.FruitBoardSnapshot
import com.example.fruitslice.FruitItemSnapshot
import com.example.fruitslice.FruitKind
import com.example.fruitslice.FruitSliceSnapshot
import com.example.model.FruitSlicePaletteId
import com.example.model.FruitSliceSettings
import com.example.model.FruitSliceWinRule
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

@Composable
fun FruitSliceArenaScreen(
  settings: FruitSliceSettings,
  snapshot: FruitSliceSnapshot,
  onSliceSegment: (isP1: Boolean, x0: Float, y0: Float, x1: Float, y1: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"
  val isShared = snapshot.rivalBoard == null

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.woodDark, pal.woodPlank)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (!isShared && snapshot.rivalBoard != null) {
        // SPLIT DOJO (synchronized mirrored waves)
        Column(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          FruitPlayerHud(
            label = oppLabel,
            score = snapshot.p2Score,
            lives = snapshot.p2Lives,
            combo = snapshot.p2Combo,
            winRule = snapshot.winRule,
            accent = pal.p2Blade,
            gold = pal.goldAccent,
          )
          FruitDojoCanvas(
            board = snapshot.rivalBoard,
            palette = pal,
            accent = pal.p2Blade,
            interactive = isTwoPlayer,
            sharedTwoPlayer = false,
            testTag = "fruit_p2_stage",
            onSlice = { _, x0, y0, x1, y1 -> onSliceSegment(false, x0, y0, x1, y1) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }

        FruitCenterHud(snapshot = snapshot, palette = pal, onPauseClick = onPauseClick)

        Column(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          FruitPlayerHud(
            label = "P1",
            score = snapshot.p1Score,
            lives = snapshot.p1Lives,
            combo = snapshot.p1Combo,
            winRule = snapshot.winRule,
            accent = pal.p1Blade,
            gold = pal.goldAccent,
          )
          FruitDojoCanvas(
            board = snapshot.primaryBoard,
            palette = pal,
            accent = pal.p1Blade,
            interactive = true,
            sharedTwoPlayer = false,
            testTag = "fruit_p1_stage",
            onSlice = { _, x0, y0, x1, y1 -> onSliceSegment(true, x0, y0, x1, y1) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }
      } else {
        // SHARED BOARD CLASH (one center board; multi-touch assigns top touches to P2, bottom touches to P1)
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        ) {
          FruitPlayerHud(
            label = oppLabel,
            score = snapshot.p2Score,
            lives = snapshot.p2Lives,
            combo = snapshot.p2Combo,
            winRule = snapshot.winRule,
            accent = pal.p2Blade,
            gold = pal.goldAccent,
          )
        }

        FruitCenterHud(snapshot = snapshot, palette = pal, onPauseClick = onPauseClick)

        FruitDojoCanvas(
          board = snapshot.primaryBoard,
          palette = pal,
          accent = pal.goldAccent,
          interactive = true,
          sharedTwoPlayer = isTwoPlayer,
          testTag = "fruit_shared_stage",
          onSlice = { byP1, x0, y0, x1, y1 -> onSliceSegment(byP1, x0, y0, x1, y1) },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )

        FruitPlayerHud(
          label = "P1",
          score = snapshot.p1Score,
          lives = snapshot.p1Lives,
          combo = snapshot.p1Combo,
          winRule = snapshot.winRule,
          accent = pal.p1Blade,
          gold = pal.goldAccent,
        )
      }
    }
  }
}

@Composable
private fun FruitPlayerHud(
  label: String,
  score: Int,
  lives: Int,
  combo: Int,
  winRule: FruitSliceWinRule,
  accent: Color,
  gold: Color,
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
    Text("$label · $score PTS", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = accent)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      if (combo >= 2) {
        Text("${combo}x BLITZ", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = gold)
      }
      if (winRule == FruitSliceWinRule.THREE_STRIKES) {
        val hearts = (0 until 3).joinToString(" ") { idx -> if (idx < lives) "★" else "✕" }
        Text(hearts, style = MonoTabularStyle.copy(fontSize = 13.sp), color = if (lives <= 1) Color(0xFFF87171) else gold)
      }
    }
  }
}

@Composable
private fun FruitCenterHud(
  snapshot: FruitSliceSnapshot,
  palette: FruitSlicePaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.58f))
        .border(1.dp, palette.goldAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val badge =
      if (snapshot.winRule == FruitSliceWinRule.TIMED_RUSH) {
        String.format(Locale.US, "%.1fs", snapshot.timeLeftSec)
      } else {
        "P1 ${snapshot.p1Lives}★ · P2 ${snapshot.p2Lives}★"
      }
    Text(badge, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = palette.goldAccent)
    Text(
      snapshot.statusBanner,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = Color(0xFFE2E8F0),
      maxLines = 1,
      modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("fruit_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Fruit Slice", tint = Color.White)
    }
  }
}

@Composable
private fun FruitDojoCanvas(
  board: FruitBoardSnapshot,
  palette: FruitSlicePaletteId,
  accent: Color,
  interactive: Boolean,
  sharedTwoPlayer: Boolean,
  testTag: String,
  onSlice: (isP1: Boolean, x0: Float, y0: Float, x1: Float, y1: Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.verticalGradient(listOf(palette.woodPlank, palette.woodDark)))
        .border(2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .then(
          if (interactive) {
            Modifier.pointerInput(sharedTwoPlayer) {
              // Multi-touch pointer tracking so both players can swipe simultaneously in Shared Board!
              awaitEachGesture {
                val first = awaitFirstDown(requireUnconsumed = false)
                val pointerOwners = mutableMapOf<Long, Boolean>()
                val prevPoints = mutableMapOf<Long, Offset>()
                val h = size.height.toFloat().coerceAtLeast(1f)
                val w = size.width.toFloat().coerceAtLeast(1f)
                pointerOwners[first.id.value] = if (sharedTwoPlayer) (first.position.y >= h * 0.5f) else true
                prevPoints[first.id.value] = first.position

                while (true) {
                  val event = awaitPointerEvent()
                  var anyPressed = false
                  for (ch in event.changes) {
                    if (ch.pressed) {
                      anyPressed = true
                      val pid = ch.id.value
                      val ownerP1 =
                        pointerOwners.getOrPut(pid) {
                          if (sharedTwoPlayer) ch.position.y >= h * 0.5f else true
                        }
                      val prev = prevPoints[pid] ?: ch.previousPosition
                      onSlice(
                        ownerP1,
                        (prev.x / w).coerceIn(0f, 1f),
                        (prev.y / h).coerceIn(0f, 1f),
                        (ch.position.x / w).coerceIn(0f, 1f),
                        (ch.position.y / h).coerceIn(0f, 1f),
                      )
                      prevPoints[pid] = ch.position
                      ch.consume()
                    } else {
                      pointerOwners.remove(ch.id.value)
                      prevPoints.remove(ch.id.value)
                    }
                  }
                  if (!anyPressed) break
                }
              }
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

      // Wooden dojo plank seams
      val plankCount = 6
      val pw = w / plankCount
      for (i in 1 until plankCount) {
        drawLine(palette.seamColor.copy(alpha = 0.65f), Offset(i * pw, 0f), Offset(i * pw, h), 3f)
      }
      if (sharedTwoPlayer) {
        drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 2f)
      }

      // Juice splatters underneath fruits
      board.drops.forEach { d ->
        val col = fruitJuiceColor(d.kind).copy(alpha = d.alpha * 0.85f)
        drawCircle(col, d.radius * size.minDimension, Offset(d.x * w, d.y * h))
      }

      // Sliced separating halves
      board.halves.forEach { half ->
        val cx = half.x * w
        val cy = half.y * h
        val r = half.radius * size.minDimension
        rotate(degrees = (half.cutAngleRad * 180f / PI).toFloat(), pivot = Offset(cx, cy)) {
          val rectTop = if (half.isLeftHalf) cy - r * 1.4f else cy
          val rectBot = if (half.isLeftHalf) cy else cy + r * 1.4f
          clipRect(left = cx - r * 1.4f, top = rectTop, right = cx + r * 1.4f, bottom = rectBot) {
            drawFruitGraphic(cx, cy, r, half.angleRad, half.kind, half.alpha)
          }
        }
      }

      // Intact spinning fruits & bombs
      board.fruits.forEach { f ->
        drawFruitGraphic(
          cx = f.x * w,
          cy = f.y * h,
          r = f.radius * size.minDimension,
          angleRad = f.angleRad,
          kind = f.kind,
          alpha = 1f,
        )
      }

      // Glowing katana blade trails
      board.blades.forEach { b ->
        val col = if (b.isP1) palette.p1Blade else palette.p2Blade
        val p0 = Offset(b.x0 * w, b.y0 * h)
        val p1 = Offset(b.x1 * w, b.y1 * h)
        drawLine(col.copy(alpha = b.alpha * 0.55f), p0, p1, strokeWidth = 14f * b.alpha + 2f, cap = StrokeCap.Round)
        drawLine(Color.White.copy(alpha = b.alpha), p0, p1, strokeWidth = 5.5f * b.alpha + 1f, cap = StrokeCap.Round)
      }

      // Floating score & combo popups
      board.popups.forEach { pop ->
        val col =
          when {
            pop.isPenalty -> Color(0xFFF87171)
            pop.isP1 -> palette.p1Blade
            else -> palette.p2Blade
          }.copy(alpha = pop.alpha)
        val layout = textMeasurer.measure(pop.text, TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Black, color = col))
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

private fun fruitJuiceColor(kind: FruitKind): Color =
  when (kind) {
    FruitKind.WATERMELON -> Color(0xFFEF4444)
    FruitKind.ORANGE -> Color(0xFFF97316)
    FruitKind.APPLE -> Color(0xFFFEF08A)
    FruitKind.PINEAPPLE -> Color(0xFFFACC15)
    FruitKind.DRAGON_STAR -> Color(0xFFE879F9)
    FruitKind.BOMB -> Color(0xFFFB923C)
  }

private fun DrawScope.drawFruitGraphic(
  cx: Float,
  cy: Float,
  r: Float,
  angleRad: Float,
  kind: FruitKind,
  alpha: Float,
) {
  val center = Offset(cx, cy)
  rotate(degrees = (angleRad * 180f / PI).toFloat(), pivot = center) {
    when (kind) {
      FruitKind.WATERMELON -> {
        drawCircle(Color(0xFF15803D).copy(alpha = alpha), r, center)
        drawCircle(Color(0xFF22C55E).copy(alpha = alpha), r * 0.85f, center, style = Stroke(r * 0.14f))
        drawCircle(Color(0xFFEF4444).copy(alpha = alpha), r * 0.72f, center)
        // Seeds
        for (i in 0 until 6) {
          val a = i * 1.047f
          drawCircle(Color(0xFF0F172A).copy(alpha = alpha), r * 0.08f, Offset(cx + cos(a) * r * 0.38f, cy + sin(a) * r * 0.38f))
        }
      }
      FruitKind.ORANGE -> {
        drawCircle(Color(0xFFEA580C).copy(alpha = alpha), r, center)
        drawCircle(Color(0xFFFB923C).copy(alpha = alpha), r * 0.84f, center)
        for (i in 0 until 6) {
          val a = i * 1.047f
          drawLine(Color(0xFFFFEDD5).copy(alpha = alpha), center, Offset(cx + cos(a) * r * 0.78f, cy + sin(a) * r * 0.78f), 2f)
        }
      }
      FruitKind.APPLE -> {
        drawCircle(Color(0xFFDC2626).copy(alpha = alpha), r, center)
        drawCircle(Color(0xFFFEF3C7).copy(alpha = 0.25f * alpha), r * 0.65f, Offset(cx - r * 0.2f, cy - r * 0.2f))
        drawLine(Color(0xFF78350F).copy(alpha = alpha), Offset(cx, cy - r * 0.85f), Offset(cx + r * 0.15f, cy - r * 1.25f), 4f, StrokeCap.Round)
        drawOval(Color(0xFF22C55E).copy(alpha = alpha), Offset(cx + r * 0.08f, cy - r * 1.25f), Size(r * 0.45f, r * 0.24f))
      }
      FruitKind.PINEAPPLE -> {
        drawOval(Color(0xFFEAB308).copy(alpha = alpha), Offset(cx - r * 0.78f, cy - r * 0.92f), Size(r * 1.56f, r * 1.84f))
        drawOval(Color(0xFFA16207).copy(alpha = alpha), Offset(cx - r * 0.78f, cy - r * 0.92f), Size(r * 1.56f, r * 1.84f), style = Stroke(2.5f))
        // Crown leaves
        drawLine(Color(0xFF16A34A).copy(alpha = alpha), Offset(cx, cy - r * 0.9f), Offset(cx - r * 0.35f, cy - r * 1.38f), 5f, StrokeCap.Round)
        drawLine(Color(0xFF22C55E).copy(alpha = alpha), Offset(cx, cy - r * 0.9f), Offset(cx, cy - r * 1.48f), 5f, StrokeCap.Round)
        drawLine(Color(0xFF16A34A).copy(alpha = alpha), Offset(cx, cy - r * 0.9f), Offset(cx + r * 0.35f, cy - r * 1.38f), 5f, StrokeCap.Round)
      }
      FruitKind.DRAGON_STAR -> {
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.28f * alpha), r * 1.32f, center)
        val path = Path()
        for (i in 0 until 10) {
          val rad = if (i % 2 == 0) r * 1.08f else r * 0.48f
          val a = (-PI / 2.0 + i * PI / 5.0).toFloat()
          val px = cx + cos(a) * rad
          val py = cy + sin(a) * rad
          if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(path, Color(0xFFD946EF).copy(alpha = alpha))
        drawPath(path, Color(0xFFFDE047).copy(alpha = alpha), style = Stroke(3f))
      }
      FruitKind.BOMB -> {
        drawCircle(Color(0xFF0F172A).copy(alpha = alpha), r, center)
        drawCircle(Color(0xFFEF4444).copy(alpha = alpha), r, center, style = Stroke(3f))
        // Red X emblem
        drawLine(Color(0xFFEF4444).copy(alpha = alpha), Offset(cx - r * 0.38f, cy - r * 0.38f), Offset(cx + r * 0.38f, cy + r * 0.38f), 4f, StrokeCap.Round)
        drawLine(Color(0xFFEF4444).copy(alpha = alpha), Offset(cx + r * 0.38f, cy - r * 0.38f), Offset(cx - r * 0.38f, cy + r * 0.38f), 4f, StrokeCap.Round)
        // Sparking fuse
        drawLine(Color(0xFFFBBF24).copy(alpha = alpha), Offset(cx, cy - r * 0.92f), Offset(cx + r * 0.42f, cy - r * 1.32f), 3.5f, StrokeCap.Round)
        drawCircle(Color(0xFFF97316).copy(alpha = alpha), r * 0.16f, Offset(cx + r * 0.44f, cy - r * 1.35f))
      }
    }
  }
}
