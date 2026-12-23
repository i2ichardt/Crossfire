package com.example.suite.coop

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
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
import kotlin.math.hypot
import kotlin.random.Random

private class FloatBalloon(var x: Float, var y: Float, var vx: Float, var vy: Float, val color: Color)

private class KeepyUppyState {
  val balloons = mutableListOf<FloatBalloon>()
  var bounces = 0
  var score = 0
  var elapsed = 0f

  init {
    reset()
  }

  fun reset() {
    balloons.clear()
    balloons.add(FloatBalloon(0.35f, 0.35f, 0.14f, -0.1f, Color(0xFFF43F5E)))
    bounces = 0
    score = 0
    elapsed = 0f
  }

  fun tap(nx: Float, ny: Float) {
    balloons.forEach { b ->
      if (hypot(b.x - nx, b.y - ny) < 0.16f) {
        b.vy = -0.58f
        b.vx = ((b.x - nx) * 2.2f).coerceIn(-0.42f, 0.42f)
        bounces++
        score += 25
        if (bounces == 8 || bounces == 18) {
          balloons.add(FloatBalloon(Random.nextFloat() * 0.6f + 0.2f, 0.2f, (Random.nextFloat() - 0.5f) * 0.25f, -0.1f, if (balloons.size == 1) Color(0xFF38BDF8) else Color(0xFFFACC15)))
        }
      }
    }
  }

  fun step(dt: Float): Boolean {
    elapsed += dt
    balloons.forEach { b ->
      b.vy += 0.46f * dt
      b.x += b.vx * dt
      b.y += b.vy * dt
      if (b.x < 0.08f) { b.x = 0.08f; b.vx = kotlin.math.abs(b.vx) * 0.9f }
      if (b.x > 0.92f) { b.x = 0.92f; b.vx = -kotlin.math.abs(b.vx) * 0.9f }
      if (b.y < 0.08f) { b.y = 0.08f; b.vy = kotlin.math.abs(b.vy) * 0.5f }
      if (b.y > 0.96f) return true
    }
    return false
  }
}

@Composable
fun BalloonKeepyUppyGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(KeepyUppyState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFF43F5E)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF0A162E)

  fun start(m: SuiteMode) {
    mode = m
    state = KeepyUppyState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.BALLOON_KEEPY, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.bounces} BOPS")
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
      game = ArcadeGame.BALLOON_KEEPY,
      title = "KEEPY-UPPY",
      subtitle = "Don't Let the Balloons Touch the Floor!",
      bgTop = bg,
      bgBottom = Color(0xFF1E1B4B),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP", "One kid covers LEFT side, one covers RIGHT side!", "BOUNCE TOGETHER", c1, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO JUGGLE", "Keep up to 3 floating balloons airborne together.", "PLAY SOLO", c2, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Tap beneath any balloon to bop it high back into the sky!",
          "More balloons drop in as your bounce streak climbs!",
          "If ANY balloon hits the grassy floor, the round ends.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "SCORE",
        leftValue = "${state.score}",
        leftColor = c1,
        centerTop = "BOPS ${state.bounces}",
        centerBottom = "${state.balloons.size} BALLOON${if (state.balloons.size == 1) "" else "S"}",
        rightLabel = "TIME",
        rightValue = "${state.elapsed.toInt()}s",
        rightColor = c2,
        accentBorder = c2,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .border(2.dp, c2.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
          .pointerInput(screen) {
            detectTapGestures { pos ->
              if (screen == MatchScreen.PLAYING) state.tap(pos.x / size.width, pos.y / size.height)
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          with(CoopArtKit) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD), Color(0xFFFEF08A))))
            drawCloud(Offset(w * 0.22f, h * 0.16f), 0.9f, 0.85f)
            drawCloud(Offset(w * 0.78f, h * 0.24f), 0.85f, 0.82f)
            drawBuntingGarland(h * 0.045f, 8)
            // Soft co-op lane line
            drawLine(Color.White.copy(alpha = 0.25f), Offset(w / 2f, h * 0.08f), Offset(w / 2f, h * 0.92f), 3f)
            // Rolling lawn hills
            drawCircle(Color(0xFF22C55E), w * 0.65f, Offset(w * 0.20f, h * 1.18f))
            drawCircle(Color(0xFF16A34A), w * 0.72f, Offset(w * 0.82f, h * 1.22f))
            // Balloons
            state.balloons.forEach { b ->
              drawGlossyBalloon(Offset(b.x * w, b.y * h), w * 0.095f, b.color)
            }
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("KEEPY-UPPY", c1, Color(0xFF1E1B4B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BALLOON_KEEPY,
        headline = "BOOPED OUT!",
        summary = "${state.bounces} team bounces in ${state.elapsed.toInt()}s!",
        accent = c2,
        bgColor = Color(0xFF1E1B4B),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
