package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.textures.PbrMaterialKind

enum class JumpRopeVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_RAMP(
    displayName = "Classic Ramp",
    subtitle = "Steady escalating RPM! Time your leaps cleanly — last jumper standing wins.",
  ),
  DOUBLE_DUTCH_TWIST(
    displayName = "Double Twist",
    subtitle = "Surprise speed surges & sudden spin reversals keep both jumpers on their toes!",
  ),
}

enum class JumpRopeTempo(
  val displayName: String,
  val startRpm: Float,
  val maxRpm: Float,
  val subtitle: String,
) {
  WARMUP("Warmup", startRpm = 58f, maxRpm = 148f, subtitle = "Relaxed start with generous hang time before high RPM."),
  ARCADE("Arcade", startRpm = 72f, maxRpm = 172f, subtitle = "Snappy playground rhythm that heats up fast."),
  TURBO("Turbo", startRpm = 92f, maxRpm = 198f, subtitle = "Blistering turner speed from Jump #1!"),
}

enum class JumpRopePaletteId(
  val displayName: String,
  val materialKind: PbrMaterialKind,
  val bgTop: Color,
  val bgBot: Color,
  val courtTint: Color,
  val ropeColor: Color,
  val goldAccent: Color,
  val dangerColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  SCHOOLYARD_BLACKTOP(
    displayName = "Schoolyard",
    materialKind = PbrMaterialKind.STONE,
    bgTop = Color(0xFF1E293B),
    bgBot = Color(0xFF0F172A),
    courtTint = Color(0xFF334155),
    ropeColor = Color(0xFFFACC15),
    goldAccent = Color(0xFFF59E0B),
    dangerColor = Color(0xFFEF4444),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
  ),
  GYM_HARDWOOD(
    displayName = "Gym Court",
    materialKind = PbrMaterialKind.WOOD,
    bgTop = Color(0xFF3B1F0E),
    bgBot = Color(0xFF1F1008),
    courtTint = Color(0xFF92400E),
    ropeColor = Color(0xFFFDE047),
    goldAccent = Color(0xFFFACC15),
    dangerColor = Color(0xFFFF3B30),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
  ),
  STADIUM_TURF(
    displayName = "Field Turf",
    materialKind = PbrMaterialKind.TURF,
    bgTop = Color(0xFF064E3B),
    bgBot = Color(0xFF022C22),
    courtTint = Color(0xFF047857),
    ropeColor = Color(0xFFFFFFFF),
    goldAccent = Color(0xFFFBBF24),
    dangerColor = Color(0xFFEF4444),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFF97316),
  ),
  NEON_ARENA(
    displayName = "Neon Stage",
    materialKind = PbrMaterialKind.METAL,
    bgTop = Color(0xFF09051A),
    bgBot = Color(0xFF170B3B),
    courtTint = Color(0xFF1E1B4B),
    ropeColor = Color(0xFF22D3EE),
    goldAccent = Color(0xFFFACC15),
    dangerColor = Color(0xFFF43F5E),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFE879F9),
  ),
}

data class JumpRopeSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: JumpRopeVariant = JumpRopeVariant.DOUBLE_DUTCH_TWIST,
  val tempo: JumpRopeTempo = JumpRopeTempo.ARCADE,
  val paletteId: JumpRopePaletteId = JumpRopePaletteId.SCHOOLYARD_BLACKTOP,
  val startingLives: Int = 3,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class JumpRopeStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestStreak: Int = 0,
)
