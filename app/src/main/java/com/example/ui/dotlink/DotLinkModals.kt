package com.example.ui.dotlink

import androidx.compose.runtime.Composable
import com.example.dotlink.DotLinkRaceSnapshot
import com.example.model.BoardGameSettings
import com.example.model.BoardPaletteId
import com.example.model.DotLinkSettings
import com.example.model.GameMode
import com.example.ui.boardgames.BoardGameHowToPlayDialog
import com.example.ui.boardgames.BoardGamePauseModal
import com.example.ui.boardgames.BoardGameVictoryModal

@Composable
fun DotLinkPauseModal(
  settings: DotLinkSettings,
  onSelectPalette: (BoardPaletteId) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onResume: () -> Unit,
  onRestart: () -> Unit,
  onSetupHub: () -> Unit,
) {
  BoardGamePauseModal(
    title = "DOT LINK",
    settings =
      BoardGameSettings(
        gameMode = settings.gameMode,
        paletteId = settings.paletteId,
        cpuDifficulty = settings.cpuDifficulty,
        soundEnabled = settings.soundEnabled,
        hapticsEnabled = settings.hapticsEnabled,
      ),
    onSelectPalette = onSelectPalette,
    onToggleSound = onToggleSound,
    onResume = onResume,
    onRestart = onRestart,
    onSetupHub = onSetupHub,
  )
}

@Composable
fun DotLinkVictoryModal(
  gameMode: GameMode,
  palette: BoardPaletteId,
  snapshot: DotLinkRaceSnapshot,
  onPlayAgain: () -> Unit,
  onChangeMode: () -> Unit,
) {
  val winnerIsP1 = snapshot.winnerIsP1 ?: (snapshot.p1Board.score >= snapshot.p2Board.score)
  val oppLabel = if (gameMode == GameMode.ONE_PLAYER_CPU) "CPU" else "P2"
  BoardGameVictoryModal(
    gameTitle = "COMPETITIVE DOT LINK",
    gameMode = gameMode,
    palette = palette,
    winnerIsP1 = winnerIsP1,
    scoreSummary = "P1 ${snapshot.p1Board.score} PTS  ·  $oppLabel ${snapshot.p2Board.score} PTS",
    onPlayAgain = onPlayAgain,
    onChangeMode = onChangeMode,
  )
}

@Composable
fun DotLinkHowToPlayDialog(
  palette: BoardPaletteId,
  onDismiss: () -> Unit,
) {
  BoardGameHowToPlayDialog(
    title = "Competitive Dot Link",
    bullets =
      listOf(
        "Drag your finger horizontally or vertically across matching colored dots to link a chain of 2 or more.",
        "Close a square or loop back onto an earlier dot in your chain to trigger a SQUARE BOMB that clears ALL dots of that color on your board!",
        "First player to reach the Target Score wins the race.",
      ),
    palette = palette,
    onDismiss = onDismiss,
  )
}
