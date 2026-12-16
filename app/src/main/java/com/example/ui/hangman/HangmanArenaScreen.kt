package com.example.ui.hangman

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.hangman.HangmanPhase
import com.example.hangman.HangmanSnapshot
import com.example.model.HangmanPaletteId
import com.example.model.HangmanPlayStyle
import com.example.model.HangmanSettings
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle

@Composable
fun HangmanArenaScreen(
  settings: HangmanSettings,
  snapshot: HangmanSnapshot,
  hostError: String?,
  onSubmitHostWord: (String, String) -> Unit,
  onClearHostError: () -> Unit,
  onBeginFromHandoff: () -> Unit,
  onGuessLetter: (Char) -> Unit,
  onAttemptSolve: (String) -> Unit,
  onUseHint: () -> Unit,
  onAdvanceNextRound: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val p = settings.paletteId

  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_wheel_studio_backdrop_1797384674721,
      topTint = p.bgTop,
      bottomTint = p.bgBottom,
      accentGlow = p.accentGold,
      secondaryGlow = p.p1Color,
      imageAlpha = 0.45f,
    )

    Box(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
    when (snapshot.phase) {
      HangmanPhase.HOST_ENTRY -> {
        HostSecretEntryScreen(
          palette = p,
          roundNumber = snapshot.currentRound,
          totalRounds = snapshot.targetRounds,
          hostError = hostError,
          onSubmit = onSubmitHostWord,
          onClearError = onClearHostError,
          onPauseClick = onPauseClick,
        )
      }
      HangmanPhase.PASS_TO_PLAYERS -> {
        HostHandoffShieldScreen(
          palette = p,
          snapshot = snapshot,
          onReveal = onBeginFromHandoff,
          onPauseClick = onPauseClick,
        )
      }
      else -> {
        HangmanGameplayBoard(
          palette = p,
          snapshot = snapshot,
          onGuessLetter = onGuessLetter,
          onAttemptSolve = onAttemptSolve,
          onUseHint = onUseHint,
          onAdvanceNextRound = onAdvanceNextRound,
          onPauseClick = onPauseClick,
        )
      }
    }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HostSecretEntryScreen(
  palette: HangmanPaletteId,
  roundNumber: Int,
  totalRounds: Int,
  hostError: String?,
  onSubmit: (String, String) -> Unit,
  onClearError: () -> Unit,
  onPauseClick: () -> Unit,
) {
  var categoryInput by rememberSaveable(roundNumber) { mutableStateOf("") }
  var wordInput by rememberSaveable(roundNumber) { mutableStateOf("") }
  var showWord by rememberSaveable(roundNumber) { mutableStateOf(false) }

  val quickCategories = listOf("Movies", "Animals", "Food", "Inside Joke", "Music", "Places", "Celebrities", "Sports")

  Column(
    modifier =
      Modifier
        .widthIn(max = 560.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(18.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.accentGold.copy(alpha = 0.2f),
        border = BorderStroke(1.dp, palette.accentGold),
      ) {
        Text(
          "ROUND $roundNumber / $totalRounds · HOST SETUP",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = palette.accentGold,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }
      AppStoreGlassIconButton(
        onClick = onPauseClick,
        surfaceColor = palette.boardSurface,
        borderColor = palette.accentGold,
        modifier = Modifier.testTag("hangman_host_pause_button"),
      ) {
        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = palette.inkPrimary)
      }
    }

    AppStoreGlassCard(
      surfaceTop = lerp(palette.boardSurface, Color.White, 0.08f),
      surfaceBottom = lerp(palette.boardSurface, Color.Black, 0.24f),
      accentBorder = palette.accentGold,
      cornerRadius = 22.dp,
      borderWidth = 1.5.dp,
      elevation = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(palette.accentGold),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black)
          }
          Column {
            Text(
              "HOST EYES ONLY!",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
              color = palette.accentGold,
            )
            Text(
              "Type any category and secret word or short phrase while players look away.",
              style = MaterialTheme.typography.bodySmall,
              color = palette.inkMuted,
            )
          }
        }

        // Quick-pick category chips
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          quickCategories.forEach { preset ->
            val selected = categoryInput.equals(preset, ignoreCase = true)
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = if (selected) palette.p1Color.copy(alpha = 0.28f) else palette.bgBottom.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, if (selected) palette.p1Color else palette.boardBorder.copy(alpha = 0.35f)),
              modifier =
                Modifier
                  .clip(RoundedCornerShape(20.dp))
                  .clickable {
                    categoryInput = preset
                    onClearError()
                  },
            ) {
              Text(
                preset,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) palette.p1Color else palette.inkPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }

        OutlinedTextField(
          value = categoryInput,
          onValueChange = {
            categoryInput = it.take(28)
            onClearError()
          },
          label = { Text("Category (shown to players)") },
          placeholder = { Text("e.g., 90s Movies, Family Pets...") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = palette.accentGold,
              unfocusedBorderColor = palette.boardBorder.copy(alpha = 0.5f),
              focusedTextColor = palette.inkPrimary,
              unfocusedTextColor = palette.inkPrimary,
              focusedLabelColor = palette.accentGold,
              unfocusedLabelColor = palette.inkMuted,
            ),
          modifier = Modifier.fillMaxWidth().testTag("hangman_host_category_input"),
        )

        OutlinedTextField(
          value = wordInput,
          onValueChange = {
            wordInput = it.take(26)
            onClearError()
          },
          label = { Text("Secret Word or Phrase (A–Z)") },
          placeholder = { Text("Type secret word...") },
          singleLine = true,
          visualTransformation = if (showWord) VisualTransformation.None else PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
          trailingIcon = {
            IconButton(onClick = { showWord = !showWord }) {
              Icon(
                if (showWord) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = if (showWord) "Hide secret word" else "Show secret word",
                tint = palette.inkMuted,
              )
            }
          },
          colors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = palette.accentGold,
              unfocusedBorderColor = palette.boardBorder.copy(alpha = 0.5f),
              focusedTextColor = palette.inkPrimary,
              unfocusedTextColor = palette.inkPrimary,
              focusedLabelColor = palette.accentGold,
              unfocusedLabelColor = palette.inkMuted,
            ),
          modifier = Modifier.fillMaxWidth().testTag("hangman_host_word_input"),
        )

        val letterCount = wordInput.count { it.isLetter() }
        Text(
          "Letters detected: $letterCount / 26 · Spaces & hyphens allowed",
          style = MonoTabularStyle.copy(fontSize = 11.sp),
          color = palette.inkMuted,
        )

        if (hostError != null) {
          Text(
            hostError,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = palette.missRed,
          )
        }

        AppStoreGlossyButton(
          onClick = { onSubmit(categoryInput, wordInput) },
          accentColor = palette.accentGold,
          height = 54.dp,
          modifier = Modifier.fillMaxWidth().testTag("hangman_host_lock_button"),
        ) {
          Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Black)
          Spacer(Modifier.width(8.dp))
          Text("LOCK SECRET WORD", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = Color.Black)
        }
      }
    }
  }
}

@Composable
private fun HostHandoffShieldScreen(
  palette: HangmanPaletteId,
  snapshot: HangmanSnapshot,
  onReveal: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val letterCount = snapshot.secretWord.count { it.isLetter() }
  Column(
    modifier = Modifier.widthIn(max = 520.dp).fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    AppStoreGlassCard(
      surfaceTop = lerp(palette.boardSurface, Color.White, 0.10f),
      surfaceBottom = lerp(palette.boardSurface, Color.Black, 0.28f),
      accentBorder = palette.accentGold,
      cornerRadius = 24.dp,
      borderWidth = 1.8.dp,
      elevation = 16.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Box(
          modifier = Modifier.size(64.dp).clip(CircleShape).background(palette.accentGold.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Default.Lock, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(34.dp))
        }
        Text(
          "SECRET WORD LOCKED!",
          style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
          color = palette.accentGold,
          textAlign = TextAlign.Center,
        )
        Text(
          "Hand the device to the player(s) now.",
          style = MaterialTheme.typography.bodyMedium,
          color = palette.inkPrimary,
          textAlign = TextAlign.Center,
        )
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.bgBottom.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, palette.accentGold.copy(alpha = 0.45f)),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text("CATEGORY", style = MonoTabularStyle.copy(fontSize = 10.sp), color = palette.inkMuted)
            Text(
              snapshot.categoryLabel.uppercase(),
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
              color = palette.p1Color,
            )
            Text(
              "$letterCount LETTERS",
              style = MonoTabularStyle.copy(fontSize = 12.sp),
              color = palette.inkMuted,
            )
          }
        }
        AppStoreGlossyButton(
          onClick = onReveal,
          accentColor = palette.hitGreen,
          height = 54.dp,
          modifier = Modifier.fillMaxWidth().testTag("hangman_handoff_ready_button"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
          Spacer(Modifier.width(8.dp))
          Text("READY TO GUESS!", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black), color = Color.Black)
        }
        TextButton(onClick = onPauseClick) {
          Text("Pause / Setup", color = palette.inkMuted)
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HangmanGameplayBoard(
  palette: HangmanPaletteId,
  snapshot: HangmanSnapshot,
  onGuessLetter: (Char) -> Unit,
  onAttemptSolve: (String) -> Unit,
  onUseHint: () -> Unit,
  onAdvanceNextRound: () -> Unit,
  onPauseClick: () -> Unit,
) {
  var showSolveDialog by remember { mutableStateOf(false) }
  val spriteStyle = HubPreferences.spriteArtStyle

  Column(
    modifier =
      Modifier
        .widthIn(max = 640.dp)
        .fillMaxSize()
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // Top Broadcast Studio HUD
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      AppStoreGlassIconButton(
        onClick = onPauseClick,
        surfaceColor = palette.boardSurface,
        borderColor = palette.accentGold,
        modifier = Modifier.testTag("hangman_pause_button"),
      ) {
        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = palette.inkPrimary)
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
        Text(
          snapshot.categoryLabel.uppercase(),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.2.sp),
          color = lerp(palette.accentGold, Color.White, 0.25f),
          maxLines = 1,
        )
        Text(
          "WORD ${snapshot.currentRound}/${snapshot.targetRounds} · MISSES ${snapshot.wrongCount}/${snapshot.maxWrong}",
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = if (snapshot.wrongCount >= 4) palette.missRed else palette.inkMuted,
        )
      }

      RetroArtToggleChip(accent = palette.accentGold)
    }

    // Score & Active Turn Strip
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (snapshot.playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
        PlayerTurnBadge(
          label = "P1",
          score = snapshot.p1Score,
          isActive = snapshot.activePlayer == 1 && snapshot.phase == HangmanPhase.PLAYING,
          color = palette.p1Color,
          bg = palette.boardSurface,
          modifier = Modifier.weight(1f),
        )
        PlayerTurnBadge(
          label = "P2",
          score = snapshot.p2Score,
          isActive = snapshot.activePlayer == 2 && snapshot.phase == HangmanPhase.PLAYING,
          color = palette.p2Color,
          bg = palette.boardSurface,
          modifier = Modifier.weight(1f),
        )
      } else {
        AppStoreGlassCard(
          surfaceTop = lerp(palette.boardSurface, Color.White, 0.08f),
          surfaceBottom = lerp(palette.boardSurface, Color.Black, 0.22f),
          accentBorder = palette.accentGold,
          cornerRadius = 14.dp,
          elevation = 6.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              if (snapshot.playStyle == HangmanPlayStyle.COOP_2P) "CO-OP SCORE" else "SCORE",
              style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
              color = palette.inkMuted,
            )
            Text(
              "${snapshot.p1Score} PTS",
              style = MonoTabularStyle.copy(fontSize = 17.sp, fontWeight = FontWeight.Black),
              color = palette.accentGold,
            )
            Text(
              "STREAK ${snapshot.currentStreak}",
              style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
              color = palette.hitGreen,
            )
          }
        }
      }
    }

    // Gallows + Illuminated Game-Show Puzzle Stage
    AppStoreGlassCard(
      surfaceTop = lerp(palette.boardSurface, Color.White, 0.06f),
      surfaceBottom = lerp(palette.bgBottom, Color.Black, 0.24f),
      accentBorder = palette.accentGold,
      cornerRadius = 22.dp,
      borderWidth = 1.6.dp,
      elevation = 12.dp,
      modifier = Modifier.fillMaxWidth().weight(1f),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Canvas(
          modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
          drawHangmanStage(
            wrongCount = snapshot.wrongCount,
            won = snapshot.phase == HangmanPhase.ROUND_WON || (snapshot.phase == HangmanPhase.MATCH_OVER && snapshot.isWordRevealed),
            palette = palette,
            artStyle = spriteStyle,
          )
        }

        // Illuminated 3D Game-Show Secret Word Letter Tiles
        val words = snapshot.secretWord.split(" ")
        FlowRow(
          modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          words.forEach { word ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              word.forEach { ch ->
                val revealed =
                  !ch.isLetter() ||
                    ch in snapshot.guessedLetters ||
                    snapshot.phase == HangmanPhase.ROUND_LOST ||
                    snapshot.phase == HangmanPhase.ROUND_WON ||
                    snapshot.phase == HangmanPhase.MATCH_OVER
                val missedReveal = ch.isLetter() && ch !in snapshot.guessedLetters && snapshot.phase == HangmanPhase.ROUND_LOST
                val isRecent = ch == snapshot.lastGuessedChar && snapshot.lastGuessWasHit == true
                val tileShape = RoundedCornerShape(9.dp)
                val borderCol =
                  when {
                    missedReveal -> palette.missRed
                    isRecent -> palette.hitGreen
                    revealed && ch.isLetter() -> palette.accentGold
                    else -> palette.boardBorder.copy(alpha = 0.55f)
                  }
                val tileBrush =
                  when {
                    missedReveal -> Brush.verticalGradient(listOf(palette.missRed.copy(alpha = 0.42f), palette.missRed.copy(alpha = 0.18f)))
                    isRecent -> Brush.verticalGradient(listOf(lerp(palette.hitGreen, Color.White, 0.35f), palette.hitGreen.copy(alpha = 0.45f)))
                    revealed && ch.isLetter() -> Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0)))
                    else -> Brush.verticalGradient(listOf(palette.boardSurface.copy(alpha = 0.92f), palette.bgBottom.copy(alpha = 0.96f)))
                  }
                Box(
                  modifier =
                    Modifier
                      .size(width = if (snapshot.secretWord.length > 13) 25.dp else 32.dp, height = 40.dp)
                      .shadow(if (revealed && ch.isLetter()) 6.dp else 2.dp, tileShape, spotColor = borderCol.copy(alpha = 0.45f))
                      .clip(tileShape)
                      .background(tileBrush)
                      .border(
                        width = if (isRecent || (revealed && ch.isLetter())) 1.8.dp else 1.1.dp,
                        brush = Brush.verticalGradient(listOf(lerp(borderCol, Color.White, 0.4f), borderCol.copy(alpha = 0.65f))),
                        shape = tileShape,
                      ),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = if (revealed) ch.toString() else "",
                    style = MonoTabularStyle.copy(fontSize = 19.sp, fontWeight = FontWeight.Black),
                    color =
                      when {
                        missedReveal -> Color.White
                        isRecent -> Color(0xFF052E16)
                        revealed && ch.isLetter() -> Color(0xFF0F172A)
                        else -> palette.inkPrimary
                      },
                  )
                }
              }
            }
          }
        }
      }
    }

    // Status Banner + Hint / Solve Actions OR Next Round Banner
    if (snapshot.phase == HangmanPhase.ROUND_WON || snapshot.phase == HangmanPhase.ROUND_LOST) {
      val winColor = if (snapshot.phase == HangmanPhase.ROUND_WON) palette.hitGreen else palette.missRed
      AppStoreGlassCard(
        surfaceTop = winColor.copy(alpha = 0.28f),
        surfaceBottom = palette.boardSurface.copy(alpha = 0.92f),
        accentBorder = winColor,
        cornerRadius = 16.dp,
        borderWidth = 1.5.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              if (snapshot.phase == HangmanPhase.ROUND_WON) "WORD SOLVED!" else "HANGMAN COMPLETE",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
              color = winColor,
            )
            Text(snapshot.statusBanner, style = MaterialTheme.typography.bodySmall, color = palette.inkPrimary)
          }
          AppStoreGlossyButton(
            onClick = onAdvanceNextRound,
            accentColor = palette.accentGold,
            height = 48.dp,
            cornerRadius = 12.dp,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("hangman_next_round_button"),
          ) {
            Text("NEXT WORD", fontWeight = FontWeight.Black, color = Color.Black)
          }
        }
      }
    } else {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AppStoreGlassCard(
          surfaceTop = palette.boardSurface,
          surfaceBottom = lerp(palette.boardSurface, Color.Black, 0.20f),
          accentBorder = palette.boardBorder,
          cornerRadius = 12.dp,
          elevation = 4.dp,
          modifier = Modifier.weight(1f),
        ) {
          Text(
            snapshot.statusBanner,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.inkPrimary,
            maxLines = 2,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }

        if (snapshot.hintsRemaining > 0) {
          OutlinedButton(
            onClick = onUseHint,
            border = BorderStroke(1.2.dp, palette.accentGold),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("hangman_hint_button"),
          ) {
            Icon(Icons.Default.Lightbulb, contentDescription = "Hint", tint = palette.accentGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("${snapshot.hintsRemaining}", color = palette.accentGold, style = MonoTabularStyle.copy(fontWeight = FontWeight.Bold))
          }
        }

        AppStoreGlossyButton(
          onClick = { showSolveDialog = true },
          accentColor = palette.accentGold,
          height = 48.dp,
          cornerRadius = 12.dp,
          contentPadding = PaddingValues(horizontal = 14.dp),
          modifier = Modifier.minimumInteractiveComponentSize().testTag("hangman_solve_open_button"),
        ) {
          Text("SOLVE", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black), color = Color.Black)
        }
      }
    }

    // Full QWERTY On-Screen Keyboard
    HangmanKeyboard(
      palette = palette,
      secretWord = snapshot.secretWord,
      guessedLetters = snapshot.guessedLetters,
      enabled = snapshot.phase == HangmanPhase.PLAYING,
      onGuessLetter = onGuessLetter,
    )
  }

  if (showSolveDialog) {
    var guessText by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showSolveDialog = false },
      containerColor = palette.boardSurface,
      titleContentColor = palette.accentGold,
      textContentColor = palette.inkPrimary,
      title = { Text("SOLVE THE WORD", fontWeight = FontWeight.Black) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Category: ${snapshot.categoryLabel}", color = palette.inkMuted, style = MaterialTheme.typography.bodySmall)
          OutlinedTextField(
            value = guessText,
            onValueChange = { guessText = it.take(28) },
            placeholder = { Text("Enter full word or phrase") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = palette.accentGold,
                unfocusedBorderColor = palette.boardBorder,
                focusedTextColor = palette.inkPrimary,
                unfocusedTextColor = palette.inkPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("hangman_solve_input"),
          )
          Text("Warning: A wrong full-word guess adds 1 strike!", style = MaterialTheme.typography.labelSmall, color = palette.missRed)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showSolveDialog = false
            onAttemptSolve(guessText)
          },
          colors = ButtonDefaults.buttonColors(containerColor = palette.accentGold, contentColor = Color.Black),
          modifier = Modifier.testTag("hangman_solve_confirm_button"),
        ) {
          Text("SUBMIT", fontWeight = FontWeight.Black)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSolveDialog = false }) {
          Text("CANCEL", color = palette.inkMuted)
        }
      },
    )
  }
}

@Composable
private fun PlayerTurnBadge(
  label: String,
  score: Int,
  isActive: Boolean,
  color: Color,
  bg: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = if (isActive) color.copy(alpha = 0.22f) else bg.copy(alpha = 0.75f),
    border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) color else color.copy(alpha = 0.3f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        if (isActive) "$label TURN" else label,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
        color = color,
      )
      Text(
        "$score",
        style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
        color = Color.White,
      )
    }
  }
}

@Composable
private fun HangmanKeyboard(
  palette: HangmanPaletteId,
  secretWord: String,
  guessedLetters: Set<Char>,
  enabled: Boolean,
  onGuessLetter: (Char) -> Unit,
) {
  val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
  Column(
    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    rows.forEach { rowChars ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
      ) {
        rowChars.forEach { ch ->
          val guessed = ch in guessedLetters
          val isHit = guessed && ch in secretWord
          val isMiss = guessed && ch !in secretWord
          val keyShape = RoundedCornerShape(10.dp)
          val lipColor =
            when {
              isHit -> lerp(palette.hitGreen, Color.Black, 0.45f)
              isMiss -> Color.Black.copy(alpha = 0.25f)
              else -> lerp(palette.boardSurface, Color.Black, 0.50f)
            }
          val keyBrush =
            when {
              isHit -> Brush.verticalGradient(listOf(lerp(palette.hitGreen, Color.White, 0.35f), palette.hitGreen))
              isMiss -> Brush.verticalGradient(listOf(palette.missRed.copy(alpha = 0.24f), palette.missRed.copy(alpha = 0.14f)))
              else -> Brush.verticalGradient(listOf(lerp(palette.boardSurface, Color.White, 0.16f), palette.boardSurface))
            }
          val keyBorder =
            when {
              isHit -> lerp(palette.hitGreen, Color.White, 0.45f)
              isMiss -> palette.missRed.copy(alpha = 0.35f)
              else -> palette.boardBorder.copy(alpha = 0.60f)
            }
          val textColor =
            when {
              isHit -> Color.Black
              isMiss -> palette.inkMuted.copy(alpha = 0.45f)
              else -> palette.inkPrimary
            }
          Box(
            modifier =
              Modifier
                .weight(1f)
                .height(48.dp)
                .shadow(if (isMiss) 0.dp else 4.dp, keyShape, spotColor = keyBorder.copy(alpha = 0.35f))
                .clip(keyShape)
                .background(lipColor)
                .clickable(enabled = enabled && !guessed) { onGuessLetter(ch) }
                .testTag("hangman_key_$ch"),
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxSize()
                  .padding(bottom = if (isMiss) 0.dp else 3.dp)
                  .clip(keyShape)
                  .background(keyBrush)
                  .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color.White.copy(alpha = if (isMiss) 0.12f else 0.45f), keyBorder)),
                    keyShape,
                  ),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                ch.toString(),
                style = MonoTabularStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Black),
                color = textColor,
              )
            }
          }
        }
      }
    }
  }
}

private fun DrawScope.drawHangmanStage(
  wrongCount: Int,
  won: Boolean,
  palette: HangmanPaletteId,
  artStyle: SpriteArtStyle,
) {
  val w = size.width
  val h = size.height
  val cx = w * 0.5f
  val unit = minOf(w * 0.55f, h * 0.92f)
  val baseLeft = cx - unit * 0.45f
  val baseRight = cx + unit * 0.45f
  val groundY = h * 0.90f
  val postX = cx - unit * 0.28f
  val topY = h * 0.10f
  val ropeX = cx + unit * 0.14f
  val ropeBottomY = topY + unit * 0.16f

  val isPixel = artStyle != SpriteArtStyle.VECTOR_CLASSIC
  val woodStroke = if (isPixel) 10f else 10f
  val bodyStroke = if (isPixel) 8f else 6.5f
  val cap = if (isPixel) StrokeCap.Square else StrokeCap.Round

  // Overhead TV Game-Show Stage Spotlight Cone + Ground Floor Reflection
  if (!isPixel) {
    val cone =
      Path().apply {
        moveTo(ropeX - unit * 0.16f, 0f)
        lineTo(ropeX + unit * 0.16f, 0f)
        lineTo(ropeX + unit * 0.58f, groundY + 8f)
        lineTo(ropeX - unit * 0.58f, groundY + 8f)
        close()
      }
    drawPath(cone, Brush.verticalGradient(listOf(palette.accentGold.copy(alpha = 0.20f), Color.Transparent), 0f, groundY + 8f))
    // Grounded elliptical cast floor shadow
    drawOval(
      brush = Brush.radialGradient(listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent), Offset(cx, groundY + 4f), unit * 0.60f),
      topLeft = Offset(cx - unit * 0.55f, groundY - 6f),
      size = Size(unit * 1.10f, 18f),
    )
  } else {
    drawCircle(
      brush = Brush.radialGradient(listOf(palette.accentGold.copy(alpha = 0.12f), Color.Transparent), Offset(ropeX, h * 0.48f), unit * 0.65f),
      radius = unit * 0.65f,
      center = Offset(ropeX, h * 0.48f),
    )
  }

  // 3D Beveled Timber & Brass Gallows Frame
  val woodDark = lerp(palette.gallowsWood, Color.Black, 0.45f)
  val woodHi = lerp(palette.gallowsWood, Color.White, 0.34f)
  fun drawBeam(a: Offset, b: Offset, width: Float) {
    drawLine(woodDark, a + Offset(2.5f, 3.5f), b + Offset(2.5f, 3.5f), strokeWidth = width + 2f, cap = cap)
    drawLine(palette.gallowsWood, a, b, strokeWidth = width, cap = cap)
    if (!isPixel) {
      drawLine(woodHi.copy(alpha = 0.65f), a - Offset(1.2f, 1.5f), b - Offset(1.2f, 1.5f), strokeWidth = width * 0.28f, cap = cap)
    }
  }
  drawBeam(Offset(baseLeft, groundY), Offset(baseRight, groundY), woodStroke + 3f)
  drawBeam(Offset(postX, groundY), Offset(postX, topY), woodStroke)
  drawBeam(Offset(postX, topY), Offset(ropeX, topY), woodStroke)
  drawBeam(Offset(postX, topY + unit * 0.18f), Offset(postX + unit * 0.18f, topY), woodStroke * 0.72f)

  if (!isPixel) {
    // Gleaming brass joint bolts
    drawCircle(palette.accentGold, 4.5f, Offset(postX, topY))
    drawCircle(Color.White.copy(alpha = 0.75f), 1.8f, Offset(postX - 1f, topY - 1f))
    drawCircle(palette.accentGold, 4.5f, Offset(postX, groundY))
  }

  // Braided Metallic Gold Rope
  drawLine(Color.Black.copy(alpha = 0.35f), Offset(ropeX + 2f, topY), Offset(ropeX + 2f, ropeBottomY), strokeWidth = 5.5f, cap = cap)
  drawLine(palette.accentGold, Offset(ropeX, topY), Offset(ropeX, ropeBottomY), strokeWidth = 4.6f, cap = cap)
  if (!isPixel) {
    drawLine(Color.White.copy(alpha = 0.55f), Offset(ropeX - 1f, topY), Offset(ropeX - 1f, ropeBottomY), strokeWidth = 1.4f, cap = cap)
  }

  // Stickman coordinates
  val headR = unit * 0.105f
  val bounceY = if (won) -unit * 0.04f else 0f
  val headCenter = Offset(ropeX, ropeBottomY + headR + bounceY)
  val neckY = headCenter.y + headR
  val hipY = neckY + unit * 0.28f
  val shoulderY = neckY + unit * 0.06f
  val stickColor = if (won) palette.hitGreen else if (wrongCount >= 6) palette.missRed else palette.inkPrimary

  fun drawLimb(a: Offset, b: Offset) {
    if (!isPixel) {
      drawLine(stickColor.copy(alpha = 0.28f), a, b, strokeWidth = bodyStroke + 5f, cap = cap)
    }
    drawLine(stickColor, a, b, strokeWidth = bodyStroke, cap = cap)
    if (!isPixel) {
      drawLine(Color.White.copy(alpha = 0.45f), a, b, strokeWidth = bodyStroke * 0.26f, cap = cap)
    }
  }

  // 1. Head
  if (wrongCount >= 1) {
    if (isPixel) {
      drawRect(
        color = stickColor,
        topLeft = Offset(headCenter.x - headR, headCenter.y - headR),
        size = Size(headR * 2f, headR * 2f),
        style = Stroke(width = bodyStroke),
      )
    } else {
      drawCircle(
        brush = Brush.radialGradient(listOf(stickColor.copy(alpha = 0.30f), Color.Transparent), headCenter, headR * 1.65f),
        radius = headR * 1.65f,
        center = headCenter,
      )
      drawCircle(
        brush = Brush.radialGradient(listOf(lerp(stickColor, Color.White, 0.35f).copy(alpha = 0.24f), palette.boardSurface.copy(alpha = 0.85f)), headCenter - Offset(headR * 0.3f, headR * 0.3f), headR * 1.2f),
        radius = headR,
        center = headCenter,
      )
      drawCircle(color = stickColor, radius = headR, center = headCenter, style = Stroke(width = bodyStroke))
    }
    // Expressive face details
    val eyeY = headCenter.y - headR * 0.18f
    val eyeDx = headR * 0.34f
    if (wrongCount >= 6) {
      val s = headR * 0.16f
      listOf(-eyeDx, eyeDx).forEach { dx ->
        drawLine(stickColor, Offset(headCenter.x + dx - s, eyeY - s), Offset(headCenter.x + dx + s, eyeY + s), strokeWidth = 3f)
        drawLine(stickColor, Offset(headCenter.x + dx + s, eyeY - s), Offset(headCenter.x + dx - s, eyeY + s), strokeWidth = 3f)
      }
      drawLine(stickColor, Offset(headCenter.x - headR * 0.25f, headCenter.y + headR * 0.38f), Offset(headCenter.x + headR * 0.25f, headCenter.y + headR * 0.30f), strokeWidth = 3f)
    } else {
      drawCircle(stickColor, radius = 3.5f, center = Offset(headCenter.x - eyeDx, eyeY))
      drawCircle(stickColor, radius = 3.5f, center = Offset(headCenter.x + eyeDx, eyeY))
      if (!isPixel) {
        drawCircle(Color.White.copy(alpha = 0.8f), radius = 1.2f, center = Offset(headCenter.x - eyeDx - 1f, eyeY - 1f))
        drawCircle(Color.White.copy(alpha = 0.8f), radius = 1.2f, center = Offset(headCenter.x + eyeDx - 1f, eyeY - 1f))
      }
      if (won) {
        drawArc(
          color = stickColor,
          startAngle = 15f,
          sweepAngle = 150f,
          useCenter = false,
          topLeft = Offset(headCenter.x - headR * 0.42f, headCenter.y - headR * 0.1f),
          size = Size(headR * 0.84f, headR * 0.65f),
          style = Stroke(width = 3f, cap = StrokeCap.Round),
        )
      } else if (wrongCount >= 4) {
        drawCircle(stickColor, radius = headR * 0.15f, center = Offset(headCenter.x, headCenter.y + headR * 0.36f), style = Stroke(2.5f))
      }
    }
  }
  // 2. Torso
  if (wrongCount >= 2) {
    drawLimb(Offset(ropeX, neckY), Offset(ropeX, hipY))
  }
  // 3. Left Arm
  if (wrongCount >= 3) {
    val endY = if (won) shoulderY - unit * 0.12f else shoulderY + unit * 0.15f
    drawLimb(Offset(ropeX, shoulderY), Offset(ropeX - unit * 0.16f, endY))
  }
  // 4. Right Arm
  if (wrongCount >= 4) {
    val endY = if (won) shoulderY - unit * 0.12f else shoulderY + unit * 0.15f
    drawLimb(Offset(ropeX, shoulderY), Offset(ropeX + unit * 0.16f, endY))
  }
  // 5. Left Leg
  if (wrongCount >= 5) {
    drawLimb(Offset(ropeX, hipY), Offset(ropeX - unit * 0.14f, hipY + unit * 0.21f))
  }
  // 6. Right Leg
  if (wrongCount >= 6) {
    drawLimb(Offset(ropeX, hipY), Offset(ropeX + unit * 0.14f, hipY + unit * 0.21f))
  }
}
