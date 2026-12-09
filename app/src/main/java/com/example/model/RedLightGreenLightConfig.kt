package com.example.model

import androidx.compose.ui.graphics.Color

enum class RedLightVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_KNOCKBACK("Classic Zap", "Moving on Red zaps you back 28% with a stun — first to Finish wins rounds!"),
  SUDDEN_OUT("SuddenFreeze", "One twitch during Red Light instantly awards the round to your rival!"),
  FAKEOUT_FRENZY("Fakeout", "Blistering sprints with deceptive quick Amber-to-Red snaps and Green feints!"),
}

enum class RedLightPaletteId(
  val displayName: String,
  val arenaBg: Color,
  val trackBg: Color,
  val lineColor: Color,
  val greenColor: Color,
  val amberColor: Color,
  val redColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  ARENA_NEON(
    displayName = "Neon Doll",
    arenaBg = Color(0xFF0B0F1A),
    trackBg = Color(0xFF161E31),
    lineColor = Color(0xFF334155),
    greenColor = Color(0xFF22C55E),
    amberColor = Color(0xFFFACC15),
    redColor = Color(0xFFEF4444),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
  ),
  SQUAD_PINK_MINT(
    displayName = "Tracksuit",
    arenaBg = Color(0xFF1A0E1B),
    trackBg = Color(0xFF2B192E),
    lineColor = Color(0xFF581C87),
    greenColor = Color(0xFF10B981),
    amberColor = Color(0xFFFBBF24),
    redColor = Color(0xFFF43F5E),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF472B6),
  ),
  COBALT_GOLD(
    displayName = "Stadium",
    arenaBg = Color(0xFF0A192F),
    trackBg = Color(0xFF112240),
    lineColor = Color(0xFF1D4ED8),
    greenColor = Color(0xFF4ADE80),
    amberColor = Color(0xFFFDE047),
    redColor = Color(0xFFFF4D6D),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFBBF24),
  ),
  DUSK_VOLT(
    displayName = "High Volt",
    arenaBg = Color(0xFF14110F),
    trackBg = Color(0xFF26201B),
    lineColor = Color(0xFF44403C),
    greenColor = Color(0xFF84CC16),
    amberColor = Color(0xFFF97316),
    redColor = Color(0xFFDC2626),
    p1Color = Color(0xFFFB923C),
    p2Color = Color(0xFFA78BFA),
  ),
}

data class RedLightSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: RedLightVariant = RedLightVariant.CLASSIC_KNOCKBACK,
  val paletteId: RedLightPaletteId = RedLightPaletteId.ARENA_NEON,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class RedLightStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalRedCaught: Int = 0,
)
