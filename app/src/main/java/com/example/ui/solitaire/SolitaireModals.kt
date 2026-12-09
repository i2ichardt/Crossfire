package com.example.ui.solitaire

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.GameMode
import com.example.model.SolitaireDrawMode
import com.example.model.SolitairePaletteId
import com.example.model.SolitaireSettings
import com.example.solitaire.SolitaireRaceSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun SolitairePauseModal(
  settings: SolitaireSettings,
  onSelectPalette: (SolitairePaletteId) -> Unit,
  onSelectDrawMode: (SolitaireDrawMode) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val palette = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.78f))
        .padding(18.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 500.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.feltBg)
          .border(2.dp, palette.accentGold, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("RACE PAUSED", style = MaterialTheme.typography.headlineLarge, color = palette.accentGold)

      Text("TABLE FELT", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SolitairePaletteId.entries.forEach { pal ->
          val active = settings.paletteId == pal
          Box(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) pal.boardSurface else Color.Black.copy(alpha = 0.45f))
                .border(
                  width = if (active) 2.dp else 1.dp,
                  color = if (active) pal.accentGold else Color.White.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectPalette(pal) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = pal.displayName.split(" ").first(),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              maxLines = 1,
            )
          }
        }
      }

      Text("DRAW MODE (NEW DEAL)", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SolitaireDrawMode.entries.forEach { dm ->
          val active = settings.drawMode == dm
          Box(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) palette.accentGold.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.45f))
                .border(
                  width = if (active) 1.8.dp else 1.dp,
                  color = if (active) palette.accentGold else Color.White.copy(alpha = 0.2f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectDrawMode(dm) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = dm.displayName.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = if (active) palette.accentGold else Color.White,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector =
              if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
              else Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = null,
            tint = palette.p1Color,
          )
          Spacer(Modifier.width(8.dp))
          Text("Sound FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors = SwitchDefaults.colors(checkedThumbColor = palette.feltBg, checkedTrackColor = palette.p1Color),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = palette.feltBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME RACE", style = MaterialTheme.typography.labelLarge)
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(6.dp))
          Text("NEW DEAL", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
        OutlinedButton(
          onClick = onSetupHub,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(6.dp))
          Text("LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
      }
    }
  }
}

@Composable
fun SolitaireVictoryModal(
  gameMode: GameMode,
  palette: SolitairePaletteId,
  snapshot: SolitaireRaceSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p1Won = snapshot.winnerIsP1 != false
  val winnerAccent = if (p1Won) palette.p1Color else palette.p2Color
  val winnerTitle =
    when {
      p1Won -> "PLAYER 1 CLEARED!"
      gameMode == GameMode.TWO_PLAYER_LOCAL -> "PLAYER 2 CLEARED!"
      else -> "CPU CLEARED FIRST!"
    }
  val opp = if (gameMode == GameMode.TWO_PLAYER_LOCAL) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.82f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.feltBg)
          .border(2.dp, winnerAccent, RoundedCornerShape(22.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = palette.accentGold,
        modifier = Modifier.size(48.dp),
      )
      Text(
        text = winnerTitle,
        style = MaterialTheme.typography.displayMedium,
        color = winnerAccent,
        textAlign = TextAlign.Center,
      )

      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("P1 CARDS", style = MaterialTheme.typography.labelSmall, color = palette.p1Color)
          Text("${snapshot.p1Board.clearedCount}/52", style = ScoreboardDisplayStyle.copy(fontSize = 28.sp), color = Color.White)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("$opp CARDS", style = MaterialTheme.typography.labelSmall, color = palette.p2Color)
          Text("${snapshot.p2Board.clearedCount}/52", style = ScoreboardDisplayStyle.copy(fontSize = 28.sp), color = Color.White)
        }
      }

      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Race Time", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBAC4D0))
        Text("%.1fs".format(snapshot.elapsedSec), style = MonoTabularStyle.copy(fontSize = 14.sp), color = Color.White)
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = winnerAccent, contentColor = palette.feltBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("SAME RACE REMATCH", style = MaterialTheme.typography.labelLarge)
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("SOLITAIRE LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
      }
    }
  }
}

@Composable
fun SolitaireHowToPlayDialog(palette: SolitairePaletteId, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.feltBg)
          .border(2.dp, palette.accentGold, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("HOW TO PLAY SOLITAIRE RACE", style = MaterialTheme.typography.headlineMedium, color = palette.accentGold)
      Text(
        "1. Same Shuffled Deal: Both players receive the exact same 52-card Klondike layout.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "2. Fast Tap & Double-Tap: Tap a card to select it, then tap a column or Foundation. Or double-tap any card to zip it straight up to its Foundation!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "3. Auto-Finish: Once all tableau cards are face-up and Stock is empty, tap AUTO to cascade the remaining cards up and win!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold, contentColor = palette.feltBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("GOT IT", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
