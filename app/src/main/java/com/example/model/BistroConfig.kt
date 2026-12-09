package com.example.model

import androidx.compose.ui.graphics.Color

enum class BistroVariant(
  val displayName: String,
  val subtitle: String,
) {
  DINNER_RUSH(
    "Dinner Rush",
    "Timed co-op service! Work together across grill, chopping board & pass counter to rack up the highest score!",
  ),
  ORDER_SHIFT(
    "Order Shift",
    "Complete the full order quota before too many customer tickets expire!",
  ),
}

enum class BistroPaletteId(
  val displayName: String,
  val kitchenFloor: Color,
  val counterWood: Color,
  val stainless: Color,
  val p1Apron: Color,
  val p2Apron: Color,
  val orderGold: Color,
) {
  WARM_DINER(
    displayName = "Classic Diner",
    kitchenFloor = Color(0xFF1F2937),
    counterWood = Color(0xFF78350F),
    stainless = Color(0xFF475569),
    p1Apron = Color(0xFF22D3EE),
    p2Apron = Color(0xFFFB7185),
    orderGold = Color(0xFFFACC15),
  ),
  BISTRO_PARIS(
    displayName = "Paris Bistro",
    kitchenFloor = Color(0xFF1E1B4B),
    counterWood = Color(0xFF4C1D95),
    stainless = Color(0xFF334155),
    p1Apron = Color(0xFF34D399),
    p2Apron = Color(0xFFF472B6),
    orderGold = Color(0xFFFDE047),
  ),
  NEON_FOOD_TRUCK(
    displayName = "Food Truck",
    kitchenFloor = Color(0xFF090D16),
    counterWood = Color(0xFF0F766E),
    stainless = Color(0xFF1E293B),
    p1Apron = Color(0xFF38BDF8),
    p2Apron = Color(0xFFF97316),
    orderGold = Color(0xFFFBBF24),
  ),
  SUNNY_BAKERY(
    displayName = "Sunny Grill",
    kitchenFloor = Color(0xFF451A03),
    counterWood = Color(0xFF92400E),
    stainless = Color(0xFF57534E),
    p1Apron = Color(0xFF4ADE80),
    p2Apron = Color(0xFFFB7185),
    orderGold = Color(0xFFFEF08A),
  ),
}

data class BistroSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val variant: BistroVariant = BistroVariant.DINNER_RUSH,
  val paletteId: BistroPaletteId = BistroPaletteId.WARM_DINER,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val shiftTimeSec: Int = 90,
  val targetOrders: Int = 8,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class BistroStats(
  val shiftsCleared: Int = 0,
  val totalOrdersServed: Int = 0,
  val highScore: Int = 0,
  val totalMatches: Int = 0,
)
