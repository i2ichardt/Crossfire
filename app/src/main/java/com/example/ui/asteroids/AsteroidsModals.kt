package com.example.ui.asteroids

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.asteroids.AsteroidsSnapshot
import com.example.model.AsteroidsPaletteId
import com.example.model.AsteroidsSettings
import com.example.model.AsteroidsVariant
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle

@Composable
fun AsteroidsPauseModal(
  settings: AsteroidsSettings,
  onSelectVariant: (AsteroidsVariant) -> Unit,
  onSelectPalette: (AsteroidsPaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val p = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.75f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = p.hudSurface,
      border = BorderStroke(1.5.dp, p.p1Color),
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          "PAUSED",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
          color = p.p1Color,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AsteroidsVariant.entries.forEach { v ->
            val selected = v == settings.variant
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (selected) p.accentGold else p.spaceTop)
                  .clickable { onSelectVariant(v) }
                  .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                if (v == AsteroidsVariant.COOP_SURVIVAL) "CO-OP" else "SCORE RACE",
                style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                color = if (selected) Color.Black else p.textPrimary,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Sound Effects", color = p.textPrimary)
          Switch(
            checked = settings.soundEnabled,
            onCheckedChange = onToggleSound,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = p.p1Color),
          )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          AsteroidsPaletteId.entries.forEach { pal ->
            val selected = pal == settings.paletteId
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (selected) pal.p1Color else pal.spaceTop)
                  .clickable { onSelectPalette(pal) }
                  .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                pal.displayName.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.Black else pal.textPrimary,
                maxLines = 1,
              )
            }
          }
        }

        Button(
          onClick = onResume,
          colors = ButtonDefaults.buttonColors(containerColor = p.p1Color, contentColor = Color.Black),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("asteroids_resume_button"),
        ) {
          Text("RESUME", fontWeight = FontWeight.Black)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onRestart,
            border = BorderStroke(1.dp, p.accentGold),
            modifier = Modifier.weight(1f).height(46.dp).testTag("asteroids_restart_button"),
          ) {
            Text("RESTART", color = p.accentGold, fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = onSetupHub,
            border = BorderStroke(1.dp, p.textMuted),
            modifier = Modifier.weight(1f).height(46.dp).testTag("asteroids_lobby_button"),
          ) {
            Text("SETUP", color = p.textPrimary, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun AsteroidsVictoryModal(
  gameMode: GameMode,
  palette: AsteroidsPaletteId,
  snapshot: AsteroidsSnapshot,
  onPlayAgain: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val p2Label = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "PLAYER 2"
  val headline =
    if (snapshot.variant == AsteroidsVariant.COOP_SURVIVAL) {
      "CO-OP MISSION COMPLETE!"
    } else {
      when (snapshot.winnerPlayer) {
        1 -> "PLAYER 1 WINS THE RACE!"
        2 -> "$p2Label WINS THE RACE!"
        else -> "RACE COMPLETE!"
      }
    }

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.80f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.hudSurface,
      border = BorderStroke(2.dp, palette.accentGold),
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          headline,
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
          color = palette.accentGold,
          textAlign = TextAlign.Center,
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.spaceTop.copy(alpha = 0.8f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            if (snapshot.variant == AsteroidsVariant.COOP_SURVIVAL) {
              ResultRow("Team High Score", "${snapshot.coopScore} PTS", palette.accentGold)
              ResultRow("Wave Reached", "WAVE ${snapshot.wave}", palette.p1Color)
              ResultRow("P1 Contribution", "${snapshot.ship1.score} PTS (${snapshot.ship1.deaths} KO)", palette.p1Color)
              ResultRow("$p2Label Contribution", "${snapshot.ship2.score} PTS (${snapshot.ship2.deaths} KO)", palette.p2Color)
            } else {
              ResultRow("Player 1 Score", "${snapshot.ship1.score} PTS (${snapshot.ship1.deaths} KO)", palette.p1Color)
              ResultRow("$p2Label Score", "${snapshot.ship2.score} PTS (${snapshot.ship2.deaths} KO)", palette.p2Color)
              ResultRow("Target Goal", "${snapshot.targetScore} PTS", palette.accentGold)
              ResultRow("Death Penalty", "-${snapshot.deathPenalty} PTS each", Color(0xFFFB7185))
            }
            ResultRow("Asteroids Shattered", "${snapshot.rocksDestroyed}", palette.textPrimary)
          }
        }

        Spacer(Modifier.height(4.dp))
        Button(
          onClick = onPlayAgain,
          colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = Color.Black),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("asteroids_play_again_button"),
        ) {
          Text("FLY AGAIN", fontWeight = FontWeight.Black)
        }
        OutlinedButton(
          onClick = onSetupHub,
          border = BorderStroke(1.dp, palette.textMuted),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(46.dp).testTag("asteroids_victory_lobby_button"),
        ) {
          Text("BACK TO SETUP", color = palette.textPrimary, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
    Text(value, style = MonoTabularStyle.copy(fontWeight = FontWeight.Black), color = valueColor)
  }
}

@Composable
fun AsteroidsHowToPlayDialog(
  palette: AsteroidsPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.hudSurface,
    titleContentColor = palette.p1Color,
    textContentColor = palette.textPrimary,
    title = { Text("HOW TO PLAY ASTEROID RUSH", fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Shared Space Arena: Both ships fly together in the same wrap-around asteroid field. Use your directional flight stick to turn & thrust, and tap or hold FIRE to blast rocks and UFOs.")
        Text("• Co-Op High Score Mode: Team up with a shared lives pool! Shatter waves of splitting asteroids together to set a Co-Op High Score (earn +1 bonus shared life every 5,000 points).")
        Text("• Competitive Score Race: Race in the same field to reach the Target Score first! Watch out — every death subtracts points from your total before you respawn.")
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("LAUNCH!", color = palette.accentGold, fontWeight = FontWeight.Black)
      }
    },
  )
}
