package com.example.suite.coop

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
import kotlin.random.Random

private class RobotWalkState {
  var nextIsLeft = true
  var meters = 0
  var wobble = 0f // -1..+1, crash if |wobble| >= 1
  var streak = 0
  var timer = 45f
  var peelX = 0.85f
  var score = 0
  var status = "LEFT!"

  fun stepLeg(isLeft: Boolean) {
    if (isLeft == nextIsLeft) {
      meters += 2
      streak++
      score += 20 + streak.coerceAtMost(10) * 2
      wobble *= 0.35f
      nextIsLeft = !nextIsLeft
      status = if (nextIsLeft) "LEFT!" else "RIGHT!"
    } else {
      streak = 0
      wobble += if (isLeft) -0.42f else 0.42f
      status = "WHOA! WRONG LEG!"
    }
  }

  fun tick(dt: Float): Boolean {
    timer -= dt
    wobble *= (1f - 0.6f * dt).coerceAtLeast(0.8f)
    peelX -= 0.25f * dt
    if (peelX < -0.1f) peelX = 1.15f + Random.nextFloat() * 0.4f
    return timer <= 0f || kotlin.math.abs(wobble) >= 1f
  }
}

@Composable
fun RobotWalkGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(RobotWalkState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF4ADE80)
  val c2 = Color(0xFFF472B6)
  val bg = Color(0xFF1A1033)

  fun start(m: SuiteMode) {
    mode = m
    state = RobotWalkState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.tick(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.ROBOT_WALK, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.meters}m")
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
      game = ArcadeGame.ROBOT_WALK,
      title = "GIANT ROBOT WALK",
      subtitle = "Left Leg + Right Leg · Shout LEFT! RIGHT! Together!",
      bgTop = bg,
      bgBottom = Color(0xFF3B1A5A),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP", "Kid 1 stomps LEFT leg, Kid 2 stomps RIGHT leg!", "MARCH TOGETHER", c1, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO STOMP", "Alternate thumbs quickly without tipping the mascot.", "PLAY SOLO", c2, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Watch which leg lights up — take turns tapping LEFT and RIGHT in rhythm!",
          "Tapping twice in a row makes the silly giant robot wobble dangerously!",
          "March as far as you can in 45 seconds without falling over!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "DIST",
        leftValue = "${state.meters}m",
        leftColor = c1,
        centerTop = state.status,
        centerBottom = "STREAK ×${state.streak}",
        rightLabel = "TIME",
        rightValue = "${state.timer.toInt().coerceAtLeast(0)}s",
        rightColor = c2,
        accentBorder = if (state.nextIsLeft) c1 else c2,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF0F172A)).border(2.dp, (if (state.nextIsLeft) c1 else c2).copy(alpha = 0.7f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          val cx = w / 2f + state.wobble * w * 0.16f
          with(CoopArtKit) {
            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFFDBEAFE))))
            drawCloud(Offset(w * 0.22f, h * 0.16f), 0.9f, 0.85f)
            drawCloud(Offset(w * 0.80f, h * 0.22f), 0.75f, 0.8f)
            drawBuntingGarland(h * 0.05f, 8)
            // Park midway tiled walkway
            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))), Offset(0f, h * 0.74f), Size(w, h * 0.26f))
            drawLine(Color(0xFFFACC15), Offset(0f, h * 0.74f), Offset(w, h * 0.74f), 6f)
            // Banana peel hazard
            drawArc(Color(0xFFFACC15), 200f, 140f, true, Offset(state.peelX * w - 22f, h * 0.72f), Size(44f, 34f))
            drawCircle(Color(0xFF713F12), 5f, Offset(state.peelX * w, h * 0.725f))
            // Illustrated Giant Mascot Robot
            drawMascotRobot(
              center = Offset(cx, h * 0.50f),
              scale = (minOf(w, h) / 290f).coerceIn(0.85f, 1.35f),
              leftLift = if (state.nextIsLeft) -26f else 0f,
              rightLift = if (!state.nextIsLeft) -26f else 0f,
              wobbleDeg = state.wobble * 18f,
            )
            // Glossy Balance Meter
            drawRoundRect(Color(0xFF0F172A), Offset(w * 0.14f, h * 0.87f), Size(w * 0.72f, 20f), CornerRadius(10f))
            drawCircle(Color(0xFF4ADE80).copy(alpha = 0.35f), 20f, Offset(w * 0.5f, h * 0.87f + 10f))
            drawCircle(if (kotlin.math.abs(state.wobble) > 0.6f) Color(0xFFEF4444) else Color.White, 11f, Offset(w * (0.5f + state.wobble * 0.34f), h * 0.87f + 10f))
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(86.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CoopThumbButton(if (state.nextIsLeft) "★ LEFT LEG ★\n(KID 1)" else "LEFT LEG\n(KID 1)", c1, Modifier.weight(1f)) { state.stepLeg(true) }
        CoopThumbButton(if (!state.nextIsLeft) "★ RIGHT LEG ★\n(KID 2)" else "RIGHT LEG\n(KID 2)", c2, Modifier.weight(1f)) { state.stepLeg(false) }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("ROBOT WALK", c1, Color(0xFF3B1A5A), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.ROBOT_WALK,
        headline = if (state.timer <= 0f) "PARADE COMPLETE!" else "TIMBER!!",
        summary = "Marched ${state.meters} meters together!",
        accent = if (state.timer <= 0f) c1 else c2,
        bgColor = Color(0xFF3B1A5A),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
