package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ArcadeGame
import com.example.model.ArenaTheme
import com.example.model.BalloonArcherySettings
import com.example.model.BalloonArcheryStats
import com.example.model.BalloonMultiplayerMode
import com.example.model.BalloonPaletteId
import com.example.model.BalloonPlayerSetup
import com.example.model.BalloonRoundDuration
import com.example.model.PongMode
import com.example.model.PongPaletteId
import com.example.model.PongSettings
import com.example.model.PongStats
import com.example.model.PongTargetScore
import com.example.model.BaseDefenseMapId
import com.example.model.BaseDefensePaletteId
import com.example.model.BaseDefenseSettings
import com.example.model.BaseDefenseStats
import com.example.model.BistroPaletteId
import com.example.model.BistroSettings
import com.example.model.BistroStats
import com.example.model.BistroVariant
import com.example.model.BoardGameSettings
import com.example.model.BoardGameStats
import com.example.model.BoardPaletteId
import com.example.model.CombatMapId
import com.example.model.CombatPaletteId
import com.example.model.CombatSettings
import com.example.model.CombatStats
import com.example.model.ColorArtTemplate
import com.example.model.ColorNumberPaletteId
import com.example.model.ColorNumberSettings
import com.example.model.ColorNumberStats
import com.example.model.ColorNumberVariant
import com.example.model.CornholeControlMode
import com.example.model.CornholePaletteId
import com.example.model.CornholeSettings
import com.example.model.CornholeStats
import com.example.model.CornholeVariant
import com.example.model.CpuDifficulty
import com.example.model.DerbyPaletteId
import com.example.model.DerbySettings
import com.example.model.DerbyStats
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
import com.example.model.FroggerPaletteId
import com.example.model.FroggerSettings
import com.example.model.FroggerStats
import com.example.model.FroggerVariant
import com.example.model.FruitSlicePaletteId
import com.example.model.FruitSliceSettings
import com.example.model.FruitSliceStats
import com.example.model.FruitSliceVariant
import com.example.model.FruitSliceWinRule
import com.example.model.GalleryControlMode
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
import com.example.model.HarvestPaletteId
import com.example.model.HarvestSettings
import com.example.model.HarvestStats
import com.example.model.HarvestVariant
import com.example.model.HoldSteadyPaletteId
import com.example.model.HoldSteadySettings
import com.example.model.HoldSteadyStats
import com.example.model.HoldSteadyVariant
import com.example.model.InvadersModeVariant
import com.example.model.InvadersPaletteId
import com.example.model.InvadersSettings
import com.example.model.InvadersStats
import com.example.model.ZipperPaletteId
import com.example.model.ZipperSettings
import com.example.model.ZipperStats
import com.example.model.ZipperVariant
import com.example.model.LifetimeStats
import com.example.model.MatchSettings
import com.example.model.MemoryGridTier
import com.example.model.MemoryMatchSettings
import com.example.model.MemoryMatchStats
import com.example.model.MemoryMatchVariant
import com.example.model.MemoryPaletteId
import com.example.model.MemoryTurnMode
import com.example.model.MiniGolfCoursePack
import com.example.model.MiniGolfPaletteId
import com.example.model.MiniGolfScoringRule
import com.example.model.MiniGolfSettings
import com.example.model.MiniGolfStats
import com.example.model.GolfTurnMode
import com.example.model.BowlingFrameCount
import com.example.model.BowlingPaletteId
import com.example.model.BowlingSettings
import com.example.model.BowlingStats
import com.example.model.BowlingTurnMode
import com.example.model.BowlingVariant
import com.example.model.MinesweeperGridSize
import com.example.model.MinesweeperPaletteId
import com.example.model.MinesweeperSettings
import com.example.model.MinesweeperStats
import com.example.model.MinesweeperVariant
import com.example.model.MirrorGridSize
import com.example.model.MirrorLaserPaletteId
import com.example.model.MirrorLaserSettings
import com.example.model.MirrorLaserStats
import com.example.model.MirrorLaserVariant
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
import com.example.model.SlideGridSize
import com.example.model.SlidePuzzlePaletteId
import com.example.model.SlidePuzzleSettings
import com.example.model.SlidePuzzleStats
import com.example.model.SlidePuzzleVariant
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
import com.example.model.KingGuardPaletteId
import com.example.model.KingGuardSettings
import com.example.model.KingGuardStats
import com.example.model.KingGuardVariant
import com.example.model.FiveCardMontySettings
import com.example.model.FiveCardMontyStats
import com.example.model.MontyMatchFormat
import com.example.model.MontyPaletteId
import com.example.model.MontySpeedTier
import com.example.model.MontyTurnMode
import com.example.model.MontyVariant
import com.example.model.BossArenaVariant
import com.example.model.BossBarragePaletteId
import com.example.model.BossBarrageSettings
import com.example.model.BossBarrageStats
import com.example.model.BossFightSpeed
import com.example.model.FloorDropPaletteId
import com.example.model.FloorDropSettings
import com.example.model.FloorDropStats
import com.example.model.FloorDropVariant
import com.example.model.FloorGridSize
import com.example.model.GuitarChartDifficulty
import com.example.model.GuitarDuelPaletteId
import com.example.model.GuitarDuelSettings
import com.example.model.GuitarDuelStats
import com.example.model.GuitarTrackId
import com.example.model.GateRushCourseLength
import com.example.model.SkeeballFormat
import com.example.model.SkeeballPaletteId
import com.example.model.SkeeballSettings
import com.example.model.SkeeballStats
import com.example.model.SkeeballVariant
import com.example.model.LawnMowerPaletteId
import com.example.model.LawnMowerSettings
import com.example.model.LawnMowerStats
import com.example.model.LawnMowerVariant
import com.example.model.LawnYardLayout
import com.example.model.ChessPaletteId
import com.example.model.ChessSettings
import com.example.model.ChessStats
import com.example.model.ChessTimeControl
import com.example.model.ChessTurnView
import com.example.model.GateRushPaletteId
import com.example.model.GateRushSettings
import com.example.model.GateRushStats
import com.example.model.GateRushVariant
import com.example.model.JumpRopePaletteId
import com.example.model.JumpRopeSettings
import com.example.model.JumpRopeStats
import com.example.model.JumpRopeTempo
import com.example.model.JumpRopeVariant
import com.example.model.EggHuntCount
import com.example.model.EggHuntPaletteId
import com.example.model.EggHuntSettings
import com.example.model.EggHuntStats
import com.example.model.EggHuntVariant
import com.example.model.FlappyCoopGoal
import com.example.model.FlappyPaletteId
import com.example.model.FlappySettings
import com.example.model.FlappySpeedTier
import com.example.model.FlappyStats
import com.example.model.FlappyVariant
import com.example.model.CraftBenchSettings
import com.example.model.CraftBenchStats
import com.example.model.CraftHintMode
import com.example.model.CraftOrderCount
import com.example.model.CraftPaletteId
import com.example.model.ArcadeHoopsSettings
import com.example.model.ArcadeHoopsStats
import com.example.model.HoopsPaletteId
import com.example.model.HoopsSpeedTier
import com.example.model.HoopsTimerOption
import com.example.model.HoopsVariant
import com.example.model.CoinPusherCardGoal
import com.example.model.CoinPusherDuration
import com.example.model.CoinPusherPaletteId
import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherStats
import com.example.model.CoinPusherVariant
import com.example.model.WhackCoopGoal
import com.example.model.WhackMoleSettings
import com.example.model.WhackMoleStats
import com.example.model.WhackPaletteId
import com.example.model.WhackSpeedTier
import com.example.model.WhackTimerOption
import com.example.model.WhackVariant
import com.example.model.HangmanCategory
import com.example.model.HangmanPaletteId
import com.example.model.HangmanPlayStyle
import com.example.model.HangmanSettings
import com.example.model.HangmanStats
import com.example.model.HangmanWordSource
import com.example.model.WheelFortuneSettings
import com.example.model.WheelFortuneStats
import com.example.model.WheelPaletteId
import com.example.model.WheelPuzzleCategory
import com.example.model.AsteroidsPaletteId
import com.example.model.AsteroidsSettings
import com.example.model.AsteroidsStats
import com.example.model.AsteroidsTargetScore
import com.example.model.AsteroidsVariant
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
    val SAND_SEARCH_QUERY = stringPreferencesKey("sand_search_query")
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
    val PLUMB_ART = stringPreferencesKey("plumb_art")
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
    val GAL_CTRL = stringPreferencesKey("gal_ctrl")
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

    // Zipper Blitz
    val ZIP_MODE = stringPreferencesKey("zip_mode")
    val ZIP_VAR = stringPreferencesKey("zip_var")
    val ZIP_PAL = stringPreferencesKey("zip_pal")
    val ZIP_DIFF = stringPreferencesKey("zip_diff")
    val ZIP_TIME = intPreferencesKey("zip_time")
    val ZIP_SOUND = booleanPreferencesKey("zip_sound")
    val ZIP_HAPTICS = booleanPreferencesKey("zip_haptics")
    val ZIP_P1 = intPreferencesKey("zip_p1")
    val ZIP_P2 = intPreferencesKey("zip_p2")
    val ZIP_CPU = intPreferencesKey("zip_cpu")
    val ZIP_TOT = intPreferencesKey("zip_tot")
    val ZIP_UNZIPPED = intPreferencesKey("zip_unzipped")

    // Fruit Slice Duel
    val FRUIT_MODE = stringPreferencesKey("fruit_mode")
    val FRUIT_VAR = stringPreferencesKey("fruit_var")
    val FRUIT_RULE = stringPreferencesKey("fruit_rule")
    val FRUIT_PAL = stringPreferencesKey("fruit_pal")
    val FRUIT_DIFF = stringPreferencesKey("fruit_diff")
    val FRUIT_TIME = intPreferencesKey("fruit_time")
    val FRUIT_SOUND = booleanPreferencesKey("fruit_sound")
    val FRUIT_HAPTICS = booleanPreferencesKey("fruit_haptics")
    val FRUIT_P1 = intPreferencesKey("fruit_p1")
    val FRUIT_P2 = intPreferencesKey("fruit_p2")
    val FRUIT_CPU = intPreferencesKey("fruit_cpu")
    val FRUIT_TOT = intPreferencesKey("fruit_tot")
    val FRUIT_HIGH = intPreferencesKey("fruit_high")

    // Derby Logic
    val DERBY_MODE = stringPreferencesKey("derby_mode")
    val DERBY_PAL = stringPreferencesKey("derby_pal")
    val DERBY_DIFF = stringPreferencesKey("derby_diff")
    val DERBY_STUDY = intPreferencesKey("derby_study")
    val DERBY_BET = intPreferencesKey("derby_bet")
    val DERBY_RACES = intPreferencesKey("derby_races")
    val DERBY_SOUND = booleanPreferencesKey("derby_sound")
    val DERBY_HAPTICS = booleanPreferencesKey("derby_haptics")
    val DERBY_P1 = intPreferencesKey("derby_p1")
    val DERBY_P2 = intPreferencesKey("derby_p2")
    val DERBY_CPU = intPreferencesKey("derby_cpu")
    val DERBY_TOT = intPreferencesKey("derby_tot")
    val DERBY_BEST = intPreferencesKey("derby_best")

    // Hop Rivals (Frogger Duel)
    val FROG_MODE = stringPreferencesKey("frog_mode")
    val FROG_VAR = stringPreferencesKey("frog_var")
    val FROG_PAL = stringPreferencesKey("frog_pal")
    val FROG_DIFF = stringPreferencesKey("frog_diff")
    val FROG_TARGET = intPreferencesKey("frog_target")
    val FROG_SOUND = booleanPreferencesKey("frog_sound")
    val FROG_HAPTICS = booleanPreferencesKey("frog_haptics")
    val FROG_P1 = intPreferencesKey("frog_p1")
    val FROG_P2 = intPreferencesKey("frog_p2")
    val FROG_CPU = intPreferencesKey("frog_cpu")
    val FROG_TOT = intPreferencesKey("frog_tot")
    val FROG_CROSS = intPreferencesKey("frog_cross")

    // Bistro Co-Op Kitchen
    val BISTRO_MODE = stringPreferencesKey("bistro_mode")
    val BISTRO_VAR = stringPreferencesKey("bistro_var")
    val BISTRO_PAL = stringPreferencesKey("bistro_pal")
    val BISTRO_DIFF = stringPreferencesKey("bistro_diff")
    val BISTRO_TIME = intPreferencesKey("bistro_time")
    val BISTRO_ORDERS = intPreferencesKey("bistro_orders")
    val BISTRO_SOUND = booleanPreferencesKey("bistro_sound")
    val BISTRO_HAPTICS = booleanPreferencesKey("bistro_haptics")
    val BISTRO_CLEARED = intPreferencesKey("bistro_cleared")
    val BISTRO_SERVED = intPreferencesKey("bistro_served")
    val BISTRO_HIGH = intPreferencesKey("bistro_high")
    val BISTRO_TOT = intPreferencesKey("bistro_tot")

    // Harvest Partners Co-Op Farm
    val HARV_MODE = stringPreferencesKey("harv_mode")
    val HARV_VAR = stringPreferencesKey("harv_var")
    val HARV_PAL = stringPreferencesKey("harv_pal")
    val HARV_DIFF = stringPreferencesKey("harv_diff")
    val HARV_TIME = intPreferencesKey("harv_time")
    val HARV_SOUND = booleanPreferencesKey("harv_sound")
    val HARV_HAPTICS = booleanPreferencesKey("harv_haptics")
    val HARV_QUOTAS = intPreferencesKey("harv_quotas")
    val HARV_CROPS = intPreferencesKey("harv_crops")
    val HARV_HIGH = intPreferencesKey("harv_high")
    val HARV_TOT = intPreferencesKey("harv_tot")

    // Tile Sprint (Competitive Sliding Puzzle)
    val SLIDE_MODE = stringPreferencesKey("slide_mode")
    val SLIDE_VAR = stringPreferencesKey("slide_var")
    val SLIDE_SIZE = stringPreferencesKey("slide_size")
    val SLIDE_PAL = stringPreferencesKey("slide_pal")
    val SLIDE_DIFF = stringPreferencesKey("slide_diff")
    val SLIDE_ROUNDS = intPreferencesKey("slide_rounds")
    val SLIDE_TIME = intPreferencesKey("slide_time")
    val SLIDE_SOUND = booleanPreferencesKey("slide_sound")
    val SLIDE_HAPTICS = booleanPreferencesKey("slide_haptics")
    val SLIDE_P1 = intPreferencesKey("slide_p1")
    val SLIDE_P2 = intPreferencesKey("slide_p2")
    val SLIDE_CPU = intPreferencesKey("slide_cpu")
    val SLIDE_TOT = intPreferencesKey("slide_tot")
    val SLIDE_SOLVED = intPreferencesKey("slide_solved")

    // Pixel Palette (Color By Number)
    val CBN_MODE = stringPreferencesKey("cbn_mode")
    val CBN_VAR = stringPreferencesKey("cbn_var")
    val CBN_TPL = stringPreferencesKey("cbn_tpl")
    val CBN_PAL = stringPreferencesKey("cbn_pal")
    val CBN_DIFF = stringPreferencesKey("cbn_diff")
    val CBN_TIME = intPreferencesKey("cbn_time")
    val CBN_SOUND = booleanPreferencesKey("cbn_sound")
    val CBN_HAPTICS = booleanPreferencesKey("cbn_haptics")
    val CBN_P1 = intPreferencesKey("cbn_p1")
    val CBN_P2 = intPreferencesKey("cbn_p2")
    val CBN_CPU = intPreferencesKey("cbn_cpu")
    val CBN_COOP = intPreferencesKey("cbn_coop")
    val CBN_TOT = intPreferencesKey("cbn_tot")
    val CBN_CELLS = intPreferencesKey("cbn_cells")

    // Prism Mirrors (Laser Optics Duel)
    val MIR_MODE = stringPreferencesKey("mir_mode")
    val MIR_VAR = stringPreferencesKey("mir_var")
    val MIR_SIZE = stringPreferencesKey("mir_size")
    val MIR_PAL = stringPreferencesKey("mir_pal")
    val MIR_DIFF = stringPreferencesKey("mir_diff")
    val MIR_ROUNDS = intPreferencesKey("mir_rounds")
    val MIR_TIME = intPreferencesKey("mir_time")
    val MIR_SOUND = booleanPreferencesKey("mir_sound")
    val MIR_HAPTICS = booleanPreferencesKey("mir_haptics")
    val MIR_P1 = intPreferencesKey("mir_p1")
    val MIR_P2 = intPreferencesKey("mir_p2")
    val MIR_CPU = intPreferencesKey("mir_cpu")
    val MIR_TOT = intPreferencesKey("mir_tot")
    val MIR_SOLVED = intPreferencesKey("mir_solved")

    // Putt Rivals (Mini Golf)
    val GOLF_MODE = stringPreferencesKey("golf_mode")
    val GOLF_TURN = stringPreferencesKey("golf_turn")
    val GOLF_PACK = stringPreferencesKey("golf_pack")
    val GOLF_RULE = stringPreferencesKey("golf_rule")
    val GOLF_PAL = stringPreferencesKey("golf_pal")
    val GOLF_DIFF = stringPreferencesKey("golf_diff")
    val GOLF_SOUND = booleanPreferencesKey("golf_sound")
    val GOLF_HAPTICS = booleanPreferencesKey("golf_haptics")
    val GOLF_P1 = intPreferencesKey("golf_p1")
    val GOLF_P2 = intPreferencesKey("golf_p2")
    val GOLF_CPU = intPreferencesKey("golf_cpu")
    val GOLF_TOT = intPreferencesKey("golf_tot")
    val GOLF_HIO = intPreferencesKey("golf_hio")

    // Strike Duel (Bowling)
    val BOWL_MODE = stringPreferencesKey("bowl_mode")
    val BOWL_TURN = stringPreferencesKey("bowl_turn")
    val BOWL_FRAMES = stringPreferencesKey("bowl_frames")
    val BOWL_VAR = stringPreferencesKey("bowl_var")
    val BOWL_PAL = stringPreferencesKey("bowl_pal")
    val BOWL_DIFF = stringPreferencesKey("bowl_diff")
    val BOWL_SOUND = booleanPreferencesKey("bowl_sound")
    val BOWL_HAPTICS = booleanPreferencesKey("bowl_haptics")
    val BOWL_P1 = intPreferencesKey("bowl_p1")
    val BOWL_P2 = intPreferencesKey("bowl_p2")
    val BOWL_CPU = intPreferencesKey("bowl_cpu")
    val BOWL_TOT = intPreferencesKey("bowl_tot")
    val BOWL_STRIKES = intPreferencesKey("bowl_strikes")
    val BOWL_HIGH = intPreferencesKey("bowl_high")

    // Flip Memory (Memory Match)
    val MEM_MODE = stringPreferencesKey("mem_mode")
    val MEM_TIER = stringPreferencesKey("mem_tier")
    val MEM_VAR = stringPreferencesKey("mem_var")
    val MEM_TURN = stringPreferencesKey("mem_turn")
    val MEM_PAL = stringPreferencesKey("mem_pal")
    val MEM_DIFF = stringPreferencesKey("mem_diff")
    val MEM_PEEK = booleanPreferencesKey("mem_peek")
    val MEM_SOUND = booleanPreferencesKey("mem_sound")
    val MEM_HAPTICS = booleanPreferencesKey("mem_haptics")
    val MEM_P1 = intPreferencesKey("mem_p1")
    val MEM_P2 = intPreferencesKey("mem_p2")
    val MEM_CPU = intPreferencesKey("mem_cpu")
    val MEM_TOT = intPreferencesKey("mem_tot")
    val MEM_PAIRS = intPreferencesKey("mem_pairs")

    // King's Vanguard (Co-op Castle Horde Defense)
    val KING_MODE = stringPreferencesKey("king_mode")
    val KING_VAR = stringPreferencesKey("king_var")
    val KING_PAL = stringPreferencesKey("king_pal")
    val KING_DIFF = stringPreferencesKey("king_diff")
    val KING_HP = intPreferencesKey("king_hp")
    val KING_SOUND = booleanPreferencesKey("king_sound")
    val KING_HAPTICS = booleanPreferencesKey("king_haptics")
    val KING_VICS = intPreferencesKey("king_vics")
    val KING_RUNS = intPreferencesKey("king_runs")
    val KING_KILLS = intPreferencesKey("king_kills")
    val KING_BEST_WAVE = intPreferencesKey("king_best_wave")

    // 5-Card Monty (Last One Standing Survival)
    val MONTY_MODE = stringPreferencesKey("monty_mode")
    val MONTY_FMT = stringPreferencesKey("monty_fmt")
    val MONTY_VAR = stringPreferencesKey("monty_var")
    val MONTY_SPD = stringPreferencesKey("monty_spd")
    val MONTY_TURN = stringPreferencesKey("monty_turn")
    val MONTY_PAL = stringPreferencesKey("monty_pal")
    val MONTY_LIVES = intPreferencesKey("monty_lives")
    val MONTY_DIFF = stringPreferencesKey("monty_diff")
    val MONTY_SOUND = booleanPreferencesKey("monty_sound")
    val MONTY_HAPTICS = booleanPreferencesKey("monty_haptics")
    val MONTY_P1 = intPreferencesKey("monty_p1")
    val MONTY_P2 = intPreferencesKey("monty_p2")
    val MONTY_CPU = intPreferencesKey("monty_cpu")
    val MONTY_TOT = intPreferencesKey("monty_tot")
    val MONTY_ELIMS = intPreferencesKey("monty_elims")

    // Boss Barrage (Competitive Boss Projectile Dodge)
    val BOSS_MODE = stringPreferencesKey("boss_mode")
    val BOSS_VAR = stringPreferencesKey("boss_var")
    val BOSS_SPD = stringPreferencesKey("boss_spd")
    val BOSS_PAL = stringPreferencesKey("boss_pal")
    val BOSS_LIVES = intPreferencesKey("boss_lives")
    val BOSS_DIFF = stringPreferencesKey("boss_diff")
    val BOSS_SOUND = booleanPreferencesKey("boss_sound")
    val BOSS_HAPTICS = booleanPreferencesKey("boss_haptics")
    val BOSS_P1 = intPreferencesKey("boss_p1")
    val BOSS_P2 = intPreferencesKey("boss_p2")
    val BOSS_CPU = intPreferencesKey("boss_cpu")
    val BOSS_TOT = intPreferencesKey("boss_tot")
    val BOSS_BEST_SEC = intPreferencesKey("boss_best_sec")

    // Trapfloor Run (Floor Drop Survival)
    val FLOOR_MODE = stringPreferencesKey("floor_mode")
    val FLOOR_VAR = stringPreferencesKey("floor_var")
    val FLOOR_SIZE = stringPreferencesKey("floor_size")
    val FLOOR_PAL = stringPreferencesKey("floor_pal")
    val FLOOR_LIVES = intPreferencesKey("floor_lives")
    val FLOOR_DIFF = stringPreferencesKey("floor_diff")
    val FLOOR_SOUND = booleanPreferencesKey("floor_sound")
    val FLOOR_HAPTICS = booleanPreferencesKey("floor_haptics")
    val FLOOR_P1 = intPreferencesKey("floor_p1")
    val FLOOR_P2 = intPreferencesKey("floor_p2")
    val FLOOR_CPU = intPreferencesKey("floor_cpu")
    val FLOOR_TOT = intPreferencesKey("floor_tot")
    val FLOOR_BEST_SEC = intPreferencesKey("floor_best_sec")

    // Fret Shredder (Guitar Rhythm Duel)
    val GUITAR_MODE = stringPreferencesKey("guitar_mode")
    val GUITAR_TRACK = stringPreferencesKey("guitar_track")
    val GUITAR_CHART = stringPreferencesKey("guitar_chart")
    val GUITAR_PAL = stringPreferencesKey("guitar_pal")
    val GUITAR_DIFF = stringPreferencesKey("guitar_diff")
    val GUITAR_SOUND = booleanPreferencesKey("guitar_sound")
    val GUITAR_HAPTICS = booleanPreferencesKey("guitar_haptics")
    val GUITAR_P1 = intPreferencesKey("guitar_p1")
    val GUITAR_P2 = intPreferencesKey("guitar_p2")
    val GUITAR_CPU = intPreferencesKey("guitar_cpu")
    val GUITAR_TOT = intPreferencesKey("guitar_tot")
    val GUITAR_HIGH = intPreferencesKey("guitar_high")
    val GUITAR_STREAK = intPreferencesKey("guitar_streak")

    // Crowd Rush 3D (Auto-Runner Gate & Boss Battle)
    val GATE_MODE = stringPreferencesKey("gate_mode")
    val GATE_VAR = stringPreferencesKey("gate_var")
    val GATE_LEN = stringPreferencesKey("gate_len")
    val GATE_PAL = stringPreferencesKey("gate_pal")
    val GATE_DIFF = stringPreferencesKey("gate_diff")
    val GATE_SOUND = booleanPreferencesKey("gate_sound")
    val GATE_HAPTICS = booleanPreferencesKey("gate_haptics")
    val GATE_P1 = intPreferencesKey("gate_p1")
    val GATE_P2 = intPreferencesKey("gate_p2")
    val GATE_CPU = intPreferencesKey("gate_cpu")
    val GATE_TOT = intPreferencesKey("gate_tot")
    val GATE_BEST_ARMY = intPreferencesKey("gate_best_army")

    // Rope Rivals (Competitive Jump Rope)
    val ROPE_MODE = stringPreferencesKey("rope_mode")
    val ROPE_VAR = stringPreferencesKey("rope_var")
    val ROPE_TEMPO = stringPreferencesKey("rope_tempo")
    val ROPE_PAL = stringPreferencesKey("rope_pal")
    val ROPE_LIVES = intPreferencesKey("rope_lives")
    val ROPE_DIFF = stringPreferencesKey("rope_diff")
    val ROPE_SOUND = booleanPreferencesKey("rope_sound")
    val ROPE_HAPTICS = booleanPreferencesKey("rope_haptics")
    val ROPE_P1 = intPreferencesKey("rope_p1")
    val ROPE_P2 = intPreferencesKey("rope_p2")
    val ROPE_CPU = intPreferencesKey("rope_cpu")
    val ROPE_TOT = intPreferencesKey("rope_tot")
    val ROPE_BEST_STREAK = intPreferencesKey("rope_best_streak")

    // Easter Egg Hunt
    val EGG_MODE = stringPreferencesKey("egg_mode")
    val EGG_VAR = stringPreferencesKey("egg_var")
    val EGG_COUNT = stringPreferencesKey("egg_count")
    val EGG_TIME = intPreferencesKey("egg_time")
    val EGG_PAL = stringPreferencesKey("egg_pal")
    val EGG_DIFF = stringPreferencesKey("egg_diff")
    val EGG_SOUND = booleanPreferencesKey("egg_sound")
    val EGG_HAPTICS = booleanPreferencesKey("egg_haptics")
    val EGG_P1 = intPreferencesKey("egg_p1")
    val EGG_P2 = intPreferencesKey("egg_p2")
    val EGG_CPU = intPreferencesKey("egg_cpu")
    val EGG_TOT = intPreferencesKey("egg_tot")
    val EGG_TOT_FOUND = intPreferencesKey("egg_tot_found")
    val EGG_BEST_HAUL = intPreferencesKey("egg_best_haul")

    // Boardwalk Skeeball
    val SKEE_MODE = stringPreferencesKey("skee_mode")
    val SKEE_VAR = stringPreferencesKey("skee_var")
    val SKEE_FMT = stringPreferencesKey("skee_fmt")
    val SKEE_PAL = stringPreferencesKey("skee_pal")
    val SKEE_DIFF = stringPreferencesKey("skee_diff")
    val SKEE_SOUND = booleanPreferencesKey("skee_sound")
    val SKEE_HAPTICS = booleanPreferencesKey("skee_haptics")
    val SKEE_P1 = intPreferencesKey("skee_p1")
    val SKEE_P2 = intPreferencesKey("skee_p2")
    val SKEE_CPU = intPreferencesKey("skee_cpu")
    val SKEE_TOT = intPreferencesKey("skee_tot")
    val SKEE_HIGH = intPreferencesKey("skee_high")
    val SKEE_HUNDREDS = intPreferencesKey("skee_hundreds")

    // Turf Mowers
    val MOW_MODE = stringPreferencesKey("mow_mode")
    val MOW_VAR = stringPreferencesKey("mow_var")
    val MOW_LAYOUT = stringPreferencesKey("mow_layout")
    val MOW_TIME = intPreferencesKey("mow_time")
    val MOW_PAL = stringPreferencesKey("mow_pal")
    val MOW_DIFF = stringPreferencesKey("mow_diff")
    val MOW_SOUND = booleanPreferencesKey("mow_sound")
    val MOW_HAPTICS = booleanPreferencesKey("mow_haptics")
    val MOW_P1 = intPreferencesKey("mow_p1")
    val MOW_P2 = intPreferencesKey("mow_p2")
    val MOW_CPU = intPreferencesKey("mow_cpu")
    val MOW_COOP_CLEARS = intPreferencesKey("mow_coop_clears")
    val MOW_TOT = intPreferencesKey("mow_tot")
    val MOW_BEST_COV = intPreferencesKey("mow_best_cov")

    // Classic Chess
    val CHESS_MODE = stringPreferencesKey("chess_mode")
    val CHESS_TC = stringPreferencesKey("chess_tc")
    val CHESS_VIEW = stringPreferencesKey("chess_view")
    val CHESS_PAL = stringPreferencesKey("chess_pal")
    val CHESS_DIFF = stringPreferencesKey("chess_diff")
    val CHESS_HINTS = booleanPreferencesKey("chess_hints")
    val CHESS_SOUND = booleanPreferencesKey("chess_sound")
    val CHESS_HAPTICS = booleanPreferencesKey("chess_haptics")
    val CHESS_P1 = intPreferencesKey("chess_p1")
    val CHESS_P2 = intPreferencesKey("chess_p2")
    val CHESS_CPU = intPreferencesKey("chess_cpu")
    val CHESS_DRAWS = intPreferencesKey("chess_draws")
    val CHESS_TOT = intPreferencesKey("chess_tot")
    val CHESS_MATES = intPreferencesKey("chess_mates")

    // Flap Rivals
    val FLAP_MODE = stringPreferencesKey("flap_mode")
    val FLAP_VAR = stringPreferencesKey("flap_var")
    val FLAP_SPD = stringPreferencesKey("flap_spd")
    val FLAP_GOAL = stringPreferencesKey("flap_goal")
    val FLAP_LIVES = intPreferencesKey("flap_lives")
    val FLAP_PAL = stringPreferencesKey("flap_pal")
    val FLAP_DIFF = stringPreferencesKey("flap_diff")
    val FLAP_SOUND = booleanPreferencesKey("flap_sound")
    val FLAP_HAPTICS = booleanPreferencesKey("flap_haptics")
    val FLAP_P1 = intPreferencesKey("flap_p1")
    val FLAP_P2 = intPreferencesKey("flap_p2")
    val FLAP_CPU = intPreferencesKey("flap_cpu")
    val FLAP_COOP_CLEARS = intPreferencesKey("flap_coop_clears")
    val FLAP_HIGH = intPreferencesKey("flap_high")
    val FLAP_BEST_COOP = intPreferencesKey("flap_best_coop")
    val FLAP_TOT = intPreferencesKey("flap_tot")

    // Craft Bench Duel
    val CRAFT_MODE = stringPreferencesKey("craft_mode")
    val CRAFT_HINT = stringPreferencesKey("craft_hint")
    val CRAFT_ORDERS = stringPreferencesKey("craft_orders")
    val CRAFT_PAL = stringPreferencesKey("craft_pal")
    val CRAFT_DIFF = stringPreferencesKey("craft_diff")
    val CRAFT_SOUND = booleanPreferencesKey("craft_sound")
    val CRAFT_HAPTICS = booleanPreferencesKey("craft_haptics")
    val CRAFT_P1 = intPreferencesKey("craft_p1")
    val CRAFT_P2 = intPreferencesKey("craft_p2")
    val CRAFT_CPU = intPreferencesKey("craft_cpu")
    val CRAFT_TOT = intPreferencesKey("craft_tot")
    val CRAFT_ITEMS = intPreferencesKey("craft_items")
    val CRAFT_FAST = intPreferencesKey("craft_fast")

    // Arcade Hoops
    val HOOPS_MODE = stringPreferencesKey("hoops_mode")
    val HOOPS_VAR = stringPreferencesKey("hoops_var")
    val HOOPS_TIME = stringPreferencesKey("hoops_time")
    val HOOPS_SPD = stringPreferencesKey("hoops_spd")
    val HOOPS_PAL = stringPreferencesKey("hoops_pal")
    val HOOPS_DIFF = stringPreferencesKey("hoops_diff")
    val HOOPS_SOUND = booleanPreferencesKey("hoops_sound")
    val HOOPS_HAPTICS = booleanPreferencesKey("hoops_haptics")
    val HOOPS_P1 = intPreferencesKey("hoops_p1")
    val HOOPS_P2 = intPreferencesKey("hoops_p2")
    val HOOPS_CPU = intPreferencesKey("hoops_cpu")
    val HOOPS_HIGH = intPreferencesKey("hoops_high")
    val HOOPS_SWISH = intPreferencesKey("hoops_swish")
    val HOOPS_TOT = intPreferencesKey("hoops_tot")

    // Coin Pusher 3D
    val PUSH_MODE = stringPreferencesKey("push_mode")
    val PUSH_VAR = stringPreferencesKey("push_var")
    val PUSH_DUR = stringPreferencesKey("push_dur")
    val PUSH_CARDS = stringPreferencesKey("push_cards")
    val PUSH_PAL = stringPreferencesKey("push_pal")
    val PUSH_DIFF = stringPreferencesKey("push_diff")
    val PUSH_SOUND = booleanPreferencesKey("push_sound")
    val PUSH_HAPTICS = booleanPreferencesKey("push_haptics")
    val PUSH_P1 = intPreferencesKey("push_p1")
    val PUSH_P2 = intPreferencesKey("push_p2")
    val PUSH_CPU = intPreferencesKey("push_cpu")
    val PUSH_HIGH = intPreferencesKey("push_high")
    val PUSH_TOWERS = intPreferencesKey("push_towers")
    val PUSH_SETS = intPreferencesKey("push_sets")
    val PUSH_TOT = intPreferencesKey("push_tot")

    // Whack Rivals
    val WHACK_MODE = stringPreferencesKey("whack_mode")
    val WHACK_VAR = stringPreferencesKey("whack_var")
    val WHACK_TIME = stringPreferencesKey("whack_time")
    val WHACK_GOAL = stringPreferencesKey("whack_goal")
    val WHACK_SPD = stringPreferencesKey("whack_spd")
    val WHACK_PAL = stringPreferencesKey("whack_pal")
    val WHACK_DIFF = stringPreferencesKey("whack_diff")
    val WHACK_SOUND = booleanPreferencesKey("whack_sound")
    val WHACK_HAPTICS = booleanPreferencesKey("whack_haptics")
    val WHACK_P1 = intPreferencesKey("whack_p1")
    val WHACK_P2 = intPreferencesKey("whack_p2")
    val WHACK_CPU = intPreferencesKey("whack_cpu")
    val WHACK_COOP = intPreferencesKey("whack_coop")
    val WHACK_HIGH = intPreferencesKey("whack_high")
    val WHACK_HITS = intPreferencesKey("whack_hits")
    val WHACK_TOT = intPreferencesKey("whack_tot")

    // Hangman Duel
    val HANG_SOURCE = stringPreferencesKey("hang_source")
    val HANG_STYLE = stringPreferencesKey("hang_style")
    val HANG_CAT = stringPreferencesKey("hang_cat")
    val HANG_ROUNDS = intPreferencesKey("hang_rounds")
    val HANG_HINTS = booleanPreferencesKey("hang_hints")
    val HANG_PAL = stringPreferencesKey("hang_pal")
    val HANG_SOUND = booleanPreferencesKey("hang_sound")
    val HANG_HAPTICS = booleanPreferencesKey("hang_haptics")
    val HANG_SOLVED = intPreferencesKey("hang_solved")
    val HANG_MISSED = intPreferencesKey("hang_missed")
    val HANG_HOST = intPreferencesKey("hang_host")
    val HANG_P1 = intPreferencesKey("hang_p1")
    val HANG_P2 = intPreferencesKey("hang_p2")
    val HANG_STREAK = intPreferencesKey("hang_streak")
    val HANG_TOT = intPreferencesKey("hang_tot")

    // Fortune Wheel (Wheel of Fortune)
    val WHEEL_MODE = stringPreferencesKey("wheel_mode")
    val WHEEL_CAT = stringPreferencesKey("wheel_cat")
    val WHEEL_ROUNDS = intPreferencesKey("wheel_rounds")
    val WHEEL_PAL = stringPreferencesKey("wheel_pal")
    val WHEEL_DIFF = stringPreferencesKey("wheel_diff")
    val WHEEL_SOUND = booleanPreferencesKey("wheel_sound")
    val WHEEL_HAPTICS = booleanPreferencesKey("wheel_haptics")
    val WHEEL_P1 = intPreferencesKey("wheel_p1")
    val WHEEL_P2 = intPreferencesKey("wheel_p2")
    val WHEEL_CPU = intPreferencesKey("wheel_cpu")
    val WHEEL_SOLVED = intPreferencesKey("wheel_solved")
    val WHEEL_HIGH = intPreferencesKey("wheel_high")
    val WHEEL_TOT = intPreferencesKey("wheel_tot")

    // Asteroid Rush
    val AST_MODE = stringPreferencesKey("ast_mode")
    val AST_VAR = stringPreferencesKey("ast_var")
    val AST_LIVES = intPreferencesKey("ast_lives")
    val AST_GOAL = stringPreferencesKey("ast_goal")
    val AST_PEN = intPreferencesKey("ast_pen")
    val AST_PAL = stringPreferencesKey("ast_pal")
    val AST_DIFF = stringPreferencesKey("ast_diff")
    val AST_SOUND = booleanPreferencesKey("ast_sound")
    val AST_HAPTICS = booleanPreferencesKey("ast_haptics")
    val AST_COOP_HIGH = intPreferencesKey("ast_coop_high")
    val AST_BEST_WAVE = intPreferencesKey("ast_best_wave")
    val AST_P1 = intPreferencesKey("ast_p1")
    val AST_P2 = intPreferencesKey("ast_p2")
    val AST_CPU = intPreferencesKey("ast_cpu")
    val AST_ROCKS = intPreferencesKey("ast_rocks")
    val AST_TOT = intPreferencesKey("ast_tot")

    // Balloon Bow (Archery)
    val BOW_MP = stringPreferencesKey("bow_mp")
    val BOW_SETUP = stringPreferencesKey("bow_setup")
    val BOW_DUR = stringPreferencesKey("bow_dur")
    val BOW_WIND = booleanPreferencesKey("bow_wind")
    val BOW_PAL = stringPreferencesKey("bow_pal")
    val BOW_DIFF = stringPreferencesKey("bow_diff")
    val BOW_SOUND = booleanPreferencesKey("bow_sound")
    val BOW_HAPTICS = booleanPreferencesKey("bow_haptics")
    val BOW_P1 = intPreferencesKey("bow_p1")
    val BOW_P2 = intPreferencesKey("bow_p2")
    val BOW_CPU = intPreferencesKey("bow_cpu")
    val BOW_TOT = intPreferencesKey("bow_tot")
    val BOW_HIGH = intPreferencesKey("bow_high")
    val BOW_POPPED = intPreferencesKey("bow_popped")
    val BOW_MULTI = intPreferencesKey("bow_multi")

    // Neon Pong
    val PONG_MODE = stringPreferencesKey("pong_mode")
    val PONG_TARGET = stringPreferencesKey("pong_target")
    val PONG_POWERUPS = booleanPreferencesKey("pong_powerups")
    val PONG_PAL = stringPreferencesKey("pong_pal")
    val PONG_DIFF = stringPreferencesKey("pong_diff")
    val PONG_SOUND = booleanPreferencesKey("pong_sound")
    val PONG_HAPTICS = booleanPreferencesKey("pong_haptics")
    val PONG_P1 = intPreferencesKey("pong_p1")
    val PONG_P2 = intPreferencesKey("pong_p2")
    val PONG_CPU = intPreferencesKey("pong_cpu")
    val PONG_TOT = intPreferencesKey("pong_tot")
    val PONG_RALLY = intPreferencesKey("pong_rally")
    val PONG_HIGH = intPreferencesKey("pong_high")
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
        searchQuery = prefs[Keys.SAND_SEARCH_QUERY] ?: "craft teddy bear art",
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
        artStyle = enumValueOrDefault(prefs[Keys.PLUMB_ART], com.example.model.PlumberArtStyle.PIXEL_16BIT),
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
        controlMode = enumValueOrDefault(prefs[Keys.GAL_CTRL], GalleryControlMode.TAP_AIM),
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

  val zipperSettingsFlow: Flow<ZipperSettings> =
    context.crossfireDataStore.data.map { prefs ->
      ZipperSettings(
        gameMode = enumValueOrDefault(prefs[Keys.ZIP_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.ZIP_VAR], ZipperVariant.SYNCHRONIZED_WAVES),
        paletteId = enumValueOrDefault(prefs[Keys.ZIP_PAL], ZipperPaletteId.DENIM_GOLD),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.ZIP_DIFF], CpuDifficulty.CHALLENGER),
        roundTimeSec = (prefs[Keys.ZIP_TIME] ?: 45).takeIf { it in listOf(30, 45, 60) } ?: 45,
        soundEnabled = prefs[Keys.ZIP_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.ZIP_HAPTICS] ?: true,
      )
    }

  val zipperStatsFlow: Flow<ZipperStats> =
    context.crossfireDataStore.data.map { prefs ->
      ZipperStats(
        p1Wins = prefs[Keys.ZIP_P1] ?: 0,
        p2Wins = prefs[Keys.ZIP_P2] ?: 0,
        cpuWins = prefs[Keys.ZIP_CPU] ?: 0,
        totalMatches = prefs[Keys.ZIP_TOT] ?: 0,
        totalUnzipped = prefs[Keys.ZIP_UNZIPPED] ?: 0,
      )
    }

  val fruitSliceSettingsFlow: Flow<FruitSliceSettings> =
    context.crossfireDataStore.data.map { prefs ->
      FruitSliceSettings(
        gameMode = enumValueOrDefault(prefs[Keys.FRUIT_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.FRUIT_VAR], FruitSliceVariant.SPLIT_DOJO),
        winRule = enumValueOrDefault(prefs[Keys.FRUIT_RULE], FruitSliceWinRule.TIMED_RUSH),
        paletteId = enumValueOrDefault(prefs[Keys.FRUIT_PAL], FruitSlicePaletteId.BAMBOO_DOJO),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.FRUIT_DIFF], CpuDifficulty.CHALLENGER),
        roundTimeSec = (prefs[Keys.FRUIT_TIME] ?: 45).takeIf { it in listOf(30, 45, 60) } ?: 45,
        soundEnabled = prefs[Keys.FRUIT_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.FRUIT_HAPTICS] ?: true,
      )
    }

  val fruitSliceStatsFlow: Flow<FruitSliceStats> =
    context.crossfireDataStore.data.map { prefs ->
      FruitSliceStats(
        p1Wins = prefs[Keys.FRUIT_P1] ?: 0,
        p2Wins = prefs[Keys.FRUIT_P2] ?: 0,
        cpuWins = prefs[Keys.FRUIT_CPU] ?: 0,
        totalMatches = prefs[Keys.FRUIT_TOT] ?: 0,
        highScore = prefs[Keys.FRUIT_HIGH] ?: 0,
      )
    }

  val derbySettingsFlow: Flow<DerbySettings> =
    context.crossfireDataStore.data.map { prefs ->
      DerbySettings(
        gameMode = enumValueOrDefault(prefs[Keys.DERBY_MODE], GameMode.ONE_PLAYER_CPU),
        paletteId = enumValueOrDefault(prefs[Keys.DERBY_PAL], DerbyPaletteId.CHURCHILL_TURF),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.DERBY_DIFF], CpuDifficulty.CHALLENGER),
        studyTimeSec = (prefs[Keys.DERBY_STUDY] ?: 15).takeIf { it in listOf(10, 15, 25) } ?: 15,
        betTimeSec = (prefs[Keys.DERBY_BET] ?: 12).takeIf { it in listOf(8, 12, 18) } ?: 12,
        targetRaces = (prefs[Keys.DERBY_RACES] ?: 3).takeIf { it in listOf(3, 5) } ?: 3,
        soundEnabled = prefs[Keys.DERBY_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.DERBY_HAPTICS] ?: true,
      )
    }

  val derbyStatsFlow: Flow<DerbyStats> =
    context.crossfireDataStore.data.map { prefs ->
      DerbyStats(
        p1Wins = prefs[Keys.DERBY_P1] ?: 0,
        p2Wins = prefs[Keys.DERBY_P2] ?: 0,
        cpuWins = prefs[Keys.DERBY_CPU] ?: 0,
        totalMatches = prefs[Keys.DERBY_TOT] ?: 0,
        bestBankroll = prefs[Keys.DERBY_BEST] ?: 0,
      )
    }

  val froggerSettingsFlow: Flow<FroggerSettings> =
    context.crossfireDataStore.data.map { prefs ->
      FroggerSettings(
        gameMode = enumValueOrDefault(prefs[Keys.FROG_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.FROG_VAR], FroggerVariant.RIVER_AND_ROAD),
        paletteId = enumValueOrDefault(prefs[Keys.FROG_PAL], FroggerPaletteId.CLASSIC_POND),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.FROG_DIFF], CpuDifficulty.CHALLENGER),
        targetFrogs = (prefs[Keys.FROG_TARGET] ?: 3).takeIf { it in listOf(3, 5) } ?: 3,
        soundEnabled = prefs[Keys.FROG_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.FROG_HAPTICS] ?: true,
      )
    }

  val froggerStatsFlow: Flow<FroggerStats> =
    context.crossfireDataStore.data.map { prefs ->
      FroggerStats(
        p1Wins = prefs[Keys.FROG_P1] ?: 0,
        p2Wins = prefs[Keys.FROG_P2] ?: 0,
        cpuWins = prefs[Keys.FROG_CPU] ?: 0,
        totalMatches = prefs[Keys.FROG_TOT] ?: 0,
        totalCrossings = prefs[Keys.FROG_CROSS] ?: 0,
      )
    }

  val bistroSettingsFlow: Flow<BistroSettings> =
    context.crossfireDataStore.data.map { prefs ->
      BistroSettings(
        gameMode = enumValueOrDefault(prefs[Keys.BISTRO_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.BISTRO_VAR], BistroVariant.DINNER_RUSH),
        paletteId = enumValueOrDefault(prefs[Keys.BISTRO_PAL], BistroPaletteId.WARM_DINER),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.BISTRO_DIFF], CpuDifficulty.CHALLENGER),
        shiftTimeSec = (prefs[Keys.BISTRO_TIME] ?: 90).takeIf { it in listOf(60, 90, 120) } ?: 90,
        targetOrders = (prefs[Keys.BISTRO_ORDERS] ?: 8).takeIf { it in listOf(6, 8, 12) } ?: 8,
        soundEnabled = prefs[Keys.BISTRO_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.BISTRO_HAPTICS] ?: true,
      )
    }

  val bistroStatsFlow: Flow<BistroStats> =
    context.crossfireDataStore.data.map { prefs ->
      BistroStats(
        shiftsCleared = prefs[Keys.BISTRO_CLEARED] ?: 0,
        totalOrdersServed = prefs[Keys.BISTRO_SERVED] ?: 0,
        highScore = prefs[Keys.BISTRO_HIGH] ?: 0,
        totalMatches = prefs[Keys.BISTRO_TOT] ?: 0,
      )
    }

  val harvestSettingsFlow: Flow<HarvestSettings> =
    context.crossfireDataStore.data.map { prefs ->
      HarvestSettings(
        gameMode = enumValueOrDefault(prefs[Keys.HARV_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.HARV_VAR], HarvestVariant.SEASON_QUOTAS),
        paletteId = enumValueOrDefault(prefs[Keys.HARV_PAL], HarvestPaletteId.SUNNY_MEADOW),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.HARV_DIFF], CpuDifficulty.CHALLENGER),
        seasonTimeSec = (prefs[Keys.HARV_TIME] ?: 120).takeIf { it in listOf(90, 120, 150) } ?: 120,
        soundEnabled = prefs[Keys.HARV_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.HARV_HAPTICS] ?: true,
      )
    }

  val harvestStatsFlow: Flow<HarvestStats> =
    context.crossfireDataStore.data.map { prefs ->
      HarvestStats(
        quotasCleared = prefs[Keys.HARV_QUOTAS] ?: 0,
        totalCropsHarvested = prefs[Keys.HARV_CROPS] ?: 0,
        highScore = prefs[Keys.HARV_HIGH] ?: 0,
        totalMatches = prefs[Keys.HARV_TOT] ?: 0,
      )
    }

  val slidePuzzleSettingsFlow: Flow<SlidePuzzleSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SlidePuzzleSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SLIDE_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.SLIDE_VAR], SlidePuzzleVariant.SPEED_SOLVE),
        gridSize = enumValueOrDefault(prefs[Keys.SLIDE_SIZE], SlideGridSize.MINI_3X3),
        paletteId = enumValueOrDefault(prefs[Keys.SLIDE_PAL], SlidePuzzlePaletteId.WOODEN_NOOK),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SLIDE_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.SLIDE_ROUNDS] ?: 3).takeIf { it in listOf(1, 3) } ?: 3,
        rushTimeSec = (prefs[Keys.SLIDE_TIME] ?: 90).takeIf { it in listOf(60, 90, 120) } ?: 90,
        soundEnabled = prefs[Keys.SLIDE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SLIDE_HAPTICS] ?: true,
      )
    }

  val slidePuzzleStatsFlow: Flow<SlidePuzzleStats> =
    context.crossfireDataStore.data.map { prefs ->
      SlidePuzzleStats(
        p1Wins = prefs[Keys.SLIDE_P1] ?: 0,
        p2Wins = prefs[Keys.SLIDE_P2] ?: 0,
        cpuWins = prefs[Keys.SLIDE_CPU] ?: 0,
        totalMatches = prefs[Keys.SLIDE_TOT] ?: 0,
        totalPuzzlesSolved = prefs[Keys.SLIDE_SOLVED] ?: 0,
      )
    }

  val colorNumberSettingsFlow: Flow<ColorNumberSettings> =
    context.crossfireDataStore.data.map { prefs ->
      ColorNumberSettings(
        gameMode = enumValueOrDefault(prefs[Keys.CBN_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.CBN_VAR], ColorNumberVariant.COMPETITIVE_RACE),
        template = enumValueOrDefault(prefs[Keys.CBN_TPL], ColorArtTemplate.SAILBOAT),
        paletteId = enumValueOrDefault(prefs[Keys.CBN_PAL], ColorNumberPaletteId.STUDIO_CANVAS),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.CBN_DIFF], CpuDifficulty.CHALLENGER),
        coOpTimeSec = (prefs[Keys.CBN_TIME] ?: 75).takeIf { it in listOf(60, 75, 90) } ?: 75,
        soundEnabled = prefs[Keys.CBN_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.CBN_HAPTICS] ?: true,
      )
    }

  val colorNumberStatsFlow: Flow<ColorNumberStats> =
    context.crossfireDataStore.data.map { prefs ->
      ColorNumberStats(
        p1Wins = prefs[Keys.CBN_P1] ?: 0,
        p2Wins = prefs[Keys.CBN_P2] ?: 0,
        cpuWins = prefs[Keys.CBN_CPU] ?: 0,
        coOpClears = prefs[Keys.CBN_COOP] ?: 0,
        totalMatches = prefs[Keys.CBN_TOT] ?: 0,
        totalCellsPainted = prefs[Keys.CBN_CELLS] ?: 0,
      )
    }

  val mirrorLaserSettingsFlow: Flow<MirrorLaserSettings> =
    context.crossfireDataStore.data.map { prefs ->
      MirrorLaserSettings(
        gameMode = enumValueOrDefault(prefs[Keys.MIR_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.MIR_VAR], MirrorLaserVariant.OPTIC_SPRINT),
        gridSize = enumValueOrDefault(prefs[Keys.MIR_SIZE], MirrorGridSize.LAB_5X5),
        paletteId = enumValueOrDefault(prefs[Keys.MIR_PAL], MirrorLaserPaletteId.NEON_OPTICS),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.MIR_DIFF], CpuDifficulty.CHALLENGER),
        targetRounds = (prefs[Keys.MIR_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        rushTimeSec = (prefs[Keys.MIR_TIME] ?: 75).takeIf { it in listOf(60, 75, 90) } ?: 75,
        soundEnabled = prefs[Keys.MIR_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.MIR_HAPTICS] ?: true,
      )
    }

  val mirrorLaserStatsFlow: Flow<MirrorLaserStats> =
    context.crossfireDataStore.data.map { prefs ->
      MirrorLaserStats(
        p1Wins = prefs[Keys.MIR_P1] ?: 0,
        p2Wins = prefs[Keys.MIR_P2] ?: 0,
        cpuWins = prefs[Keys.MIR_CPU] ?: 0,
        totalMatches = prefs[Keys.MIR_TOT] ?: 0,
        totalBeamsSolved = prefs[Keys.MIR_SOLVED] ?: 0,
      )
    }

  val miniGolfSettingsFlow: Flow<MiniGolfSettings> =
    context.crossfireDataStore.data.map { prefs ->
      MiniGolfSettings(
        gameMode = enumValueOrDefault(prefs[Keys.GOLF_MODE], GameMode.TWO_PLAYER_LOCAL),
        turnMode = enumValueOrDefault(prefs[Keys.GOLF_TURN], GolfTurnMode.ROTATE_TO_FACE),
        coursePack = enumValueOrDefault(prefs[Keys.GOLF_PACK], MiniGolfCoursePack.CLASSIC_6),
        scoringRule = enumValueOrDefault(prefs[Keys.GOLF_RULE], MiniGolfScoringRule.STROKE_PLAY),
        paletteId = enumValueOrDefault(prefs[Keys.GOLF_PAL], MiniGolfPaletteId.AUGUSTA_GARDEN),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.GOLF_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.GOLF_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.GOLF_HAPTICS] ?: true,
      )
    }

  val miniGolfStatsFlow: Flow<MiniGolfStats> =
    context.crossfireDataStore.data.map { prefs ->
      MiniGolfStats(
        p1Wins = prefs[Keys.GOLF_P1] ?: 0,
        p2Wins = prefs[Keys.GOLF_P2] ?: 0,
        cpuWins = prefs[Keys.GOLF_CPU] ?: 0,
        totalMatches = prefs[Keys.GOLF_TOT] ?: 0,
        holesInOne = prefs[Keys.GOLF_HIO] ?: 0,
      )
    }

  val bowlingSettingsFlow: Flow<BowlingSettings> =
    context.crossfireDataStore.data.map { prefs ->
      BowlingSettings(
        gameMode = enumValueOrDefault(prefs[Keys.BOWL_MODE], GameMode.TWO_PLAYER_LOCAL),
        turnMode = enumValueOrDefault(prefs[Keys.BOWL_TURN], BowlingTurnMode.ROTATE_TO_FACE),
        frameCount = enumValueOrDefault(prefs[Keys.BOWL_FRAMES], BowlingFrameCount.HALF_5),
        variant = enumValueOrDefault(prefs[Keys.BOWL_VAR], BowlingVariant.CLASSIC_TEN_PIN),
        paletteId = enumValueOrDefault(prefs[Keys.BOWL_PAL], BowlingPaletteId.COSMIC_LANES),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.BOWL_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.BOWL_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.BOWL_HAPTICS] ?: true,
      )
    }

  val bowlingStatsFlow: Flow<BowlingStats> =
    context.crossfireDataStore.data.map { prefs ->
      BowlingStats(
        p1Wins = prefs[Keys.BOWL_P1] ?: 0,
        p2Wins = prefs[Keys.BOWL_P2] ?: 0,
        cpuWins = prefs[Keys.BOWL_CPU] ?: 0,
        totalMatches = prefs[Keys.BOWL_TOT] ?: 0,
        totalStrikes = prefs[Keys.BOWL_STRIKES] ?: 0,
        highScore = prefs[Keys.BOWL_HIGH] ?: 0,
      )
    }

  val memoryMatchSettingsFlow: Flow<MemoryMatchSettings> =
    context.crossfireDataStore.data.map { prefs ->
      MemoryMatchSettings(
        gameMode = enumValueOrDefault(prefs[Keys.MEM_MODE], GameMode.ONE_PLAYER_CPU),
        gridTier = enumValueOrDefault(prefs[Keys.MEM_TIER], MemoryGridTier.CLASSIC_4X4),
        variant = enumValueOrDefault(prefs[Keys.MEM_VAR], MemoryMatchVariant.CLASSIC_PAIRS),
        turnMode = enumValueOrDefault(prefs[Keys.MEM_TURN], MemoryTurnMode.PASS_AND_PLAY),
        paletteId = enumValueOrDefault(prefs[Keys.MEM_PAL], MemoryPaletteId.STORYBOOK_WOOD),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.MEM_DIFF], CpuDifficulty.CHALLENGER),
        openingPeek = prefs[Keys.MEM_PEEK] ?: false,
        soundEnabled = prefs[Keys.MEM_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.MEM_HAPTICS] ?: true,
      )
    }

  val memoryMatchStatsFlow: Flow<MemoryMatchStats> =
    context.crossfireDataStore.data.map { prefs ->
      MemoryMatchStats(
        p1Wins = prefs[Keys.MEM_P1] ?: 0,
        p2Wins = prefs[Keys.MEM_P2] ?: 0,
        cpuWins = prefs[Keys.MEM_CPU] ?: 0,
        totalMatches = prefs[Keys.MEM_TOT] ?: 0,
        totalPairsFound = prefs[Keys.MEM_PAIRS] ?: 0,
      )
    }

  val kingGuardSettingsFlow: Flow<KingGuardSettings> =
    context.crossfireDataStore.data.map { prefs ->
      KingGuardSettings(
        gameMode = enumValueOrDefault(prefs[Keys.KING_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.KING_VAR], KingGuardVariant.SIEGE_8_WAVES),
        paletteId = enumValueOrDefault(prefs[Keys.KING_PAL], KingGuardPaletteId.ROYAL_CITADEL),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.KING_DIFF], CpuDifficulty.CHALLENGER),
        kingMaxHp = (prefs[Keys.KING_HP] ?: 100).takeIf { it in listOf(75, 100, 150) } ?: 100,
        soundEnabled = prefs[Keys.KING_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.KING_HAPTICS] ?: true,
      )
    }

  val kingGuardStatsFlow: Flow<KingGuardStats> =
    context.crossfireDataStore.data.map { prefs ->
      KingGuardStats(
        victories = prefs[Keys.KING_VICS] ?: 0,
        totalRuns = prefs[Keys.KING_RUNS] ?: 0,
        totalKills = prefs[Keys.KING_KILLS] ?: 0,
        bestWave = prefs[Keys.KING_BEST_WAVE] ?: 0,
      )
    }

  val fiveCardMontySettingsFlow: Flow<FiveCardMontySettings> =
    context.crossfireDataStore.data.map { prefs ->
      FiveCardMontySettings(
        gameMode = enumValueOrDefault(prefs[Keys.MONTY_MODE], GameMode.ONE_PLAYER_CPU),
        matchFormat = enumValueOrDefault(prefs[Keys.MONTY_FMT], MontyMatchFormat.ELIMINATION_4),
        variant = enumValueOrDefault(prefs[Keys.MONTY_VAR], MontyVariant.DOUBLE_SKULL_2_TRAPS),
        speedTier = enumValueOrDefault(prefs[Keys.MONTY_SPD], MontySpeedTier.PRO),
        turnMode = enumValueOrDefault(prefs[Keys.MONTY_TURN], MontyTurnMode.PASS_AND_PLAY),
        paletteId = enumValueOrDefault(prefs[Keys.MONTY_PAL], MontyPaletteId.EMERALD_PARLOR),
        startingLives = (prefs[Keys.MONTY_LIVES] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        cpuDifficulty = enumValueOrDefault(prefs[Keys.MONTY_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.MONTY_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.MONTY_HAPTICS] ?: true,
      )
    }

  val fiveCardMontyStatsFlow: Flow<FiveCardMontyStats> =
    context.crossfireDataStore.data.map { prefs ->
      FiveCardMontyStats(
        p1Wins = prefs[Keys.MONTY_P1] ?: 0,
        p2Wins = prefs[Keys.MONTY_P2] ?: 0,
        cpuWins = prefs[Keys.MONTY_CPU] ?: 0,
        totalMatches = prefs[Keys.MONTY_TOT] ?: 0,
        totalEliminations = prefs[Keys.MONTY_ELIMS] ?: 0,
      )
    }

  val bossBarrageSettingsFlow: Flow<BossBarrageSettings> =
    context.crossfireDataStore.data.map { prefs ->
      BossBarrageSettings(
        gameMode = enumValueOrDefault(prefs[Keys.BOSS_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.BOSS_VAR], BossArenaVariant.CENTRAL_TITAN),
        speedTier = enumValueOrDefault(prefs[Keys.BOSS_SPD], BossFightSpeed.OVERDRIVE),
        paletteId = enumValueOrDefault(prefs[Keys.BOSS_PAL], BossBarragePaletteId.CYBER_CITADEL),
        startingLives = (prefs[Keys.BOSS_LIVES] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        cpuDifficulty = enumValueOrDefault(prefs[Keys.BOSS_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.BOSS_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.BOSS_HAPTICS] ?: true,
      )
    }

  val bossBarrageStatsFlow: Flow<BossBarrageStats> =
    context.crossfireDataStore.data.map { prefs ->
      BossBarrageStats(
        p1Wins = prefs[Keys.BOSS_P1] ?: 0,
        p2Wins = prefs[Keys.BOSS_P2] ?: 0,
        cpuWins = prefs[Keys.BOSS_CPU] ?: 0,
        totalMatches = prefs[Keys.BOSS_TOT] ?: 0,
        bestSurvivalSec = prefs[Keys.BOSS_BEST_SEC] ?: 0,
      )
    }

  val floorDropSettingsFlow: Flow<FloorDropSettings> =
    context.crossfireDataStore.data.map { prefs ->
      FloorDropSettings(
        gameMode = enumValueOrDefault(prefs[Keys.FLOOR_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.FLOOR_VAR], FloorDropVariant.RANDOM_QUAKE),
        gridSize = enumValueOrDefault(prefs[Keys.FLOOR_SIZE], FloorGridSize.GRID_6X6),
        paletteId = enumValueOrDefault(prefs[Keys.FLOOR_PAL], FloorDropPaletteId.TEMPLE_LAVA),
        startingLives = (prefs[Keys.FLOOR_LIVES] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        cpuDifficulty = enumValueOrDefault(prefs[Keys.FLOOR_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.FLOOR_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.FLOOR_HAPTICS] ?: true,
      )
    }

  val floorDropStatsFlow: Flow<FloorDropStats> =
    context.crossfireDataStore.data.map { prefs ->
      FloorDropStats(
        p1Wins = prefs[Keys.FLOOR_P1] ?: 0,
        p2Wins = prefs[Keys.FLOOR_P2] ?: 0,
        cpuWins = prefs[Keys.FLOOR_CPU] ?: 0,
        totalMatches = prefs[Keys.FLOOR_TOT] ?: 0,
        bestSurvivalSec = prefs[Keys.FLOOR_BEST_SEC] ?: 0,
      )
    }

  val guitarDuelSettingsFlow: Flow<GuitarDuelSettings> =
    context.crossfireDataStore.data.map { prefs ->
      GuitarDuelSettings(
        gameMode = enumValueOrDefault(prefs[Keys.GUITAR_MODE], GameMode.ONE_PLAYER_CPU),
        trackId = enumValueOrDefault(prefs[Keys.GUITAR_TRACK], GuitarTrackId.NEON_OVERDRIVE),
        chartDifficulty = enumValueOrDefault(prefs[Keys.GUITAR_CHART], GuitarChartDifficulty.ROCKER),
        paletteId = enumValueOrDefault(prefs[Keys.GUITAR_PAL], GuitarDuelPaletteId.ARENA_STAGE),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.GUITAR_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.GUITAR_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.GUITAR_HAPTICS] ?: true,
      )
    }

  val guitarDuelStatsFlow: Flow<GuitarDuelStats> =
    context.crossfireDataStore.data.map { prefs ->
      GuitarDuelStats(
        p1Wins = prefs[Keys.GUITAR_P1] ?: 0,
        p2Wins = prefs[Keys.GUITAR_P2] ?: 0,
        cpuWins = prefs[Keys.GUITAR_CPU] ?: 0,
        totalMatches = prefs[Keys.GUITAR_TOT] ?: 0,
        highScore = prefs[Keys.GUITAR_HIGH] ?: 0,
        bestStreak = prefs[Keys.GUITAR_STREAK] ?: 0,
      )
    }

  val gateRushSettingsFlow: Flow<GateRushSettings> =
    context.crossfireDataStore.data.map { prefs ->
      GateRushSettings(
        gameMode = enumValueOrDefault(prefs[Keys.GATE_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.GATE_VAR], GateRushVariant.STICK_AND_SQUAD),
        courseLength = enumValueOrDefault(prefs[Keys.GATE_LEN], GateRushCourseLength.STANDARD),
        paletteId = enumValueOrDefault(prefs[Keys.GATE_PAL], GateRushPaletteId.SKY_CITADEL),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.GATE_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.GATE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.GATE_HAPTICS] ?: true,
      )
    }

  val gateRushStatsFlow: Flow<GateRushStats> =
    context.crossfireDataStore.data.map { prefs ->
      GateRushStats(
        p1Wins = prefs[Keys.GATE_P1] ?: 0,
        p2Wins = prefs[Keys.GATE_P2] ?: 0,
        cpuWins = prefs[Keys.GATE_CPU] ?: 0,
        totalMatches = prefs[Keys.GATE_TOT] ?: 0,
        bestArmyCount = prefs[Keys.GATE_BEST_ARMY] ?: 0,
      )
    }

  val jumpRopeSettingsFlow: Flow<JumpRopeSettings> =
    context.crossfireDataStore.data.map { prefs ->
      JumpRopeSettings(
        gameMode = enumValueOrDefault(prefs[Keys.ROPE_MODE], GameMode.ONE_PLAYER_CPU),
        variant = enumValueOrDefault(prefs[Keys.ROPE_VAR], JumpRopeVariant.DOUBLE_DUTCH_TWIST),
        tempo = enumValueOrDefault(prefs[Keys.ROPE_TEMPO], JumpRopeTempo.ARCADE),
        paletteId = enumValueOrDefault(prefs[Keys.ROPE_PAL], JumpRopePaletteId.SCHOOLYARD_BLACKTOP),
        startingLives = (prefs[Keys.ROPE_LIVES] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        cpuDifficulty = enumValueOrDefault(prefs[Keys.ROPE_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.ROPE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.ROPE_HAPTICS] ?: true,
      )
    }

  val jumpRopeStatsFlow: Flow<JumpRopeStats> =
    context.crossfireDataStore.data.map { prefs ->
      JumpRopeStats(
        p1Wins = prefs[Keys.ROPE_P1] ?: 0,
        p2Wins = prefs[Keys.ROPE_P2] ?: 0,
        cpuWins = prefs[Keys.ROPE_CPU] ?: 0,
        totalMatches = prefs[Keys.ROPE_TOT] ?: 0,
        bestStreak = prefs[Keys.ROPE_BEST_STREAK] ?: 0,
      )
    }

  val eggHuntSettingsFlow: Flow<EggHuntSettings> =
    context.crossfireDataStore.data.map { prefs ->
      EggHuntSettings(
        gameMode = enumValueOrDefault(prefs[Keys.EGG_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.EGG_VAR], EggHuntVariant.CLASSIC_HUNT),
        eggCount = enumValueOrDefault(prefs[Keys.EGG_COUNT], EggHuntCount.STANDARD_21),
        timeLimitSec = (prefs[Keys.EGG_TIME] ?: 60).takeIf { it in listOf(45, 60, 90) } ?: 60,
        paletteId = enumValueOrDefault(prefs[Keys.EGG_PAL], EggHuntPaletteId.SPRING_MEADOW),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.EGG_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.EGG_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.EGG_HAPTICS] ?: true,
      )
    }

  val eggHuntStatsFlow: Flow<EggHuntStats> =
    context.crossfireDataStore.data.map { prefs ->
      EggHuntStats(
        p1Wins = prefs[Keys.EGG_P1] ?: 0,
        p2Wins = prefs[Keys.EGG_P2] ?: 0,
        cpuWins = prefs[Keys.EGG_CPU] ?: 0,
        totalMatches = prefs[Keys.EGG_TOT] ?: 0,
        totalEggsCollected = prefs[Keys.EGG_TOT_FOUND] ?: 0,
        bestSingleMatchEggs = prefs[Keys.EGG_BEST_HAUL] ?: 0,
      )
    }

  val skeeballSettingsFlow: Flow<SkeeballSettings> =
    context.crossfireDataStore.data.map { prefs ->
      SkeeballSettings(
        gameMode = enumValueOrDefault(prefs[Keys.SKEE_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.SKEE_VAR], SkeeballVariant.FULL_SCREEN_FLIP),
        format = enumValueOrDefault(prefs[Keys.SKEE_FMT], SkeeballFormat.CLASSIC_9),
        paletteId = enumValueOrDefault(prefs[Keys.SKEE_PAL], SkeeballPaletteId.BOARDWALK_CLASSIC),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.SKEE_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.SKEE_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.SKEE_HAPTICS] ?: true,
      )
    }

  val skeeballStatsFlow: Flow<SkeeballStats> =
    context.crossfireDataStore.data.map { prefs ->
      SkeeballStats(
        p1Wins = prefs[Keys.SKEE_P1] ?: 0,
        p2Wins = prefs[Keys.SKEE_P2] ?: 0,
        cpuWins = prefs[Keys.SKEE_CPU] ?: 0,
        totalMatches = prefs[Keys.SKEE_TOT] ?: 0,
        highScore = prefs[Keys.SKEE_HIGH] ?: 0,
        totalHundredPockets = prefs[Keys.SKEE_HUNDREDS] ?: 0,
      )
    }

  val lawnMowerSettingsFlow: Flow<LawnMowerSettings> =
    context.crossfireDataStore.data.map { prefs ->
      LawnMowerSettings(
        gameMode = enumValueOrDefault(prefs[Keys.MOW_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.MOW_VAR], LawnMowerVariant.COMPETITIVE_TURF),
        layout = enumValueOrDefault(prefs[Keys.MOW_LAYOUT], LawnYardLayout.SUBURBAN_LAWN),
        timeLimitSec = (prefs[Keys.MOW_TIME] ?: 60).takeIf { it in listOf(45, 60, 75) } ?: 60,
        paletteId = enumValueOrDefault(prefs[Keys.MOW_PAL], LawnMowerPaletteId.SUNNY_SUBURB),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.MOW_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.MOW_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.MOW_HAPTICS] ?: true,
      )
    }

  val lawnMowerStatsFlow: Flow<LawnMowerStats> =
    context.crossfireDataStore.data.map { prefs ->
      LawnMowerStats(
        p1Wins = prefs[Keys.MOW_P1] ?: 0,
        p2Wins = prefs[Keys.MOW_P2] ?: 0,
        cpuWins = prefs[Keys.MOW_CPU] ?: 0,
        coopClears = prefs[Keys.MOW_COOP_CLEARS] ?: 0,
        totalMatches = prefs[Keys.MOW_TOT] ?: 0,
        bestCoveragePct = prefs[Keys.MOW_BEST_COV] ?: 0,
      )
    }

  val chessSettingsFlow: Flow<ChessSettings> =
    context.crossfireDataStore.data.map { prefs ->
      ChessSettings(
        gameMode = enumValueOrDefault(prefs[Keys.CHESS_MODE], GameMode.TWO_PLAYER_LOCAL),
        timeControl = enumValueOrDefault(prefs[Keys.CHESS_TC], ChessTimeControl.RAPID_5),
        turnView = enumValueOrDefault(prefs[Keys.CHESS_VIEW], ChessTurnView.FIXED_BOARD),
        paletteId = enumValueOrDefault(prefs[Keys.CHESS_PAL], ChessPaletteId.TOURNAMENT_WALNUT),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.CHESS_DIFF], CpuDifficulty.CHALLENGER),
        showLegalHints = prefs[Keys.CHESS_HINTS] ?: true,
        soundEnabled = prefs[Keys.CHESS_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.CHESS_HAPTICS] ?: true,
      )
    }

  val chessStatsFlow: Flow<ChessStats> =
    context.crossfireDataStore.data.map { prefs ->
      ChessStats(
        p1Wins = prefs[Keys.CHESS_P1] ?: 0,
        p2Wins = prefs[Keys.CHESS_P2] ?: 0,
        cpuWins = prefs[Keys.CHESS_CPU] ?: 0,
        draws = prefs[Keys.CHESS_DRAWS] ?: 0,
        totalMatches = prefs[Keys.CHESS_TOT] ?: 0,
        checkmates = prefs[Keys.CHESS_MATES] ?: 0,
      )
    }

  val flappySettingsFlow: Flow<FlappySettings> =
    context.crossfireDataStore.data.map { prefs ->
      FlappySettings(
        gameMode = enumValueOrDefault(prefs[Keys.FLAP_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.FLAP_VAR], FlappyVariant.COMPETITIVE_RACE),
        speedTier = enumValueOrDefault(prefs[Keys.FLAP_SPD], FlappySpeedTier.ARCADE),
        coopGoal = enumValueOrDefault(prefs[Keys.FLAP_GOAL], FlappyCoopGoal.SPRINT_15),
        startingLives = (prefs[Keys.FLAP_LIVES] ?: 3).coerceIn(1, 5),
        paletteId = enumValueOrDefault(prefs[Keys.FLAP_PAL], FlappyPaletteId.SUNLIT_MEADOW),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.FLAP_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.FLAP_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.FLAP_HAPTICS] ?: true,
      )
    }

  val flappyStatsFlow: Flow<FlappyStats> =
    context.crossfireDataStore.data.map { prefs ->
      FlappyStats(
        p1Wins = prefs[Keys.FLAP_P1] ?: 0,
        p2Wins = prefs[Keys.FLAP_P2] ?: 0,
        cpuWins = prefs[Keys.FLAP_CPU] ?: 0,
        coopClears = prefs[Keys.FLAP_COOP_CLEARS] ?: 0,
        highScore = prefs[Keys.FLAP_HIGH] ?: 0,
        bestCoopGates = prefs[Keys.FLAP_BEST_COOP] ?: 0,
        totalMatches = prefs[Keys.FLAP_TOT] ?: 0,
      )
    }

  val craftBenchSettingsFlow: Flow<CraftBenchSettings> =
    context.crossfireDataStore.data.map { prefs ->
      CraftBenchSettings(
        gameMode = enumValueOrDefault(prefs[Keys.CRAFT_MODE], GameMode.TWO_PLAYER_LOCAL),
        hintMode = enumValueOrDefault(prefs[Keys.CRAFT_HINT], CraftHintMode.PURE_MEMORY),
        orderCount = enumValueOrDefault(prefs[Keys.CRAFT_ORDERS], CraftOrderCount.STANDARD_8),
        paletteId = enumValueOrDefault(prefs[Keys.CRAFT_PAL], CraftPaletteId.OAK_WORKSHOP),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.CRAFT_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.CRAFT_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.CRAFT_HAPTICS] ?: true,
      )
    }

  val craftBenchStatsFlow: Flow<CraftBenchStats> =
    context.crossfireDataStore.data.map { prefs ->
      CraftBenchStats(
        p1Wins = prefs[Keys.CRAFT_P1] ?: 0,
        p2Wins = prefs[Keys.CRAFT_P2] ?: 0,
        cpuWins = prefs[Keys.CRAFT_CPU] ?: 0,
        totalMatches = prefs[Keys.CRAFT_TOT] ?: 0,
        totalItemsCrafted = prefs[Keys.CRAFT_ITEMS] ?: 0,
        fastestWinSec = prefs[Keys.CRAFT_FAST] ?: 0,
      )
    }

  val arcadeHoopsSettingsFlow: Flow<ArcadeHoopsSettings> =
    context.crossfireDataStore.data.map { prefs ->
      ArcadeHoopsSettings(
        gameMode = enumValueOrDefault(prefs[Keys.HOOPS_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.HOOPS_VAR], HoopsVariant.CLASSIC_ARCADE),
        timerOption = enumValueOrDefault(prefs[Keys.HOOPS_TIME], HoopsTimerOption.ARCADE_60),
        speedTier = enumValueOrDefault(prefs[Keys.HOOPS_SPD], HoopsSpeedTier.ARCADE),
        paletteId = enumValueOrDefault(prefs[Keys.HOOPS_PAL], HoopsPaletteId.BOARDWALK_NEON),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.HOOPS_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.HOOPS_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.HOOPS_HAPTICS] ?: true,
      )
    }

  val arcadeHoopsStatsFlow: Flow<ArcadeHoopsStats> =
    context.crossfireDataStore.data.map { prefs ->
      ArcadeHoopsStats(
        p1Wins = prefs[Keys.HOOPS_P1] ?: 0,
        p2Wins = prefs[Keys.HOOPS_P2] ?: 0,
        cpuWins = prefs[Keys.HOOPS_CPU] ?: 0,
        highScore = prefs[Keys.HOOPS_HIGH] ?: 0,
        totalSwishes = prefs[Keys.HOOPS_SWISH] ?: 0,
        totalMatches = prefs[Keys.HOOPS_TOT] ?: 0,
      )
    }

  val coinPusherSettingsFlow: Flow<CoinPusherSettings> =
    context.crossfireDataStore.data.map { prefs ->
      CoinPusherSettings(
        gameMode = enumValueOrDefault(prefs[Keys.PUSH_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.PUSH_VAR], CoinPusherVariant.SCORE_RUSH),
        duration = enumValueOrDefault(prefs[Keys.PUSH_DUR], CoinPusherDuration.ARCADE_90),
        cardGoal = enumValueOrDefault(prefs[Keys.PUSH_CARDS], CoinPusherCardGoal.SET_4),
        paletteId = enumValueOrDefault(prefs[Keys.PUSH_PAL], CoinPusherPaletteId.BOARDWALK_GOLD),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.PUSH_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.PUSH_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.PUSH_HAPTICS] ?: true,
      )
    }

  val coinPusherStatsFlow: Flow<CoinPusherStats> =
    context.crossfireDataStore.data.map { prefs ->
      CoinPusherStats(
        p1Wins = prefs[Keys.PUSH_P1] ?: 0,
        p2Wins = prefs[Keys.PUSH_P2] ?: 0,
        cpuWins = prefs[Keys.PUSH_CPU] ?: 0,
        highScore = prefs[Keys.PUSH_HIGH] ?: 0,
        towersToppled = prefs[Keys.PUSH_TOWERS] ?: 0,
        cardSetsCompleted = prefs[Keys.PUSH_SETS] ?: 0,
        totalMatches = prefs[Keys.PUSH_TOT] ?: 0,
      )
    }

  val whackMoleSettingsFlow: Flow<WhackMoleSettings> =
    context.crossfireDataStore.data.map { prefs ->
      WhackMoleSettings(
        gameMode = enumValueOrDefault(prefs[Keys.WHACK_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.WHACK_VAR], WhackVariant.COMPETITIVE_DUEL),
        timerOption = enumValueOrDefault(prefs[Keys.WHACK_TIME], WhackTimerOption.ARCADE_60),
        coopGoal = enumValueOrDefault(prefs[Keys.WHACK_GOAL], WhackCoopGoal.GOAL_750),
        speedTier = enumValueOrDefault(prefs[Keys.WHACK_SPD], WhackSpeedTier.ARCADE),
        paletteId = enumValueOrDefault(prefs[Keys.WHACK_PAL], WhackPaletteId.CARNIVAL_MEADOW),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.WHACK_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.WHACK_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.WHACK_HAPTICS] ?: true,
      )
    }

  val whackMoleStatsFlow: Flow<WhackMoleStats> =
    context.crossfireDataStore.data.map { prefs ->
      WhackMoleStats(
        p1Wins = prefs[Keys.WHACK_P1] ?: 0,
        p2Wins = prefs[Keys.WHACK_P2] ?: 0,
        cpuWins = prefs[Keys.WHACK_CPU] ?: 0,
        coopClears = prefs[Keys.WHACK_COOP] ?: 0,
        highScore = prefs[Keys.WHACK_HIGH] ?: 0,
        totalWhacks = prefs[Keys.WHACK_HITS] ?: 0,
        totalMatches = prefs[Keys.WHACK_TOT] ?: 0,
      )
    }

  val hangmanSettingsFlow: Flow<HangmanSettings> =
    context.crossfireDataStore.data.map { prefs ->
      HangmanSettings(
        wordSource = enumValueOrDefault(prefs[Keys.HANG_SOURCE], HangmanWordSource.CPU_CATEGORY),
        playStyle = enumValueOrDefault(prefs[Keys.HANG_STYLE], HangmanPlayStyle.COMPETITIVE_2P),
        category = enumValueOrDefault(prefs[Keys.HANG_CAT], HangmanCategory.ANIMALS),
        targetRounds = (prefs[Keys.HANG_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        hintsEnabled = prefs[Keys.HANG_HINTS] ?: true,
        paletteId = enumValueOrDefault(prefs[Keys.HANG_PAL], HangmanPaletteId.CHALKBOARD_CLASSIC),
        soundEnabled = prefs[Keys.HANG_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.HANG_HAPTICS] ?: true,
      )
    }

  val hangmanStatsFlow: Flow<HangmanStats> =
    context.crossfireDataStore.data.map { prefs ->
      HangmanStats(
        wordsSolved = prefs[Keys.HANG_SOLVED] ?: 0,
        wordsMissed = prefs[Keys.HANG_MISSED] ?: 0,
        hostGamesPlayed = prefs[Keys.HANG_HOST] ?: 0,
        p1Wins = prefs[Keys.HANG_P1] ?: 0,
        p2Wins = prefs[Keys.HANG_P2] ?: 0,
        bestStreak = prefs[Keys.HANG_STREAK] ?: 0,
        totalMatches = prefs[Keys.HANG_TOT] ?: 0,
      )
    }

  val wheelFortuneSettingsFlow: Flow<WheelFortuneSettings> =
    context.crossfireDataStore.data.map { prefs ->
      WheelFortuneSettings(
        gameMode = enumValueOrDefault(prefs[Keys.WHEEL_MODE], GameMode.ONE_PLAYER_CPU),
        category = enumValueOrDefault(prefs[Keys.WHEEL_CAT], WheelPuzzleCategory.ALL_MIX),
        targetRounds = (prefs[Keys.WHEEL_ROUNDS] ?: 3).takeIf { it in listOf(1, 3, 5) } ?: 3,
        paletteId = enumValueOrDefault(prefs[Keys.WHEEL_PAL], WheelPaletteId.PRIMETIME_GOLD),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.WHEEL_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.WHEEL_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.WHEEL_HAPTICS] ?: true,
      )
    }

  val wheelFortuneStatsFlow: Flow<WheelFortuneStats> =
    context.crossfireDataStore.data.map { prefs ->
      WheelFortuneStats(
        p1Wins = prefs[Keys.WHEEL_P1] ?: 0,
        p2Wins = prefs[Keys.WHEEL_P2] ?: 0,
        cpuWins = prefs[Keys.WHEEL_CPU] ?: 0,
        puzzlesSolved = prefs[Keys.WHEEL_SOLVED] ?: 0,
        highestBank = prefs[Keys.WHEEL_HIGH] ?: 0,
        totalMatches = prefs[Keys.WHEEL_TOT] ?: 0,
      )
    }

  val asteroidsSettingsFlow: Flow<AsteroidsSettings> =
    context.crossfireDataStore.data.map { prefs ->
      AsteroidsSettings(
        gameMode = enumValueOrDefault(prefs[Keys.AST_MODE], GameMode.TWO_PLAYER_LOCAL),
        variant = enumValueOrDefault(prefs[Keys.AST_VAR], AsteroidsVariant.COOP_SURVIVAL),
        sharedLives = (prefs[Keys.AST_LIVES] ?: 5).takeIf { it in listOf(3, 5, 7) } ?: 5,
        targetScore = enumValueOrDefault(prefs[Keys.AST_GOAL], AsteroidsTargetScore.CLASSIC_5000),
        deathPenalty = (prefs[Keys.AST_PEN] ?: 250).takeIf { it in listOf(150, 250, 400) } ?: 250,
        paletteId = enumValueOrDefault(prefs[Keys.AST_PAL], AsteroidsPaletteId.VECTOR_NEON),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.AST_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.AST_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.AST_HAPTICS] ?: true,
      )
    }

  val asteroidsStatsFlow: Flow<AsteroidsStats> =
    context.crossfireDataStore.data.map { prefs ->
      AsteroidsStats(
        coopHighScore = prefs[Keys.AST_COOP_HIGH] ?: 0,
        bestWave = prefs[Keys.AST_BEST_WAVE] ?: 0,
        p1Wins = prefs[Keys.AST_P1] ?: 0,
        p2Wins = prefs[Keys.AST_P2] ?: 0,
        cpuWins = prefs[Keys.AST_CPU] ?: 0,
        rocksDestroyed = prefs[Keys.AST_ROCKS] ?: 0,
        totalMatches = prefs[Keys.AST_TOT] ?: 0,
      )
    }

  val balloonArcherySettingsFlow: Flow<BalloonArcherySettings> =
    context.crossfireDataStore.data.map { prefs ->
      BalloonArcherySettings(
        multiplayerMode = enumValueOrDefault(prefs[Keys.BOW_MP], BalloonMultiplayerMode.SPLIT_SCREEN),
        playerSetup = enumValueOrDefault(prefs[Keys.BOW_SETUP], BalloonPlayerSetup.TWO_PLAYER_LOCAL),
        roundDuration = enumValueOrDefault(prefs[Keys.BOW_DUR], BalloonRoundDuration.SEC_60),
        windEnabled = prefs[Keys.BOW_WIND] ?: false,
        paletteId = enumValueOrDefault(prefs[Keys.BOW_PAL], BalloonPaletteId.CARNIVAL_FAIR),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.BOW_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.BOW_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.BOW_HAPTICS] ?: true,
      )
    }

  val balloonArcheryStatsFlow: Flow<BalloonArcheryStats> =
    context.crossfireDataStore.data.map { prefs ->
      BalloonArcheryStats(
        p1Wins = prefs[Keys.BOW_P1] ?: 0,
        p2Wins = prefs[Keys.BOW_P2] ?: 0,
        cpuWins = prefs[Keys.BOW_CPU] ?: 0,
        totalMatches = prefs[Keys.BOW_TOT] ?: 0,
        highScore = prefs[Keys.BOW_HIGH] ?: 0,
        totalPopped = prefs[Keys.BOW_POPPED] ?: 0,
        bestMultiPop = prefs[Keys.BOW_MULTI] ?: 0,
      )
    }

  val pongSettingsFlow: Flow<PongSettings> =
    context.crossfireDataStore.data.map { prefs ->
      PongSettings(
        mode = enumValueOrDefault(prefs[Keys.PONG_MODE], PongMode.ONE_PLAYER_CPU),
        targetScore = enumValueOrDefault(prefs[Keys.PONG_TARGET], PongTargetScore.SEVEN),
        powerUpsEnabled = prefs[Keys.PONG_POWERUPS] ?: true,
        paletteId = enumValueOrDefault(prefs[Keys.PONG_PAL], PongPaletteId.CYBER_ARENA),
        cpuDifficulty = enumValueOrDefault(prefs[Keys.PONG_DIFF], CpuDifficulty.CHALLENGER),
        soundEnabled = prefs[Keys.PONG_SOUND] ?: true,
        hapticsEnabled = prefs[Keys.PONG_HAPTICS] ?: true,
      )
    }

  val pongStatsFlow: Flow<PongStats> =
    context.crossfireDataStore.data.map { prefs ->
      PongStats(
        p1Wins = prefs[Keys.PONG_P1] ?: 0,
        p2Wins = prefs[Keys.PONG_P2] ?: 0,
        cpuWins = prefs[Keys.PONG_CPU] ?: 0,
        totalMatches = prefs[Keys.PONG_TOT] ?: 0,
        longestRally = prefs[Keys.PONG_RALLY] ?: 0,
        highScore = prefs[Keys.PONG_HIGH] ?: 0,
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.CROSSFIRE, winnerIsP1, gameMode, maxOf(1, totalGoalsInMatch))
  }

  suspend fun recordCombatResult(winnerIsP1: Boolean, gameMode: GameMode) {
    var winCount = 1
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.COMBAT_TOTAL_MATCHES] = (prefs[Keys.COMBAT_TOTAL_MATCHES] ?: 0) + 1
      if (winnerIsP1) {
        winCount = (prefs[Keys.COMBAT_P1_WINS] ?: 0) + 1
        prefs[Keys.COMBAT_P1_WINS] = winCount
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> {
            winCount = (prefs[Keys.COMBAT_CPU_WINS] ?: 0) + 1
            prefs[Keys.COMBAT_CPU_WINS] = winCount
          }
          GameMode.TWO_PLAYER_LOCAL -> {
            winCount = (prefs[Keys.COMBAT_P2_WINS] ?: 0) + 1
            prefs[Keys.COMBAT_P2_WINS] = winCount
          }
        }
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.COMBAT, winnerIsP1, gameMode, winCount)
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
    val nascarPts = 500 + totalPitStops * 50
    LeaderboardStore.recordMatchWinner(ArcadeGame.NASCAR, winnerId == 1, gameMode, nascarPts, detail = "$totalPitStops pits")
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.BASE_DEFENSE, winnerIsP1, gameMode, maxOf(1, survivalSec))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.HOLD_STEADY, winnerIsP1, gameMode, maxOf(1, longestHoldSec))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.ROAD_RUNNER, winnerIsP1, gameMode, maxOf(1, bestSurvivalSec))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.ROBOT_BOXING, winnerIsP1, gameMode, maxOf(1, knockoutsInMatch) * 100, detail = "$knockoutsInMatch KOs")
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
    if (clearTimeSec > 0) {
      LeaderboardStore.recordMatchWinner(ArcadeGame.SOLITAIRE_RACE, winnerIsP1, gameMode, clearTimeSec)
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
      prefs[Keys.SAND_SEARCH_QUERY] = settings.searchQuery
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
    if (clearTimeSec > 0) {
      LeaderboardStore.recordMatchWinner(ArcadeGame.SAND_DRAIN, winnerIsP1, gameMode, clearTimeSec)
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.DOT_LINK, winnerIsP1, gameMode, maxOf(1, bestChainInMatch))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.SCRATCH_RACE, winnerIsP1, gameMode, maxOf(1, ticketsScratchedInMatch))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.FLICK_SHUFFLE, winnerIsP1, gameMode, 100 + bullseyesInMatch * 50, detail = "$bullseyesInMatch bullseyes")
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.FLICK_SOCCER, winnerIsP1, gameMode, maxOf(1, goalsInMatch))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.SLINGSHOT_SIEGE, winnerIsP1, gameMode, maxOf(1, fortressesInMatch) * 150)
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.SLING_PUCK, winnerIsP1, gameMode, maxOf(1, shotsInMatch))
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
    var winCount = 1
    context.crossfireDataStore.edit { prefs ->
      val totKey = intPreferencesKey("${prefix}_tot")
      prefs[totKey] = (prefs[totKey] ?: 0) + 1
      if (winnerIsP1 == true) {
        val k = intPreferencesKey("${prefix}_p1")
        winCount = (prefs[k] ?: 0) + 1
        prefs[k] = winCount
      } else if (winnerIsP1 == false) {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> {
            val k = intPreferencesKey("${prefix}_cpu")
            winCount = (prefs[k] ?: 0) + 1
            prefs[k] = winCount
          }
          GameMode.TWO_PLAYER_LOCAL -> {
            val k = intPreferencesKey("${prefix}_p2")
            winCount = (prefs[k] ?: 0) + 1
            prefs[k] = winCount
          }
        }
      }
    }
    val boardGame =
      when (prefix) {
        "cf4" -> ArcadeGame.CONNECT_FOUR
        "chk" -> ArcadeGame.CHECKERS
        "ttt" -> ArcadeGame.TIC_TAC_TOE
        "dab" -> ArcadeGame.DOTS_BOXES
        else -> null
      }
    if (boardGame != null && winnerIsP1 != null) {
      LeaderboardStore.recordMatchWinner(boardGame, winnerIsP1, gameMode, winCount)
    }
  }

  suspend fun savePlumberDashSettings(settings: PlumberDashSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.PLUMB_MODE] = settings.gameMode.name
      prefs[Keys.PLUMB_VAR] = settings.variant.name
      prefs[Keys.PLUMB_PAL] = settings.paletteId.name
      prefs[Keys.PLUMB_ART] = settings.artStyle.name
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.PLUMBER_DASH, winnerIsP1, gameMode, maxOf(1, levelsClearedInMatch))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.RED_LIGHT_GREEN_LIGHT, winnerIsP1, gameMode, 250 + caughtCountInMatch * 25)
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.SIMON_BLITZ, winnerIsP1, gameMode, maxOf(1, bestChainInMatch))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.CORNHOLE_TOSS, winnerIsP1, gameMode, 21 + cornholesInMatch * 3, detail = "$cornholesInMatch holes")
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.GAUNTLET_MAZE, winnerIsP1, gameMode, maxOf(100, 500 - resetsInMatch * 30))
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
    if (isCoop) {
      LeaderboardStore.recordScore(ArcadeGame.SPACE_INVADERS, "CO-OP SQUAD", maxOf(100, bestScoreInMatch), "CO-OP")
    } else {
      LeaderboardStore.recordMatchWinner(ArcadeGame.SPACE_INVADERS, winnerIsP1, gameMode, maxOf(100, bestScoreInMatch))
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
    if (fastestSnapMs > 0) {
      LeaderboardStore.recordMatchWinner(ArcadeGame.SNAP_MATCH, winnerIsP1, gameMode, fastestSnapMs)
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
    val mazePts = maxOf(100, (if (isCoop) coopClearsInMatch else 1) * 250 - dropsInMatch * 15)
    if (isCoop) {
      LeaderboardStore.recordScore(ArcadeGame.WOODEN_MAZE, "CO-OP TEAM", mazePts, "CO-OP")
    } else {
      LeaderboardStore.recordMatchWinner(ArcadeGame.WOODEN_MAZE, winnerIsP1, gameMode, mazePts)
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
    val motoPts = maxOf(100, 2000 - raceTenthsSec)
    LeaderboardStore.recordMatchWinner(ArcadeGame.MOTO_CROSS, winnerIsP1, gameMode, motoPts, detail = "${raceTenthsSec / 10f}s")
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.FOOS_KICK, winnerIsP1, gameMode, maxOf(1, kicksWonInMatch))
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.MINESWEEPER, winnerIsP1, gameMode, maxOf(1, boardsClearedInMatch) * 200)
  }

  suspend fun saveGallerySettings(settings: GallerySettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GAL_MODE] = settings.gameMode.name
      prefs[Keys.GAL_RULE] = settings.winRule.name
      prefs[Keys.GAL_VAR] = settings.variant.name
      prefs[Keys.GAL_CTRL] = settings.controlMode.name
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
    LeaderboardStore.recordMatchWinner(ArcadeGame.GALLERY_SHOOT, winnerIsP1, gameMode, maxOf(10, bestScoreInMatch))
  }

  suspend fun saveZipperSettings(settings: ZipperSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.ZIP_MODE] = settings.gameMode.name
      prefs[Keys.ZIP_VAR] = settings.variant.name
      prefs[Keys.ZIP_PAL] = settings.paletteId.name
      prefs[Keys.ZIP_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.ZIP_TIME] = settings.roundTimeSec
      prefs[Keys.ZIP_SOUND] = settings.soundEnabled
      prefs[Keys.ZIP_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordZipperResult(winnerIsP1: Boolean, gameMode: GameMode, totalUnzippedInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.ZIP_TOT] = (prefs[Keys.ZIP_TOT] ?: 0) + 1
      prefs[Keys.ZIP_UNZIPPED] = (prefs[Keys.ZIP_UNZIPPED] ?: 0) + totalUnzippedInMatch
      if (winnerIsP1) prefs[Keys.ZIP_P1] = (prefs[Keys.ZIP_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.ZIP_CPU] = (prefs[Keys.ZIP_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.ZIP_P2] = (prefs[Keys.ZIP_P2] ?: 0) + 1
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.ZIPPER_BLITZ, winnerIsP1, gameMode, maxOf(1, totalUnzippedInMatch))
  }

  suspend fun saveFruitSliceSettings(settings: FruitSliceSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FRUIT_MODE] = settings.gameMode.name
      prefs[Keys.FRUIT_VAR] = settings.variant.name
      prefs[Keys.FRUIT_RULE] = settings.winRule.name
      prefs[Keys.FRUIT_PAL] = settings.paletteId.name
      prefs[Keys.FRUIT_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.FRUIT_TIME] = settings.roundTimeSec
      prefs[Keys.FRUIT_SOUND] = settings.soundEnabled
      prefs[Keys.FRUIT_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFruitSliceResult(winnerIsP1: Boolean, gameMode: GameMode, bestScoreInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FRUIT_TOT] = (prefs[Keys.FRUIT_TOT] ?: 0) + 1
      val prevHigh = prefs[Keys.FRUIT_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.FRUIT_HIGH] = bestScoreInMatch
      if (winnerIsP1) prefs[Keys.FRUIT_P1] = (prefs[Keys.FRUIT_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.FRUIT_CPU] = (prefs[Keys.FRUIT_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.FRUIT_P2] = (prefs[Keys.FRUIT_P2] ?: 0) + 1
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.FRUIT_SLICE, winnerIsP1, gameMode, maxOf(10, bestScoreInMatch))
  }

  suspend fun saveDerbySettings(settings: DerbySettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.DERBY_MODE] = settings.gameMode.name
      prefs[Keys.DERBY_PAL] = settings.paletteId.name
      prefs[Keys.DERBY_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.DERBY_STUDY] = settings.studyTimeSec
      prefs[Keys.DERBY_BET] = settings.betTimeSec
      prefs[Keys.DERBY_RACES] = settings.targetRaces
      prefs[Keys.DERBY_SOUND] = settings.soundEnabled
      prefs[Keys.DERBY_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordDerbyResult(winnerIsP1: Boolean, gameMode: GameMode, bestBankroll: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.DERBY_TOT] = (prefs[Keys.DERBY_TOT] ?: 0) + 1
      val prevBest = prefs[Keys.DERBY_BEST] ?: 0
      if (bestBankroll > prevBest) prefs[Keys.DERBY_BEST] = bestBankroll
      if (winnerIsP1) prefs[Keys.DERBY_P1] = (prefs[Keys.DERBY_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.DERBY_CPU] = (prefs[Keys.DERBY_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.DERBY_P2] = (prefs[Keys.DERBY_P2] ?: 0) + 1
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.DERBY_LOGIC, winnerIsP1, gameMode, maxOf(100, bestBankroll))
  }

  suspend fun saveFroggerSettings(settings: FroggerSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FROG_MODE] = settings.gameMode.name
      prefs[Keys.FROG_VAR] = settings.variant.name
      prefs[Keys.FROG_PAL] = settings.paletteId.name
      prefs[Keys.FROG_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.FROG_TARGET] = settings.targetFrogs
      prefs[Keys.FROG_SOUND] = settings.soundEnabled
      prefs[Keys.FROG_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFroggerResult(winnerIsP1: Boolean, gameMode: GameMode, totalCrossingsInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FROG_TOT] = (prefs[Keys.FROG_TOT] ?: 0) + 1
      prefs[Keys.FROG_CROSS] = (prefs[Keys.FROG_CROSS] ?: 0) + totalCrossingsInMatch
      if (winnerIsP1) prefs[Keys.FROG_P1] = (prefs[Keys.FROG_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.FROG_CPU] = (prefs[Keys.FROG_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.FROG_P2] = (prefs[Keys.FROG_P2] ?: 0) + 1
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.FROGGER_DUEL, winnerIsP1, gameMode, maxOf(1, totalCrossingsInMatch))
  }

  suspend fun saveBistroSettings(settings: BistroSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BISTRO_MODE] = settings.gameMode.name
      prefs[Keys.BISTRO_VAR] = settings.variant.name
      prefs[Keys.BISTRO_PAL] = settings.paletteId.name
      prefs[Keys.BISTRO_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.BISTRO_TIME] = settings.shiftTimeSec
      prefs[Keys.BISTRO_ORDERS] = settings.targetOrders
      prefs[Keys.BISTRO_SOUND] = settings.soundEnabled
      prefs[Keys.BISTRO_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordBistroResult(shiftCleared: Boolean, ordersServed: Int, score: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BISTRO_TOT] = (prefs[Keys.BISTRO_TOT] ?: 0) + 1
      prefs[Keys.BISTRO_SERVED] = (prefs[Keys.BISTRO_SERVED] ?: 0) + ordersServed
      val prevHigh = prefs[Keys.BISTRO_HIGH] ?: 0
      if (score > prevHigh) prefs[Keys.BISTRO_HIGH] = score
      if (shiftCleared) prefs[Keys.BISTRO_CLEARED] = (prefs[Keys.BISTRO_CLEARED] ?: 0) + 1
    }
    LeaderboardStore.recordScore(ArcadeGame.BISTRO_COOP, "CHEF CREW", maxOf(10, score), "CO-OP", "$ordersServed orders")
  }

  suspend fun saveHarvestSettings(settings: HarvestSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HARV_MODE] = settings.gameMode.name
      prefs[Keys.HARV_VAR] = settings.variant.name
      prefs[Keys.HARV_PAL] = settings.paletteId.name
      prefs[Keys.HARV_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.HARV_TIME] = settings.seasonTimeSec
      prefs[Keys.HARV_SOUND] = settings.soundEnabled
      prefs[Keys.HARV_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordHarvestResult(quotasClearedInMatch: Int, cropsHarvested: Int, score: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HARV_TOT] = (prefs[Keys.HARV_TOT] ?: 0) + 1
      prefs[Keys.HARV_QUOTAS] = (prefs[Keys.HARV_QUOTAS] ?: 0) + quotasClearedInMatch
      prefs[Keys.HARV_CROPS] = (prefs[Keys.HARV_CROPS] ?: 0) + cropsHarvested
      val prevHigh = prefs[Keys.HARV_HIGH] ?: 0
      if (score > prevHigh) prefs[Keys.HARV_HIGH] = score
    }
    LeaderboardStore.recordScore(ArcadeGame.HARVEST_COOP, "FARM CREW", maxOf(10, score), "CO-OP", "$cropsHarvested crops")
  }

  suspend fun saveSlidePuzzleSettings(settings: SlidePuzzleSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SLIDE_MODE] = settings.gameMode.name
      prefs[Keys.SLIDE_VAR] = settings.variant.name
      prefs[Keys.SLIDE_SIZE] = settings.gridSize.name
      prefs[Keys.SLIDE_PAL] = settings.paletteId.name
      prefs[Keys.SLIDE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SLIDE_ROUNDS] = settings.targetRounds
      prefs[Keys.SLIDE_TIME] = settings.rushTimeSec
      prefs[Keys.SLIDE_SOUND] = settings.soundEnabled
      prefs[Keys.SLIDE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSlidePuzzleResult(winnerIsP1: Boolean, gameMode: GameMode, puzzlesSolvedInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SLIDE_TOT] = (prefs[Keys.SLIDE_TOT] ?: 0) + 1
      prefs[Keys.SLIDE_SOLVED] = (prefs[Keys.SLIDE_SOLVED] ?: 0) + puzzlesSolvedInMatch
      if (winnerIsP1) prefs[Keys.SLIDE_P1] = (prefs[Keys.SLIDE_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.SLIDE_CPU] = (prefs[Keys.SLIDE_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SLIDE_P2] = (prefs[Keys.SLIDE_P2] ?: 0) + 1
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.SLIDE_PUZZLE, winnerIsP1, gameMode, maxOf(1, puzzlesSolvedInMatch))
  }

  suspend fun saveColorNumberSettings(settings: ColorNumberSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CBN_MODE] = settings.gameMode.name
      prefs[Keys.CBN_VAR] = settings.variant.name
      prefs[Keys.CBN_TPL] = settings.template.name
      prefs[Keys.CBN_PAL] = settings.paletteId.name
      prefs[Keys.CBN_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.CBN_TIME] = settings.coOpTimeSec
      prefs[Keys.CBN_SOUND] = settings.soundEnabled
      prefs[Keys.CBN_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordColorNumberResult(
    variant: ColorNumberVariant,
    winnerIsP1: Boolean,
    gameMode: GameMode,
    cellsPaintedInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CBN_TOT] = (prefs[Keys.CBN_TOT] ?: 0) + 1
      prefs[Keys.CBN_CELLS] = (prefs[Keys.CBN_CELLS] ?: 0) + cellsPaintedInMatch
      if (variant == ColorNumberVariant.COOP_MURAL) {
        if (winnerIsP1) prefs[Keys.CBN_COOP] = (prefs[Keys.CBN_COOP] ?: 0) + 1
      } else {
        if (winnerIsP1) prefs[Keys.CBN_P1] = (prefs[Keys.CBN_P1] ?: 0) + 1
        else when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.CBN_CPU] = (prefs[Keys.CBN_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.CBN_P2] = (prefs[Keys.CBN_P2] ?: 0) + 1
        }
      }
    }
    if (variant == ColorNumberVariant.COOP_MURAL) {
      LeaderboardStore.recordScore(ArcadeGame.COLOR_BY_NUMBER, "ART CREW", maxOf(1, cellsPaintedInMatch), "CO-OP")
    } else {
      LeaderboardStore.recordMatchWinner(ArcadeGame.COLOR_BY_NUMBER, winnerIsP1, gameMode, maxOf(1, cellsPaintedInMatch))
    }
  }

  suspend fun saveMirrorLaserSettings(settings: MirrorLaserSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MIR_MODE] = settings.gameMode.name
      prefs[Keys.MIR_VAR] = settings.variant.name
      prefs[Keys.MIR_SIZE] = settings.gridSize.name
      prefs[Keys.MIR_PAL] = settings.paletteId.name
      prefs[Keys.MIR_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.MIR_ROUNDS] = settings.targetRounds
      prefs[Keys.MIR_TIME] = settings.rushTimeSec
      prefs[Keys.MIR_SOUND] = settings.soundEnabled
      prefs[Keys.MIR_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordMirrorLaserResult(winnerIsP1: Boolean, gameMode: GameMode, beamsSolvedInMatch: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MIR_TOT] = (prefs[Keys.MIR_TOT] ?: 0) + 1
      prefs[Keys.MIR_SOLVED] = (prefs[Keys.MIR_SOLVED] ?: 0) + beamsSolvedInMatch
      if (winnerIsP1) prefs[Keys.MIR_P1] = (prefs[Keys.MIR_P1] ?: 0) + 1
      else when (gameMode) {
        GameMode.ONE_PLAYER_CPU -> prefs[Keys.MIR_CPU] = (prefs[Keys.MIR_CPU] ?: 0) + 1
        GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.MIR_P2] = (prefs[Keys.MIR_P2] ?: 0) + 1
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.MIRROR_LASER, winnerIsP1, gameMode, maxOf(1, beamsSolvedInMatch))
  }

  suspend fun saveMiniGolfSettings(settings: MiniGolfSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GOLF_MODE] = settings.gameMode.name
      prefs[Keys.GOLF_TURN] = settings.turnMode.name
      prefs[Keys.GOLF_PACK] = settings.coursePack.name
      prefs[Keys.GOLF_RULE] = settings.scoringRule.name
      prefs[Keys.GOLF_PAL] = settings.paletteId.name
      prefs[Keys.GOLF_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.GOLF_SOUND] = settings.soundEnabled
      prefs[Keys.GOLF_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordMiniGolfResult(
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    holesInOneInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GOLF_TOT] = (prefs[Keys.GOLF_TOT] ?: 0) + 1
      prefs[Keys.GOLF_HIO] = (prefs[Keys.GOLF_HIO] ?: 0) + holesInOneInMatch
      when (winnerIsP1) {
        true -> prefs[Keys.GOLF_P1] = (prefs[Keys.GOLF_P1] ?: 0) + 1
        false -> when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.GOLF_CPU] = (prefs[Keys.GOLF_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.GOLF_P2] = (prefs[Keys.GOLF_P2] ?: 0) + 1
        }
        null -> Unit
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.MINI_GOLF, winnerIsP1, gameMode, 100 + holesInOneInMatch * 75, detail = "$holesInOneInMatch HIO")
  }

  suspend fun saveBowlingSettings(settings: BowlingSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOWL_MODE] = settings.gameMode.name
      prefs[Keys.BOWL_TURN] = settings.turnMode.name
      prefs[Keys.BOWL_FRAMES] = settings.frameCount.name
      prefs[Keys.BOWL_VAR] = settings.variant.name
      prefs[Keys.BOWL_PAL] = settings.paletteId.name
      prefs[Keys.BOWL_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.BOWL_SOUND] = settings.soundEnabled
      prefs[Keys.BOWL_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordBowlingResult(
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    strikesInMatch: Int,
    bestScoreInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOWL_TOT] = (prefs[Keys.BOWL_TOT] ?: 0) + 1
      prefs[Keys.BOWL_STRIKES] = (prefs[Keys.BOWL_STRIKES] ?: 0) + strikesInMatch
      val prevHigh = prefs[Keys.BOWL_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.BOWL_HIGH] = bestScoreInMatch
      when (winnerIsP1) {
        true -> prefs[Keys.BOWL_P1] = (prefs[Keys.BOWL_P1] ?: 0) + 1
        false -> when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.BOWL_CPU] = (prefs[Keys.BOWL_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.BOWL_P2] = (prefs[Keys.BOWL_P2] ?: 0) + 1
        }
        null -> Unit
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.BOWLING, winnerIsP1, gameMode, maxOf(10, bestScoreInMatch), detail = "$strikesInMatch strikes")
  }

  suspend fun saveMemoryMatchSettings(settings: MemoryMatchSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MEM_MODE] = settings.gameMode.name
      prefs[Keys.MEM_TIER] = settings.gridTier.name
      prefs[Keys.MEM_VAR] = settings.variant.name
      prefs[Keys.MEM_TURN] = settings.turnMode.name
      prefs[Keys.MEM_PAL] = settings.paletteId.name
      prefs[Keys.MEM_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.MEM_PEEK] = settings.openingPeek
      prefs[Keys.MEM_SOUND] = settings.soundEnabled
      prefs[Keys.MEM_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordMemoryMatchResult(
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    pairsFoundInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MEM_TOT] = (prefs[Keys.MEM_TOT] ?: 0) + 1
      prefs[Keys.MEM_PAIRS] = (prefs[Keys.MEM_PAIRS] ?: 0) + pairsFoundInMatch
      when (winnerIsP1) {
        true -> prefs[Keys.MEM_P1] = (prefs[Keys.MEM_P1] ?: 0) + 1
        false -> when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.MEM_CPU] = (prefs[Keys.MEM_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.MEM_P2] = (prefs[Keys.MEM_P2] ?: 0) + 1
        }
        null -> Unit
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.MEMORY_MATCH, winnerIsP1, gameMode, maxOf(1, pairsFoundInMatch))
  }

  suspend fun saveKingGuardSettings(settings: KingGuardSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.KING_MODE] = settings.gameMode.name
      prefs[Keys.KING_VAR] = settings.variant.name
      prefs[Keys.KING_PAL] = settings.paletteId.name
      prefs[Keys.KING_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.KING_HP] = settings.kingMaxHp
      prefs[Keys.KING_SOUND] = settings.soundEnabled
      prefs[Keys.KING_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordKingGuardResult(victory: Boolean, killsInRun: Int, waveReached: Int) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.KING_RUNS] = (prefs[Keys.KING_RUNS] ?: 0) + 1
      prefs[Keys.KING_KILLS] = (prefs[Keys.KING_KILLS] ?: 0) + killsInRun
      if (victory) prefs[Keys.KING_VICS] = (prefs[Keys.KING_VICS] ?: 0) + 1
      val prevWave = prefs[Keys.KING_BEST_WAVE] ?: 0
      if (waveReached > prevWave) prefs[Keys.KING_BEST_WAVE] = waveReached
    }
    LeaderboardStore.recordScore(ArcadeGame.KING_GUARD, "VANGUARD", waveReached * 100 + killsInRun * 5, "CO-OP", "Wave $waveReached · $killsInRun kills")
  }

  suspend fun saveFiveCardMontySettings(settings: FiveCardMontySettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MONTY_MODE] = settings.gameMode.name
      prefs[Keys.MONTY_FMT] = settings.matchFormat.name
      prefs[Keys.MONTY_VAR] = settings.variant.name
      prefs[Keys.MONTY_SPD] = settings.speedTier.name
      prefs[Keys.MONTY_TURN] = settings.turnMode.name
      prefs[Keys.MONTY_PAL] = settings.paletteId.name
      prefs[Keys.MONTY_LIVES] = settings.startingLives
      prefs[Keys.MONTY_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.MONTY_SOUND] = settings.soundEnabled
      prefs[Keys.MONTY_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFiveCardMontyResult(
    winnerIsP1: Boolean,
    winnerIsHumanP2: Boolean,
    eliminationsInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MONTY_TOT] = (prefs[Keys.MONTY_TOT] ?: 0) + 1
      prefs[Keys.MONTY_ELIMS] = (prefs[Keys.MONTY_ELIMS] ?: 0) + eliminationsInMatch
      when {
        winnerIsP1 -> prefs[Keys.MONTY_P1] = (prefs[Keys.MONTY_P1] ?: 0) + 1
        winnerIsHumanP2 -> prefs[Keys.MONTY_P2] = (prefs[Keys.MONTY_P2] ?: 0) + 1
        else -> prefs[Keys.MONTY_CPU] = (prefs[Keys.MONTY_CPU] ?: 0) + 1
      }
    }
    val montyName = when {
      winnerIsP1 -> LeaderboardStore.p1Name
      winnerIsHumanP2 -> LeaderboardStore.p2Name
      else -> "CPU"
    }
    LeaderboardStore.recordScore(ArcadeGame.FIVE_CARD_MONTY, montyName, 200 + eliminationsInMatch * 50, "SURVIVAL")
  }

  suspend fun saveBossBarrageSettings(settings: BossBarrageSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOSS_MODE] = settings.gameMode.name
      prefs[Keys.BOSS_VAR] = settings.variant.name
      prefs[Keys.BOSS_SPD] = settings.speedTier.name
      prefs[Keys.BOSS_PAL] = settings.paletteId.name
      prefs[Keys.BOSS_LIVES] = settings.startingLives
      prefs[Keys.BOSS_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.BOSS_SOUND] = settings.soundEnabled
      prefs[Keys.BOSS_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordBossBarrageResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    survivalSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOSS_TOT] = (prefs[Keys.BOSS_TOT] ?: 0) + 1
      val prevBest = prefs[Keys.BOSS_BEST_SEC] ?: 0
      if (survivalSec > prevBest) prefs[Keys.BOSS_BEST_SEC] = survivalSec
      if (winnerIsP1) {
        prefs[Keys.BOSS_P1] = (prefs[Keys.BOSS_P1] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.BOSS_CPU] = (prefs[Keys.BOSS_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.BOSS_P2] = (prefs[Keys.BOSS_P2] ?: 0) + 1
        }
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.BOSS_BARRAGE, winnerIsP1, gameMode, maxOf(1, survivalSec))
  }

  suspend fun saveFloorDropSettings(settings: FloorDropSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FLOOR_MODE] = settings.gameMode.name
      prefs[Keys.FLOOR_VAR] = settings.variant.name
      prefs[Keys.FLOOR_SIZE] = settings.gridSize.name
      prefs[Keys.FLOOR_PAL] = settings.paletteId.name
      prefs[Keys.FLOOR_LIVES] = settings.startingLives
      prefs[Keys.FLOOR_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.FLOOR_SOUND] = settings.soundEnabled
      prefs[Keys.FLOOR_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFloorDropResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    survivalSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FLOOR_TOT] = (prefs[Keys.FLOOR_TOT] ?: 0) + 1
      val prevBest = prefs[Keys.FLOOR_BEST_SEC] ?: 0
      if (survivalSec > prevBest) prefs[Keys.FLOOR_BEST_SEC] = survivalSec
      if (winnerIsP1) {
        prefs[Keys.FLOOR_P1] = (prefs[Keys.FLOOR_P1] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.FLOOR_CPU] = (prefs[Keys.FLOOR_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.FLOOR_P2] = (prefs[Keys.FLOOR_P2] ?: 0) + 1
        }
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.FLOOR_DROP, winnerIsP1, gameMode, maxOf(1, survivalSec))
  }

  suspend fun saveGuitarDuelSettings(settings: GuitarDuelSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GUITAR_MODE] = settings.gameMode.name
      prefs[Keys.GUITAR_TRACK] = settings.trackId.name
      prefs[Keys.GUITAR_CHART] = settings.chartDifficulty.name
      prefs[Keys.GUITAR_PAL] = settings.paletteId.name
      prefs[Keys.GUITAR_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.GUITAR_SOUND] = settings.soundEnabled
      prefs[Keys.GUITAR_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordGuitarDuelResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    bestScoreInMatch: Int,
    bestStreakInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GUITAR_TOT] = (prefs[Keys.GUITAR_TOT] ?: 0) + 1
      val prevHigh = prefs[Keys.GUITAR_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.GUITAR_HIGH] = bestScoreInMatch
      val prevStreak = prefs[Keys.GUITAR_STREAK] ?: 0
      if (bestStreakInMatch > prevStreak) prefs[Keys.GUITAR_STREAK] = bestStreakInMatch
      if (winnerIsP1) {
        prefs[Keys.GUITAR_P1] = (prefs[Keys.GUITAR_P1] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.GUITAR_CPU] = (prefs[Keys.GUITAR_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.GUITAR_P2] = (prefs[Keys.GUITAR_P2] ?: 0) + 1
        }
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.GUITAR_DUEL, winnerIsP1, gameMode, maxOf(50, bestScoreInMatch), detail = "${bestStreakInMatch}x streak")
  }

  suspend fun saveGateRushSettings(settings: GateRushSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GATE_MODE] = settings.gameMode.name
      prefs[Keys.GATE_VAR] = settings.variant.name
      prefs[Keys.GATE_LEN] = settings.courseLength.name
      prefs[Keys.GATE_PAL] = settings.paletteId.name
      prefs[Keys.GATE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.GATE_SOUND] = settings.soundEnabled
      prefs[Keys.GATE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordGateRushResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    peakArmyCount: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.GATE_TOT] = (prefs[Keys.GATE_TOT] ?: 0) + 1
      val prevBest = prefs[Keys.GATE_BEST_ARMY] ?: 0
      if (peakArmyCount > prevBest) prefs[Keys.GATE_BEST_ARMY] = peakArmyCount
      if (winnerIsP1) {
        prefs[Keys.GATE_P1] = (prefs[Keys.GATE_P1] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.GATE_CPU] = (prefs[Keys.GATE_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.GATE_P2] = (prefs[Keys.GATE_P2] ?: 0) + 1
        }
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.GATE_RUSH_3D, winnerIsP1, gameMode, maxOf(1, peakArmyCount))
  }

  suspend fun saveJumpRopeSettings(settings: JumpRopeSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.ROPE_MODE] = settings.gameMode.name
      prefs[Keys.ROPE_VAR] = settings.variant.name
      prefs[Keys.ROPE_TEMPO] = settings.tempo.name
      prefs[Keys.ROPE_PAL] = settings.paletteId.name
      prefs[Keys.ROPE_LIVES] = settings.startingLives
      prefs[Keys.ROPE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.ROPE_SOUND] = settings.soundEnabled
      prefs[Keys.ROPE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordJumpRopeResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    bestStreakInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.ROPE_TOT] = (prefs[Keys.ROPE_TOT] ?: 0) + 1
      val prevBest = prefs[Keys.ROPE_BEST_STREAK] ?: 0
      if (bestStreakInMatch > prevBest) prefs[Keys.ROPE_BEST_STREAK] = bestStreakInMatch
      if (winnerIsP1) {
        prefs[Keys.ROPE_P1] = (prefs[Keys.ROPE_P1] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.ROPE_CPU] = (prefs[Keys.ROPE_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.ROPE_P2] = (prefs[Keys.ROPE_P2] ?: 0) + 1
        }
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.JUMP_ROPE, winnerIsP1, gameMode, maxOf(1, bestStreakInMatch))
  }

  suspend fun saveEggHuntSettings(settings: EggHuntSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.EGG_MODE] = settings.gameMode.name
      prefs[Keys.EGG_VAR] = settings.variant.name
      prefs[Keys.EGG_COUNT] = settings.eggCount.name
      prefs[Keys.EGG_TIME] = settings.timeLimitSec
      prefs[Keys.EGG_PAL] = settings.paletteId.name
      prefs[Keys.EGG_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.EGG_SOUND] = settings.soundEnabled
      prefs[Keys.EGG_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordEggHuntResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    totalEggsFoundInMatch: Int,
    bestPlayerHaulInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.EGG_TOT] = (prefs[Keys.EGG_TOT] ?: 0) + 1
      prefs[Keys.EGG_TOT_FOUND] = (prefs[Keys.EGG_TOT_FOUND] ?: 0) + totalEggsFoundInMatch
      val prevBest = prefs[Keys.EGG_BEST_HAUL] ?: 0
      if (bestPlayerHaulInMatch > prevBest) prefs[Keys.EGG_BEST_HAUL] = bestPlayerHaulInMatch
      if (winnerIsP1) {
        prefs[Keys.EGG_P1] = (prefs[Keys.EGG_P1] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.EGG_CPU] = (prefs[Keys.EGG_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.EGG_P2] = (prefs[Keys.EGG_P2] ?: 0) + 1
        }
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.EGG_HUNT, winnerIsP1, gameMode, maxOf(1, bestPlayerHaulInMatch))
  }

  suspend fun saveSkeeballSettings(settings: SkeeballSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SKEE_MODE] = settings.gameMode.name
      prefs[Keys.SKEE_VAR] = settings.variant.name
      prefs[Keys.SKEE_FMT] = settings.format.name
      prefs[Keys.SKEE_PAL] = settings.paletteId.name
      prefs[Keys.SKEE_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.SKEE_SOUND] = settings.soundEnabled
      prefs[Keys.SKEE_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordSkeeballResult(
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    bestScoreInMatch: Int,
    hundredPocketsInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.SKEE_TOT] = (prefs[Keys.SKEE_TOT] ?: 0) + 1
      prefs[Keys.SKEE_HUNDREDS] = (prefs[Keys.SKEE_HUNDREDS] ?: 0) + hundredPocketsInMatch
      val prevHigh = prefs[Keys.SKEE_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.SKEE_HIGH] = bestScoreInMatch
      when (winnerIsP1) {
        true -> prefs[Keys.SKEE_P1] = (prefs[Keys.SKEE_P1] ?: 0) + 1
        false ->
          when (gameMode) {
            GameMode.ONE_PLAYER_CPU -> prefs[Keys.SKEE_CPU] = (prefs[Keys.SKEE_CPU] ?: 0) + 1
            GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.SKEE_P2] = (prefs[Keys.SKEE_P2] ?: 0) + 1
          }
        null -> Unit
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.SKEEBALL, winnerIsP1, gameMode, maxOf(10, bestScoreInMatch), detail = "$hundredPocketsInMatch x100")
  }

  suspend fun saveLawnMowerSettings(settings: LawnMowerSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MOW_MODE] = settings.gameMode.name
      prefs[Keys.MOW_VAR] = settings.variant.name
      prefs[Keys.MOW_LAYOUT] = settings.layout.name
      prefs[Keys.MOW_TIME] = settings.timeLimitSec
      prefs[Keys.MOW_PAL] = settings.paletteId.name
      prefs[Keys.MOW_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.MOW_SOUND] = settings.soundEnabled
      prefs[Keys.MOW_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordLawnMowerResult(
    isCoop: Boolean,
    coopVictory: Boolean,
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    coveragePct: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.MOW_TOT] = (prefs[Keys.MOW_TOT] ?: 0) + 1
      val prevBest = prefs[Keys.MOW_BEST_COV] ?: 0
      if (coveragePct > prevBest) prefs[Keys.MOW_BEST_COV] = coveragePct
      if (isCoop) {
        if (coopVictory) prefs[Keys.MOW_COOP_CLEARS] = (prefs[Keys.MOW_COOP_CLEARS] ?: 0) + 1
      } else {
        when (winnerIsP1) {
          true -> prefs[Keys.MOW_P1] = (prefs[Keys.MOW_P1] ?: 0) + 1
          false ->
            when (gameMode) {
              GameMode.ONE_PLAYER_CPU -> prefs[Keys.MOW_CPU] = (prefs[Keys.MOW_CPU] ?: 0) + 1
              GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.MOW_P2] = (prefs[Keys.MOW_P2] ?: 0) + 1
            }
          null -> Unit
        }
      }
    }
    if (isCoop) {
      LeaderboardStore.recordScore(ArcadeGame.LAWN_MOWER, "TURF CREW", maxOf(1, coveragePct), "CO-OP")
    } else {
      LeaderboardStore.recordMatchWinner(ArcadeGame.LAWN_MOWER, winnerIsP1, gameMode, maxOf(1, coveragePct))
    }
  }

  suspend fun saveChessSettings(settings: ChessSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CHESS_MODE] = settings.gameMode.name
      prefs[Keys.CHESS_TC] = settings.timeControl.name
      prefs[Keys.CHESS_VIEW] = settings.turnView.name
      prefs[Keys.CHESS_PAL] = settings.paletteId.name
      prefs[Keys.CHESS_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.CHESS_HINTS] = settings.showLegalHints
      prefs[Keys.CHESS_SOUND] = settings.soundEnabled
      prefs[Keys.CHESS_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordChessResult(
    winnerIsWhite: Boolean?,
    isDraw: Boolean,
    isCheckmate: Boolean,
    gameMode: GameMode,
  ) {
    var winCount = 1
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CHESS_TOT] = (prefs[Keys.CHESS_TOT] ?: 0) + 1
      if (isCheckmate) prefs[Keys.CHESS_MATES] = (prefs[Keys.CHESS_MATES] ?: 0) + 1
      if (isDraw) {
        prefs[Keys.CHESS_DRAWS] = (prefs[Keys.CHESS_DRAWS] ?: 0) + 1
      } else {
        when (winnerIsWhite) {
          true -> {
            winCount = (prefs[Keys.CHESS_P1] ?: 0) + 1
            prefs[Keys.CHESS_P1] = winCount
          }
          false ->
            when (gameMode) {
              GameMode.ONE_PLAYER_CPU -> {
                winCount = (prefs[Keys.CHESS_CPU] ?: 0) + 1
                prefs[Keys.CHESS_CPU] = winCount
              }
              GameMode.TWO_PLAYER_LOCAL -> {
                winCount = (prefs[Keys.CHESS_P2] ?: 0) + 1
                prefs[Keys.CHESS_P2] = winCount
              }
            }
          null -> Unit
        }
      }
    }
    if (!isDraw && winnerIsWhite != null) {
      LeaderboardStore.recordMatchWinner(ArcadeGame.CHESS, winnerIsWhite, gameMode, winCount, detail = if (isCheckmate) "Checkmate" else "Win")
    }
  }

  suspend fun saveFlappySettings(settings: FlappySettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FLAP_MODE] = settings.gameMode.name
      prefs[Keys.FLAP_VAR] = settings.variant.name
      prefs[Keys.FLAP_SPD] = settings.speedTier.name
      prefs[Keys.FLAP_GOAL] = settings.coopGoal.name
      prefs[Keys.FLAP_LIVES] = settings.startingLives
      prefs[Keys.FLAP_PAL] = settings.paletteId.name
      prefs[Keys.FLAP_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.FLAP_SOUND] = settings.soundEnabled
      prefs[Keys.FLAP_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordFlappyResult(
    isCoop: Boolean,
    coopVictory: Boolean,
    coopGatesCleared: Int,
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    bestScoreInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.FLAP_TOT] = (prefs[Keys.FLAP_TOT] ?: 0) + 1
      if (isCoop) {
        if (coopVictory) prefs[Keys.FLAP_COOP_CLEARS] = (prefs[Keys.FLAP_COOP_CLEARS] ?: 0) + 1
        val prevBestCoop = prefs[Keys.FLAP_BEST_COOP] ?: 0
        if (coopGatesCleared > prevBestCoop) prefs[Keys.FLAP_BEST_COOP] = coopGatesCleared
      } else {
        val prevHigh = prefs[Keys.FLAP_HIGH] ?: 0
        if (bestScoreInMatch > prevHigh) prefs[Keys.FLAP_HIGH] = bestScoreInMatch
        when (winnerIsP1) {
          true -> prefs[Keys.FLAP_P1] = (prefs[Keys.FLAP_P1] ?: 0) + 1
          false ->
            when (gameMode) {
              GameMode.ONE_PLAYER_CPU -> prefs[Keys.FLAP_CPU] = (prefs[Keys.FLAP_CPU] ?: 0) + 1
              GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.FLAP_P2] = (prefs[Keys.FLAP_P2] ?: 0) + 1
            }
          null -> Unit
        }
      }
    }
    if (isCoop) {
      LeaderboardStore.recordScore(ArcadeGame.FLAPPY_DUEL, "FLAP CREW", maxOf(1, coopGatesCleared), "CO-OP", "Gates")
    } else {
      LeaderboardStore.recordMatchWinner(ArcadeGame.FLAPPY_DUEL, winnerIsP1, gameMode, maxOf(1, bestScoreInMatch))
    }
  }

  suspend fun saveCraftBenchSettings(settings: CraftBenchSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CRAFT_MODE] = settings.gameMode.name
      prefs[Keys.CRAFT_HINT] = settings.hintMode.name
      prefs[Keys.CRAFT_ORDERS] = settings.orderCount.name
      prefs[Keys.CRAFT_PAL] = settings.paletteId.name
      prefs[Keys.CRAFT_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.CRAFT_SOUND] = settings.soundEnabled
      prefs[Keys.CRAFT_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordCraftBenchResult(
    winnerIsP1: Boolean,
    gameMode: GameMode,
    itemsCraftedInMatch: Int,
    elapsedSec: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.CRAFT_TOT] = (prefs[Keys.CRAFT_TOT] ?: 0) + 1
      prefs[Keys.CRAFT_ITEMS] = (prefs[Keys.CRAFT_ITEMS] ?: 0) + itemsCraftedInMatch
      val prevFastest = prefs[Keys.CRAFT_FAST] ?: 0
      if (elapsedSec > 0 && (prevFastest == 0 || elapsedSec < prevFastest)) {
        prefs[Keys.CRAFT_FAST] = elapsedSec
      }
      if (winnerIsP1) {
        prefs[Keys.CRAFT_P1] = (prefs[Keys.CRAFT_P1] ?: 0) + 1
      } else {
        when (gameMode) {
          GameMode.ONE_PLAYER_CPU -> prefs[Keys.CRAFT_CPU] = (prefs[Keys.CRAFT_CPU] ?: 0) + 1
          GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.CRAFT_P2] = (prefs[Keys.CRAFT_P2] ?: 0) + 1
        }
      }
    }
    if (elapsedSec > 0) {
      LeaderboardStore.recordMatchWinner(ArcadeGame.CRAFT_BENCH, winnerIsP1, gameMode, elapsedSec, detail = "$itemsCraftedInMatch crafted")
    }
  }

  suspend fun saveArcadeHoopsSettings(settings: ArcadeHoopsSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HOOPS_MODE] = settings.gameMode.name
      prefs[Keys.HOOPS_VAR] = settings.variant.name
      prefs[Keys.HOOPS_TIME] = settings.timerOption.name
      prefs[Keys.HOOPS_SPD] = settings.speedTier.name
      prefs[Keys.HOOPS_PAL] = settings.paletteId.name
      prefs[Keys.HOOPS_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.HOOPS_SOUND] = settings.soundEnabled
      prefs[Keys.HOOPS_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordArcadeHoopsResult(
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    bestScoreInMatch: Int,
    swishesInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HOOPS_TOT] = (prefs[Keys.HOOPS_TOT] ?: 0) + 1
      prefs[Keys.HOOPS_SWISH] = (prefs[Keys.HOOPS_SWISH] ?: 0) + swishesInMatch
      val prevHigh = prefs[Keys.HOOPS_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.HOOPS_HIGH] = bestScoreInMatch
      when (winnerIsP1) {
        true -> prefs[Keys.HOOPS_P1] = (prefs[Keys.HOOPS_P1] ?: 0) + 1
        false ->
          when (gameMode) {
            GameMode.ONE_PLAYER_CPU -> prefs[Keys.HOOPS_CPU] = (prefs[Keys.HOOPS_CPU] ?: 0) + 1
            GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.HOOPS_P2] = (prefs[Keys.HOOPS_P2] ?: 0) + 1
          }
        null -> Unit
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.ARCADE_HOOPS, winnerIsP1, gameMode, maxOf(1, bestScoreInMatch), detail = "$swishesInMatch swishes")
  }

  suspend fun saveCoinPusherSettings(settings: CoinPusherSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.PUSH_MODE] = settings.gameMode.name
      prefs[Keys.PUSH_VAR] = settings.variant.name
      prefs[Keys.PUSH_DUR] = settings.duration.name
      prefs[Keys.PUSH_CARDS] = settings.cardGoal.name
      prefs[Keys.PUSH_PAL] = settings.paletteId.name
      prefs[Keys.PUSH_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.PUSH_SOUND] = settings.soundEnabled
      prefs[Keys.PUSH_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordCoinPusherResult(
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    bestScoreInMatch: Int,
    towersInMatch: Int,
    setsInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.PUSH_TOT] = (prefs[Keys.PUSH_TOT] ?: 0) + 1
      prefs[Keys.PUSH_TOWERS] = (prefs[Keys.PUSH_TOWERS] ?: 0) + towersInMatch
      prefs[Keys.PUSH_SETS] = (prefs[Keys.PUSH_SETS] ?: 0) + setsInMatch
      val prevHigh = prefs[Keys.PUSH_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.PUSH_HIGH] = bestScoreInMatch
      when (winnerIsP1) {
        true -> prefs[Keys.PUSH_P1] = (prefs[Keys.PUSH_P1] ?: 0) + 1
        false ->
          when (gameMode) {
            GameMode.ONE_PLAYER_CPU -> prefs[Keys.PUSH_CPU] = (prefs[Keys.PUSH_CPU] ?: 0) + 1
            GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.PUSH_P2] = (prefs[Keys.PUSH_P2] ?: 0) + 1
          }
        null -> Unit
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.COIN_PUSHER, winnerIsP1, gameMode, maxOf(10, bestScoreInMatch), detail = "$towersInMatch towers")
  }

  suspend fun saveWhackMoleSettings(settings: WhackMoleSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.WHACK_MODE] = settings.gameMode.name
      prefs[Keys.WHACK_VAR] = settings.variant.name
      prefs[Keys.WHACK_TIME] = settings.timerOption.name
      prefs[Keys.WHACK_GOAL] = settings.coopGoal.name
      prefs[Keys.WHACK_SPD] = settings.speedTier.name
      prefs[Keys.WHACK_PAL] = settings.paletteId.name
      prefs[Keys.WHACK_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.WHACK_SOUND] = settings.soundEnabled
      prefs[Keys.WHACK_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordWhackMoleResult(
    isCoop: Boolean,
    coopVictory: Boolean,
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    bestScoreInMatch: Int,
    whacksInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.WHACK_TOT] = (prefs[Keys.WHACK_TOT] ?: 0) + 1
      prefs[Keys.WHACK_HITS] = (prefs[Keys.WHACK_HITS] ?: 0) + whacksInMatch
      val prevHigh = prefs[Keys.WHACK_HIGH] ?: 0
      if (bestScoreInMatch > prevHigh) prefs[Keys.WHACK_HIGH] = bestScoreInMatch
      if (isCoop) {
        if (coopVictory) prefs[Keys.WHACK_COOP] = (prefs[Keys.WHACK_COOP] ?: 0) + 1
      } else {
        when (winnerIsP1) {
          true -> prefs[Keys.WHACK_P1] = (prefs[Keys.WHACK_P1] ?: 0) + 1
          false ->
            when (gameMode) {
              GameMode.ONE_PLAYER_CPU -> prefs[Keys.WHACK_CPU] = (prefs[Keys.WHACK_CPU] ?: 0) + 1
              GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.WHACK_P2] = (prefs[Keys.WHACK_P2] ?: 0) + 1
            }
          null -> Unit
        }
      }
    }
    if (isCoop) {
      LeaderboardStore.recordScore(ArcadeGame.WHACK_A_MOLE, "WHACK CREW", maxOf(10, bestScoreInMatch), "CO-OP", "$whacksInMatch hits")
    } else {
      LeaderboardStore.recordMatchWinner(ArcadeGame.WHACK_A_MOLE, winnerIsP1, gameMode, maxOf(10, bestScoreInMatch), detail = "$whacksInMatch hits")
    }
  }

  suspend fun saveHangmanSettings(settings: HangmanSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HANG_SOURCE] = settings.wordSource.name
      prefs[Keys.HANG_STYLE] = settings.playStyle.name
      prefs[Keys.HANG_CAT] = settings.category.name
      prefs[Keys.HANG_ROUNDS] = settings.targetRounds
      prefs[Keys.HANG_HINTS] = settings.hintsEnabled
      prefs[Keys.HANG_PAL] = settings.paletteId.name
      prefs[Keys.HANG_SOUND] = settings.soundEnabled
      prefs[Keys.HANG_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordHangmanResult(
    isHostCustom: Boolean,
    playStyle: HangmanPlayStyle,
    winnerPlayer: Int?,
    wordsSolved: Int,
    wordsMissed: Int,
    bestStreak: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.HANG_TOT] = (prefs[Keys.HANG_TOT] ?: 0) + 1
      prefs[Keys.HANG_SOLVED] = (prefs[Keys.HANG_SOLVED] ?: 0) + wordsSolved
      prefs[Keys.HANG_MISSED] = (prefs[Keys.HANG_MISSED] ?: 0) + wordsMissed
      if (isHostCustom) prefs[Keys.HANG_HOST] = (prefs[Keys.HANG_HOST] ?: 0) + 1
      val prevStreak = prefs[Keys.HANG_STREAK] ?: 0
      if (bestStreak > prevStreak) prefs[Keys.HANG_STREAK] = bestStreak
      if (playStyle == HangmanPlayStyle.COMPETITIVE_2P) {
        when (winnerPlayer) {
          1 -> prefs[Keys.HANG_P1] = (prefs[Keys.HANG_P1] ?: 0) + 1
          2 -> prefs[Keys.HANG_P2] = (prefs[Keys.HANG_P2] ?: 0) + 1
        }
      }
    }
    val hangName = when {
      playStyle == HangmanPlayStyle.COOP_2P -> "CO-OP TEAM"
      winnerPlayer == 2 -> LeaderboardStore.p2Name
      else -> LeaderboardStore.p1Name
    }
    LeaderboardStore.recordScore(ArcadeGame.HANGMAN, hangName, maxOf(1, maxOf(bestStreak, wordsSolved)), playStyle.displayName, "$wordsSolved solved")
  }

  suspend fun saveWheelFortuneSettings(settings: WheelFortuneSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.WHEEL_MODE] = settings.gameMode.name
      prefs[Keys.WHEEL_CAT] = settings.category.name
      prefs[Keys.WHEEL_ROUNDS] = settings.targetRounds
      prefs[Keys.WHEEL_PAL] = settings.paletteId.name
      prefs[Keys.WHEEL_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.WHEEL_SOUND] = settings.soundEnabled
      prefs[Keys.WHEEL_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordWheelFortuneResult(
    winnerIsP1: Boolean?,
    gameMode: GameMode,
    puzzlesSolved: Int,
    bestBankInMatch: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.WHEEL_TOT] = (prefs[Keys.WHEEL_TOT] ?: 0) + 1
      prefs[Keys.WHEEL_SOLVED] = (prefs[Keys.WHEEL_SOLVED] ?: 0) + puzzlesSolved
      val prevHigh = prefs[Keys.WHEEL_HIGH] ?: 0
      if (bestBankInMatch > prevHigh) prefs[Keys.WHEEL_HIGH] = bestBankInMatch
      when (winnerIsP1) {
        true -> prefs[Keys.WHEEL_P1] = (prefs[Keys.WHEEL_P1] ?: 0) + 1
        false ->
          when (gameMode) {
            GameMode.ONE_PLAYER_CPU -> prefs[Keys.WHEEL_CPU] = (prefs[Keys.WHEEL_CPU] ?: 0) + 1
            GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.WHEEL_P2] = (prefs[Keys.WHEEL_P2] ?: 0) + 1
          }
        null -> Unit
      }
    }
    LeaderboardStore.recordMatchWinner(ArcadeGame.WHEEL_OF_FORTUNE, winnerIsP1, gameMode, maxOf(100, bestBankInMatch), detail = "$puzzlesSolved solved")
  }

  suspend fun saveAsteroidsSettings(settings: AsteroidsSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.AST_MODE] = settings.gameMode.name
      prefs[Keys.AST_VAR] = settings.variant.name
      prefs[Keys.AST_LIVES] = settings.sharedLives
      prefs[Keys.AST_GOAL] = settings.targetScore.name
      prefs[Keys.AST_PEN] = settings.deathPenalty
      prefs[Keys.AST_PAL] = settings.paletteId.name
      prefs[Keys.AST_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.AST_SOUND] = settings.soundEnabled
      prefs[Keys.AST_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordAsteroidsResult(
    isCoop: Boolean,
    gameMode: GameMode,
    winnerIsP1: Boolean?,
    coopScore: Int,
    waveReached: Int,
    rocksDestroyed: Int,
  ) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.AST_TOT] = (prefs[Keys.AST_TOT] ?: 0) + 1
      prefs[Keys.AST_ROCKS] = (prefs[Keys.AST_ROCKS] ?: 0) + rocksDestroyed
      val prevWave = prefs[Keys.AST_BEST_WAVE] ?: 0
      if (waveReached > prevWave) prefs[Keys.AST_BEST_WAVE] = waveReached
      if (isCoop) {
        val prevHigh = prefs[Keys.AST_COOP_HIGH] ?: 0
        if (coopScore > prevHigh) prefs[Keys.AST_COOP_HIGH] = coopScore
      } else {
        when (winnerIsP1) {
          true -> prefs[Keys.AST_P1] = (prefs[Keys.AST_P1] ?: 0) + 1
          false ->
            when (gameMode) {
              GameMode.ONE_PLAYER_CPU -> prefs[Keys.AST_CPU] = (prefs[Keys.AST_CPU] ?: 0) + 1
            GameMode.TWO_PLAYER_LOCAL -> prefs[Keys.AST_P2] = (prefs[Keys.AST_P2] ?: 0) + 1
            }
          null -> Unit
        }
      }
    }
    val astScore = maxOf(coopScore, waveReached * 250 + rocksDestroyed * 25)
    if (isCoop) {
      LeaderboardStore.recordScore(ArcadeGame.ASTEROIDS, "CO-OP SQUAD", astScore, "CO-OP", "Wave $waveReached")
    } else {
      LeaderboardStore.recordMatchWinner(ArcadeGame.ASTEROIDS, winnerIsP1, gameMode, astScore, "SCORE RACE", "Wave $waveReached")
    }
  }

  suspend fun saveBalloonArcherySettings(settings: BalloonArcherySettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOW_MP] = settings.multiplayerMode.name
      prefs[Keys.BOW_SETUP] = settings.playerSetup.name
      prefs[Keys.BOW_DUR] = settings.roundDuration.name
      prefs[Keys.BOW_WIND] = settings.windEnabled
      prefs[Keys.BOW_PAL] = settings.paletteId.name
      prefs[Keys.BOW_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.BOW_SOUND] = settings.soundEnabled
      prefs[Keys.BOW_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordBalloonArcheryResult(
    multiplayerMode: BalloonMultiplayerMode,
    playerSetup: BalloonPlayerSetup,
    p1Score: Int,
    p2Score: Int,
    winnerPlayer: Int?,
    totalPoppedInMatch: Int,
    bestMultiPopInMatch: Int,
  ) {
    val bestScore = maxOf(p1Score, p2Score)
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.BOW_TOT] = (prefs[Keys.BOW_TOT] ?: 0) + 1
      prefs[Keys.BOW_POPPED] = (prefs[Keys.BOW_POPPED] ?: 0) + totalPoppedInMatch
      val prevHigh = prefs[Keys.BOW_HIGH] ?: 0
      if (bestScore > prevHigh) prefs[Keys.BOW_HIGH] = bestScore
      val prevMulti = prefs[Keys.BOW_MULTI] ?: 0
      if (bestMultiPopInMatch > prevMulti) prefs[Keys.BOW_MULTI] = bestMultiPopInMatch
      if (playerSetup != BalloonPlayerSetup.SOLO_HIGHSCORE) {
        when (winnerPlayer) {
          1 -> prefs[Keys.BOW_P1] = (prefs[Keys.BOW_P1] ?: 0) + 1
          2 -> {
            if (playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU) {
              prefs[Keys.BOW_CPU] = (prefs[Keys.BOW_CPU] ?: 0) + 1
            } else {
              prefs[Keys.BOW_P2] = (prefs[Keys.BOW_P2] ?: 0) + 1
            }
          }
        }
      }
    }
    val modeLabel =
      when (playerSetup) {
        BalloonPlayerSetup.SOLO_HIGHSCORE -> "SOLO"
        BalloonPlayerSetup.ONE_PLAYER_CPU ->
          if (multiplayerMode == BalloonMultiplayerMode.SPLIT_SCREEN) "SPLIT vs CPU" else "TURNS vs CPU"
        BalloonPlayerSetup.TWO_PLAYER_LOCAL ->
          if (multiplayerMode == BalloonMultiplayerMode.SPLIT_SCREEN) "2P SPLIT" else "2P TURNS"
      }
    if (playerSetup == BalloonPlayerSetup.SOLO_HIGHSCORE) {
      LeaderboardStore.recordScore(
        game = ArcadeGame.BALLOON_ARCHERY,
        playerName = LeaderboardStore.p1Name,
        score = p1Score,
        modeTag = modeLabel,
        detail = "$totalPoppedInMatch popped",
      )
    } else {
      LeaderboardStore.recordDualScores(
        game = ArcadeGame.BALLOON_ARCHERY,
        p1Score = p1Score,
        p2Score = p2Score,
        isP2Human = playerSetup == BalloonPlayerSetup.TWO_PLAYER_LOCAL,
        modeTag = modeLabel,
        p1Detail = "P1",
        p2Detail = if (playerSetup == BalloonPlayerSetup.TWO_PLAYER_LOCAL) "P2" else "CPU",
      )
    }
  }

  suspend fun savePongSettings(settings: PongSettings) {
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.PONG_MODE] = settings.mode.name
      prefs[Keys.PONG_TARGET] = settings.targetScore.name
      prefs[Keys.PONG_POWERUPS] = settings.powerUpsEnabled
      prefs[Keys.PONG_PAL] = settings.paletteId.name
      prefs[Keys.PONG_DIFF] = settings.cpuDifficulty.name
      prefs[Keys.PONG_SOUND] = settings.soundEnabled
      prefs[Keys.PONG_HAPTICS] = settings.hapticsEnabled
    }
  }

  suspend fun recordPongResult(
    mode: PongMode,
    winnerIsP1: Boolean,
    p1Score: Int,
    p2Score: Int,
    soloPoints: Int,
    bestRally: Int,
  ) {
    val computedScore =
      if (mode == PongMode.SOLO_RALLY) soloPoints
      else maxOf(p1Score, p2Score) * 100 + bestRally * 15
    context.crossfireDataStore.edit { prefs ->
      prefs[Keys.PONG_TOT] = (prefs[Keys.PONG_TOT] ?: 0) + 1
      val prevRally = prefs[Keys.PONG_RALLY] ?: 0
      if (bestRally > prevRally) prefs[Keys.PONG_RALLY] = bestRally
      val prevHigh = prefs[Keys.PONG_HIGH] ?: 0
      if (computedScore > prevHigh) prefs[Keys.PONG_HIGH] = computedScore
      if (mode != PongMode.SOLO_RALLY) {
        if (winnerIsP1) {
          prefs[Keys.PONG_P1] = (prefs[Keys.PONG_P1] ?: 0) + 1
        } else if (mode == PongMode.TWO_PLAYER_LOCAL) {
          prefs[Keys.PONG_P2] = (prefs[Keys.PONG_P2] ?: 0) + 1
        } else {
          prefs[Keys.PONG_CPU] = (prefs[Keys.PONG_CPU] ?: 0) + 1
        }
      }
    }
    if (mode == PongMode.SOLO_RALLY) {
      LeaderboardStore.recordScore(
        game = ArcadeGame.PONG,
        playerName = LeaderboardStore.p1Name,
        score = soloPoints,
        modeTag = "ENDLESS RALLY",
        detail = "Best rally $bestRally",
      )
    } else {
      val gm = if (mode == PongMode.TWO_PLAYER_LOCAL) GameMode.TWO_PLAYER_LOCAL else GameMode.ONE_PLAYER_CPU
      LeaderboardStore.recordMatchWinner(
        game = ArcadeGame.PONG,
        winnerIsP1 = winnerIsP1,
        gameMode = gm,
        score = computedScore,
        modeTag = if (mode == PongMode.TWO_PLAYER_LOCAL) "2P DUEL" else "1P vs CPU",
        detail = "$p1Score–$p2Score · Rally $bestRally",
      )
    }
  }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
    if (raw == null) return default
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
  }
}
