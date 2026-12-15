package com.example.ui.combat

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.combat.CombatGeometry
import com.example.combat.CombatSnapshot
import com.example.combat.TankState
import com.example.model.CombatPaletteId
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CombatCanvas(
  snapshot: CombatSnapshot,
  palette: CombatPaletteId,
  invisibleMode: Boolean,
  modifier: Modifier = Modifier,
) {
  val pbr = rememberPbrMaterials()
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  Canvas(modifier = modifier.fillMaxSize().clipToBounds()) {
    val scaleX = size.width / CombatGeometry.WIDTH
    val scaleY = size.height / CombatGeometry.HEIGHT
    val unit = minOf(scaleX, scaleY)
    val boardW = CombatGeometry.WIDTH * unit
    val boardH = CombatGeometry.HEIGHT * unit
    val originX = (size.width - boardW) * 0.5f
    val originY = (size.height - boardH) * 0.5f

    val shakeMag = snapshot.screenShake * unit * 0.012f
    val shakeX = if (shakeMag > 0.2f) (Random.nextFloat() * 2f - 1f) * shakeMag else 0f
    val shakeY = if (shakeMag > 0.2f) (Random.nextFloat() * 2f - 1f) * shakeMag else 0f

    fun sx(nx: Float) = originX + nx * unit + shakeX
    fun sy(ny: Float) = originY + ny * unit + shakeY

    // 1. PBR Arena Floor
    drawPbrTiledSurface(
      materials = pbr,
      kind = PbrMaterialKind.STONE,
      tintColor = palette.floorColor,
      tintAlpha = 0.62f,
      topLeft = Offset(originX, originY),
      rectSize = Size(boardW, boardH),
      keyLightStrength = 0.16f,
      aoVignetteStrength = 0.36f,
    )

    // Subtle CRT horizontal scanlines
    val scanStep = 6f
    var scanY = originY
    while (scanY < originY + boardH) {
      drawRect(
        color = Color.Black.copy(alpha = 0.08f),
        topLeft = Offset(originX, scanY),
        size = Size(boardW, 2f),
      )
      scanY += scanStep
    }

    // 2. Chunky PBR Beveled Maze Walls
    for (w in snapshot.walls) {
      val left = sx(w.left)
      val top = sy(w.top)
      val rw = (w.right - w.left) * unit
      val rh = (w.bottom - w.top) * unit
      drawPbrBeveledBlock(
        materials = pbr,
        kind = PbrMaterialKind.METAL,
        topLeft = Offset(left, top),
        rectSize = Size(rw, rh),
        tintColor = palette.wallColor,
        tintAlpha = 0.64f,
        cornerRadius = 4f,
        bevelHighlight = Color.White.copy(alpha = 0.35f),
      )
    }

    // 3. Tanks (8-bit/16-bit pixel tank sprites or authentic notched-tread Atari silhouette)
    drawAtariTank(
      tank = snapshot.p1Tank,
      cx = sx(snapshot.p1Tank.x),
      cy = sy(snapshot.p1Tank.y),
      unit = unit,
      color = palette.p1TankColor,
      invisibleMode = invisibleMode,
      isP1 = true,
      artStyle = artStyle,
      sprites = sprites,
    )
    drawAtariTank(
      tank = snapshot.p2Tank,
      cx = sx(snapshot.p2Tank.x),
      cy = sy(snapshot.p2Tank.y),
      unit = unit,
      color = palette.p2TankColor,
      invisibleMode = invisibleMode,
      isP1 = false,
      artStyle = artStyle,
      sprites = sprites,
    )

    // 4. Pixel Shells
    val shellSize = CombatGeometry.SHELL_RADIUS * 2.1f * unit
    for (s in snapshot.shells) {
      val col = if (s.ownerIsP1) palette.p1TankColor else palette.p2TankColor
      val px = sx(s.x) - shellSize * 0.5f
      val py = sy(s.y) - shellSize * 0.5f
      drawRect(
        color = Color.White,
        topLeft = Offset(px - 1f, py - 1f),
        size = Size(shellSize + 2f, shellSize + 2f),
      )
      drawRect(
        color = col,
        topLeft = Offset(px, py),
        size = Size(shellSize, shellSize),
      )
    }

    // 5. Pixel Explosion Particles
    val partSize = 0.014f * unit
    for (p in snapshot.particles) {
      val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
      val col =
        when {
          p.isWallColor -> palette.wallColor
          p.isP1Color -> palette.p1TankColor
          else -> palette.p2TankColor
        }
      drawRect(
        color = col.copy(alpha = alpha),
        topLeft = Offset(sx(p.x) - partSize * 0.5f, sy(p.y) - partSize * 0.5f),
        size = Size(partSize, partSize),
      )
    }

    // 6. Hit Flash
    if (snapshot.roundFlashSec > 0f) {
      val alpha = (snapshot.roundFlashSec / 0.38f).coerceIn(0f, 1f) * 0.22f
      val flashCol =
        when (snapshot.lastScorerIsP1) {
          true -> palette.p1TankColor
          false -> palette.p2TankColor
          null -> Color.White
        }
      drawRect(
        color = flashCol.copy(alpha = alpha),
        topLeft = Offset(originX, originY),
        size = Size(boardW, boardH),
      )
    }
  }
}

private fun DrawScope.drawAtariTank(
  tank: TankState,
  cx: Float,
  cy: Float,
  unit: Float,
  color: Color,
  invisibleMode: Boolean,
  isP1: Boolean,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val alpha =
    if (!invisibleMode) 1f
    else (tank.revealTimerSec / 0.45f).coerceIn(0.06f, 1f)

  if (alpha <= 0.07f && tank.hitSpinSec <= 0f) {
    // Faint radar ghost shimmer in stealth mode
    drawRect(
      color = color.copy(alpha = 0.08f),
      topLeft = Offset(cx - 0.02f * unit, cy - 0.02f * unit),
      size = Size(0.04f * unit, 0.04f * unit),
    )
    return
  }

  val r = CombatGeometry.TANK_RADIUS * unit
  val deg = tank.angleRad * (180f / PI.toFloat())
  val recoilOffset = tank.recoil * r * 0.16f

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val kickX = -sin(tank.angleRad) * recoilOffset * 1.4f
    val kickY = cos(tank.angleRad) * recoilOffset * 1.4f
    val sprSize = r * 2.75f
    drawCrispSpriteCentered(
      bitmap = sprites.tank(artStyle, isP1),
      center = Offset(cx + kickX, cy + kickY),
      widthPx = sprSize,
      heightPx = sprSize,
      rotationDegrees = deg,
      alpha = alpha,
    )
    // Bright pixel muzzle flash burst on firing
    if (tank.recoil > 0.55f) {
      val muzzleX = cx + sin(tank.angleRad) * r * 1.35f
      val muzzleY = cy - cos(tank.angleRad) * r * 1.35f
      val flashR = r * 0.48f * tank.recoil
      drawCircle(Color(0xFFFACC15).copy(alpha = 0.90f * alpha), flashR, Offset(muzzleX, muzzleY))
      drawCircle(Color.White.copy(alpha = 0.95f * alpha), flashR * 0.52f, Offset(muzzleX, muzzleY))
    }
    return
  }

  val c = color.copy(alpha = alpha)

  rotate(degrees = deg, pivot = Offset(cx, cy)) {
    // Left & Right notched Atari tank treads
    val treadW = r * 0.42f
    val treadH = r * 1.85f
    drawRect(
      color = c,
      topLeft = Offset(cx - r * 0.92f, cy - treadH * 0.5f),
      size = Size(treadW, treadH),
    )
    drawRect(
      color = c,
      topLeft = Offset(cx + r * 0.50f, cy - treadH * 0.5f),
      size = Size(treadW, treadH),
    )

    // Recessed rectangular center hull
    val hullW = r * 1.1f
    val hullH = r * 1.15f
    drawRect(
      color = c,
      topLeft = Offset(cx - hullW * 0.5f, cy - hullH * 0.5f),
      size = Size(hullW, hullH),
    )

    // Cannon turret barrel pointing forward (-Y)
    val barrelW = r * 0.24f
    val barrelH = r * 0.95f
    drawRect(
      color = c,
      topLeft = Offset(cx - barrelW * 0.5f, cy - hullH * 0.5f - barrelH + recoilOffset),
      size = Size(barrelW, barrelH),
    )
  }
}
