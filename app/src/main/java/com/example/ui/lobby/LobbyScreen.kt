package com.example.ui.lobby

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ArenaTheme
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.GoalGuardWidth
import com.example.model.LifetimeStats
import com.example.model.MatchSettings
import com.example.model.PlayfieldId
import com.example.model.PuckSetup
import com.example.ui.components.PlayfieldThumbnail
import com.example.ui.theme.ArenaPalette
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LobbyScreen(
  settings: MatchSettings,
  stats: LifetimeStats,
  textures: Map<PlayfieldId, ImageBitmap>,
  onUpdateSettings: (MatchSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val palette = LocalArenaPalette.current

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(palette.background, palette.surface, palette.background)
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
      // 1. Arcade Header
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
                  .testTag("crossfire_back_to_picker")
                  .minimumInteractiveComponentSize()
                  .background(palette.surfaceElevated, CircleShape)
                  .border(1.dp, palette.surfaceBorder, CircleShape),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to game picker",
                tint = palette.p1Accent,
              )
            }
            Spacer(Modifier.width(10.dp))
            CrossfireEmblem(palette = palette, modifier = Modifier.size(40.dp))
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "CROSSFIRE DUEL",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.textPrimary,
              )
              Text(
                text = "120Hz Tabletop Arcade",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
              )
            }
          }

          IconButton(
            onClick = onOpenHowToPlay,
            modifier =
              Modifier
                .testTag("how_to_play_button")
                .minimumInteractiveComponentSize()
                .background(palette.surfaceElevated, CircleShape)
                .border(1.dp, palette.surfaceBorder, CircleShape),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = stringResource(R.string.cd_how_to_play),
              tint = palette.p1Accent,
            )
          }
        }
      }

      // 2. Lifetime Stats Strip
      item {
        LifetimeStatsStrip(stats = stats, palette = palette)
      }

      // 3. Mode Launch Cards (1P vs CPU, 2P Local)
      item {
        SectionHeader("SELECT BATTLE MODE", palette)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // 1P vs CPU Card
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                  Brush.linearGradient(
                    colors = listOf(palette.surfaceElevated, palette.surface)
                  )
                )
                .border(
                  width = 1.8.dp,
                  color = palette.p1Accent.copy(alpha = 0.7f),
                  shape = RoundedCornerShape(18.dp),
                )
                .padding(16.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(42.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(palette.p1Accent.copy(alpha = 0.16f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.SmartToy,
                    contentDescription = null,
                    tint = palette.p1Accent,
                  )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "1P VS CPU",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                  )
                  Text(
                    text = "Adaptive AI with lead targeting & obstacle banking",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                  )
                }
              }

              Spacer(Modifier.height(10.dp))

              Text(
                text = "CPU DIFFICULTY",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
              )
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
                        .testTag("cpu_diff_${diff.name.lowercase()}")
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) palette.p1Accent.copy(alpha = 0.22f) else palette.background.copy(alpha = 0.6f))
                        .border(
                          width = if (active) 1.6.dp else 1.dp,
                          color = if (active) palette.p1Accent else palette.surfaceBorder,
                          shape = RoundedCornerShape(10.dp),
                        )
                        .clickable {
                          onUpdateSettings(settings.copy(cpuDifficulty = diff))
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = diff.displayName.uppercase(),
                      style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                      color = if (active) palette.p1Glow else palette.textSecondary,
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
                    .testTag("launch_1p_button"),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = palette.p1Accent,
                    contentColor = palette.background,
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
          }

          // 2P Local Duel Card
          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                  Brush.linearGradient(
                    colors = listOf(palette.surfaceElevated, palette.surface)
                  )
                )
                .border(
                  width = 1.8.dp,
                  color = palette.p2Accent.copy(alpha = 0.7f),
                  shape = RoundedCornerShape(18.dp),
                )
                .padding(16.dp)
          ) {
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(42.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(palette.p2Accent.copy(alpha = 0.16f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = null,
                    tint = palette.p2Accent,
                  )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "2P LOCAL DUEL",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                  )
                  Text(
                    text = "Face-to-face split portrait · 180° rotated top deck",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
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
                    .testTag("launch_2p_button"),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = palette.p2Accent,
                    contentColor = palette.background,
                  ),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "PLAY 2P LOCAL",
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }

      // 4. Playfield & Obstacles Visual Texture Grid
      item {
        SectionHeader("PLAYFIELD & OBSTACLES", palette)
        Spacer(Modifier.height(8.dp))
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(PlayfieldId.entries) { pf ->
            val selected = settings.playfield == pf
            Column(
              modifier =
                Modifier
                  .width(126.dp)
                  .testTag("playfield_card_${pf.name.lowercase()}")
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (selected) palette.surfaceElevated else palette.surface)
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.p1Accent else palette.surfaceBorder,
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onUpdateSettings(settings.copy(playfield = pf)) }
                  .padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              PlayfieldThumbnail(
                playfieldId = pf,
                texture = textures[pf],
                palette = palette,
                selected = selected,
                modifier = Modifier.width(84.dp),
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = pf.displayName,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = if (selected) palette.p1Accent else palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = pf.surfaceName,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
        Spacer(Modifier.height(6.dp))
        Text(
          text = settings.playfield.description,
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textSecondary,
        )
      }

      // 5. Arena Theme Selector
      item {
        SectionHeader("ARENA COLOR THEME", palette)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          ArenaTheme.entries.chunked(2).forEach { rowThemes ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowThemes.forEach { theme ->
                val active = settings.arenaTheme == theme
                Row(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .testTag("theme_${theme.name.lowercase()}")
                      .clip(RoundedCornerShape(14.dp))
                      .background(if (active) palette.surfaceElevated else palette.surface)
                      .border(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) palette.p1Accent else palette.surfaceBorder,
                        shape = RoundedCornerShape(14.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(arenaTheme = theme)) }
                      .padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  // Tri-color swatch
                  Box(
                    modifier =
                      Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(theme.backgroundHex))
                        .border(1.dp, palette.surfaceBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                      Box(Modifier.size(8.dp).clip(CircleShape).background(Color(theme.p1Hex)))
                      Box(Modifier.size(8.dp).clip(CircleShape).background(Color(theme.p2Hex)))
                    }
                  }
                  Spacer(Modifier.width(8.dp))
                  Column {
                    Text(
                      text = theme.displayName,
                      style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                      color = if (active) palette.p1Accent else palette.textPrimary,
                      maxLines = 1,
                    )
                    Text(
                      text = theme.subtitle,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                      color = palette.textSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 6. Match Rules & Hardware Toggles
      item {
        SectionHeader("MATCH RULES & AUDIO", palette)
        Spacer(Modifier.height(8.dp))
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(palette.surface)
              .border(1.dp, palette.surfaceBorder, RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Goal Limit: 3, 5, 7
          RuleChipRow(
            label = "TARGET GOALS",
            options = listOf(3, 5, 7),
            selected = settings.targetGoalLimit,
            optionLabel = { "$it GOALS" },
            palette = palette,
            onSelect = { onUpdateSettings(settings.copy(targetGoalLimit = it)) },
          )

          // Puck Setup
          RuleChipRow(
            label = "PUCK SETUP",
            options = PuckSetup.entries,
            selected = settings.puckSetup,
            optionLabel = { "${it.displayName} (${it.subtitle})" },
            palette = palette,
            onSelect = { onUpdateSettings(settings.copy(puckSetup = it)) },
          )

          // Goal Guard Width
          RuleChipRow(
            label = "GOAL GUARD",
            options = GoalGuardWidth.entries,
            selected = settings.goalGuardWidth,
            optionLabel = { it.displayName.uppercase() },
            palette = palette,
            onSelect = { onUpdateSettings(settings.copy(goalGuardWidth = it)) },
          )

          // Sound & Haptics switches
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
              Text(
                text = "Procedural Sound FX",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              modifier = Modifier.testTag("sound_toggle"),
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = palette.background,
                  checkedTrackColor = palette.p1Accent,
                ),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Vibration,
                contentDescription = null,
                tint = palette.p2Accent,
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = "Tactile Haptics",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
              )
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              modifier = Modifier.testTag("haptics_toggle"),
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = palette.background,
                  checkedTrackColor = palette.p2Accent,
                ),
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun SectionHeader(title: String, palette: ArenaPalette) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = palette.textSecondary,
  )
}

@Composable
private fun LifetimeStatsStrip(stats: LifetimeStats, palette: ArenaPalette) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(palette.surface.copy(alpha = 0.85f))
        .border(1.dp, palette.surfaceBorder, RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
  ) {
    StatCell("P1 WINS", stats.p1Wins, palette.p1Accent, palette)
    StatCell("P2 WINS", stats.p2Wins, palette.p2Accent, palette)
    StatCell("CPU WINS", stats.cpuWins, palette.starPuckFill, palette)
    StatCell("MATCHES", stats.totalMatches, palette.textPrimary, palette)
  }
}

@Composable
private fun StatCell(label: String, value: Int, accent: Color, palette: ArenaPalette) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = "$value",
      style = ScoreboardDisplayStyle.copy(fontSize = 20.sp),
      color = accent,
    )
    Text(
      text = label,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = palette.textSecondary,
    )
  }
}

@Composable
private fun <T> RuleChipRow(
  label: String,
  options: List<T>,
  selected: T,
  optionLabel: (T) -> String,
  palette: ArenaPalette,
  onSelect: (T) -> Unit,
) {
  Column {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = palette.textSecondary,
    )
    Spacer(Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      options.forEach { option ->
        val isSelected = option == selected
        Box(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .background(if (isSelected) palette.p1Accent else palette.background.copy(alpha = 0.55f))
              .border(
                1.dp,
                if (isSelected) palette.p1Glow else palette.surfaceBorder,
                RoundedCornerShape(10.dp),
              )
              .clickable { onSelect(option) }
              .padding(horizontal = 6.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = optionLabel(option),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
            color = if (isSelected) palette.background else palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun CrossfireEmblem(palette: ArenaPalette, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier) {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    val r = size.minDimension * 0.45f
    drawCircle(color = palette.surfaceElevated, radius = r, center = c)
    drawCircle(color = palette.p1Accent, radius = r, center = c, style = Stroke(width = 2.5f))
    val star =
      Path().apply {
        for (i in 0 until 12) {
          val ang = (i * PI / 6.0).toFloat()
          val rad = if (i % 2 == 0) r * 0.78f else r * 0.40f
          val px = c.x + cos(ang) * rad
          val py = c.y + sin(ang) * rad
          if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
      }
    drawPath(star, color = palette.starPuckFill)
    drawCircle(color = palette.p2Accent, radius = r * 0.2f, center = c)
  }
}
