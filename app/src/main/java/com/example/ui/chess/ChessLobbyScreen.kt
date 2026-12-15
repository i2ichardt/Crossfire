package com.example.ui.chess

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
import com.example.model.ChessPaletteId
import com.example.model.ChessSettings
import com.example.model.ChessStats
import com.example.model.ChessTimeControl
import com.example.model.ChessTurnView
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun ChessLobbyScreen(
  settings: ChessSettings,
  stats: ChessStats,
  onUpdateSettings: (ChessSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.venueBg, pal.venueBgEnd)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("chess_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("CLASSIC CHESS", style = MaterialTheme.typography.headlineMedium, color = pal.accentGold)
              Text(
                "Full 8×8 tournament rules: castling, en passant, promotion, clocks & 10-level AI!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("chess_help_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = Color.White)
          }
        }
      }

      // Stats strip
      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, pal.accentGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
              .padding(vertical = 12.dp, horizontal = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          ChessStatCol("WHITE WINS", "${stats.p1Wins}", pal.accentGold)
          ChessStatCol("BLACK / CPU", "${stats.p2Wins + stats.cpuWins}", Color(0xFF94A3B8))
          ChessStatCol("DRAWS", "${stats.draws}", Color(0xFF38BDF8))
          ChessStatCol("MATES", "${stats.checkmates}", Color(0xFF34D399))
        }
      }

      // Primary Launch Buttons
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.accentGold, contentColor = Color(0xFF111827)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("chess_play_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("2P LOCAL")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color(0xFF09121F)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("chess_play_cpu_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("VS CPU")
          }
        }
      }

      // Time Control
      item {
        OptionSectionCard(title = "CHESS CLOCK", borderColor = pal.accentGold) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ChessTimeControl.entries.forEach { tc ->
              SelectablePill(
                label = tc.displayName.uppercase(),
                selected = settings.timeControl == tc,
                accent = pal.accentGold,
                onClick = { onUpdateSettings(settings.copy(timeControl = tc)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.timeControl.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      // 2P Tabletop Orientation
      item {
        OptionSectionCard(title = "2P BOARD VIEW", borderColor = Color(0xFF38BDF8)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChessTurnView.entries.forEach { tv ->
              SelectablePill(
                label = tv.displayName.uppercase(),
                selected = settings.turnView == tv,
                accent = Color(0xFF38BDF8),
                onClick = { onUpdateSettings(settings.copy(turnView = tv)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.turnView.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      // Board Theme
      item {
        OptionSectionCard(title = "BOARD THEME", borderColor = pal.accentGold) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ChessPaletteId.entries.forEach { p ->
              SelectablePill(
                label = p.displayName.uppercase(),
                selected = settings.paletteId == p,
                accent = p.accentGold,
                onClick = { onUpdateSettings(settings.copy(paletteId = p)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // CPU Difficulty
      item {
        OptionSectionCard(title = "CPU ENGINE STRENGTH", borderColor = Color(0xFF38BDF8)) {
          CpuDifficultySlider(
            difficulty = settings.cpuDifficulty,
            onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
            accentColor = pal.accentGold,
          )
        }
      }

      // Legal hints, Sound, Haptics
      item {
        OptionSectionCard(title = "ASSISTS & AUDIO", borderColor = pal.accentGold) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("Show Legal Move Hints", color = Color.White)
            Switch(
              checked = settings.showLegalHints,
              onCheckedChange = { onUpdateSettings(settings.copy(showLegalHints = it)) },
            )
          }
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
private fun ChessStatCol(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = ScoreboardDisplayStyle.copy(fontSize = 22.sp), color = color)
    Text(label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
  }
}
