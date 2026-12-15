package com.example.ui.guitarduel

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.guitarduel.GuitarDuelEngine
import com.example.guitarduel.GuitarDuelSnapshot
import com.example.guitarduel.HitJudgment
import com.example.guitarduel.PlayerHighwaySnapshot
import com.example.model.GameMode
import com.example.model.GuitarDuelPaletteId
import com.example.model.GuitarDuelSettings
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.PbrMaterialSet
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

private val FRET_COLORS =
  listOf(
    Color(0xFF22C55E), // Green fret
    Color(0xFFEF4444), // Red fret
    Color(0xFFFACC15), // Yellow fret
    Color(0xFF38BDF8), // Blue fret
  )

private val FRET_LABELS = listOf("G", "R", "Y", "B")

@Composable
fun GuitarDuelArenaScreen(
  settings: GuitarDuelSettings,
  snapshot: GuitarDuelSnapshot,
  onLaneInput: (isP1: Boolean, lane: Int, pressed: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val pbr = rememberPbrMaterials()
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.stageTop, pal.stageBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // Top Half: P2 (rotated 180° in 2P Local) or CPU Highway
      PlayerHighwayDeck(
        label = oppLabel,
        highway = snapshot.p2,
        accent = pal.p2Color,
        palette = pal,
        pbr = pbr,
        isInteractive = isTwoPlayer,
        rotated180 = isTwoPlayer,
        onLaneInput = { lane, pressed -> onLaneInput(false, lane, pressed) },
        testTagPrefix = "guitar_p2",
        modifier = Modifier.weight(1f),
      )

      // Center Stage Track Progress + Pause Strip
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.65f))
            .border(1.5.dp, pal.goldAccent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
              "${snapshot.track.displayName.uppercase()} · ${snapshot.track.bpm} BPM",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = pal.goldAccent,
            )
            val remSec = (snapshot.songDurationSec - snapshot.songTimeSec).coerceAtLeast(0f).toInt()
            Text("${remSec}s LEFT", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White)
          }
          LinearProgressIndicator(
            progress = { snapshot.songProgress.coerceIn(0f, 1f) },
            color = pal.goldAccent,
            trackColor = Color.White.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
          )
        }
        IconButton(
          onClick = onPauseClick,
          modifier = Modifier.minimumInteractiveComponentSize().size(38.dp).testTag("guitar_pause_btn"),
        ) {
          Icon(Icons.Filled.Pause, contentDescription = "Pause Song", tint = Color.White)
        }
      }

      // Bottom Half: P1 Highway
      PlayerHighwayDeck(
        label = "P1",
        highway = snapshot.p1,
        accent = pal.p1Color,
        palette = pal,
        pbr = pbr,
        isInteractive = true,
        rotated180 = false,
        onLaneInput = { lane, pressed -> onLaneInput(true, lane, pressed) },
        testTagPrefix = "guitar_p1",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun PlayerHighwayDeck(
  label: String,
  highway: PlayerHighwaySnapshot,
  accent: Color,
  palette: GuitarDuelPaletteId,
  pbr: PbrMaterialSet,
  isInteractive: Boolean,
  rotated180: Boolean,
  onLaneInput: (lane: Int, pressed: Boolean) -> Unit,
  testTagPrefix: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF0B1120).copy(alpha = 0.92f))
        .border(1.5.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(16.dp))
        .padding(8.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Player Score / Combo / Multiplier HUD
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = accent)
        Text("${highway.score} PTS", style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = Color.White)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "${highway.multiplier}X",
          style = ScoreboardDisplayStyle.copy(fontSize = 12.sp),
          color = if (highway.multiplier >= 3) palette.goldAccent else Color.Black,
          modifier =
            Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(if (highway.multiplier >= 3) Color.Black else accent)
              .border(1.dp, palette.goldAccent, RoundedCornerShape(6.dp))
              .padding(horizontal = 6.dp, vertical = 2.dp),
        )
        Text(
          "${highway.combo} STREAK · ${highway.accuracyPct}%",
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = Color(0xFFCBD5E1),
        )
      }
    }

    // 4-Lane Guitar Fretboard Highway Canvas
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .border(1.5.dp, palette.fretMetal.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
    ) {
      Canvas(modifier = Modifier.fillMaxSize().testTag("${testTagPrefix}_highway")) {
        drawGuitarHighway(highway, palette, pbr)
      }

      if (highway.lastJudgment != HitJudgment.NONE && highway.judgmentAgeSec < 0.55f) {
        val jColor =
          when (highway.lastJudgment) {
            HitJudgment.PERFECT -> palette.goldAccent
            HitJudgment.GREAT -> Color(0xFF4ADE80)
            HitJudgment.GOOD -> Color(0xFF38BDF8)
            HitJudgment.MISS -> Color(0xFFFB7185)
            HitJudgment.NONE -> Color.White
          }
        Text(
          text = highway.lastJudgment.label,
          style = ScoreboardDisplayStyle.copy(fontSize = 16.sp),
          color = jColor,
          modifier =
            Modifier
              .align(Alignment.Center)
              .clip(RoundedCornerShape(8.dp))
              .background(Color.Black.copy(alpha = 0.62f))
              .padding(horizontal = 10.dp, vertical = 3.dp),
        )
      }
    }

    // 4 Fret Strike Buttons (or CPU Fret Visualizer)
    Row(
      modifier = Modifier.fillMaxWidth().height(if (isInteractive) 54.dp else 30.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      for (lane in 0 until GuitarDuelEngine.LANE_COUNT) {
        val fretColor = FRET_COLORS[lane]
        val isPressed = highway.pressedLanes.getOrElse(lane) { false }
        val flash = highway.flashLanes.getOrElse(lane) { 0f }

        if (isInteractive) {
          Box(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxHeight()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(12.dp))
                .background(
                  fretColor.copy(alpha = if (isPressed || flash > 0.1f) 0.58f else 0.22f)
                )
                .border(
                  width = if (isPressed) 3.dp else 1.5.dp,
                  color = if (isPressed) Color.White else fretColor,
                  shape = RoundedCornerShape(12.dp),
                )
                .testTag("${testTagPrefix}_fret_$lane")
                .pointerInput(lane) {
                  awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    onLaneInput(lane, true)
                    while (true) {
                      val ev = awaitPointerEvent()
                      val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                      if (!ch.pressed) break
                    }
                    onLaneInput(lane, false)
                  }
                },
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = FRET_LABELS[lane],
              style = ScoreboardDisplayStyle.copy(fontSize = 15.sp),
              color = Color.White,
            )
          }
        } else {
          Box(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(fretColor.copy(alpha = if (isPressed || flash > 0.1f) 0.65f else 0.16f))
                .border(1.dp, fretColor.copy(alpha = 0.65f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Text(FRET_LABELS[lane], style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White)
          }
        }
      }
    }
  }
}

private fun DrawScope.drawGuitarHighway(
  highway: PlayerHighwaySnapshot,
  pal: GuitarDuelPaletteId,
  pbr: PbrMaterialSet,
) {
  val w = size.width
  val h = size.height

  // PBR Rosewood / Maple Guitar Fretboard Surface
  drawPbrTiledSurface(
    materials = pbr,
    kind = PbrMaterialKind.WOOD,
    tintColor = pal.neckWood,
    tintAlpha = 0.72f,
    keyLightStrength = 0.18f,
    aoVignetteStrength = 0.45f,
  )

  val laneW = w / GuitarDuelEngine.LANE_COUNT
  val strikeY = h * GuitarDuelEngine.STRIKE_Y

  // Metallic horizontal fret bars across neck
  for (f in 1..6) {
    val fy = h * (f / 7f)
    drawLine(pal.fretMetal.copy(alpha = 0.28f), Offset(0f, fy), Offset(w, fy), 2.5f)
  }

  // Vertical guitar strings + lane flash highlights
  for (lane in 0 until GuitarDuelEngine.LANE_COUNT) {
    val cx = laneW * (lane + 0.5f)
    val fretColor = FRET_COLORS[lane]
    val flash = highway.flashLanes.getOrElse(lane) { 0f }
    val pressed = highway.pressedLanes.getOrElse(lane) { false }

    if (flash > 0.02f) {
      drawRect(
        color = fretColor.copy(alpha = flash * 0.22f),
        topLeft = Offset(lane * laneW, 0f),
        size = Size(laneW, h),
      )
    }

    if (lane > 0) {
      drawLine(Color.Black.copy(alpha = 0.35f), Offset(lane * laneW, 0f), Offset(lane * laneW, h), 2f)
    }

    // Wound guitar string line
    drawLine(
      color = if (pressed) fretColor else pal.fretMetal.copy(alpha = 0.78f),
      start = Offset(cx, 0f),
      end = Offset(cx, h),
      strokeWidth = if (pressed) 4.5f else 2.5f,
    )
  }

  // Strike Zone Bar & Fret Catch Rings
  drawLine(
    color = Color.White.copy(alpha = 0.55f),
    start = Offset(0f, strikeY),
    end = Offset(w, strikeY),
    strokeWidth = 3.5f,
  )
  val ringR = minOf(laneW * 0.29f, h * 0.105f)
  for (lane in 0 until GuitarDuelEngine.LANE_COUNT) {
    val cx = laneW * (lane + 0.5f)
    val fretColor = FRET_COLORS[lane]
    val pressed = highway.pressedLanes.getOrElse(lane) { false }
    val flash = highway.flashLanes.getOrElse(lane) { 0f }
    if (pressed || flash > 0.1f) {
      drawCircle(fretColor.copy(alpha = 0.45f), ringR * 1.15f, Offset(cx, strikeY))
    }
    drawCircle(
      color = if (pressed) Color.White else fretColor,
      radius = ringR,
      center = Offset(cx, strikeY),
      style = Stroke(width = if (pressed) 5f else 3.5f),
    )
  }

  // Scrolling Sustain Tails & PBR Note Gems
  val gemR = ringR * 0.88f
  for (note in highway.visibleNotes) {
    val cx = laneW * (note.lane + 0.5f)
    val ny = note.progressY * h
    val fretColor = FRET_COLORS[note.lane]

    if (note.tailLengthY > 0.005f) {
      val tailTop = (note.progressY - note.tailLengthY) * h
      val tailBottom = if (note.isSustainActive) strikeY else ny
      if (tailBottom > tailTop) {
        drawLine(
          color = fretColor.copy(alpha = if (note.isSustainActive) 0.95f else 0.65f),
          start = Offset(cx, tailTop),
          end = Offset(cx, tailBottom),
          strokeWidth = gemR * 0.75f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color.White.copy(alpha = 0.55f),
          start = Offset(cx, tailTop),
          end = Offset(cx, tailBottom),
          strokeWidth = gemR * 0.24f,
          cap = StrokeCap.Round,
        )
      }
    }

    if (!note.isSustainActive) {
      drawCircle(fretColor.copy(alpha = 0.30f), gemR * 1.32f, Offset(cx, ny))
      drawPbrSphere(Offset(cx, ny), gemR, fretColor, metallic = true)
      drawCircle(Color.White.copy(alpha = 0.78f), gemR * 0.34f, Offset(cx, ny))
    } else {
      drawCircle(pal.goldAccent.copy(alpha = 0.55f), gemR * 1.25f, Offset(cx, strikeY))
    }
  }
}
