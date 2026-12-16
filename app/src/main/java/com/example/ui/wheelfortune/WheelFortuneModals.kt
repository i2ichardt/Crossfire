package com.example.ui.wheelfortune

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.WheelFortuneSettings
import com.example.model.WheelPaletteId
import com.example.ui.theme.MonoTabularStyle
import com.example.wheelfortune.WheelFortuneSnapshot
import kotlin.math.sin

@Composable
fun WheelFortunePauseModal(
  settings: WheelFortuneSettings,
  onSelectPalette: (WheelPaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val p = settings.paletteId
  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.76f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    WheelGlassCard(
      palette = p,
      cornerRadius = 26.dp,
      accentBorder = p.accentGold.copy(alpha = 0.85f),
      borderWidth = 1.6.dp,
      elevation = 16.dp,
      modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          "SHOW PAUSED",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.2.sp),
          color = p.goldHighlight,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = p.bgBottom.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, p.goldHighlight.copy(alpha = 0.2f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Broadcast Sound FX", color = p.textPrimary, fontWeight = FontWeight.Bold)
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = onToggleSound,
              colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF1A1000), checkedTrackColor = p.accentGold),
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            "STUDIO LIGHTING",
            style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
            color = p.textMuted,
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            WheelPaletteId.entries.forEach { pal ->
              val selected = pal == settings.paletteId
              val shape = RoundedCornerShape(12.dp)
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(
                      if (selected) Brush.verticalGradient(listOf(pal.goldHighlight, pal.accentGold))
                      else Brush.verticalGradient(listOf(pal.stageSurface, pal.bgBottom)),
                    )
                    .border(1.dp, if (selected) Color.White else pal.goldHighlight.copy(alpha = 0.25f), shape)
                    .clickable { onSelectPalette(pal) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  pal.displayName.substringBefore(" "),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                  color = if (selected) Color(0xFF1A1000) else pal.textPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }

        WheelGlossyButton(
          onClick = onResume,
          topColor = p.goldHighlight,
          midColor = p.accentGold,
          bottomColor = p.goldDeep,
          lipColor = Color(0xFF6B3D00),
          height = 50.dp,
          cornerRadius = 14.dp,
          modifier = Modifier.fillMaxWidth().testTag("wheel_resume_button"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(6.dp))
          Text("RESUME SHOW", fontWeight = FontWeight.Black, color = Color(0xFF1A1000))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = onRestart,
            border = BorderStroke(1.2.dp, p.accentGold.copy(alpha = 0.8f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(46.dp).testTag("wheel_restart_button"),
          ) {
            Text("RESTART", color = p.goldHighlight, fontWeight = FontWeight.Bold)
          }
          OutlinedButton(
            onClick = onSetupHub,
            border = BorderStroke(1.2.dp, p.goldHighlight.copy(alpha = 0.35f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(46.dp).testTag("wheel_lobby_button"),
          ) {
            Text("SETUP", color = p.textPrimary, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun WheelFortuneVictoryModal(
  gameMode: GameMode,
  palette: WheelPaletteId,
  snapshot: WheelFortuneSnapshot,
  onPlayAgain: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val p2Label = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU RIVAL" else "PLAYER 2"
  val headline =
    when (snapshot.matchWinner) {
      1 -> "PLAYER 1 IS CHAMPION!"
      2 -> "$p2Label WINS THE SHOW!"
      else -> "TIE GAME!"
    }

  val infinite = rememberInfiniteTransition(label = "victory_confetti")
  val confettiPhase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
      label = "confetti_fall",
    )

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.82f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    // Ambient floating golden confetti sparkles across backdrop
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val confettiColors = listOf(palette.goldHighlight, palette.accentGold, palette.p1Color, palette.p2Color, Color.White)
      for (i in 0 until 28) {
        val xBase = ((i * 73) % 100) / 100f * w
        val y = (((i * 37) % 100) / 100f + confettiPhase) % 1f * h
        val drift = sin((confettiPhase * 6.283f + i).toDouble()).toFloat() * 16f
        val col = confettiColors[i % confettiColors.size]
        drawCircle(col.copy(alpha = 0.65f), radius = if (i % 3 == 0) 4.5f else 3f, center = Offset(xBase + drift, y))
      }
    }

    val cardShape = RoundedCornerShape(26.dp)
    Box(
      modifier =
        Modifier
          .widthIn(max = 420.dp)
          .fillMaxWidth()
          .shadow(20.dp, cardShape, spotColor = palette.accentGold.copy(alpha = 0.5f))
          .clip(cardShape)
          .background(Brush.verticalGradient(listOf(palette.stageSurface, palette.bgBottom)))
          .border(
            width = 1.8.dp,
            brush = Brush.linearGradient(listOf(palette.goldHighlight, palette.accentGold, palette.goldDeep)),
            shape = cardShape,
          ),
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Glamorous 3D Wheel Celebration Banner Header
        Box(modifier = Modifier.fillMaxWidth().height(126.dp)) {
          Image(
            painter = painterResource(id = R.drawable.img_wheel_hero_banner_1797384677077),
            contentDescription = "Victory Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    listOf(Color.Black.copy(alpha = 0.15f), palette.stageSurface.copy(alpha = 0.96f)),
                  ),
                ),
          )
          // Glowing Gold Trophy Medallion
          Box(
            modifier =
              Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .size(56.dp)
                .shadow(10.dp, CircleShape, spotColor = palette.accentGold)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(palette.goldHighlight, palette.accentGold, palette.goldDeep)))
                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(30.dp))
          }
        }

        Column(
          modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            headline,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
            color = palette.goldHighlight,
            textAlign = TextAlign.Center,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.boardGreen.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.45f)),
          ) {
            Text(
              snapshot.phrase,
              style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
              color = Color.White,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.bgBottom.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, palette.goldHighlight.copy(alpha = 0.24f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("PLAYER 1 BANK", color = palette.p1Color, fontWeight = FontWeight.Black, style = MonoTabularStyle.copy(fontSize = 12.sp))
                Text(
                  formatWheelCash(snapshot.p1TotalBank),
                  style = MonoTabularStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
                  color = Color.White,
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text("$p2Label BANK", color = palette.p2Color, fontWeight = FontWeight.Black, style = MonoTabularStyle.copy(fontSize = 12.sp))
                Text(
                  formatWheelCash(snapshot.p2TotalBank),
                  style = MonoTabularStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
                  color = Color.White,
                )
              }
            }
          }

          Spacer(Modifier.height(2.dp))
          WheelGlossyButton(
            onClick = onPlayAgain,
            topColor = palette.goldHighlight,
            midColor = palette.accentGold,
            bottomColor = palette.goldDeep,
            lipColor = Color(0xFF6B3D00),
            height = 52.dp,
            cornerRadius = 16.dp,
            modifier = Modifier.fillMaxWidth().testTag("wheel_play_again_button"),
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("PLAY AGAIN", fontWeight = FontWeight.Black, color = Color(0xFF1A1000), letterSpacing = 0.8.sp)
          }

          OutlinedButton(
            onClick = onSetupHub,
            border = BorderStroke(1.2.dp, palette.goldHighlight.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("wheel_victory_lobby_button"),
          ) {
            Text("BACK TO SETUP", color = palette.textPrimary, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun WheelFortuneHowToPlayDialog(
  palette: WheelPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.stageSurface,
    titleContentColor = palette.goldHighlight,
    textContentColor = palette.textPrimary,
    shape = RoundedCornerShape(24.dp),
    title = {
      Text(
        "HOW TO PLAY FORTUNE WHEEL",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 0.7.sp),
        color = palette.goldHighlight,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HowToPlayRule("Spin the Wheel", "Swipe directly on the 24-wedge wheel or tap SPIN! Land on cash ($500–$2,500), FREE PLAY, WILD ($750), or MYSTERY ($1,000).", palette)
        HowToPlayRule("Guess Consonants", "Earn the wedge amount multiplied by how many times your letter lights up on the board, and keep your turn.", palette)
        HowToPlayRule("Buy a Vowel ($250)", "Spend $250 from your round bank to illuminate A, E, I, O, or U.", palette)
        HowToPlayRule("Watch Out", "BANKRUPT wipes your round cash and passes the turn; LOSE TURN hands control over.", palette)
        HowToPlayRule("Solve to Bank", "Only the contestant who solves the puzzle banks their round winnings (minimum $1,000) toward the show total!", palette)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("LET'S SPIN!", color = palette.accentGold, fontWeight = FontWeight.Black)
      }
    },
  )
}

@Composable
private fun HowToPlayRule(title: String, body: String, palette: WheelPaletteId) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), color = palette.accentGold)
    Text(body, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary.copy(alpha = 0.92f))
  }
}
