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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.suite.parkTick
import com.example.suite.tilt.ParkHaptics
import kotlin.random.Random

private const val SQUIRM_LANES = 4

@Composable
fun BookSquirmGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.TWO_PLAYER) }
  var p1Lane by remember { mutableIntStateOf(1) }
  var p2Lane by remember { mutableIntStateOf(2) }
  var p1Lives by remember { mutableIntStateOf(3) }
  var p2Lives by remember { mutableIntStateOf(3) }
  var pageProgress by remember { mutableFloatStateOf(0f) } // 0 = top, 1 = slam!
  var pageSpeed by remember { mutableFloatStateOf(0.42f) }
  var safeLanes by remember { mutableStateOf(setOf(1, 3)) }
  var round by remember { mutableIntStateOf(1) }
  var score by remember { mutableIntStateOf(0) }
  var slamFlash by remember { mutableFloatStateOf(0f) }
  var winnerText by remember { mutableStateOf("") }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = SuiteParkPrefs.kid1Color
  val c2 = SuiteParkPrefs.kid2Color
  val bg = Color(0xFF1F1638)

  fun nextPage() {
    val openCount = if (round < 3) 2 else 1
    safeLanes = (0 until SQUIRM_LANES).shuffled().take(openCount).toSet()
    pageProgress = 0f
    pageSpeed = (0.42f + (round - 1) * 0.048f).coerceAtMost(0.95f)
  }

  fun start(m: SuiteMode) {
    mode = m
    p1Lane = 1
    p2Lane = 2
    p1Lives = 3
    p2Lives = 3
    round = 1
    score = 0
    slamFlash = 0f
    winnerIsP1 = null
    winnerText = ""
    nextPage()
    screen = MatchScreen.PLAYING
  }

  fun finishMatch(headline: String, p1Win: Boolean?) {
    winnerText = headline
    winnerIsP1 = p1Win
    screen = MatchScreen.VICTORY
    ParkHaptics.successChime(context)
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.BOOK_SQUIRM,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = mode == SuiteMode.SOLO,
      p1Score = score,
      p2Score = if (mode == SuiteMode.TWO_PLAYER) (round - 1) * 100 else 0,
      modeTag = mode.shortLabel,
      detail = "PAGE $round",
    )
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    slamFlash = (slamFlash - dt * 2.5f).coerceAtLeast(0f)
    pageProgress += pageSpeed * dt
    if (pageProgress >= 1f) {
      slamFlash = 1f
      val p1Safe = p1Lane in safeLanes
      val p2Safe = mode == SuiteMode.SOLO || p2Lane in safeLanes
      if (!p1Safe) p1Lives--
      if (mode == SuiteMode.TWO_PLAYER && !p2Safe) p2Lives--

      if (p1Safe && (mode == SuiteMode.SOLO || p2Safe)) {
        score += 100 + round * 15
        SuiteJuiceAudio.playScore()
        haptic.parkTick()
      } else {
        ParkHaptics.wallBump(context)
        SuiteJuiceAudio.playMiss()
      }

      if (mode == SuiteMode.SOLO && p1Lives <= 0) {
        finishMatch("SQUISHED!", true)
      } else if (mode == SuiteMode.TWO_PLAYER && (p1Lives <= 0 || p2Lives <= 0)) {
        when {
          p1Lives <= 0 && p2Lives <= 0 -> finishMatch("DOUBLE SQUISH!", null)
          p1Lives > p2Lives -> finishMatch("${SuiteParkPrefs.kid1Name} SURVIVES!", true)
          else -> finishMatch("${SuiteParkPrefs.kid2Name} SURVIVES!", false)
        }
      } else {
        round++
        nextPage()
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
      game = ArcadeGame.BOOK_SQUIRM,
      title = "PAGE SQUIRM",
      subtitle = "Giant Storybook Cutout Survival · Dash to the Safe Gap!",
      bgTop = bg,
      bgBottom = Color(0xFF4C1D95),
      primaryAccent = Color(0xFFFACC15),
      secondaryAccent = Color(0xFFF472B6),
      modes =
        listOf(
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P BOOK DUEL", "Both kids dash on the same open page! Last one un-squished wins.", "PLAY 2P", Color(0xFFF472B6), Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO SURVIVAL", "Dodge slamming storybook pages as they speed up faster and faster!", "PLAY SOLO", Color(0xFFFACC15), Icons.Filled.Person),
        ),
      rules =
        listOf(
          "A giant golden storybook page drops straight toward your feet with cutout gaps.",
          "Tap LEFT or RIGHT to dive into the glowing open slot before the page slams down!",
          "After Page 3, only ONE tiny cutout stays open — share it or race faster!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF120B26))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = SuiteParkPrefs.kid1Name,
        leftValue = "❤".repeat(p1Lives.coerceAtLeast(0)).ifEmpty { "0" },
        leftColor = c1,
        centerTop = "PAGE $round",
        centerBottom = "GET IN THE CUTOUT!",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) SuiteParkPrefs.kid2Name else "SCORE",
        rightValue = if (mode == SuiteMode.TWO_PLAYER) "❤".repeat(p2Lives.coerceAtLeast(0)).ifEmpty { "0" } else "$score",
        rightColor = if (mode == SuiteMode.TWO_PLAYER) c2 else Color(0xFFFACC15),
        accentBorder = Color(0xFFFACC15),
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .border(2.dp, Color(0xFFFDE047).copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(Modifier.fillMaxSize()) {
          val w = size.width; val h = size.height
          val laneW = w / SQUIRM_LANES
          // Rich mahogany storybook floor backdrop
          drawRect(Brush.verticalGradient(listOf(Color(0xFF451A03), Color(0xFF78350F), Color(0xFF92400E))), Offset.Zero, size)
          // Subtle page guide stripes
          for (i in 0 until SQUIRM_LANES) {
            val isSafe = i in safeLanes
            drawRect(
              if (isSafe) Color(0xFF4ADE80).copy(alpha = 0.14f + 0.14f * pageProgress) else Color(0xFFEF4444).copy(alpha = 0.08f),
              Offset(i * laneW + 4f, 0f),
              Size(laneW - 8f, h),
            )
            // Safe slot glowing target pad on the floor
            if (isSafe) {
              drawRoundRect(
                Color(0xFF4ADE80).copy(alpha = 0.35f + 0.35f * pageProgress),
                Offset(i * laneW + 10f, h * 0.72f),
                Size(laneW - 20f, h * 0.16f),
                CornerRadius(16f),
              )
              drawRoundRect(
                Color(0xFFBBF7D0),
                Offset(i * laneW + 10f, h * 0.72f),
                Size(laneW - 20f, h * 0.16f),
                CornerRadius(16f),
                style = Stroke(4f),
              )
            }
          }

          // Falling giant cream storybook page with open cutout holes!
          val pageH = h * 0.24f
          val pageY = -pageH * 0.5f + pageProgress * (h * 0.80f)
          for (i in 0 until SQUIRM_LANES) {
            val lx = i * laneW + 4f
            val lw = laneW - 8f
            if (i !in safeLanes) {
              // Heavy shaded parchment slab
              drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(lx + 4f, pageY + 8f), Size(lw, pageH), CornerRadius(14f))
              drawRoundRect(
                Brush.verticalGradient(listOf(Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFD97706)), startY = pageY, endY = pageY + pageH),
                Offset(lx, pageY),
                Size(lw, pageH),
                CornerRadius(14f),
              )
              // Decorative red stamp border
              drawRoundRect(Color(0xFF991B1B).copy(alpha = 0.5f), Offset(lx + 10f, pageY + 10f), Size(lw - 20f, pageH - 20f), CornerRadius(8f), style = Stroke(4f))
              // Giant warning X
              drawLine(Color(0xFFDC2626), Offset(lx + 24f, pageY + 26f), Offset(lx + lw - 24f, pageY + pageH - 26f), 8f)
              drawLine(Color(0xFFDC2626), Offset(lx + lw - 24f, pageY + 26f), Offset(lx + 24f, pageY + pageH - 26f), 8f)
            } else {
              // Bright open dashed cutout window!
              drawRoundRect(Color(0xFF4ADE80), Offset(lx + 6f, pageY + 6f), Size(lw - 12f, pageH - 12f), CornerRadius(14f), style = Stroke(6f))
            }
          }

          // Cute jelly characters standing in their lanes
          val charY = h * 0.80f
          fun drawRunner(lane: Int, col: Color, offsetX: Float) {
            val cx = lane * laneW + laneW / 2f + offsetX
            drawOval(Color.Black.copy(alpha = 0.35f), Offset(cx - 26f, charY + 24f), Size(52f, 14f))
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.7f), col, col.copy(alpha = 0.85f)), Offset(cx - 10f, charY - 12f), 44f), 28f, Offset(cx, charY))
            drawCircle(Color.White, 28f, Offset(cx, charY), style = Stroke(3.5f))
            drawCircle(Color(0xFF0F172A), 4.5f, Offset(cx - 9f, charY - 5f))
            drawCircle(Color(0xFF0F172A), 4.5f, Offset(cx + 9f, charY - 5f))
            // Happy smile
            val p = Path().apply {
              moveTo(cx - 8f, charY + 6f)
              quadraticTo(cx, charY + 14f, cx + 8f, charY + 6f)
            }
            drawPath(p, Color(0xFF0F172A), style = Stroke(3.5f))
          }

          if (mode == SuiteMode.TWO_PLAYER && p1Lane == p2Lane) {
            drawRunner(p1Lane, c1, -18f)
            drawRunner(p2Lane, c2, 18f)
          } else {
            drawRunner(p1Lane, c1, 0f)
            if (mode == SuiteMode.TWO_PLAYER) drawRunner(p2Lane, c2, 0f)
          }

          if (slamFlash > 0f) {
            drawRect(Color.White.copy(alpha = slamFlash * 0.45f), Offset.Zero, size)
          }
        }
      }

      // Big 48dp+ side-by-side dash controls
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DashPad(SuiteParkPrefs.kid1Name, c1, Modifier.weight(1f),
          onLeft = { p1Lane = (p1Lane - 1).coerceAtLeast(0); haptic.parkTick(); SuiteJuiceAudio.playTap() },
          onRight = { p1Lane = (p1Lane + 1).coerceAtMost(SQUIRM_LANES - 1); haptic.parkTick(); SuiteJuiceAudio.playTap() },
        )
        if (mode == SuiteMode.TWO_PLAYER) {
          DashPad(SuiteParkPrefs.kid2Name, c2, Modifier.weight(1f),
            onLeft = { p2Lane = (p2Lane - 1).coerceAtLeast(0); haptic.parkTick(); SuiteJuiceAudio.playTap() },
            onRight = { p2Lane = (p2Lane + 1).coerceAtMost(SQUIRM_LANES - 1); haptic.parkTick(); SuiteJuiceAudio.playTap() },
          )
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("PAGE SQUIRM", Color(0xFFFACC15), Color(0xFF4C1D95), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.BOOK_SQUIRM,
        headline = winnerText.ifEmpty { "GAME OVER!" },
        summary = "Survived $round storybook pages!",
        accent = if (winnerIsP1 == false) c2 else Color(0xFFFACC15),
        bgColor = Color(0xFF4C1D95),
        primaryStatLabel = if (mode == SuiteMode.SOLO) "SCORE" else "PAGES",
        primaryStatValue = if (mode == SuiteMode.SOLO) "$score" else "$round",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun DashPad(name: String, color: Color, modifier: Modifier = Modifier, onLeft: () -> Unit, onRight: () -> Unit) {
  Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(name, color = color, fontSize = 10.sp, fontWeight = FontWeight.Black)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(
        Modifier
          .weight(1f)
          .height(58.dp)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .background(color.copy(alpha = 0.25f))
          .border(2.dp, color, RoundedCornerShape(16.dp))
          .clickable(onClick = onLeft)
          .testTag("squirm_left_${name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "$name move left", tint = Color.White)
      }
      Box(
        Modifier
          .weight(1f)
          .height(58.dp)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .background(color.copy(alpha = 0.25f))
          .border(2.dp, color, RoundedCornerShape(16.dp))
          .clickable(onClick = onRight)
          .testTag("squirm_right_${name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "$name move right", tint = Color.White)
      }
    }
  }
}
