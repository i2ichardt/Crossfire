package com.example.ui.balloonarchery

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.balloonarchery.BalloonArcheryEngine
import com.example.balloonarchery.BalloonArcherySnapshot
import com.example.balloonarchery.BalloonCourtSnapshot
import com.example.balloonarchery.BalloonMatchPhase
import com.example.balloonarchery.FloatingBalloon
import com.example.balloonarchery.FlyingArrow
import com.example.data.LeaderboardStore
import com.example.model.BalloonArcherySettings
import com.example.model.BalloonKind
import com.example.model.BalloonPaletteId
import com.example.model.BalloonPlayerSetup
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.theme.AppStoreGlassCard
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BalloonArcheryArenaScreen(
  settings: BalloonArcherySettings,
  snapshot: BalloonArcherySnapshot,
  onBowAim: (Int, Float, Float, Boolean) -> Unit,
  onBowRelease: (Int, Float, Float) -> Unit,
  onStartSecondTurn: () -> Unit,
  onSkipCpuTurn: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val p = settings.paletteId
  val p1Label = LeaderboardStore.p1Name.take(10)
  val p2Label =
    if (settings.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU) "CPU"
    else LeaderboardStore.p2Name.take(10)

  val secsLeft = ceil(snapshot.timeRemainingSec.toDouble()).toInt().coerceAtLeast(0)
  val timeText = "%d:%02d".format(secsLeft / 60, secsLeft % 60)

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(p.hudSurface)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    if (snapshot.phase == BalloonMatchPhase.PLAYING_SPLIT) {
      val isP2Human = settings.playerSetup == BalloonPlayerSetup.TWO_PLAYER_LOCAL

      // TOP HALF: Player 2 / CPU Archery Lane (rotated 180 deg in 2P Local so P2's Bow Control Deck sits under P2's playfield)
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isP2Human) 180f else 0f },
      ) {
        BalloonRangeCanvas(
          court = snapshot.p2,
          palette = p,
          accent = p.p2Accent,
          playerLabel = p2Label,
          isHumanControlled = isP2Human,
          modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds().testTag("balloon_p2_range"),
        )
        if (isP2Human) {
          BowControlDeck(
            court = snapshot.p2,
            palette = p,
            accent = p.p2Accent,
            compact = true,
            enabled = true,
            onAim = { angle, power, drawing -> onBowAim(2, angle, power, drawing) },
            onRelease = { angle, power -> onBowRelease(2, angle, power) },
            testTagPrefix = "balloon_p2",
          )
        }
      }

      // CENTER SPLIT-SCREEN FROSTED GLASS HUD DIVIDER BAR
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                listOf(lerp(p.hudSurface, Color.White, 0.08f), p.hudSurface, lerp(p.hudSurface, Color.Black, 0.25f)),
              ),
            )
            .border(
              width = 1.dp,
              brush = Brush.horizontalGradient(listOf(p.p1Accent.copy(alpha = 0.55f), p.goldAccent.copy(alpha = 0.78f), p.p2Accent.copy(alpha = 0.55f))),
              shape = RoundedCornerShape(0.dp),
            ),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          ScoreBadge(label = p1Label, score = snapshot.p1.score, accent = p.p1Accent)
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              timeText,
              style = MonoTabularStyle.copy(fontSize = 17.sp, fontWeight = FontWeight.Black),
              color = if (secsLeft <= 10) Color(0xFFF87171) else p.goldAccent,
            )
            Text("SPLIT-SCREEN", style = MonoTabularStyle.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold), color = p.textMuted)
          }
          ScoreBadge(label = p2Label, score = snapshot.p2.score, accent = p.p2Accent)
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RetroArtToggleChip(accent = p.goldAccent)
            AppStoreGlassIconButton(
              onClick = onPauseClick,
              surfaceColor = p.hudSurface,
              borderColor = p.goldAccent,
              modifier = Modifier.testTag("balloon_pause_button"),
            ) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = p.textPrimary)
            }
          }
        }
      }

      // BOTTOM HALF: Player 1 Archery Lane + Dedicated Bow Control Deck Underneath
      Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
        BalloonRangeCanvas(
          court = snapshot.p1,
          palette = p,
          accent = p.p1Accent,
          playerLabel = p1Label,
          isHumanControlled = true,
          modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds().testTag("balloon_p1_range"),
        )
        BowControlDeck(
          court = snapshot.p1,
          palette = p,
          accent = p.p1Accent,
          compact = true,
          enabled = true,
          onAim = { angle, power, drawing -> onBowAim(1, angle, power, drawing) },
          onRelease = { angle, power -> onBowRelease(1, angle, power) },
          testTagPrefix = "balloon_p1",
        )
      }
    } else {
      // FULL-SCREEN TURN-BASED OR SOLO RANGE
      val activeIsP2 = snapshot.phase == BalloonMatchPhase.PLAYING_P2_TURN
      val activeCourt = if (activeIsP2) snapshot.p2 else snapshot.p1
      val activeAccent = if (activeIsP2) p.p2Accent else p.p1Accent
      val activeHuman =
        snapshot.phase == BalloonMatchPhase.PLAYING_P1_TURN ||
          (snapshot.phase == BalloonMatchPhase.PLAYING_P2_TURN && settings.playerSetup == BalloonPlayerSetup.TWO_PLAYER_LOCAL)
      val activeLabel =
        when {
          settings.playerSetup == BalloonPlayerSetup.SOLO_HIGHSCORE -> "$p1Label SOLO"
          activeIsP2 -> "$p2Label'S TURN"
          else -> "$p1Label'S TURN"
        }

      // Top Frosted-Glass Broadcast HUD
      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(
                listOf(lerp(p.hudSurface, Color.White, 0.08f), p.hudSurface, lerp(p.hudSurface, Color.Black, 0.22f)),
              ),
            )
            .border(
              width = 1.dp,
              brush = Brush.horizontalGradient(listOf(activeAccent.copy(alpha = 0.62f), p.goldAccent.copy(alpha = 0.65f), activeAccent.copy(alpha = 0.45f))),
              shape = RoundedCornerShape(0.dp),
            ),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                activeLabel,
                style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                color = activeAccent,
              )
              Text(
                "${activeCourt.score} PTS · ${activeCourt.poppedCount} POPPED",
                style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Black),
                color = Color.White,
              )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                timeText,
                style = MonoTabularStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
                color = if (secsLeft <= 10) Color(0xFFF87171) else p.goldAccent,
              )
              if (settings.playerSetup != BalloonPlayerSetup.SOLO_HIGHSCORE && activeIsP2) {
                Text(
                  "TARGET TO BEAT: ${snapshot.p1.score}",
                  style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                  color = p.p1Accent,
                )
              }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              if (activeIsP2 && settings.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU) {
                AppStoreGlassIconButton(
                  onClick = onSkipCpuTurn,
                  surfaceColor = p.goldAccent,
                  borderColor = Color.White,
                  modifier = Modifier.testTag("balloon_skip_cpu_button"),
                ) {
                  Icon(Icons.Filled.FastForward, contentDescription = "Fast forward CPU turn", tint = Color.Black)
                }
              }
              RetroArtToggleChip(accent = p.goldAccent)
              AppStoreGlassIconButton(
                onClick = onPauseClick,
                surfaceColor = p.hudSurface,
                borderColor = activeAccent,
                modifier = Modifier.testTag("balloon_pause_button"),
              ) {
                Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = p.textPrimary)
              }
            }
          }

          // Compact Glossy Balloon Color-Value Reference Strip
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.Black.copy(alpha = 0.28f))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            BalloonKind.entries.forEach { k ->
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                  modifier =
                    Modifier
                      .size(11.dp)
                      .clip(RoundedCornerShape(50))
                      .background(Brush.radialGradient(listOf(k.highlightColor, k.fillColor, k.outlineColor)))
                      .border(0.8.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50)),
                )
                Text("${k.points}", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = p.textPrimary)
              }
            }
          }
        }
      }

      // Clipped Playfield Range + Handoff Overlay
      Box(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
        BalloonRangeCanvas(
          court = activeCourt,
          palette = p,
          accent = activeAccent,
          playerLabel = if (activeIsP2) p2Label else p1Label,
          isHumanControlled = activeHuman,
          modifier = Modifier.fillMaxSize().clipToBounds().testTag("balloon_fullscreen_range"),
        )

        if (snapshot.phase == BalloonMatchPhase.HANDOFF_TO_P2) {
          Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.78f)).padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            AppStoreGlassCard(
              surfaceTop = lerp(p.hudSurface, Color.White, 0.10f),
              surfaceBottom = lerp(p.hudSurface, Color.Black, 0.30f),
              accentBorder = p.goldAccent,
              cornerRadius = 24.dp,
              borderWidth = 1.6.dp,
              elevation = 16.dp,
              modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
            ) {
              Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text(
                  "TURN 1 COMPLETE!",
                  style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp),
                  color = p.p1Accent,
                )
                Text(
                  "$p1Label SCORED",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = p.textMuted,
                )
                Text(
                  "${snapshot.p1.score} PTS",
                  style = MonoTabularStyle.copy(fontSize = 36.sp, fontWeight = FontWeight.Black),
                  color = p.goldAccent,
                )
                Text(
                  "${snapshot.p1.poppedCount} balloons popped · Same wave queued for $p2Label!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = p.textPrimary,
                  textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                AppStoreGlossyButton(
                  onClick = onStartSecondTurn,
                  accentColor = p.p2Accent,
                  height = 54.dp,
                  modifier = Modifier.fillMaxWidth().testTag("balloon_start_p2_turn_button"),
                ) {
                  Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                  Spacer(Modifier.width(6.dp))
                  Text(
                    if (settings.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU) "WATCH CPU'S TURN" else "START $p2Label'S TURN",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = Color.White,
                  )
                }
                if (settings.playerSetup == BalloonPlayerSetup.ONE_PLAYER_CPU) {
                  OutlinedButton(
                    onClick = onSkipCpuTurn,
                    border = BorderStroke(1.2.dp, p.goldAccent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.goldAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("balloon_simulate_cpu_button"),
                  ) {
                    Icon(Icons.Filled.FastForward, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("SIMULATE CPU RESULT NOW", fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }

      // Dedicated Bow Control Deck positioned cleanly BELOW the playfield
      if (snapshot.phase != BalloonMatchPhase.HANDOFF_TO_P2) {
        BowControlDeck(
          court = activeCourt,
          palette = p,
          accent = activeAccent,
          compact = false,
          enabled = activeHuman,
          onAim = { angle, power, drawing -> onBowAim(if (activeIsP2) 2 else 1, angle, power, drawing) },
          onRelease = { angle, power -> onBowRelease(if (activeIsP2) 2 else 1, angle, power) },
          testTagPrefix = "balloon_main",
        )
      }
    }
  }
}

/**
 * Dedicated ergonomic Bow Control Deck seated cleanly BELOW the archery playfield so fingers
 * never cover balloons or the bow:
 * - Left Aim & Draw Pad: drag up/down to aim the bow angle and drag right/left to dial arrow power;
 *   releasing shoots automatically!
 * - Right Quick-Fire Button: tap or hold-and-release to loose an arrow immediately at the current aim.
 */
@Composable
private fun BowControlDeck(
  court: BalloonCourtSnapshot,
  palette: BalloonPaletteId,
  accent: Color,
  compact: Boolean,
  enabled: Boolean,
  onAim: (Float, Float, Boolean) -> Unit,
  onRelease: (Float, Float) -> Unit,
  testTagPrefix: String,
) {
  val deckHeight = if (compact) 76.dp else 108.dp
  val currentAngle by rememberUpdatedState(court.bowAngleRad)
  val currentPower by rememberUpdatedState(if (court.drawPower > 0.1f) court.drawPower else 0.84f)
  var localPadActive by remember { mutableStateOf(false) }
  var localAimAngle by remember { mutableFloatStateOf(court.bowAngleRad) }
  var localPower by remember { mutableFloatStateOf(0.84f) }

  val angleDegrees = ((-court.bowAngleRad) * (180.0 / PI)).roundToInt()
  val displayPower = if (court.isDrawing) court.drawPower else localPower

  Box(
    modifier =
      Modifier
        .fillMaxWidth()
        .height(deckHeight)
        .background(
          Brush.verticalGradient(
            listOf(lerp(palette.hudSurface, Color.White, 0.08f), palette.hudSurface, lerp(palette.hudSurface, Color.Black, 0.28f)),
          ),
        )
        .border(
          width = 1.dp,
          brush = Brush.horizontalGradient(listOf(accent.copy(alpha = 0.65f), palette.goldAccent.copy(alpha = 0.55f), accent.copy(alpha = 0.65f))),
          shape = RoundedCornerShape(0.dp),
        ),
  ) {
    if (!enabled) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
          "CPU ARCHER AIMING...",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
          color = accent,
        )
      }
    } else {
      Row(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = if (compact) 6.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // 1. Tactile Frosted-Glass Aim & Draw Touchpad (Drag Up/Down = Angle, Drag Left/Right = Tension, Release = Shoot)
        val padShape = RoundedCornerShape(16.dp)
        val borderTint = if (displayPower >= 0.72f && court.isDrawing) palette.goldAccent else accent
        Box(
          modifier =
            Modifier
              .weight(1.45f)
              .fillMaxHeight()
              .shadow(6.dp, padShape, spotColor = borderTint.copy(alpha = 0.35f))
              .clip(padShape)
              .background(
                Brush.verticalGradient(
                  listOf(palette.skyTop.copy(alpha = 0.80f), lerp(palette.hudSurface, Color.Black, 0.25f)),
                ),
              )
              .border(
                width = if (localPadActive || court.isDrawing) 2.dp else 1.2.dp,
                brush = Brush.verticalGradient(listOf(lerp(borderTint, Color.White, 0.4f), borderTint.copy(alpha = 0.45f))),
                shape = padShape,
              )
              .pointerInput(enabled) {
                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  val w = size.width.toFloat().coerceAtLeast(1f)
                  val h = size.height.toFloat().coerceAtLeast(1f)

                  fun mapPad(pt: Offset): Pair<Float, Float> {
                    val normY = (pt.y / h).coerceIn(0f, 1f)
                    val normX = (pt.x / w).coerceIn(0f, 1f)
                    // Top of pad aims high (MIN_ANGLE), bottom of pad aims low (MAX_ANGLE)
                    val ang =
                      BalloonArcheryEngine.MIN_ANGLE +
                        normY * (BalloonArcheryEngine.MAX_ANGLE - BalloonArcheryEngine.MIN_ANGLE)
                    // Horizontal position dials tension (left=0.52 normal, right=1.0 full pierce!)
                    val pwr = (0.52f + normX * 0.48f).coerceIn(0.45f, 1.0f)
                    return ang to pwr
                  }

                  localPadActive = true
                  var (ang, pwr) = mapPad(down.position)
                  localAimAngle = ang
                  localPower = pwr
                  onAim(ang, pwr, true)

                  while (true) {
                    val ev = awaitPointerEvent()
                    val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                    val mapped = mapPad(change.position)
                    ang = mapped.first
                    pwr = mapped.second
                    localAimAngle = ang
                    localPower = pwr
                    if (change.pressed) {
                      onAim(ang, pwr, true)
                    } else {
                      localPadActive = false
                      onRelease(ang, pwr)
                      break
                    }
                  }
                }
              }
              .testTag("${testTagPrefix}_aim_pad"),
        ) {
          // Visual holographic aim elevation & power reticle inside the touchpad
          Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
            val w = size.width
            val h = size.height
            val normAngle =
              ((court.bowAngleRad - BalloonArcheryEngine.MIN_ANGLE) /
                (BalloonArcheryEngine.MAX_ANGLE - BalloonArcheryEngine.MIN_ANGLE))
                .coerceIn(0f, 1f)
            val normPower = ((displayPower - 0.52f) / 0.48f).coerceIn(0f, 1f)

            // Subtle top glass gloss
            drawRect(
              brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent), 0f, h * 0.42f),
              size = Size(w, h * 0.42f),
            )
            // Elevation guide lines
            for (g in 1..3) {
              val gy = h * (g / 4f)
              drawLine(Color.White.copy(alpha = if (g == 2) 0.18f else 0.08f), Offset(0f, gy), Offset(w, gy), strokeWidth = 1.4f)
            }
            // Pierce power threshold zone on right side
            drawRect(
              brush = Brush.horizontalGradient(listOf(Color.Transparent, palette.goldAccent.copy(alpha = 0.22f)), w * 0.42f, w),
              topLeft = Offset(w * 0.42f, 0f),
              size = Size(w * 0.58f, h),
            )
            // Live glossy crosshair orb
            val dotX = (0.12f + normPower * 0.80f) * w
            val dotY = (0.14f + normAngle * 0.72f) * h
            val orbColor = if (displayPower >= 0.72f) palette.goldAccent else accent
            drawLine(orbColor.copy(alpha = 0.50f), Offset(0f, dotY), Offset(w, dotY), strokeWidth = 2f)
            drawLine(orbColor.copy(alpha = 0.28f), Offset(dotX, 0f), Offset(dotX, h), strokeWidth = 1.5f)
            drawCircle(
              brush = Brush.radialGradient(listOf(orbColor.copy(alpha = 0.55f), Color.Transparent), Offset(dotX, dotY), if (compact) 18f else 24f),
              radius = if (compact) 18f else 24f,
              center = Offset(dotX, dotY),
            )
            drawCircle(
              brush = Brush.radialGradient(listOf(Color.White, orbColor, lerp(orbColor, Color.Black, 0.35f)), Offset(dotX - 3f, dotY - 3f), if (compact) 11f else 15f),
              radius = if (compact) 9f else 12f,
              center = Offset(dotX, dotY),
            )
          }

          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
          ) {
            Text(
              text = if (compact) "AIM & DRAW" else "DRAG UP/DOWN AIM · RIGHT = PIERCE",
              style = MonoTabularStyle.copy(fontSize = if (compact) 9.sp else 9.5.sp, fontWeight = FontWeight.Black),
              color = palette.textMuted,
            )
            Text(
              text = "${if (angleDegrees >= 0) "+" else ""}${angleDegrees}° · ${(displayPower * 100).roundToInt()}%",
              style = MonoTabularStyle.copy(fontSize = if (compact) 9.sp else 10.sp, fontWeight = FontWeight.Black),
              color = if (displayPower >= 0.72f) palette.goldAccent else Color.White,
            )
          }
        }

        // 2. Tactile 3D Glossy Metallic Gold Quick-Shoot Button
        val fireShape = RoundedCornerShape(16.dp)
        val goldTop = lerp(palette.goldAccent, Color.White, 0.38f)
        val goldBot = Color(0xFFD97706)
        val goldLip = Color(0xFF78350F)
        Box(
          modifier =
            Modifier
              .weight(0.65f)
              .fillMaxHeight()
              .shadow(10.dp, fireShape, spotColor = palette.goldAccent.copy(alpha = 0.55f))
              .clip(fireShape)
              .background(goldLip)
              .pointerInput(enabled) {
                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  val aimAng = currentAngle
                  val firePower = currentPower.coerceIn(0.76f, 1.0f)
                  onAim(aimAng, firePower, true)
                  while (true) {
                    val ev = awaitPointerEvent()
                    val change = ev.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                      onRelease(currentAngle, firePower)
                      break
                    }
                  }
                }
              }
              .testTag("${testTagPrefix}_fire_button"),
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(bottom = 3.5.dp)
                .clip(fireShape)
                .background(Brush.verticalGradient(listOf(goldTop, palette.goldAccent, goldBot)))
                .border(
                  1.2.dp,
                  Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), Color.Transparent)),
                  fireShape,
                ),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .fillMaxHeight(0.45f)
                  .align(Alignment.TopCenter)
                  .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.32f), Color.Transparent))),
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
              Icon(
                Icons.Filled.GpsFixed,
                contentDescription = "Shoot Arrow",
                tint = Color(0xFF1A1000),
                modifier = Modifier.size(if (compact) 18.dp else 24.dp),
              )
              Text(
                "SHOOT",
                style = MonoTabularStyle.copy(fontSize = if (compact) 11.sp else 13.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp),
                color = Color(0xFF1A1000),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ScoreBadge(label: String, score: Int, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = accent)
    Text("$score", style = MonoTabularStyle.copy(fontSize = 16.sp, fontWeight = FontWeight.Black), color = Color.White)
  }
}

@Composable
private fun BalloonRangeCanvas(
  court: BalloonCourtSnapshot,
  palette: BalloonPaletteId,
  accent: Color,
  playerLabel: String,
  isHumanControlled: Boolean,
  modifier: Modifier = Modifier,
) {
  val artStyle = HubPreferences.spriteArtStyle
  val textPaint =
    remember {
      Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
      }
    }

  // Strictly clip all playfield drawing to bounds so floating balloons NEVER bleed onto HUD/UI!
  Box(modifier = modifier.clipToBounds()) {
    Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
      val w = size.width
      val h = size.height
      val isPixel = artStyle != SpriteArtStyle.VECTOR_CLASSIC

      // 1. Rich Multi-Layered Carnival Stadium Sky Backdrop
      val skyMid = lerp(palette.skyTop, palette.skyBottom, 0.52f)
      drawRect(Brush.verticalGradient(listOf(palette.skyTop, skyMid, palette.skyBottom)))

      // Subtle cloud puffs / sweeping stadium floodlights or retro pixel sky bands
      if (isPixel) {
        val bandCount = if (artStyle == SpriteArtStyle.PIXEL_8BIT) 6 else 10
        for (i in 0 until bandCount) {
          val y0 = h * (i.toFloat() / bandCount)
          drawRect(Color.White.copy(alpha = if (i % 2 == 0) 0.04f else 0f), Offset(0f, y0), Size(w, h / bandCount))
        }
      } else {
        // Warm overhead carnival stadium spotlight cones
        val beamLeft =
          Path().apply {
            moveTo(w * 0.05f, 0f)
            lineTo(w * 0.24f, 0f)
            lineTo(w * 0.62f, h * 0.85f)
            lineTo(w * 0.22f, h * 0.85f)
            close()
          }
        drawPath(beamLeft, Brush.verticalGradient(listOf(palette.goldAccent.copy(alpha = 0.14f), Color.Transparent), 0f, h * 0.85f))

        val beamRight =
          Path().apply {
            moveTo(w * 0.78f, 0f)
            lineTo(w * 0.96f, 0f)
            lineTo(w * 0.80f, h * 0.82f)
            lineTo(w * 0.44f, h * 0.82f)
            close()
          }
        drawPath(beamRight, Brush.verticalGradient(listOf(accent.copy(alpha = 0.12f), Color.Transparent), 0f, h * 0.82f))

        // Horizon atmospheric glow
        drawCircle(
          brush = Brush.radialGradient(listOf(palette.goldAccent.copy(alpha = 0.18f), Color.Transparent), Offset(w * 0.66f, h * 0.78f), w * 0.55f),
          radius = w * 0.55f,
          center = Offset(w * 0.66f, h * 0.78f),
        )

        // Sculpted volumetric clouds
        fun drawCloud(cx: Float, cy: Float, sc: Float) {
          val cloudGlow = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.04f)), cy - sc, cy + sc)
          drawOval(cloudGlow, Offset(cx - sc * 1.4f, cy - sc * 0.55f), Size(sc * 2.8f, sc * 1.05f))
          drawCircle(cloudGlow, sc * 0.68f, Offset(cx - sc * 0.45f, cy - sc * 0.28f))
          drawCircle(cloudGlow, sc * 0.56f, Offset(cx + sc * 0.48f, cy - sc * 0.18f))
        }
        drawCloud(w * 0.34f, h * 0.20f, w * 0.09f)
        drawCloud(w * 0.76f, h * 0.28f, w * 0.08f)
      }

      // Distant parallax hill ridge
      val backHill =
        Path().apply {
          moveTo(0f, h)
          lineTo(0f, h * 0.82f)
          quadraticTo(w * 0.34f, h * 0.72f, w * 0.64f, h * 0.82f)
          quadraticTo(w * 0.85f, h * 0.88f, w, h * 0.78f)
          lineTo(w, h)
          close()
        }
      drawPath(backHill, lerp(palette.hillColor, palette.skyTop, 0.35f).copy(alpha = 0.52f))

      // Foreground shaded rolling grassy hill with sunlit crest rim
      val hill =
        Path().apply {
          moveTo(0f, h)
          lineTo(0f, h * 0.88f)
          quadraticTo(w * 0.25f, h * 0.80f, w * 0.52f, h * 0.88f)
          quadraticTo(w * 0.78f, h * 0.94f, w, h * 0.85f)
          lineTo(w, h)
          close()
        }
      drawPath(
        hill,
        Brush.verticalGradient(
          listOf(lerp(palette.hillColor, Color.White, 0.16f).copy(alpha = 0.82f), lerp(palette.hillColor, Color.Black, 0.38f).copy(alpha = 0.92f)),
          h * 0.80f,
          h,
        ),
      )

      // Luminous archery firing-line guide divider behind bow
      val bowCenter = Offset(w * BalloonArcheryEngine.BOW_X, h * BalloonArcheryEngine.BOW_Y)
      drawLine(
        brush = Brush.verticalGradient(listOf(Color.Transparent, accent.copy(alpha = 0.34f), Color.White.copy(alpha = 0.24f), Color.Transparent)),
        start = Offset(w * 0.20f, 0f),
        end = Offset(w * 0.20f, h),
        strokeWidth = 2.4f,
      )

      // 2. Dotted Aim Sight Arc with soft neon bloom
      if (isHumanControlled) {
        val previewPower = if (court.isDrawing) court.drawPower else 0.84f
        val speed = 0.92f + (1.68f - 0.92f) * previewPower
        val vx = cos(court.bowAngleRad) * speed
        val vy = sin(court.bowAngleRad) * speed
        val baseAlpha = if (court.isDrawing) 0.88f else 0.38f
        val isPiercing = court.isDrawing && court.drawPower >= 0.72f
        val dotTint = if (isPiercing) palette.goldAccent else Color.White
        for (step in 1..8) {
          val t = step * 0.044f
          val px = (BalloonArcheryEngine.BOW_X + vx * t) * w
          val py = (BalloonArcheryEngine.BOW_Y + vy * t + 0.5f * 0.44f * t * t) * h
          val alpha = (1f - step / 10f) * baseAlpha
          drawCircle(dotTint.copy(alpha = alpha * 0.32f), radius = if (court.isDrawing) 9.5f else 6.5f, center = Offset(px, py))
          drawCircle(dotTint.copy(alpha = alpha), radius = if (court.isDrawing) 4.4f else 3.2f, center = Offset(px, py))
        }
      }

      // 3. Draw Floating Colored Balloons (clipped cleanly inside playfield bounds)
      court.balloons.forEach { balloon ->
        drawBalloon(balloon, w, h, isPixel, textPaint)
      }

      // 4. Draw Pop Confetti & Shockwave Bursts
      court.bursts.forEach { burst ->
        val progress = (burst.age / burst.maxAge).coerceIn(0f, 1f)
        val cx = burst.x * w
        val cy = burst.y * h
        val maxR = min(w, h) * 0.105f * progress
        val alpha = 1f - progress
        // Luminous inner flash
        drawCircle(
          brush = Brush.radialGradient(listOf(Color.White.copy(alpha = alpha * 0.55f), burst.kind.highlightColor.copy(alpha = alpha * 0.25f), Color.Transparent), Offset(cx, cy), maxR * 1.1f + 2f),
          radius = maxR * 1.1f + 2f,
          center = Offset(cx, cy),
        )
        drawCircle(
          color = burst.kind.highlightColor.copy(alpha = alpha * 0.78f),
          radius = maxR,
          center = Offset(cx, cy),
          style = Stroke(width = 4.5f * alpha + 1f),
        )
        for (i in 0 until 10) {
          val ang = (i * (2f * PI.toFloat() / 10f)) + progress * 0.48f
          val dist = maxR * (if (i % 2 == 0) 1.22f else 0.86f)
          val px = cx + cos(ang) * dist
          val py = cy + sin(ang) * dist
          val chipCol = if (i % 3 == 0) Color.White else if (i % 2 == 0) burst.kind.highlightColor else burst.kind.fillColor
          drawCircle(chipCol.copy(alpha = alpha), radius = 4.8f * alpha + 1.4f, center = Offset(px, py))
        }
      }

      // 5. Draw Flying Feathered Arrows
      court.arrows.forEach { arrow ->
        drawArrow(arrow, w, h, palette, accent)
      }

      // 6. Draw Mounted Sculpted 3D Recurve Bow on the Left Side
      drawBowOnSide(
        center = bowCenter,
        scale = min(w, h) * 0.135f,
        angleRad = court.bowAngleRad,
        drawPower = court.drawPower,
        isDrawing = court.isDrawing,
        palette = palette,
        accent = accent,
      )

      // 7. Draw Floating Score Callouts
      court.callouts.forEach { callout ->
        val alpha = (1f - callout.age / callout.maxAge).coerceIn(0f, 1f)
        textPaint.textSize = (if (callout.isCombo) 38f else 30f)
        textPaint.color =
          (if (callout.isCombo) palette.goldAccent else Color.White).copy(alpha = alpha).toArgb()
        textPaint.setShadowLayer(8f, 0f, 3f, Color.Black.copy(alpha = alpha * 0.90f).toArgb())
        drawContext.canvas.nativeCanvas.drawText(callout.text, callout.x * w, callout.y * h, textPaint)
      }
    }

    // Corner Frosted-Glass HUD Pill on the court (shows player tag, score & wind)
    Row(
      modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.hudSurface.copy(alpha = 0.84f),
        border = BorderStroke(1.2.dp, lerp(accent, Color.White, 0.35f).copy(alpha = 0.78f)),
        shadowElevation = 6.dp,
      ) {
        Text(
          text = "$playerLabel · ${court.score} PTS",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
          color = lerp(accent, Color.White, 0.25f),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }
      if (court.windVelocity != 0f) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = palette.hudSurface.copy(alpha = 0.82f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        ) {
          val dir = if (court.windVelocity > 0f) "WIND →" else "← WIND"
          Text(
            dir,
            style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
            color = palette.goldAccent,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
          )
        }
      }
    }
  }
}

private fun DrawScope.drawBalloon(
  b: FloatingBalloon,
  w: Float,
  h: Float,
  isPixel: Boolean,
  textPaint: Paint,
) {
  val cx = b.x * w
  val cy = b.y * h
  val baseR = min(w, h) * b.kind.radiusNorm * 1.18f
  val rx = baseR
  val ry = baseR * 1.22f

  // Trailing wavy curling ribbon string
  val stringPath =
    Path().apply {
      moveTo(cx, cy + ry + 3f)
      val sway = sin(b.age * 5f + b.swayPhase) * (rx * 0.28f)
      quadraticTo(cx + sway, cy + ry + ry * 0.55f, cx - sway * 0.75f, cy + ry + ry * 1.18f)
    }
  drawPath(stringPath, Color.Black.copy(alpha = 0.28f), style = Stroke(width = 3.6f, cap = StrokeCap.Round))
  drawPath(stringPath, Color.White.copy(alpha = 0.82f), style = Stroke(width = 2.0f, cap = StrokeCap.Round))

  // Sculpted 3D latex knot at base of balloon
  val knot =
    Path().apply {
      moveTo(cx - rx * 0.18f, cy + ry + 5f)
      lineTo(cx + rx * 0.18f, cy + ry + 5f)
      lineTo(cx + rx * 0.06f, cy + ry - 2f)
      lineTo(cx - rx * 0.06f, cy + ry - 2f)
      close()
    }
  drawPath(knot, b.kind.outlineColor)
  drawOval(
    color = b.kind.highlightColor.copy(alpha = 0.55f),
    topLeft = Offset(cx - rx * 0.13f, cy + ry + 1f),
    size = Size(rx * 0.26f, 4f),
  )

  // Balloon body (3D glossy translucent studio latex or crisp pixel block)
  if (isPixel) {
    drawRoundRect(
      color = b.kind.fillColor,
      topLeft = Offset(cx - rx * 0.92f, cy - ry * 0.92f),
      size = Size(rx * 1.84f, ry * 1.84f),
      cornerRadius = CornerRadius(rx * 0.35f, ry * 0.35f),
    )
    drawRect(b.kind.highlightColor, Offset(cx - rx * 0.55f, cy - ry * 0.55f), Size(rx * 0.35f, ry * 0.32f))
    drawRoundRect(
      color = b.kind.outlineColor,
      topLeft = Offset(cx - rx * 0.92f, cy - ry * 0.92f),
      size = Size(rx * 1.84f, ry * 1.84f),
      cornerRadius = CornerRadius(rx * 0.35f, ry * 0.35f),
      style = Stroke(width = 3f),
    )
  } else {
    // Soft drop shadow + rare gold/rainbow glow halo
    drawOval(
      color = Color.Black.copy(alpha = 0.24f),
      topLeft = Offset(cx - rx * 0.94f + 5f, cy - ry * 0.94f + 7f),
      size = Size(rx * 1.88f, ry * 1.88f),
    )
    if (b.kind == BalloonKind.GOLD || b.kind == BalloonKind.RAINBOW) {
      drawCircle(
        brush =
          Brush.radialGradient(
            listOf(b.kind.highlightColor.copy(alpha = 0.42f), Color.Transparent),
            center = Offset(cx, cy),
            radius = ry * 1.55f,
          ),
        radius = ry * 1.55f,
        center = Offset(cx, cy),
      )
    }

    val brush =
      if (b.kind == BalloonKind.RAINBOW) {
        Brush.sweepGradient(
          colors = listOf(Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFFEC4899)),
          center = Offset(cx, cy),
        )
      } else {
        Brush.radialGradient(
          colorStops =
            arrayOf(
              0.0f to lerp(b.kind.highlightColor, Color.White, 0.42f),
              0.30f to b.kind.fillColor,
              0.76f to b.kind.outlineColor,
              1.0f to lerp(b.kind.fillColor, Color.White, 0.25f),
            ),
          center = Offset(cx - rx * 0.30f, cy - ry * 0.32f),
          radius = ry * 1.48f,
        )
      }
    drawOval(brush = brush, topLeft = Offset(cx - rx, cy - ry), size = Size(rx * 2f, ry * 2f))

    // Bottom subsurface warm bounce light for translucent 3D latex feel
    drawOval(
      brush =
        Brush.radialGradient(
          colors = listOf(b.kind.highlightColor.copy(alpha = 0.38f), Color.Transparent),
          center = Offset(cx + rx * 0.26f, cy + ry * 0.44f),
          radius = rx * 0.82f,
        ),
      topLeft = Offset(cx - rx, cy - ry),
      size = Size(rx * 2f, ry * 2f),
    )

    // Luminous rim stroke
    drawOval(
      brush =
        Brush.linearGradient(
          colors = listOf(Color.White.copy(alpha = 0.65f), b.kind.outlineColor.copy(alpha = 0.72f), Color.Black.copy(alpha = 0.35f)),
          start = Offset(cx - rx, cy - ry),
          end = Offset(cx + rx, cy + ry),
        ),
      topLeft = Offset(cx - rx, cy - ry),
      size = Size(rx * 2f, ry * 2f),
      style = Stroke(width = 2.4f),
    )

    // Broad clear-coat studio dome sheen + crisp primary crescent reflection + secondary sparkle
    drawOval(
      brush =
        Brush.verticalGradient(
          colors = listOf(Color.White.copy(alpha = 0.48f), Color.Transparent),
          startY = cy - ry * 0.86f,
          endY = cy - ry * 0.14f,
        ),
      topLeft = Offset(cx - rx * 0.64f, cy - ry * 0.84f),
      size = Size(rx * 1.14f, ry * 0.56f),
    )
    drawOval(
      color = Color.White.copy(alpha = 0.86f),
      topLeft = Offset(cx - rx * 0.56f, cy - ry * 0.60f),
      size = Size(rx * 0.28f, ry * 0.34f),
    )
    drawCircle(
      color = Color.White.copy(alpha = 0.72f),
      radius = rx * 0.08f,
      center = Offset(cx - rx * 0.30f, cy - ry * 0.18f),
    )
  }

  // Point value stamped cleanly on balloon face
  textPaint.textSize = (rx * 0.76f).coerceIn(18f, 34f)
  textPaint.color = (if (b.kind == BalloonKind.GOLD) Color(0xFF1C1917) else Color.White).toArgb()
  textPaint.setShadowLayer(5f, 0f, 2f, Color.Black.copy(alpha = 0.72f).toArgb())
  drawContext.canvas.nativeCanvas.drawText("${b.kind.points}", cx, cy + textPaint.textSize * 0.35f, textPaint)
}

private fun DrawScope.drawArrow(
  arrow: FlyingArrow,
  w: Float,
  h: Float,
  palette: BalloonPaletteId,
  accent: Color,
) {
  val tip = Offset(arrow.x * w, arrow.y * h)
  val len = min(w, h) * 0.115f
  val cosA = cos(arrow.angleRad)
  val sinA = sin(arrow.angleRad)
  val tail = Offset(tip.x - cosA * len, tip.y - sinA * len)
  val isPiercing = arrow.power >= 0.72f
  val trailColor = if (isPiercing) palette.goldAccent else accent

  // Luminous gradient motion slipstream trail
  val trailEnd = Offset(tail.x - cosA * len * 0.88f, tail.y - sinA * len * 0.88f)
  drawLine(
    brush = Brush.linearGradient(listOf(trailColor.copy(alpha = 0.72f), Color.Transparent), tail, trailEnd),
    start = tail,
    end = trailEnd,
    strokeWidth = if (isPiercing) 6.5f else 4.2f,
    cap = StrokeCap.Round,
  )
  // Shaded carbon/wood arrow shaft with highlight ridge
  drawLine(Color.Black.copy(alpha = 0.35f), start = tail + Offset(0f, 2f), end = tip + Offset(0f, 2f), strokeWidth = 5f, cap = StrokeCap.Round)
  drawLine(Color(0xFFFEF3C7), start = tail, end = tip, strokeWidth = 4.4f, cap = StrokeCap.Round)
  drawLine(Color.White.copy(alpha = 0.75f), start = tail, end = tip, strokeWidth = 1.6f, cap = StrokeCap.Round)

  // Sculpted double-layer fletching feathers at tail
  val perpX = -sinA
  val perpY = cosA
  val fletchBase = Offset(tail.x + cosA * 6f, tail.y + sinA * 6f)
  drawLine(accent, start = fletchBase, end = Offset(tail.x - cosA * 10f + perpX * 9f, tail.y - sinA * 10f + perpY * 9f), strokeWidth = 4.2f, cap = StrokeCap.Round)
  drawLine(accent, start = fletchBase, end = Offset(tail.x - cosA * 10f - perpX * 9f, tail.y - sinA * 10f - perpY * 9f), strokeWidth = 4.2f, cap = StrokeCap.Round)
  drawLine(Color.White.copy(alpha = 0.65f), start = tail, end = Offset(tail.x - cosA * 8f + perpX * 7f, tail.y - sinA * 8f + perpY * 7f), strokeWidth = 1.6f, cap = StrokeCap.Round)

  // Gleaming metallic/golden broadhead arrowhead
  val headTip = Offset(tip.x + cosA * 9f, tip.y + sinA * 9f)
  val head =
    Path().apply {
      moveTo(headTip.x, headTip.y)
      lineTo(tip.x - cosA * 9f + perpX * 7f, tip.y - sinA * 9f + perpY * 7f)
      lineTo(tip.x - cosA * 5f, tip.y - sinA * 5f)
      lineTo(tip.x - cosA * 9f - perpX * 7f, tip.y - sinA * 9f - perpY * 7f)
      close()
    }
  if (isPiercing) {
    drawCircle(
      brush = Brush.radialGradient(listOf(palette.goldAccent.copy(alpha = 0.65f), Color.Transparent), headTip, 18f),
      radius = 18f,
      center = headTip,
    )
  }
  drawPath(head, if (isPiercing) palette.goldAccent else Color(0xFFF1F5F9))
  drawPath(head, Color.White.copy(alpha = 0.8f), style = Stroke(width = 1.3f, join = StrokeJoin.Miter))
}

private fun DrawScope.drawBowOnSide(
  center: Offset,
  scale: Float,
  angleRad: Float,
  drawPower: Float,
  isDrawing: Boolean,
  palette: BalloonPaletteId,
  accent: Color,
) {
  val cosA = cos(angleRad)
  val sinA = sin(angleRad)
  val perpX = -sinA
  val perpY = cosA

  // Brushed metallic archery pedestal post under bow
  val postStart = Offset(center.x, center.y + scale * 0.35f)
  val postEnd = Offset(center.x, size.height)
  drawLine(Color.Black.copy(alpha = 0.42f), postStart + Offset(3f, 0f), postEnd + Offset(3f, 0f), strokeWidth = 11f, cap = StrokeCap.Round)
  drawLine(
    brush = Brush.horizontalGradient(listOf(lerp(palette.bowWood, Color.Black, 0.35f), lerp(palette.bowWood, Color.White, 0.25f), lerp(palette.bowWood, Color.Black, 0.45f)), center.x - 5f, center.x + 5f),
    start = postStart,
    end = postEnd,
    strokeWidth = 10f,
    cap = StrokeCap.Round,
  )
  // Metallic gimbal hub
  drawCircle(Color.Black.copy(alpha = 0.45f), scale * 0.28f, center + Offset(2f, 3f))
  drawCircle(
    brush = Brush.radialGradient(listOf(lerp(palette.hudSurface, Color.White, 0.28f), palette.hudSurface, Color.Black), center - Offset(scale * 0.08f, scale * 0.08f), scale * 0.34f),
    radius = scale * 0.26f,
    center = center,
  )
  drawCircle(
    brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.8f), accent, lerp(accent, Color.Black, 0.4f)), center - Offset(scale * 0.25f, scale * 0.25f), center + Offset(scale * 0.25f, scale * 0.25f)),
    radius = scale * 0.26f,
    center = center,
    style = Stroke(3.2f),
  )

  // Bow limbs flex backward slightly when drawn
  val flex = if (isDrawing) drawPower * scale * 0.24f else 0f
  val tipDist = scale * 0.90f
  val tipBack = scale * 0.14f + flex
  val topTip = Offset(center.x + perpX * tipDist - cosA * tipBack, center.y + perpY * tipDist - sinA * tipBack)
  val botTip = Offset(center.x - perpX * tipDist - cosA * tipBack, center.y - perpY * tipDist - sinA * tipBack)
  val gripFront = Offset(center.x + cosA * (scale * 0.44f), center.y + sinA * (scale * 0.44f))

  // Pullback knock point on the bowstring
  val pullDist = if (isDrawing) scale * (0.20f + drawPower * 0.66f) else scale * 0.12f
  val knockPt = Offset(center.x - cosA * pullDist, center.y - sinA * pullDist)

  // Taut braided bowstring (topTip -> knockPt -> botTip)
  val stringColor = if (isDrawing && drawPower >= 0.72f) lerp(palette.goldAccent, Color.White, 0.55f) else Color.White.copy(alpha = 0.92f)
  drawLine(stringColor, topTip, knockPt, strokeWidth = 2.6f, cap = StrokeCap.Round)
  drawLine(stringColor, knockPt, botTip, strokeWidth = 2.6f, cap = StrokeCap.Round)

  // Sculpted 3D laminated recurve bow limbs
  val bowPath =
    Path().apply {
      moveTo(topTip.x, topTip.y)
      quadraticTo(gripFront.x + perpX * scale * 0.44f, gripFront.y + perpY * scale * 0.44f, gripFront.x, gripFront.y)
      quadraticTo(gripFront.x - perpX * scale * 0.44f, gripFront.y - perpY * scale * 0.44f, botTip.x, botTip.y)
    }
  drawPath(bowPath, Color.Black.copy(alpha = 0.40f), style = Stroke(width = 11.5f, cap = StrokeCap.Round))
  drawPath(bowPath, palette.bowWood, style = Stroke(width = 9.0f, cap = StrokeCap.Round))
  drawPath(bowPath, lerp(palette.bowTrim, Color.White, 0.35f).copy(alpha = 0.78f), style = Stroke(width = 3.0f, cap = StrokeCap.Round))

  // Metallic limb tip caps & wrapped center riser grip
  drawCircle(palette.goldAccent, 4.2f, topTip)
  drawCircle(palette.goldAccent, 4.2f, botTip)
  drawCircle(accent, 5.8f, gripFront)
  drawCircle(Color.White.copy(alpha = 0.75f), 2.4f, gripFront - Offset(1.5f, 1.5f))

  // Knocked arrow sitting on the bowstring ready to fire
  val arrowTip = Offset(knockPt.x + cosA * (scale * 1.18f), knockPt.y + sinA * (scale * 1.18f))
  drawLine(Color(0xFFFEF3C7), knockPt, arrowTip, strokeWidth = 4.2f, cap = StrokeCap.Round)
  drawLine(Color.White.copy(alpha = 0.75f), knockPt, arrowTip, strokeWidth = 1.5f, cap = StrokeCap.Round)
  val head =
    Path().apply {
      moveTo(arrowTip.x + cosA * 8f, arrowTip.y + sinA * 8f)
      lineTo(arrowTip.x - cosA * 8f + perpX * 6.5f, arrowTip.y - sinA * 8f + perpY * 6.5f)
      lineTo(arrowTip.x - cosA * 8f - perpX * 6.5f, arrowTip.y - sinA * 8f - perpY * 6.5f)
      close()
    }
  drawPath(head, if (drawPower >= 0.72f) palette.goldAccent else Color.White)

  // Luminous golden power halo when fully drawn (piercing shot ready!)
  if (isDrawing && drawPower >= 0.72f) {
    drawCircle(
      brush = Brush.radialGradient(listOf(palette.goldAccent.copy(alpha = 0.52f), Color.Transparent), gripFront, scale * 0.55f),
      radius = scale * 0.55f,
      center = gripFront,
    )
    drawCircle(lerp(palette.goldAccent, Color.White, 0.45f), scale * 0.36f, gripFront, style = Stroke(3.2f))
  }
}
