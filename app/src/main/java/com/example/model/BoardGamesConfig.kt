package com.example.model

import androidx.compose.ui.graphics.Color

enum class BoardPaletteId(
  val displayName: String,
  val bgColor: Color,
  val boardColor: Color,
  val cellAltColor: Color,
  val lineColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  ARCADE_CLASSIC(
    displayName = "Classic",
    bgColor = Color(0xFF0B1020),
    boardColor = Color(0xFF162447),
    cellAltColor = Color(0xFF1F3363),
    lineColor = Color(0xFF38BDF8),
    p1Color = Color(0xFFEF4444),
    p2Color = Color(0xFFFACC15),
  ),
  NEON_TABLE(
    displayName = "Neon",
    bgColor = Color(0xFF090C14),
    boardColor = Color(0xFF141B2D),
    cellAltColor = Color(0xFF1E293B),
    lineColor = Color(0xFF94A3B8),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2E88),
  ),
  WALNUT_CLUB(
    displayName = "Walnut",
    bgColor = Color(0xFF1B120C),
    boardColor = Color(0xFF3B2416),
    cellAltColor = Color(0xFF6B442A),
    lineColor = Color(0xFFE2C799),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF59E0B),
  ),
  EMERALD_LOUNGE(
    displayName = "Lounge",
    bgColor = Color(0xFF071A12),
    boardColor = Color(0xFF0F3524),
    cellAltColor = Color(0xFF184D35),
    lineColor = Color(0xFFA7F3D0),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
  ),
}

enum class TicTacToeVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC("Classic 3×3", "Traditional 3-in-a-row · Best of rounds"),
  BOLT_THREE("Bolt-3 Infinite", "Max 3 marks per player — oldest mark vanishes, zero draws!"),
}

enum class DotsGridSize(
  val displayName: String,
  val boxes: Int,
) {
  SMALL_3X3("3×3 Quick", 3),
  CLASSIC_4X4("4×4 Classic", 4),
  LARGE_5X5("5×5 Marathon", 5),
}

data class BoardGameSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val paletteId: BoardPaletteId = BoardPaletteId.ARCADE_CLASSIC,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3,
  val tttVariant: TicTacToeVariant = TicTacToeVariant.CLASSIC,
  val dotsGridSize: DotsGridSize = DotsGridSize.CLASSIC_4X4,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class BoardGameStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
)

data class DotLinkSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val paletteId: BoardPaletteId = BoardPaletteId.NEON_TABLE,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetScore: Int = 250, // 150, 250, 400
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class DotLinkStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestChain: Int = 0,
)

