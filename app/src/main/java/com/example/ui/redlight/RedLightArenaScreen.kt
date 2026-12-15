package com.example.ui.redlight

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.RedLightPaletteId
import com.example.model.RedLightSettings
import com.example.redlight.LightState
import com.example.redlight.RedLightSnapshot
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedRunnerSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.sin

@Composable
fun RedLightArenaScreen(
  settings: RedLightSettings,
  snapshot: RedLightSnapshot,
  onHoldChanged: (isP1: Boolean, held: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val lightColor =
    when (snapshot.lightState) {
      LightState.GREEN -> pal.greenColor
      LightState.AMBER -> pal.amberColor
      LightState.RED -> pal.redColor
      LightState.ROUND_OVER -> Color(0xFF94A3B8)
    }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.arenaBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 560.dp).padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Top P2 / CPU Zone (rotated 180° in 2P Local so top player faces their pad cleanly)
      SprintPadZone(
        playerLabel = oppLabel,
        roundsWon = snapshot.p2Rounds,
        targetRounds = settings.targetRounds,
        progress = snapshot.p2Progress,
        isHolding = snapshot.p2Holding,
        isStunned = snapshot.p2StunTimer > 0f,
        isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        accent = pal.p2Color,
        lightColor = lightColor,
        palette = pal,
        showPause = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        onPauseClick = onPauseClick,
        testTag = "rlgl_p2_pad",
        onHoldChanged = { held -> onHoldChanged(false, held) },
        modifier = Modifier.weight(0.27f).fillMaxWidth(),
      )

      // Center Sprint Field + Traffic Sentinel + Laser Beams
      Box(
        modifier =
          Modifier
            .weight(0.46f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(pal.trackBg)
            .border(2.5.dp, lightColor.copy(alpha = 0.78f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize().testTag("rlgl_field_canvas")) {
          val w = size.width
          val h = size.height

          // Start and Finish Lines (finish sits in the upper 18%, runners sprint bottom -> top or dual lanes)
          val finishY = h * 0.22f
          val startY = h * 0.88f
          val dash = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))

          // Lane dividers & progress lines (25%, 50%, 75%)
          for (pct in listOf(0.25f, 0.50f, 0.75f)) {
            val ly = startY - (startY - finishY) * pct
            drawLine(pal.lineColor.copy(alpha = 0.55f), Offset(w * 0.08f, ly), Offset(w * 0.92f, ly), 2f, pathEffect = dash)
          }
          drawLine(pal.lineColor, Offset(w * 0.5f, finishY), Offset(w * 0.5f, startY), 2.5f)

          // Checkered finish line
          val sq = 10.dp.toPx()
          val cols = ((w * 0.84f) / sq).toInt().coerceAtLeast(6)
          val fxStart = w * 0.08f
          for (i in 0 until cols) {
            val c1 = if (i % 2 == 0) Color.White else Color.Black
            val c2 = if (i % 2 == 0) Color.Black else Color.White
            drawRect(c1, Offset(fxStart + i * sq, finishY - sq * 0.5f), Size(sq, sq * 0.5f))
            drawRect(c2, Offset(fxStart + i * sq, finishY), Size(sq, sq * 0.5f))
          }

          // Spotter Sentinel / Giant Traffic Signal at top center
          val sentinelC = Offset(w * 0.5f, h * 0.11f)
          if (snapshot.lightState == LightState.RED) {
            // Sweeping crimson laser beams!
            val sweep = sin(snapshot.scanSweepPhase) * w * 0.36f
            drawLine(
              pal.redColor.copy(alpha = 0.35f),
              sentinelC,
              Offset(w * 0.28f + sweep * 0.4f, startY),
              strokeWidth = 18.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(
              pal.redColor.copy(alpha = 0.35f),
              sentinelC,
              Offset(w * 0.72f - sweep * 0.4f, startY),
              strokeWidth = 18.dp.toPx(),
              cap = StrokeCap.Round,
            )
            drawLine(pal.redColor, sentinelC, Offset(w * 0.28f + sweep * 0.4f, startY), strokeWidth = 3.dp.toPx())
            drawLine(pal.redColor, sentinelC, Offset(w * 0.72f - sweep * 0.4f, startY), strokeWidth = 3.dp.toPx())
          }

          // Sentinel signal housing
          drawCircle(Color.Black.copy(alpha = 0.75f), 26.dp.toPx(), sentinelC)
          drawCircle(lightColor, 20.dp.toPx(), sentinelC)
          drawCircle(Color.White.copy(alpha = 0.35f), 26.dp.toPx(), sentinelC, style = Stroke(3.dp.toPx()))

          // Runner 1 (Left lane) & Runner 2 (Right lane)
          fun drawRunner(laneX: Float, progress: Float, color: Color, caughtFlash: Float, stunned: Boolean, speed: Float, isP1: Boolean) {
            val ry = startY - (startY - finishY) * progress
            val rad = 16.dp.toPx()
            if (caughtFlash > 0f) {
              drawCircle(pal.redColor.copy(alpha = (caughtFlash * 0.8f).coerceIn(0f, 0.7f)), rad * 1.9f, Offset(laneX, ry))
            }
            if (speed > 0.02f) {
              drawLine(color.copy(alpha = 0.45f), Offset(laneX, ry + rad), Offset(laneX, ry + rad * 2.2f), 6.dp.toPx(), StrokeCap.Round)
            }
            if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
              val isRunning = speed > 0.015f && !stunned
              val spriteSize = rad * 2.95f
              val tilt =
                when {
                  stunned -> if (isP1) -14f else 14f
                  isRunning -> if (isP1) -6f else 6f
                  else -> 0f
                }
              drawAnimatedRunnerSprite(
                animSet = sprites.runner(artStyle, isP1),
                centerX = laneX,
                feetY = ry + rad * 1.15f,
                spriteSize = spriteSize,
                walkPhase = progress * 46f,
                isMoving = isRunning,
                isAirborne = stunned,
                facingLeft = !isP1,
                tiltDegrees = tilt,
                alpha = if (stunned) 0.62f else 1f,
              )
            } else {
              val bodyColor = if (stunned) Color(0xFF64748B) else color
              drawCircle(bodyColor, rad, Offset(laneX, ry))
              drawCircle(Color.White, rad, Offset(laneX, ry), style = Stroke(2.5.dp.toPx()))
            }
          }

          drawRunner(w * 0.28f, snapshot.p1Progress, pal.p1Color, snapshot.p1CaughtFlash, snapshot.p1StunTimer > 0f, snapshot.p1Speed, isP1 = true)
          drawRunner(w * 0.72f, snapshot.p2Progress, pal.p2Color, snapshot.p2CaughtFlash, snapshot.p2StunTimer > 0f, snapshot.p2Speed, isP1 = false)
        }

        // Top-left Round badge & Top-right Retro Art Switcher
        Text(
          text = "RND ${snapshot.roundNumber}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
          modifier =
            Modifier
              .align(Alignment.TopStart)
              .padding(10.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color.Black.copy(alpha = 0.55f))
              .padding(horizontal = 8.dp, vertical = 4.dp),
        )

        RetroArtToggleChip(
          accent = lightColor,
          modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
        )

        Box(
          modifier =
            Modifier
              .align(Alignment.BottomCenter)
              .padding(bottom = 8.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(Color.Black.copy(alpha = 0.72f))
              .border(1.dp, lightColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
              .padding(horizontal = 12.dp, vertical = 5.dp),
        ) {
          Text(
            text = snapshot.statusBanner,
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = lightColor,
          )
        }
      }

      // Bottom P1 Zone (always upright)
      SprintPadZone(
        playerLabel = "P1",
        roundsWon = snapshot.p1Rounds,
        targetRounds = settings.targetRounds,
        progress = snapshot.p1Progress,
        isHolding = snapshot.p1Holding,
        isStunned = snapshot.p1StunTimer > 0f,
        isInteractive = true,
        rotated180 = false,
        accent = pal.p1Color,
        lightColor = lightColor,
        palette = pal,
        showPause = true,
        onPauseClick = onPauseClick,
        testTag = "rlgl_p1_pad",
        onHoldChanged = { held -> onHoldChanged(true, held) },
        modifier = Modifier.weight(0.27f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun SprintPadZone(
  playerLabel: String,
  roundsWon: Int,
  targetRounds: Int,
  progress: Float,
  isHolding: Boolean,
  isStunned: Boolean,
  isInteractive: Boolean,
  rotated180: Boolean,
  accent: Color,
  lightColor: Color,
  palette: RedLightPaletteId,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  testTag: String,
  onHoldChanged: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg =
    when {
      isStunned -> palette.redColor.copy(alpha = 0.25f)
      isHolding -> accent.copy(alpha = 0.28f)
      else -> palette.trackBg
    }

  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(20.dp))
        .background(bg)
        .border(2.5.dp, if (isHolding) accent else accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
        .testTag(testTag)
        .pointerInput(isInteractive) {
          if (!isInteractive) return@pointerInput
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            onHoldChanged(true)
            while (true) {
              val ev = awaitPointerEvent()
              val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
              if (!ch.pressed) break
            }
            onHoldChanged(false)
          }
        }
        .padding(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(playerLabel, style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = accent)
        Text("ROUNDS $roundsWon/$targetRounds", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${(progress * 100).toInt()}%", style = ScoreboardDisplayStyle.copy(fontSize = 16.sp), color = accent)
        if (showPause) {
          IconButton(onClick = onPauseClick, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
          }
        }
      }
    }

    Column(
      modifier = Modifier.align(Alignment.Center).padding(top = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (isHolding) accent else lightColor.copy(alpha = 0.22f))
            .border(2.dp, if (isStunned) palette.redColor else accent, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text =
            when {
              isStunned -> "ZAP!"
              !isInteractive -> if (isHolding) "RUN" else "IDLE"
              isHolding -> "GO!"
              else -> "HOLD"
            },
          style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
          color = if (isHolding) Color.Black else Color.White,
        )
      }
      Spacer(Modifier.height(4.dp))
      Text(
        text =
          when {
            !isInteractive -> "CPU SPRINT TRACK"
            isHolding -> "RELEASE BEFORE RED LIGHT!"
            else -> "PRESS & HOLD TO SPRINT"
          },
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color(0xFFCBD5E1),
      )
    }
  }
}
