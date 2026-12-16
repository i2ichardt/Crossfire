package com.example.ui.hangman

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
import com.example.hangman.HangmanSnapshot
import com.example.model.HangmanCategory
import com.example.model.HangmanPaletteId
import com.example.model.HangmanPlayStyle
import com.example.model.HangmanSettings
import com.example.ui.theme.MonoTabularStyle

@Composable
fun HangmanPauseModal(
  settings: HangmanSettings,
  onSelectPalette: (HangmanPaletteId) -> Unit,
  onSelectCategory: (HangmanCategory) -> Unit,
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
      color = p.boardSurface,
      border = BorderStroke(1.5.dp, p.accentGold),
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          "PAUSED",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
          color = p.accentGold,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Sound Effects", color = p.inkPrimary, style = MaterialTheme.typography.bodyMedium)
          Switch(
            checked = settings.soundEnabled,
            onCheckedChange = onToggleSound,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = p.hitGreen),
          )
        }

        Text("THEME", style = MonoTabularStyle.copy(fontSize = 10.sp), color = p.inkMuted)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          HangmanPaletteId.entries.forEach { pal ->
            val selected = pal == settings.paletteId
            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(if (selected) pal.accentGold else pal.bgBottom)
                  .clickable { onSelectPalette(pal) }
                  .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                pal.displayName.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.Black else pal.inkPrimary,
                maxLines = 1,
              )
            }
          }
        }

        Button(
          onClick = onResume,
          colors = ButtonDefaults.buttonColors(containerColor = p.hitGreen, contentColor = Color.Black),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hangman_resume_button"),
        ) {
          Text("RESUME", fontWeight = FontWeight.Black)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = onRestart,
            border = BorderStroke(1.dp, p.accentGold),
            modifier = Modifier.weight(1f).height(46.dp).testTag("hangman_restart_button"),
          ) {
            Text("RESTART", color = p.accentGold, fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = onSetupHub,
            border = BorderStroke(1.dp, p.boardBorder),
            modifier = Modifier.weight(1f).height(46.dp).testTag("hangman_lobby_button"),
          ) {
            Text("SETUP", color = p.inkPrimary, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun HangmanVictoryModal(
  palette: HangmanPaletteId,
  snapshot: HangmanSnapshot,
  onPlayAgain: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val headline =
    when (snapshot.playStyle) {
      HangmanPlayStyle.COMPETITIVE_2P ->
        when (snapshot.winnerPlayer) {
          1 -> "PLAYER 1 WINS!"
          2 -> "PLAYER 2 WINS!"
          else -> "TIED MATCH!"
        }
      HangmanPlayStyle.COOP_2P ->
        if (snapshot.wordsSolvedCount >= snapshot.wordsMissedCount && snapshot.wordsSolvedCount > 0) {
          "TEAM VICTORY!"
        } else {
          "MATCH COMPLETE!"
        }
      HangmanPlayStyle.SOLO ->
        if (snapshot.wordsSolvedCount >= snapshot.wordsMissedCount && snapshot.wordsSolvedCount > 0) {
          "GREAT SOLVING!"
        } else {
          "GAME OVER"
        }
    }

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.boardSurface,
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
        Text(
          "Final Word: ${snapshot.secretWord}",
          style = MonoTabularStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
          color = palette.inkPrimary,
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.bgBottom.copy(alpha = 0.65f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
              VictoryRow("Player 1 Score", "${snapshot.p1Score} PTS", palette.p1Color)
              VictoryRow("Player 2 Score", "${snapshot.p2Score} PTS", palette.p2Color)
            } else {
              VictoryRow("Total Score", "${snapshot.p1Score} PTS", palette.accentGold)
            }
            VictoryRow("Words Solved", "${snapshot.wordsSolvedCount} / ${snapshot.targetRounds}", palette.hitGreen)
            VictoryRow("Best Streak", "${snapshot.bestStreakInMatch}", palette.inkPrimary)
          }
        }

        Spacer(Modifier.height(4.dp))
        Button(
          onClick = onPlayAgain,
          colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold, contentColor = Color.Black),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("hangman_play_again_button"),
        ) {
          Text("PLAY AGAIN", fontWeight = FontWeight.Black)
        }
        OutlinedButton(
          onClick = onSetupHub,
          border = BorderStroke(1.dp, palette.boardBorder),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(46.dp).testTag("hangman_victory_lobby_button"),
        ) {
          Text("BACK TO SETUP", color = palette.inkPrimary, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun VictoryRow(label: String, value: String, valueColor: Color) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFCBD5E1))
    Text(value, style = MonoTabularStyle.copy(fontWeight = FontWeight.Black), color = valueColor)
  }
}

@Composable
fun HangmanHowToPlayDialog(
  palette: HangmanPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.boardSurface,
    titleContentColor = palette.accentGold,
    textContentColor = palette.inkPrimary,
    title = { Text("HOW TO PLAY HANGMAN DUEL", fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Host Word Mode: A non-playing host types any custom Category & secret Word/Phrase (masked from view), locks it, and hands the device to the players.")
        Text("• CPU 50-Word Bank: Pick from 6 categories — each packed with 50 unique words picked at random.")
        Text("• Guessing: Correct letters award +100 pts each and keep your turn in 2P Versus. Wrong letters add a body part (6 misses ends the round).")
        Text("• Solve & Hints: Tap SOLVE at any time to type the entire word for a huge bonus, or tap the lightbulb for a free letter reveal!")
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("GOT IT", color = palette.accentGold, fontWeight = FontWeight.Black)
      }
    },
  )
}
