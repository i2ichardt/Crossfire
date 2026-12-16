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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.boardgames.ConnectFourSnapshot
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.GameMode
import com.example.ui.textures.drawGlossy3DToken
import com.example.ui.textures.drawStudio3DBevelFrame
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun ConnectFourLobbyScreen(
  settings: BoardGameSettings,
  stats: BoardGameStats,
  onUpdateSettings: (BoardGameSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  BoardGameLobbyChrome(
    title = "CONNECT FOUR",
    subtitle = "Drop colored discs — first to align 4 wins!",
    tagPrefix = "cf4",
    settings = settings,
    stats = stats,
    onUpdateSettings = onUpdateSettings,
    onLaunchMatch = onLaunchMatch,
    onBackToPicker = onBackToPicker,
    onOpenHowToPlay = onOpenHowToPlay,
  )
}

@Composable
fun ConnectFourArenaScreen(
  settings: BoardGameSettings,
  snapshot: ConnectFourSnapshot,
  onColumnTap: (Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val p2Label = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isCpuTurn = settings.gameMode == GameMode.ONE_PLAYER_CPU && snapshot.currentPlayer == 2
  val turnText =
    when {
      snapshot.winCells.isNotEmpty() -> "4 IN A ROW!"
      snapshot.roundDraw -> "DRAW ROUND!"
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
          title = "CONNECT FOUR",
          p1Label = "P1",
          p2Label = p2Label,
          p1Score = snapshot.p1Score,
          p2Score = snapshot.p2Score,
          turnText = turnText,
          turnColor = turnColor,
          roundText = "ROUND ${snapshot.roundNumber} · FIRST TO ${(settings.targetRounds + 1) / 2}",
          palette = palette,
          onPauseClick = onPauseClick,
        )

        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Column drop header arrows
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            for (col in 0 until snapshot.cols) {
              val canDrop =
                !isCpuTurn &&
                  snapshot.winCells.isEmpty() &&
                  !snapshot.roundDraw &&
                  snapshot.grid[col] == 0
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = canDrop) { onColumnTap(col) }
                    .testTag("cf4_col_$col"),
                contentAlignment = Alignment.Center,
              ) {
                if (canDrop) {
                  Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Drop disc in column ${col + 1}",
                    tint = turnColor,
                    modifier = Modifier.size(32.dp),
                  )
                }
              }
            }
          }

          // 7x6 Sculpted 3D Metallic Studio Board Rack
          AppStoreGlassCard(
            surfaceTop = palette.boardColor,
            surfaceBottom = palette.bgColor,
            accentBorder = palette.lineColor,
            cornerRadius = 22.dp,
            borderWidth = 2.dp,
            elevation = 16.dp,
            modifier =
              Modifier
                .fillMaxWidth()
                .aspectRatio(7f / 6f),
          ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
              val cellW = size.width / snapshot.cols
              val cellH = size.height / snapshot.rows
              val r = minOf(cellW, cellH) * 0.40f

              drawStudio3DBevelFrame(
                topLeft = Offset.Zero,
                rectSize = Size(size.width, size.height),
                cornerRadius = 18f,
                accentColor = palette.lineColor,
                frameDark = palette.bgColor,
                frameThickness = 4.5f,
              )
              drawRoundRect(
                brush =
                  Brush.verticalGradient(
                    listOf(palette.boardColor, palette.boardColor.copy(alpha = 0.85f), palette.bgColor.copy(alpha = 0.92f)),
                  ),
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
                cornerRadius = CornerRadius(18f, 18f),
              )
              // Studio top sheen across rack face
              drawRoundRect(
                brush =
                  Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    startY = 0f,
                    endY = size.height * 0.36f,
                  ),
                topLeft = Offset.Zero,
                size = Size(size.width, size.height * 0.36f),
                cornerRadius = CornerRadius(18f, 18f),
              )

              for (row in 0 until snapshot.rows) {
                for (col in 0 until snapshot.cols) {
                  val center = Offset(col * cellW + cellW * 0.5f, row * cellH + cellH * 0.5f)
                  val v = snapshot.grid[row * snapshot.cols + col]
                  val isWin = (row to col) in snapshot.winCells

                  // Recessed dark 3D slot cutout with beveled rim
                  drawCircle(
                    brush =
                      Brush.radialGradient(
                        listOf(Color.Black.copy(alpha = 0.78f), palette.bgColor.copy(alpha = 0.96f)),
                        center = Offset(center.x + r * 0.16f, center.y + r * 0.22f),
                        radius = r * 1.15f,
                      ),
                    radius = r * 1.03f,
                    center = center,
                  )
                  drawCircle(
                    brush =
                      Brush.linearGradient(
                        listOf(Color.Black.copy(alpha = 0.65f), Color.White.copy(alpha = 0.32f)),
                        start = Offset(center.x - r, center.y - r),
                        end = Offset(center.x + r, center.y + r),
                      ),
                    radius = r * 1.03f,
                    center = center,
                    style = Stroke(width = 2.4f),
                  )

                  if (v != 0) {
                    val discColor = if (v == 1) palette.p1Color else palette.p2Color
                    drawGlossy3DToken(
                      center = center,
                      radius = r * 0.94f,
                      baseColor = discColor,
                      rimColor = Color.White,
                      isHighlighted = isWin,
                      highlightGlow = Color(0xFFFACC15),
                    )
                    if ((row to col) == snapshot.lastMove && !isWin) {
                      drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = r * 0.22f,
                        center = center,
                      )
                    }
                  }
                }
              }
            }

            // Invisible touch columns spanning full board height for effortless tapping
            Row(modifier = Modifier.fillMaxSize()) {
              for (col in 0 until snapshot.cols) {
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .fillMaxSize()
                      .clickable(
                        enabled =
                          !isCpuTurn &&
                            snapshot.winCells.isEmpty() &&
                            !snapshot.roundDraw &&
                            snapshot.grid[col] == 0,
                      ) {
                        onColumnTap(col)
                      },
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(Modifier.size(10.dp).clip(CircleShape).background(turnColor))
          Spacer(Modifier.size(8.dp))
          Text(
            text =
              if (isCpuTurn) "CPU is picking a column..."
              else "Tap any column to drop your disc",
            style = MonoTabularStyle.copy(fontSize = 12.sp),
            color = Color(0xFFCBD5E1),
          )
        }
      }
    }
  }
}
