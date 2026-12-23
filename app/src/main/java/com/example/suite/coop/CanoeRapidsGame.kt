package com.example.suite.coop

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
import kotlin.math.hypot
import kotlin.random.Random

private class RiverItem(val x: Float, var y: Float, val isDuck: Boolean, val r: Float = 0.055f)

private class CanoeState {
  var x = 0.5f
  var vx = 0f
  var angle = 0f
  var lives = 3
  var score = 0
  var ducks = 0
  var scroll = 0f
  var spawnTimer = 0.5f
  var invuln = 0f
  val items = mutableListOf<RiverItem>()

  fun paddleLeft() {
    // Left oar pushes boat forward & slightly RIGHT
    vx += 0.34f
    angle += 0.25f
    score += 2
  }

  fun paddleRight() {
    // Right oar pushes boat forward & slightly LEFT
    vx -= 0.34f
    angle -= 0.25f
    score += 2
  }

  fun step(dt: Float): Boolean {
    scroll += 0.42f * dt
    if (invuln > 0f) invuln -= dt
    x = (x + vx * dt).coerceIn(0.10f, 0.90f)
    vx *= (1f - 3.6f * dt).coerceAtLeast(0.65f)
    angle *= (1f - 5f * dt).coerceAtLeast(0.6f)

    spawnTimer -= dt
    if (spawnTimer <= 0f) {
      val isDuck = Random.nextFloat() < 0.46f
      items.add(RiverItem(Random.nextFloat() * 0.78f + 0.11f, -0.06f, isDuck, if (isDuck) 0.048f else 0.062f))
      spawnTimer = (0.78f - (ducks * 0.01f)).coerceAtLeast(0.38f)
    }

    val iter = items.iterator()
    while (iter.hasNext()) {
      val it = iter.next()
      it.y += (0.36f + (ducks * 0.006f).coerceAtMost(0.28f)) * dt
      if (hypot(it.x - x, it.y - 0.76f) < it.r + 0.055f) {
        if (it.isDuck) {
          ducks++
          score += 50
        } else if (invuln <= 0f) {
          lives--
          invuln = 1.2f
          if (lives <= 0) return true
        }
        iter.remove()
        continue
      }
      if (it.y > 1.12f) iter.remove()
    }
    return false
  }
}

@Composable
fun CanoeRapidsGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(CanoeState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF062A3E)

  fun start(m: SuiteMode) {
    mode = m
    state = CanoeState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.CANOE_RAPIDS, null, false, true, state.score, modeTag = mode.shortLabel, detail = "${state.ducks} DUCKS")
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
      game = ArcadeGame.CANOE_RAPIDS,
      title = "CANOE RAIDERS",
      subtitle = "Left Oar + Right Oar · Dodge Boulders & Grab Ducks!",
      bgTop = bg,
      bgBottom = Color(0xFF0C4A6E),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP", "Stand side-by-side! Left kid rows LEFT, right kid rows RIGHT.", "ROW TOGETHER", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO CAPTAIN", "Use both thumbs to paddle through the foaming rapids.", "ROW SOLO", c1, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Kid 1 taps LEFT OAR to push the canoe to the right.",
          "Kid 2 taps RIGHT OAR to push the canoe to the left.",
          "Shout together to steer around gray boulders and scoop yellow rubber ducks!",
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
        leftColor = c1,
        centerTop = "DUCKS ${state.ducks}",
        centerBottom = "ROW IN SYNC!",
        rightLabel = "BOAT",
        rightValue = "♥".repeat(state.lives.coerceAtLeast(0)),
        rightColor = Color(0xFFFB7185),
        accentBorder = c2,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).border(2.dp, c1.copy(alpha = 0.6f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          with(CoopArtKit) {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0369A1), Color(0xFF0EA5E9), Color(0xFF0284C7), Color(0xFF075985))))
            // Lush grassy banks & pebble edges
            drawRect(Brush.horizontalGradient(listOf(Color(0xFF14532D), Color(0xFF22C55E))), Offset.Zero, Size(w * 0.08f, h))
            drawRect(Brush.horizontalGradient(listOf(Color(0xFF22C55E), Color(0xFF14532D))), Offset(w * 0.92f, 0f), Size(w * 0.08f, h))
            for (i in 0..8) {
              val ty = ((i * 0.14f + state.scroll * 0.8f) % 1.0f) * h
              drawCircle(Color(0xFF166534), 22f, Offset(w * 0.03f, ty))
              drawCircle(Color(0xFF166534), 22f, Offset(w * 0.97f, (ty + 60f) % h))
            }
            // Flowing whitewater foam streaks
            for (i in 0..14) {
              val ry = ((i * 0.09f + state.scroll) % 1.0f) * h
              val rx = w * (0.14f + (i % 5) * 0.17f)
              drawLine(Color.White.copy(alpha = 0.28f), Offset(rx, ry), Offset(rx, ry + 42f), 5f, androidx.compose.ui.graphics.StrokeCap.Round)
            }
            // Items
            state.items.forEach { it ->
              val center = Offset(it.x * w, it.y * h)
              if (it.isDuck) drawRubberDuck(center, it.r * w) else drawRiverBoulder(center, it.r * w)
            }
            // Canoe wake V-trail + illustrated canoe
            val bx = state.x * w
            val by = h * 0.76f
            drawLine(Color.White.copy(alpha = 0.45f), Offset(bx, by + 34f), Offset(bx - 52f, by + 110f), 8f, androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.45f), Offset(bx, by + 34f), Offset(bx + 52f, by + 110f), 8f, androidx.compose.ui.graphics.StrokeCap.Round)
            drawCanoeBoat(Offset(bx, by), scale = (w / 340f).coerceIn(0.85f, 1.35f), angleDeg = state.angle * 22f, flash = state.invuln > 0f)
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(84.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CoopThumbButton("◀ LEFT OAR\n(KID 1)", c1, Modifier.weight(1f)) { state.paddleLeft() }
        CoopThumbButton("RIGHT OAR ▶\n(KID 2)", c2, Modifier.weight(1f)) { state.paddleRight() }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("CANOE RAIDERS", c2, Color(0xFF0C4A6E), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.CANOE_RAPIDS,
        headline = "SPLASH DOWN!",
        summary = "Rescued ${state.ducks} rubber ducks together!",
        accent = c2,
        bgColor = Color(0xFF0C4A6E),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
internal fun CoopThumbButton(label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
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
      .clickable(
        onClick = {
          haptic.let {
            if (com.example.suite.SuiteParkPrefs.hapticsEnabled) {
              it.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
            }
          }
          com.example.suite.SuiteJuiceAudio.playTap()
          onClick()
        },
      ),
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
