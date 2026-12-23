package com.example.suite.board

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
import kotlin.random.Random

private const val BS_N = 8
private val BS_FLEET = listOf(4, 3, 3, 2, 2)

private fun randomFleet(): IntArray {
  val board = IntArray(BS_N * BS_N) // 0 water, >0 shipId
  BS_FLEET.forEachIndexed { idx, len ->
    val shipId = idx + 1
    var placed = false
    while (!placed) {
      val horiz = Random.nextBoolean()
      val r = Random.nextInt(if (horiz) BS_N else BS_N - len + 1)
      val c = Random.nextInt(if (horiz) BS_N - len + 1 else BS_N)
      val cells = (0 until len).map { k -> (if (horiz) r else r + k) * BS_N + (if (horiz) c + k else c) }
      if (cells.all { board[it] == 0 }) {
        cells.forEach { board[it] = shipId }
        placed = true
      }
    }
  }
  return board
}

@Composable
fun BattleshipGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var p1Ships by remember { mutableStateOf(randomFleet()) }
  var p2Ships by remember { mutableStateOf(randomFleet()) }
  var p1Shots by remember { mutableStateOf(IntArray(BS_N * BS_N)) } // 0 unknown, 1 miss, 2 hit
  var p2Shots by remember { mutableStateOf(IntArray(BS_N * BS_N)) }
  var p1Turn by remember { mutableStateOf(true) }
  var handoff by remember { mutableStateOf(false) }
  var statusText by remember { mutableStateOf("Tap an enemy radar cell to fire!") }
  var hits1 by remember { mutableIntStateOf(0) }
  var hits2 by remember { mutableIntStateOf(0) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val totalShipCells = BS_FLEET.sum()
  val c1 = Color(0xFF34D399)
  val c2 = Color(0xFFEF4444)
  val bg = Color(0xFF041410)

  fun start(m: SuiteMode) {
    mode = m; p1Ships = randomFleet(); p2Ships = randomFleet()
    p1Shots = IntArray(BS_N * BS_N); p2Shots = IntArray(BS_N * BS_N)
    p1Turn = true; handoff = false; hits1 = 0; hits2 = 0; winnerIsP1 = null
    statusText = "PLAYER 1: Fire on enemy radar!"
    screen = MatchScreen.PLAYING
  }

  fun finish(p1Win: Boolean) {
    winnerIsP1 = p1Win; screen = MatchScreen.VICTORY
    val sc = (if (p1Win) hits1 else hits2) * 100 + (totalShipCells - (if (p1Win) hits2 else hits1)) * 50
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.BATTLESHIP,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = false,
      p1Score = sc,
      modeTag = mode.shortLabel,
      detail = "$hits1 vs $hits2 hits",
    )
  }

  fun cpuFire() {
    // Smart hunt-and-target: prefer cells adjacent to existing hits
    val adjTargets = ArrayList<Int>()
    for (i in 0 until BS_N * BS_N) {
      if (p2Shots[i] == 2) {
        val r = i / BS_N; val c = i % BS_N
        listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1).forEach { (nr, nc) ->
          if (nr in 0 until BS_N && nc in 0 until BS_N && p2Shots[nr * BS_N + nc] == 0) {
            adjTargets.add(nr * BS_N + nc)
          }
        }
      }
    }
    val avail = (0 until BS_N * BS_N).filter { p2Shots[it] == 0 }
    val pick = if (adjTargets.isNotEmpty()) adjTargets[Random.nextInt(adjTargets.size)] else avail.randomOrNull() ?: return
    val next = p2Shots.copyOf()
    if (p1Ships[pick] > 0) {
      next[pick] = 2; hits2++
      statusText = "CPU HIT your ship!"
    } else {
      next[pick] = 1
      statusText = "CPU missed! Your turn."
    }
    p2Shots = next
    if (hits2 >= totalShipCells) finish(false) else p1Turn = true
  }

  fun fireAt(idx: Int) {
    if (handoff) return
    if (p1Turn) {
      if (p1Shots[idx] != 0) return
      val next = p1Shots.copyOf()
      val isHit = p2Ships[idx] > 0
      next[idx] = if (isHit) 2 else 1
      p1Shots = next
      if (isHit) hits1++
      statusText = if (isHit) "DIRECT HIT!" else "SPLASH — MISS"
      if (hits1 >= totalShipCells) { finish(true); return }
      if (mode == SuiteMode.CPU) {
        p1Turn = false
        cpuFire()
      } else {
        p1Turn = false
        handoff = true
      }
    } else {
      if (p2Shots[idx] != 0) return
      val next = p2Shots.copyOf()
      val isHit = p1Ships[idx] > 0
      next[idx] = if (isHit) 2 else 1
      p2Shots = next
      if (isHit) hits2++
      statusText = if (isHit) "P2 DIRECT HIT!" else "P2 MISS"
      if (hits2 >= totalShipCells) { finish(false); return }
      p1Turn = true
      handoff = true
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
      game = ArcadeGame.BATTLESHIP,
      title = "BATTLESHIP RADAR",
      subtitle = "8×8 Naval Fleet Hunt · Smart Sonar CPU AI",
      bgTop = bg,
      bgBottom = Color(0xFF0A2E24),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS SONAR CPU", "Sink all 5 enemy ships before the hunt-and-target AI sinks yours.", "PLAY VS CPU", c1, Icons.Filled.Radar),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P PASS & PLAY", "Includes a quick privacy handoff screen between turns.", "PLAY 2P", Color(0xFFFACC15), Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Both fleets hide 5 ships (sizes 4, 3, 3, 2, 2) on an 8×8 radar grid.",
          "Tap an unexplored cell to launch a salvo. Red = HIT, Slate = MISS.",
          "Sink all 14 enemy ship segments first to claim victory!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      SuiteArenaHudBar(
        leftLabel = "P1 HITS",
        leftValue = "$hits1/$totalShipCells",
        leftColor = c1,
        centerTop = if (p1Turn) "PLAYER 1" else if (mode == SuiteMode.CPU) "CPU" else "PLAYER 2",
        centerBottom = statusText,
        rightLabel = if (mode == SuiteMode.CPU) "CPU HITS" else "P2 HITS",
        rightValue = "$hits2/$totalShipCells",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      if (handoff) {
        Column(
          Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("PASS DEVICE TO ${if (p1Turn) "PLAYER 1" else "PLAYER 2"}", color = c1, fontWeight = FontWeight.Black, fontSize = 20.sp)
          Spacer(Modifier.height(14.dp))
          Button(
            onClick = { handoff = false },
            colors = ButtonDefaults.buttonColors(containerColor = c1, contentColor = Color.Black),
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) { Text("READY — SHOW RADAR") }
        }
      } else {
        val activeShots = if (p1Turn) p1Shots else p2Shots
        Column(
          Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF062019))
            .border(2.dp, c1.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(6.dp),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          for (r in 0 until BS_N) {
            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              for (c in 0 until BS_N) {
                val idx = r * BS_N + c
                val shot = activeShots[idx]
                val bgCell =
                  when (shot) {
                    2 -> Color(0xFFDC2626)
                    1 -> Color(0xFF334155)
                    else -> Color(0xFF0B3B2E)
                  }
                Box(
                  Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(bgCell)
                    .border(1.dp, c1.copy(alpha = 0.28f), RoundedCornerShape(6.dp))
                    .clickable(enabled = shot == 0) { fireAt(idx) },
                  contentAlignment = Alignment.Center,
                ) {
                  if (shot == 2) Text("✕", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                  else if (shot == 1) Text("•", color = Color(0xFF94A3B8), fontSize = 18.sp)
                }
              }
            }
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BATTLESHIP", c1, Color(0xFF0A2E24), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BATTLESHIP,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Fleet Destroyed ($hits1 – $hits2 hits)",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF0A2E24),
        primaryStatLabel = "SCORE",
        primaryStatValue = "${maxOf(hits1, hits2) * 100}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
