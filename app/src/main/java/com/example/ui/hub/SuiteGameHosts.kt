package com.example.ui.hub

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsHockey
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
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
import com.example.suite.sports.BilliardsGameHost
import com.example.suite.sports.Darts501GameHost
import com.example.suite.sports.SumoPushGameHost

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
    else -> onBackToPicker()
  }
}

/**
 * Stylized vector mini-preview badge rendered on Arcade Hub picker cards for each suite game.
 */
@Composable
fun SuitePreviewBadge(
  game: ArcadeGame,
  accent: Color,
  secondary: Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .background(
          Brush.linearGradient(
            listOf(Color(0xFF0F172A), accent.copy(alpha = 0.28f), Color(0xFF020617)),
          ),
        )
        .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      when (game) {
        ArcadeGame.BRICK_BREAKER -> {
          val colors = listOf(accent, secondary, Color(0xFFFACC15), Color(0xFF34D399))
          val pad = w * 0.12f
          val bw = (w - pad * 2 - 9f) / 4f
          val bh = h * 0.11f
          for (r in 0..2) {
            for (c in 0..3) {
              drawRoundRect(
                color = colors[(r + c) % colors.size],
                topLeft = Offset(pad + c * (bw + 3f), h * 0.16f + r * (bh + 3f)),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(4f, 4f),
              )
            }
          }
          drawCircle(Color.White, radius = w * 0.06f, center = Offset(w * 0.56f, h * 0.60f))
          drawRoundRect(
            color = accent,
            topLeft = Offset(w * 0.28f, h * 0.78f),
            size = Size(w * 0.44f, h * 0.09f),
            cornerRadius = CornerRadius(10f, 10f),
          )
        }
        ArcadeGame.LIGHT_CYCLES -> {
          val p1 = Path().apply {
            moveTo(w * 0.14f, h * 0.78f)
            lineTo(w * 0.14f, h * 0.34f)
            lineTo(w * 0.55f, h * 0.34f)
            lineTo(w * 0.55f, h * 0.62f)
          }
          val p2 = Path().apply {
            moveTo(w * 0.86f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.68f)
            lineTo(w * 0.42f, h * 0.68f)
            lineTo(w * 0.42f, h * 0.46f)
          }
          drawPath(p1, color = accent, style = Stroke(width = 6f, cap = StrokeCap.Round))
          drawPath(p2, color = secondary, style = Stroke(width = 6f, cap = StrokeCap.Round))
          drawCircle(Color.White, radius = 5f, center = Offset(w * 0.55f, h * 0.62f))
          drawCircle(Color.White, radius = 5f, center = Offset(w * 0.42f, h * 0.46f))
        }
        ArcadeGame.AIR_HOCKEY -> {
          drawLine(accent.copy(alpha = 0.5f), Offset(w * 0.1f, h * 0.5f), Offset(w * 0.9f, h * 0.5f), strokeWidth = 3f)
          drawCircle(accent.copy(alpha = 0.5f), radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(3f))
          drawCircle(accent, radius = w * 0.13f, center = Offset(w * 0.34f, h * 0.72f))
          drawCircle(secondary, radius = w * 0.13f, center = Offset(w * 0.68f, h * 0.28f))
          drawCircle(Color.White, radius = w * 0.08f, center = Offset(w * 0.52f, h * 0.50f))
        }
        ArcadeGame.PINBALL -> {
          drawCircle(accent, radius = w * 0.13f, center = Offset(w * 0.35f, h * 0.30f))
          drawCircle(secondary, radius = w * 0.11f, center = Offset(w * 0.66f, h * 0.28f))
          drawCircle(Color(0xFFFACC15), radius = w * 0.10f, center = Offset(w * 0.52f, h * 0.50f))
          drawLine(Color.White, Offset(w * 0.20f, h * 0.72f), Offset(w * 0.45f, h * 0.84f), strokeWidth = 8f, cap = StrokeCap.Round)
          drawLine(Color.White, Offset(w * 0.80f, h * 0.72f), Offset(w * 0.55f, h * 0.84f), strokeWidth = 8f, cap = StrokeCap.Round)
          drawCircle(Color(0xFFE2E8F0), radius = w * 0.06f, center = Offset(w * 0.62f, h * 0.66f))
        }
        ArcadeGame.MAZE_CHOMP -> {
          drawArc(
            color = Color(0xFFFACC15),
            startAngle = 35f,
            sweepAngle = 290f,
            useCenter = true,
            topLeft = Offset(w * 0.16f, h * 0.24f),
            size = Size(w * 0.46f, h * 0.46f),
          )
          drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.68f, h * 0.47f))
          drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.84f, h * 0.47f))
          drawCircle(Color(0xFF0F172A), radius = w * 0.035f, center = Offset(w * 0.42f, h * 0.34f))
        }
        ArcadeGame.REVERSI -> {
          val cells = listOf(
            Triple(0, 0, Color(0xFF10B981)),
            Triple(1, 0, Color.White),
            Triple(0, 1, Color.White),
            Triple(1, 1, Color(0xFF020617)),
          )
          val sz = w * 0.32f
          for ((cx, cy, col) in cells) {
            drawRoundRect(
              color = Color(0xFF065F46),
              topLeft = Offset(w * 0.16f + cx * (sz + 4f), h * 0.16f + cy * (sz + 4f)),
              size = Size(sz, sz),
              cornerRadius = CornerRadius(6f, 6f),
            )
            drawCircle(
              color = if (col == Color(0xFF10B981)) Color(0xFF020617) else col,
              radius = sz * 0.36f,
              center = Offset(w * 0.16f + cx * (sz + 4f) + sz / 2f, h * 0.16f + cy * (sz + 4f) + sz / 2f),
            )
          }
        }
        ArcadeGame.DICE_ROYALE -> {
          drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(w * 0.22f, h * 0.22f),
            size = Size(w * 0.56f, h * 0.56f),
            cornerRadius = CornerRadius(12f, 12f),
          )
          val pips = listOf(0.36f to 0.36f, 0.64f to 0.36f, 0.50f to 0.50f, 0.36f to 0.64f, 0.64f to 0.64f)
          for ((px, py) in pips) {
            drawCircle(Color(0xFF0F172A), radius = w * 0.055f, center = Offset(w * px, h * py))
          }
        }
        ArcadeGame.TOWER_STACK -> {
          val tiers = listOf(0.76f to 0.64f, 0.58f to 0.54f, 0.40f to 0.44f, 0.22f to 0.34f)
          val cols = listOf(secondary, accent, Color(0xFFFACC15), Color(0xFF34D399))
          tiers.forEachIndexed { idx, (topFrac, widthFrac) ->
            drawRoundRect(
              color = cols[idx],
              topLeft = Offset((w - w * widthFrac) / 2f, h * topFrac),
              size = Size(w * widthFrac, h * 0.13f),
              cornerRadius = CornerRadius(5f, 5f),
            )
          }
        }
        ArcadeGame.SNAKE_ARENA -> {
          val pts = listOf(0.22f to 0.72f, 0.40f to 0.72f, 0.56f to 0.72f, 0.56f to 0.52f, 0.56f to 0.34f)
          pts.forEachIndexed { i, (px, py) ->
            drawRoundRect(
              color = if (i == pts.lastIndex) Color(0xFF86EFAC) else accent,
              topLeft = Offset(w * px - 7f, h * py - 7f),
              size = Size(14f, 14f),
              cornerRadius = CornerRadius(4f, 4f),
            )
          }
          drawCircle(secondary, radius = w * 0.08f, center = Offset(w * 0.78f, h * 0.34f))
        }
        ArcadeGame.BILLIARDS -> {
          drawCircle(Color(0xFF065F46), radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f))
          drawCircle(Color.White, radius = w * 0.11f, center = Offset(w * 0.36f, h * 0.62f))
          drawCircle(Color(0xFF0F172A), radius = w * 0.12f, center = Offset(w * 0.62f, h * 0.38f))
          drawCircle(secondary, radius = w * 0.05f, center = Offset(w * 0.62f, h * 0.38f))
        }
        ArcadeGame.DARTS_501 -> {
          drawCircle(accent, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(8f))
          drawCircle(Color(0xFFF8FAFC), radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(7f))
          drawCircle(secondary, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f))
          drawCircle(accent, radius = w * 0.07f, center = Offset(w * 0.5f, h * 0.5f))
        }
        ArcadeGame.SUMO_PUSH -> {
          drawCircle(Color(0xFFF59E0B), radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(6f))
          drawCircle(accent, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.36f))
          drawCircle(secondary, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.64f))
        }
        ArcadeGame.MANCALA -> {
          val cols = listOf(0.24f, 0.50f, 0.76f)
          cols.forEach { cx ->
            drawCircle(accent, radius = w * 0.10f, center = Offset(w * cx, h * 0.34f))
            drawCircle(secondary, radius = w * 0.10f, center = Offset(w * cx, h * 0.66f))
          }
        }
        ArcadeGame.PIPE_FLOW -> {
          drawLine(accent, Offset(0f, h * 0.34f), Offset(w * 0.5f, h * 0.34f), 10f, StrokeCap.Round)
          drawLine(accent, Offset(w * 0.5f, h * 0.34f), Offset(w * 0.5f, h * 0.68f), 10f, StrokeCap.Round)
          drawLine(secondary, Offset(w * 0.5f, h * 0.68f), Offset(w, h * 0.68f), 10f, StrokeCap.Round)
          drawCircle(Color.White, 7f, Offset(w * 0.5f, h * 0.34f))
          drawCircle(Color.White, 7f, Offset(w * 0.5f, h * 0.68f))
        }
        ArcadeGame.TUG_OF_WAR -> {
          drawLine(Color(0xFFFDE68A), Offset(w * 0.5f, h * 0.12f), Offset(w * 0.5f, h * 0.88f), 8f, StrokeCap.Round)
          drawCircle(accent, 11f, Offset(w * 0.5f, h * 0.50f))
          drawCircle(secondary, 6f, Offset(w * 0.5f, h * 0.50f))
        }
        else -> {
          drawCircle(accent.copy(alpha = 0.22f), radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f))
          drawCircle(secondary.copy(alpha = 0.55f), radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(3f))
        }
      }
    }

    val icon =
      when (game) {
        ArcadeGame.SLOT_CAR -> Icons.Filled.Speed
        ArcadeGame.BUMPER_ARENA -> Icons.Filled.DirectionsCar
        ArcadeGame.HILL_CLIMB -> Icons.Filled.Terrain
        ArcadeGame.BATTLESHIP -> Icons.Filled.Radar
        ArcadeGame.WORD_BLITZ -> Icons.Filled.GridView
        ArcadeGame.BUZZER_TRIVIA -> Icons.Filled.Quiz
        ArcadeGame.BOMB_SQUAD -> Icons.Filled.Warning
        ArcadeGame.AIR_HOCKEY -> Icons.Filled.SportsHockey
        ArcadeGame.MISSILE_COMMAND -> Icons.Filled.RocketLaunch
        ArcadeGame.CENTIPEDE -> Icons.Filled.SportsEsports
        ArcadeGame.DRIFT_GP -> Icons.Filled.DirectionsCar
        ArcadeGame.SUBMARINE_RUN -> Icons.Filled.DirectionsBoat
        ArcadeGame.BLACKJACK -> Icons.Filled.Style
        ArcadeGame.WILD_STACK -> Icons.Filled.Layers
        ArcadeGame.MERGE_2048 -> Icons.Filled.Grid4x4
        ArcadeGame.SUDOKU_BLITZ -> Icons.Filled.GridOn
        else -> null
      }
    if (icon != null) {
      val contentDesc =
        when (game) {
          ArcadeGame.SLOT_CAR -> "Slot Car Turbo badge"
          ArcadeGame.BUMPER_ARENA -> "Bumper Knockoff badge"
          ArcadeGame.HILL_CLIMB -> "Hill Climb Rally badge"
          ArcadeGame.BATTLESHIP -> "Battleship Radar badge"
          ArcadeGame.WORD_BLITZ -> "Word Blitz badge"
          ArcadeGame.BUZZER_TRIVIA -> "Buzzer Trivia badge"
          ArcadeGame.BOMB_SQUAD -> "Bomb Squad badge"
          ArcadeGame.AIR_HOCKEY -> "Air Hockey badge"
          ArcadeGame.MISSILE_COMMAND -> "Missile Command badge"
          ArcadeGame.CENTIPEDE -> "Centipede Blaster badge"
          ArcadeGame.DRIFT_GP -> "Drift GP badge"
          ArcadeGame.SUBMARINE_RUN -> "Submarine Run badge"
          ArcadeGame.BLACKJACK -> "Blackjack 21 badge"
          ArcadeGame.WILD_STACK -> "Wild Stack badge"
          ArcadeGame.MERGE_2048 -> "2048 Merge badge"
          ArcadeGame.SUDOKU_BLITZ -> "Sudoku Blitz badge"
          else -> "Arcade game badge"
        }
      Icon(
        imageVector = icon,
        contentDescription = contentDesc,
        tint = if (game == ArcadeGame.BOMB_SQUAD) Color(0xFFFDE047) else Color.White,
        modifier = Modifier.size(34.dp),
      )
    } else if (
      game == ArcadeGame.BRICK_BREAKER || game == ArcadeGame.LIGHT_CYCLES || game == ArcadeGame.PINBALL ||
      game == ArcadeGame.MAZE_CHOMP || game == ArcadeGame.REVERSI || game == ArcadeGame.DICE_ROYALE ||
      game == ArcadeGame.TOWER_STACK || game == ArcadeGame.SNAKE_ARENA || game == ArcadeGame.BILLIARDS ||
      game == ArcadeGame.DARTS_501 || game == ArcadeGame.SUMO_PUSH || game == ArcadeGame.MANCALA ||
      game == ArcadeGame.PIPE_FLOW || game == ArcadeGame.TUG_OF_WAR
    ) {
      // Drawn purely via Canvas above
    } else {
      Icon(
        imageVector = Icons.Filled.SportsEsports,
        contentDescription = "Arcade game badge",
        tint = accent,
        modifier = Modifier.size(34.dp),
      )
    }
  }
}
