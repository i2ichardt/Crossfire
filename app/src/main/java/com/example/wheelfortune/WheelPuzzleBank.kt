package com.example.wheelfortune

import com.example.model.WheelPuzzleCategory
import kotlin.random.Random

data class WheelPuzzle(
  val category: WheelPuzzleCategory,
  val phrase: String,
)

object WheelPuzzleBank {
  val puzzles: List<WheelPuzzle> =
    listOf(
      // PHRASE
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "PIECE OF CAKE"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "BREAK A LEG"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "ONCE IN A BLUE MOON"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "BETTER LATE THAN NEVER"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "UNDER THE WEATHER"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "BEST OF BOTH WORLDS"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "HIT THE NAIL ON THE HEAD"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "TIME FLIES WHEN HAVING FUN"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "ON CLOUD NINE"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "THE EARLY BIRD CATCHES THE WORM"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "EVERY CLOUD HAS A SILVER LINING"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "ACTIONS SPEAK LOUDER THAN WORDS"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "DON'T COUNT YOUR CHICKENS"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "A PENNY FOR YOUR THOUGHTS"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "SPILL THE BEANS"),
      WheelPuzzle(WheelPuzzleCategory.PHRASE, "JUMP ON THE BANDWAGON"),
      // PLACE
      WheelPuzzle(WheelPuzzleCategory.PLACE, "GRAND CANYON"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "GOLDEN GATE BRIDGE"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "CENTRAL PARK"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "EIFFEL TOWER"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "GREAT BARRIER REEF"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "MOUNT EVEREST"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "NIAGARA FALLS"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "STATUE OF LIBERTY"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "TROPICAL ISLAND RESORT"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "NEIGHBORHOOD COFFEE SHOP"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "SUNNY SANDY BEACH"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "AMUSEMENT PARK BOARDWALK"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "NATIONAL PARK CAMPGROUND"),
      WheelPuzzle(WheelPuzzleCategory.PLACE, "MOUNTAIN SKI LODGE"),
      // FOOD & DRINK
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "CHOCOLATE CHIP COOKIES"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "FRESH SQUEEZED LEMONADE"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "PEPPERONI PIZZA SLICE"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "BLUEBERRY PANCAKE STACK"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "CINNAMON SUGAR DONUTS"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "STRAWBERRY SHORTCAKE"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "GRILLED CHEESE SANDWICH"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "CARAMEL POPCORN BUCKET"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "VANILLA BEAN MILKSHAKE"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "WARM APPLE PIE A LA MODE"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "BUTTERED GARLIC BREAD"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "AVOCADO TOAST WITH LIME"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "ICED CARAMEL LATTE"),
      WheelPuzzle(WheelPuzzleCategory.FOOD_DRINK, "SPAGHETTI AND MEATBALLS"),
      // THING
      WheelPuzzle(WheelPuzzleCategory.THING, "RETRO ARCADE CABINET"),
      WheelPuzzle(WheelPuzzleCategory.THING, "GOLDEN TROPHY CUP"),
      WheelPuzzle(WheelPuzzleCategory.THING, "PAPER AIRPLANE"),
      WheelPuzzle(WheelPuzzleCategory.THING, "ROLLER COASTER LOOP"),
      WheelPuzzle(WheelPuzzleCategory.THING, "MAGICAL COMPASS ROSE"),
      WheelPuzzle(WheelPuzzleCategory.THING, "SHOOTING STAR WISH"),
      WheelPuzzle(WheelPuzzleCategory.THING, "VINTAGE VINYL RECORD"),
      WheelPuzzle(WheelPuzzleCategory.THING, "HOT AIR BALLOON"),
      WheelPuzzle(WheelPuzzleCategory.THING, "RAINBOW AFTER THE STORM"),
      WheelPuzzle(WheelPuzzleCategory.THING, "CLASSIC BOARD GAME"),
      WheelPuzzle(WheelPuzzleCategory.THING, "TELESCOPE LENS"),
      WheelPuzzle(WheelPuzzleCategory.THING, "CAMPFIRE MARSHMALLOW"),
      WheelPuzzle(WheelPuzzleCategory.THING, "ELECTRIC GUITAR SOLO"),
      WheelPuzzle(WheelPuzzleCategory.THING, "LUCKY FOUR LEAF CLOVER"),
      // WHAT ARE YOU DOING?
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "SPINNING THE BIG WHEEL"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "SOLVING A WORD PUZZLE"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "RIDING A BICYCLE"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "BAKING HOMEMADE COOKIES"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "WATCHING THE SUNSET"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "PLAYING VIDEO GAMES"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "WALKING THE DOG"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "BUILDING A SANDCASTLE"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "SINGING IN THE SHOWER"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "HIKING UP A MOUNTAIN"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "PAINTING A LANDSCAPE"),
      WheelPuzzle(WheelPuzzleCategory.WHAT_ARE_YOU_DOING, "READING A GOOD BOOK"),
      // AROUND THE HOUSE
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "COZY LIVING ROOM SOFA"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "STAINLESS STEEL TOASTER"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "KITCHEN CUTTING BOARD"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "COLORFUL THROW PILLOWS"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "WOODEN BOOKSHELF"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "ALARM CLOCK RADIO"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "PORCH ROCKING CHAIR"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "COFFEE TABLE COASTERS"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "CEILING FAN BLADES"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "GARDEN WATERING CAN"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "FLUFFY BATH TOWELS"),
      WheelPuzzle(WheelPuzzleCategory.AROUND_THE_HOUSE, "POTTED WINDOW PLANT"),
    )

  fun pickRandomPuzzle(
    category: WheelPuzzleCategory,
    usedPhrases: Set<String> = emptySet(),
    random: Random = Random.Default,
  ): WheelPuzzle {
    val filtered =
      if (category == WheelPuzzleCategory.ALL_MIX) puzzles
      else puzzles.filter { it.category == category }
    val unused = filtered.filterNot { it.phrase in usedPhrases }
    val pool = if (unused.isNotEmpty()) unused else filtered
    return pool[random.nextInt(pool.size)]
  }

  /**
   * Formats a phrase into a classic 4-row TV game-show puzzle board:
   * row capacities [12, 14, 14, 12]. Null slots represent dark green background tiles.
   */
  fun layoutPuzzleBoard(phrase: String): List<List<Char?>> {
    val capacities = listOf(12, 14, 14, 12)
    val words = phrase.trim().uppercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val rawLines = mutableListOf<String>()
    var current = ""
    for (word in words) {
      val maxLen = if (rawLines.isEmpty() || rawLines.size >= 3) 12 else 14
      if (current.isEmpty()) {
        current = word.take(14)
      } else if (current.length + 1 + word.length <= maxLen) {
        current = "$current $word"
      } else {
        rawLines += current
        current = word.take(14)
      }
    }
    if (current.isNotEmpty()) rawLines += current

    // Vertically center 1–2 line puzzles on rows 1 & 2 (the wider 14-slot center rows)
    val rows = Array(4) { r -> MutableList<Char?>(capacities[r]) { null } }
    val startRow =
      when (rawLines.size) {
        1 -> 1
        2 -> 1
        3 -> 0
        else -> 0
      }

    rawLines.take(4).forEachIndexed { idx, line ->
      val r = (startRow + idx).coerceIn(0, 3)
      val cap = capacities[r]
      val trimmed = line.take(cap)
      val padLeft = ((cap - trimmed.length) / 2).coerceAtLeast(0)
      trimmed.forEachIndexed { i, ch ->
        if (ch != ' ') {
          rows[r][padLeft + i] = ch
        }
      }
    }
    return rows.map { it.toList() }
  }
}
