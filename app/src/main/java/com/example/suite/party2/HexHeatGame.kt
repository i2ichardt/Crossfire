package com.example.suite.party2

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class HexTileDef(val name: String, val color: Color, val normPos: Offset)

private val HEX_TILES =
  listOf(
    HexTileDef("RED", Color(0xFFEF4444), Offset(0.50f, 0.22f)),
    HexTileDef("BLUE", Color(0xFF38BDF8), Offset(0.24f, 0.36f)),
    HexTileDef("GREEN", Color(0xFF4ADE80), Offset(0.76f, 0.36f)),
    HexTileDef("GOLD", Color(0xFFFACC15), Offset(0.50f, 0.50f)),
    HexTileDef("PINK", Color(0xFFF472B6), Offset(0.24f, 0.64f)),
    HexTileDef("PURPLE", Color(0xFFA855F7), Offset(0.76f, 0.64f)),
    HexTileDef("ORANGE", Color(0xFFF97316), Offset(0.50f, 0.78f)),
  )

@Composable
fun HexHeatGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.TWO_PLAYER) }
  var targetIdx by remember { mutableIntStateOf(0) }
  var p1Tile by remember { mutableIntStateOf(3) }
  var p2Tile by remember { mutableIntStateOf(3) }
  var p1Score by remember { mutableIntStateOf(0) }
  var p2Score by remember { mutableIntStateOf(0) }
  var phase by remember { mutableIntStateOf(0) } // 0=RUSH, 1=DROP!
  var timer by remember { mutableFloatStateOf(3.0f) }
  var round by remember { mutableIntStateOf(1) }
  var activeTurnP2 by remember { mutableStateOf(false) } // optional tap mode toggle for 2P
  var winnerText by remember { mutableStateOf("") }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = SuiteParkPrefs.kid1Color
  val c2 = SuiteParkPrefs.kid2Color
  val bg = Color(0xFF2E0B0B)

  fun nextRound() {
    targetIdx = Random.nextInt(HEX_TILES.size)
    phase = 0
    timer = (3.2f - round * 0.14f).coerceAtLeast(1.35f)
  }

  fun start(m: SuiteMode) {
    mode = m
    p1Tile = 3
    p2Tile = 3
    p1Score = 0
    p2Score = 0
    round = 1
    activeTurnP2 = false
    nextRound()
    screen = MatchScreen.PLAYING
  }

  fun finish(headline: String, p1Win: Boolean?) {
    winnerText = headline
    winnerIsP1 = p1Win
    screen = MatchScreen.VICTORY
    ParkHaptics.successChime(context)
    SuiteStatsStore.recordMatch(
      game = ArcadeGame.HEX_HEAT,
      winnerIsP1 = p1Win,
      isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
      isSoloOrCoop = mode == SuiteMode.SOLO,
      p1Score = maxOf(p1Score, p2Score),
      p2Score = p2Score,
      modeTag = mode.shortLabel,
      detail = "RD $round",
    )
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timer -= dt
    if (timer <= 0f) {
      if (phase == 0) {
        phase = 1
        timer = 0.85f
        val p1Ok = p1Tile == targetIdx
        val p2Ok = mode == SuiteMode.SOLO || p2Tile == targetIdx
        if (p1Ok) p1Score += 100
        if (mode == SuiteMode.TWO_PLAYER && p2Ok) p2Score += 100
        if (p1Ok || (mode == SuiteMode.TWO_PLAYER && p2Ok)) {
          SuiteJuiceAudio.playScore()
          haptic.parkTick()
        } else {
          ParkHaptics.wallBump(context)
          SuiteJuiceAudio.playMiss()
        }
      } else {
        if (round >= 8) {
          when {
            mode == SuiteMode.SOLO -> finish("LAVA MASTER!", true)
            p1Score > p2Score -> finish("${SuiteParkPrefs.kid1Name} WINS!", true)
            p2Score > p1Score -> finish("${SuiteParkPrefs.kid2Name} WINS!", false)
            else -> finish("TIE GAME!", null)
          }
        } else {
          round++
          nextRound()
        }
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
      game = ArcadeGame.HEX_HEAT,
      title = "HEX HEAT",
      subtitle = "Lava Floor Color Callout · Tap the Safe Hex Before It Drops!",
      bgTop = bg,
      bgBottom = Color(0xFF7C2D12),
      primaryAccent = Color(0xFFFACC15),
      secondaryAccent = Color(0xFFEF4444),
      modes =
        listOf(
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P LAVA DUEL", "Fastest thumbs claim the called color tile! Outlast 8 rounds.", "PLAY 2P", Color(0xFFEF4444), Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO RUSH", "Tap the called hex before the lava swallows every other tile!", "PLAY SOLO", Color(0xFFFACC15), Icons.Filled.Person),
        ),
      rules =
        listOf(
          "Watch the big glowing color callout at the top of the screen.",
          "Tap the matching glossy hexagon tile before the countdown drops the others into lava!",
          "In 2P mode, top half of a hex moves P2 or tap anywhere to hop directly!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val target = HEX_TILES[targetIdx]

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF450A0A))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = SuiteParkPrefs.kid1Name,
        leftValue = "$p1Score",
        leftColor = c1,
        centerTop = "ROUND $round/8",
        centerBottom = if (phase == 1) "LAVA DROP!!" else "${"%.1f".format(timer.coerceAtLeast(0f))}s",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER) SuiteParkPrefs.kid2Name else "TARGET",
        rightValue = if (mode == SuiteMode.TWO_PLAYER) "$p2Score" else target.name,
        rightColor = if (mode == SuiteMode.TWO_PLAYER) c2 else target.color,
        accentBorder = target.color,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      // Giant unmistakable color callout banner
      Box(
        Modifier
          .fillMaxWidth()
          .height(54.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(target.color)
          .border(3.dp, Color.White, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (phase == 1) "SAFE: ${target.name}!!" else "HOP ON: ${target.name}!",
          color = Color(0xFF0F172A),
          fontWeight = FontWeight.Black,
          fontSize = 22.sp,
        )
      }

      if (mode == SuiteMode.TWO_PLAYER) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(if (!activeTurnP2) c1 else c1.copy(alpha = 0.16f))
              .border(2.dp, c1, RoundedCornerShape(14.dp))
              .clickable { activeTurnP2 = false },
            contentAlignment = Alignment.Center,
          ) { Text("MOVING: ${SuiteParkPrefs.kid1Name}", color = if (!activeTurnP2) Color(0xFF0F172A) else Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp) }
          Box(
            Modifier
              .weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(if (activeTurnP2) c2 else c2.copy(alpha = 0.16f))
              .border(2.dp, c2, RoundedCornerShape(14.dp))
              .clickable { activeTurnP2 = true },
            contentAlignment = Alignment.Center,
          ) { Text("MOVING: ${SuiteParkPrefs.kid2Name}", color = if (activeTurnP2) Color(0xFF0F172A) else Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp) }
        }
      }

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .border(2.dp, Color(0xFFF97316).copy(alpha = 0.7f), RoundedCornerShape(22.dp))
          .pointerInput(screen, phase, activeTurnP2) {
            detectTapGestures { pos ->
              if (screen != MatchScreen.PLAYING || phase != 0) return@detectTapGestures
              val hit = HEX_TILES.indices.minByOrNull { idx ->
                val c = HEX_TILES[idx].normPos
                hypot(pos.x - c.x * size.width, pos.y - c.y * size.height)
              } ?: return@detectTapGestures
              if (mode == SuiteMode.TWO_PLAYER && activeTurnP2) {
                p2Tile = hit
                activeTurnP2 = false
              } else {
                p1Tile = hit
                if (mode == SuiteMode.TWO_PLAYER) activeTurnP2 = true
              }
              haptic.parkTick()
              SuiteJuiceAudio.playTap()
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          val w = size.width; val h = size.height
          // Glowing lava pit background
          drawRect(Brush.radialGradient(listOf(Color(0xFFEA580C), Color(0xFF991B1B), Color(0xFF450A0A)), Offset(w / 2f, h / 2f), maxOf(w, h) * 0.7f), Offset.Zero, size)
          val hexR = minOf(w, h) * 0.145f

          HEX_TILES.forEachIndexed { idx, tile ->
            val dropped = phase == 1 && idx != targetIdx
            if (!dropped) {
              val c = Offset(tile.normPos.x * w, tile.normPos.y * h)
              val path = Path().apply {
                for (k in 0 until 6) {
                  val ang = (k * 60.0 + 30.0) * PI / 180.0
                  val px = c.x + (cos(ang) * hexR).toFloat()
                  val py = c.y + (sin(ang) * hexR).toFloat()
                  if (k == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
              }
              drawPath(path, Color.Black.copy(alpha = 0.35f))
              drawPath(path, tile.color)
              drawPath(path, Color.White.copy(alpha = if (idx == targetIdx && phase == 1) 1f else 0.5f), style = Stroke(if (idx == targetIdx && phase == 1) 8f else 4f))

              if (p1Tile == idx) {
                drawCircle(c1, 20f, c + Offset(if (mode == SuiteMode.TWO_PLAYER && p2Tile == idx) -18f else 0f, 0f))
                drawCircle(Color.White, 20f, c + Offset(if (mode == SuiteMode.TWO_PLAYER && p2Tile == idx) -18f else 0f, 0f), style = Stroke(3.5f))
              }
              if (mode == SuiteMode.TWO_PLAYER && p2Tile == idx) {
                drawCircle(c2, 20f, c + Offset(if (p1Tile == idx) 18f else 0f, 0f))
                drawCircle(Color.White, 20f, c + Offset(if (p1Tile == idx) 18f else 0f, 0f), style = Stroke(3.5f))
              }
            }
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("HEX HEAT", Color(0xFFFACC15), Color(0xFF7C2D12), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.HEX_HEAT,
        headline = winnerText.ifEmpty { "GAME OVER!" },
        summary = "${SuiteParkPrefs.kid1Name} $p1Score" + if (mode == SuiteMode.TWO_PLAYER) " vs ${SuiteParkPrefs.kid2Name} $p2Score" else " PTS",
        accent = if (winnerIsP1 == false) c2 else Color(0xFFFACC15),
        bgColor = Color(0xFF7C2D12),
        primaryStatLabel = "BEST",
        primaryStatValue = "${maxOf(p1Score, p2Score)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
