package com.example.ui.gaterush3d

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gaterush3d.GateRushEngine
import com.example.gaterush3d.GateRushSnapshot
import com.example.gaterush3d.RunnerPhase
import com.example.gaterush3d.RunnerTrackSnapshot
import com.example.model.GameMode
import com.example.model.GateRushPaletteId
import com.example.model.GateRushSettings
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun GateRushArenaScreen(
  settings: GateRushSettings,
  snapshot: GateRushSnapshot,
  onMoveInput: (isP1: Boolean, moveAxis: Float) -> Unit,
  onDirectTargetX: (isP1: Boolean, targetX: Float?) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.skyTop, pal.skyHorizon)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 8.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (isTwoPlayer) {
        // P2 Half rotated 180 degrees for face-to-face competitive local play
        Column(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxWidth()
              .graphicsLayer { rotationZ = 180f },
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          RunnerSteerDeck(
            label = oppLabel,
            runner = snapshot.p2,
            accent = pal.p2Color,
            isInteractive = true,
            showPause = true,
            onPauseClick = onPauseClick,
            onMoveAxis = { onMoveInput(false, it) },
            onDirectTargetX = { onDirectTargetX(false, it) },
            testTagPrefix = "gate_p2",
          )
          Runner3DViewport(
            runner = snapshot.p2,
            pal = pal,
            accentColor = pal.p2Color,
            rivalColor = pal.p1Color,
            elapsedSec = snapshot.elapsedSec,
            isInteractive = true,
            onDirectTargetX = { onDirectTargetX(false, it) },
            testTag = "gate_p2_viewport",
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }
      } else {
        // 1P vs CPU: Live CPU 3D Rival Camera at Top
        Column(
          modifier = Modifier.weight(0.46f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          RunnerSteerDeck(
            label = oppLabel,
            runner = snapshot.p2,
            accent = pal.p2Color,
            isInteractive = false,
            showPause = false,
            onPauseClick = onPauseClick,
            onMoveAxis = {},
            onDirectTargetX = {},
            testTagPrefix = "gate_cpu",
          )
          Runner3DViewport(
            runner = snapshot.p2,
            pal = pal,
            accentColor = pal.p2Color,
            rivalColor = pal.p1Color,
            elapsedSec = snapshot.elapsedSec,
            isInteractive = false,
            onDirectTargetX = {},
            testTag = "gate_cpu_viewport",
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        }
      }

      // Center Race & Boss Progress Bar + Pause Button
      GateRushDividerBar(
        snapshot = snapshot,
        pal = pal,
        oppLabel = oppLabel,
        onPauseClick = onPauseClick,
      )

      // P1 Half (Full 3D Chase Cam + Interactive Steer Deck)
      Column(
        modifier = Modifier.weight(if (isTwoPlayer) 1f else 0.94f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Runner3DViewport(
          runner = snapshot.p1,
          pal = pal,
          accentColor = pal.p1Color,
          rivalColor = pal.p2Color,
          elapsedSec = snapshot.elapsedSec,
          isInteractive = true,
          onDirectTargetX = { onDirectTargetX(true, it) },
          testTag = "gate_p1_viewport",
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
        RunnerSteerDeck(
          label = "P1",
          runner = snapshot.p1,
          accent = pal.p1Color,
          isInteractive = true,
          showPause = true,
          onPauseClick = onPauseClick,
          onMoveAxis = { onMoveInput(true, it) },
          onDirectTargetX = { onDirectTargetX(true, it) },
          testTagPrefix = "gate_p1",
        )
      }
    }
  }
}

@Composable
private fun Runner3DViewport(
  runner: RunnerTrackSnapshot,
  pal: GateRushPaletteId,
  accentColor: Color,
  rivalColor: Color,
  elapsedSec: Float,
  isInteractive: Boolean,
  onDirectTargetX: (Float?) -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .border(2.dp, accentColor.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .then(
          if (isInteractive) {
            Modifier.pointerInput(runner.isP1) {
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val firstFrac = (down.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                onDirectTargetX((firstFrac * 2f - 1f) * GateRushEngine.BRIDGE_HALF_WIDTH)
                while (true) {
                  val ev = awaitPointerEvent()
                  val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                  if (!ch.pressed) break
                  val frac = (ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                  onDirectTargetX((frac * 2f - 1f) * GateRushEngine.BRIDGE_HALF_WIDTH)
                }
                onDirectTargetX(null)
              }
            }
          } else {
            Modifier
          }
        ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().testTag(testTag)) {
      drawGateRush3DScene(
        runner = runner,
        pal = pal,
        accentColor = accentColor,
        rivalColor = rivalColor,
        elapsedSec = elapsedSec,
      )
    }

    // Floating Phase Status Tag in top-left corner of viewport
    val phaseText =
      when (runner.phase) {
        RunnerPhase.RUNNING -> "${runner.stickWeaponName.uppercase()} (LVL ${runner.stickLevel})"
        RunnerPhase.BOSS_FIGHT -> "BOSS FIGHT! HP ${runner.bossHp.toInt()}"
        RunnerPhase.BOSS_CLEARED -> "BOSS KO! STANDING BY"
        RunnerPhase.FINAL_CLASH -> "FINAL ARMY CLASH!"
        RunnerPhase.ELIMINATED -> "WIPED OUT!"
      }
    Text(
      text = phaseText,
      style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
      color = if (runner.phase == RunnerPhase.ELIMINATED) pal.badGateColor else Color.White,
      modifier =
        Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(Color.Black.copy(alpha = 0.62f))
          .padding(horizontal = 8.dp, vertical = 3.dp),
    )
  }
}

@Composable
private fun GateRushDividerBar(
  snapshot: GateRushSnapshot,
  pal: GateRushPaletteId,
  oppLabel: String,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.72f))
        .border(1.5.dp, pal.stickGateColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text("P1 ${snapshot.p1.units}", style = ScoreboardDisplayStyle.copy(fontSize = 12.sp), color = pal.p1Color)

    // Mini bridge distance bar showing P1 & P2 progress toward the Boss
    Canvas(modifier = Modifier.weight(1f).height(14.dp)) {
      val w = size.width
      val h = size.height
      drawRoundRect(
        color = Color.White.copy(alpha = 0.14f),
        topLeft = Offset(0f, h * 0.25f),
        size = Size(w, h * 0.5f),
        cornerRadius = CornerRadius(4f, 4f),
      )
      // Boss finish marker at right
      drawCircle(pal.bossCore, h * 0.42f, Offset(w - h * 0.42f, h * 0.5f))
      val p1X = (snapshot.p1.progressFraction * (w - h)).coerceIn(h * 0.4f, w - h * 0.5f)
      val p2X = (snapshot.p2.progressFraction * (w - h)).coerceIn(h * 0.4f, w - h * 0.5f)
      drawCircle(pal.p2Color, h * 0.36f, Offset(p2X, h * 0.5f))
      drawCircle(pal.p1Color, h * 0.40f, Offset(p1X, h * 0.5f))
    }

    Text("$oppLabel ${snapshot.p2.units}", style = ScoreboardDisplayStyle.copy(fontSize = 12.sp), color = pal.p2Color)

    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().size(34.dp).testTag("gate_divider_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White, modifier = Modifier.size(18.dp))
    }
  }
}

@Composable
private fun RunnerSteerDeck(
  label: String,
  runner: RunnerTrackSnapshot,
  accent: Color,
  isInteractive: Boolean,
  showPause: Boolean,
  onPauseClick: () -> Unit,
  onMoveAxis: (Float) -> Unit,
  onDirectTargetX: (Float?) -> Unit,
  testTagPrefix: String,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(Color(0xFF0F172A).copy(alpha = 0.90f))
        .border(1.5.dp, accent.copy(alpha = 0.70f), RoundedCornerShape(14.dp))
        .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = accent)
        Text(
          "ARMY ×${runner.units}",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          "STICK LVL ${runner.stickLevel}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color(0xFFFACC15),
        )
        if (showPause) {
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().size(32.dp).testTag("${testTagPrefix}_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White, modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    if (isInteractive) {
      Row(
        modifier = Modifier.fillMaxWidth().height(50.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SteerHoldButton(
          isLeft = true,
          accent = accent,
          onHoldChange = { held -> onMoveAxis(if (held) -1f else 0f) },
          modifier = Modifier.width(68.dp).fillMaxHeight().testTag("${testTagPrefix}_left_btn"),
        )

        Box(
          modifier =
            Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.50f))
              .border(1.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(12.dp))
              .testTag("${testTagPrefix}_slide_track")
              .pointerInput(runner.isP1) {
                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  val firstFrac = (down.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                  onDirectTargetX((firstFrac * 2f - 1f) * GateRushEngine.BRIDGE_HALF_WIDTH)
                  while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) break
                    val frac = (ch.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onDirectTargetX((frac * 2f - 1f) * GateRushEngine.BRIDGE_HALF_WIDTH)
                  }
                  onDirectTargetX(null)
                }
              },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            "SLIDE LEFT / RIGHT THROUGH GATES",
            style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = accent.copy(alpha = 0.88f),
          )
        }

        SteerHoldButton(
          isLeft = false,
          accent = accent,
          onHoldChange = { held -> onMoveAxis(if (held) 1f else 0f) },
          modifier = Modifier.width(68.dp).fillMaxHeight().testTag("${testTagPrefix}_right_btn"),
        )
      }
    }
  }
}

@Composable
private fun SteerHoldButton(
  isLeft: Boolean,
  accent: Color,
  onHoldChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.22f))
        .border(1.5.dp, accent, RoundedCornerShape(12.dp))
        .pointerInput(isLeft) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            onHoldChange(true)
            while (true) {
              val ev = awaitPointerEvent()
              val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
              if (!ch.pressed) break
            }
            onHoldChange(false)
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = if (isLeft) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
      contentDescription = if (isLeft) "Steer Left" else "Steer Right",
      tint = accent,
      modifier = Modifier.size(28.dp),
    )
  }
}
