package com.example.ui.simonblitz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.SimonBlitzPaletteId
import com.example.model.SimonBlitzSettings
import com.example.simonblitz.SimonBlitzSnapshot
import com.example.simonblitz.SimonPhase
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale

@Composable
fun SimonBlitzArenaScreen(
  settings: SimonBlitzSettings,
  snapshot: SimonBlitzSnapshot,
  onTapPad: (isP1: Boolean, padIndex: Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val inputOpen = snapshot.phase == SimonPhase.INPUT_RACE

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 560.dp).padding(horizontal = 12.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top P2 / CPU Deck (rotated 180° in 2P Local so both players play comfortably upright)
      PlayerSimonDeck(
        label = oppLabel,
        rounds = snapshot.p2Rounds,
        targetRounds = settings.targetRounds,
        score = snapshot.p2Score,
        step = snapshot.p2Step,
        seqLen = snapshot.sequenceLength,
        failed = snapshot.p2Failed,
        activePad = snapshot.activeP2Pad,
        isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL && inputOpen && !snapshot.p2Failed,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        accent = pal.p2Color,
        palette = pal,
        showPause = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        onPauseClick = onPauseClick,
        padTagPrefix = "simon_p2",
        onTapPad = { idx -> onTapPad(false, idx) },
        modifier = Modifier.weight(0.35f).fillMaxWidth(),
      )

      // Center Synchronized Simon Reference Console + Timed Countdown Bar
      Column(
        modifier =
          Modifier
            .weight(0.30f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(pal.consoleBg)
            .border(2.dp, if (inputOpen) pal.padYellow else Color.White.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("RND ${snapshot.roundNumber} · LEN ${snapshot.sequenceLength}", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          Text(
            text = snapshot.bannerText,
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = if (snapshot.isReverse) pal.padRed else pal.padYellow,
          )
          Text(
            text = String.format(Locale.US, "%.1fs", snapshot.timerLeft),
            style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
            color = if (snapshot.timerLeft < 1.2f && inputOpen) pal.padRed else Color.White,
          )
        }

        // Countdown timer bar
        val ratio = (snapshot.timerLeft / snapshot.timerMax.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(Color.Black.copy(alpha = 0.45f)),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(ratio)
                .fillMaxHeight()
                .background(if (ratio < 0.28f) pal.padRed else pal.padGreen),
          )
        }

        // Center 4-color Reference Display (lights up during SHOWING!)
        Row(
          modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val padColors = listOf(pal.padGreen, pal.padRed, pal.padYellow, pal.padBlue)
          val padLabels = listOf("1", "2", "3", "4")
          for (i in 0..3) {
            val lit = snapshot.activeCenterPad == i
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .clip(RoundedCornerShape(12.dp))
                  .background(padColors[i].copy(alpha = if (lit) 1f else 0.22f))
                  .border(
                    width = if (lit) 3.dp else 1.dp,
                    color = if (lit) Color.White else padColors[i].copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = padLabels[i],
                style = ScoreboardDisplayStyle.copy(fontSize = 16.sp),
                color = if (lit) Color.Black else Color.White.copy(alpha = 0.65f),
              )
            }
          }
        }
      }

      // Bottom P1 Deck (always upright)
      PlayerSimonDeck(
        label = "P1",
        rounds = snapshot.p1Rounds,
        targetRounds = settings.targetRounds,
        score = snapshot.p1Score,
        step = snapshot.p1Step,
        seqLen = snapshot.sequenceLength,
        failed = snapshot.p1Failed,
        activePad = snapshot.activeP1Pad,
        isInteractive = inputOpen && !snapshot.p1Failed,
        rotated180 = false,
        accent = pal.p1Color,
        palette = pal,
        showPause = true,
        onPauseClick = onPauseClick,
        padTagPrefix = "simon_p1",
        onTapPad = { idx -> onTapPad(true, idx) },
        modifier = Modifier.weight(0.35f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun PlayerSimonDeck(
  label: String,
  rounds: Int,
  targetRounds: Int,
  score: Int,
  step: Int,
  seqLen: Int,
  failed: Boolean,
  activePad: Int?,
  isInteractive: Boolean,
  rotated180: Boolean,
  accent: Color,
  palette: SimonBlitzPaletteId,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  padTagPrefix: String,
  onTapPad: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(20.dp))
        .background(palette.consoleBg)
        .border(2.dp, if (failed) palette.padRed else accent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
        .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 16.sp), color = accent)
        Text("WIN $rounds/$targetRounds", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color.White)
        Text("· $score PTS", style = MonoTabularStyle.copy(fontSize = 11.sp), color = palette.padYellow)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = if (failed) "BUZZED!" else "$step/$seqLen",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = if (failed) palette.padRed else accent,
        )
        if (showPause) {
          IconButton(onClick = onPauseClick, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
          }
        }
      }
    }

    val padColors = listOf(palette.padGreen, palette.padRed, palette.padYellow, palette.padBlue)
    val padNames = listOf("GREEN · 1", "RED · 2", "GOLD · 3", "BLUE · 4")

    Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      for (row in 0..1) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          for (col in 0..1) {
            val idx = row * 2 + col
            val lit = activePad == idx
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .background(padColors[idx].copy(alpha = if (lit) 1f else if (isInteractive) 0.55f else 0.24f))
                  .border(
                    width = if (lit) 3.dp else 1.5.dp,
                    color = if (lit) Color.White else padColors[idx],
                    shape = RoundedCornerShape(14.dp),
                  )
                  .testTag("${padTagPrefix}_pad_$idx")
                  .clickable(enabled = isInteractive) { onTapPad(idx) },
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = padNames[idx],
                style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
                color = if (lit) Color.Black else Color.White,
              )
            }
          }
        }
      }
    }
  }
}
