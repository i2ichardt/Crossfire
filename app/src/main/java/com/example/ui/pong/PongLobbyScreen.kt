package com.example.ui.pong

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsTennis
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.LeaderboardCatalog
import com.example.model.PongMode
import com.example.model.PongPaletteId
import com.example.model.PongSettings
import com.example.model.PongStats
import com.example.model.PongTargetScore
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.leaderboard.GameLeaderboardDialog
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import com.example.ui.theme.studioBackdropDrawableFor

@Composable
fun PongLobbyScreen(
  settings: PongSettings,
  stats: PongStats,
  onUpdateSettings: (PongSettings) -> Unit,
  onLaunchMatch: (PongMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val palette = settings.paletteId
  val topRecord = LeaderboardStore.topEntry(ArcadeGame.PONG)
  var showLeaderboard by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = studioBackdropDrawableFor(ArcadeGame.PONG),
      topTint = palette.arenaTop,
      bottomTint = palette.arenaBottom,
      accentGlow = palette.p1Color,
      secondaryGlow = palette.p2Color,
      imageAlpha = 0.56f,
    )

    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header Bar
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              IconButton(
                onClick = onBackToPicker,
                modifier =
                  Modifier
                    .testTag("pong_back_to_picker")
                    .minimumInteractiveComponentSize()
                    .background(Color.Black.copy(alpha = 0.36f), CircleShape)
                    .border(1.2.dp, palette.p1Color.copy(alpha = 0.7f), CircleShape),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back to game picker",
                  tint = palette.p1Color,
                )
              }
              Spacer(Modifier.width(12.dp))
              Column {
                Text(
                  text = "NEON PONG",
                  style = MaterialTheme.typography.headlineLarge,
                  color = Color.White,
                )
                Text(
                  text = "120Hz Curve Spin · Arcade Power-Ups · 2P Tabletop",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFCBD5E1),
                )
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              IconButton(
                onClick = { showLeaderboard = true },
                modifier =
                  Modifier
                    .testTag("pong_leaderboard_button")
                    .minimumInteractiveComponentSize()
                    .background(Color.Black.copy(alpha = 0.36f), CircleShape)
                    .border(1.2.dp, palette.goldAccent.copy(alpha = 0.75f), CircleShape),
              ) {
                Icon(
                  imageVector = Icons.Filled.Leaderboard,
                  contentDescription = "Pong Leaderboard",
                  tint = palette.goldAccent,
                )
              }
              IconButton(
                onClick = onOpenHowToPlay,
                modifier =
                  Modifier
                    .testTag("pong_how_to_play_button")
                    .minimumInteractiveComponentSize()
                    .background(Color.Black.copy(alpha = 0.36f), CircleShape)
                    .border(1.2.dp, palette.p2Color.copy(alpha = 0.7f), CircleShape),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                  contentDescription = "How to play Pong",
                  tint = palette.p2Color,
                )
              }
            }
          }
        }

        // Stats & Record Strip
        item {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.46f))
                .border(1.2.dp, palette.p1Color.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            PongStatCell("P1 WINS", "${stats.p1Wins}", palette.p1Color)
            PongStatCell("P2 WINS", "${stats.p2Wins}", palette.p2Color)
            PongStatCell("BEST RALLY", "${stats.longestRally}", palette.goldAccent)
            PongStatCell(
              label = "TOP SCORE",
              value = topRecord?.let { LeaderboardCatalog.formatScore(ArcadeGame.PONG, it.score).removeSuffix(" PTS") } ?: "${stats.highScore}",
              accent = Color.White,
            )
          }
        }

        // Mode Launch Cards
        item {
          Text("SELECT MODE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
          Spacer(Modifier.height(8.dp))
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // 1P vs CPU
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(
                    Brush.linearGradient(
                      listOf(palette.hudSurface.copy(alpha = 0.88f), Color.Black.copy(alpha = 0.65f))
                    )
                  )
                  .border(1.8.dp, palette.p1Color.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                  .padding(16.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier
                      .size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(palette.p1Color.copy(alpha = 0.18f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Filled.SportsTennis, contentDescription = null, tint = palette.p1Color)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text("1P ARENA VS CPU", style = MaterialTheme.typography.titleLarge, color = Color.White)
                  Text(
                    "Bend shots with paddle spin, smash power-up orbs & beat the AI to ${settings.targetScore.points} points.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                  )
                }
              }

              Spacer(Modifier.height(10.dp))
              CpuDifficultySlider(
                difficulty = settings.cpuDifficulty,
                onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
                accentColor = palette.p1Color,
                labelColor = Color(0xFFCBD5E1),
                testTagPrefix = "pong",
              )

              Spacer(Modifier.height(12.dp))
              Button(
                onClick = { onLaunchMatch(PongMode.ONE_PLAYER_CPU) },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("pong_launch_1p_button"),
                colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = Color(0xFF040914)),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("PLAY 1P (${settings.cpuDifficulty.displayName.uppercase()})", style = MaterialTheme.typography.labelLarge)
              }
            }

            // 2P Local Tabletop Duel
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(
                    Brush.linearGradient(
                      listOf(palette.hudSurface.copy(alpha = 0.88f), Color.Black.copy(alpha = 0.65f))
                    )
                  )
                  .border(1.8.dp, palette.p2Color.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                  .padding(16.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier
                      .size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(palette.p2Color.copy(alpha = 0.18f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.p2Color)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text("2P TABLETOP DUEL", style = MaterialTheme.typography.titleLarge, color = Color.White)
                  Text(
                    "Same-device simultaneous multi-touch! Player 1 guards bottom, Player 2 guards top.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                  )
                }
              }

              Spacer(Modifier.height(12.dp))
              Button(
                onClick = { onLaunchMatch(PongMode.TWO_PLAYER_LOCAL) },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("pong_launch_2p_button"),
                colors = ButtonDefaults.buttonColors(containerColor = palette.p2Color, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("PLAY 2P DUEL", style = MaterialTheme.typography.labelLarge)
              }
            }

            // Solo Endless Rally High Score
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(18.dp))
                  .background(
                    Brush.linearGradient(
                      listOf(palette.hudSurface.copy(alpha = 0.88f), Color.Black.copy(alpha = 0.65f))
                    )
                  )
                  .border(1.8.dp, palette.goldAccent.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                  .padding(16.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier =
                    Modifier
                      .size(44.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(palette.goldAccent.copy(alpha = 0.18f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.goldAccent)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text("ENDLESS RALLY (HIGH SCORE)", style = MaterialTheme.typography.titleLarge, color = Color.White)
                  Text(
                    "3 lives vs a plasma rebound wall with a moving +50 bonus bumper — chase the #1 leaderboard score!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1),
                  )
                }
              }

              Spacer(Modifier.height(12.dp))
              Button(
                onClick = { onLaunchMatch(PongMode.SOLO_RALLY) },
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("pong_launch_solo_button"),
                colors = ButtonDefaults.buttonColors(containerColor = palette.goldAccent, contentColor = Color(0xFF0A0D16)),
                shape = RoundedCornerShape(12.dp),
              ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("PLAY ENDLESS RALLY", style = MaterialTheme.typography.labelLarge)
              }
            }
          }
        }

        // Match Rules & Toggles
        item {
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.44f))
                .border(1.dp, palette.courtLine.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text("PLAY TO SCORE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              PongTargetScore.entries.forEach { target ->
                val selected = settings.targetScore == target
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (selected) palette.p1Color.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                      .border(
                        width = if (selected) 1.8.dp else 1.dp,
                        color = if (selected) palette.p1Color else Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(10.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(targetScore = target)) }
                      .padding(vertical = 10.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = target.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) palette.p1Color else Color.White,
                  )
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = palette.goldAccent)
                Spacer(Modifier.width(10.dp))
                Column {
                  Text("Arcade Power-Ups", style = MaterialTheme.typography.titleMedium, color = Color.White)
                  Text("Wide Paddle · Hyper Smash · Multi-Ball · Shield", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                }
              }
              Switch(
                checked = settings.powerUpsEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(powerUpsEnabled = it)) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = palette.goldAccent),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                  contentDescription = null,
                  tint = palette.p1Color,
                )
                Spacer(Modifier.width(10.dp))
                Text("Synth Pong FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
              }
              Switch(
                checked = settings.soundEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = palette.p1Color),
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
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.p2Color),
              )
            }
          }
        }

        // Table Theme Picker
        item {
          Text("ARENA THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
          Spacer(Modifier.height(8.dp))
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PongPaletteId.entries.chunked(2).forEach { row ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { pal ->
                  val active = settings.paletteId == pal
                  Row(
                    modifier =
                      Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(pal.arenaBottom.copy(alpha = if (active) 0.92f else 0.55f))
                        .border(
                          width = if (active) 2.dp else 1.dp,
                          color = if (active) pal.p1Color else Color.White.copy(alpha = 0.2f),
                          shape = RoundedCornerShape(12.dp),
                        )
                        .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Canvas(Modifier.size(20.dp)) {
                      drawRoundRect(
                        color = pal.p1Color,
                        topLeft = Offset(0f, size.height * 0.7f),
                        size = Size(size.width, size.height * 0.26f),
                        cornerRadius = CornerRadius(4f, 4f),
                      )
                      drawRoundRect(
                        color = pal.p2Color,
                        topLeft = Offset(0f, size.height * 0.04f),
                        size = Size(size.width, size.height * 0.26f),
                        cornerRadius = CornerRadius(4f, 4f),
                      )
                      drawCircle(color = pal.ballColor, radius = size.minDimension * 0.16f)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                      text = pal.displayName,
                      style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                      color = if (active) pal.p1Color else Color.White,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }

        item { Spacer(Modifier.height(14.dp)) }
      }
    }

    if (showLeaderboard) {
      GameLeaderboardDialog(
        game = ArcadeGame.PONG,
        onDismiss = { showLeaderboard = false },
      )
    }
  }
}

@Composable
private fun PongStatCell(label: String, value: String, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = accent)
    Text(text = label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFBAC4D0))
  }
}
