package com.example.ui.balloonarchery

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.balloonarchery.BalloonArcherySnapshot
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.BalloonArcherySettings
import com.example.model.BalloonMultiplayerMode
import com.example.model.BalloonPaletteId
import com.example.model.BalloonPlayerSetup
import com.example.ui.leaderboard.GameLeaderboardDialog
import com.example.ui.theme.MonoTabularStyle

@Composable
fun BalloonArcheryPauseModal(
  settings: BalloonArcherySettings,
  onSelectMultiplayerMode: (BalloonMultiplayerMode) -> Unit,
  onSelectPalette: (BalloonPaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val p = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = p.hudSurface,
      border = BorderStroke(1.5.dp, p.goldAccent),
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          "RANGE PAUSED",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
          color = p.goldAccent,
        )

        if (settings.playerSetup != BalloonPlayerSetup.SOLO_HIGHSCORE) {
          Text("MULTIPLAYER FORMAT", style = MonoTabularStyle.copy(fontSize = 10.sp), color = p.textMuted)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BalloonMultiplayerMode.entries.forEach { mp ->
              val sel = settings.multiplayerMode == mp
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (sel) p.goldAccent.copy(alpha = 0.24f) else p.skyTop.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, if (sel) p.goldAccent else p.textMuted.copy(alpha = 0.3f)),
                modifier = Modifier.weight(1f).clickable { onSelectMultiplayerMode(mp) },
              ) {
                Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                  Text(mp.displayName, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = p.textPrimary)
                }
              }
            }
          }
        }

        Text("THEME", style = MonoTabularStyle.copy(fontSize = 10.sp), color = p.textMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
          BalloonPaletteId.entries.forEach { pal ->
            val sel = settings.paletteId == pal
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (sel) pal.goldAccent.copy(alpha = 0.25f) else p.skyTop.copy(alpha = 0.45f),
              border = BorderStroke(1.dp, if (sel) pal.goldAccent else Color.Transparent),
              modifier = Modifier.weight(1f).clickable { onSelectPalette(pal) },
            ) {
              Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                Text(pal.displayName.substringBefore(" "), style = MonoTabularStyle.copy(fontSize = 10.sp), color = p.textPrimary)
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Sound Effects", style = MaterialTheme.typography.bodyMedium, color = p.textPrimary)
          Switch(
            checked = settings.soundEnabled,
            onCheckedChange = onToggleSound,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = p.goldAccent),
          )
        }

        Button(
          onClick = onResume,
          colors = ButtonDefaults.buttonColors(containerColor = p.goldAccent, contentColor = Color.Black),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("balloon_resume_button"),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("RESUME", fontWeight = FontWeight.Black)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = onRestart,
            border = BorderStroke(1.dp, p.p1Accent),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.p1Accent),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).height(46.dp),
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("RESTART", fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = onSetupHub,
            border = BorderStroke(1.dp, p.textMuted),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f).height(46.dp),
          ) {
            Text("LOBBY", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun BalloonArcheryVictoryModal(
  settings: BalloonArcherySettings,
  snapshot: BalloonArcherySnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p = settings.paletteId
  var showLeaderboard by remember { mutableStateOf(false) }

  val p1Name = LeaderboardStore.p1Name
  val p2Name = if (settings.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU) "CPU ARCHER" else LeaderboardStore.p2Name

  val headline =
    when {
      settings.playerSetup == BalloonPlayerSetup.SOLO_HIGHSCORE -> "RUN COMPLETE!"
      snapshot.winnerPlayer == 1 -> "$p1Name WINS!"
      snapshot.winnerPlayer == 2 -> "$p2Name WINS!"
      else -> "DRAW MATCH!"
    }

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = p.hudSurface,
      border = BorderStroke(2.dp, p.goldAccent),
      modifier = Modifier.fillMaxWidth().widthIn(max = 440.dp),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = p.goldAccent, modifier = Modifier.padding(top = 4.dp))
        Text(
          headline,
          style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
          color = p.goldAccent,
          textAlign = TextAlign.Center,
        )

        if (settings.playerSetup == BalloonPlayerSetup.SOLO_HIGHSCORE) {
          Text(
            "${snapshot.p1.score} PTS",
            style = MonoTabularStyle.copy(fontSize = 36.sp, fontWeight = FontWeight.Black),
            color = p.p1Accent,
          )
          Text(
            "${snapshot.p1.poppedCount} Balloons Popped · Best Skewer ${snapshot.p1.bestMultiPop}×",
            style = MaterialTheme.typography.bodyMedium,
            color = p.textPrimary,
          )
        } else {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            VictoryScoreCard(
              name = p1Name,
              score = snapshot.p1.score,
              popped = snapshot.p1.poppedCount,
              accent = p.p1Accent,
              isWinner = snapshot.winnerPlayer == 1,
              modifier = Modifier.weight(1f),
            )
            VictoryScoreCard(
              name = p2Name,
              score = snapshot.p2.score,
              popped = snapshot.p2.poppedCount,
              accent = p.p2Accent,
              isWinner = snapshot.winnerPlayer == 2,
              modifier = Modifier.weight(1f),
            )
          }
        }

        OutlinedButton(
          onClick = { showLeaderboard = true },
          border = BorderStroke(1.5.dp, p.goldAccent),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = p.goldAccent),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("balloon_victory_leaderboard_button"),
        ) {
          Icon(Icons.Filled.EmojiEvents, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("VIEW HIGHSCORE LEADERBOARD", fontWeight = FontWeight.Black)
        }

        Button(
          onClick = onPlayAgain,
          colors = ButtonDefaults.buttonColors(containerColor = p.goldAccent, contentColor = Color.Black),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(52.dp).testTag("balloon_play_again_button"),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("PLAY AGAIN", fontWeight = FontWeight.Black)
        }

        OutlinedButton(
          onClick = onChangeMode,
          border = BorderStroke(1.dp, p.textMuted),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(46.dp),
        ) {
          Text("CHANGE MODE / LOBBY", fontWeight = FontWeight.Bold)
        }
      }
    }
  }

  if (showLeaderboard) {
    GameLeaderboardDialog(game = ArcadeGame.BALLOON_ARCHERY, onDismiss = { showLeaderboard = false })
  }
}

@Composable
private fun VictoryScoreCard(
  name: String,
  score: Int,
  popped: Int,
  accent: Color,
  isWinner: Boolean,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = accent.copy(alpha = if (isWinner) 0.22f else 0.08f),
    border = BorderStroke(if (isWinner) 2.dp else 1.dp, accent.copy(alpha = if (isWinner) 1f else 0.4f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(name, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = accent, maxLines = 1)
      Text("$score", style = MonoTabularStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Black), color = Color.White)
      Text("$popped popped", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFCBD5E1))
    }
  }
}

@Composable
fun BalloonArcheryHowToPlayDialog(
  palette: BalloonPaletteId,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = palette.hudSurface,
      border = BorderStroke(1.5.dp, palette.goldAccent),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          "HOW TO PLAY BALLOON BOW",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
          color = palette.goldAccent,
        )
        Text(
          "• Aim & Shoot: Use the Bow Control Deck below the playfield — drag up/down on the Aim pad to aim your bow and right for piercing power, then release (or tap SHOOT) to fire!",
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textPrimary,
        )
        Text(
          "• Color Point Tiers: Balloons float up and off the top of the screen. Red = 10, Blue = 25, Green = 50, Purple = 100, Gold = 200, and rare Rainbow Stars = 350 pts!",
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textPrimary,
        )
        Text(
          "• Piercing Combos: Full-draw arrows glow gold and pierce up to 3 balloons in a single shot for +25 Double and +60 Triple Skewer bonuses!",
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textPrimary,
        )
        Text(
          "• Multiplayer Modes: Play Split-Screen 2P simultaneously or Turn-Based full-screen (both players face the exact same balloon waves). Highscore wins!",
          style = MaterialTheme.typography.bodyMedium,
          color = palette.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(containerColor = palette.goldAccent, contentColor = Color.Black),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text("GOT IT!", fontWeight = FontWeight.Black)
        }
      }
    }
  }
}
