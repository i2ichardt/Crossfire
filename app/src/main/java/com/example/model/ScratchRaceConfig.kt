package com.example.model

import androidx.compose.ui.graphics.Color

enum class ScratchPaletteId(
  val displayName: String,
  val bgColor: Color,
  val cardColor: Color,
  val foilLight: Color,
  val foilDark: Color,
  val accentGold: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  FOIL_VAULT(
    displayName = "Silver Foil",
    bgColor = Color(0xFF0E1322),
    cardColor = Color(0xFF1A2238),
    foilLight = Color(0xFFE2E8F0),
    foilDark = Color(0xFF94A3B8),
    accentGold = Color(0xFFFACC15),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF43F5E),
  ),
  EMERALD_MINT(
    displayName = "Emerald Foil",
    bgColor = Color(0xFF071A14),
    cardColor = Color(0xFF103227),
    foilLight = Color(0xFFA7F3D0),
    foilDark = Color(0xFF34D399),
    accentGold = Color(0xFFFDE047),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
  ),
  CRIMSON_RUBY(
    displayName = "Ruby Foil",
    bgColor = Color(0xFF1F0A14),
    cardColor = Color(0xFF381324),
    foilLight = Color(0xFFFECDD3),
    foilDark = Color(0xFFFB7185),
    accentGold = Color(0xFFFBBF24),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFF60A5FA),
  ),
  ROYAL_GOLD(
    displayName = "Gold Bullion",
    bgColor = Color(0xFF161005),
    cardColor = Color(0xFF2B200B),
    foilLight = Color(0xFFFEF08A),
    foilDark = Color(0xFFD97706),
    accentGold = Color(0xFF38BDF8),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF43F5E),
  ),
}

enum class ScratchDeckTheme(
  val displayName: String,
  val subtitle: String,
) {
  GEM_VAULT("Gem Vault", "Match 3 matching arcade gems & crowns"),
  COSMIC_STARS("Cosmic Stars", "Match 3 rockets, planets & comets"),
  RETRO_BADGE("Retro Badges", "Match 3 shields, bolts & trophies"),
}

data class ScratchRaceSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val deckTheme: ScratchDeckTheme = ScratchDeckTheme.GEM_VAULT,
  val paletteId: ScratchPaletteId = ScratchPaletteId.FOIL_VAULT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetWinners: Int = 1, // First to 1, 3, or 5 winning tickets
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class ScratchRaceStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalTicketsScratched: Int = 0,
)
