package com.example.ui.parallax

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalArenaPalette

/** Settings for the 3D tilt effect: intensity, glass reflections and recentering. */
@Composable
fun MotionSettingsDialog(onDismiss: () -> Unit) {
  val palette = LocalArenaPalette.current
  val intensity = MotionPreferences.intensity
  val glass = MotionPreferences.glassReflections

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.surfaceElevated,
    titleContentColor = palette.textPrimary,
    textContentColor = palette.textSecondary,
    title = { Text("3D Tilt & Display") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TiltPreview()
        Text(statusLine(), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)

        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Tilt depth", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
          ParallaxIntensity.entries.forEach { option ->
            val selected = option == intensity
            Row(
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) palette.p1Accent.copy(alpha = 0.14f) else Color.Transparent)
                .selectable(selected = selected, role = Role.RadioButton, onClick = { MotionPreferences.updateIntensity(option) })
                .padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              RadioButton(selected = selected, onClick = null)
              Spacer(Modifier.width(10.dp))
              Column {
                Text(option.label, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                Text(option.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              }
            }
          }
        }

        Row(
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Switch) { MotionPreferences.updateGlassReflections(!glass) }
            .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(Modifier.weight(1f)) {
            Text("Glass reflections", style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
            Text("Arcade-glass sheen over every playfield", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
          }
          Switch(checked = glass, onCheckedChange = null)
        }

        OutlinedButton(
          onClick = { DeviceTilt.recenter() },
          enabled = DeviceTilt.active,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Filled.CenterFocusStrong, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Recenter to how I'm holding it")
        }
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("Done", color = palette.p1Accent) } },
  )
}

private fun statusLine(): String =
  when {
    DeviceTilt.reducedMotion -> "Paused because \"Remove animations\" is on in your system accessibility settings."
    MotionPreferences.intensity == ParallaxIntensity.OFF -> "Tilt effect is off."
    DeviceTilt.source == TiltSource.ROTATION_VECTOR -> "Using your gyroscope. Tilt your phone to look around the scene."
    DeviceTilt.source == TiltSource.ACCELEROMETER -> "Using your accelerometer. Tilt your phone to look around the scene."
    DeviceTilt.source == TiltSource.POINTER -> "No motion sensor found, so the view follows your mouse or trackpad."
    else -> "Tilt effect is starting…"
  }

/** A tiny live card that leans with the phone so players can feel the setting instantly. */
@Composable
private fun TiltPreview() {
  val palette = LocalArenaPalette.current
  Box(Modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
    Box(
      Modifier
        .size(width = 150.dp, height = 84.dp)
        .tiltCard(RoundedCornerShape(16.dp), maxDegrees = 14f)
        .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(palette.p1Accent.copy(alpha = 0.55f), palette.surface, palette.p2Accent.copy(alpha = 0.55f))))
        .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        Modifier
          .size(26.dp)
          .graphicsLayer {
            translationX = -DeviceTilt.x * 14.dp.toPx()
            translationY = DeviceTilt.y * 10.dp.toPx()
          }
          .clip(CircleShape)
          .background(palette.starPuckFill)
      )
    }
  }
}
