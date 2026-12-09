package com.example.model

import androidx.compose.ui.graphics.Color

enum class ColorNumberVariant(
  val displayName: String,
  val subtitle: String,
) {
  COMPETITIVE_RACE(
    "Competitive Duel",
    "Identical numbered canvases! Race to paint every cell by number first — wrong taps break your combo!",
  ),
  COOP_MURAL(
    "Co-Op Mural",
    "One shared studio canvas! Coordinate color numbers with your partner to finish the masterpiece before time runs out.",
  ),
}

enum class ColorNumberPaletteId(
  val displayName: String,
  val bgTop: Color,
  val bgBot: Color,
  val boardPaper: Color,
  val gridLine: Color,
  val p1Accent: Color,
  val p2Accent: Color,
  val goldAccent: Color,
) {
  STUDIO_CANVAS(
    displayName = "Studio Slate",
    bgTop = Color(0xFF0F172A),
    bgBot = Color(0xFF1E293B),
    boardPaper = Color(0xFFF8FAFC),
    gridLine = Color(0xFFCBD5E1),
    p1Accent = Color(0xFF38BDF8),
    p2Accent = Color(0xFFFB7185),
    goldAccent = Color(0xFFFACC15),
  ),
  WARM_ATELIER(
    displayName = "Atelier Oak",
    bgTop = Color(0xFF291D14),
    bgBot = Color(0xFF432818),
    boardPaper = Color(0xFFFFFBEB),
    gridLine = Color(0xFFD6C7B2),
    p1Accent = Color(0xFF2DD4BF),
    p2Accent = Color(0xFFF97316),
    goldAccent = Color(0xFFFDE047),
  ),
  GALLERY_NOCTURNE(
    displayName = "Gallery Night",
    bgTop = Color(0xFF17153B),
    bgBot = Color(0xFF2E236C),
    boardPaper = Color(0xFFF1F5F9),
    gridLine = Color(0xFFA5B4FC),
    p1Accent = Color(0xFF34D399),
    p2Accent = Color(0xFFF472B6),
    goldAccent = Color(0xFFFBBF24),
  ),
  BOTANICAL_PAPER(
    displayName = "Botanical",
    bgTop = Color(0xFF064E3B),
    bgBot = Color(0xFF0F3F33),
    boardPaper = Color(0xFFFDFBF7),
    gridLine = Color(0xFFA7F3D0),
    p1Accent = Color(0xFF4ADE80),
    p2Accent = Color(0xFFFB7185),
    goldAccent = Color(0xFFFEF08A),
  ),
}

data class SwatchSpec(
  val number: Int,
  val label: String,
  val color: Color,
  val textOnColor: Color,
)

enum class ColorArtTemplate(
  val displayName: String,
  val dim: Int,
  val swatches: List<SwatchSpec>,
  val rows: List<String>,
) {
  SAILBOAT(
    displayName = "Sunset Sail",
    dim = 10,
    swatches =
      listOf(
        SwatchSpec(1, "Sky", Color(0xFF38BDF8), Color(0xFF0F172A)),
        SwatchSpec(2, "Sun", Color(0xFFFACC15), Color(0xFF0F172A)),
        SwatchSpec(3, "Ocean", Color(0xFF1D4ED8), Color(0xFFFFFFFF)),
        SwatchSpec(4, "Hull", Color(0xFFDC2626), Color(0xFFFFFFFF)),
        SwatchSpec(5, "Sail", Color(0xFFF8FAFC), Color(0xFF0F172A)),
        SwatchSpec(6, "Cloud", Color(0xFFFDBA74), Color(0xFF0F172A)),
      ),
    rows =
      listOf(
        "1166111221",
        "1666612222",
        "1111511221",
        "1115551111",
        "1155555111",
        "1555555511",
        "1111511111",
        "3444444443",
        "3344444433",
        "3333333333",
      ),
  ),
  ROCKET(
    displayName = "Star Rocket",
    dim = 10,
    swatches =
      listOf(
        SwatchSpec(1, "Space", Color(0xFF1E1B4B), Color(0xFFFFFFFF)),
        SwatchSpec(2, "Stars", Color(0xFFFDE047), Color(0xFF0F172A)),
        SwatchSpec(3, "Body", Color(0xFFE2E8F0), Color(0xFF0F172A)),
        SwatchSpec(4, "Fins", Color(0xFFEF4444), Color(0xFFFFFFFF)),
        SwatchSpec(5, "Glass", Color(0xFF22D3EE), Color(0xFF0F172A)),
        SwatchSpec(6, "Flame", Color(0xFFF97316), Color(0xFF0F172A)),
      ),
    rows =
      listOf(
        "1211441121",
        "1114444111",
        "1113333111",
        "2113553112",
        "1113553111",
        "1113333111",
        "1433333341",
        "4433333344",
        "1116226111",
        "1211661121",
      ),
  ),
  FOX(
    displayName = "Forest Fox",
    dim = 10,
    swatches =
      listOf(
        SwatchSpec(1, "Sky", Color(0xFF7DD3FC), Color(0xFF0F172A)),
        SwatchSpec(2, "Fur", Color(0xFFEA580C), Color(0xFFFFFFFF)),
        SwatchSpec(3, "Cheek", Color(0xFFFEF3C7), Color(0xFF0F172A)),
        SwatchSpec(4, "Ear", Color(0xFF7C2D12), Color(0xFFFFFFFF)),
        SwatchSpec(5, "Eyes", Color(0xFF0F172A), Color(0xFFFFFFFF)),
        SwatchSpec(6, "Grass", Color(0xFF16A34A), Color(0xFFFFFFFF)),
      ),
    rows =
      listOf(
        "1411111141",
        "1421111241",
        "1222222221",
        "1252222521",
        "1222222221",
        "1332552331",
        "1133333311",
        "6622332266",
        "6622332266",
        "6666666666",
      ),
  ),
  TOUCAN(
    displayName = "Tiki Toucan",
    dim = 10,
    swatches =
      listOf(
        SwatchSpec(1, "Leaf", Color(0xFF15803D), Color(0xFFFFFFFF)),
        SwatchSpec(2, "Plume", Color(0xFF1E293B), Color(0xFFFFFFFF)),
        SwatchSpec(3, "Beak", Color(0xFFF97316), Color(0xFF0F172A)),
        SwatchSpec(4, "Chest", Color(0xFFFACC15), Color(0xFF0F172A)),
        SwatchSpec(5, "Sky", Color(0xFF2DD4BF), Color(0xFF0F172A)),
        SwatchSpec(6, "Bloom", Color(0xFFEC4899), Color(0xFFFFFFFF)),
      ),
    rows =
      listOf(
        "1155555665",
        "1552225666",
        "5522423335",
        "5522443333",
        "5522445555",
        "1522245551",
        "1122221111",
        "1661221161",
        "1661121666",
        "1111111111",
      ),
  );

  fun cellNumbers(): IntArray {
    val out = IntArray(dim * dim)
    for (r in 0 until dim) {
      val rowStr = rows[r]
      for (c in 0 until dim) {
        out[r * dim + c] = rowStr[c].digitToInt()
      }
    }
    return out
  }
}

data class ColorNumberSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: ColorNumberVariant = ColorNumberVariant.COMPETITIVE_RACE,
  val template: ColorArtTemplate = ColorArtTemplate.SAILBOAT,
  val paletteId: ColorNumberPaletteId = ColorNumberPaletteId.STUDIO_CANVAS,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val coOpTimeSec: Int = 75,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class ColorNumberStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val coOpClears: Int = 0,
  val totalMatches: Int = 0,
  val totalCellsPainted: Int = 0,
)
