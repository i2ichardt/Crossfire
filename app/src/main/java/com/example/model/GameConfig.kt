package com.example.model

data class MatchSettings(
  val gameMode: GameMode = GameMode.ONE_PLAYER_CPU,
  val arenaTheme: ArenaTheme = ArenaTheme.RETRO_NEON,
  val playfield: PlayfieldId = PlayfieldId.CLASSIC_COURT,
  val cpuDifficulty: CpuDifficulty = CpuDifficulty.CHALLENGER,
  val targetGoalLimit: Int = 5,
  val puckSetup: PuckSetup = PuckSetup.DUAL_PUCKS,
  val goalGuardWidth: GoalGuardWidth = GoalGuardWidth.STANDARD,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
)

data class LifetimeStats(
  val p1Wins: Int = 0,
  val p2Wins: Int = 0,
  val cpuWins: Int = 0,
  val totalMatches: Int = 0,
  val totalGoalsScored: Int = 0,
)
