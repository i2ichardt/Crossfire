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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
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

// Indices: 0..5 P1 pits, 6 P1 store, 7..12 P2 pits, 13 P2 store
@Composable
fun MancalaGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var pits by remember { mutableStateOf(IntArray(14) { i -> if (i == 6 || i == 13) 0 else 4 }) }
  var isP1Turn by remember { mutableStateOf(true) }
  var msg by remember { mutableStateOf("PICK A PIT (BOTTOM ROW)") }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFFF59E0B)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF231309)

  fun start(m: SuiteMode) {
    mode = m
    pits = IntArray(14) { i -> if (i == 6 || i == 13) 0 else 4 }
    isP1Turn = true
    msg = "PICK A BOTTOM PIT"
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  fun finishIfOver(arr: IntArray): Boolean {
    val p1Empty = (0..5).all { arr[it] == 0 }
    val p2Empty = (7..12).all { arr[it] == 0 }
    if (!p1Empty && !p2Empty) return false
    var p1Sum = arr[6] + (0..5).sumOf { arr[it] }
    var p2Sum = arr[13] + (7..12).sumOf { arr[it] }
    val finalArr = IntArray(14)
    finalArr[6] = p1Sum
    finalArr[13] = p2Sum
    pits = finalArr
    val p1Win = p1Sum >= p2Sum
    winnerIsP1 = p1Win
    screen = MatchScreen.VICTORY
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.MANCALA,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = false,
      p1Score = p1Sum,
      p2Score = p2Sum,
      modeTag = mode.shortLabel,
      detail = "$p1Sum-$p2Sum",
    )
    return true
  }

  fun playPit(idx: Int) {
    val arr = pits.copyOf()
    if (arr[idx] == 0) return
    val p1Moving = isP1Turn
    if (p1Moving && idx !in 0..5) return
    if (!p1Moving && idx !in 7..12) return

    var stones = arr[idx]
    arr[idx] = 0
    var cur = idx
    val skipStore = if (p1Moving) 13 else 6
    val ownStore = if (p1Moving) 6 else 13
    while (stones > 0) {
      cur = (cur + 1) % 14
      if (cur == skipStore) continue
      arr[cur]++
      stones--
    }
    // Capture opposite pit
    if (p1Moving && cur in 0..5 && arr[cur] == 1) {
      val opp = 12 - cur
      if (arr[opp] > 0) {
        arr[6] += arr[opp] + 1
        arr[cur] = 0; arr[opp] = 0
        msg = "CAPTURE!"
      }
    } else if (!p1Moving && cur in 7..12 && arr[cur] == 1) {
      val opp = 12 - cur
      if (arr[opp] > 0) {
        arr[13] += arr[opp] + 1
        arr[cur] = 0; arr[opp] = 0
        msg = "CAPTURE!"
      }
    } else {
      msg = if (cur == ownStore) "FREE TURN!" else "NICE MOVE"
    }

    pits = arr
    if (finishIfOver(arr)) return

    if (cur != ownStore) {
      isP1Turn = !isP1Turn
    }
    if (!isP1Turn && mode == SuiteMode.CPU) {
      // Greedy CPU: prefer free turn, else largest pit
      val valid = (7..12).filter { pits[it] > 0 }
      val freeTurn = valid.firstOrNull { (it + pits[it]) % 14 == 13 }
      val choice = freeTurn ?: valid.maxByOrNull { pits[it] } ?: return
      playPit(choice)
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
      game = ArcadeGame.MANCALA,
      title = "MANCALA",
      subtitle = "Carved Stone Sowing · Extra Turns & Captures",
      bgTop = bg,
      bgBottom = Color(0xFF452411),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Out-sow the strategist AI with free turns & captures.", "PLAY VS CPU", c1, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P BOARD DUEL", "Classic pass-and-play wooden Mancala board.", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Tap any pit on your row to sow its stones counterclockwise, one per pit.",
          "Drop your final stone inside your Store to earn a bonus FREE TURN.",
          "Land in an empty pit on your side to capture your rival's opposite stones!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
      SuiteArenaHudBar(
        leftLabel = "P1 STORE",
        leftValue = "${pits[6]}",
        leftColor = c1,
        centerTop = if (isP1Turn) "P1 TURN" else if (mode == SuiteMode.TWO_PLAYER) "P2 TURN" else "CPU TURN",
        centerBottom = msg,
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2 STORE" else "CPU STORE",
        rightValue = "${pits[13]}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      // Wooden board
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Color(0xFF78350F))
            .border(3.dp, Color(0xFFF59E0B), RoundedCornerShape(26.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // P2 store header
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(if (mode == SuiteMode.TWO_PLAYER) "P2 ROW" else "CPU ROW", color = c2, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          Text("STORE: ${pits[13]}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
        // Top row (12 down to 7)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          for (idx in 12 downTo 7) {
            MancalaPit(pits[idx], !isP1Turn && mode == SuiteMode.TWO_PLAYER, c2, Modifier.weight(1f)) { playPit(idx) }
          }
        }
        // Bottom row (0 up to 5)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          for (idx in 0..5) {
            MancalaPit(pits[idx], isP1Turn, c1, Modifier.weight(1f)) { playPit(idx) }
          }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("P1 ROW", color = c1, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          Text("STORE: ${pits[6]}", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
      }

      Text(
        "Tap a glowing pit to sow stones counterclockwise",
        color = Color(0xFFD6DEE8),
        fontSize = 13.sp,
        modifier = Modifier.align(Alignment.CenterHorizontally),
      )
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("MANCALA", c1, Color(0xFF452411), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.MANCALA,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Final Stones ${pits[6]} – ${pits[13]}",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF452411),
        primaryStatLabel = "WINNING STONES",
        primaryStatValue = "${maxOf(pits[6], pits[13])}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun MancalaPit(count: Int, enabled: Boolean, accent: Color, modifier: Modifier, onClick: () -> Unit) {
  Box(
    modifier
      .height(68.dp)
      .minimumInteractiveComponentSize()
      .clip(CircleShape)
      .background(Color(0xFF451A03))
      .border(if (enabled && count > 0) 2.2.dp else 1.dp, if (enabled && count > 0) accent else Color(0xFF92400E), CircleShape)
      .clickable(enabled = enabled && count > 0, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text("$count", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
  }
}
