package com.example.ui.slingpuck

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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.SlingPuckSettings
import com.example.model.SlingPuckVariant
import com.example.slingpuck.SlingPuckEngine
import com.example.slingpuck.SlingPuckSnapshot
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

private data class GrabbedSlingPointer(
  val isP1: Boolean,
  val puckId: Int,
)

@Composable
fun SlingPuckArenaScreen(
  settings: SlingPuckSettings,
  snapshot: SlingPuckSnapshot,
  onGrabPuck: (isP1: Boolean, wx: Float, wy: Float) -> Int?,
  onDragPuck: (isP1: Boolean, puckId: Int, wx: Float, wy: Float) -> Unit,
  onReleasePuck: (isP1: Boolean, puckId: Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val activePointers = remember { mutableStateMapOf<PointerId, GrabbedSlingPointer>() }
  val pbr = rememberPbrMaterials()

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.frameBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 560.dp).padding(horizontal = 12.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top P2 / CPU HUD Strip (rotated 180° in 2P Local so P2 reads score & status upright)
      SlingPuckHudBar(
        primaryLabel = oppLabel,
        primaryRounds = snapshot.p2Rounds,
        opponentLabel = "P1",
        opponentRounds = snapshot.p1Rounds,
        targetRounds = settings.targetRounds,
        pucksRemaining = snapshot.p2RemainingCount,
        bannerText = snapshot.roundBanner,
        primaryColor = pal.p2Color,
        opponentColor = pal.p1Color,
        bandColor = pal.bandColor,
        rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        showPause = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
        pauseTestTag = "slingpuck_p2_pause_btn",
        onPauseClick = onPauseClick,
      )

      // Fast-Track Sling Puck Board
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(pal.dividerColor)
            .border(3.dp, pal.bandColor.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
      ) {
        Canvas(
          modifier =
            Modifier
              .fillMaxSize()
              .testTag("slingpuck_board_canvas")
              .pointerInput(Unit) {
                awaitPointerEventScope {
                  while (true) {
                    val event = awaitPointerEvent()
                    val unit = minOf(size.width / SlingPuckEngine.WORLD_W, size.height / SlingPuckEngine.WORLD_H)
                    val ox = (size.width - SlingPuckEngine.WORLD_W * unit) * 0.5f
                    val oy = (size.height - SlingPuckEngine.WORLD_H * unit) * 0.5f

                    for (change in event.changes) {
                      val id = change.id
                      val wx = (change.position.x - ox) / unit
                      val wy = (change.position.y - oy) / unit

                      if (change.pressed && !change.previousPressed) {
                        val isP1Touch = wy >= SlingPuckEngine.MID_Y
                        val grabbedId = onGrabPuck(isP1Touch, wx, wy)
                        if (grabbedId != null) {
                          activePointers[id] = GrabbedSlingPointer(isP1Touch, grabbedId)
                        }
                      } else if (change.pressed) {
                        val ptr = activePointers[id]
                        if (ptr != null) {
                          onDragPuck(ptr.isP1, ptr.puckId, wx, wy)
                        }
                      } else if (!change.pressed) {
                        val ptr = activePointers.remove(id)
                        if (ptr != null) {
                          onReleasePuck(ptr.isP1, ptr.puckId)
                        }
                      }
                    }
                  }
                }
              },
        ) {
          val unit = minOf(size.width / SlingPuckEngine.WORLD_W, size.height / SlingPuckEngine.WORLD_H)
          val ox = (size.width - SlingPuckEngine.WORLD_W * unit) * 0.5f
          val oy = (size.height - SlingPuckEngine.WORLD_H * unit) * 0.5f

          val bLeft = ox + SlingPuckEngine.BOARD_LEFT * unit
          val bRight = ox + SlingPuckEngine.BOARD_RIGHT * unit
          val bTop = oy + SlingPuckEngine.BOARD_TOP * unit
          val bBottom = oy + SlingPuckEngine.BOARD_BOTTOM * unit
          val bW = bRight - bLeft
          val bH = bBottom - bTop

          // PBR Wooden/Neon court floor with vertical plank seams
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.WOOD,
            tintColor = pal.boardWood,
            tintAlpha = 0.42f,
            topLeft = Offset(bLeft, bTop),
            rectSize = Size(bW, bH),
            keyLightStrength = 0.24f,
            aoVignetteStrength = 0.30f,
          )
          val planks = 6
          for (i in 1 until planks) {
            val px = bLeft + (bW / planks) * i
            drawLine(pal.frameBg.copy(alpha = 0.16f), Offset(px, bTop), Offset(px, bBottom), 1.5f)
          }

          // Outer rail border
          drawRect(pal.dividerColor, Offset(bLeft, bTop), Size(bW, bH), style = Stroke(5.dp.toPx()))

          // PBR Beveled Divider Bridge & Gate(s)
          val midY = oy + SlingPuckEngine.MID_Y * unit
          val wallTop = oy + (SlingPuckEngine.MID_Y - SlingPuckEngine.WALL_HALF_H) * unit
          val wallH = (SlingPuckEngine.WALL_HALF_H * 2f) * unit
          val segs =
            if (settings.variant == SlingPuckVariant.CLASSIC_GATE) {
              listOf(SlingPuckEngine.BOARD_LEFT to 0.375f, 0.625f to SlingPuckEngine.BOARD_RIGHT)
            } else {
              listOf(SlingPuckEngine.BOARD_LEFT to 0.14f, 0.34f to 0.66f, 0.86f to SlingPuckEngine.BOARD_RIGHT)
            }
          for ((sl, sr) in segs) {
            val sx = ox + sl * unit
            val sw = (sr - sl) * unit
            drawPbrBeveledBlock(
              materials = pbr,
              kind = PbrMaterialKind.WOOD,
              topLeft = Offset(sx, wallTop),
              rectSize = Size(sw, wallH),
              tintColor = pal.dividerColor,
              tintAlpha = 0.56f,
              cornerRadius = 4f,
              bevelHighlight = pal.bandColor.copy(alpha = 0.55f),
            )
          }
          // Center line dash across open gate
          drawLine(pal.bandColor.copy(alpha = 0.25f), Offset(bLeft, midY), Offset(bRight, midY), 1.5.dp.toPx())

          // Elastic Slingshot Cords (Top P2 & Bottom P1)
          fun drawElasticBand(bandYWorld: Float, grabbedPos: Pair<Float, Float>?, isBottomP1: Boolean) {
            val leftPost = Offset(ox + SlingPuckEngine.BAND_ANCHOR_LEFT * unit, oy + bandYWorld * unit)
            val rightPost = Offset(ox + SlingPuckEngine.BAND_ANCHOR_RIGHT * unit, oy + bandYWorld * unit)
            val pRad = SlingPuckEngine.PUCK_RADIUS * unit

            val bentBack =
              grabbedPos != null &&
                ((isBottomP1 && grabbedPos.second > bandYWorld) || (!isBottomP1 && grabbedPos.second < bandYWorld))
            if (bentBack && grabbedPos != null) {
              val gp = Offset(ox + grabbedPos.first * unit, oy + grabbedPos.second * unit)
              val pocket = gp + Offset(0f, if (isBottomP1) pRad * 0.72f else -pRad * 0.72f)
              drawLine(pal.bandColor, leftPost, pocket, strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)
              drawLine(pal.bandColor, pocket, rightPost, strokeWidth = 4.5.dp.toPx(), cap = StrokeCap.Round)
            } else {
              drawLine(pal.bandColor.copy(alpha = 0.85f), leftPost, rightPost, strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            }
            drawCircle(Color.White, 5.dp.toPx(), leftPost)
            drawCircle(Color.White, 5.dp.toPx(), rightPost)
          }

          drawElasticBand(SlingPuckEngine.P2_BAND_Y, snapshot.p2GrabbedPos, isBottomP1 = false)
          drawElasticBand(SlingPuckEngine.P1_BAND_Y, snapshot.p1GrabbedPos, isBottomP1 = true)

          // 3D PBR Pucks
          val pRad = SlingPuckEngine.PUCK_RADIUS * unit
          for (p in snapshot.pucks) {
            val pc = Offset(ox + p.x * unit, oy + p.y * unit)
            val pColor = if (p.y > SlingPuckEngine.MID_Y) pal.p1Color else pal.p2Color
            if (p.isGrabbedByP1 || p.isGrabbedByP2) {
              drawCircle(Color.White.copy(alpha = 0.25f), pRad * 1.38f, pc)
            }
            drawPbrSphere(center = pc, radius = pRad, baseColor = pColor, metallic = true, rimColor = Color.White)
            drawCircle(Color.White.copy(alpha = 0.78f), pRad * 0.68f, pc, style = Stroke(2.dp.toPx()))
          }
        }
      }

      // Bottom P1 HUD Strip (always upright for P1)
      SlingPuckHudBar(
        primaryLabel = "P1",
        primaryRounds = snapshot.p1Rounds,
        opponentLabel = oppLabel,
        opponentRounds = snapshot.p2Rounds,
        targetRounds = settings.targetRounds,
        pucksRemaining = snapshot.p1RemainingCount,
        bannerText = snapshot.roundBanner,
        primaryColor = pal.p1Color,
        opponentColor = pal.p2Color,
        bandColor = pal.bandColor,
        rotated180 = false,
        showPause = true,
        pauseTestTag = "slingpuck_pause_btn",
        onPauseClick = onPauseClick,
      )
    }
  }
}

@Composable
private fun SlingPuckHudBar(
  primaryLabel: String,
  primaryRounds: Int,
  opponentLabel: String,
  opponentRounds: Int,
  targetRounds: Int,
  pucksRemaining: Int,
  bannerText: String,
  primaryColor: Color,
  opponentColor: Color,
  bandColor: Color,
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
        .background(Color.Black.copy(alpha = 0.45f))
        .border(1.5.dp, bandColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Text(
        text = "$primaryLabel $primaryRounds/$targetRounds",
        style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
        color = primaryColor,
      )
      Text(
        text = "PUCKS: $pucksRemaining",
        style = MonoTabularStyle.copy(fontSize = 10.sp),
        color = Color(0xFF94A3B8),
      )
    }

    Text(
      text = bannerText.ifBlank { "CLEAR YOUR SIDE!" },
      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
      color = if (bannerText.isNotBlank()) Color(0xFFFACC15) else bandColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 8.dp),
    )

    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "$opponentLabel $opponentRounds/$targetRounds",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = opponentColor.copy(alpha = 0.88f),
        )
        Text(
          text = "FIRST TO $targetRounds",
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
