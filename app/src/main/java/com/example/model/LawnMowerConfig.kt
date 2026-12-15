package com.example.model

import androidx.compose.ui.graphics.Color

enum class LawnMowerVariant(
  val displayName: String,
  val subtitle: String,
) {
  COMPETITIVE_TURF(
    displayName = "Competitive",
    subtitle = "Shared yard showdown! First to 51% clinches immediately, or highest % at time-up wins!",
  ),
  COOP_YARD_BLITZ(
    displayName = "Co-Op Blitz",
    subtitle = "Team up to mow the whole yard (96%+) before the set time limit expires!",
  ),
}

enum class LawnYardLayout(
  val displayName: String,
  val subtitle: String,
) {
  SUBURBAN_LAWN("Backyard", "Flowerbeds, birdbath & stepping stones"),
  GARDEN_ESTATE("Estate Maze", "Hedge dividers, stone patios & tight lanes"),
  OPEN_MEADOW("Open Meadow", "Wide fast turf with scattered shade trees"),
}

enum class LawnMowerPaletteId(
  val displayName: String,
  val bgColor: Color,
  val tallGrass: Color,
  val tallGrassAlt: Color,
  val mowedP1: Color,
  val mowedP2: Color,
  val mowedCoopLight: Color,
  val mowedCoopDark: Color,
  val obstacleColor: Color,
  val p1Mower: Color,
  val p2Mower: Color,
  val accentGold: Color,
) {
  SUNNY_SUBURB(
    displayName = "Suburb",
    bgColor = Color(0xFF0A2E1A),
    tallGrass = Color(0xFF14532D),
    tallGrassAlt = Color(0xFF166534),
    mowedP1 = Color(0xFF38BDF8),
    mowedP2 = Color(0xFFFB7185),
    mowedCoopLight = Color(0xFF4ADE80),
    mowedCoopDark = Color(0xFF22C55E),
    obstacleColor = Color(0xFF94A3B8),
    p1Mower = Color(0xFF0EA5E9),
    p2Mower = Color(0xFFE11D48),
    accentGold = Color(0xFFFACC15),
  ),
  GOLF_FAIRWAY(
    displayName = "Fairway",
    bgColor = Color(0xFF062C22),
    tallGrass = Color(0xFF065F46),
    tallGrassAlt = Color(0xFF047857),
    mowedP1 = Color(0xFF2DD4BF),
    mowedP2 = Color(0xFFFBBF24),
    mowedCoopLight = Color(0xFF34D399),
    mowedCoopDark = Color(0xFF10B981),
    obstacleColor = Color(0xFFD6D3D1),
    p1Mower = Color(0xFF14B8A6),
    p2Mower = Color(0xFFF59E0B),
    accentGold = Color(0xFFFEF08A),
  ),
  AUTUMN_PARK(
    displayName = "Autumn",
    bgColor = Color(0xFF27180B),
    tallGrass = Color(0xFF3F6212),
    tallGrassAlt = Color(0xFF4D7C0F),
    mowedP1 = Color(0xFF60A5FA),
    mowedP2 = Color(0xFFF97316),
    mowedCoopLight = Color(0xFFA3E635),
    mowedCoopDark = Color(0xFF84CC16),
    obstacleColor = Color(0xFF78716C),
    p1Mower = Color(0xFF3B82F6),
    p2Mower = Color(0xFFEA580C),
    accentGold = Color(0xFFFDE047),
  ),
  NIGHT_TURF(
    displayName = "Night Turf",
    bgColor = Color(0xFF090F1E),
    tallGrass = Color(0xFF11352F),
    tallGrassAlt = Color(0xFF15433B),
    mowedP1 = Color(0xFF22D3EE),
    mowedP2 = Color(0xFFE879F9),
    mowedCoopLight = Color(0xFF2DD4BF),
    mowedCoopDark = Color(0xFF0D9488),
    obstacleColor = Color(0xFF475569),
    p1Mower = Color(0xFF06B6D4),
    p2Mower = Color(0xFFD946EF),
    accentGold = Color(0xFFFACC15),
  ),
}

data class LawnMowerSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: LawnMowerVariant = LawnMowerVariant.COMPETITIVE_TURF,
  val layout: LawnYardLayout = LawnYardLayout.SUBURBAN_LAWN,
  val timeLimitSec: Int = 60,
  val paletteId: LawnMowerPaletteId = LawnMowerPaletteId.SUNNY_SUBURB,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class LawnMowerStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val coopClears: Int = 0,
  val totalMatches: Int = 0,
  val bestCoveragePct: Int = 0,
)
