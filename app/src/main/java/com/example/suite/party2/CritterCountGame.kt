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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.suite.coop.CoopArtKit
import com.example.suite.parkTick
import com.example.suite.tilt.ParkHaptics
import kotlin.random.Random

private data class CritterItem(val kind: Int, val y: Float, val speed: Float, val delay: Float)

@Composable
fun CritterCountGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.TWO_PLAYER) }
  // 0=Duck, 1=Ghost, 2=Balloon
  var targetKind by remember { mutableIntStateOf(0) }
  var critters by remember { mutableStateOf(emptyList<CritterItem>()) }
  var answerCount by remember { mutableIntStateOf(0) }
  var choices by remember { mutableStateOf(listOf(3, 4, 5, 6)) }
  var phase by remember { mutableIntStateOf(0) } // 0=WATCH, 1=GUESS, 2=REVEAL
  var timer by remember { mutableFloatStateOf(0f) }
  var round by remember { mutableIntStateOf(1) }
  var p1Score by remember { mutableIntStateOf(0) }
  var p2Score by remember { mutableIntStateOf(0) }
  var currentGuesser by remember { mutableIntStateOf(1) } // 1 or 2 for pass-play turns
  var resultBanner by remember { mutableStateOf("") }

  val c1 = SuiteParkPrefs.kid1Color
  val c2 = SuiteParkPrefs.kid2Color
  val bg = Color(0xFF0C4A6E)

  fun kindName(k: Int) = when (k) { 0 -> "RUBBER DUCKS"; 1 -> "CUTE GHOSTS"; else -> "BALLOONS" }

  fun startRound() {
    targetKind = Random.nextInt(3)
    val nTarget = 3 + Random.nextInt(5)
    answerCount = nTarget
    val items = mutableListOf<CritterItem>()
    repeat(nTarget) {
      items += CritterItem(targetKind, 0.16f + Random.nextFloat() * 0.68f, 0.36f + Random.nextFloat() * 0.24f, Random.nextFloat() * 2.2f)
    }
    repeat(6 + round) {
      val other = (targetKind + 1 + Random.nextInt(2)) % 3
      items += CritterItem(other, 0.16f + Random.nextFloat() * 0.68f, 0.36f + Random.nextFloat() * 0.28f, Random.nextFloat() * 2.2f)
    }
    critters = items
    val set = mutableSetOf(nTarget)
    while (set.size < 4) set += (nTarget + Random.nextInt(-2, 3)).coerceAtLeast(1)
    choices = set.toList().sorted()
    phase = 0
    timer = 0f
    resultBanner = "COUNT THE ${kindName(targetKind)}!"
  }

  fun start(m: SuiteMode) {
    mode = m
    round = 1
    p1Score = 0
    p2Score = 0
    currentGuesser = 1
    startRound()
    screen = MatchScreen.PLAYING
  }

  fun pickAnswer(num: Int) {
    if (screen != MatchScreen.PLAYING || phase != 1) return
    val ok = num == answerCount
    if (ok) {
      if (currentGuesser == 1) p1Score += 150 else p2Score += 150
      resultBanner = "YES! EXACTLY $answerCount!"
      SuiteJuiceAudio.playScore()
      haptic.parkTick()
    } else {
      resultBanner = "NOPE! THERE WERE $answerCount!"
      ParkHaptics.wallBump(context)
      SuiteJuiceAudio.playMiss()
    }
    phase = 2
    timer = 1.4f
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timer += dt
    if (phase == 0 && timer >= 4.4f) {
      phase = 1
      timer = 0f
    } else if (phase == 2 && timer >= 2.8f) {
      if (round >= 6) {
        screen = MatchScreen.VICTORY
        ParkHaptics.successChime(context)
        val p1Win = if (mode == SuiteMode.SOLO) true else p1Score >= p2Score
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.CRITTER_COUNT,
          winnerIsP1 = p1Win,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = mode == SuiteMode.SOLO,
          p1Score = maxOf(p1Score, p2Score),
          p2Score = p2Score,
          modeTag = mode.shortLabel,
          detail = "RD $round",
        )
      } else {
        round++
        if (mode == SuiteMode.TWO_PLAYER) currentGuesser = if (currentGuesser == 1) 2 else 1
        startRound()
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
      game = ArcadeGame.CRITTER_COUNT,
      title = "CRITTER COUNT",
      subtitle = "Chaos Counting Memory Show · Don't Blink!",
      bgTop = bg,
      bgBottom = Color(0xFF0369A1),
      primaryAccent = Color(0xFFFACC15),
      secondaryAccent = Color(0xFFF472B6),
      modes =
        listOf(
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P PASS & COUNT", "Take turns counting ducks, ghosts & balloons across 6 wild waves!", "PLAY 2P", Color(0xFFF472B6), Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO MEMORY", "Keep sharp eyes and nail all 6 exact counts!", "PLAY SOLO", Color(0xFFFACC15), Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Watch the target critter banner at the top of the screen.",
          "Count ONLY that critter as ducks, ghosts, and balloons zoom across the stage!",
          "Lock in your exact count when the curtains close!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF082F49))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SuiteArenaHudBar(
        leftLabel = SuiteParkPrefs.kid1Name,
        leftValue = "$p1Score",
        leftColor = c1,
        centerTop = "ROUND $round/6",
        centerBottom = resultBanner,
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) SuiteParkPrefs.kid2Name else "TARGET",
        rightValue = if (mode == SuiteMode.TWO_PLAYER) "$p2Score" else "?",
        rightColor = if (mode == SuiteMode.TWO_PLAYER) c2 else Color(0xFFFACC15),
        accentBorder = Color(0xFFFACC15),
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF7DD3FC), Color(0xFF4ADE80))))
          .border(2.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center,
      ) {
        if (phase == 0) {
          Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            with(CoopArtKit) {
              critters.forEach { it ->
                val t = timer - it.delay
                if (t >= 0f) {
                  val x = -60f + t * it.speed * (w + 140f)
                  val y = it.y * h
                  if (x in -80f..(w + 80f)) {
                    when (it.kind) {
                      0 -> drawRubberDuck(Offset(x, y), 26f)
                      1 -> drawCuteGhost(Offset(x, y), 1.05f, Color(0xFFE0F2FE))
                      else -> drawGlossyBalloon(Offset(x, y), 26f, Color(0xFFEC4899))
                    }
                  }
                }
              }
            }
          }
        } else {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              if (phase == 2) resultBanner else "HOW MANY ${kindName(targetKind)}?",
              color = Color(0xFF0F172A),
              fontWeight = FontWeight.Black,
              fontSize = 22.sp,
            )
            if (phase == 1 && mode == SuiteMode.TWO_PLAYER) {
              Text(
                "${if (currentGuesser == 1) SuiteParkPrefs.kid1Name else SuiteParkPrefs.kid2Name}'S GUESS",
                color = Color(0xFF0369A1),
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
              )
            }
          }
        }
      }

      if (phase == 1) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          choices.forEach { num ->
            Box(
              Modifier
                .weight(1f)
                .height(68.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFFFACC15))
                .border(2.5.dp, Color.White, RoundedCornerShape(18.dp))
                .clickable { pickAnswer(num) },
              contentAlignment = Alignment.Center,
            ) {
              Text("$num", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 26.sp)
            }
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("CRITTER COUNT", Color(0xFFFACC15), Color(0xFF0369A1), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.CRITTER_COUNT,
        headline = if (mode == SuiteMode.SOLO) "SHARP EYES!" else if (p1Score >= p2Score) "${SuiteParkPrefs.kid1Name} WINS!" else "${SuiteParkPrefs.kid2Name} WINS!",
        summary = "${SuiteParkPrefs.kid1Name} $p1Score" + if (mode == SuiteMode.TWO_PLAYER) " vs ${SuiteParkPrefs.kid2Name} $p2Score" else " PTS",
        accent = Color(0xFFFACC15),
        bgColor = Color(0xFF0369A1),
        primaryStatLabel = "SCORE",
        primaryStatValue = "${maxOf(p1Score, p2Score)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
