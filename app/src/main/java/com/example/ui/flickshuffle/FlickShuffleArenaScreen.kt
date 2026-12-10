package com.example.ui.flickshuffle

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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flickshuffle.FlickShuffleEngine
import com.example.flickshuffle.FlickShuffleSnapshot
import com.example.flickshuffle.ShufflePhase
import com.example.model.FlickShuffleSettings
import com.example.model.FlickShuffleVariant
import com.example.model.GameMode
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.hypot

@Composable
fun FlickShuffleArenaScreen(
  settings: FlickShuffleSettings,
  snapshot: FlickShuffleSnapshot,
  onSlideReadyPuck: (isP1: Boolean, normX: Float) -> Unit,
  onFlickReadyPuck: (isP1: Boolean, vx: Float, vy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val measurer = rememberTextMeasurer()

  var flickPreviewStart by remember { mutableStateOf<Offset?>(null) }
  var flickPreviewTip by remember { mutableStateOf<Offset?>(null) }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 560.dp).padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top P2 / CPU HUD Strip (rotated 180° in 2P Local so P2 reads everything upright)
      ShuffleHudBar(
        primaryLabel = oppLabel,
        primaryScore = snapshot.p2Score,
        opponentLabel = "P1",
        opponentScore = snapshot.p1Score,
        targetScore = settings.targetScore,
        pucksLeft = snapshot.p2PucksLeft,
        endNumber = snapshot.endNumber,
        statusText =
          when {
            snapshot.bannerText.isNotBlank() -> snapshot.bannerText
            !snapshot.activeIsP1 -> "$oppLabel FLICK!"
            else -> "WAIT FOR P1"
          },
        isMyTurn = !snapshot.activeIsP1,
        primaryColor = pal.p2Color,
        opponentColor = pal.p1Color,
        accentColor = pal.ringColor,
        containerColor = pal.gutterColor,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        showPause = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        pauseTestTag = "shuffle_p2_pause_btn",
        onPauseClick = onPauseClick,
      )

      // Shuffleboard Table Canvas
      val pbr = rememberPbrMaterials()
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(pal.gutterColor)
            .border(2.5.dp, pal.ringColor.copy(alpha = 0.45f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(
          modifier =
            Modifier
              .fillMaxSize()
              .testTag("shuffle_board_canvas")
              .pointerInput(snapshot.phase, snapshot.activeIsP1, settings.gameMode) {
                val unit = minOf(size.width / FlickShuffleEngine.WORLD_W, size.height / FlickShuffleEngine.WORLD_H)
                val ox = (size.width - FlickShuffleEngine.WORLD_W * unit) * 0.5f
                val oy = (size.height - FlickShuffleEngine.WORLD_H * unit) * 0.5f

                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  if (snapshot.phase != ShufflePhase.AIMING) return@awaitEachGesture
                  val isP1Turn = snapshot.activeIsP1
                  if (!isP1Turn && settings.gameMode != GameMode.TWO_PLAYER_LOCAL) return@awaitEachGesture

                  val startWx = (down.position.x - ox) / unit
                  val startWy = (down.position.y - oy) / unit
                  val inCorrectHalf = if (isP1Turn) startWy >= 0.90f else startWy <= 0.60f
                  if (!inCorrectHalf) return@awaitEachGesture

                  data class Sample(val tMs: Long, val wx: Float, val wy: Float)
                  val history = ArrayDeque<Sample>(12)
                  var prevT = System.currentTimeMillis()
                  history.addLast(Sample(prevT, startWx, startWy))

                  val readyOrigin = Offset(ox + snapshot.readyPuckX * unit, oy + snapshot.readyPuckY * unit)
                  flickPreviewStart = readyOrigin
                  flickPreviewTip = readyOrigin

                  var lastWx = startWx
                  var lastWy = startWy

                  while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    val now = System.currentTimeMillis()
                    val wx = (change.position.x - ox) / unit
                    val wy = (change.position.y - oy) / unit
                    lastWx = wx
                    lastWy = wy

                    history.addLast(Sample(now, wx, wy))
                    while (history.size > 10 && now - history.first().tMs > 85L) {
                      history.removeFirst()
                    }

                    // If moving laterally near apron without committing forward, align puck X smoothly
                    val forwardDelta = if (isP1Turn) startWy - wy else wy - startWy
                    if (forwardDelta < 0.045f) {
                      onSlideReadyPuck(isP1Turn, wx)
                      val updatedOrigin = Offset(ox + wx.coerceIn(0.16f, 0.84f) * unit, oy + snapshot.readyPuckY * unit)
                      flickPreviewStart = updatedOrigin
                      flickPreviewTip = updatedOrigin
                    } else {
                      val origin = Offset(ox + snapshot.readyPuckX * unit, oy + snapshot.readyPuckY * unit)
                      flickPreviewStart = origin
                      flickPreviewTip = Offset(origin.x + (wx - startWx) * unit * 1.4f, origin.y + (wy - startWy) * unit * 1.4f)
                    }

                    if (!change.pressed) break
                  }

                  flickPreviewStart = null
                  flickPreviewTip = null

                  // Compute flick velocity from recent samples or total swipe vector
                  val now = System.currentTimeMillis()
                  val ref = history.firstOrNull { now - it.tMs <= 80L } ?: history.first()
                  val dtSec = ((now - ref.tMs).coerceAtLeast(16L)) / 1000f
                  var vx = (lastWx - ref.wx) / dtSec * 0.42f
                  var vy = (lastWy - ref.wy) / dtSec * 0.42f

                  // Fallback for ultra-fast thumb flicks over short duration
                  val totalDx = lastWx - startWx
                  val totalDy = lastWy - startWy
                  val totalDist = hypot(totalDx, totalDy)
                  if (hypot(vx, vy) < 0.45f && totalDist > 0.06f) {
                    vx = totalDx * 4.2f
                    vy = totalDy * 4.2f
                  }

                  onFlickReadyPuck(isP1Turn, vx, vy)
                }
              },
        ) {
          val unit = minOf(size.width / FlickShuffleEngine.WORLD_W, size.height / FlickShuffleEngine.WORLD_H)
          val ox = (size.width - FlickShuffleEngine.WORLD_W * unit) * 0.5f
          val oy = (size.height - FlickShuffleEngine.WORLD_H * unit) * 0.5f

          val deckLeft = if (settings.variant == FlickShuffleVariant.CURLING_HOUSE) 0.08f else 0.055f
          val deckRight = if (settings.variant == FlickShuffleVariant.CURLING_HOUSE) 0.92f else 0.945f
          val deckRectTop = oy + 0.05f * unit
          val deckRectBottom = oy + (FlickShuffleEngine.WORLD_H - 0.05f) * unit
          val deckPxLeft = ox + deckLeft * unit
          val deckPxWidth = (deckRight - deckLeft) * unit

          // PBR Lacquered Hardwood Shuffleboard Deck
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.WOOD,
            tintColor = pal.deckLight,
            tintAlpha = 0.40f,
            topLeft = Offset(deckPxLeft, deckRectTop),
            rectSize = Size(deckPxWidth, deckRectBottom - deckRectTop),
            cornerRadius = 10f,
            keyLightStrength = 0.26f,
            aoVignetteStrength = 0.28f,
          )

          // Plank stripes
          val plankCount = 7
          val plankW = deckPxWidth / plankCount
          for (i in 1 until plankCount) {
            val px = deckPxLeft + plankW * i
            drawLine(pal.bgColor.copy(alpha = 0.16f), Offset(px, deckRectTop), Offset(px, deckRectBottom), 1.5f)
          }

          // Rebound wall highlight if Bumper Carrom
          if (settings.variant == FlickShuffleVariant.BUMPER_CARROM) {
            drawRect(
              color = pal.ringColor.copy(alpha = 0.6f),
              topLeft = Offset(deckPxLeft, deckRectTop),
              size = Size(deckPxWidth, deckRectBottom - deckRectTop),
              style = Stroke(width = 4.dp.toPx()),
            )
          }

          // Launch apron lines
          drawLine(
            pal.p1Color.copy(alpha = 0.35f),
            Offset(deckPxLeft, oy + 1.21f * unit),
            Offset(deckPxLeft + deckPxWidth, oy + 1.21f * unit),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
          )
          drawLine(
            pal.p2Color.copy(alpha = 0.35f),
            Offset(deckPxLeft, oy + 0.29f * unit),
            Offset(deckPxLeft + deckPxWidth, oy + 0.29f * unit),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
          )

          // Center Target House (concentric scoring rings)
          val hc = Offset(ox + FlickShuffleEngine.HOUSE_X * unit, oy + FlickShuffleEngine.HOUSE_Y * unit)
          drawCircle(pal.ringColor.copy(alpha = 0.14f), FlickShuffleEngine.RING_1 * unit, hc)
          drawCircle(pal.ringColor.copy(alpha = 0.55f), FlickShuffleEngine.RING_1 * unit, hc, style = Stroke(2.dp.toPx()))
          drawCircle(pal.p1Color.copy(alpha = 0.14f), FlickShuffleEngine.RING_2 * unit, hc)
          drawCircle(pal.ringColor.copy(alpha = 0.65f), FlickShuffleEngine.RING_2 * unit, hc, style = Stroke(2.dp.toPx()))
          drawCircle(pal.p2Color.copy(alpha = 0.18f), FlickShuffleEngine.RING_3 * unit, hc)
          drawCircle(pal.ringColor.copy(alpha = 0.78f), FlickShuffleEngine.RING_3 * unit, hc, style = Stroke(2.5.dp.toPx()))
          drawCircle(pal.ringColor.copy(alpha = 0.90f), FlickShuffleEngine.RING_BULL * unit, hc)

          // Ring labels (+1, +2, +3, 5) — mirrored for P2 in 2P Local
          val ringLabels = listOf("+1" to 0.29f, "+2" to 0.19f, "+3" to 0.10f)
          for ((lbl, rOffset) in ringLabels) {
            val res = measurer.measure(lbl, TextStyle(color = pal.ringColor.copy(alpha = 0.75f), fontSize = 10.sp, fontWeight = FontWeight.Bold))
            drawText(res, topLeft = Offset(hc.x - res.size.width * 0.5f, hc.y - rOffset * unit - res.size.height * 0.5f))
            if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
              val oppCenter = Offset(hc.x, hc.y + rOffset * unit)
              rotate(degrees = 180f, pivot = oppCenter) {
                drawText(res, topLeft = Offset(oppCenter.x - res.size.width * 0.5f, oppCenter.y - res.size.height * 0.5f))
              }
            }
          }
          val bullRes = measurer.measure("5", TextStyle(color = pal.bgColor, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold))
          drawText(bullRes, topLeft = Offset(hc.x - bullRes.size.width * 0.5f, hc.y - bullRes.size.height * 0.5f))

          // 3D Metallic Bumper pins
          for (b in snapshot.bumpers) {
            val bc = Offset(ox + b.x * unit, oy + b.y * unit)
            val br = b.radius * unit
            drawPbrSphere(center = bc, radius = br, baseColor = if (b.flash > 0f) Color.White else pal.ringColor, metallic = true)
            drawCircle(pal.bgColor, br * 0.42f, bc)
          }

          // Sliding & settled 3D PBR pucks
          val pRad = FlickShuffleEngine.PUCK_RADIUS * unit
          for (p in snapshot.pucks) {
            val pc = Offset(ox + p.x * unit, oy + p.y * unit)
            val pColor = if (p.isP1) pal.p1Color else pal.p2Color
            drawPbrSphere(center = pc, radius = pRad, baseColor = pColor, metallic = true, rimColor = Color.White)
            drawCircle(Color.White.copy(alpha = 0.72f), pRad * 0.74f, pc, style = Stroke(2.dp.toPx()))
            if (p.zonePoints > 0) {
              val ptLbl = measurer.measure("+${p.zonePoints}", TextStyle(color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold))
              drawText(ptLbl, topLeft = Offset(pc.x - ptLbl.size.width * 0.5f, pc.y - pRad - ptLbl.size.height - 2f))
            }
          }

          // Ready-to-flick PBR puck
          if (snapshot.phase == ShufflePhase.AIMING &&
            (snapshot.activeIsP1 || settings.gameMode == GameMode.TWO_PLAYER_LOCAL)
          ) {
            val rc = Offset(ox + snapshot.readyPuckX * unit, oy + snapshot.readyPuckY * unit)
            val col = if (snapshot.activeIsP1) pal.p1Color else pal.p2Color
            drawCircle(col.copy(alpha = 0.28f), pRad * 1.45f, rc)
            drawPbrSphere(center = rc, radius = pRad, baseColor = col, metallic = true, rimColor = Color.White)
            drawCircle(Color.White, pRad * 0.76f, rc, style = Stroke(2.5.dp.toPx()))
          }

          // Active flick swipe trail
          val fStart = flickPreviewStart
          val fTip = flickPreviewTip
          if (fStart != null && fTip != null && (fTip - fStart).getDistance() > 8f) {
            val col = if (snapshot.activeIsP1) pal.p1Color else pal.p2Color
            drawLine(col, fStart, fTip, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(Color.White, 6.dp.toPx(), fTip)
          }
        }
      }

      // Bottom P1 HUD Strip (always upright for P1)
      ShuffleHudBar(
        primaryLabel = "P1",
        primaryScore = snapshot.p1Score,
        opponentLabel = oppLabel,
        opponentScore = snapshot.p2Score,
        targetScore = settings.targetScore,
        pucksLeft = snapshot.p1PucksLeft,
        endNumber = snapshot.endNumber,
        statusText =
          when {
            snapshot.bannerText.isNotBlank() -> snapshot.bannerText
            snapshot.activeIsP1 -> "YOUR FLICK!"
            else -> "WAIT FOR $oppLabel"
          },
        isMyTurn = snapshot.activeIsP1,
        primaryColor = pal.p1Color,
        opponentColor = pal.p2Color,
        accentColor = pal.ringColor,
        containerColor = pal.gutterColor,
        rotated180 = false,
        showPause = true,
        pauseTestTag = "shuffle_pause_btn",
        onPauseClick = onPauseClick,
      )
    }
  }
}

@Composable
private fun ShuffleHudBar(
  primaryLabel: String,
  primaryScore: Int,
  opponentLabel: String,
  opponentScore: Int,
  targetScore: Int,
  pucksLeft: Int,
  endNumber: Int,
  statusText: String,
  isMyTurn: Boolean,
  primaryColor: Color,
  opponentColor: Color,
  accentColor: Color,
  containerColor: Color,
  rotated180: Boolean,
  showPause: Boolean,
  pauseTestTag: String,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(14.dp))
        .background(containerColor)
        .border(
          width = if (isMyTurn) 2.dp else 1.2.dp,
          color = if (isMyTurn) primaryColor.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.35f),
          shape = RoundedCornerShape(14.dp),
        )
        .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Text(
        text = "$primaryLabel $primaryScore/$targetScore",
        style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
        color = primaryColor,
      )
      Text(
        text = "PUCKS LEFT: $pucksLeft",
        style = MonoTabularStyle.copy(fontSize = 10.sp),
        color = Color(0xFF94A3B8),
      )
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
      Text(
        text = statusText,
        style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
        color = if (isMyTurn) primaryColor else Color(0xFFE2E8F0),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = "END $endNumber",
        style = MonoTabularStyle.copy(fontSize = 10.sp),
        color = accentColor,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "$opponentLabel $opponentScore/$targetScore",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = opponentColor.copy(alpha = 0.88f),
        )
        Text(
          text = "GOAL $targetScore",
          style = MonoTabularStyle.copy(fontSize = 9.sp),
          color = Color(0xFF94A3B8),
        )
      }
      if (showPause) {
        Spacer(Modifier.width(4.dp))
        IconButton(
          onClick = onPauseClick,
          modifier = Modifier.minimumInteractiveComponentSize().testTag(pauseTestTag),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
        }
      }
    }
  }
}
