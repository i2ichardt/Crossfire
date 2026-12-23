package com.example.suite.coop

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import kotlin.math.abs
import kotlin.random.Random

private class FlyingSnack(var x: Float, var y: Float, var vx: Float, var vy: Float, val color: Color)

private class SnackTossState {
  var basketX = 0.5f
  var timeLeft = 45f
  var score = 0
  var caught = 0
  val snacks = mutableListOf<FlyingSnack>()
  var tossCd = 0f

  fun tossSnack() {
    if (tossCd > 0f) return
    tossCd = 0.28f
    val vx = (Random.nextFloat() * 0.55f + 0.25f) * (if (Random.nextBoolean()) 1f else -1f) * 0.35f
    val col = listOf(Color(0xFFFACC15), Color(0xFFEF4444), Color(0xFFF97316)).random()
    snacks.add(FlyingSnack(0.5f, 0.20f, vx, 0.14f, col))
  }

  fun step(dt: Float): Boolean {
    timeLeft -= dt
    if (tossCd > 0f) tossCd -= dt
    val iter = snacks.iterator()
    while (iter.hasNext()) {
      val s = iter.next()
      s.vy += 0.65f * dt
      s.x += s.vx * dt
      s.y += s.vy * dt
      if (s.x < 0.08f || s.x > 0.92f) s.vx = -s.vx
      if (s.y in 0.78f..0.88f && abs(s.x - basketX) < 0.15f) {
        caught++
        score += 60
        iter.remove()
      } else if (s.y > 1.05f) {
        iter.remove()
      }
    }
    return timeLeft <= 0f
  }
}

@Composable
fun SnackTossGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(SnackTossState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFF97316)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF1F140A)

  fun start(m: SuiteMode) {
    mode = m
    state = SnackTossState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.SNACK_TOSS, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.caught} SNACKS")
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
      game = ArcadeGame.SNACK_TOSS,
      title = "SNACK CART TOSS",
      subtitle = "Toss Popcorn & Hot Dogs · Slide the Basket to Catch!",
      bgTop = bg,
      bgBottom = Color(0xFF451A03),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P SNACK CREW", "Kid 1 flicks snacks from the cart! Kid 2 slides the basket!", "SERVE TOGETHER", c1, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO CHEF", "Toss & catch every park snack yourself before time runs out!", "PLAY SOLO", c2, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Tap TOSS SNACK to fling hot dogs & popcorn boxes down the midway!",
          "Slide your finger across the bottom arena to move the catcher basket.",
          "Catch as many falling snacks as possible in 45 seconds!",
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
        centerTop = "CAUGHT ${state.caught}",
        centerBottom = "DRAG BASKET!",
        rightLabel = "TIME",
        rightValue = "${state.timeLeft.toInt().coerceAtLeast(0)}s",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .border(2.dp, c1.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
          .pointerInput(screen) {
            detectDragGestures { change, _ ->
              change.consume()
              state.basketX = (change.position.x / size.width).coerceIn(0.12f, 0.88f)
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          // Warm sunny midway sky
          drawRect(Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFFFEF3C7), Color(0xFFFDE68A))))
          // Midway boardwalk floor
          val floorY = h * 0.86f
          drawRect(Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFF92400E))), Offset(0f, floorY), Size(w, h - floorY))
          for (i in 1..6) {
            drawLine(Color(0xFF78350F).copy(alpha = 0.4f), Offset(0f, floorY + i * 18f), Offset(w, floorY + i * 18f), 2.5f)
          }
          with(CoopArtKit) {
            drawCloud(Offset(w * 0.16f, h * 0.28f), 0.72f, 0.7f)
            drawCloud(Offset(w * 0.84f, h * 0.32f), 0.65f, 0.6f)
            drawBuntingGarland(h * 0.20f, 10)
          }
          // Red & white striped carnival snack booth awning
          val boothX = w * 0.24f
          val boothW = w * 0.52f
          val boothH = h * 0.14f
          drawRoundRect(Color(0xFF7F1D1D), Offset(boothX, h * 0.04f + 6f), Size(boothW, boothH), CornerRadius(18f, 18f))
          val stripeN = 7
          val sW = boothW / stripeN
          for (i in 0 until stripeN) {
            val sc = if (i % 2 == 0) Color(0xFFEF4444) else Color.White
            drawRect(sc, Offset(boothX + i * sW, h * 0.04f), Size(sW + 1f, boothH - 12f))
            drawCircle(sc, sW * 0.5f, Offset(boothX + i * sW + sW * 0.5f, h * 0.04f + boothH - 12f))
          }
          // Warm string bulbs across awning
          for (i in 0..5) {
            drawCircle(Color(0xFFFEF08A), 6f, Offset(boothX + boothW * (i / 5f), h * 0.045f))
          }
          // Flying Popcorn / Snack boxes
          with(CoopArtKit) {
            val pScale = (w * 0.00145f).coerceIn(0.85f, 1.35f)
            state.snacks.forEach { s ->
              drawPopcornBox(Offset(s.x * w, s.y * h), pScale)
            }
          }
          // Woven wicker catcher basket with soft shadow
          val bx = state.basketX * w
          val by = h * 0.80f
          val bw = w * 0.28f
          drawOval(Color.Black.copy(alpha = 0.25f), Offset(bx - bw * 0.48f, by + 30f), Size(bw * 0.96f, 16f))
          drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309))), Offset(bx - bw * 0.5f, by), Size(bw, 34f), CornerRadius(12f, 12f))
          // Wicker weave lines
          for (i in 1..4) {
            val lx = bx - bw * 0.5f + i * (bw / 5f)
            drawLine(Color(0xFF78350F).copy(alpha = 0.55f), Offset(lx, by + 4f), Offset(lx, by + 30f), 3f)
          }
          drawRoundRect(c2, Offset(bx - bw * 0.54f, by - 5f), Size(bw * 1.08f, 12f), CornerRadius(6f, 6f))
        }
      }

      CoopThumbButton("🍿 TOSS SNACK! (KID 1)", c1, Modifier.fillMaxWidth().height(74.dp)) { state.tossSnack() }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SNACK TOSS", c1, Color(0xFF451A03), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.SNACK_TOSS,
        headline = "SNACK ATTACK!",
        summary = "Caught ${state.caught} midway snacks together!",
        accent = c1,
        bgColor = Color(0xFF451A03),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
