package com.example.ui.arena

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.engine.ArenaGeometry
import com.example.engine.ArenaSnapshot
import com.example.engine.BearingState
import com.example.engine.Obstacle
import com.example.engine.Puck
import com.example.model.GoalGuardWidth
import com.example.model.PuckShape
import com.example.ui.theme.ArenaPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ArenaCanvas(
  snapshot: ArenaSnapshot,
  goalGuardWidth: GoalGuardWidth,
  courtTexture: ImageBitmap?,
  palette: ArenaPalette,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxSize().clipToBounds()) {
    val scaleX = size.width / ArenaGeometry.WIDTH
    val scaleY = size.height / ArenaGeometry.HEIGHT
    val unit = minOf(scaleX, scaleY)
    val boardW = ArenaGeometry.WIDTH * unit
    val boardH = ArenaGeometry.HEIGHT * unit
    val originX = (size.width - boardW) * 0.5f
    val originY = (size.height - boardH) * 0.5f

    // Micro-shake jitter
    val shakeMag = snapshot.screenShake * unit * 0.011f
    val shakeX = if (shakeMag > 0.2f) (Random.nextFloat() * 2f - 1f) * shakeMag else 0f
    val shakeY = if (shakeMag > 0.2f) (Random.nextFloat() * 2f - 1f) * shakeMag else 0f

    fun sx(nx: Float) = originX + nx * unit + shakeX
    fun sy(ny: Float) = originY + ny * unit + shakeY

    // 1. Outer Chassis & Sloped Return Gutters
    drawRoundRect(
      color = palette.railOuter,
      topLeft = Offset(originX, originY),
      size = Size(boardW, boardH),
      cornerRadius = CornerRadius(14f, 14f),
    )

    // Left & Right gutter channels
    val leftWallPx = sx(ArenaGeometry.COURT_LEFT)
    val rightWallPx = sx(ArenaGeometry.COURT_RIGHT)
    drawRect(
      color = palette.gutterChannel,
      topLeft = Offset(sx(0f), sy(0.06f)),
      size = Size(leftWallPx - sx(0f), sy(1.42f) - sy(0.06f)),
    )
    drawRect(
      color = palette.gutterChannel,
      topLeft = Offset(rightWallPx, sy(0.06f)),
      size = Size(sx(ArenaGeometry.WIDTH) - rightWallPx, sy(1.42f) - sy(0.06f)),
    )

    // Gutter slope direction chevrons
    drawGutterChevrons(
      xPx = sx(ArenaGeometry.LEFT_GUTTER_X),
      yFun = ::sy,
      unit = unit,
      p1Color = palette.p1Accent,
      p2Color = palette.p2Accent,
    )
    drawGutterChevrons(
      xPx = sx(ArenaGeometry.RIGHT_GUTTER_X),
      yFun = ::sy,
      unit = unit,
      p1Color = palette.p1Accent,
      p2Color = palette.p2Accent,
    )

    // 2. Beveled Playfield Court Surface + Procedural Texture + Theme Tint Overlay
    val courtPath =
      Path().apply {
        val l = sx(ArenaGeometry.COURT_LEFT)
        val r = sx(ArenaGeometry.COURT_RIGHT)
        val t = sy(ArenaGeometry.TOP_GOAL_Y)
        val b = sy(ArenaGeometry.BOTTOM_GOAL_Y)
        val bev = ArenaGeometry.BEVEL_SIZE * unit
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

    clipPath(courtPath) {
      if (courtTexture != null) {
        drawImage(
          image = courtTexture,
          dstOffset = IntOffset(sx(ArenaGeometry.COURT_LEFT).toInt(), sy(ArenaGeometry.TOP_GOAL_Y).toInt()),
          dstSize =
            IntSize(
              (sx(ArenaGeometry.COURT_RIGHT) - sx(ArenaGeometry.COURT_LEFT)).toInt().coerceAtLeast(1),
              (sy(ArenaGeometry.BOTTOM_GOAL_Y) - sy(ArenaGeometry.TOP_GOAL_Y)).toInt().coerceAtLeast(1),
            ),
        )
        drawRect(color = palette.courtTint.copy(alpha = 0.36f))
      } else {
        drawRect(color = palette.courtTint)
      }

      // Court markings: center line & center faceoff circle
      val centerY = sy(ArenaGeometry.CENTER_Y)
      drawLine(
        color = palette.courtLine.copy(alpha = 0.55f),
        start = Offset(sx(ArenaGeometry.COURT_LEFT), centerY),
        end = Offset(sx(ArenaGeometry.COURT_RIGHT), centerY),
        strokeWidth = 2.2f,
      )
      drawCircle(
        color = palette.courtLine.copy(alpha = 0.55f),
        radius = 0.145f * unit,
        center = Offset(sx(ArenaGeometry.CENTER_X), centerY),
        style = Stroke(width = 2.2f),
      )
      drawCircle(
        color = palette.courtLine.copy(alpha = 0.25f),
        radius = 0.015f * unit,
        center = Offset(sx(ArenaGeometry.CENTER_X), centerY),
      )
    }

    // Recessed Goal & Turret Bays so both guns are cleanly framed and unmistakable
    val bayHalfW = goalGuardWidth.halfMouthWidth * unit
    val centerXPx = sx(ArenaGeometry.CENTER_X)
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(palette.background, palette.p2Accent.copy(alpha = 0.18f)),
          startY = originY,
          endY = sy(ArenaGeometry.TOP_GOAL_Y),
        ),
      topLeft = Offset(centerXPx - bayHalfW, sy(0.012f)),
      size = Size(bayHalfW * 2f, sy(ArenaGeometry.TOP_GOAL_Y) - sy(0.012f)),
    )
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(palette.p1Accent.copy(alpha = 0.18f), palette.background),
          startY = sy(ArenaGeometry.BOTTOM_GOAL_Y),
          endY = originY + boardH,
        ),
      topLeft = Offset(centerXPx - bayHalfW, sy(ArenaGeometry.BOTTOM_GOAL_Y)),
      size = Size(bayHalfW * 2f, sy(1.468f) - sy(ArenaGeometry.BOTTOM_GOAL_Y)),
    )

    // Live dashed sightlines directly from both turret barrels
    drawSightline(
      originX = sx(ArenaGeometry.CENTER_X),
      originY = sy(ArenaGeometry.P1_TURRET_Y),
      angleDeg = snapshot.p1Turret.angleDeg,
      isP1 = true,
      lengthPx = 0.92f * unit,
      color = palette.p1Accent,
    )
    drawSightline(
      originX = sx(ArenaGeometry.CENTER_X),
      originY = sy(ArenaGeometry.P2_TURRET_Y),
      angleDeg = snapshot.p2Turret.angleDeg,
      isP1 = false,
      lengthPx = 0.92f * unit,
      color = palette.p2Accent,
    )

    // Court Perimeter Bevel Rail Stroke
    drawPath(
      path = courtPath,
      color = palette.railHighlight.copy(alpha = 0.78f),
      style = Stroke(width = 3.2f),
    )

    // 3. Goal Mouths & Flanking Goal Guard Bumpers
    val halfMouth = goalGuardWidth.halfMouthWidth
    val goalLeft = ArenaGeometry.CENTER_X - halfMouth
    val goalRight = ArenaGeometry.CENTER_X + halfMouth
    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f)

    // Top Goal Line (P2 Goal — P1 scores here)
    drawLine(
      color = palette.p2Accent.copy(alpha = 0.85f),
      start = Offset(sx(goalLeft), sy(ArenaGeometry.TOP_GOAL_Y)),
      end = Offset(sx(goalRight), sy(ArenaGeometry.TOP_GOAL_Y)),
      strokeWidth = 3.5f,
      pathEffect = dashEffect,
    )
    // Bottom Goal Line (P1 Goal — P2/CPU scores here)
    drawLine(
      color = palette.p1Accent.copy(alpha = 0.85f),
      start = Offset(sx(goalLeft), sy(ArenaGeometry.BOTTOM_GOAL_Y)),
      end = Offset(sx(goalRight), sy(ArenaGeometry.BOTTOM_GOAL_Y)),
      strokeWidth = 3.5f,
      pathEffect = dashEffect,
    )

    // Goal Guard Bumpers & Post Caps
    val guardStroke = ArenaGeometry.GOAL_GUARD_RADIUS * 2f * unit
    drawGoalGuards(
      y = sy(ArenaGeometry.TOP_GOAL_Y),
      leftX = sx(ArenaGeometry.COURT_LEFT + 0.02f),
      goalLeftX = sx(goalLeft),
      goalRightX = sx(goalRight),
      rightX = sx(ArenaGeometry.COURT_RIGHT - 0.02f),
      strokePx = guardStroke,
      guardColor = palette.railHighlight,
      postAccent = palette.p2Accent,
    )
    drawGoalGuards(
      y = sy(ArenaGeometry.BOTTOM_GOAL_Y),
      leftX = sx(ArenaGeometry.COURT_LEFT + 0.02f),
      goalLeftX = sx(goalLeft),
      goalRightX = sx(goalRight),
      rightX = sx(ArenaGeometry.COURT_RIGHT - 0.02f),
      strokePx = guardStroke,
      guardColor = palette.railHighlight,
      postAccent = palette.p1Accent,
    )

    // 4. Obstacles (Pillars, Pylons, Baffle Walls, Kinetic Bumpers)
    for (obs in snapshot.obstacles) {
      when (obs) {
        is Obstacle.Circle -> {
          val cx = sx(obs.x)
          val cy = sy(obs.y)
          val r = obs.radius * unit
          val flash = (obs.flashTimer / 0.25f).coerceIn(0f, 1f)
          if (obs.isBumper) {
            drawCircle(
              color = palette.bumperActive.copy(alpha = 0.24f + flash * 0.55f),
              radius = r * (1.28f + flash * 0.2f),
              center = Offset(cx, cy),
            )
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      if (flash > 0.1f) Color.White else palette.starPuckEdge,
                      palette.bumperActive,
                      palette.obstacleBase,
                    ),
                  center = Offset(cx - r * 0.2f, cy - r * 0.2f),
                  radius = r * 1.1f,
                ),
              radius = r,
              center = Offset(cx, cy),
            )
            drawCircle(
              color = Color.White.copy(alpha = 0.7f),
              radius = r * 0.55f,
              center = Offset(cx, cy),
              style = Stroke(width = 2.5f),
            )
          } else {
            // Machined alloy pillar / bollard
            drawCircle(
              color = Color.Black.copy(alpha = 0.45f),
              radius = r * 1.08f,
              center = Offset(cx + 2f, cy + 4f),
            )
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      if (flash > 0.05f) Color.White.copy(alpha = 0.8f) else palette.obstacleEdge,
                      palette.obstacleBase,
                    ),
                  center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                  radius = r * 1.3f,
                ),
              radius = r,
              center = Offset(cx, cy),
            )
            drawCircle(
              color =
                if (flash > 0.05f) palette.sparkPrimary else palette.railHighlight.copy(alpha = 0.85f),
              radius = r,
              center = Offset(cx, cy),
              style = Stroke(width = 2.4f),
            )
            drawCircle(
              color = palette.courtLine.copy(alpha = 0.6f),
              radius = r * 0.45f,
              center = Offset(cx, cy),
              style = Stroke(width = 1.6f),
            )
          }
        }
        is Obstacle.Capsule -> {
          val p1 = Offset(sx(obs.x1), sy(obs.y1))
          val p2 = Offset(sx(obs.x2), sy(obs.y2))
          val w = obs.radius * 2f * unit
          val flash = (obs.flashTimer / 0.16f).coerceIn(0f, 1f)
          drawLine(
            color = Color.Black.copy(alpha = 0.45f),
            start = p1 + Offset(2f, 4f),
            end = p2 + Offset(2f, 4f),
            strokeWidth = w,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = if (flash > 0.05f) palette.sparkPrimary else palette.obstacleBase,
            start = p1,
            end = p2,
            strokeWidth = w,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = if (flash > 0.05f) Color.White else palette.obstacleEdge,
            start = p1,
            end = p2,
            strokeWidth = w * 0.42f,
            cap = StrokeCap.Round,
          )
        }
      }
    }

    // 5. Shock Rings
    for (ring in snapshot.shockRings) {
      val alpha = (ring.life / ring.maxLife).coerceIn(0f, 1f)
      val col =
        when (ring.colorType) {
          0 -> palette.p1Accent
          1 -> palette.p2Accent
          else -> palette.starPuckFill
        }
      drawCircle(
        color = col.copy(alpha = alpha * 0.85f),
        radius = ring.radius * unit,
        center = Offset(sx(ring.x), sy(ring.y)),
        style = Stroke(width = 4.5f * alpha + 1.2f),
      )
    }

    // 6. Steel Ball Bearings (Court & Sloped Gutters)
    val bearingR = ArenaGeometry.BEARING_RADIUS * unit
    for (b in snapshot.bearings) {
      val bx = sx(b.x)
      val by = sy(b.y)
      val spd = hypot(b.vx, b.vy)
      if (b.state == BearingState.ON_COURT && spd > 0.5f) {
        val trailColor = if (b.ownerIsP1) palette.p1Accent else palette.p2Accent
        drawLine(
          color = trailColor.copy(alpha = 0.28f),
          start = Offset(bx - b.vx * unit * 0.014f, by - b.vy * unit * 0.014f),
          end = Offset(bx, by),
          strokeWidth = bearingR * 1.35f,
          cap = StrokeCap.Round,
        )
      }
      drawCircle(
        color = Color.Black.copy(alpha = 0.4f),
        radius = bearingR,
        center = Offset(bx + 1.5f, by + 2.5f),
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color.White, palette.bearingLight, palette.bearingDark),
            center = Offset(bx - bearingR * 0.3f, by - bearingR * 0.35f),
            radius = bearingR * 1.35f,
          ),
        radius = bearingR,
        center = Offset(bx, by),
      )
    }

    // 7. Pucks (Star Puck & Triangle Puck with angular spin)
    for (p in snapshot.pucks) {
      drawPuck(
        puck = p,
        cx = sx(p.x),
        cy = sy(p.y),
        r = p.radius * unit,
        palette = palette,
      )
    }

    // 8. P1 & P2 Turrets
    drawTurret(
      cx = sx(ArenaGeometry.CENTER_X),
      cy = sy(ArenaGeometry.P1_TURRET_Y),
      angleDeg = snapshot.p1Turret.angleDeg,
      recoil = snapshot.p1Turret.recoilProgress,
      isP1 = true,
      unit = unit,
      accent = palette.p1Accent,
      glow = palette.p1Glow,
      base = palette.surfaceElevated,
    )
    drawTurret(
      cx = sx(ArenaGeometry.CENTER_X),
      cy = sy(ArenaGeometry.P2_TURRET_Y),
      angleDeg = snapshot.p2Turret.angleDeg,
      recoil = snapshot.p2Turret.recoilProgress,
      isP1 = false,
      unit = unit,
      accent = palette.p2Accent,
      glow = palette.p2Glow,
      base = palette.surfaceElevated,
    )

    // 9. Sparks
    for (sp in snapshot.sparks) {
      val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
      val col =
        when {
          sp.isHotGold -> palette.starPuckFill
          sp.isP1Color -> palette.sparkPrimary
          else -> palette.sparkSecondary
        }
      drawCircle(
        color = col.copy(alpha = alpha),
        radius = (2.2f + alpha * 2.5f),
        center = Offset(sx(sp.x), sy(sp.y)),
      )
    }

    // 10. Goal Celebration Flash Overlay
    if (snapshot.goalCelebration.active) {
      val progress = (snapshot.goalCelebration.remainingSec / 1.45f).coerceIn(0f, 1f)
      val goalCol =
        if (snapshot.goalCelebration.scoredByP1) palette.p1Accent else palette.p2Accent
      drawRoundRect(
        color = goalCol.copy(alpha = progress * 0.16f),
        topLeft = Offset(originX, originY),
        size = Size(boardW, boardH),
        cornerRadius = CornerRadius(14f, 14f),
      )
    }
  }
}

private fun DrawScope.drawGutterChevrons(
  xPx: Float,
  yFun: (Float) -> Float,
  unit: Float,
  p1Color: Color,
  p2Color: Color,
) {
  val w = 0.011f * unit
  val h = 0.012f * unit
  val topSteps = listOf(0.24f, 0.42f, 0.60f)
  for (ny in topSteps) {
    val cy = yFun(ny)
    val path =
      Path().apply {
        moveTo(xPx - w, cy + h)
        lineTo(xPx, cy - h * 0.5f)
        lineTo(xPx + w, cy + h)
      }
    drawPath(path, p2Color.copy(alpha = 0.25f), style = Stroke(width = 1.6f))
  }
  val bottomSteps = listOf(0.88f, 1.06f, 1.24f)
  for (ny in bottomSteps) {
    val cy = yFun(ny)
    val path =
      Path().apply {
        moveTo(xPx - w, cy - h)
        lineTo(xPx, cy + h * 0.5f)
        lineTo(xPx + w, cy - h)
      }
    drawPath(path, p1Color.copy(alpha = 0.25f), style = Stroke(width = 1.6f))
  }
}

private fun DrawScope.drawSightline(
  originX: Float,
  originY: Float,
  angleDeg: Float,
  isP1: Boolean,
  lengthPx: Float,
  color: Color,
) {
  val rad = angleDeg * (PI.toFloat() / 180f)
  val dx = if (isP1) sin(rad) else -sin(rad)
  val dy = if (isP1) -cos(rad) else cos(rad)
  drawLine(
    brush =
      Brush.linearGradient(
        colors = listOf(color.copy(alpha = 0.55f), color.copy(alpha = 0.02f)),
        start = Offset(originX, originY),
        end = Offset(originX + dx * lengthPx, originY + dy * lengthPx),
      ),
    start = Offset(originX, originY),
    end = Offset(originX + dx * lengthPx, originY + dy * lengthPx),
    strokeWidth = 2.4f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f),
  )
}

private fun DrawScope.drawGoalGuards(
  y: Float,
  leftX: Float,
  goalLeftX: Float,
  goalRightX: Float,
  rightX: Float,
  strokePx: Float,
  guardColor: Color,
  postAccent: Color,
) {
  drawLine(
    color = guardColor,
    start = Offset(leftX, y),
    end = Offset(goalLeftX, y),
    strokeWidth = strokePx,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = guardColor,
    start = Offset(goalRightX, y),
    end = Offset(rightX, y),
    strokeWidth = strokePx,
    cap = StrokeCap.Round,
  )
  // Glowing goal post caps
  drawCircle(color = postAccent, radius = strokePx * 0.52f, center = Offset(goalLeftX, y))
  drawCircle(color = postAccent, radius = strokePx * 0.52f, center = Offset(goalRightX, y))
}

private fun DrawScope.drawPuck(
  puck: Puck,
  cx: Float,
  cy: Float,
  r: Float,
  palette: ArenaPalette,
) {
  val isStar = puck.shape == PuckShape.STAR
  val fillColor = if (isStar) palette.starPuckFill else palette.trianglePuckFill
  val edgeColor = if (isStar) palette.starPuckEdge else palette.trianglePuckEdge
  val lastColor =
    when (puck.lastHitByP1) {
      true -> palette.p1Accent
      false -> palette.p2Accent
      null -> edgeColor
    }

  // Soft shadow
  drawCircle(
    color = Color.Black.copy(alpha = 0.45f),
    radius = r * 1.02f,
    center = Offset(cx + 2.5f, cy + 4.5f),
  )

  val rotDeg = puck.angleRad * (180f / PI.toFloat())
  rotate(degrees = rotDeg, pivot = Offset(cx, cy)) {
    val path =
      if (isStar) {
        // 6-point Crossfire Star Puck
        Path().apply {
          val points = 12
          for (i in 0 until points) {
            val ang = (i * PI / 6.0).toFloat()
            val rad = if (i % 2 == 0) r else r * 0.56f
            val px = cx + cos(ang) * rad
            val py = cy + sin(ang) * rad
            if (i == 0) moveTo(px, py) else lineTo(px, py)
          }
          close()
        }
      } else {
        // 3-point Triangle Puck
        Path().apply {
          val points = 6
          for (i in 0 until points) {
            val ang = (i * PI / 3.0 - PI / 2.0).toFloat()
            val rad = if (i % 2 == 0) r else r * 0.54f
            val px = cx + cos(ang) * rad
            val py = cy + sin(ang) * rad
            if (i == 0) moveTo(px, py) else lineTo(px, py)
          }
          close()
        }
      }

    drawPath(
      path = path,
      brush =
        Brush.radialGradient(
          colors = listOf(edgeColor, fillColor),
          center = Offset(cx, cy),
          radius = r,
        ),
    )
    drawPath(
      path = path,
      color = lastColor,
      style = Stroke(width = 2.6f),
    )
    // Center spinner cap
    drawCircle(
      color = palette.background.copy(alpha = 0.72f),
      radius = r * 0.26f,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = edgeColor,
      radius = r * 0.14f,
      center = Offset(cx, cy),
    )
  }
}

private fun DrawScope.drawTurret(
  cx: Float,
  cy: Float,
  angleDeg: Float,
  recoil: Float,
  isP1: Boolean,
  unit: Float,
  accent: Color,
  glow: Color,
  base: Color,
) {
  val visualRot = if (isP1) angleDeg else 180f + angleDeg
  val barrelKick = recoil * unit * 0.016f
  val turretR = 0.045f * unit
  val barrelLen = 0.086f * unit - barrelKick

  rotate(degrees = visualRot, pivot = Offset(cx, cy)) {
    // Swivel base ring
    drawCircle(
      color = accent.copy(alpha = 0.26f),
      radius = turretR * 1.38f,
      center = Offset(cx, cy),
    )

    // Cannon barrel housing & bright inner rail
    drawRoundRect(
      color = base,
      topLeft = Offset(cx - turretR * 0.42f, cy - barrelLen),
      size = Size(turretR * 0.84f, barrelLen),
      cornerRadius = CornerRadius(8f, 8f),
    )
    drawRoundRect(
      color = accent,
      topLeft = Offset(cx - turretR * 0.28f, cy - barrelLen - 3f),
      size = Size(turretR * 0.56f, barrelLen * 0.88f),
      cornerRadius = CornerRadius(5f, 5f),
    )
    // Bright muzzle tip ring
    drawCircle(
      color = Color.White.copy(alpha = 0.92f),
      radius = turretR * 0.24f,
      center = Offset(cx, cy - barrelLen),
    )

    // Turret dome
    drawCircle(
      color = base,
      radius = turretR,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = glow,
      radius = turretR,
      center = Offset(cx, cy),
      style = Stroke(width = 3.0f),
    )
    drawCircle(
      color = accent,
      radius = turretR * 0.46f,
      center = Offset(cx, cy),
    )
    drawCircle(
      color = Color.White.copy(alpha = 0.85f),
      radius = turretR * 0.18f,
      center = Offset(cx, cy),
    )
  }
}
