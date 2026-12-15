package com.example.ui.chess

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessPiece
import com.example.chess.ChessPieceType
import com.example.chess.ChessSnapshot
import com.example.model.ChessPaletteId
import com.example.model.ChessSettings
import com.example.model.ChessTurnView
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.ceil
import kotlin.math.min

@Composable
fun ChessArenaScreen(
  snapshot: ChessSnapshot,
  settings: ChessSettings,
  onTapSquare: (Int) -> Unit,
  onChoosePromotion: (ChessPieceType) -> Unit,
  onCancelPromotion: () -> Unit,
  onUndo: () -> Unit,
  onToggleFlipMode: () -> Unit,
  onPause: () -> Unit,
) {
  val pal = settings.paletteId
  val shouldFlipBoard =
    settings.turnView == ChessTurnView.FLIP_180_TURNS &&
      settings.gameMode == GameMode.TWO_PLAYER_LOCAL &&
      !snapshot.isWhiteTurn

  val boardRotationDeg by
    animateFloatAsState(
      targetValue = if (shouldFlipBoard) 180f else 0f,
      animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
      label = "chess_board_rotation",
    )

  val isBlackTopRotated =
    settings.gameMode == GameMode.TWO_PLAYER_LOCAL &&
      settings.turnView == ChessTurnView.FIXED_BOARD

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.venueBg, pal.venueBgEnd)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top player strip (Black / CPU)
      ChessPlayerStrip(
        label = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU · BLACK" else "PLAYER 2 · BLACK",
        isWhite = false,
        isActiveTurn = !snapshot.isWhiteTurn && snapshot.winnerIsWhite == null && !snapshot.isDraw,
        timeSec = snapshot.blackTimeSec,
        isTimed = snapshot.isTimed,
        captured = snapshot.capturedByBlack,
        materialAdvantage = if (snapshot.whiteMaterialLead < 0) -snapshot.whiteMaterialLead else 0,
        pal = pal,
        rotateForTopPlayer = isBlackTopRotated,
      )

      // Compact action bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onPause,
          modifier =
            Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.45f))
              .border(1.dp, pal.accentGold.copy(alpha = 0.45f), CircleShape)
              .testTag("chess_pause_btn"),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(20.dp))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
          Text(
            text = snapshot.statusBanner.uppercase(),
            style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = if (snapshot.inCheckSquare != null) Color(0xFFF87171) else pal.accentGold,
          )
          if (snapshot.lastMoveNotation.isNotEmpty()) {
            Text(
              text = "Last: ${snapshot.lastMoveNotation}  •  Ply ${snapshot.moveCount}",
              style = MonoTabularStyle.copy(fontSize = 10.sp),
              color = Color(0xFFCBD5E1),
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
            IconButton(
              onClick = onToggleFlipMode,
              modifier =
                Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(
                    if (settings.turnView == ChessTurnView.FLIP_180_TURNS) {
                      pal.accentGold.copy(alpha = 0.28f)
                    } else {
                      Color.Black.copy(alpha = 0.45f)
                    },
                  )
                  .border(1.dp, pal.accentGold.copy(alpha = 0.45f), CircleShape)
                  .testTag("chess_flip_toggle_btn"),
            ) {
              Icon(
                Icons.Filled.ScreenRotation,
                contentDescription = "Toggle 180 Degree Flip",
                tint = if (settings.turnView == ChessTurnView.FLIP_180_TURNS) pal.accentGold else Color.White,
                modifier = Modifier.size(19.dp),
              )
            }
          }

          IconButton(
            onClick = onUndo,
            enabled = snapshot.canUndo,
            modifier =
              Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = if (snapshot.canUndo) 0.45f else 0.2f))
                .border(1.dp, Color.White.copy(alpha = if (snapshot.canUndo) 0.35f else 0.12f), CircleShape)
                .testTag("chess_undo_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Undo,
              contentDescription = "Undo Move",
              tint = if (snapshot.canUndo) Color.White else Color.White.copy(alpha = 0.35f),
              modifier = Modifier.size(19.dp),
            )
          }
        }
      }

      // Square 8x8 Chessboard
      BoxWithConstraints(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val boardSize = min(maxWidth.value, maxHeight.value).dp
        Box(
          modifier =
            Modifier
              .size(boardSize)
              .graphicsLayer { rotationZ = boardRotationDeg }
              .clip(RoundedCornerShape(14.dp))
              .background(pal.frameWood)
              .border(3.dp, pal.accentGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
              .padding(6.dp),
        ) {
          Canvas(
            modifier =
              Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(8.dp))
                .pointerInput(snapshot.isWhiteTurn, snapshot.pendingPromotion) {
                  detectTapGestures { offset ->
                    val cellW = size.width / 8f
                    val cellH = size.height / 8f
                    val col = (offset.x / cellW).toInt().coerceIn(0, 7)
                    val row = (offset.y / cellH).toInt().coerceIn(0, 7)
                    onTapSquare(row * 8 + col)
                  }
                }
                .testTag("chess_board_canvas"),
          ) {
            val sqW = size.width / 8f
            val sqH = size.height / 8f

            // Draw squares & highlights
            for (r in 0..7) {
              for (c in 0..7) {
                val sq = r * 8 + c
                val isLight = (r + c) % 2 == 0
                val left = c * sqW
                val top = r * sqH

                drawRect(
                  color = if (isLight) pal.lightSquare else pal.darkSquare,
                  topLeft = Offset(left, top),
                  size = Size(sqW + 0.5f, sqH + 0.5f),
                )

                if (sq == snapshot.lastMoveFrom || sq == snapshot.lastMoveTo) {
                  drawRect(
                    color = pal.lastMoveTint,
                    topLeft = Offset(left, top),
                    size = Size(sqW, sqH),
                  )
                }

                if (sq == snapshot.selectedSquare) {
                  drawRect(
                    color = pal.selectedTint,
                    topLeft = Offset(left, top),
                    size = Size(sqW, sqH),
                  )
                }

                if (sq == snapshot.inCheckSquare) {
                  drawRect(
                    brush =
                      Brush.radialGradient(
                        colors = listOf(Color(0xDDF43F5E), Color(0x44DC2626), Color.Transparent),
                        center = Offset(left + sqW / 2f, top + sqH / 2f),
                        radius = sqW * 0.72f,
                      ),
                    topLeft = Offset(left, top),
                    size = Size(sqW, sqH),
                  )
                }

                // Legal move indicator
                if (sq in snapshot.legalTargets) {
                  val occupied = snapshot.board[sq] != null
                  val cx = left + sqW / 2f
                  val cy = top + sqH / 2f
                  if (occupied) {
                    drawCircle(
                      color = Color(0xBB10B981),
                      radius = sqW * 0.44f,
                      center = Offset(cx, cy),
                      style = Stroke(width = sqW * 0.1f),
                    )
                  } else {
                    drawCircle(
                      color = Color(0x881E293B),
                      radius = sqW * 0.16f,
                      center = Offset(cx, cy),
                    )
                  }
                }
              }
            }

            // Draw Staunton pieces
            for (sq in 0..63) {
              val piece = snapshot.board[sq] ?: continue
              val r = sq / 8
              val c = sq % 8
              val rect = Size(sqW, sqH)
              val topLeft = Offset(c * sqW, r * sqH)
              drawStauntonPiece(
                piece = piece,
                topLeft = topLeft,
                cellSize = rect,
                pal = pal,
              )
            }
          }
        }
      }

      // Bottom player strip (White)
      ChessPlayerStrip(
        label = "PLAYER 1 · WHITE",
        isWhite = true,
        isActiveTurn = snapshot.isWhiteTurn && snapshot.winnerIsWhite == null && !snapshot.isDraw,
        timeSec = snapshot.whiteTimeSec,
        isTimed = snapshot.isTimed,
        captured = snapshot.capturedByWhite,
        materialAdvantage = if (snapshot.whiteMaterialLead > 0) snapshot.whiteMaterialLead else 0,
        pal = pal,
        rotateForTopPlayer = false,
      )
    }

    // Pawn Promotion Picker Overlay
    val pending = snapshot.pendingPromotion
    if (pending != null) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable { onCancelPromotion() },
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier =
            Modifier
              .widthIn(max = 360.dp)
              .padding(20.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(pal.venueBg)
              .border(2.dp, pal.accentGold, RoundedCornerShape(20.dp))
              .padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("PAWN PROMOTION", style = MaterialTheme.typography.titleMedium, color = pal.accentGold)
          Text("Select your upgraded piece", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            listOf(
              ChessPieceType.QUEEN to "Queen",
              ChessPieceType.ROOK to "Rook",
              ChessPieceType.BISHOP to "Bishop",
              ChessPieceType.KNIGHT to "Knight",
            ).forEach { (type, label) ->
              Column(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(pal.lightSquare.copy(alpha = 0.16f))
                    .border(1.5.dp, pal.accentGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .clickable { onChoosePromotion(type) }
                    .minimumInteractiveComponentSize()
                    .padding(vertical = 10.dp, horizontal = 4.dp)
                    .testTag("chess_promo_${type.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Canvas(modifier = Modifier.size(44.dp)) {
                  drawStauntonPiece(
                    piece = ChessPiece(type, pending.isWhite),
                    topLeft = Offset.Zero,
                    cellSize = size,
                    pal = pal,
                  )
                }
                Spacer(Modifier.height(4.dp))
                Text(label, style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color.White)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChessPlayerStrip(
  label: String,
  isWhite: Boolean,
  isActiveTurn: Boolean,
  timeSec: Float,
  isTimed: Boolean,
  captured: List<ChessPieceType>,
  materialAdvantage: Int,
  pal: ChessPaletteId,
  rotateForTopPlayer: Boolean,
) {
  val borderColor = if (isActiveTurn) pal.accentGold else Color.White.copy(alpha = 0.18f)
  val bg = if (isActiveTurn) pal.frameWood.copy(alpha = 0.75f) else Color.Black.copy(alpha = 0.38f)

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer { rotationZ = if (rotateForTopPlayer) 180f else 0f }
        .clip(RoundedCornerShape(14.dp))
        .background(bg)
        .border(if (isActiveTurn) 2.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Box(
        modifier =
          Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(if (isWhite) pal.whitePieceFill else pal.blackPieceFill)
            .border(1.5.dp, if (isWhite) pal.whitePieceStroke else pal.blackPieceStroke, CircleShape),
      )
      Spacer(Modifier.width(8.dp))
      Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = label,
            style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
          )
          if (materialAdvantage > 0) {
            Text(
              text = "+$materialAdvantage",
              style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
              color = pal.accentGold,
            )
          }
        }
        val capStr =
          if (captured.isEmpty()) {
            if (isActiveTurn) "Your turn" else "Waiting"
          } else {
            captured.joinToString("") { pieceGlyph(it, !isWhite) }
          }
        Text(
          text = capStr,
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
          color = Color(0xFFCBD5E1),
          maxLines = 1,
        )
      }
    }

    if (isTimed) {
      val totalSec = ceil(timeSec.toDouble()).toInt().coerceAtLeast(0)
      val mins = totalSec / 60
      val secs = totalSec % 60
      val lowTime = totalSec <= 20
      Box(
        modifier =
          Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
              when {
                lowTime && isActiveTurn -> Color(0xFFDC2626)
                isActiveTurn -> pal.accentGold
                else -> Color.Black.copy(alpha = 0.45f)
              },
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
      ) {
        Text(
          text = "%d:%02d".format(mins, secs),
          style = MonoTabularStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
          color = if (isActiveTurn && !lowTime) Color(0xFF111827) else Color.White,
        )
      }
    }
  }
}

private fun pieceGlyph(type: ChessPieceType, isWhite: Boolean): String =
  when (type) {
    ChessPieceType.QUEEN -> if (isWhite) "♕" else "♛"
    ChessPieceType.ROOK -> if (isWhite) "♖" else "♜"
    ChessPieceType.BISHOP -> if (isWhite) "♗" else "♝"
    ChessPieceType.KNIGHT -> if (isWhite) "♘" else "♞"
    ChessPieceType.PAWN -> if (isWhite) "♙" else "♟"
    ChessPieceType.KING -> if (isWhite) "♔" else "♚"
  }

internal fun DrawScope.drawStauntonPiece(
  piece: ChessPiece,
  topLeft: Offset,
  cellSize: Size,
  pal: ChessPaletteId,
) {
  val w = cellSize.width
  val h = cellSize.height
  val x = topLeft.x
  val y = topLeft.y
  val fill = if (piece.isWhite) pal.whitePieceFill else pal.blackPieceFill
  val strokeColor = if (piece.isWhite) pal.whitePieceStroke else pal.blackPieceStroke
  val strokeWidth = maxOf(1.6f, w * 0.045f)
  val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
  val shadowColor = Color.Black.copy(alpha = 0.28f)

  // Soft base shadow
  drawOval(
    color = shadowColor,
    topLeft = Offset(x + w * 0.16f, y + h * 0.79f),
    size = Size(w * 0.68f, h * 0.13f),
  )

  when (piece.type) {
    ChessPieceType.PAWN -> {
      val body =
        Path().apply {
          moveTo(x + w * 0.25f, y + h * 0.84f)
          lineTo(x + w * 0.75f, y + h * 0.84f)
          lineTo(x + w * 0.67f, y + h * 0.72f)
          lineTo(x + w * 0.59f, y + h * 0.48f)
          lineTo(x + w * 0.41f, y + h * 0.48f)
          lineTo(x + w * 0.33f, y + h * 0.72f)
          close()
        }
      drawPath(body, color = fill)
      drawPath(body, color = strokeColor, style = stroke)
      // Collar
      drawRoundRect(
        color = fill,
        topLeft = Offset(x + w * 0.34f, y + h * 0.44f),
        size = Size(w * 0.32f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
      )
      drawRoundRect(
        color = strokeColor,
        topLeft = Offset(x + w * 0.34f, y + h * 0.44f),
        size = Size(w * 0.32f, h * 0.08f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        style = stroke,
      )
      // Head
      drawCircle(color = fill, radius = w * 0.16f, center = Offset(x + w * 0.50f, y + h * 0.32f))
      drawCircle(color = strokeColor, radius = w * 0.16f, center = Offset(x + w * 0.50f, y + h * 0.32f), style = stroke)
    }

    ChessPieceType.ROOK -> {
      val path =
        Path().apply {
          moveTo(x + w * 0.20f, y + h * 0.84f)
          lineTo(x + w * 0.80f, y + h * 0.84f)
          lineTo(x + w * 0.74f, y + h * 0.72f)
          lineTo(x + w * 0.68f, y + h * 0.36f)
          lineTo(x + w * 0.76f, y + h * 0.30f)
          lineTo(x + w * 0.76f, y + h * 0.16f)
          lineTo(x + w * 0.64f, y + h * 0.16f)
          lineTo(x + w * 0.64f, y + h * 0.24f)
          lineTo(x + w * 0.55f, y + h * 0.24f)
          lineTo(x + w * 0.55f, y + h * 0.16f)
          lineTo(x + w * 0.45f, y + h * 0.16f)
          lineTo(x + w * 0.45f, y + h * 0.24f)
          lineTo(x + w * 0.36f, y + h * 0.24f)
          lineTo(x + w * 0.36f, y + h * 0.16f)
          lineTo(x + w * 0.24f, y + h * 0.16f)
          lineTo(x + w * 0.24f, y + h * 0.30f)
          lineTo(x + w * 0.32f, y + h * 0.36f)
          lineTo(x + w * 0.26f, y + h * 0.72f)
          close()
        }
      drawPath(path, color = fill)
      drawPath(path, color = strokeColor, style = stroke)
      drawLine(strokeColor, Offset(x + w * 0.28f, y + h * 0.72f), Offset(x + w * 0.72f, y + h * 0.72f), strokeWidth * 0.85f)
    }

    ChessPieceType.KNIGHT -> {
      val path =
        Path().apply {
          moveTo(x + w * 0.20f, y + h * 0.84f)
          lineTo(x + w * 0.80f, y + h * 0.84f)
          lineTo(x + w * 0.76f, y + h * 0.72f)
          cubicTo(x + w * 0.78f, y + h * 0.44f, x + w * 0.72f, y + h * 0.22f, x + w * 0.48f, y + h * 0.15f)
          lineTo(x + w * 0.42f, y + h * 0.22f)
          lineTo(x + w * 0.22f, y + h * 0.40f)
          lineTo(x + w * 0.26f, y + h * 0.50f)
          lineTo(x + w * 0.44f, y + h * 0.45f)
          cubicTo(x + w * 0.38f, y + h * 0.56f, x + w * 0.30f, y + h * 0.64f, x + w * 0.24f, y + h * 0.72f)
          close()
        }
      drawPath(path, color = fill)
      drawPath(path, color = strokeColor, style = stroke)
      // Eye
      drawCircle(color = strokeColor, radius = w * 0.036f, center = Offset(x + w * 0.40f, y + h * 0.32f))
    }

    ChessPieceType.BISHOP -> {
      val path =
        Path().apply {
          moveTo(x + w * 0.20f, y + h * 0.84f)
          lineTo(x + w * 0.80f, y + h * 0.84f)
          lineTo(x + w * 0.70f, y + h * 0.71f)
          cubicTo(x + w * 0.74f, y + h * 0.48f, x + w * 0.64f, y + h * 0.30f, x + w * 0.50f, y + h * 0.21f)
          cubicTo(x + w * 0.36f, y + h * 0.30f, x + w * 0.26f, y + h * 0.48f, x + w * 0.30f, y + h * 0.71f)
          close()
        }
      drawPath(path, color = fill)
      drawPath(path, color = strokeColor, style = stroke)
      // Finial knob
      drawCircle(color = fill, radius = w * 0.065f, center = Offset(x + w * 0.50f, y + h * 0.16f))
      drawCircle(color = strokeColor, radius = w * 0.065f, center = Offset(x + w * 0.50f, y + h * 0.16f), style = stroke)
      // Mitre diagonal cut
      drawLine(strokeColor, Offset(x + w * 0.44f, y + h * 0.36f), Offset(x + w * 0.57f, y + h * 0.48f), strokeWidth)
    }

    ChessPieceType.QUEEN -> {
      val path =
        Path().apply {
          moveTo(x + w * 0.18f, y + h * 0.84f)
          lineTo(x + w * 0.82f, y + h * 0.84f)
          lineTo(x + w * 0.74f, y + h * 0.70f)
          lineTo(x + w * 0.84f, y + h * 0.28f)
          lineTo(x + w * 0.64f, y + h * 0.48f)
          lineTo(x + w * 0.50f, y + h * 0.22f)
          lineTo(x + w * 0.36f, y + h * 0.48f)
          lineTo(x + w * 0.16f, y + h * 0.28f)
          lineTo(x + w * 0.26f, y + h * 0.70f)
          close()
        }
      drawPath(path, color = fill)
      drawPath(path, color = strokeColor, style = stroke)
      // Crown pearls
      listOf(
        Offset(x + w * 0.16f, y + h * 0.24f),
        Offset(x + w * 0.50f, y + h * 0.17f),
        Offset(x + w * 0.84f, y + h * 0.24f),
      ).forEach { pt ->
        drawCircle(color = fill, radius = w * 0.055f, center = pt)
        drawCircle(color = strokeColor, radius = w * 0.055f, center = pt, style = stroke)
      }
      drawLine(strokeColor, Offset(x + w * 0.26f, y + h * 0.70f), Offset(x + w * 0.74f, y + h * 0.70f), strokeWidth * 0.85f)
    }

    ChessPieceType.KING -> {
      // Cross on top
      drawLine(strokeColor, Offset(x + w * 0.50f, y + h * 0.09f), Offset(x + w * 0.50f, y + h * 0.27f), strokeWidth * 1.35f, cap = StrokeCap.Round)
      drawLine(strokeColor, Offset(x + w * 0.41f, y + h * 0.16f), Offset(x + w * 0.59f, y + h * 0.16f), strokeWidth * 1.35f, cap = StrokeCap.Round)
      val path =
        Path().apply {
          moveTo(x + w * 0.18f, y + h * 0.84f)
          lineTo(x + w * 0.82f, y + h * 0.84f)
          lineTo(x + w * 0.74f, y + h * 0.69f)
          cubicTo(x + w * 0.84f, y + h * 0.46f, x + w * 0.76f, y + h * 0.28f, x + w * 0.50f, y + h * 0.30f)
          cubicTo(x + w * 0.24f, y + h * 0.28f, x + w * 0.16f, y + h * 0.46f, x + w * 0.26f, y + h * 0.69f)
          close()
        }
      drawPath(path, color = fill)
      drawPath(path, color = strokeColor, style = stroke)
      drawLine(strokeColor, Offset(x + w * 0.50f, y + h * 0.32f), Offset(x + w * 0.50f, y + h * 0.68f), strokeWidth * 0.8f)
      drawLine(strokeColor, Offset(x + w * 0.26f, y + h * 0.69f), Offset(x + w * 0.74f, y + h * 0.69f), strokeWidth * 0.85f)
    }
  }
}
