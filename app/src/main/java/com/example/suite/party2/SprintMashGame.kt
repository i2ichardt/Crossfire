package com.example.suite.party2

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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArcadeGame
import com.example.model.MatchScreen
import com.example.suite.SuiteArenaHudBar
import com.example.suite.SuiteFrameLoop
import com.example.suite.SuiteJuiceAudio
import com.example.suite.SuiteLobbyScreen
import com.example.suite.SuiteMode
import com.example.suite.SuiteModeOption
import com.example.suite.SuiteParkPrefs
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore
import com.example.suite.parkTick
import com.example.suite.tilt.ParkHaptics

@Composable
fun SprintMashGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.TWO_PLAYER) }
  var p1Dist by remember { mutableFloatStateOf(0f) } // 0..100m
  var p2Dist by remember { mutableFloatStateOf(0f) }
  var p1NextLeft by remember { mutableStateOf(true) }
  var p2NextLeft by remember { mutableStateOf(true) }
  var elapsed by remember { mutableFloatStateOf(0f) }
  var cpuTimer by remember { mutableFloatStateOf(0f) }
  var winnerText by remember { mutableStateOf("") }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = SuiteParkPrefs.kid1Color
  val c2 = SuiteParkPrefs.kid2Color
  val bg = Color(0xFF450A0A)

  fun start(m: SuiteMode) {
    mode = m
    p1Dist = 0f
    p2Dist = 0f
    p1NextLeft = true
    p2NextLeft = true
    elapsed = 0f
    cpuTimer = 0.14f
    screen = MatchScreen.PLAYING
  }

  fun finish(headline: String, p1Win: Boolean) {
    winnerText = headline
    winnerIsP1 = p1Win
    screen = MatchScreen.VICTORY
    ParkHaptics.successChime(context)
    val score = ((1000f / elapsed.coerceAtLeast(3f)) * 10f).toInt()
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.SPRINT_MASH,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = false,
      p1Score = score,
      p2Score = if (mode == SuiteMode.TWO_PLAYER) (score * 0.85f).toInt() else 0,
      modeTag = mode.shortLabel,
      detail = "${"%.2f".format(elapsed)}s",
    )
  }

  fun stepRunner(isP1: Boolean, pressedLeft: Boolean) {
    if (screen != MatchScreen.PLAYING) return
    val expect = if (isP1) p1NextLeft else p2NextLeft
    val gain = if (pressedLeft == expect) 3.4f else 0.7f
    if (isP1) {
      if (pressedLeft == expect) p1NextLeft = !p1NextLeft
      p1Dist = (p1Dist + gain).coerceAtMost(100f)
      if (p1Dist >= 100f) finish("${SuiteParkPrefs.kid1Name} WINS!", true)
    } else {
      if (pressedLeft == expect) p2NextLeft = !p2NextLeft
      p2Dist = (p2Dist + gain).coerceAtMost(100f)
      if (p2Dist >= 100f) finish(if (mode == SuiteMode.CPU) "CPU WINS!" else "${SuiteParkPrefs.kid2Name} WINS!", false)
    }
    if (pressedLeft == expect) {
      haptic.parkTick()
      SuiteJuiceAudio.playTap()
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    elapsed += dt
    if (mode == SuiteMode.CPU) {
      cpuTimer -= dt
      if (cpuTimer <= 0f) {
        cpuTimer = 0.145f
        stepRunner(false, p2NextLeft)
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
      game = ArcadeGame.SPRINT_MASH,
      title = "SPRINT MASH",
      subtitle = "100m Track Alternating L/R Sprint · Photo Finish!",
      bgTop = bg,
      bgBottom = Color(0xFF991B1B),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P TRACK DUEL", "Alternate LEFT and RIGHT cleats faster than your rival!", "PLAY 2P", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Sprint 100m against the Turbo Mascot runner!", "PLAY VS CPU", c1, Icons.Filled.SportsEsports),
        ),
      rules =
        listOf(
          "Hammer LEFT → RIGHT → LEFT → RIGHT in rhythm to rocket down the track!",
          "Tapping the same foot twice stumbles slightly — keep alternating for full speed!",
          "First sprinter to smash through the checkered ribbon at 100m wins!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF1E0A0A))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (mode == SuiteMode.TWO_PLAYER) {
        CleatRow(SuiteParkPrefs.kid2Name, c2, p2NextLeft, { stepRunner(false, true) }, { stepRunner(false, false) })
      }

      SuiteArenaHudBar(
        leftLabel = SuiteParkPrefs.kid1Name,
        leftValue = "${p1Dist.toInt()}m",
        leftColor = c1,
        centerTop = "100m DASH",
        centerBottom = "${"%.1f".format(elapsed)}s",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) SuiteParkPrefs.kid2Name else "CPU",
        rightValue = "${p2Dist.toInt()}m",
        rightColor = c2,
        accentBorder = Color(0xFFFACC15),
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .border(2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          val w = size.width; val h = size.height
          // Clay stadium sprint track
          drawRect(Color(0xFFB91C1C), Offset.Zero, size)
          drawLine(Color.White.copy(alpha = 0.85f), Offset(0f, h / 2f), Offset(w, h / 2f), 5f)
          // Distance markers
          for (i in 1..4) {
            val mx = w * (0.12f + i * 0.19f)
            drawLine(Color.White.copy(alpha = 0.28f), Offset(mx, 0f), Offset(mx, h), 3f)
          }
          // Checkered finish tape on right!
          val fx = w * 0.88f
          val sq = 18f
          for (r in 0..(h / sq).toInt()) {
            drawRect(if (r % 2 == 0) Color.White else Color(0xFF0F172A), Offset(fx, r * sq), Size(sq, sq))
          }

          fun drawSprinter(y: Float, dist: Float, col: Color, leftStep: Boolean) {
            val sx = w * 0.08f + (dist / 100f) * (w * 0.80f)
            drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(sx - 24f, y + 26f), Size(48f, 12f), CornerRadius(6f))
            // Striding cleats
            drawCircle(Color.White, 10f, Offset(sx + (if (leftStep) -16f else 16f), y + 22f))
            drawCircle(col, 24f, Offset(sx, y))
            drawCircle(Color.White, 24f, Offset(sx, y), style = androidx.compose.ui.graphics.drawscope.Stroke(4f))
            drawCircle(Color(0xFF0F172A), 4f, Offset(sx + 8f, y - 5f))
          }
          drawSprinter(h * 0.27f, p2Dist, c2, p2NextLeft)
          drawSprinter(h * 0.73f, p1Dist, c1, p1NextLeft)
        }
      }

      CleatRow(SuiteParkPrefs.kid1Name, c1, p1NextLeft, { stepRunner(true, true) }, { stepRunner(true, false) })
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SPRINT MASH", c1, Color(0xFF7F1D1D), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.SPRINT_MASH,
        headline = winnerText.ifEmpty { "FINISH!" },
        summary = "Finished 100m in ${"%.2f".format(elapsed)} seconds!",
        accent = if (winnerIsP1 == false) c2 else c1,
        bgColor = Color(0xFF7F1D1D),
        primaryStatLabel = "TIME",
        primaryStatValue = "${"%.2f".format(elapsed)}s",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun CleatRow(name: String, color: Color, nextLeft: Boolean, onLeft: () -> Unit, onRight: () -> Unit) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Box(
      Modifier
        .weight(1f)
        .height(68.dp)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .background(if (nextLeft) Color(0xFFFACC15) else color.copy(alpha = 0.22f))
        .border(2.5.dp, if (nextLeft) Color.White else color, RoundedCornerShape(18.dp))
        .clickable(onClick = onLeft),
      contentAlignment = Alignment.Center,
    ) {
      Text("◀ L ($name)", color = if (nextLeft) Color(0xFF0F172A) else Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
    Box(
      Modifier
        .weight(1f)
        .height(68.dp)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .background(if (!nextLeft) Color(0xFFFACC15) else color.copy(alpha = 0.22f))
        .border(2.5.dp, if (!nextLeft) Color.White else color, RoundedCornerShape(18.dp))
        .clickable(onClick = onRight),
      contentAlignment = Alignment.Center,
    ) {
      Text("R ▶ ($name)", color = if (!nextLeft) Color(0xFF0F172A) else Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
  }
}
