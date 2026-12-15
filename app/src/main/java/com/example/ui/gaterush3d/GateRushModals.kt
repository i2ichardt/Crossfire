package com.example.ui.gaterush3d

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
import com.example.gaterush3d.GateRushSnapshot
import com.example.model.GameMode
import com.example.model.GateRushCourseLength
import com.example.model.GateRushPaletteId
import com.example.model.GateRushSettings
import com.example.model.GateRushVariant
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun GateRushPauseModal(
  settings: GateRushSettings,
  onSelectVariant: (GateRushVariant) -> Unit,
  onSelectCourseLength: (GateRushCourseLength) -> Unit,
  onSelectPalette: (GateRushPaletteId) -> Unit,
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
          .background(pal.skyHorizon)
          .border(2.dp, pal.stickGateColor, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("CROWD RUSH 3D PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.stickGateColor)

      Text("UPGRADE MODE (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GateRushVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.stickGateColor,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("BRIDGE LENGTH (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GateRushCourseLength.entries.forEach { len ->
          SelectablePill(
            label = len.displayName.substringBefore(' ').uppercase(),
            selected = settings.courseLength == len,
            accent = pal.goodGateColor,
            onClick = { onSelectCourseLength(len) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("3D WORLD THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GateRushPaletteId.entries.forEach { p ->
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
        colors = ButtonDefaults.buttonColors(containerColor = pal.stickGateColor, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("gate_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME 3D RUN")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART BRIDGE", color = Color.White)
      }
      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("RETURN TO LOBBY", color = pal.stickGateColor)
      }
    }
  }
}

@Composable
fun GateRushVictoryModal(
  gameMode: GameMode,
  palette: GateRushPaletteId,
  snapshot: GateRushSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 == true
  val winnerName =
    if (winnerIsP1) "PLAYER 1"
    else if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU"
    else "PLAYER 2"
  val accent = if (winnerIsP1) palette.p1Color else palette.p2Color
  val winRunner = if (winnerIsP1) snapshot.p1 else snapshot.p2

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
          .background(palette.skyHorizon)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.stickGateColor, modifier = Modifier.size(48.dp))
      Text("LAST ONE STANDING", style = MonoTabularStyle.copy(fontSize = 11.sp), color = palette.stickGateColor)
      Text("$winnerName WINS!", style = MaterialTheme.typography.headlineMedium, color = accent)
      Text(
        "SURVIVORS ×${winRunner.units} · ${winRunner.stickWeaponName.uppercase()} (LVL ${winRunner.stickLevel}) · ${snapshot.elapsedSec.toInt()}S",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color.White,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("gate_rematch_btn"),
      ) {
        Text("RUN IT BACK")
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
fun GateRushHowToPlayDialog(
  palette: GateRushPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.skyHorizon,
    title = { Text("How to Play Crowd Rush 3D", color = palette.stickGateColor) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Auto-Run & Steer: Your squad runs forward automatically down the 3D sky-bridge. Slide your finger or hold ◀ / ▶ to steer left and right.", color = Color.White)
        Text("2. Pick Smart Gates: Pass through emerald ×2 / +N gates to grow your army, and gold STICK gates to upgrade your hero's weapon! Avoid red ÷2 / -N gates and spikes.", color = Color.White)
        Text("3. Boss Clash & Last One Standing: At the end of the bridge your squad storms the Giant Boss Titan. If both survive, your armies collide — last fighter standing wins!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.stickGateColor) }
    },
  )
}
