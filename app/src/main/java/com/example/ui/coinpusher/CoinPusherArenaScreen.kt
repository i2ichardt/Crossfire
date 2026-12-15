package com.example.ui.coinpusher

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.coinpusher.CoinPusherCabinetState
import com.example.coinpusher.CoinPusherEngine
import com.example.coinpusher.CoinPusherSnapshot
import com.example.coinpusher.PrizeCardSuit
import com.example.coinpusher.PusherCardState
import com.example.coinpusher.PusherCoinState
import com.example.coinpusher.PusherTokenKind
import com.example.coinpusher.PusherTowerState
import com.example.model.CoinPusherPaletteId
import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherVariant
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CoinPusherArenaScreen(
  settings: CoinPusherSettings,
  snapshot: CoinPusherSnapshot,
  onDropCoin: (isP1: Boolean, normX: Float, useMega: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.cabinetTop, pal.cabinetBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    // Top Cabinet: P2 (rotated 180° in 2P Local so P2 plays upright!) or CPU spectator view
    Box(
      modifier =
        Modifier
          .weight(if (isTwoPlayer) 1f else 0.78f)
          .fillMaxWidth()
          .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
    ) {
      CoinPusher3DCabinetPanel(
        cabinet = snapshot.p2,
        suits = snapshot.activeSetSuits,
        variant = settings.variant,
        towerTarget = snapshot.towerWinTarget,
        palette = pal,
        playerLabel = oppLabel,
        accentColor = pal.p2Color,
        isInteractive = isTwoPlayer,
        dropTag = "pusher_p2_drop_button",
        megaTag = "pusher_p2_mega_button",
        onDrop = { x, mega -> onDropCoin(false, x, mega) },
      )
    }

    // Center Arcade Scoreboard + Shot Clock + Pause
    PusherCenterBar(
      snapshot = snapshot,
      palette = pal,
      oppLabel = oppLabel,
      onPauseClick = onPauseClick,
    )

    // Bottom Cabinet: P1 upright
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth(),
    ) {
      CoinPusher3DCabinetPanel(
        cabinet = snapshot.p1,
        suits = snapshot.activeSetSuits,
        variant = settings.variant,
        towerTarget = snapshot.towerWinTarget,
        palette = pal,
        playerLabel = "P1",
        accentColor = pal.p1Color,
        isInteractive = true,
        dropTag = "pusher_p1_drop_button",
        megaTag = "pusher_p1_mega_button",
        onDrop = { x, mega -> onDropCoin(true, x, mega) },
      )
    }
  }
}

@Composable
private fun PusherCenterBar(
  snapshot: CoinPusherSnapshot,
  palette: CoinPusherPaletteId,
  oppLabel: String,
  onPauseClick: () -> Unit,
) {
  val secLeft = ceil(snapshot.remainingSec.toDouble()).toInt().coerceAtLeast(0)
  val clockColor = if (secLeft <= 12) Color(0xFFEF4444) else palette.ledAccent

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(Color(0xFF0A0D16))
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
      IconButton(
        onClick = onPauseClick,
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.12f))
            .testTag("pusher_pause_button"),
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
private fun CoinPusher3DCabinetPanel(
  cabinet: CoinPusherCabinetState,
  suits: List<PrizeCardSuit>,
  variant: CoinPusherVariant,
  towerTarget: Int,
  palette: CoinPusherPaletteId,
  playerLabel: String,
  accentColor: Color,
  isInteractive: Boolean,
  dropTag: String,
  megaTag: String,
  onDrop: (normX: Float, useMega: Boolean) -> Unit,
) {
  val textPaint =
    remember {
      Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 3.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Player HUD Row: Coin Reserve, Card Set Tray & Towers Toppled
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "COINS ${cabinet.coinReserve}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
          color = palette.coinGold,
        )
        if (cabinet.guardWallsSec > 0f) {
          Text(
            text = "· RAILS ${ceil(cabinet.guardWallsSec).toInt()}s",
            color = Color(0xFF22D3EE),
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
          )
        }
      }

      // Live Foil Card Set Badges
      Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        suits.forEach { suit ->
          val got = suit in cabinet.cardsCollected
          val col = Color(suit.colorHex)
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(if (got) col else Color.White.copy(alpha = 0.08f))
                .border(1.dp, if (got) Color.White else col.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp),
          ) {
            Text(
              text = suit.shortTag,
              color = if (got) Color.Black else Color.White.copy(alpha = 0.55f),
              fontSize = 9.sp,
              fontWeight = FontWeight.Black,
            )
          }
        }
      }

      val towerTxt =
        if (variant == CoinPusherVariant.TOWER_TOPPLE) "TOWERS ${cabinet.towersToppled}/$towerTarget"
        else "TWR ${cabinet.towersToppled}"
      Text(
        text = towerTxt,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
        color = accentColor,
      )
    }

    // 3D Perspective Coin Pusher Stage (Tap anywhere horizontally to drop a coin in that 3D lane!)
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .border(1.4.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
          .then(
            if (isInteractive) {
              Modifier.pointerInput(cabinet.coinReserve, cabinet.megaReady) {
                detectTapGestures { offset ->
                  val w = size.width.toFloat().coerceAtLeast(1f)
                  // Map tapped screen X cleanly into worldX [0.11..0.89] using top chute perspective width
                  val topHalfSpan = w * 0.36f
                  val normX = (0.5f + (offset.x - w * 0.5f) / (topHalfSpan * 2f)).coerceIn(0.11f, 0.89f)
                  onDrop(normX, false)
                }
              }
            } else {
              Modifier
            },
          ),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        draw3DCoinPusherCabinet(
          cabinet = cabinet,
          palette = palette,
          accentColor = accentColor,
          textPaint = textPaint,
        )
      }
    }

    // Bottom Action Strip: Quick Drop at Aim Lane + MEGA COIN Button
    if (isInteractive) {
      Spacer(Modifier.height(4.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = { onDrop(cabinet.lastDropX, false) },
          enabled = cabinet.coinReserve > 0,
          modifier = Modifier.weight(1.4f).height(44.dp).testTag(dropTag),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = palette.coinGold, contentColor = Color.Black),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        ) {
          Icon(Icons.Default.MonetizationOn, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("TAP DECK OR DROP", fontWeight = FontWeight.Black, fontSize = 12.sp)
        }

        Button(
          onClick = { onDrop(cabinet.lastDropX, true) },
          enabled = cabinet.megaReady,
          modifier = Modifier.weight(1f).height(44.dp).testTag(megaTag),
          shape = RoundedCornerShape(12.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (cabinet.megaReady) accentColor else Color.White.copy(alpha = 0.14f),
              contentColor = if (cabinet.megaReady) Color.Black else Color.White.copy(alpha = 0.65f),
            ),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
        ) {
          Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(Modifier.width(4.dp))
          Text(
            text = if (cabinet.megaReady) "MEGA COIN!" else "MEGA ${cabinet.megaCharge}/5",
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
          )
        }
      }
    } else {
      Spacer(Modifier.height(3.dp))
      Text(
        text = "$playerLabel 3D PUSHER ACTIVE",
        color = palette.p2Color.copy(alpha = 0.85f),
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp,
      )
    }
  }
}

/**
 * 3D perspective camera projection helper for the arcade coin pusher cabinet.
 * worldX: 0..1 (left -> right)
 * worldY: 0..1 (back glass -> front prize lip)
 * worldZ: 0+   (height above lower deck in world units)
 */
private data class Proj3D(val x: Float, val y: Float, val scale: Float)

private fun project3D(w: Float, h: Float, worldX: Float, worldY: Float, worldZ: Float = 0f): Proj3D {
  val depth = worldY.coerceIn(0f, 1.1f)
  // Perspective scale widens from 0.66 at the back wall to 1.04 at the front prize lip
  val scale = 0.66f + depth * 0.38f
  val deckSpan = w * 0.90f * scale
  val screenX = w * 0.5f + (worldX - 0.5f) * deckSpan
  // Non-linear Y foreshortening gives authentic 3D arcade cabinet tilt!
  val baseY = h * (0.14f + depth * 0.78f)
  val liftY = worldZ * h * 0.68f * scale
  return Proj3D(screenX, baseY - liftY, scale)
}

private fun DrawScope.draw3DCoinPusherCabinet(
  cabinet: CoinPusherCabinetState,
  palette: CoinPusherPaletteId,
  accentColor: Color,
  textPaint: Paint,
) {
  val w = size.width
  val h = size.height
  val shelfZ = 0.095f

  // 1. Cabinet Interior Dark Backdrop + Side Reflective Walls
  drawRect(Brush.verticalGradient(listOf(palette.cabinetTop, palette.cabinetBot)), size = size)

  val backL = project3D(w, h, 0.05f, 0.14f, 0f)
  val backR = project3D(w, h, 0.95f, 0.14f, 0f)
  val frontL = project3D(w, h, 0.05f, CoinPusherEngine.FRONT_EDGE_Y, 0f)
  val frontR = project3D(w, h, 0.95f, CoinPusherEngine.FRONT_EDGE_Y, 0f)
  val topWallL = project3D(w, h, 0.05f, 0.14f, 0.24f)
  val topWallR = project3D(w, h, 0.95f, 0.14f, 0.24f)

  // Back vertical arcade mirror wall
  val backWallPath =
    Path().apply {
      moveTo(topWallL.x, topWallL.y)
      lineTo(topWallR.x, topWallR.y)
      lineTo(backR.x, backR.y)
      lineTo(backL.x, backL.y)
      close()
    }
  drawPath(
    backWallPath,
    brush = Brush.verticalGradient(listOf(palette.cabinetTop.copy(alpha = 0.95f), palette.deckSurface.copy(alpha = 0.85f))),
  )

  // Left & right angled 3D cabinet inner walls
  val leftWallPath =
    Path().apply {
      moveTo(topWallL.x, topWallL.y)
      lineTo(backL.x, backL.y)
      lineTo(frontL.x, frontL.y)
      lineTo(frontL.x - w * 0.04f, frontL.y - h * 0.14f)
      close()
    }
  drawPath(leftWallPath, color = Color.White.copy(alpha = 0.05f))

  val rightWallPath =
    Path().apply {
      moveTo(topWallR.x, topWallR.y)
      lineTo(backR.x, backR.y)
      lineTo(frontR.x, frontR.y)
      lineTo(frontR.x + w * 0.04f, frontR.y - h * 0.14f)
      close()
    }
  drawPath(rightWallPath, color = Color.White.copy(alpha = 0.05f))

  // 2. Sweeping 3D BONUS GATE on the back glass panel!
  val gateCenter = project3D(w, h, cabinet.bonusGateX, 0.16f, 0.15f)
  val gateW = CoinPusherEngine.BONUS_GATE_HALF_W * 2f * w * 0.68f
  val gateH = h * 0.075f
  drawRoundRect(
    color = palette.ledAccent.copy(alpha = 0.28f),
    topLeft = Offset(gateCenter.x - gateW * 0.5f, gateCenter.y - gateH * 0.5f),
    size = Size(gateW, gateH),
    cornerRadius = CornerRadius(8f, 8f),
  )
  drawRoundRect(
    color = palette.ledAccent,
    topLeft = Offset(gateCenter.x - gateW * 0.5f, gateCenter.y - gateH * 0.5f),
    size = Size(gateW, gateH),
    cornerRadius = CornerRadius(8f, 8f),
    style = Stroke(width = 2.2f),
  )
  textPaint.textSize = (h * 0.046f).coerceIn(13f, 22f)
  textPaint.color = palette.ledAccent.toArgb()
  drawContext.canvas.nativeCanvas.drawText("★ BONUS ★", gateCenter.x, gateCenter.y + textPaint.textSize * 0.34f, textPaint)

  // Drop lane marker arrow at top chute showing lastDropX
  val dropMark = project3D(w, h, cabinet.lastDropX, 0.15f, 0.21f)
  drawCircle(accentColor.copy(alpha = 0.85f), 5.5f, Offset(dropMark.x, dropMark.y))

  // 3. 3D Lower Playfield Deck Surface + Recessed Front Prize Drop Trough
  val deckPath =
    Path().apply {
      moveTo(backL.x, backL.y)
      lineTo(backR.x, backR.y)
      lineTo(frontR.x, frontR.y)
      lineTo(frontL.x, frontL.y)
      close()
    }
  drawPath(
    deckPath,
    brush = Brush.verticalGradient(listOf(palette.deckSurface.copy(alpha = 0.85f), palette.deckSurface)),
  )

  // Perspective grid lines on deck for strong 3D depth cues
  for (i in 1..4) {
    val gx = 0.05f + i * 0.18f
    val pTop = project3D(w, h, gx, 0.16f, 0f)
    val pBot = project3D(w, h, gx, CoinPusherEngine.FRONT_EDGE_Y, 0f)
    drawLine(Color.White.copy(alpha = 0.07f), Offset(pTop.x, pTop.y), Offset(pBot.x, pBot.y), 1.1f)
  }

  // Side loss gutter slots near front corners (red warning glow unless Guard Rails are UP!)
  val gutStartL = project3D(w, h, 0.05f, CoinPusherEngine.SIDE_GUTTER_START_Y, 0f)
  val gutStartR = project3D(w, h, 0.95f, CoinPusherEngine.SIDE_GUTTER_START_Y, 0f)
  if (cabinet.guardWallsSec > 0f) {
    // 3D Glowing Raised Neon Guard Rails blocking the side gutters!
    val railTopL1 = project3D(w, h, 0.05f, CoinPusherEngine.SIDE_GUTTER_START_Y, 0.08f)
    val railTopL2 = project3D(w, h, 0.05f, CoinPusherEngine.FRONT_EDGE_Y, 0.08f)
    val railLPath =
      Path().apply {
        moveTo(gutStartL.x, gutStartL.y)
        lineTo(frontL.x, frontL.y)
        lineTo(railTopL2.x, railTopL2.y)
        lineTo(railTopL1.x, railTopL1.y)
        close()
      }
    drawPath(railLPath, color = Color(0xFF22D3EE).copy(alpha = 0.45f))
    drawLine(Color(0xFF22D3EE), Offset(railTopL1.x, railTopL1.y), Offset(railTopL2.x, railTopL2.y), 3.5f)

    val railTopR1 = project3D(w, h, 0.95f, CoinPusherEngine.SIDE_GUTTER_START_Y, 0.08f)
    val railTopR2 = project3D(w, h, 0.95f, CoinPusherEngine.FRONT_EDGE_Y, 0.08f)
    val railRPath =
      Path().apply {
        moveTo(gutStartR.x, gutStartR.y)
        lineTo(frontR.x, frontR.y)
        lineTo(railTopR2.x, railTopR2.y)
        lineTo(railTopR1.x, railTopR1.y)
        close()
      }
    drawPath(railRPath, color = Color(0xFF22D3EE).copy(alpha = 0.45f))
    drawLine(Color(0xFF22D3EE), Offset(railTopR1.x, railTopR1.y), Offset(railTopR2.x, railTopR2.y), 3.5f)
  } else {
    drawLine(Color(0xFFEF4444).copy(alpha = 0.55f), Offset(gutStartL.x, gutStartL.y), Offset(frontL.x, frontL.y), 4.5f)
    drawLine(Color(0xFFEF4444).copy(alpha = 0.55f), Offset(gutStartR.x, gutStartR.y), Offset(frontR.x, frontR.y), 4.5f)
  }

  // Extruded 3D Front Prize Ledge Bevel & Dark Drop Trough below!
  val ledgeBotL = Offset(frontL.x, frontL.y + h * 0.065f)
  val ledgeBotR = Offset(frontR.x, frontR.y + h * 0.065f)
  val ledgeFacePath =
    Path().apply {
      moveTo(frontL.x, frontL.y)
      lineTo(frontR.x, frontR.y)
      lineTo(ledgeBotR.x, ledgeBotR.y)
      lineTo(ledgeBotL.x, ledgeBotL.y)
      close()
    }
  drawPath(
    ledgeFacePath,
    brush = Brush.verticalGradient(listOf(palette.shelfLip, palette.shelfLip.copy(alpha = 0.35f))),
  )
  drawLine(Color.White.copy(alpha = 0.75f), Offset(frontL.x, frontL.y), Offset(frontR.x, frontR.y), 2.5f)

  // 4. 3D Extruded Reciprocating Mechanical Pusher Shelf!
  val shBackTopL = project3D(w, h, 0.065f, 0.15f, shelfZ)
  val shBackTopR = project3D(w, h, 0.935f, 0.15f, shelfZ)
  val shFrontTopL = project3D(w, h, 0.065f, cabinet.shelfY, shelfZ)
  val shFrontTopR = project3D(w, h, 0.935f, cabinet.shelfY, shelfZ)
  val shFrontBotL = project3D(w, h, 0.065f, cabinet.shelfY, 0f)
  val shFrontBotR = project3D(w, h, 0.935f, cabinet.shelfY, 0f)

  // Cast shadow on the lower deck right in front of the moving 3D pusher wall
  val shadowFrontL = project3D(w, h, 0.065f, cabinet.shelfY + 0.045f, 0f)
  val shadowFrontR = project3D(w, h, 0.935f, cabinet.shelfY + 0.045f, 0f)
  val shadowPath =
    Path().apply {
      moveTo(shFrontBotL.x, shFrontBotL.y)
      lineTo(shFrontBotR.x, shFrontBotR.y)
      lineTo(shadowFrontR.x, shadowFrontR.y)
      lineTo(shadowFrontL.x, shadowFrontL.y)
      close()
    }
  drawPath(shadowPath, color = Color.Black.copy(alpha = 0.36f))

  // Pusher Shelf Top Brushed-Metal Surface
  val shelfTopPath =
    Path().apply {
      moveTo(shBackTopL.x, shBackTopL.y)
      lineTo(shBackTopR.x, shBackTopR.y)
      lineTo(shFrontTopR.x, shFrontTopR.y)
      lineTo(shFrontTopL.x, shFrontTopL.y)
      close()
    }
  drawPath(
    shelfTopPath,
    brush = Brush.verticalGradient(listOf(palette.shelfMetal.copy(alpha = 0.72f), palette.shelfMetal)),
  )

  // Pusher Shelf 3D Vertical Front Bumper Face
  val shelfFrontPath =
    Path().apply {
      moveTo(shFrontTopL.x, shFrontTopL.y)
      lineTo(shFrontTopR.x, shFrontTopR.y)
      lineTo(shFrontBotR.x, shFrontBotR.y)
      lineTo(shFrontBotL.x, shFrontBotL.y)
      close()
    }
  drawPath(
    shelfFrontPath,
    brush = Brush.verticalGradient(listOf(palette.shelfLip, palette.shelfLip.copy(alpha = 0.55f))),
  )
  drawLine(Color.White.copy(alpha = 0.85f), Offset(shFrontTopL.x, shFrontTopL.y), Offset(shFrontTopR.x, shFrontTopR.y), 2.4f)

  // 5. Draw Shelf Coins (sorted back-to-front by worldY, elevated at z = shelfZ or falling from chute!)
  val shelfCoins = cabinet.coins.filter { it.onShelf }.sortedBy { it.y }
  for (coin in shelfCoins) {
    val dropZ = shelfZ + (1f - coin.dropProgress) * 0.24f
    draw3DCoin(coin, w, h, dropZ, palette, textPaint)
  }

  // 6. Depth-Sorted Painter's Pass on Lower Deck (Deck Coins + 3D Coin Towers + 3D Foil Cards)
  val deckItems = ArrayList<Pair<Float, Any>>(cabinet.coins.size + cabinet.towers.size + cabinet.cards.size)
  cabinet.coins.forEach { if (!it.onShelf) deckItems.add(it.y to it) }
  cabinet.cards.forEach { deckItems.add((it.y + 0.008f) to it) }
  cabinet.towers.forEach { deckItems.add((it.y + 0.015f) to it) }
  deckItems.sortBy { it.first }

  for ((_, item) in deckItems) {
    when (item) {
      is PusherCoinState -> {
        val dropZ = (1f - item.dropProgress) * 0.20f
        draw3DCoin(item, w, h, dropZ, palette, textPaint)
      }
      is PusherCardState -> draw3DPrizeCard(item, w, h, textPaint)
      is PusherTowerState -> draw3DCoinTower(item, w, h, palette, textPaint)
    }
  }

  // 7. Sparks & Floating 3D Score Callouts
  for (sp in cabinet.sparks) {
    val p = project3D(w, h, sp.x, sp.y, 0.05f)
    drawCircle(
      color = Color(sp.colorHex).copy(alpha = sp.life.coerceIn(0f, 1f)),
      radius = (3f + sp.life * 2.5f) * p.scale,
      center = Offset(p.x, p.y),
    )
  }

  for (pop in cabinet.popups) {
    val p = project3D(w, h, pop.x, pop.y, 0.14f)
    val col = if (pop.isGold) palette.coinGold else Color.White
    textPaint.textSize = (h * 0.062f).coerceIn(18f, 30f)
    textPaint.color = Color.Black.copy(alpha = pop.life * 0.85f).toArgb()
    drawContext.canvas.nativeCanvas.drawText(pop.text, p.x + 2f, p.y + 2f, textPaint)
    textPaint.color = col.copy(alpha = pop.life).toArgb()
    drawContext.canvas.nativeCanvas.drawText(pop.text, p.x, p.y, textPaint)
  }

  // Coin Shower Banner
  if (cabinet.showerBannerSec > 0f) {
    textPaint.textSize = (h * 0.075f).coerceIn(22f, 36f)
    textPaint.color = Color(0xFFE879F9).toArgb()
    drawContext.canvas.nativeCanvas.drawText("★ COIN SHOWER! ★", w * 0.5f, h * 0.42f, textPaint)
  }
}

private fun DrawScope.draw3DCoin(
  coin: PusherCoinState,
  w: Float,
  h: Float,
  worldZ: Float,
  palette: CoinPusherPaletteId,
  textPaint: Paint,
) {
  val p = project3D(w, h, coin.x, coin.y, worldZ)
  val rx = coin.radius * w * 0.90f * p.scale
  val ry = rx * 0.56f
  val thickness = (rx * 0.30f).coerceIn(3f, 9f)

  val (topColor, rimColor, label) =
    when (coin.kind) {
      PusherTokenKind.STANDARD -> Triple(palette.coinGold, palette.coinRim, "")
      PusherTokenKind.GOLD_2X -> Triple(Color(0xFFFEF08A), Color(0xFFD97706), "2×")
      PusherTokenKind.MEGA_COIN -> Triple(Color(0xFF38BDF8), Color(0xFF0369A1), "MEGA")
      PusherTokenKind.BUMPER_WALL -> Triple(Color(0xFF22D3EE), Color(0xFF0E7490), "RAIL")
      PusherTokenKind.COIN_SHOWER -> Triple(Color(0xFFE879F9), Color(0xFF86198F), "RAIN")
    }

  // Soft 3D contact shadow on deck beneath coin
  drawOval(
    color = Color.Black.copy(alpha = 0.28f),
    topLeft = Offset(p.x - rx * 0.95f, p.y - ry * 0.5f + thickness + 2f),
    size = Size(rx * 1.9f, ry * 1.7f),
  )

  // Extruded 3D Cylindrical Rim Side Wall
  drawOval(
    color = rimColor,
    topLeft = Offset(p.x - rx, p.y - ry + thickness),
    size = Size(rx * 2f, ry * 2f),
  )
  drawRect(
    color = rimColor,
    topLeft = Offset(p.x - rx, p.y),
    size = Size(rx * 2f, thickness),
  )

  // Top Metallic Coin Face
  drawOval(
    brush =
      Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.65f), topColor, rimColor),
        center = Offset(p.x - rx * 0.28f, p.y - ry * 0.28f),
        radius = rx * 1.45f,
      ),
    topLeft = Offset(p.x - rx, p.y - ry),
    size = Size(rx * 2f, ry * 2f),
  )
  // Inner Embossed Ring
  drawOval(
    color = rimColor.copy(alpha = 0.65f),
    topLeft = Offset(p.x - rx * 0.72f, p.y - ry * 0.72f),
    size = Size(rx * 1.44f, ry * 1.44f),
    style = Stroke(width = 1.4f),
  )

  if (label.isNotEmpty()) {
    textPaint.textSize = (rx * 0.56f).coerceIn(10f, 18f)
    textPaint.color = Color.Black.toArgb()
    drawContext.canvas.nativeCanvas.drawText(label, p.x, p.y + textPaint.textSize * 0.34f, textPaint)
  }
}

private fun DrawScope.draw3DCoinTower(
  tower: PusherTowerState,
  w: Float,
  h: Float,
  palette: CoinPusherPaletteId,
  textPaint: Paint,
) {
  val baseP = project3D(w, h, tower.x, tower.y, 0f)
  val rx = tower.radius * w * 0.90f * baseP.scale
  val ry = rx * 0.56f
  val layerStepPx = (rx * 0.24f).coerceIn(3.5f, 7.5f)
  val tiltRad = tower.tiltDeg * (PI / 180.0)
  val leanPerLayer = sin(tiltRad).toFloat() * layerStepPx * 1.15f

  // Shadow under tower base
  drawOval(
    color = Color.Black.copy(alpha = 0.42f),
    topLeft = Offset(baseP.x - rx * 1.15f, baseP.y - ry * 0.6f + 4f),
    size = Size(rx * 2.3f, ry * 2.0f),
  )

  // Stack 3D cylindrical coins vertically bottom-to-top!
  var topCx = baseP.x
  var topCy = baseP.y
  for (layer in 0 until tower.stackHeight) {
    val cx = baseP.x + leanPerLayer * layer
    val cy = baseP.y - layerStepPx * layer
    topCx = cx
    topCy = cy
    val isEven = layer % 2 == 0
    val topCol = if (isEven) palette.coinGold else Color(0xFFFEF08A)
    val rimCol = if (isEven) palette.coinRim else Color(0xFFD97706)

    drawOval(rimCol, Offset(cx - rx, cy - ry + layerStepPx * 0.85f), Size(rx * 2f, ry * 2f))
    drawOval(topCol, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))
    drawOval(rimCol.copy(alpha = 0.55f), Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f), style = Stroke(1.3f))
  }

  // Crown Height Badge ("×6") floating on top of the 3D tower!
  val badgeR = (rx * 0.62f).coerceIn(11f, 18f)
  drawCircle(Color(0xFF0F172A), badgeR, Offset(topCx, topCy - badgeR * 0.45f))
  drawCircle(palette.coinGold, badgeR, Offset(topCx, topCy - badgeR * 0.45f), style = Stroke(2f))
  textPaint.textSize = (badgeR * 1.05f).coerceIn(11f, 17f)
  textPaint.color = palette.coinGold.toArgb()
  drawContext.canvas.nativeCanvas.drawText("×${tower.stackHeight}", topCx, topCy - badgeR * 0.45f + textPaint.textSize * 0.35f, textPaint)
}

private fun DrawScope.draw3DPrizeCard(
  card: PusherCardState,
  w: Float,
  h: Float,
  textPaint: Paint,
) {
  val p = project3D(w, h, card.x, card.y, 0.015f)
  val cardW = CoinPusherEngine.CARD_RADIUS * 1.95f * w * 0.90f * p.scale
  val cardH = cardW * 0.74f
  val suitColor = Color(card.suit.colorHex)
  val rad = card.angleDeg * (PI / 180.0)
  val cosA = cos(rad).toFloat()
  val sinA = sin(rad).toFloat()

  fun rotPt(lx: Float, ly: Float, yOffset: Float = 0f): Offset =
    Offset(p.x + lx * cosA - ly * sinA, p.y + lx * sinA + ly * cosA + yOffset)

  val hw = cardW * 0.5f
  val hh = cardH * 0.5f

  // 3D Extruded Card Drop Shadow & Thickness Edge
  val thickness = 4.5f * p.scale
  val edgePath =
    Path().apply {
      val c1 = rotPt(-hw, -hh, thickness)
      val c2 = rotPt(hw, -hh, thickness)
      val c3 = rotPt(hw, hh, thickness)
      val c4 = rotPt(-hw, hh, thickness)
      moveTo(c1.x, c1.y); lineTo(c2.x, c2.y); lineTo(c3.x, c3.y); lineTo(c4.x, c4.y); close()
    }
  drawPath(edgePath, color = Color.Black.copy(alpha = 0.55f))

  // Foil Card Top Face
  val facePath =
    Path().apply {
      val c1 = rotPt(-hw, -hh)
      val c2 = rotPt(hw, -hh)
      val c3 = rotPt(hw, hh)
      val c4 = rotPt(-hw, hh)
      moveTo(c1.x, c1.y); lineTo(c2.x, c2.y); lineTo(c3.x, c3.y); lineTo(c4.x, c4.y); close()
    }
  drawPath(
    facePath,
    brush = Brush.linearGradient(listOf(Color(0xFF1E293B), suitColor.copy(alpha = 0.85f), Color(0xFF0F172A))),
  )
  drawPath(facePath, color = Color.White.copy(alpha = 0.90f), style = Stroke(width = 2.2f))

  // Foil Emblem Label
  textPaint.textSize = (cardW * 0.25f).coerceIn(11f, 18f)
  textPaint.color = Color.White.toArgb()
  drawContext.canvas.nativeCanvas.drawText(card.suit.shortTag, p.x, p.y + textPaint.textSize * 0.34f, textPaint)
}
