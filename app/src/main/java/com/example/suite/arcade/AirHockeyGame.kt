package com.example.suite.arcade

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
import androidx.compose.material.icons.filled.SportsHockey
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

private class AirHockeyState {
  var p1X = 0.5f; var p1Y = 0.82f; var p1Tx = 0.5f; var p1Ty = 0.82f; var p1Vx = 0f; var p1Vy = 0f
  var p2X = 0.5f; var p2Y = 0.18f; var p2Tx = 0.5f; var p2Ty = 0.18f; var p2Vx = 0f; var p2Vy = 0f
  var puckX = 0.5f; var puckY = 0.5f; var puckVx = 0.08f; var puckVy = 0.24f
  var p1Score = 0; var p2Score = 0
  var pauseTimer = 0.6f
  val mRad = 0.068f
  val pRad = 0.042f

  fun resetPuck(towardP1: Boolean) {
    puckX = 0.5f; puckY = 0.5f
    puckVx = (Random.nextFloat() * 0.2f - 0.1f)
    puckVy = if (towardP1) 0.28f else -0.28f
    pauseTimer = 0.65f
  }

  fun step(dt: Float, isCpu: Boolean): Int {
    // Move P1 mallet smoothly toward finger target
    val old1x = p1X; val old1y = p1Y
    p1X += ((p1Tx.coerceIn(mRad, 1f - mRad)) - p1X) * (1f - kotlin.math.exp(-22f * dt))
    p1Y += ((p1Ty.coerceIn(0.54f, 1f - mRad)) - p1Y) * (1f - kotlin.math.exp(-22f * dt))
    p1Vx = (p1X - old1x) / dt.coerceAtLeast(0.001f)
    p1Vy = (p1Y - old1y) / dt.coerceAtLeast(0.001f)

    // Move P2 or CPU mallet
    if (isCpu) {
      if (puckY < 0.52f && puckVy < 0.15f) {
        p2Tx = puckX.coerceIn(mRad, 1f - mRad)
        p2Ty = (puckY - 0.02f).coerceIn(0.08f, 0.44f)
      } else {
        p2Tx = (0.5f + (puckX - 0.5f) * 0.45f).coerceIn(0.25f, 0.75f)
        p2Ty = 0.15f
      }
    }
    val maxCpu = if (isCpu) 1.15f * dt else 4f * dt
    val old2x = p2X; val old2y = p2Y
    p2X += (p2Tx.coerceIn(mRad, 1f - mRad) - p2X).coerceIn(-maxCpu, maxCpu)
    p2Y += (p2Ty.coerceIn(mRad, 0.46f) - p2Y).coerceIn(-maxCpu, maxCpu)
    p2Vx = (p2X - old2x) / dt.coerceAtLeast(0.001f)
    p2Vy = (p2Y - old2y) / dt.coerceAtLeast(0.001f)

    if (pauseTimer > 0f) { pauseTimer = (pauseTimer - dt).coerceAtLeast(0f); return 0 }

    puckX += puckVx * dt
    puckY += puckVy * dt
    puckVx *= (1f - 0.18f * dt)
    puckVy *= (1f - 0.18f * dt)

    // Side rails
    if (puckX < pRad) { puckX = pRad; puckVx = abs(puckVx) * 0.96f }
    if (puckX > 1f - pRad) { puckX = 1f - pRad; puckVx = -abs(puckVx) * 0.96f }

    // Goal mouth check (middle 38% width)
    val inGoal = puckX in 0.31f..0.69f
    if (puckY < pRad) {
      if (inGoal) {
        p1Score++; resetPuck(towardP1 = false); return 1
      } else {
        puckY = pRad; puckVy = abs(puckVy) * 0.95f
      }
    }
    if (puckY > 1f - pRad) {
      if (inGoal) {
        p2Score++; resetPuck(towardP1 = true); return 2
      } else {
        puckY = 1f - pRad; puckVy = -abs(puckVy) * 0.95f
      }
    }

    // Mallet collisions
    resolveMallet(p1X, p1Y, p1Vx, p1Vy)
    resolveMallet(p2X, p2Y, p2Vx, p2Vy)

    // Speed cap
    val spd = hypot(puckVx, puckVy)
    if (spd > 1.85f) {
      puckVx = puckVx / spd * 1.85f
      puckVy = puckVy / spd * 1.85f
    }
    return 0
  }

  private fun resolveMallet(mx: Float, my: Float, mvx: Float, mvy: Float) {
    val dx = puckX - mx; val dy = puckY - my
    val d = hypot(dx, dy)
    val minD = mRad + pRad
    if (d in 0.0001f..minD) {
      val nx = dx / d; val ny = dy / d
      puckX = mx + nx * (minD + 0.004f)
      puckY = my + ny * (minD + 0.004f)
      val rvx = puckVx - mvx; val rvy = puckVy - mvy
      val dot = rvx * nx + rvy * ny
      if (dot < 0f) {
        puckVx = (puckVx - 1.85f * dot * nx) + mvx * 0.42f
        puckVy = (puckVy - 1.85f * dot * ny) + mvy * 0.42f
      } else {
        puckVx += nx * 0.55f + mvx * 0.4f
        puckVy += ny * 0.55f + mvy * 0.4f
      }
    }
  }
}

@Composable
fun AirHockeyGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var state by remember { mutableStateOf(AirHockeyState()) }
  var tick by remember { mutableIntStateOf(0) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFFF4D6D)
  val bg = Color(0xFF061325)

  fun start(m: SuiteMode) {
    mode = m; state = AirHockeyState(); winnerIsP1 = null; screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val steps = 2
    repeat(steps) { state.step(dt / steps, isCpu = mode == SuiteMode.CPU) }
    tick++
    if (state.p1Score >= 7 || state.p2Score >= 7) {
      val p1Win = state.p1Score >= 7
      winnerIsP1 = p1Win; screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.AIR_HOCKEY,
        winnerIsP1 = p1Win,
        isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
        isSoloOrCoop = false,
        p1Score = state.p1Score,
        p2Score = state.p2Score,
        modeTag = mode.shortLabel,
        detail = "${state.p1Score}-${state.p2Score}",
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
      game = ArcadeGame.AIR_HOCKEY,
      title = "AIR HOCKEY PRO",
      subtitle = "Dual-Touch Glowing Mallets · First to 7 Goals",
      bgTop = bg,
      bgBottom = Color(0xFF0B2242),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Rip bank shots & one-timers past the AI goalie.", "PLAY VS CPU", c1, Icons.Filled.SportsHockey),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P TABLETOP DUEL", "Simultaneous top & bottom multi-touch air hockey!", "PLAY 2P DUEL", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Drag your glowing mallet inside your half of the rink to strike the puck.",
          "Swing fast on impact to launch screaming angled bank shots off the rails.",
          "Defend your center goal crease — first player to 7 goals wins!",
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
        leftValue = "${state.p1Score}",
        leftColor = c1,
        centerTop = "FIRST TO 7",
        centerBottom = "AIR HOCKEY",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2" else "CPU",
        rightValue = "${state.p2Score}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF091B36), Color(0xFF061326), Color(0xFF091B36))))
          .border(3.dp, c1.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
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
          val w = size.width; val h = size.height
          // Illuminated air-hockey rink surface
          drawRect(Brush.verticalGradient(listOf(Color(0xFF0A192F), Color(0xFF0F2942), Color(0xFF0A192F))))
          // Subtle airflow dots
          for (gx in 1..6) for (gy in 1..10) {
            drawCircle(Color(0xFFBAE6FD).copy(alpha = 0.08f), 2.5f, Offset(w * gx / 7f, h * gy / 11f))
          }
          // Rink crease markings & center faceoff circle
          drawLine(Color(0xFFEF4444).copy(alpha = 0.65f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 5f)
          drawCircle(Color(0xFF38BDF8).copy(alpha = 0.42f), w * 0.17f, Offset(w * 0.5f, h * 0.5f), style = Stroke(5f))
          drawCircle(Color(0xFFEF4444).copy(alpha = 0.5f), 8f, Offset(w * 0.5f, h * 0.5f))
          drawArc(c2.copy(alpha = 0.45f), 0f, 180f, false, Offset(w * 0.25f, -w * 0.18f), Size(w * 0.50f, w * 0.36f), style = Stroke(5f))
          drawArc(c1.copy(alpha = 0.45f), 180f, 180f, false, Offset(w * 0.25f, h - w * 0.18f), Size(w * 0.50f, w * 0.36f), style = Stroke(5f))
          // Goals
          drawRoundRect(c2.copy(alpha = 0.55f), Offset(w * 0.31f, 0f), Size(w * 0.38f, 14f), androidx.compose.ui.geometry.CornerRadius(6f))
          drawRoundRect(c1.copy(alpha = 0.55f), Offset(w * 0.31f, h - 14f), Size(w * 0.38f, 14f), androidx.compose.ui.geometry.CornerRadius(6f))
          with(com.example.suite.SuiteArtKit) {
            drawGlossyMallet(Offset(state.p2X * w, state.p2Y * h), state.mRad * w, c2)
            drawGlossyMallet(Offset(state.p1X * w, state.p1Y * h), state.mRad * w, c1)
            drawGlossyOrb(Offset(state.puckX * w, state.puckY * h), state.pRad * w, Color(0xFFFACC15), Color.White)
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("AIR HOCKEY", c1, Color(0xFF0B2242), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.AIR_HOCKEY,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Score ${state.p1Score} – ${state.p2Score}",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF0B2242),
        primaryStatLabel = "GOALS SCORED",
        primaryStatValue = "${maxOf(state.p1Score, state.p2Score)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
