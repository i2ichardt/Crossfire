package com.example.ui.chess

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessSnapshot
import com.example.model.ChessPaletteId
import com.example.model.ChessSettings
import com.example.model.ChessTimeControl
import com.example.model.ChessTurnView
import com.example.model.GameMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun ChessPauseModal(
  settings: ChessSettings,
  onSelectTimeControl: (ChessTimeControl) -> Unit,
  onSelectTurnView: (ChessTurnView) -> Unit,
  onSelectPalette: (ChessPaletteId) -> Unit,
  onToggleHints: (Boolean) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResign: () -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(24.dp)
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(22.dp))
          .background(pal.venueBg)
          .border(2.dp, pal.accentGold, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("CHESS PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.accentGold)

      Text("CLOCK", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ChessTimeControl.entries.forEach { tc ->
          SelectablePill(
            label = tc.displayName.uppercase(),
            selected = settings.timeControl == tc,
            accent = pal.accentGold,
            onClick = { onSelectTimeControl(tc) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      if (settings.gameMode == GameMode.TWO_PLAYER_LOCAL) {
        Text("2P BOARD VIEW", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ChessTurnView.entries.forEach { tv ->
            SelectablePill(
              label = tv.displayName.uppercase(),
              selected = settings.turnView == tv,
              accent = Color(0xFF38BDF8),
              onClick = { onSelectTurnView(tv) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      Text("THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ChessPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName.substringBefore(' '),
            selected = settings.paletteId == p,
            accent = p.accentGold,
            onClick = { onSelectPalette(p) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Legal Move Hints", color = Color.White)
        Switch(checked = settings.showLegalHints, onCheckedChange = onToggleHints)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Sound Effects", color = Color.White)
        Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
      }

      Button(
        onClick = onResume,
        colors = ButtonDefaults.buttonColors(containerColor = pal.accentGold, contentColor = Color(0xFF111827)),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("chess_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME MATCH")
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("chess_restart_btn"),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("RESTART")
        }
        OutlinedButton(
          onClick = onResign,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("chess_resign_btn"),
        ) {
          Icon(Icons.Filled.Flag, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("RESIGN", color = Color(0xFFF87171))
        }
      }

      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("chess_setup_btn"),
      ) {
        Text("RETURN TO CHESS LOBBY", color = Color(0xFFCBD5E1))
      }
    }
  }
}

@Composable
fun ChessVictoryModal(
  snapshot: ChessSnapshot,
  settings: ChessSettings,
  onRematch: () -> Unit,
  onLobby: () -> Unit,
) {
  val pal = settings.paletteId
  val headline =
    when {
      snapshot.isDraw -> "MATCH DRAWN"
      snapshot.winnerIsWhite == true -> "WHITE WINS!"
      settings.gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WINS!"
      else -> "BLACK WINS!"
    }

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(24.dp)
          .widthIn(max = 400.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(pal.venueBg)
          .border(2.dp, pal.accentGold, RoundedCornerShape(24.dp))
          .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = pal.accentGold, modifier = Modifier.size(48.dp))
      Text(headline, style = MaterialTheme.typography.headlineMedium, color = pal.accentGold)
      Text(
        text = "${snapshot.endReason.label}  •  ${snapshot.moveCount} plies played",
        style = MonoTabularStyle.copy(fontSize = 13.sp),
        color = Color(0xFFE2E8F0),
      )

      Button(
        onClick = onRematch,
        colors = ButtonDefaults.buttonColors(containerColor = pal.accentGold, contentColor = Color(0xFF111827)),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("chess_rematch_btn"),
      ) {
        Text("PLAY REMATCH")
      }
      OutlinedButton(
        onClick = onLobby,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("chess_lobby_btn"),
      ) {
        Text("CHESS LOBBY")
      }
    }
  }
}

@Composable
fun ChessHowToPlayDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("How to Play Classic Chess") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("• Tap any of your pieces to highlight legal destinations (dots for open squares, rings for captures).")
        Text("• Full rules supported: Kingside & Queenside Castling, En Passant captures, Pawn Promotion, Check, Checkmate, Stalemate, 50-move rule, and Insufficient Material.")
        Text("• 2P Board View: play Face-to-Face across the phone or enable 180° Auto-Flip to rotate the board toward each player on their turn.")
        Text("• Choose Casual (no clock) or 3 / 5 / 10-minute competitive chess clocks, plus 10 AI engine skill levels.")
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT") }
    },
  )
}
