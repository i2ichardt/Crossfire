package com.example.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.model.ArcadeGame
import com.example.suite.arcade.AirHockeyGameHost
import com.example.suite.arcade.BrickBreakerGameHost
import com.example.suite.arcade.CentipedeGameHost
import com.example.suite.arcade.LightCyclesGameHost
import com.example.suite.arcade.MazeChompGameHost
import com.example.suite.arcade.MissileCommandGameHost
import com.example.suite.arcade.PinballGameHost
import com.example.suite.arcade.SnakeArenaGameHost
import com.example.suite.board.BattleshipGameHost
import com.example.suite.board.BlackjackGameHost
import com.example.suite.board.DiceRoyaleGameHost
import com.example.suite.board.MancalaGameHost
import com.example.suite.board.Merge2048GameHost
import com.example.suite.board.PipeFlowGameHost
import com.example.suite.board.ReversiGameHost
import com.example.suite.board.SudokuBlitzGameHost
import com.example.suite.board.WildStackGameHost
import com.example.suite.board.WordBlitzGameHost
import com.example.suite.party.BombSquadGameHost
import com.example.suite.party.BuzzerTriviaGameHost
import com.example.suite.party.TowerStackGameHost
import com.example.suite.party.TugOfWarGameHost
import com.example.suite.racing.BumperArenaGameHost
import com.example.suite.racing.DriftGpGameHost
import com.example.suite.racing.HillClimbGameHost
import com.example.suite.racing.SlotCarGameHost
import com.example.suite.racing.SubmarineRunGameHost
import com.example.suite.coop.BalloonKeepyUppyGameHost
import com.example.suite.coop.CanoeRapidsGameHost
import com.example.suite.coop.CoasterBalanceGameHost
import com.example.suite.coop.FireworksFinaleGameHost
import com.example.suite.coop.GhostFlashlightGameHost
import com.example.suite.coop.IceCreamStackGameHost
import com.example.suite.coop.ParachuteCatchGameHost
import com.example.suite.coop.ParadeBandGameHost
import com.example.suite.coop.RobotWalkGameHost
import com.example.suite.coop.SnackTossGameHost
import com.example.suite.coop.TandemSubGameHost
import com.example.suite.coop.TrainBridgeGameHost
import com.example.suite.sports.BilliardsGameHost
import com.example.suite.sports.Darts501GameHost
import com.example.suite.sports.SumoPushGameHost
import com.example.suite.tilt.BlindMazeGuideGameHost
import com.example.suite.tilt.BubbleCarrierGameHost
import com.example.suite.tilt.MetalDetectorGameHost
import com.example.suite.tilt.SafeCrackerGameHost
import com.example.suite.party2.BookSquirmGameHost
import com.example.suite.party2.CritterCountGameHost
import com.example.suite.party2.FaceMirrorGameHost
import com.example.suite.party2.FlagFakeoutGameHost
import com.example.suite.party2.HexHeatGameHost
import com.example.suite.party2.MicroBlitzGameHost
import com.example.suite.party2.SprintMashGameHost

/**
 * Unified host dispatcher for the 15 Arcade Suite expansion games.
 */
@Composable
fun SuiteGameHost(game: ArcadeGame, onBackToPicker: () -> Unit) {
  when (game) {
    ArcadeGame.BRICK_BREAKER -> BrickBreakerGameHost(onBackToPicker)
    ArcadeGame.LIGHT_CYCLES -> LightCyclesGameHost(onBackToPicker)
    ArcadeGame.AIR_HOCKEY -> AirHockeyGameHost(onBackToPicker)
    ArcadeGame.PINBALL -> PinballGameHost(onBackToPicker)
    ArcadeGame.MAZE_CHOMP -> MazeChompGameHost(onBackToPicker)
    ArcadeGame.SLOT_CAR -> SlotCarGameHost(onBackToPicker)
    ArcadeGame.BUMPER_ARENA -> BumperArenaGameHost(onBackToPicker)
    ArcadeGame.HILL_CLIMB -> HillClimbGameHost(onBackToPicker)
    ArcadeGame.BATTLESHIP -> BattleshipGameHost(onBackToPicker)
    ArcadeGame.DICE_ROYALE -> DiceRoyaleGameHost(onBackToPicker)
    ArcadeGame.REVERSI -> ReversiGameHost(onBackToPicker)
    ArcadeGame.WORD_BLITZ -> WordBlitzGameHost(onBackToPicker)
    ArcadeGame.TOWER_STACK -> TowerStackGameHost(onBackToPicker)
    ArcadeGame.BUZZER_TRIVIA -> BuzzerTriviaGameHost(onBackToPicker)
    ArcadeGame.BOMB_SQUAD -> BombSquadGameHost(onBackToPicker)
    ArcadeGame.SNAKE_ARENA -> SnakeArenaGameHost(onBackToPicker)
    ArcadeGame.MISSILE_COMMAND -> MissileCommandGameHost(onBackToPicker)
    ArcadeGame.CENTIPEDE -> CentipedeGameHost(onBackToPicker)
    ArcadeGame.DRIFT_GP -> DriftGpGameHost(onBackToPicker)
    ArcadeGame.SUBMARINE_RUN -> SubmarineRunGameHost(onBackToPicker)
    ArcadeGame.BILLIARDS -> BilliardsGameHost(onBackToPicker)
    ArcadeGame.DARTS_501 -> Darts501GameHost(onBackToPicker)
    ArcadeGame.SUMO_PUSH -> SumoPushGameHost(onBackToPicker)
    ArcadeGame.BLACKJACK -> BlackjackGameHost(onBackToPicker)
    ArcadeGame.MANCALA -> MancalaGameHost(onBackToPicker)
    ArcadeGame.WILD_STACK -> WildStackGameHost(onBackToPicker)
    ArcadeGame.MERGE_2048 -> Merge2048GameHost(onBackToPicker)
    ArcadeGame.SUDOKU_BLITZ -> SudokuBlitzGameHost(onBackToPicker)
    ArcadeGame.PIPE_FLOW -> PipeFlowGameHost(onBackToPicker)
    ArcadeGame.TUG_OF_WAR -> TugOfWarGameHost(onBackToPicker)
    ArcadeGame.CANOE_RAPIDS -> CanoeRapidsGameHost(onBackToPicker)
    ArcadeGame.ROBOT_WALK -> RobotWalkGameHost(onBackToPicker)
    ArcadeGame.PARACHUTE_CATCH -> ParachuteCatchGameHost(onBackToPicker)
    ArcadeGame.BALLOON_KEEPY -> BalloonKeepyUppyGameHost(onBackToPicker)
    ArcadeGame.COASTER_BALANCE -> CoasterBalanceGameHost(onBackToPicker)
    ArcadeGame.ICE_CREAM_STACK -> IceCreamStackGameHost(onBackToPicker)
    ArcadeGame.FIREWORKS_FINALE -> FireworksFinaleGameHost(onBackToPicker)
    ArcadeGame.SNACK_TOSS -> SnackTossGameHost(onBackToPicker)
    ArcadeGame.GHOST_FLASHLIGHT -> GhostFlashlightGameHost(onBackToPicker)
    ArcadeGame.TRAIN_BRIDGE -> TrainBridgeGameHost(onBackToPicker)
    ArcadeGame.TANDEM_SUB -> TandemSubGameHost(onBackToPicker)
    ArcadeGame.PARADE_BAND -> ParadeBandGameHost(onBackToPicker)
    ArcadeGame.BLIND_MAZE_GUIDE -> BlindMazeGuideGameHost(onBackToPicker)
    ArcadeGame.SAFE_CRACKER -> SafeCrackerGameHost(onBackToPicker)
    ArcadeGame.BUBBLE_CARRIER -> BubbleCarrierGameHost(onBackToPicker)
    ArcadeGame.METAL_DETECTOR -> MetalDetectorGameHost(onBackToPicker)
    ArcadeGame.BOOK_SQUIRM -> BookSquirmGameHost(onBackToPicker)
    ArcadeGame.HEX_HEAT -> HexHeatGameHost(onBackToPicker)
    ArcadeGame.FLAG_FAKEOUT -> FlagFakeoutGameHost(onBackToPicker)
    ArcadeGame.SPRINT_MASH -> SprintMashGameHost(onBackToPicker)
    ArcadeGame.CRITTER_COUNT -> CritterCountGameHost(onBackToPicker)
    ArcadeGame.FACE_MIRROR -> FaceMirrorGameHost(onBackToPicker)
    ArcadeGame.MICRO_BLITZ -> MicroBlitzGameHost(onBackToPicker)
    else -> onBackToPicker()
  }
}

/**
 * App Store-style illustrated preview badge rendered on Arcade Hub picker cards
 * for every Arcade Suite game, backed by [SuiteBadgeTile] so each icon faithfully
 * matches its live in-game artwork.
 */
@Composable
fun SuitePreviewBadge(
  game: ArcadeGame,
  accent: Color,
  secondary: Color,
  modifier: Modifier = Modifier,
) {
  SuiteBadgeTile(
    game = game,
    accent = accent,
    secondary = secondary,
    modifier = modifier,
  )
}
