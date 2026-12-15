package com.example.model

import androidx.compose.ui.graphics.Color

enum class PlumberWorldVariant(
  val displayName: String,
  val subtitle: String,
) {
  OVERWORLD_RUN("Overworld", "Sunny pipes, floating ?-blocks & patrolling mushroom foes"),
  CASTLE_SPRINT("Castle Run", "Faster speed, tighter lava pits & double-decker brick bridges"),
  SKY_PIPES("Sky Gauntlet", "High-altitude coin bridges, tall pipes & bouncy enemy chains"),
}

enum class PlumberDashPaletteId(
  val displayName: String,
  val skyTop: Color,
  val skyBottom: Color,
  val groundTop: Color,
  val groundDirt: Color,
  val brickColor: Color,
  val pipeColor: Color,
  val coinColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  MUSHROOM_KINGDOM(
    displayName = "Overworld",
    skyTop = Color(0xFF1E40AF),
    skyBottom = Color(0xFF60A5FA),
    groundTop = Color(0xFF22C55E),
    groundDirt = Color(0xFF92400E),
    brickColor = Color(0xFFD97706),
    pipeColor = Color(0xFF16A34A),
    coinColor = Color(0xFFFACC15),
    p1Color = Color(0xFFEF4444),
    p2Color = Color(0xFF06B6D4),
  ),
  NEON_SEWER(
    displayName = "Cavern",
    skyTop = Color(0xFF090D16),
    skyBottom = Color(0xFF1E1B4B),
    groundTop = Color(0xFF06B6D4),
    groundDirt = Color(0xFF1E293B),
    brickColor = Color(0xFF475569),
    pipeColor = Color(0xFF10B981),
    coinColor = Color(0xFFFDE047),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
  ),
  SUNSET_CITADEL(
    displayName = "Citadel",
    skyTop = Color(0xFF2E1019),
    skyBottom = Color(0xFF7C2D12),
    groundTop = Color(0xFFF59E0B),
    groundDirt = Color(0xFF451A03),
    brickColor = Color(0xFFB45309),
    pipeColor = Color(0xFF65A30D),
    coinColor = Color(0xFFFEF08A),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
  ),
  STARLIGHT_VALLEY(
    displayName = "Starlight",
    skyTop = Color(0xFF0B132B),
    skyBottom = Color(0xFF1C2541),
    groundTop = Color(0xFF34D399),
    groundDirt = Color(0xFF312E81),
    brickColor = Color(0xFF6366F1),
    pipeColor = Color(0xFF059669),
    coinColor = Color(0xFFFBBF24),
    p1Color = Color(0xFFF97316),
    p2Color = Color(0xFFA855F7),
  ),
}

enum class PlumberArtStyle(
  val displayName: String,
  val subtitle: String,
) {
  VECTOR_CLASSIC("Vector", "Clean modern vector shapes & smooth gradients"),
  PIXEL_8BIT("8-Bit", "Chunky classic 8-bit pixel sprites & riveted retro tiles"),
  PIXEL_16BIT("16-Bit", "Richly shaded 16-bit pixel sprites & beveled glossy worlds"),
}

data class PlumberDashSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: PlumberWorldVariant = PlumberWorldVariant.OVERWORLD_RUN,
  val paletteId: PlumberDashPaletteId = PlumberDashPaletteId.MUSHROOM_KINGDOM,
  val artStyle: PlumberArtStyle = PlumberArtStyle.PIXEL_16BIT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetLevels: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class PlumberDashStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalLevelsCleared: Int = 0,
)
