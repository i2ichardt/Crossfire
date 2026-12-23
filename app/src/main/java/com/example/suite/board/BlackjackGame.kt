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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.mutableIntStateOf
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

private data class PlayCard(val rank: String, val suit: String, val value: Int) {
  val isRed: Boolean get() = suit == "♥" || suit == "♦"
}

private fun newShuffledDeck(): MutableList<PlayCard> {
  val suits = listOf("♠", "♥", "♦", "♣")
  val ranks = listOf("A" to 11, "2" to 2, "3" to 3, "4" to 4, "5" to 5, "6" to 6, "7" to 7, "8" to 8, "9" to 9, "10" to 10, "J" to 10, "Q" to 10, "K" to 10)
  return buildList {
    suits.forEach { s -> ranks.forEach { (r, v) -> add(PlayCard(r, s, v)) } }
  }.shuffled().toMutableList()
}

private fun handTotal(hand: List<PlayCard>): Int {
  var total = hand.sumOf { it.value }
  var aces = hand.count { it.rank == "A" }
  while (total > 21 && aces > 0) {
    total -= 10
    aces--
  }
  return total
}

@Composable
fun BlackjackGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var deck by remember { mutableStateOf(newShuffledDeck()) }
  val playerHand = remember { mutableStateListOf<PlayCard>() }
  val dealerHand = remember { mutableStateListOf<PlayCard>() }
  var points by remember { mutableIntStateOf(500) }
  var p2Points by remember { mutableIntStateOf(500) }
  var round by remember { mutableIntStateOf(1) }
  var activeIsP1 by remember { mutableStateOf(true) }
  var handOver by remember { mutableStateOf(false) }
  var status by remember { mutableStateOf("TAP HIT OR STAND") }

  val c1 = Color(0xFF10B981)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF06261B)

  fun draw(): PlayCard {
    if (deck.size < 10) deck = newShuffledDeck()
    return deck.removeAt(0)
  }

  fun dealHand() {
    playerHand.clear()
    dealerHand.clear()
    playerHand.add(draw()); playerHand.add(draw())
    dealerHand.add(draw()); dealerHand.add(draw())
    handOver = false
    status = if (handTotal(playerHand) == 21) "BLACKJACK! STAND TO COLLECT" else "HIT OR STAND"
  }

  fun start(m: SuiteMode) {
    mode = m
    points = 500
    p2Points = 500
    round = 1
    activeIsP1 = true
    deck = newShuffledDeck()
    dealHand()
    screen = MatchScreen.PLAYING
  }

  fun settle(stand: Boolean, doubled: Boolean = false) {
    val stake = if (doubled) 150 else 100
    while (handTotal(dealerHand) < 17) dealerHand.add(draw())
    val pv = handTotal(playerHand)
    val dv = handTotal(dealerHand)
    val delta =
      when {
        pv > 21 -> -stake
        pv == 21 && playerHand.size == 2 && dv != 21 -> stake + 50
        dv > 21 || pv > dv -> stake
        pv < dv -> -stake
        else -> 0
      }
    if (activeIsP1) points = (points + delta).coerceAtLeast(0) else p2Points = (p2Points + delta).coerceAtLeast(0)
    status =
      when {
        pv > 21 -> "BUST ($pv)! -$stake PTS"
        delta > 0 -> "WIN ($pv vs $dv)! +$delta PTS"
        delta < 0 -> "DEALER WINS ($dv vs $pv)"
        else -> "PUSH ($pv vs $dv)"
      }
    handOver = true
  }

  fun nextHand() {
    if (mode == SuiteMode.TWO_PLAYER && activeIsP1) {
      activeIsP1 = false
      dealHand()
      return
    }
    if (round >= 5 || points <= 0) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.BLACKJACK,
        winnerIsP1 = if (mode == SuiteMode.TWO_PLAYER) points >= p2Points else null,
        isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
        isSoloOrCoop = mode == SuiteMode.SOLO,
        p1Score = points,
        p2Score = if (mode == SuiteMode.TWO_PLAYER) p2Points else 0,
        modeTag = mode.shortLabel,
        detail = "$points PTS",
      )
    } else {
      activeIsP1 = true
      round++
      dealHand()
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
      game = ArcadeGame.BLACKJACK,
      title = "BLACKJACK 21",
      subtitle = "Classic Point-Score Card Table · 5-Hand Series",
      bgTop = bg,
      bgBottom = Color(0xFF064E3B),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO 5-HAND", "Beat the dealer across 5 hands using arcade points only.", "PLAY SOLO", c1, Icons.Filled.Person),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P SHOWDOWN", "Take turns vs the dealer to claim the highest point stack.", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Get as close to 21 as possible without going over. Aces count as 1 or 11.",
          "Tap HIT for another card, STAND to hold, or DOUBLE for a higher point round.",
          "Uses arcade points purely for leaderboard scores — highest stack after 5 hands wins!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
      SuiteArenaHudBar(
        leftLabel = if (mode == SuiteMode.TWO_PLAYER) "P1 PTS" else "POINTS",
        leftValue = "$points",
        leftColor = c1,
        centerTop = "HAND $round/5",
        centerBottom = if (mode == SuiteMode.TWO_PLAYER) (if (activeIsP1) "P1 TURN" else "P2 TURN") else "DEALER 17+",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2 PTS" else "TOTAL",
        rightValue = if (mode == SuiteMode.TWO_PLAYER) "$p2Points" else "${handTotal(playerHand)}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Text("DEALER (${if (handOver) handTotal(dealerHand) else "?"})", color = Color(0xFFCBD5E1), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          dealerHand.forEachIndexed { i, card ->
            CardChip(card, hidden = !handOver && i == 1)
          }
        }
      }

      Box(
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.Black.copy(alpha = 0.35f))
          .border(1.dp, c2.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
          .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(status, color = c2, fontWeight = FontWeight.Black, fontSize = 15.sp)
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        Text("${if (activeIsP1) "PLAYER 1" else "PLAYER 2"} (${handTotal(playerHand)})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          playerHand.forEach { card -> CardChip(card, hidden = false) }
        }
      }

      if (!handOver) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = {
              playerHand.add(draw())
              if (handTotal(playerHand) > 21) settle(stand = false)
            },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            colors = ButtonDefaults.buttonColors(containerColor = c1, contentColor = Color(0xFF04120C)),
          ) { Text("HIT", fontWeight = FontWeight.Black) }
          Button(
            onClick = { settle(stand = true) },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
            colors = ButtonDefaults.buttonColors(containerColor = c2, contentColor = Color(0xFF04120C)),
          ) { Text("STAND", fontWeight = FontWeight.Black) }
          if (playerHand.size == 2) {
            Button(
              onClick = {
                playerHand.add(draw())
                settle(stand = true, doubled = true)
              },
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color(0xFF04120C)),
            ) { Text("DOUBLE", fontWeight = FontWeight.Black) }
          }
        }
      } else {
        Button(
          onClick = ::nextHand,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          colors = ButtonDefaults.buttonColors(containerColor = c2, contentColor = Color.Black),
        ) {
          Text(if (round >= 5 && (mode == SuiteMode.SOLO || !activeIsP1)) "SEE RESULTS" else "NEXT HAND", fontWeight = FontWeight.Black)
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BLACKJACK 21", c1, Color(0xFF064E3B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BLACKJACK,
        headline = if (mode == SuiteMode.TWO_PLAYER) (if (points >= p2Points) "PLAYER 1 WINS!" else "PLAYER 2 WINS!") else "SERIES COMPLETE",
        summary = if (mode == SuiteMode.TWO_PLAYER) "Points $points – $p2Points" else "Final Arcade Points",
        accent = c2,
        bgColor = Color(0xFF064E3B),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "${maxOf(points, if (mode == SuiteMode.TWO_PLAYER) p2Points else 0)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun CardChip(card: PlayCard, hidden: Boolean) {
  Box(
    modifier =
      Modifier
        .size(width = 62.dp, height = 90.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(if (hidden) Color(0xFF1E3A8A) else Color(0xFFF8FAFC))
        .border(2.dp, if (hidden) Color(0xFF93C5FD) else Color(0xFFCBD5E1), RoundedCornerShape(10.dp)),
    contentAlignment = Alignment.Center,
  ) {
    if (hidden) {
      Text("★", color = Color(0xFFFACC15), fontSize = 24.sp)
    } else {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(card.rank, color = if (card.isRed) Color(0xFFDC2626) else Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 20.sp)
        Text(card.suit, color = if (card.isRed) Color(0xFFDC2626) else Color(0xFF0F172A), fontSize = 20.sp)
      }
    }
  }
}
