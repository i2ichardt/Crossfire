package com.example.ui.nascar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.GameMode
import com.example.model.NascarPaletteId
import com.example.model.NascarSettings
import com.example.model.NascarTrackId
import com.example.nascar.CarState
import com.example.nascar.NascarMetrics
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.roundToInt

@Composable
fun NascarPauseModal(
  settings: NascarSettings,
  onSelectPalette: (NascarPaletteId) -> Unit,
  onSelectTrack: (NascarTrackId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val palette = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.78f))
        .padding(18.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 500.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.stadiumBg)
          .border(2.dp, palette.wallAccent, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("RACE CAUTION · PAUSED", style = MaterialTheme.typography.headlineLarge, color = palette.wallAccent)

      Text("SPEEDWAY THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NascarPaletteId.entries.forEach { pal ->
          val active = settings.paletteId == pal
          Column(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) pal.asphaltColor else Color.Black.copy(alpha = 0.45f))
                .border(
                  width = if (active) 2.dp else 1.dp,
                  color = if (active) pal.wallAccent else Color.White.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectPalette(pal) }
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Box(Modifier.size(9.dp).clip(CircleShape).background(pal.p1CarColor))
              Box(Modifier.size(9.dp).clip(CircleShape).background(pal.p2CarColor))
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = pal.displayName.split(" ").first(),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              maxLines = 1,
            )
          }
        }
      }

      Text("SWITCH TRACK (RESTARTS RACE)", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(NascarTrackId.entries) { tid ->
          val sel = settings.trackId == tid
          Column(
            modifier =
              Modifier
                .width(96.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = if (sel) 0.55f else 0.30f))
                .border(
                  width = if (sel) 2.dp else 1.dp,
                  color = if (sel) palette.wallAccent else Color.White.copy(alpha = 0.25f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectTrack(tid) }
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            NascarTrackThumbnail(trackId = tid, palette = palette, modifier = Modifier.width(62.dp))
            Spacer(Modifier.height(4.dp))
            Text(
              text = tid.displayName,
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector =
              if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
              else Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = null,
            tint = palette.p1CarColor,
          )
          Spacer(Modifier.width(8.dp))
          Text("Telemetry Audio", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors = SwitchDefaults.colors(checkedThumbColor = palette.stadiumBg, checkedTrackColor = palette.p1CarColor),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1CarColor, contentColor = palette.stadiumBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("GREEN FLAG · RESUME", style = MaterialTheme.typography.labelLarge)
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(6.dp))
          Text("RESTART", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
        OutlinedButton(
          onClick = onSetupHub,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(6.dp))
          Text("RACE LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
      }
    }
  }
}

@Composable
fun NascarVictoryModal(
  gameMode: GameMode,
  palette: NascarPaletteId,
  standings: List<CarState>,
  metrics: NascarMetrics,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winner = standings.firstOrNull()
  val winnerAccent =
    when {
      winner?.isP1 == true -> palette.p1CarColor
      winner?.isP2 == true -> palette.p2CarColor
      else -> palette.wallAccent
    }
  val winnerTitle =
    when {
      winner?.isP1 == true -> "P1 #01 WINS!"
      winner?.isP2 == true -> "P2 #24 WINS!"
      else -> "CAR #${winner?.carNumber ?: "24"} WINS!"
    }
  val totalSec = metrics.elapsedSec.roundToInt().coerceAtLeast(1)
  val duration = "%02d:%02d".format(totalSec / 60, totalSec % 60)

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.82f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.stadiumBg)
          .border(2.dp, winnerAccent, RoundedCornerShape(22.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = palette.wallAccent,
        modifier = Modifier.size(46.dp),
      )
      Text(
        text = "CHECKERED FLAG · $winnerTitle",
        style = MaterialTheme.typography.headlineMedium,
        color = winnerAccent,
        textAlign = TextAlign.Center,
      )

      // Standings table
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.40f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        standings.forEachIndexed { idx, car ->
          val tag =
            when {
              car.isP1 -> "PLAYER 1"
              car.isP2 && gameMode == GameMode.TWO_PLAYER_LOCAL -> "PLAYER 2"
              else -> "CPU"
            }
          val rowColor =
            when {
              car.isP1 -> palette.p1CarColor
              car.isP2 -> palette.p2CarColor
              else -> Color(0xFFD6DEE8)
            }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
              text = "${idx + 1}. #${car.carNumber} ($tag)",
              style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = if (car.isHuman) FontWeight.Bold else FontWeight.Normal),
              color = rowColor,
            )
            Text(
              text = "PITS ${car.pitStops} · ${car.fuel.roundToInt()}% FUEL",
              style = MonoTabularStyle.copy(fontSize = 11.sp),
              color = Color(0xFFBAC4D0),
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Race Time: $duration", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
        val best = if (metrics.p1BestLapSec > 0f) "%.2fs".format(metrics.p1BestLapSec) else "--"
        Text("P1 Best Lap: $best", style = MonoTabularStyle.copy(fontSize = 12.sp), color = palette.p1CarColor)
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = winnerAccent, contentColor = palette.stadiumBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RACE AGAIN", style = MaterialTheme.typography.labelLarge)
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RACE LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
      }
    }
  }
}

@Composable
fun NascarHowToPlayDialog(palette: NascarPaletteId, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.stadiumBg)
          .border(2.dp, palette.wallAccent, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("HOW TO PLAY STOCK CAR 500", style = MaterialTheme.typography.headlineMedium, color = palette.wallAccent)
      Text(
        "1. Steer & Pedals: Drag the steering slider Left (inside apron) or Right (high wall). Hold GAS to accelerate, release to coast & save fuel, or tap BRAKE entering turns.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "2. Fuel Strategy & Drafting: Toggle RICH (max speed) vs ECO (46% less fuel burn). Tucked closely behind another car triggers Slipstream Drafting (+8.5% speed & -25% fuel burn)!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "3. Pit Stops: Coming out of Turn 4 (bottom-right), steer LEFT across the yellow dashed line onto the inner Pit Apron. Stop in the glowing PIT Box to rapidly refuel — tap GAS early for a fast Splash & Go!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.wallAccent, contentColor = palette.stadiumBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("START ENGINE", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
