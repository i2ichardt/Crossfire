package com.example.ui.plumberdash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Groups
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
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.PlumberDashPaletteId
import com.example.model.PlumberDashSettings
import com.example.model.PlumberDashStats
import com.example.model.PlumberWorldVariant
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun PlumberDashLobbyScreen(
  settings: PlumberDashSettings,
  stats: PlumberDashStats,
  onUpdateSettings: (PlumberDashSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.skyTop, pal.skyBottom, pal.groundDirt)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("plumber_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("PLUMBER DASH", style = MaterialTheme.typography.headlineMedium, color = pal.coinColor)
              Text(
                "Mario-style randomized auto-runner race — first to finish ${settings.targetLevels} levels wins!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("plumber_help_btn"),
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
              .border(1.dp, pal.coinColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CLEARED", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.totalLevelsCleared}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.coinColor)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("P1 WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.p1Wins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.p1Color)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("P2 WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.p2Wins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.p2Color)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CPU WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.cpuWins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = Color(0xFFFBBF24))
          }
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("plumber_play_1p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("plumber_play_2p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p2Color, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.Groups, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P SPLIT")
          }
        }
      }

      item {
        OptionSectionCard(title = "COURSE STYLE", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlumberWorldVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.coinColor,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
        }
      }

      item {
        OptionSectionCard(title = "LEVELS TO WIN", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { target ->
              SelectablePill(
                label = if (target == 1) "1 LEVEL" else "FIRST TO $target",
                selected = settings.targetLevels == target,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(targetLevels = target)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "CPU RUNNER SKILL", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CpuDifficulty.entries.forEach { diff ->
              SelectablePill(
                label = diff.displayName.uppercase(),
                selected = settings.cpuDifficulty == diff,
                accent = pal.p2Color,
                onClick = { onUpdateSettings(settings.copy(cpuDifficulty = diff)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "WORLD PALETTE", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlumberDashPaletteId.entries.forEach { p ->
              val selected = settings.paletteId == p
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(p.skyBottom)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) p.coinColor else Color.White.copy(alpha = 0.25f),
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onUpdateSettings(settings.copy(paletteId = p)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Box(Modifier.size(16.dp).clip(CircleShape).background(p.coinColor))
                  Spacer(Modifier.height(4.dp))
                  Text(p.displayName, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White, maxLines = 1)
                }
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = pal.coinColor)
              Spacer(Modifier.width(8.dp))
              Text("8-Bit Jump & Coin FX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = pal.coinColor)
              Spacer(Modifier.width(8.dp))
              Text("Tactile Haptics", color = Color.White)
            }
            Switch(checked = settings.hapticsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) })
          }
        }
      }
    }
  }
}
