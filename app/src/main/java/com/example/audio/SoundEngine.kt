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
    SQUARE,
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
                          Waveform.SQUARE -> if (v.phase < 0.5f) 0.85f else -0.85f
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

  fun playTankFire() {
    spawnVoice(Waveform.SQUARE, freqStart = 210f, freqEnd = 72f, durationMs = 115, gain = 0.20f, decayRate = 4.8f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 800f, freqEnd = 220f, durationMs = 60, gain = 0.10f, decayRate = 7f)
  }

  fun playTankRicochet() {
    spawnVoice(Waveform.SQUARE, freqStart = 980f, freqEnd = 640f, durationMs = 42, gain = 0.14f, decayRate = 6.5f)
  }

  fun playTankExplosion() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 550f, freqEnd = 80f, durationMs = 420, gain = 0.30f, decayRate = 3.2f)
    spawnVoice(Waveform.SQUARE, freqStart = 125f, freqEnd = 42f, durationMs = 380, gain = 0.24f, decayRate = 3.6f)
  }

  fun playLapComplete(isFinalLap: Boolean) {
    if (isFinalLap) {
      spawnVoice(Waveform.TRIANGLE, freqStart = 880f, freqEnd = 920f, durationMs = 180, gain = 0.20f, decayRate = 4.0f)
      spawnVoice(Waveform.SINE, freqStart = 1320f, freqEnd = 1320f, durationMs = 220, gain = 0.16f, decayRate = 3.5f, delayMs = 90)
    } else {
      spawnVoice(Waveform.TRIANGLE, freqStart = 740f, freqEnd = 880f, durationMs = 110, gain = 0.14f, decayRate = 5.5f)
    }
  }

  fun playPitRefuelTick() {
    spawnVoice(Waveform.SQUARE, freqStart = 420f, freqEnd = 520f, durationMs = 48, gain = 0.11f, decayRate = 8.0f)
  }

  fun playLowFuelBeep() {
    spawnVoice(Waveform.SQUARE, freqStart = 960f, freqEnd = 960f, durationMs = 75, gain = 0.12f, decayRate = 6.5f)
    spawnVoice(Waveform.SQUARE, freqStart = 960f, freqEnd = 960f, durationMs = 75, gain = 0.12f, decayRate = 6.5f, delayMs = 105)
  }

  fun playWallScrape() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1100f, freqEnd = 280f, durationMs = 65, gain = 0.13f, decayRate = 8.5f)
  }

  fun playCheckeredFlag() {
    val notes = listOf(523.25f, 659.25f, 783.99f, 1046.5f)
    notes.forEachIndexed { idx, freq ->
      spawnVoice(
        waveform = Waveform.TRIANGLE,
        freqStart = freq,
        freqEnd = freq,
        durationMs = 240,
        gain = 0.21f,
        decayRate = 3.2f,
        delayMs = idx * 80,
      )
    }
  }

  fun playLaserZap() {
    spawnVoice(Waveform.SQUARE, freqStart = 1150f, freqEnd = 360f, durationMs = 68, gain = 0.16f, decayRate = 7.2f)
  }

  fun playArmorHit() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 520f, freqEnd = 680f, durationMs = 50, gain = 0.17f, decayRate = 8.0f)
  }

  fun playBaseHit() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 420f, freqEnd = 90f, durationMs = 240, gain = 0.28f, decayRate = 4.2f)
    spawnVoice(Waveform.SQUARE, freqStart = 140f, freqEnd = 52f, durationMs = 240, gain = 0.22f, decayRate = 4.5f)
  }

  fun playWaveUp() {
    spawnVoice(Waveform.SINE, freqStart = 440f, freqEnd = 880f, durationMs = 210, gain = 0.16f, decayRate = 4.0f)
  }

  fun playHoldLockBeep() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 660f, freqEnd = 990f, durationMs = 90, gain = 0.17f, decayRate = 6.0f)
  }

  fun playHeartbeatPulse(intensity: Float) {
    val g = (0.10f + intensity * 0.14f).coerceIn(0.08f, 0.24f)
    spawnVoice(Waveform.SINE, freqStart = 115f, freqEnd = 62f, durationMs = 85, gain = g, decayRate = 7.0f)
  }

  fun playReleaseBuzzer() {
    spawnVoice(Waveform.SQUARE, freqStart = 190f, freqEnd = 95f, durationMs = 340, gain = 0.25f, decayRate = 3.2f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 480f, freqEnd = 120f, durationMs = 220, gain = 0.14f, decayRate = 4.5f)
  }

  fun playRoadCrash() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 720f, freqEnd = 100f, durationMs = 320, gain = 0.28f, decayRate = 3.5f)
    spawnVoice(Waveform.SQUARE, freqStart = 160f, freqEnd = 58f, durationMs = 280, gain = 0.24f, decayRate = 4.0f)
  }

  fun playRoadPassObstacle() {
    spawnVoice(Waveform.SINE, freqStart = 880f, freqEnd = 1120f, durationMs = 45, gain = 0.08f, decayRate = 9.0f)
  }

  fun playRobotPunchWhoosh() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1400f, freqEnd = 420f, durationMs = 55, gain = 0.11f, decayRate = 8.5f)
  }

  fun playRobotBlockClang() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 1180f, freqEnd = 920f, durationMs = 62, gain = 0.17f, decayRate = 7.5f)
    spawnVoice(Waveform.SQUARE, freqStart = 640f, freqEnd = 520f, durationMs = 45, gain = 0.10f, decayRate = 9.0f)
  }

  fun playRobotChinHit(heavy: Boolean) {
    val dur = if (heavy) 160 else 110
    val gain = if (heavy) 0.28f else 0.22f
    spawnVoice(Waveform.SQUARE, freqStart = if (heavy) 210f else 280f, freqEnd = 68f, durationMs = dur, gain = gain, decayRate = 5.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 950f, freqEnd = 220f, durationMs = 70, gain = 0.15f, decayRate = 6.5f)
  }

  fun playRobotHeadPop() {
    // Classic spring boing + boxing ring bell ding!
    spawnVoice(Waveform.SINE, freqStart = 280f, freqEnd = 920f, durationMs = 260, gain = 0.24f, decayRate = 2.8f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 1567.98f, freqEnd = 1567.98f, durationMs = 380, gain = 0.22f, decayRate = 2.2f, delayMs = 60)
  }

  fun playCardFlip() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2400f, freqEnd = 900f, durationMs = 26, gain = 0.08f, decayRate = 12f)
  }

  fun playCardPlace() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 420f, freqEnd = 310f, durationMs = 38, gain = 0.11f, decayRate = 10f)
  }

  fun playFoundationUp() {
    spawnVoice(Waveform.SINE, freqStart = 784f, freqEnd = 1174.66f, durationMs = 95, gain = 0.16f, decayRate = 6.0f)
  }

  fun playSandPour() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1800f, freqEnd = 1100f, durationMs = 55, gain = 0.08f, decayRate = 8.0f)
  }

  fun playSandJam() {
    spawnVoice(Waveform.SQUARE, freqStart = 220f, freqEnd = 160f, durationMs = 80, gain = 0.12f, decayRate = 7.5f)
  }

  fun playDiscDrop() {
    spawnVoice(Waveform.SINE, freqStart = 340f, freqEnd = 140f, durationMs = 85, gain = 0.18f, decayRate = 7.0f)
  }

  fun playPieceSlide() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 520f, freqEnd = 680f, durationMs = 55, gain = 0.14f, decayRate = 8.5f)
  }

  fun playBoxComplete() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 660f, freqEnd = 990f, durationMs = 110, gain = 0.19f, decayRate = 5.5f)
  }

  fun playScratchShhh() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2600f, freqEnd = 1500f, durationMs = 28, gain = 0.06f, decayRate = 12f)
  }

  fun playTicketDudFlip() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 360f, freqEnd = 220f, durationMs = 70, gain = 0.12f, decayRate = 8.0f)
  }

  fun playTicketWinnerFanfare() {
    val notes = listOf(587.33f, 783.99f, 987.77f, 1174.66f)
    notes.forEachIndexed { idx, freq ->
      spawnVoice(
        waveform = Waveform.TRIANGLE,
        freqStart = freq,
        freqEnd = freq,
        durationMs = 170,
        gain = 0.20f,
        decayRate = 4.0f,
        delayMs = idx * 65,
      )
    }
  }

  fun playFlickSwipe(intensity: Float = 0.7f) {
    val g = (0.10f + intensity * 0.12f).coerceIn(0.08f, 0.24f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2100f, freqEnd = 680f, durationMs = 42, gain = g, decayRate = 9f)
    spawnVoice(Waveform.SINE, freqStart = 320f, freqEnd = 160f, durationMs = 45, gain = g * 0.75f, decayRate = 8f)
  }

  fun playWoodPuckClack(intensity: Float = 0.6f) {
    val g = (0.10f + intensity * 0.18f).coerceIn(0.08f, 0.28f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 920f, freqEnd = 520f, durationMs = 36, gain = g, decayRate = 11f)
    spawnVoice(Waveform.SINE, freqStart = 1580f, freqEnd = 1120f, durationMs = 24, gain = g * 0.6f, decayRate = 13f)
  }

  fun playSlingshotStretch() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 165f, freqEnd = 240f, durationMs = 32, gain = 0.06f, decayRate = 10f)
  }

  fun playSlingshotSnap(power: Float = 0.8f) {
    val g = (0.14f + power * 0.14f).coerceIn(0.12f, 0.28f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 190f, freqEnd = 520f, durationMs = 75, gain = g, decayRate = 6.5f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1400f, freqEnd = 520f, durationMs = 35, gain = g * 0.45f, decayRate = 9f)
  }

  fun playBlockSmash(heavy: Boolean = false) {
    val g = if (heavy) 0.24f else 0.16f
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1100f, freqEnd = 260f, durationMs = if (heavy) 110 else 68, gain = g, decayRate = 6.5f)
    spawnVoice(Waveform.SQUARE, freqStart = if (heavy) 240f else 360f, freqEnd = 90f, durationMs = 70, gain = g * 0.6f, decayRate = 7.5f)
  }

  fun playTntExplosion() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 640f, freqEnd = 70f, durationMs = 380, gain = 0.30f, decayRate = 3.2f)
    spawnVoice(Waveform.SINE, freqStart = 120f, freqEnd = 38f, durationMs = 320, gain = 0.26f, decayRate = 3.8f)
  }

  fun playMarioJump(isSpin: Boolean = false) {
    val startF = if (isSpin) 520f else 340f
    val endF = if (isSpin) 1080f else 790f
    spawnVoice(Waveform.SQUARE, freqStart = startF, freqEnd = endF, durationMs = 105, gain = 0.16f, decayRate = 5.5f)
  }

  fun playCoinPickup() {
    spawnVoice(Waveform.SQUARE, freqStart = 987.77f, freqEnd = 987.77f, durationMs = 55, gain = 0.14f, decayRate = 8.0f)
    spawnVoice(Waveform.SQUARE, freqStart = 1318.51f, freqEnd = 1318.51f, durationMs = 150, gain = 0.16f, decayRate = 5.0f, delayMs = 52)
  }

  fun playBlockBump() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 280f, freqEnd = 540f, durationMs = 70, gain = 0.18f, decayRate = 7.0f)
  }

  fun playEnemyStomp() {
    spawnVoice(Waveform.SQUARE, freqStart = 390f, freqEnd = 180f, durationMs = 65, gain = 0.18f, decayRate = 8.0f)
    spawnVoice(Waveform.SINE, freqStart = 520f, freqEnd = 780f, durationMs = 70, gain = 0.14f, decayRate = 6.5f, delayMs = 30)
  }

  fun playPlayerStumble() {
    spawnVoice(Waveform.SQUARE, freqStart = 320f, freqEnd = 110f, durationMs = 220, gain = 0.22f, decayRate = 4.2f)
  }

  fun playFlagpoleClear() {
    val notes = listOf(523.25f, 659.25f, 783.99f, 1046.5f, 1318.51f)
    notes.forEachIndexed { idx, f ->
      spawnVoice(Waveform.SQUARE, freqStart = f, freqEnd = f, durationMs = 110, gain = 0.14f, decayRate = 5.2f, delayMs = idx * 65)
    }
  }

  fun playGreenLightChime() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 587.33f, freqEnd = 880f, durationMs = 140, gain = 0.18f, decayRate = 5.0f)
  }

  fun playYellowWarnBeep() {
    spawnVoice(Waveform.SINE, freqStart = 740f, freqEnd = 740f, durationMs = 75, gain = 0.15f, decayRate = 7.0f)
  }

  fun playRedLightSnap() {
    spawnVoice(Waveform.SQUARE, freqStart = 880f, freqEnd = 220f, durationMs = 160, gain = 0.22f, decayRate = 5.0f)
  }

  fun playRedLaserCaught() {
    spawnVoice(Waveform.SQUARE, freqStart = 440f, freqEnd = 90f, durationMs = 300, gain = 0.26f, decayRate = 3.5f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1500f, freqEnd = 300f, durationMs = 180, gain = 0.18f, decayRate = 5.0f)
  }

  fun playSimonPad(padIndex: Int) {
    val freq =
      when (padIndex) {
        0 -> 329.63f // E4 Green
        1 -> 440.00f // A4 Red
        2 -> 554.37f // C#5 Yellow
        else -> 659.25f // E5 Blue
      }
    spawnVoice(Waveform.TRIANGLE, freqStart = freq, freqEnd = freq, durationMs = 210, gain = 0.22f, decayRate = 3.8f)
    spawnVoice(Waveform.SINE, freqStart = freq * 2f, freqEnd = freq * 2f, durationMs = 160, gain = 0.08f, decayRate = 5.2f)
  }

  fun playSimonBuzz() {
    spawnVoice(Waveform.SQUARE, freqStart = 150f, freqEnd = 105f, durationMs = 280, gain = 0.24f, decayRate = 3.2f)
  }

  fun playBeanbagThud(onWood: Boolean) {
    val freq = if (onWood) 185f else 115f
    spawnVoice(Waveform.SINE, freqStart = freq, freqEnd = 52f, durationMs = 68, gain = 0.22f, decayRate = 8.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 850f, freqEnd = 220f, durationMs = 36, gain = 0.11f, decayRate = 11.0f)
  }

  fun playCornholeSink() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 523.25f, freqEnd = 783.99f, durationMs = 120, gain = 0.22f, decayRate = 4.5f)
    spawnVoice(Waveform.SINE, freqStart = 1046.50f, freqEnd = 1046.50f, durationMs = 190, gain = 0.18f, decayRate = 3.6f, delayMs = 65)
  }

  fun playGauntletFall(knockedByObstacle: Boolean) {
    val startF = if (knockedByObstacle) 480f else 360f
    spawnVoice(Waveform.SINE, freqStart = startF, freqEnd = 90f, durationMs = 240, gain = 0.24f, decayRate = 4.0f)
    if (knockedByObstacle) {
      spawnVoice(Waveform.NOISE_BURST, freqStart = 900f, freqEnd = 220f, durationMs = 90, gain = 0.16f, decayRate = 7.0f)
    }
  }

  fun playInvaderShot() {
    spawnVoice(Waveform.SQUARE, freqStart = 1050f, freqEnd = 340f, durationMs = 75, gain = 0.13f, decayRate = 7.2f)
  }

  fun playInvaderKill() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1200f, freqEnd = 200f, durationMs = 95, gain = 0.18f, decayRate = 6.2f)
    spawnVoice(Waveform.SQUARE, freqStart = 320f, freqEnd = 110f, durationMs = 80, gain = 0.14f, decayRate = 6.8f)
  }

  fun playUfoBonus() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 880f, freqEnd = 1320f, durationMs = 140, gain = 0.20f, decayRate = 4.2f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 1320f, freqEnd = 880f, durationMs = 140, gain = 0.18f, decayRate = 4.2f, delayMs = 120)
  }

  fun playSnapClaimed() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 659.25f, freqEnd = 987.77f, durationMs = 90, gain = 0.20f, decayRate = 5.5f)
    spawnVoice(Waveform.SINE, freqStart = 1318.51f, freqEnd = 1318.51f, durationMs = 130, gain = 0.16f, decayRate = 5.0f, delayMs = 45)
  }

  fun playMazeWoodTap(intensity: Float = 0.6f) {
    val g = (0.07f + intensity * 0.13f).coerceIn(0.06f, 0.20f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 640f, freqEnd = 360f, durationMs = 34, gain = g, decayRate = 12f)
    spawnVoice(Waveform.SINE, freqStart = 1220f, freqEnd = 780f, durationMs = 20, gain = g * 0.45f, decayRate = 14f)
  }

  fun playMazeHoleDrop() {
    spawnVoice(Waveform.SINE, freqStart = 420f, freqEnd = 95f, durationMs = 250, gain = 0.23f, decayRate = 4.2f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 210f, freqEnd = 75f, durationMs = 210, gain = 0.14f, decayRate = 5.0f, delayMs = 30)
  }

  fun playMazeCupSink() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 587.33f, freqEnd = 880f, durationMs = 110, gain = 0.22f, decayRate = 4.8f)
    spawnVoice(Waveform.SINE, freqStart = 1174.66f, freqEnd = 1174.66f, durationMs = 200, gain = 0.20f, decayRate = 3.5f, delayMs = 70)
  }

  fun playMotoJump() {
    spawnVoice(Waveform.SQUARE, freqStart = 210f, freqEnd = 520f, durationMs = 95, gain = 0.14f, decayRate = 6.0f)
  }

  fun playMotoCoolBoost() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 660f, freqEnd = 1180f, durationMs = 120, gain = 0.16f, decayRate = 5.5f)
  }

  fun playMotoOverheat() {
    spawnVoice(Waveform.SQUARE, freqStart = 290f, freqEnd = 95f, durationMs = 260, gain = 0.20f, decayRate = 3.8f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1800f, freqEnd = 420f, durationMs = 220, gain = 0.16f, decayRate = 4.2f)
  }

  fun playFoosPocketDrop() {
    spawnVoice(Waveform.SINE, freqStart = 520f, freqEnd = 240f, durationMs = 65, gain = 0.18f, decayRate = 9.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 310f, freqEnd = 190f, durationMs = 45, gain = 0.12f, decayRate = 11.0f, delayMs = 24)
  }

  fun playFoosSpringKick() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 180f, freqEnd = 680f, durationMs = 78, gain = 0.22f, decayRate = 6.8f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1450f, freqEnd = 360f, durationMs = 42, gain = 0.14f, decayRate = 10.5f)
  }

  fun playFoosDryClick() {
    spawnVoice(Waveform.SQUARE, freqStart = 220f, freqEnd = 135f, durationMs = 36, gain = 0.12f, decayRate = 14.0f)
  }

  fun playMineDig() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 390f, freqEnd = 520f, durationMs = 40, gain = 0.14f, decayRate = 11.0f)
  }

  fun playMineFlood() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 440f, freqEnd = 880f, durationMs = 110, gain = 0.16f, decayRate = 6.2f)
  }

  fun playMineFlag() {
    spawnVoice(Waveform.SQUARE, freqStart = 660f, freqEnd = 780f, durationMs = 38, gain = 0.13f, decayRate = 12.0f)
  }

  fun playMineBoom() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 580f, freqEnd = 65f, durationMs = 340, gain = 0.28f, decayRate = 3.5f)
    spawnVoice(Waveform.SINE, freqStart = 110f, freqEnd = 36f, durationMs = 280, gain = 0.24f, decayRate = 4.0f)
  }

  fun playGalleryShot() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1650f, freqEnd = 320f, durationMs = 55, gain = 0.22f, decayRate = 10.5f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 240f, freqEnd = 90f, durationMs = 45, gain = 0.16f, decayRate = 12.0f)
  }

  fun playGalleryBellHit(isGolden: Boolean = false) {
    val freq = if (isGolden) 1318.51f else 880f
    spawnVoice(Waveform.SINE, freqStart = freq, freqEnd = freq * 1.15f, durationMs = if (isGolden) 220 else 120, gain = 0.20f, decayRate = 4.5f)
    if (isGolden) {
      spawnVoice(Waveform.TRIANGLE, freqStart = 1760f, freqEnd = 1760f, durationMs = 160, gain = 0.15f, decayRate = 5.0f, delayMs = 45)
    }
  }

  fun playGalleryPenalty() {
    spawnVoice(Waveform.SQUARE, freqStart = 180f, freqEnd = 85f, durationMs = 200, gain = 0.22f, decayRate = 4.8f)
  }

  fun playZipTooth() {
    spawnVoice(Waveform.SQUARE, freqStart = 680f, freqEnd = 920f, durationMs = 24, gain = 0.10f, decayRate = 16.0f)
  }

  fun playZipComplete() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 523.25f, freqEnd = 1046.5f, durationMs = 135, gain = 0.20f, decayRate = 5.5f)
    spawnVoice(Waveform.SINE, freqStart = 1318.51f, freqEnd = 1567.98f, durationMs = 110, gain = 0.14f, decayRate = 6.0f, delayMs = 45)
  }

  fun playBladeWhoosh() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2100f, freqEnd = 420f, durationMs = 70, gain = 0.14f, decayRate = 9.0f)
  }

  fun playFruitSplat(isComboOrGold: Boolean = false) {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1150f, freqEnd = 280f, durationMs = 60, gain = 0.18f, decayRate = 9.5f)
    val f = if (isComboOrGold) 1174.66f else 659.25f
    spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = f * 1.32f, durationMs = 120, gain = 0.18f, decayRate = 5.8f)
  }

  fun playBombFuseBoom() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 640f, freqEnd = 55f, durationMs = 340, gain = 0.28f, decayRate = 3.4f)
    spawnVoice(Waveform.SINE, freqStart = 125f, freqEnd = 36f, durationMs = 290, gain = 0.24f, decayRate = 3.9f)
  }

  fun playDerbyGateBell() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 987.77f, freqEnd = 987.77f, durationMs = 170, gain = 0.20f, decayRate = 4.6f)
    spawnVoice(Waveform.SINE, freqStart = 1479.98f, freqEnd = 1479.98f, durationMs = 150, gain = 0.14f, decayRate = 5.0f, delayMs = 60)
  }

  fun playDerbyBetLock() {
    spawnVoice(Waveform.SQUARE, freqStart = 587.33f, freqEnd = 880f, durationMs = 55, gain = 0.14f, decayRate = 10.5f)
  }

  fun playFrogHop() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 320f, freqEnd = 680f, durationMs = 46, gain = 0.16f, decayRate = 11.5f)
  }

  fun playFrogSplash() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 980f, freqEnd = 140f, durationMs = 155, gain = 0.22f, decayRate = 5.4f)
    spawnVoice(Waveform.SQUARE, freqStart = 210f, freqEnd = 95f, durationMs = 130, gain = 0.15f, decayRate = 6.0f)
  }

  fun playFrogPadGoal() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 659.25f, freqEnd = 987.77f, durationMs = 145, gain = 0.20f, decayRate = 5.2f)
    spawnVoice(Waveform.SINE, freqStart = 1318.51f, freqEnd = 1567.98f, durationMs = 120, gain = 0.15f, decayRate = 5.5f, delayMs = 55)
  }

  fun playKitchenChop() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1400f, freqEnd = 340f, durationMs = 38, gain = 0.16f, decayRate = 13.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 280f, freqEnd = 180f, durationMs = 30, gain = 0.12f, decayRate = 14.0f)
  }

  fun playKitchenSizzle() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2400f, freqEnd = 950f, durationMs = 90, gain = 0.13f, decayRate = 8.0f)
  }

  fun playKitchenServeBell() {
    spawnVoice(Waveform.SINE, freqStart = 1567.98f, freqEnd = 1567.98f, durationMs = 240, gain = 0.22f, decayRate = 4.2f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 1046.5f, freqEnd = 1567.98f, durationMs = 130, gain = 0.14f, decayRate = 5.5f, delayMs = 60)
  }

  fun playFarmWater() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2200f, freqEnd = 900f, durationMs = 80, gain = 0.12f, decayRate = 8.5f)
    spawnVoice(Waveform.SINE, freqStart = 520f, freqEnd = 780f, durationMs = 65, gain = 0.10f, decayRate = 8.0f)
  }

  fun playFarmHarvest() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 587.33f, freqEnd = 880f, durationMs = 95, gain = 0.18f, decayRate = 6.0f)
    spawnVoice(Waveform.SINE, freqStart = 1174.66f, freqEnd = 1318.51f, durationMs = 110, gain = 0.14f, decayRate = 5.5f, delayMs = 45)
  }

  fun playTileSlide() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 420f, freqEnd = 560f, durationMs = 34, gain = 0.13f, decayRate = 14.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1200f, freqEnd = 450f, durationMs = 20, gain = 0.06f, decayRate = 16.0f)
  }

  fun playPuzzleSolve() {
    val notes = listOf(523.25f, 659.25f, 783.99f, 1046.5f)
    notes.forEachIndexed { idx, f ->
      spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = f * 1.01f, durationMs = 170, gain = 0.20f, decayRate = 4.5f, delayMs = idx * 60)
    }
  }

  fun playPaintPop() {
    spawnVoice(Waveform.SINE, freqStart = 480f, freqEnd = 740f, durationMs = 36, gain = 0.14f, decayRate = 13.5f)
  }

  fun playColorComplete() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 659.25f, freqEnd = 987.77f, durationMs = 115, gain = 0.18f, decayRate = 6.0f)
    spawnVoice(Waveform.SINE, freqStart = 1318.51f, freqEnd = 1318.51f, durationMs = 130, gain = 0.13f, decayRate = 5.5f, delayMs = 45)
  }

  fun playMirrorFlip() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 540f, freqEnd = 820f, durationMs = 38, gain = 0.14f, decayRate = 13.0f)
    spawnVoice(Waveform.SINE, freqStart = 1280f, freqEnd = 1480f, durationMs = 24, gain = 0.08f, decayRate = 16.0f)
  }

  fun playLaserGoal() {
    val notes = listOf(587.33f, 880f, 1174.66f, 1479.98f)
    notes.forEachIndexed { idx, f ->
      spawnVoice(Waveform.SINE, freqStart = f, freqEnd = f * 1.02f, durationMs = 160, gain = 0.18f, decayRate = 4.6f, delayMs = idx * 48)
    }
  }

  fun playGolfPutt(power: Float = 0.6f) {
    val f = 190f + power.coerceIn(0f, 1f) * 140f
    spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = 75f, durationMs = 45, gain = 0.18f, decayRate = 12.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 950f, freqEnd = 280f, durationMs = 26, gain = 0.09f, decayRate = 15.0f)
  }

  fun playGolfBank() {
    spawnVoice(Waveform.SQUARE, freqStart = 360f, freqEnd = 190f, durationMs = 36, gain = 0.12f, decayRate = 14.0f)
  }

  fun playGolfCupDrop() {
    spawnVoice(Waveform.SINE, freqStart = 520f, freqEnd = 420f, durationMs = 55, gain = 0.18f, decayRate = 10.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 880f, freqEnd = 1318.51f, durationMs = 150, gain = 0.20f, decayRate = 5.0f, delayMs = 60)
  }

  fun playGolfSplash() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1200f, freqEnd = 160f, durationMs = 180, gain = 0.22f, decayRate = 5.2f)
    spawnVoice(Waveform.SINE, freqStart = 320f, freqEnd = 140f, durationMs = 130, gain = 0.14f, decayRate = 6.5f)
  }

  fun playBowlRelease() {
    spawnVoice(Waveform.SINE, freqStart = 110f, freqEnd = 72f, durationMs = 95, gain = 0.20f, decayRate = 7.5f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 420f, freqEnd = 180f, durationMs = 65, gain = 0.10f, decayRate = 10.0f)
  }

  fun playBowlPinCrash(pinCount: Int = 5) {
    val boost = (pinCount.coerceIn(1, 10) / 10f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2100f, freqEnd = 360f, durationMs = 110 + (boost * 90).toInt(), gain = 0.22f + boost * 0.08f, decayRate = 6.2f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 640f + boost * 220f, freqEnd = 240f, durationMs = 85, gain = 0.18f, decayRate = 8.0f)
    if (pinCount >= 8) {
      spawnVoice(Waveform.SINE, freqStart = 987.77f, freqEnd = 1479.98f, durationMs = 140, gain = 0.15f, decayRate = 5.5f, delayMs = 55)
    }
  }

  fun playBowlGutter() {
    spawnVoice(Waveform.SQUARE, freqStart = 165f, freqEnd = 82f, durationMs = 175, gain = 0.18f, decayRate = 5.2f)
  }

  fun playMemoryFlip() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 460f, freqEnd = 740f, durationMs = 36, gain = 0.13f, decayRate = 13.0f)
  }

  fun playMemoryMatch(streak: Int = 1) {
    val boost = 1f + (streak.coerceIn(1, 5) - 1) * 0.08f
    spawnVoice(Waveform.TRIANGLE, freqStart = 587.33f * boost, freqEnd = 880f * boost, durationMs = 110, gain = 0.18f, decayRate = 5.8f)
    spawnVoice(Waveform.SINE, freqStart = 1174.66f * boost, freqEnd = 1318.51f * boost, durationMs = 120, gain = 0.14f, decayRate = 5.5f, delayMs = 45)
  }

  fun playMemoryMismatch() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 280f, freqEnd = 190f, durationMs = 115, gain = 0.13f, decayRate = 7.5f)
  }

  fun playSwordSlash() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1850f, freqEnd = 420f, durationMs = 45, gain = 0.11f, decayRate = 12.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 420f, freqEnd = 190f, durationMs = 42, gain = 0.10f, decayRate = 13.0f)
  }

  fun playUpgradeDraftReady() {
    val notes = listOf(523.25f, 659.25f, 783.99f, 1046.5f)
    notes.forEachIndexed { idx, f ->
      spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = f * 1.02f, durationMs = 140, gain = 0.19f, decayRate = 5.0f, delayMs = idx * 45)
    }
  }

  fun playKingDamaged() {
    spawnVoice(Waveform.SQUARE, freqStart = 170f, freqEnd = 78f, durationMs = 175, gain = 0.22f, decayRate = 5.5f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 640f, freqEnd = 180f, durationMs = 110, gain = 0.12f, decayRate = 7.0f)
  }

  fun playMontyShuffleWhoosh() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1400f, freqEnd = 720f, durationMs = 34, gain = 0.08f, decayRate = 14.0f)
  }

  fun playMontyQueenReveal() {
    val notes = listOf(659.25f, 987.77f, 1318.51f)
    notes.forEachIndexed { idx, f ->
      spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = f * 1.01f, durationMs = 150, gain = 0.20f, decayRate = 5.0f, delayMs = idx * 50)
    }
  }

  fun playMontySkullTrap() {
    spawnVoice(Waveform.SQUARE, freqStart = 210f, freqEnd = 68f, durationMs = 260, gain = 0.25f, decayRate = 4.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 900f, freqEnd = 140f, durationMs = 190, gain = 0.18f, decayRate = 5.2f)
  }

  fun playGuitarNote(freqHz: Float, sustain: Boolean) {
    val dur = if (sustain) 340 else 155
    val decay = if (sustain) 3.4f else 6.8f
    // Pick transient + rich rock overdrive fundamental + octave harmonic
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2100f, freqEnd = 750f, durationMs = 24, gain = 0.08f, decayRate = 16.0f)
    spawnVoice(Waveform.SQUARE, freqStart = freqHz, freqEnd = freqHz * 0.996f, durationMs = dur, gain = 0.18f, decayRate = decay)
    spawnVoice(Waveform.TRIANGLE, freqStart = freqHz * 2f, freqEnd = freqHz * 1.99f, durationMs = dur, gain = 0.11f, decayRate = decay + 1.2f)
  }

  fun playGuitarMiss() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 520f, freqEnd = 160f, durationMs = 65, gain = 0.14f, decayRate = 11.0f)
    spawnVoice(Waveform.SQUARE, freqStart = 118f, freqEnd = 76f, durationMs = 80, gain = 0.14f, decayRate = 10.0f)
  }

  fun playGateGood() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 523.25f, freqEnd = 783.99f, durationMs = 90, gain = 0.17f, decayRate = 6.5f)
    spawnVoice(Waveform.SINE, freqStart = 1046.5f, freqEnd = 1318.51f, durationMs = 100, gain = 0.13f, decayRate = 6.0f, delayMs = 35)
  }

  fun playGateBad() {
    spawnVoice(Waveform.SQUARE, freqStart = 210f, freqEnd = 92f, durationMs = 135, gain = 0.20f, decayRate = 6.2f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 760f, freqEnd = 180f, durationMs = 85, gain = 0.12f, decayRate = 8.5f)
  }

  fun playRopeWhoosh() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 880f, freqEnd = 360f, durationMs = 55, gain = 0.08f, decayRate = 12.0f)
  }

  fun playRopeJump() {
    spawnVoice(Waveform.SINE, freqStart = 310f, freqEnd = 620f, durationMs = 58, gain = 0.13f, decayRate = 11.5f)
  }

  fun playRopeTrip() {
    spawnVoice(Waveform.SQUARE, freqStart = 185f, freqEnd = 68f, durationMs = 175, gain = 0.22f, decayRate = 5.4f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 920f, freqEnd = 160f, durationMs = 115, gain = 0.14f, decayRate = 7.5f)
  }

  fun playEggReveal() {
    spawnVoice(Waveform.SINE, freqStart = 880f, freqEnd = 1318.51f, durationMs = 70, gain = 0.12f, decayRate = 10.5f)
  }

  fun playEggCollect(isGolden: Boolean) {
    if (isGolden) {
      val notes = listOf(659.25f, 880f, 1174.66f, 1567.98f)
      notes.forEachIndexed { idx, f ->
        spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = f * 1.02f, durationMs = 135, gain = 0.18f, decayRate = 5.5f, delayMs = idx * 38)
      }
    } else {
      spawnVoice(Waveform.TRIANGLE, freqStart = 587.33f, freqEnd = 880f, durationMs = 90, gain = 0.17f, decayRate = 6.5f)
      spawnVoice(Waveform.SINE, freqStart = 1174.66f, freqEnd = 1396.91f, durationMs = 95, gain = 0.13f, decayRate = 6.2f, delayMs = 40)
    }
  }

  fun playProximityHot() {
    spawnVoice(Waveform.SINE, freqStart = 740f, freqEnd = 920f, durationMs = 42, gain = 0.08f, decayRate = 14.0f)
  }

  fun playSkeeballRoll() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 420f, freqEnd = 240f, durationMs = 130, gain = 0.10f, decayRate = 6.5f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 180f, freqEnd = 130f, durationMs = 95, gain = 0.09f, decayRate = 9.0f)
  }

  fun playSkeeballRimClack() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1850f, freqEnd = 920f, durationMs = 36, gain = 0.14f, decayRate = 16.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 640f, freqEnd = 360f, durationMs = 44, gain = 0.11f, decayRate = 14.0f)
  }

  fun playSkeeballScore(points: Int) {
    if (points >= 100) {
      val notes = listOf(587.33f, 880f, 1174.66f, 1567.98f)
      notes.forEachIndexed { idx, f ->
        spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = f * 1.02f, durationMs = 150, gain = 0.19f, decayRate = 5.0f, delayMs = idx * 42)
      }
    } else if (points >= 40) {
      spawnVoice(Waveform.TRIANGLE, freqStart = 523.25f, freqEnd = 783.99f, durationMs = 110, gain = 0.18f, decayRate = 6.0f)
      spawnVoice(Waveform.SINE, freqStart = 1046.5f, freqEnd = 1318.51f, durationMs = 115, gain = 0.14f, decayRate = 6.0f, delayMs = 38)
    } else if (points > 0) {
      spawnVoice(Waveform.TRIANGLE, freqStart = 440f, freqEnd = 587.33f, durationMs = 85, gain = 0.15f, decayRate = 8.0f)
    } else {
      spawnVoice(Waveform.SQUARE, freqStart = 180f, freqEnd = 115f, durationMs = 95, gain = 0.12f, decayRate = 9.0f)
    }
  }

  fun playMowerTrim() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 960f, freqEnd = 420f, durationMs = 48, gain = 0.08f, decayRate = 13.0f)
    spawnVoice(Waveform.SQUARE, freqStart = 115f, freqEnd = 132f, durationMs = 52, gain = 0.06f, decayRate = 12.0f)
  }

  fun playChessMove() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 920f, freqEnd = 280f, durationMs = 28, gain = 0.14f, decayRate = 18.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 240f, freqEnd = 140f, durationMs = 42, gain = 0.13f, decayRate = 15.0f)
  }

  fun playChessCapture() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1480f, freqEnd = 360f, durationMs = 46, gain = 0.19f, decayRate = 13.0f)
    spawnVoice(Waveform.SQUARE, freqStart = 310f, freqEnd = 120f, durationMs = 68, gain = 0.15f, decayRate = 11.0f)
  }

  fun playChessCheck() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 659.25f, freqEnd = 880f, durationMs = 95, gain = 0.18f, decayRate = 7.0f)
    spawnVoice(Waveform.SINE, freqStart = 987.77f, freqEnd = 1174.66f, durationMs = 110, gain = 0.15f, decayRate = 6.5f, delayMs = 48)
  }

  fun playFlappyWing() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 340f, freqEnd = 680f, durationMs = 62, gain = 0.14f, decayRate = 11.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1200f, freqEnd = 520f, durationMs = 38, gain = 0.08f, decayRate = 15.0f)
  }

  fun playCraftPlace() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1080f, freqEnd = 360f, durationMs = 26, gain = 0.15f, decayRate = 18.0f)
    spawnVoice(Waveform.SQUARE, freqStart = 290f, freqEnd = 190f, durationMs = 34, gain = 0.12f, decayRate = 16.0f)
  }

  fun playCraftSuccess() {
    val notes = listOf(523.25f, 659.25f, 783.99f, 1046.50f)
    notes.forEachIndexed { idx, f ->
      spawnVoice(Waveform.TRIANGLE, freqStart = f, freqEnd = f * 1.015f, durationMs = 120, gain = 0.18f, decayRate = 6.0f, delayMs = idx * 36)
    }
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2200f, freqEnd = 900f, durationMs = 42, gain = 0.12f, decayRate = 14.0f)
  }

  fun playHoopsLaunch() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 220f, freqEnd = 520f, durationMs = 74, gain = 0.15f, decayRate = 10.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 900f, freqEnd = 380f, durationMs = 42, gain = 0.09f, decayRate = 14.0f)
  }

  fun playHoopsSwish() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2600f, freqEnd = 1100f, durationMs = 110, gain = 0.17f, decayRate = 9.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 783.99f, freqEnd = 1046.50f, durationMs = 115, gain = 0.16f, decayRate = 7.0f, delayMs = 28)
    spawnVoice(Waveform.SINE, freqStart = 1318.51f, freqEnd = 1567.98f, durationMs = 120, gain = 0.13f, decayRate = 6.5f, delayMs = 66)
  }

  fun playHoopsRimClank() {
    spawnVoice(Waveform.SQUARE, freqStart = 410f, freqEnd = 185f, durationMs = 65, gain = 0.15f, decayRate = 14.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1600f, freqEnd = 420f, durationMs = 48, gain = 0.13f, decayRate = 15.0f)
  }

  fun playCoinDrop() {
    spawnVoice(Waveform.SINE, freqStart = 1860f, freqEnd = 2240f, durationMs = 42, gain = 0.12f, decayRate = 16.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 1240f, freqEnd = 980f, durationMs = 36, gain = 0.08f, decayRate = 18.0f)
  }

  fun playCoinCollect() {
    spawnVoice(Waveform.SINE, freqStart = 1318.5f, freqEnd = 1760f, durationMs = 62, gain = 0.14f, decayRate = 11.0f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 2093f, freqEnd = 2349f, durationMs = 74, gain = 0.11f, decayRate = 10.0f, delayMs = 24)
  }

  fun playCoinTowerTopple() {
    val notes = listOf(880f, 1174.66f, 1567.98f, 2093f, 2637f)
    notes.forEachIndexed { idx, f ->
      spawnVoice(Waveform.SINE, freqStart = f, freqEnd = f * 1.02f, durationMs = 110, gain = 0.16f, decayRate = 7.5f, delayMs = idx * 32)
    }
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2400f, freqEnd = 800f, durationMs = 95, gain = 0.13f, decayRate = 10.0f)
  }

  fun playMoleBonk() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 380f, freqEnd = 150f, durationMs = 58, gain = 0.19f, decayRate = 13.0f)
    spawnVoice(Waveform.SINE, freqStart = 760f, freqEnd = 1120f, durationMs = 52, gain = 0.14f, decayRate = 12.0f, delayMs = 18)
  }

  fun playHangmanCorrect() {
    spawnVoice(Waveform.TRIANGLE, freqStart = 587.33f, freqEnd = 880f, durationMs = 82, gain = 0.16f, decayRate = 7.5f)
    spawnVoice(Waveform.SINE, freqStart = 1174.66f, freqEnd = 1318.51f, durationMs = 90, gain = 0.12f, decayRate = 7.0f, delayMs = 34)
  }

  fun playHangmanMiss() {
    spawnVoice(Waveform.SQUARE, freqStart = 210f, freqEnd = 128f, durationMs = 115, gain = 0.16f, decayRate = 6.5f)
  }

  fun playWheelPegTick(speedRatio: Float = 0.5f) {
    val pitch = 680f + speedRatio.coerceIn(0f, 1f) * 380f
    spawnVoice(Waveform.TRIANGLE, freqStart = pitch, freqEnd = pitch * 0.62f, durationMs = 24, gain = 0.14f, decayRate = 19.0f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1850f, freqEnd = 800f, durationMs = 16, gain = 0.08f, decayRate = 22.0f)
  }

  fun playWheelLetterDing(count: Int = 1) {
    val notes = listOf(659.25f, 783.99f, 987.77f, 1174.66f, 1318.51f)
    val n = count.coerceIn(1, 4)
    for (i in 0 until n) {
      val f = notes[i % notes.size]
      spawnVoice(Waveform.SINE, freqStart = f, freqEnd = f * 1.01f, durationMs = 150, gain = 0.18f, decayRate = 4.8f, delayMs = i * 75)
      spawnVoice(Waveform.TRIANGLE, freqStart = f * 2f, freqEnd = f * 2f, durationMs = 95, gain = 0.07f, decayRate = 6.5f, delayMs = i * 75)
    }
  }

  fun playWheelBankrupt() {
    spawnVoice(Waveform.SQUARE, freqStart = 390f, freqEnd = 82f, durationMs = 420, gain = 0.24f, decayRate = 2.8f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 260f, freqEnd = 58f, durationMs = 380, gain = 0.18f, decayRate = 3.1f, delayMs = 40)
  }

  fun playAsteroidLaser(isP1: Boolean) {
    val startF = if (isP1) 1180f else 980f
    spawnVoice(Waveform.SQUARE, freqStart = startF, freqEnd = 240f, durationMs = 72, gain = 0.13f, decayRate = 8.5f)
  }

  fun playAsteroidSplit(sizeTier: Int) {
    val dur = when (sizeTier) {
      3 -> 165
      2 -> 125
      else -> 88
    }
    val fStart = when (sizeTier) {
      3 -> 280f
      2 -> 380f
      else -> 520f
    }
    spawnVoice(Waveform.NOISE_BURST, freqStart = fStart * 3f, freqEnd = 90f, durationMs = dur, gain = 0.19f, decayRate = 5.5f)
    spawnVoice(Waveform.TRIANGLE, freqStart = fStart, freqEnd = 62f, durationMs = dur, gain = 0.14f, decayRate = 6.2f)
  }

  fun playAsteroidShipCrash() {
    spawnVoice(Waveform.NOISE_BURST, freqStart = 720f, freqEnd = 65f, durationMs = 360, gain = 0.26f, decayRate = 3.4f)
    spawnVoice(Waveform.SQUARE, freqStart = 185f, freqEnd = 48f, durationMs = 320, gain = 0.20f, decayRate = 3.8f)
  }

  fun playBowRelease(power: Float = 0.8f) {
    val p = power.coerceIn(0.2f, 1f)
    spawnVoice(Waveform.TRIANGLE, freqStart = 210f + p * 110f, freqEnd = 115f, durationMs = 95, gain = 0.17f, decayRate = 9.5f)
    spawnVoice(Waveform.NOISE_BURST, freqStart = 1800f + p * 900f, freqEnd = 620f, durationMs = 68, gain = 0.09f, decayRate = 12.0f, delayMs = 10)
  }

  fun playBalloonPop(points: Int, combo: Int = 1) {
    val baseFreq =
      when {
        points >= 350 -> 1046.5f
        points >= 200 -> 880f
        points >= 100 -> 783.99f
        points >= 50 -> 659.25f
        points >= 25 -> 587.33f
        else -> 523.25f
      }
    spawnVoice(Waveform.NOISE_BURST, freqStart = 2400f, freqEnd = 480f, durationMs = 46, gain = 0.22f, decayRate = 16.0f)
    spawnVoice(Waveform.SINE, freqStart = baseFreq, freqEnd = baseFreq * (1.12f + (combo - 1) * 0.08f), durationMs = 95, gain = 0.16f, decayRate = 8.5f, delayMs = 12)
    if (combo >= 2 || points >= 200) {
      spawnVoice(Waveform.TRIANGLE, freqStart = baseFreq * 1.5f, freqEnd = baseFreq * 1.54f, durationMs = 110, gain = 0.12f, decayRate = 7.5f, delayMs = 42)
    }
  }
}
