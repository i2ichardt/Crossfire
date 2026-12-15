package com.example.ui.lawnmower

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lawnmower.LawnMowerEngine
import com.example.lawnmower.LawnMowerSnapshot
import com.example.lawnmower.MowerSnapshot
import com.example.model.GameMode
import com.example.model.LawnMowerPaletteId
import com.example.model.LawnMowerSettings
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun LawnMowerArenaScreen(
  settings: LawnMowerSettings,
  snapshot: LawnMowerSnapshot,
  onMoveInput: (isP1: Boolean, dx: Float, dy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val artStyle = HubPreferences.spriteArtStyle
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"
  val p1Pct = ((snapshot.p1Mowed * 100f) / snapshot.totalMowable.coerceAtLeast(1)).toInt()
  val p2Pct = ((snapshot.p2Mowed * 100f) / snapshot.totalMowable.coerceAtLeast(1)).toInt()

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 8.dp, vertical = 4.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      // TOP P2 STEERING DECK (in 2P Local)
      if (isTwoPlayer) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .graphicsLayer { rotationZ = 180f }
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .border(1.5.dp, pal.p2Mower.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              if (snapshot.isCoop) "P2 PARTNER · TEAM ${snapshot.totalMowedPct}%/${snapshot.coopTargetPct}%"
              else "PLAYER 2 · $p2Pct% MOWED",
              style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
              color = pal.p2Mower,
            )
            Text(
              if (snapshot.p2.turboSec > 0f) "TURBO WIDE DECK ACTIVE!" else "STEER OVER TALL GRASS",
              style = MonoTabularStyle.copy(fontSize = 10.sp),
              color = if (snapshot.p2.turboSec > 0f) pal.accentGold else Color(0xFFCBD5E1),
            )
          }
          MowerThumbPad(
            accent = pal.p2Mower,
            invertAxes = true,
            onVector = { dx, dy -> onMoveInput(false, dx, dy) },
            modifier = Modifier.size(72.dp).testTag("mower_p2_stick"),
          )
        }
      }

      // LIVE SCORE & COVERAGE HEADER
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.dp, pal.accentGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            if (snapshot.isCoop) {
              Text(
                "CO-OP YARD: ${snapshot.totalMowedPct}% / ${snapshot.coopTargetPct}%",
                style = ScoreboardDisplayStyle.copy(fontSize = 13.sp),
                color = pal.mowedCoopLight,
              )
            } else {
              Text(
                "P1 $p1Pct%  VS  $oppLabel $p2Pct%",
                style = ScoreboardDisplayStyle.copy(fontSize = 13.sp),
                color = Color.White,
              )
            }
            Text(
              "${ceil(snapshot.timeRemainingSec).toInt()}s",
              style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
              color = if (snapshot.timeRemainingSec < 10f) Color(0xFFF87171) else pal.accentGold,
            )
          }
          // Coverage progress bar
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.14f)),
          ) {
            if (snapshot.isCoop) {
              val frac = (snapshot.totalMowedPct / snapshot.coopTargetPct.toFloat()).coerceIn(0f, 1f)
              Box(
                modifier =
                  Modifier
                    .fillMaxWidth(frac)
                    .height(7.dp)
                    .background(pal.mowedCoopLight),
              )
            } else {
              val p1Frac = (snapshot.p1Mowed.toFloat() / snapshot.totalMowable.coerceAtLeast(1)).coerceIn(0f, 1f)
              val p2Frac = (snapshot.p2Mowed.toFloat() / snapshot.totalMowable.coerceAtLeast(1)).coerceIn(0f, 1f)
              Row(modifier = Modifier.fillMaxSize()) {
                if (p1Frac > 0f) Box(Modifier.weight(p1Frac).height(7.dp).background(pal.p1Mower))
                val rem = (1f - p1Frac - p2Frac).coerceAtLeast(0.001f)
                Box(Modifier.weight(rem).height(7.dp))
                if (p2Frac > 0f) Box(Modifier.weight(p2Frac).height(7.dp).background(pal.p2Mower))
              }
            }
          }
        }
        RetroArtToggleChip(accent = pal.accentGold, modifier = Modifier.padding(start = 6.dp))
        IconButton(
          onClick = onPauseClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("mower_pause_btn"),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause Turf Mowers", tint = Color.White)
        }
      }

      // SHARED BACKYARD LAWN CANVAS
      Canvas(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(2.5.dp, pal.accentGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .testTag("mower_yard_canvas"),
      ) {
        val w = size.width
        val h = size.height
        val cellW = w / snapshot.cols
        val cellH = h / snapshot.rows
        val sx = w / LawnMowerEngine.WORLD_W
        val sy = h / LawnMowerEngine.WORLD_H

        // 1. Draw Lawn Grid Tiles (Tall Grass, Freshly Mowed Stripes, Obstacles)
        for (r in 0 until snapshot.rows) {
          val y0 = r * cellH
          val stripe = (r % 2 == 0)
          for (c in 0 until snapshot.cols) {
            val x0 = c * cellW
            val v = snapshot.grid[r * snapshot.cols + c]
            val color =
              when (v) {
                LawnMowerEngine.TILE_OBSTACLE -> pal.obstacleColor
                LawnMowerEngine.TILE_TALL -> if ((r + c) % 2 == 0) pal.tallGrass else pal.tallGrassAlt
                LawnMowerEngine.TILE_P1 ->
                  if (snapshot.isCoop) {
                    if (stripe) pal.mowedCoopLight else pal.mowedCoopDark
                  } else {
                    if (stripe) pal.mowedP1 else pal.mowedP1.copy(alpha = 0.84f)
                  }
                else ->
                  if (snapshot.isCoop) {
                    if (stripe) pal.mowedCoopLight else pal.mowedCoopDark
                  } else {
                    if (stripe) pal.mowedP2 else pal.mowedP2.copy(alpha = 0.84f)
                  }
              }
            drawRect(color, Offset(x0, y0), Size(cellW + 0.7f, cellH + 0.7f))

            // Tall grass blade tuft detail
            if (v == LawnMowerEngine.TILE_TALL && (r * 7 + c * 13) % 3 == 0) {
              val cx = x0 + cellW * 0.5f
              val cy = y0 + cellH * 0.6f
              drawLine(Color.White.copy(alpha = 0.14f), Offset(cx, cy), Offset(cx - 2.5f, cy - cellH * 0.35f), 1.5f)
              drawLine(Color.White.copy(alpha = 0.14f), Offset(cx, cy), Offset(cx + 2.5f, cy - cellH * 0.32f), 1.5f)
            } else if (v == LawnMowerEngine.TILE_OBSTACLE) {
              // Stone patio / garden bed inner bevel
              drawRect(Color.Black.copy(alpha = 0.22f), Offset(x0 + 2f, y0 + 2f), Size((cellW - 4f).coerceAtLeast(1f), (cellH - 4f).coerceAtLeast(1f)))
            }
          }
        }

        // 2. Draw Turbo Fuel Cans
        for (fc in snapshot.fuelCans) {
          val cx = fc.x * sx
          val cy = fc.y * sy
          val r = cellW * 0.85f
          drawCircle(pal.accentGold.copy(alpha = 0.28f), r * 1.45f, Offset(cx, cy))
          drawRoundRect(
            color = Color(0xFFEF4444),
            topLeft = Offset(cx - r * 0.75f, cy - r * 0.85f),
            size = Size(r * 1.5f, r * 1.7f),
            cornerRadius = CornerRadius(6f, 6f),
          )
          drawRect(pal.accentGold, Offset(cx - r * 0.45f, cy - r * 0.2f), Size(r * 0.9f, r * 0.45f))
        }

        // 3. Draw Flying Grass Clipping Particles
        for (pt in snapshot.particles) {
          val pCol = if (snapshot.isCoop) pal.mowedCoopLight else if (pt.isP1) pal.mowedP1 else pal.mowedP2
          if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
            val ps = if (artStyle == SpriteArtStyle.PIXEL_8BIT) 7f else 5.5f
            drawRect(pCol.copy(alpha = pt.alpha), Offset(pt.x * sx - ps * 0.5f, pt.y * sy - ps * 0.5f), Size(ps, ps))
          } else {
            drawCircle(pCol.copy(alpha = pt.alpha), radius = 3.5f, center = Offset(pt.x * sx, pt.y * sy))
          }
        }

        // 4. Draw P1 & P2 Lawnmowers
        drawMowerSprite(snapshot.p1, pal.p1Mower, pal.accentGold, sx, sy, artStyle)
        drawMowerSprite(snapshot.p2, pal.p2Mower, pal.accentGold, sx, sy, artStyle)
      }

      // BOTTOM P1 STEERING DECK
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.5.dp, pal.p1Mower.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            if (snapshot.isCoop) "P1 MOWER · CONTRIB $p1Pct%"
            else "PLAYER 1 · $p1Pct% MOWED",
            style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
            color = pal.p1Mower,
          )
          Text(
            if (snapshot.p1.turboSec > 0f) "TURBO WIDE DECK ACTIVE!" else "DRAG JOYSTICK TO MOW TALL GRASS",
            style = MonoTabularStyle.copy(fontSize = 10.sp),
            color = if (snapshot.p1.turboSec > 0f) pal.accentGold else Color(0xFFCBD5E1),
          )
        }
        MowerThumbPad(
          accent = pal.p1Mower,
          invertAxes = false,
          onVector = { dx, dy -> onMoveInput(true, dx, dy) },
          modifier = Modifier.size(72.dp).testTag("mower_p1_stick"),
        )
      }
    }
  }
}

private fun DrawScope.drawMowerSprite(
  mower: MowerSnapshot,
  bodyColor: Color,
  gold: Color,
  sx: Float,
  sy: Float,
  artStyle: SpriteArtStyle,
) {
  val cx = mower.x * sx
  val cy = mower.y * sy
  val r = LawnMowerEngine.MOWER_RADIUS * minOf(sx, sy)
  val deg = (mower.angleRad * 180f / PI.toFloat()) + 90f

  if (mower.turboSec > 0f) {
    drawCircle(gold.copy(alpha = 0.28f), r * 1.65f, Offset(cx, cy))
    drawCircle(gold, r * 1.45f, Offset(cx, cy), style = Stroke(2.5f))
  }

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val vib = sin(mower.bladePhase * 2.2f) * r * 0.05f
    val outline = Color(0xFF0B1020)
    val hi = if (artStyle == SpriteArtStyle.PIXEL_16BIT) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.25f)
    rotate(degrees = deg, pivot = Offset(cx, cy)) {
      val jx = cx + vib
      // Pixel shadow
      drawRect(Color.Black.copy(alpha = 0.35f), Offset(jx - r * 0.95f + 4f, cy - r * 1.0f + 4f), Size(r * 1.9f, r * 2.0f))
      // Animated spinning pixel blade under deck
      val bladeSpan = if (mower.turboSec > 0f) r * 1.25f else r * 0.92f
      val bx = cos(mower.bladePhase) * bladeSpan
      val by = sin(mower.bladePhase) * bladeSpan
      drawLine(Color(0xFFF8FAFC).copy(alpha = 0.72f), Offset(jx - bx, cy - r * 0.25f - by), Offset(jx + bx, cy - r * 0.25f + by), 3.5f)
      // Chunky pixel wheels
      val wheelC = Color(0xFF111827)
      drawRect(wheelC, Offset(jx - r * 1.10f, cy - r * 0.80f), Size(r * 0.36f, r * 0.56f))
      drawRect(wheelC, Offset(jx + r * 0.74f, cy - r * 0.80f), Size(r * 0.36f, r * 0.56f))
      drawRect(wheelC, Offset(jx - r * 1.10f, cy + r * 0.22f), Size(r * 0.36f, r * 0.56f))
      drawRect(wheelC, Offset(jx + r * 0.74f, cy + r * 0.22f), Size(r * 0.36f, r * 0.56f))
      // Stepped pixel chassis + dark pixel border
      drawRect(outline, Offset(jx - r * 0.90f, cy - r * 1.02f), Size(r * 1.80f, r * 1.92f))
      drawRect(bodyColor, Offset(jx - r * 0.78f, cy - r * 0.90f), Size(r * 1.56f, r * 1.68f))
      // 16-bit highlight strip / 8-bit racing stripe
      drawRect(hi, Offset(jx - r * 0.62f, cy - r * 0.78f), Size(r * 0.42f, r * 1.44f))
      if (artStyle == SpriteArtStyle.PIXEL_16BIT) {
        drawRect(Color.Black.copy(alpha = 0.22f), Offset(jx + r * 0.36f, cy - r * 0.78f), Size(r * 0.38f, r * 1.44f))
      }
      // Pixel engine block + pulsing exhaust cap
      drawRect(Color(0xFF1E293B), Offset(jx - r * 0.42f, cy - r * 0.48f), Size(r * 0.84f, r * 0.76f))
      drawRect(if (mower.turboSec > 0f) gold else Color(0xFFE2E8F0), Offset(jx - r * 0.18f, cy - r * 0.24f), Size(r * 0.36f, r * 0.32f))
      // Pixel handle bar
      drawRect(Color(0xFFE2E8F0), Offset(jx - r * 0.68f, cy + r * 0.86f), Size(r * 1.36f, r * 0.20f))
    }
    return
  }

  rotate(degrees = deg, pivot = Offset(cx, cy)) {
    // Drop shadow
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.35f),
      topLeft = Offset(cx - r * 0.92f + 3f, cy - r * 1.05f + 4f),
      size = Size(r * 1.84f, r * 2.05f),
      cornerRadius = CornerRadius(r * 0.45f, r * 0.45f),
    )
    // Spinning rotary blade blur under front cutting deck
    val bladeLen = if (mower.turboSec > 0f) r * 1.15f else r * 0.85f
    val bx = cos(mower.bladePhase) * bladeLen
    val by = sin(mower.bladePhase) * bladeLen
    drawLine(Color.White.copy(alpha = 0.55f), Offset(cx - bx, cy - r * 0.25f - by), Offset(cx + bx, cy - r * 0.25f + by), 2.5f)

    // 4 rubber wheels
    val wheelColor = Color(0xFF0F172A)
    drawRoundRect(wheelColor, Offset(cx - r * 1.05f, cy - r * 0.78f), Size(r * 0.32f, r * 0.55f), CornerRadius(3f, 3f))
    drawRoundRect(wheelColor, Offset(cx + r * 0.73f, cy - r * 0.78f), Size(r * 0.32f, r * 0.55f), CornerRadius(3f, 3f))
    drawRoundRect(wheelColor, Offset(cx - r * 1.05f, cy + r * 0.22f), Size(r * 0.32f, r * 0.55f), CornerRadius(3f, 3f))
    drawRoundRect(wheelColor, Offset(cx + r * 0.73f, cy + r * 0.22f), Size(r * 0.32f, r * 0.55f), CornerRadius(3f, 3f))

    // Main mower chassis deck
    drawRoundRect(
      color = bodyColor,
      topLeft = Offset(cx - r * 0.82f, cy - r * 0.95f),
      size = Size(r * 1.64f, r * 1.80f),
      cornerRadius = CornerRadius(r * 0.45f, r * 0.45f),
    )
    // Engine housing cap + white stripe
    drawCircle(Color(0xFF1E293B), r * 0.45f, Offset(cx, cy - r * 0.12f))
    drawCircle(Color.White.copy(alpha = 0.8f), r * 0.18f, Offset(cx, cy - r * 0.12f))
    // Push handle bar at rear
    drawLine(Color(0xFFE2E8F0), Offset(cx - r * 0.62f, cy + r * 0.88f), Offset(cx + r * 0.62f, cy + r * 0.88f), 3.5f)
  }
}

@Composable
private fun MowerThumbPad(
  accent: Color,
  invertAxes: Boolean,
  onVector: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var knobOffset by remember { mutableStateOf(Offset.Zero) }
  val latestOnVector by rememberUpdatedState(onVector)

  Box(
    modifier =
      modifier
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.08f))
        .border(2.dp, accent.copy(alpha = 0.75f), CircleShape)
        .pointerInput(invertAxes) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val center = Offset(size.width * 0.5f, size.height * 0.5f)
            val maxR = size.width * 0.36f
            fun emit(pos: Offset) {
              val dx = pos.x - center.x
              val dy = pos.y - center.y
              val dist = hypot(dx, dy)
              val clamped = if (dist > maxR && dist > 1e-4f) Offset(dx / dist * maxR, dy / dist * maxR) else Offset(dx, dy)
              knobOffset = clamped
              val nx = clamped.x / maxR
              val ny = clamped.y / maxR
              if (invertAxes) latestOnVector(-nx, -ny) else latestOnVector(nx, ny)
            }
            emit(down.position)
            while (true) {
              val ev = awaitPointerEvent()
              val ch = ev.changes.firstOrNull { it.id == down.id }
              if (ch == null || !ch.pressed) break
              ch.consume()
              emit(ch.position)
            }
            knobOffset = Offset.Zero
            latestOnVector(0f, 0f)
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(Modifier.fillMaxSize()) {
      val c = Offset(size.width * 0.5f + knobOffset.x, size.height * 0.5f + knobOffset.y)
      drawCircle(accent.copy(alpha = 0.35f), size.minDimension * 0.24f, c)
      drawCircle(accent, size.minDimension * 0.18f, c)
    }
  }
}
