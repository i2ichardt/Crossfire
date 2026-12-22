package com.example.sanddrain

import com.example.model.SandDrainSettings
import com.example.model.SandPictureId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SandImageQuantizerTest {
  @Test
  fun quantizesFourColorMosaicAndDrainsCleanly() {
    val w = SandDrainEngine.COLS
    val h = SandImageQuantizer.ART_ROWS
    val pixels = IntArray(w * h)
    val quadrantColors =
      intArrayOf(
        0xFFE63946.toInt(), // Red
        0xFF1D3557.toInt(), // Navy
        0xFFF4A261.toInt(), // Warm tan
        0xFF2A9D8F.toInt(), // Teal
      )
    for (y in 0 until h) {
      for (x in 0 until w) {
        val q = (if (x < w / 2) 0 else 1) + (if (y < h / 2) 0 else 2)
        // Leave a small transparent margin in top-left corner
        pixels[y * w + x] = if (x < 2 && y < 2) 0x00000000 else quadrantColors[q]
      }
    }

    val art =
      SandImageQuantizer.quantizeRgbGridToSand(
        argbPixels = pixels,
        width = w,
        height = h,
        title = "Craft Teddy Bear",
        query = "craft teddy bear art",
        sourceName = "Openverse",
      )

    assertEquals(4, art.paletteArgb.size)
    assertEquals(w * SandDrainEngine.ROWS, art.cells.size)
    // Top 4 headroom rows must remain empty
    for (y in 0 until SandImageQuantizer.HEADROOM_ROWS) {
      for (x in 0 until w) {
        assertEquals(-1, art.cells[y * w + x])
      }
    }
    // Transparent pixels map to empty (-1)
    assertEquals(-1, art.cells[SandImageQuantizer.HEADROOM_ROWS * w])
    // All 4 color clusters should be populated in the quantized grid
    val usedColors = art.cells.filter { it in 0..3 }.toSet()
    assertEquals(4, usedColors.size)

    // Load into SandDrainEngine and confirm snapshot exposes custom palette & drains smoothly
    val engine = SandDrainEngine()
    engine.resetMatch(
      SandDrainSettings(pictureId = SandPictureId.WEB_SEARCH, searchQuery = "craft teddy bear art"),
      customArt = art,
    )
    assertNotNull(engine.snapshot.customSandColorsArgb)
    assertEquals(4, engine.snapshot.customSandColorsArgb!!.size)
    assertEquals("Craft Teddy Bear", engine.snapshot.pictureTitle)

    val initialCount = engine.snapshot.p1Board.remainingCount
    assertTrue("Expected filled board", initialCount > 3000)

    val events = ArrayList<SandSoundEvent>()
    val bottomColor = engine.snapshot.p1Board.availableBottomColors.indexOfFirst { it }
    assertTrue("Expected at least one bottom color", bottomColor in 0..3)
    engine.setValveHeld(isP1 = true, colorIdx = bottomColor, events = events)
    repeat(30) { engine.step(SandDrainEngine.FIXED_DT, events) }
    assertTrue("Expected sand to drain", engine.snapshot.p1Board.remainingCount < initialCount)
  }
}
