package com.example.ui.minigolf

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.ScreenRotation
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.minigolf.GolfBallSnapshot
import com.example.minigolf.MiniGolfCourses
import com.example.minigolf.MiniGolfEngine
import com.example.minigolf.MiniGolfSnapshot
import com.example.model.GameMode
import com.example.model.GolfTurnMode
import com.example.model.MiniGolfScoringRule
import com.example.model.MiniGolfSettings
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.hypot

@Composable
fun MiniGolfArenaScreen(
  settings: MiniGolfSettings,
  snapshot: MiniGolfSnapshot,
  computePreview: (Float, Float, Float) -> List<Pair<Float, Float>>,
  onPuttBall: (dirX: Float, dirY: Float, power01: Float) -> Unit,
  onToggleTurnMode: (GolfTurnMode) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"
  val shouldFlipForP2 = isTwoPlayer && settings.turnMode == GolfTurnMode.ROTATE_TO_FACE && !snapshot.activePlayerIsP1

  val animatedRotation by animateFloatAsState(
    targetValue = if (shouldFlipForP2) 180f else 0f,
    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
    label = "golfTableRotation",
  )

  var dragStart by remember { mutableStateOf<Offset?>(null) }
  var dragCurr by remember { mutableStateOf<Offset?>(null) }

  val canShoot =
    !snapshot.ballMoving &&
      !snapshot.holeCompletePause &&
      snapshot.winnerIsP1 == null &&
      !snapshot.matchEndedTie &&
      (snapshot.activePlayerIsP1 || isTwoPlayer)

  val latestCanShoot by rememberUpdatedState(canShoot)
  val latestOnPutt by rememberUpdatedState(onPuttBall)

  val activeColor = if (snapshot.activePlayerIsP1) pal.p1Ball else pal.p2Ball
  val activeLabel = if (snapshot.activePlayerIsP1) "PLAYER 1" else oppLabel

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.roughBg, Color(0xFF04100A))))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 580.dp)
          .graphicsLayer { rotationZ = animatedRotation }
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // TOP COMPACT GOLF SCORECARD BAR (rotates with playfield in Rotate 180° mode!)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.52f))
            .border(1.5.dp, activeColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            "HOLE ${snapshot.holeNumber}/${snapshot.totalHoles} · PAR ${snapshot.par} · ${snapshot.holeName.uppercase()}",
            style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = pal.flagGold,
            maxLines = 1,
          )
          val scoreStr =
            if (settings.scoringRule == MiniGolfScoringRule.STROKE_PLAY) {
              "P1: ${snapshot.p1TotalStrokes + snapshot.p1Ball.strokesThisHole}  ·  $oppLabel: ${snapshot.p2TotalStrokes + snapshot.p2Ball.strokesThisHole}"
            } else {
              "HOLES P1 ${snapshot.p1HolesWon} — ${snapshot.p2HolesWon} $oppLabel"
            }
          Text(
            scoreStr,
            style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
            color = Color.White,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          if (isTwoPlayer) {
            Row(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(10.dp))
                  .background(pal.flagGold.copy(alpha = 0.16f))
                  .border(1.dp, pal.flagGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                  .clickable {
                    val next =
                      if (settings.turnMode == GolfTurnMode.ROTATE_TO_FACE) GolfTurnMode.PASS_AND_PLAY
                      else GolfTurnMode.ROTATE_TO_FACE
                    onToggleTurnMode(next)
                  }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
                  .testTag("golf_turn_mode_toggle"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Filled.ScreenRotation, contentDescription = "Toggle Turn Rotation", tint = pal.flagGold, modifier = Modifier.size(14.dp))
              Text(
                if (settings.turnMode == GolfTurnMode.ROTATE_TO_FACE) "ROTATE" else "PASS",
                style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = pal.flagGold,
              )
            }
          }
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("golf_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Mini Golf", tint = Color.White)
          }
        }
      }

      // TURN BANNER
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(activeColor.copy(alpha = 0.18f))
            .border(1.dp, activeColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          snapshot.statusBanner,
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
          maxLines = 1,
        )
        val activeBall = if (snapshot.activePlayerIsP1) snapshot.p1Ball else snapshot.p2Ball
        Text(
          "$activeLabel · STROKE ${activeBall.strokesThisHole + 1}",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = activeColor,
        )
      }

      // MINI GOLF GREEN PLAYFIELD
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(
          modifier =
            Modifier
              .aspectRatio(MiniGolfCourses.WORLD_W / MiniGolfCourses.WORLD_H)
              .fillMaxSize()
              .clip(RoundedCornerShape(18.dp))
              .border(3.dp, pal.wallRail, RoundedCornerShape(18.dp))
              .testTag("golf_course_canvas")
              .pointerInput(Unit) {
                detectDragGestures(
                  onDragStart = { offset ->
                    if (!latestCanShoot) return@detectDragGestures
                    dragStart = offset
                    dragCurr = offset
                  },
                  onDrag = { change, _ ->
                    if (dragStart != null) {
                      change.consume()
                      dragCurr = change.position
                    }
                  },
                  onDragEnd = {
                    val s = dragStart
                    val e = dragCurr
                    dragStart = null
                    dragCurr = null
                    if (s != null && e != null && latestCanShoot) {
                      val dx = s.x - e.x
                      val dy = s.y - e.y
                      val maxDrag = size.width * 0.34f
                      val dist = hypot(dx, dy)
                      val pwr = (dist / maxDrag).coerceIn(0f, 1f)
                      if (pwr >= 0.08f) {
                        latestOnPutt(dx, dy, pwr)
                      }
                    }
                  },
                  onDragCancel = {
                    dragStart = null
                    dragCurr = null
                  },
                )
              },
        ) {
          val w = size.width
          val h = size.height
          val sx = w / MiniGolfCourses.WORLD_W
          val sy = h / MiniGolfCourses.WORLD_H
          val hole = snapshot.layout

          // 1. Rough border & mowed striped fairway turf
          drawRect(pal.roughBg, Offset.Zero, size)
          val mX = MiniGolfCourses.MARGIN * sx
          val mY = MiniGolfCourses.MARGIN * sy
          val fw = w - 2f * mX
          val fh = h - 2f * mY
          drawRoundRect(
            color = pal.fairwayGreen,
            topLeft = Offset(mX, mY),
            size = Size(fw, fh),
            cornerRadius = CornerRadius(12f, 12f),
          )
          val stripeCount = 10
          val stripeH = fh / stripeCount
          for (i in 0 until stripeCount step 2) {
            drawRect(
              color = pal.fairwayLight.copy(alpha = 0.42f),
              topLeft = Offset(mX, mY + i * stripeH),
              size = Size(fw, stripeH),
            )
          }

          // 2. Sand traps
          for (sand in hole.sandTraps) {
            drawRoundRect(
              color = pal.sandColor,
              topLeft = Offset(sand.x * sx, sand.y * sy),
              size = Size(sand.w * sx, sand.h * sy),
              cornerRadius = CornerRadius(18f, 18f),
            )
            drawRoundRect(
              color = Color(0xFFB48436).copy(alpha = 0.45f),
              topLeft = Offset(sand.x * sx, sand.y * sy),
              size = Size(sand.w * sx, sand.h * sy),
              cornerRadius = CornerRadius(18f, 18f),
              style = Stroke(width = 3f),
            )
          }

          // 3. Water hazards
          for (water in hole.waterHazards) {
            drawRoundRect(
              color = pal.waterColor,
              topLeft = Offset(water.x * sx, water.y * sy),
              size = Size(water.w * sx, water.h * sy),
              cornerRadius = CornerRadius(14f, 14f),
            )
            drawLine(
              color = Color.White.copy(alpha = 0.42f),
              start = Offset((water.x + water.w * 0.18f) * sx, (water.y + water.h * 0.35f) * sy),
              end = Offset((water.x + water.w * 0.72f) * sx, (water.y + water.h * 0.35f) * sy),
              strokeWidth = 3f,
              cap = StrokeCap.Round,
            )
            drawLine(
              color = Color.White.copy(alpha = 0.30f),
              start = Offset((water.x + water.w * 0.30f) * sx, (water.y + water.h * 0.68f) * sy),
              end = Offset((water.x + water.w * 0.82f) * sx, (water.y + water.h * 0.68f) * sy),
              strokeWidth = 3f,
              cap = StrokeCap.Round,
            )
          }

          // 4. Boost ramps
          for (ramp in hole.boostRamps) {
            val rx = ramp.rect.x * sx
            val ry = ramp.rect.y * sy
            val rw = ramp.rect.w * sx
            val rh = ramp.rect.h * sy
            drawRoundRect(
              color = pal.rampColor.copy(alpha = 0.32f),
              topLeft = Offset(rx, ry),
              size = Size(rw, rh),
              cornerRadius = CornerRadius(10f, 10f),
            )
            drawRoundRect(
              color = pal.rampColor,
              topLeft = Offset(rx, ry),
              size = Size(rw, rh),
              cornerRadius = CornerRadius(10f, 10f),
              style = Stroke(width = 2.5f),
            )
            // Direction chevrons
            val cx = rx + rw * 0.5f
            val cy = ry + rh * 0.5f
            val mag = hypot(ramp.ax, ramp.ay).coerceAtLeast(0.01f)
            val ux = ramp.ax / mag
            val uy = ramp.ay / mag
            val tip = Offset(cx + ux * 16f, cy + uy * 16f)
            val tail = Offset(cx - ux * 14f, cy - uy * 14f)
            drawLine(pal.rampColor, tail, tip, strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(Color.White, radius = 4f, center = tip)
          }

          // 5. Outer Wooden / Neon Rails
          drawRoundRect(
            color = pal.wallRail,
            topLeft = Offset(mX, mY),
            size = Size(fw, fh),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 8f),
          )
          drawRoundRect(
            color = pal.wallHighlight.copy(alpha = 0.7f),
            topLeft = Offset(mX, mY),
            size = Size(fw, fh),
            cornerRadius = CornerRadius(12f, 12f),
            style = Stroke(width = 2.5f),
          )

          // 6. Walls & Moving Gates
          for (wall in hole.walls) {
            drawRoundRect(
              color = pal.wallRail,
              topLeft = Offset(wall.x * sx, wall.y * sy),
              size = Size(wall.w * sx, wall.h * sy),
              cornerRadius = CornerRadius(6f, 6f),
            )
            drawRoundRect(
              color = pal.wallHighlight,
              topLeft = Offset(wall.x * sx, wall.y * sy),
              size = Size(wall.w * sx, wall.h * sy),
              cornerRadius = CornerRadius(6f, 6f),
              style = Stroke(width = 2.5f),
            )
          }
          for (gate in snapshot.gateRects) {
            drawRoundRect(
              color = pal.flagGold,
              topLeft = Offset(gate.x * sx, gate.y * sy),
              size = Size(gate.w * sx, gate.h * sy),
              cornerRadius = CornerRadius(8f, 8f),
            )
            drawRoundRect(
              color = Color.Black.copy(alpha = 0.55f),
              topLeft = Offset(gate.x * sx, gate.y * sy),
              size = Size(gate.w * sx, gate.h * sy),
              cornerRadius = CornerRadius(8f, 8f),
              style = Stroke(width = 2.5f),
            )
          }

          // 7. Angled bank wall segments
          for (seg in hole.segments) {
            drawLine(
              color = pal.wallRail,
              start = Offset(seg.x1 * sx, seg.y1 * sy),
              end = Offset(seg.x2 * sx, seg.y2 * sy),
              strokeWidth = 10f,
              cap = StrokeCap.Round,
            )
            drawLine(
              color = pal.wallHighlight,
              start = Offset(seg.x1 * sx, seg.y1 * sy),
              end = Offset(seg.x2 * sx, seg.y2 * sy),
              strokeWidth = 3.5f,
              cap = StrokeCap.Round,
            )
          }

          // 8. Circular Bumpers
          for (bumper in hole.bumpers) {
            val c = Offset(bumper.x * sx, bumper.y * sy)
            val r = bumper.radius * sx
            drawCircle(pal.wallRail, r, c)
            drawCircle(pal.flagGold, r * 0.72f, c, style = Stroke(width = 3.5f))
            drawCircle(Color.White.copy(alpha = 0.7f), r * 0.25f, c)
          }

          // 9. Tee Marker & Cup / Flag
          drawCircle(Color.White.copy(alpha = 0.22f), 12f, Offset(hole.teeX * sx, hole.teeY * sy))
          val cupCenter = Offset(hole.cupX * sx, hole.cupY * sy)
          val cupR = MiniGolfEngine.CUP_RADIUS * sx
          drawCircle(Color(0xFF05080A), cupR, cupCenter)
          drawCircle(Color.White.copy(alpha = 0.85f), cupR, cupCenter, style = Stroke(width = 2.5f))

          // Slingshot Aim Trajectory & Power Ring
          val dS = dragStart
          val dC = dragCurr
          if (dS != null && dC != null && canShoot) {
            val dx = dS.x - dC.x
            val dy = dS.y - dC.y
            val dist = hypot(dx, dy)
            val maxDrag = w * 0.34f
            val pwr = (dist / maxDrag).coerceIn(0f, 1f)
            val activeBall = if (snapshot.activePlayerIsP1) snapshot.p1Ball else snapshot.p2Ball
            val ballPx = Offset(activeBall.x * sx, activeBall.y * sy)

            val pwrColor =
              when {
                pwr < 0.08f -> Color.Gray
                pwr < 0.45f -> Color(0xFF4ADE80)
                pwr < 0.78f -> Color(0xFFFACC15)
                else -> Color(0xFFFB7185)
              }

            // Pull ring around active ball
            drawCircle(
              color = pwrColor.copy(alpha = 0.38f),
              radius = (MiniGolfEngine.BALL_RADIUS * sx) * (1.8f + pwr * 2.4f),
              center = ballPx,
              style = Stroke(width = 4f),
            )

            // Banked aim path
            val pts = computePreview(dx, dy, pwr)
            if (pts.size >= 2) {
              val path = Path().apply {
                moveTo(pts[0].first * sx, pts[0].second * sy)
                for (i in 1 until pts.size) {
                  lineTo(pts[i].first * sx, pts[i].second * sy)
                }
              }
              drawPath(
                path = path,
                color = pwrColor,
                style =
                  Stroke(
                    width = 4.5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                  ),
              )
            }
          }

          // 10. Draw P2/CPU Ball and P1 Ball (active ball highlighted on top)
          fun drawGolfBall(ball: GolfBallSnapshot, color: Color, isActive: Boolean) {
            if (ball.splashTimer > 0f) {
              drawCircle(Color(0xFF38BDF8).copy(alpha = ball.splashTimer.coerceIn(0f, 1f)), 24f, Offset(ball.x * sx, ball.y * sy), style = Stroke(width = 4f))
            }
            if (ball.holed) return
            val center = Offset(ball.x * sx, ball.y * sy)
            val r = MiniGolfEngine.BALL_RADIUS * sx
            if (isActive && canShoot) {
              drawCircle(color.copy(alpha = 0.30f), r * 1.9f, center)
              drawCircle(color, r * 1.45f, center, style = Stroke(width = 2.5f))
            }
            // Drop shadow
            drawCircle(Color.Black.copy(alpha = 0.35f), r, center + Offset(2.5f, 3.5f))
            // Ball core + dimple highlight
            drawCircle(Color.White, r, center)
            drawCircle(color, r, center, style = Stroke(width = 4f))
            drawCircle(color.copy(alpha = 0.35f), r * 0.42f, center - Offset(r * 0.2f, r * 0.2f))
          }

          if (snapshot.activePlayerIsP1) {
            drawGolfBall(snapshot.p2Ball, pal.p2Ball, isActive = false)
            drawGolfBall(snapshot.p1Ball, pal.p1Ball, isActive = true)
          } else {
            drawGolfBall(snapshot.p1Ball, pal.p1Ball, isActive = false)
            drawGolfBall(snapshot.p2Ball, pal.p2Ball, isActive = true)
          }

          // Flag pin pole & pennant (drawn upright relative to active viewer? Even crisp at 180!)
          val flagPoleTop = cupCenter + Offset(0f, -cupR * 2.1f)
          drawLine(Color.White, cupCenter, flagPoleTop, strokeWidth = 3f, cap = StrokeCap.Round)
          val flagPath = Path().apply {
            moveTo(flagPoleTop.x, flagPoleTop.y)
            lineTo(flagPoleTop.x + cupR * 1.25f, flagPoleTop.y + cupR * 0.48f)
            lineTo(flagPoleTop.x, flagPoleTop.y + cupR * 0.95f)
            close()
          }
          drawPath(flagPath, pal.flagGold)
        }
      }

      // BOTTOM AIMING INSTRUCTION BAR
      val pwrHint =
        if (dragStart != null && dragCurr != null) {
          val dist = hypot(dragStart!!.x - dragCurr!!.x, dragStart!!.y - dragCurr!!.y)
          val pct = ((dist / 320f) * 100f).toInt().coerceIn(0, 100)
          "PUTT POWER $pct% · RELEASE TO SHOOT (PULL SHORT TO CANCEL)"
        } else if (canShoot) {
          if (isTwoPlayer && settings.turnMode == GolfTurnMode.ROTATE_TO_FACE) {
            "ROTATED TO $activeLabel · DRAG BACK ANYWHERE TO PUTT!"
          } else {
            "$activeLabel · DRAG BACK ANYWHERE ON THE GREEN TO PUTT!"
          }
        } else if (snapshot.ballMoving) {
          "BALL IN MOTION..."
        } else {
          "CPU READING THE GREEN..."
        }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          pwrHint,
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = Color(0xFFE2E8F0),
          maxLines = 1,
        )
      }
    }
  }
}
