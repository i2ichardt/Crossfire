package com.example.ui.theme

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ArcadeGame
import com.example.ui.hub.HubCatalog
import com.example.ui.hub.HubCategory
import kotlin.math.cos
import kotlin.math.sin

/** Selects the bespoke 3D App Store studio environment matching a game category. */
@DrawableRes
fun studioBackdropDrawableFor(category: HubCategory?): Int =
  when (category) {
    HubCategory.ACTION, HubCategory.RACING -> R.drawable.img_studio_arcade_neon_1797419594813
    HubCategory.SPORTS, HubCategory.COOP -> R.drawable.img_studio_arena_sports_1797419596771
    HubCategory.BOARD_CARD, HubCategory.PUZZLE -> R.drawable.img_studio_lounge_velvet_1797419595742
    HubCategory.PARTY -> R.drawable.img_wheel_studio_backdrop_1797384674721
    null -> R.drawable.img_studio_arcade_neon_1797419594813
  }

/** Selects the bespoke 3D App Store studio environment for any of the 63 playable games. */
@DrawableRes
fun studioBackdropDrawableFor(game: ArcadeGame): Int =
  when (game) {
    ArcadeGame.WHEEL_OF_FORTUNE -> R.drawable.img_wheel_studio_backdrop_1797384674721
    ArcadeGame.BALLOON_ARCHERY, ArcadeGame.ARCADE_HOOPS, ArcadeGame.WHACK_A_MOLE ->
      R.drawable.img_studio_arena_sports_1797419596771
    ArcadeGame.HANGMAN -> R.drawable.img_wheel_studio_backdrop_1797384674721
    ArcadeGame.COIN_PUSHER, ArcadeGame.ASTEROIDS, ArcadeGame.CROSSFIRE, ArcadeGame.PONG ->
      R.drawable.img_studio_arcade_neon_1797419594813
    else -> studioBackdropDrawableFor(HubCatalog.entries[game]?.category)
  }

/**
 * Full-bleed App Store 3D studio backdrop with adaptive palette wash and sweeping volumetric lights.
 */
@Composable
fun AppStoreStudioBackdrop(
  @DrawableRes drawableRes: Int,
  topTint: Color,
  bottomTint: Color,
  accentGlow: Color,
  secondaryGlow: Color = accentGlow,
  imageAlpha: Float = 0.62f,
  animateLights: Boolean = true,
  modifier: Modifier = Modifier,
) {
  val sweepPhase =
    if (animateLights) {
      val infinite = rememberInfiniteTransition(label = "appstore_studio_lights")
      val p by
        infinite.animateFloat(
          initialValue = 0f,
          targetValue = 6.2831855f,
          animationSpec = infiniteRepeatable(tween(10500, easing = LinearEasing), RepeatMode.Restart),
          label = "appstore_sweep",
        )
      p
    } else {
      0.8f
    }

  Box(modifier = modifier.fillMaxSize().background(bottomTint)) {
    Image(
      painter = painterResource(id = drawableRes),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().alpha(imageAlpha),
    )

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to topTint.copy(alpha = 0.68f),
              0.40f to topTint.copy(alpha = 0.46f),
              0.80f to bottomTint.copy(alpha = 0.84f),
              1.0f to bottomTint.copy(alpha = 0.96f),
            ),
          ),
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      val leftTargetX = w * (0.34f + 0.14f * sin(sweepPhase))
      val leftBeam =
        Path().apply {
          moveTo(-w * 0.06f, 0f)
          lineTo(w * 0.15f, 0f)
          lineTo(leftTargetX + w * 0.24f, h * 0.58f)
          lineTo(leftTargetX - w * 0.14f, h * 0.58f)
          close()
        }
      drawPath(
        path = leftBeam,
        brush = Brush.verticalGradient(listOf(accentGlow.copy(alpha = 0.13f), Color.Transparent), 0f, h * 0.58f),
      )

      val rightTargetX = w * (0.66f + 0.14f * cos(sweepPhase * 0.85f))
      val rightBeam =
        Path().apply {
          moveTo(w * 0.85f, 0f)
          lineTo(w * 1.06f, 0f)
          lineTo(rightTargetX + w * 0.14f, h * 0.56f)
          lineTo(rightTargetX - w * 0.24f, h * 0.56f)
          close()
        }
      drawPath(
        path = rightBeam,
        brush = Brush.verticalGradient(listOf(secondaryGlow.copy(alpha = 0.10f), Color.Transparent), 0f, h * 0.56f),
      )

      drawCircle(
        brush =
          Brush.radialGradient(
            listOf(accentGlow.copy(alpha = 0.10f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.30f),
            radius = w * 0.65f,
          ),
        radius = w * 0.65f,
        center = Offset(w * 0.5f, h * 0.30f),
      )
    }
  }
}

/**
 * Modern Apple Arcade frosted glass card with luminous top hairline border and deep elevation.
 */
@Composable
fun AppStoreGlassCard(
  surfaceTop: Color,
  surfaceBottom: Color,
  accentBorder: Color,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 20.dp,
  borderWidth: Dp = 1.1.dp,
  elevation: Dp = 8.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier =
      modifier
        .shadow(elevation, shape, ambientColor = Color.Black.copy(alpha = 0.55f), spotColor = accentBorder.copy(alpha = 0.35f))
        .clip(shape)
        .background(
          Brush.verticalGradient(
            listOf(surfaceTop.copy(alpha = 0.86f), surfaceBottom.copy(alpha = 0.92f)),
          ),
        )
        .border(
          width = borderWidth,
          brush =
            Brush.verticalGradient(
              listOf(
                lerp(accentBorder, Color.White, 0.35f).copy(alpha = 0.68f),
                accentBorder.copy(alpha = 0.22f),
              ),
            ),
          shape = shape,
        ),
    content = content,
  )
}

/**
 * Tactile 3D glossy App Store button with specular dome highlight, metallic gradient, and bottom bevel lip.
 */
@Composable
fun AppStoreGlossyButton(
  onClick: () -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  cornerRadius: Dp = 16.dp,
  height: Dp = 54.dp,
  contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
  content: @Composable RowScope.() -> Unit,
) {
  val topColor = lerp(accentColor, Color.White, 0.36f)
  val bottomColor = lerp(accentColor, Color.Black, 0.24f)
  val lipColor = lerp(accentColor, Color.Black, 0.54f)
  val shape = RoundedCornerShape(cornerRadius)

  Box(
    modifier =
      modifier
        .height(height)
        .alpha(if (enabled) 1f else 0.42f)
        .shadow(if (enabled) 12.dp else 0.dp, shape, spotColor = accentColor.copy(alpha = 0.65f))
        .clip(shape)
        .background(lipColor)
        .clickable(enabled = enabled, onClick = onClick),
  ) {
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(bottom = 3.5.dp)
          .clip(shape)
          .background(Brush.verticalGradient(listOf(topColor, accentColor, bottomColor)))
          .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.68f), Color.Transparent)),
            shape = shape,
          ),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(height * 0.44f)
            .align(Alignment.TopCenter)
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent))),
      )
      Row(
        modifier = Modifier.padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content,
      )
    }
  }
}

/**
 * Circular frosted-glass icon button with specular rim and guaranteed 48.dp touch target.
 */
@Composable
fun AppStoreGlassIconButton(
  onClick: () -> Unit,
  surfaceColor: Color,
  borderColor: Color,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = CircleShape,
    color = surfaceColor.copy(alpha = 0.82f),
    border = BorderStroke(1.dp, borderColor.copy(alpha = 0.45f)),
    shadowElevation = 5.dp,
  ) {
    IconButton(
      onClick = onClick,
      modifier = modifier.minimumInteractiveComponentSize(),
      content = content,
    )
  }
}

/**
 * Featured App Store Lobby Hero Card with 3D studio backdrop art, dramatic lower vignette,
 * glossy metallic edition pill, and optional mini badge emblem.
 */
@Composable
fun AppStoreHeroCard(
  @DrawableRes backdropRes: Int,
  editionLabel: String,
  title: String,
  subtitle: String,
  accentColor: Color,
  bottomScrimColor: Color,
  modifier: Modifier = Modifier,
  height: Dp = 178.dp,
  trailingBadge: (@Composable () -> Unit)? = null,
) {
  val shape = RoundedCornerShape(24.dp)
  val hiAccent = lerp(accentColor, Color.White, 0.45f)
  val loAccent = lerp(accentColor, Color.Black, 0.35f)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .height(height)
        .shadow(16.dp, shape, spotColor = accentColor.copy(alpha = 0.45f))
        .clip(shape)
        .border(
          width = 1.6.dp,
          brush = Brush.linearGradient(listOf(hiAccent, accentColor, loAccent, hiAccent)),
          shape = shape,
        ),
  ) {
    Image(
      painter = painterResource(id = backdropRes),
      contentDescription = title,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color.Black.copy(alpha = 0.16f),
              0.42f to accentColor.copy(alpha = 0.10f),
              0.72f to bottomScrimColor.copy(alpha = 0.80f),
              1.0f to bottomScrimColor.copy(alpha = 0.96f),
            ),
          ),
    )

    // Top-left glossy edition pill
    Surface(
      shape = RoundedCornerShape(50),
      color = Color.Black.copy(alpha = 0.62f),
      border = BorderStroke(1.dp, hiAccent.copy(alpha = 0.65f)),
      modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = accentColor, modifier = Modifier.size(12.dp))
        Text(
          editionLabel,
          style = MonoTabularStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
          color = hiAccent,
        )
      }
    }

    if (trailingBadge != null) {
      Box(modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
        trailingBadge()
      }
    }

    Column(
      modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        title,
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.4.sp),
        color = hiAccent,
      )
      Text(
        subtitle,
        style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
        color = Color.White.copy(alpha = 0.82f),
      )
    }
  }
}

/**
 * Ultra-subtle, non-interactive studio lighting & luxury bezel vignette overlay that wraps
 * all active games uniformly without intercepting any touch events or obstructing gameplay.
 */
@Composable
fun AppStoreStageLightingOverlay(
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    // Subtle overhead studio broadcast bloom
    drawRect(
      brush =
        Brush.verticalGradient(
          0.0f to accentColor.copy(alpha = 0.08f),
          0.10f to Color.Transparent,
          0.90f to Color.Transparent,
          1.0f to Color.Black.copy(alpha = 0.14f),
        ),
      size = size,
    )
    // Crisp specular edge glints in top corners
    drawCircle(
      brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.07f), Color.Transparent), Offset(0f, 0f), w * 0.35f),
      radius = w * 0.35f,
      center = Offset(0f, 0f),
    )
    drawCircle(
      brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.07f), Color.Transparent), Offset(w, 0f), w * 0.35f),
      radius = w * 0.35f,
      center = Offset(w, 0f),
    )
  }
}
