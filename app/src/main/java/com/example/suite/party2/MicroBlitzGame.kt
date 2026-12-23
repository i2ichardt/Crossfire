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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Groups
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.suite.tilt.rememberTiltReading
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

private enum class MicroKind(val shout: String, val accent: Color) {
  MASH_PUMP("PUMP IT!!", Color(0xFFF43F5E)),
  STOP_NEEDLE("STOP ON GREEN!", Color(0xFF4ADE80)),
  SWAT_FLY("SWAT THE FLY!", Color(0xFFFACC15)),
  CATCH_TOAST("CATCH TOAST!", Color(0xFFF97316)),
  TILT_FLAT("HOLD IT FLAT!", Color(0xFF38BDF8)),
  DONT_TAP("DON'T TAP!", Color(0xFFA855F7)),
  POP_BUBBLES("POP ALL 3!", Color(0xFFF472B6)),
  TAP_GREEN("TAP GREEN!", Color(0xFF22C55E)),
}

@Composable
fun MicroBlitzGameHost(onBackToPicker: () -> Unit) {
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var hearts by remember { mutableIntStateOf(4) }
  var score by remember { mutableIntStateOf(0) }
  var cleared by remember { mutableIntStateOf(0) }
  var speedMult by remember { mutableFloatStateOf(1f) }
  var phase by remember { mutableIntStateOf(0) } // 0=SHOUT, 1=PLAY, 2=RESULT
  var timer by remember { mutableFloatStateOf(1f) }
  var maxTime by remember { mutableFloatStateOf(4.2f) }
  var curKind by remember { mutableStateOf(MicroKind.MASH_PUMP) }
  var wonThis by remember { mutableStateOf(false) }

  // Per-microgame state
  var progress by remember { mutableIntStateOf(0) }
  var needlePos by remember { mutableFloatStateOf(0f) }
  var needleDir by remember { mutableFloatStateOf(1f) }
  var targetPos by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
  var bubbles by remember { mutableStateOf(listOf<Offset>()) }
  var greenIdx by remember { mutableIntStateOf(0) }
  var toastY by remember { mutableFloatStateOf(0f) }

  val tilt = rememberTiltReading(active = screen == MatchScreen.PLAYING && curKind == MicroKind.TILT_FLAT)
  val c1 = Color(0xFFFACC15)
  val c2 = Color(0xFFF43F5E)
  val bg = Color(0xFF1E1B4B)

  fun nextMicro() {
    curKind = MicroKind.entries[Random.nextInt(MicroKind.entries.size)]
    if (curKind == MicroKind.TILT_FLAT && !tilt.available) {
      curKind = MicroKind.MASH_PUMP
    }
    speedMult = (1f + (cleared / 4) * 0.18f).coerceAtMost(2.2f)
    maxTime = (4.4f / speedMult).coerceAtLeast(2.1f)
    phase = 0
    timer = 0.85f
    wonThis = curKind == MicroKind.DONT_TAP // win by surviving if you don't tap!
    progress = 0
    needlePos = 0f
    needleDir = 1f
    targetPos = Offset(0.22f + Random.nextFloat() * 0.56f, 0.25f + Random.nextFloat() * 0.50f)
    bubbles = listOf(Offset(0.28f, 0.35f), Offset(0.72f, 0.42f), Offset(0.48f, 0.72f))
    greenIdx = Random.nextInt(4)
    toastY = 0f
    if (curKind == MicroKind.TILT_FLAT) tilt.calibrateCenter()
    SuiteJuiceAudio.playTick()
  }

  fun start(m: SuiteMode) {
    mode = m
    hearts = 4
    score = 0
    cleared = 0
    speedMult = 1f
    nextMicro()
    screen = MatchScreen.PLAYING
  }

  fun resolveMicro(win: Boolean) {
    if (phase != 1) return
    wonThis = win
    phase = 2
    timer = 0.85f
    if (win) {
      cleared++
      score += (100 * speedMult).toInt()
      SuiteJuiceAudio.playScore()
      haptic.parkTick()
    } else {
      hearts--
      ParkHaptics.wallBump(context)
      SuiteJuiceAudio.playMiss()
    }
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timer -= dt
    if (phase == 1) {
      when (curKind) {
        MicroKind.STOP_NEEDLE -> {
          needlePos += needleDir * (1.25f * speedMult) * dt
          if (needlePos >= 1f) { needlePos = 1f; needleDir = -1f }
          if (needlePos <= 0f) { needlePos = 0f; needleDir = 1f }
        }
        MicroKind.SWAT_FLY -> {
          targetPos = Offset(
            (targetPos.x + (Random.nextFloat() - 0.5f) * 0.35f * dt).coerceIn(0.14f, 0.86f),
            (targetPos.y + (Random.nextFloat() - 0.5f) * 0.35f * dt).coerceIn(0.18f, 0.82f),
          )
        }
        MicroKind.CATCH_TOAST -> {
          toastY = (toastY + 0.36f * speedMult * dt).coerceAtMost(1f)
        }
        MicroKind.TILT_FLAT -> {
          if (abs(tilt.x) > 0.45f || abs(tilt.y) > 0.45f) {
            resolveMicro(false)
          } else {
            wonThis = true
          }
        }
        else -> Unit
      }
    }

    if (timer <= 0f) {
      when (phase) {
        0 -> {
          phase = 1
          timer = maxTime
        }
        1 -> {
          resolveMicro(wonThis)
        }
        else -> {
          if (hearts <= 0) {
            screen = MatchScreen.VICTORY
            ParkHaptics.successChime(context)
            SuiteStatsStore.recordMatch(ArcadeGame.MICRO_BLITZ, true, false, true, score, modeTag = mode.shortLabel, detail = "$cleared MICRO")
          } else {
            nextMicro()
          }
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
      game = ArcadeGame.MICRO_BLITZ,
      title = "5-SEC BLITZ",
      subtitle = "Rapid-Fire Microgame Gauntlet · Speeds Up Every 4 Wins!",
      bgTop = bg,
      bgBottom = Color(0xFF881337),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P PASS RELAY", "Hand the phone back & forth every 5 seconds — don't drop a heart!", "START BLITZ", c2, Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO GAUNTLET", "Beat rapid-fire silly tasks including tilt balance dares before the fuse pops!", "PLAY SOLO", c1, Icons.Filled.Bolt),
        ),
      rules =
        listOf(
          "Every round throws a random 4-second mini-dare at you — watch the giant shouted command!",
          "Watch the shrinking bomb fuse bar at the bottom before time explodes.",
          "Every 4 wins triggers SPEED UP! Survive with 4 hearts as long as possible!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val fuseFrac = if (phase == 1) (timer / maxTime).coerceIn(0f, 1f) else 1f

  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF090D1F))))
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SuiteArenaHudBar(
        leftLabel = "SCORE",
        leftValue = "$score",
        leftColor = c1,
        centerTop = "CLEARED $cleared",
        centerBottom = "SPEED ×${"%.1f".format(speedMult)}",
        rightLabel = "LIVES",
        rightValue = "❤".repeat(hearts.coerceAtLeast(0)),
        rightColor = c2,
        accentBorder = curKind.accent,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      // Giant shout banner
      Box(
        Modifier
          .fillMaxWidth()
          .height(58.dp)
          .clip(RoundedCornerShape(18.dp))
          .background(if (phase == 2) (if (wonThis) Color(0xFF4ADE80) else Color(0xFFEF4444)) else curKind.accent)
          .border(3.dp, Color.White, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = when {
            phase == 2 && wonThis -> "★ NICE! +${(100 * speedMult).toInt()}"
            phase == 2 -> "BOOM! LOST A HEART!"
            cleared > 0 && cleared % 4 == 0 && phase == 0 -> "SPEED UP! ${curKind.shout}"
            else -> curKind.shout
          },
          color = Color(0xFF0F172A),
          fontWeight = FontWeight.Black,
          fontSize = 21.sp,
          textAlign = TextAlign.Center,
        )
      }

      // Active Microgame Arena
      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(Color(0xFF0F172A))
          .border(2.5.dp, curKind.accent.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
          .pointerInput(phase, curKind, bubbles) {
            detectTapGestures { pos ->
              if (phase != 1) return@detectTapGestures
              when (curKind) {
                MicroKind.DONT_TAP -> resolveMicro(false)
                MicroKind.SWAT_FLY -> {
                  if (hypot(pos.x - targetPos.x * size.width, pos.y - targetPos.y * size.height) < 110f) resolveMicro(true)
                }
                MicroKind.POP_BUBBLES -> {
                  val remain = bubbles.filter { hypot(pos.x - it.x * size.width, pos.y - it.y * size.height) >= 100f }
                  if (remain.size != bubbles.size) {
                    bubbles = remain
                    haptic.parkTick(); SuiteJuiceAudio.playTap()
                    if (bubbles.isEmpty()) resolveMicro(true)
                  }
                }
                MicroKind.CATCH_TOAST -> {
                  if (toastY in 0.45f..0.92f) resolveMicro(true) else resolveMicro(false)
                }
                else -> Unit
              }
            }
          },
        contentAlignment = Alignment.Center,
      ) {
        when (curKind) {
          MicroKind.MASH_PUMP -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
              Text("$progress / 6", color = Color.White, fontWeight = FontWeight.Black, fontSize = 34.sp)
              Box(
                Modifier
                  .size(150.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFF43F5E))
                  .border(4.dp, Color.White, CircleShape)
                  .clickable(enabled = phase == 1) {
                    progress++
                    haptic.parkTick(); SuiteJuiceAudio.playTap()
                    if (progress >= 6) resolveMicro(true)
                  },
                contentAlignment = Alignment.Center,
              ) { Text("MASH!", color = Color.White, fontWeight = FontWeight.Black, fontSize = 26.sp) }
            }
          }
          MicroKind.STOP_NEEDLE -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(20.dp)) {
              Canvas(Modifier.fillMaxWidth().height(80.dp)) {
                drawRoundRect(Color(0xFF334155), Offset.Zero, size, CornerRadius(24f))
                drawRoundRect(Color(0xFF4ADE80), Offset(size.width * 0.36f, 0f), Size(size.width * 0.28f, size.height), CornerRadius(14f))
                drawLine(Color.White, Offset(needlePos * size.width, -10f), Offset(needlePos * size.width, size.height + 10f), 12f, StrokeCap.Round)
              }
              Box(
                Modifier
                  .fillMaxWidth()
                  .height(64.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .background(Color(0xFF4ADE80))
                  .clickable(enabled = phase == 1) { resolveMicro(needlePos in 0.34f..0.66f) },
                contentAlignment = Alignment.Center,
              ) { Text("STOP!", color = Color(0xFF052E16), fontWeight = FontWeight.Black, fontSize = 22.sp) }
            }
          }
          MicroKind.SWAT_FLY -> {
            Canvas(Modifier.fillMaxSize()) {
              val p = Offset(targetPos.x * size.width, targetPos.y * size.height)
              drawOval(Color.White.copy(alpha = 0.7f), p + Offset(-40f, -24f), Size(36f, 22f))
              drawOval(Color.White.copy(alpha = 0.7f), p + Offset(4f, -24f), Size(36f, 22f))
              drawCircle(Color(0xFF0F172A), 26f, p)
              drawCircle(Color(0xFFFACC15), 26f, p, style = Stroke(5f))
              drawCircle(Color(0xFFEF4444), 6f, p + Offset(-9f, -6f))
              drawCircle(Color(0xFFEF4444), 6f, p + Offset(9f, -6f))
            }
          }
          MicroKind.CATCH_TOAST -> {
            Canvas(Modifier.fillMaxSize()) {
              val ty = size.height * (0.12f + toastY * 0.66f)
              drawRoundRect(Color(0xFF4ADE80).copy(alpha = 0.25f), Offset(20f, size.height * 0.56f), Size(size.width - 40f, size.height * 0.32f), CornerRadius(18f))
              drawRoundRect(Color(0xFFF59E0B), Offset(size.width / 2f - 64f, ty), Size(128f, 96f), CornerRadius(24f))
              drawRoundRect(Color(0xFFFEF3C7), Offset(size.width / 2f - 50f, ty + 14f), Size(100f, 68f), CornerRadius(16f))
            }
            Text("TAP WHEN IN GREEN!", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp))
          }
          MicroKind.POP_BUBBLES -> {
            Canvas(Modifier.fillMaxSize()) {
              bubbles.forEach { b ->
                val p = Offset(b.x * size.width, b.y * size.height)
                drawCircle(Color(0xFFF472B6).copy(alpha = 0.4f), 58f, p)
                drawCircle(Color(0xFFF472B6), 54f, p, style = Stroke(5f))
                drawCircle(Color.White.copy(alpha = 0.65f), 14f, p - Offset(18f, 18f))
              }
            }
          }
          MicroKind.TAP_GREEN -> {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              for (r in 0..1) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  for (c in 0..1) {
                    val idx = r * 2 + c
                    val isGreen = idx == greenIdx
                    Box(
                      Modifier
                        .weight(1f)
                        .height(110.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (isGreen) Color(0xFF22C55E) else Color(0xFFEF4444))
                        .border(3.dp, Color.White, RoundedCornerShape(22.dp))
                        .clickable(enabled = phase == 1) { resolveMicro(isGreen) },
                    )
                  }
                }
              }
            }
          }
          MicroKind.TILT_FLAT -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("KEEP PHONE FLAT!", color = Color(0xFF38BDF8), fontWeight = FontWeight.Black, fontSize = 24.sp)
              Text("Tilt X: ${"%.2f".format(tilt.x)} · Y: ${"%.2f".format(tilt.y)}", color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
          MicroKind.DONT_TAP -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text("✋", fontSize = 72.sp)
              Text("HANDS OFF THE SCREEN!", color = Color(0xFFE9D5FF), fontWeight = FontWeight.Black, fontSize = 22.sp)
            }
          }
        }
      }

      // Iconic shrinking bomb fuse bar at bottom!
      Box(
        Modifier
          .fillMaxWidth()
          .height(22.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(Color(0xFF1E293B))
          .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
      ) {
        Box(
          Modifier
            .fillMaxWidth(fuseFrac)
            .height(22.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (fuseFrac < 0.35f) Color(0xFFEF4444) else Color(0xFFFACC15)),
        )
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("5-SEC BLITZ", c1, Color(0xFF881337), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.MICRO_BLITZ,
        headline = "BOOM! GAME OVER",
        summary = "Cleared $cleared rapid-fire microgames!",
        accent = c1,
        bgColor = Color(0xFF881337),
        primaryStatLabel = "SCORE",
        primaryStatValue = "$score",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
