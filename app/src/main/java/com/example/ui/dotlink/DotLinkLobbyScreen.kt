package com.example.ui.dotlink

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
import com.example.model.BoardPaletteId
import com.example.model.CpuDifficulty
import com.example.model.DotLinkSettings
import com.example.model.DotLinkStats
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun DotLinkLobbyScreen(
  settings: DotLinkSettings,
  stats: DotLinkStats,
  onUpdateSettings: (DotLinkSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val palette = settings.paletteId
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(palette.bgColor, palette.boardColor.copy(alpha = 0.7f), palette.bgColor)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("link_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("COMPETITIVE DOT LINK", style = MaterialTheme.typography.headlineMedium, color = palette.lineColor)
              Text(
                "Link matching dots & close square loops — first to target wins!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("link_help_btn"),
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
              .border(1.dp, palette.lineColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("BEST CHAIN", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.bestChain}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = Color(0xFFFACC15))
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("P1 WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.p1Wins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = palette.p1Color)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("P2 WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.p2Wins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = palette.p2Color)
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
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("link_play_1p"),
            colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = palette.bgColor),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("link_play_2p"),
            colors = ButtonDefaults.buttonColors(containerColor = palette.p2Color, contentColor = palette.bgColor),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.Groups, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P SPLIT")
          }
        }
      }

      item {
        OptionSectionCard(title = "RACE TARGET SCORE", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(150, 250, 400).forEach { target ->
              SelectablePill(
                label = "$target PTS",
                selected = settings.targetScore == target,
                accent = palette.lineColor,
                onClick = { onUpdateSettings(settings.copy(targetScore = target)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "CPU DIFFICULTY", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CpuDifficulty.entries.forEach { diff ->
              SelectablePill(
                label = diff.displayName.uppercase(),
                selected = settings.cpuDifficulty == diff,
                accent = palette.p2Color,
                onClick = { onUpdateSettings(settings.copy(cpuDifficulty = diff)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "BOARD THEME", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BoardPaletteId.entries.forEach { pal ->
              val selected = settings.paletteId == pal
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(pal.boardColor)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) pal.lineColor else Color.White.copy(alpha = 0.25f),
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(pal.p1Color))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(pal.p2Color))
                  }
                  Spacer(Modifier.height(4.dp))
                  Text(pal.displayName, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White, maxLines = 1)
                }
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = palette.lineColor,
              )
              Spacer(Modifier.width(8.dp))
              Text("Sound FX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = palette.lineColor)
              Spacer(Modifier.width(8.dp))
              Text("Haptics", color = Color.White)
            }
            Switch(checked = settings.hapticsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) })
          }
        }
      }
    }
  }
}
