package com.example.ui.basedefense

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.basedefense.BaseDefenseGeometry
import com.example.model.BaseDefenseMapId
import com.example.model.BaseDefensePaletteId
import com.example.model.BaseDefenseSettings
import com.example.model.BaseDefenseStats
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun BaseDefenseLobbyScreen(
  settings: BaseDefenseSettings,
  stats: BaseDefenseStats,
  onUpdateSettings: (BaseDefenseSettings) -> Unit,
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
            colors = listOf(palette.bgColor, palette.gridColor.copy(alpha = 0.7f), palette.bgColor)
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
                  .testTag("base_defense_back_to_picker")
                  .minimumInteractiveComponentSize()
                  .background(Color.White.copy(alpha = 0.08f), CircleShape)
                  .border(1.dp, palette.p1BaseColor.copy(alpha = 0.6f), CircleShape),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to game picker",
                tint = palette.p1BaseColor,
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "BASE SIEGE",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.p1BaseColor,
              )
              Text(
                text = "Tap-to-Kill Rift Defense · Longest Alive Wins",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD6DEE8),
              )
            }
          }

          IconButton(
            onClick = onOpenHowToPlay,
            modifier =
              Modifier
                .testTag("base_defense_how_to_play_button")
                .minimumInteractiveComponentSize()
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, palette.riftColor.copy(alpha = 0.6f), CircleShape),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "How to play Base Siege",
              tint = palette.riftColor,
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
              .border(1.dp, palette.riftColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          BaseStatCell("P1 WINS", "${stats.p1Wins}", palette.p1BaseColor)
          BaseStatCell("P2 WINS", "${stats.p2Wins}", palette.p2BaseColor)
          BaseStatCell("BEST TIME", "${stats.bestSurvivalSec}s", palette.riftColor)
          BaseStatCell("MATCHES", "${stats.totalMatches}", Color.White)
        }
      }

      // Mode Launch Cards
      item {
        Text("SELECT BATTLE MODE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // 1P vs CPU
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p1BaseColor.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p1BaseColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = palette.p1BaseColor)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("1P VS CPU DEFENDER", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Enemies spawn from the middle rift — tap fast to outlast the AI!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(10.dp))
            Text("CPU SPEED", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAC4D0))
            Spacer(Modifier.height(6.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CpuDifficulty.entries.forEach { diff ->
                val active = settings.cpuDifficulty == diff
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (active) palette.p1BaseColor.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f))
                      .border(
                        width = if (active) 1.6.dp else 1.dp,
                        color = if (active) palette.p1BaseColor else palette.riftColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(10.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) }
                      .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = diff.displayName.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (active) palette.p1BaseColor else Color(0xFFBAC4D0),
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
                  .testTag("base_defense_launch_1p_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.p1BaseColor,
                  contentColor = palette.bgColor,
                ),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text(
                text = "DEFEND VS CPU (${settings.cpuDifficulty.displayName.uppercase()})",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          // 2P Local Split
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p2BaseColor.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p2BaseColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.p2BaseColor)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("2P LOCAL SIEGE", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Simultaneous multi-touch! Each player taps enemies on their half",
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
                  .testTag("base_defense_launch_2p_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.p2BaseColor,
                  contentColor = Color.White,
                ),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("PLAY 2P LOCAL", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Arena Layout Selector
      item {
        Text("SIEGE ARENA", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(BaseDefenseMapId.entries) { mapId ->
            val selected = settings.mapId == mapId
            Column(
              modifier =
                Modifier
                  .width(124.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.Black.copy(alpha = if (selected) 0.55f else 0.30f))
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.riftColor else palette.riftColor.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onUpdateSettings(settings.copy(mapId = mapId)) }
                  .padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              BaseDefenseMapThumbnail(mapId = mapId, palette = palette, modifier = Modifier.width(80.dp))
              Spacer(Modifier.height(6.dp))
              Text(
                text = mapId.displayName,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = if (selected) palette.riftColor else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = settings.mapId.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFBAC4D0),
        )
      }

      // Color Theme Selector
      item {
        Text("COLOR THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          BaseDefensePaletteId.entries.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { pal ->
                val active = settings.paletteId == pal
                Row(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(12.dp))
                      .background(Color.Black.copy(alpha = if (active) 0.55f else 0.30f))
                      .border(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) pal.p1BaseColor else palette.riftColor.copy(alpha = 0.3f),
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
                        .background(pal.bgColor)
                        .border(1.5.dp, pal.riftColor, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p1BaseColor))
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p2BaseColor))
                    }
                  }
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = pal.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (active) pal.p1BaseColor else Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }

      // Rules & Hardware
      item {
        Text("BASE HEALTH & AUDIO", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.riftColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("BASE SHIELD HP", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAC4D0))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 15).forEach { hp ->
              val sel = settings.baseMaxHp == hp
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) palette.riftColor else Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, palette.riftColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(baseMaxHp = hp)) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "$hp HP",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                  color = if (sel) palette.bgColor else Color.White,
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
                tint = palette.p1BaseColor,
              )
              Spacer(Modifier.width(10.dp))
              Text("Laser & Siege FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.bgColor, checkedTrackColor = palette.p1BaseColor),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = palette.p2BaseColor)
              Spacer(Modifier.width(10.dp))
              Text("Tactile Haptics", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.bgColor, checkedTrackColor = palette.p2BaseColor),
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
fun BaseDefenseMapThumbnail(
  mapId: BaseDefenseMapId,
  palette: BaseDefensePaletteId,
  modifier: Modifier = Modifier,
) {
  Canvas(
    modifier =
      modifier
        .aspectRatio(BaseDefenseGeometry.WIDTH / BaseDefenseGeometry.HEIGHT)
        .clip(RoundedCornerShape(10.dp))
        .background(palette.bgColor)
  ) {
    val unit = minOf(size.width / BaseDefenseGeometry.WIDTH, size.height / BaseDefenseGeometry.HEIGHT)
    val ox = (size.width - BaseDefenseGeometry.WIDTH * unit) * 0.5f
    val oy = (size.height - BaseDefenseGeometry.HEIGHT * unit) * 0.5f

    drawLine(
      color = palette.riftColor,
      start = Offset(ox + 0.08f * unit, oy + BaseDefenseGeometry.MID_Y * unit),
      end = Offset(ox + 0.92f * unit, oy + BaseDefenseGeometry.MID_Y * unit),
      strokeWidth = 2.5f,
    )
    drawLine(
      color = palette.p2BaseColor,
      start = Offset(ox + 0.08f * unit, oy + BaseDefenseGeometry.P2_BASE_Y * unit),
      end = Offset(ox + 0.92f * unit, oy + BaseDefenseGeometry.P2_BASE_Y * unit),
      strokeWidth = 3f,
    )
    drawLine(
      color = palette.p1BaseColor,
      start = Offset(ox + 0.08f * unit, oy + BaseDefenseGeometry.P1_BASE_Y * unit),
      end = Offset(ox + 0.92f * unit, oy + BaseDefenseGeometry.P1_BASE_Y * unit),
      strokeWidth = 3f,
    )
    when (mapId) {
      BaseDefenseMapId.OPEN_RIFT -> Unit
      BaseDefenseMapId.TWIN_LANES -> {
        drawRect(palette.riftColor.copy(alpha = 0.7f), Offset(ox + 0.45f * unit, oy + 0.32f * unit), Size(0.10f * unit, 0.20f * unit))
        drawRect(palette.riftColor.copy(alpha = 0.7f), Offset(ox + 0.45f * unit, oy + 0.86f * unit), Size(0.10f * unit, 0.20f * unit))
      }
      BaseDefenseMapId.CENTER_PYLONS -> {
        listOf(0.29f to 0.44f, 0.71f to 0.44f, 0.29f to 0.94f, 0.71f to 0.94f).forEach { (px, py) ->
          drawCircle(palette.riftColor, radius = 0.048f * unit, center = Offset(ox + px * unit, oy + py * unit))
        }
      }
    }
  }
}

@Composable
private fun BaseStatCell(label: String, value: String, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = accent)
    Text(text = label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFBAC4D0))
  }
}
