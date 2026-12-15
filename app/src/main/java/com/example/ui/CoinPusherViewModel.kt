package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.coinpusher.CoinPusherEngine
import com.example.coinpusher.CoinPusherSnapshot
import com.example.coinpusher.PusherSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.CoinPusherCardGoal
import com.example.model.CoinPusherDuration
import com.example.model.CoinPusherPaletteId
import com.example.model.CoinPusherSettings
import com.example.model.CoinPusherStats
import com.example.model.CoinPusherVariant
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class CoinPusherViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<CoinPusherSettings> =
    repo.coinPusherSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CoinPusherSettings(),
    )

  val stats: StateFlow<CoinPusherStats> =
    repo.coinPusherStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = CoinPusherStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = CoinPusherEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<CoinPusherSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<PusherSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.coinPusherSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: CoinPusherSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveCoinPusherSettings(newSettings) }
  }

  fun updateLiveVariant(variant: CoinPusherVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveDuration(duration: CoinPusherDuration) {
    val updated = settings.value.copy(duration = duration)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveCardGoal(goal: CoinPusherCardGoal) {
    val updated = settings.value.copy(cardGoal = goal)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLivePalette(pal: CoinPusherPaletteId) {
    updateSettings(settings.value.copy(paletteId = pal))
  }

  fun openHowToPlay() { _showHowToPlay.value = true }
  fun closeHowToPlay() { _showHowToPlay.value = false }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveCoinPusherSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: CoinPusherSettings) {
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

  fun onDropCoin(isP1: Boolean, normX: Float, useMega: Boolean = false) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val ev = mutableListOf<PusherSoundEvent>()
    if (engine.dropCoin(isP1, normX, useMega, ev)) {
      dispatchEvents(ev)
    }
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= CoinPusherEngine.FIXED_DT) {
      if (engine.step(CoinPusherEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= CoinPusherEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap
    val finished = snap.winnerIsP1 != null || snap.isTie
    if (finished && _screenState.value == MatchScreen.PLAYING) {
      if (snap.winnerIsP1 != null) {
        soundEngine.playGoalFanfare(byP1 = snap.winnerIsP1)
        hapticEngine.goalCelebration()
      }
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordCoinPusherResult(
          winnerIsP1 = snap.winnerIsP1,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = max(snap.p1.score, snap.p2.score),
          towersInMatch = snap.p1.towersToppled + snap.p2.towersToppled,
          setsInMatch = snap.p1.completedSets + snap.p2.completedSets,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<PusherSoundEvent>) {
    // Limit per-frame duplicate clinks so cascades sound crisp and lush
    var coinDropPlayed = false
    var coinCollectPlayed = false
    for (ev in events) {
      when (ev) {
        PusherSoundEvent.COIN_DROP -> {
          if (!coinDropPlayed) {
            coinDropPlayed = true
            soundEngine.playCoinDrop()
            hapticEngine.tickBearingClack()
          }
        }
        PusherSoundEvent.COIN_COLLECT -> {
          if (!coinCollectPlayed) {
            coinCollectPlayed = true
            soundEngine.playCoinCollect()
          }
        }
        PusherSoundEvent.BONUS_COLLECT -> {
          soundEngine.playSkeeballScore(40)
          hapticEngine.paddleBounce(0.45f)
        }
        PusherSoundEvent.TOWER_TOPPLE -> {
          soundEngine.playCoinTowerTopple()
          hapticEngine.heavyImpact()
        }
        PusherSoundEvent.CARD_COLLECT -> {
          soundEngine.playCraftSuccess()
          hapticEngine.heavyImpact()
        }
        PusherSoundEvent.BONUS_GATE_HIT -> {
          soundEngine.playGateGood()
          hapticEngine.paddleBounce(0.35f)
        }
        PusherSoundEvent.COIN_SHOWER -> {
          soundEngine.playSkeeballScore(100)
          hapticEngine.paddleBounce(0.6f)
        }
        PusherSoundEvent.GUARD_WALLS_UP -> {
          soundEngine.playGateGood()
          hapticEngine.paddleBounce(0.4f)
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
