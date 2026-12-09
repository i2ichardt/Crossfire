package com.example.model

import androidx.compose.ui.graphics.Color

enum class SlidePuzzleVariant(
  val displayName: String,
  val subtitle: String,
) {
  SPEED_SOLVE(
    "Speed Solve",
    "Identical scrambled boards! First player to slide all numbered tiles cleanly into order claims the round.",
  ),
  SCORE_RUSH(
    "Puzzle Rush",
    "Timed multi-board blitz! Every solved puzzle awards +100 pts and immediately deals a fresh matching scramble.",
  ),
}

enum class SlideGridSize(
  val displayName: String,
  val dim: Int,
  val scrambleMoves: Int,
) {
  MINI_3X3("3×3 Sprint", 3, 24),
  CLASSIC_4X4("4×4 Classic", 4, 42),
}

enum class SlidePuzzlePaletteId(
  val displayName: String,
  val bgColor: Color,
  val frameColor: Color,
  val tileColor: Color,
  val lockedColor: Color,
  val p1Color: Color,
  val p2Color: Color,
  val accentGold: Color,
) {
  WOODEN_NOOK(
    displayName = "Teak",
    bgColor = Color(0xFF1F1610),
    frameColor = Color(0xFF5C3A21),
    tileColor = Color(0xFFE7D3B5),
    lockedColor = Color(0xFF4ADE80),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
    accentGold = Color(0xFFFACC15),
  ),
  CYBER_MATRIX(
    displayName = "Cyber",
    bgColor = Color(0xFF090D16),
    frameColor = Color(0xFF1E293B),
    tileColor = Color(0xFF334155),
    lockedColor = Color(0xFF22D3EE),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
    accentGold = Color(0xFFFDE047),
  ),
  IVORY_CHESS(
    displayName = "Ivory",
    bgColor = Color(0xFF172554),
    frameColor = Color(0xFF1E3A8A),
    tileColor = Color(0xFFF8FAFC),
    lockedColor = Color(0xFF10B981),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFFB7185),
    accentGold = Color(0xFFFBBF24),
  ),
  SUNSET_TILE(
    displayName = "Amber",
    bgColor = Color(0xFF2E1065),
    frameColor = Color(0xFF4C1D95),
    tileColor = Color(0xFFFDE68A),
    lockedColor = Color(0xFF4ADE80),
    p1Color = Color(0xFF2DD4BF),
    p2Color = Color(0xFFFB923C),
    accentGold = Color(0xFFFDE047),
  ),
}

data class SlidePuzzleSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: SlidePuzzleVariant = SlidePuzzleVariant.SPEED_SOLVE,
  val gridSize: SlideGridSize = SlideGridSize.MINI_3X3,
  val paletteId: SlidePuzzlePaletteId = SlidePuzzlePaletteId.WOODEN_NOOK,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3,
  val rushTimeSec: Int = 90,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class SlidePuzzleStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalPuzzlesSolved: Int = 0,
)
