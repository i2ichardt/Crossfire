package com.example.model

/**
 * Single persisted high-score row for any game in the Arcade Hub.
 */
data class LeaderboardEntry(
  val id: String,
  val playerName: String,
  val score: Int,
  val modeTag: String,
  val detail: String = "",
  val timestampMs: Long = 0L,
)

/**
 * Defines how a game's leaderboard scores are ranked and formatted.
 */
data class LeaderboardMetricSpec(
  val primaryLabel: String,
  val unitSuffix: String = "PTS",
  val unitPrefix: String = "",
  val lowerIsBetter: Boolean = false,
) {
  fun format(score: Int): String {
    val num = formatWithCommas(score)
    val suffixPart = if (unitSuffix.isEmpty()) "" else " $unitSuffix"
    return "$unitPrefix$num$suffixPart"
  }
}

/**
 * Live celebration banner emitted when any game logs a Top 10 or #1 record.
 */
data class LeaderboardBannerEvent(
  val eventId: Long,
  val game: ArcadeGame,
  val playerName: String,
  val score: Int,
  val rank: Int,
  val isNewRecord: Boolean,
)

/**
 * Universal leaderboard metric metadata covering every playable game in the Arcade Hub.
 */
object LeaderboardCatalog {
  private val specs: Map<ArcadeGame, LeaderboardMetricSpec> =
    mapOf(
      ArcadeGame.CROSSFIRE to LeaderboardMetricSpec("MATCH GOALS", "GOALS"),
      ArcadeGame.COMBAT to LeaderboardMetricSpec("CAREER WINS", "WINS"),
      ArcadeGame.NASCAR to LeaderboardMetricSpec("RACE SCORE", "PTS"),
      ArcadeGame.BASE_DEFENSE to LeaderboardMetricSpec("SURVIVAL TIME", "SEC"),
      ArcadeGame.HOLD_STEADY to LeaderboardMetricSpec("LONGEST HOLD", "SEC"),
      ArcadeGame.ROAD_RUNNER to LeaderboardMetricSpec("SURVIVAL TIME", "SEC"),
      ArcadeGame.ROBOT_BOXING to LeaderboardMetricSpec("KNOCKOUT SCORE", "PTS"),
      ArcadeGame.SOLITAIRE_RACE to LeaderboardMetricSpec("FASTEST CLEAR", "SEC", lowerIsBetter = true),
      ArcadeGame.SAND_DRAIN to LeaderboardMetricSpec("FASTEST DRAIN", "SEC", lowerIsBetter = true),
      ArcadeGame.SCRATCH_RACE to LeaderboardMetricSpec("TICKETS CLEARED", "CARDS"),
      ArcadeGame.DOT_LINK to LeaderboardMetricSpec("BEST CHAIN", "LINK"),
      ArcadeGame.CONNECT_FOUR to LeaderboardMetricSpec("CAREER WINS", "WINS"),
      ArcadeGame.CHECKERS to LeaderboardMetricSpec("CAREER WINS", "WINS"),
      ArcadeGame.TIC_TAC_TOE to LeaderboardMetricSpec("CAREER WINS", "WINS"),
      ArcadeGame.DOTS_BOXES to LeaderboardMetricSpec("CAREER WINS", "WINS"),
      ArcadeGame.FLICK_SHUFFLE to LeaderboardMetricSpec("BULLSEYE SCORE", "PTS"),
      ArcadeGame.FLICK_SOCCER to LeaderboardMetricSpec("MATCH GOALS", "GOALS"),
      ArcadeGame.SLINGSHOT_SIEGE to LeaderboardMetricSpec("FORTRESS SCORE", "PTS"),
      ArcadeGame.SLING_PUCK to LeaderboardMetricSpec("SLING SHOTS", "SHOTS"),
      ArcadeGame.PLUMBER_DASH to LeaderboardMetricSpec("STAGES CLEARED", "STAGES"),
      ArcadeGame.RED_LIGHT_GREEN_LIGHT to LeaderboardMetricSpec("RUN SCORE", "PTS"),
      ArcadeGame.SIMON_BLITZ to LeaderboardMetricSpec("LONGEST CHAIN", "NOTES"),
      ArcadeGame.CORNHOLE_TOSS to LeaderboardMetricSpec("CORNHOLE SCORE", "PTS"),
      ArcadeGame.GAUNTLET_MAZE to LeaderboardMetricSpec("GAUNTLET SCORE", "PTS"),
      ArcadeGame.SPACE_INVADERS to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.SNAP_MATCH to LeaderboardMetricSpec("FASTEST SNAP", "MS", lowerIsBetter = true),
      ArcadeGame.WOODEN_MAZE to LeaderboardMetricSpec("MAZE CLEARS", "PTS"),
      ArcadeGame.MOTO_CROSS to LeaderboardMetricSpec("STUNT SCORE", "PTS"),
      ArcadeGame.FOOS_KICK to LeaderboardMetricSpec("KICKS WON", "KICKS"),
      ArcadeGame.MINESWEEPER to LeaderboardMetricSpec("SWEEP SCORE", "PTS"),
      ArcadeGame.GALLERY_SHOOT to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.ZIPPER_BLITZ to LeaderboardMetricSpec("ZIPPERS UNZIPPED", "ZIPS"),
      ArcadeGame.FRUIT_SLICE to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.DERBY_LOGIC to LeaderboardMetricSpec("BEST BANKROLL", "", unitPrefix = "$"),
      ArcadeGame.FROGGER_DUEL to LeaderboardMetricSpec("RIVER CROSSINGS", "HOPS"),
      ArcadeGame.BISTRO_COOP to LeaderboardMetricSpec("CO-OP SCORE", "PTS"),
      ArcadeGame.HARVEST_COOP to LeaderboardMetricSpec("HARVEST SCORE", "PTS"),
      ArcadeGame.SLIDE_PUZZLE to LeaderboardMetricSpec("PUZZLES SOLVED", "SOLVES"),
      ArcadeGame.COLOR_BY_NUMBER to LeaderboardMetricSpec("TILES PAINTED", "TILES"),
      ArcadeGame.MIRROR_LASER to LeaderboardMetricSpec("BEAMS SOLVED", "BEAMS"),
      ArcadeGame.MINI_GOLF to LeaderboardMetricSpec("TOURNAMENT SCORE", "PTS"),
      ArcadeGame.BOWLING to LeaderboardMetricSpec("HIGH GAME", "PTS"),
      ArcadeGame.MEMORY_MATCH to LeaderboardMetricSpec("PAIRS FOUND", "PAIRS"),
      ArcadeGame.KING_GUARD to LeaderboardMetricSpec("WAVES & KILLS", "PTS"),
      ArcadeGame.FIVE_CARD_MONTY to LeaderboardMetricSpec("SURVIVAL SCORE", "PTS"),
      ArcadeGame.BOSS_BARRAGE to LeaderboardMetricSpec("SURVIVAL TIME", "SEC"),
      ArcadeGame.FLOOR_DROP to LeaderboardMetricSpec("SURVIVAL TIME", "SEC"),
      ArcadeGame.GUITAR_DUEL to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.GATE_RUSH_3D to LeaderboardMetricSpec("PEAK SQUAD", "UNITS"),
      ArcadeGame.JUMP_ROPE to LeaderboardMetricSpec("BEST STREAK", "JUMPS"),
      ArcadeGame.EGG_HUNT to LeaderboardMetricSpec("BEST HAUL", "EGGS"),
      ArcadeGame.SKEEBALL to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.LAWN_MOWER to LeaderboardMetricSpec("COVERAGE", "%"),
      ArcadeGame.CHESS to LeaderboardMetricSpec("CAREER WINS", "WINS"),
      ArcadeGame.FLAPPY_DUEL to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.CRAFT_BENCH to LeaderboardMetricSpec("FASTEST WIN", "SEC", lowerIsBetter = true),
      ArcadeGame.ARCADE_HOOPS to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.COIN_PUSHER to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.WHACK_A_MOLE to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.HANGMAN to LeaderboardMetricSpec("BEST STREAK", "WORDS"),
      ArcadeGame.WHEEL_OF_FORTUNE to LeaderboardMetricSpec("HIGHEST BANK", "", unitPrefix = "$"),
      ArcadeGame.ASTEROIDS to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.BALLOON_ARCHERY to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.PONG to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.BRICK_BREAKER to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.LIGHT_CYCLES to LeaderboardMetricSpec("CAREER WINS", "WINS"),
      ArcadeGame.AIR_HOCKEY to LeaderboardMetricSpec("MATCH GOALS", "GOALS"),
      ArcadeGame.PINBALL to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.MAZE_CHOMP to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.SLOT_CAR to LeaderboardMetricSpec("BEST SCORE", "PTS"),
      ArcadeGame.BUMPER_ARENA to LeaderboardMetricSpec("KNOCKOUTS", "KOs"),
      ArcadeGame.HILL_CLIMB to LeaderboardMetricSpec("DISTANCE", "M"),
      ArcadeGame.BATTLESHIP to LeaderboardMetricSpec("HITS SCORED", "HITS"),
      ArcadeGame.DICE_ROYALE to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.REVERSI to LeaderboardMetricSpec("DISC SCORE", "DISCS"),
      ArcadeGame.WORD_BLITZ to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.TOWER_STACK to LeaderboardMetricSpec("FLOORS", "FLRS"),
      ArcadeGame.BUZZER_TRIVIA to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.BOMB_SQUAD to LeaderboardMetricSpec("DEFUSALS", "PTS"),
      ArcadeGame.SNAKE_ARENA to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.MISSILE_COMMAND to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.CENTIPEDE to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.DRIFT_GP to LeaderboardMetricSpec("RACE SCORE", "PTS"),
      ArcadeGame.SUBMARINE_RUN to LeaderboardMetricSpec("MISSION SCORE", "PTS"),
      ArcadeGame.BILLIARDS to LeaderboardMetricSpec("FRAME SCORE", "PTS"),
      ArcadeGame.DARTS_501 to LeaderboardMetricSpec("CHECKOUT SCORE", "PTS"),
      ArcadeGame.SUMO_PUSH to LeaderboardMetricSpec("SUMO SCORE", "PTS"),
      ArcadeGame.BLACKJACK to LeaderboardMetricSpec("TOP STACK", "PTS"),
      ArcadeGame.MANCALA to LeaderboardMetricSpec("BEST STONES", "STONES"),
      ArcadeGame.WILD_STACK to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.MERGE_2048 to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.SUDOKU_BLITZ to LeaderboardMetricSpec("SPEED SCORE", "PTS"),
      ArcadeGame.PIPE_FLOW to LeaderboardMetricSpec("CIRCUIT SCORE", "PTS"),
      ArcadeGame.TUG_OF_WAR to LeaderboardMetricSpec("PULL SCORE", "PTS"),
      ArcadeGame.CANOE_RAPIDS to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.ROBOT_WALK to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.PARACHUTE_CATCH to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.BALLOON_KEEPY to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.COASTER_BALANCE to LeaderboardMetricSpec("TICKETS WON", "TIX"),
      ArcadeGame.ICE_CREAM_STACK to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.FIREWORKS_FINALE to LeaderboardMetricSpec("SHOW SCORE", "PTS"),
      ArcadeGame.SNACK_TOSS to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.GHOST_FLASHLIGHT to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.TRAIN_BRIDGE to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.TANDEM_SUB to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.PARADE_BAND to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.BLIND_MAZE_GUIDE to LeaderboardMetricSpec("TEAM SCORE", "PTS"),
      ArcadeGame.SAFE_CRACKER to LeaderboardMetricSpec("VAULT SCORE", "PTS"),
      ArcadeGame.BUBBLE_CARRIER to LeaderboardMetricSpec("BALANCE SCORE", "PTS"),
      ArcadeGame.METAL_DETECTOR to LeaderboardMetricSpec("GOLD SCORE", "PTS"),
      ArcadeGame.BOOK_SQUIRM to LeaderboardMetricSpec("PAGES", "PGS"),
      ArcadeGame.HEX_HEAT to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.FLAG_FAKEOUT to LeaderboardMetricSpec("HIGH SCORE", "PTS"),
      ArcadeGame.SPRINT_MASH to LeaderboardMetricSpec("SPRINT SCORE", "PTS"),
      ArcadeGame.CRITTER_COUNT to LeaderboardMetricSpec("COUNT SCORE", "PTS"),
      ArcadeGame.FACE_MIRROR to LeaderboardMetricSpec("FACE SCORE", "PTS"),
      ArcadeGame.MICRO_BLITZ to LeaderboardMetricSpec("BLITZ SCORE", "PTS"),
    )

  fun specFor(game: ArcadeGame): LeaderboardMetricSpec =
    specs[game] ?: LeaderboardMetricSpec("HIGH SCORE", "PTS")

  fun formatScore(game: ArcadeGame, score: Int): String = specFor(game).format(score)
}

private fun formatWithCommas(value: Int): String {
  val neg = value < 0
  val digits = kotlin.math.abs(value.toLong()).toString()
  val sb = StringBuilder(digits.length + digits.length / 3 + 1)
  if (neg) sb.append('-')
  for (i in digits.indices) {
    if (i > 0 && (digits.length - i) % 3 == 0) sb.append(',')
    sb.append(digits[i])
  }
  return sb.toString()
}
