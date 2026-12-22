package com.example.model

import androidx.compose.ui.graphics.Color

enum class SandPictureId(
  val displayName: String,
  val subtitle: String,
) {
  NEON_SUNSET("Neon Sunset", "Layered sky, glowing sun disc & ocean waves"),
  ARCADE_CREST("Arcade Crest", "Pixel shield emblem with diagonal color bands"),
  VOLCANO_OASIS("Volcano Peak", "Twin mountains, magma plumes & emerald basin"),
  WEB_SEARCH("Web Image Search", "Pull a random web image from any search term"),
}

enum class SandDrainPaletteId(
  val displayName: String,
  val subtitle: String,
  val frameBg: Color,
  val glassBg: Color,
  val sandColors: List<Color>, // Exactly 4 drainable colors
  val p1Accent: Color,
  val p2Accent: Color,
) {
  TROPIC_SANDS(
    displayName = "Tropic Sands",
    subtitle = "Obsidian Glass · Cyan · Gold · Coral · Emerald",
    frameBg = Color(0xFF090D16),
    glassBg = Color(0xFF111827),
    sandColors =
      listOf(
        Color(0xFF00E5FF),
        Color(0xFFFACC15),
        Color(0xFFFF4D6D),
        Color(0xFF10B981),
      ),
    p1Accent = Color(0xFF00E5FF),
    p2Accent = Color(0xFFFF4D6D),
  ),
  DESERT_PRISM(
    displayName = "Desert Prism",
    subtitle = "Warm Charcoal · Amber · Crimson · Cobalt · Mint",
    frameBg = Color(0xFF15100D),
    glassBg = Color(0xFF221A15),
    sandColors =
      listOf(
        Color(0xFFF59E0B),
        Color(0xFFEF4444),
        Color(0xFF3B82F6),
        Color(0xFF34D399),
      ),
    p1Accent = Color(0xFF34D399),
    p2Accent = Color(0xFFF59E0B),
  ),
  PASTEL_POP(
    displayName = "Candy Quartz",
    subtitle = "Deep Plum · Sky · Peach · Violet · Lime",
    frameBg = Color(0xFF120B1E),
    glassBg = Color(0xFF1D1330),
    sandColors =
      listOf(
        Color(0xFF38BDF8),
        Color(0xFFFB7185),
        Color(0xFFC084FC),
        Color(0xFFA3E635),
      ),
    p1Accent = Color(0xFF38BDF8),
    p2Accent = Color(0xFFC084FC),
  ),
  VOLCANIC_CORE(
    displayName = "Volcanic Glass",
    subtitle = "Slate · Lava · Plasma · Ice · Volt",
    frameBg = Color(0xFF0B0F14),
    glassBg = Color(0xFF161D26),
    sandColors =
      listOf(
        Color(0xFFF97316),
        Color(0xFFA855F7),
        Color(0xFF22D3EE),
        Color(0xFFFDE047),
      ),
    p1Accent = Color(0xFF22D3EE),
    p2Accent = Color(0xFFF97316),
  ),
}

data class SandDrainSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val pictureId: SandPictureId = SandPictureId.NEON_SUNSET,
  val paletteId: SandDrainPaletteId = SandDrainPaletteId.TROPIC_SANDS,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val searchQuery: String = "craft teddy bear art",
)

data class SandDrainStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val fastestClearSec: Int = 0,
)
