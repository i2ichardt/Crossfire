package com.example.ui.jumprope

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.jumprope.JumpRopeSnapshot
import com.example.jumprope.RopeJumperSnapshot
import com.example.jumprope.RopeTwistState
import com.example.model.GameMode
import com.example.model.JumpRopePaletteId
import com.example.model.JumpRopeSettings
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.PbrMaterialSet
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedRunnerSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private object RopeTextPaints {
  val callout =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
}

@Composable
fun JumpRopeArenaScreen(
  settings: JumpRopeSettings,
  snapshot: JumpRopeSnapshot,
  onJumpPress: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val pbr = rememberPbrMaterials()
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
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Top Deck: P2 Jump Controls (rotated 180 in 2P) or CPU Status Header
      JumperControlDeck(
        label = oppLabel,
        jumper = snapshot.p2,
        maxLives = settings.startingLives,
        accent = pal.p2Color,
        pal = pal,
        isInteractive = isTwoPlayer,
        rotated180 = isTwoPlayer,
        showPause = isTwoPlayer,
        onPauseClick = onPauseClick,
        onJumpTap = { onJumpPress(false) },
        testTagPrefix = "rope_p2",
      )

      if (isTwoPlayer) {
        // 2P Head-to-Head: Twin upright stages so both P2 (top, rotated 180°) and P1 (bottom) see right-side-up action!
        Column(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          JumpRopeStagePanel(
            snapshot = snapshot,
            pal = pal,
            pbr = pbr,
            oppLabel = oppLabel,
            borderAccent = pal.p2Color,
            rotated180 = true,
            canvasTestTag = "rope_arena_canvas_p2",
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
          JumpRopeStagePanel(
            snapshot = snapshot,
            pal = pal,
            pbr = pbr,
            oppLabel = oppLabel,
            borderAccent = pal.p1Color,
            rotated180 = false,
            canvasTestTag = "rope_arena_canvas",
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }
      } else {
        // 1P vs CPU: Single full-height upright stage
        JumpRopeStagePanel(
          snapshot = snapshot,
          pal = pal,
          pbr = pbr,
          oppLabel = oppLabel,
          borderAccent = pal.goldAccent,
          rotated180 = false,
          canvasTestTag = "rope_arena_canvas",
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }

      // Bottom Deck: P1 Jump Button & Stats
      JumperControlDeck(
        label = "P1",
        jumper = snapshot.p1,
        maxLives = settings.startingLives,
        accent = pal.p1Color,
        pal = pal,
        isInteractive = true,
        rotated180 = false,
        showPause = true,
        onPauseClick = onPauseClick,
        onJumpTap = { onJumpPress(true) },
        testTagPrefix = "rope_p1",
      )
    }
  }
}

@Composable
private fun JumpRopeStagePanel(
  snapshot: JumpRopeSnapshot,
  pal: JumpRopePaletteId,
  pbr: PbrMaterialSet,
  oppLabel: String,
  borderAccent: Color,
  rotated180: Boolean,
  canvasTestTag: String,
  modifier: Modifier = Modifier,
) {
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(18.dp))
        .border(2.dp, borderAccent.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().testTag(canvasTestTag)) {
      drawJumpRopeStage(
        snapshot = snapshot,
        pal = pal,
        pbr = pbr,
        oppLabel = oppLabel,
        artStyle = artStyle,
        sprites = sprites,
      )
    }

    // Top HUD Banner inside stage (RPM + Spin Direction + Twist Alerts)
    Row(
      modifier =
        Modifier
          .align(Alignment.TopCenter)
          .padding(top = 8.dp, start = 10.dp, end = 10.dp)
          .fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val dirIcon = if (snapshot.ropeDirection > 0) "↻" else "↺"
      val alertColor =
        when (snapshot.twistState) {
          RopeTwistState.NORMAL -> pal.goldAccent
          RopeTwistState.SURGE_FAST -> Color(0xFFF97316)
          RopeTwistState.REVERSE_WARNING -> pal.dangerColor
        }
      Text(
        text = "${snapshot.currentRpm.toInt()} RPM $dirIcon",
        style = ScoreboardDisplayStyle.copy(fontSize = 12.sp),
        color = alertColor,
        modifier =
          Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.65f))
            .border(1.dp, alertColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
      )

      Text(
        text = snapshot.bannerText,
        style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
        color = Color.White,
        modifier =
          Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.62f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
      )
    }
  }
}

@Composable
private fun JumperControlDeck(
  label: String,
  jumper: RopeJumperSnapshot,
  maxLives: Int,
  accent: Color,
  pal: JumpRopePaletteId,
  isInteractive: Boolean,
  rotated180: Boolean,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  onJumpTap: () -> Unit,
  testTagPrefix: String,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0F172A).copy(alpha = 0.92f))
        .border(1.5.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .padding(horizontal = 12.dp, vertical = 7.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = accent)
        val hearts = buildString {
          repeat(jumper.lives.coerceAtLeast(0)) { append("♥ ") }
          repeat((maxLives - jumper.lives).coerceAtLeast(0)) { append("♡ ") }
        }.trim()
        Text(hearts, style = MonoTabularStyle.copy(fontSize = 13.sp), color = pal.dangerColor)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          "${jumper.jumpsCleared} JUMPS · ×${jumper.streak}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
        )
        if (showPause) {
          RetroArtToggleChip(accent = pal.goldAccent)
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().size(34.dp).testTag("${testTagPrefix}_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White, modifier = Modifier.size(18.dp))
          }
        }
      }
    }

    if (isInteractive) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(62.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(
              Brush.verticalGradient(
                listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.16f)),
              )
            )
            .border(2.dp, accent, RoundedCornerShape(14.dp))
            .testTag("${testTagPrefix}_jump_btn")
            .pointerInput(jumper.isP1) {
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                onJumpTap()
                while (true) {
                  val ev = awaitPointerEvent()
                  val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                  if (!ch.pressed) break
                }
              }
            },
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (jumper.alive) "TAP TO JUMP" else "ELIMINATED",
          style = ScoreboardDisplayStyle.copy(fontSize = 16.sp),
          color = if (jumper.alive) Color.White else pal.dangerColor,
        )
      }
    } else {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.40f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = if (jumper.alive) "CPU RIVAL TIMING JUMPS" else "CPU ELIMINATED",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = accent.copy(alpha = 0.88f),
        )
      }
    }
  }
}

private fun DrawScope.drawJumpRopeStage(
  snapshot: JumpRopeSnapshot,
  pal: JumpRopePaletteId,
  pbr: PbrMaterialSet,
  oppLabel: String,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val w = size.width
  val h = size.height
  val horizonY = h * 0.46f
  val floorY = h * 0.78f

  // Upper Arena Backdrop
  drawRect(
    brush = Brush.verticalGradient(listOf(pal.bgTop, pal.bgBot)),
    topLeft = Offset.Zero,
    size = Size(w, horizonY),
  )

  // Overhead Stage Spotlights
  drawCircle(
    brush = Brush.radialGradient(listOf(pal.goldAccent.copy(alpha = 0.22f), Color.Transparent), Offset(w * 0.36f, h * 0.14f), w * 0.45f),
    radius = w * 0.45f,
    center = Offset(w * 0.36f, h * 0.14f),
  )
  drawCircle(
    brush = Brush.radialGradient(listOf(pal.p2Color.copy(alpha = 0.18f), Color.Transparent), Offset(w * 0.64f, h * 0.14f), w * 0.45f),
    radius = w * 0.45f,
    center = Offset(w * 0.64f, h * 0.14f),
  )

  // PBR Textured Court Floor
  drawPbrTiledSurface(
    materials = pbr,
    kind = pal.materialKind,
    tintColor = pal.courtTint,
    tintAlpha = 0.62f,
    topLeft = Offset(0f, horizonY),
    rectSize = Size(w, h - horizonY),
    keyLightStrength = 0.22f,
    aoVignetteStrength = 0.38f,
  )

  // Court sideline border & glowing center jump strip
  drawLine(Color.White.copy(alpha = 0.25f), Offset(0f, horizonY), Offset(w, horizonY), 2.5f)

  val dangerProximity = ((0.28f - (snapshot.ropeHeightNorm + 1f)) / 0.28f).coerceIn(0f, 1f)
  val stripColor = lerp(pal.goldAccent.copy(alpha = 0.30f), pal.dangerColor.copy(alpha = 0.88f), dangerProximity)
  drawRoundRect(
    color = stripColor,
    topLeft = Offset(w * 0.12f, floorY - 5f),
    size = Size(w * 0.76f, 10f),
    cornerRadius = CornerRadius(5f, 5f),
  )

  // Rope Anchor Handles from Left & Right Rope Turners
  val turnerLeftX = w * 0.10f
  val turnerRightX = w * 0.90f
  val handRadius = h * 0.036f
  val handOffX = cos(snapshot.ropePhaseRad) * handRadius * 0.7f
  val handOffY = -cos(snapshot.ropePhaseRad) * handRadius
  val leftHand = Offset(turnerLeftX + w * 0.035f + handOffX, floorY - h * 0.14f + handOffY)
  val rightHand = Offset(turnerRightX - w * 0.035f - handOffX, floorY - h * 0.14f + handOffY)

  // Draw Left & Right Animated Turners
  drawRopeTurner(turnerLeftX, floorY, leftHand, facingRight = true, pal = pal, pbr = pbr, w = w, h = h)
  drawRopeTurner(turnerRightX, floorY, rightHand, facingRight = false, pal = pal, pbr = pbr, w = w, h = h)

  // Rope Floor Cast Shadow (always on floor!)
  val ropeMidX = w * 0.5f
  val shadowAlpha = (0.14f + (1f - (snapshot.ropeHeightNorm + 1f) * 0.5f) * 0.42f).coerceIn(0.10f, 0.56f)
  val shadowPath =
    Path().apply {
      moveTo(leftHand.x, floorY + 2f)
      quadraticTo(ropeMidX, floorY + h * 0.03f, rightHand.x, floorY + 2f)
    }
  drawPath(shadowPath, Color.Black.copy(alpha = shadowAlpha), style = Stroke(width = 7f, cap = StrokeCap.Round))

  // Rope Curve Geometry (apex goes high overhead at +1, kisses floor at -1)
  val arcSwingHeight = h * 0.29f
  val ropeApexY = (floorY - h * 0.14f) - snapshot.ropeHeightNorm * arcSwingHeight

  fun drawSwingingRope() {
    val ropePath =
      Path().apply {
        moveTo(leftHand.x, leftHand.y)
        quadraticTo(ropeMidX, ropeApexY, rightHand.x, rightHand.y)
      }
    val thickness = if (snapshot.ropeInFront) 8.5f else 5.5f
    val ropeAlpha = if (snapshot.ropeInFront) 1f else 0.70f
    val baseCol =
      when (snapshot.twistState) {
        RopeTwistState.NORMAL -> pal.ropeColor
        RopeTwistState.SURGE_FAST -> Color(0xFFF97316)
        RopeTwistState.REVERSE_WARNING -> pal.dangerColor
      }
    drawPath(ropePath, baseCol.copy(alpha = 0.28f * ropeAlpha), style = Stroke(width = thickness * 2.1f, cap = StrokeCap.Round))
    drawPath(ropePath, baseCol.copy(alpha = ropeAlpha), style = Stroke(width = thickness, cap = StrokeCap.Round))
    drawPath(ropePath, Color.White.copy(alpha = 0.75f * ropeAlpha), style = Stroke(width = thickness * 0.36f, cap = StrokeCap.Round))
  }

  // Painter's depth order: if rope is overhead/behind, draw rope BEFORE jumpers
  if (!snapshot.ropeInFront) {
    drawSwingingRope()
  }

  // Draw Jumpers (P1 on Left-Center, P2/CPU on Right-Center)
  drawJumperCharacter(
    cx = w * 0.37f,
    floorY = floorY,
    jumper = snapshot.p1,
    color = pal.p1Color,
    tag = "P1",
    pal = pal,
    h = h,
    w = w,
    ropePhase = snapshot.ropePhaseRad,
    artStyle = artStyle,
    sprites = sprites,
  )
  drawJumperCharacter(
    cx = w * 0.63f,
    floorY = floorY,
    jumper = snapshot.p2,
    color = pal.p2Color,
    tag = oppLabel,
    pal = pal,
    h = h,
    w = w,
    ropePhase = snapshot.ropePhaseRad,
    artStyle = artStyle,
    sprites = sprites,
  )

  // If rope is sweeping in front/bottom, draw rope AFTER jumpers
  if (snapshot.ropeInFront) {
    drawSwingingRope()
  }
}

private fun DrawScope.drawRopeTurner(
  cx: Float,
  floorY: Float,
  handPos: Offset,
  facingRight: Boolean,
  pal: JumpRopePaletteId,
  pbr: PbrMaterialSet,
  w: Float,
  h: Float,
) {
  val dir = if (facingRight) 1f else -1f
  // Pedestal base
  drawPbrBeveledBlock(
    materials = pbr,
    kind = PbrMaterialKind.METAL,
    tintColor = Color(0xFF334155),
    tintAlpha = 0.75f,
    topLeft = Offset(cx - w * 0.045f, floorY - 6f),
    rectSize = Size(w * 0.09f, 14f),
    cornerRadius = 6f,
  )
  val hipY = floorY - h * 0.09f
  val shY = floorY - h * 0.19f
  val headY = floorY - h * 0.245f
  drawLine(Color(0xFF475569), Offset(cx - 5f, hipY), Offset(cx - 7f, floorY), 6f, StrokeCap.Round)
  drawLine(Color(0xFF475569), Offset(cx + 5f, hipY), Offset(cx + 7f, floorY), 6f, StrokeCap.Round)
  drawLine(Color(0xFF64748B), Offset(cx, hipY), Offset(cx, shY), 13f, StrokeCap.Round)
  // Cranking Arm to rope handle
  val unit = minOf(w, h * 1.45f)
  drawLine(Color(0xFFCBD5E1), Offset(cx + dir * 4f, shY + 4f), handPos, 5.5f, StrokeCap.Round)
  drawPbrSphere(Offset(cx, headY), unit * 0.028f, Color(0xFF94A3B8), metallic = true, showShadow = false)
  drawPbrSphere(handPos, unit * 0.016f, pal.goldAccent, metallic = true, showShadow = false)
}

private fun DrawScope.drawJumperCharacter(
  cx: Float,
  floorY: Float,
  jumper: RopeJumperSnapshot,
  color: Color,
  tag: String,
  pal: JumpRopePaletteId,
  h: Float,
  w: Float,
  ropePhase: Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val unit = minOf(w, h * 1.45f)
  val jumpPx = jumper.heightY * (h * 0.42f)
  val shadowScale = (1f - jumper.heightY * 0.7f).coerceIn(0.42f, 1f)
  val sw = unit * 0.068f * shadowScale
  drawOval(
    color = Color.Black.copy(alpha = 0.42f * shadowScale),
    topLeft = Offset(cx - sw, floorY - sw * 0.25f),
    size = Size(sw * 2f, sw * 0.5f),
  )

  val blinkHide = jumper.invulnAlpha > 0.05f && ((jumper.invulnAlpha * 18f).toInt() and 1) == 1
  val alpha =
    when {
      !jumper.alive -> 0.28f
      blinkHide -> 0.35f
      else -> 1f
    }

  val feetY = floorY - jumpPx
  val tuck = if (!jumper.isGrounded) h * 0.022f else 0f
  val hipY = feetY - h * 0.095f + tuck
  val shY = hipY - h * 0.105f
  val headY = shY - h * 0.052f
  val headR = unit * 0.036f

  // Combo Streak Halo when streak >= 5
  if (jumper.streak >= 5 && jumper.alive) {
    drawCircle(
      brush = Brush.radialGradient(listOf(pal.goldAccent.copy(alpha = 0.36f), Color.Transparent), Offset(cx, (hipY + shY) * 0.5f), unit * 0.09f),
      radius = unit * 0.09f,
      center = Offset(cx, (hipY + shY) * 0.5f),
    )
  }

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val sprSize = h * 0.31f
    val animSet = sprites.runner(artStyle, jumper.isP1)
    drawAnimatedRunnerSprite(
      animSet = animSet,
      centerX = cx,
      feetY = feetY + sprSize * 0.03f,
      spriteSize = sprSize,
      walkPhase = ropePhase * 0.75f,
      isMoving = jumper.alive && jumper.isGrounded,
      isAirborne = !jumper.isGrounded,
      facingLeft = !jumper.isP1,
      tiltDegrees = if (!jumper.isGrounded) (if (jumper.isP1) -6f else 6f) else 0f,
      alpha = alpha,
      drawShadow = false,
    )
  } else {
    val darkCol = lerp(color, Color.Black, 0.35f).copy(alpha = alpha)
    val bodyCol = color.copy(alpha = alpha)

    val kneeSpread = if (jumper.isGrounded) unit * 0.014f else unit * 0.024f
    drawLine(darkCol, Offset(cx - unit * 0.010f, hipY), Offset(cx - kneeSpread, feetY), 7f, StrokeCap.Round)
    drawLine(darkCol, Offset(cx + unit * 0.010f, hipY), Offset(cx + kneeSpread, feetY), 7f, StrokeCap.Round)

    val armTipY = if (jumper.isGrounded) hipY - h * 0.01f else shY - h * 0.04f
    drawLine(bodyCol, Offset(cx - unit * 0.014f, shY + 4f), Offset(cx - unit * 0.044f, armTipY), 5f, StrokeCap.Round)
    drawLine(bodyCol, Offset(cx + unit * 0.014f, shY + 4f), Offset(cx + unit * 0.044f, armTipY), 5f, StrokeCap.Round)

    drawLine(bodyCol, Offset(cx, hipY), Offset(cx, shY), 14f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.28f * alpha), Offset(cx - 2.5f, hipY), Offset(cx - 2.5f, shY), 4.5f, StrokeCap.Round)

    if (alpha > 0.3f) {
      drawPbrSphere(Offset(cx, headY), headR, color, metallic = false, showShadow = false)
    } else {
      drawCircle(bodyCol, headR, Offset(cx, headY))
    }
    drawLine(Color.White.copy(alpha = 0.85f * alpha), Offset(cx - headR * 0.85f, headY - headR * 0.22f), Offset(cx + headR * 0.85f, headY - headR * 0.22f), 3f, StrokeCap.Round)
  }

  // Floating Player Tag
  val tagPaint = RopeTextPaints.callout
  tagPaint.textSize = 13f
  tagPaint.color = color.copy(alpha = alpha).toArgb()
  drawContext.canvas.nativeCanvas.drawText(tag, cx, headY - headR - 10f, tagPaint)

  // Floating Jump / Trip Callout
  if (jumper.calloutAlpha > 0.02f && jumper.calloutText.isNotEmpty()) {
    tagPaint.textSize = 20f
    val cCol = if (jumper.calloutGood) pal.goldAccent else pal.dangerColor
    tagPaint.color = cCol.copy(alpha = jumper.calloutAlpha).toArgb()
    drawContext.canvas.nativeCanvas.drawText(
      jumper.calloutText,
      cx,
      headY - headR - 28f - (1f - jumper.calloutAlpha) * 24f,
      tagPaint,
    )
  }
}
