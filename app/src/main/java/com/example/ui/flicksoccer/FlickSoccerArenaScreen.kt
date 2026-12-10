package com.example.ui.flicksoccer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flicksoccer.FlickSoccerEngine
import com.example.flicksoccer.FlickSoccerSnapshot
import com.example.model.FlickSoccerModeVariant
import com.example.model.FlickSoccerSettings
import com.example.model.GameMode
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.hypot

private data class ActiveFlickDrag(
  val strikerIndex: Int,
  val isP1: Boolean,
  val startWx: Float,
  val startWy: Float,
  var lastWx: Float,
  var lastWy: Float,
  val samples: ArrayDeque<Triple<Long, Float, Float>>,
)

@Composable
fun FlickSoccerArenaScreen(
  settings: FlickSoccerSettings,
  snapshot: FlickSoccerSnapshot,
  onFlickStriker: (isP1: Boolean, strikerIndex: Int, vx: Float, vy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val latestSnapshot by rememberUpdatedState(snapshot)
  val latestSettings by rememberUpdatedState(settings)
  val activeDrags = remember { mutableStateMapOf<PointerId, ActiveFlickDrag>() }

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
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Score & Turn Header
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.5.dp, pal.chalkColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier =
            Modifier.graphicsLayer {
              if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) rotationZ = 180f
            },
        ) {
          Text("$oppLabel ${snapshot.p2Goals}", style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = pal.p2Color)
          Text("FIRST TO ${settings.targetGoals}", style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFF94A3B8))
        }

        val statusTxt =
          when {
            snapshot.goalBanner.isNotBlank() -> snapshot.goalBanner
            settings.variant == FlickSoccerModeVariant.BLITZ_FRENZY -> "BLITZ FRENZY!"
            snapshot.turnSettling -> "ROLLING..."
            snapshot.activeTurnIsP1 -> "P1 FLICK"
            else -> "$oppLabel FLICK"
          }
        Text(
          text = statusTxt,
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = if (snapshot.goalBanner.isNotBlank()) Color(0xFFFACC15) else pal.chalkColor,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          Column(horizontalAlignment = Alignment.End) {
            Text("P1 ${snapshot.p1Goals}", style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = pal.p1Color)
            Text(settings.variant.displayName.uppercase(), style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFF94A3B8))
          }
          Spacer(Modifier.width(6.dp))
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("soccer_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
          }
        }
      }

      // Pitch Canvas (supports simultaneous multi-touch flicks!)
      val pbr = rememberPbrMaterials()
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(pal.turfDark)
            .border(2.5.dp, pal.chalkColor.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(
          modifier =
            Modifier
              .fillMaxSize()
              .testTag("soccer_pitch_canvas")
              .pointerInput(Unit) {
                awaitPointerEventScope {
                  while (true) {
                    val event = awaitPointerEvent()
                    val unit = minOf(size.width / FlickSoccerEngine.WORLD_W, size.height / FlickSoccerEngine.WORLD_H)
                    val ox = (size.width - FlickSoccerEngine.WORLD_W * unit) * 0.5f
                    val oy = (size.height - FlickSoccerEngine.WORLD_H * unit) * 0.5f
                    val now = System.currentTimeMillis()
                    val snap = latestSnapshot
                    val curSettings = latestSettings

                    for (change in event.changes) {
                      val id = change.id
                      val wx = (change.position.x - ox) / unit
                      val wy = (change.position.y - oy) / unit

                      if (change.pressed && !change.previousPressed) {
                        val candidate =
                          snap.strikers
                            .filter { it.readyToFlick && (it.isP1 || curSettings.gameMode == GameMode.TWO_PLAYER_LOCAL) }
                            .filter { st -> hypot(st.x - wx, st.y - wy) <= 0.16f }
                            .minByOrNull { st -> hypot(st.x - wx, st.y - wy) }
                        if (candidate != null) {
                          val q = ArrayDeque<Triple<Long, Float, Float>>(10)
                          q.addLast(Triple(now, wx, wy))
                          activeDrags[id] = ActiveFlickDrag(candidate.index, candidate.isP1, wx, wy, wx, wy, q)
                        }
                      } else if (change.pressed) {
                        val drag = activeDrags[id]
                        if (drag != null) {
                          drag.lastWx = wx
                          drag.lastWy = wy
                          drag.samples.addLast(Triple(now, wx, wy))
                          while (drag.samples.size > 10 && now - drag.samples.first().first > 85L) {
                            drag.samples.removeFirst()
                          }
                        }
                      } else if (!change.pressed) {
                        val drag = activeDrags.remove(id)
                        if (drag != null) {
                          val ref = drag.samples.firstOrNull { now - it.first <= 80L } ?: drag.samples.first()
                          val dtSec = ((now - ref.first).coerceAtLeast(16L)) / 1000f
                          var vx = (drag.lastWx - ref.wx()) / dtSec * 0.45f
                          var vy = (drag.lastWy - ref.wy()) / dtSec * 0.45f

                          val tDx = drag.lastWx - drag.startWx
                          val tDy = drag.lastWy - drag.startWy
                          if (hypot(vx, vy) < 0.45f && hypot(tDx, tDy) > 0.05f) {
                            vx = tDx * 4.5f
                            vy = tDy * 4.5f
                          }
                          onFlickStriker(drag.isP1, drag.strikerIndex, vx, vy)
                        }
                      }
                    }
                  }
                }
              },
        ) {
          val unit = minOf(size.width / FlickSoccerEngine.WORLD_W, size.height / FlickSoccerEngine.WORLD_H)
          val ox = (size.width - FlickSoccerEngine.WORLD_W * unit) * 0.5f
          val oy = (size.height - FlickSoccerEngine.WORLD_H * unit) * 0.5f

          val pLeft = ox + FlickSoccerEngine.PITCH_LEFT * unit
          val pRight = ox + FlickSoccerEngine.PITCH_RIGHT * unit
          val pTop = oy + FlickSoccerEngine.PITCH_TOP * unit
          val pBottom = oy + FlickSoccerEngine.PITCH_BOTTOM * unit
          val pWidth = pRight - pLeft
          val pHeight = pBottom - pTop

          // PBR Soccer Grass Turf + Alternating Mowed Stripes
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.TURF,
            tintColor = pal.turfDark,
            tintAlpha = 0.44f,
            keyLightStrength = 0.22f,
            aoVignetteStrength = 0.35f,
          )
          val stripeCount = 8
          val stripeH = pHeight / stripeCount
          for (i in 0 until stripeCount step 2) {
            drawRect(
              color = pal.turfLight.copy(alpha = 0.26f),
              topLeft = Offset(pLeft, pTop + i * stripeH),
              size = Size(pWidth, stripeH + 1f),
            )
          }

          // Pitch boundary & center markings
          drawRect(pal.chalkColor.copy(alpha = 0.7f), Offset(pLeft, pTop), Size(pWidth, pHeight), style = Stroke(2.5.dp.toPx()))
          drawLine(pal.chalkColor.copy(alpha = 0.55f), Offset(pLeft, oy + 0.75f * unit), Offset(pRight, oy + 0.75f * unit), 2.dp.toPx())
          drawCircle(pal.chalkColor.copy(alpha = 0.55f), 0.16f * unit, Offset(ox + 0.5f * unit, oy + 0.75f * unit), style = Stroke(2.dp.toPx()))
          drawCircle(pal.chalkColor.copy(alpha = 0.75f), 4.dp.toPx(), Offset(ox + 0.5f * unit, oy + 0.75f * unit))

          // Penalty boxes & goal pockets
          val gLeft = ox + FlickSoccerEngine.GOAL_LEFT * unit
          val gRight = ox + FlickSoccerEngine.GOAL_RIGHT * unit
          val goalW = gRight - gLeft
          val goalDepth = 0.065f * unit

          // Top goal (P2 defends, P1 attacks)
          drawRect(pal.p2Color.copy(alpha = 0.25f), Offset(gLeft, pTop - goalDepth), Size(goalW, goalDepth))
          drawRect(pal.p2Color, Offset(gLeft, pTop - goalDepth), Size(goalW, goalDepth), style = Stroke(3.dp.toPx()))
          drawRect(pal.chalkColor.copy(alpha = 0.45f), Offset(ox + 0.22f * unit, pTop), Size(0.56f * unit, 0.19f * unit), style = Stroke(2.dp.toPx()))

          // Bottom goal (P1 defends, P2/CPU attacks)
          drawRect(pal.p1Color.copy(alpha = 0.25f), Offset(gLeft, pBottom), Size(goalW, goalDepth))
          drawRect(pal.p1Color, Offset(gLeft, pBottom), Size(goalW, goalDepth), style = Stroke(3.dp.toPx()))
          drawRect(pal.chalkColor.copy(alpha = 0.45f), Offset(ox + 0.22f * unit, pBottom - 0.19f * unit), Size(0.56f * unit, 0.19f * unit), style = Stroke(2.dp.toPx()))

          // 3D PBR Strikers
          val sRad = FlickSoccerEngine.STRIKER_RADIUS * unit
          for (s in snapshot.strikers) {
            val sc = Offset(ox + s.x * unit, oy + s.y * unit)
            val col = if (s.isP1) pal.p1Color else pal.p2Color
            if (s.readyToFlick && (s.isP1 || settings.gameMode == GameMode.TWO_PLAYER_LOCAL)) {
              drawCircle(col.copy(alpha = 0.28f), sRad * 1.32f, sc)
            }
            drawPbrSphere(center = sc, radius = sRad, baseColor = col, metallic = true, rimColor = Color.White)
            drawCircle(Color.White.copy(alpha = 0.85f), sRad * 0.72f, sc, style = Stroke(2.5.dp.toPx()))
          }

          // Active flick vectors
          activeDrags.values.forEach { d ->
            val st = snapshot.strikers.firstOrNull { it.index == d.strikerIndex }
            if (st != null) {
              val origin = Offset(ox + st.x * unit, oy + st.y * unit)
              val tip = Offset(origin.x + (d.lastWx - d.startWx) * unit * 1.35f, origin.y + (d.lastWy - d.startWy) * unit * 1.35f)
              val col = if (d.isP1) pal.p1Color else pal.p2Color
              drawLine(col, origin, tip, strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)
              drawCircle(Color.White, 5.dp.toPx(), tip)
            }
          }

          // 3D PBR Soccer Ball
          val bc = Offset(ox + snapshot.ballX * unit, oy + snapshot.ballY * unit)
          val bRad = FlickSoccerEngine.BALL_RADIUS * unit
          drawPbrSphere(center = bc, radius = bRad, baseColor = Color(0xFFF8FAFC), metallic = false, rimColor = Color(0xFF0F172A))
          drawCircle(Color(0xFF0F172A), bRad * 0.34f, bc)
          drawCircle(Color(0xFF0F172A), bRad, bc, style = Stroke(2.dp.toPx()))
        }
      }

      Text(
        text = "Flick any highlighted striker cap into the soccer ball!",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color(0xFF94A3B8),
      )
    }
  }
}

private fun Triple<Long, Float, Float>.wx(): Float = second
private fun Triple<Long, Float, Float>.wy(): Float = third
