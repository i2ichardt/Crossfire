package com.example.ui.parallax

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sqrt
import kotlin.math.tanh

/** How strongly the gyroscope/accelerometer parallax reacts to device tilt. */
enum class ParallaxIntensity(val label: String, val description: String, val scale: Float) {
  OFF("Off", "Flat view, no tilt motion", 0f),
  SUBTLE("Subtle", "Gentle depth that's easy on the eyes", 0.55f),
  FULL("Full", "Maximum 3D depth and dynamic lighting", 1f),
}

/**
 * App-wide, persisted motion preferences. Backed by SharedPreferences and exposed as Compose
 * snapshot state so any screen (or plain DrawScope code) can read it and react.
 */
object MotionPreferences {
  private const val FILE = "crossfire_motion_prefs"
  private const val KEY_INTENSITY = "parallax_intensity"
  private const val KEY_GLASS = "glass_reflections"
  private const val KEY_HINT_SEEN = "tilt_hint_seen"

  private var prefs: SharedPreferences? = null

  var intensity by mutableStateOf(ParallaxIntensity.FULL)
    private set
  var glassReflections by mutableStateOf(true)
    private set
  var tiltHintSeen by mutableStateOf(false)
    private set

  fun init(context: Context) {
    if (prefs != null) return
    val p = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    prefs = p
    intensity =
      p.getString(KEY_INTENSITY, null)?.let { name -> ParallaxIntensity.entries.firstOrNull { it.name == name } }
        ?: ParallaxIntensity.FULL
    glassReflections = p.getBoolean(KEY_GLASS, true)
    tiltHintSeen = p.getBoolean(KEY_HINT_SEEN, false)
  }

  fun updateIntensity(value: ParallaxIntensity) {
    intensity = value
    prefs?.edit()?.putString(KEY_INTENSITY, value.name)?.apply()
  }

  fun updateGlassReflections(value: Boolean) {
    glassReflections = value
    prefs?.edit()?.putBoolean(KEY_GLASS, value)?.apply()
  }

  fun markTiltHintSeen() {
    tiltHintSeen = true
    prefs?.edit()?.putBoolean(KEY_HINT_SEEN, true)?.apply()
  }
}

/** Where the current tilt signal comes from. */
enum class TiltSource { NONE, ROTATION_VECTOR, ACCELEROMETER, POINTER }

/**
 * Global, smoothed device tilt in normalized units, already scaled by the user's intensity
 * setting. Both axes are in [-1, 1]:
 *  - [x] > 0 when the right edge of the device dips down (rolled right).
 *  - [y] > 0 when the top edge of the device tilts away from the viewer (pitched back).
 *
 * Values are relative to a slowly re-centering baseline, so "neutral" is however the player is
 * naturally holding the phone. Reading [x]/[y] inside a `graphicsLayer {}` block or a DrawScope
 * only invalidates the layer/draw pass, never recomposition, so this is cheap to use per frame.
 */
object DeviceTilt {
  private val xState = mutableFloatStateOf(0f)
  private val yState = mutableFloatStateOf(0f)

  val x: Float get() = xState.floatValue
  val y: Float get() = yState.floatValue

  /** True when tilt is live (sensor or pointer) and the user hasn't turned the effect off. */
  var active by mutableStateOf(false)
    internal set
  var source by mutableStateOf(TiltSource.NONE)
    internal set
  /** True when the system "Remove animations" accessibility setting is on. */
  var reducedMotion by mutableStateOf(false)
    internal set

  private var recenterRequested = false

  internal fun publish(nx: Float, ny: Float) {
    val cx = nx.coerceIn(-1f, 1f)
    val cy = ny.coerceIn(-1f, 1f)
    // Deadband: skip tiny changes so a phone lying still doesn't redraw the scene every sample.
    if (abs(cx - xState.floatValue) > 0.0015f) xState.floatValue = cx
    if (abs(cy - yState.floatValue) > 0.0015f) yState.floatValue = cy
  }

  internal fun reset() {
    xState.floatValue = 0f
    yState.floatValue = 0f
  }

  /** Makes the current device orientation the new "flat" neutral pose. */
  fun recenter() {
    recenterRequested = true
    reset()
  }

  internal fun consumeRecenter(): Boolean {
    val r = recenterRequested
    recenterRequested = false
    return r
  }
}

/**
 * Reads the game rotation vector (gyro + accelerometer fusion, no magnetometer jitter), falling
 * back to the raw accelerometer on devices without a gyroscope. Works on the "up" vector in device
 * coordinates instead of Euler angles, so there's no gimbal lock when the phone is held upright.
 */
internal class TiltSensorController(context: Context) : SensorEventListener {
  private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  private val rotationSensor: Sensor? =
    sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
      ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
  private val accelSensor: Sensor? =
    if (rotationSensor == null) sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) else null

  val source: TiltSource =
    when {
      rotationSensor != null -> TiltSource.ROTATION_VECTOR
      accelSensor != null -> TiltSource.ACCELEROMETER
      else -> TiltSource.NONE
    }

  var scale: Float = 1f

  private val rotMatrix = FloatArray(9)
  private val rotVec = FloatArray(4)
  private var lowX = 0f
  private var lowY = 0f
  private var lowZ = 0f
  private var baseX = Float.NaN
  private var baseY = Float.NaN
  private var outX = 0f
  private var outY = 0f
  private var lastTimestamp = 0L
  private var running = false

  fun start() {
    if (running || sensorManager == null) return
    val sensor = rotationSensor ?: accelSensor ?: return
    running = sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
    resetFilter()
  }

  fun stop() {
    if (!running) return
    sensorManager?.unregisterListener(this)
    running = false
    resetFilter()
  }

  private fun resetFilter() {
    baseX = Float.NaN
    baseY = Float.NaN
    outX = 0f
    outY = 0f
    lastTimestamp = 0L
  }

  override fun onSensorChanged(event: SensorEvent) {
    val dt =
      if (lastTimestamp == 0L) 0.016f
      else ((event.timestamp - lastTimestamp) / 1_000_000_000f).coerceIn(0.001f, 0.1f)
    lastTimestamp = event.timestamp

    var ux: Float
    var uy: Float
    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
      // Accelerometer at rest reports the reaction to gravity, i.e. the "up" vector.
      val a = 1f - exp(-dt / 0.09f)
      lowX += (event.values[0] - lowX) * a
      lowY += (event.values[1] - lowY) * a
      lowZ += (event.values[2] - lowZ) * a
      val len = sqrt(lowX * lowX + lowY * lowY + lowZ * lowZ)
      if (len < 0.5f) return
      ux = lowX / len
      uy = lowY / len
    } else {
      // Some devices report 5 values and throw if all are passed; the first 4 are enough.
      val n = minOf(event.values.size, 4)
      System.arraycopy(event.values, 0, rotVec, 0, n)
      if (n < 4) rotVec[3] = 0f
      SensorManager.getRotationMatrixFromVector(rotMatrix, if (n == 4) rotVec else event.values)
      // Third row = world "up" axis expressed in device coordinates.
      ux = rotMatrix[6]
      uy = rotMatrix[7]
    }

    if (baseX.isNaN() || DeviceTilt.consumeRecenter()) {
      baseX = ux
      baseY = uy
    }
    // Slowly drift the neutral pose toward how the phone is actually being held (~3.5s).
    val drift = 1f - exp(-dt / 3.5f)
    baseX += (ux - baseX) * drift
    baseY += (uy - baseY) * drift

    // ~0.35 in up-vector units ≈ 20° of tilt for full deflection.
    val targetX = softClamp(-(ux - baseX) / 0.35f)
    val targetY = softClamp(-(uy - baseY) / 0.35f)

    val smooth = 1f - exp(-dt / 0.07f)
    outX += (targetX - outX) * smooth
    outY += (targetY - outY) * smooth
    DeviceTilt.publish(outX * scale, outY * scale)
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

  private fun softClamp(v: Float): Float {
    // Smooth saturation instead of a hard stop at the edges.
    return tanh(v * 1.1f)
  }
}

private fun isSystemReducedMotion(context: Context): Boolean =
  try {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
  } catch (_: Throwable) {
    false
  }

/**
 * Hosts the tilt sensor for the whole app. Starts listening only while the activity is resumed
 * and the effect is enabled, honours the system "Remove animations" setting, and falls back to
 * mouse/trackpad hover parallax (ChromeOS, desktop windowing, emulators) when there's no sensor.
 */
@Composable
fun DeviceTiltHost(modifier: Modifier = Modifier, content: @Composable (Modifier) -> Unit) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val controller = remember(context) { TiltSensorController(context.applicationContext) }
  val intensity = MotionPreferences.intensity

  DisposableEffect(lifecycleOwner, controller, intensity) {
    fun sync() {
      val reduced = isSystemReducedMotion(context)
      DeviceTilt.reducedMotion = reduced
      val enabled = intensity != ParallaxIntensity.OFF && !reduced
      controller.scale = intensity.scale
      val resumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
      if (enabled && resumed && controller.source != TiltSource.NONE) {
        controller.start()
        DeviceTilt.source = controller.source
        DeviceTilt.active = true
      } else {
        controller.stop()
        DeviceTilt.reset()
        DeviceTilt.active = enabled && controller.source == TiltSource.NONE
        DeviceTilt.source = if (DeviceTilt.active) TiltSource.POINTER else TiltSource.NONE
      }
    }
    val observer =
      LifecycleEventObserver { _, event ->
        when (event) {
          Lifecycle.Event.ON_RESUME, Lifecycle.Event.ON_PAUSE -> sync()
          else -> Unit
        }
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    sync()
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      controller.stop()
      DeviceTilt.reset()
    }
  }

  val pointerFallback =
    if (controller.source == TiltSource.NONE) {
      Modifier.pointerInput(intensity) {
        awaitPointerEventScope {
          while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (!DeviceTilt.active) continue
            val change = event.changes.firstOrNull() ?: continue
            if (change.type != PointerType.Mouse && change.type != PointerType.Stylus) continue
            when (event.type) {
              PointerEventType.Move, PointerEventType.Enter -> {
                val w = size.width.coerceAtLeast(1)
                val h = size.height.coerceAtLeast(1)
                val nx = (change.position.x / w - 0.5f) * 2f
                val ny = (change.position.y / h - 0.5f) * 2f
                DeviceTilt.publish(nx * intensity.scale * 0.8f, -ny * intensity.scale * 0.8f)
              }
              PointerEventType.Exit -> DeviceTilt.reset()
              else -> Unit
            }
          }
        }
      }
    } else {
      Modifier
    }

  content(modifier.then(pointerFallback))
}
