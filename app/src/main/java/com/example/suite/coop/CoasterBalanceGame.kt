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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.cos
import kotlin.math.sin

private class CoasterState {
  var dist = 0f
  var speed = 1.6f
  var tilt = 0f
  var tiltVel = 0f
  var brakeHeld = false
  var boostHeld = false
  var score = 0
  var elapsed = 0f

  fun trackY(d: Float): Float = 0.62f + 0.14f * sin(d * 0.9f) + 0.06f * sin(d * 2.1f)
  fun slope(d: Float): Float = 0.14f * 0.9f * cos(d * 0.9f) + 0.06f * 2.1f * cos(d * 2.1f)

  fun step(dt: Float): Boolean {
    elapsed += dt
    val targetSpd = when {
      boostHeld && !brakeHeld -> 3.6f
      brakeHeld && !boostHeld -> 0.95f
      else -> 2.1f
    }
    speed += (targetSpd - speed) * 2.2f * dt
    dist += speed * dt
    score = (dist * 25).toInt()

    val sl = slope(dist)
    // Physics: going too fast over crests whips tilt
    val whip = -sl * speed * 1.45f
    tiltVel += (whip + (if (brakeHeld) -1.9f else 0f) + (if (boostHeld) 1.9f else 0f) - tilt * 2.4f) * dt
    tiltVel *= (1f - 1.8f * dt).coerceAtLeast(0.7f)
    tilt += tiltVel * dt
    return kotlin.math.abs(tilt) >= 1.15f
  }
}

@Composable
fun CoasterBalanceGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(CoasterState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFEF4444)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF1E1030)

  fun start(m: SuiteMode) {
    mode = m
    state = CoasterState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val crash = state.step(dt)
    tick++
    if (crash) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.COASTER_BALANCE, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.dist.toInt()}m")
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
      game = ArcadeGame.COASTER_BALANCE,
      title = "COASTER BALANCE",
      subtitle = "Brake + Boost Together · Ride the Wild Hills!",
      bgTop = bg,
      bgBottom = Color(0xFF4C1D95),
      primaryAccent = c2,
      secondaryAccent = c1,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP CART", "Kid 1 holds BRAKE (back lean), Kid 2 holds BOOST (forward lean)!", "RIDE TOGETHER", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO RIDER", "Balance the coaster cart over towering sunset hills.", "PLAY SOLO", c1, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Hold BRAKE to slow down and lean backward on big drops.",
          "Hold BOOST to blast up hills and lean forward!",
          "Keep the cart from tipping too far sideways to rack up massive distance!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "TICKETS",
        leftValue = "${state.score}",
        leftColor = c2,
        centerTop = "${state.dist.toInt()}m",
        centerBottom = "BALANCE CART!",
        rightLabel = "SPEED",
        rightValue = "${(state.speed * 20).toInt()}",
        rightColor = c1,
        accentBorder = c2,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.dp, c2.copy(alpha = 0.6f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          // Golden-hour amusement park sky
          drawRect(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF7E22CE), Color(0xFFEC4899), Color(0xFFF59E0B), Color(0xFFFEF08A))))
          // Glowing sunset sun
          val sunC = Offset(w * 0.78f, h * 0.34f)
          drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF9C3), Color(0xFFFDE047).copy(alpha = 0.65f), Color.Transparent), sunC, w * 0.34f), w * 0.34f, sunC)
          drawCircle(Color(0xFFFEF9C3), w * 0.095f, sunC)
          with(CoopArtKit) {
            val cloudDrift = (state.dist * 18f) % (w + 180f)
            drawCloud(Offset(w - cloudDrift + 90f, h * 0.16f), 0.95f, 0.42f)
            drawCloud(Offset(w - ((cloudDrift + w * 0.52f) % (w + 180f)) + 90f, h * 0.25f), 0.7f, 0.32f)
          }
          // Distant park hill silhouette + Ferris wheel
          val hillPath = Path().apply {
            moveTo(0f, h)
            for (i in 0..24) {
              val fx = i / 24f
              val hy = h * (0.76f + 0.07f * sin(fx * 5f + state.dist * 0.22f))
              lineTo(fx * w, hy)
            }
            lineTo(w, h)
            close()
          }
          drawPath(hillPath, Color(0xFF3B0764).copy(alpha = 0.55f))
          // Distant Ferris wheel
          val fwCenter = Offset(w * 0.80f - ((state.dist * 14f) % (w * 1.4f)) + w * 0.2f, h * 0.64f)
          drawCircle(Color(0xFF581C87).copy(alpha = 0.65f), w * 0.11f, fwCenter, style = Stroke(4f))
          for (i in 0 until 8) {
            val a = Math.toRadians((i * 45f + state.elapsed * 18f).toDouble())
            val pt = Offset(fwCenter.x + (cos(a) * w * 0.11f).toFloat(), fwCenter.y + (sin(a) * w * 0.11f).toFloat())
            drawLine(Color(0xFF581C87).copy(alpha = 0.5f), fwCenter, pt, 2.5f)
            drawCircle(Color(0xFFFDE047).copy(alpha = 0.7f), 5f, pt)
          }
          // Wooden coaster trestle support struts
          val stride = 12
          for (i in 0..stride) {
            val fx = i / stride.toFloat()
            val d = state.dist + (fx - 0.3f) * 6f
            val px = fx * w
            val py = state.trackY(d) * h
            drawLine(Color(0xFF451A03).copy(alpha = 0.78f), Offset(px, py + 8f), Offset(px, h), 8f)
            if (i < stride) {
              val nfx = (i + 1) / stride.toFloat()
              val npy = state.trackY(state.dist + (nfx - 0.3f) * 6f) * h
              drawLine(Color(0xFF78350F).copy(alpha = 0.55f), Offset(px, py + 38f), Offset(nfx * w, npy + 78f), 4f)
              drawLine(Color(0xFF78350F).copy(alpha = 0.55f), Offset(px, py + 78f), Offset(nfx * w, npy + 38f), 4f)
            }
          }
          // Rolling steel & wood track
          val path = Path()
          for (i in 0..48) {
            val fx = i / 48f
            val d = state.dist + (fx - 0.3f) * 6f
            val py = state.trackY(d) * h
            if (i == 0) path.moveTo(fx * w, py) else path.lineTo(fx * w, py)
          }
          drawPath(path, Color(0xFF451A03), style = Stroke(26f))
          drawPath(path, Color(0xFF1E293B), style = Stroke(18f))
          drawPath(path, Brush.horizontalGradient(listOf(Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFFDE047))), style = Stroke(7f))
          // Tilt safety arc meter at top center
          val gaugeCenter = Offset(w * 0.5f, h * 0.11f)
          val gRad = (w * 0.11f).coerceIn(36f, 68f)
          drawArc(Color.Black.copy(alpha = 0.35f), 200f, 140f, false, Offset(gaugeCenter.x - gRad, gaugeCenter.y - gRad * 0.5f), Size(gRad * 2f, gRad * 2f), style = Stroke(12f))
          drawArc(Color(0xFF4ADE80), 240f, 60f, false, Offset(gaugeCenter.x - gRad, gaugeCenter.y - gRad * 0.5f), Size(gRad * 2f, gRad * 2f), style = Stroke(8f))
          val deg = Math.toDegrees(state.tilt.toDouble()).toFloat()
          val needleColor = if (kotlin.math.abs(state.tilt) > 0.78f) Color(0xFFEF4444) else Color.White
          val nAng = Math.toRadians((-90f + deg * 0.75f).toDouble())
          drawLine(needleColor, Offset(gaugeCenter.x, gaugeCenter.y + gRad * 0.5f), Offset(gaugeCenter.x + (cos(nAng) * gRad * 0.9f).toFloat(), gaugeCenter.y + gRad * 0.5f + (sin(nAng) * gRad * 0.9f).toFloat()), 6f, androidx.compose.ui.graphics.StrokeCap.Round)
          // Glossy App Store Coaster Cart
          val cx = w * 0.30f
          val cy = state.trackY(state.dist) * h - 18f
          with(CoopArtKit) {
            drawCoasterCart(Offset(cx, cy), (w * 0.00145f).coerceIn(0.85f, 1.55f), deg)
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(84.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HoldCoopButton("◀ BRAKE\n(KID 1)", c1, Modifier.weight(1f)) { state.brakeHeld = it }
        HoldCoopButton("BOOST ▶\n(KID 2)", c2, Modifier.weight(1f)) { state.boostHeld = it }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("COASTER", c2, Color(0xFF4C1D95), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.COASTER_BALANCE,
        headline = "WHOA — LOOPED OUT!",
        summary = "Rode ${state.dist.toInt()} meters on the mega coaster!",
        accent = c2,
        bgColor = Color(0xFF4C1D95),
        primaryStatLabel = "TICKETS WON",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
