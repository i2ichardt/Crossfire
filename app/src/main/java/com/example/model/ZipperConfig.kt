package com.example.model

import androidx.compose.ui.graphics.Color

enum class ZipperVariant(
  val displayName: String,
  val subtitle: String,
) {
  SYNCHRONIZED_WAVES(
    "Matched Waves",
    "Zippers spawn simultaneously at the exact same location and order on both sides — unzip the most before time runs out!",
  ),
  SHARED_QUEUE(
    "Identical Queue",
    "Both players race through the exact same ordered sequence of zipper spots — finish one to spawn the next!",
  ),
}

enum class ZipperPaletteId(
  val displayName: String,
  val fabricDark: Color,
  val fabricLight: Color,
  val underFabric: Color,
  val teethMetal: Color,
  val pullTabGold: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  DENIM_GOLD(
    displayName = "Denim Gold",
    fabricDark = Color(0xFF0F172A),
    fabricLight = Color(0xFF1E3A5F),
    underFabric = Color(0xFF38BDF8),
    teethMetal = Color(0xFFE2E8F0),
    pullTabGold = Color(0xFFFACC15),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
  ),
  NEON_TECHWEAR(
    displayName = "Techwear",
    fabricDark = Color(0xFF090D16),
    fabricLight = Color(0xFF18181B),
    underFabric = Color(0xFFA855F7),
    teethMetal = Color(0xFF94A3B8),
    pullTabGold = Color(0xFF34D399),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
  ),
  CRIMSON_JACKET(
    displayName = "Varsity",
    fabricDark = Color(0xFF450A0A),
    fabricLight = Color(0xFF7F1D1D),
    underFabric = Color(0xFFFDE047),
    teethMetal = Color(0xFFF8FAFC),
    pullTabGold = Color(0xFFFBBF24),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF97316),
  ),
  OLIVE_CANVAS(
    displayName = "Field Parka",
    fabricDark = Color(0xFF1A2E05),
    fabricLight = Color(0xFF365314),
    underFabric = Color(0xFFFDBA74),
    teethMetal = Color(0xFFD6D3D1),
    pullTabGold = Color(0xFFFB923C),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFFFB7185),
  ),
}

data class ZipperSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: ZipperVariant = ZipperVariant.SYNCHRONIZED_WAVES,
  val paletteId: ZipperPaletteId = ZipperPaletteId.DENIM_GOLD,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val roundTimeSec: Int = 45,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class ZipperStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalUnzipped: Int = 0,
)
