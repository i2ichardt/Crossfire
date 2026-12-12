package com.example.ui.hub

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.model.ArcadeGame

/** Browsing categories for the game hub's filter chips. */
enum class HubCategory(val label: String) {
  ACTION("Action"),
  RACING("Racing"),
  SPORTS("Sports"),
  BOARD_CARD("Board & Cards"),
  PUZZLE("Puzzle"),
  PARTY("Party & Reflex"),
  COOP("Co-op"),
}

data class HubEntry(val title: String, val category: HubCategory, val description: String)

/** Searchable metadata for every game in the hub. */
object HubCatalog {
  val entries: Map<ArcadeGame, HubEntry> =
    linkedMapOf(
    ArcadeGame.CROSSFIRE to HubEntry("CROSSFIRE DUEL", HubCategory.ACTION, "Blast steel ball bearings at 120Hz to drive Star & Triangle pucks into your rival's goal."),
    ArcadeGame.COMBAT to HubEntry("ATARI COMBAT", HubCategory.ACTION, "Classic 1977 arcade tank warfare! Navigate retro mazes with Tank-Pong ricochet shots and Stealth mode."),
    ArcadeGame.NASCAR to HubEntry("STOCK CAR 500", HubCategory.RACING, "High-speed NASCAR oval racing! Draft in the 6-car pack, manage RICH vs ECO fuel, and time Pit Stops."),
    ArcadeGame.BASE_DEFENSE to HubEntry("BASE SIEGE", HubCategory.ACTION, "Enemies emerge from the middle rift toward your base! Tap fast to zap them — longest survivor wins."),
    ArcadeGame.HOLD_STEADY to HubEntry("HOLD THE LINE", HubCategory.PARTY, "Both players touch & hold their half of the screen at once — first person to let go or slip loses!"),
    ArcadeGame.ROAD_RUNNER to HubEntry("DRIFT ROAD", HubCategory.RACING, "Plant your finger on the launch pad as the road scrolls beneath you! Dodge hazards & never lift."),
    ArcadeGame.ROBOT_BOXING to HubEntry("KNOCKOUT BOTS", HubCategory.ACTION, "Rock 'Em Sock 'Em robot boxing! Weave, raise your guard, and land chin uppercuts to pop your rival's head!"),
    ArcadeGame.SOLITAIRE_RACE to HubEntry("SOLITAIRE RACE", HubCategory.BOARD_CARD, "Both players receive the exact same Klondike Solitaire shuffle — first to clear all 52 cards wins!"),
    ArcadeGame.SAND_DRAIN to HubEntry("SAND SIEVE", HubCategory.PUZZLE, "Open color-matched bottom valves to drain the sand art grain by grain! First to empty their vessel wins."),
    ArcadeGame.SCRATCH_RACE to HubEntry("SCRATCH DASH", HubCategory.PARTY, "Rub foil off 3×3 mystery cards to uncover matching arcade symbols — first to find a winning card wins!"),
    ArcadeGame.DOT_LINK to HubEntry("COMPETITIVE DOT LINK", HubCategory.PUZZLE, "Speed-link matching colored dots & close loops to trigger Square Bombs in a split-screen race!"),
    ArcadeGame.CONNECT_FOUR to HubEntry("CONNECT FOUR", HubCategory.BOARD_CARD, "Drop colored discs into the 7×6 rack — first player to align 4 in any direction takes the win."),
    ArcadeGame.CHECKERS to HubEntry("CHECKERS", HubCategory.BOARD_CARD, "8×8 draughts with mandatory jumps, multi-jump chains, crowned Kings, and 3-tier CPU strategy."),
    ArcadeGame.TIC_TAC_TOE to HubEntry("TIC TAC TOE", HubCategory.BOARD_CARD, "Play Classic 3×3 or Bolt-3 Infinite where your oldest mark vanishes so every match has a winner!"),
    ArcadeGame.DOTS_BOXES to HubEntry("DOTS & BOXES", HubCategory.BOARD_CARD, "Draw lines between dots on 3×3, 4×4, or 5×5 grids — closing a box claims it & grants a bonus turn!"),
    ArcadeGame.FLICK_SHUFFLE to HubEntry("FLICK SHUFFLEBOARD", HubCategory.SPORTS, "Flick weighted pucks up the maple plank into concentric bullseye rings & knock rival pucks into the gutter!"),
    ArcadeGame.FLICK_SOCCER to HubEntry("FLICK SOCCER", HubCategory.SPORTS, "Tabletop disc football! Flick striker caps into the ball for angled bank passes & screaming top-corner goals."),
    ArcadeGame.SLINGSHOT_SIEGE to HubEntry("SLINGSHOT SIEGE", HubCategory.ACTION, "Pull back the Y-slingshot, line up the gravity arc, and smash timber towers, glass & TNT kegs!"),
    ArcadeGame.SLING_PUCK to HubEntry("SLING PUCK", HubCategory.SPORTS, "Fast-track elastic band duel! Stretch the yellow cord and rocket every wooden puck through the center gate."),
    ArcadeGame.PLUMBER_DASH to HubEntry("PLUMBER DASH", HubCategory.ACTION, "Auto-runner through randomized pipes, ?-blocks & stompable foes — first to clear 3 levels wins!"),
    ArcadeGame.RED_LIGHT_GREEN_LIGHT to HubEntry("RED LIGHT, GREEN LIGHT", HubCategory.PARTY, "Hold to sprint on Green, freeze before Red! Watch inertia or get caught by the laser Sentinel."),
    ArcadeGame.SIMON_BLITZ to HubEntry("SIMON BLITZ", HubCategory.PARTY, "Timed competitive memory duel! Watch the sequence and race to tap back every tone before time runs out."),
    ArcadeGame.CORNHOLE_TOSS to HubEntry("CORNHOLE TOSS", HubCategory.SPORTS, "Backyard beanbag duel with Flick swipe OR Slingshot arc preview! Sink 3-pt holes & slide blockers."),
    ArcadeGame.GAUNTLET_MAZE to HubEntry("CLIFF GAUNTLET", HubCategory.ACTION, "Steer narrow bridges & dodge swinging hammers! Step off or get hit = back to start. First or furthest wins!"),
    ArcadeGame.SPACE_INVADERS to HubEntry("GALACTIC INVADERS", HubCategory.ACTION, "Competitive split-sector raids & Co-Op alien wave defense! Blast Mystery UFOs & protect Earth's bunkers."),
    ArcadeGame.SNAP_MATCH to HubEntry("SNAP MATCH", HubCategory.PARTY, "Lightning-fast visual reflex! Spot and tap the card matching the center emblem before your rival does."),
    ArcadeGame.WOODEN_MAZE to HubEntry("WOODEN LABYRINTH", HubCategory.PUZZLE, "Twin-knob wooden tilt maze! Roll chrome marbles past pitfall holes — Competitive twin trays OR Co-Op 2-Axis teamwork!"),
    ArcadeGame.MOTO_CROSS to HubEntry("NITRO MOTO", HubCategory.RACING, "Retro NES motocross with upright vertical split-screen POV! Hit ramps, land wheelies & blast over cooling strips."),
    ArcadeGame.FOOS_KICK to HubEntry("POCKET KICK FOOSBALL", HubCategory.SPORTS, "Contoured foosball pocket pitch! Balls always funnel into recessed holes — slam the matching Row or Column button first to blast toward goal!"),
    ArcadeGame.MINESWEEPER to HubEntry("MINE SWEEP DUEL", HubCategory.PUZZLE, "Competitive split-screen Minesweeper! Identical minefields & safe openings — flag, smart-chord & sweep faster than your rival."),
    ArcadeGame.GALLERY_SHOOT to HubEntry("HIGH NOON GALLERY", HubCategory.ACTION, "Carnival Alley & Wild West shooting gallery! Race the clock or finite ammo limit to hit ducks, bottles & 500-pt golden stars."),
    ArcadeGame.ZIPPER_BLITZ to HubEntry("ZIPPER BLITZ", HubCategory.PARTY, "Identical zippers appear in the exact same order & positions on both sides — drag pull-tabs to unzip the most!"),
    ArcadeGame.FRUIT_SLICE to HubEntry("FRUIT SLICE DUEL", HubCategory.ACTION, "Competitive split-dojo OR shared multi-touch fruit slicing! Chain 3+ combos while dodging black bombs."),
    ArcadeGame.DERBY_LOGIC to HubEntry("DERBY LOGIC", HubCategory.PUZZLE, "Solve text-based logic puzzle clues during Study Time, lock your virtual points wager before Bet Time closes & cheer the race!"),
    ArcadeGame.FROGGER_DUEL to HubEntry("HOP RIVALS", HubCategory.ACTION, "Opposite-side competitive Frogger! Dodge traffic, surf logs across the river & claim every goal lily pad on your rival's bank first."),
    ArcadeGame.BISTRO_COOP to HubEntry("BISTRO CREW", HubCategory.COOP, "Cooperative 2-chef kitchen! Chop lettuce/tomato on one deck while grilling patties & grabbing buns on the other to serve orders."),
    ArcadeGame.HARVEST_COOP to HubEntry("HARVEST PARTNERS", HubCategory.COOP, "Cooperative farming quotas! Sow seeds & harvest ripe crops while watering soil, fertilizing & shooing crows together."),
    ArcadeGame.SLIDE_PUZZLE to HubEntry("TILE SPRINT", HubCategory.PUZZLE, "Competitive sliding puzzle duel! Identical 3×3 or 4×4 scrambles — tap or swipe entire rows & columns into order first."),
    ArcadeGame.COLOR_BY_NUMBER to HubEntry("PIXEL PALETTE", HubCategory.PUZZLE, "Competitive & co-op Color By Number! Race on identical 10×10 pixel canvases or team up on one shared studio mural."),
    ArcadeGame.MIRROR_LASER to HubEntry("PRISM MIRRORS", HubCategory.PUZZLE, "Competitive optical laser puzzle! Rotate 45° mirrors across identical 5×5 or 6×6 grids to bounce the beam into the goal crystal first."),
    ArcadeGame.MINI_GOLF to HubEntry("PUTT RIVALS GOLF", HubCategory.SPORTS, "Competitive slingshot Mini Golf across 9 obstacle holes! Switch anytime between Pass & Play or 180° Rotate-to-Face turns."),
    ArcadeGame.BOWLING to HubEntry("STRIKE DUEL BOWLING", HubCategory.SPORTS, "10-pin physics bowling with lane aim, hook spin, strikes/spares & Bumper Rails! Includes Pass & Play or 180° Rotate-to-Face."),
    ArcadeGame.MEMORY_MATCH to HubEntry("FLIP MEMORY", HubCategory.PUZZLE, "Memory match scaling from Kids 3×2 icons up to Master 4×6 adult grids with rapid flashes & lookalike twin symbols!"),
    ArcadeGame.KING_GUARD to HubEntry("KING'S VANGUARD", HubCategory.COOP, "Co-op auto-attack horde defense! Shield the King in his central keep and pick 1 of 3 mighty upgrades at every kill milestone."),
    ArcadeGame.FIVE_CARD_MONTY to HubEntry("5-CARD MONTY", HubCategory.BOARD_CARD, "High-stakes sleight-of-hand survival! Track the Royal Queen Shield & Skull Traps through rapid swaps — last player standing wins!"),
    )

  fun titleOf(game: ArcadeGame): String = entries[game]?.title ?: game.name.replace('_', ' ')

  /** Games matching the search text, category and favourites filters, in hub order. */
  fun filter(query: String, category: HubCategory?, favoritesOnly: Boolean, favorites: Set<ArcadeGame>): Set<ArcadeGame> {
    val q = query.trim().lowercase()
    return entries
      .filter { (game, entry) ->
        (category == null || entry.category == category) &&
          (!favoritesOnly || game in favorites) &&
          (q.isEmpty() ||
            entry.title.lowercase().contains(q) ||
            entry.description.lowercase().contains(q) ||
            entry.category.label.lowercase().contains(q))
      }
      .keys
  }
}

/** Persisted hub state: favourites, recently played games and the list/grid view choice. */
object HubPreferences {
  private const val FILE = "crossfire_hub_prefs"
  private const val KEY_FAVORITES = "favorites"
  private const val KEY_RECENT = "recent"
  private const val KEY_COMPACT = "compact_grid"
  private const val MAX_RECENT = 6

  private var prefs: SharedPreferences? = null

  var favorites by mutableStateOf<Set<ArcadeGame>>(emptySet())
    private set
  var recent by mutableStateOf<List<ArcadeGame>>(emptyList())
    private set
  var compactGrid by mutableStateOf(false)
    private set

  fun init(context: Context) {
    if (prefs != null) return
    val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    prefs = p
    favorites = decode(p.getString(KEY_FAVORITES, "")).toSet()
    recent = decode(p.getString(KEY_RECENT, ""))
    compactGrid = p.getBoolean(KEY_COMPACT, false)
  }

  fun toggleFavorite(game: ArcadeGame) {
    favorites = if (game in favorites) favorites - game else favorites + game
    prefs?.edit()?.putString(KEY_FAVORITES, encode(favorites))?.apply()
  }

  fun recordPlayed(game: ArcadeGame) {
    if (game == ArcadeGame.PICKER) return
    recent = (listOf(game) + recent.filter { it != game }).take(MAX_RECENT)
    prefs?.edit()?.putString(KEY_RECENT, encode(recent))?.apply()
  }

  fun updateCompactGrid(value: Boolean) {
    compactGrid = value
    prefs?.edit()?.putBoolean(KEY_COMPACT, value)?.apply()
  }

  private fun encode(games: Collection<ArcadeGame>): String = games.joinToString(",") { it.name }

  private fun decode(raw: String?): List<ArcadeGame> =
    raw.orEmpty().split(',').mapNotNull { name -> ArcadeGame.entries.firstOrNull { it.name == name } }
}
