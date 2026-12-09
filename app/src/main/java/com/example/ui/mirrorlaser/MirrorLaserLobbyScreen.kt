package com.example.ui.mirrorlaser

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
import com.example.model.MirrorGridSize
import com.example.model.MirrorLaserPaletteId
import com.example.model.MirrorLaserSettings
import com.example.model.MirrorLaserStats
import com.example.model.MirrorLaserVariant
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun MirrorLaserLobbyScreen(
  settings: MirrorLaserSettings,
  stats: MirrorLaserStats,
  onUpdateSettings: (MirrorLaserSettings) -> Unit,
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("mirror_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("PRISM MIRRORS", style = MaterialTheme.typography.headlineMedium, color = pal.goalGold)
              Text(
                "Competitive optical duel! Aim 45° mirrors to bounce your live laser beam into the target prism first.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("mirror_help_btn"),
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
              .border(1.dp, pal.goalGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("P1 ${stats.p1Wins} · P2 ${stats.p2Wins} · CPU ${stats.cpuWins}", style = MonoTabularStyle.copy(fontSize = 12.sp), color = pal.p1Beam)
          Text("${stats.totalBeamsSolved} BEAMS", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.goalGold)
        }
      }

      item {
        OptionSectionCard(title = "RACE FORMAT", borderColor = pal.goalGold) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MirrorLaserVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.goalGold,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
          if (settings.variant == MirrorLaserVariant.OPTIC_SPRINT) {
            Text("ROUNDS TO WIN", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(1, 3, 5).forEach { r ->
                SelectablePill(
                  label = "FIRST TO $r",
                  selected = settings.targetRounds == r,
                  accent = pal.p1Beam,
                  onClick = { onUpdateSettings(settings.copy(targetRounds = r)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          } else {
            Text("RUSH TIMER", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(60, 75, 90).forEach { sec ->
                SelectablePill(
                  label = "${sec}s",
                  selected = settings.rushTimeSec == sec,
                  accent = pal.p1Beam,
                  onClick = { onUpdateSettings(settings.copy(rushTimeSec = sec)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "LAB GRID & OPTICS THEME", borderColor = pal.p1Beam) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MirrorGridSize.entries.forEach { g ->
              SelectablePill(
                label = g.displayName.uppercase(),
                selected = settings.gridSize == g,
                accent = pal.p1Beam,
                onClick = { onUpdateSettings(settings.copy(gridSize = g)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text("LASER PALETTE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MirrorLaserPaletteId.entries.forEach { p ->
              val sel = settings.paletteId == p
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(p.p1Beam))
                SelectablePill(
                  label = p.displayName.substringBefore(' '),
                  selected = sel,
                  accent = p.goalGold,
                  onClick = { onUpdateSettings(settings.copy(paletteId = p)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
          Text("CPU DIFFICULTY", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CpuDifficulty.entries.forEach { d ->
              SelectablePill(
                label = d.name,
                selected = settings.cpuDifficulty == d,
                accent = pal.p2Beam,
                onClick = { onUpdateSettings(settings.copy(cpuDifficulty = d)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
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
              Text("Mirror & Beam SFX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = Color.White)
              Text("Optic Haptics", color = Color.White)
            }
            Switch(checked = settings.hapticsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) })
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Beam, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("mirror_launch_1p_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU OPTICS", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p2Beam, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("mirror_launch_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P SPLIT-TABLETOP DUEL", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
        }
      }
    }
  }
}
