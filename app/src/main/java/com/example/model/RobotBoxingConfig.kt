package com.example.model

import androidx.compose.ui.graphics.Color

enum class RobotRingVariant(
  val displayName: String,
  val subtitle: String,
  val maxChinHp: Float,
  val punchSpeedMult: Float,
  val damageMult: Float,
) {
  CLASSIC_ROUNDS(
    displayName = "Classic 1964",
    subtitle = "Balanced spring-neck duel · block, weave & knock their block off",
    maxChinHp = 100f,
    punchSpeedMult = 1.0f,
    damageMult = 1.0f,
  ),
  TURBO_BRAWL(
    displayName = "Turbo Brawl",
    subtitle = "Rapid-fire robotic jabs & explosive counter hits",
    maxChinHp = 85f,
    punchSpeedMult = 1.32f,
    damageMult = 1.18f,
  ),
  IRON_CHIN(
    displayName = "Heavyweights",
    subtitle = "Reinforced neck springs for marathon tactical bouts",
    maxChinHp = 135f,
    punchSpeedMult = 0.92f,
    damageMult = 0.95f,
  ),
}

enum class RobotBoxingPaletteId(
  val displayName: String,
  val subtitle: String,
  val ringBg: Color,
  val matColor: Color,
  val ropeColor: Color,
  val p1BotColor: Color,
  val p2BotColor: Color,
) {
  TOYBOX_CLASSIC(
    displayName = "Classic 1964",
    subtitle = "Red Bomber vs Blue Rocker · Yellow Ring",
    ringBg = Color(0xFF141824),
    matColor = Color(0xFFD99B26),
    ropeColor = Color(0xFFF8FAFC),
    p1BotColor = Color(0xFFEF4444),
    p2BotColor = Color(0xFF3B82F6),
  ),
  CYBER_MECH(
    displayName = "Cyber Mech",
    subtitle = "Obsidian Ring · Neon Cyan vs Hot Pink",
    ringBg = Color(0xFF090C14),
    matColor = Color(0xFF162033),
    ropeColor = Color(0xFF38BDF8),
    p1BotColor = Color(0xFF00E5FF),
    p2BotColor = Color(0xFFFF2E88),
  ),
  HEAVY_IRON(
    displayName = "Heavy Iron",
    subtitle = "Steel Floor · Emerald vs Solar Orange",
    ringBg = Color(0xFF101318),
    matColor = Color(0xFF28303D),
    ropeColor = Color(0xFFE2E8F0),
    p1BotColor = Color(0xFF10B981),
    p2BotColor = Color(0xFFF97316),
  ),
  GALAXY_BRAWL(
    displayName = "Galaxy Brawl",
    subtitle = "Deep Space · Gold vs Plasma Violet",
    ringBg = Color(0xFF0C0717),
    matColor = Color(0xFF1F1638),
    ropeColor = Color(0xFFFACC15),
    p1BotColor = Color(0xFFFACC15),
    p2BotColor = Color(0xFFA855F7),
  ),
}

data class RobotBoxingSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: RobotRingVariant = RobotRingVariant.CLASSIC_ROUNDS,
  val paletteId: RobotBoxingPaletteId = RobotBoxingPaletteId.TOYBOX_CLASSIC,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetKnockouts: Int = 3, // Best of 3 or 5 (2 or 3 KOs needed, or 1/2/3 KOs)
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class RobotBoxingStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalKnockouts: Int = 0,
)
