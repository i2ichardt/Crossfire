package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.model.ArcadeGame
import com.example.model.GameMode
import com.example.model.LeaderboardBannerEvent
import com.example.model.LeaderboardCatalog
import com.example.model.LeaderboardEntry
import java.util.UUID

/**
 * Persistent Top-10 Highscore Leaderboard store covering every game in the Arcade Hub.
 * Uses SharedPreferences with reactive Compose state so Hub cards, in-game modals,
 * and post-match celebration banners stay instantaneously in sync.
 */
object LeaderboardStore {
  private const val FILE = "arcade_highscores_v1"
  private const val KEY_P1_NAME = "profile_p1_name"
  private const val KEY_P2_NAME = "profile_p2_name"
  private const val PREFIX_GAME = "lb_"
  private const val MAX_ENTRIES_PER_GAME = 10

  private var prefs: SharedPreferences? = null
  private val boards = HashMap<ArcadeGame, List<LeaderboardEntry>>()

  var revision by mutableIntStateOf(0)
    private set

  var p1Name by mutableStateOf("PLAYER 1")
    private set

  var p2Name by mutableStateOf("PLAYER 2")
    private set

  var latestBanner by mutableStateOf<LeaderboardBannerEvent?>(null)
    private set

  private var bannerSeq = 1L

  fun init(context: Context) {
    if (prefs != null) return
    val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    prefs = p
    p1Name = p.getString(KEY_P1_NAME, "PLAYER 1")?.takeIf { it.isNotBlank() } ?: "PLAYER 1"
    p2Name = p.getString(KEY_P2_NAME, "PLAYER 2")?.takeIf { it.isNotBlank() } ?: "PLAYER 2"
    ArcadeGame.entries.forEach { game ->
      if (game != ArcadeGame.PICKER) {
        val raw = p.getString(PREFIX_GAME + game.name, null)
        if (!raw.isNullOrBlank()) {
          boards[game] = decodeEntries(raw)
        }
      }
    }
    revision++
  }

  fun updatePlayerNames(newP1: String, newP2: String) {
    val clean1 = sanitizeName(newP1, "PLAYER 1")
    val clean2 = sanitizeName(newP2, "PLAYER 2")
    p1Name = clean1
    p2Name = clean2
    prefs?.edit()?.putString(KEY_P1_NAME, clean1)?.putString(KEY_P2_NAME, clean2)?.apply()
    revision++
  }

  fun dismissBanner() {
    latestBanner = null
  }

  fun entriesFor(game: ArcadeGame): List<LeaderboardEntry> {
    @Suppress("UNUSED_EXPRESSION")
    revision
    return boards[game].orEmpty()
  }

  fun topEntry(game: ArcadeGame): LeaderboardEntry? {
    @Suppress("UNUSED_EXPRESSION")
    revision
    return boards[game]?.firstOrNull()
  }

  fun totalRecordedGames(): Int {
    @Suppress("UNUSED_EXPRESSION")
    revision
    return boards.count { it.value.isNotEmpty() }
  }

  fun totalRecordedScores(): Int {
    @Suppress("UNUSED_EXPRESSION")
    revision
    return boards.values.sumOf { it.size }
  }

  /**
   * Records a score for [game] and returns its 1-based rank (1..10) if it made the Top 10,
   * or null if it did not qualify or was invalid.
   */
  fun recordScore(
    game: ArcadeGame,
    playerName: String,
    score: Int,
    modeTag: String,
    detail: String = "",
    emitBanner: Boolean = true,
    timestampMs: Long = System.currentTimeMillis(),
  ): Int? {
    if (game == ArcadeGame.PICKER || score <= 0) return null
    val spec = LeaderboardCatalog.specFor(game)
    val cleanPlayer = sanitizeName(playerName, p1Name)
    val cleanMode = sanitizeField(modeTag).ifBlank { "ARCADE" }
    val cleanDetail = sanitizeField(detail)
    val entry =
      LeaderboardEntry(
        id = UUID.randomUUID().toString().take(8),
        playerName = cleanPlayer,
        score = score,
        modeTag = cleanMode,
        detail = cleanDetail,
        timestampMs = timestampMs,
      )

    val current = boards[game].orEmpty()
    val prevTop = current.firstOrNull()?.score
    val sorted =
      (current + entry)
        .sortedWith(
          if (spec.lowerIsBetter) {
            compareBy<LeaderboardEntry> { it.score }.thenByDescending { it.timestampMs }
          } else {
            compareByDescending<LeaderboardEntry> { it.score }.thenByDescending { it.timestampMs }
          }
        )
        .take(MAX_ENTRIES_PER_GAME)

    val rankIdx = sorted.indexOfFirst { it.id == entry.id }
    if (rankIdx < 0) return null

    boards[game] = sorted
    prefs?.edit()?.putString(PREFIX_GAME + game.name, encodeEntries(sorted))?.apply()
    revision++

    val rank = rankIdx + 1
    val isNewRecord =
      rank == 1 &&
        (prevTop == null || (if (spec.lowerIsBetter) score < prevTop else score > prevTop))

    if (emitBanner) {
      latestBanner =
        LeaderboardBannerEvent(
          eventId = bannerSeq++,
          game = game,
          playerName = cleanPlayer,
          score = score,
          rank = rank,
          isNewRecord = isNewRecord,
        )
    }
    return rank
  }

  /**
   * Convenience helper for 1P/2P match results. Maps the winning side to the configured player name.
   */
  fun recordMatchWinner(
    game: ArcadeGame,
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    score: Int,
    modeTag: String = if (gameMode == GameMode.TWO_PLAYER_LOCAL) "2P LOCAL" else "1P VS CPU",
    detail: String = "",
    emitBanner: Boolean = true,
  ): Int? {
    val winnerName =
      when (winnerIsP1) {
        true -> p1Name
        false -> if (gameMode == GameMode.TWO_PLAYER_LOCAL) p2Name else "CPU"
        null -> "TIE / TEAM"
      }
    return recordScore(
      game = game,
      playerName = winnerName,
      score = score,
      modeTag = modeTag,
      detail = detail,
      emitBanner = emitBanner,
    )
  }

  /**
   * Records both human players' scores in head-to-head high-score games (e.g., Balloon Bow, Hoops, Skeeball),
   * emitting a banner only for the best qualifying entry so the UI celebrates the top run.
   */
  fun recordDualScores(
    game: ArcadeGame,
    p1Score: Int,
    p2Score: Int,
    isP2Human: Boolean,
    modeTag: String,
    p1Detail: String = "",
    p2Detail: String = "",
  ) {
    val entries = buildList {
      if (p1Score > 0) add(Triple(p1Name, p1Score, p1Detail))
      if (p2Score > 0) add(Triple(if (isP2Human) p2Name else "CPU", p2Score, p2Detail))
    }
    if (entries.isEmpty()) return
    val spec = LeaderboardCatalog.specFor(game)
    val ordered =
      if (spec.lowerIsBetter) entries.sortedByDescending { it.second }
      else entries.sortedBy { it.second }
    ordered.forEachIndexed { idx, (name, sc, det) ->
      recordScore(
        game = game,
        playerName = name,
        score = sc,
        modeTag = modeTag,
        detail = det,
        emitBanner = idx == ordered.lastIndex,
      )
    }
  }

  fun clearGame(game: ArcadeGame) {
    boards.remove(game)
    prefs?.edit()?.remove(PREFIX_GAME + game.name)?.apply()
    if (latestBanner?.game == game) latestBanner = null
    revision++
  }

  /** Unit-test helper to reset in-memory boards cleanly. */
  fun resetForTests() {
    prefs = null
    boards.clear()
    p1Name = "PLAYER 1"
    p2Name = "PLAYER 2"
    latestBanner = null
    revision++
  }

  private fun sanitizeName(raw: String, fallback: String): String {
    val cleaned = sanitizeField(raw).uppercase().take(14)
    return cleaned.ifBlank { fallback }
  }

  private fun sanitizeField(raw: String): String =
    raw.replace("|", "/").replace("\n", " ").replace("\r", " ").trim().take(28)

  private fun encodeEntries(list: List<LeaderboardEntry>): String =
    list.joinToString("\n") { e ->
      listOf(e.id, e.playerName, e.score.toString(), e.modeTag, e.detail, e.timestampMs.toString()).joinToString("|")
    }

  private fun decodeEntries(raw: String): List<LeaderboardEntry> =
    raw
      .lineSequence()
      .mapNotNull { line ->
        val parts = line.split("|")
        if (parts.size < 6) return@mapNotNull null
        val score = parts[2].toIntOrNull() ?: return@mapNotNull null
        val ts = parts[5].toLongOrNull() ?: 0L
        LeaderboardEntry(
          id = parts[0],
          playerName = parts[1],
          score = score,
          modeTag = parts[3],
          detail = parts[4],
          timestampMs = ts,
        )
      }
      .toList()
}
