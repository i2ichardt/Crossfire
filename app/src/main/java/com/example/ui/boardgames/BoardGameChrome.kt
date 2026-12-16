package com.example.ui.boardgames

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.BoardPaletteId
import com.example.model.GameMode
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreHeroCard
import com.example.ui.theme.AppStoreStudioBackdrop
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
  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_lounge_velvet_1797419595742,
      topTint = palette.bgColor,
      bottomTint = lerp(palette.bgColor, Color.Black, 0.45f),
      accentGlow = palette.lineColor,
      secondaryGlow = palette.p1Color,
      imageAlpha = 0.62f,
    )
    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            AppStoreGlassIconButton(
              onClick = onBackToPicker,
              surfaceColor = palette.bgColor,
              borderColor = palette.lineColor,
              modifier = Modifier.testTag("${tagPrefix}_back_btn"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to Arcade Hub",
                tint = Color.White,
              )
            }
            AppStoreGlassIconButton(
              onClick = onOpenHowToPlay,
              surfaceColor = palette.bgColor,
              borderColor = palette.lineColor,
              modifier = Modifier.testTag("${tagPrefix}_help_btn"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                contentDescription = "How to Play",
                tint = palette.lineColor,
              )
            }
          }
        }

        // Featured App Store Hero Card
        item {
          AppStoreHeroCard(
            backdropRes = R.drawable.img_studio_lounge_velvet_1797419595742,
            editionLabel = "TABLETOP CLUB EDITION",
            title = title,
            subtitle = subtitle.uppercase(),
            accentColor = palette.lineColor,
            bottomScrimColor = palette.bgColor,
            height = 158.dp,
          )
        }

        // Mode Launch Buttons
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AppStoreGlossyButton(
              onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
              accentColor = palette.p1Color,
              height = 56.dp,
              cornerRadius = 16.dp,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("${tagPrefix}_play_1p"),
            ) {
              Icon(Icons.Filled.SmartToy, contentDescription = null, tint = palette.bgColor)
              Spacer(Modifier.width(8.dp))
              Text("1P VS CPU", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), color = palette.bgColor)
            }
            AppStoreGlossyButton(
              onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
              accentColor = palette.p2Color,
              height = 56.dp,
              cornerRadius = 16.dp,
              modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("${tagPrefix}_play_2p"),
            ) {
              Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.bgColor)
              Spacer(Modifier.width(8.dp))
              Text("2P LOCAL", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), color = palette.bgColor)
            }
          }
        }

        // Stats Strip
        item {
          AppStoreGlassCard(
            surfaceTop = palette.boardColor,
            surfaceBottom = palette.bgColor,
            accentBorder = palette.lineColor,
            cornerRadius = 18.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              StatBlock("MATCHES", "${stats.totalMatches}", Color.White)
              StatBlock("P1 WINS", "${stats.p1Wins}", palette.p1Color)
              StatBlock("P2 WINS", "${stats.p2Wins}", palette.p2Color)
              StatBlock("CPU WINS", "${stats.cpuWins}", Color(0xFFFBBF24))
            }
          }
        }

        if (extraOptionsContent != null) {
          item { extraOptionsContent() }
        }

        // Best of Rounds
        item {
          OptionSectionCard(title = "MATCH LENGTH", borderColor = palette.lineColor.copy(alpha = 0.55f)) {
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
          OptionSectionCard(title = "CPU DIFFICULTY", borderColor = palette.lineColor.copy(alpha = 0.55f)) {
            CpuDifficultySlider(
              difficulty = settings.cpuDifficulty,
              onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
              accentColor = palette.p2Color,
              title = "SKILL LEVEL",
              testTagPrefix = "board",
            )
          }
        }

        // Board Theme Palette
        item {
          OptionSectionCard(title = "BOARD THEME", borderColor = palette.lineColor.copy(alpha = 0.55f)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              BoardPaletteId.entries.forEach { pal ->
                val selected = settings.paletteId == pal
                val tileShape = RoundedCornerShape(12.dp)
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .shadow(if (selected) 8.dp else 2.dp, tileShape, spotColor = pal.lineColor)
                      .clip(tileShape)
                      .background(Brush.verticalGradient(listOf(pal.boardColor, pal.bgColor)))
                      .border(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) pal.lineColor else Color.White.copy(alpha = 0.25f),
                        shape = tileShape,
                      )
                      .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                      .padding(vertical = 10.dp, horizontal = 4.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Box(Modifier.size(11.dp).clip(CircleShape).background(pal.p1Color).border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape))
                      Box(Modifier.size(11.dp).clip(CircleShape).background(pal.p2Color).border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                      text = pal.displayName,
                      style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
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
          OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = palette.lineColor.copy(alpha = 0.55f)) {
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
  AppStoreGlassCard(
    surfaceTop = palette.boardColor,
    surfaceBottom = palette.bgColor,
    accentBorder = palette.lineColor,
    cornerRadius = 18.dp,
    elevation = 8.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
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
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = lerp(palette.lineColor, Color.White, 0.3f),
          )
          Text(
            text = roundText,
            style = MonoTabularStyle.copy(fontSize = 11.sp),
            color = Color(0xFFCBD5E1),
          )
        }
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(50))
              .background(turnColor.copy(alpha = 0.22f))
              .border(1.2.dp, turnColor.copy(alpha = 0.85f), RoundedCornerShape(50))
              .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Text(
            text = turnText,
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
            color = lerp(turnColor, Color.White, 0.35f),
          )
        }
        AppStoreGlassIconButton(
          onClick = onPauseClick,
          surfaceColor = palette.bgColor,
          borderColor = palette.lineColor,
          modifier = Modifier.testTag("board_pause_btn"),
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
          Box(Modifier.size(12.dp).clip(CircleShape).background(palette.p1Color).border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape))
          Text(p1Label, style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = Color.White)
          Text(
            text = "$p1Score",
            style = ScoreboardDisplayStyle.copy(fontSize = 22.sp),
            color = palette.p1Color,
          )
        }
        Text("VS", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = Color(0xFF94A3B8))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "$p2Score",
            style = ScoreboardDisplayStyle.copy(fontSize = 22.sp),
            color = palette.p2Color,
          )
          Text(p2Label, style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = Color.White)
          Box(Modifier.size(12.dp).clip(CircleShape).background(palette.p2Color).border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape))
        }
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
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    AppStoreGlassCard(
      surfaceTop = palette.boardColor,
      surfaceBottom = palette.bgColor,
      accentBorder = palette.lineColor,
      cornerRadius = 26.dp,
      borderWidth = 1.6.dp,
      elevation = 16.dp,
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          "$title PAUSED",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
          color = lerp(palette.lineColor, Color.White, 0.35f),
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )

        Text("BOARD THEME", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp), color = Color(0xFFCBD5E1))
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
          Text("Sound Effects", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
          Switch(checked = settings.soundEnabled, onCheckedChange = onToggleSound)
        }

        AppStoreGlossyButton(
          onClick = onResume,
          accentColor = palette.p1Color,
          height = 50.dp,
          cornerRadius = 14.dp,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("board_resume_btn"),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = palette.bgColor)
          Spacer(Modifier.width(8.dp))
          Text("RESUME MATCH", fontWeight = FontWeight.Black, color = palette.bgColor)
        }
        OutlinedButton(
          onClick = onRestart,
          border = BorderStroke(1.2.dp, palette.lineColor.copy(alpha = 0.7f)),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(8.dp))
          Text("RESTART MATCH", color = Color.White, fontWeight = FontWeight.Bold)
        }
        TextButton(
          onClick = onSetupHub,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Text("GAME LOBBY", color = palette.lineColor, fontWeight = FontWeight.Bold)
        }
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
  val winLight = lerp(winColor, Color.White, 0.42f)

  Box(
    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.80f)).padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    AppStoreGlassCard(
      surfaceTop = palette.boardColor,
      surfaceBottom = palette.bgColor,
      accentBorder = winColor,
      cornerRadius = 26.dp,
      borderWidth = 1.8.dp,
      elevation = 18.dp,
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(64.dp)
              .shadow(12.dp, CircleShape, spotColor = winColor)
              .clip(CircleShape)
              .background(Brush.verticalGradient(listOf(winLight, winColor, lerp(winColor, Color.Black, 0.35f))))
              .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = null,
            tint = palette.bgColor,
            modifier = Modifier.size(34.dp),
          )
        }
        Text(gameTitle, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp), color = Color(0xFFCBD5E1))
        Text(winnerName, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black), color = winLight, textAlign = TextAlign.Center)
        Text(scoreSummary, style = MonoTabularStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        AppStoreGlossyButton(
          onClick = onPlayAgain,
          accentColor = winColor,
          height = 52.dp,
          cornerRadius = 15.dp,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("board_play_again_btn"),
        ) {
          Icon(Icons.Filled.Refresh, contentDescription = null, tint = palette.bgColor)
          Spacer(Modifier.width(8.dp))
          Text("PLAY AGAIN", fontWeight = FontWeight.Black, color = palette.bgColor)
        }
        OutlinedButton(
          onClick = onChangeMode,
          border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.35f)),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
        ) {
          Text("BACK TO LOBBY", color = Color.White, fontWeight = FontWeight.Bold)
        }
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
    shape = RoundedCornerShape(24.dp),
    title = { Text("How to Play $title", color = lerp(palette.lineColor, Color.White, 0.3f), fontWeight = FontWeight.Black) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        bullets.forEach { b ->
          Text("• $b", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE2E8F0))
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("GOT IT", color = palette.p1Color, fontWeight = FontWeight.Black)
      }
    },
  )
}

/**
 * Shared modern App Store frosted-glass section panel used across 40+ game lobbies!
 */
@Composable
fun OptionSectionCard(
  title: String,
  borderColor: Color,
  content: @Composable () -> Unit,
) {
  val shape = RoundedCornerShape(20.dp)
  val hiBorder = lerp(borderColor, Color.White, 0.40f)
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .shadow(8.dp, shape, ambientColor = Color.Black.copy(alpha = 0.5f), spotColor = borderColor.copy(alpha = 0.35f))
        .clip(shape)
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFF152036).copy(alpha = 0.82f),
              Color(0xFF0A101E).copy(alpha = 0.88f),
            ),
          ),
        )
        .border(
          width = 1.2.dp,
          brush = Brush.verticalGradient(listOf(hiBorder.copy(alpha = 0.72f), borderColor.copy(alpha = 0.24f))),
          shape = shape,
        ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        title,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp),
        color = hiBorder,
      )
      content()
    }
  }
}

/**
 * Shared tactile modern App Store pill control used across 40+ game lobbies & pause modals!
 */
@Composable
fun SelectablePill(
  label: String,
  selected: Boolean,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(12.dp)
  val hi = lerp(accent, Color.White, 0.38f)
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .shadow(if (selected) 6.dp else 0.dp, shape, spotColor = accent.copy(alpha = 0.55f))
        .clip(shape)
        .background(
          if (selected) Brush.verticalGradient(listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.16f)))
          else Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.38f))),
        )
        .border(
          width = if (selected) 1.6.dp else 1.dp,
          color = if (selected) hi else Color.White.copy(alpha = 0.20f),
          shape = shape,
        )
        .clickable(onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
      color = if (selected) hi else Color(0xFFE2E8F0),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun StatBlock(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold), color = Color(0xFFCBD5E1))
    Text(value, style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = color)
  }
}
