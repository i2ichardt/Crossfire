package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.asteroids.AsteroidsEngine
import com.example.asteroids.AsteroidsEvent
import com.example.asteroids.AsteroidsSnapshot
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.AsteroidsPaletteId
import com.example.model.AsteroidsSettings
import com.example.model.AsteroidsStats
import com.example.model.AsteroidsVariant
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AsteroidsViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  private val sound = SoundEngine()
  private val haptics = HapticEngine(application)

  override fun onCleared() {
    sound.release()
    super.onCleared()
  }

  val settings: StateFlow<AsteroidsSettings> =
    repo.asteroidsSettingsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, AsteroidsSettings())

  val stats: StateFlow<AsteroidsStats> =
    repo.asteroidsStatsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, AsteroidsStats())

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private var recordedMatch = false

  private val engine =
    AsteroidsEngine(
      onEvent = { ev ->
        when (ev) {
          AsteroidsEvent.LASER_P1 -> sound.playAsteroidLaser(true)
          AsteroidsEvent.LASER_P2 -> sound.playAsteroidLaser(false)
          AsteroidsEvent.ROCK_SPLIT_LARGE -> {
            sound.playAsteroidSplit(3)
            haptics.tickBearingClack()
          }
          AsteroidsEvent.ROCK_SPLIT_MED -> {
            sound.playAsteroidSplit(2)
            haptics.tickBearingClack()
          }
          AsteroidsEvent.ROCK_SPLIT_SMALL -> {
            sound.playAsteroidSplit(1)
            haptics.tickShot()
          }
          AsteroidsEvent.UFO_DESTROYED -> {
            sound.playUfoBonus()
            haptics.paddleBounce(0.9f)
          }
          AsteroidsEvent.SHIP_CRASH -> {
            sound.playAsteroidShipCrash()
            haptics.heavyImpact()
          }
          AsteroidsEvent.EXTRA_LIFE -> {
            sound.playUpgradeDraftReady()
            haptics.goalCelebration()
          }
          AsteroidsEvent.WAVE_CLEAR -> {
            sound.playWaveUp()
          }
          AsteroidsEvent.MATCH_FINISHED -> {
            onMatchFinished()
          }
        }
      },
    )

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<AsteroidsSnapshot> = _snapshot.asStateFlow()

  fun updateSettings(newSettings: AsteroidsSettings) {
    sound.enabled = newSettings.soundEnabled
    haptics.enabled = newSettings.hapticsEnabled
    viewModelScope.launch { repo.saveAsteroidsSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: AsteroidsPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: AsteroidsVariant) {
    updateSettings(settings.value.copy(variant = variant))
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

  fun onStickChange(player: Int, dx: Float, dy: Float) {
    engine.setPlayerStick(player, dx, dy)
  }

  fun onFireChange(player: Int, firing: Boolean) {
    engine.setPlayerFire(player, firing)
  }

  private fun onMatchFinished() {
    if (recordedMatch) return
    recordedMatch = true
    val snap = engine.snapshot
    _snapshot.value = snap
    _screenState.value = MatchScreen.VICTORY
    val cfg = settings.value
    viewModelScope.launch {
      repo.recordAsteroidsResult(
        isCoop = cfg.variant == AsteroidsVariant.COOP_SURVIVAL,
        gameMode = cfg.gameMode,
        winnerIsP1 =
          when (snap.winnerPlayer) {
            1 -> true
            2 -> false
            else -> null
          },
        coopScore = snap.coopScore,
        waveReached = snap.wave,
        rocksDestroyed = snap.rocksDestroyed,
      )
    }
  }
}
