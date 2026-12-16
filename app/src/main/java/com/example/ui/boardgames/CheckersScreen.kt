package com.example.ui.boardgames

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.boardgames.CheckersEngine
import com.example.boardgames.CheckersSnapshot
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.GameMode
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawGlossy3DToken
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun CheckersLobbyScreen(
  settings: BoardGameSettings,
  stats: BoardGameStats,
  onUpdateSettings: (BoardGameSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  BoardGameLobbyChrome(
    title = "CHECKERS",
    subtitle = "Mandatory jumps, double-captures & crowned Kings",
    tagPrefix = "chk",
    settings = settings,
    stats = stats,
    onUpdateSettings = onUpdateSettings,
    onLaunchMatch = onLaunchMatch,
    onBackToPicker = onBackToPicker,
    onOpenHowToPlay = onOpenHowToPlay,
  )
}

@Composable
fun CheckersArenaScreen(
  settings: BoardGameSettings,
  snapshot: CheckersSnapshot,
  onCellTap: (Int, Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val p2Label = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isCpuTurn = settings.gameMode == GameMode.ONE_PLAYER_CPU && snapshot.currentPlayer == 2
  val turnText =
    when {
      snapshot.roundWinner == 1 -> "P1 CLEARED!"
      snapshot.roundWinner == 2 -> "$p2Label CLEARED!"
      snapshot.mustContinueFrom != null -> "MULTI-JUMP!"
      snapshot.mandatoryCaptureActive -> "JUMP REQUIRED"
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
          title = "CHECKERS",
          p1Label = "P1 (${snapshot.p1Captures}★)",
          p2Label = "$p2Label (${snapshot.p2Captures}★)",
          p1Score = snapshot.p1Score,
          p2Score = snapshot.p2Score,
          turnText = turnText,
          turnColor = turnColor,
          roundText = "ROUND ${snapshot.roundNumber} · FIRST TO ${(settings.targetRounds + 1) / 2}",
          palette = palette,
          onPauseClick = onPauseClick,
        )

        // 8x8 Elevated Luxury PBR Hardwood & Gold-Bezel Checkerboard
        val pbr = rememberPbrMaterials()
        AppStoreGlassCard(
          surfaceTop = palette.boardColor,
          surfaceBottom = palette.bgColor,
          accentBorder = Color(0xFFFACC15),
          cornerRadius = 20.dp,
          borderWidth = 2.2.dp,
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
                .padding(6.dp)
                .clip(RoundedCornerShape(14.dp)),
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawPbrTiledSurface(
                materials = pbr,
                kind = PbrMaterialKind.WOOD,
                tintColor = palette.boardColor,
                tintAlpha = 0.40f,
                cornerRadius = 14.dp.toPx(),
                keyLightStrength = 0.28f,
                aoVignetteStrength = 0.26f,
              )
              val cell = size.width / 8f
              for (r in 0 until 8) {
                for (c in 0 until 8) {
                  val isDark = (r + c) % 2 == 1
                  val baseColor = if (isDark) palette.boardColor else palette.cellAltColor
                  drawRect(
                    color = baseColor.copy(alpha = if (isDark) 0.34f else 0.72f),
                    topLeft = Offset(c * cell, r * cell),
                    size = Size(cell, cell),
                  )
                  if ((r to c) == snapshot.lastMoveFrom || (r to c) == snapshot.lastMoveTo) {
                    drawRect(
                      color = palette.lineColor.copy(alpha = 0.20f),
                      topLeft = Offset(c * cell, r * cell),
                      size = Size(cell, cell),
                    )
                  }
                  val isSelected = (r to c) == snapshot.selectedCell
                  if (isSelected) {
                    drawRect(
                      color = Color(0xFFFACC15).copy(alpha = 0.28f),
                      topLeft = Offset(c * cell, r * cell),
                      size = Size(cell, cell),
                    )
                  }

                  val center = Offset(c * cell + cell * 0.5f, r * cell + cell * 0.5f)
                  if ((r to c) in snapshot.validTargets) {
                    drawCircle(
                      brush =
                        Brush.radialGradient(
                          listOf(Color(0xFF4ADE80).copy(alpha = 0.45f), Color.Transparent),
                          center = center,
                          radius = cell * 0.44f,
                        ),
                      radius = cell * 0.44f,
                      center = center,
                    )
                    drawCircle(
                      color = Color(0xFF4ADE80).copy(alpha = 0.90f),
                      radius = cell * 0.16f,
                      center = center,
                    )
                    drawCircle(
                      color = Color(0xFF86EFAC),
                      radius = cell * 0.34f,
                      center = center,
                      style = Stroke(width = 3f),
                    )
                  }

                  val piece = snapshot.board[r * 8 + c]
                  if (piece != CheckersEngine.EMPTY) {
                    val owner = CheckersEngine.ownerOf(piece)
                    val pColor = if (owner == 1) palette.p1Color else palette.p2Color
                    val rad = cell * 0.38f
                    drawGlossy3DToken(
                      center = center,
                      radius = rad,
                      baseColor = pColor,
                      rimColor = Color.White,
                      isHighlighted = isSelected,
                      highlightGlow = Color(0xFFFACC15),
                    )

                    if (CheckersEngine.isKing(piece)) {
                      val cw = rad * 0.92f
                      val ch = rad * 0.68f
                      val crownShadow =
                        Path().apply {
                          val sy = 2.2f
                          moveTo(center.x - cw * 0.5f, center.y + ch * 0.35f + sy)
                          lineTo(center.x - cw * 0.55f, center.y - ch * 0.25f + sy)
                          lineTo(center.x - cw * 0.2f, center.y + ch * 0.05f + sy)
                          lineTo(center.x, center.y - ch * 0.42f + sy)
                          lineTo(center.x + cw * 0.2f, center.y + ch * 0.05f + sy)
                          lineTo(center.x + cw * 0.55f, center.y - ch * 0.25f + sy)
                          lineTo(center.x + cw * 0.5f, center.y + ch * 0.35f + sy)
                          close()
                        }
                      drawPath(crownShadow, color = Color.Black.copy(alpha = 0.55f))

                      val crown =
                        Path().apply {
                          moveTo(center.x - cw * 0.5f, center.y + ch * 0.35f)
                          lineTo(center.x - cw * 0.55f, center.y - ch * 0.25f)
                          lineTo(center.x - cw * 0.2f, center.y + ch * 0.05f)
                          lineTo(center.x, center.y - ch * 0.42f)
                          lineTo(center.x + cw * 0.2f, center.y + ch * 0.05f)
                          lineTo(center.x + cw * 0.55f, center.y - ch * 0.25f)
                          lineTo(center.x + cw * 0.5f, center.y + ch * 0.35f)
                          close()
                        }
                      drawPath(
                        crown,
                        brush =
                          Brush.verticalGradient(
                            listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFD97706)),
                            startY = center.y - ch * 0.42f,
                            endY = center.y + ch * 0.35f,
                          ),
                      )
                      drawPath(crown, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.4f))
                      drawCircle(Color.White, radius = rad * 0.08f, center = Offset(center.x, center.y - ch * 0.42f))
                    }
                  }
                }
              }
            }

            Column(modifier = Modifier.fillMaxSize()) {
              for (r in 0 until 8) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                  for (c in 0 until 8) {
                    Box(
                      modifier =
                        Modifier
                          .weight(1f)
                          .fillMaxSize()
                          .clickable(enabled = !isCpuTurn && snapshot.roundWinner == null) {
                            onCellTap(r, c)
                          }
                          .testTag("chk_${r}_${c}"),
                    )
                  }
                }
              }
            }
          }
        }

        Text(
          text =
            when {
              isCpuTurn -> "CPU is calculating its move..."
              snapshot.mandatoryCaptureActive -> "Capture is mandatory — tap highlighted green target"
              else -> "Tap a piece, then tap a glowing diagonal square"
            },
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
          color = if (snapshot.mandatoryCaptureActive) Color(0xFF4ADE80) else Color(0xFFCBD5E1),
        )
      }
    }
  }
}
