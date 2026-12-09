package com.example.ui.slingshotsiege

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
import com.example.model.SiegeFortressVariant
import com.example.model.SlingshotSiegePaletteId
import com.example.model.SlingshotSiegeSettings
import com.example.slingshotsiege.SlingshotSiegeSnapshot
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun SlingshotSiegePauseModal(
  settings: SlingshotSiegeSettings,
  onSelectPalette: (SlingshotSiegePaletteId) -> Unit,
  onSelectVariant: (SiegeFortressVariant) -> Unit,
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
          .background(pal.skyTop)
          .border(2.dp, pal.goldColor, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("SLINGSHOT SIEGE PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldColor)

      Text("FORTRESS STYLE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SiegeFortressVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.substringBefore(" "),
            selected = settings.variant == v,
            accent = pal.p1Color,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("VALLEY THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SlingshotSiegePaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
            selected = settings.paletteId == p,
            accent = p.goldColor,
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
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("siege_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = pal.skyTop),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME SIEGE")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RESTART SIEGE", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = pal.goldColor)
      }
    }
  }
}

@Composable
fun SlingshotSiegeVictoryModal(
  gameMode: GameMode,
  palette: SlingshotSiegePaletteId,
  snapshot: SlingshotSiegeSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 ?: true
  val winColor = if (winnerIsP1) palette.p1Color else palette.p2Color
  val title =
    when {
      winnerIsP1 -> "PLAYER 1 CRUSHED THE SIEGE!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WON THE SIEGE!"
      else -> "PLAYER 2 CRUSHED THE SIEGE!"
    }
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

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
          .background(palette.skyTop)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = winColor, modifier = Modifier.size(48.dp))
      Text("SLINGSHOT SIEGE", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(title, style = MaterialTheme.typography.titleLarge, color = winColor)
      Text(
        "Fortresses: P1 ${snapshot.p1Lane.fortressesCleared}/${snapshot.targetFortresses}  ·  $oppLabel ${snapshot.p2Lane.fortressesCleared}/${snapshot.targetFortresses}",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color.White,
      )
      Text(
        "Shots fired: P1 ${snapshot.p1Lane.shotsFired} vs $oppLabel ${snapshot.p2Lane.shotsFired}",
        style = MonoTabularStyle.copy(fontSize = 12.sp),
        color = Color(0xFF94A3B8),
      )
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("siege_play_again_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = winColor, contentColor = palette.skyTop),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("SIEGE AGAIN")
      }
      OutlinedButton(onClick = onChangeMode, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = Color.White)
      }
    }
  }
}

@Composable
fun SlingshotSiegeHowToPlayDialog(
  palette: SlingshotSiegePaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.skyTop,
    title = { Text("How to Play Slingshot Siege", color = palette.goldColor) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Drag back near the wooden slingshot to stretch the band and line up the dotted gravity arc.", color = Color(0xFFE2E8F0))
        Text("• Release to launch a boulder! Smash wood, stone, glass, and explosive red TNT kegs.", color = Color(0xFFE2E8F0))
        Text("• Crush all 3 golden Crown targets in each fortress faster than your rival to win!", color = Color(0xFFE2E8F0))
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.p1Color) } },
  )
}
