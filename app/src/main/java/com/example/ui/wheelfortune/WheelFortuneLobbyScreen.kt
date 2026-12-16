package com.example.ui.wheelfortune

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import com.example.model.WheelFortuneSettings
import com.example.model.WheelFortuneStats
import com.example.model.WheelPaletteId
import com.example.model.WheelPuzzleCategory
import com.example.ui.theme.MonoTabularStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WheelFortuneLobbyScreen(
  settings: WheelFortuneSettings,
  stats: WheelFortuneStats,
  onUpdateSettings: (WheelFortuneSettings) -> Unit,
  onStartMatch: () -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val p = settings.paletteId

  Box(modifier = Modifier.fillMaxSize()) {
    // Full-bleed luxury primetime studio backdrop
    WheelStudioBackdrop(palette = p)

    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier
            .widthIn(max = 620.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Top Floating Studio Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Surface(
            shape = CircleShape,
            color = p.stageSurface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, p.goldHighlight.copy(alpha = 0.35f)),
            shadowElevation = 4.dp,
          ) {
            IconButton(
              onClick = onBackToPicker,
              modifier = Modifier.size(44.dp).minimumInteractiveComponentSize().testTag("wheel_back_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Hub", tint = p.textPrimary)
            }
          }

          WheelStudioBadge(palette = p, borderColor = p.accentGold) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = p.accentGold, modifier = Modifier.size(14.dp))
              Text(
                "BEST ${formatWheelCash(stats.highestBank)}",
                style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp),
                color = p.goldHighlight,
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = p.stageSurface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, p.accentGold.copy(alpha = 0.55f)),
            shadowElevation = 4.dp,
          ) {
            IconButton(
              onClick = onOpenHowToPlay,
              modifier = Modifier.size(44.dp).minimumInteractiveComponentSize().testTag("wheel_help_button"),
            ) {
              Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "How to Play", tint = p.accentGold)
            }
          }
        }

        // Featured App Store 3D Hero Banner Card
        val heroShape = RoundedCornerShape(24.dp)
        Box(
          modifier =
            Modifier
              .fillMaxWidth()
              .height(196.dp)
              .shadow(16.dp, heroShape, spotColor = p.accentGold.copy(alpha = 0.45f))
              .clip(heroShape)
              .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(listOf(p.goldHighlight, p.accentGold, p.goldDeep, p.goldHighlight)),
                shape = heroShape,
              ),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_wheel_hero_banner_1797384677077),
            contentDescription = "Fortune Wheel 3D Studio Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          // Dramatic broadcast lower vignette for crisp metallic typography
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .background(
                  Brush.verticalGradient(
                    0.0f to Color.Black.copy(alpha = 0.12f),
                    0.48f to Color.Transparent,
                    0.74f to p.bgBottom.copy(alpha = 0.78f),
                    1.0f to p.bgBottom.copy(alpha = 0.96f),
                  ),
                ),
          )
          // Top-left Primetime Edition pill
          Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.62f),
            border = BorderStroke(1.dp, p.goldHighlight.copy(alpha = 0.65f)),
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = p.accentGold, modifier = Modifier.size(12.dp))
              Text(
                "PRIMETIME EDITION",
                style = MonoTabularStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp),
                color = p.goldHighlight,
              )
            }
          }

          Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              "FORTUNE WHEEL",
              style =
                MaterialTheme.typography.headlineMedium.copy(
                  fontWeight = FontWeight.Black,
                  letterSpacing = 1.6.sp,
                ),
              color = p.goldHighlight,
            )
            Text(
              "24-WEDGE SPIN · ILLUMINATED PUZZLE BOARD · CASH BANK",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
              color = p.textMuted,
            )
          }
        }

        // Primary Launch CTA right below hero for effortless App Store ergonomics
        WheelGlossyButton(
          onClick = onStartMatch,
          topColor = p.goldHighlight,
          midColor = p.accentGold,
          bottomColor = p.goldDeep,
          lipColor = Color(0xFF6B3D00),
          height = 58.dp,
          cornerRadius = 18.dp,
          modifier = Modifier.fillMaxWidth().testTag("wheel_start_button"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF1A1000), modifier = Modifier.size(24.dp))
          Spacer(Modifier.width(8.dp))
          Text(
            "SPIN THE WHEEL!",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.2.sp),
            color = Color(0xFF1A1000),
          )
        }

        // Career Stats Glass Strip
        WheelGlassCard(
          palette = p,
          cornerRadius = 18.dp,
          accentBorder = p.accentGold.copy(alpha = 0.42f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            WheelStatPill("BEST BANK", formatWheelCash(stats.highestBank), p.accentGold, p.textMuted)
            WheelStatPill("SOLVED", "${stats.puzzlesSolved}", Color(0xFF4ADE80), p.textMuted)
            WheelStatPill("P1 / P2", "${stats.p1Wins}/${stats.p2Wins}", p.p1Color, p.textMuted)
            WheelStatPill("CPU", "${stats.cpuWins}", p.p2Color, p.textMuted)
          }
        }

        // Contestants Card
        WheelLobbySection("CONTESTANTS", Icons.Default.Groups, p) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
              GameMode.ONE_PLAYER_CPU to "1P vs CPU",
              GameMode.TWO_PLAYER_LOCAL to "2P Local Duel",
            ).forEach { (mode, label) ->
              val selected = settings.gameMode == mode
              val chipShape = RoundedCornerShape(14.dp)
              Box(
                modifier =
                  Modifier
                    .weight(1f)
                    .clip(chipShape)
                    .background(
                      if (selected) {
                        Brush.verticalGradient(listOf(p.accentGold.copy(alpha = 0.32f), p.goldDeep.copy(alpha = 0.28f)))
                      } else {
                        Brush.verticalGradient(listOf(p.bgBottom.copy(alpha = 0.65f), p.bgBottom.copy(alpha = 0.45f)))
                      },
                    )
                    .border(
                      width = if (selected) 1.6.dp else 1.dp,
                      color = if (selected) p.accentGold else p.goldHighlight.copy(alpha = 0.22f),
                      shape = chipShape,
                    )
                    .clickable { onUpdateSettings(settings.copy(gameMode = mode)) }
                    .padding(vertical = 13.dp)
                    .testTag("wheel_mode_${mode.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  label,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                  color = if (selected) p.goldHighlight else p.textPrimary,
                )
              }
            }
          }

          if (settings.gameMode == GameMode.ONE_PLAYER_CPU) {
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(CpuDifficulty.ROOKIE, CpuDifficulty.CHALLENGER, CpuDifficulty.ACE).forEach { diff ->
                val selected = settings.cpuDifficulty == diff
                val chipShape = RoundedCornerShape(12.dp)
                Box(
                  modifier =
                    Modifier
                      .weight(1f)
                      .clip(chipShape)
                      .background(if (selected) p.p1Color.copy(alpha = 0.26f) else p.bgBottom.copy(alpha = 0.55f))
                      .border(1.2.dp, if (selected) p.p1Color else p.goldHighlight.copy(alpha = 0.2f), chipShape)
                      .clickable { onUpdateSettings(settings.copy(cpuDifficulty = diff)) }
                      .padding(vertical = 9.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    diff.displayName.uppercase(),
                    style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
                    color = if (selected) p.p1Color else p.textPrimary,
                  )
                }
              }
            }
          }
        }

        // Puzzle Categories Card
        WheelLobbySection("PUZZLE CATEGORY", Icons.Default.AutoAwesome, p) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            WheelPuzzleCategory.entries.forEach { cat ->
              val selected = settings.category == cat
              val shape = RoundedCornerShape(12.dp)
              Box(
                modifier =
                  Modifier
                    .clip(shape)
                    .background(
                      if (selected) {
                        Brush.verticalGradient(listOf(p.tileBlankBg, p.boardGreen))
                      } else {
                        Brush.verticalGradient(listOf(p.bgBottom.copy(alpha = 0.65f), p.bgBottom.copy(alpha = 0.45f)))
                      },
                    )
                    .border(
                      width = if (selected) 1.4.dp else 1.dp,
                      color = if (selected) p.accentGold else p.goldHighlight.copy(alpha = 0.22f),
                      shape = shape,
                    )
                    .clickable { onUpdateSettings(settings.copy(category = cat)) }
                    .padding(horizontal = 13.dp, vertical = 9.dp)
                    .testTag("wheel_cat_${cat.name.lowercase()}"),
              ) {
                Text(
                  cat.displayName,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = if (selected) p.goldHighlight else p.textPrimary,
                )
              }
            }
          }
        }

        // Show Format Card
        WheelLobbySection("SHOW FORMAT", Icons.Default.Tune, p) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Rounds per Show", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = p.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(1, 3, 5).forEach { rounds ->
                val selected = settings.targetRounds == rounds
                val shape = RoundedCornerShape(12.dp)
                Box(
                  modifier =
                    Modifier
                      .clip(shape)
                      .background(
                        if (selected) Brush.verticalGradient(listOf(p.goldHighlight, p.accentGold))
                        else Brush.verticalGradient(listOf(p.bgBottom.copy(alpha = 0.7f), p.bgBottom.copy(alpha = 0.5f))),
                      )
                      .border(1.2.dp, if (selected) Color.White else p.goldHighlight.copy(alpha = 0.25f), shape)
                      .clickable { onUpdateSettings(settings.copy(targetRounds = rounds)) }
                      .padding(horizontal = 16.dp, vertical = 8.dp)
                      .testTag("wheel_rounds_$rounds"),
                ) {
                  Text(
                    "$rounds",
                    style = MonoTabularStyle.copy(fontWeight = FontWeight.Black),
                    color = if (selected) Color(0xFF1A1000) else p.textPrimary,
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Broadcast Sound FX", color = p.textPrimary, style = MaterialTheme.typography.bodyMedium)
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF1A1000), checkedTrackColor = p.accentGold),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Wheel Peg Haptics", color = p.textPrimary, style = MaterialTheme.typography.bodyMedium)
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF1A1000), checkedTrackColor = p.p1Color),
            )
          }
        }

        // Studio Stage Themes
        WheelLobbySection("STUDIO LIGHTING", Icons.Default.Palette, p) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WheelPaletteId.entries.forEach { pal ->
              val selected = settings.paletteId == pal
              val swatchShape = RoundedCornerShape(14.dp)
              Column(
                modifier =
                  Modifier
                    .weight(1f)
                    .shadow(if (selected) 8.dp else 2.dp, swatchShape, spotColor = pal.accentGold)
                    .clip(swatchShape)
                    .background(Brush.verticalGradient(listOf(pal.stageSurface, pal.bgBottom)))
                    .border(
                      width = if (selected) 2.dp else 1.dp,
                      color = if (selected) pal.accentGold else pal.goldHighlight.copy(alpha = 0.28f),
                      shape = swatchShape,
                    )
                    .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                  Box(Modifier.size(13.dp).clip(CircleShape).background(pal.accentGold).border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape))
                  Box(Modifier.size(13.dp).clip(CircleShape).background(pal.boardGreen).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape))
                  Box(Modifier.size(13.dp).clip(CircleShape).background(pal.p1Color).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape))
                }
                Text(
                  pal.displayName.substringBefore(" "),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                  color = if (selected) pal.goldHighlight else pal.textPrimary,
                  maxLines = 1,
                )
              }
            }
          }
        }

        Spacer(Modifier.height(10.dp))
      }
    }
  }
}

@Composable
private fun WheelLobbySection(
  title: String,
  icon: ImageVector,
  palette: WheelPaletteId,
  content: @Composable () -> Unit,
) {
  WheelGlassCard(
    palette = palette,
    cornerRadius = 20.dp,
    accentBorder = palette.goldHighlight.copy(alpha = 0.28f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = null, tint = palette.accentGold, modifier = Modifier.size(15.dp))
        Text(
          title,
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp),
          color = palette.goldHighlight,
        )
      }
      content()
    }
  }
}

@Composable
private fun WheelStatPill(label: String, value: String, valueColor: Color, labelColor: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(value, style = MonoTabularStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Black), color = valueColor)
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp), color = labelColor)
  }
}
