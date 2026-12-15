package com.example.ui.floordrop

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridOn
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
import com.example.model.FloorDropPaletteId
import com.example.model.FloorDropSettings
import com.example.model.FloorDropStats
import com.example.model.FloorDropVariant
import com.example.model.FloorGridSize
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun FloorDropLobbyScreen(
  settings: FloorDropSettings,
  stats: FloorDropStats,
  onUpdateSettings: (FloorDropSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.abyssTop, pal.abyssBot)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("floor_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("TRAPFLOOR RUN", style = MaterialTheme.typography.headlineMedium, color = pal.goldAccent)
              Text(
                "Floor tiles crack & vanish into the abyss at random — keep moving onto solid ground until only one stands!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("floor_help_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = Color.White)
          }
        }
      }

      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .border(1.dp, pal.goldAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("P1 ${stats.p1Wins} · P2 ${stats.p2Wins} · CPU ${stats.cpuWins}", style = MonoTabularStyle.copy(fontSize = 12.sp), color = pal.p1Color)
          Text("BEST ${stats.bestSurvivalSec}S · ${stats.totalMatches} RUNS", style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = pal.goldAccent)
        }
      }

      item {
        OptionSectionCard(title = "FLOOR MODE & GRID", borderColor = pal.goldAccent) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FloorDropVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.goldAccent,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))

          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.GridOn, contentDescription = null, tint = pal.p1Color, modifier = Modifier.size(16.dp))
            Text("GRID SIZE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FloorGridSize.entries.forEach { gs ->
              SelectablePill(
                label = gs.displayName.uppercase(),
                selected = settings.gridSize == gs,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(gridSize = gs)) },
                modifier = Modifier.weight(1f),
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Favorite, contentDescription = null, tint = pal.tileDrop, modifier = Modifier.size(16.dp))
            Text("STARTING LIVES", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { lv ->
              SelectablePill(
                label = if (lv == 1) "1 LIFE (SUDDEN)" else "$lv LIVES",
                selected = settings.startingLives == lv,
                accent = pal.tileDrop,
                onClick = { onUpdateSettings(settings.copy(startingLives = lv)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "ARENA THEME & CPU AI", borderColor = pal.p2Color) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FloorDropPaletteId.entries.forEach { p ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(p.goldAccent))
                SelectablePill(
                  label = p.displayName.substringBefore(' '),
                  selected = settings.paletteId == p,
                  accent = p.goldAccent,
                  onClick = { onUpdateSettings(settings.copy(paletteId = p)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
          CpuDifficultySlider(
            difficulty = settings.cpuDifficulty,
            onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
            accentColor = pal.p2Color,
            title = "CPU SAFE-TILE REFLEX",
            testTagPrefix = "floor",
          )
        }
      }

      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = Color(0xFF38BDF8)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(
                if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = Color.White,
              )
              Text("Tile Crack & Abyss SFX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = Color.White)
              Text("Fall Impact Haptics", color = Color.White)
            }
            Switch(checked = settings.hapticsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) })
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.goldAccent, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("floor_launch_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P LOCAL TRAPFLOOR DUEL", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("floor_launch_1p_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU SURVIVAL", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
        }
      }
    }
  }
}
