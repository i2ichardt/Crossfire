package com.example

import com.example.boardgames.ConnectFourEngine
import com.example.gallery.GalleryEngine
import com.example.gallery.GallerySoundEvent
import com.example.mirrorlaser.MirrorLaserEngine
import com.example.mirrorlaser.MirrorSoundEvent
import com.example.model.BoardGameSettings
import com.example.model.CpuDifficulty
import com.example.model.GalleryControlMode
import com.example.model.GallerySettings
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.GameMode
import com.example.model.MirrorGridSize
import com.example.model.MirrorLaserSettings
import com.example.model.MirrorLaserVariant
import com.example.model.SlideGridSize
import com.example.model.SlidePuzzleSettings
import com.example.model.SlidePuzzleVariant
import com.example.slidepuzzle.SlidePuzzleEngine
import com.example.slidepuzzle.SlideSoundEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CpuDifficultyScalingTest {

  @Test
  fun cpuDifficulty_hasTenMonotonicLevelsAndPreservesLegacyNames() {
    assertEquals(10, CpuDifficulty.entries.size)
    assertEquals(CpuDifficulty.LVL_1, CpuDifficulty.fromLevel(0))
    assertEquals(CpuDifficulty.LVL_1, CpuDifficulty.fromLevel(-5))
    assertEquals(CpuDifficulty.ROOKIE, CpuDifficulty.fromLevel(3))
    assertEquals(CpuDifficulty.CHALLENGER, CpuDifficulty.fromLevel(5))
    assertEquals(CpuDifficulty.ACE, CpuDifficulty.fromLevel(10))
    assertEquals(CpuDifficulty.ACE, CpuDifficulty.fromLevel(99))

    for (i in 1 until CpuDifficulty.entries.size) {
      val prev = CpuDifficulty.entries[i - 1]
      val curr = CpuDifficulty.entries[i]
      assertEquals(i + 1, curr.level)
      assertTrue("${curr.name} skill should exceed ${prev.name}", curr.skill > prev.skill)
      assertTrue(curr.reactionIntervalSec < prev.reactionIntervalSec)
    }

    assertEquals(0f, CpuDifficulty.LVL_1.skill, 0.0001f)
    assertEquals(1f, CpuDifficulty.ACE.skill, 0.0001f)
    assertEquals(10f, CpuDifficulty.LVL_1.lerp(10f, 100f), 0.001f)
    assertEquals(100f, CpuDifficulty.ACE.lerp(10f, 100f), 0.001f)
    assertTrue(CpuDifficulty.CHALLENGER.lerp(10f, 100f) in 45f..55f)
  }

  @Test
  fun slidePuzzle_higherDifficultyMovesFasterAndSolvesMoreThanCasual() {
    val casual = SlidePuzzleEngine()
    casual.resetMatch(
      SlidePuzzleSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = SlidePuzzleVariant.SCORE_RUSH,
        gridSize = SlideGridSize.MINI_3X3,
        cpuDifficulty = CpuDifficulty.LVL_1,
        rushTimeSec = 30,
      ),
      seed = 404L,
    )
    val evCasual = mutableListOf<SlideSoundEvent>()
    repeat(360) { casual.step(SlidePuzzleEngine.FIXED_DT, evCasual) } // 4 seconds

    val ace = SlidePuzzleEngine()
    ace.resetMatch(
      SlidePuzzleSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = SlidePuzzleVariant.SCORE_RUSH,
        gridSize = SlideGridSize.MINI_3X3,
        cpuDifficulty = CpuDifficulty.ACE,
        rushTimeSec = 30,
      ),
      seed = 404L,
    )
    val evAce = mutableListOf<SlideSoundEvent>()
    repeat(360) { ace.step(SlidePuzzleEngine.FIXED_DT, evAce) } // 4 seconds

    val casualActivity = casual.snapshot.p2Board.moves + casual.snapshot.p2Board.score
    val aceActivity = ace.snapshot.p2Board.moves + ace.snapshot.p2Board.score
    assertTrue(
      "Expected Ace CPU ($aceActivity) to outperform Casual Lv1 CPU ($casualActivity)",
      aceActivity > casualActivity,
    )
  }

  @Test
  fun mirrorLaser_aceOutperformsCasualInPhotonRush() {
    val casual = MirrorLaserEngine()
    casual.resetMatch(
      MirrorLaserSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = MirrorLaserVariant.PHOTON_RUSH,
        gridSize = MirrorGridSize.LAB_5X5,
        cpuDifficulty = CpuDifficulty.LVL_1,
        rushTimeSec = 20,
      ),
      seed = 505L,
    )
    val evCasual = mutableListOf<MirrorSoundEvent>()
    repeat(540) { casual.step(MirrorLaserEngine.FIXED_DT, evCasual) } // 6 seconds

    val ace = MirrorLaserEngine()
    ace.resetMatch(
      MirrorLaserSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = MirrorLaserVariant.PHOTON_RUSH,
        gridSize = MirrorGridSize.LAB_5X5,
        cpuDifficulty = CpuDifficulty.ACE,
        rushTimeSec = 20,
      ),
      seed = 505L,
    )
    val evAce = mutableListOf<MirrorSoundEvent>()
    repeat(540) { ace.step(MirrorLaserEngine.FIXED_DT, evAce) } // 6 seconds

    assertTrue(
      "Expected Ace score/moves (${ace.snapshot.p2Board.score}, ${ace.snapshot.p2Board.moves}) to beat Lv1 (${casual.snapshot.p2Board.score}, ${casual.snapshot.p2Board.moves})",
      ace.snapshot.p2Board.score > casual.snapshot.p2Board.score ||
        (ace.snapshot.p2Board.score == casual.snapshot.p2Board.score &&
          ace.snapshot.p2Board.moves > casual.snapshot.p2Board.moves),
    )
  }

  @Test
  fun gallery_aceScoresHigherThanCasual() {
    val casual = GalleryEngine()
    casual.resetMatch(
      GallerySettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = GalleryVariant.CARNIVAL_DUCKS,
        winRule = GalleryWinRule.TIMED,
        controlMode = GalleryControlMode.TAP_AIM,
        cpuDifficulty = CpuDifficulty.LVL_1,
        roundTimeSec = 20,
      ),
      seed = 606L,
    )
    val evCasual = mutableListOf<GallerySoundEvent>()
    repeat(600) { casual.step(GalleryEngine.FIXED_DT, evCasual) }

    val ace = GalleryEngine()
    ace.resetMatch(
      GallerySettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        variant = GalleryVariant.CARNIVAL_DUCKS,
        winRule = GalleryWinRule.TIMED,
        controlMode = GalleryControlMode.TAP_AIM,
        cpuDifficulty = CpuDifficulty.ACE,
        roundTimeSec = 20,
      ),
      seed = 606L,
    )
    val evAce = mutableListOf<GallerySoundEvent>()
    repeat(600) { ace.step(GalleryEngine.FIXED_DT, evAce) }

    assertTrue(
      "Expected Ace CPU (${ace.snapshot.p2Score}) to outscore Casual Lv1 CPU (${casual.snapshot.p2Score})",
      ace.snapshot.p2Score > casual.snapshot.p2Score,
    )
  }

  @Test
  fun connectFour_lowDifficultyReturnsValidMoveWithoutCrashing() {
    val casual = ConnectFourEngine()
    casual.resetMatch(
      BoardGameSettings(
        gameMode = GameMode.ONE_PLAYER_CPU,
        cpuDifficulty = CpuDifficulty.LVL_1,
        targetRounds = 1,
      ),
    )
    casual.dropDisc(3)
    val col = casual.chooseCpuColumn()
    assertTrue("Expected valid Connect Four column, got $col", col in 0 until ConnectFourEngine.COLS)
  }
}
