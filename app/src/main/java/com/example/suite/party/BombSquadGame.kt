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
import androidx.compose.material.icons.filled.Warning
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
import com.example.suite.SuiteFrameLoop
import com.example.suite.SuiteLobbyScreen
import com.example.suite.SuiteMode
import com.example.suite.SuiteModeOption
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore
import kotlin.random.Random

private val WIRE_COLORS = listOf("RED" to Color(0xFFEF4444), "BLUE" to Color(0xFF38BDF8), "GOLD" to Color(0xFFFACC15), "MINT" to Color(0xFF34D399))

private class BombModule(
  val targetWireIdx: Int,
  val keypadOrder: List<Int>,
  val switchTarget: Boolean,
  val clueText: String,
) {
  var wireCut = false
  var keypadStep = 0
  var switchDone = false
  fun isDefused(): Boolean = wireCut && keypadStep >= 3 && switchDone
}

private fun makeBomb(level: Int): BombModule {
  val wire = Random.nextInt(4)
  val digits = (1..4).shuffled().take(3)
  val sw = Random.nextBoolean()
  val clue = "WIRE: Cut ${WIRE_COLORS[wire].first}\nCODE: ${digits.joinToString(" → ")}\nARM: Flip ${if (sw) "UP" else "DOWN"}"
  return BombModule(wire, digits, sw, clue)
}

@Composable
fun BombSquadGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var bomb by remember { mutableStateOf(makeBomb(1)) }
  var level by remember { mutableIntStateOf(1) }
  var strikes by remember { mutableIntStateOf(0) }
  var timer by remember { mutableStateOf(45f) }
  var score by remember { mutableIntStateOf(0) }
  var status by remember { mutableStateOf("Work together to defuse every module!") }

  val c1 = Color(0xFFEF4444)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF1A0A0A)

  fun start(unused: SuiteMode) {
    level = 1; strikes = 0; timer = 45f; score = 0
    bomb = makeBomb(1); status = "TOP = MANUAL · BOTTOM = CONTROLS"
    screen = MatchScreen.PLAYING
  }

  fun failGame() {
    screen = MatchScreen.VICTORY
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.BOMB_SQUAD,
      winnerIsP1 = score > 0,
      isTwoPlayer = true,
      isSoloOrCoop = true,
      p1Score = score,
      modeTag = "CO-OP",
      detail = "${level - 1} bombs defused",
    )
  }

  fun checkDefused() {
    if (bomb.isDefused()) {
      score += 250 + timer.toInt() * 10
      level++
      timer = (45f - (level - 1) * 3f).coerceAtLeast(22f)
      bomb = makeBomb(level)
      status = "BOMB DEFUSED! NEXT DEVICE ARMED"
    }
  }

  fun strike(msg: String) {
    strikes++
    status = "STRIKE $strikes/3! $msg"
    if (strikes >= 3) failGame()
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timer = (timer - dt).coerceAtLeast(0f)
    if (timer <= 0f) failGame()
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
      game = ArcadeGame.BOMB_SQUAD,
      title = "BOMB SQUAD CO-OP",
      subtitle = "Split-Role Manual & Defusal Team Challenge",
      bgTop = bg,
      bgBottom = Color(0xFF331414),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P SPLIT-ROLE CO-OP", "One player reads the upside-down Manual, the other defuses the Bomb!", "DEPLOY SQUAD", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Top half (rotated 180°) shows the Expert Manual clues for the active bomb.",
          "Bottom half holds the live Wires, 1-2-3-4 Keypad, and Safety Switch.",
          "3 strikes or hitting 0s detonates the device — clear as many as possible!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      // TOP HALF: Upside-down Expert Manual
      Column(
        Modifier
          .weight(0.75f)
          .fillMaxWidth()
          .graphicsLayer { rotationZ = 180f }
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xFF1F2937))
          .border(2.dp, c2, RoundedCornerShape(18.dp))
          .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text("DEFUSAL MANUAL — BOMB #$level", color = c2, fontWeight = FontWeight.Black, fontSize = 14.sp)
        Spacer(Modifier.height(10.dp))
        Text(bomb.clueText, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center, lineHeight = 28.sp)
      }

      SuiteArenaHudBar(
        leftLabel = "DEFUSED",
        leftValue = "${level - 1}",
        leftColor = Color(0xFF34D399),
        centerTop = "${"%.1f".format(timer)}s",
        centerBottom = status,
        rightLabel = "STRIKES",
        rightValue = "$strikes/3",
        rightColor = c1,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      // BOTTOM HALF: Live Bomb Controls
      Column(
        Modifier
          .weight(1.25f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(Color(0xFF260D0D))
          .border(2.dp, c1, RoundedCornerShape(18.dp))
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Module 1: Wires
        Text(if (bomb.wireCut) "1. WIRE CUT ✓" else "1. CUT THE RIGHT WIRE", color = if (bomb.wireCut) Color(0xFF34D399) else c2, fontWeight = FontWeight.Black, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          WIRE_COLORS.forEachIndexed { idx, (label, col) ->
            Box(
              Modifier
                .weight(1f)
                .height(48.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (bomb.wireCut) Color.DarkGray else col)
                .clickable(enabled = !bomb.wireCut) {
                  if (idx == bomb.targetWireIdx) { bomb.wireCut = true; status = "GOOD CUT!"; checkDefused() }
                  else strike("Wrong wire!")
                },
              contentAlignment = Alignment.Center,
            ) { Text(label, color = Color.Black, fontWeight = FontWeight.Black, fontSize = 11.sp) }
          }
        }

        // Module 2: Keypad Code
        Text(if (bomb.keypadStep >= 3) "2. CODE ENTERED ✓" else "2. ENTER CODE (${bomb.keypadStep}/3)", color = if (bomb.keypadStep >= 3) Color(0xFF34D399) else c2, fontWeight = FontWeight.Black, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          (1..4).forEach { digit ->
            Box(
              Modifier
                .weight(1f)
                .height(50.dp)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF334155))
                .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .clickable(enabled = bomb.keypadStep < 3) {
                  if (digit == bomb.keypadOrder[bomb.keypadStep]) {
                    bomb.keypadStep++
                    status = "BEEP! (${bomb.keypadStep}/3)"
                    checkDefused()
                  } else {
                    bomb.keypadStep = 0
                    strike("Wrong code!")
                  }
                },
              contentAlignment = Alignment.Center,
            ) { Text("$digit", color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp) }
          }
        }

        // Module 3: Safety Switch
        Text(if (bomb.switchDone) "3. SAFETY ARMED ✓" else "3. FLIP SAFETY SWITCH", color = if (bomb.switchDone) Color(0xFF34D399) else c2, fontWeight = FontWeight.Black, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Button(
            onClick = {
              if (bomb.switchTarget) { bomb.switchDone = true; status = "SAFETY SET!"; checkDefused() } else strike("Wrong switch!")
            },
            enabled = !bomb.switchDone,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34D399), contentColor = Color.Black),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) { Text("FLIP UP", fontWeight = FontWeight.Black) }
          Button(
            onClick = {
              if (!bomb.switchTarget) { bomb.switchDone = true; status = "SAFETY SET!"; checkDefused() } else strike("Wrong switch!")
            },
            enabled = !bomb.switchDone,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFB923C), contentColor = Color.Black),
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          ) { Text("FLIP DOWN", fontWeight = FontWeight.Black) }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BOMB SQUAD", c1, Color(0xFF331414), { screen = MatchScreen.PLAYING }, { start(SuiteMode.COOP) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BOMB_SQUAD,
        headline = if (level > 1) "SQUAD DEFUSED ${level - 1}!" else "BOOM! DETONATED",
        summary = "Co-op Team Score",
        accent = if (level > 1) c2 else c1,
        bgColor = Color(0xFF331414),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(SuiteMode.COOP) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
