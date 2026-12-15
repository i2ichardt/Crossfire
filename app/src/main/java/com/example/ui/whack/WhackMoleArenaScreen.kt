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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.WhackMoleSettings
import com.example.model.WhackPaletteId
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.whack.MoleHoleState
import com.example.whack.MoleKind
import com.example.whack.WhackMoleSnapshot
import com.example.whack.WhackPlayerBoard
import com.example.whack.WhackPopup
import kotlin.math.ceil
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
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgBot)))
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
        .background(Color(0xFF0A0D14))
        .border(1.dp, clockColor.copy(alpha = 0.45f))
        .padding(horizontal = 12.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(
        Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(palette.p1Color.copy(alpha = 0.22f))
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
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF151926))
            .border(1.5.dp, clockColor.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 2.dp),
      ) {
        Text(
          text = "${secLeft}s",
          style = MonoTabularStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Black),
          color = clockColor,
        )
      }
      RetroArtToggleChip(accent = clockColor)
      IconButton(
        onClick = onPauseClick,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .testTag("whack_pause_button"),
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

    // 3x3 Mole Lawn Grid
    Column(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Brush.verticalGradient(listOf(palette.turfTop, palette.turfBot)))
          .border(1.5.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
          .padding(8.dp),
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

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Top HUD (rotated 180° in 2P Local so P2 reads team progress right-side-up!)
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f }
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF0A0D14))
          .border(1.2.dp, palette.accentGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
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
        IconButton(
          onClick = onPauseClick,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .size(36.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.12f))
              .testTag("whack_pause_button"),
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

    // Shared 4x3 (12-hole) Co-Op Mega Board!
    Column(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(Brush.verticalGradient(listOf(palette.turfTop, palette.turfBot)))
          .border(2.dp, palette.accentGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
          .padding(10.dp),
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
            // In 2P Local, top 2 rows default to P2 zone tint & bottom 2 rows to P1 zone tint (both can whack anywhere!)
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

    // Bottom P1 summary strip
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0A0D14))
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

  // Outer dirt mound rim
  drawOval(
    color = palette.holeRim,
    topLeft = Offset(cx - holeRx * 1.08f, holeY - holeRy * 1.15f),
    size = Size(holeRx * 2.16f, holeRy * 2.35f),
  )
  // Deep dark burrow hole interior
  drawOval(
    color = palette.holeDark,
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

  // Front dirt lip curve so mole clearly emerges from INSIDE the hole
  drawArc(
    color = palette.holeRim,
    startAngle = 10f,
    sweepAngle = 160f,
    useCenter = false,
    topLeft = Offset(cx - holeRx * 1.04f, holeY - holeRy * 0.95f),
    size = Size(holeRx * 2.08f, holeRy * 2.05f),
    style = Stroke(width = 5f),
  )

  // Whack Impact Burst Ring or Bomb Explosion Flash
  if (hole.whackedFlash > 0f) {
    val ringR = holeRx * (0.65f + (1f - hole.whackedFlash) * 0.55f)
    drawCircle(
      color = accentColor.copy(alpha = hole.whackedFlash * 0.85f),
      radius = ringR,
      center = Offset(cx, h * 0.45f),
      style = Stroke(width = 4.5f),
    )
    // Dizzy stars
    drawCircle(palette.accentGold.copy(alpha = hole.whackedFlash), 4.5f, Offset(cx - ringR * 0.5f, h * 0.32f))
    drawCircle(palette.accentGold.copy(alpha = hole.whackedFlash), 4.5f, Offset(cx + ringR * 0.5f, h * 0.36f))
  }
  if (hole.bombFlash > 0f) {
    drawCircle(
      color = Color(0xFFEF4444).copy(alpha = hole.bombFlash * 0.65f),
      radius = holeRx * 1.15f,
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
  // Rounded capsule body
  drawRoundRect(
    color = bodyColor,
    topLeft = Offset(left, topY),
    size = Size(moleW, moleH),
    cornerRadius = CornerRadius(moleW * 0.5f, moleW * 0.5f),
  )
  drawRoundRect(
    color = Color.Black.copy(alpha = 0.35f),
    topLeft = Offset(left, topY),
    size = Size(moleW, moleH),
    cornerRadius = CornerRadius(moleW * 0.5f, moleW * 0.5f),
    style = Stroke(width = 2.2f),
  )

  // Eyes
  val eyeY = topY + moleH * 0.28f
  val eyeOffX = moleW * 0.19f
  val eyeR = (moleW * 0.085f).coerceIn(3f, 7f)
  drawCircle(Color.White, eyeR * 1.2f, Offset(cx - eyeOffX, eyeY))
  drawCircle(Color.White, eyeR * 1.2f, Offset(cx + eyeOffX, eyeY))
  drawCircle(Color.Black, eyeR * 0.65f, Offset(cx - eyeOffX, eyeY))
  drawCircle(Color.Black, eyeR * 0.65f, Offset(cx + eyeOffX, eyeY))

  // Snout + pink nose + buck teeth
  val snoutY = topY + moleH * 0.48f
  drawOval(
    color = muzzleColor,
    topLeft = Offset(cx - moleW * 0.28f, snoutY - moleH * 0.11f),
    size = Size(moleW * 0.56f, moleH * 0.24f),
  )
  drawOval(
    color = Color(0xFFF43F5E),
    topLeft = Offset(cx - moleW * 0.11f, snoutY - moleH * 0.09f),
    size = Size(moleW * 0.22f, moleH * 0.11f),
  )
  // Cute white buck tooth
  drawRect(
    color = Color.White,
    topLeft = Offset(cx - moleW * 0.07f, snoutY + moleH * 0.06f),
    size = Size(moleW * 0.14f, moleH * 0.09f),
  )

  // Special Headgear: Hard-Hat Helmet (with crack if hp == 1), Gold Crown, or Boss Royal Armor
  when (kind) {
    MoleKind.HELMET -> {
      drawArc(
        color = Color(0xFFF59E0B),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(left - 2f, topY - moleH * 0.08f),
        size = Size(moleW + 4f, moleH * 0.42f),
      )
      drawLine(Color(0xFFD97706), Offset(left - 5f, topY + moleH * 0.14f), Offset(left + moleW + 5f, topY + moleH * 0.14f), 4f)
      if (hp < maxHp) {
        // Cracked helmet lightning seam!
        drawLine(Color.Black, Offset(cx, topY - 2f), Offset(cx - 4f, topY + moleH * 0.07f), 2.4f)
        drawLine(Color.Black, Offset(cx - 4f, topY + moleH * 0.07f), Offset(cx + 3f, topY + moleH * 0.13f), 2.4f)
      }
    }
    MoleKind.GOLDEN, MoleKind.BOSS_MOLE -> {
      val crownColor = if (kind == MoleKind.BOSS_MOLE) Color(0xFFF43F5E) else Color(0xFFFDE047)
      val cw = moleW * 0.62f
      val ch = moleH * 0.20f
      val crownPath =
        Path().apply {
          moveTo(cx - cw * 0.5f, topY + ch * 0.3f)
          lineTo(cx - cw * 0.42f, topY - ch * 0.5f)
          lineTo(cx - cw * 0.16f, topY)
          lineTo(cx, topY - ch * 0.72f)
          lineTo(cx + cw * 0.16f, topY)
          lineTo(cx + cw * 0.42f, topY - ch * 0.5f)
          lineTo(cx + cw * 0.5f, topY + ch * 0.3f)
          close()
        }
      drawPath(crownPath, color = crownColor)
      drawPath(crownPath, color = Color.White.copy(alpha = 0.8f), style = Stroke(1.5f))
    }
    else -> Unit
  }
}

private fun DrawScope.drawBombCritter(cx: Float, topY: Float, moleW: Float, moleH: Float) {
  val r = (moleW * 0.46f).coerceAtMost(moleH * 0.42f)
  val cy = topY + r + moleH * 0.08f
  // Dark metallic bomb sphere with crimson danger glow
  drawCircle(Color(0xFFEF4444).copy(alpha = 0.35f), r * 1.24f, Offset(cx, cy))
  drawCircle(Color(0xFF1F2937), r, Offset(cx, cy))
  drawCircle(Color(0xFFEF4444), r, Offset(cx, cy), style = Stroke(2.6f))
  // Lit spark fuse at top
  drawLine(Color(0xFFD97706), Offset(cx, cy - r), Offset(cx + r * 0.35f, cy - r * 1.42f), 3.2f)
  drawCircle(Color(0xFFFACC15), 5f, Offset(cx + r * 0.38f, cy - r * 1.45f))
  drawCircle(Color(0xFFEF4444), 2.5f, Offset(cx + r * 0.38f, cy - r * 1.45f))
  // Danger "X" eyes
  val ex = r * 0.32f
  val ey = cy - r * 0.05f
  val s = r * 0.16f
  drawLine(Color(0xFFEF4444), Offset(cx - ex - s, ey - s), Offset(cx - ex + s, ey + s), 2.6f)
  drawLine(Color(0xFFEF4444), Offset(cx - ex + s, ey - s), Offset(cx - ex - s, ey + s), 2.6f)
  drawLine(Color(0xFFEF4444), Offset(cx + ex - s, ey - s), Offset(cx + ex + s, ey + s), 2.6f)
  drawLine(Color(0xFFEF4444), Offset(cx + ex + s, ey - s), Offset(cx + ex - s, ey + s), 2.6f)
}
