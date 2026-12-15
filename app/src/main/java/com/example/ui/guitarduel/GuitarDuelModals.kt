package com.example.ui.guitarduel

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
import com.example.guitarduel.GuitarDuelSnapshot
import com.example.model.GameMode
import com.example.model.GuitarChartDifficulty
import com.example.model.GuitarDuelPaletteId
import com.example.model.GuitarDuelSettings
import com.example.model.GuitarTrackId
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun GuitarDuelPauseModal(
  settings: GuitarDuelSettings,
  onSelectTrack: (GuitarTrackId) -> Unit,
  onSelectDifficulty: (GuitarChartDifficulty) -> Unit,
  onSelectPalette: (GuitarDuelPaletteId) -> Unit,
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
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(pal.stageBot)
          .border(2.dp, pal.goldAccent, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("FRET SHREDDER PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldAccent)

      Text("TRACK (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GuitarTrackId.entries.forEach { t ->
          SelectablePill(
            label = t.displayName.substringBefore(' ').uppercase(),
            selected = settings.trackId == t,
            accent = pal.goldAccent,
            onClick = { onSelectTrack(t) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("DIFFICULTY (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GuitarChartDifficulty.entries.forEach { d ->
          SelectablePill(
            label = d.displayName.uppercase(),
            selected = settings.chartDifficulty == d,
            accent = pal.p1Color,
            onClick = { onSelectDifficulty(d) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("STAGE FINISH", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        GuitarDuelPaletteId.entries.forEach { p ->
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
        Text("Guitar Audio", color = Color.White)
        Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
      }

      Button(
        onClick = onResume,
        colors = ButtonDefaults.buttonColors(containerColor = pal.goldAccent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("guitar_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME ENCORE")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART SONG", color = Color.White)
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
fun GuitarDuelVictoryModal(
  gameMode: GameMode,
  palette: GuitarDuelPaletteId,
  snapshot: GuitarDuelSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 == true
  val winnerName =
    if (winnerIsP1) "PLAYER 1"
    else if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU"
    else "PLAYER 2"
  val accent = if (winnerIsP1) palette.p1Color else palette.p2Color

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
          .background(palette.stageBot)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(48.dp))
      Text("ENCORE COMPLETE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = palette.goldAccent)
      Text("$winnerName SHREDS!", style = MaterialTheme.typography.headlineMedium, color = accent)
      Text(
        "P1 ${snapshot.p1.score} (${snapshot.p1.accuracyPct}%) VS ${snapshot.p2.score} (${snapshot.p2.accuracyPct}%)",
        style = MonoTabularStyle.copy(fontSize = 12.sp),
        color = Color.White,
      )
      Text(
        "BEST STREAKS: P1 ${snapshot.p1.bestStreak} · RIVAL ${snapshot.p2.bestStreak}",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color(0xFFCBD5E1),
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("guitar_rematch_btn"),
      ) {
        Text("PLAY ENCORE")
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("CHANGE TRACK", color = Color.White)
      }
    }
  }
}

@Composable
fun GuitarDuelHowToPlayDialog(
  palette: GuitarDuelPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.stageBot,
    title = { Text("How to Play Fret Shredder", color = palette.goldAccent) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Tap on the Strike Bar: Watch colored gems travel down the 4 strings (G, R, Y, B) and tap the matching fret pad right as each gem crosses the white strike ring.", color = Color.White)
        Text("2. Hold Sustain Tails: When a note has a glowing trailing tail, keep holding the fret button until the tail finishes for extra sustain points!", color = Color.White)
        Text("3. Build 4x Multipliers: Consecutive hits ramp your combo multiplier from 1x up to 4x. Highest score when the track finishes wins!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.goldAccent) }
    },
  )
}
