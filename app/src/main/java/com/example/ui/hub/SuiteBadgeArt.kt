package com.example.ui.hub

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArcadeGame
import com.example.suite.coop.CoopArtKit
import kotlin.math.cos
import kotlin.math.sin

/**
 * Glossy App Store-style icon tile for all 42 Arcade Suite games.
 * Co-op badges invoke [CoopArtKit] directly so every icon matches live gameplay art.
 * Earlier suite badges render rich, shaded Canvas mini-scenes matching each game board.
 */
@Composable
fun SuiteBadgeTile(
  game: ArcadeGame,
  accent: Color,
  secondary: Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .background(suiteBadgeBg(game, accent, secondary))
        .border(1.75.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        .semantics { contentDescription = "${game.name} game icon" },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawSuiteBadgeArt(game, accent, secondary)
      // Subtle top glossy App Store specular sheen
      drawRoundRect(
        brush =
          Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.04f), Color.Transparent),
            startY = 0f,
            endY = size.height * 0.48f,
          ),
        topLeft = Offset(0f, 0f),
        size = Size(size.width, size.height * 0.48f),
        cornerRadius = CornerRadius(size.width * 0.22f, size.width * 0.22f),
      )
    }

    // Ultra-crisp typographic accents strictly for games whose live boards display numbers/letters
    when (game) {
      ArcadeGame.WORD_BLITZ -> {
        Box(
          Modifier.padding(bottom = 6.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text("W", color = Color(0xFF451A03), fontWeight = FontWeight.Black, fontSize = 22.sp)
        }
      }
      ArcadeGame.MERGE_2048 -> {
        Box(Modifier.padding(bottom = 2.dp), contentAlignment = Alignment.Center) {
          Text("2048", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
      }
      ArcadeGame.BLACKJACK -> {
        Box(Modifier.padding(start = 10.dp), contentAlignment = Alignment.Center) {
          Text("21", color = Color(0xFF991B1B), fontWeight = FontWeight.Black, fontSize = 16.sp)
        }
      }
      ArcadeGame.BUZZER_TRIVIA -> {
        Box(Modifier.padding(bottom = 3.dp), contentAlignment = Alignment.Center) {
          Text("?", color = Color(0xFF451A03), fontWeight = FontWeight.Black, fontSize = 26.sp)
        }
      }
      ArcadeGame.SUDOKU_BLITZ -> {
        Text("9", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 16.sp)
      }
      else -> Unit
    }
  }
}

private fun suiteBadgeBg(game: ArcadeGame, accent: Color, secondary: Color): Brush =
  when (game) {
    ArcadeGame.CANOE_RAPIDS -> Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF0C4A6E)))
    ArcadeGame.ROBOT_WALK -> Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0EA5E9), Color(0xFF15803D)))
    ArcadeGame.PARACHUTE_CATCH -> Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0xFF38BDF8)))
    ArcadeGame.BALLOON_KEEPY -> Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFFBAE6FD), Color(0xFF4ADE80)))
    ArcadeGame.COASTER_BALANCE -> Brush.verticalGradient(listOf(Color(0xFF312E81), Color(0xFFDB2777), Color(0xFFF59E0B)))
    ArcadeGame.ICE_CREAM_STACK -> Brush.verticalGradient(listOf(Color(0xFFFDF2F8), Color(0xFFFCE7F3), Color(0xFFF0ABFC)))
    ArcadeGame.FIREWORKS_FINALE -> Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF1E1B4B), Color(0xFF4C1D95)))
    ArcadeGame.SNACK_TOSS -> Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFFFEF3C7), Color(0xFFD97706)))
    ArcadeGame.GHOST_FLASHLIGHT -> Brush.verticalGradient(listOf(Color(0xFF0F0720), Color(0xFF2E1065), Color(0xFF090414)))
    ArcadeGame.TRAIN_BRIDGE -> Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0xFF78350F)))
    ArcadeGame.TANDEM_SUB -> Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF0369A1), Color(0xFF082F49)))
    ArcadeGame.PARADE_BAND -> Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF6B21A8), Color(0xFF170B29)))
    ArcadeGame.BLIND_MAZE_GUIDE -> Brush.verticalGradient(listOf(Color(0xFF15803D), Color(0xFF16A34A), Color(0xFF052E16)))
    ArcadeGame.SAFE_CRACKER -> Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A)))
    ArcadeGame.BUBBLE_CARRIER -> Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF1D4ED8), Color(0xFF0C4A6E)))
    ArcadeGame.METAL_DETECTOR -> Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFB45309)))
    ArcadeGame.BOOK_SQUIRM -> Brush.verticalGradient(listOf(Color(0xFF4C1D95), Color(0xFF78350F), Color(0xFF1F1638)))
    ArcadeGame.HEX_HEAT -> Brush.verticalGradient(listOf(Color(0xFFEA580C), Color(0xFF991B1B), Color(0xFF450A0A)))
    ArcadeGame.FLAG_FAKEOUT -> Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8), Color(0xFF15803D)))
    ArcadeGame.SPRINT_MASH -> Brush.verticalGradient(listOf(Color(0xFFB91C1C), Color(0xFF991B1B), Color(0xFF450A0A)))
    ArcadeGame.CRITTER_COUNT -> Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF7DD3FC), Color(0xFF4ADE80)))
    ArcadeGame.FACE_MIRROR -> Brush.verticalGradient(listOf(Color(0xFF6B21A8), Color(0xFF3B0764)))
    ArcadeGame.MICRO_BLITZ -> Brush.verticalGradient(listOf(Color(0xFF881337), Color(0xFF1E1B4B)))
    ArcadeGame.BILLIARDS, ArcadeGame.REVERSI, ArcadeGame.BLACKJACK ->
      Brush.verticalGradient(listOf(Color(0xFF047857), Color(0xFF065F46), Color(0xFF064E3B)))
    ArcadeGame.MANCALA -> Brush.verticalGradient(listOf(Color(0xFFB45309), Color(0xFF78350F), Color(0xFF451A03)))
    ArcadeGame.HILL_CLIMB -> Brush.verticalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFF15803D)))
    ArcadeGame.SUBMARINE_RUN -> Brush.verticalGradient(listOf(Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF082F49)))
    ArcadeGame.DRIFT_GP, ArcadeGame.SLOT_CAR -> Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B), Color(0xFF0F172A)))
    ArcadeGame.SUMO_PUSH -> Brush.verticalGradient(listOf(Color(0xFFD97706), Color(0xFF92400E), Color(0xFF451A03)))
    ArcadeGame.MERGE_2048 -> Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFEA580C)))
    ArcadeGame.WORD_BLITZ -> Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFF451A03)))
    ArcadeGame.BUZZER_TRIVIA -> Brush.verticalGradient(listOf(Color(0xFF7C3AED), Color(0xFF4C1D95)))
    ArcadeGame.BOMB_SQUAD -> Brush.verticalGradient(listOf(Color(0xFF7F1D1D), Color(0xFF1E293B)))
    ArcadeGame.SUDOKU_BLITZ -> Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7)))
    else -> Brush.linearGradient(listOf(Color(0xFF1E293B), accent.copy(alpha = 0.36f), secondary.copy(alpha = 0.22f), Color(0xFF020617)))
  }

private fun DrawScope.drawSuiteBadgeArt(game: ArcadeGame, accent: Color, secondary: Color) {
  val w = size.width
  val h = size.height
  val s = w / 160f

  when (game) {
    // ── 12 Amusement-Park Co-op Games (100% shared CoopArtKit!) ─────────────
    ArcadeGame.CANOE_RAPIDS -> with(CoopArtKit) {
      drawLine(Color(0xFF7DD3FC).copy(alpha = 0.45f), Offset(w * 0.22f, 0f), Offset(w * 0.22f, h), 4f * s)
      drawLine(Color(0xFF7DD3FC).copy(alpha = 0.35f), Offset(w * 0.80f, 0f), Offset(w * 0.80f, h), 4f * s)
      drawRubberDuck(Offset(w * 0.78f, h * 0.28f), 17f * s)
      drawCanoeBoat(Offset(w * 0.46f, h * 0.56f), 0.92f * s, -12f)
    }
    ArcadeGame.ROBOT_WALK -> with(CoopArtKit) {
      drawCloud(Offset(w * 0.22f, h * 0.18f), 0.55f * s, 0.75f)
      drawRect(Color(0xFF22C55E), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
      drawMascotRobot(Offset(w * 0.50f, h * 0.60f), 0.68f * s, leftLift = -8f, rightLift = 6f, wobbleDeg = -4f)
    }
    ArcadeGame.PARACHUTE_CATCH -> with(CoopArtKit) {
      drawCloud(Offset(w * 0.78f, h * 0.22f), 0.5f * s, 0.72f)
      drawParachutePrize(Offset(w * 0.50f, h * 0.42f), 1.15f * s, Color(0xFFEF4444))
      drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFFFACC15), Color(0xFFF59E0B))), Offset(w * 0.16f, h * 0.80f), Size(w * 0.68f, h * 0.11f), CornerRadius(8f * s))
    }
    ArcadeGame.BALLOON_KEEPY -> with(CoopArtKit) {
      drawCloud(Offset(w * 0.22f, h * 0.24f), 0.48f * s, 0.7f)
      drawGlossyBalloon(Offset(w * 0.36f, h * 0.40f), 32f * s, Color(0xFFEC4899))
      drawGlossyBalloon(Offset(w * 0.68f, h * 0.52f), 26f * s, Color(0xFFFACC15))
    }
    ArcadeGame.COASTER_BALANCE -> with(CoopArtKit) {
      val path = Path().apply {
        moveTo(0f, h * 0.80f)
        quadraticTo(w * 0.50f, h * 0.30f, w, h * 0.78f)
      }
      drawPath(path, Color(0xFF451A03), style = Stroke(14f * s))
      drawPath(path, Color(0xFFFDE047), style = Stroke(5f * s))
      drawCoasterCart(Offset(w * 0.50f, h * 0.52f), 0.88f * s, -8f)
    }
    ArcadeGame.ICE_CREAM_STACK -> with(CoopArtKit) {
      drawWaffleCone(Offset(w * 0.50f, h * 0.58f), 54f * s, 56f * s)
      drawIceCreamScoop(Offset(w * 0.50f, h * 0.48f), 27f * s, Color(0xFF4ADE80))
      drawIceCreamScoop(Offset(w * 0.50f, h * 0.28f), 25f * s, Color(0xFFF472B6))
    }
    ArcadeGame.FIREWORKS_FINALE -> with(CoopArtKit) {
      drawFireworkBurstArt(Offset(w * 0.50f, h * 0.42f), 56f * s, Color(0xFFFACC15), 0.35f)
      drawFireworkBurstArt(Offset(w * 0.24f, h * 0.64f), 32f * s, Color(0xFF38BDF8), 0.45f)
      drawFireworkBurstArt(Offset(w * 0.76f, h * 0.64f), 32f * s, Color(0xFFF472B6), 0.40f)
    }
    ArcadeGame.SNACK_TOSS -> with(CoopArtKit) {
      // Striped carnival awning
      val sw = w / 5f
      for (i in 0 until 5) {
        drawRect(if (i % 2 == 0) Color(0xFFEF4444) else Color.White, Offset(i * sw, 0f), Size(sw + 1f, h * 0.16f))
      }
      drawPopcornBox(Offset(w * 0.50f, h * 0.46f), 1.15f * s)
      drawRoundRect(Color(0xFFB45309), Offset(w * 0.20f, h * 0.78f), Size(w * 0.60f, h * 0.14f), CornerRadius(8f * s))
      drawRoundRect(Color(0xFF38BDF8), Offset(w * 0.16f, h * 0.75f), Size(w * 0.68f, h * 0.06f), CornerRadius(5f * s))
    }
    ArcadeGame.GHOST_FLASHLIGHT -> with(CoopArtKit) {
      drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A).copy(alpha = 0.6f), Color(0xFFFDE047).copy(alpha = 0.12f), Color.Transparent), Offset(w * 0.5f, h * 0.5f), w * 0.46f), w * 0.46f, Offset(w * 0.5f, h * 0.5f))
      drawCuteGhost(Offset(w * 0.50f, h * 0.54f), 1.35f * s, Color(0xFFBAE6FD))
    }
    ArcadeGame.TRAIN_BRIDGE -> with(CoopArtKit) {
      drawRect(Color(0xFF78350F), Offset(0f, h * 0.72f), Size(w * 0.38f, h * 0.28f))
      drawRect(Color(0xFF78350F), Offset(w * 0.62f, h * 0.72f), Size(w * 0.38f, h * 0.28f))
      drawRect(Color(0xFF38BDF8), Offset(w * 0.36f, h * 0.68f), Size(w * 0.28f, h * 0.07f))
      drawToyTrain(Offset(w * 0.48f, h * 0.56f), 1.05f * s)
    }
    ArcadeGame.TANDEM_SUB -> with(CoopArtKit) {
      drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.50f, h * 0.46f), Offset(w * 0.50f, h * 0.76f), 3f * s)
      drawStarSparkle(Offset(w * 0.50f, h * 0.80f), 18f * s, Color(0xFFF472B6))
      drawYellowSub(Offset(w * 0.50f, h * 0.42f), 1.05f * s)
    }
    ArcadeGame.PARADE_BAND -> with(CoopArtKit) {
      drawBuntingGarland(14f * s, 5)
      drawLine(Color.White.copy(alpha = 0.85f), Offset(w * 0.08f, h * 0.80f), Offset(w * 0.92f, h * 0.80f), 4f * s)
      drawParadeDrum(Offset(w * 0.32f, h * 0.50f), 26f * s, Color(0xFFA855F7))
      drawParadeDrum(Offset(w * 0.68f, h * 0.60f), 26f * s, Color(0xFFFACC15))
    }

    // ── Wave 1 & Wave 2 Suite Games (all rich custom Canvas art!) ───────────
    ArcadeGame.BRICK_BREAKER -> {
      val colors = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15), Color(0xFF34D399))
      val pad = w * 0.12f
      val bw = (w - pad * 2 - 12f * s) / 4f
      val bh = h * 0.11f
      for (r in 0..2) {
        for (c in 0..3) {
          val x = pad + c * (bw + 4f * s)
          val y = h * 0.18f + r * (bh + 4f * s)
          drawRoundRect(colors[(r + c) % colors.size], Offset(x, y), Size(bw, bh), CornerRadius(5f * s))
          drawRect(Color.White.copy(alpha = 0.35f), Offset(x + 2f, y + 2f), Size(bw - 4f, bh * 0.3f))
        }
      }
      drawCircle(Color(0xFF38BDF8).copy(alpha = 0.35f), 14f * s, Offset(w * 0.56f, h * 0.62f))
      drawCircle(Color.White, 9f * s, Offset(w * 0.56f, h * 0.62f))
      drawRoundRect(Brush.horizontalGradient(listOf(accent, Color.White, accent)), Offset(w * 0.24f, h * 0.78f), Size(w * 0.52f, h * 0.10f), CornerRadius(10f * s))
    }
    ArcadeGame.LIGHT_CYCLES -> {
      val p1 = Path().apply { moveTo(w * 0.14f, h * 0.80f); lineTo(w * 0.14f, h * 0.30f); lineTo(w * 0.58f, h * 0.30f); lineTo(w * 0.58f, h * 0.56f) }
      val p2 = Path().apply { moveTo(w * 0.86f, h * 0.20f); lineTo(w * 0.86f, h * 0.72f); lineTo(w * 0.40f, h * 0.72f); lineTo(w * 0.40f, h * 0.48f) }
      drawPath(p1, accent.copy(alpha = 0.4f), style = Stroke(14f * s, cap = StrokeCap.Round))
      drawPath(p1, accent, style = Stroke(6f * s, cap = StrokeCap.Round))
      drawPath(p2, secondary.copy(alpha = 0.4f), style = Stroke(14f * s, cap = StrokeCap.Round))
      drawPath(p2, secondary, style = Stroke(6f * s, cap = StrokeCap.Round))
      drawCircle(Color.White, 6f * s, Offset(w * 0.58f, h * 0.56f))
      drawCircle(Color.White, 6f * s, Offset(w * 0.40f, h * 0.48f))
    }
    ArcadeGame.AIR_HOCKEY -> {
      drawLine(Color.White.copy(alpha = 0.35f), Offset(w * 0.08f, h * 0.5f), Offset(w * 0.92f, h * 0.5f), 3f * s)
      drawCircle(Color.White.copy(alpha = 0.35f), w * 0.20f, Offset(w * 0.5f, h * 0.5f), style = Stroke(3f * s))
      // Glossy mallets
      drawCircle(accent, w * 0.15f, Offset(w * 0.32f, h * 0.70f))
      drawCircle(Color.White.copy(alpha = 0.6f), w * 0.06f, Offset(w * 0.32f, h * 0.70f))
      drawCircle(secondary, w * 0.15f, Offset(w * 0.68f, h * 0.30f))
      drawCircle(Color.White.copy(alpha = 0.6f), w * 0.06f, Offset(w * 0.68f, h * 0.30f))
      drawCircle(Color(0xFFFACC15), w * 0.08f, Offset(w * 0.52f, h * 0.50f))
    }
    ArcadeGame.PINBALL -> {
      listOf(Triple(0.32f, 0.30f, accent), Triple(0.68f, 0.28f, secondary), Triple(0.50f, 0.50f, Color(0xFFFACC15))).forEach { (fx, fy, c) ->
        drawCircle(c, 18f * s, Offset(w * fx, h * fy))
        drawCircle(Color.White, 10f * s, Offset(w * fx, h * fy), style = Stroke(3f * s))
      }
      drawLine(Color(0xFFF8FAFC), Offset(w * 0.18f, h * 0.72f), Offset(w * 0.44f, h * 0.84f), 11f * s, StrokeCap.Round)
      drawLine(Color(0xFFF8FAFC), Offset(w * 0.82f, h * 0.72f), Offset(w * 0.56f, h * 0.84f), 11f * s, StrokeCap.Round)
      drawCircle(Color(0xFFE2E8F0), 9f * s, Offset(w * 0.66f, h * 0.64f))
    }
    ArcadeGame.MAZE_CHOMP -> {
      drawArc(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFEAB308)), Offset(w * 0.35f, h * 0.42f), w * 0.4f), 32f, 296f, true, Offset(w * 0.14f, h * 0.22f), Size(w * 0.50f, h * 0.50f))
      drawCircle(Color(0xFF0F172A), 5.5f * s, Offset(w * 0.42f, h * 0.34f))
      drawCircle(Color.White, 7.5f * s, Offset(w * 0.70f, h * 0.47f))
      drawCircle(Color.White, 7.5f * s, Offset(w * 0.86f, h * 0.47f))
    }
    ArcadeGame.SLOT_CAR -> {
      // Curved twin slot tracks
      val track = Path().apply { moveTo(w * 0.10f, h * 0.86f); quadraticTo(w * 0.50f, h * 0.12f, w * 0.90f, h * 0.86f) }
      drawPath(track, Color(0xFF0F172A), style = Stroke(38f * s))
      drawPath(track, Color(0xFFFACC15).copy(alpha = 0.75f), style = Stroke(3f * s))
      // Glossy red & blue slot cars
      rotate(-35f, Offset(w * 0.36f, h * 0.46f)) {
        drawRoundRect(accent, Offset(w * 0.24f, h * 0.38f), Size(w * 0.24f, h * 0.14f), CornerRadius(6f * s))
        drawRect(Color.White, Offset(w * 0.30f, h * 0.38f), Size(w * 0.04f, h * 0.14f))
      }
      rotate(35f, Offset(w * 0.66f, h * 0.54f)) {
        drawRoundRect(secondary, Offset(w * 0.54f, h * 0.46f), Size(w * 0.24f, h * 0.14f), CornerRadius(6f * s))
      }
    }
    ArcadeGame.BUMPER_ARENA -> {
      drawCircle(Color(0xFFFACC15).copy(alpha = 0.4f), w * 0.42f, Offset(w * 0.5f, h * 0.5f), style = Stroke(6f * s))
      listOf(Offset(w * 0.34f, h * 0.48f) to accent, Offset(w * 0.66f, h * 0.52f) to secondary).forEach { (c, col) ->
        drawCircle(Color(0xFF0F172A), 26f * s, c)
        drawCircle(col, 20f * s, c)
        drawCircle(Color.White.copy(alpha = 0.6f), 7f * s, c - Offset(5f * s, 5f * s))
      }
      with(CoopArtKit) { drawStarSparkle(Offset(w * 0.50f, h * 0.50f), 14f * s, Color(0xFFFEF08A)) }
    }
    ArcadeGame.HILL_CLIMB -> {
      val hill = Path().apply { moveTo(0f, h); lineTo(0f, h * 0.66f); quadraticTo(w * 0.50f, h * 0.34f, w, h * 0.70f); lineTo(w, h); close() }
      drawPath(hill, Color(0xFF15803D))
      drawPath(hill, Color(0xFF4ADE80), style = Stroke(5f * s))
      // Rally buggy climbing crest
      rotate(-18f, Offset(w * 0.48f, h * 0.44f)) {
        drawRoundRect(accent, Offset(w * 0.28f, h * 0.36f), Size(w * 0.40f, h * 0.16f), CornerRadius(7f * s))
        drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.36f, h * 0.28f), Size(w * 0.20f, h * 0.10f), CornerRadius(5f * s))
        drawCircle(Color(0xFF0F172A), 12f * s, Offset(w * 0.36f, h * 0.52f))
        drawCircle(Color(0xFF0F172A), 12f * s, Offset(w * 0.60f, h * 0.52f))
      }
    }
    ArcadeGame.BATTLESHIP -> {
      val gridColor = Color(0xFF34D399).copy(alpha = 0.45f)
      drawCircle(Color(0xFF064E3B), w * 0.40f, Offset(w * 0.5f, h * 0.5f))
      drawCircle(gridColor, w * 0.40f, Offset(w * 0.5f, h * 0.5f), style = Stroke(3f * s))
      drawCircle(gridColor, w * 0.24f, Offset(w * 0.5f, h * 0.5f), style = Stroke(2f * s))
      drawLine(gridColor, Offset(w * 0.5f, h * 0.10f), Offset(w * 0.5f, h * 0.90f), 2f * s)
      drawLine(gridColor, Offset(w * 0.10f, h * 0.5f), Offset(w * 0.90f, h * 0.5f), 2f * s)
      drawArc(Color(0xFF4ADE80).copy(alpha = 0.45f), 290f, 55f, true, Offset(w * 0.10f, h * 0.10f), Size(w * 0.80f, h * 0.80f))
      drawCircle(Color(0xFFEF4444), 7f * s, Offset(w * 0.66f, h * 0.34f))
    }
    ArcadeGame.DICE_ROYALE -> {
      drawRoundRect(Color(0xFFCBD5E1), Offset(w * 0.22f, h * 0.25f), Size(w * 0.56f, h * 0.56f), CornerRadius(16f * s))
      drawRoundRect(Color.White, Offset(w * 0.22f, h * 0.20f), Size(w * 0.56f, h * 0.56f), CornerRadius(16f * s))
      listOf(0.36f to 0.34f, 0.64f to 0.34f, 0.50f to 0.48f, 0.36f to 0.62f, 0.64f to 0.62f).forEach { (px, py) ->
        drawCircle(if (px == 0.50f) Color(0xFFEF4444) else Color(0xFF0F172A), 7.5f * s, Offset(w * px, h * py))
      }
    }
    ArcadeGame.REVERSI -> {
      val sz = w * 0.32f
      listOf(Triple(0, 0, Color(0xFF0F172A)), Triple(1, 0, Color.White), Triple(0, 1, Color.White), Triple(1, 1, Color(0xFF0F172A))).forEach { (cx, cy, col) ->
        val x = w * 0.16f + cx * (sz + 6f * s)
        val y = h * 0.16f + cy * (sz + 6f * s)
        drawRoundRect(Color(0xFF10B981), Offset(x, y), Size(sz, sz), CornerRadius(7f * s))
        drawCircle(col, sz * 0.36f, Offset(x + sz / 2f, y + sz / 2f))
      }
    }
    ArcadeGame.WORD_BLITZ -> {
      drawRoundRect(Color(0xFFB45309), Offset(w * 0.20f, h * 0.24f), Size(w * 0.60f, h * 0.58f), CornerRadius(16f * s))
      drawRoundRect(Color(0xFFFEF3C7), Offset(w * 0.20f, h * 0.18f), Size(w * 0.60f, h * 0.58f), CornerRadius(16f * s))
    }
    ArcadeGame.TOWER_STACK -> {
      val tiers = listOf(0.76f to 0.66f, 0.58f to 0.54f, 0.40f to 0.44f, 0.22f to 0.34f)
      val cols = listOf(secondary, accent, Color(0xFFFACC15), Color(0xFF34D399))
      tiers.forEachIndexed { idx, (tf, wf) ->
        drawRoundRect(cols[idx], Offset((w - w * wf) / 2f, h * tf), Size(w * wf, h * 0.14f), CornerRadius(6f * s))
        drawRect(Color.White.copy(alpha = 0.3f), Offset((w - w * wf) / 2f + 4f, h * tf + 2f), Size(w * wf - 8f, h * 0.04f))
      }
    }
    ArcadeGame.BUZZER_TRIVIA -> {
      drawCircle(Color(0xFFCA8A04), w * 0.36f, Offset(w * 0.5f, h * 0.56f))
      drawCircle(Color(0xFFFACC15), w * 0.36f, Offset(w * 0.5f, h * 0.48f))
      drawCircle(Color.White.copy(alpha = 0.35f), w * 0.28f, Offset(w * 0.5f, h * 0.48f), style = Stroke(3f * s))
    }
    ArcadeGame.BOMB_SQUAD -> {
      drawCircle(Color(0xFF0F172A), w * 0.28f, Offset(w * 0.48f, h * 0.58f))
      drawCircle(Color(0xFF64748B).copy(alpha = 0.5f), w * 0.09f, Offset(w * 0.38f, h * 0.48f))
      val fuse = Path().apply { moveTo(w * 0.54f, h * 0.32f); quadraticTo(w * 0.66f, h * 0.14f, w * 0.78f, h * 0.24f) }
      drawPath(fuse, Color(0xFFD97706), style = Stroke(6f * s, cap = StrokeCap.Round))
      with(CoopArtKit) { drawStarSparkle(Offset(w * 0.78f, h * 0.24f), 16f * s, Color(0xFFFACC15)) }
    }
    ArcadeGame.SNAKE_ARENA -> {
      val pts = listOf(0.20f to 0.74f, 0.38f to 0.74f, 0.54f to 0.74f, 0.54f to 0.54f, 0.54f to 0.34f)
      pts.forEachIndexed { i, (px, py) ->
        drawRoundRect(if (i == pts.lastIndex) Color(0xFF86EFAC) else accent, Offset(w * px - 12f * s, h * py - 12f * s), Size(24f * s, 24f * s), CornerRadius(7f * s))
      }
      drawCircle(Color(0xFFEF4444), 12f * s, Offset(w * 0.80f, h * 0.34f))
      drawCircle(Color.White.copy(alpha = 0.5f), 4f * s, Offset(w * 0.77f, h * 0.31f))
    }
    ArcadeGame.MISSILE_COMMAND -> {
      drawLine(accent, Offset(w * 0.18f, h * 0.12f), Offset(w * 0.52f, h * 0.54f), 5f * s, StrokeCap.Round)
      drawLine(secondary, Offset(w * 0.84f, h * 0.18f), Offset(w * 0.62f, h * 0.44f), 5f * s, StrokeCap.Round)
      drawCircle(Color(0xFFFACC15).copy(alpha = 0.55f), 26f * s, Offset(w * 0.52f, h * 0.54f))
      drawCircle(Color.White, 12f * s, Offset(w * 0.52f, h * 0.54f))
      drawRect(Color(0xFF38BDF8), Offset(w * 0.16f, h * 0.76f), Size(w * 0.16f, h * 0.14f))
      drawRect(Color(0xFF38BDF8), Offset(w * 0.68f, h * 0.76f), Size(w * 0.16f, h * 0.14f))
    }
    ArcadeGame.CENTIPEDE -> {
      listOf(0.24f to 0.30f, 0.42f to 0.34f, 0.60f to 0.38f, 0.74f to 0.48f).forEachIndexed { idx, (fx, fy) ->
        drawCircle(if (idx == 3) Color(0xFFEF4444) else Color(0xFF4ADE80), 15f * s, Offset(w * fx, h * fy))
      }
      drawCircle(Color(0xFFFACC15), 11f * s, Offset(w * 0.32f, h * 0.66f))
      val ship = Path().apply { moveTo(w * 0.58f, h * 0.68f); lineTo(w * 0.46f, h * 0.88f); lineTo(w * 0.70f, h * 0.88f); close() }
      drawPath(ship, Color.White)
    }
    ArcadeGame.DRIFT_GP -> {
      drawRect(Color(0xFF475569), Offset(w * 0.14f, 0f), Size(w * 0.72f, h))
      drawLine(Color(0xFFFACC15), Offset(w * 0.50f, 0f), Offset(w * 0.50f, h), 4f * s)
      rotate(22f, Offset(w * 0.50f, h * 0.52f)) {
        drawRoundRect(accent, Offset(w * 0.36f, h * 0.28f), Size(w * 0.28f, h * 0.46f), CornerRadius(10f * s))
        drawRoundRect(Color(0xFFBAE6FD), Offset(w * 0.40f, h * 0.40f), Size(w * 0.20f, h * 0.14f), CornerRadius(5f * s))
      }
    }
    ArcadeGame.SUBMARINE_RUN -> with(CoopArtKit) {
      drawCircle(Color.White.copy(alpha = 0.4f), 6f * s, Offset(w * 0.22f, h * 0.28f), style = Stroke(2f * s))
      drawCircle(Color.White.copy(alpha = 0.4f), 9f * s, Offset(w * 0.80f, h * 0.24f), style = Stroke(2f * s))
      drawYellowSub(Offset(w * 0.52f, h * 0.54f), 1.05f * s)
    }
    ArcadeGame.BILLIARDS -> {
      drawCircle(Color(0xFF0F172A), w * 0.24f, Offset(w * 0.58f, h * 0.42f))
      drawCircle(Color.White, w * 0.11f, Offset(w * 0.58f, h * 0.42f))
      drawCircle(Color.White, w * 0.14f, Offset(w * 0.30f, h * 0.68f))
      drawLine(Color(0xFFFDE68A), Offset(w * 0.08f, h * 0.88f), Offset(w * 0.24f, h * 0.74f), 7f * s, StrokeCap.Round)
    }
    ArcadeGame.DARTS_501 -> {
      drawCircle(Color(0xFFEF4444), w * 0.40f, Offset(w * 0.5f, h * 0.5f))
      drawCircle(Color(0xFFF8FAFC), w * 0.30f, Offset(w * 0.5f, h * 0.5f))
      drawCircle(Color(0xFF22C55E), w * 0.19f, Offset(w * 0.5f, h * 0.5f))
      drawCircle(Color(0xFFEF4444), w * 0.09f, Offset(w * 0.5f, h * 0.5f))
      drawLine(Color(0xFF0F172A), Offset(w * 0.50f, h * 0.50f), Offset(w * 0.82f, h * 0.20f), 5f * s, StrokeCap.Round)
      drawCircle(Color(0xFFFACC15), 7f * s, Offset(w * 0.82f, h * 0.20f))
    }
    ArcadeGame.SUMO_PUSH -> {
      drawCircle(Color(0xFFFEF3C7), w * 0.40f, Offset(w * 0.5f, h * 0.5f), style = Stroke(8f * s))
      drawCircle(accent, w * 0.16f, Offset(w * 0.5f, h * 0.34f))
      drawCircle(secondary, w * 0.16f, Offset(w * 0.5f, h * 0.66f))
      drawCircle(Color.White.copy(alpha = 0.5f), w * 0.05f, Offset(w * 0.46f, h * 0.30f))
    }
    ArcadeGame.BLACKJACK -> {
      rotate(-10f, Offset(w * 0.38f, h * 0.52f)) {
        drawRoundRect(Color(0xFFEF4444), Offset(w * 0.16f, h * 0.20f), Size(w * 0.44f, h * 0.62f), CornerRadius(10f * s))
      }
      rotate(8f, Offset(w * 0.58f, h * 0.48f)) {
        drawRoundRect(Color.White, Offset(w * 0.34f, h * 0.18f), Size(w * 0.46f, h * 0.64f), CornerRadius(10f * s))
      }
    }
    ArcadeGame.MANCALA -> {
      drawRoundRect(Color(0xFF451A03), Offset(w * 0.10f, h * 0.20f), Size(w * 0.80f, h * 0.60f), CornerRadius(18f * s))
      listOf(0.28f, 0.50f, 0.72f).forEach { cx ->
        drawCircle(Color(0xFF290F03), 13f * s, Offset(w * cx, h * 0.36f))
        drawCircle(Color(0xFF290F03), 13f * s, Offset(w * cx, h * 0.64f))
        drawCircle(accent, 7f * s, Offset(w * cx, h * 0.36f))
        drawCircle(secondary, 7f * s, Offset(w * cx, h * 0.64f))
      }
    }
    ArcadeGame.WILD_STACK -> {
      listOf(Triple(-16f, 0.14f, Color(0xFFEF4444)), Triple(0f, 0.22f, Color(0xFF38BDF8)), Triple(16f, 0.30f, Color(0xFFFACC15))).forEach { (deg, lx, col) ->
        rotate(deg, Offset(w * 0.5f, h * 0.6f)) {
          drawRoundRect(Color.White, Offset(w * lx, h * 0.20f), Size(w * 0.46f, h * 0.60f), CornerRadius(10f * s))
          drawRoundRect(col, Offset(w * lx + 5f * s, h * 0.20f + 5f * s), Size(w * 0.46f - 10f * s, h * 0.60f - 10f * s), CornerRadius(7f * s))
          drawCircle(Color.White.copy(alpha = 0.85f), 11f * s, Offset(w * (lx + 0.23f), h * 0.50f))
        }
      }
    }
    ArcadeGame.MERGE_2048 -> {
      drawRoundRect(Color(0xFFB45309), Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.68f), CornerRadius(18f * s))
      drawRoundRect(Color(0xFFFACC15), Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.68f), CornerRadius(18f * s))
    }
    ArcadeGame.SUDOKU_BLITZ -> {
      drawRoundRect(Color.White, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), CornerRadius(14f * s))
      val cell = w * 0.68f / 3f
      for (i in 1..2) {
        drawLine(Color(0xFF0284C7), Offset(w * 0.16f + i * cell, h * 0.16f), Offset(w * 0.16f + i * cell, h * 0.84f), 3.5f * s)
        drawLine(Color(0xFF0284C7), Offset(w * 0.16f, h * 0.16f + i * cell), Offset(w * 0.84f, h * 0.16f + i * cell), 3.5f * s)
      }
    }
    ArcadeGame.PIPE_FLOW -> {
      drawLine(accent, Offset(0f, h * 0.34f), Offset(w * 0.5f, h * 0.34f), 18f * s, StrokeCap.Round)
      drawLine(accent, Offset(w * 0.5f, h * 0.34f), Offset(w * 0.5f, h * 0.68f), 18f * s, StrokeCap.Round)
      drawLine(secondary, Offset(w * 0.5f, h * 0.68f), Offset(w, h * 0.68f), 18f * s, StrokeCap.Round)
      drawCircle(Color.White, 8f * s, Offset(w * 0.5f, h * 0.34f))
      drawCircle(Color.White, 8f * s, Offset(w * 0.5f, h * 0.68f))
    }
    ArcadeGame.TUG_OF_WAR -> {
      drawLine(Color(0xFFFDE68A), Offset(w * 0.5f, h * 0.08f), Offset(w * 0.5f, h * 0.92f), 12f * s, StrokeCap.Round)
      drawCircle(accent, 18f * s, Offset(w * 0.5f, h * 0.50f))
      drawCircle(Color.White, 8f * s, Offset(w * 0.5f, h * 0.50f))
      drawLine(secondary, Offset(w * 0.24f, h * 0.50f), Offset(w * 0.76f, h * 0.50f), 4f * s)
    }
    ArcadeGame.BLIND_MAZE_GUIDE -> {
      drawRoundRect(Color(0xFF92400E), Offset(w * 0.12f, h * 0.34f), Size(w * 0.56f, 14f * s), CornerRadius(6f * s))
      drawRoundRect(Color(0xFF92400E), Offset(w * 0.32f, h * 0.62f), Size(w * 0.56f, 14f * s), CornerRadius(6f * s))
      drawCircle(Color(0xFFFACC15), 14f * s, Offset(w * 0.78f, h * 0.22f))
      drawCircle(Color(0xFFBAE6FD), 16f * s, Offset(w * 0.24f, h * 0.78f))
      drawCircle(Color.White, 6f * s, Offset(w * 0.20f, h * 0.74f))
    }
    ArcadeGame.SAFE_CRACKER -> {
      drawCircle(Color(0xFFF59E0B), w * 0.36f, Offset(w * 0.5f, h * 0.5f))
      drawCircle(Color(0xFF451A03), w * 0.36f, Offset(w * 0.5f, h * 0.5f), style = Stroke(5f * s))
      drawCircle(Color(0xFFCBD5E1), w * 0.16f, Offset(w * 0.5f, h * 0.5f))
      drawLine(Color(0xFFEF4444), Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.18f), 7f * s, StrokeCap.Round)
    }
    ArcadeGame.BUBBLE_CARRIER -> {
      drawCircle(Color(0xFF7DD3FC), w * 0.40f, Offset(w * 0.5f, h * 0.5f), style = Stroke(6f * s))
      listOf(Triple(0.36f, 0.58f, Color(0xFFEC4899)), Triple(0.64f, 0.58f, Color(0xFFFACC15)), Triple(0.50f, 0.36f, Color(0xFF38BDF8))).forEach { (fx, fy, col) ->
        drawCircle(Color.White, 16f * s, Offset(w * fx, h * fy))
        drawCircle(col, 12f * s, Offset(w * fx, h * fy))
        drawCircle(Color(0xFFEF4444), 3.5f * s, Offset(w * fx + 3f * s, h * fy))
      }
    }
    ArcadeGame.METAL_DETECTOR -> {
      drawCircle(Color(0xFFEF4444).copy(alpha = 0.32f), w * 0.38f, Offset(w * 0.52f, h * 0.48f))
      drawCircle(Color(0xFF0F172A), w * 0.25f, Offset(w * 0.52f, h * 0.48f), style = Stroke(7f * s))
      drawCircle(Color(0xFF4ADE80), w * 0.25f, Offset(w * 0.52f, h * 0.48f), style = Stroke(3f * s))
      drawCircle(Color.White, 7f * s, Offset(w * 0.52f, h * 0.48f))
    }
    ArcadeGame.BOOK_SQUIRM -> {
      drawRoundRect(Color(0xFFFDE68A), Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.34f), CornerRadius(8f * s))
      drawRoundRect(Color(0xFF4ADE80), Offset(w * 0.42f, h * 0.26f), Size(w * 0.24f, h * 0.26f), CornerRadius(6f * s))
      drawCircle(Color(0xFF38BDF8), 16f * s, Offset(w * 0.54f, h * 0.74f))
      drawCircle(Color.White, 16f * s, Offset(w * 0.54f, h * 0.74f), style = Stroke(3f * s))
    }
    ArcadeGame.HEX_HEAT -> {
      val cols = listOf(Color(0xFFFACC15) to Offset(w * 0.5f, h * 0.34f), Color(0xFF38BDF8) to Offset(w * 0.28f, h * 0.64f), Color(0xFF4ADE80) to Offset(w * 0.72f, h * 0.64f))
      cols.forEach { (col, c) ->
        drawCircle(col, 24f * s, c)
        drawCircle(Color.White, 24f * s, c, style = Stroke(3f * s))
      }
    }
    ArcadeGame.FLAG_FAKEOUT -> {
      drawLine(Color(0xFF78350F), Offset(w * 0.34f, h * 0.78f), Offset(w * 0.22f, h * 0.26f), 6f * s, StrokeCap.Round)
      drawLine(Color(0xFF78350F), Offset(w * 0.66f, h * 0.78f), Offset(w * 0.78f, h * 0.26f), 6f * s, StrokeCap.Round)
      drawRect(Color(0xFFEF4444), Offset(w * 0.08f, h * 0.22f), Size(w * 0.22f, h * 0.20f))
      drawRect(Color(0xFF38BDF8), Offset(w * 0.70f, h * 0.22f), Size(w * 0.22f, h * 0.20f))
      drawCircle(Color(0xFFFACC15), 22f * s, Offset(w * 0.5f, h * 0.56f))
    }
    ArcadeGame.SPRINT_MASH -> {
      drawLine(Color.White, Offset(w * 0.10f, h * 0.5f), Offset(w * 0.90f, h * 0.5f), 4f * s)
      drawRect(Color.White, Offset(w * 0.76f, h * 0.12f), Size(10f * s, h * 0.76f))
      drawCircle(Color(0xFF38BDF8), 18f * s, Offset(w * 0.34f, h * 0.32f))
      drawCircle(Color(0xFFFACC15), 18f * s, Offset(w * 0.54f, h * 0.68f))
    }
    ArcadeGame.CRITTER_COUNT -> with(CoopArtKit) {
      drawRubberDuck(Offset(w * 0.34f, h * 0.42f), 20f * s)
      drawCuteGhost(Offset(w * 0.68f, h * 0.60f), 0.78f * s, Color(0xFFE0F2FE))
    }
    ArcadeGame.FACE_MIRROR -> {
      drawCircle(Color(0xFFFDE047), w * 0.34f, Offset(w * 0.5f, h * 0.56f))
      drawCircle(Color(0xFF0F172A), 6f * s, Offset(w * 0.38f, h * 0.50f))
      drawCircle(Color(0xFF0F172A), 6f * s, Offset(w * 0.62f, h * 0.50f))
      val smile = Path().apply { moveTo(w * 0.34f, h * 0.64f); quadraticTo(w * 0.5f, h * 0.80f, w * 0.66f, h * 0.64f) }
      drawPath(smile, Color(0xFF0F172A), style = Stroke(5f * s, cap = StrokeCap.Round))
      val hat = Path().apply { moveTo(w * 0.5f, h * 0.08f); lineTo(w * 0.30f, h * 0.30f); lineTo(w * 0.70f, h * 0.30f); close() }
      drawPath(hat, Color(0xFFEF4444))
    }
    ArcadeGame.MICRO_BLITZ -> {
      drawCircle(Color(0xFF0F172A), w * 0.28f, Offset(w * 0.46f, h * 0.58f))
      drawLine(Color(0xFFFACC15), Offset(w * 0.54f, h * 0.32f), Offset(w * 0.76f, h * 0.16f), 6f * s, StrokeCap.Round)
      with(CoopArtKit) { drawStarSparkle(Offset(w * 0.76f, h * 0.18f), 20f * s, Color(0xFFFACC15)) }
      drawRoundRect(Color(0xFF4ADE80), Offset(w * 0.14f, h * 0.82f), Size(w * 0.72f, 10f * s), CornerRadius(6f * s))
    }
    else -> {
      drawCircle(accent.copy(alpha = 0.28f), w * 0.34f, Offset(w * 0.5f, h * 0.5f))
      drawCircle(secondary, w * 0.34f, Offset(w * 0.5f, h * 0.5f), style = Stroke(4f * s))
    }
  }
}
