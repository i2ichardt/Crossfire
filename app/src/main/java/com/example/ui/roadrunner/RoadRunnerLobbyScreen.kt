package com.example.ui.roadrunner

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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Groups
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
import com.example.model.RoadCourseId
import com.example.model.RoadRunnerPaletteId
import com.example.model.RoadRunnerSettings
import com.example.model.RoadRunnerStats
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun RoadRunnerLobbyScreen(
  settings: RoadRunnerSettings,
  stats: RoadRunnerStats,
  onUpdateSettings: (RoadRunnerSettings) -> Unit,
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
            colors = listOf(palette.shoulderColor, palette.roadColor, palette.shoulderColor)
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
                  .testTag("road_runner_back_to_picker")
                  .minimumInteractiveComponentSize()
                  .background(Color.White.copy(alpha = 0.08f), CircleShape)
                  .border(1.dp, palette.p1Color.copy(alpha = 0.6f), CircleShape),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to game picker",
                tint = palette.p1Color,
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "DRIFT ROAD",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.edgeStripeColor,
              )
              Text(
                text = "Stay on the Road · Dodge Hazards · Last Standing Wins",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD6DEE8),
              )
            }
          }

          IconButton(
            onClick = onOpenHowToPlay,
            modifier =
              Modifier
                .testTag("road_runner_how_to_play_button")
                .minimumInteractiveComponentSize()
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, palette.edgeStripeColor.copy(alpha = 0.6f), CircleShape),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "How to play Drift Road",
              tint = palette.edgeStripeColor,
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
              .background(Color.Black.copy(alpha = 0.42f))
              .border(1.dp, palette.edgeStripeColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          RoadStatCell("P1 WINS", "${stats.p1Wins}", palette.p1Color)
          RoadStatCell("P2 WINS", "${stats.p2Wins}", palette.p2Color)
          RoadStatCell("BEST RUN", "${stats.bestSurvivalSec}s", palette.edgeStripeColor)
          RoadStatCell("MATCHES", "${stats.totalMatches}", Color.White)
        }
      }

      // Mode Launch Cards
      item {
        Text("SELECT ROAD MODE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // 2P Local Road Duel
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.44f))
                .border(1.8.dp, palette.p2Color.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p2Color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.p2Color)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("2P LOCAL ROAD DUEL", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Both place fingers on Start Spots — follow the moving road, dodge barriers, never lift!",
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
                  .testTag("road_runner_launch_2p_button"),
              colors = ButtonDefaults.buttonColors(containerColor = palette.p2Color, contentColor = Color.White),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("PLAY 2P ROAD DUEL", style = MaterialTheme.typography.labelLarge)
            }
          }

          // 1P vs CPU
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.44f))
                .border(1.8.dp, palette.p1Color.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p1Color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = palette.p1Color)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("1P SURVIVAL VS CPU", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Outlast the CPU driver on the winding road without crashing or lifting!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(10.dp))
            Text("CPU SKILL", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAC4D0))
            Spacer(Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              CpuDifficulty.entries.forEach { diff ->
                val active = settings.cpuDifficulty == diff
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (active) palette.p1Color.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f))
                      .border(
                        width = if (active) 1.6.dp else 1.dp,
                        color = if (active) palette.p1Color else palette.edgeStripeColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(10.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) }
                      .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = diff.displayName.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (active) palette.p1Color else Color(0xFFBAC4D0),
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
                  .testTag("road_runner_launch_1p_button"),
              colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = palette.shoulderColor),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("PLAY 1P (${settings.cpuDifficulty.displayName.uppercase()})", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Course Selector
      item {
        Text("ROAD COURSE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          RoadCourseId.entries.forEach { course ->
            val selected = settings.courseId == course
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.Black.copy(alpha = if (selected) 0.56f else 0.32f))
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.edgeStripeColor else Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onUpdateSettings(settings.copy(courseId = course)) }
                  .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = course.displayName.uppercase(),
                  style = MaterialTheme.typography.titleMedium,
                  color = if (selected) palette.edgeStripeColor else Color.White,
                )
                Text(course.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBAC4D0))
              }
            }
          }
        }
      }

      // Match Rules & Toggles
      item {
        Text("MATCH OPTIONS", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.edgeStripeColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("MATCH LENGTH", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAC4D0))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { rounds ->
              val sel = settings.targetRounds == rounds
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) palette.p1Color else Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, palette.p1Color.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(targetRounds = rounds)) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = if (rounds == 1) "SUDDEN DEATH" else "BEST OF $rounds",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                  color = if (sel) palette.shoulderColor else Color.White,
                )
              }
            }
          }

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
                tint = palette.p1Color,
              )
              Spacer(Modifier.width(10.dp))
              Text("Crash & Engine FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.shoulderColor, checkedTrackColor = palette.p1Color),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = palette.p2Color)
              Spacer(Modifier.width(10.dp))
              Text("Tactile Haptics", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.shoulderColor, checkedTrackColor = palette.p2Color),
            )
          }
        }
      }

      // Theme Picker
      item {
        Text("ROAD THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          RoadRunnerPaletteId.entries.chunked(2).forEach { row ->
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
                        color = if (active) pal.edgeStripeColor else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                      .padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier =
                      Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(pal.roadColor)
                        .border(1.5.dp, pal.edgeStripeColor, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p1Color))
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p2Color))
                    }
                  }
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = pal.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (active) pal.edgeStripeColor else Color.White,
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
private fun RoadStatCell(label: String, value: String, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = accent)
    Text(text = label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFBAC4D0))
  }
}
