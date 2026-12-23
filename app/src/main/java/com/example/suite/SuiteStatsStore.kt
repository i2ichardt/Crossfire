package com.example.suite

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateMapOf
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.GameMode

data class SuiteGameStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val highScore: Int = 0,
)

/**
 * Lightweight SharedPreferences-backed stats tracker for the 15 Arcade Suite games.
 * Keeps `PreferencesRepository.kt` concise while providing live Compose reactivity
 * and seamless integration with `LeaderboardStore` and `CareerSummaryMapper`.
 */
object SuiteStatsStore {
  private const val PREF_FILE = "crossfire_suite_stats"
  private var prefs: SharedPreferences? = null
  private val cache = mutableStateMapOf<ArcadeGame, SuiteGameStats>()

  val games: List<ArcadeGame> =
    listOf(
      ArcadeGame.BRICK_BREAKER,
      ArcadeGame.LIGHT_CYCLES,
      ArcadeGame.AIR_HOCKEY,
      ArcadeGame.PINBALL,
      ArcadeGame.MAZE_CHOMP,
      ArcadeGame.SLOT_CAR,
      ArcadeGame.BUMPER_ARENA,
      ArcadeGame.HILL_CLIMB,
      ArcadeGame.BATTLESHIP,
      ArcadeGame.DICE_ROYALE,
      ArcadeGame.REVERSI,
      ArcadeGame.WORD_BLITZ,
      ArcadeGame.TOWER_STACK,
      ArcadeGame.BUZZER_TRIVIA,
      ArcadeGame.BOMB_SQUAD,
      ArcadeGame.SNAKE_ARENA,
      ArcadeGame.MISSILE_COMMAND,
      ArcadeGame.CENTIPEDE,
      ArcadeGame.DRIFT_GP,
      ArcadeGame.SUBMARINE_RUN,
      ArcadeGame.BILLIARDS,
      ArcadeGame.DARTS_501,
      ArcadeGame.SUMO_PUSH,
      ArcadeGame.BLACKJACK,
      ArcadeGame.MANCALA,
      ArcadeGame.WILD_STACK,
      ArcadeGame.MERGE_2048,
      ArcadeGame.SUDOKU_BLITZ,
      ArcadeGame.PIPE_FLOW,
      ArcadeGame.TUG_OF_WAR,
      ArcadeGame.CANOE_RAPIDS,
      ArcadeGame.ROBOT_WALK,
      ArcadeGame.PARACHUTE_CATCH,
      ArcadeGame.BALLOON_KEEPY,
      ArcadeGame.COASTER_BALANCE,
      ArcadeGame.ICE_CREAM_STACK,
      ArcadeGame.FIREWORKS_FINALE,
      ArcadeGame.SNACK_TOSS,
      ArcadeGame.GHOST_FLASHLIGHT,
      ArcadeGame.TRAIN_BRIDGE,
      ArcadeGame.TANDEM_SUB,
      ArcadeGame.PARADE_BAND,
      ArcadeGame.BLIND_MAZE_GUIDE,
      ArcadeGame.SAFE_CRACKER,
      ArcadeGame.BUBBLE_CARRIER,
      ArcadeGame.METAL_DETECTOR,
      ArcadeGame.BOOK_SQUIRM,
      ArcadeGame.HEX_HEAT,
      ArcadeGame.FLAG_FAKEOUT,
      ArcadeGame.SPRINT_MASH,
      ArcadeGame.CRITTER_COUNT,
      ArcadeGame.FACE_MIRROR,
      ArcadeGame.MICRO_BLITZ,
    )

  fun init(context: Context) {
    if (prefs != null) return
    val p = context.applicationContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
    prefs = p
    for (g in games) {
      val k = g.name.lowercase()
      cache[g] =
        SuiteGameStats(
          p1Wins = p.getInt("${k}_p1", 0),
          p2Wins = p.getInt("${k}_p2", 0),
          cpuWins = p.getInt("${k}_cpu", 0),
          totalMatches = p.getInt("${k}_tot", 0),
          highScore = p.getInt("${k}_hi", 0),
        )
    }
  }

  fun statsOf(game: ArcadeGame): SuiteGameStats = cache[game] ?: SuiteGameStats()

  fun recordMatch(
    game: ArcadeGame,
    winnerIsP1: Boolean?,
    isTwoPlayer: Boolean,
    isSoloOrCoop: Boolean,
    p1Score: Int,
    p2Score: Int = 0,
    modeTag: String,
    detail: String = "",
  ) {
    val best = maxOf(p1Score, p2Score).coerceAtLeast(0)
    val prev = statsOf(game)
    val updated =
      prev.copy(
        p1Wins = if (!isSoloOrCoop && winnerIsP1 == true) prev.p1Wins + 1 else if (isSoloOrCoop && winnerIsP1 == true) prev.p1Wins + 1 else prev.p1Wins,
        p2Wins = if (!isSoloOrCoop && isTwoPlayer && winnerIsP1 == false) prev.p2Wins + 1 else prev.p2Wins,
        cpuWins = if (!isSoloOrCoop && !isTwoPlayer && winnerIsP1 == false) prev.cpuWins + 1 else prev.cpuWins,
        totalMatches = prev.totalMatches + 1,
        highScore = maxOf(prev.highScore, best),
      )
    cache[game] = updated
    prefs?.edit()?.apply {
      val k = game.name.lowercase()
      putInt("${k}_p1", updated.p1Wins)
      putInt("${k}_p2", updated.p2Wins)
      putInt("${k}_cpu", updated.cpuWins)
      putInt("${k}_tot", updated.totalMatches)
      putInt("${k}_hi", updated.highScore)
      apply()
    }

    if (best > 0) {
      SuiteParkPrefs.recordTickets(best)
    }

    if (isSoloOrCoop) {
      val name = if (modeTag.contains("CO-OP", ignoreCase = true)) "${SuiteParkPrefs.kid1Name} & ${SuiteParkPrefs.kid2Name}" else LeaderboardStore.p1Name
      if (best > 0) {
        LeaderboardStore.recordScore(game, name, best, modeTag, detail)
      }
    } else if (winnerIsP1 != null) {
      val gm = if (isTwoPlayer) GameMode.TWO_PLAYER_LOCAL else GameMode.ONE_PLAYER_CPU
      LeaderboardStore.recordMatchWinner(game, winnerIsP1, gm, best, modeTag, detail)
    } else if (best > 0) {
      LeaderboardStore.recordScore(game, LeaderboardStore.p1Name, best, modeTag, detail)
    }
  }
}
