package com.example.ui.snapmatch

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
import com.example.model.SnapMatchPaletteId
import com.example.model.SnapMatchSettings
import com.example.model.SnapMatchVariant
import com.example.snapmatch.SnapMatchSnapshot
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun SnapMatchPauseModal(
  settings: SnapMatchSettings,
  onSelectPalette: (SnapMatchPaletteId) -> Unit,
  onSelectVariant: (SnapMatchVariant) -> Unit,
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
          .background(pal.cardBg)
          .border(2.dp, pal.accentGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("SNAP MATCH PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.accentGold)

      Text("MATCH MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SnapMatchVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.accentGold,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("TABLE PALETTE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SnapMatchPaletteId.entries.forEach { p ->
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
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("snap_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = pal.accentGold, contentColor = Color.Black),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME HUNT")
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
fun SnapMatchVictoryModal(
  gameMode: GameMode,
  palette: SnapMatchPaletteId,
  snapshot: SnapMatchSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 ?: true
  val winColor = if (winnerIsP1) palette.p1Color else palette.p2Color
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    when {
      winnerIsP1 -> "PLAYER 1 HAS QUICKEST EYES!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU SNAPPED FASTER!"
      else -> "PLAYER 2 HAS QUICKEST EYES!"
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
          .background(palette.cardBg)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(48.dp))
      Text("SNAP MATCH", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(title, style = MaterialTheme.typography.titleLarge, color = winColor)
      Text(
        "Score: P1 ${snapshot.p1Score}  —  ${snapshot.p2Score} $oppLabel",
        style = MonoTabularStyle.copy(fontSize = 15.sp),
        color = Color.White,
      )
      if (snapshot.fastestSnapMs > 0) {
        Text(
          "Fastest Reaction: ${snapshot.fastestSnapMs} ms",
          style = MonoTabularStyle.copy(fontSize = 12.sp),
          color = palette.accentGold,
        )
      }
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("snap_play_again_btn"),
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
fun SnapMatchHowToPlayDialog(
  palette: SnapMatchPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.cardBg,
    title = { Text("How to Play Snap Match", color = palette.accentGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Look at the giant symbol displayed in the center spotlight.", color = Color(0xFFE2E8F0))
        Text("• Race to tap the EXACT matching card in your deck first to score +1 point!", color = Color(0xFFE2E8F0))
        Text("• Tapping a decoy locks your deck out briefly — in Color Trap, both shape AND color must match!", color = Color(0xFFFCA5A5))
        Text("• First player to reach the target score wins!", color = palette.accentGold)
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("GOT IT!", color = palette.p1Color) } },
  )
}
