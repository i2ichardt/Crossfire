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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.PlumberArtStyle
import com.example.model.PlumberDashPaletteId
import com.example.model.PlumberDashSettings
import com.example.plumberdash.PlatformKind
import com.example.plumberdash.PlumberDashEngine
import com.example.plumberdash.PlumberDashSnapshot
import com.example.plumberdash.PlumberLaneSnapshot
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedRunnerSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.retro.toSpriteArtStyle
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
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
  val sprites = rememberRetroSpriteAtlas()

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
        isP1 = false,
        accent = pal.p2Color,
        palette = pal,
        artStyle = settings.artStyle,
        sprites = sprites,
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
            .background(Color.Black.copy(alpha = 0.65f))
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "TAP TO JUMP · TAP AIR TO SPIN",
            style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = pal.coinColor,
          )
          Text(
            text = "${settings.artStyle.displayName.uppercase()} MODE",
            style = MonoTabularStyle.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
            color = Color(0xFF94A3B8),
          )
        }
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
        isP1 = true,
        accent = pal.p1Color,
        palette = pal,
        artStyle = settings.artStyle,
        sprites = sprites,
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
  isP1: Boolean,
  accent: Color,
  palette: PlumberDashPaletteId,
  artStyle: PlumberArtStyle,
  sprites: RetroSpriteAtlas,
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
      val pxStep = (unit * 0.012f).coerceAtLeast(2f)

      fun sx(wx: Float): Float = (wx - camX) * unit
      fun sy(wy: Float): Float = wy * unit

      // 1. Sky & Parallax Backdrop
      drawRetroBackdrop(palette, artStyle, unit, camX, pxStep)

      // 2. Flagpole & Brick Castle at end of level
      val flagPx = sx(lane.flagX)
      if (flagPx > -0.5f * unit && flagPx < size.width + 0.5f * unit) {
        drawFlagpoleAndCastle(
          flagPx = flagPx,
          poleBase = sy(PlumberDashEngine.GROUND_Y),
          poleTop = sy(0.24f),
          unit = unit,
          palette = palette,
          accent = accent,
          artStyle = artStyle,
          pxStep = pxStep,
        )
      }

      // 3. Platforms: Ground, Warp Pipes, Bricks, ?-Blocks
      for (p in lane.platforms) {
        val left = sx(p.x)
        val top = sy(p.y)
        val w = p.w * unit
        val h = p.h * unit
        if (left + w < -20f || left > size.width + 20f) continue
        drawStyledPlatform(
          kind = p.kind,
          left = left,
          top = top,
          w = w,
          h = h,
          unit = unit,
          palette = palette,
          artStyle = artStyle,
          pxStep = pxStep,
          measurer = measurer,
        )
      }

      // 4. Coins
      for (c in lane.visibleCoins) {
        val cc = Offset(sx(c.x), sy(c.y))
        drawStyledCoin(cc, unit, palette, artStyle, lane.runCycle, pxStep)
      }

      // 5. Stompable Mushroom Enemies
      for (e in lane.enemies) {
        val ex = sx(e.x)
        val ey = sy(e.y)
        val ew = e.w * unit
        val eh = e.h * unit
        if (ex + ew < -20f || ex > size.width + 20f) continue
        drawStyledEnemy(
          ex = ex,
          ey = ey,
          ew = ew,
          eh = eh,
          artStyle = artStyle,
          sprites = sprites,
          waddlePhase = lane.runCycle * 1.15f + e.x * 4f,
        )
      }

      // 6. Particles
      for (pt in lane.particles) {
        val c = if (pt.isGold) palette.coinColor else Color.White
        if (artStyle == PlumberArtStyle.VECTOR_CLASSIC) {
          drawCircle(c.copy(alpha = pt.alpha), 3.5.dp.toPx(), Offset(sx(pt.x), sy(pt.y)))
        } else {
          val s = if (artStyle == PlumberArtStyle.PIXEL_8BIT) pxStep * 2.2f else pxStep * 1.8f
          drawRect(c.copy(alpha = pt.alpha), Offset(sx(pt.x) - s * 0.5f, sy(pt.y) - s * 0.5f), Size(s, s))
        }
      }

      // 7. Runner Hero
      val px = sx(lane.playerX)
      val py = sy(lane.playerY)
      val pw = PlumberDashEngine.PLAYER_W * unit
      val ph = PlumberDashEngine.PLAYER_H * unit
      val blinkAlpha = if (lane.stumbleFlash > 0f && ((lane.stumbleFlash * 16f).toInt() % 2 == 0)) 0.35f else 1f

      if (lane.boostActive) {
        val auraCenter = Offset(px + pw * 0.5f, py + ph * 0.5f)
        if (artStyle == PlumberArtStyle.PIXEL_8BIT) {
          val box = ph * 1.15f
          drawRect(
            palette.coinColor.copy(alpha = 0.25f),
            Offset(auraCenter.x - box * 0.5f, auraCenter.y - box * 0.5f),
            Size(box, box),
          )
        } else {
          drawCircle(palette.coinColor.copy(alpha = 0.28f), ph * 0.72f, auraCenter)
        }
      }

      when (artStyle) {
        PlumberArtStyle.VECTOR_CLASSIC -> {
          drawVectorRunner(px, py, pw, ph, accent, lane, blinkAlpha)
        }
        PlumberArtStyle.PIXEL_8BIT, PlumberArtStyle.PIXEL_16BIT -> {
          val animSet = sprites.runner(artStyle.toSpriteArtStyle(), isP1)
          val drawSize = ph * if (artStyle == PlumberArtStyle.PIXEL_16BIT) 1.40f else 1.36f
          val tiltDeg =
            when {
              lane.isGrounded -> sin(lane.runCycle) * 3.5f
              lane.playerVy < -0.15f -> -9f
              else -> 6f
            }
          drawAnimatedRunnerSprite(
            animSet = animSet,
            centerX = px + pw * 0.5f,
            feetY = py + ph + ph * 0.04f,
            spriteSize = drawSize,
            walkPhase = lane.runCycle,
            isMoving = true,
            isAirborne = !lane.isGrounded,
            facingLeft = false,
            tiltDegrees = tiltDeg,
            alpha = blinkAlpha,
            drawShadow = true,
          )
        }
      }
    }

    // Lane HUD & Level Progress Pill
    Row(
      modifier =
        Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color.Black.copy(alpha = 0.62f))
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

private fun DrawScope.drawRetroBackdrop(
  palette: PlumberDashPaletteId,
  artStyle: PlumberArtStyle,
  unit: Float,
  camX: Float,
  pxStep: Float,
) {
  when (artStyle) {
    PlumberArtStyle.VECTOR_CLASSIC -> {
      drawRect(Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)))
      for (i in 0..8) {
        val worldCloudX = i * 1.1f - (camX * 0.28f)
        val cx = ((worldCloudX % 3.2f) + 3.2f) % 3.2f * unit - 0.3f * unit
        val cy = (0.14f + (i % 3) * 0.08f) * unit
        drawCircle(Color.White.copy(alpha = 0.25f), 0.07f * unit, Offset(cx, cy))
        drawCircle(Color.White.copy(alpha = 0.25f), 0.055f * unit, Offset(cx - 0.05f * unit, cy + 0.015f * unit))
        drawCircle(Color.White.copy(alpha = 0.25f), 0.055f * unit, Offset(cx + 0.05f * unit, cy + 0.015f * unit))
      }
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
    }
    PlumberArtStyle.PIXEL_8BIT -> {
      // Flat classic NES sky band (two crisp horizontal color bands)
      drawRect(palette.skyTop, Offset.Zero, Size(size.width, size.height * 0.42f))
      drawRect(palette.skyBottom, Offset(0f, size.height * 0.42f), Size(size.width, size.height * 0.58f))

      // Blocky 8-bit pixel clouds with dark pixel outline
      for (i in 0..7) {
        val worldCloudX = i * 1.2f - (camX * 0.25f)
        val cx = ((worldCloudX % 3.4f) + 3.4f) % 3.4f * unit - 0.3f * unit
        val cy = (0.14f + (i % 3) * 0.09f) * unit
        val bw = pxStep * 14f
        val bh = pxStep * 4.5f
        drawRect(Color.Black.copy(alpha = 0.45f), Offset(cx - bw * 0.5f - pxStep, cy - pxStep), Size(bw + pxStep * 2f, bh + pxStep * 2f))
        drawRect(Color.White.copy(alpha = 0.85f), Offset(cx - bw * 0.5f, cy), Size(bw, bh))
        drawRect(Color.White.copy(alpha = 0.85f), Offset(cx - bw * 0.28f, cy - bh * 0.65f), Size(bw * 0.56f, bh * 0.7f))
        drawRect(Color(0xFFBFDBFE).copy(alpha = 0.7f), Offset(cx - bw * 0.5f, cy + bh * 0.65f), Size(bw, bh * 0.35f))
      }

      // Stepped 8-bit terraced pixel hills
      val groundY = PlumberDashEngine.GROUND_Y * unit
      for (i in 0..6) {
        val hx = (((i * 1.35f - camX * 0.42f) % 4.0f) + 4.0f) % 4.0f * unit - 0.4f * unit
        val steps = if (i % 2 == 0) 4 else 5
        val stepH = 0.042f * unit
        for (s in 0 until steps) {
          val w = (steps - s) * 0.14f * unit
          val y = groundY - (s + 1) * stepH
          drawRect(Color.Black.copy(alpha = 0.35f), Offset(hx - w * 0.5f - 2f, y - 2f), Size(w + 4f, stepH + 2f))
          drawRect(palette.groundTop.copy(alpha = 0.48f), Offset(hx - w * 0.5f, y), Size(w, stepH))
        }
      }
    }
    PlumberArtStyle.PIXEL_16BIT -> {
      // Rich SNES multi-stop sky with stepped pixel sunset/horizon bands
      drawRect(
        Brush.verticalGradient(
          listOf(
            palette.skyTop,
            palette.skyBottom,
            palette.skyBottom.copy(alpha = 0.85f),
          ),
        ),
      )
      // Far mountain silhouettes (slow parallax)
      val groundY = PlumberDashEngine.GROUND_Y * unit
      for (i in 0..5) {
        val mx = (((i * 1.75f - camX * 0.18f) % 4.8f) + 4.8f) % 4.8f * unit - 0.6f * unit
        val mh = (0.30f + (i % 2) * 0.08f) * unit
        val mw = 0.65f * unit
        val mtPath = Path().apply {
          moveTo(mx - mw * 0.5f, groundY)
          lineTo(mx - mw * 0.14f, groundY - mh * 0.82f)
          lineTo(mx, groundY - mh)
          lineTo(mx + mw * 0.16f, groundY - mh * 0.80f)
          lineTo(mx + mw * 0.5f, groundY)
          close()
        }
        drawPath(mtPath, palette.skyTop.copy(alpha = 0.42f))
      }

      // Layered 16-bit shaded pixel clouds
      for (i in 0..7) {
        val worldCloudX = i * 1.15f - (camX * 0.28f)
        val cx = ((worldCloudX % 3.4f) + 3.4f) % 3.4f * unit - 0.3f * unit
        val cy = (0.13f + (i % 3) * 0.085f) * unit
        val w = 0.22f * unit
        val h = 0.055f * unit
        drawRect(Color(0xFF93C5FD).copy(alpha = 0.42f), Offset(cx - w * 0.5f, cy + h * 0.45f), Size(w, h * 0.55f))
        drawRect(Color.White.copy(alpha = 0.62f), Offset(cx - w * 0.45f, cy), Size(w * 0.9f, h * 0.65f))
        drawRect(Color.White.copy(alpha = 0.72f), Offset(cx - w * 0.25f, cy - h * 0.52f), Size(w * 0.52f, h * 0.60f))
      }

      // Mid-ground 16-bit lush domed hills with highlight stripe & dotted texture
      for (i in 0..6) {
        val hx = (((i * 1.38f - camX * 0.46f) % 4.0f) + 4.0f) % 4.0f * unit - 0.4f * unit
        val hw = 0.56f * unit
        val hh = (0.20f + (i % 2) * 0.07f) * unit
        drawArc(
          color = palette.groundTop.copy(alpha = 0.42f),
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = true,
          topLeft = Offset(hx - hw * 0.5f, groundY - hh),
          size = Size(hw, hh * 2f),
        )
        drawArc(
          color = Color.White.copy(alpha = 0.16f),
          startAngle = 200f,
          sweepAngle = 70f,
          useCenter = false,
          topLeft = Offset(hx - hw * 0.44f, groundY - hh * 0.92f),
          size = Size(hw * 0.88f, hh * 1.84f),
          style = Stroke(pxStep * 1.2f),
        )
      }
    }
  }
}

private fun DrawScope.drawFlagpoleAndCastle(
  flagPx: Float,
  poleBase: Float,
  poleTop: Float,
  unit: Float,
  palette: PlumberDashPaletteId,
  accent: Color,
  artStyle: PlumberArtStyle,
  pxStep: Float,
) {
  val poleWidth = if (artStyle == PlumberArtStyle.VECTOR_CLASSIC) 4.dp.toPx() else pxStep * 2.2f
  drawLine(Color(0xFFE2E8F0), Offset(flagPx, poleBase), Offset(flagPx, poleTop), strokeWidth = poleWidth)
  if (artStyle != PlumberArtStyle.VECTOR_CLASSIC) {
    drawLine(Color.White, Offset(flagPx - poleWidth * 0.25f, poleBase), Offset(flagPx - poleWidth * 0.25f, poleTop), strokeWidth = pxStep * 0.7f)
  }
  drawCircle(palette.coinColor, 6.dp.toPx(), Offset(flagPx, poleTop))
  val pennant = Path().apply {
    moveTo(flagPx, poleTop + 4f)
    lineTo(flagPx - 0.17f * unit, poleTop + 0.06f * unit)
    lineTo(flagPx, poleTop + 0.12f * unit)
    close()
  }
  drawPath(pennant, accent)

  // Brick castle behind flagpole
  val cx = flagPx + 0.16f * unit
  val cw = 0.28f * unit
  val ch = 0.26f * unit
  drawRect(palette.brickColor, Offset(cx, poleBase - ch), Size(cw, ch))
  if (artStyle != PlumberArtStyle.VECTOR_CLASSIC) {
    // Battlements on top
    val merlonW = cw / 5f
    val merlonH = 0.045f * unit
    for (m in 0 until 5 step 2) {
      drawRect(palette.brickColor, Offset(cx + m * merlonW, poleBase - ch - merlonH), Size(merlonW, merlonH))
      drawRect(Color.Black.copy(alpha = 0.55f), Offset(cx + m * merlonW, poleBase - ch - merlonH), Size(merlonW, merlonH), style = Stroke(1.2.dp.toPx()))
    }
    drawRect(Color.Black.copy(alpha = 0.6f), Offset(cx, poleBase - ch), Size(cw, ch), style = Stroke(1.6.dp.toPx()))
  }
  drawRect(Color(0xFF0F172A), Offset(cx + cw * 0.34f, poleBase - ch * 0.52f), Size(cw * 0.32f, ch * 0.52f))
}

private fun DrawScope.drawStyledPlatform(
  kind: PlatformKind,
  left: Float,
  top: Float,
  w: Float,
  h: Float,
  unit: Float,
  palette: PlumberDashPaletteId,
  artStyle: PlumberArtStyle,
  pxStep: Float,
  measurer: TextMeasurer,
) {
  if (artStyle == PlumberArtStyle.VECTOR_CLASSIC) {
    when (kind) {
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
    return
  }

  val is16 = artStyle == PlumberArtStyle.PIXEL_16BIT
  val outline = Color(0xFF0F172A)
  val borderW = if (is16) 1.5.dp.toPx() else 2.dp.toPx()

  when (kind) {
    PlatformKind.GROUND -> {
      drawRect(palette.groundDirt, Offset(left, top), Size(w, h))
      val tile = (0.095f * unit).coerceAtLeast(16f)
      val grassH = 0.044f * unit
      drawRect(palette.groundTop, Offset(left, top), Size(w, grassH))
      // Crisp top highlight on turf
      drawRect(Color.White.copy(alpha = if (is16) 0.34f else 0.24f), Offset(left, top), Size(w, pxStep * 1.4f))
      drawLine(outline, Offset(left, top + grassH), Offset(left + w, top + grassH), strokeWidth = borderW)

      // Pixel block / cobblestone pattern in soil
      var tx = left
      var colIdx = 0
      while (tx < left + w - 2f) {
        val segW = minOf(tile, left + w - tx)
        if (is16) {
          // Scalloped 16-bit grass overhang tufts + dappled pebbles
          if (colIdx % 2 == 0) {
            drawRect(palette.groundTop, Offset(tx + segW * 0.18f, top + grassH), Size(segW * 0.55f, pxStep * 1.8f))
          }
          drawRect(Color.White.copy(alpha = 0.12f), Offset(tx + pxStep * 1.5f, top + grassH + pxStep * 3f), Size(segW * 0.35f, pxStep * 1.5f))
          drawRect(Color.Black.copy(alpha = 0.22f), Offset(tx + segW * 0.5f, top + grassH + pxStep * 7f), Size(segW * 0.30f, pxStep * 1.8f))
        } else {
          // 8-bit tiled brick soil grid
          drawLine(Color.Black.copy(alpha = 0.38f), Offset(tx, top + grassH), Offset(tx, top + h), strokeWidth = pxStep * 0.8f)
          val rowY = top + grassH + tile * 0.65f
          if (rowY < top + h) {
            drawLine(Color.Black.copy(alpha = 0.38f), Offset(tx, rowY), Offset(tx + segW, rowY), strokeWidth = pxStep * 0.8f)
          }
        }
        tx += tile
        colIdx++
      }
      drawRect(outline, Offset(left, top), Size(w, h), style = Stroke(borderW))
    }

    PlatformKind.PIPE -> {
      val rimExtra = 4.dp.toPx()
      val rimH = 0.048f * unit
      // Main shaft
      drawRect(palette.pipeColor, Offset(left, top), Size(w, h))
      if (is16) {
        // 16-bit cylindrical glossy bands
        drawRect(Color.White.copy(alpha = 0.38f), Offset(left + w * 0.14f, top), Size(w * 0.16f, h))
        drawRect(Color.White.copy(alpha = 0.18f), Offset(left + w * 0.34f, top), Size(w * 0.08f, h))
        drawRect(Color.Black.copy(alpha = 0.28f), Offset(left + w * 0.72f, top), Size(w * 0.28f, h))
      } else {
        // 8-bit sharp highlight stripe & dark edge
        drawRect(Color.White.copy(alpha = 0.32f), Offset(left + w * 0.16f, top), Size(w * 0.14f, h))
        drawRect(Color.Black.copy(alpha = 0.30f), Offset(left + w * 0.78f, top), Size(w * 0.22f, h))
      }
      drawRect(outline, Offset(left, top), Size(w, h), style = Stroke(borderW))

      // Pipe rim collar
      val rx = left - rimExtra
      val rw = w + rimExtra * 2f
      drawRect(palette.pipeColor, Offset(rx, top), Size(rw, rimH))
      drawRect(Color.White.copy(alpha = if (is16) 0.42f else 0.32f), Offset(rx + rw * 0.14f, top), Size(rw * 0.16f, rimH))
      drawRect(Color.Black.copy(alpha = 0.28f), Offset(rx + rw * 0.76f, top), Size(rw * 0.24f, rimH))
      drawRect(outline, Offset(rx, top), Size(rw, rimH), style = Stroke(borderW))
    }

    PlatformKind.BRICK -> {
      drawRect(palette.brickColor, Offset(left, top), Size(w, h))
      // Top bevel highlight + bottom shadow
      drawRect(Color.White.copy(alpha = if (is16) 0.32f else 0.20f), Offset(left, top), Size(w, pxStep * 1.4f))
      drawRect(Color.Black.copy(alpha = 0.28f), Offset(left, top + h - pxStep * 1.5f), Size(w, pxStep * 1.5f))
      // Masonry mortar lines (horizontal midpoint + staggered vertical joints)
      val midY = top + h * 0.5f
      drawLine(outline.copy(alpha = 0.65f), Offset(left, midY), Offset(left + w, midY), strokeWidth = pxStep * 0.8f)
      val brickW = (h * 0.9f).coerceAtLeast(12f)
      var bx = left + brickW * 0.5f
      while (bx < left + w - 4f) {
        drawLine(outline.copy(alpha = 0.65f), Offset(bx, top), Offset(bx, midY), strokeWidth = pxStep * 0.8f)
        val bx2 = bx + brickW * 0.5f
        if (bx2 < left + w - 2f) {
          drawLine(outline.copy(alpha = 0.65f), Offset(bx2, midY), Offset(bx2, top + h), strokeWidth = pxStep * 0.8f)
        }
        bx += brickW
      }
      drawRect(outline, Offset(left, top), Size(w, h), style = Stroke(borderW))
    }

    PlatformKind.QUESTION_BLOCK -> {
      drawRect(palette.coinColor, Offset(left, top), Size(w, h))
      // Beveled golden frame
      drawRect(Color.White.copy(alpha = if (is16) 0.48f else 0.30f), Offset(left, top), Size(w, pxStep * 1.5f))
      drawRect(Color.White.copy(alpha = if (is16) 0.38f else 0.22f), Offset(left, top), Size(pxStep * 1.5f, h))
      drawRect(Color(0xFFB45309).copy(alpha = 0.65f), Offset(left, top + h - pxStep * 1.6f), Size(w, pxStep * 1.6f))
      drawRect(Color(0xFFB45309).copy(alpha = 0.65f), Offset(left + w - pxStep * 1.6f, top), Size(pxStep * 1.6f, h))
      // 4 iconic corner rivets
      val rInset = pxStep * 2.0f
      val rSize = pxStep * 1.3f
      val rivetCol = Color(0xFF78350F)
      drawRect(rivetCol, Offset(left + rInset, top + rInset), Size(rSize, rSize))
      drawRect(rivetCol, Offset(left + w - rInset - rSize, top + rInset), Size(rSize, rSize))
      drawRect(rivetCol, Offset(left + rInset, top + h - rInset - rSize), Size(rSize, rSize))
      drawRect(rivetCol, Offset(left + w - rInset - rSize, top + h - rInset - rSize), Size(rSize, rSize))

      // Drop-shadowed '?' emblem
      val qShadow = measurer.measure("?", TextStyle(color = Color(0xFF451A03), fontSize = 11.sp, fontWeight = FontWeight.Black))
      val qTop = measurer.measure("?", TextStyle(color = if (is16) Color.White else Color(0xFF78350F), fontSize = 11.sp, fontWeight = FontWeight.Black))
      val qx = left + w * 0.5f - qTop.size.width * 0.5f
      val qy = top + h * 0.5f - qTop.size.height * 0.5f
      drawText(qShadow, topLeft = Offset(qx + pxStep * 0.7f, qy + pxStep * 0.7f))
      drawText(qTop, topLeft = Offset(qx, qy))
      drawRect(outline, Offset(left, top), Size(w, h), style = Stroke(borderW))
    }

    PlatformKind.USED_BLOCK -> {
      drawRect(Color(0xFF64748B), Offset(left, top), Size(w, h))
      drawRect(Color.Black.copy(alpha = 0.25f), Offset(left, top + h - pxStep * 1.5f), Size(w, pxStep * 1.5f))
      val rInset = pxStep * 2.0f
      val rSize = pxStep * 1.2f
      drawRect(Color(0xFF1E293B), Offset(left + rInset, top + rInset), Size(rSize, rSize))
      drawRect(Color(0xFF1E293B), Offset(left + w - rInset - rSize, top + rInset), Size(rSize, rSize))
      drawRect(Color(0xFF1E293B), Offset(left + rInset, top + h - rInset - rSize), Size(rSize, rSize))
      drawRect(Color(0xFF1E293B), Offset(left + w - rInset - rSize, top + h - rInset - rSize), Size(rSize, rSize))
      drawRect(outline, Offset(left, top), Size(w, h), style = Stroke(borderW))
    }
  }
}

private fun DrawScope.drawStyledCoin(
  center: Offset,
  unit: Float,
  palette: PlumberDashPaletteId,
  artStyle: PlumberArtStyle,
  phase: Float,
  pxStep: Float,
) {
  val r = 0.029f * unit
  when (artStyle) {
    PlumberArtStyle.VECTOR_CLASSIC -> {
      drawCircle(palette.coinColor, r, center)
      drawCircle(Color(0xFF78350F), r, center, style = Stroke(1.5.dp.toPx()))
      drawLine(Color.White.copy(alpha = 0.7f), center + Offset(0f, -r * 0.45f), center + Offset(0f, r * 0.45f), strokeWidth = 1.5.dp.toPx())
    }
    PlumberArtStyle.PIXEL_8BIT -> {
      // Classic spinning tall rectangular 8-bit pixel coin
      val spin = (0.38f + 0.62f * abs(cos(phase * 0.55f + center.x * 0.02f)))
      val cw = r * 1.5f * spin
      val ch = r * 2.15f
      drawRect(Color(0xFF0F172A), Offset(center.x - cw * 0.5f - pxStep * 0.7f, center.y - ch * 0.5f - pxStep * 0.7f), Size(cw + pxStep * 1.4f, ch + pxStep * 1.4f))
      drawRect(palette.coinColor, Offset(center.x - cw * 0.5f, center.y - ch * 0.5f), Size(cw, ch))
      drawRect(Color.White.copy(alpha = 0.8f), Offset(center.x - cw * 0.18f, center.y - ch * 0.34f), Size(cw * 0.36f, ch * 0.68f))
    }
    PlumberArtStyle.PIXEL_16BIT -> {
      // Richly shaded spinning 16-bit gleaming coin
      val spin = (0.42f + 0.58f * abs(cos(phase * 0.6f + center.x * 0.02f)))
      val cw = r * 1.75f * spin
      val ch = r * 2.2f
      drawOval(Color(0xFF78350F), Offset(center.x - cw * 0.5f - 1.5f, center.y - ch * 0.5f - 1.5f), Size(cw + 3f, ch + 3f))
      drawOval(palette.coinColor, Offset(center.x - cw * 0.5f, center.y - ch * 0.5f), Size(cw, ch))
      drawOval(Color.White.copy(alpha = 0.55f), Offset(center.x - cw * 0.32f, center.y - ch * 0.36f), Size(cw * 0.4f, ch * 0.52f))
      drawRect(Color(0xFFB45309), Offset(center.x - cw * 0.12f, center.y - ch * 0.28f), Size(cw * 0.24f, ch * 0.56f))
    }
  }
}

private fun DrawScope.drawStyledEnemy(
  ex: Float,
  ey: Float,
  ew: Float,
  eh: Float,
  artStyle: PlumberArtStyle,
  sprites: RetroSpriteAtlas,
  waddlePhase: Float,
) {
  if (artStyle == PlumberArtStyle.VECTOR_CLASSIC) {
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
    return
  }

  val bmp = sprites.mushroom(artStyle.toSpriteArtStyle())
  val padX = ew * 0.22f
  val padY = eh * 0.22f
  val drawW = ew + padX * 2f
  val drawH = eh + padY
  // Authentic classic 2-frame retro mushroom walk: horizontal flip every stride step + subtle waddle bob!
  val flipX = if ((((waddlePhase * 0.85f).toInt()) % 2) == 0) 1f else -1f
  val waddleTilt = sin(waddlePhase) * 5.0f
  val bobY = -abs(sin(waddlePhase)) * eh * 0.07f
  val pivot = Offset(ex + ew * 0.5f, ey + eh * 0.65f)

  drawOval(
    Color.Black.copy(alpha = 0.28f),
    Offset(ex + ew * 0.05f, ey + eh - eh * 0.10f),
    Size(ew * 0.90f, eh * 0.18f),
  )

  withTransform({
    translate(0f, bobY)
    scale(scaleX = flipX, scaleY = 1f, pivot = pivot)
    rotate(degrees = waddleTilt, pivot = pivot)
  }) {
    drawImage(
      image = bmp,
      dstOffset = IntOffset((ex - padX).roundToInt(), (ey - padY).roundToInt()),
      dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
      filterQuality = FilterQuality.None,
    )
  }
}

private fun DrawScope.drawVectorRunner(
  px: Float,
  py: Float,
  pw: Float,
  ph: Float,
  accent: Color,
  lane: PlumberLaneSnapshot,
  blinkAlpha: Float,
) {
  val swing = if (lane.isGrounded) sin(lane.runCycle) * pw * 0.18f else pw * 0.22f
  drawCircle(Color(0xFF451A03).copy(alpha = blinkAlpha), pw * 0.18f, Offset(px + pw * 0.30f - swing, py + ph * 0.90f))
  drawCircle(Color(0xFF451A03).copy(alpha = blinkAlpha), pw * 0.18f, Offset(px + pw * 0.70f + swing, py + ph * 0.90f))
  drawRect(accent.copy(alpha = blinkAlpha), Offset(px + pw * 0.18f, py + ph * 0.44f), Size(pw * 0.64f, ph * 0.38f))
  drawCircle(Color(0xFFFED7AA).copy(alpha = blinkAlpha), pw * 0.32f, Offset(px + pw * 0.50f, py + ph * 0.30f))
  drawArc(
    color = accent.copy(alpha = blinkAlpha),
    startAngle = 180f,
    sweepAngle = 180f,
    useCenter = true,
    topLeft = Offset(px + pw * 0.14f, py),
    size = Size(pw * 0.72f, ph * 0.34f),
  )
  drawRect(accent.copy(alpha = blinkAlpha), Offset(px + pw * 0.48f, py + ph * 0.14f), Size(pw * 0.48f, ph * 0.08f))
  drawCircle(Color.Black.copy(alpha = blinkAlpha), pw * 0.06f, Offset(px + pw * 0.66f, py + ph * 0.28f))
}
