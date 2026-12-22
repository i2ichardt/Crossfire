package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.GameMode
import com.example.model.MatchScreen
import com.example.model.SandDrainPaletteId
import com.example.model.SandDrainSettings
import com.example.model.SandDrainStats
import com.example.model.SandPictureId
import com.example.sanddrain.QuantizedSandArt
import com.example.sanddrain.SandDrainEngine
import com.example.sanddrain.SandDrainSnapshot
import com.example.sanddrain.SandSoundEvent
import com.example.sanddrain.WebImageSearchService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface WebSandArtState {
  data object Idle : WebSandArtState

  data class Loading(val query: String) : WebSandArtState

  data class Ready(
    val art: QuantizedSandArt,
    val previewBitmap: ImageBitmap,
  ) : WebSandArtState

  data class Error(
    val query: String,
    val message: String,
  ) : WebSandArtState
}

class SandDrainViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  val soundEngine = SoundEngine()
  val hapticEngine = HapticEngine(application)

  val settings: StateFlow<SandDrainSettings> =
    repo.sandDrainSettingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SandDrainSettings(),
    )

  val stats: StateFlow<SandDrainStats> =
    repo.sandDrainStatsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = SandDrainStats(),
    )

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private val _webArtState = MutableStateFlow<WebSandArtState>(WebSandArtState.Idle)
  val webArtState: StateFlow<WebSandArtState> = _webArtState.asStateFlow()

  val engine = SandDrainEngine()

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<SandDrainSnapshot> = _snapshot.asStateFlow()

  private val frameEvents = ArrayList<SandSoundEvent>(8)
  private var accumulatorSec = 0f
  private var latestCustomArt: QuantizedSandArt? = null
  private var fetchJob: Job? = null

  init {
    viewModelScope.launch {
      repo.sandDrainSettingsFlow.collect { s ->
        soundEngine.enabled = s.soundEnabled
        hapticEngine.enabled = s.hapticsEnabled
        engine.updateLiveSettings(s)
      }
    }
  }

  fun updateSettings(newSettings: SandDrainSettings) {
    soundEngine.enabled = newSettings.soundEnabled
    hapticEngine.enabled = newSettings.hapticsEnabled
    engine.updateLiveSettings(newSettings)
    viewModelScope.launch { repo.saveSandDrainSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: SandDrainPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLivePicture(pictureId: SandPictureId) {
    val updated = settings.value.copy(pictureId = pictureId)
    updateSettings(updated)
    if (pictureId == SandPictureId.WEB_SEARCH && latestCustomArt == null) {
      fetchRandomWebImage(
        queryOverride = updated.searchQuery,
        autoStartMode = null,
        restartLiveMatch = true,
      )
    } else {
      engine.resetMatch(updated, if (pictureId == SandPictureId.WEB_SEARCH) latestCustomArt else null)
      _snapshot.value = engine.snapshot
    }
  }

  fun fetchRandomWebImage(
    queryOverride: String? = null,
    autoStartMode: GameMode? = null,
    restartLiveMatch: Boolean = false,
  ) {
    val effectiveQuery = (queryOverride ?: settings.value.searchQuery).trim()
    if (effectiveQuery.isEmpty()) {
      _webArtState.value = WebSandArtState.Error("", "Enter a search term like \"craft teddy bear art\".")
      return
    }

    val updated =
      settings.value.copy(
        pictureId = SandPictureId.WEB_SEARCH,
        searchQuery = effectiveQuery,
        gameMode = autoStartMode ?: settings.value.gameMode,
      )
    updateSettings(updated)

    fetchJob?.cancel()
    _webArtState.value = WebSandArtState.Loading(effectiveQuery)
    fetchJob =
      viewModelScope.launch {
        val result = WebImageSearchService.fetchRandomSandArt(effectiveQuery)
        result.fold(
          onSuccess = { fetched ->
            latestCustomArt = fetched.quantized
            _webArtState.value =
              WebSandArtState.Ready(
                art = fetched.quantized,
                previewBitmap = fetched.previewBitmap.asImageBitmap(),
              )
            if (autoStartMode != null) {
              startNewMatch(updated.copy(gameMode = autoStartMode), fetched.quantized)
            } else if (restartLiveMatch) {
              startNewMatch(updated, fetched.quantized)
            }
          },
          onFailure = { err ->
            _webArtState.value =
              WebSandArtState.Error(
                query = effectiveQuery,
                message = err.message ?: "Could not pull an image. Check internet connection and try again.",
              )
          },
        )
      }
  }

  fun rollNewWebImageInMatch() {
    fetchRandomWebImage(
      queryOverride = settings.value.searchQuery,
      autoStartMode = null,
      restartLiveMatch = true,
    )
  }

  fun openHowToPlay() {
    _showHowToPlay.value = true
  }

  fun closeHowToPlay() {
    _showHowToPlay.value = false
  }

  fun launchMatch(mode: GameMode) {
    val updated = settings.value.copy(gameMode = mode)
    viewModelScope.launch { repo.saveSandDrainSettings(updated) }
    if (updated.pictureId == SandPictureId.WEB_SEARCH) {
      val cached = latestCustomArt
      val q = updated.searchQuery.trim()
      if (cached != null && cached.query.equals(q, ignoreCase = true)) {
        startNewMatch(updated, cached)
      } else {
        fetchRandomWebImage(queryOverride = q, autoStartMode = mode)
      }
    } else {
      startNewMatch(updated, null)
    }
  }

  fun restartMatch() {
    val s = settings.value
    startNewMatch(s, if (s.pictureId == SandPictureId.WEB_SEARCH) latestCustomArt else null)
  }

  private fun startNewMatch(matchSettings: SandDrainSettings, customArt: QuantizedSandArt?) {
    accumulatorSec = 0f
    soundEngine.start()
    engine.resetMatch(matchSettings, customArt)
    _snapshot.value = engine.snapshot
    _screenState.value = MatchScreen.PLAYING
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

  fun onValveHold(isP1: Boolean, colorIdx: Int?) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.setValveHeld(isP1, colorIdx, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onCanvasTap(isP1: Boolean, normX: Float, normY: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.tapCanvasCell(isP1, normX, normY, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun onShake(isP1: Boolean) {
    if (_screenState.value != MatchScreen.PLAYING) return
    if (!isP1 && settings.value.gameMode != GameMode.TWO_PLAYER_LOCAL) return
    frameEvents.clear()
    engine.triggerShake(isP1, frameEvents)
    dispatchEvents(frameEvents)
    _snapshot.value = engine.snapshot
  }

  fun stepFrame(deltaSec: Float) {
    if (_screenState.value != MatchScreen.PLAYING) return
    val clamped = deltaSec.coerceIn(0f, 0.05f)
    accumulatorSec += clamped
    frameEvents.clear()
    var finished = false
    while (accumulatorSec >= SandDrainEngine.FIXED_DT) {
      if (engine.step(SandDrainEngine.FIXED_DT, frameEvents)) {
        finished = true
        break
      }
      accumulatorSec -= SandDrainEngine.FIXED_DT
    }
    dispatchEvents(frameEvents)
    val snap = engine.snapshot
    _snapshot.value = snap

    if (finished && snap.winnerIsP1 != null) {
      val winner = snap.winnerIsP1
      soundEngine.playGoalFanfare(byP1 = winner)
      hapticEngine.goalCelebration()
      _screenState.value = MatchScreen.VICTORY
      viewModelScope.launch {
        repo.recordSandDrainResult(
          winnerIsP1 = winner,
          gameMode = settings.value.gameMode,
          clearTimeSec = snap.elapsedSec.roundToInt(),
        )
      }
    }
  }

  private fun dispatchEvents(events: List<SandSoundEvent>) {
    for (ev in events) {
      when (ev) {
        SandSoundEvent.SandPour -> soundEngine.playSandPour()
        SandSoundEvent.ValveJam -> {
          soundEngine.playSandJam()
          hapticEngine.tickBearingClack()
        }
        SandSoundEvent.ShakeUsed -> {
          soundEngine.playCardFlip()
          hapticEngine.tickShot()
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    fetchJob?.cancel()
    soundEngine.release()
  }
}
