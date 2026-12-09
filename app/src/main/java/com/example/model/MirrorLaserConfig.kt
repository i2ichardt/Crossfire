package com.example.model

import androidx.compose.ui.graphics.Color

enum class MirrorLaserVariant(
  val displayName: String,
  val subtitle: String,
) {
  OPTIC_SPRINT(
    "Optic Sprint",
    "Identical mirror grids! Tap mirrors to rotate 45° and guide your laser beam into the crystal goal first.",
  ),
  PHOTON_RUSH(
    "Photon Rush",
    "Timed optical blitz! Every laser connected to the goal scores +100 pts and immediately deals a new mirror puzzle.",
  ),
}

enum class MirrorGridSize(
  val displayName: String,
  val dim: Int,
) {
  LAB_5X5("5×5 Lab", 5),
  PRISM_6X6("6×6 Prism", 6),
}

enum class MirrorLaserPaletteId(
  val displayName: String,
  val bgTop: Color,
  val bgBot: Color,
  val cellTile: Color,
  val wallColor: Color,
  val mirrorGlass: Color,
  val p1Beam: Color,
  val p2Beam: Color,
  val goalGold: Color,
) {
  NEON_OPTICS(
    displayName = "Optic Cyan",
    bgTop = Color(0xFF07111E),
    bgBot = Color(0xFF0F223A),
    cellTile = Color(0xFF162C47),
    wallColor = Color(0xFF475569),
    mirrorGlass = Color(0xFFE2E8F0),
    p1Beam = Color(0xFF22D3EE),
    p2Beam = Color(0xFFFB7185),
    goalGold = Color(0xFFFACC15),
  ),
  RUBY_REACTOR(
    displayName = "Reactor",
    bgTop = Color(0xFF1A0710),
    bgBot = Color(0xFF310D1D),
    cellTile = Color(0xFF42152B),
    wallColor = Color(0xFF57534E),
    mirrorGlass = Color(0xFFF8FAFC),
    p1Beam = Color(0xFF38BDF8),
    p2Beam = Color(0xFFF97316),
    goalGold = Color(0xFFFDE047),
  ),
  CYBER_PRISM(
    displayName = "Prism",
    bgTop = Color(0xFF0D091D),
    bgBot = Color(0xFF1E1442),
    cellTile = Color(0xFF291D54),
    wallColor = Color(0xFF4C1D95),
    mirrorGlass = Color(0xFFE0E7FF),
    p1Beam = Color(0xFF34D399),
    p2Beam = Color(0xFFF472B6),
    goalGold = Color(0xFFFBBF24),
  ),
  GOLD_SPECTRA(
    displayName = "Spectra",
    bgTop = Color(0xFF0A1914),
    bgBot = Color(0xFF123026),
    cellTile = Color(0xFF1B4335),
    wallColor = Color(0xFF3F6212),
    mirrorGlass = Color(0xFFF1F5F9),
    p1Beam = Color(0xFF4ADE80),
    p2Beam = Color(0xFFFB7185),
    goalGold = Color(0xFFFEF08A),
  ),
}

data class MirrorLaserSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: MirrorLaserVariant = MirrorLaserVariant.OPTIC_SPRINT,
  val gridSize: MirrorGridSize = MirrorGridSize.LAB_5X5,
  val paletteId: MirrorLaserPaletteId = MirrorLaserPaletteId.NEON_OPTICS,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3,
  val rushTimeSec: Int = 75,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class MirrorLaserStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalBeamsSolved: Int = 0,
)
