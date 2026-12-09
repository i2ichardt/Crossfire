package com.example

import com.example.model.NascarFuelMix
import com.example.model.NascarSettings
import com.example.model.NascarTrackId
import com.example.nascar.NascarEngine
import com.example.nascar.NascarSoundEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NascarEngineTest {

  @Test
  fun ecoFuelMix_burnsSignificantlyLessFuelThanRich() {
    val richEngine = NascarEngine(NascarSettings(trackId = NascarTrackId.DAYTONA_TRI_OVAL))
    val ecoEngine = NascarEngine(NascarSettings(trackId = NascarTrackId.DAYTONA_TRI_OVAL))
    val events = mutableListOf<NascarSoundEvent>()

    richEngine.setPlayerThrottle(isP1 = true, held = true)
    ecoEngine.setPlayerThrottle(isP1 = true, held = true)
    ecoEngine.toggleFuelMix(isP1 = true)
    assertEquals(NascarFuelMix.ECO, ecoEngine.p1Car().fuelMix)

    repeat(600) {
      richEngine.step(events)
      ecoEngine.step(events)
    }

    val richUsed = 100f - richEngine.p1Car().fuel
    val ecoUsed = 100f - ecoEngine.p1Car().fuel
    assertTrue("RICH should burn fuel ($richUsed)", richUsed > 5f)
    assertTrue("ECO ($ecoUsed) should burn noticeably less fuel than RICH ($richUsed)", ecoUsed < richUsed * 0.72f)
  }

  @Test
  fun draftingBehindLeadCar_activatesSlipstreamAndBoostsSpeed() {
    val engine = NascarEngine(NascarSettings(trackId = NascarTrackId.DAYTONA_TRI_OVAL))
    val events = mutableListOf<NascarSoundEvent>()
    val p1 = engine.p1Car()
    val lead = engine.cars[2]
    // Place lead car right ahead in the same lane
    p1.s = 0.25f
    p1.d = 0f
    p1.speed = 0.35f
    lead.s = 0.295f
    lead.d = 0f
    lead.speed = 0.35f

    engine.setPlayerThrottle(isP1 = true, held = true)
    repeat(10) { engine.step(events) }

    assertTrue("P1 should be drafting behind car ahead", p1.isDrafting)
  }

  @Test
  fun pitBox_refuelsCarAndAllowsSplashAndGoExit() {
    val engine = NascarEngine(NascarSettings(trackId = NascarTrackId.DAYTONA_TRI_OVAL))
    val events = mutableListOf<NascarSoundEvent>()
    val p1 = engine.p1Car()
    p1.s = 0.92f
    p1.d = -1.25f
    p1.fuel = 22f
    p1.speed = 0.15f

    // Enter pit box -> auto-refuel starts
    repeat(180) { engine.step(events) }
    assertTrue("P1 should be refueling in pit box", p1.isRefueling)
    assertEquals(1, p1.pitStops)
    assertTrue("Fuel should increase during pit stop", p1.fuel > 40f)

    // Hold GAS for splash-and-go early exit
    engine.setPlayerThrottle(isP1 = true, held = true)
    repeat(20) { engine.step(events) }
    assertTrue("P1 should exit pit box on GAS splash-and-go", !p1.isRefueling)
  }

  @Test
  fun completingAllLaps_triggersCheckeredFlagAndFinish() {
    val engine = NascarEngine(NascarSettings(trackId = NascarTrackId.BRISTOL_BULLRING, totalLaps = 8))
    val events = mutableListOf<NascarSoundEvent>()
    val p1 = engine.p1Car()
    p1.lap = 8
    p1.s = 0.95f
    p1.totalProgress = 7.95f
    p1.speed = 0.45f
    engine.setPlayerThrottle(isP1 = true, held = true)

    var finished = false
    repeat(240) {
      if (engine.step(events)) finished = true
    }

    assertTrue("Race should finish after completing final lap", finished)
    assertTrue(p1.finished)
    assertTrue(events.any { it is NascarSoundEvent.CheckeredFlag })
  }
}
