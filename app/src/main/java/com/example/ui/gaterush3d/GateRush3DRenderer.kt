package com.example.ui.gaterush3d

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.gaterush3d.GateRushEngine
import com.example.gaterush3d.RunnerPhase
import com.example.gaterush3d.RunnerTrackSnapshot
import com.example.model.GateRushPaletteId
import com.example.ui.textures.drawPbrSphere
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private data class Proj3D(
  val sx: Float,
  val sy: Float,
  val scale: Float,
  val cz: Float,
)

private class DepthItem(
  val z: Float,
  val draw: DrawScope.() -> Unit,
)

private object GateTextPaints {
  val labelPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = android.graphics.Color.WHITE
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

  val shadowPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = android.graphics.Color.argb(190, 0, 0, 0)
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
}

fun DrawScope.drawGateRush3DScene(
  runner: RunnerTrackSnapshot,
  pal: GateRushPaletteId,
  accentColor: Color,
  rivalColor: Color,
  elapsedSec: Float,
) {
  val w = size.width
  val h = size.height
  if (w < 8f || h < 8f) return

  // Camera setup: elevated 3rd-person chase camera behind squad
  val inBoss = runner.phase == RunnerPhase.BOSS_FIGHT || runner.phase == RunnerPhase.BOSS_CLEARED || runner.phase == RunnerPhase.FINAL_CLASH
  val camX = runner.x * 0.42f
  val camY = if (inBoss) 3.35f else 2.75f
  val camZ = runner.z - (if (inBoss) 5.1f else 4.25f)
  val pitchRad = if (inBoss) 0.36f else 0.33f
  val cosP = cos(pitchRad)
  val sinP = sin(pitchRad)
  val focal = w * 0.90f
  val horizonY = h * 0.25f

  fun project(wx: Float, wy: Float, wz: Float): Proj3D? {
    val dx = wx - camX
    val dy = wy - camY
    val dz = wz - camZ
    val cz = dz * cosP - dy * sinP
    if (cz <= 0.35f) return null
    val cy = dy * cosP + dz * sinP
    val inv = 1f / cz
    val sx = w * 0.5f + dx * inv * focal
    val sy = horizonY - cy * inv * focal
    return Proj3D(sx = sx, sy = sy, scale = focal * inv, cz = cz)
  }

  fun drawQuad(p0: Proj3D, p1: Proj3D, p2: Proj3D, p3: Proj3D, color: Color) {
    val path =
      Path().apply {
        moveTo(p0.sx, p0.sy)
        lineTo(p1.sx, p1.sy)
        lineTo(p2.sx, p2.sy)
        lineTo(p3.sx, p3.sy)
        close()
      }
    drawPath(path, color = color)
  }

  fun drawBox3D(
    cx: Float,
    yBottom: Float,
    cz: Float,
    halfW: Float,
    height: Float,
    halfD: Float,
    frontColor: Color,
    topColor: Color,
    sideColor: Color,
  ) {
    val zNear = cz - halfD
    val zFar = cz + halfD
    val xL = cx - halfW
    val xR = cx + halfW
    val yT = yBottom + height

    val fbl = project(xL, yBottom, zNear) ?: return
    val fbr = project(xR, yBottom, zNear) ?: return
    val ftl = project(xL, yT, zNear) ?: return
    val ftr = project(xR, yT, zNear) ?: return
    val btl = project(xL, yT, zFar) ?: return
    val btr = project(xR, yT, zFar) ?: return
    val bbl = project(xL, yBottom, zFar) ?: return
    val bbr = project(xR, yBottom, zFar) ?: return

    // Side faces visible when offset from camX
    if (camX < xL) {
      drawQuad(bbl, fbl, ftl, btl, sideColor)
    } else if (camX > xR) {
      drawQuad(fbr, bbr, btr, ftr, sideColor)
    }
    // Top face (always visible since camera is above)
    if (camY > yT) {
      drawQuad(ftl, ftr, btr, btl, topColor)
    }
    // Front face facing camera
    drawQuad(fbl, fbr, ftr, ftl, frontColor)
  }

  // 1. 3D Atmospheric Sky + Sun Glow + Distant Skyline Monoliths
  drawRect(
    brush =
      Brush.verticalGradient(
        colors = listOf(pal.skyTop, pal.skyHorizon, lerp(pal.skyHorizon, Color.Black, 0.45f)),
      ),
  )

  val sunCenter = Offset(w * 0.5f - camX * w * 0.08f, horizonY * 0.72f)
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(pal.bossCore.copy(alpha = 0.48f), pal.bossCore.copy(alpha = 0.14f), Color.Transparent),
        center = sunCenter,
        radius = w * 0.45f,
      ),
    radius = w * 0.45f,
    center = sunCenter,
  )

  // Distant floating sky towers for depth parallax
  for (i in -3..3) {
    if (i == 0) continue
    val px = w * (0.5f + i * 0.16f) - camX * w * 0.06f
    val ph = h * (0.08f + (abs(i) % 3) * 0.035f)
    val pw = w * 0.055f
    drawRect(
      color = lerp(pal.skyHorizon, pal.railColor, 0.55f).copy(alpha = 0.65f),
      topLeft = Offset(px - pw * 0.5f, horizonY - ph * 0.65f),
      size = Size(pw, ph),
    )
  }

  // Horizon mist band
  drawRect(
    brush =
      Brush.verticalGradient(
        colors = listOf(Color.Transparent, pal.skyHorizon.copy(alpha = 0.42f), Color.Transparent),
        startY = horizonY - h * 0.06f,
        endY = horizonY + h * 0.10f,
      ),
  )

  // 2. 3D Perspective Sky-Bridge Deck & Raised Side Curbs
  val segLen = 2.6f
  val firstZ = ((runner.z - 2.4f) / segLen).toInt() * segLen
  val maxDrawZ = min(runner.z + 39f, runner.bossZ + 7.5f)
  val bw = GateRushEngine.BRIDGE_HALF_WIDTH + 0.14f

  var zCursor = firstZ
  var stripIdx = (firstZ / segLen).toInt()
  while (zCursor < maxDrawZ) {
    val z0 = zCursor
    val z1 = (zCursor + segLen).coerceAtMost(maxDrawZ)
    if (z1 > camZ + 0.5f) {
      val p0L = project(-bw, 0f, z0)
      val p0R = project(bw, 0f, z0)
      val p1R = project(bw, 0f, z1)
      val p1L = project(-bw, 0f, z1)
      if (p0L != null && p0R != null && p1R != null && p1L != null) {
        val even = (stripIdx and 1) == 0
        val roadCol = if (even) pal.deckColor else lerp(pal.deckColor, Color.Black, 0.14f)
        drawQuad(p0L, p0R, p1R, p1L, roadCol)

        // Left & Right glowing lane borders + center divider
        val m0L = project(-0.025f, 0.005f, z0)
        val m0R = project(0.025f, 0.005f, z0)
        val m1R = project(0.025f, 0.005f, z1)
        val m1L = project(-0.025f, 0.005f, z1)
        if (even && m0L != null && m0R != null && m1R != null && m1L != null) {
          drawQuad(m0L, m0R, m1R, m1L, Color.White.copy(alpha = 0.28f))
        }

        // Raised 3D Side Curbs
        val curbW = 0.10f
        val curbH = 0.16f
        val czMid = (z0 + z1) * 0.5f
        val railFront = if (even) lerp(pal.railColor, accentColor, 0.16f) else pal.railColor
        val railTop = lerp(railFront, Color.White, 0.20f)
        val railSide = lerp(pal.railColor, Color.Black, 0.35f)
        drawBox3D(-bw - curbW * 0.4f, 0f, czMid, curbW * 0.5f, curbH, segLen * 0.5f, railFront, railTop, railSide)
        drawBox3D(bw + curbW * 0.4f, 0f, czMid, curbW * 0.5f, curbH, segLen * 0.5f, railFront, railTop, railSide)
      }
    }
    zCursor += segLen
    stripIdx++
  }

  // 3. Raised 3D Boss Arena Platform at end of Bridge
  val bossPlatZ = runner.bossZ + 1.4f
  if (bossPlatZ >= runner.z - 2f && bossPlatZ <= runner.z + 42f) {
    val platHalfW = bw * 1.45f
    val platHalfD = 2.8f
    drawBox3D(
      cx = 0f,
      yBottom = -0.35f,
      cz = bossPlatZ,
      halfW = platHalfW,
      height = 0.36f,
      halfD = platHalfD,
      frontColor = lerp(pal.bossArmor, pal.bossCore, 0.25f),
      topColor = lerp(pal.deckColor, pal.bossCore, 0.16f),
      sideColor = lerp(pal.railColor, Color.Black, 0.4f),
    )
    // Inner glowing boss summoning circle
    val ringC = project(0f, 0.02f, bossPlatZ)
    if (ringC != null) {
      val rx = ringC.scale * 1.15f
      val ry = rx * 0.32f
      drawOval(
        color = pal.bossCore.copy(alpha = 0.35f + runner.bossWindup * 0.35f),
        topLeft = Offset(ringC.sx - rx, ringC.sy - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = (ringC.scale * 0.05f).coerceIn(2f, 6f)),
      )
    }
  }

  // 4. Collect Depth-Sorted 3D Entities (Gates, Spikes, Boss, Squad, Particles)
  val items = ArrayList<DepthItem>(64)

  // Spike Barriers
  for (sp in runner.upcomingSpikes) {
    items.add(
      DepthItem(sp.z) {
        drawBox3D(
          cx = sp.xCenter,
          yBottom = 0f,
          cz = sp.z,
          halfW = sp.halfWidth,
          height = 0.16f,
          halfD = 0.16f,
          frontColor = Color(0xFF7F1D1D),
          topColor = Color(0xFFEF4444),
          sideColor = Color(0xFF450A0A),
        )
        // 3D metallic spikes rising from base
        for (k in -1..1) {
          val sx = sp.xCenter + k * (sp.halfWidth * 0.56f)
          val baseL = project(sx - 0.07f, 0.16f, sp.z)
          val baseR = project(sx + 0.07f, 0.16f, sp.z)
          val tip = project(sx, 0.56f, sp.z)
          if (baseL != null && baseR != null && tip != null) {
            val spikePath =
              Path().apply {
                moveTo(baseL.sx, baseL.sy)
                lineTo(baseR.sx, baseR.sy)
                lineTo(tip.sx, tip.sy)
                close()
              }
            drawPath(spikePath, color = Color(0xFFFCA5A5))
            drawPath(spikePath, color = Color(0xFF991B1B), style = Stroke(width = 1.6f))
          }
        }
      }
    )
  }

  // Paired 3D Holographic Math Gates
  for (row in runner.upcomingRows) {
    items.add(
      DepthItem(row.z) {
        val gateHeight = 1.48f
        val postW = 0.065f
        val leftColor =
          when {
            row.left.isStickUpgrade -> pal.stickGateColor
            row.left.isPositive -> pal.goodGateColor
            else -> pal.badGateColor
          }
        val rightColor =
          when {
            row.right.isStickUpgrade -> pal.stickGateColor
            row.right.isPositive -> pal.goodGateColor
            else -> pal.badGateColor
          }

        // Translucent 3D Holographic Curtains
        fun drawGateCurtain(x0: Float, x1: Float, col: Color, label: String) {
          val pbl = project(x0, 0.03f, row.z) ?: return
          val pbr = project(x1, 0.03f, row.z) ?: return
          val ptl = project(x0, gateHeight - 0.10f, row.z) ?: return
          val ptr = project(x1, gateHeight - 0.10f, row.z) ?: return

          val curtain =
            Path().apply {
              moveTo(pbl.sx, pbl.sy)
              lineTo(pbr.sx, pbr.sy)
              lineTo(ptr.sx, ptr.sy)
              lineTo(ptl.sx, ptl.sy)
              close()
            }
          drawPath(
            curtain,
            brush =
              Brush.verticalGradient(
                colors = listOf(col.copy(alpha = 0.72f), col.copy(alpha = 0.34f)),
                startY = ptl.sy,
                endY = pbl.sy,
              ),
          )
          drawPath(curtain, color = lerp(col, Color.White, 0.45f).copy(alpha = 0.85f), style = Stroke(width = 2.2f))

          // Top Lintel Beam
          drawBox3D(
            cx = (x0 + x1) * 0.5f,
            yBottom = gateHeight - 0.10f,
            cz = row.z,
            halfW = (x1 - x0) * 0.5f,
            height = 0.14f,
            halfD = 0.08f,
            frontColor = lerp(col, Color.White, 0.25f),
            topColor = lerp(col, Color.White, 0.55f),
            sideColor = lerp(col, Color.Black, 0.35f),
          )

          // Crisp scaled 3D text inside gate curtain
          val center = project((x0 + x1) * 0.5f, gateHeight * 0.48f, row.z)
          if (center != null) {
            val fontSize = (center.scale * 0.25f).coerceIn(9f, 44f)
            val txtPaint = GateTextPaints.labelPaint
            val shPaint = GateTextPaints.shadowPaint
            txtPaint.textSize = fontSize
            shPaint.textSize = fontSize
            val ty = center.sy + fontSize * 0.35f
            drawContext.canvas.nativeCanvas.drawText(label, center.sx + 1.8f, ty + 2.2f, shPaint)
            drawContext.canvas.nativeCanvas.drawText(label, center.sx, ty, txtPaint)
          }
        }

        drawGateCurtain(-bw + 0.05f, -0.04f, leftColor, row.left.label)
        drawGateCurtain(0.04f, bw - 0.05f, rightColor, row.right.label)

        // 3D Metallic Gate Pillars (Left, Center, Right)
        for (px in listOf(-bw + 0.03f, 0f, bw - 0.03f)) {
          drawBox3D(
            cx = px,
            yBottom = 0f,
            cz = row.z,
            halfW = postW,
            height = gateHeight + 0.05f,
            halfD = postW,
            frontColor = Color(0xFF94A3B8),
            topColor = Color(0xFFE2E8F0),
            sideColor = Color(0xFF475569),
          )
        }
      }
    )
  }

  // 3D Boss Colossus
  if (runner.bossZ + 1.5f <= runner.z + 40f && runner.phase != RunnerPhase.BOSS_CLEARED) {
    items.add(
      DepthItem(runner.bossZ + 1.5f) {
        draw3DBossColossus(
          bossZ = runner.bossZ + 1.5f,
          runner = runner,
          pal = pal,
          rivalColor = rivalColor,
          elapsedSec = elapsedSec,
          project = ::project,
          drawBox3D = ::drawBox3D,
        )
      }
    )
  }

  // 3D Squad Stickmen + Captain Hero
  if (runner.units > 0 && runner.phase != RunnerPhase.ELIMINATED) {
    val visualCount = min(runner.units, 26)
    for (idx in 0 until visualCount) {
      val isHero = idx == 0
      val ring = if (isHero) 0 else ((idx - 1) / 5) + 1
      val angle = if (isHero) 0f else ((idx - 1) % 5) * (2f * PI.toFloat() / 5f) + ring * 0.45f
      val ox = if (isHero) 0f else cos(angle) * (0.17f * ring).coerceAtMost(0.54f)
      val oz = if (isHero) 0.16f else -0.14f - (ring - 1) * 0.24f + sin(angle) * 0.08f
      val ux = (runner.x + ox).coerceIn(-bw + 0.12f, bw - 0.12f)
      val uz = runner.z + oz
      val stridePhase = elapsedSec * 12f + idx * 1.15f
      val hitScale = if (isHero) 1.32f else 0.92f

      items.add(
        DepthItem(uz) {
          draw3DStickFighter(
            wx = ux,
            wz = uz,
            isHero = isHero,
            scaleMult = hitScale,
            unitColor = accentColor,
            stickLevel = runner.stickLevel,
            stridePhase = stridePhase,
            inAttack = runner.phase == RunnerPhase.BOSS_FIGHT || runner.phase == RunnerPhase.FINAL_CLASH,
            project = ::project,
          )
        }
      )
    }
  }

  // 3D Burst Particles
  for (pt in runner.particles) {
    items.add(
      DepthItem(pt.z) {
        val p3 = project(pt.x, pt.y, pt.z) ?: return@DepthItem
        val rad = (p3.scale * 0.075f).coerceIn(2f, 14f)
        val col = if (pt.isGood) pal.goodGateColor else pal.badGateColor
        drawCircle(col.copy(alpha = pt.alpha), rad, Offset(p3.sx, p3.sy))
        drawCircle(Color.White.copy(alpha = pt.alpha * 0.7f), rad * 0.45f, Offset(p3.sx - rad * 0.2f, p3.sy - rad * 0.2f))
      }
    )
  }

  // Painter's Algorithm Sort: Far -> Near
  items.sortByDescending { it.z }
  for (it in items) {
    it.draw(this)
  }

  // Squad Count Floating Badge over Captain
  if (runner.units > 0) {
    val badgePos = project(runner.x, 1.32f, runner.z + 0.15f)
    if (badgePos != null) {
      val bwPx = 56f
      val bhPx = 22f
      drawRoundRect(
        color = Color.Black.copy(alpha = 0.78f),
        topLeft = Offset(badgePos.sx - bwPx * 0.5f, badgePos.sy - bhPx * 0.5f),
        size = Size(bwPx, bhPx),
        cornerRadius = CornerRadius(11f, 11f),
      )
      drawRoundRect(
        color = accentColor,
        topLeft = Offset(badgePos.sx - bwPx * 0.5f, badgePos.sy - bhPx * 0.5f),
        size = Size(bwPx, bhPx),
        cornerRadius = CornerRadius(11f, 11f),
        style = Stroke(width = 2f),
      )
      val p = GateTextPaints.labelPaint
      p.textSize = 14f
      p.color = accentColor.toArgb()
      drawContext.canvas.nativeCanvas.drawText("×${runner.units}", badgePos.sx, badgePos.sy + 5f, p)
      p.color = android.graphics.Color.WHITE
    }
  }

  // Gate Feedback Floating Callout
  if (runner.gateFlashAlpha > 0.02f && runner.gateFlashLabel.isNotEmpty()) {
    val p = GateTextPaints.labelPaint
    val sh = GateTextPaints.shadowPaint
    val sz = 28f + (1f - runner.gateFlashAlpha) * 8f
    p.textSize = sz
    sh.textSize = sz
    val popCol = if (runner.gateFlashPositive) pal.goodGateColor else pal.badGateColor
    p.color = popCol.copy(alpha = runner.gateFlashAlpha).toArgb()
    sh.color = Color.Black.copy(alpha = runner.gateFlashAlpha * 0.8f).toArgb()
    val cy = h * 0.42f - (1f - runner.gateFlashAlpha) * 34f
    drawContext.canvas.nativeCanvas.drawText(runner.gateFlashLabel, w * 0.5f + 2f, cy + 2f, sh)
    drawContext.canvas.nativeCanvas.drawText(runner.gateFlashLabel, w * 0.5f, cy, p)
    p.color = android.graphics.Color.WHITE
    sh.color = android.graphics.Color.argb(190, 0, 0, 0)
  }

  // Hit Red Vignette Flash
  if (runner.hitFlashAlpha > 0.01f) {
    drawRect(color = pal.badGateColor.copy(alpha = runner.hitFlashAlpha * 0.34f))
  }
}

private fun DrawScope.draw3DStickFighter(
  wx: Float,
  wz: Float,
  isHero: Boolean,
  scaleMult: Float,
  unitColor: Color,
  stickLevel: Int,
  stridePhase: Float,
  inAttack: Boolean,
  project: (Float, Float, Float) -> Proj3D?,
) {
  val bob = abs(sin(stridePhase)) * 0.06f * scaleMult
  val shadow = project(wx, 0.01f, wz) ?: return
  val baseR = (shadow.scale * 0.085f * scaleMult).coerceIn(2f, 22f)
  drawOval(
    color = Color.Black.copy(alpha = 0.38f),
    topLeft = Offset(shadow.sx - baseR, shadow.sy - baseR * 0.45f),
    size = Size(baseR * 2f, baseR * 0.9f),
  )

  val legSwing = sin(stridePhase) * 0.08f * scaleMult
  val hip = project(wx, 0.28f * scaleMult + bob, wz) ?: return
  val shoulder = project(wx, 0.60f * scaleMult + bob, wz) ?: return
  val footL = project(wx - 0.045f * scaleMult, (0.04f + maxOf(0f, legSwing)) * scaleMult, wz + legSwing * 0.8f)
  val footR = project(wx + 0.045f * scaleMult, (0.04f + maxOf(0f, -legSwing)) * scaleMult, wz - legSwing * 0.8f)
  val head = project(wx, 0.74f * scaleMult + bob, wz) ?: return

  val limbStroke = (hip.scale * 0.045f * scaleMult).coerceIn(1.6f, 8f)
  val darkCol = lerp(unitColor, Color.Black, 0.36f)
  val brightCol = lerp(unitColor, Color.White, 0.32f)

  if (footL != null) drawLine(darkCol, Offset(hip.sx, hip.sy), Offset(footL.sx, footL.sy), limbStroke, StrokeCap.Round)
  if (footR != null) drawLine(darkCol, Offset(hip.sx, hip.sy), Offset(footR.sx, footR.sy), limbStroke, StrokeCap.Round)

  // Torso Capsule
  val torsoStroke = (hip.scale * 0.085f * scaleMult).coerceIn(2.5f, 15f)
  drawLine(unitColor, Offset(hip.sx, hip.sy), Offset(shoulder.sx, shoulder.sy), torsoStroke, StrokeCap.Round)
  drawLine(brightCol, Offset(hip.sx - torsoStroke * 0.2f, hip.sy), Offset(shoulder.sx - torsoStroke * 0.2f, shoulder.sy), torsoStroke * 0.35f, StrokeCap.Round)

  // Head Sphere
  val headR = (head.scale * 0.095f * scaleMult).coerceIn(2.6f, 17f)
  drawPbrSphere(Offset(head.sx, head.sy), headR, unitColor, metallic = isHero, showShadow = false)

  // Hero Crown Accent
  if (isHero) {
    drawCircle(Color(0xFFFACC15), headR * 0.42f, Offset(head.sx, head.sy - headR * 1.15f))
  }

  // Stick / Upgraded 3D Weapon in Right Hand
  val swing = if (inAttack) sin(stridePhase * 1.7f) * 0.26f else sin(stridePhase) * 0.08f
  val hand = project(wx + 0.11f * scaleMult, 0.50f * scaleMult + bob, wz + 0.05f) ?: return
  val weaponLen = (0.34f + (stickLevel.coerceAtMost(14) * 0.045f)) * (if (isHero) 1.28f else 0.86f)
  val tip = project(wx + 0.14f * scaleMult + swing * 0.35f, (0.52f + weaponLen * 0.85f) * scaleMult + bob, wz + 0.18f + swing) ?: return

  val weaponColor =
    when {
      stickLevel <= 1 -> Color(0xFFB45309) // Oak Stick
      stickLevel <= 3 -> Color(0xFF94A3B8) // Iron Club
      stickLevel <= 6 -> Color(0xFFE2E8F0) // Steel Halberd
      stickLevel <= 11 -> Color(0xFF22D3EE) // Plasma Glaive
      else -> Color(0xFFFACC15) // Titan Crown Blade
    }
  val stickWidth = (hand.scale * (0.030f + stickLevel.coerceAtMost(10) * 0.004f) * scaleMult).coerceIn(1.5f, 11f)
  drawLine(weaponColor, Offset(hand.sx, hand.sy), Offset(tip.sx, tip.sy), stickWidth, StrokeCap.Round)
  if (stickLevel >= 4) {
    // Glowing weapon head/blade tip
    drawCircle(weaponColor, stickWidth * 1.15f, Offset(tip.sx, tip.sy))
    drawCircle(Color.White.copy(alpha = 0.78f), stickWidth * 0.52f, Offset(tip.sx, tip.sy))
  }
}

private fun DrawScope.draw3DBossColossus(
  bossZ: Float,
  runner: RunnerTrackSnapshot,
  pal: GateRushPaletteId,
  rivalColor: Color,
  elapsedSec: Float,
  project: (Float, Float, Float) -> Proj3D?,
  drawBox3D: (Float, Float, Float, Float, Float, Float, Color, Color, Color) -> Unit,
) {
  val slamJump = if (runner.phase == RunnerPhase.BOSS_FIGHT) sin(runner.bossWindup * PI.toFloat()) * 0.32f else sin(elapsedSec * 2.2f) * 0.04f
  val armorCol = if (runner.bossFlashAlpha > 0.1f) lerp(pal.bossArmor, Color.White, runner.bossFlashAlpha * 0.75f) else pal.bossArmor
  val coreCol = lerp(pal.bossCore, Color.White, runner.bossWindup * 0.45f)

  // Legs
  drawBox3D(-0.24f, 0f, bossZ, 0.13f, 0.58f, 0.16f, armorCol, lerp(armorCol, Color.White, 0.25f), lerp(armorCol, Color.Black, 0.35f))
  drawBox3D(0.24f, 0f, bossZ, 0.13f, 0.58f, 0.16f, armorCol, lerp(armorCol, Color.White, 0.25f), lerp(armorCol, Color.Black, 0.35f))

  // Armored Torso
  drawBox3D(0f, 0.56f + slamJump, bossZ, 0.44f, 0.76f, 0.28f, armorCol, lerp(armorCol, Color.White, 0.3f), lerp(armorCol, Color.Black, 0.35f))

  // Shoulders
  drawBox3D(-0.56f, 0.96f + slamJump, bossZ, 0.17f, 0.36f, 0.22f, rivalColor, lerp(rivalColor, Color.White, 0.35f), lerp(rivalColor, Color.Black, 0.4f))
  drawBox3D(0.56f, 0.96f + slamJump, bossZ, 0.17f, 0.36f, 0.22f, rivalColor, lerp(rivalColor, Color.White, 0.35f), lerp(rivalColor, Color.Black, 0.4f))

  // Boss Head & Horns
  drawBox3D(0f, 1.32f + slamJump, bossZ, 0.24f, 0.36f, 0.22f, lerp(armorCol, Color.Black, 0.2f), coreCol, lerp(armorCol, Color.Black, 0.45f))

  // Reactor Core Sphere on Chest
  val corePos = project(0f, 0.96f + slamJump, bossZ - 0.30f)
  if (corePos != null) {
    val cr = (corePos.scale * 0.20f).coerceIn(4f, 36f)
    drawCircle(coreCol.copy(alpha = 0.32f), cr * 1.55f, Offset(corePos.sx, corePos.sy))
    drawPbrSphere(Offset(corePos.sx, corePos.sy), cr, coreCol, metallic = true, showShadow = false)
  }

  // Giant Hammer Arm Winding Up
  val hammerLift = if (runner.phase == RunnerPhase.BOSS_FIGHT) runner.bossWindup * 0.75f else 0.15f
  val hand = project(0.62f, 0.85f + slamJump + hammerLift, bossZ - 0.25f)
  val mace = project(0.62f, 0.38f + slamJump + hammerLift * 1.4f, bossZ - 0.55f)
  if (hand != null && mace != null) {
    drawLine(Color(0xFF94A3B8), Offset(hand.sx, hand.sy), Offset(mace.sx, mace.sy), (hand.scale * 0.08f).coerceIn(3f, 14f), StrokeCap.Round)
    val mr = (mace.scale * 0.18f).coerceIn(4f, 28f)
    drawPbrSphere(Offset(mace.sx, mace.sy), mr, coreCol, metallic = true, showShadow = false)
  }

  // Boss Overhead HP Bar
  val hpPos = project(0f, 1.98f + slamJump, bossZ)
  if (hpPos != null) {
    val barW = (hpPos.scale * 1.25f).coerceIn(58f, 180f)
    val barH = (barW * 0.14f).coerceIn(8f, 16f)
    val frac = (runner.bossHp / runner.bossMaxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.82f),
      topLeft = Offset(hpPos.sx - barW * 0.5f, hpPos.sy - barH * 0.5f),
      size = Size(barW, barH),
      cornerRadius = CornerRadius(barH * 0.5f, barH * 0.5f),
    )
    if (frac > 0.01f) {
      drawRoundRect(
        color = pal.badGateColor,
        topLeft = Offset(hpPos.sx - barW * 0.5f + 2f, hpPos.sy - barH * 0.5f + 2f),
        size = Size((barW - 4f) * frac, barH - 4f),
        cornerRadius = CornerRadius(barH * 0.4f, barH * 0.4f),
      )
    }
    drawRoundRect(
      color = Color.White.copy(alpha = 0.65f),
      topLeft = Offset(hpPos.sx - barW * 0.5f, hpPos.sy - barH * 0.5f),
      size = Size(barW, barH),
      cornerRadius = CornerRadius(barH * 0.5f, barH * 0.5f),
      style = Stroke(width = 1.6f),
    )
  }
}
