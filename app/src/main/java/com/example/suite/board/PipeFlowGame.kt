package com.example.suite.board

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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import kotlin.random.Random

private const val PIPE_N = 5
// Bitmask: 1=Up, 2=Right, 4=Down, 8=Left
private fun rotateMask(mask: Int, steps: Int): Int {
  var m = mask
  repeat(steps % 4) {
    var next = 0
    if (m and 1 != 0) next = next or 2
    if (m and 2 != 0) next = next or 4
    if (m and 4 != 0) next = next or 8
    if (m and 8 != 0) next = next or 1
    m = next
  }
  return m
}

private data class PipeTile(val baseMask: Int, var rot: Int) {
  val mask: Int get() = rotateMask(baseMask, rot)
}

private fun generatePipeGrid(): Array<PipeTile> {
  // Carve a guaranteed winding path from (0,0) to (4,4)
  val path = mutableListOf<Pair<Int, Int>>()
  var r = 0; var c = 0
  path.add(r to c)
  while (r < PIPE_N - 1 || c < PIPE_N - 1) {
    val goDown = if (r == PIPE_N - 1) false else if (c == PIPE_N - 1) true else Random.nextBoolean()
    if (goDown) r++ else c++
    path.add(r to c)
  }
  val req = IntArray(PIPE_N * PIPE_N)
  req[0] = req[0] or 8 // Source enters left
  req[PIPE_N * PIPE_N - 1] = req[PIPE_N * PIPE_N - 1] or 2 // Terminal exits right
  for (i in 0 until path.lastIndex) {
    val (r1, c1) = path[i]
    val (r2, c2) = path[i + 1]
    if (r2 == r1 + 1) { req[r1 * PIPE_N + c1] = req[r1 * PIPE_N + c1] or 4; req[r2 * PIPE_N + c2] = req[r2 * PIPE_N + c2] or 1 }
    if (c2 == c1 + 1) { req[r1 * PIPE_N + c1] = req[r1 * PIPE_N + c1] or 2; req[r2 * PIPE_N + c2] = req[r2 * PIPE_N + c2] or 8 }
  }
  return Array(PIPE_N * PIPE_N) { idx ->
    val base = if (req[idx] != 0) req[idx] else if (Random.nextBoolean()) 5 else 3 // straight or elbow filler
    PipeTile(base, Random.nextInt(4))
  }
}

private fun computePowered(tiles: Array<PipeTile>): BooleanArray {
  val vis = BooleanArray(PIPE_N * PIPE_N)
  val q = ArrayDeque<Int>()
  if (tiles[0].mask and 8 != 0) {
    vis[0] = true
    q.add(0)
  }
  while (q.isNotEmpty()) {
    val cur = q.removeFirst()
    val r = cur / PIPE_N; val c = cur % PIPE_N
    val m = tiles[cur].mask
    val neighbors = listOf(Triple(-1, 0, 1 to 4), Triple(0, 1, 2 to 8), Triple(1, 0, 4 to 1), Triple(0, -1, 8 to 2))
    for ((dr, dc, bits) in neighbors) {
      val nr = r + dr; val nc = c + dc
      if (nr in 0 until PIPE_N && nc in 0 until PIPE_N) {
        val ni = nr * PIPE_N + nc
        if (!vis[ni] && (m and bits.first != 0) && (tiles[ni].mask and bits.second != 0)) {
          vis[ni] = true
          q.add(ni)
        }
      }
    }
  }
  return vis
}

@Composable
fun PipeFlowGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var tiles by remember { mutableStateOf(generatePipeGrid()) }
  var powered by remember { mutableStateOf(computePowered(tiles)) }
  var level by remember { mutableIntStateOf(1) }
  var score by remember { mutableIntStateOf(0) }
  var timeLeft by remember { mutableFloatStateOf(45f) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF06B6D4)
  val c2 = Color(0xFF34D399)
  val bg = Color(0xFF041219)

  fun nextLevel() {
    val g = generatePipeGrid()
    tiles = g
    powered = computePowered(g)
    timeLeft = (45f - level * 2f).coerceAtLeast(22f)
    tick++
  }

  fun start(ignored: SuiteMode = SuiteMode.SOLO) {
    level = 1
    score = 0
    nextLevel()
    screen = MatchScreen.PLAYING
  }

  fun rotateTile(idx: Int) {
    tiles[idx].rot = (tiles[idx].rot + 1) % 4
    powered = computePowered(tiles)
    tick++
    if (powered[PIPE_N * PIPE_N - 1] && (tiles[PIPE_N * PIPE_N - 1].mask and 2 != 0)) {
      score += 200 + (timeLeft.toInt() * 10)
      level++
      nextLevel()
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timeLeft -= dt
    if (timeLeft <= 0f) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.PIPE_FLOW, null, false, true, score, modeTag = "SOLO", detail = "LVL $level")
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
      game = ArcadeGame.PIPE_FLOW,
      title = "PIPE FLOW",
      subtitle = "Rotate Glowing Conduits · Beat the Power Timer",
      bgTop = bg,
      bgBottom = Color(0xFF082F49),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes = listOf(SuiteModeOption(SuiteMode.SOLO, "CIRCUIT RUSH", "Link top-left power to bottom-right exit across endless levels.", "PLAY PUZZLE", c1, Icons.Filled.Person)),
      rules =
        listOf(
          "Tap any conduit tile to rotate it 90° clockwise.",
          "Connected pipes glow bright cyan straight from the top-left power source.",
          "Energize the bottom-right exit port before the countdown hits zero!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
      SuiteArenaHudBar(
        leftLabel = "SCORE",
        leftValue = "$score",
        leftColor = c2,
        centerTop = "LEVEL $level",
        centerBottom = "TAP TO ROTATE",
        rightLabel = "TIME",
        rightValue = "${timeLeft.toInt()}s",
        rightColor = if (timeLeft < 10f) Color(0xFFEF4444) else c1,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Column(
        Modifier
          .fillMaxWidth()
          .aspectRatio(1f)
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xFF061A26))
          .border(2.dp, c1.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
          .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        for (r in 0 until PIPE_N) {
          Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (c in 0 until PIPE_N) {
              val idx = r * PIPE_N + c
              val on = powered[idx]
              val col = if (on) c1 else Color(0xFF475569)
              Box(
                Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color(0xFF0F293A))
                  .border(1.2.dp, if (idx == 0 || idx == PIPE_N * PIPE_N - 1) c2 else col.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                  .clickable { rotateTile(idx) },
              ) {
                Canvas(Modifier.fillMaxSize()) {
                  @Suppress("UNUSED_EXPRESSION") tick
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val m = tiles[idx].mask
                  val stroke = minOf(size.width, size.height) * 0.28f
                  val isSource = idx == 0
                  val isExit = idx == PIPE_N * PIPE_N - 1
                  // Outer metallic casing
                  val outer = if (on) Color(0xFF0E7490) else Color(0xFF1E293B)
                  if (m and 1 != 0) drawLine(outer, Offset(cx, cy), Offset(cx, 0f), stroke + 8f, StrokeCap.Butt)
                  if (m and 2 != 0) drawLine(outer, Offset(cx, cy), Offset(size.width, cy), stroke + 8f, StrokeCap.Butt)
                  if (m and 4 != 0) drawLine(outer, Offset(cx, cy), Offset(cx, size.height), stroke + 8f, StrokeCap.Butt)
                  if (m and 8 != 0) drawLine(outer, Offset(cx, cy), Offset(0f, cy), stroke + 8f, StrokeCap.Butt)
                  // Energy glow halo when powered
                  if (on) {
                    val glow = c1.copy(alpha = 0.35f)
                    if (m and 1 != 0) drawLine(glow, Offset(cx, cy), Offset(cx, 0f), stroke + 16f, StrokeCap.Round)
                    if (m and 2 != 0) drawLine(glow, Offset(cx, cy), Offset(size.width, cy), stroke + 16f, StrokeCap.Round)
                    if (m and 4 != 0) drawLine(glow, Offset(cx, cy), Offset(cx, size.height), stroke + 16f, StrokeCap.Round)
                    if (m and 8 != 0) drawLine(glow, Offset(cx, cy), Offset(0f, cy), stroke + 16f, StrokeCap.Round)
                  }
                  // Main pipe core
                  if (m and 1 != 0) drawLine(col, Offset(cx, cy), Offset(cx, 0f), stroke, StrokeCap.Round)
                  if (m and 2 != 0) drawLine(col, Offset(cx, cy), Offset(size.width, cy), stroke, StrokeCap.Round)
                  if (m and 4 != 0) drawLine(col, Offset(cx, cy), Offset(cx, size.height), stroke, StrokeCap.Round)
                  if (m and 8 != 0) drawLine(col, Offset(cx, cy), Offset(0f, cy), stroke, StrokeCap.Round)
                  // Inner specular highlight
                  val sheen = if (on) Color(0xFFE0F2FE).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.22f)
                  val inner = stroke * 0.30f
                  if (m and 1 != 0) drawLine(sheen, Offset(cx, cy), Offset(cx, 0f), inner, StrokeCap.Round)
                  if (m and 2 != 0) drawLine(sheen, Offset(cx, cy), Offset(size.width, cy), inner, StrokeCap.Round)
                  if (m and 4 != 0) drawLine(sheen, Offset(cx, cy), Offset(cx, size.height), inner, StrokeCap.Round)
                  if (m and 8 != 0) drawLine(sheen, Offset(cx, cy), Offset(0f, cy), inner, StrokeCap.Round)
                  // Joint hub collar
                  drawCircle(outer, stroke * 0.66f, Offset(cx, cy))
                  drawCircle(if (isSource || isExit) c2 else if (on) Color(0xFF22D3EE) else Color(0xFF64748B), stroke * 0.48f, Offset(cx, cy))
                  drawCircle(if (on || isSource) Color.White else Color(0xFFCBD5E1), stroke * 0.22f, Offset(cx - stroke * 0.10f, cy - stroke * 0.10f))
                }
              }
            }
          }
        }
      }

      Box {}
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("PIPE FLOW", c1, Color(0xFF082F49), { screen = MatchScreen.PLAYING }, { start() }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.PIPE_FLOW,
        headline = "TIME'S UP!",
        summary = "Reached Level $level",
        accent = c2,
        bgColor = Color(0xFF082F49),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start() },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
