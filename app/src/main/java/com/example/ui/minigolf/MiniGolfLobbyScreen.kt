package com.example.ui.minigolf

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
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ScreenRotation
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
import com.example.model.GameMode
import com.example.model.GolfTurnMode
import com.example.model.MiniGolfCoursePack
import com.example.model.MiniGolfPaletteId
import com.example.model.MiniGolfScoringRule
import com.example.model.MiniGolfSettings
import com.example.model.MiniGolfStats
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun MiniGolfLobbyScreen(
  settings: MiniGolfSettings,
  stats: MiniGolfStats,
  onUpdateSettings: (MiniGolfSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.roughBg, Color(0xFF06150E))))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("golf_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("PUTT RIVALS", style = MaterialTheme.typography.headlineMedium, color = pal.flagGold)
              Text(
                "Competitive 9-hole mini golf! Bank shots, dodge water & sand, and choose Pass & Play or 180° Table Rotation.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("golf_help_btn"),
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
              .background(Color.Black.copy(alpha = 0.35f))
              .border(1.dp, pal.flagGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("P1 ${stats.p1Wins} · P2 ${stats.p2Wins} · CPU ${stats.cpuWins}", style = MonoTabularStyle.copy(fontSize = 12.sp), color = pal.p1Ball)
          Text("${stats.holesInOne} ACES", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.flagGold)
        }
      }

      item {
        OptionSectionCard(title = "2P TURN ORIENTATION", borderColor = pal.flagGold) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.ScreenRotation, contentDescription = null, tint = pal.flagGold, modifier = Modifier.size(18.dp))
            Text("Choose how 2-player turns face players:", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFFCBD5E1))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GolfTurnMode.entries.forEach { tm ->
              SelectablePill(
                label = tm.displayName.uppercase(),
                selected = settings.turnMode == tm,
                accent = pal.flagGold,
                onClick = { onUpdateSettings(settings.copy(turnMode = tm)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.turnMode.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      item {
        OptionSectionCard(title = "TOURNAMENT & SCORING", borderColor = pal.p1Ball) {
          Text("COURSE LENGTH", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniGolfCoursePack.entries.forEach { pack ->
              SelectablePill(
                label = pack.displayName.uppercase(),
                selected = settings.coursePack == pack,
                accent = pal.p1Ball,
                onClick = { onUpdateSettings(settings.copy(coursePack = pack)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.coursePack.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))

          Text("SCORING RULE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniGolfScoringRule.entries.forEach { rule ->
              SelectablePill(
                label = rule.displayName.uppercase(),
                selected = settings.scoringRule == rule,
                accent = pal.rampColor,
                onClick = { onUpdateSettings(settings.copy(scoringRule = rule)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.scoringRule.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      item {
        OptionSectionCard(title = "COURSE THEME & CPU SKILL", borderColor = pal.rampColor) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniGolfPaletteId.entries.forEach { p ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(p.fairwayLight))
                SelectablePill(
                  label = p.displayName.substringBefore(' '),
                  selected = settings.paletteId == p,
                  accent = p.flagGold,
                  onClick = { onUpdateSettings(settings.copy(paletteId = p)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
          CpuDifficultySlider(
            difficulty = settings.cpuDifficulty,
            onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
            accentColor = pal.p2Ball,
            title = "CPU GOLFER SKILL",
            testTagPrefix = "mini_golf",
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
              Text("Putt & Cup SFX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = Color.White)
              Text("Turf & Rail Haptics", color = Color.White)
            }
            Switch(checked = settings.hapticsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) })
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.flagGold, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("golf_launch_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P ${settings.turnMode.displayName.uppercase()} MATCH", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Ball, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("golf_launch_1p_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU PRO", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
        }
      }
    }
  }
}
