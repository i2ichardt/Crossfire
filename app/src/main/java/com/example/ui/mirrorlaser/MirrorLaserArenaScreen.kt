package com.example.ui.mirrorlaser

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mirrorlaser.BeamDir
import com.example.mirrorlaser.MirrorBoardSnapshot
import com.example.mirrorlaser.MirrorLaserSnapshot
import com.example.mirrorlaser.OpticalCellKind
import com.example.model.GameMode
import com.example.model.MirrorLaserPaletteId
import com.example.model.MirrorLaserSettings
import com.example.model.MirrorLaserVariant
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale

@Composable
fun MirrorLaserArenaScreen(
  settings: MirrorLaserSettings,
  snapshot: MirrorLaserSnapshot,
  onTapCell: (isP1: Boolean, cellIndex: Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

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
      // TOP PLAYER (P2 or CPU)
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        MirrorHudRow(
          label = oppLabel,
          board = snapshot.p2Board,
          variant = snapshot.variant,
          targetRounds = snapshot.targetRounds,
          beamColor = pal.p2Beam,
          gold = pal.goalGold,
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          OpticalGridBoard(
            board = snapshot.p2Board,
            palette = pal,
            beamColor = pal.p2Beam,
            interactive = isTwoPlayer,
            testTag = "mirror_p2_grid",
            onTapCell = { idx -> onTapCell(false, idx) },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }

      // CENTER DIVIDER BAR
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
        val midRight =
          if (snapshot.variant == MirrorLaserVariant.OPTIC_SPRINT) {
            "ROUND ${snapshot.roundNumber}/${snapshot.targetRounds}"
          } else {
            String.format(Locale.US, "%02ds", snapshot.timeLeftSec.toInt().coerceAtLeast(0))
          }
        Text(midRight, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = pal.goalGold)
        Text(
          snapshot.statusBanner,
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = Color(0xFFE2E8F0),
          maxLines = 1,
          modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
        )
        IconButton(
          onClick = onPauseClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("mirror_pause_btn"),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
        }
      }

      // BOTTOM PLAYER (P1)
      Column(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          OpticalGridBoard(
            board = snapshot.p1Board,
            palette = pal,
            beamColor = pal.p1Beam,
            interactive = true,
            testTag = "mirror_p1_grid",
            onTapCell = { idx -> onTapCell(true, idx) },
            modifier = Modifier.fillMaxSize(),
          )
        }
        MirrorHudRow(
          label = "P1",
          board = snapshot.p1Board,
          variant = snapshot.variant,
          targetRounds = snapshot.targetRounds,
          beamColor = pal.p1Beam,
          gold = pal.goalGold,
        )
      }
    }
  }
}

@Composable
private fun MirrorHudRow(
  label: String,
  board: MirrorBoardSnapshot,
  variant: MirrorLaserVariant,
  targetRounds: Int,
  beamColor: Color,
  gold: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = beamColor)
    val statText =
      if (variant == MirrorLaserVariant.OPTIC_SPRINT) {
        "WINS ${board.roundsWon}/$targetRounds · TAPS ${board.moves}"
      } else {
        "SCORE ${board.score} · TAPS ${board.moves}"
      }
    Text(
      statText,
      style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
      color = gold,
    )
  }
}

@Composable
private fun OpticalGridBoard(
  board: MirrorBoardSnapshot,
  palette: MirrorLaserPaletteId,
  beamColor: Color,
  interactive: Boolean,
  testTag: String,
  onTapCell: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val latestTap by rememberUpdatedState(onTapCell)
  val pbr = rememberPbrMaterials()

  BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
    val side = minOf(maxWidth, maxHeight)
    Canvas(
      modifier =
        Modifier
          .size(side)
          .aspectRatio(1f)
          .clip(RoundedCornerShape(14.dp))
          .background(palette.bgTop)
          .border(
            width = if (board.solvedFlashTimer > 0f) 3.dp else 1.8.dp,
            color = if (board.solvedFlashTimer > 0f) palette.goalGold else beamColor.copy(alpha = 0.65f),
            shape = RoundedCornerShape(14.dp),
          )
          .testTag(testTag)
          .pointerInput(board.dim, interactive) {
            if (!interactive) return@pointerInput
            detectTapGestures { pos ->
              val col = ((pos.x / size.width) * board.dim).toInt().coerceIn(0, board.dim - 1)
              val row = ((pos.y / size.height) * board.dim).toInt().coerceIn(0, board.dim - 1)
              latestTap(row * board.dim + col)
            }
          },
    ) {
      val dim = board.dim
      val cellSize = size.width / dim
      val pad = cellSize * 0.08f

      // Brushed metal optical bench backdrop
      drawPbrTiledSurface(
        materials = pbr,
        kind = PbrMaterialKind.METAL,
        tintColor = palette.bgTop,
        tintAlpha = 0.56f,
        cornerRadius = 14.dp.toPx(),
        keyLightStrength = 0.18f,
        aoVignetteStrength = 0.36f,
      )

      // 1. Draw PBR beveled tiles
      for (r in 0 until dim) {
        for (c in 0 until dim) {
          val idx = r * dim + c
          val kind = board.cells.getOrElse(idx) { OpticalCellKind.EMPTY }
          val x0 = c * cellSize + pad
          val y0 = r * cellSize + pad
          val tileS = cellSize - pad * 2f
          val cx = c * cellSize + cellSize * 0.5f
          val cy = r * cellSize + cellSize * 0.5f

          drawPbrBeveledBlock(
            materials = pbr,
            kind = PbrMaterialKind.METAL,
            topLeft = Offset(x0, y0),
            rectSize = Size(tileS, tileS),
            tintColor = palette.cellTile,
            tintAlpha = 0.64f,
            cornerRadius = cellSize * 0.14f,
            bevelHighlight = Color.White.copy(alpha = 0.16f),
            shadowAlpha = 0.24f,
          )

          when (kind) {
            OpticalCellKind.WALL -> {
              drawPbrBeveledBlock(
                materials = pbr,
                kind = PbrMaterialKind.STONE,
                topLeft = Offset(x0 + 2f, y0 + 2f),
                rectSize = Size(tileS - 4f, tileS - 4f),
                tintColor = palette.wallColor,
                tintAlpha = 0.58f,
                cornerRadius = cellSize * 0.12f,
              )
              drawLine(Color.Black.copy(alpha = 0.35f), Offset(x0 + tileS * 0.25f, y0 + tileS * 0.25f), Offset(x0 + tileS * 0.75f, y0 + tileS * 0.75f), 2.5f)
              drawLine(Color.Black.copy(alpha = 0.35f), Offset(x0 + tileS * 0.75f, y0 + tileS * 0.25f), Offset(x0 + tileS * 0.25f, y0 + tileS * 0.75f), 2.5f)
            }

            OpticalCellKind.EMITTER -> {
              val rad = tileS * 0.34f
              drawCircle(beamColor.copy(alpha = 0.28f), rad * 1.28f, Offset(cx, cy))
              drawPbrSphere(center = Offset(cx, cy), radius = rad, baseColor = beamColor, metallic = true, rimColor = Color.White)
              // Barrel pointing along emitterDir
              val nx = cx + board.emitterDir.dc * rad * 1.15f
              val ny = cy + board.emitterDir.dr * rad * 1.15f
              drawLine(Color.White, Offset(cx, cy), Offset(nx, ny), strokeWidth = 5f, cap = StrokeCap.Round)
            }

            OpticalCellKind.GOAL -> {
              val gr = tileS * 0.36f
              drawCircle(
                color = palette.goalGold.copy(alpha = if (board.hitsGoal) 0.55f else 0.22f),
                radius = gr * 1.35f,
                center = Offset(cx, cy),
              )
              val diamond =
                Path().apply {
                  moveTo(cx, cy - gr)
                  lineTo(cx + gr, cy)
                  lineTo(cx, cy + gr)
                  lineTo(cx - gr, cy)
                  close()
                }
              drawPath(diamond, color = palette.goalGold)
              drawPath(diamond, color = Color.White, style = Stroke(2.2f, join = StrokeJoin.Round))
            }

            OpticalCellKind.MIRROR_SLASH -> {
              drawCircle(beamColor.copy(alpha = 0.12f), tileS * 0.36f, Offset(cx, cy))
              val d = tileS * 0.31f
              drawLine(Color(0xFF0F172A), Offset(cx - d, cy + d), Offset(cx + d, cy - d), strokeWidth = 9f, cap = StrokeCap.Round)
              drawLine(palette.mirrorGlass, Offset(cx - d, cy + d), Offset(cx + d, cy - d), strokeWidth = 4.8f, cap = StrokeCap.Round)
            }

            OpticalCellKind.MIRROR_BACKSLASH -> {
              drawCircle(beamColor.copy(alpha = 0.12f), tileS * 0.36f, Offset(cx, cy))
              val d = tileS * 0.31f
              drawLine(Color(0xFF0F172A), Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeWidth = 9f, cap = StrokeCap.Round)
              drawLine(palette.mirrorGlass, Offset(cx - d, cy - d), Offset(cx + d, cy + d), strokeWidth = 4.8f, cap = StrokeCap.Round)
            }

            OpticalCellKind.EMPTY -> Unit
          }
        }
      }

      // 2. Draw live laser beam path over grid
      if (board.beamPath.size >= 2) {
        val beamPath =
          Path().apply {
            val p0 = board.beamPath.first()
            moveTo(p0.x * cellSize, p0.y * cellSize)
            for (i in 1 until board.beamPath.size) {
              val pt = board.beamPath[i]
              lineTo(pt.x * cellSize, pt.y * cellSize)
            }
          }
        val activeColor = if (board.hitsGoal) palette.goalGold else beamColor
        drawPath(beamPath, color = activeColor.copy(alpha = 0.32f), style = Stroke(width = 11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(beamPath, color = activeColor, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(beamPath, color = Color.White, style = Stroke(width = 2f, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Impact spark at end of beam
        val endPt = board.beamPath.last()
        drawCircle(activeColor.copy(alpha = 0.55f), 8f, Offset(endPt.x * cellSize, endPt.y * cellSize))
        drawCircle(Color.White, 3.5f, Offset(endPt.x * cellSize, endPt.y * cellSize))
      }
    }
  }
}
