package com.example.model

import androidx.compose.ui.graphics.Color

enum class GolfTurnMode(
  val displayName: String,
  val subtitle: String,
) {
  ROTATE_TO_FACE(
    "Rotate 180°",
    "Playfield smoothly rotates 180° on each turn so the course faces the active player!",
  ),
  PASS_AND_PLAY(
    "Pass & Play",
    "Fixed upright green — pass the device back and forth between P1 and P2 each stroke.",
  ),
}

enum class MiniGolfCoursePack(
  val displayName: String,
  val holeCount: Int,
  val subtitle: String,
) {
  SPRINT_3("3 Holes", 3, "Quick 3-hole sprint across signature obstacles"),
  CLASSIC_6("6 Holes", 6, "Balanced 6-hole course with bunkers, water & moving gates"),
  TOUR_9("9 Holes", 9, "Full 9-hole championship mini-golf tour"),
}

enum class MiniGolfScoringRule(
  val displayName: String,
  val subtitle: String,
) {
  STROKE_PLAY(
    "Stroke Play",
    "Lowest total strokes across all holes wins the trophy!",
  ),
  MATCH_PLAY(
    "Match Play",
    "Win each hole individually — most holes won takes the match!",
  ),
}

enum class MiniGolfPaletteId(
  val displayName: String,
  val roughBg: Color,
  val fairwayGreen: Color,
  val fairwayLight: Color,
  val wallRail: Color,
  val wallHighlight: Color,
  val sandColor: Color,
  val waterColor: Color,
  val rampColor: Color,
  val p1Ball: Color,
  val p2Ball: Color,
  val flagGold: Color,
) {
  AUGUSTA_GARDEN(
    displayName = "Augusta",
    roughBg = Color(0xFF0D2E1D),
    fairwayGreen = Color(0xFF1E7A45),
    fairwayLight = Color(0xFF289657),
    wallRail = Color(0xFF78350F),
    wallHighlight = Color(0xFFD97706),
    sandColor = Color(0xFFE9C46A),
    waterColor = Color(0xFF0EA5E9),
    rampColor = Color(0xFF34D399),
    p1Ball = Color(0xFF38BDF8),
    p2Ball = Color(0xFFFB7185),
    flagGold = Color(0xFFFACC15),
  ),
  NEON_NIGHTGOLF(
    displayName = "Night Glow",
    roughBg = Color(0xFF070B19),
    fairwayGreen = Color(0xFF102A3A),
    fairwayLight = Color(0xFF153B4E),
    wallRail = Color(0xFF334155),
    wallHighlight = Color(0xFF38BDF8),
    sandColor = Color(0xFFA855F7),
    waterColor = Color(0xFF1D4ED8),
    rampColor = Color(0xFF22D3EE),
    p1Ball = Color(0xFF22D3EE),
    p2Ball = Color(0xFFFF2A85),
    flagGold = Color(0xFFFDE047),
  ),
  PIRATE_COVE(
    displayName = "Cove",
    roughBg = Color(0xFF2D1E12),
    fairwayGreen = Color(0xFF158068),
    fairwayLight = Color(0xFF1D9A7E),
    wallRail = Color(0xFF5C3A21),
    wallHighlight = Color(0xFFF59E0B),
    sandColor = Color(0xFFFDE68A),
    waterColor = Color(0xFF0284C7),
    rampColor = Color(0xFF4ADE80),
    p1Ball = Color(0xFF60A5FA),
    p2Ball = Color(0xFFF97316),
    flagGold = Color(0xFFFBBF24),
  ),
  CANDY_LINKS(
    displayName = "Links",
    roughBg = Color(0xFF2B1035),
    fairwayGreen = Color(0xFF10B981),
    fairwayLight = Color(0xFF34D399),
    wallRail = Color(0xFF831843),
    wallHighlight = Color(0xFFF472B6),
    sandColor = Color(0xFFFED7AA),
    waterColor = Color(0xFF38BDF8),
    rampColor = Color(0xFFA7F3D0),
    p1Ball = Color(0xFF22D3EE),
    p2Ball = Color(0xFFF43F5E),
    flagGold = Color(0xFFFEF08A),
  ),
}

data class MiniGolfSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val turnMode: GolfTurnMode = GolfTurnMode.ROTATE_TO_FACE,
  val coursePack: MiniGolfCoursePack = MiniGolfCoursePack.CLASSIC_6,
  val scoringRule: MiniGolfScoringRule = MiniGolfScoringRule.STROKE_PLAY,
  val paletteId: MiniGolfPaletteId = MiniGolfPaletteId.AUGUSTA_GARDEN,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class MiniGolfStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val holesInOne: Int = 0,
)
