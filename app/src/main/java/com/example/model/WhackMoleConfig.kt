package com.example.model

import androidx.compose.ui.graphics.Color

enum class WhackVariant(
  val displayName: String,
  val subtitle: String,
) {
  COMPETITIVE_DUEL(
    displayName = "Competitive",
    subtitle = "Head-to-head twin 3×3 mole cabinets on identical waves! Chain combos, smash Golden & Helmet moles, dodge Bombs!",
  ),
  COOP_TEAM(
    displayName = "Co-Op Team",
    subtitle = "Shared 12-hole mega board! Team up to hit the Target Score & double-team armored Boss Moles before time runs out!",
  ),
}

enum class WhackTimerOption(
  val displayName: String,
  val seconds: Int,
) {
  BLITZ_45("45s Blitz", 45),
  ARCADE_60("60s Classic", 60),
  MARATHON_90("90s Frenzy", 90),
}

enum class WhackCoopGoal(
  val displayName: String,
  val targetScore: Int,
) {
  GOAL_450("450 Pts", 450),
  GOAL_750("750 Pts", 750),
  GOAL_1100("1100 Pts", 1100),
}

enum class WhackSpeedTier(
  val displayName: String,
  val speedMult: Float,
) {
  CHILL("Chill", 0.80f),
  ARCADE("Arcade", 1.00f),
  FRENZY("Frenzy", 1.28f),
}

enum class WhackPaletteId(
  val displayName: String,
  val bgTop: Color,
  val bgBot: Color,
  val turfTop: Color,
  val turfBot: Color,
  val holeRim: Color,
  val holeDark: Color,
  val moleFur: Color,
  val p1Color: Color,
  val p2Color: Color,
  val accentGold: Color,
) {
  CARNIVAL_MEADOW(
    displayName = "Carnival",
    bgTop = Color(0xFF143A1F),
    bgBot = Color(0xFF0A1D10),
    turfTop = Color(0xFF22C55E),
    turfBot = Color(0xFF15803D),
    holeRim = Color(0xFF78350F),
    holeDark = Color(0xFF1C0D05),
    moleFur = Color(0xFF92400E),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
    accentGold = Color(0xFFFACC15),
  ),
  NEON_ARCADE(
    displayName = "Neon",
    bgTop = Color(0xFF10132E),
    bgBot = Color(0xFF060714),
    turfTop = Color(0xFF1E1B4B),
    turfBot = Color(0xFF0F172A),
    holeRim = Color(0xFF38BDF8),
    holeDark = Color(0xFF020617),
    moleFur = Color(0xFFA855F7),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFE879F9),
    accentGold = Color(0xFFFDE047),
  ),
  SUNSET_GARDEN(
    displayName = "Sunset",
    bgTop = Color(0xFF3B1522),
    bgBot = Color(0xFF1B0910),
    turfTop = Color(0xFFD97706),
    turfBot = Color(0xFF92400E),
    holeRim = Color(0xFF451A03),
    holeDark = Color(0xFF180802),
    moleFur = Color(0xFFB45309),
    p1Color = Color(0xFF2DD4BF),
    p2Color = Color(0xFFF472B6),
    accentGold = Color(0xFFFDE047),
  ),
  RETRO_WOOD(
    displayName = "Boardwalk",
    bgTop = Color(0xFF2E1A0E),
    bgBot = Color(0xFF170C06),
    turfTop = Color(0xFF854D0E),
    turfBot = Color(0xFF5C3409),
    holeRim = Color(0xFFF59E0B),
    holeDark = Color(0xFF1A0F05),
    moleFur = Color(0xFF78350F),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFFB7185),
    accentGold = Color(0xFFFBBF24),
  ),
}

data class WhackMoleSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: WhackVariant = WhackVariant.COMPETITIVE_DUEL,
  val timerOption: WhackTimerOption = WhackTimerOption.ARCADE_60,
  val coopGoal: WhackCoopGoal = WhackCoopGoal.GOAL_750,
  val speedTier: WhackSpeedTier = WhackSpeedTier.ARCADE,
  val paletteId: WhackPaletteId = WhackPaletteId.CARNIVAL_MEADOW,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class WhackMoleStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val coopClears: Int = 0,
  val highScore: Int = 0,
  val totalWhacks: Int = 0,
  val totalMatches: Int = 0,
)
