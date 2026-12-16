package com.example.ui.hangman

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HangmanCategory
import com.example.model.HangmanPaletteId
import com.example.model.HangmanPlayStyle
import com.example.model.HangmanSettings
import com.example.model.HangmanStats
import com.example.model.HangmanWordSource
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreHeroCard
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun HangmanLobbyScreen(
  settings: HangmanSettings,
  stats: HangmanStats,
  onUpdateSettings: (HangmanSettings) -> Unit,
  onStartMatch: () -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val p = settings.paletteId

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_wheel_studio_backdrop_1797384674721,
      topTint = p.bgTop,
      bottomTint = p.bgBottom,
      accentGlow = p.accentGold,
      secondaryGlow = p.p1Color,
      imageAlpha = 0.56f,
    )

    Column(
      modifier =
        Modifier
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .widthIn(max = 620.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top navigation row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        AppStoreGlassIconButton(
          onClick = onBackToPicker,
          surfaceColor = p.boardSurface,
          borderColor = p.accentGold,
          modifier = Modifier.testTag("hangman_back_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = p.inkPrimary)
        }
        Text(
          "WORD SHOWDOWN",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.6.sp),
          color = p.accentGold,
        )
        AppStoreGlassIconButton(
          onClick = onOpenHowToPlay,
          surfaceColor = p.boardSurface,
          borderColor = p.accentGold,
          modifier = Modifier.testTag("hangman_help_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = p.accentGold)
        }
      }

      AppStoreHeroCard(
        backdropRes = R.drawable.img_wheel_studio_backdrop_1797384674721,
        editionLabel = "GAME SHOW STUDIO",
        title = "HANGMAN DUEL",
        subtitle = "CUSTOM HOST WORDS · 300-WORD CPU BANK",
        accentColor = p.accentGold,
        bottomScrimColor = p.bgBottom,
        height = 152.dp,
      )

      // Word Source Selector (Host Custom vs CPU 50-Word Bank)
      LobbySectionCard(title = "WORD SOURCE", palette = p) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          HangmanWordSource.entries.forEach { source ->
            val selected = settings.wordSource == source
            val icon = if (source == HangmanWordSource.HOST_CUSTOM) Icons.Default.Edit else Icons.Default.Psychology
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (selected) p.accentGold.copy(alpha = 0.20f) else p.bgBottom.copy(alpha = 0.55f),
              border = BorderStroke(1.5.dp, if (selected) p.accentGold else p.boardBorder.copy(alpha = 0.3f)),
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onUpdateSettings(settings.copy(wordSource = source)) }
                  .testTag("hangman_source_${source.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(if (selected) p.accentGold else p.boardSurface),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(icon, contentDescription = null, tint = if (selected) Color.Black else p.inkPrimary, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    source.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) p.accentGold else p.inkPrimary,
                  )
                  Text(
                    source.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.inkMuted,
                  )
                }
              }
            }
          }
        }
      }

      // CPU Category Picker (6 Categories × 50 Words Each)
      if (settings.wordSource == HangmanWordSource.CPU_CATEGORY) {
        LobbySectionCard(title = "CPU CATEGORY (50 WORDS EACH)", palette = p) {
          val categories = HangmanCategory.entries
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.chunked(2).forEach { pair ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                pair.forEach { cat ->
                  val selected = settings.category == cat
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) p.hitGreen.copy(alpha = 0.22f) else p.bgBottom.copy(alpha = 0.5f),
                    border = BorderStroke(1.5.dp, if (selected) p.hitGreen else p.boardBorder.copy(alpha = 0.28f)),
                    modifier =
                      Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onUpdateSettings(settings.copy(category = cat)) }
                        .testTag("hangman_cat_${cat.name.lowercase()}"),
                  ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                      Text(
                        cat.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) p.hitGreen else p.inkPrimary,
                        maxLines = 1,
                      )
                      Text(
                        cat.badge,
                        style = MonoTabularStyle.copy(fontSize = 10.sp),
                        color = p.inkMuted,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // Play Style (1P Solo / 2P Versus / 2P Co-Op)
      LobbySectionCard(title = "PLAY STYLE", palette = p) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HangmanPlayStyle.entries.forEach { style ->
            val selected = settings.playStyle == style
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) p.p1Color.copy(alpha = 0.24f) else p.bgBottom.copy(alpha = 0.5f),
              border = BorderStroke(1.5.dp, if (selected) p.p1Color else p.boardBorder.copy(alpha = 0.28f)),
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { onUpdateSettings(settings.copy(playStyle = style)) }
                  .testTag("hangman_style_${style.name.lowercase()}"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Text(
                  style.displayName,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = if (selected) p.p1Color else p.inkPrimary,
                )
              }
            }
          }
        }
        Spacer(Modifier.height(6.dp))
        Text(settings.playStyle.subtitle, style = MaterialTheme.typography.bodySmall, color = p.inkMuted)
      }

      // Rounds & Hints
      LobbySectionCard(title = "MATCH OPTIONS", palette = p) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("Words per Match", style = MaterialTheme.typography.labelLarge, color = p.inkPrimary)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { rounds ->
              val selected = settings.targetRounds == rounds
              Box(
                modifier =
                  Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selected) p.accentGold else p.bgBottom.copy(alpha = 0.6f))
                    .border(1.dp, if (selected) p.accentGold else p.boardBorder.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .clickable { onUpdateSettings(settings.copy(targetRounds = rounds)) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("hangman_rounds_$rounds"),
              ) {
                Text(
                  "$rounds",
                  style = MonoTabularStyle.copy(fontWeight = FontWeight.Bold),
                  color = if (selected) Color.Black else p.inkPrimary,
                )
              }
            }
          }
        }
        Spacer(Modifier.height(8.dp))
        LobbyToggleRow(
          label = "Letter Hints (2 per word)",
          checked = settings.hintsEnabled,
          accent = p.accentGold,
          textColor = p.inkPrimary,
          onCheckedChange = { onUpdateSettings(settings.copy(hintsEnabled = it)) },
        )
        LobbyToggleRow(
          label = "Sound Effects",
          checked = settings.soundEnabled,
          accent = p.hitGreen,
          textColor = p.inkPrimary,
          onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
        )
        LobbyToggleRow(
          label = "Haptic Feedback",
          checked = settings.hapticsEnabled,
          accent = p.p1Color,
          textColor = p.inkPrimary,
          onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
        )
      }

      // Palette Picker
      LobbySectionCard(title = "STUDIO THEME", palette = p) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HangmanPaletteId.entries.forEach { pal ->
            val selected = settings.paletteId == pal
            Column(
              modifier =
                Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .background(pal.boardSurface)
                  .border(if (selected) 2.dp else 1.dp, if (selected) pal.accentGold else pal.boardBorder.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                  .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                  .padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(pal.accentGold))
                Box(Modifier.size(12.dp).clip(CircleShape).background(pal.p1Color))
                Box(Modifier.size(12.dp).clip(CircleShape).background(pal.missRed))
              }
              Spacer(Modifier.height(4.dp))
              Text(
                pal.displayName.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = pal.inkPrimary,
                maxLines = 1,
              )
            }
          }
        }
      }

      // Lifetime Stats Strip
      AppStoreGlassCard(
        surfaceTop = p.boardSurface,
        surfaceBottom = p.bgBottom,
        accentBorder = p.accentGold,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          StatPill("SOLVED", "${stats.wordsSolved}", p.hitGreen, p.inkMuted)
          StatPill("BEST STREAK", "${stats.bestStreak}", p.accentGold, p.inkMuted)
          StatPill("HOST GAMES", "${stats.hostGamesPlayed}", p.p1Color, p.inkMuted)
          StatPill("P1 / P2", "${stats.p1Wins}/${stats.p2Wins}", p.p2Color, p.inkMuted)
        }
      }

      // Start Match CTA
      AppStoreGlossyButton(
        onClick = onStartMatch,
        accentColor = p.accentGold,
        height = 58.dp,
        modifier = Modifier.fillMaxWidth().testTag("hangman_start_button"),
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
        Spacer(Modifier.width(8.dp))
        Text(
          if (settings.wordSource == HangmanWordSource.HOST_CUSTOM) "HOST: ENTER SECRET WORD" else "START HANGMAN",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
          color = Color.Black,
        )
      }
      Spacer(Modifier.height(8.dp))
    }
  }
}

@Composable
private fun LobbySectionCard(
  title: String,
  palette: HangmanPaletteId,
  content: @Composable () -> Unit,
) {
  AppStoreGlassCard(
    surfaceTop = palette.boardSurface,
    surfaceBottom = palette.bgBottom,
    accentBorder = palette.boardBorder,
    cornerRadius = 20.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        title,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
        color = palette.accentGold,
      )
      content()
    }
  }
}

@Composable
private fun LobbyToggleRow(
  label: String,
  checked: Boolean,
  accent: Color,
  textColor: Color,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = textColor)
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = accent),
    )
  }
}

@Composable
private fun StatPill(label: String, value: String, valueColor: Color, labelColor: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MonoTabularStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Black), color = valueColor)
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp), color = labelColor)
  }
}
