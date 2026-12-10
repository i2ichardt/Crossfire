package com.example.ui.memorymatch

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.memorymatch.MemoryCardSnapshot
import com.example.memorymatch.MemoryMatchSnapshot
import com.example.memorymatch.MemorySymbol
import com.example.model.GameMode
import com.example.model.MemoryMatchSettings
import com.example.model.MemoryMatchVariant
import com.example.model.MemoryPaletteId
import com.example.model.MemoryTurnMode
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.PbrMaterialSet
import com.example.ui.textures.drawPbrPlayingCard
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MemoryMatchArenaScreen(
  settings: MemoryMatchSettings,
  snapshot: MemoryMatchSnapshot,
  onTapCard: (Int) -> Unit,
  onToggleTurnMode: (MemoryTurnMode) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"
  val shouldFlipForP2 = isTwoPlayer && settings.turnMode == MemoryTurnMode.ROTATE_TO_FACE && !snapshot.activePlayerIsP1

  val animatedRotation by animateFloatAsState(
    targetValue = if (shouldFlipForP2) 180f else 0f,
    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
    label = "memoryDeckRotation",
  )

  val activeColor = if (snapshot.activePlayerIsP1) pal.p1Color else pal.p2Color
  val pbr = rememberPbrMaterials()
  val canTap =
    snapshot.peekRemainingSec <= 0f &&
      !snapshot.mismatchLockActive &&
      snapshot.winnerIsP1 == null &&
      !snapshot.matchEndedTie &&
      (snapshot.activePlayerIsP1 || isTwoPlayer)

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 580.dp)
          .graphicsLayer { rotationZ = animatedRotation }
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // TOP STATUS & SCORE HEADER
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.50f))
            .border(1.5.dp, activeColor.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          val banner =
            if (snapshot.peekRemainingSec > 0f) {
              "MEMORIZE! ${String.format("%.1f", snapshot.peekRemainingSec)}s"
            } else {
              snapshot.statusBanner
            }
          Text(
            banner,
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = pal.goldAccent,
            maxLines = 1,
          )
          val scoreLine =
            if (settings.variant == MemoryMatchVariant.COMBO_POINTS) {
              "P1 ${snapshot.p1Score} PTS  ·  $oppLabel ${snapshot.p2Score} PTS  ·  ${snapshot.pairsRemaining} LEFT"
            } else {
              "P1 ${snapshot.p1Pairs}  ·  $oppLabel ${snapshot.p2Pairs}  ·  ${snapshot.pairsRemaining} PAIRS LEFT"
            }
          Text(
            scoreLine,
            style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
            color = Color.White,
            maxLines = 1,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          if (isTwoPlayer) {
            Row(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(10.dp))
                  .background(pal.goldAccent.copy(alpha = 0.16f))
                  .border(1.dp, pal.goldAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                  .clickable {
                    val next =
                      if (settings.turnMode == MemoryTurnMode.ROTATE_TO_FACE) MemoryTurnMode.PASS_AND_PLAY
                      else MemoryTurnMode.ROTATE_TO_FACE
                    onToggleTurnMode(next)
                  }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
                  .testTag("mem_turn_mode_toggle"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Filled.ScreenRotation, contentDescription = "Toggle Turn Rotation", tint = pal.goldAccent, modifier = Modifier.size(14.dp))
              Text(
                if (settings.turnMode == MemoryTurnMode.ROTATE_TO_FACE) "ROTATE" else "PASS",
                style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = pal.goldAccent,
              )
            }
          }
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("mem_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Memory Match", tint = Color.White)
          }
        }
      }

      // CARD GRID ON LUXURY PBR FELT MAT
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(2.dp, pal.goldAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .testTag("mem_card_grid"),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.FELT,
            tintColor = pal.bgTop,
            tintAlpha = 0.50f,
            cornerRadius = 18f,
            keyLightStrength = 0.22f,
            aoVignetteStrength = 0.40f,
          )
        }
        Column(
          modifier = Modifier.fillMaxSize().padding(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val cols = snapshot.cols
          val rows = snapshot.rows
          for (r in 0 until rows) {
            Row(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              for (c in 0 until cols) {
                val idx = r * cols + c
                val card = snapshot.cards.getOrNull(idx)
                if (card != null) {
                  MemoryCardTile(
                    card = card,
                    palette = pal,
                    pbr = pbr,
                    enabled = canTap && !card.faceUp && !card.matched,
                    isKidsTier = snapshot.tier.cols == 3,
                    onClick = { onTapCard(card.index) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                  )
                } else {
                  Spacer(Modifier.weight(1f).fillMaxHeight())
                }
              }
            }
          }
        }
      }

      // BOTTOM FOOTER BAR
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          "${snapshot.tier.displayName.uppercase()} · ${snapshot.tier.ageLabel}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = pal.goldAccent,
        )
        val streakText =
          when {
            snapshot.activePlayerIsP1 && snapshot.p1Streak >= 2 -> "P1 ${snapshot.p1Streak}x STREAK!"
            !snapshot.activePlayerIsP1 && snapshot.p2Streak >= 2 -> "$oppLabel ${snapshot.p2Streak}x STREAK!"
            else -> if (snapshot.activePlayerIsP1) "PLAYER 1 TURN" else "$oppLabel TURN"
          }
        Text(
          streakText,
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = activeColor,
        )
      }
    }
  }
}

@Composable
private fun MemoryCardTile(
  card: MemoryCardSnapshot,
  palette: MemoryPaletteId,
  pbr: PbrMaterialSet,
  enabled: Boolean,
  isKidsTier: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ownerColor =
    when (card.matchedByP1) {
      true -> palette.p1Color
      false -> palette.p2Color
      null -> palette.goldAccent
    }
  val borderColor =
    when {
      card.matched -> ownerColor
      card.faceUp -> palette.goldAccent
      else -> palette.cardBackBorder.copy(alpha = 0.72f)
    }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .testTag("mem_card_${card.index}"),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val shown = card.faceUp || card.matched
      drawPbrPlayingCard(
        topLeft = Offset.Zero,
        rectSize = size,
        cornerRadius = 14.dp.toPx(),
        isFaceUp = shown,
        faceTint = if (card.matched) palette.cardFace.copy(alpha = 0.92f) else palette.cardFace,
        backTint = palette.cardBack,
        borderAccent = borderColor,
        borderWidth = if (shown) 3.dp.toPx() else 2.dp.toPx(),
        shadowOffset = Offset.Zero,
      )
      if (!shown) {
        drawPbrTiledSurface(
          materials = pbr,
          kind = PbrMaterialKind.WOOD,
          tintColor = palette.cardBack,
          tintAlpha = 0.78f,
          cornerRadius = 14.dp.toPx(),
          keyLightStrength = 0.14f,
          aoVignetteStrength = 0.28f,
        )
      }
    }
    if (card.faceUp || card.matched) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().padding(4.dp),
      ) {
        MemorySymbolCanvas(
          symbol = card.symbol,
          modifier = Modifier.weight(1f).fillMaxWidth().padding(if (isKidsTier) 10.dp else 6.dp),
        )
        if (isKidsTier || card.symbol.isVariantTwin) {
          Text(
            card.symbol.label.uppercase(),
            style = MonoTabularStyle.copy(fontSize = if (isKidsTier) 10.sp else 8.sp, fontWeight = FontWeight.Bold),
            color = Color(0xFF1E293B),
            maxLines = 1,
          )
        }
      }
    } else {
      Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        val c = center
        val r = size.minDimension * 0.28f
        drawCircle(palette.cardBackBorder.copy(alpha = 0.25f), r * 1.15f, c, style = Stroke(3f))
        val diamond = Path().apply {
          moveTo(c.x, c.y - r)
          lineTo(c.x + r * 0.72f, c.y)
          lineTo(c.x, c.y + r)
          lineTo(c.x - r * 0.72f, c.y)
          close()
        }
        drawPath(diamond, palette.cardBackBorder.copy(alpha = 0.55f), style = Stroke(3f, join = StrokeJoin.Round))
        drawCircle(palette.cardBackBorder.copy(alpha = 0.65f), r * 0.22f, c)
      }
    }
  }
}

@Composable
private fun MemorySymbolCanvas(
  symbol: MemorySymbol,
  modifier: Modifier = Modifier,
) {
  val col = Color(symbol.colorHex)
  Canvas(modifier = modifier) {
    val c = center
    val r = size.minDimension * 0.40f
    when (symbol) {
      MemorySymbol.STAR, MemorySymbol.STAR_RING -> {
        val star = Path()
        for (i in 0 until 10) {
          val rad = if (i % 2 == 0) r else r * 0.44f
          val ang = -PI / 2.0 + i * PI / 5.0
          val px = c.x + cos(ang).toFloat() * rad
          val py = c.y + sin(ang).toFloat() * rad
          if (i == 0) star.moveTo(px, py) else star.lineTo(px, py)
        }
        star.close()
        drawPath(star, col)
        drawPath(star, Color(0xFF1E293B), style = Stroke(3f, join = StrokeJoin.Round))
        if (symbol.isVariantTwin) {
          drawCircle(Color(0xFF0F172A), r * 1.10f, c, style = Stroke(4f))
          drawCircle(Color.White, r * 0.24f, c)
        }
      }
      MemorySymbol.HEART, MemorySymbol.HEART_TWIN -> {
        val heart = Path().apply {
          moveTo(c.x, c.y + r * 0.85f)
          cubicTo(c.x - r * 1.25f, c.y + r * 0.15f, c.x - r * 0.95f, c.y - r * 0.95f, c.x, c.y - r * 0.30f)
          cubicTo(c.x + r * 0.95f, c.y - r * 0.95f, c.x + r * 1.25f, c.y + r * 0.15f, c.x, c.y + r * 0.85f)
          close()
        }
        drawPath(heart, col)
        drawPath(heart, Color(0xFF1E293B), style = Stroke(3f, join = StrokeJoin.Round))
        if (symbol.isVariantTwin) {
          drawCircle(Color.White, r * 0.26f, Offset(c.x - r * 0.32f, c.y - r * 0.12f))
          drawCircle(Color.White, r * 0.26f, Offset(c.x + r * 0.32f, c.y - r * 0.12f))
        }
      }
      MemorySymbol.SUN -> {
        for (i in 0 until 8) {
          val a = i * (PI / 4.0)
          drawLine(
            col,
            Offset(c.x + cos(a).toFloat() * r * 0.62f, c.y + sin(a).toFloat() * r * 0.62f),
            Offset(c.x + cos(a).toFloat() * r * 1.05f, c.y + sin(a).toFloat() * r * 1.05f),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
          )
        }
        drawCircle(col, r * 0.56f, c)
        drawCircle(Color(0xFF1E293B), r * 0.56f, c, style = Stroke(3f))
      }
      MemorySymbol.MOON -> {
        drawCircle(col, r * 0.85f, c)
        drawCircle(Color(0xFFFFFBF2), r * 0.72f, Offset(c.x + r * 0.38f, c.y - r * 0.22f))
        drawCircle(Color(0xFF1E293B), r * 0.85f, c, style = Stroke(2.5f))
      }
      MemorySymbol.DIAMOND, MemorySymbol.DIAMOND_CORE -> {
        val gem = Path().apply {
          moveTo(c.x, c.y - r * 0.96f)
          lineTo(c.x + r * 0.86f, c.y)
          lineTo(c.x, c.y + r * 0.96f)
          lineTo(c.x - r * 0.86f, c.y)
          close()
        }
        drawPath(gem, col)
        drawPath(gem, Color(0xFF1E293B), style = Stroke(3f, join = StrokeJoin.Round))
        if (symbol.isVariantTwin) {
          drawRect(Color.White, Offset(c.x - r * 0.28f, c.y - r * 0.28f), Size(r * 0.56f, r * 0.56f))
        }
      }
      MemorySymbol.CLOVER -> {
        val off = r * 0.40f
        drawCircle(col, r * 0.46f, Offset(c.x, c.y - off))
        drawCircle(col, r * 0.46f, Offset(c.x - off, c.y + off * 0.45f))
        drawCircle(col, r * 0.46f, Offset(c.x + off, c.y + off * 0.45f))
        drawLine(Color(0xFF15803D), Offset(c.x, c.y + r * 0.2f), Offset(c.x, c.y + r * 1.05f), strokeWidth = 6f, cap = StrokeCap.Round)
      }
      MemorySymbol.BOLT, MemorySymbol.BOLT_RING -> {
        val bolt = Path().apply {
          moveTo(c.x + r * 0.16f, c.y - r * 0.96f)
          lineTo(c.x - r * 0.58f, c.y + r * 0.06f)
          lineTo(c.x + r * 0.04f, c.y + r * 0.06f)
          lineTo(c.x - r * 0.22f, c.y + r * 0.98f)
          lineTo(c.x + r * 0.62f, c.y - r * 0.10f)
          lineTo(c.x + r * 0.02f, c.y - r * 0.10f)
          close()
        }
        drawPath(bolt, col)
        drawPath(bolt, Color(0xFF1E293B), style = Stroke(3f, join = StrokeJoin.Round))
        if (symbol.isVariantTwin) {
          drawCircle(col, r * 1.08f, c, style = Stroke(4f))
        }
      }
      MemorySymbol.CROWN -> {
        val crown = Path().apply {
          moveTo(c.x - r * 0.85f, c.y + r * 0.58f)
          lineTo(c.x - r * 0.95f, c.y - r * 0.42f)
          lineTo(c.x - r * 0.40f, c.y + r * 0.04f)
          lineTo(c.x, c.y - r * 0.68f)
          lineTo(c.x + r * 0.40f, c.y + r * 0.04f)
          lineTo(c.x + r * 0.95f, c.y - r * 0.42f)
          lineTo(c.x + r * 0.85f, c.y + r * 0.58f)
          close()
        }
        drawPath(crown, col)
        drawPath(crown, Color(0xFF1E293B), style = Stroke(3f, join = StrokeJoin.Round))
      }
    }
  }
}
