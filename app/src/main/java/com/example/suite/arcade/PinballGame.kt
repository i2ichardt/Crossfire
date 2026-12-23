package com.example.suite.arcade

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
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class PinBumper(val x: Float, val y: Float, val r: Float, val pts: Int, val color: Color, var flash: Float = 0f)

private class PinballState {
  var bx = 0.5f; var by = 0.25f; var vx = 0.24f; var vy = -0.35f
  var leftUp = false; var rightUp = false
  var leftAngle = 0.42f; var rightAngle = -0.42f
  var score = 0; var multiplier = 1; var ballsLeft = 3
  val bumpers =
    listOf(
      PinBumper(0.30f, 0.27f, 0.082f, 100, Color(0xFFFF4D6D)),
      PinBumper(0.70f, 0.27f, 0.082f, 100, Color(0xFF00E5FF)),
      PinBumper(0.50f, 0.40f, 0.090f, 250, Color(0xFFFACC15)),
      PinBumper(0.24f, 0.54f, 0.058f, 75, Color(0xFFC084FC)),
      PinBumper(0.76f, 0.54f, 0.058f, 75, Color(0xFF34D399)),
    )
  var p1Score = 0; var p2Score = 0; var activePlayer = 1

  fun launchBall() {
    bx = 0.88f; by = 0.82f
    vx = -0.22f - Random.nextFloat() * 0.14f
    vy = -1.35f - Random.nextFloat() * 0.25f
  }

  fun step(dt: Float, isTwoPlayer: Boolean): Boolean {
    val targetL = if (leftUp) -0.46f else 0.42f
    val targetR = if (rightUp) 0.46f else -0.42f
    leftAngle += (targetL - leftAngle) * (1f - kotlin.math.exp(-26f * dt))
    rightAngle += (targetR - rightAngle) * (1f - kotlin.math.exp(-26f * dt))

    bumpers.forEach { if (it.flash > 0f) it.flash = (it.flash - dt * 4f).coerceAtLeast(0f) }

    vy += 0.92f * dt // gravity
    bx += vx * dt
    by += vy * dt

    val rad = 0.030f
    // Rounded dome top arch & walls
    if (bx < rad + 0.04f) { bx = rad + 0.04f; vx = abs(vx) * 0.86f }
    if (bx > 1f - rad - 0.04f) { bx = 1f - rad - 0.04f; vx = -abs(vx) * 0.86f }
    if (by < rad + 0.05f) { by = rad + 0.05f; vy = abs(vy) * 0.84f; vx += (0.5f - bx) * 0.2f }

    // Pop Bumpers
    for (bm in bumpers) {
      val dx = bx - bm.x; val dy = by - bm.y
      val d = hypot(dx, dy)
      val minD = bm.r + rad
      if (d in 0.0001f..minD) {
        val nx = dx / d; val ny = dy / d
        bx = bm.x + nx * (minD + 0.004f)
        by = bm.y + ny * (minD + 0.004f)
        val kick = 0.88f
        vx = nx * kick + (Random.nextFloat() - 0.5f) * 0.14f
        vy = ny * kick - 0.12f
        bm.flash = 1f
        score += bm.pts * multiplier
        if (score % 1500 < bm.pts * multiplier) multiplier = (multiplier + 1).coerceAtMost(5)
      }
    }

    // Left & Right flippers
    checkFlipper(0.24f, 0.855f, 0.22f, leftAngle, isUp = leftUp)
    checkFlipper(0.76f, 0.855f, -0.22f, rightAngle, isUp = rightUp)

    // Sloped side gutters funneling toward flippers
    if (by > 0.72f && by < 0.87f) {
      if (bx < 0.24f && by > 0.76f + (bx * 0.42f)) {
        vy = -abs(vy) * 0.45f; vx += 0.36f; by -= 0.01f
      }
      if (bx > 0.76f && by > 0.76f + ((1f - bx) * 0.42f)) {
        vy = -abs(vy) * 0.45f; vx -= 0.36f; by -= 0.01f
      }
    }

    // Ball drain
    if (by > 1.03f) {
      ballsLeft--
      multiplier = 1
      if (ballsLeft <= 0) {
        if (isTwoPlayer && activePlayer == 1) {
          p1Score = score; score = 0; ballsLeft = 3; activePlayer = 2; launchBall(); return false
        }
        if (activePlayer == 1) p1Score = score else p2Score = score
        return true
      }
      launchBall()
    }
    return false
  }

  private fun checkFlipper(px: Float, py: Float, len: Float, angle: Float, isUp: Boolean) {
    val ex = px + cos(angle) * len
    val ey = py + sin(angle) * abs(len)
    val abx = ex - px; val aby = ey - py
    val abLenSq = (abx * abx + aby * aby).coerceAtLeast(0.0001f)
    val t = (((bx - px) * abx + (by - py) * aby) / abLenSq).coerceIn(0f, 1f)
    val cx = px + abx * t; val cy = py + aby * t
    val dx = bx - cx; val dy = by - cy
    val d = hypot(dx, dy)
    if (d < 0.048f && vy >= -0.25f) {
      val boost = if (isUp) 1.28f else 0.76f
      val sideAim = (if (len > 0f) (t - 0.35f) * 0.62f else -(t - 0.35f) * 0.62f)
      bx = cx; by = cy - 0.052f
      vy = -boost
      vx = (vx * 0.35f + sideAim).coerceIn(-0.95f, 0.95f)
      score += 10 * multiplier
    }
  }
}

@Composable
fun PinballGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var state by remember { mutableStateOf(PinballState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFFACC15)
  val c2 = Color(0xFFFF4D6D)
  val bg = Color(0xFF100720)

  fun start(m: SuiteMode) {
    mode = m; state = PinballState().apply { launchBall() }; screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val finished = state.step(dt, isTwoPlayer = mode == SuiteMode.TWO_PLAYER)
    tick++
    if (finished) {
      val is2p = mode == SuiteMode.TWO_PLAYER
      val p1Win = if (is2p) state.p1Score >= state.p2Score else true
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.PINBALL,
        winnerIsP1 = p1Win,
        isTwoPlayer = is2p,
        isSoloOrCoop = !is2p,
        p1Score = state.p1Score,
        p2Score = state.p2Score,
        modeTag = mode.shortLabel,
        detail = "High Score",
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
      game = ArcadeGame.PINBALL,
      title = "ARCADE PINBALL",
      subtitle = "Pop Bumpers · Multipliers · High-Score Chase",
      bgTop = bg,
      bgBottom = Color(0xFF1F103D),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO 3-BALL TABLE", "Rack up bumper multipliers and set the #1 table record.", "PLAY PINBALL", c1, Icons.Filled.EmojiEvents),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P TURN-BASED", "Take turns playing 3 balls each — highest score wins!", "PLAY 2P TURNS", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Hold LEFT or RIGHT flipper pads at the bottom to swat the steel pinball upward.",
          "Hit the glowing neon bumpers repeatedly to boost your multiplier up to 5×.",
          "Don't let the ball drain between the flippers! You get 3 balls per game.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = if (mode == SuiteMode.TWO_PLAYER) "P${state.activePlayer} SCORE" else "SCORE",
        leftValue = "${state.score}",
        leftColor = c1,
        centerTop = "${state.multiplier}× MULT",
        centerBottom = "BALLS ${state.ballsLeft}",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER && state.activePlayer == 2) "P1" else "BEST",
        rightValue = if (mode == SuiteMode.TWO_PLAYER && state.activePlayer == 2) "${state.p1Score}" else "${maxOf(state.score, SuiteStatsStore.statsOf(ArcadeGame.PINBALL).highScore)}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF1A0B36), Color(0xFF0A0518))))
          .border(2.5.dp, c1.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width; val h = size.height
          // Decorative playfield star-lane arcs
          drawCircle(c1.copy(alpha = 0.08f), w * 0.42f, Offset(w * 0.5f, h * 0.34f))
          drawCircle(c2.copy(alpha = 0.14f), w * 0.34f, Offset(w * 0.5f, h * 0.34f), style = Stroke(3f))
          drawLine(Color(0xFF94A3B8).copy(alpha = 0.7f), Offset(w * 0.04f, h * 0.76f), Offset(w * 0.24f, h * 0.855f), 12f, cap = StrokeCap.Round)
          drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.04f, h * 0.76f), Offset(w * 0.24f, h * 0.855f), 4f, cap = StrokeCap.Round)
          drawLine(Color(0xFF94A3B8).copy(alpha = 0.7f), Offset(w * 0.96f, h * 0.76f), Offset(w * 0.76f, h * 0.855f), 12f, cap = StrokeCap.Round)
          drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.96f, h * 0.76f), Offset(w * 0.76f, h * 0.855f), 4f, cap = StrokeCap.Round)
          with(com.example.suite.SuiteArtKit) {
            for (bm in state.bumpers) {
              drawChromeBumper(Offset(bm.x * w, bm.y * h), bm.r * w, bm.color, bm.flash > 0.2f)
            }
          }
          // Beveled flippers
          val lStart = Offset(0.24f * w, 0.855f * h)
          val lEnd = Offset((0.24f + cos(state.leftAngle) * 0.22f) * w, (0.855f + sin(state.leftAngle) * 0.22f) * h)
          drawLine(Color.Black.copy(alpha = 0.4f), lStart + Offset(0f, 5f), lEnd + Offset(0f, 5f), 26f, cap = StrokeCap.Round)
          drawLine(c1, lStart, lEnd, 24f, cap = StrokeCap.Round)
          drawLine(Color.White.copy(alpha = 0.65f), lStart, lEnd, 7f, cap = StrokeCap.Round)
          val rStart = Offset(0.76f * w, 0.855f * h)
          val rEnd = Offset((0.76f - cos(state.rightAngle) * 0.22f) * w, (0.855f + sin(state.rightAngle) * 0.22f) * h)
          drawLine(Color.Black.copy(alpha = 0.4f), rStart + Offset(0f, 5f), rEnd + Offset(0f, 5f), 26f, cap = StrokeCap.Round)
          drawLine(c2, rStart, rEnd, 24f, cap = StrokeCap.Round)
          drawLine(Color.White.copy(alpha = 0.65f), rStart, rEnd, 7f, cap = StrokeCap.Round)
          // Chrome Pinball
          with(com.example.suite.SuiteArtKit) {
            drawGlossyOrb(Offset(state.bx * w, state.by * h), 14f, Color(0xFFCBD5E1), Color.White)
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FlipperPad("LEFT FLIPPER", c1, Modifier.weight(1f)) { state.leftUp = it }
        FlipperPad("RIGHT FLIPPER", c2, Modifier.weight(1f)) { state.rightUp = it }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("PINBALL", c1, Color(0xFF1F103D), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.PINBALL,
        headline = if (mode == SuiteMode.TWO_PLAYER) (if (state.p1Score >= state.p2Score) "PLAYER 1 WINS!" else "PLAYER 2 WINS!") else "GAME OVER!",
        summary = if (mode == SuiteMode.TWO_PLAYER) "P1 ${state.p1Score} vs P2 ${state.p2Score}" else "Table Complete",
        accent = c1,
        bgColor = Color(0xFF1F103D),
        primaryStatLabel = "HIGH SCORE",
        primaryStatValue = "${maxOf(state.p1Score, state.p2Score)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun FlipperPad(label: String, color: Color, modifier: Modifier, onHold: (Boolean) -> Unit) {
  Box(
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .background(color.copy(alpha = 0.24f))
      .border(2.dp, color, RoundedCornerShape(16.dp))
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            val ev = awaitPointerEvent()
            val down = ev.changes.any { it.pressed }
            onHold(down)
            ev.changes.forEach { it.consume() }
          }
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
  }
}
