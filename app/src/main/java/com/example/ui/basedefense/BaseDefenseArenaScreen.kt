package com.example.ui.basedefense

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.basedefense.BaseDefenseGeometry
import com.example.basedefense.BaseDefenseSnapshot
import com.example.model.BaseDefensePaletteId
import com.example.model.BaseDefenseSettings
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun BaseDefenseArenaScreen(
  settings: BaseDefenseSettings,
  screenState: MatchScreen,
  countdownText: String,
  snapshot: BaseDefenseSnapshot,
  onArenaTap: (Float, Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val m = snapshot.metrics
  val timeText = "%.1fs".format(m.elapsedSec)

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // TOP BASE HUD (Rotated 180 deg for P2 in 2P Local mode, upright for CPU in 1P mode)
      BaseHudStrip(
        label = if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) "P2 BASE" else "CPU (${settings.cpuDifficulty.displayName.uppercase()})",
        hp = m.p2Hp,
        maxHp = m.maxHp,
        kills = m.p2Kills,
        wave = m.waveLevel,
        timeText = timeText,
        accent = palette.p2BaseColor,
        palette = palette,
        modifier =
          if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
            Modifier.graphicsLayer { rotationZ = 180f }
          } else {
            Modifier
          },
      )

      Spacer(Modifier.height(4.dp))

      // CENTER BASE SIEGE ARENA
      BoxWithConstraints(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val ratio = BaseDefenseGeometry.WIDTH / BaseDefenseGeometry.HEIGHT
        BaseDefenseCanvas(
          palette = palette,
          snapshot = snapshot,
          onArenaTap = onArenaTap,
          modifier = Modifier.aspectRatio(ratio, matchHeightConstraintsFirst = true),
        )

        RetroArtToggleChip(
          accent = palette.riftColor,
          modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
        )

        // Side Pause Button
        Box(
          modifier =
            Modifier
              .align(Alignment.CenterEnd)
              .testTag("base_defense_pause_button")
              .minimumInteractiveComponentSize()
              .size(48.dp)
              .clip(CircleShape)
              .background(palette.bgColor.copy(alpha = 0.90f))
              .border(1.5.dp, palette.riftColor, CircleShape)
              .clickable(onClick = onPauseClick),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Pause,
            contentDescription = stringResource(R.string.cd_pause_match),
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }

        // Wave Surge Banner
        Box(modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) {
          androidx.compose.animation.AnimatedVisibility(
            visible = snapshot.waveBannerText != null && snapshot.waveBannerTimerSec > 0.05f,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            Box(
              modifier =
                Modifier
                  .background(palette.bgColor.copy(alpha = 0.90f), RoundedCornerShape(10.dp))
                  .border(1.5.dp, palette.riftColor, RoundedCornerShape(10.dp))
                  .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
              Text(
                text = snapshot.waveBannerText ?: "",
                style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
                color = palette.riftColor,
              )
            }
          }
        }

        // Countdown Overlay
        Box(modifier = Modifier.align(Alignment.Center)) {
          androidx.compose.animation.AnimatedVisibility(
            visible = screenState == MatchScreen.COUNTDOWN,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            Box(
              modifier =
                Modifier
                  .background(palette.bgColor.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
                  .border(2.dp, palette.riftColor, RoundedCornerShape(18.dp))
                  .padding(horizontal = 28.dp, vertical = 16.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = countdownText,
                style = ScoreboardDisplayStyle.copy(fontSize = 36.sp),
                color = if (countdownText == "DEFEND!") palette.p1BaseColor else Color.White,
              )
            }
          }
        }
      }

      Spacer(Modifier.height(4.dp))

      // BOTTOM BASE HUD (Player 1)
      BaseHudStrip(
        label = "P1 BASE · TAP ENEMIES",
        hp = m.p1Hp,
        maxHp = m.maxHp,
        kills = m.p1Kills,
        wave = m.waveLevel,
        timeText = timeText,
        accent = palette.p1BaseColor,
        palette = palette,
      )
    }
  }
}

@Composable
private fun BaseHudStrip(
  label: String,
  hp: Int,
  maxHp: Int,
  kills: Int,
  wave: Int,
  timeText: String,
  accent: Color,
  palette: BaseDefensePaletteId,
  modifier: Modifier = Modifier,
) {
  val hpFraction = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
  val hpColor =
    when {
      hpFraction > 0.5f -> accent
      hpFraction > 0.25f -> Color(0xFFF59E0B)
      else -> Color(0xFFEF4444)
    }

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.56f))
        .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          color = accent,
        )
        Text(
          text = "HP $hp/$maxHp · KILLS $kills",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
        )
      }
      Spacer(Modifier.height(4.dp))
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White.copy(alpha = 0.14f))
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth(hpFraction)
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(hpColor)
        )
      }
    }

    Column(horizontalAlignment = Alignment.End) {
      Text(
        text = "W$wave",
        style = MonoTabularStyle.copy(fontSize = 10.sp),
        color = palette.riftColor,
      )
      Text(
        text = timeText,
        style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
        color = Color.White,
      )
    }
  }
}
