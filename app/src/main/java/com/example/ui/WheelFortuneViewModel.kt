package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.model.MatchScreen
import com.example.model.WheelFortuneSettings
import com.example.model.WheelFortuneStats
import com.example.model.WheelPaletteId
import com.example.model.WheelPuzzleCategory
import com.example.wheelfortune.WheelEvent
import com.example.wheelfortune.WheelFortuneEngine
import com.example.wheelfortune.WheelFortuneSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WheelFortuneViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  private val sound = SoundEngine()
  private val haptics = HapticEngine(application)

  override fun onCleared() {
    sound.release()
    super.onCleared()
  }

  val settings: StateFlow<WheelFortuneSettings> =
    repo.wheelFortuneSettingsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, WheelFortuneSettings())

  val stats: StateFlow<WheelFortuneStats> =
    repo.wheelFortuneStatsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, WheelFortuneStats())

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private var recordedMatch = false

  private val engine =
    WheelFortuneEngine(
      onEvent = { ev, value ->
        when (ev) {
          WheelEvent.PEG_TICK -> {
            sound.playWheelPegTick(value / 100f)
            haptics.tickBearingClack()
          }
          WheelEvent.WEDGE_CASH -> {
            sound.playCoinCollect()
            haptics.tickShot()
          }
          WheelEvent.WEDGE_SPECIAL -> {
            sound.playUpgradeDraftReady()
            haptics.paddleBounce(0.8f)
          }
          WheelEvent.WEDGE_BANKRUPT -> {
            sound.playWheelBankrupt()
            haptics.heavyImpact()
          }
          WheelEvent.WEDGE_LOSE_TURN -> {
            sound.playHangmanMiss()
            haptics.heavyImpact()
          }
          WheelEvent.LETTER_HIT -> {
            sound.playWheelLetterDing(value)
            haptics.tickShot()
          }
          WheelEvent.LETTER_MISS -> {
            sound.playHangmanMiss()
            haptics.paddleBounce(0.5f)
          }
          WheelEvent.ROUND_SOLVED -> {
            sound.playPuzzleSolve()
            haptics.goalCelebration()
          }
          WheelEvent.MATCH_FINISHED -> {
            onMatchFinished()
          }
        }
      },
    )

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<WheelFortuneSnapshot> = _snapshot.asStateFlow()

  fun updateSettings(newSettings: WheelFortuneSettings) {
    sound.enabled = newSettings.soundEnabled
    haptics.enabled = newSettings.hapticsEnabled
    viewModelScope.launch { repo.saveWheelFortuneSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: WheelPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveCategory(category: WheelPuzzleCategory) {
    updateSettings(settings.value.copy(category = category))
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

  fun onSpinWheel(power: Float = 0.75f) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.spinWheel(power)
    _snapshot.value = engine.snapshot
  }

  fun onEnterBuyVowel() {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.enterBuyVowelMode()
    _snapshot.value = engine.snapshot
  }

  fun onCancelBuyVowel() {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.cancelBuyVowelMode()
    _snapshot.value = engine.snapshot
  }

  fun onGuessLetter(ch: Char) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.guessLetter(ch)
    _snapshot.value = engine.snapshot
  }

  fun onAttemptSolve(guess: String) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.attemptSolve(guess)
    _snapshot.value = engine.snapshot
  }

  fun onAdvanceNextRound() {
    engine.advanceToNextRound()
    _snapshot.value = engine.snapshot
  }

  private fun onMatchFinished() {
    if (recordedMatch) return
    recordedMatch = true
    val snap = engine.snapshot
    _snapshot.value = snap
    _screenState.value = MatchScreen.VICTORY
    val cfg = settings.value
    val bestBank = maxOf(snap.p1TotalBank, snap.p2TotalBank)
    viewModelScope.launch {
      repo.recordWheelFortuneResult(
        winnerIsP1 =
          when (snap.matchWinner) {
            1 -> true
            2 -> false
            else -> null
          },
        gameMode = cfg.gameMode,
        puzzlesSolved = snap.puzzlesSolvedByHumans,
        bestBankInMatch = bestBank,
      )
    }
  }
}
