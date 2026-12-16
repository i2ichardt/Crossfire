package com.example.ui.whack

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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.WhackCoopGoal
import com.example.model.WhackMoleSettings
import com.example.model.WhackMoleStats
import com.example.model.WhackPaletteId
import com.example.model.WhackSpeedTier
import com.example.model.WhackTimerOption
import com.example.model.WhackVariant
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreHeroCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun WhackMoleLobbyScreen(
  settings: WhackMoleSettings,
  stats: WhackMoleStats,
  onUpdateSettings: (WhackMoleSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId
  val isCoop = settings.variant == WhackVariant.COOP_TEAM

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_arena_sports_1797419596771,
      topTint = pal.bgTop,
      bottomTint = pal.bgBot,
      accentGlow = pal.accentGold,
      secondaryGlow = pal.p1Color,
      imageAlpha = 0.56f,
    )

    Column(
      modifier =
        Modifier
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AppStoreGlassIconButton(
          onClick = onBackToPicker,
          surfaceColor = pal.bgTop,
          borderColor = pal.accentGold,
          modifier = Modifier.testTag("whack_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to games", tint = Color.White)
        }

        Text(
          text = "CARNIVAL ARENA",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp),
          color = pal.accentGold,
        )

        AppStoreGlassIconButton(
          onClick = onOpenHowToPlay,
          surfaceColor = pal.bgTop,
          borderColor = pal.accentGold,
          modifier = Modifier.testTag("whack_help_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to play", tint = Color.White)
        }
      }

      Spacer(Modifier.height(12.dp))

      AppStoreHeroCard(
        backdropRes = R.drawable.img_studio_arena_sports_1797419596771,
        editionLabel = "CARNIVAL STUDIO 3D",
        title = "WHACK RIVALS",
        subtitle = "COMPETITIVE DUEL & CO-OP MOLE BLITZ",
        accentColor = pal.accentGold,
        bottomScrimColor = pal.bgBot,
        height = 148.dp,
      )

      Spacer(Modifier.height(14.dp))

      // Stats Row
      AppStoreGlassCard(
        surfaceTop = pal.bgTop,
        surfaceBottom = pal.bgBot,
        accentBorder = pal.accentGold,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          WhackStatPill("HIGH", "${stats.highScore}", pal.accentGold)
          WhackStatPill("CO-OP WINS", "${stats.coopClears}", pal.p1Color)
          WhackStatPill("WHACKS", "${stats.totalWhacks}", pal.p2Color)
          WhackStatPill("P1/P2/CPU", "${stats.p1Wins}/${stats.p2Wins}/${stats.cpuWins}", Color.White)
        }
      }

      Spacer(Modifier.height(14.dp))

      // Launch Buttons
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AppStoreGlossyButton(
          onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
          accentColor = pal.accentGold,
          height = 56.dp,
          modifier = Modifier.weight(1f).testTag("whack_launch_2p_button"),
        ) {
          Icon(Icons.Default.Groups, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text(if (isCoop) "2P CO-OP" else "2P DUEL", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
        AppStoreGlossyButton(
          onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
          accentColor = pal.p1Color,
          height = 56.dp,
          modifier = Modifier.weight(1f).testTag("whack_launch_1p_button"),
        ) {
          Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text(if (isCoop) "1P + CPU" else "1P VS CPU", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
      }

      Spacer(Modifier.height(16.dp))

      // Competitive vs Co-Op Mode Selector
      OptionSectionCard(title = "GAME MODE", borderColor = pal.accentGold) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WhackVariant.entries.forEach { v ->
              val sel = settings.variant == v
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) pal.accentGold else Color.White.copy(alpha = 0.08f))
                    .clickable { onUpdateSettings(settings.copy(variant = v)) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(v.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
              }
            }
          }
          Text(settings.variant.subtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
        }
      }

      Spacer(Modifier.height(12.dp))

      // Timer, Speed & Co-Op Goal
      OptionSectionCard(title = "CLOCK, PACE & CO-OP TARGET", borderColor = pal.p1Color) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WhackTimerOption.entries.forEach { t ->
              val sel = settings.timerOption == t
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) pal.p1Color else Color.White.copy(alpha = 0.08f))
                    .clickable { onUpdateSettings(settings.copy(timerOption = t)) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(t.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WhackSpeedTier.entries.forEach { sp ->
              val sel = settings.speedTier == sp
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) pal.p2Color else Color.White.copy(alpha = 0.08f))
                    .clickable { onUpdateSettings(settings.copy(speedTier = sp)) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(sp.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }
          if (isCoop) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              WhackCoopGoal.entries.forEach { g ->
                val sel = settings.coopGoal == g
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (sel) pal.accentGold else Color.White.copy(alpha = 0.08f))
                      .clickable { onUpdateSettings(settings.copy(coopGoal = g)) }
                      .padding(vertical = 9.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(g.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
              }
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      OptionSectionCard(title = if (isCoop) "CPU PARTNER SKILL (1P)" else "CPU RIVAL SKILL (1P)", borderColor = pal.p2Color) {
        CpuDifficultySlider(
          difficulty = settings.cpuDifficulty,
          onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
          accentColor = pal.p2Color,
        )
      }

      Spacer(Modifier.height(12.dp))

      OptionSectionCard(title = "LAWN THEME", borderColor = pal.accentGold) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          WhackPaletteId.entries.forEach { p ->
            val sel = settings.paletteId == p
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Brush.verticalGradient(listOf(p.turfTop, p.turfBot)))
                  .border(if (sel) 2.2.dp else 1.dp, if (sel) p.accentGold else Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                  .clickable { onUpdateSettings(settings.copy(paletteId = p)) }
                  .padding(vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(p.displayName, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = Color.White.copy(alpha = 0.25f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Sound SFX", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.width(8.dp))
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = pal.accentGold),
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Haptics", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(Modifier.width(8.dp))
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = pal.p1Color),
            )
          }
        }
      }

      Spacer(Modifier.height(20.dp))
    }
  }
}

@Composable
private fun WhackStatPill(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text(value, style = MonoTabularStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = color)
  }
}
