package com.example.ui.sanddrain

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.SandDrainPaletteId
import com.example.model.SandDrainSettings
import com.example.model.SandDrainStats
import com.example.model.SandPictureId
import com.example.sanddrain.QuantizedSandArt
import com.example.ui.WebSandArtState
import com.example.ui.components.CpuDifficultySlider
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle

private val SAMPLE_SEARCH_TERMS =
  listOf(
    "craft teddy bear art",
    "stained glass butterfly",
    "colorful parrot",
    "sunset lighthouse",
    "mosaic cat",
  )

@Composable
fun SandDrainLobbyScreen(
  settings: SandDrainSettings,
  stats: SandDrainStats,
  webArtState: WebSandArtState,
  onUpdateSettings: (SandDrainSettings) -> Unit,
  onFetchWebImage: (String) -> Unit,
  onLaunchMatch: (GameMode) -> Unit,
  onBackToPicker: () -> Unit,
  onOpenHowToPlay: () -> Unit,
) {
  val palette = settings.paletteId
  val isFetching = webArtState is WebSandArtState.Loading

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(palette.frameBg, palette.glassBg, palette.frameBg)
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 600.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onBackToPicker,
              modifier =
                Modifier
                  .testTag("sand_drain_back_to_picker")
                  .minimumInteractiveComponentSize()
                  .background(Color.White.copy(alpha = 0.08f), CircleShape)
                  .border(1.dp, palette.p1Accent.copy(alpha = 0.6f), CircleShape),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to game picker",
                tint = palette.p1Accent,
              )
            }
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = "SAND SIEVE",
                style = MaterialTheme.typography.headlineLarge,
                color = palette.sandColors[1],
              )
              Text(
                text = "Drain Every Color Grain · First Empty Wins",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD6DEE8),
              )
            }
          }

          IconButton(
            onClick = onOpenHowToPlay,
            modifier =
              Modifier
                .testTag("sand_drain_how_to_play_button")
                .minimumInteractiveComponentSize()
                .background(Color.White.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, palette.sandColors[1].copy(alpha = 0.6f), CircleShape),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "How to play Sand Sieve",
              tint = palette.sandColors[1],
            )
          }
        }
      }

      // Stats Strip
      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.p1Accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          SandStatCell("P1 WINS", "${stats.p1Wins}", palette.p1Accent)
          SandStatCell("P2 WINS", "${stats.p2Wins}", palette.p2Accent)
          SandStatCell("FASTEST", if (stats.fastestClearSec > 0) "${stats.fastestClearSec}s" else "--", palette.sandColors[1])
          SandStatCell("MATCHES", "${stats.totalMatches}", Color.White)
        }
      }

      // Mode Launch Cards
      item {
        Text("SELECT DRAIN RACE MODE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          // 1P vs CPU
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p1Accent.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p1Accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.HourglassEmpty, contentDescription = null, tint = palette.p1Accent)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("1P DRAIN RACE VS CPU", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Open matching color valves as grains avalanche down — empty your sand picture first!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(10.dp))
            CpuDifficultySlider(
              difficulty = settings.cpuDifficulty,
              onSelectDifficulty = { onUpdateSettings(settings.copy(cpuDifficulty = it)) },
              accentColor = palette.p1Accent,
              labelColor = Color(0xFFBAC4D0),
              testTagPrefix = "sand_drain",
            )

            Spacer(Modifier.height(12.dp))
            Button(
              onClick = { onLaunchMatch(GameMode.ONE_PLAYER_CPU) },
              enabled = !isFetching,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("sand_drain_launch_1p_button"),
              colors = ButtonDefaults.buttonColors(containerColor = palette.p1Accent, contentColor = palette.frameBg),
              shape = RoundedCornerShape(12.dp),
            ) {
              if (isFetching) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.frameBg)
                Spacer(Modifier.width(8.dp))
                Text("PIXELIZING WEB IMAGE...", style = MaterialTheme.typography.labelLarge)
              } else {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("PLAY 1P (${settings.cpuDifficulty.displayName.uppercase()})", style = MaterialTheme.typography.labelLarge)
              }
            }
          }

          // 2P Local
          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.42f))
                .border(1.8.dp, palette.p2Accent.copy(alpha = 0.8f), RoundedCornerShape(18.dp))
                .padding(16.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.p2Accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.Groups, contentDescription = null, tint = palette.p2Accent)
              }
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text("2P LOCAL SPLIT RACE", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                  "Simultaneous split vessels! Identical sand art — first to drain 100% wins!",
                  style = MaterialTheme.typography.bodyMedium,
                  color = Color(0xFFBAC4D0),
                )
              }
            }

            Spacer(Modifier.height(12.dp))
            Button(
              onClick = { onLaunchMatch(GameMode.TWO_PLAYER_LOCAL) },
              enabled = !isFetching,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("sand_drain_launch_2p_button"),
              colors = ButtonDefaults.buttonColors(containerColor = palette.p2Accent, contentColor = Color.White),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(8.dp))
              Text("PLAY 2P SPLIT RACE", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Sand Picture Selector + Web Image Search Studio
      item {
        Text("SAND PICTURE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SandPictureId.entries.forEach { pic ->
            val selected = settings.pictureId == pic
            val isWeb = pic == SandPictureId.WEB_SEARCH
            Column(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(Color.Black.copy(alpha = if (selected) 0.56f else 0.32f))
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.sandColors[1] else Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                  ),
            ) {
              Row(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("sand_picture_${pic.name.lowercase()}")
                    .clickable { onUpdateSettings(settings.copy(pictureId = pic)) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isWeb) {
                      Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = palette.sandColors[1],
                        modifier = Modifier.size(16.dp),
                      )
                      Spacer(Modifier.width(6.dp))
                    }
                    Text(
                      text = pic.displayName.uppercase(),
                      style = MaterialTheme.typography.titleMedium,
                      color = if (selected) palette.sandColors[1] else Color.White,
                    )
                  }
                  Text(pic.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBAC4D0))
                }
              }

              // Expandable Web Image Search Controls when WEB_SEARCH is active
              if (isWeb && selected) {
                WebSandSearchPanel(
                  query = settings.searchQuery,
                  palette = palette,
                  webArtState = webArtState,
                  onQueryChange = { onUpdateSettings(settings.copy(searchQuery = it)) },
                  onFetch = { q -> onFetchWebImage(q) },
                )
              }
            }
          }
        }
      }

      // Audio & Haptics + Theme Picker
      item {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color.Black.copy(alpha = 0.38f))
              .border(1.dp, palette.p1Accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector =
                  if (settings.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp
                  else Icons.AutoMirrored.Filled.VolumeOff,
                contentDescription = null,
                tint = palette.p1Accent,
              )
              Spacer(Modifier.width(10.dp))
              Text("Sand Pour FX", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.soundEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(soundEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.frameBg, checkedTrackColor = palette.p1Accent),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.Vibration, contentDescription = null, tint = palette.p2Accent)
              Spacer(Modifier.width(10.dp))
              Text("Tactile Haptics", style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Switch(
              checked = settings.hapticsEnabled,
              onCheckedChange = { onUpdateSettings(settings.copy(hapticsEnabled = it)) },
              colors = SwitchDefaults.colors(checkedThumbColor = palette.frameBg, checkedTrackColor = palette.p2Accent),
            )
          }
        }
      }

      item {
        Text("SAND PALETTE", style = MaterialTheme.typography.labelLarge, color = Color(0xFFD6DEE8))
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          SandDrainPaletteId.entries.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              row.forEach { pal ->
                val active = settings.paletteId == pal
                Row(
                  modifier =
                    Modifier
                      .weight(1f)
                      .minimumInteractiveComponentSize()
                      .clip(RoundedCornerShape(12.dp))
                      .background(Color.Black.copy(alpha = if (active) 0.56f else 0.30f))
                      .border(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) pal.sandColors[1] else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                      )
                      .clickable { onUpdateSettings(settings.copy(paletteId = pal)) }
                      .padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    pal.sandColors.forEach { c ->
                      Box(Modifier.size(8.dp).clip(CircleShape).background(c))
                    }
                  }
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = pal.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = if (active) pal.sandColors[1] else Color.White,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun WebSandSearchPanel(
  query: String,
  palette: SandDrainPaletteId,
  webArtState: WebSandArtState,
  onQueryChange: (String) -> Unit,
  onFetch: (String) -> Unit,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    OutlinedTextField(
      value = query,
      onValueChange = onQueryChange,
      label = { Text("Search term (e.g. craft teddy bear art)") },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = palette.sandColors[1]) },
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
      keyboardActions = KeyboardActions(onSearch = { onFetch(query) }),
      modifier = Modifier.fillMaxWidth().testTag("sand_search_input"),
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedTextColor = Color.White,
          unfocusedTextColor = Color.White,
          focusedBorderColor = palette.sandColors[1],
          unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
          focusedLabelColor = palette.sandColors[1],
          unfocusedLabelColor = Color(0xFFBAC4D0),
          cursorColor = palette.sandColors[1],
        ),
    )

    // Quick inspiration chips
    Row(
      modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SAMPLE_SEARCH_TERMS.forEach { sample ->
        val isCurrent = query.equals(sample, ignoreCase = true)
        Box(
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(10.dp))
              .background(
                if (isCurrent) palette.sandColors[1].copy(alpha = 0.22f)
                else Color.White.copy(alpha = 0.08f)
              )
              .border(
                1.dp,
                if (isCurrent) palette.sandColors[1] else Color.White.copy(alpha = 0.18f),
                RoundedCornerShape(10.dp),
              )
              .clickable {
                onQueryChange(sample)
                onFetch(sample)
              }
              .padding(horizontal = 10.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = sample,
            style = MaterialTheme.typography.labelSmall,
            color = if (isCurrent) palette.sandColors[1] else Color(0xFFE2E8F0),
            maxLines = 1,
          )
        }
      }
    }

    Button(
      onClick = { onFetch(query) },
      enabled = webArtState !is WebSandArtState.Loading && query.isNotBlank(),
      modifier =
        Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .testTag("sand_fetch_image_button"),
      colors = ButtonDefaults.buttonColors(containerColor = palette.sandColors[1], contentColor = palette.frameBg),
      shape = RoundedCornerShape(12.dp),
    ) {
      if (webArtState is WebSandArtState.Loading) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.frameBg)
        Spacer(Modifier.width(8.dp))
        Text("SEARCHING & PIXELIZING...", style = MaterialTheme.typography.labelLarge)
      } else {
        Icon(Icons.Filled.Shuffle, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("PULL RANDOM IMAGE", style = MaterialTheme.typography.labelLarge)
      }
    }

    when (webArtState) {
      is WebSandArtState.Ready -> {
        val art = webArtState.art
        val sandColors = remember(art.paletteArgb) { art.paletteArgb.map(::Color) }
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
              .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            // Original photo preview
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
              Image(
                bitmap = webArtState.previewBitmap,
                contentDescription = "Fetched web image: ${art.title}",
                contentScale = ContentScale.Crop,
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.9f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
              )
              Spacer(Modifier.height(4.dp))
              Text("WEB PHOTO", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFF94A3B8))
            }

            // Live 4-color sand pixel preview
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
              SandArtMiniPreviewCanvas(
                art = art,
                sandColors = sandColors,
                bgColor = palette.glassBg,
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.9f)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.5.dp, palette.sandColors[1].copy(alpha = 0.8f), RoundedCornerShape(10.dp)),
              )
              Spacer(Modifier.height(4.dp))
              Text("SAND PIXELS", style = MonoTabularStyle.copy(fontSize = 10.sp), color = palette.sandColors[1])
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = art.title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Source: ${art.sourceName} · 4 valve colors extracted",
                style = MonoTabularStyle.copy(fontSize = 10.sp),
                color = Color(0xFF94A3B8),
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              sandColors.forEach { c ->
                Box(
                  Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(c)
                    .border(1.dp, Color.White, CircleShape)
                )
              }
            }
          }
        }
      }
      is WebSandArtState.Error -> {
        Text(
          text = webArtState.message,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
          color = Color(0xFFFCA5A5),
        )
      }
      else -> {
        Text(
          text = "Tap PULL RANDOM IMAGE or start a match to convert a live web photo into 4-color falling sand.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF94A3B8),
        )
      }
    }
  }
}

@Composable
private fun SandArtMiniPreviewCanvas(
  art: QuantizedSandArt,
  sandColors: List<Color>,
  bgColor: Color,
  modifier: Modifier = Modifier,
) {
  val shadedColors =
    remember(sandColors) {
      sandColors.map { base ->
        arrayOf(
          lerp(base, Color.White, 0.28f),
          base,
          lerp(base, Color.Black, 0.18f),
          lerp(base, Color.Black, 0.34f),
        )
      }
    }
  Canvas(modifier = modifier.background(bgColor)) {
    val startRow = 4
    val artRows = (art.rows - startRow).coerceAtLeast(1)
    val cw = size.width / art.cols
    val ch = size.height / artRows
    for (y in startRow until art.rows) {
      val rowOff = y * art.cols
      val topY = (y - startRow) * ch
      for (x in 0 until art.cols) {
        val cIdx = art.cells[rowOff + x]
        if (cIdx in 0..3) {
          val sIdx = art.shades.getOrElse(rowOff + x) { 1 }.coerceIn(0, 3)
          drawRect(
            color = shadedColors[cIdx][sIdx],
            topLeft = Offset(x * cw, topY),
            size = Size(cw + 0.5f, ch + 0.5f),
          )
        }
      }
    }
  }
}

@Composable
private fun SandStatCell(label: String, value: String, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = value, style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = accent)
    Text(text = label, style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color(0xFFBAC4D0))
  }
}
