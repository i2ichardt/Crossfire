package com.example.model

import androidx.compose.ui.graphics.Color

enum class InvadersModeVariant(
  val displayName: String,
  val subtitle: String,
) {
  COOP_DEFENSE("Co-Op Wave", "Team up! Defend Earth's shields together and clear alien waves as a squad!"),
  VERSUS_DUEL("Versus Raid", "Competitive split-galaxy duel! Outlast or outscore your rival & send bonus attackers!"),
  SCORE_RACE("Score Hunter", "Share the battlefield! Steal UFOs and high-value aliens to outscore your rival!"),
}

enum class InvadersPaletteId(
  val displayName: String,
  val spaceBg: Color,
  val shieldColor: Color,
  val alienTop: Color,
  val alienMid: Color,
  val alienBot: Color,
  val ufoColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  ARCADE_CRT(
    displayName = "1978 CRT",
    spaceBg = Color(0xFF05080F),
    shieldColor = Color(0xFF22C55E),
    alienTop = Color(0xFFF43F5E),
    alienMid = Color(0xFF38BDF8),
    alienBot = Color(0xFFFACC15),
    ufoColor = Color(0xFFEF4444),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFF22D3EE),
  ),
  NEBULA_VIOLET(
    displayName = "Nebula",
    spaceBg = Color(0xFF0D061A),
    shieldColor = Color(0xFF2DD4BF),
    alienTop = Color(0xFFE879F9),
    alienMid = Color(0xFFA78BFA),
    alienBot = Color(0xFFFBBF24),
    ufoColor = Color(0xFFFB7185),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
  ),
  SOLAR_GOLD(
    displayName = "Solar",
    spaceBg = Color(0xFF120B06),
    shieldColor = Color(0xFFFACC15),
    alienTop = Color(0xFFFB923C),
    alienMid = Color(0xFFF43F5E),
    alienBot = Color(0xFF38BDF8),
    ufoColor = Color(0xFFEF4444),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFDE047),
  ),
  MONOCHROME_GREEN(
    displayName = "Phosphor",
    spaceBg = Color(0xFF041008),
    shieldColor = Color(0xFF4ADE80),
    alienTop = Color(0xFFBBF7D0),
    alienMid = Color(0xFF86EFAC),
    alienBot = Color(0xFF4ADE80),
    ufoColor = Color(0xFFFDE047),
    p1Color = Color(0xFF4ADE80),
    p2Color = Color(0xFFFACC15),
  ),
}

data class InvadersSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: InvadersModeVariant = InvadersModeVariant.VERSUS_DUEL,
  val paletteId: InvadersPaletteId = InvadersPaletteId.ARCADE_CRT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetWaves: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class InvadersStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val coopVictories: Int = 0,
  val totalMatches: Int = 0,
  val highScore: Int = 0,
)
