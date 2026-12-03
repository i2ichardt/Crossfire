package com.example.engine

import com.example.model.PlayfieldId

object ArenaGeometry {
  const val WIDTH = 1.0f
  const val HEIGHT = 1.48f
  const val CENTER_X = 0.50f
  const val CENTER_Y = 0.74f

  // Side return gutter channels
  const val COURT_LEFT = 0.056f
  const val COURT_RIGHT = 0.944f
  const val LEFT_GUTTER_X = 0.028f
  const val RIGHT_GUTTER_X = 0.972f

  // Goal lines & end troughs
  const val TOP_GOAL_Y = 0.105f
  const val BOTTOM_GOAL_Y = 1.375f
  const val BEVEL_SIZE = 0.105f
  const val GOAL_GUARD_RADIUS = 0.013f

  // Turrets
  const val P2_TURRET_Y = 0.082f
  const val P1_TURRET_Y = 1.398f
  const val MAX_AIM_ANGLE_DEG = 68f

  // Entities
  const val TOTAL_BEARINGS_PER_PLAYER = 20
  const val BEARING_RADIUS = 0.0165f
  const val BEARING_SPEED = 2.25f
  const val FIRE_COOLDOWN_SEC = 0.130f
  const val TURRET_SWIVEL_DEG_PER_SEC = 520f
}

object PlayfieldLayouts {
  fun obstaclesFor(playfieldId: PlayfieldId): List<Obstacle> =
    when (playfieldId) {
      PlayfieldId.CLASSIC_COURT -> emptyList()

      PlayfieldId.TWIN_PILLARS ->
        listOf(
          Obstacle.Circle(id = 1, x = 0.255f, y = 0.74f, radius = 0.046f),
          Obstacle.Circle(id = 2, x = 0.745f, y = 0.74f, radius = 0.046f),
        )

      PlayfieldId.DIAMOND_CHICANE ->
        listOf(
          Obstacle.Circle(id = 1, x = 0.50f, y = 0.47f, radius = 0.036f),
          Obstacle.Circle(id = 2, x = 0.50f, y = 1.01f, radius = 0.036f),
          Obstacle.Circle(id = 3, x = 0.245f, y = 0.74f, radius = 0.036f),
          Obstacle.Circle(id = 4, x = 0.755f, y = 0.74f, radius = 0.036f),
        )

      PlayfieldId.FORTRESS_GATES ->
        listOf(
          // 4 angled capsule baffle walls guarding upper & lower goal approaches
          Obstacle.Capsule(
            id = 1,
            x1 = 0.22f,
            y1 = 0.315f,
            x2 = 0.365f,
            y2 = 0.235f,
            radius = 0.016f,
          ),
          Obstacle.Capsule(
            id = 2,
            x1 = 0.78f,
            y1 = 0.315f,
            x2 = 0.635f,
            y2 = 0.235f,
            radius = 0.016f,
          ),
          Obstacle.Capsule(
            id = 3,
            x1 = 0.22f,
            y1 = 1.165f,
            x2 = 0.365f,
            y2 = 1.245f,
            radius = 0.016f,
          ),
          Obstacle.Capsule(
            id = 4,
            x1 = 0.78f,
            y1 = 1.165f,
            x2 = 0.635f,
            y2 = 1.245f,
            radius = 0.016f,
          ),
          // 2 outer mid-court bollards
          Obstacle.Circle(id = 5, x = 0.21f, y = 0.74f, radius = 0.034f),
          Obstacle.Circle(id = 6, x = 0.79f, y = 0.74f, radius = 0.034f),
        )

      PlayfieldId.BUMPER_PIT ->
        listOf(
          Obstacle.Circle(id = 1, x = 0.29f, y = 0.51f, radius = 0.038f, isBumper = true),
          Obstacle.Circle(id = 2, x = 0.71f, y = 0.51f, radius = 0.038f, isBumper = true),
          Obstacle.Circle(id = 3, x = 0.29f, y = 0.97f, radius = 0.038f, isBumper = true),
          Obstacle.Circle(id = 4, x = 0.71f, y = 0.97f, radius = 0.038f, isBumper = true),
        )
    }
}
