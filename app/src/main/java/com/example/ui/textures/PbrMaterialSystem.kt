package com.example.ui.textures

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.Shader
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.ui.parallax.DeviceTilt
import com.example.ui.parallax.SceneLight

enum class PbrMaterialKind {
  TURF,
  WOOD,
  FELT,
  STONE,
  METAL,
}

class PbrMaterialSet(
  private val brushes: Map<PbrMaterialKind, Brush>,
) {
  fun brushFor(kind: PbrMaterialKind): Brush = brushes[kind] ?: SolidColor(Color(0xFF1E293B))
}

object PbrMaterialCache {
  private var cachedSet: PbrMaterialSet? = null

  fun getOrCreate(context: Context): PbrMaterialSet {
    cachedSet?.let { return it }
    synchronized(this) {
      cachedSet?.let { return it }
      val appCtx = context.applicationContext ?: context
      val map =
        mapOf(
          PbrMaterialKind.TURF to createTiledBrush(appCtx, R.drawable.img_pbr_turf_1796943086959, 0.56f),
          PbrMaterialKind.WOOD to createTiledBrush(appCtx, R.drawable.img_pbr_wood_1796943093004, 0.62f),
          PbrMaterialKind.FELT to createTiledBrush(appCtx, R.drawable.img_pbr_felt_1796943100302, 0.52f),
          PbrMaterialKind.STONE to createTiledBrush(appCtx, R.drawable.img_pbr_stone_1796943106805, 0.58f),
          PbrMaterialKind.METAL to createTiledBrush(appCtx, R.drawable.img_pbr_metal_1796943113101, 0.54f),
        )
      return PbrMaterialSet(map).also { cachedSet = it }
    }
  }

  private fun createTiledBrush(context: Context, @DrawableRes resId: Int, uvScale: Float): Brush {
    return try {
      val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
      val raw = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return SolidColor(Color(0xFF273244))
      val targetSize = 384
      val tile =
        if (raw.width > targetSize || raw.height > targetSize) {
          Bitmap.createScaledBitmap(raw, targetSize, targetSize, true).also {
            if (it != raw) raw.recycle()
          }
        } else {
          raw
        }
      val shader = BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
      val matrix = Matrix().apply { setScale(uvScale, uvScale) }
      shader.setLocalMatrix(matrix)
      ShaderBrush(shader)
    } catch (_: Throwable) {
      SolidColor(Color(0xFF273244))
    }
  }
}

@Composable
fun rememberPbrMaterials(): PbrMaterialSet {
  val context = LocalContext.current
  return remember(context) { PbrMaterialCache.getOrCreate(context) }
}

/**
 * Draws a tileable PBR image texture surface tinted to preserve the active palette,
 * plus overhead directional key-light specular bloom and edge Ambient Occlusion.
 */
fun DrawScope.drawPbrTiledSurface(
  materials: PbrMaterialSet,
  kind: PbrMaterialKind,
  tintColor: Color,
  tintAlpha: Float = 0.44f,
  topLeft: Offset = Offset.Zero,
  rectSize: Size = size,
  cornerRadius: Float = 0f,
  keyLightStrength: Float = 0.20f,
  aoVignetteStrength: Float = 0.34f,
) {
  if (rectSize.width <= 1f || rectSize.height <= 1f) return
  val cr = CornerRadius(cornerRadius, cornerRadius)

  val drawBlock: DrawScope.() -> Unit = {
    drawRect(brush = materials.brushFor(kind), topLeft = topLeft, size = rectSize)
    if (tintAlpha > 0.001f) {
      drawRect(color = tintColor.copy(alpha = tintAlpha.coerceIn(0f, 1f)), topLeft = topLeft, size = rectSize)
    }
    if (keyLightStrength > 0.001f) {
      // Key light follows the shared scene light, so it glides across the surface as the device tilts.
      val keyCenter =
        Offset(
          topLeft.x + rectSize.width * (0.5f + SceneLight.dirX * 0.47f),
          topLeft.y + rectSize.height * (0.5f + SceneLight.dirY * 0.76f),
        )
      drawRect(
        brush =
          Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = keyLightStrength), Color.Transparent),
            center = keyCenter,
            radius = maxOf(rectSize.width, rectSize.height) * 0.72f,
          ),
        topLeft = topLeft,
        size = rectSize,
      )
    }
    if (aoVignetteStrength > 0.001f) {
      val c = Offset(topLeft.x + rectSize.width * 0.5f, topLeft.y + rectSize.height * 0.5f)
      drawRect(
        brush =
          Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = aoVignetteStrength)),
            center = c,
            radius = maxOf(rectSize.width, rectSize.height) * 0.78f,
          ),
        topLeft = topLeft,
        size = rectSize,
      )
    }
  }

  if (cornerRadius > 0.5f) {
    val clip = Path().apply { addRoundRect(RoundRect(topLeft.x, topLeft.y, topLeft.x + rectSize.width, topLeft.y + rectSize.height, cr)) }
    clipPath(clip) { drawBlock() }
  } else {
    drawBlock()
  }
}

/**
 * Renders a 3D PBR-lit sphere (golf ball, bowling ball, marble, puck, steel bearing) with
 * contact AO shadow, directional diffuse shading, Fresnel rim light, and clear-coat specular lobe.
 */
fun DrawScope.drawPbrSphere(
  center: Offset,
  radius: Float,
  baseColor: Color,
  metallic: Boolean = false,
  isDimpled: Boolean = false,
  isBowlingBall: Boolean = false,
  showShadow: Boolean = true,
  rimColor: Color = Color.White,
) {
  if (radius <= 0.5f) return

  if (showShadow) {
    // Contact ambient occlusion + offset directional cast shadow
    // Contact shadow stays put; the cast shadow leans away from the moving scene light.
    drawCircle(
      color = Color.Black.copy(alpha = 0.22f),
      radius = radius * 1.12f,
      center = center + SceneLight.shadowOffset(radius * 0.08f, radius * 0.14f),
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color.Black.copy(alpha = 0.42f), Color.Black.copy(alpha = 0.30f), Color.Transparent),
          center = center + SceneLight.shadowOffset(radius * 0.22f, radius * 0.30f),
          radius = radius * 1.18f,
        ),
      radius = radius * 1.18f,
      center = center + SceneLight.shadowOffset(radius * 0.22f, radius * 0.30f),
    )
  }

  val lx = SceneLight.dirX
  val ly = SceneLight.dirY
  val keyOffset = Offset(center.x + radius * lx * 0.94f, center.y + radius * ly)
  val hi = lerp(baseColor, Color.White, if (metallic) 0.78f else 0.55f)
  val mid = baseColor
  val coreDark = lerp(baseColor, Color.Black, if (metallic) 0.65f else 0.48f)
  val rimBounce = lerp(baseColor, rimColor, if (metallic) 0.36f else 0.20f)

  drawCircle(
    brush =
      Brush.radialGradient(
        colorStops =
          arrayOf(
            0.0f to hi,
            0.34f to mid,
            0.78f to coreDark,
            1.0f to rimBounce,
          ),
        center = keyOffset,
        radius = radius * 1.38f,
      ),
    radius = radius,
    center = center,
  )

  if (isDimpled) {
    // Subtle micro-dimple normal dots across golf ball dome
    val dColor = coreDark.copy(alpha = 0.22f)
    val step = radius * 0.34f
    val offsets =
      listOf(
        Offset(0f, 0f),
        Offset(-step, 0f),
        Offset(step, 0f),
        Offset(0f, -step),
        Offset(0f, step),
        Offset(-step * 0.68f, -step * 0.68f),
        Offset(step * 0.68f, -step * 0.68f),
        Offset(-step * 0.68f, step * 0.68f),
        Offset(step * 0.68f, step * 0.68f),
      )
    val dr = (radius * 0.11f).coerceAtLeast(1.2f)
    for (o in offsets) {
      drawCircle(dColor, dr, center + o)
    }
  }

  if (isBowlingBall) {
    // Recessed beveled finger grip holes
    val holeOffsets =
      listOf(
        Offset(-radius * 0.18f, -radius * 0.12f),
        Offset(radius * 0.18f, -radius * 0.12f),
        Offset(0f, radius * 0.23f),
      )
    for (ho in holeOffsets) {
      val hp = center + ho
      drawCircle(Color.Black.copy(alpha = 0.75f), radius * 0.135f, hp)
      drawCircle(Color.White.copy(alpha = 0.26f), radius * 0.145f, hp, style = Stroke(width = 1.2f))
    }
  }

  // Soft Fresnel rim arc along edge + crisp primary studio specular highlight
  drawCircle(
    color = rimColor.copy(alpha = if (metallic) 0.48f else 0.26f),
    radius = radius - 0.8f,
    center = center,
    style = Stroke(width = (radius * 0.11f).coerceIn(1.2f, 3.2f)),
  )
  // Bounce light on the side facing away from the key, for a rounder form.
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(rimBounce.copy(alpha = if (metallic) 0.38f else 0.22f), Color.Transparent),
        center = Offset(center.x - radius * lx * 1.6f, center.y - radius * ly * 1.6f),
        radius = radius * 0.7f,
      ),
    radius = radius,
    center = center,
  )
  // Soft clear-coat lobe + crisp specular pinpoint, both tracking the scene light.
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = if (metallic) 0.55f else 0.34f), Color.Transparent),
        center = Offset(center.x + radius * lx * 0.82f, center.y + radius * ly * 0.88f),
        radius = radius * 0.46f,
      ),
    radius = radius * 0.46f,
    center = Offset(center.x + radius * lx * 0.82f, center.y + radius * ly * 0.88f),
  )
  drawCircle(
    color = Color.White.copy(alpha = if (metallic) 0.92f else 0.78f),
    radius = radius * 0.16f,
    center = Offset(center.x + radius * lx, center.y + radius * ly * 1.06f),
  )
  drawCircle(
    color = Color.White.copy(alpha = if (metallic) 0.55f else 0.35f),
    radius = radius * 0.06f,
    center = Offset(center.x - radius * lx * 0.95f, center.y - radius * ly * 0.95f),
  )
}

/**
 * Draws a 3D beveled obstacle block, timber rail, stone parapet, or machined alloy bumper
 * using real tiled material texture + bevel highlight and cast shadow.
 */
fun DrawScope.drawPbrBeveledBlock(
  materials: PbrMaterialSet,
  kind: PbrMaterialKind,
  topLeft: Offset,
  rectSize: Size,
  tintColor: Color,
  tintAlpha: Float = 0.45f,
  cornerRadius: Float = 8f,
  bevelHighlight: Color = Color.White.copy(alpha = 0.42f),
  shadowAlpha: Float = 0.38f,
) {
  if (rectSize.width <= 1f || rectSize.height <= 1f) return
  val cr = CornerRadius(cornerRadius, cornerRadius)

  // Drop shadow
  drawRoundRect(
    color = Color.Black.copy(alpha = shadowAlpha),
    topLeft = topLeft + SceneLight.shadowOffset(3f, 4.5f) * ((rectSize.minDimension / 24f).coerceIn(1f, 2.2f)),
    size = rectSize,
    cornerRadius = cr,
  )

  drawPbrTiledSurface(
    materials = materials,
    kind = kind,
    tintColor = tintColor,
    tintAlpha = tintAlpha,
    topLeft = topLeft,
    rectSize = rectSize,
    cornerRadius = cornerRadius,
    keyLightStrength = 0.24f,
    aoVignetteStrength = 0.22f,
  )

  // Chamfered 3D top/left highlight bevel + bottom/right dark lip
  drawRoundRect(
    brush =
      Brush.linearGradient(
        colors = listOf(bevelHighlight, Color.Transparent, Color.Black.copy(alpha = 0.42f)),
        start = Offset(topLeft.x + rectSize.width * (0.5f + SceneLight.dirX * 1.47f), topLeft.y + rectSize.height * (0.5f + SceneLight.dirY * 1.47f)),
        end = Offset(topLeft.x + rectSize.width * (0.5f - SceneLight.dirX * 1.47f), topLeft.y + rectSize.height * (0.5f - SceneLight.dirY * 1.47f)),
      ),
    topLeft = topLeft,
    size = rectSize,
    cornerRadius = cr,
    style = Stroke(width = 2.6f),
  )
}

/**
 * Draws a 3D glossy ceramic bowling pin (standing or knocked flat).
 */
fun DrawScope.drawPbrBowlingPin(
  center: Offset,
  pinR: Float,
  standing: Boolean,
  tiltDeg: Float,
  fallenAlpha: Float,
) {
  if (fallenAlpha <= 0.01f) return
  rotate(degrees = tiltDeg, pivot = center) {
    if (standing) {
      drawCircle(Color.Black.copy(alpha = 0.36f), pinR * 1.10f, center + SceneLight.shadowOffset(pinR * 0.25f, pinR * 0.36f))
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8)),
            center = center + Offset(pinR * SceneLight.dirX * 0.82f, pinR * SceneLight.dirY * 0.88f),
            radius = pinR * 1.3f,
          ),
        radius = pinR,
        center = center,
      )
      drawCircle(Color(0xFFDC2626), pinR * 0.56f, center, style = Stroke(width = (pinR * 0.28f).coerceAtLeast(2.4f)))
      drawCircle(Color(0xFF1E293B), pinR * 0.22f, center)
      drawCircle(Color.White.copy(alpha = 0.85f), pinR * 0.22f, center + Offset(pinR * SceneLight.dirX * 0.88f, pinR * SceneLight.dirY * 0.94f))
    } else {
      val pw = pinR * 1.32f
      val ph = pinR * 3.15f
      val tl = Offset(center.x - pw * 0.5f, center.y - ph * 0.5f)
      drawRoundRect(
        color = Color.Black.copy(alpha = fallenAlpha * 0.35f),
        topLeft = tl + Offset(2.5f, 3.5f),
        size = Size(pw, ph),
        cornerRadius = CornerRadius(6f, 6f),
      )
      drawRoundRect(
        brush =
          Brush.horizontalGradient(
            colors =
              listOf(
                Color(0xFFCBD5E1).copy(alpha = fallenAlpha * 0.85f),
                Color.White.copy(alpha = fallenAlpha * 0.92f),
                Color(0xFF94A3B8).copy(alpha = fallenAlpha * 0.85f),
              ),
            startX = tl.x,
            endX = tl.x + pw,
          ),
        topLeft = tl,
        size = Size(pw, ph),
        cornerRadius = CornerRadius(6f, 6f),
      )
      drawRect(
        color = Color(0xFFDC2626).copy(alpha = fallenAlpha),
        topLeft = Offset(tl.x, center.y - pinR * 0.6f),
        size = Size(pw, pinR * 0.45f),
      )
    }
  }
}

/**
 * Draws a recessed sand bunker with wind-sculpted ripples and soft inner edge shadow.
 */
fun DrawScope.drawPbrSandTrap(
  topLeft: Offset,
  rectSize: Size,
  sandColor: Color,
  cornerRadius: Float = 18f,
) {
  val cr = CornerRadius(cornerRadius, cornerRadius)
  val darkSand = lerp(sandColor, Color(0xFF78350F), 0.34f)
  val lightSand = lerp(sandColor, Color(0xFFFFFBEB), 0.32f)

  val clip = Path().apply { addRoundRect(RoundRect(topLeft.x, topLeft.y, topLeft.x + rectSize.width, topLeft.y + rectSize.height, cr)) }
  clipPath(clip) {
    drawRect(
      brush =
        Brush.linearGradient(
          colors = listOf(darkSand, sandColor, lightSand, sandColor),
          start = topLeft,
          end = Offset(topLeft.x + rectSize.width, topLeft.y + rectSize.height),
        ),
      topLeft = topLeft,
      size = rectSize,
    )
    // Wind-blown sand dune ripple highlights
    val lines = 5
    for (i in 1..lines) {
      val frac = i / (lines + 1f)
      val y0 = topLeft.y + rectSize.height * frac
      drawLine(
        color = lightSand.copy(alpha = 0.34f),
        start = Offset(topLeft.x + rectSize.width * 0.10f, y0),
        end = Offset(topLeft.x + rectSize.width * 0.90f, y0 - rectSize.height * 0.08f),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round,
      )
    }
    // Recessed lip shadow
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.28f),
      topLeft = topLeft,
      size = rectSize,
      cornerRadius = cr,
      style = Stroke(width = 5f),
    )
  }
}

/**
 * Draws a water pool with depth gradient, Fresnel caustics, and wet shoreline shadow.
 */
fun DrawScope.drawPbrWaterHazard(
  topLeft: Offset,
  rectSize: Size,
  waterColor: Color,
  cornerRadius: Float = 14f,
) {
  val cr = CornerRadius(cornerRadius, cornerRadius)
  val deep = lerp(waterColor, Color(0xFF020617), 0.42f)
  val bright = lerp(waterColor, Color(0xFFE0F2FE), 0.38f)

  val clip = Path().apply { addRoundRect(RoundRect(topLeft.x, topLeft.y, topLeft.x + rectSize.width, topLeft.y + rectSize.height, cr)) }
  clipPath(clip) {
    drawRect(
      brush =
        Brush.radialGradient(
          colors = listOf(bright.copy(alpha = 0.85f), waterColor, deep),
          center = Offset(topLeft.x + rectSize.width * 0.40f, topLeft.y + rectSize.height * 0.36f),
          radius = maxOf(rectSize.width, rectSize.height) * 0.85f,
        ),
      topLeft = topLeft,
      size = rectSize,
    )
    // Specular wave glints drift with the viewing angle like real reflections.
    val glint = Offset(-DeviceTilt.x * rectSize.width * 0.12f, DeviceTilt.y * rectSize.height * 0.10f)
    drawLine(
      color = Color.White.copy(alpha = 0.46f),
      start = Offset(topLeft.x + rectSize.width * 0.16f, topLeft.y + rectSize.height * 0.34f) + glint,
      end = Offset(topLeft.x + rectSize.width * 0.68f, topLeft.y + rectSize.height * 0.34f) + glint,
      strokeWidth = 3f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = Color.White.copy(alpha = 0.30f),
      start = Offset(topLeft.x + rectSize.width * 0.30f, topLeft.y + rectSize.height * 0.68f) + glint * 0.6f,
      end = Offset(topLeft.x + rectSize.width * 0.82f, topLeft.y + rectSize.height * 0.68f) + glint * 0.6f,
      strokeWidth = 2.6f,
      cap = StrokeCap.Round,
    )
    drawRoundRect(
      color = Color.Black.copy(alpha = 0.34f),
      topLeft = topLeft,
      size = rectSize,
      cornerRadius = cr,
      style = Stroke(width = 4.5f),
    )
  }
}

/**
 * Renders a PBR linen/foil-embossed playing card with directional sheen and contact shadow.
 */
fun DrawScope.drawPbrPlayingCard(
  topLeft: Offset,
  rectSize: Size,
  cornerRadius: Float,
  isFaceUp: Boolean,
  faceTint: Color,
  backTint: Color,
  borderAccent: Color,
  borderWidth: Float = 3.5f,
  shadowOffset: Offset = SceneLight.shadowOffset(4f, 7f),
) {
  val cr = CornerRadius(cornerRadius, cornerRadius)
  drawRoundRect(
    color = Color.Black.copy(alpha = 0.45f),
    topLeft = topLeft + shadowOffset,
    size = rectSize,
    cornerRadius = cr,
  )

  val baseTop = if (isFaceUp) lerp(faceTint, Color.White, 0.45f) else lerp(backTint, Color.White, 0.14f)
  val baseBot = if (isFaceUp) lerp(faceTint, Color(0xFFD6CEBE), 0.35f) else lerp(backTint, Color.Black, 0.36f)
  drawRoundRect(
    brush =
      Brush.linearGradient(
        colors = listOf(baseTop, if (isFaceUp) faceTint else backTint, baseBot),
        start = topLeft,
        end = Offset(topLeft.x + rectSize.width, topLeft.y + rectSize.height),
      ),
    topLeft = topLeft,
    size = rectSize,
    cornerRadius = cr,
  )

  // Subtle satin diagonal light sweep across cardstock; it slides as the card is viewed off-axis.
  val sweep = Offset(-DeviceTilt.x * rectSize.width * 0.35f, DeviceTilt.y * rectSize.height * 0.35f)
  val clip = Path().apply { addRoundRect(RoundRect(topLeft.x, topLeft.y, topLeft.x + rectSize.width, topLeft.y + rectSize.height, cr)) }
  clipPath(clip) {
    drawRect(
      brush =
        Brush.linearGradient(
          colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent, Color.White.copy(alpha = 0.08f)),
          start = topLeft + sweep,
          end = Offset(topLeft.x + rectSize.width * 0.7f, topLeft.y + rectSize.height * 0.7f) + sweep,
        ),
      topLeft = topLeft,
      size = rectSize,
    )
  }

  // Metallic foil bevel rim
  drawRoundRect(
    brush =
      Brush.linearGradient(
        colors = listOf(lerp(borderAccent, Color.White, 0.35f), borderAccent, lerp(borderAccent, Color.Black, 0.3f)),
        start = topLeft,
        end = Offset(topLeft.x + rectSize.width, topLeft.y + rectSize.height),
      ),
    topLeft = topLeft,
    size = rectSize,
    cornerRadius = cr,
    style = Stroke(width = borderWidth),
  )
}
