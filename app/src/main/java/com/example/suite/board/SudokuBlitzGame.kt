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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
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

private val BASE_SUDOKU = intArrayOf(
  5, 3, 4, 6, 7, 8, 9, 1, 2,
  6, 7, 2, 1, 9, 5, 3, 4, 8,
  1, 9, 8, 3, 4, 2, 5, 6, 7,
  8, 5, 9, 7, 6, 1, 4, 2, 3,
  4, 2, 6, 8, 5, 3, 7, 9, 1,
  7, 1, 3, 9, 2, 4, 8, 5, 6,
  9, 6, 1, 5, 3, 7, 2, 8, 4,
  2, 8, 7, 4, 1, 9, 6, 3, 5,
  3, 4, 5, 2, 8, 6, 1, 7, 9,
)

private fun buildSudokuPuzzle(blanks: Int = 34): Pair<IntArray, IntArray> {
  val perm = (1..9).shuffled()
  val solution = IntArray(81) { i -> perm[BASE_SUDOKU[i] - 1] }
  val puzzle = solution.copyOf()
  (0 until 81).shuffled().take(blanks).forEach { puzzle[it] = 0 }
  return puzzle to solution
}

@Composable
fun SudokuBlitzGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var board by remember { mutableStateOf(IntArray(81)) }
  var fixed by remember { mutableStateOf(BooleanArray(81)) }
  var solution by remember { mutableStateOf(IntArray(81)) }
  var selected by remember { mutableIntStateOf(0) }
  var mistakes by remember { mutableIntStateOf(0) }
  var elapsed by remember { mutableFloatStateOf(0f) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFA855F7)
  val bg = Color(0xFF0A1020)

  fun start(ignored: SuiteMode = SuiteMode.SOLO) {
    val (puz, sol) = buildSudokuPuzzle(32)
    board = puz
    solution = sol
    fixed = BooleanArray(81) { i -> puz[i] != 0 }
    selected = puz.indexOfFirst { it == 0 }.coerceAtLeast(0)
    mistakes = 0
    elapsed = 0f
    screen = MatchScreen.PLAYING
  }

  fun enterDigit(d: Int) {
    if (fixed[selected]) return
    val next = board.copyOf()
    if (d == 0) {
      next[selected] = 0
      board = next
      return
    }
    if (solution[selected] != d) {
      mistakes++
      if (mistakes >= 5) {
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(ArcadeGame.SUDOKU_BLITZ, false, false, true, 0, modeTag = "SOLO", detail = "5 MISTAKES")
        return
      }
    }
    next[selected] = d
    board = next
    if (next.indices.all { next[it] == solution[it] }) {
      val pts = (1500 - elapsed.toInt() * 3 - mistakes * 120).coerceAtLeast(100)
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.SUDOKU_BLITZ, true, false, true, pts, modeTag = "SOLO", detail = "${elapsed.toInt()}s")
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt -> elapsed += dt }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING -> screen = MatchScreen.PAUSED
      MatchScreen.PAUSED, MatchScreen.VICTORY -> screen = MatchScreen.LOBBY
      else -> onBackToPicker()
    }
  }

  if (screen == MatchScreen.LOBBY) {
    SuiteLobbyScreen(
      game = ArcadeGame.SUDOKU_BLITZ,
      title = "SUDOKU BLITZ",
      subtitle = "Classic 9×9 Number Logic · Speed Scoring",
      bgTop = bg,
      bgBottom = Color(0xFF172554),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes = listOf(SuiteModeOption(SuiteMode.SOLO, "SPEED SUDOKU", "Fill every row, column & 3×3 box with digits 1–9.", "PLAY SUDOKU", c1, Icons.Filled.Person)),
      rules =
        listOf(
          "Tap any empty cell and choose a digit 1–9 from the keypad below.",
          "Every row, column, and 3×3 box must contain digits 1 through 9 once.",
          "Wrong digits highlight red and count as a mistake — solve before 5 mistakes!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.SpaceBetween) {
      SuiteArenaHudBar(
        leftLabel = "TIME",
        leftValue = "${elapsed.toInt()}s",
        leftColor = c1,
        centerTop = "SUDOKU 9×9",
        centerBottom = "${board.count { it == 0 }} LEFT",
        rightLabel = "MISTAKES",
        rightValue = "$mistakes/5",
        rightColor = Color(0xFFEF4444),
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      val selR = selected / 9
      val selC = selected % 9
      Column(
        Modifier
          .fillMaxWidth()
          .aspectRatio(1f)
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0F172A))
          .border(2.dp, c1, RoundedCornerShape(12.dp)),
      ) {
        for (r in 0 until 9) {
          Row(Modifier.weight(1f).fillMaxWidth()) {
            for (c in 0 until 9) {
              val idx = r * 9 + c
              val v = board[idx]
              val isSel = idx == selected
              val isWrong = v != 0 && v != solution[idx]
              val highlight = r == selR || c == selC || (r / 3 == selR / 3 && c / 3 == selC / 3)
              val boxBg =
                when {
                  isSel -> c1.copy(alpha = 0.35f)
                  isWrong -> Color(0xFF7F1D1D)
                  highlight -> Color(0xFF1E293B)
                  else -> Color(0xFF0B1120)
                }
              Box(
                Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .background(boxBg)
                  .border(0.5.dp, Color(0xFF334155))
                  .clickable { selected = idx },
                contentAlignment = Alignment.Center,
              ) {
                if (v != 0) {
                  Text(
                    "$v",
                    color = if (isWrong) Color(0xFFFCA5A5) else if (fixed[idx]) Color.White else c1,
                    fontWeight = if (fixed[idx]) FontWeight.Black else FontWeight.Bold,
                    fontSize = 16.sp,
                  )
                }
              }
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          for (d in 1..5) {
            NumPadKey("$d", c1, Modifier.weight(1f)) { enterDigit(d) }
          }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          for (d in 6..9) {
            NumPadKey("$d", c1, Modifier.weight(1f)) { enterDigit(d) }
          }
          NumPadKey("⌫", Color(0xFFEF4444), Modifier.weight(1f)) { enterDigit(0) }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SUDOKU BLITZ", c1, Color(0xFF172554), { screen = MatchScreen.PLAYING }, { start() }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      val won = mistakes < 5
      val pts = (1500 - elapsed.toInt() * 3 - mistakes * 120).coerceAtLeast(100)
      SuiteResultOverlay(
        game = ArcadeGame.SUDOKU_BLITZ,
        headline = if (won) "SOLVED!" else "OUT OF TRIES",
        summary = if (won) "Cleared in ${elapsed.toInt()}s with $mistakes mistakes" else "Hit 5 mistakes — try a fresh grid!",
        accent = if (won) Color(0xFF34D399) else Color(0xFFEF4444),
        bgColor = Color(0xFF172554),
        primaryStatLabel = "SCORE",
        primaryStatValue = if (won) "$pts" else "0",
        onPlayAgain = { start() },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun NumPadKey(label: String, accent: Color, modifier: Modifier, onClick: () -> Unit) {
  Box(
    modifier
      .height(50.dp)
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(10.dp))
      .background(Color(0xFF1E293B))
      .border(1.2.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
  }
}
