package com.example.suite.tilt

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun MetalDetectorGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var wandX by remember { mutableFloatStateOf(0.5f) }
  var wandY by remember { mutableFloatStateOf(0.5f) }
  var targetX by remember { mutableFloatStateOf(0.7f) }
  var targetY by remember { mutableFloatStateOf(0.3f) }
  var found by remember { mutableIntStateOf(0) }
  var digsLeft by remember { mutableIntStateOf(3) }
  var score by remember { mutableIntStateOf(0) }
  var timeLeft by remember { mutableFloatStateOf(75f) }
  var curtainOn by remember { mutableStateOf(false) }
  var flashMsg by remember { mutableStateOf("SWEEP THE SAND!") }
  var flashTimer by remember { mutableFloatStateOf(0f) }

  val tilt = rememberTiltReading(active = screen == MatchScreen.PLAYING)
  val c1 = Color(0xFFF59E0B)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF451A03)

  fun hideNewTreasure() {
    targetX = 0.14f + Random.nextFloat() * 0.72f
    targetY = 0.14f + Random.nextFloat() * 0.72f
    digsLeft = 3
  }

  fun start(m: SuiteMode) {
    mode = m
    wandX = 0.5f
    wandY = 0.5f
    found = 0
    score = 0
    timeLeft = 75f
    flashMsg = "SWEEP & FEEL THE BUZZ!"
    flashTimer = 0f
    curtainOn = m == SuiteMode.SOLO
    tilt.calibrateCenter()
    hideNewTreasure()
    screen = MatchScreen.PLAYING
  }

  val dist = hypot(wandX - targetX, wandY - targetY)
  val closeness = (1f - dist / 0.85f).coerceIn(0f, 1f)

  fun digHere() {
    if (screen != MatchScreen.PLAYING) return
    if (dist <= 0.125f) {
      found++
      score += 220 + (digsLeft * 60)
      flashMsg = "★ GOLD FOUND! +${220 + digsLeft * 60}"
      flashTimer = 1.4f
      ParkHaptics.successChime(context)
      hideNewTreasure()
    } else {
      digsLeft--
      flashMsg = if (dist < 0.25f) "SO CLOSE! DIG NEARBY!" else "JUST SAND! KEEP SWEEPING"
      flashTimer = 1.1f
      ParkHaptics.wallBump(context)
      SuiteJuiceAudio.playMiss()
      if (digsLeft <= 0) {
        hideNewTreasure()
      }
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timeLeft -= dt
    flashTimer = (flashTimer - dt).coerceAtLeast(0f)
    if (timeLeft <= 0f) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.METAL_DETECTOR, true, false, true, score, modeTag = mode.shortLabel, detail = "$found TREASURES")
      return@SuiteFrameLoop
    }
    wandX = (wandX + tilt.x * 0.82f * dt).coerceIn(0.06f, 0.94f)
    wandY = (wandY + tilt.y * 0.82f * dt).coerceIn(0.06f, 0.94f)
    // Geiger-counter haptic sonar ramps dramatically as wand nears buried gold!
    if (closeness > 0.18f) {
      ParkHaptics.proximityTick(context, closeness, minGapMs = 75L, maxGapMs = 560L)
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
      game = ArcadeGame.METAL_DETECTOR,
      title = "TREASURE BUZZ",
      subtitle = "No-Peek Metal Detector · Hot/Cold Sonar Hunt",
      bgTop = bg,
      bgBottom = Color(0xFF78350F),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(
            SuiteMode.COOP,
            "SPOTTER + HUNTER",
            "${SuiteParkPrefs.kid1Name} sweeps blind using vibrations while ${SuiteParkPrefs.kid2Name} watches the heat map!",
            "PLAY CO-OP",
            c1,
            Icons.Filled.Groups,
          ),
          SuiteModeOption(
            SuiteMode.SOLO,
            "EYES-CLOSED SONAR",
            "Pure Geiger-counter treasure hunting! Screen stays dimmed until you hit DIG.",
            "HUNT BLIND",
            c2,
            Icons.Filled.VisibilityOff,
          ),
        ),
      rules =
        listOf(
          "Tilt the phone like a metal detector wand to sweep the park beach.",
          "Faster, stronger buzz pulses mean you are RIGHT OVER a buried golden crown!",
          "Tap the big DIG HERE button when the buzzing goes crazy — 3 digs per treasure!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF2B1002))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "GOLD",
        leftValue = "$found",
        leftColor = Color(0xFFFACC15),
        centerTop = if (flashTimer > 0f) flashMsg else "${(closeness * 100).toInt()}% SIGNAL",
        centerBottom = "DIGS: ${"⛏".repeat(digsLeft)}",
        rightLabel = "TIME",
        rightValue = "${timeLeft.toInt()}s",
        rightColor = if (timeLeft < 15f) Color(0xFFEF4444) else c2,
        accentBorder = c1,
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
          .clip(RoundedCornerShape(22.dp))
          .border(2.dp, c1.copy(alpha = 0.75f), RoundedCornerShape(22.dp))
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
          val w = size.width; val h = size.height
          // Warm sunlit beach sand gradient with subtle wave lines
          drawRect(Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFD97706))), Offset.Zero, size)
          for (i in 0 until 7) {
            val ry = (i + 0.5f) * h / 7f
            drawLine(Color(0xFFB45309).copy(alpha = 0.16f), Offset(0f, ry), Offset(w, ry + 18f), 8f)
          }

          // Faint heat-map glow visible ONLY to Spotter when board is uncovered!
          val tc = Offset(targetX * w, targetY * h)
          drawCircle(
            Brush.radialGradient(
              listOf(Color(0xFFEF4444).copy(alpha = 0.42f), Color(0xFFFACC15).copy(alpha = 0.22f), Color.Transparent),
              tc,
              minOf(w, h) * 0.28f,
            ),
            minOf(w, h) * 0.28f,
            tc,
          )
          // Tiny golden X for Spotter
          drawLine(Color(0xFF92400E).copy(alpha = 0.65f), tc - Offset(12f, 12f), tc + Offset(12f, 12f), 5f)
          drawLine(Color(0xFF92400E).copy(alpha = 0.65f), tc + Offset(12f, -12f), tc - Offset(12f, -12f), 5f)

          // Metal detector coil wand
          val wc = Offset(wandX * w, wandY * h)
          val ringCol = if (closeness > 0.78f) Color(0xFF4ADE80) else if (closeness > 0.5f) Color(0xFFFACC15) else Color(0xFF38BDF8)
          drawCircle(ringCol.copy(alpha = 0.22f + 0.35f * closeness), 68f + 30f * closeness, wc)
          drawCircle(Color(0xFF0F172A), 42f, wc, style = Stroke(10f))
          drawCircle(ringCol, 42f, wc, style = Stroke(4f))
          drawCircle(Color.White, 9f, wc)
        }

        if (curtainOn) {
          NoPeekCurtainCover(
            headline = if (closeness > 0.80f) "BINGO!! DIG NOW!" else "${(closeness * 100).toInt()}% HOT",
            hint = "Sweep slowly until the phone buzzes like crazy!",
            accent = if (closeness > 0.78f) Color(0xFF4ADE80) else c1,
            pulseLevel = closeness,
            onPeek = { curtainOn = false },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }

      // Giant thumb DIG button
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
              Brush.horizontalGradient(
                if (closeness > 0.78f) listOf(Color(0xFF22C55E), Color(0xFF4ADE80)) else listOf(Color(0xFFD97706), Color(0xFFFACC15)),
              ),
            )
            .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .clickable { digHere() }
            .testTag("metal_detector_dig_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (closeness > 0.78f) "⛏ DIG RIGHT HERE! ($digsLeft LEFT)" else "⛏ DIG HERE ($digsLeft LEFT)",
          color = Color(0xFF0F172A),
          fontWeight = FontWeight.Black,
          fontSize = 16.sp,
        )
      }

      if (mode == SuiteMode.COOP) {
        SpotterHapticPad(accent = c1)
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("TREASURE BUZZ", c1, Color(0xFF451A03), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.METAL_DETECTOR,
        headline = if (found > 0) "TREASURE HAUL!" else "TIME'S UP!",
        summary = "Unearthed $found buried golden treasure(s)!",
        accent = Color(0xFFFACC15),
        bgColor = Color(0xFF451A03),
        primaryStatLabel = "SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
