package com.example.ui.floordrop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.floordrop.FloorDropEngine
import com.example.floordrop.FloorDropSnapshot
import com.example.floordrop.FloorRunnerSnapshot
import com.example.floordrop.TilePhase
import com.example.model.FloorDropPaletteId
import com.example.model.FloorDropSettings
import com.example.model.GameMode
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedRunnerSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun FloorDropArenaScreen(
  settings: FloorDropSettings,
  snapshot: FloorDropSnapshot,
  onMoveInput: (isP1: Boolean, dx: Float, dy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val pbr = rememberPbrMaterials()
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.abyssTop, pal.abyssBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Control Deck (P2 rotated 180° in 2P Local, CPU status in 1P)
      RunnerStickDeck(
        label = oppLabel,
        runner = snapshot.p2,
        accent = pal.p2Color,
        palette = pal,
        isInteractive = isTwoPlayer,
        rotated180 = isTwoPlayer,
        showPause = isTwoPlayer,
        onPauseClick = onPauseClick,
        onMove = { dx, dy -> onMoveInput(false, dx, dy) },
        testTagPrefix = "floor_p2",
      )

      // Wave / Solid Tile Banner
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.dp, pal.goldAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("WAVE ${snapshot.waveNumber} · SAFE ${snapshot.solidCount}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = pal.goldAccent)
        RetroArtToggleChip(accent = pal.goldAccent)
        Text("${snapshot.elapsedSec.toInt()}s", style = ScoreboardDisplayStyle.copy(fontSize = 12.sp), color = Color.White)
      }

      // Suspended PBR Tile Floor Over Abyss
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(1f)
              .clip(RoundedCornerShape(18.dp))
              .border(2.dp, pal.goldAccent.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
        ) {
          Canvas(modifier = Modifier.fillMaxSize().testTag("floor_drop_canvas")) {
            val w = size.width
            val h = size.height

            // Abyss Pit Underneath
            drawPbrTiledSurface(
              materials = pbr,
              kind = PbrMaterialKind.STONE,
              tintColor = pal.abyssBot,
              tintAlpha = 0.85f,
              keyLightStrength = 0.08f,
              aoVignetteStrength = 0.68f,
            )
            // Molten/Abyss deep void glow
            drawRect(
              Brush.radialGradient(
                colors = listOf(pal.tileDrop.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.65f,
              )
            )

            val pad = w * 0.03f
            val cellW = (w - pad * 2f) / snapshot.cols
            val cellH = (h - pad * 2f) / snapshot.rows

            for (t in snapshot.tiles) {
              val baseX = pad + t.col * cellW + 3f
              val baseY = pad + t.row * cellH + 3f
              val tw = cellW - 6f
              val th = cellH - 6f

              when (t.phase) {
                TilePhase.SOLID -> {
                  drawPbrBeveledBlock(
                    materials = pbr,
                    kind = PbrMaterialKind.STONE,
                    tintColor = pal.tileSolid,
                    tintAlpha = 0.72f,
                    topLeft = Offset(baseX, baseY),
                    rectSize = Size(tw, th),
                    cornerRadius = 10f,
                    bevelHighlight = Color.White.copy(alpha = 0.42f),
                  )
                }
                TilePhase.WARNING -> {
                  val shake = sin(snapshot.elapsedSec * 52f + t.row * 7 + t.col * 11) * (2.5f + t.warningProgress * 4f)
                  val warnColor = lerp(pal.tileWarn, pal.tileDrop, t.warningProgress)
                  drawPbrBeveledBlock(
                    materials = pbr,
                    kind = PbrMaterialKind.STONE,
                    tintColor = warnColor,
                    tintAlpha = 0.78f,
                    topLeft = Offset(baseX + shake, baseY),
                    rectSize = Size(tw, th),
                    cornerRadius = 10f,
                    bevelHighlight = pal.tileDrop,
                  )
                  // Fracture cracks across warning tile
                  drawLine(
                    color = Color.Black.copy(alpha = 0.65f),
                    start = Offset(baseX + shake + tw * 0.22f, baseY + th * 0.18f),
                    end = Offset(baseX + shake + tw * 0.78f, baseY + th * 0.82f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                  )
                  drawLine(
                    color = Color.Black.copy(alpha = 0.55f),
                    start = Offset(baseX + shake + tw * 0.76f, baseY + th * 0.22f),
                    end = Offset(baseX + shake + tw * 0.28f, baseY + th * 0.76f),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round,
                  )
                  // Countdown rim bar at bottom of tile
                  drawRect(
                    color = pal.tileDrop,
                    topLeft = Offset(baseX + shake + 4f, baseY + th - 7f),
                    size = Size((tw - 8f) * (1f - t.warningProgress), 4f),
                  )
                }
                TilePhase.FALLEN -> {
                  if (t.dropAnimProgress < 0.92f) {
                    val s = (1f - t.dropAnimProgress).coerceIn(0.08f, 1f)
                    val shrinkW = tw * s
                    val shrinkH = th * s
                    val cx = baseX + tw * 0.5f
                    val cy = baseY + th * 0.5f + t.dropAnimProgress * cellH * 0.28f
                    drawRect(
                      color = pal.tileDrop.copy(alpha = 0.45f * s),
                      topLeft = Offset(cx - shrinkW * 0.5f, cy - shrinkH * 0.5f),
                      size = Size(shrinkW, shrinkH),
                    )
                  } else {
                    // Empty abyss rim
                    drawRect(
                      color = pal.tileDrop.copy(alpha = 0.18f),
                      topLeft = Offset(baseX + 2f, baseY + 2f),
                      size = Size(tw - 4f, th - 4f),
                      style = Stroke(width = 1.5f),
                    )
                  }
                }
              }

              if (t.hasBonusStar && t.phase != TilePhase.FALLEN) {
                val cx = pad + (t.col + 0.5f) * cellW
                val cy = pad + (t.row + 0.5f) * cellH
                drawCircle(pal.goldAccent.copy(alpha = 0.28f), cellW * 0.28f, Offset(cx, cy))
                drawPbrSphere(Offset(cx, cy), cellW * 0.15f, pal.goldAccent, metallic = true)
              }
            }

            // Draw P2 & P1 Runners
            drawRunner(snapshot.p2, pal.p2Color, pad, cellW, cellH, snapshot.elapsedSec, artStyle, sprites, isP1 = false)
            drawRunner(snapshot.p1, pal.p1Color, pad, cellW, cellH, snapshot.elapsedSec, artStyle, sprites, isP1 = true)
          }
        }
      }

      // Bottom Control Deck (P1)
      RunnerStickDeck(
        label = "P1",
        runner = snapshot.p1,
        accent = pal.p1Color,
        palette = pal,
        isInteractive = true,
        rotated180 = false,
        showPause = true,
        onPauseClick = onPauseClick,
        onMove = { dx, dy -> onMoveInput(true, dx, dy) },
        testTagPrefix = "floor_p1",
      )
    }
  }
}

private fun DrawScope.drawRunner(
  runner: FloorRunnerSnapshot,
  accent: Color,
  pad: Float,
  cellW: Float,
  cellH: Float,
  time: Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  isP1: Boolean,
) {
  if (!runner.alive) return
  val rx = pad + runner.x * cellW
  val ry = pad + runner.y * cellH
  val scale =
    if (runner.fallAnimSec > 0f) {
      (runner.fallAnimSec / FloorDropEngine.FALL_PAUSE_SEC).coerceIn(0.2f, 1f)
    } else {
      1f
    }
  val r = minOf(cellW, cellH) * 0.30f * scale

  val blinkHide = runner.invulnSec > 0f && runner.fallAnimSec <= 0f && ((time * 18f).toInt() % 2 == 0)
  if (blinkHide) {
    drawCircle(accent.copy(alpha = 0.42f), r * 1.28f, Offset(rx, ry), style = Stroke(width = 3f))
    return
  }

  drawCircle(accent.copy(alpha = 0.25f), r * 1.38f, Offset(rx, ry))
  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val isFalling = runner.fallAnimSec > 0f
    drawAnimatedRunnerSprite(
      animSet = sprites.runner(artStyle, isP1),
      centerX = rx,
      feetY = ry + r * 1.25f,
      spriteSize = r * 2.95f,
      walkPhase = (runner.x + runner.y) * 5.2f + time * 2.2f,
      isMoving = !isFalling,
      isAirborne = isFalling,
      facingLeft = !isP1,
      tiltDegrees = if (isFalling) (time * 360f) % 360f else 0f,
      alpha = scale.coerceIn(0.3f, 1f),
      drawShadow = !isFalling,
    )
  } else {
    drawPbrSphere(Offset(rx, ry), r, accent, metallic = true)
    drawCircle(Color.White.copy(alpha = 0.85f), r * 0.36f, Offset(rx, ry))
  }
}

@Composable
private fun RunnerStickDeck(
  label: String,
  runner: FloorRunnerSnapshot,
  accent: Color,
  palette: FloorDropPaletteId,
  isInteractive: Boolean,
  rotated180: Boolean,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  onMove: (Float, Float) -> Unit,
  testTagPrefix: String,
) {
  var knobOffset by remember { mutableStateOf(Offset.Zero) }

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(82.dp)
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0F172A).copy(alpha = 0.92f))
        .border(1.5.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = accent)
        val hearts = buildString {
          repeat(runner.lives.coerceAtLeast(0)) { append("♥ ") }
          repeat((runner.maxLives - runner.lives).coerceAtLeast(0)) { append("♡ ") }
        }.trim()
        Text(hearts, style = MonoTabularStyle.copy(fontSize = 13.sp), color = palette.tileDrop)
      }
      Text("${runner.score} PTS", style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = Color.White)
      Text(
        if (isInteractive) "DRAG JOYSTICK TO MOVE TO SAFE TILES" else "CPU SURVIVOR ACTIVE",
        style = MonoTabularStyle.copy(fontSize = 9.sp),
        color = Color(0xFF94A3B8),
      )
    }

    if (isInteractive) {
      // Responsive Analog Move Joystick Pad (automatically reverses axes when rotated180 for 2P face-to-face)
      Box(
        modifier =
          Modifier
            .size(66.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .border(2.dp, accent.copy(alpha = 0.75f), CircleShape)
            .testTag("${testTagPrefix}_joystick")
            .pointerInput(rotated180) {
              val maxR = size.width * 0.42f
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                fun emitFrom(pos: Offset) {
                  val raw = pos - center
                  val dist = hypot(raw.x, raw.y)
                  val clamped = if (dist > maxR && dist > 0.001f) raw * (maxR / dist) else raw
                  knobOffset = clamped
                  val nx = (clamped.x / maxR.coerceAtLeast(1f)).coerceIn(-1f, 1f)
                  val ny = (clamped.y / maxR.coerceAtLeast(1f)).coerceIn(-1f, 1f)
                  if (rotated180) onMove(-nx, -ny) else onMove(nx, ny)
                }
                emitFrom(down.position)
                while (true) {
                  val ev = awaitPointerEvent()
                  val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                  if (!ch.pressed) break
                  emitFrom(ch.position)
                }
                knobOffset = Offset.Zero
                onMove(0f, 0f)
              }
            },
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawCircle(accent.copy(alpha = 0.22f), size.minDimension * 0.36f)
          drawCircle(accent, size.minDimension * 0.22f, center + knobOffset)
        }
      }
    }

    if (showPause) {
      IconButton(
        onClick = onPauseClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTagPrefix}_pause_btn"),
      ) {
        Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
      }
    }
  }
}
