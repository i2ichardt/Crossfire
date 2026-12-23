package com.example.suite.party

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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

private data class TriviaQ(val cat: String, val q: String, val opts: List<String>, val ans: Int)

private val TRIVIA_BANK =
  listOf(
    TriviaQ("SCIENCE", "Which planet is known as the Red Planet?", listOf("Venus", "Mars", "Jupiter", "Saturn"), 1),
    TriviaQ("GEOGRAPHY", "What is the capital city of Japan?", listOf("Seoul", "Kyoto", "Tokyo", "Osaka"), 2),
    TriviaQ("SPORTS", "How many players are on the court per basketball team?", listOf("4", "5", "6", "7"), 1),
    TriviaQ("SCIENCE", "What gas do plants absorb from the air?", listOf("Oxygen", "Hydrogen", "Carbon Dioxide", "Helium"), 2),
    TriviaQ("HISTORY", "In which country were the ancient pyramids of Giza built?", listOf("Mexico", "Egypt", "Greece", "Peru"), 1),
    TriviaQ("TECH", "What does CPU stand for?", listOf("Central Processing Unit", "Computer Power Utility", "Core Pixel Unit", "Control Path Unit"), 0),
    TriviaQ("NATURE", "What is the largest mammal on Earth?", listOf("Elephant", "Giraffe", "Blue Whale", "Hippo"), 2),
    TriviaQ("GEOGRAPHY", "Which ocean is the largest on Earth?", listOf("Atlantic", "Indian", "Arctic", "Pacific"), 3),
    TriviaQ("POP", "How many strings does a standard guitar have?", listOf("4", "5", "6", "8"), 2),
    TriviaQ("SCIENCE", "What is the chemical symbol for Gold?", listOf("Ag", "Gd", "Au", "Go"), 2),
    TriviaQ("SPORTS", "In bowling, knocking down all 10 pins on your first roll is a...", listOf("Spare", "Strike", "Split", "Turkey"), 1),
    TriviaQ("SPACE", "Which star is closest to Earth?", listOf("Polaris", "Alpha Centauri", "The Sun", "Sirius"), 2),
    TriviaQ("FOOD", "Which fruit is traditionally dried to make raisins?", listOf("Plum", "Grape", "Fig", "Date"), 1),
    TriviaQ("GEOGRAPHY", "Which continent has the most countries?", listOf("Asia", "Europe", "Africa", "South America"), 2),
    TriviaQ("MATH", "What is the square root of 144?", listOf("10", "11", "12", "14"), 2),
    TriviaQ("ANIMALS", "How many legs does a spider have?", listOf("6", "8", "10", "12"), 1),
    TriviaQ("MUSIC", "How many keys are on a standard grand piano?", listOf("66", "76", "88", "96"), 2),
    TriviaQ("TECH", "Which company created the Android operating system?", listOf("Apple", "Microsoft", "Google", "Sony"), 2),
    TriviaQ("SCIENCE", "At what temperature Celsius does water boil?", listOf("90°C", "100°C", "110°C", "120°C"), 1),
    TriviaQ("GAMES", "How many squares are on a standard chessboard?", listOf("48", "56", "64", "81"), 2),
  )

@Composable
fun BuzzerTriviaGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.TWO_PLAYER) }
  var deck by remember { mutableStateOf(TRIVIA_BANK.shuffled().take(10)) }
  var qIndex by remember { mutableIntStateOf(0) }
  var buzzedPlayer by remember { mutableStateOf<Int?>(null) } // 1 or 2
  var feedback by remember { mutableStateOf("") }
  var p1Score by remember { mutableIntStateOf(0) }
  var p2Score by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF00E5FF)
  val c2 = Color(0xFFF472B6)
  val bg = Color(0xFF1A092E)

  fun start(m: SuiteMode) {
    mode = m; deck = TRIVIA_BANK.shuffled().take(10); qIndex = 0
    buzzedPlayer = if (m == SuiteMode.CPU) 1 else null
    feedback = ""; p1Score = 0; p2Score = 0; screen = MatchScreen.PLAYING
  }

  fun nextQuestion() {
    if (qIndex + 1 >= deck.size) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.BUZZER_TRIVIA,
        winnerIsP1 = p1Score >= p2Score,
        isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
        isSoloOrCoop = false,
        p1Score = p1Score,
        p2Score = p2Score,
        modeTag = mode.shortLabel,
        detail = "$p1Score–$p2Score",
      )
    } else {
      qIndex++
      buzzedPlayer = if (mode == SuiteMode.CPU) 1 else null
      feedback = ""
    }
  }

  fun answer(optIdx: Int) {
    val q = deck[qIndex]
    val p = buzzedPlayer ?: return
    val correct = optIdx == q.ans
    if (correct) {
      if (p == 1) p1Score += 100 else p2Score += 100
      feedback = "P$p CORRECT! +100 (${q.opts[q.ans]})"
    } else {
      if (p == 1) p1Score = (p1Score - 25).coerceAtLeast(0) else p2Score = (p2Score - 25).coerceAtLeast(0)
      if (mode == SuiteMode.CPU) {
        p2Score += 50
        feedback = "MISS! Answer: ${q.opts[q.ans]}"
      } else {
        feedback = "P$p WRONG (-25)! Answer: ${q.opts[q.ans]}"
      }
    }
    nextQuestion()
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
      game = ArcadeGame.BUZZER_TRIVIA,
      title = "BUZZER TRIVIA",
      subtitle = "Face-to-Face Tabletop Quiz · First Buzz Wins!",
      bgTop = bg,
      bgBottom = Color(0xFF2B124C),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P BUZZER SHOWDOWN", "Hit your buzzer first to lock in and answer!", "PLAY 2P QUIZ", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.CPU, "1P QUIZ CHALLENGE", "Answer 10 rapid-fire trivia questions against CPU.", "PLAY 1P QUIZ", c1, Icons.Filled.Quiz),
        ),
      rules =
        listOf(
          "In 2P mode, both players watch the question and slam their BUZZ button first.",
          "Correct answers earn +100 pts. Wrong answers deduct -25 pts!",
          "Highest score after 10 trivia rounds wins the crown.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val q = deck[qIndex]

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      if (mode == SuiteMode.TWO_PLAYER && buzzedPlayer == null) {
        Button(
          onClick = { buzzedPlayer = 2 },
          colors = ButtonDefaults.buttonColors(containerColor = c2, contentColor = Color.White),
          modifier = Modifier.fillMaxWidth().height(64.dp).graphicsLayer { rotationZ = 180f },
          shape = RoundedCornerShape(16.dp),
        ) { Text("P2 BUZZ IN!", fontWeight = FontWeight.Black, fontSize = 20.sp) }
      }

      SuiteArenaHudBar(
        leftLabel = "P1",
        leftValue = "$p1Score",
        leftColor = c1,
        centerTop = "Q ${qIndex + 1}/${deck.size}",
        centerBottom = q.cat,
        rightLabel = if (mode == SuiteMode.CPU) "CPU" else "P2",
        rightValue = "$p2Score",
        rightColor = c2,
        accentBorder = Color(0xFFFACC15),
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Column(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(Color.Black.copy(alpha = 0.42f))
          .border(2.dp, Color(0xFFFACC15).copy(alpha = 0.6f), RoundedCornerShape(20.dp))
          .padding(18.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(q.q, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp, textAlign = TextAlign.Center)
        if (feedback.isNotBlank()) {
          Spacer(Modifier.height(10.dp))
          Text(feedback, color = Color(0xFFFACC15), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(18.dp))
        if (buzzedPlayer != null) {
          Text("PLAYER $buzzedPlayer — PICK YOUR ANSWER", color = if (buzzedPlayer == 1) c1 else c2, fontWeight = FontWeight.Black)
          Spacer(Modifier.height(10.dp))
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.opts.forEachIndexed { idx, opt ->
              Box(
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(12.dp))
                  .background((if (buzzedPlayer == 1) c1 else c2).copy(alpha = 0.2f))
                  .border(1.5.dp, if (buzzedPlayer == 1) c1 else c2, RoundedCornerShape(12.dp))
                  .clickable { answer(idx) }
                  .padding(vertical = 12.dp, horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
              ) {
                Text("${'A' + idx}. $opt", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            }
          }
        } else {
          Text("FIRST TO BUZZ ANSWERS!", color = Color(0xFFFACC15), fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
      }

      if (mode == SuiteMode.TWO_PLAYER && buzzedPlayer == null) {
        Button(
          onClick = { buzzedPlayer = 1 },
          colors = ButtonDefaults.buttonColors(containerColor = c1, contentColor = Color.Black),
          modifier = Modifier.fillMaxWidth().height(64.dp),
          shape = RoundedCornerShape(16.dp),
        ) { Text("P1 BUZZ IN!", fontWeight = FontWeight.Black, fontSize = 20.sp) }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BUZZER TRIVIA", c1, Color(0xFF2B124C), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BUZZER_TRIVIA,
        headline = if (p1Score >= p2Score) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Final Score: P1 $p1Score – ${if (mode == SuiteMode.CPU) "CPU" else "P2"} $p2Score",
        accent = if (p1Score >= p2Score) c1 else c2,
        bgColor = Color(0xFF2B124C),
        primaryStatLabel = "WINNING SCORE",
        primaryStatValue = "${maxOf(p1Score, p2Score)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
