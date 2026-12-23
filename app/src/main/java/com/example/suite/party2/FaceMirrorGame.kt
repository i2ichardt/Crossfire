package com.example.suite.party2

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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.suite.parkTick
import com.example.suite.tilt.ParkHaptics
import kotlin.random.Random

private data class SillyFace(val eyes: Int, val mouth: Int, val hat: Int, val tint: Color)

private val FACE_TINTS = listOf(Color(0xFFFDE047), Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFF4ADE80))

@Composable
fun FaceMirrorGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var target by remember { mutableStateOf(SillyFace(0, 0, 0, FACE_TINTS[0])) }
  var curEyes by remember { mutableIntStateOf(0) }
  var curMouth by remember { mutableIntStateOf(0) }
  var curHat by remember { mutableIntStateOf(0) }
  var score by remember { mutableIntStateOf(0) }
  var matches by remember { mutableIntStateOf(0) }
  var timeLeft by remember { mutableFloatStateOf(45f) }

  val c1 = Color(0xFFF472B6)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF3B0764)

  fun nextTarget() {
    val next = SillyFace(Random.nextInt(3), Random.nextInt(3), Random.nextInt(3), FACE_TINTS.random())
    target = next
    // Ensure player starts different
    curEyes = (next.eyes + 1) % 3
    curMouth = (next.mouth + 1) % 3
    curHat = (next.hat + 1) % 3
  }

  fun start(m: SuiteMode) {
    mode = m
    score = 0
    matches = 0
    timeLeft = 45f
    nextTarget()
    screen = MatchScreen.PLAYING
  }

  fun checkMatch() {
    if (curEyes == target.eyes && curMouth == target.mouth && curHat == target.hat) {
      matches++
      score += 200
      ParkHaptics.successChime(context)
      nextTarget()
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timeLeft -= dt
    if (timeLeft <= 0f) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.FACE_MIRROR, true, false, true, score, modeTag = mode.shortLabel, detail = "$matches FACES")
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
      game = ArcadeGame.FACE_MIRROR,
      title = "SILLY FACE MATCH",
      subtitle = "Mirror Eyes, Mouth & Party Hat · Beat the Clock!",
      bgTop = bg,
      bgBottom = Color(0xFF6B21A8),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO MATCH", "Match as many goofy mascot faces as you can in 45 seconds!", "PLAY SOLO", c2, Icons.Filled.Person),
          SuiteModeOption(SuiteMode.COOP, "CO-OP TAG", "Kid 1 picks HAT & EYES, Kid 2 picks MOUTH — work together!", "PLAY CO-OP", c1, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Look at the TARGET mascot face at the top.",
          "Tap HAT, EYES, and MOUTH buttons to flip your mascot until they match identically!",
          "Every perfect match pops confetti chimes and brings up a new silly combo!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF1E0B36))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SuiteArenaHudBar(
        leftLabel = "FACES",
        leftValue = "$matches",
        leftColor = c2,
        centerTop = "MIRROR MATCH!",
        centerBottom = "SCORE $score",
        rightLabel = "TIME",
        rightValue = "${timeLeft.toInt()}s",
        rightColor = if (timeLeft < 10f) Color(0xFFEF4444) else c1,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      // Top Target Face vs Bottom Your Face side by side
      Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
          Modifier
            .weight(1f)
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.72f))
            .border(2.5.dp, c2, RoundedCornerShape(22.dp)),
        ) {
          Canvas(Modifier.fillMaxSize()) { drawSillyMascot(Offset(size.width / 2f, size.height * 0.56f), minOf(size.width, size.height) * 0.34f, target) }
          Text("TARGET", color = c2, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
        }
        Box(
          Modifier
            .weight(1f)
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF0F172A).copy(alpha = 0.72f))
            .border(2.5.dp, c1, RoundedCornerShape(22.dp)),
        ) {
          val yours = SillyFace(curEyes, curMouth, curHat, target.tint)
          Canvas(Modifier.fillMaxSize()) { drawSillyMascot(Offset(size.width / 2f, size.height * 0.56f), minOf(size.width, size.height) * 0.34f, yours) }
          Text("YOURS", color = c1, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
        }
      }

      // 3 big friendly part buttons
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FacePartBtn("HAT", Color(0xFF38BDF8), Modifier.weight(1f)) {
          curHat = (curHat + 1) % 3; haptic.parkTick(); SuiteJuiceAudio.playTap(); checkMatch()
        }
        FacePartBtn("EYES", Color(0xFFFACC15), Modifier.weight(1f)) {
          curEyes = (curEyes + 1) % 3; haptic.parkTick(); SuiteJuiceAudio.playTap(); checkMatch()
        }
        FacePartBtn("MOUTH", Color(0xFF4ADE80), Modifier.weight(1f)) {
          curMouth = (curMouth + 1) % 3; haptic.parkTick(); SuiteJuiceAudio.playTap(); checkMatch()
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SILLY FACE MATCH", c1, Color(0xFF4C1D95), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.FACE_MIRROR,
        headline = "FACE GENIUS!",
        summary = "Matched $matches goofy mascot faces!",
        accent = c2,
        bgColor = Color(0xFF4C1D95),
        primaryStatLabel = "SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun FacePartBtn(label: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
  Box(
    modifier
      .height(64.dp)
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(18.dp))
      .background(color)
      .border(2.5.dp, Color.White, RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text("SWAP $label", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 13.sp)
  }
}

private fun DrawScope.drawSillyMascot(c: Offset, r: Float, face: SillyFace) {
  // Face orb
  drawCircle(face.tint, r, c)
  drawCircle(Color.White, r, c, style = Stroke(5f))

  // Hat (0=Party Cone, 1=Crown, 2=Top Hat)
  when (face.hat) {
    0 -> {
      val p = Path().apply { moveTo(c.x, c.y - r * 1.65f); lineTo(c.x - r * 0.6f, c.y - r * 0.72f); lineTo(c.x + r * 0.6f, c.y - r * 0.72f); close() }
      drawPath(p, Color(0xFFEF4444))
      drawCircle(Color.White, r * 0.14f, Offset(c.x, c.y - r * 1.65f))
    }
    1 -> {
      val p = Path().apply {
        moveTo(c.x - r * 0.65f, c.y - r * 0.75f)
        lineTo(c.x - r * 0.55f, c.y - r * 1.38f)
        lineTo(c.x - r * 0.2f, c.y - r * 1.05f)
        lineTo(c.x, c.y - r * 1.48f)
        lineTo(c.x + r * 0.2f, c.y - r * 1.05f)
        lineTo(c.x + r * 0.55f, c.y - r * 1.38f)
        lineTo(c.x + r * 0.65f, c.y - r * 0.75f)
        close()
      }
      drawPath(p, Color(0xFFF59E0B))
    }
    else -> {
      drawRoundRect(Color(0xFF1E293B), Offset(c.x - r * 0.78f, c.y - r * 0.92f), Size(r * 1.56f, r * 0.22f), CornerRadius(8f))
      drawRoundRect(Color(0xFF1E293B), Offset(c.x - r * 0.48f, c.y - r * 1.52f), Size(r * 0.96f, r * 0.66f), CornerRadius(8f))
    }
  }

  // Eyes (0=Dots, 1=Shades, 2=Wink)
  when (face.eyes) {
    0 -> {
      drawCircle(Color(0xFF0F172A), r * 0.13f, Offset(c.x - r * 0.34f, c.y - r * 0.18f))
      drawCircle(Color(0xFF0F172A), r * 0.13f, Offset(c.x + r * 0.34f, c.y - r * 0.18f))
      drawCircle(Color.White, r * 0.05f, Offset(c.x - r * 0.38f, c.y - r * 0.22f))
      drawCircle(Color.White, r * 0.05f, Offset(c.x + r * 0.30f, c.y - r * 0.22f))
    }
    1 -> {
      drawRoundRect(Color(0xFF0F172A), Offset(c.x - r * 0.72f, c.y - r * 0.34f), Size(r * 0.58f, r * 0.34f), CornerRadius(8f))
      drawRoundRect(Color(0xFF0F172A), Offset(c.x + r * 0.14f, c.y - r * 0.34f), Size(r * 0.58f, r * 0.34f), CornerRadius(8f))
      drawLine(Color(0xFF0F172A), Offset(c.x - r * 0.14f, c.y - r * 0.2f), Offset(c.x + r * 0.14f, c.y - r * 0.2f), 6f)
    }
    else -> {
      drawCircle(Color(0xFF0F172A), r * 0.13f, Offset(c.x - r * 0.34f, c.y - r * 0.18f))
      drawLine(Color(0xFF0F172A), Offset(c.x + r * 0.16f, c.y - r * 0.18f), Offset(c.x + r * 0.52f, c.y - r * 0.18f), 8f, StrokeCap.Round)
    }
  }

  // Mouth (0=Big Smile, 1=O-Face, 2=Zigzag)
  when (face.mouth) {
    0 -> {
      val p = Path().apply { moveTo(c.x - r * 0.42f, c.y + r * 0.22f); quadraticTo(c.x, c.y + r * 0.72f, c.x + r * 0.42f, c.y + r * 0.22f) }
      drawPath(p, Color(0xFF0F172A), style = Stroke(8f, cap = StrokeCap.Round))
    }
    1 -> {
      drawCircle(Color(0xFF991B1B), r * 0.24f, Offset(c.x, c.y + r * 0.38f))
      drawCircle(Color(0xFF0F172A), r * 0.24f, Offset(c.x, c.y + r * 0.38f), style = Stroke(6f))
    }
    else -> {
      val p = Path().apply {
        moveTo(c.x - r * 0.42f, c.y + r * 0.38f)
        lineTo(c.x - r * 0.2f, c.y + r * 0.20f)
        lineTo(c.x, c.y + r * 0.46f)
        lineTo(c.x + r * 0.2f, c.y + r * 0.20f)
        lineTo(c.x + r * 0.42f, c.y + r * 0.38f)
      }
      drawPath(p, Color(0xFF0F172A), style = Stroke(7f, cap = StrokeCap.Round))
    }
  }
}
