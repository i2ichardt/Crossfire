package com.example.ui.frogger

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.frogger.FrogSnapshot
import com.example.frogger.FroggerEngine
import com.example.frogger.FroggerLaneKind
import com.example.frogger.FroggerSnapshot
import com.example.frogger.VehicleKind
import com.example.model.FroggerPaletteId
import com.example.model.FroggerSettings
import com.example.model.GameMode
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.abs

@Composable
fun FroggerArenaScreen(
  settings: FroggerSettings,
  snapshot: FroggerSnapshot,
  onHop: (isP1: Boolean, dx: Int, dy: Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.grassBg, pal.roadAsphalt)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top Opponent HUD + D-Pad (rotated 180° in 2P Face-Off so arrows match P2's perspective!)
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (isTwoPlayer) {
          FroggerDPad(
            accent = pal.p2Frog,
            tagPrefix = "frogger_p2",
            onLeft = { onHop(false, 1, 0) }, // Rotated 180°: P2's left is grid +col
            onRight = { onHop(false, -1, 0) }, // Rotated 180°: P2's right is grid -col
            onUp = { onHop(false, 0, 1) }, // Forward away from P2 is +row toward row 12
            onDown = { onHop(false, 0, -1) },
          )
        }
        FroggerPlayerHud(
          label = oppLabel,
          scored = snapshot.p2Scored,
          target = snapshot.targetFrogs,
          accent = pal.p2Frog,
          gold = pal.padGold,
          onPauseClick = if (!isTwoPlayer) onPauseClick else null,
        )
      }

      if (isTwoPlayer) {
        FroggerCenterBar(snapshot = snapshot, palette = pal, onPauseClick = onPauseClick)
      }

      // Shared Symmetric River & Road Crossing Grid
      FroggerBoardCanvas(
        snapshot = snapshot,
        palette = pal,
        allowSwipeP1 = !isTwoPlayer,
        onSwipeHop = { dx, dy -> onHop(true, dx, dy) },
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )

      // Bottom P1 HUD + D-Pad
      FroggerPlayerHud(
        label = "P1",
        scored = snapshot.p1Scored,
        target = snapshot.targetFrogs,
        accent = pal.p1Frog,
        gold = pal.padGold,
        onPauseClick = null,
      )
      FroggerDPad(
        accent = pal.p1Frog,
        tagPrefix = "frogger_p1",
        onLeft = { onHop(true, -1, 0) },
        onRight = { onHop(true, 1, 0) },
        onUp = { onHop(true, 0, -1) },
        onDown = { onHop(true, 0, 1) },
      )
    }
  }
}

@Composable
private fun FroggerPlayerHud(
  label: String,
  scored: Int,
  target: Int,
  accent: Color,
  gold: Color,
  onPauseClick: (() -> Unit)?,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.50f))
        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("$label · $scored / $target FROGS", style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = accent)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
      val pips = (0 until target).joinToString(" ") { idx -> if (idx < scored) "●" else "○" }
      Text(pips, style = MonoTabularStyle.copy(fontSize = 13.sp), color = gold)
      if (onPauseClick != null) {
        RetroArtToggleChip(accent = gold)
        IconButton(
          onClick = onPauseClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("frogger_pause_btn"),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause Hop Rivals", tint = Color.White)
        }
      }
    }
  }
}

@Composable
private fun FroggerCenterBar(
  snapshot: FroggerSnapshot,
  palette: FroggerPaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color.Black.copy(alpha = 0.58f))
        .border(1.dp, palette.padGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
        .padding(horizontal = 10.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      snapshot.statusBanner,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = palette.padGold,
      maxLines = 1,
      modifier = Modifier.weight(1f),
    )
    RetroArtToggleChip(accent = palette.padGold)
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("frogger_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Hop Rivals", tint = Color.White)
    }
  }
}

@Composable
private fun FroggerDPad(
  accent: Color,
  tagPrefix: String,
  onLeft: () -> Unit,
  onRight: () -> Unit,
  onUp: () -> Unit,
  onDown: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().height(54.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Button(
      onClick = onLeft,
      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B), contentColor = accent),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.weight(1f).height(54.dp).minimumInteractiveComponentSize().testTag("${tagPrefix}_left"),
    ) {
      Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Hop Left")
    }
    Button(
      onClick = onDown,
      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B), contentColor = accent),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.weight(1f).height(54.dp).minimumInteractiveComponentSize().testTag("${tagPrefix}_down"),
    ) {
      Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Hop Back")
    }
    Button(
      onClick = onUp,
      colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.weight(1.4f).height(54.dp).minimumInteractiveComponentSize().testTag("${tagPrefix}_up"),
    ) {
      Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Hop Forward")
    }
    Button(
      onClick = onRight,
      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B), contentColor = accent),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.weight(1f).height(54.dp).minimumInteractiveComponentSize().testTag("${tagPrefix}_right"),
    ) {
      Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Hop Right")
    }
  }
}

@Composable
private fun FroggerBoardCanvas(
  snapshot: FroggerSnapshot,
  palette: FroggerPaletteId,
  allowSwipeP1: Boolean,
  onSwipeHop: (dx: Int, dy: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var dragAccum by remember { mutableStateOf(Offset.Zero) }
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .border(2.dp, palette.padGold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
        .then(
          if (allowSwipeP1) {
            Modifier.pointerInput(Unit) {
              detectDragGestures(
                onDragStart = { dragAccum = Offset.Zero },
                onDrag = { change, dragAmount ->
                  change.consume()
                  dragAccum += dragAmount
                  val threshold = 42f
                  if (abs(dragAccum.x) > threshold || abs(dragAccum.y) > threshold) {
                    if (abs(dragAccum.x) > abs(dragAccum.y)) {
                      onSwipeHop(if (dragAccum.x > 0f) 1 else -1, 0)
                    } else {
                      onSwipeHop(0, if (dragAccum.y > 0f) 1 else -1)
                    }
                    dragAccum = Offset.Zero
                  }
                },
              )
            }
          } else {
            Modifier
          },
        )
        .testTag("frogger_board_canvas"),
  ) {
    Canvas(Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val cellW = w / FroggerEngine.COLS
      val cellH = h / FroggerEngine.ROWS
      val laneDash = PathEffect.dashPathEffect(floatArrayOf(14f, 14f), 0f)

      // Draw row backgrounds
      for (row in 0 until FroggerEngine.ROWS) {
        val col =
          when (FroggerEngine.ROW_KINDS[row]) {
            FroggerLaneKind.GOAL_P1 -> palette.riverBlue.copy(alpha = 0.85f)
            FroggerLaneKind.SAFE_BANK -> palette.grassBg
            FroggerLaneKind.RIVER_LOGS -> palette.riverBlue
            FroggerLaneKind.HIGHWAY -> palette.roadAsphalt
          }
        drawRect(col, Offset(0f, row * cellH), Size(w, cellH + 0.5f))
        if (FroggerEngine.ROW_KINDS[row] == FroggerLaneKind.HIGHWAY && row in listOf(4, 7)) {
          drawLine(
            color = Color(0xFFFACC15).copy(alpha = 0.55f),
            start = Offset(0f, (row + 1) * cellH),
            end = Offset(w, (row + 1) * cellH),
            strokeWidth = 2.5f,
            pathEffect = laneDash,
          )
        }
      }

      // Goal Lily Pads on Row 0 (for P1) and Row 12 (for P2)
      snapshot.p1GoalPads.forEach { pad ->
        drawLilyPad(pad.col, row = 0, cellW, cellH, filled = pad.filled, frogColor = palette.p1Frog, gold = palette.padGold)
      }
      snapshot.p2GoalPads.forEach { pad ->
        drawLilyPad(pad.col, row = FroggerEngine.ROWS - 1, cellW, cellH, filled = pad.filled, frogColor = palette.p2Frog, gold = palette.padGold)
      }

      // Moving Logs & Highway Vehicles
      snapshot.movers.forEach { m ->
        val left = m.x * cellW
        val top = m.row * cellH + cellH * 0.14f
        val mw = m.width * cellW
        val mh = cellH * 0.72f
        if (m.isLog) {
          drawRoundRect(palette.logWood, Offset(left, top), Size(mw, mh), CornerRadius(mh * 0.38f, mh * 0.38f))
          drawRoundRect(Color(0xFFFDE68A).copy(alpha = 0.35f), Offset(left + 4f, top + 3f), Size(mw - 8f, mh * 0.28f), CornerRadius(6f, 6f))
        } else {
          val bodyCol =
            when (m.vehicleKind) {
              VehicleKind.TRUCK -> Color(0xFFE2E8F0)
              VehicleKind.RACER -> Color(0xFFEF4444)
              VehicleKind.SPORT_CAR -> Color(0xFFF97316)
            }
          drawRoundRect(bodyCol, Offset(left, top), Size(mw, mh), CornerRadius(mh * 0.25f, mh * 0.25f))
          val cabX = if (m.vx > 0f) left + mw * 0.65f else left + mw * 0.12f
          drawRoundRect(Color(0xFF0F172A), Offset(cabX, top + mh * 0.18f), Size(mw * 0.22f, mh * 0.64f), CornerRadius(4f, 4f))
        }
      }

      // Draw P1 & P2 Frogs
      drawFrogSprite(snapshot.p2Frog, cellW, cellH, palette.p2Frog, isP1 = false, artStyle = artStyle, sprites = sprites)
      drawFrogSprite(snapshot.p1Frog, cellW, cellH, palette.p1Frog, isP1 = true, artStyle = artStyle, sprites = sprites)
    }
  }
}

private fun DrawScope.drawLilyPad(
  col: Int,
  row: Int,
  cellW: Float,
  cellH: Float,
  filled: Boolean,
  frogColor: Color,
  gold: Color,
) {
  val cx = (col + 0.5f) * cellW
  val cy = (row + 0.5f) * cellH
  val r = minOf(cellW, cellH) * 0.38f
  drawCircle(Color(0xFF16A34A), r, Offset(cx, cy))
  drawCircle(gold.copy(alpha = 0.75f), r, Offset(cx, cy), style = Stroke(2.2f))
  if (filled) {
    drawCircle(frogColor, r * 0.68f, Offset(cx, cy))
    drawCircle(Color.White, r * 0.22f, Offset(cx, cy))
  }
}

private fun DrawScope.drawFrogSprite(
  frog: FrogSnapshot,
  cellW: Float,
  cellH: Float,
  color: Color,
  isP1: Boolean,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val alpha = if (frog.aliveRespawnTimer > 0f) 0.38f else 1f
  val cx = (frog.x + 0.5f) * cellW
  val cy = (frog.row + 0.5f) * cellH
  val hopping = frog.hopAnimTimer > 0f

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val bmp = sprites.frog(artStyle, isP1)
    val baseSize = minOf(cellW, cellH) * 0.92f
    val rotDeg = if (frog.facingUp) 0f else 180f
    // Dynamic leap stretch & shadow drop when hopping!
    val sx = if (hopping) 0.88f else 1.0f
    val sy = if (hopping) 1.24f else 1.0f
    val liftY = if (hopping) -baseSize * 0.10f else 0f
    drawOval(
      color = Color.Black.copy(alpha = (if (hopping) 0.24f else 0.34f) * alpha),
      topLeft = Offset(cx - baseSize * 0.34f, cy + baseSize * 0.22f),
      size = Size(baseSize * 0.68f, baseSize * 0.20f),
    )
    drawCrispSpriteCentered(
      bitmap = bmp,
      center = Offset(cx, cy + liftY),
      widthPx = baseSize,
      heightPx = baseSize,
      rotationDegrees = rotDeg,
      scaleX = sx,
      scaleY = sy,
      alpha = alpha,
    )
    return
  }

  val scale = if (hopping) 1.18f else 1f
  val r = minOf(cellW, cellH) * 0.34f * scale
  val dir = if (frog.facingUp) -1f else 1f

  // Hind legs
  drawCircle(color.copy(alpha = 0.85f * alpha), r * 0.42f, Offset(cx - r * 0.75f, cy - dir * r * 0.45f))
  drawCircle(color.copy(alpha = 0.85f * alpha), r * 0.42f, Offset(cx + r * 0.75f, cy - dir * r * 0.45f))
  // Frog body
  drawCircle(color.copy(alpha = alpha), r, Offset(cx, cy))
  drawCircle(Color.White.copy(alpha = alpha), r, Offset(cx, cy), style = Stroke(2f))
  // Eyes facing travel direction
  drawCircle(Color.White.copy(alpha = alpha), r * 0.28f, Offset(cx - r * 0.42f, cy + dir * r * 0.48f))
  drawCircle(Color.White.copy(alpha = alpha), r * 0.28f, Offset(cx + r * 0.42f, cy + dir * r * 0.48f))
  drawCircle(Color.Black.copy(alpha = alpha), r * 0.14f, Offset(cx - r * 0.42f, cy + dir * r * 0.52f))
  drawCircle(Color.Black.copy(alpha = alpha), r * 0.14f, Offset(cx + r * 0.42f, cy + dir * r * 0.52f))
}
