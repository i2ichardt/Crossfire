package com.example.suite.racing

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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.sin

private class HillClimbState {
  var dist = 0f
  var vx = 0f
  var y = 0.5f
  var vy = 0f
  var angle = 0f
  var angVel = 0f
  var fuel = 100f
  var flips = 0
  var airAngleAccum = 0f
  var coins = 0
  var gasHeld = false
  var brakeHeld = false
  var nextFuelAt = 24f

  fun terrainY(worldX: Float): Float {
    val amp = (0.08f + (worldX * 0.0012f).coerceAtMost(0.14f))
    return 0.68f + sin(worldX * 0.42f) * amp + sin(worldX * 0.18f + 1.2f) * amp * 0.7f
  }

  fun terrainSlope(worldX: Float): Float {
    val eps = 0.15f
    return (terrainY(worldX + eps) - terrainY(worldX - eps)) / (2f * eps)
  }

  fun step(dt: Float): Boolean {
    if (fuel <= 0f && abs(vx) < 0.3f) return true
    if (gasHeld && fuel > 0f) { vx += 5.4f * dt; fuel -= 3.6f * dt }
    else if (brakeHeld && fuel > 0f) { vx -= 4.8f * dt; fuel -= 2.2f * dt }
    vx = (vx * (1f - 0.55f * dt)).coerceIn(-3.5f, 11.5f)
    dist += vx * dt
    if (dist < 0f) { dist = 0f; vx = 0f }

    if (dist >= nextFuelAt) {
      fuel = 100f
      coins += 25
      nextFuelAt += 28f
    }

    val groundY = terrainY(dist)
    val slopeAng = atan(terrainSlope(dist)) * (180f / PI.toFloat()) * 1.4f
    vy += 0.92f * dt
    y += vy * dt

    if (y >= groundY - 0.055f) {
      y = groundY - 0.055f
      if (vy > 0f) vy = 0f
      // Check bad roof landing
      val normalizedAngle = (((angle % 360f) + 540f) % 360f) - 180f
      if (abs(normalizedAngle) > 108f) return true
      angle += (slopeAng - angle) * (1f - kotlin.math.exp(-14f * dt))
      angVel = 0f
      airAngleAccum = 0f
    } else {
      // Mid-air pitch control for flips!
      if (gasHeld) angVel -= 220f * dt
      if (brakeHeld) angVel += 220f * dt
      angVel = angVel.coerceIn(-290f, 290f)
      val dAng = angVel * dt
      angle += dAng
      airAngleAccum += abs(dAng)
      if (airAngleAccum >= 320f) {
        flips++; coins += 100; airAngleAccum = 0f
      }
    }
    return false
  }
}

@Composable
fun HillClimbGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var state by remember { mutableStateOf(HillClimbState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFFACC15)
  val c2 = Color(0xFFFB923C)
  val bg = Color(0xFF0C1829)

  fun start(unused: SuiteMode) {
    state = HillClimbState(); screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val dead = state.step(dt)
    tick++
    if (dead) {
      val score = (state.dist * 10f).toInt() + state.coins
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.HILL_CLIMB,
        winnerIsP1 = true,
        isTwoPlayer = false,
        isSoloOrCoop = true,
        p1Score = score,
        modeTag = "RALLY",
        detail = "${state.dist.toInt()}m · ${state.flips} flips",
      )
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
      game = ArcadeGame.HILL_CLIMB,
      title = "HILL CLIMB RALLY",
      subtitle = "Physics Hills · Mid-Air Flips · Fuel Refills",
      bgTop = bg,
      bgBottom = Color(0xFF172D4D),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO DISTANCE RALLY", "Climb steep neon hills, grab auto fuel refills & land flips!", "START RALLY", c1, Icons.Filled.Terrain),
        ),
      rules =
        listOf(
          "Hold GAS to accelerate up hills and pitch backward in mid-air for backflips.",
          "Hold BRAKE to slow down crests and level your wheels before landing.",
          "Land on your roof or run out of fuel and the run ends!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "DIST",
        leftValue = "${state.dist.toInt()}m",
        leftColor = c1,
        centerTop = "FLIPS ${state.flips}",
        centerBottom = "SCORE ${(state.dist * 10f).toInt() + state.coins}",
        rightLabel = "FUEL",
        rightValue = "${state.fuel.toInt()}%",
        rightColor = if (state.fuel < 25f) Color(0xFFEF4444) else Color(0xFF34D399),
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF1E3A5F), Color(0xFF0A1424))))
          .border(2.dp, c1.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width; val h = size.height
          val camX = state.dist - 2.6f
          drawRect(Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD), Color(0xFFFEF3C7))))
          with(com.example.suite.coop.CoopArtKit) {
            drawCloud(Offset(w * 0.22f, h * 0.16f), 0.78f, 0.78f)
            drawCloud(Offset(w * 0.76f, h * 0.24f), 0.65f, 0.68f)
          }
          // Distant mountain silhouette
          val mt = Path().apply {
            moveTo(0f, h)
            for (i in 0..16) {
              val fx = i / 16f
              lineTo(fx * w, h * (0.56f + 0.08f * kotlin.math.sin(fx * 6f + state.dist * 0.08f)))
            }
            lineTo(w, h); close()
          }
          drawPath(mt, Color(0xFF0F766E).copy(alpha = 0.25f))
          // Foreground terrain + bright grass rim
          val path = Path().apply {
            moveTo(0f, h)
            val samples = 60
            for (i in 0..samples) {
              val wx = camX + (i / samples.toFloat()) * 14f
              lineTo((i / samples.toFloat()) * w, state.terrainY(wx) * h)
            }
            lineTo(w, h); close()
          }
          val grassLine = Path().apply {
            for (i in 0..60) {
              val wx = camX + (i / 60f) * 14f
              val p = Offset((i / 60f) * w, state.terrainY(wx) * h)
              if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
          }
          drawPath(path, Brush.verticalGradient(listOf(Color(0xFF92400E), Color(0xFF78350F), Color(0xFF451A03))))
          drawPath(grassLine, Color(0xFF22C55E), style = Stroke(14f))
          // Upcoming Fuel Can
          val fuelScreenX = ((state.nextFuelAt - camX) / 14f) * w
          if (fuelScreenX in -20f..(w + 20f)) {
            val fy = state.terrainY(state.nextFuelAt) * h - 22f
            drawRoundRect(Color(0xFFEF4444), Offset(fuelScreenX - 13f, fy - 18f), Size(26f, 34f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF991B1B), Offset(fuelScreenX - 6f, fy - 24f), Size(12f, 8f), CornerRadius(2f, 2f))
            drawRect(Color.White, Offset(fuelScreenX - 7f, fy - 5f), Size(14f, 6f))
          }
          // Shaded Rally Buggy
          val carX = ((state.dist - camX) / 14f) * w
          val carY = state.y * h
          rotate(degrees = state.angle, pivot = Offset(carX, carY)) {
            drawRoundRect(Brush.verticalGradient(listOf(Color(0xFFFEF08A), c2, Color(0xFFD97706))), Offset(carX - 32f, carY - 24f), Size(64f, 26f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFBAE6FD), Offset(carX - 15f, carY - 36f), Size(30f, 16f), CornerRadius(6f, 6f))
            drawCircle(Color(0xFF0F172A), 15f, Offset(carX - 20f, carY + 6f))
            drawCircle(Color(0xFFCBD5E1), 6f, Offset(carX - 20f, carY + 6f))
            drawCircle(Color(0xFF0F172A), 15f, Offset(carX + 20f, carY + 6f))
            drawCircle(Color(0xFFCBD5E1), 6f, Offset(carX + 20f, carY + 6f))
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PedalPad("BRAKE", Color(0xFFEF4444), Modifier.weight(1f)) { state.brakeHeld = it }
        PedalPad("GAS", Color(0xFF34D399), Modifier.weight(1f)) { state.gasHeld = it }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("HILL CLIMB", c1, Color(0xFF172D4D), { screen = MatchScreen.PLAYING }, { start(SuiteMode.SOLO) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      val score = (state.dist * 10f).toInt() + state.coins
      SuiteResultOverlay(
        game = ArcadeGame.HILL_CLIMB,
        headline = if (state.fuel <= 0f) "OUT OF FUEL!" else "FLIPPED OVER!",
        summary = "${state.dist.toInt()}m · ${state.flips} Flips",
        accent = c1,
        bgColor = Color(0xFF172D4D),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(SuiteMode.SOLO) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun PedalPad(label: String, color: Color, modifier: Modifier, onHold: (Boolean) -> Unit) {
  Box(
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .background(color.copy(alpha = 0.25f))
      .border(2.dp, color, RoundedCornerShape(16.dp))
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            val ev = awaitPointerEvent()
            onHold(ev.changes.any { it.pressed })
            ev.changes.forEach { it.consume() }
          }
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
  }
}
