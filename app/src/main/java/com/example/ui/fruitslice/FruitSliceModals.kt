package com.example.ui.fruitslice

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
import com.example.fruitslice.FruitSliceSnapshot
import com.example.model.FruitSlicePaletteId
import com.example.model.FruitSliceSettings
import com.example.model.FruitSliceVariant
import com.example.model.FruitSliceWinRule
import com.example.model.GameMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun FruitSlicePauseModal(
  settings: FruitSliceSettings,
  onSelectPalette: (FruitSlicePaletteId) -> Unit,
  onSelectVariant: (FruitSliceVariant) -> Unit,
  onSelectWinRule: (FruitSliceWinRule) -> Unit,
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
          .background(pal.woodDark)
          .border(2.dp, pal.goldAccent, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("DOJO PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldAccent)

      Text("ARENA MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FruitSliceVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.goldAccent,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("MATCH RULE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FruitSliceWinRule.entries.forEach { r ->
          SelectablePill(
            label = r.displayName.uppercase(),
            selected = settings.winRule == r,
            accent = pal.p1Blade,
            onClick = { onSelectWinRule(r) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("DOJO WOOD", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FruitSlicePaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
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
        colors = ButtonDefaults.buttonColors(containerColor = pal.p1Blade, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("fruit_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME SLICING")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART DOJO", color = Color.White)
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
fun FruitSliceVictoryModal(
  gameMode: GameMode,
  palette: FruitSlicePaletteId,
  snapshot: FruitSliceSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p1Won = snapshot.winnerIsP1 != false
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val winnerTitle =
    when {
      p1Won -> "PLAYER 1 FRUIT MASTER!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU NINJA WINS!"
      else -> "PLAYER 2 FRUIT MASTER!"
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
          .background(palette.woodDark)
          .border(2.dp, if (p1Won) palette.p1Blade else palette.p2Blade, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.goldAccent, modifier = Modifier.size(48.dp))
      Text(winnerTitle, style = MaterialTheme.typography.headlineMedium, color = if (p1Won) palette.p1Blade else palette.p2Blade)
      Text(
        "FINAL SCORE: P1 ${snapshot.p1Score} — ${snapshot.p2Score} $oppLabel",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color(0xFFE2E8F0),
      )
      Text(
        snapshot.statusBanner,
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = palette.goldAccent,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Blade, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("fruit_rematch_btn"),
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
fun FruitSliceHowToPlayDialog(
  palette: FruitSlicePaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.woodDark,
    title = { Text("How to Play Fruit Slice Duel", color = palette.goldAccent) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Swipe to Slice: Drag your finger fast across airborne watermelons (+3), pineapples (+4), apples/oranges (+2), and rare starfruits (+8).", color = Color.White)
        Text("2. Combo Blitz: Cut 3 or more fruits in a single swift motion for massive combo bonus points!", color = Color.White)
        Text("3. Dodge Bombs: Slicing a black bomb blasts -10 pts in Timed Duel (or costs 1 life in 3-Life Survival).", color = Color.White)
        Text("4. Split Dojo vs Shared Board: Race identical tosses side-by-side, or share one central board and steal starfruits before your rival!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.p1Blade) }
    },
  )
}
