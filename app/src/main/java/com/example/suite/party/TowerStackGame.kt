package com.example.suite.party

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.Text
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

private data class StackSlab(val left: Float, val right: Float, val color: Color)

private val STACK_COLORS =
  listOf(
    Color(0xFF00E5FF), Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC084FC),
    Color(0xFFF472B6), Color(0xFFFF4D6D), Color(0xFFFB923C), Color(0xFFFACC15), Color(0xFF34D399),
  )

private class TowerStackState {
  val slabs = ArrayList<StackSlab>()
  var moverLeft = 0.25f
  var moverWidth = 0.50f
  var moverDir = 1f
  var speed = 0.62f
  var perfectStreak = 0
  var banner = "TAP ANYWHERE TO DROP"
  var activePlayer = 1
  var p1Height = 0

  init {
    slabs.add(StackSlab(0.25f, 0.75f, STACK_COLORS[0]))
  }

  fun step(dt: Float) {
    moverLeft += moverDir * speed * dt
    if (moverLeft <= 0.03f) { moverLeft = 0.03f; moverDir = 1f }
    if (moverLeft + moverWidth >= 0.97f) { moverLeft = 0.97f - moverWidth; moverDir = -1f }
  }

  // Returns true if game over (missed completely)
  fun drop(isCoop: Boolean): Boolean {
    val top = slabs.last()
    val newL = maxOf(top.left, moverLeft)
    val newR = minOf(top.right, moverLeft + moverWidth)
    val overlap = newR - newL
    if (overlap <= 0.015f) return true

    val diff = abs(moverLeft - top.left)
    val placed =
      if (diff <= 0.025f) {
        perfectStreak++
        banner = "PERFECT ×$perfectStreak!"
        val grow = if (perfectStreak >= 3) 0.02f else 0f
        StackSlab((top.left - grow).coerceAtLeast(0.08f), (top.right + grow).coerceAtMost(0.92f), STACK_COLORS[slabs.size % STACK_COLORS.size])
      } else {
        perfectStreak = 0
        banner = if (isCoop) "P${if (slabs.size % 2 == 1) 2 else 1}'S TURN TO DROP!" else "SLICED! KEEP STACKING"
        StackSlab(newL, newR, STACK_COLORS[slabs.size % STACK_COLORS.size])
      }
    slabs.add(placed)
    moverWidth = placed.right - placed.left
    moverLeft = if (moverDir > 0f) 0.05f else (0.95f - moverWidth)
    speed = (0.62f + slabs.size * 0.022f).coerceAtMost(1.38f)
    return false
  }
}

@Composable
fun TowerStackGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.COOP) }
  var state by remember { mutableStateOf(TowerStackState()) }
  var tick by remember { mutableIntStateOf(0) }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFF472B6)
  val bg = Color(0xFF0A1026)

  fun start(m: SuiteMode) {
    mode = m; state = TowerStackState(); screen = MatchScreen.PLAYING
  }

  fun onTapDrop() {
    if (screen != MatchScreen.PLAYING) return
    val missed = state.drop(isCoop = mode == SuiteMode.COOP)
    if (missed) {
      val height = state.slabs.size - 1
      if (mode == SuiteMode.TWO_PLAYER && state.activePlayer == 1) {
        val h1 = height
        state = TowerStackState().apply { activePlayer = 2; p1Height = h1; banner = "PLAYER 2: BEAT $h1 FLOORS!" }
      } else {
        val best = if (mode == SuiteMode.TWO_PLAYER) maxOf(state.p1Height, height) else height
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.TOWER_STACK,
          winnerIsP1 = if (mode == SuiteMode.TWO_PLAYER) state.p1Height >= height else true,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = mode != SuiteMode.TWO_PLAYER,
          p1Score = best,
          p2Score = if (mode == SuiteMode.TWO_PLAYER) height else 0,
          modeTag = mode.shortLabel,
          detail = "$best floors",
        )
      }
    }
    tick++
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    state.step(dt)
    tick++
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
      game = ArcadeGame.TOWER_STACK,
      title = "TOWER STACK",
      subtitle = "Drop, Slice Overhangs & Chase Perfect Streaks",
      bgTop = bg,
      bgBottom = Color(0xFF1A1440),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.COOP, "2P CO-OP MEGA TOWER", "Alternate drops together to build the tallest skyscraper!", "PLAY CO-OP", Color(0xFF34D399), Icons.Filled.Groups),
          SuiteModeOption(SuiteMode.SOLO, "SOLO HIGH SCORE", "How high can you stack before missing the ledge?", "PLAY SOLO", c1, Icons.Filled.Layers),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P TURN RACE", "Take turns building — tallest tower wins!", "PLAY 2P", c2, Icons.Filled.EmojiEvents),
        ),
      rules =
        listOf(
          "Tap anywhere on the screen to drop the sliding block onto the tower.",
          "Any overhang gets sliced off, making the next block narrower.",
          "Hit 3 PERFECT aligned drops in a row to grow your block wider again!",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val floors = state.slabs.size - 1
  Box(
    Modifier
      .fillMaxSize()
      .background(Brush.verticalGradient(listOf(bg, Color(0xFF1B143D))))
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .clickable { onTapDrop() },
  ) {
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SuiteArenaHudBar(
        leftLabel = "FLOORS",
        leftValue = "$floors",
        leftColor = c1,
        centerTop = state.banner,
        centerBottom = if (state.perfectStreak > 0) "STREAK ×${state.perfectStreak}" else "TAP TO DROP",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER && state.activePlayer == 2) "P1" else "BEST",
        rightValue = if (mode == SuiteMode.TWO_PLAYER && state.activePlayer == 2) "${state.p1Height}" else "${maxOf(floors, SuiteStatsStore.statsOf(ArcadeGame.TOWER_STACK).highScore)}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(20.dp)).border(1.5.dp, c1.copy(alpha = 0.4f), RoundedCornerShape(20.dp))) {
        Canvas(Modifier.fillMaxSize()) {
          @Suppress("UNUSED_EXPRESSION") tick
          val w = size.width; val h = size.height
          // Twilight sky gradient + faint stars
          drawRect(
            Brush.verticalGradient(listOf(Color(0xFF0B102E), Color(0xFF1E1B4B), Color(0xFF312E81))),
            Offset.Zero,
            size,
          )
          for (i in 0 until 18) {
            val sx = ((i * 97 + 31) % 100) / 100f * w
            val sy = ((i * 53 + 17) % 62) / 100f * h
            drawCircle(Color.White.copy(alpha = 0.25f + (i % 3) * 0.16f), 2f + (i % 2) * 1.5f, Offset(sx, sy))
          }
          // Subtle city skyline silhouette at bottom
          val bldgCols = listOf(0.04f to 0.18f, 0.16f to 0.28f, 0.72f to 0.24f, 0.85f to 0.32f)
          bldgCols.forEach { (bx, bh) ->
            drawRect(Color(0xFF090D24).copy(alpha = 0.65f), Offset(w * bx, h * (1f - bh)), Size(w * 0.11f, h * bh))
          }
          val slabH = 38f
          val visible = state.slabs.takeLast(14)
          val baseY = h - 46f
          // Soft drop pedestal
          drawRoundRect(Color(0xFF0F172A), Offset(w * 0.12f, baseY + slabH - 4f), Size(w * 0.76f, 20f), CornerRadius(8f))
          // Subtle vertical alignment guide under active mover
          val top = state.slabs.last()
          drawRect(
            Color.White.copy(alpha = 0.08f),
            Offset(top.left * w, 0f),
            Size((top.right - top.left) * w, baseY),
          )
          visible.forEachIndexed { idx, s ->
            val y = baseY - idx * slabH
            val rectW = (s.right - s.left) * w
            // Drop shadow
            drawRoundRect(Color.Black.copy(alpha = 0.32f), Offset(s.left * w + 3f, y + 5f), Size(rectW, slabH - 4f), CornerRadius(8f, 8f))
            // Glossy gradient body
            drawRoundRect(
              Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), s.color, s.color.copy(alpha = 0.82f)), startY = y, endY = y + slabH),
              Offset(s.left * w, y),
              Size(rectW, slabH - 4f),
              CornerRadius(8f, 8f),
            )
            // Specular top bevel
            drawRoundRect(Color.White.copy(alpha = 0.42f), Offset(s.left * w + 5f, y + 3f), Size((rectW - 10f).coerceAtLeast(2f), 7f), CornerRadius(4f, 4f))
            // Crisp bottom rim
            drawRoundRect(Color.Black.copy(alpha = 0.24f), Offset(s.left * w + 2f, y + slabH - 9f), Size((rectW - 4f).coerceAtLeast(2f), 4f), CornerRadius(2f, 2f))
          }
          // Active sliding block with neon glow + crane hook line
          val moveY = baseY - visible.size * slabH - 14f
          val mCol = STACK_COLORS[state.slabs.size % STACK_COLORS.size]
          val mw = state.moverWidth * w
          val mx = state.moverLeft * w
          drawLine(Color.White.copy(alpha = 0.32f), Offset(mx + mw / 2f, 0f), Offset(mx + mw / 2f, moveY), 3f)
          drawRoundRect(mCol.copy(alpha = 0.30f), Offset(mx - 6f, moveY - 4f), Size(mw + 12f, slabH + 4f), CornerRadius(12f, 12f))
          drawRoundRect(
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.48f), mCol, mCol.copy(alpha = 0.9f)), startY = moveY, endY = moveY + slabH),
            Offset(mx, moveY),
            Size(mw, slabH - 4f),
            CornerRadius(8f, 8f),
          )
          drawRoundRect(Color.White.copy(alpha = 0.68f), Offset(mx + 5f, moveY + 3f), Size((mw - 10f).coerceAtLeast(2f), 7f), CornerRadius(4f, 4f))
        }
        Text(
          text = "TAP TO DROP",
          color = Color.White.copy(alpha = 0.35f),
          fontWeight = FontWeight.Black,
          fontSize = 12.sp,
          modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
        )
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("TOWER STACK", c1, Color(0xFF1A1440), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      SuiteResultOverlay(
        game = ArcadeGame.TOWER_STACK,
        headline = if (mode == SuiteMode.TWO_PLAYER) (if (state.p1Height >= floors) "PLAYER 1 WINS!" else "PLAYER 2 WINS!") else "TOWER TOPPLED!",
        summary = if (mode == SuiteMode.TWO_PLAYER) "P1 ${state.p1Height} vs P2 $floors floors" else "Stacked $floors floors high!",
        accent = c1,
        bgColor = Color(0xFF1A1440),
        primaryStatLabel = "HEIGHT",
        primaryStatValue = "${if (mode == SuiteMode.TWO_PLAYER) maxOf(state.p1Height, floors) else floors}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
