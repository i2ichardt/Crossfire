package com.example.ui.roadrunner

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.RoadRunnerPaletteId
import com.example.model.RoadRunnerSettings
import com.example.roadrunner.RoadObstacleKind
import com.example.roadrunner.RoadObstacleRender
import com.example.roadrunner.RoadPhase
import com.example.roadrunner.RoadRunnerEngine
import com.example.roadrunner.RoadRunnerSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoadRunnerArenaScreen(
  settings: RoadRunnerSettings,
  snapshot: RoadRunnerSnapshot,
  onP1Touch: (Boolean, Float, Float) -> Unit,
  onP2Touch: (Boolean, Float, Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.shoulderColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    // TOP HALF: Player 2 (rotated 180° in 2P Local) or CPU (unrotated in 1P)
    RoadHalfView(
      playerLabel = if (isTwoPlayer) "PLAYER 2" else "CPU (${settings.cpuDifficulty.displayName.uppercase()})",
      score = snapshot.p2Score,
      roundsToWin = snapshot.roundsToWin,
      phase = snapshot.phase,
      armingProgress = snapshot.armingProgress,
      roadDistance = snapshot.roadDistance,
      roadHalfWidth = snapshot.roadHalfWidth,
      centerPath = snapshot.p1CenterPath,
      obstacles = snapshot.obstacles,
      isHolding = snapshot.p2Holding,
      onStartSpot = snapshot.p2OnStartSpot,
      fingerX = snapshot.p2X,
      fingerY = snapshot.p2Y,
      isInteractive = isTwoPlayer,
      lostRound = snapshot.phase == RoadPhase.ROUND_OVER && snapshot.lastRoundWinnerIsP1 == true,
      wonRound = snapshot.phase == RoadPhase.ROUND_OVER && snapshot.lastRoundWinnerIsP1 == false,
      crashReason = snapshot.lastCrashReason,
      crashFlashAlpha = snapshot.crashFlashAlpha,
      accent = palette.p2Color,
      palette = palette,
      onTouchChange = onP2Touch,
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("road_runner_p2_zone")
          .then(if (isTwoPlayer) Modifier.graphicsLayer { rotationZ = 180f } else Modifier),
    )

    // CENTER SEAM BAR
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.78f))
          .border(1.dp, palette.edgeStripeColor.copy(alpha = 0.75f))
          .padding(horizontal = 12.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = "ROUND ${snapshot.currentRound}",
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = palette.edgeStripeColor,
        )
        Text(
          text = "FIRST TO ${snapshot.roundsToWin}",
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = Color.White.copy(alpha = 0.75f),
        )
      }

      val centerTitle =
        when (snapshot.phase) {
          RoadPhase.WAITING_FOR_START ->
            if (isTwoPlayer) "BOTH TOUCH START SPOTS" else "HOLD START SPOT TO DRIVE"
          RoadPhase.ARMING -> "ENGINES LOCKED..."
          RoadPhase.RACING -> "%.2fs".format(snapshot.roundElapsedSec)
          RoadPhase.ROUND_OVER -> snapshot.lastCrashReason ?: "CRASH!"
        }
      Text(
        text = centerTitle,
        style =
          if (snapshot.phase == RoadPhase.RACING) ScoreboardDisplayStyle.copy(fontSize = 23.sp)
          else MaterialTheme.typography.labelLarge,
        color =
          when (snapshot.phase) {
            RoadPhase.RACING -> Color.White
            RoadPhase.ROUND_OVER -> Color(0xFFEF4444)
            else -> palette.edgeStripeColor
          },
      )

      Box(
        modifier =
          Modifier
            .testTag("road_runner_pause_button")
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(palette.shoulderColor)
            .border(1.5.dp, palette.edgeStripeColor, CircleShape)
            .clickable(onClick = onPauseClick),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Pause,
          contentDescription = stringResource(R.string.cd_pause_match),
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }
    }

    // BOTTOM HALF: Player 1
    RoadHalfView(
      playerLabel = "PLAYER 1",
      score = snapshot.p1Score,
      roundsToWin = snapshot.roundsToWin,
      phase = snapshot.phase,
      armingProgress = snapshot.armingProgress,
      roadDistance = snapshot.roadDistance,
      roadHalfWidth = snapshot.roadHalfWidth,
      centerPath = snapshot.p1CenterPath,
      obstacles = snapshot.obstacles,
      isHolding = snapshot.p1Holding,
      onStartSpot = snapshot.p1OnStartSpot,
      fingerX = snapshot.p1X,
      fingerY = snapshot.p1Y,
      isInteractive = true,
      lostRound = snapshot.phase == RoadPhase.ROUND_OVER && snapshot.lastRoundWinnerIsP1 == false,
      wonRound = snapshot.phase == RoadPhase.ROUND_OVER && snapshot.lastRoundWinnerIsP1 == true,
      crashReason = snapshot.lastCrashReason,
      crashFlashAlpha = snapshot.crashFlashAlpha,
      accent = palette.p1Color,
      palette = palette,
      onTouchChange = onP1Touch,
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("road_runner_p1_zone"),
    )
  }
}

@Composable
private fun RoadHalfView(
  playerLabel: String,
  score: Int,
  roundsToWin: Int,
  phase: RoadPhase,
  armingProgress: Float,
  roadDistance: Float,
  roadHalfWidth: Float,
  centerPath: List<Pair<Float, Float>>,
  obstacles: List<RoadObstacleRender>,
  isHolding: Boolean,
  onStartSpot: Boolean,
  fingerX: Float,
  fingerY: Float,
  isInteractive: Boolean,
  lostRound: Boolean,
  wonRound: Boolean,
  crashReason: String?,
  crashFlashAlpha: Float,
  accent: Color,
  palette: RoadRunnerPaletteId,
  onTouchChange: (Boolean, Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clipToBounds()
        .background(palette.shoulderColor)
        .then(
          if (isInteractive) {
            Modifier.pointerInput(Unit) {
              awaitPointerEventScope {
                val activePointers = mutableMapOf<PointerId, Offset>()
                while (true) {
                  val event = awaitPointerEvent()
                  val w = size.width.toFloat().coerceAtLeast(1f)
                  val h = size.height.toFloat().coerceAtLeast(1f)
                  for (change in event.changes) {
                    val inside =
                      change.pressed &&
                        change.position.x >= 0f &&
                        change.position.x <= w &&
                        change.position.y >= 0f &&
                        change.position.y <= h
                    if (inside) {
                      activePointers[change.id] = change.position
                    } else {
                      activePointers.remove(change.id)
                    }
                    change.consume()
                  }
                  val first = activePointers.values.firstOrNull()
                  if (first != null) {
                    onTouchChange(true, (first.x / w).coerceIn(0f, 1f), (first.y / h).coerceIn(0f, 1f))
                  } else {
                    onTouchChange(false, 0.5f, 0.72f)
                  }
                }
              }
            }
          } else {
            Modifier
          }
        ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Scrolling shoulder speed ticks
      val tickSpacingWorld = 0.20f
      val offsetMod = roadDistance % tickSpacingWorld
      var tyWorld = offsetMod
      while (tyWorld <= 1.2f) {
        val py = tyWorld * h
        drawLine(
          color = Color.White.copy(alpha = 0.08f),
          start = Offset(0f, py),
          end = Offset(w, py),
          strokeWidth = 2f,
        )
        tyWorld += tickSpacingWorld
      }

      // Winding asphalt ribbon
      if (centerPath.size >= 2) {
        val hwPx = roadHalfWidth * w
        val roadPoly = Path()
        val leftEdge = Path()
        val rightEdge = Path()
        val centerDashPath = ArrayList<Offset>(centerPath.size)

        centerPath.forEachIndexed { idx, (cxNorm, yNorm) ->
          val cx = cxNorm * w
          val py = yNorm * h
          if (idx == 0) {
            roadPoly.moveTo(cx - hwPx, py)
            leftEdge.moveTo(cx - hwPx, py)
            rightEdge.moveTo(cx + hwPx, py)
          } else {
            roadPoly.lineTo(cx - hwPx, py)
            leftEdge.lineTo(cx - hwPx, py)
            rightEdge.lineTo(cx + hwPx, py)
          }
          centerDashPath.add(Offset(cx, py))
        }
        for (idx in centerPath.indices.reversed()) {
          val (cxNorm, yNorm) = centerPath[idx]
          roadPoly.lineTo(cxNorm * w + hwPx, yNorm * h)
        }
        roadPoly.close()

        // Asphalt surface + curb borders
        drawPath(roadPoly, color = palette.roadColor)
        drawPath(leftEdge, color = palette.edgeStripeColor, style = Stroke(width = 5f))
        drawPath(rightEdge, color = palette.edgeStripeColor, style = Stroke(width = 5f))

        // Scrolling dashed centerline
        val dashPhase = ((roadDistance * 8f).toInt())
        for (i in 0 until centerDashPath.size - 1) {
          if ((i - dashPhase) % 3 == 0) {
            drawLine(
              color = Color.White.copy(alpha = 0.35f),
              start = centerDashPath[i],
              end = centerDashPath[i + 1],
              strokeWidth = 3f,
              cap = StrokeCap.Round,
            )
          }
        }
      }

      // Starting Spot Ring (visible during WAITING_FOR_START & ARMING)
      if (phase == RoadPhase.WAITING_FOR_START || phase == RoadPhase.ARMING) {
        val sx = RoadRunnerEngine.START_X * w
        val sy = RoadRunnerEngine.START_Y * h
        val sr = RoadRunnerEngine.START_SPOT_RADIUS * size.minDimension
        drawCircle(
          color = if (onStartSpot) accent.copy(alpha = 0.30f) else accent.copy(alpha = 0.12f),
          radius = sr,
          center = Offset(sx, sy),
        )
        drawCircle(
          color = if (onStartSpot) accent else Color.White.copy(alpha = 0.65f),
          radius = sr,
          center = Offset(sx, sy),
          style = Stroke(width = 4f),
        )
        if (phase == RoadPhase.ARMING && armingProgress > 0f) {
          drawArc(
            color = palette.edgeStripeColor,
            startAngle = -90f,
            sweepAngle = armingProgress * 360f,
            useCenter = false,
            topLeft = Offset(sx - sr * 1.15f, sy - sr * 1.15f),
            size = Size(sr * 2.30f, sr * 2.30f),
            style = Stroke(width = 6f, cap = StrokeCap.Round),
          )
        }
      }

      // Scrolling Obstacles
      for (obs in obstacles) {
        val ox = obs.x * w
        val oy = obs.y * h
        val or = obs.radius * size.minDimension
        when (obs.kind) {
          RoadObstacleKind.CONE -> {
            val tri =
              Path().apply {
                moveTo(ox, oy - or * 1.05f)
                lineTo(ox + or * 0.95f, oy + or * 0.85f)
                lineTo(ox - or * 0.95f, oy + or * 0.85f)
                close()
              }
            drawPath(tri, color = palette.obstacleColor)
            drawCircle(Color.White, radius = or * 0.26f, center = Offset(ox, oy + or * 0.15f))
          }
          RoadObstacleKind.BARRIER -> {
            drawRoundRect(
              color = palette.obstacleColor,
              topLeft = Offset(ox - or * 1.15f, oy - or * 0.58f),
              size = Size(or * 2.30f, or * 1.16f),
              cornerRadius = CornerRadius(6f, 6f),
            )
            drawLine(
              color = Color.White,
              start = Offset(ox - or * 0.7f, oy),
              end = Offset(ox + or * 0.7f, oy),
              strokeWidth = 4f,
            )
          }
          RoadObstacleKind.SPIKE -> {
            val spike =
              Path().apply {
                for (i in 0 until 10) {
                  val ang = (i * PI / 5.0).toFloat()
                  val rad = if (i % 2 == 0) or * 1.1f else or * 0.52f
                  val px = ox + cos(ang) * rad
                  val py = oy + sin(ang) * rad
                  if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
              }
            drawPath(spike, color = Color(0xFFEF4444))
            drawCircle(Color.White, radius = or * 0.25f, center = Offset(ox, oy))
          }
        }
      }

      // Player Runner Finger Marker
      if (isHolding || phase == RoadPhase.ROUND_OVER) {
        val fx = fingerX * w
        val fy = fingerY * h
        val fr = RoadRunnerEngine.FINGER_RADIUS * size.minDimension
        if (lostRound && crashFlashAlpha > 0f) {
          drawCircle(
            color = Color(0xFFEF4444).copy(alpha = crashFlashAlpha * 0.65f),
            radius = fr * (1.8f + (1f - crashFlashAlpha) * 3.5f),
            center = Offset(fx, fy),
            style = Stroke(width = 6f),
          )
        }
        drawCircle(color = accent.copy(alpha = 0.28f), radius = fr * 1.65f, center = Offset(fx, fy))
        drawCircle(color = accent, radius = fr, center = Offset(fx, fy))
        drawCircle(color = Color.White, radius = fr * 0.42f, center = Offset(fx, fy))
      }

      // Crash tint wash
      if (lostRound && crashFlashAlpha > 0f) {
        drawRect(color = Color(0xFFEF4444).copy(alpha = crashFlashAlpha * 0.28f))
      } else if (wonRound && crashFlashAlpha > 0f) {
        drawRect(color = accent.copy(alpha = crashFlashAlpha * 0.16f))
      }
    }

    // HUD Header + Status Prompts
    Column(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = playerLabel,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
          color = accent,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
          for (i in 0 until roundsToWin) {
            Box(
              modifier =
                Modifier
                  .size(11.dp)
                  .clip(CircleShape)
                  .background(if (i < score) accent else Color.White.copy(alpha = 0.16f))
                  .border(1.dp, accent, CircleShape)
            )
          }
          Spacer(Modifier.width(4.dp))
          Text(
            text = "$score/$roundsToWin",
            style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }

      when (phase) {
        RoadPhase.WAITING_FOR_START -> {
          Text(
            text =
              when {
                !isInteractive -> if (onStartSpot) "CPU ON START SPOT" else "CPU WAITING..."
                onStartSpot -> "ON START SPOT! HOLD STEADY"
                else -> "PUT FINGER ON START SPOT"
              },
            style = MaterialTheme.typography.titleLarge,
            color = if (onStartSpot) accent else Color.White,
            textAlign = TextAlign.Center,
            modifier =
              Modifier
                .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
        RoadPhase.ARMING -> {
          val pct = (armingProgress * 100).toInt()
          Text(
            text = "HOLD SPOT · $pct%",
            style = MaterialTheme.typography.titleLarge,
            color = palette.edgeStripeColor,
            modifier =
              Modifier
                .background(Color.Black.copy(alpha = 0.60f), CircleShape)
                .padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
        RoadPhase.RACING -> Unit
        RoadPhase.ROUND_OVER -> {
          Text(
            text = if (wonRound) "LAST ONE STANDING!" else crashReason ?: "ELIMINATED!",
            style = MaterialTheme.typography.headlineSmall,
            color = if (wonRound) accent else Color(0xFFEF4444),
            textAlign = TextAlign.Center,
            modifier =
              Modifier
                .background(Color.Black.copy(alpha = 0.72f), CircleShape)
                .padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }
      }

      Box(modifier = Modifier.size(1.dp))
    }
  }
}
