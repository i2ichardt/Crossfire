package com.example.suite.tilt

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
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
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SafeCrackerGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var dialAngle by remember { mutableFloatStateOf(0f) } // 0..360
  var lastNotch by remember { mutableIntStateOf(0) }
  var targets by remember { mutableStateOf(listOf(80f, 220f, 310f)) }
  var tumblerIdx by remember { mutableIntStateOf(0) }
  var holdProgress by remember { mutableFloatStateOf(0f) }
  var vaultsCracked by remember { mutableIntStateOf(0) }
  var score by remember { mutableIntStateOf(0) }
  var timeLeft by remember { mutableFloatStateOf(75f) }
  var curtainOn by remember { mutableStateOf(false) }

  val tilt = rememberTiltReading(active = screen == MatchScreen.PLAYING)
  val c1 = Color(0xFFFACC15)
  val c2 = Color(0xFF38BDF8)
  val bg = Color(0xFF1E1B2E)

  fun rollTargets() {
    targets = List(3) { ((Random.nextInt(12) * 30) + 15).toFloat() }.shuffled()
    tumblerIdx = 0
    holdProgress = 0f
  }

  fun start(m: SuiteMode) {
    mode = m
    dialAngle = 0f
    lastNotch = 0
    vaultsCracked = 0
    score = 0
    timeLeft = 75f
    curtainOn = m == SuiteMode.SOLO
    tilt.calibrateCenter()
    rollTargets()
    screen = MatchScreen.PLAYING
  }

  fun circularDist(a: Float, b: Float): Float {
    val d = abs(a - b) % 360f
    return minOf(d, 360f - d)
  }

  val targetAngle = targets[tumblerIdx.coerceIn(0, 2)]
  val angleErr = circularDist(dialAngle, targetAngle)
  val closeness = (1f - angleErr / 140f).coerceIn(0f, 1f)
  val inSweetSpot = angleErr <= 16f

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timeLeft -= dt
    if (timeLeft <= 0f) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.SAFE_CRACKER, true, false, true, score, modeTag = mode.shortLabel, detail = "$vaultsCracked VAULTS")
      return@SuiteFrameLoop
    }

    // Smooth tilt spins the heavy brass safe dial
    val deadTilt = if (abs(tilt.x) < 0.08f) 0f else tilt.x
    dialAngle = (dialAngle + deadTilt * 145f * dt + 360f) % 360f

    // Detent clicks every 15 degrees
    val notch = (dialAngle / 15f).toInt()
    if (notch != lastNotch) {
      lastNotch = notch
      ParkHaptics.dialDetent(context, nearTarget = inSweetSpot)
      if (inSweetSpot) SuiteJuiceAudio.playCombo() else if (closeness > 0.72f) SuiteJuiceAudio.playTick()
    }

    if (inSweetSpot) {
      // Steady sweet-spot hum!
      ParkHaptics.proximityTick(context, 0.92f, minGapMs = 110L, maxGapMs = 160L)
      holdProgress = (holdProgress + dt / 1.1f).coerceAtMost(1f)
      if (holdProgress >= 1f) {
        holdProgress = 0f
        score += 180
        if (tumblerIdx >= 2) {
          vaultsCracked++
          score += 300 + timeLeft.toInt() * 2
          ParkHaptics.successChime(context)
          rollTargets()
        } else {
          tumblerIdx++
          ParkHaptics.cueUp(context)
          SuiteJuiceAudio.playScore()
        }
      }
    } else {
      holdProgress = (holdProgress - dt * 0.65f).coerceAtLeast(0f)
      if (closeness > 0.45f) {
        ParkHaptics.proximityTick(context, closeness * 0.75f, minGapMs = 180L, maxGapMs = 480L)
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
      game = ArcadeGame.SAFE_CRACKER,
      title = "HAPTIC SAFE",
      subtitle = "Eyes-Closed Vault Dial · Crack Locks by Touch Alone",
      bgTop = bg,
      bgBottom = Color(0xFF0F172A),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(
            SuiteMode.SOLO,
            "EYES-CLOSED HAPTIC",
            "Close your eyes! Tilt slowly to feel the heavy click & fast sweet-spot buzz.",
            "CRACK BLIND",
            c1,
            Icons.Filled.VisibilityOff,
          ),
          SuiteModeOption(
            SuiteMode.COOP,
            "SPOTTER + CRACKER",
            "One kid closes their eyes & tilts while the Spotter coaches Warmer/Colder!",
            "PLAY CO-OP",
            c2,
            Icons.Filled.Groups,
          ),
        ),
      rules =
        listOf(
          "Tilt the phone left or right to spin the golden bank vault dial.",
          "Every notch clicks — when the vibration turns FAST & HEAVY, HOLD STILL for 1 second!",
          "Unlock all 3 glowing brass tumblers to pop open the prize vault!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF090D1F))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SuiteArenaHudBar(
        leftLabel = "VAULTS",
        leftValue = "$vaultsCracked",
        leftColor = c1,
        centerTop = "TUMBLER ${tumblerIdx + 1}/3",
        centerBottom = if (inSweetSpot) "★ HOLD STEADY!" else "${(closeness * 100).toInt()}% HOT",
        rightLabel = "TIME",
        rightValue = "${timeLeft.toInt()}s",
        rightColor = if (timeLeft < 15f) Color(0xFFEF4444) else c2,
        accentBorder = if (inSweetSpot) Color(0xFF4ADE80) else c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      TiltUtilityStrip(
        tilt = tilt,
        curtainOn = curtainOn,
        onToggleCurtain = { curtainOn = !curtainOn },
        accent = c1,
      )

      // 3 Brass tumbler lock indicators
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        repeat(3) { i ->
          val unlocked = i < tumblerIdx
          val active = i == tumblerIdx
          Box(
            Modifier
              .padding(horizontal = 8.dp)
              .size(34.dp)
              .clip(CircleShape)
              .background(if (unlocked) Color(0xFF4ADE80) else if (active) c1.copy(alpha = 0.25f) else Color(0xFF334155))
              .border(2.5.dp, if (unlocked) Color.White else if (active) c1 else Color(0xFF64748B), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(if (unlocked) "✓" else "${i + 1}", color = if (unlocked) Color(0xFF052E16) else Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
          }
        }
      }

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .border(2.dp, (if (inSweetSpot) Color(0xFF4ADE80) else c1).copy(alpha = 0.7f), RoundedCornerShape(24.dp))
          .pointerInput(tilt.available) {
            if (!tilt.available) {
              detectDragGestures(
                onDragEnd = { tilt.setManualOffset(0f, 0f) },
                onDragCancel = { tilt.setManualOffset(0f, 0f) },
              ) { _, drag ->
                tilt.setManualOffset(drag.x / 18f, 0f)
              }
            }
          },
        contentAlignment = Alignment.Center,
      ) {
        Canvas(Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val outerR = minOf(size.width, size.height) * 0.40f

          // Vault steel brushed door
          drawCircle(
            Brush.radialGradient(listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A)), Offset(cx, cy), outerR * 1.45f),
            outerR * 1.25f,
            Offset(cx, cy),
          )
          // Progress hold ring around dial
          drawArc(
            color = if (inSweetSpot) Color(0xFF4ADE80) else c1,
            startAngle = -90f,
            sweepAngle = 360f * holdProgress,
            useCenter = false,
            topLeft = Offset(cx - outerR * 1.12f, cy - outerR * 1.12f),
            size = Size(outerR * 2.24f, outerR * 2.24f),
            style = Stroke(14f, cap = StrokeCap.Round),
          )
          // Warm/cold glow ring
          drawCircle(
            (if (inSweetSpot) Color(0xFF4ADE80) else c1).copy(alpha = 0.12f + 0.35f * closeness),
            outerR * 1.06f,
            Offset(cx, cy),
          )

          // Spotter target wedge hint (visible when board is NOT hidden!)
          drawArc(
            color = Color(0xFF4ADE80).copy(alpha = 0.48f),
            startAngle = targetAngle - 90f - 16f,
            sweepAngle = 32f,
            useCenter = true,
            topLeft = Offset(cx - outerR, cy - outerR),
            size = Size(outerR * 2f, outerR * 2f),
          )

          // Brass rotating safe dial
          rotate(dialAngle, Offset(cx, cy)) {
            drawCircle(
              Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF92400E)), Offset(cx - outerR * 0.25f, cy - outerR * 0.25f), outerR * 1.4f),
              outerR * 0.86f,
              Offset(cx, cy),
            )
            drawCircle(Color(0xFF451A03), outerR * 0.86f, Offset(cx, cy), style = Stroke(8f))
            // 24 tick marks around dial rim
            for (i in 0 until 24) {
              val ang = i * 15.0 * PI / 180.0
              val inner = if (i % 3 == 0) outerR * 0.64f else outerR * 0.74f
              drawLine(
                Color(0xFF451A03),
                Offset(cx + (cos(ang) * inner).toFloat(), cy + (sin(ang) * inner).toFloat()),
                Offset(cx + (cos(ang) * outerR * 0.84f).toFloat(), cy + (sin(ang) * outerR * 0.84f).toFloat()),
                if (i % 3 == 0) 6f else 3f,
                StrokeCap.Round,
              )
            }
            // Glossy inner hub knob
            drawCircle(Brush.radialGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF1E293B)), Offset(cx - 16f, cy - 16f), outerR * 0.55f), outerR * 0.42f, Offset(cx, cy))
            // Pointer needle notch on top
            drawLine(Color(0xFFEF4444), Offset(cx, cy - outerR * 0.36f), Offset(cx, cy - outerR * 0.88f), 10f, StrokeCap.Round)
          }

          // Top fixed marker arrow
          drawCircle(Color.White, 11f, Offset(cx, cy - outerR * 1.02f))
        }

        if (curtainOn) {
          NoPeekCurtainCover(
            headline = if (inSweetSpot) "HOLD STILL!!" else "FEEL THE CLICK",
            hint = if (inSweetSpot) "Locking tumbler ${tumblerIdx + 1}/3 (${(holdProgress * 100).toInt()}%)..." else "Tilt slowly until the fast buzz hits!",
            accent = if (inSweetSpot) Color(0xFF4ADE80) else c1,
            pulseLevel = if (inSweetSpot) 1f else closeness,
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
      SuitePauseOverlay("HAPTIC SAFE", c1, Color(0xFF1E1B2E), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.SAFE_CRACKER,
        headline = if (vaultsCracked > 0) "VAULT POPPED!" else "TIME'S UP!",
        summary = "Cracked $vaultsCracked full vault(s)!",
        accent = c1,
        bgColor = Color(0xFF1E1B2E),
        primaryStatLabel = "SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
