package com.example.ui.monty

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FiveCardMontySettings
import com.example.model.GameMode
import com.example.model.MontyPaletteId
import com.example.model.MontyTurnMode
import com.example.monty.FiveCardMontySnapshot
import com.example.monty.MontyCardKind
import com.example.monty.MontyPhase
import com.example.monty.MontyPlayerSnapshot
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrPlayingCard
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FiveCardMontyArenaScreen(
  settings: FiveCardMontySettings,
  snapshot: FiveCardMontySnapshot,
  onPickSlot: (Int) -> Unit,
  onToggleTurnMode: (MontyTurnMode) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val activePlayer = snapshot.players.firstOrNull { it.seatIndex == snapshot.activePickerSeat }
  val shouldFlipForP2 =
    isTwoPlayer &&
      settings.turnMode == MontyTurnMode.ROTATE_TO_FACE &&
      snapshot.phase == MontyPhase.PICK &&
      activePlayer?.isHumanP2 == true

  val animatedRotation by animateFloatAsState(
    targetValue = if (shouldFlipForP2) 180f else 0f,
    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
    label = "montyTableRotation",
  )

  val canHumanPick =
    snapshot.phase == MontyPhase.PICK &&
      snapshot.winnerSeat == null &&
      activePlayer?.isHuman == true

  val latestCanPick by rememberUpdatedState(canHumanPick)
  val latestOnPickSlot by rememberUpdatedState(onPickSlot)
  val pbr = rememberPbrMaterials()

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.feltTop, pal.feltBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .widthIn(max = 580.dp)
          .graphicsLayer { rotationZ = animatedRotation }
          .padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // TOP HEADER BANNER
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.5.dp, pal.goldAccent.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          val phaseText =
            when (snapshot.phase) {
              MontyPhase.PEEK -> "ROUND ${snapshot.roundNumber} · PEEK (${String.format("%.1f", snapshot.phaseTimerSec.coerceAtLeast(0f))}s)"
              MontyPhase.SHUFFLE -> "SHUFFLING (${snapshot.swapsRemaining + 1} SWAPS LEFT)"
              MontyPhase.PICK -> "PICK A CARD · LAST ONE STANDING WINS"
              MontyPhase.REVEAL_PICK -> "CARD REVEALED!"
              MontyPhase.ROUND_CLEAR -> "ROUND ${snapshot.roundNumber} COMPLETE"
            }
          Text(phaseText, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = pal.goldAccent)
          Text(snapshot.statusBanner, style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = Color.White, maxLines = 1)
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
                      if (settings.turnMode == MontyTurnMode.ROTATE_TO_FACE) MontyTurnMode.PASS_AND_PLAY
                      else MontyTurnMode.ROTATE_TO_FACE
                    onToggleTurnMode(next)
                  }
                  .padding(horizontal = 8.dp, vertical = 6.dp)
                  .testTag("monty_turn_mode_toggle"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Filled.ScreenRotation, contentDescription = "Toggle Turn Rotation", tint = pal.goldAccent, modifier = Modifier.size(14.dp))
              Text(
                if (settings.turnMode == MontyTurnMode.ROTATE_TO_FACE) "ROTATE" else "PASS",
                style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = pal.goldAccent,
              )
            }
          }
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("monty_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause 5-Card Monty", tint = Color.White)
          }
        }
      }

      // SURVIVOR SEATS STRIP (2 OR 4 PLAYERS)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        snapshot.players.forEach { p ->
          MontySeatChip(
            player = p,
            isActivePicker = snapshot.phase == MontyPhase.PICK && snapshot.activePickerSeat == p.seatIndex,
            palette = pal,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // 5-CARD MONTY FELT TABLE CANVAS (ANIMATED CURVED SWAPS + INTERACTIVE 5 SLOTS)
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.radialGradient(listOf(pal.feltTop, pal.feltBot)))
            .border(4.dp, pal.woodRim, RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(
          modifier =
            Modifier
              .fillMaxSize()
              .testTag("monty_table_canvas")
              .pointerInput(Unit) {
                detectTapGestures { offset ->
                  if (!latestCanPick) return@detectTapGestures
                  val w = size.width
                  val h = size.height
                  if (offset.y in (h * 0.16f)..(h * 0.84f)) {
                    val slot = ((offset.x / w) * 5f).toInt().coerceIn(0, 4)
                    latestOnPickSlot(slot)
                  }
                }
              },
        ) {
          val w = size.width
          val h = size.height

          // 1. PBR Hardwood Table Rail + Recessed Casino Baize Felt
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.WOOD,
            tintColor = pal.woodRim,
            tintAlpha = 0.52f,
            cornerRadius = 22.dp.toPx(),
            keyLightStrength = 0.18f,
            aoVignetteStrength = 0.45f,
          )
          val inset = 12.dp.toPx()
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.FELT,
            tintColor = pal.feltTop,
            tintAlpha = 0.42f,
            topLeft = Offset(inset, inset),
            rectSize = Size(w - inset * 2f, h - inset * 2f),
            cornerRadius = 18.dp.toPx(),
            keyLightStrength = 0.24f,
            aoVignetteStrength = 0.36f,
          )

          // Inner brass/gold felt inlay oval
          drawRoundRect(
            color = pal.goldAccent.copy(alpha = 0.40f),
            topLeft = Offset(w * 0.055f, h * 0.08f),
            size = Size(w * 0.89f, h * 0.84f),
            cornerRadius = CornerRadius(32f, 32f),
            style = Stroke(width = 3f),
          )

          // 5 Slot Pedestals
          val cardW = w * 0.168f
          val cardH = cardW * 1.48f
          for (s in 0 until 5) {
            val cx = (0.10f + s * 0.20f) * w
            val cy = h * 0.50f
            drawRoundRect(
              color = Color.Black.copy(alpha = 0.28f),
              topLeft = Offset(cx - cardW * 0.5f, cy - cardH * 0.5f),
              size = Size(cardW, cardH),
              cornerRadius = CornerRadius(14f, 14f),
              style = Stroke(width = 2.5f),
            )
          }

          // Render the 5 PBR Foil-Embossed Cards (arc height lifts shadow!)
          val ordered = snapshot.cards.sortedBy { abs(it.visualYArc) }
          for (card in ordered) {
            val arcLift = abs(card.visualYArc)
            val cx = card.visualX01 * w
            val cy = h * (0.50f - card.visualYArc * 0.45f)
            val topLeft = Offset(cx - cardW * 0.5f, cy - cardH * 0.5f)
            val cSize = Size(cardW, cardH)
            val shadowDist = 5f + arcLift * 24f

            if (card.faceUp) {
              val trim =
                when (card.kind) {
                  MontyCardKind.ROYAL_QUEEN -> pal.goldAccent
                  MontyCardKind.SAFE_GEM -> Color(0xFF10B981)
                  MontyCardKind.SKULL_TRAP -> pal.skullRed
                }
              drawPbrPlayingCard(
                topLeft = topLeft,
                rectSize = cSize,
                cornerRadius = 14f,
                isFaceUp = true,
                faceTint = Color(0xFFFFFBF2),
                backTint = pal.cardBack,
                borderAccent = trim,
                borderWidth = 4f,
                shadowOffset = Offset(shadowDist * 0.6f, shadowDist),
              )
              drawMontyCardSymbol(card.kind, Offset(cx, cy), cardW * 0.34f, pal)
            } else {
              val highlightRim = if (canHumanPick && card.pickedBySeat == null) pal.goldAccent else Color.White.copy(alpha = 0.55f)
              drawPbrPlayingCard(
                topLeft = topLeft,
                rectSize = cSize,
                cornerRadius = 14f,
                isFaceUp = false,
                faceTint = Color(0xFFFFFBF2),
                backTint = pal.cardBack,
                borderAccent = highlightRim,
                borderWidth = if (canHumanPick && card.pickedBySeat == null) 4f else 2.2f,
                shadowOffset = Offset(shadowDist * 0.6f, shadowDist),
              )
              // Card back diamond emblem
              val er = cardW * 0.24f
              val diamond = Path().apply {
                moveTo(cx, cy - er * 1.2f)
                lineTo(cx + er, cy)
                lineTo(cx, cy + er * 1.2f)
                lineTo(cx - er, cy)
                close()
              }
              drawPath(diamond, pal.goldAccent.copy(alpha = 0.72f), style = Stroke(3f, join = StrokeJoin.Round))
              drawCircle(pal.goldAccent.copy(alpha = 0.82f), er * 0.25f, Offset(cx, cy))
            }
          }
        }
      }

      // FOOTER LEGEND & ACCESSIBLE SLOT TAP BUTTONS FOR PRECISION PICKING
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.52f))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        if (canHumanPick) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (slot in 0 until 5) {
              val taken = snapshot.cards.firstOrNull { it.currentSlot == slot }?.pickedBySeat != null
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (taken) Color.White.copy(alpha = 0.05f) else pal.goldAccent.copy(alpha = 0.22f))
                    .border(1.5.dp, if (taken) Color.White.copy(alpha = 0.15f) else pal.goldAccent, RoundedCornerShape(10.dp))
                    .clickable(enabled = !taken) { onPickSlot(slot) }
                    .testTag("monty_pick_slot_$slot"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  if (taken) "TAKEN" else "CARD ${slot + 1}",
                  style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                  color = if (taken) Color(0xFF64748B) else pal.goldAccent,
                )
              }
            }
          }
        } else {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("QUEEN: +SHIELD & 150", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = pal.goldAccent)
            Text("GEM: SAFE +50", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color(0xFF34D399))
            Text("SKULL: -1 HEART", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = pal.skullRed)
          }
        }
      }
    }
  }
}

@Composable
private fun MontySeatChip(
  player: MontyPlayerSnapshot,
  isActivePicker: Boolean,
  palette: MontyPaletteId,
  modifier: Modifier = Modifier,
) {
  val accent =
    when {
      player.eliminated -> Color(0xFF64748B)
      player.isP1 -> palette.p1Color
      player.isHumanP2 -> palette.p2Color
      else -> palette.goldAccent
    }

  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(if (player.eliminated) Color.Black.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.58f))
        .border(if (isActivePicker) 2.dp else 1.dp, if (isActivePicker) palette.goldAccent else accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
        .padding(horizontal = 6.dp, vertical = 5.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
      Text(
        player.name,
        style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
        color = accent,
        maxLines = 1,
      )
      if (player.hasShield && !player.eliminated) {
        Icon(Icons.Filled.Shield, contentDescription = "Shielded", tint = palette.goldAccent, modifier = Modifier.size(11.dp))
      }
    }
    if (player.eliminated) {
      Text("OUT", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = palette.skullRed)
    } else {
      Text("❤️".repeat(player.lives) + " · ${player.score}", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1)
    }
  }
}

private fun DrawScope.drawMontyCardSymbol(
  kind: MontyCardKind,
  center: Offset,
  r: Float,
  pal: MontyPaletteId,
) {
  when (kind) {
    MontyCardKind.ROYAL_QUEEN -> {
      val crown = Path().apply {
        moveTo(center.x - r, center.y + r * 0.58f)
        lineTo(center.x - r * 1.05f, center.y - r * 0.46f)
        lineTo(center.x - r * 0.42f, center.y + r * 0.04f)
        lineTo(center.x, center.y - r * 0.78f)
        lineTo(center.x + r * 0.42f, center.y + r * 0.04f)
        lineTo(center.x + r * 1.05f, center.y - r * 0.46f)
        lineTo(center.x + r, center.y + r * 0.58f)
        close()
      }
      drawPath(crown, pal.goldAccent)
      drawPath(crown, Color(0xFF78350F), style = Stroke(3f, join = StrokeJoin.Round))
      drawCircle(Color(0xFFEF4444), r * 0.18f, Offset(center.x, center.y + r * 0.22f))
    }
    MontyCardKind.SAFE_GEM -> {
      val gem = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.84f, center.y)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.84f, center.y)
        close()
      }
      drawPath(gem, Color(0xFF10B981))
      drawPath(gem, Color(0xFF064E3B), style = Stroke(3f, join = StrokeJoin.Round))
      drawCircle(Color(0xFFA7F3D0), r * 0.25f, Offset(center.x - r * 0.16f, center.y - r * 0.20f))
    }
    MontyCardKind.SKULL_TRAP -> {
      // Bold skull + crossbones icon
      drawLine(pal.skullRed, Offset(center.x - r * 0.9f, center.y - r * 0.9f), Offset(center.x + r * 0.9f, center.y + r * 0.9f), 5f, StrokeCap.Round)
      drawLine(pal.skullRed, Offset(center.x + r * 0.9f, center.y - r * 0.9f), Offset(center.x - r * 0.9f, center.y + r * 0.9f), 5f, StrokeCap.Round)
      drawCircle(Color(0xFF1E293B), r * 0.68f, center)
      drawCircle(pal.skullRed, r * 0.68f, center, style = Stroke(3f))
      drawCircle(pal.skullRed, r * 0.16f, Offset(center.x - r * 0.24f, center.y - r * 0.08f))
      drawCircle(pal.skullRed, r * 0.16f, Offset(center.x + r * 0.24f, center.y - r * 0.08f))
    }
  }
}
