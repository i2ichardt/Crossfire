package com.example.model

import androidx.compose.ui.graphics.Color

enum class SnapMatchVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_SNAP("Quick Snap", "Spot the exact matching symbol from 6 cards faster than your rival!"),
  COLOR_TRAP("Color Trap", "Match BOTH the exact symbol AND color while dodging tricky lookalikes!"),
  BLITZ_9("9-Grid Rush", "9-card rotated grid frenzy — scan fast and claim the center image first!"),
}

enum class SnapMatchPaletteId(
  val displayName: String,
  val bgColor: Color,
  val cardBg: Color,
  val centerBg: Color,
  val p1Color: Color,
  val p2Color: Color,
  val accentGold: Color,
) {
  ARCADE_POP(
    displayName = "Arcade Pop",
    bgColor = Color(0xFF0F172A),
    cardBg = Color(0xFF1E293B),
    centerBg = Color(0xFF0B1120),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
    accentGold = Color(0xFFFACC15),
  ),
  CANDY_DECK(
    displayName = "Candy",
    bgColor = Color(0xFF1E102E),
    cardBg = Color(0xFF2E1B4B),
    centerBg = Color(0xFF150A21),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
    accentGold = Color(0xFFFDE047),
  ),
  CASINO_ROYAL(
    displayName = "Felt",
    bgColor = Color(0xFF052E16),
    cardBg = Color(0xFF064E3B),
    centerBg = Color(0xFF022C22),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB923C),
    accentGold = Color(0xFFFBBF24),
  ),
  MONO_SLATE(
    displayName = "Studio",
    bgColor = Color(0xFF18181B),
    cardBg = Color(0xFF27272A),
    centerBg = Color(0xFF09090B),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFFA78BFA),
    accentGold = Color(0xFFFEF08A),
  ),
}

data class SnapMatchSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: SnapMatchVariant = SnapMatchVariant.CLASSIC_SNAP,
  val paletteId: SnapMatchPaletteId = SnapMatchPaletteId.ARCADE_POP,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetPoints: Int = 10,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class SnapMatchStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val fastestSnapMs: Int = 0,
)
