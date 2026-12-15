package com.example.ui.flappy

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
import com.example.model.FlappyCoopGoal
import com.example.model.FlappyPaletteId
import com.example.model.FlappySettings
import com.example.model.FlappySpeedTier
import com.example.model.FlappyStats
import com.example.model.FlappyVariant
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun FlappyLobbyScreen(
  settings: FlappySettings,
  stats: FlappyStats,
  onUpdateSettings: (FlappySettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId
  val isCoop = settings.variant == FlappyVariant.COOP_GATES

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.skyTop, pal.pipeBorder)))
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("flappy_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("FLAP RIVALS", style = MaterialTheme.typography.headlineMedium, color = pal.goldAccent)
              Text(
                "Competitive split-sky Flappy race OR Co-Op Gates with P1-Only, P2-Only, Split & Both gaps!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("flappy_help_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = Color.White)
          }
        }
      }

      // Stats Strip
      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.42f))
              .border(1.dp, pal.goldAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
              .padding(vertical = 12.dp, horizontal = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          FlappyStatCol("P1 WINS", "${stats.p1Wins}", pal.p1Color)
          FlappyStatCol("P2 / CPU", "${stats.p2Wins + stats.cpuWins}", pal.p2Color)
          FlappyStatCol("CO-OP WINS", "${stats.coopClears}", Color(0xFF4ADE80))
          FlappyStatCol("BEST GATES", "${maxOf(stats.highScore, stats.bestCoopGates)}", pal.goldAccent)
        }
      }

      // Primary Launch Buttons
      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.goldAccent, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("flappy_play_2p_btn"),
          ) {
            Icon(Icons.Filled.People, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isCoop) "2P CO-OP" else "2P DUEL")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("flappy_play_cpu_btn"),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (isCoop) "1P + CPU" else "VS CPU")
          }
        }
      }

      // Game Mode Variant
      item {
        OptionSectionCard(title = "GAME MODE", borderColor = pal.goldAccent) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlappyVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.goldAccent,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
        }
      }

      // Flight Speed
      item {
        OptionSectionCard(title = "FLIGHT SPEED", borderColor = pal.p1Color) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FlappySpeedTier.entries.forEach { sp ->
              SelectablePill(
                label = sp.displayName.uppercase(),
                selected = settings.speedTier == sp,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(speedTier = sp)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Co-Op Gate Goal OR Competitive Lives
      item {
        if (isCoop) {
          OptionSectionCard(title = "CO-OP GATE TARGET", borderColor = Color(0xFF4ADE80)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FlappyCoopGoal.entries.forEach { g ->
                SelectablePill(
                  label = g.displayName.uppercase(),
                  selected = settings.coopGoal == g,
                  accent = Color(0xFF4ADE80),
                  onClick = { onUpdateSettings(settings.copy(coopGoal = g)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        } else {
          OptionSectionCard(title = "LIVES PER BIRD", borderColor = pal.p2Color) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(1 to "1 ♥ SUDDEN DEATH", 3 to "3 ♥ ARCADE", 5 to "5 ♥ MARATHON").forEach { (cnt, lbl) ->
                SelectablePill(
                  label = lbl,
                  selected = settings.startingLives == cnt,
                  accent = pal.p2Color,
                  onClick = { onUpdateSettings(settings.copy(startingLives = cnt)) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // Sky Theme
      item {
        OptionSectionCard(title = "SKY THEME", borderColor = pal.goldAccent) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FlappyPaletteId.entries.forEach { p ->
              SelectablePill(
                label = p.displayName.uppercase(),
                selected = settings.paletteId == p,
                accent = p.goldAccent,
                onClick = { onUpdateSettings(settings.copy(paletteId = p)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // CPU Skill
      item {
        OptionSectionCard(title = if (isCoop) "CPU PARTNER SKILL" else "CPU RIVAL SKILL", borderColor = pal.p1Color) {
          CpuDifficultySlider(
            difficulty = settings.cpuDifficulty,
            onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
            accentColor = pal.goldAccent,
          )
        }
      }

      // Audio & Haptics
      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = pal.goldAccent) {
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
private fun FlappyStatCol(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = ScoreboardDisplayStyle.copy(fontSize = 22.sp), color = color)
    Text(label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFCBD5E1))
  }
}
