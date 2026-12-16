package com.example.ui.asteroids

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.asteroids.AsteroidsEngine
import com.example.asteroids.AsteroidsSnapshot
import com.example.asteroids.ShipState
import com.example.model.AsteroidsPaletteId
import com.example.model.AsteroidsSettings
import com.example.model.AsteroidsVariant
import com.example.model.GameMode
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.textures.drawPbrSphere
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun AsteroidsArenaScreen(
  settings: AsteroidsSettings,
  snapshot: AsteroidsSnapshot,
  onStickChange: (Int, Float, Float) -> Unit,
  onFireChange: (Int, Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val p = settings.paletteId
  val artStyle = HubPreferences.spriteArtStyle
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_arcade_neon_1797419594813,
      topTint = p.spaceTop,
      bottomTint = p.spaceBottom,
      accentGlow = p.p1Color,
      secondaryGlow = p.p2Color,
      imageAlpha = 0.28f,
    )

    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      // Top P2 Cockpit (rotated 180 deg in 2P local so players sit face-to-face)
      if (isTwoPlayer) {
        PilotCockpitBar(
          playerLabel = "P2",
          score = snapshot.ship2.score,
          accent = p.p2Color,
          hudBg = p.hudSurface,
          rotated180 = true,
          onStickChange = { dx, dy -> onStickChange(2, dx, dy) },
          onFireChange = { firing -> onFireChange(2, firing) },
        )
      }

      // Shared HUD Strip
      SharedSpaceHudBar(
        settings = settings,
        snapshot = snapshot,
        onPauseClick = onPauseClick,
      )

      // Shared Full-Width Space Arena Canvas (both ships fly together in the same space!)
      val frameShape = RoundedCornerShape(20.dp)
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .shadow(12.dp, frameShape, spotColor = p.p1Color.copy(alpha = 0.45f))
            .clip(frameShape)
            .border(
              width = 1.8.dp,
              brush = Brush.linearGradient(listOf(lerp(p.p1Color, Color.White, 0.35f), p.accentGold.copy(alpha = 0.7f), p.p2Color)),
              shape = frameShape,
            ),
      ) {
        AsteroidsSpaceCanvas(
          snapshot = snapshot,
          palette = p,
          artStyle = artStyle,
          modifier = Modifier.fillMaxSize().testTag("asteroids_space_canvas"),
        )
      }

      // Bottom P1 Cockpit
      PilotCockpitBar(
        playerLabel = "P1",
        score = snapshot.ship1.score,
        accent = p.p1Color,
        hudBg = p.hudSurface,
        rotated180 = false,
        onStickChange = { dx, dy -> onStickChange(1, dx, dy) },
        onFireChange = { firing -> onFireChange(1, firing) },
      )
    }
  }
}

@Composable
private fun SharedSpaceHudBar(
  settings: AsteroidsSettings,
  snapshot: AsteroidsSnapshot,
  onPauseClick: () -> Unit,
) {
  val p = settings.paletteId
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    AppStoreGlassIconButton(
      onClick = onPauseClick,
      surfaceColor = p.hudSurface,
      borderColor = p.p1Color,
      modifier = Modifier.testTag("asteroids_pause_button"),
    ) {
      Icon(Icons.Default.Pause, contentDescription = "Pause", tint = p.textPrimary)
    }

    if (snapshot.variant == AsteroidsVariant.COOP_SURVIVAL) {
      // Co-Op Team Score + Wave + Shared Lives hearts
      AppStoreGlassCard(
        surfaceTop = lerp(p.hudSurface, Color.White, 0.08f),
        surfaceBottom = lerp(p.hudSurface, Color.Black, 0.22f),
        accentBorder = p.accentGold,
        cornerRadius = 14.dp,
        elevation = 6.dp,
        modifier = Modifier.weight(1f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text("CO-OP SCORE", style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = p.textMuted)
            Text(
              "${snapshot.coopScore}",
              style = MonoTabularStyle.copy(fontSize = 17.sp, fontWeight = FontWeight.Black),
              color = p.accentGold,
            )
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("WAVE ${snapshot.wave}", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black), color = p.p1Color)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
              val showHearts = snapshot.sharedLives.coerceAtMost(7)
              repeat(showHearts) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFFB7185), modifier = Modifier.size(13.dp))
              }
              if (snapshot.sharedLives > 7) {
                Text("+${snapshot.sharedLives - 7}", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFFB7185))
              }
            }
          }
        }
      }
    } else {
      // Competitive Race: Dual Score Progress Bars toward Target Score + Death Penalty tag
      AppStoreGlassCard(
        surfaceTop = lerp(p.hudSurface, Color.White, 0.08f),
        surfaceBottom = lerp(p.hudSurface, Color.Black, 0.22f),
        accentBorder = p.accentGold,
        cornerRadius = 14.dp,
        elevation = 6.dp,
        modifier = Modifier.weight(1f),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("P1 ${snapshot.ship1.score}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = p.p1Color)
            Text("GOAL ${snapshot.targetScore} (-${snapshot.deathPenalty}/KO)", style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = p.accentGold)
            Text(
              "${if (snapshot.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"} ${snapshot.ship2.score}",
              style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
              color = p.p2Color,
            )
          }
          Spacer(Modifier.height(4.dp))
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LinearProgressIndicator(
              progress = { (snapshot.ship1.score.toFloat() / snapshot.targetScore.coerceAtLeast(1)).coerceIn(0f, 1f) },
              color = p.p1Color,
              trackColor = p.spaceTop,
              modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp)),
            )
            LinearProgressIndicator(
              progress = { (snapshot.ship2.score.toFloat() / snapshot.targetScore.coerceAtLeast(1)).coerceIn(0f, 1f) },
              color = p.p2Color,
              trackColor = p.spaceTop,
              modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(4.dp)),
            )
          }
        }
      }
    }

    RetroArtToggleChip(accent = p.accentGold)
  }
}

@Composable
private fun PilotCockpitBar(
  playerLabel: String,
  score: Int,
  accent: Color,
  hudBg: Color,
  rotated180: Boolean,
  onStickChange: (Float, Float) -> Unit,
  onFireChange: (Boolean) -> Unit,
) {
  val hiAccent = lerp(accent, Color.White, 0.40f)
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(114.dp)
        .graphicsLayer { rotationZ = if (rotated180) 180f else 0f }
        .background(
          Brush.verticalGradient(
            listOf(lerp(hudBg, Color.White, 0.08f).copy(alpha = 0.88f), lerp(hudBg, Color.Black, 0.25f).copy(alpha = 0.94f)),
          ),
        )
        .border(1.dp, Brush.horizontalGradient(listOf(accent.copy(alpha = 0.2f), accent.copy(alpha = 0.65f), accent.copy(alpha = 0.2f))), RoundedCornerShape(0.dp))
        .padding(horizontal = 16.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // Smooth 3D Metallic Directional Flight Stick (multi-touch independent!)
    FlightThumbStick(
      accent = accent,
      invertWorldAxes = rotated180,
      onStickChange = onStickChange,
      modifier = Modifier.size(96.dp).testTag("asteroids_stick_${playerLabel.lowercase()}"),
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        "$playerLabel PILOT",
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
        color = hiAccent,
      )
      Text(
        "$score",
        style = MonoTabularStyle.copy(fontSize = 23.sp, fontWeight = FontWeight.Black),
        color = Color.White,
      )
      Text(
        "STEER & THRUST",
        style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
        color = Color(0xFF94A3B8),
      )
    }

    // Tactile 3D Glossy Plasma Trigger Pad
    var pressed by remember { mutableStateOf(false) }
    val fireLip = lerp(accent, Color.Black, 0.56f)
    Box(
      modifier =
        Modifier
          .size(88.dp)
          .shadow(if (pressed) 4.dp else 12.dp, CircleShape, spotColor = accent.copy(alpha = 0.65f))
          .clip(CircleShape)
          .background(fireLip)
          .pointerInput(Unit) {
            awaitEachGesture {
              awaitFirstDown(requireUnconsumed = false)
              pressed = true
              onFireChange(true)
              waitForUpOrCancellation()
              pressed = false
              onFireChange(false)
            }
          }
          .testTag("asteroids_fire_${playerLabel.lowercase()}"),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(bottom = if (pressed) 1.dp else 4.dp)
            .clip(CircleShape)
            .background(
              if (pressed) {
                Brush.radialGradient(listOf(Color.White, hiAccent, accent))
              } else {
                Brush.radialGradient(listOf(hiAccent.copy(alpha = 0.55f), accent.copy(alpha = 0.36f), Color(0xFF0A0F1F)))
              },
            )
            .border(
              2.2.dp,
              Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), accent, lerp(accent, Color.Black, 0.35f))),
              CircleShape,
            ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          "FIRE",
          style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
          color = if (pressed) Color.Black else Color.White,
        )
      }
    }
  }
}

@Composable
private fun FlightThumbStick(
  accent: Color,
  invertWorldAxes: Boolean,
  onStickChange: (Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var knobX by remember { mutableFloatStateOf(0f) }
  var knobY by remember { mutableFloatStateOf(0f) }

  Box(
    modifier =
      modifier
        .shadow(8.dp, CircleShape, spotColor = accent.copy(alpha = 0.45f))
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            listOf(Color(0xFF1E293B), Color(0xFF070B14)),
          ),
        )
        .border(
          2.dp,
          Brush.verticalGradient(listOf(lerp(accent, Color.White, 0.4f), accent.copy(alpha = 0.45f))),
          CircleShape,
        )
        .pointerInput(invertWorldAxes) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = (minOf(size.width, size.height) * 0.36f).coerceAtLeast(1f)

            fun pushPos(pos: Offset) {
              var dx = (pos.x - cx) / maxR
              var dy = (pos.y - cy) / maxR
              val mag = hypot(dx, dy)
              if (mag > 1f) {
                dx /= mag
                dy /= mag
              }
              knobX = dx
              knobY = dy
              if (invertWorldAxes) onStickChange(-dx, -dy) else onStickChange(dx, dy)
            }

            pushPos(down.position)
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              if (!change.pressed) break
              change.consume()
              pushPos(change.position)
            }
            knobX = 0f
            knobY = 0f
            onStickChange(0f, 0f)
          }
        },
  ) {
    Canvas(Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val maxR = size.minDimension * 0.32f
      // Recessed cockpit ring & crosshair reticle
      drawCircle(Color.Black.copy(alpha = 0.42f), size.minDimension * 0.38f, Offset(cx, cy), style = Stroke(3f))
      drawLine(accent.copy(alpha = 0.28f), Offset(cx, size.height * 0.16f), Offset(cx, size.height * 0.84f), 2f)
      drawLine(accent.copy(alpha = 0.28f), Offset(size.width * 0.16f, cy), Offset(size.width * 0.84f, cy), 2f)
      // 3D PBR Metallic Thumbstick Dome
      val nubCenter = Offset(cx + knobX * maxR, cy + knobY * maxR)
      drawCircle(
        brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.45f), Color.Transparent), nubCenter, size.minDimension * 0.28f),
        radius = size.minDimension * 0.28f,
        center = nubCenter,
      )
      drawPbrSphere(
        center = nubCenter,
        radius = size.minDimension * 0.19f,
        baseColor = accent,
        metallic = true,
        showShadow = true,
        rimColor = Color.White,
      )
    }
  }
}

@Composable
private fun AsteroidsSpaceCanvas(
  snapshot: AsteroidsSnapshot,
  palette: AsteroidsPaletteId,
  artStyle: SpriteArtStyle,
  modifier: Modifier = Modifier,
) {
  val stars = remember {
    List(48) { idx ->
      val sx = ((idx * 37 + 13) % 97) / 97f
      val sy = ((idx * 61 + 29) % 89) / 89f
      val sr = if (idx % 5 == 0) 2.4f else 1.3f
      Triple(sx, sy, sr)
    }
  }
  val calloutPaint = remember {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
      textSize = 30f
    }
  }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val scale = minOf(w, h)
    val isPixel = artStyle != SpriteArtStyle.VECTOR_CLASSIC

    // Deep-space volumetric nebula backdrop & multi-depth twinkling starfield
    drawRect(Brush.verticalGradient(listOf(palette.spaceTop, palette.spaceBottom)))
    if (!isPixel) {
      drawCircle(
        brush = Brush.radialGradient(listOf(palette.p1Color.copy(alpha = 0.14f), Color.Transparent), Offset(w * 0.24f, h * 0.28f), w * 0.58f),
        radius = w * 0.58f,
        center = Offset(w * 0.24f, h * 0.28f),
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(palette.p2Color.copy(alpha = 0.13f), Color.Transparent), Offset(w * 0.78f, h * 0.72f), w * 0.56f),
        radius = w * 0.56f,
        center = Offset(w * 0.78f, h * 0.72f),
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(palette.accentGold.copy(alpha = 0.08f), Color.Transparent), Offset(w * 0.52f, h * 0.48f), w * 0.44f),
        radius = w * 0.44f,
        center = Offset(w * 0.52f, h * 0.48f),
      )
    }
    stars.forEachIndexed { idx, (sx, sy, sr) ->
      val twinkle = 0.35f + 0.55f * sin(snapshot.elapsedSec * 2.2f + idx).coerceIn(-1f, 1f).let { (it + 1f) * 0.5f }
      val pt = Offset(sx * w, sy * h)
      val starColor =
        when (idx % 7) {
          0 -> lerp(palette.p1Color, Color.White, 0.55f)
          3 -> lerp(palette.accentGold, Color.White, 0.60f)
          else -> Color.White
        }
      if (!isPixel && sr > 2f) {
        drawCircle(starColor.copy(alpha = twinkle * 0.28f), radius = sr * 3.0f, center = pt)
      }
      drawCircle(starColor.copy(alpha = twinkle), radius = sr, center = pt)
    }

    // 3D Sculpted Shaded Asteroids with recessed craters & rim lighting
    val rockHi = lerp(palette.rockFill, Color.White, 0.34f)
    val rockLo = lerp(palette.rockFill, Color.Black, 0.52f)
    snapshot.asteroids.forEach { rock ->
      val cx = rock.x * w
      val cy = rock.y * h
      val rPx = rock.radius * scale
      val pts = rock.shapeOffsets.size
      val path = Path()
      for (i in 0 until pts) {
        val ang = rock.rotRad + (i.toFloat() / pts) * (2f * PI.toFloat())
        val rad = rPx * rock.shapeOffsets[i]
        val px = cx + cos(ang) * rad
        val py = cy + sin(ang) * rad
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
      }
      path.close()
      if (isPixel) {
        drawPath(path, color = palette.rockFill)
        drawPath(path, color = palette.rockStroke, style = Stroke(width = 3.8f, join = StrokeJoin.Miter))
      } else {
        drawPath(
          path = path,
          brush =
            Brush.radialGradient(
              colorStops = arrayOf(0.0f to rockHi, 0.52f to palette.rockFill, 1.0f to rockLo),
              center = Offset(cx - rPx * 0.30f, cy - rPx * 0.30f),
              radius = rPx * 1.45f,
            ),
        )
        clipPath(path) {
          // Recessed shaded craters with rim catchlights
          if (rock.tier >= 2) {
            val c1 = Offset(cx + cos(rock.rotRad) * rPx * 0.28f, cy + sin(rock.rotRad) * rPx * 0.28f)
            val c1r = rPx * 0.24f
            drawCircle(
              brush = Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.48f), rockLo.copy(alpha = 0.25f)), c1 + Offset(2f, 2f), c1r * 1.2f),
              radius = c1r,
              center = c1,
            )
            drawCircle(
              brush = Brush.linearGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.White.copy(alpha = 0.34f)), c1 - Offset(c1r, c1r), c1 + Offset(c1r, c1r)),
              radius = c1r,
              center = c1,
              style = Stroke(1.8f),
            )
            if (rock.tier >= 3) {
              val c2 = Offset(cx + cos(rock.rotRad + 2.3f) * rPx * 0.34f, cy + sin(rock.rotRad + 2.3f) * rPx * 0.34f)
              val c2r = rPx * 0.15f
              drawCircle(Color.Black.copy(alpha = 0.38f), c2r, c2)
              drawCircle(Color.White.copy(alpha = 0.26f), c2r, c2, style = Stroke(1.3f))
            }
          }
        }
        drawPath(
          path = path,
          brush =
            Brush.linearGradient(
              listOf(Color.White.copy(alpha = 0.65f), palette.rockStroke, lerp(palette.rockStroke, Color.Black, 0.45f)),
              Offset(cx - rPx, cy - rPx),
              Offset(cx + rPx, cy + rPx),
            ),
          style = Stroke(width = 2.8f, join = StrokeJoin.Round),
        )
      }
    }

    // 3D Chrome & Glass UFO Saucer
    snapshot.ufo?.let { ufo ->
      val ux = ufo.x * w
      val uy = ufo.y * h
      val ur = ufo.radius * scale
      drawCircle(
        brush = Brush.radialGradient(listOf(palette.ufoColor.copy(alpha = 0.38f), Color.Transparent), Offset(ux, uy), ur * 1.7f),
        radius = ur * 1.7f,
        center = Offset(ux, uy),
      )
      // Shaded metallic saucer hull
      drawOval(
        brush =
          Brush.verticalGradient(
            listOf(lerp(palette.ufoColor, Color.White, 0.48f), palette.ufoColor, lerp(palette.ufoColor, Color.Black, 0.45f)),
            uy - ur * 0.38f,
            uy + ur * 0.38f,
          ),
        topLeft = Offset(ux - ur, uy - ur * 0.38f),
        size = Size(ur * 2f, ur * 0.76f),
      )
      drawOval(
        color = Color.White.copy(alpha = 0.55f),
        topLeft = Offset(ux - ur, uy - ur * 0.38f),
        size = Size(ur * 2f, ur * 0.76f),
        style = Stroke(2f),
      )
      // Blinking neon hull lights
      for (i in -2..2) {
        val lx = ux + i * ur * 0.34f
        val pulse = ((snapshot.elapsedSec * 8f).toInt() + i) % 2 == 0
        drawCircle(if (pulse) Color.White else palette.accentGold, ur * 0.08f, Offset(lx, uy + ur * 0.04f))
      }
      // Glossy glass cockpit dome
      drawArc(
        brush = Brush.radialGradient(listOf(Color.White, Color(0xFF7DD3FC), palette.ufoColor), Offset(ux - ur * 0.16f, uy - ur * 0.48f), ur * 0.7f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(ux - ur * 0.56f, uy - ur * 0.74f),
        size = Size(ur * 1.12f, ur * 0.82f),
      )
    }

    // Luminous Plasma Laser Bolts
    snapshot.lasers.forEach { bolt ->
      val bx = bolt.x * w
      val by = bolt.y * h
      val col =
        when (bolt.owner) {
          1 -> palette.p1Color
          2 -> palette.p2Color
          else -> palette.ufoColor
        }
      val tailX = bx - bolt.vx * scale * 0.022f
      val tailY = by - bolt.vy * scale * 0.022f
      drawLine(col.copy(alpha = 0.32f), Offset(tailX, tailY), Offset(bx, by), strokeWidth = 11f, cap = StrokeCap.Round)
      drawLine(col.copy(alpha = 0.75f), Offset(tailX, tailY), Offset(bx, by), strokeWidth = 5.5f, cap = StrokeCap.Round)
      drawLine(Color.White, Offset(tailX, tailY), Offset(bx, by), strokeWidth = 2.6f, cap = StrokeCap.Round)
      drawCircle(Color.White, radius = 3.2f, center = Offset(bx, by))
    }

    // Draw both 3D sculpted metallic starfighters in the shared space
    drawStarfighter(snapshot.ship1, palette.p1Color, w, h, scale, snapshot.elapsedSec, isPixel)
    drawStarfighter(snapshot.ship2, palette.p2Color, w, h, scale, snapshot.elapsedSec, isPixel)

    // Luminous debris sparks
    snapshot.sparks.forEach { s ->
      val alpha = (s.life / s.maxLife).coerceIn(0f, 1f)
      val col =
        when (s.ownerTint) {
          1 -> palette.p1Color
          2 -> palette.p2Color
          -1 -> Color(0xFFEF4444)
          else -> palette.accentGold
        }
      val pt = Offset(s.x * w, s.y * h)
      drawCircle(col.copy(alpha = alpha * 0.35f), radius = 7.5f * alpha + 2f, center = pt)
      drawCircle(lerp(col, Color.White, 0.35f).copy(alpha = alpha), radius = 3.4f * alpha + 1.2f, center = pt)
    }

    // Floating score / penalty callouts
    snapshot.callouts.forEach { c ->
      val col =
        when (c.ownerTint) {
          1 -> palette.p1Color
          2 -> palette.p2Color
          -1 -> Color(0xFFFF4D6D)
          else -> palette.accentGold
        }
      calloutPaint.color = col.copy(alpha = c.life.coerceIn(0f, 1f)).toArgb()
      calloutPaint.textSize = if (c.ownerTint == -1 || c.ownerTint == 3) 34f else 26f
      calloutPaint.setShadowLayer(6f, 0f, 2f, Color.Black.copy(alpha = c.life.coerceIn(0f, 1f) * 0.85f).toArgb())
      drawContext.canvas.nativeCanvas.drawText(c.text, c.x * w, c.y * h, calloutPaint)
    }
  }
}

private fun DrawScope.drawStarfighter(
  ship: ShipState,
  color: Color,
  w: Float,
  h: Float,
  scale: Float,
  elapsed: Float,
  isPixel: Boolean,
) {
  if (!ship.isAlive) return
  // Blink softly while invulnerable
  if (ship.invulnTimer > 0f && ((elapsed * 14f).toInt() % 2 == 0)) return

  val sx = ship.x * w
  val sy = ship.y * h
  val r = AsteroidsEngine.SHIP_RADIUS * scale
  val cosA = cos(ship.angleRad)
  val sinA = sin(ship.angleRad)

  fun rot(lx: Float, ly: Float): Offset =
    Offset(sx + lx * cosA - ly * sinA, sy + lx * sinA + ly * cosA)

  // Soft thruster/ship glow aura
  drawCircle(
    brush = Brush.radialGradient(listOf(color.copy(alpha = 0.24f), Color.Transparent), Offset(sx, sy), r * 1.9f),
    radius = r * 1.9f,
    center = Offset(sx, sy),
  )

  // Luminous Fresnel shield bubble while invulnerable
  if (ship.invulnTimer > 0f) {
    drawCircle(
      brush = Brush.radialGradient(listOf(Color.Transparent, color.copy(alpha = 0.34f)), Offset(sx, sy), r * 1.55f),
      radius = r * 1.55f,
      center = Offset(sx, sy),
    )
    drawCircle(lerp(color, Color.White, 0.45f), radius = r * 1.52f, center = Offset(sx, sy), style = Stroke(2.4f))
  }

  // Dual-layer sculpted plasma thruster flame
  if (ship.thrusting) {
    val flameLen = r * (1.35f + 0.48f * sin(elapsed * 45f))
    val outerFlame =
      Path().apply {
        val p1 = rot(-r * 0.58f, -r * 0.38f)
        val tip = rot(-r * 0.58f - flameLen, 0f)
        val p2 = rot(-r * 0.58f, r * 0.38f)
        moveTo(p1.x, p1.y)
        lineTo(tip.x, tip.y)
        lineTo(p2.x, p2.y)
        close()
      }
    drawPath(outerFlame, Color(0xFFF97316).copy(alpha = 0.85f))
    val innerFlame =
      Path().apply {
        val p1 = rot(-r * 0.56f, -r * 0.20f)
        val tip = rot(-r * 0.56f - flameLen * 0.65f, 0f)
        val p2 = rot(-r * 0.56f, r * 0.20f)
        moveTo(p1.x, p1.y)
        lineTo(tip.x, tip.y)
        lineTo(p2.x, p2.y)
        close()
      }
    drawPath(innerFlame, Color(0xFFFEF08A))
  }

  val nose = rot(r * 1.32f, 0f)
  val wingLeft = rot(-r * 0.86f, -r * 0.90f)
  val notch = rot(-r * 0.44f, 0f)
  val wingRight = rot(-r * 0.86f, r * 0.90f)

  if (isPixel) {
    val hull =
      Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(wingLeft.x, wingLeft.y)
        lineTo(notch.x, notch.y)
        lineTo(wingRight.x, wingRight.y)
        close()
      }
    drawPath(hull, color = color.copy(alpha = 0.88f))
    drawPath(hull, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 3.8f, join = StrokeJoin.Miter))
    drawCircle(Color.White, radius = r * 0.20f, center = rot(r * 0.28f, 0f))
  } else {
    // 3D Split-Facet Metallic Starfighter Fuselage (lit top-left wing vs shaded bottom-right wing)
    val leftWing =
      Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(wingLeft.x, wingLeft.y)
        lineTo(notch.x, notch.y)
        close()
      }
    val rightWing =
      Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(notch.x, notch.y)
        lineTo(wingRight.x, wingRight.y)
        close()
      }
    drawPath(leftWing, lerp(color, Color.White, 0.34f))
    drawPath(rightWing, lerp(color, Color.Black, 0.26f))

    // Center spine specular ridge + crisp outer metallic outline
    val hull =
      Path().apply {
        moveTo(nose.x, nose.y)
        lineTo(wingLeft.x, wingLeft.y)
        lineTo(notch.x, notch.y)
        lineTo(wingRight.x, wingRight.y)
        close()
      }
    drawPath(hull, color = lerp(color, Color.White, 0.55f), style = Stroke(width = 2.6f, join = StrokeJoin.Round))
    drawLine(Color.White.copy(alpha = 0.70f), nose, notch, strokeWidth = 1.8f, cap = StrokeCap.Round)

    // Glossy glass cockpit canopy
    val canopyCenter = rot(r * 0.24f, 0f)
    drawCircle(
      brush = Brush.radialGradient(listOf(Color.White, Color(0xFF38BDF8), Color(0xFF0F172A)), rot(r * 0.34f, -r * 0.08f), r * 0.42f),
      radius = r * 0.28f,
      center = canopyCenter,
    )
    drawCircle(Color.White.copy(alpha = 0.85f), radius = r * 0.09f, center = rot(r * 0.34f, -r * 0.08f))
  }
}
