package com.example.ui.plumberdash

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMode
import com.example.model.PlumberArtStyle
import com.example.model.PlumberDashPaletteId
import com.example.model.PlumberDashSettings
import com.example.model.PlumberDashStats
import com.example.model.PlumberWorldVariant
import com.example.ui.boardgames.OptionSectionCard
import com.example.ui.boardgames.SelectablePill
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

@Composable
fun PlumberDashLobbyScreen(
  settings: PlumberDashSettings,
  stats: PlumberDashStats,
  onUpdateSettings: (PlumberDashSettings) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val pal = settings.paletteId
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.skyTop, pal.skyBottom, pal.groundDirt)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            IconButton(
              onClick = onBackToPicker,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("plumber_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = Color.White)
            }
            Column {
              Text("PLUMBER DASH", style = MaterialTheme.typography.headlineMedium, color = pal.coinColor)
              Text(
                "Mario-style randomized auto-runner race — first to finish ${settings.targetLevels} levels wins!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFE2E8F0),
              )
            }
          }
          IconButton(
            onClick = onOpenHowToPlay,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("plumber_help_btn"),
          ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = Color.White)
          }
        }
      }

      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .border(1.dp, pal.coinColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CLEARED", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.totalLevelsCleared}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.coinColor)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("P1 WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.p1Wins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.p1Color)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("P2 WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.p2Wins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = pal.p2Color)
          }
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("CPU WINS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            Text("${stats.cpuWins}", style = ScoreboardDisplayStyle.copy(fontSize = 18.sp), color = Color(0xFFFBBF24))
          }
        }
      }

      item {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Button(
            onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("plumber_play_1p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p1Color, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.SmartToy, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("1P VS CPU")
          }
          Button(
            onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
            modifier = Modifier.weight(1f).height(56.dp).minimumInteractiveComponentSize().testTag("plumber_play_2p"),
            colors = ButtonDefaults.buttonColors(containerColor = pal.p2Color, contentColor = Color.Black),
            shape = RoundedCornerShape(14.dp),
          ) {
            Icon(Icons.Filled.Groups, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("2P SPLIT")
          }
        }
      }

      item {
        val hero8 = ImageBitmap.imageResource(R.drawable.img_spr_runner_8bit_jump_p1)
        val hero16 = ImageBitmap.imageResource(R.drawable.img_spr_runner_16bit_jump_p1)
        OptionSectionCard(title = "SPRITE ART STYLE", borderColor = pal.coinColor.copy(alpha = 0.45f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlumberArtStyle.entries.forEach { style ->
              val selected = settings.artStyle == style
              Column(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) pal.coinColor.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.35f))
                    .border(
                      width = if (selected) 2.dp else 1.dp,
                      color = if (selected) pal.coinColor else Color.White.copy(alpha = 0.22f),
                      shape = RoundedCornerShape(12.dp),
                    )
                    .clickable { onUpdateSettings(settings.copy(artStyle = style)) }
                    .padding(vertical = 10.dp, horizontal = 6.dp)
                    .testTag("plumber_art_${style.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(44.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .background(pal.skyBottom.copy(alpha = 0.55f)),
                  contentAlignment = Alignment.Center,
                ) {
                  when (style) {
                    PlumberArtStyle.VECTOR_CLASSIC -> {
                      Canvas(Modifier.size(34.dp)) {
                        val w = size.width
                        val h = size.height
                        drawCircle(Color(0xFF451A03), w * 0.16f, Offset(w * 0.32f, h * 0.86f))
                        drawCircle(Color(0xFF451A03), w * 0.16f, Offset(w * 0.68f, h * 0.86f))
                        drawRect(pal.p1Color, Offset(w * 0.22f, h * 0.46f), Size(w * 0.56f, h * 0.34f))
                        drawCircle(Color(0xFFFED7AA), w * 0.28f, Offset(w * 0.50f, h * 0.32f))
                        drawArc(pal.p1Color, 180f, 180f, true, Offset(w * 0.16f, h * 0.04f), Size(w * 0.68f, h * 0.30f))
                      }
                    }
                    PlumberArtStyle.PIXEL_8BIT -> {
                      Image(
                        bitmap = hero8,
                        contentDescription = "8-Bit Sprite Preview",
                        modifier = Modifier.size(40.dp),
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.None,
                      )
                    }
                    PlumberArtStyle.PIXEL_16BIT -> {
                      Image(
                        bitmap = hero16,
                        contentDescription = "16-Bit Sprite Preview",
                        modifier = Modifier.size(40.dp),
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.None,
                      )
                    }
                  }
                }
                Text(
                  text = style.displayName.uppercase(),
                  style = MonoTabularStyle.copy(fontSize = 11.sp),
                  color = if (selected) pal.coinColor else Color.White,
                  maxLines = 1,
                )
              }
            }
          }
          Text(settings.artStyle.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
        }
      }

      item {
        OptionSectionCard(title = "COURSE STYLE", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlumberWorldVariant.entries.forEach { v ->
              SelectablePill(
                label = v.displayName.uppercase(),
                selected = settings.variant == v,
                accent = pal.coinColor,
                onClick = { onUpdateSettings(settings.copy(variant = v)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
          Text(settings.variant.subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
        }
      }

      item {
        OptionSectionCard(title = "LEVELS TO WIN", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 3, 5).forEach { target ->
              SelectablePill(
                label = if (target == 1) "1 LEVEL" else "FIRST TO $target",
                selected = settings.targetLevels == target,
                accent = pal.p1Color,
                onClick = { onUpdateSettings(settings.copy(targetLevels = target)) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "CPU RUNNER SKILL", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          CpuDifficultySlider(
            difficulty = settings.cpuDifficulty,
            onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
            accentColor = pal.p2Color,
            title = "SKILL LEVEL",
            testTagPrefix = "plumber_dash",
          )
        }
      }

      item {
        OptionSectionCard(title = "WORLD PALETTE", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PlumberDashPaletteId.entries.forEach { p ->
              val selected = settings.paletteId == p
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(p.skyBottom)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) p.coinColor else Color.White.copy(alpha = 0.25f),
                      shape = RoundedCornerShape(10.dp),
                    )
                    .clickable { onUpdateSettings(settings.copy(paletteId = p)) }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Box(Modifier.size(16.dp).clip(CircleShape).background(p.coinColor))
                  Spacer(Modifier.height(4.dp))
                  Text(p.displayName, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White, maxLines = 1)
                }
              }
            }
          }
        }
      }

      item {
        OptionSectionCard(title = "AUDIO & HAPTICS", borderColor = pal.coinColor.copy(alpha = 0.35f)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff, contentDescription = null, tint = pal.coinColor)
              Spacer(Modifier.width(8.dp))
              Text("8-Bit Jump & Coin FX", color = Color.White)
            }
            Switch(checked = settings.soundEnabled, onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = pal.coinColor)
              Spacer(Modifier.width(8.dp))
              Text("Tactile Haptics", color = Color.White)
            }
            Switch(checked = settings.hapticsEnabled, onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) })
          }
        }
      }
    }
  }
}
