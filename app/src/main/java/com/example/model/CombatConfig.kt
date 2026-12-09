package com.example.model

import androidx.compose.ui.graphics.Color

enum class ArcadeGame {
  PICKER,
  CROSSFIRE,
  COMBAT,
  NASCAR,
  BASE_DEFENSE,
  HOLD_STEADY,
  ROAD_RUNNER,
  ROBOT_BOXING,
  SOLITAIRE_RACE,
  SAND_DRAIN,
  CONNECT_FOUR,
  CHECKERS,
  TIC_TAC_TOE,
  DOTS_BOXES,
  DOT_LINK,
  SCRATCH_RACE,
  FLICK_SHUFFLE,
  FLICK_SOCCER,
  SLINGSHOT_SIEGE,
  SLING_PUCK,
  PLUMBER_DASH,
  RED_LIGHT_GREEN_LIGHT,
  SIMON_BLITZ,
  CORNHOLE_TOSS,
  GAUNTLET_MAZE,
  SPACE_INVADERS,
  SNAP_MATCH,
  WOODEN_MAZE,
  MOTO_CROSS,
  FOOS_KICK,
  MINESWEEPER,
  GALLERY_SHOOT,
}

enum class CombatMapId(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_MAZE("Classic Maze", "Iconic 1977 bracket & bunker layout"),
  OPEN_FIELD("Open Field", "Fast wide-open tank duel"),
  CROSSROADS("Crossroads", "Central bunker & corner ambushes"),
}

enum class CombatPaletteId(
  val displayName: String,
  val subtitle: String,
  val floorColor: Color,
  val wallColor: Color,
  val wallShadow: Color,
  val p1TankColor: Color,
  val p2TankColor: Color,
  val hudBg: Color,
) {
  ATARI_CLASSIC(
    displayName = "Atari 1977",
    subtitle = "Crimson · Gold · Lime vs Blue",
    floorColor = Color(0xFF6B1105),
    wallColor = Color(0xFFD29D33),
    wallShadow = Color(0xFF8C6318),
    p1TankColor = Color(0xFF9FE058),
    p2TankColor = Color(0xFF4C5BFF),
    hudBg = Color(0xFF2B0702),
  ),
  NIGHT_PHOSPHOR(
    displayName = "Night CRT",
    subtitle = "Charcoal · Amber · Cyan vs Rose",
    floorColor = Color(0xFF10131E),
    wallColor = Color(0xFFEAB308),
    wallShadow = Color(0xFF926E04),
    p1TankColor = Color(0xFF22D3EE),
    p2TankColor = Color(0xFFF43F5E),
    hudBg = Color(0xFF080A11),
  ),
  DESERT_STORM(
    displayName = "Desert Armor",
    subtitle = "Ochre · Sandstone · Teal vs Coral",
    floorColor = Color(0xFF3E2B18),
    wallColor = Color(0xFFD9B277),
    wallShadow = Color(0xFF8C6B3D),
    p1TankColor = Color(0xFF2DD4BF),
    p2TankColor = Color(0xFFFB7185),
    hudBg = Color(0xFF21160B),
  ),
  NEON_VECTOR(
    displayName = "Vector Grid",
    subtitle = "Navy · Electric Blue · Mint vs Gold",
    floorColor = Color(0xFF091529),
    wallColor = Color(0xFF38BDF8),
    wallShadow = Color(0xFF1A6D94),
    p1TankColor = Color(0xFF34D399),
    p2TankColor = Color(0xFFFBBF24),
    hudBg = Color(0xFF050C18),
  ),
}

data class CombatSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val mapId: CombatMapId = CombatMapId.CLASSIC_MAZE,
  val paletteId: CombatPaletteId = CombatPaletteId.ATARI_CLASSIC,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetScore: Int = 5,
  val ricochetEnabled: Boolean = true,
  val invisibleMode: Boolean = false,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class CombatStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
)
