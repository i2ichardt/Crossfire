package com.example.model

import androidx.compose.ui.graphics.Color

enum class GauntletCourseVariant(
  val displayName: String,
  val subtitle: String,
) {
  SERPENTINE("Serpentine", "Randomized winding bridges with sweeping pendulums and sliding crushers!"),
  CATWALK("Catwalk", "Narrow precision balance beams with fast cross-traffic hazards!"),
  BLITZ_GAUNTLET("Chaos", "Packed rotating spinners, staggered islands, and tight bends!"),
}

enum class GauntletPaletteId(
  val displayName: String,
  val abyssBg: Color,
  val pathColor: Color,
  val pathEdge: Color,
  val hazardColor: Color,
  val p1Color: Color,
  val p2Color: Color,
  val finishColor: Color,
) {
  LAVA_CHASM(
    displayName = "Volcano",
    abyssBg = Color(0xFF1F0906),
    pathColor = Color(0xFF475569),
    pathEdge = Color(0xFFF97316),
    hazardColor = Color(0xFFEF4444),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFACC15),
    finishColor = Color(0xFF22C55E),
  ),
  WATER_WIPEOUT(
    displayName = "Wipeout",
    abyssBg = Color(0xFF062C43),
    pathColor = Color(0xFFF8FAFC),
    pathEdge = Color(0xFF38BDF8),
    hazardColor = Color(0xFFFB7185),
    p1Color = Color(0xFF10B981),
    p2Color = Color(0xFFF59E0B),
    finishColor = Color(0xFFFACC15),
  ),
  CYBER_VOID(
    displayName = "Cyber",
    abyssBg = Color(0xFF090514),
    pathColor = Color(0xFF1E1B4B),
    pathEdge = Color(0xFFA855F7),
    hazardColor = Color(0xFFF43F5E),
    p1Color = Color(0xFF2DD4BF),
    p2Color = Color(0xFFE879F9),
    finishColor = Color(0xFF4ADE80),
  ),
  CASTLE_MOAT(
    displayName = "Citadel",
    abyssBg = Color(0xFF0F172A),
    pathColor = Color(0xFF92400E),
    pathEdge = Color(0xFFD97706),
    hazardColor = Color(0xFFCBD5E1),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
    finishColor = Color(0xFFFDE047),
  ),
}

data class GauntletSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: GauntletCourseVariant = GauntletCourseVariant.SERPENTINE,
  val paletteId: GauntletPaletteId = GauntletPaletteId.WATER_WIPEOUT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val roundTimeSec: Int = 45,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class GauntletStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalResets: Int = 0,
)
