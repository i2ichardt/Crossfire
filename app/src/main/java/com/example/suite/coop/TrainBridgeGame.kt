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

private class BridgeState {
  var trainX = 0f
  var speed = 0.24f
  var gapColor = 0 // 0=Blue(Kid1), 1=Red(Kid2)
  var gapFilled = false
  var bridgesCrossed = 0
  var score = 0

  fun fixBridge(isBlue: Boolean) {
    val wanted = if (gapColor == 0) isBlue else !isBlue
    if (wanted && !gapFilled) {
      gapFilled = true
      score += 100
    } else if (!wanted && !gapFilled) {
      score = (score - 10).coerceAtLeast(0)
    }
  }

  fun step(dt: Float): Boolean {
    trainX += speed * dt
    if (trainX in 0.56f..0.64f && !gapFilled) return true
    if (trainX > 1.08f) {
      trainX = -0.10f
      bridgesCrossed++
      gapColor = Random.nextInt(2)
      gapFilled = false
      speed = (0.24f + bridgesCrossed * 0.025f).coerceAtMost(0.62f)
    }
    return false
  }
}

@Composable
fun TrainBridgeGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(BridgeState()) }
  var tick by remember { mutableIntStateOf(0) }

  val blue = Color(0xFF38BDF8)
  val red = Color(0xFFEF4444)
  val bg = Color(0xFF0A1D2B)

  fun start(m: SuiteMode) {
    mode = m
    state = BridgeState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val crash = state.step(dt)
    tick++
    if (crash) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.TRAIN_BRIDGE, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.bridgesCrossed} BRIDGES")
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
      game = ArcadeGame.TRAIN_BRIDGE,
      title = "RUNAWAY BRIDGE",
      subtitle = "Snap the Matching Track Before the Train Arrives!",
      bgTop = bg,
      bgBottom = Color(0xFF0F2940),
      primaryAccent = blue,
      secondaryAccent = red,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P TRACK CREW", "Kid 1 places BLUE rails! Kid 2 places RED rails!", "BUILD TOGETHER", blue, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO ENGINEER", "Swap between blue and red bridge beams fast!", "PLAY SOLO", red, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Watch the colored gap lighting up across the canyon bridge.",
          "Tap BLUE (Kid 1) or RED (Kid 2) to snap the track in place!",
          "Each bridge speeds up the park choo-choo train!",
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
        leftColor = blue,
        centerTop = "BRIDGES ${state.bridgesCrossed}",
        centerBottom = if (state.gapFilled) "SAFE!" else if (state.gapColor == 0) "NEED BLUE!" else "NEED RED!",
        rightLabel = "SPEED",
        rightValue = "${(state.speed * 100).toInt()}",
        rightColor = red,
        accentBorder = if (state.gapColor == 0) blue else red,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF07131D)).border(2.dp, (if (state.gapColor == 0) blue else red).copy(alpha = 0.7f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          val trackY = h * 0.56f
          // Bright sunny adventure canyon sky
          drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD), Color(0xFFFEF3C7))))
          with(CoopArtKit) {
            drawCloud(Offset(w * 0.18f, h * 0.16f), 0.85f, 0.82f)
            drawCloud(Offset(w * 0.78f, h * 0.22f), 0.7f, 0.75f)
          }
          // Distant canyon mesa silhouettes
          val mesa = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, h)
            lineTo(0f, h * 0.46f)
            lineTo(w * 0.16f, h * 0.40f)
            lineTo(w * 0.34f, h * 0.40f)
            lineTo(w * 0.44f, h * 0.68f)
            lineTo(w * 0.68f, h * 0.68f)
            lineTo(w * 0.78f, h * 0.36f)
            lineTo(w, h * 0.36f)
            lineTo(w, h)
            close()
          }
          drawPath(mesa, Color(0xFF9A3412).copy(alpha = 0.28f))
          // River shimmering deep at canyon bottom
          drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF0369A1))), Offset(w * 0.44f, h * 0.84f), Size(w * 0.30f, h * 0.16f))
          // Layered rock strata canyon cliffs
          listOf(0f to w * 0.48f, w * 0.70f to w * 0.30f).forEach { (cx, cw) ->
            drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFFB45309), Color(0xFF78350F), Color(0xFF451A03))), Offset(cx, trackY + 12f), Size(cw, h - trackY))
            drawRect(Color(0xFF22C55E), Offset(cx, trackY + 8f), Size(cw, 14f))
            drawRect(Color(0xFFD97706).copy(alpha = 0.45f), Offset(cx, trackY + h * 0.12f), Size(cw, 18f))
            drawRect(Color(0xFF92400E).copy(alpha = 0.4f), Offset(cx, trackY + h * 0.25f), Size(cw, 14f))
          }
          // Cute pine trees on cliff edge
          listOf(w * 0.10f, w * 0.22f, w * 0.86f).forEach { tx ->
            drawRect(Color(0xFF451A03), Offset(tx - 5f, trackY - 12f), Size(10f, 24f))
            val tree = androidx.compose.ui.graphics.Path().apply {
              moveTo(tx, trackY - 64f)
              lineTo(tx - 24f, trackY - 12f)
              lineTo(tx + 24f, trackY - 12f)
              close()
            }
            drawPath(tree, Color(0xFF15803D))
          }
          // Wooden railroad ties + steel rails
          for (i in 0..18) {
            val rx = i * (w / 18f)
            if (rx < w * 0.46f || rx > w * 0.70f) {
              drawRect(Color(0xFF451A03), Offset(rx, trackY + 6f), Size(12f, 10f))
            }
          }
          drawRect(Color(0xFF475569), Offset(0f, trackY), Size(w * 0.48f, 12f))
          drawRect(Color(0xFF94A3B8), Offset(0f, trackY), Size(w * 0.48f, 5f))
          drawRect(Color(0xFF475569), Offset(w * 0.70f, trackY), Size(w * 0.30f, 12f))
          drawRect(Color(0xFF94A3B8), Offset(w * 0.70f, trackY), Size(w * 0.30f, 5f))
          // Gap / Filled colored bridge
          val neededCol = if (state.gapColor == 0) blue else red
          val gapX = w * 0.48f
          val gapW = w * 0.22f
          if (state.gapFilled) {
            drawRoundRect(neededCol, Offset(gapX, trackY - 2f), Size(gapW, 20f), CornerRadius(6f))
            drawLine(Color.White.copy(alpha = 0.75f), Offset(gapX + 8f, trackY + 3f), Offset(gapX + gapW - 8f, trackY + 3f), 4f)
            // Support trusses
            drawLine(neededCol.copy(alpha = 0.8f), Offset(gapX, trackY + 18f), Offset(gapX + gapW * 0.5f, trackY + 46f), 5f)
            drawLine(neededCol.copy(alpha = 0.8f), Offset(gapX + gapW, trackY + 18f), Offset(gapX + gapW * 0.5f, trackY + 46f), 5f)
          } else {
            drawRoundRect(neededCol.copy(alpha = 0.24f), Offset(gapX, trackY - 10f), Size(gapW, 34f), CornerRadius(10f))
            drawRoundRect(neededCol, Offset(gapX, trackY - 10f), Size(gapW, 34f), CornerRadius(10f), style = androidx.compose.ui.graphics.drawscope.Stroke(4f))
            drawCircle(neededCol, 10f, Offset(gapX + gapW * 0.5f, trackY + 7f))
          }
          // App Store Toy Park Train
          val tx = state.trainX * w
          with(CoopArtKit) {
            drawToyTrain(Offset(tx, trackY - 14f), (w * 0.00145f).coerceIn(0.85f, 1.4f))
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(86.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CoopThumbButton("BLUE RAIL\n(KID 1)", blue, Modifier.weight(1f)) { state.fixBridge(true) }
        CoopThumbButton("RED RAIL\n(KID 2)", red, Modifier.weight(1f)) { state.fixBridge(false) }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("RUNAWAY BRIDGE", blue, Color(0xFF0F2940), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.TRAIN_BRIDGE,
        headline = "OFF THE TRACKS!",
        summary = "Safely crossed ${state.bridgesCrossed} bridges together!",
        accent = if (state.gapColor == 0) blue else red,
        bgColor = Color(0xFF0F2940),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
