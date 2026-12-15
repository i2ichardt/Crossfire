package com.example.ui.combat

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.combat.CombatGeometry
import com.example.combat.CombatSnapshot
import com.example.model.CombatSettings
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun CombatArenaScreen(
  settings: CombatSettings,
  screenState: MatchScreen,
  countdownText: String,
  snapshot: CombatSnapshot,
  onP1StickChange: (Float, Float, Float) -> Unit,
  onP1FireDown: () -> Unit,
  onP1FireUp: () -> Unit,
  onP2StickChange: (Float, Float, Float) -> Unit,
  onP2FireDown: () -> Unit,
  onP2FireUp: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.hudBg)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // TOP DECK: 180-deg rotated P2 tank deck OR CPU bar
      if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
        TankControlDeck(
          playerLabel = "PLAYER 2",
          score = snapshot.metrics.p2Score,
          targetScore = settings.targetScore,
          activeShells = snapshot.shells.count { !it.ownerIsP1 },
          tankColor = palette.p2TankColor,
          palette = palette,
          isPlayerOne = false,
          ricochetEnabled = settings.ricochetEnabled,
          invisibleMode = settings.invisibleMode,
          onStickChange = onP2StickChange,
          onFireDown = onP2FireDown,
          onFireUp = onP2FireUp,
          modifier = Modifier.graphicsLayer { rotationZ = 180f },
        )
      } else {
        CombatCpuBar(
          difficulty = settings.cpuDifficulty,
          cpuStatus = snapshot.cpuStatusLabel,
          score = snapshot.metrics.p2Score,
          targetScore = settings.targetScore,
          palette = palette,
        )
      }

      Spacer(Modifier.height(4.dp))

      // CENTER COMBAT MAZE ARENA
      BoxWithConstraints(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val ratio = CombatGeometry.WIDTH / CombatGeometry.HEIGHT
        CombatCanvas(
          snapshot = snapshot,
          palette = palette,
          invisibleMode = settings.invisibleMode,
          modifier = Modifier.aspectRatio(ratio, matchHeightConstraintsFirst = true),
        )

        RetroArtToggleChip(
          accent = palette.wallColor,
          modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp),
        )

        // Centered Side Pause Button
        Box(
          modifier =
            Modifier
              .align(Alignment.CenterEnd)
              .testTag("combat_pause_button")
              .minimumInteractiveComponentSize()
              .size(48.dp)
              .clip(CircleShape)
              .background(palette.hudBg.copy(alpha = 0.90f))
              .border(1.5.dp, palette.wallColor, CircleShape)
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

        // Tank Hit / Destroyed Flash Banner
        Box(modifier = Modifier.align(Alignment.Center)) {
          androidx.compose.animation.AnimatedVisibility(
            visible = snapshot.roundFlashSec > 0.02f && snapshot.lastScorerIsP1 != null,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            val byP1 = snapshot.lastScorerIsP1 == true
            val accent = if (byP1) palette.p1TankColor else palette.p2TankColor
            val title =
              if (byP1) "TANK HIT · P1 +1"
              else if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) "TANK HIT · P2 +1"
              else "TANK HIT · CPU +1"
            Box(
              modifier =
                Modifier
                  .graphicsLayer {
                    if (!byP1 && settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
                      rotationZ = 180f
                    }
                  }
                  .background(palette.hudBg.copy(alpha = 0.92f), RoundedCornerShape(14.dp))
                  .border(2.dp, accent, RoundedCornerShape(14.dp))
                  .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
              Text(
                text = title,
                style = ScoreboardDisplayStyle.copy(fontSize = 22.sp),
                color = accent,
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
                  .background(palette.hudBg.copy(alpha = 0.90f), RoundedCornerShape(18.dp))
                  .border(2.dp, palette.wallColor, RoundedCornerShape(18.dp))
                  .padding(horizontal = 32.dp, vertical = 16.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = countdownText,
                style = ScoreboardDisplayStyle.copy(fontSize = 42.sp),
                color = if (countdownText == "FIRE!") palette.p1TankColor else Color.White,
              )
            }
          }
        }
      }

      Spacer(Modifier.height(4.dp))

      // BOTTOM DECK: P1 Tank Controls
      TankControlDeck(
        playerLabel = "PLAYER 1",
        score = snapshot.metrics.p1Score,
        targetScore = settings.targetScore,
        activeShells = snapshot.shells.count { it.ownerIsP1 },
        tankColor = palette.p1TankColor,
        palette = palette,
        isPlayerOne = true,
        ricochetEnabled = settings.ricochetEnabled,
        invisibleMode = settings.invisibleMode,
        onStickChange = onP1StickChange,
        onFireDown = onP1FireDown,
        onFireUp = onP1FireUp,
      )
    }
  }
}
