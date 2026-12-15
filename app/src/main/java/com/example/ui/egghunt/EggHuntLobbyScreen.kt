package com.example.ui.egghunt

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
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Timer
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
import com.example.model.EggHuntCount
import com.example.model.EggHuntPaletteId
import com.example.model.EggHuntSettings
import com.example.model.EggHuntStats
import com.example.model.EggHuntVariant
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun EggHuntLobbyScreen(
  settings: EggHuntSettings,
  stats: EggHuntStats,
  onUpdateSettings: (EggHuntSettings) -> Unit,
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("egg_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("EASTER EGG HUNT", style = MaterialTheme.typography.headlineMedium, color = pal.goldAccent)
              Text(
                "Explore the shared meadow! Hidden eggs pop into view when you get near — follow your proximity radar icon!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("egg_help_btn"),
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
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.36f))
              .border(1.dp, pal.goldAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          EggStatTile("P1 WINS", stats.p1Wins.toString(), pal.p1Color)
          EggStatTile("P2 WINS", stats.p2Wins.toString(), pal.p2Color)
          EggStatTile("CPU WINS", stats.cpuWins.toString(), Color(0xFFCBD5E1))
          EggStatTile("TOTAL EGGS", stats.totalEggsCollected.toString(), pal.goldAccent)
          EggStatTile("BEST HAUL", stats.bestSingleMatchEggs.toString(), Color(0xFF4ADE80))
        }
      }

      item {
        OptionSectionCard(title = "HUNT VARIANT", borderColor = pal.goldAccent) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EggHuntVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.goldAccent,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f).testTag("egg_variant_${v.name}"),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      item {
        OptionSectionCard(title = "HIDDEN EGGS & TIME LIMIT", borderColor = pal.p1Color) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Egg, contentDescription = null, tint = pal.goldAccent, modifier = Modifier.size(16.dp))
            Text("EGGS HIDDEN", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFFCBD5E1))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EggHuntCount.entries.forEach { ec ->
              SelectablePill(
                label = ec.displayName.uppercase(),
                selected = settings.eggCount == ec,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(eggCount = ec)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Timer, contentDescription = null, tint = pal.p2Color, modifier = Modifier.size(16.dp))
            Text("TIME LIMIT", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFFCBD5E1))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(45, 60, 90).forEach { secs ->
              SelectablePill(
                label = "${secs}S",
                selected = settings.timeLimitSec == secs,
                accent = pal.p2Color,
                onClick = { onUpdateSettings(settings.copy(timeLimitSec = secs)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "MEADOW MATERIAL", borderColor = pal.p2Color) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EggHuntPaletteId.entries.forEach { palOpt ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(palOpt.meadowTint)
                    .border(1.dp, palOpt.goldAccent, CircleShape),
                )
                SelectablePill(
                  label = palOpt.displayName.substringBefore(' ').uppercase(),
                  selected = settings.paletteId == palOpt,
                  accent = palOpt.goldAccent,
                  onClick = { onUpdateSettings(settings.copy(paletteId = palOpt)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "CPU DIFFICULTY & AUDIO", borderColor = Color(0xFF38BDF8)) {
          CpuDifficultySlider(
            difficulty = settings.cpuDifficulty,
            onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
            accentColor = pal.goldAccent,
            title = "CPU SEARCH SKILL",
            testTagPrefix = "egg",
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(
                if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = Color.White,
              )
              Text("Sound Effects", color = Color.White)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
            )
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = Color.White)
              Text("Haptic Feedback", color = Color.White)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
            )
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p2Color, contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("egg_play_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("PLAY 2P SHARED SCREEN", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.goldAccent, contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("egg_play_cpu_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("PLAY 1P VS CPU", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
        }
      }
    }
  }
}

@Composable
private fun EggStatTile(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = ScoreboardDisplayStyle.copy(fontSize = 16.sp), color = color)
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFF94A3B8))
  }
}
