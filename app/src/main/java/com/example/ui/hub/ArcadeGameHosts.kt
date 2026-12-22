package com.example.ui.hub

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.MatchScreen
import com.example.ui.CheckersViewModel
import com.example.ui.ConnectFourViewModel
import com.example.ui.DotLinkViewModel
import com.example.ui.DotsBoxesViewModel
import com.example.ui.FlickShuffleViewModel
import com.example.ui.FlickSoccerViewModel
import com.example.ui.RoadRunnerViewModel
import com.example.ui.RobotBoxingViewModel
import com.example.ui.SandDrainViewModel
import com.example.ui.ScratchRaceViewModel
import com.example.ui.SlingPuckViewModel
import com.example.ui.SlingshotSiegeViewModel
import com.example.ui.SolitaireViewModel
import com.example.ui.TicTacToeViewModel
import com.example.ui.boardgames.BoardGameHowToPlayDialog
import com.example.ui.boardgames.BoardGamePauseModal
import com.example.ui.boardgames.BoardGameVictoryModal
import com.example.ui.boardgames.CheckersArenaScreen
import com.example.ui.boardgames.CheckersLobbyScreen
import com.example.ui.boardgames.ConnectFourArenaScreen
import com.example.ui.boardgames.ConnectFourLobbyScreen
import com.example.ui.boardgames.DotsBoxesArenaScreen
import com.example.ui.boardgames.DotsBoxesLobbyScreen
import com.example.ui.boardgames.TicTacToeArenaScreen
import com.example.ui.boardgames.TicTacToeLobbyScreen
import com.example.ui.dotlink.DotLinkArenaScreen
import com.example.ui.dotlink.DotLinkHowToPlayDialog
import com.example.ui.dotlink.DotLinkLobbyScreen
import com.example.ui.dotlink.DotLinkPauseModal
import com.example.ui.dotlink.DotLinkVictoryModal
import com.example.ui.flickshuffle.FlickShuffleArenaScreen
import com.example.ui.flickshuffle.FlickShuffleHowToPlayDialog
import com.example.ui.flickshuffle.FlickShuffleLobbyScreen
import com.example.ui.flickshuffle.FlickShufflePauseModal
import com.example.ui.flickshuffle.FlickShuffleVictoryModal
import com.example.ui.flicksoccer.FlickSoccerArenaScreen
import com.example.ui.flicksoccer.FlickSoccerHowToPlayDialog
import com.example.ui.flicksoccer.FlickSoccerLobbyScreen
import com.example.ui.flicksoccer.FlickSoccerPauseModal
import com.example.ui.flicksoccer.FlickSoccerVictoryModal
import com.example.ui.roadrunner.RoadRunnerArenaScreen
import com.example.ui.roadrunner.RoadRunnerHowToPlayDialog
import com.example.ui.roadrunner.RoadRunnerLobbyScreen
import com.example.ui.roadrunner.RoadRunnerPauseModal
import com.example.ui.roadrunner.RoadRunnerVictoryModal
import com.example.ui.robotboxing.RobotBoxingArenaScreen
import com.example.ui.robotboxing.RobotBoxingHowToPlayDialog
import com.example.ui.robotboxing.RobotBoxingLobbyScreen
import com.example.ui.robotboxing.RobotBoxingPauseModal
import com.example.ui.robotboxing.RobotBoxingVictoryModal
import com.example.ui.sanddrain.SandDrainArenaScreen
import com.example.ui.sanddrain.SandDrainHowToPlayDialog
import com.example.ui.sanddrain.SandDrainLobbyScreen
import com.example.ui.sanddrain.SandDrainPauseModal
import com.example.ui.sanddrain.SandDrainVictoryModal
import com.example.ui.scratchrace.ScratchRaceArenaScreen
import com.example.ui.scratchrace.ScratchRaceHowToPlayDialog
import com.example.ui.scratchrace.ScratchRaceLobbyScreen
import com.example.ui.scratchrace.ScratchRacePauseModal
import com.example.ui.scratchrace.ScratchRaceVictoryModal
import com.example.ui.slingpuck.SlingPuckArenaScreen
import com.example.ui.slingpuck.SlingPuckHowToPlayDialog
import com.example.ui.slingpuck.SlingPuckLobbyScreen
import com.example.ui.slingpuck.SlingPuckPauseModal
import com.example.ui.slingpuck.SlingPuckVictoryModal
import com.example.ui.slingshotsiege.SlingshotSiegeArenaScreen
import com.example.ui.slingshotsiege.SlingshotSiegeHowToPlayDialog
import com.example.ui.slingshotsiege.SlingshotSiegeLobbyScreen
import com.example.ui.slingshotsiege.SlingshotSiegePauseModal
import com.example.ui.slingshotsiege.SlingshotSiegeVictoryModal
import com.example.ui.solitaire.SolitaireArenaScreen
import com.example.ui.solitaire.SolitaireHowToPlayDialog
import com.example.ui.solitaire.SolitaireLobbyScreen
import com.example.ui.solitaire.SolitairePauseModal
import com.example.ui.solitaire.SolitaireVictoryModal
import com.example.ui.CornholeViewModel
import com.example.ui.GauntletViewModel
import com.example.ui.InvadersViewModel
import com.example.ui.MotoCrossViewModel
import com.example.ui.PlumberDashViewModel
import com.example.ui.RedLightViewModel
import com.example.ui.SimonBlitzViewModel
import com.example.ui.SnapMatchViewModel
import com.example.ui.WoodenMazeViewModel
import com.example.ui.cornhole.CornholeArenaScreen
import com.example.ui.cornhole.CornholeHowToPlayDialog
import com.example.ui.cornhole.CornholeLobbyScreen
import com.example.ui.cornhole.CornholePauseModal
import com.example.ui.cornhole.CornholeVictoryModal
import com.example.ui.gauntlet.GauntletArenaScreen
import com.example.ui.gauntlet.GauntletHowToPlayDialog
import com.example.ui.gauntlet.GauntletLobbyScreen
import com.example.ui.gauntlet.GauntletPauseModal
import com.example.ui.gauntlet.GauntletVictoryModal
import com.example.ui.invaders.InvadersArenaScreen
import com.example.ui.invaders.InvadersHowToPlayDialog
import com.example.ui.invaders.InvadersLobbyScreen
import com.example.ui.invaders.InvadersPauseModal
import com.example.ui.invaders.InvadersVictoryModal
import com.example.ui.motocross.MotoCrossArenaScreen
import com.example.ui.motocross.MotoCrossHowToPlayDialog
import com.example.ui.motocross.MotoCrossLobbyScreen
import com.example.ui.motocross.MotoCrossPauseModal
import com.example.ui.motocross.MotoCrossVictoryModal
import com.example.ui.plumberdash.PlumberDashArenaScreen
import com.example.ui.plumberdash.PlumberDashHowToPlayDialog
import com.example.ui.plumberdash.PlumberDashLobbyScreen
import com.example.ui.plumberdash.PlumberDashPauseModal
import com.example.ui.plumberdash.PlumberDashVictoryModal
import com.example.ui.redlight.RedLightArenaScreen
import com.example.ui.redlight.RedLightHowToPlayDialog
import com.example.ui.redlight.RedLightLobbyScreen
import com.example.ui.redlight.RedLightPauseModal
import com.example.ui.redlight.RedLightVictoryModal
import com.example.ui.simonblitz.SimonBlitzArenaScreen
import com.example.ui.simonblitz.SimonBlitzHowToPlayDialog
import com.example.ui.simonblitz.SimonBlitzLobbyScreen
import com.example.ui.simonblitz.SimonBlitzPauseModal
import com.example.ui.simonblitz.SimonBlitzVictoryModal
import com.example.ui.snapmatch.SnapMatchArenaScreen
import com.example.ui.snapmatch.SnapMatchHowToPlayDialog
import com.example.ui.snapmatch.SnapMatchLobbyScreen
import com.example.ui.snapmatch.SnapMatchPauseModal
import com.example.ui.snapmatch.SnapMatchVictoryModal
import com.example.ui.woodenmaze.WoodenMazeArenaScreen
import com.example.ui.woodenmaze.WoodenMazeHowToPlayDialog
import com.example.ui.woodenmaze.WoodenMazeLobbyScreen
import com.example.ui.woodenmaze.WoodenMazePauseModal
import com.example.ui.woodenmaze.WoodenMazeVictoryModal
import com.example.ui.FoosKickViewModel
import com.example.ui.GalleryViewModel
import com.example.ui.MinesweeperViewModel
import com.example.ui.fooskick.FoosKickArenaScreen
import com.example.ui.fooskick.FoosKickHowToPlayDialog
import com.example.ui.fooskick.FoosKickLobbyScreen
import com.example.ui.fooskick.FoosKickPauseModal
import com.example.ui.fooskick.FoosKickVictoryModal
import com.example.ui.gallery.GalleryArenaScreen
import com.example.ui.gallery.GalleryHowToPlayDialog
import com.example.ui.gallery.GalleryLobbyScreen
import com.example.ui.gallery.GalleryPauseModal
import com.example.ui.gallery.GalleryVictoryModal
import com.example.ui.minesweeper.MinesweeperArenaScreen
import com.example.ui.minesweeper.MinesweeperHowToPlayDialog
import com.example.ui.minesweeper.MinesweeperLobbyScreen
import com.example.ui.minesweeper.MinesweeperPauseModal
import com.example.ui.minesweeper.MinesweeperVictoryModal
import com.example.ui.BistroViewModel
import com.example.ui.DerbyViewModel
import com.example.ui.FroggerViewModel
import com.example.ui.FruitSliceViewModel
import com.example.ui.HarvestViewModel
import com.example.ui.SlidePuzzleViewModel
import com.example.ui.ZipperViewModel
import com.example.ui.ColorNumberViewModel
import com.example.ui.MirrorLaserViewModel
import com.example.ui.colornumber.ColorNumberArenaScreen
import com.example.ui.colornumber.ColorNumberHowToPlayDialog
import com.example.ui.colornumber.ColorNumberLobbyScreen
import com.example.ui.colornumber.ColorNumberPauseModal
import com.example.ui.colornumber.ColorNumberVictoryModal
import com.example.ui.mirrorlaser.MirrorLaserArenaScreen
import com.example.ui.mirrorlaser.MirrorLaserHowToPlayDialog
import com.example.ui.mirrorlaser.MirrorLaserLobbyScreen
import com.example.ui.mirrorlaser.MirrorLaserPauseModal
import com.example.ui.mirrorlaser.MirrorLaserVictoryModal
import com.example.ui.bistro.BistroArenaScreen
import com.example.ui.bistro.BistroHowToPlayDialog
import com.example.ui.bistro.BistroLobbyScreen
import com.example.ui.bistro.BistroPauseModal
import com.example.ui.bistro.BistroVictoryModal
import com.example.ui.derby.DerbyArenaScreen
import com.example.ui.derby.DerbyHowToPlayDialog
import com.example.ui.derby.DerbyLobbyScreen
import com.example.ui.derby.DerbyPauseModal
import com.example.ui.derby.DerbyVictoryModal
import com.example.ui.frogger.FroggerArenaScreen
import com.example.ui.frogger.FroggerHowToPlayDialog
import com.example.ui.frogger.FroggerLobbyScreen
import com.example.ui.frogger.FroggerPauseModal
import com.example.ui.frogger.FroggerVictoryModal
import com.example.ui.fruitslice.FruitSliceArenaScreen
import com.example.ui.fruitslice.FruitSliceHowToPlayDialog
import com.example.ui.fruitslice.FruitSliceLobbyScreen
import com.example.ui.fruitslice.FruitSlicePauseModal
import com.example.ui.fruitslice.FruitSliceVictoryModal
import com.example.ui.harvest.HarvestArenaScreen
import com.example.ui.harvest.HarvestHowToPlayDialog
import com.example.ui.harvest.HarvestLobbyScreen
import com.example.ui.harvest.HarvestPauseModal
import com.example.ui.harvest.HarvestVictoryModal
import com.example.ui.slidepuzzle.SlidePuzzleArenaScreen
import com.example.ui.slidepuzzle.SlidePuzzleHowToPlayDialog
import com.example.ui.slidepuzzle.SlidePuzzleLobbyScreen
import com.example.ui.slidepuzzle.SlidePuzzlePauseModal
import com.example.ui.slidepuzzle.SlidePuzzleVictoryModal
import com.example.ui.zipper.ZipperArenaScreen
import com.example.ui.zipper.ZipperHowToPlayDialog
import com.example.ui.zipper.ZipperLobbyScreen
import com.example.ui.zipper.ZipperPauseModal
import com.example.ui.zipper.ZipperVictoryModal
import com.example.ui.MiniGolfViewModel
import com.example.ui.BowlingViewModel
import com.example.ui.MemoryMatchViewModel
import com.example.ui.KingGuardViewModel
import com.example.ui.FiveCardMontyViewModel
import com.example.ui.minigolf.MiniGolfArenaScreen
import com.example.ui.minigolf.MiniGolfHowToPlayDialog
import com.example.ui.minigolf.MiniGolfLobbyScreen
import com.example.ui.minigolf.MiniGolfPauseModal
import com.example.ui.minigolf.MiniGolfVictoryModal
import com.example.ui.bowling.BowlingArenaScreen
import com.example.ui.bowling.BowlingHowToPlayDialog
import com.example.ui.bowling.BowlingLobbyScreen
import com.example.ui.bowling.BowlingPauseModal
import com.example.ui.bowling.BowlingVictoryModal
import com.example.ui.memorymatch.MemoryMatchArenaScreen
import com.example.ui.memorymatch.MemoryMatchHowToPlayDialog
import com.example.ui.memorymatch.MemoryMatchLobbyScreen
import com.example.ui.memorymatch.MemoryMatchPauseModal
import com.example.ui.memorymatch.MemoryMatchVictoryModal
import com.example.ui.kingguard.KingGuardArenaScreen
import com.example.ui.kingguard.KingGuardHowToPlayDialog
import com.example.ui.kingguard.KingGuardLobbyScreen
import com.example.ui.kingguard.KingGuardPauseModal
import com.example.ui.kingguard.KingGuardVictoryModal
import com.example.ui.monty.FiveCardMontyArenaScreen
import com.example.ui.monty.FiveCardMontyHowToPlayDialog
import com.example.ui.monty.FiveCardMontyLobbyScreen
import com.example.ui.monty.FiveCardMontyPauseModal
import com.example.ui.monty.FiveCardMontyVictoryModal
import com.example.ui.BossBarrageViewModel
import com.example.ui.FloorDropViewModel
import com.example.ui.GuitarDuelViewModel
import com.example.ui.bossbarrage.BossBarrageArenaScreen
import com.example.ui.bossbarrage.BossBarrageHowToPlayDialog
import com.example.ui.bossbarrage.BossBarrageLobbyScreen
import com.example.ui.bossbarrage.BossBarragePauseModal
import com.example.ui.bossbarrage.BossBarrageVictoryModal
import com.example.ui.floordrop.FloorDropArenaScreen
import com.example.ui.floordrop.FloorDropHowToPlayDialog
import com.example.ui.floordrop.FloorDropLobbyScreen
import com.example.ui.floordrop.FloorDropPauseModal
import com.example.ui.floordrop.FloorDropVictoryModal
import com.example.ui.guitarduel.GuitarDuelArenaScreen
import com.example.ui.guitarduel.GuitarDuelHowToPlayDialog
import com.example.ui.guitarduel.GuitarDuelLobbyScreen
import com.example.ui.guitarduel.GuitarDuelPauseModal
import com.example.ui.guitarduel.GuitarDuelVictoryModal
import com.example.ui.GateRushViewModel
import com.example.ui.gaterush3d.GateRushArenaScreen
import com.example.ui.gaterush3d.GateRushHowToPlayDialog
import com.example.ui.gaterush3d.GateRushLobbyScreen
import com.example.ui.gaterush3d.GateRushPauseModal
import com.example.ui.gaterush3d.GateRushVictoryModal
import com.example.ui.JumpRopeViewModel
import com.example.ui.jumprope.JumpRopeArenaScreen
import com.example.ui.jumprope.JumpRopeHowToPlayDialog
import com.example.ui.jumprope.JumpRopeLobbyScreen
import com.example.ui.jumprope.JumpRopePauseModal
import com.example.ui.jumprope.JumpRopeVictoryModal
import com.example.ui.EggHuntViewModel
import com.example.ui.egghunt.EggHuntArenaScreen
import com.example.ui.egghunt.EggHuntHowToPlayDialog
import com.example.ui.egghunt.EggHuntLobbyScreen
import com.example.ui.egghunt.EggHuntPauseModal
import com.example.ui.egghunt.EggHuntVictoryModal
import com.example.model.ChessTurnView
import com.example.ui.SkeeballViewModel
import com.example.ui.skeeball.SkeeballArenaScreen
import com.example.ui.skeeball.SkeeballHowToPlayDialog
import com.example.ui.skeeball.SkeeballLobbyScreen
import com.example.ui.skeeball.SkeeballPauseModal
import com.example.ui.skeeball.SkeeballVictoryModal
import com.example.ui.LawnMowerViewModel
import com.example.ui.lawnmower.LawnMowerArenaScreen
import com.example.ui.lawnmower.LawnMowerHowToPlayDialog
import com.example.ui.lawnmower.LawnMowerLobbyScreen
import com.example.ui.lawnmower.LawnMowerPauseModal
import com.example.ui.lawnmower.LawnMowerVictoryModal
import com.example.ui.ChessViewModel
import com.example.ui.chess.ChessArenaScreen
import com.example.ui.chess.ChessHowToPlayDialog
import com.example.ui.chess.ChessLobbyScreen
import com.example.ui.chess.ChessPauseModal
import com.example.ui.chess.ChessVictoryModal
import com.example.ui.FlappyViewModel
import com.example.ui.flappy.FlappyArenaScreen
import com.example.ui.flappy.FlappyHowToPlayDialog
import com.example.ui.flappy.FlappyLobbyScreen
import com.example.ui.flappy.FlappyPauseModal
import com.example.ui.flappy.FlappyVictoryModal
import com.example.ui.CraftBenchViewModel
import com.example.ui.craftbench.CraftBenchArenaScreen
import com.example.ui.craftbench.CraftBenchHowToPlayDialog
import com.example.ui.craftbench.CraftBenchLobbyScreen
import com.example.ui.craftbench.CraftBenchPauseModal
import com.example.ui.craftbench.CraftBenchVictoryModal
import com.example.ui.ArcadeHoopsViewModel
import com.example.ui.hoops.ArcadeHoopsArenaScreen
import com.example.ui.hoops.ArcadeHoopsHowToPlayDialog
import com.example.ui.hoops.ArcadeHoopsLobbyScreen
import com.example.ui.hoops.ArcadeHoopsPauseModal
import com.example.ui.hoops.ArcadeHoopsVictoryModal
import com.example.ui.CoinPusherViewModel
import com.example.ui.coinpusher.CoinPusherArenaScreen
import com.example.ui.coinpusher.CoinPusherHowToPlayDialog
import com.example.ui.coinpusher.CoinPusherLobbyScreen
import com.example.ui.coinpusher.CoinPusherPauseModal
import com.example.ui.coinpusher.CoinPusherVictoryModal
import com.example.ui.WhackMoleViewModel
import com.example.ui.whack.WhackMoleArenaScreen
import com.example.ui.whack.WhackMoleHowToPlayDialog
import com.example.ui.whack.WhackMoleLobbyScreen
import com.example.ui.whack.WhackMolePauseModal
import com.example.ui.whack.WhackMoleVictoryModal
import com.example.ui.HangmanViewModel
import com.example.ui.hangman.HangmanArenaScreen
import com.example.ui.hangman.HangmanHowToPlayDialog
import com.example.ui.hangman.HangmanLobbyScreen
import com.example.ui.hangman.HangmanPauseModal
import com.example.ui.hangman.HangmanVictoryModal
import com.example.ui.WheelFortuneViewModel
import com.example.ui.wheelfortune.WheelFortuneArenaScreen
import com.example.ui.wheelfortune.WheelFortuneHowToPlayDialog
import com.example.ui.wheelfortune.WheelFortuneLobbyScreen
import com.example.ui.wheelfortune.WheelFortunePauseModal
import com.example.ui.wheelfortune.WheelFortuneVictoryModal
import com.example.ui.AsteroidsViewModel
import com.example.ui.asteroids.AsteroidsArenaScreen
import com.example.ui.asteroids.AsteroidsHowToPlayDialog
import com.example.ui.asteroids.AsteroidsLobbyScreen
import com.example.ui.asteroids.AsteroidsPauseModal
import com.example.ui.asteroids.AsteroidsVictoryModal
import com.example.ui.BalloonArcheryViewModel
import com.example.ui.balloonarchery.BalloonArcheryArenaScreen
import com.example.ui.balloonarchery.BalloonArcheryHowToPlayDialog
import com.example.ui.balloonarchery.BalloonArcheryLobbyScreen
import com.example.ui.balloonarchery.BalloonArcheryPauseModal
import com.example.ui.balloonarchery.BalloonArcheryVictoryModal
import com.example.ui.PongViewModel
import com.example.ui.pong.PongArenaScreen
import com.example.ui.pong.PongHowToPlayDialog
import com.example.ui.pong.PongLobbyScreen
import com.example.ui.pong.PongPauseModal
import com.example.ui.pong.PongVictoryModal

@Composable
fun RoadRunnerHost(vm: RoadRunnerViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      RoadRunnerLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      RoadRunnerArenaScreen(settings, snap, vm::onP1Touch, vm::onP2Touch, vm::pauseMatch)
      if (screen == MatchScreen.PAUSED) {
        RoadRunnerPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectCourse = vm::updateLiveCourse,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        RoadRunnerVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) RoadRunnerHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun RobotBoxingHost(vm: RobotBoxingViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val countdown by vm.countdownText.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      RobotBoxingLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      RobotBoxingArenaScreen(
        settings = settings,
        screenState = screen,
        countdownText = countdown,
        snapshot = snap,
        onP1Move = vm::onP1Move,
        onP1Guard = vm::onP1Guard,
        onP1Punch = vm::onP1Punch,
        onP2Move = vm::onP2Move,
        onP2Guard = vm::onP2Guard,
        onP2Punch = vm::onP2Punch,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        RobotBoxingPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        RobotBoxingVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) RobotBoxingHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SolitaireHost(vm: SolitaireViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SolitaireLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      SolitaireArenaScreen(
        settings = settings,
        snapshot = snap,
        onTapStock = vm::onTapStock,
        onTapWaste = vm::onTapWaste,
        onTapFoundation = vm::onTapFoundation,
        onTapTableau = vm::onTapTableau,
        onDropToFoundation = vm::onDropToFoundation,
        onDropToTableau = vm::onDropToTableau,
        onAutoFinish = vm::onAutoFinish,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SolitairePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectDrawMode = vm::updateLiveDrawMode,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SolitaireVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SolitaireHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SandDrainHost(vm: SandDrainViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()
  val webArtState by vm.webArtState.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SandDrainLobbyScreen(
        settings = settings,
        stats = stats,
        webArtState = webArtState,
        onUpdateSettings = vm::updateSettings,
        onFetchWebImage = { q -> vm.fetchRandomWebImage(queryOverride = q) },
        onLaunchMatch = vm::launchMatch,
        onBackToPicker = onBackToPicker,
        onOpenHowToPlay = vm::openHowToPlay,
      )
    } else {
      SandDrainArenaScreen(
        settings = settings,
        snapshot = snap,
        onValveHold = vm::onValveHold,
        onCanvasTap = vm::onCanvasTap,
        onShake = vm::onShake,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SandDrainPauseModal(
          settings = settings,
          isFetchingWebImage = webArtState is com.example.ui.WebSandArtState.Loading,
          onSelectPalette = vm::updateLivePalette,
          onSelectPicture = vm::updateLivePicture,
          onRollNewWebImage = vm::rollNewWebImageInMatch,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SandDrainVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SandDrainHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun ConnectFourHost(vm: ConnectFourViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      ConnectFourLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      ConnectFourArenaScreen(settings, snap, vm::onColumnTap, vm::pauseMatch)
      if (screen == MatchScreen.PAUSED) {
        BoardGamePauseModal(
          title = "CONNECT FOUR",
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BoardGameVictoryModal(
          gameTitle = "CONNECT FOUR",
          gameMode = settings.gameMode,
          palette = settings.paletteId,
          winnerIsP1 = snap.matchWinnerIsP1 != false,
          scoreSummary = "P1 ${snap.p1Score}  —  ${snap.p2Score} ${if (settings.gameMode.name == "ONE_PLAYER_CPU") "CPU" else "P2"}",
          onPlayAgain = vm::restartMatch,
          onChangeMode = vm::returnToLobby,
        )
      }
    }
    if (howToPlay) {
      BoardGameHowToPlayDialog(
        title = "Connect Four",
        bullets = listOf(
          "Take turns dropping colored discs into the 7×6 grid.",
          "First player to connect 4 discs horizontally, vertically, or diagonally wins the round.",
        ),
        palette = settings.paletteId,
        onDismiss = vm::closeHowToPlay,
      )
    }
  }
}

@Composable
fun CheckersHost(vm: CheckersViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      CheckersLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      CheckersArenaScreen(settings, snap, vm::onCellTap, vm::pauseMatch)
      if (screen == MatchScreen.PAUSED) {
        BoardGamePauseModal(
          title = "CHECKERS",
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BoardGameVictoryModal(
          gameTitle = "CHECKERS",
          gameMode = settings.gameMode,
          palette = settings.paletteId,
          winnerIsP1 = snap.matchWinnerIsP1 != false,
          scoreSummary = "Rounds: P1 ${snap.p1Score}  —  ${snap.p2Score} ${if (settings.gameMode.name == "ONE_PLAYER_CPU") "CPU" else "P2"}",
          onPlayAgain = vm::restartMatch,
          onChangeMode = vm::returnToLobby,
        )
      }
    }
    if (howToPlay) {
      BoardGameHowToPlayDialog(
        title = "Checkers",
        bullets = listOf(
          "Move pieces diagonally forward to dark squares. Capturing jumps are mandatory!",
          "Chain multi-jumps in one turn when more captures are available.",
          "Reach the far row to crown a King that can move and jump both forward and backward.",
        ),
        palette = settings.paletteId,
        onDismiss = vm::closeHowToPlay,
      )
    }
  }
}

@Composable
fun TicTacToeHost(vm: TicTacToeViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      TicTacToeLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      TicTacToeArenaScreen(settings, snap, vm::onCellTap, vm::pauseMatch)
      if (screen == MatchScreen.PAUSED) {
        BoardGamePauseModal(
          title = "TIC TAC TOE",
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BoardGameVictoryModal(
          gameTitle = "TIC TAC TOE",
          gameMode = settings.gameMode,
          palette = settings.paletteId,
          winnerIsP1 = snap.matchWinnerIsP1 != false,
          scoreSummary = "P1 ${snap.p1Score}  —  ${snap.p2Score} ${if (settings.gameMode.name == "ONE_PLAYER_CPU") "CPU" else "P2"}",
          onPlayAgain = vm::restartMatch,
          onChangeMode = vm::returnToLobby,
        )
      }
    }
    if (howToPlay) {
      BoardGameHowToPlayDialog(
        title = "Tic Tac Toe",
        bullets = listOf(
          "Classic 3×3: Get 3 X's or O's in a row to claim the round.",
          "Bolt-3 Infinite: Each player may only have 3 marks on the board — placing your 4th removes your oldest dimmed mark!",
        ),
        palette = settings.paletteId,
        onDismiss = vm::closeHowToPlay,
      )
    }
  }
}

@Composable
fun DotsBoxesHost(vm: DotsBoxesViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      DotsBoxesLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      DotsBoxesArenaScreen(settings, snap, vm::onEdgeTap, vm::pauseMatch)
      if (screen == MatchScreen.PAUSED) {
        BoardGamePauseModal(
          title = "DOTS & BOXES",
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BoardGameVictoryModal(
          gameTitle = "DOTS & BOXES",
          gameMode = settings.gameMode,
          palette = settings.paletteId,
          winnerIsP1 = snap.matchWinnerIsP1 != false,
          scoreSummary = "Rounds: P1 ${snap.p1Rounds}  —  ${snap.p2Rounds} ${if (settings.gameMode.name == "ONE_PLAYER_CPU") "CPU" else "P2"}",
          onPlayAgain = vm::restartMatch,
          onChangeMode = vm::returnToLobby,
        )
      }
    }
    if (howToPlay) {
      BoardGameHowToPlayDialog(
        title = "Dots & Boxes",
        bullets = listOf(
          "Tap between any two adjacent dots to draw a line.",
          "Completing the 4th side of a box claims it and gives you a bonus turn!",
          "Player with the most claimed boxes wins the round.",
        ),
        palette = settings.paletteId,
        onDismiss = vm::closeHowToPlay,
      )
    }
  }
}

@Composable
fun DotLinkHost(vm: DotLinkViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      DotLinkLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      DotLinkArenaScreen(
        settings = settings,
        snapshot = snap,
        onStartChain = vm::onStartChain,
        onExtendChain = vm::onExtendChain,
        onCommitChain = vm::onCommitChain,
        onCancelChain = vm::onCancelChain,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        DotLinkPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        DotLinkVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) DotLinkHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun ScratchRaceHost(vm: ScratchRaceViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      ScratchRaceLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      ScratchRaceArenaScreen(
        settings = settings,
        snapshot = snap,
        onScratchPoint = vm::onScratchPoint,
        onNextTicket = vm::onNextTicket,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        ScratchRacePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectDeck = vm::updateLiveDeck,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        ScratchRaceVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) ScratchRaceHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun FlickShuffleHost(vm: FlickShuffleViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FlickShuffleLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FlickShuffleArenaScreen(
        settings = settings,
        snapshot = snap,
        onSlideReadyPuck = vm::onSlideReadyPuck,
        onFlickReadyPuck = vm::onFlickReadyPuck,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FlickShufflePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FlickShuffleVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FlickShuffleHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun FlickSoccerHost(vm: FlickSoccerViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FlickSoccerLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FlickSoccerArenaScreen(
        settings = settings,
        snapshot = snap,
        onFlickStriker = vm::onFlickStriker,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FlickSoccerPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FlickSoccerVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FlickSoccerHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SlingshotSiegeHost(vm: SlingshotSiegeViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SlingshotSiegeLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      SlingshotSiegeArenaScreen(
        settings = settings,
        snapshot = snap,
        onAimPull = vm::onAimPull,
        onReleaseSlingshot = vm::onReleaseSlingshot,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SlingshotSiegePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SlingshotSiegeVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SlingshotSiegeHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SlingPuckHost(vm: SlingPuckViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SlingPuckLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      SlingPuckArenaScreen(
        settings = settings,
        snapshot = snap,
        onGrabPuck = vm::onGrabPuck,
        onDragPuck = vm::onDragPuck,
        onReleasePuck = vm::onReleasePuck,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SlingPuckPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SlingPuckVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SlingPuckHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun PlumberDashHost(vm: PlumberDashViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      PlumberDashLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      PlumberDashArenaScreen(
        settings = settings,
        snapshot = snap,
        onJumpDown = vm::onJumpDown,
        onJumpUp = vm::onJumpUp,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        PlumberDashPauseModal(
          settings = settings,
          onSelectArtStyle = vm::updateLiveArtStyle,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        PlumberDashVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) PlumberDashHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun RedLightHost(vm: RedLightViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      RedLightLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      RedLightArenaScreen(
        settings = settings,
        snapshot = snap,
        onHoldChanged = vm::onHoldChanged,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        RedLightPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        RedLightVictoryModal(settings.gameMode, settings.paletteId, snap, settings.targetRounds, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) RedLightHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SimonBlitzHost(vm: SimonBlitzViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SimonBlitzLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      SimonBlitzArenaScreen(
        settings = settings,
        snapshot = snap,
        onTapPad = vm::onTapPad,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SimonBlitzPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SimonBlitzVictoryModal(settings.gameMode, settings.paletteId, snap, settings.targetRounds, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SimonBlitzHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun CornholeHost(vm: CornholeViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      CornholeLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      CornholeArenaScreen(
        settings = settings,
        snapshot = snap,
        onSlideReadyBag = vm::onSlideReadyBag,
        onLaunchBag = vm::onLaunchBag,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        CornholePauseModal(
          settings = settings,
          onSelectControlMode = vm::updateLiveControlMode,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        CornholeVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) CornholeHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun GauntletHost(vm: GauntletViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      GauntletLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      GauntletArenaScreen(
        settings = settings,
        snapshot = snap,
        onStickChange = vm::onStickChange,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        GauntletPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        GauntletVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) GauntletHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun InvadersHost(vm: InvadersViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      InvadersLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      InvadersArenaScreen(
        settings = settings,
        snapshot = snap,
        onPilotInput = vm::onPilotInput,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        InvadersPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        InvadersVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) InvadersHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SnapMatchHost(vm: SnapMatchViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SnapMatchLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      SnapMatchArenaScreen(
        settings = settings,
        snapshot = snap,
        onTapCard = vm::onTapCard,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SnapMatchPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SnapMatchVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SnapMatchHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun WoodenMazeHost(vm: WoodenMazeViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      WoodenMazeLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      WoodenMazeArenaScreen(
        settings = settings,
        snapshot = snap,
        onCompetitiveTilt = vm::onCompetitiveTilt,
        onCoopAxisTilt = vm::onCoopAxisTilt,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        WoodenMazePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectBoard = vm::updateLiveBoard,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        WoodenMazeVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) WoodenMazeHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun MotoCrossHost(vm: MotoCrossViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      MotoCrossLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      MotoCrossArenaScreen(
        settings = settings,
        snapshot = snap,
        onShiftLane = vm::onShiftLane,
        onControlsChanged = vm::onControlsChanged,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        MotoCrossPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        MotoCrossVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) MotoCrossHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun FoosKickHost(vm: FoosKickViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FoosKickLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FoosKickArenaScreen(
        settings = settings,
        snapshot = snap,
        onPressRow = vm::onPressRow,
        onPressCol = vm::onPressCol,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FoosKickPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectBalls = vm::updateLiveBalls,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FoosKickVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FoosKickHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun MinesweeperHost(vm: MinesweeperViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val p1Flag by vm.p1FlagMode.collectAsStateWithLifecycle()
  val p2Flag by vm.p2FlagMode.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      MinesweeperLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      MinesweeperArenaScreen(
        settings = settings,
        snapshot = snap,
        p1FlagMode = p1Flag,
        p2FlagMode = p2Flag,
        onToggleFlagMode = vm::toggleFlagMode,
        onCellTap = vm::onCellTap,
        onCellLongPress = vm::onCellLongPress,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        MinesweeperPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectSize = vm::updateLiveSize,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        MinesweeperVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) MinesweeperHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun GalleryHost(vm: GalleryViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val p1Reticle by vm.p1Reticle.collectAsStateWithLifecycle()
  val p2Reticle by vm.p2Reticle.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      GalleryLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      GalleryArenaScreen(
        settings = settings,
        snapshot = snap,
        p1Reticle = p1Reticle,
        p2Reticle = p2Reticle,
        onMoveReticle = vm::onMoveReticle,
        onFireAtReticle = vm::onFireAtReticle,
        onFireShot = vm::onFireShot,
        onFireFixedGun = vm::onFireFixedGun,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        GalleryPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectControlMode = vm::updateLiveControlMode,
          onSelectWinRule = vm::updateLiveWinRule,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        GalleryVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) GalleryHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun ZipperHost(vm: ZipperViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      ZipperLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      ZipperArenaScreen(
        settings = settings,
        snapshot = snap,
        onBeginDrag = vm::onBeginDrag,
        onDragMove = vm::onDragMove,
        onEndDrag = vm::onEndDrag,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        ZipperPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        ZipperVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) ZipperHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun FruitSliceHost(vm: FruitSliceViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FruitSliceLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FruitSliceArenaScreen(
        settings = settings,
        snapshot = snap,
        onSliceSegment = vm::onSliceSegment,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FruitSlicePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectWinRule = vm::updateLiveWinRule,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FruitSliceVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FruitSliceHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun DerbyHost(vm: DerbyViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      DerbyLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      DerbyArenaScreen(
        settings = settings,
        snapshot = snap,
        onSelectHorse = vm::onSelectHorse,
        onSelectWager = vm::onSelectWager,
        onLockBet = vm::onLockBet,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        DerbyPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        DerbyVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) DerbyHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun FroggerHost(vm: FroggerViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FroggerLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FroggerArenaScreen(
        settings = settings,
        snapshot = snap,
        onHop = vm::onHop,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FroggerPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FroggerVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FroggerHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun BistroHost(vm: BistroViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      BistroLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      BistroArenaScreen(
        settings = settings,
        snapshot = snap,
        onP1Grab = vm::onP1Grab,
        onP1Grill = vm::onP1Grill,
        onP2Grab = vm::onP2Grab,
        onP2Grill = vm::onP2Grill,
        onP1Chop = vm::onP1Chop,
        onInteractPass = vm::onInteractPass,
        onAddToPlate = vm::onAddToPlate,
        onClearHeldOnly = vm::onClearHeldOnly,
        onClearPlateOnly = vm::onClearPlateOnly,
        onServePlate = vm::onServePlate,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        BistroPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BistroVictoryModal(settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) BistroHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun HarvestHost(vm: HarvestViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      HarvestLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      HarvestArenaScreen(
        settings = settings,
        snapshot = snap,
        onSelectSeed = vm::onSelectP1Seed,
        onSelectP2Tool = vm::onSelectP2Tool,
        onRefillWater = vm::onRefillWater,
        onTapPlot = vm::onTapPlot,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        HarvestPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        HarvestVictoryModal(settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) HarvestHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SlidePuzzleHost(vm: SlidePuzzleViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SlidePuzzleLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      SlidePuzzleArenaScreen(
        settings = settings,
        snapshot = snap,
        onTapCell = vm::onTapCell,
        onSwipeCell = vm::onSwipeCell,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SlidePuzzlePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectGridSize = vm::updateLiveGridSize,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SlidePuzzleVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SlidePuzzleHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun ColorNumberHost(vm: ColorNumberViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      ColorNumberLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      ColorNumberArenaScreen(
        settings = settings,
        snapshot = snap,
        onSelectColor = vm::onSelectColor,
        onPaintCell = vm::onPaintCell,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        ColorNumberPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectTemplate = vm::updateLiveTemplate,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        ColorNumberVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) ColorNumberHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun MirrorLaserHost(vm: MirrorLaserViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      MirrorLaserLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      MirrorLaserArenaScreen(
        settings = settings,
        snapshot = snap,
        onTapCell = vm::onTapCell,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        MirrorLaserPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectVariant = vm::updateLiveVariant,
          onSelectGridSize = vm::updateLiveGridSize,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        MirrorLaserVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) MirrorLaserHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun MiniGolfHost(vm: MiniGolfViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      MiniGolfLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      MiniGolfArenaScreen(
        settings = settings,
        snapshot = snap,
        computePreview = vm.engine::computeAimPreview,
        onPuttBall = vm::onPuttBall,
        onToggleTurnMode = vm::updateLiveTurnMode,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        MiniGolfPauseModal(
          settings = settings,
          onSelectTurnMode = vm::updateLiveTurnMode,
          onSelectPalette = vm::updateLivePalette,
          onSelectCoursePack = vm::updateLiveCoursePack,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        MiniGolfVictoryModal(
          gameMode = settings.gameMode,
          scoringRule = settings.scoringRule,
          palette = settings.paletteId,
          snapshot = snap,
          onPlayAgain = vm::restartMatch,
          onChangeMode = vm::returnToLobby,
        )
      }
    }
    if (howToPlay) MiniGolfHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun BowlingHost(vm: BowlingViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      BowlingLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      BowlingArenaScreen(
        settings = settings,
        snapshot = snap,
        computePreview = vm.engine::computeRollPreview,
        onSetApproachX = vm::onSetApproachX,
        onSetSpinHook = vm::onSetSpinHook,
        onThrowBall = vm::onThrowBall,
        onToggleTurnMode = vm::updateLiveTurnMode,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        BowlingPauseModal(
          settings = settings,
          onSelectTurnMode = vm::updateLiveTurnMode,
          onSelectVariant = vm::updateLiveVariant,
          onSelectPalette = vm::updateLivePalette,
          onSelectFrameCount = vm::updateLiveFrameCount,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BowlingVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) BowlingHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun MemoryMatchHost(vm: MemoryMatchViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      MemoryMatchLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      MemoryMatchArenaScreen(
        settings = settings,
        snapshot = snap,
        onTapCard = vm::onTapCard,
        onToggleTurnMode = vm::updateLiveTurnMode,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        MemoryMatchPauseModal(
          settings = settings,
          onSelectTier = vm::updateLiveTier,
          onSelectVariant = vm::updateLiveVariant,
          onSelectTurnMode = vm::updateLiveTurnMode,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        MemoryMatchVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) MemoryMatchHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun KingGuardHost(vm: KingGuardViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      KingGuardLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      KingGuardArenaScreen(
        settings = settings,
        snapshot = snap,
        onKnightInput = vm::onKnightInput,
        onPickUpgrade = vm::onPickUpgrade,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        KingGuardPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        KingGuardVictoryModal(settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) KingGuardHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun FiveCardMontyHost(vm: FiveCardMontyViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FiveCardMontyLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FiveCardMontyArenaScreen(
        settings = settings,
        snapshot = snap,
        onPickSlot = vm::onPickSlot,
        onToggleTurnMode = vm::updateLiveTurnMode,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FiveCardMontyPauseModal(
          settings = settings,
          onSelectFormat = vm::updateLiveFormat,
          onSelectVariant = vm::updateLiveVariant,
          onSelectTurnMode = vm::updateLiveTurnMode,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FiveCardMontyVictoryModal(settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FiveCardMontyHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun BossBarrageHost(vm: BossBarrageViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      BossBarrageLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      BossBarrageArenaScreen(
        settings = settings,
        snapshot = snap,
        onMoveInput = vm::onMoveInput,
        onDirectTargetX = vm::onDirectTargetX,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        BossBarragePauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectSpeed = vm::updateLiveSpeed,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BossBarrageVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) BossBarrageHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun FloorDropHost(vm: FloorDropViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FloorDropLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FloorDropArenaScreen(
        settings = settings,
        snapshot = snap,
        onMoveInput = vm::onMoveInput,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FloorDropPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectGridSize = vm::updateLiveGridSize,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FloorDropVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FloorDropHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun GuitarDuelHost(vm: GuitarDuelViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      GuitarDuelLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      GuitarDuelArenaScreen(
        settings = settings,
        snapshot = snap,
        onLaneInput = vm::onLaneInput,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        GuitarDuelPauseModal(
          settings = settings,
          onSelectTrack = vm::updateLiveTrack,
          onSelectDifficulty = vm::updateLiveDifficulty,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        GuitarDuelVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) GuitarDuelHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun GateRushHost(vm: GateRushViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      GateRushLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      GateRushArenaScreen(
        settings = settings,
        snapshot = snap,
        onMoveInput = vm::onMoveInput,
        onDirectTargetX = vm::onDirectTargetX,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        GateRushPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectCourseLength = vm::updateLiveCourseLength,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        GateRushVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) GateRushHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun JumpRopeHost(vm: JumpRopeViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      JumpRopeLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      JumpRopeArenaScreen(
        settings = settings,
        snapshot = snap,
        onJumpPress = vm::onJumpPress,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        JumpRopePauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectTempo = vm::updateLiveTempo,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        JumpRopeVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) JumpRopeHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun EggHuntHost(vm: EggHuntViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      EggHuntLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      EggHuntArenaScreen(
        settings = settings,
        snapshot = snap,
        onMoveInput = vm::onMoveInput,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        EggHuntPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectEggCount = vm::updateLiveEggCount,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        EggHuntVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) EggHuntHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun SkeeballHost(vm: SkeeballViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      SkeeballLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      SkeeballArenaScreen(
        settings = settings,
        snapshot = snap,
        computePreview = vm.engine::computePreview,
        onLaunchBall = vm::onLaunchBall,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        SkeeballPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectFormat = vm::updateLiveFormat,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        SkeeballVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) SkeeballHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun LawnMowerHost(vm: LawnMowerViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      LawnMowerLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      LawnMowerArenaScreen(
        settings = settings,
        snapshot = snap,
        onMoveInput = vm::onMoveInput,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        LawnMowerPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectLayout = vm::updateLiveLayout,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        LawnMowerVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) LawnMowerHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun ChessHost(vm: ChessViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      ChessLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      ChessArenaScreen(
        snapshot = snap,
        settings = settings,
        onTapSquare = vm::onTapSquare,
        onChoosePromotion = vm::onChoosePromotion,
        onCancelPromotion = vm::onCancelPromotion,
        onUndo = vm::onUndoMove,
        onToggleFlipMode = {
          val next =
            if (settings.turnView == ChessTurnView.FLIP_180_TURNS) ChessTurnView.FIXED_BOARD
            else ChessTurnView.FLIP_180_TURNS
          vm.updateLiveTurnView(next)
        },
        onPause = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        ChessPauseModal(
          settings = settings,
          onSelectTimeControl = vm::updateLiveTimeControl,
          onSelectTurnView = vm::updateLiveTurnView,
          onSelectPalette = vm::updateLivePalette,
          onToggleHints = { vm.updateSettings(settings.copy(showLegalHints = it)) },
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResign = vm::onResign,
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        ChessVictoryModal(snap, settings, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) ChessHowToPlayDialog(vm::closeHowToPlay)
  }
}

@Composable
fun FlappyHost(vm: FlappyViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      FlappyLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      FlappyArenaScreen(
        settings = settings,
        snapshot = snap,
        onFlap = vm::onFlap,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        FlappyPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectSpeed = vm::updateLiveSpeed,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        FlappyVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) FlappyHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun CraftBenchHost(vm: CraftBenchViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      CraftBenchLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      CraftBenchArenaScreen(
        settings = settings,
        snapshot = snap,
        onPlaceMaterial = vm::onPlaceMaterial,
        onMoveSlot = vm::onMoveSlot,
        onClearSlot = vm::onClearSlot,
        onClearBench = vm::onClearBench,
        onAttemptCraft = vm::onAttemptCraft,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        CraftBenchPauseModal(
          settings = settings,
          onSelectHintMode = vm::updateLiveHintMode,
          onSelectOrderCount = vm::updateLiveOrderCount,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        CraftBenchVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) CraftBenchHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun ArcadeHoopsHost(vm: ArcadeHoopsViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      ArcadeHoopsLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      ArcadeHoopsArenaScreen(
        settings = settings,
        snapshot = snap,
        onLaunchBall = vm::onLaunchBall,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        ArcadeHoopsPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectSpeed = vm::updateLiveSpeed,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        ArcadeHoopsVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) ArcadeHoopsHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun CoinPusherHost(vm: CoinPusherViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      CoinPusherLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      CoinPusherArenaScreen(
        settings = settings,
        snapshot = snap,
        onDropCoin = vm::onDropCoin,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        CoinPusherPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        CoinPusherVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) CoinPusherHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun WhackMoleHost(vm: WhackMoleViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      WhackMoleLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      WhackMoleArenaScreen(
        settings = settings,
        snapshot = snap,
        onWhackCompetitive = vm::onWhackCompetitive,
        onWhackCoop = vm::onWhackCoop,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        WhackMolePauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectSpeed = vm::updateLiveSpeed,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        WhackMoleVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) WhackMoleHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun HangmanHost(vm: HangmanViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val hostError by vm.hostError.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      HangmanLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      HangmanArenaScreen(
        settings = settings,
        snapshot = snap,
        hostError = hostError,
        onSubmitHostWord = vm::submitHostWord,
        onClearHostError = vm::clearHostError,
        onBeginFromHandoff = vm::beginFromHostHandoff,
        onGuessLetter = vm::guessLetter,
        onAttemptSolve = vm::attemptSolveWord,
        onUseHint = vm::useHint,
        onAdvanceNextRound = vm::advanceToNextRound,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        HangmanPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onSelectCategory = vm::updateLiveCategory,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        HangmanVictoryModal(settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) HangmanHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun WheelFortuneHost(vm: WheelFortuneViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      WheelFortuneLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      WheelFortuneArenaScreen(
        settings = settings,
        snapshot = snap,
        onSpinWheel = vm::onSpinWheel,
        onEnterBuyVowel = vm::onEnterBuyVowel,
        onCancelBuyVowel = vm::onCancelBuyVowel,
        onGuessLetter = vm::onGuessLetter,
        onAttemptSolve = vm::onAttemptSolve,
        onAdvanceNextRound = vm::onAdvanceNextRound,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        WheelFortunePauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        WheelFortuneVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) WheelFortuneHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun AsteroidsHost(vm: AsteroidsViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      AsteroidsLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      AsteroidsArenaScreen(
        settings = settings,
        snapshot = snap,
        onStickChange = vm::onStickChange,
        onFireChange = vm::onFireChange,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        AsteroidsPauseModal(
          settings = settings,
          onSelectVariant = vm::updateLiveVariant,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        AsteroidsVictoryModal(settings.gameMode, settings.paletteId, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) AsteroidsHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun BalloonArcheryHost(vm: BalloonArcheryViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      BalloonArcheryLobbyScreen(settings, stats, vm::updateSettings, vm::launchMatch, onBackToPicker, vm::openHowToPlay)
    } else {
      BalloonArcheryArenaScreen(
        settings = settings,
        snapshot = snap,
        onBowAim = vm::onBowAim,
        onBowRelease = vm::onBowRelease,
        onStartSecondTurn = vm::onStartSecondTurn,
        onSkipCpuTurn = vm::onSkipCpuTurn,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        BalloonArcheryPauseModal(
          settings = settings,
          onSelectMultiplayerMode = vm::updateLiveMultiplayerMode,
          onSelectPalette = vm::updateLivePalette,
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onSetupHub = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        BalloonArcheryVictoryModal(settings, snap, vm::restartMatch, vm::returnToLobby)
      }
    }
    if (howToPlay) BalloonArcheryHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}

@Composable
fun PongHost(vm: PongViewModel, onBackToPicker: () -> Unit) {
  val settings by vm.settings.collectAsStateWithLifecycle()
  val stats by vm.stats.collectAsStateWithLifecycle()
  val screen by vm.screenState.collectAsStateWithLifecycle()
  val countdown by vm.countdownText.collectAsStateWithLifecycle()
  val snap by vm.snapshot.collectAsStateWithLifecycle()
  val howToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

  LaunchedEffect(screen) {
    if (screen == MatchScreen.PLAYING) {
      var last = withFrameNanos { it }
      while (true) {
        val now = withFrameNanos { it }
        val dt = (now - last) / 1_000_000_000f
        last = now
        vm.stepFrame(dt)
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
      MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
      MatchScreen.LOBBY -> onBackToPicker()
    }
  }

  Box(Modifier.fillMaxSize()) {
    if (screen == MatchScreen.LOBBY) {
      PongLobbyScreen(
        settings = settings,
        stats = stats,
        onUpdateSettings = vm::updateSettings,
        onLaunchMatch = vm::launchMatch,
        onBackToPicker = onBackToPicker,
        onOpenHowToPlay = vm::openHowToPlay,
      )
    } else {
      PongArenaScreen(
        settings = settings,
        snapshot = snap,
        screenState = screen,
        countdownText = countdown,
        onPaddleTarget = vm::setPaddleTarget,
        onPauseClick = vm::pauseMatch,
      )
      if (screen == MatchScreen.PAUSED) {
        PongPauseModal(
          settings = settings,
          onSelectPalette = vm::updateLivePalette,
          onTogglePowerUps = { vm.updateSettings(settings.copy(powerUpsEnabled = it)) },
          onToggleSound = { vm.updateSettings(settings.copy(soundEnabled = it)) },
          onResume = vm::resumeMatch,
          onRestart = vm::restartMatch,
          onLobby = vm::returnToLobby,
        )
      } else if (screen == MatchScreen.VICTORY) {
        PongVictoryModal(
          settings = settings,
          snapshot = snap,
          onPlayAgain = vm::restartMatch,
          onLobby = vm::returnToLobby,
        )
      }
    }
    if (howToPlay) PongHowToPlayDialog(settings.paletteId, vm::closeHowToPlay)
  }
}
