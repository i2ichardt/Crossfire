package com.example.suite.tilt

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun BubbleCarrierGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var dropX by remember { mutableFloatStateOf(0f) } // -1..1 relative to tray center
  var dropY by remember { mutableFloatStateOf(0f) }
  var velX by remember { mutableFloatStateOf(0f) }
  var velY by remember { mutableFloatStateOf(0f) }
  var elapsed by remember { mutableFloatStateOf(0f) }
  var cupsLeft by remember { mutableIntStateOf(3) }
  var spillTimer by remember { mutableFloatStateOf(0f) }
  var curtainOn by remember { mutableStateOf(false) }

  val tilt = rememberTiltReading(active = screen == MatchScreen.PLAYING)
  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFF472B6)
  val bg = Color(0xFF0C2744)

  fun start(m: SuiteMode) {
    mode = m
    dropX = 0f
    dropY = 0f
    velX = 0f
    velY = 0f
    elapsed = 0f
    cupsLeft = 3
    spillTimer = 0f
    curtainOn = m == SuiteMode.SOLO
    tilt.calibrateCenter()
    screen = MatchScreen.PLAYING
  }

  val edgeDist = hypot(dropX, dropY).coerceIn(0f, 1.3f)
  val danger = ((edgeDist - 0.35f) / 0.65f).coerceIn(0f, 1f)

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    elapsed += dt
    // Gentle escalating queue gusts push the drink tray sideways!
    val gustStrength = (0.28f + elapsed * 0.015f).coerceAtMost(0.92f)
    val gustX = sin(elapsed * 1.1f) * gustStrength
    val gustY = sin(elapsed * 1.5f + 1.3f) * gustStrength * 0.8f

    velX = (velX + (tilt.x * 2.15f + gustX) * dt) * 0.93f
    velY = (velY + (tilt.y * 2.15f + gustY) * dt) * 0.93f
    dropX += velX * dt
    dropY += velY * dt

    val d = hypot(dropX, dropY)
    if (d > 0.35f) {
      val lvl = ((d - 0.35f) / 0.65f).coerceIn(0f, 1f)
      ParkHaptics.proximityTick(context, lvl, minGapMs = 90L, maxGapMs = 460L)
    }

    if (d >= 0.98f) {
      spillTimer += dt
      if (spillTimer > 0.14f) {
        spillTimer = 0f
        cupsLeft--
        dropX = 0f
        dropY = 0f
        velX = 0f
        velY = 0f
        ParkHaptics.wallBump(context)
        SuiteJuiceAudio.playMiss()
        if (cupsLeft <= 0) {
          val score = (elapsed * 12).toInt()
          screen = MatchScreen.VICTORY
          SuiteStatsStore.recordMatch(ArcadeGame.BUBBLE_CARRIER, true, false, true, score, modeTag = mode.shortLabel, detail = "${elapsed.toInt()}s")
        }
      }
    } else {
      spillTimer = (spillTimer - dt).coerceAtLeast(0f)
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
      game = ArcadeGame.BUBBLE_CARRIER,
      title = "LEVEL TRAY",
      subtitle = "No-Look Balance Challenge · Feel the Spill Buzz",
      bgTop = bg,
      bgBottom = Color(0xFF075985),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(
            SuiteMode.SOLO,
            "EYES-UP HAPTIC RUN",
            "Look ahead in line! When the tray starts slipping, feel the fast edge-warning buzz.",
            "START BALANCING",
            c1,
            Icons.Filled.VisibilityOff,
          ),
          SuiteModeOption(
            SuiteMode.COOP,
            "SPOTTER + WAITER",
            "${SuiteParkPrefs.kid1Name} carries blind while ${SuiteParkPrefs.kid2Name} yells or buzzes tilt corrections!",
            "PLAY CO-OP",
            c2,
            Icons.Filled.Groups,
          ),
        ),
      rules =
        listOf(
          "Hold the phone flat like a snack tray and tap ZERO TILT to level it.",
          "Theme-park breeze gusts slowly slide the fizzy drinks toward the rim!",
          "Silence means you're DEAD CENTER — fast buzzing means TILT BACK before a drink spills!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val score = (elapsed * 12).toInt()
  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF041427))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SuiteArenaHudBar(
        leftLabel = "TIME",
        leftValue = "${elapsed.toInt()}s",
        leftColor = c1,
        centerTop = if (danger > 0.55f) "⚠ SPILL WARNING!" else "STEADY HANDS",
        centerBottom = "CUPS: ${"🥤".repeat(cupsLeft)}",
        rightLabel = "SCORE",
        rightValue = "$score",
        rightColor = Color(0xFFFACC15),
        accentBorder = if (danger > 0.55f) Color(0xFFEF4444) else c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      TiltUtilityStrip(
        tilt = tilt,
        curtainOn = curtainOn,
        onToggleCurtain = { curtainOn = !curtainOn },
        accent = c1,
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .border(2.5.dp, if (danger > 0.6f) Color(0xFFEF4444) else c1.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
          .pointerInput(tilt.available) {
            if (!tilt.available) {
              detectDragGestures(
                onDragEnd = { tilt.setManualOffset(0f, 0f) },
                onDragCancel = { tilt.setManualOffset(0f, 0f) },
              ) { _, drag ->
                tilt.setManualOffset(tilt.x + drag.x / 55f, tilt.y + drag.y / 55f)
              }
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val trayR = minOf(size.width, size.height) * 0.42f

          // Checkered diner mat background
          val sq = 56f
          var y = 0f
          var row = 0
          while (y < size.height) {
            var x = 0f
            var col = 0
            while (x < size.width) {
              drawRect(
                if ((row + col) % 2 == 0) Color(0xFF0E3A60) else Color(0xFF0A2E4D),
                Offset(x, y),
                Size(sq + 1f, sq + 1f),
              )
              x += sq
              col++
            }
            y += sq
            row++
          }

          // Glossy circular carnival serving tray
          drawCircle(Color.Black.copy(alpha = 0.4f), trayR * 1.04f, Offset(cx + 6f, cy + 10f))
          drawCircle(
            Brush.radialGradient(listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF0F172A)), Offset(cx, cy), trayR * 1.1f),
            trayR,
            Offset(cx, cy),
          )
          // Danger edge ring
          drawCircle(
            if (danger > 0.5f) Color(0xFFEF4444).copy(alpha = 0.4f + 0.5f * danger) else Color(0xFF7DD3FC).copy(alpha = 0.55f),
            trayR,
            Offset(cx, cy),
            style = Stroke(12f),
          )
          // Calm green bullseye safe zone
          drawCircle(Color(0xFF4ADE80).copy(alpha = 0.20f), trayR * 0.35f, Offset(cx, cy))
          drawCircle(Color(0xFF4ADE80).copy(alpha = 0.6f), trayR * 0.35f, Offset(cx, cy), style = Stroke(3.5f))

          // Cluster of 3 fizzy park soda cups gliding together!
          val cupCenter = Offset(cx + dropX * trayR * 0.85f, cy + dropY * trayR * 0.85f)
          val cupOffsets = listOf(Offset(-26f, 20f) to Color(0xFFEC4899), Offset(26f, 20f) to Color(0xFFFACC15), Offset(0f, -26f) to Color(0xFF38BDF8))
          cupOffsets.take(cupsLeft.coerceAtLeast(1)).forEach { (off, sodaCol) ->
            val p = cupCenter + off
            drawCircle(Color.Black.copy(alpha = 0.34f), 28f, p + Offset(4f, 6f))
            drawCircle(Color.White, 28f, p)
            drawCircle(sodaCol, 22f, p)
            drawCircle(Color.White.copy(alpha = 0.6f), 6f, p - Offset(6f, 7f))
            // Cute striped straw top
            drawCircle(Color(0xFFEF4444), 6.5f, p + Offset(5f, 3f))
            drawCircle(Color.White, 3f, p + Offset(5f, 3f))
          }
        }

        if (curtainOn) {
          NoPeekCurtainCover(
            headline = if (danger > 0.5f) "SPILLING!! LEVEL UP!" else "DEAD LEVEL!",
            hint = "Keep it quiet & calm! ${elapsed.toInt()}s balanced · $cupsLeft cups left",
            accent = if (danger > 0.5f) Color(0xFFEF4444) else c1,
            pulseLevel = danger,
            onPeek = { curtainOn = false },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }

      if (mode == SuiteMode.COOP) {
        SpotterHapticPad(accent = c1)
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("LEVEL TRAY", c1, Color(0xFF0C2744), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BUBBLE_CARRIER,
        headline = "SPLASH! GAME OVER",
        summary = "Balanced fizzy drinks for ${elapsed.toInt()} seconds!",
        accent = Color(0xFFFACC15),
        bgColor = Color(0xFF0C2744),
        primaryStatLabel = "SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
