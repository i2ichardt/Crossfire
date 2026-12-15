package com.example.ui.hoops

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
import com.example.hoops.ArcadeHoopsSnapshot
import com.example.model.ArcadeHoopsSettings
import com.example.model.GameMode
import com.example.model.HoopsPaletteId
import com.example.model.HoopsSpeedTier
import com.example.model.HoopsVariant
import com.example.ui.theme.MonoTabularStyle

@Composable
fun ArcadeHoopsPauseModal(
  settings: ArcadeHoopsSettings,
  onSelectVariant: (HoopsVariant) -> Unit,
  onSelectSpeed: (HoopsSpeedTier) -> Unit,
  onSelectPalette: (HoopsPaletteId) -> Unit,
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
          .border(1.5.dp, pal.ledAccent.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
          .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("GAME PAUSED", color = pal.ledAccent, fontWeight = FontWeight.Black, fontSize = 22.sp, letterSpacing = 1.5.sp)

      Text("Machine Mode (restarts)", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HoopsVariant.entries.forEach { v ->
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

      Text("Arrow Speed", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HoopsSpeedTier.entries.forEach { sp ->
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
        HoopsPaletteId.entries.forEach { p ->
          val sel = settings.paletteId == p
          Box(
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(p.bgBot)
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
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hoops_resume_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = pal.ledAccent, contentColor = Color.Black),
      ) {
        Text("RESUME", fontWeight = FontWeight.Black, fontSize = 15.sp)
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).height(48.dp).testTag("hoops_restart_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("RESTART", color = Color.White, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = onSetupHub,
          modifier = Modifier.weight(1f).height(48.dp).testTag("hoops_lobby_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("LOBBY", color = Color.White, fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
fun ArcadeHoopsVictoryModal(
  gameMode: GameMode,
  palette: HoopsPaletteId,
  snapshot: ArcadeHoopsSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val opp = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val title =
    when {
      snapshot.isTie -> "BUZZER TIE GAME!"
      snapshot.winnerIsP1 == true -> "PLAYER 1 WINS!"
      else -> "$opp WINS!"
    }
  val accent =
    when {
      snapshot.isTie -> palette.moneyGold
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
          .background(palette.bgTop)
          .border(2.dp, accent, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(title, color = accent, fontWeight = FontWeight.Black, fontSize = 24.sp, textAlign = TextAlign.Center)

      // Final Score Box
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
            style = MonoTabularStyle.copy(fontSize = 30.sp, fontWeight = FontWeight.Black),
            color = palette.p1Color,
          )
          Text(
            "${snapshot.p1.swishes} Swish · ${snapshot.p1.bestStreak} Streak",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(opp, color = palette.p2Color, fontWeight = FontWeight.Bold, fontSize = 11.sp)
          Text(
            "${snapshot.p2.score}",
            style = MonoTabularStyle.copy(fontSize = 30.sp, fontWeight = FontWeight.Black),
            color = palette.p2Color,
          )
          Text(
            "${snapshot.p2.swishes} Swish · ${snapshot.p2.bestStreak} Streak",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
          )
        }
      }

      Spacer(Modifier.height(4.dp))

      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("hoops_play_again_button"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.Black),
      ) {
        Text("PLAY AGAIN", fontWeight = FontWeight.Black, fontSize = 16.sp)
      }

      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("hoops_change_mode_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Text("BACK TO LOBBY", color = Color.White, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
fun ArcadeHoopsHowToPlayDialog(
  palette: HoopsPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgTop,
    title = { Text("How to Play Arcade Hoops", color = palette.ledAccent, fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Watch the Direction Arrow: Your aiming arrow sweeps back and forth above the ball launcher.", color = Color.White)
        Text("2. Tap LAUNCH BALL: Hit the Launch button when the arrow lines up with the hoop — in Moving Hoop mode or Clutch Time, lead the sliding backboard!", color = Color.White)
        Text("3. Swishes, Money Balls & Fire: Regular baskets score +2, clean nothing-but-net Swishes score +3, every Gold Money Ball pays 2× points, and 3 makes in a row ignites ON FIRE (+1 bonus per bucket)!", color = Color.White)
        Text("4. Clutch Time: In the final 15 seconds every basket earns an extra +1 Clutch Bonus — buzzer-beaters in flight count!", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("GOT IT", color = palette.ledAccent, fontWeight = FontWeight.Black)
      }
    },
  )
}
