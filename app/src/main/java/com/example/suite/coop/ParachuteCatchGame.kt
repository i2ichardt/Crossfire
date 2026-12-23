package com.example.suite.coop

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.abs
import kotlin.random.Random

private class DropPrize(val x: Float, var y: Float, val good: Boolean, val color: Color)

private class ParachuteState {
  var netX = 0.5f
  var moveLeft = false
  var moveRight = false
  var score = 0
  var caught = 0
  var lives = 3
  var spawnTimer = 0.6f
  val drops = mutableListOf<DropPrize>()

  fun step(dt: Float): Boolean {
    val speed = 0.68f
    if (moveLeft && !moveRight) netX -= speed * dt
    if (moveRight && !moveLeft) netX += speed * dt
    netX = netX.coerceIn(0.14f, 0.86f)

    spawnTimer -= dt
    if (spawnTimer <= 0f) {
      val good = Random.nextFloat() < 0.72f
      val col = if (good) listOf(Color(0xFFF472B6), Color(0xFFFACC15), Color(0xFF4ADE80), Color(0xFF38BDF8)).random() else Color(0xFF1F2937)
      drops.add(DropPrize(Random.nextFloat() * 0.82f + 0.09f, -0.05f, good, col))
      spawnTimer = (0.85f - caught * 0.01f).coerceAtLeast(0.42f)
    }

    val iter = drops.iterator()
    while (iter.hasNext()) {
      val d = iter.next()
      d.y += (0.34f + (caught * 0.004f).coerceAtMost(0.24f)) * dt
      if (d.y in 0.76f..0.85f && abs(d.x - netX) < 0.14f) {
        if (d.good) {
          caught++
          score += 50
        } else {
          lives--
          if (lives <= 0) return true
        }
        iter.remove()
        continue
      }
      if (d.y > 1.05f) {
        if (d.good) {
          lives--
          if (lives <= 0) return true
        }
        iter.remove()
      }
    }
    return false
  }
}

@Composable
fun ParachuteCatchGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(ParachuteState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFEC4899)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF0C1B3A)

  fun start(m: SuiteMode) {
    mode = m
    state = ParachuteState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.PARACHUTE_CATCH, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.caught} PRIZES")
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
      game = ArcadeGame.PARACHUTE_CATCH,
      title = "PARACHUTE CATCH",
      subtitle = "Hold the Net Together · Save Plushies, Dodge Anvils!",
      bgTop = bg,
      bgBottom = Color(0xFF1E3A8A),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP NET", "Kid 1 pulls LEFT, Kid 2 pulls RIGHT to position the net!", "CATCH TOGETHER", c1, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO CATCH", "Slide the safety net under every colorful falling prize.", "PLAY SOLO", c2, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Hold PULL LEFT (Kid 1) or PULL RIGHT (Kid 2) to move the prize net together.",
          "Catch colorful parachuting plushies for +50 pts each!",
          "Dodge heavy dark anvils — losing 3 hearts ends the round!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "SCORE",
        leftValue = "${state.score}",
        leftColor = c2,
        centerTop = "PRIZES ${state.caught}",
        centerBottom = "DODGE ANVILS!",
        rightLabel = "LIVES",
        rightValue = "♥".repeat(state.lives.coerceAtLeast(0)),
        rightColor = c1,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.dp, c2.copy(alpha = 0.6f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          with(CoopArtKit) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFFBAE6FD))))
            drawCloud(Offset(w * 0.24f, h * 0.14f), 0.95f, 0.85f)
            drawCloud(Offset(w * 0.78f, h * 0.22f), 0.80f, 0.8f)
            drawBuntingGarland(h * 0.04f, 8)
            // Grassy park ground
            drawRect(Brush.verticalGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))), Offset(0f, h * 0.88f), Size(w, h * 0.12f))
            // Drops
            state.drops.forEach { d ->
              val center = Offset(d.x * w, d.y * h)
              if (d.good) drawParachutePrize(center, (w / 380f).coerceIn(0.85f, 1.25f), d.color)
              else drawCartoonAnvil(center, (w / 380f).coerceIn(0.85f, 1.25f))
            }
            // Shared trampoline net held by both kids
            val nx = state.netX * w
            val ny = h * 0.80f
            drawCircle(c1, 16f, Offset(nx - w * 0.135f, ny + 12f))
            drawCircle(c2, 16f, Offset(nx + w * 0.135f, ny + 12f))
            drawRoundRect(Color(0xFF0F172A), Offset(nx - w * 0.13f, ny), Size(w * 0.26f, 24f), CornerRadius(12f, 12f))
            drawRoundRect(Brush.horizontalGradient(listOf(c1, Color(0xFFFACC15), c2)), Offset(nx - w * 0.115f, ny + 4f), Size(w * 0.23f, 16f), CornerRadius(8f, 8f))
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(84.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HoldCoopButton("◀ PULL LEFT\n(KID 1)", c1, Modifier.weight(1f)) { state.moveLeft = it }
        HoldCoopButton("PULL RIGHT ▶\n(KID 2)", c2, Modifier.weight(1f)) { state.moveRight = it }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("PARACHUTE", c1, Color(0xFF1E3A8A), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.PARACHUTE_CATCH,
        headline = "NICE CATCHING!",
        summary = "Saved ${state.caught} plushie prizes together!",
        accent = c1,
        bgColor = Color(0xFF1E3A8A),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
internal fun HoldCoopButton(label: String, color: Color, modifier: Modifier, onHold: (Boolean) -> Unit) {
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  val displayLabel = remember(label, com.example.suite.SuiteParkPrefs.kid1Name, com.example.suite.SuiteParkPrefs.kid2Name) {
    label
      .replace("KID 1", com.example.suite.SuiteParkPrefs.kid1Name)
      .replace("KID 2", com.example.suite.SuiteParkPrefs.kid2Name)
  }
  val sunny = com.example.suite.SuiteParkPrefs.sunnyMode
  Box(
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(18.dp))
      .background(
        Brush.verticalGradient(
          listOf(
            color.copy(alpha = if (sunny) 0.92f else 0.44f),
            color.copy(alpha = if (sunny) 0.72f else 0.24f),
          ),
        ),
      )
      .border(if (sunny) 3.dp else 2.5.dp, if (sunny) Color.White else color, RoundedCornerShape(18.dp))
      .pointerInput(Unit) {
        awaitEachGesture {
          awaitFirstDown(requireUnconsumed = false)
          if (com.example.suite.SuiteParkPrefs.hapticsEnabled) {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
          }
          com.example.suite.SuiteJuiceAudio.playTap()
          onHold(true)
          waitForUpOrCancellation()
          onHold(false)
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Text(
      displayLabel,
      color = if (sunny) Color(0xFF0F172A) else Color.White,
      fontWeight = FontWeight.Black,
      fontSize = 14.sp,
      lineHeight = 18.sp,
    )
  }
}
