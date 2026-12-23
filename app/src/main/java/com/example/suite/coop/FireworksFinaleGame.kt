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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.random.Random

private class Rocket(val x: Float, var y: Float, val targetY: Float, val color: Color)
private class SparkBurst(val x: Float, val y: Float, var age: Float = 0f, val color: Color)

private class FireworksState {
  var ringX = 0.5f
  var ringY = 0.30f
  var timeLeft = 45f
  var score = 0
  var combos = 0
  var leftCd = 0f
  var rightCd = 0f
  val rockets = mutableListOf<Rocket>()
  val bursts = mutableListOf<SparkBurst>()

  fun launch(isLeft: Boolean) {
    if (isLeft && leftCd > 0f) return
    if (!isLeft && rightCd > 0f) return
    val rx = if (isLeft) 0.28f else 0.72f
    val col = if (isLeft) Color(0xFF38BDF8) else Color(0xFFF472B6)
    rockets.add(Rocket(rx, 0.92f, ringY, col))
    if (isLeft) leftCd = 0.35f else rightCd = 0.35f
  }

  fun step(dt: Float): Boolean {
    timeLeft -= dt
    if (leftCd > 0f) leftCd -= dt
    if (rightCd > 0f) rightCd -= dt

    val rIter = rockets.iterator()
    while (rIter.hasNext()) {
      val r = rIter.next()
      r.y -= 1.05f * dt
      if (r.y <= r.targetY) {
        bursts.add(SparkBurst(r.x, r.y, 0f, r.color))
        val bothInSky = bursts.count { it.age < 0.45f } >= 2
        if (bothInSky) {
          score += 200
          combos++
          bursts.add(SparkBurst(0.5f, ringY, 0f, Color(0xFFFACC15)))
        } else {
          score += 40
        }
        rIter.remove()
      }
    }
    val bIter = bursts.iterator()
    while (bIter.hasNext()) {
      val b = bIter.next()
      b.age += dt
      if (b.age > 0.85f) bIter.remove()
    }
    return timeLeft <= 0f
  }
}

@Composable
fun FireworksFinaleGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(FireworksState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFF472B6)
  val gold = Color(0xFFFACC15)
  val bg = Color(0xFF07061C)

  fun start(m: SuiteMode) {
    mode = m
    state = FireworksState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.FIREWORKS_FINALE, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.combos} COMBOS")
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
      game = ArcadeGame.FIREWORKS_FINALE,
      title = "FIREWORKS FINALE",
      subtitle = "Launch Together! 3… 2… 1… BOOM!",
      bgTop = bg,
      bgBottom = Color(0xFF1E1B4B),
      primaryAccent = gold,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P FINALE SHOW", "Count down 1-2-3 and press your buttons AT THE SAME TIME!", "LAUNCH TOGETHER", gold, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO PYRO", "Time twin launches with both thumbs for golden bursts.", "PLAY SOLO", c1, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Launch a rocket anytime for +40 points.",
          "If BOTH kids blast rockets at the SAME time, trigger a +200 GOLDEN FINALE BURST!",
          "Light up the night sky before the 45-second show ends!",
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
        leftColor = gold,
        centerTop = "COMBOS ${state.combos}",
        centerBottom = "TAP TOGETHER!",
        rightLabel = "TIME",
        rightValue = "${state.timeLeft.toInt().coerceAtLeast(0)}s",
        rightColor = c2,
        accentBorder = gold,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.dp, gold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          // Deep festival night sky
          drawRect(Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF4C1D95))))
          // Twinkling star field
          with(CoopArtKit) {
            for (i in 0 until 24) {
              val sx = ((i * 73) % 97) / 97f * w
              val sy = ((i * 41) % 62) / 100f * h
              val tw = 0.35f + 0.65f * ((sin(state.timeLeft * 3.5f + i) + 1f) * 0.5f)
              if (i % 5 == 0) {
                drawStarSparkle(Offset(sx, sy), 9f * tw + 2f, Color(0xFFFEF08A).copy(alpha = tw))
              } else {
                drawCircle(Color.White.copy(alpha = tw * 0.8f), 2.5f + tw * 1.6f, Offset(sx, sy))
              }
            }
          }
          // Glowing target altitude band
          drawRect(Brush.verticalGradient(listOf(Color.Transparent, gold.copy(alpha = 0.16f), Color.Transparent)), Offset(0f, state.ringY * h - 26f), androidx.compose.ui.geometry.Size(w, 52f))
          drawLine(gold.copy(alpha = 0.65f), Offset(0f, state.ringY * h), Offset(w, state.ringY * h), 3.5f)
          // Silhouetted park castle & Ferris wheel horizon
          val groundY = h * 0.90f
          drawRect(Color(0xFF09051A), Offset(0f, groundY), androidx.compose.ui.geometry.Size(w, h - groundY))
          // Center castle spires
          drawRect(Color(0xFF0F0A2B), Offset(w * 0.42f, groundY - h * 0.12f), androidx.compose.ui.geometry.Size(w * 0.16f, h * 0.12f))
          listOf(0.42f, 0.50f, 0.58f).forEachIndexed { idx, fx ->
            val spH = if (idx == 1) h * 0.22f else h * 0.15f
            val p = androidx.compose.ui.graphics.Path().apply {
              moveTo(w * fx - 18f, groundY - h * 0.08f)
              lineTo(w * fx, groundY - spH)
              lineTo(w * fx + 18f, groundY - h * 0.08f)
              close()
            }
            drawPath(p, Color(0xFF17103D))
            drawCircle(gold.copy(alpha = 0.85f), 4f, Offset(w * fx, groundY - spH))
          }
          // Park Ferris wheel left
          val fwC = Offset(w * 0.16f, groundY - h * 0.10f)
          val fwR = (w * 0.085f).coerceIn(24f, 52f)
          drawCircle(c1.copy(alpha = 0.45f), fwR, fwC, style = Stroke(3.5f))
          for (i in 0 until 8) {
            val a = Math.toRadians((i * 45f + state.timeLeft * -22f).toDouble())
            val p = Offset(fwC.x + (cos(a) * fwR).toFloat(), fwC.y + (sin(a) * fwR).toFloat())
            drawLine(c1.copy(alpha = 0.25f), fwC, p, 2f)
            drawCircle(Color(0xFFFEF08A).copy(alpha = 0.8f), 3.5f, p)
          }
          // Launch cannon bases
          listOf(0.28f to c1, 0.72f to c2).forEach { (rx, col) ->
            drawRoundRect(col, Offset(w * rx - 18f, groundY - 22f), androidx.compose.ui.geometry.Size(36f, 26f), androidx.compose.ui.geometry.CornerRadius(8f))
            drawCircle(Color.White.copy(alpha = 0.85f), 6f, Offset(w * rx, groundY - 24f))
          }
          // Streaking Rockets with bright tails
          state.rockets.forEach { r ->
            val rx = r.x * w
            val ry = r.y * h
            drawLine(Brush.verticalGradient(listOf(r.color, gold.copy(alpha = 0.7f), Color.Transparent), startY = ry, endY = ry + 64f), Offset(rx, ry), Offset(rx, ry + 64f), 8f, androidx.compose.ui.graphics.StrokeCap.Round)
            drawCircle(Color.White, 10f, Offset(rx, ry))
            drawCircle(r.color, 6f, Offset(rx, ry))
          }
          // App Store Firework Bursts
          with(CoopArtKit) {
            state.bursts.forEach { b ->
              val p = (b.age / 0.85f).coerceIn(0f, 1f)
              drawFireworkBurstArt(Offset(b.x * w, b.y * h), w * 0.34f, b.color, p)
            }
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(84.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CoopThumbButton("🎆 LAUNCH\n(KID 1)", c1, Modifier.weight(1f)) { state.launch(true) }
        CoopThumbButton("🎆 LAUNCH\n(KID 2)", c2, Modifier.weight(1f)) { state.launch(false) }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("FIREWORKS", gold, Color(0xFF1E1B4B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.FIREWORKS_FINALE,
        headline = "GRAND FINALE!",
        summary = "Pulled off ${state.combos} synchronized golden bursts!",
        accent = gold,
        bgColor = Color(0xFF1E1B4B),
        primaryStatLabel = "SHOW SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
