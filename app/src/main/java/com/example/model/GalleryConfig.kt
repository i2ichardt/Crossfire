package com.example.model

import androidx.compose.ui.graphics.Color

enum class GalleryWinRule(
  val displayName: String,
  val subtitle: String,
) {
  TIMED("Timed Rush", "Highest score when the gallery clock hits 0 wins!"),
  SHOT_LIMIT("Shot Limit", "Pure accuracy! Highest score after each player fires all shots wins."),
}

enum class GalleryControlMode(
  val displayName: String,
  val subtitle: String,
) {
  TAP_AIM(
    "Tap & Aim",
    "Tap targets directly (or use the Aim Pad in Shared Range) for instant hits!",
  ),
  FIXED_CANNON(
    "Fixed Gun",
    "Stationary straight-shooting gun! Time your shots with the button as targets cross your line of fire.",
  ),
}

enum class GalleryVariant(
  val displayName: String,
  val subtitle: String,
) {
  CARNIVAL_DUCKS(
    "Carnival Alley",
    "Synchronized red-and-white midway shelves with moving ducks, bullseyes, golden stars & bomb cards!",
  ),
  WESTERN_SALOON(
    "Wild West",
    "Frontier timber range! Shatter glass bottles, sheriff badges & bonus bells while avoiding TNT crates!",
  ),
  SHARED_SHOWDOWN(
    "Shared Range",
    "Both shooters aim at one shared center gallery — steal 500-pt golden targets before your rival!",
  ),
}

enum class GalleryPaletteId(
  val displayName: String,
  val backdropTop: Color,
  val backdropBot: Color,
  val shelfWood: Color,
  val curtainColor: Color,
  val bullseyeRed: Color,
  val p1Color: Color,
  val p2Color: Color,
  val goldColor: Color,
) {
  CARNIVAL_MIDWAY(
    displayName = "Carnival",
    backdropTop = Color(0xFF1E1B4B),
    backdropBot = Color(0xFF31102F),
    shelfWood = Color(0xFF78350F),
    curtainColor = Color(0xFFDC2626),
    bullseyeRed = Color(0xFFEF4444),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
    goldColor = Color(0xFFFACC15),
  ),
  WESTERN_SALOON(
    displayName = "Western",
    backdropTop = Color(0xFF451A03),
    backdropBot = Color(0xFF1C100B),
    shelfWood = Color(0xFF92400E),
    curtainColor = Color(0xFFB45309),
    bullseyeRed = Color(0xFFE11D48),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF97316),
    goldColor = Color(0xFFFDE047),
  ),
  NEON_FAIRGROUND(
    displayName = "Neon Fair",
    backdropTop = Color(0xFF090D16),
    backdropBot = Color(0xFF1E1B4B),
    shelfWood = Color(0xFF334155),
    curtainColor = Color(0xFF7C3AED),
    bullseyeRed = Color(0xFFFF2A85),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFA78BFA),
    goldColor = Color(0xFFFBBF24),
  ),
  MOONLIGHT_RANCH(
    displayName = "Moonlight",
    backdropTop = Color(0xFF062C43),
    backdropBot = Color(0xFF0F172A),
    shelfWood = Color(0xFF475569),
    curtainColor = Color(0xFF0284C7),
    bullseyeRed = Color(0xFFF43F5E),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFFF472B6),
    goldColor = Color(0xFFFEF08A),
  ),
}

data class GallerySettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val winRule: GalleryWinRule = GalleryWinRule.TIMED,
  val variant: GalleryVariant = GalleryVariant.CARNIVAL_DUCKS,
  val controlMode: GalleryControlMode = GalleryControlMode.TAP_AIM,
  val paletteId: GalleryPaletteId = GalleryPaletteId.CARNIVAL_MIDWAY,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val roundTimeSec: Int = 45,
  val maxShots: Int = 20,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class GalleryStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val highScore: Int = 0,
)
