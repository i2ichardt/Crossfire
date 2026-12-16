package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.balloonarchery.BalloonArcheryEngine
import com.example.balloonarchery.BalloonArcherySnapshot
import com.example.balloonarchery.BalloonEvent
import com.example.data.PreferencesRepository
import com.example.model.BalloonArcherySettings
import com.example.model.BalloonArcheryStats
import com.example.model.BalloonMultiplayerMode
import com.example.model.BalloonPaletteId
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BalloonArcheryViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  private val sound = SoundEngine()
  private val haptics = HapticEngine(application)

  override fun onCleared() {
    sound.release()
    super.onCleared()
  }

  val settings: StateFlow<BalloonArcherySettings> =
    repo.balloonArcherySettingsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, BalloonArcherySettings())

  val stats: StateFlow<BalloonArcheryStats> =
    repo.balloonArcheryStatsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, BalloonArcheryStats())

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private var recordedMatch = false

  private val engine =
    BalloonArcheryEngine(
      onEvent = { ev, value, combo ->
        when (ev) {
          BalloonEvent.BOW_RELEASE_P1, BalloonEvent.BOW_RELEASE_P2 -> {
            sound.playBowRelease(value / 100f)
            haptics.tickShot()
          }
          BalloonEvent.BALLOON_POP -> {
            sound.playBalloonPop(value, 1)
            haptics.tickBearingClack()
          }
          BalloonEvent.MULTI_POP_COMBO -> {
            sound.playBalloonPop(value, combo)
            haptics.paddleBounce(0.85f)
          }
          BalloonEvent.STAR_BALLOON_POP -> {
            sound.playBalloonPop(350, 3)
            haptics.goalCelebration()
          }
          BalloonEvent.TURN_HANDOFF -> {
            sound.playWaveUp()
            haptics.paddleBounce(0.75f)
          }
          BalloonEvent.MATCH_FINISHED -> {
            sound.playGoalFanfare(byP1 = true)
            haptics.goalCelebration()
            onMatchFinished()
          }
        }
      },
    )

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<BalloonArcherySnapshot> = _snapshot.asStateFlow()

  fun updateSettings(newSettings: BalloonArcherySettings) {
    sound.enabled = newSettings.soundEnabled
    haptics.enabled = newSettings.hapticsEnabled
    viewModelScope.launch { repo.saveBalloonArcherySettings(newSettings) }
  }

  fun updateLivePalette(paletteId: BalloonPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveMultiplayerMode(mode: BalloonMultiplayerMode) {
    updateSettings(settings.value.copy(multiplayerMode = mode))
    launchMatch()
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch() {
    val cfg = settings.value
    sound.enabled = cfg.soundEnabled
    haptics.enabled = cfg.hapticsEnabled
    recordedMatch = false
    engine.startMatch(cfg)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
  }

  fun restartMatch() {
    launchMatch()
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

  fun stepFrame(dt: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.step(dt)
    _snapshot.value = engine.snapshot
  }

  fun onBowAim(playerIndex: Int, angleRad: Float, drawPower: Float, drawing: Boolean) {
    engine.updateBowAim(playerIndex, angleRad, drawPower, drawing)
    _snapshot.value = engine.snapshot
  }

  fun onBowRelease(playerIndex: Int, angleRad: Float, power: Float) {
    engine.releaseArrow(playerIndex, angleRad, power)
    _snapshot.value = engine.snapshot
  }

  fun onStartSecondTurn() {
    engine.startSecondPlayerTurn()
    _snapshot.value = engine.snapshot
  }

  fun onSkipCpuTurn() {
    engine.fastForwardCpuTurn()
    _snapshot.value = engine.snapshot
  }

  private fun onMatchFinished() {
    if (recordedMatch) return
    recordedMatch = true
    val snap = engine.snapshot
    _snapshot.value = snap
    _screenState.value = MatchScreen.VICTORY
    val cfg = settings.value
    viewModelScope.launch {
      repo.recordBalloonArcheryResult(
        multiplayerMode = cfg.multiplayerMode,
        playerSetup = cfg.playerSetup,
        p1Score = snap.p1.score,
        p2Score = snap.p2.score,
        winnerPlayer = snap.winnerPlayer,
        totalPoppedInMatch = snap.p1.poppedCount + snap.p2.poppedCount,
        bestMultiPopInMatch = maxOf(snap.p1.bestMultiPop, snap.p2.bestMultiPop),
      )
    }
  }
}
