package com.example.audio

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class HapticEngine(context: Context) {
  @Volatile var enabled: Boolean = true

  private val vibrator: Vibrator? =
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      }
    } catch (_: Throwable) {
      null
    }

  fun tickShot() {
    pulse(durationMs = 10L, amplitude = 65)
  }

  fun tickBearingClack() {
    pulse(durationMs = 7L, amplitude = 42)
  }

  fun paddleBounce(intensity: Float = 0.7f) {
    val amp = (60 + intensity.coerceIn(0f, 1f) * 140).toInt().coerceIn(20, 255)
    pulse(durationMs = 14L, amplitude = amp)
  }

  fun heavyImpact() {
    pulse(durationMs = 22L, amplitude = 150)
  }

  fun goalCelebration() {
    if (!enabled) return
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val pattern = longArrayOf(0L, 45L, 40L, 70L)
        val amps = intArrayOf(0, 210, 0, 255)
        v.vibrate(VibrationEffect.createWaveform(pattern, amps, -1))
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(75L)
      }
    } catch (_: Throwable) {}
  }

  private fun pulse(durationMs: Long, amplitude: Int) {
    if (!enabled) return
    val v = vibrator ?: return
    if (!v.hasVibrator()) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
      } else {
        @Suppress("DEPRECATION")
        v.vibrate(durationMs)
      }
    } catch (_: Throwable) {}
  }
}
