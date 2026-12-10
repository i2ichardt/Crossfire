package com.example.ui.bowling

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
import com.example.model.BowlingFrameCount
import com.example.model.BowlingPaletteId
import com.example.model.BowlingSettings
import com.example.model.BowlingStats
import com.example.model.BowlingTurnMode
import com.example.model.BowlingVariant
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun BowlingLobbyScreen(
  settings: BowlingSettings,
  stats: BowlingStats,
  onUpdateSettings: (BowlingSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.venueBg, pal.pinDeck)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("bowl_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("STRIKE DUEL BOWLING", style = MaterialTheme.typography.headlineMedium, color = pal.strikeGold)
              Text(
                "10-pin bowling duel with spin hooks, bumpers, authentic scoring & Pass & Play or 180° Table Rotation.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("bowl_help_btn"),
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
              .border(1.dp, pal.strikeGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("P1 ${stats.p1Wins} · P2 ${stats.p2Wins} · CPU ${stats.cpuWins}", style = MonoTabularStyle.copy(fontSize = 12.sp), color = pal.p1Ball)
          Text("HIGH ${stats.highScore} · ${stats.totalStrikes} X", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.strikeGold)
        }
      }

      item {
        OptionSectionCard(title = "2P TURN ORIENTATION", borderColor = pal.strikeGold) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.ScreenRotation, contentDescription = null, tint = pal.strikeGold, modifier = Modifier.size(18.dp))
            Text("Choose how turns face players:", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFFCBD5E1))
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BowlingTurnMode.entries.forEach { tm ->
              SelectablePill(
                label = tm.displayName.uppercase(),
                selected = settings.turnMode == tm,
                accent = pal.strikeGold,
                onClick = { onUpdateSettings(settings.copy(turnMode = tm)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.turnMode.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
        }
      }

      item {
        OptionSectionCard(title = "ALLEY RULES & FRAMES", borderColor = pal.p1Ball) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BowlingVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.p1Ball,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))

          Text("FRAME LENGTH", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BowlingFrameCount.entries.forEach { fc ->
              SelectablePill(
                label = fc.displayName.uppercase(),
                selected = settings.frameCount == fc,
                accent = pal.strikeGold,
                onClick = { onUpdateSettings(settings.copy(frameCount = fc)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "ALLEY THEME & CPU SKILL", borderColor = pal.p2Ball) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BowlingPaletteId.entries.forEach { p ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(p.p1Ball))
                SelectablePill(
                  label = p.displayName.substringBefore(' '),
                  selected = settings.paletteId == p,
                  accent = p.strikeGold,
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
            title = "CPU BOWLER SKILL",
            testTagPrefix = "bowling",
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
              Text("Roll & Pin Crash SFX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = Color.White)
              Text("Strike Impact Haptics", color = Color.White)
            }
            Switch(checked = settings.hapticsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) })
          }
        }
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.strikeGold, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("bowl_launch_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P ${settings.turnMode.displayName.uppercase()} BOWL", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp))
          }
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Ball, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("bowl_launch_1p_btn"),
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
