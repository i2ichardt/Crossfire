package com.example.ui.bossbarrage

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bossbarrage.BossBarrageEngine
import com.example.bossbarrage.BossBarrageSnapshot
import com.example.bossbarrage.BossChamberSnapshot
import com.example.bossbarrage.BossFighterSnapshot
import com.example.bossbarrage.BossProjectileKind
import com.example.model.BossArenaVariant
import com.example.model.BossBarragePaletteId
import com.example.model.BossBarrageSettings
import com.example.model.GameMode
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.PbrMaterialSet
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BossBarrageArenaScreen(
  settings: BossBarrageSettings,
  snapshot: BossBarrageSnapshot,
  onMoveInput: (isP1: Boolean, moveAxis: Float) -> Unit,
  onDirectTargetX: (isP1: Boolean, targetX: Float?) -> Unit,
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
        .background(Brush.verticalGradient(listOf(pal.arenaTop, pal.arenaBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top Control Deck (P2 in 2P Local rotated 180° for face-to-face play, or CPU status bar in 1P)
      FighterControlDeck(
        label = oppLabel,
        lives = snapshot.p2Lives,
        maxLives = settings.startingLives,
        score = snapshot.p2Score,
        accent = pal.p2Color,
        palette = pal,
        isInteractive = isTwoPlayer,
        rotated180 = isTwoPlayer,
        showPause = isTwoPlayer,
        onPauseClick = onPauseClick,
        onMoveAxis = { axis -> onMoveInput(false, axis) },
        onSlideX = { tx -> onDirectTargetX(false, tx) },
        testTagPrefix = "boss_p2",
      )

      if (snapshot.variant == BossArenaVariant.TWIN_CHAMBERS && snapshot.rivalChamber != null) {
        // Split Twin Boss Chambers
        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .graphicsLayer { if (isTwoPlayer) rotationZ = 180f }
              .clip(RoundedCornerShape(16.dp))
              .border(2.dp, pal.p2Color.copy(alpha = 0.65f), RoundedCornerShape(16.dp)),
        ) {
          Canvas(modifier = Modifier.fillMaxSize().testTag("boss_p2_chamber")) {
            drawChamber(snapshot.rivalChamber, pal, pbr, artStyle, sprites, showP1 = false, showP2 = true, centralBoss = false, time = snapshot.elapsedSec)
          }
        }

        BossStatusDivider(snapshot, pal, onPauseClick)

        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .border(2.dp, pal.p1Color.copy(alpha = 0.65f), RoundedCornerShape(16.dp)),
        ) {
          Canvas(modifier = Modifier.fillMaxSize().testTag("boss_p1_chamber")) {
            drawChamber(snapshot.primaryChamber, pal, pbr, artStyle, sprites, showP1 = true, showP2 = false, centralBoss = false, time = snapshot.elapsedSec)
          }
        }
      } else {
        // Shared Central Boss Arena
        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .border(2.dp, pal.bossCore.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
        ) {
          Canvas(modifier = Modifier.fillMaxSize().testTag("boss_shared_arena")) {
            drawChamber(snapshot.primaryChamber, pal, pbr, artStyle, sprites, showP1 = true, showP2 = true, centralBoss = true, time = snapshot.elapsedSec)
          }

          Row(
            modifier =
              Modifier
                .align(Alignment.CenterStart)
                .padding(start = 12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.58f))
                .border(1.dp, pal.bossCore.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "WAVE ${snapshot.waveNumber}",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = pal.bossCore,
            )
            Text(
              text = snapshot.activePatternLabel,
              style = MonoTabularStyle.copy(fontSize = 9.sp),
              color = Color.White.copy(alpha = 0.85f),
            )
          }

          Row(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            RetroArtToggleChip(accent = pal.bossCore)
            Text(
              text = "${snapshot.elapsedSec.toInt()}s",
              style = ScoreboardDisplayStyle.copy(fontSize = 13.sp),
              color = pal.bossCore,
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color.Black.copy(alpha = 0.58f))
                  .padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }

      // Bottom Control Deck (P1)
      FighterControlDeck(
        label = "P1",
        lives = snapshot.p1Lives,
        maxLives = settings.startingLives,
        score = snapshot.p1Score,
        accent = pal.p1Color,
        palette = pal,
        isInteractive = true,
        rotated180 = false,
        showPause = true,
        onPauseClick = onPauseClick,
        onMoveAxis = { axis -> onMoveInput(true, axis) },
        onSlideX = { tx -> onDirectTargetX(true, tx) },
        testTagPrefix = "boss_p1",
      )
    }
  }
}

@Composable
private fun BossStatusDivider(
  snapshot: BossBarrageSnapshot,
  pal: BossBarragePaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.68f))
        .border(1.5.dp, pal.bossCore.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      "WAVE ${snapshot.waveNumber} · ${snapshot.activePatternLabel}",
      style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
      color = pal.bossCore,
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      RetroArtToggleChip(accent = pal.bossCore)
      Text("${snapshot.elapsedSec.toInt()}s", style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = Color.White)
      IconButton(onClick = onPauseClick, modifier = Modifier.minimumInteractiveComponentSize().size(36.dp).testTag("boss_divider_pause_btn")) {
        Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
      }
    }
  }
}

@Composable
private fun FighterControlDeck(
  label: String,
  lives: Int,
  maxLives: Int,
  score: Int,
  accent: Color,
  palette: BossBarragePaletteId,
  isInteractive: Boolean,
  rotated180: Boolean,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  onMoveAxis: (Float) -> Unit,
  onSlideX: (Float?) -> Unit,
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
        .padding(horizontal = 10.dp, vertical = 6.dp),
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
          repeat(lives.coerceAtLeast(0)) { append("♥ ") }
          repeat((maxLives - lives).coerceAtLeast(0)) { append("♡ ") }
        }.trim()
        Text(hearts, style = MonoTabularStyle.copy(fontSize = 13.sp), color = palette.laserColor)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("$score PTS", style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = Color.White)
        if (showPause) {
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
      Row(
        modifier = Modifier.fillMaxWidth().height(54.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Left Hold Button
        HoldStepButton(
          isLeft = true,
          accent = accent,
          onHoldChange = { held -> onMoveAxis(if (held) -1f else 0f) },
          modifier = Modifier.width(74.dp).fillMaxHeight().testTag("${testTagPrefix}_left_btn"),
        )

        // Slide / Hold Horizontal Dodge Track
        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.48f))
              .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
              .testTag("${testTagPrefix}_slide_track")
              .pointerInput(rotated180) {
                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  val firstFrac = (down.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                  onSlideX(BossBarrageEngine.MIN_X + firstFrac * (BossBarrageEngine.MAX_X - BossBarrageEngine.MIN_X))
                  while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) break
                    val frac = (ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onSlideX(BossBarrageEngine.MIN_X + frac * (BossBarrageEngine.MAX_X - BossBarrageEngine.MIN_X))
                  }
                  onSlideX(null)
                }
              },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            "SLIDE OR HOLD ◀ ▶ TO DODGE",
            style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = accent.copy(alpha = 0.85f),
          )
        }

        // Right Hold Button
        HoldStepButton(
          isLeft = false,
          accent = accent,
          onHoldChange = { held -> onMoveAxis(if (held) 1f else 0f) },
          modifier = Modifier.width(74.dp).fillMaxHeight().testTag("${testTagPrefix}_right_btn"),
        )
      }
    } else {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.38f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          "CPU RIVAL AUTO-DODGING",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = accent.copy(alpha = 0.85f),
        )
      }
    }
  }
}

@Composable
private fun HoldStepButton(
  isLeft: Boolean,
  accent: Color,
  onHoldChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.22f))
        .border(1.5.dp, accent, RoundedCornerShape(12.dp))
        .pointerInput(isLeft) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            onHoldChange(true)
            while (true) {
              val ev = awaitPointerEvent()
              val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
              if (!ch.pressed) break
            }
            onHoldChange(false)
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = if (isLeft) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = if (isLeft) "Move Left" else "Move Right",
      tint = accent,
      modifier = Modifier.size(30.dp),
    )
  }
}

private fun DrawScope.drawChamber(
  chamber: BossChamberSnapshot,
  pal: BossBarragePaletteId,
  pbr: PbrMaterialSet,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  showP1: Boolean,
  showP2: Boolean,
  centralBoss: Boolean,
  time: Float,
) {
  val w = size.width
  val h = size.height

  // PBR Metallic Floor
  drawPbrTiledSurface(
    materials = pbr,
    kind = PbrMaterialKind.METAL,
    tintColor = pal.arenaTop,
    tintAlpha = 0.68f,
    keyLightStrength = 0.20f,
    aoVignetteStrength = 0.42f,
  )

  // Subtle tactical dodge lane lines
  val gridStep = 5
  for (i in 1 until gridStep) {
    val gx = w * (BossBarrageEngine.MIN_X + (BossBarrageEngine.MAX_X - BossBarrageEngine.MIN_X) * (i / gridStep.toFloat()))
    drawLine(Color.White.copy(alpha = 0.05f), Offset(gx, 0f), Offset(gx, h), 1.5f)
  }
  if (centralBoss) {
    drawLine(pal.bossCore.copy(alpha = 0.16f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 2.5f)
  }

  // Left & Right Beveled Titanium Side Rails
  val railW = w * BossBarrageEngine.MIN_X
  drawPbrBeveledBlock(
    materials = pbr,
    kind = PbrMaterialKind.METAL,
    tintColor = pal.railColor,
    tintAlpha = 0.72f,
    topLeft = Offset(0f, 0f),
    rectSize = Size(railW, h),
    cornerRadius = 0f,
  )
  drawPbrBeveledBlock(
    materials = pbr,
    kind = PbrMaterialKind.METAL,
    tintColor = pal.railColor,
    tintAlpha = 0.72f,
    topLeft = Offset(w - railW, 0f),
    rectSize = Size(railW, h),
    cornerRadius = 0f,
  )

  // Telegraph & Active Orbital Lasers
  for (l in chamber.lasers) {
    val lx = l.x * w
    val y0 = l.yStart * h
    val y1 = l.yEnd * h
    val hw = l.halfWidth * w
    if (!l.isActive) {
      val pulse = 0.25f + 0.45f * l.warningProgress
      drawRect(
        color = pal.laserColor.copy(alpha = pulse * 0.28f),
        topLeft = Offset(lx - hw, y0),
        size = Size(hw * 2f, y1 - y0),
      )
      drawLine(
        color = pal.laserColor.copy(alpha = 0.85f),
        start = Offset(lx, y0),
        end = Offset(lx, y1),
        strokeWidth = 3f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), phase = time * 80f),
      )
    } else {
      drawRect(
        color = pal.laserColor.copy(alpha = 0.45f),
        topLeft = Offset(lx - hw * 1.35f, y0),
        size = Size(hw * 2.7f, y1 - y0),
      )
      drawRect(
        color = pal.laserColor,
        topLeft = Offset(lx - hw, y0),
        size = Size(hw * 2f, y1 - y0),
      )
      drawRect(
        color = Color.White.copy(alpha = 0.88f),
        topLeft = Offset(lx - hw * 0.36f, y0),
        size = Size(hw * 0.72f, y1 - y0),
      )
    }
  }

  // Boss Mech Chassis + Energy Core (or Animated 8-bit/16-bit Alien Mothership Sprite)
  val bx = chamber.bossX * w
  val by = chamber.bossY * h
  val bossW = w * 0.20f
  val bossH = h * (if (centralBoss) 0.085f else 0.12f)
  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    val pulseScale = 1f + 0.08f * sin(time * 7f) + chamber.bossCharge * 0.14f
    val alienSize = maxOf(bossW, bossH) * 1.18f * pulseScale
    val flipX = if (((time * 3.5f).toInt() % 2) == 0) 1f else -1f
    drawCircle(pal.bossCore.copy(alpha = 0.24f + chamber.bossCharge * 0.30f), alienSize * 0.56f, Offset(bx, by))
    drawCrispSpriteCentered(
      bitmap = sprites.alien(artStyle),
      center = Offset(bx, by),
      widthPx = alienSize,
      heightPx = alienSize,
      scaleX = flipX,
      rotationDegrees = sin(time * 2.5f) * 6f,
    )
  } else {
    drawPbrBeveledBlock(
      materials = pbr,
      kind = PbrMaterialKind.METAL,
      tintColor = pal.bossArmor,
      tintAlpha = 0.72f,
      topLeft = Offset(bx - bossW * 0.5f, by - bossH * 0.5f),
      rectSize = Size(bossW, bossH),
      cornerRadius = 18f,
      bevelHighlight = pal.bossCore.copy(alpha = 0.55f),
    )
    // Wing cannons
    val cannonR = w * 0.022f
    drawPbrSphere(Offset(bx - bossW * 0.42f, by), cannonR, pal.laserColor, metallic = true)
    drawPbrSphere(Offset(bx + bossW * 0.42f, by), cannonR, pal.laserColor, metallic = true)
    // Pulsing Boss Reactor Core
    val coreR = w * (0.036f + chamber.bossCharge * 0.010f)
    drawCircle(pal.bossCore.copy(alpha = 0.24f + chamber.bossCharge * 0.28f), coreR * 1.65f, Offset(bx, by))
    drawPbrSphere(Offset(bx, by), coreR, pal.bossCore, metallic = true)
  }

  // Projectiles
  for (p in chamber.projectiles) {
    val px = p.x * w
    val py = p.y * h
    val pr = p.radius * w
    val col =
      when (p.kind) {
        BossProjectileKind.PLASMA_ORB -> pal.orbColor
        BossProjectileKind.AIMED_BOLT -> pal.laserColor
        BossProjectileKind.RICOCHET_METEOR -> pal.meteorColor
        BossProjectileKind.CURTAIN_ORB -> pal.bossCore
      }
    drawCircle(col.copy(alpha = 0.26f), pr * 1.48f, Offset(px, py))
    drawPbrSphere(Offset(px, py), pr, col, metallic = p.kind == BossProjectileKind.RICOCHET_METEOR)
    drawCircle(Color.White.copy(alpha = 0.72f), pr * 0.34f, Offset(px, py))
  }

  // Graze & Hit Sparks
  for (sp in chamber.sparks) {
    val sx = sp.x * w
    val sy = sp.y * h
    val alpha = (1f - sp.lifeProgress).coerceIn(0f, 1f)
    val rad = w * (if (sp.isHit) 0.065f else 0.032f) * (0.4f + sp.lifeProgress)
    val col = if (sp.isHit) pal.laserColor else pal.bossCore
    drawCircle(col.copy(alpha = alpha * 0.65f), rad, Offset(sx, sy), style = Stroke(width = 4f))
  }

  // Player Characters
  if (showP1) {
    chamber.p1?.let { drawFighterCharacter(it, pal.p1Color, facingUp = true, w = w, h = h, time = time, artStyle = artStyle, sprites = sprites, isP1 = true) }
  }
  if (showP2) {
    chamber.p2?.let { drawFighterCharacter(it, pal.p2Color, facingUp = !centralBoss, w = w, h = h, time = time, artStyle = artStyle, sprites = sprites, isP1 = false) }
  }
}

private fun DrawScope.drawFighterCharacter(
  fighter: BossFighterSnapshot,
  accent: Color,
  facingUp: Boolean,
  w: Float,
  h: Float,
  time: Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  isP1: Boolean,
) {
  if (!fighter.alive) return
  val fx = fighter.x * w
  val fy = fighter.y * h
  val r = BossBarrageEngine.PLAYER_VISUAL_RADIUS * w
  val blinkHide = fighter.invulnSec > 0f && ((time * 18f).toInt() % 2 == 0)
  if (blinkHide) {
    drawCircle(accent.copy(alpha = 0.35f), r * 1.35f, Offset(fx, fy), style = Stroke(width = 3f))
    return
  }

  // Dodge thruster trail
  if (kotlin.math.abs(fighter.moveAxis) > 0.1f) {
    val dir = -fighter.moveAxis
    drawCircle(accent.copy(alpha = 0.24f), r * 0.78f, Offset(fx + dir * r * 0.75f, fy))
    drawCircle(accent.copy(alpha = 0.12f), r * 0.56f, Offset(fx + dir * r * 1.35f, fy))
  }

  val dirY = if (facingUp) -1f else 1f
  if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
    // Flickering pixel thruster flame behind ship
    val thrustLen = r * (0.65f + 0.32f * sin(time * 36f))
    drawCircle(
      color = Color(0xFFFACC15).copy(alpha = 0.85f),
      radius = r * 0.32f,
      center = Offset(fx, fy - dirY * (r * 0.92f + thrustLen * 0.25f)),
    )
    drawCrispSpriteCentered(
      bitmap = sprites.ship(artStyle, isP1),
      center = Offset(fx, fy),
      widthPx = r * 2.65f,
      heightPx = r * 2.65f,
      rotationDegrees = (if (facingUp) 0f else 180f) + fighter.moveAxis * 12f,
    )
    drawCircle(Color.White, BossBarrageEngine.PLAYER_HITBOX_RADIUS * w * 0.85f, Offset(fx, fy))
  } else {
    // Outer Fighter Chevron/Armor Shield
    val shipPath =
      Path().apply {
        moveTo(fx, fy + dirY * r * 1.12f)
        lineTo(fx + r * 0.96f, fy - dirY * r * 0.72f)
        lineTo(fx, fy - dirY * r * 0.34f)
        lineTo(fx - r * 0.96f, fy - dirY * r * 0.72f)
        close()
      }
    drawPath(shipPath, color = accent.copy(alpha = 0.85f))
    drawPath(shipPath, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 2.4f, cap = StrokeCap.Round))

    // Inner 3D PBR Sphere Pilot + Exact Glowing Bullet-Hell Hitbox Core
    drawPbrSphere(Offset(fx, fy), r * 0.54f, accent, metallic = true, showShadow = false)
    drawCircle(Color.White, BossBarrageEngine.PLAYER_HITBOX_RADIUS * w * 0.85f, Offset(fx, fy))
  }
}
