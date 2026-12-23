package com.example.suite.board

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArcadeGame
import com.example.model.MatchScreen
import com.example.suite.SuiteArenaHudBar
import com.example.suite.SuiteLobbyScreen
import com.example.suite.SuiteMode
import com.example.suite.SuiteModeOption
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore

private const val REV_N = 8
private val REV_DIRS = listOf(-1 to -1, -1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to -1, 1 to 0, 1 to 1)

private fun newReversiBoard(): IntArray =
  IntArray(REV_N * REV_N).also {
    it[3 * REV_N + 3] = 2; it[3 * REV_N + 4] = 1
    it[4 * REV_N + 3] = 1; it[4 * REV_N + 4] = 2
  }

private fun flippedCells(board: IntArray, idx: Int, player: Int): List<Int> {
  if (board[idx] != 0) return emptyList()
  val r = idx / REV_N; val c = idx % REV_N; val opp = 3 - player
  val all = ArrayList<Int>()
  for ((dr, dc) in REV_DIRS) {
    val line = ArrayList<Int>()
    var nr = r + dr; var nc = c + dc
    while (nr in 0 until REV_N && nc in 0 until REV_N && board[nr * REV_N + nc] == opp) {
      line.add(nr * REV_N + nc); nr += dr; nc += dc
    }
    if (line.isNotEmpty() && nr in 0 until REV_N && nc in 0 until REV_N && board[nr * REV_N + nc] == player) {
      all.addAll(line)
    }
  }
  return all
}

private fun legalMoves(board: IntArray, player: Int): List<Int> =
  (0 until REV_N * REV_N).filter { flippedCells(board, it, player).isNotEmpty() }

@Composable
fun ReversiGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var board by remember { mutableStateOf(newReversiBoard()) }
  var p1Turn by remember { mutableStateOf(true) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF00E5FF)
  val c2 = Color(0xFFF43F5E)
  val bg = Color(0xFF052019)

  fun start(m: SuiteMode) {
    mode = m; board = newReversiBoard(); p1Turn = true; winnerIsP1 = null; screen = MatchScreen.PLAYING
  }

  fun finish(b: IntArray) {
    val n1 = b.count { it == 1 }; val n2 = b.count { it == 2 }
    val p1Win = n1 >= n2
    winnerIsP1 = p1Win; screen = MatchScreen.VICTORY
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.REVERSI,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = false,
      p1Score = n1 * 10,
      p2Score = n2 * 10,
      modeTag = mode.shortLabel,
      detail = "$n1–$n2 discs",
    )
  }

  fun cpuMove(cur: IntArray): IntArray {
    val moves = legalMoves(cur, 2)
    if (moves.isEmpty()) return cur
    val best =
      moves.maxByOrNull { idx ->
        val r = idx / REV_N; val c = idx % REV_N
        val cornerBonus = if ((r == 0 || r == 7) && (c == 0 || c == 7)) 25 else 0
        flippedCells(cur, idx, 2).size + cornerBonus
      } ?: return cur
    val next = cur.copyOf()
    next[best] = 2
    flippedCells(cur, best, 2).forEach { next[it] = 2 }
    return next
  }

  fun playMove(idx: Int) {
    val player = if (p1Turn) 1 else 2
    val flips = flippedCells(board, idx, player)
    if (flips.isEmpty()) return
    var next = board.copyOf()
    next[idx] = player
    flips.forEach { next[it] = player }

    if (mode == SuiteMode.CPU) {
      if (legalMoves(next, 2).isNotEmpty()) {
        next = cpuMove(next)
        while (legalMoves(next, 1).isEmpty() && legalMoves(next, 2).isNotEmpty()) {
          next = cpuMove(next)
        }
      }
      board = next
      if (legalMoves(next, 1).isEmpty() && legalMoves(next, 2).isEmpty()) finish(next)
    } else {
      board = next
      val other = 3 - player
      if (legalMoves(next, other).isNotEmpty()) {
        p1Turn = other == 1
      } else if (legalMoves(next, player).isEmpty()) {
        finish(next)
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
      game = ArcadeGame.REVERSI,
      title = "REVERSI / OTHELLO",
      subtitle = "8×8 Disc Flipping Strategy · Corner-Weighted AI",
      bgTop = bg,
      bgBottom = Color(0xFF0A3A2E),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Outsmart the corner-seeking Reversi AI.", "PLAY VS CPU", c1, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P TABLETOP", "Classic head-to-head disc flipping on one screen.", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Place a disc on a glowing legal dot to trap your rival's discs in a line.",
          "All trapped discs flip to your color horizontally, vertically, or diagonally.",
          "Corners can never be flipped! Highest disc count when full wins.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val n1 = board.count { it == 1 }
  val n2 = board.count { it == 2 }
  val hints = remember(board, p1Turn) { legalMoves(board, if (p1Turn) 1 else 2).toSet() }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      SuiteArenaHudBar(
        leftLabel = "P1 CYAN",
        leftValue = "$n1",
        leftColor = c1,
        centerTop = if (p1Turn) "P1 TURN" else if (mode == SuiteMode.CPU) "CPU" else "P2 TURN",
        centerBottom = "${hints.size} MOVES",
        rightLabel = if (mode == SuiteMode.CPU) "CPU" else "P2 ROSE",
        rightValue = "$n2",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Column(
        Modifier
          .fillMaxWidth()
          .aspectRatio(1f)
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF064E3B))
          .border(2.5.dp, Color(0xFFFACC15).copy(alpha = 0.6f), RoundedCornerShape(16.dp))
          .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        for (r in 0 until REV_N) {
          Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            for (c in 0 until REV_N) {
              val idx = r * REV_N + c
              val v = board[idx]
              val isHint = idx in hints
              Box(
                Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .clip(RoundedCornerShape(6.dp))
                  .background(Color(0xFF047857))
                  .clickable(enabled = isHint) { playMove(idx) },
                contentAlignment = Alignment.Center,
              ) {
                if (v == 1 || v == 2) {
                  Box(Modifier.size(28.dp).clip(CircleShape).background(if (v == 1) c1 else c2).border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape))
                } else if (isHint) {
                  Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFACC15).copy(alpha = 0.75f)))
                }
              }
            }
          }
        }
      }
      Text("Tap a gold dot to place & flip discs", color = Color(0xFFCBD5E1), fontSize = 12.sp)
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("REVERSI", c1, Color(0xFF0A3A2E), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.REVERSI,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Final Discs: $n1 – $n2",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF0A3A2E),
        primaryStatLabel = "SCORE",
        primaryStatValue = "${maxOf(n1, n2) * 10}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
