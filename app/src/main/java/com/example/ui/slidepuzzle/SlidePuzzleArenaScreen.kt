package com.example.ui.slidepuzzle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.SlidePuzzlePaletteId
import com.example.model.SlidePuzzleSettings
import com.example.model.SlidePuzzleVariant
import com.example.slidepuzzle.SlideBoardSnapshot
import com.example.slidepuzzle.SlidePuzzleSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale
import kotlin.math.abs

@Composable
fun SlidePuzzleArenaScreen(
  settings: SlidePuzzleSettings,
  snapshot: SlidePuzzleSnapshot,
  onTapCell: (isP1: Boolean, cellIndex: Int) -> Unit,
  onSwipeCell: (isP1: Boolean, cellIndex: Int, dx: Float, dy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.bgColor, pal.frameColor)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // TOP PLAYER BOARD (Rotated 180° in 2P Local)
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        SlidePlayerHudBar(
          label = oppLabel,
          board = snapshot.p2Board,
          variant = snapshot.variant,
          targetRounds = snapshot.targetRounds,
          accent = pal.p2Color,
          gold = pal.accentGold,
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          SlidingBoardGrid(
            board = snapshot.p2Board,
            palette = pal,
            accent = pal.p2Color,
            interactive = isTwoPlayer,
            testTag = "slide_p2_board",
            onTapCell = { idx -> onTapCell(false, idx) },
            onSwipeCell = { idx, dx, dy -> onSwipeCell(false, idx, dx, dy) },
          )
        }
      }

      // CENTER HUD & PAUSE
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.65f))
            .border(1.5.dp, pal.accentGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          val scoreText =
            if (snapshot.variant == SlidePuzzleVariant.SPEED_SOLVE) {
              "R${snapshot.roundNumber} · P1 ${snapshot.p1Board.roundsWon} — ${snapshot.p2Board.roundsWon} $oppLabel"
            } else {
              "${String.format(Locale.US, "%.0fs", snapshot.timeLeftSec)} · P1 ${snapshot.p1Board.score} — ${snapshot.p2Board.score} $oppLabel"
            }
          Text(scoreText, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = pal.accentGold)
          Text(snapshot.statusBanner, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFE2E8F0), maxLines = 1)
        }
        IconButton(
          onClick = onPauseClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("slide_pause_btn"),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause Tile Sprint", tint = Color.White)
        }
      }

      // BOTTOM PLAYER BOARD (P1)
      Column(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          SlidingBoardGrid(
            board = snapshot.p1Board,
            palette = pal,
            accent = pal.p1Color,
            interactive = true,
            testTag = "slide_p1_board",
            onTapCell = { idx -> onTapCell(true, idx) },
            onSwipeCell = { idx, dx, dy -> onSwipeCell(true, idx, dx, dy) },
          )
        }
        SlidePlayerHudBar(
          label = "P1",
          board = snapshot.p1Board,
          variant = snapshot.variant,
          targetRounds = snapshot.targetRounds,
          accent = pal.p1Color,
          gold = pal.accentGold,
        )
      }
    }
  }
}

@Composable
private fun SlidePlayerHudBar(
  label: String,
  board: SlideBoardSnapshot,
  variant: SlidePuzzleVariant,
  targetRounds: Int,
  accent: Color,
  gold: Color,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color.Black.copy(alpha = 0.55f))
        .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = accent)
    Text(
      "LOCKED ${board.correctCount}/${board.totalNumbered} · MOVES ${board.moves}",
      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
      color = Color.White,
    )
    Text(
      if (variant == SlidePuzzleVariant.SPEED_SOLVE) "WINS ${board.roundsWon}/$targetRounds" else "${board.score} PTS",
      style = ScoreboardDisplayStyle.copy(fontSize = 13.sp),
      color = gold,
    )
  }
}

@Composable
private fun SlidingBoardGrid(
  board: SlideBoardSnapshot,
  palette: SlidePuzzlePaletteId,
  accent: Color,
  interactive: Boolean,
  testTag: String,
  onTapCell: (Int) -> Unit,
  onSwipeCell: (Int, Float, Float) -> Unit,
) {
  val latestOnTap by rememberUpdatedState(onTapCell)
  val latestOnSwipe by rememberUpdatedState(onSwipeCell)
  val dim = board.dim

  BoxWithConstraints(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    val side = minOf(maxWidth, maxHeight)
    val boardBorderColor =
      if (board.solvedFlashTimer > 0f) Color(0xFF4ADE80) else accent.copy(alpha = 0.7f)
    val cellGap = 6.dp
    val pad = 8.dp
    val tileSide = ((side - pad * 2 - cellGap * (dim - 1)) / dim).coerceAtLeast(36.dp)
    val useDarkTileText = palette.tileColor.luminanceApprox() > 0.55f

    Box(
      modifier =
        Modifier
          .size(side)
          .clip(RoundedCornerShape(16.dp))
          .background(palette.frameColor)
          .border(2.5.dp, boardBorderColor, RoundedCornerShape(16.dp))
          .padding(pad)
          .then(
            if (interactive) {
              Modifier
                .pointerInput(dim) {
                  detectTapGestures { offset ->
                    val cellW = size.width.toFloat() / dim
                    val cellH = size.height.toFloat() / dim
                    val c = (offset.x / cellW).toInt().coerceIn(0, dim - 1)
                    val r = (offset.y / cellH).toInt().coerceIn(0, dim - 1)
                    latestOnTap(r * dim + c)
                  }
                }
                .pointerInput(dim) {
                  var startCell = -1
                  var accDx = 0f
                  var accDy = 0f
                  var triggered = false
                  detectDragGestures(
                    onDragStart = { offset ->
                      val cellW = size.width.toFloat() / dim
                      val cellH = size.height.toFloat() / dim
                      val c = (offset.x / cellW).toInt().coerceIn(0, dim - 1)
                      val r = (offset.y / cellH).toInt().coerceIn(0, dim - 1)
                      startCell = r * dim + c
                      accDx = 0f
                      accDy = 0f
                      triggered = false
                    },
                    onDrag = { change, dragAmount ->
                      change.consume()
                      if (triggered || startCell < 0) return@detectDragGestures
                      accDx += dragAmount.x
                      accDy += dragAmount.y
                      if (abs(accDx) > 16f || abs(accDy) > 16f) {
                        triggered = true
                        latestOnSwipe(startCell, accDx, accDy)
                      }
                    },
                  )
                }
            } else {
              Modifier
            },
          )
          .testTag(testTag),
    ) {
      Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(cellGap),
      ) {
        for (r in 0 until dim) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(cellGap),
          ) {
            for (c in 0 until dim) {
              val idx = r * dim + c
              val value = board.tiles.getOrNull(idx) ?: 0
              val inPlace = value != 0 && value == idx + 1
              Box(
                modifier =
                  Modifier
                    .size(tileSide)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      when {
                        value == 0 -> Color.Black.copy(alpha = 0.32f)
                        inPlace -> palette.lockedColor
                        else -> palette.tileColor
                      },
                    )
                    .border(
                      width = if (value == 0) 1.dp else 2.dp,
                      color =
                        when {
                          value == 0 -> Color.White.copy(alpha = 0.14f)
                          inPlace -> Color.White
                          value == board.lastMovedValue -> palette.accentGold
                          else -> Color.Black.copy(alpha = 0.35f)
                        },
                      shape = RoundedCornerShape(10.dp),
                    ),
                contentAlignment = Alignment.Center,
              ) {
                if (value != 0) {
                  Text(
                    value.toString(),
                    style = ScoreboardDisplayStyle.copy(fontSize = if (dim == 3) 26.sp else 20.sp),
                    color =
                      when {
                        inPlace -> Color.Black
                        useDarkTileText -> Color(0xFF0F172A)
                        else -> Color.White
                      },
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun Color.luminanceApprox(): Float = red * 0.299f + green * 0.587f + blue * 0.114f
