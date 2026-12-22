package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.MatchScreen
import com.example.model.PongMode
import com.example.model.PongPaletteId
import com.example.model.PongSettings
import com.example.model.PongStats
import com.example.pong.PongEngine
import com.example.pong.PongSnapshot
import com.example.pong.PongSoundEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PongViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<PongSettings> =
    repo.pongSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = PongSettings(),
    )

  val stats: StateFlow<PongStats> =
    repo.pongStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = PongStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _countdownText = MutableStateFlow("3")
  val countdownText: StateFlow<String> = _countdownText.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = PongEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<PongSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<PongSoundEvent>(12)
  private var accumulatorSec = 0f
  private var countdownJob: Job? = null

  init {
    viewModelScope.launch {
      repo.pongSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: PongSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.savePongSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: PongPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: PongMode) {
    val updated = settings.value.copy(mode = mode)
    updateSettings(updated)
    startMatchWithCountdown(updated)
  }

  fun restartMatch() {
    startMatchWithCountdown(settings.value)
  }

  private fun startMatchWithCountdown(matchSettings: PongSettings) {
    countdownJob?.cancel()
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(matchSettings)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.COUNTDOWN
    countdownJob =
      viewModelScope.launch {
        val steps = listOf("3", "2", "1", "PLAY!")
        for ((idx, label) in steps.withIndex()) {
          _countdownText.value = label
          val isGo = idx == steps.lastIndex
          soundEngine.playCountdownTone(isGo = isGo)
          if (isGo) hapticEngine.paddleBounce(0.9f) else hapticEngine.tickBearingClack()
          delay(if (isGo) 420L else 560L)
        }
        _screenState.value = MatchScreen.PLAYING
      }
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING || _screenState.value == MatchScreen.COUNTDOWN) {
      countdownJob?.cancel()
      _screenState.value = MatchScreen.PAUSED
    }
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    countdownJob?.cancel()
    _screenState.value = MatchScreen.LOBBY
  }

  fun setPaddleTarget(isP1: Boolean, normX: Float) {
    if (_screenState.value != MatchScreen.PLAYING && _screenState.value != MatchScreen.COUNTDOWN) return
    engine.setPaddleTarget(isP1, normX)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    var finished = false
    while (accumulatorSec >= PongEngine.FIXED_DT) {
      if (engine.step(PongEngine.FIXED_DT, frameEvents)) {
        finished = true
        break
      }
      accumulatorSec -= PongEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap

    if (finished && snap.winnerIsP1 != null) {
      val s = settings.value
      val p1Won = snap.winnerIsP1
      soundEngine.playGoalFanfare(byP1 = p1Won)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordPongResult(
          mode = s.mode,
          winnerIsP1 = p1Won,
          p1Score = snap.p1Score,
          p2Score = snap.p2Score,
          soloPoints = snap.soloPoints,
          bestRally = snap.bestRallyInMatch,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<PongSoundEvent>) {
    for (ev in events) {
      when (ev) {
        is PongSoundEvent.PaddleHit -> {
          soundEngine.playPuckClang(isStar = ev.isP1, intensity = ev.intensity)
          hapticEngine.paddleBounce(ev.intensity)
        }
        is PongSoundEvent.WallBounce -> {
          soundEngine.playBearingClack(ev.intensity)
        }
        is PongSoundEvent.PointScored -> {
          soundEngine.playGoalFanfare(byP1 = ev.byP1)
          hapticEngine.heavyImpact()
        }
        PongSoundEvent.PowerUpPickup -> {
          soundEngine.playCoinPickup()
          hapticEngine.tickShot()
        }
        PongSoundEvent.ShieldBlock -> {
          soundEngine.playBumperKick(0.95f)
          hapticEngine.heavyImpact()
        }
        PongSoundEvent.BonusTargetHit -> {
          soundEngine.playWaveUp()
          hapticEngine.paddleBounce(0.9f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    countdownJob?.cancel()
    soundEngine.release()
  }
}
