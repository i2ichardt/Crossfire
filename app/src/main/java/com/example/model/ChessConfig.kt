package com.example.model

import androidx.compose.ui.graphics.Color

enum class ChessTimeControl(
  val displayName: String,
  val subtitle: String,
  val initialSeconds: Int,
) {
  UNLIMITED("Casual", "No clock limit", 0),
  BLITZ_3("3 Min", "Fast 3+0 Blitz", 180),
  RAPID_5("5 Min", "5+0 Rapid duel", 300),
  CLASSIC_10("10 Min", "10+0 Classical", 600),
}

enum class ChessTurnView(
  val displayName: String,
  val subtitle: String,
) {
  FIXED_BOARD("Face-to-Face", "Classic tabletop view — White at bottom, Black at top"),
  FLIP_180_TURNS("180° Auto-Flip", "Rotates the full board to face the active player each turn"),
}

enum class ChessPaletteId(
  val displayName: String,
  val venueBg: Color,
  val venueBgEnd: Color,
  val frameWood: Color,
  val lightSquare: Color,
  val darkSquare: Color,
  val accentGold: Color,
  val lastMoveTint: Color,
  val selectedTint: Color,
  val whitePieceFill: Color,
  val whitePieceStroke: Color,
  val blackPieceFill: Color,
  val blackPieceStroke: Color,
) {
  TOURNAMENT_WALNUT(
    displayName = "Walnut",
    venueBg = Color(0xFF1A120C),
    venueBgEnd = Color(0xFF2E1E14),
    frameWood = Color(0xFF4A2E1B),
    lightSquare = Color(0xFFF0D9B5),
    darkSquare = Color(0xFFB58863),
    accentGold = Color(0xFFFACC15),
    lastMoveTint = Color(0x66FACC15),
    selectedTint = Color(0x7738BDF8),
    whitePieceFill = Color(0xFFFFFBF0),
    whitePieceStroke = Color(0xFF271C14),
    blackPieceFill = Color(0xFF1F242D),
    blackPieceStroke = Color(0xFFE5D7C3),
  ),
  EMERALD_STAUNTON(
    displayName = "Club Green",
    venueBg = Color(0xFF0A1F17),
    venueBgEnd = Color(0xFF123528),
    frameWood = Color(0xFF1F4D3B),
    lightSquare = Color(0xFFEEEED2),
    darkSquare = Color(0xFF769656),
    accentGold = Color(0xFFFDE047),
    lastMoveTint = Color(0x66FDE047),
    selectedTint = Color(0x7738BDF8),
    whitePieceFill = Color(0xFFFFFDF7),
    whitePieceStroke = Color(0xFF1A241E),
    blackPieceFill = Color(0xFF1C2329),
    blackPieceStroke = Color(0xFFDAE6D8),
  ),
  MARBLE_ROYAL(
    displayName = "Marble",
    venueBg = Color(0xFF121826),
    venueBgEnd = Color(0xFF1E293B),
    frameWood = Color(0xFF334155),
    lightSquare = Color(0xFFE2E8F0),
    darkSquare = Color(0xFF64748B),
    accentGold = Color(0xFF38BDF8),
    lastMoveTint = Color(0x6638BDF8),
    selectedTint = Color(0x77FACC15),
    whitePieceFill = Color(0xFFFFFFFF),
    whitePieceStroke = Color(0xFF0F172A),
    blackPieceFill = Color(0xFF0F172A),
    blackPieceStroke = Color(0xFFCBD5E1),
  ),
  MIDNIGHT_OBSIDIAN(
    displayName = "Obsidian",
    venueBg = Color(0xFF090910),
    venueBgEnd = Color(0xFF181426),
    frameWood = Color(0xFF2D2545),
    lightSquare = Color(0xFFD6CEE8),
    darkSquare = Color(0xFF5B4B8A),
    accentGold = Color(0xFFF59E0B),
    lastMoveTint = Color(0x66F59E0B),
    selectedTint = Color(0x7722D3EE),
    whitePieceFill = Color(0xFFFAF5FF),
    whitePieceStroke = Color(0xFF1E1433),
    blackPieceFill = Color(0xFF171324),
    blackPieceStroke = Color(0xFFE9D5FF),
  ),
}

data class ChessSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val timeControl: ChessTimeControl = ChessTimeControl.RAPID_5,
  val turnView: ChessTurnView = ChessTurnView.FIXED_BOARD,
  val paletteId: ChessPaletteId = ChessPaletteId.TOURNAMENT_WALNUT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val showLegalHints: Boolean = true,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class ChessStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val draws: Int = 0,
  val totalMatches: Int = 0,
  val checkmates: Int = 0,
)
