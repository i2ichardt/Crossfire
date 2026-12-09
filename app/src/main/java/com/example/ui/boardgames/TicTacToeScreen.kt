package com.example.ui.boardgames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boardgames.TicTacToeSnapshot
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.GameMode
import com.example.model.TicTacToeVariant
import com.example.ui.theme.MonoTabularStyle

@Composable
fun TicTacToeLobbyScreen(
  settings: BoardGameSettings,
  stats: BoardGameStats,
  onUpdateSettings: (BoardGameSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val palette = settings.paletteId
  BoardGameLobbyChrome(
    title = "TIC TAC TOE",
    subtitle = "Classic 3×3 or Bolt-3 Infinite (zero draws!)",
    tagPrefix = "ttt",
    settings = settings,
    stats = stats,
    onUpdateSettings = onUpdateSettings,
    onLaunchMatch = onLaunchMatch,
    onBackToPicker = onBackToPicker,
    onOpenHowToPlay = onOpenHowToPlay,
    extraOptionsContent = {
      OptionSectionCard(title = "GAME RULES", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TicTacToeVariant.entries.forEach { variant ->
              SelectablePill(
                label = variant.displayName.uppercase(),
                selected = settings.tttVariant == variant,
                accent = palette.lineColor,
                onClick = { onUpdateSettings(settings.copy(tttVariant = variant)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(
            text = settings.tttVariant.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8),
          )
        }
      }
    },
  )
}

@Composable
fun TicTacToeArenaScreen(
  settings: BoardGameSettings,
  snapshot: TicTacToeSnapshot,
  onCellTap: (Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val p2Label = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isCpuTurn = settings.gameMode == GameMode.ONE_PLAYER_CPU && snapshot.currentPlayer == 2
  val turnText =
    when {
      snapshot.winLine.isNotEmpty() -> "3 IN A ROW!"
      snapshot.roundDraw -> "CAT'S GAME!"
      snapshot.currentPlayer == 1 -> "X (P1) TURN"
      else -> "O ($p2Label) TURN"
    }
  val turnColor = if (snapshot.currentPlayer == 1) palette.p1Color else palette.p2Color

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .padding(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      BoardGameTopBar(
        title = if (settings.tttVariant == TicTacToeVariant.BOLT_THREE) "TIC TAC TOE · BOLT-3" else "TIC TAC TOE",
        p1Label = "X · P1",
        p2Label = "O · $p2Label",
        p1Score = snapshot.p1Score,
        p2Score = snapshot.p2Score,
        turnText = turnText,
        turnColor = turnColor,
        roundText = "ROUND ${snapshot.roundNumber} · FIRST TO ${(settings.targetRounds + 1) / 2}",
        palette = palette,
        onPauseClick = onPauseClick,
      )

      // 3x3 Grid
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.boardColor)
            .border(3.dp, palette.lineColor.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
            .padding(14.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          for (r in 0 until 3) {
            Row(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              for (c in 0 until 3) {
                val idx = r * 3 + c
                val v = snapshot.cells[idx]
                val isWinCell = idx in snapshot.winLine
                val isFading = idx == snapshot.p1FadingIndex || idx == snapshot.p2FadingIndex
                val cellBg =
                  when {
                    isWinCell -> turnColor.copy(alpha = 0.24f)
                    else -> palette.bgColor.copy(alpha = 0.78f)
                  }
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .fillMaxSize()
                      .clip(RoundedCornerShape(16.dp))
                      .background(cellBg)
                      .border(
                        width = if (isWinCell) 2.5.dp else 1.5.dp,
                        color = if (isWinCell) Color.White else palette.lineColor.copy(alpha = 0.32f),
                        shape = RoundedCornerShape(16.dp),
                      )
                      .clickable(
                        enabled =
                          !isCpuTurn &&
                            v == 0 &&
                            snapshot.winLine.isEmpty() &&
                            !snapshot.roundDraw,
                      ) {
                        onCellTap(idx)
                      }
                      .testTag("ttt_cell_$idx"),
                  contentAlignment = Alignment.Center,
                ) {
                  if (v != 0) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                      val alpha = if (isFading) 0.42f else 1f
                      val stroke = size.minDimension * 0.16f
                      if (v == 1) {
                        val col = palette.p1Color.copy(alpha = alpha)
                        drawLine(col, Offset(0f, 0f), Offset(size.width, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                        drawLine(col, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                      } else {
                        val col = palette.p2Color.copy(alpha = alpha)
                        drawCircle(
                          color = col,
                          radius = size.minDimension * 0.42f,
                          style = Stroke(width = stroke),
                        )
                      }
                    }
                    if (isFading) {
                      Text(
                        text = "FADING",
                        style = MonoTabularStyle.copy(fontSize = 9.sp),
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      Spacer(Modifier.height(4.dp))
      Text(
        text =
          if (settings.tttVariant == TicTacToeVariant.BOLT_THREE)
            "Bolt-3: Your 4th mark removes your dimmed oldest mark!"
          else "Align 3 marks horizontally, vertically, or diagonally",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color(0xFF94A3B8),
      )
    }
  }
}
