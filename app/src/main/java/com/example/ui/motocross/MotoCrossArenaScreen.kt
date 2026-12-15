package com.example.ui.motocross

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.MotoCrossPaletteId
import com.example.model.MotoCrossSettings
import com.example.motocross.MotoCrossEngine
import com.example.motocross.MotoCrossSnapshot
import com.example.motocross.MotoObstacleKind
import com.example.motocross.MotoRiderSnapshot
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.sin

@Composable
fun MotoCrossArenaScreen(
  settings: MotoCrossSettings,
  snapshot: MotoCrossSnapshot,
  onShiftLane: (isP1: Boolean, delta: Int) -> Unit,
  onControlsChanged: (isP1: Boolean, gas: Boolean?, turbo: Boolean?, wheelie: Boolean?) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.railColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    // Vertical Split Down the Exact Center:
    // Left half belongs to P1 (+90° -> P1 sits on Left side of phone, side facing away toward center)
    // Right half belongs to P2 (-90° in 2P -> P2 sits on Right side of phone facing center; +90° in 1P CPU for sideways handheld hold)
    Row(modifier = Modifier.fillMaxSize()) {
      RotatedHalfPanel(
        rotationDeg = 90f,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      ) {
        MotoSideDeckView(
          label = "P1",
          myRider = snapshot.p1,
          otherRider = snapshot.p2,
          myIsP1 = true,
          myColor = pal.p1Color,
          otherColor = pal.p2Color,
          snapshot = snapshot,
          palette = pal,
          artStyle = artStyle,
          sprites = sprites,
          isInteractive = true,
          tagPrefix = "moto_p1",
          onShiftLane = { d -> onShiftLane(true, d) },
          onControlsChanged = { g, t, w -> onControlsChanged(true, g, t, w) },
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Crisp Center Vertical Split Beam
      Box(
        modifier =
          Modifier
            .width(3.dp)
            .fillMaxHeight()
            .background(pal.rampStripe.copy(alpha = 0.85f)),
      )

      RotatedHalfPanel(
        rotationDeg = if (isTwoPlayer) -90f else 90f,
        modifier = Modifier.weight(1f).fillMaxHeight(),
      ) {
        MotoSideDeckView(
          label = oppLabel,
          myRider = snapshot.p2,
          otherRider = snapshot.p1,
          myIsP1 = false,
          myColor = pal.p2Color,
          otherColor = pal.p1Color,
          snapshot = snapshot,
          palette = pal,
          artStyle = artStyle,
          sprites = sprites,
          isInteractive = isTwoPlayer,
          tagPrefix = "moto_p2",
          onShiftLane = { d -> onShiftLane(false, d) },
          onControlsChanged = { g, t, w -> onControlsChanged(false, g, t, w) },
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    // Compact Pause button straddling the center divider near the top edge
    IconButton(
      onClick = onPauseClick,
      modifier =
        Modifier
          .align(Alignment.TopCenter)
          .padding(top = 6.dp)
          .minimumInteractiveComponentSize()
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.80f))
          .border(1.5.dp, pal.rampStripe.copy(alpha = 0.85f), CircleShape)
          .testTag("moto_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White)
    }

    RetroArtToggleChip(
      accent = pal.rampStripe,
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
    )
  }
}

/**
 * Measures content with swapped width/height constraints so the player gets a true wide landscape
 * layout along their own edge of the phone, then rotates around exact center cleanly without overflow.
 */
@Composable
private fun RotatedHalfPanel(
  rotationDeg: Float,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier = modifier.clipToBounds(),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier
          .layout { measurable, constraints ->
            val swapped =
              constraints.copy(
                minWidth = constraints.minHeight,
                maxWidth = constraints.maxHeight,
                minHeight = constraints.minWidth,
                maxHeight = constraints.maxWidth,
              )
            val placeable = measurable.measure(swapped)
            layout(placeable.height, placeable.width) {
              val dx = (placeable.height - placeable.width) / 2
              val dy = (placeable.width - placeable.height) / 2
              placeable.place(dx, dy)
            }
          }
          .graphicsLayer { rotationZ = rotationDeg },
    ) {
      content()
    }
  }
}

@Composable
private fun MotoSideDeckView(
  label: String,
  myRider: MotoRiderSnapshot,
  otherRider: MotoRiderSnapshot,
  myIsP1: Boolean,
  myColor: Color,
  otherColor: Color,
  snapshot: MotoCrossSnapshot,
  palette: MotoCrossPaletteId,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  isInteractive: Boolean,
  tagPrefix: String,
  onShiftLane: (Int) -> Unit,
  onControlsChanged: (gas: Boolean?, turbo: Boolean?, wheelie: Boolean?) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .background(palette.railColor)
        .padding(horizontal = 8.dp, vertical = 5.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Left Hand Ergonomic Arcade Cluster: Wheelie Pad + Lane Up/Down Buttons
    if (isInteractive) {
      Row(
        modifier =
          Modifier
            .width(126.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.58f))
            .border(1.dp, myColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        HoldArcadePad(
          label = "TILT\nUP",
          active = myRider.wheelieHeld,
          baseColor = palette.rampStripe,
          testTag = "${tagPrefix}_wheelie",
          onHoldChange = { held -> onControlsChanged(null, null, held) },
          modifier = Modifier.weight(0.95f).fillMaxHeight(),
        )

        Column(
          modifier = Modifier.weight(1.05f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          InstantTapPad(
            label = "▲",
            subLabel = "LANE",
            baseColor = myColor,
            testTag = "${tagPrefix}_up",
            onPressDown = { onShiftLane(-1) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
          InstantTapPad(
            label = "▼",
            subLabel = "LANE",
            baseColor = myColor,
            testTag = "${tagPrefix}_down",
            onPressDown = { onShiftLane(1) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }
      }
    } else {
      Box(
        modifier =
          Modifier
            .width(96.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, myColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("CPU", style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = myColor)
          Text("PILOT", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color.White)
          Spacer(Modifier.height(4.dp))
          Text(
            if (myRider.turboHeld) "TURBO!" else "RUN",
            style = MonoTabularStyle.copy(fontSize = 9.sp),
            color = palette.rampStripe,
          )
        }
      }
    }

    // Center Wide Side-Scrolling Excitebike Track + Compact Top HUD
    Column(
      modifier = Modifier.weight(1f).fillMaxHeight(),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      // Compact Landscape HUD Bar (Lap, Temp Gauge, Progress Track, Clock)
      val heatColor =
        when {
          myRider.overheated -> Color(0xFFEF4444)
          myRider.heat > 0.72f -> Color(0xFFF59E0B)
          else -> palette.coolColor
        }
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(Color.Black.copy(alpha = 0.65f))
            .border(1.dp, myColor.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 12.sp), color = myColor)
        Text(
          "LAP ${myRider.lap.coerceAtMost(snapshot.targetLaps)}/${snapshot.targetLaps}",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
        )

        // Engine Temp Bar
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            if (myRider.overheated) "HOT!" else "TEMP",
            style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = heatColor,
          )
          Box(
            modifier =
              Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.White.copy(alpha = 0.16f)),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth(myRider.heat.coerceIn(0.02f, 1f))
                  .fillMaxHeight()
                  .background(heatColor),
            )
          }
        }

        // Lap Distance Progress Mini-Meter
        val lapProgress = (myRider.totalProgressDist / (snapshot.trackLength * snapshot.targetLaps).coerceAtLeast(1f)).coerceIn(0f, 1f)
        Text(
          "${(lapProgress * 100).toInt()}%",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = palette.rampStripe,
        )
        Text(
          "${"%.1f".format(snapshot.elapsedSec)}s",
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = Color(0xFFCBD5E1),
        )
      }

      // Side-Scrolling 4-Lane NES Excitebike Viewport (also supports vertical lane swipe)
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .border(1.5.dp, myColor.copy(alpha = 0.55f), RoundedCornerShape(11.dp))
            .then(
              if (isInteractive) {
                Modifier.pointerInput(Unit) {
                  awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var accDy = 0f
                    var prevY = down.position.y
                    while (true) {
                      val ev = awaitPointerEvent()
                      val pt = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull()
                      if (pt == null || !pt.pressed) break
                      accDy += pt.position.y - prevY
                      prevY = pt.position.y
                      if (accDy > 34f) {
                        onShiftLane(1)
                        accDy = 0f
                      } else if (accDy < -34f) {
                        onShiftLane(-1)
                        accDy = 0f
                      }
                    }
                  }
                }
              } else {
                Modifier
              },
            ),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height
          val viewSpan = 16.5f // horizontal track units visible in side-scrolling view
          val camStart = myRider.dist - 2.3f

          // Top stadium sky + rail strip, bottom 4 horizontal dirt lanes
          val railH = h * 0.16f
          val trackH = h - railH
          val laneH = trackH / MotoCrossEngine.LANES

          drawRect(palette.railColor, Offset.Zero, Size(w, railH))
          // Stadium fence posts & crowd dots scrolling smoothly right-to-left
          val postSpacing = 2.2f
          val firstPost = (camStart / postSpacing).toInt() - 1
          for (p in firstPost..(firstPost + 12)) {
            val worldD = p * postSpacing
            val xFrac = (worldD - camStart) / viewSpan
            val px = xFrac * w
            if (px in -20f..(w + 20f)) {
              drawRect(Color.White.copy(alpha = 0.38f), Offset(px - 2f, railH * 0.25f), Size(4f, railH * 0.72f))
              drawCircle(
                color = if (p % 2 == 0) palette.rampStripe.copy(alpha = 0.5f) else myColor.copy(alpha = 0.45f),
                radius = 3.dp.toPx(),
                center = Offset(px + 10f, railH * 0.42f),
              )
            }
          }
          // Upper border line separating stadium rail from lane 0
          drawLine(
            color = palette.rampStripe.copy(alpha = 0.7f),
            start = Offset(0f, railH),
            end = Offset(w, railH),
            strokeWidth = 2.dp.toPx(),
          )

          // 4 Horizontal Dirt Lanes
          for (lane in 0 until MotoCrossEngine.LANES) {
            val ly = railH + lane * laneH
            drawRect(
              color = if (lane % 2 == 0) palette.dirtLight else palette.dirtDark,
              topLeft = Offset(0f, ly),
              size = Size(w, laneH + 1f),
            )
            if (lane > 0) {
              drawLine(
                color = Color.White.copy(alpha = 0.26f),
                start = Offset(0f, ly),
                end = Offset(w, ly),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 16f), phase = (camStart * 55f) % 34f),
              )
            }
          }

          // Helper for wrapping world track positions cleanly across lap boundary
          fun distToScreenX(d: Float): List<Float> {
            val res = mutableListOf<Float>()
            for (lapOffset in listOf(0f, snapshot.trackLength, -snapshot.trackLength)) {
              val wd = d + lapOffset
              if (wd >= camStart - 2f && wd <= camStart + viewSpan + 2f) {
                res.add(((wd - camStart) / viewSpan) * w)
              }
            }
            return res
          }

          // Checkered Start/Finish Line across all 4 dirt lanes
          for (fx in distToScreenX(0f)) {
            val sq = trackH / 8f
            for (i in 0 until 8) {
              drawRect(
                color = if (i % 2 == 0) Color.White else Color.Black,
                topLeft = Offset(fx - 6f, railH + i * sq),
                size = Size(12f, sq),
              )
            }
          }

          // Draw track features (ramps, mud, hurdles, cool boost strips) horizontally
          for (f in snapshot.features) {
            val baseY = railH + f.laneStart * laneH + 2f
            val spanH = (f.laneEnd - f.laneStart + 1) * laneH - 4f
            val lenPx = (f.length / viewSpan) * w
            for (leftX in distToScreenX(f.dist)) {
              when (f.kind) {
                MotoObstacleKind.RAMP_SMALL, MotoObstacleKind.RAMP_BIG -> {
                  val isBig = f.kind == MotoObstacleKind.RAMP_BIG
                  // Angled wedge ramp graphic
                  val rampPath =
                    Path().apply {
                      moveTo(leftX, baseY + spanH)
                      lineTo(leftX + lenPx, baseY + spanH)
                      lineTo(leftX + lenPx, baseY + spanH * (if (isBig) 0.14f else 0.30f))
                      lineTo(leftX, baseY + spanH * 0.72f)
                      close()
                    }
                  drawRoundRect(
                    color = palette.rampColor,
                    topLeft = Offset(leftX, baseY + 2f),
                    size = Size(lenPx, spanH - 4f),
                    cornerRadius = CornerRadius(4f, 4f),
                  )
                  drawPath(rampPath, palette.rampStripe.copy(alpha = 0.25f))
                  // Bright launch lip on right edge of ramp
                  drawRect(palette.rampStripe, Offset(leftX + lenPx - (if (isBig) 7f else 5f), baseY + 2f), Size(if (isBig) 7f else 5f, spanH - 4f))
                  // Forward launch chevron arrows
                  val midY = baseY + spanH * 0.5f
                  drawLine(Color.White.copy(alpha = 0.75f), Offset(leftX + lenPx * 0.25f, midY - spanH * 0.2f), Offset(leftX + lenPx * 0.65f, midY), 2.5f)
                  drawLine(Color.White.copy(alpha = 0.75f), Offset(leftX + lenPx * 0.25f, midY + spanH * 0.2f), Offset(leftX + lenPx * 0.65f, midY), 2.5f)
                }
                MotoObstacleKind.MUD_PATCH -> {
                  drawRoundRect(
                    color = Color(0xFF3E2723),
                    topLeft = Offset(leftX, baseY + 3f),
                    size = Size(lenPx, spanH - 6f),
                    cornerRadius = CornerRadius(12f, 12f),
                  )
                }
                MotoObstacleKind.HURDLE_BAR -> {
                  drawRect(Color(0xFFFACC15), Offset(leftX, baseY + 2f), Size(7f, spanH - 4f))
                  drawRect(Color(0xFFEF4444), Offset(leftX, baseY + spanH * 0.25f), Size(7f, spanH * 0.5f))
                }
                MotoObstacleKind.COOL_STRIP -> {
                  drawRoundRect(
                    color = palette.coolColor.copy(alpha = 0.90f),
                    topLeft = Offset(leftX, baseY + 4f),
                    size = Size(lenPx, spanH - 8f),
                    cornerRadius = CornerRadius(6f, 6f),
                  )
                  // Triple chevrons pointing right (>>)
                  val midY = baseY + spanH * 0.5f
                  for (col in 0..2) {
                    val cx = leftX + lenPx * (0.24f + col * 0.24f)
                    drawLine(Color.White, Offset(cx - 5f, midY - laneH * 0.22f), Offset(cx + 4f, midY), 2.5f, StrokeCap.Round)
                    drawLine(Color.White, Offset(cx - 5f, midY + laneH * 0.22f), Offset(cx + 4f, midY), 2.5f, StrokeCap.Round)
                  }
                }
              }
            }
          }

          // Draw Opponent Bike if visible in the same horizontal stretch of track
          val relOther = otherRider.totalProgressDist - myRider.totalProgressDist
          if (relOther in -2.2f..viewSpan) {
            val ox = ((2.3f + relOther) / viewSpan) * w
            val oy = railH + (otherRider.visualLaneX + 0.54f) * laneH
            drawSideDirtBike(ox, oy, laneH * 0.85f, otherRider, otherColor, alphaMult = 0.82f, artStyle = artStyle, sprites = sprites, isP1 = !myIsP1)
          }

          // Draw Player's Own Side-View Bike anchored cleanly on the left third of POV camera
          val myScreenX = (2.3f / viewSpan) * w
          val myScreenY = railH + (myRider.visualLaneX + 0.54f) * laneH
          drawSideDirtBike(myScreenX, myScreenY, laneH * 0.92f, myRider, myColor, alphaMult = 1f, artStyle = artStyle, sprites = sprites, isP1 = myIsP1)
        }

        if (myRider.statusText.isNotEmpty()) {
          Text(
            text = myRider.statusText,
            style = ScoreboardDisplayStyle.copy(fontSize = 11.sp),
            color = if (myRider.overheated || myRider.stumbleTimer > 0f) Color(0xFFFCA5A5) else palette.rampStripe,
            modifier =
              Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.Black.copy(alpha = 0.78f))
                .padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }
    }

    // Right Hand Ergonomic Arcade Pedals: GAS (A) & TURBO (B) side-by-side
    if (isInteractive) {
      Row(
        modifier =
          Modifier
            .width(126.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.58f))
            .border(1.dp, myColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        HoldArcadePad(
          label = "GAS\n(A)",
          active = myRider.gasHeld,
          baseColor = Color(0xFF22C55E),
          testTag = "${tagPrefix}_gas",
          onHoldChange = { held -> onControlsChanged(held, null, null) },
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
        HoldArcadePad(
          label = "TURBO\n(B)",
          active = myRider.turboHeld,
          baseColor = Color(0xFFEF4444),
          testTag = "${tagPrefix}_turbo",
          onHoldChange = { held -> onControlsChanged(null, held, null) },
          modifier = Modifier.weight(1f).fillMaxHeight(),
        )
      }
    }
  }
}

@Composable
private fun InstantTapPad(
  label: String,
  subLabel: String,
  baseColor: Color,
  testTag: String,
  onPressDown: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .testTag(testTag)
        .clip(RoundedCornerShape(9.dp))
        .background(baseColor.copy(alpha = 0.24f))
        .border(1.5.dp, baseColor, RoundedCornerShape(9.dp))
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            onPressDown()
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
      Text(subLabel, style = MonoTabularStyle.copy(fontSize = 8.sp), color = Color(0xFFE2E8F0))
    }
  }
}

@Composable
private fun HoldArcadePad(
  label: String,
  active: Boolean,
  baseColor: Color,
  testTag: String,
  onHoldChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .testTag(testTag)
        .clip(RoundedCornerShape(10.dp))
        .background(if (active) baseColor else baseColor.copy(alpha = 0.24f))
        .border(1.5.dp, baseColor, RoundedCornerShape(10.dp))
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            onHoldChange(true)
            while (true) {
              val ev = awaitPointerEvent()
              val pt = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull()
              if (pt == null || !pt.pressed) {
                onHoldChange(false)
                break
              }
              pt.consume()
            }
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
      color = if (active) Color.Black else Color.White,
    )
  }
}

private fun DrawScope.drawSideDirtBike(
  cx: Float,
  groundY: Float,
  bikeScale: Float,
  rider: MotoRiderSnapshot,
  color: Color,
  alphaMult: Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  isP1: Boolean,
) {
  // Ground shadow stays pinned to rider's lane dirt surface while bike launches upward in air!
  val airLiftPx = rider.z * bikeScale * 1.15f
  val shadowScale = (1f - rider.z * 0.25f).coerceIn(0.45f, 1f)
  drawOval(
    color = Color.Black.copy(alpha = 0.45f * alphaMult),
    topLeft = Offset(cx - bikeScale * 0.52f * shadowScale, groundY - bikeScale * 0.14f * shadowScale),
    size = Size(bikeScale * 1.04f * shadowScale, bikeScale * 0.28f * shadowScale),
  )

  val bikeY = groundY - airLiftPx
  val flashAlpha = if (rider.stumbleTimer > 0f && ((rider.stumbleTimer * 12f).toInt() % 2 == 0)) 0.45f else 1f
  val alpha = alphaMult * flashAlpha
  val pitchAngleDeg = rider.pitch * 36f // negative pitch tilts nose UP (wheelie!)

  // Turbo exhaust flame trailing behind rear tire
  if (rider.turboHeld && !rider.overheated && rider.stumbleTimer <= 0f) {
    val flicker = 0.85f + 0.30f * sin(rider.totalProgressDist * 28f)
    drawCircle(
      color = Color(0xFFFACC15).copy(alpha = 0.88f * alpha),
      radius = bikeScale * 0.20f * flicker,
      center = Offset(cx - bikeScale * 0.62f, bikeY - bikeScale * 0.12f),
    )
    drawCircle(
      color = Color(0xFFF97316).copy(alpha = 0.72f * alpha),
      radius = bikeScale * 0.13f * flicker,
      center = Offset(cx - bikeScale * 0.78f, bikeY - bikeScale * 0.10f),
    )
  }

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val bounce = if (rider.z <= 0.02f) sin(rider.totalProgressDist * 16f) * bikeScale * 0.05f else 0f
    val sprSize = bikeScale * 1.52f
    drawCrispSpriteCentered(
      bitmap = sprites.moto(artStyle, isP1),
      center = Offset(cx, bikeY - bikeScale * 0.44f + bounce),
      widthPx = sprSize,
      heightPx = sprSize,
      rotationDegrees = pitchAngleDeg,
      alpha = alpha,
    )
    return
  }

  rotate(degrees = pitchAngleDeg, pivot = Offset(cx - bikeScale * 0.15f, bikeY)) {
    val wheelR = bikeScale * 0.22f
    val rearWheelC = Offset(cx - bikeScale * 0.34f, bikeY - wheelR * 0.2f)
    val frontWheelC = Offset(cx + bikeScale * 0.36f, bikeY - wheelR * 0.2f)

    // Back & Front Knobby Tires
    drawCircle(Color(0xFF0F172A).copy(alpha = alpha), wheelR, rearWheelC)
    drawCircle(Color(0xFF94A3B8).copy(alpha = alpha), wheelR * 0.48f, rearWheelC)
    drawCircle(Color(0xFF0F172A).copy(alpha = alpha), wheelR, frontWheelC)
    drawCircle(Color(0xFF94A3B8).copy(alpha = alpha), wheelR * 0.48f, frontWheelC)

    // Bike Chassis & Forks facing RIGHT
    drawLine(
      color = Color.White.copy(alpha = alpha),
      start = Offset(cx + bikeScale * 0.14f, bikeY - bikeScale * 0.44f),
      end = frontWheelC,
      strokeWidth = 3.5f,
      cap = StrokeCap.Round,
    )
    drawRoundRect(
      color = color.copy(alpha = alpha),
      topLeft = Offset(cx - bikeScale * 0.36f, bikeY - bikeScale * 0.38f),
      size = Size(bikeScale * 0.58f, bikeScale * 0.24f),
      cornerRadius = CornerRadius(6f, 6f),
    )

    // Rider Torso & Helmet with Visor facing forward
    val helmetC = Offset(cx + bikeScale * 0.02f, bikeY - bikeScale * 0.64f)
    drawLine(
      color = color.copy(alpha = alpha),
      start = Offset(cx - bikeScale * 0.12f, bikeY - bikeScale * 0.34f),
      end = helmetC,
      strokeWidth = bikeScale * 0.18f,
      cap = StrokeCap.Round,
    )
    drawCircle(Color.White.copy(alpha = alpha), bikeScale * 0.18f, helmetC)
    drawCircle(Color(0xFF0F172A).copy(alpha = alpha), bikeScale * 0.18f, helmetC, style = Stroke(2f))
    // Visor
    drawRect(
      color = Color(0xFF0F172A).copy(alpha = alpha),
      topLeft = Offset(helmetC.x + bikeScale * 0.04f, helmetC.y - bikeScale * 0.07f),
      size = Size(bikeScale * 0.13f, bikeScale * 0.08f),
    )
  }
}
