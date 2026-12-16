package com.example.ui.wheelfortune

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.WheelPaletteId
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/** Formats dollar banks with clean App Store currency commas (e.g. $2,500). */
fun formatWheelCash(amount: Int): String =
  "$" + NumberFormat.getIntegerInstance(Locale.US).format(amount.coerceAtLeast(0))

/**
 * Full-bleed luxury primetime broadcast studio backdrop combining high-res 3D stage art,
 * palette-adaptive ambient lighting tint, and subtle sweeping volumetric spotlights.
 */
@Composable
fun WheelStudioBackdrop(
  palette: WheelPaletteId,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "studio_lights")
  val sweepPhase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 6.2831855f,
      animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
      label = "spotlight_sweep",
    )

  Box(modifier = modifier.fillMaxSize().background(palette.bgBottom)) {
    // High-craft generated primetime stage photograph/render
    Image(
      painter = painterResource(id = R.drawable.img_wheel_studio_backdrop_1797384674721),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().alpha(0.68f),
    )

    // Palette-adaptive studio color wash so all 4 themes transform the stage atmosphere
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to palette.bgTop.copy(alpha = 0.72f),
              0.38f to palette.studioTint.copy(alpha = 0.56f),
              0.78f to palette.bgBottom.copy(alpha = 0.84f),
              1.0f to palette.bgBottom.copy(alpha = 0.96f),
            ),
          ),
    )

    // Animated volumetric stage spotlight cones & floating studio dust motes
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val leftTargetX = w * (0.36f + 0.14f * sin(sweepPhase))
      val leftCone =
        Path().apply {
          moveTo(-w * 0.08f, 0f)
          lineTo(w * 0.14f, 0f)
          lineTo(leftTargetX + w * 0.24f, h * 0.62f)
          lineTo(leftTargetX - w * 0.16f, h * 0.62f)
          close()
        }
      drawPath(
        path = leftCone,
        brush =
          Brush.verticalGradient(
            listOf(palette.goldHighlight.copy(alpha = 0.14f), Color.Transparent),
            startY = 0f,
            endY = h * 0.62f,
          ),
      )

      val rightTargetX = w * (0.64f + 0.14f * cos(sweepPhase * 0.85f))
      val rightCone =
        Path().apply {
          moveTo(w * 0.86f, 0f)
          lineTo(w * 1.08f, 0f)
          lineTo(rightTargetX + w * 0.16f, h * 0.60f)
          lineTo(rightTargetX - w * 0.24f, h * 0.60f)
          close()
        }
      drawPath(
        path = rightCone,
        brush =
          Brush.verticalGradient(
            listOf(palette.p1Color.copy(alpha = 0.11f), Color.Transparent),
            startY = 0f,
            endY = h * 0.60f,
          ),
      )

      // Soft warm radial studio stage glow behind the center wheel zone
      drawCircle(
        brush =
          Brush.radialGradient(
            listOf(palette.accentGold.copy(alpha = 0.11f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.66f),
            radius = w * 0.62f,
          ),
        radius = w * 0.62f,
        center = Offset(w * 0.5f, h * 0.66f),
      )
    }
  }
}

/**
 * Modern Apple Arcade-style frosted glass panel with subtle top specular hairline and metallic tint.
 */
@Composable
fun WheelGlassCard(
  palette: WheelPaletteId,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 20.dp,
  accentBorder: Color = palette.goldHighlight.copy(alpha = 0.28f),
  borderWidth: Dp = 1.dp,
  elevation: Dp = 6.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier =
      modifier
        .shadow(elevation, shape, ambientColor = Color.Black.copy(alpha = 0.6f), spotColor = Color.Black.copy(alpha = 0.7f))
        .clip(shape)
        .background(
          Brush.verticalGradient(
            listOf(
              palette.stageSurface.copy(alpha = 0.88f),
              palette.bgBottom.copy(alpha = 0.90f),
            ),
          ),
        )
        .border(
          width = borderWidth,
          brush =
            Brush.verticalGradient(
              listOf(
                accentBorder,
                accentBorder.copy(alpha = 0.32f),
              ),
            ),
          shape = shape,
        ),
    content = content,
  )
}

/**
 * Glossy tactile 3D metallic gold CTA button with top glass sheen & bottom depth lip.
 */
@Composable
fun WheelGlossyButton(
  onClick: () -> Unit,
  enabled: Boolean = true,
  topColor: Color,
  midColor: Color,
  bottomColor: Color,
  lipColor: Color,
  borderColor: Color = Color.White.copy(alpha = 0.55f),
  cornerRadius: Dp = 16.dp,
  height: Dp = 54.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp),
  modifier: Modifier = Modifier,
  content: @Composable RowScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  val effectiveAlpha = if (enabled) 1f else 0.42f

  Box(
    modifier =
      modifier
        .height(height)
        .alpha(effectiveAlpha)
        .shadow(if (enabled) 10.dp else 0.dp, shape, spotColor = midColor.copy(alpha = 0.55f))
        .clip(shape)
        .background(lipColor)
        .clickable(enabled = enabled, onClick = onClick),
  ) {
    // Raised glossy top face leaving a 3.5dp 3D bottom lip
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(bottom = 3.5.dp)
          .clip(shape)
          .background(Brush.verticalGradient(listOf(topColor, midColor, bottomColor)))
          .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(borderColor, Color.Transparent)),
            shape = shape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      // Subtle curved glass highlight across upper half
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(height * 0.42f)
            .align(Alignment.TopCenter)
            .background(
              Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)),
            ),
      )
      Row(
        modifier = Modifier.padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
      )
    }
  }
}

/**
 * Compact metallic gold pill badge (e.g. Round badge, Category pill, Free Play badge).
 */
@Composable
fun WheelStudioBadge(
  palette: WheelPaletteId,
  borderColor: Color = palette.accentGold,
  backgroundColor: Color = palette.bgBottom.copy(alpha = 0.78f),
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = backgroundColor,
    border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.85f)),
    shadowElevation = 4.dp,
    modifier = modifier,
  ) {
    Box(contentAlignment = Alignment.Center, content = content)
  }
}
