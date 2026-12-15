package com.example.ui.egghunt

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
import com.example.egghunt.EggHuntSnapshot
import com.example.model.EggHuntCount
import com.example.model.EggHuntPaletteId
import com.example.model.EggHuntSettings
import com.example.model.EggHuntVariant
import com.example.model.GameMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun EggHuntPauseModal(
  settings: EggHuntSettings,
  onSelectVariant: (EggHuntVariant) -> Unit,
  onSelectEggCount: (EggHuntCount) -> Unit,
  onSelectPalette: (EggHuntPaletteId) -> Unit,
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
      Text("EGG HUNT PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldAccent)

      Text("HUNT VARIANT (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        EggHuntVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.goldAccent,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("EGG COUNT (RESTARTS)", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        EggHuntCount.entries.forEach { ec ->
          SelectablePill(
            label = ec.displayName.uppercase(),
            selected = settings.eggCount == ec,
            accent = pal.p1Color,
            onClick = { onSelectEggCount(ec) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("MEADOW MATERIAL", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        EggHuntPaletteId.entries.forEach { p ->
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
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("egg_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME HUNT")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART HUNT", color = Color.White)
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
fun EggHuntVictoryModal(
  gameMode: GameMode,
  palette: EggHuntPaletteId,
  snapshot: EggHuntSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 == true
  val oppName = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"
  val winnerName = if (winnerIsP1) "PLAYER 1" else oppName
  val accent = if (winnerIsP1) palette.p1Color else palette.p2Color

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
      Text(
        if (snapshot.remainingEggs == 0) "ALL EGGS FOUND!" else "TIME LIMIT REACHED!",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = palette.goldAccent,
      )
      Text("$winnerName WINS!", style = MaterialTheme.typography.headlineMedium, color = accent)
      Text(
        "P1 ${snapshot.p1.score} PTS (${snapshot.p1.eggsCollected} EGGS) · $oppName ${snapshot.p2.score} PTS (${snapshot.p2.eggsCollected} EGGS)",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color.White,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("egg_rematch_btn"),
      ) {
        Text("HUNT AGAIN")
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
fun EggHuntHowToPlayDialog(
  palette: EggHuntPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgBot,
    title = { Text("How to Play Easter Egg Hunt", color = palette.goldAccent) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Hidden Until Near: Eggs stay invisible in the shared meadow until you walk close enough to uncover them!", color = Color.White)
        Text("2. Follow the Proximity Icon: Watch the radar icon above your bunny and on your deck — Snowflake (Cold) -> Ripple (Cool) -> Sun (Warm) -> Flame (Hot / Right Here!) shows how close you are to the nearest egg.", color = Color.White)
        Text("3. Collect the Most: Grab the most eggs before every egg is found or the clock hits zero to win!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.goldAccent) }
    },
  )
}
