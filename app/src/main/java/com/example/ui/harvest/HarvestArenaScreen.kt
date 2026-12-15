package com.example.ui.harvest

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.harvest.CropKind
import com.example.harvest.FarmPlotSnapshot
import com.example.harvest.FarmTool
import com.example.harvest.HarvestSnapshot
import com.example.harvest.QuotaItemSnapshot
import com.example.model.GameMode
import com.example.model.HarvestPaletteId
import com.example.model.HarvestSettings
import com.example.model.HarvestVariant
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.RetroSpriteAtlas
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale
import kotlin.math.sin

@Composable
fun HarvestArenaScreen(
  settings: HarvestSettings,
  snapshot: HarvestSnapshot,
  onSelectSeed: (CropKind) -> Unit,
  onSelectP2Tool: (FarmTool) -> Unit,
  onRefillWater: () -> Unit,
  onTapPlot: (index: Int, asP2: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val p2Label = if (isTwoPlayer) "PARTNER P2 (IRRIGATOR)" else "FARMHAND AI"
  var p2TapMode by remember { mutableStateOf(false) }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.skyBg, pal.soilWet)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      // TOP STATION: P2 Irrigator & Caretaker (rotated 180° in 2P Local)
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .graphicsLayer { rotationZ = if (isTwoPlayer) 180f else 0f }
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.46f))
            .border(1.5.dp, pal.p2Accent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text(p2Label, style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = pal.p2Accent)
          Text(
            "WATER ${snapshot.waterTank}/${snapshot.maxWaterTank} · FERT ${snapshot.fertilizerCharges}",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = pal.sunGold,
          )
        }
        if (isTwoPlayer) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
              onClick = {
                onSelectP2Tool(FarmTool.WATER)
                p2TapMode = true
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = if (snapshot.p2Tool == FarmTool.WATER) pal.p2Accent else Color(0xFF1E293B),
                  contentColor = if (snapshot.p2Tool == FarmTool.WATER) Color.Black else Color.White,
                ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).height(48.dp).minimumInteractiveComponentSize().testTag("harvest_p2_water_btn"),
            ) {
              Text("WATER (${snapshot.waterTank})", fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
            Button(
              onClick = {
                onSelectP2Tool(FarmTool.FERTILIZE)
                p2TapMode = true
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = if (snapshot.p2Tool == FarmTool.FERTILIZE) pal.sunGold else Color(0xFF1E293B),
                  contentColor = if (snapshot.p2Tool == FarmTool.FERTILIZE) Color.Black else Color.White,
                ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).height(48.dp).minimumInteractiveComponentSize().testTag("harvest_p2_fert_btn"),
            ) {
              Text("FERT (${snapshot.fertilizerCharges})", fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
            Button(
              onClick = onRefillWater,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7), contentColor = Color.White),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(0.9f).height(48.dp).minimumInteractiveComponentSize().testTag("harvest_well_btn"),
            ) {
              Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
              Text("WELL", fontWeight = FontWeight.Black, fontSize = 11.sp)
            }
          }
          Text(
            if (p2TapMode) "P2 TOOL ARMED — TAP ANY PLOT TO WATER/FERTILIZE/HARVEST!" else "SELECT WATER OR FERT, THEN TAP PLOTS",
            style = MonoTabularStyle.copy(fontSize = 10.sp),
            color = pal.p2Accent,
          )
        }
      }

      // CENTER HUD & ACTIVE HARVEST QUOTA BOARD
      HarvestHudRow(snapshot = snapshot, palette = pal, onPauseClick = onPauseClick)

      QuotaBoardCard(quotaItems = snapshot.quotaItems, season = snapshot.season, palette = pal)

      // SHARED 2x4 FARM FIELD
      Column(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(2.dp, pal.sunGold.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        for (row in 0..1) {
          Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            for (col in 0..3) {
              val idx = row * 4 + col
              val plot = snapshot.plots.getOrNull(idx)
              if (plot != null) {
                FarmPlotTile(
                  plot = plot,
                  palette = pal,
                  timeSec = snapshot.timeLeftSec,
                  artStyle = artStyle,
                  sprites = sprites,
                  onClick = {
                    val useP2 = isTwoPlayer && p2TapMode
                    onTapPlot(idx, useP2)
                    if (useP2) p2TapMode = false
                  },
                  modifier = Modifier.weight(1f).fillMaxSize().testTag("harvest_plot_$idx"),
                )
              }
            }
          }
        }
      }

      // BOTTOM STATION: P1 Sower & Harvester
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.48f))
            .border(1.5.dp, pal.p1Accent.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Text("FARMER P1 (SOW & HARVEST)", style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = pal.p1Accent)
          Text(
            "SEED: ${snapshot.p1SelectedSeed.label.uppercase()}",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            color = pal.sunGold,
          )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          CropKind.entries.forEach { crop ->
            val selected = snapshot.p1SelectedSeed == crop && !p2TapMode
            Button(
              onClick = {
                p2TapMode = false
                onSelectSeed(crop)
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = if (selected) pal.p1Accent else Color(0xFF1E293B),
                  contentColor = if (selected) Color.Black else Color.White,
                ),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).height(50.dp).minimumInteractiveComponentSize().testTag("harvest_seed_${crop.name.lowercase()}"),
            ) {
              Text(crop.shortTag, fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HarvestHudRow(
  snapshot: HarvestSnapshot,
  palette: HarvestPaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.62f))
        .border(1.dp, palette.sunGold.copy(alpha = 0.50f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val badge =
      if (snapshot.variant == HarvestVariant.SEASON_QUOTAS) {
        "S${snapshot.season}/${snapshot.targetSeasons} · ${String.format(Locale.US, "%.0fs", snapshot.timeLeftSec)}"
      } else {
        "Q${snapshot.quotasCleared} · ${String.format(Locale.US, "%.0fs", snapshot.timeLeftSec)} · ${snapshot.score}P"
      }
    Text(badge, style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = palette.sunGold)
    Text(
      snapshot.statusBanner,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = Color(0xFFE2E8F0),
      maxLines = 1,
      modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
    )
    RetroArtToggleChip(accent = palette.sunGold)
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("harvest_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Harvest Partners", tint = Color.White)
    }
  }
}

@Composable
private fun QuotaBoardCard(
  quotaItems: List<QuotaItemSnapshot>,
  season: Int,
  palette: HarvestPaletteId,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xFF0F172A).copy(alpha = 0.85f))
        .border(1.5.dp, palette.sunGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 7.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("QUOTA S$season", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = palette.sunGold)
    quotaItems.forEach { item ->
      val col = cropVisualColor(item.crop)
      Column(
        modifier =
          Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(if (item.met) Color(0xFF14532D) else Color(0xFF1E293B))
            .border(1.dp, if (item.met) Color(0xFF4ADE80) else col.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(vertical = 4.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(item.crop.shortTag, style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = col)
        Text(
          "${item.delivered}/${item.target}",
          style = ScoreboardDisplayStyle.copy(fontSize = 12.sp),
          color = if (item.met) Color(0xFF4ADE80) else Color.White,
        )
      }
    }
  }
}

@Composable
private fun FarmPlotTile(
  plot: FarmPlotSnapshot,
  palette: HarvestPaletteId,
  timeSec: Float,
  artStyle: SpriteArtStyle,
  sprites: RetroSpriteAtlas,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val soilColor = if (plot.moisture > 0.35f) palette.soilWet else palette.soilDry
  val borderColor =
    when {
      plot.hasCrow -> Color(0xFFF87171)
      plot.isRipe -> palette.sunGold
      plot.fertilized -> Color(0xFF34D399)
      else -> Color.White.copy(alpha = 0.25f)
    }

  Column(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(12.dp))
        .background(soilColor)
        .border(2.dp, borderColor, RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    val crop = plot.crop
    if (crop == null) {
      Text("#${plot.index + 1}", style = MonoTabularStyle.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.5f))
      Text("SOW", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = palette.p1Accent)
      Text("EMPTY", style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFFCBD5E1))
    } else {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(crop.shortTag, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black), color = cropVisualColor(crop))
        Text(
          when {
            plot.hasCrow -> "CROW!"
            plot.isRipe -> "RIPE!"
            plot.moisture > 0.35f -> "WET"
            else -> "DRY"
          },
          style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
          color = when {
            plot.hasCrow -> Color(0xFFF87171)
            plot.isRipe -> palette.sunGold
            plot.moisture > 0.35f -> Color(0xFF38BDF8)
            else -> Color(0xFFFBBF24)
          },
        )
      }

      Canvas(modifier = Modifier.weight(1f).fillMaxWidth()) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.52f
        val r = size.minDimension * (0.14f + plot.growth * 0.22f)
        val cCol = cropVisualColor(crop)
        if (plot.hasCrow) {
          if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
            val anim = sprites.bird(artStyle, isP1 = false)
            val flapDown = sin(timeSec * 14f + plot.index) > 0f
            val bobY = sin(timeSec * 12f + plot.index) * size.minDimension * 0.06f
            drawCrispSpriteCentered(
              bitmap = if (flapDown) anim.wingsDown else anim.wingsUp,
              center = Offset(cx, cy + bobY),
              widthPx = size.minDimension * 0.72f,
              colorFilter = ColorFilter.tint(Color(0xFF1E1B4B).copy(alpha = 0.78f), BlendMode.SrcAtop),
            )
          } else {
            drawCircle(Color(0xFF111827), size.minDimension * 0.24f, Offset(cx, cy))
            drawCircle(Color(0xFFF87171), size.minDimension * 0.08f, Offset(cx + r * 0.35f, cy))
          }
        } else {
          drawCircle(Color(0xFF22C55E), r * 0.7f, Offset(cx, cy + r * 0.2f))
          drawCircle(cCol, r, Offset(cx, cy))
          if (plot.isRipe) {
            drawCircle(palette.sunGold.copy(alpha = 0.45f), r * 1.28f, Offset(cx, cy))
          }
        }
      }

      LinearProgressIndicator(
        progress = { plot.growth },
        color = if (plot.isRipe) palette.sunGold else Color(0xFF4ADE80),
        trackColor = Color.Black.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
      )
    }
  }
}

private fun cropVisualColor(crop: CropKind): Color =
  when (crop) {
    CropKind.WHEAT -> Color(0xFFFDE047)
    CropKind.CARROT -> Color(0xFFFB923C)
    CropKind.CORN -> Color(0xFFFACC15)
    CropKind.PUMPKIN -> Color(0xFFEA580C)
  }
