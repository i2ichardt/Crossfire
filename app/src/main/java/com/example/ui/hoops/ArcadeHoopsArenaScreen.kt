package com.example.ui.hoops

import android.graphics.Paint
import android.graphics.Typeface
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.hoops.ArcadeHoopsEngine
import com.example.hoops.ArcadeHoopsSnapshot
import com.example.hoops.HoopsBallState
import com.example.hoops.HoopsCabinetState
import com.example.model.ArcadeHoopsSettings
import com.example.model.GameMode
import com.example.model.HoopsPaletteId
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcadeHoopsArenaScreen(
  settings: ArcadeHoopsSettings,
  snapshot: ArcadeHoopsSnapshot,
  onLaunchBall: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(modifier = Modifier.fillMaxSize()) {
    AppStoreStudioBackdrop(
      drawableRes = R.drawable.img_studio_arena_sports_1797419596771,
      topTint = pal.bgTop,
      bottomTint = pal.bgBot,
      accentGlow = pal.p1Color,
      secondaryGlow = pal.p2Color,
      imageAlpha = 0.34f,
    )
    Column(
      modifier =
        Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
      // Top cabinet: Player 2 (rotated 180° in 2P Local so P2 plays upright!) or CPU (upright spectator view)
      Box(
        modifier =
          Modifier
            .weight(if (isTwoPlayer) 1f else 0.78f)
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f },
      ) {
        HoopsCabinetPanel(
          cabinet = snapshot.p2,
          palette = pal,
          playerLabel = oppLabel,
          accentColor = pal.p2Color,
          isClutch = snapshot.isClutchTime,
          isInteractive = isTwoPlayer,
          testTag = "hoops_p2_launch_button",
          onLaunch = { onLaunchBall(false) },
        )
      }

      // Center Arcade LED Scoreboard & Shot Clock bar
      HoopsCenterScoreboard(
        snapshot = snapshot,
        palette = pal,
        oppLabel = oppLabel,
        onPauseClick = onPauseClick,
      )

      // Bottom cabinet: Player 1 (upright)
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth(),
      ) {
        HoopsCabinetPanel(
          cabinet = snapshot.p1,
          palette = pal,
          playerLabel = "P1",
          accentColor = pal.p1Color,
          isClutch = snapshot.isClutchTime,
          isInteractive = true,
          testTag = "hoops_p1_launch_button",
          onLaunch = { onLaunchBall(true) },
        )
      }
    }
  }
}

@Composable
private fun HoopsCenterScoreboard(
  snapshot: ArcadeHoopsSnapshot,
  palette: HoopsPaletteId,
  oppLabel: String,
  onPauseClick: () -> Unit,
) {
  val secLeft = ceil(snapshot.remainingSec.toDouble()).toInt().coerceAtLeast(0)
  val clockColor =
    when {
      secLeft <= 10 -> Color(0xFFEF4444)
      snapshot.isClutchTime -> palette.moneyGold
      else -> palette.ledAccent
    }

  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(Brush.verticalGradient(listOf(Color(0xFF151E32).copy(alpha = 0.94f), Color(0xFF070A14).copy(alpha = 0.98f))))
        .border(
          1.2.dp,
          Brush.horizontalGradient(listOf(palette.p1Color.copy(alpha = 0.6f), clockColor.copy(alpha = 0.85f), palette.p2Color.copy(alpha = 0.6f))),
          RoundedCornerShape(0.dp),
        )
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    // P1 LED Score
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Box(
        Modifier
          .clip(RoundedCornerShape(7.dp))
          .background(palette.p1Color.copy(alpha = 0.24f))
          .border(1.dp, palette.p1Color.copy(alpha = 0.55f), RoundedCornerShape(7.dp))
          .padding(horizontal = 6.dp, vertical = 2.dp),
      ) {
        Text("P1", color = palette.p1Color, fontWeight = FontWeight.Black, fontSize = 11.sp)
      }
      Text(
        text = snapshot.p1.score.toString().padStart(2, '0'),
        style = MonoTabularStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Black),
        color = palette.p1Color,
      )
    }

    // Center Shot Clock + Clutch indicator + Pause
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
          modifier =
            Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0B1120))))
              .border(1.5.dp, clockColor.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
              .padding(horizontal = 12.dp, vertical = 2.dp),
        ) {
          Text(
            text = "${secLeft}s",
            style = MonoTabularStyle.copy(fontSize = 19.sp, fontWeight = FontWeight.Black),
            color = clockColor,
          )
        }
        if (snapshot.isClutchTime) {
          Text(
            text = "CLUTCH +1",
            color = palette.moneyGold,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
          )
        }
      }

      AppStoreGlassIconButton(
        onClick = onPauseClick,
        surfaceColor = Color(0xFF1E293B),
        borderColor = clockColor,
        modifier = Modifier.testTag("hoops_pause_button"),
      ) {
        Icon(Icons.Default.Pause, contentDescription = "Pause game", tint = Color.White, modifier = Modifier.size(20.dp))
      }
    }

    // P2 / CPU LED Score
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = snapshot.p2.score.toString().padStart(2, '0'),
        style = MonoTabularStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Black),
        color = palette.p2Color,
      )
      Box(
        Modifier
          .clip(RoundedCornerShape(7.dp))
          .background(palette.p2Color.copy(alpha = 0.24f))
          .border(1.dp, palette.p2Color.copy(alpha = 0.55f), RoundedCornerShape(7.dp))
          .padding(horizontal = 6.dp, vertical = 2.dp),
      ) {
        Text(oppLabel, color = palette.p2Color, fontWeight = FontWeight.Black, fontSize = 11.sp)
      }
    }
  }
}

@Composable
private fun HoopsCabinetPanel(
  cabinet: HoopsCabinetState,
  palette: HoopsPaletteId,
  playerLabel: String,
  accentColor: Color,
  isClutch: Boolean,
  isInteractive: Boolean,
  testTag: String,
  onLaunch: () -> Unit,
) {
  val popupPaint =
    remember {
      Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    }

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(horizontal = 8.dp, vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Mini status strip inside player's cabinet (Streak / Money Ball tracker / Accuracy)
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val streakText =
        if (cabinet.streak >= 3) "ON FIRE ×${cabinet.streak} (+1)"
        else if (cabinet.streak > 0) "STREAK ${cabinet.streak}"
        else "$playerLabel LANE"
      Text(
        text = streakText,
        color = if (cabinet.streak >= 3) palette.moneyGold else accentColor,
        fontSize = 11.sp,
        fontWeight = FontWeight.ExtraBold,
      )
      val moneyLabel =
        if (cabinet.nextIsMoneyBall) "MONEY BALL 2× READY!"
        else "MONEY IN ${cabinet.shotsUntilMoney}"
      Text(
        text = moneyLabel,
        color = if (cabinet.nextIsMoneyBall) palette.moneyGold else Color.White.copy(alpha = 0.72f),
        fontSize = 11.sp,
        fontWeight = if (cabinet.nextIsMoneyBall) FontWeight.Black else FontWeight.SemiBold,
      )
      val pct = if (cabinet.attempts > 0) (cabinet.makes * 100) / cabinet.attempts else 0
      Text(
        text = "${cabinet.makes}/${cabinet.attempts} ($pct%)",
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
        color = Color.White.copy(alpha = 0.75f),
      )
    }

    // Main Arcade Basketball Court & Oscillating Arrow Canvas
    val courtShape = RoundedCornerShape(18.dp)
    val frameCol = if (cabinet.streak >= 3) palette.moneyGold else accentColor
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .shadow(10.dp, courtShape, spotColor = frameCol.copy(alpha = 0.42f))
          .clip(courtShape)
          .border(
            width = if (cabinet.streak >= 3) 2.2.dp else 1.5.dp,
            brush = Brush.verticalGradient(listOf(lerp(frameCol, Color.White, 0.45f), frameCol.copy(alpha = 0.45f))),
            shape = courtShape,
          ),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawHoopsCabinet(
          cabinet = cabinet,
          palette = palette,
          accentColor = accentColor,
          isClutch = isClutch,
          popupPaint = popupPaint,
        )
      }
    }

    // Dedicated Tactile 3D Glossy LAUNCH Button (for human players) or CPU badge
    if (isInteractive) {
      Spacer(Modifier.height(6.dp))
      val isMoney = cabinet.nextIsMoneyBall
      val btnColor = if (isMoney) palette.moneyGold else accentColor
      AppStoreGlossyButton(
        onClick = onLaunch,
        accentColor = btnColor,
        height = 52.dp,
        cornerRadius = 15.dp,
        modifier = Modifier.fillMaxWidth(0.78f).testTag(testTag),
      ) {
        Icon(
          imageVector = Icons.Default.SportsBasketball,
          contentDescription = null,
          tint = Color.Black,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = if (isMoney) "LAUNCH MONEY BALL 2×" else "LAUNCH BALL",
          fontWeight = FontWeight.Black,
          fontSize = 15.sp,
          letterSpacing = 0.8.sp,
          color = Color.Black,
        )
      }
    } else {
      Spacer(Modifier.height(4.dp))
      Box(
        modifier =
          Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.p2Color.copy(alpha = 0.16f))
            .border(1.dp, palette.p2Color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 4.dp),
      ) {
        Text(
          text = "CPU AUTO-SHOOTER ACTIVE",
          color = palette.p2Color,
          fontSize = 10.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 1.sp,
        )
      }
    }
  }
}

private fun DrawScope.drawHoopsCabinet(
  cabinet: HoopsCabinetState,
  palette: HoopsPaletteId,
  accentColor: Color,
  isClutch: Boolean,
  popupPaint: Paint,
) {
  val w = size.width
  val h = size.height

  // 1. Arcade Cabinet Stadium Background + Overhead Floodlights + Perspective Hardwood Ramp
  drawRect(
    brush = Brush.verticalGradient(listOf(palette.bgTop, lerp(palette.bgTop, palette.bgBot, 0.55f), palette.bgBot)),
    size = size,
  )
  // Sweeping stadium overhead floodlight blooms
  drawCircle(
    brush = Brush.radialGradient(listOf(accentColor.copy(alpha = 0.16f), Color.Transparent), Offset(w * 0.22f, h * 0.06f), w * 0.45f),
    radius = w * 0.45f,
    center = Offset(w * 0.22f, h * 0.06f),
  )
  drawCircle(
    brush = Brush.radialGradient(listOf(palette.ledAccent.copy(alpha = 0.14f), Color.Transparent), Offset(w * 0.78f, h * 0.06f), w * 0.45f),
    radius = w * 0.45f,
    center = Offset(w * 0.78f, h * 0.06f),
  )

  // Glossy perspective court ramp converging toward the backboard
  val rampPath =
    Path().apply {
      moveTo(w * 0.04f, h)
      lineTo(w * 0.18f, h * 0.46f)
      lineTo(w * 0.82f, h * 0.46f)
      lineTo(w * 0.96f, h)
      close()
    }
  drawPath(
    rampPath,
    brush = Brush.verticalGradient(listOf(Color(0xFFB45309).copy(alpha = 0.18f), Color(0xFF78350F).copy(alpha = 0.08f)), h * 0.46f, h),
  )
  // Perspective lane guide lines & metallic side cage rails
  for (i in 0..4) {
    val frac = i / 4f
    val topX = w * (0.18f + frac * 0.64f)
    val botX = w * (0.04f + frac * 0.92f)
    val isEdge = i == 0 || i == 4
    drawLine(
      color = if (isEdge) accentColor.copy(alpha = 0.42f) else palette.cageTint,
      start = Offset(topX, h * 0.46f),
      end = Offset(botX, h),
      strokeWidth = if (isEdge) 2.6f else 1.2f,
    )
  }
  for (row in 1..3) {
    val ry = h * (0.46f + row * 0.14f)
    drawLine(palette.cageTint.copy(alpha = 0.20f), Offset(w * 0.06f, ry), Offset(w * 0.94f, ry), strokeWidth = 1f)
  }

  val hoopCx = cabinet.hoopX * w
  val hoopY = ArcadeHoopsEngine.HOOP_Y * h
  val rimHalfW = ArcadeHoopsEngine.RIM_HALF_WIDTH * w
  val rimShakeOffset = sin(cabinet.rimShake * 28f) * cabinet.rimShake * 3.5f

  // 2. Backboard Pole & Illuminated Glass Backboard
  val boardW = ArcadeHoopsEngine.BACKBOARD_HALF_WIDTH * 2f * w
  val boardH = h * 0.25f
  val boardLeft = hoopCx - boardW * 0.5f
  val boardTop = (hoopY - boardH * 0.80f).coerceAtLeast(h * 0.03f)

  // Glowing "ON FIRE" / Clutch LED aura behind backboard
  if (cabinet.streak >= 3 || isClutch) {
    val auraColor = if (cabinet.streak >= 3) palette.moneyGold else palette.rimColor
    drawRoundRect(
      brush = Brush.radialGradient(listOf(auraColor.copy(alpha = 0.44f), Color.Transparent), Offset(hoopCx, boardTop + boardH * 0.5f), boardW * 0.85f),
      topLeft = Offset(boardLeft - 14f, boardTop - 10f),
      size = Size(boardW + 28f, boardH + 20f),
      cornerRadius = CornerRadius(18f, 18f),
    )
  }

  // Brushed chrome sliding rail behind the backboard
  drawLine(
    brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.4f)), boardTop + boardH * 0.38f, boardTop + boardH * 0.46f),
    start = Offset(w * 0.12f, boardTop + boardH * 0.42f),
    end = Offset(w * 0.88f, boardTop + boardH * 0.42f),
    strokeWidth = 6f,
    cap = StrokeCap.Round,
  )

  // Backboard acrylic glass panel with diagonal studio glass reflections
  val flashAlpha = (cabinet.backboardFlash * 0.45f).coerceIn(0f, 0.45f)
  drawRoundRect(
    brush =
      Brush.linearGradient(
        listOf(
          Color.White.copy(alpha = 0.28f + flashAlpha * 0.4f),
          palette.backboardTint.copy(alpha = (palette.backboardTint.alpha + flashAlpha).coerceAtMost(0.88f)),
          Color.White.copy(alpha = 0.16f),
        ),
        start = Offset(boardLeft, boardTop),
        end = Offset(boardLeft + boardW, boardTop + boardH),
      ),
    topLeft = Offset(boardLeft, boardTop),
    size = Size(boardW, boardH),
    cornerRadius = CornerRadius(10f, 10f),
  )
  // Diagonal glass reflection streak
  drawLine(
    color = Color.White.copy(alpha = 0.24f),
    start = Offset(boardLeft + boardW * 0.16f, boardTop + 4f),
    end = Offset(boardLeft + boardW * 0.34f, boardTop + boardH - 4f),
    strokeWidth = 6f,
    cap = StrokeCap.Round,
  )
  drawRoundRect(
    brush =
      Brush.linearGradient(
        listOf(Color.White.copy(alpha = 0.92f), if (cabinet.backboardFlash > 0.1f) palette.moneyGold else accentColor.copy(alpha = 0.85f), Color.White.copy(alpha = 0.65f)),
        Offset(boardLeft, boardTop),
        Offset(boardLeft + boardW, boardTop + boardH),
      ),
    topLeft = Offset(boardLeft, boardTop),
    size = Size(boardW, boardH),
    cornerRadius = CornerRadius(10f, 10f),
    style = Stroke(width = 3.0f),
  )

  // Inner shooter's glowing LED target square on backboard
  val sqW = rimHalfW * 1.45f
  val sqH = boardH * 0.44f
  val sqLeft = hoopCx - sqW * 0.5f
  val sqTop = hoopY - sqH - 2f
  drawRect(
    color = if (cabinet.streak >= 3) palette.moneyGold else palette.rimColor,
    topLeft = Offset(sqLeft, sqTop),
    size = Size(sqW, sqH),
    style = Stroke(width = 2.8f),
  )

  // 3. Back Half of Orange Rim
  val rimCenterY = hoopY + rimShakeOffset
  drawOval(
    color = palette.rimColor.copy(alpha = 0.75f),
    topLeft = Offset(hoopCx - rimHalfW, rimCenterY - 6f),
    size = Size(rimHalfW * 2f, 12f),
    style = Stroke(width = 4f),
  )

  // 4. Balls currently dropping THROUGH the net (z >= 1.0f) are drawn behind the front rim & net front!
  val baseBallR = (minOf(w, h) * 0.088f).coerceIn(13f, 26f)
  for (ball in cabinet.balls) {
    if (ball.z >= 1.0f) {
      drawBasketball(ball, w, h, baseBallR, palette)
    }
  }

  // 5. Animated Woven Mesh Net
  val netHeight = h * 0.145f
  val netTopY = rimCenterY + 2f
  val netBotY = netTopY + netHeight
  val rippleSway = sin(cabinet.netRipple * 18f) * cabinet.netRipple * rimHalfW * 0.34f
  val rippleFlare = cabinet.netRipple * rimHalfW * 0.18f
  val topLeftX = hoopCx - rimHalfW * 0.92f
  val topRightX = hoopCx + rimHalfW * 0.92f
  val botLeftX = hoopCx - rimHalfW * 0.52f + rippleSway - rippleFlare
  val botRightX = hoopCx + rimHalfW * 0.52f + rippleSway + rippleFlare

  val strands = 6
  for (i in 0..strands) {
    val f = i / strands.toFloat()
    val tx = topLeftX + (topRightX - topLeftX) * f
    val bx = botLeftX + (botRightX - botLeftX) * f
    drawLine(
      color = Color.White.copy(alpha = 0.85f),
      start = Offset(tx, netTopY),
      end = Offset(bx, netBotY),
      strokeWidth = 1.6f,
    )
    // Diagonal crisscross mesh
    if (i < strands) {
      val fNext = (i + 1) / strands.toFloat()
      val tx2 = topLeftX + (topRightX - topLeftX) * fNext
      val bx2 = botLeftX + (botRightX - botLeftX) * fNext
      val midY = (netTopY + netBotY) * 0.5f
      val midX1 = (tx + bx2) * 0.5f
      val midX2 = (tx2 + bx) * 0.5f
      drawLine(Color.White.copy(alpha = 0.55f), Offset(tx, netTopY), Offset(midX1, midY), strokeWidth = 1.2f)
      drawLine(Color.White.copy(alpha = 0.55f), Offset(tx2, netTopY), Offset(midX2, midY), strokeWidth = 1.2f)
      drawLine(Color.White.copy(alpha = 0.55f), Offset(midX1, midY), Offset(bx2, netBotY), strokeWidth = 1.2f)
      drawLine(Color.White.copy(alpha = 0.55f), Offset(midX2, midY), Offset(bx, netBotY), strokeWidth = 1.2f)
    }
  }

  // 6. Front Rim Bar (vibrant orange-red iron with specular highlight)
  drawLine(
    color = palette.rimColor,
    start = Offset(hoopCx - rimHalfW, rimCenterY + 3f),
    end = Offset(hoopCx + rimHalfW, rimCenterY + 3f),
    strokeWidth = 5.5f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = Color.White.copy(alpha = 0.45f),
    start = Offset(hoopCx - rimHalfW * 0.8f, rimCenterY + 1.5f),
    end = Offset(hoopCx + rimHalfW * 0.8f, rimCenterY + 1.5f),
    strokeWidth = 1.6f,
    cap = StrokeCap.Round,
  )

  // 7. Oscillating Direction Arrow & Launcher Pedestal at Bottom Center
  val launchX = ArcadeHoopsEngine.LAUNCHER_X * w
  val launchY = ArcadeHoopsEngine.LAUNCHER_Y * h + cabinet.launchRecoil * 8f

  // Sweep arc gauge track behind the moving arrow
  val gaugeR = h * 0.23f
  drawArc(
    color = Color.White.copy(alpha = 0.16f),
    startAngle = -90f - ArcadeHoopsEngine.MAX_ARROW_DEG,
    sweepAngle = ArcadeHoopsEngine.MAX_ARROW_DEG * 2f,
    useCenter = false,
    topLeft = Offset(launchX - gaugeR, launchY - gaugeR),
    size = Size(gaugeR * 2f, gaugeR * 2f),
    style = Stroke(width = 4f, cap = StrokeCap.Round),
  )

  // Oscillating Direction Arrow pointing along cabinet.arrowAngleDeg
  val arrowRad = (cabinet.arrowAngleDeg - 90f) * (PI / 180.0)
  val dirX = cos(arrowRad).toFloat()
  val dirY = sin(arrowRad).toFloat()
  val arrowLen = h * 0.29f
  val arrowStart = Offset(launchX + dirX * (baseBallR * 1.15f), launchY + dirY * (baseBallR * 1.15f))
  val arrowTip = Offset(launchX + dirX * arrowLen, launchY + dirY * arrowLen)
  val arrowColor = if (cabinet.nextIsMoneyBall) palette.moneyGold else accentColor

  // Dashed extended aim sightline so players clearly feel the sweeping direction!
  val sightEnd = Offset(launchX + dirX * (h * 0.48f), launchY + dirY * (h * 0.48f))
  drawLine(
    color = arrowColor.copy(alpha = 0.32f),
    start = arrowTip,
    end = sightEnd,
    strokeWidth = 2.4f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 9f), 0f),
  )

  // Glowing outer halo + bold inner arrow shaft
  drawLine(
    color = arrowColor.copy(alpha = 0.35f),
    start = arrowStart,
    end = arrowTip,
    strokeWidth = 12f,
    cap = StrokeCap.Round,
  )
  drawLine(
    color = arrowColor,
    start = arrowStart,
    end = arrowTip,
    strokeWidth = 5.5f,
    cap = StrokeCap.Round,
  )

  // Crisp Triangular Arrowhead
  val perpX = -dirY
  val perpY = dirX
  val headLen = 18f
  val headHalfW = 11f
  val headPath =
    Path().apply {
      moveTo(arrowTip.x + dirX * 5f, arrowTip.y + dirY * 5f)
      lineTo(arrowTip.x - dirX * headLen + perpX * headHalfW, arrowTip.y - dirY * headLen + perpY * headHalfW)
      lineTo(arrowTip.x - dirX * headLen - perpX * headHalfW, arrowTip.y - dirY * headLen - perpY * headHalfW)
      close()
    }
  drawPath(headPath, color = arrowColor)
  drawPath(headPath, color = Color.White.copy(alpha = 0.7f), style = Stroke(width = 1.6f))

  // Launcher Cradle & Ready Basketball
  drawRoundRect(
    color = Color.White.copy(alpha = 0.14f),
    topLeft = Offset(launchX - baseBallR * 1.35f, launchY + baseBallR * 0.45f),
    size = Size(baseBallR * 2.7f, 10f),
    cornerRadius = CornerRadius(6f, 6f),
  )
  val readyScale = 1f - cabinet.launchCooldownFrac * 0.25f
  drawBasketballBody(
    center = Offset(launchX, launchY),
    radius = baseBallR * readyScale,
    spinDeg = cabinet.arrowAngleDeg * 1.6f,
    isMoneyBall = cabinet.nextIsMoneyBall,
    alpha = if (cabinet.launchCooldownFrac > 0.4f) 0.55f else 1f,
    palette = palette,
  )

  // 8. In-flight & rebounding basketballs (z < 1.0f) drawn in front of rim!
  for (ball in cabinet.balls) {
    if (ball.z < 1.0f) {
      drawBasketball(ball, w, h, baseBallR, palette)
    }
  }

  // 9. Celebratory swish sparks
  for (pt in cabinet.particles) {
    drawCircle(
      color = (if (pt.isGold) palette.moneyGold else accentColor).copy(alpha = pt.life.coerceIn(0f, 1f)),
      radius = (3.5f + pt.life * 2.5f),
      center = Offset(pt.x * w, pt.y * h),
    )
  }

  // 10. Floating Score Popups ("SWISH +3!", "MONEY SWISH +6!", "RIM OUT")
  for (pop in cabinet.popups) {
    val px = pop.x * w
    val py = pop.y * h
    val col = if (pop.isGold) palette.moneyGold else Color(0xFFFCA5A5)
    popupPaint.textSize = (h * 0.072f).coerceIn(22f, 36f)
    popupPaint.color = Color.Black.copy(alpha = pop.life * 0.85f).toArgb()
    drawContext.canvas.nativeCanvas.drawText(pop.text, px + 2f, py + 2f, popupPaint)
    popupPaint.color = col.copy(alpha = pop.life).toArgb()
    drawContext.canvas.nativeCanvas.drawText(pop.text, px, py, popupPaint)
  }
}

private fun DrawScope.drawBasketball(
  ball: HoopsBallState,
  w: Float,
  h: Float,
  baseRadius: Float,
  palette: HoopsPaletteId,
) {
  drawBasketballBody(
    center = Offset(ball.x * w, ball.y * h),
    radius = baseRadius * ball.scale,
    spinDeg = ball.spinDeg,
    isMoneyBall = ball.isMoneyBall,
    alpha = ball.alpha,
    palette = palette,
  )
}

private fun DrawScope.drawBasketballBody(
  center: Offset,
  radius: Float,
  spinDeg: Float,
  isMoneyBall: Boolean,
  alpha: Float,
  palette: HoopsPaletteId,
) {
  val baseColor = if (isMoneyBall) palette.moneyGold else palette.ballOrange
  val shadowColor = if (isMoneyBall) Color(0xFFB45309) else Color(0xFF9A3412)
  val seamColor = if (isMoneyBall) Color(0xFF78350F) else Color(0xFF271308)

  // Soft cast drop shadow + radiant golden Money Ball aura
  drawCircle(
    color = Color.Black.copy(alpha = 0.28f * alpha),
    radius = radius * 1.04f,
    center = center + Offset(radius * 0.12f, radius * 0.18f),
  )
  if (isMoneyBall) {
    drawCircle(
      brush = Brush.radialGradient(listOf(palette.moneyGold.copy(alpha = 0.52f * alpha), Color.Transparent), center, radius * 1.62f),
      radius = radius * 1.62f,
      center = center,
    )
  }

  // Rich 3D PBR-lit leather/gold spherical gradient
  drawCircle(
    brush =
      Brush.radialGradient(
        colorStops =
          arrayOf(
            0.0f to lerp(baseColor, Color.White, 0.58f).copy(alpha = alpha),
            0.35f to baseColor.copy(alpha = alpha),
            0.82f to shadowColor.copy(alpha = alpha),
            1.0f to lerp(baseColor, Color.White, 0.22f).copy(alpha = alpha),
          ),
        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
        radius = radius * 1.38f,
      ),
    radius = radius,
    center = center,
  )

  // Rotating basketball seams
  rotate(degrees = spinDeg, pivot = center) {
    val seamStroke = (radius * 0.11f).coerceIn(1.2f, 2.6f)
    drawLine(
      color = seamColor.copy(alpha = 0.85f * alpha),
      start = Offset(center.x - radius * 0.94f, center.y),
      end = Offset(center.x + radius * 0.94f, center.y),
      strokeWidth = seamStroke,
    )
    drawLine(
      color = seamColor.copy(alpha = 0.85f * alpha),
      start = Offset(center.x, center.y - radius * 0.94f),
      end = Offset(center.x, center.y + radius * 0.94f),
      strokeWidth = seamStroke,
    )
    drawArc(
      color = seamColor.copy(alpha = 0.78f * alpha),
      startAngle = -55f,
      sweepAngle = 110f,
      useCenter = false,
      topLeft = Offset(center.x - radius * 1.35f, center.y - radius * 0.85f),
      size = Size(radius * 1.15f, radius * 1.7f),
      style = Stroke(width = seamStroke),
    )
    drawArc(
      color = seamColor.copy(alpha = 0.78f * alpha),
      startAngle = 125f,
      sweepAngle = 110f,
      useCenter = false,
      topLeft = Offset(center.x + radius * 0.20f, center.y - radius * 0.85f),
      size = Size(radius * 1.15f, radius * 1.7f),
      style = Stroke(width = seamStroke),
    )
  }

  // Glossy clear-coat dome sheen + pinpoint specular catchlight + rim outline
  drawOval(
    brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.38f * alpha), Color.Transparent), center.y - radius * 0.86f, center.y - radius * 0.10f),
    topLeft = Offset(center.x - radius * 0.54f, center.y - radius * 0.84f),
    size = Size(radius * 1.08f, radius * 0.52f),
  )
  drawCircle(
    color = Color.White.copy(alpha = 0.78f * alpha),
    radius = radius * 0.14f,
    center = Offset(center.x - radius * 0.34f, center.y - radius * 0.36f),
  )
  drawCircle(
    brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.45f * alpha), seamColor.copy(alpha = 0.75f * alpha)), center - Offset(radius, radius), center + Offset(radius, radius)),
    radius = radius,
    center = center,
    style = Stroke(width = 1.8f),
  )
}
