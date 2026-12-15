package com.example.ui.egghunt

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.egghunt.EggHuntEngine
import com.example.egghunt.EggHuntSnapshot
import com.example.egghunt.EggHunterSnapshot
import com.example.egghunt.EggPatternKind
import com.example.egghunt.EggProximityLevel
import com.example.egghunt.HiddenEggSnapshot
import com.example.model.EggHuntPaletteId
import com.example.model.EggHuntSettings
import com.example.model.GameMode
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedRunnerSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private object EggPaintCache {
  val popupPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
}

private val PASTEL_EGG_COLORS =
  listOf(
    Color(0xFFF472B6), // Blossom Pink
    Color(0xFF38BDF8), // Sky Blue
    Color(0xFFA78BFA), // Lavender
    Color(0xFF4ADE80), // Mint Green
    Color(0xFFFB923C), // Peach Coral
  )

@Composable
fun EggHuntArenaScreen(
  settings: EggHuntSettings,
  snapshot: EggHuntSnapshot,
  onMoveInput: (isP1: Boolean, dx: Float, dy: Float) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val pbr = rememberPbrMaterials()
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Hunter Deck (P2 rotated 180° for face-to-face shared play, or CPU telemetry)
      EggHunterDeck(
        label = oppLabel,
        hunter = snapshot.p2,
        accent = pal.p2Color,
        palette = pal,
        isInteractive = isTwoPlayer,
        rotated180 = isTwoPlayer,
        showPause = isTwoPlayer,
        onPauseClick = onPauseClick,
        onMove = { dx, dy -> onMoveInput(false, dx, dy) },
        testTagPrefix = "egg_p2",
      )

      // Live Hunt Score & Timer Strip
      val secsLeft = snapshot.remainingSec.toInt().coerceAtLeast(0)
      val timerColor =
        when {
          snapshot.overtime -> Color(0xFFFACC15)
          secsLeft <= 10 -> Color(0xFFEF4444)
          else -> Color.White
        }
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.dp, pal.goldAccent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          "LEFT ${snapshot.remainingEggs}/${snapshot.totalEggs}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = pal.goldAccent,
        )
        Text(
          if (snapshot.overtime) "OT!" else "${secsLeft}s",
          style = ScoreboardDisplayStyle.copy(fontSize = 13.sp),
          color = timerColor,
        )
        RetroArtToggleChip(accent = pal.goldAccent)
        Text(
          "P1 ${snapshot.p1.score}-${snapshot.p2.score}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
        )
      }

      // Shared Meadow Arena Canvas
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .aspectRatio(1f)
              .clip(RoundedCornerShape(18.dp))
              .border(2.5.dp, pal.goldAccent.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
        ) {
          Canvas(modifier = Modifier.fillMaxSize().testTag("egg_hunt_canvas")) {
            val w = size.width
            val h = size.height

            // 1. PBR Garden Ground
            drawPbrTiledSurface(
              materials = pbr,
              kind = pal.materialKind,
              tintColor = pal.meadowTint,
              tintAlpha = 0.68f,
              keyLightStrength = 0.24f,
              aoVignetteStrength = 0.34f,
            )

            // Decorative garden stone footpaths
            drawCircle(
              color = Color.White.copy(alpha = 0.09f),
              radius = w * 0.22f,
              center = Offset(w * 0.5f, h * 0.5f),
              style = Stroke(width = w * 0.045f),
            )
            drawLine(
              color = Color.White.copy(alpha = 0.08f),
              start = Offset(w * 0.5f, h * 0.06f),
              end = Offset(w * 0.5f, h * 0.94f),
              strokeWidth = w * 0.036f,
            )
            drawLine(
              color = Color.White.copy(alpha = 0.08f),
              start = Offset(w * 0.06f, h * 0.5f),
              end = Offset(w * 0.94f, h * 0.5f),
              strokeWidth = w * 0.036f,
            )

            // 2. Flower Patches (walkable hiding ambience)
            for (c in snapshot.covers) {
              if (!c.isFlowerPatch) continue
              val cx = c.x * w
              val cy = c.y * h
              val r = c.radius * w
              drawCircle(pal.bushColor.copy(alpha = 0.45f), r, Offset(cx, cy))
              for (i in 0 until 6) {
                val a = (i / 6f) * (2f * PI.toFloat()) + snapshot.elapsedSec * 0.15f
                val fx = cx + cos(a) * r * 0.55f
                val fy = cy + sin(a) * r * 0.55f
                drawCircle(PASTEL_EGG_COLORS[i % PASTEL_EGG_COLORS.size], r * 0.17f, Offset(fx, fy))
                drawCircle(Color(0xFFFEF08A), r * 0.07f, Offset(fx, fy))
              }
            }

            // 3. Reveal Search Aura Rings around both hunters
            drawHunterSearchRing(snapshot.p2, pal.p2Color, w, h, snapshot.elapsedSec)
            drawHunterSearchRing(snapshot.p1, pal.p1Color, w, h, snapshot.elapsedSec)

            // 4. Carrot Sprint Boosts (Golden Blitz)
            for (b in snapshot.boosts) {
              if (!b.active) continue
              val bx = b.x * w
              val by = b.y * h + sin(snapshot.elapsedSec * 5f + b.id) * 3f
              drawCircle(Color(0xFFFB923C).copy(alpha = 0.25f), w * 0.034f, Offset(bx, by))
              // Leafy crown
              drawCircle(Color(0xFF22C55E), w * 0.012f, Offset(bx, by - w * 0.018f))
              drawPbrSphere(Offset(bx, by), w * 0.017f, Color(0xFFF97316), metallic = false)
            }

            // 5. Revealed Easter Eggs ONLY (Unrevealed eggs remain completely hidden!)
            for (egg in snapshot.eggs) {
              if (egg.collected || !egg.revealed) continue
              drawRevealedEgg(egg, w, h, snapshot.elapsedSec, pal.goldAccent)
            }

            // 6. Solid PBR Garden Shrubs / Hedges (obstacles)
            for (c in snapshot.covers) {
              if (c.isFlowerPatch) continue
              val cx = c.x * w
              val cy = c.y * h
              val r = c.radius * w
              drawCircle(Color.Black.copy(alpha = 0.28f), r * 0.96f, Offset(cx + 3f, cy + 5f))
              drawPbrSphere(Offset(cx, cy), r * 0.85f, pal.bushColor, metallic = false, rimColor = Color(0xFF4ADE80).copy(alpha = 0.4f))
              drawCircle(Color(0xFF22C55E).copy(alpha = 0.42f), r * 0.45f, Offset(cx - r * 0.22f, cy - r * 0.22f))
            }

            // 7. Bunny Hunters + In-World Proximity Radar Icon Badges
            drawBunnyHunter(snapshot.p2, pal.p2Color, pal.goldAccent, w, h, snapshot.elapsedSec, artStyle, sprites, isP1 = false)
            drawBunnyHunter(snapshot.p1, pal.p1Color, pal.goldAccent, w, h, snapshot.elapsedSec, artStyle, sprites, isP1 = true)

            // 8. Floating Popups
            for (pop in snapshot.popups) {
              val px = pop.x * w
              val py = pop.y * h - (1f - pop.alpha) * 28f
              val col =
                if (pop.isGolden) pal.goldAccent
                else if (pop.isP1) pal.p1Color
                else pal.p2Color
              EggPaintCache.popupPaint.textSize = w * 0.038f
              EggPaintCache.popupPaint.color = col.copy(alpha = pop.alpha).toArgb()
              drawContext.canvas.nativeCanvas.drawText(pop.text, px, py, EggPaintCache.popupPaint)
            }

            // 9. Garden fence corner posts
            val postSize = w * 0.034f
            val corners =
              listOf(
                Offset(4f, 4f),
                Offset(w - postSize - 4f, 4f),
                Offset(4f, h - postSize - 4f),
                Offset(w - postSize - 4f, h - postSize - 4f),
              )
            for (tl in corners) {
              drawPbrBeveledBlock(
                materials = pbr,
                kind = PbrMaterialKind.WOOD,
                tintColor = Color(0xFF78350F),
                tintAlpha = 0.72f,
                topLeft = tl,
                rectSize = Size(postSize, postSize),
                cornerRadius = 6f,
              )
            }
          }
        }
      }

      // Bottom Hunter Deck (P1 Upright)
      EggHunterDeck(
        label = "P1",
        hunter = snapshot.p1,
        accent = pal.p1Color,
        palette = pal,
        isInteractive = true,
        rotated180 = false,
        showPause = true,
        onPauseClick = onPauseClick,
        onMove = { dx, dy -> onMoveInput(true, dx, dy) },
        testTagPrefix = "egg_p1",
      )
    }
  }
}

private fun DrawScope.drawHunterSearchRing(
  hunter: EggHunterSnapshot,
  accent: Color,
  w: Float,
  h: Float,
  time: Float,
) {
  val cx = hunter.x * w
  val cy = hunter.y * h
  val revealPx = EggHuntEngine.REVEAL_RADIUS * w
  val proxColor = proximityColor(hunter.proximity)
  val pulse = 0.88f + 0.12f * sin(time * (2.5f + hunter.proximity.bars * 2.4f))

  // Soft search radius ring indicating how close you need to walk to uncover hidden eggs
  drawCircle(
    color = accent.copy(alpha = 0.10f),
    radius = revealPx,
    center = Offset(cx, cy),
  )
  drawCircle(
    color = proxColor.copy(alpha = 0.25f + hunter.proximity.bars * 0.06f),
    radius = revealPx * (0.94f + 0.04f * pulse),
    center = Offset(cx, cy),
    style = Stroke(width = 2.2f),
  )
}

private fun DrawScope.drawRevealedEgg(
  egg: HiddenEggSnapshot,
  w: Float,
  h: Float,
  time: Float,
  goldAccent: Color,
) {
  val cx = egg.x * w
  val cy = egg.y * h
  val s = egg.revealAnim.coerceIn(0.15f, 1f)
  val ew = w * 0.038f * s
  val eh = w * 0.050f * s

  val baseColor =
    if (egg.isGolden) goldAccent
    else PASTEL_EGG_COLORS[egg.colorIndex % PASTEL_EGG_COLORS.size]

  // Discovery glow halo
  val glowR = ew * (1.15f + 0.18f * sin(time * 6f + egg.id))
  drawCircle(baseColor.copy(alpha = if (egg.isGolden) 0.42f else 0.26f), glowR, Offset(cx, cy))

  // Ground shadow
  drawOval(
    color = Color.Black.copy(alpha = 0.30f),
    topLeft = Offset(cx - ew * 0.46f, cy + eh * 0.28f),
    size = Size(ew * 0.92f, eh * 0.28f),
  )

  // Egg shell oval
  val tl = Offset(cx - ew * 0.5f, cy - eh * 0.5f)
  val sz = Size(ew, eh)
  drawOval(
    brush =
      Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.92f), baseColor, baseColor.copy(alpha = 0.72f)),
        center = Offset(cx - ew * 0.18f, cy - eh * 0.18f),
        radius = eh * 0.78f,
      ),
    topLeft = tl,
    size = sz,
  )
  drawOval(color = Color.White.copy(alpha = 0.65f), topLeft = tl, size = sz, style = Stroke(width = 1.8f))

  // Pattern stripes / dots
  when (egg.pattern) {
    EggPatternKind.ZIGZAG -> {
      val path =
        Path().apply {
          moveTo(cx - ew * 0.44f, cy)
          lineTo(cx - ew * 0.20f, cy - eh * 0.12f)
          lineTo(cx, cy + eh * 0.08f)
          lineTo(cx + ew * 0.20f, cy - eh * 0.12f)
          lineTo(cx + ew * 0.44f, cy)
        }
      drawPath(path, Color.White.copy(alpha = 0.85f), style = Stroke(width = 2.2f, cap = StrokeCap.Round))
    }
    EggPatternKind.POLKA -> {
      drawCircle(Color.White.copy(alpha = 0.85f), ew * 0.11f, Offset(cx - ew * 0.18f, cy - eh * 0.10f))
      drawCircle(Color.White.copy(alpha = 0.85f), ew * 0.11f, Offset(cx + ew * 0.18f, cy + eh * 0.12f))
      drawCircle(Color(0xFFFEF08A), ew * 0.09f, Offset(cx, cy + eh * 0.02f))
    }
    EggPatternKind.STRIPES -> {
      drawLine(Color.White.copy(alpha = 0.82f), Offset(cx - ew * 0.42f, cy - eh * 0.08f), Offset(cx + ew * 0.42f, cy - eh * 0.08f), 2.5f)
      drawLine(Color(0xFFFEF08A), Offset(cx - ew * 0.40f, cy + eh * 0.12f), Offset(cx + ew * 0.40f, cy + eh * 0.12f), 2.5f)
    }
    EggPatternKind.GOLDEN_CROWN -> {
      drawCircle(Color.White, ew * 0.16f, Offset(cx, cy))
      drawCircle(Color(0xFFF97316), ew * 0.09f, Offset(cx, cy))
    }
  }
}

private fun DrawScope.drawBunnyHunter(
  hunter: EggHunterSnapshot,
  accent: Color,
  goldAccent: Color,
  w: Float,
  h: Float,
  time: Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  isP1: Boolean,
) {
  val cx = hunter.x * w
  val cy = hunter.y * h
  val r = EggHuntEngine.HUNTER_RADIUS * w

  if (hunter.speedBoostSec > 0f) {
    drawCircle(goldAccent.copy(alpha = 0.34f), r * 1.48f, Offset(cx, cy))
  }

  val fx = cos(hunter.facingAngleRad)
  val fy = sin(hunter.facingAngleRad)

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    drawAnimatedRunnerSprite(
      animSet = sprites.runner(artStyle, isP1),
      centerX = cx,
      feetY = cy + r * 1.15f,
      spriteSize = r * 2.95f,
      walkPhase = (hunter.x + hunter.y) * 28f + time * 1.5f,
      isMoving = true,
      isAirborne = hunter.speedBoostSec > 0f && sin(time * 14f) > 0.3f,
      facingLeft = fx < 0f,
      tiltDegrees = if (hunter.speedBoostSec > 0f) (if (fx < 0f) -8f else 8f) else 0f,
    )
  } else {
    // Ground shadow
    drawOval(Color.Black.copy(alpha = 0.32f), Offset(cx - r * 0.8f, cy + r * 0.45f), Size(r * 1.6f, r * 0.65f))

    // Floppy Bunny Ears pointing opposite/perpendicular to facing angle
    val px = -fy
    val py = fx
    for (side in listOf(-1f, 1f)) {
      val earBase = Offset(cx + px * r * 0.42f * side - fx * r * 0.15f, cy + py * r * 0.42f * side - fy * r * 0.15f)
      val earTip = Offset(earBase.x - fx * r * 0.78f + px * r * 0.25f * side, earBase.y - fy * r * 0.78f + py * r * 0.25f * side)
      drawLine(accent, earBase, earTip, strokeWidth = r * 0.44f, cap = StrokeCap.Round)
      drawLine(Color(0xFFFCE7F3), earBase, earTip, strokeWidth = r * 0.20f, cap = StrokeCap.Round)
    }

    // PBR Metallic/Ceramic Bunny Head/Body
    drawPbrSphere(Offset(cx, cy), r, accent, metallic = true, rimColor = Color.White)

    // Eyes facing movement direction
    val eyeCenter = Offset(cx + fx * r * 0.42f, cy + fy * r * 0.42f)
    drawCircle(Color.White, r * 0.20f, Offset(eyeCenter.x + px * r * 0.26f, eyeCenter.y + py * r * 0.26f))
    drawCircle(Color.White, r * 0.20f, Offset(eyeCenter.x - px * r * 0.26f, eyeCenter.y - py * r * 0.26f))
    drawCircle(Color(0xFF0F172A), r * 0.10f, Offset(eyeCenter.x + px * r * 0.26f + fx * r * 0.05f, eyeCenter.y + py * r * 0.26f + fy * r * 0.05f))
    drawCircle(Color(0xFF0F172A), r * 0.10f, Offset(eyeCenter.x - px * r * 0.26f + fx * r * 0.05f, eyeCenter.y - py * r * 0.26f + fy * r * 0.05f))
  }

  // In-World Floating Proximity Icon Badge right above hunter!
  drawInWorldProximityIcon(
    center = Offset(cx, cy - r * 1.92f),
    badgeR = r * 0.56f,
    level = hunter.proximity,
    time = time,
  )
}

private fun DrawScope.drawInWorldProximityIcon(
  center: Offset,
  badgeR: Float,
  level: EggProximityLevel,
  time: Float,
) {
  val col = proximityColor(level)
  val pulse =
    if (level.bars >= 4) 1f + 0.14f * sin(time * (7f + level.bars * 3f))
    else 1f
  val r = badgeR * pulse

  // Crisp dark pill/circle backing
  drawCircle(Color(0xFF0F172A).copy(alpha = 0.90f), r * 1.15f, center)
  drawCircle(col, r * 1.15f, center, style = Stroke(width = 2.4f))

  // Icon glyph inside badge: Flame (Hot/Burning), Sun Rays (Warm), Radar Rings (Cool), Snowflake/Dot (Cold)
  when (level) {
    EggProximityLevel.BURNING, EggProximityLevel.HOT -> {
      // Stylized Flame Icon
      val flame =
        Path().apply {
          moveTo(center.x, center.y - r * 0.72f)
          cubicTo(
            center.x + r * 0.58f, center.y - r * 0.15f,
            center.x + r * 0.55f, center.y + r * 0.62f,
            center.x, center.y + r * 0.68f,
          )
          cubicTo(
            center.x - r * 0.55f, center.y + r * 0.62f,
            center.x - r * 0.58f, center.y - r * 0.15f,
            center.x, center.y - r * 0.72f,
          )
          close()
        }
      drawPath(flame, col)
      drawCircle(Color(0xFFFEF08A), r * 0.26f, Offset(center.x, center.y + r * 0.22f))
    }
    EggProximityLevel.WARM -> {
      // Warm Sun Icon
      drawCircle(col, r * 0.38f, center)
      for (i in 0 until 8) {
        val a = i * (PI.toFloat() / 4f)
        drawLine(
          col,
          Offset(center.x + cos(a) * r * 0.52f, center.y + sin(a) * r * 0.52f),
          Offset(center.x + cos(a) * r * 0.76f, center.y + sin(a) * r * 0.76f),
          strokeWidth = 2.2f,
          cap = StrokeCap.Round,
        )
      }
    }
    EggProximityLevel.COOL -> {
      // Radar Ripple Rings
      drawCircle(col, r * 0.24f, center)
      drawCircle(col, r * 0.54f, center, style = Stroke(width = 2.2f))
      drawCircle(col.copy(alpha = 0.55f), r * 0.80f, center, style = Stroke(width = 1.6f))
    }
    EggProximityLevel.COLD, EggProximityLevel.NONE -> {
      // Snowflake Cross Icon
      for (i in 0 until 3) {
        val a = i * (PI.toFloat() / 3f)
        val dx = cos(a) * r * 0.65f
        val dy = sin(a) * r * 0.65f
        drawLine(col, Offset(center.x - dx, center.y - dy), Offset(center.x + dx, center.y + dy), strokeWidth = 2.2f, cap = StrokeCap.Round)
      }
    }
  }
}

private fun proximityColor(level: EggProximityLevel): Color {
  return when (level) {
    EggProximityLevel.BURNING -> Color(0xFFEF4444)
    EggProximityLevel.HOT -> Color(0xFFF97316)
    EggProximityLevel.WARM -> Color(0xFFFACC15)
    EggProximityLevel.COOL -> Color(0xFF2DD4BF)
    EggProximityLevel.COLD -> Color(0xFF38BDF8)
    EggProximityLevel.NONE -> Color(0xFF4ADE80)
  }
}

@Composable
private fun EggHunterDeck(
  label: String,
  hunter: EggHunterSnapshot,
  accent: Color,
  palette: EggHuntPaletteId,
  isInteractive: Boolean,
  rotated180: Boolean,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  onMove: (Float, Float) -> Unit,
  testTagPrefix: String,
) {
  var knobOffset by remember { mutableStateOf(Offset.Zero) }
  val proxColor = proximityColor(hunter.proximity)
  val proxIcon =
    when (hunter.proximity) {
      EggProximityLevel.BURNING, EggProximityLevel.HOT -> Icons.Filled.LocalFireDepartment
      EggProximityLevel.WARM -> Icons.Filled.WbSunny
      EggProximityLevel.COOL -> Icons.Filled.Radar
      EggProximityLevel.COLD -> Icons.Filled.AcUnit
      EggProximityLevel.NONE -> Icons.Filled.CheckCircle
    }

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(82.dp)
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0F172A).copy(alpha = 0.92f))
        .border(1.5.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = accent)
        Text(
          "${hunter.score} PTS (${hunter.eggsCollected} EGGS)",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
        )
      }

      // Dedicated Proximity Radar Icon + 5-Bar Heat Meter
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier =
          Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(proxColor.copy(alpha = 0.18f))
            .border(1.dp, proxColor.copy(alpha = 0.72f), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
            .testTag("${testTagPrefix}_proximity_badge"),
      ) {
        Icon(proxIcon, contentDescription = "Egg Proximity: ${hunter.proximity.label}", tint = proxColor, modifier = Modifier.size(16.dp))
        Text(hunter.proximity.label, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = proxColor)
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
          for (bar in 1..5) {
            Box(
              modifier =
                Modifier
                  .size(width = 6.dp, height = (6 + bar * 2).dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(if (bar <= hunter.proximity.bars) proxColor else Color.White.copy(alpha = 0.16f)),
            )
          }
        }
      }
    }

    if (isInteractive) {
      Box(
        modifier =
          Modifier
            .size(66.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .border(2.dp, accent.copy(alpha = 0.75f), CircleShape)
            .testTag("${testTagPrefix}_joystick")
            .pointerInput(rotated180) {
              val maxR = size.width * 0.42f
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                fun emitFrom(pos: Offset) {
                  val raw = pos - center
                  val dist = hypot(raw.x, raw.y)
                  val clamped = if (dist > maxR && dist > 0.001f) raw * (maxR / dist) else raw
                  knobOffset = clamped
                  val nx = (clamped.x / maxR.coerceAtLeast(1f)).coerceIn(-1f, 1f)
                  val ny = (clamped.y / maxR.coerceAtLeast(1f)).coerceIn(-1f, 1f)
                  if (rotated180) onMove(-nx, -ny) else onMove(nx, ny)
                }
                emitFrom(down.position)
                while (true) {
                  val ev = awaitPointerEvent()
                  val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                  if (!ch.pressed) break
                  emitFrom(ch.position)
                }
                knobOffset = Offset.Zero
                onMove(0f, 0f)
              }
            },
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawCircle(accent.copy(alpha = 0.22f), size.minDimension * 0.36f)
          drawCircle(accent, size.minDimension * 0.22f, center + knobOffset)
        }
      }
    } else {
      Icon(Icons.Filled.Explore, contentDescription = "CPU Searching", tint = palette.goldAccent, modifier = Modifier.size(28.dp))
    }

    if (showPause) {
      IconButton(
        onClick = onPauseClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("${testTagPrefix}_pause_btn"),
      ) {
        Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
      }
    }
  }
}
