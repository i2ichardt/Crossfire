package com.example.ui.hub

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.parallax.DeviceTilt
import com.example.ui.parallax.MotionPreferences
import com.example.ui.parallax.MotionSettingsDialog
import com.example.ui.parallax.ParallaxIntensity
import com.example.ui.parallax.tiltCard
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.combat.CombatGeometry
import com.example.combat.CombatMaps
import com.example.model.ArcadeGame
import com.example.model.BaseDefensePaletteId
import com.example.model.BaseDefenseStats
import com.example.model.BoardGameStats
import com.example.model.BoardPaletteId
import com.example.model.CombatMapId
import com.example.model.CombatPaletteId
import com.example.model.CombatStats
import com.example.model.DotLinkStats
import com.example.model.FlickShufflePaletteId
import com.example.model.FlickShuffleStats
import com.example.model.FlickSoccerPaletteId
import com.example.model.FlickSoccerStats
import com.example.model.HoldSteadyPaletteId
import com.example.model.HoldSteadyStats
import com.example.model.LifetimeStats
import com.example.model.NascarPaletteId
import com.example.model.NascarStats
import com.example.model.NascarTrackId
import com.example.model.RoadRunnerPaletteId
import com.example.model.RoadRunnerStats
import com.example.model.RobotBoxingPaletteId
import com.example.model.RobotBoxingStats
import com.example.model.SandDrainPaletteId
import com.example.model.SandDrainStats
import com.example.model.ScratchPaletteId
import com.example.model.ScratchRaceStats
import com.example.model.SlingPuckPaletteId
import com.example.model.SlingPuckStats
import com.example.model.SlingshotSiegePaletteId
import com.example.model.SlingshotSiegeStats
import com.example.model.SolitairePaletteId
import com.example.model.SolitaireStats
import com.example.model.CornholePaletteId
import com.example.model.CornholeStats
import com.example.model.GauntletPaletteId
import com.example.model.GauntletStats
import com.example.model.InvadersPaletteId
import com.example.model.InvadersStats
import com.example.model.MotoCrossPaletteId
import com.example.model.MotoCrossStats
import com.example.model.PlumberDashPaletteId
import com.example.model.PlumberDashStats
import com.example.model.RedLightPaletteId
import com.example.model.RedLightStats
import com.example.model.SimonBlitzPaletteId
import com.example.model.SimonBlitzStats
import com.example.model.SnapMatchPaletteId
import com.example.model.SnapMatchStats
import com.example.model.WoodenMazePaletteId
import com.example.model.WoodenMazeStats
import com.example.model.FoosKickPaletteId
import com.example.model.FoosKickStats
import com.example.model.GalleryPaletteId
import com.example.model.GalleryStats
import com.example.model.MinesweeperPaletteId
import com.example.model.MinesweeperStats
import com.example.model.BistroPaletteId
import com.example.model.BistroStats
import com.example.model.DerbyPaletteId
import com.example.model.DerbyStats
import com.example.model.FroggerPaletteId
import com.example.model.FroggerStats
import com.example.model.FruitSlicePaletteId
import com.example.model.FruitSliceStats
import com.example.model.HarvestPaletteId
import com.example.model.HarvestStats
import com.example.model.SlidePuzzlePaletteId
import com.example.model.SlidePuzzleStats
import com.example.model.ZipperPaletteId
import com.example.model.ZipperStats
import com.example.model.ColorNumberPaletteId
import com.example.model.ColorNumberStats
import com.example.model.MirrorLaserPaletteId
import com.example.model.MirrorLaserStats
import com.example.model.MiniGolfPaletteId
import com.example.model.MiniGolfStats
import com.example.model.BowlingPaletteId
import com.example.model.BowlingStats
import com.example.model.MemoryMatchStats
import com.example.model.MemoryPaletteId
import com.example.model.KingGuardPaletteId
import com.example.model.KingGuardStats
import com.example.model.FiveCardMontyStats
import com.example.model.MontyPaletteId
import com.example.model.BossBarragePaletteId
import com.example.model.BossBarrageStats
import com.example.model.FloorDropPaletteId
import com.example.model.FloorDropStats
import com.example.model.GuitarDuelPaletteId
import com.example.model.GuitarDuelStats
import com.example.model.GateRushPaletteId
import com.example.model.GateRushStats
import com.example.model.JumpRopePaletteId
import com.example.model.JumpRopeStats
import com.example.model.EggHuntPaletteId
import com.example.model.EggHuntStats
import com.example.model.SkeeballPaletteId
import com.example.model.SkeeballStats
import com.example.model.LawnMowerPaletteId
import com.example.model.LawnMowerStats
import com.example.model.ChessPaletteId
import com.example.model.ChessStats
import com.example.model.FlappyPaletteId
import com.example.model.FlappyStats
import com.example.model.CraftPaletteId
import com.example.model.CraftBenchStats
import com.example.model.HoopsPaletteId
import com.example.model.ArcadeHoopsStats
import com.example.model.CoinPusherPaletteId
import com.example.model.CoinPusherStats
import com.example.model.WhackPaletteId
import com.example.model.WhackMoleStats
import com.example.model.HangmanPaletteId
import com.example.model.HangmanStats
import com.example.model.WheelPaletteId
import com.example.model.WheelFortuneStats
import com.example.model.WheelWedges
import com.example.model.AsteroidsPaletteId
import com.example.model.AsteroidsStats
import com.example.model.BalloonArcheryStats
import com.example.model.BalloonKind
import com.example.model.BalloonPaletteId
import com.example.model.PongPaletteId
import com.example.model.PongStats
import com.example.model.LeaderboardCatalog
import com.example.data.LeaderboardStore
import com.example.ui.leaderboard.AllGamesLeaderboardDialog
import com.example.ui.leaderboard.GameLeaderboardDialog
import com.example.ui.leaderboard.careerSummaryFor
import com.example.nascar.NascarGeometry
import com.example.nascar.NascarTrackRegistry
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.LocalArenaPalette
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class HubStatsBundle(
  val crossfire: LifetimeStats,
  val combat: CombatStats,
  val nascar: NascarStats,
  val baseDefense: BaseDefenseStats,
  val holdSteady: HoldSteadyStats,
  val roadRunner: RoadRunnerStats,
  val robotBoxing: RobotBoxingStats,
  val solitaire: SolitaireStats,
  val sandDrain: SandDrainStats,
  val connectFour: BoardGameStats,
  val checkers: BoardGameStats,
  val ticTacToe: BoardGameStats,
  val dotsBoxes: BoardGameStats,
  val dotLink: DotLinkStats,
  val scratchRace: ScratchRaceStats,
  val flickShuffle: FlickShuffleStats,
  val flickSoccer: FlickSoccerStats,
  val slingshotSiege: SlingshotSiegeStats,
  val slingPuck: SlingPuckStats,
  val plumberDash: PlumberDashStats,
  val redLight: RedLightStats,
  val simonBlitz: SimonBlitzStats,
  val cornhole: CornholeStats,
  val gauntlet: GauntletStats,
  val invaders: InvadersStats,
  val snapMatch: SnapMatchStats,
  val woodenMaze: WoodenMazeStats,
  val motoCross: MotoCrossStats,
  val foosKick: FoosKickStats,
  val minesweeper: MinesweeperStats,
  val gallery: GalleryStats,
  val zipper: ZipperStats,
  val fruitSlice: FruitSliceStats,
  val derby: DerbyStats,
  val frogger: FroggerStats,
  val bistro: BistroStats,
  val harvest: HarvestStats,
  val slidePuzzle: SlidePuzzleStats,
  val colorNumber: ColorNumberStats,
  val mirrorLaser: MirrorLaserStats,
  val miniGolf: MiniGolfStats,
  val bowling: BowlingStats,
  val memoryMatch: MemoryMatchStats,
  val kingGuard: KingGuardStats,
  val fiveCardMonty: FiveCardMontyStats,
  val bossBarrage: BossBarrageStats,
  val floorDrop: FloorDropStats,
  val guitarDuel: GuitarDuelStats,
  val gateRush: GateRushStats,
  val jumpRope: JumpRopeStats,
  val eggHunt: EggHuntStats,
  val skeeball: SkeeballStats,
  val lawnMower: LawnMowerStats,
  val chess: ChessStats,
  val flappy: FlappyStats,
  val craftBench: CraftBenchStats,
  val arcadeHoops: ArcadeHoopsStats,
  val coinPusher: CoinPusherStats,
  val whackMole: WhackMoleStats,
  val hangman: HangmanStats,
  val wheelFortune: WheelFortuneStats,
  val asteroids: AsteroidsStats,
  val balloonArchery: BalloonArcheryStats,
  val pong: PongStats,
)

@Composable
fun GamePickerScreen(
  stats: HubStatsBundle,
  onSelectGame: (ArcadeGame) -> Unit,
) {
  val palette = LocalArenaPalette.current
  var query by rememberSaveable { mutableStateOf("") }
  var categoryName by rememberSaveable { mutableStateOf<String?>(null) }
  var favoritesOnly by rememberSaveable { mutableStateOf(false) }
  val category = categoryName?.let { name -> HubCategory.entries.firstOrNull { it.name == name } }
  val favorites = HubPreferences.favorites
  val compact = HubPreferences.compactGrid
  val visible = remember(query, category, favoritesOnly, favorites) {
    HubCatalog.filter(query, category, favoritesOnly, favorites)
  }
  val gridState = rememberLazyGridState()
  val focusManager = LocalFocusManager.current
  var showHallOfFame by rememberSaveable { mutableStateOf(false) }
  var showSpinWheel by rememberSaveable { mutableStateOf(false) }
  var showQueueSheet by rememberSaveable { mutableStateOf(false) }
  var showStickers by rememberSaveable { mutableStateOf(false) }
  var showCrewSettings by rememberSaveable { mutableStateOf(false) }
  var activeLeaderboardGameName by rememberSaveable { mutableStateOf<String?>(null) }
  val activeLeaderboardGame = activeLeaderboardGameName?.let { n -> ArcadeGame.entries.firstOrNull { it.name == n } }
  val sunnyMode = com.example.suite.SuiteParkPrefs.sunnyMode

  Box(modifier = Modifier.fillMaxSize()) {
    com.example.ui.theme.AppStoreStudioBackdrop(
      drawableRes = com.example.R.drawable.img_studio_arcade_neon_1797419594813,
      topTint = if (sunnyMode) Color(0xFF040914) else palette.background,
      bottomTint = if (sunnyMode) Color(0xFF000000) else Color(0xFF040712),
      accentGlow = if (sunnyMode) Color(0xFFFDE047) else palette.p1Accent,
      secondaryGlow = palette.p2Accent,
      imageAlpha = if (sunnyMode) 0.25f else 0.56f,
    )
    HubAmbientBackdrop(Modifier.matchParentSize())
    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
    LazyVerticalGrid(
      state = gridState,
      columns = GridCells.Adaptive(minSize = if (compact) 156.dp else 340.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 1100.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
      horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp),
    ) {
      fun LazyGridScope.gameItem(game: ArcadeGame, content: @Composable () -> Unit) {
        if (game in visible) {
          item(key = game.name, contentType = if (compact) "compact" else "card") {
            CompositionLocalProvider(
              LocalHubCardGame provides game,
              LocalHubCompact provides compact,
              LocalHubOpenLeaderboard provides { g -> activeLeaderboardGameName = g.name },
            ) { content() }
          }
        }
      }

      item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
        HubHeader(
          query = query,
          onQueryChange = { query = it },
          category = category,
          onCategoryChange = { categoryName = it?.name },
          favoritesOnly = favoritesOnly,
          onFavoritesOnlyChange = { favoritesOnly = it },
          visibleCount = visible.size,
          compact = compact,
          onToggleCompact = { HubPreferences.updateCompactGrid(!compact) },
          onOpenHallOfFame = { focusManager.clearFocus(); showHallOfFame = true },
          onSelectGame = { focusManager.clearFocus(); onSelectGame(it) },
          onSearchDone = { focusManager.clearFocus() },
        )
      }

      item(key = "park_quick_bar", span = { GridItemSpan(maxLineSpan) }) {
        ParkQuickBar(
          onOpenSpinWheel = { focusManager.clearFocus(); showSpinWheel = true },
          onOpenQueue = { focusManager.clearFocus(); showQueueSheet = true },
          onOpenStickers = { focusManager.clearFocus(); showStickers = true },
          onOpenCrew = { focusManager.clearFocus(); showCrewSettings = true },
          onLaunchGame = { g -> focusManager.clearFocus(); onSelectGame(g) },
        )
      }

      if (visible.isEmpty()) {
        item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
          HubEmptyState(
            favoritesOnly = favoritesOnly,
            onClear = {
              query = ""
              categoryName = null
              favoritesOnly = false
            },
          )
        }
      }

      // 1. Crossfire Duel
      gameItem(ArcadeGame.CROSSFIRE) {
        ArcadeGameCard(
          title = "CROSSFIRE DUEL",
          description = "Blast steel ball bearings at 120Hz to drive Star & Triangle pucks into your rival's goal.",
          leftStat = "MATCHES ${stats.crossfire.totalMatches}",
          rightStat = "P1 ${stats.crossfire.p1Wins} · P2 ${stats.crossfire.p2Wins} · CPU ${stats.crossfire.cpuWins}",
          buttonLabel = "PLAY CROSSFIRE DUEL",
          testTag = "pick_crossfire_button",
          bgTop = palette.surfaceElevated,
          bgBottom = palette.surface,
          accent = palette.p1Accent,
          buttonTextColor = palette.background,
          onClick = { onSelectGame(ArcadeGame.CROSSFIRE) },
          badge = { CrossfirePreviewBadge(palette.p1Accent, palette.p2Accent, palette.starPuckFill, palette.background, Modifier.size(80.dp)) },
        )
      }

      // 2. Atari Combat
      gameItem(ArcadeGame.COMBAT) {
        val c = CombatPaletteId.ATARI_CLASSIC
        ArcadeGameCard(
          title = "ATARI COMBAT",
          description = "Classic 1977 arcade tank warfare! Navigate retro mazes with Tank-Pong ricochet shots and Stealth mode.",
          leftStat = "MATCHES ${stats.combat.totalMatches}",
          rightStat = "P1 ${stats.combat.p1Wins} · P2 ${stats.combat.p2Wins} · CPU ${stats.combat.cpuWins}",
          buttonLabel = "PLAY ATARI COMBAT",
          testTag = "pick_combat_button",
          bgTop = c.hudBg,
          bgBottom = Color(0xFF3E0A03),
          accent = c.wallColor,
          buttonTextColor = c.hudBg,
          onClick = { onSelectGame(ArcadeGame.COMBAT) },
          badge = { CombatPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 3. Stock Car 500
      gameItem(ArcadeGame.NASCAR) {
        val d = NascarPaletteId.DAYTONA_NIGHT
        ArcadeGameCard(
          title = "STOCK CAR 500",
          description = "High-speed NASCAR oval racing! Draft in the 6-car pack, manage RICH vs ECO fuel, and time Pit Stops.",
          leftStat = "RACES ${stats.nascar.totalRaces} · PITS ${stats.nascar.totalPitStops}",
          rightStat = "P1 ${stats.nascar.p1Wins} · P2 ${stats.nascar.p2Wins} · CPU ${stats.nascar.cpuWins}",
          buttonLabel = "RACE STOCK CAR 500",
          testTag = "pick_nascar_button",
          bgTop = d.stadiumBg,
          bgBottom = d.asphaltColor,
          accent = d.wallAccent,
          buttonTextColor = d.stadiumBg,
          onClick = { onSelectGame(ArcadeGame.NASCAR) },
          badge = { NascarPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 4. Base Siege
      gameItem(ArcadeGame.BASE_DEFENSE) {
        val b = BaseDefensePaletteId.ORBITAL_GRID
        ArcadeGameCard(
          title = "BASE SIEGE",
          description = "Enemies emerge from the middle rift toward your base! Tap fast to zap them — longest survivor wins.",
          leftStat = "BEST ${stats.baseDefense.bestSurvivalSec}s · MATCHES ${stats.baseDefense.totalMatches}",
          rightStat = "P1 ${stats.baseDefense.p1Wins} · P2 ${stats.baseDefense.p2Wins} · CPU ${stats.baseDefense.cpuWins}",
          buttonLabel = "PLAY BASE SIEGE",
          testTag = "pick_base_defense_button",
          bgTop = b.bgColor,
          bgBottom = b.gridColor,
          accent = b.riftColor,
          buttonTextColor = b.bgColor,
          onClick = { onSelectGame(ArcadeGame.BASE_DEFENSE) },
          badge = { BaseDefensePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 5. Hold The Line
      gameItem(ArcadeGame.HOLD_STEADY) {
        val hv = HoldSteadyPaletteId.HIGH_VOLTAGE
        ArcadeGameCard(
          title = "HOLD THE LINE",
          description = "Both players touch & hold their half of the screen at once — first person to let go or slip loses!",
          leftStat = "BEST ${stats.holdSteady.longestHoldSec}s · MATCHES ${stats.holdSteady.totalMatches}",
          rightStat = "P1 ${stats.holdSteady.p1Wins} · P2 ${stats.holdSteady.p2Wins} · CPU ${stats.holdSteady.cpuWins}",
          buttonLabel = "PLAY HOLD THE LINE",
          testTag = "pick_hold_steady_button",
          bgTop = hv.bgColor,
          bgBottom = Color(0xFF141B2D),
          accent = hv.seamColor,
          buttonTextColor = hv.bgColor,
          onClick = { onSelectGame(ArcadeGame.HOLD_STEADY) },
          badge = { HoldSteadyPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 6. Drift Road
      gameItem(ArcadeGame.ROAD_RUNNER) {
        val rr = RoadRunnerPaletteId.MIDNIGHT_HIGHWAY
        ArcadeGameCard(
          title = "DRIFT ROAD",
          description = "Plant your finger on the launch pad as the road scrolls beneath you! Dodge hazards & never lift.",
          leftStat = "BEST ${stats.roadRunner.bestSurvivalSec}s · MATCHES ${stats.roadRunner.totalMatches}",
          rightStat = "P1 ${stats.roadRunner.p1Wins} · P2 ${stats.roadRunner.p2Wins} · CPU ${stats.roadRunner.cpuWins}",
          buttonLabel = "PLAY DRIFT ROAD",
          testTag = "pick_road_runner_button",
          bgTop = rr.shoulderColor,
          bgBottom = rr.roadColor,
          accent = rr.edgeStripeColor,
          buttonTextColor = rr.shoulderColor,
          onClick = { onSelectGame(ArcadeGame.ROAD_RUNNER) },
          badge = { RoadRunnerPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 7. Knockout Bots
      gameItem(ArcadeGame.ROBOT_BOXING) {
        val rb = RobotBoxingPaletteId.TOYBOX_CLASSIC
        ArcadeGameCard(
          title = "KNOCKOUT BOTS",
          description = "Rock 'Em Sock 'Em robot boxing! Weave, raise your guard, and land chin uppercuts to pop your rival's head!",
          leftStat = "KOs ${stats.robotBoxing.totalKnockouts} · MATCHES ${stats.robotBoxing.totalMatches}",
          rightStat = "P1 ${stats.robotBoxing.p1Wins} · P2 ${stats.robotBoxing.p2Wins} · CPU ${stats.robotBoxing.cpuWins}",
          buttonLabel = "FIGHT KNOCKOUT BOTS",
          testTag = "pick_robot_boxing_button",
          bgTop = rb.ringBg,
          bgBottom = Color(0xFF1F2937),
          accent = rb.p1BotColor,
          buttonTextColor = Color.White,
          onClick = { onSelectGame(ArcadeGame.ROBOT_BOXING) },
          badge = { RobotBoxingPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 8. Solitaire Race
      gameItem(ArcadeGame.SOLITAIRE_RACE) {
        val sol = SolitairePaletteId.CASINO_FELT
        ArcadeGameCard(
          title = "SOLITAIRE RACE",
          description = "Both players receive the exact same Klondike Solitaire shuffle — first to clear all 52 cards wins!",
          leftStat = "BEST ${stats.solitaire.fastestClearSec}s · MATCHES ${stats.solitaire.totalMatches}",
          rightStat = "P1 ${stats.solitaire.p1Wins} · P2 ${stats.solitaire.p2Wins} · CPU ${stats.solitaire.cpuWins}",
          buttonLabel = "PLAY SOLITAIRE RACE",
          testTag = "pick_solitaire_button",
          bgTop = sol.feltBg,
          bgBottom = sol.boardSurface,
          accent = sol.accentGold,
          buttonTextColor = sol.feltBg,
          onClick = { onSelectGame(ArcadeGame.SOLITAIRE_RACE) },
          badge = { SolitairePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 9. Sand Sieve
      gameItem(ArcadeGame.SAND_DRAIN) {
        val sand = SandDrainPaletteId.TROPIC_SANDS
        ArcadeGameCard(
          title = "SAND SIEVE",
          description = "Open color-matched bottom valves to drain the sand art grain by grain! First to empty their vessel wins.",
          leftStat = "BEST ${stats.sandDrain.fastestClearSec}s · MATCHES ${stats.sandDrain.totalMatches}",
          rightStat = "P1 ${stats.sandDrain.p1Wins} · P2 ${stats.sandDrain.p2Wins} · CPU ${stats.sandDrain.cpuWins}",
          buttonLabel = "PLAY SAND SIEVE",
          testTag = "pick_sand_drain_button",
          bgTop = sand.frameBg,
          bgBottom = sand.glassBg,
          accent = sand.p1Accent,
          buttonTextColor = sand.frameBg,
          onClick = { onSelectGame(ArcadeGame.SAND_DRAIN) },
          badge = { SandDrainPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 10. Scratch Dash
      gameItem(ArcadeGame.SCRATCH_RACE) {
        val scr = ScratchPaletteId.FOIL_VAULT
        ArcadeGameCard(
          title = "SCRATCH DASH",
          description = "Rub foil off 3×3 mystery cards to uncover matching arcade symbols — first to find a winning card wins!",
          leftStat = "CARDS ${stats.scratchRace.totalTicketsScratched} · MATCHES ${stats.scratchRace.totalMatches}",
          rightStat = "P1 ${stats.scratchRace.p1Wins} · P2 ${stats.scratchRace.p2Wins} · CPU ${stats.scratchRace.cpuWins}",
          buttonLabel = "PLAY SCRATCH DASH",
          testTag = "pick_scratch_race_button",
          bgTop = scr.bgColor,
          bgBottom = scr.cardColor,
          accent = scr.accentGold,
          buttonTextColor = scr.bgColor,
          onClick = { onSelectGame(ArcadeGame.SCRATCH_RACE) },
          badge = { ScratchPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 11. Competitive Dot Link
      gameItem(ArcadeGame.DOT_LINK) {
        val bp = BoardPaletteId.NEON_TABLE
        ArcadeGameCard(
          title = "COMPETITIVE DOT LINK",
          description = "Speed-link matching colored dots & close loops to trigger Square Bombs in a split-screen race!",
          leftStat = "BEST CHAIN ${stats.dotLink.bestChain} · MATCHES ${stats.dotLink.totalMatches}",
          rightStat = "P1 ${stats.dotLink.p1Wins} · P2 ${stats.dotLink.p2Wins} · CPU ${stats.dotLink.cpuWins}",
          buttonLabel = "PLAY DOT LINK",
          testTag = "pick_dot_link_button",
          bgTop = bp.bgColor,
          bgBottom = bp.boardColor,
          accent = bp.p1Color,
          buttonTextColor = bp.bgColor,
          onClick = { onSelectGame(ArcadeGame.DOT_LINK) },
          badge = { DotLinkPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 12. Connect Four
      gameItem(ArcadeGame.CONNECT_FOUR) {
        val bp = BoardPaletteId.ARCADE_CLASSIC
        ArcadeGameCard(
          title = "CONNECT FOUR",
          description = "Drop colored discs into the 7×6 rack — first player to align 4 in any direction takes the win.",
          leftStat = "MATCHES ${stats.connectFour.totalMatches}",
          rightStat = "P1 ${stats.connectFour.p1Wins} · P2 ${stats.connectFour.p2Wins} · CPU ${stats.connectFour.cpuWins}",
          buttonLabel = "PLAY CONNECT FOUR",
          testTag = "pick_connect_four_button",
          bgTop = bp.bgColor,
          bgBottom = bp.boardColor,
          accent = bp.p2Color,
          buttonTextColor = bp.bgColor,
          onClick = { onSelectGame(ArcadeGame.CONNECT_FOUR) },
          badge = { ConnectFourPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 13. Checkers
      gameItem(ArcadeGame.CHECKERS) {
        val bp = BoardPaletteId.WALNUT_CLUB
        ArcadeGameCard(
          title = "CHECKERS",
          description = "8×8 draughts with mandatory jumps, multi-jump chains, crowned Kings, and 3-tier CPU strategy.",
          leftStat = "MATCHES ${stats.checkers.totalMatches}",
          rightStat = "P1 ${stats.checkers.p1Wins} · P2 ${stats.checkers.p2Wins} · CPU ${stats.checkers.cpuWins}",
          buttonLabel = "PLAY CHECKERS",
          testTag = "pick_checkers_button",
          bgTop = bp.bgColor,
          bgBottom = bp.boardColor,
          accent = bp.lineColor,
          buttonTextColor = bp.bgColor,
          onClick = { onSelectGame(ArcadeGame.CHECKERS) },
          badge = { CheckersPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 14. Tic Tac Toe
      gameItem(ArcadeGame.TIC_TAC_TOE) {
        val bp = BoardPaletteId.NEON_TABLE
        ArcadeGameCard(
          title = "TIC TAC TOE",
          description = "Play Classic 3×3 or Bolt-3 Infinite where your oldest mark vanishes so every match has a winner!",
          leftStat = "MATCHES ${stats.ticTacToe.totalMatches}",
          rightStat = "P1 ${stats.ticTacToe.p1Wins} · P2 ${stats.ticTacToe.p2Wins} · CPU ${stats.ticTacToe.cpuWins}",
          buttonLabel = "PLAY TIC TAC TOE",
          testTag = "pick_tic_tac_toe_button",
          bgTop = bp.bgColor,
          bgBottom = Color(0xFF1A1030),
          accent = bp.p2Color,
          buttonTextColor = Color.White,
          onClick = { onSelectGame(ArcadeGame.TIC_TAC_TOE) },
          badge = { TicTacToePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 15. Dots & Boxes
      gameItem(ArcadeGame.DOTS_BOXES) {
        val bp = BoardPaletteId.EMERALD_LOUNGE
        ArcadeGameCard(
          title = "DOTS & BOXES",
          description = "Draw lines between dots on 3×3, 4×4, or 5×5 grids — closing a box claims it & grants a bonus turn!",
          leftStat = "MATCHES ${stats.dotsBoxes.totalMatches}",
          rightStat = "P1 ${stats.dotsBoxes.p1Wins} · P2 ${stats.dotsBoxes.p2Wins} · CPU ${stats.dotsBoxes.cpuWins}",
          buttonLabel = "PLAY DOTS & BOXES",
          testTag = "pick_dots_boxes_button",
          bgTop = bp.bgColor,
          bgBottom = bp.boardColor,
          accent = bp.lineColor,
          buttonTextColor = bp.bgColor,
          onClick = { onSelectGame(ArcadeGame.DOTS_BOXES) },
          badge = { DotsBoxesPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 16. Flick Shuffleboard
      gameItem(ArcadeGame.FLICK_SHUFFLE) {
        val fp = FlickShufflePaletteId.MAPLE_LOUNGE
        ArcadeGameCard(
          title = "FLICK SHUFFLEBOARD",
          description = "Flick weighted pucks up the maple plank into concentric bullseye rings & knock rival pucks into the gutter!",
          leftStat = "BULLSEYES ${stats.flickShuffle.bullseyesScored} · MATCHES ${stats.flickShuffle.totalMatches}",
          rightStat = "P1 ${stats.flickShuffle.p1Wins} · P2 ${stats.flickShuffle.p2Wins} · CPU ${stats.flickShuffle.cpuWins}",
          buttonLabel = "PLAY FLICK SHUFFLE",
          testTag = "pick_flick_shuffle_button",
          bgTop = fp.bgColor,
          bgBottom = fp.gutterColor,
          accent = fp.p1Color,
          buttonTextColor = fp.bgColor,
          onClick = { onSelectGame(ArcadeGame.FLICK_SHUFFLE) },
          badge = { FlickShufflePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 17. Flick Soccer
      gameItem(ArcadeGame.FLICK_SOCCER) {
        val sp = FlickSoccerPaletteId.STADIUM_TURF
        ArcadeGameCard(
          title = "FLICK SOCCER",
          description = "Tabletop disc football! Flick striker caps into the ball for angled bank passes & screaming top-corner goals.",
          leftStat = "GOALS ${stats.flickSoccer.totalGoals} · MATCHES ${stats.flickSoccer.totalMatches}",
          rightStat = "P1 ${stats.flickSoccer.p1Wins} · P2 ${stats.flickSoccer.p2Wins} · CPU ${stats.flickSoccer.cpuWins}",
          buttonLabel = "PLAY FLICK SOCCER",
          testTag = "pick_flick_soccer_button",
          bgTop = sp.bgColor,
          bgBottom = sp.turfDark,
          accent = sp.p1Color,
          buttonTextColor = sp.bgColor,
          onClick = { onSelectGame(ArcadeGame.FLICK_SOCCER) },
          badge = { FlickSoccerPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 18. Slingshot Siege
      gameItem(ArcadeGame.SLINGSHOT_SIEGE) {
        val sg = SlingshotSiegePaletteId.SUNSET_CANYON
        ArcadeGameCard(
          title = "SLINGSHOT SIEGE",
          description = "Pull back the Y-slingshot, line up the gravity arc, and smash timber towers, glass & TNT kegs!",
          leftStat = "CRUSHED ${stats.slingshotSiege.fortressesCrushed} · MATCHES ${stats.slingshotSiege.totalMatches}",
          rightStat = "P1 ${stats.slingshotSiege.p1Wins} · P2 ${stats.slingshotSiege.p2Wins} · CPU ${stats.slingshotSiege.cpuWins}",
          buttonLabel = "PLAY SLINGSHOT SIEGE",
          testTag = "pick_slingshot_siege_button",
          bgTop = sg.skyTop,
          bgBottom = sg.skyBottom,
          accent = sg.goldColor,
          buttonTextColor = sg.skyTop,
          onClick = { onSelectGame(ArcadeGame.SLINGSHOT_SIEGE) },
          badge = { SlingshotSiegePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 19. Sling Puck
      gameItem(ArcadeGame.SLING_PUCK) {
        val sl = SlingPuckPaletteId.WALNUT_STUDIO
        ArcadeGameCard(
          title = "SLING PUCK",
          description = "Fast-track elastic band duel! Stretch the yellow cord and rocket every wooden puck through the center gate.",
          leftStat = "SHOTS ${stats.slingPuck.totalShotsSlung} · MATCHES ${stats.slingPuck.totalMatches}",
          rightStat = "P1 ${stats.slingPuck.p1Wins} · P2 ${stats.slingPuck.p2Wins} · CPU ${stats.slingPuck.cpuWins}",
          buttonLabel = "PLAY SLING PUCK",
          testTag = "pick_sling_puck_button",
          bgTop = sl.frameBg,
          bgBottom = sl.dividerColor,
          accent = sl.bandColor,
          buttonTextColor = sl.frameBg,
          onClick = { onSelectGame(ArcadeGame.SLING_PUCK) },
          badge = { SlingPuckPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 20. Plumber Dash
      gameItem(ArcadeGame.PLUMBER_DASH) {
        val pb = PlumberDashPaletteId.MUSHROOM_KINGDOM
        ArcadeGameCard(
          title = "PLUMBER DASH",
          description = "Auto-runner through randomized pipes, ?-blocks & stompable foes — first to clear 3 levels wins!",
          leftStat = "CLEARS ${stats.plumberDash.totalLevelsCleared} · MATCHES ${stats.plumberDash.totalMatches}",
          rightStat = "P1 ${stats.plumberDash.p1Wins} · P2 ${stats.plumberDash.p2Wins} · CPU ${stats.plumberDash.cpuWins}",
          buttonLabel = "PLAY PLUMBER DASH",
          testTag = "pick_plumber_button",
          bgTop = pb.skyTop,
          bgBottom = pb.skyBottom,
          accent = pb.coinColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.PLUMBER_DASH) },
          badge = { PlumberDashPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 21. Red Light, Green Light
      gameItem(ArcadeGame.RED_LIGHT_GREEN_LIGHT) {
        val rl = RedLightPaletteId.ARENA_NEON
        ArcadeGameCard(
          title = "RED LIGHT, GREEN LIGHT",
          description = "Hold to sprint on Green, freeze before Red! Watch inertia or get caught by the laser Sentinel.",
          leftStat = "ZAPPED ${stats.redLight.totalRedCaught} · MATCHES ${stats.redLight.totalMatches}",
          rightStat = "P1 ${stats.redLight.p1Wins} · P2 ${stats.redLight.p2Wins} · CPU ${stats.redLight.cpuWins}",
          buttonLabel = "PLAY RED LIGHT",
          testTag = "pick_red_light_button",
          bgTop = rl.arenaBg,
          bgBottom = rl.trackBg,
          accent = rl.greenColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.RED_LIGHT_GREEN_LIGHT) },
          badge = { RedLightPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 22. Simon Blitz
      gameItem(ArcadeGame.SIMON_BLITZ) {
        val sb = SimonBlitzPaletteId.ARCADE_ORIGINAL
        ArcadeGameCard(
          title = "SIMON BLITZ",
          description = "Timed competitive memory duel! Watch the sequence and race to tap back every tone before time runs out.",
          leftStat = "CHAIN ${stats.simonBlitz.bestChain} · MATCHES ${stats.simonBlitz.totalMatches}",
          rightStat = "P1 ${stats.simonBlitz.p1Wins} · P2 ${stats.simonBlitz.p2Wins} · CPU ${stats.simonBlitz.cpuWins}",
          buttonLabel = "PLAY SIMON BLITZ",
          testTag = "pick_simon_button",
          bgTop = sb.bgColor,
          bgBottom = sb.consoleBg,
          accent = sb.padYellow,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.SIMON_BLITZ) },
          badge = { SimonBlitzPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 23. Cornhole Toss
      gameItem(ArcadeGame.CORNHOLE_TOSS) {
        val ch = CornholePaletteId.BACKYARD_TURF
        ArcadeGameCard(
          title = "CORNHOLE TOSS",
          description = "Backyard beanbag duel with Flick swipe OR Slingshot arc preview! Sink 3-pt holes & slide blockers.",
          leftStat = "CORNHOLES ${stats.cornhole.totalCornholes} · MATCHES ${stats.cornhole.totalMatches}",
          rightStat = "P1 ${stats.cornhole.p1Wins} · P2 ${stats.cornhole.p2Wins} · CPU ${stats.cornhole.cpuWins}",
          buttonLabel = "PLAY CORNHOLE TOSS",
          testTag = "pick_cornhole_button",
          bgTop = ch.turfDark,
          bgBottom = ch.turfLight,
          accent = ch.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.CORNHOLE_TOSS) },
          badge = { CornholePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 24. Cliff Gauntlet
      gameItem(ArcadeGame.GAUNTLET_MAZE) {
        val g = GauntletPaletteId.WATER_WIPEOUT
        ArcadeGameCard(
          title = "CLIFF GAUNTLET",
          description = "Steer narrow bridges & dodge swinging hammers! Step off or get hit = back to start. First or furthest wins!",
          leftStat = "RESETS ${stats.gauntlet.totalResets} · MATCHES ${stats.gauntlet.totalMatches}",
          rightStat = "P1 ${stats.gauntlet.p1Wins} · P2 ${stats.gauntlet.p2Wins} · CPU ${stats.gauntlet.cpuWins}",
          buttonLabel = "PLAY CLIFF GAUNTLET",
          testTag = "pick_gauntlet_button",
          bgTop = g.abyssBg,
          bgBottom = g.pathColor.copy(alpha = 0.45f),
          accent = g.finishColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.GAUNTLET_MAZE) },
          badge = { GauntletPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 25. Galactic Invaders
      gameItem(ArcadeGame.SPACE_INVADERS) {
        val iv = InvadersPaletteId.ARCADE_CRT
        ArcadeGameCard(
          title = "GALACTIC INVADERS",
          description = "Competitive split-sector raids & Co-Op alien wave defense! Blast Mystery UFOs & protect Earth's bunkers.",
          leftStat = "BEST ${stats.invaders.highScore} · CO-OP ${stats.invaders.coopVictories}",
          rightStat = "P1 ${stats.invaders.p1Wins} · P2 ${stats.invaders.p2Wins} · CPU ${stats.invaders.cpuWins}",
          buttonLabel = "PLAY GALACTIC INVADERS",
          testTag = "pick_invaders_button",
          bgTop = iv.spaceBg,
          bgBottom = Color(0xFF0F172A),
          accent = iv.shieldColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.SPACE_INVADERS) },
          badge = { InvadersPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 26. Snap Match
      gameItem(ArcadeGame.SNAP_MATCH) {
        val sn = SnapMatchPaletteId.ARCADE_POP
        ArcadeGameCard(
          title = "SNAP MATCH",
          description = "Lightning-fast visual reflex! Spot and tap the card matching the center emblem before your rival does.",
          leftStat = "FASTEST ${if (stats.snapMatch.fastestSnapMs > 0) "${stats.snapMatch.fastestSnapMs}ms" else "--"} · MATCHES ${stats.snapMatch.totalMatches}",
          rightStat = "P1 ${stats.snapMatch.p1Wins} · P2 ${stats.snapMatch.p2Wins} · CPU ${stats.snapMatch.cpuWins}",
          buttonLabel = "PLAY SNAP MATCH",
          testTag = "pick_snap_button",
          bgTop = sn.bgColor,
          bgBottom = sn.cardBg,
          accent = sn.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.SNAP_MATCH) },
          badge = { SnapMatchPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 27. Wooden Labyrinth
      gameItem(ArcadeGame.WOODEN_MAZE) {
        val wz = WoodenMazePaletteId.HERITAGE_BRIO
        ArcadeGameCard(
          title = "WOODEN LABYRINTH",
          description = "Twin-knob wooden tilt maze! Roll chrome marbles past pitfall holes — Competitive twin trays OR Co-Op 2-Axis teamwork!",
          leftStat = "CO-OP ${stats.woodenMaze.coopClears} · DROPS ${stats.woodenMaze.totalHoleDrops}",
          rightStat = "P1 ${stats.woodenMaze.p1Wins} · P2 ${stats.woodenMaze.p2Wins} · CPU ${stats.woodenMaze.cpuWins}",
          buttonLabel = "PLAY WOODEN LABYRINTH",
          testTag = "pick_wooden_maze_button",
          bgTop = wz.cabinetBg,
          bgBottom = wz.wallWood,
          accent = wz.goalGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.WOODEN_MAZE) },
          badge = { WoodenMazePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 28. Nitro Moto
      gameItem(ArcadeGame.MOTO_CROSS) {
        val mt = MotoCrossPaletteId.NES_STADIUM
        ArcadeGameCard(
          title = "NITRO MOTO",
          description = "Retro NES motocross with upright vertical split-screen POV! Hit ramps, land wheelies & blast over cooling strips.",
          leftStat = "BEST ${if (stats.motoCross.bestTimeTenthsSec > 0) "${stats.motoCross.bestTimeTenthsSec / 10f}s" else "--"} · RACES ${stats.motoCross.totalRaces}",
          rightStat = "P1 ${stats.motoCross.p1Wins} · P2 ${stats.motoCross.p2Wins} · CPU ${stats.motoCross.cpuWins}",
          buttonLabel = "RACE NITRO MOTO",
          testTag = "pick_moto_cross_button",
          bgTop = mt.railColor,
          bgBottom = mt.dirtDark,
          accent = mt.rampStripe,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.MOTO_CROSS) },
          badge = { MotoCrossPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 29. Pocket Kick Foosball
      gameItem(ArcadeGame.FOOS_KICK) {
        val fk = FoosKickPaletteId.CLUB_WALNUT
        ArcadeGameCard(
          title = "POCKET KICK FOOSBALL",
          description = "Contoured foosball pocket pitch! Balls always funnel into recessed holes — slam the matching Row or Column button first to blast toward goal!",
          leftStat = "KICKS WON ${stats.foosKick.totalKicksWon} · MATCHES ${stats.foosKick.totalMatches}",
          rightStat = "P1 ${stats.foosKick.p1Wins} · P2 ${stats.foosKick.p2Wins} · CPU ${stats.foosKick.cpuWins}",
          buttonLabel = "PLAY POCKET KICK",
          testTag = "pick_foos_kick_button",
          bgTop = fk.cabinetBg,
          bgBottom = fk.turfDark,
          accent = fk.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.FOOS_KICK) },
          badge = { FoosKickPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 30. Mine Sweep Duel
      gameItem(ArcadeGame.MINESWEEPER) {
        val ms = MinesweeperPaletteId.RETRO_WINDOWS
        ArcadeGameCard(
          title = "MINE SWEEP DUEL",
          description = "Competitive split-screen Minesweeper! Identical minefields & safe openings — flag, smart-chord & sweep faster than your rival.",
          leftStat = "CLEARED ${stats.minesweeper.totalBoardsCleared} · MATCHES ${stats.minesweeper.totalMatches}",
          rightStat = "P1 ${stats.minesweeper.p1Wins} · P2 ${stats.minesweeper.p2Wins} · CPU ${stats.minesweeper.cpuWins}",
          buttonLabel = "PLAY MINE SWEEP DUEL",
          testTag = "pick_minesweeper_button",
          bgTop = ms.bgColor,
          bgBottom = ms.revealedTile,
          accent = ms.flagColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.MINESWEEPER) },
          badge = { MinesweeperPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 31. High Noon Gallery
      gameItem(ArcadeGame.GALLERY_SHOOT) {
        val gl = GalleryPaletteId.CARNIVAL_MIDWAY
        ArcadeGameCard(
          title = "HIGH NOON GALLERY",
          description = "Carnival Alley & Wild West shooting gallery! Race the clock or finite ammo limit to hit ducks, bottles & 500-pt golden stars.",
          leftStat = "HIGH ${stats.gallery.highScore} PTS · MATCHES ${stats.gallery.totalMatches}",
          rightStat = "P1 ${stats.gallery.p1Wins} · P2 ${stats.gallery.p2Wins} · CPU ${stats.gallery.cpuWins}",
          buttonLabel = "PLAY HIGH NOON GALLERY",
          testTag = "pick_gallery_button",
          bgTop = gl.backdropTop,
          bgBottom = gl.backdropBot,
          accent = gl.goldColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.GALLERY_SHOOT) },
          badge = { GalleryPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 32. Zipper Blitz
      gameItem(ArcadeGame.ZIPPER_BLITZ) {
        val zp = ZipperPaletteId.DENIM_GOLD
        ArcadeGameCard(
          title = "ZIPPER BLITZ",
          description = "Identical zippers appear in the exact same order & positions on both sides — drag pull-tabs to unzip the most!",
          leftStat = "UNZIPPED ${stats.zipper.totalUnzipped} · MATCHES ${stats.zipper.totalMatches}",
          rightStat = "P1 ${stats.zipper.p1Wins} · P2 ${stats.zipper.p2Wins} · CPU ${stats.zipper.cpuWins}",
          buttonLabel = "PLAY ZIPPER BLITZ",
          testTag = "pick_zipper_button",
          bgTop = zp.fabricDark,
          bgBottom = zp.fabricLight,
          accent = zp.pullTabGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.ZIPPER_BLITZ) },
          badge = { ZipperPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 33. Fruit Slice Duel
      gameItem(ArcadeGame.FRUIT_SLICE) {
        val fs = FruitSlicePaletteId.BAMBOO_DOJO
        ArcadeGameCard(
          title = "FRUIT SLICE DUEL",
          description = "Competitive split-dojo OR shared multi-touch fruit slicing! Chain 3+ combos while dodging black bombs.",
          leftStat = "HIGH ${stats.fruitSlice.highScore} PTS · MATCHES ${stats.fruitSlice.totalMatches}",
          rightStat = "P1 ${stats.fruitSlice.p1Wins} · P2 ${stats.fruitSlice.p2Wins} · CPU ${stats.fruitSlice.cpuWins}",
          buttonLabel = "PLAY FRUIT SLICE DUEL",
          testTag = "pick_fruit_slice_button",
          bgTop = fs.woodDark,
          bgBottom = fs.woodPlank,
          accent = fs.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.FRUIT_SLICE) },
          badge = { FruitSlicePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 34. Derby Logic
      gameItem(ArcadeGame.DERBY_LOGIC) {
        val db = DerbyPaletteId.CHURCHILL_TURF
        ArcadeGameCard(
          title = "DERBY LOGIC",
          description = "Solve text-based logic puzzle clues during Study Time, lock your virtual points wager before Bet Time closes & cheer the race!",
          leftStat = "BEST ${stats.derby.bestBankroll} PTS · CARDS ${stats.derby.totalMatches}",
          rightStat = "P1 ${stats.derby.p1Wins} · P2 ${stats.derby.p2Wins} · CPU ${stats.derby.cpuWins}",
          buttonLabel = "PLAY DERBY LOGIC",
          testTag = "pick_derby_button",
          bgTop = db.turfDark,
          bgBottom = db.trackDirt,
          accent = db.goldColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.DERBY_LOGIC) },
          badge = { DerbyPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 35. Hop Rivals
      gameItem(ArcadeGame.FROGGER_DUEL) {
        val fg = FroggerPaletteId.CLASSIC_POND
        ArcadeGameCard(
          title = "HOP RIVALS",
          description = "Opposite-side competitive Frogger! Dodge traffic, surf logs across the river & claim every goal lily pad on your rival's bank first.",
          leftStat = "CROSSINGS ${stats.frogger.totalCrossings} · MATCHES ${stats.frogger.totalMatches}",
          rightStat = "P1 ${stats.frogger.p1Wins} · P2 ${stats.frogger.p2Wins} · CPU ${stats.frogger.cpuWins}",
          buttonLabel = "PLAY HOP RIVALS",
          testTag = "pick_frogger_button",
          bgTop = fg.riverBlue,
          bgBottom = fg.roadAsphalt,
          accent = fg.padGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.FROGGER_DUEL) },
          badge = { FroggerPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 36. Bistro Crew
      gameItem(ArcadeGame.BISTRO_COOP) {
        val bs = BistroPaletteId.WARM_DINER
        ArcadeGameCard(
          title = "BISTRO CREW",
          description = "Cooperative 2-chef kitchen! Chop lettuce/tomato on one deck while grilling patties & grabbing buns on the other to serve orders.",
          leftStat = "CLEARED ${stats.bistro.shiftsCleared} · SERVED ${stats.bistro.totalOrdersServed}",
          rightStat = "HIGH ${stats.bistro.highScore} PTS · SHIFTS ${stats.bistro.totalMatches}",
          buttonLabel = "COOK WITH BISTRO CREW",
          testTag = "pick_bistro_button",
          bgTop = bs.kitchenFloor,
          bgBottom = bs.counterWood,
          accent = bs.orderGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.BISTRO_COOP) },
          badge = { BistroPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 37. Harvest Partners
      gameItem(ArcadeGame.HARVEST_COOP) {
        val hv = HarvestPaletteId.SUNNY_MEADOW
        ArcadeGameCard(
          title = "HARVEST PARTNERS",
          description = "Cooperative farming quotas! Sow seeds & harvest ripe crops while watering soil, fertilizing & shooing crows together.",
          leftStat = "QUOTAS ${stats.harvest.quotasCleared} · CROPS ${stats.harvest.totalCropsHarvested}",
          rightStat = "HIGH ${stats.harvest.highScore} PTS · RUNS ${stats.harvest.totalMatches}",
          buttonLabel = "FARM HARVEST PARTNERS",
          testTag = "pick_harvest_button",
          bgTop = hv.skyBg,
          bgBottom = hv.soilDry,
          accent = hv.sunGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.HARVEST_COOP) },
          badge = { HarvestPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 38. Tile Sprint (Competitive Sliding Puzzle)
      gameItem(ArcadeGame.SLIDE_PUZZLE) {
        val sl = SlidePuzzlePaletteId.WOODEN_NOOK
        ArcadeGameCard(
          title = "TILE SPRINT",
          description = "Competitive sliding puzzle duel! Identical 3×3 or 4×4 scrambles — tap or swipe entire rows & columns into order first.",
          leftStat = "SOLVED ${stats.slidePuzzle.totalPuzzlesSolved} · MATCHES ${stats.slidePuzzle.totalMatches}",
          rightStat = "P1 ${stats.slidePuzzle.p1Wins} · P2 ${stats.slidePuzzle.p2Wins} · CPU ${stats.slidePuzzle.cpuWins}",
          buttonLabel = "PLAY TILE SPRINT",
          testTag = "pick_slide_puzzle_button",
          bgTop = sl.bgColor,
          bgBottom = sl.frameColor,
          accent = sl.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.SLIDE_PUZZLE) },
          badge = { SlidePuzzlePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 39. Pixel Palette (Competitive & Co-Op Color By Number)
      gameItem(ArcadeGame.COLOR_BY_NUMBER) {
        val cn = ColorNumberPaletteId.STUDIO_CANVAS
        ArcadeGameCard(
          title = "PIXEL PALETTE",
          description = "Competitive & co-op Color By Number! Race on identical 10×10 pixel canvases or team up on one shared studio mural.",
          leftStat = "CELLS ${stats.colorNumber.totalCellsPainted} · CO-OP ${stats.colorNumber.coOpClears}",
          rightStat = "P1 ${stats.colorNumber.p1Wins} · P2 ${stats.colorNumber.p2Wins} · CPU ${stats.colorNumber.cpuWins}",
          buttonLabel = "PAINT PIXEL PALETTE",
          testTag = "pick_color_number_button",
          bgTop = cn.bgTop,
          bgBottom = cn.bgBot,
          accent = cn.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.COLOR_BY_NUMBER) },
          badge = { ColorNumberPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 40. Prism Mirrors (Competitive Mirror-Laser Puzzle)
      gameItem(ArcadeGame.MIRROR_LASER) {
        val mr = MirrorLaserPaletteId.NEON_OPTICS
        ArcadeGameCard(
          title = "PRISM MIRRORS",
          description = "Competitive optical laser puzzle! Rotate 45° mirrors across identical 5×5 or 6×6 grids to bounce the beam into the goal crystal first.",
          leftStat = "BEAMS ${stats.mirrorLaser.totalBeamsSolved} · MATCHES ${stats.mirrorLaser.totalMatches}",
          rightStat = "P1 ${stats.mirrorLaser.p1Wins} · P2 ${stats.mirrorLaser.p2Wins} · CPU ${stats.mirrorLaser.cpuWins}",
          buttonLabel = "PLAY PRISM MIRRORS",
          testTag = "pick_mirror_laser_button",
          bgTop = mr.bgTop,
          bgBottom = mr.bgBot,
          accent = mr.p1Beam,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.MIRROR_LASER) },
          badge = { MirrorLaserPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 41. Putt Rivals (Mini Golf)
      gameItem(ArcadeGame.MINI_GOLF) {
        val mg = MiniGolfPaletteId.AUGUSTA_GARDEN
        ArcadeGameCard(
          title = "PUTT RIVALS GOLF",
          description = "Competitive slingshot Mini Golf across 9 obstacle holes! Switch anytime between Pass & Play or 180° Rotate-to-Face turns.",
          leftStat = "ACES ${stats.miniGolf.holesInOne} · ROUNDS ${stats.miniGolf.totalMatches}",
          rightStat = "P1 ${stats.miniGolf.p1Wins} · P2 ${stats.miniGolf.p2Wins} · CPU ${stats.miniGolf.cpuWins}",
          buttonLabel = "TEE OFF PUTT RIVALS",
          testTag = "pick_mini_golf_button",
          bgTop = mg.roughBg,
          bgBottom = mg.fairwayGreen,
          accent = mg.flagGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.MINI_GOLF) },
          badge = { MiniGolfPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 42. Strike Duel (Bowling)
      gameItem(ArcadeGame.BOWLING) {
        val bw = BowlingPaletteId.COSMIC_LANES
        ArcadeGameCard(
          title = "STRIKE DUEL BOWLING",
          description = "Full-screen 10-pin bowling that flips 180° to face each player on their turn! Swipe-up or slingshot hook throws & Bumper Rails.",
          leftStat = "HIGH ${stats.bowling.highScore} · STRIKES ${stats.bowling.totalStrikes}",
          rightStat = "P1 ${stats.bowling.p1Wins} · P2 ${stats.bowling.p2Wins} · CPU ${stats.bowling.cpuWins}",
          buttonLabel = "BOWL STRIKE DUEL",
          testTag = "pick_bowling_button",
          bgTop = bw.venueBg,
          bgBottom = bw.laneWood,
          accent = bw.strikeGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.BOWLING) },
          badge = { BowlingPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 43. Flip Memory
      gameItem(ArcadeGame.MEMORY_MATCH) {
        val mm = MemoryPaletteId.STORYBOOK_WOOD
        ArcadeGameCard(
          title = "FLIP MEMORY",
          description = "Memory match scaling from Kids 3×2 icons up to Master 4×6 adult grids with rapid flashes & lookalike twin symbols!",
          leftStat = "PAIRS ${stats.memoryMatch.totalPairsFound} · MATCHES ${stats.memoryMatch.totalMatches}",
          rightStat = "P1 ${stats.memoryMatch.p1Wins} · P2 ${stats.memoryMatch.p2Wins} · CPU ${stats.memoryMatch.cpuWins}",
          buttonLabel = "PLAY FLIP MEMORY",
          testTag = "pick_memory_match_button",
          bgTop = mm.bgTop,
          bgBottom = mm.bgBot,
          accent = mm.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.MEMORY_MATCH) },
          badge = { MemoryMatchPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 44. King's Vanguard (Co-op Auto-Attack Horde Defense)
      gameItem(ArcadeGame.KING_GUARD) {
        val kg = KingGuardPaletteId.ROYAL_CITADEL
        ArcadeGameCard(
          title = "KING'S VANGUARD",
          description = "Co-op auto-attack horde defense! Shield the King in his central keep and pick 1 of 3 mighty upgrades at every kill milestone.",
          leftStat = "BEST WAVE ${stats.kingGuard.bestWave} · KILLS ${stats.kingGuard.totalKills}",
          rightStat = "VICTORIES ${stats.kingGuard.victories} / ${stats.kingGuard.totalRuns}",
          buttonLabel = "DEFEND THE KING",
          testTag = "pick_king_guard_button",
          bgTop = kg.courtyardBg,
          bgBottom = kg.wallStone,
          accent = kg.kingGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.KING_GUARD) },
          badge = { KingGuardPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 45. 5-Card Monty (Last One Standing)
      gameItem(ArcadeGame.FIVE_CARD_MONTY) {
        val mt = MontyPaletteId.EMERALD_PARLOR
        ArcadeGameCard(
          title = "5-CARD MONTY",
          description = "High-stakes sleight-of-hand survival! Track the Royal Queen Shield & Skull Traps through rapid swaps — last player standing wins!",
          leftStat = "ELIMS ${stats.fiveCardMonty.totalEliminations} · MATCHES ${stats.fiveCardMonty.totalMatches}",
          rightStat = "P1 ${stats.fiveCardMonty.p1Wins} · P2 ${stats.fiveCardMonty.p2Wins} · CPU ${stats.fiveCardMonty.cpuWins}",
          buttonLabel = "PLAY 5-CARD MONTY",
          testTag = "pick_five_card_monty_button",
          bgTop = mt.feltTop,
          bgBottom = mt.feltBot,
          accent = mt.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.FIVE_CARD_MONTY) },
          badge = { FiveCardMontyPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 46. Boss Barrage (Competitive Boss Projectile Dodge)
      gameItem(ArcadeGame.BOSS_BARRAGE) {
        val bb = BossBarragePaletteId.CYBER_CITADEL
        ArcadeGameCard(
          title = "BOSS BARRAGE",
          description = "Move left & right to dodge plasma fans, bouncing meteors & orbital lasers in a competitive boss fight — last fighter standing wins!",
          leftStat = "BEST ${stats.bossBarrage.bestSurvivalSec}s · FIGHTS ${stats.bossBarrage.totalMatches}",
          rightStat = "P1 ${stats.bossBarrage.p1Wins} · P2 ${stats.bossBarrage.p2Wins} · CPU ${stats.bossBarrage.cpuWins}",
          buttonLabel = "PLAY BOSS BARRAGE",
          testTag = "pick_boss_barrage_button",
          bgTop = bb.arenaTop,
          bgBottom = bb.arenaBot,
          accent = bb.bossCore,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.BOSS_BARRAGE) },
          badge = { BossBarragePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 47. Trapfloor Run (Random Floor Drop Survival)
      gameItem(ArcadeGame.FLOOR_DROP) {
        val fd = FloorDropPaletteId.TEMPLE_LAVA
        ArcadeGameCard(
          title = "TRAPFLOOR RUN",
          description = "Random stone floor tiles crack and drop into the abyss! Keep running to safe tiles and grab stars — last survivor wins!",
          leftStat = "BEST ${stats.floorDrop.bestSurvivalSec}s · RUNS ${stats.floorDrop.totalMatches}",
          rightStat = "P1 ${stats.floorDrop.p1Wins} · P2 ${stats.floorDrop.p2Wins} · CPU ${stats.floorDrop.cpuWins}",
          buttonLabel = "PLAY TRAPFLOOR RUN",
          testTag = "pick_floor_drop_button",
          bgTop = fd.abyssTop,
          bgBottom = fd.abyssBot,
          accent = fd.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.FLOOR_DROP) },
          badge = { FloorDropPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 48. Fret Shredder (Guitar Hero Rhythm Duel)
      gameItem(ArcadeGame.GUITAR_DUEL) {
        val gd = GuitarDuelPaletteId.ARENA_STAGE
        ArcadeGameCard(
          title = "FRET SHREDDER",
          description = "4-lane Guitar Hero rhythm duel! Strike scrolling notes & hold sustains across 3 rock tracks for 4x streak multipliers!",
          leftStat = "HIGH ${stats.guitarDuel.highScore} · STREAK ${stats.guitarDuel.bestStreak}",
          rightStat = "P1 ${stats.guitarDuel.p1Wins} · P2 ${stats.guitarDuel.p2Wins} · CPU ${stats.guitarDuel.cpuWins}",
          buttonLabel = "PLAY FRET SHREDDER",
          testTag = "pick_guitar_duel_button",
          bgTop = gd.stageTop,
          bgBottom = gd.stageBot,
          accent = gd.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.GUITAR_DUEL) },
          badge = { GuitarDuelPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 49. Crowd Rush 3D (3D Auto-Run Gate Multiplier & Boss Clash)
      gameItem(ArcadeGame.GATE_RUSH_3D) {
        val gr = GateRushPaletteId.SKY_CITADEL
        ArcadeGameCard(
          title = "CROWD RUSH 3D",
          description = "3D auto-runner through ×2 & ÷2 math gates to grow your stick & minion squad, then battle the Boss Titan — last one standing wins!",
          leftStat = "PEAK ×${stats.gateRush.bestArmyCount} · RUNS ${stats.gateRush.totalMatches}",
          rightStat = "P1 ${stats.gateRush.p1Wins} · P2 ${stats.gateRush.p2Wins} · CPU ${stats.gateRush.cpuWins}",
          buttonLabel = "PLAY CROWD RUSH 3D",
          testTag = "pick_gate_rush_3d_button",
          bgTop = gr.skyTop,
          bgBottom = gr.skyHorizon,
          accent = gr.stickGateColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.GATE_RUSH_3D) },
          badge = { GateRush3DPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 50. Rope Rivals (Competitive Jump Rope Duel)
      gameItem(ArcadeGame.JUMP_ROPE) {
        val jr = JumpRopePaletteId.SCHOOLYARD_BLACKTOP
        ArcadeGameCard(
          title = "ROPE RIVALS",
          description = "Competitive jump rope duel! Time leaps over spinning ropes, survive Double-Dutch speed surges & spin reversals — last jumper standing wins!",
          leftStat = "BEST STREAK ${stats.jumpRope.bestStreak} · DUELS ${stats.jumpRope.totalMatches}",
          rightStat = "P1 ${stats.jumpRope.p1Wins} · P2 ${stats.jumpRope.p2Wins} · CPU ${stats.jumpRope.cpuWins}",
          buttonLabel = "PLAY ROPE RIVALS",
          testTag = "pick_jump_rope_button",
          bgTop = jr.bgTop,
          bgBottom = jr.bgBot,
          accent = jr.ropeColor,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.JUMP_ROPE) },
          badge = { JumpRopePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 51. Easter Egg Hunt (Shared Screen Hidden Egg Proximity Hunt)
      gameItem(ArcadeGame.EGG_HUNT) {
        val eh = EggHuntPaletteId.SPRING_MEADOW
        ArcadeGameCard(
          title = "EASTER EGG HUNT",
          description = "Shared-screen Easter egg hunt! Eggs stay hidden until you get close — follow hot/cold proximity icons & collect the most before time runs out!",
          leftStat = "BEST ${stats.eggHunt.bestSingleMatchEggs} · EGGS ${stats.eggHunt.totalEggsCollected}",
          rightStat = "P1 ${stats.eggHunt.p1Wins} · P2 ${stats.eggHunt.p2Wins} · CPU ${stats.eggHunt.cpuWins}",
          buttonLabel = "PLAY EGG HUNT",
          testTag = "pick_egg_hunt_button",
          bgTop = eh.bgTop,
          bgBottom = eh.bgBot,
          accent = eh.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.EGG_HUNT) },
          badge = { EggHuntPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 52. Boardwalk Skeeball
      gameItem(ArcadeGame.SKEEBALL) {
        val sk = SkeeballPaletteId.BOARDWALK_CLASSIC
        ArcadeGameCard(
          title = "BOARDWALK SKEEBALL",
          description = "Competitive boardwalk skeeball! Flick balls up the wooden ramp into 10–50pt rings & twin 100-pt corner jackpots in 180° Flip or Split-Lane Race.",
          leftStat = "HIGH ${stats.skeeball.highScore} · 100s ${stats.skeeball.totalHundredPockets}",
          rightStat = "P1 ${stats.skeeball.p1Wins} · P2 ${stats.skeeball.p2Wins} · CPU ${stats.skeeball.cpuWins}",
          buttonLabel = "PLAY SKEEBALL",
          testTag = "pick_skeeball_button",
          bgTop = sk.venueBg,
          bgBottom = sk.targetBoard,
          accent = sk.jackpotGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.SKEEBALL) },
          badge = { SkeeballPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 53. Turf Mowers (Competitive & Co-Op Yard Blitz)
      gameItem(ArcadeGame.LAWN_MOWER) {
        val lm = LawnMowerPaletteId.SUNNY_SUBURB
        ArcadeGameCard(
          title = "TURF MOWERS",
          description = "Competitive Turf War where the most grass mowed wins, PLUS a Co-Op Yard Blitz mode to clear the whole lawn before time expires!",
          leftStat = "BEST ${stats.lawnMower.bestCoveragePct}% · CO-OP ${stats.lawnMower.coopClears}",
          rightStat = "P1 ${stats.lawnMower.p1Wins} · P2 ${stats.lawnMower.p2Wins} · CPU ${stats.lawnMower.cpuWins}",
          buttonLabel = "PLAY TURF MOWERS",
          testTag = "pick_lawn_mower_button",
          bgTop = lm.bgColor,
          bgBottom = lm.tallGrass,
          accent = lm.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.LAWN_MOWER) },
          badge = { LawnMowerPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 54. Classic Chess
      gameItem(ArcadeGame.CHESS) {
        val ch = ChessPaletteId.TOURNAMENT_WALNUT
        ArcadeGameCard(
          title = "CLASSIC CHESS",
          description = "Full 8×8 tournament chess with castling, en passant, pawn promotion, live chess clocks, 180° turn flip option & 10-level AI engine.",
          leftStat = "MATES ${stats.chess.checkmates} · DRAWS ${stats.chess.draws}",
          rightStat = "W ${stats.chess.p1Wins} · B ${stats.chess.p2Wins} · CPU ${stats.chess.cpuWins}",
          buttonLabel = "PLAY CLASSIC CHESS",
          testTag = "pick_chess_button",
          bgTop = ch.venueBg,
          bgBottom = ch.frameWood,
          accent = ch.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.CHESS) },
          badge = { ChessPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 55. Flap Rivals
      gameItem(ArcadeGame.FLAPPY_DUEL) {
        val fl = FlappyPaletteId.SUNLIT_MEADOW
        ArcadeGameCard(
          title = "FLAP RIVALS",
          description = "Competitive twin-sky flappy duel PLUS Co-Op Gates where birds weave through P1-Only, P2-Only, Split Dual & Shared Both pipe gaps!",
          leftStat = "CO-OP CLEARS ${stats.flappy.coopClears} · BEST ${stats.flappy.highScore}",
          rightStat = "P1 ${stats.flappy.p1Wins} · P2 ${stats.flappy.p2Wins} · CPU ${stats.flappy.cpuWins}",
          buttonLabel = "PLAY FLAP RIVALS",
          testTag = "pick_flappy_duel_button",
          bgTop = fl.skyTop,
          bgBottom = fl.pipeBorder,
          accent = fl.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.FLAPPY_DUEL) },
          badge = { FlappyPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 56. Craft Bench Duel
      gameItem(ArcadeGame.CRAFT_BENCH) {
        val cr = CraftPaletteId.OAK_WORKSHOP
        val fastText = if (stats.craftBench.fastestWinSec > 0) "${stats.craftBench.fastestWinSec}s" else "--"
        ArcadeGameCard(
          title = "CRAFT BENCH DUEL",
          description = "Competitive 3×3 voxel crafting bench race! Drag & drop materials into the right slots, hit CRAFT!, and fulfill every item order first.",
          leftStat = "CRAFTED ${stats.craftBench.totalItemsCrafted} · BEST $fastText",
          rightStat = "P1 ${stats.craftBench.p1Wins} · P2 ${stats.craftBench.p2Wins} · CPU ${stats.craftBench.cpuWins}",
          buttonLabel = "PLAY CRAFT BENCH DUEL",
          testTag = "pick_craft_bench_button",
          bgTop = cr.benchWood,
          bgBottom = cr.bgBot,
          accent = cr.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.CRAFT_BENCH) },
          badge = { CraftBenchPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 57. Arcade Hoops
      gameItem(ArcadeGame.ARCADE_HOOPS) {
        val hp = HoopsPaletteId.BOARDWALK_NEON
        ArcadeGameCard(
          title = "ARCADE HOOPS",
          description = "Pop-a-shot basketball duel! Time the back-and-forth aiming arrow, hit LAUNCH BALL for swishes, 2× Gold Money Balls & Clutch sliding hoops!",
          leftStat = "HIGH ${stats.arcadeHoops.highScore} · SWISH ${stats.arcadeHoops.totalSwishes}",
          rightStat = "P1 ${stats.arcadeHoops.p1Wins} · P2 ${stats.arcadeHoops.p2Wins} · CPU ${stats.arcadeHoops.cpuWins}",
          buttonLabel = "PLAY ARCADE HOOPS",
          testTag = "pick_arcade_hoops_button",
          bgTop = hp.bgTop,
          bgBottom = hp.bgBot,
          accent = hp.ledAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.ARCADE_HOOPS) },
          badge = { ArcadeHoopsPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 58. Coin Pusher 3D
      gameItem(ArcadeGame.COIN_PUSHER) {
        val cp = CoinPusherPaletteId.BOARDWALK_GOLD
        ArcadeGameCard(
          title = "COIN PUSHER 3D",
          description = "3D competitive coin pusher! Drop coins onto the moving shelf to topple tall 3D Coin Towers, complete Foil Card Sets & trigger Mega Coins & Coin Showers!",
          leftStat = "TOWERS ${stats.coinPusher.towersToppled} · SETS ${stats.coinPusher.cardSetsCompleted}",
          rightStat = "P1 ${stats.coinPusher.p1Wins} · P2 ${stats.coinPusher.p2Wins} · CPU ${stats.coinPusher.cpuWins}",
          buttonLabel = "PLAY COIN PUSHER 3D",
          testTag = "pick_coin_pusher_button",
          bgTop = cp.cabinetTop,
          bgBottom = cp.deckSurface,
          accent = cp.coinGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.COIN_PUSHER) },
          badge = { CoinPusherPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 59. Whack Rivals
      gameItem(ArcadeGame.WHACK_A_MOLE) {
        val wm = WhackPaletteId.CARNIVAL_MEADOW
        ArcadeGameCard(
          title = "WHACK RIVALS",
          description = "Competitive twin 3×3 Whack-a-Mole duel PLUS a 12-hole Co-Op Team Blitz with Boss Moles, Golden Moles, Helmet Moles & Bomb Critters!",
          leftStat = "CO-OP ${stats.whackMole.coopClears} · HIGH ${stats.whackMole.highScore}",
          rightStat = "P1 ${stats.whackMole.p1Wins} · P2 ${stats.whackMole.p2Wins} · CPU ${stats.whackMole.cpuWins}",
          buttonLabel = "PLAY WHACK RIVALS",
          testTag = "pick_whack_mole_button",
          bgTop = wm.turfTop,
          bgBottom = wm.bgBot,
          accent = wm.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.WHACK_A_MOLE) },
          badge = { WhackMolePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 60. Hangman Duel
      gameItem(ArcadeGame.HANGMAN) {
        val hm = HangmanPaletteId.CHALKBOARD_CLASSIC
        ArcadeGameCard(
          title = "HANGMAN DUEL",
          description = "Classic Hangman! Let a non-playing Host type a secret custom category & word with privacy handoff, or play CPU's 50-word lists across 6 categories in 1P, 2P Versus, or 2P Co-Op!",
          leftStat = "SOLVED ${stats.hangman.wordsSolved} · STREAK ${stats.hangman.bestStreak}",
          rightStat = "HOST ${stats.hangman.hostGamesPlayed} · P1 ${stats.hangman.p1Wins} · P2 ${stats.hangman.p2Wins}",
          buttonLabel = "PLAY HANGMAN DUEL",
          testTag = "pick_hangman_button",
          bgTop = hm.boardSurface,
          bgBottom = hm.bgBottom,
          accent = hm.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.HANGMAN) },
          badge = { HangmanPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 61. Fortune Wheel (Wheel of Fortune)
      gameItem(ArcadeGame.WHEEL_OF_FORTUNE) {
        val wf = WheelPaletteId.PRIMETIME_GOLD
        ArcadeGameCard(
          title = "FORTUNE WHEEL",
          description = "Wheel of Fortune TV puzzle show! Spin the 24-wedge wheel, guess consonants for cash, buy vowels ($250), dodge Bankrupt & solve the glowing 4-row board in 1P vs CPU or 2P Local!",
          leftStat = "BEST $${stats.wheelFortune.highestBank} · SOLVED ${stats.wheelFortune.puzzlesSolved}",
          rightStat = "P1 ${stats.wheelFortune.p1Wins} · P2 ${stats.wheelFortune.p2Wins} · CPU ${stats.wheelFortune.cpuWins}",
          buttonLabel = "PLAY FORTUNE WHEEL",
          testTag = "pick_wheel_fortune_button",
          bgTop = wf.stageSurface,
          bgBottom = wf.bgBottom,
          accent = wf.accentGold,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.WHEEL_OF_FORTUNE) },
          badge = { WheelFortunePreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 62. Asteroid Rush
      gameItem(ArcadeGame.ASTEROIDS) {
        val ast = AsteroidsPaletteId.VECTOR_NEON
        ArcadeGameCard(
          title = "ASTEROID RUSH",
          description = "Two-player shared-screen Asteroids! Team up in Co-Op High Score with shared lives, or race to the target score first where every death subtracts points from your total!",
          leftStat = "CO-OP ${stats.asteroids.coopHighScore} · WAVE ${stats.asteroids.bestWave}",
          rightStat = "P1 ${stats.asteroids.p1Wins} · P2 ${stats.asteroids.p2Wins} · CPU ${stats.asteroids.cpuWins}",
          buttonLabel = "PLAY ASTEROID RUSH",
          testTag = "pick_asteroids_button",
          bgTop = ast.hudSurface,
          bgBottom = ast.spaceTop,
          accent = ast.p1Color,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.ASTEROIDS) },
          badge = { AsteroidsPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 63. Balloon Bow
      gameItem(ArcadeGame.BALLOON_ARCHERY) {
        val bp = BalloonPaletteId.CARNIVAL_FAIR
        ArcadeGameCard(
          title = "BALLOON BOW",
          description = "Draw your recurve bow on the side as 6 colored balloon tiers float up & out of the screen! Play Split-Screen 2P, Turn-Based, or Solo — highscore wins!",
          leftStat = "HIGH ${stats.balloonArchery.highScore} · POPPED ${stats.balloonArchery.totalPopped}",
          rightStat = "P1 ${stats.balloonArchery.p1Wins} · P2 ${stats.balloonArchery.p2Wins} · CPU ${stats.balloonArchery.cpuWins}",
          buttonLabel = "PLAY BALLOON BOW",
          testTag = "pick_balloon_archery_button",
          bgTop = bp.skyTop,
          bgBottom = bp.hudSurface,
          accent = bp.goldAccent,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.BALLOON_ARCHERY) },
          badge = { BalloonBowPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 64. Neon Pong
      gameItem(ArcadeGame.PONG) {
        val pp = PongPaletteId.CYBER_ARENA
        ArcadeGameCard(
          title = "NEON PONG",
          description = "120Hz Neon Pong with real curve spin, Arcade Power-Ups (Wide Paddle, Hyper Smash, Multi-Ball & Shield), 2P Simultaneous Tabletop Duel, 1P vs AI & Endless Rally!",
          leftStat = "HIGH ${stats.pong.highScore} · RALLY ${stats.pong.longestRally}",
          rightStat = "P1 ${stats.pong.p1Wins} · P2 ${stats.pong.p2Wins} · CPU ${stats.pong.cpuWins}",
          buttonLabel = "PLAY NEON PONG",
          testTag = "pick_pong_button",
          bgTop = pp.hudSurface,
          bgBottom = pp.arenaTop,
          accent = pp.p1Color,
          buttonTextColor = Color.Black,
          onClick = { onSelectGame(ArcadeGame.PONG) },
          badge = { PongPreviewBadge(Modifier.size(80.dp)) },
        )
      }

      // 65–79. Arcade Suite Expansion Pack
      val suiteCards =
        listOf(
          Triple(ArcadeGame.BRICK_BREAKER, Color(0xFF38BDF8), Color(0xFFF43F5E)),
          Triple(ArcadeGame.LIGHT_CYCLES, Color(0xFF22D3EE), Color(0xFFF97316)),
          Triple(ArcadeGame.AIR_HOCKEY, Color(0xFF38BDF8), Color(0xFFF43F5E)),
          Triple(ArcadeGame.PINBALL, Color(0xFFFACC15), Color(0xFFA855F7)),
          Triple(ArcadeGame.MAZE_CHOMP, Color(0xFFFACC15), Color(0xFF38BDF8)),
          Triple(ArcadeGame.SLOT_CAR, Color(0xFFF97316), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BUMPER_ARENA, Color(0xFFEF4444), Color(0xFF38BDF8)),
          Triple(ArcadeGame.HILL_CLIMB, Color(0xFF34D399), Color(0xFFFACC15)),
          Triple(ArcadeGame.BATTLESHIP, Color(0xFF34D399), Color(0xFF38BDF8)),
          Triple(ArcadeGame.DICE_ROYALE, Color(0xFFFACC15), Color(0xFFEC4899)),
          Triple(ArcadeGame.REVERSI, Color(0xFF10B981), Color(0xFFF8FAFC)),
          Triple(ArcadeGame.WORD_BLITZ, Color(0xFFA855F7), Color(0xFF38BDF8)),
          Triple(ArcadeGame.TOWER_STACK, Color(0xFFFACC15), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BUZZER_TRIVIA, Color(0xFFF472B6), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BOMB_SQUAD, Color(0xFFEF4444), Color(0xFFFACC15)),
          Triple(ArcadeGame.SNAKE_ARENA, Color(0xFF22C55E), Color(0xFFF97316)),
          Triple(ArcadeGame.MISSILE_COMMAND, Color(0xFF38BDF8), Color(0xFFF97316)),
          Triple(ArcadeGame.CENTIPEDE, Color(0xFF4ADE80), Color(0xFFEC4899)),
          Triple(ArcadeGame.DRIFT_GP, Color(0xFF38BDF8), Color(0xFFF43F5E)),
          Triple(ArcadeGame.SUBMARINE_RUN, Color(0xFF06B6D4), Color(0xFFFACC15)),
          Triple(ArcadeGame.BILLIARDS, Color(0xFF34D399), Color(0xFFFACC15)),
          Triple(ArcadeGame.DARTS_501, Color(0xFFEF4444), Color(0xFF22C55E)),
          Triple(ArcadeGame.SUMO_PUSH, Color(0xFFF59E0B), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BLACKJACK, Color(0xFF10B981), Color(0xFFFACC15)),
          Triple(ArcadeGame.MANCALA, Color(0xFFF59E0B), Color(0xFF38BDF8)),
          Triple(ArcadeGame.WILD_STACK, Color(0xFFFACC15), Color(0xFFEF4444)),
          Triple(ArcadeGame.MERGE_2048, Color(0xFFFACC15), Color(0xFF38BDF8)),
          Triple(ArcadeGame.SUDOKU_BLITZ, Color(0xFF38BDF8), Color(0xFFA855F7)),
          Triple(ArcadeGame.PIPE_FLOW, Color(0xFF06B6D4), Color(0xFF34D399)),
          Triple(ArcadeGame.TUG_OF_WAR, Color(0xFF22D3EE), Color(0xFFF472B6)),
          Triple(ArcadeGame.CANOE_RAPIDS, Color(0xFF38BDF8), Color(0xFFFACC15)),
          Triple(ArcadeGame.ROBOT_WALK, Color(0xFF4ADE80), Color(0xFFF472B6)),
          Triple(ArcadeGame.PARACHUTE_CATCH, Color(0xFFEC4899), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BALLOON_KEEPY, Color(0xFFF43F5E), Color(0xFF38BDF8)),
          Triple(ArcadeGame.COASTER_BALANCE, Color(0xFFFACC15), Color(0xFFEF4444)),
          Triple(ArcadeGame.ICE_CREAM_STACK, Color(0xFFF472B6), Color(0xFF4ADE80)),
          Triple(ArcadeGame.FIREWORKS_FINALE, Color(0xFFFACC15), Color(0xFFF472B6)),
          Triple(ArcadeGame.SNACK_TOSS, Color(0xFFF97316), Color(0xFF38BDF8)),
          Triple(ArcadeGame.GHOST_FLASHLIGHT, Color(0xFFFDE047), Color(0xFFA855F7)),
          Triple(ArcadeGame.TRAIN_BRIDGE, Color(0xFF38BDF8), Color(0xFFEF4444)),
          Triple(ArcadeGame.TANDEM_SUB, Color(0xFFFACC15), Color(0xFF38BDF8)),
          Triple(ArcadeGame.PARADE_BAND, Color(0xFFFACC15), Color(0xFFA855F7)),
          Triple(ArcadeGame.BLIND_MAZE_GUIDE, Color(0xFF4ADE80), Color(0xFFFACC15)),
          Triple(ArcadeGame.SAFE_CRACKER, Color(0xFFFACC15), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BUBBLE_CARRIER, Color(0xFF38BDF8), Color(0xFFF472B6)),
          Triple(ArcadeGame.METAL_DETECTOR, Color(0xFFF59E0B), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BOOK_SQUIRM, Color(0xFFFACC15), Color(0xFFF472B6)),
          Triple(ArcadeGame.HEX_HEAT, Color(0xFFFACC15), Color(0xFFEF4444)),
          Triple(ArcadeGame.FLAG_FAKEOUT, Color(0xFF38BDF8), Color(0xFFEF4444)),
          Triple(ArcadeGame.SPRINT_MASH, Color(0xFFF43F5E), Color(0xFFFACC15)),
          Triple(ArcadeGame.CRITTER_COUNT, Color(0xFFFACC15), Color(0xFF38BDF8)),
          Triple(ArcadeGame.FACE_MIRROR, Color(0xFFF472B6), Color(0xFFFACC15)),
          Triple(ArcadeGame.MICRO_BLITZ, Color(0xFFFACC15), Color(0xFFF43F5E)),
        )
      suiteCards.forEach { (suiteGame, accentCol, secondaryCol) ->
        gameItem(suiteGame) {
          val entry = HubCatalog.entries[suiteGame]!!
          val st = com.example.suite.SuiteStatsStore.statsOf(suiteGame)
          val metric = if (suiteGame == ArcadeGame.HILL_CLIMB) "BEST ${st.highScore}m" else "HIGH ${st.highScore}"
          ArcadeGameCard(
            title = entry.title,
            description = entry.description,
            leftStat = "$metric · ${st.totalMatches} PLAYS",
            rightStat = "P1 ${st.p1Wins} · P2 ${st.p2Wins} · CPU ${st.cpuWins}",
            buttonLabel = "PLAY ${entry.title}",
            testTag = "pick_${suiteGame.name.lowercase()}_button",
            bgTop = Color(0xFF0F172A),
            bgBottom = accentCol.copy(alpha = 0.24f),
            accent = accentCol,
            buttonTextColor = Color.Black,
            onClick = { onSelectGame(suiteGame) },
            badge = {
              SuitePreviewBadge(
                game = suiteGame,
                accent = accentCol,
                secondary = secondaryCol,
                modifier = Modifier.size(80.dp),
              )
            },
          )
        }
      }
    }

    if (showSpinWheel) {
      SpinWheelDialog(
        onDismiss = { showSpinWheel = false },
        onLaunchGame = onSelectGame,
      )
    }

    if (showQueueSheet) {
      QueueChallengeDialog(
        onDismiss = { showQueueSheet = false },
        onLaunchGame = onSelectGame,
      )
    }

    if (showStickers) {
      StickerBookDialog(onDismiss = { showStickers = false })
    }

    if (showCrewSettings) {
      CrewSettingsDialog(onDismiss = { showCrewSettings = false })
    }

    if (showHallOfFame) {
      AllGamesLeaderboardDialog(
        careerProvider = { g -> careerSummaryFor(g, stats) },
        onOpenGameBoard = { g ->
          showHallOfFame = false
          activeLeaderboardGameName = g.name
        },
        onPlayGame = onSelectGame,
        onDismiss = { showHallOfFame = false },
      )
    }

    activeLeaderboardGame?.let { g ->
      GameLeaderboardDialog(
        game = g,
        career = careerSummaryFor(g, stats),
        onPlayGame = { onSelectGame(g) },
        onDismiss = { activeLeaderboardGameName = null },
      )
    }
    }
  }
}

private val LocalHubCardGame = staticCompositionLocalOf<ArcadeGame?> { null }
private val LocalHubCompact = staticCompositionLocalOf { false }
private val LocalHubOpenLeaderboard = staticCompositionLocalOf<(ArcadeGame) -> Unit> { {} }

@Composable
private fun ArcadeGameCard(
  title: String,
  description: String,
  leftStat: String,
  rightStat: String,
  buttonLabel: String,
  testTag: String,
  bgTop: Color,
  bgBottom: Color,
  accent: Color,
  buttonTextColor: Color,
  onClick: () -> Unit,
  badge: @Composable () -> Unit,
) {
  val game = LocalHubCardGame.current
  val compact = LocalHubCompact.current
  val onOpenLeaderboard = LocalHubOpenLeaderboard.current
  val isFavorite = game != null && game in HubPreferences.favorites
  val topLeader = game?.let { LeaderboardStore.topEntry(it) }
  val category = game?.let { HubCatalog.entries[it]?.category }
  val shape = RoundedCornerShape(if (compact) 20.dp else 24.dp)
  val pbr = rememberPbrMaterials()
  val studioRes =
    remember(game, category) {
      if (game != null) com.example.ui.theme.studioBackdropDrawableFor(game)
      else com.example.ui.theme.studioBackdropDrawableFor(category)
    }
  val accentLight = androidx.compose.ui.graphics.lerp(accent, Color.White, 0.42f)

  // App Store glossy studio card with genre 3D backdrop, specular rim, and tactile 3D CTA.
  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .shadow(elevation = 16.dp, shape = shape, ambientColor = Color.Black, spotColor = accent.copy(alpha = 0.7f))
        .tiltCard(shape, maxDegrees = if (compact) 6f else 3.5f)
        .clip(shape)
        .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
        .border(
          width = 1.5.dp,
          brush = Brush.linearGradient(listOf(accentLight.copy(alpha = 0.92f), accent.copy(alpha = 0.45f), Color.White.copy(alpha = 0.28f))),
          shape = shape,
        )
        .clickable(onClickLabel = buttonLabel.lowercase().replaceFirstChar { it.uppercase() }, role = Role.Button, onClick = onClick),
  ) {
    // Subtle 3D studio environment layer blended inside each game card
    androidx.compose.foundation.Image(
      painter = androidx.compose.ui.res.painterResource(id = studioRes),
      contentDescription = null,
      contentScale = androidx.compose.ui.layout.ContentScale.Crop,
      modifier = Modifier.matchParentSize().graphicsLayer { alpha = 0.24f },
    )
    Canvas(modifier = Modifier.matchParentSize()) {
      drawPbrTiledSurface(
        materials = pbr,
        kind = PbrMaterialKind.METAL,
        tintColor = bgTop,
        tintAlpha = 0.62f,
        cornerRadius = (if (compact) 20.dp else 24.dp).toPx(),
        keyLightStrength = 0.20f,
        aoVignetteStrength = 0.32f,
      )
      // Glossy top-edge studio rim reflection
      drawRect(
        Brush.verticalGradient(
          0f to Color.White.copy(alpha = 0.20f),
          0.12f to Color.Transparent,
          1f to Color.Black.copy(alpha = 0.24f),
        )
      )
    }

    if (compact) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp).testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        AppStoreFramedGameBadge(
          accent = accent,
          modifier =
            Modifier
              .size(84.dp)
              .graphicsLayer { translationX = -DeviceTilt.x * 4.dp.toPx(); translationY = DeviceTilt.y * 4.dp.toPx() },
          badge = badge,
        )
        Text(
          title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
          color = accentLight,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )
        Text(
          if (topLeader != null && game != null) "#1 ${LeaderboardCatalog.formatScore(game, topLeader.score)}" else leftStat,
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = if (topLeader != null) Color(0xFFFACC15) else Color(0xFFCBD5E1),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    } else {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
          AppStoreFramedGameBadge(
            accent = accent,
            modifier =
              Modifier
                .graphicsLayer { translationX = -DeviceTilt.x * 5.dp.toPx(); translationY = DeviceTilt.y * 5.dp.toPx() },
            badge = badge,
          )
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f).padding(end = 68.dp)) {
            if (category != null) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                  category.label.uppercase(),
                  style = MonoTabularStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp),
                  color = accentLight,
                  modifier =
                    Modifier
                      .clip(RoundedCornerShape(50))
                      .background(Color.Black.copy(alpha = 0.50f))
                      .border(0.8.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(50))
                      .padding(horizontal = 8.dp, vertical = 3.dp),
                )
                if (topLeader != null && game != null) {
                  Text(
                    "#1 ${topLeader.playerName.take(8)} · ${LeaderboardCatalog.formatScore(game, topLeader.score)}",
                    style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                    color = Color(0xFFFDE047),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier =
                      Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.56f))
                        .border(0.8.dp, Color(0xFFFACC15).copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                  )
                }
              }
              Spacer(Modifier.height(6.dp))
            }
            Text(
              title,
              style =
                MaterialTheme.typography.headlineSmall.copy(
                  fontWeight = FontWeight.Black,
                  shadow = Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(0f, 2f), blurRadius = 6f),
                ),
              color = accentLight,
            )
            Spacer(Modifier.height(3.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE2E8F0))
          }
        }
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.52f))
              .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
              .padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(leftStat, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color(0xFFCBD5E1))
          Spacer(Modifier.width(8.dp))
          Text(rightStat, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = accentLight, textAlign = TextAlign.End)
        }
        com.example.ui.theme.AppStoreGlossyButton(
          onClick = onClick,
          accentColor = accent,
          height = 48.dp,
          cornerRadius = 14.dp,
          modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag(testTag),
        ) {
          Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = buttonTextColor)
          Spacer(Modifier.width(8.dp))
          Text(
            buttonLabel,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 0.6.sp),
            color = buttonTextColor,
          )
        }
      }
    }

    if (game != null) {
      Row(
        modifier = Modifier.align(Alignment.TopEnd).padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = { onOpenLeaderboard(game) },
          modifier = Modifier.testTag("leaderboard_${game.name.lowercase()}"),
        ) {
          Icon(
            imageVector = Icons.Filled.EmojiEvents,
            contentDescription = "View $title high score leaderboard",
            tint = if (topLeader != null) Color(0xFFFACC15) else Color.White.copy(alpha = 0.78f),
          )
        }
        IconButton(
          onClick = { HubPreferences.toggleFavorite(game) },
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
            contentDescription = if (isFavorite) "Remove $title from favorites" else "Add $title to favorites",
            tint = if (isFavorite) Color(0xFFFFD166) else Color.White.copy(alpha = 0.78f),
          )
        }
      }
    }
  }
}

@Composable
private fun AppStoreFramedGameBadge(
  accent: Color,
  modifier: Modifier = Modifier,
  badge: @Composable () -> Unit,
) {
  val shape = RoundedCornerShape(16.dp)
  val hi = androidx.compose.ui.graphics.lerp(accent, Color.White, 0.5f)
  Box(
    modifier =
      modifier
        .shadow(10.dp, shape, spotColor = accent.copy(alpha = 0.65f))
        .clip(shape)
        .border(1.5.dp, Brush.linearGradient(listOf(hi, accent, Color.Black.copy(alpha = 0.45f))), shape),
    contentAlignment = Alignment.Center,
  ) {
    badge()
    // Glossy App Store glass dome sheen along upper rim
    Box(
      modifier =
        Modifier
          .matchParentSize()
          .background(
            Brush.verticalGradient(
              0.0f to Color.White.copy(alpha = 0.22f),
              0.28f to Color.Transparent,
              1.0f to Color.Black.copy(alpha = 0.14f),
            ),
          ),
    )
  }
}

@Composable
private fun HubHeader(
  query: String,
  onQueryChange: (String) -> Unit,
  category: HubCategory?,
  onCategoryChange: (HubCategory?) -> Unit,
  favoritesOnly: Boolean,
  onFavoritesOnlyChange: (Boolean) -> Unit,
  visibleCount: Int,
  compact: Boolean,
  onToggleCompact: () -> Unit,
  onOpenHallOfFame: () -> Unit,
  onSelectGame: (ArcadeGame) -> Unit,
  onSearchDone: () -> Unit,
) {
  val palette = LocalArenaPalette.current
  var showMotionSettings by rememberSaveable { mutableStateOf(false) }
  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    com.example.ui.theme.AppStoreGlassCard(
      surfaceTop = palette.surfaceElevated,
      surfaceBottom = Color(0xFF070C1B),
      accentBorder = palette.p1Accent,
      cornerRadius = 22.dp,
      elevation = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(Modifier.weight(1f)) {
          Text(
            "ARCADE DUEL HUB",
            color = Color.White,
            style =
              MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                shadow = Shadow(color = palette.p1Accent.copy(alpha = 0.65f), offset = Offset(0f, 3f), blurRadius = 14f),
              ),
          )
          Text(
            "${HubCatalog.entries.size} Studio Games · 1P vs CPU or 2P Local",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textSecondary,
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          com.example.ui.theme.AppStoreGlassIconButton(
            onClick = onOpenHallOfFame,
            surfaceColor = Color(0xFF1C1606),
            borderColor = Color(0xFFFACC15),
            modifier = Modifier.testTag("hub_hall_of_fame_button"),
          ) {
            Icon(Icons.Filled.EmojiEvents, contentDescription = "Arcade Hall of Fame leaderboards", tint = Color(0xFFFACC15))
          }
          com.example.ui.theme.AppStoreGlassIconButton(
            onClick = onToggleCompact,
            surfaceColor = palette.surface,
            borderColor = palette.p1Accent,
          ) {
            Icon(
              imageVector = if (compact) Icons.Filled.ViewAgenda else Icons.Filled.GridView,
              contentDescription = if (compact) "Show detailed cards" else "Show compact grid",
              tint = palette.textPrimary,
            )
          }
          com.example.ui.theme.AppStoreGlassIconButton(
            onClick = { showMotionSettings = true },
            surfaceColor = palette.surface,
            borderColor = palette.p2Accent,
          ) {
            Icon(Icons.Filled.ScreenRotation, contentDescription = "3D tilt settings", tint = palette.textPrimary)
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(Modifier.weight(1f)) {
        Text(
          text = "2D SPRITE ART STYLE",
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = palette.p1Accent,
        )
        Text(
          text = HubPreferences.spriteArtStyle.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(8.dp))
      com.example.ui.retro.RetroArtSelectorBar(accent = palette.p1Accent)
    }

    if (!MotionPreferences.tiltHintSeen && MotionPreferences.intensity != ParallaxIntensity.OFF) {
      TiltHintBanner(
        onOpenSettings = { showMotionSettings = true; MotionPreferences.markTiltHintSeen() },
        onDismiss = { MotionPreferences.markTiltHintSeen() },
      )
    }

    OutlinedTextField(
      value = query,
      onValueChange = onQueryChange,
      modifier = Modifier.fillMaxWidth().testTag("hub_search_field"),
      placeholder = { Text("Search games, e.g. racing, cards, co-op") },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
      trailingIcon = {
        if (query.isNotEmpty()) {
          IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Filled.Close, contentDescription = "Clear search") }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
      keyboardActions = KeyboardActions(onSearch = { onSearchDone() }),
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedBorderColor = palette.p1Accent,
          unfocusedBorderColor = palette.surfaceBorder,
          focusedContainerColor = palette.surface.copy(alpha = 0.85f),
          unfocusedContainerColor = palette.surface.copy(alpha = 0.65f),
          cursorColor = palette.p1Accent,
          focusedLeadingIconColor = palette.p1Accent,
          unfocusedLeadingIconColor = palette.textSecondary,
          focusedTextColor = palette.textPrimary,
          unfocusedTextColor = palette.textPrimary,
          focusedPlaceholderColor = palette.textSecondary,
          unfocusedPlaceholderColor = palette.textSecondary,
        ),
    )

    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      HubChip(label = "All", selected = category == null && !favoritesOnly) {
        onCategoryChange(null)
        onFavoritesOnlyChange(false)
      }
      HubChip(
        label = "Favorites",
        selected = favoritesOnly,
        icon = Icons.Filled.Star,
      ) { onFavoritesOnlyChange(!favoritesOnly) }
      HubCategory.entries.forEach { c ->
        HubChip(label = c.label, selected = category == c) { onCategoryChange(if (category == c) null else c) }
      }
    }

    val recent = HubPreferences.recent
    if (recent.isNotEmpty() && query.isEmpty() && category == null && !favoritesOnly) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.History, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text("Jump back in", style = MaterialTheme.typography.titleSmall, color = palette.textSecondary)
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          recent.forEach { game ->
            AssistChip(
              onClick = { onSelectGame(game) },
              label = { Text(HubCatalog.titleOf(game), maxLines = 1) },
              leadingIcon = { Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp)) },
              shape = RoundedCornerShape(12.dp),
              colors =
                AssistChipDefaults.assistChipColors(
                  containerColor = palette.surfaceElevated,
                  labelColor = palette.textPrimary,
                  leadingIconContentColor = palette.p1Accent,
                ),
              border = BorderStroke(1.dp, palette.p1Accent.copy(alpha = 0.45f)),
            )
          }
        }
      }
    }

    val filtered = visibleCount != HubCatalog.entries.size
    Text(
      if (filtered) "Showing $visibleCount of ${HubCatalog.entries.size} games" else "All games",
      style = MaterialTheme.typography.labelLarge,
      color = palette.textSecondary,
      modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
  }

  if (showMotionSettings) MotionSettingsDialog(onDismiss = { showMotionSettings = false })
}

@Composable
private fun HubChip(label: String, selected: Boolean, icon: ImageVector? = null, onClick: () -> Unit) {
  val palette = LocalArenaPalette.current
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = { Text(label, maxLines = 1) },
    leadingIcon = icon?.let { { Icon(it, contentDescription = null, modifier = Modifier.size(18.dp)) } },
    shape = RoundedCornerShape(12.dp),
    colors =
      FilterChipDefaults.filterChipColors(
        containerColor = palette.surface.copy(alpha = 0.7f),
        labelColor = palette.textSecondary,
        selectedContainerColor = palette.p1Accent,
        selectedLabelColor = palette.background,
        selectedLeadingIconColor = palette.background,
      ),
    border = FilterChipDefaults.filterChipBorder(
      enabled = true,
      selected = selected,
      borderColor = palette.surfaceBorder,
      selectedBorderColor = palette.p1Accent,
    ),
  )
}

@Composable
private fun TiltHintBanner(onOpenSettings: () -> Unit, onDismiss: () -> Unit) {
  val palette = LocalArenaPalette.current
  val shape = RoundedCornerShape(16.dp)
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .tiltCard(shape, maxDegrees = 8f)
        .background(Brush.linearGradient(listOf(palette.p1Accent.copy(alpha = 0.28f), palette.p2Accent.copy(alpha = 0.22f))))
        .border(1.dp, palette.p1Accent.copy(alpha = 0.6f), shape)
        .clickable(onClick = onOpenSettings)
        .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(Icons.Filled.ScreenRotation, contentDescription = null, tint = palette.p1Glow)
    Spacer(Modifier.width(12.dp))
    Column(Modifier.weight(1f)) {
      Text("New: every game is 3D", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
      Text("Tilt your phone to look around. Tap to adjust or turn it off.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
    }
    IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = palette.textSecondary) }
  }
}

@Composable
private fun HubEmptyState(favoritesOnly: Boolean, onClear: () -> Unit) {
  val palette = LocalArenaPalette.current
  Column(
    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      if (favoritesOnly) Icons.Filled.StarBorder else Icons.Filled.Search,
      contentDescription = null,
      tint = palette.textSecondary,
      modifier = Modifier.size(40.dp),
    )
    Text(
      if (favoritesOnly) "No favorites yet" else "No games match",
      style = MaterialTheme.typography.titleMedium,
      color = palette.textPrimary,
    )
    Text(
      if (favoritesOnly) "Tap the star on any game to pin it here." else "Try a different word or category.",
      style = MaterialTheme.typography.bodyMedium,
      color = palette.textSecondary,
      textAlign = TextAlign.Center,
    )
    OutlinedButton(onClick = onClear) { Text("Show all games") }
  }
}

/** Slow-drifting light pools behind the hub that parallax against the tilting cards. */
@Composable
private fun HubAmbientBackdrop(modifier: Modifier = Modifier) {
  val palette = LocalArenaPalette.current
  Canvas(modifier) {
    val tx = DeviceTilt.x
    val ty = DeviceTilt.y
    val w = size.width
    val h = size.height
    drawRect(
      Brush.radialGradient(
        colors = listOf(palette.p1Accent.copy(alpha = 0.16f), Color.Transparent),
        center = Offset(w * (0.15f - tx * 0.12f), h * (0.08f + ty * 0.08f)),
        radius = maxOf(w, h) * 0.5f,
      )
    )
    drawRect(
      Brush.radialGradient(
        colors = listOf(palette.p2Accent.copy(alpha = 0.12f), Color.Transparent),
        center = Offset(w * (0.9f - tx * 0.12f), h * (0.6f + ty * 0.08f)),
        radius = maxOf(w, h) * 0.5f,
      )
    )
    // Fine perspective floor grid for depth, receding toward a tilt-shifted vanishing point.
    val vp = Offset(w * (0.5f - tx * 0.18f), h * (0.42f + ty * 0.10f))
    val lineColor = palette.courtLine.copy(alpha = 0.10f)
    for (i in -8..8) {
      drawLine(lineColor, vp, Offset(w * 0.5f + i * w * 0.22f, h * 1.05f), strokeWidth = 1f)
    }
    var y = vp.y + 12f
    var step = 10f
    while (y < h) {
      drawLine(lineColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
      step *= 1.32f
      y += step
    }
  }
}

@Composable
private fun CrossfirePreviewBadge(
  p1Color: Color,
  p2Color: Color,
  starColor: Color,
  bgColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bgColor).border(1.5.dp, p1Color, RoundedCornerShape(14.dp))) {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    val r = size.minDimension * 0.28f
    drawLine(p1Color.copy(alpha = 0.5f), Offset(c.x, size.height * 0.88f), c, strokeWidth = 2.5f)
    drawLine(p2Color.copy(alpha = 0.5f), Offset(c.x, size.height * 0.12f), c, strokeWidth = 2.5f)
    val star = Path().apply {
      for (i in 0 until 12) {
        val ang = (i * PI / 6.0).toFloat()
        val rad = if (i % 2 == 0) r else r * 0.54f
        val px = c.x + cos(ang) * rad
        val py = c.y + sin(ang) * rad
        if (i == 0) moveTo(px, py) else lineTo(px, py)
      }
      close()
    }
    drawPath(star, starColor)
    drawCircle(Color.White, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.28f, size.height * 0.66f))
    drawCircle(Color.White, radius = size.minDimension * 0.06f, center = Offset(size.width * 0.72f, size.height * 0.34f))
  }
}

@Composable
private fun CombatPreviewBadge(modifier: Modifier = Modifier) {
  val atari = CombatPaletteId.ATARI_CLASSIC
  val walls = CombatMaps.wallsFor(CombatMapId.CLASSIC_MAZE)
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(atari.floorColor).border(1.5.dp, atari.wallColor, RoundedCornerShape(14.dp))) {
    val unit = minOf(size.width / CombatGeometry.WIDTH, size.height / CombatGeometry.HEIGHT)
    val ox = (size.width - CombatGeometry.WIDTH * unit) * 0.5f
    val oy = (size.height - CombatGeometry.HEIGHT * unit) * 0.5f
    for (w in walls) {
      drawRect(atari.wallColor, Offset(ox + w.left * unit, oy + w.top * unit), Size((w.right - w.left) * unit, (w.bottom - w.top) * unit))
    }
    drawRect(atari.p1TankColor, Offset(ox + 0.44f * unit, oy + 1.12f * unit), Size(0.12f * unit, 0.10f * unit))
    drawRect(atari.p2TankColor, Offset(ox + 0.44f * unit, oy + 0.06f * unit), Size(0.12f * unit, 0.10f * unit))
  }
}

@Composable
private fun NascarPreviewBadge(modifier: Modifier = Modifier) {
  val daytona = NascarPaletteId.DAYTONA_NIGHT
  val track = NascarTrackRegistry.get(NascarTrackId.DAYTONA_TRI_OVAL)
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(daytona.infieldColor).border(1.5.dp, daytona.wallAccent, RoundedCornerShape(14.dp))) {
    val unit = minOf(size.width / NascarGeometry.WIDTH, size.height / NascarGeometry.HEIGHT)
    val ox = (size.width - NascarGeometry.WIDTH * unit) * 0.5f
    val oy = (size.height - NascarGeometry.HEIGHT * unit) * 0.5f
    val path = Path()
    for (i in track.samples.indices step 8) {
      val s = track.samples[i]
      if (i == 0) path.moveTo(ox + s.x * unit, oy + s.y * unit) else path.lineTo(ox + s.x * unit, oy + s.y * unit)
    }
    path.close()
    drawPath(path, daytona.wallAccent, style = Stroke(0.22f * unit, join = StrokeJoin.Round))
    drawPath(path, daytona.asphaltColor, style = Stroke(0.17f * unit, join = StrokeJoin.Round))
  }
}

@Composable
private fun BaseDefensePreviewBadge(modifier: Modifier = Modifier) {
  val o = BaseDefensePaletteId.ORBITAL_GRID
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(o.bgColor).border(1.5.dp, o.riftColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(o.p2BaseColor, Offset(w * 0.1f, h * 0.15f), Offset(w * 0.9f, h * 0.15f), 4f)
    drawLine(o.riftColor, Offset(w * 0.1f, h * 0.5f), Offset(w * 0.9f, h * 0.5f), 3f)
    drawLine(o.p1BaseColor, Offset(w * 0.1f, h * 0.85f), Offset(w * 0.9f, h * 0.85f), 4f)
    drawCircle(o.p2BaseColor, w * 0.08f, Offset(w * 0.65f, h * 0.68f))
    drawCircle(o.p1BaseColor, w * 0.08f, Offset(w * 0.35f, h * 0.32f))
  }
}

@Composable
private fun HoldSteadyPreviewBadge(modifier: Modifier = Modifier) {
  val hv = HoldSteadyPaletteId.HIGH_VOLTAGE
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(hv.bgColor).border(1.5.dp, hv.seamColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(hv.seamColor, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 3f)
    drawCircle(hv.p2Color, w * 0.16f, Offset(w * 0.5f, h * 0.25f), style = Stroke(3f))
    drawCircle(hv.p1Color, w * 0.16f, Offset(w * 0.5f, h * 0.75f), style = Stroke(3f))
  }
}

@Composable
private fun RoadRunnerPreviewBadge(modifier: Modifier = Modifier) {
  val rr = RoadRunnerPaletteId.MIDNIGHT_HIGHWAY
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(rr.shoulderColor).border(1.5.dp, rr.edgeStripeColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val path = Path().apply {
      moveTo(w * 0.25f, h); lineTo(w * 0.32f, h * 0.5f); lineTo(w * 0.22f, 0f)
      lineTo(w * 0.72f, 0f); lineTo(w * 0.82f, h * 0.5f); lineTo(w * 0.75f, h); close()
    }
    drawPath(path, rr.roadColor)
    drawLine(rr.edgeStripeColor, Offset(w * 0.5f, h * 0.15f), Offset(w * 0.5f, h * 0.45f), 3f)
    drawCircle(rr.p1Color, w * 0.08f, Offset(w * 0.48f, h * 0.75f))
  }
}

@Composable
private fun RobotBoxingPreviewBadge(modifier: Modifier = Modifier) {
  val rb = RobotBoxingPaletteId.TOYBOX_CLASSIC
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(rb.ringBg).border(1.5.dp, rb.p1BotColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(rb.p2BotColor, Offset(w * 0.28f, h * 0.16f), Size(w * 0.44f, h * 0.24f))
    drawRect(rb.p1BotColor, Offset(w * 0.28f, h * 0.60f), Size(w * 0.44f, h * 0.24f))
    drawCircle(Color(0xFFFACC15), w * 0.09f, Offset(w * 0.65f, h * 0.48f))
  }
}

@Composable
private fun SolitairePreviewBadge(modifier: Modifier = Modifier) {
  val sol = SolitairePaletteId.CASINO_FELT
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sol.feltBg).border(1.5.dp, sol.accentGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(Color.White, Offset(w * 0.16f, h * 0.22f), Size(w * 0.30f, h * 0.45f))
    drawRect(Color(0xFFEF4444), Offset(w * 0.36f, h * 0.30f), Size(w * 0.30f, h * 0.45f))
    drawRect(sol.accentGold, Offset(w * 0.56f, h * 0.38f), Size(w * 0.30f, h * 0.45f))
  }
}

@Composable
private fun SandDrainPreviewBadge(modifier: Modifier = Modifier) {
  val s = SandDrainPaletteId.TROPIC_SANDS
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(s.frameBg).border(1.5.dp, s.p1Accent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(s.sandColors[0], Offset(w * 0.15f, h * 0.18f), Size(w * 0.7f, h * 0.18f))
    drawRect(s.sandColors[1], Offset(w * 0.15f, h * 0.36f), Size(w * 0.7f, h * 0.18f))
    drawRect(s.sandColors[2], Offset(w * 0.15f, h * 0.54f), Size(w * 0.7f, h * 0.18f))
    drawCircle(s.sandColors[1], w * 0.04f, Offset(w * 0.5f, h * 0.82f))
  }
}

@Composable
private fun ScratchPreviewBadge(modifier: Modifier = Modifier) {
  val sc = ScratchPaletteId.FOIL_VAULT
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sc.cardColor).border(1.5.dp, sc.accentGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawCircle(sc.accentGold, w * 0.11f, Offset(w * 0.30f, h * 0.30f))
    drawCircle(sc.p1Color, w * 0.11f, Offset(w * 0.70f, h * 0.30f))
    drawRect(sc.foilLight, Offset(w * 0.20f, h * 0.56f), Size(w * 0.60f, h * 0.24f))
  }
}

@Composable
private fun DotLinkPreviewBadge(modifier: Modifier = Modifier) {
  val bp = BoardPaletteId.NEON_TABLE
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bp.boardColor).border(1.5.dp, bp.p1Color, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val p1 = Offset(w * 0.28f, h * 0.28f); val p2 = Offset(w * 0.72f, h * 0.28f)
    val p3 = Offset(w * 0.72f, h * 0.72f); val p4 = Offset(w * 0.28f, h * 0.72f)
    drawLine(Color(0xFF38BDF8), p1, p2, 6f); drawLine(Color(0xFF38BDF8), p2, p3, 6f)
    drawLine(Color(0xFF38BDF8), p3, p4, 6f); drawLine(Color(0xFF38BDF8), p4, p1, 6f)
    listOf(p1, p2, p3, p4).forEach { drawCircle(Color(0xFF38BDF8), w * 0.10f, it) }
  }
}

@Composable
private fun ConnectFourPreviewBadge(modifier: Modifier = Modifier) {
  val bp = BoardPaletteId.ARCADE_CLASSIC
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bp.boardColor).border(1.5.dp, bp.p2Color, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    for (r in 0..2) {
      for (c in 0..2) {
        val col = when {
          r == 2 && c < 2 -> bp.p1Color
          r == 1 && c == 1 -> bp.p2Color
          r == 2 && c == 2 -> bp.p2Color
          else -> bp.bgColor
        }
        drawCircle(col, w * 0.10f, Offset(w * (0.24f + c * 0.26f), h * (0.24f + r * 0.26f)))
      }
    }
  }
}

@Composable
private fun CheckersPreviewBadge(modifier: Modifier = Modifier) {
  val bp = BoardPaletteId.WALNUT_CLUB
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bp.boardColor).border(1.5.dp, bp.lineColor, RoundedCornerShape(14.dp))) {
    val cell = size.width / 3f
    for (r in 0..2) for (c in 0..2) {
      drawRect(if ((r + c) % 2 == 1) bp.boardColor else bp.cellAltColor, Offset(c * cell, r * cell), Size(cell, cell))
    }
    drawCircle(bp.p2Color, cell * 0.34f, Offset(cell * 1.5f, cell * 0.5f))
    drawCircle(bp.p1Color, cell * 0.34f, Offset(cell * 1.5f, cell * 2.5f))
  }
}

@Composable
private fun TicTacToePreviewBadge(modifier: Modifier = Modifier) {
  val bp = BoardPaletteId.NEON_TABLE
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bp.bgColor).border(1.5.dp, bp.p2Color, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(bp.lineColor, Offset(w * 0.35f, h * 0.14f), Offset(w * 0.35f, h * 0.86f), 3f)
    drawLine(bp.lineColor, Offset(w * 0.65f, h * 0.14f), Offset(w * 0.65f, h * 0.86f), 3f)
    drawLine(bp.lineColor, Offset(w * 0.14f, h * 0.35f), Offset(w * 0.86f, h * 0.35f), 3f)
    drawLine(bp.lineColor, Offset(w * 0.14f, h * 0.65f), Offset(w * 0.86f, h * 0.65f), 3f)
    drawCircle(bp.p2Color, w * 0.08f, Offset(w * 0.5f, h * 0.5f), style = Stroke(3.5f))
    drawLine(bp.p1Color, Offset(w * 0.16f, h * 0.16f), Offset(w * 0.28f, h * 0.28f), 3.5f, StrokeCap.Round)
    drawLine(bp.p1Color, Offset(w * 0.28f, h * 0.16f), Offset(w * 0.16f, h * 0.28f), 3.5f, StrokeCap.Round)
  }
}

@Composable
private fun DotsBoxesPreviewBadge(modifier: Modifier = Modifier) {
  val bp = BoardPaletteId.EMERALD_LOUNGE
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bp.boardColor).border(1.5.dp, bp.lineColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val a = Offset(w * 0.25f, h * 0.25f); val b = Offset(w * 0.75f, h * 0.25f)
    val c = Offset(w * 0.75f, h * 0.75f); val d = Offset(w * 0.25f, h * 0.75f)
    drawRect(bp.p1Color.copy(alpha = 0.3f), a, Size(w * 0.5f, h * 0.5f))
    drawLine(bp.p1Color, a, b, 4f); drawLine(bp.p1Color, b, c, 4f)
    drawLine(bp.p1Color, c, d, 4f); drawLine(bp.p1Color, d, a, 4f)
    listOf(a, b, c, d).forEach { drawCircle(Color.White, w * 0.07f, it) }
  }
}

@Composable
private fun FlickShufflePreviewBadge(modifier: Modifier = Modifier) {
  val fp = FlickShufflePaletteId.MAPLE_LOUNGE
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(fp.deckLight).border(1.5.dp, fp.p1Color, RoundedCornerShape(14.dp))) {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    drawCircle(fp.ringColor.copy(alpha = 0.6f), size.minDimension * 0.36f, c, style = Stroke(3f))
    drawCircle(fp.p2Color.copy(alpha = 0.35f), size.minDimension * 0.22f, c)
    drawCircle(fp.ringColor, size.minDimension * 0.10f, c)
    drawCircle(fp.p1Color, size.minDimension * 0.10f, Offset(size.width * 0.42f, size.height * 0.72f))
    drawCircle(fp.p2Color, size.minDimension * 0.10f, Offset(size.width * 0.65f, size.height * 0.32f))
  }
}

@Composable
private fun FlickSoccerPreviewBadge(modifier: Modifier = Modifier) {
  val sp = FlickSoccerPaletteId.STADIUM_TURF
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sp.turfLight).border(1.5.dp, sp.chalkColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(sp.chalkColor.copy(alpha = 0.6f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 2.5f)
    drawCircle(sp.chalkColor.copy(alpha = 0.6f), w * 0.18f, Offset(w * 0.5f, h * 0.5f), style = Stroke(2.5f))
    drawCircle(Color.White, w * 0.09f, Offset(w * 0.5f, h * 0.5f))
    drawCircle(sp.p1Color, w * 0.11f, Offset(w * 0.34f, h * 0.74f))
    drawCircle(sp.p2Color, w * 0.11f, Offset(w * 0.66f, h * 0.26f))
  }
}

@Composable
private fun SlingshotSiegePreviewBadge(modifier: Modifier = Modifier) {
  val sg = SlingshotSiegePaletteId.SUNSET_CANYON
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sg.skyBottom).border(1.5.dp, sg.goldColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(sg.groundColor, Offset(0f, h * 0.78f), Size(w, h * 0.22f))
    drawLine(Color(0xFF92400E), Offset(w * 0.24f, h * 0.78f), Offset(w * 0.24f, h * 0.50f), 6f, StrokeCap.Round)
    drawRect(Color(0xFFA16207), Offset(w * 0.62f, h * 0.44f), Size(w * 0.24f, h * 0.34f))
    drawCircle(sg.goldColor, w * 0.09f, Offset(w * 0.74f, h * 0.34f))
    drawCircle(sg.p1Color, w * 0.07f, Offset(w * 0.44f, h * 0.28f))
  }
}

@Composable
private fun SlingPuckPreviewBadge(modifier: Modifier = Modifier) {
  val sl = SlingPuckPaletteId.WALNUT_STUDIO
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sl.boardWood).border(1.5.dp, sl.bandColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(sl.dividerColor, Offset(0f, h * 0.45f), Size(w * 0.34f, h * 0.10f))
    drawRect(sl.dividerColor, Offset(w * 0.66f, h * 0.45f), Size(w * 0.34f, h * 0.10f))
    drawLine(sl.bandColor, Offset(w * 0.08f, h * 0.80f), Offset(w * 0.50f, h * 0.90f), 4f)
    drawLine(sl.bandColor, Offset(w * 0.50f, h * 0.90f), Offset(w * 0.92f, h * 0.80f), 4f)
    drawCircle(sl.p1Color, w * 0.10f, Offset(w * 0.50f, h * 0.76f))
    drawCircle(sl.p2Color, w * 0.10f, Offset(w * 0.35f, h * 0.24f))
  }
}

@Composable
private fun PlumberDashPreviewBadge(modifier: Modifier = Modifier) {
  val pb = PlumberDashPaletteId.MUSHROOM_KINGDOM
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(pb.skyTop).border(1.5.dp, pb.coinColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(pb.groundTop, Offset(0f, h * 0.76f), Size(w, h * 0.24f))
    drawRect(pb.pipeColor, Offset(w * 0.58f, h * 0.50f), Size(w * 0.22f, h * 0.26f))
    drawRect(pb.brickColor, Offset(w * 0.22f, h * 0.32f), Size(w * 0.20f, h * 0.16f))
    drawCircle(pb.coinColor, w * 0.08f, Offset(w * 0.32f, h * 0.18f))
    drawCircle(pb.p1Color, w * 0.10f, Offset(w * 0.24f, h * 0.65f))
  }
}

@Composable
private fun RedLightPreviewBadge(modifier: Modifier = Modifier) {
  val rl = RedLightPaletteId.ARENA_NEON
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(rl.trackBg).border(1.5.dp, rl.greenColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawCircle(rl.redColor, w * 0.13f, Offset(w * 0.34f, h * 0.34f))
    drawCircle(rl.greenColor, w * 0.13f, Offset(w * 0.66f, h * 0.34f))
    drawLine(Color.White.copy(alpha = 0.6f), Offset(w * 0.15f, h * 0.68f), Offset(w * 0.85f, h * 0.68f), 3f)
    drawCircle(rl.p1Color, w * 0.09f, Offset(w * 0.42f, h * 0.78f))
  }
}

@Composable
private fun SimonBlitzPreviewBadge(modifier: Modifier = Modifier) {
  val sb = SimonBlitzPaletteId.ARCADE_ORIGINAL
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sb.consoleBg).border(1.5.dp, sb.padYellow, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(sb.padGreen, Offset(w * 0.14f, h * 0.14f), Size(w * 0.34f, h * 0.34f))
    drawRect(sb.padRed, Offset(w * 0.52f, h * 0.14f), Size(w * 0.34f, h * 0.34f))
    drawRect(sb.padYellow, Offset(w * 0.14f, h * 0.52f), Size(w * 0.34f, h * 0.34f))
    drawRect(sb.padBlue, Offset(w * 0.52f, h * 0.52f), Size(w * 0.34f, h * 0.34f))
  }
}

@Composable
private fun CornholePreviewBadge(modifier: Modifier = Modifier) {
  val ch = CornholePaletteId.BACKYARD_TURF
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(ch.turfLight).border(1.5.dp, ch.accentGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(ch.woodColor, Offset(w * 0.24f, h * 0.16f), Size(w * 0.52f, h * 0.68f))
    drawCircle(ch.holeColor, w * 0.11f, Offset(w * 0.50f, h * 0.32f))
    drawRect(ch.p1Color, Offset(w * 0.36f, h * 0.56f), Size(w * 0.18f, h * 0.16f))
    drawRect(ch.p2Color, Offset(w * 0.54f, h * 0.44f), Size(w * 0.16f, h * 0.16f))
  }
}

@Composable
private fun GauntletPreviewBadge(modifier: Modifier = Modifier) {
  val g = GauntletPaletteId.WATER_WIPEOUT
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(g.abyssBg).border(1.5.dp, g.finishColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(g.pathColor, Offset(w * 0.16f, h * 0.62f), Size(w * 0.68f, h * 0.20f))
    drawRect(g.pathColor, Offset(w * 0.16f, h * 0.18f), Size(w * 0.68f, h * 0.20f))
    drawRect(g.pathColor, Offset(w * 0.64f, h * 0.26f), Size(w * 0.20f, h * 0.48f))
    drawCircle(g.hazardColor, w * 0.10f, Offset(w * 0.46f, h * 0.72f))
    drawCircle(g.p1Color, w * 0.09f, Offset(w * 0.26f, h * 0.28f))
  }
}

@Composable
private fun InvadersPreviewBadge(modifier: Modifier = Modifier) {
  val iv = InvadersPaletteId.ARCADE_CRT
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(iv.spaceBg).border(1.5.dp, iv.shieldColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(iv.alienTop, Offset(w * 0.20f, h * 0.22f), Size(w * 0.16f, h * 0.14f))
    drawRect(iv.alienMid, Offset(w * 0.44f, h * 0.22f), Size(w * 0.16f, h * 0.14f))
    drawRect(iv.alienBot, Offset(w * 0.68f, h * 0.22f), Size(w * 0.16f, h * 0.14f))
    drawRect(iv.shieldColor, Offset(w * 0.22f, h * 0.56f), Size(w * 0.22f, h * 0.10f))
    drawRect(iv.shieldColor, Offset(w * 0.56f, h * 0.56f), Size(w * 0.22f, h * 0.10f))
    drawRect(iv.p1Color, Offset(w * 0.42f, h * 0.78f), Size(w * 0.16f, h * 0.10f))
  }
}

@Composable
private fun SnapMatchPreviewBadge(modifier: Modifier = Modifier) {
  val sn = SnapMatchPaletteId.ARCADE_POP
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sn.bgColor).border(1.5.dp, sn.accentGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawCircle(sn.accentGold, w * 0.22f, Offset(w * 0.5f, h * 0.5f), style = Stroke(3.5f))
    drawCircle(sn.p1Color, w * 0.11f, Offset(w * 0.5f, h * 0.5f))
    drawCircle(sn.p2Color, w * 0.08f, Offset(w * 0.22f, h * 0.24f))
    drawCircle(sn.p1Color, w * 0.08f, Offset(w * 0.78f, h * 0.76f))
  }
}

@Composable
private fun WoodenMazePreviewBadge(modifier: Modifier = Modifier) {
  val wz = WoodenMazePaletteId.HERITAGE_BRIO
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(wz.deckLight).border(2.dp, wz.wallWood, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(wz.wallWood, Offset(w * 0.28f, h * 0.10f), Size(w * 0.08f, h * 0.55f))
    drawRect(wz.wallWood, Offset(w * 0.62f, h * 0.35f), Size(w * 0.08f, h * 0.55f))
    drawCircle(wz.holeColor, w * 0.10f, Offset(w * 0.48f, h * 0.52f))
    drawCircle(wz.goalGold, w * 0.11f, Offset(w * 0.80f, h * 0.20f))
    drawCircle(Color(0xFFE2E8F0), w * 0.09f, Offset(w * 0.16f, h * 0.78f))
  }
}

@Composable
private fun MotoCrossPreviewBadge(modifier: Modifier = Modifier) {
  val mt = MotoCrossPaletteId.NES_STADIUM
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(mt.dirtLight).border(1.5.dp, mt.rampStripe, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(mt.dirtDark, Offset(w * 0.50f, 0f), Size(w * 0.50f, h))
    drawLine(mt.rampStripe, Offset(w * 0.50f, 0f), Offset(w * 0.50f, h), 3.5f)
    drawRect(mt.rampColor, Offset(w * 0.12f, h * 0.34f), Size(w * 0.26f, h * 0.16f))
    drawRect(mt.coolColor, Offset(w * 0.62f, h * 0.30f), Size(w * 0.24f, h * 0.16f))
    drawCircle(mt.p1Color, w * 0.09f, Offset(w * 0.25f, h * 0.74f))
    drawCircle(mt.p2Color, w * 0.09f, Offset(w * 0.74f, h * 0.68f))
  }
}

@Composable
private fun FoosKickPreviewBadge(modifier: Modifier = Modifier) {
  val fk = FoosKickPaletteId.CLUB_WALNUT
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(fk.turfLight).border(2.dp, fk.cabinetBg, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(fk.lineColor.copy(alpha = 0.55f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 2.5f)
    for (r in 0..2) {
      for (c in 0..2) {
        val px = w * (0.24f + c * 0.26f)
        val py = h * (0.22f + r * 0.28f)
        drawCircle(fk.holeBg, w * 0.085f, Offset(px, py))
        if (r == 1 && c == 1) {
          drawCircle(fk.accentGold, w * 0.11f, Offset(px, py), style = Stroke(3f))
          drawCircle(Color.White, w * 0.06f, Offset(px, py))
        }
      }
    }
  }
}

@Composable
private fun MinesweeperPreviewBadge(modifier: Modifier = Modifier) {
  val ms = MinesweeperPaletteId.RETRO_WINDOWS
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(ms.revealedTile).border(1.5.dp, ms.flagColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val cell = w / 3f
    for (r in 0..2) {
      for (c in 0..2) {
        val covered = (r == 0 && c == 2) || (r == 2 && c == 0)
        drawRect(if (covered) ms.hiddenTile else ms.revealedTile, Offset(c * cell + 2f, r * cell + 2f), Size(cell - 4f, cell - 4f))
      }
    }
    drawCircle(ms.mineColor, w * 0.11f, Offset(cell * 2.5f, cell * 2.5f))
    drawCircle(ms.flagColor, w * 0.09f, Offset(cell * 0.5f, cell * 2.5f))
    drawCircle(ms.p1Color, w * 0.08f, Offset(cell * 1.5f, cell * 1.5f))
  }
}

@Composable
private fun GalleryPreviewBadge(modifier: Modifier = Modifier) {
  val gl = GalleryPaletteId.CARNIVAL_MIDWAY
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(gl.backdropTop).border(1.5.dp, gl.goldColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(gl.curtainColor, Offset(0f, 0f), Size(w, h * 0.18f))
    drawRect(gl.shelfWood, Offset(0f, h * 0.52f), Size(w, h * 0.08f))
    drawRect(gl.shelfWood, Offset(0f, h * 0.84f), Size(w, h * 0.08f))
    drawCircle(gl.goldColor, w * 0.12f, Offset(w * 0.30f, h * 0.42f))
    drawCircle(gl.bullseyeRed, w * 0.12f, Offset(w * 0.70f, h * 0.72f))
    drawCircle(Color.White, w * 0.05f, Offset(w * 0.70f, h * 0.72f))
  }
}

@Composable
private fun ZipperPreviewBadge(modifier: Modifier = Modifier) {
  val zp = ZipperPaletteId.DENIM_GOLD
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(zp.fabricDark).border(1.5.dp, zp.pullTabGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(zp.teethMetal, Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.86f), 4f)
    drawRect(zp.pullTabGold, Offset(w * 0.36f, h * 0.42f), Size(w * 0.28f, h * 0.22f))
    drawCircle(zp.p1Color, w * 0.09f, Offset(w * 0.24f, h * 0.24f))
    drawCircle(zp.p2Color, w * 0.09f, Offset(w * 0.76f, h * 0.76f))
  }
}

@Composable
private fun FruitSlicePreviewBadge(modifier: Modifier = Modifier) {
  val fs = FruitSlicePaletteId.BAMBOO_DOJO
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(fs.woodDark).border(1.5.dp, fs.goldAccent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFEF4444), w * 0.18f, Offset(w * 0.36f, h * 0.56f))
    drawCircle(Color(0xFFFACC15), w * 0.15f, Offset(w * 0.68f, h * 0.36f))
    drawLine(fs.p1Blade, Offset(w * 0.14f, h * 0.80f), Offset(w * 0.86f, h * 0.20f), 4.5f, StrokeCap.Round)
  }
}

@Composable
private fun DerbyPreviewBadge(modifier: Modifier = Modifier) {
  val db = DerbyPaletteId.CHURCHILL_TURF
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(db.trackDirt).border(1.5.dp, db.goldColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(Color.White.copy(alpha = 0.6f), Offset(0f, h * 0.35f), Offset(w, h * 0.35f), 2f)
    drawLine(Color.White.copy(alpha = 0.6f), Offset(0f, h * 0.65f), Offset(w, h * 0.65f), 2f)
    drawCircle(db.p1Color, w * 0.10f, Offset(w * 0.68f, h * 0.24f))
    drawCircle(db.p2Color, w * 0.10f, Offset(w * 0.46f, h * 0.50f))
    drawCircle(db.goldColor, w * 0.10f, Offset(w * 0.30f, h * 0.76f))
  }
}

@Composable
private fun FroggerPreviewBadge(modifier: Modifier = Modifier) {
  val fg = FroggerPaletteId.CLASSIC_POND
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(fg.grassBg).border(1.5.dp, fg.padGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(fg.riverBlue, Offset(0f, h * 0.20f), Size(w, h * 0.30f))
    drawRect(fg.roadAsphalt, Offset(0f, h * 0.50f), Size(w, h * 0.30f))
    drawRect(fg.logWood, Offset(w * 0.18f, h * 0.28f), Size(w * 0.44f, h * 0.14f))
    drawCircle(fg.p1Frog, w * 0.10f, Offset(w * 0.35f, h * 0.86f))
    drawCircle(fg.p2Frog, w * 0.10f, Offset(w * 0.65f, h * 0.12f))
  }
}

@Composable
private fun BistroPreviewBadge(modifier: Modifier = Modifier) {
  val bs = BistroPaletteId.WARM_DINER
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bs.kitchenFloor).border(1.5.dp, bs.orderGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawCircle(Color(0xFFF8FAFC), w * 0.26f, Offset(w * 0.50f, h * 0.54f))
    drawCircle(Color(0xFF92400E), w * 0.15f, Offset(w * 0.50f, h * 0.54f))
    drawRect(bs.orderGold, Offset(w * 0.20f, h * 0.12f), Size(w * 0.60f, h * 0.14f))
  }
}

@Composable
private fun HarvestPreviewBadge(modifier: Modifier = Modifier) {
  val hv = HarvestPaletteId.SUNNY_MEADOW
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(hv.skyBg).border(1.5.dp, hv.sunGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(hv.soilDry, Offset(w * 0.14f, h * 0.48f), Size(w * 0.72f, h * 0.38f))
    drawCircle(hv.sunGold, w * 0.14f, Offset(w * 0.26f, h * 0.26f))
    drawCircle(Color(0xFFEA580C), w * 0.14f, Offset(w * 0.40f, h * 0.66f))
    drawCircle(Color(0xFFFACC15), w * 0.11f, Offset(w * 0.68f, h * 0.66f))
  }
}

@Composable
private fun SlidePuzzlePreviewBadge(modifier: Modifier = Modifier) {
  val sl = SlidePuzzlePaletteId.WOODEN_NOOK
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sl.frameColor).border(1.5.dp, sl.accentGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val cell = w / 3f
    for (r in 0..2) {
      for (c in 0..2) {
        if (r == 2 && c == 2) continue
        val col = if (r == 0) sl.lockedColor else sl.tileColor
        drawRect(col, Offset(c * cell + 3f, r * cell + 3f), Size(cell - 6f, cell - 6f))
      }
    }
  }
}

@Composable
private fun ColorNumberPreviewBadge(modifier: Modifier = Modifier) {
  val cn = ColorNumberPaletteId.STUDIO_CANVAS
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(cn.boardPaper).border(1.5.dp, cn.goldAccent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val cell = w / 4f
    val colors = listOf(Color(0xFF38BDF8), Color(0xFFFACC15), Color(0xFFDC2626), Color(0xFF1D4ED8))
    for (r in 0..3) {
      for (c in 0..3) {
        val painted = !(r == 1 && c == 2) && !(r == 2 && c == 1)
        val col = if (painted) colors[(r + c) % colors.size] else cn.gridLine.copy(alpha = 0.45f)
        drawRect(col, Offset(c * cell + 2f, r * cell + 2f), Size(cell - 4f, cell - 4f))
      }
    }
  }
}

@Composable
private fun MirrorLaserPreviewBadge(modifier: Modifier = Modifier) {
  val mr = MirrorLaserPaletteId.NEON_OPTICS
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(mr.bgTop).border(1.5.dp, mr.p1Beam, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawLine(mr.p1Beam, Offset(w * 0.16f, h * 0.25f), Offset(w * 0.72f, h * 0.25f), 4f, StrokeCap.Round)
    drawLine(mr.p1Beam, Offset(w * 0.72f, h * 0.25f), Offset(w * 0.72f, h * 0.75f), 4f, StrokeCap.Round)
    drawLine(mr.mirrorGlass, Offset(w * 0.60f, h * 0.16f), Offset(w * 0.84f, h * 0.34f), 4f, StrokeCap.Round)
    drawCircle(mr.p1Beam, w * 0.08f, Offset(w * 0.16f, h * 0.25f))
    drawCircle(mr.goalGold, w * 0.11f, Offset(w * 0.72f, h * 0.75f))
  }
}

@Composable
private fun MiniGolfPreviewBadge(modifier: Modifier = Modifier) {
  val mg = MiniGolfPaletteId.AUGUSTA_GARDEN
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(mg.fairwayGreen).border(1.5.dp, mg.flagGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawCircle(mg.sandColor, w * 0.16f, Offset(w * 0.25f, h * 0.45f))
    drawCircle(Color(0xFF0F172A), w * 0.11f, Offset(w * 0.72f, h * 0.25f))
    drawLine(Color.White, Offset(w * 0.72f, h * 0.25f), Offset(w * 0.72f, h * 0.06f), 2.5f)
    drawLine(mg.flagGold, Offset(w * 0.72f, h * 0.06f), Offset(w * 0.88f, h * 0.13f), 5f)
    drawCircle(mg.p1Ball, w * 0.09f, Offset(w * 0.34f, h * 0.78f))
    drawCircle(mg.p2Ball, w * 0.08f, Offset(w * 0.56f, h * 0.72f))
  }
}

@Composable
private fun BowlingPreviewBadge(modifier: Modifier = Modifier) {
  val bw = BowlingPaletteId.COSMIC_LANES
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bw.laneWood).border(1.5.dp, bw.strikeGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(bw.gutterColor, Offset(0f, 0f), Size(w * 0.14f, h))
    drawRect(bw.gutterColor, Offset(w * 0.86f, 0f), Size(w * 0.14f, h))
    drawCircle(Color.White, w * 0.07f, Offset(w * 0.50f, h * 0.36f))
    drawCircle(Color.White, w * 0.07f, Offset(w * 0.36f, h * 0.22f))
    drawCircle(Color.White, w * 0.07f, Offset(w * 0.64f, h * 0.22f))
    drawCircle(bw.p1Ball, w * 0.17f, Offset(w * 0.50f, h * 0.72f))
  }
}

@Composable
private fun MemoryMatchPreviewBadge(modifier: Modifier = Modifier) {
  val mm = MemoryPaletteId.STORYBOOK_WOOD
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(mm.bgTop).border(1.5.dp, mm.goldAccent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(mm.cardFace, Offset(w * 0.14f, h * 0.18f), Size(w * 0.30f, h * 0.28f))
    drawRect(mm.cardBack, Offset(w * 0.56f, h * 0.18f), Size(w * 0.30f, h * 0.28f))
    drawRect(mm.cardBack, Offset(w * 0.14f, h * 0.54f), Size(w * 0.30f, h * 0.28f))
    drawRect(mm.cardFace, Offset(w * 0.56f, h * 0.54f), Size(w * 0.30f, h * 0.28f))
    drawCircle(mm.goldAccent, w * 0.09f, Offset(w * 0.29f, h * 0.32f))
    drawCircle(mm.goldAccent, w * 0.09f, Offset(w * 0.71f, h * 0.68f))
  }
}

@Composable
private fun KingGuardPreviewBadge(modifier: Modifier = Modifier) {
  val kg = KingGuardPaletteId.ROYAL_CITADEL
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(kg.courtyardBg).border(1.5.dp, kg.kingGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(kg.keepColor, Offset(w * 0.34f, h * 0.34f), Size(w * 0.32f, h * 0.32f))
    drawCircle(kg.kingGold, w * 0.11f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(kg.p1Hero, w * 0.09f, Offset(w * 0.50f, h * 0.78f))
    drawCircle(kg.p2Hero, w * 0.09f, Offset(w * 0.50f, h * 0.22f))
    drawCircle(kg.enemyRed, w * 0.08f, Offset(w * 0.16f, h * 0.36f))
    drawCircle(kg.enemyRed, w * 0.08f, Offset(w * 0.84f, h * 0.64f))
  }
}

@Composable
private fun FiveCardMontyPreviewBadge(modifier: Modifier = Modifier) {
  val mt = MontyPaletteId.EMERALD_PARLOR
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(mt.feltTop).border(1.5.dp, mt.goldAccent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    for (i in 0..4) {
      val cx = w * (0.12f + i * 0.16f)
      val col = if (i == 2) Color(0xFFFFFBEB) else mt.cardBack
      drawRect(col, Offset(cx, h * 0.28f), Size(w * 0.13f, h * 0.44f))
    }
    drawCircle(mt.goldAccent, w * 0.06f, Offset(w * 0.505f, h * 0.50f))
  }
}

@Composable
private fun BossBarragePreviewBadge(modifier: Modifier = Modifier) {
  val bb = BossBarragePaletteId.CYBER_CITADEL
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(bb.arenaTop).border(1.5.dp, bb.bossCore, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(bb.bossArmor, Offset(w * 0.30f, h * 0.42f), Size(w * 0.40f, h * 0.16f))
    drawCircle(bb.bossCore, w * 0.09f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(bb.orbColor, w * 0.05f, Offset(w * 0.24f, h * 0.68f))
    drawCircle(bb.meteorColor, w * 0.05f, Offset(w * 0.74f, h * 0.64f))
    drawCircle(bb.orbColor, w * 0.05f, Offset(w * 0.34f, h * 0.30f))
    drawCircle(bb.p1Color, w * 0.09f, Offset(w * 0.50f, h * 0.84f))
    drawCircle(bb.p2Color, w * 0.09f, Offset(w * 0.50f, h * 0.16f))
  }
}

@Composable
private fun FloorDropPreviewBadge(modifier: Modifier = Modifier) {
  val fd = FloorDropPaletteId.TEMPLE_LAVA
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(fd.abyssBot).border(1.5.dp, fd.goldAccent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val cell = w / 3f
    for (r in 0..2) {
      for (c in 0..2) {
        val col =
          when {
            r == 1 && c == 1 -> fd.abyssTop
            (r + c) == 1 -> fd.tileWarn
            else -> fd.tileSolid
          }
        drawRect(col, Offset(c * cell + 3f, r * cell + 3f), Size(cell - 6f, cell - 6f))
      }
    }
    drawCircle(fd.p1Color, w * 0.10f, Offset(w * 0.18f, h * 0.82f))
    drawCircle(fd.p2Color, w * 0.10f, Offset(w * 0.82f, h * 0.18f))
  }
}

@Composable
private fun GuitarDuelPreviewBadge(modifier: Modifier = Modifier) {
  val gd = GuitarDuelPaletteId.ARENA_STAGE
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(gd.neckWood).border(1.5.dp, gd.goldAccent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val fretColors = listOf(Color(0xFF22C55E), Color(0xFFEF4444), Color(0xFFFACC15), Color(0xFF38BDF8))
    val laneW = w / 4f
    for (i in 0..3) {
      val cx = laneW * (i + 0.5f)
      drawLine(gd.fretMetal.copy(alpha = 0.7f), Offset(cx, 0f), Offset(cx, h), 2f)
      drawCircle(fretColors[i], w * 0.08f, Offset(cx, h * (0.24f + i * 0.14f)))
    }
    drawLine(Color.White.copy(alpha = 0.8f), Offset(0f, h * 0.80f), Offset(w, h * 0.80f), 2.5f)
  }
}

@Composable
private fun GateRush3DPreviewBadge(modifier: Modifier = Modifier) {
  val gr = GateRushPaletteId.SKY_CITADEL
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(gr.skyTop).border(1.5.dp, gr.stickGateColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    // 3D perspective bridge trapezoid
    val bridge =
      Path().apply {
        moveTo(w * 0.34f, h * 0.24f)
        lineTo(w * 0.66f, h * 0.24f)
        lineTo(w * 0.90f, h * 0.94f)
        lineTo(w * 0.10f, h * 0.94f)
        close()
      }
    drawPath(bridge, gr.deckColor)
    // Left green x2 gate & right red /2 gate
    drawRect(gr.goodGateColor.copy(alpha = 0.75f), Offset(w * 0.22f, h * 0.32f), Size(w * 0.26f, h * 0.24f))
    drawRect(gr.badGateColor.copy(alpha = 0.75f), Offset(w * 0.52f, h * 0.32f), Size(w * 0.26f, h * 0.24f))
    // 3D squad dots
    drawCircle(gr.p1Color, w * 0.08f, Offset(w * 0.36f, h * 0.78f))
    drawCircle(gr.p1Color, w * 0.06f, Offset(w * 0.26f, h * 0.84f))
    drawCircle(gr.stickGateColor, w * 0.06f, Offset(w * 0.45f, h * 0.84f))
  }
}

@Composable
private fun JumpRopePreviewBadge(modifier: Modifier = Modifier) {
  val jr = JumpRopePaletteId.SCHOOLYARD_BLACKTOP
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(jr.bgBot).border(1.5.dp, jr.ropeColor, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawRect(jr.courtTint, Offset(w * 0.08f, h * 0.68f), Size(w * 0.84f, h * 0.24f))
    val ropePath =
      Path().apply {
        moveTo(w * 0.14f, h * 0.48f)
        quadraticTo(w * 0.50f, h * 0.14f, w * 0.86f, h * 0.48f)
      }
    drawPath(ropePath, jr.ropeColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f))
    drawCircle(jr.p1Color, w * 0.10f, Offset(w * 0.36f, h * 0.54f))
    drawCircle(jr.p2Color, w * 0.10f, Offset(w * 0.64f, h * 0.62f))
  }
}

@Composable
private fun EggHuntPreviewBadge(modifier: Modifier = Modifier) {
  val eh = EggHuntPaletteId.SPRING_MEADOW
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(eh.meadowTint).border(1.5.dp, eh.goldAccent, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    drawCircle(eh.bushColor, w * 0.22f, Offset(w * 0.20f, h * 0.25f))
    drawCircle(eh.bushColor, w * 0.20f, Offset(w * 0.80f, h * 0.76f))
    // Revealed pastel & golden egg
    drawOval(Color(0xFFF472B6), Offset(w * 0.26f, h * 0.44f), Size(w * 0.18f, h * 0.24f))
    drawOval(eh.goldAccent, Offset(w * 0.58f, h * 0.26f), Size(w * 0.19f, h * 0.25f))
    // Proximity radar rings around P1 bunny
    drawCircle(Color(0xFFF97316).copy(alpha = 0.65f), w * 0.20f, Offset(w * 0.62f, h * 0.68f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
    drawCircle(eh.p1Color, w * 0.10f, Offset(w * 0.62f, h * 0.68f))
  }
}

@Composable
private fun SkeeballPreviewBadge(modifier: Modifier = Modifier) {
  val sk = SkeeballPaletteId.BOARDWALK_CLASSIC
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(sk.targetBoard).border(1.5.dp, sk.jackpotGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    // Wooden lower ramp
    drawRect(sk.laneWood, Offset(w * 0.20f, h * 0.62f), Size(w * 0.60f, h * 0.36f))
    // Concentric scoring rings (10/20/30/50)
    drawCircle(sk.ringBorder, w * 0.28f, Offset(w * 0.50f, h * 0.38f), style = Stroke(width = 2.5f))
    drawCircle(sk.ringBorder, w * 0.19f, Offset(w * 0.50f, h * 0.35f), style = Stroke(width = 2.2f))
    drawCircle(Color(0xFF0F172A), w * 0.10f, Offset(w * 0.50f, h * 0.32f))
    drawCircle(sk.jackpotGold, w * 0.10f, Offset(w * 0.50f, h * 0.32f), style = Stroke(width = 2f))
    // Twin corner 100pt pockets
    drawCircle(sk.jackpotGold, w * 0.08f, Offset(w * 0.20f, h * 0.20f))
    drawCircle(sk.jackpotGold, w * 0.08f, Offset(w * 0.80f, h * 0.20f))
    // Rolling ball
    drawCircle(sk.p1Color, w * 0.085f, Offset(w * 0.50f, h * 0.80f))
  }
}

@Composable
private fun LawnMowerPreviewBadge(modifier: Modifier = Modifier) {
  val lm = LawnMowerPaletteId.SUNNY_SUBURB
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(lm.tallGrass).border(1.5.dp, lm.accentGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    // Mowed swaths for P1 & P2
    drawRect(lm.mowedP1.copy(alpha = 0.72f), Offset(w * 0.12f, h * 0.48f), Size(w * 0.32f, h * 0.44f))
    drawRect(lm.mowedP2.copy(alpha = 0.72f), Offset(w * 0.56f, h * 0.10f), Size(w * 0.32f, h * 0.44f))
    // P1 & P2 Mowers
    drawRect(lm.p1Mower, Offset(w * 0.18f, h * 0.38f), Size(w * 0.20f, h * 0.22f))
    drawRect(lm.p2Mower, Offset(w * 0.62f, h * 0.46f), Size(w * 0.20f, h * 0.22f))
    // Turbo fuel can
    drawCircle(Color(0xFFEF4444), w * 0.08f, Offset(w * 0.50f, h * 0.50f))
    drawCircle(lm.accentGold, w * 0.08f, Offset(w * 0.50f, h * 0.50f), style = Stroke(width = 1.8f))
  }
}

@Composable
private fun ChessPreviewBadge(modifier: Modifier = Modifier) {
  val ch = ChessPaletteId.TOURNAMENT_WALNUT
  Canvas(modifier.clip(RoundedCornerShape(14.dp)).background(ch.frameWood).border(1.5.dp, ch.accentGold, RoundedCornerShape(14.dp))) {
    val w = size.width; val h = size.height
    val cell = w / 4f
    for (r in 0..3) {
      for (c in 0..3) {
        drawRect(
          color = if ((r + c) % 2 == 0) ch.lightSquare else ch.darkSquare,
          topLeft = Offset(c * cell, r * cell),
          size = Size(cell + 0.5f, cell + 0.5f),
        )
      }
    }
    // Stylized White King & Black Crown silhouette
    drawCircle(ch.whitePieceFill, w * 0.12f, Offset(w * 0.34f, h * 0.66f))
    drawCircle(ch.whitePieceStroke, w * 0.12f, Offset(w * 0.34f, h * 0.66f), style = Stroke(width = 2.2f))
    drawCircle(ch.blackPieceFill, w * 0.12f, Offset(w * 0.66f, h * 0.34f))
    drawCircle(ch.blackPieceStroke, w * 0.12f, Offset(w * 0.66f, h * 0.34f), style = Stroke(width = 2.2f))
    drawLine(ch.accentGold, Offset(w * 0.34f, h * 0.48f), Offset(w * 0.34f, h * 0.58f), 2.5f)
    drawLine(ch.accentGold, Offset(w * 0.29f, h * 0.53f), Offset(w * 0.39f, h * 0.53f), 2.5f)
  }
}

@Composable
private fun FlappyPreviewBadge(modifier: Modifier = Modifier) {
  val fl = FlappyPaletteId.SUNLIT_MEADOW
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(fl.skyTop, fl.skyBot)))
      .border(1.5.dp, fl.goldAccent, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // Ground strip
    drawRect(fl.groundTop, Offset(0f, h * 0.84f), Size(w, h * 0.16f))
    // Split pipe with Cyan P1 gap (top) and Rose P2 gap (bottom)
    val px = w * 0.54f
    val pw = w * 0.22f
    drawRect(fl.pipeFill, Offset(px, 0f), Size(pw, h * 0.16f))
    drawRect(fl.pipeFill, Offset(px, h * 0.42f), Size(pw, h * 0.14f))
    drawRect(fl.pipeFill, Offset(px, h * 0.78f), Size(pw, h * 0.08f))
    // Color-coded gap rims
    drawRect(fl.p1Color, Offset(px - 2f, h * 0.14f), Size(pw + 4f, h * 0.04f))
    drawRect(fl.p1Color, Offset(px - 2f, h * 0.40f), Size(pw + 4f, h * 0.04f))
    drawRect(fl.p2Color, Offset(px - 2f, h * 0.54f), Size(pw + 4f, h * 0.04f))
    drawRect(fl.p2Color, Offset(px - 2f, h * 0.76f), Size(pw + 4f, h * 0.04f))
    // Cyan P1 bird & Rose P2 bird
    drawCircle(fl.p1Color, w * 0.10f, Offset(w * 0.28f, h * 0.29f))
    drawCircle(Color.White, w * 0.035f, Offset(w * 0.32f, h * 0.26f))
    drawCircle(fl.p2Color, w * 0.10f, Offset(w * 0.28f, h * 0.65f))
    drawCircle(Color.White, w * 0.035f, Offset(w * 0.32f, h * 0.62f))
  }
}

@Composable
private fun CraftBenchPreviewBadge(modifier: Modifier = Modifier) {
  val cr = CraftPaletteId.OAK_WORKSHOP
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(cr.benchWood)
      .border(1.5.dp, cr.goldAccent, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    val pad = w * 0.11f
    val gridW = w - pad * 2f
    val cell = gridW / 3f
    // 3x3 Crafting Table grid
    for (r in 0..2) {
      for (c in 0..2) {
        val x = pad + c * cell
        val y = pad + r * cell
        drawRect(cr.slotBg, Offset(x + 1.5f, y + 1.5f), Size(cell - 3f, cell - 3f))
        drawRect(cr.slotBorder, Offset(x + 1.5f, y + 1.5f), Size(cell - 3f, cell - 3f), style = Stroke(width = 1.6f))
      }
    }
    // Diamond Pickaxe pattern inside the 3x3 slots: 3 diamonds across top + 2 sticks down center
    val diamond = Color(0xFF38BDF8)
    val stick = Color(0xFF92400E)
    for (c in 0..2) {
      val cx = pad + c * cell + cell * 0.5f
      val cy = pad + cell * 0.5f
      drawCircle(diamond, cell * 0.28f, Offset(cx, cy))
      drawCircle(Color(0xFFBAE6FD), cell * 0.12f, Offset(cx - cell * 0.07f, cy - cell * 0.07f))
    }
    for (r in 1..2) {
      val cx = pad + cell + cell * 0.5f
      val cy = pad + r * cell + cell * 0.5f
      drawLine(stick, Offset(cx - cell * 0.18f, cy + cell * 0.22f), Offset(cx + cell * 0.18f, cy - cell * 0.22f), strokeWidth = 4.2f)
    }
  }
}

@Composable
private fun ArcadeHoopsPreviewBadge(modifier: Modifier = Modifier) {
  val hp = HoopsPaletteId.BOARDWALK_NEON
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(hp.bgTop, hp.bgBot)))
      .border(1.5.dp, hp.ledAccent, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // Backboard
    drawRoundRect(
      color = Color.White.copy(alpha = 0.20f),
      topLeft = Offset(w * 0.16f, h * 0.10f),
      size = Size(w * 0.68f, h * 0.36f),
      cornerRadius = CornerRadius(6f, 6f),
    )
    drawRoundRect(
      color = Color.White.copy(alpha = 0.85f),
      topLeft = Offset(w * 0.16f, h * 0.10f),
      size = Size(w * 0.68f, h * 0.36f),
      cornerRadius = CornerRadius(6f, 6f),
      style = Stroke(width = 2f),
    )
    // Shooter's square
    drawRect(hp.rimColor, Offset(w * 0.36f, h * 0.24f), Size(w * 0.28f, h * 0.18f), style = Stroke(width = 1.8f))
    // Rim & net
    drawLine(hp.rimColor, Offset(w * 0.30f, h * 0.44f), Offset(w * 0.70f, h * 0.44f), strokeWidth = 3.5f)
    drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.34f, h * 0.45f), Offset(w * 0.42f, h * 0.60f), strokeWidth = 1.4f)
    drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.66f, h * 0.45f), Offset(w * 0.58f, h * 0.60f), strokeWidth = 1.4f)
    drawLine(Color.White.copy(alpha = 0.75f), Offset(w * 0.50f, h * 0.45f), Offset(w * 0.50f, h * 0.60f), strokeWidth = 1.4f)
    // Sweeping aim arrow + basketball at bottom
    drawLine(hp.p1Color, Offset(w * 0.50f, h * 0.78f), Offset(w * 0.64f, h * 0.58f), strokeWidth = 3f)
    drawCircle(hp.ballOrange, w * 0.12f, Offset(w * 0.50f, h * 0.81f))
    drawCircle(Color(0xFF431407), w * 0.12f, Offset(w * 0.50f, h * 0.81f), style = Stroke(width = 1.6f))
  }
}

@Composable
private fun CoinPusherPreviewBadge(modifier: Modifier = Modifier) {
  val cp = CoinPusherPaletteId.BOARDWALK_GOLD
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(cp.cabinetTop, cp.deckSurface)))
      .border(1.5.dp, cp.coinGold, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // 3D pusher shelf lip
    drawRect(cp.shelfMetal, Offset(w * 0.10f, h * 0.14f), Size(w * 0.80f, h * 0.16f))
    drawRect(cp.shelfLip, Offset(w * 0.10f, h * 0.28f), Size(w * 0.80f, h * 0.08f))
    // 3D Coin Tower on left
    for (i in 0..4) {
      val cy = h * 0.72f - i * (h * 0.07f)
      drawOval(cp.coinRim, Offset(w * 0.14f, cy + 2f), Size(w * 0.28f, h * 0.15f))
      drawOval(cp.coinGold, Offset(w * 0.14f, cy), Size(w * 0.28f, h * 0.15f))
    }
    // Foil Prize Card on right
    drawRoundRect(Color(0xFFEF4444), Offset(w * 0.52f, h * 0.48f), Size(w * 0.34f, h * 0.26f), CornerRadius(5f, 5f))
    drawRoundRect(Color.White, Offset(w * 0.52f, h * 0.48f), Size(w * 0.34f, h * 0.26f), CornerRadius(5f, 5f), style = Stroke(1.8f))
    // Front gold prize lip
    drawRect(cp.shelfLip, Offset(0f, h * 0.84f), Size(w, h * 0.16f))
  }
}

@Composable
private fun WhackMolePreviewBadge(modifier: Modifier = Modifier) {
  val wm = WhackPaletteId.CARNIVAL_MEADOW
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(wm.turfTop, wm.turfBot)))
      .border(1.5.dp, wm.accentGold, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // Burrow rim & hole
    drawOval(wm.holeRim, Offset(w * 0.14f, h * 0.62f), Size(w * 0.72f, h * 0.28f))
    drawOval(wm.holeDark, Offset(w * 0.20f, h * 0.66f), Size(w * 0.60f, h * 0.20f))
    // Cute cartoon mole popping up with golden crown!
    drawRoundRect(wm.moleFur, Offset(w * 0.27f, h * 0.24f), Size(w * 0.46f, h * 0.52f), CornerRadius(w * 0.23f, w * 0.23f))
    drawCircle(Color.White, w * 0.055f, Offset(w * 0.41f, h * 0.40f))
    drawCircle(Color.White, w * 0.055f, Offset(w * 0.59f, h * 0.40f))
    drawCircle(Color.Black, w * 0.028f, Offset(w * 0.41f, h * 0.40f))
    drawCircle(Color.Black, w * 0.028f, Offset(w * 0.59f, h * 0.40f))
    drawOval(Color(0xFFF43F5E), Offset(w * 0.43f, h * 0.49f), Size(w * 0.14f, h * 0.08f))
    // Golden crown
    drawRect(wm.accentGold, Offset(w * 0.36f, h * 0.15f), Size(w * 0.28f, h * 0.10f))
  }
}

@Composable
private fun HangmanPreviewBadge(modifier: Modifier = Modifier) {
  val hm = HangmanPaletteId.CHALKBOARD_CLASSIC
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(hm.boardSurface, hm.bgBottom)))
      .border(1.5.dp, hm.accentGold, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // Gallows frame
    drawLine(hm.gallowsWood, Offset(w * 0.16f, h * 0.84f), Offset(w * 0.72f, h * 0.84f), strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(hm.gallowsWood, Offset(w * 0.28f, h * 0.84f), Offset(w * 0.28f, h * 0.18f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    drawLine(hm.gallowsWood, Offset(w * 0.28f, h * 0.18f), Offset(w * 0.64f, h * 0.18f), strokeWidth = 4.5f, cap = StrokeCap.Round)
    drawLine(hm.accentGold, Offset(w * 0.64f, h * 0.18f), Offset(w * 0.64f, h * 0.30f), strokeWidth = 3f)
    // Stickman
    drawCircle(hm.inkPrimary, w * 0.085f, Offset(w * 0.64f, h * 0.38f), style = Stroke(3.2f))
    drawLine(hm.inkPrimary, Offset(w * 0.64f, h * 0.465f), Offset(w * 0.64f, h * 0.66f), strokeWidth = 3.2f, cap = StrokeCap.Round)
    drawLine(hm.inkPrimary, Offset(w * 0.64f, h * 0.52f), Offset(w * 0.52f, h * 0.60f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(hm.inkPrimary, Offset(w * 0.64f, h * 0.52f), Offset(w * 0.76f, h * 0.60f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(hm.inkPrimary, Offset(w * 0.64f, h * 0.66f), Offset(w * 0.54f, h * 0.78f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(hm.inkPrimary, Offset(w * 0.64f, h * 0.66f), Offset(w * 0.74f, h * 0.78f), strokeWidth = 3f, cap = StrokeCap.Round)
  }
}

@Composable
private fun WheelFortunePreviewBadge(modifier: Modifier = Modifier) {
  val wf = WheelPaletteId.PRIMETIME_GOLD
  val badgeShape = RoundedCornerShape(14.dp)
  Box(
    modifier =
      modifier
        .clip(badgeShape)
        .background(Brush.verticalGradient(listOf(wf.stageSurface, wf.bgBottom)))
        .border(
          width = 1.8.dp,
          brush = Brush.linearGradient(listOf(wf.goldHighlight, wf.accentGold, wf.goldDeep)),
          shape = badgeShape,
        ),
  ) {
    androidx.compose.foundation.Image(
      painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_wheel_hero_banner_1797384677077),
      contentDescription = "Fortune Wheel 3D Badge",
      contentScale = androidx.compose.ui.layout.ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    // Subtle top gloss bevel highlight
    Box(
      modifier =
        Modifier
          .fillMaxWidth()
          .height(22.dp)
          .align(Alignment.TopCenter)
          .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent))),
    )
  }
}

@Composable
private fun AsteroidsPreviewBadge(modifier: Modifier = Modifier) {
  val ast = AsteroidsPaletteId.VECTOR_NEON
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(ast.spaceTop, ast.spaceBottom)))
      .border(1.5.dp, ast.p1Color, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // Jagged asteroid polygon
    val rock =
      Path().apply {
        moveTo(w * 0.52f, h * 0.16f)
        lineTo(w * 0.78f, h * 0.24f)
        lineTo(w * 0.84f, h * 0.48f)
        lineTo(w * 0.66f, h * 0.60f)
        lineTo(w * 0.44f, h * 0.52f)
        lineTo(w * 0.38f, h * 0.30f)
        close()
      }
    drawPath(rock, ast.rockFill)
    drawPath(rock, ast.rockStroke, style = Stroke(2.4f))
    // Laser beam from P1 ship
    drawLine(ast.p1Color, Offset(w * 0.28f, h * 0.72f), Offset(w * 0.52f, h * 0.46f), strokeWidth = 3f, cap = StrokeCap.Round)
    // P1 cyan ship (bottom-left)
    val p1 =
      Path().apply {
        moveTo(w * 0.32f, h * 0.66f)
        lineTo(w * 0.14f, h * 0.80f)
        lineTo(w * 0.22f, h * 0.82f)
        lineTo(w * 0.28f, h * 0.88f)
        close()
      }
    drawPath(p1, ast.p1Color.copy(alpha = 0.35f))
    drawPath(p1, ast.p1Color, style = Stroke(2.4f))
    // P2 magenta ship (bottom-right)
    val p2 =
      Path().apply {
        moveTo(w * 0.72f, h * 0.68f)
        lineTo(w * 0.88f, h * 0.82f)
        lineTo(w * 0.79f, h * 0.82f)
        lineTo(w * 0.74f, h * 0.89f)
        close()
      }
    drawPath(p2, ast.p2Color.copy(alpha = 0.35f))
    drawPath(p2, ast.p2Color, style = Stroke(2.4f))
  }
}

@Composable
private fun BalloonBowPreviewBadge(modifier: Modifier = Modifier) {
  val bp = BalloonPaletteId.CARNIVAL_FAIR
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(bp.skyTop, bp.skyBottom)))
      .border(1.5.dp, bp.goldAccent, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // Left recurve bow
    val bow =
      Path().apply {
        moveTo(w * 0.18f, h * 0.24f)
        quadraticTo(w * 0.34f, h * 0.50f, w * 0.18f, h * 0.78f)
      }
    drawPath(bow, bp.bowWood, style = Stroke(width = 4.2f, cap = StrokeCap.Round))
    drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.18f, h * 0.24f), Offset(w * 0.18f, h * 0.78f), strokeWidth = 1.6f)
    // Flying arrow
    drawLine(Color(0xFFFEF3C7), Offset(w * 0.16f, h * 0.52f), Offset(w * 0.54f, h * 0.42f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    // Rising colored balloons on right
    drawOval(BalloonKind.RED.fillColor, Offset(w * 0.48f, h * 0.50f), Size(w * 0.22f, h * 0.27f))
    drawOval(BalloonKind.GOLD.fillColor, Offset(w * 0.62f, h * 0.18f), Size(w * 0.18f, h * 0.22f))
    drawOval(BalloonKind.PURPLE.fillColor, Offset(w * 0.74f, h * 0.42f), Size(w * 0.19f, h * 0.24f))
    drawLine(Color.White.copy(alpha = 0.6f), Offset(w * 0.59f, h * 0.77f), Offset(w * 0.59f, h * 0.90f), strokeWidth = 1.2f)
    drawLine(Color.White.copy(alpha = 0.6f), Offset(w * 0.71f, h * 0.40f), Offset(w * 0.71f, h * 0.53f), strokeWidth = 1.2f)
  }
}

@Composable
private fun PongPreviewBadge(modifier: Modifier = Modifier) {
  val pp = PongPaletteId.CYBER_ARENA
  Canvas(
    modifier
      .clip(RoundedCornerShape(14.dp))
      .background(Brush.verticalGradient(listOf(pp.arenaTop, pp.arenaBottom)))
      .border(1.5.dp, pp.p1Color, RoundedCornerShape(14.dp)),
  ) {
    val w = size.width; val h = size.height
    // Center dashed line & ring
    drawLine(pp.courtLine.copy(alpha = 0.35f), Offset(w * 0.12f, h * 0.5f), Offset(w * 0.88f, h * 0.5f), strokeWidth = 2f)
    drawCircle(pp.courtLine.copy(alpha = 0.35f), radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(2f))
    // Top P2 coral paddle
    drawRoundRect(
      color = pp.p2Color,
      topLeft = Offset(w * 0.38f, h * 0.16f),
      size = Size(w * 0.38f, h * 0.09f),
      cornerRadius = CornerRadius(6f, 6f),
    )
    // Bottom P1 cyan paddle
    drawRoundRect(
      color = pp.p1Color,
      topLeft = Offset(w * 0.20f, h * 0.76f),
      size = Size(w * 0.40f, h * 0.09f),
      cornerRadius = CornerRadius(6f, 6f),
    )
    // Ball trail + glowing core
    drawCircle(pp.goldAccent.copy(alpha = 0.25f), radius = w * 0.06f, center = Offset(w * 0.46f, h * 0.56f))
    drawCircle(pp.goldAccent.copy(alpha = 0.48f), radius = w * 0.075f, center = Offset(w * 0.54f, h * 0.47f))
    drawCircle(Color.White, radius = w * 0.09f, center = Offset(w * 0.62f, h * 0.38f))
  }
}
