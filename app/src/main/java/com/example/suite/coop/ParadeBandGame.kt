package com.example.suite.coop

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
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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

private class BeatNote(val lane: Int, var y: Float) // lane 0=drum, 1=cymbal

private class ParadeState {
  var timeLeft = 45f
  var score = 0
  var combo = 0
  var spawnTimer = 0.5f
  val notes = mutableListOf<BeatNote>()

  fun hit(lane: Int) {
    val target = notes.firstOrNull { it.lane == lane && abs(it.y - 0.80f) < 0.14f }
    if (target != null) {
      notes.remove(target)
      combo++
      score += 50 + combo.coerceAtMost(10) * 5
    } else {
      combo = 0
    }
  }

  fun step(dt: Float): Boolean {
    timeLeft -= dt
    spawnTimer -= dt
    if (spawnTimer <= 0f) {
      val mode = Random.nextInt(3)
      if (mode == 2) {
        notes.add(BeatNote(0, -0.05f)); notes.add(BeatNote(1, -0.05f))
      } else {
        notes.add(BeatNote(mode, -0.05f))
      }
      spawnTimer = 0.68f
    }
    val iter = notes.iterator()
    while (iter.hasNext()) {
      val n = iter.next()
      n.y += 0.46f * dt
      if (n.y > 1.02f) {
        combo = 0
        iter.remove()
      }
    }
    return timeLeft <= 0f
  }
}

@Composable
fun ParadeBandGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(ParadeState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFFA855F7)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF1A0F2E)

  fun start(m: SuiteMode) {
    mode = m
    state = ParadeState()
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.PARADE_BAND, null, false, true, state.score, modeTag = mode.shortLabel, detail = "MAX x${state.combo}")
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
      game = ArcadeGame.PARADE_BAND,
      title = "PARADE BAND",
      subtitle = "Drums + Cymbals · Tap the Beat Together!",
      bgTop = bg,
      bgBottom = Color(0xFF3B0764),
      primaryAccent = c2,
      secondaryAccent = c1,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P BAND CREW", "Kid 1 rocks the DRUM! Kid 2 crashes the CYMBAL!", "PLAY TOGETHER", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO DRUMMER", "Tap both marching beats with your left and right thumbs!", "PLAY SOLO", c1, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Watch glowing purple & gold beat discs march down each lane.",
          "Tap DRUM (Kid 1) or CYMBAL (Kid 2) right as the note crosses the white bar!",
          "Chain perfect hits together to pump up the park parade crowd!",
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
        centerTop = "COMBO ×${state.combo}",
        centerBottom = "TAP ON LINE!",
        rightLabel = "TIME",
        rightValue = "${state.timeLeft.toInt().coerceAtLeast(0)}s",
        rightColor = c1,
        accentBorder = c2,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF0E081C)).border(2.dp, c2.copy(alpha = 0.6f), RoundedCornerShape(18.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          // Festival concert stage gradient
          drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF3B0764), Color(0xFF170B29))))
          // Diagonal sweeping spotlight beams
          val sway = kotlin.math.sin(state.timeLeft * 2.2f) * w * 0.08f
          val beamL = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.14f, 0f)
            lineTo(w * 0.28f, 0f)
            lineTo(w * 0.42f + sway, h)
            lineTo(w * 0.08f + sway, h)
            close()
          }
          val beamR = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.72f, 0f)
            lineTo(w * 0.86f, 0f)
            lineTo(w * 0.92f - sway, h)
            lineTo(w * 0.58f - sway, h)
            close()
          }
          drawPath(beamL, c1.copy(alpha = 0.14f))
          drawPath(beamR, c2.copy(alpha = 0.14f))
          // Subtle rhythm lane rails
          drawRect(c1.copy(alpha = 0.08f), Offset(w * 0.08f, 0f), Size(w * 0.34f, h))
          drawRect(c2.copy(alpha = 0.08f), Offset(w * 0.58f, 0f), Size(w * 0.34f, h))
          drawLine(Color.White.copy(alpha = 0.22f), Offset(w / 2f, 0f), Offset(w / 2f, h), 3f)
          // Hit bar + glowing target receptor drums
          val hitY = h * 0.80f
          drawRect(Color.White.copy(alpha = 0.16f), Offset(0f, h * 0.74f), Size(w, h * 0.12f))
          drawLine(Color.White.copy(alpha = 0.9f), Offset(0f, hitY), Offset(w, hitY), 4f)
          drawCircle(c1.copy(alpha = 0.35f), 42f, Offset(w * 0.25f, hitY), style = androidx.compose.ui.graphics.drawscope.Stroke(5f))
          drawCircle(c2.copy(alpha = 0.35f), 42f, Offset(w * 0.75f, hitY), style = androidx.compose.ui.graphics.drawscope.Stroke(5f))
          // Bobbing parade crowd silhouette behind bottom edge
          val crowdBob = kotlin.math.abs(kotlin.math.sin(state.timeLeft * 6f)) * (if (state.combo >= 3) 14f else 6f)
          for (i in 0..8) {
            val cx = w * (i / 8f)
            drawCircle(Color(0xFF090414).copy(alpha = 0.75f), 26f, Offset(cx, h - 10f - crowdBob * (if (i % 2 == 0) 1f else 0.5f)))
          }
          // Marching Beat Notes using CoopArtKit.drawParadeDrum
          with(CoopArtKit) {
            drawBuntingGarland(14f, 9)
            val noteR = (w * 0.08f).coerceIn(28f, 44f)
            state.notes.forEach { n ->
              val cx = if (n.lane == 0) w * 0.25f else w * 0.75f
              val col = if (n.lane == 0) c1 else c2
              drawParadeDrum(Offset(cx, n.y * h), noteR, col)
            }
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(86.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CoopThumbButton("🥁 DRUM!\n(KID 1)", c1, Modifier.weight(1f)) { state.hit(0) }
        CoopThumbButton("✨ CYMBAL!\n(KID 2)", c2, Modifier.weight(1f)) { state.hit(1) }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("PARADE BAND", c2, Color(0xFF3B0764), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.PARADE_BAND,
        headline = "CROWD GOES WILD!",
        summary = "Kept the marching band rocking for 45s!",
        accent = c2,
        bgColor = Color(0xFF3B0764),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
