package com.example.ui.balloonarchery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.BalloonArcherySettings
import com.example.model.BalloonArcheryStats
import com.example.model.BalloonKind
import com.example.model.BalloonMultiplayerMode
import com.example.model.BalloonPaletteId
import com.example.model.BalloonPlayerSetup
import com.example.model.BalloonRoundDuration
import com.example.model.CpuDifficulty
import com.example.model.LeaderboardCatalog
import com.example.ui.leaderboard.GameCareerSummary
import com.example.ui.leaderboard.GameLeaderboardDialog
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreHeroCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun BalloonArcheryLobbyScreen(
  settings: BalloonArcherySettings,
  stats: BalloonArcheryStats,
  onUpdateSettings: (BalloonArcherySettings) -> Unit,
  onStartMatch: () -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val p = settings.paletteId
  var showLeaderboard by remember { mutableStateOf(false) }
  val topRecord = LeaderboardStore.topEntry(ArcadeGame.BALLOON_ARCHERY)

  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_arena_sports_1797419596771,
      topTint = p.skyTop,
      bottomTint = p.hudSurface,
      accentGlow = p.goldAccent,
      secondaryGlow = p.p1Accent,
      imageAlpha = 0.60f,
    )

    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 620.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Floating Studio Top Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          AppStoreGlassIconButton(
            onClick = onBackToPicker,
            surfaceColor = p.hudSurface,
            borderColor = p.p1Accent,
            modifier = Modifier.testTag("balloon_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = p.textPrimary)
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppStoreGlassIconButton(
              onClick = { showLeaderboard = true },
              surfaceColor = p.hudSurface,
              borderColor = p.goldAccent,
              modifier = Modifier.testTag("balloon_lobby_leaderboard_button"),
            ) {
              Icon(Icons.Filled.EmojiEvents, contentDescription = "Highscore Leaderboard", tint = p.goldAccent)
            }
            AppStoreGlassIconButton(
              onClick = onOpenHowToPlay,
              surfaceColor = p.hudSurface,
              borderColor = p.p1Accent,
              modifier = Modifier.testTag("balloon_help_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = p.textPrimary)
            }
          }
        }

        // Featured App Store Hero Banner
        AppStoreHeroCard(
          backdropRes = R.drawable.img_studio_arena_sports_1797419596771,
          editionLabel = "CHAMPIONSHIP ARCHERY",
          title = "BALLOON BOW",
          subtitle = "6 COLORED TIERS · SPLIT-SCREEN 2P & TURN-BASED DUEL",
          accentColor = p.goldAccent,
          bottomScrimColor = p.hudSurface,
          height = 170.dp,
        )

        // Gleaming 3D Primary CTA
        AppStoreGlossyButton(
          onClick = onStartMatch,
          accentColor = p.goldAccent,
          height = 58.dp,
          cornerRadius = 18.dp,
          modifier = Modifier.fillMaxWidth().testTag("balloon_start_button"),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(24.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            "DRAW YOUR BOW!",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.2.sp),
            color = Color(0xFF1A1000),
          )
        }

        // Stats & Leaderboard Preview Strip
        AppStoreGlassCard(
          surfaceTop = p.skyTop,
          surfaceBottom = p.hudSurface,
          accentBorder = p.goldAccent,
          cornerRadius = 18.dp,
          modifier = Modifier.fillMaxWidth().clickable { showLeaderboard = true },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BalloonStatPill(
              label = "#1 RECORD",
              value = topRecord?.let { LeaderboardCatalog.formatScore(ArcadeGame.BALLOON_ARCHERY, it.score) } ?: "${stats.highScore} PTS",
              valueColor = p.goldAccent,
              labelColor = p.textMuted,
            )
            BalloonStatPill("POPPED", "${stats.totalPopped}", p.p1Accent, p.textMuted)
            BalloonStatPill("P1 / P2", "${stats.p1Wins}/${stats.p2Wins}", p.p2Accent, p.textMuted)
            Icon(Icons.Filled.EmojiEvents, contentDescription = "Open Leaderboard", tint = p.goldAccent, modifier = Modifier.size(22.dp))
          }
        }

        // Balloon Point Tiers Legend
        BalloonSectionCard(title = "BALLOON POINT VALUES", palette = p) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            BalloonKind.entries.forEach { kind ->
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(32.dp)
                      .shadow(6.dp, CircleShape, spotColor = kind.fillColor)
                      .clip(CircleShape)
                      .background(Brush.radialGradient(listOf(kind.highlightColor, kind.fillColor, kind.outlineColor)))
                      .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    "${kind.points}",
                    style = MonoTabularStyle.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Black),
                    color = if (kind == BalloonKind.GOLD) Color.Black else Color.White,
                  )
                }
                Text(
                  kind.label,
                  style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                  color = p.textPrimary,
                  maxLines = 1,
                )
              }
            }
          }
          Text(
            "Full-draw arrows glow gold and pierce up to 3 balloons for +25 Double & +60 Triple Skewer bonuses!",
            style = MaterialTheme.typography.bodySmall,
            color = p.textMuted,
          )
        }

        // Player Setup (2P Local / 1P vs CPU / Solo)
        BalloonSectionCard(title = "PLAYERS", palette = p) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BalloonPlayerSetup.entries.forEach { setup ->
              val sel = settings.playerSetup == setup
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (sel) p.p1Accent.copy(alpha = 0.25f) else p.hudSurface.copy(alpha = 0.6f),
                border = BorderStroke(if (sel) 1.6.dp else 1.dp, if (sel) lerp(p.p1Accent, Color.White, 0.35f) else p.textMuted.copy(alpha = 0.25f)),
                modifier =
                  Modifier
                    .weight(1f)
                    .clickable { onUpdateSettings(settings.copy(playerSetup = setup)) }
                    .testTag("balloon_setup_${setup.name.lowercase()}"),
              ) {
                Column(
                  modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    setup.displayName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    color = if (sel) lerp(p.p1Accent, Color.White, 0.35f) else p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }

        // Multiplayer Format (Split-Screen vs Turn-Based)
        if (settings.playerSetup != BalloonPlayerSetup.SOLO_HIGHSCORE) {
          BalloonSectionCard(title = "MULTIPLAYER FORMAT", palette = p) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              BalloonMultiplayerMode.entries.forEach { mp ->
                val sel = settings.multiplayerMode == mp
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = if (sel) p.goldAccent.copy(alpha = 0.22f) else p.hudSurface.copy(alpha = 0.6f),
                  border = BorderStroke(if (sel) 1.6.dp else 1.dp, if (sel) p.goldAccent else p.textMuted.copy(alpha = 0.25f)),
                  modifier =
                    Modifier
                      .weight(1f)
                      .clickable { onUpdateSettings(settings.copy(multiplayerMode = mp)) }
                      .testTag("balloon_mp_${mp.name.lowercase()}"),
                ) {
                  Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                      mp.displayName,
                      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                      color = if (sel) p.goldAccent else p.textPrimary,
                    )
                    Text(
                      mp.subtitle,
                      style = MaterialTheme.typography.bodySmall,
                      color = p.textMuted,
                      maxLines = 2,
                    )
                  }
                }
              }
            }
          }
        }

        // CPU Difficulty
        if (settings.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU) {
          BalloonSectionCard(title = "CPU ARCHER SKILL", palette = p) {
            val tiers = listOf(CpuDifficulty.ROOKIE, CpuDifficulty.CHALLENGER, CpuDifficulty.ACE)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              tiers.forEach { diff ->
                val sel = settings.cpuDifficulty == diff
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (sel) p.p2Accent.copy(alpha = 0.26f) else p.hudSurface.copy(alpha = 0.55f),
                  border = BorderStroke(1.2.dp, if (sel) p.p2Accent else p.textMuted.copy(alpha = 0.25f)),
                  modifier =
                    Modifier
                      .weight(1f)
                      .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) },
                ) {
                  Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text(
                      diff.displayName.uppercase(),
                      style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
                      color = if (sel) p.p2Accent else p.textPrimary,
                    )
                  }
                }
              }
            }
          }
        }

        // Round Timer & Wind Gusts
        BalloonSectionCard(title = "ROUND SETTINGS", palette = p) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BalloonRoundDuration.entries.forEach { dur ->
              val sel = settings.roundDuration == dur
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (sel) p.goldAccent.copy(alpha = 0.24f) else p.hudSurface.copy(alpha = 0.55f),
                border = BorderStroke(1.2.dp, if (sel) p.goldAccent else p.textMuted.copy(alpha = 0.25f)),
                modifier =
                  Modifier
                    .weight(1f)
                    .clickable { onUpdateSettings(settings.copy(roundDuration = dur)) },
              ) {
                Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                  Text(
                    dur.label,
                    style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Black),
                    color = if (sel) p.goldAccent else p.textPrimary,
                  )
                }
              }
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text("Breezy Wind Drift", style = MaterialTheme.typography.labelLarge, color = p.textPrimary)
              Text("Gentle gusts curve rising balloons & arrows", style = MaterialTheme.typography.bodySmall, color = p.textMuted)
            }
            Switch(
              checked = settings.windEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(windEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = p.goldAccent),
            )
          }
        }

        // Arena Palette
        BalloonSectionCard(title = "RANGE THEME", palette = p) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BalloonPaletteId.entries.forEach { pal ->
              val sel = settings.paletteId == pal
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (sel) pal.goldAccent.copy(alpha = 0.22f) else p.hudSurface.copy(alpha = 0.5f))
                    .border(if (sel) 1.8.dp else 1.dp, if (sel) pal.goldAccent else p.textMuted.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                    .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(26.dp)
                      .clip(CircleShape)
                      .background(Brush.verticalGradient(listOf(pal.skyTop, pal.skyBottom)))
                      .border(1.5.dp, pal.goldAccent, CircleShape),
                )
                Text(
                  pal.displayName.substringBefore(" "),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                  color = p.textPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }

        Spacer(Modifier.height(10.dp))
      }
    }
  }

  if (showLeaderboard) {
    GameLeaderboardDialog(
      game = ArcadeGame.BALLOON_ARCHERY,
      career =
        GameCareerSummary(
          matches = stats.totalMatches,
          p1Wins = stats.p1Wins,
          p2Wins = stats.p2Wins,
          cpuWins = stats.cpuWins,
          highlightLabel = "HIGH SCORE",
          highlightValue = "${stats.highScore} PTS",
        ),
      onDismiss = { showLeaderboard = false },
    )
  }
}

@Composable
private fun BalloonSectionCard(
  title: String,
  palette: BalloonPaletteId,
  content: @Composable () -> Unit,
) {
  AppStoreGlassCard(
    surfaceTop = palette.skyTop,
    surfaceBottom = palette.hudSurface,
    accentBorder = palette.p1Accent,
    cornerRadius = 20.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
      Text(
        title,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp),
        color = palette.goldAccent,
      )
      content()
    }
  }
}

@Composable
private fun BalloonStatPill(label: String, value: String, valueColor: Color, labelColor: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MonoTabularStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = valueColor)
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = labelColor)
  }
}
