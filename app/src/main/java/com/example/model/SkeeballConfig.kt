package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.textures.PbrMaterialKind

enum class SkeeballVariant(
  val displayName: String,
  val subtitle: String,
) {
  FULL_SCREEN_FLIP(
    displayName = "Full-Screen Flip",
    subtitle = "Each player gets the full boardwalk lane in 3-ball volleys — flips 180° to face your rival!",
  ),
  SPLIT_RACE(
    displayName = "Split-Lane Race",
    subtitle = "Head-to-head twin boardwalk ramps! Both players roll simultaneously on opposite ends.",
  ),
}

enum class SkeeballFormat(
  val displayName: String,
  val ballsPerPlayer: Int,
  val isTimedBlitz: Boolean,
  val timeLimitSec: Int,
) {
  CLASSIC_9("9 Balls", 9, false, 0),
  MARATHON_12("12 Balls", 12, false, 0),
  BLITZ_45S("45s Blitz", 999, true, 45),
}

enum class SkeeballPaletteId(
  val displayName: String,
  val materialKind: PbrMaterialKind,
  val venueBg: Color,
  val laneWood: Color,
  val lanePlankAlt: Color,
  val targetBoard: Color,
  val ringBorder: Color,
  val jackpotGold: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  BOARDWALK_CLASSIC(
    displayName = "Boardwalk",
    materialKind = PbrMaterialKind.WOOD,
    venueBg = Color(0xFF1F120A),
    laneWood = Color(0xFFD49A5A),
    lanePlankAlt = Color(0xFFC08342),
    targetBoard = Color(0xFF7F1D1D),
    ringBorder = Color(0xFFFDF2D0),
    jackpotGold = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFF4D6D),
  ),
  NEON_MIDWAY(
    displayName = "Neon Arcade",
    materialKind = PbrMaterialKind.METAL,
    venueBg = Color(0xFF090D1A),
    laneWood = Color(0xFF172554),
    lanePlankAlt = Color(0xFF1E3A8A),
    targetBoard = Color(0xFF0F172A),
    ringBorder = Color(0xFF38BDF8),
    jackpotGold = Color(0xFFFDE047),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFE879F9),
  ),
  PIER_SUNSET(
    displayName = "Pier Sunset",
    materialKind = PbrMaterialKind.WOOD,
    venueBg = Color(0xFF271525),
    laneWood = Color(0xFFE2B07E),
    lanePlankAlt = Color(0xFFCF9862),
    targetBoard = Color(0xFF134E4A),
    ringBorder = Color(0xFFFDE68A),
    jackpotGold = Color(0xFFFB923C),
    p1Color = Color(0xFF2DD4BF),
    p2Color = Color(0xFFF43F5E),
  ),
  ROYAL_BAIZE(
    displayName = "Royal Club",
    materialKind = PbrMaterialKind.FELT,
    venueBg = Color(0xFF0B1F16),
    laneWood = Color(0xFF9A6B3F),
    lanePlankAlt = Color(0xFF845830),
    targetBoard = Color(0xFF065F46),
    ringBorder = Color(0xFFFBBF24),
    jackpotGold = Color(0xFFFEF08A),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFF87171),
  ),
}

data class SkeeballSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: SkeeballVariant = SkeeballVariant.FULL_SCREEN_FLIP,
  val format: SkeeballFormat = SkeeballFormat.CLASSIC_9,
  val paletteId: SkeeballPaletteId = SkeeballPaletteId.BOARDWALK_CLASSIC,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class SkeeballStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val highScore: Int = 0,
  val totalHundredPockets: Int = 0,
)
