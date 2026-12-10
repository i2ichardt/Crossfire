package com.example.ui.cornhole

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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cornhole.BeanbagState
import com.example.cornhole.CornholeEngine
import com.example.cornhole.CornholePhase
import com.example.cornhole.CornholeSnapshot
import com.example.model.CornholeControlMode
import com.example.model.CornholeSettings
import com.example.model.GameMode
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.hypot

@Composable
fun CornholeArenaScreen(
  settings: CornholeSettings,
  snapshot: CornholeSnapshot,
  onSlideReadyBag: (isP1: Boolean, normX: Float) -> Unit,
  onLaunchBag: (isP1: Boolean, vx: Float, vy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val pbr = rememberPbrMaterials()

  var slingOriginW by remember { mutableStateOf<Offset?>(null) }
  var slingPullW by remember { mutableStateOf<Offset?>(null) }
  var flickPreviewStart by remember { mutableStateOf<Offset?>(null) }
  var flickPreviewTip by remember { mutableStateOf<Offset?>(null) }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.turfDark)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 560.dp).padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top P2 / CPU HUD (rotated 180° in 2P Local)
      CornholeHudBar(
        primaryLabel = oppLabel,
        primaryScore = snapshot.p2Score,
        framePts = snapshot.p2FramePts,
        opponentLabel = "P1",
        opponentScore = snapshot.p1Score,
        targetScore = settings.targetScore,
        bagsLeft = snapshot.p2BagsLeft,
        statusText =
          when {
            snapshot.bannerText.isNotBlank() -> snapshot.bannerText
            !snapshot.activeIsP1 -> "$oppLabel TOSS (${settings.controlMode.displayName.uppercase()})"
            else -> "WAIT FOR P1"
          },
        isMyTurn = !snapshot.activeIsP1,
        primaryColor = pal.p2Color,
        opponentColor = pal.p1Color,
        accentColor = pal.accentGold,
        containerColor = Color.Black.copy(alpha = 0.45f),
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        showPause = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        onPauseClick = onPauseClick,
      )

      // Cornhole Turf + Board Canvas
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(pal.turfDark)
            .border(2.5.dp, pal.accentGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(
          modifier =
            Modifier
              .fillMaxSize()
              .testTag("cornhole_board_canvas")
              .pointerInput(snapshot.phase, snapshot.activeIsP1, settings.gameMode, settings.controlMode) {
                val unit = minOf(size.width / CornholeEngine.WORLD_W, size.height / CornholeEngine.WORLD_H)
                val ox = (size.width - CornholeEngine.WORLD_W * unit) * 0.5f
                val oy = (size.height - CornholeEngine.WORLD_H * unit) * 0.5f

                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  if (snapshot.phase != CornholePhase.AIMING) return@awaitEachGesture
                  val isP1Turn = snapshot.activeIsP1
                  if (!isP1Turn && settings.gameMode != GameMode.TWO_PLAYER_LOCAL) return@awaitEachGesture

                  val startWx = (down.position.x - ox) / unit
                  val startWy = (down.position.y - oy) / unit
                  val inCorrectZone = if (isP1Turn) startWy >= 0.96f else startWy <= 0.54f
                  if (!inCorrectZone) return@awaitEachGesture

                  if (settings.controlMode == CornholeControlMode.SLINGSHOT) {
                    // Elastic pull-back slingshot
                    val bagAnchor = Offset(snapshot.readyBagX, if (isP1Turn) CornholeEngine.P1_LAUNCH_Y else CornholeEngine.P2_LAUNCH_Y)
                    slingOriginW = bagAnchor
                    slingPullW = Offset(startWx, startWy)

                    var curWx = startWx
                    var curWy = startWy
                    while (true) {
                      val ev = awaitPointerEvent()
                      val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                      curWx = (ch.position.x - ox) / unit
                      curWy = (ch.position.y - oy) / unit
                      slingPullW = Offset(curWx, curWy)
                      if (!ch.pressed) break
                    }
                    slingOriginW = null
                    slingPullW = null

                    val dx = bagAnchor.x - curWx
                    val dy = bagAnchor.y - curWy
                    val pullDist = hypot(dx, dy)
                    if (pullDist >= 0.05f) {
                      val power = (pullDist * 4.4f).coerceIn(0.32f, CornholeEngine.MAX_THROW_SPEED)
                      val vx = (dx / pullDist) * power
                      val vy = (dy / pullDist) * power
                      onLaunchBag(isP1Turn, vx, vy)
                    }
                  } else {
                    // Flick swipe mode
                    data class Sample(val tMs: Long, val wx: Float, val wy: Float)
                    val history = ArrayDeque<Sample>(12)
                    history.addLast(Sample(System.currentTimeMillis(), startWx, startWy))

                    val readyOrigin = Offset(ox + snapshot.readyBagX * unit, oy + snapshot.readyBagY * unit)
                    flickPreviewStart = readyOrigin
                    flickPreviewTip = readyOrigin

                    var lastWx = startWx
                    var lastWy = startWy
                    while (true) {
                      val ev = awaitPointerEvent()
                      val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                      val now = System.currentTimeMillis()
                      val wx = (ch.position.x - ox) / unit
                      val wy = (ch.position.y - oy) / unit
                      lastWx = wx
                      lastWy = wy

                      history.addLast(Sample(now, wx, wy))
                      while (history.size > 10 && now - history.first().tMs > 85L) {
                        history.removeFirst()
                      }

                      val forwardDelta = if (isP1Turn) startWy - wy else wy - startWy
                      if (forwardDelta < 0.045f) {
                        onSlideReadyBag(isP1Turn, wx)
                        val updatedOrigin = Offset(ox + wx.coerceIn(0.16f, 0.84f) * unit, oy + snapshot.readyBagY * unit)
                        flickPreviewStart = updatedOrigin
                        flickPreviewTip = updatedOrigin
                      } else {
                        val origin = Offset(ox + snapshot.readyBagX * unit, oy + snapshot.readyBagY * unit)
                        flickPreviewStart = origin
                        flickPreviewTip = Offset(origin.x + (wx - startWx) * unit * 1.35f, origin.y + (wy - startWy) * unit * 1.35f)
                      }
                      if (!ch.pressed) break
                    }

                    flickPreviewStart = null
                    flickPreviewTip = null

                    val now = System.currentTimeMillis()
                    val ref = history.firstOrNull { now - it.tMs <= 80L } ?: history.first()
                    val dtSec = ((now - ref.tMs).coerceAtLeast(16L)) / 1000f
                    var vx = (lastWx - ref.wx) / dtSec * 0.38f
                    var vy = (lastWy - ref.wy) / dtSec * 0.38f

                    val totalDx = lastWx - startWx
                    val totalDy = lastWy - startWy
                    val totalDist = hypot(totalDx, totalDy)
                    if (hypot(vx, vy) < 0.35f && totalDist > 0.06f) {
                      vx = totalDx * 3.6f
                      vy = totalDy * 3.6f
                    }
                    onLaunchBag(isP1Turn, vx, vy)
                  }
                }
              },
        ) {
          val unit = minOf(size.width / CornholeEngine.WORLD_W, size.height / CornholeEngine.WORLD_H)
          val ox = (size.width - CornholeEngine.WORLD_W * unit) * 0.5f
          val oy = (size.height - CornholeEngine.WORLD_H * unit) * 0.5f

          // PBR Lawn Turf + Mowed Stripes Background
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.TURF,
            tintColor = pal.turfDark,
            tintAlpha = 0.44f,
            keyLightStrength = 0.22f,
            aoVignetteStrength = 0.34f,
          )
          val stripeCount = 9
          val stripeH = size.height / stripeCount
          for (i in 0 until stripeCount step 2) {
            drawRect(
              color = pal.turfLight.copy(alpha = 0.26f),
              topLeft = Offset(0f, i * stripeH),
              size = Size(size.width, stripeH + 1f),
            )
          }

          // Throwing foul lines
          val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
          drawLine(
            color = Color.White.copy(alpha = 0.28f),
            start = Offset(ox + 0.06f * unit, oy + 1.15f * unit),
            end = Offset(ox + 0.94f * unit, oy + 1.15f * unit),
            strokeWidth = 2.dp.toPx(),
            pathEffect = dash,
          )
          drawLine(
            color = Color.White.copy(alpha = 0.28f),
            start = Offset(ox + 0.06f * unit, oy + 0.35f * unit),
            end = Offset(ox + 0.94f * unit, oy + 0.35f * unit),
            strokeWidth = 2.dp.toPx(),
            pathEffect = dash,
          )

          // Central Cornhole Wooden Board
          val bw = CornholeEngine.BOARD_W * unit
          val bh = CornholeEngine.BOARD_H * unit
          val bLeft = ox + (snapshot.boardX - CornholeEngine.BOARD_W * 0.5f) * unit
          val bTop = oy + (snapshot.boardY - CornholeEngine.BOARD_H * 0.5f) * unit

          // PBR Lacquered Hardwood Cornhole Board Deck
          drawPbrBeveledBlock(
            materials = pbr,
            kind = PbrMaterialKind.WOOD,
            topLeft = Offset(bLeft, bTop),
            rectSize = Size(bw, bh),
            tintColor = pal.woodColor,
            tintAlpha = 0.45f,
            cornerRadius = 14.dp.toPx(),
            bevelHighlight = pal.woodTrim.copy(alpha = 0.85f),
            shadowAlpha = 0.42f,
          )
          // Painted trim & racing stripe
          drawRoundRect(
            color = pal.woodTrim,
            topLeft = Offset(bLeft, bTop),
            size = Size(bw, bh),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            style = Stroke(width = 4.dp.toPx()),
          )
          drawRoundRect(
            color = pal.accentGold.copy(alpha = 0.50f),
            topLeft = Offset(bLeft + 10.dp.toPx(), bTop + 10.dp.toPx()),
            size = Size(bw - 20.dp.toPx(), bh - 20.dp.toPx()),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = 2.dp.toPx()),
          )

          // Cornhole Hole
          val holeCenter = Offset(ox + snapshot.boardX * unit, oy + snapshot.boardY * unit)
          val holeR = CornholeEngine.HOLE_RADIUS * unit
          drawCircle(pal.holeColor, holeR, holeCenter)
          drawCircle(pal.woodTrim, holeR, holeCenter, style = Stroke(3.dp.toPx()))
          drawCircle(pal.accentGold.copy(alpha = 0.55f), holeR + 4.dp.toPx(), holeCenter, style = Stroke(1.5.dp.toPx()))

          // Render grounded/hole bags first, airborne bags last so flying bags cleanly appear above!
          val sortedBags = snapshot.bags.sortedBy { it.z }
          for (bag in sortedBags) {
            if (bag.inHole) continue
            drawBeanbag(
              bag = bag,
              unit = unit,
              ox = ox,
              oy = oy,
              fill = if (bag.isP1) pal.p1Color else pal.p2Color,
              accent = pal.accentGold,
            )
          }

          // Active ready beanbag + Slingshot or Flick preview
          if (snapshot.phase == CornholePhase.AIMING) {
            val activeCol = if (snapshot.activeIsP1) pal.p1Color else pal.p2Color
            val bagCenter = Offset(ox + snapshot.readyBagX * unit, oy + snapshot.readyBagY * unit)
            val bagSz = CornholeEngine.BAG_RADIUS * 2.0f * unit
            drawRoundRect(
              color = activeCol.copy(alpha = 0.25f),
              topLeft = bagCenter - Offset(bagSz * 0.72f, bagSz * 0.72f),
              size = Size(bagSz * 1.44f, bagSz * 1.44f),
              cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
            )
            drawRoundRect(
              color = activeCol,
              topLeft = bagCenter - Offset(bagSz * 0.5f, bagSz * 0.5f),
              size = Size(bagSz, bagSz),
              cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            drawRoundRect(
              color = Color.White,
              topLeft = bagCenter - Offset(bagSz * 0.5f, bagSz * 0.5f),
              size = Size(bagSz, bagSz),
              cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              style = Stroke(2.dp.toPx()),
            )

            // Slingshot band (blind aim — no target indicator)
            val originW = slingOriginW
            val pullW = slingPullW
            if (originW != null && pullW != null) {
              val oPx = Offset(ox + originW.x * unit, oy + originW.y * unit)
              val pPx = Offset(ox + pullW.x * unit, oy + pullW.y * unit)
              val postLeft = oPx + Offset(-0.075f * unit, 0f)
              val postRight = oPx + Offset(0.075f * unit, 0f)
              drawLine(pal.accentGold, postLeft, pPx, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
              drawLine(pal.accentGold, postRight, pPx, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
              drawCircle(Color.White, 6.dp.toPx(), pPx)
            }

            // Flick preview arrow
            val fStart = flickPreviewStart
            val fTip = flickPreviewTip
            if (fStart != null && fTip != null) {
              drawLine(
                color = activeCol.copy(alpha = 0.85f),
                start = fStart,
                end = fTip,
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round,
              )
              drawCircle(Color.White, 6.dp.toPx(), fTip)
            }
          }
        }
      }

      // Bottom P1 HUD (always upright)
      CornholeHudBar(
        primaryLabel = "P1",
        primaryScore = snapshot.p1Score,
        framePts = snapshot.p1FramePts,
        opponentLabel = oppLabel,
        opponentScore = snapshot.p2Score,
        targetScore = settings.targetScore,
        bagsLeft = snapshot.p1BagsLeft,
        statusText =
          when {
            snapshot.bannerText.isNotBlank() -> snapshot.bannerText
            snapshot.activeIsP1 -> "YOUR TOSS (${settings.controlMode.displayName.uppercase()})"
            else -> "WAIT FOR $oppLabel"
          },
        isMyTurn = snapshot.activeIsP1,
        primaryColor = pal.p1Color,
        opponentColor = pal.p2Color,
        accentColor = pal.accentGold,
        containerColor = Color.Black.copy(alpha = 0.45f),
        rotated180 = false,
        showPause = true,
        onPauseClick = onPauseClick,
      )
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBeanbag(
  bag: BeanbagState,
  unit: Float,
  ox: Float,
  oy: Float,
  fill: Color,
  accent: Color,
) {
  val cx = ox + bag.x * unit
  val cy = oy + bag.y * unit
  val scale = 1f + bag.z * 0.90f
  val sz = CornholeEngine.BAG_RADIUS * 2.0f * unit * scale
  val shadowOff = (3f + bag.z * 38f).dp.toPx()

  rotate(bag.angleDeg, pivot = Offset(cx, cy)) {
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.34f),
      topLeft = Offset(cx - sz * 0.5f + shadowOff * 0.4f, cy - sz * 0.5f + shadowOff),
      size = Size(sz, sz),
      cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
    )
    drawRoundRect(
      color = fill,
      topLeft = Offset(cx - sz * 0.5f, cy - sz * 0.5f),
      size = Size(sz, sz),
      cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
    )
    drawRoundRect(
      color = if (bag.onBoard) accent else Color.White,
      topLeft = Offset(cx - sz * 0.5f, cy - sz * 0.5f),
      size = Size(sz, sz),
      cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
      style = Stroke(width = 2.dp.toPx()),
    )
    // Stitched seam cross
    drawRect(
      color = Color.White.copy(alpha = 0.25f),
      topLeft = Offset(cx - sz * 0.3f, cy - sz * 0.3f),
      size = Size(sz * 0.6f, sz * 0.6f),
      style = Stroke(width = 1.dp.toPx()),
    )
  }
}

@Composable
private fun CornholeHudBar(
  primaryLabel: String,
  primaryScore: Int,
  framePts: Int,
  opponentLabel: String,
  opponentScore: Int,
  targetScore: Int,
  bagsLeft: Int,
  statusText: String,
  isMyTurn: Boolean,
  primaryColor: Color,
  opponentColor: Color,
  accentColor: Color,
  containerColor: Color,
  rotated180: Boolean,
  showPause: Boolean,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(14.dp))
        .background(containerColor)
        .border(1.5.dp, if (isMyTurn) primaryColor else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
        .padding(horizontal = 10.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(primaryLabel, style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = primaryColor)
      Text("$primaryScore/$targetScore", style = ScoreboardDisplayStyle.copy(fontSize = 17.sp), color = Color.White)
      Text("+$framePts", style = MonoTabularStyle.copy(fontSize = 11.sp), color = accentColor)
      Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(bagsLeft) {
          Box(Modifier.size(8.dp).clip(CircleShape).background(primaryColor))
        }
      }
    }

    Text(
      text = statusText,
      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
      color = if (isMyTurn) accentColor else Color(0xFF94A3B8),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
    )

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      Text("$opponentLabel $opponentScore", style = MonoTabularStyle.copy(fontSize = 11.sp), color = opponentColor)
      if (showPause) {
        IconButton(onClick = onPauseClick, modifier = Modifier.minimumInteractiveComponentSize()) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
        }
      }
    }
  }
}
