package com.example.ui.craftbench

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
import com.example.craftbench.CraftBenchSnapshot
import com.example.model.CraftBenchSettings
import com.example.model.CraftHintMode
import com.example.model.CraftOrderCount
import com.example.model.CraftPaletteId
import com.example.model.GameMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun CraftBenchPauseModal(
  settings: CraftBenchSettings,
  onSelectHintMode: (CraftHintMode) -> Unit,
  onSelectOrderCount: (CraftOrderCount) -> Unit,
  onSelectPalette: (CraftPaletteId) -> Unit,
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
          .background(pal.bgTop)
          .border(2.dp, pal.goldAccent, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("CRAFT BENCH PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldAccent)

      Text("BLUEPRINTS", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CraftHintMode.entries.forEach { hm ->
          SelectablePill(
            label = hm.displayName.uppercase(),
            selected = settings.hintMode == hm,
            accent = pal.goldAccent,
            onClick = { onSelectHintMode(hm) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("ORDERS", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CraftOrderCount.entries.forEach { oc ->
          SelectablePill(
            label = oc.displayName.uppercase(),
            selected = settings.orderCount == oc,
            accent = pal.craftGreen,
            onClick = { onSelectOrderCount(oc) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CraftPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName.substringBefore(' '),
            selected = settings.paletteId == p,
            accent = p.goldAccent,
            onClick = { onSelectPalette(p) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Sound Effects", color = Color.White)
        Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
      }

      Button(
        onClick = onResume,
        colors = ButtonDefaults.buttonColors(containerColor = pal.goldAccent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("craft_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME")
      }
      OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("NEW ORDER QUEUE", color = Color.White)
      }
      TextButton(onClick = onSetupHub, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("RETURN TO LOBBY", color = pal.goldAccent)
      }
    }
  }
}

@Composable
fun CraftBenchVictoryModal(
  gameMode: GameMode,
  palette: CraftPaletteId,
  snapshot: CraftBenchSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val opp = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val p1Won = snapshot.winnerIsP1 == true
  val title = if (p1Won) "PLAYER 1 WINS!" else "$opp WINS!"
  val accent = if (p1Won) palette.p1Color else palette.p2Color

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
        "ORDERS FILLED: P1 ${snapshot.p1.currentOrderIndex}/${snapshot.p1.totalOrders} · $opp ${snapshot.p2.currentOrderIndex}/${snapshot.p2.totalOrders}",
        style = MonoTabularStyle.copy(fontSize = 13.sp),
        color = Color.White,
      )
      Text(
        "TIME: ${snapshot.elapsedSec.toInt()} SECONDS",
        style = MonoTabularStyle.copy(fontSize = 12.sp),
        color = palette.goldAccent,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("craft_rematch_btn"),
      ) {
        Text("CRAFT AGAIN")
      }
      OutlinedButton(onClick = onChangeMode, modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()) {
        Text("CHANGE MODE", color = Color.White)
      }
    }
  }
}

@Composable
fun CraftBenchHowToPlayDialog(
  palette: CraftPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgTop,
    title = { Text("How to Play Craft Bench Duel", color = palette.goldAccent) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Drag & Drop Materials: Drag voxel materials (Planks, Sticks, Cobblestone, Iron, Diamond, Coal, Gold, Redstone, String, Wool) from the tray into the right slots on your 3×3 crafting table!", color = Color.White)
        Text("2. Click CRAFT!: Once the output preview lights up with the ordered item, hit CRAFT! to fulfill the order and advance to the next one.", color = Color.White)
        Text("3. Move or Clear Anytime: Drag placed items to another slot, drag off the grid or tap a filled slot to remove it, or tap CLEAR to wipe the bench.", color = Color.White)
        Text("4. First to Finish Wins: Both players get the exact same shuffled order queue — complete all orders first to take the crown! Toggle Blueprint Guide in settings if you want faint slot hints.", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.goldAccent) }
    },
  )
}
