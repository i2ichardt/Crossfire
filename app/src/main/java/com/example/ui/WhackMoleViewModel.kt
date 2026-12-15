package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.WhackCoopGoal
import com.example.model.WhackMoleSettings
import com.example.model.WhackMoleStats
import com.example.model.WhackPaletteId
import com.example.model.WhackSpeedTier
import com.example.model.WhackTimerOption
import com.example.model.WhackVariant
import com.example.whack.WhackMoleEngine
import com.example.whack.WhackMoleSnapshot
import com.example.whack.WhackSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class WhackMoleViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<WhackMoleSettings> =
    repo.whackMoleSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = WhackMoleSettings(),
    )

  val stats: StateFlow<WhackMoleStats> =
    repo.whackMoleStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = WhackMoleStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = WhackMoleEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<WhackMoleSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<WhackSoundEvent>(10)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.whackMoleSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: WhackMoleSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveWhackMoleSettings(newSettings) }
  }

  fun updateLiveVariant(variant: WhackVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveSpeed(speed: WhackSpeedTier) {
    updateSettings(settings.value.copy(speedTier = speed))
  }

  fun updateLiveTimer(timer: WhackTimerOption) {
    val updated = settings.value.copy(timerOption = timer)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveCoopGoal(goal: WhackCoopGoal) {
    val updated = settings.value.copy(coopGoal = goal)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLivePalette(pal: WhackPaletteId) {
    updateSettings(settings.value.copy(paletteId = pal))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveWhackMoleSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: WhackMoleSettings) {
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

  fun onWhackCompetitive(isP1: Boolean, holeIndex: Int) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<WhackSoundEvent>()
    engine.whackCompetitive(isP1, holeIndex, ev)
    dispatchEvents(ev)
  }

  fun onWhackCoop(holeIndex: Int, isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<WhackSoundEvent>()
    engine.whackCoop(holeIndex, isP1, ev)
    dispatchEvents(ev)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= WhackMoleEngine.FIXED_DT) {
      if (engine.step(WhackMoleEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= WhackMoleEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val finished = snap.winnerIsP1 != null || snap.isTie || snap.coopVictory != null
    if (finished && _screenState.value == MatchScreen.PLAYING) {
      if (snap.coopVictory == true || snap.winnerIsP1 != null) {
        soundEngine.playGoalFanfare(byP1 = snap.winnerIsP1 ?: true)
        hapticEngine.goalCelebration()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        val whacks = if (snap.isCoop) snap.coopP1Hits + snap.coopP2Hits else snap.p1.whacks + snap.p2.whacks
        val best = if (snap.isCoop) snap.coopScore else max(snap.p1.score, snap.p2.score)
        repo.recordWhackMoleResult(
          isCoop = snap.isCoop,
          coopVictory = snap.coopVictory == true,
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = best,
          whacksInMatch = whacks,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<WhackSoundEvent>) {
    for (ev in events) {
      when (ev) {
        WhackSoundEvent.HIT_NORMAL -> {
          soundEngine.playMoleBonk()
          hapticEngine.paddleBounce(0.45f)
        }
        WhackSoundEvent.HIT_GOLDEN -> {
          soundEngine.playSkeeballScore(100)
          hapticEngine.heavyImpact()
        }
        WhackSoundEvent.HIT_ARMOR_CRACK -> {
          soundEngine.playHoopsRimClank()
          hapticEngine.paddleBounce(0.4f)
        }
        WhackSoundEvent.HIT_BOSS_KO -> {
          soundEngine.playCraftSuccess()
          hapticEngine.goalCelebration()
        }
        WhackSoundEvent.HIT_BOMB -> {
          soundEngine.playRopeTrip()
          hapticEngine.heavyImpact()
        }
        WhackSoundEvent.MISS_THUD -> {
          soundEngine.playChessMove()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
