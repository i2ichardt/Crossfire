package com.example.ui.bowling

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.drawscope.rotate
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
import kotlin.math.hypot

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
    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
    label = "bowlTableRotation",
  )

  var dragStart by remember { mutableStateOf<Offset?>(null) }
  var dragCurr by remember { mutableStateOf<Offset?>(null) }

  val canBowl =
    !snapshot.ballRolling &&
      !snapshot.framePauseActive &&
      snapshot.winnerIsP1 == null &&
      !snapshot.matchEndedTie &&
      (snapshot.activePlayerIsP1 || isTwoPlayer)

  val latestCanBowl by rememberUpdatedState(canBowl)
  val latestOnThrow by rememberUpdatedState(onThrowBall)

  val activeColor = if (snapshot.activePlayerIsP1) pal.p1Ball else pal.p2Ball
  val activeLabel = if (snapshot.activePlayerIsP1) "PLAYER 1" else oppLabel
  val pbr = rememberPbrMaterials()

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.venueBg, pal.pinDeck)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 580.dp)
          .graphicsLayer { rotationZ = animatedRotation }
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      // TOP BOWLING SCOREBOARD HEADER
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.5.dp, activeColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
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
            "P1: ${snapshot.p1Score}   ·   $oppLabel: ${snapshot.p2Score}   ·   PINS ${snapshot.standingCount}",
            style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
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
                  .background(pal.strikeGold.copy(alpha = 0.16f))
                  .border(1.dp, pal.strikeGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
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
              Icon(Icons.Filled.ScreenRotation, contentDescription = "Toggle Turn Rotation", tint = pal.strikeGold, modifier = Modifier.size(14.dp))
              Text(
                if (settings.turnMode == BowlingTurnMode.ROTATE_TO_FACE) "ROTATE" else "PASS",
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

      // COMPACT LIVE FRAME GRID FOR ACTIVE BOWLER
      BowlingFrameStrip(
        label = if (snapshot.activePlayerIsP1) "P1" else oppLabel,
        frames = if (snapshot.activePlayerIsP1) snapshot.p1Frames else snapshot.p2Frames,
        currentFrame = snapshot.currentFrame,
        accent = activeColor,
        gold = pal.strikeGold,
      )

      // BOWLING ALLEY LANE CANVAS
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(
          modifier =
            Modifier
              .aspectRatio(BowlingEngine.LANE_W / BowlingEngine.LANE_H)
              .fillMaxSize()
              .clip(RoundedCornerShape(18.dp))
              .border(2.5.dp, activeColor.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
              .testTag("bowl_lane_canvas")
              .pointerInput(Unit) {
                detectDragGestures(
                  onDragStart = { offset ->
                    if (!latestCanBowl) return@detectDragGestures
                    dragStart = offset
                    dragCurr = offset
                  },
                  onDrag = { change, _ ->
                    if (dragStart != null) {
                      change.consume()
                      dragCurr = change.position
                    }
                  },
                  onDragEnd = {
                    val s = dragStart
                    val e = dragCurr
                    dragStart = null
                    dragCurr = null
                    if (s != null && e != null && latestCanBowl) {
                      val dx = s.x - e.x
                      val dy = s.y - e.y
                      val maxDrag = size.width * 0.34f
                      val pwr = (hypot(dx, dy) / maxDrag).coerceIn(0f, 1f)
                      if (pwr >= 0.08f && dy < 0f) {
                        latestOnThrow(dx, dy, pwr)
                      }
                    }
                  },
                  onDragCancel = {
                    dragStart = null
                    dragCurr = null
                  },
                )
              },
        ) {
          val w = size.width
          val h = size.height
          val sx = w / BowlingEngine.LANE_W
          val sy = h / BowlingEngine.LANE_H

          val gutL = BowlingEngine.GUTTER_L * sx
          val gutR = BowlingEngine.GUTTER_R * sx
          val laneW = gutR - gutL

          // 1. Brushed Metallic Gutters
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.METAL,
            tintColor = pal.gutterColor,
            tintAlpha = 0.64f,
            aoVignetteStrength = 0.45f,
          )

          // 2. Lacquered Hardwood Maple Planks + Oil Gloss Reflection Strip + Pin Deck
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.WOOD,
            tintColor = pal.laneWood,
            tintAlpha = 0.34f,
            topLeft = Offset(gutL, 0f),
            rectSize = Size(laneW, h),
            keyLightStrength = 0.28f,
            aoVignetteStrength = 0.26f,
          )
          val plankCount = 7
          val plankW = laneW / plankCount
          for (i in 0 until plankCount step 2) {
            drawRect(pal.lanePlankAlt.copy(alpha = 0.26f), Offset(gutL + i * plankW, 0f), Size(plankW, h))
          }
          // Specular clear-coat oil sheen down lane center
          drawRect(
            brush =
              Brush.horizontalGradient(
                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), Color.Transparent),
                startX = gutL + laneW * 0.15f,
                endX = gutR - laneW * 0.15f,
              ),
            topLeft = Offset(gutL, 0.38f * sy),
            size = Size(laneW, h - 0.38f * sy),
          )
          drawRect(pal.pinDeck.copy(alpha = 0.56f), Offset(gutL, 0f), Size(laneW, 0.40f * sy))

          // 3. PBR Metallic Bumper Rails or Gutter Rim Glow
          if (settings.variant == BowlingVariant.BUMPER_ARCADE) {
            drawPbrBeveledBlock(
              materials = pbr,
              kind = PbrMaterialKind.METAL,
              topLeft = Offset(gutL - 8f, 0f),
              rectSize = Size(10f, h * 0.88f),
              tintColor = pal.strikeGold,
              tintAlpha = 0.58f,
              cornerRadius = 4f,
            )
            drawPbrBeveledBlock(
              materials = pbr,
              kind = PbrMaterialKind.METAL,
              topLeft = Offset(gutR - 2f, 0f),
              rectSize = Size(10f, h * 0.88f),
              tintColor = pal.strikeGold,
              tintAlpha = 0.58f,
              cornerRadius = 4f,
            )
          } else {
            drawLine(Color.White.copy(alpha = 0.30f), Offset(gutL, 0f), Offset(gutL, h), 2.5f)
            drawLine(Color.White.copy(alpha = 0.30f), Offset(gutR, 0f), Offset(gutR, h), 2.5f)
          }

          // 4. Lane Alignment Arrows & Foul Line
          val arrowY = 0.94f * sy
          for (i in -2..2) {
            val ax = (0.50f + i * 0.075f) * sx
            val ay = arrowY + kotlin.math.abs(i) * 0.025f * sy
            val p = Path().apply {
              moveTo(ax, ay - 14f)
              lineTo(ax - 7f, ay + 6f)
              lineTo(ax + 7f, ay + 6f)
              close()
            }
            drawPath(p, pal.strikeGold.copy(alpha = 0.65f))
          }
          drawLine(Color(0xFFEF4444).copy(alpha = 0.78f), Offset(gutL, 1.24f * sy), Offset(gutR, 1.24f * sy), 4f)

          // 5. Curved Hook Aim Preview
          val dS = dragStart
          val dC = dragCurr
          if (dS != null && dC != null && canBowl) {
            val dx = dS.x - dC.x
            val dy = dS.y - dC.y
            val pwr = (hypot(dx, dy) / (w * 0.34f)).coerceIn(0f, 1f)
            if (dy < 0f && pwr >= 0.08f) {
              val pts = computePreview(dx, dy, pwr)
              if (pts.size >= 2) {
                val p = Path().apply {
                  moveTo(pts[0].first * sx, pts[0].second * sy)
                  for (k in 1 until pts.size) lineTo(pts[k].first * sx, pts[k].second * sy)
                }
                val aimColor = if (pwr > 0.78f) pal.strikeGold else activeColor
                drawPath(
                  path = p,
                  color = aimColor,
                  style = Stroke(width = 5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))),
                )
              }
            }
          }

          // 6. Draw 10 Glossy 3D Ceramic Bowling Pins
          val pinR = BowlingEngine.PIN_RADIUS * sx
          for (pin in snapshot.pins) {
            if (pin.fallenAlpha <= 0f) continue
            val pc = Offset(pin.x * sx, pin.y * sy)
            drawPbrBowlingPin(
              center = pc,
              pinR = pinR,
              standing = pin.standing,
              tiltDeg = pin.tiltDeg,
              fallenAlpha = pin.fallenAlpha,
            )
          }

          // 7. Draw 3D Pearlized PBR Bowling Ball
          val ballCenter = Offset(snapshot.ballX * sx, snapshot.ballY * sy)
          val ballR = BowlingEngine.BALL_RADIUS * sx
          if (canBowl) {
            drawCircle(activeColor.copy(alpha = 0.26f), ballR * 1.65f, ballCenter)
          }
          drawPbrSphere(
            center = ballCenter,
            radius = ballR,
            baseColor = activeColor,
            metallic = true,
            isBowlingBall = true,
          )
        }
      }

      // APPROACH LINE-UP & SPIN HOOK CONTROLS
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.50f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("POS", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color(0xFF94A3B8))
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
          if (dragStart != null && dragCurr != null) {
            val dist = hypot(dragStart!!.x - dragCurr!!.x, dragStart!!.y - dragCurr!!.y)
            val pct = ((dist / 320f) * 100f).toInt().coerceIn(0, 100)
            "POWER $pct% · RELEASE TO BOWL!"
          } else if (canBowl) {
            "$activeLabel · ADJUST POS/HOOK & PULL BACK ON LANE TO THROW!"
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
        .background(Color.Black.copy(alpha = 0.42f))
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
            .background(if (active) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
            .border(1.dp, if (active) gold else Color.White.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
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
