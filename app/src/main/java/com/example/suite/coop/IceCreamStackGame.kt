package com.example.suite.coop

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

private enum class ScoopFlavor(val label: String, val color: Color) {
  PINK("STRAWBERRY", Color(0xFFF472B6)),
  MINT("MINT", Color(0xFF4ADE80)),
  CHOCO("CHOCO", Color(0xFF92400E)),
  VANILLA("VANILLA", Color(0xFFFEF3C7)),
}

@Composable
fun IceCreamStackGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  val order = remember { mutableStateListOf<ScoopFlavor>() }
  val built = remember { mutableStateListOf<ScoopFlavor>() }
  var conesServed by remember { mutableIntStateOf(0) }
  var score by remember { mutableIntStateOf(0) }
  var timeLeft by remember { mutableFloatStateOf(50f) }

  val c1 = Color(0xFFF472B6)
  val c2 = Color(0xFF4ADE80)
  val bg = Color(0xFF28122E)

  fun newOrder() {
    order.clear(); built.clear()
    val size = (3 + conesServed / 3).coerceAtMost(5)
    repeat(size) { order.add(ScoopFlavor.entries.random()) }
  }

  fun start(m: SuiteMode) {
    mode = m
    conesServed = 0
    score = 0
    timeLeft = 50f
    newOrder()
    screen = MatchScreen.PLAYING
  }

  fun tapScoop(f: ScoopFlavor) {
    if (screen != MatchScreen.PLAYING) return
    val targetIdx = built.size
    if (targetIdx < order.size && order[targetIdx] == f) {
      built.add(f)
      score += 25
      if (built.size == order.size) {
        conesServed++
        score += 100
        timeLeft = (timeLeft + 3f).coerceAtMost(60f)
        newOrder()
      }
    } else {
      // Silly drop — reset current cone
      built.clear()
      score = (score - 10).coerceAtLeast(0)
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timeLeft -= dt
    if (timeLeft <= 0f) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(ArcadeGame.ICE_CREAM_STACK, null, false, true, score, modeTag = mode.shortLabel, detail = "$conesServed CONES")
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
      game = ArcadeGame.ICE_CREAM_STACK,
      title = "ICE CREAM STACK",
      subtitle = "Build Giant Waffle Cones · Bottom-to-Top!",
      bgTop = bg,
      bgBottom = Color(0xFF4A1D4B),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP SCOOP", "Kid 1 has Pink/Mint! Kid 2 has Choco/Vanilla!", "SCOOP TOGETHER", c1, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO PARLOR", "Tap all 4 flavors quickly before the timer melts!", "PLAY SOLO", c2, Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Build the ice cream cone from the BOTTOM scoop up to the top!",
          "Kid 1 taps Pink or Mint. Kid 2 taps Choco or Vanilla.",
          "Serve as many towering cones as you can before time melts!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
      SuiteArenaHudBar(
        leftLabel = "SCORE",
        leftValue = "$score",
        leftColor = c1,
        centerTop = "$conesServed CONES",
        centerBottom = "BUILD BOTTOM UP!",
        rightLabel = "TIME",
        rightValue = "${timeLeft.toInt().coerceAtLeast(0)}s",
        rightColor = Color(0xFFFACC15),
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .border(2.dp, c1.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
      ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          // Pastel ice-cream parlor wallpaper stripes
          drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFFFDF2F8), Color(0xFFFCE7F3), Color(0xFFF5D0FE))))
          val stripeW = w / 12f
          for (i in 0 until 12 step 2) {
            drawRect(Color.White.copy(alpha = 0.45f), androidx.compose.ui.geometry.Offset(i * stripeW, 0f), androidx.compose.ui.geometry.Size(stripeW, h))
          }
          // Warm wooden parlor counter
          val counterY = h * 0.86f
          drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFFB45309), Color(0xFF78350F))), androidx.compose.ui.geometry.Offset(0f, counterY), androidx.compose.ui.geometry.Size(w, h - counterY))
          drawRect(Color(0xFFFDE68A), androidx.compose.ui.geometry.Offset(0f, counterY), androidx.compose.ui.geometry.Size(w, 8f))
          // Festive bunting at top
          with(CoopArtKit) {
            drawBuntingGarland(18f, 9)
            // Soft pedestals
            val leftX = w * 0.28f
            val rightX = w * 0.72f
            val coneTopY = counterY - h * 0.19f
            val coneW = (w * 0.16f).coerceIn(58f, 108f)
            val coneH = (h * 0.20f).coerceIn(72f, 130f)
            // ORDER cone
            drawWaffleCone(androidx.compose.ui.geometry.Offset(leftX, coneTopY), coneW, coneH)
            val scoopR = (coneW * 0.48f).coerceIn(26f, 48f)
            order.forEachIndexed { idx, f ->
              drawIceCreamScoop(androidx.compose.ui.geometry.Offset(leftX, coneTopY - idx * (scoopR * 1.48f) - scoopR * 0.28f), scoopR, f.color)
            }
            // YOUR CONE
            drawWaffleCone(androidx.compose.ui.geometry.Offset(rightX, coneTopY), coneW * 1.06f, coneH)
            val bRad = scoopR * 1.06f
            if (built.isEmpty()) {
              drawCircle(Color(0xFF9333EA).copy(alpha = 0.18f), bRad * 0.9f, androidx.compose.ui.geometry.Offset(rightX, coneTopY - bRad * 0.35f), style = androidx.compose.ui.graphics.drawscope.Stroke(4f))
            }
            built.forEachIndexed { idx, f ->
              drawIceCreamScoop(androidx.compose.ui.geometry.Offset(rightX, coneTopY - idx * (bRad * 1.48f) - bRad * 0.28f), bRad, f.color)
            }
            // Cherry sparkle on top when 3+ scoops match order
            if (built.isNotEmpty() && built.size == order.size) {
              drawStarSparkle(androidx.compose.ui.geometry.Offset(rightX, coneTopY - built.size * bRad * 1.48f), bRad * 0.7f, Color(0xFFFACC15))
            }
          }
        }
        Row(
          Modifier.fillMaxWidth().padding(top = 48.dp),
          horizontalArrangement = Arrangement.SpaceAround,
        ) {
          Text("ORDER (${order.size})", color = Color(0xFF86198F), fontWeight = FontWeight.Black, fontSize = 14.sp)
          Text("YOUR CONE (${built.size}/${order.size})", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth().height(76.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          FlavorTapButton(ScoopFlavor.PINK, "KID 1", Modifier.weight(1f)) { tapScoop(ScoopFlavor.PINK) }
          FlavorTapButton(ScoopFlavor.CHOCO, "KID 2", Modifier.weight(1f)) { tapScoop(ScoopFlavor.CHOCO) }
        }
        Row(Modifier.fillMaxWidth().height(76.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          FlavorTapButton(ScoopFlavor.MINT, "KID 1", Modifier.weight(1f)) { tapScoop(ScoopFlavor.MINT) }
          FlavorTapButton(ScoopFlavor.VANILLA, "KID 2", Modifier.weight(1f)) { tapScoop(ScoopFlavor.VANILLA) }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("ICE CREAM", c1, Color(0xFF4A1D4B), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.ICE_CREAM_STACK,
        headline = "SWEET TEAMWORK!",
        summary = "Served $conesServed towering waffle cones!",
        accent = c1,
        bgColor = Color(0xFF4A1D4B),
        primaryStatLabel = "TEAM SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun FlavorTapButton(f: ScoopFlavor, kid: String, modifier: Modifier, onClick: () -> Unit) {
  Box(
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(16.dp))
      .background(f.color)
      .border(2.5.dp, Color.White, RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(f.label, color = if (f == ScoopFlavor.VANILLA || f == ScoopFlavor.MINT) Color.Black else Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
      Text(kid, color = if (f == ScoopFlavor.VANILLA || f == ScoopFlavor.MINT) Color(0xFF334155) else Color(0xFFF8FAFC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
  }
}
