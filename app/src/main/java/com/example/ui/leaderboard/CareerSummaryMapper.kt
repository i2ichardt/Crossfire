package com.example.ui.leaderboard

import com.example.model.ArcadeGame
import com.example.ui.hub.HubStatsBundle

/**
 * Extracts a concise Career Standings summary from [HubStatsBundle] for any of the 63 games
 * so every game's Leaderboard modal displays both Top 10 High Scores and lifetime career records.
 */
fun careerSummaryFor(game: ArcadeGame, stats: HubStatsBundle): GameCareerSummary? =
  when (game) {
    ArcadeGame.PICKER -> null
    ArcadeGame.CROSSFIRE -> GameCareerSummary(stats.crossfire.totalMatches, stats.crossfire.p1Wins, stats.crossfire.p2Wins, stats.crossfire.cpuWins, "GOALS", "${stats.crossfire.totalGoalsScored}")
    ArcadeGame.COMBAT -> GameCareerSummary(stats.combat.totalMatches, stats.combat.p1Wins, stats.combat.p2Wins, stats.combat.cpuWins, "MATCHES", "${stats.combat.totalMatches}")
    ArcadeGame.NASCAR -> GameCareerSummary(stats.nascar.totalRaces, stats.nascar.p1Wins, stats.nascar.p2Wins, stats.nascar.cpuWins, "PITS", "${stats.nascar.totalPitStops}")
    ArcadeGame.BASE_DEFENSE -> GameCareerSummary(stats.baseDefense.totalMatches, stats.baseDefense.p1Wins, stats.baseDefense.p2Wins, stats.baseDefense.cpuWins, "BEST", "${stats.baseDefense.bestSurvivalSec}s")
    ArcadeGame.HOLD_STEADY -> GameCareerSummary(stats.holdSteady.totalMatches, stats.holdSteady.p1Wins, stats.holdSteady.p2Wins, stats.holdSteady.cpuWins, "LONGEST", "${stats.holdSteady.longestHoldSec}s")
    ArcadeGame.ROAD_RUNNER -> GameCareerSummary(stats.roadRunner.totalMatches, stats.roadRunner.p1Wins, stats.roadRunner.p2Wins, stats.roadRunner.cpuWins, "BEST", "${stats.roadRunner.bestSurvivalSec}s")
    ArcadeGame.ROBOT_BOXING -> GameCareerSummary(stats.robotBoxing.totalMatches, stats.robotBoxing.p1Wins, stats.robotBoxing.p2Wins, stats.robotBoxing.cpuWins, "KOs", "${stats.robotBoxing.totalKnockouts}")
    ArcadeGame.SOLITAIRE_RACE -> GameCareerSummary(stats.solitaire.totalMatches, stats.solitaire.p1Wins, stats.solitaire.p2Wins, stats.solitaire.cpuWins, "FASTEST", if (stats.solitaire.fastestClearSec > 0) "${stats.solitaire.fastestClearSec}s" else "--")
    ArcadeGame.SAND_DRAIN -> GameCareerSummary(stats.sandDrain.totalMatches, stats.sandDrain.p1Wins, stats.sandDrain.p2Wins, stats.sandDrain.cpuWins, "FASTEST", if (stats.sandDrain.fastestClearSec > 0) "${stats.sandDrain.fastestClearSec}s" else "--")
    ArcadeGame.SCRATCH_RACE -> GameCareerSummary(stats.scratchRace.totalMatches, stats.scratchRace.p1Wins, stats.scratchRace.p2Wins, stats.scratchRace.cpuWins, "CARDS", "${stats.scratchRace.totalTicketsScratched}")
    ArcadeGame.DOT_LINK -> GameCareerSummary(stats.dotLink.totalMatches, stats.dotLink.p1Wins, stats.dotLink.p2Wins, stats.dotLink.cpuWins, "BEST CHAIN", "${stats.dotLink.bestChain}")
    ArcadeGame.CONNECT_FOUR -> GameCareerSummary(stats.connectFour.totalMatches, stats.connectFour.p1Wins, stats.connectFour.p2Wins, stats.connectFour.cpuWins, "MATCHES", "${stats.connectFour.totalMatches}")
    ArcadeGame.CHECKERS -> GameCareerSummary(stats.checkers.totalMatches, stats.checkers.p1Wins, stats.checkers.p2Wins, stats.checkers.cpuWins, "MATCHES", "${stats.checkers.totalMatches}")
    ArcadeGame.TIC_TAC_TOE -> GameCareerSummary(stats.ticTacToe.totalMatches, stats.ticTacToe.p1Wins, stats.ticTacToe.p2Wins, stats.ticTacToe.cpuWins, "MATCHES", "${stats.ticTacToe.totalMatches}")
    ArcadeGame.DOTS_BOXES -> GameCareerSummary(stats.dotsBoxes.totalMatches, stats.dotsBoxes.p1Wins, stats.dotsBoxes.p2Wins, stats.dotsBoxes.cpuWins, "MATCHES", "${stats.dotsBoxes.totalMatches}")
    ArcadeGame.FLICK_SHUFFLE -> GameCareerSummary(stats.flickShuffle.totalMatches, stats.flickShuffle.p1Wins, stats.flickShuffle.p2Wins, stats.flickShuffle.cpuWins, "BULLSEYES", "${stats.flickShuffle.bullseyesScored}")
    ArcadeGame.FLICK_SOCCER -> GameCareerSummary(stats.flickSoccer.totalMatches, stats.flickSoccer.p1Wins, stats.flickSoccer.p2Wins, stats.flickSoccer.cpuWins, "GOALS", "${stats.flickSoccer.totalGoals}")
    ArcadeGame.SLINGSHOT_SIEGE -> GameCareerSummary(stats.slingshotSiege.totalMatches, stats.slingshotSiege.p1Wins, stats.slingshotSiege.p2Wins, stats.slingshotSiege.cpuWins, "CRUSHED", "${stats.slingshotSiege.fortressesCrushed}")
    ArcadeGame.SLING_PUCK -> GameCareerSummary(stats.slingPuck.totalMatches, stats.slingPuck.p1Wins, stats.slingPuck.p2Wins, stats.slingPuck.cpuWins, "SHOTS", "${stats.slingPuck.totalShotsSlung}")
    ArcadeGame.PLUMBER_DASH -> GameCareerSummary(stats.plumberDash.totalMatches, stats.plumberDash.p1Wins, stats.plumberDash.p2Wins, stats.plumberDash.cpuWins, "CLEARS", "${stats.plumberDash.totalLevelsCleared}")
    ArcadeGame.RED_LIGHT_GREEN_LIGHT -> GameCareerSummary(stats.redLight.totalMatches, stats.redLight.p1Wins, stats.redLight.p2Wins, stats.redLight.cpuWins, "ZAPPED", "${stats.redLight.totalRedCaught}")
    ArcadeGame.SIMON_BLITZ -> GameCareerSummary(stats.simonBlitz.totalMatches, stats.simonBlitz.p1Wins, stats.simonBlitz.p2Wins, stats.simonBlitz.cpuWins, "CHAIN", "${stats.simonBlitz.bestChain}")
    ArcadeGame.CORNHOLE_TOSS -> GameCareerSummary(stats.cornhole.totalMatches, stats.cornhole.p1Wins, stats.cornhole.p2Wins, stats.cornhole.cpuWins, "HOLES", "${stats.cornhole.totalCornholes}")
    ArcadeGame.GAUNTLET_MAZE -> GameCareerSummary(stats.gauntlet.totalMatches, stats.gauntlet.p1Wins, stats.gauntlet.p2Wins, stats.gauntlet.cpuWins, "RESETS", "${stats.gauntlet.totalResets}")
    ArcadeGame.SPACE_INVADERS -> GameCareerSummary(stats.invaders.totalMatches, stats.invaders.p1Wins, stats.invaders.p2Wins, stats.invaders.cpuWins, "HIGH", "${stats.invaders.highScore}")
    ArcadeGame.SNAP_MATCH -> GameCareerSummary(stats.snapMatch.totalMatches, stats.snapMatch.p1Wins, stats.snapMatch.p2Wins, stats.snapMatch.cpuWins, "FASTEST", if (stats.snapMatch.fastestSnapMs > 0) "${stats.snapMatch.fastestSnapMs}ms" else "--")
    ArcadeGame.WOODEN_MAZE -> GameCareerSummary(stats.woodenMaze.totalMatches, stats.woodenMaze.p1Wins, stats.woodenMaze.p2Wins, stats.woodenMaze.cpuWins, "CO-OP", "${stats.woodenMaze.coopClears}")
    ArcadeGame.MOTO_CROSS -> GameCareerSummary(stats.motoCross.totalRaces, stats.motoCross.p1Wins, stats.motoCross.p2Wins, stats.motoCross.cpuWins, "BEST", if (stats.motoCross.bestTimeTenthsSec > 0) "${stats.motoCross.bestTimeTenthsSec / 10f}s" else "--")
    ArcadeGame.FOOS_KICK -> GameCareerSummary(stats.foosKick.totalMatches, stats.foosKick.p1Wins, stats.foosKick.p2Wins, stats.foosKick.cpuWins, "KICKS", "${stats.foosKick.totalKicksWon}")
    ArcadeGame.MINESWEEPER -> GameCareerSummary(stats.minesweeper.totalMatches, stats.minesweeper.p1Wins, stats.minesweeper.p2Wins, stats.minesweeper.cpuWins, "CLEARED", "${stats.minesweeper.totalBoardsCleared}")
    ArcadeGame.GALLERY_SHOOT -> GameCareerSummary(stats.gallery.totalMatches, stats.gallery.p1Wins, stats.gallery.p2Wins, stats.gallery.cpuWins, "HIGH", "${stats.gallery.highScore}")
    ArcadeGame.ZIPPER_BLITZ -> GameCareerSummary(stats.zipper.totalMatches, stats.zipper.p1Wins, stats.zipper.p2Wins, stats.zipper.cpuWins, "ZIPS", "${stats.zipper.totalUnzipped}")
    ArcadeGame.FRUIT_SLICE -> GameCareerSummary(stats.fruitSlice.totalMatches, stats.fruitSlice.p1Wins, stats.fruitSlice.p2Wins, stats.fruitSlice.cpuWins, "HIGH", "${stats.fruitSlice.highScore}")
    ArcadeGame.DERBY_LOGIC -> GameCareerSummary(stats.derby.totalMatches, stats.derby.p1Wins, stats.derby.p2Wins, stats.derby.cpuWins, "BEST", "$${stats.derby.bestBankroll}")
    ArcadeGame.FROGGER_DUEL -> GameCareerSummary(stats.frogger.totalMatches, stats.frogger.p1Wins, stats.frogger.p2Wins, stats.frogger.cpuWins, "HOPS", "${stats.frogger.totalCrossings}")
    ArcadeGame.BISTRO_COOP -> GameCareerSummary(stats.bistro.totalMatches, stats.bistro.shiftsCleared, 0, 0, "HIGH", "${stats.bistro.highScore}")
    ArcadeGame.HARVEST_COOP -> GameCareerSummary(stats.harvest.totalMatches, stats.harvest.quotasCleared, 0, 0, "HIGH", "${stats.harvest.highScore}")
    ArcadeGame.SLIDE_PUZZLE -> GameCareerSummary(stats.slidePuzzle.totalMatches, stats.slidePuzzle.p1Wins, stats.slidePuzzle.p2Wins, stats.slidePuzzle.cpuWins, "SOLVED", "${stats.slidePuzzle.totalPuzzlesSolved}")
    ArcadeGame.COLOR_BY_NUMBER -> GameCareerSummary(stats.colorNumber.totalMatches, stats.colorNumber.p1Wins, stats.colorNumber.p2Wins, stats.colorNumber.cpuWins, "CELLS", "${stats.colorNumber.totalCellsPainted}")
    ArcadeGame.MIRROR_LASER -> GameCareerSummary(stats.mirrorLaser.totalMatches, stats.mirrorLaser.p1Wins, stats.mirrorLaser.p2Wins, stats.mirrorLaser.cpuWins, "BEAMS", "${stats.mirrorLaser.totalBeamsSolved}")
    ArcadeGame.MINI_GOLF -> GameCareerSummary(stats.miniGolf.totalMatches, stats.miniGolf.p1Wins, stats.miniGolf.p2Wins, stats.miniGolf.cpuWins, "ACES", "${stats.miniGolf.holesInOne}")
    ArcadeGame.BOWLING -> GameCareerSummary(stats.bowling.totalMatches, stats.bowling.p1Wins, stats.bowling.p2Wins, stats.bowling.cpuWins, "HIGH", "${stats.bowling.highScore}")
    ArcadeGame.MEMORY_MATCH -> GameCareerSummary(stats.memoryMatch.totalMatches, stats.memoryMatch.p1Wins, stats.memoryMatch.p2Wins, stats.memoryMatch.cpuWins, "PAIRS", "${stats.memoryMatch.totalPairsFound}")
    ArcadeGame.KING_GUARD -> GameCareerSummary(stats.kingGuard.totalRuns, stats.kingGuard.victories, 0, 0, "BEST WAVE", "${stats.kingGuard.bestWave}")
    ArcadeGame.FIVE_CARD_MONTY -> GameCareerSummary(stats.fiveCardMonty.totalMatches, stats.fiveCardMonty.p1Wins, stats.fiveCardMonty.p2Wins, stats.fiveCardMonty.cpuWins, "ELIMS", "${stats.fiveCardMonty.totalEliminations}")
    ArcadeGame.BOSS_BARRAGE -> GameCareerSummary(stats.bossBarrage.totalMatches, stats.bossBarrage.p1Wins, stats.bossBarrage.p2Wins, stats.bossBarrage.cpuWins, "BEST", "${stats.bossBarrage.bestSurvivalSec}s")
    ArcadeGame.FLOOR_DROP -> GameCareerSummary(stats.floorDrop.totalMatches, stats.floorDrop.p1Wins, stats.floorDrop.p2Wins, stats.floorDrop.cpuWins, "BEST", "${stats.floorDrop.bestSurvivalSec}s")
    ArcadeGame.GUITAR_DUEL -> GameCareerSummary(stats.guitarDuel.totalMatches, stats.guitarDuel.p1Wins, stats.guitarDuel.p2Wins, stats.guitarDuel.cpuWins, "HIGH", "${stats.guitarDuel.highScore}")
    ArcadeGame.GATE_RUSH_3D -> GameCareerSummary(stats.gateRush.totalMatches, stats.gateRush.p1Wins, stats.gateRush.p2Wins, stats.gateRush.cpuWins, "PEAK", "×${stats.gateRush.bestArmyCount}")
    ArcadeGame.JUMP_ROPE -> GameCareerSummary(stats.jumpRope.totalMatches, stats.jumpRope.p1Wins, stats.jumpRope.p2Wins, stats.jumpRope.cpuWins, "STREAK", "${stats.jumpRope.bestStreak}")
    ArcadeGame.EGG_HUNT -> GameCareerSummary(stats.eggHunt.totalMatches, stats.eggHunt.p1Wins, stats.eggHunt.p2Wins, stats.eggHunt.cpuWins, "BEST", "${stats.eggHunt.bestSingleMatchEggs}")
    ArcadeGame.SKEEBALL -> GameCareerSummary(stats.skeeball.totalMatches, stats.skeeball.p1Wins, stats.skeeball.p2Wins, stats.skeeball.cpuWins, "HIGH", "${stats.skeeball.highScore}")
    ArcadeGame.LAWN_MOWER -> GameCareerSummary(stats.lawnMower.totalMatches, stats.lawnMower.p1Wins, stats.lawnMower.p2Wins, stats.lawnMower.cpuWins, "BEST", "${stats.lawnMower.bestCoveragePct}%")
    ArcadeGame.CHESS -> GameCareerSummary(stats.chess.totalMatches, stats.chess.p1Wins, stats.chess.p2Wins, stats.chess.cpuWins, "MATES", "${stats.chess.checkmates}")
    ArcadeGame.FLAPPY_DUEL -> GameCareerSummary(stats.flappy.totalMatches, stats.flappy.p1Wins, stats.flappy.p2Wins, stats.flappy.cpuWins, "HIGH", "${stats.flappy.highScore}")
    ArcadeGame.CRAFT_BENCH -> GameCareerSummary(stats.craftBench.totalMatches, stats.craftBench.p1Wins, stats.craftBench.p2Wins, stats.craftBench.cpuWins, "FASTEST", if (stats.craftBench.fastestWinSec > 0) "${stats.craftBench.fastestWinSec}s" else "--")
    ArcadeGame.ARCADE_HOOPS -> GameCareerSummary(stats.arcadeHoops.totalMatches, stats.arcadeHoops.p1Wins, stats.arcadeHoops.p2Wins, stats.arcadeHoops.cpuWins, "HIGH", "${stats.arcadeHoops.highScore}")
    ArcadeGame.COIN_PUSHER -> GameCareerSummary(stats.coinPusher.totalMatches, stats.coinPusher.p1Wins, stats.coinPusher.p2Wins, stats.coinPusher.cpuWins, "HIGH", "${stats.coinPusher.highScore}")
    ArcadeGame.WHACK_A_MOLE -> GameCareerSummary(stats.whackMole.totalMatches, stats.whackMole.p1Wins, stats.whackMole.p2Wins, stats.whackMole.cpuWins, "HIGH", "${stats.whackMole.highScore}")
    ArcadeGame.HANGMAN -> GameCareerSummary(stats.hangman.totalMatches, stats.hangman.p1Wins, stats.hangman.p2Wins, 0, "STREAK", "${stats.hangman.bestStreak}")
    ArcadeGame.WHEEL_OF_FORTUNE -> GameCareerSummary(stats.wheelFortune.totalMatches, stats.wheelFortune.p1Wins, stats.wheelFortune.p2Wins, stats.wheelFortune.cpuWins, "BEST", "$${stats.wheelFortune.highestBank}")
    ArcadeGame.ASTEROIDS -> GameCareerSummary(stats.asteroids.totalMatches, stats.asteroids.p1Wins, stats.asteroids.p2Wins, stats.asteroids.cpuWins, "CO-OP", "${stats.asteroids.coopHighScore}")
    ArcadeGame.BALLOON_ARCHERY -> GameCareerSummary(stats.balloonArchery.totalMatches, stats.balloonArchery.p1Wins, stats.balloonArchery.p2Wins, stats.balloonArchery.cpuWins, "HIGH", "${stats.balloonArchery.highScore}")
    ArcadeGame.PONG -> GameCareerSummary(stats.pong.totalMatches, stats.pong.p1Wins, stats.pong.p2Wins, stats.pong.cpuWins, "RALLY", "${stats.pong.longestRally}")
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
      val s = com.example.suite.SuiteStatsStore.statsOf(game)
      val label =
        when (game) {
          ArcadeGame.HILL_CLIMB -> "BEST"
          ArcadeGame.TOWER_STACK -> "FLOORS"
          ArcadeGame.MANCALA -> "STONES"
          else -> "HIGH"
        }
      val value =
        when (game) {
          ArcadeGame.HILL_CLIMB -> "${s.highScore}m"
          else -> "${s.highScore}"
        }
      GameCareerSummary(s.totalMatches, s.p1Wins, s.p2Wins, s.cpuWins, label, value)
    }
  }
