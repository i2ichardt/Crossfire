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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private val DART_SECTOR_VALUES = intArrayOf(20, 1, 18, 4, 13, 6, 10, 15, 2, 17, 3, 19, 7, 16, 8, 11, 14, 9, 12, 5)

private fun scoreDart(nx: Float, ny: Float): Int {
  val r = hypot(nx, ny)
  if (r < 0.055f) return 50
  if (r < 0.115f) return 25
  if (r > 0.44f) return 0
  val deg = ((atan2(ny, nx) * 180f / PI.toFloat()) + 90f + 9f + 360f) % 360f
  val idx = ((deg / 18f).toInt()) % 20
  val base = DART_SECTOR_VALUES[idx]
  return when {
    r in 0.23f..0.28f -> base * 3
    r in 0.39f..0.44f -> base * 2
    else -> base
  }
}

@Composable
fun Darts501GameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var p1Rem by remember { mutableIntStateOf(501) }
  var p2Rem by remember { mutableIntStateOf(501) }
  var isP1Turn by remember { mutableStateOf(true) }
  var dartsLeft by remember { mutableIntStateOf(3) }
  var lastHit by remember { mutableStateOf("READY") }
  var phase by remember { mutableFloatStateOf(0f) }
  var throwsCount by remember { mutableIntStateOf(0) }
  val pins = remember { mutableStateListOf<Pair<Float, Float>>() }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFFEF4444)
  val c2 = Color(0xFF22C55E)
  val bg = Color(0xFF140D0B)

  fun start(m: SuiteMode) {
    mode = m
    p1Rem = 501
    p2Rem = 501
    isP1Turn = true
    dartsLeft = 3
    lastHit = "AIM & THROW"
    throwsCount = 0
    pins.clear()
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  fun finishTurn() {
    dartsLeft = 3
    pins.clear()
    if (mode != SuiteMode.SOLO) {
      isP1Turn = !isP1Turn
      if (!isP1Turn && mode == SuiteMode.CPU) {
        val aiHit = listOf(60, 40, 20, 57, 25, 19, 36).random()
        if (p2Rem - aiHit >= 0) p2Rem -= aiHit
        lastHit = "CPU HIT $aiHit"
        if (p2Rem == 0) {
          winnerIsP1 = false
          screen = MatchScreen.VICTORY
          SuiteStatsStore.recordMatch(ArcadeGame.DARTS_501, false, false, false, 501 - p1Rem, 501, mode.shortLabel, "CPU 0")
          return
        }
        isP1Turn = true
      }
    }
  }

  fun throwDart() {
    val ax = cos(phase * 1.4f) * 0.34f
    val ay = sin(phase * 2.1f) * 0.34f
    pins.add(ax to ay)
    val pts = scoreDart(ax, ay)
    throwsCount++
    if (isP1Turn) {
      if (p1Rem - pts >= 0) {
        p1Rem -= pts
        lastHit = if (pts == 50) "BULLSEYE! +50" else "HIT $pts"
      } else {
        lastHit = "BUST! ($pts)"
      }
      if (p1Rem == 0) {
        winnerIsP1 = true
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.DARTS_501,
          winnerIsP1 = if (mode == SuiteMode.SOLO) null else true,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = mode == SuiteMode.SOLO,
          p1Score = (1000 - throwsCount * 15).coerceAtLeast(100),
          modeTag = mode.shortLabel,
          detail = "$throwsCount DARTS",
        )
        return
      }
    } else {
      if (p2Rem - pts >= 0) {
        p2Rem -= pts
        lastHit = "P2 HIT $pts"
      } else {
        lastHit = "P2 BUST!"
      }
      if (p2Rem == 0) {
        winnerIsP1 = false
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(ArcadeGame.DARTS_501, false, true, false, 501 - p1Rem, 501, mode.shortLabel, "P2 WINS")
        return
      }
    }
    dartsLeft--
    if (dartsLeft <= 0) finishTurn()
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    phase += dt * 1.85f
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
      game = ArcadeGame.DARTS_501,
      title = "DARTS 501",
      subtitle = "Classic Bristle Board · Double, Triple & Bullseye",
      bgTop = bg,
      bgBottom = Color(0xFF2B1712),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO 501", "Race to exact zero in the fewest darts possible.", "PLAY SOLO", c1, Icons.Filled.Person),
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Out-aim the pub champion to reach 0 first.", "PLAY VS CPU", Color(0xFFFACC15), Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P MATCH", "3 darts per turn pass-and-play showdown.", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Watch the oscillating aiming crosshair glide over the board.",
          "Tap THROW DART to lock in your shot! Hit Bullseye (50), Triple ring (×3), or Double ring (×2).",
          "Going below 0 is a BUST — reach exactly 0 first to win!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SuiteArenaHudBar(
        leftLabel = "P1 LEFT",
        leftValue = "$p1Rem",
        leftColor = c1,
        centerTop = lastHit,
        centerBottom = "DARTS: $dartsLeft",
        rightLabel = if (mode == SuiteMode.SOLO) "THROWN" else if (mode == SuiteMode.TWO_PLAYER) "P2 LEFT" else "CPU LEFT",
        rightValue = if (mode == SuiteMode.SOLO) "$throwsCount" else "$p2Rem",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(16.dp)) {
          val rad = minOf(size.width, size.height) * 0.48f
          val center = Offset(size.width / 2f, size.height / 2f)
          // Beveled surround & shadow
          drawCircle(Color.Black.copy(alpha = 0.45f), rad * 1.09f, center + Offset(0f, 8f))
          drawCircle(Color(0xFF0A0A0A), rad * 1.06f, center)
          drawCircle(Color(0xFFD97706).copy(alpha = 0.65f), rad * 1.06f, center, style = Stroke(5f))
          for (i in 0 until 20) {
            val start = i * 18f - 99f
            drawArc(
              if (i % 2 == 0) Color(0xFF1C1917) else Color(0xFFFEF3C7),
              start, 18f, true,
              Offset(center.x - rad * 0.92f, center.y - rad * 0.92f),
              androidx.compose.ui.geometry.Size(rad * 1.84f, rad * 1.84f),
            )
            drawArc(
              if (i % 2 == 0) c1 else c2,
              start, 18f, false,
              Offset(center.x - rad * 0.88f, center.y - rad * 0.88f),
              androidx.compose.ui.geometry.Size(rad * 1.76f, rad * 1.76f),
              style = Stroke(rad * 0.11f),
            )
            drawArc(
              if (i % 2 == 0) c1 else c2,
              start, 18f, false,
              Offset(center.x - rad * 0.54f, center.y - rad * 0.54f),
              androidx.compose.ui.geometry.Size(rad * 1.08f, rad * 1.08f),
              style = Stroke(rad * 0.10f),
            )
          }
          // Wire rings
          drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.6f), rad * 0.92f, center, style = Stroke(2f))
          drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.6f), rad * 0.54f, center, style = Stroke(2f))
          // Glossy Bullseye
          drawCircle(c2, rad * 0.22f, center)
          drawCircle(c1, rad * 0.11f, center)
          drawCircle(Color.White.copy(alpha = 0.45f), rad * 0.04f, center - Offset(rad * 0.03f, rad * 0.03f))
          // Thrown darts with bright flights
          pins.forEach { (px, py) ->
            val p = Offset(center.x + px * rad * 2.1f, center.y + py * rad * 2.1f)
            drawCircle(Color.Black.copy(alpha = 0.4f), 11f, p + Offset(3f, 4f))
            drawCircle(Color(0xFF38BDF8), 9f, p)
            drawCircle(Color.White, 3.5f, p)
          }
          // Moving reticle
          val rx = center.x + cos(phase * 1.4f) * 0.34f * rad * 2.1f
          val ry = center.y + sin(phase * 2.1f) * 0.34f * rad * 2.1f
          drawCircle(Color(0xFFFACC15), 24f, Offset(rx, ry), style = Stroke(4.5f))
          drawLine(Color(0xFFFACC15), Offset(rx - 30f, ry), Offset(rx + 30f, ry), 2.5f)
          drawLine(Color(0xFFFACC15), Offset(rx, ry - 30f), Offset(rx, ry + 30f), 2.5f)
        }
      }

      Box(
        Modifier
          .fillMaxWidth()
          .height(60.dp)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .background(if (isP1Turn) c1 else c2)
          .clickable(onClick = ::throwDart),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          if (isP1Turn) "THROW DART (P1)" else "THROW DART (P2)",
          color = Color.White,
          fontWeight = FontWeight.Black,
          fontSize = 16.sp,
        )
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("DARTS 501", c1, Color(0xFF2B1712), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.DARTS_501,
        headline = if (mode == SuiteMode.SOLO) "CHECKOUT!" else if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Finished in $throwsCount darts",
        accent = if (winnerIsP1 == false) c2 else c1,
        bgColor = Color(0xFF2B1712),
        primaryStatLabel = "DARTS SCORE",
        primaryStatValue = "${(1000 - throwsCount * 15).coerceAtLeast(100)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
