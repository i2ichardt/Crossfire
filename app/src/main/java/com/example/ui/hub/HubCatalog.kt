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
    ArcadeGame.BOWLING to HubEntry("STRIKE DUEL BOWLING", HubCategory.SPORTS, "Full-screen 10-pin bowling that flips 180° to face each player on their turn! Swipe-up or slingshot hook throws & Bumper Rails."),
    ArcadeGame.MEMORY_MATCH to HubEntry("FLIP MEMORY", HubCategory.PUZZLE, "Memory match scaling from Kids 3×2 icons up to Master 4×6 adult grids with rapid flashes & lookalike twin symbols!"),
    ArcadeGame.KING_GUARD to HubEntry("KING'S VANGUARD", HubCategory.COOP, "Co-op auto-attack horde defense! Shield the King in his central keep and pick 1 of 3 mighty upgrades at every kill milestone."),
    ArcadeGame.FIVE_CARD_MONTY to HubEntry("5-CARD MONTY", HubCategory.BOARD_CARD, "High-stakes sleight-of-hand survival! Track the Royal Queen Shield & Skull Traps through rapid swaps — last player standing wins!"),
    ArcadeGame.BOSS_BARRAGE to HubEntry("BOSS BARRAGE", HubCategory.ACTION, "Move left & right to dodge plasma fans, bouncing meteors & orbital lasers in a competitive boss fight — last fighter standing wins!"),
    ArcadeGame.FLOOR_DROP to HubEntry("TRAPFLOOR RUN", HubCategory.PARTY, "Random stone floor tiles crack and drop into the abyss! Keep running to safe tiles and grab stars — last survivor wins!"),
    ArcadeGame.GUITAR_DUEL to HubEntry("FRET SHREDDER", HubCategory.PARTY, "4-lane Guitar Hero rhythm duel! Strike scrolling notes & hold sustains across 3 rock tracks for 4x streak multipliers!"),
    ArcadeGame.GATE_RUSH_3D to HubEntry("CROWD RUSH 3D", HubCategory.ACTION, "3D auto-runner through ×2 & ÷2 math gates to grow your stick & minion squad, then battle the Boss Titan — last one standing wins!"),
    ArcadeGame.JUMP_ROPE to HubEntry("ROPE RIVALS", HubCategory.PARTY, "Competitive jump rope duel! Time leaps over spinning ropes, survive Double-Dutch speed surges & spin reversals — last jumper standing wins!"),
    ArcadeGame.EGG_HUNT to HubEntry("EASTER EGG HUNT", HubCategory.PARTY, "Shared-screen Easter egg hunt! Eggs stay hidden until you get close — follow hot/cold proximity icons & collect the most before time runs out!"),
    ArcadeGame.SKEEBALL to HubEntry("BOARDWALK SKEEBALL", HubCategory.SPORTS, "Competitive boardwalk skeeball! Flick balls up the wooden ramp into 10–50pt rings & twin 100-pt corner jackpots in 180° Flip or Split-Lane Race."),
    ArcadeGame.LAWN_MOWER to HubEntry("TURF MOWERS", HubCategory.COOP, "Competitive Turf War where the most grass mowed wins, PLUS a Co-Op Yard Blitz mode to clear the whole lawn before time expires!"),
    ArcadeGame.CHESS to HubEntry("CLASSIC CHESS", HubCategory.BOARD_CARD, "Full 8×8 tournament chess with castling, en passant, pawn promotion, live chess clocks, 180° turn flip option & 10-level AI engine."),
    ArcadeGame.FLAPPY_DUEL to HubEntry("FLAP RIVALS", HubCategory.ACTION, "Competitive twin-sky flappy race PLUS Co-Op Gates where birds weave through P1-Only, P2-Only, Split Dual & Shared Both gaps!"),
    ArcadeGame.CRAFT_BENCH to HubEntry("CRAFT BENCH DUEL", HubCategory.PUZZLE, "Competitive 3×3 voxel crafting bench race! Drag & drop materials into the right slots, hit CRAFT!, and fulfill every item order first."),
    ArcadeGame.ARCADE_HOOPS to HubEntry("ARCADE HOOPS", HubCategory.SPORTS, "Pop-a-shot basketball duel! Time the back-and-forth aiming arrow, mash LAUNCH BALL for swishes, 2× Gold Money Balls & Clutch sliding hoops!"),
    ArcadeGame.COIN_PUSHER to HubEntry("COIN PUSHER 3D", HubCategory.ACTION, "3D competitive coin pusher! Drop coins onto the moving shelf to topple tall 3D Coin Towers, complete Foil Card Sets & trigger Mega Coins & Coin Showers!"),
    ArcadeGame.WHACK_A_MOLE to HubEntry("WHACK RIVALS", HubCategory.PARTY, "Competitive twin 3×3 Whack-a-Mole duel PLUS a 12-hole Co-Op Team Blitz with Boss Moles, Golden Moles, Helmet Moles & Bomb Critters!"),
    ArcadeGame.HANGMAN to HubEntry("HANGMAN DUEL", HubCategory.PARTY, "Classic Hangman! Let a non-playing Host type a secret custom category & word with privacy handoff, or play CPU's 50-word lists across 6 categories in 1P, 2P Versus, or 2P Co-Op!"),
    ArcadeGame.WHEEL_OF_FORTUNE to HubEntry("FORTUNE WHEEL", HubCategory.PARTY, "Wheel of Fortune TV puzzle show! Spin the 24-wedge wheel, guess consonants for cash, buy vowels ($250), dodge Bankrupt & solve the glowing 4-row board in 1P vs CPU or 2P Local!"),
    ArcadeGame.ASTEROIDS to HubEntry("ASTEROID RUSH", HubCategory.ACTION, "Two-player shared-screen Asteroids! Team up in Co-Op High Score with shared lives, or race to the target score first where every death subtracts points from your total!"),
    ArcadeGame.BALLOON_ARCHERY to HubEntry("BALLOON BOW", HubCategory.ACTION, "Draw your recurve bow on the side as 6 colored balloon tiers float up & out of the screen! Play Split-Screen 2P, Turn-Based, or Solo — highscore wins!"),
    ArcadeGame.PONG to HubEntry("NEON PONG", HubCategory.SPORTS, "120Hz Neon Pong with real curve spin, Arcade Power-Ups (Wide Paddle, Hyper Smash, Multi-Ball & Shield), 2P Simultaneous Tabletop Duel, 1P vs AI, and Endless Rally High Score!"),
    ArcadeGame.BRICK_BREAKER to HubEntry("BRICK BREAKER", HubCategory.ACTION, "Twin-field arcade brick breaker! Smash power-up bricks for multi-ball, wide paddle & laser shots in Solo, CPU, or 2P duel."),
    ArcadeGame.LIGHT_CYCLES to HubEntry("LIGHT CYCLES", HubCategory.ACTION, "High-speed neon trail duel! Box in your rival without crashing into light ribbons or arena walls."),
    ArcadeGame.AIR_HOCKEY to HubEntry("AIR HOCKEY PRO", HubCategory.SPORTS, "Tabletop frictionless air hockey! Bank high-speed shots off glowing rails in 2P duel or against a fierce CPU."),
    ArcadeGame.PINBALL to HubEntry("ARCADE PINBALL", HubCategory.ACTION, "Classic neon pinball cabinet! Flip the chrome ball into pop bumpers, drop targets & slingshots for combo jackpots."),
    ArcadeGame.MAZE_CHOMP to HubEntry("MAZE CHOMP", HubCategory.ACTION, "Retro pellet maze runner! Gobble dots, trigger power berries to chomp ghosts & race through stages."),
    ArcadeGame.SLOT_CAR to HubEntry("SLOT CAR TURBO", HubCategory.RACING, "Two-lane slot car track! Hold throttle down straights, feather through corners or fly off the rail."),
    ArcadeGame.BUMPER_ARENA to HubEntry("BUMPER KNOCKOFF", HubCategory.RACING, "Top-down arena brawler! Ram rival bumper karts off the shrinking island to survive and score knockouts."),
    ArcadeGame.HILL_CLIMB to HubEntry("HILL CLIMB RALLY", HubCategory.RACING, "Physics suspension hill climber! Balance throttle & brake across steep ridges, grab fuel cans & chase distance."),
    ArcadeGame.BATTLESHIP to HubEntry("BATTLESHIP RADAR", HubCategory.BOARD_CARD, "Naval grid tactics! Hunt down your rival's hidden fleet with radar pings and sink all 5 ships first."),
    ArcadeGame.DICE_ROYALE to HubEntry("DICE ROYALE", HubCategory.BOARD_CARD, "Push-your-luck dice showdown! Hold keepers, chase straights, full houses & Yahtzee-style combos across 5 rounds."),
    ArcadeGame.REVERSI to HubEntry("REVERSI", HubCategory.BOARD_CARD, "Classic 8×8 Othello strategy! Outflank rival discs to flip entire lines and dominate the corners."),
    ArcadeGame.WORD_BLITZ to HubEntry("WORD BLITZ", HubCategory.PUZZLE, "Fast 4×4 letter grid scramble! Swipe or tap adjacent tiles to chain words and beat the clock."),
    ArcadeGame.TOWER_STACK to HubEntry("TOWER STACK", HubCategory.COOP, "Precision block-dropper! Align swinging girders with pixel timing in Solo, 2P Duel, or Co-op sky-stacking."),
    ArcadeGame.BUZZER_TRIVIA to HubEntry("BUZZER TRIVIA", HubCategory.PARTY, "Couch game-show trivia duel! Buzz in fast across science, pop culture, geography & arcade history."),
    ArcadeGame.BOMB_SQUAD to HubEntry("BOMB SQUAD", HubCategory.COOP, "Co-op defusal thriller! Cut color-coded wires, crack keypad clues & flip safety switches before zero."),
    ArcadeGame.SNAKE_ARENA to HubEntry("SNAKE ARENA", HubCategory.ACTION, "Grow longer on glowing apples with warp portals, golden speed apples & a head-to-head 2P battle mode!"),
    ArcadeGame.MISSILE_COMMAND to HubEntry("MISSILE COMMAND", HubCategory.ACTION, "Defend all 6 skyline domes from incoming meteors with chain-reaction interceptor blasts in Solo or 2P Co-op."),
    ArcadeGame.CENTIPEDE to HubEntry("CENTIPEDE BLASTER", HubCategory.ACTION, "Vertical bug-shooter through destructible mushroom fields with splitting centipede waves & spider bonuses."),
    ArcadeGame.DRIFT_GP to HubEntry("DRIFT GP", HubCategory.RACING, "Top-down hairpin racing circuit with rubber tire skids, yellow boost pads & 1P/CPU/2P 3-lap races."),
    ArcadeGame.SUBMARINE_RUN to HubEntry("SUBMARINE RUN", HubCategory.RACING, "Side-scrolling underwater mission dodging naval mines, surfacing for oxygen & sinking patrol ships."),
    ArcadeGame.BILLIARDS to HubEntry("BILLIARDS 8-BALL", HubCategory.SPORTS, "Top-down pool with drag-to-aim cue power, elastic ball physics, bank shots & 1P vs CPU or 2P pass-and-play."),
    ArcadeGame.DARTS_501 to HubEntry("DARTS 501", HubCategory.SPORTS, "Classic bristle dartboard with double/triple rings, Bullseyes, bust rules & exact-zero checkout racing."),
    ArcadeGame.SUMO_PUSH to HubEntry("SUMO RING PUSH", HubCategory.SPORTS, "Rapid-tap tabletop sumo wrestling! Shove your rival out of the clay dohyo ring to claim best of 5 bouts."),
    ArcadeGame.BLACKJACK to HubEntry("BLACKJACK 21", HubCategory.BOARD_CARD, "Classic 21 card table using arcade points only! Hit, Stand or Double across a 5-hand Solo or 2P showdown."),
    ArcadeGame.MANCALA to HubEntry("MANCALA", HubCategory.BOARD_CARD, "Carved wooden pit-and-stone strategy game with counterclockwise sowing, extra turns & opposite-pit captures."),
    ArcadeGame.WILD_STACK to HubEntry("WILD STACK", HubCategory.BOARD_CARD, "Fast color-and-number shedding card game with Skip, +2 attacks & Wild color-shifting bursts."),
    ArcadeGame.MERGE_2048 to HubEntry("2048 MERGE DUEL", HubCategory.PUZZLE, "Slide-and-combine number tiles to reach 2048 in Solo Zen mode or a frantic 60-second 2P Blitz!"),
    ArcadeGame.SUDOKU_BLITZ to HubEntry("SUDOKU BLITZ", HubCategory.PUZZLE, "Classic 9×9 number grid with conflict highlights, mistake tracking & speed-based leaderboard scoring."),
    ArcadeGame.PIPE_FLOW to HubEntry("PIPE FLOW", HubCategory.PUZZLE, "Rotate glowing conduits to route power from the source to the exit terminal before the timer hits zero."),
    ArcadeGame.TUG_OF_WAR to HubEntry("TUG OF WAR TAP", HubCategory.PARTY, "Frantic 2P couch showdown with rapid-tap streaks, Golden Surge power boosts & a mud-pit finish line."),
    ArcadeGame.CANOE_RAPIDS to HubEntry("CANOE RAIDERS", HubCategory.COOP, "Stand side-by-side! Kid 1 rows LEFT oar, Kid 2 rows RIGHT oar to dodge river boulders and scoop up rubber ducks."),
    ArcadeGame.ROBOT_WALK to HubEntry("GIANT ROBOT WALK", HubCategory.COOP, "Hilarious teamwork! Alternate tapping LEFT LEG and RIGHT LEG in sync to march a goofy mascot without tipping over."),
    ArcadeGame.PARACHUTE_CATCH to HubEntry("PARACHUTE CATCH", HubCategory.COOP, "Hold opposite ends of the prize net together to catch colorful parachuting plushies while dodging heavy anvils!"),
    ArcadeGame.BALLOON_KEEPY to HubEntry("KEEPY-UPPY", HubCategory.COOP, "Tap to keep up to 3 giant colorful balloons bouncing high in the air without letting any touch the grass!"),
    ArcadeGame.COASTER_BALANCE to HubEntry("COASTER BALANCE", HubCategory.COOP, "One kid holds BRAKE, the other holds BOOST! Keep the runaway roller-coaster cart upright over wild sunset hills."),
    ArcadeGame.ICE_CREAM_STACK to HubEntry("ICE CREAM STACK", HubCategory.COOP, "Build giant waffle cones from the bottom up! Kid 1 taps Pink/Mint, Kid 2 taps Choco/Vanilla before time melts."),
    ArcadeGame.FIREWORKS_FINALE to HubEntry("FIREWORKS FINALE", HubCategory.COOP, "Count down 3-2-1 together! Launch twin rockets at the same moment for massive golden finale bursts."),
    ArcadeGame.SNACK_TOSS to HubEntry("SNACK CART TOSS", HubCategory.COOP, "Kid 1 flicks popcorn and hot dogs off the cart while Kid 2 slides the basket across the midway to catch them!"),
    ArcadeGame.GHOST_FLASHLIGHT to HubEntry("FLASHLIGHT GHOSTS", HubCategory.COOP, "Cute haunted house! One kid drags the flashlight beam to reveal silly ghosts while the other taps to scoop them up."),
    ArcadeGame.TRAIN_BRIDGE to HubEntry("RUNAWAY BRIDGE", HubCategory.COOP, "A toy park train is chugging toward a gap! Snap the matching BLUE or RED rail beam in place just in time."),
    ArcadeGame.TANDEM_SUB to HubEntry("TANDEM SUB", HubCategory.COOP, "Kid 1 steers the yellow submarine's height while Kid 2 fires the grabber claw to collect sunken ocean treasures!"),
    ArcadeGame.PARADE_BAND to HubEntry("PARADE BAND", HubCategory.COOP, "Tap drums and cymbals together right on the beat line to keep the park marching band crowd cheering!"),
    ArcadeGame.BLIND_MAZE_GUIDE to HubEntry("BLIND MAZE GUIDE", HubCategory.COOP, "No-peek accelerometer maze! One kid tilts blind while the Spotter shouts or sends haptic buzz cues past mud traps."),
    ArcadeGame.SAFE_CRACKER to HubEntry("HAPTIC SAFE", HubCategory.COOP, "Eyes-closed vault cracking! Tilt to spin the brass dial, feel detent clicks & hold still on the sweet-spot buzz."),
    ArcadeGame.BUBBLE_CARRIER to HubEntry("LEVEL TRAY", HubCategory.COOP, "No-look steady hands! Balance fizzy park drinks flat using edge-warning vibrations as queue breezes push them."),
    ArcadeGame.METAL_DETECTOR to HubEntry("TREASURE BUZZ", HubCategory.COOP, "Blind metal detector hunt! Sweep the beach by tilting until Geiger-counter buzzes go wild, then dig gold!"),
    ArcadeGame.BOOK_SQUIRM to HubEntry("PAGE SQUIRM", HubCategory.PARTY, "Giant storybook pages slam down! Dash into the open cutout slot before you get squished in Solo or 2P!"),
    ArcadeGame.HEX_HEAT to HubEntry("HEX HEAT", HubCategory.PARTY, "Lava floor color callout! Race to hop onto the called glowing hexagon before the other tiles drop!"),
    ArcadeGame.FLAG_FAKEOUT to HubEntry("FLAG FAKEOUT", HubCategory.PARTY, "Watch the sneaky captain raise RED or BLUE flags with double fake-outs — tap the final flag first!"),
    ArcadeGame.SPRINT_MASH to HubEntry("SPRINT MASH", HubCategory.PARTY, "100m photo-finish track duel! Alternate LEFT and RIGHT cleats in rhythm to rocket past your rival!"),
    ArcadeGame.CRITTER_COUNT to HubEntry("CRITTER COUNT", HubCategory.PARTY, "Ducks, ghosts & balloons zoom across the stage — count ONLY the called critter without blinking!"),
    ArcadeGame.FACE_MIRROR to HubEntry("SILLY FACE MATCH", HubCategory.PARTY, "Flip hats, eyes, and goofy mouths to mirror the target mascot face before the clock hits zero!"),
    ArcadeGame.MICRO_BLITZ to HubEntry("5-SEC BLITZ", HubCategory.PARTY, "Rapid-fire microgame gauntlet! Beat 8 silly 4-second dares (including tilt!) with shrinking bomb fuses & SPEED UP waves!"),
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
  private const val KEY_SPRITE_ART = "sprite_art_style"
  private const val MAX_RECENT = 6

  private var prefs: SharedPreferences? = null

  var favorites by mutableStateOf<Set<ArcadeGame>>(emptySet())
    private set
  var recent by mutableStateOf<List<ArcadeGame>>(emptyList())
    private set
  var compactGrid by mutableStateOf(false)
    private set
  var spriteArtStyle by mutableStateOf(com.example.ui.retro.SpriteArtStyle.PIXEL_16BIT)
    private set

  fun init(context: Context) {
    if (prefs != null) return
    val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    prefs = p
    favorites = decode(p.getString(KEY_FAVORITES, "")).toSet()
    recent = decode(p.getString(KEY_RECENT, ""))
    compactGrid = p.getBoolean(KEY_COMPACT, false)
    val savedArt = p.getString(KEY_SPRITE_ART, null)
    spriteArtStyle =
      com.example.ui.retro.SpriteArtStyle.entries.firstOrNull { it.name == savedArt }
        ?: com.example.ui.retro.SpriteArtStyle.PIXEL_16BIT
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

  fun updateSpriteArtStyle(value: com.example.ui.retro.SpriteArtStyle) {
    spriteArtStyle = value
    prefs?.edit()?.putString(KEY_SPRITE_ART, value.name)?.apply()
  }

  private fun encode(games: Collection<ArcadeGame>): String = games.joinToString(",") { it.name }

  private fun decode(raw: String?): List<ArcadeGame> =
    raw.orEmpty().split(',').mapNotNull { name -> ArcadeGame.entries.firstOrNull { it.name == name } }
}
