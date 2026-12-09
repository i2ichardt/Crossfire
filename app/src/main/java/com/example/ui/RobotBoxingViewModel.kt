package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.RobotBoxingPaletteId
import com.example.model.RobotBoxingSettings
import com.example.model.RobotBoxingStats
import com.example.model.RobotRingVariant
import com.example.robotboxing.PunchHand
import com.example.robotboxing.RobotBoxingEngine
import com.example.robotboxing.RobotBoxingSnapshot
import com.example.robotboxing.RobotSoundEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RobotBoxingViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<RobotBoxingSettings> =
    repo.robotBoxingSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = RobotBoxingSettings(),
    )

  val stats: StateFlow<RobotBoxingStats> =
    repo.robotBoxingStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = RobotBoxingStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _countdownText = MutableStateFlow("3")
  val countdownText: StateFlow<String> = _countdownText.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = RobotBoxingEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<RobotBoxingSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<RobotSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.robotBoxingSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: RobotBoxingSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveRobotBoxingSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: RobotBoxingPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: RobotRingVariant) {
    val updated = settings.value.copy(variant = variant)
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
    viewModelScope.launch { repo.saveRobotBoxingSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(matchSettings: RobotBoxingSettings) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(matchSettings)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.COUNTDOWN
    viewModelScope.launch {
      val steps = listOf("3", "2", "1", "BELL!")
      for (label in steps) {
        if (_screenState.value != MatchScreen.COUNTDOWN) return@launch
        _countdownText.value = label
        soundEngine.playCountdownTone(isGo = label == "BELL!")
        hapticEngine.tickShot()
        delay(if (label == "BELL!") 380L else 540L)
      }
      if (_screenState.value == MatchScreen.COUNTDOWN) {
        _screenState.value = MatchScreen.PLAYING
      }
    }
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING || _screenState.value == MatchScreen.COUNTDOWN) {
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

  fun onP1Move(dir: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setMove(isP1 = true, dir = dir)
  }

  fun onP1Guard(held: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setGuard(isP1 = true, held = held)
  }

  fun onP1Punch(hand: PunchHand) {
    if (_screenState.value != MatchScreen.PLAYING) return
    frameEvents.clear()
    engine.throwPunch(isP1 = true, hand = hand, events = frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onP2Move(dir: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.setMove(isP1 = false, dir = dir)
  }

  fun onP2Guard(held: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.setGuard(isP1 = false, held = held)
  }

  fun onP2Punch(hand: PunchHand) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.throwPunch(isP1 = false, hand = hand, events = frameEvents)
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
    while (accumulatorSec >= RobotBoxingEngine.FIXED_DT) {
      if (engine.step(RobotBoxingEngine.FIXED_DT, frameEvents)) {
        matchEnded = true
        break
      }
      accumulatorSec -= RobotBoxingEngine.FIXED_DT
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
        repo.recordRobotBoxingResult(
          winnerIsP1 = winnerIsP1,
          gameMode = currentSettings.gameMode,
          knockoutsInMatch = snap.p1Score + snap.p2Score,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<RobotSoundEvent>) {
    for (ev in events) {
      when (ev) {
        RobotSoundEvent.PunchWhoosh -> {
          soundEngine.playRobotPunchWhoosh()
          hapticEngine.tickShot()
        }
        RobotSoundEvent.BlockClang -> {
          soundEngine.playRobotBlockClang()
          hapticEngine.tickBearingClack()
        }
        is RobotSoundEvent.ChinHit -> {
          soundEngine.playRobotChinHit(heavy = ev.heavy)
          hapticEngine.heavyImpact()
        }
        RobotSoundEvent.HeadPop -> {
          soundEngine.playRobotHeadPop()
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
