package com.example.model

import androidx.compose.ui.graphics.Color

enum class SlingPuckVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_GATE("Center Gate", "One narrow central pass-through slot"),
  TWIN_GATES("Twin Gates", "Two fast flank gates split by a center post"),
}

enum class SlingPuckPaletteId(
  val displayName: String,
  val frameBg: Color,
  val boardWood: Color,
  val boardWoodAlt: Color,
  val dividerColor: Color,
  val p1Color: Color,
  val p2Color: Color,
  val bandColor: Color,
) {
  WALNUT_STUDIO(
    displayName = "Walnut",
    frameBg = Color(0xFF1E120B),
    boardWood = Color(0xFF9C6635),
    boardWoodAlt = Color(0xFF845227),
    dividerColor = Color(0xFF3A2112),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
    bandColor = Color(0xFFFACC15),
  ),
  NEON_ARCADE(
    displayName = "Neon",
    frameBg = Color(0xFF060913),
    boardWood = Color(0xFF10182E),
    boardWoodAlt = Color(0xFF0C1324),
    dividerColor = Color(0xFF1E293B),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2A85),
    bandColor = Color(0xFF34D399),
  ),
  MAPLE_CLUB(
    displayName = "Maple",
    frameBg = Color(0xFF27180F),
    boardWood = Color(0xFFD9A970),
    boardWoodAlt = Color(0xFFC49257),
    dividerColor = Color(0xFF4E2F1B),
    p1Color = Color(0xFF2563EB),
    p2Color = Color(0xFFDC2626),
    bandColor = Color(0xFF0F172A),
  ),
  OBSIDIAN_GOLD(
    displayName = "Obsidian",
    frameBg = Color(0xFF09090B),
    boardWood = Color(0xFF18181B),
    boardWoodAlt = Color(0xFF121215),
    dividerColor = Color(0xFF3F3F46),
    p1Color = Color(0xFFFACC15),
    p2Color = Color(0xFFA855F7),
    bandColor = Color(0xFFF97316),
  ),
}

data class SlingPuckSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: SlingPuckVariant = SlingPuckVariant.CLASSIC_GATE,
  val paletteId: SlingPuckPaletteId = SlingPuckPaletteId.WALNUT_STUDIO,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val pucksPerSide: Int = 5,
  val targetRounds: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class SlingPuckStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalShotsSlung: Int = 0,
)
