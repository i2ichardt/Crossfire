package com.example.model

import androidx.compose.ui.graphics.Color

enum class AsteroidsVariant(
  val displayName: String,
  val subtitle: String,
) {
  COOP_SURVIVAL(
    "Co-Op High Score",
    "Share the same space & shared lives pool — survive waves for a team high score!",
  ),
  COMPETITIVE_RACE(
    "Score Race Duel",
    "Share the same space — first to the target score wins! Deaths subtract points.",
  ),
}

enum class AsteroidsTargetScore(
  val points: Int,
  val label: String,
) {
  QUICK_2500(2500, "2,500"),
  CLASSIC_5000(5000, "5,000"),
  MARATHON_7500(7500, "7,500"),
}

enum class AsteroidsPaletteId(
  val displayName: String,
  val subtitle: String,
  val spaceTop: Color,
  val spaceBottom: Color,
  val rockFill: Color,
  val rockStroke: Color,
  val p1Color: Color,
  val p2Color: Color,
  val ufoColor: Color,
  val accentGold: Color,
  val hudSurface: Color,
  val textPrimary: Color,
  val textMuted: Color,
) {
  VECTOR_NEON(
    displayName = "Vector Arcade",
    subtitle = "Deep void · Cyan P1 · Magenta P2 · Crisp rocks",
    spaceTop = Color(0xFF040712),
    spaceBottom = Color(0xFF0B1124),
    rockFill = Color(0xFF1E293B),
    rockStroke = Color(0xFFCBD5E1),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF472B6),
    ufoColor = Color(0xFFFB7185),
    accentGold = Color(0xFFFACC15),
    hudSurface = Color(0xFF0F172A),
    textPrimary = Color(0xFFF8FAFC),
    textMuted = Color(0xFF94A3B8),
  ),
  CRT_PHOSPHOR(
    displayName = "CRT Vector 1979",
    subtitle = "Pitch black · Phosphor lime · Electric amber",
    spaceTop = Color(0xFF020604),
    spaceBottom = Color(0xFF05120B),
    rockFill = Color(0xFF0D2618),
    rockStroke = Color(0xFF86EFAC),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFFFBBF24),
    ufoColor = Color(0xFFF43F5E),
    accentGold = Color(0xFFA3E635),
    hudSurface = Color(0xFF091B11),
    textPrimary = Color(0xFFECFDF5),
    textMuted = Color(0xFF6EE7B7),
  ),
  NEBULA_GOLD(
    displayName = "Deep Nebula",
    subtitle = "Cosmic indigo · Sky teal · Coral plasma",
    spaceTop = Color(0xFF0E0822),
    spaceBottom = Color(0xFF1A1038),
    rockFill = Color(0xFF2E1E4A),
    rockStroke = Color(0xFFE9D5FF),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB923C),
    ufoColor = Color(0xFFFDE047),
    accentGold = Color(0xFFFDE047),
    hudSurface = Color(0xFF1E1338),
    textPrimary = Color(0xFFFAF5FF),
    textMuted = Color(0xFFC4B5FD),
  ),
  SOLAR_FLARE(
    displayName = "Solar Belt",
    subtitle = "Obsidian · Emerald wing · Crimson comet",
    spaceTop = Color(0xFF140907),
    spaceBottom = Color(0xFF24100B),
    rockFill = Color(0xFF3D221A),
    rockStroke = Color(0xFFFDBA74),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF87171),
    ufoColor = Color(0xFF60A5FA),
    accentGold = Color(0xFFFBBF24),
    hudSurface = Color(0xFF28120C),
    textPrimary = Color(0xFFFFF7ED),
    textMuted = Color(0xFFFDBA74),
  ),
}

data class AsteroidsSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: AsteroidsVariant = AsteroidsVariant.COOP_SURVIVAL,
  val sharedLives: Int = 5, // 3, 5, or 7 in Co-Op
  val targetScore: AsteroidsTargetScore = AsteroidsTargetScore.CLASSIC_5000,
  val deathPenalty: Int = 250, // 150, 250, or 400 pts deducted on death in Competitive Race
  val paletteId: AsteroidsPaletteId = AsteroidsPaletteId.VECTOR_NEON,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class AsteroidsStats(
  val coopHighScore: Int = 0,
  val bestWave: Int = 0,
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val rocksDestroyed: Int = 0,
  val totalMatches: Int = 0,
)
