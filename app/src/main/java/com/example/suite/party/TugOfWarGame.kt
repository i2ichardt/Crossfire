package com.example.suite.party

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
fun TugOfWarGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.TWO_PLAYER) }
  var ropePos by remember { mutableFloatStateOf(0f) } // -1f = P2 win, +1f = P1 win
  var p1Rounds by remember { mutableIntStateOf(0) }
  var p2Rounds by remember { mutableIntStateOf(0) }
  var p1Pulls by remember { mutableIntStateOf(0) }
  var surgeActive by remember { mutableStateOf(false) }
  var surgeTimer by remember { mutableFloatStateOf(3f) }
  var cpuTimer by remember { mutableFloatStateOf(0f) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF22D3EE)
  val c2 = Color(0xFFF472B6)
  val bg = Color(0xFF1A1025)

  fun start(m: SuiteMode) {
    mode = m
    ropePos = 0f
    p1Rounds = 0
    p2Rounds = 0
    p1Pulls = 0
    surgeActive = false
    surgeTimer = 3f
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  fun pull(isP1: Boolean) {
    if (screen != MatchScreen.PLAYING) return
    val power = if (surgeActive) 0.14f else 0.085f
    if (isP1) {
      ropePos += power
      p1Pulls++
    } else {
      ropePos -= power
    }
    if (ropePos >= 1f || ropePos <= -1f) {
      if (ropePos >= 1f) p1Rounds++ else p2Rounds++
      ropePos = 0f
      if (p1Rounds >= 2 || p2Rounds >= 2) {
        val p1Win = p1Rounds >= 2
        winnerIsP1 = p1Win
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.TUG_OF_WAR,
          winnerIsP1 = p1Win,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = false,
          p1Score = p1Rounds * 150 + p1Pulls * 5,
          p2Score = p2Rounds * 150,
          modeTag = mode.shortLabel,
          detail = "$p1Rounds-$p2Rounds",
        )
      }
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    surgeTimer -= dt
    if (surgeTimer <= 0f) {
      surgeActive = !surgeActive
      surgeTimer = if (surgeActive) 1.6f else 3.2f
    }
    if (mode == SuiteMode.CPU) {
      cpuTimer -= dt
      if (cpuTimer <= 0f) {
        pull(false)
        cpuTimer = if (surgeActive) 0.135f else 0.155f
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
      game = ArcadeGame.TUG_OF_WAR,
      title = "TUG OF WAR TAP",
      subtitle = "Rapid-Tap Couch Showdown · Golden Surge Boosts",
      bgTop = bg,
      bgBottom = Color(0xFF3B1A4F),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P COUCH DUEL", "Fastest thumbs pull the flag across the mud pit!", "PLAY 2P", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Beat the iron-grip rival across a best-of-3 series.", "PLAY VS CPU", c1, Icons.Filled.SportsEsports),
        ),
      rules =
        listOf(
          "Hammer your PULL button to drag the golden ribbon onto your side.",
          "When SURGE flashes gold, every tap pulls nearly TWICE as hard!",
          "First player to win 2 pulls takes the match!",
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
            .height(82.dp)
            .graphicsLayer { rotationZ = 180f }
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(if (surgeActive) Color(0xFFFACC15).copy(alpha = 0.35f) else c2.copy(alpha = 0.28f))
            .border(2.2.dp, if (surgeActive) Color(0xFFFACC15) else c2, RoundedCornerShape(18.dp))
            .clickable { pull(false) },
          contentAlignment = Alignment.Center,
        ) {
          Text(if (surgeActive) "⚡ SURGE! PULL! (P2)" else "PULL ROPE! (P2)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
        }
      }

      SuiteArenaHudBar(
        leftLabel = "P1",
        leftValue = "$p1Rounds",
        leftColor = c1,
        centerTop = if (surgeActive) "⚡ GOLDEN SURGE!" else "BEST OF 3",
        centerBottom = "PULL HARD!",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2" else "CPU",
        rightValue = "$p2Rounds",
        rightColor = c2,
        accentBorder = if (surgeActive) Color(0xFFFACC15) else c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp)) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          // Park lawn stripes
          val stripeCount = 8
          val stripeH = size.height / stripeCount
          for (i in 0 until stripeCount) {
            drawRect(
              if (i % 2 == 0) Color(0xFF14532D).copy(alpha = 0.36f) else Color(0xFF166534).copy(alpha = 0.28f),
              Offset(0f, i * stripeH),
              Size(size.width, stripeH + 1f),
            )
          }
          // Mud pit center with glossy rim
          drawRoundRect(Color(0xFF451A03), Offset(0f, cy - 52f), Size(size.width, 104f), androidx.compose.ui.geometry.CornerRadius(24f))
          drawRoundRect(
            androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFF92400E), Color(0xFF451A03)), startY = cy - 46f, endY = cy + 46f),
            Offset(6f, cy - 44f),
            Size(size.width - 12f, 88f),
            androidx.compose.ui.geometry.CornerRadius(20f),
          )
          drawOval(Color(0xFFD97706).copy(alpha = 0.28f), Offset(cx - 88f, cy - 22f), Size(72f, 18f))
          drawOval(Color(0xFFD97706).copy(alpha = 0.22f), Offset(cx + 22f, cy + 8f), Size(64f, 16f))
          // Goal lines with soft glow
          drawLine(c2.copy(alpha = 0.35f), Offset(0f, size.height * 0.12f), Offset(size.width, size.height * 0.12f), 16f)
          drawLine(c2, Offset(0f, size.height * 0.12f), Offset(size.width, size.height * 0.12f), 6f)
          drawLine(c1.copy(alpha = 0.35f), Offset(0f, size.height * 0.88f), Offset(size.width, size.height * 0.88f), 16f)
          drawLine(c1, Offset(0f, size.height * 0.88f), Offset(size.width, size.height * 0.88f), 6f)
          // Woven braided rope
          with(com.example.suite.SuiteArtKit) {
            drawWovenRopeLine(Offset(cx, size.height * 0.05f), Offset(cx, size.height * 0.95f), 20f)
          }
          // Rope twist notch marks
          val twistOffset = ropePos * (size.height * 0.36f)
          for (i in -6..6) {
            val ty = cy + twistOffset + i * 32f
            if (ty in size.height * 0.06f..size.height * 0.94f) {
              drawLine(Color(0xFF92400E).copy(alpha = 0.65f), Offset(cx - 8f, ty - 5f), Offset(cx + 8f, ty + 5f), 3.5f)
            }
          }
          // Center flag ribbon knot
          val flagY = cy + twistOffset
          if (surgeActive) {
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.42f), 46f, Offset(cx, flagY))
          }
          drawLine(if (surgeActive) Color(0xFFFACC15) else Color(0xFFF43F5E), Offset(cx - 44f, flagY), Offset(cx + 44f, flagY), 10f, androidx.compose.ui.graphics.StrokeCap.Round)
          drawCircle(Color.Black.copy(alpha = 0.3f), 28f, Offset(cx + 2f, flagY + 4f))
          drawCircle(if (surgeActive) Color(0xFFFACC15) else Color.White, 27f, Offset(cx, flagY))
          drawCircle(if (ropePos >= 0f) c1 else c2, 17f, Offset(cx, flagY))
          drawCircle(Color.White.copy(alpha = 0.65f), 6f, Offset(cx - 5f, flagY - 5f))
        }
      }

      Box(
        Modifier
          .fillMaxWidth()
          .height(86.dp)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(18.dp))
          .background(if (surgeActive) Color(0xFFFACC15).copy(alpha = 0.35f) else c1.copy(alpha = 0.28f))
          .border(2.2.dp, if (surgeActive) Color(0xFFFACC15) else c1, RoundedCornerShape(18.dp))
          .clickable { pull(true) },
        contentAlignment = Alignment.Center,
      ) {
        Text(if (surgeActive) "⚡ SURGE! PULL! (P1)" else "PULL ROPE! (P1)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("TUG OF WAR", c1, Color(0xFF3B1A4F), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.TUG_OF_WAR,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Series $p1Rounds – $p2Rounds",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF3B1A4F),
        primaryStatLabel = "SCORE",
        primaryStatValue = "${maxOf(p1Rounds, p2Rounds) * 150 + p1Pulls * 5}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
