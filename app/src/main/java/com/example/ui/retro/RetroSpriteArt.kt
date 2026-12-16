package com.example.ui.retro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.PlumberArtStyle
import com.example.ui.hub.HubPreferences
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/** Global selectable sprite art mode for all flat 2D arcade games. */
enum class SpriteArtStyle(
  val displayName: String,
  val shortLabel: String,
  val subtitle: String,
) {
  VECTOR_CLASSIC("Vector", "VEC", "Clean modern vector shapes"),
  PIXEL_8BIT("8-Bit", "8-BIT", "Chunky classic 8-bit animated pixel sprites"),
  PIXEL_16BIT("16-Bit", "16-BIT", "Richly shaded 16-bit animated pixel sprites");

  fun next(): SpriteArtStyle =
    when (this) {
      VECTOR_CLASSIC -> PIXEL_8BIT
      PIXEL_8BIT -> PIXEL_16BIT
      PIXEL_16BIT -> VECTOR_CLASSIC
    }
}

fun SpriteArtStyle.toPlumberArtStyle(): PlumberArtStyle =
  when (this) {
    SpriteArtStyle.VECTOR_CLASSIC -> PlumberArtStyle.VECTOR_CLASSIC
    SpriteArtStyle.PIXEL_8BIT -> PlumberArtStyle.PIXEL_8BIT
    SpriteArtStyle.PIXEL_16BIT -> PlumberArtStyle.PIXEL_16BIT
  }

fun PlumberArtStyle.toSpriteArtStyle(): SpriteArtStyle =
  when (this) {
    PlumberArtStyle.VECTOR_CLASSIC -> SpriteArtStyle.VECTOR_CLASSIC
    PlumberArtStyle.PIXEL_8BIT -> SpriteArtStyle.PIXEL_8BIT
    PlumberArtStyle.PIXEL_16BIT -> SpriteArtStyle.PIXEL_16BIT
  }

data class RunnerAnimSet(
  val walk1: ImageBitmap,
  val walk2: ImageBitmap,
  val walk3: ImageBitmap,
  val jump: ImageBitmap,
) {
  /** 4-step smooth walk cycle: strideA -> passing -> strideB -> passing. */
  fun walkFrame(phase: Float, isMoving: Boolean): ImageBitmap {
    if (!isMoving) return walk2
    val idx = (((phase * 1.9f).toInt() % 4) + 4) % 4
    return when (idx) {
      0 -> walk1
      1 -> walk2
      2 -> walk3
      else -> walk2
    }
  }
}

data class BirdAnimSet(
  val wingsUp: ImageBitmap,
  val wingsDown: ImageBitmap,
)

data class RetroSpriteAtlas(
  val runner8P1: RunnerAnimSet,
  val runner8P2: RunnerAnimSet,
  val runner16P1: RunnerAnimSet,
  val runner16P2: RunnerAnimSet,
  val mushroom8: ImageBitmap,
  val mushroom16: ImageBitmap,
  val bird8P1: BirdAnimSet,
  val bird8P2: BirdAnimSet,
  val bird16P1: BirdAnimSet,
  val bird16P2: BirdAnimSet,
  val frog8P1: ImageBitmap,
  val frog8P2: ImageBitmap,
  val frog16P1: ImageBitmap,
  val frog16P2: ImageBitmap,
  val mole8: ImageBitmap,
  val mole16: ImageBitmap,
  val ship8P1: ImageBitmap,
  val ship8P2: ImageBitmap,
  val ship16P1: ImageBitmap,
  val ship16P2: ImageBitmap,
  val alien8: ImageBitmap,
  val alien16: ImageBitmap,
  val tank8P1: ImageBitmap,
  val tank8P2: ImageBitmap,
  val tank16P1: ImageBitmap,
  val tank16P2: ImageBitmap,
  val moto8P1: ImageBitmap,
  val moto8P2: ImageBitmap,
  val moto16P1: ImageBitmap,
  val moto16P2: ImageBitmap,
) {
  fun runner(style: SpriteArtStyle, isP1: Boolean): RunnerAnimSet =
    when {
      style == SpriteArtStyle.PIXEL_8BIT && isP1 -> runner8P1
      style == SpriteArtStyle.PIXEL_8BIT -> runner8P2
      isP1 -> runner16P1
      else -> runner16P2
    }

  fun bird(style: SpriteArtStyle, isP1: Boolean): BirdAnimSet =
    when {
      style == SpriteArtStyle.PIXEL_8BIT && isP1 -> bird8P1
      style == SpriteArtStyle.PIXEL_8BIT -> bird8P2
      isP1 -> bird16P1
      else -> bird16P2
    }

  fun frog(style: SpriteArtStyle, isP1: Boolean): ImageBitmap =
    when {
      style == SpriteArtStyle.PIXEL_8BIT && isP1 -> frog8P1
      style == SpriteArtStyle.PIXEL_8BIT -> frog8P2
      isP1 -> frog16P1
      else -> frog16P2
    }

  fun mole(style: SpriteArtStyle): ImageBitmap =
    if (style == SpriteArtStyle.PIXEL_8BIT) mole8 else mole16

  fun mushroom(style: SpriteArtStyle): ImageBitmap =
    if (style == SpriteArtStyle.PIXEL_8BIT) mushroom8 else mushroom16

  fun ship(style: SpriteArtStyle, isP1: Boolean): ImageBitmap =
    when {
      style == SpriteArtStyle.PIXEL_8BIT && isP1 -> ship8P1
      style == SpriteArtStyle.PIXEL_8BIT -> ship8P2
      isP1 -> ship16P1
      else -> ship16P2
    }

  fun alien(style: SpriteArtStyle): ImageBitmap =
    if (style == SpriteArtStyle.PIXEL_8BIT) alien8 else alien16

  fun tank(style: SpriteArtStyle, isP1: Boolean): ImageBitmap =
    when {
      style == SpriteArtStyle.PIXEL_8BIT && isP1 -> tank8P1
      style == SpriteArtStyle.PIXEL_8BIT -> tank8P2
      isP1 -> tank16P1
      else -> tank16P2
    }

  fun moto(style: SpriteArtStyle, isP1: Boolean): ImageBitmap =
    when {
      style == SpriteArtStyle.PIXEL_8BIT && isP1 -> moto8P1
      style == SpriteArtStyle.PIXEL_8BIT -> moto8P2
      isP1 -> moto16P1
      else -> moto16P2
    }
}

@Composable
fun rememberRetroSpriteAtlas(): RetroSpriteAtlas {
  val r8w1p1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_walk1_p1)
  val r8w2p1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_walk2_p1)
  val r8w3p1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_walk3_p1)
  val r8jp1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_jump_p1)
  val r8w1p2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_walk1_p2)
  val r8w2p2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_walk2_p2)
  val r8w3p2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_walk3_p2)
  val r8jp2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_jump_p2)

  val r16w1p1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_walk1_p1)
  val r16w2p1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_walk2_p1)
  val r16w3p1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_walk3_p1)
  val r16jp1 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_jump_p1)
  val r16w1p2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_walk1_p2)
  val r16w2p2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_walk2_p2)
  val r16w3p2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_walk3_p2)
  val r16jp2 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_jump_p2)

  val m8 = ImageBitmap.imageResource(R.drawable.img_plumber_enemy_8bit)
  val m16 = ImageBitmap.imageResource(R.drawable.img_plumber_enemy_16bit)

  val b8up1 = ImageBitmap.imageResource(R.drawable.img_spr_bird_8bit_up_p1)
  val b8dp1 = ImageBitmap.imageResource(R.drawable.img_spr_bird_8bit_down_p1)
  val b8up2 = ImageBitmap.imageResource(R.drawable.img_spr_bird_8bit_up_p2)
  val b8dp2 = ImageBitmap.imageResource(R.drawable.img_spr_bird_8bit_down_p2)
  val b16up1 = ImageBitmap.imageResource(R.drawable.img_spr_bird_16bit_up_p1)
  val b16dp1 = ImageBitmap.imageResource(R.drawable.img_spr_bird_16bit_down_p1)
  val b16up2 = ImageBitmap.imageResource(R.drawable.img_spr_bird_16bit_up_p2)
  val b16dp2 = ImageBitmap.imageResource(R.drawable.img_spr_bird_16bit_down_p2)

  val fr8p1 = ImageBitmap.imageResource(R.drawable.img_spr_frog_8bit_p1)
  val fr8p2 = ImageBitmap.imageResource(R.drawable.img_spr_frog_8bit_p2)
  val fr16p1 = ImageBitmap.imageResource(R.drawable.img_spr_frog_16bit_p1)
  val fr16p2 = ImageBitmap.imageResource(R.drawable.img_spr_frog_16bit_p2)

  val mo8 = ImageBitmap.imageResource(R.drawable.img_spr_mole_8bit)
  val mo16 = ImageBitmap.imageResource(R.drawable.img_spr_mole_16bit)

  val sh8p1 = ImageBitmap.imageResource(R.drawable.img_spr_ship_8bit_p1)
  val sh8p2 = ImageBitmap.imageResource(R.drawable.img_spr_ship_8bit_p2)
  val sh16p1 = ImageBitmap.imageResource(R.drawable.img_spr_ship_16bit_p1)
  val sh16p2 = ImageBitmap.imageResource(R.drawable.img_spr_ship_16bit_p2)

  val al8 = ImageBitmap.imageResource(R.drawable.img_spr_alien_8bit)
  val al16 = ImageBitmap.imageResource(R.drawable.img_spr_alien_16bit)

  val tk8p1 = ImageBitmap.imageResource(R.drawable.img_spr_tank_8bit_p1)
  val tk8p2 = ImageBitmap.imageResource(R.drawable.img_spr_tank_8bit_p2)
  val tk16p1 = ImageBitmap.imageResource(R.drawable.img_spr_tank_16bit_p1)
  val tk16p2 = ImageBitmap.imageResource(R.drawable.img_spr_tank_16bit_p2)

  val mt8p1 = ImageBitmap.imageResource(R.drawable.img_spr_moto_8bit_p1)
  val mt8p2 = ImageBitmap.imageResource(R.drawable.img_spr_moto_8bit_p2)
  val mt16p1 = ImageBitmap.imageResource(R.drawable.img_spr_moto_16bit_p1)
  val mt16p2 = ImageBitmap.imageResource(R.drawable.img_spr_moto_16bit_p2)

  return remember {
    RetroSpriteAtlas(
      runner8P1 = RunnerAnimSet(r8w1p1, r8w2p1, r8w3p1, r8jp1),
      runner8P2 = RunnerAnimSet(r8w1p2, r8w2p2, r8w3p2, r8jp2),
      runner16P1 = RunnerAnimSet(r16w1p1, r16w2p1, r16w3p1, r16jp1),
      runner16P2 = RunnerAnimSet(r16w1p2, r16w2p2, r16w3p2, r16jp2),
      mushroom8 = m8,
      mushroom16 = m16,
      bird8P1 = BirdAnimSet(b8up1, b8dp1),
      bird8P2 = BirdAnimSet(b8up2, b8dp2),
      bird16P1 = BirdAnimSet(b16up1, b16dp1),
      bird16P2 = BirdAnimSet(b16up2, b16dp2),
      frog8P1 = fr8p1,
      frog8P2 = fr8p2,
      frog16P1 = fr16p1,
      frog16P2 = fr16p2,
      mole8 = mo8,
      mole16 = mo16,
      ship8P1 = sh8p1,
      ship8P2 = sh8p2,
      ship16P1 = sh16p1,
      ship16P2 = sh16p2,
      alien8 = al8,
      alien16 = al16,
      tank8P1 = tk8p1,
      tank8P2 = tk8p2,
      tank16P1 = tk16p1,
      tank16P2 = tk16p2,
      moto8P1 = mt8p1,
      moto8P2 = mt8p2,
      moto16P1 = mt16p1,
      moto16P2 = mt16p2,
    )
  }
}

/** Draw an animated walking/jumping character sprite with nearest-neighbor crisp pixels. */
fun DrawScope.drawAnimatedRunnerSprite(
  animSet: RunnerAnimSet,
  centerX: Float,
  feetY: Float,
  spriteSize: Float,
  walkPhase: Float,
  isMoving: Boolean,
  isAirborne: Boolean,
  facingLeft: Boolean = false,
  tiltDegrees: Float = 0f,
  alpha: Float = 1f,
  drawShadow: Boolean = true,
) {
  val frame = if (isAirborne) animSet.jump else animSet.walkFrame(walkPhase, isMoving)
  val bob = if (!isAirborne && isMoving) -abs(sin(walkPhase * 1.9f)) * spriteSize * 0.06f else 0f
  val sz = spriteSize.roundToInt().coerceAtLeast(1)
  val dstLeft = (centerX - spriteSize * 0.5f).roundToInt()
  val dstTop = (feetY - spriteSize).roundToInt()

  if (drawShadow && !isAirborne) {
    drawOval(
      color = Color.Black.copy(alpha = 0.28f * alpha),
      topLeft = Offset(centerX - spriteSize * 0.34f, feetY - spriteSize * 0.11f),
      size = Size(spriteSize * 0.68f, spriteSize * 0.15f),
    )
  }

  val pivot = Offset(centerX, feetY - spriteSize * 0.45f)
  withTransform({
    translate(0f, bob)
    if (facingLeft) scale(scaleX = -1f, scaleY = 1f, pivot = pivot)
    if (tiltDegrees != 0f) rotate(degrees = tiltDegrees, pivot = pivot)
  }) {
    drawImage(
      image = frame,
      dstOffset = IntOffset(dstLeft, dstTop),
      dstSize = IntSize(sz, sz),
      alpha = alpha,
      filterQuality = FilterQuality.None,
    )
  }
}

/** Draw an animated 2-frame flapping bird sprite with pitch tilt. */
fun DrawScope.drawAnimatedBirdSprite(
  animSet: BirdAnimSet,
  center: Offset,
  spriteSize: Float,
  flapPhase: Float,
  wingsDownOverride: Boolean? = null,
  pitchDegrees: Float = 0f,
  facingLeft: Boolean = false,
  alpha: Float = 1f,
) {
  val isDown = wingsDownOverride ?: (sin(flapPhase) > 0f)
  val bmp = if (isDown) animSet.wingsDown else animSet.wingsUp
  val sz = spriteSize.roundToInt().coerceAtLeast(1)
  val dstLeft = (center.x - spriteSize * 0.5f).roundToInt()
  val dstTop = (center.y - spriteSize * 0.5f).roundToInt()
  withTransform({
    if (facingLeft) scale(scaleX = -1f, scaleY = 1f, pivot = center)
    if (pitchDegrees != 0f) rotate(degrees = pitchDegrees, pivot = center)
  }) {
    drawImage(
      image = bmp,
      dstOffset = IntOffset(dstLeft, dstTop),
      dstSize = IntSize(sz, sz),
      alpha = alpha,
      filterQuality = FilterQuality.None,
    )
  }
}

/** Draw a crisp nearest-neighbor sprite centered at [center] with rotation, scale, optional flip & color filter. */
fun DrawScope.drawCrispSpriteCentered(
  bitmap: ImageBitmap,
  center: Offset,
  widthPx: Float,
  heightPx: Float = widthPx,
  rotationDegrees: Float = 0f,
  scaleX: Float = 1f,
  scaleY: Float = 1f,
  alpha: Float = 1f,
  colorFilter: ColorFilter? = null,
) {
  val w = widthPx.roundToInt().coerceAtLeast(1)
  val h = heightPx.roundToInt().coerceAtLeast(1)
  val dstLeft = (center.x - widthPx * 0.5f).roundToInt()
  val dstTop = (center.y - heightPx * 0.5f).roundToInt()
  withTransform({
    if (scaleX != 1f || scaleY != 1f) scale(scaleX = scaleX, scaleY = scaleY, pivot = center)
    if (rotationDegrees != 0f) rotate(degrees = rotationDegrees, pivot = center)
  }) {
    drawImage(
      image = bitmap,
      dstOffset = IntOffset(dstLeft, dstTop),
      dstSize = IntSize(w, h),
      alpha = alpha,
      colorFilter = colorFilter,
      filterQuality = FilterQuality.None,
    )
  }
}

/** Compact 1-tap frosted-glass glossy badge to cycle Vector / 8-Bit / 16-Bit live inside any game HUD or lobby. */
@Composable
fun RetroArtToggleChip(
  accent: Color = Color(0xFFFACC15),
  modifier: Modifier = Modifier,
  onChanged: ((SpriteArtStyle) -> Unit)? = null,
) {
  val style = HubPreferences.spriteArtStyle
  val shape = RoundedCornerShape(12.dp)
  val hiAccent = lerp(accent, Color.White, 0.42f)
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .shadow(6.dp, shape, spotColor = accent.copy(alpha = 0.42f))
        .clip(shape)
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF1E293B).copy(alpha = 0.88f), Color(0xFF090D1A).copy(alpha = 0.94f)),
          ),
        )
        .border(
          width = 1.2.dp,
          brush = Brush.verticalGradient(listOf(hiAccent.copy(alpha = 0.85f), accent.copy(alpha = 0.35f))),
          shape = shape,
        )
        .clickable {
          val next = style.next()
          HubPreferences.updateSpriteArtStyle(next)
          onChanged?.invoke(next)
        }
        .padding(horizontal = 10.dp, vertical = 6.dp)
        .testTag("retro_art_toggle_chip"),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = "ART: ${style.shortLabel}",
      style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
      color = hiAccent,
      maxLines = 1,
    )
  }
}

/** 3-pill frosted-glass selector bar (VECTOR / 8-BIT / 16-BIT) for the Game Hub header & game lobbies. */
@Composable
fun RetroArtSelectorBar(
  accent: Color = Color(0xFF38BDF8),
  modifier: Modifier = Modifier,
  onSelected: ((SpriteArtStyle) -> Unit)? = null,
) {
  val current = HubPreferences.spriteArtStyle
  val outerShape = RoundedCornerShape(14.dp)
  val hiAccent = lerp(accent, Color.White, 0.38f)
  val loAccent = lerp(accent, Color.Black, 0.22f)
  Row(
    modifier =
      modifier
        .shadow(8.dp, outerShape, spotColor = accent.copy(alpha = 0.35f))
        .clip(outerShape)
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF17223B).copy(alpha = 0.90f), Color(0xFF090E1C).copy(alpha = 0.96f)),
          ),
        )
        .border(
          width = 1.dp,
          brush = Brush.verticalGradient(listOf(hiAccent.copy(alpha = 0.55f), accent.copy(alpha = 0.20f))),
          shape = outerShape,
        )
        .padding(3.5.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SpriteArtStyle.entries.forEach { option ->
      val selected = current == option
      val pillShape = RoundedCornerShape(10.dp)
      Box(
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .background(
              if (selected) {
                Brush.verticalGradient(listOf(hiAccent, accent, loAccent))
              } else {
                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
              },
            )
            .then(
              if (selected) {
                Modifier.border(
                  1.dp,
                  Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.72f), Color.Transparent)),
                  pillShape,
                )
              } else {
                Modifier
              },
            )
            .clickable {
              HubPreferences.updateSpriteArtStyle(option)
              onSelected?.invoke(option)
            }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("hub_art_${option.name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = option.shortLabel,
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
          color = if (selected) Color(0xFF04070D) else Color(0xFFCBD5E1),
          maxLines = 1,
        )
      }
    }
  }
}
