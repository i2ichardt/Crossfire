package com.example.ui.fooskick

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
import com.example.fooskick.FoosKickSnapshot
import com.example.model.FoosKickPaletteId
import com.example.model.FoosKickSettings
import com.example.model.FoosKickVariant
import com.example.model.GameMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun FoosKickPauseModal(
  settings: FoosKickSettings,
  onSelectPalette: (FoosKickPaletteId) -> Unit,
  onSelectVariant: (FoosKickVariant) -> Unit,
  onSelectBalls: (Int) -> Unit,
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
          .border(2.dp, pal.accentGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("POCKET KICK PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.accentGold)

      Text("KICKER CONTROLS", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FoosKickVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.accentGold,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("BALLS ON FIELD", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1, 2, 3).forEach { cnt ->
          SelectablePill(
            label = "$cnt",
            selected = settings.ballCount == cnt,
            accent = pal.p1Color,
            onClick = { onSelectBalls(cnt) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("TABLE FINISH", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FoosKickPaletteId.entries.forEach { p ->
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
        colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("foos_resume_btn"),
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
        Text("RESTART MATCH", color = Color.White)
      }
      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("RETURN TO LOBBY", color = pal.accentGold)
      }
    }
  }
}

@Composable
fun FoosKickVictoryModal(
  gameMode: GameMode,
  palette: FoosKickPaletteId,
  snapshot: FoosKickSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p1Won = snapshot.winnerIsP1 != false
  val winnerTitle =
    when {
      p1Won -> "PLAYER 1 WINS!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WINS!"
      else -> "PLAYER 2 WINS!"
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
          .background(palette.cabinetBg)
          .border(2.dp, if (p1Won) palette.p1Color else palette.p2Color, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(48.dp))
      Text(winnerTitle, style = MaterialTheme.typography.headlineMedium, color = if (p1Won) palette.p1Color else palette.p2Color)
      Text(
        "FINAL SCORE: P1 ${snapshot.p1Score}  —  ${snapshot.p2Score} $oppLabel\nTOTAL KICKS WON: ${snapshot.totalKicksWon}",
        style = MonoTabularStyle.copy(fontSize = 13.sp),
        color = Color(0xFFE2E8F0),
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("foos_rematch_btn"),
      ) {
        Text("REMATCH")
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
fun FoosKickHowToPlayDialog(
  palette: FoosKickPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.cabinetBg,
    title = { Text("How to Play Pocket Kick", color = palette.accentGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Contoured Field: The turf slopes gently toward every empty pocket and goal mouth — balls never get stranded!", color = Color.White)
        Text("2. Spot the Pocket: Watch which hole (R1–R4, Col A–C) a ball drops into and read the row & column coordinates yourself!", color = Color.White)
        Text("3. Kick First to Score: Hit the matching Row button on your side rail (or Column button on your end) BEFORE your opponent to blast the ball toward their goal!", color = Color.White)
        Text("4. Careful Timing: Pressing an empty Row or Column puts that button on a short spring-reset cooldown.", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.p1Color) }
    },
  )
}
