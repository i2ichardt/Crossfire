package com.example.suite.arcade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlin.random.Random

private val MAZE_TEMPLATE =
  listOf(
    "###############",
    "#o.....#.....o#",
    "#.###.###.###.#",
    "#.............#",
    "#.###.#.#.###.#",
    "#.....#.#.....#",
    "###.###.###.###",
    "#......G......#",
    "#.###.###.###.#",
    "#...#.....#...#",
    "###.#.###.#.###",
    "#.............#",
    "#.###.###.###.#",
    "#o....P......o#",
    "###############",
  )

private data class McGhost(var x: Int, var y: Int, val color: Color)

private class MazeChompState(val isCoop: Boolean) {
  val rows = MAZE_TEMPLATE.size
  val cols = MAZE_TEMPLATE[0].length
  val pellets = IntArray(rows * cols) // 0 none, 1 dot, 2 power
  var px = 6; var py = 13; var pDir = 1; var pWant = 1
  var p2x = 8; var p2y = 13; var p2Dir = 3; var p2Want = 3
  val ghosts =
    listOf(
      McGhost(7, 7, Color(0xFFFF4D6D)),
      McGhost(6, 7, Color(0xFF00E5FF)),
      McGhost(8, 7, Color(0xFFF472B6)),
    )
  var score = 0; var lives = 3; var powerTimer = 0f; var accum = 0f; var ghostAccum = 0f; var wave = 1

  init { loadPellets() }

  fun loadPellets() {
    for (r in 0 until rows) for (c in 0 until cols) {
      val ch = MAZE_TEMPLATE[r][c]
      pellets[r * cols + c] = when (ch) { '.' -> 1; 'o' -> 2; else -> 0 }
    }
  }

  fun isWall(x: Int, y: Int): Boolean =
    x !in 0 until cols || y !in 0 until rows || MAZE_TEMPLATE[y][x] == '#'

  private fun dx(d: Int) = when (d) { 1 -> 1; 3 -> -1; else -> 0 }
  private fun dy(d: Int) = when (d) { 0 -> -1; 2 -> 1; else -> 0 }

  fun step(dt: Float): Boolean {
    if (powerTimer > 0f) powerTimer = (powerTimer - dt).coerceAtLeast(0f)
    accum += dt; ghostAccum += dt

    if (accum >= 0.16f) {
      accum = 0f
      // Move P1
      if (!isWall(px + dx(pWant), py + dy(pWant))) pDir = pWant
      if (!isWall(px + dx(pDir), py + dy(pDir))) { px += dx(pDir); py += dy(pDir) }
      eatAt(px, py)
      // Move P2 in co-op
      if (isCoop) {
        if (!isWall(p2x + dx(p2Want), p2y + dy(p2Want))) p2Dir = p2Want
        if (!isWall(p2x + dx(p2Dir), p2y + dy(p2Dir))) { p2x += dx(p2Dir); p2y += dy(p2Dir) }
        eatAt(p2x, p2y)
      }
      if (pellets.all { it == 0 }) {
        wave++; score += 500; loadPellets()
      }
    }

    if (ghostAccum >= (if (powerTimer > 0f) 0.34f else 0.24f)) {
      ghostAccum = 0f
      for (g in ghosts) {
        val opts = (0..3).filter { !isWall(g.x + dx(it), g.y + dy(it)) }
        if (opts.isNotEmpty()) {
          val picked =
            if (powerTimer > 0f) opts.maxByOrNull { abs(g.x + dx(it) - px) + abs(g.y + dy(it) - py) } ?: opts[0]
            else if (Random.nextFloat() < 0.65f) opts.minByOrNull { abs(g.x + dx(it) - px) + abs(g.y + dy(it) - py) } ?: opts[0]
            else opts[Random.nextInt(opts.size)]
          g.x += dx(picked); g.y += dy(picked)
        }
      }
    }

    for (g in ghosts) {
      val hitP1 = g.x == px && g.y == py
      val hitP2 = isCoop && g.x == p2x && g.y == p2y
      if (hitP1 || hitP2) {
        if (powerTimer > 0f) {
          score += 200; g.x = 7; g.y = 7
        } else {
          lives--
          if (lives <= 0) return true
          px = 6; py = 13; p2x = 8; p2y = 13; g.x = 7; g.y = 7
        }
      }
    }
    return false
  }

  private fun eatAt(x: Int, y: Int) {
    val idx = y * cols + x
    when (pellets[idx]) {
      1 -> { pellets[idx] = 0; score += 10 }
      2 -> { pellets[idx] = 0; score += 50; powerTimer = 6.5f }
    }
  }
}

@Composable
fun MazeChompGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var state by remember { mutableStateOf(MazeChompState(false)) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFFACC15)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF050816)

  fun start(m: SuiteMode) {
    mode = m; state = MazeChompState(isCoop = m == SuiteMode.COOP); screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val dead = state.step(dt)
    tick++
    if (dead) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.MAZE_CHOMP,
        winnerIsP1 = true,
        isTwoPlayer = mode == SuiteMode.COOP,
        isSoloOrCoop = true,
        p1Score = state.score,
        modeTag = mode.shortLabel,
        detail = "Wave ${state.wave}",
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
      game = ArcadeGame.MAZE_CHOMP,
      title = "MAZE CHOMP",
      subtitle = "Power Pellets · Ghost Chase · Co-Op Clear",
      bgTop = bg,
      bgBottom = Color(0xFF0C1538),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO HIGH SCORE", "Chomp every dot, grab power pellets & dodge ghosts!", "PLAY SOLO", c1, Icons.Filled.EmojiEvents),
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP CLEAR", "Two chompers clear the maze together for mega scores.", "PLAY CO-OP", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Use the D-Pad buttons to guide your chomper through the neon maze.",
          "Eat big pulsing Power Pellets to turn ghosts blue — chomp them for +200 pts!",
          "Clear all pellets to advance to the next maze wave.",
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
        centerTop = if (state.powerTimer > 0f) "POWER ${state.powerTimer.toInt()}s!" else "WAVE ${state.wave}",
        centerBottom = "${state.pellets.count { it > 0 }} LEFT",
        rightLabel = "LIVES",
        rightValue = "❤".repeat(state.lives.coerceAtLeast(0)),
        rightColor = Color(0xFFFF4D6D),
        accentBorder = c2,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xFF020617))
          .border(2.dp, Color(0xFF3B82F6).copy(alpha = 0.7f), RoundedCornerShape(18.dp))
          .padding(6.dp),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val cw = size.width / state.cols
          val ch = size.height / state.rows
          for (r in 0 until state.rows) for (c in 0 until state.cols) {
            if (MAZE_TEMPLATE[r][c] == '#') {
              drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFF3B82F6), Color(0xFF1E3A8A)), startY = r * ch, endY = (r + 1) * ch),
                Offset(c * cw + 1.5f, r * ch + 1.5f),
                Size((cw - 3f).coerceAtLeast(2f), (ch - 3f).coerceAtLeast(2f)),
                androidx.compose.ui.geometry.CornerRadius(6f),
              )
            } else {
              val p = state.pellets[r * state.cols + c]
              val center = Offset((c + 0.5f) * cw, (r + 0.5f) * ch)
              if (p == 1) drawCircle(Color(0xFFFEF08A), 4.2f, center)
              if (p == 2) {
                drawCircle(Color(0xFFFACC15).copy(alpha = 0.32f), 13f, center)
                drawCircle(Color(0xFFFEF08A), 8.5f, center)
              }
            }
          }
          // Glossy Chomper P1 / P2
          val pr = minOf(cw, ch) * 0.44f
          val p1c = Offset((state.px + 0.5f) * cw, (state.py + 0.5f) * ch)
          drawArc(c1, 28f, 304f, true, p1c - Offset(pr, pr), Size(pr * 2f, pr * 2f))
          drawCircle(Color(0xFF0F172A), pr * 0.18f, p1c + Offset(pr * 0.12f, -pr * 0.42f))
          if (state.isCoop) {
            val p2c = Offset((state.p2x + 0.5f) * cw, (state.p2y + 0.5f) * ch)
            drawArc(c2, 28f, 304f, true, p2c - Offset(pr, pr), Size(pr * 2f, pr * 2f))
            drawCircle(Color(0xFF0F172A), pr * 0.18f, p2c + Offset(pr * 0.12f, -pr * 0.42f))
          }
          // Cute ghosts
          with(com.example.suite.coop.CoopArtKit) {
            val gs = (minOf(cw, ch) / 68f).coerceIn(0.32f, 0.72f)
            for (g in state.ghosts) {
              val col = if (state.powerTimer > 0f) Color(0xFF38BDF8) else g.color
              drawCuteGhost(Offset((g.x + 0.5f) * cw, (g.y + 0.5f) * ch), gs, col)
            }
          }
        }
      }

      // Controls below playfield
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        CompactDpad(c1) { state.pWant = it }
        if (mode == SuiteMode.COOP) CompactDpad(c2) { state.p2Want = it }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("MAZE CHOMP", c1, Color(0xFF0C1538), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.MAZE_CHOMP,
        headline = "MAZE OVER!",
        summary = "Reached Wave ${state.wave}",
        accent = c1,
        bgColor = Color(0xFF0C1538),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun CompactDpad(accent: Color, onDir: (Int) -> Unit) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    DpadKey("▲", accent) { onDir(0) }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      DpadKey("◀", accent) { onDir(3) }
      DpadKey("▼", accent) { onDir(2) }
      DpadKey("▶", accent) { onDir(1) }
    }
  }
}

@Composable
private fun DpadKey(symbol: String, accent: Color, onClick: () -> Unit) {
  Box(
    Modifier
      .minimumInteractiveComponentSize()
      .size(50.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(accent.copy(alpha = 0.22f))
      .border(1.5.dp, accent, RoundedCornerShape(12.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(symbol, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
  }
}
