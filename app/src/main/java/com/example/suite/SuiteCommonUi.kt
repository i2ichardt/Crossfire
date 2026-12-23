package com.example.suite

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.LeaderboardCatalog
import com.example.ui.leaderboard.GameLeaderboardDialog
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import com.example.ui.theme.studioBackdropDrawableFor

enum class SuiteMode(val shortLabel: String) {
  SOLO("SOLO"),
  CPU("1P VS CPU"),
  TWO_PLAYER("2P LOCAL"),
  COOP("2P CO-OP"),
}

data class SuiteModeOption(
  val mode: SuiteMode,
  val title: String,
  val subtitle: String,
  val buttonLabel: String,
  val accent: Color,
  val icon: ImageVector,
)

@Composable
fun SuiteLobbyScreen(
  game: ArcadeGame,
  title: String,
  subtitle: String,
  bgTop: Color,
  bgBottom: Color,
  primaryAccent: Color,
  secondaryAccent: Color,
  modes: List<SuiteModeOption>,
  rules: List<String>,
  onLaunch: (SuiteMode) -> Unit,
  onBackToPicker: () -> Unit,
) {
  val stats = SuiteStatsStore.statsOf(game)
  val topEntry = LeaderboardStore.topEntry(game)
  var showLeaderboard by remember { mutableStateOf(false) }
  var showRules by remember { mutableStateOf(false) }

  BackHandler { onBackToPicker() }

  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = studioBackdropDrawableFor(game),
      topTint = bgTop,
      bottomTint = bgBottom,
      accentGlow = primaryAccent,
      secondaryGlow = secondaryAccent,
      imageAlpha = 0.56f,
    )

    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              IconButton(
                onClick = onBackToPicker,
                modifier =
                  Modifier
                    .testTag("${game.name.lowercase()}_back_button")
                    .minimumInteractiveComponentSize()
                    .background(Color.Black.copy(alpha = 0.36f), CircleShape)
                    .border(1.2.dp, primaryAccent.copy(alpha = 0.7f), CircleShape),
              ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = primaryAccent)
              }
              Spacer(Modifier.width(12.dp))
              Column {
                Text(title, style = MaterialTheme.typography.headlineLarge, color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              IconButton(
                onClick = { showLeaderboard = true },
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .background(Color.Black.copy(alpha = 0.36f), CircleShape)
                    .border(1.2.dp, Color(0xFFFACC15).copy(alpha = 0.75f), CircleShape),
              ) {
                Icon(Icons.Filled.Leaderboard, contentDescription = "Leaderboard", tint = Color(0xFFFACC15))
              }
              IconButton(
                onClick = { showRules = true },
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .background(Color.Black.copy(alpha = 0.36f), CircleShape)
                    .border(1.2.dp, secondaryAccent.copy(alpha = 0.7f), CircleShape),
              ) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to play", tint = secondaryAccent)
              }
            }
          }
        }

        item {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.46f))
                .border(1.2.dp, primaryAccent.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            SuiteStatCell("${SuiteParkPrefs.kid1Name} WINS", "${stats.p1Wins}", primaryAccent)
            SuiteStatCell("${SuiteParkPrefs.kid2Name} WINS", "${stats.p2Wins}", secondaryAccent)
            SuiteStatCell("MATCHES", "${stats.totalMatches}", Color.White)
            SuiteStatCell(
              "BEST",
              topEntry?.let { LeaderboardCatalog.formatScore(game, it.score).substringBefore(' ') } ?: "${stats.highScore}",
              Color(0xFFFACC15),
            )
          }
        }

        item {
          Text("SELECT MODE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
          Spacer(Modifier.height(8.dp))
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            modes.forEach { opt ->
              Column(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                      Brush.linearGradient(
                        listOf(bgBottom.copy(alpha = 0.88f), Color.Black.copy(alpha = 0.68f))
                      )
                    )
                    .border(1.6.dp, opt.accent.copy(alpha = 0.82f), RoundedCornerShape(18.dp))
                    .padding(16.dp),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier =
                      Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(opt.accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(opt.icon, contentDescription = null, tint = opt.accent)
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(opt.title, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(opt.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                  }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                  onClick = { onLaunch(opt.mode) },
                  modifier =
                    Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .testTag("${game.name.lowercase()}_mode_${opt.mode.name.lowercase()}"),
                  colors = ButtonDefaults.buttonColors(containerColor = opt.accent, contentColor = Color(0xFF070B14)),
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Icon(Icons.Filled.PlayArrow, contentDescription = null)
                  Spacer(Modifier.width(8.dp))
                  Text(opt.buttonLabel, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
    }

    if (showLeaderboard) {
      GameLeaderboardDialog(game = game, onDismiss = { showLeaderboard = false })
    }
    if (showRules) {
      Dialog(onDismissRequest = { showRules = false }) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(20.dp))
              .background(bgBottom)
              .border(2.dp, primaryAccent, RoundedCornerShape(20.dp))
              .padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text("HOW TO PLAY $title", style = MaterialTheme.typography.headlineMedium, color = primaryAccent)
          rules.forEachIndexed { idx, line ->
            Text("${idx + 1}. $line", style = MaterialTheme.typography.bodyMedium, color = Color.White)
          }
          Button(
            onClick = { showRules = false },
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
            colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = Color(0xFF070B14)),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text("GOT IT", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun SuiteStatCell(label: String, value: String, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = ScoreboardDisplayStyle.copy(fontSize = 19.sp), color = accent, maxLines = 1)
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFFBAC4D0), maxLines = 1)
  }
}

@Composable
fun SuiteArenaHudBar(
  leftLabel: String,
  leftValue: String,
  leftColor: Color,
  centerTop: String,
  centerBottom: String = "",
  rightLabel: String,
  rightValue: String,
  rightColor: Color,
  accentBorder: Color,
  onPauseClick: () -> Unit,
) {
  val sunny = SuiteParkPrefs.sunnyMode
  val soundOn = SuiteParkPrefs.soundEnabled
  val hudBg = if (sunny) Color(0xFF020617).copy(alpha = 0.94f) else Color.Black.copy(alpha = 0.62f)
  val borderCol = if (sunny) Color(0xFFFACC15) else accentBorder.copy(alpha = 0.45f)
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  val qc = SuiteParkPrefs.queueChallenge

  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    if (qc.active) {
      Row(
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .background(Color(0xFFFACC15))
          .padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          "QUEUE CHALLENGE · GAME ${qc.currentIndex + 1}/${qc.games.size}",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
          color = Color(0xFF0F172A),
        )
        Text(
          "TEAM ${qc.combinedTickets} TIX",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
          color = Color(0xFF7C2D12),
        )
      }
    }
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(hudBg)
          .border(if (sunny) 2.2.dp else 1.2.dp, borderCol, RoundedCornerShape(14.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.widthIn(min = 58.dp)) {
        Text(leftLabel, style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = leftColor)
        Text(leftValue, style = ScoreboardDisplayStyle.copy(fontSize = 19.sp), color = Color.White, maxLines = 1)
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
        Text(centerTop, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color(0xFFFACC15), maxLines = 1)
        if (centerBottom.isNotBlank()) {
          Text(centerBottom, style = MonoTabularStyle.copy(fontSize = 9.sp), color = if (sunny) Color.White else Color(0xFFCBD5E1), maxLines = 1)
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Column(horizontalAlignment = Alignment.End) {
          Text(rightLabel, style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = rightColor)
          Text(rightValue, style = ScoreboardDisplayStyle.copy(fontSize = 19.sp), color = Color.White, maxLines = 1)
        }
        IconButton(
          onClick = {
            haptic.parkTick()
            SuiteParkPrefs.toggleSound()
          },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = if (soundOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
            contentDescription = if (soundOn) "Mute sound effects" else "Enable sound effects",
            tint = if (soundOn) Color(0xFF4ADE80) else Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(
          onClick = {
            haptic.parkTick()
            SuiteParkPrefs.toggleSunnyMode()
          },
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Filled.WbSunny,
            contentDescription = "Toggle sunny high-contrast mode",
            tint = if (sunny) Color(0xFFFACC15) else Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp),
          )
        }
        Box(
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .size(38.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.12f))
              .border(1.4.dp, Color.White.copy(alpha = 0.65f), CircleShape)
              .clickable(onClick = { haptic.parkTick(); onPauseClick() }),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}

@Composable
fun SuiteResultOverlay(
  game: ArcadeGame,
  headline: String,
  summary: String,
  accent: Color,
  bgColor: Color,
  primaryStatLabel: String,
  primaryStatValue: String,
  onPlayAgain: () -> Unit,
  onLobby: () -> Unit,
) {
  var showLeaderboard by remember { mutableStateOf(false) }
  val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
  val qc = SuiteParkPrefs.queueChallenge
  val isQueueGame = qc.active && qc.currentGame == game
  val parsedScore = remember(primaryStatValue) { primaryStatValue.filter { it.isDigit() }.toIntOrNull() ?: 50 }

  androidx.compose.runtime.LaunchedEffect(game, headline, primaryStatValue) {
    SuiteJuiceAudio.playWin()
    haptic.parkImpact()
  }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.84f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    ConfettiBurstOverlay(triggerKey = "$game-$headline-$primaryStatValue", modifier = Modifier.fillMaxSize())
    Column(
      modifier =
        Modifier
          .widthIn(max = 440.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(if (SuiteParkPrefs.sunnyMode) Color(0xFF0F172A) else bgColor)
          .border(if (SuiteParkPrefs.sunnyMode) 3.dp else 2.dp, if (SuiteParkPrefs.sunnyMode) Color(0xFFFACC15) else accent, RoundedCornerShape(22.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(46.dp))
      Text(headline, style = MaterialTheme.typography.displayMedium, color = accent, textAlign = TextAlign.Center)
      Text(summary, style = MaterialTheme.typography.bodyMedium, color = if (SuiteParkPrefs.sunnyMode) Color.White else Color(0xFFCBD5E1), textAlign = TextAlign.Center)
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.44f))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(primaryStatLabel, style = MonoTabularStyle.copy(fontSize = 10.sp), color = accent)
        Text(primaryStatValue, style = ScoreboardDisplayStyle.copy(fontSize = 30.sp), color = Color.White)
      }
      if (isQueueGame) {
        Button(
          onClick = {
            haptic.parkImpact()
            val next = SuiteParkPrefs.advanceQueueAfterResult(game, parsedScore)
            if (next != null) {
              SuiteParkPrefs.onLaunchQueueGame?.invoke(next)
            } else {
              onLobby()
            }
          },
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFACC15), contentColor = Color(0xFF0F172A)),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text(
            if (qc.hasNextGame) "NEXT QUEUE GAME (${qc.currentIndex + 2}/${qc.games.size}) ▶" else "CLAIM QUEUE TROPHY! 🏆",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
          )
        }
      }
      Button(
        onClick = { haptic.parkTick(); onPlayAgain() },
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF070B14)),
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
          Icon(Icons.Filled.Leaderboard, contentDescription = null, tint = Color(0xFFFACC15))
          Spacer(Modifier.width(6.dp))
          Text("SCORES", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFACC15))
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
    GameLeaderboardDialog(game = game, onDismiss = { showLeaderboard = false })
  }
}

@Composable
fun SuitePauseOverlay(
  title: String,
  accent: Color,
  bgColor: Color,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onLobby: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.78f))
        .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 420.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(bgColor)
          .border(2.dp, accent, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text("$title PAUSED", style = MaterialTheme.typography.headlineLarge, color = accent)
      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF070B14)),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME", style = MaterialTheme.typography.labelLarge)
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(
          onClick = onRestart,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(6.dp))
          Text("RESTART", color = Color.White)
        }
        OutlinedButton(
          onClick = onLobby,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize(),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(6.dp))
          Text("LOBBY", color = Color.White)
        }
      }
    }
  }
}

@Composable
fun SuiteFrameLoop(running: Boolean, onTick: (Float) -> Unit) {
  androidx.compose.runtime.LaunchedEffect(running) {
    if (running) {
      var last = androidx.compose.runtime.withFrameNanos { it }
      while (true) {
        val now = androidx.compose.runtime.withFrameNanos { it }
        val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.045f)
        last = now
        onTick(dt)
      }
    }
  }
}
