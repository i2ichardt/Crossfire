package com.example.sanddrain

data class QuantizedSandArt(
  val cols: Int,
  val rows: Int,
  val cells: IntArray,
  val shades: IntArray,
  val paletteArgb: IntArray,
  val title: String,
  val query: String,
  val sourceName: String,
)

data class SandBoardSnapshot(
  val cols: Int = 54,
  val rows: Int = 64,
  val cells: IntArray = IntArray(54 * 64) { -1 },
  val shades: IntArray = IntArray(54 * 64) { 1 },
  val initialTotal: Int = 1,
  val remainingCount: Int = 0,
  val activeValveColor: Int? = null,
  val pouringActive: Boolean = false,
  val jamFlashSec: Float = 0f,
  val shakeCooldownFrac: Float = 0f,
  val availableBottomColors: BooleanArray = BooleanArray(4),
) {
  val drainedPercent: Int
    get() = (((initialTotal - remainingCount).coerceAtLeast(0) * 100f) / initialTotal.coerceAtLeast(1)).toInt().coerceIn(0, 100)
}

sealed interface SandSoundEvent {
  data object SandPour : SandSoundEvent

  data object ValveJam : SandSoundEvent

  data object ShakeUsed : SandSoundEvent
}

data class SandDrainSnapshot(
  val p1Board: SandBoardSnapshot = SandBoardSnapshot(),
  val p2Board: SandBoardSnapshot = SandBoardSnapshot(),
  val elapsedSec: Float = 0f,
  val winnerIsP1: Boolean? = null,
  val customSandColorsArgb: IntArray? = null,
  val pictureTitle: String = "",
)
