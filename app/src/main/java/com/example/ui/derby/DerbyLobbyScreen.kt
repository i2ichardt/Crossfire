package com.example.ui.derby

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
import com.example.model.DerbyPaletteId
import com.example.model.DerbySettings
import com.example.model.DerbyStats
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun DerbyLobbyScreen(
  settings: DerbySettings,
  stats: DerbyStats,
  onUpdateSettings: (DerbySettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.turfDark, pal.trackDirt)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("derby_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("DERBY LOGIC", style = MaterialTheme.typography.headlineMedium, color = pal.goldColor)
              Text(
                "Decode the pre-race text logic puzzle under the study clock, wager points before betting closes & watch the race!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("derby_help_btn"),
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
              .border(1.dp, pal.goldColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            "P1 ${stats.p1Wins} · P2 ${stats.p2Wins} · CPU ${stats.cpuWins}",
            style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
            color = pal.p1Color,
          )
          Text(
            "BEST ${stats.bestBankroll} PTS · MATCHES ${stats.totalMatches}",
            style = MonoTabularStyle.copy(fontSize = 11.sp),
            color = pal.goldColor,
          )
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("derby_1p_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU", style = MaterialTheme.typography.titleSmall)
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p2Color, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("derby_2p_btn"),
          ) {
            Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("2P FACE-OFF", style = MaterialTheme.typography.titleSmall)
          }
        }
      }

      item {
        OptionSectionCard(title = "STUDY TIME (LOGIC CLUES)", borderColor = pal.goldColor) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(10, 15, 25).forEach { sec ->
              SelectablePill(
                label = "${sec}s STUDY",
                selected = settings.studyTimeSec == sec,
                accent = pal.goldColor,
                onClick = { onUpdateSettings(settings.copy(studyTimeSec = sec)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text("How long players get to read the text clues before wagering opens.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      item {
        OptionSectionCard(title = "BETTING WINDOW & RACES", borderColor = pal.p1Color) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(8, 12, 18).forEach { sec ->
              SelectablePill(
                label = "${sec}s BET",
                selected = settings.betTimeSec == sec,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(betTimeSec = sec)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(3, 5).forEach { races ->
              SelectablePill(
                label = "$races RACES",
                selected = settings.targetRaces == races,
                accent = pal.goldColor,
                onClick = { onUpdateSettings(settings.copy(targetRaces = races)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "CPU HANDICAPPER", borderColor = pal.p2Color) {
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
        OptionSectionCard(title = "RACECOURSE THEME", borderColor = pal.goldColor) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DerbyPaletteId.entries.forEach { palOpt ->
              Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Box(
                  modifier =
                    Modifier
                      .size(26.dp)
                      .clip(CircleShape)
                      .background(palOpt.trackDirt)
                      .border(2.dp, palOpt.goldColor, CircleShape),
                )
                SelectablePill(
                  label = palOpt.displayName,
                  selected = settings.paletteId == palOpt,
                  accent = palOpt.goldColor,
                  onClick = { onUpdateSettings(settings.copy(paletteId = palOpt)) },
                  modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                )
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = pal.p1Color) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = Color.White,
              )
              Spacer(Modifier.width(8.dp))
              Text("Sound Effects", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = Color.White)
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
