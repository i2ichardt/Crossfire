package com.example.ui.holdsteady

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.holdsteady.HoldPhase
import com.example.holdsteady.HoldSteadyMetrics
import com.example.model.GameMode
import com.example.model.HoldSteadyPaletteId
import com.example.model.HoldSteadySettings
import com.example.model.HoldSteadyVariant
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.sin

@Composable
fun HoldSteadyArenaScreen(
  settings: HoldSteadySettings,
  metrics: HoldSteadyMetrics,
  onP1Touch: (Boolean, Float, Float) -> Unit,
  onP2Touch: (Boolean, Float, Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    // TOP HALF: Player 2 (rotated 180° in 2P Local) or CPU Opponent in 1P
    HalfTouchPad(
      playerLabel = if (isTwoPlayer) "PLAYER 2" else "CPU (${settings.cpuDifficulty.displayName.uppercase()})",
      score = metrics.p2Score,
      roundsToWin = metrics.roundsToWin,
      isHolding = metrics.p2Holding,
      touchX = metrics.p2TouchX,
      touchY = metrics.p2TouchY,
      padX = metrics.p2PadX,
      padY = metrics.p2PadY,
      padRadius = metrics.padRadius,
      phase = metrics.phase,
      armingProgress = metrics.armingProgress,
      roundElapsedSec = metrics.roundElapsedSec,
      bluffText = metrics.bluffText,
      isDriftingVariant = settings.variant == HoldSteadyVariant.DRIFTING_PAD,
      isInteractive = isTwoPlayer,
      lostLastRound = metrics.phase == HoldPhase.ROUND_OVER && metrics.lastRoundWinnerIsP1 == true,
      wonLastRound = metrics.phase == HoldPhase.ROUND_OVER && metrics.lastRoundWinnerIsP1 == false,
      reasonText = metrics.lastLoserReason,
      accent = palette.p2Color,
      palette = palette,
      onTouchChange = onP2Touch,
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("hold_steady_p2_zone")
          .then(if (isTwoPlayer) Modifier.graphicsLayer { rotationZ = 180f } else Modifier),
    )

    // CENTER VOLTAGE SEAM + TIMER + PAUSE BUTTON
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.72f))
          .border(1.dp, palette.seamColor.copy(alpha = 0.65f))
          .padding(horizontal = 12.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = "ROUND ${metrics.currentRound}",
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = palette.seamColor,
        )
        Text(
          text = "FIRST TO ${metrics.roundsToWin}",
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = Color.White.copy(alpha = 0.75f),
        )
      }

      val centerStatus =
        when (metrics.phase) {
          HoldPhase.WAITING_FOR_HOLD ->
            if (isTwoPlayer) "BOTH TOUCH TO LOCK" else "TOUCH & HOLD TO START"
          HoldPhase.ARMING -> "HOLD STEADY..."
          HoldPhase.ACTIVE_HOLD -> "%.2fs".format(metrics.roundElapsedSec)
          HoldPhase.ROUND_OVER -> metrics.lastLoserReason ?: "ROUND OVER"
        }
      Text(
        text = centerStatus,
        style =
          if (metrics.phase == HoldPhase.ACTIVE_HOLD) ScoreboardDisplayStyle.copy(fontSize = 24.sp)
          else MaterialTheme.typography.labelLarge,
        color =
          when (metrics.phase) {
            HoldPhase.ACTIVE_HOLD -> Color.White
            HoldPhase.ROUND_OVER -> Color(0xFFEF4444)
            else -> palette.seamColor
          },
      )

      Box(
        modifier =
          Modifier
            .testTag("hold_steady_pause_button")
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(palette.bgColor)
            .border(1.5.dp, palette.seamColor, CircleShape)
            .clickable(onClick = onPauseClick),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Pause,
          contentDescription = stringResource(R.string.cd_pause_match),
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    // BOTTOM HALF: Player 1
    HalfTouchPad(
      playerLabel = "PLAYER 1",
      score = metrics.p1Score,
      roundsToWin = metrics.roundsToWin,
      isHolding = metrics.p1Holding,
      touchX = metrics.p1TouchX,
      touchY = metrics.p1TouchY,
      padX = metrics.p1PadX,
      padY = metrics.p1PadY,
      padRadius = metrics.padRadius,
      phase = metrics.phase,
      armingProgress = metrics.armingProgress,
      roundElapsedSec = metrics.roundElapsedSec,
      bluffText = metrics.bluffText,
      isDriftingVariant = settings.variant == HoldSteadyVariant.DRIFTING_PAD,
      isInteractive = true,
      lostLastRound = metrics.phase == HoldPhase.ROUND_OVER && metrics.lastRoundWinnerIsP1 == false,
      wonLastRound = metrics.phase == HoldPhase.ROUND_OVER && metrics.lastRoundWinnerIsP1 == true,
      reasonText = metrics.lastLoserReason,
      accent = palette.p1Color,
      palette = palette,
      onTouchChange = onP1Touch,
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("hold_steady_p1_zone"),
    )
  }
}

@Composable
private fun HalfTouchPad(
  playerLabel: String,
  score: Int,
  roundsToWin: Int,
  isHolding: Boolean,
  touchX: Float,
  touchY: Float,
  padX: Float,
  padY: Float,
  padRadius: Float,
  phase: HoldPhase,
  armingProgress: Float,
  roundElapsedSec: Float,
  bluffText: String?,
  isDriftingVariant: Boolean,
  isInteractive: Boolean,
  lostLastRound: Boolean,
  wonLastRound: Boolean,
  reasonText: String?,
  accent: Color,
  palette: HoldSteadyPaletteId,
  onTouchChange: (Boolean, Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val zoneBg =
    when {
      lostLastRound -> Color(0xFF450A0A)
      wonLastRound -> accent.copy(alpha = 0.22f)
      isHolding -> accent.copy(alpha = 0.14f)
      else -> palette.bgColor
    }

  Box(
    modifier =
      modifier
        .clipToBounds()
        .background(
          Brush.radialGradient(
            colors = listOf(zoneBg, palette.bgColor),
          )
        )
        .then(
          if (isInteractive) {
            Modifier.pointerInput(Unit) {
              awaitPointerEventScope {
                val activePointers = mutableMapOf<PointerId, Offset>()
                while (true) {
                  val event = awaitPointerEvent()
                  val w = size.width.toFloat().coerceAtLeast(1f)
                  val h = size.height.toFloat().coerceAtLeast(1f)
                  for (change in event.changes) {
                    val inside =
                      change.pressed &&
                        change.position.x >= 0f &&
                        change.position.x <= w &&
                        change.position.y >= 0f &&
                        change.position.y <= h
                    if (inside) {
                      activePointers[change.id] = change.position
                    } else {
                      activePointers.remove(change.id)
                    }
                    change.consume()
                  }
                  val first = activePointers.values.firstOrNull()
                  if (first != null) {
                    onTouchChange(true, (first.x / w).coerceIn(0f, 1f), (first.y / h).coerceIn(0f, 1f))
                  } else {
                    onTouchChange(false, 0.5f, 0.5f)
                  }
                }
              }
            }
          } else {
            Modifier
          }
        ),
    contentAlignment = Alignment.Center,
  ) {
    // Visual pulse rings, drifting target pad, and finger indicator
    Canvas(modifier = Modifier.fillMaxSize()) {
      val minDim = size.minDimension

      // Drifting pad target circle (if variant is DRIFTING_PAD)
      if (isDriftingVariant) {
        val pc = Offset(padX * size.width, padY * size.height)
        val pr = padRadius * minDim
        drawCircle(color = accent.copy(alpha = 0.18f), radius = pr, center = pc)
        drawCircle(
          color = accent,
          radius = pr,
          center = pc,
          style =
            Stroke(
              width = 4f,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f)),
            ),
        )
      }

      // Held finger aura & pulse rings
      if (isHolding) {
        val tc = Offset(touchX * size.width, touchY * size.height)
        val pulse = 1f + sin(roundElapsedSec * 7.5f) * 0.12f
        val r = minDim * 0.16f * pulse
        drawCircle(color = accent.copy(alpha = 0.25f), radius = r * 1.45f, center = tc)
        drawCircle(color = accent.copy(alpha = 0.50f), radius = r, center = tc, style = Stroke(4f))
        drawCircle(color = Color.White, radius = r * 0.34f, center = tc)
      } else if (phase == HoldPhase.WAITING_FOR_HOLD && isInteractive) {
        val center = Offset(size.width * 0.5f, size.height * 0.5f)
        drawCircle(
          color = accent.copy(alpha = 0.35f),
          radius = minDim * 0.20f,
          center = center,
          style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
        )
      }
    }

    // Corner Score & Status HUD
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = playerLabel,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
          color = accent,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          for (i in 0 until roundsToWin) {
            Box(
              modifier =
                Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(if (i < score) accent else Color.White.copy(alpha = 0.16f))
                  .border(1.dp, accent, CircleShape)
            )
          }
          Spacer(Modifier.width(4.dp))
          Text(
            text = "$score/$roundsToWin",
            style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }

      // Center prompt / status
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        when (phase) {
          HoldPhase.WAITING_FOR_HOLD -> {
            Text(
              text =
                when {
                  !isInteractive && isHolding -> "CPU LOCKED IN"
                  !isInteractive -> "CPU WAITING..."
                  isHolding -> "LOCKED! KEEP HOLDING"
                  isDriftingVariant -> "TOUCH & HOLD INSIDE RING"
                  else -> "TOUCH & HOLD ANYWHERE"
                },
              style = MaterialTheme.typography.headlineSmall,
              color = if (isHolding) accent else Color.White,
              textAlign = TextAlign.Center,
            )
          }

          HoldPhase.ARMING -> {
            val pct = (armingProgress * 100).toInt()
            Text(
              text = "ARMING STANDOFF · $pct%",
              style = MaterialTheme.typography.headlineSmall,
              color = palette.seamColor,
              textAlign = TextAlign.Center,
            )
            Text(
              text = "Don't lift your finger!",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.8f),
            )
          }

          HoldPhase.ACTIVE_HOLD -> {
            Text(
              text = if (isHolding) "HOLDING STEADY" else "RELEASED!",
              style = MaterialTheme.typography.titleLarge,
              color = accent.copy(alpha = 0.88f),
            )
            androidx.compose.animation.AnimatedVisibility(
              visible = bluffText != null,
              enter = scaleIn() + fadeIn(),
              exit = scaleOut() + fadeOut(),
            ) {
              Box(
                modifier =
                  Modifier
                    .padding(top = 8.dp)
                    .background(Color(0xFFEF4444), RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
              ) {
                Text(
                  text = bluffText ?: "",
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                )
              }
            }
          }

          HoldPhase.ROUND_OVER -> {
            Text(
              text = if (wonLastRound) "ROUND WON!" else reasonText ?: "YOU LET GO!",
              style = MaterialTheme.typography.headlineMedium,
              color = if (wonLastRound) accent else Color(0xFFEF4444),
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      Spacer(Modifier.height(8.dp))
    }
  }
}
