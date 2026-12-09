package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.gallery.GalleryEngine
import com.example.gallery.GallerySnapshot
import com.example.gallery.GallerySoundEvent
import com.example.model.GalleryControlMode
import com.example.model.GalleryPaletteId
import com.example.model.GallerySettings
import com.example.model.GalleryStats
import com.example.model.GalleryVariant
import com.example.model.GalleryWinRule
import com.example.model.GameMode
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<GallerySettings> =
    repo.gallerySettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = GallerySettings(),
    )

  val stats: StateFlow<GalleryStats> =
    repo.galleryStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = GalleryStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private val _p1Reticle = MutableStateFlow(Pair(0.50f, 0.50f))
  val p1Reticle: StateFlow<Pair<Float, Float>> = _p1Reticle.asStateFlow()

  private val _p2Reticle = MutableStateFlow(Pair(0.50f, 0.50f))
  val p2Reticle: StateFlow<Pair<Float, Float>> = _p2Reticle.asStateFlow()

  val engine = GalleryEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<GallerySnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<GallerySoundEvent>(8)
  private var accumulatorSec = 0f

  init {
    viewModelScope.launch {
      repo.gallerySettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: GallerySettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveGallerySettings(newSettings) }
  }

  fun updateLivePalette(paletteId: GalleryPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveVariant(variant: GalleryVariant) {
    val updated = settings.value.copy(variant = variant)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveWinRule(winRule: GalleryWinRule) {
    val updated = settings.value.copy(winRule = winRule)
    updateSettings(updated)
    startNewMatch(updated)
  }

  fun updateLiveControlMode(controlMode: GalleryControlMode) {
    val updated = settings.value.copy(controlMode = controlMode)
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
    viewModelScope.launch { repo.saveGallerySettings(updated) }
    startNewMatch(updated)
  }

  fun restartMatch() {
    startNewMatch(settings.value)
  }

  private fun startNewMatch(s: GallerySettings) {
    accumulatorSec = 0f
    _p1Reticle.value = Pair(0.50f, 0.50f)
    _p2Reticle.value = Pair(0.50f, 0.50f)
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

  fun onMoveReticle(isP1: Boolean, normX: Float, normY: Float) {
    val clamped = Pair(normX.coerceIn(0.04f, 0.96f), normY.coerceIn(0.10f, 0.90f))
    if (isP1) _p1Reticle.value = clamped else _p2Reticle.value = clamped
  }

  fun onFireAtReticle(isP1: Boolean) {
    val r = if (isP1) _p1Reticle.value else _p2Reticle.value
    onFireShot(isP1, r.first, r.second)
  }

  fun onFireShot(isP1: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    onMoveReticle(isP1, normX, normY)
    val ev = mutableListOf<GallerySoundEvent>()
    engine.fireShot(isP1 = isP1, normX = normX, normY = normY, outEvents = ev)
    dispatchEvents(ev)
    checkVictory()
  }

  fun onFireFixedGun(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    val ev = mutableListOf<GallerySoundEvent>()
    engine.fireStraightShot(isP1 = isP1, outEvents = ev)
    dispatchEvents(ev)
    checkVictory()
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    while (accumulatorSec >= GalleryEngine.FIXED_DT) {
      if (engine.step(GalleryEngine.FIXED_DT, frameEvents)) break
      accumulatorSec -= GalleryEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    checkVictory()
  }

  private fun checkVictory() {
    val snap = engine.snapshot
    _snapshot.value = snap
    val winner = snap.winnerIsP1
    if (winner != null && _screenState.value == MatchScreen.PLAYING) {
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      val bestScore = max(snap.p1Score, snap.p2Score)
      viewModelScope.launch {
        repo.recordGalleryResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          bestScoreInMatch = bestScore,
        )
      }
    }
  }

  private fun dispatchEvents(events: List<GallerySoundEvent>) {
    for (ev in events) {
      when (ev) {
        GallerySoundEvent.GUN_FIRE -> soundEngine.playGalleryShot()
        GallerySoundEvent.TARGET_HIT -> {
          soundEngine.playGalleryBellHit(isGolden = false)
          hapticEngine.tickShot()
        }
        GallerySoundEvent.GOLDEN_HIT -> {
          soundEngine.playGalleryBellHit(isGolden = true)
          hapticEngine.goalCelebration()
        }
        GallerySoundEvent.PENALTY_HIT -> {
          soundEngine.playGalleryPenalty()
          hapticEngine.heavyImpact()
        }
        GallerySoundEvent.DRY_CLICK -> soundEngine.playFoosDryClick()
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundEngine.release()
  }
}
