package com.example.ui.woodenmaze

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
import com.example.model.WoodenMazeBoardId
import com.example.model.WoodenMazePaletteId
import com.example.model.WoodenMazeSettings
import com.example.model.WoodenMazeStats
import com.example.model.WoodenMazeVariant
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun WoodenMazeLobbyScreen(
  settings: WoodenMazeSettings,
  stats: WoodenMazeStats,
  onUpdateSettings: (WoodenMazeSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId
  val isCoop = settings.variant == WoodenMazeVariant.COOP_AXIS

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.cabinetBg, pal.wallWood.copy(alpha = 0.7f), pal.cabinetBg)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("wooden_maze_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("WOODEN LABYRINTH", style = MaterialTheme.typography.headlineMedium, color = pal.goalGold)
              Text(
                "Classic twin-knob wooden tilt maze! Roll the steel marble around pitfall holes into the goal cup.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("wooden_maze_help_btn"),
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
              .background(Color.Black.copy(alpha = 0.48f))
              .border(1.dp, pal.knobBrass.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CO-OP", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.coopClears}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.goalGold)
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
            Text("DROPS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.totalHoleDrops}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = Color(0xFFF87171))
          }
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("wooden_maze_play_1p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (isCoop) "1P + CPU Y-AXIS" else "1P VS CPU")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("wooden_maze_play_2p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p2Color, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.Groups, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (isCoop) "2P CO-OP AXES" else "2P DUEL")
          }
        }
      }

      item {
        OptionSectionCard(title = "TILT MODE", borderColor = pal.knobBrass.copy(alpha = 0.45f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WoodenMazeVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.goalGold,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
        }
      }

      item {
        OptionSectionCard(title = "MAZE BOARD", borderColor = pal.knobBrass.copy(alpha = 0.45f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WoodenMazeBoardId.entries.forEach { b ->
              SelectablePill(
                label = b.displayName.substringBefore(" ").uppercase(),
                selected = settings.boardId == b,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(boardId = b)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.boardId.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
        }
      }

      item {
        OptionSectionCard(title = if (isCoop) "BOARDS TO CLEAR" else "FIRST TO CUPS", borderColor = pal.knobBrass.copy(alpha = 0.45f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { target ->
              SelectablePill(
                label = "$target ${if (target == 1) "CUP" else "CUPS"}",
                selected = settings.targetRounds == target,
                accent = pal.goalGold,
                onClick = { onUpdateSettings(settings.copy(targetRounds = target)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = if (isCoop) "CPU PARTNER PRECISION" else "CPU RIVAL PRECISION", borderColor = pal.knobBrass.copy(alpha = 0.45f)) {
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
        OptionSectionCard(title = "WOOD FINISH", borderColor = pal.knobBrass.copy(alpha = 0.45f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WoodenMazePaletteId.entries.forEach { p ->
              val selected = settings.paletteId == p
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(p.cabinetBg)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) p.goalGold else Color.White.copy(alpha = 0.25f),
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onUpdateSettings(settings.copy(paletteId = p)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Box(Modifier.size(16.dp).clip(CircleShape).background(p.deckLight))
                  Spacer(Modifier.height(4.dp))
                  Text(p.displayName, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White, maxLines = 1)
                }
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = pal.knobBrass.copy(alpha = 0.45f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = pal.goalGold)
              Spacer(Modifier.width(8.dp))
              Text("Wood Clack & Drop FX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = pal.goalGold)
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
