package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.RoadCourseId
import com.example.model.RoadRunnerPaletteId
import com.example.model.RoadRunnerSettings
import com.example.model.RoadRunnerStats
import com.example.roadrunner.RoadRunnerEngine
import com.example.roadrunner.RoadRunnerSnapshot
import com.example.roadrunner.RoadRunnerSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class RoadRunnerViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<RoadRunnerSettings> =
    repo.roadRunnerSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = RoadRunnerSettings(),
    )

  val stats: StateFlow<RoadRunnerStats> =
    repo.roadRunnerStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = RoadRunnerStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = RoadRunnerEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<RoadRunnerSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<RoadRunnerSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.roadRunnerSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: RoadRunnerSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveRoadRunnerSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: RoadRunnerPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveCourse(courseId: RoadCourseId) {
    val updated = settings.value.copy(courseId = courseId)
    updateSettings(updated)
    engine.resetMatch(updated)
    _snapshot.value = engine.snapshot
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveRoadRunnerSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(matchSettings: RoadRunnerSettings) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(matchSettings)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING) {
      _screenState.value = MatchScreen.PAUSED
    }
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    _screenState.value = MatchScreen.LOBBY
  }

  fun onP1Touch(holding: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    frameEvents.clear()
    engine.setPlayerTouch(isP1 = true, holding = holding, normX = normX, normY = normY, events = frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onP2Touch(holding: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.setPlayerTouch(isP1 = false, holding = holding, normX = normX, normY = normY, events = frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    val currentSettings = settings.value
    var matchEnded = false

    frameEvents.clear()
    while (accumulatorSec >= RoadRunnerEngine.FIXED_DT) {
      if (engine.step(RoadRunnerEngine.FIXED_DT, frameEvents)) {
        matchEnded = true
        break
      }
      accumulatorSec -= RoadRunnerEngine.FIXED_DT
    }

    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot

    if (matchEnded) {
      val snap = engine.snapshot
      val winnerIsP1 = snap.p1Score >= snap.p2Score
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordRoadRunnerResult(
          winnerIsP1 = winnerIsP1,
          gameMode = currentSettings.gameMode,
          bestSurvivalSec = snap.bestSurvivalSec.roundToInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<RoadRunnerSoundEvent>) {
    for (ev in events) {
      when (ev) {
        RoadRunnerSoundEvent.SpotLocked -> {
          soundEngine.playHoldLockBeep()
          hapticEngine.tickShot()
        }
        RoadRunnerSoundEvent.StartHorn -> {
          soundEngine.playCountdownTone(isGo = true)
          hapticEngine.tickShot()
        }
        RoadRunnerSoundEvent.PassedObstacle -> {
          soundEngine.playRoadPassObstacle()
        }
        RoadRunnerSoundEvent.Crashed -> {
          soundEngine.playRoadCrash()
          hapticEngine.heavyImpact()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
