package com.example.ui.simonblitz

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
import com.example.model.SimonBlitzPaletteId
import com.example.model.SimonBlitzSettings
import com.example.model.SimonBlitzStats
import com.example.model.SimonBlitzVariant
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun SimonBlitzLobbyScreen(
  settings: SimonBlitzSettings,
  stats: SimonBlitzStats,
  onUpdateSettings: (SimonBlitzSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.bgColor, pal.consoleBg, pal.bgColor)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("simon_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("SIMON BLITZ", style = MaterialTheme.typography.headlineMedium, color = pal.padYellow)
              Text(
                "Timed competitive Simon memory duel — echo faster than the clock & your rival!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("simon_help_btn"),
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
              .background(pal.consoleBg)
              .border(1.dp, pal.padYellow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("BEST CHAIN", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.bestChain}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.padYellow)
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
            Text("${stats.cpuWins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.padBlue)
          }
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("simon_play_1p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("simon_play_2p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p2Color, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.Groups, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P SPEED DUEL")
          }
        }
      }

      item {
        OptionSectionCard(title = "GAME MODE", borderColor = pal.padYellow.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimonBlitzVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.padYellow,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      item {
        OptionSectionCard(title = "ROUNDS TO WIN", borderColor = pal.padYellow.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 5, 7).forEach { target ->
              SelectablePill(
                label = "FIRST TO $target",
                selected = settings.targetRounds == target,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(targetRounds = target)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "CPU MEMORY & SPEED", borderColor = pal.padYellow.copy(alpha = 0.35f)) {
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
        OptionSectionCard(title = "CONSOLE PALETTE", borderColor = pal.padYellow.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SimonBlitzPaletteId.entries.forEach { p ->
              val selected = settings.paletteId == p
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(p.consoleBg)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) p.padYellow else Color.White.copy(alpha = 0.25f),
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onUpdateSettings(settings.copy(paletteId = p)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(p.padGreen))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(p.padRed))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(p.padYellow))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(p.padBlue))
                  }
                  Spacer(Modifier.height(4.dp))
                  Text(p.displayName, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White, maxLines = 1)
                }
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = pal.padYellow.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = pal.padYellow)
              Spacer(Modifier.width(8.dp))
              Text("4-Tone Synth FX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = pal.padYellow)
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
