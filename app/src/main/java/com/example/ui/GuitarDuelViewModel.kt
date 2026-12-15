package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.guitarduel.GuitarDuelEngine
import com.example.guitarduel.GuitarDuelSnapshot
import com.example.guitarduel.GuitarSoundEvent
import com.example.model.GameMode
import com.example.model.GuitarChartDifficulty
import com.example.model.GuitarDuelPaletteId
import com.example.model.GuitarDuelSettings
import com.example.model.GuitarDuelStats
import com.example.model.GuitarTrackId
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuitarDuelViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<GuitarDuelSettings> =
    repo.guitarDuelSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = GuitarDuelSettings(),
    )

  val stats: StateFlow<GuitarDuelStats> =
    repo.guitarDuelStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = GuitarDuelStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = GuitarDuelEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<GuitarDuelSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<GuitarSoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.guitarDuelSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: GuitarDuelSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveGuitarDuelSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: GuitarDuelPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveTrack(trackId: GuitarTrackId) {
    val updated = settings.value.copy(trackId = trackId)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveDifficulty(difficulty: GuitarChartDifficulty) {
    val updated = settings.value.copy(chartDifficulty = difficulty)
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
    viewModelScope.launch { repo.saveGuitarDuelSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: GuitarDuelSettings) {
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

  fun onLaneInput(isP1: Boolean, lane: Int, pressed: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = ArrayList<GuitarSoundEvent>(4)
    engine.setLanePressed(isP1, lane, pressed, ev)
    dispatchEvents(ev)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= GuitarDuelEngine.FIXED_DT) {
      if (engine.step(GuitarDuelEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= GuitarDuelEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winnerIsP1 = snap.winnerIsP1
    if (winnerIsP1 != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winnerIsP1)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        val topScore = maxOf(snap.p1.score, snap.p2.score)
        val topStreak = maxOf(snap.p1.bestStreak, snap.p2.bestStreak)
        repo.recordGuitarDuelResult(
          winnerIsP1 = winnerIsP1,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = topScore,
          bestStreakInMatch = topStreak,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<GuitarSoundEvent>) {
    for (ev in events) {
      when (ev) {
        is GuitarSoundEvent.HitNote -> {
          soundEngine.playGuitarNote(ev.freqHz, ev.sustain)
          hapticEngine.tickShot()
        }
        GuitarSoundEvent.MissNote -> soundEngine.playGuitarMiss()
        GuitarSoundEvent.SongFinish -> soundEngine.playCheckeredFlag()
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
