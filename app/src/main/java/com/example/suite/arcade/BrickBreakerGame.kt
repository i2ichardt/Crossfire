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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val BB_COLS = 7
private const val BB_ROWS = 5

private data class BbBall(var x: Float, var y: Float, var vx: Float, var vy: Float)
private data class BbDrop(var x: Float, var y: Float, val isMulti: Boolean)

private class BbBoard(val isP1: Boolean) {
  val bricks = IntArray(BB_COLS * BB_ROWS)
  val balls = ArrayList<BbBall>()
  val drops = ArrayList<BbDrop>()
  var paddleX = 0.5f
  var paddleTargetX = 0.5f
  var wideTimer = 0f
  var score = 0
  var lives = 3
  var streak = 0
  var wave = 1

  init {
    fillBricks(1)
    spawnBall()
  }

  fun fillBricks(waveNum: Int) {
    for (r in 0 until BB_ROWS) {
      for (c in 0 until BB_COLS) {
        val hp = if (r == 0 && waveNum >= 2) 2 else if (r < 2) 2 else 1
        bricks[r * BB_COLS + c] = hp
      }
    }
  }

  fun pushJunkRow() {
    for (r in BB_ROWS - 1 downTo 1) {
      for (c in 0 until BB_COLS) {
        bricks[r * BB_COLS + c] = bricks[(r - 1) * BB_COLS + c]
      }
    }
    for (c in 0 until BB_COLS) {
      bricks[c] = if (Random.nextFloat() < 0.72f) 1 else 0
    }
  }

  fun spawnBall(speedMul: Float = 1f) {
    val ang = (Random.nextFloat() * 0.7f - 0.35f)
    val spd = 0.72f * speedMul
    balls.add(BbBall(paddleX, 0.80f, sin(ang) * spd, -cos(ang) * spd))
  }

  fun step(dt: Float, isCpu: Boolean, onJunkAttack: () -> Unit): Boolean {
    if (wideTimer > 0f) wideTimer = (wideTimer - dt).coerceAtLeast(0f)
    val halfW = if (wideTimer > 0f) 0.19f else 0.135f
    if (isCpu) {
      val target = balls.maxByOrNull { it.y }?.x ?: 0.5f
      paddleTargetX = target + sin(score * 0.3f) * 0.03f
    }
    val delta = (paddleTargetX.coerceIn(halfW + 0.01f, 0.99f - halfW) - paddleX)
    val maxMove = (if (isCpu) 0.95f else 2.8f) * dt
    paddleX += delta.coerceIn(-maxMove, maxMove)

    val bw = 1f / BB_COLS
    val bh = 0.07f
    val topOff = 0.08f
    val newBalls = ArrayList<BbBall>()
    val iter = balls.iterator()
    while (iter.hasNext()) {
      val b = iter.next()
      b.x += b.vx * dt
      b.y += b.vy * dt
      if (b.x < 0.025f) { b.x = 0.025f; b.vx = abs(b.vx) }
      if (b.x > 0.975f) { b.x = 0.975f; b.vx = -abs(b.vx) }
      if (b.y < 0.03f) { b.y = 0.03f; b.vy = abs(b.vy) }

      // Paddle bounce
      if (b.vy > 0f && b.y in 0.855f..0.905f && abs(b.x - paddleX) <= halfW + 0.025f) {
        val off = ((b.x - paddleX) / halfW).coerceIn(-1f, 1f)
        val spd = (kotlin.math.hypot(b.vx, b.vy) * 1.02f).coerceIn(0.68f, 1.25f)
        val ang = off * 1.05f
        b.vx = sin(ang) * spd
        b.vy = -cos(ang) * spd
        b.y = 0.852f
        streak = 0
      }

      // Brick hit check
      if (b.y in (topOff - 0.03f)..(topOff + BB_ROWS * bh + 0.03f)) {
        val c = ((b.x / bw).toInt()).coerceIn(0, BB_COLS - 1)
        val r = (((b.y - topOff) / bh).toInt()).coerceIn(0, BB_ROWS - 1)
        val idx = r * BB_COLS + c
        if (bricks[idx] > 0) {
          bricks[idx]--
          b.vy = -b.vy
          streak++
          score += 50 + streak * 15
          if (streak >= 5) {
            streak = 0
            onJunkAttack()
          }
          if (bricks[idx] == 0 && Random.nextFloat() < 0.24f) {
            drops.add(BbDrop((c + 0.5f) * bw, topOff + (r + 0.5f) * bh, isMulti = Random.nextBoolean()))
          }
        }
      }

      if (b.y > 1.03f) iter.remove()
    }
    balls.addAll(newBalls)

    val dIter = drops.iterator()
    while (dIter.hasNext()) {
      val d = dIter.next()
      d.y += 0.34f * dt
      if (d.y in 0.84f..0.92f && abs(d.x - paddleX) <= halfW + 0.04f) {
        dIter.remove()
        if (d.isMulti && balls.size < 3) spawnBall(1.06f) else wideTimer = 7.5f
      } else if (d.y > 1.03f) {
        dIter.remove()
      }
    }

    if (bricks.all { it <= 0 }) {
      wave++
      score += 300
      fillBricks(wave)
      if (balls.isEmpty()) spawnBall(1.05f + wave * 0.05f)
    }

    if (balls.isEmpty()) {
      lives--
      if (lives <= 0) return true
      spawnBall()
    }
    return false
  }
}

@Composable
fun BrickBreakerGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var tick by remember { mutableIntStateOf(0) }
  var p1 by remember { mutableStateOf(BbBoard(true)) }
  var p2 by remember { mutableStateOf(BbBoard(false)) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val accent1 = Color(0xFF00E5FF)
  val accent2 = Color(0xFFFF4D6D)
  val bgTop = Color(0xFF070C1B)
  val bgBottom = Color(0xFF111A36)

  fun start(m: SuiteMode) {
    mode = m
    p1 = BbBoard(true)
    p2 = BbBoard(false)
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  fun finish(p1Win: Boolean?) {
    winnerIsP1 = p1Win
    screen = MatchScreen.VICTORY
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.BRICK_BREAKER,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = mode == SuiteMode.SOLO,
      p1Score = p1.score,
      p2Score = if (mode == SuiteMode.SOLO) 0 else p2.score,
      modeTag = mode.shortLabel,
      detail = "Wave ${p1.wave}",
    )
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val p1Dead = p1.step(dt, isCpu = false) { if (mode != SuiteMode.SOLO) p2.pushJunkRow() }
    val p2Dead = if (mode != SuiteMode.SOLO) p2.step(dt, isCpu = mode == SuiteMode.CPU) { p1.pushJunkRow() } else false
    tick++
    if (mode == SuiteMode.SOLO && p1Dead) {
      finish(true)
    } else if (mode != SuiteMode.SOLO && (p1Dead || p2Dead)) {
      finish(if (p1Dead && !p2Dead) false else if (p2Dead && !p1Dead) true else p1.score >= p2.score)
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
      game = ArcadeGame.BRICK_BREAKER,
      title = "BRICK BREAKER DUEL",
      subtitle = "Power-Up Drops · 5-Hit Streak Sends Junk Rows",
      bgTop = bgTop,
      bgBottom = bgBottom,
      primaryAccent = accent1,
      secondaryAccent = accent2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P DUEL VS CPU", "Break bricks faster & send junk rows to knock out the AI.", "PLAY VS CPU", accent1, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P SPLIT-SCREEN", "Face-to-face Breakout! 5-brick streaks attack your rival's wall.", "PLAY 2P DUEL", accent2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO HIGH SCORE", "Survive escalating brick waves and chase the #1 score.", "PLAY SOLO", Color(0xFFFACC15), Icons.Filled.EmojiEvents),
        ),
      rules =
        listOf(
          "Slide left & right along your half to bounce the glowing ball.",
          "Catch falling cyan orbs for Wide Paddle or gold orbs for Multi-Ball.",
          "Chain 5 brick hits without missing to drop an extra row on your opponent!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bgTop, bgBottom, bgTop)))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      if (mode != SuiteMode.SOLO) {
        BbBoardView(
          board = p2,
          tick = tick,
          accent = accent2,
          interactive = mode == SuiteMode.TWO_PLAYER,
          modifier = Modifier.weight(1f).fillMaxWidth().then(if (mode == SuiteMode.TWO_PLAYER) Modifier.graphicsLayer { rotationZ = 180f } else Modifier),
        )
      }
      SuiteArenaHudBar(
        leftLabel = "P1 (${p1.lives}❤)",
        leftValue = "${p1.score}",
        leftColor = accent1,
        centerTop = "WAVE ${p1.wave}",
        centerBottom = if (mode == SuiteMode.SOLO) "SOLO" else "STREAK ${p1.streak}/5",
        rightLabel = if (mode == SuiteMode.SOLO) "LIVES" else if (mode == SuiteMode.TWO_PLAYER) "P2 (${p2.lives}❤)" else "CPU (${p2.lives}❤)",
        rightValue = if (mode == SuiteMode.SOLO) "${p1.lives}" else "${p2.score}",
        rightColor = accent2,
        accentBorder = accent1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )
      BbBoardView(
        board = p1,
        tick = tick,
        accent = accent1,
        interactive = true,
        modifier = Modifier.weight(if (mode == SuiteMode.SOLO) 1f else 1.15f).fillMaxWidth(),
      )
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BRICK BREAKER", accent1, bgBottom, { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BRICK_BREAKER,
        headline = if (mode == SuiteMode.SOLO) "RUN COMPLETE!" else if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Wave ${p1.wave} reached",
        accent = if (winnerIsP1 == false) accent2 else accent1,
        bgColor = bgBottom,
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "${if (winnerIsP1 == false) p2.score else p1.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun BbBoardView(board: BbBoard, tick: Int, accent: Color, interactive: Boolean, modifier: Modifier) {
  val rowColors = remember { listOf(Color(0xFFFF4D6D), Color(0xFFFB923C), Color(0xFFFACC15), Color(0xFF34D399), Color(0xFF38BDF8)) }
  Box(
    modifier
      .clip(RoundedCornerShape(16.dp))
      .background(Color(0xFF060B17))
      .border(1.8.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
      .then(
        if (interactive) {
          Modifier.pointerInput(board) {
            awaitPointerEventScope {
              while (true) {
                val ev = awaitPointerEvent()
                val w = size.width.toFloat().coerceAtLeast(1f)
                ev.changes.firstOrNull { it.pressed }?.let {
                  board.paddleTargetX = (it.position.x / w).coerceIn(0f, 1f)
                  it.consume()
                }
              }
            }
          }
        } else Modifier
      ),
  ) {
    Canvas(Modifier.fillMaxSize()) {
      @Suppress("UNUSED_EXPRESSION") tick
      val w = size.width; val h = size.height
      drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF090D1A))))
      with(com.example.suite.SuiteArtKit) {
        drawNeonGridBg(48f, accent, 0.08f)
        val bw = w / BB_COLS; val bh = h * 0.07f; val topOff = h * 0.08f
        for (r in 0 until BB_ROWS) {
          for (c in 0 until BB_COLS) {
            val hp = board.bricks[r * BB_COLS + c]
            if (hp > 0) {
              val col = rowColors[r % rowColors.size]
              drawGlossyBrick(
                topLeft = Offset(c * bw + 4f, topOff + r * bh + 4f),
                size = Size((bw - 8f).coerceAtLeast(2f), (bh - 8f).coerceAtLeast(2f)),
                color = if (hp >= 2) col else col.copy(alpha = 0.78f),
              )
            }
          }
        }
        // Power-up drops
        for (d in board.drops) {
          val pc = if (d.isMulti) Color(0xFFFACC15) else Color(0xFF00E5FF)
          drawCircle(pc.copy(alpha = 0.28f), 16f, Offset(d.x * w, d.y * h))
          drawArcadeStar(Offset(d.x * w, d.y * h), 12f, pc)
        }
        // Metallic glowing paddle
        val halfW = (if (board.wideTimer > 0f) 0.19f else 0.135f) * w
        val px = board.paddleX * w
        drawRoundRect(accent.copy(alpha = 0.30f), Offset(px - halfW - 4f, h * 0.87f - 4f), Size(halfW * 2f + 8f, h * 0.04f + 8f), CornerRadius(14f, 14f))
        drawRoundRect(Brush.verticalGradient(listOf(Color.White, accent, accent), startY = h * 0.87f, endY = h * 0.91f), Offset(px - halfW, h * 0.87f), Size(halfW * 2f, h * 0.04f), CornerRadius(12f, 12f))
        // Glossy Balls
        for (b in board.balls) {
          drawCircle(accent.copy(alpha = 0.28f), 17f, Offset(b.x * w, b.y * h))
          drawGlossyOrb(Offset(b.x * w, b.y * h), 9.5f, Color.White, accent)
        }
      }
    }
  }
}
