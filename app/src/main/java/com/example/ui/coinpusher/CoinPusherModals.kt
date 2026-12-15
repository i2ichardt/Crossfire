package com.example.ui.coinpusher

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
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
import com.example.coinpusher.CoinPusherSnapshot
import com.example.model.CoinPusherPaletteId
import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherVariant
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle

@Composable
fun CoinPusherPauseModal(
  settings: CoinPusherSettings,
  onSelectVariant: (CoinPusherVariant) -> Unit,
  onSelectPalette: (CoinPusherPaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.74f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 420.dp)
          .fillMaxWidth(0.90f)
          .clip(RoundedCornerShape(22.dp))
          .background(pal.cabinetTop)
          .border(1.5.dp, pal.ledAccent.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("PUSHER PAUSED", color = pal.ledAccent, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = 1.5.sp)

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CoinPusherVariant.entries.forEach { v ->
          val sel = settings.variant == v
          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (sel) pal.ledAccent else Color.White.copy(alpha = 0.08f))
                .clickable { onSelectVariant(v) }
                .padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(v.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp, textAlign = TextAlign.Center)
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CoinPusherPaletteId.entries.forEach { p ->
          val sel = settings.paletteId == p
          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(p.cabinetBot)
                .border(if (sel) 2.dp else 1.dp, if (sel) p.ledAccent else Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                .clickable { onSelectPalette(p) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(p.displayName, color = p.ledAccent, fontWeight = FontWeight.Bold, fontSize = 11.sp)
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Sound Effects", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Switch(
          checked = settings.soundEnabled,
          onCheckedChange = onToggleSound,
          colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = pal.ledAccent),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pusher_resume_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = pal.ledAccent, contentColor = Color.Black),
      ) {
        Text("RESUME", fontWeight = FontWeight.Black, fontSize = 15.sp)
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).height(48.dp).testTag("pusher_restart_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("RESTART", color = Color.White, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onSetupHub,
          modifier = Modifier.weight(1f).height(48.dp).testTag("pusher_lobby_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("LOBBY", color = Color.White, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun CoinPusherVictoryModal(
  gameMode: GameMode,
  palette: CoinPusherPaletteId,
  snapshot: CoinPusherSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val opp = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    when {
      snapshot.isTie -> "DEAD-HEAT TIE!"
      snapshot.winnerIsP1 == true -> "PLAYER 1 WINS!"
      else -> "$opp WINS!"
    }
  val accent =
    when {
      snapshot.isTie -> palette.coinGold
      snapshot.winnerIsP1 == true -> palette.p1Color
      else -> palette.p2Color
    }

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 420.dp)
          .fillMaxWidth(0.90f)
          .clip(RoundedCornerShape(24.dp))
          .background(palette.cabinetTop)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(title, color = accent, fontWeight = FontWeight.Black, fontSize = 24.sp, textAlign = TextAlign.Center)
      if (snapshot.winReason.isNotEmpty()) {
        Text(snapshot.winReason, color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp, textAlign = TextAlign.Center)
      }

      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("PLAYER 1", color = palette.p1Color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
          Text(
            "${snapshot.p1.score}",
            style = MonoTabularStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Black),
            color = palette.p1Color,
          )
          Text(
            "${snapshot.p1.cardsCollected.size}/${snapshot.activeSetSuits.size} Cards · ${snapshot.p1.towersToppled} Twr",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(opp, color = palette.p2Color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
          Text(
            "${snapshot.p2.score}",
            style = MonoTabularStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Black),
            color = palette.p2Color,
          )
          Text(
            "${snapshot.p2.cardsCollected.size}/${snapshot.activeSetSuits.size} Cards · ${snapshot.p2.towersToppled} Twr",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
          )
        }
      }

      Spacer(Modifier.height(4.dp))

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pusher_play_again_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
      ) {
        Text("PLAY AGAIN", fontWeight = FontWeight.Black, fontSize = 16.sp)
      }

      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pusher_change_mode_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text("BACK TO LOBBY", color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun CoinPusherHowToPlayDialog(
  palette: CoinPusherPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.cabinetTop,
    title = { Text("How to Play Coin Pusher 3D", color = palette.ledAccent, fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Tap Anywhere on Your 3D Deck to Drop: Coins fall onto the moving upper shelf and shove the pile over the front ledge!", color = Color.White)
        Text("2. Hit the Sweeping ★ BONUS ★ Gate: Aim drops through the moving back gate to charge your MEGA COIN, raise 3D Side Guard Rails, spawn Coin Towers, or trigger Coin Rain!", color = Color.White)
        Text("3. Coin Towers & Bonus Coins: Shove towering 3D coin stacks over the front lip for huge point bursts, collect 2× Gold Coins, Rail Tokens (block side gutters), and Rain Tokens (8-coin shower)!", color = Color.White)
        Text("4. Card Sets Mode: Push all foil Prize Cards (Dragon, Crown, Rocket, Crystal, Nova, Trophy) off the edge to finish your set first!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("GOT IT", color = palette.ledAccent, fontWeight = FontWeight.Black)
      }
    },
  )
}
