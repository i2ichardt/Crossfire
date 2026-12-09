package com.example.ui.combat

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
import androidx.compose.material.icons.filled.SmartToy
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.CombatGeometry
import com.example.combat.CombatMaps
import com.example.model.CombatMapId
import com.example.model.CombatPaletteId
import com.example.model.CombatSettings
import com.example.model.CombatStats
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun CombatLobbyScreen(
  settings: CombatSettings,
  stats: CombatStats,
  onUpdateSettings: (CombatSettings) -> Unit,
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
            colors = listOf(palette.hudBg, palette.floorColor.copy(alpha = 0.55f), palette.hudBg)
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
      // Header with Back to Game Picker + Help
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
                  .testTag("combat_back_to_picker")
                  .minimumInteractiveComponentSize()
                  .background(Color.White.copy(alpha = 0.08f), CircleShape)
                  .border(1.dp, palette.wallColor.copy(alpha = 0.6f), CircleShape),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to game picker",
                tint = palette.wallColor,
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "ATARI COMBAT",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.wallColor,
              )
              Text(
                text = "1977 Retro Tank Maze Duel",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFE5D4BC),
              )
            }
          }

          IconButton(
            onClick = onOpenHowToPlay,
            modifier =
              Modifier
                .testTag("combat_how_to_play_button")
                .minimumInteractiveComponentSize()
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, palette.wallColor.copy(alpha = 0.6f), CircleShape),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "How to play Combat",
              tint = palette.wallColor,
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
              .background(Color.Black.copy(alpha = 0.35f))
              .border(1.dp, palette.wallColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          CombatStatCell("P1 WINS", stats.p1Wins, palette.p1TankColor)
          CombatStatCell("P2 WINS", stats.p2Wins, palette.p2TankColor)
          CombatStatCell("CPU WINS", stats.cpuWins, palette.wallColor)
          CombatStatCell("MATCHES", stats.totalMatches, Color.White)
        }
      }

      // Launch Mode Cards (1P vs CPU & 2P Local)
      item {
        Text(
          text = "SELECT BATTLE MODE",
          style = MaterialTheme.typography.labelLarge,
          color = Color(0xFFE5D4BC),
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // 1P vs CPU
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.40f))
                .border(1.8.dp, palette.p1TankColor.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p1TankColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.SmartToy, contentDescription = null, tint = palette.p1TankColor)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("1P VS CPU TANK", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Maze-navigating AI tank with shell evasion & bank shots",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFD0C4B4),
                )
              }
            }

            Spacer(Modifier.height(10.dp))
            Text("CPU DIFFICULTY", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD0C4B4))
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
                      .background(if (active) palette.p1TankColor.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.45f))
                      .border(
                        width = if (active) 1.6.dp else 1.dp,
                        color = if (active) palette.p1TankColor else palette.wallColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(10.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) }
                      .padding(vertical = 8.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = diff.displayName.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (active) palette.p1TankColor else Color(0xFFD0C4B4),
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
                  .testTag("combat_launch_1p_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.p1TankColor,
                  contentColor = palette.hudBg,
                ),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text(
                text = "PLAY VS CPU (${settings.cpuDifficulty.displayName.uppercase()})",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }

          // 2P Local
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.40f))
                .border(1.8.dp, palette.p2TankColor.copy(alpha = 0.75f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p2TankColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.p2TankColor)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("2P LOCAL DUEL", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Face-to-face split portrait · 180° rotated top controls",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFD0C4B4),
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
                  .testTag("combat_launch_2p_button"),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = palette.p2TankColor,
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

      // Arena Maze Selector
      item {
        Text(
          text = "BATTLEFIELD MAZE",
          style = MaterialTheme.typography.labelLarge,
          color = Color(0xFFE5D4BC),
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(CombatMapId.entries) { mapId ->
            val selected = settings.mapId == mapId
            Column(
              modifier =
                Modifier
                  .width(122.dp)
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.Black.copy(alpha = if (selected) 0.55f else 0.30f))
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.wallColor else palette.wallColor.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onUpdateSettings(settings.copy(mapId = mapId)) }
                  .padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              CombatMapThumbnail(
                mapId = mapId,
                palette = palette,
                modifier = Modifier.width(80.dp),
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = mapId.displayName,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = if (selected) palette.wallColor else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Color Palette Selector
      item {
        Text(
          text = "ATARI COLOR THEME",
          style = MaterialTheme.typography.labelLarge,
          color = Color(0xFFE5D4BC),
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          CombatPaletteId.entries.chunked(2).forEach { row ->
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
                        color = if (active) pal.wallColor else palette.wallColor.copy(alpha = 0.3f),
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
                        .background(pal.floorColor)
                        .border(1.5.dp, pal.wallColor, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p1TankColor))
                      Box(Modifier.size(7.dp).clip(CircleShape).background(pal.p2TankColor))
                    }
                  }
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = pal.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    color = if (active) pal.wallColor else Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }

      // Rules & Variants
      item {
        Text(
          text = "COMBAT RULES & VARIANTS",
          style = MaterialTheme.typography.labelLarge,
          color = Color(0xFFE5D4BC),
        )
        Spacer(Modifier.height(8.dp))
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.wallColor.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text("TARGET SCORE", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD0C4B4))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(5, 10, 15).forEach { goal ->
              val sel = settings.targetScore == goal
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) palette.wallColor else Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, palette.wallColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(targetScore = goal)) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = "$goal HITS",
                  style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                  color = if (sel) palette.hudBg else Color.White,
                )
              }
            }
          }

          CombatToggleRow(
            label = "Tank-Pong Ricochet Shots",
            checked = settings.ricochetEnabled,
            accent = palette.wallColor,
            thumbOff = palette.hudBg,
            onCheckedChange = { onUpdateSettings(settings.copy(ricochetEnabled = it)) },
          )
          CombatToggleRow(
            label = "Invisible Tanks (Stealth Blink)",
            checked = settings.invisibleMode,
            accent = palette.p2TankColor,
            thumbOff = palette.hudBg,
            onCheckedChange = { onUpdateSettings(settings.copy(invisibleMode = it)) },
          )
          CombatToggleRow(
            label = "Retro Atari Sound FX",
            checked = settings.soundEnabled,
            accent = palette.p1TankColor,
            thumbOff = palette.hudBg,
            icon =
              if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
              else Icons.AutoMirrored.Filled.VolumeOff,
            onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
          )
          CombatToggleRow(
            label = "Tactile Haptics",
            checked = settings.hapticsEnabled,
            accent = palette.p2TankColor,
            thumbOff = palette.hudBg,
            icon = Icons.Filled.Vibration,
            onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
          )
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
fun CombatMapThumbnail(
  mapId: CombatMapId,
  palette: CombatPaletteId,
  modifier: Modifier = Modifier,
) {
  val walls = remember(mapId) { CombatMaps.wallsFor(mapId) }
  Canvas(
    modifier =
      modifier
        .aspectRatio(CombatGeometry.WIDTH / CombatGeometry.HEIGHT)
        .clip(RoundedCornerShape(10.dp))
        .background(palette.floorColor)
  ) {
    val unit = minOf(size.width / CombatGeometry.WIDTH, size.height / CombatGeometry.HEIGHT)
    val ox = (size.width - CombatGeometry.WIDTH * unit) * 0.5f
    val oy = (size.height - CombatGeometry.HEIGHT * unit) * 0.5f
    for (w in walls) {
      drawRect(
        color = palette.wallColor,
        topLeft = Offset(ox + w.left * unit, oy + w.top * unit),
        size = Size((w.right - w.left) * unit, (w.bottom - w.top) * unit),
      )
    }
  }
}

@Composable
private fun CombatStatCell(label: String, value: Int, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = "$value", style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = accent)
    Text(text = label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFD0C4B4))
  }
}

@Composable
private fun CombatToggleRow(
  label: String,
  checked: Boolean,
  accent: Color,
  thumbOff: Color,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      if (icon != null) {
        Icon(icon, contentDescription = null, tint = accent)
        Spacer(Modifier.width(10.dp))
      }
      Text(label, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(checkedThumbColor = thumbOff, checkedTrackColor = accent),
    )
  }
}
