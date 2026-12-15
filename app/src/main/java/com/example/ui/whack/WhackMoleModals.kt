package com.example.ui.whack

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
import com.example.model.GameMode
import com.example.model.WhackMoleSettings
import com.example.model.WhackPaletteId
import com.example.model.WhackSpeedTier
import com.example.model.WhackVariant
import com.example.ui.theme.MonoTabularStyle
import com.example.whack.WhackMoleSnapshot

@Composable
fun WhackMolePauseModal(
  settings: WhackMoleSettings,
  onSelectVariant: (WhackVariant) -> Unit,
  onSelectSpeed: (WhackSpeedTier) -> Unit,
  onSelectPalette: (WhackPaletteId) -> Unit,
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
          .background(pal.bgTop)
          .border(1.5.dp, pal.accentGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("WHACK PAUSED", color = pal.accentGold, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = 1.5.sp)

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WhackVariant.entries.forEach { v ->
          val sel = settings.variant == v
          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (sel) pal.accentGold else Color.White.copy(alpha = 0.08f))
                .clickable { onSelectVariant(v) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(v.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        WhackSpeedTier.entries.forEach { sp ->
          val sel = settings.speedTier == sp
          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (sel) pal.p1Color else Color.White.copy(alpha = 0.08f))
                .clickable { onSelectSpeed(sp) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(sp.displayName, color = if (sel) Color.Black else Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        WhackPaletteId.entries.forEach { p ->
          val sel = settings.paletteId == p
          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(p.turfBot)
                .border(if (sel) 2.dp else 1.dp, if (sel) p.accentGold else Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                .clickable { onSelectPalette(p) }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(p.displayName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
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
          colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = pal.accentGold),
        )
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("whack_resume_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = pal.accentGold, contentColor = Color.Black),
      ) {
        Text("RESUME", fontWeight = FontWeight.Black, fontSize = 15.sp)
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).height(48.dp).testTag("whack_restart_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("RESTART", color = Color.White, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onSetupHub,
          modifier = Modifier.weight(1f).height(48.dp).testTag("whack_lobby_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("LOBBY", color = Color.White, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun WhackMoleVictoryModal(
  gameMode: GameMode,
  palette: WhackPaletteId,
  snapshot: WhackMoleSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val opp = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    if (snapshot.isCoop) {
      if (snapshot.coopVictory == true) "CO-OP GOAL CLEARED!" else "TIME'S UP!"
    } else {
      when {
        snapshot.isTie -> "BUZZER TIE!"
        snapshot.winnerIsP1 == true -> "PLAYER 1 WINS!"
        else -> "$opp WINS!"
      }
    }
  val accent =
    if (snapshot.isCoop) {
      if (snapshot.coopVictory == true) palette.accentGold else Color(0xFFF87171)
    } else {
      when {
        snapshot.isTie -> palette.accentGold
        snapshot.winnerIsP1 == true -> palette.p1Color
        else -> palette.p2Color
      }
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
          .background(palette.bgTop)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(title, color = accent, fontWeight = FontWeight.Black, fontSize = 24.sp, textAlign = TextAlign.Center)

      if (snapshot.isCoop) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.White.copy(alpha = 0.06f))
              .padding(vertical = 14.dp, horizontal = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = "${snapshot.coopScore} / ${snapshot.coopTarget} PTS",
            style = MonoTabularStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Black),
            color = palette.accentGold,
          )
          Text(
            text = "P1 Hits: ${snapshot.coopP1Hits} · $opp Hits: ${snapshot.coopP2Hits} · Bosses KO'd: ${snapshot.coopBossesDefeated}",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
          )
        }
      } else {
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
              style = MonoTabularStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Black),
              color = palette.p1Color,
            )
            Text("${snapshot.p1.whacks} Hits · Best ${snapshot.p1.bestStreak}", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(opp, color = palette.p2Color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text(
              "${snapshot.p2.score}",
              style = MonoTabularStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Black),
              color = palette.p2Color,
            )
            Text("${snapshot.p2.whacks} Hits · Best ${snapshot.p2.bestStreak}", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
          }
        }
      }

      Spacer(Modifier.height(4.dp))

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("whack_play_again_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
      ) {
        Text("PLAY AGAIN", fontWeight = FontWeight.Black, fontSize = 16.sp)
      }

      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("whack_change_mode_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text("BACK TO LOBBY", color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun WhackMoleHowToPlayDialog(
  palette: WhackPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgTop,
    title = { Text("How to Play Whack Rivals", color = palette.accentGold, fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Competitive Duel: Both players play on twin upright 3×3 mole cabinets receiving the exact same pop-up waves — chain 5+ hits for ×2 and 10+ hits for ×3!", color = Color.White)
        Text("2. Special Moles: Tap Golden Crown Moles (+30), Quick Cyan Moles (+25), and double-tap Yellow Hard-Hat Moles (+35) — NEVER tap Red Bomb Critters (-25)!", color = Color.White)
        Text("3. Co-Op Team Blitz: Share a giant 12-hole board with a friend or CPU partner to hit the Team Score target before time runs out, and double-team 5-HP Boss Moles together for +80 pts!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("GOT IT", color = palette.accentGold, fontWeight = FontWeight.Black)
      }
    },
  )
}
