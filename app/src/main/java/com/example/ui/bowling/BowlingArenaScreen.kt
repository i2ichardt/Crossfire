package com.example.ui.bowling

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bowling.BowlingEngine
import com.example.bowling.BowlingFrameCell
import com.example.bowling.BowlingSnapshot
import com.example.model.BowlingSettings
import com.example.model.BowlingTurnMode
import com.example.model.BowlingVariant
import com.example.model.GameMode
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrBowlingPin
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun BowlingArenaScreen(
  settings: BowlingSettings,
  snapshot: BowlingSnapshot,
  computePreview: (Float, Float, Float) -> List<Pair<Float, Float>>,
  onSetApproachX: (Float) -> Unit,
  onSetSpinHook: (Float) -> Unit,
  onThrowBall: (dirX: Float, dirY: Float, power01: Float) -> Unit,
  onToggleTurnMode: (BowlingTurnMode) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"
  val shouldFlipForP2 = isTwoPlayer && settings.turnMode == BowlingTurnMode.ROTATE_TO_FACE && !snapshot.activePlayerIsP1

  val animatedRotation by animateFloatAsState(
    targetValue = if (shouldFlipForP2) 180f else 0f,
    animationSpec = tween(durationMillis = 640, easing = FastOutSlowInEasing),
    label = "bowlTableRotation",
  )

  // Subtle physical table-spin zoom dip at 90 degrees so the 180-degree flip feels unmistakable
  val flipMidProgress = sin((animatedRotation / 180f) * PI).toFloat().coerceIn(0f, 1f)
  val flipScale = 1f - flipMidProgress * 0.09f

  var showTurnBanner by remember { mutableStateOf(false) }
  var prevPlayerP1 by remember { mutableStateOf(snapshot.activePlayerIsP1) }
  LaunchedEffect(snapshot.activePlayerIsP1, isTwoPlayer) {
    if (isTwoPlayer && snapshot.activePlayerIsP1 != prevPlayerP1) {
      prevPlayerP1 = snapshot.activePlayerIsP1
      showTurnBanner = true
      delay(1050L)
      showTurnBanner = false
    } else {
      prevPlayerP1 = snapshot.activePlayerIsP1
    }
  }

  var dragStart by remember { mutableStateOf<Offset?>(null) }
  var dragCurr by remember { mutableStateOf<Offset?>(null) }
  var draggingApproach by remember { mutableStateOf(false) }

  val canBowl =
    !snapshot.ballRolling &&
      !snapshot.framePauseActive &&
      snapshot.winnerIsP1 == null &&
      !snapshot.matchEndedTie &&
      (snapshot.activePlayerIsP1 || isTwoPlayer)

  val latestCanBowl by rememberUpdatedState(canBowl)
  val latestOnThrow by rememberUpdatedState(onThrowBall)
  val latestOnSetApproach by rememberUpdatedState(onSetApproachX)

  val activeColor = if (snapshot.activePlayerIsP1) pal.p1Ball else pal.p2Ball
  val activeLabel = if (snapshot.activePlayerIsP1) "PLAYER 1" else oppLabel
  val pbr = rememberPbrMaterials()

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.venueBg, pal.pinDeck))),
  ) {
    // Full-screen rotatable stage so each player gets the ENTIRE display facing them on their turn
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .graphicsLayer {
            rotationZ = animatedRotation
            scaleX = flipScale
            scaleY = flipScale
          },
    ) {
      // FULL-SCREEN EDGE-TO-EDGE BOWLING ALLEY CANVAS
      Canvas(
        modifier =
          Modifier
            .fillMaxSize()
            .testTag("bowl_lane_canvas")
            .pointerInput(Unit) {
              detectDragGestures(
                onDragStart = { offset ->
                  if (!latestCanBowl) return@detectDragGestures
                  val approachTopY = size.height * 0.78f
                  val ballPxX = snapshot.approachX * size.width
                  // Touching horizontally near the bottom approach strip lets you slide the ball directly
                  if (offset.y >= approachTopY && abs(offset.x - ballPxX) < size.width * 0.22f) {
                    draggingApproach = false
                  } else {
                    draggingApproach = false
                  }
                  dragStart = offset
                  dragCurr = offset
                },
                onDrag = { change, _ ->
                  val s = dragStart ?: return@detectDragGestures
                  change.consume()
                  val pos = change.position
                  dragCurr = pos
                  // If user drags mostly horizontally in the bottom approach band, slide ball line-up live
                  val dx = pos.x - s.x
                  val dy = pos.y - s.y
                  if (!draggingApproach && s.y >= size.height * 0.76f && abs(dx) > 18f && abs(dy) < 22f) {
                    draggingApproach = true
                  }
                  if (draggingApproach) {
                    val normX = (pos.x / size.width.coerceAtLeast(1)).coerceIn(0.18f, 0.82f)
                    latestOnSetApproach(normX)
                  }
                },
                onDragEnd = {
                  val s = dragStart
                  val e = dragCurr
                  val wasSlide = draggingApproach
                  dragStart = null
                  dragCurr = null
                  draggingApproach = false
                  if (!wasSlide && s != null && e != null && latestCanBowl) {
                    val deltaX = e.x - s.x
                    val deltaY = e.y - s.y
                    val maxDrag = size.width * 0.42f
                    val dist = hypot(deltaX, deltaY)
                    val pwr = (dist / maxDrag).coerceIn(0f, 1f)
                    if (pwr >= 0.08f) {
                      if (deltaY < -14f) {
                        // Intuitive SWIPE UP toward the pins!
                        latestOnThrow(deltaX, deltaY, pwr)
                      } else if (deltaY > 14f) {
                        // Classic SLINGSHOT PULL-BACK toward bottom!
                        latestOnThrow(-deltaX, -deltaY, pwr)
                      }
                    }
                  }
                },
                onDragCancel = {
                  dragStart = null
                  dragCurr = null
                  draggingApproach = false
                },
              )
            },
      ) {
        val w = size.width
        val h = size.height
        // Map BowlingEngine coordinates (LANE_W=1.0, LANE_H=1.56) into full-bleed viewport with safe top/bottom bands
        val topPad = h * 0.14f
        val botPad = h * 0.11f
        val usableH = (h - topPad - botPad).coerceAtLeast(100f)
        val sx = w / BowlingEngine.LANE_W
        val sy = usableH / BowlingEngine.LANE_H
        fun mapX(lx: Float): Float = lx * sx
        fun mapY(ly: Float): Float = topPad + ly * sy

        val gutL = mapX(BowlingEngine.GUTTER_L)
        val gutR = mapX(BowlingEngine.GUTTER_R)
        val laneW = gutR - gutL

        // 1. Metallic gutters & venue side aprons filling full screen
        drawPbrTiledSurface(
          materials = pbr,
          kind = PbrMaterialKind.METAL,
          tintColor = pal.gutterColor,
          tintAlpha = 0.68f,
          aoVignetteStrength = 0.48f,
        )

        // Subtle recessed gutter trough shadows
        drawRect(
          Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent, Color.Black.copy(alpha = 0.45f))),
          topLeft = Offset(0f, 0f),
          size = Size(gutL, h),
        )
        drawRect(
          Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent, Color.Black.copy(alpha = 0.55f))),
          topLeft = Offset(gutR, 0f),
          size = Size(w - gutR, h),
        )

        // 2. Lacquered Hardwood Maple Lane Planks stretching full height
        drawPbrTiledSurface(
          materials = pbr,
          kind = PbrMaterialKind.WOOD,
          tintColor = pal.laneWood,
          tintAlpha = 0.34f,
          topLeft = Offset(gutL, 0f),
          rectSize = Size(laneW, h),
          keyLightStrength = 0.30f,
          aoVignetteStrength = 0.24f,
        )
        val plankCount = 9
        val plankW = laneW / plankCount
        for (i in 0 until plankCount step 2) {
          drawRect(pal.lanePlankAlt.copy(alpha = 0.25f), Offset(gutL + i * plankW, 0f), Size(plankW, h))
        }
        // Specular oil sheen strip down center of alley
        drawRect(
          brush =
            Brush.horizontalGradient(
              colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent),
              startX = gutL + laneW * 0.14f,
              endX = gutR - laneW * 0.14f,
            ),
          topLeft = Offset(gutL, mapY(0.36f)),
          size = Size(laneW, h - mapY(0.36f)),
        )

        // Pin Deck & dark sweep hood at top of alley
        drawRect(pal.pinDeck.copy(alpha = 0.62f), Offset(gutL, 0f), Size(laneW, mapY(0.39f)))
        drawLine(activeColor.copy(alpha = 0.55f), Offset(gutL, mapY(0.39f)), Offset(gutR, mapY(0.39f)), 3f)

        // 3. Bumper Rails or Gutter Rim Lighting
        if (settings.variant == BowlingVariant.BUMPER_ARCADE) {
          drawPbrBeveledBlock(
            materials = pbr,
            kind = PbrMaterialKind.METAL,
            topLeft = Offset(gutL - 10f, topPad * 0.6f),
            rectSize = Size(12f, mapY(1.25f) - topPad * 0.6f),
            tintColor = pal.strikeGold,
            tintAlpha = 0.62f,
            cornerRadius = 5f,
          )
          drawPbrBeveledBlock(
            materials = pbr,
            kind = PbrMaterialKind.METAL,
            topLeft = Offset(gutR - 2f, topPad * 0.6f),
            rectSize = Size(12f, mapY(1.25f) - topPad * 0.6f),
            tintColor = pal.strikeGold,
            tintAlpha = 0.62f,
            cornerRadius = 5f,
          )
        } else {
          drawLine(activeColor.copy(alpha = 0.35f), Offset(gutL, 0f), Offset(gutL, h), 3f)
          drawLine(activeColor.copy(alpha = 0.35f), Offset(gutR, 0f), Offset(gutR, h), 3f)
        }

        // 4. Lane Alignment Arrows, Approach Dots & Foul Line
        val arrowY = mapY(0.94f)
        for (i in -3..3) {
          val ax = mapX(0.50f + i * 0.068f)
          val ay = arrowY + abs(i) * 0.022f * sy
          val p =
            Path().apply {
              moveTo(ax, ay - 16f)
              lineTo(ax - 7.5f, ay + 7f)
              lineTo(ax + 7.5f, ay + 7f)
              close()
            }
          drawPath(p, pal.strikeGold.copy(alpha = 0.72f))
        }
        val foulY = mapY(1.22f)
        drawLine(Color(0xFFEF4444).copy(alpha = 0.85f), Offset(gutL, foulY), Offset(gutR, foulY), 4.5f)
        // Approach guide dots
        for (i in -3..3) {
          drawCircle(
            color = Color.White.copy(alpha = 0.38f),
            radius = 3.5f,
            center = Offset(mapX(0.50f + i * 0.07f), mapY(1.32f)),
          )
        }

        // 5. Curved Hook Aim Preview (works for both Swipe-Up and Pull-Back!)
        val dS = dragStart
        val dC = dragCurr
        if (!draggingApproach && dS != null && dC != null && canBowl) {
          val deltaX = dC.x - dS.x
          val deltaY = dC.y - dS.y
          val pwr = (hypot(deltaX, deltaY) / (w * 0.42f)).coerceIn(0f, 1f)
          val dirPair =
            when {
              deltaY < -14f -> deltaX to deltaY
              deltaY > 14f -> -deltaX to -deltaY
              else -> null
            }
          if (dirPair != null && pwr >= 0.08f) {
            val pts = computePreview(dirPair.first, dirPair.second, pwr)
            if (pts.size >= 2) {
              val p =
                Path().apply {
                  moveTo(mapX(pts[0].first), mapY(pts[0].second))
                  for (k in 1 until pts.size) lineTo(mapX(pts[k].first), mapY(pts[k].second))
                }
              val aimColor = if (pwr > 0.78f) pal.strikeGold else activeColor
              drawPath(
                path = p,
                color = aimColor,
                style =
                  Stroke(
                    width = 6f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)),
                  ),
              )
            }
          }
        }

        // 6. Draw 10 Glossy 3D Ceramic Bowling Pins
        val pinR = BowlingEngine.PIN_RADIUS * sx
        for (pin in snapshot.pins) {
          if (pin.fallenAlpha <= 0f) continue
          drawPbrBowlingPin(
            center = Offset(mapX(pin.x), mapY(pin.y)),
            pinR = pinR,
            standing = pin.standing,
            tiltDeg = pin.tiltDeg,
            fallenAlpha = pin.fallenAlpha,
          )
        }

        // 7. Draw 3D Pearlized PBR Bowling Ball
        val ballCenter = Offset(mapX(snapshot.ballX), mapY(snapshot.ballY))
        val ballR = BowlingEngine.BALL_RADIUS * sx
        if (canBowl) {
          drawCircle(activeColor.copy(alpha = 0.24f), ballR * 1.72f, ballCenter)
          drawCircle(activeColor.copy(alpha = 0.55f), ballR * 1.25f, ballCenter, style = Stroke(2.5f))
        }
        drawPbrSphere(
          center = ballCenter,
          radius = ballR,
          baseColor = activeColor,
          metallic = true,
          isBowlingBall = true,
        )

        // Strike / Spare Celebration Halo over pin deck
        if (snapshot.framePauseActive && (snapshot.statusBanner.contains("STRIKE") || snapshot.statusBanner.contains("SPARE"))) {
          val haloColor = if (snapshot.statusBanner.contains("STRIKE")) pal.strikeGold else activeColor
          drawRoundRect(
            color = haloColor.copy(alpha = 0.16f),
            topLeft = Offset(gutL + 8f, mapY(0.08f)),
            size = Size(laneW - 16f, mapY(0.34f) - mapY(0.08f)),
            cornerRadius = CornerRadius(18f, 18f),
          )
        }
      }

      // FLOATING TOP HUD OVERLAY (Scoreboard + Active Frame Strip)
      Column(
        modifier =
          Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.68f))
              .border(1.5.dp, activeColor.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
              .padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              snapshot.statusBanner,
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = pal.strikeGold,
              maxLines = 1,
            )
            Text(
              "P1 ${snapshot.p1Score}   VS   $oppLabel ${snapshot.p2Score}   ·   PINS ${snapshot.standingCount}",
              style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
              color = Color.White,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (isTwoPlayer) {
              Row(
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(pal.strikeGold.copy(alpha = 0.18f))
                    .border(1.dp, pal.strikeGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable {
                      val next =
                        if (settings.turnMode == BowlingTurnMode.ROTATE_TO_FACE) BowlingTurnMode.PASS_AND_PLAY
                        else BowlingTurnMode.ROTATE_TO_FACE
                      onToggleTurnMode(next)
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("bowl_turn_mode_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  Icons.Filled.ScreenRotation,
                  contentDescription = "Toggle 180 Degree Flip",
                  tint = pal.strikeGold,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  if (settings.turnMode == BowlingTurnMode.ROTATE_TO_FACE) "FLIP 180°" else "PASS",
                  style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                  color = pal.strikeGold,
                )
              }
            }
            IconButton(
              onClick = onPauseClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("bowl_pause_btn"),
            ) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause Bowling", tint = Color.White)
            }
          }
        }

        BowlingFrameStrip(
          label = if (snapshot.activePlayerIsP1) "P1" else oppLabel,
          frames = if (snapshot.activePlayerIsP1) snapshot.p1Frames else snapshot.p2Frames,
          currentFrame = snapshot.currentFrame,
          accent = activeColor,
          gold = pal.strikeGold,
        )
      }

      // FLOATING BOTTOM APPROACH & HOOK OVERLAY
      Column(
        modifier =
          Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.66f))
            .border(1.dp, activeColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("AIM", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color(0xFF94A3B8))
          Slider(
            value = snapshot.approachX,
            onValueChange = onSetApproachX,
            valueRange = 0.20f..0.80f,
            enabled = canBowl,
            colors = SliderDefaults.colors(thumbColor = activeColor, activeTrackColor = activeColor),
            modifier = Modifier.weight(1f).height(26.dp).testTag("bowl_pos_slider"),
          )
          Text("HOOK", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color(0xFF94A3B8))
          Slider(
            value = snapshot.spinHook,
            onValueChange = onSetSpinHook,
            valueRange = -1f..1f,
            enabled = canBowl,
            colors = SliderDefaults.colors(thumbColor = pal.strikeGold, activeTrackColor = pal.strikeGold),
            modifier = Modifier.weight(1f).height(26.dp).testTag("bowl_spin_slider"),
          )
        }
        val hint =
          if (!draggingApproach && dragStart != null && dragCurr != null) {
            val dist = hypot(dragCurr!!.x - dragStart!!.x, dragCurr!!.y - dragStart!!.y)
            val pct = ((dist / 360f) * 100f).toInt().coerceIn(0, 100)
            "POWER $pct% · RELEASE TO BOWL!"
          } else if (canBowl) {
            "$activeLabel · SWIPE UP OR PULL BACK TO BOWL!"
          } else {
            "PINS SETTLING..."
          }
        Text(
          hint,
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = Color(0xFFE2E8F0),
          maxLines = 1,
        )
      }

      // DRAMATIC TURN-FLIP CALLOUT BANNER
      AnimatedVisibility(
        visible = showTurnBanner,
        enter = fadeIn(tween(160)),
        exit = fadeOut(tween(260)),
        modifier = Modifier.align(Alignment.Center),
      ) {
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(18.dp))
              .background(Color.Black.copy(alpha = 0.84f))
              .border(2.dp, activeColor, RoundedCornerShape(18.dp))
              .padding(horizontal = 24.dp, vertical = 14.dp),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              "$activeLabel'S TURN",
              style = ScoreboardDisplayStyle.copy(fontSize = 22.sp),
              color = activeColor,
            )
            Text(
              if (settings.turnMode == BowlingTurnMode.ROTATE_TO_FACE) "FULL-SCREEN LANE FLIPPED TO FACE YOU"
              else "PASS DEVICE · FRAME ${snapshot.currentFrame}",
              style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
              color = pal.strikeGold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun BowlingFrameStrip(
  label: String,
  frames: List<BowlingFrameCell>,
  currentFrame: Int,
  accent: Color,
  gold: Color,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(Color.Black.copy(alpha = 0.56f))
        .padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = accent)
    frames.takeLast(5).forEach { cell ->
      val active = cell.frameNumber == currentFrame
      Column(
        modifier =
          Modifier
            .weight(1f)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f))
            .border(1.dp, if (active) gold else Color.White.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        val rollsStr =
          listOf(cell.roll1, cell.roll2, cell.roll3).filter { it.isNotEmpty() }.joinToString(" ").ifEmpty { "·" }
        Text(rollsStr, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1)
        Text(
          cell.cumulativeScore?.toString() ?: "--",
          style = MonoTabularStyle.copy(fontSize = 9.sp),
          color = gold,
        )
      }
    }
  }
}
