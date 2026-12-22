package com.example.ui.pong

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MatchScreen
import com.example.model.PongMode
import com.example.model.PongPaletteId
import com.example.model.PongSettings
import com.example.pong.PongEngine
import com.example.pong.PongPowerUpType
import com.example.pong.PongSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PongArenaScreen(
  settings: PongSettings,
  snapshot: PongSnapshot,
  screenState: MatchScreen,
  countdownText: String,
  onPaddleTarget: (Boolean, Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.mode == PongMode.TWO_PLAYER_LOCAL
  val isSolo = settings.mode == PongMode.SOLO_RALLY

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(listOf(palette.arenaTop, palette.arenaBottom, palette.arenaTop))
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Compact Glass HUD Bar
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.Black.copy(alpha = 0.56f))
          .border(1.2.dp, palette.courtLine.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
          .padding(horizontal = 12.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      if (isSolo) {
        Column {
          Text("SCORE", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
          Text(
            text = "${snapshot.soloPoints}",
            style = ScoreboardDisplayStyle.copy(fontSize = 22.sp),
            color = palette.goldAccent,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("RALLY ${snapshot.rallyCount}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = palette.p1Color)
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { idx ->
              Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = if (idx < snapshot.soloLives) palette.p2Color else Color.White.copy(alpha = 0.18f),
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "P1",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = palette.p1Color,
          )
          Text(
            text = "${snapshot.p1Score}",
            style = ScoreboardDisplayStyle.copy(fontSize = 24.sp),
            color = palette.p1Color,
          )
          Text(
            text = "–",
            style = ScoreboardDisplayStyle.copy(fontSize = 20.sp),
            color = Color.White.copy(alpha = 0.45f),
          )
          Text(
            text = "${snapshot.p2Score}",
            style = ScoreboardDisplayStyle.copy(fontSize = 24.sp),
            color = palette.p2Color,
          )
          Text(
            text = if (isTwoPlayer) "P2" else "CPU",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = palette.p2Color,
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "RALLY ${snapshot.rallyCount}",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = if (snapshot.rallyCount >= 6) palette.goldAccent else Color(0xFFE2E8F0),
          )
          Text(
            text = "FIRST TO ${settings.targetScore.points}",
            style = MonoTabularStyle.copy(fontSize = 9.sp),
            color = Color(0xFF94A3B8),
          )
        }
      }

      Box(
        modifier =
          Modifier
            .testTag("pong_pause_button")
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .clip(CircleShape)
            .background(palette.hudSurface)
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
            .clickable(onClick = onPauseClick),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Pause,
          contentDescription = stringResource(R.string.cd_pause_match),
          tint = Color.White,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    // Full-Height Interactive Neon Court
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .border(2.dp, palette.courtLine.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
          .pointerInput(isTwoPlayer) {
            awaitPointerEventScope {
              while (true) {
                val event = awaitPointerEvent()
                val w = size.width.toFloat().coerceAtLeast(1f)
                val h = size.height.toFloat().coerceAtLeast(1f)
                for (change in event.changes) {
                  if (change.pressed) {
                    val nx = (change.position.x / w).coerceIn(0f, 1f)
                    val ny = (change.position.y / h).coerceIn(0f, 1f)
                    if (isTwoPlayer && ny < 0.48f) {
                      onPaddleTarget(false, nx)
                    } else if (!isTwoPlayer || ny >= 0.52f) {
                      onPaddleTarget(true, nx)
                    }
                    change.consume()
                  }
                }
              }
            }
          },
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas

        val shakePx = snapshot.shakeAmount * 11f
        val shakeX = sin(snapshot.elapsedSec * 72f) * shakePx
        val shakeY = cos(snapshot.elapsedSec * 61f) * shakePx

        withTransform({ translate(left = shakeX, top = shakeY) }) {
          drawPongCourtBackground(palette, isSolo, snapshot)
          drawGoalShields(palette, snapshot)

          // Top Plasma Wall Target (Solo Rally) OR P2/CPU Paddle
          if (isSolo) {
            drawSoloTopWall(palette, snapshot)
          } else {
            drawNeonPaddle(
              centerX = snapshot.p2X * w,
              centerY = PongEngine.P2_Y * h,
              halfW = snapshot.p2HalfWidth * w,
              thickness = PongEngine.PADDLE_THICKNESS * h,
              color = palette.p2Color,
              hitFlash = snapshot.p2HitFlash,
              isWide = snapshot.p2WideSec > 0f,
            )
          }

          // Bottom P1 Paddle
          drawNeonPaddle(
            centerX = snapshot.p1X * w,
            centerY = PongEngine.P1_Y * h,
            halfW = snapshot.p1HalfWidth * w,
            thickness = PongEngine.PADDLE_THICKNESS * h,
            color = palette.p1Color,
            hitFlash = snapshot.p1HitFlash,
            isWide = snapshot.p1WideSec > 0f,
          )

          // Power-Up Orbs
          for (pu in snapshot.powerUps) {
            drawPowerUpOrb(pu, palette)
          }

          // Expanding Impact Rings
          for (ring in snapshot.rings) {
            val rc = colorForTag(ring.colorTag, palette)
            val maxR = w * 0.14f
            drawCircle(
              color = rc.copy(alpha = (1f - ring.progress) * 0.65f),
              radius = (0.2f + ring.progress * 0.8f) * maxR,
              center = Offset(ring.x * w, ring.y * h),
              style = Stroke(width = (1f - ring.progress) * 5f + 1.2f),
            )
          }

          // Spark Particles
          for (sp in snapshot.sparks) {
            val sc = colorForTag(sp.colorTag, palette)
            drawCircle(
              color = sc.copy(alpha = sp.lifeFrac * 0.92f),
              radius = (sp.radius * w).coerceAtLeast(2f),
              center = Offset(sp.x * w, sp.y * h),
            )
          }

          // Balls + Motion Trails
          for (ball in snapshot.balls) {
            val ballTint = lerp(palette.ballColor, palette.hotBallColor, ball.speedRatio)
            val rPx = (ball.radius * w).coerceAtLeast(6f)

            // Tapered neon trail
            val trailSize = ball.trail.size
            for (i in 0 until trailSize) {
              val pt = ball.trail[i]
              val frac = (i + 1).toFloat() / trailSize.coerceAtLeast(1)
              drawCircle(
                color = ballTint.copy(alpha = frac * frac * 0.42f),
                radius = rPx * (0.28f + frac * 0.68f),
                center = Offset(pt.x * w, pt.y * h),
              )
            }

            // Outer volumetric aura
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(ballTint.copy(alpha = 0.7f), ballTint.copy(alpha = 0.18f), Color.Transparent),
                  center = Offset(ball.x * w, ball.y * h),
                  radius = rPx * 2.5f,
                ),
              radius = rPx * 2.5f,
              center = Offset(ball.x * w, ball.y * h),
            )

            // Solid core + specular highlight
            drawCircle(
              color = ballTint,
              radius = rPx,
              center = Offset(ball.x * w, ball.y * h),
            )
            drawCircle(
              color = Color.White.copy(alpha = 0.9f),
              radius = rPx * 0.48f,
              center = Offset(ball.x * w - rPx * 0.22f, ball.y * h - rPx * 0.22f),
            )
          }
        }
      }

      // Power-Up Tag Badges Overlay (crisp vector typography centered on floating orbs)
      if (snapshot.powerUps.isNotEmpty()) {
        // Subtle status pill for active buffs in top-left/bottom-left
        if (snapshot.p1WideSec > 0f || snapshot.p1ShieldCharges > 0) {
          Row(
            modifier =
              Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (snapshot.p1WideSec > 0f) {
              BuffBadge("WIDE ${snapshot.p1WideSec.toInt()}s", palette.p1Color)
            }
            if (snapshot.p1ShieldCharges > 0) {
              BuffBadge("SHIELD ×${snapshot.p1ShieldCharges}", palette.goldAccent)
            }
          }
        }
        if (!isSolo && (snapshot.p2WideSec > 0f || snapshot.p2ShieldCharges > 0)) {
          Row(
            modifier =
              Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (snapshot.p2WideSec > 0f) {
              BuffBadge("WIDE ${snapshot.p2WideSec.toInt()}s", palette.p2Color)
            }
            if (snapshot.p2ShieldCharges > 0) {
              BuffBadge("SHIELD ×${snapshot.p2ShieldCharges}", palette.goldAccent)
            }
          }
        }
      }

      // Goal / Serve Flash Banner
      if (snapshot.goalBannerSec > 0f && snapshot.goalBannerText.isNotBlank()) {
        val bannerColor = if (snapshot.goalBannerByP1) palette.p1Color else palette.p2Color
        Box(
          modifier =
            Modifier
              .align(Alignment.Center)
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.78f))
              .border(1.8.dp, bannerColor, RoundedCornerShape(14.dp))
              .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
          Text(
            text = snapshot.goalBannerText,
            style = MaterialTheme.typography.titleLarge,
            color = bannerColor,
          )
        }
      }

      // Countdown Overlay
      if (screenState == MatchScreen.COUNTDOWN) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .background(Color.Black.copy(alpha = 0.45f)),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = countdownText,
              style = ScoreboardDisplayStyle.copy(fontSize = 68.sp),
              color = if (countdownText == "PLAY!") palette.goldAccent else palette.p1Color,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text =
                if (isTwoPlayer) "SLIDE TOP & BOTTOM HALVES TO MOVE PADDLES"
                else "SLIDE BOTTOM HALF TO MOVE YOUR PADDLE",
              style = MonoTabularStyle.copy(fontSize = 11.sp),
              color = Color(0xFFE2E8F0),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BuffBadge(text: String, color: Color) {
  Box(
    modifier =
      Modifier
        .clip(RoundedCornerShape(8.dp))
        .background(Color.Black.copy(alpha = 0.68f))
        .border(1.dp, color, RoundedCornerShape(8.dp))
        .padding(horizontal = 8.dp, vertical = 4.dp),
  ) {
    Text(text = text, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = color)
  }
}

private fun DrawScope.drawPongCourtBackground(
  palette: PongPaletteId,
  isSolo: Boolean,
  snapshot: PongSnapshot,
) {
  val w = size.width
  val h = size.height

  // Deep obsidian court glass gradient
  drawRect(
    brush =
      Brush.verticalGradient(
        colors = listOf(palette.arenaTop, palette.arenaBottom, palette.arenaTop)
      ),
  )

  // Subtle top/bottom player zone ambient glow
  drawRect(
    brush =
      Brush.verticalGradient(
        0.0f to palette.p2Color.copy(alpha = 0.14f),
        0.22f to Color.Transparent,
        0.78f to Color.Transparent,
        1.0f to palette.p1Color.copy(alpha = 0.14f),
      ),
  )

  // Subtle recessed cyber grid lines
  val gridColor = palette.courtLine.copy(alpha = 0.06f)
  val cols = 8
  val rows = 12
  for (i in 1 until cols) {
    val x = w * (i / cols.toFloat())
    drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
  }
  for (j in 1 until rows) {
    val y = h * (j / rows.toFloat())
    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
  }

  // Center dashed court divider & holographic emblem ring
  val midY = h * 0.5f
  drawLine(
    color = palette.courtLine.copy(alpha = 0.34f),
    start = Offset(14f, midY),
    end = Offset(w - 14f, midY),
    strokeWidth = 3f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f),
  )
  drawCircle(
    color = palette.courtLine.copy(alpha = 0.25f),
    radius = w * 0.16f,
    center = Offset(w * 0.5f, midY),
    style = Stroke(width = 2.5f),
  )
  drawCircle(
    color = palette.courtLine.copy(alpha = 0.12f),
    radius = w * 0.05f,
    center = Offset(w * 0.5f, midY),
  )

  // Subtle P1 & P2 slide rail tracks
  drawLine(
    color = palette.p1Color.copy(alpha = 0.20f),
    start = Offset(w * 0.08f, PongEngine.P1_Y * h),
    end = Offset(w * 0.92f, PongEngine.P1_Y * h),
    strokeWidth = 4f,
    cap = StrokeCap.Round,
  )
  if (!isSolo) {
    drawLine(
      color = palette.p2Color.copy(alpha = 0.20f),
      start = Offset(w * 0.08f, PongEngine.P2_Y * h),
      end = Offset(w * 0.92f, PongEngine.P2_Y * h),
      strokeWidth = 4f,
      cap = StrokeCap.Round,
    )
  }

  // Serve direction pulsing guide when paused before serve
  if (snapshot.servePauseSec > 0f) {
    val dir = if (snapshot.serveForP1) 1f else -1f
    val c = if (snapshot.serveForP1) palette.p1Color else palette.p2Color
    drawLine(
      color = c.copy(alpha = 0.55f),
      start = Offset(w * 0.5f, midY),
      end = Offset(w * 0.5f, midY + dir * h * 0.09f),
      strokeWidth = 5f,
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawSoloTopWall(palette: PongPaletteId, snapshot: PongSnapshot) {
  val w = size.width
  val h = size.height
  val wallY = 0.065f * h

  // Full energized plasma wall
  drawRect(
    brush =
      Brush.verticalGradient(
        listOf(palette.courtLine.copy(alpha = 0.35f), palette.courtLine.copy(alpha = 0.06f))
      ),
    topLeft = Offset(0f, 0f),
    size = Size(w, wallY),
  )
  drawLine(
    color = palette.courtLine.copy(alpha = 0.85f),
    start = Offset(0f, wallY),
    end = Offset(w, wallY),
    strokeWidth = 5f,
  )

  // Moving +50 Gold Bonus Bumper Segment
  val target = snapshot.soloWallTarget ?: return
  val left = (target.x - target.halfWidth) * w
  val width = target.halfWidth * 2f * w
  val glowColor = lerp(palette.goldAccent, Color.White, target.hitFlash)
  drawRoundRect(
    color = glowColor.copy(alpha = 0.35f),
    topLeft = Offset(left - 6f, wallY - 14f),
    size = Size(width + 12f, 24f),
    cornerRadius = CornerRadius(12f, 12f),
  )
  drawRoundRect(
    color = glowColor,
    topLeft = Offset(left, wallY - 8f),
    size = Size(width, 14f),
    cornerRadius = CornerRadius(8f, 8f),
  )
}

private fun DrawScope.drawGoalShields(palette: PongPaletteId, snapshot: PongSnapshot) {
  val w = size.width
  val h = size.height
  if (snapshot.p1ShieldCharges > 0) {
    val y = h * 0.982f
    drawLine(
      color = palette.goldAccent.copy(alpha = 0.85f),
      start = Offset(12f, y),
      end = Offset(w - 12f, y),
      strokeWidth = 7f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = Color.White.copy(alpha = 0.8f),
      start = Offset(18f, y),
      end = Offset(w - 18f, y),
      strokeWidth = 2.5f,
      cap = StrokeCap.Round,
    )
  }
  if (snapshot.p2ShieldCharges > 0) {
    val y = h * 0.018f
    drawLine(
      color = palette.goldAccent.copy(alpha = 0.85f),
      start = Offset(12f, y),
      end = Offset(w - 12f, y),
      strokeWidth = 7f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = Color.White.copy(alpha = 0.8f),
      start = Offset(18f, y),
      end = Offset(w - 18f, y),
      strokeWidth = 2.5f,
      cap = StrokeCap.Round,
    )
  }
}

private fun DrawScope.drawNeonPaddle(
  centerX: Float,
  centerY: Float,
  halfW: Float,
  thickness: Float,
  color: Color,
  hitFlash: Float,
  isWide: Boolean,
) {
  val left = centerX - halfW
  val top = centerY - thickness * 0.5f
  val width = halfW * 2f
  val radius = thickness * 0.5f
  val activeTint = lerp(color, Color.White, hitFlash * 0.65f)

  // Outer neon aura glow
  drawRoundRect(
    color = activeTint.copy(alpha = 0.28f + hitFlash * 0.35f),
    topLeft = Offset(left - 8f, top - 8f),
    size = Size(width + 16f, thickness + 16f),
    cornerRadius = CornerRadius(radius + 8f, radius + 8f),
  )

  // Metallic beveled paddle body
  drawRoundRect(
    brush =
      Brush.verticalGradient(
        colors = listOf(lerp(activeTint, Color.White, 0.35f), activeTint, lerp(activeTint, Color.Black, 0.32f)),
        startY = top,
        endY = top + thickness,
      ),
    topLeft = Offset(left, top),
    size = Size(width, thickness),
    cornerRadius = CornerRadius(radius, radius),
  )

  // Crisp top specular glass sheen
  drawRoundRect(
    color = Color.White.copy(alpha = 0.52f),
    topLeft = Offset(left + radius * 0.6f, top + 2.5f),
    size = Size((width - radius * 1.2f).coerceAtLeast(4f), thickness * 0.28f),
    cornerRadius = CornerRadius(radius * 0.4f, radius * 0.4f),
  )

  // Center core grip notch + wide-buff end caps
  drawCircle(
    color = Color.White.copy(alpha = 0.85f),
    radius = (thickness * 0.19f).coerceAtLeast(2.5f),
    center = Offset(centerX, centerY),
  )
  if (isWide) {
    drawCircle(color = Color.White, radius = 3.5f, center = Offset(left + radius, centerY))
    drawCircle(color = Color.White, radius = 3.5f, center = Offset(left + width - radius, centerY))
  }
}

private fun DrawScope.drawPowerUpOrb(
  pu: com.example.pong.PongPowerUpSnapshot,
  palette: PongPaletteId,
) {
  val cx = pu.x * size.width
  val cy = pu.y * size.height
  val r = pu.radius * size.width
  val orbColor =
    when (pu.type) {
      PongPowerUpType.WIDE_PADDLE -> palette.p1Color
      PongPowerUpType.HYPER_BALL -> palette.p2Color
      PongPowerUpType.MULTI_BALL -> palette.goldAccent
      PongPowerUpType.GOAL_SHIELD -> Color(0xFF34D399)
    }
  val pulse = 1f + sin(pu.pulsePhase) * 0.12f

  // Outer rotating halo
  drawCircle(
    color = orbColor.copy(alpha = 0.24f),
    radius = r * 1.38f * pulse,
    center = Offset(cx, cy),
  )
  drawCircle(
    color = orbColor.copy(alpha = 0.90f),
    radius = r * 0.95f,
    center = Offset(cx, cy),
    style = Stroke(width = 3.5f),
  )
  drawCircle(
    brush =
      Brush.radialGradient(
        listOf(Color.White.copy(alpha = 0.85f), orbColor.copy(alpha = 0.65f), orbColor.copy(alpha = 0.2f)),
        center = Offset(cx, cy),
        radius = r * 0.9f,
      ),
    radius = r * 0.78f,
    center = Offset(cx, cy),
  )

  // Distinct geometric glyph inside orb so player recognizes power-up at a glance
  when (pu.type) {
    PongPowerUpType.WIDE_PADDLE -> {
      drawLine(Color.Black, Offset(cx - r * 0.45f, cy), Offset(cx + r * 0.45f, cy), strokeWidth = 4.5f, cap = StrokeCap.Round)
    }
    PongPowerUpType.HYPER_BALL -> {
      drawCircle(Color.Black, radius = r * 0.28f, center = Offset(cx, cy))
      drawCircle(Color.White, radius = r * 0.14f, center = Offset(cx, cy))
    }
    PongPowerUpType.MULTI_BALL -> {
      drawCircle(Color.Black, radius = r * 0.20f, center = Offset(cx - r * 0.22f, cy))
      drawCircle(Color.Black, radius = r * 0.20f, center = Offset(cx + r * 0.22f, cy))
    }
    PongPowerUpType.GOAL_SHIELD -> {
      drawCircle(Color.Black, radius = r * 0.34f, center = Offset(cx, cy), style = Stroke(width = 3.8f))
    }
  }
}

private fun colorForTag(tag: Int, palette: PongPaletteId): Color =
  when (tag) {
    1 -> palette.p1Color
    2 -> palette.p2Color
    3 -> palette.goldAccent
    else -> palette.ballColor
  }
