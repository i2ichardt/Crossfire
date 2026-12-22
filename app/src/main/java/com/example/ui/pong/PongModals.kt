package com.example.ui.pong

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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ArcadeGame
import com.example.model.PongMode
import com.example.model.PongPaletteId
import com.example.model.PongSettings
import com.example.pong.PongSnapshot
import com.example.ui.leaderboard.GameLeaderboardDialog
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun PongPauseModal(
  settings: PongSettings,
  onSelectPalette: (PongPaletteId) -> Unit,
  onTogglePowerUps: (Boolean) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onLobby: () -> Unit,
) {
  val palette = settings.paletteId

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.80f))
        .padding(18.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 480.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.hudSurface)
          .border(2.dp, palette.p1Color, RoundedCornerShape(22.dp))
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("NEON PONG PAUSED", style = MaterialTheme.typography.headlineLarge, color = palette.p1Color)

      Text("ARENA THEME", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        PongPaletteId.entries.forEach { pal ->
          val active = settings.paletteId == pal
          Box(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) pal.arenaBottom else Color.Black.copy(alpha = 0.45f))
                .border(
                  width = if (active) 2.dp else 1.dp,
                  color = if (active) pal.p1Color else Color.White.copy(alpha = 0.22f),
                  shape = RoundedCornerShape(10.dp),
                )
                .clickable { onSelectPalette(pal) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = pal.displayName.split(" ").first(),
              style = MaterialTheme.typography.labelSmall,
              color = if (active) pal.p1Color else Color.White,
              maxLines = 1,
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
          Icon(Icons.Filled.Bolt, contentDescription = null, tint = palette.goldAccent)
          Spacer(Modifier.width(8.dp))
          Text("Arcade Power-Ups", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
          checked = settings.powerUpsEnabled,
          onCheckedChange = onTogglePowerUps,
          colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = palette.goldAccent),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
            contentDescription = null,
            tint = palette.p1Color,
          )
          Spacer(Modifier.width(8.dp))
          Text("Sound FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = palette.p1Color),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = Color(0xFF050A14)),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME MATCH", style = MaterialTheme.typography.labelLarge)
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
          onClick = onLobby,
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
fun PongVictoryModal(
  settings: PongSettings,
  snapshot: PongSnapshot,
  onPlayAgain: () -> Unit,
  onLobby: () -> Unit,
) {
  val palette = settings.paletteId
  val isSolo = settings.mode == PongMode.SOLO_RALLY
  val p1Won = snapshot.winnerIsP1 != false
  val accent = if (isSolo) palette.goldAccent else if (p1Won) palette.p1Color else palette.p2Color
  val headline =
    when {
      isSolo -> "RALLY COMPLETE!"
      p1Won -> "PLAYER 1 WINS!"
      settings.mode == PongMode.TWO_PLAYER_LOCAL -> "PLAYER 2 WINS!"
      else -> "CPU WINS!"
    }
  var showLeaderboard by remember { mutableStateOf(false) }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.84f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.hudSurface)
          .border(2.dp, accent, RoundedCornerShape(22.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = palette.goldAccent,
        modifier = Modifier.size(48.dp),
      )
      Text(
        text = headline,
        style = MaterialTheme.typography.displayMedium,
        color = accent,
        textAlign = TextAlign.Center,
      )

      if (isSolo) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.44f))
              .padding(vertical = 14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text("FINAL SCORE", style = MaterialTheme.typography.labelSmall, color = palette.goldAccent)
          Text(
            text = "${snapshot.soloPoints}",
            style = ScoreboardDisplayStyle.copy(fontSize = 36.sp),
            color = Color.White,
          )
        }
      } else {
        val oppLabel = if (settings.mode == PongMode.TWO_PLAYER_LOCAL) "PLAYER 2" else "CPU"
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.44f))
              .padding(vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("PLAYER 1", style = MaterialTheme.typography.labelSmall, color = palette.p1Color)
            Text("${snapshot.p1Score}", style = ScoreboardDisplayStyle.copy(fontSize = 34.sp), color = Color.White)
          }
          Text("–", style = ScoreboardDisplayStyle.copy(fontSize = 26.sp), color = Color.White.copy(alpha = 0.4f))
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(oppLabel, style = MaterialTheme.typography.labelSmall, color = palette.p2Color)
            Text("${snapshot.p2Score}", style = ScoreboardDisplayStyle.copy(fontSize = 34.sp), color = Color.White)
          }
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
        Text("Longest Rally", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
        Text("${snapshot.bestRallyInMatch} HITS", style = MonoTabularStyle.copy(fontSize = 14.sp), color = palette.goldAccent)
      }

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF050A14)),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("PLAY AGAIN", style = MaterialTheme.typography.labelLarge)
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = { showLeaderboard = true },
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Leaderboard, contentDescription = null, tint = palette.goldAccent)
          Spacer(Modifier.width(6.dp))
          Text("SCORES", style = MaterialTheme.typography.labelLarge, color = palette.goldAccent)
        }
        OutlinedButton(
          onClick = onLobby,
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

  if (showLeaderboard) {
    GameLeaderboardDialog(game = ArcadeGame.PONG, onDismiss = { showLeaderboard = false })
  }
}

@Composable
fun PongHowToPlayDialog(palette: PongPaletteId, onDismiss: () -> Unit) {
  Dialog(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.hudSurface)
          .border(2.dp, palette.p1Color, RoundedCornerShape(20.dp))
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("HOW TO PLAY NEON PONG", style = MaterialTheme.typography.headlineMedium, color = palette.p1Color)
      Text(
        "1. Direct Touch Glide: Slide anywhere in your half of the arena to glide your paddle. In 2P Duel, both players slide simultaneously!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "2. Curve Spin & Angles: Hit near the paddle edges for sharp bank angles, and swipe through impact to bend the ball with curve spin.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "3. Arcade Power-Ups: Smash glowing mid-court orbs to trigger Wide Paddle, Hyper Smash, Multi-Ball, or a 1-hit Goal Shield.",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Text(
        "4. Endless Rally Mode: Guard 3 lives against a plasma rebound wall and snipe the moving gold bumper for +50 bonus points!",
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White,
      )
      Button(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = Color(0xFF050A14)),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("GOT IT", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
