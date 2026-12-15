package com.example.ui.jumprope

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
import com.example.jumprope.JumpRopeSnapshot
import com.example.model.GameMode
import com.example.model.JumpRopePaletteId
import com.example.model.JumpRopeSettings
import com.example.model.JumpRopeTempo
import com.example.model.JumpRopeVariant
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun JumpRopePauseModal(
  settings: JumpRopeSettings,
  onSelectVariant: (JumpRopeVariant) -> Unit,
  onSelectTempo: (JumpRopeTempo) -> Unit,
  onSelectPalette: (JumpRopePaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.76f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(24.dp)
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(pal.bgBot)
          .border(2.dp, pal.goldAccent, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("ROPE RIVALS PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldAccent)

      Text("ROPE RULES (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        JumpRopeVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.goldAccent,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("STARTING TEMPO (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        JumpRopeTempo.entries.forEach { t ->
          SelectablePill(
            label = t.displayName.uppercase(),
            selected = settings.tempo == t,
            accent = pal.p1Color,
            onClick = { onSelectTempo(t) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("COURT MATERIAL", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        JumpRopePaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName.substringBefore(' '),
            selected = settings.paletteId == p,
            accent = p.p1Color,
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
        colors = ButtonDefaults.buttonColors(containerColor = pal.goldAccent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("rope_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME ROPE DUEL")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART MATCH", color = Color.White)
      }
      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("RETURN TO LOBBY", color = pal.goldAccent)
      }
    }
  }
}

@Composable
fun JumpRopeVictoryModal(
  gameMode: GameMode,
  palette: JumpRopePaletteId,
  snapshot: JumpRopeSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 == true
  val winnerName =
    if (winnerIsP1) "PLAYER 1"
    else if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU"
    else "PLAYER 2"
  val accent = if (winnerIsP1) palette.p1Color else palette.p2Color
  val winJumper = if (winnerIsP1) snapshot.p1 else snapshot.p2

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.80f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(24.dp)
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(palette.bgBot)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(48.dp))
      Text("LAST JUMPER STANDING", style = MonoTabularStyle.copy(fontSize = 11.sp), color = palette.goldAccent)
      Text("$winnerName WINS!", style = MaterialTheme.typography.headlineMedium, color = accent)
      Text(
        "${winJumper.jumpsCleared} JUMPS · ${winJumper.perfectCount} PERFECT · TOP ${snapshot.currentRpm.toInt()} RPM",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color.White,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("rope_rematch_btn"),
      ) {
        Text("REMATCH ROPE DUEL")
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("CHANGE MODE", color = Color.White)
      }
    }
  }
}

@Composable
fun JumpRopeHowToPlayDialog(
  palette: JumpRopePaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgBot,
    title = { Text("How to Play Rope Rivals", color = palette.goldAccent) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Watch the Shadow: Tap JUMP right as the swinging rope's shadow meets the glowing floor strip!", color = Color.White)
        Text("2. Double-Dutch Twists: In Double Twist mode, listen for alerts when the turners speed up or reverse the spin direction!", color = Color.White)
        Text("3. Last One Standing: Tripping costs 1 heart. Keep your streak alive until your rival loses all their hearts!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.goldAccent) }
    },
  )
}
