package com.example.ui.nascar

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.NascarFuelMode
import com.example.model.NascarPaletteId
import com.example.model.NascarSettings
import com.example.model.NascarStats
import com.example.model.NascarTrackId
import com.example.nascar.NascarGeometry
import com.example.nascar.NascarTrackRegistry
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun NascarLobbyScreen(
  settings: NascarSettings,
  stats: NascarStats,
  onUpdateSettings: (NascarSettings) -> Unit,
  onLaunchRace: (GameMode) -> Unit,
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
            colors = listOf(palette.stadiumBg, palette.asphaltColor.copy(alpha = 0.65f), palette.stadiumBg)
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
                  .testTag("nascar_back_to_picker")
                  .minimumInteractiveComponentSize()
                  .background(Color.White.copy(alpha = 0.08f), CircleShape)
                  .border(1.dp, palette.wallAccent.copy(alpha = 0.6f), CircleShape),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to game picker",
                tint = palette.wallAccent,
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "STOCK CAR 500",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.wallAccent,
              )
              Text(
                text = "Oval Pack Racing · Fuel & Pit Strategy",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD6DEE8),
              )
            }
          }

          IconButton(
            onClick = onOpenHowToPlay,
            modifier =
              Modifier
                .testTag("nascar_how_to_play_button")
                .minimumInteractiveComponentSize()
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, palette.wallAccent.copy(alpha = 0.6f), CircleShape),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "How to play Stock Car 500",
              tint = palette.wallAccent,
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
              .border(1.dp, palette.wallAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          NascarStatCell("P1 WINS", stats.p1Wins, palette.p1CarColor)
          NascarStatCell("P2 WINS", stats.p2Wins, palette.p2CarColor)
          NascarStatCell("PIT STOPS", stats.totalPitStops, palette.wallAccent)
          NascarStatCell("RACES", stats.totalRaces, Color.White)
        }
      }

      // Race Mode Launch Cards
      item {
        Text("SELECT RACE MODE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // 1P Pack Race
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p1CarColor.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p1CarColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = palette.p1CarColor)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("1P VS 5-CAR PACK", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Draft in the pack, switch RICH/ECO fuel mix, and time your Pit Stops",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(10.dp))
            Text("PACK DIFFICULTY", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAC4D0))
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
                      .background(if (active) palette.p1CarColor.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f))
                      .border(
                        width = if (active) 1.6.dp else 1.dp,
                        color = if (active) palette.p1CarColor else palette.wallAccent.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(10.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) }
                      .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = diff.displayName.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (active) palette.p1CarColor else Color(0xFFBAC4D0),
                  )
                }
              }
            }

            Spacer(Modifier.height(12.dp))

            Button(
              onClick = { onLaunchRace(GameMode.ONE_PLAYER_CPU) },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("nascar_launch_1p_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.p1CarColor,
                  contentColor = palette.stadiumBg,
                ),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text(
                text = "RACE 1P PACK (${settings.cpuDifficulty.displayName.uppercase()})",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          // 2P Local Split + Pack
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p2CarColor.copy(alpha = 0.78f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p2CarColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.p2CarColor)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("2P LOCAL + TRAFFIC", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Head-to-head split portrait with 180° top deck & 4 drafting AI cars",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(12.dp))

            Button(
              onClick = { onLaunchRace(GameMode.TWO_PLAYER_LOCAL) },
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("nascar_launch_2p_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.p2CarColor,
                  contentColor = Color.White,
                ),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("RACE 2P LOCAL", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Track Selector
      item {
        Text("SELECT SPEEDWAY", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(NascarTrackId.entries) { trackId ->
            val selected = settings.trackId == trackId
            Column(
              modifier =
                Modifier
                  .width(126.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.Black.copy(alpha = if (selected) 0.55f else 0.30f))
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.wallAccent else palette.wallAccent.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onUpdateSettings(settings.copy(trackId = trackId)) }
                  .padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              NascarTrackThumbnail(trackId = trackId, palette = palette, modifier = Modifier.width(82.dp))
              Spacer(Modifier.height(6.dp))
              Text(
                text = trackId.displayName,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = if (selected) palette.wallAccent else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = trackId.milesLabel,
                style = MonoTabularStyle.copy(fontSize = 10.sp),
                color = Color(0xFFBAC4D0),
              )
            }
          }
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = settings.trackId.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFFBAC4D0),
        )
      }

      // Speedway Theme Picker
      item {
        Text("SPEEDWAY THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          NascarPaletteId.entries.chunked(2).forEach { row ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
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
                        color = if (active) pal.wallAccent else palette.wallAccent.copy(alpha = 0.3f),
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
                        .background(pal.asphaltColor)
                        .border(1.5.dp, pal.wallAccent, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p1CarColor))
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p2CarColor))
                    }
                  }
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = pal.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (active) pal.wallAccent else Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }

      // Race Rules & Fuel Burn Settings
      item {
        Text("LAPS, FUEL & AUDIO", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.wallAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("RACE DISTANCE", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAC4D0))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(8, 12, 20).forEach { laps ->
              val sel = settings.totalLaps == laps
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) palette.wallAccent else Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, palette.wallAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(totalLaps = laps)) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "$laps LAPS",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                  color = if (sel) palette.stadiumBg else Color.White,
                )
              }
            }
          }

          Text("FUEL CONSUMPTION", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAC4D0))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            NascarFuelMode.entries.forEach { fm ->
              val sel = settings.fuelMode == fm
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) palette.p1CarColor else Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, palette.p1CarColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(fuelMode = fm)) }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = fm.displayName.uppercase(),
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                  color = if (sel) palette.stadiumBg else Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
          Text(
            text = settings.fuelMode.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFBAC4D0),
          )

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
                tint = palette.p1CarColor,
              )
              Spacer(Modifier.width(10.dp))
              Text("Race Telemetry Audio", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.stadiumBg, checkedTrackColor = palette.p1CarColor),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = palette.p2CarColor)
              Spacer(Modifier.width(10.dp))
              Text("Tactile Haptics", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.stadiumBg, checkedTrackColor = palette.p2CarColor),
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
fun NascarTrackThumbnail(
  trackId: NascarTrackId,
  palette: NascarPaletteId,
  modifier: Modifier = Modifier,
) {
  val track = remember(trackId) { NascarTrackRegistry.get(trackId) }
  Canvas(
    modifier =
      modifier
        .aspectRatio(NascarGeometry.WIDTH / NascarGeometry.HEIGHT)
        .clip(RoundedCornerShape(10.dp))
        .background(palette.infieldColor)
  ) {
    val unit = minOf(size.width / NascarGeometry.WIDTH, size.height / NascarGeometry.HEIGHT)
    val ox = (size.width - NascarGeometry.WIDTH * unit) * 0.5f
    val oy = (size.height - NascarGeometry.HEIGHT * unit) * 0.5f
    val p = Path()
    for (i in track.samples.indices step 8) {
      val s = track.samples[i]
      val px = ox + s.x * unit
      val py = oy + s.y * unit
      if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
    }
    p.close()
    drawPath(p, color = palette.wallAccent, style = Stroke(width = 0.22f * unit, join = StrokeJoin.Round))
    drawPath(p, color = palette.asphaltColor, style = Stroke(width = 0.18f * unit, join = StrokeJoin.Round))
    val sf = track.sampleAt(0f)
    drawCircle(Color.White, radius = 3f, center = Offset(ox + sf.x * unit, oy + sf.y * unit))
  }
}

@Composable
private fun NascarStatCell(label: String, value: Int, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = "$value", style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = accent)
    Text(text = label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFBAC4D0))
  }
}
