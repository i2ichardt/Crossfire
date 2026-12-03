package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ArenaTheme
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.GoalGuardWidth
import com.example.model.LifetimeStats
import com.example.model.MatchSettings
import com.example.model.PlayfieldId
import com.example.model.PuckSetup
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.crossfireDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "crossfire_duel_prefs")

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val GAME_MODE = stringPreferencesKey("game_mode")
    val ARENA_THEME = stringPreferencesKey("arena_theme")
    val PLAYFIELD = stringPreferencesKey("playfield")
    val CPU_DIFFICULTY = stringPreferencesKey("cpu_difficulty")
    val GOAL_LIMIT = intPreferencesKey("goal_limit")
    val PUCK_SETUP = stringPreferencesKey("puck_setup")
    val GOAL_GUARD_WIDTH = stringPreferencesKey("goal_guard_width")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")

    val P1_WINS = intPreferencesKey("p1_wins")
    val P2_WINS = intPreferencesKey("p2_wins")
    val CPU_WINS = intPreferencesKey("cpu_wins")
    val TOTAL_MATCHES = intPreferencesKey("total_matches")
    val TOTAL_GOALS = intPreferencesKey("total_goals")
  }

  val settingsFlow: Flow<MatchSettings> =
    context.crossfireDataStore.data.map { prefs ->
      MatchSettings(
        gameMode =
          enumValueOrDefault(prefs[Keys.GAME_MODE], GameMode.ONE_PLAYER_CPU),
        arenaTheme =
          enumValueOrDefault(prefs[Keys.ARENA_THEME], ArenaTheme.RETRO_NEON),
        playfield =
          enumValueOrDefault(prefs[Keys.PLAYFIELD], PlayfieldId.CLASSIC_COURT),
        cpuDifficulty =
          enumValueOrDefault(prefs[Keys.CPU_DIFFICULTY], CpuDifficulty.CHALLENGER),
        targetGoalLimit = (prefs[Keys.GOAL_LIMIT] ?: 5).takeIf { it in listOf(3, 5, 7) } ?: 5,
        puckSetup =
          enumValueOrDefault(prefs[Keys.PUCK_SETUP], PuckSetup.DUAL_PUCKS),
        goalGuardWidth =
          enumValueOrDefault(prefs[Keys.GOAL_GUARD_WIDTH], GoalGuardWidth.STANDARD),
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
      )
    }

  val statsFlow: Flow<LifetimeStats> =
    context.crossfireDataStore.data.map { prefs ->
      LifetimeStats(
        p1Wins = prefs[Keys.P1_WINS] ?: 0,
        p2Wins = prefs[Keys.P2_WINS] ?: 0,
        cpuWins = prefs[Keys.CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.TOTAL_MATCHES] ?: 0,
        totalGoalsScored = prefs[Keys.TOTAL_GOALS] ?: 0,
      )
    }

  suspend fun saveSettings(settings: MatchSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GAME_MODE] = settings.gameMode.name
      prefs[Keys.ARENA_THEME] = settings.arenaTheme.name
      prefs[Keys.PLAYFIELD] = settings.playfield.name
      prefs[Keys.CPU_DIFFICULTY] = settings.cpuDifficulty.name
      prefs[Keys.GOAL_LIMIT] = settings.targetGoalLimit
      prefs[Keys.PUCK_SETUP] = settings.puckSetup.name
      prefs[Keys.GOAL_GUARD_WIDTH] = settings.goalGuardWidth.name
      prefs[Keys.SOUND_ENABLED] = settings.soundEnabled
      prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
    }
  }

  suspend fun recordMatchResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    totalGoalsInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.TOTAL_MATCHES] = (prefs[Keys.TOTAL_MATCHES] ?: 0) + 1
      prefs[Keys.TOTAL_GOALS] = (prefs[Keys.TOTAL_GOALS] ?: 0) + totalGoalsInMatch
      if (winnerIsP1) {
        prefs[Keys.P1_WINS] = (prefs[Keys.P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.CPU_WINS] = (prefs[Keys.CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.P2_WINS] = (prefs[Keys.P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
    if (raw == null) return default
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
  }
}
