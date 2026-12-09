package com.example.ui.nascar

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
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.NascarSettings
import com.example.nascar.NascarGeometry
import com.example.nascar.NascarSnapshot
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.roundToInt

@Composable
fun NascarArenaScreen(
  settings: NascarSettings,
  screenState: MatchScreen,
  countdownText: String,
  snapshot: NascarSnapshot,
  onP1SteerChange: (Float) -> Unit,
  onP1ThrottleDown: () -> Unit,
  onP1ThrottleUp: () -> Unit,
  onP1BrakeDown: () -> Unit,
  onP1BrakeUp: () -> Unit,
  onP1ToggleFuelMix: () -> Unit,
  onP2SteerChange: (Float) -> Unit,
  onP2ThrottleDown: () -> Unit,
  onP2ThrottleUp: () -> Unit,
  onP2BrakeDown: () -> Unit,
  onP2BrakeUp: () -> Unit,
  onP2ToggleFuelMix: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val p1Car = snapshot.cars.first { it.isP1 }
  val p2Car = snapshot.cars.firstOrNull { it.isP2 }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.stadiumBg)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 8.dp, vertical = 4.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // TOP DECK: 180° rotated P2 racing deck OR Pack Leaderboard bar
      if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL && p2Car != null) {
        NascarControlDeck(
          playerLabel = "P2 #24",
          car = p2Car,
          position = snapshot.metrics.p2Pos,
          totalCars = snapshot.metrics.totalCars,
          totalLaps = settings.totalLaps,
          accentColor = palette.p2CarColor,
          palette = palette,
          isPlayerOne = false,
          onSteerChange = onP2SteerChange,
          onThrottleDown = onP2ThrottleDown,
          onThrottleUp = onP2ThrottleUp,
          onBrakeDown = onP2BrakeDown,
          onBrakeUp = onP2BrakeUp,
          onToggleFuelMix = onP2ToggleFuelMix,
          modifier = Modifier.graphicsLayer { rotationZ = 180f },
        )
      } else {
        NascarLeaderboardBar(
          difficulty = settings.cpuDifficulty,
          metrics = snapshot.metrics,
          totalLaps = settings.totalLaps,
          palette = palette,
        )
      }

      Spacer(Modifier.height(4.dp))

      // CENTER OVAL TRACK ARENA
      BoxWithConstraints(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val ratio = NascarGeometry.WIDTH / NascarGeometry.HEIGHT
        NascarCanvas(
          trackId = settings.trackId,
          palette = palette,
          snapshot = snapshot,
          modifier = Modifier.aspectRatio(ratio, matchHeightConstraintsFirst = true),
        )

        // Centered Side Pause Button
        Box(
          modifier =
            Modifier
              .align(Alignment.CenterEnd)
              .testTag("nascar_pause_button")
              .minimumInteractiveComponentSize()
              .size(48.dp)
              .clip(CircleShape)
              .background(palette.stadiumBg.copy(alpha = 0.92f))
              .border(1.5.dp, palette.wallAccent, CircleShape)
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

        // Live Pit Stop Refueling Callout
        Box(modifier = Modifier.align(Alignment.Center)) {
          androidx.compose.animation.AnimatedVisibility(
            visible = p1Car.isRefueling || (p2Car?.isRefueling == true),
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            val activeCar = if (p1Car.isRefueling) p1Car else p2Car ?: p1Car
            val title = if (activeCar.isP1) "P1 PIT STOP" else "P2 PIT STOP"
            Column(
              modifier =
                Modifier
                  .background(palette.stadiumBg.copy(alpha = 0.92f), RoundedCornerShape(14.dp))
                  .border(2.dp, Color(0xFF22C55E), RoundedCornerShape(14.dp))
                  .padding(horizontal = 18.dp, vertical = 10.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "$title · ${activeCar.fuel.roundToInt()}%",
                style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
                color = Color(0xFF22C55E),
              )
              Text(
                text = "Tap GAS anytime for Splash & Go!",
                style = ScoreboardDisplayStyle.copy(fontSize = 11.sp),
                color = Color.White.copy(alpha = 0.85f),
              )
            }
          }
        }

        // Lap / White Flag Banner
        Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)) {
          androidx.compose.animation.AnimatedVisibility(
            visible = snapshot.lapBannerText != null && snapshot.lapBannerTimerSec > 0.05f,
            enter = scaleIn() + fadeIn(),
            exit = scaleOut() + fadeOut(),
          ) {
            Box(
              modifier =
                Modifier
                  .background(palette.stadiumBg.copy(alpha = 0.90f), RoundedCornerShape(12.dp))
                  .border(1.5.dp, palette.wallAccent, RoundedCornerShape(12.dp))
                  .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
              Text(
                text = snapshot.lapBannerText ?: "",
                style = ScoreboardDisplayStyle.copy(fontSize = 16.sp),
                color = palette.wallAccent,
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
                  .background(palette.stadiumBg.copy(alpha = 0.92f), RoundedCornerShape(18.dp))
                  .border(2.dp, palette.wallAccent, RoundedCornerShape(18.dp))
                  .padding(horizontal = 28.dp, vertical = 16.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = countdownText,
                style = ScoreboardDisplayStyle.copy(fontSize = 36.sp),
                color = if (countdownText == "GREEN!") Color(0xFF22C55E) else Color.White,
              )
            }
          }
        }
      }

      Spacer(Modifier.height(4.dp))

      // BOTTOM DECK: Player 1 Controls
      NascarControlDeck(
        playerLabel = "P1 #01",
        car = p1Car,
        position = snapshot.metrics.p1Pos,
        totalCars = snapshot.metrics.totalCars,
        totalLaps = settings.totalLaps,
        accentColor = palette.p1CarColor,
        palette = palette,
        isPlayerOne = true,
        onSteerChange = onP1SteerChange,
        onThrottleDown = onP1ThrottleDown,
        onThrottleUp = onP1ThrottleUp,
        onBrakeDown = onP1BrakeDown,
        onBrakeUp = onP1BrakeUp,
        onToggleFuelMix = onP1ToggleFuelMix,
      )
    }
  }
}
