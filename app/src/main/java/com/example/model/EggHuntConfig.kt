package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.textures.PbrMaterialKind

enum class EggHuntVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_HUNT(
    displayName = "Classic Hunt",
    subtitle = "Every hidden egg is +1! Most eggs collected before time runs out wins.",
  ),
  GOLDEN_BLITZ(
    displayName = "Golden Blitz",
    subtitle = "Hidden Golden Eggs count double (+2) plus Carrot Sprint boosts across the meadow!",
  ),
}

enum class EggHuntCount(
  val displayName: String,
  val count: Int,
) {
  QUICK_15("15 Eggs", 15),
  STANDARD_21("21 Eggs", 21),
  GRAND_27("27 Eggs", 27),
}

enum class EggHuntPaletteId(
  val displayName: String,
  val materialKind: PbrMaterialKind,
  val bgTop: Color,
  val bgBot: Color,
  val meadowTint: Color,
  val bushColor: Color,
  val goldAccent: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  SPRING_MEADOW(
    displayName = "Spring Meadow",
    materialKind = PbrMaterialKind.TURF,
    bgTop = Color(0xFF064E3B),
    bgBot = Color(0xFF022C22),
    meadowTint = Color(0xFF15803D),
    bushColor = Color(0xFF166534),
    goldAccent = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF472B6),
  ),
  STONE_COURTYARD(
    displayName = "Garden Patio",
    materialKind = PbrMaterialKind.STONE,
    bgTop = Color(0xFF1E293B),
    bgBot = Color(0xFF0F172A),
    meadowTint = Color(0xFF475569),
    bushColor = Color(0xFF15803D),
    goldAccent = Color(0xFFFBBF24),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
  ),
  WOODLAND_GROVE(
    displayName = "Woodland Grove",
    materialKind = PbrMaterialKind.WOOD,
    bgTop = Color(0xFF3F2312),
    bgBot = Color(0xFF1C0F07),
    meadowTint = Color(0xFF654321),
    bushColor = Color(0xFF14532D),
    goldAccent = Color(0xFFFDE047),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFF97316),
  ),
  MOONLIT_PARK(
    displayName = "Twilight Park",
    materialKind = PbrMaterialKind.METAL,
    bgTop = Color(0xFF1E1B4B),
    bgBot = Color(0xFF09051A),
    meadowTint = Color(0xFF312E81),
    bushColor = Color(0xFF0F766E),
    goldAccent = Color(0xFFFACC15),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFE879F9),
  ),
}

data class EggHuntSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: EggHuntVariant = EggHuntVariant.CLASSIC_HUNT,
  val eggCount: EggHuntCount = EggHuntCount.STANDARD_21,
  val timeLimitSec: Int = 60,
  val paletteId: EggHuntPaletteId = EggHuntPaletteId.SPRING_MEADOW,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class EggHuntStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalEggsCollected: Int = 0,
  val bestSingleMatchEggs: Int = 0,
)
