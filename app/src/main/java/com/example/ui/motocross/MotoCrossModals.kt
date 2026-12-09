package com.example.ui.motocross

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.MotoCrossPaletteId
import com.example.model.MotoCrossSettings
import com.example.model.MotoCrossTrackVariant
import com.example.motocross.MotoCrossSnapshot
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun MotoCrossPauseModal(
  settings: MotoCrossSettings,
  onSelectPalette: (MotoCrossPaletteId) -> Unit,
  onSelectVariant: (MotoCrossTrackVariant) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(24.dp)
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(pal.railColor)
          .border(2.dp, pal.rampStripe, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("NITRO MOTO PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.rampStripe)

      Text("STADIUM TRACK", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MotoCrossTrackVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.substringBefore(" ").uppercase(),
            selected = settings.variant == v,
            accent = pal.rampStripe,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("DIRT PALETTE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MotoCrossPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
            selected = settings.paletteId == p,
            accent = p.rampStripe,
            onClick = { onSelectPalette(p) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Sound Effects", color = Color.White)
        Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("moto_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = pal.rampStripe, contentColor = Color.Black),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME RACE")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RESTART HEAT", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = pal.rampStripe)
      }
    }
  }
}

@Composable
fun MotoCrossVictoryModal(
  gameMode: GameMode,
  palette: MotoCrossPaletteId,
  snapshot: MotoCrossSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 ?: true
  val winColor = if (winnerIsP1) palette.p1Color else palette.p2Color
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    when {
      winnerIsP1 -> "PLAYER 1 CHECKERED FLAG!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WON THE HEAT!"
      else -> "PLAYER 2 CHECKERED FLAG!"
    }

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(24.dp)
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(palette.railColor)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.rampStripe, modifier = Modifier.size(48.dp))
      Text("NITRO MOTO", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(title, style = MaterialTheme.typography.titleLarge, color = winColor)
      Text(
        "Laps Completed: ${snapshot.targetLaps}  ·  Time: ${"%.1f".format(snapshot.elapsedSec)}s",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color.White,
      )
      Text(
        "P1 vs $oppLabel on shared track",
        style = MonoTabularStyle.copy(fontSize = 12.sp),
        color = palette.rampStripe,
      )
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("moto_play_again_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = winColor, contentColor = Color.Black),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RACE AGAIN")
      }
      OutlinedButton(onClick = onChangeMode, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = Color.White)
      }
    }
  }
}

@Composable
fun MotoCrossHowToPlayDialog(
  palette: MotoCrossPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.railColor,
    title = { Text("How to Play Nitro Moto", color = palette.rampStripe) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Vertical Split-Screen POV: P1 plays from the Left edge and P2 plays from the Right edge — each side faces away from its player!", color = Color(0xFFE2E8F0))
        Text("• Right thumb holds GAS (A) or TURBO (B) — watch your Engine TEMP bar or you'll OVERHEAT!", color = Color(0xFFE2E8F0))
        Text("• Left thumb shifts lanes with ▲ / ▼ (or swipe) to hit cyan >> COOL STRIPS and dodge mud patches.", color = palette.coolColor)
        Text("• Hold TILT UP with your left thumb to hop hurdles and balance mid-air off ramps for a Clean Landing burst!", color = palette.rampStripe)
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("DROP THE GATE!", color = palette.p1Color) } },
  )
}
