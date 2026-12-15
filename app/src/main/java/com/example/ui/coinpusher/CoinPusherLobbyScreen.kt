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
import com.example.model.CoinPusherCardGoal
import com.example.model.CoinPusherDuration
import com.example.model.CoinPusherPaletteId
import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherStats
import com.example.model.CoinPusherVariant
import com.example.model.GameMode
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.components.CpuDifficultySlider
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
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.cabinetTop, pal.cabinetBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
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
        IconButton(
          onClick = onBackToPicker,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.10f))
              .testTag("pusher_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to games", tint = Color.White)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "COIN PUSHER 3D",
            color = pal.ledAccent,
            fontWeight = FontWeight.Black,
            fontSize = 23.sp,
            letterSpacing = 1.8.sp,
          )
          Text(
            text = "TOWERS · CARD SETS · BONUS COINS",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.8.sp,
          )
        }

        IconButton(
          onClick = onOpenHowToPlay,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.10f))
              .testTag("pusher_help_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to play", tint = Color.White)
        }
      }

      Spacer(Modifier.height(14.dp))

      // Stats Bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, pal.ledAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        PusherStatPill("HIGH", "${stats.highScore}", pal.coinGold)
        PusherStatPill("TOWERS", "${stats.towersToppled}", pal.p1Color)
        PusherStatPill("SETS", "${stats.cardSetsCompleted}", pal.ledAccent)
        PusherStatPill("WINS", "${stats.p1Wins}-${stats.p2Wins}/${stats.cpuWins}", pal.p2Color)
      }

      Spacer(Modifier.height(14.dp))

      // Launch Buttons
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
          modifier = Modifier.weight(1f).height(56.dp).testTag("pusher_launch_2p_button"),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = pal.coinGold, contentColor = Color.Black),
        ) {
          Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("2P DUEL", fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
        Button(
          onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
          modifier = Modifier.weight(1f).height(56.dp).testTag("pusher_launch_1p_button"),
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
        ) {
          Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("1P VS CPU", fontWeight = FontWeight.Black, fontSize = 15.sp)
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
