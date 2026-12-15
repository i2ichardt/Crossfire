package com.example.model

import androidx.compose.ui.graphics.Color

enum class FlappyVariant(
  val displayName: String,
  val subtitle: String,
) {
  COMPETITIVE_RACE(
    displayName = "Competitive",
    subtitle = "Head-to-head split-sky showdown on identical pipes! Outlast your rival or beat their score.",
  ),
  COOP_GATES(
    displayName = "Co-Op Gates",
    subtitle = "Fly together through P1-Only, P2-Only, Split Dual & Shared Both gaps to clear the team goal!",
  ),
}

enum class FlappySpeedTier(
  val displayName: String,
  val scrollSpeed: Float,
  val gravity: Float,
  val flapVel: Float,
  val gapScale: Float,
) {
  CHILL("Chill", 0.34f, 1.48f, -0.53f, 1.14f),
  ARCADE("Arcade", 0.42f, 1.82f, -0.60f, 1.00f),
  TURBO("Turbo", 0.52f, 2.15f, -0.66f, 0.90f),
}

enum class FlappyCoopGoal(
  val displayName: String,
  val targetGates: Int,
) {
  SPRINT_15("15 Gates", 15),
  MARATHON_25("25 Gates", 25),
  ENDLESS("Endless", 0),
}

enum class FlappyPaletteId(
  val displayName: String,
  val skyTop: Color,
  val skyBot: Color,
  val cloudTint: Color,
  val groundTop: Color,
  val groundBot: Color,
  val pipeFill: Color,
  val pipeHighlight: Color,
  val pipeBorder: Color,
  val p1Color: Color,
  val p2Color: Color,
  val goldAccent: Color,
) {
  SUNLIT_MEADOW(
    displayName = "Meadow",
    skyTop = Color(0xFF0EA5E9),
    skyBot = Color(0xFF7DD3FC),
    cloudTint = Color(0xCCFFFFFF),
    groundTop = Color(0xFF22C55E),
    groundBot = Color(0xFF854D0E),
    pipeFill = Color(0xFF16A34A),
    pipeHighlight = Color(0xFF4ADE80),
    pipeBorder = Color(0xFF14532D),
    p1Color = Color(0xFF06B6D4),
    p2Color = Color(0xFFF43F5E),
    goldAccent = Color(0xFFFACC15),
  ),
  SUNSET_CANYON(
    displayName = "Sunset",
    skyTop = Color(0xFF311042),
    skyBot = Color(0xFFEA580C),
    cloudTint = Color(0x99FDBA74),
    groundTop = Color(0xFFD97706),
    groundBot = Color(0xFF451A03),
    pipeFill = Color(0xFF7C2D12),
    pipeHighlight = Color(0xFFFB923C),
    pipeBorder = Color(0xFF431407),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFDE047),
    goldAccent = Color(0xFFFEF08A),
  ),
  NEON_SKYLINE(
    displayName = "Neon",
    skyTop = Color(0xFF090D1F),
    skyBot = Color(0xFF1E1B4B),
    cloudTint = Color(0x55818CF8),
    groundTop = Color(0xFF6366F1),
    groundBot = Color(0xFF0F172A),
    pipeFill = Color(0xFF1E293B),
    pipeHighlight = Color(0xFF38BDF8),
    pipeBorder = Color(0xFF0F172A),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFE879F9),
    goldAccent = Color(0xFFFACC15),
  ),
  CLOUD_KINGDOM(
    displayName = "Sanctuary",
    skyTop = Color(0xFF1D4ED8),
    skyBot = Color(0xFFC4B5FD),
    cloudTint = Color(0xDDF8FAFC),
    groundTop = Color(0xFFE2E8F0),
    groundBot = Color(0xFF64748B),
    pipeFill = Color(0xFFCBD5E1),
    pipeHighlight = Color(0xFFFFFFFF),
    pipeBorder = Color(0xFF475569),
    p1Color = Color(0xFF0284C7),
    p2Color = Color(0xFFDB2777),
    goldAccent = Color(0xFFF59E0B),
  ),
}

data class FlappySettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: FlappyVariant = FlappyVariant.COMPETITIVE_RACE,
  val speedTier: FlappySpeedTier = FlappySpeedTier.ARCADE,
  val coopGoal: FlappyCoopGoal = FlappyCoopGoal.SPRINT_15,
  val startingLives: Int = 3,
  val paletteId: FlappyPaletteId = FlappyPaletteId.SUNLIT_MEADOW,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FlappyStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val coopClears: Int = 0,
  val highScore: Int = 0,
  val bestCoopGates: Int = 0,
  val totalMatches: Int = 0,
)
