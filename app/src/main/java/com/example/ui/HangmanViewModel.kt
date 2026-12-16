package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticEngine
import com.example.audio.SoundEngine
import com.example.data.PreferencesRepository
import com.example.hangman.HangmanEngine
import com.example.hangman.HangmanEvent
import com.example.hangman.HangmanPhase
import com.example.hangman.HangmanSnapshot
import com.example.model.HangmanCategory
import com.example.model.HangmanPaletteId
import com.example.model.HangmanPlayStyle
import com.example.model.HangmanSettings
import com.example.model.HangmanStats
import com.example.model.HangmanWordSource
import com.example.model.MatchScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HangmanViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PreferencesRepository(application)
  private val sound = SoundEngine()
  private val haptics = HapticEngine(application)

  override fun onCleared() {
    sound.release()
    super.onCleared()
  }

  val settings: StateFlow<HangmanSettings> =
    repo.hangmanSettingsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, HangmanSettings())

  val stats: StateFlow<HangmanStats> =
    repo.hangmanStatsFlow.stateIn(viewModelScope, SharingStarted.Eagerly, HangmanStats())

  private val _screenState = MutableStateFlow(MatchScreen.LOBBY)
  val screenState: StateFlow<MatchScreen> = _screenState.asStateFlow()

  private val _showHowToPlay = MutableStateFlow(false)
  val showHowToPlay: StateFlow<Boolean> = _showHowToPlay.asStateFlow()

  private val _hostError = MutableStateFlow<String?>(null)
  val hostError: StateFlow<String?> = _hostError.asStateFlow()

  private var recordedMatch = false

  private val engine =
    HangmanEngine(
      onEvent = { ev ->
        when (ev) {
          HangmanEvent.LETTER_HIT -> {
            sound.playHangmanCorrect()
            haptics.tickShot()
          }
          HangmanEvent.LETTER_MISS -> {
            sound.playHangmanMiss()
            haptics.heavyImpact()
          }
          HangmanEvent.HINT_REVEALED -> {
            sound.playWheelLetterDing(1)
            haptics.tickBearingClack()
          }
          HangmanEvent.ROUND_SOLVED -> {
            sound.playPuzzleSolve()
            haptics.goalCelebration()
          }
          HangmanEvent.ROUND_HUNG -> {
            sound.playWheelBankrupt()
            haptics.heavyImpact()
          }
          HangmanEvent.MATCH_FINISHED -> {
            onMatchFinished()
          }
        }
      },
    )

  private val _snapshot = MutableStateFlow(engine.snapshot)
  val snapshot: StateFlow<HangmanSnapshot> = _snapshot.asStateFlow()

  fun updateSettings(newSettings: HangmanSettings) {
    sound.enabled = newSettings.soundEnabled
    haptics.enabled = newSettings.hapticsEnabled
    viewModelScope.launch { repo.saveHangmanSettings(newSettings) }
  }

  fun updateLivePalette(paletteId: HangmanPaletteId) {
    updateSettings(settings.value.copy(paletteId = paletteId))
  }

  fun updateLiveCategory(category: HangmanCategory) {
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
    _hostError.value = null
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

  fun submitHostWord(category: String, word: String) {
    val err = engine.submitHostWord(category, word)
    _hostError.value = err
    if (err == null) {
      sound.playHoldLockBeep()
      haptics.tickShot()
      _snapshot.value = engine.snapshot
    }
  }

  fun clearHostError() {
    _hostError.value = null
  }

  fun beginFromHostHandoff() {
    engine.beginFromHostHandoff()
    sound.playCountdownTone(true)
    _snapshot.value = engine.snapshot
  }

  fun guessLetter(ch: Char) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.guessLetter(ch)
    _snapshot.value = engine.snapshot
  }

  fun attemptSolveWord(guess: String) {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.attemptSolveWord(guess)
    _snapshot.value = engine.snapshot
  }

  fun useHint() {
    if (_screenState.value != MatchScreen.PLAYING) return
    engine.useHint()
    _snapshot.value = engine.snapshot
  }

  fun advanceToNextRound() {
    _hostError.value = null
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
    viewModelScope.launch {
      repo.recordHangmanResult(
        isHostCustom = cfg.wordSource == HangmanWordSource.HOST_CUSTOM,
        playStyle = cfg.playStyle,
        winnerPlayer = snap.winnerPlayer,
        wordsSolved = snap.wordsSolvedCount,
        wordsMissed = snap.wordsMissedCount,
        bestStreak = snap.bestStreakInMatch,
      )
    }
  }
}
