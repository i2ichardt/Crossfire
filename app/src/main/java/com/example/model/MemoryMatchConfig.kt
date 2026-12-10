package com.example.model

import androidx.compose.ui.graphics.Color

enum class MemoryGridTier(
  val displayName: String,
  val ageLabel: String,
  val cols: Int,
  val rows: Int,
  val mismatchRevealSec: Float,
  val lookalikeSymbols: Boolean,
  val subtitle: String,
) {
  KIDS_3X2(
    displayName = "Kids 3×2",
    ageLabel = "KIDS",
    cols = 3,
    rows = 2,
    mismatchRevealSec = 1.25f,
    lookalikeSymbols = false,
    subtitle = "3 giant colorful pairs with generous peek time — ideal for young kids.",
  ),
  JUNIOR_4X3(
    displayName = "Junior 4×3",
    ageLabel = "JUNIOR",
    cols = 4,
    rows = 3,
    mismatchRevealSec = 1.05f,
    lookalikeSymbols = false,
    subtitle = "6 cheerful icon pairs for family warm-up rounds.",
  ),
  CLASSIC_4X4(
    displayName = "Classic 4×4",
    ageLabel = "CLASSIC",
    cols = 4,
    rows = 4,
    mismatchRevealSec = 0.85f,
    lookalikeSymbols = false,
    subtitle = "8 classic concentration pairs on a balanced 4×4 deck.",
  ),
  ADULT_4X5(
    displayName = "Adult 4×5",
    ageLabel = "ADULT",
    cols = 4,
    rows = 5,
    mismatchRevealSec = 0.65f,
    lookalikeSymbols = true,
    subtitle = "10 pairs with faster flips and closely related color-coded shapes.",
  ),
  MASTER_4X6(
    displayName = "Master 4×6",
    ageLabel = "EXPERT",
    cols = 4,
    rows = 6,
    mismatchRevealSec = 0.50f,
    lookalikeSymbols = true,
    subtitle = "12 pairs, brief flashes & subtle geometric twins for sharp adult memory!",
  ),
}

enum class MemoryMatchVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_PAIRS(
    "Classic Pairs",
    "Flip 2 cards — match a pair to claim it and keep your turn! Most pairs wins.",
  ),
  COMBO_POINTS(
    "Combo Streak",
    "Chain back-to-back matches for 100 · 200 · 300+ multiplier points!",
  ),
}

enum class MemoryTurnMode(
  val displayName: String,
  val subtitle: String,
) {
  ROTATE_TO_FACE(
    "Rotate 180°",
    "Card deck rotates 180° on turn switch so each player sees cards upright.",
  ),
  PASS_AND_PLAY(
    "Pass & Play",
    "Fixed upright deck — pass the device between players on missed pairs.",
  ),
}

enum class MemoryPaletteId(
  val displayName: String,
  val bgTop: Color,
  val bgBot: Color,
  val cardBack: Color,
  val cardBackBorder: Color,
  val cardFace: Color,
  val p1Color: Color,
  val p2Color: Color,
  val goldAccent: Color,
) {
  STORYBOOK_WOOD(
    displayName = "Storybook",
    bgTop = Color(0xFF1A1423),
    bgBot = Color(0xFF2D1E3E),
    cardBack = Color(0xFF3B2854),
    cardBackBorder = Color(0xFFFACC15),
    cardFace = Color(0xFFFFFBF2),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
    goldAccent = Color(0xFFFACC15),
  ),
  PLAYROOM_BRIGHT(
    displayName = "Playroom",
    bgTop = Color(0xFF0B2545),
    bgBot = Color(0xFF13315C),
    cardBack = Color(0xFF1D4ED8),
    cardBackBorder = Color(0xFF60A5FA),
    cardFace = Color(0xFFF8FAFC),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFF97316),
    goldAccent = Color(0xFFFDE047),
  ),
  MIDNIGHT_FELT(
    displayName = "Casino Felt",
    bgTop = Color(0xFF042419),
    bgBot = Color(0xFF083D2B),
    cardBack = Color(0xFF065F46),
    cardBackBorder = Color(0xFF34D399),
    cardFace = Color(0xFFFAF5FF),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF472B6),
    goldAccent = Color(0xFFFBBF24),
  ),
  SLATE_MONO(
    displayName = "Studio",
    bgTop = Color(0xFF0F172A),
    bgBot = Color(0xFF1E293B),
    cardBack = Color(0xFF334155),
    cardBackBorder = Color(0xFF94A3B8),
    cardFace = Color(0xFFF1F5F9),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFA78BFA),
    goldAccent = Color(0xFFFDE047),
  ),
}

data class MemoryMatchSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val gridTier: MemoryGridTier = MemoryGridTier.CLASSIC_4X4,
  val variant: MemoryMatchVariant = MemoryMatchVariant.CLASSIC_PAIRS,
  val turnMode: MemoryTurnMode = MemoryTurnMode.PASS_AND_PLAY,
  val paletteId: MemoryPaletteId = MemoryPaletteId.STORYBOOK_WOOD,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val openingPeek: Boolean = false,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class MemoryMatchStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalPairsFound: Int = 0,
)
