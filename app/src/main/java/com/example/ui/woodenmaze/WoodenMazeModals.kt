package com.example.ui.woodenmaze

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
import com.example.model.WoodenMazeBoardId
import com.example.model.WoodenMazePaletteId
import com.example.model.WoodenMazeSettings
import com.example.model.WoodenMazeVariant
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle
import com.example.woodenmaze.WoodenMazeSnapshot

@Composable
fun WoodenMazePauseModal(
  settings: WoodenMazeSettings,
  onSelectPalette: (WoodenMazePaletteId) -> Unit,
  onSelectVariant: (WoodenMazeVariant) -> Unit,
  onSelectBoard: (WoodenMazeBoardId) -> Unit,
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
          .background(pal.cabinetBg)
          .border(2.dp, pal.goalGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("LABYRINTH PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goalGold)

      Text("TILT MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WoodenMazeVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.goalGold,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("MAZE BOARD", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WoodenMazeBoardId.entries.forEach { b ->
          SelectablePill(
            label = b.displayName.substringBefore(" ").uppercase(),
            selected = settings.boardId == b,
            accent = pal.p1Color,
            onClick = { onSelectBoard(b) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("WOOD FINISH", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WoodenMazePaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
            selected = settings.paletteId == p,
            accent = p.goalGold,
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
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("wooden_maze_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = pal.goalGold, contentColor = Color.Black),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME TILTING")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RESTART MAZE", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("BACK TO LOBBY", color = pal.goalGold)
      }
    }
  }
}

@Composable
fun WoodenMazeVictoryModal(
  gameMode: GameMode,
  palette: WoodenMazePaletteId,
  snapshot: WoodenMazeSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val isCoop = snapshot.variant == WoodenMazeVariant.COOP_AXIS
  val winnerIsP1 = snapshot.winnerIsP1 ?: true
  val winColor =
    when {
      isCoop -> palette.goalGold
      winnerIsP1 -> palette.p1Color
      else -> palette.p2Color
    }
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    when {
      isCoop -> "TEAM LABYRINTH CLEARED!"
      winnerIsP1 -> "PLAYER 1 WINS THE MAZE!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WON THE MAZE!"
      else -> "PLAYER 2 WINS THE MAZE!"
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
          .background(palette.cabinetBg)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.goalGold, modifier = Modifier.size(48.dp))
      Text("WOODEN LABYRINTH", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(title, style = MaterialTheme.typography.titleLarge, color = winColor)
      Text(
        if (isCoop) {
          "Cleared ${snapshot.coopClearsInMatch}/${snapshot.targetRounds} Cups in ${"%.1f".format(snapshot.elapsedSec)}s"
        } else {
          "Cups Sunk: P1 ${snapshot.p1Board.roundsCleared}/${snapshot.targetRounds}  ·  $oppLabel ${snapshot.p2Board?.roundsCleared ?: 0}/${snapshot.targetRounds}"
        },
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color.White,
      )
      Text(
        "Total Pitfall Drops: ${snapshot.totalDropsInMatch}",
        style = MonoTabularStyle.copy(fontSize = 12.sp),
        color = Color(0xFFF87171),
      )
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("wooden_maze_play_again_btn"),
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
fun WoodenMazeHowToPlayDialog(
  palette: WoodenMazePaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.cabinetBg,
    title = { Text("How to Play Wooden Labyrinth", color = palette.goalGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Slide the knurled brass knobs left/right to tilt the wooden board on each axis.", color = Color(0xFFE2E8F0))
        Text("• Avoid black pitfall holes — dropping through sends your chrome marble back to START!", color = Color(0xFFFCA5A5))
        Text("• Twin Race / Pitfall Pro: Each player gets their own twin-knob labyrinth. First to sink the gold Goal Cup wins the round!", color = palette.p1Color)
        Text("• Co-Op 2-Axis: Team up on ONE shared wooden board! P1 twists the X-Tilt knob (Left/Right) while P2 or CPU twists the Y-Tilt knob (Up/Down)!", color = palette.goalGold)
      }
    },
    confirmButton = { TextButton(onClick = onDismiss) { Text("READY TO TILT!", color = palette.p1Color) } },
  )
}
