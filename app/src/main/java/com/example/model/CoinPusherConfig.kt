package com.example.model

import androidx.compose.ui.graphics.Color

enum class CoinPusherVariant(
  val displayName: String,
  val subtitle: String,
) {
  SCORE_RUSH(
    displayName = "Score Rush",
    subtitle = "Classic arcade coin pusher! Push bonus coins, topple coin towers & grab prize cards before time expires.",
  ),
  CARD_SETS(
    displayName = "Card Sets",
    subtitle = "Collect all foil Prize Cards (Dragon, Crown, Rocket, Gem & more) off the ledge — first full set wins!",
  ),
  TOWER_TOPPLE(
    displayName = "Tower Topple",
    subtitle = "Stacked 6–8 coin towers pack the deck! First player to topple 5 Coin Towers over the front edge wins!",
  ),
}

enum class CoinPusherDuration(
  val displayName: String,
  val seconds: Int,
) {
  BLITZ_60("60s Blitz", 60),
  ARCADE_90("90s Classic", 90),
  MARATHON_120("120s Pro", 120),
}

enum class CoinPusherCardGoal(
  val displayName: String,
  val setSize: Int,
) {
  SET_4("4-Card Set", 4),
  SET_6("6-Card Set", 6),
}

enum class CoinPusherPaletteId(
  val displayName: String,
  val cabinetTop: Color,
  val cabinetBot: Color,
  val deckSurface: Color,
  val shelfMetal: Color,
  val shelfLip: Color,
  val gutterColor: Color,
  val coinGold: Color,
  val coinRim: Color,
  val p1Color: Color,
  val p2Color: Color,
  val ledAccent: Color,
) {
  BOARDWALK_GOLD(
    displayName = "Boardwalk",
    cabinetTop = Color(0xFF241023),
    cabinetBot = Color(0xFF0E0914),
    deckSurface = Color(0xFF1D2436),
    shelfMetal = Color(0xFF94A3B8),
    shelfLip = Color(0xFFF59E0B),
    gutterColor = Color(0xFF070A12),
    coinGold = Color(0xFFFACC15),
    coinRim = Color(0xFFB45309),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
    ledAccent = Color(0xFFFACC15),
  ),
  NEON_ARCADE(
    displayName = "Neon Cyber",
    cabinetTop = Color(0xFF0B132B),
    cabinetBot = Color(0xFF050712),
    deckSurface = Color(0xFF121C36),
    shelfMetal = Color(0xFF64748B),
    shelfLip = Color(0xFF22D3EE),
    gutterColor = Color(0xFF03050C),
    coinGold = Color(0xFFFDE047),
    coinRim = Color(0xFFD97706),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFE879F9),
    ledAccent = Color(0xFF22D3EE),
  ),
  EMERALD_VAULT(
    displayName = "Emerald",
    cabinetTop = Color(0xFF06241B),
    cabinetBot = Color(0xFF04120E),
    deckSurface = Color(0xFF0F2F25),
    shelfMetal = Color(0xFF86EFAC),
    shelfLip = Color(0xFFFBBF24),
    gutterColor = Color(0xFF030B08),
    coinGold = Color(0xFFFBBF24),
    coinRim = Color(0xFF92400E),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFB7185),
    ledAccent = Color(0xFF4ADE80),
  ),
  GALAXY_PRIZE(
    displayName = "Galaxy",
    cabinetTop = Color(0xFF1E1038),
    cabinetBot = Color(0xFF0B0618),
    deckSurface = Color(0xFF221642),
    shelfMetal = Color(0xFFA78BFA),
    shelfLip = Color(0xFFF472B6),
    gutterColor = Color(0xFF070310),
    coinGold = Color(0xFFFDE047),
    coinRim = Color(0xFFB45309),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFFB923C),
    ledAccent = Color(0xFFF472B6),
  ),
}

data class CoinPusherSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: CoinPusherVariant = CoinPusherVariant.SCORE_RUSH,
  val duration: CoinPusherDuration = CoinPusherDuration.ARCADE_90,
  val cardGoal: CoinPusherCardGoal = CoinPusherCardGoal.SET_4,
  val paletteId: CoinPusherPaletteId = CoinPusherPaletteId.BOARDWALK_GOLD,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class CoinPusherStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val highScore: Int = 0,
  val towersToppled: Int = 0,
  val cardSetsCompleted: Int = 0,
  val totalMatches: Int = 0,
)
