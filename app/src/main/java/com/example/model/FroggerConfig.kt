package com.example.model

import androidx.compose.ui.graphics.Color

enum class FroggerVariant(
  val displayName: String,
  val subtitle: String,
) {
  RIVER_AND_ROAD(
    "River & Road",
    "Classic dual-hazard crossing! Ride floating logs over streams and weave through opposite-lane traffic.",
  ),
  TURBO_CROSSING(
    "Turbo Rush",
    "High-speed expressway & swift log currents! Faster lanes for intense head-to-head races.",
  ),
}

enum class FroggerPaletteId(
  val displayName: String,
  val grassBg: Color,
  val roadAsphalt: Color,
  val riverBlue: Color,
  val logWood: Color,
  val p1Frog: Color,
  val p2Frog: Color,
  val padGold: Color,
) {
  CLASSIC_POND(
    displayName = "Classic Pond",
    grassBg = Color(0xFF14532D),
    roadAsphalt = Color(0xFF1E293B),
    riverBlue = Color(0xFF0369A1),
    logWood = Color(0xFF92400E),
    p1Frog = Color(0xFF22D3EE),
    p2Frog = Color(0xFFFB7185),
    padGold = Color(0xFFFACC15),
  ),
  NEON_BAYOU(
    displayName = "Neon Bayou",
    grassBg = Color(0xFF1E1B4B),
    roadAsphalt = Color(0xFF090D16),
    riverBlue = Color(0xFF312E81),
    logWood = Color(0xFF7C3AED),
    p1Frog = Color(0xFF34D399),
    p2Frog = Color(0xFFF472B6),
    padGold = Color(0xFFFDE047),
  ),
  SUNSET_SWAMP(
    displayName = "Sunset Creek",
    grassBg = Color(0xFF3F6212),
    roadAsphalt = Color(0xFF292524),
    riverBlue = Color(0xFF0E7490),
    logWood = Color(0xFFB45309),
    p1Frog = Color(0xFF38BDF8),
    p2Frog = Color(0xFFF97316),
    padGold = Color(0xFFFEF08A),
  ),
  RETRO_8BIT(
    displayName = "Arcade 81",
    grassBg = Color(0xFF064E3B),
    roadAsphalt = Color(0xFF020617),
    riverBlue = Color(0xFF1D4ED8),
    logWood = Color(0xFFA16207),
    p1Frog = Color(0xFF4ADE80),
    p2Frog = Color(0xFFF43F5E),
    padGold = Color(0xFFFBBF24),
  ),
}

data class FroggerSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: FroggerVariant = FroggerVariant.RIVER_AND_ROAD,
  val paletteId: FroggerPaletteId = FroggerPaletteId.CLASSIC_POND,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetFrogs: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FroggerStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalCrossings: Int = 0,
)
