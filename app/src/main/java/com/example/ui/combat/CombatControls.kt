package com.example.ui.combat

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
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CombatPaletteId
import com.example.model.CpuDifficulty
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.hypot

@Composable
fun TankControlDeck(
  playerLabel: String,
  score: Int,
  targetScore: Int,
  activeShells: Int,
  tankColor: Color,
  palette: CombatPaletteId,
  isPlayerOne: Boolean,
  ricochetEnabled: Boolean,
  invisibleMode: Boolean,
  onStickChange: (Float, Float, Float) -> Unit,
  onFireDown: () -> Unit,
  onFireUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val stickTag = if (isPlayerOne) "combat_p1_stick" else "combat_p2_stick"
  val fireTag = if (isPlayerOne) "combat_p1_fire" else "combat_p2_fire"

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Left: 360-degree Steering & Drive Thumbstick
    TankThumbstick(
      accent = tankColor,
      hudBg = palette.hudBg,
      wallColor = palette.wallColor,
      contentDescription = "$playerLabel tank steering stick",
      onStickChange = onStickChange,
      modifier = Modifier.testTag(stickTag),
    )

    // Center: Retro Atari Scoreboard Pill + Active Shell Pips
    Column(
      modifier =
        Modifier
          .weight(1f)
          .padding(horizontal = 8.dp)
          .background(palette.hudBg.copy(alpha = 0.92f), RoundedCornerShape(12.dp))
          .border(1.5.dp, palette.wallColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp),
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
          color = tankColor,
        )
        Text(
          text = "$score / $targetScore",
          style = ScoreboardDisplayStyle.copy(fontSize = 19.sp),
          color = Color.White,
        )
      }

      Spacer(Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          val readyShells = (2 - activeShells).coerceIn(0, 2)
          for (i in 0 until 2) {
            Box(
              modifier =
                Modifier
                  .width(16.dp)
                  .height(6.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(if (i < readyShells) tankColor else Color.White.copy(alpha = 0.18f))
            )
          }
        }
        val modeTag =
          buildString {
            if (ricochetEnabled) append("BOUNCE")
            if (ricochetEnabled && invisibleMode) append("·")
            if (invisibleMode) append("STEALTH")
            if (!ricochetEnabled && !invisibleMode) append("DIRECT")
          }
        Text(
          text = modeTag,
          style = MonoTabularStyle.copy(fontSize = 9.sp),
          color = palette.wallColor,
        )
      }
    }

    // Right: Fire Cannon Button
    TankFireButton(
      accent = tankColor,
      hudBg = palette.hudBg,
      contentDescription = "$playerLabel fire cannon",
      onFireDown = onFireDown,
      onFireUp = onFireUp,
      modifier = Modifier.testTag(fireTag),
    )
  }
}

@Composable
fun CombatCpuBar(
  difficulty: CpuDifficulty,
  cpuStatus: String,
  score: Int,
  targetScore: Int,
  palette: CombatPaletteId,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .background(palette.hudBg.copy(alpha = 0.94f), RoundedCornerShape(12.dp))
        .border(1.5.dp, palette.wallColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier =
          Modifier
            .size(10.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(palette.p2TankColor)
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = "CPU · ${difficulty.displayName.uppercase()}",
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
        color = palette.p2TankColor,
      )
      Spacer(Modifier.width(8.dp))
      Box(
        modifier =
          Modifier
            .background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(5.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
      ) {
        Text(
          text = cpuStatus,
          style = MonoTabularStyle.copy(fontSize = 9.sp),
          color = palette.wallColor,
        )
      }
    }

    Text(
      text = "$score / $targetScore",
      style = ScoreboardDisplayStyle.copy(fontSize = 19.sp),
      color = Color.White,
    )
  }
}

@Composable
private fun TankThumbstick(
  accent: Color,
  hudBg: Color,
  wallColor: Color,
  contentDescription: String,
  onStickChange: (Float, Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var knobNorm by remember { mutableStateOf(Offset.Zero) }

  Box(
    modifier =
      modifier
        .size(78.dp)
        .minimumInteractiveComponentSize()
        .semantics { this.contentDescription = contentDescription }
        .clip(CircleShape)
        .background(hudBg)
        .border(2.dp, accent.copy(alpha = 0.7f), CircleShape)
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
              down.consume()
              val cx = size.width * 0.5f
              val cy = size.height * 0.5f
              val maxR = minOf(cx, cy) * 0.75f

              fun update(pos: Offset) {
                val dx = pos.x - cx
                val dy = pos.y - cy
                val dist = hypot(dx, dy).coerceAtLeast(1e-4f)
                val clamped = minOf(dist, maxR)
                val nx = dx / dist
                val ny = dy / dist
                val mag = (clamped / maxR).coerceIn(0f, 1f)
                knobNorm = Offset(nx * mag, ny * mag)
                onStickChange(nx, ny, mag)
              }

              update(down.position)
              val pid = down.id
              while (true) {
                val ev = awaitPointerEvent()
                val tracked = ev.changes.firstOrNull { it.id == pid }
                if (tracked == null || !tracked.pressed) {
                  knobNorm = Offset.Zero
                  onStickChange(0f, 0f, 0f)
                  break
                }
                tracked.consume()
                update(tracked.position)
              }
            }
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
      val c = Offset(size.width * 0.5f, size.height * 0.5f)
      val r = size.minDimension * 0.44f
      // Crosshair notches
      drawLine(wallColor.copy(alpha = 0.35f), Offset(c.x, 2f), Offset(c.x, size.height - 2f), strokeWidth = 2f)
      drawLine(wallColor.copy(alpha = 0.35f), Offset(2f, c.y), Offset(size.width - 2f, c.y), strokeWidth = 2f)
      // Knob
      val knobCenter = Offset(c.x + knobNorm.x * r * 0.75f, c.y + knobNorm.y * r * 0.75f)
      drawCircle(color = accent.copy(alpha = 0.28f), radius = r * 0.52f, center = knobCenter)
      drawCircle(color = accent, radius = r * 0.34f, center = knobCenter)
    }
  }
}

@Composable
private fun TankFireButton(
  accent: Color,
  hudBg: Color,
  contentDescription: String,
  onFireDown: () -> Unit,
  onFireUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pressed by remember { mutableStateOf(false) }
  val scale by
    animateFloatAsState(
      targetValue = if (pressed) 0.90f else 1f,
      animationSpec = spring(stiffness = 700f),
      label = "tankFireScale",
    )

  Box(
    modifier =
      modifier
        .size(78.dp)
        .minimumInteractiveComponentSize()
        .semantics { this.contentDescription = contentDescription }
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(CircleShape)
        .background(if (pressed) accent else hudBg)
        .border(2.5.dp, accent, CircleShape)
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val down = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
              down.consume()
              pressed = true
              onFireDown()
              val pid = down.id
              while (true) {
                val ev = awaitPointerEvent()
                val tracked = ev.changes.firstOrNull { it.id == pid }
                if (tracked == null || !tracked.pressed) break
                tracked.consume()
              }
              pressed = false
              onFireUp()
            }
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = Icons.Filled.LocalFireDepartment,
        contentDescription = null,
        tint = if (pressed) hudBg else accent,
        modifier = Modifier.size(22.dp),
      )
      Text(
        text = "FIRE",
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
        color = if (pressed) hudBg else accent,
      )
    }
  }
}
