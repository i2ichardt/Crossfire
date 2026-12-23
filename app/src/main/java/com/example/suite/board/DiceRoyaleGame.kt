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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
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

private val DICE_CATS =
  listOf(
    "Ones", "Twos", "Threes", "Fours", "Fives", "Sixes",
    "3 of a Kind", "4 of a Kind", "Full House", "Small Straight", "Large Straight", "FIVE OF A KIND", "Chance",
  )

private fun scoreDiceCat(cat: Int, dice: List<Int>): Int {
  val counts = IntArray(7)
  dice.forEach { counts[it]++ }
  val sum = dice.sum()
  val uniqueSorted = dice.distinct().sorted()
  val hasRun = { len: Int ->
    var best = 1; var cur = 1
    for (i in 1 until uniqueSorted.size) {
      if (uniqueSorted[i] == uniqueSorted[i - 1] + 1) { cur++; if (cur > best) best = cur } else cur = 1
    }
    best >= len
  }
  return when (cat) {
    in 0..5 -> counts[cat + 1] * (cat + 1)
    6 -> if (counts.any { it >= 3 }) sum else 0
    7 -> if (counts.any { it >= 4 }) sum else 0
    8 -> if (counts.any { it == 3 } && counts.any { it == 2 }) 25 else 0
    9 -> if (hasRun(4)) 30 else 0
    10 -> if (hasRun(5)) 40 else 0
    11 -> if (counts.any { it == 5 }) 50 else 0
    else -> sum
  }
}

@Composable
fun DiceRoyaleGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var dice by remember { mutableStateOf(List(5) { Random.nextInt(1, 7) }) }
  var held by remember { mutableStateOf(List(5) { false }) }
  var rollsLeft by remember { mutableIntStateOf(2) }
  var p1Card by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
  var p2Card by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
  var p1Turn by remember { mutableStateOf(true) }

  val c1 = Color(0xFFFACC15)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF140D24)

  fun start(m: SuiteMode) {
    mode = m; p1Card = emptyMap(); p2Card = emptyMap(); p1Turn = true
    dice = List(5) { Random.nextInt(1, 7) }; held = List(5) { false }; rollsLeft = 2
    screen = MatchScreen.PLAYING
  }

  fun roll() {
    if (rollsLeft <= 0) return
    dice = dice.mapIndexed { i, v -> if (held[i]) v else Random.nextInt(1, 7) }
    rollsLeft--
  }

  fun finishMatch() {
    val s1 = p1Card.values.sum()
    val s2 = if (mode == SuiteMode.SOLO) 0 else p2Card.values.sum()
    val p1Win = if (mode == SuiteMode.SOLO) true else s1 >= s2
    screen = MatchScreen.VICTORY
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.DICE_ROYALE,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = mode == SuiteMode.SOLO,
      p1Score = s1,
      p2Score = s2,
      modeTag = mode.shortLabel,
      detail = "${DICE_CATS.size} rounds",
    )
  }

  fun pickCategory(cat: Int) {
    val pts = scoreDiceCat(cat, dice)
    if (p1Turn) {
      if (cat in p1Card) return
      p1Card = p1Card + (cat to pts)
      if (mode == SuiteMode.SOLO) {
        if (p1Card.size >= DICE_CATS.size) { finishMatch(); return }
      } else if (mode == SuiteMode.CPU) {
        val cpuDice = List(5) { Random.nextInt(1, 7) }
        val open = (DICE_CATS.indices).filter { it !in p2Card }
        val bestCat = open.maxByOrNull { scoreDiceCat(it, cpuDice) }
        if (bestCat != null) p2Card = p2Card + (bestCat to scoreDiceCat(bestCat, cpuDice))
        if (p1Card.size >= DICE_CATS.size && p2Card.size >= DICE_CATS.size) { finishMatch(); return }
      } else {
        p1Turn = false
      }
    } else {
      if (cat in p2Card) return
      p2Card = p2Card + (cat to pts)
      if (p1Card.size >= DICE_CATS.size && p2Card.size >= DICE_CATS.size) { finishMatch(); return }
      p1Turn = true
    }
    dice = List(5) { Random.nextInt(1, 7) }
    held = List(5) { false }
    rollsLeft = 2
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
      game = ArcadeGame.DICE_ROYALE,
      title = "DICE ROYALE",
      subtitle = "5-Dice Combo Scorer · Full House & Five of a Kind",
      bgTop = bg,
      bgBottom = Color(0xFF28194A),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO HIGH SCORE", "Fill all 13 categories for the highest leaderboard total.", "ROLL SOLO", c1, Icons.Filled.EmojiEvents),
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Outscore the dice-slinging AI over 13 rounds.", "PLAY VS CPU", c2, Icons.Filled.Casino),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P PASS & PLAY", "Take turns rolling and locking dice on one device.", "PLAY 2P", Color(0xFFF472B6), Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "You get 3 rolls per turn. Tap any die to HOLD it before re-rolling the rest.",
          "Tap any open category on the scorecard to lock in the live preview points.",
          "Chase Five of a Kind (50 pts), Large Straight (40 pts), and Full House (25 pts)!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val activeCard = if (p1Turn) p1Card else p2Card

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SuiteArenaHudBar(
        leftLabel = "P1 TOTAL",
        leftValue = "${p1Card.values.sum()}",
        leftColor = c1,
        centerTop = if (p1Turn) "P1 TURN" else "P2 TURN",
        centerBottom = "ROLLS LEFT: $rollsLeft",
        rightLabel = if (mode == SuiteMode.SOLO) "CATS" else if (mode == SuiteMode.CPU) "CPU" else "P2 TOTAL",
        rightValue = if (mode == SuiteMode.SOLO) "${p1Card.size}/${DICE_CATS.size}" else "${p2Card.values.sum()}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      // 5 Interactive Dice
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        dice.forEachIndexed { idx, value ->
          val isHeld = held[idx]
          Box(
            Modifier
              .weight(1f)
              .height(62.dp)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .background(if (isHeld) c1 else Color(0xFFF8FAFC))
              .border(2.5.dp, if (isHeld) Color.White else Color(0xFF94A3B8), RoundedCornerShape(14.dp))
              .clickable { held = held.toMutableList().also { it[idx] = !it[idx] } },
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("$value", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 24.sp)
              if (isHeld) Text("HELD", color = Color(0xFF0F172A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      Button(
        onClick = ::roll,
        enabled = rollsLeft > 0,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = c1, contentColor = Color.Black),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text(if (rollsLeft > 0) "ROLL UNHELD DICE ($rollsLeft LEFT)" else "SELECT A CATEGORY BELOW", fontWeight = FontWeight.Black)
      }

      LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(DICE_CATS.size) { cat ->
          val locked = activeCard[cat]
          val preview = scoreDiceCat(cat, dice)
          Row(
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .background(if (locked != null) Color.Black.copy(alpha = 0.35f) else Color(0xFF28194A).copy(alpha = 0.85f))
              .border(1.dp, if (locked != null) Color.White.copy(alpha = 0.12f) else c1.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .clickable(enabled = locked == null) { pickCategory(cat) }
              .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(DICE_CATS[cat], color = if (locked != null) Color(0xFF64748B) else Color.White, fontWeight = FontWeight.Bold)
            Text(
              text = if (locked != null) "$locked ✓" else "+$preview PTS",
              color = if (locked != null) Color(0xFF64748B) else if (preview > 0) c1 else Color(0xFF94A3B8),
              fontWeight = FontWeight.Black,
            )
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("DICE ROYALE", c1, Color(0xFF28194A), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      val s1 = p1Card.values.sum(); val s2 = p2Card.values.sum()
      SuiteResultOverlay(
        game = ArcadeGame.DICE_ROYALE,
        headline = if (mode == SuiteMode.SOLO) "CARD COMPLETE!" else if (s1 >= s2) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = if (mode == SuiteMode.SOLO) "All 13 Categories Scored" else "P1 $s1 vs ${if (mode == SuiteMode.CPU) "CPU" else "P2"} $s2",
        accent = c1,
        bgColor = Color(0xFF28194A),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "${maxOf(s1, s2)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
