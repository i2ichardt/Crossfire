package com.example.ui.slingshotsiege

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.SlingshotSiegePaletteId
import com.example.model.SlingshotSiegeSettings
import com.example.slingshotsiege.BlockMaterial
import com.example.slingshotsiege.SiegeLaneSnapshot
import com.example.slingshotsiege.SlingshotSiegeEngine
import com.example.slingshotsiege.SlingshotSiegeSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun SlingshotSiegeArenaScreen(
  settings: SlingshotSiegeSettings,
  snapshot: SlingshotSiegeSnapshot,
  onAimPull: (isP1: Boolean, worldX: Float, worldY: Float) -> Unit,
  onReleaseSlingshot: (isP1: Boolean) -> Unit,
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
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Top P2 / CPU Slingshot Lane
      SiegeLaneCanvas(
        label = oppLabel,
        accent = pal.p2Color,
        palette = pal,
        lane = snapshot.p2Lane,
        targetFortresses = snapshot.targetFortresses,
        isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        testTag = "siege_p2_lane",
        onAimPull = { wx, wy -> onAimPull(false, wx, wy) },
        onRelease = { onReleaseSlingshot(false) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )

      // Center Divider HUD & Pause
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.5.dp, pal.goldColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$oppLabel ${snapshot.p2Lane.fortressesCleared}/${snapshot.targetFortresses}",
          style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
          color = pal.p2Color,
        )
        Text(
          text = "PULL BACK & RELEASE",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = pal.goldColor,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "P1 ${snapshot.p1Lane.fortressesCleared}/${snapshot.targetFortresses}",
            style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
            color = pal.p1Color,
          )
          Spacer(Modifier.width(6.dp))
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("siege_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
          }
        }
      }

      // Bottom P1 Slingshot Lane
      SiegeLaneCanvas(
        label = "P1",
        accent = pal.p1Color,
        palette = pal,
        lane = snapshot.p1Lane,
        targetFortresses = snapshot.targetFortresses,
        isInteractive = true,
        rotated180 = false,
        testTag = "siege_p1_lane",
        onAimPull = { wx, wy -> onAimPull(true, wx, wy) },
        onRelease = { onReleaseSlingshot(true) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun SiegeLaneCanvas(
  label: String,
  accent: Color,
  palette: SlingshotSiegePaletteId,
  lane: SiegeLaneSnapshot,
  targetFortresses: Int,
  isInteractive: Boolean,
  rotated180: Boolean,
  testTag: String,
  onAimPull: (Float, Float) -> Unit,
  onRelease: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(18.dp))
        .border(2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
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
              val unit = minOf(size.width / SlingshotSiegeEngine.LANE_W, size.height / SlingshotSiegeEngine.LANE_H)
              val ox = (size.width - SlingshotSiegeEngine.LANE_W * unit) * 0.5f
              val oy = (size.height - SlingshotSiegeEngine.LANE_H * unit) * 0.5f

              fun mapPt(pos: Offset): Pair<Float, Float> = ((pos.x - ox) / unit) to ((pos.y - oy) / unit)

              val (sx, sy) = mapPt(down.position)
              // Anchor grab near slingshot or treat drag offset from touch-down as pull relative to SLING
              val directNearSling = sx <= 0.62f
              val anchorDx = if (directNearSling) 0f else SlingshotSiegeEngine.SLING_X - sx
              val anchorDy = if (directNearSling) 0f else SlingshotSiegeEngine.SLING_Y - sy
              onAimPull(sx + anchorDx, sy + anchorDy)

              while (true) {
                val event = awaitPointerEvent()
                val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!ch.pressed) {
                  onRelease()
                  break
                }
                val (cx, cy) = mapPt(ch.position)
                onAimPull(cx + anchorDx, cy + anchorDy)
              }
            }
          },
    ) {
      val unit = minOf(size.width / SlingshotSiegeEngine.LANE_W, size.height / SlingshotSiegeEngine.LANE_H)
      val ox = (size.width - SlingshotSiegeEngine.LANE_W * unit) * 0.5f
      val oy = (size.height - SlingshotSiegeEngine.LANE_H * unit) * 0.5f

      // Sky gradient
      drawRect(Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)))

      // Distant mountain hills
      val hillPath = Path().apply {
        val gy = oy + SlingshotSiegeEngine.GROUND_Y * unit
        moveTo(0f, gy)
        lineTo(size.width * 0.25f, gy - 0.16f * unit)
        lineTo(size.width * 0.52f, gy - 0.06f * unit)
        lineTo(size.width * 0.80f, gy - 0.22f * unit)
        lineTo(size.width, gy - 0.08f * unit)
        lineTo(size.width, gy)
        close()
      }
      drawPath(hillPath, palette.hillColor.copy(alpha = 0.55f))

      // Ground terrain
      val groundTop = oy + SlingshotSiegeEngine.GROUND_Y * unit
      drawRect(palette.groundColor, Offset(0f, groundTop), Size(size.width, size.height - groundTop))
      drawLine(palette.hillColor, Offset(0f, groundTop), Offset(size.width, groundTop), 3.dp.toPx())

      val slingPos = Offset(ox + SlingshotSiegeEngine.SLING_X * unit, oy + SlingshotSiegeEngine.SLING_Y * unit)
      val basePos = Offset(slingPos.x, groundTop)
      val forkL = slingPos + Offset(-7.dp.toPx(), -10.dp.toPx())
      val forkR = slingPos + Offset(7.dp.toPx(), -10.dp.toPx())

      // Back wooden fork stem
      drawLine(Color(0xFF78350F), basePos, slingPos, strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round)
      drawLine(Color(0xFF92400E), slingPos, forkR, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)

      // Dotted parabolic gravity trajectory preview when pulling back
      if (lane.isAiming) {
        val dx = SlingshotSiegeEngine.SLING_X - lane.pullX
        val dy = SlingshotSiegeEngine.SLING_Y - lane.pullY
        val vx = dx * SlingshotSiegeEngine.LAUNCH_MULT
        val vy = dy * SlingshotSiegeEngine.LAUNCH_MULT
        for (step in 1..14) {
          val t = step * 0.055f
          val px = lane.pullX + vx * t
          val py = lane.pullY + vy * t + 0.5f * SlingshotSiegeEngine.GRAVITY * t * t
          if (py >= SlingshotSiegeEngine.GROUND_Y || px > SlingshotSiegeEngine.LANE_W) break
          drawCircle(
            color = palette.goldColor.copy(alpha = (1f - step / 15f) * 0.85f),
            radius = 2.8.dp.toPx(),
            center = Offset(ox + px * unit, oy + py * unit),
          )
        }
      }

      // Blocks & Crown targets (rotated by rigid-body angleRad)
      for (b in lane.blocks) {
        val topLeft = Offset(ox + b.x * unit, oy + b.y * unit)
        val bSize = Size(b.w * unit, b.h * unit)
        val center = Offset(topLeft.x + bSize.width * 0.5f, topLeft.y + bSize.height * 0.5f)
        val deg = Math.toDegrees(b.angleRad.toDouble()).toFloat()
        rotate(degrees = deg, pivot = center) {
          when (b.material) {
            BlockMaterial.WOOD -> {
              drawRect(Color(0xFFA16207), topLeft, bSize)
              drawLine(
                Color(0xFF78350F).copy(alpha = 0.5f),
                topLeft + Offset(bSize.width * 0.25f, bSize.height * 0.2f),
                topLeft + Offset(bSize.width * 0.75f, bSize.height * 0.8f),
                1.dp.toPx(),
              )
              drawRect(Color(0xFF451A03), topLeft, bSize, style = Stroke(1.5.dp.toPx()))
            }
            BlockMaterial.STONE -> {
              drawRect(Color(0xFF64748B), topLeft, bSize)
              drawLine(
                Color(0xFF94A3B8).copy(alpha = 0.5f),
                topLeft + Offset(2f, bSize.height * 0.5f),
                topLeft + Offset(bSize.width - 2f, bSize.height * 0.5f),
                1.dp.toPx(),
              )
              drawRect(Color(0xFF1E293B), topLeft, bSize, style = Stroke(1.8.dp.toPx()))
            }
            BlockMaterial.GLASS -> {
              drawRect(Color(0xFF7DD3FC).copy(alpha = 0.72f), topLeft, bSize)
              drawLine(
                Color.White.copy(alpha = 0.55f),
                topLeft + Offset(bSize.width * 0.15f, bSize.height * 0.85f),
                topLeft + Offset(bSize.width * 0.85f, bSize.height * 0.15f),
                1.4.dp.toPx(),
              )
              drawRect(Color.White.copy(alpha = 0.8f), topLeft, bSize, style = Stroke(1.4.dp.toPx()))
            }
            BlockMaterial.TNT -> {
              drawRect(Color(0xFFDC2626), topLeft, bSize)
              drawRect(Color(0xFFFACC15), topLeft + Offset(0f, bSize.height * 0.35f), Size(bSize.width, bSize.height * 0.3f))
              drawRect(Color(0xFF450A0A), topLeft, bSize, style = Stroke(1.6.dp.toPx()))
            }
            BlockMaterial.CROWN -> {
              drawCircle(palette.goldColor.copy(alpha = 0.3f), bSize.minDimension * 0.65f, center)
              drawCircle(palette.goldColor, bSize.minDimension * 0.44f, center)
              drawCircle(Color.White, bSize.minDimension * 0.2f, center)
            }
          }
          if (b.hpRatio < 0.75f && b.material != BlockMaterial.CROWN) {
            drawLine(Color.Black.copy(alpha = 0.55f), topLeft, topLeft + Offset(bSize.width * 0.7f, bSize.height * 0.7f), 1.5.dp.toPx())
          }
        }
      }

      // Particles
      for (pt in lane.particles) {
        val c = if (pt.isExplosion) palette.goldColor else Color(0xFFD97706)
        drawCircle(c.copy(alpha = pt.alpha), pt.radius * unit, Offset(ox + pt.x * unit, oy + pt.y * unit))
      }

      // Active boulder or pulled-back boulder + stretching rubber bands
      val ballCenter =
        if (lane.projectile.active) {
          Offset(ox + lane.projectile.x * unit, oy + lane.projectile.y * unit)
        } else if (lane.isAiming) {
          Offset(ox + lane.pullX * unit, oy + lane.pullY * unit)
        } else {
          slingPos
        }

      if (!lane.projectile.active) {
        drawLine(palette.goldColor, forkR, ballCenter, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
      }
      drawCircle(Color(0xFF1E293B), SlingshotSiegeEngine.BALL_RADIUS * unit, ballCenter)
      drawCircle(accent, SlingshotSiegeEngine.BALL_RADIUS * unit, ballCenter, style = Stroke(2.dp.toPx()))
      if (!lane.projectile.active) {
        drawLine(palette.goldColor, forkL, ballCenter, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
      }
      drawLine(Color(0xFF92400E), slingPos, forkL, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
    }

    // Small lane badge
    Row(
      modifier =
        Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color.Black.copy(alpha = 0.55f))
          .padding(horizontal = 8.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(label, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = accent)
      Text("CROWNS: ${lane.crownsRemaining}", style = MonoTabularStyle.copy(fontSize = 11.sp), color = palette.goldColor)
      Text("CLEAR: ${lane.fortressesCleared}/$targetFortresses", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color.White)
    }
  }
}
