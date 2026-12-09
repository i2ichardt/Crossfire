package com.example.model

import androidx.compose.ui.graphics.Color

enum class MinesweeperVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_RACE(
    "Mine Race",
    "Identical boards! Stepping on a mine freezes you for 2.5s — first to clear all safe tiles wins!",
  ),
  SUDDEN_DETONATE(
    "Sudden Boom",
    "True classic Minesweeper stakes! Hit a single mine and your rival immediately takes the round.",
  ),
  FLAG_BLITZ(
    "Score Blitz",
    "Earn points for floods, clean flags & first-clear bonuses; mine hits penalize score & freeze briefly.",
  ),
}

enum class MinesweeperGridSize(
  val displayName: String,
  val cols: Int,
  val rows: Int,
  val mineCount: Int,
) {
  COMPACT_8X8("8×8 (10 Mines)", 8, 8, 10),
  CLASSIC_10X10("10×10 (16 Mines)", 10, 10, 16),
  PRO_12X10("12×10 (22 Mines)", 12, 10, 22),
}

enum class MinesweeperPaletteId(
  val displayName: String,
  val bgColor: Color,
  val hiddenTile: Color,
  val revealedTile: Color,
  val mineColor: Color,
  val flagColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  RETRO_WINDOWS(
    displayName = "Classic Slate",
    bgColor = Color(0xFF0F172A),
    hiddenTile = Color(0xFF475569),
    revealedTile = Color(0xFF1E293B),
    mineColor = Color(0xFFEF4444),
    flagColor = Color(0xFFFACC15),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF43F5E),
  ),
  TACTICAL_NEON(
    displayName = "Cyber Grid",
    bgColor = Color(0xFF060A14),
    hiddenTile = Color(0xFF1E293B),
    revealedTile = Color(0xFF0B1120),
    mineColor = Color(0xFFFF2A85),
    flagColor = Color(0xFF4ADE80),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB923C),
  ),
  EMERALD_BUNKER(
    displayName = "Bunker",
    bgColor = Color(0xFF052E16),
    hiddenTile = Color(0xFF065F46),
    revealedTile = Color(0xFF022C22),
    mineColor = Color(0xFFF43F5E),
    flagColor = Color(0xFFFDE047),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFBBF24),
  ),
  VOLCANO_INTEL(
    displayName = "Obsidian",
    bgColor = Color(0xFF18181B),
    hiddenTile = Color(0xFF3F3F46),
    revealedTile = Color(0xFF27272A),
    mineColor = Color(0xFFFB7185),
    flagColor = Color(0xFF38BDF8),
    p1Color = Color(0xFFFBBF24),
    p2Color = Color(0xFFA78BFA),
  ),
}

data class MinesweeperSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: MinesweeperVariant = MinesweeperVariant.CLASSIC_RACE,
  val gridSize: MinesweeperGridSize = MinesweeperGridSize.CLASSIC_10X10,
  val paletteId: MinesweeperPaletteId = MinesweeperPaletteId.RETRO_WINDOWS,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class MinesweeperStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalBoardsCleared: Int = 0,
)
