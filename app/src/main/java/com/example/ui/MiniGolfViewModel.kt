package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.minigolf.GolfSoundEvent
import com.example.minigolf.MiniGolfEngine
import com.example.minigolf.MiniGolfSnapshot
import com.example.model.GameMode
import com.example.model.GolfTurnMode
import com.example.model.MatchScreen
import com.example.model.MiniGolfCoursePack
import com.example.model.MiniGolfPaletteId
import com.example.model.MiniGolfScoringRule
import com.example.model.MiniGolfSettings
import com.example.model.MiniGolfStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MiniGolfViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<MiniGolfSettings> =
    repo.miniGolfSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MiniGolfSettings(),
    )

  val stats: StateFlow<MiniGolfStats> =
    repo.miniGolfStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = MiniGolfStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = MiniGolfEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<MiniGolfSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<GolfSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.miniGolfSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: MiniGolfSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveMiniGolfSettings(newSettings) }
  }

  fun updateLiveTurnMode(turnMode: GolfTurnMode) {
    updateSettings(settings.value.copy(turnMode = turnMode))
  }

  fun updateLivePalette(paletteId: MiniGolfPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveCoursePack(pack: MiniGolfCoursePack) {
    val updated = settings.value.copy(coursePack = pack)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveScoringRule(rule: MiniGolfScoringRule) {
    val updated = settings.value.copy(scoringRule = rule)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveMiniGolfSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: MiniGolfSettings) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(s)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
  }

  fun pauseMatch() {
    if (_screenState.value == MatchScreen.PLAYING) _screenState.value = MatchScreen.PAUSED
  }

  fun resumeMatch() {
    if (_screenState.value == MatchScreen.PAUSED) _screenState.value = MatchScreen.PLAYING
  }

  fun returnToLobby() {
    _screenState.value = MatchScreen.LOBBY
  }

  fun onPuttBall(dirX: Float, dirY: Float, power01: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<GolfSoundEvent>()
    engine.puttActiveBall(dirX, dirY, power01, ev)
    dispatchEvents(ev)
    checkMatchEnd()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= MiniGolfEngine.FIXED_DT) {
      if (engine.step(MiniGolfEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= MiniGolfEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkMatchEnd()
  }

  private fun checkMatchEnd() {
    val snap = engine.snapshot
    _snapshot.value = snap
    if ((snap.winnerIsP1 != null || snap.matchEndedTie) && _screenState.value == MatchScreen.PLAYING) {
      if (snap.winnerIsP1 != null) {
        soundEngine.playGoalFanfare(byP1 = snap.winnerIsP1)
        hapticEngine.goalCelebration()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordMiniGolfResult(
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          holesInOneInMatch = snap.holesInOneCount,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<GolfSoundEvent>) {
    for (ev in events) {
      when (ev) {
        GolfSoundEvent.PUTT -> {
          soundEngine.playGolfPutt()
          hapticEngine.tickBearingClack()
        }
        GolfSoundEvent.BANK_HIT -> {
          soundEngine.playGolfBank()
          hapticEngine.paddleBounce(0.35f)
        }
        GolfSoundEvent.CUP_DROP -> {
          soundEngine.playGolfCupDrop()
          hapticEngine.paddleBounce(0.95f)
        }
        GolfSoundEvent.HOLE_IN_ONE -> {
          soundEngine.playGoalFanfare(byP1 = true)
          hapticEngine.goalCelebration()
        }
        GolfSoundEvent.WATER_SPLASH -> {
          soundEngine.playGolfSplash()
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
