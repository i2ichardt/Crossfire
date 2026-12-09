package com.example.combat

import com.example.model.CombatMapId

object CombatGeometry {
  const val WIDTH = 1.0f
  const val HEIGHT = 1.28f
  const val BORDER = 0.036f
  const val TANK_RADIUS = 0.035f
  const val SHELL_RADIUS = 0.011f
  const val P1_SPAWN_X = 0.50f
  const val P1_SPAWN_Y = 1.175f
  const val P2_SPAWN_X = 0.50f
  const val P2_SPAWN_Y = 0.105f
}

object CombatMaps {
  fun wallsFor(mapId: CombatMapId): List<WallRect> {
    val b = CombatGeometry.BORDER
    val w = CombatGeometry.WIDTH
    val h = CombatGeometry.HEIGHT
    val perimeter =
      listOf(
        WallRect(0f, 0f, w, b), // Top border
        WallRect(0f, h - b, w, h), // Bottom border
        WallRect(0f, b, b, h - b), // Left border
        WallRect(w - b, b, w, h - b), // Right border
      )

    val interior =
      when (mapId) {
        // Iconic 1977 Atari Combat maze from user screenshot, oriented cleanly for portrait 1P/2P
        CombatMapId.CLASSIC_MAZE ->
          listOf(
            // Left & right mid-wall center stubs
            WallRect(b, 0.615f, 0.115f, 0.665f),
            WallRect(0.885f, 0.615f, w - b, 0.665f),
            // Top spawn C-shield bracket (protects P2 base from straight center shots)
            WallRect(0.34f, 0.20f, 0.66f, 0.235f),
            WallRect(0.34f, 0.148f, 0.375f, 0.20f),
            WallRect(0.625f, 0.148f, 0.66f, 0.20f),
            // Bottom spawn C-shield bracket (protects P1 base from straight center shots)
            WallRect(0.34f, 1.045f, 0.66f, 1.08f),
            WallRect(0.34f, 1.08f, 0.375f, 1.132f),
            WallRect(0.625f, 1.08f, 0.66f, 1.132f),
            // Inner square blocks
            WallRect(0.46f, 0.315f, 0.54f, 0.375f),
            WallRect(0.46f, 0.905f, 0.54f, 0.965f),
            // Four outer vertical flank bars
            WallRect(0.165f, 0.19f, 0.205f, 0.31f),
            WallRect(0.795f, 0.19f, 0.835f, 0.31f),
            WallRect(0.165f, 0.97f, 0.205f, 1.09f),
            WallRect(0.795f, 0.97f, 0.835f, 1.09f),
            // Four center L-shaped corner brackets
            // Top-left L
            WallRect(0.265f, 0.455f, 0.375f, 0.49f),
            WallRect(0.265f, 0.49f, 0.305f, 0.555f),
            // Top-right L
            WallRect(0.625f, 0.455f, 0.735f, 0.49f),
            WallRect(0.695f, 0.49f, 0.735f, 0.555f),
            // Bottom-left L
            WallRect(0.265f, 0.79f, 0.375f, 0.825f),
            WallRect(0.265f, 0.725f, 0.305f, 0.79f),
            // Bottom-right L
            WallRect(0.625f, 0.79f, 0.735f, 0.825f),
            WallRect(0.695f, 0.725f, 0.735f, 0.79f),
          )

        CombatMapId.OPEN_FIELD ->
          listOf(
            WallRect(0.24f, 0.61f, 0.34f, 0.67f),
            WallRect(0.66f, 0.61f, 0.76f, 0.67f),
          )

        CombatMapId.CROSSROADS ->
          listOf(
            // Central cross bunker
            WallRect(0.47f, 0.49f, 0.53f, 0.79f),
            WallRect(0.35f, 0.61f, 0.65f, 0.67f),
            // Corner ambush blocks
            WallRect(0.17f, 0.24f, 0.29f, 0.29f),
            WallRect(0.71f, 0.24f, 0.83f, 0.29f),
            WallRect(0.17f, 0.99f, 0.29f, 1.04f),
            WallRect(0.71f, 0.99f, 0.83f, 1.04f),
          )
      }

    return perimeter + interior
  }
}
