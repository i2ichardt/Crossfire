package com.example.model

import androidx.compose.ui.graphics.Color

enum class FruitSliceVariant(
  val displayName: String,
  val subtitle: String,
) {
  SPLIT_DOJO(
    "Split Dojo",
    "Synchronized fruit tosses on each player's dojo! Out-combo your rival while dodging black bombs.",
  ),
  SHARED_CLASH(
    "Shared Board",
    "One shared wooden dojo! Steal fruits & rare golden starfruits before your opponent slashes them!",
  ),
}

enum class FruitSliceWinRule(
  val displayName: String,
  val subtitle: String,
) {
  TIMED_RUSH("Timed Duel", "Highest slice score when the dojo clock hits zero wins! Bombs deduct 10 pts."),
  THREE_STRIKES("3-Life Survival", "Miss 3 fruits or slice a bomb to lose a life — survive or outscore to win!"),
}

enum class FruitSlicePaletteId(
  val displayName: String,
  val woodDark: Color,
  val woodPlank: Color,
  val seamColor: Color,
  val p1Blade: Color,
  val p2Blade: Color,
  val goldAccent: Color,
) {
  BAMBOO_DOJO(
    displayName = "Bamboo Dojo",
    woodDark = Color(0xFF2B1810),
    woodPlank = Color(0xFF4A2C1D),
    seamColor = Color(0xFF1F100A),
    p1Blade = Color(0xFF22D3EE),
    p2Blade = Color(0xFFFB7185),
    goldAccent = Color(0xFFFACC15),
  ),
  CHERRY_BLOSSOM(
    displayName = "Sakura Night",
    woodDark = Color(0xFF1E1B4B),
    woodPlank = Color(0xFF312E81),
    seamColor = Color(0xFF0F172A),
    p1Blade = Color(0xFF34D399),
    p2Blade = Color(0xFFF472B6),
    goldAccent = Color(0xFFFDE047),
  ),
  MIDNIGHT_STEEL(
    displayName = "Obsidian",
    woodDark = Color(0xFF090D16),
    woodPlank = Color(0xFF1E293B),
    seamColor = Color(0xFF020617),
    p1Blade = Color(0xFF38BDF8),
    p2Blade = Color(0xFFA78BFA),
    goldAccent = Color(0xFFFBBF24),
  ),
  TROPICAL_SUNSET(
    displayName = "Tiki Teak",
    woodDark = Color(0xFF431407),
    woodPlank = Color(0xFF7C2D12),
    seamColor = Color(0xFF270D04),
    p1Blade = Color(0xFF4ADE80),
    p2Blade = Color(0xFFFB923C),
    goldAccent = Color(0xFFFEF08A),
  ),
}

data class FruitSliceSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: FruitSliceVariant = FruitSliceVariant.SPLIT_DOJO,
  val winRule: FruitSliceWinRule = FruitSliceWinRule.TIMED_RUSH,
  val paletteId: FruitSlicePaletteId = FruitSlicePaletteId.BAMBOO_DOJO,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val roundTimeSec: Int = 45,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FruitSliceStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val highScore: Int = 0,
)
