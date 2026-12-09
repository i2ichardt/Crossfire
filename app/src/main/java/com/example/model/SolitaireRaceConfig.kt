package com.example.model

import androidx.compose.ui.graphics.Color

enum class SolitaireDrawMode(
  val displayName: String,
  val subtitle: String,
  val drawCount: Int,
) {
  DRAW_1("Draw 1", "Turn 1 card per stock tap · fast arcade pace", 1),
  DRAW_3("Draw 3", "Classic Klondike 3-card fan · deeper strategy", 3),
}

enum class SolitairePaletteId(
  val displayName: String,
  val subtitle: String,
  val feltBg: Color,
  val boardSurface: Color,
  val accentGold: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  CASINO_FELT(
    displayName = "Emerald Felt",
    subtitle = "Classic Casino Green · Gold Trim",
    feltBg = Color(0xFF0A2E1E),
    boardSurface = Color(0xFF10422B),
    accentGold = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF472B6),
  ),
  MIDNIGHT_CLUB(
    displayName = "Midnight Felt",
    subtitle = "Deep Slate · Cyan vs Coral",
    feltBg = Color(0xFF0B1120),
    boardSurface = Color(0xFF131D35),
    accentGold = Color(0xFF38BDF8),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFB7185),
  ),
  ROYAL_BURGUNDY(
    displayName = "Royal Velvet",
    subtitle = "Burgundy Table · Champagne Gold",
    feltBg = Color(0xFF2B0B14),
    boardSurface = Color(0xFF3D111E),
    accentGold = Color(0xFFFDE047),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFBBF24),
  ),
  CYBER_VELVET(
    displayName = "Neon Table",
    subtitle = "Obsidian · Mint vs Violet",
    feltBg = Color(0xFF0D0A1A),
    boardSurface = Color(0xFF191230),
    accentGold = Color(0xFF22D3EE),
    p1Color = Color(0xFF10B981),
    p2Color = Color(0xFFA855F7),
  ),
}

data class SolitaireSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val drawMode: SolitaireDrawMode = SolitaireDrawMode.DRAW_1,
  val paletteId: SolitairePaletteId = SolitairePaletteId.CASINO_FELT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class SolitaireStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val fastestClearSec: Int = 0,
)
