package com.example.ui.woodenmaze

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.WoodenMazePaletteId
import com.example.model.WoodenMazeSettings
import com.example.model.WoodenMazeVariant
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import com.example.woodenmaze.MazeBoardStateSnapshot
import com.example.woodenmaze.WoodenMazeEngine
import com.example.woodenmaze.WoodenMazeSnapshot
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WoodenMazeArenaScreen(
  settings: WoodenMazeSettings,
  snapshot: WoodenMazeSnapshot,
  onCompetitiveTilt: (isP1: Boolean, tiltX: Float?, tiltY: Float?) -> Unit,
  onCoopAxisTilt: (isXAxis: Boolean, value: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.cabinetBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (snapshot.variant == WoodenMazeVariant.COOP_AXIS) {
        // CO-OP 2-AXIS MODE: Top Player/CPU controls Y-Axis, Shared Board Center, P1 Bottom controls X-Axis
        CoopAxisControlPanel(
          title = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU PARTNER · Y-TILT (▲ / ▼)" else "P2 CO-OP · Y-TILT (▲ / ▼)",
          axisLeftLabel = "▲ UP",
          axisRightLabel = "▼ DOWN",
          tiltValue = snapshot.p1Board.tiltY,
          accent = pal.p2Color,
          palette = pal,
          isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
          rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
          testTag = "maze_coop_y_knob",
          onTiltChanged = { v -> onCoopAxisTilt(false, v) },
          modifier = Modifier.fillMaxWidth(),
        )

        // Compact Team HUD & Pause Strip
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.52f))
              .border(1.dp, pal.knobBrass.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              "CUPS ${snapshot.coopClearsInMatch}/${snapshot.targetRounds} · DROPS ${snapshot.totalDropsInMatch}",
              style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
              color = pal.goalGold,
            )
            Text(
              snapshot.statusBanner,
              style = MonoTabularStyle.copy(fontSize = 10.sp),
              color = Color(0xFFE2E8F0),
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              String.format(Locale.US, "%.1fs", snapshot.elapsedSec),
              style = MonoTabularStyle.copy(fontSize = 12.sp),
              color = pal.p1Color,
            )
            IconButton(
              onClick = onPauseClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("wooden_maze_pause_btn"),
            ) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
            }
          }
        }

        // Large Shared Wooden Labyrinth Box
        Box(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          WoodenLabyrinthBoardCanvas(
            board = snapshot.p1Board,
            palette = pal,
            ballColor = Color(0xFFE2E8F0),
            accentRing = pal.goalGold,
            modifier = Modifier.fillMaxWidth().aspectRatio(WoodenMazeEngine.BOARD_W / WoodenMazeEngine.BOARD_H),
          )
        }

        // Bottom P1 X-Axis Knob
        CoopAxisControlPanel(
          title = "P1 CO-OP · X-TILT (◀ / ▶)",
          axisLeftLabel = "◀ LEFT",
          axisRightLabel = "RIGHT ▶",
          tiltValue = snapshot.p1Board.tiltX,
          accent = pal.p1Color,
          palette = pal,
          isInteractive = true,
          rotated180 = false,
          testTag = "maze_coop_x_knob",
          onTiltChanged = { v -> onCoopAxisTilt(true, v) },
          modifier = Modifier.fillMaxWidth(),
        )
      } else {
        // COMPETITIVE SPLIT MODE: P2/CPU own maze & twin knobs at top, P1 own maze & twin knobs at bottom
        val p2Board = snapshot.p2Board ?: snapshot.p1Board
        val p2Rotated = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

        // Top Rival Section (rotated 180° in 2P Local so both players hold their end naturally)
        Column(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (p2Rotated) 180f else 0f },
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
            TwinKnobRow(
              playerLabel = "P2",
              cups = p2Board.roundsCleared,
              targetCups = snapshot.targetRounds,
              drops = p2Board.fallsCount,
              tiltX = p2Board.tiltX,
              tiltY = p2Board.tiltY,
              accent = pal.p2Color,
              palette = pal,
              isInteractive = true,
              tagPrefix = "maze_p2",
              onTiltX = { v -> onCompetitiveTilt(false, v, null) },
              onTiltY = { v -> onCompetitiveTilt(false, null, v) },
            )
          } else {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(Color.Black.copy(alpha = 0.45f))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                "$oppLabel  CUPS ${p2Board.roundsCleared}/${snapshot.targetRounds}",
                style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
                color = pal.p2Color,
              )
              Text(
                "DROPS ${p2Board.fallsCount} · ${(p2Board.progressPct * 100).toInt()}%",
                style = MonoTabularStyle.copy(fontSize = 11.sp),
                color = Color(0xFFCBD5E1),
              )
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            WoodenLabyrinthBoardCanvas(
              board = p2Board,
              palette = pal,
              ballColor = Color(0xFFE2E8F0),
              accentRing = pal.p2Color,
              modifier = Modifier.aspectRatio(WoodenMazeEngine.BOARD_W / WoodenMazeEngine.BOARD_H),
            )
          }
        }

        // Center Divider + Round Counter + Pause Button
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.65f))
              .border(1.5.dp, pal.knobBrass.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            "$oppLabel ${p2Board.roundsCleared}",
            style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
            color = pal.p2Color,
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              "ROUND ${snapshot.roundIndex} · FIRST TO ${snapshot.targetRounds}",
              style = MonoTabularStyle.copy(fontSize = 10.sp),
              color = pal.goalGold,
            )
            Text(
              snapshot.statusBanner,
              style = MonoTabularStyle.copy(fontSize = 9.sp),
              color = Color(0xFFCBD5E1),
              maxLines = 1,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              "P1 ${snapshot.p1Board.roundsCleared}",
              style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
              color = pal.p1Color,
            )
            IconButton(
              onClick = onPauseClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("wooden_maze_pause_btn"),
            ) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
            }
          }
        }

        // Bottom P1 Section (upright)
        Column(
          modifier = Modifier.weight(if (settings.gameMode == GameMode.ONE_PLAYER_CPU) 1.35f else 1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            WoodenLabyrinthBoardCanvas(
              board = snapshot.p1Board,
              palette = pal,
              ballColor = Color(0xFFE2E8F0),
              accentRing = pal.p1Color,
              modifier = Modifier.aspectRatio(WoodenMazeEngine.BOARD_W / WoodenMazeEngine.BOARD_H),
            )
          }

          TwinKnobRow(
            playerLabel = "P1",
            cups = snapshot.p1Board.roundsCleared,
            targetCups = snapshot.targetRounds,
            drops = snapshot.p1Board.fallsCount,
            tiltX = snapshot.p1Board.tiltX,
            tiltY = snapshot.p1Board.tiltY,
            accent = pal.p1Color,
            palette = pal,
            isInteractive = true,
            tagPrefix = "maze_p1",
            onTiltX = { v -> onCompetitiveTilt(true, v, null) },
            onTiltY = { v -> onCompetitiveTilt(true, null, v) },
          )
        }
      }
    }
  }
}

@Composable
private fun CoopAxisControlPanel(
  title: String,
  axisLeftLabel: String,
  axisRightLabel: String,
  tiltValue: Float,
  accent: Color,
  palette: WoodenMazePaletteId,
  isInteractive: Boolean,
  rotated180: Boolean,
  testTag: String,
  onTiltChanged: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .graphicsLayer { rotationZ = if (rotated180) 180f else 0f }
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = 0.45f))
        .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
        .padding(horizontal = 12.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(axisLeftLabel, style = MonoTabularStyle.copy(fontSize = 11.sp), color = accent)
      Text(title, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color.White)
      Text(axisRightLabel, style = MonoTabularStyle.copy(fontSize = 11.sp), color = accent)
    }

    RotaryTiltKnob(
      tiltValue = tiltValue,
      accent = accent,
      brassColor = palette.knobBrass,
      isInteractive = isInteractive,
      invertHorizontal = rotated180,
      testTag = testTag,
      onTiltChanged = onTiltChanged,
      modifier = Modifier.fillMaxWidth().height(74.dp),
    )
  }
}

@Composable
private fun TwinKnobRow(
  playerLabel: String,
  cups: Int,
  targetCups: Int,
  drops: Int,
  tiltX: Float,
  tiltY: Float,
  accent: Color,
  palette: WoodenMazePaletteId,
  isInteractive: Boolean,
  tagPrefix: String,
  onTiltX: (Float) -> Unit,
  onTiltY: (Float) -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(Color.Black.copy(alpha = 0.46f))
        .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        .padding(horizontal = 8.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Left Knob: X-Tilt (Left / Right)
    Column(
      modifier = Modifier.weight(1f),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text("X-TILT (◀ / ▶)", style = MonoTabularStyle.copy(fontSize = 9.sp), color = accent)
      Spacer(Modifier.height(2.dp))
      RotaryTiltKnob(
        tiltValue = tiltX,
        accent = accent,
        brassColor = palette.knobBrass,
        isInteractive = isInteractive,
        invertHorizontal = false,
        testTag = "${tagPrefix}_x_knob",
        onTiltChanged = onTiltX,
        modifier = Modifier.fillMaxWidth().height(64.dp),
      )
    }

    // Center Mini Score Readout
    Column(
      modifier = Modifier.width(64.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(playerLabel, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = accent)
      Text("$cups/$targetCups", style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = palette.goalGold)
      Text("DROP $drops", style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFFFCA5A5))
    }

    // Right Knob: Y-Tilt (Up / Down)
    Column(
      modifier = Modifier.weight(1f),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text("Y-TILT (▲ / ▼)", style = MonoTabularStyle.copy(fontSize = 9.sp), color = accent)
      Spacer(Modifier.height(2.dp))
      RotaryTiltKnob(
        tiltValue = tiltY,
        accent = accent,
        brassColor = palette.knobBrass,
        isInteractive = isInteractive,
        invertHorizontal = false,
        testTag = "${tagPrefix}_y_knob",
        onTiltChanged = onTiltY,
        modifier = Modifier.fillMaxWidth().height(64.dp),
      )
    }
  }
}

/**
 * Tactile mechanical rotary brass knob with knurled grip notches, angle scale arc,
 * live indicator needle, and smooth auto-centering upon release.
 */
@Composable
private fun RotaryTiltKnob(
  tiltValue: Float,
  accent: Color,
  brassColor: Color,
  isInteractive: Boolean,
  invertHorizontal: Boolean,
  testTag: String,
  onTiltChanged: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var dragAnchorX by remember { mutableFloatStateOf(0f) }

  Canvas(
    modifier =
      modifier
        .testTag(testTag)
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.35f))
        .border(1.dp, brassColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        .then(
          if (isInteractive) {
            Modifier.pointerInput(invertHorizontal) {
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                down.consume()
                dragAnchorX = down.position.x
                val halfSpan = (size.width * 0.38f).coerceAtLeast(48f)
                while (true) {
                  val ev = awaitPointerEvent()
                  val pt = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull()
                  if (pt == null || !pt.pressed) {
                    onTiltChanged(0f)
                    break
                  }
                  pt.consume()
                  val delta = pt.position.x - dragAnchorX
                  val sign = if (invertHorizontal) -1f else 1f
                  val norm = ((delta / halfSpan) * sign).coerceIn(-1f, 1f)
                  onTiltChanged(norm)
                }
              }
            }
          } else {
            Modifier
          },
        ),
  ) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.54f
    val knobR = (size.minDimension * 0.36f).coerceAtLeast(18f)

    // Tick scale arc above the knob (-45° to +45°)
    val tickR = knobR * 1.24f
    for (step in -4..4) {
      val deg = -90f + step * 11.5f
      val rad = (deg * PI / 180.0).toFloat()
      val rIn = tickR * (if (step == 0) 0.92f else 0.96f)
      val rOut = tickR * 1.08f
      val isLit = (tiltValue > 0.08f && step in 1..4 && step * 0.25f <= tiltValue + 0.1f) ||
        (tiltValue < -0.08f && step in -4..-1 && step * 0.25f >= tiltValue - 0.1f) ||
        step == 0
      drawLine(
        color = if (step == 0) Color.White else if (isLit) accent else Color(0xFF64748B),
        start = Offset(cx + cos(rad) * rIn, cy + sin(rad) * rIn),
        end = Offset(cx + cos(rad) * rOut, cy + sin(rad) * rOut),
        strokeWidth = if (step == 0) 3.5f else 2.5f,
        cap = StrokeCap.Round,
      )
    }

    // Active tilt fill bar behind knob for quick peripheral vision read
    val barHalf = size.width * 0.36f
    drawLine(
      color = Color.White.copy(alpha = 0.14f),
      start = Offset(cx - barHalf, cy),
      end = Offset(cx + barHalf, cy),
      strokeWidth = 6f,
      cap = StrokeCap.Round,
    )
    if (kotlin.math.abs(tiltValue) > 0.03f) {
      drawLine(
        color = accent.copy(alpha = 0.78f),
        start = Offset(cx, cy),
        end = Offset(cx + tiltValue * barHalf, cy),
        strokeWidth = 6f,
        cap = StrokeCap.Round,
      )
    }

    // Brass knob base shadow
    drawCircle(Color.Black.copy(alpha = 0.6f), radius = knobR * 1.07f, center = Offset(cx + 2f, cy + 3f))

    // Rotating knurled brass dial
    val angleDeg = tiltValue * 48f
    rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
      drawCircle(
        brush = Brush.radialGradient(listOf(brassColor, Color(0xFF78350F)), center = Offset(cx - knobR * 0.25f, cy - knobR * 0.25f), radius = knobR * 1.3f),
        radius = knobR,
        center = Offset(cx, cy),
      )
      drawCircle(Color.White.copy(alpha = 0.4f), radius = knobR, center = Offset(cx, cy), style = Stroke(2f))
      // Knurled grip notches around rim
      for (k in 0 until 12) {
        val ka = (k * 30.0 * PI / 180.0).toFloat()
        drawLine(
          color = Color.Black.copy(alpha = 0.45f),
          start = Offset(cx + cos(ka) * knobR * 0.72f, cy + sin(ka) * knobR * 0.72f),
          end = Offset(cx + cos(ka) * knobR * 0.94f, cy + sin(ka) * knobR * 0.94f),
          strokeWidth = 2.5f,
        )
      }
      // Pointer needle pointing upward when level (0°)
      drawLine(
        color = accent,
        start = Offset(cx, cy),
        end = Offset(cx, cy - knobR * 0.85f),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round,
      )
      drawCircle(Color(0xFF0F172A), radius = knobR * 0.24f, center = Offset(cx, cy))
    }
  }
}

@Composable
private fun WoodenLabyrinthBoardCanvas(
  board: MazeBoardStateSnapshot,
  palette: WoodenMazePaletteId,
  ballColor: Color,
  accentRing: Color,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()

  Canvas(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(palette.cabinetBg)
        .border(2.5.dp, accentRing.copy(alpha = 0.85f), RoundedCornerShape(14.dp)),
  ) {
    val framePad = size.minDimension * 0.045f
    val boardW = size.width - framePad * 2f
    val boardH = size.height - framePad * 2f
    val unit = minOf(boardW / WoodenMazeEngine.BOARD_W, boardH / WoodenMazeEngine.BOARD_H)
    val ox = (size.width - WoodenMazeEngine.BOARD_W * unit) * 0.5f
    val oy = (size.height - WoodenMazeEngine.BOARD_H * unit) * 0.5f

    // Subtle board perspective shift from physical tilt knobs
    val tiltShiftX = board.tiltX * unit * 0.012f
    val tiltShiftY = board.tiltY * unit * 0.012f

    // Outer wooden cabinet bevel & brass corner screws
    drawRoundRect(
      color = palette.wallWood.copy(alpha = 0.5f),
      topLeft = Offset(ox - framePad * 0.35f, oy - framePad * 0.35f),
      size = Size(WoodenMazeEngine.BOARD_W * unit + framePad * 0.7f, WoodenMazeEngine.BOARD_H * unit + framePad * 0.7f),
      cornerRadius = CornerRadius(10f, 10f),
      style = Stroke(3f),
    )

    // Tilting tray shadow inside cabinet
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.55f),
      topLeft = Offset(ox - tiltShiftX, oy - tiltShiftY),
      size = Size(WoodenMazeEngine.BOARD_W * unit, WoodenMazeEngine.BOARD_H * unit),
      cornerRadius = CornerRadius(8f, 8f),
    )

    // Tilted playfield wood surface with directional sheen matching tilt
    val px = ox + tiltShiftX * 0.5f
    val py = oy + tiltShiftY * 0.5f
    drawRoundRect(
      brush = Brush.linearGradient(
        colors = listOf(palette.deckLight, palette.deckDark),
        start = Offset(px + board.tiltX * 80f, py + board.tiltY * 80f),
        end = Offset(px + WoodenMazeEngine.BOARD_W * unit, py + WoodenMazeEngine.BOARD_H * unit),
      ),
      topLeft = Offset(px, py),
      size = Size(WoodenMazeEngine.BOARD_W * unit, WoodenMazeEngine.BOARD_H * unit),
      cornerRadius = CornerRadius(8f, 8f),
    )

    // Faint wood-grain lines across deck
    for (g in 1..6) {
      val gy = py + (WoodenMazeEngine.BOARD_H * unit) * (g / 7f)
      drawLine(
        color = palette.wallWood.copy(alpha = 0.10f),
        start = Offset(px, gy),
        end = Offset(px + WoodenMazeEngine.BOARD_W * unit, gy),
        strokeWidth = 1.5f,
      )
    }

    // Numbered wooden trail waypoints (authentic Brio labyrinth path dots)
    val trail = board.layout.trail
    if (trail.size >= 2) {
      for (i in 0 until trail.lastIndex) {
        drawLine(
          color = palette.wallWood.copy(alpha = 0.22f),
          start = Offset(px + trail[i].x * unit, py + trail[i].y * unit),
          end = Offset(px + trail[i + 1].x * unit, py + trail[i + 1].y * unit),
          strokeWidth = (unit * 0.014f).coerceAtLeast(2f),
        )
      }
      trail.forEachIndexed { idx, node ->
        if (idx % 3 == 0 && idx < trail.lastIndex) {
          val ncx = px + node.x * unit
          val ncy = py + node.y * unit
          val textRes = textMeasurer.measure(
            text = "${node.stepNumber}",
            style = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Bold, color = palette.wallWood.copy(alpha = 0.58f)),
          )
          drawText(textRes, topLeft = Offset(ncx - textRes.size.width * 0.5f, ncy - textRes.size.height * 0.5f))
        }
      }
    }

    // Start zone emblem
    val sx = px + board.layout.startX * unit
    val sy = py + board.layout.startY * unit
    drawCircle(accentRing.copy(alpha = 0.35f), radius = WoodenMazeEngine.BALL_RADIUS * unit * 1.45f, center = Offset(sx, sy))
    drawCircle(accentRing, radius = WoodenMazeEngine.BALL_RADIUS * unit * 1.45f, center = Offset(sx, sy), style = Stroke(2f))

    // Countersunk pitfall holes & brass goal cup
    for (hole in board.layout.holes) {
      val hx = px + hole.x * unit
      val hy = py + hole.y * unit
      val hr = hole.radius * unit
      if (hole.isGoal) {
        drawCircle(palette.goalGold, radius = hr * 1.24f, center = Offset(hx, hy))
        drawCircle(palette.holeColor, radius = hr * 0.92f, center = Offset(hx, hy))
        drawCircle(palette.goalGold.copy(alpha = 0.65f), radius = hr * 0.5f, center = Offset(hx, hy), style = Stroke(2.5f))
      } else {
        drawCircle(palette.wallWood.copy(alpha = 0.65f), radius = hr * 1.15f, center = Offset(hx, hy))
        drawCircle(palette.holeColor, radius = hr, center = Offset(hx, hy))
        drawCircle(Color.Black, radius = hr * 0.72f, center = Offset(hx + 1.5f, hy + 1.5f))
      }
    }

    // 3D Wooden interior divider walls
    for (w in board.layout.walls) {
      val wl = px + w.left * unit
      val wt = py + w.top * unit
      val ww = (w.right - w.left) * unit
      val wh = (w.bottom - w.top) * unit
      drawRoundRect(
        color = Color.Black.copy(alpha = 0.32f),
        topLeft = Offset(wl + 2.5f, wt + 3f),
        size = Size(ww, wh),
        cornerRadius = CornerRadius(4f, 4f),
      )
      drawRoundRect(
        color = palette.wallWood,
        topLeft = Offset(wl, wt),
        size = Size(ww, wh),
        cornerRadius = CornerRadius(4f, 4f),
      )
      drawRoundRect(
        color = Color.White.copy(alpha = 0.22f),
        topLeft = Offset(wl, wt),
        size = Size(ww, (wh * 0.35f).coerceAtLeast(1.5f)),
        cornerRadius = CornerRadius(3f, 3f),
      )
    }

    // Inner cabinet wooden rim highlight
    drawRoundRect(
      color = palette.wallWood,
      topLeft = Offset(px, py),
      size = Size(WoodenMazeEngine.BOARD_W * unit, WoodenMazeEngine.BOARD_H * unit),
      cornerRadius = CornerRadius(8f, 8f),
      style = Stroke(4f),
    )

    // Chrome steel marble with dynamic tilt shadow & hole sink scaling
    val shrink = if (board.fallingKind != 0) (1f - board.fallProgress * 0.75f).coerceIn(0.25f, 1f) else 1f
    val br = WoodenMazeEngine.BALL_RADIUS * unit * shrink
    val bx = px + board.ballX * unit
    val by = py + board.ballY * unit

    if (board.fallingKind == 0) {
      drawCircle(
        color = Color.Black.copy(alpha = 0.38f),
        radius = br * 1.05f,
        center = Offset(bx + 2.5f + board.tiltX * 3f, by + 3.5f + board.tiltY * 3f),
      )
    }

    val ballBase =
      when (board.fallingKind) {
        1 -> Color(0xFFFCA5A5)
        2 -> palette.goalGold
        else -> ballColor
      }
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.White, ballBase, Color(0xFF475569)),
        center = Offset(bx - br * 0.32f, by - br * 0.32f),
        radius = br * 1.35f,
      ),
      radius = br,
      center = Offset(bx, by),
    )
    drawCircle(Color.White.copy(alpha = 0.85f), radius = br * 0.28f, center = Offset(bx - br * 0.32f, by - br * 0.32f))
  }
}
