package com.example.model

import androidx.compose.ui.graphics.Color

enum class HarvestVariant(
  val displayName: String,
  val subtitle: String,
) {
  SEASON_QUOTAS(
    "Season Quotas",
    "Fulfill 3 escalating harvest quotas before the clock runs out! Plant & harvest together while keeping plots watered.",
  ),
  HARVEST_RUSH(
    "Harvest Rush",
    "Timed co-op farming! Every quota cleared scores big points and launches a fresh high-value harvest goal.",
  ),
}

enum class HarvestPaletteId(
  val displayName: String,
  val skyBg: Color,
  val soilDry: Color,
  val soilWet: Color,
  val p1Accent: Color,
  val p2Accent: Color,
  val sunGold: Color,
) {
  SUNNY_MEADOW(
    displayName = "Meadow",
    skyBg = Color(0xFF14331B),
    soilDry = Color(0xFF78350F),
    soilWet = Color(0xFF451A03),
    p1Accent = Color(0xFF4ADE80),
    p2Accent = Color(0xFF38BDF8),
    sunGold = Color(0xFFFACC15),
  ),
  AUTUMN_ACRES(
    displayName = "Autumn",
    skyBg = Color(0xFF2D160B),
    soilDry = Color(0xFF92400E),
    soilWet = Color(0xFF522306),
    p1Accent = Color(0xFFFB923C),
    p2Accent = Color(0xFF2DD4BF),
    sunGold = Color(0xFFFDE047),
  ),
  VALLEY_DAWN(
    displayName = "Valley",
    skyBg = Color(0xFF0F2933),
    soilDry = Color(0xFF6B4226),
    soilWet = Color(0xFF3E2412),
    p1Accent = Color(0xFF34D399),
    p2Accent = Color(0xFFF472B6),
    sunGold = Color(0xFFFBBF24),
  ),
  MOONLIGHT_FARM(
    displayName = "Moonlit",
    skyBg = Color(0xFF111827),
    soilDry = Color(0xFF475569),
    soilWet = Color(0xFF1E293B),
    p1Accent = Color(0xFFA7F3D0),
    p2Accent = Color(0xFF7DD3FC),
    sunGold = Color(0xFFFEF08A),
  ),
}

data class HarvestSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: HarvestVariant = HarvestVariant.SEASON_QUOTAS,
  val paletteId: HarvestPaletteId = HarvestPaletteId.SUNNY_MEADOW,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val seasonTimeSec: Int = 120,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class HarvestStats(
  val quotasCleared: Int = 0,
  val totalCropsHarvested: Int = 0,
  val highScore: Int = 0,
  val totalMatches: Int = 0,
)
