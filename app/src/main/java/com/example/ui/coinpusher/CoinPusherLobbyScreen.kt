package com.example.ui.coinpusher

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
import com.example.model.CoinPusherCardGoal
import com.example.model.CoinPusherDuration
import com.example.model.CoinPusherPaletteId
import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherStats
import com.example.model.CoinPusherVariant
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreHeroCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun CoinPusherLobbyScreen(
  settings: CoinPusherSettings,
  stats: CoinPusherStats,
  onUpdateSettings: (CoinPusherSettings) -> Unit,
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
      drawableRes = R.drawable.img_studio_arcade_neon_1797419594813,
      topTint = pal.cabinetTop,
      bottomTint = pal.cabinetBot,
      accentGlow = pal.coinGold,
      secondaryGlow = pal.ledAccent,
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
          surfaceColor = pal.cabinetTop,
          borderColor = pal.ledAccent,
          modifier = Modifier.testTag("pusher_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to games", tint = Color.White)
        }

        Text(
          text = "ARCADE CABINET 3D",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp),
          color = pal.ledAccent,
        )

        AppStoreGlassIconButton(
          onClick = onOpenHowToPlay,
          surfaceColor = pal.cabinetTop,
          borderColor = pal.ledAccent,
          modifier = Modifier.testTag("pusher_help_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to play", tint = Color.White)
        }
      }

      Spacer(Modifier.height(12.dp))

      AppStoreHeroCard(
        backdropRes = R.drawable.img_studio_arcade_neon_1797419594813,
        editionLabel = "ARCADE STUDIO 3D",
        title = "COIN PUSHER 3D",
        subtitle = "TOWERS · CARD SETS · BONUS COINS",
        accentColor = pal.coinGold,
        bottomScrimColor = pal.cabinetBot,
        height = 148.dp,
      )

      Spacer(Modifier.height(14.dp))

      // Stats Bar
      AppStoreGlassCard(
        surfaceTop = pal.cabinetTop,
        surfaceBottom = pal.cabinetBot,
        accentBorder = pal.ledAccent,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          PusherStatPill("HIGH", "${stats.highScore}", pal.coinGold)
          PusherStatPill("TOWERS", "${stats.towersToppled}", pal.p1Color)
          PusherStatPill("SETS", "${stats.cardSetsCompleted}", pal.ledAccent)
          PusherStatPill("WINS", "${stats.p1Wins}-${stats.p2Wins}/${stats.cpuWins}", pal.p2Color)
        }
      }

      Spacer(Modifier.height(14.dp))

      // Launch Buttons
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AppStoreGlossyButton(
          onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
          accentColor = pal.coinGold,
          height = 56.dp,
          modifier = Modifier.weight(1f).testTag("pusher_launch_2p_button"),
        ) {
          Icon(Icons.Default.Groups, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("2P DUEL", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
        AppStoreGlossyButton(
          onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
          accentColor = pal.p1Color,
          height = 56.dp,
          modifier = Modifier.weight(1f).testTag("pusher_launch_1p_button"),
        ) {
          Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.Black, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("1P VS CPU", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
      }

      Spacer(Modifier.height(16.dp))

      // Game Mode Selector (Score Rush / Card Sets / Tower Topple)
      OptionSectionCard(title = "GAME MODE", borderColor = pal.ledAccent) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoinPusherVariant.entries.forEach { v ->
              val sel = settings.variant == v
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) pal.ledAccent else Color.White.copy(alpha = 0.08f))
                    .clickable { onUpdateSettings(settings.copy(variant = v)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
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
          Text(settings.variant.subtitle, color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp)
        }
      }

      Spacer(Modifier.height(12.dp))

      // Timer & Card Set Goal
      OptionSectionCard(title = "MATCH TIMER & CARD SET SIZE", borderColor = pal.p1Color) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoinPusherDuration.entries.forEach { d ->
              val sel = settings.duration == d
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) pal.p1Color else Color.White.copy(alpha = 0.08f))
                    .clickable { onUpdateSettings(settings.copy(duration = d)) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(d.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CoinPusherCardGoal.entries.forEach { g ->
              val sel = settings.cardGoal == g
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (sel) pal.coinGold else Color.White.copy(alpha = 0.08f))
                    .clickable { onUpdateSettings(settings.copy(cardGoal = g)) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(g.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }
            }
          }
        }
      }

      Spacer(Modifier.height(12.dp))

      OptionSectionCard(title = "CPU RIVAL SKILL (1P)", borderColor = pal.p2Color) {
        CpuDifficultySlider(
          difficulty = settings.cpuDifficulty,
          onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
          accentColor = pal.p2Color,
        )
      }

      Spacer(Modifier.height(12.dp))

      OptionSectionCard(title = "CABINET THEME", borderColor = pal.ledAccent) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          CoinPusherPaletteId.entries.forEach { p ->
            val sel = settings.paletteId == p
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Brush.verticalGradient(listOf(p.cabinetTop, p.cabinetBot)))
                  .border(if (sel) 2.2.dp else 1.dp, if (sel) p.ledAccent else Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                  .clickable { onUpdateSettings(settings.copy(paletteId = p)) }
                  .padding(vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(p.displayName, color = p.ledAccent, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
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
private fun PusherStatPill(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    Text(value, style = MonoTabularStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Black), color = color)
  }
}
