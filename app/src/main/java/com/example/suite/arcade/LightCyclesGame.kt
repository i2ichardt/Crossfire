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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.random.Random

private const val LC_COLS = 36
private const val LC_ROWS = 44

private class LightCycleState {
  val grid = IntArray(LC_COLS * LC_ROWS) // 0=empty, 1=p1, 2=p2
  var p1X = LC_COLS / 2; var p1Y = LC_ROWS - 8; var p1Dir = 0 // 0=U, 1=R, 2=D, 3=L
  var p2X = LC_COLS / 2; var p2Y = 7; var p2Dir = 2
  var p1PendingTurn = 0; var p2PendingTurn = 0
  var p1Score = 0; var p2Score = 0
  var round = 1
  var surviveTicks = 0
  var accum = 0f

  init { resetRound() }

  fun resetRound() {
    grid.fill(0)
    p1X = LC_COLS / 2; p1Y = LC_ROWS - 8; p1Dir = 0; p1PendingTurn = 0
    p2X = LC_COLS / 2; p2Y = 7; p2Dir = 2; p2PendingTurn = 0
    grid[p1Y * LC_COLS + p1X] = 1
    grid[p2Y * LC_COLS + p2X] = 2
    surviveTicks = 0
    accum = 0f
  }

  private fun dx(d: Int) = when (d) { 1 -> 1; 3 -> -1; else -> 0 }
  private fun dy(d: Int) = when (d) { 0 -> -1; 2 -> 1; else -> 0 }

  private fun blocked(x: Int, y: Int): Boolean =
    x !in 0 until LC_COLS || y !in 0 until LC_ROWS || grid[y * LC_COLS + x] != 0

  private fun chooseCpuDir(): Int {
    val opts = listOf(p2Dir, (p2Dir + 1) % 4, (p2Dir + 3) % 4)
    val safe = opts.filter { !blocked(p2X + dx(it), p2Y + dy(it)) }
    if (safe.isEmpty()) return p2Dir
    // Look ahead distance for open space
    return safe.maxByOrNull { d ->
      var dist = 0; var tx = p2X; var ty = p2Y
      while (dist < 16 && !blocked(tx + dx(d), ty + dy(d))) { tx += dx(d); ty += dy(d); dist++ }
      dist + if (d == p2Dir) 1 else 0
    } ?: safe[Random.nextInt(safe.size)]
  }

  // Returns: 0 ongoing, 1 p1 wins round, 2 p2 wins round, 3 draw
  fun stepTick(isCpu: Boolean): Int {
    surviveTicks++
    if (p1PendingTurn != 0) { p1Dir = (p1Dir + p1PendingTurn + 4) % 4; p1PendingTurn = 0 }
    if (isCpu) {
      p2Dir = chooseCpuDir()
    } else if (p2PendingTurn != 0) {
      p2Dir = (p2Dir + p2PendingTurn + 4) % 4; p2PendingTurn = 0
    }
    val nx1 = p1X + dx(p1Dir); val ny1 = p1Y + dy(p1Dir)
    val nx2 = p2X + dx(p2Dir); val ny2 = p2Y + dy(p2Dir)
    val headOn = nx1 == nx2 && ny1 == ny2
    val c1 = blocked(nx1, ny1) || headOn
    val c2 = blocked(nx2, ny2) || headOn
    if (c1 && c2) return 3
    if (c1) return 2
    if (c2) return 1
    p1X = nx1; p1Y = ny1; p2X = nx2; p2Y = ny2
    grid[p1Y * LC_COLS + p1X] = 1
    grid[p2Y * LC_COLS + p2X] = 2
    return 0
  }
}

@Composable
fun LightCyclesGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var state by remember { mutableStateOf(LightCycleState()) }
  var tick by remember { mutableIntStateOf(0) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF00F0FF)
  val c2 = Color(0xFFFF6B35)
  val bg = Color(0xFF040914)

  fun start(m: SuiteMode) {
    mode = m
    state = LightCycleState()
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    state.accum += dt
    val interval = 0.088f
    while (state.accum >= interval) {
      state.accum -= interval
      val res = state.stepTick(isCpu = mode == SuiteMode.CPU)
      tick++
      if (res != 0) {
        if (res == 1) state.p1Score++ else if (res == 2) state.p2Score++
        if (state.p1Score >= 3 || state.p2Score >= 3) {
          val p1Win = state.p1Score >= state.p2Score
          winnerIsP1 = p1Win
          screen = MatchScreen.VICTORY
          SuiteStatsStore.recordMatch(
            game = ArcadeGame.LIGHT_CYCLES,
            winnerIsP1 = p1Win,
            isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
            isSoloOrCoop = false,
            p1Score = state.p1Score * 100 + state.surviveTicks,
            p2Score = state.p2Score * 100,
            modeTag = mode.shortLabel,
            detail = "${state.p1Score}-${state.p2Score}",
          )
        } else {
          state.round++
          state.resetRound()
        }
        break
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
      game = ArcadeGame.LIGHT_CYCLES,
      title = "LIGHT CYCLES",
      subtitle = "Neon Trail Survival · First to 3 Rounds Wins",
      bgTop = bg,
      bgBottom = Color(0xFF0A1429),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Cut off the smart neon AI cycle with your light wall.", "PLAY VS CPU", c1, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P SHARED ARENA", "Head-to-head tabletop Light Cycles with Left/Right turn pads.", "PLAY 2P DUEL", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Your neon cycle never stops moving and leaves a solid laser wall behind it.",
          "Tap LEFT or RIGHT on your control bar to turn 90° relative to your heading.",
          "Force your opponent to crash into a wall or trail. First to 3 rounds wins!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (mode == SuiteMode.TWO_PLAYER) {
        Row(Modifier.fillMaxWidth().height(54.dp).graphicsLayer { rotationZ = 180f }, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          CycleTurnButton("◀ TURN LEFT", c2, Modifier.weight(1f)) { state.p2PendingTurn = -1 }
          CycleTurnButton("TURN RIGHT ▶", c2, Modifier.weight(1f)) { state.p2PendingTurn = 1 }
        }
      }

      SuiteArenaHudBar(
        leftLabel = "P1",
        leftValue = "${state.p1Score}",
        leftColor = c1,
        centerTop = "ROUND ${state.round}",
        centerBottom = "FIRST TO 3",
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
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF030712))
          .border(2.dp, c1.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          drawRect(Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF08142B), Color(0xFF020617))))
          val cw = size.width / LC_COLS
          val ch = size.height / LC_ROWS
          for (x in 0..LC_COLS step 4) {
            drawLine(c1.copy(alpha = 0.14f), Offset(x * cw, 0f), Offset(x * cw, size.height), 1.5f)
          }
          for (y in 0..LC_ROWS step 4) {
            drawLine(c1.copy(alpha = 0.14f), Offset(0f, y * ch), Offset(size.width, y * ch), 1.5f)
          }
          for (y in 0 until LC_ROWS) {
            val rowOff = y * LC_COLS
            for (x in 0 until LC_COLS) {
              val v = state.grid[rowOff + x]
              if (v != 0) {
                val col = if (v == 1) c1 else c2
                drawRect(col.copy(alpha = 0.35f), Offset(x * cw - 1f, y * ch - 1f), Size(cw + 2f, ch + 2f))
                drawRect(col, Offset(x * cw + 1f, y * ch + 1f), Size((cw - 2f).coerceAtLeast(1f), (ch - 2f).coerceAtLeast(1f)))
              }
            }
          }
          // Glowing cycle heads
          val h1 = Offset((state.p1X + 0.5f) * cw, (state.p1Y + 0.5f) * ch)
          val h2 = Offset((state.p2X + 0.5f) * cw, (state.p2Y + 0.5f) * ch)
          drawCircle(c1.copy(alpha = 0.45f), cw * 1.4f, h1)
          drawCircle(Color.White, cw * 0.65f, h1)
          drawCircle(c2.copy(alpha = 0.45f), cw * 1.4f, h2)
          drawCircle(Color.White, cw * 0.65f, h2)
        }
      }

      Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CycleTurnButton("◀ TURN LEFT", c1, Modifier.weight(1f)) { state.p1PendingTurn = -1 }
        CycleTurnButton("TURN RIGHT ▶", c1, Modifier.weight(1f)) { state.p1PendingTurn = 1 }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("LIGHT CYCLES", c1, Color(0xFF0A1429), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.LIGHT_CYCLES,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Final Score ${state.p1Score} – ${state.p2Score}",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF0A1429),
        primaryStatLabel = "SCORE",
        primaryStatValue = "${maxOf(state.p1Score, state.p2Score) * 100 + state.surviveTicks}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun CycleTurnButton(label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
  Box(
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(14.dp))
      .background(color.copy(alpha = 0.22f))
      .border(1.8.dp, color, RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
  }
}
