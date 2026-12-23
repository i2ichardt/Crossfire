package com.example.suite.racing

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
import androidx.compose.material.icons.filled.SportsEsports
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private class DriftCar(var angle: Float, var radius: Float, var speed: Float, var laps: Int = 0, var lapProgress: Float = 0f, var steer: Float = 0f)
private data class SkidMark(val x: Float, val y: Float, val alpha: Float)

private class DriftGpState(val mode: SuiteMode) {
  val p1 = DriftCar(angle = 0f, radius = 0.34f, speed = 0.65f)
  val p2 = DriftCar(angle = 0f, radius = 0.40f, speed = 0.62f)
  var elapsed = 0f
  var bestScore = 0
  val skids = ArrayDeque<SkidMark>()
  val boostAngles = listOf(0.8f, 2.5f, 4.1f, 5.5f)
  var p1DriftScore = 0f
  var p2DriftScore = 0f

  fun carPos(c: DriftCar): Pair<Float, Float> {
    val x = 0.5f + cos(c.angle) * (c.radius * 0.92f)
    val y = 0.5f + sin(c.angle) * (c.radius * 1.05f)
    return x to y
  }

  private fun updateCar(c: DriftCar, dt: Float, isP1: Boolean, targetR: Float) {
    val steerInput = c.steer
    c.radius = (c.radius + steerInput * 0.28f * dt).coerceIn(0.24f, 0.46f)
    val offTrack = c.radius < 0.27f || c.radius > 0.43f
    val onBoost = boostAngles.any { b -> kotlin.math.abs(((c.angle - b) % (2f * PI.toFloat()) + 3f * PI.toFloat()) % (2f * PI.toFloat()) - PI.toFloat()) < 0.14f && kotlin.math.abs(c.radius - 0.35f) < 0.05f }
    val maxSpd = when {
      onBoost -> 1.95f
      offTrack -> 0.85f
      else -> 1.48f
    }
    val accel = if (onBoost) 3.2f else 1.25f
    c.speed += (maxSpd - c.speed).coerceIn(-2.0f, accel) * dt
    val dAngle = (c.speed / c.radius) * 0.52f * dt
    c.angle += dAngle
    c.lapProgress += dAngle
    if (c.lapProgress >= 2f * PI.toFloat()) {
      c.lapProgress -= 2f * PI.toFloat()
      c.laps++
    }
    if (kotlin.math.abs(steerInput) > 0.1f && !offTrack) {
      val (cx, cy) = carPos(c)
      skids.addLast(SkidMark(cx, cy, 0.55f))
      if (skids.size > 90) skids.removeFirst()
      if (isP1) p1DriftScore += 40f * dt else p2DriftScore += 40f * dt
    }
    if (targetR > 0f && !isP1) {
      val err = targetR - c.radius
      c.steer = (err * 5f).coerceIn(-1f, 1f)
    }
  }

  // Returns: 0 ongoing, 1 p1 finish, 2 p2 finish
  fun step(dt: Float): Int {
    elapsed += dt
    updateCar(p1, dt, isP1 = true, targetR = -1f)
    if (mode != SuiteMode.SOLO) {
      val target = if (mode == SuiteMode.CPU) 0.34f + 0.04f * sin(elapsed * 0.9f) else -1f
      updateCar(p2, dt, isP1 = false, targetR = target)
    }
    if (p1.laps >= 3) {
      bestScore = ((120f - elapsed).coerceAtLeast(10f) * 20 + p1DriftScore).toInt()
      return 1
    }
    if (mode != SuiteMode.SOLO && p2.laps >= 3) {
      bestScore = (p2DriftScore + p2.laps * 200).toInt()
      return 2
    }
    return 0
  }
}

@Composable
fun DriftGpGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.CPU) }
  var state by remember { mutableStateOf(DriftGpState(SuiteMode.CPU)) }
  var tick by remember { mutableIntStateOf(0) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFF43F5E)
  val bg = Color(0xFF0A141E)

  fun start(m: SuiteMode) {
    mode = m
    state = DriftGpState(m)
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val res = state.step(dt)
    tick++
    if (res != 0) {
      val p1Win = if (mode == SuiteMode.SOLO) null else res == 1
      winnerIsP1 = p1Win
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.DRIFT_GP,
        winnerIsP1 = p1Win,
        isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
        isSoloOrCoop = mode == SuiteMode.SOLO,
        p1Score = state.bestScore,
        p2Score = if (res == 2) state.bestScore else 0,
        modeTag = mode.shortLabel,
        detail = "${"%.1f".format(state.elapsed)}s",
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
      game = ArcadeGame.DRIFT_GP,
      title = "DRIFT GP",
      subtitle = "Top-Down Circuit · Boost Pads & Tire Skids",
      bgTop = bg,
      bgBottom = Color(0xFF142131),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "TIME TRIAL", "Complete 3 drift laps as fast as possible for a record score.", "RACE SOLO", c1, Icons.Filled.Person),
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Hug the inner apex and hit every yellow boost pad.", "RACE VS CPU", Color(0xFFFACC15), Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P DRIFT DUEL", "Head-to-head top-down lane steering showdown.", "RACE 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Hold IN to hug the tight inner line or OUT to swing wide into boost pads.",
          "Carving smoothly on the asphalt lays rubber skid marks and earns drift bonus points.",
          "Avoid the grass shoulders or your car loses speed! First to finish 3 laps wins.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (mode == SuiteMode.TWO_PLAYER) {
        Row(Modifier.fillMaxWidth().height(52.dp).graphicsLayer { rotationZ = 180f }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          HoldSteerButton("◀ IN", c2, Modifier.weight(1f)) { held -> state.p2.steer = if (held) -1f else 0f }
          HoldSteerButton("OUT ▶", c2, Modifier.weight(1f)) { held -> state.p2.steer = if (held) 1f else 0f }
        }
      }

      SuiteArenaHudBar(
        leftLabel = "P1 LAP",
        leftValue = "${(state.p1.laps + 1).coerceAtMost(3)}/3",
        leftColor = c1,
        centerTop = "${"%.1f".format(state.elapsed)}s",
        centerBottom = "DRIFT +${state.p1DriftScore.toInt()}",
        rightLabel = if (mode == SuiteMode.SOLO) "BOOST" else if (mode == SuiteMode.TWO_PLAYER) "P2 LAP" else "CPU LAP",
        rightValue = if (mode == SuiteMode.SOLO) "x4" else "${(state.p2.laps + 1).coerceAtMost(3)}/3",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF0F2918))
          .border(2.dp, c1.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          val center = Offset(w / 2f, h / 2f)
          drawRect(Brush.radialGradient(listOf(Color(0xFF15803D), Color(0xFF064E3B)), center, maxOf(w, h) * 0.8f))
          // Red & white outer curb border
          drawOval(Color(0xFFEF4444), Offset(w * (0.5f - 0.46f * 0.92f), h * (0.5f - 0.46f * 1.05f)), Size(w * 0.92f * 0.92f, h * 0.92f * 1.05f), style = Stroke(width = minOf(w, h) * 0.25f))
          // Asphalt oval
          drawOval(Color(0xFF334155), Offset(w * (0.5f - 0.44f * 0.92f), h * (0.5f - 0.44f * 1.05f)), Size(w * 0.88f * 0.92f, h * 0.88f * 1.05f), style = Stroke(width = minOf(w, h) * 0.22f))
          // Inner curb
          drawOval(Color(0xFFF8FAFC).copy(alpha = 0.7f), Offset(w * (0.5f - 0.24f * 0.92f), h * (0.5f - 0.24f * 1.05f)), Size(w * 0.48f * 0.92f, h * 0.48f * 1.05f), style = Stroke(width = 6f))
          // Racing line
          drawOval(Color.White.copy(alpha = 0.24f), Offset(w * (0.5f - 0.35f * 0.92f), h * (0.5f - 0.35f * 1.05f)), Size(w * 0.70f * 0.92f, h * 0.70f * 1.05f), style = Stroke(width = 3f))
          // Checkered Start/finish line
          val sx0 = center.x + w * 0.24f * 0.92f
          val sx1 = center.x + w * 0.46f * 0.92f
          for (i in 0 until 8) {
            val fx = sx0 + (sx1 - sx0) * (i / 8f)
            val fw = (sx1 - sx0) / 8f
            drawRect(if (i % 2 == 0) Color.White else Color(0xFF0F172A), Offset(fx, center.y - 7f), Size(fw, 7f))
            drawRect(if (i % 2 == 0) Color(0xFF0F172A) else Color.White, Offset(fx, center.y), Size(fw, 7f))
          }
          // Glowing boost stars
          with(com.example.suite.SuiteArtKit) {
            state.boostAngles.forEach { a ->
              val bx = w * (0.5f + cos(a) * 0.35f * 0.92f)
              val by = h * (0.5f + sin(a) * 0.35f * 1.05f)
              drawCircle(Color(0xFFFACC15).copy(alpha = 0.3f), 20f, Offset(bx, by))
              drawArcadeStar(Offset(bx, by), 14f, Color(0xFFFEF08A))
            }
          }
          // Skid marks
          state.skids.forEach { s ->
            drawCircle(Color.Black.copy(alpha = 0.45f), 4f, Offset(s.x * w, s.y * h))
          }
          // Detailed Top-Down Race Cars
          with(com.example.suite.SuiteArtKit) {
            fun drawCar(c: DriftCar, col: Color) {
              val (px, py) = state.carPos(c)
              val deg = Math.toDegrees(c.angle.toDouble()).toFloat() + 90f
              drawTopDownCar(Offset(px * w, py * h), 28f, 44f, col, deg)
            }
            if (mode != SuiteMode.SOLO) drawCar(state.p2, c2)
            drawCar(state.p1, c1)
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        HoldSteerButton("◀ INNER APEX", c1, Modifier.weight(1f)) { held -> state.p1.steer = if (held) -1f else 0f }
        HoldSteerButton("OUTER LINE ▶", c1, Modifier.weight(1f)) { held -> state.p1.steer = if (held) 1f else 0f }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("DRIFT GP", c1, Color(0xFF142131), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.DRIFT_GP,
        headline = if (mode == SuiteMode.SOLO) "FINISH!" else if (winnerIsP1 == true) "PLAYER 1 WINS!" else if (mode == SuiteMode.TWO_PLAYER) "PLAYER 2 WINS!" else "CPU WINS!",
        summary = "Time ${"%.1f".format(state.elapsed)}s · Drift +${state.p1DriftScore.toInt()}",
        accent = if (winnerIsP1 == false) c2 else c1,
        bgColor = Color(0xFF142131),
        primaryStatLabel = "RACE SCORE",
        primaryStatValue = "${state.bestScore}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun HoldSteerButton(label: String, color: Color, modifier: Modifier, onHoldChanged: (Boolean) -> Unit) {
  Box(
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(14.dp))
      .background(color.copy(alpha = 0.22f))
      .border(1.8.dp, color, RoundedCornerShape(14.dp))
      .pointerInput(Unit) {
        awaitEachGesture {
          awaitFirstDown(requireUnconsumed = false)
          onHoldChanged(true)
          waitForUpOrCancellation()
          onHoldChanged(false)
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
  }
}
