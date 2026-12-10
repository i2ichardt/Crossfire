package com.example.model

import androidx.compose.ui.graphics.Color

enum class KingGuardVariant(
  val displayName: String,
  val targetWaves: Int,
  val subtitle: String,
) {
  SIEGE_8_WAVES(
    displayName = "8-Wave Siege",
    targetWaves = 8,
    subtitle = "Defend the King through 8 escalating waves and vanquish the Dread Warlord!",
  ),
  ENDLESS_HOLD(
    displayName = "Endless Horde",
    targetWaves = 999,
    subtitle = "Endless escalating horde waves — stack upgrades & chase the highest kill score!",
  ),
}

enum class KingGuardPaletteId(
  val displayName: String,
  val courtyardBg: Color,
  val turfAlt: Color,
  val wallStone: Color,
  val keepColor: Color,
  val p1Hero: Color,
  val p2Hero: Color,
  val kingGold: Color,
  val enemyRed: Color,
) {
  ROYAL_CITADEL(
    displayName = "Citadel",
    courtyardBg = Color(0xFF1E293B),
    turfAlt = Color(0xFF273549),
    wallStone = Color(0xFF475569),
    keepColor = Color(0xFF334155),
    p1Hero = Color(0xFF38BDF8),
    p2Hero = Color(0xFF34D399),
    kingGold = Color(0xFFFACC15),
    enemyRed = Color(0xFFEF4444),
  ),
  EMERALD_KEEP(
    displayName = "Forest Keep",
    courtyardBg = Color(0xFF142D1E),
    turfAlt = Color(0xFF1A3A27),
    wallStone = Color(0xFF57534E),
    keepColor = Color(0xFF44403C),
    p1Hero = Color(0xFF60A5FA),
    p2Hero = Color(0xFFFBBF24),
    kingGold = Color(0xFFFDE047),
    enemyRed = Color(0xFFF43F5E),
  ),
  DUSK_BASTION(
    displayName = "Dusk Bastion",
    courtyardBg = Color(0xFF24142C),
    turfAlt = Color(0xFF311B3C),
    wallStone = Color(0xFF4C3A5B),
    keepColor = Color(0xFF3E2D4D),
    p1Hero = Color(0xFF22D3EE),
    p2Hero = Color(0xFFFB7185),
    kingGold = Color(0xFFFACC15),
    enemyRed = Color(0xFFF97316),
  ),
  EMBER_FORTRESS(
    displayName = "Ashen Keep",
    courtyardBg = Color(0xFF261714),
    turfAlt = Color(0xFF331F1B),
    wallStone = Color(0xFF57443F),
    keepColor = Color(0xFF44332F),
    p1Hero = Color(0xFF38BDF8),
    p2Hero = Color(0xFFA78BFA),
    kingGold = Color(0xFFFBBF24),
    enemyRed = Color(0xFFFF453A),
  ),
}

data class KingGuardSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: KingGuardVariant = KingGuardVariant.SIEGE_8_WAVES,
  val paletteId: KingGuardPaletteId = KingGuardPaletteId.ROYAL_CITADEL,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val kingMaxHp: Int = 100,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class KingGuardStats(
  val victories: Int = 0,
  val totalRuns: Int = 0,
  val totalKills: Int = 0,
  val bestWave: Int = 0,
)
