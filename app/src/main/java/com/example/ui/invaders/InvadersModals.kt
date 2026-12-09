package com.example.ui.invaders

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
import com.example.invaders.InvadersSnapshot
import com.example.model.GameMode
import com.example.model.InvadersModeVariant
import com.example.model.InvadersPaletteId
import com.example.model.InvadersSettings
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun InvadersPauseModal(
  settings: InvadersSettings,
  onSelectPalette: (InvadersPaletteId) -> Unit,
  onSelectVariant: (InvadersModeVariant) -> Unit,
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
          .background(pal.spaceBg)
          .border(2.dp, pal.shieldColor, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("INVADERS PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.shieldColor)

      Text("MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InvadersModeVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.substringBefore(" ").uppercase(),
            selected = settings.variant == v,
            accent = pal.shieldColor,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("CRT PALETTE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        InvadersPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
            selected = settings.paletteId == p,
            accent = p.shieldColor,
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
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("invaders_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = pal.shieldColor, contentColor = Color.Black),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME BATTLE")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RESTART WAVE 1", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = pal.shieldColor)
      }
    }
  }
}

@Composable
fun InvadersVictoryModal(
  gameMode: GameMode,
  palette: InvadersPaletteId,
  snapshot: InvadersSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val isCoop = snapshot.variant == InvadersModeVariant.COOP_DEFENSE
  val winnerIsP1 = snapshot.winnerIsP1 ?: true
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val winColor =
    when {
      isCoop -> if (snapshot.coopVictory == true) palette.shieldColor else palette.ufoColor
      winnerIsP1 -> palette.p1Color
      else -> palette.p2Color
    }
  val title =
    when {
      isCoop && snapshot.coopVictory == true -> "SQUAD VICTORY — EARTH SAVED!"
      isCoop -> "EARTH OVERRUN — TRY AGAIN!"
      winnerIsP1 -> "PLAYER 1 WINS THE RAID!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WON THE RAID!"
      else -> "PLAYER 2 WINS THE RAID!"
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
          .background(palette.spaceBg)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.alienBot, modifier = Modifier.size(48.dp))
      Text("GALACTIC INVADERS", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(title, style = MaterialTheme.typography.titleLarge, color = winColor)
      Text(snapshot.statusBanner, style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
      Text(
        if (isCoop) "Squad Score: ${snapshot.teamScore} (P1 ${snapshot.p1Score} + $oppLabel ${snapshot.p2Score})"
        else "Score: P1 ${snapshot.p1Score}  —  ${snapshot.p2Score} $oppLabel",
        style = MonoTabularStyle.copy(fontSize = 13.sp),
        color = palette.alienBot,
      )
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("invaders_play_again_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = winColor, contentColor = Color.Black),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("PLAY AGAIN")
      }
      OutlinedButton(onClick = onChangeMode, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = Color.White)
      }
    }
  }
}

@Composable
fun InvadersHowToPlayDialog(
  palette: InvadersPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.spaceBg,
    title = { Text("How to Play Galactic Invaders", color = palette.shieldColor) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Slide & hold your finger to steer your starfighter and fire rapid laser bolts.", color = Color(0xFFE2E8F0))
        Text("• Co-Op Wave: Team up with P2 or a CPU wingman to protect your bunkers and clear all alien waves together!", color = palette.shieldColor)
        Text("• Versus Raid: Defend separate galaxies — blasting UFOs or top-row Squids sends bonus attackers to your rival!", color = palette.p2Color)
        Text("• Score Hunter: Battle side-by-side in one shared swarm and outscore your opponent!", color = palette.alienBot)
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("LAUNCH!", color = palette.p1Color) } },
  )
}
