package com.example.model

import androidx.compose.ui.graphics.Color

enum class HoldSteadyVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_HALF("Classic Half", "Touch & hold anywhere on your half — first to lift loses"),
  DRIFTING_PAD("Moving Target", "Slide your finger to stay inside the drifting pad without lifting"),
}

enum class HoldSteadyPaletteId(
  val displayName: String,
  val subtitle: String,
  val bgColor: Color,
  val seamColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  HIGH_VOLTAGE(
    displayName = "High Voltage",
    subtitle = "Obsidian · Electric Cyan vs Hot Pink",
    bgColor = Color(0xFF090C14),
    seamColor = Color(0xFFFACC15),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2E88),
  ),
  EMERALD_DUEL(
    displayName = "Bio Reactor",
    subtitle = "Slate · Emerald vs Crimson",
    bgColor = Color(0xFF0D1117),
    seamColor = Color(0xFF38BDF8),
    p1Color = Color(0xFF10B981),
    p2Color = Color(0xFFEF4444),
  ),
  SOLAR_STANDOFF(
    displayName = "Solar Core",
    subtitle = "Charcoal · Amber vs Violet",
    bgColor = Color(0xFF150F13),
    seamColor = Color(0xFFFB923C),
    p1Color = Color(0xFFF59E0B),
    p2Color = Color(0xFFA855F7),
  ),
  LASER_MINT(
    displayName = "Laser Grid",
    subtitle = "Midnight · Lime vs Coral",
    bgColor = Color(0xFF0A0816),
    seamColor = Color(0xFF22D3EE),
    p1Color = Color(0xFF84CC16),
    p2Color = Color(0xFFFB7185),
  ),
}

data class HoldSteadySettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: HoldSteadyVariant = HoldSteadyVariant.CLASSIC_HALF,
  val paletteId: HoldSteadyPaletteId = HoldSteadyPaletteId.HIGH_VOLTAGE,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3, // 1, 3, or 5 rounds (best of N)
  val bluffsEnabled: Boolean = false,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class HoldSteadyStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val longestHoldSec: Int = 0,
)
