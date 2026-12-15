package com.example.model

import androidx.compose.ui.graphics.Color

enum class GateRushVariant(
  val displayName: String,
  val subtitle: String,
) {
  CROWD_MULTIPLY(
    displayName = "Minion Swarm",
    subtitle = "Auto-run through ×2 / +10 gates to multiply your 3D stickman army and overwhelm the Boss!",
  ),
  STICK_AND_SQUAD(
    displayName = "Stick & Squad",
    subtitle = "Both Minion Multiplier gates AND Stick Weapon upgrade gates power up your hero & squad!",
  ),
}

enum class GateRushCourseLength(
  val displayName: String,
  val rowCount: Int,
  val bossMaxHp: Float,
  val subtitle: String,
) {
  SPRINT("Sprint (8 Gates)", rowCount = 8, bossMaxHp = 240f, subtitle = "Quick 18s 3D dash straight into the Boss clash."),
  STANDARD("Bridge (12 Gates)", rowCount = 12, bossMaxHp = 420f, subtitle = "Balanced 26s sky-bridge with spikes & dual choices."),
  MARATHON("Titan (16 Gates)", rowCount = 16, bossMaxHp = 640f, subtitle = "High-stakes 34s marathon for massive 3D armies!"),
}

enum class GateRushPaletteId(
  val displayName: String,
  val skyTop: Color,
  val skyHorizon: Color,
  val deckColor: Color,
  val railColor: Color,
  val goodGateColor: Color,
  val stickGateColor: Color,
  val badGateColor: Color,
  val bossArmor: Color,
  val bossCore: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  SKY_CITADEL(
    displayName = "Sky Citadel",
    skyTop = Color(0xFF0A192F),
    skyHorizon = Color(0xFF1E3A5F),
    deckColor = Color(0xFF334155),
    railColor = Color(0xFF0F172A),
    goodGateColor = Color(0xFF10B981),
    stickGateColor = Color(0xFFFACC15),
    badGateColor = Color(0xFFEF4444),
    bossArmor = Color(0xFF475569),
    bossCore = Color(0xFFF97316),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2A85),
  ),
  MOLTEN_BRIDGE(
    displayName = "Molten Span",
    skyTop = Color(0xFF1A0A07),
    skyHorizon = Color(0xFF451A03),
    deckColor = Color(0xFF292524),
    railColor = Color(0xFF1C1917),
    goodGateColor = Color(0xFF22C55E),
    stickGateColor = Color(0xFFFDE047),
    badGateColor = Color(0xFFFF3B30),
    bossArmor = Color(0xFF572212),
    bossCore = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFA855F7),
  ),
  NEON_HIGHWAY(
    displayName = "Neon Overpass",
    skyTop = Color(0xFF09051A),
    skyHorizon = Color(0xFF2E1065),
    deckColor = Color(0xFF1E1B4B),
    railColor = Color(0xFF0F0A24),
    goodGateColor = Color(0xFF06B6D4),
    stickGateColor = Color(0xFFFBBF24),
    badGateColor = Color(0xFFF43F5E),
    bossArmor = Color(0xFF312E81),
    bossCore = Color(0xFFEC4899),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFBBF24),
  ),
  ROYAL_CAUSEWAY(
    displayName = "Royal Causeway",
    skyTop = Color(0xFF141824),
    skyHorizon = Color(0xFF312E81),
    deckColor = Color(0xFF3F3F46),
    railColor = Color(0xFF18181B),
    goodGateColor = Color(0xFF14B8A6),
    stickGateColor = Color(0xFFF59E0B),
    badGateColor = Color(0xFFE11D48),
    bossArmor = Color(0xFF52525B),
    bossCore = Color(0xFFFACC15),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFFB7185),
  ),
}

data class GateRushSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: GateRushVariant = GateRushVariant.STICK_AND_SQUAD,
  val courseLength: GateRushCourseLength = GateRushCourseLength.STANDARD,
  val paletteId: GateRushPaletteId = GateRushPaletteId.SKY_CITADEL,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class GateRushStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestArmyCount: Int = 0,
)
