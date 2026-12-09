package com.example.ui.gallery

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
import com.example.gallery.GallerySnapshot
import com.example.model.GalleryControlMode
import com.example.model.GalleryPaletteId
import com.example.model.GallerySettings
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.GameMode
import com.example.ui.boardgames.SelectablePill
import com.example.ui.theme.MonoTabularStyle

@Composable
fun GalleryPauseModal(
  settings: GallerySettings,
  onSelectPalette: (GalleryPaletteId) -> Unit,
  onSelectVariant: (GalleryVariant) -> Unit,
  onSelectControlMode: (GalleryControlMode) -> Unit,
  onSelectWinRule: (GalleryWinRule) -> Unit,
  onToggleSound: (Boolean) -> Unit,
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
          .background(pal.backdropBot)
          .border(2.dp, pal.goldColor, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text("GALLERY PAUSED", style = MaterialTheme.typography.headlineSmall, color = pal.goldColor)

      Text("RANGE MODE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GalleryVariant.entries.forEach { v ->
          SelectablePill(
            label = v.displayName.uppercase(),
            selected = settings.variant == v,
            accent = pal.goldColor,
            onClick = { onSelectVariant(v) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("SHOOTING CONTROLS", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GalleryControlMode.entries.forEach { ctrl ->
          SelectablePill(
            label = ctrl.displayName.uppercase(),
            selected = settings.controlMode == ctrl,
            accent = pal.p2Color,
            onClick = { onSelectControlMode(ctrl) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("WIN RULE", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GalleryWinRule.entries.forEach { r ->
          SelectablePill(
            label = r.displayName.uppercase(),
            selected = settings.winRule == r,
            accent = pal.p1Color,
            onClick = { onSelectWinRule(r) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Text("THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GalleryPaletteId.entries.forEach { p ->
          SelectablePill(
            label = p.displayName,
            selected = settings.paletteId == p,
            accent = p.goldColor,
            onClick = { onSelectPalette(p) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Sound Effects", color = Color.White)
        Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
      }

      Button(
        onClick = onResume,
        colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("gallery_resume_btn"),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("RESUME SHOOTING")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(6.dp))
        Text("RESTART GALLERY", color = Color.White)
      }
      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("RETURN TO LOBBY", color = pal.goldColor)
      }
    }
  }
}

@Composable
fun GalleryVictoryModal(
  gameMode: GameMode,
  palette: GalleryPaletteId,
  snapshot: GallerySnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val p1Won = snapshot.winnerIsP1 != false
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  val winnerTitle =
    when {
      p1Won -> "PLAYER 1 TOP GUN!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU SHARPSHOOTER!"
      else -> "PLAYER 2 TOP GUN!"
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
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(palette.backdropBot)
          .border(2.dp, if (p1Won) palette.p1Color else palette.p2Color, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.goldColor, modifier = Modifier.size(48.dp))
      Text(winnerTitle, style = MaterialTheme.typography.headlineMedium, color = if (p1Won) palette.p1Color else palette.p2Color)
      Text(
        "FINAL SCORE: P1 ${snapshot.p1Score} — ${snapshot.p2Score} $oppLabel",
        style = MonoTabularStyle.copy(fontSize = 14.sp),
        color = Color(0xFFE2E8F0),
      )
      Text(
        snapshot.statusBanner,
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = palette.goldColor,
      )
      Button(
        onClick = onPlayAgain,
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = Color.Black),
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("gallery_rematch_btn"),
      ) {
        Text("REMATCH")
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("CHANGE MODE", color = Color.White)
      }
    }
  }
}

@Composable
fun GalleryHowToPlayDialog(
  palette: GalleryPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.backdropBot,
    title = { Text("How to Play High Noon Gallery", color = palette.goldColor) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("1. Timed Rush or Shot Limit: Outscore your rival before the gallery clock runs out OR before every shot in your magazine is spent.", color = Color.White)
        Text("2. Tap & Aim vs Fixed Gun: Tap targets directly (or use Aim Pads in Shared Range), OR switch to Fixed Gun where a stationary barrel shoots straight and you time moving targets with the FIRE button!", color = Color.White)
        Text("3. Target Values: Ducks & Bottles = 100 pts, Bullseyes & Sheriff Stars = 250 pts, Golden Prizes = 500 pts. Chain 3+ hits for 1.5× and 5+ for 2.0× multipliers!", color = Color.White)
        Text("4. Watch Your Fire: Hitting a Red Bomb or TNT Crate deducts 150 pts and resets your streak.", color = Color.White)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("GOT IT", color = palette.p1Color) }
    },
  )
}
