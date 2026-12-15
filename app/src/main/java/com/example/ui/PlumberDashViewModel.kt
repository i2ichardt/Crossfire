package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.PlumberArtStyle
import com.example.model.PlumberDashPaletteId
import com.example.model.PlumberDashSettings
import com.example.model.PlumberDashStats
import com.example.model.PlumberWorldVariant
import com.example.plumberdash.PlumberDashEngine
import com.example.plumberdash.PlumberDashSnapshot
import com.example.plumberdash.PlumberDashSoundEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlumberDashViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<PlumberDashSettings> =
    repo.plumberDashSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = PlumberDashSettings(),
    )

  val stats: StateFlow<PlumberDashStats> =
    repo.plumberDashStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = PlumberDashStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = PlumberDashEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<PlumberDashSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<PlumberDashSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.plumberDashSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: PlumberDashSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.savePlumberDashSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: PlumberDashPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: PlumberWorldVariant) {
    updateSettings(settings.value.copy(variant = variant))
  }

  fun updateLiveArtStyle(artStyle: PlumberArtStyle) {
    com.example.ui.hub.HubPreferences.updateSpriteArtStyle(
      when (artStyle) {
        PlumberArtStyle.VECTOR_CLASSIC -> com.example.ui.retro.SpriteArtStyle.VECTOR_CLASSIC
        PlumberArtStyle.PIXEL_8BIT -> com.example.ui.retro.SpriteArtStyle.PIXEL_8BIT
        PlumberArtStyle.PIXEL_16BIT -> com.example.ui.retro.SpriteArtStyle.PIXEL_16BIT
      }
    )
    updateSettings(settings.value.copy(artStyle = artStyle))
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.savePlumberDashSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: PlumberDashSettings) {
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

  fun onJumpDown(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.onJumpDown(isP1, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onJumpUp(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    engine.onJumpUp(isP1)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= PlumberDashEngine.FIXED_DT) {
      if (engine.step(PlumberDashEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= PlumberDashEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordPlumberDashResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          levelsClearedInMatch = snap.p1Lane.levelsCleared + snap.p2Lane.levelsCleared,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<PlumberDashSoundEvent>) {
    for (ev in events) {
      when (ev) {
        PlumberDashSoundEvent.JUMP -> {
          soundEngine.playMarioJump(isSpin = false)
          hapticEngine.tickShot()
        }
        PlumberDashSoundEvent.SPIN_JUMP -> {
          soundEngine.playMarioJump(isSpin = true)
          hapticEngine.tickBearingClack()
        }
        PlumberDashSoundEvent.COIN -> soundEngine.playCoinPickup()
        PlumberDashSoundEvent.BLOCK_BUMP -> {
          soundEngine.playBlockBump()
          hapticEngine.tickBearingClack()
        }
        PlumberDashSoundEvent.STOMP -> {
          soundEngine.playEnemyStomp()
          hapticEngine.tickShot()
        }
        PlumberDashSoundEvent.STUMBLE -> {
          soundEngine.playPlayerStumble()
          hapticEngine.heavyImpact()
        }
        PlumberDashSoundEvent.LEVEL_CLEAR -> {
          soundEngine.playFlagpoleClear()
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
