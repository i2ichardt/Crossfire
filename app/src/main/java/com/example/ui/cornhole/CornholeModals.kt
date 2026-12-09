package com.example.ui.cornhole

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
import com.example.cornhole.CornholeSnapshot
import com.example.model.CornholeControlMode
import com.example.model.CornholePaletteId
import com.example.model.CornholeSettings
import com.example.model.CornholeVariant
import com.example.model.GameMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun CornholePauseModal(
  settings: CornholeSettings,
  onSelectControlMode: (CornholeControlMode) -> Unit,
  onSelectPalette: (CornholePaletteId) -> Unit,
  onSelectVariant: (CornholeVariant) -> Unit,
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
          .background(pal.turfDark)
          .border(2.dp, pal.accentGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("CORNHOLE PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.accentGold)

      Text("THROW MECHANIC", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CornholeControlMode.entries.forEach { m ->
          SelectablePill(
            label = m.displayName.uppercase(),
            selected = settings.controlMode == m,
            accent = pal.accentGold,
            onClick = { onSelectControlMode(m) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("BOARD RULE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CornholeVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.p1Color,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("COURT PALETTE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CornholePaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
            selected = settings.paletteId == p,
            accent = p.accentGold,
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
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("cornhole_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = pal.accentGold, contentColor = Color.Black),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME TOSSING")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RESTART MATCH", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = pal.accentGold)
      }
    }
  }
}

@Composable
fun CornholeVictoryModal(
  gameMode: GameMode,
  palette: CornholePaletteId,
  snapshot: CornholeSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 ?: true
  val winColor = if (winnerIsP1) palette.p1Color else palette.p2Color
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    when {
      winnerIsP1 -> "PLAYER 1 WINS CORNHOLE!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU TOOK THE BOARD!"
      else -> "PLAYER 2 WINS CORNHOLE!"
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
          .background(palette.turfDark)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(48.dp))
      Text("CORNHOLE TOSS", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(title, style = MaterialTheme.typography.titleLarge, color = winColor)
      Text(
        "Final Score: P1 ${snapshot.p1Score}  —  ${snapshot.p2Score} $oppLabel",
        style = MonoTabularStyle.copy(fontSize = 15.sp),
        color = Color.White,
      )
      Text(
        "Cornholes Sunk: ${snapshot.totalCornholes}",
        style = MonoTabularStyle.copy(fontSize = 12.sp),
        color = palette.accentGold,
      )
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("cornhole_play_again_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = winColor, contentColor = Color.White),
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
fun CornholeHowToPlayDialog(
  palette: CornholePaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.turfDark,
    title = { Text("How to Play Cornhole Toss", color = palette.accentGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Choose your style in Lobby or Pause: Slingshot (pull back & judge power by feel) or Flick (swipe forward off the apron).", color = Color(0xFFE2E8F0))
        Text("• Sink a beanbag cleanly in the hole for 3 POINTS, or land & stay on the wooden board for 1 POINT.", color = Color(0xFFE2E8F0))
        Text("• Knock opponent bags off the board or nudge blockers into the hole with incoming throws!", color = Color(0xFFE2E8F0))
        Text("• In Classic 21, round points cancel out and only the net winner scores. First to 21 wins!", color = palette.accentGold)
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("LET'S TOSS!", color = palette.p1Color) } },
  )
}
