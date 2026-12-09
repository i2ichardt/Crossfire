package com.example.ui.dotlink

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dotlink.DotLinkBoardSnapshot
import com.example.dotlink.DotLinkEngine
import com.example.dotlink.DotLinkRaceSnapshot
import com.example.model.BoardPaletteId
import com.example.model.DotLinkSettings
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle

private val DOT_PALETTE =
  listOf(
    Color(0xFF38BDF8), // Cyan
    Color(0xFFFB7185), // Rose
    Color(0xFFFACC15), // Gold
    Color(0xFF34D399), // Mint
    Color(0xFFA78BFA), // Violet
  )

@Composable
fun DotLinkArenaScreen(
  settings: DotLinkSettings,
  snapshot: DotLinkRaceSnapshot,
  onStartChain: (Boolean, Int, Int) -> Unit,
  onExtendChain: (Boolean, Int, Int) -> Unit,
  onCommitChain: (Boolean) -> Unit,
  onCancelChain: (Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val p2Title = if (isTwoPlayer) "PLAYER 2" else "CPU (${settings.cpuDifficulty.displayName.uppercase()})"

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    // TOP HALF: P2 (rotated 180 in 2P) or CPU live board
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .let { if (isTwoPlayer) it.graphicsLayer { rotationZ = 180f } else it },
    ) {
      DotLinkBoardPane(
        label = p2Title,
        board = snapshot.p2Board,
        targetScore = snapshot.targetScore,
        accent = palette.p2Color,
        palette = palette,
        interactive = isTwoPlayer,
        testTagPrefix = "link_p2",
        onStartChain = { r, c -> onStartChain(false, r, c) },
        onExtendChain = { r, c -> onExtendChain(false, r, c) },
        onCommitChain = { onCommitChain(false) },
        onCancelChain = { onCancelChain(false) },
      )
    }

    // CENTER HUD BAR
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.78f))
          .border(1.dp, palette.lineColor.copy(alpha = 0.6f))
          .padding(horizontal = 14.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "P1 ${snapshot.p1Board.score}/${snapshot.targetScore}",
        style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        color = palette.p1Color,
      )
      IconButton(
        onClick = onPauseClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("link_pause_btn"),
      ) {
        Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
      }
      Text(
        text = "${if (isTwoPlayer) "P2" else "CPU"} ${snapshot.p2Board.score}/${snapshot.targetScore}",
        style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        color = palette.p2Color,
      )
    }

    // BOTTOM HALF: Player 1
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      DotLinkBoardPane(
        label = "PLAYER 1",
        board = snapshot.p1Board,
        targetScore = snapshot.targetScore,
        accent = palette.p1Color,
        palette = palette,
        interactive = true,
        testTagPrefix = "link_p1",
        onStartChain = { r, c -> onStartChain(true, r, c) },
        onExtendChain = { r, c -> onExtendChain(true, r, c) },
        onCommitChain = { onCommitChain(true) },
        onCancelChain = { onCancelChain(true) },
      )
    }
  }
}

@Composable
private fun DotLinkBoardPane(
  label: String,
  board: DotLinkBoardSnapshot,
  targetScore: Int,
  accent: Color,
  palette: BoardPaletteId,
  interactive: Boolean,
  testTagPrefix: String,
  onStartChain: (Int, Int) -> Unit,
  onExtendChain: (Int, Int) -> Unit,
  onCommitChain: () -> Unit,
  onCancelChain: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
        color = accent,
      )
      if (board.lastBurstBanner.isNotEmpty()) {
        Text(
          text = board.lastBurstBanner,
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color(0xFFFACC15),
        )
      } else if (board.isLoopClosed) {
        Text(
          text = "SQUARE BOMB READY!",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color(0xFFFACC15),
        )
      } else {
        Text(
          text = "${board.score}/$targetScore PTS",
          style = MonoTabularStyle.copy(fontSize = 11.sp),
          color = Color(0xFFCBD5E1),
        )
      }
    }

    BoxWithConstraints(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      val boardDim = minOf(maxWidth, maxHeight)
      Box(
        modifier =
          Modifier
            .size(boardDim)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.boardColor)
            .border(
              width = if (board.isLoopClosed) 3.dp else 1.5.dp,
              color = if (board.isLoopClosed) Color(0xFFFACC15) else accent.copy(alpha = 0.55f),
              shape = RoundedCornerShape(16.dp),
            )
            .padding(10.dp)
            .testTag("${testTagPrefix}_grid")
            .pointerInput(interactive) {
              if (!interactive) return@pointerInput
              detectDragGestures(
                onDragStart = { pos ->
                  val cellW = size.width.toFloat() / DotLinkEngine.SIZE
                  val cellH = size.height.toFloat() / DotLinkEngine.SIZE
                  val col = (pos.x / cellW).toInt().coerceIn(0, DotLinkEngine.SIZE - 1)
                  val row = (pos.y / cellH).toInt().coerceIn(0, DotLinkEngine.SIZE - 1)
                  onStartChain(row, col)
                },
                onDrag = { change, _ ->
                  change.consume()
                  val cellW = size.width.toFloat() / DotLinkEngine.SIZE
                  val cellH = size.height.toFloat() / DotLinkEngine.SIZE
                  val col = (change.position.x / cellW).toInt().coerceIn(0, DotLinkEngine.SIZE - 1)
                  val row = (change.position.y / cellH).toInt().coerceIn(0, DotLinkEngine.SIZE - 1)
                  onExtendChain(row, col)
                },
                onDragEnd = { onCommitChain() },
                onDragCancel = { onCancelChain() },
              )
            },
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val n = DotLinkEngine.SIZE
          val cellW = size.width / n
          val cellH = size.height / n
          val dotRadius = minOf(cellW, cellH) * 0.30f

          // Draw active link line
          val chain = board.activeChain
          val activeColIdx = board.activeColor
          if (chain.size >= 2 && activeColIdx != null) {
            val lineCol = DOT_PALETTE[activeColIdx % DOT_PALETTE.size]
            for (i in 0 until chain.size - 1) {
              val a = chain[i]
              val b = chain[i + 1]
              val pA = Offset((a % n) * cellW + cellW * 0.5f, (a / n) * cellH + cellH * 0.5f)
              val pB = Offset((b % n) * cellW + cellW * 0.5f, (b / n) * cellH + cellH * 0.5f)
              drawLine(lineCol.copy(alpha = 0.85f), pA, pB, strokeWidth = dotRadius * 0.65f, cap = StrokeCap.Round)
            }
            if (board.isLoopClosed) {
              val first = chain.first()
              val last = chain.last()
              val pF = Offset((first % n) * cellW + cellW * 0.5f, (first / n) * cellH + cellH * 0.5f)
              val pL = Offset((last % n) * cellW + cellW * 0.5f, (last / n) * cellH + cellH * 0.5f)
              drawLine(Color.White.copy(alpha = 0.8f), pL, pF, strokeWidth = dotRadius * 0.45f, cap = StrokeCap.Round)
            }
          }

          // Draw 6x6 dots
          val activeSet = chain.toSet()
          for (r in 0 until n) {
            for (c in 0 until n) {
              val idx = r * n + c
              val colIdx = board.grid[idx]
              if (colIdx < 0) continue
              val dotCol = DOT_PALETTE[colIdx % DOT_PALETTE.size]
              val center = Offset(c * cellW + cellW * 0.5f, r * cellH + cellH * 0.5f)
              val inChain = idx in activeSet
              val highlightAll = board.isLoopClosed && activeColIdx == colIdx

              if (inChain || highlightAll) {
                drawCircle(
                  color = Color.White.copy(alpha = 0.85f),
                  radius = dotRadius * 1.32f,
                  center = center,
                  style = Stroke(width = 3f),
                )
              }
              drawCircle(
                color = dotCol,
                radius = if (inChain) dotRadius * 1.12f else dotRadius,
                center = center,
              )
              drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = dotRadius * 0.35f,
                center = Offset(center.x - dotRadius * 0.25f, center.y - dotRadius * 0.25f),
              )
            }
          }
        }
      }
    }
  }
}
