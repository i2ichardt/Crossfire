package com.example.model

import androidx.compose.ui.graphics.Color

enum class HangmanWordSource(
  val displayName: String,
  val subtitle: String,
) {
  HOST_CUSTOM("Host Word", "A non-player sets a secret category & word"),
  CPU_CATEGORY("CPU 50-Word Bank", "CPU picks from 50 curated words in your category"),
}

enum class HangmanPlayStyle(
  val displayName: String,
  val subtitle: String,
) {
  SOLO("1P Solo", "Guess the secret word before 6 misses"),
  COMPETITIVE_2P("2P Versus", "Take turns guessing — points per letter & solve bonus!"),
  COOP_2P("2P Co-Op", "Team up to solve words together before 6 misses"),
}

enum class HangmanCategory(
  val displayName: String,
  val badge: String,
) {
  ANIMALS("Animals", "50 words"),
  FOOD_DRINK("Food & Drink", "50 words"),
  MOVIES_TV("Movies & TV", "50 words"),
  WORLD_PLACES("World Places", "50 words"),
  SCIENCE_SPACE("Science & Space", "50 words"),
  SPORTS_GAMES("Sports & Games", "50 words"),
}

enum class HangmanPaletteId(
  val displayName: String,
  val subtitle: String,
  val bgTop: Color,
  val bgBottom: Color,
  val boardSurface: Color,
  val boardBorder: Color,
  val inkPrimary: Color,
  val inkMuted: Color,
  val gallowsWood: Color,
  val accentGold: Color,
  val p1Color: Color,
  val p2Color: Color,
  val hitGreen: Color,
  val missRed: Color,
) {
  CHALKBOARD_CLASSIC(
    displayName = "Chalkboard Studio",
    subtitle = "Forest slate · Warm chalk · Gold trim",
    bgTop = Color(0xFF10241D),
    bgBottom = Color(0xFF0A1612),
    boardSurface = Color(0xFF173329),
    boardBorder = Color(0xFFD4A359),
    inkPrimary = Color(0xFFF8FAFC),
    inkMuted = Color(0xFFA7C4B5),
    gallowsWood = Color(0xFFE0B06A),
    accentGold = Color(0xFFF5C451),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFB7185),
    hitGreen = Color(0xFF34D399),
    missRed = Color(0xFFF43F5E),
  ),
  PARLOR_INK(
    displayName = "Parlor Notebook",
    subtitle = "Deep navy · Cream paper · Amber",
    bgTop = Color(0xFF131B2E),
    bgBottom = Color(0xFF0B101D),
    boardSurface = Color(0xFF1D2942),
    boardBorder = Color(0xFF60A5FA),
    inkPrimary = Color(0xFFF1F5F9),
    inkMuted = Color(0xFF94A3B8),
    gallowsWood = Color(0xFFCBD5E1),
    accentGold = Color(0xFFFBBF24),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFC084FC),
    hitGreen = Color(0xFF4ADE80),
    missRed = Color(0xFFFB7185),
  ),
  NEON_ARCADE(
    displayName = "Midnight Arcade",
    subtitle = "Obsidian · Electric cyan · Magenta",
    bgTop = Color(0xFF140F29),
    bgBottom = Color(0xFF090614),
    boardSurface = Color(0xFF1E163B),
    boardBorder = Color(0xFF38BDF8),
    inkPrimary = Color(0xFFFFFFFF),
    inkMuted = Color(0xFFA5B4FC),
    gallowsWood = Color(0xFF38BDF8),
    accentGold = Color(0xFFFDE047),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFF472B6),
    hitGreen = Color(0xFF2DD4BF),
    missRed = Color(0xFFFF4D6D),
  ),
  WESTERN_TIMBER(
    displayName = "Saloon Timber",
    subtitle = "Walnut · Brass · Sunset copper",
    bgTop = Color(0xFF291810),
    bgBottom = Color(0xFF160C08),
    boardSurface = Color(0xFF3B2418),
    boardBorder = Color(0xFFE59A4B),
    inkPrimary = Color(0xFFFFF7ED),
    inkMuted = Color(0xFFD6B49A),
    gallowsWood = Color(0xFFE5A45C),
    accentGold = Color(0xFFFBBF24),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFB923C),
    hitGreen = Color(0xFF4ADE80),
    missRed = Color(0xFFEF4444),
  ),
}

data class HangmanSettings(
  val wordSource: HangmanWordSource = HangmanWordSource.CPU_CATEGORY,
  val playStyle: HangmanPlayStyle = HangmanPlayStyle.COMPETITIVE_2P,
  val category: HangmanCategory = HangmanCategory.ANIMALS,
  val targetRounds: Int = 3,
  val hintsEnabled: Boolean = true,
  val paletteId: HangmanPaletteId = HangmanPaletteId.CHALKBOARD_CLASSIC,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class HangmanStats(
  val wordsSolved: Int = 0,
  val wordsMissed: Int = 0,
  val hostGamesPlayed: Int = 0,
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val bestStreak: Int = 0,
  val totalMatches: Int = 0,
)
