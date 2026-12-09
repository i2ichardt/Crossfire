package com.example.ui.bistro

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
import com.example.bistro.BistroSnapshot
import com.example.model.BistroPaletteId
import com.example.model.BistroSettings
import com.example.model.BistroVariant
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun BistroPauseModal(
  settings: BistroSettings,
  onSelectPalette: (BistroPaletteId) -> Unit,
  onSelectVariant: (BistroVariant) -> Unit,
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
          .background(pal.kitchenFloor)
          .border(2.dp, pal.orderGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("KITCHEN PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.orderGold)

      Text("SERVICE MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BistroVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.orderGold,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("KITCHEN THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BistroPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
            selected = settings.paletteId == p,
            accent = p.orderGold,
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
        colors = ButtonDefaults.buttonColors(containerColor = pal.p1Apron, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("bistro_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME SERVICE")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART SHIFT", color = Color.White)
      }
      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("RETURN TO LOBBY", color = pal.orderGold)
      }
    }
  }
}

@Composable
fun BistroVictoryModal(
  palette: BistroPaletteId,
  snapshot: BistroSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val cleared = snapshot.shiftCleared == true
  val stars =
    when {
      snapshot.score >= 700 -> "★★★ 3-STAR SERVICE!"
      snapshot.score >= 450 -> "★★ 2-STAR SERVICE!"
      cleared -> "★ SHIFT CLEARED!"
      else -> "KITCHEN OVERWHELMED"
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
          .background(palette.kitchenFloor)
          .border(2.dp, if (cleared) palette.orderGold else Color(0xFFF87171), RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.orderGold, modifier = Modifier.size(48.dp))
      Text(stars, style = MaterialTheme.typography.headlineMedium, color = palette.orderGold)
      Text(
        "SCORE ${snapshot.score} PTS · ${snapshot.ordersServed} ORDERS SERVED",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color(0xFFE2E8F0),
      )
      Text(
        snapshot.statusBanner,
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = palette.p1Apron,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Apron, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("bistro_rematch_btn"),
      ) {
        Text("NEXT SHIFT")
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
fun BistroHowToPlayDialog(
  palette: BistroPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.kitchenFloor,
    title = { Text("How to Play Bistro Crew", color = palette.orderGold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Read Active Orders: Each ticket shows colored ingredient chips. Checkmarks appear as those items land on the shared Assembly Plate.", color = Color.White)
        Text("2. 1P + Sous Chef: You can grab Buns & Cheese, work the Grill, or chop Lettuce & Tomato—tap ADD TO PLATE when holding an ingredient, while your AI Sous Chef preps missing pieces.", color = Color.White)
        Text("3. 2P Co-Op: P1 chops Lettuce & Tomato and hits SERVE!; P2 grabs Buns & Cheese and grills Patties across the tabletop, passing items via PASS A / PASS B or plating directly.", color = Color.White)
        Text("4. Clear & Serve: Tap DROP to empty your hand, tap the Assembly Plate or CLEAR PLATE to wipe mistakes, and hit SERVE! once a ticket lights up READY.", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.p1Apron) }
    },
  )
}
