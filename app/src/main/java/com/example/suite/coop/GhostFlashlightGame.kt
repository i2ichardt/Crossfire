package com.example.suite.coop

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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

private class SillyGhost(var x: Float, var y: Float, val vx: Float, val vy: Float, val color: Color)

private class GhostTagState {
  var lightX = 0.5f
  var lightY = 0.5f
  var timeLeft = 45f
  var score = 0
  var caught = 0
  val ghosts = mutableListOf<SillyGhost>()

  init {
    repeat(4) { spawnGhost() }
  }

  private fun spawnGhost() {
    val col = listOf(Color(0xFFBAE6FD), Color(0xFFFBCFE8), Color(0xFFBBF7D0), Color(0xFFFEF08A)).random()
    ghosts.add(
      SillyGhost(
        Random.nextFloat() * 0.78f + 0.11f,
        Random.nextFloat() * 0.74f + 0.13f,
        (Random.nextFloat() - 0.5f) * 0.18f,
        (Random.nextFloat() - 0.5f) * 0.16f,
        col,
      ),
    )
  }

  fun tap(nx: Float, ny: Float) {
    val iter = ghosts.iterator()
    while (iter.hasNext()) {
      val g = iter.next()
      val inBeam = hypot(g.x - lightX, g.y - lightY) < 0.24f
      if (inBeam && hypot(g.x - nx, g.y - ny) < 0.12f) {
        caught++
        score += 100
        iter.remove()
        spawnGhost()
        return
      }
    }
  }

  fun step(dt: Float): Boolean {
    timeLeft -= dt
    ghosts.forEach { g ->
      g.x += g.vx * dt
      g.y += g.vy * dt
      if (g.x < 0.08f || g.x > 0.92f) g.x = g.x.coerceIn(0.08f, 0.92f)
      if (g.y < 0.08f || g.y > 0.92f) g.y = g.y.coerceIn(0.08f, 0.92f)
    }
    return timeLeft <= 0f
  }
}

@Composable
fun GhostFlashlightGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(GhostTagState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFFDE047)
  val c2 = Color(0xFFA855F7)
  val bg = Color(0xFF0A0618)

  fun start(m: SuiteMode) {
    mode = m
    state = GhostTagState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.GHOST_FLASHLIGHT, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.caught} GHOSTS")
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
      game = ArcadeGame.GHOST_FLASHLIGHT,
      title = "FLASHLIGHT GHOSTS",
      subtitle = "Cute Haunted House · Shine the Beam & Scoop!",
      bgTop = bg,
      bgBottom = Color(0xFF2E1065),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P GHOST SQUAD", "Kid 1 drags the flashlight! Kid 2 taps revealed silly ghosts!", "HUNT TOGETHER", c1, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO SCOUT", "Sweep the beam and tap glowing ghosts before time runs out!", "PLAY SOLO", c2, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Drag to shine the golden flashlight across the spooky mansion!",
          "Cute ghosts pop into view inside the beam — tap them to scoop for +100!",
          "Catch as many silly ghosts as you can in 45 seconds!",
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
        centerTop = "GHOSTS ${state.caught}",
        centerBottom = "DRAG LIGHT · TAP!",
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
          .background(Color(0xFF03020A))
          .border(2.dp, c2.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
          .pointerInput(screen) {
            detectDragGestures { change, _ ->
              change.consume()
              state.lightX = (change.position.x / size.width).coerceIn(0.05f, 0.95f)
              state.lightY = (change.position.y / size.height).coerceIn(0.05f, 0.95f)
            }
          }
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
          val lx = state.lightX * w
          val ly = state.lightY * h
          val beamR = w * 0.30f
          // Cozy storybook haunted mansion wallpaper
          drawRect(Brush.verticalGradient(listOf(Color(0xFF0F0720), Color(0xFF1E103A), Color(0xFF090414))))
          val stripeW = w / 10f
          for (i in 0 until 10 step 2) {
            drawRect(Color(0xFF3B0764).copy(alpha = 0.22f), Offset(i * stripeW, 0f), androidx.compose.ui.geometry.Size(stripeW, h))
          }
          // Glowing moonlight arched window
          val winW = w * 0.26f
          val winH = h * 0.20f
          val winX = (w - winW) * 0.5f
          val winY = h * 0.08f
          drawRoundRect(Color(0xFF38BDF8).copy(alpha = 0.14f), Offset(winX, winY), androidx.compose.ui.geometry.Size(winW, winH), androidx.compose.ui.geometry.CornerRadius(winW * 0.5f, winW * 0.5f))
          drawCircle(Color(0xFFFEF9C3).copy(alpha = 0.28f), winW * 0.16f, Offset(winX + winW * 0.65f, winY + winH * 0.35f))
          drawLine(Color(0xFF090414), Offset(winX + winW * 0.5f, winY), Offset(winX + winW * 0.5f, winY + winH), 5f)
          drawLine(Color(0xFF090414), Offset(winX, winY + winH * 0.55f), Offset(winX + winW, winY + winH * 0.55f), 5f)
          // Subtle corner cobwebs
          for (r in 1..3) {
            val rad = r * 28f
            drawArc(Color.White.copy(alpha = 0.12f), 0f, 90f, false, Offset(-rad, -rad), androidx.compose.ui.geometry.Size(rad * 2f, rad * 2f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
            drawArc(Color.White.copy(alpha = 0.12f), 90f, 90f, false, Offset(w - rad, -rad), androidx.compose.ui.geometry.Size(rad * 2f, rad * 2f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
          }
          // Wooden floorboard base
          val floorY = h * 0.87f
          drawRect(Color(0xFF1A0E2B), Offset(0f, floorY), androidx.compose.ui.geometry.Size(w, h - floorY))
          drawLine(Color(0xFF581C87).copy(alpha = 0.4f), Offset(0f, floorY), Offset(w, floorY), 4f)
          // Warm golden flashlight glow + crisp outer ring
          drawCircle(
            Brush.radialGradient(
              listOf(Color(0xFFFEF9C3).copy(alpha = 0.52f), c1.copy(alpha = 0.28f), c1.copy(alpha = 0.08f), Color.Transparent),
              center = Offset(lx, ly),
              radius = beamR,
            ),
            radius = beamR,
            center = Offset(lx, ly),
          )
          drawCircle(c1.copy(alpha = 0.35f), beamR * 0.72f, Offset(lx, ly), style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
          // Cute ghosts (CoopArtKit!) inside beam, friendly glowing eyes in shadow
          with(CoopArtKit) {
            val gScale = (w * 0.00145f).coerceIn(0.85f, 1.4f)
            state.ghosts.forEach { g ->
              val d = hypot(g.x - state.lightX, g.y - state.lightY)
              val gx = g.x * w
              val gy = g.y * h + kotlin.math.sin(state.timeLeft * 4f + g.x * 9f) * 8f
              if (d < 0.25f) {
                drawCircle(g.color.copy(alpha = 0.25f), 46f * gScale, Offset(gx, gy))
                drawCuteGhost(Offset(gx, gy), gScale, g.color)
              } else {
                drawCircle(Color(0xFFFEF08A).copy(alpha = 0.55f), 5f, Offset(gx - 9f, gy - 4f))
                drawCircle(Color(0xFFFEF08A).copy(alpha = 0.55f), 5f, Offset(gx + 9f, gy - 4f))
                drawCircle(Color(0xFF0F172A), 2f, Offset(gx - 8f, gy - 4f))
                drawCircle(Color(0xFF0F172A), 2f, Offset(gx + 10f, gy - 4f))
              }
            }
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("GHOST TAG", c1, Color(0xFF2E1065), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.GHOST_FLASHLIGHT,
        headline = "BOO-YAH!!",
        summary = "Scooped up ${state.caught} silly ghosts together!",
        accent = c1,
        bgColor = Color(0xFF2E1065),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
