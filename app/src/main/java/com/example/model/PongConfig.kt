package com.example.model

import androidx.compose.ui.graphics.Color

enum class PongMode(
  val displayName: String,
  val subtitle: String,
) {
  ONE_PLAYER_CPU("1P vs CPU", "Duel an adaptive AI paddle to the target score"),
  TWO_PLAYER_LOCAL("2P Tabletop Duel", "Simultaneous top & bottom touch paddles"),
  SOLO_RALLY("Endless Rally", "Solo high-score survival vs plasma bumper wall"),
}

enum class PongTargetScore(
  val points: Int,
  val label: String,
) {
  FIVE(5, "5 PTS"),
  SEVEN(7, "7 PTS"),
  ELEVEN(11, "11 PTS"),
}

enum class PongPaletteId(
  val displayName: String,
  val subtitle: String,
  val arenaTop: Color,
  val arenaBottom: Color,
  val courtLine: Color,
  val p1Color: Color,
  val p2Color: Color,
  val ballColor: Color,
  val hotBallColor: Color,
  val hudSurface: Color,
  val goldAccent: Color,
) {
  CYBER_ARENA(
    displayName = "Cyber Arena",
    subtitle = "Obsidian Glass · Cyan vs Coral · Plasma Gold",
    arenaTop = Color(0xFF060B18),
    arenaBottom = Color(0xFF0E172E),
    courtLine = Color(0xFF38BDF8),
    p1Color = Color(0xFF00F0FF),
    p2Color = Color(0xFFFF3D7F),
    ballColor = Color(0xFFFFFFFF),
    hotBallColor = Color(0xFFFACC15),
    hudSurface = Color(0xFF0B1224),
    goldAccent = Color(0xFFFACC15),
  ),
  SYNTH_LASER(
    displayName = "Synth Laser",
    subtitle = "Ultraviolet · Mint vs Magenta · Electric Sun",
    arenaTop = Color(0xFF100720),
    arenaBottom = Color(0xFF1E0E3A),
    courtLine = Color(0xFFC084FC),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
    ballColor = Color(0xFFFDE047),
    hotBallColor = Color(0xFFFF4D6D),
    hudSurface = Color(0xFF170B2B),
    goldAccent = Color(0xFFFDE047),
  ),
  COURT_CLASSIC(
    displayName = "CRT Emerald",
    subtitle = "Phosphor Dark · Ivory vs Amber · Retro Glow",
    arenaTop = Color(0xFF05140E),
    arenaBottom = Color(0xFF0A2218),
    courtLine = Color(0xFF4ADE80),
    p1Color = Color(0xFFF8FAFC),
    p2Color = Color(0xFFFBBF24),
    ballColor = Color(0xFF86EFAC),
    hotBallColor = Color(0xFFF97316),
    hudSurface = Color(0xFF071B13),
    goldAccent = Color(0xFF4ADE80),
  ),
  SOLAR_FORGE(
    displayName = "Solar Forge",
    subtitle = "Basalt · Molten Orange vs Ice Blue · White Core",
    arenaTop = Color(0xFF160B09),
    arenaBottom = Color(0xFF26120D),
    courtLine = Color(0xFFFB923C),
    p1Color = Color(0xFFFB923C),
    p2Color = Color(0xFF38BDF8),
    ballColor = Color(0xFFFEF08A),
    hotBallColor = Color(0xFFEF4444),
    hudSurface = Color(0xFF1E0F0C),
    goldAccent = Color(0xFFFBBF24),
  ),
}

data class PongSettings(
  val mode: PongMode = PongMode.ONE_PLAYER_CPU,
  val targetScore: PongTargetScore = PongTargetScore.SEVEN,
  val powerUpsEnabled: Boolean = true,
  val paletteId: PongPaletteId = PongPaletteId.CYBER_ARENA,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class PongStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val longestRally: Int = 0,
  val highScore: Int = 0,
)
