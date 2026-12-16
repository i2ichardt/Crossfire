package com.example.ui.wheelfortune

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.WheelFortuneSettings
import com.example.model.WheelPaletteId
import com.example.model.WheelWedges
import com.example.ui.theme.MonoTabularStyle
import com.example.wheelfortune.WheelFortuneSnapshot
import com.example.wheelfortune.WheelTurnPhase
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun WheelFortuneArenaScreen(
  settings: WheelFortuneSettings,
  snapshot: WheelFortuneSnapshot,
  onSpinWheel: (Float) -> Unit,
  onEnterBuyVowel: () -> Unit,
  onCancelBuyVowel: () -> Unit,
  onGuessLetter: (Char) -> Unit,
  onAttemptSolve: (String) -> Unit,
  onAdvanceNextRound: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val p = settings.paletteId
  var showSolveDialog by remember { mutableStateOf(false) }

  Box(modifier = Modifier.fillMaxSize()) {
    // Full-bleed luxury primetime game-show studio backdrop
    WheelStudioBackdrop(palette = p)

    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Modern Broadcast Top HUD Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Surface(
            shape = CircleShape,
            color = p.stageSurface.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, p.goldHighlight.copy(alpha = 0.35f)),
            shadowElevation = 4.dp,
          ) {
            IconButton(
              onClick = onPauseClick,
              modifier = Modifier.size(44.dp).minimumInteractiveComponentSize().testTag("wheel_pause_button"),
            ) {
              Icon(Icons.Default.Pause, contentDescription = "Pause", tint = p.textPrimary, modifier = Modifier.size(20.dp))
            }
          }

          // Center Category & Round Marquee Pill
          Surface(
            shape = RoundedCornerShape(50),
            color = p.bgBottom.copy(alpha = 0.85f),
            border = BorderStroke(1.3.dp, p.accentGold.copy(alpha = 0.85f)),
            shadowElevation = 6.dp,
            modifier = Modifier.weight(1f, fill = false).padding(horizontal = 8.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(p.accentGold),
              )
              Text(
                "${snapshot.categoryLabel.uppercase()} · RD ${snapshot.currentRound}/${snapshot.targetRounds}",
                style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                color = p.goldHighlight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // Glossy Live Wedge Pill
          val wedgeShape = RoundedCornerShape(12.dp)
          Box(
            modifier =
              Modifier
                .shadow(6.dp, wedgeShape, spotColor = snapshot.currentWedge.color.copy(alpha = 0.6f))
                .clip(wedgeShape)
                .background(
                  Brush.verticalGradient(
                    listOf(
                      snapshot.currentWedge.highlightColor,
                      snapshot.currentWedge.color,
                      snapshot.currentWedge.shadowColor,
                    ),
                  ),
                )
                .border(1.2.dp, Color.White.copy(alpha = 0.75f), wedgeShape)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              snapshot.currentWedge.label,
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
              color = snapshot.currentWedge.textColor,
            )
          }
        }

        // Illuminated Contestant Studio Podiums
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ContestantPodiumCard(
            name = "PLAYER 1",
            roundBank = snapshot.p1RoundBank,
            totalBank = snapshot.p1TotalBank,
            isActive = snapshot.activePlayer == 1 && snapshot.phase != WheelTurnPhase.ROUND_OVER,
            accent = p.p1Color,
            palette = p,
            modifier = Modifier.weight(1f),
          )
          ContestantPodiumCard(
            name = if (snapshot.gameMode == GameMode.ONE_PLAYER_CPU) "CPU RIVAL" else "PLAYER 2",
            roundBank = snapshot.p2RoundBank,
            totalBank = snapshot.p2TotalBank,
            isActive = snapshot.activePlayer == 2 && snapshot.phase != WheelTurnPhase.ROUND_OVER,
            accent = p.p2Color,
            palette = p,
            modifier = Modifier.weight(1f),
          )
        }

        // Iconic Illuminated 4-Row Broadcast Puzzle Board
        WheelPuzzleBoard(
          palette = p,
          boardRows = snapshot.boardRows,
          revealedLetters = snapshot.revealedLetters,
          lastGuessedLetter = snapshot.lastGuessedLetter,
        )

        // Sleek Broadcast Announcer Ticker
        WheelGlassCard(
          palette = p,
          cornerRadius = 14.dp,
          accentBorder = p.accentGold.copy(alpha = 0.42f),
          elevation = 4.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              Icons.Default.AutoAwesome,
              contentDescription = null,
              tint = p.accentGold,
              modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(7.dp))
            Text(
              snapshot.statusBanner,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp),
              color = p.textPrimary,
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Center Stage: Spinning 3D Wheel OR Tactile Letter Deck
        val showKeyboard =
          !snapshot.isCpuTurn &&
            (snapshot.phase == WheelTurnPhase.PICK_CONSONANT || snapshot.phase == WheelTurnPhase.BUY_VOWEL)

        if (showKeyboard) {
          Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            // Landed Wedge Showcase Header
            WheelGlassCard(
              palette = p,
              cornerRadius = 16.dp,
              accentBorder = p.accentGold.copy(alpha = 0.8f),
              borderWidth = 1.4.dp,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    if (snapshot.phase == WheelTurnPhase.BUY_VOWEL) "BUY A VOWEL"
                    else if (snapshot.isFreePlayActive) "FREE PLAY — ANY LETTER!"
                    else "PICK A CONSONANT",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.7.sp),
                    color = p.accentGold,
                  )
                  Text(
                    if (snapshot.phase == WheelTurnPhase.BUY_VOWEL) "Costs $250 from your round bank"
                    else "Each match pays ${formatWheelCash(snapshot.activeWedgeValue)}!",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.textMuted,
                  )
                }
                if (snapshot.phase == WheelTurnPhase.BUY_VOWEL) {
                  OutlinedButton(
                    onClick = onCancelBuyVowel,
                    border = BorderStroke(1.2.dp, p.goldHighlight.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("wheel_cancel_vowel_button"),
                  ) {
                    Text("BACK", color = p.textPrimary, fontWeight = FontWeight.Bold)
                  }
                } else {
                  val pillShape = RoundedCornerShape(12.dp)
                  Box(
                    modifier =
                      Modifier
                        .shadow(6.dp, pillShape, spotColor = snapshot.currentWedge.color)
                        .clip(pillShape)
                        .background(
                          Brush.verticalGradient(
                            listOf(
                              snapshot.currentWedge.highlightColor,
                              snapshot.currentWedge.color,
                              snapshot.currentWedge.shadowColor,
                            ),
                          ),
                        )
                        .border(1.2.dp, Color.White.copy(alpha = 0.75f), pillShape)
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                  ) {
                    Text(
                      snapshot.currentWedge.label,
                      style = MonoTabularStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Black),
                      color = snapshot.currentWedge.textColor,
                    )
                  }
                }
              }
            }

            WheelLetterPicker(
              palette = p,
              phase = snapshot.phase,
              isFreePlay = snapshot.isFreePlayActive,
              usedLetters = snapshot.usedLetters,
              phrase = snapshot.phrase,
              onPick = onGuessLetter,
            )
          }
        } else {
          // Heroic Interactive 3D 24-Wedge Spinning Wheel Stage
          Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center,
          ) {
            SpinningFortuneWheel(
              wheelAngleDeg = snapshot.wheelAngleDeg,
              flapperKick = snapshot.flapperKick,
              isSpinning = snapshot.phase == WheelTurnPhase.SPINNING,
              canSpinByDrag = snapshot.canSpin,
              palette = p,
              onFlickSpin = onSpinWheel,
            )

            if (snapshot.canSpin && !snapshot.isCpuTurn) {
              Surface(
                shape = RoundedCornerShape(50),
                color = p.bgBottom.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, p.accentGold.copy(alpha = 0.65f)),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp),
              ) {
                Text(
                  "SWIPE WHEEL OR TAP SPIN",
                  style = MonoTabularStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                  color = p.goldHighlight,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                )
              }
            }
          }

          // Glossy Bottom Action Deck
          if (snapshot.phase == WheelTurnPhase.ROUND_OVER) {
            WheelGlossyButton(
              onClick = onAdvanceNextRound,
              topColor = p.goldHighlight,
              midColor = p.accentGold,
              bottomColor = p.goldDeep,
              lipColor = Color(0xFF6B3D00),
              height = 54.dp,
              modifier = Modifier.fillMaxWidth().testTag("wheel_next_round_button"),
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(20.dp))
              Spacer(Modifier.width(8.dp))
              Text(
                "NEXT ROUND",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                color = Color(0xFF1A1000),
              )
            }
          } else if (snapshot.isCpuTurn) {
            WheelGlassCard(
              palette = p,
              cornerRadius = 16.dp,
              accentBorder = p.p2Color.copy(alpha = 0.85f),
              borderWidth = 1.4.dp,
              modifier = Modifier.fillMaxWidth().height(54.dp),
            ) {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                  if (snapshot.phase == WheelTurnPhase.SPINNING) "CPU SPINNING THE WHEEL..." else "CPU ANALYZING BOARD...",
                  style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                  color = p.p2Color,
                )
              }
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              WheelGlossyButton(
                onClick = { onSpinWheel(0.78f) },
                enabled = snapshot.canSpin,
                topColor = p.goldHighlight,
                midColor = p.accentGold,
                bottomColor = p.goldDeep,
                lipColor = Color(0xFF6B3D00),
                height = 54.dp,
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier.weight(1.38f).testTag("wheel_spin_button"),
              ) {
                Icon(Icons.Default.Casino, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                  "SPIN!",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                  color = Color(0xFF1A1000),
                )
              }

              WheelGlossyButton(
                onClick = onEnterBuyVowel,
                enabled = snapshot.canBuyVowel,
                topColor = Color(0xFF38BDF8),
                midColor = Color(0xFF0284C7),
                bottomColor = Color(0xFF0369A1),
                lipColor = Color(0xFF082F49),
                height = 54.dp,
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(1.02f).testTag("wheel_buy_vowel_button"),
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    "VOWEL",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
                    color = Color.White,
                  )
                  Text(
                    "$250",
                    style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = Color(0xFFE0F2FE),
                  )
                }
              }

              WheelGlossyButton(
                onClick = { showSolveDialog = true },
                enabled = snapshot.phase == WheelTurnPhase.CHOOSE_ACTION && !snapshot.isCpuTurn,
                topColor = Color(0xFF34D399),
                midColor = Color(0xFF059669),
                bottomColor = Color(0xFF047857),
                lipColor = Color(0xFF022C22),
                height = 54.dp,
                contentPadding = PaddingValues(horizontal = 8.dp),
                modifier = Modifier.weight(0.95f).testTag("wheel_solve_open_button"),
              ) {
                Text(
                  "SOLVE",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 0.5.sp),
                  color = Color.White,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showSolveDialog) {
    var guessText by remember { mutableStateOf("") }
    AlertDialog(
      onDismissRequest = { showSolveDialog = false },
      containerColor = p.stageSurface,
      titleContentColor = p.accentGold,
      textContentColor = p.textPrimary,
      shape = RoundedCornerShape(24.dp),
      title = {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            "SOLVE THE PUZZLE",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
            color = p.accentGold,
          )
          Text(
            snapshot.categoryLabel.uppercase(),
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
            color = p.textMuted,
          )
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = guessText,
            onValueChange = { guessText = it.take(42) },
            placeholder = { Text("Type the full phrase...", color = p.textMuted.copy(alpha = 0.65f)) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = p.accentGold,
                unfocusedBorderColor = p.boardBorder.copy(alpha = 0.55f),
                focusedContainerColor = p.bgBottom.copy(alpha = 0.55f),
                unfocusedContainerColor = p.bgBottom.copy(alpha = 0.40f),
                focusedTextColor = p.textPrimary,
                unfocusedTextColor = p.textPrimary,
              ),
            modifier = Modifier.fillMaxWidth().testTag("wheel_solve_input"),
          )
          Text(
            "Solving banks your round winnings (minimum $1,000)!",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = p.goldHighlight,
          )
        }
      },
      confirmButton = {
        WheelGlossyButton(
          onClick = {
            showSolveDialog = false
            onAttemptSolve(guessText)
          },
          topColor = p.goldHighlight,
          midColor = p.accentGold,
          bottomColor = p.goldDeep,
          lipColor = Color(0xFF6B3D00),
          height = 44.dp,
          cornerRadius = 12.dp,
          modifier = Modifier.testTag("wheel_solve_confirm_button"),
        ) {
          Text("SOLVE!", fontWeight = FontWeight.Black, color = Color(0xFF1A1000))
        }
      },
      dismissButton = {
        TextButton(onClick = { showSolveDialog = false }) {
          Text("CANCEL", color = p.textMuted, fontWeight = FontWeight.Bold)
        }
      },
    )
  }
}

@Composable
private fun ContestantPodiumCard(
  name: String,
  roundBank: Int,
  totalBank: Int,
  isActive: Boolean,
  accent: Color,
  palette: WheelPaletteId,
  modifier: Modifier = Modifier,
) {
  val shape = RoundedCornerShape(16.dp)
  val borderColor = if (isActive) accent else palette.goldHighlight.copy(alpha = 0.22f)

  Box(
    modifier =
      modifier
        .shadow(if (isActive) 10.dp else 4.dp, shape, spotColor = if (isActive) accent else Color.Black)
        .clip(shape)
        .background(
          Brush.verticalGradient(
            if (isActive) {
              listOf(accent.copy(alpha = 0.28f), palette.stageSurface.copy(alpha = 0.94f), palette.bgBottom.copy(alpha = 0.96f))
            } else {
              listOf(palette.stageSurface.copy(alpha = 0.72f), palette.bgBottom.copy(alpha = 0.85f))
            },
          ),
        )
        .border(if (isActive) 1.8.dp else 1.dp, borderColor, shape),
  ) {
    // Illuminated top podium light rail
    if (isActive) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(3.dp)
            .align(Alignment.TopCenter)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, accent, Color.White, accent, Color.Transparent))),
      )
    }

    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
          Box(
            modifier =
              Modifier
                .size(if (isActive) 7.dp else 5.dp)
                .clip(CircleShape)
                .background(if (isActive) accent else accent.copy(alpha = 0.4f)),
          )
          Text(
            name,
            style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
            color = if (isActive) Color.White else accent.copy(alpha = 0.85f),
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = palette.bgBottom.copy(alpha = 0.65f),
        ) {
          Text(
            "TOT ${formatWheelCash(totalBank)}",
            style = MonoTabularStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
            color = palette.goldHighlight.copy(alpha = 0.9f),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
          )
        }
      }
      Text(
        formatWheelCash(roundBank),
        style = MonoTabularStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Black),
        color = if (isActive) Color.White else Color.White.copy(alpha = 0.82f),
      )
    }
  }
}

@Composable
private fun WheelPuzzleBoard(
  palette: WheelPaletteId,
  boardRows: List<List<Char?>>,
  revealedLetters: Set<Char>,
  lastGuessedLetter: Char?,
) {
  val infinite = rememberInfiniteTransition(label = "board_bulbs")
  val bulbPhase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 2f,
      animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
      label = "board_chase",
    )

  val outerShape = RoundedCornerShape(18.dp)
  val innerShape = RoundedCornerShape(13.dp)

  // Outer brushed champagne-gold & obsidian cabinet frame with chasing marquee dots
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .shadow(14.dp, outerShape, spotColor = Color.Black.copy(alpha = 0.8f))
        .clip(outerShape)
        .background(
          Brush.linearGradient(
            listOf(
              palette.goldHighlight,
              palette.boardBorder,
              palette.goldDeep,
              palette.boardBorder,
              palette.goldHighlight,
            ),
          ),
        )
        .padding(3.5.dp),
  ) {
    // Dark metallic inner chassis housing the LED marquee strip
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(innerShape)
          .background(
            Brush.verticalGradient(
              listOf(Color(0xFF0A1424), Color(0xFF062E22), Color(0xFF041D16)),
            ),
          ),
    ) {
      // Subtle animated marquee LED bulbs along top and bottom rails
      Canvas(modifier = Modifier.matchParentSize()) {
        val w = size.width
        val h = size.height
        val count = 18
        val stepX = (w - 28f) / (count - 1)
        val activeParity = if (bulbPhase < 1f) 0 else 1
        for (i in 0 until count) {
          val x = 14f + i * stepX
          val lit = i % 2 == activeParity
          val col = if (lit) palette.bulbGlow else palette.boardBorder.copy(alpha = 0.28f)
          if (lit) {
            drawCircle(palette.accentGold.copy(alpha = 0.35f), 5.5f, Offset(x, 5.5f))
            drawCircle(palette.accentGold.copy(alpha = 0.35f), 5.5f, Offset(x, h - 5.5f))
          }
          drawCircle(col, 2.2f, Offset(x, 5.5f))
          drawCircle(col, 2.2f, Offset(x, h - 5.5f))
        }
      }

      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        boardRows.forEach { rowSlots ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
          ) {
            if (rowSlots.size == 12) {
              Spacer(Modifier.weight(1f))
            }
            rowSlots.forEach { slotChar ->
              val isLetter = slotChar != null && slotChar.isLetter()
              val isPunct = slotChar != null && !slotChar.isLetter()
              val isRevealed = isPunct || (slotChar != null && slotChar in revealedLetters)
              val isFreshHit = slotChar != null && slotChar == lastGuessedLetter && isRevealed

              val tileScale by
                animateFloatAsState(
                  targetValue = if (isFreshHit) 1.08f else 1f,
                  animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                  label = "tile_pop",
                )

              val tileShape = RoundedCornerShape(5.dp)

              if (slotChar == null) {
                // Recessed emerald glass empty tile
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(33.dp)
                      .clip(tileShape)
                      .background(
                        Brush.verticalGradient(
                          listOf(
                            palette.boardGreen.copy(alpha = 0.85f),
                            palette.tileBlankBg.copy(alpha = 0.92f),
                            palette.boardGreen.copy(alpha = 0.75f),
                          ),
                        ),
                      )
                      .border(1.dp, Color(0xFF042F1F), tileShape),
                )
              } else {
                // 3D glossy ceramic tile with bottom bevel lip
                val lipColor =
                  if (isFreshHit) palette.goldDeep
                  else Color(0xFF94A3B8)
                val faceTop =
                  when {
                    isFreshHit -> palette.goldHighlight
                    isRevealed -> Color.White
                    else -> Color(0xFFF1F5F9)
                  }
                val faceBottom =
                  when {
                    isFreshHit -> palette.accentGold
                    isRevealed -> Color(0xFFE2E8F0)
                    else -> Color(0xFFCBD5E1)
                  }
                val borderCol =
                  if (isFreshHit) Color.White else Color(0xFF0F172A)

                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .height(33.dp)
                      .scale(tileScale)
                      .shadow(if (isFreshHit) 6.dp else 2.dp, tileShape, spotColor = if (isFreshHit) palette.accentGold else Color.Black)
                      .clip(tileShape)
                      .background(lipColor)
                      .border(if (isFreshHit) 1.5.dp else 1.dp, borderCol, tileShape),
                ) {
                  Box(
                    modifier =
                      Modifier
                        .fillMaxSize()
                        .padding(bottom = 2.5.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Brush.verticalGradient(listOf(faceTop, faceBottom))),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (isRevealed) {
                      Text(
                        slotChar.toString(),
                        style = MonoTabularStyle.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Black),
                        color = Color(0xFF0B1120),
                      )
                    } else if (isLetter) {
                      // Unrevealed letter tile subtle metallic slot mark
                      Box(
                        modifier =
                          Modifier
                            .size(width = 7.dp, height = 2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF94A3B8).copy(alpha = 0.65f)),
                      )
                    }
                  }
                }
              }
            }
            if (rowSlots.size == 12) {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SpinningFortuneWheel(
  wheelAngleDeg: Float,
  flapperKick: Float,
  isSpinning: Boolean,
  canSpinByDrag: Boolean,
  palette: WheelPaletteId,
  onFlickSpin: (Float) -> Unit,
) {
  val wedges = WheelWedges.standard24
  var dragAccum by remember { mutableFloatStateOf(0f) }

  val infinite = rememberInfiniteTransition(label = "wheel_lights")
  val chaseClock by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 24f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(if (isSpinning) 700 else 2800, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "rim_bulbs",
    )
  val shimmerPulse by
    infinite.animateFloat(
      initialValue = 0.4f,
      targetValue = 1.0f,
      animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "glitter_pulse",
    )

  val textPaint = remember {
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      textAlign = Paint.Align.RIGHT
      setShadowLayer(4f, 0f, 1.5f, android.graphics.Color.argb(145, 0, 0, 0))
    }
  }

  Canvas(
    modifier =
      Modifier
        .fillMaxWidth(0.90f)
        .aspectRatio(1f)
        .pointerInput(canSpinByDrag) {
          if (!canSpinByDrag) return@pointerInput
          detectDragGestures(
            onDragStart = { dragAccum = 0f },
            onDrag = { _, dragAmount ->
              dragAccum += hypot(dragAmount.x, dragAmount.y)
            },
            onDragEnd = {
              if (dragAccum > 26f) {
                val power = (dragAccum / 330f).coerceIn(0.45f, 1.0f)
                onFlickSpin(power)
              }
            },
          )
        }
        .testTag("wheel_canvas"),
  ) {
    val radius = minOf(size.width, size.height) * 0.425f
    val center = Offset(size.width / 2f, size.height / 2f + radius * 0.05f)
    val sweep = 360f / wedges.size

    // 1. Radiant studio aura + soft floor elevation shadow
    drawCircle(
      brush =
        Brush.radialGradient(
          0.0f to palette.accentGold.copy(alpha = 0.28f),
          0.72f to palette.p1Color.copy(alpha = 0.14f),
          1.0f to Color.Transparent,
          center = center,
          radius = radius * 1.24f,
        ),
      radius = radius * 1.24f,
      center = center,
    )
    drawCircle(
      color = Color.Black.copy(alpha = 0.55f),
      radius = radius * 1.11f,
      center = Offset(center.x, center.y + radius * 0.045f),
    )

    // 2. Sculpted Brushed Champagne-Gold Outer Rim Bezel (3D metallic sweep gradient)
    val outerRimRadius = radius * 1.11f
    drawCircle(
      brush =
        Brush.sweepGradient(
          0.0f to palette.goldDeep,
          0.16f to palette.goldHighlight,
          0.35f to palette.accentGold,
          0.52f to palette.goldDeep,
          0.70f to palette.goldHighlight,
          0.88f to palette.accentGold,
          1.0f to palette.goldDeep,
          center = center,
        ),
      radius = outerRimRadius,
      center = center,
    )
    // Recessed dark marquee bulb channel inside bezel
    drawCircle(
      color = Color(0xFF140D05),
      radius = radius * 1.072f,
      center = center,
      style = Stroke(width = radius * 0.055f),
    )
    // Inner chrome rim collar
    drawCircle(
      brush = Brush.linearGradient(listOf(palette.goldHighlight, palette.goldDeep), Offset(center.x - radius, center.y - radius), Offset(center.x + radius, center.y + radius)),
      radius = radius * 1.02f,
      center = center,
      style = Stroke(width = 4.5f),
    )

    // 3. 24 Animated Chasing Warm Marquee LED Bulbs around the gold rim
    val chaseHead = chaseClock.toInt() % wedges.size
    wedges.indices.forEach { idx ->
      val bulbRad = ((-90f + idx * sweep + sweep * 0.5f) * PI / 180.0)
      val bx = center.x + (radius * 1.072f) * cos(bulbRad).toFloat()
      val by = center.y + (radius * 1.072f) * sin(bulbRad).toFloat()
      val isBright =
        if (isSpinning) ((idx - chaseHead + wedges.size) % 3 == 0)
        else (idx % 2 == (chaseHead % 2))
      if (isBright) {
        drawCircle(
          brush = Brush.radialGradient(listOf(palette.bulbGlow.copy(alpha = 0.85f), Color.Transparent), Offset(bx, by), radius * 0.055f),
          radius = radius * 0.055f,
          center = Offset(bx, by),
        )
      }
      drawCircle(
        color = if (isBright) Color(0xFFFFFDF0) else palette.goldDeep.copy(alpha = 0.72f),
        radius = if (isBright) 4.4f else 3.2f,
        center = Offset(bx, by),
      )
    }

    // 4. All 24 Glossy Jewel-Enamel Wedges with radial depth & metallic gold dividers
    wedges.forEachIndexed { idx, wedge ->
      val startAngle = -90f + wheelAngleDeg + idx * sweep
      val wedgeBrush =
        Brush.radialGradient(
          0.15f to wedge.shadowColor,
          0.62f to wedge.color,
          0.92f to wedge.highlightColor,
          1.0f to wedge.color,
          center = center,
          radius = radius,
        )
      drawArc(
        brush = wedgeBrush,
        startAngle = startAngle,
        sweepAngle = sweep,
        useCenter = true,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
      )

      // Glitter sparkle dots for special wedges ($2500, WILD, MYSTERY, FREE PLAY)
      if (wedge.isGlitter) {
        val midRad = ((startAngle + sweep * 0.5f) * PI / 180.0)
        val sx1 = center.x + (radius * 0.42f) * cos(midRad).toFloat()
        val sy1 = center.y + (radius * 0.42f) * sin(midRad).toFloat()
        drawCircle(
          color = Color.White.copy(alpha = 0.55f * shimmerPulse),
          radius = 3.2f,
          center = Offset(sx1, sy1),
        )
      }

      // Crisp metallic gold wedge border
      drawArc(
        color = palette.goldHighlight.copy(alpha = 0.65f),
        startAngle = startAngle,
        sweepAngle = sweep,
        useCenter = true,
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = 2.0f),
      )

      // Radial bold typography
      val midDeg = startAngle + sweep * 0.5f
      val canvas = drawContext.canvas.nativeCanvas
      canvas.save()
      canvas.translate(center.x, center.y)
      canvas.rotate(midDeg)
      textPaint.color = wedge.textColor.toArgb()
      textPaint.textSize = (radius * (if (wedge.label.length > 6) 0.078f else 0.114f)).coerceIn(12f, 25f)
      canvas.drawText(wedge.label, radius * 0.875f, textPaint.textSize * 0.36f, textPaint)
      canvas.restore()
    }

    // 5. Subtle overhead studio glass sheen across top half of the wheel
    drawArc(
      brush =
        Brush.verticalGradient(
          listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
          startY = center.y - radius,
          endY = center.y,
        ),
      startAngle = 195f,
      sweepAngle = 150f,
      useCenter = false,
      topLeft = Offset(center.x - radius * 0.96f, center.y - radius * 0.96f),
      size = Size(radius * 1.92f, radius * 1.92f),
      style = Stroke(width = radius * 0.14f, cap = StrokeCap.Round),
    )

    // 6. 3D Shaded Chrome Rim Pegs between wedges
    wedges.indices.forEach { idx ->
      val pegRad = ((-90f + wheelAngleDeg + idx * sweep) * PI / 180.0)
      val px = center.x + (radius * 0.955f) * cos(pegRad).toFloat()
      val py = center.y + (radius * 0.955f) * sin(pegRad).toFloat()
      drawCircle(Color.Black.copy(alpha = 0.55f), radius = 5.4f, center = Offset(px + 1f, py + 1.5f))
      drawCircle(
        brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1), Color(0xFF475569)), Offset(px - 1.2f, py - 1.2f), 5.5f),
        radius = 4.6f,
        center = Offset(px, py),
      )
    }

    // 7. Sculpted Crystal-and-Gold 3D Center Hub Medallion
    drawCircle(Color.Black.copy(alpha = 0.45f), radius = radius * 0.255f, center = Offset(center.x, center.y + 4f))
    drawCircle(
      brush =
        Brush.sweepGradient(
          listOf(palette.goldDeep, palette.goldHighlight, palette.accentGold, palette.goldDeep, palette.goldHighlight, palette.goldDeep),
          center = center,
        ),
      radius = radius * 0.245f,
      center = center,
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          listOf(Color(0xFF38BDF8), Color(0xFF1E3A8A), Color(0xFF090F26)),
          center = Offset(center.x - radius * 0.05f, center.y - radius * 0.05f),
          radius = radius * 0.21f,
        ),
      radius = radius * 0.195f,
      center = center,
    )
    drawCircle(palette.goldHighlight.copy(alpha = 0.85f), radius = radius * 0.195f, center = center, style = Stroke(2.2f))

    // 8-point golden broadcast sunburst star inside hub
    val starPath = Path()
    val outerStar = radius * 0.135f
    val innerStar = radius * 0.052f
    for (i in 0 until 16) {
      val r = if (i % 2 == 0) outerStar else innerStar
      val a = ((i * 22.5f - 90f) * PI / 180.0)
      val sx = center.x + r * cos(a).toFloat()
      val sy = center.y + r * sin(a).toFloat()
      if (i == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
    }
    starPath.close()
    drawPath(
      path = starPath,
      brush = Brush.verticalGradient(listOf(Color.White, palette.goldHighlight, palette.accentGold)),
    )

    // 8. Sculpted 3D Ruby-and-Gold Animated Flapper Pointer at 12 o'clock
    val tipOffsetX = -flapperKick * 13f
    val pointerTopY = center.y - radius * 1.18f
    val pointerTipY = center.y - radius * 0.84f

    // Drop shadow under flapper
    val shadowPath =
      Path().apply {
        moveTo(center.x - 16f, pointerTopY + 3f)
        lineTo(center.x + 16f, pointerTopY + 3f)
        lineTo(center.x + tipOffsetX, pointerTipY + 5f)
        close()
      }
    drawPath(shadowPath, Color.Black.copy(alpha = 0.55f))

    val pointerPath =
      Path().apply {
        moveTo(center.x - 15f, pointerTopY)
        lineTo(center.x + 15f, pointerTopY)
        lineTo(center.x + tipOffsetX, pointerTipY)
        close()
      }
    drawPath(
      path = pointerPath,
      brush = Brush.verticalGradient(listOf(Color(0xFFFF6B6B), Color(0xFFDC2626), Color(0xFF7F1D1D)), pointerTopY, pointerTipY),
    )
    drawPath(pointerPath, color = palette.goldHighlight, style = Stroke(width = 2.8f))

    // Chrome & gold mounting pivot housing
    drawCircle(palette.goldDeep, radius = 9.5f, center = Offset(center.x, pointerTopY + 4f))
    drawCircle(
      brush = Brush.radialGradient(listOf(Color.White, palette.accentGold), Offset(center.x - 2f, pointerTopY + 2f), 8f),
      radius = 6.5f,
      center = Offset(center.x, pointerTopY + 4f),
    )
  }
}

@Composable
private fun WheelLetterPicker(
  palette: WheelPaletteId,
  phase: WheelTurnPhase,
  isFreePlay: Boolean,
  usedLetters: Set<Char>,
  phrase: String,
  onPick: (Char) -> Unit,
) {
  if (phase == WheelTurnPhase.BUY_VOWEL) {
    val vowels = listOf('A', 'E', 'I', 'O', 'U')
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
      vowels.forEach { ch ->
        val used = ch in usedLetters
        val isHit = used && ch in phrase
        val shape = RoundedCornerShape(16.dp)
        val lipCol =
          when {
            isHit -> Color(0xFF064E3B)
            used -> Color(0xFF0F172A)
            else -> Color(0xFF78350F)
          }
        val topCol =
          when {
            isHit -> Color(0xFF34D399)
            used -> palette.stageSurface.copy(alpha = 0.45f)
            else -> palette.goldHighlight
          }
        val botCol =
          when {
            isHit -> Color(0xFF059669)
            used -> palette.bgBottom.copy(alpha = 0.55f)
            else -> palette.accentGold
          }

        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(68.dp)
              .shadow(if (!used) 8.dp else 0.dp, shape, spotColor = palette.accentGold)
              .clip(shape)
              .background(lipCol)
              .clickable(enabled = !used) { onPick(ch) }
              .testTag("wheel_vowel_$ch"),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(bottom = if (used) 1.dp else 4.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topCol, botCol)))
                .border(1.2.dp, if (used) palette.textMuted.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.85f), shape),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              ch.toString(),
              style = MonoTabularStyle.copy(fontSize = 26.sp, fontWeight = FontWeight.Black),
              color = if (isHit) Color.White else if (used) palette.textMuted.copy(alpha = 0.35f) else Color(0xFF1A1000),
            )
          }
        }
      }
    }
  } else {
    val rows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      rows.forEach { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.5.dp, Alignment.CenterHorizontally),
        ) {
          row.forEach { ch ->
            val isVowel = ch in WheelFortuneSnapshot.VOWELS
            val used = ch in usedLetters
            val allowed = !used && (isFreePlay || !isVowel)
            val isHit = used && ch in phrase
            val keyShape = RoundedCornerShape(10.dp)

            val lipColor =
              when {
                isHit -> Color(0xFF064E3B)
                allowed -> Color(0xFF090F24)
                else -> Color.Transparent
              }
            val topColor =
              when {
                isHit -> Color(0xFF34D399)
                allowed -> palette.stageSurface.copy(alpha = 0.96f)
                else -> palette.bgBottom.copy(alpha = 0.38f)
              }
            val bottomColor =
              when {
                isHit -> Color(0xFF059669)
                allowed -> palette.bgTop.copy(alpha = 0.96f)
                else -> palette.bgBottom.copy(alpha = 0.32f)
              }
            val borderCol =
              when {
                isHit -> Color(0xFF86EFAC)
                allowed -> palette.accentGold.copy(alpha = 0.72f)
                else -> palette.textMuted.copy(alpha = 0.16f)
              }

            Box(
              modifier =
                Modifier
                  .weight(1f)
                  .height(48.dp)
                  .alpha(if (allowed || isHit) 1f else 0.45f)
                  .clip(keyShape)
                  .background(lipColor)
                  .clickable(enabled = allowed) { onPick(ch) }
                  .testTag("wheel_key_$ch"),
            ) {
              Box(
                modifier =
                  Modifier
                    .fillMaxSize()
                    .padding(bottom = if (allowed || isHit) 3.dp else 0.dp)
                    .clip(keyShape)
                    .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                    .border(1.1.dp, borderCol, keyShape),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  ch.toString(),
                  style = MonoTabularStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Black),
                  color = if (isHit || allowed) Color.White else palette.textMuted.copy(alpha = 0.45f),
                )
              }
            }
          }
        }
      }
    }
  }
}
