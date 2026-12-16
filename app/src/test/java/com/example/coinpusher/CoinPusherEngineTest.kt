package com.example.coinpusher

import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherVariant
import com.example.model.GameMode
import org.junit.Assert.assertTrue
import org.junit.Test

class CoinPusherEngineTest {

  @Test
  fun sustainedPlayAndBonusTokenSpawnsNeverThrowConcurrentModification() {
    val engine = CoinPusherEngine()
    val events = mutableListOf<PusherSoundEvent>()

    for (variant in CoinPusherVariant.entries) {
      engine.resetMatch(
        CoinPusherSettings(
          gameMode = GameMode.ONE_PLAYER_CPU,
          variant = variant,
        ),
      )

      var totalCollectedOrScored = false
      // Simulate 45 seconds of dense play at 60Hz (2,700 ticks) with aggressive dropping
      for (frame in 0 until 2700) {
        if (frame % 12 == 0) {
          val lane = 0.15f + ((frame / 12) % 7) * 0.11f
          engine.dropCoin(isP1 = true, normX = lane, useMega = false, events = events)
        }
        events.clear()
        val ended = engine.step(CoinPusherEngine.FIXED_DT, events)
        if (engine.snapshot.p1.score > 0 || engine.snapshot.p2.score > 0) {
          totalCollectedOrScored = true
        }
        if (ended) break
      }

      assertTrue("Expected coins to be pushed over edge and scored in $variant", totalCollectedOrScored)
    }
  }
}
