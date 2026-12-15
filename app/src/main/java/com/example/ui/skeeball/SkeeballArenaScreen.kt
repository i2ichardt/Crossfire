package com.example.ui.skeeball

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.SkeeballPaletteId
import com.example.model.SkeeballSettings
import com.example.skeeball.SkeeballEngine
import com.example.skeeball.SkeeballLaneSnapshot
import com.example.skeeball.SkeeballSnapshot
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun SkeeballArenaScreen(
  settings: SkeeballSettings,
  snapshot: SkeeballSnapshot,
  computePreview: (Float, Float, Float, Float) -> List<Pair<Float, Float>>,
  onLaunchBall: (isP1: Boolean, dirX: Float, dirY: Float, power01: Float, startXNorm: Float?) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  if (snapshot.isSplitRace) {
    // HEAD-TO-HEAD SIMULTANEOUS SPLIT-LANE RACE
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(pal.venueBg)
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Top half: P2 (rotated 180° in 2P Local so P2 plays facing their end)
        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        ) {
          SkeeballLaneCanvas(
            palette = pal,
            lane = snapshot.p2,
            accentColor = pal.p2Color,
            playerTag = oppLabel,
            canRoll =
              isTwoPlayer &&
                !snapshot.p2.ballRolling &&
                snapshot.winnerIsP1 == null &&
                !snapshot.matchEndedTie &&
                (snapshot.isTimedBlitz || snapshot.p2.ballsLeft > 0),
            isCompactSplit = true,
            computePreview = computePreview,
            onLaunch = { dx, dy, pwr, sx -> onLaunchBall(false, dx, dy, pwr, sx) },
            modifier = Modifier.fillMaxSize().testTag("skeeball_lane_p2"),
          )
        }

        // Center Scoreboard Divider
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(Color.Black.copy(alpha = 0.85f))
              .border(1.dp, pal.jackpotGold.copy(alpha = 0.65f))
              .padding(horizontal = 12.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("P1 ${snapshot.p1.score}", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.p1Color)
          val midText =
            if (snapshot.isTimedBlitz) {
              "${ceil(snapshot.timeRemainingSec).toInt()}s LEFT"
            } else {
              "BALLS ${snapshot.p1.ballsLeft} · ${snapshot.p2.ballsLeft}"
            }
          Text(midText, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = pal.jackpotGold)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("$oppLabel ${snapshot.p2.score}", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.p2Color)
            IconButton(
              onClick = onPauseClick,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("skeeball_pause_btn"),
            ) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause Skeeball", tint = Color.White)
            }
          }
        }

        // Bottom half: P1
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          SkeeballLaneCanvas(
            palette = pal,
            lane = snapshot.p1,
            accentColor = pal.p1Color,
            playerTag = "P1",
            canRoll =
              !snapshot.p1.ballRolling &&
                snapshot.winnerIsP1 == null &&
                !snapshot.matchEndedTie &&
                (snapshot.isTimedBlitz || snapshot.p1.ballsLeft > 0),
            isCompactSplit = true,
            computePreview = computePreview,
            onLaunch = { dx, dy, pwr, sx -> onLaunchBall(true, dx, dy, pwr, sx) },
            modifier = Modifier.fillMaxSize().testTag("skeeball_lane_p1"),
          )
        }
      }
    }
  } else {
    // FULL-SCREEN 180° FLIP-TO-FACE TURN DUEL
    val shouldFlip = isTwoPlayer && !snapshot.activePlayerIsP1
    val animatedRotation by animateFloatAsState(
      targetValue = if (shouldFlip) 180f else 0f,
      animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
      label = "skeeballFlipRotation",
    )
    val flipMid = sin((animatedRotation / 180f) * PI).toFloat().coerceIn(0f, 1f)
    val flipScale = 1f - flipMid * 0.08f

    var showTurnBanner by remember { mutableStateOf(false) }
    var prevP1 by remember { mutableStateOf(snapshot.activePlayerIsP1) }
    LaunchedEffect(snapshot.activePlayerIsP1, isTwoPlayer) {
      if (isTwoPlayer && snapshot.activePlayerIsP1 != prevP1) {
        prevP1 = snapshot.activePlayerIsP1
        showTurnBanner = true
        delay(1000L)
        showTurnBanner = false
      } else {
        prevP1 = snapshot.activePlayerIsP1
      }
    }

    val activeLane = if (snapshot.activePlayerIsP1) snapshot.p1 else snapshot.p2
    val activeColor = if (snapshot.activePlayerIsP1) pal.p1Color else pal.p2Color
    val activeLabel = if (snapshot.activePlayerIsP1) "PLAYER 1" else oppLabel
    val canRoll =
      !activeLane.ballRolling &&
        !snapshot.turnPauseActive &&
        snapshot.winnerIsP1 == null &&
        !snapshot.matchEndedTie &&
        (snapshot.activePlayerIsP1 || isTwoPlayer)

    Box(modifier = Modifier.fillMaxSize().background(pal.venueBg)) {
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
        SkeeballLaneCanvas(
          palette = pal,
          lane = activeLane,
          accentColor = activeColor,
          playerTag = activeLabel,
          canRoll = canRoll,
          isCompactSplit = false,
          computePreview = computePreview,
          onLaunch = { dx, dy, pwr, sx -> onLaunchBall(snapshot.activePlayerIsP1, dx, dy, pwr, sx) },
          modifier = Modifier.fillMaxSize().testTag("skeeball_lane_main"),
        )

        // Floating Top Arcade Marquee HUD
        Row(
          modifier =
            Modifier
              .align(Alignment.TopCenter)
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.safeDrawing)
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.72f))
              .border(1.5.dp, activeColor.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              snapshot.statusBanner,
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = pal.jackpotGold,
              maxLines = 1,
            )
            Text(
              "P1 ${snapshot.p1.score}  ·  $oppLabel ${snapshot.p2.score}  ·  BALLS ${activeLane.ballsLeft}",
              style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
              color = Color.White,
            )
          }
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("skeeball_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Skeeball", tint = Color.White)
          }
        }

        // Bottom Roll Hint Pill
        Box(
          modifier =
            Modifier
              .align(Alignment.BottomCenter)
              .windowInsetsPadding(WindowInsets.safeDrawing)
              .padding(bottom = 8.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.62f))
              .border(1.dp, activeColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
              .padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
          Text(
            if (canRoll) "$activeLabel · SWIPE UP TO ROLL UP THE RAMP!" else "SCORING...",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }

        // Dramatic Turn-Flip Banner
        AnimatedVisibility(
          visible = showTurnBanner,
          enter = fadeIn(tween(150)),
          exit = fadeOut(tween(240)),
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
              Text("$activeLabel'S TURN", style = ScoreboardDisplayStyle.copy(fontSize = 22.sp), color = activeColor)
              Text(
                "3-BALL VOLLEY · LANE FLIPPED!",
                style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = pal.jackpotGold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SkeeballLaneCanvas(
  palette: SkeeballPaletteId,
  lane: SkeeballLaneSnapshot,
  accentColor: Color,
  playerTag: String,
  canRoll: Boolean,
  isCompactSplit: Boolean,
  computePreview: (Float, Float, Float, Float) -> List<Pair<Float, Float>>,
  onLaunch: (dirX: Float, dirY: Float, power01: Float, startXNorm: Float?) -> Unit,
  modifier: Modifier = Modifier,
) {
  val pbr = rememberPbrMaterials()
  var dragStart by remember { mutableStateOf<Offset?>(null) }
  var dragCurr by remember { mutableStateOf<Offset?>(null) }

  val latestCanRoll by rememberUpdatedState(canRoll)
  val latestOnLaunch by rememberUpdatedState(onLaunch)

  val holeTextPaint = remember {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
  }
  val popupPaint = remember {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
  }

  Canvas(
    modifier =
      modifier.pointerInput(Unit) {
        detectDragGestures(
          onDragStart = { offset ->
            if (!latestCanRoll) return@detectDragGestures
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
            if (s != null && e != null && latestCanRoll) {
              val dx = e.x - s.x
              val dy = e.y - s.y
              val maxDrag = size.height * (if (isCompactSplit) 0.42f else 0.34f)
              val pwr = (hypot(dx, dy) / maxDrag).coerceIn(0f, 1f)
              val startX = (s.x / size.width.coerceAtLeast(1)).coerceIn(0.16f, 0.84f)
              if (pwr >= 0.08f) {
                if (dy < -12f) {
                  // Swipe UP toward target rings
                  latestOnLaunch(dx, dy, pwr, startX)
                } else if (dy > 12f) {
                  // Pull-back slingshot
                  latestOnLaunch(-dx, -dy, pwr, startX)
                }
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
    val topPad = if (isCompactSplit) h * 0.04f else h * 0.12f
    val botPad = if (isCompactSplit) h * 0.04f else h * 0.07f
    val usableH = (h - topPad - botPad).coerceAtLeast(80f)
    val sx = w / SkeeballEngine.LANE_W
    val sy = usableH / SkeeballEngine.LANE_H
    fun mapX(lx: Float): Float = lx * sx
    fun mapY(ly: Float): Float = topPad + ly * sy

    val railL = mapX(SkeeballEngine.RAIL_L)
    val railR = mapX(SkeeballEngine.RAIL_R)
    val alleyW = railR - railL
    val lipY = mapY(SkeeballEngine.RAMP_LIP_Y)

    // 1. Cabinet outer frame
    drawPbrTiledSurface(
      materials = pbr,
      kind = PbrMaterialKind.METAL,
      tintColor = palette.venueBg,
      tintAlpha = 0.72f,
      aoVignetteStrength = 0.45f,
    )

    // 2. Wooden Alley Ramp (lower half)
    drawPbrTiledSurface(
      materials = pbr,
      kind = palette.materialKind,
      tintColor = palette.laneWood,
      tintAlpha = 0.36f,
      topLeft = Offset(railL, lipY),
      rectSize = Size(alleyW, h - lipY),
      keyLightStrength = 0.28f,
      aoVignetteStrength = 0.25f,
    )
    val planks = 7
    val pw = alleyW / planks
    for (i in 0 until planks step 2) {
      drawRect(palette.lanePlankAlt.copy(alpha = 0.24f), Offset(railL + i * pw, lipY), Size(pw, h - lipY))
    }

    // Center aiming stripe & release zone
    drawLine(
      palette.jackpotGold.copy(alpha = 0.40f),
      Offset(mapX(0.50f), lipY + 12f),
      Offset(mapX(0.50f), mapY(1.38f)),
      strokeWidth = 3f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f)),
    )

    // 3. Upper Target Board Deck (Cork/Baize inclined scoring box)
    val deckTop = mapY(0.05f)
    drawRoundRect(
      color = palette.targetBoard,
      topLeft = Offset(railL, deckTop),
      size = Size(alleyW, lipY - deckTop),
      cornerRadius = CornerRadius(14f, 14f),
    )
    drawPbrTiledSurface(
      materials = pbr,
      kind = PbrMaterialKind.FELT,
      tintColor = palette.targetBoard,
      tintAlpha = 0.65f,
      topLeft = Offset(railL, deckTop),
      rectSize = Size(alleyW, lipY - deckTop),
      cornerRadius = 14f,
      keyLightStrength = 0.20f,
      aoVignetteStrength = 0.36f,
    )

    // 4. Curved Wooden Jump Ramp Lip
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(Color(0xFF0F172A), palette.jackpotGold.copy(alpha = 0.85f), Color(0xFF451A03)),
          startY = lipY - 8f,
          endY = lipY + 12f,
        ),
      topLeft = Offset(railL, lipY - 6f),
      size = Size(alleyW, 14f),
    )

    // Side Brass / Wood Bumper Rails
    drawRect(palette.jackpotGold.copy(alpha = 0.72f), Offset(railL - 8f, deckTop), Size(8f, h - deckTop))
    drawRect(palette.jackpotGold.copy(alpha = 0.72f), Offset(railR, deckTop), Size(8f, h - deckTop))

    // 5. Scoring Rings (outer 10-pt bowl first, then 20, 30, 40, 50, and twin corner 100s!)
    // Outer 10-point perimeter arc
    drawOval(
      color = palette.ringBorder.copy(alpha = 0.35f),
      topLeft = Offset(railL + alleyW * 0.08f, mapY(0.28f)),
      size = Size(alleyW * 0.84f, lipY - mapY(0.29f)),
      style = Stroke(width = 3.5f),
    )
    // Draw "10" label at bottom of outer ring
    holeTextPaint.color = palette.ringBorder.copy(alpha = 0.85f).toArgb()
    holeTextPaint.textSize = (w * 0.042f).coerceIn(18f, 36f)
    drawContext.canvas.nativeCanvas.drawText("10", mapX(0.50f), lipY - 12f, holeTextPaint)

    // Draw 20, 30, 40, 50 & dual corner 100 pockets
    for (hole in SkeeballEngine.HOLES) {
      if (hole.points == 10) continue
      val hc = Offset(mapX(hole.x), mapY(hole.y))
      val hr = hole.radius * minOf(sx, sy * 1.15f)
      val isHit = lane.lastHitHoleId == hole.id && lane.lastHitFlash > 0f

      // Glowing hit ring
      if (isHit) {
        drawCircle(
          color = (if (hole.isCornerJackpot) palette.jackpotGold else accentColor).copy(alpha = lane.lastHitFlash * 0.75f),
          radius = hr * 1.38f,
          center = hc,
        )
      }
      // Recessed dark cup hole
      drawCircle(Color(0xFF06080E), hr, hc)
      // Inner shadow gradient
      drawCircle(
        Brush.radialGradient(
          colors = listOf(Color.Black, Color(0xFF1E293B).copy(alpha = 0.5f)),
          center = Offset(hc.x + hr * 0.18f, hc.y + hr * 0.18f),
          radius = hr,
        ),
        radius = hr * 0.88f,
        center = hc,
      )
      // Raised rubber / gold rim
      val rimColor = if (hole.isCornerJackpot) palette.jackpotGold else palette.ringBorder
      drawCircle(rimColor, hr, hc, style = Stroke(width = if (hole.isCornerJackpot) 5f else 3.8f))

      // Point number inside / above ring
      holeTextPaint.color = rimColor.toArgb()
      holeTextPaint.textSize = (hr * 0.78f).coerceIn(16f, 40f)
      drawContext.canvas.nativeCanvas.drawText(
        hole.points.toString(),
        hc.x,
        hc.y + holeTextPaint.textSize * 0.36f,
        holeTextPaint,
      )
    }

    // 6. Aim preview guide while dragging
    val dS = dragStart
    val dC = dragCurr
    if (dS != null && dC != null && canRoll) {
      val dx = dC.x - dS.x
      val dy = dC.y - dS.y
      val maxDrag = h * (if (isCompactSplit) 0.42f else 0.34f)
      val pwr = (hypot(dx, dy) / maxDrag).coerceIn(0f, 1f)
      val dir =
        when {
          dy < -12f -> dx to dy
          dy > 12f -> -dx to -dy
          else -> null
        }
      if (dir != null && pwr >= 0.08f) {
        val startX = (dS.x / w.coerceAtLeast(1f)).coerceIn(0.16f, 0.84f)
        val pts = computePreview(startX, dir.first, dir.second, pwr)
        if (pts.size >= 2) {
          val path =
            Path().apply {
              moveTo(mapX(pts[0].first), mapY(pts[0].second))
              for (i in 1 until pts.size) lineTo(mapX(pts[i].first), mapY(pts[i].second))
            }
          drawPath(
            path = path,
            color = if (pwr > 0.74f) palette.jackpotGold else accentColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
          )
        }
      }
    }

    // 7. Skeeball Wooden/Acrylic Ball (scales up with dynamic shadow while airborne!)
    val baseBallR = SkeeballEngine.BALL_R * minOf(sx, sy * 1.1f)
    val liftScale = 1f + (lane.ballZ * 1.25f).coerceIn(0f, 0.75f)
    val bc = Offset(mapX(lane.ballX), mapY(lane.ballY) - lane.ballZ * sy * 0.22f)

    // Ground drop shadow shows height over target rings
    val shadowOffset = lane.ballZ * sy * 0.20f
    drawCircle(
      color = Color.Black.copy(alpha = (0.42f - lane.ballZ * 0.18f).coerceIn(0.14f, 0.45f)),
      radius = baseBallR * (1.05f - lane.ballZ * 0.15f).coerceAtLeast(0.65f),
      center = Offset(mapX(lane.ballX) + shadowOffset * 0.35f, mapY(lane.ballY) + shadowOffset * 0.45f),
    )
    if (canRoll && !lane.ballRolling) {
      drawCircle(accentColor.copy(alpha = 0.26f), baseBallR * 1.65f, bc)
    }
    drawPbrSphere(
      center = bc,
      radius = baseBallR * liftScale,
      baseColor = accentColor,
      metallic = false,
    )

    // 8. Floating Score Popup
    lane.popup?.let { pop ->
      popupPaint.color = (if (pop.isJackpot) palette.jackpotGold else Color.White).copy(alpha = pop.alpha).toArgb()
      popupPaint.textSize = (w * (if (pop.isJackpot) 0.075f else 0.058f)).coerceIn(24f, 56f)
      drawContext.canvas.nativeCanvas.drawText(
        pop.text,
        mapX(pop.x.coerceIn(0.22f, 0.78f)),
        mapY(pop.y),
        popupPaint,
      )
    }
  }
}
