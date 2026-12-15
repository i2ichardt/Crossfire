package com.example.ui.lawnmower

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
import com.example.lawnmower.LawnMowerSnapshot
import com.example.model.GameMode
import com.example.model.LawnMowerPaletteId
import com.example.model.LawnMowerSettings
import com.example.model.LawnMowerVariant
import com.example.model.LawnYardLayout
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun LawnMowerPauseModal(
  settings: LawnMowerSettings,
  onSelectVariant: (LawnMowerVariant) -> Unit,
  onSelectLayout: (LawnYardLayout) -> Unit,
  onSelectPalette: (LawnMowerPaletteId) -> Unit,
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
          .background(pal.bgColor)
          .border(2.dp, pal.accentGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("TURF MOWERS PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.accentGold)

      Text("MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LawnMowerVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.accentGold,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("YARD LAYOUT", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LawnYardLayout.entries.forEach { ly ->
          SelectablePill(
            label = ly.displayName.uppercase(),
            selected = settings.layout == ly,
            accent = pal.mowedCoopLight,
            onClick = { onSelectLayout(ly) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LawnMowerPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName.substringBefore(' '),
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
        colors = ButtonDefaults.buttonColors(containerColor = pal.accentGold, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("mower_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("FRESH OVERGROWN YARD", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("RETURN TO LOBBY", color = pal.accentGold)
      }
    }
  }
}

@Composable
fun LawnMowerVictoryModal(
  gameMode: GameMode,
  palette: LawnMowerPaletteId,
  snapshot: LawnMowerSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val opp = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val p1Pct = ((snapshot.p1Mowed * 100f) / snapshot.totalMowable.coerceAtLeast(1)).toInt()
  val p2Pct = ((snapshot.p2Mowed * 100f) / snapshot.totalMowable.coerceAtLeast(1)).toInt()

  val title =
    if (snapshot.isCoop) {
      if (snapshot.coopVictory == true) "YARD CLEARED!" else "TIME EXPIRED!"
    } else {
      when (snapshot.winnerIsP1) {
        true -> "PLAYER 1 WINS!"
        false -> "$opp WINS!"
        null -> "TIE MATCH!"
      }
    }

  val accent =
    if (snapshot.isCoop) {
      if (snapshot.coopVictory == true) palette.mowedCoopLight else Color(0xFFF87171)
    } else {
      when (snapshot.winnerIsP1) {
        true -> palette.p1Mower
        false -> palette.p2Mower
        null -> palette.accentGold
      }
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
          .background(palette.bgColor)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(48.dp))
      Text(title, style = MaterialTheme.typography.headlineMedium, color = accent)
      Text(
        if (snapshot.isCoop) "TOTAL MOWED: ${snapshot.totalMowedPct}% (TARGET ${snapshot.coopTargetPct}%)"
        else "FINAL: P1 $p1Pct% — $p2Pct% $opp",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color.White,
      )
      Text(
        "P1 CUT ${snapshot.p1Mowed} TILES · $opp CUT ${snapshot.p2Mowed} TILES",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = palette.accentGold,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("mower_rematch_btn"),
      ) {
        Text("MOW AGAIN")
      }
      OutlinedButton(onClick = onChangeMode, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("CHANGE MODE", color = Color.White)
      }
    }
  }
}

@Composable
fun LawnMowerHowToPlayDialog(
  palette: LawnMowerPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgColor,
    title = { Text("How to Play Turf Mowers", color = palette.accentGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Competitive Turf War: Steer your mower over untouched tall grass! First player to reach 51% wins immediately (or whoever mowed the most when time runs out).", color = Color.White)
        Text("2. Co-Op Yard Blitz: Team up (2P Local or 1P + CPU Partner) to mow 96%+ of the entire overgrown yard before the countdown hits zero!", color = Color.White)
        Text("3. Turbo Fuel Cans: Grab red fuel cans on the lawn for a 4.5-second Turbo Speed + Wide Cutting Deck boost!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.accentGold) }
    },
  )
}
