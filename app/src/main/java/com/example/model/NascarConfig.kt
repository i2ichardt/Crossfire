package com.example.model

import androidx.compose.ui.graphics.Color

enum class NascarTrackId(
  val displayName: String,
  val subtitle: String,
  val milesLabel: String,
) {
  DAYTONA_TRI_OVAL(
    displayName = "Daytona 500",
    subtitle = "Fast tri-oval superspeedway with huge slipstream drafting",
    milesLabel = "2.5 MI",
  ),
  BRISTOL_BULLRING(
    displayName = "Bristol Bowl",
    subtitle = "Tight high-banked short track with non-stop pack traffic",
    milesLabel = "0.5 MI",
  ),
  DARLINGTON_EGG(
    displayName = "Darlington",
    subtitle = "Asymmetric speedway — tight Turn 1-2, sweeping Turn 3-4",
    milesLabel = "1.37 MI",
  ),
}

enum class NascarPaletteId(
  val displayName: String,
  val subtitle: String,
  val stadiumBg: Color,
  val infieldColor: Color,
  val asphaltColor: Color,
  val wallAccent: Color,
  val p1CarColor: Color,
  val p2CarColor: Color,
) {
  DAYTONA_NIGHT(
    displayName = "Daytona Night",
    subtitle = "Midnight Asphalt · Amber SAFER · Cyan vs Red",
    stadiumBg = Color(0xFF0A0D16),
    infieldColor = Color(0xFF132A1C),
    asphaltColor = Color(0xFF232734),
    wallAccent = Color(0xFFF59E0B),
    p1CarColor = Color(0xFF00E5FF),
    p2CarColor = Color(0xFFFF2E63),
  ),
  CLASSIC_CUP(
    displayName = "90s Cup",
    subtitle = "Slate Track · Crimson Curb · Cobalt vs Gold",
    stadiumBg = Color(0xFF11151C),
    infieldColor = Color(0xFF1B3522),
    asphaltColor = Color(0xFF2B303A),
    wallAccent = Color(0xFFEF4444),
    p1CarColor = Color(0xFF3B82F6),
    p2CarColor = Color(0xFFFACC15),
  ),
  SUNSET_SPEEDWAY(
    displayName = "Sunset Oval",
    subtitle = "Dusk Charcoal · Sunset Orange · Emerald vs Violet",
    stadiumBg = Color(0xFF191116),
    infieldColor = Color(0xFF24301B),
    asphaltColor = Color(0xFF2E262E),
    wallAccent = Color(0xFFF97316),
    p1CarColor = Color(0xFF10B981),
    p2CarColor = Color(0xFFC084FC),
  ),
  CARBON_GT(
    displayName = "Carbon GT",
    subtitle = "Stealth Black · Mint Wall · Yellow vs Coral",
    stadiumBg = Color(0xFF07090D),
    infieldColor = Color(0xFF102421),
    asphaltColor = Color(0xFF1C2029),
    wallAccent = Color(0xFF34D399),
    p1CarColor = Color(0xFFFDE047),
    p2CarColor = Color(0xFFFB7185),
  ),
}

enum class NascarFuelMode(
  val displayName: String,
  val subtitle: String,
  val burnMultiplier: Float,
) {
  STRATEGY("Fuel Strategy", "Refuel stops required (~7 laps/tank)", 1.0f),
  ENDURANCE("Heavy Burn", "Aggressive burn (~4.5 laps/tank)", 1.55f),
  SPRINT("Light Burn", "Conserve or 1 late stop (~11 laps/tank)", 0.65f),
}

enum class NascarFuelMix(val label: String, val powerMult: Float, val burnMult: Float) {
  RICH("RICH", 1.0f, 1.0f),
  ECO("ECO", 0.87f, 0.54f),
}

data class NascarSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val trackId: NascarTrackId = NascarTrackId.DAYTONA_TRI_OVAL,
  val paletteId: NascarPaletteId = NascarPaletteId.DAYTONA_NIGHT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val totalLaps: Int = 12,
  val fuelMode: NascarFuelMode = NascarFuelMode.STRATEGY,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class NascarStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalRaces: Int = 0,
  val totalPitStops: Int = 0,
)
