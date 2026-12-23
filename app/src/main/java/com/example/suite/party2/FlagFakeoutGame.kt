package com.example.suite.party2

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArcadeGame
import com.example.model.MatchScreen
import com.example.suite.SuiteArenaHudBar
import com.example.suite.SuiteFrameLoop
import com.example.suite.SuiteJuiceAudio
import com.example.suite.SuiteLobbyScreen
import com.example.suite.SuiteMode
import com.example.suite.SuiteModeOption
import com.example.suite.SuiteParkPrefs
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore
import com.example.suite.parkTick
import com.example.suite.tilt.ParkHaptics
import kotlin.random.Random

@Composable
fun FlagFakeoutGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.TWO_PLAYER) }
  // 0=WAIT, 1=LEFT (RED), 2=RIGHT (WHITE/BLUE)
  var targetFlag by remember { mutableIntStateOf(0) }
  var fakeFlag by remember { mutableIntStateOf(0) }
  var phase by remember { mutableIntStateOf(0) } // 0=PAUSE, 1=FAKEOUT?, 2=COMMIT!
  var timer by remember { mutableFloatStateOf(1.2f) }
  var round by remember { mutableIntStateOf(1) }
  var p1Score by remember { mutableIntStateOf(0) }
  var p2Score by remember { mutableIntStateOf(0) }
  var p1Locked by remember { mutableIntStateOf(0) }
  var p2Locked by remember { mutableIntStateOf(0) }
  var banner by remember { mutableStateOf("WATCH THE FLAGS...") }
  var winnerText by remember { mutableStateOf("") }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val leftCol = Color(0xFFEF4444)
  val rightCol = Color(0xFF38BDF8)
  val bg = Color(0xFF172554)

  fun startRound() {
    phase = 0
    fakeFlag = 0
    targetFlag = 0
    p1Locked = 0
    p2Locked = 0
    timer = (1.1f + Random.nextFloat() * 0.9f)
    banner = "WAIT FOR IT..."
  }

  fun start(m: SuiteMode) {
    mode = m
    round = 1
    p1Score = 0
    p2Score = 0
    startRound()
    screen = MatchScreen.PLAYING
  }

  fun finish(headline: String, p1Win: Boolean?) {
    winnerText = headline
    winnerIsP1 = p1Win
    screen = MatchScreen.VICTORY
    ParkHaptics.successChime(context)
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.FLAG_FAKEOUT,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = mode == SuiteMode.SOLO,
      p1Score = maxOf(p1Score, p2Score),
      p2Score = p2Score,
      modeTag = mode.shortLabel,
      detail = "RD $round",
    )
  }

  fun tapFlag(isP1: Boolean, choice: Int) {
    if (screen != MatchScreen.PLAYING) return
    if (phase != 2) {
      // Early fake-out penalty!
      if (isP1) p1Score = (p1Score - 40).coerceAtLeast(0) else p2Score = (p2Score - 40).coerceAtLeast(0)
      banner = "FAKEOUT!! TOO EARLY!"
      ParkHaptics.wallBump(context)
      SuiteJuiceAudio.playMiss()
      return
    }
    if (isP1 && p1Locked != 0) return
    if (!isP1 && p2Locked != 0) return

    if (isP1) p1Locked = choice else p2Locked = choice
    val correct = choice == targetFlag
    if (correct) {
      val bonus = if ((isP1 && p2Locked == 0) || (!isP1 && p1Locked == 0)) 150 else 90
      if (isP1) p1Score += bonus else p2Score += bonus
      SuiteJuiceAudio.playScore()
      haptic.parkTick()
      banner = "${if (isP1) SuiteParkPrefs.kid1Name else SuiteParkPrefs.kid2Name} +$bonus!"
    } else {
      ParkHaptics.wallBump(context)
      SuiteJuiceAudio.playMiss()
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timer -= dt
    if (timer <= 0f) {
      when (phase) {
        0 -> {
          if (Random.nextFloat() < 0.55f) {
            phase = 1
            fakeFlag = if (Random.nextBoolean()) 1 else 2
            timer = 0.65f
            banner = "WAIT...!"
            SuiteJuiceAudio.playTick()
          } else {
            phase = 2
            fakeFlag = 0
            targetFlag = if (Random.nextBoolean()) 1 else 2
            timer = 1.65f
            banner = if (targetFlag == 1) "RED LEFT!!" else "BLUE RIGHT!!"
            haptic.parkTick()
          }
        }
        1 -> {
          phase = 2
          targetFlag = if (Random.nextBoolean()) 1 else 2
          fakeFlag = 0
          timer = 1.6f
          banner = if (targetFlag == 1) "RED LEFT!!" else "BLUE RIGHT!!"
          haptic.parkTick()
        }
        else -> {
          if (round >= 8) {
            when {
              mode == SuiteMode.SOLO -> finish("FLAG MASTER!", true)
              p1Score > p2Score -> finish("${SuiteParkPrefs.kid1Name} WINS!", true)
              p2Score > p1Score -> finish("${SuiteParkPrefs.kid2Name} WINS!", false)
              else -> finish("PHOTO TIE!", null)
            }
          } else {
            round++
            startRound()
          }
        }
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
      game = ArcadeGame.FLAG_FAKEOUT,
      title = "FLAG FAKEOUT",
      subtitle = "Cheeky Captain Flag Duel · Don't Fall for the Fake-Out!",
      bgTop = bg,
      bgBottom = Color(0xFF312E81),
      primaryAccent = rightCol,
      secondaryAccent = leftCol,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P COUCH REFLEX", "Both kids race to match the captain's REAL flag across 8 rounds!", "PLAY 2P", rightCol, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO REFLEX", "Stay sharp! Don't jump on a sneaky half-raise fake-out.", "PLAY SOLO", leftCol, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Watch the mascot captain raise either the RED (Left) or BLUE (Right) flag.",
          "Watch out for sneaky half-raised fake-outs — tapping early costs 40 points!",
          "First kid to tap the REAL final flag grabs the big bonus!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF0F172A))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (mode == SuiteMode.TWO_PLAYER) {
        FlagButtonRow(SuiteParkPrefs.kid2Name, leftCol, rightCol, { tapFlag(false, 1) }, { tapFlag(false, 2) })
      }

      SuiteArenaHudBar(
        leftLabel = SuiteParkPrefs.kid1Name,
        leftValue = "$p1Score",
        leftColor = SuiteParkPrefs.kid1Color,
        centerTop = "ROUND $round/8",
        centerBottom = banner,
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) SuiteParkPrefs.kid2Name else "MODE",
        rightValue = if (mode == SuiteMode.TWO_PLAYER) "$p2Score" else "SOLO",
        rightColor = if (mode == SuiteMode.TWO_PLAYER) SuiteParkPrefs.kid2Color else Color(0xFFFACC15),
        accentBorder = if (phase == 2) (if (targetFlag == 1) leftCol else rightCol) else Color(0xFFFACC15),
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8), Color(0xFF15803D))))
          .border(2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(24.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height * 0.56f

          // Carnival stage deck
          drawRect(Color(0xFF16A34A), Offset(0f, size.height * 0.72f), Size(size.width, size.height * 0.28f))
          drawRoundRect(Color(0xFFB45309), Offset(cx - 110f, size.height * 0.72f), Size(220f, 34f), CornerRadius(12f))

          // Cute masked mascot captain!
          drawRoundRect(Color(0xFF0F172A), Offset(cx - 52f, cy - 34f), Size(104f, 114f), CornerRadius(32f))
          drawCircle(Color(0xFFFACC15), 54f, Offset(cx, cy - 58f))
          drawCircle(Color.White, 54f, Offset(cx, cy - 58f), style = Stroke(5f))
          // Eyes
          drawCircle(Color(0xFF0F172A), 8f, Offset(cx - 18f, cy - 64f))
          drawCircle(Color(0xFF0F172A), 8f, Offset(cx + 18f, cy - 64f))
          drawCircle(Color.White, 3f, Offset(cx - 20f, cy - 66f))
          drawCircle(Color.White, 3f, Offset(cx + 16f, cy - 66f))

          // Left RED flag
          val leftRaise = if (targetFlag == 1 && phase == 2) -105f else if (fakeFlag == 1 && phase == 1) -42f else 28f
          val lEnd = Offset(cx - 125f, cy + leftRaise)
          drawLine(Color(0xFF78350F), Offset(cx - 48f, cy + 4f), lEnd, 11f, StrokeCap.Round)
          val lp = Path().apply {
            moveTo(lEnd.x, lEnd.y)
            lineTo(lEnd.x - 58f, lEnd.y + 16f)
            lineTo(lEnd.x - 10f, lEnd.y + 46f)
            close()
          }
          drawPath(lp, leftCol)
          drawPath(lp, Color.White, style = Stroke(3f))

          // Right BLUE flag
          val rightRaise = if (targetFlag == 2 && phase == 2) -105f else if (fakeFlag == 2 && phase == 1) -42f else 28f
          val rEnd = Offset(cx + 125f, cy + rightRaise)
          drawLine(Color(0xFF78350F), Offset(cx + 48f, cy + 4f), rEnd, 11f, StrokeCap.Round)
          val rp = Path().apply {
            moveTo(rEnd.x, rEnd.y)
            lineTo(rEnd.x + 58f, rEnd.y + 16f)
            lineTo(rEnd.x + 10f, rEnd.y + 46f)
            close()
          }
          drawPath(rp, rightCol)
          drawPath(rp, Color.White, style = Stroke(3f))
        }
      }

      FlagButtonRow(SuiteParkPrefs.kid1Name, leftCol, rightCol, { tapFlag(true, 1) }, { tapFlag(true, 2) })
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("FLAG FAKEOUT", rightCol, Color(0xFF1E1B4B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.FLAG_FAKEOUT,
        headline = winnerText.ifEmpty { "GAME OVER!" },
        summary = "${SuiteParkPrefs.kid1Name} $p1Score" + if (mode == SuiteMode.TWO_PLAYER) " vs ${SuiteParkPrefs.kid2Name} $p2Score" else " PTS",
        accent = if (winnerIsP1 == false) SuiteParkPrefs.kid2Color else Color(0xFFFACC15),
        bgColor = Color(0xFF1E1B4B),
        primaryStatLabel = "BEST",
        primaryStatValue = "${maxOf(p1Score, p2Score)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun FlagButtonRow(label: String, leftCol: Color, rightCol: Color, onLeft: () -> Unit, onRight: () -> Unit) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Box(
      Modifier
        .weight(1f)
        .height(66.dp)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .background(leftCol)
        .border(2.5.dp, Color.White, RoundedCornerShape(18.dp))
        .clickable(onClick = onLeft),
      contentAlignment = Alignment.Center,
    ) {
      Text("RED ($label)", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
    Box(
      Modifier
        .weight(1f)
        .height(66.dp)
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(18.dp))
        .background(rightCol)
        .border(2.5.dp, Color.White, RoundedCornerShape(18.dp))
        .clickable(onClick = onRight),
      contentAlignment = Alignment.Center,
    ) {
      Text("BLUE ($label)", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
  }
}
