package com.example.ui.flappy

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flappy.BirdSnapshot
import com.example.flappy.FlappyEngine
import com.example.flappy.FlappySnapshot
import com.example.flappy.PipeGateType
import com.example.flappy.PipeSnapshot
import com.example.model.FlappyPaletteId
import com.example.model.FlappySettings
import com.example.model.GameMode
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedBirdSprite
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.min
import kotlin.math.sin

private object FlappyPaints {
  val gateTag =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
}

@Composable
fun FlappyArenaScreen(
  settings: FlappySettings,
  snapshot: FlappySnapshot,
  onFlap: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.skyTop)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    if (snapshot.isCoop && !isTwoPlayer) {
      // 1P + CPU Co-Op: Single panoramic full-screen shared sky!
      FlappySkyPanel(
        snapshot = snapshot,
        pal = pal,
        showBothBirds = true,
        focusP1 = true,
        oppLabel = oppLabel,
        rotated180 = false,
        interactiveTapIsP1 = true,
        hudLabel = "TEAM CO-OP",
        hudScore =
          if (snapshot.coopTargetGates > 0) "${snapshot.coopGatesCleared}/${snapshot.coopTargetGates}"
          else "${snapshot.coopGatesCleared}",
        hudLives = snapshot.sharedLives,
        maxLives = snapshot.maxLives,
        accent = pal.goldAccent,
        onFlap = { onFlap(true) },
        onPauseClick = onPauseClick,
        testTag = "flappy_coop_single_canvas",
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp).padding(8.dp),
      )
    } else {
      // Split-screen dual upright views:
      // - Competitive (2P or 1P vs CPU): each player gets their own lane on identical pipes.
      // - Co-Op 2P Local: twin synchronized upright views of the shared sky so P2 NEVER sees upside-down pipes!
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Top half: P2 (rotated 180° in 2P Local so P2 plays right-side-up!) or CPU live feed
        FlappySkyPanel(
          snapshot = snapshot,
          pal = pal,
          showBothBirds = snapshot.isCoop,
          focusP1 = false,
          oppLabel = oppLabel,
          rotated180 = isTwoPlayer,
          interactiveTapIsP1 = if (isTwoPlayer) false else null,
          hudLabel = if (snapshot.isCoop) "P2 · TEAM CO-OP" else oppLabel,
          hudScore =
            if (snapshot.isCoop) {
              if (snapshot.coopTargetGates > 0) "${snapshot.coopGatesCleared}/${snapshot.coopTargetGates}"
              else "${snapshot.coopGatesCleared}"
            } else {
              "${snapshot.p2.score}"
            },
          hudLives = if (snapshot.isCoop) snapshot.sharedLives else snapshot.p2.lives,
          maxLives = snapshot.maxLives,
          accent = pal.p2Color,
          onFlap = { if (isTwoPlayer) onFlap(false) },
          onPauseClick = onPauseClick,
          testTag = "flappy_p2_canvas",
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )

        // Bottom half: P1 (always upright)
        FlappySkyPanel(
          snapshot = snapshot,
          pal = pal,
          showBothBirds = snapshot.isCoop,
          focusP1 = true,
          oppLabel = oppLabel,
          rotated180 = false,
          interactiveTapIsP1 = true,
          hudLabel = if (snapshot.isCoop) "P1 · TEAM CO-OP" else "P1",
          hudScore =
            if (snapshot.isCoop) {
              if (snapshot.coopTargetGates > 0) "${snapshot.coopGatesCleared}/${snapshot.coopTargetGates}"
              else "${snapshot.coopGatesCleared}"
            } else {
              "${snapshot.p1.score}"
            },
          hudLives = if (snapshot.isCoop) snapshot.sharedLives else snapshot.p1.lives,
          maxLives = snapshot.maxLives,
          accent = pal.p1Color,
          onFlap = { onFlap(true) },
          onPauseClick = onPauseClick,
          testTag = "flappy_p1_canvas",
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
private fun FlappySkyPanel(
  snapshot: FlappySnapshot,
  pal: FlappyPaletteId,
  showBothBirds: Boolean,
  focusP1: Boolean,
  oppLabel: String,
  rotated180: Boolean,
  interactiveTapIsP1: Boolean?,
  hudLabel: String,
  hudScore: String,
  hudLives: Int,
  maxLives: Int,
  accent: Color,
  onFlap: () -> Unit,
  onPauseClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(18.dp))
        .border(2.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
        .then(
          if (interactiveTapIsP1 != null) {
            Modifier.pointerInput(interactiveTapIsP1) {
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                onFlap()
                while (true) {
                  val ev = awaitPointerEvent()
                  val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                  if (!ch.pressed) break
                }
              }
            }
          } else {
            Modifier
          },
        ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().testTag(testTag)) {
      val pipes = if (focusP1 || showBothBirds) snapshot.p1Pipes else snapshot.p2Pipes
      drawFlappyLane(
        snapshot = snapshot,
        pipes = pipes,
        showBothBirds = showBothBirds,
        focusP1 = focusP1,
        oppLabel = oppLabel,
        pal = pal,
        artStyle = artStyle,
        sprites = sprites,
      )
    }

    // Floating Top HUD Strip
    Row(
      modifier =
        Modifier
          .align(Alignment.TopCenter)
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(
        modifier =
          Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(hudLabel, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = accent)
        val hearts = buildString {
          repeat(hudLives.coerceAtLeast(0)) { append("♥") }
          repeat((maxLives - hudLives).coerceAtLeast(0)) { append("♡") }
        }
        Text(hearts, style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFFF43F5E))
      }

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "GATES $hudScore",
          style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
          color = pal.goldAccent,
          modifier =
            Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.58f))
              .border(1.dp, pal.goldAccent.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
              .padding(horizontal = 10.dp, vertical = 4.dp),
        )

        if (interactiveTapIsP1 != null) {
          RetroArtToggleChip(accent = pal.goldAccent)
          IconButton(
            onClick = onPauseClick,
            modifier =
              Modifier
                .size(36.dp)
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.56f))
                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                .testTag("${testTag}_pause"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(18.dp))
          }
        }
      }
    }

    // Subtle bottom prompt / Co-Op status callout
    val hintText =
      if (interactiveTapIsP1 == null) "CPU FLYING LIVE"
      else if (snapshot.isCoop) snapshot.bannerText
      else "TAP ANYWHERE TO FLAP"
    Text(
      text = hintText,
      style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
      color = Color.White,
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = 6.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(Color.Black.copy(alpha = 0.48f))
          .padding(horizontal = 10.dp, vertical = 3.dp),
    )
  }
}

private fun DrawScope.drawFlappyLane(
  snapshot: FlappySnapshot,
  pipes: List<PipeSnapshot>,
  showBothBirds: Boolean,
  focusP1: Boolean,
  oppLabel: String,
  pal: FlappyPaletteId,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val w = size.width
  val h = size.height
  val floorPx = h * FlappyEngine.FLOOR_Y

  // 1. Sky Gradient
  drawRect(
    brush = Brush.verticalGradient(listOf(pal.skyTop, pal.skyBot)),
    topLeft = Offset.Zero,
    size = Size(w, floorPx),
  )

  // 2. Parallax Clouds
  val cloudShift = (snapshot.scrollOffset * 0.35f) % 1f
  for (i in 0..3) {
    val cx = ((i * 0.32f - cloudShift + 2f) % 1.28f - 0.14f) * w
    val cy = h * (0.17f + (i % 2) * 0.14f)
    val r = min(w, h) * (0.065f + (i % 3) * 0.012f)
    drawCircle(pal.cloudTint, r, Offset(cx, cy))
    drawCircle(pal.cloudTint, r * 0.78f, Offset(cx - r * 0.85f, cy + r * 0.18f))
    drawCircle(pal.cloudTint, r * 0.82f, Offset(cx + r * 0.85f, cy + r * 0.15f))
  }

  // 3. Distant Hills Silhouette
  val hillShift = (snapshot.scrollOffset * 0.55f) % 1f
  for (i in 0..4) {
    val hx = ((i * 0.28f - hillShift + 2f) % 1.40f - 0.20f) * w
    drawOval(
      color = pal.groundTop.copy(alpha = 0.26f),
      topLeft = Offset(hx - w * 0.18f, floorPx - h * 0.14f),
      size = Size(w * 0.36f, h * 0.28f),
    )
  }

  // 4. Pipes & Color-Coded Co-Op Gaps
  for (pipe in pipes) {
    drawPipeColumn(pipe, w, h, floorPx, pal, oppLabel)
  }

  // 5. Scrolling Ground Strip
  drawRect(
    brush = Brush.verticalGradient(listOf(pal.groundTop, pal.groundBot)),
    topLeft = Offset(0f, floorPx),
    size = Size(w, h - floorPx),
  )
  val stripeW = w * 0.08f
  val stripeShift = (snapshot.scrollOffset * w) % stripeW
  var sx = -stripeShift
  while (sx < w + stripeW) {
    drawRect(
      color = Color.White.copy(alpha = 0.16f),
      topLeft = Offset(sx, floorPx),
      size = Size(stripeW * 0.45f, h * 0.025f),
    )
    sx += stripeW
  }
  drawLine(Color.Black.copy(alpha = 0.35f), Offset(0f, floorPx), Offset(w, floorPx), 3f)

  // 6. Birds
  if (showBothBirds) {
    val p1Phasing = isBirdPhasingPipe(snapshot.p1, pipes)
    val p2Phasing = isBirdPhasingPipe(snapshot.p2, pipes)
    drawFlappyBird(snapshot.p2, w, h, pal.p2Color, oppLabel, isPhasing = p2Phasing, artStyle = artStyle, sprites = sprites)
    drawFlappyBird(snapshot.p1, w, h, pal.p1Color, "P1", isPhasing = p1Phasing, artStyle = artStyle, sprites = sprites)
  } else {
    val b = if (focusP1) snapshot.p1 else snapshot.p2
    val col = if (focusP1) pal.p1Color else pal.p2Color
    val tag = if (focusP1) "P1" else oppLabel
    drawFlappyBird(b, w, h, col, tag, isPhasing = false, artStyle = artStyle, sprites = sprites)
  }
}

private fun isBirdPhasingPipe(bird: BirdSnapshot, pipes: List<PipeSnapshot>): Boolean {
  for (p in pipes) {
    val wrongSolo =
      (bird.isP1 && p.gateType == PipeGateType.P2_ONLY) ||
        (!bird.isP1 && p.gateType == PipeGateType.P1_ONLY)
    if (wrongSolo && bird.x + FlappyEngine.BIRD_RADIUS > p.x - 0.02f && bird.x - FlappyEngine.BIRD_RADIUS < p.x + p.width + 0.02f) {
      return true
    }
  }
  return false
}

private fun DrawScope.drawPipeColumn(
  pipe: PipeSnapshot,
  w: Float,
  h: Float,
  floorPx: Float,
  pal: FlappyPaletteId,
  oppLabel: String,
) {
  val left = pipe.x * w
  val pw = pipe.width * w
  val capOverhang = pw * 0.10f
  val capH = maxOf(10f, h * 0.032f)

  val (fillCol, hiCol, borderCol, alpha) =
    when (pipe.gateType) {
      PipeGateType.P1_ONLY -> QuadColor(pal.p1Color, Color.White, pal.p1Color, 0.56f)
      PipeGateType.P2_ONLY -> QuadColor(pal.p2Color, Color.White, pal.p2Color, 0.56f)
      PipeGateType.BOTH_SHARED -> QuadColor(pal.pipeFill, pal.goldAccent, pal.goldAccent, 0.96f)
      PipeGateType.SPLIT_DUAL, PipeGateType.COMPETITIVE -> QuadColor(pal.pipeFill, pal.pipeHighlight, pal.pipeBorder, 0.96f)
    }

  fun drawSegment(yTop: Float, yBot: Float, capAtTop: Boolean, capAtBot: Boolean, rimColor: Color? = null) {
    val segH = yBot - yTop
    if (segH <= 2f) return
    drawRect(fillCol.copy(alpha = alpha), Offset(left, yTop), Size(pw, segH))
    drawRect(hiCol.copy(alpha = 0.28f * alpha), Offset(left + pw * 0.14f, yTop), Size(pw * 0.22f, segH))
    drawRect(borderCol.copy(alpha = alpha), Offset(left, yTop), Size(pw, segH), style = Stroke(width = 2.4f))

    val flangeColor = rimColor ?: fillCol
    if (capAtBot && segH >= capH) {
      drawRoundRect(
        color = flangeColor.copy(alpha = minOf(1f, alpha + 0.15f)),
        topLeft = Offset(left - capOverhang, yBot - capH),
        size = Size(pw + capOverhang * 2f, capH),
        cornerRadius = CornerRadius(5f, 5f),
      )
      drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(left - capOverhang, yBot - capH),
        size = Size(pw + capOverhang * 2f, capH),
        cornerRadius = CornerRadius(5f, 5f),
        style = Stroke(width = 2f),
      )
    }
    if (capAtTop && segH >= capH) {
      drawRoundRect(
        color = flangeColor.copy(alpha = minOf(1f, alpha + 0.15f)),
        topLeft = Offset(left - capOverhang, yTop),
        size = Size(pw + capOverhang * 2f, capH),
        cornerRadius = CornerRadius(5f, 5f),
      )
      drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(left - capOverhang, yTop),
        size = Size(pw + capOverhang * 2f, capH),
        cornerRadius = CornerRadius(5f, 5f),
        style = Stroke(width = 2f),
      )
    }
  }

  fun drawGapGuide(gapTopPx: Float, gapBotPx: Float, tag: String, accentColor: Color) {
    // Subtle glowing laser gate frame inside the opening
    drawRect(
      color = accentColor.copy(alpha = 0.16f),
      topLeft = Offset(left + 2f, gapTopPx),
      size = Size(pw - 4f, (gapBotPx - gapTopPx).coerceAtLeast(2f)),
    )
    drawLine(accentColor.copy(alpha = 0.85f), Offset(left, gapTopPx), Offset(left + pw, gapTopPx), 3.5f)
    drawLine(accentColor.copy(alpha = 0.85f), Offset(left, gapBotPx), Offset(left + pw, gapBotPx), 3.5f)

    if (tag.isNotEmpty()) {
      val cy = (gapTopPx + gapBotPx) * 0.5f
      val paint = FlappyPaints.gateTag
      paint.textSize = min(w, h) * 0.044f
      paint.color = Color.Black.copy(alpha = 0.75f).toArgb()
      drawContext.canvas.nativeCanvas.drawText(tag, left + pw * 0.5f + 1.5f, cy + paint.textSize * 0.36f + 1.5f, paint)
      paint.color = Color.White.toArgb()
      drawContext.canvas.nativeCanvas.drawText(tag, left + pw * 0.5f, cy + paint.textSize * 0.36f, paint)
    }
  }

  if (pipe.gateType == PipeGateType.SPLIT_DUAL) {
    // Two distinct gaps: sort upper vs lower
    val p1Top = (pipe.p1GapCenterY - pipe.p1GapHalfH) * h
    val p1Bot = (pipe.p1GapCenterY + pipe.p1GapHalfH) * h
    val p2Top = (pipe.p2GapCenterY - pipe.p2GapHalfH) * h
    val p2Bot = (pipe.p2GapCenterY + pipe.p2GapHalfH) * h

    val p1IsUpper = pipe.p1GapCenterY < pipe.p2GapCenterY
    val upperTop = if (p1IsUpper) p1Top else p2Top
    val upperBot = if (p1IsUpper) p1Bot else p2Bot
    val upperCol = if (p1IsUpper) pal.p1Color else pal.p2Color
    val upperTag = if (p1IsUpper) "P1" else oppLabel

    val lowerTop = if (p1IsUpper) p2Top else p1Top
    val lowerBot = if (p1IsUpper) p2Bot else p1Bot
    val lowerCol = if (p1IsUpper) pal.p2Color else pal.p1Color
    val lowerTag = if (p1IsUpper) oppLabel else "P1"

    drawSegment(0f, upperTop, capAtTop = false, capAtBot = true, rimColor = upperCol)
    drawSegment(upperBot, lowerTop, capAtTop = true, capAtBot = true, rimColor = pal.pipeFill)
    drawSegment(lowerBot, floorPx, capAtTop = true, capAtBot = false, rimColor = lowerCol)

    drawGapGuide(upperTop, upperBot, upperTag, upperCol)
    drawGapGuide(lowerTop, lowerBot, lowerTag, lowerCol)
  } else {
    val gapTop = (pipe.p1GapCenterY - pipe.p1GapHalfH) * h
    val gapBot = (pipe.p1GapCenterY + pipe.p1GapHalfH) * h
    val rimCol =
      when (pipe.gateType) {
        PipeGateType.P1_ONLY -> pal.p1Color
        PipeGateType.P2_ONLY -> pal.p2Color
        PipeGateType.BOTH_SHARED -> pal.goldAccent
        else -> null
      }
    drawSegment(0f, gapTop, capAtTop = false, capAtBot = true, rimColor = rimCol)
    drawSegment(gapBot, floorPx, capAtTop = true, capAtBot = false, rimColor = rimCol)

    when (pipe.gateType) {
      PipeGateType.P1_ONLY -> drawGapGuide(gapTop, gapBot, "P1", pal.p1Color)
      PipeGateType.P2_ONLY -> drawGapGuide(gapTop, gapBot, oppLabel, pal.p2Color)
      PipeGateType.BOTH_SHARED -> drawGapGuide(gapTop, gapBot, "BOTH", pal.goldAccent)
      else -> Unit
    }
  }
}

private data class QuadColor(
  val fill: Color,
  val hi: Color,
  val border: Color,
  val alpha: Float,
)

private fun DrawScope.drawFlappyBird(
  bird: BirdSnapshot,
  w: Float,
  h: Float,
  color: Color,
  tag: String,
  isPhasing: Boolean,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val cx = bird.x * w
  val cy = bird.y * h
  val r = min(w, h) * 0.044f
  val blinkHide = bird.invulnSec > 0.05f && ((bird.invulnSec * 16f).toInt() and 1) == 1
  val alpha =
    when {
      !bird.alive -> 0.26f
      blinkHide -> 0.35f
      isPhasing -> 0.55f
      else -> 1f
    }

  val tiltDeg = (bird.vy * 42f).coerceIn(-28f, 52f)
  val wingOffset = sin(bird.wingPhase) * r * 0.42f

  // Soft phasing ring when harmlessly passing through partner's solo gate
  if (isPhasing) {
    drawCircle(
      color = Color.White.copy(alpha = 0.55f),
      radius = r * 1.45f,
      center = Offset(cx, cy),
      style = Stroke(width = 2.5f),
    )
  }

  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val birdAnim = sprites.bird(artStyle, bird.isP1)
    // Snap wings DOWN during active flap impulse (upward velocity) or rapid cycle!
    val wingsDown = bird.vy < -0.10f || sin(bird.wingPhase * 2.2f) > 0f
    drawAnimatedBirdSprite(
      animSet = birdAnim,
      center = Offset(cx, cy),
      spriteSize = r * 3.15f,
      flapPhase = bird.wingPhase * 2.2f,
      wingsDownOverride = wingsDown,
      pitchDegrees = tiltDeg,
      facingLeft = false,
      alpha = alpha,
    )
    val paint = FlappyPaints.gateTag
    paint.textSize = r * 0.88f
    paint.color = Color.Black.copy(alpha = 0.72f * alpha).toArgb()
    drawContext.canvas.nativeCanvas.drawText(tag, cx + 1f, cy - r * 1.35f + 1f, paint)
    paint.color = Color.White.copy(alpha = alpha).toArgb()
    drawContext.canvas.nativeCanvas.drawText(tag, cx, cy - r * 1.35f, paint)
    return
  }

  rotate(degrees = tiltDeg, pivot = Offset(cx, cy)) {
    // Tail feathers
    val tail =
      Path().apply {
        moveTo(cx - r * 0.85f, cy)
        lineTo(cx - r * 1.48f, cy - r * 0.42f)
        lineTo(cx - r * 1.32f, cy + r * 0.35f)
        close()
      }
    drawPath(tail, color = color.copy(alpha = alpha * 0.85f))

    // Main body oval
    drawOval(
      color = color.copy(alpha = alpha),
      topLeft = Offset(cx - r * 1.05f, cy - r * 0.86f),
      size = Size(r * 2.10f, r * 1.72f),
    )
    // Belly highlight
    drawOval(
      color = Color.White.copy(alpha = 0.34f * alpha),
      topLeft = Offset(cx - r * 0.60f, cy + r * 0.04f),
      size = Size(r * 1.20f, r * 0.66f),
    )
    // Outline
    drawOval(
      color = Color.Black.copy(alpha = 0.55f * alpha),
      topLeft = Offset(cx - r * 1.05f, cy - r * 0.86f),
      size = Size(r * 2.10f, r * 1.72f),
      style = Stroke(width = 2.2f),
    )

    // Beak
    val beak =
      Path().apply {
        moveTo(cx + r * 0.88f, cy - r * 0.16f)
        lineTo(cx + r * 1.56f, cy + r * 0.08f)
        lineTo(cx + r * 0.88f, cy + r * 0.34f)
        close()
      }
    drawPath(beak, color = Color(0xFFF97316).copy(alpha = alpha))
    drawPath(beak, color = Color.Black.copy(alpha = 0.5f * alpha), style = Stroke(width = 1.6f))

    // Eye
    drawCircle(Color.White.copy(alpha = alpha), r * 0.34f, Offset(cx + r * 0.38f, cy - r * 0.24f))
    drawCircle(Color(0xFF0F172A).copy(alpha = alpha), r * 0.16f, Offset(cx + r * 0.48f, cy - r * 0.24f))

    // Animated Wing
    drawOval(
      color = Color.White.copy(alpha = 0.88f * alpha),
      topLeft = Offset(cx - r * 0.52f, cy - r * 0.10f + wingOffset),
      size = Size(r * 0.92f, r * 0.52f),
    )
    drawOval(
      color = Color.Black.copy(alpha = 0.42f * alpha),
      topLeft = Offset(cx - r * 0.52f, cy - r * 0.10f + wingOffset),
      size = Size(r * 0.92f, r * 0.52f),
      style = Stroke(width = 1.6f),
    )
  }

  // Player badge above bird
  val paint = FlappyPaints.gateTag
  paint.textSize = r * 0.88f
  paint.color = Color.Black.copy(alpha = 0.72f * alpha).toArgb()
  drawContext.canvas.nativeCanvas.drawText(tag, cx + 1f, cy - r * 1.15f + 1f, paint)
  paint.color = Color.White.copy(alpha = alpha).toArgb()
  drawContext.canvas.nativeCanvas.drawText(tag, cx, cy - r * 1.15f, paint)
}
