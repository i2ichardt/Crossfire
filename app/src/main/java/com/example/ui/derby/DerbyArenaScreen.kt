package com.example.ui.derby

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.derby.DerbyHorseSnapshot
import com.example.derby.DerbyPhase
import com.example.derby.DerbyPlayerBetSnapshot
import com.example.derby.DerbySnapshot
import com.example.model.DerbyPaletteId
import com.example.model.DerbySettings
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale
import kotlin.math.sin

private val HORSE_SILK_COLORS =
  listOf(
    Color(0xFF38BDF8),
    Color(0xFFFB7185),
    Color(0xFFFACC15),
    Color(0xFF4ADE80),
  )

@Composable
fun DerbyArenaScreen(
  settings: DerbySettings,
  snapshot: DerbySnapshot,
  onSelectHorse: (isP1: Boolean, horseIndex: Int) -> Unit,
  onSelectWager: (isP1: Boolean, amount: Int) -> Unit,
  onLockBet: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.turfDark, Color(0xFF0F172A))))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // P2 / CPU Deck at Top (rotated 180° in 2P Face-Off)
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        DerbyPlayerBar(
          label = oppLabel,
          player = snapshot.p2,
          horses = snapshot.horses,
          accent = pal.p2Color,
          gold = pal.goldColor,
        )
        if (isTwoPlayer && snapshot.phase == DerbyPhase.BETTING) {
          DerbyBetPanel(
            player = snapshot.p2,
            horses = snapshot.horses,
            accent = pal.p2Color,
            gold = pal.goldColor,
            tagPrefix = "derby_p2",
            onSelectHorse = { onSelectHorse(false, it) },
            onSelectWager = { onSelectWager(false, it) },
            onLockBet = { onLockBet(false) },
          )
        }
      }

      // Center Phase Timer & Race Header
      DerbyCenterHud(snapshot = snapshot, palette = pal, onPauseClick = onPauseClick)

      // Center Content: STUDY CLUES vs RACING TRACK
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .border(2.dp, pal.goldColor.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(10.dp),
      ) {
        when (snapshot.phase) {
          DerbyPhase.STUDY -> {
            DerbyStudyBoard(
              horses = snapshot.horses,
              clues = snapshot.clues,
              palette = pal,
              isTwoPlayer = isTwoPlayer,
            )
          }
          DerbyPhase.BETTING -> {
            DerbyProgramSummary(
              horses = snapshot.horses,
              palette = pal,
              timeLeft = snapshot.phaseTimeLeftSec,
            )
          }
          DerbyPhase.RACING, DerbyPhase.RACE_RESULT -> {
            DerbyRaceTrackCanvas(
              horses = snapshot.horses,
              palette = pal,
              winnerIndex = snapshot.lastWinnerHorseIndex,
            )
          }
        }
      }

      // P1 Betting Deck & Bankroll at Bottom
      if (snapshot.phase == DerbyPhase.BETTING) {
        DerbyBetPanel(
          player = snapshot.p1,
          horses = snapshot.horses,
          accent = pal.p1Color,
          gold = pal.goldColor,
          tagPrefix = "derby_p1",
          onSelectHorse = { onSelectHorse(true, it) },
          onSelectWager = { onSelectWager(true, it) },
          onLockBet = { onLockBet(true) },
        )
      }

      DerbyPlayerBar(
        label = "P1",
        player = snapshot.p1,
        horses = snapshot.horses,
        accent = pal.p1Color,
        gold = pal.goldColor,
      )
    }
  }
}

@Composable
private fun DerbyPlayerBar(
  label: String,
  player: DerbyPlayerBetSnapshot,
  horses: List<DerbyHorseSnapshot>,
  accent: Color,
  gold: Color,
) {
  val pickText =
    player.selectedHorse?.let { idx ->
      val name = horses.getOrNull(idx)?.name ?: "#${idx + 1}"
      if (player.locked) "LOCKED: #${idx + 1} $name (${player.wagerAmount})" else "PICK: #${idx + 1}"
    } ?: "NO PICK YET"
  val deltaText =
    when {
      player.lastDelta > 0 -> " (+${player.lastDelta})"
      player.lastDelta < 0 -> " (${player.lastDelta})"
      else -> ""
    }

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.50f))
        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("$label · ${player.bankroll} PTS$deltaText", style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = accent)
    Text(pickText, style = MonoTabularStyle.copy(fontSize = 11.sp), color = if (player.locked) gold else Color(0xFFCBD5E1))
  }
}

@Composable
private fun DerbyCenterHud(
  snapshot: DerbySnapshot,
  palette: DerbyPaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.62f))
        .border(1.dp, palette.goldColor.copy(alpha = 0.50f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val phaseLabel =
      when (snapshot.phase) {
        DerbyPhase.STUDY -> "STUDY ${String.format(Locale.US, "%.1fs", snapshot.phaseTimeLeftSec)}"
        DerbyPhase.BETTING -> "BET ${String.format(Locale.US, "%.1fs", snapshot.phaseTimeLeftSec)}"
        DerbyPhase.RACING -> "RACE ${snapshot.raceNumber}/${snapshot.totalRaces}"
        DerbyPhase.RACE_RESULT -> "OFFICIAL"
      }
    Text(phaseLabel, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = palette.goldColor)
    Text(
      snapshot.statusBanner,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = Color(0xFFE2E8F0),
      maxLines = 1,
      modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("derby_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Derby", tint = Color.White)
    }
  }
}

@Composable
private fun DerbyStudyBoard(
  horses: List<DerbyHorseSnapshot>,
  clues: List<String>,
  palette: DerbyPaletteId,
  isTwoPlayer: Boolean,
) {
  Column(
    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text("PROGRAM & LOGIC CLUES (MEMORIZE BEFORE BETTING!)", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = palette.goldColor)

    // Compact 4-horse roster
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      horses.forEach { h ->
        val silk = HORSE_SILK_COLORS[h.laneIndex % HORSE_SILK_COLORS.size]
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .background(Color.White.copy(alpha = 0.06f))
              .padding(horizontal = 10.dp, vertical = 5.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("#${h.laneIndex + 1} ${h.name}", style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = silk)
          Text("${h.specialty} · ${h.oddsMult}x", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFFE2E8F0))
        }
      }
    }

    // Text-based Logic Puzzle clues
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color.Black.copy(alpha = 0.45f))
          .border(1.dp, palette.goldColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
          .padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      clues.forEachIndexed { i, text ->
        Text("${i + 1}. $text", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
      }
    }

    if (isTwoPlayer) {
      // Mirrored upside-down clue card so P2 across the table reads easily too!
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = 180f }
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, palette.p2Color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text("P2 VIEW — RACE CLUES", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = palette.p2Color)
        clues.forEachIndexed { i, text ->
          Text("${i + 1}. $text", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color.White)
        }
      }
    }
  }
}

@Composable
private fun DerbyProgramSummary(
  horses: List<DerbyHorseSnapshot>,
  palette: DerbyPaletteId,
  timeLeft: Float,
) {
  Column(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      "CLUES HIDDEN — BETTING WINDOW OPEN!",
      style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
      color = palette.goldColor,
    )
    Text(
      String.format(Locale.US, "GATE LOCKS IN %.1fs", timeLeft),
      style = MonoTabularStyle.copy(fontSize = 13.sp),
      color = Color(0xFFF87171),
    )
    Spacer(Modifier.height(10.dp))
    horses.forEach { h ->
      val silk = HORSE_SILK_COLORS[h.laneIndex % HORSE_SILK_COLORS.size]
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("GATE #${h.laneIndex + 1} · ${h.name}", style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = silk)
        Text("${h.specialty} (${h.oddsMult}x)", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
      }
    }
  }
}

@Composable
private fun DerbyBetPanel(
  player: DerbyPlayerBetSnapshot,
  horses: List<DerbyHorseSnapshot>,
  accent: Color,
  gold: Color,
  tagPrefix: String,
  onSelectHorse: (Int) -> Unit,
  onSelectWager: (Int) -> Unit,
  onLockBet: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.56f))
        .border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
        .padding(8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      horses.forEach { h ->
        val selected = player.selectedHorse == h.laneIndex
        val silk = HORSE_SILK_COLORS[h.laneIndex % HORSE_SILK_COLORS.size]
        Box(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .background(if (selected) silk else Color(0xFF1E293B))
              .border(1.5.dp, if (selected) gold else silk.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
              .clickable(enabled = !player.locked) { onSelectHorse(h.laneIndex) }
              .padding(vertical = 8.dp)
              .testTag("${tagPrefix}_horse_${h.laneIndex}"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            "#${h.laneIndex + 1} ${h.oddsMult}x",
            style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
            color = if (selected) Color.Black else silk,
          )
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
      val stakes = listOf(50, 100, 250, player.bankroll).distinct().take(4)
      stakes.forEach { amt ->
        val active = player.wagerAmount == amt
        Box(
          modifier =
            Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .background(if (active) gold else Color(0xFF334155))
              .clickable(enabled = !player.locked) { onSelectWager(amt) }
              .padding(vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            if (amt == player.bankroll && amt > 250) "ALL" else "$amt",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = if (active) Color.Black else Color.White,
          )
        }
      }

      Button(
        onClick = onLockBet,
        enabled = !player.locked && player.selectedHorse != null,
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("${tagPrefix}_lock_btn"),
      ) {
        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
        Text(if (player.locked) "LOCKED" else "BET", fontWeight = FontWeight.Black, fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun DerbyRaceTrackCanvas(
  horses: List<DerbyHorseSnapshot>,
  palette: DerbyPaletteId,
  winnerIndex: Int?,
) {
  Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)).background(palette.trackDirt)) {
    val w = size.width
    val h = size.height
    val laneH = h / 4f
    val startX = w * 0.09f
    val finishX = w * 0.90f

    // Track fences & lane dividers
    for (lane in 0 until 4) {
      val y = lane * laneH
      if (lane > 0) {
        drawLine(palette.railWood.copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), 2.5f)
      }
    }
    // Checkered finish wire
    val sq = h / 16f
    for (r in 0 until 16) {
      drawRect(if (r % 2 == 0) Color.White else Color.Black, Offset(finishX, r * sq), Size(8f, sq))
      drawRect(if (r % 2 == 1) Color.White else Color.Black, Offset(finishX + 8f, r * sq), Size(8f, sq))
    }

    // Draw galloping horses
    horses.forEach { horse ->
      val laneY = (horse.laneIndex + 0.5f) * laneH
      val hx = startX + (finishX - startX) * horse.progress
      val bob = sin(horse.stridePhase) * laneH * 0.06f
      val silk = HORSE_SILK_COLORS[horse.laneIndex % HORSE_SILK_COLORS.size]
      val unit = laneH * 0.24f

      // Highlight winner post-race
      if (winnerIndex == horse.laneIndex) {
        drawCircle(palette.goldColor.copy(alpha = 0.28f), unit * 2.2f, Offset(hx, laneY + bob))
      }

      // Horse body
      drawRoundRect(
        color = Color(0xFF451A03),
        topLeft = Offset(hx - unit * 1.1f, laneY + bob - unit * 0.5f),
        size = Size(unit * 2.0f, unit * 0.95f),
        cornerRadius = CornerRadius(unit * 0.3f, unit * 0.3f),
      )
      // Neck + head
      drawRoundRect(
        color = Color(0xFF78350F),
        topLeft = Offset(hx + unit * 0.55f, laneY + bob - unit * 1.1f),
        size = Size(unit * 0.65f, unit * 0.85f),
        cornerRadius = CornerRadius(unit * 0.2f, unit * 0.2f),
      )
      // Jockey silk saddle & helmet
      drawCircle(silk, unit * 0.42f, Offset(hx - unit * 0.1f, laneY + bob - unit * 0.85f))
      drawCircle(Color.White, unit * 0.18f, Offset(hx + unit * 0.1f, laneY + bob - unit * 1.1f))
      // Animated legs
      val legSwing = sin(horse.stridePhase) * unit * 0.45f
      drawLine(Color(0xFF271204), Offset(hx - unit * 0.7f, laneY + bob + unit * 0.35f), Offset(hx - unit * 0.7f - legSwing, laneY + unit * 0.95f), 4f)
      drawLine(Color(0xFF271204), Offset(hx + unit * 0.6f, laneY + bob + unit * 0.35f), Offset(hx + unit * 0.6f + legSwing, laneY + unit * 0.95f), 4f)
    }
  }
}
