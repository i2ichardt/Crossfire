package com.example.ui.arena

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.engine.ArenaGeometry
import com.example.engine.ArenaSnapshot
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.MatchSettings
import com.example.model.PlayfieldId
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun GameArenaScreen(
  settings: MatchSettings,
  screenState: MatchScreen,
  countdownText: String,
  snapshot: ArenaSnapshot,
  textures: Map<PlayfieldId, ImageBitmap>,
  onP1AimChange: (Float) -> Unit,
  onP1FireDown: () -> Unit,
  onP1FireUp: () -> Unit,
  onP2AimChange: (Float) -> Unit,
  onP2FireDown: () -> Unit,
  onP2FireUp: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = LocalArenaPalette.current

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.background)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // TOP DECK: 180-deg rotated P2 deck (2P Local) OR CPU Telemetry Bar (1P vs CPU)
      if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
        PlayerControlDeck(
          playerLabel = "PLAYER 2",
          score = snapshot.metrics.p2Score,
          targetGoalLimit = settings.targetGoalLimit,
          turret = snapshot.p2Turret,
          accent = palette.p2Accent,
          glow = palette.p2Glow,
          palette = palette,
          isPlayerOne = false,
          onAimAngleChange = onP2AimChange,
          onFireDown = onP2FireDown,
          onFireUp = onP2FireUp,
          modifier = Modifier.graphicsLayer { rotationZ = 180f },
        )
      } else {
        CpuTelemetryBar(
          difficulty = settings.cpuDifficulty,
          cpuStatusLabel = snapshot.cpuStatusLabel,
          score = snapshot.metrics.p2Score,
          targetGoalLimit = settings.targetGoalLimit,
          turret = snapshot.p2Turret,
          palette = palette,
        )
      }

      Spacer(Modifier.height(4.dp))

      // CENTER ARENA CANVAS (1.0 : 1.48 aspect ratio) + Side Pause Button + Overlays
      BoxWithConstraints(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val ratio = ArenaGeometry.WIDTH / ArenaGeometry.HEIGHT
        ArenaCanvas(
          snapshot = snapshot,
          goalGuardWidth = settings.goalGuardWidth,
          courtTexture = textures[settings.playfield],
          palette = palette,
          modifier = Modifier.aspectRatio(ratio, matchHeightConstraintsFirst = true),
        )

        // Centered side Pause button
        Box(
          modifier =
            Modifier
              .align(Alignment.CenterEnd)
              .testTag("pause_button")
              .minimumInteractiveComponentSize()
              .size(48.dp)
              .clip(CircleShape)
              .background(palette.surfaceElevated.copy(alpha = 0.90f))
              .border(1.5.dp, palette.surfaceBorder, CircleShape)
              .clickable(onClick = onPauseClick),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Pause,
            contentDescription = stringResource(R.string.cd_pause_match),
            tint = palette.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }

        // Goal Celebration Banner
        Box(modifier = Modifier.align(Alignment.Center)) {
          androidx.compose.animation.AnimatedVisibility(
            visible = snapshot.goalCelebration.active,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
          val goalByP1 = snapshot.goalCelebration.scoredByP1
          val goalAccent = if (goalByP1) palette.p1Accent else palette.p2Accent
          val scorerTitle =
            if (goalByP1) "PLAYER 1 GOAL!"
            else if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) "PLAYER 2 GOAL!"
            else "CPU GOAL!"
          Box(
            modifier =
              Modifier
                .graphicsLayer {
                  if (!goalByP1 && settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
                    rotationZ = 180f
                  }
                }
                .background(palette.background.copy(alpha = 0.92f), RoundedCornerShape(16.dp))
                .border(2.dp, goalAccent, RoundedCornerShape(16.dp))
                .padding(horizontal = 24.dp, vertical = 12.dp),
          ) {
            Text(
              text = scorerTitle,
              style = ScoreboardDisplayStyle.copy(fontSize = 26.sp),
              color = goalAccent,
            )
          }
        }

        }

        // Pre-match Countdown (3 - 2 - 1 - FIRE!)
        Box(modifier = Modifier.align(Alignment.Center)) {
          androidx.compose.animation.AnimatedVisibility(
            visible = screenState == MatchScreen.COUNTDOWN,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            Box(
              modifier =
                Modifier
                  .background(palette.background.copy(alpha = 0.88f), RoundedCornerShape(20.dp))
                  .border(2.dp, palette.p1Accent, RoundedCornerShape(20.dp))
                  .padding(horizontal = 32.dp, vertical = 16.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = countdownText,
                style = ScoreboardDisplayStyle.copy(fontSize = 44.sp),
                color = if (countdownText == "FIRE!") palette.starPuckFill else palette.textPrimary,
              )
            }
          }
        }
      }

      Spacer(Modifier.height(4.dp))

      // BOTTOM DECK: Player 1 Controls
      PlayerControlDeck(
        playerLabel = "PLAYER 1",
        score = snapshot.metrics.p1Score,
        targetGoalLimit = settings.targetGoalLimit,
        turret = snapshot.p1Turret,
        accent = palette.p1Accent,
        glow = palette.p1Glow,
        palette = palette,
        isPlayerOne = true,
        onAimAngleChange = onP1AimChange,
        onFireDown = onP1FireDown,
        onFireUp = onP1FireUp,
      )
    }
  }
}
