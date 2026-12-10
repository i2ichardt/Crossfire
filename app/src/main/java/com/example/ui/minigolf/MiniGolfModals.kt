package com.example.ui.minigolf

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
import com.example.minigolf.MiniGolfSnapshot
import com.example.model.GameMode
import com.example.model.GolfTurnMode
import com.example.model.MiniGolfCoursePack
import com.example.model.MiniGolfPaletteId
import com.example.model.MiniGolfScoringRule
import com.example.model.MiniGolfSettings
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun MiniGolfPauseModal(
  settings: MiniGolfSettings,
  onSelectTurnMode: (GolfTurnMode) -> Unit,
  onSelectPalette: (MiniGolfPaletteId) -> Unit,
  onSelectCoursePack: (MiniGolfCoursePack) -> Unit,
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
          .background(pal.roughBg)
          .border(2.dp, pal.flagGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("MINI GOLF PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.flagGold)

      Text("2P TURN ORIENTATION", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GolfTurnMode.entries.forEach { tm ->
          SelectablePill(
            label = tm.displayName.uppercase(),
            selected = settings.turnMode == tm,
            accent = pal.flagGold,
            onClick = { onSelectTurnMode(tm) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("COURSE PACK", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MiniGolfCoursePack.entries.forEach { p ->
          SelectablePill(
            label = p.displayName.uppercase(),
            selected = settings.coursePack == p,
            accent = pal.p1Ball,
            onClick = { onSelectCoursePack(p) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        MiniGolfPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName.substringBefore(' '),
            selected = settings.paletteId == p,
            accent = p.flagGold,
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
        colors = ButtonDefaults.buttonColors(containerColor = pal.flagGold, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("golf_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME ROUND")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART COURSE", color = Color.White)
      }
      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("RETURN TO LOBBY", color = pal.flagGold)
      }
    }
  }
}

@Composable
fun MiniGolfVictoryModal(
  gameMode: GameMode,
  scoringRule: MiniGolfScoringRule,
  palette: MiniGolfPaletteId,
  snapshot: MiniGolfSnapshot,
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
      true -> palette.p1Ball
      false -> palette.p2Ball
      null -> palette.flagGold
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
          .background(palette.roughBg)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.flagGold, modifier = Modifier.size(48.dp))
      Text(title, style = MaterialTheme.typography.headlineMedium, color = accent)
      val summary =
        if (scoringRule == MiniGolfScoringRule.STROKE_PLAY) {
          "TOTAL STROKES: P1 ${snapshot.p1TotalStrokes} — ${snapshot.p2TotalStrokes} $opp"
        } else {
          "HOLES WON: P1 ${snapshot.p1HolesWon} — ${snapshot.p2HolesWon} $opp (${snapshot.p1TotalStrokes} vs ${snapshot.p2TotalStrokes} strokes)"
        }
      Text(summary, style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFFE2E8F0))
      if (snapshot.p1HoleScores.isNotEmpty()) {
        Text(
          "P1 HOLES: ${snapshot.p1HoleScores.joinToString(" · ")}",
          style = MonoTabularStyle.copy(fontSize = 11.sp),
          color = palette.p1Ball,
        )
        Text(
          "$opp HOLES: ${snapshot.p2HoleScores.joinToString(" · ")}",
          style = MonoTabularStyle.copy(fontSize = 11.sp),
          color = palette.p2Ball,
        )
      }
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("golf_rematch_btn"),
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
fun MiniGolfHowToPlayDialog(
  palette: MiniGolfPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.roughBg,
    title = { Text("How to Play Putt Rivals", color = palette.flagGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Drag Back to Putt: Touch anywhere on the green and pull back like a slingshot to aim and set power. Release near the start to cancel.", color = Color.White)
        Text("2. 2P Turn View: Play Pass & Play (fixed upright green) OR Rotate 180° where the entire green rotates smoothly to face Player 1 or Player 2 on their turn!", color = Color.White)
        Text("3. Hazards & Honor: Sand slows your roll, water costs +1 penalty stroke, and whoever is furthest from the hole putts next!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.flagGold) }
    },
  )
}
