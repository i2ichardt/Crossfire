package com.example.model

import androidx.compose.ui.graphics.Color

enum class FoosKickVariant(
  val displayName: String,
  val subtitle: String,
) {
  DUAL_AXIS(
    "Row + Col",
    "Side-rail Row buttons AND your end's Column buttons both fire pockets — hit either match first!",
  ),
  SIDE_RAIL_ROWS(
    "Left/Right Rods",
    "Classic foosball rails! P1 uses Left rail Row buttons (1–4) vs P2/CPU on Right rail (1–4).",
  ),
  END_LANES_COLS(
    "Side Lanes",
    "Column showdown! Hit your Bottom (P1) or Top (P2) Column buttons (A–C) to blast pocketed balls!",
  ),
}

enum class FoosKickPaletteId(
  val displayName: String,
  val cabinetBg: Color,
  val turfLight: Color,
  val turfDark: Color,
  val lineColor: Color,
  val holeBg: Color,
  val p1Color: Color,
  val p2Color: Color,
  val accentGold: Color,
) {
  CLUB_WALNUT(
    displayName = "Championship",
    cabinetBg = Color(0xFF2B160B),
    turfLight = Color(0xFF15803D),
    turfDark = Color(0xFF166534),
    lineColor = Color(0xFFF8FAFC),
    holeBg = Color(0xFF062C17),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF43F5E),
    accentGold = Color(0xFFFACC15),
  ),
  NEON_STADIUM(
    displayName = "Cyber Pitch",
    cabinetBg = Color(0xFF090D16),
    turfLight = Color(0xFF0F2942),
    turfDark = Color(0xFF0A1D30),
    lineColor = Color(0xFF38BDF8),
    holeBg = Color(0xFF040912),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFB7185),
    accentGold = Color(0xFFFDE047),
  ),
  CAFE_MAPLE(
    displayName = "Bistro",
    cabinetBg = Color(0xFF3B2412),
    turfLight = Color(0xFF1E3A8A),
    turfDark = Color(0xFF172554),
    lineColor = Color(0xFFFEF08A),
    holeBg = Color(0xFF091026),
    p1Color = Color(0xFFFB923C),
    p2Color = Color(0xFFA78BFA),
    accentGold = Color(0xFFFACC15),
  ),
  RETRO_CRIMSON(
    displayName = "1978 Arcade",
    cabinetBg = Color(0xFF18181B),
    turfLight = Color(0xFF7F1D1D),
    turfDark = Color(0xFF450A0A),
    lineColor = Color(0xFFFDE68A),
    holeBg = Color(0xFF170505),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFACC15),
    accentGold = Color(0xFF4ADE80),
  ),
}

data class FoosKickSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: FoosKickVariant = FoosKickVariant.DUAL_AXIS,
  val paletteId: FoosKickPaletteId = FoosKickPaletteId.CLUB_WALNUT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val ballCount: Int = 1,
  val targetScore: Int = 5,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FoosKickStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalKicksWon: Int = 0,
)
