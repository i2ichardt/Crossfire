package com.example.model

import androidx.compose.ui.graphics.Color

enum class HoopsVariant(
  val displayName: String,
  val subtitle: String,
) {
  CLASSIC_ARCADE(
    displayName = "Classic Arcade",
    subtitle = "Steady hoop early, then sliding Clutch Hoop in the final 15s! Every 5th ball is a 2× Money Ball.",
  ),
  MOVING_HOOP(
    displayName = "Moving Hoop",
    subtitle = "Backboard glides smoothly left & right from the opening buzzer — lead the hoop with your arrow!",
  ),
  MONEY_BLITZ(
    displayName = "Money Blitz",
    subtitle = "Faster arrow sweep, sliding hoop & a 2× Gold Money Ball every 3rd shot for huge comeback runs!",
  ),
}

enum class HoopsTimerOption(
  val displayName: String,
  val seconds: Int,
) {
  BLITZ_45("45s Blitz", 45),
  ARCADE_60("60s Arcade", 60),
  MARATHON_90("90s Pro", 90),
}

enum class HoopsSpeedTier(
  val displayName: String,
  val arrowSpeedDegPerSec: Float,
) {
  CHILL("Steady", 72f),
  ARCADE("Arcade", 104f),
  TURBO("Turbo", 142f),
}

enum class HoopsPaletteId(
  val displayName: String,
  val bgTop: Color,
  val bgBot: Color,
  val cageTint: Color,
  val backboardTint: Color,
  val rimColor: Color,
  val ballOrange: Color,
  val moneyGold: Color,
  val p1Color: Color,
  val p2Color: Color,
  val ledAccent: Color,
) {
  BOARDWALK_NEON(
    displayName = "Boardwalk",
    bgTop = Color(0xFF1A0B1E),
    bgBot = Color(0xFF0B0D17),
    cageTint = Color(0x33F97316),
    backboardTint = Color(0x28FFFFFF),
    rimColor = Color(0xFFFF4D2D),
    ballOrange = Color(0xFFF97316),
    moneyGold = Color(0xFFFACC15),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
    ledAccent = Color(0xFFFACC15),
  ),
  CYBER_COURT(
    displayName = "Cyber",
    bgTop = Color(0xFF071326),
    bgBot = Color(0xFF040712),
    cageTint = Color(0x3322D3EE),
    backboardTint = Color(0x2838BDF8),
    rimColor = Color(0xFFE879F9),
    ballOrange = Color(0xFFFB923C),
    moneyGold = Color(0xFFFDE047),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFE879F9),
    ledAccent = Color(0xFF22D3EE),
  ),
  HARDWOOD_PRO(
    displayName = "Hardwood",
    bgTop = Color(0xFF2A180E),
    bgBot = Color(0xFF140B06),
    cageTint = Color(0x33F59E0B),
    backboardTint = Color(0x30FEF3C7),
    rimColor = Color(0xFFEF4444),
    ballOrange = Color(0xFFEA580C),
    moneyGold = Color(0xFFFBBF24),
    p1Color = Color(0xFF60A5FA),
    p2Color = Color(0xFFFB7185),
    ledAccent = Color(0xFFF59E0B),
  ),
  STREET_DUSK(
    displayName = "Dusk",
    bgTop = Color(0xFF23113A),
    bgBot = Color(0xFF12081E),
    cageTint = Color(0x33FB7185),
    backboardTint = Color(0x28FBCFE8),
    rimColor = Color(0xFFFB7185),
    ballOrange = Color(0xFFF97316),
    moneyGold = Color(0xFFFDE047),
    p1Color = Color(0xFF2DD4BF),
    p2Color = Color(0xFFFB923C),
    ledAccent = Color(0xFFF472B6),
  ),
}

data class ArcadeHoopsSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val variant: HoopsVariant = HoopsVariant.CLASSIC_ARCADE,
  val timerOption: HoopsTimerOption = HoopsTimerOption.ARCADE_60,
  val speedTier: HoopsSpeedTier = HoopsSpeedTier.ARCADE,
  val paletteId: HoopsPaletteId = HoopsPaletteId.BOARDWALK_NEON,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class ArcadeHoopsStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val highScore: Int = 0,
  val totalSwishes: Int = 0,
  val totalMatches: Int = 0,
)
