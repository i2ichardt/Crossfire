package com.example.ui.fooskick

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fooskick.FoosKickEngine
import com.example.fooskick.FoosKickSnapshot
import com.example.model.FoosKickPaletteId
import com.example.model.FoosKickSettings
import com.example.model.FoosKickVariant
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun FoosKickArenaScreen(
  settings: FoosKickSettings,
  snapshot: FoosKickSnapshot,
  onPressRow: (isP1: Boolean, row: Int) -> Unit,
  onPressCol: (isP1: Boolean, col: Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val showRows = snapshot.variant != FoosKickVariant.END_LANES_COLS
  val showCols = snapshot.variant != FoosKickVariant.SIDE_RAIL_ROWS
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.cabinetBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 8.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Compact Top Scoreboard + Pause Strip
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.5.dp, pal.accentGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            "P1 ${snapshot.p1Score}",
            style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
            color = pal.p1Color,
          )
          Text("—", color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
          Text(
            "${snapshot.p2Score} $oppLabel",
            style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
            color = pal.p2Color,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
          Text(
            "FIRST TO ${snapshot.targetScore}",
            style = MonoTabularStyle.copy(fontSize = 10.sp),
            color = pal.accentGold,
          )
          Text(
            snapshot.goalBanner,
            style = MonoTabularStyle.copy(fontSize = 10.sp),
            color = Color.White,
            maxLines = 1,
          )
        }
        IconButton(
          onClick = onPauseClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("foos_kick_pause_btn"),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
        }
      }

      // Top Column Kicker Buttons (P2/CPU side)
      if (showCols) {
        ColumnButtonStrip(
          playerLabel = oppLabel,
          cooldowns = snapshot.p2ColCooldowns,
          accent = pal.p2Color,
          interactive = isTwoPlayer,
          rotated180 = isTwoPlayer,
          tagPrefix = "foos_p2_col",
          onClickCol = { c -> onPressCol(false, c) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = if (showRows) 54.dp else 8.dp),
        )
      }

      // Center Pitch flanked by Left Rail (P1 Row Buttons) & Right Rail (P2 Row Buttons)
      Row(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (showRows) {
          SideRailRowButtons(
            playerLabel = "P1",
            cooldowns = snapshot.p1RowCooldowns,
            accent = pal.p1Color,
            interactive = true,
            rotated180 = false,
            tagPrefix = "foos_p1_row",
            onClickRow = { r -> onPressRow(true, r) },
            modifier = Modifier.width(50.dp).fillMaxHeight(),
          )
        }

        // Tabletop Foosball Pocket Field
        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.Center,
        ) {
          FoosPitchCanvas(
            snapshot = snapshot,
            palette = pal,
            modifier = Modifier.fillMaxWidth().aspectRatio(FoosKickEngine.FIELD_W / FoosKickEngine.FIELD_H),
          )
        }

        if (showRows) {
          SideRailRowButtons(
            playerLabel = oppLabel,
            cooldowns = snapshot.p2RowCooldowns,
            accent = pal.p2Color,
            interactive = isTwoPlayer,
            rotated180 = isTwoPlayer,
            tagPrefix = "foos_p2_row",
            onClickRow = { r -> onPressRow(false, r) },
            modifier = Modifier.width(50.dp).fillMaxHeight(),
          )
        }
      }

      // Bottom Column Kicker Buttons (P1 side)
      if (showCols) {
        ColumnButtonStrip(
          playerLabel = "P1",
          cooldowns = snapshot.p1ColCooldowns,
          accent = pal.p1Color,
          interactive = true,
          rotated180 = false,
          tagPrefix = "foos_p1_col",
          onClickCol = { c -> onPressCol(true, c) },
          modifier = Modifier.fillMaxWidth().padding(horizontal = if (showRows) 54.dp else 8.dp),
        )
      }
    }
  }
}

@Composable
private fun SideRailRowButtons(
  playerLabel: String,
  cooldowns: List<Float>,
  accent: Color,
  interactive: Boolean,
  rotated180: Boolean,
  tagPrefix: String,
  onClickRow: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.graphicsLayer { rotationZ = if (rotated180) 180f else 0f },
    verticalArrangement = Arrangement.SpaceEvenly,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    for (displayIdx in 0 until FoosKickEngine.ROWS) {
      // If rotated 180deg, invert order so physical top-to-bottom still lines up with row 0..3
      val row = if (rotated180) FoosKickEngine.ROWS - 1 - displayIdx else displayIdx
      val cd = cooldowns.getOrElse(row) { 0f }
      val cooling = cd > 0f
      val bg = if (cooling) Color(0xFF1E293B) else accent.copy(alpha = 0.22f)
      val borderColor = if (cooling) Color(0xFF475569) else accent.copy(alpha = 0.78f)
      val txtColor = if (cooling) Color(0xFF64748B) else Color.White

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .then(
              if (interactive) Modifier.clickable { onClickRow(row) } else Modifier,
            )
            .minimumInteractiveComponentSize()
            .testTag("${tagPrefix}_$row"),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            "R${row + 1}",
            style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
            color = txtColor,
          )
          Text(
            if (cooling) "WAIT" else playerLabel,
            style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = txtColor,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
private fun ColumnButtonStrip(
  playerLabel: String,
  cooldowns: List<Float>,
  accent: Color,
  interactive: Boolean,
  rotated180: Boolean,
  tagPrefix: String,
  onClickCol: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colNames = listOf("COL A", "COL B", "COL C")
  Row(
    modifier = modifier.graphicsLayer { rotationZ = if (rotated180) 180f else 0f },
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    for (displayIdx in 0 until FoosKickEngine.COLS) {
      val col = if (rotated180) FoosKickEngine.COLS - 1 - displayIdx else displayIdx
      val cd = cooldowns.getOrElse(col) { 0f }
      val cooling = cd > 0f
      val bg = if (cooling) Color(0xFF1E293B) else accent.copy(alpha = 0.24f)
      val borderColor = if (cooling) Color(0xFF475569) else accent.copy(alpha = 0.80f)
      val txtColor = if (cooling) Color(0xFF64748B) else Color.White

      Box(
        modifier =
          Modifier
            .weight(1f)
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
            .then(
              if (interactive) Modifier.clickable { onClickCol(col) } else Modifier,
            )
            .minimumInteractiveComponentSize()
            .testTag("${tagPrefix}_$col"),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            colNames[col],
            style = ScoreboardDisplayStyle.copy(fontSize = 13.sp),
            color = txtColor,
          )
          Text(
            if (cooling) "WAIT" else playerLabel,
            style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = txtColor,
          )
        }
      }
    }
  }
}

@Composable
private fun FoosPitchCanvas(
  snapshot: FoosKickSnapshot,
  palette: FoosKickPaletteId,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val rowLabels = listOf("R1", "R2", "R3", "R4")
  val colLabels = listOf("A", "B", "C")

  Canvas(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .border(3.dp, palette.accentGold.copy(alpha = 0.72f), RoundedCornerShape(16.dp)),
  ) {
    val w = size.width
    val h = size.height
    val sx = w / FoosKickEngine.FIELD_W
    val sy = h / FoosKickEngine.FIELD_H

    // 1. Alternating mowed pitch stripes
    val stripeCount = 8
    val stripeH = h / stripeCount
    for (i in 0 until stripeCount) {
      drawRect(
        color = if (i % 2 == 0) palette.turfLight else palette.turfDark,
        topLeft = Offset(0f, i * stripeH),
        size = Size(w, stripeH + 1f),
      )
    }

    // 2. Crisp pitch lines: halfway line, center circle, penalty boxes, corner funnel arcs
    drawLine(
      color = palette.lineColor.copy(alpha = 0.45f),
      start = Offset(0f, h * 0.5f),
      end = Offset(w, h * 0.5f),
      strokeWidth = 2.5f,
    )
    drawCircle(
      color = palette.lineColor.copy(alpha = 0.42f),
      radius = w * 0.14f,
      center = Offset(w * 0.5f, h * 0.5f),
      style = Stroke(width = 2.5f),
    )

    // Top Goal Box (P2 goal defended, attacked by P1)
    val goalLeft = (0.50f - FoosKickEngine.GOAL_HALF_W) * sx
    val goalRight = (0.50f + FoosKickEngine.GOAL_HALF_W) * sx
    val goalW = goalRight - goalLeft
    drawRect(
      color = palette.p2Color.copy(alpha = 0.25f),
      topLeft = Offset(goalLeft, 0f),
      size = Size(goalW, FoosKickEngine.GOAL_DEPTH * sy),
    )
    drawRect(
      color = palette.p2Color,
      topLeft = Offset(goalLeft, 0f),
      size = Size(goalW, 8f),
    )
    // Corner bank rails (visualizing bevel slopes into goal/holes)
    drawLine(palette.accentGold.copy(alpha = 0.42f), Offset(0f, h * 0.10f), Offset(goalLeft, 0f), strokeWidth = 3f)
    drawLine(palette.accentGold.copy(alpha = 0.42f), Offset(w, h * 0.10f), Offset(goalRight, 0f), strokeWidth = 3f)

    // Bottom Goal Box (P1 goal defended, attacked by P2)
    drawRect(
      color = palette.p1Color.copy(alpha = 0.25f),
      topLeft = Offset(goalLeft, h - FoosKickEngine.GOAL_DEPTH * sy),
      size = Size(goalW, FoosKickEngine.GOAL_DEPTH * sy),
    )
    drawRect(
      color = palette.p1Color,
      topLeft = Offset(goalLeft, h - 8f),
      size = Size(goalW, 8f),
    )
    drawLine(palette.accentGold.copy(alpha = 0.42f), Offset(0f, h * 0.90f), Offset(goalLeft, h), strokeWidth = 3f)
    drawLine(palette.accentGold.copy(alpha = 0.42f), Offset(w, h * 0.90f), Offset(goalRight, h), strokeWidth = 3f)

    // Horizontal & Vertical Foosball Rod Guide Wires (neutral so players read the hole themselves)
    val rowYs = snapshot.pockets.map { it.y }.distinct()
    val colXs = snapshot.pockets.map { it.x }.distinct()
    if (snapshot.variant != com.example.model.FoosKickVariant.END_LANES_COLS) {
      rowYs.forEach { ry ->
        drawLine(
          color = Color.White.copy(alpha = 0.22f),
          start = Offset(0f, ry * sy),
          end = Offset(w, ry * sy),
          strokeWidth = 2.2f,
        )
      }
    }
    if (snapshot.variant != com.example.model.FoosKickVariant.SIDE_RAIL_ROWS) {
      colXs.forEach { cx ->
        drawLine(
          color = Color.White.copy(alpha = 0.16f),
          start = Offset(cx * sx, 0f),
          end = Offset(cx * sx, h),
          strokeWidth = 1.8f,
        )
      }
    }

    // 3. Recessed 4x3 Kicker Pockets with funnel bevels & plunger flash
    for (p in snapshot.pockets) {
      val px = p.x * sx
      val py = p.y * sy
      val pr = p.radius * sx
      val occupied = p.occupiedBallId != null

      // Outer contoured dimple bevel
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(palette.holeBg, Color.Black.copy(alpha = 0.4f), Color.Transparent),
          center = Offset(px, py),
          radius = pr * 1.45f,
        ),
        radius = pr * 1.45f,
        center = Offset(px, py),
      )

      // Dark pocket well
      drawCircle(color = palette.holeBg, radius = pr, center = Offset(px, py))

      // Inner spring plunger ring
      val ringColor =
        when {
          p.kickFlashTimer > 0f -> if (p.lastKickedByP1 == true) palette.p1Color else palette.p2Color
          occupied -> palette.accentGold
          else -> palette.lineColor.copy(alpha = 0.35f)
        }
      drawCircle(
        color = ringColor,
        radius = pr * (if (p.kickFlashTimer > 0f) 1.24f else 0.96f),
        center = Offset(px, py),
        style = Stroke(width = if (occupied || p.kickFlashTimer > 0f) 4.2f else 2f),
      )

      // Subtle coordinate tag inside empty pocket (e.g., R1·A)
      if (!occupied) {
        val code = "${rowLabels[p.row]}·${colLabels[p.col]}"
        val measured = textMeasurer.measure(
          code,
          style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.42f)),
        )
        drawText(
          measured,
          topLeft = Offset(px - measured.size.width * 0.5f, py - measured.size.height * 0.5f),
        )
      }
    }

    // 4. Rolling & Pocketed Soccer Balls
    for (b in snapshot.balls) {
      val bx = b.x * sx
      val by = b.y * sy
      val br = b.radius * sx
      val inPocket = b.pocketIndex != null

      // Contact shadow
      drawCircle(
        color = Color.Black.copy(alpha = if (inPocket) 0.55f else 0.38f),
        radius = br * 1.08f,
        center = Offset(bx + 2f, by + 4f),
      )

      // Crisp white sphere with highlight & color rim of last kicker
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8)),
          center = Offset(bx - br * 0.3f, by - br * 0.3f),
          radius = br * 1.3f,
        ),
        radius = br * (if (inPocket) 0.92f else 1.0f),
        center = Offset(bx, by),
      )

      // Spinning soccer seam pentagons
      rotate(degrees = b.spinDeg, pivot = Offset(bx, by)) {
        drawCircle(color = Color(0xFF0F172A), radius = br * 0.28f, center = Offset(bx, by))
        drawLine(Color(0xFF0F172A), Offset(bx - br * 0.6f, by), Offset(bx + br * 0.6f, by), strokeWidth = 2f, cap = StrokeCap.Round)
        drawLine(Color(0xFF0F172A), Offset(bx, by - br * 0.6f), Offset(bx, by + br * 0.6f), strokeWidth = 2f, cap = StrokeCap.Round)
      }

      if (inPocket) {
        drawCircle(
          color = palette.accentGold,
          radius = br * 1.08f,
          center = Offset(bx, by),
          style = Stroke(width = 3f),
        )
      }
    }
  }
}
