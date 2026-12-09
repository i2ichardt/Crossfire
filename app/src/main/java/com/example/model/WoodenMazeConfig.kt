package com.example.model

import androidx.compose.ui.graphics.Color

enum class WoodenMazeVariant(
  val displayName: String,
  val subtitle: String,
) {
  COMPETITIVE_SPLIT(
    "Twin Race",
    "Each player gets their own twin-knob wooden labyrinth — race to sink the goal cup first!",
  ),
  COOP_AXIS(
    "Co-Op 2-Axis",
    "Team challenge! P1 twists the X-Tilt knob (Left/Right) while P2 or CPU twists the Y-Tilt knob (Up/Down)!",
  ),
  HAZARD_BLITZ(
    "Pitfall Pro",
    "Competitive twin labyrinths packed with extra holes and tighter golden paths!",
  ),
}

enum class WoodenMazeBoardId(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_OAK("Classic Winding", "Balanced oak track with corner traps and numbered path"),
  SERPENT_PASS("Serpent Switchback", "Tight hairpin turns flanked by twin wooden pitfalls"),
  RANDOM_WORKSHOP("Random Maze", "Fresh procedurally carved wooden labyrinth every round"),
}

enum class WoodenMazePaletteId(
  val displayName: String,
  val cabinetBg: Color,
  val deckLight: Color,
  val deckDark: Color,
  val wallWood: Color,
  val holeColor: Color,
  val goalGold: Color,
  val knobBrass: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  HERITAGE_BRIO(
    displayName = "Pine",
    cabinetBg = Color(0xFF451A03),
    deckLight = Color(0xFFE7C58B),
    deckDark = Color(0xFFD6AC6A),
    wallWood = Color(0xFF78350F),
    holeColor = Color(0xFF0C0A09),
    goalGold = Color(0xFFFACC15),
    knobBrass = Color(0xFFD97706),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
  ),
  WALNUT_BRASS(
    displayName = "Walnut",
    cabinetBg = Color(0xFF1C100B),
    deckLight = Color(0xFFA9744F),
    deckDark = Color(0xFF8C5A38),
    wallWood = Color(0xFF3E1F0D),
    holeColor = Color(0xFF090504),
    goalGold = Color(0xFFFDE047),
    knobBrass = Color(0xFFF59E0B),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
  ),
  NORDIC_BIRCH(
    displayName = "Birch",
    cabinetBg = Color(0xFF334155),
    deckLight = Color(0xFFF1E4C9),
    deckDark = Color(0xFFE2CFA9),
    wallWood = Color(0xFF9A3412),
    holeColor = Color(0xFF0F172A),
    goalGold = Color(0xFF10B981),
    knobBrass = Color(0xFFCBD5E1),
    p1Color = Color(0xFF0284C7),
    p2Color = Color(0xFFE11D48),
  ),
  CLUBHOUSE_BAIZE(
    displayName = "Baize",
    cabinetBg = Color(0xFF2E1508),
    deckLight = Color(0xFF166534),
    deckDark = Color(0xFF14532D),
    wallWood = Color(0xFFB45309),
    holeColor = Color(0xFF05130B),
    goalGold = Color(0xFFFBBF24),
    knobBrass = Color(0xFFEAB308),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB923C),
  ),
}

data class WoodenMazeSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: WoodenMazeVariant = WoodenMazeVariant.COMPETITIVE_SPLIT,
  val boardId: WoodenMazeBoardId = WoodenMazeBoardId.CLASSIC_OAK,
  val paletteId: WoodenMazePaletteId = WoodenMazePaletteId.HERITAGE_BRIO,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class WoodenMazeStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val coopClears: Int = 0,
  val totalMatches: Int = 0,
  val totalHoleDrops: Int = 0,
)
