package com.example.suite.arcade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import kotlin.math.hypot
import kotlin.random.Random

private class CentipedeSeg(var x: Float, var y: Float, var dir: Float)
private class Mushroom(val x: Float, val y: Float, var hp: Int = 3)
private class BugShot(var x: Float, var y: Float)

private class CentipedeState {
  var shipX = 0.5f
  var shipY = 0.90f
  var lives = 3
  var wave = 1
  var score = 0
  var fireCd = 0f
  val segments = mutableListOf<CentipedeSeg>()
  val mushrooms = mutableListOf<Mushroom>()
  val shots = mutableListOf<BugShot>()
  var spiderX = -0.1f
  var spiderY = 0.72f
  var spiderVx = 0.24f
  var spiderActive = false

  init {
    setupMushrooms()
    spawnWave()
  }

  private fun setupMushrooms() {
    mushrooms.clear()
    repeat(18) {
      mushrooms.add(Mushroom(Random.nextFloat() * 0.84f + 0.08f, Random.nextFloat() * 0.62f + 0.14f, 3))
    }
  }

  private fun spawnWave() {
    segments.clear()
    val count = 8 + wave * 2
    for (i in 0 until count) {
      segments.add(CentipedeSeg(0.12f + i * 0.055f, 0.08f, 1f))
    }
  }

  // Returns true on game over
  fun step(dt: Float): Boolean {
    fireCd -= dt
    if (fireCd <= 0f) {
      shots.add(BugShot(shipX, shipY - 0.03f))
      fireCd = 0.17f
    }

    // Shots
    val sIter = shots.iterator()
    while (sIter.hasNext()) {
      val s = sIter.next()
      s.y -= 1.15f * dt
      if (s.y < 0f) {
        sIter.remove()
        continue
      }
      var hit = false
      val mIter = mushrooms.iterator()
      while (mIter.hasNext()) {
        val m = mIter.next()
        if (hypot(s.x - m.x, s.y - m.y) < 0.036f) {
          m.hp--
          score += 5
          if (m.hp <= 0) mIter.remove()
          hit = true
          break
        }
      }
      if (!hit && spiderActive && hypot(s.x - spiderX, s.y - spiderY) < 0.05f) {
        score += 300
        spiderActive = false
        hit = true
      }
      if (!hit) {
        val segIter = segments.iterator()
        while (segIter.hasNext()) {
          val seg = segIter.next()
          if (hypot(s.x - seg.x, s.y - seg.y) < 0.036f) {
            score += 40 * wave
            mushrooms.add(Mushroom(seg.x, seg.y, 2))
            segIter.remove()
            hit = true
            break
          }
        }
      }
      if (hit) sIter.remove()
    }

    // Segments
    val segSpeed = (0.28f + wave * 0.045f).coerceAtMost(0.62f)
    segments.forEach { seg ->
      seg.x += seg.dir * segSpeed * dt
      val hitMush = mushrooms.any { abs(it.y - seg.y) < 0.032f && abs(it.x - seg.x) < 0.034f }
      if (seg.x < 0.04f || seg.x > 0.96f || hitMush) {
        seg.dir = -seg.dir
        seg.x = seg.x.coerceIn(0.05f, 0.95f)
        seg.y += 0.045f
      }
      if (hypot(seg.x - shipX, seg.y - shipY) < 0.05f || seg.y > 0.94f) {
        lives--
        if (lives <= 0) return true
        seg.y = 0.08f
        if (lives > 0 && segments.size > 0 && seg.y > 0.85f) {
          seg.y = 0.08f
        }
      }
    }

    // Spider
    if (!spiderActive && Random.nextFloat() < 0.008f) {
      spiderActive = true
      spiderX = -0.05f
      spiderY = Random.nextFloat() * 0.25f + 0.62f
      spiderVx = 0.26f
    } else if (spiderActive) {
      spiderX += spiderVx * dt
      if (spiderX > 1.06f) spiderActive = false
      if (hypot(spiderX - shipX, spiderY - shipY) < 0.05f) {
        lives--
        spiderActive = false
        if (lives <= 0) return true
      }
    }

    if (segments.isEmpty()) {
      wave++
      score += 200
      spawnWave()
    }
    return false
  }
}

@Composable
fun CentipedeGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var state by remember { mutableStateOf(CentipedeState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF4ADE80)
  val c2 = Color(0xFFEC4899)
  val bg = Color(0xFF060B06)

  fun start(ignored: SuiteMode = SuiteMode.SOLO) {
    state = CentipedeState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.CENTIPEDE,
        winnerIsP1 = null,
        isTwoPlayer = false,
        isSoloOrCoop = true,
        p1Score = state.score,
        modeTag = "SOLO",
        detail = "WAVE ${state.wave}",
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
      game = ArcadeGame.CENTIPEDE,
      title = "CENTIPEDE BLASTER",
      subtitle = "Classic Bug Shooter · Splitting Chains & Spider Bonus",
      bgTop = bg,
      bgBottom = Color(0xFF142111),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes = listOf(SuiteModeOption(SuiteMode.SOLO, "ARCADE WAVE", "Auto-fire blaster with full drag steering across the garden.", "PLAY ARCADE", c1, Icons.Filled.Person)),
      rules =
        listOf(
          "Drag your finger anywhere on the field to steer the blaster ship.",
          "Blasted centipede segments turn into mushrooms and drop downward faster.",
          "Hit the darting magenta spider for a +300 bonus!",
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
        centerTop = "WAVE ${state.wave}",
        centerBottom = "BUGS ${state.segments.size}",
        rightLabel = "LIVES",
        rightValue = "♥".repeat(state.lives.coerceAtLeast(0)),
        rightColor = Color(0xFFEF4444),
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF030703))
          .border(2.dp, c1.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
          .pointerInput(screen) {
            detectDragGestures { change, _ ->
              change.consume()
              state.shipX = (change.position.x / size.width).coerceIn(0.05f, 0.95f)
              state.shipY = (change.position.y / size.height).coerceIn(0.76f, 0.95f)
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF052E16), Color(0xFF14532D), Color(0xFF052E16))))
          // Spotted mushrooms
          state.mushrooms.forEach { m ->
            val mx = m.x * w; val my = m.y * h
            val col = when (m.hp) { 3 -> Color(0xFFEF4444); 2 -> Color(0xFFF59E0B); else -> Color(0xFFD97706) }
            drawRect(Color(0xFFFEF3C7), Offset(mx - 6f, my + 2f), androidx.compose.ui.geometry.Size(12f, 14f))
            drawArc(col, 180f, 180f, true, Offset(mx - w * 0.03f, my - w * 0.025f), androidx.compose.ui.geometry.Size(w * 0.06f, w * 0.05f))
            drawCircle(Color.White.copy(alpha = 0.8f), 4f, Offset(mx - 8f, my - 6f))
            drawCircle(Color.White.copy(alpha = 0.8f), 3f, Offset(mx + 9f, my - 4f))
          }
          // Centipede segments
          with(com.example.suite.SuiteArtKit) {
            state.segments.forEachIndexed { idx, seg ->
              val sx = seg.x * w; val sy = seg.y * h
              drawGlossyOrb(Offset(sx, sy), w * 0.028f, if (idx == 0) Color(0xFFFDE047) else c1)
              drawCircle(Color(0xFF0F172A), w * 0.009f, Offset(sx - 6f, sy - 4f))
              drawCircle(Color(0xFF0F172A), w * 0.009f, Offset(sx + 6f, sy - 4f))
            }
          }
          // Leggy Spider
          if (state.spiderActive) {
            val spx = state.spiderX * w; val spy = state.spiderY * h
            listOf(-18f to -10f, -20f to 6f, 18f to -10f, 20f to 6f).forEach { (dx, dy) ->
              drawLine(c2, Offset(spx, spy), Offset(spx + dx, spy + dy), 4f)
            }
            with(com.example.suite.SuiteArtKit) { drawGlossyOrb(Offset(spx, spy), w * 0.032f, c2) }
          }
          // Laser Shots
          state.shots.forEach { s ->
            drawLine(Color(0xFFFDE047).copy(alpha = 0.45f), Offset(s.x * w, s.y * h), Offset(s.x * w, (s.y + 0.032f) * h), 10f)
            drawLine(Color.White, Offset(s.x * w, s.y * h), Offset(s.x * w, (s.y + 0.028f) * h), 4f)
          }
          // Starfighter Ship
          val px = state.shipX * w; val py = state.shipY * h
          val ship = androidx.compose.ui.graphics.Path().apply {
            moveTo(px, py - w * 0.042f)
            lineTo(px - w * 0.034f, py + w * 0.028f)
            lineTo(px, py + w * 0.012f)
            lineTo(px + w * 0.034f, py + w * 0.028f)
            close()
          }
          drawPath(ship, Color(0xFF38BDF8))
          drawCircle(Color(0xFFFEF08A), w * 0.012f, Offset(px, py - w * 0.008f))
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("CENTIPEDE", c1, Color(0xFF142111), { screen = MatchScreen.PLAYING }, { start() }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.CENTIPEDE,
        headline = "GARDEN OVERRUN",
        summary = "Cleared up to Wave ${state.wave}",
        accent = c1,
        bgColor = Color(0xFF142111),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start() },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
