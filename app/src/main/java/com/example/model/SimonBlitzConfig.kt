package com.example.model

import androidx.compose.ui.graphics.Color

enum class SimonBlitzVariant(
  val displayName: String,
  val subtitle: String,
) {
  TIMED_RACE("Timed Race", "Repeat the sequence before the clock hits zero — fastest clean echo wins the round!"),
  KNOCKOUT_STREAK("Knockout", "Tight per-round timer with escalating speed — one wrong color or timeout drops the round!"),
  REVERSE_ECHO("Reverse Echo", "Mind-bending twist: tap back the timed sequence in reverse order faster than your rival!"),
}

enum class SimonBlitzPaletteId(
  val displayName: String,
  val bgColor: Color,
  val consoleBg: Color,
  val padGreen: Color,
  val padRed: Color,
  val padYellow: Color,
  val padBlue: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  ARCADE_ORIGINAL(
    displayName = "Retro",
    bgColor = Color(0xFF0A0D16),
    consoleBg = Color(0xFF171E2E),
    padGreen = Color(0xFF22C55E),
    padRed = Color(0xFFEF4444),
    padYellow = Color(0xFFFACC15),
    padBlue = Color(0xFF3B82F6),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
  ),
  CYBER_PRISM(
    displayName = "Cyber",
    bgColor = Color(0xFF0D061A),
    consoleBg = Color(0xFF1D1036),
    padGreen = Color(0xFF10B981),
    padRed = Color(0xFFF43F5E),
    padYellow = Color(0xFFF59E0B),
    padBlue = Color(0xFF06B6D4),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFE879F9),
  ),
  PASTEL_SYNTH(
    displayName = "Synth",
    bgColor = Color(0xFF111827),
    consoleBg = Color(0xFF1F2937),
    padGreen = Color(0xFF4ADE80),
    padRed = Color(0xFFFB7185),
    padYellow = Color(0xFFFDE047),
    padBlue = Color(0xFF60A5FA),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
  ),
  MIDNIGHT_GOLD(
    displayName = "Obsidian",
    bgColor = Color(0xFF09090B),
    consoleBg = Color(0xFF18181B),
    padGreen = Color(0xFF16A34A),
    padRed = Color(0xFFDC2626),
    padYellow = Color(0xFFEAB308),
    padBlue = Color(0xFF2563EB),
    p1Color = Color(0xFFFBBF24),
    p2Color = Color(0xFF38BDF8),
  ),
}

data class SimonBlitzSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: SimonBlitzVariant = SimonBlitzVariant.TIMED_RACE,
  val paletteId: SimonBlitzPaletteId = SimonBlitzPaletteId.ARCADE_ORIGINAL,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 5,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class SimonBlitzStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestChain: Int = 0,
)
