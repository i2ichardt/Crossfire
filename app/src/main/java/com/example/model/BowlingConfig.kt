package com.example.model

import androidx.compose.ui.graphics.Color

enum class BowlingTurnMode(
  val displayName: String,
  val subtitle: String,
) {
  ROTATE_TO_FACE(
    "Rotate 180°",
    "Bowling alley smoothly rotates 180° on each bowler's turn for face-to-face play!",
  ),
  PASS_AND_PLAY(
    "Pass & Play",
    "Fixed upright lane — pass the phone or tablet between bowlers each frame.",
  ),
}

enum class BowlingFrameCount(
  val displayName: String,
  val frames: Int,
) {
  QUICK_3("3 Frames", 3),
  HALF_5("5 Frames", 5),
  FULL_10("10 Frames", 10),
}

enum class BowlingVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_TEN_PIN(
    "Classic 10-Pin",
    "Authentic alleys with open gutters, hook spin, strikes, spares & 10th-frame bonus balls!",
  ),
  BUMPER_ARCADE(
    "Bumper Rails",
    "Spring-loaded side bumpers replace gutters for wild bank shots and huge scores!",
  ),
}

enum class BowlingPaletteId(
  val displayName: String,
  val venueBg: Color,
  val laneWood: Color,
  val lanePlankAlt: Color,
  val gutterColor: Color,
  val pinDeck: Color,
  val p1Ball: Color,
  val p2Ball: Color,
  val strikeGold: Color,
) {
  COSMIC_LANES(
    displayName = "Cosmic",
    venueBg = Color(0xFF090D1A),
    laneWood = Color(0xFF172554),
    lanePlankAlt = Color(0xFF1E3A8A),
    gutterColor = Color(0xFF050811),
    pinDeck = Color(0xFF0F172A),
    p1Ball = Color(0xFF22D3EE),
    p2Ball = Color(0xFFFF2A85),
    strikeGold = Color(0xFFFACC15),
  ),
  CLASSIC_MAPLE(
    displayName = "Maple",
    venueBg = Color(0xFF1F140E),
    laneWood = Color(0xFFD9A05B),
    lanePlankAlt = Color(0xFFC88B44),
    gutterColor = Color(0xFF3B1D12),
    pinDeck = Color(0xFF78350F),
    p1Ball = Color(0xFF2563EB),
    p2Ball = Color(0xFFDC2626),
    strikeGold = Color(0xFFFBBF24),
  ),
  RETRO_70S(
    displayName = "Retro 70s",
    venueBg = Color(0xFF231520),
    laneWood = Color(0xFFE0B46E),
    lanePlankAlt = Color(0xFFC99850),
    gutterColor = Color(0xFF4C1D42),
    pinDeck = Color(0xFF831843),
    p1Ball = Color(0xFF14B8A6),
    p2Ball = Color(0xFFF97316),
    strikeGold = Color(0xFFFDE047),
  ),
  PRO_TOUR(
    displayName = "Pro Tour",
    venueBg = Color(0xFF0B1320),
    laneWood = Color(0xFFB4834D),
    lanePlankAlt = Color(0xFFA0703B),
    gutterColor = Color(0xFF1E293B),
    pinDeck = Color(0xFF0F172A),
    p1Ball = Color(0xFF38BDF8),
    p2Ball = Color(0xFFFB7185),
    strikeGold = Color(0xFFFEF08A),
  ),
}

data class BowlingSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val turnMode: BowlingTurnMode = BowlingTurnMode.ROTATE_TO_FACE,
  val frameCount: BowlingFrameCount = BowlingFrameCount.HALF_5,
  val variant: BowlingVariant = BowlingVariant.CLASSIC_TEN_PIN,
  val paletteId: BowlingPaletteId = BowlingPaletteId.COSMIC_LANES,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class BowlingStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalStrikes: Int = 0,
  val highScore: Int = 0,
)
