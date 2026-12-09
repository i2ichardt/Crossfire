package com.example.ui.snapmatch

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.SnapMatchPaletteId
import com.example.model.SnapMatchSettings
import com.example.snapmatch.SnapCard
import com.example.snapmatch.SnapIconKind
import com.example.snapmatch.SnapMatchSnapshot
import com.example.snapmatch.SnapPhase
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SnapMatchArenaScreen(
  settings: SnapMatchSettings,
  snapshot: SnapMatchSnapshot,
  onTapCard: (isP1: Boolean, index: Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isLive = snapshot.phase == SnapPhase.LIVE_HUNT

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 560.dp).padding(horizontal = 12.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top P2 / CPU Card Grid (rotated 180° in 2P Local)
      SnapDeckPanel(
        label = oppLabel,
        score = snapshot.p2Score,
        targetPoints = settings.targetPoints,
        streak = snapshot.p2Streak,
        lockTimer = snapshot.p2LockTimer,
        deck = snapshot.p2Deck,
        revealCards = isLive || snapshot.phase == SnapPhase.ROUND_CLAIMED,
        isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL && isLive && snapshot.p2LockTimer <= 0f,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        accent = pal.p2Color,
        palette = pal,
        showPause = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        onPauseClick = onPauseClick,
        tagPrefix = "snap_p2",
        onTapCard = { idx -> onTapCard(false, idx) },
        modifier = Modifier.weight(0.36f).fillMaxWidth(),
      )

      // Center Target Spotlight Image
      Row(
        modifier =
          Modifier
            .weight(0.28f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(pal.centerBg)
            .border(2.5.dp, pal.accentGold.copy(alpha = 0.78f), RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(0.28f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("ROUND ${snapshot.roundNumber}", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
          Text(
            text = if (snapshot.phase == SnapPhase.GET_READY) "WAIT..." else "MATCH!",
            style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
            color = pal.accentGold,
          )
          Text(
            text = snapshot.bannerText,
            style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }

        // Giant Center Reference Emblem
        Box(
          modifier =
            Modifier
              .weight(0.44f)
              .fillMaxHeight()
              .padding(4.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.08f))
              .border(3.dp, pal.accentGold, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          if (snapshot.phase == SnapPhase.GET_READY) {
            Text("?", style = ScoreboardDisplayStyle.copy(fontSize = 36.sp), color = pal.accentGold)
          } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
              drawSnapSymbol(snapshot.targetCard.icon, Color(snapshot.targetCard.tint.argb), 0f)
            }
          }
        }

        Column(modifier = Modifier.weight(0.28f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("$oppLabel ${snapshot.p2Score}", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.p2Color)
          Text("P1 ${snapshot.p1Score}", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.p1Color)
          if (snapshot.fastestSnapMs > 0) {
            Text("BEST ${snapshot.fastestSnapMs}ms", style = MonoTabularStyle.copy(fontSize = 10.sp), color = pal.accentGold)
          }
        }
      }

      // Bottom P1 Card Grid (always upright)
      SnapDeckPanel(
        label = "P1",
        score = snapshot.p1Score,
        targetPoints = settings.targetPoints,
        streak = snapshot.p1Streak,
        lockTimer = snapshot.p1LockTimer,
        deck = snapshot.p1Deck,
        revealCards = isLive || snapshot.phase == SnapPhase.ROUND_CLAIMED,
        isInteractive = isLive && snapshot.p1LockTimer <= 0f,
        rotated180 = false,
        accent = pal.p1Color,
        palette = pal,
        showPause = true,
        onPauseClick = onPauseClick,
        tagPrefix = "snap_p1",
        onTapCard = { idx -> onTapCard(true, idx) },
        modifier = Modifier.weight(0.36f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun SnapDeckPanel(
  label: String,
  score: Int,
  targetPoints: Int,
  streak: Int,
  lockTimer: Float,
  deck: List<SnapCard>,
  revealCards: Boolean,
  isInteractive: Boolean,
  rotated180: Boolean,
  accent: Color,
  palette: SnapMatchPaletteId,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  tagPrefix: String,
  onTapCard: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val locked = lockTimer > 0f
  Column(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(20.dp))
        .background(palette.cardBg)
        .border(2.dp, if (locked) Color(0xFFEF4444) else accent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
        .padding(10.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 16.sp), color = accent)
        Text("$score/$targetPoints", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
        if (streak > 1) {
          Text("${streak}x STREAK", style = MonoTabularStyle.copy(fontSize = 10.sp), color = palette.accentGold)
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (locked) {
          Text("LOCKED!", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color(0xFFEF4444))
        }
        if (showPause) {
          IconButton(onClick = onPauseClick, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
          }
        }
      }
    }

    val cols = 3
    val rows = if (deck.size > 6) 3 else 2
    Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      for (r in 0 until rows) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          for (c in 0 until cols) {
            val idx = r * cols + c
            val card = deck.getOrNull(idx)
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .fillMaxHeight()
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (locked) Color(0xFF3F1D2B) else Color.White.copy(alpha = 0.10f))
                  .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                  .testTag("${tagPrefix}_card_$idx")
                  .clickable(enabled = isInteractive && card != null) { onTapCard(idx) },
              contentAlignment = Alignment.Center,
            ) {
              if (card != null && revealCards) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                  drawSnapSymbol(card.icon, Color(card.tint.argb), card.rotationDeg)
                }
              } else {
                Text("?", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = Color.White.copy(alpha = 0.35f))
              }
            }
          }
        }
      }
    }
  }
}

fun DrawScope.drawSnapSymbol(kind: SnapIconKind, tint: Color, rotationDeg: Float) {
  val cx = size.width * 0.5f
  val cy = size.height * 0.5f
  val r = size.minDimension * 0.42f

  rotate(rotationDeg, pivot = Offset(cx, cy)) {
    when (kind) {
      SnapIconKind.STAR -> {
        val path = Path().apply {
          for (i in 0 until 10) {
            val rad = if (i % 2 == 0) r else r * 0.44f
            val a = (i * PI / 5.0 - PI / 2.0).toFloat()
            val px = cx + cos(a) * rad
            val py = cy + sin(a) * rad
            if (i == 0) moveTo(px, py) else lineTo(px, py)
          }
          close()
        }
        drawPath(path, tint)
      }
      SnapIconKind.HEART -> {
        val path = Path().apply {
          moveTo(cx, cy + r * 0.85f)
          cubicTo(cx - r * 1.15f, cy + r * 0.15f, cx - r * 0.95f, cy - r * 0.85f, cx, cy - r * 0.25f)
          cubicTo(cx + r * 0.95f, cy - r * 0.85f, cx + r * 1.15f, cy + r * 0.15f, cx, cy + r * 0.85f)
          close()
        }
        drawPath(path, tint)
      }
      SnapIconKind.DIAMOND -> {
        val path = Path().apply {
          moveTo(cx, cy - r)
          lineTo(cx + r * 0.78f, cy)
          lineTo(cx, cy + r)
          lineTo(cx - r * 0.78f, cy)
          close()
        }
        drawPath(path, tint)
      }
      SnapIconKind.BOLT -> {
        val path = Path().apply {
          moveTo(cx + r * 0.18f, cy - r)
          lineTo(cx - r * 0.52f, cy + r * 0.08f)
          lineTo(cx + r * 0.05f, cy + r * 0.08f)
          lineTo(cx - r * 0.22f, cy + r)
          lineTo(cx + r * 0.56f, cy - r * 0.10f)
          lineTo(cx - r * 0.02f, cy - r * 0.10f)
          close()
        }
        drawPath(path, tint)
      }
      SnapIconKind.CROWN -> {
        val path = Path().apply {
          moveTo(cx - r * 0.85f, cy + r * 0.58f)
          lineTo(cx - r * 0.90f, cy - r * 0.40f)
          lineTo(cx - r * 0.38f, cy + r * 0.05f)
          lineTo(cx, cy - r * 0.72f)
          lineTo(cx + r * 0.38f, cy + r * 0.05f)
          lineTo(cx + r * 0.90f, cy - r * 0.40f)
          lineTo(cx + r * 0.85f, cy + r * 0.58f)
          close()
        }
        drawPath(path, tint)
      }
      SnapIconKind.ROCKET -> {
        val body = Path().apply {
          moveTo(cx, cy - r)
          lineTo(cx + r * 0.42f, cy - r * 0.2f)
          lineTo(cx + r * 0.36f, cy + r * 0.62f)
          lineTo(cx - r * 0.36f, cy + r * 0.62f)
          lineTo(cx - r * 0.42f, cy - r * 0.2f)
          close()
        }
        drawPath(body, tint)
        drawCircle(Color.White, r * 0.18f, Offset(cx, cy - r * 0.12f))
        drawLine(Color(0xFFFACC15), Offset(cx - r * 0.15f, cy + r * 0.66f), Offset(cx, cy + r * 1.02f), 4.dp.toPx(), StrokeCap.Round)
        drawLine(Color(0xFFFACC15), Offset(cx + r * 0.15f, cy + r * 0.66f), Offset(cx, cy + r * 1.02f), 4.dp.toPx(), StrokeCap.Round)
      }
      SnapIconKind.MOON -> {
        drawCircle(tint, r * 0.82f, Offset(cx, cy))
        drawCircle(Color(0xFF0F172A), r * 0.68f, Offset(cx + r * 0.35f, cy - r * 0.20f))
      }
      SnapIconKind.SUN -> {
        drawCircle(tint, r * 0.48f, Offset(cx, cy))
        for (i in 0 until 8) {
          val a = (i * PI / 4.0).toFloat()
          drawLine(
            tint,
            Offset(cx + cos(a) * r * 0.64f, cy + sin(a) * r * 0.64f),
            Offset(cx + cos(a) * r * 0.96f, cy + sin(a) * r * 0.96f),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
      SnapIconKind.SHIELD -> {
        val path = Path().apply {
          moveTo(cx - r * 0.72f, cy - r * 0.72f)
          lineTo(cx + r * 0.72f, cy - r * 0.72f)
          lineTo(cx + r * 0.72f, cy + r * 0.05f)
          lineTo(cx, cy + r * 0.92f)
          lineTo(cx - r * 0.72f, cy + r * 0.05f)
          close()
        }
        drawPath(path, tint)
        drawLine(Color.White.copy(alpha = 0.65f), Offset(cx, cy - r * 0.5f), Offset(cx, cy + r * 0.65f), 2.5.dp.toPx())
      }
      SnapIconKind.ANCHOR -> {
        drawCircle(tint, r * 0.22f, Offset(cx, cy - r * 0.62f), style = Stroke(3.dp.toPx()))
        drawLine(tint, Offset(cx, cy - r * 0.40f), Offset(cx, cy + r * 0.78f), 3.5.dp.toPx(), StrokeCap.Round)
        drawLine(tint, Offset(cx - r * 0.48f, cy - r * 0.16f), Offset(cx + r * 0.48f, cy - r * 0.16f), 3.5.dp.toPx(), StrokeCap.Round)
        drawArc(tint, startAngle = 15f, sweepAngle = 150f, useCenter = false, topLeft = Offset(cx - r * 0.72f, cy - r * 0.10f), size = Size(r * 1.44f, r * 0.95f), style = Stroke(3.5.dp.toPx(), cap = StrokeCap.Round))
      }
      SnapIconKind.TREFOIL -> {
        drawCircle(tint, r * 0.36f, Offset(cx, cy - r * 0.42f))
        drawCircle(tint, r * 0.36f, Offset(cx - r * 0.42f, cy + r * 0.24f))
        drawCircle(tint, r * 0.36f, Offset(cx + r * 0.42f, cy + r * 0.24f))
        drawLine(tint, Offset(cx, cy + r * 0.25f), Offset(cx, cy + r * 0.85f), 3.5.dp.toPx(), StrokeCap.Round)
      }
      SnapIconKind.HOURGLASS -> {
        val path = Path().apply {
          moveTo(cx - r * 0.65f, cy - r * 0.78f)
          lineTo(cx + r * 0.65f, cy - r * 0.78f)
          lineTo(cx - r * 0.65f, cy + r * 0.78f)
          lineTo(cx + r * 0.65f, cy + r * 0.78f)
          close()
        }
        drawPath(path, tint, style = Stroke(3.dp.toPx(), join = StrokeJoin.Round))
        drawLine(tint, Offset(cx - r * 0.72f, cy - r * 0.80f), Offset(cx + r * 0.72f, cy - r * 0.80f), 4.dp.toPx(), StrokeCap.Round)
        drawLine(tint, Offset(cx - r * 0.72f, cy + r * 0.80f), Offset(cx + r * 0.72f, cy + r * 0.80f), 4.dp.toPx(), StrokeCap.Round)
      }
    }
  }
}
