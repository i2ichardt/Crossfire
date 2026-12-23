package com.example.suite

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-permission synthesized arcade sound effects played softly
 * on a single background executor so gameplay never stutters.
 */
object SuiteJuiceAudio {
  private val executor = Executors.newSingleThreadExecutor { r ->
    Thread(r, "suite-juice-audio").apply { isDaemon = true }
  }
  private const val SAMPLE_RATE = 22050

  fun playTap() = playSequence(listOf(520f to 42))
  fun playScore() = playSequence(listOf(660f to 55, 880f to 75))
  fun playCombo() = playSequence(listOf(587f to 48, 784f to 54, 1046f to 90))
  fun playMiss() = playSequence(listOf(240f to 90, 180f to 110))
  fun playWin() = playSequence(listOf(523f to 70, 659f to 70, 784f to 70, 1046f to 160))
  fun playTick() = playSequence(listOf(920f to 22))

  private fun playSequence(notes: List<Pair<Float, Int>>) {
    if (!SuiteParkPrefs.soundEnabled) return
    executor.execute {
      runCatching {
        val totalSamples = notes.sumOf { (SAMPLE_RATE * it.second) / 1000 }
        if (totalSamples <= 0) return@runCatching
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for ((freq, durMs) in notes) {
          val len = (SAMPLE_RATE * durMs) / 1000
          for (i in 0 until len) {
            val env = when {
              i < len / 8 -> i.toFloat() / (len / 8f).coerceAtLeast(1f)
              i > len * 3 / 4 -> (len - i).toFloat() / (len / 4f).coerceAtLeast(1f)
              else -> 1f
            }
            val sample = sin(2.0 * PI * freq * i / SAMPLE_RATE) * env * 0.28
            pcm[offset + i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
          }
          offset += len
        }
        val minBuf = AudioTrack.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val byteLen = maxOf(minBuf, pcm.size * 2)
        val track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build(),
            )
            .setBufferSizeInBytes(byteLen)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        val waitMs = notes.sumOf { it.second }.toLong() + 40L
        Thread.sleep(waitMs)
        track.stop()
        track.release()
      }
    }
  }
}

fun HapticFeedback.parkTick() {
  if (SuiteParkPrefs.hapticsEnabled) {
    performHapticFeedback(HapticFeedbackType.TextHandleMove)
  }
}

fun HapticFeedback.parkImpact() {
  if (SuiteParkPrefs.hapticsEnabled) {
    performHapticFeedback(HapticFeedbackType.LongPress)
  }
}

private data class ConfettiPiece(
  val startX: Float,
  val vx: Float,
  val vy: Float,
  val spin: Float,
  val size: Float,
  val color: Color,
  val isCircle: Boolean,
)

/**
 * Festive full-screen celebration confetti burst overlay used on victory screens.
 */
@Composable
fun ConfettiBurstOverlay(
  triggerKey: Any,
  modifier: Modifier = Modifier,
) {
  val pieces =
    remember(triggerKey) {
      val palette = listOf(Color(0xFFFACC15), Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFF4ADE80), Color(0xFFFB7185), Color(0xFFA855F7))
      List(46) {
        ConfettiPiece(
          startX = 0.25f + Random.nextFloat() * 0.50f,
          vx = (Random.nextFloat() - 0.5f) * 1.15f,
          vy = -0.35f - Random.nextFloat() * 0.65f,
          spin = (Random.nextFloat() - 0.5f) * 420f,
          size = 10f + Random.nextFloat() * 12f,
          color = palette[it % palette.size],
          isCircle = it % 3 == 0,
        )
      }
    }
  var elapsed by remember(triggerKey) { mutableFloatStateOf(0f) }

  LaunchedEffect(triggerKey) {
    var last = withFrameNanos { it }
    while (elapsed < 3.2f) {
      val now = withFrameNanos { it }
      elapsed += ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
      last = now
    }
  }

  if (elapsed >= 3.2f) return

  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val alpha = (1f - (elapsed - 2.0f) / 1.2f).coerceIn(0f, 1f)
    pieces.forEach { p ->
      val x = (p.startX + p.vx * elapsed) * w
      val y = (0.34f + p.vy * elapsed + 0.62f * elapsed * elapsed) * h
      if (y in -40f..(h + 40f)) {
        val c = p.color.copy(alpha = alpha)
        rotate(p.spin * elapsed, Offset(x, y)) {
          if (p.isCircle) {
            drawCircle(c, p.size * 0.55f, Offset(x, y))
          } else {
            drawRect(c, Offset(x - p.size * 0.6f, y - p.size * 0.3f), Size(p.size * 1.2f, p.size * 0.6f))
          }
        }
      }
    }
  }
}
