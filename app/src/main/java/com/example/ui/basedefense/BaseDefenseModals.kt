package com.example.ui.basedefense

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
import com.example.basedefense.BaseDefenseMetrics
import com.example.model.BaseDefenseMapId
import com.example.model.BaseDefensePaletteId
import com.example.model.BaseDefenseSettings
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun BaseDefensePauseModal(
  settings: BaseDefenseSettings,
  onSelectPalette: (BaseDefensePaletteId) -> Unit,
  onSelectMap: (BaseDefenseMapId) -> Unit,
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
          .background(palette.bgColor)
          .border(2.dp, palette.riftColor, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("SIEGE PAUSED", style = MaterialTheme.typography.headlineLarge, color = palette.riftColor)

      Text("COLOR THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BaseDefensePaletteId.entries.forEach { pal ->
          val active = settings.paletteId == pal
          Column(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) pal.gridColor else Color.Black.copy(alpha = 0.45f))
                .border(
                  width = if (active) 2.dp else 1.dp,
                  color = if (active) pal.p1BaseColor else Color.White.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectPalette(pal) }
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Box(Modifier.size(9.dp).clip(CircleShape).background(pal.p1BaseColor))
              Box(Modifier.size(9.dp).clip(CircleShape).background(pal.p2BaseColor))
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

      Text("SWITCH ARENA", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(BaseDefenseMapId.entries) { mid ->
          val sel = settings.mapId == mid
          Column(
            modifier =
              Modifier
                .width(96.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = if (sel) 0.55f else 0.30f))
                .border(
                  width = if (sel) 2.dp else 1.dp,
                  color = if (sel) palette.riftColor else Color.White.copy(alpha = 0.25f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectMap(mid) }
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            BaseDefenseMapThumbnail(mapId = mid, palette = palette, modifier = Modifier.width(62.dp))
            Spacer(Modifier.height(4.dp))
            Text(
              text = mid.displayName,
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
            tint = palette.p1BaseColor,
          )
          Spacer(Modifier.width(8.dp))
          Text("Sound FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors = SwitchDefaults.colors(checkedThumbColor = palette.bgColor, checkedTrackColor = palette.p1BaseColor),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1BaseColor, contentColor = palette.bgColor),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME DEFENSE", style = MaterialTheme.typography.labelLarge)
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
          Text("SIEGE LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
      }
    }
  }
}

@Composable
fun BaseDefenseVictoryModal(
  gameMode: GameMode,
  palette: BaseDefensePaletteId,
  metrics: BaseDefenseMetrics,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p1Won =
    if (metrics.p1Hp != metrics.p2Hp) metrics.p1Hp > metrics.p2Hp
    else metrics.p1Kills >= metrics.p2Kills
  val winnerAccent = if (p1Won) palette.p1BaseColor else palette.p2BaseColor
  val winnerTitle =
    when {
      p1Won -> "P1 SURVIVED LONGEST!"
      gameMode == GameMode.TWO_PLAYER_LOCAL -> "P2 SURVIVED LONGEST!"
      else -> "CPU SURVIVED LONGEST!"
    }
  val opp = if (gameMode == GameMode.TWO_PLAYER_LOCAL) "P2" else "CPU"
  val survivalText = "%.1fs".format(metrics.elapsedSec)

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
          .background(palette.bgColor)
          .border(2.dp, winnerAccent, RoundedCornerShape(22.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = palette.riftColor,
        modifier = Modifier.size(48.dp),
      )
      Text(
        text = winnerTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = winnerAccent,
        textAlign = TextAlign.Center,
      )

      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(vertical = 12.dp, horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text("SURVIVAL TIME", style = MaterialTheme.typography.labelSmall, color = palette.riftColor)
        Text(survivalText, style = ScoreboardDisplayStyle.copy(fontSize = 36.sp), color = Color.White)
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
        BaseDefenseStatLine("Remaining Base HP", "P1 ${metrics.p1Hp} · $opp ${metrics.p2Hp}")
        BaseDefenseStatLine("Enemies Eliminated", "P1 ${metrics.p1Kills} · $opp ${metrics.p2Kills}")
        BaseDefenseStatLine("Highest Wave", "Wave ${metrics.waveLevel}")
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = winnerAccent, contentColor = palette.bgColor),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("DEFEND AGAIN", style = MaterialTheme.typography.labelLarge)
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("SIEGE LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
      }
    }
  }
}

@Composable
private fun BaseDefenseStatLine(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBAC4D0))
    Text(value, style = MonoTabularStyle.copy(fontSize = 13.sp), color = Color.White)
  }
}

@Composable
fun BaseDefenseHowToPlayDialog(palette: BaseDefensePaletteId, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.bgColor)
          .border(2.dp, palette.riftColor, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("HOW TO PLAY BASE SIEGE", style = MaterialTheme.typography.headlineMedium, color = palette.riftColor)
      Text(
        "1. Middle Spawn Rift: Waves of Scouts, Rushers, and heavy Armored Bruisers spawn simultaneously from the center rift and march toward both bases.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "2. Tap to Kill: Tap directly on approaching enemies on your half of the arena to zap them! Armored Bruisers require multiple taps.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "3. Longest Alive Wins: Any enemy reaching your base drains your Shield HP. Outlast your opponent in 1P vs CPU or simultaneous 2P multi-touch!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.riftColor, contentColor = palette.bgColor),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("READY TO DEFEND", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
