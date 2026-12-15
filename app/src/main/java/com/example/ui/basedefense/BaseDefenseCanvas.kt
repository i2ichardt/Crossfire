package com.example.ui.basedefense

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.example.basedefense.BaseDefenseGeometry
import com.example.basedefense.BaseDefenseSnapshot
import com.example.basedefense.BaseEnemy
import com.example.basedefense.EnemyType
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import com.example.model.BaseDefensePaletteId
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BaseDefenseCanvas(
  palette: BaseDefensePaletteId,
  snapshot: BaseDefenseSnapshot,
  onArenaTap: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  Canvas(
    modifier =
      modifier
        .fillMaxSize()
        .clipToBounds()
        .background(palette.bgColor)
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent()
              if (event.type == PointerEventType.Press) {
                val unit =
                  minOf(
                    size.width / BaseDefenseGeometry.WIDTH,
                    size.height / BaseDefenseGeometry.HEIGHT,
                  )
                val ox = (size.width - BaseDefenseGeometry.WIDTH * unit) * 0.5f
                val oy = (size.height - BaseDefenseGeometry.HEIGHT * unit) * 0.5f
                for (change in event.changes) {
                  if (change.pressed && !change.previousPressed) {
                    val nx = ((change.position.x - ox) / unit).coerceIn(0f, BaseDefenseGeometry.WIDTH)
                    val ny = ((change.position.y - oy) / unit).coerceIn(0f, BaseDefenseGeometry.HEIGHT)
                    change.consume()
                    onArenaTap(nx, ny)
                  }
                }
              }
            }
          }
        }
  ) {
    val unit = minOf(size.width / BaseDefenseGeometry.WIDTH, size.height / BaseDefenseGeometry.HEIGHT)
    val ox = (size.width - BaseDefenseGeometry.WIDTH * unit) * 0.5f
    val oy = (size.height - BaseDefenseGeometry.HEIGHT * unit) * 0.5f

    val shake = snapshot.screenShake
    val shakeX = if (shake > 0.01f) (Random.nextFloat() - 0.5f) * shake * 12f else 0f
    val shakeY = if (shake > 0.01f) (Random.nextFloat() - 0.5f) * shake * 12f else 0f

    fun sx(nx: Float) = ox + nx * unit + shakeX
    fun sy(ny: Float) = oy + ny * unit + shakeY

    // 1. Tactical grid
    val gridStep = 0.125f
    var gx = gridStep
    while (gx < BaseDefenseGeometry.WIDTH) {
      drawLine(
        color = palette.gridColor.copy(alpha = 0.65f),
        start = Offset(sx(gx), sy(0f)),
        end = Offset(sx(gx), sy(BaseDefenseGeometry.HEIGHT)),
        strokeWidth = 1f,
      )
      gx += gridStep
    }
    var gy = gridStep
    while (gy < BaseDefenseGeometry.HEIGHT) {
      drawLine(
        color = palette.gridColor.copy(alpha = 0.65f),
        start = Offset(sx(0f), sy(gy)),
        end = Offset(sx(BaseDefenseGeometry.WIDTH), sy(gy)),
        strokeWidth = 1f,
      )
      gy += gridStep
    }

    // 2. Center Dimensional Spawn Rift
    val midY = sy(BaseDefenseGeometry.MID_Y)
    drawRect(
      brush =
        Brush.verticalGradient(
          colors = listOf(Color.Transparent, palette.riftColor.copy(alpha = 0.24f), Color.Transparent),
          startY = midY - 0.06f * unit,
          endY = midY + 0.06f * unit,
        ),
      topLeft = Offset(sx(0f), midY - 0.06f * unit),
      size = Size(BaseDefenseGeometry.WIDTH * unit, 0.12f * unit),
    )
    drawLine(
      color = palette.riftColor.copy(alpha = 0.85f),
      start = Offset(sx(0.03f), midY),
      end = Offset(sx(0.97f), midY),
      strokeWidth = 3f,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.03f * unit, 0.018f * unit)),
    )

    // 3. P2 (Top) and P1 (Bottom) Command Bases
    drawCommandBase(
      isP1 = false,
      baseY = BaseDefenseGeometry.P2_BASE_Y,
      hp = snapshot.metrics.p2Hp,
      maxHp = snapshot.metrics.maxHp,
      hitFlash = snapshot.metrics.p2HitFlashSec,
      accent = palette.p2BaseColor,
      unit = unit,
      sx = ::sx,
      sy = ::sy,
      artStyle = artStyle,
      sprites = sprites,
    )
    drawCommandBase(
      isP1 = true,
      baseY = BaseDefenseGeometry.P1_BASE_Y,
      hp = snapshot.metrics.p1Hp,
      maxHp = snapshot.metrics.maxHp,
      hitFlash = snapshot.metrics.p1HitFlashSec,
      accent = palette.p1BaseColor,
      unit = unit,
      sx = ::sx,
      sy = ::sy,
      artStyle = artStyle,
      sprites = sprites,
    )

    // 4. Optional Map Barriers & Pylons
    for (b in snapshot.barriers) {
      drawRoundRect(
        color = palette.gridColor.copy(alpha = 0.92f),
        topLeft = Offset(sx(b.left), sy(b.top)),
        size = Size((b.right - b.left) * unit, (b.bottom - b.top) * unit),
        cornerRadius = CornerRadius(6f, 6f),
      )
      drawRoundRect(
        color = palette.riftColor.copy(alpha = 0.6f),
        topLeft = Offset(sx(b.left), sy(b.top)),
        size = Size((b.right - b.left) * unit, (b.bottom - b.top) * unit),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(2f),
      )
    }
    for (p in snapshot.pylons) {
      val c = Offset(sx(p.x), sy(p.y))
      val r = p.radius * unit
      drawCircle(color = palette.gridColor, radius = r, center = c)
      drawCircle(color = palette.riftColor, radius = r, center = c, style = Stroke(2.5f))
      drawCircle(color = palette.riftColor.copy(alpha = 0.45f), radius = r * 0.45f, center = c)
    }

    // 5. Marching Enemies
    for (e in snapshot.enemies) {
      val fill =
        when {
          e.hitFlashSec > 0f -> Color.White
          e.targetIsP1 -> palette.p2BaseColor.copy(alpha = 0.92f)
          else -> palette.p1BaseColor.copy(alpha = 0.92f)
        }
      val core = if (e.targetIsP1) palette.riftColor else Color(0xFFFFFFFF)
      drawEnemyUnit(e, fill, core, unit, ::sx, ::sy, artStyle, sprites, snapshot.metrics.elapsedSec)
    }

    // 6. Tap Laser Zap Beams & Rings
    for (z in snapshot.zaps) {
      val alpha = (z.life / z.maxLife).coerceIn(0f, 1f)
      val c = if (z.isP1) palette.p1BaseColor else palette.p2BaseColor
      drawLine(
        color = c.copy(alpha = alpha * 0.85f),
        start = Offset(sx(z.fromX), sy(z.fromY)),
        end = Offset(sx(z.toX), sy(z.toY)),
        strokeWidth = if (z.hitEnemy) 4.5f * alpha + 1.5f else 2f * alpha,
        cap = StrokeCap.Round,
      )
      val ringR = (0.02f + (1f - alpha) * 0.055f) * unit
      drawCircle(
        color = (if (z.hitEnemy) Color.White else c).copy(alpha = alpha),
        radius = ringR,
        center = Offset(sx(z.toX), sy(z.toY)),
        style = Stroke(width = 2.5f),
      )
    }

    // 7. Explosion Sparks
    for (sp in snapshot.sparks) {
      val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
      val c =
        when {
          sp.isRiftColor -> palette.riftColor
          sp.isP1Color -> palette.p1BaseColor
          else -> palette.p2BaseColor
        }
      drawCircle(
        color = c.copy(alpha = alpha),
        radius = (2.5f + alpha * 2.0f) * (unit / 420f).coerceIn(0.6f, 1.4f),
        center = Offset(sx(sp.x), sy(sp.y)),
      )
    }
  }
}

private fun DrawScope.drawCommandBase(
  isP1: Boolean,
  baseY: Float,
  hp: Int,
  maxHp: Int,
  hitFlash: Float,
  accent: Color,
  unit: Float,
  sx: (Float) -> Float,
  sy: (Float) -> Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val lineColor = if (hitFlash > 0.02f) Color(0xFFFF3B30) else accent
  val yPx = sy(baseY)
  val shieldGlowY = if (isP1) yPx + 0.045f * unit else yPx - 0.045f * unit

  drawRect(
    brush =
      Brush.verticalGradient(
        colors =
          if (isP1) listOf(Color.Transparent, lineColor.copy(alpha = 0.25f))
          else listOf(lineColor.copy(alpha = 0.25f), Color.Transparent),
        startY = if (isP1) yPx else shieldGlowY - 0.06f * unit,
        endY = if (isP1) shieldGlowY + 0.06f * unit else yPx,
      ),
    topLeft = Offset(sx(0f), minOf(yPx, shieldGlowY - 0.06f * unit)),
    size = Size(BaseDefenseGeometry.WIDTH * unit, 0.11f * unit),
  )

  // Energy perimeter line
  drawLine(
    color = lineColor,
    start = Offset(sx(0.03f), yPx),
    end = Offset(sx(0.97f), yPx),
    strokeWidth = 3.5f,
    cap = StrokeCap.Round,
  )

  // Command Turret Core (8-bit/16-bit starfighter turret or vector core)
  val coreCenter = Offset(sx(0.50f), yPx)
  val r = 0.042f * unit
  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    drawCircle(color = lineColor.copy(alpha = 0.22f), radius = r * 1.35f, center = coreCenter)
    drawCrispSpriteCentered(
      bitmap = sprites.ship(artStyle, isP1),
      center = coreCenter,
      widthPx = r * 2.65f,
      heightPx = r * 2.65f,
      rotationDegrees = if (isP1) 0f else 180f,
      colorFilter = if (hitFlash > 0.02f) ColorFilter.tint(Color(0xFFFF3B30), BlendMode.SrcAtop) else null,
    )
  } else {
    drawCircle(color = Color(0xFF0B1120), radius = r, center = coreCenter)
    drawCircle(color = lineColor, radius = r, center = coreCenter, style = Stroke(3f))
    val hpRatio = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    drawCircle(color = lineColor.copy(alpha = 0.35f + 0.65f * hpRatio), radius = r * 0.55f, center = coreCenter)
  }
}

private fun DrawScope.drawEnemyUnit(
  e: BaseEnemy,
  fill: Color,
  core: Color,
  unit: Float,
  sx: (Float) -> Float,
  sy: (Float) -> Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  timeSec: Float,
) {
  val cx = sx(e.x)
  val cy = sy(e.y)
  val r = e.radius * unit
  val dir = if (e.targetIsP1) 1f else -1f

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val walkTick = ((timeSec * 6f + e.id * 0.7f).toInt() % 2)
    val flipX = if (walkTick == 0) 1f else -1f
    val bob = -abs(sin(timeSec * 8f + e.id)) * r * 0.22f
    val tintFilter =
      if (e.hitFlashSec > 0f) ColorFilter.tint(Color.White, BlendMode.SrcAtop)
      else ColorFilter.tint(fill.copy(alpha = 0.45f), BlendMode.SrcAtop)

    when (e.type) {
      EnemyType.SCOUT -> {
        drawCrispSpriteCentered(
          bitmap = sprites.alien(artStyle),
          center = Offset(cx, cy + bob),
          widthPx = r * 2.45f,
          scaleX = flipX,
          rotationDegrees = if (e.targetIsP1) 0f else 180f,
          colorFilter = tintFilter,
        )
      }
      EnemyType.RUSHER -> {
        drawCrispSpriteCentered(
          bitmap = sprites.ship(artStyle, isP1 = !e.targetIsP1),
          center = Offset(cx, cy),
          widthPx = r * 2.55f,
          rotationDegrees = if (e.targetIsP1) 180f else 0f,
          colorFilter = if (e.hitFlashSec > 0f) ColorFilter.tint(Color.White, BlendMode.SrcAtop) else null,
        )
      }
      EnemyType.BRUISER -> {
        drawCrispSpriteCentered(
          bitmap = sprites.mushroom(artStyle),
          center = Offset(cx, cy + bob * 0.6f),
          widthPx = r * 2.60f,
          scaleX = flipX,
          colorFilter = tintFilter,
        )
        // Armor HP pips above bruiser sprite
        val pipSpacing = r * 0.48f
        val startX = cx - ((e.hp - 1) * pipSpacing) * 0.5f
        for (i in 0 until e.hp) {
          drawCircle(
            color = Color.White,
            radius = r * 0.16f,
            center = Offset(startX + i * pipSpacing, cy - r * 1.1f),
          )
        }
      }
    }
    return
  }

  when (e.type) {
    EnemyType.SCOUT -> {
      val p =
        Path().apply {
          moveTo(cx, cy + dir * r)
          lineTo(cx + r * 0.88f, cy)
          lineTo(cx, cy - dir * r * 0.85f)
          lineTo(cx - r * 0.88f, cy)
          close()
        }
      drawPath(p, color = fill)
      drawPath(p, color = Color.White.copy(alpha = 0.85f), style = Stroke(2f))
      drawCircle(core, radius = r * 0.28f, center = Offset(cx, cy))
    }

    EnemyType.RUSHER -> {
      val p =
        Path().apply {
          moveTo(cx, cy + dir * r * 1.15f)
          lineTo(cx + r * 0.92f, cy - dir * r * 0.85f)
          lineTo(cx, cy - dir * r * 0.35f)
          lineTo(cx - r * 0.92f, cy - dir * r * 0.85f)
          close()
        }
      drawPath(p, color = fill)
      drawPath(p, color = Color.White, style = Stroke(2f))
    }

    EnemyType.BRUISER -> {
      val hex =
        Path().apply {
          for (i in 0 until 6) {
            val ang = (i * PI / 3.0).toFloat()
            val px = cx + cos(ang) * r
            val py = cy + sin(ang) * r
            if (i == 0) moveTo(px, py) else lineTo(px, py)
          }
          close()
        }
      drawPath(hex, color = fill)
      drawPath(hex, color = Color.White, style = Stroke(3f))
      // Armor HP pips inside hexagon
      val pipSpacing = r * 0.48f
      val startX = cx - ((e.hp - 1) * pipSpacing) * 0.5f
      for (i in 0 until e.hp) {
        drawCircle(
          color = Color.White,
          radius = r * 0.16f,
          center = Offset(startX + i * pipSpacing, cy),
        )
      }
    }
  }
}
