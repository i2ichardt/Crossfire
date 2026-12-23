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
import androidx.compose.material.icons.filled.Explore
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.suite.SuiteParkPrefs
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore
import kotlin.math.hypot

private data class MazeWall(val l: Float, val t: Float, val r: Float, val b: Float)
private data class MazeLevel(val start: Offset, val goal: Offset, val walls: List<MazeWall>, val traps: List<Pair<Offset, Float>>)

private val MAZE_LEVELS =
  listOf(
    MazeLevel(
      start = Offset(0.14f, 0.86f),
      goal = Offset(0.84f, 0.14f),
      walls = listOf(
        MazeWall(0.00f, 0.64f, 0.62f, 0.70f),
        MazeWall(0.38f, 0.32f, 1.00f, 0.38f),
      ),
      traps = listOf(Offset(0.82f, 0.68f) to 0.055f, Offset(0.18f, 0.34f) to 0.055f),
    ),
    MazeLevel(
      start = Offset(0.14f, 0.88f),
      goal = Offset(0.14f, 0.12f),
      walls = listOf(
        MazeWall(0.00f, 0.72f, 0.72f, 0.77f),
        MazeWall(0.28f, 0.50f, 1.00f, 0.55f),
        MazeWall(0.00f, 0.27f, 0.72f, 0.32f),
      ),
      traps = listOf(Offset(0.86f, 0.63f) to 0.05f, Offset(0.14f, 0.41f) to 0.05f, Offset(0.54f, 0.15f) to 0.055f),
    ),
    MazeLevel(
      start = Offset(0.50f, 0.90f),
      goal = Offset(0.50f, 0.12f),
      walls = listOf(
        MazeWall(0.18f, 0.72f, 0.82f, 0.77f),
        MazeWall(0.00f, 0.50f, 0.42f, 0.55f),
        MazeWall(0.58f, 0.50f, 1.00f, 0.55f),
        MazeWall(0.22f, 0.28f, 0.78f, 0.33f),
      ),
      traps = listOf(Offset(0.50f, 0.52f) to 0.055f, Offset(0.16f, 0.22f) to 0.05f, Offset(0.84f, 0.22f) to 0.05f),
    ),
  )

@Composable
fun BlindMazeGuideGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var levelIdx by remember { mutableIntStateOf(0) }
  var ballX by remember { mutableFloatStateOf(0.14f) }
  var ballY by remember { mutableFloatStateOf(0.86f) }
  var velX by remember { mutableFloatStateOf(0f) }
  var velY by remember { mutableFloatStateOf(0f) }
  var score by remember { mutableIntStateOf(0) }
  var wallBumps by remember { mutableIntStateOf(0) }
  var elapsed by remember { mutableFloatStateOf(0f) }
  var timeLeft by remember { mutableFloatStateOf(90f) }
  var bumpCooldown by remember { mutableFloatStateOf(0f) }
  var curtainOn by remember { mutableStateOf(false) }

  val tilt = rememberTiltReading(active = screen == MatchScreen.PLAYING)
  val c1 = Color(0xFF4ADE80)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF062C1E)
  val level = MAZE_LEVELS[levelIdx % MAZE_LEVELS.size]
  val ballR = 0.042f

  fun loadLevel(idx: Int) {
    val lv = MAZE_LEVELS[idx % MAZE_LEVELS.size]
    ballX = lv.start.x
    ballY = lv.start.y
    velX = 0f
    velY = 0f
  }

  fun start(m: SuiteMode) {
    mode = m
    levelIdx = 0
    score = 0
    wallBumps = 0
    elapsed = 0f
    timeLeft = 90f
    curtainOn = m == SuiteMode.SOLO
    tilt.calibrateCenter()
    loadLevel(0)
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    elapsed += dt
    timeLeft -= dt
    bumpCooldown = (bumpCooldown - dt).coerceAtLeast(0f)
    if (timeLeft <= 0f) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.BLIND_MAZE_GUIDE, true, false, true, score, modeTag = mode.shortLabel, detail = "LVL ${levelIdx + 1}")
      return@SuiteFrameLoop
    }

    // Real accelerometer steering
    velX = (velX + tilt.x * 1.45f * dt) * 0.94f
    velY = (velY + tilt.y * 1.45f * dt) * 0.94f
    var nx = ballX + velX * dt
    var ny = ballY + velY * dt
    var hitWall = false

    // Outer frame bounce
    if (nx < ballR) { nx = ballR; velX = -velX * 0.35f; hitWall = true }
    if (nx > 1f - ballR) { nx = 1f - ballR; velX = -velX * 0.35f; hitWall = true }
    if (ny < ballR) { ny = ballR; velY = -velY * 0.35f; hitWall = true }
    if (ny > 1f - ballR) { ny = 1f - ballR; velY = -velY * 0.35f; hitWall = true }

    // Maze walls collision
    for (wall in level.walls) {
      val rect = Rect(wall.l, wall.t, wall.r, wall.b)
      val cx = nx.coerceIn(rect.left, rect.right)
      val cy = ny.coerceIn(rect.top, rect.bottom)
      val dx = nx - cx
      val dy = ny - cy
      val dist = hypot(dx, dy)
      if (dist < ballR && dist > 0.0001f) {
        val push = ballR - dist
        nx += (dx / dist) * push
        ny += (dy / dist) * push
        if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) velX = -velX * 0.35f else velY = -velY * 0.35f
        hitWall = true
      }
    }

    if (hitWall && bumpCooldown <= 0f) {
      wallBumps++
      bumpCooldown = 0.28f
      ParkHaptics.wallBump(context)
      SuiteJuiceAudio.playMiss()
    }

    ballX = nx
    ballY = ny

    // Mud trap reset
    for ((tc, tr) in level.traps) {
      if (hypot(ballX - tc.x, ballY - tc.y) < tr + ballR * 0.4f) {
        ParkHaptics.wallBump(context)
        SuiteJuiceAudio.playMiss()
        loadLevel(levelIdx)
        return@SuiteFrameLoop
      }
    }

    // Hot/cold proximity Geiger vibration toward goal
    val distGoal = hypot(ballX - level.goal.x, ballY - level.goal.y)
    val closeness = (1f - distGoal / 1.15f).coerceIn(0f, 1f)
    if (closeness > 0.25f) {
      ParkHaptics.proximityTick(context, closeness)
    }

    // Reached golden ticket goal!
    if (distGoal < 0.075f) {
      ParkHaptics.successChime(context)
      score += 250 + (timeLeft.toInt() * 3)
      if (levelIdx + 1 >= MAZE_LEVELS.size) {
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(ArcadeGame.BLIND_MAZE_GUIDE, true, false, true, score, modeTag = mode.shortLabel, detail = "$wallBumps BUMPS")
      } else {
        levelIdx++
        loadLevel(levelIdx)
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
      game = ArcadeGame.BLIND_MAZE_GUIDE,
      title = "BLIND MAZE GUIDE",
      subtitle = "No-Peek Tilt Co-op · Voice & Haptic Pulse Steering",
      bgTop = bg,
      bgBottom = Color(0xFF044E36),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(
            SuiteMode.COOP,
            "SPOTTER + DRIVER CO-OP",
            "${SuiteParkPrefs.kid1Name} tilts WITHOUT peeking! ${SuiteParkPrefs.kid2Name} sees the maze and shouts or taps buzz cues.",
            "PLAY CO-OP",
            c1,
            Icons.Filled.Groups,
          ),
          SuiteModeOption(
            SuiteMode.SOLO,
            "BLIND HAPTIC SOLO",
            "Screen stays hidden! Feel wall thuds & faster proximity pulses to find the goal.",
            "PLAY BLIND",
            c2,
            Icons.Filled.VisibilityOff,
          ),
        ),
      rules =
        listOf(
          "Driver holds the phone flat facing the Spotter (or hits HIDE BOARD) and tilts to roll the marble.",
          "Spotter shouts directions OR taps the bottom BUZZ buttons to send vibration Morse signals!",
          "Hit a brick wall or mud hole and the phone buzzes TWICE — faster ticks mean you're getting warmer!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val distGoal = hypot(ballX - level.goal.x, ballY - level.goal.y)
  val closeness = (1f - distGoal / 1.15f).coerceIn(0f, 1f)

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF022015))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "SCORE",
        leftValue = "$score",
        leftColor = c2,
        centerTop = "MAZE ${levelIdx + 1}/${MAZE_LEVELS.size}",
        centerBottom = if (!tilt.available) "TOUCH FALLBACK" else "${(closeness * 100).toInt()}% WARM",
        rightLabel = "TIME",
        rightValue = "${timeLeft.toInt()}s",
        rightColor = if (timeLeft < 15f) Color(0xFFEF4444) else c1,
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
          .border(2.dp, c1.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
          .pointerInput(tilt.available) {
            if (!tilt.available) {
              detectDragGestures(
                onDragEnd = { tilt.setManualOffset(0f, 0f) },
                onDragCancel = { tilt.setManualOffset(0f, 0f) },
              ) { _, drag ->
                tilt.setManualOffset(tilt.x + drag.x / 60f, tilt.y + drag.y / 60f)
              }
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          val w = size.width; val h = size.height
          // Lush park hedge grass lawn stripes
          for (i in 0 until 10) {
            drawRect(
              if (i % 2 == 0) Color(0xFF15803D) else Color(0xFF16A34A),
              Offset(0f, i * h / 10f),
              Size(w, h / 10f + 1f),
            )
          }
          // Subtle compass ring around golden goal
          val gc = Offset(level.goal.x * w, level.goal.y * h)
          drawCircle(c2.copy(alpha = 0.22f + 0.20f * ((elapsed * 2f) % 1f)), minOf(w, h) * 0.12f, gc)
          drawCircle(c2.copy(alpha = 0.55f), minOf(w, h) * 0.072f, gc, style = Stroke(4f))
          // Golden park ticket star goal
          drawRoundRect(
            Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B))),
            gc - Offset(24f, 16f),
            Size(48f, 32f),
            CornerRadius(8f),
          )
          drawCircle(Color(0xFF92400E), 5f, gc)

          // Mud traps with ripple rims
          for ((tc, tr) in level.traps) {
            val c = Offset(tc.x * w, tc.y * h)
            val r = tr * minOf(w, h)
            drawCircle(Color(0xFF451A03), r * 1.12f, c)
            drawCircle(Brush.radialGradient(listOf(Color(0xFF78350F), Color(0xFF451A03)), c, r), r, c)
            drawOval(Color(0xFFD97706).copy(alpha = 0.35f), c - Offset(r * 0.45f, r * 0.4f), Size(r * 0.5f, r * 0.22f))
          }

          // Beveled wooden hedge walls
          for (wall in level.walls) {
            val tl = Offset(wall.l * w, wall.t * h)
            val sz = Size((wall.r - wall.l) * w, (wall.b - wall.t) * h)
            drawRoundRect(Color.Black.copy(alpha = 0.35f), tl + Offset(4f, 6f), sz, CornerRadius(12f))
            drawRoundRect(
              Brush.verticalGradient(listOf(Color(0xFFB45309), Color(0xFF78350F)), startY = tl.y, endY = tl.y + sz.height),
              tl,
              sz,
              CornerRadius(12f),
            )
            drawRoundRect(Color(0xFFFDE68A).copy(alpha = 0.35f), tl + Offset(4f, 4f), Size((sz.width - 8f).coerceAtLeast(2f), 6f), CornerRadius(4f))
          }

          // Shiny steel marble with specular shine
          val bc = Offset(ballX * w, ballY * h)
          val br = ballR * minOf(w, h)
          drawCircle(Color.Black.copy(alpha = 0.38f), br, bc + Offset(4f, 6f))
          drawCircle(
            Brush.radialGradient(listOf(Color.White, Color(0xFFBAE6FD), Color(0xFF0284C7)), bc - Offset(br * 0.3f, br * 0.3f), br * 1.4f),
            br,
            bc,
          )
          drawCircle(Color.White.copy(alpha = 0.9f), br * 0.28f, bc - Offset(br * 0.32f, br * 0.32f))
        }

        if (curtainOn) {
          NoPeekCurtainCover(
            headline = "NO-PEEK MAZE!",
            hint = "Tilt to roll toward the pulsing vibrations!\nHeat: ${(closeness * 100).toInt()}%",
            accent = c1,
            pulseLevel = closeness,
            onPeek = { curtainOn = false },
            modifier = Modifier.fillMaxSize(),
          )
        } else if (!tilt.available) {
          Text(
            "Drag to steer (no accelerometer)",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
          )
        }
      }

      if (mode == SuiteMode.COOP) {
        SpotterHapticPad(accent = c1)
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("BLIND MAZE GUIDE", c1, Color(0xFF064E3B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BLIND_MAZE_GUIDE,
        headline = if (timeLeft > 0f) "MAZE CLEARED!" else "TIME'S UP!",
        summary = "Finished Level ${levelIdx + 1} · $wallBumps wall bumps",
        accent = c2,
        bgColor = Color(0xFF064E3B),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
