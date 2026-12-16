package com.example.ui.whack

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.WhackMoleSettings
import com.example.model.WhackPaletteId
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle
import com.example.whack.MoleHoleState
import com.example.whack.MoleKind
import com.example.whack.WhackMoleSnapshot
import com.example.whack.WhackPlayerBoard
import com.example.whack.WhackPopup
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WhackMoleArenaScreen(
  settings: WhackMoleSettings,
  snapshot: WhackMoleSnapshot,
  onWhackCompetitive: (isP1: Boolean, holeIndex: Int) -> Unit,
  onWhackCoop: (holeIndex: Int, isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  if (snapshot.isCoop) {
    WhackCoopBoardScreen(
      snapshot = snapshot,
      palette = pal,
      isTwoPlayer = isTwoPlayer,
      oppLabel = oppLabel,
      onWhackCoop = onWhackCoop,
      onPauseClick = onPauseClick,
    )
  } else {
    Box(modifier = Modifier.fillMaxSize()) {
      AppStoreStudioBackdrop(
        drawableRes = R.drawable.img_studio_arena_sports_1797419596771,
        topTint = pal.bgTop,
        bottomTint = pal.bgBot,
        accentGlow = pal.p1Color,
        secondaryGlow = pal.p2Color,
        imageAlpha = 0.34f,
      )
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
      ) {
        // Top cabinet: P2 (rotated 180° in 2P Local so P2 plays upright!) or CPU spectator view
        Box(
          modifier =
            Modifier
              .weight(if (isTwoPlayer) 1f else 0.78f)
              .fillMaxWidth()
              .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        ) {
          WhackCompetitivePanel(
            board = snapshot.p2,
            palette = pal,
            playerLabel = oppLabel,
            accentColor = pal.p2Color,
            isInteractive = isTwoPlayer,
            onWhackHole = { idx -> onWhackCompetitive(false, idx) },
          )
        }

        // Center LED Scoreboard & Clock Bar
        WhackCenterBar(
          snapshot = snapshot,
          palette = pal,
          oppLabel = oppLabel,
          onPauseClick = onPauseClick,
        )

        // Bottom cabinet: P1 upright
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          WhackCompetitivePanel(
            board = snapshot.p1,
            palette = pal,
            playerLabel = "P1",
            accentColor = pal.p1Color,
            isInteractive = true,
            onWhackHole = { idx -> onWhackCompetitive(true, idx) },
          )
        }
      }
    }
  }
}

@Composable
private fun WhackCenterBar(
  snapshot: WhackMoleSnapshot,
  palette: WhackPaletteId,
  oppLabel: String,
  onPauseClick: () -> Unit,
) {
  val secLeft = ceil(snapshot.remainingSec.toDouble()).toInt().coerceAtLeast(0)
  val clockColor = if (secLeft <= 10) Color(0xFFEF4444) else palette.accentGold

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(listOf(Color(0xFF151E32).copy(alpha = 0.94f), Color(0xFF070A12).copy(alpha = 0.97f))),
        )
        .border(
          1.dp,
          Brush.horizontalGradient(listOf(palette.p1Color.copy(alpha = 0.55f), clockColor.copy(alpha = 0.8f), palette.p2Color.copy(alpha = 0.55f))),
          RoundedCornerShape(0.dp),
        )
        .padding(horizontal = 12.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(
        Modifier
          .clip(RoundedCornerShape(7.dp))
          .background(palette.p1Color.copy(alpha = 0.24f))
          .border(1.dp, palette.p1Color.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
          .padding(horizontal = 6.dp, vertical = 2.dp),
      ) {
        Text("P1", color = palette.p1Color, fontWeight = FontWeight.Black, fontSize = 11.sp)
      }
      Text(
        text = "${snapshot.p1.score}",
        style = MonoTabularStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
        color = palette.p1Color,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier =
          Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A))))
            .border(1.5.dp, clockColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 3.dp),
      ) {
        Text(
          text = "${secLeft}s",
          style = MonoTabularStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Black),
          color = clockColor,
        )
      }
      RetroArtToggleChip(accent = clockColor)
      AppStoreGlassIconButton(
        onClick = onPauseClick,
        surfaceColor = Color(0xFF1E293B),
        borderColor = clockColor,
        modifier = Modifier.testTag("whack_pause_button"),
      ) {
        Icon(Icons.Default.Pause, contentDescription = "Pause game", tint = Color.White, modifier = Modifier.size(18.dp))
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "${snapshot.p2.score}",
        style = MonoTabularStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
        color = palette.p2Color,
      )
      Box(
        Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(palette.p2Color.copy(alpha = 0.22f))
          .padding(horizontal = 6.dp, vertical = 2.dp),
      ) {
        Text(oppLabel, color = palette.p2Color, fontWeight = FontWeight.Black, fontSize = 11.sp)
      }
    }
  }
}

@Composable
private fun WhackCompetitivePanel(
  board: WhackPlayerBoard,
  palette: WhackPaletteId,
  playerLabel: String,
  accentColor: Color,
  isInteractive: Boolean,
  onWhackHole: (Int) -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(horizontal = 10.dp, vertical = 5.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "$playerLabel CABINET",
        color = accentColor,
        fontWeight = FontWeight.Black,
        fontSize = 11.sp,
      )
      val streakLabel =
        if (board.multiplier > 1) "COMBO ×${board.multiplier} (${board.streak} STREAK)"
        else "STREAK ${board.streak}"
      Text(
        text = streakLabel,
        color = if (board.multiplier > 1) palette.accentGold else Color.White.copy(alpha = 0.72f),
        fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp,
      )
      Text(
        text = "WHACKS ${board.whacks}",
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
        color = Color.White.copy(alpha = 0.78f),
      )
    }

    // 3x3 PBR Tiled Turf Mole Lawn Grid
    val materials = rememberPbrMaterials()
    val boardShape = RoundedCornerShape(18.dp)
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .shadow(10.dp, boardShape, spotColor = accentColor.copy(alpha = 0.4f))
          .clip(boardShape)
          .border(
            1.8.dp,
            Brush.verticalGradient(listOf(lerp(accentColor, Color.White, 0.45f), accentColor.copy(alpha = 0.55f))),
            boardShape,
          ),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawPbrTiledSurface(
          materials = materials,
          kind = PbrMaterialKind.TURF,
          tintColor = palette.turfTop,
          tintAlpha = 0.46f,
          keyLightStrength = 0.24f,
          aoVignetteStrength = 0.36f,
        )
      }
      Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        for (r in 0..2) {
          Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            for (c in 0..2) {
              val idx = r * 3 + c
              val hole = board.holes[idx]
              val pop = board.popups.lastOrNull { it.holeIndex == idx }
              MoleHoleCell(
                hole = hole,
                popup = pop,
                palette = palette,
                accentColor = accentColor,
                isInteractive = isInteractive,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onTap = { onWhackHole(idx) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun WhackCoopBoardScreen(
  snapshot: WhackMoleSnapshot,
  palette: WhackPaletteId,
  isTwoPlayer: Boolean,
  oppLabel: String,
  onWhackCoop: (holeIndex: Int, isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val secLeft = ceil(snapshot.remainingSec.toDouble()).toInt().coerceAtLeast(0)
  val progress = (snapshot.coopScore.toFloat() / snapshot.coopTarget.coerceAtLeast(1)).coerceIn(0f, 1f)

  val materials = rememberPbrMaterials()
  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_arena_sports_1797419596771,
      topTint = palette.bgTop,
      bottomTint = palette.bgBot,
      accentGlow = palette.accentGold,
      secondaryGlow = palette.p1Color,
      imageAlpha = 0.34f,
    )
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top Frosted-Glass HUD (rotated 180° in 2P Local so P2 reads team progress right-side-up!)
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f }
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF17223B).copy(alpha = 0.90f), Color(0xFF070B14).copy(alpha = 0.95f))))
            .border(1.3.dp, palette.accentGold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "CO-OP TEAM GOAL",
            color = palette.accentGold,
            fontSize = 10.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
          )
          Text(
            text = "${snapshot.coopScore} / ${snapshot.coopTarget}",
            style = MonoTabularStyle.copy(fontSize = 19.sp, fontWeight = FontWeight.Black),
            color = Color.White,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "${secLeft}s LEFT",
              style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
              color = if (secLeft <= 10) Color(0xFFEF4444) else palette.accentGold,
            )
            Text(
              text = "P1 ${snapshot.coopP1Hits} · $oppLabel ${snapshot.coopP2Hits}",
              color = Color.White.copy(alpha = 0.72f),
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
            )
          }
          RetroArtToggleChip(accent = palette.accentGold)
          AppStoreGlassIconButton(
            onClick = onPauseClick,
            surfaceColor = Color(0xFF1E293B),
            borderColor = palette.accentGold,
            modifier = Modifier.testTag("whack_pause_button"),
          ) {
            Icon(Icons.Default.Pause, contentDescription = "Pause game", tint = Color.White, modifier = Modifier.size(19.dp))
          }
        }
      }

      // Shared Team Target Progress Bar
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
        color = palette.accentGold,
        trackColor = Color.White.copy(alpha = 0.14f),
      )

      // Shared 4x3 (12-hole) Co-Op PBR Turf Mega Board!
      val coopBoardShape = RoundedCornerShape(20.dp)
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .shadow(12.dp, coopBoardShape, spotColor = palette.accentGold.copy(alpha = 0.4f))
            .clip(coopBoardShape)
            .border(
              2.dp,
              Brush.verticalGradient(listOf(lerp(palette.accentGold, Color.White, 0.45f), palette.accentGold.copy(alpha = 0.6f))),
              coopBoardShape,
            ),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawPbrTiledSurface(
            materials = materials,
            kind = PbrMaterialKind.TURF,
            tintColor = palette.turfTop,
            tintAlpha = 0.46f,
            keyLightStrength = 0.24f,
            aoVignetteStrength = 0.36f,
          )
        }
        Column(
          modifier = Modifier.fillMaxSize().padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          for (r in 0..3) {
            Row(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              for (c in 0..2) {
                val idx = r * 3 + c
                val hole = snapshot.coopHoles[idx]
                val pop = snapshot.coopPopups.lastOrNull { it.holeIndex == idx }
                val tapIsP1 = if (isTwoPlayer) r >= 2 else true
                val zoneAccent = if (hole.lastHitByP1) palette.p1Color else palette.p2Color
                MoleHoleCell(
                  hole = hole,
                  popup = pop,
                  palette = palette,
                  accentColor = zoneAccent,
                  isInteractive = true,
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                  onTap = { onWhackCoop(idx, tapIsP1) },
                )
              }
            }
          }
        }
      }

      // Bottom P1 frosted summary strip
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A0D14).copy(alpha = 0.88f))
            .border(1.dp, palette.accentGold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "TEAM STREAK ${snapshot.coopStreak}",
          color = if (snapshot.coopStreak >= 5) palette.accentGold else palette.p1Color,
          fontWeight = FontWeight.Black,
          fontSize = 12.sp,
        )
        Text(
          text = "BOSSES KO'D: ${snapshot.coopBossesDefeated}",
          color = palette.p2Color,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 12.sp,
        )
      }
    }
  }
}

@Composable
private fun MoleHoleCell(
  hole: MoleHoleState,
  popup: WhackPopup?,
  palette: WhackPaletteId,
  accentColor: Color,
  isInteractive: Boolean,
  modifier: Modifier = Modifier,
  onTap: () -> Unit,
) {
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  Box(
    modifier =
      modifier
        .testTag("whack_hole_${hole.index}")
        .then(
          if (isInteractive) {
            Modifier.pointerInput(hole.index) {
              detectTapGestures { onTap() }
            }
          } else {
            Modifier
          },
        ),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawMoleHole(hole = hole, palette = palette, accentColor = accentColor, artStyle = artStyle, sprites = sprites)
    }

    // Boss HP pill or floating hit popup
    if (hole.kind == MoleKind.BOSS_MOLE && hole.popFrac > 0.25f) {
      Box(
        modifier =
          Modifier
            .align(Alignment.TopCenter)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFEF4444))
            .padding(horizontal = 6.dp, vertical = 1.dp),
      ) {
        Text(
          text = "BOSS ${hole.hp}/${hole.maxHp}",
          color = Color.White,
          fontSize = 9.sp,
          fontWeight = FontWeight.Black,
        )
      }
    } else if (popup != null) {
      Text(
        text = popup.text,
        color =
          when {
            !popup.isGood -> Color(0xFFFCA5A5)
            popup.isGold -> palette.accentGold
            else -> Color.White
          },
        fontWeight = FontWeight.Black,
        fontSize = 13.sp,
        modifier = Modifier.align(Alignment.TopCenter),
      )
    }
  }
}

private fun DrawScope.drawMoleHole(
  hole: MoleHoleState,
  palette: WhackPaletteId,
  accentColor: Color,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
) {
  val w = size.width
  val h = size.height
  val cx = w * 0.5f
  val holeY = h * 0.74f
  val holeRx = w * 0.42f
  val holeRy = (h * 0.19f).coerceIn(10f, 24f)

  // Grounded ambient occlusion shadow + Sculpted 3D earthen mound rim
  drawOval(
    color = Color.Black.copy(alpha = 0.34f),
    topLeft = Offset(cx - holeRx * 1.15f, holeY - holeRy * 0.95f + 4f),
    size = Size(holeRx * 2.30f, holeRy * 2.45f),
  )
  drawOval(
    brush =
      Brush.verticalGradient(
        listOf(lerp(palette.holeRim, Color.White, 0.24f), palette.holeRim, lerp(palette.holeRim, Color.Black, 0.42f)),
        holeY - holeRy * 1.18f,
        holeY + holeRy * 1.25f,
      ),
    topLeft = Offset(cx - holeRx * 1.10f, holeY - holeRy * 1.18f),
    size = Size(holeRx * 2.20f, holeRy * 2.40f),
  )
  // Deep radial-shaded burrow pit interior
  drawOval(
    brush =
      Brush.radialGradient(
        listOf(Color.Black, palette.holeDark, lerp(palette.holeDark, palette.holeRim, 0.25f)),
        center = Offset(cx, holeY + holeRy * 0.2f),
        radius = holeRx * 1.05f,
      ),
    topLeft = Offset(cx - holeRx * 0.92f, holeY - holeRy * 0.85f),
    size = Size(holeRx * 1.84f, holeRy * 1.75f),
  )

  // Emerging Mole clipped cleanly at the front lip of the burrow!
  val kind = hole.kind
  if (kind != null && hole.popFrac > 0.02f) {
    clipRect(left = 0f, top = 0f, right = w, bottom = holeY + holeRy * 0.42f) {
      val moleW = holeRx * 1.38f
      val moleH = h * 0.62f
      val hiddenTop = holeY + holeRy * 0.5f
      val emergedTop = (holeY - moleH * 0.82f).coerceAtLeast(h * 0.08f)
      val curTop = hiddenTop + (emergedTop - hiddenTop) * hole.popFrac

      when {
        kind == MoleKind.BOMB -> drawBombCritter(cx, curTop, moleW, moleH)
        artStyle != SpriteArtStyle.VECTOR_CLASSIC -> {
          val bmp = sprites.mole(artStyle)
          val sprSize = maxOf(moleW * 1.24f, moleH * 1.05f)
          val wiggle = sin(hole.popFrac * 9.5f + hole.index * 1.7f) * 4.5f
          val squashY = if (hole.whackedFlash > 0f) 0.74f else (0.94f + hole.popFrac * 0.08f)
          val squashX = if (hole.whackedFlash > 0f) 1.24f else 1.0f
          val tintFilter =
            when (kind) {
              MoleKind.GOLDEN -> ColorFilter.tint(Color(0xFFFACC15).copy(alpha = 0.42f), BlendMode.SrcAtop)
              MoleKind.SPEEDY -> ColorFilter.tint(Color(0xFF22D3EE).copy(alpha = 0.36f), BlendMode.SrcAtop)
              MoleKind.BOSS_MOLE -> ColorFilter.tint(Color(0xFF9333EA).copy(alpha = 0.40f), BlendMode.SrcAtop)
              else -> null
            }
          drawCrispSpriteCentered(
            bitmap = bmp,
            center = Offset(cx, curTop + moleH * 0.46f),
            widthPx = sprSize,
            heightPx = sprSize,
            rotationDegrees = wiggle,
            scaleX = squashX,
            scaleY = squashY,
            colorFilter = tintFilter,
          )
          // Overlay Helmet / Crown headgear on special moles so gameplay readability stays 100%!
          val left = cx - moleW * 0.5f
          if (kind == MoleKind.HELMET) {
            drawArc(
              color = Color(0xFFF59E0B),
              startAngle = 180f,
              sweepAngle = 180f,
              useCenter = true,
              topLeft = Offset(left - 2f, curTop - moleH * 0.06f),
              size = Size(moleW + 4f, moleH * 0.36f),
            )
            drawLine(Color(0xFFD97706), Offset(left - 5f, curTop + moleH * 0.12f), Offset(left + moleW + 5f, curTop + moleH * 0.12f), 4f)
            if (hole.hp < hole.maxHp) {
              drawLine(Color.Black, Offset(cx, curTop - 2f), Offset(cx - 4f, curTop + moleH * 0.07f), 2.4f)
              drawLine(Color.Black, Offset(cx - 4f, curTop + moleH * 0.07f), Offset(cx + 3f, curTop + moleH * 0.12f), 2.4f)
            }
          } else if (kind == MoleKind.GOLDEN || kind == MoleKind.BOSS_MOLE) {
            val crownColor = if (kind == MoleKind.BOSS_MOLE) Color(0xFFF43F5E) else Color(0xFFFDE047)
            val cw = moleW * 0.62f
            val ch = moleH * 0.20f
            val crownPath =
              Path().apply {
                moveTo(cx - cw * 0.5f, curTop + ch * 0.3f)
                lineTo(cx - cw * 0.42f, curTop - ch * 0.5f)
                lineTo(cx - cw * 0.16f, curTop)
                lineTo(cx, curTop - ch * 0.72f)
                lineTo(cx + cw * 0.16f, curTop)
                lineTo(cx + cw * 0.42f, curTop - ch * 0.5f)
                lineTo(cx + cw * 0.5f, curTop + ch * 0.3f)
                close()
              }
            drawPath(crownPath, color = crownColor)
            drawPath(crownPath, color = Color.White.copy(alpha = 0.85f), style = Stroke(1.5f))
          }
        }
        else -> drawCartoonMole(cx, curTop, moleW, moleH, kind, hole.hp, hole.maxHp, palette)
      }
    }
  }

  // Front shaded dirt lip curve so mole clearly emerges from INSIDE the hole
  drawArc(
    brush = Brush.verticalGradient(listOf(lerp(palette.holeRim, Color.White, 0.22f), lerp(palette.holeRim, Color.Black, 0.35f)), holeY, holeY + holeRy * 1.1f),
    startAngle = 10f,
    sweepAngle = 160f,
    useCenter = false,
    topLeft = Offset(cx - holeRx * 1.04f, holeY - holeRy * 0.95f),
    size = Size(holeRx * 2.08f, holeRy * 2.05f),
    style = Stroke(width = 5.5f, cap = StrokeCap.Round),
  )

  // Luminous Whack Impact Burst Ring & Star Sparkles or Bomb Explosion Flash
  if (hole.whackedFlash > 0f) {
    val ringR = holeRx * (0.65f + (1f - hole.whackedFlash) * 0.58f)
    drawCircle(
      brush = Brush.radialGradient(listOf(accentColor.copy(alpha = hole.whackedFlash * 0.45f), Color.Transparent), Offset(cx, h * 0.45f), ringR * 1.3f),
      radius = ringR * 1.3f,
      center = Offset(cx, h * 0.45f),
    )
    drawCircle(
      color = lerp(accentColor, Color.White, 0.35f).copy(alpha = hole.whackedFlash * 0.92f),
      radius = ringR,
      center = Offset(cx, h * 0.45f),
      style = Stroke(width = 4.5f),
    )
    for (i in 0 until 5) {
      val a = i * 1.256f + (1f - hole.whackedFlash) * 1.8f
      drawCircle(palette.accentGold.copy(alpha = hole.whackedFlash), 4.5f, Offset(cx + cos(a) * ringR * 0.72f, h * 0.42f + sin(a) * ringR * 0.45f))
    }
  }
  if (hole.bombFlash > 0f) {
    drawCircle(
      brush = Brush.radialGradient(listOf(Color(0xFFFEF08A).copy(alpha = hole.bombFlash * 0.75f), Color(0xFFEF4444).copy(alpha = hole.bombFlash * 0.65f), Color.Transparent), Offset(cx, h * 0.50f), holeRx * 1.35f),
      radius = holeRx * 1.35f,
      center = Offset(cx, h * 0.50f),
    )
  }
}

private fun DrawScope.drawCartoonMole(
  cx: Float,
  topY: Float,
  moleW: Float,
  moleH: Float,
  kind: MoleKind,
  hp: Int,
  maxHp: Int,
  palette: WhackPaletteId,
) {
  val bodyColor =
    when (kind) {
      MoleKind.GOLDEN -> Color(0xFFFACC15)
      MoleKind.SPEEDY -> Color(0xFF22D3EE)
      MoleKind.BOSS_MOLE -> Color(0xFF7C3AED)
      MoleKind.HELMET -> Color(0xFF78350F)
      else -> palette.moleFur
    }
  val muzzleColor =
    when (kind) {
      MoleKind.GOLDEN -> Color(0xFFFEF9C3)
      MoleKind.SPEEDY -> Color(0xFFCFFAFE)
      else -> Color(0xFFFDE68A)
    }

  val left = cx - moleW * 0.5f
  val hiBody = lerp(bodyColor, Color.White, 0.36f)
  val loBody = lerp(bodyColor, Color.Black, 0.44f)

  // Golden / Boss aura behind special moles
  if (kind == MoleKind.GOLDEN || kind == MoleKind.BOSS_MOLE) {
    drawCircle(
      brush = Brush.radialGradient(listOf(bodyColor.copy(alpha = 0.40f), Color.Transparent), Offset(cx, topY + moleH * 0.4f), moleW * 0.85f),
      radius = moleW * 0.85f,
      center = Offset(cx, topY + moleH * 0.4f),
    )
  }

  // 3D Sculpted Shaded Capsule Body + Glossy Studio Top Dome Sheen
  drawRoundRect(
    brush =
      Brush.radialGradient(
        colorStops = arrayOf(0.0f to hiBody, 0.42f to bodyColor, 1.0f to loBody),
        center = Offset(cx - moleW * 0.20f, topY + moleH * 0.22f),
        radius = moleH * 0.85f,
      ),
    topLeft = Offset(left, topY),
    size = Size(moleW, moleH),
    cornerRadius = CornerRadius(moleW * 0.5f, moleW * 0.5f),
  )
  // Soft top specular fur highlight
  drawOval(
    brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), Color.Transparent), topY + 2f, topY + moleH * 0.24f),
    topLeft = Offset(cx - moleW * 0.32f, topY + 3f),
    size = Size(moleW * 0.64f, moleH * 0.20f),
  )
  drawRoundRect(
    brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.42f), Color.Black.copy(alpha = 0.45f)), topY, topY + moleH),
    topLeft = Offset(left, topY),
    size = Size(moleW, moleH),
    cornerRadius = CornerRadius(moleW * 0.5f, moleW * 0.5f),
    style = Stroke(width = 2.2f),
  )

  // Expressive Glossy Eyes with Twin Specular Catchlights
  val eyeY = topY + moleH * 0.28f
  val eyeOffX = moleW * 0.19f
  val eyeR = (moleW * 0.088f).coerceIn(3f, 7.5f)
  drawCircle(Color.White, eyeR * 1.25f, Offset(cx - eyeOffX, eyeY))
  drawCircle(Color.White, eyeR * 1.25f, Offset(cx + eyeOffX, eyeY))
  drawCircle(Color(0xFF0F172A), eyeR * 0.72f, Offset(cx - eyeOffX, eyeY))
  drawCircle(Color(0xFF0F172A), eyeR * 0.72f, Offset(cx + eyeOffX, eyeY))
  drawCircle(Color.White, eyeR * 0.28f, Offset(cx - eyeOffX - eyeR * 0.26f, eyeY - eyeR * 0.26f))
  drawCircle(Color.White, eyeR * 0.28f, Offset(cx + eyeOffX - eyeR * 0.26f, eyeY - eyeR * 0.26f))

  // Rosy cheek blushes
  drawOval(Color(0xFFF43F5E).copy(alpha = 0.28f), Offset(cx - moleW * 0.40f, eyeY + eyeR * 0.9f), Size(moleW * 0.18f, moleH * 0.09f))
  drawOval(Color(0xFFF43F5E).copy(alpha = 0.28f), Offset(cx + moleW * 0.22f, eyeY + eyeR * 0.9f), Size(moleW * 0.18f, moleH * 0.09f))

  // Shaded Snout + Glossy Pink Nose + Buck Teeth
  val snoutY = topY + moleH * 0.48f
  drawOval(
    brush = Brush.verticalGradient(listOf(lerp(muzzleColor, Color.White, 0.3f), muzzleColor, lerp(muzzleColor, Color.Black, 0.15f)), snoutY - moleH * 0.12f, snoutY + moleH * 0.14f),
    topLeft = Offset(cx - moleW * 0.29f, snoutY - moleH * 0.11f),
    size = Size(moleW * 0.58f, moleH * 0.25f),
  )
  drawOval(
    brush = Brush.radialGradient(listOf(Color(0xFFFDA4AF), Color(0xFFF43F5E), Color(0xFF9F1239)), Offset(cx - moleW * 0.04f, snoutY - moleH * 0.06f), moleW * 0.16f),
    topLeft = Offset(cx - moleW * 0.12f, snoutY - moleH * 0.09f),
    size = Size(moleW * 0.24f, moleH * 0.12f),
  )
  drawRoundRect(
    color = Color.White,
    topLeft = Offset(cx - moleW * 0.075f, snoutY + moleH * 0.06f),
    size = Size(moleW * 0.15f, moleH * 0.095f),
    cornerRadius = CornerRadius(3f, 3f),
  )

  // Special 3D Metallic Headgear: Hard-Hat Helmet (with crack if hp == 1), Gold Crown, or Boss Royal Crown
  when (kind) {
    MoleKind.HELMET -> {
      drawArc(
        brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFFB45309)), Offset(cx - moleW * 0.18f, topY + moleH * 0.02f), moleW * 0.8f),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(left - 2f, topY - moleH * 0.08f),
        size = Size(moleW + 4f, moleH * 0.42f),
      )
      drawLine(Color(0xFFB45309), Offset(left - 5f, topY + moleH * 0.14f), Offset(left + moleW + 5f, topY + moleH * 0.14f), 4.5f, cap = StrokeCap.Round)
      drawLine(Color.White.copy(alpha = 0.6f), Offset(left, topY + moleH * 0.12f), Offset(left + moleW, topY + moleH * 0.12f), 1.5f, cap = StrokeCap.Round)
      if (hp < maxHp) {
        drawLine(Color.Black, Offset(cx, topY - 2f), Offset(cx - 4f, topY + moleH * 0.07f), 2.4f)
        drawLine(Color.Black, Offset(cx - 4f, topY + moleH * 0.07f), Offset(cx + 3f, topY + moleH * 0.13f), 2.4f)
      }
    }
    MoleKind.GOLDEN, MoleKind.BOSS_MOLE -> {
      val crownColor = if (kind == MoleKind.BOSS_MOLE) Color(0xFFF43F5E) else Color(0xFFFDE047)
      val cw = moleW * 0.64f
      val ch = moleH * 0.22f
      val crownPath =
        Path().apply {
          moveTo(cx - cw * 0.5f, topY + ch * 0.3f)
          lineTo(cx - cw * 0.42f, topY - ch * 0.5f)
          lineTo(cx - cw * 0.16f, topY)
          lineTo(cx, topY - ch * 0.74f)
          lineTo(cx + cw * 0.16f, topY)
          lineTo(cx + cw * 0.42f, topY - ch * 0.5f)
          lineTo(cx + cw * 0.5f, topY + ch * 0.3f)
          close()
        }
      drawPath(
        crownPath,
        brush = Brush.verticalGradient(listOf(lerp(crownColor, Color.White, 0.45f), crownColor, lerp(crownColor, Color.Black, 0.35f)), topY - ch, topY + ch * 0.3f),
      )
      drawPath(crownPath, color = Color.White.copy(alpha = 0.85f), style = Stroke(1.6f))
      drawCircle(Color(0xFF38BDF8), 2.6f, Offset(cx, topY + ch * 0.05f))
    }
    else -> Unit
  }
}

private fun DrawScope.drawBombCritter(cx: Float, topY: Float, moleW: Float, moleH: Float) {
  val r = (moleW * 0.46f).coerceAtMost(moleH * 0.42f)
  val cy = topY + r + moleH * 0.08f
  // Crimson danger aura + 3D PBR metallic iron bomb sphere
  drawCircle(
    brush = Brush.radialGradient(listOf(Color(0xFFEF4444).copy(alpha = 0.52f), Color.Transparent), Offset(cx, cy), r * 1.48f),
    radius = r * 1.48f,
    center = Offset(cx, cy),
  )
  drawPbrSphere(
    center = Offset(cx, cy),
    radius = r,
    baseColor = Color(0xFF334155),
    metallic = true,
    showShadow = true,
    rimColor = Color(0xFFEF4444),
  )
  // Brass fuse collar + braided fuse + blazing spark starburst
  drawRoundRect(
    color = Color(0xFF94A3B8),
    topLeft = Offset(cx - r * 0.22f, cy - r * 1.10f),
    size = Size(r * 0.44f, r * 0.22f),
    cornerRadius = CornerRadius(4f, 4f),
  )
  val sparkPos = Offset(cx + r * 0.38f, cy - r * 1.45f)
  drawLine(Color(0xFFD97706), Offset(cx, cy - r * 1.05f), sparkPos, 3.4f, cap = StrokeCap.Round)
  drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFFACC15), Color(0xFFEF4444), Color.Transparent), sparkPos, 11f), 11f, sparkPos)
  // Glowing Danger "X" eyes
  val ex = r * 0.32f
  val ey = cy - r * 0.02f
  val s = r * 0.16f
  drawLine(Color(0xFFEF4444), Offset(cx - ex - s, ey - s), Offset(cx - ex + s, ey + s), 3.0f, cap = StrokeCap.Round)
  drawLine(Color(0xFFEF4444), Offset(cx - ex + s, ey - s), Offset(cx - ex - s, ey + s), 3.0f, cap = StrokeCap.Round)
  drawLine(Color(0xFFEF4444), Offset(cx + ex - s, ey - s), Offset(cx + ex + s, ey + s), 3.0f, cap = StrokeCap.Round)
  drawLine(Color(0xFFEF4444), Offset(cx + ex + s, ey - s), Offset(cx + ex - s, ey + s), 3.0f, cap = StrokeCap.Round)
}
