package com.example.ui.plumberdash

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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.PlumberDashPaletteId
import com.example.model.PlumberDashSettings
import com.example.plumberdash.PlatformKind
import com.example.plumberdash.PlumberDashEngine
import com.example.plumberdash.PlumberDashSnapshot
import com.example.plumberdash.PlumberLaneSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.sin

@Composable
fun PlumberDashArenaScreen(
  settings: PlumberDashSettings,
  snapshot: PlumberDashSnapshot,
  onJumpDown: (isP1: Boolean) -> Unit,
  onJumpUp: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.skyTop)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top P2 / CPU Runner Lane
      PlumberLaneView(
        label = oppLabel,
        accent = pal.p2Color,
        palette = pal,
        lane = snapshot.p2Lane,
        targetLevels = snapshot.targetLevels,
        isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        testTag = "plumber_p2_lane",
        onJumpDown = { onJumpDown(false) },
        onJumpUp = { onJumpUp(false) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )

      // Center Divider HUD & Pause
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.60f))
            .border(1.5.dp, pal.coinColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$oppLabel ${snapshot.p2Lane.levelsCleared}/${snapshot.targetLevels}",
          style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
          color = pal.p2Color,
        )
        Text(
          text = "TAP TO JUMP · TAP IN AIR TO SPIN",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = pal.coinColor,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "P1 ${snapshot.p1Lane.levelsCleared}/${snapshot.targetLevels}",
            style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
            color = pal.p1Color,
          )
          Spacer(Modifier.width(4.dp))
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("plumber_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
          }
        }
      }

      // Bottom P1 Runner Lane
      PlumberLaneView(
        label = "P1",
        accent = pal.p1Color,
        palette = pal,
        lane = snapshot.p1Lane,
        targetLevels = snapshot.targetLevels,
        isInteractive = true,
        rotated180 = false,
        testTag = "plumber_p1_lane",
        onJumpDown = { onJumpDown(true) },
        onJumpUp = { onJumpUp(true) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun PlumberLaneView(
  label: String,
  accent: Color,
  palette: PlumberDashPaletteId,
  lane: PlumberLaneSnapshot,
  targetLevels: Int,
  isInteractive: Boolean,
  rotated180: Boolean,
  testTag: String,
  onJumpDown: () -> Unit,
  onJumpUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val measurer = rememberTextMeasurer()

  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(18.dp))
        .border(2.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
  ) {
    Canvas(
      modifier =
        Modifier
          .fillMaxSize()
          .testTag(testTag)
          .pointerInput(isInteractive) {
            if (!isInteractive) return@pointerInput
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              onJumpDown()
              while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (!ch.pressed) {
                  onJumpUp()
                  break
                }
              }
            }
          },
    ) {
      val unit = size.height / PlumberDashEngine.VIEW_H
      val camX = lane.playerX - 0.55f

      // Sky gradient
      drawRect(Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)))

      // Parallax clouds
      for (i in 0..8) {
        val worldCloudX = i * 1.1f - (camX * 0.28f)
        val cx = ((worldCloudX % 3.2f) + 3.2f) % 3.2f * unit - 0.3f * unit
        val cy = (0.14f + (i % 3) * 0.08f) * unit
        drawCircle(Color.White.copy(alpha = 0.25f), 0.07f * unit, Offset(cx, cy))
        drawCircle(Color.White.copy(alpha = 0.25f), 0.055f * unit, Offset(cx - 0.05f * unit, cy + 0.015f * unit))
        drawCircle(Color.White.copy(alpha = 0.25f), 0.055f * unit, Offset(cx + 0.05f * unit, cy + 0.015f * unit))
      }

      // Parallax rolling hills
      for (i in 0..6) {
        val hx = (((i * 1.4f - camX * 0.45f) % 4.0f) + 4.0f) % 4.0f * unit - 0.4f * unit
        val hillPath = Path().apply {
          moveTo(hx - 0.32f * unit, PlumberDashEngine.GROUND_Y * unit)
          lineTo(hx, (PlumberDashEngine.GROUND_Y - 0.18f - (i % 2) * 0.06f) * unit)
          lineTo(hx + 0.32f * unit, PlumberDashEngine.GROUND_Y * unit)
          close()
        }
        drawPath(hillPath, palette.groundTop.copy(alpha = 0.28f))
      }

      fun sx(wx: Float): Float = (wx - camX) * unit
      fun sy(wy: Float): Float = wy * unit

      // Flagpole & Brick Castle at end of level
      val flagPx = sx(lane.flagX)
      if (flagPx > -0.5f * unit && flagPx < size.width + 0.5f * unit) {
        val poleBase = sy(PlumberDashEngine.GROUND_Y)
        val poleTop = sy(0.24f)
        drawLine(Color(0xFFE2E8F0), Offset(flagPx, poleBase), Offset(flagPx, poleTop), strokeWidth = 4.dp.toPx())
        drawCircle(palette.coinColor, 6.dp.toPx(), Offset(flagPx, poleTop))
        val pennant = Path().apply {
          moveTo(flagPx, poleTop + 4f)
          lineTo(flagPx - 0.16f * unit, poleTop + 0.06f * unit)
          lineTo(flagPx, poleTop + 0.12f * unit)
          close()
        }
        drawPath(pennant, accent)

        // Small brick castle behind flagpole
        val cx = flagPx + 0.16f * unit
        drawRect(palette.brickColor, Offset(cx, poleBase - 0.24f * unit), Size(0.26f * unit, 0.24f * unit))
        drawRect(Color(0xFF0F172A), Offset(cx + 0.09f * unit, poleBase - 0.12f * unit), Size(0.08f * unit, 0.12f * unit))
      }

      // Platforms: Ground, Green Pipes, Bricks, ?-Blocks
      for (p in lane.platforms) {
        val left = sx(p.x)
        val top = sy(p.y)
        val w = p.w * unit
        val h = p.h * unit
        if (left + w < -20f || left > size.width + 20f) continue
        when (p.kind) {
          PlatformKind.GROUND -> {
            drawRect(palette.groundDirt, Offset(left, top), Size(w, h))
            drawRect(palette.groundTop, Offset(left, top), Size(w, 0.038f * unit))
          }
          PlatformKind.PIPE -> {
            drawRect(palette.pipeColor, Offset(left, top), Size(w, h))
            drawRect(palette.pipeColor, Offset(left - 3.dp.toPx(), top), Size(w + 6.dp.toPx(), 0.042f * unit))
            drawRect(Color.Black.copy(alpha = 0.45f), Offset(left, top), Size(w, h), style = Stroke(1.5.dp.toPx()))
          }
          PlatformKind.BRICK -> {
            drawRect(palette.brickColor, Offset(left, top), Size(w, h))
            drawRect(Color.Black.copy(alpha = 0.4f), Offset(left, top), Size(w, h), style = Stroke(1.5.dp.toPx()))
          }
          PlatformKind.QUESTION_BLOCK -> {
            drawRect(palette.coinColor, Offset(left, top), Size(w, h))
            drawRect(Color(0xFF78350F), Offset(left, top), Size(w, h), style = Stroke(1.8.dp.toPx()))
            val qRes = measurer.measure("?", TextStyle(color = Color(0xFF78350F), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold))
            drawText(qRes, topLeft = Offset(left + w * 0.5f - qRes.size.width * 0.5f, top + h * 0.5f - qRes.size.height * 0.5f))
          }
          PlatformKind.USED_BLOCK -> {
            drawRect(Color(0xFF64748B), Offset(left, top), Size(w, h))
            drawRect(Color(0xFF1E293B), Offset(left, top), Size(w, h), style = Stroke(1.5.dp.toPx()))
          }
        }
      }

      // Coins
      for (c in lane.visibleCoins) {
        val cc = Offset(sx(c.x), sy(c.y))
        val r = 0.028f * unit
        drawCircle(palette.coinColor, r, cc)
        drawCircle(Color(0xFF78350F), r, cc, style = Stroke(1.5.dp.toPx()))
        drawLine(Color.White.copy(alpha = 0.7f), cc + Offset(0f, -r * 0.45f), cc + Offset(0f, r * 0.45f), strokeWidth = 1.5.dp.toPx())
      }

      // Stompable Mushroom Enemies
      for (e in lane.enemies) {
        val ex = sx(e.x)
        val ey = sy(e.y)
        val ew = e.w * unit
        val eh = e.h * unit
        // Dome cap + angry eyes + feet
        drawArc(
          color = Color(0xFF9A3412),
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(ex, ey),
          size = Size(ew, eh * 1.1f),
        )
        drawRect(Color(0xFFFDE68A), Offset(ex + ew * 0.25f, ey + eh * 0.55f), Size(ew * 0.5f, eh * 0.35f))
        drawCircle(Color.Black, ew * 0.09f, Offset(ex + ew * 0.36f, ey + eh * 0.38f))
        drawCircle(Color.Black, ew * 0.09f, Offset(ex + ew * 0.64f, ey + eh * 0.38f))
      }

      // Particles
      for (pt in lane.particles) {
        val c = if (pt.isGold) palette.coinColor else Color.White
        drawCircle(c.copy(alpha = pt.alpha), 3.5.dp.toPx(), Offset(sx(pt.x), sy(pt.y)))
      }

      // Mario-Style Plumber Runner Sprite!
      val px = sx(lane.playerX)
      val py = sy(lane.playerY)
      val pw = PlumberDashEngine.PLAYER_W * unit
      val ph = PlumberDashEngine.PLAYER_H * unit
      val blinkAlpha = if (lane.stumbleFlash > 0f && ((lane.stumbleFlash * 16f).toInt() % 2 == 0)) 0.35f else 1f
      val swing = if (lane.isGrounded) sin(lane.runCycle) * pw * 0.18f else pw * 0.22f

      if (lane.boostActive) {
        drawCircle(palette.coinColor.copy(alpha = 0.28f), ph * 0.72f, Offset(px + pw * 0.5f, py + ph * 0.5f))
      }

      // Animated boots
      drawCircle(Color(0xFF451A03).copy(alpha = blinkAlpha), pw * 0.18f, Offset(px + pw * 0.30f - swing, py + ph * 0.90f))
      drawCircle(Color(0xFF451A03).copy(alpha = blinkAlpha), pw * 0.18f, Offset(px + pw * 0.70f + swing, py + ph * 0.90f))
      // Overalls body
      drawRect(accent.copy(alpha = blinkAlpha), Offset(px + pw * 0.18f, py + ph * 0.44f), Size(pw * 0.64f, ph * 0.38f))
      // Face / Head
      drawCircle(Color(0xFFFED7AA).copy(alpha = blinkAlpha), pw * 0.32f, Offset(px + pw * 0.50f, py + ph * 0.30f))
      // Plumber Cap & Visor
      drawArc(
        color = accent.copy(alpha = blinkAlpha),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(px + pw * 0.14f, py),
        size = Size(pw * 0.72f, ph * 0.34f),
      )
      drawRect(accent.copy(alpha = blinkAlpha), Offset(px + pw * 0.48f, py + ph * 0.14f), Size(pw * 0.48f, ph * 0.08f))
      // Eye
      drawCircle(Color.Black.copy(alpha = blinkAlpha), pw * 0.06f, Offset(px + pw * 0.66f, py + ph * 0.28f))
    }

    // Lane HUD & Level Progress Pill
    Row(
      modifier =
        Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color.Black.copy(alpha = 0.60f))
          .padding(horizontal = 8.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = accent)
      Text("LVL ${lane.currentLevelNumber}/$targetLevels", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color.White)
      Text("COINS ${lane.coins}", style = MonoTabularStyle.copy(fontSize = 11.sp), color = palette.coinColor)
      Box(
        modifier =
          Modifier
            .width(56.dp)
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color.White.copy(alpha = 0.2f)),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth(lane.levelProgress.coerceIn(0.05f, 1f))
              .height(6.dp)
              .background(accent),
        )
      }
    }
  }
}
