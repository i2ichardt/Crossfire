package com.example.suite.board

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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

private enum class WildColor(val hex: Color, val label: String) {
  RED(Color(0xFFEF4444), "RED"),
  BLUE(Color(0xFF3B82F6), "BLUE"),
  GREEN(Color(0xFF22C55E), "GREEN"),
  YELLOW(Color(0xFFFACC15), "YELLOW"),
  WILD(Color(0xFFA855F7), "WILD"),
}

private data class StackCard(val color: WildColor, val label: String)

private fun randomStackCard(): StackCard {
  val colors = listOf(WildColor.RED, WildColor.BLUE, WildColor.GREEN, WildColor.YELLOW)
  val r = Random.nextInt(100)
  return when {
    r < 8 -> StackCard(WildColor.WILD, "WILD")
    r < 18 -> StackCard(colors.random(), "+2")
    r < 28 -> StackCard(colors.random(), "SKIP")
    else -> StackCard(colors.random(), Random.nextInt(0, 10).toString())
  }
}

private fun canPlay(card: StackCard, top: StackCard, activeColor: WildColor): Boolean =
  card.color == WildColor.WILD || card.color == activeColor || card.label == top.label

@Composable
fun WildStackGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  val p1Hand = remember { mutableStateListOf<StackCard>() }
  val p2Hand = remember { mutableStateListOf<StackCard>() }
  var topCard by remember { mutableStateOf(StackCard(WildColor.RED, "5")) }
  var activeColor by remember { mutableStateOf(WildColor.RED) }
  var isP1Turn by remember { mutableStateOf(true) }
  var msg by remember { mutableStateOf("MATCH COLOR OR NUMBER") }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val bg = Color(0xFF0F172A)

  fun start(m: SuiteMode) {
    mode = m
    p1Hand.clear(); p2Hand.clear()
    repeat(7) { p1Hand.add(randomStackCard()); p2Hand.add(randomStackCard()) }
    topCard = StackCard(listOf(WildColor.RED, WildColor.BLUE, WildColor.GREEN, WildColor.YELLOW).random(), Random.nextInt(1, 9).toString())
    activeColor = topCard.color
    isP1Turn = true
    msg = "PLAY A MATCHING CARD"
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  fun checkWin() {
    if (p1Hand.isEmpty() || p2Hand.isEmpty()) {
      val p1Win = p1Hand.isEmpty()
      winnerIsP1 = p1Win
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.WILD_STACK,
        winnerIsP1 = p1Win,
        isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
        isSoloOrCoop = false,
        p1Score = if (p1Win) 250 + p2Hand.size * 25 else 50,
        p2Score = if (!p1Win) 250 + p1Hand.size * 25 else 50,
        modeTag = mode.shortLabel,
        detail = if (p1Win) "SHED ${p2Hand.size} LEFT" else "LOST",
      )
    }
  }

  fun runCpuTurn() {
    val playable = p2Hand.firstOrNull { canPlay(it, topCard, activeColor) }
    if (playable != null) {
      p2Hand.remove(playable)
      topCard = playable
      activeColor = if (playable.color == WildColor.WILD) WildColor.entries.take(4).random() else playable.color
      when (playable.label) {
        "+2" -> { p1Hand.add(randomStackCard()); p1Hand.add(randomStackCard()); msg = "CPU PLAYED +2!" }
        "SKIP" -> { msg = "CPU SKIPPED YOU!"; checkWin(); if (screen == MatchScreen.PLAYING) runCpuTurn(); return }
        else -> msg = "CPU PLAYED ${playable.color.label} ${playable.label}"
      }
    } else {
      p2Hand.add(randomStackCard())
      msg = "CPU DREW A CARD"
    }
    checkWin()
    isP1Turn = true
  }

  fun playCard(card: StackCard) {
    if (!canPlay(card, topCard, activeColor)) {
      msg = "MUST MATCH ${activeColor.label} OR ${topCard.label}"
      return
    }
    val hand = if (isP1Turn) p1Hand else p2Hand
    val rival = if (isP1Turn) p2Hand else p1Hand
    hand.remove(card)
    topCard = card
    activeColor = if (card.color == WildColor.WILD) WildColor.entries.take(4).random() else card.color
    if (hand.isEmpty()) { checkWin(); return }
    when (card.label) {
      "+2" -> { rival.add(randomStackCard()); rival.add(randomStackCard()); msg = "RIVAL DRAWS 2!" }
      "SKIP" -> { msg = "RIVAL SKIPPED! GO AGAIN"; return }
      else -> msg = "PLAYED ${card.color.label} ${card.label}"
    }
    isP1Turn = !isP1Turn
    if (!isP1Turn && mode == SuiteMode.CPU) runCpuTurn()
  }

  fun drawCard() {
    if (isP1Turn) p1Hand.add(randomStackCard()) else p2Hand.add(randomStackCard())
    msg = "DREW A CARD"
    isP1Turn = !isP1Turn
    if (!isP1Turn && mode == SuiteMode.CPU) runCpuTurn()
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
      game = ArcadeGame.WILD_STACK,
      title = "WILD STACK",
      subtitle = "Color-Match Shedding Card Game · +2, Skip & Wild!",
      bgTop = bg,
      bgBottom = Color(0xFF1E293B),
      primaryAccent = WildColor.YELLOW.hex,
      secondaryAccent = WildColor.RED.hex,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Empty your 7-card hand before the smart CPU.", "PLAY VS CPU", WildColor.YELLOW.hex, Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P PASS & PLAY", "Take turns playing matching colors, Skips & +2 attacks.", "PLAY 2P", WildColor.BLUE.hex, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Match the center pile's color or number/symbol to shed a card.",
          "WILD cards can be played anytime and shift the active color!",
          "SKIP gives you another turn; +2 forces your rival to draw 2 cards. First to 0 cards wins!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
      SuiteArenaHudBar(
        leftLabel = "P1 CARDS",
        leftValue = "${p1Hand.size}",
        leftColor = WildColor.GREEN.hex,
        centerTop = activeColor.label,
        centerBottom = msg,
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2 CARDS" else "CPU CARDS",
        rightValue = "${p2Hand.size}",
        rightColor = WildColor.RED.hex,
        accentBorder = activeColor.hex,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text("TOP CARD", color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        Box(
          Modifier
            .padding(top = 8.dp)
            .size(width = 112.dp, height = 156.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(activeColor.hex)
            .border(4.dp, Color.White, RoundedCornerShape(18.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Text(topCard.label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 36.sp)
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Text(
          if (isP1Turn) "PLAYER 1 HAND" else "PLAYER 2 HAND",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val shownHand = if (isP1Turn) p1Hand else p2Hand
          shownHand.forEach { card ->
            val ok = canPlay(card, topCard, activeColor)
            Box(
              Modifier
                .size(width = 72.dp, height = 104.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(card.color.hex.copy(alpha = if (ok) 1f else 0.45f))
                .border(if (ok) 2.5.dp else 1.dp, if (ok) Color.White else Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                .clickable { playCard(card) },
              contentAlignment = Alignment.Center,
            ) {
              Text(card.label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
            }
          }
        }
        Button(
          onClick = ::drawCard,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = Color.White),
        ) {
          Text("DRAW CARD", fontWeight = FontWeight.Black)
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("WILD STACK", activeColor.hex, Color(0xFF1E293B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.WILD_STACK,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Remaining cards: P1 ${p1Hand.size} · ${if (mode == SuiteMode.TWO_PLAYER) "P2" else "CPU"} ${p2Hand.size}",
        accent = if (winnerIsP1 == true) WildColor.GREEN.hex else WildColor.RED.hex,
        bgColor = Color(0xFF1E293B),
        primaryStatLabel = "SCORE",
        primaryStatValue = "${if (winnerIsP1 == true) 250 + p2Hand.size * 25 else 250 + p1Hand.size * 25}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
