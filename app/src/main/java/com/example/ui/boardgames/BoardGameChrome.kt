package com.example.ui.boardgames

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
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.BoardPaletteId
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun BoardGameLobbyChrome(
  title: String,
  subtitle: String,
  tagPrefix: String,
  settings: BoardGameSettings,
  stats: BoardGameStats,
  onUpdateSettings: (BoardGameSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
  extraOptionsContent: (@Composable () -> Unit)? = null,
) {
  val palette = settings.paletteId
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(palette.bgColor, palette.boardColor.copy(alpha = 0.72f), palette.bgColor)
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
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
              modifier = Modifier.minimumInteractiveComponentSize().testTag("${tagPrefix}_back_btn"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to Arcade Hub",
                tint = Color.White,
              )
            }
            Column {
              Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.lineColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("${tagPrefix}_help_btn"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "How to Play",
              tint = Color.White,
            )
          }
        }
      }

      // Stats Strip
      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .border(1.dp, palette.lineColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          StatBlock("MATCHES", "${stats.totalMatches}", Color.White)
          StatBlock("P1 WINS", "${stats.p1Wins}", palette.p1Color)
          StatBlock("P2 WINS", "${stats.p2Wins}", palette.p2Color)
          StatBlock("CPU WINS", "${stats.cpuWins}", Color(0xFFFBBF24))
        }
      }

      // Mode Launch Buttons
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            modifier =
              Modifier
                .weight(1f)
                .height(56.dp)
                .minimumInteractiveComponentSize()
                .testTag("${tagPrefix}_play_1p"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = palette.p1Color,
                contentColor = palette.bgColor,
              ),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU", style = MaterialTheme.typography.labelLarge)
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            modifier =
              Modifier
                .weight(1f)
                .height(56.dp)
                .minimumInteractiveComponentSize()
                .testTag("${tagPrefix}_play_2p"),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = palette.p2Color,
                contentColor = palette.bgColor,
              ),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.Groups, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P LOCAL", style = MaterialTheme.typography.labelLarge)
          }
        }
      }

      if (extraOptionsContent != null) {
        item { extraOptionsContent() }
      }

      // Best of Rounds
      item {
        OptionSectionCard(title = "MATCH LENGTH", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(1, 3, 5).forEach { rounds ->
              val selected = settings.targetRounds == rounds
              val label = if (rounds == 1) "SINGLE" else "BEST OF $rounds"
              SelectablePill(
                label = label,
                selected = selected,
                accent = palette.lineColor,
                onClick = { onUpdateSettings(settings.copy(targetRounds = rounds)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // CPU Difficulty
      item {
        OptionSectionCard(title = "CPU DIFFICULTY", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            CpuDifficulty.entries.forEach { diff ->
              SelectablePill(
                label = diff.displayName.uppercase(),
                selected = settings.cpuDifficulty == diff,
                accent = palette.p2Color,
                onClick = { onUpdateSettings(settings.copy(cpuDifficulty = diff)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Board Theme Palette
      item {
        OptionSectionCard(title = "BOARD THEME", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            BoardPaletteId.entries.forEach { pal ->
              val selected = settings.paletteId == pal
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(pal.boardColor)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) pal.lineColor else Color.White.copy(alpha = 0.25f),
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(pal.p1Color))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(pal.p2Color))
                  }
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = pal.displayName,
                    style = MonoTabularStyle.copy(fontSize = 10.sp),
                    color = Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }

      // Sound & Haptics
      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = palette.lineColor.copy(alpha = 0.35f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = palette.lineColor,
              )
              Spacer(Modifier.width(8.dp))
              Text("Arcade Sound FX", color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.lineColor),
            )
          }
          Spacer(Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = palette.lineColor)
              Spacer(Modifier.width(8.dp))
              Text("Tactile Haptics", color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.lineColor),
            )
          }
        }
      }
    }
  }
}

@Composable
fun BoardGameTopBar(
  title: String,
  p1Label: String,
  p2Label: String,
  p1Score: Int,
  p2Score: Int,
  turnText: String,
  turnColor: Color,
  roundText: String,
  palette: BoardPaletteId,
  onPauseClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = 0.52f))
        .border(1.5.dp, palette.lineColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = palette.lineColor,
        )
        Text(
          text = roundText,
          style = MonoTabularStyle.copy(fontSize = 11.sp),
          color = Color(0xFF94A3B8),
        )
      }
      Box(
        modifier =
          Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(turnColor.copy(alpha = 0.18f))
            .border(1.dp, turnColor.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        Text(
          text = turnText,
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = turnColor,
        )
      }
      IconButton(
        onClick = onPauseClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("board_pause_btn"),
      ) {
        Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(palette.p1Color))
        Text(p1Label, style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
        Text(
          text = "$p1Score",
          style = ScoreboardDisplayStyle.copy(fontSize = 22.sp),
          color = palette.p1Color,
        )
      }
      Text("VS", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF64748B))
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "$p2Score",
          style = ScoreboardDisplayStyle.copy(fontSize = 22.sp),
          color = palette.p2Color,
        )
        Text(p2Label, style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White)
        Box(Modifier.size(12.dp).clip(CircleShape).background(palette.p2Color))
      }
    }
  }
}

@Composable
fun BoardGamePauseModal(
  title: String,
  settings: BoardGameSettings,
  onSelectPalette: (BoardPaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  val palette = settings.paletteId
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
          .background(palette.bgColor)
          .border(2.dp, palette.lineColor, RoundedCornerShape(22.dp))
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text("$title PAUSED", style = MaterialTheme.typography.headlineSmall, color = palette.lineColor)

      Text("BOARD THEME", style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BoardPaletteId.entries.forEach { pal ->
          SelectablePill(
            label = pal.displayName,
            selected = settings.paletteId == pal,
            accent = pal.lineColor,
            onClick = { onSelectPalette(pal) },
            modifier = Modifier.weight(1f),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Sound Effects", color = Color.White, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
      }

      Button(
        onClick = onResume,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("board_resume_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = palette.p1Color, contentColor = palette.bgColor),
      ) {
        Icon(Icons.Filled.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("RESUME MATCH")
      }
      OutlinedButton(
        onClick = onRestart,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
        Spacer(Modifier.width(8.dp))
        Text("RESTART MATCH", color = Color.White)
      }
      TextButton(
        onClick = onSetupHub,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("GAME LOBBY", color = palette.lineColor)
      }
    }
  }
}

@Composable
fun BoardGameVictoryModal(
  gameTitle: String,
  gameMode: GameMode,
  palette: BoardPaletteId,
  winnerIsP1: Boolean,
  scoreSummary: String,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerName =
    when {
      winnerIsP1 -> "PLAYER 1 WINS!"
      gameMode == GameMode.ONE_PLAYER_CPU -> "CPU WINS!"
      else -> "PLAYER 2 WINS!"
    }
  val winColor = if (winnerIsP1) palette.p1Color else palette.p2Color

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
          .background(palette.bgColor)
          .border(2.5.dp, winColor, RoundedCornerShape(24.dp))
          .padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.EmojiEvents,
        contentDescription = null,
        tint = winColor,
        modifier = Modifier.size(48.dp),
      )
      Text(gameTitle, style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color(0xFF94A3B8))
      Text(winnerName, style = MaterialTheme.typography.headlineMedium, color = winColor)
      Text(scoreSummary, style = MonoTabularStyle.copy(fontSize = 14.sp), color = Color.White)
      Spacer(Modifier.height(4.dp))
      Button(
        onClick = onPlayAgain,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("board_play_again_btn"),
        colors = ButtonDefaults.buttonColors(containerColor = winColor, contentColor = palette.bgColor),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("PLAY AGAIN")
      }
      OutlinedButton(
        onClick = onChangeMode,
        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
      ) {
        Text("BACK TO LOBBY", color = Color.White)
      }
    }
  }
}

@Composable
fun BoardGameHowToPlayDialog(
  title: String,
  bullets: List<String>,
  palette: BoardPaletteId,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = palette.bgColor,
    title = { Text("How to Play $title", color = palette.lineColor) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        bullets.forEach { b ->
          Text("• $b", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE2E8F0))
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("GOT IT", color = palette.p1Color)
      }
    },
  )
}

@Composable
fun OptionSectionCard(
  title: String,
  borderColor: Color,
  content: @Composable () -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = 0.35f))
        .border(1.dp, borderColor, RoundedCornerShape(16.dp))
        .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(title, style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color(0xFF94A3B8))
    content()
  }
}

@Composable
fun SelectablePill(
  label: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .background(if (selected) accent.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.35f))
        .border(
          width = if (selected) 2.dp else 1.dp,
          color = if (selected) accent else Color.White.copy(alpha = 0.18f),
          shape = RoundedCornerShape(10.dp),
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
      color = if (selected) accent else Color(0xFFCBD5E1),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun StatBlock(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
    Text(value, style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = color)
  }
}
