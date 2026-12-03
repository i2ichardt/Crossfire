package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset procedural audio synthesizer using a lock-free polyphonic ring mixer
 * feeding a low-latency AudioTrack stream.
 */
class SoundEngine {
  companion object {
    private const val SAMPLE_RATE = 22050
    private const val BUFFER_SAMPLES = 512
    private const val MAX_VOICES = 20
  }

  private enum class Waveform {
    SINE,
    TRIANGLE,
    NOISE_BURST,
  }

  private class Voice {
    var active = false
    var waveform = Waveform.SINE
    var phase = 0f
    var freqStart = 440f
    var freqEnd = 440f
    var durationSamples = 1
    var elapsedSamples = 0
    var delaySamples = 0
    var gain = 0.25f
    var decayRate = 8f
  }

  private val voices = Array(MAX_VOICES) { Voice() }
  private val voiceLock = Any()

  @Volatile var enabled: Boolean = true
  @Volatile private var running = false
  private var audioThread: Thread? = null

  fun start() {
    if (running) return
    running = true
    audioThread =
      Thread(
          {
            val minBufBytes =
              AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
              )
            if (minBufBytes <= 0) return@Thread

            val track =
              try {
                AudioTrack.Builder()
                  .setAudioAttributes(
                    AudioAttributes.Builder()
                      .setUsage(AudioAttributes.USAGE_GAME)
                      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                      .build()
                  )
                  .setAudioFormat(
                    AudioFormat.Builder()
                      .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                      .setSampleRate(SAMPLE_RATE)
                      .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                      .build()
                  )
                  .setBufferSizeInBytes(maxOf(minBufBytes, BUFFER_SAMPLES * 4))
                  .setTransferMode(AudioTrack.MODE_STREAM)
                  .build()
              } catch (_: Throwable) {
                null
              } ?: return@Thread

            val pcm = ShortArray(BUFFER_SAMPLES)
            val mix = FloatArray(BUFFER_SAMPLES)

            try {
              track.play()
              while (running) {
                mix.fill(0f)
                synchronized(voiceLock) {
                  for (v in voices) {
                    if (!v.active) continue
                    for (i in 0 until BUFFER_SAMPLES) {
                      if (v.delaySamples > 0) {
                        v.delaySamples--
                        continue
                      }
                      if (v.elapsedSamples >= v.durationSamples) {
                        v.active = false
                        break
                      }
                      val t = v.elapsedSamples.toFloat() / v.durationSamples.toFloat()
                      val freq = v.freqStart + (v.freqEnd - v.freqStart) * t
                      val env = exp(-v.decayRate * t)
                      val sample =
                        when (v.waveform) {
                          Waveform.SINE -> sin(v.phase * 2f * PI.toFloat())
                          Waveform.TRIANGLE -> {
                            val p = v.phase - v.phase.toInt()
                            1f - 4f * kotlin.math.abs(p - 0.5f)
                          }
                          Waveform.NOISE_BURST -> (Random.nextFloat() * 2f - 1f)
                        }
                      mix[i] += sample * env * v.gain
                      v.phase += freq / SAMPLE_RATE
                      if (v.phase >= 1f) v.phase -= 1f
                      v.elapsedSamples++
                    }
                  }
                }

                for (i in 0 until BUFFER_SAMPLES) {
                  val clamped = mix[i].coerceIn(-0.92f, 0.92f)
                  pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                }
                track.write(pcm, 0, BUFFER_SAMPLES)
              }
            } catch (_: Throwable) {
              // Ignore audio device errors gracefully
            } finally {
              try {
                track.stop()
                track.release()
              } catch (_: Throwable) {}
            }
          },
          "CrossfireAudioMixer",
        )
        .apply {
          priority = Thread.MAX_PRIORITY
          isDaemon = true
          start()
        }
  }

  fun release() {
    running = false
    audioThread?.interrupt()
    audioThread = null
  }

  private fun spawnVoice(
    waveform: Waveform,
    freqStart: Float,
    freqEnd: Float,
    durationMs: Int,
    gain: Float,
    decayRate: Float,
    delayMs: Int = 0,
  ) {
    if (!enabled) return
    if (!running) start()
    synchronized(voiceLock) {
      val slot =
        voices.firstOrNull { !it.active } ?: voices.maxByOrNull { it.elapsedSamples } ?: return
      slot.active = true
      slot.waveform = waveform
      slot.phase = 0f
      slot.freqStart = freqStart
      slot.freqEnd = freqEnd
      slot.durationSamples = (SAMPLE_RATE * durationMs / 1000).coerceAtLeast(1)
      slot.elapsedSamples = 0
      slot.delaySamples = (SAMPLE_RATE * delayMs / 1000).coerceAtLeast(0)
      slot.gain = gain
      slot.decayRate = decayRate
    }
  }

  fun playShot(isP1: Boolean) {
    val base = if (isP1) 240f else 275f
    spawnVoice(Waveform.SINE, freqStart = base, freqEnd = 78f, durationMs = 68, gain = 0.24f, decayRate = 6.5f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1200f, freqEnd = 400f, durationMs = 30, gain = 0.10f, decayRate = 9f)
  }

  fun playBearingClack(intensity: Float) {
    val g = (0.07f + intensity * 0.14f).coerceIn(0.05f, 0.22f)
    spawnVoice(Waveform.SINE, freqStart = 2850f, freqEnd = 2620f, durationMs = 34, gain = g, decayRate = 10f)
    spawnVoice(Waveform.SINE, freqStart = 4320f, freqEnd = 4100f, durationMs = 24, gain = g * 0.65f, decayRate = 12f)
  }

  fun playPuckClang(isStar: Boolean, intensity: Float) {
    val g = (0.12f + intensity * 0.18f).coerceIn(0.10f, 0.30f)
    val f1 = if (isStar) 640f else 780f
    val f2 = if (isStar) 980f else 1240f
    spawnVoice(Waveform.TRIANGLE, freqStart = f1, freqEnd = f1 * 0.98f, durationMs = 135, gain = g, decayRate = 5.5f)
    spawnVoice(Waveform.SINE, freqStart = f2, freqEnd = f2 * 0.99f, durationMs = 110, gain = g * 0.7f, decayRate = 6.2f)
  }

  fun playBumperKick(intensity: Float) {
    val g = (0.18f + intensity * 0.16f).coerceIn(0.15f, 0.32f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 180f, freqEnd = 560f, durationMs = 95, gain = g, decayRate = 4.5f)
    spawnVoice(Waveform.SINE, freqStart = 1120f, freqEnd = 1680f, durationMs = 70, gain = g * 0.5f, decayRate = 6f)
  }

  fun playGutterReload() {
    spawnVoice(Waveform.SINE, freqStart = 1480f, freqEnd = 1650f, durationMs = 22, gain = 0.06f, decayRate = 9f)
  }

  fun playCountdownTone(isGo: Boolean) {
    if (isGo) {
      spawnVoice(Waveform.TRIANGLE, freqStart = 880f, freqEnd = 880f, durationMs = 220, gain = 0.24f, decayRate = 3.5f)
      spawnVoice(Waveform.SINE, freqStart = 1318.5f, freqEnd = 1318.5f, durationMs = 260, gain = 0.20f, decayRate = 3.2f)
    } else {
      spawnVoice(Waveform.SINE, freqStart = 587.3f, freqEnd = 587.3f, durationMs = 120, gain = 0.18f, decayRate = 5f)
    }
  }

  fun playGoalFanfare(byP1: Boolean) {
    val root = if (byP1) 523.25f else 440f
    val notes = listOf(root, root * 1.25f, root * 1.5f, root * 2f)
    notes.forEachIndexed { idx, freq ->
      spawnVoice(
        waveform = Waveform.TRIANGLE,
        freqStart = freq,
        freqEnd = freq * 1.01f,
        durationMs = 220,
        gain = 0.22f,
        decayRate = 3.5f,
        delayMs = idx * 85,
      )
    }
  }
}
