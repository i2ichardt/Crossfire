package com.example.ui.modals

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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.engine.MatchMetrics
import com.example.model.ArenaTheme
import com.example.model.GameMode
import com.example.model.MatchSettings
import com.example.model.PlayfieldId
import com.example.ui.components.PlayfieldThumbnail
import com.example.ui.theme.ArenaPalette
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.roundToInt

@Composable
fun PauseModalOverlay(
  settings: MatchSettings,
  textures: Map<PlayfieldId, ImageBitmap>,
  onSelectTheme: (ArenaTheme) -> Unit,
  onSelectPlayfield: (PlayfieldId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val palette = LocalArenaPalette.current

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.72f))
        .padding(18.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 500.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.surface)
          .border(1.5.dp, palette.surfaceBorder, RoundedCornerShape(22.dp))
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = "MATCH PAUSED",
        style = MaterialTheme.typography.headlineLarge,
        color = palette.textPrimary,
      )

      // Live Arena Theme Switcher
      Text(
        text = "LIVE ARENA THEME",
        style = MaterialTheme.typography.labelLarge,
        color = palette.textSecondary,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ArenaTheme.entries.forEach { theme ->
          val active = settings.arenaTheme == theme
          Column(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(if (active) palette.surfaceElevated else palette.background.copy(alpha = 0.55f))
                .border(
                  width = if (active) 2.dp else 1.dp,
                  color = if (active) palette.p1Accent else palette.surfaceBorder,
                  shape = RoundedCornerShape(12.dp),
                )
                .clickable { onSelectTheme(theme) }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
              Box(Modifier.size(10.dp).clip(CircleShape).background(Color(theme.p1Hex)))
              Box(Modifier.size(10.dp).clip(CircleShape).background(Color(theme.p2Hex)))
            }
            Spacer(Modifier.height(4.dp))
            Text(
              text = theme.displayName.split(" ").first(),
              style = MaterialTheme.typography.labelSmall,
              color = if (active) palette.p1Accent else palette.textPrimary,
              maxLines = 1,
            )
          }
        }
      }

      // Live Playfield Switcher (safely recenters pucks)
      Text(
        text = "LIVE PLAYFIELD (RE-CENTERS PUCKS)",
        style = MaterialTheme.typography.labelLarge,
        color = palette.textSecondary,
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(PlayfieldId.entries) { pf ->
          val selected = settings.playfield == pf
          Column(
            modifier =
              Modifier
                .width(96.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) palette.surfaceElevated else palette.background.copy(alpha = 0.55f))
                .border(
                  width = if (selected) 2.dp else 1.dp,
                  color = if (selected) palette.p1Accent else palette.surfaceBorder,
                  shape = RoundedCornerShape(12.dp),
                )
                .clickable { onSelectPlayfield(pf) }
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            PlayfieldThumbnail(
              playfieldId = pf,
              texture = textures[pf],
              palette = palette,
              selected = selected,
              modifier = Modifier.width(62.dp),
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = pf.displayName,
              style = MaterialTheme.typography.labelSmall,
              color = if (selected) palette.p1Accent else palette.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Sound Toggle
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceElevated)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector =
              if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
              else Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = null,
            tint = palette.p1Accent,
          )
          Spacer(Modifier.width(10.dp))
          Text(
            text = "Sound FX",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
          )
        }
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors =
            SwitchDefaults.colors(
              checkedThumbColor = palette.background,
              checkedTrackColor = palette.p1Accent,
            ),
        )
      }

      // Action Buttons
      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("resume_button"),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Accent, contentColor = palette.background),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME MATCH", style = MaterialTheme.typography.labelLarge)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("restart_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, tint = palette.textPrimary)
          Spacer(Modifier.width(6.dp))
          Text("RESTART", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
        }

        OutlinedButton(
          onClick = onSetupHub,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("setup_hub_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Filled.Home, contentDescription = null, tint = palette.textPrimary)
          Spacer(Modifier.width(6.dp))
          Text("SETUP HUB", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
        }
      }
    }
  }
}

@Composable
fun VictoryModalOverlay(
  gameMode: GameMode,
  metrics: MatchMetrics,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val palette = LocalArenaPalette.current
  val p1Won = metrics.p1Score >= metrics.p2Score
  val winnerAccent = if (p1Won) palette.p1Accent else palette.p2Accent
  val winnerText =
    when {
      p1Won -> "PLAYER 1 WINS!"
      gameMode == GameMode.TWO_PLAYER_LOCAL -> "PLAYER 2 WINS!"
      else -> "CPU WINS!"
    }
  val opponentLabel = if (gameMode == GameMode.TWO_PLAYER_LOCAL) "P2" else "CPU"
  val totalSeconds = metrics.elapsedMatchSec.roundToInt().coerceAtLeast(1)
  val durationText = "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)

  val p1Acc =
    if (metrics.p1ShotsFired > 0) ((metrics.p1PuckHits * 100f) / metrics.p1ShotsFired).roundToInt()
    else 0
  val p2Acc =
    if (metrics.p2ShotsFired > 0) ((metrics.p2PuckHits * 100f) / metrics.p2ShotsFired).roundToInt()
    else 0

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.78f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(24.dp))
          .background(palette.surface)
          .border(2.dp, winnerAccent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = palette.starPuckFill,
        modifier = Modifier.size(48.dp),
      )

      Text(
        text = winnerText,
        style = MaterialTheme.typography.displayMedium,
        color = winnerAccent,
        textAlign = TextAlign.Center,
      )

      // Final Score
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surfaceElevated)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("PLAYER 1", style = MaterialTheme.typography.labelSmall, color = palette.p1Accent)
          Text(
            "${metrics.p1Score}",
            style = ScoreboardDisplayStyle.copy(fontSize = 36.sp),
            color = palette.textPrimary,
          )
        }
        Text("—", style = MaterialTheme.typography.headlineLarge, color = palette.textSecondary)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(opponentLabel, style = MaterialTheme.typography.labelSmall, color = palette.p2Accent)
          Text(
            "${metrics.p2Score}",
            style = ScoreboardDisplayStyle.copy(fontSize = 36.sp),
            color = palette.textPrimary,
          )
        }
      }

      // Match Telemetry Breakdown
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.background.copy(alpha = 0.65f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatRow("Match Duration", durationText, palette)
        StatRow("Shots Fired", "P1 ${metrics.p1ShotsFired}  ·  $opponentLabel ${metrics.p2ShotsFired}", palette)
        StatRow("Puck Accuracy", "P1 $p1Acc%  ·  $opponentLabel $p2Acc%", palette)
        StatRow("Longest Rally", "${metrics.longestRallyHits} hits", palette)
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("play_again_button"),
        colors = ButtonDefaults.buttonColors(containerColor = winnerAccent, contentColor = palette.background),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("PLAY AGAIN", style = MaterialTheme.typography.labelLarge)
      }

      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("change_mode_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(Icons.Filled.Home, contentDescription = null, tint = palette.textPrimary)
        Spacer(Modifier.width(8.dp))
        Text("CHANGE MODE", style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
      }
    }
  }
}

@Composable
private fun StatRow(label: String, value: String, palette: ArenaPalette) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
    Text(value, style = MonoTabularStyle.copy(fontSize = 13.sp), color = palette.textPrimary)
  }
}

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
  val palette = LocalArenaPalette.current
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.surface)
          .border(1.5.dp, palette.p1Accent, RoundedCornerShape(22.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("HOW TO PLAY", style = MaterialTheme.typography.headlineMedium, color = palette.p1Accent)

      HelpPoint(
        "1. Aim & Rapid Fire",
        "Drag the circular Aim Dial (-68° to +68°) to swivel your turret and sightline. Tap or hold FIRE to launch steel bearings at 130ms cycle speed.",
        palette,
      )
      HelpPoint(
        "2. 40-Ball Supply & Gutters",
        "40 total steel bearings (20 per side) circulate in real time. Slow bearings near the side rails enter the sloped gutters and roll back to the nearest end magazine.",
        palette,
      )
      HelpPoint(
        "3. Score Goals",
        "Blast the spinning Star & Triangle pucks cleanly past your opponent's dashed goal line. Flanking goal guards & 45° corner bevels reward bank shots.",
        palette,
      )
      HelpPoint(
        "4. 2P Face-to-Face",
        "Place the device flat on a table. Player 2's top deck is rotated 180° and supports simultaneous 4-finger multi-touch.",
        palette,
      )

      Spacer(Modifier.height(4.dp))
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("close_help_button"),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Accent, contentColor = palette.background),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("GOT IT", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
private fun HelpPoint(title: String, body: String, palette: ArenaPalette) {
  Column {
    Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
    Text(body, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
  }
}
