package com.example.ui.sanddrain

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.GameMode
import com.example.model.SandDrainPaletteId
import com.example.model.SandDrainSettings
import com.example.model.SandPictureId
import com.example.sanddrain.SandDrainSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun SandDrainPauseModal(
  settings: SandDrainSettings,
  isFetchingWebImage: Boolean = false,
  onSelectPalette: (SandDrainPaletteId) -> Unit,
  onSelectPicture: (SandPictureId) -> Unit,
  onRollNewWebImage: () -> Unit = {},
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
          .background(palette.frameBg)
          .border(2.dp, palette.sandColors[1], RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("SAND RACE PAUSED", style = MaterialTheme.typography.headlineLarge, color = palette.sandColors[1])

      Text("SAND PALETTE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SandDrainPaletteId.entries.forEach { pal ->
          val active = settings.paletteId == pal
          Box(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) pal.glassBg else Color.Black.copy(alpha = 0.45f))
                .border(
                  width = if (active) 2.dp else 1.dp,
                  color = if (active) pal.sandColors[1] else Color.White.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectPalette(pal) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = pal.displayName.split(" ").first(),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              maxLines = 1,
            )
          }
        }
      }

      Text("SWITCH PICTURE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SandPictureId.entries.forEach { pic ->
          val active = settings.pictureId == pic
          Box(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) palette.sandColors[1].copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.45f))
                .border(
                  width = if (active) 1.8.dp else 1.dp,
                  color = if (active) palette.sandColors[1] else Color.White.copy(alpha = 0.2f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectPicture(pic) }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = pic.displayName.split(" ").first().uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = if (active) palette.sandColors[1] else Color.White,
              maxLines = 1,
            )
          }
        }
      }

      if (settings.pictureId == SandPictureId.WEB_SEARCH) {
        OutlinedButton(
          onClick = onRollNewWebImage,
          enabled = !isFetchingWebImage,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, tint = palette.sandColors[1])
          Spacer(Modifier.width(8.dp))
          Text(
            text = if (isFetchingWebImage) "FETCHING NEW IMAGE..." else "NEW RANDOM \"${settings.searchQuery.take(18)}\" IMAGE",
            style = MaterialTheme.typography.labelLarge,
            color = palette.sandColors[1],
            maxLines = 1,
          )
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
            tint = palette.p1Accent,
          )
          Spacer(Modifier.width(8.dp))
          Text("Sound FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors = SwitchDefaults.colors(checkedThumbColor = palette.frameBg, checkedTrackColor = palette.p1Accent),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Accent, contentColor = palette.frameBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME DRAIN", style = MaterialTheme.typography.labelLarge)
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
          Text("LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
      }
    }
  }
}

@Composable
fun SandDrainVictoryModal(
  gameMode: GameMode,
  palette: SandDrainPaletteId,
  snapshot: SandDrainSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p1Won = snapshot.winnerIsP1 != false
  val winnerAccent = if (p1Won) palette.p1Accent else palette.p2Accent
  val winnerTitle =
    when {
      p1Won -> "PLAYER 1 EMPTIED!"
      gameMode == GameMode.TWO_PLAYER_LOCAL -> "PLAYER 2 EMPTIED!"
      else -> "CPU EMPTIED FIRST!"
    }
  val opp = if (gameMode == GameMode.TWO_PLAYER_LOCAL) "P2" else "CPU"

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
          .background(palette.frameBg)
          .border(2.dp, winnerAccent, RoundedCornerShape(22.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = palette.sandColors[1],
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
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("P1 DRAINED", style = MaterialTheme.typography.labelSmall, color = palette.p1Accent)
          Text("${snapshot.p1Board.drainedPercent}%", style = ScoreboardDisplayStyle.copy(fontSize = 28.sp), color = Color.White)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("$opp DRAINED", style = MaterialTheme.typography.labelSmall, color = palette.p2Accent)
          Text("${snapshot.p2Board.drainedPercent}%", style = ScoreboardDisplayStyle.copy(fontSize = 28.sp), color = Color.White)
        }
      }

      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text("Clear Time", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBAC4D0))
        Text("%.1fs".format(snapshot.elapsedSec), style = MonoTabularStyle.copy(fontSize = 14.sp), color = Color.White)
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = winnerAccent, contentColor = palette.frameBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("DRAIN AGAIN", style = MaterialTheme.typography.labelLarge)
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("SAND LOBBY", style = MaterialTheme.typography.labelLarge, color = Color.White)
      }
    }
  }
}

@Composable
fun SandDrainHowToPlayDialog(palette: SandDrainPaletteId, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.frameBg)
          .border(2.dp, palette.sandColors[1], RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("HOW TO PLAY SAND SIEVE", style = MaterialTheme.typography.headlineMedium, color = palette.sandColors[1])
      Text(
        "1. Open Matching Valves: Hold a colored valve button (or tap directly on sand near the bottom grate) to vacuum that color out.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "2. Real Gravity Cascade: As bottom grains pour out, upper layers collapse and slide down. Avoid opening empty-color valves or they jam briefly!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "3. Stir & Shake: Tap trapped sand pockets or press the Wave button to shake your vessel and settle stubborn side piles. First to 0 grains wins!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.sandColors[1], contentColor = palette.frameBg),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("GOT IT", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
