package com.example.suite.tilt

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Display
import android.view.Surface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.suite.SuiteJuiceAudio
import com.example.suite.SuiteParkPrefs
import kotlin.math.sqrt

/**
 * Rich zero-permission tactile vibration engine for blind-tilt and haptic-guided games.
 * Safely degrades on devices/emulators without vibrator hardware and respects the app toggle.
 */
object ParkHaptics {
  private var cachedVibrator: Vibrator? = null
  private var lastPulseMs = 0L

  private fun vibrator(context: Context): Vibrator? {
    cachedVibrator?.let { return it }
    val v =
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
      }.getOrNull()
    cachedVibrator = v
    return v
  }

  /** Fires a short waveform pulse with safe amplitude scaling on API 26+. */
  fun pulse(context: Context, durationMs: Long, amplitude: Int = 180) {
    if (!SuiteParkPrefs.hapticsEnabled) return
    val v = vibrator(context) ?: return
    if (!v.hasVibrator()) return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val amp = amplitude.coerceIn(1, 255)
        v.vibrate(VibrationEffect.createOneShot(durationMs.coerceAtLeast(10L), amp))
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(durationMs.coerceAtLeast(10L))
      }
    }
  }

  /**
   * Fires a pattern pulse (alternating off/on delays in ms) for distinct tactile cues:
   * left vs right, sweet spot hum, wall bump, or treasure unlock.
   */
  fun pattern(context: Context, timings: LongArray, amplitudes: IntArray? = null) {
    if (!SuiteParkPrefs.hapticsEnabled) return
    val v = vibrator(context) ?: return
    if (!v.hasVibrator()) return
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        if (amplitudes != null && amplitudes.size == timings.size) {
          v.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
          v.vibrate(VibrationEffect.createWaveform(timings, -1))
        }
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(timings, -1)
      }
    }
  }

  /** Geiger-counter proximity tick: faster & stronger as [closeness] rises from 0f to 1f. */
  fun proximityTick(context: Context, closeness: Float, minGapMs: Long = 95L, maxGapMs: Long = 520L) {
    val c = closeness.coerceIn(0f, 1f)
    val now = android.os.SystemClock.uptimeMillis()
    val gap = (maxGapMs - (maxGapMs - minGapMs) * c).toLong()
    if (now - lastPulseMs >= gap) {
      lastPulseMs = now
      val dur = (18L + 36f * c).toLong()
      val amp = (65f + 190f * c).toInt()
      pulse(context, dur, amp)
    }
  }

  /** Heavy double thud for wall bumps or spill danger. */
  fun wallBump(context: Context) {
    pattern(context, longArrayOf(0, 55, 45, 70), intArrayOf(0, 230, 0, 255))
  }

  /** Distinct tactile Morse-like cues sent by the Spotter to the Blind Driver! */
  fun cueLeft(context: Context) {
    pattern(context, longArrayOf(0, 45, 55, 45), intArrayOf(0, 200, 0, 200))
    SuiteJuiceAudio.playTick()
  }

  fun cueRight(context: Context) {
    pattern(context, longArrayOf(0, 120), intArrayOf(0, 220))
    SuiteJuiceAudio.playTick()
  }

  fun cueUp(context: Context) {
    pattern(context, longArrayOf(0, 35, 40, 35, 40, 35), intArrayOf(0, 190, 0, 220, 0, 255))
    SuiteJuiceAudio.playTick()
  }

  fun cueDown(context: Context) {
    pattern(context, longArrayOf(0, 95, 50, 95), intArrayOf(0, 240, 0, 160))
    SuiteJuiceAudio.playTick()
  }

  fun cueStop(context: Context) {
    pattern(context, longArrayOf(0, 190, 55, 90), intArrayOf(0, 255, 0, 255))
    SuiteJuiceAudio.playMiss()
  }

  /** Crisp detent click as a safe dial crosses each notch. */
  fun dialDetent(context: Context, nearTarget: Boolean) {
    if (nearTarget) {
      pulse(context, 34L, 250)
    } else {
      pulse(context, 14L, 100)
    }
  }

  /** Triumphant rising triple buzz for cracking a tumbler, finding treasure, or clearing a maze. */
  fun successChime(context: Context) {
    pattern(context, longArrayOf(0, 50, 45, 70, 45, 130), intArrayOf(0, 160, 0, 210, 0, 255))
    SuiteJuiceAudio.playWin()
  }
}

@Stable
class TiltReading {
  /** Normalized horizontal tilt in [-1f, 1f] (positive = tilt right). */
  var x by mutableFloatStateOf(0f)
    internal set

  /** Normalized forward/back tilt in [-1f, 1f] (positive = tilt down/toward player). */
  var y by mutableFloatStateOf(0f)
    internal set

  /** Magnitude of linear shake acceleration relative to gravity. */
  var shake by mutableFloatStateOf(0f)
    internal set

  var available by mutableStateOf(false)
    internal set

  private var baseGx = 0f
  private var baseGy = 0f
  private var rawGx = 0f
  private var rawGy = 0f

  fun calibrateCenter() {
    baseGx = rawGx
    baseGy = rawGy
    x = 0f
    y = 0f
  }

  internal fun updateFromSensor(gx: Float, gy: Float, gz: Float) {
    rawGx = gx
    rawGy = gy
    val dx = -(gx - baseGx) / 5.4f
    val dy = (gy - baseGy) / 5.4f
    // Low-pass smoothing for buttery kid-friendly control
    x = x * 0.72f + dx.coerceIn(-1f, 1f) * 0.28f
    y = y * 0.72f + dy.coerceIn(-1f, 1f) * 0.28f
    val gMag = sqrt(gx * gx + gy * gy + gz * gz)
    shake = kotlin.math.abs(gMag - SensorManager.GRAVITY_EARTH)
  }

  /** Used as a clear fallback only when a device has no accelerometer hardware. */
  fun setManualOffset(nx: Float, ny: Float) {
    x = nx.coerceIn(-1f, 1f)
    y = ny.coerceIn(-1f, 1f)
  }
}

/**
 * Registers the real hardware accelerometer using DisplayManager axis remapping
 * (compatible across API 24-37+). Properly unregisters when paused or disposed.
 */
@Composable
fun rememberTiltReading(active: Boolean): TiltReading {
  val context = LocalContext.current
  val reading = remember { TiltReading() }

  DisposableEffect(context, active) {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    reading.available = accel != null

    if (!active || sensorManager == null || accel == null) {
      onDispose {}
    } else {
      val displayManager = context.getSystemService(DisplayManager::class.java)
      val listener =
        object : SensorEventListener {
          override fun onSensorChanged(event: SensorEvent) {
            val rot = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
            val ex = event.values[0]
            val ey = event.values[1]
            val ez = event.values[2]
            val rx: Float
            val ry: Float
            when (rot) {
              Surface.ROTATION_90 -> { rx = -ey; ry = ex }
              Surface.ROTATION_180 -> { rx = -ex; ry = -ey }
              Surface.ROTATION_270 -> { rx = ey; ry = -ex }
              else -> { rx = ex; ry = ey }
            }
            reading.updateFromSensor(rx, ry, ez)
          }

          override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
      sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
      onDispose {
        sensorManager.unregisterListener(listener)
      }
    }
  }

  return reading
}

/**
 * Big friendly directional haptic remote bar used by the Spotter player in blind co-op games
 * so they can either shout directions OR tap silent haptic Morse pulses to steer their teammate!
 */
@Composable
fun SpotterHapticPad(
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(Color(0xFF0F172A).copy(alpha = 0.86f))
        .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
        .padding(horizontal = 8.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CueIconButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "BUZZ LEFT", Color(0xFF38BDF8)) { ParkHaptics.cueLeft(context) }
    CueIconButton(Icons.Filled.KeyboardArrowUp, "BUZZ UP", Color(0xFF4ADE80)) { ParkHaptics.cueUp(context) }
    CueIconButton(Icons.Filled.Pause, "HOLD!", Color(0xFFEF4444)) { ParkHaptics.cueStop(context) }
    CueIconButton(Icons.Filled.KeyboardArrowDown, "BUZZ DOWN", Color(0xFFFACC15)) { ParkHaptics.cueDown(context) }
    CueIconButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, "BUZZ RIGHT", Color(0xFFF472B6)) { ParkHaptics.cueRight(context) }
  }
}

@Composable
private fun CueIconButton(
  icon: ImageVector,
  label: String,
  color: Color,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(14.dp))
        .background(color.copy(alpha = 0.18f))
        .border(1.5.dp, color.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 6.dp),
  ) {
    Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(24.dp))
    Text(label.replace("BUZZ ", ""), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
  }
}

/**
 * Compact top quick-toggle row for blind-tilt games: Calibrate Neutral Tilt + Curtain/No-Peek Shield.
 */
@Composable
fun TiltUtilityStrip(
  tilt: TiltReading,
  curtainOn: Boolean,
  onToggleCurtain: () -> Unit,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier =
        Modifier
          .weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFF0F172A).copy(alpha = 0.8f))
          .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
          .clickable {
            tilt.calibrateCenter()
            ParkHaptics.pulse(context, 30L, 160)
          }
          .padding(horizontal = 10.dp)
          .testTag("tilt_calibrate_button"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(Icons.Filled.CenterFocusStrong, contentDescription = "Calibrate zero tilt", tint = accent, modifier = Modifier.size(18.dp))
      Text("  ZERO TILT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
    }
    Row(
      modifier =
        Modifier
          .weight(1f)
          .height(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(if (curtainOn) Color(0xFF7C3AED).copy(alpha = 0.88f) else Color(0xFF0F172A).copy(alpha = 0.8f))
          .border(1.2.dp, if (curtainOn) Color(0xFFFDE047) else Color.White.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
          .clickable {
            onToggleCurtain()
            ParkHaptics.pulse(context, 24L, 140)
          }
          .padding(horizontal = 10.dp)
          .testTag("tilt_curtain_toggle"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        if (curtainOn) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
        contentDescription = if (curtainOn) "Reveal board" else "Hide board for blind play",
        tint = if (curtainOn) Color(0xFFFDE047) else Color.White,
        modifier = Modifier.size(18.dp),
      )
      Text(
        if (curtainOn) "  NO-PEEK ON" else "  HIDE BOARD",
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
      )
    }
  }
}

/** Dramatic dark radar blindfold card shown when NO-PEEK mode is turned on. */
@Composable
fun NoPeekCurtainCover(
  headline: String,
  hint: String,
  accent: Color,
  pulseLevel: Float,
  onPeek: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .background(
          Brush.radialGradient(
            listOf(
              accent.copy(alpha = 0.14f + 0.38f * pulseLevel.coerceIn(0f, 1f)),
              Color(0xFF090418),
              Color(0xFF020617),
            ),
          ),
        )
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(92.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.18f + 0.32f * pulseLevel.coerceIn(0f, 1f)))
            .border(3.dp, accent, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Filled.VisibilityOff, contentDescription = "Eyes closed mode", tint = Color.White, modifier = Modifier.size(44.dp))
      }
      Text(headline, color = Color.White, fontWeight = FontWeight.Black, fontSize = 22.sp, textAlign = TextAlign.Center)
      Text(hint, color = Color(0xFFCBD5E1), fontWeight = FontWeight.SemiBold, fontSize = 14.sp, textAlign = TextAlign.Center)
      Box(
        modifier =
          Modifier
            .padding(top = 8.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.5.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onPeek)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text("TAP TO REVEAL", color = Color.White, fontWeight = FontWeight.Black, fontSize = 12.sp)
      }
    }
  }
}
