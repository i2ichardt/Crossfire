package com.example.suite.sports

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import kotlin.math.sqrt
import kotlin.random.Random

private const val BALL_R = 0.032f

private class PoolBall(val num: Int, var x: Float, var y: Float, var vx: Float = 0f, var vy: Float = 0f, var potted: Boolean = false)

private class BilliardsState(val mode: SuiteMode) {
  val balls = mutableListOf<PoolBall>()
  val pockets = listOf(0.05f to 0.04f, 0.95f to 0.04f, 0.04f to 0.50f, 0.96f to 0.50f, 0.05f to 0.96f, 0.95f to 0.96f)
  var isP1Turn = true
  var p1Potted = 0
  var p2Potted = 0
  var aimDx = 0f
  var aimDy = -1f
  var aimPower = 0f
  var dragging = false
  var turnResolving = false
  var cpuThinkTimer = 0f
  var winnerIsP1: Boolean? = null

  init {
    resetRack()
  }

  fun resetRack() {
    balls.clear()
    balls.add(PoolBall(0, 0.5f, 0.78f))
    val cols = 4
    var n = 1
    for (row in 0 until cols) {
      val count = row + 1
      for (i in 0 until count) {
        val bx = 0.5f + (i - (count - 1) / 2f) * (BALL_R * 2.15f)
        val by = 0.30f - row * (BALL_R * 1.95f)
        val num = if (n == 5) 8 else if (n > 8) n else n
        balls.add(PoolBall(num, bx, by))
        n++
      }
    }
    isP1Turn = true
    p1Potted = 0
    p2Potted = 0
    turnResolving = false
    winnerIsP1 = null
  }

  fun cueBall(): PoolBall = balls.first()

  fun isMoving(): Boolean = balls.any { !it.potted && hypot(it.vx, it.vy) > 0.008f }

  fun shoot(dx: Float, dy: Float, power: Float) {
    if (turnResolving || isMoving()) return
    val d = hypot(dx, dy).coerceAtLeast(0.001f)
    val speed = (power.coerceIn(0.18f, 1f)) * 1.75f
    cueBall().vx = (dx / d) * speed
    cueBall().vy = (dy / d) * speed
    turnResolving = true
  }

  fun step(dt: Float): Boolean {
    if (winnerIsP1 != null) return true

    // Physics
    balls.forEach { b ->
      if (b.potted) return@forEach
      b.x += b.vx * dt
      b.y += b.vy * dt
      val damp = (1f - 1.45f * dt).coerceAtLeast(0.8f)
      b.vx *= damp
      b.vy *= damp
      if (hypot(b.vx, b.vy) < 0.01f) { b.vx = 0f; b.vy = 0f }

      // Rails
      if (b.x < 0.055f + BALL_R) { b.x = 0.055f + BALL_R; b.vx = kotlin.math.abs(b.vx) * 0.88f }
      if (b.x > 0.945f - BALL_R) { b.x = 0.945f - BALL_R; b.vx = -kotlin.math.abs(b.vx) * 0.88f }
      if (b.y < 0.045f + BALL_R) { b.y = 0.045f + BALL_R; b.vy = kotlin.math.abs(b.vy) * 0.88f }
      if (b.y > 0.955f - BALL_R) { b.y = 0.955f - BALL_R; b.vy = -kotlin.math.abs(b.vy) * 0.88f }
    }

    // Ball-ball elastic collisions
    for (i in balls.indices) {
      val a = balls[i]
      if (a.potted) continue
      for (j in i + 1 until balls.size) {
        val b = balls[j]
        if (b.potted) continue
        val dx = b.x - a.x
        val dy = b.y - a.y
        val dist = hypot(dx, dy)
        val minDist = BALL_R * 2f
        if (dist in 0.0001f..minDist) {
          val nx = dx / dist
          val ny = dy / dist
          val overlap = (minDist - dist) * 0.5f
          a.x -= nx * overlap; a.y -= ny * overlap
          b.x += nx * overlap; b.y += ny * overlap
          val dvx = a.vx - b.vx
          val dvy = a.vy - b.vy
          val dot = dvx * nx + dvy * ny
          if (dot > 0f) {
            val impulse = dot * 0.95f
            a.vx -= impulse * nx; a.vy -= impulse * ny
            b.vx += impulse * nx; b.vy += impulse * ny
          }
        }
      }
    }

    // Pocket check
    var pottedAnyObject = false
    balls.forEach { b ->
      if (b.potted) return@forEach
      val inPocket = pockets.any { (px, py) -> hypot(b.x - px, b.y - py) < 0.062f }
      if (inPocket) {
        if (b.num == 0) {
          // Scratch — respawn cue ball
          b.x = 0.5f; b.y = 0.78f; b.vx = 0f; b.vy = 0f
        } else if (b.num == 8) {
          b.potted = true
          val remaining = balls.count { !it.potted && it.num != 0 && it.num != 8 }
          winnerIsP1 = if (remaining == 0) isP1Turn else !isP1Turn
          return true
        } else {
          b.potted = true
          pottedAnyObject = true
          if (isP1Turn) p1Potted++ else p2Potted++
        }
      }
    }

    if (turnResolving && !isMoving()) {
      turnResolving = false
      if (!pottedAnyObject) isP1Turn = !isP1Turn
      if (!isP1Turn && mode == SuiteMode.CPU) cpuThinkTimer = 0.85f
    }

    if (mode == SuiteMode.CPU && !isP1Turn && !turnResolving && !isMoving()) {
      cpuThinkTimer -= dt
      if (cpuThinkTimer <= 0f) {
        val target = balls.firstOrNull { !it.potted && it.num != 0 } ?: balls.first()
        val cue = cueBall()
        shoot(target.x - cue.x + (Random.nextFloat() - 0.5f) * 0.03f, target.y - cue.y + (Random.nextFloat() - 0.5f) * 0.03f, 0.78f)
      }
    }

    return winnerIsP1 != null
  }
}

@Composable
fun BilliardsGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var state by remember { mutableStateOf(BilliardsState(SuiteMode.CPU)) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF34D399)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF0A1D16)

  fun start(m: SuiteMode) {
    mode = m
    state = BilliardsState(m)
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val finished = state.step(dt)
    tick++
    if (finished && state.winnerIsP1 != null) {
      val p1Win = state.winnerIsP1!!
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.BILLIARDS,
        winnerIsP1 = p1Win,
        isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
        isSoloOrCoop = false,
        p1Score = state.p1Potted * 100 + if (p1Win) 250 else 0,
        p2Score = state.p2Potted * 100 + if (!p1Win) 250 else 0,
        modeTag = mode.shortLabel,
        detail = "${state.p1Potted}-${state.p2Potted}",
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
      game = ArcadeGame.BILLIARDS,
      title = "BILLIARDS 8-BALL",
      subtitle = "Slingshot Pool Physics · Clear the Table & Sink the 8",
      bgTop = bg,
      bgBottom = Color(0xFF064E3B),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Challenge the AI on a crisp emerald felt table.", "PLAY VS CPU", c1, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P PASS & PLAY", "Take turns pulling back the cue to pocket balls.", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Drag backward anywhere on the table to aim and charge your cue shot, then release!",
          "Pocket a ball to earn another shot. Scratches respawn the cue ball at center.",
          "Clear every object ball before sinking the black 8-ball to win the frame!",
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
        leftValue = "${state.p1Potted}",
        leftColor = Color(0xFF38BDF8),
        centerTop = if (state.isP1Turn) "P1 TURN" else if (mode == SuiteMode.TWO_PLAYER) "P2 TURN" else "CPU TURN",
        centerBottom = "DRAG TO SHOOT",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2" else "CPU",
        rightValue = "${state.p2Potted}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Color(0xFF451A03))
          .border(4.dp, Color(0xFF92400E), RoundedCornerShape(22.dp))
          .padding(10.dp)
          .pointerInput(screen) {
            detectDragGestures(
              onDragStart = { state.dragging = true },
              onDragEnd = {
                if (state.dragging && state.aimPower > 0.1f && (state.isP1Turn || mode == SuiteMode.TWO_PLAYER)) {
                  state.shoot(state.aimDx, state.aimDy, state.aimPower)
                }
                state.dragging = false
                state.aimPower = 0f
              },
              onDragCancel = { state.dragging = false; state.aimPower = 0f },
              onDrag = { change, drag ->
                change.consume()
                val cue = state.cueBall()
                val dx = cue.x - change.position.x / size.width
                val dy = cue.y - change.position.y / size.height
                state.aimDx = dx
                state.aimDy = dy
                state.aimPower = (sqrt(dx * dx + dy * dy) * 2.4f).coerceIn(0f, 1f)
              },
            )
          },
      ) {
        Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).background(Color(0xFF065F46))) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          // Rich lit baize felt + wood cushion rim
          drawRect(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFF059669), Color(0xFF047857), Color(0xFF064E3B)), Offset(w * 0.5f, h * 0.5f), maxOf(w, h) * 0.72f))
          drawRoundRect(Color(0xFF78350F), Offset.Zero, androidx.compose.ui.geometry.Size(w, h), androidx.compose.ui.geometry.CornerRadius(24f), style = androidx.compose.ui.graphics.drawscope.Stroke(18f))
          drawLine(Color.White.copy(alpha = 0.28f), Offset(w * 0.06f, h * 0.78f), Offset(w * 0.94f, h * 0.78f), 2.5f)
          // Brass-rimmed Pockets
          state.pockets.forEach { (px, py) ->
            val pr = minOf(w, h) * 0.068f
            drawCircle(Color(0xFFD97706), pr + 4f, Offset(px * w, py * h))
            drawCircle(Color(0xFF020617), pr, Offset(px * w, py * h))
          }
          // Aim guide line
          val cue = state.cueBall()
          if (state.dragging && state.aimPower > 0.08f && !state.isMoving()) {
            val d = hypot(state.aimDx, state.aimDy).coerceAtLeast(0.001f)
            val gx = cue.x + (state.aimDx / d) * 0.42f * state.aimPower
            val gy = cue.y + (state.aimDy / d) * 0.42f * state.aimPower
            drawLine(
              Color.White.copy(alpha = 0.9f),
              Offset(cue.x * w, cue.y * h),
              Offset(gx * w, gy * h),
              strokeWidth = 4.5f,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
            )
          }
          // Glossy Billiard Balls
          val palette = listOf(Color.White, Color(0xFFFACC15), Color(0xFF2563EB), Color(0xFFEF4444), Color(0xFF7C3AED), Color(0xFFF97316), Color(0xFF16A34A), Color(0xFF991B1B), Color(0xFF0F172A), Color(0xFFFDE047), Color(0xFF38BDF8))
          with(com.example.suite.SuiteArtKit) {
            state.balls.forEach { b ->
              if (!b.potted) {
                val col = palette[b.num % palette.size]
                drawGlossyOrb(Offset(b.x * w, b.y * h), BALL_R * w, col)
                if (b.num == 8) {
                  drawCircle(Color.White, BALL_R * w * 0.42f, Offset(b.x * w, b.y * h))
                }
              }
            }
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BILLIARDS", c1, Color(0xFF064E3B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BILLIARDS,
        headline = if (state.winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Balls Potted ${state.p1Potted} – ${state.p2Potted}",
        accent = if (state.winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF064E3B),
        primaryStatLabel = "SCORE",
        primaryStatValue = "${maxOf(state.p1Potted, state.p2Potted) * 100 + 250}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
