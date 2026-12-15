package com.example.model

import androidx.compose.ui.graphics.Color

enum class BossArenaVariant(
  val displayName: String,
  val subtitle: String,
) {
  CENTRAL_TITAN(
    displayName = "Central Boss",
    subtitle = "Shared battlefield! Giant Boss hovers in the middle firing mirrored barrages toward both rivals.",
  ),
  TWIN_CHAMBERS(
    displayName = "Twin Chambers",
    subtitle = "Split bullet-hell arenas — both players face identical synced Boss patterns top-to-bottom.",
  ),
}

enum class BossFightSpeed(
  val displayName: String,
  val speedMult: Float,
  val subtitle: String,
) {
  STEADY("Standard", speedMult = 0.86f, subtitle = "Readable bullet-hell patterns with crisp telegraph gaps."),
  OVERDRIVE("Overdrive", speedMult = 1.05f, subtitle = "Snappy arcade boss cadence and fast sweeping lasers."),
  BULLET_STORM("Bullet Storm", speedMult = 1.26f, subtitle = "High-velocity onslaught from Wave 1 — pure survival!"),
}

enum class BossBarragePaletteId(
  val displayName: String,
  val arenaTop: Color,
  val arenaBot: Color,
  val railColor: Color,
  val bossArmor: Color,
  val bossCore: Color,
  val orbColor: Color,
  val meteorColor: Color,
  val laserColor: Color,
  val p1Color: Color,
  val p2Color: Color,
) {
  CYBER_CITADEL(
    displayName = "Cyber Citadel",
    arenaTop = Color(0xFF090E1A),
    arenaBot = Color(0xFF111827),
    railColor = Color(0xFF1E293B),
    bossArmor = Color(0xFF334155),
    bossCore = Color(0xFFFACC15),
    orbColor = Color(0xFFFB923C),
    meteorColor = Color(0xFFF43F5E),
    laserColor = Color(0xFFEF4444),
    p1Color = Color(0xFF00E5FF),
    p2Color = Color(0xFFFF2A85),
  ),
  MAGMA_FOUNDRY(
    displayName = "Magma Forge",
    arenaTop = Color(0xFF160D0B),
    arenaBot = Color(0xFF261410),
    railColor = Color(0xFF451A03),
    bossArmor = Color(0xFF572212),
    bossCore = Color(0xFFFDE047),
    orbColor = Color(0xFF38BDF8),
    meteorColor = Color(0xFFFB7185),
    laserColor = Color(0xFFFF453A),
    p1Color = Color(0xFFF97316),
    p2Color = Color(0xFFA855F7),
  ),
  VOID_REACTOR(
    displayName = "Void Reactor",
    arenaTop = Color(0xFF0B071E),
    arenaBot = Color(0xFF17103B),
    railColor = Color(0xFF2E1065),
    bossArmor = Color(0xFF3B0764),
    bossCore = Color(0xFFFBBF24),
    orbColor = Color(0xFFC084FC),
    meteorColor = Color(0xFFF472B6),
    laserColor = Color(0xFFF43F5E),
    p1Color = Color(0xFF10B981),
    p2Color = Color(0xFFF43F5E),
  ),
  TITANIUM_MECH(
    displayName = "Titanium Mech",
    arenaTop = Color(0xFF131922),
    arenaBot = Color(0xFF1E293B),
    railColor = Color(0xFF334155),
    bossArmor = Color(0xFF475569),
    bossCore = Color(0xFFFEF08A),
    orbColor = Color(0xFF34D399),
    meteorColor = Color(0xFFF97316),
    laserColor = Color(0xFFEF4444),
    p1Color = Color(0xFF3B82F6),
    p2Color = Color(0xFFF59E0B),
  ),
}

data class BossBarrageSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: BossArenaVariant = BossArenaVariant.CENTRAL_TITAN,
  val speedTier: BossFightSpeed = BossFightSpeed.OVERDRIVE,
  val paletteId: BossBarragePaletteId = BossBarragePaletteId.CYBER_CITADEL,
  val startingLives: Int = 3,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class BossBarrageStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val bestSurvivalSec: Int = 0,
)
