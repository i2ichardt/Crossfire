package com.example.ui.minesweeper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GpsFixed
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import com.example.minesweeper.MineBoardSnapshot
import com.example.minesweeper.MinesweeperSnapshot
import com.example.model.GameMode
import com.example.model.MinesweeperPaletteId
import com.example.model.MinesweeperSettings
import com.example.model.MinesweeperVariant
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale

@Composable
fun MinesweeperArenaScreen(
  settings: MinesweeperSettings,
  snapshot: MinesweeperSnapshot,
  p1FlagMode: Boolean,
  p2FlagMode: Boolean,
  onToggleFlagMode: (isP1: Boolean) -> Unit,
  onCellTap: (isP1: Boolean, cellIndex: Int) -> Unit,
  onCellLongPress: (isP1: Boolean, cellIndex: Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top Half: P2 / CPU Minefield (rotated 180° in 2P Local)
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        MinePlayerHudBar(
          label = oppLabel,
          board = snapshot.p2Board,
          targetRounds = snapshot.targetRounds,
          showScore = snapshot.variant == MinesweeperVariant.FLAG_BLITZ,
          flagMode = p2FlagMode,
          accent = pal.p2Color,
          flagGold = pal.flagColor,
          showFlagButton = isTwoPlayer,
          testTagPrefix = "mine_p2",
          onToggleFlagMode = { onToggleFlagMode(false) },
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          MineGridCanvas(
            board = snapshot.p2Board,
            palette = pal,
            accent = pal.p2Color,
            interactive = isTwoPlayer,
            testTag = "mine_p2_grid",
            onCellTap = { idx -> onCellTap(false, idx) },
            onCellLongPress = { idx -> onCellLongPress(false, idx) },
          )
        }
      }

      // Center Status Strip & Pause Button
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.62f))
            .border(1.5.dp, pal.flagColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            "R${snapshot.roundNumber} · P1 ${snapshot.p1Board.roundsWon} — ${snapshot.p2Board.roundsWon} $oppLabel",
            style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
            color = pal.flagColor,
          )
          Text(
            snapshot.statusBanner,
            style = MonoTabularStyle.copy(fontSize = 10.sp),
            color = Color(0xFFCBD5E1),
            maxLines = 1,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            String.format(Locale.US, "%.1fs", snapshot.elapsedSec),
            style = MonoTabularStyle.copy(fontSize = 11.sp),
            color = pal.p1Color,
          )
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("minesweeper_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
          }
        }
      }

      // Bottom Half: P1 Minefield
      Column(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          MineGridCanvas(
            board = snapshot.p1Board,
            palette = pal,
            accent = pal.p1Color,
            interactive = true,
            testTag = "mine_p1_grid",
            onCellTap = { idx -> onCellTap(true, idx) },
            onCellLongPress = { idx -> onCellLongPress(true, idx) },
          )
        }

        MinePlayerHudBar(
          label = "P1",
          board = snapshot.p1Board,
          targetRounds = snapshot.targetRounds,
          showScore = snapshot.variant == MinesweeperVariant.FLAG_BLITZ,
          flagMode = p1FlagMode,
          accent = pal.p1Color,
          flagGold = pal.flagColor,
          showFlagButton = true,
          testTagPrefix = "mine_p1",
          onToggleFlagMode = { onToggleFlagMode(true) },
        )
      }
    }
  }
}

@Composable
private fun MinePlayerHudBar(
  label: String,
  board: MineBoardSnapshot,
  targetRounds: Int,
  showScore: Boolean,
  flagMode: Boolean,
  accent: Color,
  flagGold: Color,
  showFlagButton: Boolean,
  testTagPrefix: String,
  onToggleFlagMode: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color.Black.copy(alpha = 0.48f))
        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Text(
        buildString {
          append("$label  SAFE ${board.safeRevealed}/${board.safeTotal}")
          if (showScore) append(" · ${board.score} PTS")
        },
        style = ScoreboardDisplayStyle.copy(fontSize = 13.sp),
        color = accent,
      )
      Text(
        when {
          board.exploded -> "DETONATED!"
          board.stunTimer > 0f -> String.format(Locale.US, "STUNNED %.1fs", board.stunTimer)
          else -> "FLAGS ${board.flagsPlaced}/${board.mineCount} · WON ${board.roundsWon}/$targetRounds"
        },
        style = MonoTabularStyle.copy(fontSize = 10.sp),
        color = if (board.stunTimer > 0f || board.exploded) Color(0xFFFCA5A5) else Color(0xFFCBD5E1),
      )
    }

    if (showFlagButton) {
      Row(
        modifier =
          Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (flagMode) flagGold else accent.copy(alpha = 0.25f))
            .border(1.5.dp, if (flagMode) Color.White else accent, RoundedCornerShape(10.dp))
            .clickable(onClick = onToggleFlagMode)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("${testTagPrefix}_mode_btn"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          if (flagMode) Icons.Filled.Flag else Icons.Filled.GpsFixed,
          contentDescription = if (flagMode) "Flag Mode Active" else "Dig Mode Active",
          tint = if (flagMode) Color.Black else Color.White,
          modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
          if (flagMode) "FLAG" else "DIG",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = if (flagMode) Color.Black else Color.White,
        )
      }
    }
  }
}

@Composable
private fun MineGridCanvas(
  board: MineBoardSnapshot,
  palette: MinesweeperPaletteId,
  accent: Color,
  interactive: Boolean,
  testTag: String,
  onCellTap: (Int) -> Unit,
  onCellLongPress: (Int) -> Unit,
) {
  val textMeasurer = rememberTextMeasurer()
  val aspect = board.cols.toFloat() / board.rows.toFloat()

  Box(
    modifier =
      Modifier
        .aspectRatio(aspect)
        .clip(RoundedCornerShape(12.dp))
        .border(2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
        .testTag(testTag),
  ) {
    Canvas(
      modifier =
        Modifier
          .fillMaxSize()
          .then(
            if (interactive) {
              Modifier.pointerInput(board.cols, board.rows) {
                detectTapGestures(
                  onTap = { pos ->
                    val c = ((pos.x / size.width) * board.cols).toInt().coerceIn(0, board.cols - 1)
                    val r = ((pos.y / size.height) * board.rows).toInt().coerceIn(0, board.rows - 1)
                    onCellTap(r * board.cols + c)
                  },
                  onLongPress = { pos ->
                    val c = ((pos.x / size.width) * board.cols).toInt().coerceIn(0, board.cols - 1)
                    val r = ((pos.y / size.height) * board.rows).toInt().coerceIn(0, board.rows - 1)
                    onCellLongPress(r * board.cols + c)
                  },
                )
              }
            } else {
              Modifier
            },
          ),
    ) {
      val cellW = size.width / board.cols
      val cellH = size.height / board.rows
      val pad = (cellW * 0.06f).coerceIn(1f, 3f)

      for (cell in board.cells) {
        val c = cell.index % board.cols
        val r = cell.index / board.cols
        val left = c * cellW + pad
        val top = r * cellH + pad
        val tileW = cellW - pad * 2f
        val tileH = cellH - pad * 2f

        val bgColor =
          when {
            cell.detonated -> palette.mineColor
            cell.isRevealed && cell.isMine -> palette.mineColor.copy(alpha = 0.55f)
            cell.isRevealed -> palette.revealedTile
            else -> palette.hiddenTile
          }

        drawRoundRect(
          color = bgColor,
          topLeft = Offset(left, top),
          size = Size(tileW, tileH),
          cornerRadius = CornerRadius(4f, 4f),
        )

        if (!cell.isRevealed) {
          // Subtle tactile top highlight bevel for unrevealed tiles
          drawLine(
            color = Color.White.copy(alpha = 0.24f),
            start = Offset(left + 2f, top + 1.5f),
            end = Offset(left + tileW - 2f, top + 1.5f),
            strokeWidth = 2f,
          )
          if (cell.isFlagged) {
            // Draw crisp flag banner
            val fx = left + tileW * 0.34f
            val fTop = top + tileH * 0.22f
            val fBot = top + tileH * 0.80f
            drawLine(Color.White, Offset(fx, fTop), Offset(fx, fBot), strokeWidth = 2.5f)
            val tri =
              Path().apply {
                moveTo(fx, fTop)
                lineTo(left + tileW * 0.78f, fTop + tileH * 0.16f)
                lineTo(fx, fTop + tileH * 0.34f)
                close()
              }
            drawPath(tri, color = palette.flagColor)
          }
        } else if (cell.isMine) {
          val cx = left + tileW * 0.5f
          val cy = top + tileH * 0.5f
          val mr = minOf(tileW, tileH) * 0.26f
          drawCircle(Color.Black, radius = mr, center = Offset(cx, cy))
          drawCircle(Color.White.copy(alpha = 0.7f), radius = mr * 0.3f, center = Offset(cx - mr * 0.3f, cy - mr * 0.3f))
          drawLine(Color.Black, Offset(cx - mr * 1.4f, cy), Offset(cx + mr * 1.4f, cy), strokeWidth = 2.2f)
          drawLine(Color.Black, Offset(cx, cy - mr * 1.4f), Offset(cx, cy + mr * 1.4f), strokeWidth = 2.2f)
        } else if (cell.adjacentMines > 0) {
          val numColor =
            when (cell.adjacentMines) {
              1 -> Color(0xFF60A5FA)
              2 -> Color(0xFF34D399)
              3 -> Color(0xFFF87171)
              4 -> Color(0xFFA78BFA)
              5 -> Color(0xFFFBBF24)
              6 -> Color(0xFF22D3EE)
              7 -> Color(0xFFF472B6)
              else -> Color.White
            }
          val fontSizeSp = (minOf(tileW, tileH) * 0.42f).coerceIn(10f, 18f).sp
          val measured =
            textMeasurer.measure(
              cell.adjacentMines.toString(),
              style = TextStyle(fontSize = fontSizeSp, fontWeight = FontWeight.ExtraBold, color = numColor),
            )
          drawText(
            measured,
            topLeft =
              Offset(
                left + (tileW - measured.size.width) * 0.5f,
                top + (tileH - measured.size.height) * 0.5f,
              ),
          )
        } else {
          drawRoundRect(
            color = Color.White.copy(alpha = 0.05f),
            topLeft = Offset(left, top),
            size = Size(tileW, tileH),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 1f),
          )
        }
      }

      // Stun overlay if hit a mine in non-sudden mode
      if (board.stunTimer > 0f) {
        drawRect(color = palette.mineColor.copy(alpha = 0.28f))
      }
    }
  }
}
