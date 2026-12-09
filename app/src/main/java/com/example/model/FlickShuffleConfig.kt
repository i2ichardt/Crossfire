package com.example.model

import androidx.compose.ui.graphics.Color

enum class FlickShuffleVariant(
  val displayName: String,
  val subtitle: String,
) {
  CURLING_HOUSE("Curling House", "Side gutters eat wild shots; pure bullseye duel"),
  BUMPER_CARROM("Bumper Carrom", "Enclosed side rails & center deflector pins"),
}

enum class FlickShufflePaletteId(
  val displayName: String,
  val bgColor: Color,
  val deckLight: Color,
  val deckDark: Color,
  val gutterColor: Color,
  val p1Color: Color,
  val p2Color: Color,
  val ringColor: Color,
) {
  MAPLE_LOUNGE(
    displayName = "Maple Lounge",
    bgColor = Color(0xFF1A120C),
    deckLight = Color(0xFFD9A76A),
    deckDark = Color(0xFFB57F42),
    gutterColor = Color(0xFF2B1D12),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF43F5E),
    ringColor = Color(0xFFFEF3C7),
  ),
  CYBER_RINK(
    displayName = "Cyber Rink",
    bgColor = Color(0xFF070E1A),
    deckLight = Color(0xFF14223A),
    deckDark = Color(0xFF0D1729),
    gutterColor = Color(0xFF04080F),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2A85),
    ringColor = Color(0xFFFACC15),
  ),
  ICE_CURLING(
    displayName = "Ice Curling",
    bgColor = Color(0xFF0C1A26),
    deckLight = Color(0xFFCCE7F5),
    deckDark = Color(0xFFB1D6EB),
    gutterColor = Color(0xFF162C3D),
    p1Color = Color(0xFF2563EB),
    p2Color = Color(0xFFDC2626),
    ringColor = Color(0xFF0F172A),
  ),
  EMERALD_CARROM(
    displayName = "Emerald Club",
    bgColor = Color(0xFF071B14),
    deckLight = Color(0xFF14533C),
    deckDark = Color(0xFF0E3F2D),
    gutterColor = Color(0xFF04110C),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFBBF24),
    ringColor = Color(0xFFD1FAE5),
  ),
}

data class FlickShuffleSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: FlickShuffleVariant = FlickShuffleVariant.CURLING_HOUSE,
  val paletteId: FlickShufflePaletteId = FlickShufflePaletteId.MAPLE_LOUNGE,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetScore: Int = 15,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FlickShuffleStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bullseyesScored: Int = 0,
)
