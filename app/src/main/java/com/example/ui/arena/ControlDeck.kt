package com.example.ui.arena

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.ArenaGeometry
import com.example.engine.TurretState
import com.example.model.CpuDifficulty
import com.example.ui.theme.ArenaPalette
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PlayerControlDeck(
  playerLabel: String,
  score: Int,
  targetGoalLimit: Int,
  turret: TurretState,
  accent: Color,
  glow: Color,
  palette: ArenaPalette,
  isPlayerOne: Boolean,
  onAimAngleChange: (Float) -> Unit,
  onFireDown: () -> Unit,
  onFireUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val aimTag = if (isPlayerOne) "p1_aim_pad" else "p2_aim_pad"
  val fireTag = if (isPlayerOne) "p1_fire_button" else "p2_fire_button"
  val aimCd = stringResource(if (isPlayerOne) R.string.cd_p1_aim_pad else R.string.cd_p2_aim_pad)
  val fireCd = stringResource(if (isPlayerOne) R.string.cd_p1_fire else R.string.cd_p2_fire)

  // Open-center corner pod layout: Aim Dial (left) and Fire Button (right) sit at the outer corners
  // while the slim telemetry pill hugs the outer edge, keeping the center sightline to your gun wide open.
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 2.dp),
    verticalAlignment = Alignment.Bottom,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Left Corner Pod: Circular Swivel Aim Pad (independent pointerInput)
    AimDialPad(
      angleDeg = turret.targetAngleDeg,
      accent = accent,
      glow = glow,
      palette = palette,
      contentDescription = aimCd,
      onAimAngleChange = onAimAngleChange,
      modifier = Modifier.testTag(aimTag),
    )

    // Slim Center Telemetry Pill (low-profile, tucked away from the gun bay)
    Column(
      modifier =
        Modifier
          .weight(1f)
          .padding(horizontal = 8.dp)
          .background(palette.surface.copy(alpha = 0.88f), RoundedCornerShape(12.dp))
          .border(1.dp, palette.surfaceBorder, RoundedCornerShape(12.dp))
          .padding(horizontal = 10.dp, vertical = 5.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = playerLabel,
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
          color = accent,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "${if (turret.angleDeg >= 0f) "+" else ""}${turret.angleDeg.roundToInt()}°",
            style = MonoTabularStyle.copy(fontSize = 11.sp),
            color = palette.textSecondary,
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "$score/$targetGoalLimit",
            style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
            color = palette.textPrimary,
          )
        }
      }

      Spacer(Modifier.height(4.dp))

      AmmoTrayBar(
        ammoCount = turret.ammoCount,
        maxAmmo = ArenaGeometry.TOTAL_BEARINGS_PER_PLAYER,
        accent = accent,
        palette = palette,
      )
    }

    // Right Corner Pod: Tactile Fire Button with recoil & hold-to-rapid-fire (independent pointerInput)
    TactileFireButton(
      ammoCount = turret.ammoCount,
      recoilProgress = turret.recoilProgress,
      accent = accent,
      glow = glow,
      palette = palette,
      contentDescription = fireCd,
      onFireDown = onFireDown,
      onFireUp = onFireUp,
      modifier = Modifier.testTag(fireTag),
    )
  }
}

@Composable
fun CpuTelemetryBar(
  difficulty: CpuDifficulty,
  cpuStatusLabel: String,
  score: Int,
  targetGoalLimit: Int,
  turret: TurretState,
  palette: ArenaPalette,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(palette.surface.copy(alpha = 0.90f), RoundedCornerShape(14.dp))
        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(palette.p2Accent)
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = "CPU · ${difficulty.displayName.uppercase()}",
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
          color = palette.p2Accent,
        )
        Spacer(Modifier.width(6.dp))
        Box(
          modifier =
            Modifier
              .background(palette.surfaceElevated, RoundedCornerShape(5.dp))
              .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
          Text(
            text = cpuStatusLabel,
            style = MonoTabularStyle.copy(fontSize = 9.sp),
            color = palette.p2Glow,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "${if (turret.angleDeg >= 0f) "+" else ""}${turret.angleDeg.roundToInt()}°",
          style = MonoTabularStyle.copy(fontSize = 11.sp),
          color = palette.textSecondary,
        )
        Spacer(Modifier.width(10.dp))
        Text(
          text = "$score/$targetGoalLimit",
          style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
          color = palette.textPrimary,
        )
      }
    }

    Spacer(Modifier.height(4.dp))

    AmmoTrayBar(
      ammoCount = turret.ammoCount,
      maxAmmo = ArenaGeometry.TOTAL_BEARINGS_PER_PLAYER,
      accent = palette.p2Accent,
      palette = palette,
    )
  }
}

@Composable
private fun AmmoTrayBar(
  ammoCount: Int,
  maxAmmo: Int,
  accent: Color,
  palette: ArenaPalette,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      for (i in 0 until maxAmmo) {
        val active = i < ammoCount
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(6.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(if (active) accent else palette.surfaceBorder.copy(alpha = 0.45f))
        )
      }
    }
    Spacer(Modifier.width(6.dp))
    Text(
      text = "%02d".format(ammoCount),
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = if (ammoCount > 0) palette.textPrimary else palette.p2Accent,
    )
  }
}

@Composable
private fun AimDialPad(
  angleDeg: Float,
  accent: Color,
  glow: Color,
  palette: ArenaPalette,
  contentDescription: String,
  onAimAngleChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(74.dp)
        .minimumInteractiveComponentSize()
        .semantics { this.contentDescription = contentDescription }
        .clip(CircleShape)
        .background(palette.surfaceElevated)
        .border(1.5.dp, accent.copy(alpha = 0.65f), CircleShape)
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
              down.consume()
              val cx = size.width * 0.5f
              val cy = size.height * 0.5f
              val r = minOf(cx, cy)

              fun updateFromPos(pos: Offset) {
                val dx = pos.x - cx
                val dy = pos.y - cy
                val effY = if (dy < -r * 0.12f) -dy else r * 0.56f
                val rad = atan2(dx, effY)
                val deg = (rad * (180f / PI.toFloat())).coerceIn(-68f, 68f)
                onAimAngleChange(deg)
              }

              updateFromPos(down.position)
              val activeId = down.id
              while (true) {
                val event = awaitPointerEvent()
                val tracked = event.changes.firstOrNull { it.id == activeId }
                if (tracked == null || !tracked.pressed) {
                  break
                }
                tracked.consume()
                updateFromPos(tracked.position)
              }
            }
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(7.dp)) {
      val c = Offset(size.width * 0.5f, size.height * 0.5f)
      val r = size.minDimension * 0.48f

      // Swept aim arc (-68..+68)
      drawArc(
        color = palette.surfaceBorder,
        startAngle = 270f - 68f,
        sweepAngle = 136f,
        useCenter = false,
        style = Stroke(width = 3.5f, cap = StrokeCap.Round),
      )

      // Active needle
      val rad = angleDeg * (PI.toFloat() / 180f)
      val tip = Offset(c.x + sin(rad) * r * 0.88f, c.y - cos(rad) * r * 0.88f)
      drawLine(
        color = glow,
        start = c,
        end = tip,
        strokeWidth = 3f,
        cap = StrokeCap.Round,
      )
      drawCircle(color = accent, radius = 7.5f, center = tip)
      drawCircle(color = palette.textPrimary, radius = 4f, center = c)
    }
  }
}

@Composable
private fun TactileFireButton(
  ammoCount: Int,
  recoilProgress: Float,
  accent: Color,
  glow: Color,
  palette: ArenaPalette,
  contentDescription: String,
  onFireDown: () -> Unit,
  onFireUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var isPressed by remember { mutableStateOf(false) }
  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.90f else 1f - recoilProgress * 0.06f,
      animationSpec = spring(stiffness = 700f),
      label = "fireScale",
    )

  val hasAmmo = ammoCount > 0
  Box(
    modifier =
      modifier
        .size(74.dp)
        .minimumInteractiveComponentSize()
        .semantics { this.contentDescription = contentDescription }
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
          translationY = recoilProgress * 4f
        }
        .clip(CircleShape)
        .background(
          brush =
            Brush.radialGradient(
              colors =
                if (hasAmmo) {
                  listOf(glow.copy(alpha = 0.92f), accent.copy(alpha = 0.85f), palette.surfaceElevated)
                } else {
                  listOf(palette.surfaceElevated, palette.surface)
                }
            )
        )
        .border(
          width = 2.dp,
          color = if (hasAmmo) glow else palette.surfaceBorder,
          shape = CircleShape,
        )
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
              down.consume()
              isPressed = true
              onFireDown()
              val pointerId = down.id
              while (true) {
                val event = awaitPointerEvent()
                val tracked = event.changes.firstOrNull { it.id == pointerId }
                if (tracked == null || !tracked.pressed) {
                  break
                }
                tracked.consume()
              }
              isPressed = false
              onFireUp()
            }
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = Icons.Filled.GpsFixed,
        contentDescription = null,
        tint = if (hasAmmo) palette.background else palette.textSecondary,
        modifier = Modifier.size(22.dp),
      )
      Spacer(Modifier.height(1.dp))
      Text(
        text = if (hasAmmo) "FIRE" else "WAIT",
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
        color = if (hasAmmo) palette.background else palette.textSecondary,
      )
    }
  }
}
