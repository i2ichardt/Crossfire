package com.example.ui.memorymatch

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
import com.example.memorymatch.MemoryMatchSnapshot
import com.example.model.GameMode
import com.example.model.MemoryGridTier
import com.example.model.MemoryMatchSettings
import com.example.model.MemoryMatchVariant
import com.example.model.MemoryPaletteId
import com.example.model.MemoryTurnMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun MemoryMatchPauseModal(
  settings: MemoryMatchSettings,
  onSelectTier: (MemoryGridTier) -> Unit,
  onSelectVariant: (MemoryMatchVariant) -> Unit,
  onSelectTurnMode: (MemoryTurnMode) -> Unit,
  onSelectPalette: (MemoryPaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.74f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(24.dp)
          .widthIn(max = 430.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(pal.bgTop)
          .border(2.dp, pal.goldAccent, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("FLIP MEMORY PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldAccent)

      Text("DECK DIFFICULTY (STARTS NEW DECK)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        MemoryGridTier.entries.take(3).forEach { t ->
          SelectablePill(
            label = t.ageLabel,
            selected = settings.gridTier == t,
            accent = pal.goldAccent,
            onClick = { onSelectTier(t) },
            modifier = Modifier.weight(1f),
          )
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        MemoryGridTier.entries.drop(3).forEach { t ->
          SelectablePill(
            label = t.ageLabel,
            selected = settings.gridTier == t,
            accent = pal.p2Color,
            onClick = { onSelectTier(t) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("2P TURN ORIENTATION", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MemoryTurnMode.entries.forEach { tm ->
          SelectablePill(
            label = tm.displayName.uppercase(),
            selected = settings.turnMode == tm,
            accent = pal.goldAccent,
            onClick = { onSelectTurnMode(tm) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("SCORING MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MemoryMatchVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.p1Color,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        MemoryPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName.substringBefore(' '),
            selected = settings.paletteId == p,
            accent = p.goldAccent,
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
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("mem_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME MATCH")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("SHUFFLE NEW DECK", color = Color.White)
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
fun MemoryMatchVictoryModal(
  gameMode: GameMode,
  palette: MemoryPaletteId,
  snapshot: MemoryMatchSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val opp = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    when (snapshot.winnerIsP1) {
      true -> "PLAYER 1 WINS!"
      false -> "$opp WINS!"
      null -> "TIE MATCH!"
    }
  val accent =
    when (snapshot.winnerIsP1) {
      true -> palette.p1Color
      false -> palette.p2Color
      null -> palette.goldAccent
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
          .background(palette.bgTop)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(48.dp))
      Text(title, style = MaterialTheme.typography.headlineMedium, color = accent)
      Text(
        "PAIRS: P1 ${snapshot.p1Pairs} — ${snapshot.p2Pairs} $opp",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color.White,
      )
      if (snapshot.variant == MemoryMatchVariant.COMBO_POINTS) {
        Text(
          "COMBO SCORE: P1 ${snapshot.p1Score} — ${snapshot.p2Score} $opp",
          style = MonoTabularStyle.copy(fontSize = 12.sp),
          color = palette.goldAccent,
        )
      }
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("mem_rematch_btn"),
      ) {
        Text("PLAY AGAIN")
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
fun MemoryMatchHowToPlayDialog(
  palette: MemoryPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgTop,
    title = { Text("How to Play Flip Memory", color = palette.goldAccent) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Kids to Master Scale: Pick Kids 3×2 (large icons, slow peek) all the way up to Adult 4×5 & Master 4×6 with rapid flashes and closely related lookalike twin symbols!", color = Color.White)
        Text("2. Keep Your Turn: Flip 2 cards — matching a pair scores it and lets you go again immediately!", color = Color.White)
        Text("3. Rotate or Pass & Play: Switch 2P decks between Pass & Play or 180° Table Rotation.", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.goldAccent) }
    },
  )
}
