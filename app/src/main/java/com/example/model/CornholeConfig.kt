package com.example.model

import androidx.compose.ui.graphics.Color

enum class CornholeControlMode(
  val displayName: String,
  val subtitle: String,
) {
  FLICK("Flick", "Slide along the throwing apron and flick forward to lob your beanbag!"),
  SLINGSHOT("Slingshot", "Pull back the elastic sling & gauge the power by feel—release to launch!"),
}

enum class CornholeVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_21("Classic 21", "Official cancellation scoring: 3 pts in Hole, 1 pt on Board — net points count each round!"),
  TAILGATE("All-Count", "Fast tailgate scoring: every bag in the Hole (+3) and on Board (+1) adds directly!"),
  DRIFTING_BOARD("Pro Wind", "Dynamic challenge: the wooden board drifts smoothly side-to-side between frames!"),
}

enum class CornholePaletteId(
  val displayName: String,
  val turfDark: Color,
  val turfLight: Color,
  val woodColor: Color,
  val woodTrim: Color,
  val holeColor: Color,
  val p1Color: Color,
  val p2Color: Color,
  val accentGold: Color,
) {
  BACKYARD_TURF(
    displayName = "Backyard",
    turfDark = Color(0xFF14532D),
    turfLight = Color(0xFF166534),
    woodColor = Color(0xFFD9A05B),
    woodTrim = Color(0xFF78350F),
    holeColor = Color(0xFF0F172A),
    p1Color = Color(0xFFEF4444),
    p2Color = Color(0xFF3B82F6),
    accentGold = Color(0xFFFACC15),
  ),
  TAILGATE_OAK(
    displayName = "Tailgate",
    turfDark = Color(0xFF1E293B),
    turfLight = Color(0xFF334155),
    woodColor = Color(0xFFE2B887),
    woodTrim = Color(0xFF92400E),
    holeColor = Color(0xFF090D16),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF97316),
    accentGold = Color(0xFFFDE047),
  ),
  SUNSET_BEACH(
    displayName = "Beach",
    turfDark = Color(0xFF92400E),
    turfLight = Color(0xFFB45309),
    woodColor = Color(0xFFFDE68A),
    woodTrim = Color(0xFF7C2D12),
    holeColor = Color(0xFF1C1917),
    p1Color = Color(0xFF10B981),
    p2Color = Color(0xFFF43F5E),
    accentGold = Color(0xFFFEF08A),
  ),
  NIGHT_STADIUM(
    displayName = "Stadium",
    turfDark = Color(0xFF0A0F1D),
    turfLight = Color(0xFF111827),
    woodColor = Color(0xFFCBD5E1),
    woodTrim = Color(0xFF334155),
    holeColor = Color(0xFF020617),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFA78BFA),
    accentGold = Color(0xFFFBBF24),
  ),
}

data class CornholeSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val controlMode: CornholeControlMode = CornholeControlMode.SLINGSHOT,
  val variant: CornholeVariant = CornholeVariant.CLASSIC_21,
  val paletteId: CornholePaletteId = CornholePaletteId.BACKYARD_TURF,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetScore: Int = 21,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class CornholeStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalCornholes: Int = 0,
)
