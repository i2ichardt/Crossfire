package com.example.ui.scratchrace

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
import com.example.model.ScratchDeckTheme
import com.example.model.ScratchPaletteId
import com.example.model.ScratchRaceSettings
import com.example.scratchrace.ScratchRaceSnapshot
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun ScratchRacePauseModal(
  settings: ScratchRaceSettings,
  onSelectPalette: (ScratchPaletteId) -> Unit,
  onSelectDeck: (ScratchDeckTheme) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val palette = settings.paletteId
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
          .background(palette.bgColor)
          .border(2.dp, palette.accentGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("SCRATCH DASH PAUSED", style = MaterialTheme.typography.headlineSmall, color = palette.accentGold)

      Text("DECK THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ScratchDeckTheme.entries.forEach { d ->
          SelectablePill(
            label = d.displayName,
            selected = settings.deckTheme == d,
            accent = palette.p1Color,
            onClick = { onSelectDeck(d) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("FOIL FINISH", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ScratchPaletteId.entries.forEach { pal ->
          SelectablePill(
            label = pal.displayName.substringBefore(" "),
            selected = settings.paletteId == pal,
            accent = pal.accentGold,
            onClick = { onSelectPalette(pal) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Sound Effects", color = Color.White)
        Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("scratch_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = palette.bgColor),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME RACE")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RESTART DECK", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = palette.accentGold)
      }
    }
  }
}

@Composable
fun ScratchRaceVictoryModal(
  gameMode: GameMode,
  palette: ScratchPaletteId,
  snapshot: ScratchRaceSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 ?: true
  val winColor = if (winnerIsP1) palette.p1Color else palette.p2Color
  val title =
    when {
      winnerIsP1 -> "PLAYER 1 FOUND THE WINNER!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WON THE SCRATCH RACE!"
      else -> "PLAYER 2 FOUND THE WINNER!"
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
          .background(palette.bgColor)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = winColor, modifier = Modifier.size(48.dp))
      Text("SCRATCH DASH", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(title, style = MaterialTheme.typography.titleLarge, color = winColor)
      Text(
        text = "P1 ${snapshot.p1Ticket.winningTicketsFound}/${snapshot.targetWinners}  ·  $oppLabel ${snapshot.p2Ticket.winningTicketsFound}/${snapshot.targetWinners}",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color.White,
      )
      Text(
        text = "Cards scratched: P1 #${snapshot.p1Ticket.ticketNumber} vs $oppLabel #${snapshot.p2Ticket.ticketNumber}",
        style = MonoTabularStyle.copy(fontSize = 12.sp),
        color = Color(0xFF94A3B8),
      )
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("scratch_play_again_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = winColor, contentColor = palette.bgColor),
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
fun ScratchRaceHowToPlayDialog(
  palette: ScratchPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgColor,
    title = { Text("How to Play Scratch Dash", color = palette.accentGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Both players receive cards from an identical deck sequence.", color = Color(0xFFE2E8F0))
        Text("• Rub or tap across the 3×3 silver foil grid to reveal hidden arcade symbols.", color = Color(0xFFE2E8F0))
        Text("• Reveal 3 matching symbols on a single card to score a WINNING CARD!", color = Color(0xFFE2E8F0))
        Text("• If no 3-match is possible, the NEXT CARD button unlocks so you can flip to a fresh ticket fast.", color = Color(0xFFE2E8F0))
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("GOT IT", color = palette.p1Color)
      }
    },
  )
}
