package com.example.ui.craftbench

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CraftBenchSettings
import com.example.model.CraftBenchStats
import com.example.model.CraftHintMode
import com.example.model.CraftOrderCount
import com.example.model.CraftPaletteId
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun CraftBenchLobbyScreen(
  settings: CraftBenchSettings,
  stats: CraftBenchStats,
  onUpdateSettings: (CraftBenchSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
              onClick = onBackToPicker,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("craft_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("CRAFT BENCH DUEL", style = MaterialTheme.typography.headlineMedium, color = pal.goldAccent)
              Text(
                "Drag voxel materials into the 3×3 crafting table & hit CRAFT — first to fill all orders wins!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("craft_help_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = Color.White)
          }
        }
      }

      // Stats Strip
      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.42f))
              .border(1.dp, pal.goldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
              .padding(vertical = 12.dp, horizontal = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          CraftStatCol("P1 WINS", "${stats.p1Wins}", pal.p1Color)
          CraftStatCol("P2 / CPU", "${stats.p2Wins + stats.cpuWins}", pal.p2Color)
          CraftStatCol("CRAFTED", "${stats.totalItemsCrafted}", pal.craftGreen)
          CraftStatCol("BEST TIME", if (stats.fastestWinSec > 0) "${stats.fastestWinSec}s" else "--", pal.goldAccent)
        }
      }

      // Primary Launch Buttons
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.goldAccent, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("craft_play_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("2P BENCH DUEL")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("craft_play_cpu_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("VS CPU")
          }
        }
      }

      // Recipe Guide Mode
      item {
        OptionSectionCard(title = "RECIPE DIFFICULTY", borderColor = pal.goldAccent) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CraftHintMode.entries.forEach { hm ->
              SelectablePill(
                label = hm.displayName.uppercase(),
                selected = settings.hintMode == hm,
                accent = pal.goldAccent,
                onClick = { onUpdateSettings(settings.copy(hintMode = hm)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.hintMode.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
        }
      }

      // Orders to Win
      item {
        OptionSectionCard(title = "ORDERS TO WIN", borderColor = pal.craftGreen) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CraftOrderCount.entries.forEach { oc ->
              SelectablePill(
                label = oc.displayName.uppercase(),
                selected = settings.orderCount == oc,
                accent = pal.craftGreen,
                onClick = { onUpdateSettings(settings.copy(orderCount = oc)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Workshop Theme
      item {
        OptionSectionCard(title = "WORKSHOP THEME", borderColor = pal.goldAccent) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CraftPaletteId.entries.forEach { p ->
              SelectablePill(
                label = p.displayName.substringBefore(' ').uppercase(),
                selected = settings.paletteId == p,
                accent = p.goldAccent,
                onClick = { onUpdateSettings(settings.copy(paletteId = p)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // CPU Speed
      item {
        OptionSectionCard(title = "CPU CRAFTER SPEED", borderColor = pal.p1Color) {
          CpuDifficultySlider(
            difficulty = settings.cpuDifficulty,
            onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
            accentColor = pal.goldAccent,
          )
        }
      }

      // Audio & Haptics
      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = pal.goldAccent) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text("Sound Effects", color = Color.White)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Text("Haptics", color = Color.White)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CraftStatCol(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = ScoreboardDisplayStyle.copy(fontSize = 22.sp), color = color)
    Text(label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFCBD5E1))
  }
}
