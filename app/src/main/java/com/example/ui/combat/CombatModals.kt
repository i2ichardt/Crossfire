package com.example.ui.combat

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.combat.CombatMetrics
import com.example.model.CombatMapId
import com.example.model.CombatPaletteId
import com.example.model.CombatSettings
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.roundToInt

@Composable
fun CombatPauseModal(
  settings: CombatSettings,
  onSelectPalette: (CombatPaletteId) -> Unit,
  onSelectMap: (CombatMapId) -> Unit,
  onToggleRicochet: (Boolean) -> Unit,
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
        .background(Color.Black.copy(alpha = 0.76f))
        .padding(18.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 500.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.hudBg)
          .border(2.dp, palette.wallColor, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("COMBAT PAUSED", style = MaterialTheme.typography.headlineLarge, color = palette.wallColor)

      Text("ATARI COLOR THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFE5D4BC))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CombatPaletteId.entries.forEach { pal ->
          val active = settings.paletteId == pal
          Column(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) pal.floorColor else Color.Black.copy(alpha = 0.4f))
                .border(
                  width = if (active) 2.dp else 1.dp,
                  color = if (active) pal.wallColor else Color.White.copy(alpha = 0.25f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectPalette(pal) }
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Box(Modifier.size(9.dp).clip(CircleShape).background(pal.p1TankColor))
              Box(Modifier.size(9.dp).clip(CircleShape).background(pal.p2TankColor))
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

      Text("SWITCH MAZE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFE5D4BC))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(CombatMapId.entries) { mapId ->
          val sel = settings.mapId == mapId
          Column(
            modifier =
              Modifier
                .width(96.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = if (sel) 0.55f else 0.30f))
                .border(
                  width = if (sel) 2.dp else 1.dp,
                  color = if (sel) palette.wallColor else Color.White.copy(alpha = 0.25f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectMap(mapId) }
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            CombatMapThumbnail(mapId = mapId, palette = palette, modifier = Modifier.width(62.dp))
            Spacer(Modifier.height(4.dp))
            Text(
              text = mapId.displayName,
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
        Text("Tank-Pong Ricochet", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Switch(
          checked = settings.ricochetEnabled,
          onCheckedChange = onToggleRicochet,
          colors = SwitchDefaults.colors(checkedThumbColor = palette.hudBg, checkedTrackColor = palette.wallColor),
        )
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
            tint = palette.p1TankColor,
          )
          Spacer(Modifier.width(8.dp))
          Text("Sound FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors = SwitchDefaults.colors(checkedThumbColor = palette.hudBg, checkedTrackColor = palette.p1TankColor),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1TankColor, contentColor = palette.hudBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME COMBAT", style = MaterialTheme.typography.labelLarge)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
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
          Text("SETUP HUB", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
      }
    }
  }
}

@Composable
fun CombatVictoryModal(
  gameMode: GameMode,
  palette: CombatPaletteId,
  metrics: CombatMetrics,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p1Won = metrics.p1Score >= metrics.p2Score
  val winnerAccent = if (p1Won) palette.p1TankColor else palette.p2TankColor
  val winnerTitle =
    when {
      p1Won -> "PLAYER 1 WINS!"
      gameMode == GameMode.TWO_PLAYER_LOCAL -> "PLAYER 2 WINS!"
      else -> "CPU WINS!"
    }
  val opp = if (gameMode == GameMode.TWO_PLAYER_LOCAL) "P2" else "CPU"
  val totalSec = metrics.elapsedSec.roundToInt().coerceAtLeast(1)
  val duration = "%02d:%02d".format(totalSec / 60, totalSec % 60)

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.80f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.hudBg)
          .border(2.dp, winnerAccent, RoundedCornerShape(22.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = palette.wallColor,
        modifier = Modifier.size(48.dp),
      )
      Text(
        text = winnerTitle,
        style = MaterialTheme.typography.displayMedium,
        color = winnerAccent,
        textAlign = TextAlign.Center,
      )

      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.4f))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("PLAYER 1", style = MaterialTheme.typography.labelSmall, color = palette.p1TankColor)
          Text("${metrics.p1Score}", style = ScoreboardDisplayStyle.copy(fontSize = 36.sp), color = Color.White)
        }
        Text("—", style = MaterialTheme.typography.headlineLarge, color = Color(0xFFD0C4B4))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(opp, style = MaterialTheme.typography.labelSmall, color = palette.p2TankColor)
          Text("${metrics.p2Score}", style = ScoreboardDisplayStyle.copy(fontSize = 36.sp), color = Color.White)
        }
      }

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        CombatStatLine("Duration", duration)
        CombatStatLine("Shells Fired", "P1 ${metrics.p1ShotsFired} · $opp ${metrics.p2ShotsFired}")
        CombatStatLine("Ricochet Kills", "P1 ${metrics.p1RicochetKills} · $opp ${metrics.p2RicochetKills}")
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = winnerAccent, contentColor = palette.hudBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("PLAY AGAIN", style = MaterialTheme.typography.labelLarge)
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("COMBAT LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
      }
    }
  }
}

@Composable
private fun CombatStatLine(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD0C4B4))
    Text(value, style = MonoTabularStyle.copy(fontSize = 13.sp), color = Color.White)
  }
}

@Composable
fun CombatHowToPlayDialog(palette: CombatPaletteId, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.hudBg)
          .border(2.dp, palette.wallColor, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("HOW TO PLAY COMBAT", style = MaterialTheme.typography.headlineMedium, color = palette.wallColor)
      Text(
        "1. Steer & Drive: Push the circular steering stick in any direction to turn and drive your tank smoothly through the maze.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "2. Fire & Tank-Pong Ricochet: Tap or hold FIRE to launch pixel shells. With Ricochet enabled, shells bounce up to 3 times off maze walls for bank-shot kills!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "3. Stealth Mode: Toggle Invisible Tanks for classic Atari radar-blink combat where tanks only flash visible when firing or bumping walls.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.wallColor, contentColor = palette.hudBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("GOT IT", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
