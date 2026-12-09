package com.example.model

import androidx.compose.ui.graphics.Color

enum class MotoCrossTrackVariant(
  val displayName: String,
  val subtitle: String,
) {
  TRACK_ONE("Stadium Heat", "Balanced NES motocross circuit with wooden ramps, mud traps & cooling strips"),
  TRACK_TWO("Mega Jumps", "Soaring high-air double ramps, tight turbo sprints & technical landings"),
  TRACK_RANDOM("Random Dirt", "Fresh procedurally generated ramps, hurdles & cooling lines every race!"),
}

enum class MotoCrossPaletteId(
  val displayName: String,
  val dirtLight: Color,
  val dirtDark: Color,
  val railColor: Color,
  val rampColor: Color,
  val rampStripe: Color,
  val coolColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  NES_STADIUM(
    displayName = "1984 Red",
    dirtLight = Color(0xFFB45309),
    dirtDark = Color(0xFF92400E),
    railColor = Color(0xFF1E293B),
    rampColor = Color(0xFFDC2626),
    rampStripe = Color(0xFFFACC15),
    coolColor = Color(0xFF38BDF8),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF43F5E),
  ),
  BAJA_GOLD(
    displayName = "Baja Gold",
    dirtLight = Color(0xFFD97706),
    dirtDark = Color(0xFFB45309),
    railColor = Color(0xFF1F2937),
    rampColor = Color(0xFFEA580C),
    rampStripe = Color(0xFFFEF08A),
    coolColor = Color(0xFF34D399),
    p1Color = Color(0xFF10B981),
    p2Color = Color(0xFFA855F7),
  ),
  NEON_SUPERCROSS(
    displayName = "Supercross",
    dirtLight = Color(0xFF334155),
    dirtDark = Color(0xFF1E293B),
    railColor = Color(0xFF090D16),
    rampColor = Color(0xFFE11D48),
    rampStripe = Color(0xFF22D3EE),
    coolColor = Color(0xFF4ADE80),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFBBF24),
  ),
  FOREST_ENDURO(
    displayName = "Enduro",
    dirtLight = Color(0xFF78350F),
    dirtDark = Color(0xFF451A03),
    railColor = Color(0xFF064E3B),
    rampColor = Color(0xFFD97706),
    rampStripe = Color(0xFFF8FAFC),
    coolColor = Color(0xFF2DD4BF),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFFFB923C),
  ),
}

data class MotoCrossSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: MotoCrossTrackVariant = MotoCrossTrackVariant.TRACK_ONE,
  val paletteId: MotoCrossPaletteId = MotoCrossPaletteId.NES_STADIUM,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetLaps: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class MotoCrossStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalRaces: Int = 0,
  val bestTimeTenthsSec: Int = 0,
)
