package com.example.ui.sanddrain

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
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.model.SandDrainPaletteId
import com.example.model.SandDrainSettings
import com.example.model.SandDrainStats
import com.example.model.SandPictureId
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun SandDrainLobbyScreen(
  settings: SandDrainSettings,
  stats: SandDrainStats,
  onUpdateSettings: (SandDrainSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val palette = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(palette.frameBg, palette.glassBg, palette.frameBg)
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onBackToPicker,
              modifier =
                Modifier
                  .testTag("sand_drain_back_to_picker")
                  .minimumInteractiveComponentSize()
                  .background(Color.White.copy(alpha = 0.08f), CircleShape)
                  .border(1.dp, palette.p1Accent.copy(alpha = 0.6f), CircleShape),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to game picker",
                tint = palette.p1Accent,
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "SAND SIEVE",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.sandColors[1],
              )
              Text(
                text = "Drain Every Color Grain · First Empty Wins",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD6DEE8),
              )
            }
          }

          IconButton(
            onClick = onOpenHowToPlay,
            modifier =
              Modifier
                .testTag("sand_drain_how_to_play_button")
                .minimumInteractiveComponentSize()
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, palette.sandColors[1].copy(alpha = 0.6f), CircleShape),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "How to play Sand Sieve",
              tint = palette.sandColors[1],
            )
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
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.p1Accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          SandStatCell("P1 WINS", "${stats.p1Wins}", palette.p1Accent)
          SandStatCell("P2 WINS", "${stats.p2Wins}", palette.p2Accent)
          SandStatCell("FASTEST", if (stats.fastestClearSec > 0) "${stats.fastestClearSec}s" else "--", palette.sandColors[1])
          SandStatCell("MATCHES", "${stats.totalMatches}", Color.White)
        }
      }

      // Mode Launch Cards
      item {
        Text("SELECT DRAIN RACE MODE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // 1P vs CPU
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p1Accent.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p1Accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.HourglassEmpty, contentDescription = null, tint = palette.p1Accent)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("1P DRAIN RACE VS CPU", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Open matching color valves as grains avalanche down — empty your sand picture first!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              CpuDifficulty.entries.forEach { diff ->
                val active = settings.cpuDifficulty == diff
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (active) palette.p1Accent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f))
                      .border(
                        width = if (active) 1.6.dp else 1.dp,
                        color = if (active) palette.p1Accent else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(10.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) }
                      .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = diff.displayName.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (active) palette.p1Accent else Color(0xFFBAC4D0),
                  )
                }
              }
            }

            Spacer(Modifier.height(12.dp))
            Button(
              onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("sand_drain_launch_1p_button"),
              colors = ButtonDefaults.buttonColors(containerColor = palette.p1Accent, contentColor = palette.frameBg),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("PLAY 1P (${settings.cpuDifficulty.displayName.uppercase()})", style = MaterialTheme.typography.labelLarge)
            }
          }

          // 2P Local
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p2Accent.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p2Accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.p2Accent)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("2P LOCAL SPLIT RACE", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Simultaneous split vessels! Identical sand art — first to drain 100% wins!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(12.dp))
            Button(
              onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("sand_drain_launch_2p_button"),
              colors = ButtonDefaults.buttonColors(containerColor = palette.p2Accent, contentColor = Color.White),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("PLAY 2P SPLIT RACE", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Sand Picture Selector
      item {
        Text("SAND PICTURE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SandPictureId.entries.forEach { pic ->
            val selected = settings.pictureId == pic
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.Black.copy(alpha = if (selected) 0.56f else 0.32f))
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.sandColors[1] else Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onUpdateSettings(settings.copy(pictureId = pic)) }
                  .padding(12.dp),
            ) {
              Column {
                Text(
                  text = pic.displayName.uppercase(),
                  style = MaterialTheme.typography.titleMedium,
                  color = if (selected) palette.sandColors[1] else Color.White,
                )
                Text(pic.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBAC4D0))
              }
            }
          }
        }
      }

      // Audio & Haptics + Theme Picker
      item {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.p1Accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector =
                  if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                  else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = palette.p1Accent,
              )
              Spacer(Modifier.width(10.dp))
              Text("Sand Pour FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.frameBg, checkedTrackColor = palette.p1Accent),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = palette.p2Accent)
              Spacer(Modifier.width(10.dp))
              Text("Tactile Haptics", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.frameBg, checkedTrackColor = palette.p2Accent),
            )
          }
        }
      }

      item {
        Text("SAND PALETTE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SandDrainPaletteId.entries.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { pal ->
                val active = settings.paletteId == pal
                Row(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(12.dp))
                      .background(Color.Black.copy(alpha = if (active) 0.56f else 0.30f))
                      .border(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) pal.sandColors[1] else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                      .padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    pal.sandColors.forEach { c ->
                      Box(Modifier.size(8.dp).clip(CircleShape).background(c))
                    }
                  }
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = pal.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (active) pal.sandColors[1] else Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun SandStatCell(label: String, value: String, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = accent)
    Text(text = label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFBAC4D0))
  }
}
