package com.example.ui.parallax

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalArenaPalette
import kotlin.math.hypot

/**
 * A single virtual light that every PBR surface, sphere, card and block shares. It sits up and to
 * the left by default and swings with device tilt, so highlights glide across glossy objects and
 * cast shadows lean the opposite way, which is what sells the 3D depth.
 */
object SceneLight {
  private const val BASE = -0.34f

  /** Light direction (from object centre toward the light) in units of object radius. */
  val dirX: Float get() = (BASE - DeviceTilt.x * 0.30f).coerceIn(-0.72f, 0.72f)
  val dirY: Float get() = (BASE - DeviceTilt.y * 0.30f).coerceIn(-0.72f, 0.72f)

  /** Multipliers that equal 1 in the neutral pose; use them to scale existing shadow offsets. */
  val shadowScaleX: Float get() = dirX / BASE
  val shadowScaleY: Float get() = dirY / BASE

  /** Scales a hand-tuned neutral-pose shadow offset so it follows the moving light. */
  fun shadowOffset(neutralX: Float, neutralY: Float): Offset = Offset(neutralX * shadowScaleX, neutralY * shadowScaleY)
}

private const val MAX_STAGE_ROTATION_DEG = 4.2f

/**
 * Wraps a whole game screen in a layered 3D stage:
 *  1. a deep backdrop that drifts against the tilt (visible at the tilted edges),
 *  2. the game itself, rotated in perspective like a physical tabletop,
 *  3. an optional glass cover with reflections that slide faster than the playfield.
 *
 * The motion layers read [DeviceTilt] inside graphicsLayer/draw blocks only, so gameplay
 * composition is never re-run by sensor updates. Touch input keeps working because Compose maps
 * pointer positions through the layer transform.
 */
@Composable
fun ParallaxStage(
  modifier: Modifier = Modifier,
  rotateContent: Boolean = true,
  showGlass: Boolean = true,
  content: @Composable () -> Unit,
) {
  val palette = LocalArenaPalette.current
  val accentA = palette.p1Accent
  val accentB = palette.p2Accent
  val glass = showGlass && MotionPreferences.glassReflections

  Box(modifier.fillMaxSize().background(Color(0xFF030408))) {
    if (rotateContent) {
      Canvas(Modifier.fillMaxSize()) { drawStageBackdrop(accentA, accentB) }
    }
    Box(
      Modifier.fillMaxSize().then(
        if (rotateContent) {
          Modifier.graphicsLayer {
            val tx = DeviceTilt.x
            val ty = DeviceTilt.y
            rotationY = tx * MAX_STAGE_ROTATION_DEG
            rotationX = ty * MAX_STAGE_ROTATION_DEG
            translationX = tx * 5.dp.toPx()
            translationY = -ty * 5.dp.toPx()
            cameraDistance = 22f * density
          }
        } else {
          Modifier
        }
      )
    ) {
      content()
    }
    if (glass) {
      Canvas(Modifier.fillMaxSize()) { drawGlassCover() }
    }
  }
}

private fun DrawScope.drawStageBackdrop(accentA: Color, accentB: Color) {
  val tx = DeviceTilt.x
  val ty = DeviceTilt.y
  val w = size.width
  val h = size.height
  drawRect(Brush.verticalGradient(listOf(Color(0xFF06070C), Color(0xFF0B0E18), Color(0xFF040509))))
  drawRect(
    Brush.radialGradient(
      colors = listOf(accentA.copy(alpha = 0.30f), Color.Transparent),
      center = Offset(w * (0.18f - tx * 0.22f), h * (0.12f + ty * 0.18f)),
      radius = maxOf(w, h) * 0.55f,
    )
  )
  drawRect(
    Brush.radialGradient(
      colors = listOf(accentB.copy(alpha = 0.26f), Color.Transparent),
      center = Offset(w * (0.82f - tx * 0.22f), h * (0.88f + ty * 0.18f)),
      radius = maxOf(w, h) * 0.55f,
    )
  )
}

/** Tabletop glass: a soft diagonal reflection band, a specular hotspot and a lens vignette. */
private fun DrawScope.drawGlassCover() {
  val tx = DeviceTilt.x
  val ty = DeviceTilt.y
  val w = size.width
  val h = size.height
  // The reflection plane is "closer" than the playfield, so it slides further for the same tilt.
  val shift = Offset(-tx * w * 0.42f, ty * h * 0.30f)
  drawRect(
    Brush.linearGradient(
      0.00f to Color.Transparent,
      0.38f to Color.Transparent,
      0.45f to Color.White.copy(alpha = 0.035f),
      0.50f to Color.White.copy(alpha = 0.075f),
      0.535f to Color.White.copy(alpha = 0.03f),
      0.58f to Color.Transparent,
      0.66f to Color.White.copy(alpha = 0.025f),
      0.69f to Color.Transparent,
      1.00f to Color.Transparent,
      start = Offset(-w * 0.2f, 0f) + shift,
      end = Offset(w * 1.2f, h * 0.75f) + shift,
    )
  )
  drawRect(
    Brush.radialGradient(
      colors = listOf(Color.White.copy(alpha = 0.06f), Color.Transparent),
      center = Offset(w * (0.30f + tx * 0.45f), h * (0.18f - ty * 0.35f)),
      radius = maxOf(w, h) * 0.38f,
    )
  )
  drawRect(
    Brush.radialGradient(
      colors = listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.26f)),
      center = Offset(w * (0.5f + tx * 0.06f), h * (0.5f - ty * 0.06f)),
      radius = hypot(w, h) * 0.6f,
    )
  )
}

/**
 * Holographic card tilt for menu tiles: each card leans with the device and gets a moving sheen,
 * so the game list feels like a shelf of physical cartridges.
 */
fun Modifier.tiltCard(shape: Shape, maxDegrees: Float = 5f, sheen: Boolean = true): Modifier =
  this
    .graphicsLayer {
      rotationY = DeviceTilt.x * maxDegrees
      rotationX = DeviceTilt.y * maxDegrees
      cameraDistance = 16f * density
      this.shape = shape
      clip = true
    }
    .drawWithContent {
      drawContent()
      if (sheen) {
        val tx = DeviceTilt.x
        val ty = DeviceTilt.y
        val w = size.width
        val h = size.height
        val shift = Offset(-tx * w * 0.6f, ty * h * 0.6f)
        drawRect(
          Brush.linearGradient(
            0.0f to Color.Transparent,
            0.42f to Color.Transparent,
            0.5f to Color.White.copy(alpha = 0.10f),
            0.58f to Color.Transparent,
            1.0f to Color.Transparent,
            start = Offset(0f, 0f) + shift,
            end = Offset(w, h) + shift,
          )
        )
      }
    }
