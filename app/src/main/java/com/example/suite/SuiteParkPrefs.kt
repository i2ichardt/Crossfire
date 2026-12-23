package com.example.suite

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame

data class ParkSticker(
  val id: String,
  val title: String,
  val hint: String,
  val color: Color,
  val symbol: String, // "STAR", "CROWN", "BOAT", "ROBOT", "FIREWORK", "CONE", "BOLT", "MEDAL", "HEART"
  val unlocked: Boolean,
  val progressText: String,
)

data class QueueChallengeState(
  val active: Boolean = false,
  val games: List<ArcadeGame> = emptyList(),
  val currentIndex: Int = 0,
  val combinedTickets: Int = 0,
  val completed: Boolean = false,
) {
  val currentGame: ArcadeGame?
    get() = games.getOrNull(currentIndex)

  val hasNextGame: Boolean
    get() = active && currentIndex < games.lastIndex
}

object SuiteParkPrefs {
  private const val PREF_FILE = "park_queue_companion_prefs"
  private var prefs: SharedPreferences? = null

  val jerseyColors: List<Pair<String, Long>> =
    listOf(
      "SKY" to 0xFF38BDF8,
      "MINT" to 0xFF4ADE80,
      "GOLD" to 0xFFFACC15,
      "PINK" to 0xFFF472B6,
      "CORAL" to 0xFFFB7185,
      "ORANGE" to 0xFFF97316,
      "VIOLET" to 0xFFA855F7,
    )

  var soundEnabled by mutableStateOf(true)
    private set
  var hapticsEnabled by mutableStateOf(true)
    private set
  var sunnyMode by mutableStateOf(false)
    private set
  var kid1Name by mutableStateOf("KID 1")
    private set
  var kid2Name by mutableStateOf("KID 2")
    private set
  var kid1ColorHex by mutableStateOf(0xFF38BDF8L)
    private set
  var kid2ColorHex by mutableStateOf(0xFFFACC15L)
    private set
  var queueWins by mutableIntStateOf(0)
    private set
  var wheelSpins by mutableIntStateOf(0)
    private set
  var totalTicketsEarned by mutableIntStateOf(0)
    private set

  var queueChallenge by mutableStateOf(QueueChallengeState())
    private set

  // Navigation callback set by MainActivity / GamePickerScreen so ResultOverlay can jump straight to the next queue game!
  var onLaunchQueueGame: ((ArcadeGame) -> Unit)? = null

  val kid1Color: Color get() = Color(kid1ColorHex)
  val kid2Color: Color get() = Color(kid2ColorHex)

  val coopGames: List<ArcadeGame> =
    listOf(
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
    )

  val tiltGames: List<ArcadeGame> =
    listOf(
      ArcadeGame.BLIND_MAZE_GUIDE,
      ArcadeGame.SAFE_CRACKER,
      ArcadeGame.BUBBLE_CARRIER,
      ArcadeGame.METAL_DETECTOR,
    )

  fun init(context: Context) {
    if (prefs != null) return
    val p = context.applicationContext.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
    prefs = p
    soundEnabled = p.getBoolean("sound", true)
    hapticsEnabled = p.getBoolean("haptics", true)
    sunnyMode = p.getBoolean("sunny", false)
    kid1Name = p.getString("kid1_name", "KID 1")?.takeIf { it.isNotBlank() } ?: "KID 1"
    kid2Name = p.getString("kid2_name", "KID 2")?.takeIf { it.isNotBlank() } ?: "KID 2"
    kid1ColorHex = p.getLong("kid1_col", 0xFF38BDF8L)
    kid2ColorHex = p.getLong("kid2_col", 0xFFFACC15L)
    queueWins = p.getInt("queue_wins", 0)
    wheelSpins = p.getInt("wheel_spins", 0)
    totalTicketsEarned = p.getInt("total_tickets", 0)
  }

  fun toggleSound() {
    soundEnabled = !soundEnabled
    prefs?.edit()?.putBoolean("sound", soundEnabled)?.apply()
    if (soundEnabled) SuiteJuiceAudio.playTap()
  }

  fun toggleHaptics() {
    hapticsEnabled = !hapticsEnabled
    prefs?.edit()?.putBoolean("haptics", hapticsEnabled)?.apply()
  }

  fun toggleSunnyMode() {
    sunnyMode = !sunnyMode
    prefs?.edit()?.putBoolean("sunny", sunnyMode)?.apply()
  }

  fun updateKidCrew(name1: String, name2: String, col1Hex: Long, col2Hex: Long) {
    kid1Name = name1.trim().uppercase().take(12).ifBlank { "KID 1" }
    kid2Name = name2.trim().uppercase().take(12).ifBlank { "KID 2" }
    kid1ColorHex = col1Hex
    kid2ColorHex = col2Hex
    prefs?.edit()?.apply {
      putString("kid1_name", kid1Name)
      putString("kid2_name", kid2Name)
      putLong("kid1_col", kid1ColorHex)
      putLong("kid2_col", kid2ColorHex)
      apply()
    }
    LeaderboardStore.updatePlayerNames(kid1Name, kid2Name)
  }

  fun recordWheelSpin() {
    wheelSpins++
    prefs?.edit()?.putInt("wheel_spins", wheelSpins)?.apply()
  }

  fun recordTickets(score: Int) {
    if (score <= 0) return
    totalTicketsEarned += score
    prefs?.edit()?.putInt("total_tickets", totalTicketsEarned)?.apply()
  }

  fun startQueueChallenge(pool: List<ArcadeGame>) {
    val picks = pool.shuffled().take(3)
    if (picks.size < 3) return
    queueChallenge = QueueChallengeState(active = true, games = picks, currentIndex = 0, combinedTickets = 0, completed = false)
  }

  fun cancelQueueChallenge() {
    queueChallenge = QueueChallengeState()
  }

  fun advanceQueueAfterResult(game: ArcadeGame, earnedScore: Int): ArcadeGame? {
    val qc = queueChallenge
    if (!qc.active || qc.currentGame != game) return null
    val newTotal = qc.combinedTickets + earnedScore.coerceAtLeast(0)
    return if (qc.currentIndex < qc.games.lastIndex) {
      val nextIdx = qc.currentIndex + 1
      queueChallenge = qc.copy(currentIndex = nextIdx, combinedTickets = newTotal)
      qc.games[nextIdx]
    } else {
      queueWins++
      prefs?.edit()?.putInt("queue_wins", queueWins)?.apply()
      queueChallenge = qc.copy(active = false, combinedTickets = newTotal, completed = true)
      null
    }
  }

  fun computeStickers(): List<ParkSticker> {
    val totalMatches = SuiteStatsStore.games.sumOf { SuiteStatsStore.statsOf(it).totalMatches }
    val uniquePlayed = SuiteStatsStore.games.count { SuiteStatsStore.statsOf(it).totalMatches > 0 }
    val coopMatches = coopGames.sumOf { SuiteStatsStore.statsOf(it).totalMatches }
    val coopUnique = coopGames.count { SuiteStatsStore.statsOf(it).totalMatches > 0 }
    val fireworksBest = SuiteStatsStore.statsOf(ArcadeGame.FIREWORKS_FINALE).highScore
    val iceCreamBest = SuiteStatsStore.statsOf(ArcadeGame.ICE_CREAM_STACK).highScore
    val totalTickets = totalTicketsEarned.coerceAtLeast(
      SuiteStatsStore.games.sumOf { SuiteStatsStore.statsOf(it).highScore },
    )

    return listOf(
      ParkSticker("first", "FIRST RIDE", "Play any suite game once", Color(0xFF38BDF8), "STAR", totalMatches >= 1, "${totalMatches.coerceAtMost(1)}/1"),
      ParkSticker("crew", "CO-OP CREW", "Play 3 amusement co-op games", Color(0xFF4ADE80), "HEART", coopMatches >= 3, "${coopMatches.coerceAtMost(3)}/3"),
      ParkSticker("explorer", "PARK EXPLORER", "Try 5 different suite games", Color(0xFFFACC15), "MEDAL", uniquePlayed >= 5, "${uniquePlayed.coerceAtMost(5)}/5"),
      ParkSticker("coop_tour", "BESTIES TOUR", "Try 6 different co-op rides", Color(0xFFF472B6), "BOAT", coopUnique >= 6, "${coopUnique.coerceAtMost(6)}/6"),
      ParkSticker("tickets_1k", "1K TICKETS", "Earn 1,000 total team tickets", Color(0xFFF97316), "CROWN", totalTickets >= 1000, "${totalTickets.coerceAtMost(1000)}/1000"),
      ParkSticker("spinner", "LUCKY WHEEL", "Spin the random game wheel 3×", Color(0xFFA855F7), "BOLT", wheelSpins >= 3, "${wheelSpins.coerceAtMost(3)}/3"),
      ParkSticker("queue_champ", "LINE CHAMPION", "Finish a 3-Game Queue Challenge", Color(0xFFFDE047), "CROWN", queueWins >= 1, "${queueWins.coerceAtMost(1)}/1"),
      ParkSticker("pyro", "GRAND FINALE", "Score 300+ in Fireworks Finale", Color(0xFFEC4899), "FIREWORK", fireworksBest >= 300, "${fireworksBest.coerceAtMost(300)}/300"),
      ParkSticker("scoop", "SWEET TOOTH", "Score 250+ in Ice Cream Stack", Color(0xFFFB7185), "CONE", iceCreamBest >= 250, "${iceCreamBest.coerceAtMost(250)}/250"),
    )
  }
}
