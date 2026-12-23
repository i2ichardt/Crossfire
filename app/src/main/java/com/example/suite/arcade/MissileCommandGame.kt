package com.example.suite.arcade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import kotlin.math.hypot
import kotlin.random.Random

private class EnemyRocket(val startX: Float, var x: Float, var y: Float, val tx: Float, val ty: Float, val speed: Float)
private class Interceptor(val sx: Float, val sy: Float, var x: Float, var y: Float, val tx: Float, val ty: Float, val speed: Float, val isP1: Boolean)
private class Blast(val x: Float, val y: Float, var r: Float = 0.01f, val maxR: Float = 0.095f, var expanding: Boolean = true, val isP1: Boolean = true)

private class MissileCommandState(val coop: Boolean) {
  val cityAlive = BooleanArray(6) { true }
  val cityX = floatArrayOf(0.14f, 0.25f, 0.36f, 0.64f, 0.75f, 0.86f)
  val enemies = mutableListOf<EnemyRocket>()
  val interceptors = mutableListOf<Interceptor>()
  val blasts = mutableListOf<Blast>()
  var ammoLeft = 24
  var wave = 1
  var score = 0
  var toSpawn = 10
  var spawnTimer = 0.4f

  fun fireAt(tx: Float, ty: Float) {
    if (ammoLeft <= 0 || ty > 0.86f) return
    ammoLeft--
    val sx = if (tx < 0.5f) 0.07f else 0.93f
    interceptors.add(Interceptor(sx, 0.90f, sx, 0.90f, tx, ty.coerceAtMost(0.84f), 1.45f, tx < 0.5f))
  }

  // Returns true on game over
  fun step(dt: Float): Boolean {
    if (toSpawn > 0) {
      spawnTimer -= dt
      if (spawnTimer <= 0f) {
        toSpawn--
        val aliveTargets = cityX.indices.filter { cityAlive[it] }
        val targetX = if (aliveTargets.isNotEmpty()) cityX[aliveTargets.random()] else Random.nextFloat() * 0.8f + 0.1f
        val sx = Random.nextFloat() * 0.9f + 0.05f
        val speed = (0.14f + wave * 0.025f).coerceAtMost(0.38f)
        enemies.add(EnemyRocket(sx, sx, 0f, targetX, 0.92f, speed))
        spawnTimer = (1.15f - wave * 0.08f).coerceAtLeast(0.38f)
      }
    }

    // Move enemies
    val eIter = enemies.iterator()
    while (eIter.hasNext()) {
      val e = eIter.next()
      val dx = e.tx - e.x
      val dy = e.ty - e.y
      val d = hypot(dx, dy).coerceAtLeast(0.0001f)
      e.x += (dx / d) * e.speed * dt
      e.y += (dy / d) * e.speed * dt
      if (e.y >= e.ty) {
        val hitCity = cityX.indices.minByOrNull { kotlin.math.abs(cityX[it] - e.tx) }
        if (hitCity != null && kotlin.math.abs(cityX[hitCity] - e.tx) < 0.06f) {
          cityAlive[hitCity] = false
        }
        blasts.add(Blast(e.tx, e.ty, maxR = 0.055f, isP1 = false))
        eIter.remove()
      }
    }

    // Move interceptors
    val iIter = interceptors.iterator()
    while (iIter.hasNext()) {
      val m = iIter.next()
      val dx = m.tx - m.x
      val dy = m.ty - m.y
      val d = hypot(dx, dy)
      if (d < m.speed * dt + 0.01f) {
        blasts.add(Blast(m.tx, m.ty, isP1 = m.isP1))
        iIter.remove()
      } else {
        m.x += (dx / d) * m.speed * dt
        m.y += (dy / d) * m.speed * dt
      }
    }

    // Expand / shrink blasts & destroy enemies
    val bIter = blasts.iterator()
    while (bIter.hasNext()) {
      val b = bIter.next()
      if (b.expanding) {
        b.r += 0.24f * dt
        if (b.r >= b.maxR) b.expanding = false
      } else {
        b.r -= 0.19f * dt
        if (b.r <= 0.004f) {
          bIter.remove()
          continue
        }
      }
      val check = enemies.iterator()
      while (check.hasNext()) {
        val e = check.next()
        if (hypot(e.x - b.x, e.y - b.y) <= b.r + 0.012f) {
          score += 50 * wave
          blasts.add(Blast(e.x, e.y, maxR = 0.072f, isP1 = true))
          check.remove()
        }
      }
    }

    if (cityAlive.none { it }) return true

    if (toSpawn == 0 && enemies.isEmpty() && interceptors.isEmpty() && blasts.isEmpty()) {
      score += cityAlive.count { it } * 150 + ammoLeft * 10
      wave++
      ammoLeft = if (coop) 34 else 24 + wave * 2
      toSpawn = 9 + wave * 3
      spawnTimer = 0.7f
    }
    return false
  }
}

@Composable
fun MissileCommandGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var state by remember { mutableStateOf(MissileCommandState(false)) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFF97316)
  val bg = Color(0xFF070A16)

  fun start(m: SuiteMode) {
    mode = m
    state = MissileCommandState(m == SuiteMode.COOP)
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    val over = state.step(dt)
    tick++
    if (over) {
      screen = MatchScreen.VICTORY
      SuiteStatsStore.recordMatch(
        game = ArcadeGame.MISSILE_COMMAND,
        winnerIsP1 = null,
        isTwoPlayer = false,
        isSoloOrCoop = true,
        p1Score = state.score,
        modeTag = mode.shortLabel,
        detail = "WAVE ${state.wave}",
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
      game = ArcadeGame.MISSILE_COMMAND,
      title = "MISSILE COMMAND",
      subtitle = "City Sky Defense · Chain-Reaction Interceptors",
      bgTop = bg,
      bgBottom = Color(0xFF171333),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO DEFENSE", "Protect all 6 skyline domes from incoming meteor waves.", "PLAY SOLO", c1, Icons.Filled.Person),
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP SKY", "Share the screen! One player covers West, one covers East.", "PLAY CO-OP", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Tap anywhere in the night sky to fire a glowing interceptor missile.",
          "Detonations trigger expanding shockwaves that chain-destroy nearby threats.",
          "Surviving cities and leftover ammo award bonus points each wave.",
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
        leftColor = c1,
        centerTop = "WAVE ${state.wave}",
        centerBottom = "CITIES ${state.cityAlive.count { it }}/6",
        rightLabel = "AMMO",
        rightValue = "${state.ammoLeft}",
        rightColor = Color(0xFFFACC15),
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .border(2.dp, c1.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
          .pointerInput(screen) {
            detectTapGestures { pos ->
              if (screen == MatchScreen.PLAYING) {
                state.fireAt(pos.x / size.width, pos.y / size.height)
              }
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width
          val h = size.height
          drawRect(Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF1E1B4B))))
          // Star field
          for (i in 0 until 24) {
            drawCircle(Color.White.copy(alpha = 0.28f + (i % 4) * 0.16f), 1.8f + (i % 3), Offset(((i * 79) % 97) / 97f * w, ((i * 53) % 72) / 100f * h))
          }
          // Ground ridge
          drawRect(Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A))), Offset(0f, h * 0.91f), Size(w, h * 0.09f))
          // Defense silos
          with(com.example.suite.SuiteArtKit) {
            drawGlossyOrb(Offset(w * 0.07f, h * 0.91f), w * 0.036f, c1)
            drawGlossyOrb(Offset(w * 0.93f, h * 0.91f), w * 0.036f, c1)
          }
          // Cities with glowing windows
          state.cityX.forEachIndexed { idx, cx ->
            val bx = cx * w
            if (state.cityAlive[idx]) {
              drawRect(Color(0xFF10B981), Offset(bx - 22f, h * 0.875f), Size(16f, h * 0.04f))
              drawRect(Color(0xFF34D399), Offset(bx - 6f, h * 0.848f), Size(14f, h * 0.068f))
              drawRect(Color(0xFF059669), Offset(bx + 8f, h * 0.868f), Size(14f, h * 0.048f))
              drawRect(Color(0xFFFEF08A), Offset(bx - 2f, h * 0.858f), Size(6f, 6f))
              drawRect(Color(0xFFFEF08A), Offset(bx - 16f, h * 0.885f), Size(5f, 5f))
            } else {
              drawRect(Color(0xFF475569), Offset(bx - 18f, h * 0.902f), Size(36f, h * 0.014f))
            }
          }
          // Enemy rockets
          state.enemies.forEach { e ->
            drawLine(c2.copy(alpha = 0.3f), Offset(e.startX * w, 0f), Offset(e.x * w, e.y * h), 8f)
            drawLine(c2.copy(alpha = 0.9f), Offset(e.startX * w, 0f), Offset(e.x * w, e.y * h), 3.5f)
            drawCircle(Color(0xFFFDE047), 7f, Offset(e.x * w, e.y * h))
          }
          // Interceptors
          state.interceptors.forEach { m ->
            val col = if (m.isP1) c1 else Color(0xFFA855F7)
            drawLine(col.copy(alpha = 0.85f), Offset(m.sx * w, m.sy * h), Offset(m.x * w, m.y * h), 3.5f)
            drawCircle(Color.White, 5.5f, Offset(m.x * w, m.y * h))
            drawCircle(col, 10f, Offset(m.tx * w, m.ty * h), style = Stroke(2.5f))
          }
          // Radial fiery explosions
          state.blasts.forEach { b ->
            val col = if (b.isP1) Color(0xFF38BDF8) else Color(0xFFEF4444)
            val rad = (b.r * w).coerceAtLeast(1f)
            val ctr = Offset(b.x * w, b.y * h)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFFACC15).copy(alpha = 0.85f), col.copy(alpha = 0.55f), Color.Transparent), ctr, rad), rad, ctr)
          }
        }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("MISSILE COMMAND", c1, Color(0xFF171333), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.MISSILE_COMMAND,
        headline = "SKYLINE FALLEN",
        summary = "Reached Wave ${state.wave}",
        accent = c2,
        bgColor = Color(0xFF171333),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "${state.score}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
