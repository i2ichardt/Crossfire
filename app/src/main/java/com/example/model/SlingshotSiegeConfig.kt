package com.example.model

import androidx.compose.ui.graphics.Color

enum class SiegeFortressVariant(
  val displayName: String,
  val subtitle: String,
) {
  TIMBER_KEEP("Timber Keep", "Tall wooden beam towers guarding 3 Crown gems"),
  TNT_CITADEL("TNT Citadel", "Stone battlements laced with explosive powder kegs"),
  CRYSTAL_SPIRE("Crystal Spire", "Multi-tier glass & timber pyramid fortresses"),
}

enum class SlingshotSiegePaletteId(
  val displayName: String,
  val skyTop: Color,
  val skyBottom: Color,
  val groundColor: Color,
  val hillColor: Color,
  val p1Color: Color,
  val p2Color: Color,
  val goldColor: Color,
) {
  SUNSET_CANYON(
    displayName = "Sunset",
    skyTop = Color(0xFF1D1030),
    skyBottom = Color(0xFF6B2A3C),
    groundColor = Color(0xFF3D2216),
    hillColor = Color(0xFF543022),
    p1Color = Color(0xFF22D3EE),
    p2Color = Color(0xFFFB7185),
    goldColor = Color(0xFFFACC15),
  ),
  EMERALD_VALLEY(
    displayName = "Valley",
    skyTop = Color(0xFF0B273A),
    skyBottom = Color(0xFF1E5F74),
    groundColor = Color(0xFF1E4620),
    hillColor = Color(0xFF2D6A30),
    p1Color = Color(0xFF38BDF8),
    p2Color = Color(0xFFF43F5E),
    goldColor = Color(0xFFFBBF24),
  ),
  MOONLIGHT_KEEP(
    displayName = "Moonlight",
    skyTop = Color(0xFF060B18),
    skyBottom = Color(0xFF162447),
    groundColor = Color(0xFF1F2937),
    hillColor = Color(0xFF334155),
    p1Color = Color(0xFF34D399),
    p2Color = Color(0xFFA855F7),
    goldColor = Color(0xFFFDE047),
  ),
  VOLCANIC_ASH(
    displayName = "Volcano",
    skyTop = Color(0xFF1B0A08),
    skyBottom = Color(0xFF5C1910),
    groundColor = Color(0xFF271B18),
    hillColor = Color(0xFF3D2722),
    p1Color = Color(0xFFF97316),
    p2Color = Color(0xFF38BDF8),
    goldColor = Color(0xFFFACC15),
  ),
}

data class SlingshotSiegeSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: SiegeFortressVariant = SiegeFortressVariant.TIMBER_KEEP,
  val paletteId: SlingshotSiegePaletteId = SlingshotSiegePaletteId.SUNSET_CANYON,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetFortresses: Int = 3,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class SlingshotSiegeStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val fortressesCrushed: Int = 0,
)
