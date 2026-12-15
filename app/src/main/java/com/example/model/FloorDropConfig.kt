package com.example.model

import androidx.compose.ui.graphics.Color

enum class FloorDropVariant(
  val displayName: String,
  val subtitle: String,
) {
  RANDOM_QUAKE(
    displayName = "Random Quake",
    subtitle = "Random floor tiles crack and plunge into the abyss — keep moving to safe tiles!",
  ),
  CRUMBLE_TRAIL(
    displayName = "Crumble Trail",
    subtitle = "Random drops PLUS every tile you step off cracks behind you — never stop moving!",
  ),
}

enum class FloorGridSize(
  val displayName: String,
  val cols: Int,
  val rows: Int,
) {
  GRID_5X5("5×5 Deck", 5, 5),
  GRID_6X6("6×6 Arena", 6, 6),
  GRID_7X7("7×7 Mega", 7, 7),
}

enum class FloorDropPaletteId(
  val displayName: String,
  val abyssTop: Color,
  val abyssBot: Color,
  val tileSolid: Color,
  val tileWarn: Color,
  val tileDrop: Color,
  val goldAccent: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  TEMPLE_LAVA(
    displayName = "Lava Temple",
    abyssTop = Color(0xFF1A0B0A),
    abyssBot = Color(0xFF3B0D0C),
    tileSolid = Color(0xFF57534E),
    tileWarn = Color(0xFFF59E0B),
    tileDrop = Color(0xFFEF4444),
    goldAccent = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFF34D399),
  ),
  CYBER_PLATE(
    displayName = "Cyber Grid",
    abyssTop = Color(0xFF060B18),
    abyssBot = Color(0xFF0F172A),
    tileSolid = Color(0xFF334155),
    tileWarn = Color(0xFFF97316),
    tileDrop = Color(0xFFEC4899),
    goldAccent = Color(0xFF22D3EE),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2A85),
  ),
  ICE_CHASM(
    displayName = "Glacier Abyss",
    abyssTop = Color(0xFF082F49),
    abyssBot = Color(0xFF020617),
    tileSolid = Color(0xFF475569),
    tileWarn = Color(0xFFFBBF24),
    tileDrop = Color(0xFFFB7185),
    goldAccent = Color(0xFFFDE047),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFA78BFA),
  ),
  EMERALD_RUINS(
    displayName = "Jungle Ruins",
    abyssTop = Color(0xFF052E16),
    abyssBot = Color(0xFF021D0E),
    tileSolid = Color(0xFF4D7C0F),
    tileWarn = Color(0xFFFACC15),
    tileDrop = Color(0xFFDC2626),
    goldAccent = Color(0xFFFBBF24),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF472B6),
  ),
}

data class FloorDropSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: FloorDropVariant = FloorDropVariant.RANDOM_QUAKE,
  val gridSize: FloorGridSize = FloorGridSize.GRID_6X6,
  val paletteId: FloorDropPaletteId = FloorDropPaletteId.TEMPLE_LAVA,
  val startingLives: Int = 3,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class FloorDropStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestSurvivalSec: Int = 0,
)
