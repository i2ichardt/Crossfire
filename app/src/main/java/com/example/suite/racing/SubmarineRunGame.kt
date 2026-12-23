package com.example.suite.racing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import kotlin.math.hypot
import kotlin.random.Random

private class SeaMine(var x: Float, val y: Float, val r: Float = 0.036f)
private class PatrolBoat(var x: Float, var alive: Boolean = true)
private class Torpedo(var x: Float, var y: Float, val vx: Float, val vy: Float)

private class SubmarineState {
  var subY = 0.52f
  var vy = 0f
  var diving = false
  var oxygen = 100f
  var score = 0
  var distance = 0f
  var spawnMineTimer = 0.9f
  var spawnBoatTimer = 2.4f
  val mines = mutableListOf<SeaMine>()
  val boats = mutableListOf<PatrolBoat>()
  val torpedoes = mutableListOf<Torpedo>()

  fun fireTorpedo() {
    torpedoes.add(Torpedo(0.24f, subY, 0.72f, -0.35f))
  }

  // Returns true on game over
  fun step(dt: Float): Boolean {
    distance += 24f * dt
    val accel = if (diving) 0.95f else -0.78f
    vy = (vy + accel * dt).coerceIn(-0.42f, 0.42f)
    subY = (subY + vy * dt).coerceIn(0.18f, 0.91f)

    if (subY < 0.24f) {
      oxygen = (oxygen + 36f * dt).coerceAtMost(100f)
    } else {
      oxygen -= 7.2f * dt
    }
    if (oxygen <= 0f) return true

    spawnMineTimer -= dt
    if (spawnMineTimer <= 0f) {
      mines.add(SeaMine(1.06f, Random.nextFloat() * 0.56f + 0.30f))
      spawnMineTimer = Random.nextFloat() * 0.9f + 0.9f
    }

    spawnBoatTimer -= dt
    if (spawnBoatTimer <= 0f) {
      boats.add(PatrolBoat(1.1f))
      spawnBoatTimer = Random.nextFloat() * 1.5f + 2.4f
    }

    val mIter = mines.iterator()
    while (mIter.hasNext()) {
      val m = mIter.next()
      m.x -= 0.34f * dt
      if (hypot(m.x - 0.20f, m.y - subY) < m.r + 0.032f) return true
      if (m.x < -0.1f) {
        score += 15
        mIter.remove()
      }
    }

    val bIter = boats.iterator()
    while (bIter.hasNext()) {
      val b = bIter.next()
      b.x -= 0.22f * dt
      if (b.x < -0.15f) bIter.remove()
    }

    val tIter = torpedoes.iterator()
    while (tIter.hasNext()) {
      val t = tIter.next()
      t.x += t.vx * dt
      t.y += t.vy * dt
      var hit = false
      val bc = boats.iterator()
      while (bc.hasNext()) {
        val b = bc.next()
        if (kotlin.math.abs(t.x - b.x) < 0.085f && t.y < 0.22f) {
          score += 120
          bc.remove()
          hit = true
          break
        }
      }
      if (!hit) {
        val mc = mines.iterator()
        while (mc.hasNext()) {
          val m = mc.next()
          if (hypot(t.x - m.x, t.y - m.y) < m.r + 0.025f) {
            score += 40
            mc.remove()
            hit = true
            break
          }
        }
      }
      if (hit || t.x > 1.1f || t.y < 0.08f) tIter.remove()
    }

    return false
  }
}

@Composable
fun SubmarineRunGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var state by remember { mutableStateOf(SubmarineState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF06B6D4)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF02111D)

  fun start(ignored: SuiteMode = SuiteMode.SOLO) {
    state = SubmarineState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.SUBMARINE_RUN,
        winnerIsP1 = null,
        isTwoPlayer = false,
        isSoloOrCoop = true,
        p1Score = state.score,
        modeTag = "SOLO",
        detail = "${state.distance.toInt()}m",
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
      game = ArcadeGame.SUBMARINE_RUN,
      title = "SUBMARINE RUN",
      subtitle = "Dive Deep · Surface for Air · Sink Patrol Ships",
      bgTop = bg,
      bgBottom = Color(0xFF082F49),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes = listOf(SuiteModeOption(SuiteMode.SOLO, "DEPTH PATROL", "Weave past mines and launch torpedoes at enemy vessels.", "LAUNCH SUB", c1, Icons.Filled.Person)),
      rules =
        listOf(
          "Hold DIVE to sink beneath naval mines; release to float upward.",
          "Skim near the ocean surface to refill your Oxygen tank.",
          "Tap FIRE TORPEDO to sink patrol boats (+120) or detonate mines (+40).",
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
        centerTop = "${state.distance.toInt()}m",
        centerBottom = "DEPTH RUN",
        rightLabel = "OXYGEN",
        rightValue = "${state.oxygen.toInt()}%",
        rightColor = if (state.oxygen < 28f) Color(0xFFEF4444) else c1,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .border(2.dp, c1.copy(alpha = 0.55f), RoundedCornerShape(16.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          // Sky
          drawRect(Color(0xFF0C4A6E), Offset.Zero, Size(w, h * 0.16f))
          // Ocean gradient
          drawRect(
            Brush.verticalGradient(
              listOf(Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF082F49), Color(0xFF020617)),
              startY = h * 0.16f,
              endY = h,
            ),
            Offset(0f, h * 0.16f),
            Size(w, h * 0.84f),
          )
          // Patrol boats
          state.boats.forEach { b ->
            drawRoundRect(Color(0xFF475569), Offset(b.x * w - 34f, h * 0.125f), Size(68f, h * 0.045f), CornerRadius(6f, 6f))
            drawRect(Color(0xFFEF4444), Offset(b.x * w - 12f, h * 0.10f), Size(24f, h * 0.025f))
          }
          // Mines
          state.mines.forEach { m ->
            drawCircle(Color(0xFF1E293B), m.r * w, Offset(m.x * w, m.y * h))
            drawCircle(Color(0xFFEF4444), m.r * w * 0.35f, Offset(m.x * w, m.y * h))
          }
          // Torpedoes
          state.torpedoes.forEach { t ->
            drawRoundRect(c2, Offset(t.x * w - 12f, t.y * h - 4f), Size(24f, 8f), CornerRadius(4f, 4f))
          }
          // Submarine
          val sx = w * 0.20f
          val sy = h * state.subY
          drawRoundRect(c2, Offset(sx - 34f, sy - 16f), Size(68f, 32f), CornerRadius(16f, 16f))
          drawRect(c2, Offset(sx - 8f, sy - 28f), Size(18f, 14f))
          drawCircle(c1, 7f, Offset(sx + 16f, sy))
        }
      }

      Row(Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
          Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(c1.copy(alpha = 0.22f))
            .border(1.8.dp, c1, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
              awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false)
                state.diving = true
                waitForUpOrCancellation()
                state.diving = false
              }
            },
          contentAlignment = Alignment.Center,
        ) {
          Text("▼ HOLD TO DIVE", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        Box(
          Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(c2.copy(alpha = 0.22f))
            .border(1.8.dp, c2, RoundedCornerShape(14.dp))
            .clickable { state.fireTorpedo() },
          contentAlignment = Alignment.Center,
        ) {
          Text("TORPEDO", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SUBMARINE RUN", c1, Color(0xFF082F49), { screen = MatchScreen.PLAYING }, { start() }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.SUBMARINE_RUN,
        headline = if (state.oxygen <= 0f) "OUT OF AIR" else "HULL BREACHED",
        summary = "Distance ${state.distance.toInt()}m",
        accent = c2,
        bgColor = Color(0xFF082F49),
        primaryStatLabel = "MISSION SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start() },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
