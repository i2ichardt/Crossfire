package com.example.ui.asteroids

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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AsteroidsPaletteId
import com.example.model.AsteroidsSettings
import com.example.model.AsteroidsStats
import com.example.model.AsteroidsTargetScore
import com.example.model.AsteroidsVariant
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreHeroCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun AsteroidsLobbyScreen(
  settings: AsteroidsSettings,
  stats: AsteroidsStats,
  onUpdateSettings: (AsteroidsSettings) -> Unit,
  onStartMatch: () -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val p = settings.paletteId

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_arcade_neon_1797419594813,
      topTint = p.spaceTop,
      bottomTint = p.spaceBottom,
      accentGlow = p.p1Color,
      secondaryGlow = p.p2Color,
      imageAlpha = 0.56f,
    )

    Column(
      modifier =
        Modifier
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .widthIn(max = 620.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        AppStoreGlassIconButton(
          onClick = onBackToPicker,
          surfaceColor = p.hudSurface,
          borderColor = p.p1Color,
          modifier = Modifier.testTag("asteroids_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = p.textPrimary)
        }
        Text(
          "DEEP SPACE EDITION",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp),
          color = p.p1Color,
        )
        AppStoreGlassIconButton(
          onClick = onOpenHowToPlay,
          surfaceColor = p.hudSurface,
          borderColor = p.accentGold,
          modifier = Modifier.testTag("asteroids_help_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = p.accentGold)
        }
      }

      AppStoreHeroCard(
        backdropRes = R.drawable.img_studio_arcade_neon_1797419594813,
        editionLabel = "ARCADE STUDIO 3D",
        title = "ASTEROID RUSH",
        subtitle = "SHARED-SPACE CO-OP & SCORE RACE DUEL",
        accentColor = p.p1Color,
        bottomScrimColor = p.spaceBottom,
        height = 152.dp,
      )

      // Game Mode Variant (Co-Op High Score vs Competitive Score Race)
      AsteroidsSectionCard("GAME MODE", p) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          AsteroidsVariant.entries.forEach { variant ->
            val selected = settings.variant == variant
            val accent = if (variant == AsteroidsVariant.COOP_SURVIVAL) p.p1Color else p.p2Color
            val icon = if (variant == AsteroidsVariant.COOP_SURVIVAL) Icons.Default.Favorite else Icons.Default.EmojiEvents
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (selected) accent.copy(alpha = 0.22f) else p.spaceTop.copy(alpha = 0.65f),
              border = BorderStroke(1.5.dp, if (selected) accent else p.textMuted.copy(alpha = 0.28f)),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onUpdateSettings(settings.copy(variant = variant)) }
                  .testTag("asteroids_variant_${variant.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier = Modifier.size(38.dp).clip(CircleShape).background(if (selected) accent else p.hudSurface),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(icon, contentDescription = null, tint = if (selected) Color.Black else p.textPrimary, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    variant.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = if (selected) accent else p.textPrimary,
                  )
                  Text(variant.subtitle, style = MaterialTheme.typography.bodySmall, color = p.textMuted)
                }
              }
            }
          }
        }
      }

      // Players (2P Shared Screen vs 1P + CPU)
      AsteroidsSectionCard("PILOTS", p) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(
            GameMode.TWO_PLAYER_LOCAL to "2P Same Screen",
            GameMode.ONE_PLAYER_CPU to if (settings.variant == AsteroidsVariant.COOP_SURVIVAL) "1P + CPU Wingman" else "1P vs CPU Rival",
          ).forEach { (mode, label) ->
            val selected = settings.gameMode == mode
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) p.accentGold.copy(alpha = 0.22f) else p.spaceTop.copy(alpha = 0.6f),
              border = BorderStroke(1.5.dp, if (selected) p.accentGold else p.textMuted.copy(alpha = 0.25f)),
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onUpdateSettings(settings.copy(gameMode = mode)) }
                  .testTag("asteroids_mode_${mode.name.lowercase()}"),
            ) {
              Box(modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp), contentAlignment = Alignment.Center) {
                Text(
                  label,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                  color = if (selected) p.accentGold else p.textPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }

        if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(CpuDifficulty.ROOKIE, CpuDifficulty.CHALLENGER, CpuDifficulty.ACE).forEach { diff ->
              val selected = settings.cpuDifficulty == diff
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) p.p2Color.copy(alpha = 0.25f) else p.spaceTop.copy(alpha = 0.55f))
                    .border(1.dp, if (selected) p.p2Color else p.textMuted.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  diff.displayName.uppercase(),
                  style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                  color = if (selected) p.p2Color else p.textPrimary,
                )
              }
            }
          }
        }
      }

      // Variant-specific Rules
      AsteroidsSectionCard(
        if (settings.variant == AsteroidsVariant.COOP_SURVIVAL) "CO-OP RULES" else "COMPETITIVE RACE RULES",
        p,
      ) {
        if (settings.variant == AsteroidsVariant.COOP_SURVIVAL) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text("Shared Lives Pool", style = MaterialTheme.typography.labelLarge, color = p.textPrimary)
              Text("+1 extra shared life every 5,000 pts", style = MaterialTheme.typography.bodySmall, color = p.textMuted)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(3, 5, 7).forEach { lives ->
                val selected = settings.sharedLives == lives
                Box(
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (selected) p.p1Color else p.spaceTop)
                      .border(1.dp, if (selected) p.p1Color else p.textMuted.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                      .clickable { onUpdateSettings(settings.copy(sharedLives = lives)) }
                      .padding(horizontal = 14.dp, vertical = 8.dp)
                      .testTag("asteroids_lives_$lives"),
                ) {
                  Text("$lives", style = MonoTabularStyle.copy(fontWeight = FontWeight.Black), color = if (selected) Color.Black else p.textPrimary)
                }
              }
            }
          }
        } else {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Target Score", style = MaterialTheme.typography.labelLarge, color = p.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              AsteroidsTargetScore.entries.forEach { goal ->
                val selected = settings.targetScore == goal
                Box(
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (selected) p.accentGold else p.spaceTop)
                      .border(1.dp, if (selected) p.accentGold else p.textMuted.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                      .clickable { onUpdateSettings(settings.copy(targetScore = goal)) }
                      .padding(horizontal = 10.dp, vertical = 8.dp)
                      .testTag("asteroids_goal_${goal.points}"),
                ) {
                  Text(goal.label, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = if (selected) Color.Black else p.textPrimary)
                }
              }
            }
          }
          Spacer(Modifier.height(4.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Death Score Penalty", style = MaterialTheme.typography.labelLarge, color = p.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf(150, 250, 400).forEach { pen ->
                val selected = settings.deathPenalty == pen
                Box(
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (selected) Color(0xFFEF4444) else p.spaceTop)
                      .border(1.dp, if (selected) Color(0xFFEF4444) else p.textMuted.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                      .clickable { onUpdateSettings(settings.copy(deathPenalty = pen)) }
                      .padding(horizontal = 10.dp, vertical = 8.dp)
                      .testTag("asteroids_penalty_$pen"),
                ) {
                  Text("-$pen", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = Color.White)
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Sound Effects", color = p.textPrimary)
          Switch(
            checked = settings.soundEnabled,
            onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = p.p1Color),
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Haptics", color = p.textPrimary)
          Switch(
            checked = settings.hapticsEnabled,
            onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = p.p2Color),
          )
        }
      }

      // Space Palette
      AsteroidsSectionCard("SECTOR PALETTE", p) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          AsteroidsPaletteId.entries.forEach { pal ->
            val selected = settings.paletteId == pal
            Column(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(pal.hudSurface)
                  .border(if (selected) 2.dp else 1.dp, if (selected) pal.p1Color else pal.textMuted.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                  .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                  .padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(pal.p1Color))
                Box(Modifier.size(12.dp).clip(CircleShape).background(pal.p2Color))
                Box(Modifier.size(12.dp).clip(CircleShape).background(pal.accentGold))
              }
              Spacer(Modifier.height(4.dp))
              Text(
                pal.displayName.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = pal.textPrimary,
                maxLines = 1,
              )
            }
          }
        }
      }

      // Stats Strip
      AppStoreGlassCard(
        surfaceTop = p.hudSurface,
        surfaceBottom = p.spaceBottom,
        accentBorder = p.p1Color,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          AsteroidStatPill("CO-OP BEST", "${stats.coopHighScore}", p.accentGold, p.textMuted)
          AsteroidStatPill("BEST WAVE", "${stats.bestWave}", p.p1Color, p.textMuted)
          AsteroidStatPill("P1 / P2", "${stats.p1Wins}/${stats.p2Wins}", p.p2Color, p.textMuted)
          AsteroidStatPill("ROCKS", "${stats.rocksDestroyed}", p.textPrimary, p.textMuted)
        }
      }

      // Launch CTA
      AppStoreGlossyButton(
        onClick = onStartMatch,
        accentColor = p.p1Color,
        height = 58.dp,
        modifier = Modifier.fillMaxWidth().testTag("asteroids_start_button"),
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
        Spacer(Modifier.width(8.dp))
        Text(
          "LAUNCH SHIPS!",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
          color = Color.Black,
        )
      }
      Spacer(Modifier.height(8.dp))
    }
  }
}

@Composable
private fun AsteroidsSectionCard(
  title: String,
  palette: AsteroidsPaletteId,
  content: @Composable () -> Unit,
) {
  AppStoreGlassCard(
    surfaceTop = palette.hudSurface,
    surfaceBottom = palette.spaceBottom,
    accentBorder = palette.p1Color,
    cornerRadius = 20.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        title,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
        color = palette.accentGold,
      )
      content()
    }
  }
}

@Composable
private fun AsteroidStatPill(label: String, value: String, valueColor: Color, labelColor: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MonoTabularStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = valueColor)
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp), color = labelColor)
  }
}
