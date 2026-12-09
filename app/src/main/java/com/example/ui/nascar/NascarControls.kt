package com.example.ui.nascar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CpuDifficulty
import com.example.model.NascarFuelMix
import com.example.model.NascarPaletteId
import com.example.nascar.CarState
import com.example.nascar.NascarMetrics
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.roundToInt

@Composable
fun NascarControlDeck(
  playerLabel: String,
  car: CarState,
  position: Int,
  totalCars: Int,
  totalLaps: Int,
  accentColor: Color,
  palette: NascarPaletteId,
  isPlayerOne: Boolean,
  onSteerChange: (Float) -> Unit,
  onThrottleDown: () -> Unit,
  onThrottleUp: () -> Unit,
  onBrakeDown: () -> Unit,
  onBrakeUp: () -> Unit,
  onToggleFuelMix: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefix = if (isPlayerOne) "nascar_p1" else "nascar_p2"
  val fuelFraction = (car.fuel / 100f).coerceIn(0f, 1f)
  val fuelColor =
    when {
      car.isRefueling -> Color(0xFF22C55E)
      car.fuel > 40f -> Color(0xFF22C55E)
      car.fuel > 20f -> Color(0xFFF59E0B)
      else -> Color(0xFFEF4444)
    }
  val mph = (car.speed * 440f).roundToInt()

  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // Telemetry + Live Fuel Bar Row
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(Color.Black.copy(alpha = 0.58f))
          .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Column {
        Text(
          text = playerLabel,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
          color = accentColor,
        )
        Text(
          text = "P$position/$totalCars · L${car.lap}/$totalLaps",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = Color.White,
        )
      }

      // Fuel Gauge Bar
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text =
              when {
                car.isRefueling -> "PIT REFUELING"
                car.fuel <= 0.1f -> "EMPTY · PIT!"
                car.fuel < 20f -> "LOW FUEL!"
                car.isDrafting -> "DRAFTING +SPD"
                else -> "FUEL"
              },
            style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = if (car.isDrafting) Color(0xFF38BDF8) else fuelColor,
          )
          Text(
            text = "${car.fuel.roundToInt()}% · ${mph}MPH",
            style = MonoTabularStyle.copy(fontSize = 9.sp),
            color = Color.White,
          )
        }
        Spacer(Modifier.height(3.dp))
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(Color.White.copy(alpha = 0.14f))
        ) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(fuelFraction)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(fuelColor)
          )
        }
      }

      // Rich / Eco Fuel Mix Pill
      val isEco = car.fuelMix == NascarFuelMix.ECO
      Box(
        modifier =
          Modifier
            .testTag("${prefix}_fuel_mix")
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isEco) Color(0xFF10B981).copy(alpha = 0.25f) else palette.wallAccent.copy(alpha = 0.22f))
            .border(
              1.2.dp,
              if (isEco) Color(0xFF34D399) else palette.wallAccent,
              RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onToggleFuelMix)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = car.fuelMix.label,
          style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
          color = if (isEco) Color(0xFF34D399) else palette.wallAccent,
        )
      }
    }

    // Bottom Control Pods: Left Steer Slider + Right Brake/Gas Pedals
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SteerSliderPad(
        accentColor = accentColor,
        onSteerChange = onSteerChange,
        modifier = Modifier.testTag("${prefix}_steer_pad").width(150.dp).height(58.dp),
      )

      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PedalButton(
          label = "BRAKE",
          accentColor = Color(0xFFEF4444),
          onDown = onBrakeDown,
          onUp = onBrakeUp,
          modifier = Modifier.testTag("${prefix}_brake_button").width(72.dp).height(58.dp),
        )
        PedalButton(
          label = "GAS",
          accentColor = accentColor,
          onDown = onThrottleDown,
          onUp = onThrottleUp,
          modifier = Modifier.testTag("${prefix}_gas_button").width(88.dp).height(58.dp),
        )
      }
    }
  }
}

@Composable
private fun SteerSliderPad(
  accentColor: Color,
  onSteerChange: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  var steerVal by remember { mutableFloatStateOf(0f) }

  Canvas(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(Color.Black.copy(alpha = 0.52f))
        .border(1.4.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()

            fun update(x: Float) {
              val half = (size.width * 0.42f).coerceAtLeast(1f)
              val normalized = ((x - size.width * 0.5f) / half).coerceIn(-1f, 1f)
              steerVal = normalized
              onSteerChange(normalized)
            }

            update(down.position.x)
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              if (!change.pressed) {
                change.consume()
                break
              }
              change.consume()
              update(change.position.x)
            }
            steerVal = 0f
            onSteerChange(0f)
          }
        }
  ) {
    val cy = size.height * 0.5f
    val leftX = size.width * 0.14f
    val rightX = size.width * 0.86f
    drawLine(
      color = Color.White.copy(alpha = 0.18f),
      start = Offset(leftX, cy),
      end = Offset(rightX, cy),
      strokeWidth = 6f,
    )
    // Center tick
    drawLine(
      color = Color.White.copy(alpha = 0.45f),
      start = Offset(size.width * 0.5f, cy - 12f),
      end = Offset(size.width * 0.5f, cy + 12f),
      strokeWidth = 2.5f,
    )
    val knobX = size.width * 0.5f + steerVal * (size.width * 0.36f)
    drawCircle(color = accentColor.copy(alpha = 0.30f), radius = 22f, center = Offset(knobX, cy))
    drawCircle(color = accentColor, radius = 14f, center = Offset(knobX, cy))
    drawCircle(color = Color.White, radius = 14f, center = Offset(knobX, cy), style = Stroke(2f))
  }
}

@Composable
private fun PedalButton(
  label: String,
  accentColor: Color,
  onDown: () -> Unit,
  onUp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var pressed by remember { mutableStateOf(false) }

  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .background(if (pressed) accentColor else accentColor.copy(alpha = 0.22f))
        .border(1.8.dp, accentColor, RoundedCornerShape(16.dp))
        .pointerInput(Unit) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            down.consume()
            pressed = true
            onDown()
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              if (!change.pressed) {
                change.consume()
                break
              }
              change.consume()
            }
            pressed = false
            onUp()
          }
        },
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
      color = if (pressed) Color(0xFF0A0D16) else Color.White,
    )
  }
}

@Composable
fun NascarLeaderboardBar(
  difficulty: CpuDifficulty,
  metrics: NascarMetrics,
  totalLaps: Int,
  palette: NascarPaletteId,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(Color.Black.copy(alpha = 0.58f))
        .border(1.dp, palette.wallAccent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        .padding(horizontal = 12.dp, vertical = 7.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Text(
        text = "PACK · ${difficulty.displayName.uppercase()}",
        style = MaterialTheme.typography.labelSmall,
        color = palette.wallAccent,
      )
      Text(
        text = "LEADER LAP ${metrics.leaderLap}/$totalLaps · PITS ${metrics.p1PitStops}",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color.White.copy(alpha = 0.85f),
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Box(
        modifier =
          Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(palette.p1CarColor)
      )
      Text(
        text = "P${metrics.p1Pos}",
        style = ScoreboardDisplayStyle.copy(fontSize = 24.sp),
        color = palette.p1CarColor,
      )
    }
  }
}
