package com.example.suite.racing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.SportsEsports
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

private class BumperArenaState {
  var p1X = 0.5f; var p1Y = 0.68f; var p1Vx = 0f; var p1Vy = 0f; var p1Tx = 0.5f; var p1Ty = 0.68f
  var p2X = 0.5f; var p2Y = 0.32f; var p2Vx = 0f; var p2Vy = 0f; var p2Tx = 0.5f; var p2Ty = 0.32f
  var platformR = 0.44f
  var p1Wins = 0; var p2Wins = 0; var round = 1
  val carR = 0.064f

  fun resetRound() {
    p1X = 0.5f; p1Y = 0.68f; p1Vx = 0f; p1Vy = 0f; p1Tx = 0.5f; p1Ty = 0.68f
    p2X = 0.5f; p2Y = 0.32f; p2Vx = 0f; p2Vy = 0f; p2Tx = 0.5f; p2Ty = 0.32f
    platformR = 0.44f
  }

  fun step(dt: Float, isCpu: Boolean): Int {
    platformR = (platformR - 0.011f * dt).coerceAtLeast(0.18f)

    // Steer P1 toward touch point
    val d1x = p1Tx - p1X; val d1y = p1Ty - p1Y
    val l1 = hypot(d1x, d1y)
    if (l1 > 0.015f) {
      p1Vx += (d1x / l1) * 1.45f * dt
      p1Vy += (d1y / l1) * 1.45f * dt
    }

    // Steer P2 or CPU (CPU tries to stay near center while ramming P1)
    if (isCpu) {
      val d2p = hypot(p1X - p2X, p1Y - p2Y)
      if (hypot(p2X - 0.5f, p2Y - 0.5f) > platformR * 0.72f) {
        p2Tx = 0.5f; p2Ty = 0.5f
      } else if (d2p < 0.5f) {
        p2Tx = p1X; p2Ty = p1Y
      } else {
        p2Tx = 0.5f; p2Ty = 0.5f
      }
    }
    val d2x = p2Tx - p2X; val d2y = p2Ty - p2Y
    val l2 = hypot(d2x, d2y)
    if (l2 > 0.015f) {
      val force = if (isCpu) 1.15f else 1.45f
      p2Vx += (d2x / l2) * force * dt
      p2Vy += (d2y / l2) * force * dt
    }

    p1Vx *= (1f - 1.85f * dt); p1Vy *= (1f - 1.85f * dt)
    p2Vx *= (1f - 1.85f * dt); p2Vy *= (1f - 1.85f * dt)
    p1X += p1Vx * dt; p1Y += p1Vy * dt
    p2X += p2Vx * dt; p2Y += p2Vy * dt

    // Elastic bumper car knockback collision!
    val dx = p2X - p1X; val dy = p2Y - p1Y
    val dist = hypot(dx, dy)
    val minD = carR * 2f
    if (dist in 0.0001f..minD) {
      val nx = dx / dist; val ny = dy / dist
      val overlap = (minD - dist) * 0.52f
      p1X -= nx * overlap; p1Y -= ny * overlap
      p2X += nx * overlap; p2Y += ny * overlap
      val boost = 0.56f
      p1Vx -= nx * boost; p1Vy -= ny * boost
      p2Vx += nx * boost; p2Vy += ny * boost
    }

    val out1 = hypot(p1X - 0.5f, p1Y - 0.5f) > platformR
    val out2 = hypot(p2X - 0.5f, p2Y - 0.5f) > platformR
    if (out1 && out2) return 3
    if (out1) return 2
    if (out2) return 1
    return 0
  }
}

@Composable
fun BumperArenaGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var state by remember { mutableStateOf(BumperArenaState()) }
  var tick by remember { mutableIntStateOf(0) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF34D399)
  val c2 = Color(0xFFF43F5E)
  val bg = Color(0xFF0E091A)

  fun start(m: SuiteMode) {
    mode = m; state = BumperArenaState(); winnerIsP1 = null; screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val res = state.step(dt, isCpu = mode == SuiteMode.CPU)
    tick++
    if (res != 0) {
      if (res == 1) state.p1Wins++ else if (res == 2) state.p2Wins++
      if (state.p1Wins >= 3 || state.p2Wins >= 3) {
        val p1Win = state.p1Wins >= state.p2Wins
        winnerIsP1 = p1Win; screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.BUMPER_ARENA,
          winnerIsP1 = p1Win,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = false,
          p1Score = state.p1Wins * 250,
          p2Score = state.p2Wins * 250,
          modeTag = mode.shortLabel,
          detail = "${state.p1Wins}-${state.p2Wins}",
        )
      } else {
        state.round++; state.resetRound()
      }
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
      game = ArcadeGame.BUMPER_ARENA,
      title = "BUMPER KNOCKOFF",
      subtitle = "Shrinking Arena · Ram Your Rival Off!",
      bgTop = bg,
      bgBottom = Color(0xFF211338),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Best-of-5 bumper brawl on a shrinking floating deck.", "PLAY VS CPU", c1, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P KNOCKOUT", "Simultaneous touch steering — slam your friend off the edge!", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Touch and drag on your half of the screen to steer and build ramming speed.",
          "Colliding launches both bumper cars apart with heavy knockback.",
          "The glowing arena slowly shrinks — push your rival off the rim 3 times to win!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "P1",
        leftValue = "${state.p1Wins}",
        leftColor = c1,
        centerTop = "ROUND ${state.round}",
        centerBottom = "FIRST TO 3",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2" else "CPU",
        rightValue = "${state.p2Wins}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )
      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.radialGradient(listOf(Color(0xFF1F1238), Color(0xFF04030A))))
          .border(2.dp, Color(0xFFFACC15).copy(alpha = 0.4f), RoundedCornerShape(22.dp))
          .pointerInput(mode) {
            awaitPointerEventScope {
              while (true) {
                val ev = awaitPointerEvent()
                val w = size.width.toFloat().coerceAtLeast(1f)
                val h = size.height.toFloat().coerceAtLeast(1f)
                for (ch in ev.changes) {
                  if (ch.pressed) {
                    val nx = (ch.position.x / w).coerceIn(0f, 1f)
                    val ny = (ch.position.y / h).coerceIn(0f, 1f)
                    if (mode == SuiteMode.TWO_PLAYER && ny < 0.5f) {
                      state.p2Tx = nx; state.p2Ty = ny
                    } else {
                      state.p1Tx = nx; state.p1Ty = ny
                    }
                    ch.consume()
                  }
                }
              }
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val minDim = minOf(size.width, size.height)
          val cx = size.width * 0.5f; val cy = size.height * 0.5f
          val platPx = state.platformR * minDim * 1.15f
          drawCircle(Brush.radialGradient(listOf(Color(0xFF334155), Color(0xFF0F172A)), Offset(cx, cy), platPx), platPx, Offset(cx, cy))
          drawCircle(Color(0xFFFACC15), platPx, Offset(cx, cy), style = Stroke(8f))
          drawCircle(Color(0xFFEF4444).copy(alpha = 0.35f), platPx * 0.9f, Offset(cx, cy), style = Stroke(2f))
          // Cars mapped in platform space
          fun mapPt(x: Float, y: Float) = Offset(cx + (x - 0.5f) * minDim * 1.15f, cy + (y - 0.5f) * minDim * 1.15f)
          val carPx = state.carR * minDim * 1.15f
          val p1p = mapPt(state.p1X, state.p1Y)
          val p2p = mapPt(state.p2X, state.p2Y)
          drawCircle(c1, carPx, p1p)
          drawCircle(Color.White, carPx * 0.45f, p1p)
          drawCircle(c1, carPx * 1.05f, p1p, style = Stroke(4f))
          drawCircle(c2, carPx, p2p)
          drawCircle(Color.White, carPx * 0.45f, p2p)
          drawCircle(c2, carPx * 1.05f, p2p, style = Stroke(4f))
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BUMPER ARENA", c1, Color(0xFF211338), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BUMPER_ARENA,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Final Score ${state.p1Wins} – ${state.p2Wins}",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF211338),
        primaryStatLabel = "KNOCKOUT PTS",
        primaryStatValue = "${maxOf(state.p1Wins, state.p2Wins) * 250}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
