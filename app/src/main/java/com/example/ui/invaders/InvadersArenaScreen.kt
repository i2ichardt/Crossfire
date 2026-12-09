package com.example.ui.invaders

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.invaders.InvadersEngine
import com.example.invaders.InvadersSnapshot
import com.example.invaders.SectorSnapshot
import com.example.model.GameMode
import com.example.model.InvadersModeVariant
import com.example.model.InvadersPaletteId
import com.example.model.InvadersSettings
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun InvadersArenaScreen(
  settings: InvadersSettings,
  snapshot: InvadersSnapshot,
  onPilotInput: (isP1: Boolean, targetX: Float?, firing: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val oppLabel = if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(pal.spaceBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (snapshot.variant == InvadersModeVariant.VERSUS_DUEL && snapshot.rivalSector != null) {
        // Split Dual-Sector Competitive Duel
        SectorCanvasPanel(
          label = oppLabel,
          score = snapshot.p2Score,
          lives = snapshot.rivalSector.p2Lives,
          wave = snapshot.rivalSector.wave,
          targetWaves = snapshot.targetWaves,
          sector = snapshot.rivalSector,
          showP1Ship = false,
          showP2Ship = true,
          accent = pal.p2Color,
          palette = pal,
          isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
          rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
          testTag = "invaders_p2_sector",
          onPilotInput = { tx, firing -> onPilotInput(false, tx, firing) },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )

        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.7f))
              .border(1.5.dp, pal.shieldColor.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("$oppLabel ${snapshot.p2Score}", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.p2Color)
          Text("VERSUS WAVE ${snapshot.currentWave}/${snapshot.targetWaves}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = pal.ufoColor)
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("P1 ${snapshot.p1Score}", style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.p1Color)
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onPauseClick, modifier = Modifier.minimumInteractiveComponentSize().testTag("invaders_pause_btn")) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
            }
          }
        }

        SectorCanvasPanel(
          label = "P1",
          score = snapshot.p1Score,
          lives = snapshot.primarySector.p1Lives,
          wave = snapshot.primarySector.wave,
          targetWaves = snapshot.targetWaves,
          sector = snapshot.primarySector,
          showP1Ship = true,
          showP2Ship = false,
          accent = pal.p1Color,
          palette = pal,
          isInteractive = true,
          rotated180 = false,
          testTag = "invaders_p1_sector",
          onPilotInput = { tx, firing -> onPilotInput(true, tx, firing) },
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      } else {
        // Shared Battlefield (Co-Op Wave or Score Hunter) with Top P2 Slide Bar & Bottom P1 Slide Bar
        val isCoop = snapshot.variant == InvadersModeVariant.COOP_DEFENSE

        // Top HUD + P2 Touch Control Pad (in 2P Local)
        PilotControlStrip(
          label = oppLabel,
          subLabel =
            if (isCoop) {
              "TEAM ${snapshot.teamScore} · ❤️${snapshot.primarySector.p2Lives}"
            } else {
              "${snapshot.p2Score} PTS · ❤️${snapshot.primarySector.p2Lives}"
            },
          hint = if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) "SLIDE & HOLD TO FIRE" else "CPU WINGMAN ACTIVE",
          accent = pal.p2Color,
          palette = pal,
          isInteractive = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
          rotated180 = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
          showPause = settings.gameMode == GameMode.TWO_PLAYER_LOCAL,
          onPauseClick = onPauseClick,
          testTag = "invaders_p2_strip",
          onPilotInput = { tx, firing -> onPilotInput(false, tx, firing) },
        )

        // Central Shared Starfield Canvas
        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .background(pal.spaceBg)
              .border(2.dp, pal.shieldColor.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
        ) {
          Canvas(
            modifier =
              Modifier
                .fillMaxSize()
                .testTag("invaders_shared_canvas")
                .pointerInput(Unit) {
                  awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val tx = (down.position.x / size.width.coerceAtLeast(1)).coerceIn(0.06f, 0.94f)
                    onPilotInput(true, tx, true)
                    while (true) {
                      val ev = awaitPointerEvent()
                      val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                      val cx = (ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0.06f, 0.94f)
                      onPilotInput(true, cx, ch.pressed)
                      if (!ch.pressed) break
                    }
                    onPilotInput(true, null, false)
                  }
                },
          ) {
            drawSectorContents(
              sector = snapshot.primarySector,
              showP1Ship = true,
              showP2Ship = true,
              palette = pal,
            )
          }

          Row(
            modifier =
              Modifier
                .align(Alignment.TopCenter)
                .padding(top = 6.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.60f))
                .padding(horizontal = 10.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = if (isCoop) "CO-OP WAVE ${snapshot.currentWave}/${snapshot.targetWaves}" else "WAVE ${snapshot.currentWave}/${snapshot.targetWaves}",
              style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
              color = pal.shieldColor,
            )
            if (isCoop) {
              Text("SQUAD ${snapshot.teamScore}", style = MonoTabularStyle.copy(fontSize = 11.sp), color = pal.alienBot)
            }
          }
        }

        // Bottom P1 Control Pad
        PilotControlStrip(
          label = "P1",
          subLabel = "${snapshot.p1Score} PTS · ❤️${snapshot.primarySector.p1Lives}",
          hint = "SLIDE & HOLD TO FIRE",
          accent = pal.p1Color,
          palette = pal,
          isInteractive = true,
          rotated180 = false,
          showPause = true,
          onPauseClick = onPauseClick,
          testTag = "invaders_p1_strip",
          onPilotInput = { tx, firing -> onPilotInput(true, tx, firing) },
        )
      }
    }
  }
}

@Composable
private fun PilotControlStrip(
  label: String,
  subLabel: String,
  hint: String,
  accent: Color,
  palette: InvadersPaletteId,
  isInteractive: Boolean,
  rotated180: Boolean,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  testTag: String,
  onPilotInput: (targetX: Float?, firing: Boolean) -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(68.dp)
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0F172A))
        .border(2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
        .testTag(testTag)
        .pointerInput(isInteractive, rotated180) {
          if (!isInteractive) return@pointerInput
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val normDown = (down.position.x / size.width.coerceAtLeast(1)).let { if (rotated180) 1f - it else it }.coerceIn(0.06f, 0.94f)
            onPilotInput(normDown, true)
            while (true) {
              val ev = awaitPointerEvent()
              val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
              val normX = (ch.position.x / size.width.coerceAtLeast(1)).let { if (rotated180) 1f - it else it }.coerceIn(0.06f, 0.94f)
              onPilotInput(normX, ch.pressed)
              if (!ch.pressed) break
            }
            onPilotInput(null, false)
          }
        }
        .padding(horizontal = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 17.sp), color = accent)
      Text(subLabel, style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color.White)
    }
    Text(hint, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = palette.shieldColor)
    if (showPause) {
      IconButton(onClick = onPauseClick, modifier = Modifier.minimumInteractiveComponentSize()) {
        Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
      }
    } else {
      Spacer(Modifier.width(24.dp))
    }
  }
}

@Composable
private fun SectorCanvasPanel(
  label: String,
  score: Int,
  lives: Int,
  wave: Int,
  targetWaves: Int,
  sector: SectorSnapshot,
  showP1Ship: Boolean,
  showP2Ship: Boolean,
  accent: Color,
  palette: InvadersPaletteId,
  isInteractive: Boolean,
  rotated180: Boolean,
  testTag: String,
  onPilotInput: (targetX: Float?, firing: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(18.dp))
        .background(palette.spaceBg)
        .border(2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(18.dp)),
  ) {
    Canvas(
      modifier =
        Modifier
          .fillMaxSize()
          .testTag(testTag)
          .pointerInput(isInteractive) {
            if (!isInteractive) return@pointerInput
            awaitEachGesture {
              val down = awaitFirstDown(requireUnconsumed = false)
              val tx = (down.position.x / size.width.coerceAtLeast(1)).coerceIn(0.06f, 0.94f)
              onPilotInput(tx, true)
              while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                val cx = (ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0.06f, 0.94f)
                onPilotInput(cx, ch.pressed)
                if (!ch.pressed) break
              }
              onPilotInput(null, false)
            }
          },
    ) {
      drawSectorContents(
        sector = sector,
        showP1Ship = showP1Ship,
        showP2Ship = showP2Ship,
        palette = palette,
      )
    }

    Row(
      modifier =
        Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color.Black.copy(alpha = 0.62f))
          .padding(horizontal = 8.dp, vertical = 3.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(label, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = accent)
      Text("W$wave/$targetWaves", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White)
      Text("❤️$lives", style = MonoTabularStyle.copy(fontSize = 10.sp), color = palette.ufoColor)
      Text("$score", style = MonoTabularStyle.copy(fontSize = 10.sp), color = palette.alienBot)
    }
  }
}

private fun DrawScope.drawSectorContents(
  sector: SectorSnapshot,
  showP1Ship: Boolean,
  showP2Ship: Boolean,
  palette: InvadersPaletteId,
) {
  val w = size.width
  val h = size.height
  val scaleY = h / InvadersEngine.SECTOR_H

  // Faint starfield dots
  for (i in 0..16) {
    val sx = ((i * 73 + 19) % 100) / 100f * w
    val sy = ((i * 41 + 11) % 100) / 100f * h
    drawCircle(Color.White.copy(alpha = 0.25f), 1.5.dp.toPx(), Offset(sx, sy))
  }

  // Mystery UFO
  sector.ufoX?.let { ux ->
    val cx = ux * w
    val cy = 0.055f * scaleY
    drawOval(palette.ufoColor, Offset(cx - 18.dp.toPx(), cy - 7.dp.toPx()), Size(36.dp.toPx(), 14.dp.toPx()))
    drawCircle(Color.White, 5.dp.toPx(), Offset(cx, cy - 5.dp.toPx()))
  }

  // Destructible shields
  for (cell in sector.bunkers) {
    val alpha = cell.hp / 3f
    drawRect(
      color = palette.shieldColor.copy(alpha = (0.35f + alpha * 0.65f).coerceIn(0f, 1f)),
      topLeft = Offset(cell.x * w, cell.y * scaleY),
      size = Size(cell.w * w - 1f, cell.h * scaleY - 1f),
    )
  }

  // Pixel Invaders
  for (a in sector.aliens) {
    val col =
      when (a.tier) {
        0 -> palette.alienTop
        1 -> palette.alienMid
        3 -> palette.ufoColor
        else -> palette.alienBot
      }
    val ax = a.x * w
    val ay = a.y * scaleY
    val aw = InvadersEngine.ALIEN_W * w * 0.85f
    val ah = InvadersEngine.ALIEN_H * scaleY * 0.85f
    // Pixel-block invader silhouette with animated legs
    drawRect(col, Offset(ax - aw * 0.5f, ay - ah * 0.35f), Size(aw, ah * 0.55f))
    drawRect(col, Offset(ax - aw * 0.3f, ay - ah * 0.52f), Size(aw * 0.6f, ah * 0.22f))
    val legShift = if (sector.animFrame == 0) 0.35f else 0.18f
    drawRect(col, Offset(ax - aw * legShift, ay + ah * 0.20f), Size(aw * 0.16f, ah * 0.22f))
    drawRect(col, Offset(ax + aw * (legShift - 0.16f), ay + ah * 0.20f), Size(aw * 0.16f, ah * 0.22f))
    // Eyes
    drawRect(Color.Black, Offset(ax - aw * 0.22f, ay - ah * 0.16f), Size(aw * 0.14f, ah * 0.16f))
    drawRect(Color.Black, Offset(ax + aw * 0.08f, ay - ah * 0.16f), Size(aw * 0.14f, ah * 0.16f))
  }

  // Laser bolts
  for (b in sector.bolts) {
    val bx = b.x * w
    val by = b.y * scaleY
    val col =
      when {
        b.isEnemy -> palette.ufoColor
        b.fromP1 -> palette.p1Color
        else -> palette.p2Color
      }
    drawRect(col, Offset(bx - 2.dp.toPx(), by - 7.dp.toPx()), Size(4.dp.toPx(), 14.dp.toPx()))
  }

  // Player Cannons
  fun drawCannon(cxNorm: Float, lives: Int, invuln: Float, color: Color) {
    if (lives <= 0) return
    if (invuln > 0f && ((invuln * 16f).toInt() % 2 == 0)) return
    val cx = cxNorm * w
    val cy = InvadersEngine.SHIP_Y * scaleY
    val sw = InvadersEngine.SHIP_W * w
    drawRect(color, Offset(cx - sw * 0.5f, cy), Size(sw, 11.dp.toPx()))
    drawRect(color, Offset(cx - sw * 0.18f, cy - 8.dp.toPx()), Size(sw * 0.36f, 8.dp.toPx()))
    drawRect(Color.White, Offset(cx - 2.dp.toPx(), cy - 13.dp.toPx()), Size(4.dp.toPx(), 6.dp.toPx()))
  }

  if (showP1Ship) drawCannon(sector.p1X, sector.p1Lives, sector.invulnP1, palette.p1Color)
  if (showP2Ship) drawCannon(sector.p2X, sector.p2Lives, sector.invulnP2, palette.p2Color)
}
