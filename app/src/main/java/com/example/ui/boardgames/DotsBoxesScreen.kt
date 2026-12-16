package com.example.ui.boardgames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.boardgames.DotsBoxesSnapshot
import com.example.boardgames.DotsMove
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.DotsGridSize
import com.example.model.GameMode
import com.example.ui.textures.drawPbrSphere
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.abs

@Composable
fun DotsBoxesLobbyScreen(
  settings: BoardGameSettings,
  stats: BoardGameStats,
  onUpdateSettings: (BoardGameSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val palette = settings.paletteId
  BoardGameLobbyChrome(
    title = "DOTS & BOXES",
    subtitle = "Connect dots to close boxes & keep your turn!",
    tagPrefix = "dab",
    settings = settings,
    stats = stats,
    onUpdateSettings = onUpdateSettings,
    onLaunchMatch = onLaunchMatch,
    onBackToPicker = onBackToPicker,
    onOpenHowToPlay = onOpenHowToPlay,
    extraOptionsContent = {
      OptionSectionCard(title = "GRID SIZE", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DotsGridSize.entries.forEach { sz ->
            SelectablePill(
              label = sz.displayName.uppercase(),
              selected = settings.dotsGridSize == sz,
              accent = palette.lineColor,
              onClick = { onUpdateSettings(settings.copy(dotsGridSize = sz)) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    },
  )
}

@Composable
fun DotsBoxesArenaScreen(
  settings: BoardGameSettings,
  snapshot: DotsBoxesSnapshot,
  onEdgeTap: (DotsMove) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val p2Label = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isCpuTurn = settings.gameMode == GameMode.ONE_PLAYER_CPU && snapshot.currentPlayer == 2
  val turnText =
    when {
      snapshot.roundWinner == 1 -> "P1 ROUND!"
      snapshot.roundWinner == 2 -> "$p2Label ROUND!"
      snapshot.roundWinner == 0 -> "TIE ROUND!"
      snapshot.currentPlayer == 1 -> "P1 TURN"
      else -> "$p2Label TURN"
    }
  val turnColor = if (snapshot.currentPlayer == 1) palette.p1Color else palette.p2Color

  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_lounge_velvet_1797419595742,
      topTint = palette.bgColor,
      bottomTint = palette.bgColor,
      accentGlow = palette.p1Color,
      secondaryGlow = palette.p2Color,
      imageAlpha = 0.42f,
    )

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .widthIn(max = 580.dp)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        BoardGameTopBar(
          title = "DOTS & BOXES",
          p1Label = "P1 (${snapshot.p1Boxes}□)",
          p2Label = "$p2Label (${snapshot.p2Boxes}□)",
          p1Score = snapshot.p1Rounds,
          p2Score = snapshot.p2Rounds,
          turnText = turnText,
          turnColor = turnColor,
          roundText = "ROUND ${snapshot.roundNumber} · ${snapshot.gridBoxes}×${snapshot.gridBoxes} BOXES",
          palette = palette,
          onPauseClick = onPauseClick,
        )

        AppStoreGlassCard(
          surfaceTop = palette.boardColor,
          surfaceBottom = palette.bgColor,
          accentBorder = palette.lineColor,
          cornerRadius = 24.dp,
          borderWidth = 2.dp,
          elevation = 16.dp,
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(1f),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("dab_board_canvas")
                .pointerInput(snapshot.gridBoxes, isCpuTurn, snapshot.roundWinner) {
                  detectTapGestures { offset ->
                    if (isCpuTurn || snapshot.roundWinner != null) return@detectTapGestures
                    val n = snapshot.gridBoxes
                    val stepX = size.width.toFloat() / n
                    val stepY = size.height.toFloat() / n
                    val colF = offset.x / stepX
                    val rowF = offset.y / stepY
                    val nearestHRow = (rowF + 0.5f).toInt().coerceIn(0, n)
                    val nearestHCol = colF.toInt().coerceIn(0, n - 1)
                    val distH = abs(offset.y - nearestHRow * stepY)

                    val nearestVRow = rowF.toInt().coerceIn(0, n - 1)
                    val nearestVCol = (colF + 0.5f).toInt().coerceIn(0, n)
                    val distV = abs(offset.x - nearestVCol * stepX)

                    val threshold = minOf(stepX, stepY) * 0.42f
                    if (distH <= distV && distH <= threshold) {
                      onEdgeTap(DotsMove.Horizontal(nearestHRow, nearestHCol))
                    } else if (distV < distH && distV <= threshold) {
                      onEdgeTap(DotsMove.Vertical(nearestVRow, nearestVCol))
                    }
                  }
                },
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val n = snapshot.gridBoxes
              val stepX = size.width / n
              val stepY = size.height / n
              val lineStroke = (stepX * 0.11f).coerceIn(8f, 16f)

              // 1. Glowing 3D Glass-Filled Claimed Boxes
              for (r in 0 until n) {
                for (c in 0 until n) {
                  val owner = snapshot.boxes[r * n + c]
                  if (owner != 0) {
                    val fill = if (owner == 1) palette.p1Color else palette.p2Color
                    val pad = lineStroke * 0.48f
                    val boxTopLeft = Offset(c * stepX + pad, r * stepY + pad)
                    val boxSize = Size((stepX - pad * 2f).coerceAtLeast(4f), (stepY - pad * 2f).coerceAtLeast(4f))
                    drawRoundRect(
                      brush =
                        Brush.verticalGradient(
                          listOf(fill.copy(alpha = 0.48f), fill.copy(alpha = 0.22f)),
                          startY = boxTopLeft.y,
                          endY = boxTopLeft.y + boxSize.height,
                        ),
                      topLeft = boxTopLeft,
                      size = boxSize,
                      cornerRadius = CornerRadius(10f, 10f),
                    )
                    // Glossy top glass reflection inside claimed box
                    drawRoundRect(
                      brush =
                        Brush.verticalGradient(
                          listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                          startY = boxTopLeft.y,
                          endY = boxTopLeft.y + boxSize.height * 0.45f,
                        ),
                      topLeft = boxTopLeft,
                      size = Size(boxSize.width, boxSize.height * 0.45f),
                      cornerRadius = CornerRadius(10f, 10f),
                    )
                    drawRoundRect(
                      color = fill.copy(alpha = 0.65f),
                      topLeft = boxTopLeft,
                      size = boxSize,
                      cornerRadius = CornerRadius(10f, 10f),
                      style = Stroke(width = 1.6f),
                    )
                  }
                }
              }

              // 2. Horizontal neon 3D edges
              for (r in 0..n) {
                for (c in 0 until n) {
                  val owner = snapshot.hEdges[r * n + c]
                  val start = Offset(c * stepX, r * stepY)
                  val end = Offset((c + 1) * stepX, r * stepY)
                  if (owner == 0) {
                    drawLine(Color.White.copy(alpha = 0.14f), start, end, strokeWidth = 3f, cap = StrokeCap.Round)
                  } else {
                    val col = if (owner == 1) palette.p1Color else palette.p2Color
                    val isLast = snapshot.lastMove == DotsMove.Horizontal(r, c)
                    val w = if (isLast) lineStroke * 1.25f else lineStroke
                    drawLine(col.copy(alpha = 0.34f), start, end, strokeWidth = w * 1.9f, cap = StrokeCap.Round)
                    drawLine(col, start, end, strokeWidth = w, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.68f), start, end, strokeWidth = w * 0.28f, cap = StrokeCap.Round)
                  }
                }
              }

              // 3. Vertical neon 3D edges
              for (r in 0 until n) {
                for (c in 0..n) {
                  val owner = snapshot.vEdges[r * (n + 1) + c]
                  val start = Offset(c * stepX, r * stepY)
                  val end = Offset(c * stepX, (r + 1) * stepY)
                  if (owner == 0) {
                    drawLine(Color.White.copy(alpha = 0.14f), start, end, strokeWidth = 3f, cap = StrokeCap.Round)
                  } else {
                    val col = if (owner == 1) palette.p1Color else palette.p2Color
                    val isLast = snapshot.lastMove == DotsMove.Vertical(r, c)
                    val w = if (isLast) lineStroke * 1.25f else lineStroke
                    drawLine(col.copy(alpha = 0.34f), start, end, strokeWidth = w * 1.9f, cap = StrokeCap.Round)
                    drawLine(col, start, end, strokeWidth = w, cap = StrokeCap.Round)
                    drawLine(Color.White.copy(alpha = 0.68f), start, end, strokeWidth = w * 0.28f, cap = StrokeCap.Round)
                  }
                }
              }

              // 4. 3D PBR Brushed-Chrome Metallic Corner Pegs
              val dotRadius = (stepX * 0.105f).coerceIn(7.5f, 15f)
              for (r in 0..n) {
                for (c in 0..n) {
                  val pt = Offset(c * stepX, r * stepY)
                  drawPbrSphere(
                    center = pt,
                    radius = dotRadius,
                    baseColor = Color(0xFFE2E8F0),
                    metallic = true,
                    rimColor = Color.White,
                  )
                }
              }
            }
          }
        }

        Text(
          text =
            if (isCpuTurn) "CPU is connecting dots..."
            else "Tap between any two dots to draw a line — closing a box grants a bonus turn!",
          style = MonoTabularStyle.copy(fontSize = 11.sp),
          color = Color(0xFFCBD5E1),
        )
      }
    }
  }
}
