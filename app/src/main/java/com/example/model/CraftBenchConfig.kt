package com.example.model

import androidx.compose.ui.graphics.Color

enum class CraftHintMode(
  val displayName: String,
  val subtitle: String,
) {
  PURE_MEMORY(
    displayName = "Master Memory",
    subtitle = "No blueprint silhouettes — test true voxel crafting recipe mastery!",
  ),
  BLUEPRINT_HINTS(
    displayName = "Blueprint Guide",
    subtitle = "Shows faint slot outlines on the 3×3 bench so anyone can jump right in!",
  ),
}

enum class CraftOrderCount(
  val displayName: String,
  val count: Int,
) {
  QUICK_5("5 Orders", 5),
  STANDARD_8("8 Orders", 8),
  MASTER_12("12 Orders", 12),
}

enum class CraftPaletteId(
  val displayName: String,
  val bgTop: Color,
  val bgBot: Color,
  val benchWood: Color,
  val benchTrim: Color,
  val slotBg: Color,
  val slotBorder: Color,
  val p1Color: Color,
  val p2Color: Color,
  val craftGreen: Color,
  val goldAccent: Color,
) {
  OAK_WORKSHOP(
    displayName = "Oak Bench",
    bgTop = Color(0xFF2B1B10),
    bgBot = Color(0xFF1A110A),
    benchWood = Color(0xFF7C4D2B),
    benchTrim = Color(0xFF4A2C16),
    slotBg = Color(0xFF8B8B8B),
    slotBorder = Color(0xFF373737),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
    craftGreen = Color(0xFF22C55E),
    goldAccent = Color(0xFFFACC15),
  ),
  DEEPSLATE_LAB(
    displayName = "Deepslate",
    bgTop = Color(0xFF0F172A),
    bgBot = Color(0xFF020617),
    benchWood = Color(0xFF334155),
    benchTrim = Color(0xFF1E293B),
    slotBg = Color(0xFF475569),
    slotBorder = Color(0xFF0F172A),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFE879F9),
    craftGreen = Color(0xFF10B981),
    goldAccent = Color(0xFF38BDF8),
  ),
  NETHER_FORGE(
    displayName = "Nether Forge",
    bgTop = Color(0xFF2C0D0D),
    bgBot = Color(0xFF140507),
    benchWood = Color(0xFF5C2121),
    benchTrim = Color(0xFF3B1111),
    slotBg = Color(0xFF524447),
    slotBorder = Color(0xFF261719),
    p1Color = Color(0xFF2DD4BF),
    p2Color = Color(0xFFFB923C),
    craftGreen = Color(0xFFF59E0B),
    goldAccent = Color(0xFFFDE047),
  ),
  SPRUCE_CABIN(
    displayName = "Spruce Mill",
    bgTop = Color(0xFF14261C),
    bgBot = Color(0xFF0A140E),
    benchWood = Color(0xFF523823),
    benchTrim = Color(0xFF2F2014),
    slotBg = Color(0xFF6B7280),
    slotBorder = Color(0xFF1F2937),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFFB7185),
    craftGreen = Color(0xFF4ADE80),
    goldAccent = Color(0xFFFBBF24),
  ),
}

data class CraftBenchSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val hintMode: CraftHintMode = CraftHintMode.PURE_MEMORY,
  val orderCount: CraftOrderCount = CraftOrderCount.STANDARD_8,
  val paletteId: CraftPaletteId = CraftPaletteId.OAK_WORKSHOP,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class CraftBenchStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalItemsCrafted: Int = 0,
  val fastestWinSec: Int = 0,
)
