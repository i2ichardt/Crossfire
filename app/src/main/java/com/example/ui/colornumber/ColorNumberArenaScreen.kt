package com.example.ui.colornumber

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.colornumber.ColorCanvasSnapshot
import com.example.colornumber.ColorNumberSnapshot
import com.example.colornumber.ColorPainterSnapshot
import com.example.model.ColorArtTemplate
import com.example.model.ColorNumberPaletteId
import com.example.model.ColorNumberSettings
import com.example.model.ColorNumberVariant
import com.example.model.GameMode
import com.example.model.SwatchSpec
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale

@Composable
fun ColorNumberArenaScreen(
  settings: ColorNumberSettings,
  snapshot: ColorNumberSnapshot,
  onSelectColor: (isP1: Boolean, colorNumber: Int) -> Unit,
  onPaintCell: (isP1: Boolean, cellIndex: Int, isDragStroke: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val rivalCanvas = snapshot.rivalCanvas
  val isCompetitive = snapshot.variant == ColorNumberVariant.COMPETITIVE_RACE && rivalCanvas != null

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (isCompetitive) {
        // TOP PLAYER (P2 or CPU)
        val oppLabel = if (isTwoPlayer) "P2" else "CPU"
        Column(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
          verticalArrangement = Arrangement.spacedBy(4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          PainterHudRow(
            label = oppLabel,
            painter = snapshot.p2Painter,
            progressPct = rivalCanvas.progressPct,
            accent = pal.p2Accent,
            gold = pal.goldAccent,
          )
          Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            PixelCanvasGrid(
              canvas = rivalCanvas,
              template = snapshot.template,
              palette = pal,
              highlightedColor = if (isTwoPlayer) snapshot.p2Painter.selectedColor else null,
              interactive = isTwoPlayer,
              testTag = "cbn_p2_canvas",
              onPaintCell = { idx, drag -> onPaintCell(false, idx, drag) },
              modifier = Modifier.fillMaxSize(),
            )
          }
          if (isTwoPlayer) {
            SwatchDockRow(
              swatches = snapshot.template.swatches,
              remaining = rivalCanvas.remainingPerColor,
              selectedColor = snapshot.p2Painter.selectedColor,
              accent = pal.p2Accent,
              tagPrefix = "cbn_p2_swatch",
              onSelect = { c -> onSelectColor(false, c) },
            )
          }
        }

        // CENTER STATUS BAR
        CenterStudioBar(
          title = snapshot.template.displayName.uppercase(),
          sub = snapshot.statusBanner,
          accent = pal.goldAccent,
          onPauseClick = onPauseClick,
        )

        // BOTTOM PLAYER (P1)
        Column(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          PainterHudRow(
            label = "P1",
            painter = snapshot.p1Painter,
            progressPct = snapshot.primaryCanvas.progressPct,
            accent = pal.p1Accent,
            gold = pal.goldAccent,
          )
          Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            PixelCanvasGrid(
              canvas = snapshot.primaryCanvas,
              template = snapshot.template,
              palette = pal,
              highlightedColor = snapshot.p1Painter.selectedColor,
              interactive = true,
              testTag = "cbn_p1_canvas",
              onPaintCell = { idx, drag -> onPaintCell(true, idx, drag) },
              modifier = Modifier.fillMaxSize(),
            )
          }
          SwatchDockRow(
            swatches = snapshot.template.swatches,
            remaining = snapshot.primaryCanvas.remainingPerColor,
            selectedColor = snapshot.p1Painter.selectedColor,
            accent = pal.p1Accent,
            tagPrefix = "cbn_p1_swatch",
            onSelect = { c -> onSelectColor(true, c) },
          )
        }
      } else {
        // CO-OP MURAL: Shared canvas in center, top P2 dock (rotated 180° in 2P), bottom P1 dock
        val partnerLabel = if (isTwoPlayer) "PARTNER P2" else "STUDIO BOT"
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f }
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.35f))
              .border(1.dp, pal.p2Accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
              .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          PainterHudRow(
            label = partnerLabel,
            painter = snapshot.p2Painter,
            progressPct = snapshot.primaryCanvas.progressPct,
            accent = pal.p2Accent,
            gold = pal.goldAccent,
          )
          if (isTwoPlayer) {
            SwatchDockRow(
              swatches = snapshot.template.swatches,
              remaining = snapshot.primaryCanvas.remainingPerColor,
              selectedColor = snapshot.p2Painter.selectedColor,
              accent = pal.p2Accent,
              tagPrefix = "cbn_p2_swatch",
              onSelect = { c -> onSelectColor(false, c) },
            )
          }
        }

        // CENTER SHARED BANNER + TIMER
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .padding(horizontal = 10.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            String.format(Locale.US, "%02ds LEFT", snapshot.timeLeftSec.toInt().coerceAtLeast(0)),
            style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
            color = if (snapshot.timeLeftSec <= 12f) Color(0xFFFB7185) else pal.goldAccent,
          )
          Text(
            "${snapshot.primaryCanvas.paintedCount}/${snapshot.primaryCanvas.totalCells} (${snapshot.primaryCanvas.progressPct}%)",
            style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
          )
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("cbn_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
          }
        }

        // SHARED LARGE MURAL CANVAS
        // In 2P Local Co-Op, top half of shared canvas accepts P2 touches and bottom half accepts P1 touches!
        Box(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          CoOpSharedPixelCanvas(
            canvas = snapshot.primaryCanvas,
            template = snapshot.template,
            palette = pal,
            p1Color = snapshot.p1Painter.selectedColor,
            p2Color = if (isTwoPlayer) snapshot.p2Painter.selectedColor else null,
            isTwoPlayer = isTwoPlayer,
            testTag = "cbn_shared_canvas",
            onPaintCell = onPaintCell,
            modifier = Modifier.fillMaxSize(),
          )
        }

        // BOTTOM P1 DOCK
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.35f))
              .border(1.dp, pal.p1Accent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
              .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          PainterHudRow(
            label = "P1 PAINTER",
            painter = snapshot.p1Painter,
            progressPct = snapshot.primaryCanvas.progressPct,
            accent = pal.p1Accent,
            gold = pal.goldAccent,
          )
          SwatchDockRow(
            swatches = snapshot.template.swatches,
            remaining = snapshot.primaryCanvas.remainingPerColor,
            selectedColor = snapshot.p1Painter.selectedColor,
            accent = pal.p1Accent,
            tagPrefix = "cbn_p1_swatch",
            onSelect = { c -> onSelectColor(true, c) },
          )
        }
      }
    }
  }
}

@Composable
private fun CenterStudioBar(
  title: String,
  sub: String,
  accent: Color,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color.Black.copy(alpha = 0.50f))
        .padding(horizontal = 10.dp, vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = ScoreboardDisplayStyle.copy(fontSize = 12.sp), color = accent)
      Text(sub, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFE2E8F0), maxLines = 1)
    }
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("cbn_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
    }
  }
}

@Composable
private fun PainterHudRow(
  label: String,
  painter: ColorPainterSnapshot,
  progressPct: Int,
  accent: Color,
  gold: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = accent)
    Text(
      "$progressPct% · ${painter.score} PTS · ${painter.combo}x",
      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
      color = gold,
    )
  }
}

@Composable
private fun SwatchDockRow(
  swatches: List<SwatchSpec>,
  remaining: List<Int>,
  selectedColor: Int,
  accent: Color,
  tagPrefix: String,
  onSelect: (Int) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    swatches.forEachIndexed { idx, sw ->
      val rem = remaining.getOrElse(idx) { 0 }
      val isSel = selectedColor == sw.number
      val done = rem == 0
      Box(
        modifier =
          Modifier
            .weight(1f)
            .height(48.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (done) sw.color.copy(alpha = 0.35f) else sw.color)
            .border(
              width = if (isSel) 3.dp else 1.dp,
              color = if (isSel) Color.White else accent.copy(alpha = 0.45f),
              shape = RoundedCornerShape(10.dp),
            )
            .clickable { onSelect(sw.number) }
            .testTag("${tagPrefix}_${sw.number}"),
        contentAlignment = Alignment.Center,
      ) {
        if (done) {
          Icon(Icons.Filled.Check, contentDescription = "Done", tint = sw.textOnColor, modifier = Modifier.size(18.dp))
        } else {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              "${sw.number}",
              style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
              color = sw.textOnColor,
            )
            Text(
              "${rem}",
              style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
              color = sw.textOnColor.copy(alpha = 0.85f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PixelCanvasGrid(
  canvas: ColorCanvasSnapshot,
  template: ColorArtTemplate,
  palette: ColorNumberPaletteId,
  highlightedColor: Int?,
  interactive: Boolean,
  testTag: String,
  onPaintCell: (cellIndex: Int, isDragStroke: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestOnPaint by rememberUpdatedState(onPaintCell)
  val textMeasurer = rememberTextMeasurer()

  BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
    val side = minOf(maxWidth, maxHeight)
    Canvas(
      modifier =
        Modifier
          .size(side)
          .aspectRatio(1f)
          .clip(RoundedCornerShape(12.dp))
          .background(palette.boardPaper)
          .border(2.dp, palette.goldAccent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
          .testTag(testTag)
          .pointerInput(canvas.dim, interactive) {
            if (!interactive) return@pointerInput
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              val downCell = cellAt(down.position, size.width.toFloat(), size.height.toFloat(), canvas.dim)
              var lastCell = downCell
              if (downCell != null) {
                latestOnPaint(downCell, false)
              }
              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                val nextCell = cellAt(change.position, size.width.toFloat(), size.height.toFloat(), canvas.dim)
                if (nextCell != null && nextCell != lastCell) {
                  lastCell = nextCell
                  latestOnPaint(nextCell, true)
                }
                change.consume()
              }
            }
          },
    ) {
      drawPixelCanvasCells(canvas, template, palette, highlightedColor, null, textMeasurer)
    }
  }
}

@Composable
private fun CoOpSharedPixelCanvas(
  canvas: ColorCanvasSnapshot,
  template: ColorArtTemplate,
  palette: ColorNumberPaletteId,
  p1Color: Int,
  p2Color: Int?,
  isTwoPlayer: Boolean,
  testTag: String,
  onPaintCell: (isP1: Boolean, cellIndex: Int, isDragStroke: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestOnPaint by rememberUpdatedState(onPaintCell)
  val textMeasurer = rememberTextMeasurer()

  BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
    val side = minOf(maxWidth, maxHeight)
    Canvas(
      modifier =
        Modifier
          .size(side)
          .aspectRatio(1f)
          .clip(RoundedCornerShape(14.dp))
          .background(palette.boardPaper)
          .border(2.dp, palette.goldAccent.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
          .testTag(testTag)
          .pointerInput(canvas.dim, isTwoPlayer) {
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              val isP1Touch = !isTwoPlayer || down.position.y >= size.height * 0.5f
              val downCell = cellAt(down.position, size.width.toFloat(), size.height.toFloat(), canvas.dim)
              var lastCell = downCell
              if (downCell != null) {
                latestOnPaint(isP1Touch, downCell, false)
              }
              while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                val nextCell = cellAt(change.position, size.width.toFloat(), size.height.toFloat(), canvas.dim)
                if (nextCell != null && nextCell != lastCell) {
                  lastCell = nextCell
                  latestOnPaint(isP1Touch, nextCell, true)
                }
                change.consume()
              }
            }
          },
    ) {
      drawPixelCanvasCells(canvas, template, palette, p1Color, p2Color, textMeasurer)
      if (isTwoPlayer) {
        drawLine(
          color = palette.goldAccent.copy(alpha = 0.55f),
          start = Offset(0f, size.height * 0.5f),
          end = Offset(size.width, size.height * 0.5f),
          strokeWidth = 2.5f,
        )
      }
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPixelCanvasCells(
  canvas: ColorCanvasSnapshot,
  template: ColorArtTemplate,
  palette: ColorNumberPaletteId,
  p1Highlight: Int?,
  p2Highlight: Int?,
  textMeasurer: androidx.compose.ui.text.TextMeasurer,
) {
  val dim = canvas.dim
  val cellW = size.width / dim
  val cellH = size.height / dim
  val fontSizeSp = (cellW * 0.19f).coerceIn(8f, 15f).sp

  for (r in 0 until dim) {
    for (c in 0 until dim) {
      val idx = r * dim + c
      val targetNum = canvas.targetNumbers.getOrElse(idx) { 1 }
      val paintedBy = canvas.paintedByPlayer.getOrElse(idx) { 0 }
      val sw = template.swatches.getOrElse(targetNum - 1) { template.swatches.first() }
      val x0 = c * cellW
      val y0 = r * cellH

      if (paintedBy != 0) {
        drawRect(
          color = sw.color,
          topLeft = Offset(x0, y0),
          size = Size(cellW + 0.6f, cellH + 0.6f),
        )
      } else {
        val matchesP1 = p1Highlight == targetNum
        val matchesP2 = p2Highlight == targetNum
        val cellBg =
          when {
            matchesP1 && matchesP2 -> palette.goldAccent.copy(alpha = 0.25f)
            matchesP1 -> palette.p1Accent.copy(alpha = 0.18f)
            matchesP2 -> palette.p2Accent.copy(alpha = 0.18f)
            else -> palette.boardPaper
          }
        drawRect(cellBg, Offset(x0, y0), Size(cellW, cellH))
        drawRect(palette.gridLine, Offset(x0, y0), Size(cellW, cellH), style = Stroke(1f))

        val label = targetNum.toString()
        val measured =
          textMeasurer.measure(
            text = label,
            style =
              TextStyle(
                color = if (matchesP1 || matchesP2) Color(0xFF0F172A) else Color(0xFF64748B),
                fontSize = fontSizeSp,
                fontWeight = if (matchesP1 || matchesP2) FontWeight.ExtraBold else FontWeight.SemiBold,
              ),
          )
        drawText(
          textLayoutResult = measured,
          topLeft = Offset(x0 + (cellW - measured.size.width) * 0.5f, y0 + (cellH - measured.size.height) * 0.5f),
        )
      }

      if (canvas.errorFlashTimer > 0f && canvas.lastErrorCell == idx) {
        drawRect(
          color = Color(0xFFEF4444).copy(alpha = (canvas.errorFlashTimer / 0.40f).coerceIn(0f, 1f)),
          topLeft = Offset(x0 + 2f, y0 + 2f),
          size = Size(cellW - 4f, cellH - 4f),
          style = Stroke(3.5f),
        )
      }
    }
  }
}

private fun cellAt(pos: Offset, width: Float, height: Float, dim: Int): Int? {
  if (pos.x < 0f || pos.y < 0f || pos.x >= width || pos.y >= height) return null
  val col = ((pos.x / width) * dim).toInt().coerceIn(0, dim - 1)
  val row = ((pos.y / height) * dim).toInt().coerceIn(0, dim - 1)
  return row * dim + col
}
