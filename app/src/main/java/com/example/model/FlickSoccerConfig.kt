package com.example.model

import androidx.compose.ui.graphics.Color

enum class FlickSoccerModeVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_TURNS("Classic Turns", "Alternating flick shots with tactical fouls & clean breaks"),
  BLITZ_FRENZY("Blitz Frenzy", "Simultaneous real-time flicks whenever a striker stops!"),
}

enum class FlickSoccerPaletteId(
  val displayName: String,
  val bgColor: Color,
  val turfLight: Color,
  val turfDark: Color,
  val chalkColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  STADIUM_TURF(
    displayName = "Stadium Turf",
    bgColor = Color(0xFF0B1E13),
    turfLight = Color(0xFF1F6E3E),
    turfDark = Color(0xFF185831),
    chalkColor = Color(0xFFE2F5E9),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
  ),
  FUTSAL_MAPLE(
    displayName = "Futsal Court",
    bgColor = Color(0xFF1B130B),
    turfLight = Color(0xFFC58B4B),
    turfDark = Color(0xFFAD7437),
    chalkColor = Color(0xFFFFFBEB),
    p1Color = Color(0xFF2563EB),
    p2Color = Color(0xFFDC2626),
  ),
  NEON_ARENA(
    displayName = "Neon Pitch",
    bgColor = Color(0xFF080A16),
    turfLight = Color(0xFF111833),
    turfDark = Color(0xFF0C1226),
    chalkColor = Color(0xFF38BDF8),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2A85),
  ),
  STREET_ASPHALT(
    displayName = "Street Cage",
    bgColor = Color(0xFF12151C),
    turfLight = Color(0xFF2B313E),
    turfDark = Color(0xFF232833),
    chalkColor = Color(0xFFFBBF24),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFB7185),
  ),
}

data class FlickSoccerSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: FlickSoccerModeVariant = FlickSoccerModeVariant.CLASSIC_TURNS,
  val paletteId: FlickSoccerPaletteId = FlickSoccerPaletteId.STADIUM_TURF,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetGoals: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FlickSoccerStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalGoals: Int = 0,
)
