package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.MatchScreen
import com.example.ui.BaseDefenseViewModel
import com.example.ui.CheckersViewModel
import com.example.ui.CombatViewModel
import com.example.ui.ConnectFourViewModel
import com.example.ui.CrossfireViewModel
import com.example.ui.DotLinkViewModel
import com.example.ui.DotsBoxesViewModel
import com.example.ui.FlickShuffleViewModel
import com.example.ui.FlickSoccerViewModel
import com.example.ui.HoldSteadyViewModel
import com.example.ui.NascarViewModel
import com.example.ui.RoadRunnerViewModel
import com.example.ui.RobotBoxingViewModel
import com.example.ui.SandDrainViewModel
import com.example.ui.ScratchRaceViewModel
import com.example.ui.SlingPuckViewModel
import com.example.ui.SlingshotSiegeViewModel
import com.example.ui.SolitaireViewModel
import com.example.ui.TicTacToeViewModel
import com.example.ui.CornholeViewModel
import com.example.ui.GauntletViewModel
import com.example.ui.InvadersViewModel
import com.example.ui.MotoCrossViewModel
import com.example.ui.PlumberDashViewModel
import com.example.ui.RedLightViewModel
import com.example.ui.SimonBlitzViewModel
import com.example.ui.SnapMatchViewModel
import com.example.ui.WoodenMazeViewModel
import com.example.ui.FoosKickViewModel
import com.example.ui.GalleryViewModel
import com.example.ui.MinesweeperViewModel
import com.example.ui.BistroViewModel
import com.example.ui.DerbyViewModel
import com.example.ui.FroggerViewModel
import com.example.ui.FruitSliceViewModel
import com.example.ui.HarvestViewModel
import com.example.ui.SlidePuzzleViewModel
import com.example.ui.ZipperViewModel
import com.example.ui.ColorNumberViewModel
import com.example.ui.MirrorLaserViewModel
import com.example.ui.MiniGolfViewModel
import com.example.ui.BowlingViewModel
import com.example.ui.MemoryMatchViewModel
import com.example.ui.KingGuardViewModel
import com.example.ui.FiveCardMontyViewModel
import com.example.ui.BossBarrageViewModel
import com.example.ui.FloorDropViewModel
import com.example.ui.GuitarDuelViewModel
import com.example.ui.GateRushViewModel
import com.example.ui.JumpRopeViewModel
import com.example.ui.EggHuntViewModel
import com.example.ui.SkeeballViewModel
import com.example.ui.LawnMowerViewModel
import com.example.ui.ChessViewModel
import com.example.ui.FlappyViewModel
import com.example.ui.CraftBenchViewModel
import com.example.ui.ArcadeHoopsViewModel
import com.example.ui.CoinPusherViewModel
import com.example.ui.WhackMoleViewModel
import com.example.ui.HangmanViewModel
import com.example.ui.WheelFortuneViewModel
import com.example.ui.AsteroidsViewModel
import com.example.ui.BalloonArcheryViewModel
import com.example.ui.PongViewModel
import com.example.ui.arena.GameArenaScreen
import com.example.ui.basedefense.BaseDefenseArenaScreen
import com.example.ui.basedefense.BaseDefenseHowToPlayDialog
import com.example.ui.basedefense.BaseDefenseLobbyScreen
import com.example.ui.basedefense.BaseDefensePauseModal
import com.example.ui.basedefense.BaseDefenseVictoryModal
import com.example.ui.combat.CombatArenaScreen
import com.example.ui.combat.CombatHowToPlayDialog
import com.example.ui.combat.CombatLobbyScreen
import com.example.ui.combat.CombatPauseModal
import com.example.ui.combat.CombatVictoryModal
import com.example.ui.holdsteady.HoldSteadyArenaScreen
import com.example.ui.holdsteady.HoldSteadyHowToPlayDialog
import com.example.ui.holdsteady.HoldSteadyLobbyScreen
import com.example.ui.holdsteady.HoldSteadyPauseModal
import com.example.ui.holdsteady.HoldSteadyVictoryModal
import com.example.ui.hub.CheckersHost
import com.example.ui.hub.ConnectFourHost
import com.example.ui.hub.CornholeHost
import com.example.ui.hub.DotLinkHost
import com.example.ui.hub.DotsBoxesHost
import com.example.ui.hub.FlickShuffleHost
import com.example.ui.hub.FlickSoccerHost
import com.example.ui.hub.GamePickerScreen
import com.example.ui.hub.GauntletHost
import com.example.ui.hub.HubStatsBundle
import com.example.ui.hub.InvadersHost
import com.example.ui.hub.MotoCrossHost
import com.example.ui.hub.PlumberDashHost
import com.example.ui.hub.PongHost
import com.example.ui.hub.RedLightHost
import com.example.ui.hub.RoadRunnerHost
import com.example.ui.hub.RobotBoxingHost
import com.example.ui.hub.SandDrainHost
import com.example.ui.hub.ScratchRaceHost
import com.example.ui.hub.SimonBlitzHost
import com.example.ui.hub.SlingPuckHost
import com.example.ui.hub.SlingshotSiegeHost
import com.example.ui.hub.SnapMatchHost
import com.example.ui.hub.SolitaireHost
import com.example.ui.hub.TicTacToeHost
import com.example.ui.hub.WoodenMazeHost
import com.example.ui.hub.FoosKickHost
import com.example.ui.hub.GalleryHost
import com.example.ui.hub.MinesweeperHost
import com.example.ui.hub.BistroHost
import com.example.ui.hub.DerbyHost
import com.example.ui.hub.FroggerHost
import com.example.ui.hub.FruitSliceHost
import com.example.ui.hub.HarvestHost
import com.example.ui.hub.SlidePuzzleHost
import com.example.ui.hub.ZipperHost
import com.example.ui.hub.ColorNumberHost
import com.example.ui.hub.MirrorLaserHost
import com.example.ui.hub.MiniGolfHost
import com.example.ui.hub.BowlingHost
import com.example.ui.hub.MemoryMatchHost
import com.example.ui.hub.KingGuardHost
import com.example.ui.hub.FiveCardMontyHost
import com.example.ui.hub.BossBarrageHost
import com.example.ui.hub.FloorDropHost
import com.example.ui.hub.GuitarDuelHost
import com.example.ui.hub.GateRushHost
import com.example.ui.hub.JumpRopeHost
import com.example.ui.hub.EggHuntHost
import com.example.ui.hub.SkeeballHost
import com.example.ui.hub.LawnMowerHost
import com.example.ui.hub.ChessHost
import com.example.ui.hub.FlappyHost
import com.example.ui.hub.CraftBenchHost
import com.example.ui.hub.ArcadeHoopsHost
import com.example.ui.hub.CoinPusherHost
import com.example.ui.hub.WhackMoleHost
import com.example.ui.hub.HangmanHost
import com.example.ui.hub.WheelFortuneHost
import com.example.ui.hub.AsteroidsHost
import com.example.ui.hub.BalloonArcheryHost
import com.example.ui.leaderboard.GameLeaderboardDialog
import com.example.ui.leaderboard.NewHighScoreToastBanner
import com.example.ui.leaderboard.careerSummaryFor
import com.example.ui.lobby.LobbyScreen
import com.example.ui.modals.HowToPlayDialog
import com.example.ui.modals.PauseModalOverlay
import com.example.ui.modals.VictoryModalOverlay
import com.example.ui.nascar.NascarArenaScreen
import com.example.ui.nascar.NascarHowToPlayDialog
import com.example.ui.nascar.NascarLobbyScreen
import com.example.ui.nascar.NascarPauseModal
import com.example.ui.nascar.NascarVictoryModal
import com.example.ui.theme.CrossfireDuelTheme
import com.example.ui.hub.HubPreferences
import com.example.ui.parallax.DeviceTiltHost
import com.example.ui.parallax.MotionPreferences
import com.example.ui.parallax.ParallaxStage

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    MotionPreferences.init(applicationContext)
    HubPreferences.init(applicationContext)
    LeaderboardStore.init(applicationContext)
    com.example.suite.SuiteStatsStore.init(applicationContext)
    com.example.suite.SuiteParkPrefs.init(applicationContext)
    setContent {
      var activeGame by rememberSaveable { mutableStateOf(ArcadeGame.PICKER) }
      var toastLeaderboardGameName by rememberSaveable { mutableStateOf<String?>(null) }

      val crossfireVm: CrossfireViewModel = viewModel()
      val crossfireSettings by crossfireVm.settings.collectAsStateWithLifecycle()
      val crossfireStats by crossfireVm.stats.collectAsStateWithLifecycle()
      val crossfireScreen by crossfireVm.screenState.collectAsStateWithLifecycle()
      val crossfireCountdown by crossfireVm.countdownText.collectAsStateWithLifecycle()
      val crossfireSnapshot by crossfireVm.arenaSnapshot.collectAsStateWithLifecycle()
      val crossfireTextures by crossfireVm.textures.collectAsStateWithLifecycle()
      val crossfireHowToPlay by crossfireVm.showHowToPlay.collectAsStateWithLifecycle()

      val combatVm: CombatViewModel = viewModel()
      val combatSettings by combatVm.settings.collectAsStateWithLifecycle()
      val combatStats by combatVm.stats.collectAsStateWithLifecycle()
      val combatScreen by combatVm.screenState.collectAsStateWithLifecycle()
      val combatCountdown by combatVm.countdownText.collectAsStateWithLifecycle()
      val combatSnapshot by combatVm.combatSnapshot.collectAsStateWithLifecycle()
      val combatHowToPlay by combatVm.showHowToPlay.collectAsStateWithLifecycle()

      val nascarVm: NascarViewModel = viewModel()
      val nascarSettings by nascarVm.settings.collectAsStateWithLifecycle()
      val nascarStats by nascarVm.stats.collectAsStateWithLifecycle()
      val nascarScreen by nascarVm.screenState.collectAsStateWithLifecycle()
      val nascarCountdown by nascarVm.countdownText.collectAsStateWithLifecycle()
      val nascarSnapshot by nascarVm.snapshot.collectAsStateWithLifecycle()
      val nascarHowToPlay by nascarVm.showHowToPlay.collectAsStateWithLifecycle()

      val baseDefenseVm: BaseDefenseViewModel = viewModel()
      val baseDefenseSettings by baseDefenseVm.settings.collectAsStateWithLifecycle()
      val baseDefenseStats by baseDefenseVm.stats.collectAsStateWithLifecycle()
      val baseDefenseScreen by baseDefenseVm.screenState.collectAsStateWithLifecycle()
      val baseDefenseCountdown by baseDefenseVm.countdownText.collectAsStateWithLifecycle()
      val baseDefenseSnapshot by baseDefenseVm.snapshot.collectAsStateWithLifecycle()
      val baseDefenseHowToPlay by baseDefenseVm.showHowToPlay.collectAsStateWithLifecycle()

      val holdVm: HoldSteadyViewModel = viewModel()
      val holdSettings by holdVm.settings.collectAsStateWithLifecycle()
      val holdStats by holdVm.stats.collectAsStateWithLifecycle()
      val holdScreen by holdVm.screenState.collectAsStateWithLifecycle()
      val holdMetrics by holdVm.metrics.collectAsStateWithLifecycle()
      val holdHowToPlay by holdVm.showHowToPlay.collectAsStateWithLifecycle()

      val roadVm: RoadRunnerViewModel = viewModel()
      val roadStats by roadVm.stats.collectAsStateWithLifecycle()
      val botVm: RobotBoxingViewModel = viewModel()
      val botStats by botVm.stats.collectAsStateWithLifecycle()
      val solVm: SolitaireViewModel = viewModel()
      val solStats by solVm.stats.collectAsStateWithLifecycle()
      val sandVm: SandDrainViewModel = viewModel()
      val sandStats by sandVm.stats.collectAsStateWithLifecycle()
      val cf4Vm: ConnectFourViewModel = viewModel()
      val cf4Stats by cf4Vm.stats.collectAsStateWithLifecycle()
      val chkVm: CheckersViewModel = viewModel()
      val chkStats by chkVm.stats.collectAsStateWithLifecycle()
      val tttVm: TicTacToeViewModel = viewModel()
      val tttStats by tttVm.stats.collectAsStateWithLifecycle()
      val dabVm: DotsBoxesViewModel = viewModel()
      val dabStats by dabVm.stats.collectAsStateWithLifecycle()
      val linkVm: DotLinkViewModel = viewModel()
      val linkStats by linkVm.stats.collectAsStateWithLifecycle()
      val scratchVm: ScratchRaceViewModel = viewModel()
      val scratchStats by scratchVm.stats.collectAsStateWithLifecycle()
      val shuffleVm: FlickShuffleViewModel = viewModel()
      val shuffleStats by shuffleVm.stats.collectAsStateWithLifecycle()
      val soccerVm: FlickSoccerViewModel = viewModel()
      val soccerStats by soccerVm.stats.collectAsStateWithLifecycle()
      val siegeVm: SlingshotSiegeViewModel = viewModel()
      val siegeStats by siegeVm.stats.collectAsStateWithLifecycle()
      val slingPuckVm: SlingPuckViewModel = viewModel()
      val slingPuckStats by slingPuckVm.stats.collectAsStateWithLifecycle()
      val plumberVm: PlumberDashViewModel = viewModel()
      val plumberStats by plumberVm.stats.collectAsStateWithLifecycle()
      val redLightVm: RedLightViewModel = viewModel()
      val redLightStats by redLightVm.stats.collectAsStateWithLifecycle()
      val simonVm: SimonBlitzViewModel = viewModel()
      val simonStats by simonVm.stats.collectAsStateWithLifecycle()
      val cornholeVm: CornholeViewModel = viewModel()
      val cornholeStats by cornholeVm.stats.collectAsStateWithLifecycle()
      val gauntletVm: GauntletViewModel = viewModel()
      val gauntletStats by gauntletVm.stats.collectAsStateWithLifecycle()
      val invadersVm: InvadersViewModel = viewModel()
      val invadersStats by invadersVm.stats.collectAsStateWithLifecycle()
      val snapVm: SnapMatchViewModel = viewModel()
      val snapStats by snapVm.stats.collectAsStateWithLifecycle()
      val mazeVm: WoodenMazeViewModel = viewModel()
      val mazeStats by mazeVm.stats.collectAsStateWithLifecycle()
      val motoVm: MotoCrossViewModel = viewModel()
      val motoStats by motoVm.stats.collectAsStateWithLifecycle()
      val foosVm: FoosKickViewModel = viewModel()
      val foosStats by foosVm.stats.collectAsStateWithLifecycle()
      val mineVm: MinesweeperViewModel = viewModel()
      val mineStats by mineVm.stats.collectAsStateWithLifecycle()
      val galVm: GalleryViewModel = viewModel()
      val galStats by galVm.stats.collectAsStateWithLifecycle()
      val zipVm: ZipperViewModel = viewModel()
      val zipStats by zipVm.stats.collectAsStateWithLifecycle()
      val fruitVm: FruitSliceViewModel = viewModel()
      val fruitStats by fruitVm.stats.collectAsStateWithLifecycle()
      val derbyVm: DerbyViewModel = viewModel()
      val derbyStats by derbyVm.stats.collectAsStateWithLifecycle()
      val froggerVm: FroggerViewModel = viewModel()
      val froggerStats by froggerVm.stats.collectAsStateWithLifecycle()
      val bistroVm: BistroViewModel = viewModel()
      val bistroStats by bistroVm.stats.collectAsStateWithLifecycle()
      val harvestVm: HarvestViewModel = viewModel()
      val harvestStats by harvestVm.stats.collectAsStateWithLifecycle()
      val slideVm: SlidePuzzleViewModel = viewModel()
      val slideStats by slideVm.stats.collectAsStateWithLifecycle()
      val colorNumberVm: ColorNumberViewModel = viewModel()
      val colorNumberStats by colorNumberVm.stats.collectAsStateWithLifecycle()
      val mirrorVm: MirrorLaserViewModel = viewModel()
      val mirrorStats by mirrorVm.stats.collectAsStateWithLifecycle()
      val miniGolfVm: MiniGolfViewModel = viewModel()
      val miniGolfStats by miniGolfVm.stats.collectAsStateWithLifecycle()
      val bowlingVm: BowlingViewModel = viewModel()
      val bowlingStats by bowlingVm.stats.collectAsStateWithLifecycle()
      val memoryVm: MemoryMatchViewModel = viewModel()
      val memoryStats by memoryVm.stats.collectAsStateWithLifecycle()
      val kingGuardVm: KingGuardViewModel = viewModel()
      val kingGuardStats by kingGuardVm.stats.collectAsStateWithLifecycle()
      val montyVm: FiveCardMontyViewModel = viewModel()
      val montyStats by montyVm.stats.collectAsStateWithLifecycle()
      val bossBarrageVm: BossBarrageViewModel = viewModel()
      val bossBarrageStats by bossBarrageVm.stats.collectAsStateWithLifecycle()
      val floorDropVm: FloorDropViewModel = viewModel()
      val floorDropStats by floorDropVm.stats.collectAsStateWithLifecycle()
      val guitarDuelVm: GuitarDuelViewModel = viewModel()
      val guitarDuelStats by guitarDuelVm.stats.collectAsStateWithLifecycle()
      val gateRushVm: GateRushViewModel = viewModel()
      val gateRushStats by gateRushVm.stats.collectAsStateWithLifecycle()
      val jumpRopeVm: JumpRopeViewModel = viewModel()
      val jumpRopeStats by jumpRopeVm.stats.collectAsStateWithLifecycle()
      val eggHuntVm: EggHuntViewModel = viewModel()
      val eggHuntStats by eggHuntVm.stats.collectAsStateWithLifecycle()
      val skeeballVm: SkeeballViewModel = viewModel()
      val skeeballStats by skeeballVm.stats.collectAsStateWithLifecycle()
      val lawnMowerVm: LawnMowerViewModel = viewModel()
      val lawnMowerStats by lawnMowerVm.stats.collectAsStateWithLifecycle()
      val chessVm: ChessViewModel = viewModel()
      val chessStats by chessVm.stats.collectAsStateWithLifecycle()
      val flappyVm: FlappyViewModel = viewModel()
      val flappyStats by flappyVm.stats.collectAsStateWithLifecycle()
      val craftBenchVm: CraftBenchViewModel = viewModel()
      val craftBenchStats by craftBenchVm.stats.collectAsStateWithLifecycle()
      val arcadeHoopsVm: ArcadeHoopsViewModel = viewModel()
      val arcadeHoopsStats by arcadeHoopsVm.stats.collectAsStateWithLifecycle()
      val coinPusherVm: CoinPusherViewModel = viewModel()
      val coinPusherStats by coinPusherVm.stats.collectAsStateWithLifecycle()
      val whackMoleVm: WhackMoleViewModel = viewModel()
      val whackMoleStats by whackMoleVm.stats.collectAsStateWithLifecycle()
      val hangmanVm: HangmanViewModel = viewModel()
      val hangmanStats by hangmanVm.stats.collectAsStateWithLifecycle()
      val wheelFortuneVm: WheelFortuneViewModel = viewModel()
      val wheelFortuneStats by wheelFortuneVm.stats.collectAsStateWithLifecycle()
      val asteroidsVm: AsteroidsViewModel = viewModel()
      val asteroidsStats by asteroidsVm.stats.collectAsStateWithLifecycle()
      val balloonArcheryVm: BalloonArcheryViewModel = viewModel()
      val balloonArcheryStats by balloonArcheryVm.stats.collectAsStateWithLifecycle()
      val pongVm: PongViewModel = viewModel()
      val pongStats by pongVm.stats.collectAsStateWithLifecycle()

      // Frame loops for first 5 core games
      LaunchedEffect(activeGame, crossfireScreen) {
        if (activeGame == ArcadeGame.CROSSFIRE && crossfireScreen == MatchScreen.PLAYING) {
          var last = withFrameNanos { it }
          while (true) { val now = withFrameNanos { it }; crossfireVm.stepFrame((now - last) / 1e9f); last = now }
        }
      }
      LaunchedEffect(activeGame, combatScreen) {
        if (activeGame == ArcadeGame.COMBAT && combatScreen == MatchScreen.PLAYING) {
          var last = withFrameNanos { it }
          while (true) { val now = withFrameNanos { it }; combatVm.stepFrame((now - last) / 1e9f); last = now }
        }
      }
      LaunchedEffect(activeGame, nascarScreen) {
        if (activeGame == ArcadeGame.NASCAR && nascarScreen == MatchScreen.PLAYING) {
          var last = withFrameNanos { it }
          while (true) { val now = withFrameNanos { it }; nascarVm.stepFrame((now - last) / 1e9f); last = now }
        }
      }
      LaunchedEffect(activeGame, baseDefenseScreen) {
        if (activeGame == ArcadeGame.BASE_DEFENSE && baseDefenseScreen == MatchScreen.PLAYING) {
          var last = withFrameNanos { it }
          while (true) { val now = withFrameNanos { it }; baseDefenseVm.stepFrame((now - last) / 1e9f); last = now }
        }
      }
      LaunchedEffect(activeGame, holdScreen) {
        if (activeGame == ArcadeGame.HOLD_STEADY && holdScreen == MatchScreen.PLAYING) {
          var last = withFrameNanos { it }
          while (true) { val now = withFrameNanos { it }; holdVm.stepFrame((now - last) / 1e9f); last = now }
        }
      }

      // BackHandler for first 5 games (the 10 Host composables handle their own BackHandler)
      BackHandler(
        enabled =
          activeGame in
            setOf(
              ArcadeGame.CROSSFIRE,
              ArcadeGame.COMBAT,
              ArcadeGame.NASCAR,
              ArcadeGame.BASE_DEFENSE,
              ArcadeGame.HOLD_STEADY,
            ),
      ) {
        when (activeGame) {
          ArcadeGame.CROSSFIRE -> when (crossfireScreen) {
            MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> crossfireVm.pauseMatch()
            MatchScreen.PAUSED, MatchScreen.VICTORY -> crossfireVm.returnToLobby()
            MatchScreen.LOBBY -> activeGame = ArcadeGame.PICKER
          }
          ArcadeGame.COMBAT -> when (combatScreen) {
            MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> combatVm.pauseMatch()
            MatchScreen.PAUSED, MatchScreen.VICTORY -> combatVm.returnToLobby()
            MatchScreen.LOBBY -> activeGame = ArcadeGame.PICKER
          }
          ArcadeGame.NASCAR -> when (nascarScreen) {
            MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> nascarVm.pauseRace()
            MatchScreen.PAUSED, MatchScreen.VICTORY -> nascarVm.returnToLobby()
            MatchScreen.LOBBY -> activeGame = ArcadeGame.PICKER
          }
          ArcadeGame.BASE_DEFENSE -> when (baseDefenseScreen) {
            MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> baseDefenseVm.pauseMatch()
            MatchScreen.PAUSED, MatchScreen.VICTORY -> baseDefenseVm.returnToLobby()
            MatchScreen.LOBBY -> activeGame = ArcadeGame.PICKER
          }
          ArcadeGame.HOLD_STEADY -> when (holdScreen) {
            MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> holdVm.pauseMatch()
            MatchScreen.PAUSED, MatchScreen.VICTORY -> holdVm.returnToLobby()
            MatchScreen.LOBBY -> activeGame = ArcadeGame.PICKER
          }
          else -> Unit
        }
      }

      val resetAllToLobby = {
        crossfireVm.returnToLobby()
        combatVm.returnToLobby()
        nascarVm.returnToLobby()
        baseDefenseVm.returnToLobby()
        holdVm.returnToLobby()
        roadVm.returnToLobby()
        botVm.returnToLobby()
        solVm.returnToLobby()
        sandVm.returnToLobby()
        cf4Vm.returnToLobby()
        chkVm.returnToLobby()
        tttVm.returnToLobby()
        dabVm.returnToLobby()
        linkVm.returnToLobby()
        scratchVm.returnToLobby()
        shuffleVm.returnToLobby()
        soccerVm.returnToLobby()
        siegeVm.returnToLobby()
        slingPuckVm.returnToLobby()
        plumberVm.returnToLobby()
        redLightVm.returnToLobby()
        simonVm.returnToLobby()
        cornholeVm.returnToLobby()
        gauntletVm.returnToLobby()
        invadersVm.returnToLobby()
        snapVm.returnToLobby()
        mazeVm.returnToLobby()
        motoVm.returnToLobby()
        foosVm.returnToLobby()
        mineVm.returnToLobby()
        galVm.returnToLobby()
        zipVm.returnToLobby()
        fruitVm.returnToLobby()
        derbyVm.returnToLobby()
        froggerVm.returnToLobby()
        bistroVm.returnToLobby()
        harvestVm.returnToLobby()
        slideVm.returnToLobby()
        colorNumberVm.returnToLobby()
        mirrorVm.returnToLobby()
        miniGolfVm.returnToLobby()
        bowlingVm.returnToLobby()
        memoryVm.returnToLobby()
        kingGuardVm.returnToLobby()
        montyVm.returnToLobby()
        bossBarrageVm.returnToLobby()
        floorDropVm.returnToLobby()
        guitarDuelVm.returnToLobby()
        gateRushVm.returnToLobby()
        jumpRopeVm.returnToLobby()
        eggHuntVm.returnToLobby()
        skeeballVm.returnToLobby()
        lawnMowerVm.returnToLobby()
        chessVm.returnToLobby()
        flappyVm.returnToLobby()
        craftBenchVm.returnToLobby()
        arcadeHoopsVm.returnToLobby()
        coinPusherVm.returnToLobby()
        whackMoleVm.returnToLobby()
        hangmanVm.returnToLobby()
        wheelFortuneVm.returnToLobby()
        asteroidsVm.returnToLobby()
        balloonArcheryVm.returnToLobby()
        pongVm.returnToLobby()
      }

      CrossfireDuelTheme(arenaTheme = crossfireSettings.arenaTheme) {
        // Every game renders inside a gyroscope/accelerometer-driven 3D parallax stage.
        DeviceTiltHost { tiltModifier ->
        val inGame = activeGame != ArcadeGame.PICKER
        val hubStats =
          HubStatsBundle(
            crossfire = crossfireStats,
            combat = combatStats,
            nascar = nascarStats,
            baseDefense = baseDefenseStats,
            holdSteady = holdStats,
            roadRunner = roadStats,
            robotBoxing = botStats,
            solitaire = solStats,
            sandDrain = sandStats,
            connectFour = cf4Stats,
            checkers = chkStats,
            ticTacToe = tttStats,
            dotsBoxes = dabStats,
            dotLink = linkStats,
            scratchRace = scratchStats,
            flickShuffle = shuffleStats,
            flickSoccer = soccerStats,
            slingshotSiege = siegeStats,
            slingPuck = slingPuckStats,
            plumberDash = plumberStats,
            redLight = redLightStats,
            simonBlitz = simonStats,
            cornhole = cornholeStats,
            gauntlet = gauntletStats,
            invaders = invadersStats,
            snapMatch = snapStats,
            woodenMaze = mazeStats,
            motoCross = motoStats,
            foosKick = foosStats,
            minesweeper = mineStats,
            gallery = galStats,
            zipper = zipStats,
            fruitSlice = fruitStats,
            derby = derbyStats,
            frogger = froggerStats,
            bistro = bistroStats,
            harvest = harvestStats,
            slidePuzzle = slideStats,
            colorNumber = colorNumberStats,
            mirrorLaser = mirrorStats,
            miniGolf = miniGolfStats,
            bowling = bowlingStats,
            memoryMatch = memoryStats,
            kingGuard = kingGuardStats,
            fiveCardMonty = montyStats,
            bossBarrage = bossBarrageStats,
            floorDrop = floorDropStats,
            guitarDuel = guitarDuelStats,
            gateRush = gateRushStats,
            jumpRope = jumpRopeStats,
            eggHunt = eggHuntStats,
            skeeball = skeeballStats,
            lawnMower = lawnMowerStats,
            chess = chessStats,
            flappy = flappyStats,
            craftBench = craftBenchStats,
            arcadeHoops = arcadeHoopsStats,
            coinPusher = coinPusherStats,
            whackMole = whackMoleStats,
            hangman = hangmanStats,
            wheelFortune = wheelFortuneStats,
            asteroids = asteroidsStats,
            balloonArchery = balloonArcheryStats,
            pong = pongStats,
          )
        Box(Modifier.fillMaxSize()) {
        ParallaxStage(modifier = tiltModifier, rotateContent = inGame, showGlass = inGame) {
          when (activeGame) {
            ArcadeGame.PICKER -> {
              GamePickerScreen(
                stats = hubStats,
                onSelectGame = { target ->
                  HubPreferences.recordPlayed(target)
                  resetAllToLobby()
                  activeGame = target
                },
              )
            }

            ArcadeGame.CROSSFIRE -> {
              if (crossfireScreen == MatchScreen.LOBBY) {
                LobbyScreen(
                  settings = crossfireSettings,
                  stats = crossfireStats,
                  textures = crossfireTextures,
                  onUpdateSettings = crossfireVm::updateSettings,
                  onLaunchMatch = crossfireVm::launchMatch,
                  onBackToPicker = { activeGame = ArcadeGame.PICKER },
                  onOpenHowToPlay = crossfireVm::openHowToPlay,
                )
              } else {
                GameArenaScreen(
                  settings = crossfireSettings,
                  screenState = crossfireScreen,
                  countdownText = crossfireCountdown,
                  snapshot = crossfireSnapshot,
                  textures = crossfireTextures,
                  onP1AimChange = crossfireVm::onP1Aim,
                  onP1FireDown = crossfireVm::onP1FireDown,
                  onP1FireUp = crossfireVm::onP1FireUp,
                  onP2AimChange = crossfireVm::onP2Aim,
                  onP2FireDown = crossfireVm::onP2FireDown,
                  onP2FireUp = crossfireVm::onP2FireUp,
                  onPauseClick = crossfireVm::pauseMatch,
                )
                if (crossfireScreen == MatchScreen.PAUSED) {
                  PauseModalOverlay(
                    settings = crossfireSettings,
                    textures = crossfireTextures,
                    onSelectTheme = crossfireVm::updateLiveTheme,
                    onSelectPlayfield = crossfireVm::updateLivePlayfield,
                    onToggleSound = { crossfireVm.updateSettings(crossfireSettings.copy(soundEnabled = it)) },
                    onResume = crossfireVm::resumeMatch,
                    onRestart = crossfireVm::restartMatch,
                    onSetupHub = crossfireVm::returnToLobby,
                  )
                } else if (crossfireScreen == MatchScreen.VICTORY) {
                  VictoryModalOverlay(
                    gameMode = crossfireSettings.gameMode,
                    metrics = crossfireSnapshot.metrics,
                    onPlayAgain = crossfireVm::restartMatch,
                    onChangeMode = crossfireVm::returnToLobby,
                  )
                }
              }
              if (crossfireHowToPlay) HowToPlayDialog(onDismiss = crossfireVm::closeHowToPlay)
            }

            ArcadeGame.COMBAT -> {
              if (combatScreen == MatchScreen.LOBBY) {
                CombatLobbyScreen(
                  settings = combatSettings,
                  stats = combatStats,
                  onUpdateSettings = combatVm::updateSettings,
                  onLaunchMatch = combatVm::launchMatch,
                  onBackToPicker = { activeGame = ArcadeGame.PICKER },
                  onOpenHowToPlay = combatVm::openHowToPlay,
                )
              } else {
                CombatArenaScreen(
                  settings = combatSettings,
                  screenState = combatScreen,
                  countdownText = combatCountdown,
                  snapshot = combatSnapshot,
                  onP1StickChange = combatVm::onP1Stick,
                  onP1FireDown = combatVm::onP1FireDown,
                  onP1FireUp = combatVm::onP1FireUp,
                  onP2StickChange = combatVm::onP2Stick,
                  onP2FireDown = combatVm::onP2FireDown,
                  onP2FireUp = combatVm::onP2FireUp,
                  onPauseClick = combatVm::pauseMatch,
                )
                if (combatScreen == MatchScreen.PAUSED) {
                  CombatPauseModal(
                    settings = combatSettings,
                    onSelectPalette = combatVm::updateLivePalette,
                    onSelectMap = combatVm::updateLiveMap,
                    onToggleRicochet = { combatVm.updateSettings(combatSettings.copy(ricochetEnabled = it)) },
                    onToggleSound = { combatVm.updateSettings(combatSettings.copy(soundEnabled = it)) },
                    onResume = combatVm::resumeMatch,
                    onRestart = combatVm::restartMatch,
                    onSetupHub = combatVm::returnToLobby,
                  )
                } else if (combatScreen == MatchScreen.VICTORY) {
                  CombatVictoryModal(
                    gameMode = combatSettings.gameMode,
                    palette = combatSettings.paletteId,
                    metrics = combatSnapshot.metrics,
                    onPlayAgain = combatVm::restartMatch,
                    onChangeMode = combatVm::returnToLobby,
                  )
                }
              }
              if (combatHowToPlay) CombatHowToPlayDialog(combatSettings.paletteId, combatVm::closeHowToPlay)
            }

            ArcadeGame.NASCAR -> {
              if (nascarScreen == MatchScreen.LOBBY) {
                NascarLobbyScreen(
                  settings = nascarSettings,
                  stats = nascarStats,
                  onUpdateSettings = nascarVm::updateSettings,
                  onLaunchRace = nascarVm::launchRace,
                  onBackToPicker = { activeGame = ArcadeGame.PICKER },
                  onOpenHowToPlay = nascarVm::openHowToPlay,
                )
              } else {
                NascarArenaScreen(
                  settings = nascarSettings,
                  screenState = nascarScreen,
                  countdownText = nascarCountdown,
                  snapshot = nascarSnapshot,
                  onP1SteerChange = nascarVm::onP1Steer,
                  onP1ThrottleDown = nascarVm::onP1ThrottleDown,
                  onP1ThrottleUp = nascarVm::onP1ThrottleUp,
                  onP1BrakeDown = nascarVm::onP1BrakeDown,
                  onP1BrakeUp = nascarVm::onP1BrakeUp,
                  onP1ToggleFuelMix = nascarVm::onP1ToggleFuelMix,
                  onP2SteerChange = nascarVm::onP2Steer,
                  onP2ThrottleDown = nascarVm::onP2ThrottleDown,
                  onP2ThrottleUp = nascarVm::onP2ThrottleUp,
                  onP2BrakeDown = nascarVm::onP2BrakeDown,
                  onP2BrakeUp = nascarVm::onP2BrakeUp,
                  onP2ToggleFuelMix = nascarVm::onP2ToggleFuelMix,
                  onPauseClick = nascarVm::pauseRace,
                )
                if (nascarScreen == MatchScreen.PAUSED) {
                  NascarPauseModal(
                    settings = nascarSettings,
                    onSelectPalette = nascarVm::updateLivePalette,
                    onSelectTrack = nascarVm::updateLiveTrack,
                    onToggleSound = { nascarVm.updateSettings(nascarSettings.copy(soundEnabled = it)) },
                    onResume = nascarVm::resumeRace,
                    onRestart = nascarVm::restartRace,
                    onSetupHub = nascarVm::returnToLobby,
                  )
                } else if (nascarScreen == MatchScreen.VICTORY) {
                  NascarVictoryModal(
                    gameMode = nascarSettings.gameMode,
                    palette = nascarSettings.paletteId,
                    standings = nascarVm.standings(),
                    metrics = nascarSnapshot.metrics,
                    onPlayAgain = nascarVm::restartRace,
                    onChangeMode = nascarVm::returnToLobby,
                  )
                }
              }
              if (nascarHowToPlay) NascarHowToPlayDialog(nascarSettings.paletteId, nascarVm::closeHowToPlay)
            }

            ArcadeGame.BASE_DEFENSE -> {
              if (baseDefenseScreen == MatchScreen.LOBBY) {
                BaseDefenseLobbyScreen(
                  settings = baseDefenseSettings,
                  stats = baseDefenseStats,
                  onUpdateSettings = baseDefenseVm::updateSettings,
                  onLaunchMatch = baseDefenseVm::launchMatch,
                  onBackToPicker = { activeGame = ArcadeGame.PICKER },
                  onOpenHowToPlay = baseDefenseVm::openHowToPlay,
                )
              } else {
                BaseDefenseArenaScreen(
                  settings = baseDefenseSettings,
                  screenState = baseDefenseScreen,
                  countdownText = baseDefenseCountdown,
                  snapshot = baseDefenseSnapshot,
                  onArenaTap = baseDefenseVm::onArenaTap,
                  onPauseClick = baseDefenseVm::pauseMatch,
                )
                if (baseDefenseScreen == MatchScreen.PAUSED) {
                  BaseDefensePauseModal(
                    settings = baseDefenseSettings,
                    onSelectPalette = baseDefenseVm::updateLivePalette,
                    onSelectMap = baseDefenseVm::updateLiveMap,
                    onToggleSound = { baseDefenseVm.updateSettings(baseDefenseSettings.copy(soundEnabled = it)) },
                    onResume = baseDefenseVm::resumeMatch,
                    onRestart = baseDefenseVm::restartMatch,
                    onSetupHub = baseDefenseVm::returnToLobby,
                  )
                } else if (baseDefenseScreen == MatchScreen.VICTORY) {
                  BaseDefenseVictoryModal(
                    gameMode = baseDefenseSettings.gameMode,
                    palette = baseDefenseSettings.paletteId,
                    metrics = baseDefenseSnapshot.metrics,
                    onPlayAgain = baseDefenseVm::restartMatch,
                    onChangeMode = baseDefenseVm::returnToLobby,
                  )
                }
              }
              if (baseDefenseHowToPlay) BaseDefenseHowToPlayDialog(baseDefenseSettings.paletteId, baseDefenseVm::closeHowToPlay)
            }

            ArcadeGame.HOLD_STEADY -> {
              if (holdScreen == MatchScreen.LOBBY) {
                HoldSteadyLobbyScreen(
                  settings = holdSettings,
                  stats = holdStats,
                  onUpdateSettings = holdVm::updateSettings,
                  onLaunchMatch = holdVm::launchMatch,
                  onBackToPicker = { activeGame = ArcadeGame.PICKER },
                  onOpenHowToPlay = holdVm::openHowToPlay,
                )
              } else {
                HoldSteadyArenaScreen(
                  settings = holdSettings,
                  metrics = holdMetrics,
                  onP1Touch = holdVm::onP1Touch,
                  onP2Touch = holdVm::onP2Touch,
                  onPauseClick = holdVm::pauseMatch,
                )
                if (holdScreen == MatchScreen.PAUSED) {
                  HoldSteadyPauseModal(
                    settings = holdSettings,
                    onSelectPalette = holdVm::updateLivePalette,
                    onToggleBluffs = { holdVm.updateSettings(holdSettings.copy(bluffsEnabled = it)) },
                    onToggleSound = { holdVm.updateSettings(holdSettings.copy(soundEnabled = it)) },
                    onResume = holdVm::resumeMatch,
                    onRestart = holdVm::restartMatch,
                    onSetupHub = holdVm::returnToLobby,
                  )
                } else if (holdScreen == MatchScreen.VICTORY) {
                  HoldSteadyVictoryModal(
                    gameMode = holdSettings.gameMode,
                    palette = holdSettings.paletteId,
                    metrics = holdMetrics,
                    onPlayAgain = holdVm::restartMatch,
                    onChangeMode = holdVm::returnToLobby,
                  )
                }
              }
              if (holdHowToPlay) HoldSteadyHowToPlayDialog(holdSettings.paletteId, holdVm::closeHowToPlay)
            }

            ArcadeGame.ROAD_RUNNER -> RoadRunnerHost(roadVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.ROBOT_BOXING -> RobotBoxingHost(botVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SOLITAIRE_RACE -> SolitaireHost(solVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SAND_DRAIN -> SandDrainHost(sandVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.CONNECT_FOUR -> ConnectFourHost(cf4Vm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.CHECKERS -> CheckersHost(chkVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.TIC_TAC_TOE -> TicTacToeHost(tttVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.DOTS_BOXES -> DotsBoxesHost(dabVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.DOT_LINK -> DotLinkHost(linkVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SCRATCH_RACE -> ScratchRaceHost(scratchVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FLICK_SHUFFLE -> FlickShuffleHost(shuffleVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FLICK_SOCCER -> FlickSoccerHost(soccerVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SLINGSHOT_SIEGE -> SlingshotSiegeHost(siegeVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SLING_PUCK -> SlingPuckHost(slingPuckVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.PLUMBER_DASH -> PlumberDashHost(plumberVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.RED_LIGHT_GREEN_LIGHT -> RedLightHost(redLightVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SIMON_BLITZ -> SimonBlitzHost(simonVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.CORNHOLE_TOSS -> CornholeHost(cornholeVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.GAUNTLET_MAZE -> GauntletHost(gauntletVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SPACE_INVADERS -> InvadersHost(invadersVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SNAP_MATCH -> SnapMatchHost(snapVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.WOODEN_MAZE -> WoodenMazeHost(mazeVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.MOTO_CROSS -> MotoCrossHost(motoVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FOOS_KICK -> FoosKickHost(foosVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.MINESWEEPER -> MinesweeperHost(mineVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.GALLERY_SHOOT -> GalleryHost(galVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.ZIPPER_BLITZ -> ZipperHost(zipVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FRUIT_SLICE -> FruitSliceHost(fruitVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.DERBY_LOGIC -> DerbyHost(derbyVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FROGGER_DUEL -> FroggerHost(froggerVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.BISTRO_COOP -> BistroHost(bistroVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.HARVEST_COOP -> HarvestHost(harvestVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SLIDE_PUZZLE -> SlidePuzzleHost(slideVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.COLOR_BY_NUMBER -> ColorNumberHost(colorNumberVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.MIRROR_LASER -> MirrorLaserHost(mirrorVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.MINI_GOLF -> MiniGolfHost(miniGolfVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.BOWLING -> BowlingHost(bowlingVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.MEMORY_MATCH -> MemoryMatchHost(memoryVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.KING_GUARD -> KingGuardHost(kingGuardVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FIVE_CARD_MONTY -> FiveCardMontyHost(montyVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.BOSS_BARRAGE -> BossBarrageHost(bossBarrageVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FLOOR_DROP -> FloorDropHost(floorDropVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.GUITAR_DUEL -> GuitarDuelHost(guitarDuelVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.GATE_RUSH_3D -> GateRushHost(gateRushVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.JUMP_ROPE -> JumpRopeHost(jumpRopeVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.EGG_HUNT -> EggHuntHost(eggHuntVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.SKEEBALL -> SkeeballHost(skeeballVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.LAWN_MOWER -> LawnMowerHost(lawnMowerVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.CHESS -> ChessHost(chessVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.FLAPPY_DUEL -> FlappyHost(flappyVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.CRAFT_BENCH -> CraftBenchHost(craftBenchVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.ARCADE_HOOPS -> ArcadeHoopsHost(arcadeHoopsVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.COIN_PUSHER -> CoinPusherHost(coinPusherVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.WHACK_A_MOLE -> WhackMoleHost(whackMoleVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.HANGMAN -> HangmanHost(hangmanVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.WHEEL_OF_FORTUNE -> WheelFortuneHost(wheelFortuneVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.ASTEROIDS -> AsteroidsHost(asteroidsVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.BALLOON_ARCHERY -> BalloonArcheryHost(balloonArcheryVm) { activeGame = ArcadeGame.PICKER }
            ArcadeGame.PONG -> PongHost(pongVm) { activeGame = ArcadeGame.PICKER }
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
            -> {
              com.example.suite.SuiteParkPrefs.onLaunchQueueGame = { nextGame -> activeGame = nextGame }
              com.example.ui.hub.SuiteGameHost(activeGame) { activeGame = ArcadeGame.PICKER }
            }
          }
        }
          if (activeGame != ArcadeGame.PICKER) {
            com.example.ui.theme.AppStoreStageLightingOverlay(
              accentColor =
                when (com.example.ui.hub.HubCatalog.entries[activeGame]?.category) {
                  com.example.ui.hub.HubCategory.SPORTS, com.example.ui.hub.HubCategory.COOP -> Color(0xFFFACC15)
                  com.example.ui.hub.HubCategory.BOARD_CARD, com.example.ui.hub.HubCategory.PUZZLE -> Color(0xFF34D399)
                  com.example.ui.hub.HubCategory.PARTY -> Color(0xFFF472B6)
                  else -> Color(0xFF38BDF8)
                },
            )
          }
          NewHighScoreToastBanner(
            event = LeaderboardStore.latestBanner,
            onViewLeaderboard = { g ->
              LeaderboardStore.dismissBanner()
              toastLeaderboardGameName = g.name
            },
            onDismiss = { LeaderboardStore.dismissBanner() },
            modifier =
              Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp),
          )
          toastLeaderboardGameName?.let { name ->
            ArcadeGame.entries.firstOrNull { it.name == name }?.let { g ->
              GameLeaderboardDialog(
                game = g,
                career = careerSummaryFor(g, hubStats),
                onDismiss = { toastLeaderboardGameName = null },
              )
            }
          }
        }
        }
      }
    }
  }
}
