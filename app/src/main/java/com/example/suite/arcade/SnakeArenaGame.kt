package com.example.suite.arcade

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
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
import kotlin.math.abs
import kotlin.random.Random

private const val SNAKE_COLS = 20
private const val SNAKE_ROWS = 26

private data class SnakePt(val x: Int, val y: Int)

private class SnakeArenaState(val mode: SuiteMode) {
  var p1 = mutableListOf<SnakePt>()
  var p2 = mutableListOf<SnakePt>()
  var p1Dir = 0 // 0=U, 1=R, 2=D, 3=L
  var p2Dir = 2
  var p1NextDir = 0
  var p2NextDir = 2
  var p1Score = 0
  var p2Score = 0
  var apple = SnakePt(10, 12)
  var goldApple: SnakePt? = null
  var goldTimer = 0f
  val portalA = SnakePt(2, 13)
  val portalB = SnakePt(SNAKE_COLS - 3, 13)
  var accum = 0f
  var speedBoostTimer = 0f

  init {
    reset()
  }

  fun reset() {
    p1 = mutableListOf(SnakePt(10, 20), SnakePt(10, 21), SnakePt(10, 22))
    p1Dir = 0
    p1NextDir = 0
    p1Score = 0
    if (mode != SuiteMode.SOLO) {
      p2 = mutableListOf(SnakePt(10, 5), SnakePt(10, 4), SnakePt(10, 3))
      p2Dir = 2
      p2NextDir = 2
    } else {
      p2.clear()
    }
    p2Score = 0
    goldApple = null
    goldTimer = 0f
    speedBoostTimer = 0f
    accum = 0f
    spawnApple()
  }

  private fun dx(d: Int) = when (d) { 1 -> 1; 3 -> -1; else -> 0 }
  private fun dy(d: Int) = when (d) { 0 -> -1; 2 -> 1; else -> 0 }

  fun queueP1(dir: Int) {
    if ((dir + 2) % 4 != p1Dir) p1NextDir = dir
  }

  fun queueP2(dir: Int) {
    if ((dir + 2) % 4 != p2Dir) p2NextDir = dir
  }

  private fun isOccupied(pt: SnakePt): Boolean =
    pt in p1 || pt in p2 || pt == portalA || pt == portalB

  private fun spawnApple() {
    repeat(80) {
      val cand = SnakePt(Random.nextInt(1, SNAKE_COLS - 1), Random.nextInt(1, SNAKE_ROWS - 1))
      if (!isOccupied(cand) && cand != goldApple) {
        apple = cand
        return
      }
    }
  }

  private fun maybeSpawnGold() {
    if (goldApple != null || Random.nextFloat() > 0.25f) return
    repeat(40) {
      val cand = SnakePt(Random.nextInt(1, SNAKE_COLS - 1), Random.nextInt(1, SNAKE_ROWS - 1))
      if (!isOccupied(cand) && cand != apple) {
        goldApple = cand
        goldTimer = 8f
        return
      }
    }
  }

  private fun warp(pt: SnakePt): SnakePt =
    when (pt) {
      portalA -> SnakePt(portalB.x - 1, portalB.y)
      portalB -> SnakePt(portalA.x + 1, portalA.y)
      else -> pt
    }

  private fun chooseCpuDir(): Int {
    val head = p2.first()
    val candidates = listOf(p2Dir, (p2Dir + 1) % 4, (p2Dir + 3) % 4)
    val safe =
      candidates.filter { d ->
        val n = warp(SnakePt(head.x + dx(d), head.y + dy(d)))
        n.x in 0 until SNAKE_COLS && n.y in 0 until SNAKE_ROWS && n !in p1 && n !in p2.dropLast(1)
      }
    if (safe.isEmpty()) return p2Dir
    val target = goldApple ?: apple
    return safe.minByOrNull { d ->
      val n = warp(SnakePt(head.x + dx(d), head.y + dy(d)))
      abs(n.x - target.x) + abs(n.y - target.y)
    } ?: safe.first()
  }

  // Returns: 0=ongoing, 1=p1 wins, 2=p2 wins, 3=draw/solo over
  fun stepTick(): Int {
    p1Dir = p1NextDir
    val raw1 = SnakePt(p1.first().x + dx(p1Dir), p1.first().y + dy(p1Dir))
    val n1 = warp(raw1)
    var p1Dead = n1.x !in 0 until SNAKE_COLS || n1.y !in 0 until SNAKE_ROWS || n1 in p1.dropLast(1)

    var p2Dead = false
    var n2: SnakePt? = null
    if (mode != SuiteMode.SOLO) {
      p2Dir = if (mode == SuiteMode.CPU) chooseCpuDir() else p2NextDir
      n2 = warp(SnakePt(p2.first().x + dx(p2Dir), p2.first().y + dy(p2Dir)))
      p2Dead = n2.x !in 0 until SNAKE_COLS || n2.y !in 0 until SNAKE_ROWS || n2 in p2.dropLast(1)
      if (n1 == n2) {
        p1Dead = true
        p2Dead = true
      } else {
        if (n1 in p2.dropLast(1)) p1Dead = true
        if (n2 in p1.dropLast(1)) p2Dead = true
      }
    }

    if (mode == SuiteMode.SOLO) {
      if (p1Dead) return 3
    } else {
      if (p1Dead && p2Dead) return 3
      if (p1Dead) return 2
      if (p2Dead) return 1
    }

    p1.add(0, n1)
    if (n1 == apple) {
      p1Score += 10
      spawnApple()
      maybeSpawnGold()
    } else if (goldApple == n1) {
      p1Score += 35
      goldApple = null
      speedBoostTimer = 4f
    } else {
      p1.removeAt(p1.lastIndex)
    }

    if (n2 != null) {
      p2.add(0, n2)
      if (n2 == apple) {
        p2Score += 10
        spawnApple()
        maybeSpawnGold()
      } else if (goldApple == n2) {
        p2Score += 35
        goldApple = null
      } else {
        p2.removeAt(p2.lastIndex)
      }
    }
    return 0
  }
}

@Composable
fun SnakeArenaGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var state by remember { mutableStateOf(SnakeArenaState(SuiteMode.SOLO)) }
  var tick by remember { mutableIntStateOf(0) }
  var winnerIsP1 by remember { mutableStateOf<Boolean?>(null) }

  val c1 = Color(0xFF22C55E)
  val c2 = Color(0xFFF97316)
  val bg = Color(0xFF04120C)

  fun start(m: SuiteMode) {
    mode = m
    state = SnakeArenaState(m)
    winnerIsP1 = null
    screen = MatchScreen.PLAYING
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    if (state.goldApple != null) {
      state.goldTimer -= dt
      if (state.goldTimer <= 0f) state.goldApple = null
    }
    if (state.speedBoostTimer > 0f) state.speedBoostTimer -= dt
    state.accum += dt
    val step = if (state.speedBoostTimer > 0f) 0.11f else 0.145f
    if (state.accum >= step) {
      state.accum -= step
      val res = state.stepTick()
      tick++
      if (res != 0) {
        val p1Win =
          when {
            mode == SuiteMode.SOLO -> null
            res == 1 -> true
            res == 2 -> false
            else -> state.p1Score >= state.p2Score
          }
        winnerIsP1 = p1Win
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.SNAKE_ARENA,
          winnerIsP1 = p1Win,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = mode == SuiteMode.SOLO,
          p1Score = state.p1Score,
          p2Score = state.p2Score,
          modeTag = mode.shortLabel,
          detail = "LEN ${state.p1.size}",
        )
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
      game = ArcadeGame.SNAKE_ARENA,
      title = "SNAKE ARENA",
      subtitle = "Warp Portals · Golden Apples · Head-to-Head Battle",
      bgTop = bg,
      bgBottom = Color(0xFF0A241A),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO ENDLESS", "Chase golden apples & jump through neon warp portals.", "PLAY SOLO", c1, Icons.Filled.Person),
          SuiteModeOption(SuiteMode.CPU, "1P VS CPU", "Cut off the rival viper & outscore the smart AI.", "PLAY VS CPU", Color(0xFF38BDF8), Icons.Filled.SportsEsports),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P BATTLE", "Simultaneous tabletop duel — trap your rival or eat more apples.", "PLAY 2P DUEL", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Swipe on the arena or tap the turn buttons to steer your snake.",
          "Red apples add +10 pts and grow your tail. Gold apples give +35 pts & turbo speed!",
          "Enter either purple portal on the sides to warp straight across the arena.",
          "In 2P or vs CPU, crashing into any wall or rival tail loses immediately.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (mode == SuiteMode.TWO_PLAYER) {
        Row(
          Modifier.fillMaxWidth().height(50.dp).graphicsLayer { rotationZ = 180f },
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SnakePadButton("◀", c2, Modifier.weight(1f)) { state.queueP2((state.p2Dir + 1) % 4) }
          SnakePadButton("▶", c2, Modifier.weight(1f)) { state.queueP2((state.p2Dir + 3) % 4) }
        }
      }

      SuiteArenaHudBar(
        leftLabel = "P1",
        leftValue = "${state.p1Score}",
        leftColor = c1,
        centerTop = "LEN ${state.p1.size}",
        centerBottom = if (state.speedBoostTimer > 0f) "TURBO!" else "PORTAL ARENA",
        rightLabel = if (mode == SuiteMode.SOLO) "GOLD" else if (mode == SuiteMode.TWO_PLAYER) "P2" else "CPU",
        rightValue = if (mode == SuiteMode.SOLO) "${state.goldApple?.let { "${state.goldTimer.toInt()}s" } ?: "--"}" else "${state.p2Score}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF030B08))
          .border(2.dp, c1.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
          .pointerInput(screen) {
            detectDragGestures { _, drag ->
              if (abs(drag.x) > abs(drag.y)) {
                if (drag.x > 10f) state.queueP1(1) else if (drag.x < -10f) state.queueP1(3)
              } else {
                if (drag.y > 10f) state.queueP1(2) else if (drag.y < -10f) state.queueP1(0)
              }
            }
          },
      ) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val cw = size.width / SNAKE_COLS
          val ch = size.height / SNAKE_ROWS
          for (y in 0 until SNAKE_ROWS) for (x in 0 until SNAKE_COLS) {
            drawRect(
              if ((x + y) % 2 == 0) Color(0xFF064E3B) else Color(0xFF065F46),
              Offset(x * cw, y * ch),
              Size(cw + 1f, ch + 1f),
            )
          }
          // Portals
          listOf(state.portalA, state.portalB).forEach { p ->
            val center = Offset((p.x + 0.5f) * cw, (p.y + 0.5f) * ch)
            drawCircle(Color(0xFFA855F7).copy(alpha = 0.42f), cw * 0.72f, center)
            drawCircle(Color(0xFFE9D5FF), cw * 0.46f, center, style = Stroke(3.5f))
            drawCircle(Color.White, cw * 0.16f, center)
          }
          // Shiny red apple with leaf
          val ac = Offset((state.apple.x + 0.5f) * cw, (state.apple.y + 0.5f) * ch)
          val ar = minOf(cw, ch) * 0.42f
          with(com.example.suite.SuiteArtKit) { drawGlossyOrb(ac, ar, Color(0xFFEF4444)) }
          drawOval(Color(0xFF4ADE80), Offset(ac.x, ac.y - ar * 1.15f), Size(ar * 0.6f, ar * 0.35f))
          // Gold star apple
          state.goldApple?.let { g ->
            val center = Offset((g.x + 0.5f) * cw, (g.y + 0.5f) * ch)
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.38f), minOf(cw, ch) * 0.68f, center)
            with(com.example.suite.SuiteArtKit) { drawArcadeStar(center, minOf(cw, ch) * 0.48f, Color(0xFFFEF08A)) }
          }
          // P1 Snake
          state.p1.forEachIndexed { i, pt ->
            val col = if (i == 0) Color(0xFF86EFAC) else c1.copy(alpha = (1f - i * 0.015f).coerceAtLeast(0.6f))
            drawRoundRect(col, Offset(pt.x * cw + 1.5f, pt.y * ch + 1.5f), Size((cw - 3f).coerceAtLeast(2f), (ch - 3f).coerceAtLeast(2f)), CornerRadius(7f, 7f))
            if (i == 0) {
              drawCircle(Color(0xFF0F172A), 3f, Offset((pt.x + 0.32f) * cw, (pt.y + 0.36f) * ch))
              drawCircle(Color(0xFF0F172A), 3f, Offset((pt.x + 0.68f) * cw, (pt.y + 0.36f) * ch))
            }
          }
          // P2 Snake
          state.p2.forEachIndexed { i, pt ->
            val col = if (i == 0) Color(0xFFFDBA74) else c2.copy(alpha = (1f - i * 0.015f).coerceAtLeast(0.6f))
            drawRoundRect(col, Offset(pt.x * cw + 1.5f, pt.y * ch + 1.5f), Size((cw - 3f).coerceAtLeast(2f), (ch - 3f).coerceAtLeast(2f)), CornerRadius(7f, 7f))
            if (i == 0) {
              drawCircle(Color(0xFF0F172A), 3f, Offset((pt.x + 0.32f) * cw, (pt.y + 0.36f) * ch))
              drawCircle(Color(0xFF0F172A), 3f, Offset((pt.x + 0.68f) * cw, (pt.y + 0.36f) * ch))
            }
          }
        }
      }

      Row(Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SnakePadButton("◀ LEFT", c1, Modifier.weight(1f).testTag("snake_left")) { state.queueP1((state.p1Dir + 3) % 4) }
        SnakePadButton("RIGHT ▶", c1, Modifier.weight(1f).testTag("snake_right")) { state.queueP1((state.p1Dir + 1) % 4) }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("SNAKE ARENA", c1, Color(0xFF0A241A), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      val headline =
        when {
          mode == SuiteMode.SOLO -> "RUN OVER"
          winnerIsP1 == true -> "PLAYER 1 WINS!"
          mode == SuiteMode.TWO_PLAYER -> "PLAYER 2 WINS!"
          else -> "CPU WINS!"
        }
      SuiteResultOverlay(
        game = ArcadeGame.SNAKE_ARENA,
        headline = headline,
        summary = if (mode == SuiteMode.SOLO) "Snake length ${state.p1.size}" else "Score ${state.p1Score} – ${state.p2Score}",
        accent = if (winnerIsP1 == false) c2 else c1,
        bgColor = Color(0xFF0A241A),
        primaryStatLabel = "BEST SCORE",
        primaryStatValue = "${maxOf(state.p1Score, state.p2Score)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}

@Composable
private fun SnakePadButton(label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
  Box(
    modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(14.dp))
      .background(color.copy(alpha = 0.2f))
      .border(1.8.dp, color, RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
  }
}
