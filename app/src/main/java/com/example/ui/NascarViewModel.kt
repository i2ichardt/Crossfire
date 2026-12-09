package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.NascarPaletteId
import com.example.model.NascarSettings
import com.example.model.NascarStats
import com.example.model.NascarTrackId
import com.example.nascar.CarState
import com.example.nascar.NascarEngine
import com.example.nascar.NascarSnapshot
import com.example.nascar.NascarSoundEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NascarViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<NascarSettings> =
    repo.nascarSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = NascarSettings(),
    )

  val stats: StateFlow<NascarStats> =
    repo.nascarStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = NascarStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _countdownText = MutableStateFlow("3")
  val countdownText: StateFlow<String> = _countdownText.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val nascarEngine = NascarEngine()

  private val _snapshot = MutableStateFlow(nascarEngine.snapshot())
  val snapshot: StateFlow<NascarSnapshot> = _snapshot.asStateFlow()

  private var countdownJob: Job? = null
  private val frameEvents = ArrayList<NascarSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.nascarSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        nascarEngine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: NascarSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    nascarEngine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveNascarSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: NascarPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveTrack(trackId: NascarTrackId) {
    val updated = settings.value.copy(trackId = trackId)
    updateSettings(updated)
    _snapshot.value = nascarEngine.snapshot()
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchRace(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveNascarSettings(updated) }
    startNewRace(updated)
  }

  fun restartRace() {
    startNewRace(settings.value)
  }

  private fun startNewRace(raceSettings: NascarSettings) {
    countdownJob?.cancel()
    accumulatorSec = 0f
    soundEngine.start()
    nascarEngine.resetRace(raceSettings)
    _snapshot.value = nascarEngine.snapshot()
    _screenState.value = MatchScreen.COUNTDOWN

    countdownJob =
      viewModelScope.launch {
        val steps = listOf("3", "2", "1", "GREEN!")
        for (step in steps) {
          _countdownText.value = step
          soundEngine.playCountdownTone(isGo = step == "GREEN!")
          delay(if (step == "GREEN!") 450L else 650L)
          if (_screenState.value != MatchScreen.COUNTDOWN) return@launch
        }
        _screenState.value = MatchScreen.PLAYING
      }
  }

  fun pauseRace() {
    if (_screenState.value == MatchScreen.PLAYING || _screenState.value == MatchScreen.COUNTDOWN) {
      countdownJob?.cancel()
      clearInputs()
      _screenState.value = MatchScreen.PAUSED
    }
  }

  fun resumeRace() {
    if (_screenState.value == MatchScreen.PAUSED) {
      _screenState.value = MatchScreen.PLAYING
    }
  }

  fun returnToLobby() {
    countdownJob?.cancel()
    clearInputs()
    _screenState.value = MatchScreen.LOBBY
  }

  private fun clearInputs() {
    nascarEngine.setPlayerSteer(isP1 = true, steer = 0f)
    nascarEngine.setPlayerThrottle(isP1 = true, held = false)
    nascarEngine.setPlayerBrake(isP1 = true, held = false)
    nascarEngine.setPlayerSteer(isP1 = false, steer = 0f)
    nascarEngine.setPlayerThrottle(isP1 = false, held = false)
    nascarEngine.setPlayerBrake(isP1 = false, held = false)
  }

  fun onP1Steer(steer: Float) = nascarEngine.setPlayerSteer(isP1 = true, steer = steer)
  fun onP1ThrottleDown() = nascarEngine.setPlayerThrottle(isP1 = true, held = true)
  fun onP1ThrottleUp() = nascarEngine.setPlayerThrottle(isP1 = true, held = false)
  fun onP1BrakeDown() = nascarEngine.setPlayerBrake(isP1 = true, held = true)
  fun onP1BrakeUp() = nascarEngine.setPlayerBrake(isP1 = true, held = false)
  fun onP1ToggleFuelMix() = nascarEngine.toggleFuelMix(isP1 = true)

  fun onP2Steer(steer: Float) {
    if (settings.value.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      // Top deck is rotated 180°: right on screen for P2 is left locally, so invert steer?
      // Wait: P2 faces down-screen from top deck. Pulling slider to P2's "left" (left-hand) means toward +X on screen,
      // Wait: P2's left thumb is on the right edge of screen (+X) because rotated 180deg!
      // Inside rotated box, P2 dragging toward their LEFT side produces negative local X (-1),
      // so -1 directly maps to steering toward the inside apron (left relative to car)! No negation needed!
      nascarEngine.setPlayerSteer(isP1 = false, steer = steer)
    }
  }

  fun onP2ThrottleDown() {
    if (settings.value.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      nascarEngine.setPlayerThrottle(isP1 = false, held = true)
    }
  }

  fun onP2ThrottleUp() = nascarEngine.setPlayerThrottle(isP1 = false, held = false)

  fun onP2BrakeDown() {
    if (settings.value.gameMode == GameMode.TWO_PLAYER_LOCAL) {
      nascarEngine.setPlayerBrake(isP1 = false, held = true)
    }
  }

  fun onP2BrakeUp() = nascarEngine.setPlayerBrake(isP1 = false, held = false)
  fun onP2ToggleFuelMix() = nascarEngine.toggleFuelMix(isP1 = false)

  fun standings(): List<CarState> = nascarEngine.standings()

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clampedDelta = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clampedDelta
    val currentSettings = settings.value
    var raceEnded = false

    frameEvents.clear()
    while (accumulatorSec >= NascarEngine.FIXED_DT) {
      if (nascarEngine.step(frameEvents)) {
        raceEnded = true
      }
      accumulatorSec -= NascarEngine.FIXED_DT
    }

    dispatchEvents(frameEvents)
    _snapshot.value = nascarEngine.snapshot()

    if (raceEnded) {
      clearInputs()
      _screenState.value = MatchScreen.VICTORY
      val m = nascarEngine.metrics
      val humanPits = m.p1PitStops + if (currentSettings.gameMode == GameMode.TWO_PLAYER_LOCAL) m.p2PitStops else 0
      viewModelScope.launch {
        repo.recordNascarResult(
          winnerId = m.winnerId,
          gameMode = currentSettings.gameMode,
          totalPitStops = humanPits,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<NascarSoundEvent>) {
    for (ev in events) {
      when (ev) {
        is NascarSoundEvent.LapComplete -> {
          soundEngine.playLapComplete(ev.isFinalLap)
          hapticEngine.tickShot()
        }
        NascarSoundEvent.PitRefuelTick -> {
          soundEngine.playPitRefuelTick()
        }
        NascarSoundEvent.LowFuelBeep -> {
          soundEngine.playLowFuelBeep()
          hapticEngine.heavyImpact()
        }
        NascarSoundEvent.WallScrape -> {
          soundEngine.playWallScrape()
          hapticEngine.heavyImpact()
        }
        NascarSoundEvent.CheckeredFlag -> {
          soundEngine.playCheckeredFlag()
          hapticEngine.goalCelebration()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
