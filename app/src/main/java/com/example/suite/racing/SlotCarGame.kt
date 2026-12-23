package com.example.suite.racing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private class SlotCar(val laneOffset: Float) {
  var t = 0f // 0..1 around loop
  var speed = 0f
  var laps = 0
  var throttle = false
  var spinTimer = 0f

  fun maxSafeSpeed(tVal: Float): Float {
    val ang = tVal * 2f * PI.toFloat()
    val curvature = abs(sin(ang * 2f)) // sharp bends at 4 corners of stadium
    return 0.44f - curvature * 0.22f
  }

  fun step(dt: Float, isCpu: Boolean) {
    if (spinTimer > 0f) {
      spinTimer = (spinTimer - dt).coerceAtLeast(0f)
      speed *= (1f - 3.5f * dt).coerceAtLeast(0f)
      return
    }
    val safe = maxSafeSpeed(t)
    val gas = if (isCpu) speed < safe * 0.90f else throttle
    if (gas) speed += 0.46f * dt else speed -= 0.50f * dt
    speed = speed.coerceIn(0f, 0.56f)

    if (speed > safe * 1.12f) {
      spinTimer = 1.15f
      speed = 0f
      return
    }
    val prev = t
    t = (t + speed * dt) % 1f
    if (t < prev) laps++
  }
}

private fun trackPoint(t: Float, w: Float, h: Float, lanePx: Float): Offset {
  val a = t * 2f * PI.toFloat()
  val rx = w * 0.36f + lanePx
  val ry = h * 0.38f + lanePx * 0.8f
  val pinch = 1f + 0.14f * cos(a * 4f)
  return Offset(w * 0.5f + cos(a) * rx * pinch, h * 0.5f + sin(a) * ry)
}

@Composable
fun SlotCarGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var p1 by remember { mutableStateOf(SlotCar(-14f)) }
  var p2 by remember { mutableStateOf(SlotCar(14f)) }
  var tick by remember { mutableIntStateOf(0) }
  var elapsed by remember { mutableStateOf(0f) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF00E5FF)
  val c2 = Color(0xFFFB923C)
  val bg = Color(0xFF0B1020)
  val totalLaps = 5

  fun start(m: SuiteMode) {
    mode = m; p1 = SlotCar(-14f); p2 = SlotCar(14f); elapsed = 0f; winnerIsP1 = null; screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    elapsed += dt
    p1.step(dt, isCpu = false)
    p2.step(dt, isCpu = mode == SuiteMode.CPU)
    tick++
    if (p1.laps >= totalLaps || p2.laps >= totalLaps) {
      val p1Win = p1.laps >= totalLaps
      winnerIsP1 = p1Win; screen = MatchScreen.VICTORY
      val raceScore = (2000 - elapsed * 25f).toInt().coerceAtLeast(150)
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.SLOT_CAR,
        winnerIsP1 = p1Win,
        isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
        isSoloOrCoop = false,
        p1Score = if (p1Win) raceScore else raceScore / 2,
        p2Score = if (!p1Win) raceScore else raceScore / 2,
        modeTag = mode.shortLabel,
        detail = "${"%.1f".format(elapsed)}s",
      )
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
      game = ArcadeGame.SLOT_CAR,
      title = "SLOT CAR TURBO",
      subtitle = "Hold Gas on Straights · Ease Off in Turns!",
      bgTop = bg,
      bgBottom = Color(0xFF1A223D),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "5-lap neon circuit race against a pro pace car.", "RACE CPU", c1, Icons.Filled.Speed),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P SHARED CIRCUIT", "Two throttle pads on one phone — first to 5 laps wins!", "RACE 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "HOLD your throttle pad to accelerate hard down straightaways.",
          "RELEASE before tight red-glow corners or your car spins out for 1 second!",
          "Complete 5 clean laps before your rival to take the checkered flag.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (mode == SuiteMode.TWO_PLAYER) {
        ThrottleBar("P2 HOLD THROTTLE", p2.spinTimer > 0f, c2, Modifier.graphicsLayer { rotationZ = 180f }) { p2.throttle = it }
      }
      SuiteArenaHudBar(
        leftLabel = "P1 LAP",
        leftValue = "${minOf(p1.laps + 1, totalLaps)}/$totalLaps",
        leftColor = c1,
        centerTop = "${"%.1f".format(elapsed)}s",
        centerBottom = if (p1.spinTimer > 0f) "SPIN OUT!" else "HOLD GAS",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) "P2 LAP" else "CPU LAP",
        rightValue = "${minOf(p2.laps + 1, totalLaps)}/$totalLaps",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(Brush.radialGradient(listOf(Color(0xFF17213B), Color(0xFF070C17))))
          .border(2.dp, c1.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width; val h = size.height
          val trackPath =
            Path().apply {
              for (i in 0..90) {
                val pt = trackPoint(i / 90f, w, h, 0f)
                if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
              }
              close()
            }
          drawPath(trackPath, Color(0xFFEF4444).copy(alpha = 0.6f), style = Stroke(width = 86f))
          drawPath(trackPath, Color(0xFF1E293B), style = Stroke(width = 76f))
          drawPath(trackPath, Color(0xFFFACC15).copy(alpha = 0.5f), style = Stroke(width = 3f))
          // Danger hairpin highlights
          for (i in 0 until 90) {
            val t = i / 90f
            val pt = trackPoint(t, w, h, 0f)
            if (p1.maxSafeSpeed(t) < 0.28f) {
              drawCircle(Color(0xFFEF4444).copy(alpha = 0.26f), 14f, pt)
            }
          }
          // Start/Finish checkered bar
          val sL = trackPoint(0f, w, h, -36f)
          val sR = trackPoint(0f, w, h, 36f)
          drawLine(Color.White, sL, sR, strokeWidth = 9f, cap = StrokeCap.Round)
          // Glossy Slot Cars
          val p1Pt = trackPoint(p1.t, w, h, p1.laneOffset)
          val p1Next = trackPoint((p1.t + 0.01f) % 1f, w, h, p1.laneOffset)
          val p1Deg = Math.toDegrees(kotlin.math.atan2((p1Next.y - p1Pt.y).toDouble(), (p1Next.x - p1Pt.x).toDouble())).toFloat() + 90f
          val p2Pt = trackPoint(p2.t, w, h, p2.laneOffset)
          val p2Next = trackPoint((p2.t + 0.01f) % 1f, w, h, p2.laneOffset)
          val p2Deg = Math.toDegrees(kotlin.math.atan2((p2Next.y - p2Pt.y).toDouble(), (p2Next.x - p2Pt.x).toDouble())).toFloat() + 90f
          with(com.example.suite.SuiteArtKit) {
            drawTopDownCar(p1Pt, 24f, 36f, if (p1.spinTimer > 0f) Color(0xFFEF4444) else c1, p1Deg)
            drawTopDownCar(p2Pt, 24f, 36f, if (p2.spinTimer > 0f) Color(0xFFEF4444) else c2, p2Deg)
          }
        }
      }

      ThrottleBar("P1 HOLD THROTTLE", p1.spinTimer > 0f, c1) { p1.throttle = it }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SLOT CAR TURBO", c1, Color(0xFF1A223D), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.SLOT_CAR,
        headline = if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "5 Laps in ${"%.1f".format(elapsed)}s",
        accent = if (winnerIsP1 == true) c1 else c2,
        bgColor = Color(0xFF1A223D),
        primaryStatLabel = "RACE SCORE",
        primaryStatValue = "${(2000 - elapsed * 25f).toInt().coerceAtLeast(150)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun ThrottleBar(label: String, spinning: Boolean, color: Color, modifier: Modifier = Modifier, onHold: (Boolean) -> Unit) {
  Box(
    modifier
      .fillMaxWidth()
      .height(58.dp)
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .background(if (spinning) Color(0xFF7F1D1D) else color.copy(alpha = 0.25f))
      .border(2.dp, if (spinning) Color(0xFFEF4444) else color, RoundedCornerShape(16.dp))
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            val ev = awaitPointerEvent()
            onHold(ev.changes.any { it.pressed })
            ev.changes.forEach { it.consume() }
          }
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Text(if (spinning) "SPINNING OUT!" else label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
  }
}
