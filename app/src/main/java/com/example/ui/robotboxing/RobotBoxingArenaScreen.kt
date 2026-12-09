package com.example.ui.robotboxing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.RobotBoxingPaletteId
import com.example.model.RobotBoxingSettings
import com.example.robotboxing.BotSnapshot
import com.example.robotboxing.PunchHand
import com.example.robotboxing.RobotBoxingSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.sin

@Composable
fun RobotBoxingArenaScreen(
  settings: RobotBoxingSettings,
  screenState: MatchScreen,
  countdownText: String,
  snapshot: RobotBoxingSnapshot,
  onP1Move: (Float) -> Unit,
  onP1Guard: (Boolean) -> Unit,
  onP1Punch: (PunchHand) -> Unit,
  onP2Move: (Float) -> Unit,
  onP2Guard: (Boolean) -> Unit,
  onP2Punch: (PunchHand) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.ringBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // TOP DECK (P2 rotated 180° in 2P, CPU Status Bar in 1P)
    if (isTwoPlayer) {
      RobotControlDeck(
        label = "BLUE BOT (P2)",
        bot = snapshot.p2Bot,
        score = snapshot.p2Score,
        kosToWin = snapshot.kosToWin,
        accent = palette.p2BotColor,
        palette = palette,
        onMoveChange = onP2Move,
        onGuardChange = onP2Guard,
        onPunch = onP2Punch,
        modifier = Modifier.fillMaxWidth().graphicsLayer { rotationZ = 180f },
      )
    } else {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.5.dp, palette.p2BotColor.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "CPU (${settings.cpuDifficulty.displayName.uppercase()})",
            style = MaterialTheme.typography.titleMedium,
            color = palette.p2BotColor,
          )
          Text(
            text = "CHIN ${(snapshot.p2Bot.chinHp / snapshot.p2Bot.maxChinHp * 100).toInt()}%",
            style = MonoTabularStyle.copy(fontSize = 11.sp),
            color = Color(0xFFD6DEE8),
          )
        }
        Text(
          text = "ROUND ${snapshot.currentRound}",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = palette.ropeColor,
        )
        Text(
          text = "${snapshot.p2Score}/${snapshot.kosToWin} KO",
          style = ScoreboardDisplayStyle.copy(fontSize = 20.sp),
          color = palette.p2BotColor,
        )
      }
    }

    // CENTER BOXING RING CANVAS
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 4.dp)
          .clip(RoundedCornerShape(18.dp))
          .clipToBounds()
          .border(2.dp, palette.ropeColor.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
    ) {
      val shakeX = if (snapshot.ringShake > 0.01f) sin(snapshot.roundElapsedSec * 95f) * snapshot.ringShake * 10f else 0f
      val shakeY = if (snapshot.ringShake > 0.01f) sin(snapshot.roundElapsedSec * 120f) * snapshot.ringShake * 7f else 0f

      Canvas(
        modifier =
          Modifier
            .fillMaxSize()
            .graphicsLayer {
              translationX = shakeX
              translationY = shakeY
            },
      ) {
        val w = size.width
        val h = size.height

        // Ring Mat + Corner Pads + Center Logo Ring
        drawRect(color = palette.matColor)
        drawRect(
          color = palette.ropeColor.copy(alpha = 0.25f),
          topLeft = Offset(w * 0.08f, h * 0.08f),
          size = Size(w * 0.84f, h * 0.84f),
          style = Stroke(width = 4f),
        )
        drawCircle(
          color = Color.White.copy(alpha = 0.14f),
          radius = size.minDimension * 0.22f,
          center = Offset(w * 0.5f, h * 0.5f),
          style = Stroke(width = 5f),
        )

        // Corner Turnbuckles
        val padSize = size.minDimension * 0.08f
        drawRect(palette.p2BotColor, Offset(w * 0.05f, h * 0.05f), Size(padSize, padSize))
        drawRect(palette.p2BotColor, Offset(w * 0.95f - padSize, h * 0.05f), Size(padSize, padSize))
        drawRect(palette.p1BotColor, Offset(w * 0.05f, h * 0.95f - padSize), Size(padSize, padSize))
        drawRect(palette.p1BotColor, Offset(w * 0.95f - padSize, h * 0.95f - padSize), Size(padSize, padSize))

        val p2CenterY = h * 0.30f
        val p1CenterY = h * 0.70f
        val torsoH = size.minDimension * 0.14f
        val p2HeadBaseY = p2CenterY - torsoH * 0.12f
        val p1HeadBaseY = p1CenterY + torsoH * 0.12f

        // Draw P2 Robot (top, facing down)
        drawRobotFighter(
          centerX = w * (0.5f + snapshot.p2Bot.xOffset),
          centerY = p2CenterY,
          targetHeadY = p1HeadBaseY,
          facingDown = true,
          bot = snapshot.p2Bot,
          color = palette.p2BotColor,
          unit = size.minDimension,
        )

        // Draw P1 Robot (bottom, facing up)
        drawRobotFighter(
          centerX = w * (0.5f + snapshot.p1Bot.xOffset),
          centerY = p1CenterY,
          targetHeadY = p2HeadBaseY,
          facingDown = false,
          bot = snapshot.p1Bot,
          color = palette.p1BotColor,
          unit = size.minDimension,
        )

        // Draw Impact Sparks
        for (sp in snapshot.sparks) {
          val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
          drawCircle(
            color = (if (sp.isGold) Color(0xFFFACC15) else Color.White).copy(alpha = alpha),
            radius = size.minDimension * 0.015f,
            center = Offset(sp.x * w, sp.y * h),
          )
        }
      }

      // Floating Banner ("FIGHT!", "COUNTER HIT!", "BLOCK KNOCKED OFF!")
      snapshot.bannerText?.let { banner ->
        Box(
          modifier =
            Modifier
              .align(Alignment.Center)
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.78f))
              .border(1.5.dp, palette.ropeColor, RoundedCornerShape(12.dp))
              .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
          Text(
            text = banner,
            style = MaterialTheme.typography.headlineSmall,
            color = palette.ropeColor,
          )
        }
      }

      // Side Pause Button
      Box(
        modifier =
          Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 6.dp)
            .testTag("robot_boxing_pause_button")
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.75f))
            .border(1.5.dp, palette.ropeColor, CircleShape)
            .clickable(onClick = onPauseClick),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Pause,
          contentDescription = stringResource(R.string.cd_pause_match),
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
      }

      if (screenState == MatchScreen.COUNTDOWN) {
        Box(
          modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.50f)),
          contentAlignment = Alignment.Center,
        ) {
          Text(text = countdownText, style = ScoreboardDisplayStyle.copy(fontSize = 68.sp), color = Color.White)
        }
      }
    }

    // BOTTOM DECK: Player 1 Controls
    RobotControlDeck(
      label = "RED BOMBER (P1)",
      bot = snapshot.p1Bot,
      score = snapshot.p1Score,
      kosToWin = snapshot.kosToWin,
      accent = palette.p1BotColor,
      palette = palette,
      onMoveChange = onP1Move,
      onGuardChange = onP1Guard,
      onPunch = onP1Punch,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

private fun DrawScope.drawRobotFighter(
  centerX: Float,
  centerY: Float,
  targetHeadY: Float,
  facingDown: Boolean,
  bot: BotSnapshot,
  color: Color,
  unit: Float,
) {
  val dir = if (facingDown) 1f else -1f
  val torsoW = unit * 0.25f
  val torsoH = unit * 0.14f
  val headW = unit * 0.135f
  val headH = unit * 0.115f

  // Shoulders / Torso Block
  drawRoundRect(
    color = color,
    topLeft = Offset(centerX - torsoW * 0.5f, centerY - torsoH * 0.5f),
    size = Size(torsoW, torsoH),
    cornerRadius = CornerRadius(14f, 14f),
  )
  drawRoundRect(
    color = Color.White.copy(alpha = 0.35f),
    topLeft = Offset(centerX - torsoW * 0.5f, centerY - torsoH * 0.5f),
    size = Size(torsoW, torsoH),
    cornerRadius = CornerRadius(14f, 14f),
    style = Stroke(width = 3f),
  )

  // Arms & Gloves (left / right relative to fighter facing direction)
  val leftSign = if (facingDown) 1f else -1f
  val rightSign = -leftSign

  val idleGloveY = centerY + dir * (torsoH * 0.45f + unit * 0.065f)
  val guardGloveY = centerY + dir * (torsoH * 0.40f + unit * 0.055f)
  val chinContactY = targetHeadY - dir * (headH * 0.15f)

  val leftExt = bot.leftPunchExtend.coerceIn(0f, 1f)
  val rightExt = bot.rightPunchExtend.coerceIn(0f, 1f)

  val leftShoulderX = centerX + leftSign * unit * 0.115f
  val rightShoulderX = centerX + rightSign * unit * 0.115f
  val shoulderY = centerY + dir * torsoH * 0.28f

  val leftArmX =
    if (bot.isGuarding) centerX + leftSign * unit * 0.048f
    else {
      val restX = centerX + leftSign * unit * 0.132f
      val targetX = centerX + leftSign * unit * 0.014f
      restX + (targetX - restX) * leftExt
    }
  val rightArmX =
    if (bot.isGuarding) centerX + rightSign * unit * 0.048f
    else {
      val restX = centerX + rightSign * unit * 0.132f
      val targetX = centerX - rightSign * unit * 0.006f // Slight cross-hook snap onto opponent chin
      val arcSweep = sin(rightExt * Math.PI.toFloat()) * rightSign * unit * 0.065f
      restX + (targetX - restX) * rightExt + arcSweep
    }

  val leftGloveY =
    if (bot.isGuarding) guardGloveY
    else idleGloveY + (chinContactY - idleGloveY) * leftExt
  val rightGloveY =
    if (bot.isGuarding) guardGloveY
    else idleGloveY + ((chinContactY + dir * unit * 0.015f) - idleGloveY) * rightExt

  // Draw forearm + piston rods
  drawLine(
    color = Color(0xFFCBD5E1),
    start = Offset(leftShoulderX, shoulderY),
    end = Offset(leftArmX, leftGloveY),
    strokeWidth = unit * 0.036f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = Color(0xFFCBD5E1),
    start = Offset(rightShoulderX, shoulderY),
    end = Offset(rightArmX, rightGloveY),
    strokeWidth = unit * 0.036f,
    cap = StrokeCap.Round,
  )

  val gloveR = unit * 0.054f
  drawCircle(color = color, radius = gloveR, center = Offset(leftArmX, leftGloveY))
  drawCircle(color = Color.White, radius = gloveR, center = Offset(leftArmX, leftGloveY), style = Stroke(3f))
  drawCircle(color = color, radius = gloveR * 1.10f, center = Offset(rightArmX, rightGloveY))
  drawCircle(color = Color.White, radius = gloveR * 1.10f, center = Offset(rightArmX, rightGloveY), style = Stroke(3f))

  // Neck Coil Spring (visible when damaged or head popped!)
  val popDistance = if (bot.headPopped) bot.headPopFlight * unit * 0.16f else bot.springStretch * unit * 0.035f
  val headCenterY = centerY - dir * (torsoH * 0.12f + popDistance)
  val headCenterX = centerX + bot.headTilt * unit * 0.028f

  if (popDistance > 2f) {
    val springPath =
      Path().apply {
        moveTo(centerX, centerY)
        val coils = 4
        for (i in 1..coils) {
          val t = i.toFloat() / coils
          val sy = centerY + (headCenterY - centerY) * t
          val sx = centerX + (if (i % 2 == 0) -1f else 1f) * unit * 0.025f
          lineTo(sx, sy)
        }
      }
    drawPath(springPath, color = Color(0xFFE2E8F0), style = Stroke(width = 3.5f))
  }

  // Head Block (rotates & pops upward when knocked off!)
  val headScale = if (bot.headPopped) 1f + bot.headPopFlight * 0.25f else 1f
  rotate(degrees = bot.headTilt * 24f + (if (bot.headPopped) bot.headPopFlight * 38f else 0f), pivot = Offset(headCenterX, headCenterY)) {
    drawRoundRect(
      color = if (bot.headPopped) Color(0xFFFACC15) else color.copy(alpha = 0.94f),
      topLeft = Offset(headCenterX - (headW * headScale) * 0.5f, headCenterY - (headH * headScale) * 0.5f),
      size = Size(headW * headScale, headH * headScale),
      cornerRadius = CornerRadius(12f, 12f),
    )
    drawRoundRect(
      color = Color.White,
      topLeft = Offset(headCenterX - (headW * headScale) * 0.5f, headCenterY - (headH * headScale) * 0.5f),
      size = Size(headW * headScale, headH * headScale),
      cornerRadius = CornerRadius(12f, 12f),
      style = Stroke(3f),
    )
    // Metallic chin guard bar facing opponent
    val chinY = headCenterY + dir * (headH * headScale * 0.36f)
    drawLine(
      color = Color(0xFFE2E8F0),
      start = Offset(headCenterX - headW * 0.28f, chinY),
      end = Offset(headCenterX + headW * 0.28f, chinY),
      strokeWidth = 4f,
      cap = StrokeCap.Round,
    )
    // Visor eyes
    val eyeY = headCenterY + dir * headH * 0.12f
    drawCircle(Color.White, radius = unit * 0.013f, center = Offset(headCenterX - headW * 0.22f, eyeY))
    drawCircle(Color.White, radius = unit * 0.013f, center = Offset(headCenterX + headW * 0.22f, eyeY))
  }
}

@Composable
private fun RobotControlDeck(
  label: String,
  bot: BotSnapshot,
  score: Int,
  kosToWin: Int,
  accent: Color,
  palette: RobotBoxingPaletteId,
  onMoveChange: (Float) -> Unit,
  onGuardChange: (Boolean) -> Unit,
  onPunch: (PunchHand) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .padding(horizontal = 10.dp, vertical = 6.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = 0.58f))
        .border(1.5.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Chin HP & KO Score Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(text = label, style = MaterialTheme.typography.labelLarge, color = accent)
      val chinFrac = (bot.chinHp / bot.maxChinHp).coerceIn(0f, 1f)
      Box(
        modifier =
          Modifier
            .weight(1f)
            .padding(horizontal = 10.dp)
            .height(9.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.14f)),
      ) {
        Box(
          modifier =
            Modifier
              .fillMaxWidth(chinFrac)
              .height(9.dp)
              .clip(CircleShape)
              .background(if (chinFrac > 0.35f) accent else Color(0xFFEF4444)),
        )
      }
      Text(
        text = "$score/$kosToWin KO",
        style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
        color = Color.White,
      )
    }

    // 4 Independent Multi-Touch Controls: Weave Left, Weave Right, Guard, Left Punch, Right Punch
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Weave Left
      HoldButton(
        modifier = Modifier.weight(0.9f).height(54.dp),
        borderColor = palette.ropeColor.copy(alpha = 0.5f),
        bgColor = Color.White.copy(alpha = 0.08f),
        onPressChange = { pressed -> onMoveChange(if (pressed) -1f else 0f) },
      ) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Dodge left", tint = Color.White)
      }

      // Weave Right
      HoldButton(
        modifier = Modifier.weight(0.9f).height(54.dp),
        borderColor = palette.ropeColor.copy(alpha = 0.5f),
        bgColor = Color.White.copy(alpha = 0.08f),
        onPressChange = { pressed -> onMoveChange(if (pressed) 1f else 0f) },
      ) {
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Dodge right", tint = Color.White)
      }

      // Guard (Hold)
      HoldButton(
        modifier = Modifier.weight(1.1f).height(54.dp),
        borderColor = if (bot.isGuarding) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.4f),
        bgColor = if (bot.isGuarding) Color(0xFF38BDF8).copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f),
        onPressChange = onGuardChange,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(Icons.Filled.Shield, contentDescription = "Block", tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
          Text("BLOCK", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
      }

      // Left Jab
      PunchButton(
        label = "L JAB",
        accent = accent,
        onTap = { onPunch(PunchHand.LEFT) },
        modifier = Modifier.weight(1.15f).height(54.dp),
      )

      // Right Power Cross
      PunchButton(
        label = "R HOOK",
        accent = accent,
        onTap = { onPunch(PunchHand.RIGHT) },
        modifier = Modifier.weight(1.25f).height(54.dp),
      )
    }
  }
}

@Composable
private fun HoldButton(
  borderColor: Color,
  bgColor: Color,
  onPressChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .background(bgColor)
        .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val ev = awaitPointerEvent()
              val anyDown = ev.changes.any { it.pressed }
              onPressChange(anyDown)
              ev.changes.forEach { it.consume() }
            }
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    content()
  }
}

@Composable
private fun PunchButton(
  label: String,
  accent: Color,
  onTap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.22f))
        .border(1.8.dp, accent, RoundedCornerShape(12.dp))
        .pointerInput(Unit) {
          awaitPointerEventScope {
            var wasDown = false
            while (true) {
              val ev = awaitPointerEvent()
              val anyDown = ev.changes.any { it.pressed }
              if (anyDown && !wasDown) {
                onTap()
              }
              wasDown = anyDown
              ev.changes.forEach { it.consume() }
            }
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color.White)
  }
}
