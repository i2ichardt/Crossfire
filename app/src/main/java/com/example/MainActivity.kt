package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.MatchScreen
import com.example.ui.CrossfireViewModel
import com.example.ui.arena.GameArenaScreen
import com.example.ui.lobby.LobbyScreen
import com.example.ui.modals.HowToPlayDialog
import com.example.ui.modals.PauseModalOverlay
import com.example.ui.modals.VictoryModalOverlay
import com.example.ui.theme.CrossfireDuelTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: CrossfireViewModel = viewModel()
      val settings by vm.settings.collectAsStateWithLifecycle()
      val stats by vm.stats.collectAsStateWithLifecycle()
      val screenState by vm.screenState.collectAsStateWithLifecycle()
      val countdownText by vm.countdownText.collectAsStateWithLifecycle()
      val snapshot by vm.arenaSnapshot.collectAsStateWithLifecycle()
      val textures by vm.textures.collectAsStateWithLifecycle()
      val showHowToPlay by vm.showHowToPlay.collectAsStateWithLifecycle()

      // 120Hz fixed-timestep game loop driven by Compose withFrameNanos
      LaunchedEffect(screenState) {
        if (screenState == MatchScreen.PLAYING) {
          var lastNanos = withFrameNanos { it }
          while (true) {
            val now = withFrameNanos { it }
            val dtSec = (now - lastNanos) / 1_000_000_000f
            lastNanos = now
            vm.stepFrame(dtSec)
          }
        }
      }

      // BackHandler for non-root screens/modals
      BackHandler(enabled = screenState != MatchScreen.LOBBY) {
        when (screenState) {
          MatchScreen.PLAYING, MatchScreen.COUNTDOWN -> vm.pauseMatch()
          MatchScreen.PAUSED, MatchScreen.VICTORY -> vm.returnToLobby()
          MatchScreen.LOBBY -> Unit
        }
      }

      CrossfireDuelTheme(arenaTheme = settings.arenaTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
          if (screenState == MatchScreen.LOBBY) {
            LobbyScreen(
              settings = settings,
              stats = stats,
              textures = textures,
              onUpdateSettings = vm::updateSettings,
              onLaunchMatch = vm::launchMatch,
              onOpenHowToPlay = vm::openHowToPlay,
            )
          } else {
            GameArenaScreen(
              settings = settings,
              screenState = screenState,
              countdownText = countdownText,
              snapshot = snapshot,
              textures = textures,
              onP1AimChange = vm::onP1Aim,
              onP1FireDown = vm::onP1FireDown,
              onP1FireUp = vm::onP1FireUp,
              onP2AimChange = vm::onP2Aim,
              onP2FireDown = vm::onP2FireDown,
              onP2FireUp = vm::onP2FireUp,
              onPauseClick = vm::pauseMatch,
            )

            if (screenState == MatchScreen.PAUSED) {
              PauseModalOverlay(
                settings = settings,
                textures = textures,
                onSelectTheme = vm::updateLiveTheme,
                onSelectPlayfield = vm::updateLivePlayfield,
                onToggleSound = { enabled -> vm.updateSettings(settings.copy(soundEnabled = enabled)) },
                onResume = vm::resumeMatch,
                onRestart = vm::restartMatch,
                onSetupHub = vm::returnToLobby,
              )
            } else if (screenState == MatchScreen.VICTORY) {
              VictoryModalOverlay(
                gameMode = settings.gameMode,
                metrics = snapshot.metrics,
                onPlayAgain = vm::restartMatch,
                onChangeMode = vm::returnToLobby,
              )
            }
          }

          if (showHowToPlay) {
            HowToPlayDialog(onDismiss = vm::closeHowToPlay)
          }
        }
      }
    }
  }
}
