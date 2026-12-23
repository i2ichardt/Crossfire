package com.example.suite.board

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import kotlin.random.Random

private fun tileColor(v: Int): Color =
  when (v) {
    0 -> Color(0xFF1E293B)
    2 -> Color(0xFF334155)
    4 -> Color(0xFF0EA5E9)
    8 -> Color(0xFF06B6D4)
    16 -> Color(0xFF10B981)
    32 -> Color(0xFF84CC16)
    64 -> Color(0xFFFACC15)
    128 -> Color(0xFFF97316)
    256 -> Color(0xFFEF4444)
    512 -> Color(0xFFEC4899)
    1024 -> Color(0xFFA855F7)
    else -> Color(0xFFFDE047)
  }

private fun spawnTile(grid: IntArray) {
  val empty = grid.indices.filter { grid[it] == 0 }
  if (empty.isEmpty()) return
  grid[empty.random()] = if (Random.nextFloat() < 0.88f) 2 else 4
}

private fun slideRow(row: IntArray): Pair<IntArray, Int> {
  val nonZero = row.filter { it != 0 }.toMutableList()
  val out = IntArray(4)
  var gain = 0
  var write = 0
  var i = 0
  while (i < nonZero.size) {
    if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
      val merged = nonZero[i] * 2
      out[write++] = merged
      gain += merged
      i += 2
    } else {
      out[write++] = nonZero[i]
      i++
    }
  }
  return out to gain
}

private fun moveGrid(src: IntArray, dir: Int): Triple<IntArray, Int, Boolean> {
  // 0=Left, 1=Right, 2=Up, 3=Down
  val dst = src.copyOf()
  var totalGain = 0
  var changed = false
  for (i in 0 until 4) {
    val line =
      IntArray(4) { j ->
        when (dir) {
          0 -> src[i * 4 + j]
          1 -> src[i * 4 + (3 - j)]
          2 -> src[j * 4 + i]
          else -> src[(3 - j) * 4 + i]
        }
      }
    val (slid, g) = slideRow(line)
    totalGain += g
    for (j in 0 until 4) {
      val idx =
        when (dir) {
          0 -> i * 4 + j
          1 -> i * 4 + (3 - j)
          2 -> j * 4 + i
          else -> (3 - j) * 4 + i
        }
      if (dst[idx] != slid[j]) changed = true
      dst[idx] = slid[j]
    }
  }
  return Triple(dst, totalGain, changed)
}

private fun hasAnyMove(grid: IntArray): Boolean {
  if (grid.any { it == 0 }) return true
  for (r in 0 until 4) for (c in 0 until 4) {
    val v = grid[r * 4 + c]
    if (c + 1 < 4 && grid[r * 4 + c + 1] == v) return true
    if (r + 1 < 4 && grid[(r + 1) * 4 + c] == v) return true
  }
  return false
}

@Composable
fun Merge2048GameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var grid by remember { mutableStateOf(IntArray(16)) }
  var score by remember { mutableIntStateOf(0) }
  var p1RoundScore by remember { mutableIntStateOf(0) }
  var p2Turn by remember { mutableStateOf(false) }
  var timeLeft by remember { mutableFloatStateOf(60f) }

  val c1 = Color(0xFFFACC15)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF0B1120)

  fun resetBoard() {
    val g = IntArray(16)
    spawnTile(g); spawnTile(g)
    grid = g
    score = 0
    timeLeft = 60f
  }

  fun start(m: SuiteMode) {
    mode = m
    p1RoundScore = 0
    p2Turn = false
    resetBoard()
    screen = MatchScreen.PLAYING
  }

  fun finishRun() {
    if (mode == SuiteMode.TWO_PLAYER && !p2Turn) {
      p1RoundScore = score
      p2Turn = true
      resetBoard()
      return
    }
    screen = MatchScreen.VICTORY
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.MERGE_2048,
      winnerIsP1 = if (mode == SuiteMode.TWO_PLAYER) p1RoundScore >= score else null,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = mode == SuiteMode.SOLO,
      p1Score = if (mode == SuiteMode.TWO_PLAYER) p1RoundScore else score,
      p2Score = if (mode == SuiteMode.TWO_PLAYER) score else 0,
      modeTag = mode.shortLabel,
      detail = "MAX ${grid.maxOrNull() ?: 0}",
    )
  }

  fun doMove(dir: Int) {
    val (next, gain, changed) = moveGrid(grid, dir)
    if (!changed) return
    spawnTile(next)
    grid = next
    score += gain
    if (!hasAnyMove(next)) finishRun()
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING && mode == SuiteMode.TWO_PLAYER) { dt ->
    timeLeft -= dt
    if (timeLeft <= 0f) finishRun()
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
      game = ArcadeGame.MERGE_2048,
      title = "2048 MERGE DUEL",
      subtitle = "Sliding Number Puzzle · Solo Zen or 60s 2P Race",
      bgTop = bg,
      bgBottom = Color(0xFF1E293B),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO ZEN", "Slide and merge tiles to build the legendary 2048 tile.", "PLAY SOLO", c1, Icons.Filled.Person),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P 60s BLITZ", "Take 60-second turns racing for the highest score!", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Swipe in any direction or tap the arrow controls below to slide every tile.",
          "Matching tiles fuse together into double value and score points.",
          "Reach 2048+ or outscore your rival before time runs out!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
      SuiteArenaHudBar(
        leftLabel = if (p2Turn) "P2 SCORE" else "SCORE",
        leftValue = "$score",
        leftColor = c1,
        centerTop = if (mode == SuiteMode.TWO_PLAYER) "${timeLeft.toInt()}s" else "MAX ${grid.maxOrNull() ?: 0}",
        centerBottom = if (p2Turn) "P1 GOT $p1RoundScore" else "SWIPE TO MERGE",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "TURN" else "BEST",
        rightValue = if (mode == SuiteMode.TWO_PLAYER) (if (p2Turn) "P2" else "P1") else "${maxOf(score, SuiteStatsStore.statsOf(ArcadeGame.MERGE_2048).highScore)}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      var dragConsumed by remember { mutableStateOf(false) }
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0F172A))
            .border(2.dp, c1.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(8.dp)
            .pointerInput(screen) {
              detectDragGestures(
                onDragStart = { dragConsumed = false },
                onDrag = { change, drag ->
                  if (dragConsumed) return@detectDragGestures
                  if (abs(drag.x) > 18f || abs(drag.y) > 18f) {
                    dragConsumed = true
                    change.consume()
                    if (abs(drag.x) > abs(drag.y)) doMove(if (drag.x < 0) 0 else 1)
                    else doMove(if (drag.y < 0) 2 else 3)
                  }
                },
              )
            },
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        for (r in 0 until 4) {
          Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (c in 0 until 4) {
              val v = grid[r * 4 + c]
              Box(
                Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .clip(RoundedCornerShape(12.dp))
                  .background(tileColor(v)),
                contentAlignment = Alignment.Center,
              ) {
                if (v > 0) {
                  Text(
                    "$v",
                    color = if (v >= 64 && v <= 128) Color.Black else Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = if (v >= 1024) 20.sp else 26.sp,
                  )
                }
              }
            }
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("◀" to 0, "▲" to 2, "▼" to 3, "▶" to 1).forEach { (lbl, dir) ->
          Button(
            onClick = { doMove(dir) },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B), contentColor = c1),
          ) { Text(lbl, fontSize = 18.sp, fontWeight = FontWeight.Black) }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("2048 MERGE", c1, Color(0xFF1E293B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.MERGE_2048,
        headline = if (mode == SuiteMode.TWO_PLAYER) (if (p1RoundScore >= score) "PLAYER 1 WINS!" else "PLAYER 2 WINS!") else "RUN COMPLETE",
        summary = if (mode == SuiteMode.TWO_PLAYER) "Score $p1RoundScore – $score" else "Max Tile ${grid.maxOrNull() ?: 0}",
        accent = c1,
        bgColor = Color(0xFF1E293B),
        primaryStatLabel = "BEST SCORE",
        primaryStatValue = "${maxOf(score, p1RoundScore)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
