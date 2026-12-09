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
import com.example.model.BaseDefenseMapId
import com.example.model.BaseDefensePaletteId
import com.example.model.BaseDefenseSettings
import com.example.model.BaseDefenseStats
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.BoardPaletteId
import com.example.model.CombatMapId
import com.example.model.CombatPaletteId
import com.example.model.CombatSettings
import com.example.model.CombatStats
import com.example.model.CornholeControlMode
import com.example.model.CornholePaletteId
import com.example.model.CornholeSettings
import com.example.model.CornholeStats
import com.example.model.CornholeVariant
import com.example.model.CpuDifficulty
import com.example.model.DotLinkSettings
import com.example.model.DotLinkStats
import com.example.model.DotsGridSize
import com.example.model.FlickShufflePaletteId
import com.example.model.FlickShuffleSettings
import com.example.model.FlickShuffleStats
import com.example.model.FlickShuffleVariant
import com.example.model.FlickSoccerModeVariant
import com.example.model.FlickSoccerPaletteId
import com.example.model.FlickSoccerSettings
import com.example.model.FlickSoccerStats
import com.example.model.FoosKickPaletteId
import com.example.model.FoosKickSettings
import com.example.model.FoosKickStats
import com.example.model.FoosKickVariant
import com.example.model.GalleryPaletteId
import com.example.model.GallerySettings
import com.example.model.GalleryStats
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.GameMode
import com.example.model.GauntletCourseVariant
import com.example.model.GauntletPaletteId
import com.example.model.GauntletSettings
import com.example.model.GauntletStats
import com.example.model.GoalGuardWidth
import com.example.model.HoldSteadyPaletteId
import com.example.model.HoldSteadySettings
import com.example.model.HoldSteadyStats
import com.example.model.HoldSteadyVariant
import com.example.model.InvadersModeVariant
import com.example.model.InvadersPaletteId
import com.example.model.InvadersSettings
import com.example.model.InvadersStats
import com.example.model.LifetimeStats
import com.example.model.MatchSettings
import com.example.model.MinesweeperGridSize
import com.example.model.MinesweeperPaletteId
import com.example.model.MinesweeperSettings
import com.example.model.MinesweeperStats
import com.example.model.MinesweeperVariant
import com.example.model.NascarFuelMode
import com.example.model.NascarPaletteId
import com.example.model.NascarSettings
import com.example.model.NascarStats
import com.example.model.NascarTrackId
import com.example.model.PlayfieldId
import com.example.model.PuckSetup
import com.example.model.PlumberDashPaletteId
import com.example.model.PlumberDashSettings
import com.example.model.PlumberDashStats
import com.example.model.PlumberWorldVariant
import com.example.model.RedLightPaletteId
import com.example.model.RedLightSettings
import com.example.model.RedLightStats
import com.example.model.RedLightVariant
import com.example.model.RoadCourseId
import com.example.model.RoadRunnerPaletteId
import com.example.model.RoadRunnerSettings
import com.example.model.RoadRunnerStats
import com.example.model.RobotBoxingPaletteId
import com.example.model.RobotBoxingSettings
import com.example.model.RobotBoxingStats
import com.example.model.RobotRingVariant
import com.example.model.SandDrainPaletteId
import com.example.model.SandDrainSettings
import com.example.model.SandDrainStats
import com.example.model.SandPictureId
import com.example.model.ScratchDeckTheme
import com.example.model.ScratchPaletteId
import com.example.model.ScratchRaceSettings
import com.example.model.ScratchRaceStats
import com.example.model.SiegeFortressVariant
import com.example.model.SimonBlitzPaletteId
import com.example.model.SimonBlitzSettings
import com.example.model.SimonBlitzStats
import com.example.model.SimonBlitzVariant
import com.example.model.SlingPuckPaletteId
import com.example.model.SlingPuckSettings
import com.example.model.SlingPuckStats
import com.example.model.SlingPuckVariant
import com.example.model.SlingshotSiegePaletteId
import com.example.model.SlingshotSiegeSettings
import com.example.model.SlingshotSiegeStats
import com.example.model.SnapMatchPaletteId
import com.example.model.SnapMatchSettings
import com.example.model.SnapMatchStats
import com.example.model.SnapMatchVariant
import com.example.model.SolitaireDrawMode
import com.example.model.SolitairePaletteId
import com.example.model.SolitaireSettings
import com.example.model.SolitaireStats
import com.example.model.TicTacToeVariant
import com.example.model.WoodenMazeBoardId
import com.example.model.WoodenMazePaletteId
import com.example.model.WoodenMazeSettings
import com.example.model.WoodenMazeStats
import com.example.model.WoodenMazeVariant
import com.example.model.MotoCrossPaletteId
import com.example.model.MotoCrossSettings
import com.example.model.MotoCrossStats
import com.example.model.MotoCrossTrackVariant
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

    // Combat preferences & stats
    val COMBAT_MODE = stringPreferencesKey("combat_mode")
    val COMBAT_MAP = stringPreferencesKey("combat_map")
    val COMBAT_PALETTE = stringPreferencesKey("combat_palette")
    val COMBAT_CPU_DIFF = stringPreferencesKey("combat_cpu_diff")
    val COMBAT_TARGET_SCORE = intPreferencesKey("combat_target_score")
    val COMBAT_RICOCHET = booleanPreferencesKey("combat_ricochet")
    val COMBAT_INVISIBLE = booleanPreferencesKey("combat_invisible")
    val COMBAT_SOUND = booleanPreferencesKey("combat_sound")
    val COMBAT_HAPTICS = booleanPreferencesKey("combat_haptics")

    val COMBAT_P1_WINS = intPreferencesKey("combat_p1_wins")
    val COMBAT_P2_WINS = intPreferencesKey("combat_p2_wins")
    val COMBAT_CPU_WINS = intPreferencesKey("combat_cpu_wins")
    val COMBAT_TOTAL_MATCHES = intPreferencesKey("combat_total_matches")

    // NASCAR preferences & stats
    val NASCAR_MODE = stringPreferencesKey("nascar_mode")
    val NASCAR_TRACK = stringPreferencesKey("nascar_track")
    val NASCAR_PALETTE = stringPreferencesKey("nascar_palette")
    val NASCAR_CPU_DIFF = stringPreferencesKey("nascar_cpu_diff")
    val NASCAR_LAPS = intPreferencesKey("nascar_laps")
    val NASCAR_FUEL_MODE = stringPreferencesKey("nascar_fuel_mode")
    val NASCAR_SOUND = booleanPreferencesKey("nascar_sound")
    val NASCAR_HAPTICS = booleanPreferencesKey("nascar_haptics")

    val NASCAR_P1_WINS = intPreferencesKey("nascar_p1_wins")
    val NASCAR_P2_WINS = intPreferencesKey("nascar_p2_wins")
    val NASCAR_CPU_WINS = intPreferencesKey("nascar_cpu_wins")
    val NASCAR_TOTAL_RACES = intPreferencesKey("nascar_total_races")
    val NASCAR_TOTAL_PITS = intPreferencesKey("nascar_total_pits")

    // Base Siege preferences & stats
    val BASE_MODE = stringPreferencesKey("base_mode")
    val BASE_MAP = stringPreferencesKey("base_map")
    val BASE_PALETTE = stringPreferencesKey("base_palette")
    val BASE_CPU_DIFF = stringPreferencesKey("base_cpu_diff")
    val BASE_MAX_HP = intPreferencesKey("base_max_hp")
    val BASE_SOUND = booleanPreferencesKey("base_sound")
    val BASE_HAPTICS = booleanPreferencesKey("base_haptics")

    val BASE_P1_WINS = intPreferencesKey("base_p1_wins")
    val BASE_P2_WINS = intPreferencesKey("base_p2_wins")
    val BASE_CPU_WINS = intPreferencesKey("base_cpu_wins")
    val BASE_TOTAL_MATCHES = intPreferencesKey("base_total_matches")
    val BASE_BEST_SURVIVAL = intPreferencesKey("base_best_survival")

    // Hold Steady preferences & stats
    val HOLD_MODE = stringPreferencesKey("hold_mode")
    val HOLD_VARIANT = stringPreferencesKey("hold_variant")
    val HOLD_PALETTE = stringPreferencesKey("hold_palette")
    val HOLD_CPU_DIFF = stringPreferencesKey("hold_cpu_diff")
    val HOLD_ROUNDS = intPreferencesKey("hold_rounds")
    val HOLD_BLUFFS = booleanPreferencesKey("hold_bluffs")
    val HOLD_SOUND = booleanPreferencesKey("hold_sound")
    val HOLD_HAPTICS = booleanPreferencesKey("hold_haptics")

    val HOLD_P1_WINS = intPreferencesKey("hold_p1_wins")
    val HOLD_P2_WINS = intPreferencesKey("hold_p2_wins")
    val HOLD_CPU_WINS = intPreferencesKey("hold_cpu_wins")
    val HOLD_TOTAL_MATCHES = intPreferencesKey("hold_total_matches")
    val HOLD_LONGEST_SEC = intPreferencesKey("hold_longest_sec")

    // Drift Road preferences & stats
    val ROAD_MODE = stringPreferencesKey("road_mode")
    val ROAD_COURSE = stringPreferencesKey("road_course")
    val ROAD_PALETTE = stringPreferencesKey("road_palette")
    val ROAD_CPU_DIFF = stringPreferencesKey("road_cpu_diff")
    val ROAD_ROUNDS = intPreferencesKey("road_rounds")
    val ROAD_SOUND = booleanPreferencesKey("road_sound")
    val ROAD_HAPTICS = booleanPreferencesKey("road_haptics")

    val ROAD_P1_WINS = intPreferencesKey("road_p1_wins")
    val ROAD_P2_WINS = intPreferencesKey("road_p2_wins")
    val ROAD_CPU_WINS = intPreferencesKey("road_cpu_wins")
    val ROAD_TOTAL_MATCHES = intPreferencesKey("road_total_matches")
    val ROAD_BEST_SEC = intPreferencesKey("road_best_sec")

    // Knockout Bots preferences & stats
    val BOT_MODE = stringPreferencesKey("bot_mode")
    val BOT_VARIANT = stringPreferencesKey("bot_variant")
    val BOT_PALETTE = stringPreferencesKey("bot_palette")
    val BOT_CPU_DIFF = stringPreferencesKey("bot_cpu_diff")
    val BOT_TARGET_KOS = intPreferencesKey("bot_target_kos")
    val BOT_SOUND = booleanPreferencesKey("bot_sound")
    val BOT_HAPTICS = booleanPreferencesKey("bot_haptics")

    val BOT_P1_WINS = intPreferencesKey("bot_p1_wins")
    val BOT_P2_WINS = intPreferencesKey("bot_p2_wins")
    val BOT_CPU_WINS = intPreferencesKey("bot_cpu_wins")
    val BOT_TOTAL_MATCHES = intPreferencesKey("bot_total_matches")
    val BOT_TOTAL_KOS = intPreferencesKey("bot_total_kos")

    // Solitaire Race preferences & stats
    val SOL_MODE = stringPreferencesKey("sol_mode")
    val SOL_DRAW = stringPreferencesKey("sol_draw")
    val SOL_PALETTE = stringPreferencesKey("sol_palette")
    val SOL_CPU_DIFF = stringPreferencesKey("sol_cpu_diff")
    val SOL_SOUND = booleanPreferencesKey("sol_sound")
    val SOL_HAPTICS = booleanPreferencesKey("sol_haptics")

    val SOL_P1_WINS = intPreferencesKey("sol_p1_wins")
    val SOL_P2_WINS = intPreferencesKey("sol_p2_wins")
    val SOL_CPU_WINS = intPreferencesKey("sol_cpu_wins")
    val SOL_TOTAL_MATCHES = intPreferencesKey("sol_total_matches")
    val SOL_FASTEST_SEC = intPreferencesKey("sol_fastest_sec")

    // Sand Drain preferences & stats
    val SAND_MODE = stringPreferencesKey("sand_mode")
    val SAND_PIC = stringPreferencesKey("sand_pic")
    val SAND_PALETTE = stringPreferencesKey("sand_palette")
    val SAND_CPU_DIFF = stringPreferencesKey("sand_cpu_diff")
    val SAND_SOUND = booleanPreferencesKey("sand_sound")
    val SAND_HAPTICS = booleanPreferencesKey("sand_haptics")
    val SAND_P1_WINS = intPreferencesKey("sand_p1_wins")
    val SAND_P2_WINS = intPreferencesKey("sand_p2_wins")
    val SAND_CPU_WINS = intPreferencesKey("sand_cpu_wins")
    val SAND_TOTAL_MATCHES = intPreferencesKey("sand_total_matches")
    val SAND_FASTEST_SEC = intPreferencesKey("sand_fastest_sec")

    // Dot Link preferences & stats
    val LINK_MODE = stringPreferencesKey("link_mode")
    val LINK_PALETTE = stringPreferencesKey("link_palette")
    val LINK_CPU_DIFF = stringPreferencesKey("link_cpu_diff")
    val LINK_TARGET = intPreferencesKey("link_target")
    val LINK_SOUND = booleanPreferencesKey("link_sound")
    val LINK_HAPTICS = booleanPreferencesKey("link_haptics")
    val LINK_P1_WINS = intPreferencesKey("link_p1_wins")
    val LINK_P2_WINS = intPreferencesKey("link_p2_wins")
    val LINK_CPU_WINS = intPreferencesKey("link_cpu_wins")
    val LINK_TOTAL_MATCHES = intPreferencesKey("link_total_matches")
    val LINK_BEST_CHAIN = intPreferencesKey("link_best_chain")

    // Scratch-Off Ticket Race preferences & stats
    val SCRATCH_MODE = stringPreferencesKey("scratch_mode")
    val SCRATCH_DECK = stringPreferencesKey("scratch_deck")
    val SCRATCH_PALETTE = stringPreferencesKey("scratch_palette")
    val SCRATCH_CPU_DIFF = stringPreferencesKey("scratch_cpu_diff")
    val SCRATCH_TARGET = intPreferencesKey("scratch_target")
    val SCRATCH_SOUND = booleanPreferencesKey("scratch_sound")
    val SCRATCH_HAPTICS = booleanPreferencesKey("scratch_haptics")
    val SCRATCH_P1_WINS = intPreferencesKey("scratch_p1_wins")
    val SCRATCH_P2_WINS = intPreferencesKey("scratch_p2_wins")
    val SCRATCH_CPU_WINS = intPreferencesKey("scratch_cpu_wins")
    val SCRATCH_TOTAL_MATCHES = intPreferencesKey("scratch_total_matches")
    val SCRATCH_TOTAL_TICKETS = intPreferencesKey("scratch_total_tickets")

    // Flick Shuffleboard
    val SHUFFLE_MODE = stringPreferencesKey("shuffle_mode")
    val SHUFFLE_VAR = stringPreferencesKey("shuffle_var")
    val SHUFFLE_PAL = stringPreferencesKey("shuffle_pal")
    val SHUFFLE_DIFF = stringPreferencesKey("shuffle_diff")
    val SHUFFLE_TARGET = intPreferencesKey("shuffle_target")
    val SHUFFLE_SOUND = booleanPreferencesKey("shuffle_sound")
    val SHUFFLE_HAPTICS = booleanPreferencesKey("shuffle_haptics")
    val SHUFFLE_P1 = intPreferencesKey("shuffle_p1")
    val SHUFFLE_P2 = intPreferencesKey("shuffle_p2")
    val SHUFFLE_CPU = intPreferencesKey("shuffle_cpu")
    val SHUFFLE_TOT = intPreferencesKey("shuffle_tot")
    val SHUFFLE_BULLS = intPreferencesKey("shuffle_bulls")

    // Flick Soccer
    val SOCCER_MODE = stringPreferencesKey("soccer_mode")
    val SOCCER_VAR = stringPreferencesKey("soccer_var")
    val SOCCER_PAL = stringPreferencesKey("soccer_pal")
    val SOCCER_DIFF = stringPreferencesKey("soccer_diff")
    val SOCCER_TARGET = intPreferencesKey("soccer_target")
    val SOCCER_SOUND = booleanPreferencesKey("soccer_sound")
    val SOCCER_HAPTICS = booleanPreferencesKey("soccer_haptics")
    val SOCCER_P1 = intPreferencesKey("soccer_p1")
    val SOCCER_P2 = intPreferencesKey("soccer_p2")
    val SOCCER_CPU = intPreferencesKey("soccer_cpu")
    val SOCCER_TOT = intPreferencesKey("soccer_tot")
    val SOCCER_GOALS = intPreferencesKey("soccer_goals")

    // Slingshot Siege
    val SIEGE_MODE = stringPreferencesKey("siege_mode")
    val SIEGE_VAR = stringPreferencesKey("siege_var")
    val SIEGE_PAL = stringPreferencesKey("siege_pal")
    val SIEGE_DIFF = stringPreferencesKey("siege_diff")
    val SIEGE_TARGET = intPreferencesKey("siege_target")
    val SIEGE_SOUND = booleanPreferencesKey("siege_sound")
    val SIEGE_HAPTICS = booleanPreferencesKey("siege_haptics")
    val SIEGE_P1 = intPreferencesKey("siege_p1")
    val SIEGE_P2 = intPreferencesKey("siege_p2")
    val SIEGE_CPU = intPreferencesKey("siege_cpu")
    val SIEGE_TOT = intPreferencesKey("siege_tot")
    val SIEGE_CRUSHED = intPreferencesKey("siege_crushed")

    // Sling Puck
    val SLING_MODE = stringPreferencesKey("sling_mode")
    val SLING_VAR = stringPreferencesKey("sling_var")
    val SLING_PAL = stringPreferencesKey("sling_pal")
    val SLING_DIFF = stringPreferencesKey("sling_diff")
    val SLING_PUCKS = intPreferencesKey("sling_pucks")
    val SLING_ROUNDS = intPreferencesKey("sling_rounds")
    val SLING_SOUND = booleanPreferencesKey("sling_sound")
    val SLING_HAPTICS = booleanPreferencesKey("sling_haptics")
    val SLING_P1 = intPreferencesKey("sling_p1")
    val SLING_P2 = intPreferencesKey("sling_p2")
    val SLING_CPU = intPreferencesKey("sling_cpu")
    val SLING_TOT = intPreferencesKey("sling_tot")
    val SLING_SHOTS = intPreferencesKey("sling_shots")

    // Plumber Dash
    val PLUMB_MODE = stringPreferencesKey("plumb_mode")
    val PLUMB_VAR = stringPreferencesKey("plumb_var")
    val PLUMB_PAL = stringPreferencesKey("plumb_pal")
    val PLUMB_DIFF = stringPreferencesKey("plumb_diff")
    val PLUMB_TARGET = intPreferencesKey("plumb_target")
    val PLUMB_SOUND = booleanPreferencesKey("plumb_sound")
    val PLUMB_HAPTICS = booleanPreferencesKey("plumb_haptics")
    val PLUMB_P1 = intPreferencesKey("plumb_p1")
    val PLUMB_P2 = intPreferencesKey("plumb_p2")
    val PLUMB_CPU = intPreferencesKey("plumb_cpu")
    val PLUMB_TOT = intPreferencesKey("plumb_tot")
    val PLUMB_LVLS = intPreferencesKey("plumb_lvls")

    // Red Light Green Light
    val RLGL_MODE = stringPreferencesKey("rlgl_mode")
    val RLGL_VAR = stringPreferencesKey("rlgl_var")
    val RLGL_PAL = stringPreferencesKey("rlgl_pal")
    val RLGL_DIFF = stringPreferencesKey("rlgl_diff")
    val RLGL_ROUNDS = intPreferencesKey("rlgl_rounds")
    val RLGL_SOUND = booleanPreferencesKey("rlgl_sound")
    val RLGL_HAPTICS = booleanPreferencesKey("rlgl_haptics")
    val RLGL_P1 = intPreferencesKey("rlgl_p1")
    val RLGL_P2 = intPreferencesKey("rlgl_p2")
    val RLGL_CPU = intPreferencesKey("rlgl_cpu")
    val RLGL_TOT = intPreferencesKey("rlgl_tot")
    val RLGL_CAUGHT = intPreferencesKey("rlgl_caught")

    // Simon Blitz
    val SIMON_MODE = stringPreferencesKey("simon_mode")
    val SIMON_VAR = stringPreferencesKey("simon_var")
    val SIMON_PAL = stringPreferencesKey("simon_pal")
    val SIMON_DIFF = stringPreferencesKey("simon_diff")
    val SIMON_ROUNDS = intPreferencesKey("simon_rounds")
    val SIMON_SOUND = booleanPreferencesKey("simon_sound")
    val SIMON_HAPTICS = booleanPreferencesKey("simon_haptics")
    val SIMON_P1 = intPreferencesKey("simon_p1")
    val SIMON_P2 = intPreferencesKey("simon_p2")
    val SIMON_CPU = intPreferencesKey("simon_cpu")
    val SIMON_TOT = intPreferencesKey("simon_tot")
    val SIMON_CHAIN = intPreferencesKey("simon_chain")

    // Cornhole Toss
    val CORN_MODE = stringPreferencesKey("corn_mode")
    val CORN_CTRL = stringPreferencesKey("corn_ctrl")
    val CORN_VAR = stringPreferencesKey("corn_var")
    val CORN_PAL = stringPreferencesKey("corn_pal")
    val CORN_DIFF = stringPreferencesKey("corn_diff")
    val CORN_TARGET = intPreferencesKey("corn_target")
    val CORN_SOUND = booleanPreferencesKey("corn_sound")
    val CORN_HAPTICS = booleanPreferencesKey("corn_haptics")
    val CORN_P1 = intPreferencesKey("corn_p1")
    val CORN_P2 = intPreferencesKey("corn_p2")
    val CORN_CPU = intPreferencesKey("corn_cpu")
    val CORN_TOT = intPreferencesKey("corn_tot")
    val CORN_HOLES = intPreferencesKey("corn_holes")

    // Cliff Gauntlet Maze
    val GAUNT_MODE = stringPreferencesKey("gaunt_mode")
    val GAUNT_VAR = stringPreferencesKey("gaunt_var")
    val GAUNT_PAL = stringPreferencesKey("gaunt_pal")
    val GAUNT_DIFF = stringPreferencesKey("gaunt_diff")
    val GAUNT_TIME = intPreferencesKey("gaunt_time")
    val GAUNT_SOUND = booleanPreferencesKey("gaunt_sound")
    val GAUNT_HAPTICS = booleanPreferencesKey("gaunt_haptics")
    val GAUNT_P1 = intPreferencesKey("gaunt_p1")
    val GAUNT_P2 = intPreferencesKey("gaunt_p2")
    val GAUNT_CPU = intPreferencesKey("gaunt_cpu")
    val GAUNT_TOT = intPreferencesKey("gaunt_tot")
    val GAUNT_RESETS = intPreferencesKey("gaunt_resets")

    // Galactic Invaders
    val INV_MODE = stringPreferencesKey("inv_mode")
    val INV_VAR = stringPreferencesKey("inv_var")
    val INV_PAL = stringPreferencesKey("inv_pal")
    val INV_DIFF = stringPreferencesKey("inv_diff")
    val INV_WAVES = intPreferencesKey("inv_waves")
    val INV_SOUND = booleanPreferencesKey("inv_sound")
    val INV_HAPTICS = booleanPreferencesKey("inv_haptics")
    val INV_P1 = intPreferencesKey("inv_p1")
    val INV_P2 = intPreferencesKey("inv_p2")
    val INV_CPU = intPreferencesKey("inv_cpu")
    val INV_COOP = intPreferencesKey("inv_coop")
    val INV_TOT = intPreferencesKey("inv_tot")
    val INV_HIGH = intPreferencesKey("inv_high")

    // Snap Match
    val SNAP_MODE = stringPreferencesKey("snap_mode")
    val SNAP_VAR = stringPreferencesKey("snap_var")
    val SNAP_PAL = stringPreferencesKey("snap_pal")
    val SNAP_DIFF = stringPreferencesKey("snap_diff")
    val SNAP_TARGET = intPreferencesKey("snap_target")
    val SNAP_SOUND = booleanPreferencesKey("snap_sound")
    val SNAP_HAPTICS = booleanPreferencesKey("snap_haptics")
    val SNAP_P1 = intPreferencesKey("snap_p1")
    val SNAP_P2 = intPreferencesKey("snap_p2")
    val SNAP_CPU = intPreferencesKey("snap_cpu")
    val SNAP_TOT = intPreferencesKey("snap_tot")
    val SNAP_FASTEST = intPreferencesKey("snap_fastest")

    // Wooden Labyrinth
    val MAZE_MODE = stringPreferencesKey("maze_mode")
    val MAZE_VAR = stringPreferencesKey("maze_var")
    val MAZE_BOARD = stringPreferencesKey("maze_board")
    val MAZE_PAL = stringPreferencesKey("maze_pal")
    val MAZE_DIFF = stringPreferencesKey("maze_diff")
    val MAZE_ROUNDS = intPreferencesKey("maze_rounds")
    val MAZE_SOUND = booleanPreferencesKey("maze_sound")
    val MAZE_HAPTICS = booleanPreferencesKey("maze_haptics")
    val MAZE_P1 = intPreferencesKey("maze_p1")
    val MAZE_P2 = intPreferencesKey("maze_p2")
    val MAZE_CPU = intPreferencesKey("maze_cpu")
    val MAZE_COOP = intPreferencesKey("maze_coop")
    val MAZE_TOT = intPreferencesKey("maze_tot")
    val MAZE_DROPS = intPreferencesKey("maze_drops")

    // Nitro Moto (Split-Screen Excitebike)
    val MOTO_MODE = stringPreferencesKey("moto_mode")
    val MOTO_VAR = stringPreferencesKey("moto_var")
    val MOTO_PAL = stringPreferencesKey("moto_pal")
    val MOTO_DIFF = stringPreferencesKey("moto_diff")
    val MOTO_LAPS = intPreferencesKey("moto_laps")
    val MOTO_SOUND = booleanPreferencesKey("moto_sound")
    val MOTO_HAPTICS = booleanPreferencesKey("moto_haptics")
    val MOTO_P1 = intPreferencesKey("moto_p1")
    val MOTO_P2 = intPreferencesKey("moto_p2")
    val MOTO_CPU = intPreferencesKey("moto_cpu")
    val MOTO_TOT = intPreferencesKey("moto_tot")
    val MOTO_BEST = intPreferencesKey("moto_best")

    // Pocket Kick Foosball
    val FOOS_MODE = stringPreferencesKey("foos_mode")
    val FOOS_VAR = stringPreferencesKey("foos_var")
    val FOOS_PAL = stringPreferencesKey("foos_pal")
    val FOOS_DIFF = stringPreferencesKey("foos_diff")
    val FOOS_BALLS = intPreferencesKey("foos_balls")
    val FOOS_TARGET = intPreferencesKey("foos_target")
    val FOOS_SOUND = booleanPreferencesKey("foos_sound")
    val FOOS_HAPTICS = booleanPreferencesKey("foos_haptics")
    val FOOS_P1 = intPreferencesKey("foos_p1")
    val FOOS_P2 = intPreferencesKey("foos_p2")
    val FOOS_CPU = intPreferencesKey("foos_cpu")
    val FOOS_TOT = intPreferencesKey("foos_tot")
    val FOOS_KICKS = intPreferencesKey("foos_kicks")

    // Competitive Minesweeper
    val MINE_MODE = stringPreferencesKey("mine_mode")
    val MINE_VAR = stringPreferencesKey("mine_var")
    val MINE_SIZE = stringPreferencesKey("mine_size")
    val MINE_PAL = stringPreferencesKey("mine_pal")
    val MINE_DIFF = stringPreferencesKey("mine_diff")
    val MINE_ROUNDS = intPreferencesKey("mine_rounds")
    val MINE_SOUND = booleanPreferencesKey("mine_sound")
    val MINE_HAPTICS = booleanPreferencesKey("mine_haptics")
    val MINE_P1 = intPreferencesKey("mine_p1")
    val MINE_P2 = intPreferencesKey("mine_p2")
    val MINE_CPU = intPreferencesKey("mine_cpu")
    val MINE_TOT = intPreferencesKey("mine_tot")
    val MINE_CLEARED = intPreferencesKey("mine_cleared")

    // High Noon Shooting Gallery
    val GAL_MODE = stringPreferencesKey("gal_mode")
    val GAL_RULE = stringPreferencesKey("gal_rule")
    val GAL_VAR = stringPreferencesKey("gal_var")
    val GAL_PAL = stringPreferencesKey("gal_pal")
    val GAL_DIFF = stringPreferencesKey("gal_diff")
    val GAL_TIME = intPreferencesKey("gal_time")
    val GAL_SHOTS = intPreferencesKey("gal_shots")
    val GAL_SOUND = booleanPreferencesKey("gal_sound")
    val GAL_HAPTICS = booleanPreferencesKey("gal_haptics")
    val GAL_P1 = intPreferencesKey("gal_p1")
    val GAL_P2 = intPreferencesKey("gal_p2")
    val GAL_CPU = intPreferencesKey("gal_cpu")
    val GAL_TOT = intPreferencesKey("gal_tot")
    val GAL_HIGH = intPreferencesKey("gal_high")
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

  val combatSettingsFlow: Flow<CombatSettings> =
    context.crossfireDataStore.data.map { prefs ->
      CombatSettings(
        gameMode = enumValueOrDefault(prefs[Keys.COMBAT_MODE], GameMode.ONE_PLAYER_CPU),
        mapId = enumValueOrDefault(prefs[Keys.COMBAT_MAP], CombatMapId.CLASSIC_MAZE),
        paletteId = enumValueOrDefault(prefs[Keys.COMBAT_PALETTE], CombatPaletteId.ATARI_CLASSIC),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.COMBAT_CPU_DIFF], CpuDifficulty.CHALLENGER),
        targetScore = (prefs[Keys.COMBAT_TARGET_SCORE] ?: 5).takeIf { it in listOf(5, 10, 15) } ?: 5,
        ricochetEnabled = prefs[Keys.COMBAT_RICOCHET] ?: true,
        invisibleMode = prefs[Keys.COMBAT_INVISIBLE] ?: false,
        soundEnabled = prefs[Keys.COMBAT_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.COMBAT_HAPTICS] ?: true,
      )
    }

  val combatStatsFlow: Flow<CombatStats> =
    context.crossfireDataStore.data.map { prefs ->
      CombatStats(
        p1Wins = prefs[Keys.COMBAT_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.COMBAT_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.COMBAT_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.COMBAT_TOTAL_MATCHES] ?: 0,
      )
    }

  val nascarSettingsFlow: Flow<NascarSettings> =
    context.crossfireDataStore.data.map { prefs ->
      NascarSettings(
        gameMode = enumValueOrDefault(prefs[Keys.NASCAR_MODE], GameMode.ONE_PLAYER_CPU),
        trackId = enumValueOrDefault(prefs[Keys.NASCAR_TRACK], NascarTrackId.DAYTONA_TRI_OVAL),
        paletteId = enumValueOrDefault(prefs[Keys.NASCAR_PALETTE], NascarPaletteId.DAYTONA_NIGHT),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.NASCAR_CPU_DIFF], CpuDifficulty.CHALLENGER),
        totalLaps = (prefs[Keys.NASCAR_LAPS] ?: 12).takeIf { it in listOf(8, 12, 20) } ?: 12,
        fuelMode = enumValueOrDefault(prefs[Keys.NASCAR_FUEL_MODE], NascarFuelMode.STRATEGY),
        soundEnabled = prefs[Keys.NASCAR_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.NASCAR_HAPTICS] ?: true,
      )
    }

  val nascarStatsFlow: Flow<NascarStats> =
    context.crossfireDataStore.data.map { prefs ->
      NascarStats(
        p1Wins = prefs[Keys.NASCAR_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.NASCAR_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.NASCAR_CPU_WINS] ?: 0,
        totalRaces = prefs[Keys.NASCAR_TOTAL_RACES] ?: 0,
        totalPitStops = prefs[Keys.NASCAR_TOTAL_PITS] ?: 0,
      )
    }

  val baseDefenseSettingsFlow: Flow<BaseDefenseSettings> =
    context.crossfireDataStore.data.map { prefs ->
      BaseDefenseSettings(
        gameMode = enumValueOrDefault(prefs[Keys.BASE_MODE], GameMode.ONE_PLAYER_CPU),
        mapId = enumValueOrDefault(prefs[Keys.BASE_MAP], BaseDefenseMapId.OPEN_RIFT),
        paletteId = enumValueOrDefault(prefs[Keys.BASE_PALETTE], BaseDefensePaletteId.ORBITAL_GRID),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.BASE_CPU_DIFF], CpuDifficulty.CHALLENGER),
        baseMaxHp = (prefs[Keys.BASE_MAX_HP] ?: 10).takeIf { it in listOf(5, 10, 15) } ?: 10,
        soundEnabled = prefs[Keys.BASE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.BASE_HAPTICS] ?: true,
      )
    }

  val baseDefenseStatsFlow: Flow<BaseDefenseStats> =
    context.crossfireDataStore.data.map { prefs ->
      BaseDefenseStats(
        p1Wins = prefs[Keys.BASE_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.BASE_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.BASE_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.BASE_TOTAL_MATCHES] ?: 0,
        bestSurvivalSec = prefs[Keys.BASE_BEST_SURVIVAL] ?: 0,
      )
    }

  val holdSteadySettingsFlow: Flow<HoldSteadySettings> =
    context.crossfireDataStore.data.map { prefs ->
      HoldSteadySettings(
        gameMode = enumValueOrDefault(prefs[Keys.HOLD_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.HOLD_VARIANT], HoldSteadyVariant.CLASSIC_HALF),
        paletteId = enumValueOrDefault(prefs[Keys.HOLD_PALETTE], HoldSteadyPaletteId.HIGH_VOLTAGE),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.HOLD_CPU_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.HOLD_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        bluffsEnabled = prefs[Keys.HOLD_BLUFFS] ?: false,
        soundEnabled = prefs[Keys.HOLD_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.HOLD_HAPTICS] ?: true,
      )
    }

  val holdSteadyStatsFlow: Flow<HoldSteadyStats> =
    context.crossfireDataStore.data.map { prefs ->
      HoldSteadyStats(
        p1Wins = prefs[Keys.HOLD_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.HOLD_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.HOLD_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.HOLD_TOTAL_MATCHES] ?: 0,
        longestHoldSec = prefs[Keys.HOLD_LONGEST_SEC] ?: 0,
      )
    }

  val roadRunnerSettingsFlow: Flow<RoadRunnerSettings> =
    context.crossfireDataStore.data.map { prefs ->
      RoadRunnerSettings(
        gameMode = enumValueOrDefault(prefs[Keys.ROAD_MODE], GameMode.TWO_PLAYER_LOCAL),
        courseId = enumValueOrDefault(prefs[Keys.ROAD_COURSE], RoadCourseId.HIGHWAY_SPRINT),
        paletteId = enumValueOrDefault(prefs[Keys.ROAD_PALETTE], RoadRunnerPaletteId.MIDNIGHT_HIGHWAY),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.ROAD_CPU_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.ROAD_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.ROAD_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.ROAD_HAPTICS] ?: true,
      )
    }

  val roadRunnerStatsFlow: Flow<RoadRunnerStats> =
    context.crossfireDataStore.data.map { prefs ->
      RoadRunnerStats(
        p1Wins = prefs[Keys.ROAD_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.ROAD_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.ROAD_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.ROAD_TOTAL_MATCHES] ?: 0,
        bestSurvivalSec = prefs[Keys.ROAD_BEST_SEC] ?: 0,
      )
    }

  val robotBoxingSettingsFlow: Flow<RobotBoxingSettings> =
    context.crossfireDataStore.data.map { prefs ->
      RobotBoxingSettings(
        gameMode = enumValueOrDefault(prefs[Keys.BOT_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.BOT_VARIANT], RobotRingVariant.CLASSIC_ROUNDS),
        paletteId = enumValueOrDefault(prefs[Keys.BOT_PALETTE], RobotBoxingPaletteId.TOYBOX_CLASSIC),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.BOT_CPU_DIFF], CpuDifficulty.CHALLENGER),
        targetKnockouts = (prefs[Keys.BOT_TARGET_KOS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.BOT_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.BOT_HAPTICS] ?: true,
      )
    }

  val robotBoxingStatsFlow: Flow<RobotBoxingStats> =
    context.crossfireDataStore.data.map { prefs ->
      RobotBoxingStats(
        p1Wins = prefs[Keys.BOT_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.BOT_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.BOT_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.BOT_TOTAL_MATCHES] ?: 0,
        totalKnockouts = prefs[Keys.BOT_TOTAL_KOS] ?: 0,
      )
    }

  val solitaireSettingsFlow: Flow<SolitaireSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SolitaireSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SOL_MODE], GameMode.ONE_PLAYER_CPU),
        drawMode = enumValueOrDefault(prefs[Keys.SOL_DRAW], SolitaireDrawMode.DRAW_1),
        paletteId = enumValueOrDefault(prefs[Keys.SOL_PALETTE], SolitairePaletteId.CASINO_FELT),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SOL_CPU_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.SOL_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SOL_HAPTICS] ?: true,
      )
    }

  val solitaireStatsFlow: Flow<SolitaireStats> =
    context.crossfireDataStore.data.map { prefs ->
      SolitaireStats(
        p1Wins = prefs[Keys.SOL_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.SOL_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.SOL_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.SOL_TOTAL_MATCHES] ?: 0,
        fastestClearSec = prefs[Keys.SOL_FASTEST_SEC] ?: 0,
      )
    }

  val sandDrainSettingsFlow: Flow<SandDrainSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SandDrainSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SAND_MODE], GameMode.ONE_PLAYER_CPU),
        pictureId = enumValueOrDefault(prefs[Keys.SAND_PIC], SandPictureId.NEON_SUNSET),
        paletteId = enumValueOrDefault(prefs[Keys.SAND_PALETTE], SandDrainPaletteId.TROPIC_SANDS),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SAND_CPU_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.SAND_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SAND_HAPTICS] ?: true,
      )
    }

  val sandDrainStatsFlow: Flow<SandDrainStats> =
    context.crossfireDataStore.data.map { prefs ->
      SandDrainStats(
        p1Wins = prefs[Keys.SAND_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.SAND_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.SAND_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.SAND_TOTAL_MATCHES] ?: 0,
        fastestClearSec = prefs[Keys.SAND_FASTEST_SEC] ?: 0,
      )
    }

  val dotLinkSettingsFlow: Flow<DotLinkSettings> =
    context.crossfireDataStore.data.map { prefs ->
      DotLinkSettings(
        gameMode = enumValueOrDefault(prefs[Keys.LINK_MODE], GameMode.ONE_PLAYER_CPU),
        paletteId = enumValueOrDefault(prefs[Keys.LINK_PALETTE], BoardPaletteId.NEON_TABLE),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.LINK_CPU_DIFF], CpuDifficulty.CHALLENGER),
        targetScore = (prefs[Keys.LINK_TARGET] ?: 250).takeIf { it in listOf(150, 250, 400) } ?: 250,
        soundEnabled = prefs[Keys.LINK_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.LINK_HAPTICS] ?: true,
      )
    }

  val dotLinkStatsFlow: Flow<DotLinkStats> =
    context.crossfireDataStore.data.map { prefs ->
      DotLinkStats(
        p1Wins = prefs[Keys.LINK_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.LINK_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.LINK_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.LINK_TOTAL_MATCHES] ?: 0,
        bestChain = prefs[Keys.LINK_BEST_CHAIN] ?: 0,
      )
    }

  val scratchRaceSettingsFlow: Flow<ScratchRaceSettings> =
    context.crossfireDataStore.data.map { prefs ->
      ScratchRaceSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SCRATCH_MODE], GameMode.ONE_PLAYER_CPU),
        deckTheme = enumValueOrDefault(prefs[Keys.SCRATCH_DECK], ScratchDeckTheme.GEM_VAULT),
        paletteId = enumValueOrDefault(prefs[Keys.SCRATCH_PALETTE], ScratchPaletteId.FOIL_VAULT),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SCRATCH_CPU_DIFF], CpuDifficulty.CHALLENGER),
        targetWinners = (prefs[Keys.SCRATCH_TARGET] ?: 1).takeIf { it in listOf(1, 3, 5) } ?: 1,
        soundEnabled = prefs[Keys.SCRATCH_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SCRATCH_HAPTICS] ?: true,
      )
    }

  val scratchRaceStatsFlow: Flow<ScratchRaceStats> =
    context.crossfireDataStore.data.map { prefs ->
      ScratchRaceStats(
        p1Wins = prefs[Keys.SCRATCH_P1_WINS] ?: 0,
        p2Wins = prefs[Keys.SCRATCH_P2_WINS] ?: 0,
        cpuWins = prefs[Keys.SCRATCH_CPU_WINS] ?: 0,
        totalMatches = prefs[Keys.SCRATCH_TOTAL_MATCHES] ?: 0,
        totalTicketsScratched = prefs[Keys.SCRATCH_TOTAL_TICKETS] ?: 0,
      )
    }

  val flickShuffleSettingsFlow: Flow<FlickShuffleSettings> =
    context.crossfireDataStore.data.map { prefs ->
      FlickShuffleSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SHUFFLE_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.SHUFFLE_VAR], FlickShuffleVariant.CURLING_HOUSE),
        paletteId = enumValueOrDefault(prefs[Keys.SHUFFLE_PAL], FlickShufflePaletteId.MAPLE_LOUNGE),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SHUFFLE_DIFF], CpuDifficulty.CHALLENGER),
        targetScore = (prefs[Keys.SHUFFLE_TARGET] ?: 15).takeIf { it in listOf(11, 15, 21) } ?: 15,
        soundEnabled = prefs[Keys.SHUFFLE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SHUFFLE_HAPTICS] ?: true,
      )
    }

  val flickShuffleStatsFlow: Flow<FlickShuffleStats> =
    context.crossfireDataStore.data.map { prefs ->
      FlickShuffleStats(
        p1Wins = prefs[Keys.SHUFFLE_P1] ?: 0,
        p2Wins = prefs[Keys.SHUFFLE_P2] ?: 0,
        cpuWins = prefs[Keys.SHUFFLE_CPU] ?: 0,
        totalMatches = prefs[Keys.SHUFFLE_TOT] ?: 0,
        bullseyesScored = prefs[Keys.SHUFFLE_BULLS] ?: 0,
      )
    }

  val flickSoccerSettingsFlow: Flow<FlickSoccerSettings> =
    context.crossfireDataStore.data.map { prefs ->
      FlickSoccerSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SOCCER_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.SOCCER_VAR], FlickSoccerModeVariant.CLASSIC_TURNS),
        paletteId = enumValueOrDefault(prefs[Keys.SOCCER_PAL], FlickSoccerPaletteId.STADIUM_TURF),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SOCCER_DIFF], CpuDifficulty.CHALLENGER),
        targetGoals = (prefs[Keys.SOCCER_TARGET] ?: 3).takeIf { it in listOf(3, 5, 7) } ?: 3,
        soundEnabled = prefs[Keys.SOCCER_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SOCCER_HAPTICS] ?: true,
      )
    }

  val flickSoccerStatsFlow: Flow<FlickSoccerStats> =
    context.crossfireDataStore.data.map { prefs ->
      FlickSoccerStats(
        p1Wins = prefs[Keys.SOCCER_P1] ?: 0,
        p2Wins = prefs[Keys.SOCCER_P2] ?: 0,
        cpuWins = prefs[Keys.SOCCER_CPU] ?: 0,
        totalMatches = prefs[Keys.SOCCER_TOT] ?: 0,
        totalGoals = prefs[Keys.SOCCER_GOALS] ?: 0,
      )
    }

  val slingshotSiegeSettingsFlow: Flow<SlingshotSiegeSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SlingshotSiegeSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SIEGE_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.SIEGE_VAR], SiegeFortressVariant.TIMBER_KEEP),
        paletteId = enumValueOrDefault(prefs[Keys.SIEGE_PAL], SlingshotSiegePaletteId.SUNSET_CANYON),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SIEGE_DIFF], CpuDifficulty.CHALLENGER),
        targetFortresses = (prefs[Keys.SIEGE_TARGET] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.SIEGE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SIEGE_HAPTICS] ?: true,
      )
    }

  val slingshotSiegeStatsFlow: Flow<SlingshotSiegeStats> =
    context.crossfireDataStore.data.map { prefs ->
      SlingshotSiegeStats(
        p1Wins = prefs[Keys.SIEGE_P1] ?: 0,
        p2Wins = prefs[Keys.SIEGE_P2] ?: 0,
        cpuWins = prefs[Keys.SIEGE_CPU] ?: 0,
        totalMatches = prefs[Keys.SIEGE_TOT] ?: 0,
        fortressesCrushed = prefs[Keys.SIEGE_CRUSHED] ?: 0,
      )
    }

  val slingPuckSettingsFlow: Flow<SlingPuckSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SlingPuckSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SLING_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.SLING_VAR], SlingPuckVariant.CLASSIC_GATE),
        paletteId = enumValueOrDefault(prefs[Keys.SLING_PAL], SlingPuckPaletteId.WALNUT_STUDIO),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SLING_DIFF], CpuDifficulty.CHALLENGER),
        pucksPerSide = (prefs[Keys.SLING_PUCKS] ?: 5).takeIf { it in listOf(4, 5, 6) } ?: 5,
        targetRounds = (prefs[Keys.SLING_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.SLING_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SLING_HAPTICS] ?: true,
      )
    }

  val slingPuckStatsFlow: Flow<SlingPuckStats> =
    context.crossfireDataStore.data.map { prefs ->
      SlingPuckStats(
        p1Wins = prefs[Keys.SLING_P1] ?: 0,
        p2Wins = prefs[Keys.SLING_P2] ?: 0,
        cpuWins = prefs[Keys.SLING_CPU] ?: 0,
        totalMatches = prefs[Keys.SLING_TOT] ?: 0,
        totalShotsSlung = prefs[Keys.SLING_SHOTS] ?: 0,
      )
    }

  val plumberDashSettingsFlow: Flow<PlumberDashSettings> =
    context.crossfireDataStore.data.map { prefs ->
      PlumberDashSettings(
        gameMode = enumValueOrDefault(prefs[Keys.PLUMB_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.PLUMB_VAR], PlumberWorldVariant.OVERWORLD_RUN),
        paletteId = enumValueOrDefault(prefs[Keys.PLUMB_PAL], PlumberDashPaletteId.MUSHROOM_KINGDOM),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.PLUMB_DIFF], CpuDifficulty.CHALLENGER),
        targetLevels = (prefs[Keys.PLUMB_TARGET] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.PLUMB_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.PLUMB_HAPTICS] ?: true,
      )
    }

  val plumberDashStatsFlow: Flow<PlumberDashStats> =
    context.crossfireDataStore.data.map { prefs ->
      PlumberDashStats(
        p1Wins = prefs[Keys.PLUMB_P1] ?: 0,
        p2Wins = prefs[Keys.PLUMB_P2] ?: 0,
        cpuWins = prefs[Keys.PLUMB_CPU] ?: 0,
        totalMatches = prefs[Keys.PLUMB_TOT] ?: 0,
        totalLevelsCleared = prefs[Keys.PLUMB_LVLS] ?: 0,
      )
    }

  val redLightSettingsFlow: Flow<RedLightSettings> =
    context.crossfireDataStore.data.map { prefs ->
      RedLightSettings(
        gameMode = enumValueOrDefault(prefs[Keys.RLGL_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.RLGL_VAR], RedLightVariant.CLASSIC_KNOCKBACK),
        paletteId = enumValueOrDefault(prefs[Keys.RLGL_PAL], RedLightPaletteId.ARENA_NEON),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.RLGL_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.RLGL_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.RLGL_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.RLGL_HAPTICS] ?: true,
      )
    }

  val redLightStatsFlow: Flow<RedLightStats> =
    context.crossfireDataStore.data.map { prefs ->
      RedLightStats(
        p1Wins = prefs[Keys.RLGL_P1] ?: 0,
        p2Wins = prefs[Keys.RLGL_P2] ?: 0,
        cpuWins = prefs[Keys.RLGL_CPU] ?: 0,
        totalMatches = prefs[Keys.RLGL_TOT] ?: 0,
        totalRedCaught = prefs[Keys.RLGL_CAUGHT] ?: 0,
      )
    }

  val simonBlitzSettingsFlow: Flow<SimonBlitzSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SimonBlitzSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SIMON_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.SIMON_VAR], SimonBlitzVariant.TIMED_RACE),
        paletteId = enumValueOrDefault(prefs[Keys.SIMON_PAL], SimonBlitzPaletteId.ARCADE_ORIGINAL),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SIMON_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.SIMON_ROUNDS] ?: 5).takeIf { it in listOf(3, 5, 7) } ?: 5,
        soundEnabled = prefs[Keys.SIMON_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SIMON_HAPTICS] ?: true,
      )
    }

  val simonBlitzStatsFlow: Flow<SimonBlitzStats> =
    context.crossfireDataStore.data.map { prefs ->
      SimonBlitzStats(
        p1Wins = prefs[Keys.SIMON_P1] ?: 0,
        p2Wins = prefs[Keys.SIMON_P2] ?: 0,
        cpuWins = prefs[Keys.SIMON_CPU] ?: 0,
        totalMatches = prefs[Keys.SIMON_TOT] ?: 0,
        bestChain = prefs[Keys.SIMON_CHAIN] ?: 0,
      )
    }

  val cornholeSettingsFlow: Flow<CornholeSettings> =
    context.crossfireDataStore.data.map { prefs ->
      CornholeSettings(
        gameMode = enumValueOrDefault(prefs[Keys.CORN_MODE], GameMode.ONE_PLAYER_CPU),
        controlMode = enumValueOrDefault(prefs[Keys.CORN_CTRL], CornholeControlMode.SLINGSHOT),
        variant = enumValueOrDefault(prefs[Keys.CORN_VAR], CornholeVariant.CLASSIC_21),
        paletteId = enumValueOrDefault(prefs[Keys.CORN_PAL], CornholePaletteId.BACKYARD_TURF),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.CORN_DIFF], CpuDifficulty.CHALLENGER),
        targetScore = (prefs[Keys.CORN_TARGET] ?: 21).takeIf { it in listOf(11, 15, 21) } ?: 21,
        soundEnabled = prefs[Keys.CORN_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.CORN_HAPTICS] ?: true,
      )
    }

  val cornholeStatsFlow: Flow<CornholeStats> =
    context.crossfireDataStore.data.map { prefs ->
      CornholeStats(
        p1Wins = prefs[Keys.CORN_P1] ?: 0,
        p2Wins = prefs[Keys.CORN_P2] ?: 0,
        cpuWins = prefs[Keys.CORN_CPU] ?: 0,
        totalMatches = prefs[Keys.CORN_TOT] ?: 0,
        totalCornholes = prefs[Keys.CORN_HOLES] ?: 0,
      )
    }

  val gauntletSettingsFlow: Flow<GauntletSettings> =
    context.crossfireDataStore.data.map { prefs ->
      GauntletSettings(
        gameMode = enumValueOrDefault(prefs[Keys.GAUNT_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.GAUNT_VAR], GauntletCourseVariant.SERPENTINE),
        paletteId = enumValueOrDefault(prefs[Keys.GAUNT_PAL], GauntletPaletteId.WATER_WIPEOUT),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.GAUNT_DIFF], CpuDifficulty.CHALLENGER),
        roundTimeSec = (prefs[Keys.GAUNT_TIME] ?: 45).takeIf { it in listOf(30, 45, 60) } ?: 45,
        soundEnabled = prefs[Keys.GAUNT_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.GAUNT_HAPTICS] ?: true,
      )
    }

  val gauntletStatsFlow: Flow<GauntletStats> =
    context.crossfireDataStore.data.map { prefs ->
      GauntletStats(
        p1Wins = prefs[Keys.GAUNT_P1] ?: 0,
        p2Wins = prefs[Keys.GAUNT_P2] ?: 0,
        cpuWins = prefs[Keys.GAUNT_CPU] ?: 0,
        totalMatches = prefs[Keys.GAUNT_TOT] ?: 0,
        totalResets = prefs[Keys.GAUNT_RESETS] ?: 0,
      )
    }

  val invadersSettingsFlow: Flow<InvadersSettings> =
    context.crossfireDataStore.data.map { prefs ->
      InvadersSettings(
        gameMode = enumValueOrDefault(prefs[Keys.INV_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.INV_VAR], InvadersModeVariant.VERSUS_DUEL),
        paletteId = enumValueOrDefault(prefs[Keys.INV_PAL], InvadersPaletteId.ARCADE_CRT),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.INV_DIFF], CpuDifficulty.CHALLENGER),
        targetWaves = (prefs[Keys.INV_WAVES] ?: 3).takeIf { it in listOf(3, 5, 7) } ?: 3,
        soundEnabled = prefs[Keys.INV_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.INV_HAPTICS] ?: true,
      )
    }

  val invadersStatsFlow: Flow<InvadersStats> =
    context.crossfireDataStore.data.map { prefs ->
      InvadersStats(
        p1Wins = prefs[Keys.INV_P1] ?: 0,
        p2Wins = prefs[Keys.INV_P2] ?: 0,
        cpuWins = prefs[Keys.INV_CPU] ?: 0,
        coopVictories = prefs[Keys.INV_COOP] ?: 0,
        totalMatches = prefs[Keys.INV_TOT] ?: 0,
        highScore = prefs[Keys.INV_HIGH] ?: 0,
      )
    }

  val snapMatchSettingsFlow: Flow<SnapMatchSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SnapMatchSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SNAP_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.SNAP_VAR], SnapMatchVariant.CLASSIC_SNAP),
        paletteId = enumValueOrDefault(prefs[Keys.SNAP_PAL], SnapMatchPaletteId.ARCADE_POP),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SNAP_DIFF], CpuDifficulty.CHALLENGER),
        targetPoints = (prefs[Keys.SNAP_TARGET] ?: 10).takeIf { it in listOf(7, 10, 15) } ?: 10,
        soundEnabled = prefs[Keys.SNAP_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SNAP_HAPTICS] ?: true,
      )
    }

  val snapMatchStatsFlow: Flow<SnapMatchStats> =
    context.crossfireDataStore.data.map { prefs ->
      SnapMatchStats(
        p1Wins = prefs[Keys.SNAP_P1] ?: 0,
        p2Wins = prefs[Keys.SNAP_P2] ?: 0,
        cpuWins = prefs[Keys.SNAP_CPU] ?: 0,
        totalMatches = prefs[Keys.SNAP_TOT] ?: 0,
        fastestSnapMs = prefs[Keys.SNAP_FASTEST] ?: 0,
      )
    }

  val woodenMazeSettingsFlow: Flow<WoodenMazeSettings> =
    context.crossfireDataStore.data.map { prefs ->
      WoodenMazeSettings(
        gameMode = enumValueOrDefault(prefs[Keys.MAZE_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.MAZE_VAR], WoodenMazeVariant.COMPETITIVE_SPLIT),
        boardId = enumValueOrDefault(prefs[Keys.MAZE_BOARD], WoodenMazeBoardId.CLASSIC_OAK),
        paletteId = enumValueOrDefault(prefs[Keys.MAZE_PAL], WoodenMazePaletteId.HERITAGE_BRIO),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.MAZE_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.MAZE_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.MAZE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.MAZE_HAPTICS] ?: true,
      )
    }

  val woodenMazeStatsFlow: Flow<WoodenMazeStats> =
    context.crossfireDataStore.data.map { prefs ->
      WoodenMazeStats(
        p1Wins = prefs[Keys.MAZE_P1] ?: 0,
        p2Wins = prefs[Keys.MAZE_P2] ?: 0,
        cpuWins = prefs[Keys.MAZE_CPU] ?: 0,
        coopClears = prefs[Keys.MAZE_COOP] ?: 0,
        totalMatches = prefs[Keys.MAZE_TOT] ?: 0,
        totalHoleDrops = prefs[Keys.MAZE_DROPS] ?: 0,
      )
    }

  val motoCrossSettingsFlow: Flow<MotoCrossSettings> =
    context.crossfireDataStore.data.map { prefs ->
      MotoCrossSettings(
        gameMode = enumValueOrDefault(prefs[Keys.MOTO_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.MOTO_VAR], MotoCrossTrackVariant.TRACK_ONE),
        paletteId = enumValueOrDefault(prefs[Keys.MOTO_PAL], MotoCrossPaletteId.NES_STADIUM),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.MOTO_DIFF], CpuDifficulty.CHALLENGER),
        targetLaps = (prefs[Keys.MOTO_LAPS] ?: 3).takeIf { it in listOf(2, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.MOTO_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.MOTO_HAPTICS] ?: true,
      )
    }

  val motoCrossStatsFlow: Flow<MotoCrossStats> =
    context.crossfireDataStore.data.map { prefs ->
      MotoCrossStats(
        p1Wins = prefs[Keys.MOTO_P1] ?: 0,
        p2Wins = prefs[Keys.MOTO_P2] ?: 0,
        cpuWins = prefs[Keys.MOTO_CPU] ?: 0,
        totalRaces = prefs[Keys.MOTO_TOT] ?: 0,
        bestTimeTenthsSec = prefs[Keys.MOTO_BEST] ?: 0,
      )
    }

  val foosKickSettingsFlow: Flow<FoosKickSettings> =
    context.crossfireDataStore.data.map { prefs ->
      FoosKickSettings(
        gameMode = enumValueOrDefault(prefs[Keys.FOOS_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.FOOS_VAR], FoosKickVariant.DUAL_AXIS),
        paletteId = enumValueOrDefault(prefs[Keys.FOOS_PAL], FoosKickPaletteId.CLUB_WALNUT),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.FOOS_DIFF], CpuDifficulty.CHALLENGER),
        ballCount = (prefs[Keys.FOOS_BALLS] ?: 1).takeIf { it in 1..3 } ?: 1,
        targetScore = (prefs[Keys.FOOS_TARGET] ?: 5).takeIf { it in listOf(5, 7, 10) } ?: 5,
        soundEnabled = prefs[Keys.FOOS_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.FOOS_HAPTICS] ?: true,
      )
    }

  val foosKickStatsFlow: Flow<FoosKickStats> =
    context.crossfireDataStore.data.map { prefs ->
      FoosKickStats(
        p1Wins = prefs[Keys.FOOS_P1] ?: 0,
        p2Wins = prefs[Keys.FOOS_P2] ?: 0,
        cpuWins = prefs[Keys.FOOS_CPU] ?: 0,
        totalMatches = prefs[Keys.FOOS_TOT] ?: 0,
        totalKicksWon = prefs[Keys.FOOS_KICKS] ?: 0,
      )
    }

  val minesweeperSettingsFlow: Flow<MinesweeperSettings> =
    context.crossfireDataStore.data.map { prefs ->
      MinesweeperSettings(
        gameMode = enumValueOrDefault(prefs[Keys.MINE_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.MINE_VAR], MinesweeperVariant.CLASSIC_RACE),
        gridSize = enumValueOrDefault(prefs[Keys.MINE_SIZE], MinesweeperGridSize.CLASSIC_10X10),
        paletteId = enumValueOrDefault(prefs[Keys.MINE_PAL], MinesweeperPaletteId.RETRO_WINDOWS),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.MINE_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.MINE_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        soundEnabled = prefs[Keys.MINE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.MINE_HAPTICS] ?: true,
      )
    }

  val minesweeperStatsFlow: Flow<MinesweeperStats> =
    context.crossfireDataStore.data.map { prefs ->
      MinesweeperStats(
        p1Wins = prefs[Keys.MINE_P1] ?: 0,
        p2Wins = prefs[Keys.MINE_P2] ?: 0,
        cpuWins = prefs[Keys.MINE_CPU] ?: 0,
        totalMatches = prefs[Keys.MINE_TOT] ?: 0,
        totalBoardsCleared = prefs[Keys.MINE_CLEARED] ?: 0,
      )
    }

  val gallerySettingsFlow: Flow<GallerySettings> =
    context.crossfireDataStore.data.map { prefs ->
      GallerySettings(
        gameMode = enumValueOrDefault(prefs[Keys.GAL_MODE], GameMode.ONE_PLAYER_CPU),
        winRule = enumValueOrDefault(prefs[Keys.GAL_RULE], GalleryWinRule.TIMED),
        variant = enumValueOrDefault(prefs[Keys.GAL_VAR], GalleryVariant.CARNIVAL_DUCKS),
        paletteId = enumValueOrDefault(prefs[Keys.GAL_PAL], GalleryPaletteId.CARNIVAL_MIDWAY),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.GAL_DIFF], CpuDifficulty.CHALLENGER),
        roundTimeSec = (prefs[Keys.GAL_TIME] ?: 45).takeIf { it in listOf(30, 45, 60) } ?: 45,
        maxShots = (prefs[Keys.GAL_SHOTS] ?: 20).takeIf { it in listOf(15, 20, 30) } ?: 20,
        soundEnabled = prefs[Keys.GAL_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.GAL_HAPTICS] ?: true,
      )
    }

  val galleryStatsFlow: Flow<GalleryStats> =
    context.crossfireDataStore.data.map { prefs ->
      GalleryStats(
        p1Wins = prefs[Keys.GAL_P1] ?: 0,
        p2Wins = prefs[Keys.GAL_P2] ?: 0,
        cpuWins = prefs[Keys.GAL_CPU] ?: 0,
        totalMatches = prefs[Keys.GAL_TOT] ?: 0,
        highScore = prefs[Keys.GAL_HIGH] ?: 0,
      )
    }

  fun boardSettingsFlow(prefix: String): Flow<BoardGameSettings> =
    context.crossfireDataStore.data.map { prefs ->
      BoardGameSettings(
        gameMode = enumValueOrDefault(prefs[stringPreferencesKey("${prefix}_mode")], GameMode.ONE_PLAYER_CPU),
        paletteId = enumValueOrDefault(prefs[stringPreferencesKey("${prefix}_pal")], BoardPaletteId.ARCADE_CLASSIC),
        cpuDifficulty = enumValueOrDefault(prefs[stringPreferencesKey("${prefix}_diff")], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[intPreferencesKey("${prefix}_rounds")] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        tttVariant = enumValueOrDefault(prefs[stringPreferencesKey("${prefix}_ttt_var")], TicTacToeVariant.CLASSIC),
        dotsGridSize = enumValueOrDefault(prefs[stringPreferencesKey("${prefix}_dots_sz")], DotsGridSize.CLASSIC_4X4),
        soundEnabled = prefs[booleanPreferencesKey("${prefix}_snd")] ?: true,
        hapticsEnabled = prefs[booleanPreferencesKey("${prefix}_hap")] ?: true,
      )
    }

  fun boardStatsFlow(prefix: String): Flow<BoardGameStats> =
    context.crossfireDataStore.data.map { prefs ->
      BoardGameStats(
        p1Wins = prefs[intPreferencesKey("${prefix}_p1")] ?: 0,
        p2Wins = prefs[intPreferencesKey("${prefix}_p2")] ?: 0,
        cpuWins = prefs[intPreferencesKey("${prefix}_cpu")] ?: 0,
        totalMatches = prefs[intPreferencesKey("${prefix}_tot")] ?: 0,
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

  suspend fun saveCombatSettings(settings: CombatSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.COMBAT_MODE] = settings.gameMode.name
      prefs[Keys.COMBAT_MAP] = settings.mapId.name
      prefs[Keys.COMBAT_PALETTE] = settings.paletteId.name
      prefs[Keys.COMBAT_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.COMBAT_TARGET_SCORE] = settings.targetScore
      prefs[Keys.COMBAT_RICOCHET] = settings.ricochetEnabled
      prefs[Keys.COMBAT_INVISIBLE] = settings.invisibleMode
      prefs[Keys.COMBAT_SOUND] = settings.soundEnabled
      prefs[Keys.COMBAT_HAPTICS] = settings.hapticsEnabled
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

  suspend fun recordCombatResult(winnerIsP1: Boolean, gameMode: GameMode) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.COMBAT_TOTAL_MATCHES] = (prefs[Keys.COMBAT_TOTAL_MATCHES] ?: 0) + 1
      if (winnerIsP1) {
        prefs[Keys.COMBAT_P1_WINS] = (prefs[Keys.COMBAT_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU ->
            prefs[Keys.COMBAT_CPU_WINS] = (prefs[Keys.COMBAT_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL ->
            prefs[Keys.COMBAT_P2_WINS] = (prefs[Keys.COMBAT_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveNascarSettings(settings: NascarSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.NASCAR_MODE] = settings.gameMode.name
      prefs[Keys.NASCAR_TRACK] = settings.trackId.name
      prefs[Keys.NASCAR_PALETTE] = settings.paletteId.name
      prefs[Keys.NASCAR_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.NASCAR_LAPS] = settings.totalLaps
      prefs[Keys.NASCAR_FUEL_MODE] = settings.fuelMode.name
      prefs[Keys.NASCAR_SOUND] = settings.soundEnabled
      prefs[Keys.NASCAR_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordNascarResult(
    winnerId: Int,
    gameMode: GameMode,
    totalPitStops: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.NASCAR_TOTAL_RACES] = (prefs[Keys.NASCAR_TOTAL_RACES] ?: 0) + 1
      prefs[Keys.NASCAR_TOTAL_PITS] = (prefs[Keys.NASCAR_TOTAL_PITS] ?: 0) + totalPitStops
      when {
        winnerId == 1 -> prefs[Keys.NASCAR_P1_WINS] = (prefs[Keys.NASCAR_P1_WINS] ?: 0) + 1
        winnerId == 2 && gameMode == GameMode.TWO_PLAYER_LOCAL ->
          prefs[Keys.NASCAR_P2_WINS] = (prefs[Keys.NASCAR_P2_WINS] ?: 0) + 1
        else -> prefs[Keys.NASCAR_CPU_WINS] = (prefs[Keys.NASCAR_CPU_WINS] ?: 0) + 1
      }
    }
  }

  suspend fun saveBaseDefenseSettings(settings: BaseDefenseSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BASE_MODE] = settings.gameMode.name
      prefs[Keys.BASE_MAP] = settings.mapId.name
      prefs[Keys.BASE_PALETTE] = settings.paletteId.name
      prefs[Keys.BASE_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.BASE_MAX_HP] = settings.baseMaxHp
      prefs[Keys.BASE_SOUND] = settings.soundEnabled
      prefs[Keys.BASE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordBaseDefenseResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    survivalSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BASE_TOTAL_MATCHES] = (prefs[Keys.BASE_TOTAL_MATCHES] ?: 0) + 1
      val prevBest = prefs[Keys.BASE_BEST_SURVIVAL] ?: 0
      if (survivalSec > prevBest) {
        prefs[Keys.BASE_BEST_SURVIVAL] = survivalSec
      }
      if (winnerIsP1) {
        prefs[Keys.BASE_P1_WINS] = (prefs[Keys.BASE_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU ->
            prefs[Keys.BASE_CPU_WINS] = (prefs[Keys.BASE_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL ->
            prefs[Keys.BASE_P2_WINS] = (prefs[Keys.BASE_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveHoldSteadySettings(settings: HoldSteadySettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HOLD_MODE] = settings.gameMode.name
      prefs[Keys.HOLD_VARIANT] = settings.variant.name
      prefs[Keys.HOLD_PALETTE] = settings.paletteId.name
      prefs[Keys.HOLD_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.HOLD_ROUNDS] = settings.targetRounds
      prefs[Keys.HOLD_BLUFFS] = settings.bluffsEnabled
      prefs[Keys.HOLD_SOUND] = settings.soundEnabled
      prefs[Keys.HOLD_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordHoldSteadyResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    longestHoldSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HOLD_TOTAL_MATCHES] = (prefs[Keys.HOLD_TOTAL_MATCHES] ?: 0) + 1
      val prev = prefs[Keys.HOLD_LONGEST_SEC] ?: 0
      if (longestHoldSec > prev) {
        prefs[Keys.HOLD_LONGEST_SEC] = longestHoldSec
      }
      if (winnerIsP1) {
        prefs[Keys.HOLD_P1_WINS] = (prefs[Keys.HOLD_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU ->
            prefs[Keys.HOLD_CPU_WINS] = (prefs[Keys.HOLD_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL ->
            prefs[Keys.HOLD_P2_WINS] = (prefs[Keys.HOLD_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveRoadRunnerSettings(settings: RoadRunnerSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.ROAD_MODE] = settings.gameMode.name
      prefs[Keys.ROAD_COURSE] = settings.courseId.name
      prefs[Keys.ROAD_PALETTE] = settings.paletteId.name
      prefs[Keys.ROAD_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.ROAD_ROUNDS] = settings.targetRounds
      prefs[Keys.ROAD_SOUND] = settings.soundEnabled
      prefs[Keys.ROAD_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordRoadRunnerResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    bestSurvivalSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.ROAD_TOTAL_MATCHES] = (prefs[Keys.ROAD_TOTAL_MATCHES] ?: 0) + 1
      val prev = prefs[Keys.ROAD_BEST_SEC] ?: 0
      if (bestSurvivalSec > prev) {
        prefs[Keys.ROAD_BEST_SEC] = bestSurvivalSec
      }
      if (winnerIsP1) {
        prefs[Keys.ROAD_P1_WINS] = (prefs[Keys.ROAD_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU ->
            prefs[Keys.ROAD_CPU_WINS] = (prefs[Keys.ROAD_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL ->
            prefs[Keys.ROAD_P2_WINS] = (prefs[Keys.ROAD_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveRobotBoxingSettings(settings: RobotBoxingSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOT_MODE] = settings.gameMode.name
      prefs[Keys.BOT_VARIANT] = settings.variant.name
      prefs[Keys.BOT_PALETTE] = settings.paletteId.name
      prefs[Keys.BOT_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.BOT_TARGET_KOS] = settings.targetKnockouts
      prefs[Keys.BOT_SOUND] = settings.soundEnabled
      prefs[Keys.BOT_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordRobotBoxingResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    knockoutsInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOT_TOTAL_MATCHES] = (prefs[Keys.BOT_TOTAL_MATCHES] ?: 0) + 1
      prefs[Keys.BOT_TOTAL_KOS] = (prefs[Keys.BOT_TOTAL_KOS] ?: 0) + knockoutsInMatch
      if (winnerIsP1) {
        prefs[Keys.BOT_P1_WINS] = (prefs[Keys.BOT_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU ->
            prefs[Keys.BOT_CPU_WINS] = (prefs[Keys.BOT_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL ->
            prefs[Keys.BOT_P2_WINS] = (prefs[Keys.BOT_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveSolitaireSettings(settings: SolitaireSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SOL_MODE] = settings.gameMode.name
      prefs[Keys.SOL_DRAW] = settings.drawMode.name
      prefs[Keys.SOL_PALETTE] = settings.paletteId.name
      prefs[Keys.SOL_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SOL_SOUND] = settings.soundEnabled
      prefs[Keys.SOL_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSolitaireResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    clearTimeSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SOL_TOTAL_MATCHES] = (prefs[Keys.SOL_TOTAL_MATCHES] ?: 0) + 1
      val prevFast = prefs[Keys.SOL_FASTEST_SEC] ?: 0
      if (clearTimeSec > 0 && (prevFast == 0 || clearTimeSec < prevFast)) {
        prefs[Keys.SOL_FASTEST_SEC] = clearTimeSec
      }
      if (winnerIsP1) {
        prefs[Keys.SOL_P1_WINS] = (prefs[Keys.SOL_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU ->
            prefs[Keys.SOL_CPU_WINS] = (prefs[Keys.SOL_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL ->
            prefs[Keys.SOL_P2_WINS] = (prefs[Keys.SOL_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveSandDrainSettings(settings: SandDrainSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SAND_MODE] = settings.gameMode.name
      prefs[Keys.SAND_PIC] = settings.pictureId.name
      prefs[Keys.SAND_PALETTE] = settings.paletteId.name
      prefs[Keys.SAND_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SAND_SOUND] = settings.soundEnabled
      prefs[Keys.SAND_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSandDrainResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    clearTimeSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SAND_TOTAL_MATCHES] = (prefs[Keys.SAND_TOTAL_MATCHES] ?: 0) + 1
      val prev = prefs[Keys.SAND_FASTEST_SEC] ?: 0
      if (clearTimeSec > 0 && (prev == 0 || clearTimeSec < prev)) {
        prefs[Keys.SAND_FASTEST_SEC] = clearTimeSec
      }
      if (winnerIsP1) {
        prefs[Keys.SAND_P1_WINS] = (prefs[Keys.SAND_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.SAND_CPU_WINS] = (prefs[Keys.SAND_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SAND_P2_WINS] = (prefs[Keys.SAND_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveDotLinkSettings(settings: DotLinkSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.LINK_MODE] = settings.gameMode.name
      prefs[Keys.LINK_PALETTE] = settings.paletteId.name
      prefs[Keys.LINK_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.LINK_TARGET] = settings.targetScore
      prefs[Keys.LINK_SOUND] = settings.soundEnabled
      prefs[Keys.LINK_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordDotLinkResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    bestChainInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.LINK_TOTAL_MATCHES] = (prefs[Keys.LINK_TOTAL_MATCHES] ?: 0) + 1
      val prev = prefs[Keys.LINK_BEST_CHAIN] ?: 0
      if (bestChainInMatch > prev) prefs[Keys.LINK_BEST_CHAIN] = bestChainInMatch
      if (winnerIsP1) {
        prefs[Keys.LINK_P1_WINS] = (prefs[Keys.LINK_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.LINK_CPU_WINS] = (prefs[Keys.LINK_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.LINK_P2_WINS] = (prefs[Keys.LINK_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveScratchRaceSettings(settings: ScratchRaceSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SCRATCH_MODE] = settings.gameMode.name
      prefs[Keys.SCRATCH_DECK] = settings.deckTheme.name
      prefs[Keys.SCRATCH_PALETTE] = settings.paletteId.name
      prefs[Keys.SCRATCH_CPU_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SCRATCH_TARGET] = settings.targetWinners
      prefs[Keys.SCRATCH_SOUND] = settings.soundEnabled
      prefs[Keys.SCRATCH_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordScratchRaceResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    ticketsScratchedInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SCRATCH_TOTAL_MATCHES] = (prefs[Keys.SCRATCH_TOTAL_MATCHES] ?: 0) + 1
      prefs[Keys.SCRATCH_TOTAL_TICKETS] =
        (prefs[Keys.SCRATCH_TOTAL_TICKETS] ?: 0) + ticketsScratchedInMatch
      if (winnerIsP1) {
        prefs[Keys.SCRATCH_P1_WINS] = (prefs[Keys.SCRATCH_P1_WINS] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU ->
            prefs[Keys.SCRATCH_CPU_WINS] = (prefs[Keys.SCRATCH_CPU_WINS] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL ->
            prefs[Keys.SCRATCH_P2_WINS] = (prefs[Keys.SCRATCH_P2_WINS] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveFlickShuffleSettings(settings: FlickShuffleSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SHUFFLE_MODE] = settings.gameMode.name
      prefs[Keys.SHUFFLE_VAR] = settings.variant.name
      prefs[Keys.SHUFFLE_PAL] = settings.paletteId.name
      prefs[Keys.SHUFFLE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SHUFFLE_TARGET] = settings.targetScore
      prefs[Keys.SHUFFLE_SOUND] = settings.soundEnabled
      prefs[Keys.SHUFFLE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFlickShuffleResult(winnerIsP1: Boolean, gameMode: GameMode, bullseyesInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SHUFFLE_TOT] = (prefs[Keys.SHUFFLE_TOT] ?: 0) + 1
      prefs[Keys.SHUFFLE_BULLS] = (prefs[Keys.SHUFFLE_BULLS] ?: 0) + bullseyesInMatch
      if (winnerIsP1) prefs[Keys.SHUFFLE_P1] = (prefs[Keys.SHUFFLE_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.SHUFFLE_CPU] = (prefs[Keys.SHUFFLE_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SHUFFLE_P2] = (prefs[Keys.SHUFFLE_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveFlickSoccerSettings(settings: FlickSoccerSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SOCCER_MODE] = settings.gameMode.name
      prefs[Keys.SOCCER_VAR] = settings.variant.name
      prefs[Keys.SOCCER_PAL] = settings.paletteId.name
      prefs[Keys.SOCCER_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SOCCER_TARGET] = settings.targetGoals
      prefs[Keys.SOCCER_SOUND] = settings.soundEnabled
      prefs[Keys.SOCCER_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFlickSoccerResult(winnerIsP1: Boolean, gameMode: GameMode, goalsInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SOCCER_TOT] = (prefs[Keys.SOCCER_TOT] ?: 0) + 1
      prefs[Keys.SOCCER_GOALS] = (prefs[Keys.SOCCER_GOALS] ?: 0) + goalsInMatch
      if (winnerIsP1) prefs[Keys.SOCCER_P1] = (prefs[Keys.SOCCER_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.SOCCER_CPU] = (prefs[Keys.SOCCER_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SOCCER_P2] = (prefs[Keys.SOCCER_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveSlingshotSiegeSettings(settings: SlingshotSiegeSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SIEGE_MODE] = settings.gameMode.name
      prefs[Keys.SIEGE_VAR] = settings.variant.name
      prefs[Keys.SIEGE_PAL] = settings.paletteId.name
      prefs[Keys.SIEGE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SIEGE_TARGET] = settings.targetFortresses
      prefs[Keys.SIEGE_SOUND] = settings.soundEnabled
      prefs[Keys.SIEGE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSlingshotSiegeResult(winnerIsP1: Boolean, gameMode: GameMode, fortressesInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SIEGE_TOT] = (prefs[Keys.SIEGE_TOT] ?: 0) + 1
      prefs[Keys.SIEGE_CRUSHED] = (prefs[Keys.SIEGE_CRUSHED] ?: 0) + fortressesInMatch
      if (winnerIsP1) prefs[Keys.SIEGE_P1] = (prefs[Keys.SIEGE_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.SIEGE_CPU] = (prefs[Keys.SIEGE_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SIEGE_P2] = (prefs[Keys.SIEGE_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveSlingPuckSettings(settings: SlingPuckSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SLING_MODE] = settings.gameMode.name
      prefs[Keys.SLING_VAR] = settings.variant.name
      prefs[Keys.SLING_PAL] = settings.paletteId.name
      prefs[Keys.SLING_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SLING_PUCKS] = settings.pucksPerSide
      prefs[Keys.SLING_ROUNDS] = settings.targetRounds
      prefs[Keys.SLING_SOUND] = settings.soundEnabled
      prefs[Keys.SLING_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSlingPuckResult(winnerIsP1: Boolean, gameMode: GameMode, shotsInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SLING_TOT] = (prefs[Keys.SLING_TOT] ?: 0) + 1
      prefs[Keys.SLING_SHOTS] = (prefs[Keys.SLING_SHOTS] ?: 0) + shotsInMatch
      if (winnerIsP1) prefs[Keys.SLING_P1] = (prefs[Keys.SLING_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.SLING_CPU] = (prefs[Keys.SLING_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SLING_P2] = (prefs[Keys.SLING_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveBoardSettings(prefix: String, settings: BoardGameSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[stringPreferencesKey("${prefix}_mode")] = settings.gameMode.name
      prefs[stringPreferencesKey("${prefix}_pal")] = settings.paletteId.name
      prefs[stringPreferencesKey("${prefix}_diff")] = settings.cpuDifficulty.name
      prefs[intPreferencesKey("${prefix}_rounds")] = settings.targetRounds
      prefs[stringPreferencesKey("${prefix}_ttt_var")] = settings.tttVariant.name
      prefs[stringPreferencesKey("${prefix}_dots_sz")] = settings.dotsGridSize.name
      prefs[booleanPreferencesKey("${prefix}_snd")] = settings.soundEnabled
      prefs[booleanPreferencesKey("${prefix}_hap")] = settings.hapticsEnabled
    }
  }

  suspend fun recordBoardResult(
    prefix: String,
    winnerIsP1: Boolean?,
    gameMode: GameMode,
  ) {
    context.crossfireDataStore.edit { prefs ->
      val totKey = intPreferencesKey("${prefix}_tot")
      prefs[totKey] = (prefs[totKey] ?: 0) + 1
      if (winnerIsP1 == true) {
        val k = intPreferencesKey("${prefix}_p1")
        prefs[k] = (prefs[k] ?: 0) + 1
      } else if (winnerIsP1 == false) {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> {
            val k = intPreferencesKey("${prefix}_cpu")
            prefs[k] = (prefs[k] ?: 0) + 1
          }
          GameMode.TWO_PLAYER_LOCAL -> {
            val k = intPreferencesKey("${prefix}_p2")
            prefs[k] = (prefs[k] ?: 0) + 1
          }
        }
      }
    }
  }

  suspend fun savePlumberDashSettings(settings: PlumberDashSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.PLUMB_MODE] = settings.gameMode.name
      prefs[Keys.PLUMB_VAR] = settings.variant.name
      prefs[Keys.PLUMB_PAL] = settings.paletteId.name
      prefs[Keys.PLUMB_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.PLUMB_TARGET] = settings.targetLevels
      prefs[Keys.PLUMB_SOUND] = settings.soundEnabled
      prefs[Keys.PLUMB_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordPlumberDashResult(winnerIsP1: Boolean, gameMode: GameMode, levelsClearedInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.PLUMB_TOT] = (prefs[Keys.PLUMB_TOT] ?: 0) + 1
      prefs[Keys.PLUMB_LVLS] = (prefs[Keys.PLUMB_LVLS] ?: 0) + levelsClearedInMatch
      if (winnerIsP1) prefs[Keys.PLUMB_P1] = (prefs[Keys.PLUMB_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.PLUMB_CPU] = (prefs[Keys.PLUMB_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.PLUMB_P2] = (prefs[Keys.PLUMB_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveRedLightSettings(settings: RedLightSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.RLGL_MODE] = settings.gameMode.name
      prefs[Keys.RLGL_VAR] = settings.variant.name
      prefs[Keys.RLGL_PAL] = settings.paletteId.name
      prefs[Keys.RLGL_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.RLGL_ROUNDS] = settings.targetRounds
      prefs[Keys.RLGL_SOUND] = settings.soundEnabled
      prefs[Keys.RLGL_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordRedLightResult(winnerIsP1: Boolean, gameMode: GameMode, caughtCountInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.RLGL_TOT] = (prefs[Keys.RLGL_TOT] ?: 0) + 1
      prefs[Keys.RLGL_CAUGHT] = (prefs[Keys.RLGL_CAUGHT] ?: 0) + caughtCountInMatch
      if (winnerIsP1) prefs[Keys.RLGL_P1] = (prefs[Keys.RLGL_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.RLGL_CPU] = (prefs[Keys.RLGL_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.RLGL_P2] = (prefs[Keys.RLGL_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveSimonBlitzSettings(settings: SimonBlitzSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SIMON_MODE] = settings.gameMode.name
      prefs[Keys.SIMON_VAR] = settings.variant.name
      prefs[Keys.SIMON_PAL] = settings.paletteId.name
      prefs[Keys.SIMON_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SIMON_ROUNDS] = settings.targetRounds
      prefs[Keys.SIMON_SOUND] = settings.soundEnabled
      prefs[Keys.SIMON_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSimonBlitzResult(winnerIsP1: Boolean, gameMode: GameMode, bestChainInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SIMON_TOT] = (prefs[Keys.SIMON_TOT] ?: 0) + 1
      val prev = prefs[Keys.SIMON_CHAIN] ?: 0
      if (bestChainInMatch > prev) prefs[Keys.SIMON_CHAIN] = bestChainInMatch
      if (winnerIsP1) prefs[Keys.SIMON_P1] = (prefs[Keys.SIMON_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.SIMON_CPU] = (prefs[Keys.SIMON_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SIMON_P2] = (prefs[Keys.SIMON_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveCornholeSettings(settings: CornholeSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CORN_MODE] = settings.gameMode.name
      prefs[Keys.CORN_CTRL] = settings.controlMode.name
      prefs[Keys.CORN_VAR] = settings.variant.name
      prefs[Keys.CORN_PAL] = settings.paletteId.name
      prefs[Keys.CORN_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.CORN_TARGET] = settings.targetScore
      prefs[Keys.CORN_SOUND] = settings.soundEnabled
      prefs[Keys.CORN_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordCornholeResult(winnerIsP1: Boolean, gameMode: GameMode, cornholesInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CORN_TOT] = (prefs[Keys.CORN_TOT] ?: 0) + 1
      prefs[Keys.CORN_HOLES] = (prefs[Keys.CORN_HOLES] ?: 0) + cornholesInMatch
      if (winnerIsP1) prefs[Keys.CORN_P1] = (prefs[Keys.CORN_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.CORN_CPU] = (prefs[Keys.CORN_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.CORN_P2] = (prefs[Keys.CORN_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveGauntletSettings(settings: GauntletSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GAUNT_MODE] = settings.gameMode.name
      prefs[Keys.GAUNT_VAR] = settings.variant.name
      prefs[Keys.GAUNT_PAL] = settings.paletteId.name
      prefs[Keys.GAUNT_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.GAUNT_TIME] = settings.roundTimeSec
      prefs[Keys.GAUNT_SOUND] = settings.soundEnabled
      prefs[Keys.GAUNT_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordGauntletResult(winnerIsP1: Boolean, gameMode: GameMode, resetsInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GAUNT_TOT] = (prefs[Keys.GAUNT_TOT] ?: 0) + 1
      prefs[Keys.GAUNT_RESETS] = (prefs[Keys.GAUNT_RESETS] ?: 0) + resetsInMatch
      if (winnerIsP1) prefs[Keys.GAUNT_P1] = (prefs[Keys.GAUNT_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.GAUNT_CPU] = (prefs[Keys.GAUNT_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.GAUNT_P2] = (prefs[Keys.GAUNT_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveInvadersSettings(settings: InvadersSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.INV_MODE] = settings.gameMode.name
      prefs[Keys.INV_VAR] = settings.variant.name
      prefs[Keys.INV_PAL] = settings.paletteId.name
      prefs[Keys.INV_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.INV_WAVES] = settings.targetWaves
      prefs[Keys.INV_SOUND] = settings.soundEnabled
      prefs[Keys.INV_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordInvadersResult(
    isCoop: Boolean,
    winnerIsP1: Boolean,
    gameMode: GameMode,
    bestScoreInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.INV_TOT] = (prefs[Keys.INV_TOT] ?: 0) + 1
      val prevHigh = prefs[Keys.INV_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.INV_HIGH] = bestScoreInMatch
      if (isCoop) {
        if (winnerIsP1) prefs[Keys.INV_COOP] = (prefs[Keys.INV_COOP] ?: 0) + 1
      } else {
        if (winnerIsP1) prefs[Keys.INV_P1] = (prefs[Keys.INV_P1] ?: 0) + 1
        else when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.INV_CPU] = (prefs[Keys.INV_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.INV_P2] = (prefs[Keys.INV_P2] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveSnapMatchSettings(settings: SnapMatchSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SNAP_MODE] = settings.gameMode.name
      prefs[Keys.SNAP_VAR] = settings.variant.name
      prefs[Keys.SNAP_PAL] = settings.paletteId.name
      prefs[Keys.SNAP_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SNAP_TARGET] = settings.targetPoints
      prefs[Keys.SNAP_SOUND] = settings.soundEnabled
      prefs[Keys.SNAP_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSnapMatchResult(winnerIsP1: Boolean, gameMode: GameMode, fastestSnapMs: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SNAP_TOT] = (prefs[Keys.SNAP_TOT] ?: 0) + 1
      val prev = prefs[Keys.SNAP_FASTEST] ?: 0
      if (fastestSnapMs > 0 && (prev == 0 || fastestSnapMs < prev)) {
        prefs[Keys.SNAP_FASTEST] = fastestSnapMs
      }
      if (winnerIsP1) prefs[Keys.SNAP_P1] = (prefs[Keys.SNAP_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.SNAP_CPU] = (prefs[Keys.SNAP_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SNAP_P2] = (prefs[Keys.SNAP_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveWoodenMazeSettings(settings: WoodenMazeSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MAZE_MODE] = settings.gameMode.name
      prefs[Keys.MAZE_VAR] = settings.variant.name
      prefs[Keys.MAZE_BOARD] = settings.boardId.name
      prefs[Keys.MAZE_PAL] = settings.paletteId.name
      prefs[Keys.MAZE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.MAZE_ROUNDS] = settings.targetRounds
      prefs[Keys.MAZE_SOUND] = settings.soundEnabled
      prefs[Keys.MAZE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordWoodenMazeResult(
    isCoop: Boolean,
    winnerIsP1: Boolean,
    gameMode: GameMode,
    coopClearsInMatch: Int,
    dropsInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MAZE_TOT] = (prefs[Keys.MAZE_TOT] ?: 0) + 1
      prefs[Keys.MAZE_DROPS] = (prefs[Keys.MAZE_DROPS] ?: 0) + dropsInMatch
      if (isCoop) {
        prefs[Keys.MAZE_COOP] = (prefs[Keys.MAZE_COOP] ?: 0) + coopClearsInMatch
      } else {
        if (winnerIsP1) prefs[Keys.MAZE_P1] = (prefs[Keys.MAZE_P1] ?: 0) + 1
        else when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.MAZE_CPU] = (prefs[Keys.MAZE_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.MAZE_P2] = (prefs[Keys.MAZE_P2] ?: 0) + 1
        }
      }
    }
  }

  suspend fun saveMotoCrossSettings(settings: MotoCrossSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MOTO_MODE] = settings.gameMode.name
      prefs[Keys.MOTO_VAR] = settings.variant.name
      prefs[Keys.MOTO_PAL] = settings.paletteId.name
      prefs[Keys.MOTO_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.MOTO_LAPS] = settings.targetLaps
      prefs[Keys.MOTO_SOUND] = settings.soundEnabled
      prefs[Keys.MOTO_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordMotoCrossResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    raceTenthsSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MOTO_TOT] = (prefs[Keys.MOTO_TOT] ?: 0) + 1
      val prevBest = prefs[Keys.MOTO_BEST] ?: 0
      if (raceTenthsSec > 0 && (prevBest == 0 || raceTenthsSec < prevBest)) {
        prefs[Keys.MOTO_BEST] = raceTenthsSec
      }
      if (winnerIsP1) prefs[Keys.MOTO_P1] = (prefs[Keys.MOTO_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.MOTO_CPU] = (prefs[Keys.MOTO_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.MOTO_P2] = (prefs[Keys.MOTO_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveFoosKickSettings(settings: FoosKickSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FOOS_MODE] = settings.gameMode.name
      prefs[Keys.FOOS_VAR] = settings.variant.name
      prefs[Keys.FOOS_PAL] = settings.paletteId.name
      prefs[Keys.FOOS_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.FOOS_BALLS] = settings.ballCount
      prefs[Keys.FOOS_TARGET] = settings.targetScore
      prefs[Keys.FOOS_SOUND] = settings.soundEnabled
      prefs[Keys.FOOS_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFoosKickResult(winnerIsP1: Boolean, gameMode: GameMode, kicksWonInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FOOS_TOT] = (prefs[Keys.FOOS_TOT] ?: 0) + 1
      prefs[Keys.FOOS_KICKS] = (prefs[Keys.FOOS_KICKS] ?: 0) + kicksWonInMatch
      if (winnerIsP1) prefs[Keys.FOOS_P1] = (prefs[Keys.FOOS_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.FOOS_CPU] = (prefs[Keys.FOOS_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.FOOS_P2] = (prefs[Keys.FOOS_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveMinesweeperSettings(settings: MinesweeperSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MINE_MODE] = settings.gameMode.name
      prefs[Keys.MINE_VAR] = settings.variant.name
      prefs[Keys.MINE_SIZE] = settings.gridSize.name
      prefs[Keys.MINE_PAL] = settings.paletteId.name
      prefs[Keys.MINE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.MINE_ROUNDS] = settings.targetRounds
      prefs[Keys.MINE_SOUND] = settings.soundEnabled
      prefs[Keys.MINE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordMinesweeperResult(winnerIsP1: Boolean, gameMode: GameMode, boardsClearedInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MINE_TOT] = (prefs[Keys.MINE_TOT] ?: 0) + 1
      prefs[Keys.MINE_CLEARED] = (prefs[Keys.MINE_CLEARED] ?: 0) + boardsClearedInMatch
      if (winnerIsP1) prefs[Keys.MINE_P1] = (prefs[Keys.MINE_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.MINE_CPU] = (prefs[Keys.MINE_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.MINE_P2] = (prefs[Keys.MINE_P2] ?: 0) + 1
      }
    }
  }

  suspend fun saveGallerySettings(settings: GallerySettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GAL_MODE] = settings.gameMode.name
      prefs[Keys.GAL_RULE] = settings.winRule.name
      prefs[Keys.GAL_VAR] = settings.variant.name
      prefs[Keys.GAL_PAL] = settings.paletteId.name
      prefs[Keys.GAL_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.GAL_TIME] = settings.roundTimeSec
      prefs[Keys.GAL_SHOTS] = settings.maxShots
      prefs[Keys.GAL_SOUND] = settings.soundEnabled
      prefs[Keys.GAL_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordGalleryResult(winnerIsP1: Boolean, gameMode: GameMode, bestScoreInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GAL_TOT] = (prefs[Keys.GAL_TOT] ?: 0) + 1
      val prevHigh = prefs[Keys.GAL_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.GAL_HIGH] = bestScoreInMatch
      if (winnerIsP1) prefs[Keys.GAL_P1] = (prefs[Keys.GAL_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.GAL_CPU] = (prefs[Keys.GAL_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.GAL_P2] = (prefs[Keys.GAL_P2] ?: 0) + 1
      }
    }
  }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
    if (raw == null) return default
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
  }
}
