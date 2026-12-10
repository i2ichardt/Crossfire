package com.example.model

import androidx.compose.ui.graphics.Color

enum class MontyMatchFormat(
  val displayName: String,
  val seatCount: Int,
  val subtitle: String,
) {
  ELIMINATION_4(
    displayName = "4-Player Table",
    seatCount = 4,
    subtitle = "4 survivors at the table — dodge the Skull traps until only ONE player remains!",
  ),
  DUEL_2(
    displayName = "Head-to-Head",
    seatCount = 2,
    subtitle = "1v1 showdown — last player with lives remaining takes the pot!",
  ),
}

enum class MontyVariant(
  val displayName: String,
  val trapCount: Int,
  val subtitle: String,
) {
  CLASSIC_1_TRAP(
    displayName = "1 Skull · 4 Safe",
    trapCount = 1,
    subtitle = "3 Gems, 1 Shield Queen, and 1 hidden Skull trap — sharp eyes win.",
  ),
  DOUBLE_SKULL_2_TRAPS(
    displayName = "2 Skulls · 3 Safe",
    trapCount = 2,
    subtitle = "2 Gems, 1 Shield Queen, and 2 deadly Skulls — intense survival odds!",
  ),
}

enum class MontyTurnMode(
  val displayName: String,
  val subtitle: String,
) {
  ROTATE_TO_FACE(
    displayName = "Rotate 180°",
    subtitle = "Table rotates 180° on P2's turn so both human players look upright.",
  ),
  PASS_AND_PLAY(
    displayName = "Pass & Play",
    subtitle = "Fixed table orientation — everyone watches the shuffle together.",
  ),
}

enum class MontySpeedTier(
  val displayName: String,
  val peekSec: Float,
  val swapsPerRound: Int,
  val swapSec: Float,
  val subtitle: String,
) {
  CASUAL("Casual", peekSec = 1.65f, swapsPerRound = 5, swapSec = 0.42f, subtitle = "Relaxed peek & crisp, easy-to-follow card swaps."),
  PRO("Arcade", peekSec = 1.20f, swapsPerRound = 7, swapSec = 0.28f, subtitle = "Snappy casino dealer hands with 7 fast swaps."),
  BLITZ("Sharpshooter", peekSec = 0.85f, swapsPerRound = 9, swapSec = 0.20f, subtitle = "Rapid sleight-of-hand blitz for eagle-eyed rivals!"),
}

enum class MontyPaletteId(
  val displayName: String,
  val feltTop: Color,
  val feltBot: Color,
  val woodRim: Color,
  val cardBack: Color,
  val goldAccent: Color,
  val p1Color: Color,
  val p2Color: Color,
  val skullRed: Color,
) {
  EMERALD_PARLOR(
    displayName = "Velvet Parlor",
    feltTop = Color(0xFF064E3B),
    feltBot = Color(0xFF022C22),
    woodRim = Color(0xFF78350F),
    cardBack = Color(0xFF1E3A8A),
    goldAccent = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
    skullRed = Color(0xFFEF4444),
  ),
  CRIMSON_CASINO(
    displayName = "Royal Crimson",
    feltTop = Color(0xFF450A0A),
    feltBot = Color(0xFF280505),
    woodRim = Color(0xFF92400E),
    cardBack = Color(0xFF312E81),
    goldAccent = Color(0xFFFDE047),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFF34D399),
    skullRed = Color(0xFFFF453A),
  ),
  MIDNIGHT_CLUB(
    displayName = "Midnight Noir",
    feltTop = Color(0xFF0F172A),
    feltBot = Color(0xFF020617),
    woodRim = Color(0xFF475569),
    cardBack = Color(0xFF4C1D95),
    goldAccent = Color(0xFFFBBF24),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF472B6),
    skullRed = Color(0xFFF43F5E),
  ),
  GOLD_SALOON(
    displayName = "Golden Saloon",
    feltTop = Color(0xFF292524),
    feltBot = Color(0xFF1C1917),
    woodRim = Color(0xFFB45309),
    cardBack = Color(0xFF7C2D12),
    goldAccent = Color(0xFFFACC15),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFF87171),
    skullRed = Color(0xFFEF4444),
  ),
}

data class FiveCardMontySettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val matchFormat: MontyMatchFormat = MontyMatchFormat.ELIMINATION_4,
  val variant: MontyVariant = MontyVariant.DOUBLE_SKULL_2_TRAPS,
  val speedTier: MontySpeedTier = MontySpeedTier.PRO,
  val turnMode: MontyTurnMode = MontyTurnMode.PASS_AND_PLAY,
  val paletteId: MontyPaletteId = MontyPaletteId.EMERALD_PARLOR,
  val startingLives: Int = 3,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FiveCardMontyStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalEliminations: Int = 0,
)
