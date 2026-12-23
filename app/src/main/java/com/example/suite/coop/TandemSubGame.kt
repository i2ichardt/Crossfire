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
import androidx.compose.ui.graphics.Brush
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
import kotlin.math.hypot
import kotlin.random.Random

private class SeaTreasure(var x: Float, val y: Float, val points: Int, val color: Color)

private class TandemSubState {
  var subY = 0.42f
  var rising = false
  var clawActive = false
  var clawY = 0.42f
  var score = 0
  var treasures = 0
  var timeLeft = 45f
  var spawnTimer = 0.6f
  val items = mutableListOf<SeaTreasure>()

  fun fireClaw() {
    if (!clawActive) {
      clawActive = true
      clawY = subY + 0.04f
    }
  }

  fun step(dt: Float): Boolean {
    timeLeft -= dt
    subY = (subY + (if (rising) -0.45f else 0.30f) * dt).coerceIn(0.18f, 0.70f)

    if (clawActive) {
      clawY += 0.78f * dt
      if (clawY > 0.94f) clawActive = false
    } else {
      clawY = subY
    }

    spawnTimer -= dt
    if (spawnTimer <= 0f) {
      items.add(SeaTreasure(1.06f, Random.nextFloat() * 0.56f + 0.30f, if (Random.nextFloat() < 0.3f) 150 else 50, if (Random.nextBoolean()) Color(0xFFFACC15) else Color(0xFFF472B6)))
      spawnTimer = 1.05f
    }

    val iter = items.iterator()
    while (iter.hasNext()) {
      val it = iter.next()
      it.x -= 0.28f * dt
      if (clawActive && hypot(it.x - 0.32f, it.y - clawY) < 0.085f) {
        score += it.points
        treasures++
        clawActive = false
        iter.remove()
      } else if (it.x < -0.1f) {
        iter.remove()
      }
    }
    return timeLeft <= 0f
  }
}

@Composable
fun TandemSubGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(TandemSubState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF041C2C)

  fun start(m: SuiteMode) {
    mode = m
    state = TandemSubState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.TANDEM_SUB, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.treasures} FOUND")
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
      game = ArcadeGame.TANDEM_SUB,
      title = "TANDEM SUB",
      subtitle = "Pilot + Grabber Claw · Collect Sunken Treasure!",
      bgTop = bg,
      bgBottom = Color(0xFF0C4A6E),
      primaryAccent = c2,
      secondaryAccent = c1,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P SUB CREW", "Kid 1 steers height! Kid 2 fires the treasure claw!", "DIVE TOGETHER", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO DIVER", "Pilot the yellow sub and snag floating stars yourself.", "PLAY SOLO", c1, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Hold RISE (Kid 1) to swim up; release to sink deeper.",
          "Tap GRAB CLAW (Kid 2) to shoot the claw straight down and snatch treasure!",
          "Collect as many golden stars & chests as you can in 45 seconds!",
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
        leftColor = c2,
        centerTop = "FOUND ${state.treasures}",
        centerBottom = "STEER + CLAW!",
        rightLabel = "TIME",
        rightValue = "${state.timeLeft.toInt().coerceAtLeast(0)}s",
        rightColor = c1,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.dp, c1.copy(alpha = 0.6f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          // Deep luminous ocean gradient
          drawRect(Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF082F49))))
          // Diagonal caustic sunlight shafts
          for (i in 0..3) {
            val rx = w * (0.12f + i * 0.26f)
            val ray = androidx.compose.ui.graphics.Path().apply {
              moveTo(rx, 0f)
              lineTo(rx + w * 0.10f, 0f)
              lineTo(rx + w * 0.26f, h * 0.85f)
              lineTo(rx + w * 0.08f, h * 0.85f)
              close()
            }
            drawPath(ray, Color(0xFFBAE6FD).copy(alpha = 0.11f))
          }
          // Rising bubble streams
          for (i in 0..11) {
            val bx = ((i * 89) % 97) / 97f * w
            val by = (h - ((state.timeLeft * -65f + i * 95f) % h + h) % h)
            val br = 5f + (i % 4) * 3.5f
            drawCircle(Color.White.copy(alpha = 0.22f), br, Offset(bx, by), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
            drawCircle(Color.White.copy(alpha = 0.45f), br * 0.28f, Offset(bx - br * 0.3f, by - br * 0.3f))
          }
          // Sandy seabed & swaying kelp
          val bedY = h * 0.88f
          drawRect(Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFF92400E))), Offset(0f, bedY), Size(w, h - bedY))
          for (i in 0..6) {
            val kx = w * (0.06f + i * 0.15f)
            val sway = kotlin.math.sin(state.timeLeft * 2.4f + i) * 14f
            val kelp = androidx.compose.ui.graphics.Path().apply {
              moveTo(kx, bedY + 6f)
              quadraticTo(kx + sway, bedY - 48f, kx - sway * 0.5f, bedY - 92f - (i % 2) * 28f)
            }
            drawPath(kelp, Color(0xFF0D9488).copy(alpha = 0.72f), style = androidx.compose.ui.graphics.drawscope.Stroke(10f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
          }
          // Glowing star treasures
          with(CoopArtKit) {
            state.items.forEach { item ->
              val tc = Offset(item.x * w, item.y * h)
              drawCircle(item.color.copy(alpha = 0.26f), 32f, tc)
              drawStarSparkle(tc, 22f, item.color)
              drawCircle(Color.White.copy(alpha = 0.8f), 6f, tc)
            }
          }
          // Articulated Claw rope & pincers
          val sx = w * 0.32f
          val sy = h * state.subY
          if (state.clawActive) {
            val cy = state.clawY * h
            drawLine(Color(0xFFE2E8F0), Offset(sx, sy + 20f), Offset(sx, cy), 6f)
            drawArc(c2, 195f, 150f, false, Offset(sx - 20f, cy - 10f), Size(40f, 34f), style = androidx.compose.ui.graphics.drawscope.Stroke(7f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            drawCircle(Color.White, 6f, Offset(sx, cy - 4f))
          }
          // App Store Yellow Submarine
          with(CoopArtKit) {
            drawYellowSub(Offset(sx, sy), (w * 0.00145f).coerceIn(0.85f, 1.45f))
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(84.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HoldCoopButton("▲ HOLD RISE\n(KID 1)", c1, Modifier.weight(1f)) { state.rising = it }
        CoopThumbButton("🪝 GRAB CLAW\n(KID 2)", c2, Modifier.weight(1f)) { state.fireClaw() }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("TANDEM SUB", c2, Color(0xFF0C4A6E), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.TANDEM_SUB,
        headline = "TREASURE HAUL!",
        summary = "Scooped up ${state.treasures} ocean treasures together!",
        accent = c2,
        bgColor = Color(0xFF0C4A6E),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
