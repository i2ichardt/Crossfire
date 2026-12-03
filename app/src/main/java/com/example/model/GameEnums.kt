package com.example.model

enum class GameMode(val label: String, val subtitle: String) {
  ONE_PLAYER_CPU("1P vs CPU", "Adaptive AI Duel"),
  TWO_PLAYER_LOCAL("2P Local", "Face-to-Face Split"),
}

enum class ArenaTheme(
  val displayName: String,
  val subtitle: String,
  val backgroundHex: Long,
  val p1Hex: Long,
  val p2Hex: Long,
) {
  RETRO_NEON("Retro Neon", "Obsidian · Cyan vs Magenta", 0xFF0B0D17, 0xFF00E5FF, 0xFFFF2A85),
  BRUSHED_STEEL("Brushed Steel", "Slate · Cobalt vs Crimson", 0xFF1C2128, 0xFF3B82F6, 0xFFEF4444),
  CYBER_GRID("Cyber Grid", "Navy · Emerald vs Amber", 0xFF0A192F, 0xFF10B981, 0xFFF59E0B),
  MOLTEN_FORGE("Molten Forge", "Charcoal · Solar vs Violet", 0xFF161012, 0xFFF97316, 0xFFA855F7),
}

enum class PlayfieldId(
  val displayName: String,
  val surfaceName: String,
  val description: String,
) {
  CLASSIC_COURT(
    displayName = "Classic Court",
    surfaceName = "Carbon Weave",
    description = "Open tournament floor with 45° corner bevel deflectors.",
  ),
  TWIN_PILLARS(
    displayName = "Twin Pillars",
    surfaceName = "Brushed Titanium",
    description = "Two heavy alloy pillars flanking center court.",
  ),
  DIAMOND_CHICANE(
    displayName = "Diamond Chicane",
    surfaceName = "Tactical Grid",
    description = "Four diamond pylons forcing bank shots and angled passes.",
  ),
  FORTRESS_GATES(
    displayName = "Fortress Gates",
    surfaceName = "Volcanic Basalt",
    description = "Angled capsule baffle walls & mid-court bollards.",
  ),
  BUMPER_PIT(
    displayName = "Bumper Pit",
    surfaceName = "Arcade Lacquer",
    description = "Four kinetic pinball bumpers with kickback shock-rings.",
  ),
}

enum class CpuDifficulty(
  val displayName: String,
  val description: String,
  val reactionIntervalSec: Float,
  val aimJitterRad: Float,
  val leadFactor: Float,
  val obstacleAvoidance: Boolean,
  val minFireIntervalSec: Float,
) {
  ROOKIE("Rookie", "Relaxed cadence, basic aim", 0.28f, 0.16f, 0.35f, false, 0.27f),
  CHALLENGER("Challenger", "Lead shots & pillar bank-around", 0.14f, 0.065f, 0.80f, true, 0.17f),
  ACE("Ace", "Precision prediction & rapid defense", 0.06f, 0.022f, 1.0f, true, 0.132f),
}

enum class PuckSetup(val displayName: String, val subtitle: String) {
  DUAL_PUCKS("Dual Pucks", "Star + Triangle"),
  SINGLE_POWER_PUCK("Power Puck", "Large Star"),
}

enum class GoalGuardWidth(val displayName: String, val halfMouthWidth: Float) {
  WIDE("Wide", 0.215f),
  STANDARD("Standard", 0.165f),
  NARROW("Narrow", 0.122f),
}

enum class PuckShape {
  STAR,
  TRIANGLE,
}

enum class MatchScreen {
  LOBBY,
  COUNTDOWN,
  PLAYING,
  PAUSED,
  VICTORY,
}
