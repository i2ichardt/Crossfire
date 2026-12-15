package com.example.ui.gauntlet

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gauntlet.GauntletEngine
import com.example.gauntlet.GauntletRunnerSnapshot
import com.example.gauntlet.GauntletSnapshot
import com.example.gauntlet.HazardKind
import com.example.model.GameMode
import com.example.model.GauntletPaletteId
import com.example.model.GauntletSettings
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedRunnerSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale
import kotlin.math.hypot

@Composable
fun GauntletArenaScreen(
  settings: GauntletSettings,
  snapshot: GauntletSnapshot,
  onStickChange: (isP1: Boolean, dx: Float, dy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.abyssBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top P2 / CPU Maze Lane
      GauntletLaneView(
        label = oppLabel,
        accent = pal.p2Color,
        palette = pal,
        runner = snapshot.p2,
        snapshot = snapshot,
        isP1 = false,
        artStyle = artStyle,
        sprites = sprites,
        isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        testTag = "gauntlet_p2_lane",
        onStickChange = { dx, dy -> onStickChange(false, dx, dy) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )

      // Center Timer + Distance Comparison + Art Toggle + Pause
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.65f))
            .border(1.5.dp, pal.pathEdge.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$oppLabel ${(snapshot.p2.progress * 100).toInt()}%",
          style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
          color = pal.p2Color,
        )
        Text(
          text = String.format(Locale.US, "%.1fs", snapshot.timeLeftSec),
          style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
          color = if (snapshot.timeLeftSec < 8f) pal.hazardColor else pal.finishColor,
        )
        RetroArtToggleChip(accent = pal.finishColor)
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "P1 ${(snapshot.p1.progress * 100).toInt()}%",
            style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
            color = pal.p1Color,
          )
          Spacer(Modifier.width(4.dp))
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("gauntlet_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
          }
        }
      }

      // Bottom P1 Maze Lane
      GauntletLaneView(
        label = "P1",
        accent = pal.p1Color,
        palette = pal,
        runner = snapshot.p1,
        snapshot = snapshot,
        isP1 = true,
        artStyle = artStyle,
        sprites = sprites,
        isInteractive = true,
        rotated180 = false,
        testTag = "gauntlet_p1_lane",
        onStickChange = { dx, dy -> onStickChange(true, dx, dy) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun GauntletLaneView(
  label: String,
  accent: Color,
  palette: GauntletPaletteId,
  runner: GauntletRunnerSnapshot,
  snapshot: GauntletSnapshot,
  isP1: Boolean,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  isInteractive: Boolean,
  rotated180: Boolean,
  testTag: String,
  onStickChange: (dx: Float, dy: Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var stickOrigin by remember { mutableStateOf<Offset?>(null) }
  var stickThumb by remember { mutableStateOf<Offset?>(null) }

  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(18.dp))
        .background(palette.abyssBg)
        .border(2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
  ) {
    Canvas(
      modifier =
        Modifier
          .fillMaxSize()
          .testTag(testTag)
          .pointerInput(isInteractive) {
            if (!isInteractive) return@pointerInput
            val maxRadiusPx = 56.dp.toPx()
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              stickOrigin = down.position
              stickThumb = down.position
              onStickChange(0f, 0f)
              while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                val dx = ch.position.x - down.position.x
                val dy = ch.position.y - down.position.y
                val dist = hypot(dx, dy)
                val clamped = if (dist > maxRadiusPx) maxRadiusPx / dist else 1f
                stickThumb = Offset(down.position.x + dx * clamped, down.position.y + dy * clamped)
                if (dist > 6f) {
                  onStickChange(
                    (dx / maxRadiusPx).coerceIn(-1f, 1f),
                    (dy / maxRadiusPx).coerceIn(-1f, 1f),
                  )
                } else {
                  onStickChange(0f, 0f)
                }
                if (!ch.pressed) break
              }
              stickOrigin = null
              stickThumb = null
              onStickChange(0f, 0f)
            }
          },
    ) {
      // Zoomed-in camera window that smoothly scrolls as the runner advances
      val unit = minOf(size.width / 0.74f, size.height / 0.44f)
      val visibleW = size.width / unit
      val visibleH = size.height / unit
      val camLeft =
        if (visibleW >= GauntletEngine.WORLD_W) {
          (GauntletEngine.WORLD_W - visibleW) * 0.5f
        } else {
          (runner.x - visibleW * 0.42f).coerceIn(-0.04f, GauntletEngine.WORLD_W - visibleW + 0.04f)
        }
      val camTop =
        if (visibleH >= GauntletEngine.WORLD_H) {
          (GauntletEngine.WORLD_H - visibleH) * 0.5f
        } else {
          (runner.y - visibleH * 0.50f).coerceIn(-0.04f, GauntletEngine.WORLD_H - visibleH + 0.04f)
        }

      fun sx(wx: Float) = (wx - camLeft) * unit
      fun sy(wy: Float) = (wy - camTop) * unit

      // World-locked chasm grid lines so camera scroll motion is crisp and readable
      val gridStep = 0.16f
      val gridCol = palette.pathEdge.copy(alpha = 0.10f)
      var gx = 0f
      while (gx <= GauntletEngine.WORLD_W + 0.01f) {
        val px = sx(gx)
        if (px in -2f..(size.width + 2f)) {
          drawLine(gridCol, Offset(px, 0f), Offset(px, size.height), strokeWidth = 1.dp.toPx())
        }
        gx += gridStep
      }
      var gy = 0f
      while (gy <= GauntletEngine.WORLD_H + 0.01f) {
        val py = sy(gy)
        if (py in -2f..(size.height + 2f)) {
          drawLine(gridCol, Offset(0f, py), Offset(size.width, py), strokeWidth = 1.dp.toPx())
        }
        gy += gridStep
      }

      // Draw maze bridge segments border glow first, then crisp walkable surface
      for (seg in snapshot.segments) {
        val l = sx(seg.left)
        val t = sy(seg.top)
        val w = (seg.right - seg.left) * unit
        val h = (seg.bottom - seg.top) * unit
        drawRect(palette.pathEdge, Offset(l - 2.5.dp.toPx(), t - 2.5.dp.toPx()), Size(w + 5.dp.toPx(), h + 5.dp.toPx()))
      }
      for (seg in snapshot.segments) {
        val l = sx(seg.left)
        val t = sy(seg.top)
        val w = (seg.right - seg.left) * unit
        val h = (seg.bottom - seg.top) * unit
        drawRect(palette.pathColor, Offset(l, t), Size(w, h))
      }

      // Start Pad & Checkered Finish Goal
      drawCircle(accent.copy(alpha = 0.35f), 0.045f * unit, Offset(sx(GauntletEngine.START_X), sy(GauntletEngine.START_Y)))
      val finC = Offset(sx(snapshot.finishX), sy(snapshot.finishY))
      drawCircle(palette.finishColor.copy(alpha = 0.28f), snapshot.finishRadius * unit, finC)
      drawCircle(palette.finishColor, snapshot.finishRadius * unit * 0.68f, finC, style = Stroke(3.dp.toPx()))
      drawCircle(Color.White, snapshot.finishRadius * unit * 0.30f, finC)

      // Off-screen finish directional beacon when zoomed camera hasn't reached finish yet
      if (finC.x > size.width - 10.dp.toPx()) {
        val by = finC.y.coerceIn(28.dp.toPx(), size.height - 24.dp.toPx())
        val bx = size.width - 16.dp.toPx()
        drawCircle(palette.finishColor.copy(alpha = 0.28f), 11.dp.toPx(), Offset(bx, by))
        drawCircle(palette.finishColor, 7.dp.toPx(), Offset(bx, by), style = Stroke(2.dp.toPx()))
        drawLine(
          palette.finishColor,
          Offset(bx - 2.dp.toPx(), by - 3.dp.toPx()),
          Offset(bx + 3.dp.toPx(), by),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          palette.finishColor,
          Offset(bx - 2.dp.toPx(), by + 3.dp.toPx()),
          Offset(bx + 3.dp.toPx(), by),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Obstacles
      for (haz in snapshot.hazards) {
        when (haz.kind) {
          HazardKind.SLIDER -> {
            val c = Offset(sx(haz.x), sy(haz.y))
            drawCircle(palette.hazardColor, haz.radius * unit, c)
            drawCircle(Color.White, haz.radius * unit, c, style = Stroke(2.dp.toPx()))
          }
          HazardKind.PENDULUM -> {
            val p1 = Offset(sx(haz.x), sy(haz.y))
            val p2 = Offset(sx(haz.x2), sy(haz.y2))
            drawLine(Color(0xFF94A3B8), p1, p2, strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(Color.White, 4.5.dp.toPx(), p1)
            drawCircle(palette.hazardColor, haz.radius * unit * 1.15f, p2)
            drawCircle(Color.White, haz.radius * unit * 1.15f, p2, style = Stroke(2.dp.toPx()))
          }
          HazardKind.SPINNER -> {
            val p1 = Offset(sx(haz.x), sy(haz.y))
            val p2 = Offset(sx(haz.x2), sy(haz.y2))
            drawLine(palette.hazardColor, p1, p2, strokeWidth = 9.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.6f), p1, p2, strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
          }
        }
      }

      // Runner character
      val rc = Offset(sx(runner.x), sy(runner.y))
      val rr = GauntletEngine.PLAYER_RADIUS * unit
      if (runner.flashTimer > 0f) {
        drawCircle(palette.hazardColor.copy(alpha = 0.45f), rr * 2.1f, rc)
      }
      if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
        drawAnimatedRunnerSprite(
          animSet = sprites.runner(artStyle, isP1),
          centerX = rc.x,
          feetY = rc.y + rr * 1.15f,
          spriteSize = rr * 3.1f,
          walkPhase = (runner.x + runner.y) * 26f,
          isMoving = true,
          isAirborne = runner.flashTimer > 0.05f,
          facingLeft = false,
          tiltDegrees = if (runner.flashTimer > 0f) -14f else 0f,
        )
      } else {
        drawCircle(accent, rr, rc)
        drawCircle(Color.White, rr, rc, style = Stroke(2.5.dp.toPx()))
      }

      // Floating virtual thumbstick indicator when dragging
      val o = stickOrigin
      val t = stickThumb
      if (o != null && t != null) {
        drawCircle(accent.copy(alpha = 0.16f), 48.dp.toPx(), o)
        drawCircle(accent.copy(alpha = 0.55f), 48.dp.toPx(), o, style = Stroke(2.dp.toPx()))
        drawCircle(accent, 18.dp.toPx(), t)
      }
    }

    // Lane HUD pill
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
      Text("FALLS ${runner.fallsCount}", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFFCA5A5))
      if (runner.flashTimer > 0f && runner.flashLabel.isNotBlank()) {
        Text(runner.flashLabel, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = palette.hazardColor)
      } else if (isInteractive) {
        Text("DRAG TO STEER", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
      }
    }
  }
}
