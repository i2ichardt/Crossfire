package com.example.model

import androidx.compose.ui.graphics.Color

enum class BaseDefenseMapId(
  val displayName: String,
  val subtitle: String,
) {
  OPEN_RIFT("Open Rift", "Pure midfield spawn wave rush across wide turf"),
  TWIN_LANES("Twin Bridges", "Flanking barriers funnel enemies down two fast lanes"),
  CENTER_PYLONS("Core Pylons", "Mid-court energy pylons split advancing squads"),
}

enum class BaseDefensePaletteId(
  val displayName: String,
  val subtitle: String,
  val bgColor: Color,
  val gridColor: Color,
  val riftColor: Color,
  val p1BaseColor: Color,
  val p2BaseColor: Color,
) {
  ORBITAL_GRID(
    displayName = "Orbital Grid",
    subtitle = "Space Navy · Cyan vs Magenta",
    bgColor = Color(0xFF070B14),
    gridColor = Color(0xFF162033),
    riftColor = Color(0xFFF59E0B),
    p1BaseColor = Color(0xFF00E5FF),
    p2BaseColor = Color(0xFFFF2E88),
  ),
  CYBER_CITADEL(
    displayName = "Citadel",
    subtitle = "Charcoal · Emerald vs Crimson",
    bgColor = Color(0xFF0E1117),
    gridColor = Color(0xFF1F2733),
    riftColor = Color(0xFF38BDF8),
    p1BaseColor = Color(0xFF10B981),
    p2BaseColor = Color(0xFFEF4444),
  ),
  SOLAR_BASTION(
    displayName = "Solar Forge",
    subtitle = "Dusk · Gold vs Violet",
    bgColor = Color(0xFF171014),
    gridColor = Color(0xFF2D1E26),
    riftColor = Color(0xFFFB923C),
    p1BaseColor = Color(0xFFFACC15),
    p2BaseColor = Color(0xFFA855F7),
  ),
  NEON_ARCADE(
    displayName = "Neon Pulse",
    subtitle = "Deep Plum · Lime vs Coral",
    bgColor = Color(0xFF0D061A),
    gridColor = Color(0xFF22133D),
    riftColor = Color(0xFF22D3EE),
    p1BaseColor = Color(0xFF84CC16),
    p2BaseColor = Color(0xFFFB7185),
  ),
}

data class BaseDefenseSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val mapId: BaseDefenseMapId = BaseDefenseMapId.OPEN_RIFT,
  val paletteId: BaseDefensePaletteId = BaseDefensePaletteId.ORBITAL_GRID,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val baseMaxHp: Int = 10,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class BaseDefenseStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestSurvivalSec: Int = 0,
)
