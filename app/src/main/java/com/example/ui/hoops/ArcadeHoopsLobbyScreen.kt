package com.example.ui.hoops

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
import com.example.model.ArcadeHoopsSettings
import com.example.model.ArcadeHoopsStats
import com.example.model.GameMode
import com.example.model.HoopsPaletteId
import com.example.model.HoopsSpeedTier
import com.example.model.HoopsTimerOption
import com.example.model.HoopsVariant
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreHeroCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun ArcadeHoopsLobbyScreen(
  settings: ArcadeHoopsSettings,
  stats: ArcadeHoopsStats,
  onUpdateSettings: (ArcadeHoopsSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_arena_sports_1797419596771,
      topTint = pal.bgTop,
      bottomTint = pal.bgBot,
      accentGlow = pal.ledAccent,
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
      // Top navigation row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AppStoreGlassIconButton(
          onClick = onBackToPicker,
          surfaceColor = pal.bgTop,
          borderColor = pal.ledAccent,
          modifier = Modifier.testTag("hoops_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to games", tint = Color.White)
        }

        Text(
          text = "POP-A-SHOT ARENA",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp),
          color = pal.ledAccent,
        )

        AppStoreGlassIconButton(
          onClick = onOpenHowToPlay,
          surfaceColor = pal.bgTop,
          borderColor = pal.ledAccent,
          modifier = Modifier.testTag("hoops_help_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to play", tint = Color.White)
        }
      }

      Spacer(Modifier.height(12.dp))

      AppStoreHeroCard(
        backdropRes = R.drawable.img_studio_arena_sports_1797419596771,
        editionLabel = "STADIUM STUDIO 3D",
        title = "ARCADE HOOPS",
        subtitle = "SWING-ARROW POP-A-SHOT DUEL",
        accentColor = pal.ledAccent,
        bottomScrimColor = pal.bgBot,
        height = 148.dp,
      )

      Spacer(Modifier.height(14.dp))

      // Career Stats Bar
      AppStoreGlassCard(
        surfaceTop = pal.bgTop,
        surfaceBottom = pal.bgBot,
        accentBorder = pal.ledAccent,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          StatPill("HIGH", "${stats.highScore}", pal.moneyGold)
          StatPill("SWISHES", "${stats.totalSwishes}", pal.p1Color)
          StatPill("P1 WINS", "${stats.p1Wins}", pal.p1Color)
          StatPill("P2 / CPU", "${stats.p2Wins} / ${stats.cpuWins}", pal.p2Color)
        }
      }

      Spacer(Modifier.height(14.dp))

      // Launch Buttons (1P vs CPU & 2P Local)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AppStoreGlossyButton(
          onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
          accentColor = pal.ledAccent,
          height = 56.dp,
          modifier = Modifier.weight(1f).testTag("hoops_launch_2p_button"),
        ) {
          Icon(Icons.Default.Groups, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("2P DUEL", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }

        AppStoreGlossyButton(
          onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
          accentColor = pal.p1Color,
          height = 56.dp,
          modifier = Modifier.weight(1f).testTag("hoops_launch_1p_button"),
        ) {
          Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("1P VS CPU", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
      }

      Spacer(Modifier.height(16.dp))

      // Hoop Mode Selector
      OptionSectionCard(title = "ARCADE MACHINE MODE", borderColor = pal.ledAccent) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HoopsVariant.entries.forEach { v ->
              val sel = settings.variant == v
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) pal.ledAccent else Color.White.copy(alpha = 0.08f))
                    .border(1.dp, if (sel) pal.ledAccent else Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                    .clickable { onUpdateSettings(settings.copy(variant = v)) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = v.displayName,
                  color = if (sel) Color.Black else Color.White,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 12.sp,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
          Text(
            text = settings.variant.subtitle,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 12.sp,
          )
        }
      }

      Spacer(Modifier.height(12.dp))

      // Shot Clock & Arrow Speed
      OptionSectionCard(title = "SHOT CLOCK & ARROW SPEED", borderColor = pal.p1Color) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HoopsTimerOption.entries.forEach { t ->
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
                Text(
                  text = t.displayName,
                  color = if (sel) Color.Black else Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                )
              }
            }
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HoopsSpeedTier.entries.forEach { sp ->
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
                Text(
                  text = "${sp.displayName} Arrow",
                  color = if (sel) Color.Black else Color.White,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      // CPU Difficulty
      OptionSectionCard(title = "CPU SHOOTER SKILL (1P)", borderColor = pal.p2Color) {
        CpuDifficultySlider(
          difficulty = settings.cpuDifficulty,
          onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
          accentColor = pal.p2Color,
        )
      }

      Spacer(Modifier.height(12.dp))

      // Arcade Cabinet Theme
      OptionSectionCard(title = "ARCADE COURT THEME", borderColor = pal.ledAccent) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          HoopsPaletteId.entries.forEach { p ->
            val sel = settings.paletteId == p
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBot)))
                  .border(
                    width = if (sel) 2.2.dp else 1.dp,
                    color = if (sel) p.ledAccent else Color.White.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(12.dp),
                  )
                  .clickable { onUpdateSettings(settings.copy(paletteId = p)) }
                  .padding(vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = p.displayName,
                color = p.ledAccent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
              )
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      // Sound & Haptics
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
              colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = pal.ledAccent),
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
private fun StatPill(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text(
      text = value,
      style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
      color = color,
    )
  }
}
