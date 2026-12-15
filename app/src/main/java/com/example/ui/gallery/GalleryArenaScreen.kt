package com.example.ui.gallery

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gallery.GalleryEngine
import com.example.gallery.GalleryRangeSnapshot
import com.example.gallery.GallerySnapshot
import com.example.gallery.GalleryTargetKind
import com.example.gallery.GalleryTargetSnapshot
import com.example.model.GalleryControlMode
import com.example.model.GalleryPaletteId
import com.example.model.GallerySettings
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.GameMode
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedBirdSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private data class GalleryGunVisual(
  val normX: Float,
  val atTop: Boolean,
  val color: Color,
)

@Composable
fun GalleryArenaScreen(
  settings: GallerySettings,
  snapshot: GallerySnapshot,
  p1Reticle: Pair<Float, Float>,
  p2Reticle: Pair<Float, Float>,
  onMoveReticle: (isP1: Boolean, normX: Float, normY: Float) -> Unit,
  onFireAtReticle: (isP1: Boolean) -> Unit,
  onFireShot: (isP1: Boolean, normX: Float, normY: Float) -> Unit,
  onFireFixedGun: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val isShared = snapshot.rivalRange == null
  val isFixedGun = snapshot.controlMode == GalleryControlMode.FIXED_CANNON

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.backdropTop, pal.backdropBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      val rivalRange = snapshot.rivalRange
      if (rivalRange != null) {
        // SPLIT-SCREEN SYNCHRONIZED RANGES
        Column(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          GalleryPlayerHud(
            label = oppLabel,
            score = snapshot.p2Score,
            streak = snapshot.p2Streak,
            shotsLeft = snapshot.p2ShotsLeft,
            winRule = snapshot.winRule,
            accent = pal.p2Color,
            gold = pal.goldColor,
          )
          GalleryStageCanvas(
            range = rivalRange,
            variant = snapshot.variant,
            controlMode = snapshot.controlMode,
            palette = pal,
            accent = pal.p2Color,
            interactive = isTwoPlayer && !isFixedGun,
            p1Reticle = null,
            p2Reticle = null,
            primaryGun = GalleryGunVisual(GalleryEngine.SPLIT_GUN_X, atTop = false, color = pal.p2Color),
            secondaryGun = null,
            testTag = "gallery_p2_stage",
            onTapFire = { nx, ny -> onFireShot(false, nx, ny) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
          if (isFixedGun && isTwoPlayer) {
            GalleryFixedFireButton(
              label = "SHOOT",
              shotsLeft = snapshot.p2ShotsLeft,
              winRule = snapshot.winRule,
              accent = pal.p2Color,
              testTag = "gallery_p2_shoot_btn",
              onClick = { onFireFixedGun(false) },
            )
          }
        }

        GalleryCenterHud(
          snapshot = snapshot,
          palette = pal,
          onPauseClick = onPauseClick,
        )

        Column(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          GalleryPlayerHud(
            label = "P1",
            score = snapshot.p1Score,
            streak = snapshot.p1Streak,
            shotsLeft = snapshot.p1ShotsLeft,
            winRule = snapshot.winRule,
            accent = pal.p1Color,
            gold = pal.goldColor,
          )
          GalleryStageCanvas(
            range = snapshot.primaryRange,
            variant = snapshot.variant,
            controlMode = snapshot.controlMode,
            palette = pal,
            accent = pal.p1Color,
            interactive = !isFixedGun,
            p1Reticle = null,
            p2Reticle = null,
            primaryGun = GalleryGunVisual(GalleryEngine.SPLIT_GUN_X, atTop = false, color = pal.p1Color),
            secondaryGun = null,
            testTag = "gallery_p1_stage",
            onTapFire = { nx, ny -> onFireShot(true, nx, ny) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
          if (isFixedGun) {
            GalleryFixedFireButton(
              label = "SHOOT",
              shotsLeft = snapshot.p1ShotsLeft,
              winRule = snapshot.winRule,
              accent = pal.p1Color,
              testTag = "gallery_p1_shoot_btn",
              onClick = { onFireFixedGun(true) },
            )
          }
        }
      } else {
        // SHARED SHOWDOWN GALLERY (one big central stage)
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          GalleryPlayerHud(
            label = oppLabel,
            score = snapshot.p2Score,
            streak = snapshot.p2Streak,
            shotsLeft = snapshot.p2ShotsLeft,
            winRule = snapshot.winRule,
            accent = pal.p2Color,
            gold = pal.goldColor,
          )
          if (isTwoPlayer) {
            if (isFixedGun) {
              GalleryFixedFireButton(
                label = "SHOOT",
                shotsLeft = snapshot.p2ShotsLeft,
                winRule = snapshot.winRule,
                accent = pal.p2Color,
                testTag = "gallery_p2_shoot_btn",
                onClick = { onFireFixedGun(false) },
              )
            } else {
              GalleryAimDeck(
                label = "P2 AIM PAD",
                reticle = p2Reticle,
                accent = pal.p2Color,
                gold = pal.goldColor,
                fireTag = "gallery_p2_fire_btn",
                onMoveReticle = { nx, ny -> onMoveReticle(false, nx, ny) },
                onFire = { onFireAtReticle(false) },
              )
            }
          }
        }

        GalleryCenterHud(
          snapshot = snapshot,
          palette = pal,
          onPauseClick = onPauseClick,
        )

        GalleryStageCanvas(
          range = snapshot.primaryRange,
          variant = snapshot.variant,
          controlMode = snapshot.controlMode,
          palette = pal,
          accent = pal.goldColor,
          interactive = !isTwoPlayer && !isFixedGun, // Direct tap in 1P Tap&Aim; 2P uses Aim Pads; Fixed Gun uses Shoot button!
          p1Reticle = if (isTwoPlayer && !isFixedGun) p1Reticle else null,
          p2Reticle = if (isTwoPlayer && !isFixedGun) p2Reticle else null,
          primaryGun = GalleryGunVisual(GalleryEngine.SHARED_P1_GUN_X, atTop = false, color = pal.p1Color),
          secondaryGun = GalleryGunVisual(GalleryEngine.SHARED_P2_GUN_X, atTop = true, color = pal.p2Color),
          testTag = "gallery_shared_stage",
          onTapFire = { nx, ny -> onFireShot(true, nx, ny) },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )

        if (isFixedGun) {
          GalleryFixedFireButton(
            label = "SHOOT",
            shotsLeft = snapshot.p1ShotsLeft,
            winRule = snapshot.winRule,
            accent = pal.p1Color,
            testTag = "gallery_p1_shoot_btn",
            onClick = { onFireFixedGun(true) },
          )
        } else if (isTwoPlayer) {
          GalleryAimDeck(
            label = "P1 AIM PAD",
            reticle = p1Reticle,
            accent = pal.p1Color,
            gold = pal.goldColor,
            fireTag = "gallery_p1_fire_btn",
            onMoveReticle = { nx, ny -> onMoveReticle(true, nx, ny) },
            onFire = { onFireAtReticle(true) },
          )
        }

        GalleryPlayerHud(
          label = "P1",
          score = snapshot.p1Score,
          streak = snapshot.p1Streak,
          shotsLeft = snapshot.p1ShotsLeft,
          winRule = snapshot.winRule,
          accent = pal.p1Color,
          gold = pal.goldColor,
        )
      }
    }
  }
}

@Composable
private fun GalleryFixedFireButton(
  label: String,
  shotsLeft: Int,
  winRule: GalleryWinRule,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  val outOfAmmo = winRule == GalleryWinRule.SHOT_LIMIT && shotsLeft <= 0
  Button(
    onClick = onClick,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = if (outOfAmmo) Color(0xFF475569) else accent,
        contentColor = Color.Black,
      ),
    shape = RoundedCornerShape(14.dp),
    modifier =
      Modifier
        .fillMaxWidth()
        .height(54.dp)
        .minimumInteractiveComponentSize()
        .testTag(testTag),
  ) {
    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(22.dp))
    Spacer(Modifier.width(8.dp))
    Text(
      text =
        if (winRule == GalleryWinRule.SHOT_LIMIT) {
          if (outOfAmmo) "EMPTY" else "$label ($shotsLeft LEFT)"
        } else {
          "$label STRAIGHT"
        },
      fontWeight = FontWeight.Black,
      fontSize = 16.sp,
    )
  }
}

@Composable
private fun GalleryPlayerHud(
  label: String,
  score: Int,
  streak: Int,
  shotsLeft: Int,
  winRule: GalleryWinRule,
  accent: Color,
  gold: Color,
) {
  val multText =
    when {
      streak >= 5 -> " · 2.0x!"
      streak >= 3 -> " · 1.5x"
      else -> ""
    }
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.45f))
        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      "$label · $score PTS",
      style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
      color = accent,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
      if (streak >= 2) {
        Text(
          "STREAK $streak$multText",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = gold,
        )
      }
      if (winRule == GalleryWinRule.SHOT_LIMIT) {
        Text(
          "AMMO $shotsLeft",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = if (shotsLeft <= 4) Color(0xFFF87171) else Color.White,
        )
      }
    }
  }
}

@Composable
private fun GalleryCenterHud(
  snapshot: GallerySnapshot,
  palette: GalleryPaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.58f))
        .border(1.dp, palette.goldColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val badge =
      if (snapshot.winRule == GalleryWinRule.TIMED) {
        String.format(Locale.US, "%.1fs LEFT", snapshot.timeLeftSec)
      } else {
        "P1 ${snapshot.p1ShotsLeft} · P2 ${snapshot.p2ShotsLeft} SHOTS"
      }
    Text(badge, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = palette.goldColor)
    Text(
      snapshot.statusBanner,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = Color(0xFFE2E8F0),
      maxLines = 1,
      modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
    )
    RetroArtToggleChip(accent = palette.goldColor)
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("gallery_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Gallery", tint = Color.White)
    }
  }
}

@Composable
private fun GalleryAimDeck(
  label: String,
  reticle: Pair<Float, Float>,
  accent: Color,
  gold: Color,
  fireTag: String,
  onMoveReticle: (Float, Float) -> Unit,
  onFire: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().height(72.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxHeight()
          .clip(RoundedCornerShape(12.dp))
          .background(Color.Black.copy(alpha = 0.52f))
          .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
          .pointerInput(Unit) {
            detectTapGestures { off ->
              onMoveReticle(off.x / size.width.toFloat(), off.y / size.height.toFloat())
            }
          }
          .pointerInput(Unit) {
            detectDragGestures { change, _ ->
              change.consume()
              onMoveReticle(change.position.x / size.width.toFloat(), change.position.y / size.height.toFloat())
            }
          },
    ) {
      Canvas(Modifier.fillMaxSize()) {
        // 3 mini shelf reference lines
        floatArrayOf(0.24f, 0.50f, 0.76f).forEach { sy ->
          drawLine(
            Color.White.copy(alpha = 0.16f),
            Offset(size.width * 0.05f, size.height * sy),
            Offset(size.width * 0.95f, size.height * sy),
            2f,
          )
        }
        val cx = reticle.first * size.width
        val cy = reticle.second * size.height
        drawCircle(accent.copy(alpha = 0.28f), 16f, Offset(cx, cy))
        drawCircle(accent, 11f, Offset(cx, cy), style = Stroke(2.5f))
        drawLine(accent, Offset(cx - 16f, cy), Offset(cx + 16f, cy), 2f)
        drawLine(accent, Offset(cx, cy - 16f), Offset(cx, cy + 16f), 2f)
      }
      Text(
        label,
        style = MonoTabularStyle.copy(fontSize = 9.sp),
        color = Color.White.copy(alpha = 0.55f),
        modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 3.dp),
      )
    }

    Button(
      onClick = onFire,
      colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxHeight().width(104.dp).minimumInteractiveComponentSize().testTag(fireTag),
    ) {
      Icon(Icons.Filled.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(4.dp))
      Text("FIRE", fontWeight = FontWeight.Black, fontSize = 14.sp)
    }
  }
}

@Composable
private fun GalleryStageCanvas(
  range: GalleryRangeSnapshot,
  variant: GalleryVariant,
  controlMode: GalleryControlMode,
  palette: GalleryPaletteId,
  accent: Color,
  interactive: Boolean,
  p1Reticle: Pair<Float, Float>?,
  p2Reticle: Pair<Float, Float>?,
  primaryGun: GalleryGunVisual,
  secondaryGun: GalleryGunVisual?,
  testTag: String,
  onTapFire: (normX: Float, normY: Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val textMeasurer = rememberTextMeasurer()
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  val isWestern = variant == GalleryVariant.WESTERN_SALOON
  val isFixedGun = controlMode == GalleryControlMode.FIXED_CANNON

  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(Brush.verticalGradient(listOf(palette.backdropTop, palette.backdropBot)))
        .border(2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .then(
          if (interactive) {
            Modifier.pointerInput(Unit) {
              detectTapGestures { offset ->
                onTapFire(offset.x / size.width.toFloat(), offset.y / size.height.toFloat())
              }
            }
          } else {
            Modifier
          },
        )
        .testTag(testTag),
  ) {
    Canvas(Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Canopy stripes or Saloon rafters at top
      val stripeCount = 10
      val sw = w / stripeCount
      for (i in 0 until stripeCount) {
        val col =
          if (isWestern) {
            if (i % 2 == 0) Color(0xFF451A03) else palette.curtainColor.copy(alpha = 0.75f)
          } else {
            if (i % 2 == 0) palette.curtainColor else Color(0xFFF8FAFC).copy(alpha = 0.85f)
          }
        drawRect(col, Offset(i * sw, 0f), Size(sw + 0.5f, h * 0.08f))
        drawCircle(col, sw * 0.5f, Offset((i + 0.5f) * sw, h * 0.08f))
      }

      // Straight-line sight guide in Fixed Gun mode
      if (isFixedGun) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
        drawLine(
          color = primaryGun.color.copy(alpha = 0.34f),
          start = Offset(primaryGun.normX * w, h * 0.06f),
          end = Offset(primaryGun.normX * w, h * 0.94f),
          strokeWidth = 2.5f,
          pathEffect = dash,
        )
        secondaryGun?.let { sg ->
          drawLine(
            color = sg.color.copy(alpha = 0.34f),
            start = Offset(sg.normX * w, h * 0.06f),
            end = Offset(sg.normX * w, h * 0.94f),
            strokeWidth = 2.5f,
            pathEffect = dash,
          )
        }
      }

      // Three horizontal wooden shelves + groove tracks
      val shelfYs = floatArrayOf(0.24f, 0.50f, 0.76f)
      shelfYs.forEach { sy ->
        val railY = sy * h + h * 0.055f
        drawRect(
          Color.Black.copy(alpha = 0.45f),
          Offset(0f, railY + 4f),
          Size(w, h * 0.028f),
        )
        drawRect(
          palette.shelfWood,
          Offset(0f, railY),
          Size(w, h * 0.032f),
        )
        drawLine(
          palette.goldColor.copy(alpha = 0.35f),
          Offset(0f, railY),
          Offset(w, railY),
          strokeWidth = 2f,
        )
      }

      // Targets on shelves
      range.targets.forEach { t ->
        drawGalleryTarget(t = t, isWestern = isWestern, palette = palette, textMeasurer = textMeasurer, artStyle = artStyle, sprites = sprites)
      }

      // Flying projectiles in Fixed Gun mode
      range.projectiles.forEach { proj ->
        val col = if (proj.isP1) palette.p1Color else palette.p2Color
        val px = proj.x * w
        val py = proj.y * h
        val trailDir = if (proj.vy < 0f) 1f else -1f
        val r = (size.minDimension * 0.017f).coerceAtLeast(5f)
        // Glowing tracer tail
        drawLine(
          color = col.copy(alpha = 0.65f),
          start = Offset(px, py),
          end = Offset(px, py + trailDir * r * 3.8f),
          strokeWidth = r * 1.1f,
          cap = StrokeCap.Round,
        )
        drawCircle(col, r * 1.35f, Offset(px, py))
        drawCircle(Color.White, r * 0.72f, Offset(px, py))
      }

      // Stationary fixed gun barrel(s)
      if (isFixedGun) {
        drawStationaryGun(primaryGun.normX, primaryGun.atTop, primaryGun.color, palette.goldColor)
        secondaryGun?.let { sg ->
          drawStationaryGun(sg.normX, sg.atTop, sg.color, palette.goldColor)
        }
      }

      // Muzzle flash burst
      val fx = range.muzzleFlashX
      val fy = range.muzzleFlashY
      if (fx != null && fy != null && range.muzzleFlashTimer > 0f) {
        val alpha = (range.muzzleFlashTimer / 0.14f).coerceIn(0f, 1f)
        val center = Offset(fx * w, fy * h)
        val flashR = size.minDimension * 0.085f * (0.6f + 0.6f * alpha)
        drawCircle(palette.goldColor.copy(alpha = alpha * 0.55f), flashR, center)
        drawCircle(Color.White.copy(alpha = alpha * 0.9f), flashR * 0.42f, center)
      }

      // Reticles in Shared Showdown 2P Tap&Aim mode
      p1Reticle?.let { (rx, ry) ->
        drawReticle(Offset(rx * w, ry * h), size.minDimension * 0.048f, palette.p1Color)
      }
      p2Reticle?.let { (rx, ry) ->
        drawReticle(Offset(rx * w, ry * h), size.minDimension * 0.048f, palette.p2Color)
      }

      // Floating score popups
      range.popups.forEach { pop ->
        val col =
          when {
            pop.isPenalty -> Color(0xFFF87171)
            pop.isP1 -> palette.p1Color
            else -> palette.p2Color
          }.copy(alpha = pop.alpha)
        val layout =
          textMeasurer.measure(
            pop.text,
            TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Black, color = col),
          )
        drawText(
          layout,
          topLeft =
            Offset(
              (pop.x * w - layout.size.width * 0.5f).coerceIn(4f, max(4f, w - layout.size.width - 4f)),
              (pop.y * h - layout.size.height * 0.5f).coerceIn(4f, max(4f, h - layout.size.height - 4f)),
            ),
        )
      }
    }
  }
}

private fun DrawScope.drawStationaryGun(
  normX: Float,
  atTop: Boolean,
  accent: Color,
  gold: Color,
) {
  val cx = normX * size.width
  val edgeY = if (atTop) 0f else size.height
  val dir = if (atTop) 1f else -1f
  val unit = size.minDimension * 0.045f

  // Mounting collar at border
  val mountW = unit * 2.1f
  val mountH = unit * 0.75f
  val mountTop = if (atTop) edgeY else edgeY - mountH
  drawRoundRect(
    color = Color(0xFF1E293B),
    topLeft = Offset(cx - mountW * 0.5f, mountTop),
    size = Size(mountW, mountH),
    cornerRadius = CornerRadius(unit * 0.25f, unit * 0.25f),
  )
  drawRoundRect(
    color = accent,
    topLeft = Offset(cx - mountW * 0.5f, mountTop),
    size = Size(mountW, mountH),
    cornerRadius = CornerRadius(unit * 0.25f, unit * 0.25f),
    style = Stroke(2.2f),
  )

  // Barrel pointing straight into shelves
  val barrelW = unit * 0.72f
  val barrelLen = unit * 1.55f
  val barrelTop = if (atTop) edgeY + mountH * 0.65f else edgeY - mountH * 0.65f - barrelLen
  drawRoundRect(
    color = Color(0xFFCBD5E1),
    topLeft = Offset(cx - barrelW * 0.5f, barrelTop),
    size = Size(barrelW, barrelLen),
    cornerRadius = CornerRadius(unit * 0.18f, unit * 0.18f),
  )
  // Brass muzzle ring
  val muzzleY = edgeY + dir * (mountH * 0.65f + barrelLen * 0.92f)
  drawLine(
    color = gold,
    start = Offset(cx - barrelW * 0.62f, muzzleY),
    end = Offset(cx + barrelW * 0.62f, muzzleY),
    strokeWidth = unit * 0.22f,
    cap = StrokeCap.Round,
  )
  // Glowing accent sight dot
  drawCircle(accent, unit * 0.24f, Offset(cx, edgeY + dir * mountH * 0.55f))
}

private fun DrawScope.drawReticle(center: Offset, r: Float, color: Color) {
  drawCircle(color.copy(alpha = 0.18f), r, center)
  drawCircle(color, r * 0.85f, center, style = Stroke(3.2f))
  drawLine(color, Offset(center.x - r * 1.25f, center.y), Offset(center.x + r * 1.25f, center.y), 2.5f)
  drawLine(color, Offset(center.x, center.y - r * 1.25f), Offset(center.x, center.y + r * 1.25f), 2.5f)
}

private fun DrawScope.drawGalleryTarget(
  t: GalleryTargetSnapshot,
  isWestern: Boolean,
  palette: GalleryPaletteId,
  textMeasurer: TextMeasurer,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val cx = t.x * size.width
  val baseRailY = t.y * size.height + size.height * 0.055f
  val r = t.radius * size.minDimension
  val scaleY = if (t.knockedDown) (1f - t.flipProgress * 0.82f).coerceIn(0.18f, 1f) else 1f
  val alpha = if (t.knockedDown) 0.42f else 1f
  val cy = baseRailY - r * 0.92f * scaleY

  // Hinge post on rail
  drawRect(Color(0xFF94A3B8).copy(alpha = alpha), Offset(cx - r * 0.14f, baseRailY - r * 0.25f), Size(r * 0.28f, r * 0.28f))

  when (t.kind) {
    GalleryTargetKind.DUCK_OR_BOTTLE -> {
      if (isWestern) {
        // Glass bottle silhouette
        val bottleCol = Color(0xFF22C55E).copy(alpha = alpha)
        val bodyW = r * 1.05f
        val bodyH = r * 1.35f * scaleY
        drawRoundRect(
          bottleCol,
          Offset(cx - bodyW * 0.5f, baseRailY - bodyH),
          Size(bodyW, bodyH),
          CornerRadius(r * 0.25f, r * 0.25f),
        )
        drawRect(
          bottleCol,
          Offset(cx - bodyW * 0.22f, baseRailY - bodyH * 1.42f),
          Size(bodyW * 0.44f, bodyH * 0.45f),
        )
        drawRect(
          Color(0xFFFDE68A).copy(alpha = alpha),
          Offset(cx - bodyW * 0.36f, baseRailY - bodyH * 0.65f),
          Size(bodyW * 0.72f, bodyH * 0.34f),
        )
      } else if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
        // Animated 8-bit / 16-bit flapping carnival bird target
        drawAnimatedBirdSprite(
          animSet = sprites.bird(artStyle, isP1 = t.facingRight),
          center = Offset(cx, cy),
          spriteSize = r * 2.35f * scaleY.coerceAtLeast(0.45f),
          flapPhase = t.x * 26f,
          pitchDegrees = if (t.knockedDown) (if (t.facingRight) -65f else 65f) else 0f,
          facingLeft = !t.facingRight,
          alpha = alpha,
        )
      } else {
        // Carnival yellow duck
        val duckYellow = Color(0xFFFACC15).copy(alpha = alpha)
        val dir = if (t.facingRight) 1f else -1f
        drawOval(
          duckYellow,
          Offset(cx - r * 0.95f, cy - r * 0.25f * scaleY),
          Size(r * 1.9f, r * 1.05f * scaleY),
        )
        drawCircle(duckYellow, r * 0.48f * scaleY, Offset(cx + dir * r * 0.55f, cy - r * 0.45f * scaleY))
        // Orange bill
        drawOval(
          Color(0xFFF97316).copy(alpha = alpha),
          Offset(cx + dir * r * 0.85f - r * 0.25f, cy - r * 0.52f * scaleY),
          Size(r * 0.50f, r * 0.24f * scaleY),
        )
        // Bullseye spot on wing
        drawCircle(palette.bullseyeRed.copy(alpha = alpha), r * 0.28f * scaleY, Offset(cx, cy + r * 0.22f * scaleY))
      }
    }

    GalleryTargetKind.BULLSEYE_OR_STAR -> {
      if (isWestern) {
        drawStarShape(
          center = Offset(cx, cy),
          outerR = r * 1.05f,
          innerR = r * 0.50f,
          scaleY = scaleY,
          points = 6,
          fill = Color(0xFFE2E8F0).copy(alpha = alpha),
          stroke = palette.goldColor.copy(alpha = alpha),
        )
      } else {
        drawOval(
          Color.White.copy(alpha = alpha),
          Offset(cx - r, cy - r * scaleY),
          Size(r * 2f, r * 2f * scaleY),
        )
        drawOval(
          palette.bullseyeRed.copy(alpha = alpha),
          Offset(cx - r * 0.66f, cy - r * 0.66f * scaleY),
          Size(r * 1.32f, r * 1.32f * scaleY),
        )
        drawOval(
          Color.White.copy(alpha = alpha),
          Offset(cx - r * 0.30f, cy - r * 0.30f * scaleY),
          Size(r * 0.60f, r * 0.60f * scaleY),
        )
      }
    }

    GalleryTargetKind.GOLDEN_PRIZE -> {
      drawCircle(palette.goldColor.copy(alpha = 0.24f * alpha), r * 1.35f, Offset(cx, cy))
      drawStarShape(
        center = Offset(cx, cy),
        outerR = r * 1.12f,
        innerR = r * 0.48f,
        scaleY = scaleY,
        points = 5,
        fill = palette.goldColor.copy(alpha = alpha),
        stroke = Color.White.copy(alpha = alpha),
      )
    }

    GalleryTargetKind.BOMB_PENALTY -> {
      if (isWestern) {
        // Red TNT Crate
        val boxW = r * 1.7f
        val boxH = r * 1.55f * scaleY
        drawRoundRect(
          Color(0xFFDC2626).copy(alpha = alpha),
          Offset(cx - boxW * 0.5f, baseRailY - boxH),
          Size(boxW, boxH),
          CornerRadius(4f, 4f),
        )
        drawRoundRect(
          Color(0xFFFCA5A5).copy(alpha = alpha),
          Offset(cx - boxW * 0.5f, baseRailY - boxH),
          Size(boxW, boxH),
          CornerRadius(4f, 4f),
          style = Stroke(2.2f),
        )
        if (!t.knockedDown) {
          val lbl = textMeasurer.measure("TNT", TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White))
          drawText(lbl, topLeft = Offset(cx - lbl.size.width * 0.5f, baseRailY - boxH * 0.5f - lbl.size.height * 0.5f))
        }
      } else {
        // Black bomb + red X fuse
        drawOval(
          Color(0xFF1E293B).copy(alpha = alpha),
          Offset(cx - r * 0.9f, cy - r * 0.85f * scaleY),
          Size(r * 1.8f, r * 1.7f * scaleY),
        )
        drawOval(
          Color(0xFFEF4444).copy(alpha = alpha),
          Offset(cx - r * 0.9f, cy - r * 0.85f * scaleY),
          Size(r * 1.8f, r * 1.7f * scaleY),
          style = Stroke(2.5f),
        )
        // Lit fuse spark
        drawLine(
          Color(0xFFFBBF24).copy(alpha = alpha),
          Offset(cx, cy - r * 0.8f * scaleY),
          Offset(cx + r * 0.45f, cy - r * 1.2f * scaleY),
          3f,
          StrokeCap.Round,
        )
      }
    }
  }
}

private fun DrawScope.drawStarShape(
  center: Offset,
  outerR: Float,
  innerR: Float,
  scaleY: Float,
  points: Int,
  fill: Color,
  stroke: Color,
) {
  val path = Path()
  val total = points * 2
  for (i in 0 until total) {
    val rad = if (i % 2 == 0) outerR else innerR
    val ang = (-PI / 2.0 + i * PI / points).toFloat()
    val px = center.x + cos(ang) * rad
    val py = center.y + sin(ang) * rad * scaleY
    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
  }
  path.close()
  drawPath(path, fill)
  drawPath(path, stroke, style = Stroke(2f))
}
