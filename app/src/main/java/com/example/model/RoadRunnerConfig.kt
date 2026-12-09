package com.example.model

import androidx.compose.ui.graphics.Color

enum class RoadCourseId(
  val displayName: String,
  val subtitle: String,
  val roadHalfWidth: Float,
  val baseSpeed: Float,
  val speedRamp: Float,
  val curveAmp: Float,
  val obstacleGap: Float,
) {
  HIGHWAY_SPRINT(
    displayName = "Highway Sprint",
    subtitle = "Wide asphalt · smooth sweeping S-curves",
    roadHalfWidth = 0.185f,
    baseSpeed = 0.44f,
    speedRamp = 0.022f,
    curveAmp = 0.23f,
    obstacleGap = 0.88f,
  ),
  CANYON_SWITCHBACK(
    displayName = "Canyon Switchback",
    subtitle = "Winding bends · tighter road & rock hazards",
    roadHalfWidth = 0.155f,
    baseSpeed = 0.48f,
    speedRamp = 0.026f,
    curveAmp = 0.29f,
    obstacleGap = 0.76f,
  ),
  NEON_OVERDRIVE(
    displayName = "Overdrive Chicane",
    subtitle = "Fast tarmac · sharp slaloms & barrier gates",
    roadHalfWidth = 0.145f,
    baseSpeed = 0.54f,
    speedRamp = 0.032f,
    curveAmp = 0.30f,
    obstacleGap = 0.68f,
  ),
}

enum class RoadRunnerPaletteId(
  val displayName: String,
  val subtitle: String,
  val shoulderColor: Color,
  val roadColor: Color,
  val edgeStripeColor: Color,
  val p1Color: Color,
  val p2Color: Color,
  val obstacleColor: Color,
) {
  MIDNIGHT_HIGHWAY(
    displayName = "Midnight Hwy",
    subtitle = "Asphalt · Gold Lines · Cyan vs Magenta",
    shoulderColor = Color(0xFF0A0F1A),
    roadColor = Color(0xFF1F2737),
    edgeStripeColor = Color(0xFFFACC15),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2E88),
    obstacleColor = Color(0xFFF97316),
  ),
  DESERT_CANYON(
    displayName = "Red Canyon",
    subtitle = "Terracotta · Slate · Mint vs Orange",
    shoulderColor = Color(0xFF2D160C),
    roadColor = Color(0xFF2B2E36),
    edgeStripeColor = Color(0xFFFDE047),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFFB923C),
    obstacleColor = Color(0xFFEF4444),
  ),
  CYBER_TRACK(
    displayName = "Cyber Grid",
    subtitle = "Deep Navy · Carbon · Emerald vs Rose",
    shoulderColor = Color(0xFF061224),
    roadColor = Color(0xFF11223A),
    edgeStripeColor = Color(0xFF38BDF8),
    p1Color = Color(0xFF10B981),
    p2Color = Color(0xFFF43F5E),
    obstacleColor = Color(0xFFF59E0B),
  ),
  SUNSET_STRIP(
    displayName = "Sunset Strip",
    subtitle = "Plum · Tarmac · Sky vs Amber",
    shoulderColor = Color(0xFF1D0E26),
    roadColor = Color(0xFF261E34),
    edgeStripeColor = Color(0xFFF472B6),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFFBBF24),
    obstacleColor = Color(0xFFEF4444),
  ),
}

data class RoadRunnerSettings(
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
  val courseId: RoadCourseId = RoadCourseId.HIGHWAY_SPRINT,
  val paletteId: RoadRunnerPaletteId = RoadRunnerPaletteId.MIDNIGHT_HIGHWAY,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetRounds: Int = 3, // 1, 3, or 5
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class RoadRunnerStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestSurvivalSec: Int = 0,
)
