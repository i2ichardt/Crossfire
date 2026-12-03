package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.engine.ArenaGeometry
import com.example.engine.Obstacle
import com.example.engine.PlayfieldLayouts
import com.example.model.PlayfieldId
import com.example.ui.theme.ArenaPalette

@Composable
fun PlayfieldThumbnail(
  playfieldId: PlayfieldId,
  texture: ImageBitmap?,
  palette: ArenaPalette,
  selected: Boolean,
  modifier: Modifier = Modifier,
) {
  val obstacles = remember(playfieldId) { PlayfieldLayouts.obstaclesFor(playfieldId) }
  val shape = RoundedCornerShape(12.dp)

  Box(
    modifier =
      modifier
        .aspectRatio(ArenaGeometry.WIDTH / ArenaGeometry.HEIGHT)
        .clip(shape)
        .border(
          width = if (selected) 2.dp else 1.dp,
          color = if (selected) palette.p1Accent else palette.surfaceBorder,
          shape = shape,
        )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      if (texture != null) {
        drawImage(
          image = texture,
          dstOffset = IntOffset.Zero,
          dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1)),
        )
        drawRect(color = palette.courtTint.copy(alpha = 0.35f))
      } else {
        drawRect(color = palette.courtTint)
      }

      val unit = minOf(size.width / ArenaGeometry.WIDTH, size.height / ArenaGeometry.HEIGHT)
      val ox = (size.width - ArenaGeometry.WIDTH * unit) * 0.5f
      val oy = (size.height - ArenaGeometry.HEIGHT * unit) * 0.5f
      fun sx(nx: Float) = ox + nx * unit
      fun sy(ny: Float) = oy + ny * unit

      // Miniature court outline + bevels + center line
      val l = sx(ArenaGeometry.COURT_LEFT)
      val r = sx(ArenaGeometry.COURT_RIGHT)
      val t = sy(ArenaGeometry.TOP_GOAL_Y)
      val b = sy(ArenaGeometry.BOTTOM_GOAL_Y)
      val bev = ArenaGeometry.BEVEL_SIZE * unit
      val courtPath =
        Path().apply {
          moveTo(l + bev, t)
          lineTo(r - bev, t)
          lineTo(r, t + bev)
          lineTo(r, b - bev)
          lineTo(r - bev, b)
          lineTo(l + bev, b)
          lineTo(l, b - bev)
          lineTo(l, t + bev)
          close()
        }
      drawPath(courtPath, color = palette.railHighlight.copy(alpha = 0.7f), style = Stroke(width = 1.6f))
      drawLine(
        color = palette.courtLine.copy(alpha = 0.55f),
        start = Offset(l, sy(ArenaGeometry.CENTER_Y)),
        end = Offset(r, sy(ArenaGeometry.CENTER_Y)),
        strokeWidth = 1.2f,
      )
      drawCircle(
        color = palette.courtLine.copy(alpha = 0.5f),
        radius = 0.145f * unit,
        center = Offset(sx(ArenaGeometry.CENTER_X), sy(ArenaGeometry.CENTER_Y)),
        style = Stroke(width = 1.2f),
      )

      // Miniature vector diagram of obstacle layout
      for (obs in obstacles) {
        when (obs) {
          is Obstacle.Circle -> {
            val c = Offset(sx(obs.x), sy(obs.y))
            val rad = obs.radius * unit
            drawCircle(
              color = if (obs.isBumper) palette.bumperActive else palette.textPrimary.copy(alpha = 0.85f),
              radius = rad,
              center = c,
            )
            drawCircle(
              color = if (obs.isBumper) Color.White else palette.p1Accent,
              radius = rad,
              center = c,
              style = Stroke(width = 1.6f),
            )
          }
          is Obstacle.Capsule -> {
            drawLine(
              color = palette.textPrimary.copy(alpha = 0.88f),
              start = Offset(sx(obs.x1), sy(obs.y1)),
              end = Offset(sx(obs.x2), sy(obs.y2)),
              strokeWidth = obs.radius * 2f * unit,
              cap = StrokeCap.Round,
            )
          }
        }
      }
    }
  }
}
