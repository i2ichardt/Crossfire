package com.example.suite.sports

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArcadeGame
import com.example.model.MatchScreen
import com.example.suite.SuiteArenaHudBar
import com.example.suite.SuiteFrameLoop
import com.example.suite.SuiteLobbyScreen
import com.example.suite.SuiteMode
import com.example.suite.SuiteModeOption
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore

@Composable
fun SumoPushGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var offsetY by remember { mutableFloatStateOf(0f) } // -1f = P1 wins bout, +1f = P2 wins bout
  var velY by remember { mutableFloatStateOf(0f) }
  var p1Wins by remember { mutableIntStateOf(0) }
  var p2Wins by remember { mutableIntStateOf(0) }
  var cpuTimer by remember { mutableFloatStateOf(0f) }
  var taps by remember { mutableIntStateOf(0) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFF43F5E)
  val bg = Color(0xFF1F120A)

  fun start(m: SuiteMode) {
    mode = m
    offsetY = 0f
    velY = 0f
    p1Wins = 0
    p2Wins = 0
    taps = 0
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  fun push(isP1: Boolean) {
    if (screen != MatchScreen.PLAYING) return
    if (isP1) {
      velY -= 0.72f
      taps++
    } else {
      velY += 0.72f
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    if (mode == SuiteMode.CPU) {
      cpuTimer -= dt
      if (cpuTimer <= 0f) {
        velY += 0.68f
        cpuTimer = 0.145f
      }
    }
    velY *= (1f - 2.4f * dt).coerceAtLeast(0.6f)
    offsetY += velY * dt
    if (offsetY <= -1f || offsetY >= 1f) {
      if (offsetY <= -1f) p1Wins++ else p2Wins++
      offsetY = 0f
      velY = 0f
      if (p1Wins >= 3 || p2Wins >= 3) {
        val p1Win = p1Wins >= 3
        winnerIsP1 = p1Win
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.SUMO_PUSH,
          winnerIsP1 = p1Win,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = false,
          p1Score = p1Wins * 100 + taps * 3,
          p2Score = p2Wins * 100,
          modeTag = mode.shortLabel,
          detail = "$p1Wins-$p2Wins",
        )
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING -> screen = MatchScreen.PAUSED
      MatchScreen.PAUSED, MatchScreen.VICTORY -> screen = MatchScreen.LOBBY
      else -> onBackToPicker()
    }
  }

  if (screen == MatchScreen.LOBBY) {
    SuiteLobbyScreen(
      game = ArcadeGame.SUMO_PUSH,
      title = "SUMO RING PUSH",
      subtitle = "Rapid-Tap Dohyo Duel · Best of 5 Bouts",
      bgTop = bg,
      bgBottom = Color(0xFF3E2414),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Out-tap the Yokozuna champion and push him off the clay.", "FIGHT CPU", c1, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P COUCH DUEL", "Opposite-side button-mashing sumo wrestling!", "FIGHT 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Hammer your PUSH button faster than your rival to build momentum.",
          "Shove your rival past the outer rope circle to win the bout!",
          "First wrestler to win 3 bouts takes the tournament trophy.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      if (mode == SuiteMode.TWO_PLAYER) {
        Box(
          Modifier
            .fillMaxWidth()
            .height(74.dp)
            .graphicsLayer { rotationZ = 180f }
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(c2.copy(alpha = 0.25f))
            .border(2.dp, c2, RoundedCornerShape(16.dp))
            .clickable { push(false) },
          contentAlignment = Alignment.Center,
        ) {
          Text("TAP TO PUSH! (P2)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
        }
      }

      SuiteArenaHudBar(
        leftLabel = "P1",
        leftValue = "$p1Wins",
        leftColor = c1,
        centerTop = "FIRST TO 3",
        centerBottom = "DOHYO RING",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2" else "CPU",
        rightValue = "$p2Wins",
        rightColor = c2,
        accentBorder = Color(0xFFFACC15),
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(12.dp)) {
          val rad = minOf(size.width, size.height) * 0.45f
          val center = Offset(size.width / 2f, size.height / 2f)
          // Shaded clay Dohyo arena
          drawCircle(Color.Black.copy(alpha = 0.35f), rad * 1.09f, center + Offset(0f, 8f))
          drawCircle(Color(0xFF92400E), rad * 1.06f, center)
          drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFB45309)), center, rad), rad, center)
          drawCircle(Color(0xFFFEF3C7), rad * 0.94f, center, style = Stroke(10f))
          drawLine(Color(0xFF78350F), Offset(center.x - rad * 0.38f, center.y - 16f), Offset(center.x + rad * 0.38f, center.y - 16f), 4f)
          drawLine(Color(0xFF78350F), Offset(center.x - rad * 0.38f, center.y + 16f), Offset(center.x + rad * 0.38f, center.y + 16f), 4f)
          // Glossy Wrestlers with mawashi ring
          val midY = center.y + offsetY * rad * 0.78f
          with(com.example.suite.SuiteArtKit) {
            drawGlossyMallet(Offset(center.x, midY - rad * 0.16f), rad * 0.22f, c2)
            drawGlossyMallet(Offset(center.x, midY + rad * 0.16f), rad * 0.22f, c1)
          }
        }
      }

      Box(
        Modifier
          .fillMaxWidth()
          .height(78.dp)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .background(c1.copy(alpha = 0.26f))
          .border(2.dp, c1, RoundedCornerShape(16.dp))
          .clickable { push(true) },
        contentAlignment = Alignment.Center,
      ) {
        Text("TAP TO PUSH! (P1)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SUMO PUSH", c1, Color(0xFF3E2414), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.SUMO_PUSH,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Final Bouts $p1Wins – $p2Wins",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF3E2414),
        primaryStatLabel = "SUMO SCORE",
        primaryStatValue = "${maxOf(p1Wins, p2Wins) * 100 + taps * 3}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
