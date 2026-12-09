package com.example.model

import androidx.compose.ui.graphics.Color

enum class DerbyPaletteId(
  val displayName: String,
  val turfDark: Color,
  val trackDirt: Color,
  val railWood: Color,
  val p1Color: Color,
  val p2Color: Color,
  val goldColor: Color,
) {
  CHURCHILL_TURF(
    displayName = "Classic Turf",
    turfDark = Color(0xFF064E3B),
    trackDirt = Color(0xFF78350F),
    railWood = Color(0xFFF8FAFC),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
    goldColor = Color(0xFFFACC15),
  ),
  SUNSET_DOWNS(
    displayName = "Sunset Dirt",
    turfDark = Color(0xFF451A03),
    trackDirt = Color(0xFF92400E),
    railWood = Color(0xFFFDE68A),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF97316),
    goldColor = Color(0xFFFDE047),
  ),
  NIGHT_GRANDSTAND(
    displayName = "Night Lights",
    turfDark = Color(0xFF0F172A),
    trackDirt = Color(0xFF334155),
    railWood = Color(0xFFE2E8F0),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFA78BFA),
    goldColor = Color(0xFFFBBF24),
  ),
  ROYAL_ASCOT(
    displayName = "Royal Meadow",
    turfDark = Color(0xFF1E1B4B),
    trackDirt = Color(0xFF065F46),
    railWood = Color(0xFFF1F5F9),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFFF472B6),
    goldColor = Color(0xFFFEF08A),
  ),
}

data class DerbySettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val paletteId: DerbyPaletteId = DerbyPaletteId.CHURCHILL_TURF,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val studyTimeSec: Int = 15,
  val betTimeSec: Int = 12,
  val targetRaces: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class DerbyStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestBankroll: Int = 0,
)
