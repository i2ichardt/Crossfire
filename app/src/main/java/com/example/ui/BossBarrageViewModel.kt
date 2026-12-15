package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.bossbarrage.BossBarrageEngine
import com.example.bossbarrage.BossBarrageSnapshot
import com.example.bossbarrage.BossSoundEvent
import com.example.data.PreferencesRepository
import com.example.model.BossArenaVariant
import com.example.model.BossBarragePaletteId
import com.example.model.BossBarrageSettings
import com.example.model.BossBarrageStats
import com.example.model.BossFightSpeed
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BossBarrageViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<BossBarrageSettings> =
    repo.bossBarrageSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BossBarrageSettings(),
    )

  val stats: StateFlow<BossBarrageStats> =
    repo.bossBarrageStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = BossBarrageStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  val engine = BossBarrageEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<BossBarrageSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<BossSoundEvent>(12)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.bossBarrageSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: BossBarrageSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveBossBarrageSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: BossBarragePaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveSpeed(speedTier: BossFightSpeed) {
    updateSettings(settings.value.copy(speedTier = speedTier))
  }

  fun updateLiveVariant(variant: BossArenaVariant) {
    val updated = settings.value.copy(variant = variant)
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
    viewModelScope.launch { repo.saveBossBarrageSettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: BossBarrageSettings) {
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

  fun onMoveInput(isP1: Boolean, moveAxis: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setPlayerMoveInput(isP1, moveAxis)
  }

  fun onDirectTargetX(isP1: Boolean, targetX: Float?) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.setPlayerDirectTargetX(isP1, targetX)
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= BossBarrageEngine.FIXED_DT) {
      if (engine.step(BossBarrageEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= BossBarrageEngine.FIXED_DT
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
        repo.recordBossBarrageResult(
          winnerIsP1 = winnerIsP1,
          gameMode = settings.value.gameMode,
          survivalSec = snap.elapsedSec.toInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<BossSoundEvent>) {
    var volleyPlayed = false
    var grazePlayed = false
    for (ev in events) {
      when (ev) {
        BossSoundEvent.BOSS_VOLLEY -> if (!volleyPlayed) {
          volleyPlayed = true
          soundEngine.playGalleryShot()
        }
        BossSoundEvent.LASER_CHARGE -> soundEngine.playDerbyBetLock()
        BossSoundEvent.LASER_FIRE -> {
          soundEngine.playLaserGoal()
          hapticEngine.tickShot()
        }
        BossSoundEvent.WALL_BOUNCE -> soundEngine.playGolfBank()
        BossSoundEvent.PLAYER_GRAZE -> if (!grazePlayed) {
          grazePlayed = true
          soundEngine.playZipTooth()
          hapticEngine.tickBearingClack()
        }
        BossSoundEvent.PLAYER_HIT -> {
          soundEngine.playKingDamaged()
          hapticEngine.heavyImpact()
        }
        BossSoundEvent.PHASE_ESCALATE -> soundEngine.playUpgradeDraftReady()
        BossSoundEvent.PLAYER_ELIMINATED -> {
          soundEngine.playBombFuseBoom()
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
