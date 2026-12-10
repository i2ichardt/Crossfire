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
  val level: Int,
  val displayName: String,
  val description: String,
  val reactionIntervalSec: Float,
  val aimJitterRad: Float,
  val leadFactor: Float,
  val obstacleAvoidance: Boolean,
  val minFireIntervalSec: Float,
) {
  LVL_1(1, "Casual", "Ultra-relaxed pace & frequent openings", 0.50f, 0.28f, 0.08f, false, 0.48f),
  LVL_2(2, "Novice", "Slow reactions & wide aim spread", 0.42f, 0.24f, 0.16f, false, 0.42f),
  ROOKIE(3, "Rookie", "Easy pace with occasional blunders", 0.35f, 0.20f, 0.26f, false, 0.36f),
  LVL_4(4, "Easy", "Gentle warm-up & forgiving timing", 0.29f, 0.16f, 0.38f, false, 0.31f),
  CHALLENGER(5, "Balanced", "Fair everyday pace & aim", 0.23f, 0.12f, 0.52f, true, 0.26f),
  LVL_6(6, "Steady", "Consistent defense & smarter tracking", 0.18f, 0.09f, 0.64f, true, 0.22f),
  LVL_7(7, "Tough", "Sharp timing & steady pressure", 0.14f, 0.068f, 0.76f, true, 0.19f),
  LVL_8(8, "Hard", "Fast tactical play & tight aim", 0.11f, 0.048f, 0.86f, true, 0.165f),
  LVL_9(9, "Expert", "Near-pro reflex & crisp prediction", 0.08f, 0.032f, 0.94f, true, 0.145f),
  ACE(10, "Ace", "Peak speed & pinpoint precision", 0.06f, 0.022f, 1.0f, true, 0.132f),
  ;

  /** Normalized difficulty in [0f, 1f] across all 10 slider stops. */
  val skill: Float
    get() = (level - 1) / 9f

  /** Smoothly interpolates between easiest (level 1) and hardest (level 10) values. */
  fun lerp(atLevel1: Float, atLevel10: Float): Float = atLevel1 + (atLevel10 - atLevel1) * skill

  companion object {
    fun fromLevel(level: Int): CpuDifficulty =
      entries[(level - 1).coerceIn(0, entries.lastIndex)]
  }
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
