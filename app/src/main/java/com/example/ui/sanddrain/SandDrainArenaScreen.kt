package com.example.ui.sanddrain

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.SandDrainPaletteId
import com.example.model.SandDrainSettings
import com.example.sanddrain.SandBoardSnapshot
import com.example.sanddrain.SandDrainSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun SandDrainArenaScreen(
  settings: SandDrainSettings,
  snapshot: SandDrainSnapshot,
  onValveHold: (Boolean, Int?) -> Unit,
  onCanvasTap: (Boolean, Float, Float) -> Unit,
  onShake: (Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val activeSandColors =
    remember(palette, snapshot.customSandColorsArgb) {
      val custom = snapshot.customSandColorsArgb
      if (custom != null && custom.size == 4) custom.map(::Color) else palette.sandColors
    }

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.frameBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    // TOP DECK (P2 rotated 180° in 2P Local; live CPU sand vessel in 1P)
    SandVesselPanel(
      label = if (isTwoPlayer) "PLAYER 2" else "CPU (${settings.cpuDifficulty.displayName.uppercase()})",
      board = snapshot.p2Board,
      elapsedSec = snapshot.elapsedSec,
      accent = palette.p2Accent,
      palette = palette,
      activeSandColors = activeSandColors,
      isInteractive = isTwoPlayer,
      onValveHold = { c -> onValveHold(false, c) },
      onCanvasTap = { nx, ny -> onCanvasTap(false, nx, ny) },
      onShake = { onShake(false) },
      modifier =
        Modifier
          .weight(if (isTwoPlayer) 1f else 0.72f)
          .fillMaxWidth()
          .then(if (isTwoPlayer) Modifier.graphicsLayer { rotationZ = 180f } else Modifier),
    )

    // CENTER SEAM BAR
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.78f))
          .border(1.dp, Color.White.copy(alpha = 0.25f))
          .padding(horizontal = 12.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "P1 ${snapshot.p1Board.drainedPercent}%",
        style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
        color = palette.p1Accent,
      )

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "%.1fs".format(snapshot.elapsedSec),
          style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
          color = Color.White,
        )
        if (snapshot.customSandColorsArgb != null && snapshot.pictureTitle.isNotBlank()) {
          Text(
            text = snapshot.pictureTitle.take(22),
            style = MonoTabularStyle.copy(fontSize = 9.sp),
            color = Color(0xFFCBD5E1),
            maxLines = 1,
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val opp = if (isTwoPlayer) "P2" else "CPU"
        Text(
          text = "$opp ${snapshot.p2Board.drainedPercent}%",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = palette.p2Accent,
        )
        Box(
          modifier =
            Modifier
              .testTag("sand_drain_pause_button")
              .minimumInteractiveComponentSize()
              .size(40.dp)
              .clip(CircleShape)
              .background(palette.glassBg)
              .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape)
              .clickable(onClick = onPauseClick),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Pause,
            contentDescription = stringResource(R.string.cd_pause_match),
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    // BOTTOM DECK: Player 1
    SandVesselPanel(
      label = "PLAYER 1",
      board = snapshot.p1Board,
      elapsedSec = snapshot.elapsedSec,
      accent = palette.p1Accent,
      palette = palette,
      activeSandColors = activeSandColors,
      isInteractive = true,
      onValveHold = { c -> onValveHold(true, c) },
      onCanvasTap = { nx, ny -> onCanvasTap(true, nx, ny) },
      onShake = { onShake(true) },
      modifier = Modifier.weight(if (isTwoPlayer) 1f else 1.28f).fillMaxWidth(),
    )
  }
}

@Composable
private fun SandVesselPanel(
  label: String,
  board: SandBoardSnapshot,
  elapsedSec: Float,
  accent: Color,
  palette: SandDrainPaletteId,
  activeSandColors: List<Color>,
  isInteractive: Boolean,
  onValveHold: (Int?) -> Unit,
  onCanvasTap: (Float, Float) -> Unit,
  onShake: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shadedColors =
    remember(activeSandColors) {
      activeSandColors.map { base ->
        arrayOf(
          lerp(base, Color.White, 0.28f), // 0: crystalline sparkle highlight
          base,                           // 1: pure base grain
          lerp(base, Color.Black, 0.18f), // 2: subtle warm shadow
          lerp(base, Color.Black, 0.34f), // 3: deep crevice grain
        )
      }
    }

  Column(
    modifier = modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Header Progress
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(label, style = MaterialTheme.typography.labelLarge, color = accent)
      Text(
        text =
          if (board.jamFlashSec > 0f) "NO MATCH ON FLOOR!"
          else "${board.remainingCount} GRAINS LEFT",
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
        color = if (board.jamFlashSec > 0f) Color(0xFFEF4444) else Color.White,
      )
    }

    // Glass Picture Frame
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(palette.glassBg)
          .border(2.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
          .then(
            if (isInteractive) {
              Modifier.pointerInput(Unit) {
                awaitPointerEventScope {
                  while (true) {
                    val ev = awaitPointerEvent()
                    val first = ev.changes.firstOrNull { it.pressed }
                    if (first != null) {
                      val nx = (first.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                      val ny = (first.position.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                      onCanvasTap(nx, ny)
                    }
                    ev.changes.forEach { it.consume() }
                  }
                }
              }
            } else {
              Modifier
            }
          ),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        // Subtle recessed glass background gradient
        drawRect(
          brush =
            Brush.verticalGradient(
              colors =
                listOf(
                  palette.glassBg.copy(alpha = 0.95f),
                  Color.Black.copy(alpha = 0.55f),
                ),
            ),
        )

        val cw = size.width / board.cols
        val ch = size.height / board.rows
        val grainW = (cw * 0.90f).coerceAtLeast(1.2f)
        val grainH = (ch * 0.90f).coerceAtLeast(1.2f)
        val insetX = (cw - grainW) * 0.5f
        val insetY = (ch - grainH) * 0.5f
        val cells = board.cells
        val shades = board.shades

        for (y in 0 until board.rows) {
          val rowOff = y * board.cols
          val topY = y * ch + insetY
          for (x in 0 until board.cols) {
            val idx = rowOff + x
            val cIdx = cells[idx]
            if (cIdx in 0..3) {
              val shadeIdx = shades.getOrElse(idx) { 1 }.coerceIn(0, 3)
              val grainColor = shadedColors[cIdx][shadeIdx]
              val leftX = x * cw + insetX
              drawRect(
                color = grainColor,
                topLeft = Offset(leftX, topY),
                size = Size(grainW, grainH),
              )
              if (shadeIdx == 0) {
                drawRect(
                  color = Color.White.copy(alpha = 0.35f),
                  topLeft = Offset(leftX, topY),
                  size = Size(grainW * 0.42f, grainH * 0.42f),
                )
              }
            }
          }
        }

        // Bottom Drain Sieve Grate & Zone Indicator
        val zoneTop = (board.rows - 7) * ch
        drawLine(
          color = Color.White.copy(alpha = 0.24f),
          start = Offset(0f, zoneTop),
          end = Offset(size.width, zoneTop),
          strokeWidth = 1.8f,
        )
        val teethCount = 12
        val toothSpacing = size.width / teethCount
        for (i in 1 until teethCount) {
          val tx = i * toothSpacing
          drawLine(
            color = Color.White.copy(alpha = 0.16f),
            start = Offset(tx, size.height - ch * 1.4f),
            end = Offset(tx, size.height),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round,
          )
        }

        // Animated pouring sand waterfall when active valve is draining
        val active = board.activeValveColor
        if (board.pouringActive && active != null && active in 0..3) {
          val pourColor = shadedColors[active][0]
          val streamX = size.width * 0.5f
          val phase = (elapsedSec * 14f) % 1f
          for (i in 0 until 6) {
            val offsetFrac = ((i / 6f) + phase) % 1f
            val dy = size.height - 20f + offsetFrac * 22f
            val dx = streamX + (if (i % 2 == 0) -1f else 1f) * (i % 3) * 3.5f
            drawCircle(
              color = pourColor.copy(alpha = (1f - offsetFrac * 0.35f)),
              radius = (cw * 0.55f).coerceIn(2.5f, 5.5f),
              center = Offset(dx, dy),
            )
          }
        }

        // Diagonal glass reflection sheen & corner bevel rivets
        val glassSheen =
          Path().apply {
            moveTo(size.width * 0.04f, 0f)
            lineTo(size.width * 0.22f, 0f)
            lineTo(size.width * 0.06f, size.height)
            lineTo(0f, size.height)
            close()
          }
        drawPath(path = glassSheen, color = Color.White.copy(alpha = 0.055f))
      }
    }

    // Drain Valves + Shake Control Row (shown for human interactive players)
    if (isInteractive) {
      Row(
        modifier = Modifier.fillMaxWidth().height(50.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        activeSandColors.forEachIndexed { cIdx, col ->
          val isOpen = board.activeValveColor == cIdx
          val hasTouch = board.availableBottomColors.getOrElse(cIdx) { false }
          Box(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxHeight()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isOpen) col else col.copy(alpha = if (hasTouch) 0.42f else 0.14f))
                .border(
                  width = if (isOpen) 2.5.dp else if (hasTouch) 1.5.dp else 1.dp,
                  color = if (hasTouch || isOpen) Color.White else col.copy(alpha = 0.45f),
                  shape = RoundedCornerShape(12.dp),
                )
                .pointerInput(cIdx) {
                  awaitPointerEventScope {
                    var wasDown = false
                    while (true) {
                      val ev = awaitPointerEvent()
                      val anyDown = ev.changes.any { it.pressed }
                      if (anyDown && !wasDown) {
                        onValveHold(cIdx)
                      } else if (!anyDown && wasDown) {
                        onValveHold(null)
                      }
                      wasDown = anyDown
                      ev.changes.forEach { it.consume() }
                    }
                  }
                },
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(col)
                  .border(1.5.dp, Color.White, CircleShape),
            )
          }
        }

        // Shake button to level sand pockets
        val ready = board.shakeCooldownFrac <= 0.01f
        Box(
          modifier =
            Modifier
              .width(56.dp)
              .fillMaxHeight()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(12.dp))
              .background(if (ready) accent.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.45f))
              .border(1.5.dp, if (ready) accent else Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
              .clickable(enabled = ready, onClick = onShake),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Waves,
            contentDescription = "Shake sand",
            tint = if (ready) Color.White else Color.White.copy(alpha = 0.35f),
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
