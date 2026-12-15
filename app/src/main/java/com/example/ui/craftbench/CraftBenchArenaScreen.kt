package com.example.ui.craftbench

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.craftbench.CraftBenchSnapshot
import com.example.craftbench.CraftMaterial
import com.example.craftbench.CrafterBenchSnapshot
import com.example.model.CraftBenchSettings
import com.example.model.CraftHintMode
import com.example.model.CraftPaletteId
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.roundToInt

private data class ActiveDrag(
  val material: CraftMaterial,
  val fromSlot: Int?, // null if dragged from bottom tray, 0..8 if moved from grid
  val pointerInBench: Offset,
)

@Composable
fun CraftBenchArenaScreen(
  settings: CraftBenchSettings,
  snapshot: CraftBenchSnapshot,
  onPlaceMaterial: (isP1: Boolean, slotIndex: Int, material: CraftMaterial) -> Unit,
  onMoveSlot: (isP1: Boolean, fromSlot: Int, toSlot: Int?) -> Unit,
  onClearSlot: (isP1: Boolean, slotIndex: Int) -> Unit,
  onClearBench: (isP1: Boolean) -> Unit,
  onAttemptCraft: (isP1: Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val oppLabel = if (isTwoPlayer) "P2" else "CPU"
  val showHints = settings.hintMode == CraftHintMode.BLUEPRINT_HINTS

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.bgTop, pal.bgBot)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 8.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Top Half: P2 Crafting Bench (rotated 180° in 2P Local so P2 plays right-side-up!) or CPU live bench
      PlayerCraftBenchPanel(
        label = oppLabel,
        bench = snapshot.p2,
        accent = pal.p2Color,
        pal = pal,
        showHints = showHints,
        isInteractive = isTwoPlayer,
        rotated180 = isTwoPlayer,
        onPlaceMaterial = { slot, mat -> onPlaceMaterial(false, slot, mat) },
        onMoveSlot = { from, to -> onMoveSlot(false, from, to) },
        onClearSlot = { slot -> onClearSlot(false, slot) },
        onClearBench = { onClearBench(false) },
        onAttemptCraft = { onAttemptCraft(false) },
        onPauseClick = onPauseClick,
        tagPrefix = "craft_p2",
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )

      // Bottom Half: P1 Crafting Bench (always upright)
      PlayerCraftBenchPanel(
        label = "P1",
        bench = snapshot.p1,
        accent = pal.p1Color,
        pal = pal,
        showHints = showHints,
        isInteractive = true,
        rotated180 = false,
        onPlaceMaterial = { slot, mat -> onPlaceMaterial(true, slot, mat) },
        onMoveSlot = { from, to -> onMoveSlot(true, from, to) },
        onClearSlot = { slot -> onClearSlot(true, slot) },
        onClearBench = { onClearBench(true) },
        onAttemptCraft = { onAttemptCraft(true) },
        onPauseClick = onPauseClick,
        tagPrefix = "craft_p1",
        modifier = Modifier.weight(1f).fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun PlayerCraftBenchPanel(
  label: String,
  bench: CrafterBenchSnapshot,
  accent: Color,
  pal: CraftPaletteId,
  showHints: Boolean,
  isInteractive: Boolean,
  rotated180: Boolean,
  onPlaceMaterial: (slotIndex: Int, material: CraftMaterial) -> Unit,
  onMoveSlot: (fromSlot: Int, toSlot: Int?) -> Unit,
  onClearSlot: (slotIndex: Int) -> Unit,
  onClearBench: () -> Unit,
  onAttemptCraft: () -> Unit,
  onPauseClick: () -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  var benchRootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
  val slotBounds = remember { mutableStateMapOf<Int, Rect>() }
  var activeDrag by remember { mutableStateOf<ActiveDrag?>(null) }
  // Also allow tap-select material -> tap slot as an ergonomic shortcut alongside drag & drop!
  var selectedTrayMaterial by remember(bench.currentOrderIndex) { mutableStateOf<CraftMaterial?>(null) }

  fun findHoveredSlot(point: Offset): Int? {
    for ((idx, rect) in slotBounds) {
      if (rect.inflate(10f).contains(point)) return idx
    }
    return null
  }

  val hoveredSlot = activeDrag?.let { findHoveredSlot(it.pointerInBench) }

  Box(
    modifier =
      modifier
        .graphicsLayer { if (rotated180) rotationZ = 180f }
        .onGloballyPositioned { benchRootCoords = it }
        .clip(RoundedCornerShape(18.dp))
        .background(pal.benchWood)
        .border(2.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
        .padding(horizontal = 10.dp, vertical = 7.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // 1. Order Ticket Header
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(pal.benchTrim)
            .border(1.dp, pal.goldAccent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Box(
            modifier =
              Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(pal.slotBg)
                .border(1.5.dp, pal.goldAccent, RoundedCornerShape(8.dp))
                .padding(3.dp),
          ) {
            CraftedItemIcon(bench.currentRecipe.iconKind, Modifier.fillMaxSize())
          }
          Column {
            Text(
              text = "$label ORDER ${minOf(bench.currentOrderIndex + 1, bench.totalOrders)}/${bench.totalOrders}",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = accent,
            )
            Text(
              text = bench.currentRecipe.displayName.uppercase(),
              style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
              color = Color.White,
              maxLines = 1,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          if (bench.feedbackAlpha > 0.05f && bench.feedbackText.isNotEmpty()) {
            Text(
              text = if (bench.feedbackGood) "CRAFTED!" else "CHECK!",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = if (bench.feedbackGood) pal.craftGreen else Color(0xFFF87171),
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color.Black.copy(alpha = 0.5f))
                  .padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          if (isInteractive) {
            IconButton(
              onClick = onPauseClick,
              modifier =
                Modifier
                  .size(34.dp)
                  .minimumInteractiveComponentSize()
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.35f))
                  .testTag("${tagPrefix}_pause_btn"),
            ) {
              Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = Color.White, modifier = Modifier.size(16.dp))
            }
          }
        }
      }

      // 2. Center Crafting Table: 3x3 Grid + Arrow + Output Slot & CRAFT Button
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        // Authentic 3x3 Crafting Grid
        Column(
          modifier =
            Modifier
              .clip(RoundedCornerShape(10.dp))
              .background(pal.benchTrim)
              .border(2.dp, pal.slotBorder, RoundedCornerShape(10.dp))
              .padding(5.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          for (r in 0..2) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              for (c in 0..2) {
                val slotIdx = r * 3 + c
                val placed = bench.grid[slotIdx]
                val hintMat = if (showHints) bench.currentRecipe.pattern[slotIdx] else null
                val isHovered = hoveredSlot == slotIdx
                var slotCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

                Box(
                  modifier =
                    Modifier
                      .size(44.dp)
                      .onGloballyPositioned { coords ->
                        slotCoords = coords
                        val root = benchRootCoords
                        if (root != null && root.isAttached && coords.isAttached) {
                          val tl = root.localPositionOf(coords, Offset.Zero)
                          slotBounds[slotIdx] = Rect(tl, Size(coords.size.width.toFloat(), coords.size.height.toFloat()))
                        }
                      }
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (isHovered) pal.goldAccent.copy(alpha = 0.45f) else pal.slotBg)
                      .border(
                        width = if (isHovered) 2.5.dp else 1.5.dp,
                        color = if (isHovered) pal.goldAccent else pal.slotBorder,
                        shape = RoundedCornerShape(6.dp),
                      )
                      .then(
                        if (isInteractive) {
                          Modifier
                            .clickable {
                              val sel = selectedTrayMaterial
                              if (sel != null) {
                                onPlaceMaterial(slotIdx, sel)
                              } else if (placed != null) {
                                onClearSlot(slotIdx)
                              }
                            }
                            .pointerInput(placed, slotIdx) {
                              if (placed != null) {
                                detectDragGestures(
                                  onDragStart = { localOffset ->
                                    val root = benchRootCoords
                                    val sc = slotCoords
                                    if (root != null && sc != null && root.isAttached && sc.isAttached) {
                                      val posInBench = root.localPositionOf(sc, localOffset)
                                      activeDrag = ActiveDrag(placed, fromSlot = slotIdx, pointerInBench = posInBench)
                                    }
                                  },
                                  onDrag = { change, _ ->
                                    change.consume()
                                    val root = benchRootCoords
                                    val sc = slotCoords
                                    if (root != null && sc != null && root.isAttached && sc.isAttached) {
                                      val posInBench = root.localPositionOf(sc, change.position)
                                      activeDrag = activeDrag?.copy(pointerInBench = posInBench)
                                    }
                                  },
                                  onDragEnd = {
                                    val drag = activeDrag
                                    activeDrag = null
                                    if (drag != null) {
                                      val targetSlot = findHoveredSlot(drag.pointerInBench)
                                      onMoveSlot(slotIdx, targetSlot)
                                    }
                                  },
                                  onDragCancel = { activeDrag = null },
                                )
                              }
                            }
                        } else {
                          Modifier
                        },
                      )
                      .padding(4.dp)
                      .testTag("${tagPrefix}_slot_$slotIdx"),
                  contentAlignment = Alignment.Center,
                ) {
                  if (placed != null) {
                    CraftMaterialIcon(placed, Modifier.fillMaxSize())
                  } else if (hintMat != null) {
                    CraftMaterialIcon(hintMat, Modifier.fillMaxSize(), alpha = 0.28f)
                  }
                }
              }
            }
          }
        }

        // Arrow indicator
        Icon(
          Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = null,
          tint = if (bench.canCraftNow) pal.craftGreen else pal.goldAccent.copy(alpha = 0.7f),
          modifier = Modifier.size(26.dp),
        )

        // Output Preview Slot + CRAFT! Button + Clear Button
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (bench.canCraftNow) pal.craftGreen.copy(alpha = 0.28f) else pal.slotBg)
                .border(
                  width = if (bench.canCraftNow) 2.5.dp else 2.dp,
                  color = if (bench.canCraftNow) pal.craftGreen else pal.slotBorder,
                  shape = RoundedCornerShape(10.dp),
                )
                .padding(6.dp),
            contentAlignment = Alignment.Center,
          ) {
            if (bench.canCraftNow) {
              CraftedItemIcon(bench.currentRecipe.iconKind, Modifier.fillMaxSize())
            } else {
              Text("?", style = ScoreboardDisplayStyle.copy(fontSize = 20.sp), color = Color.White.copy(alpha = 0.45f))
            }
          }

          if (isInteractive) {
            Button(
              onClick = onAttemptCraft,
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = if (bench.canCraftNow) pal.craftGreen else pal.goldAccent,
                  contentColor = Color.Black,
                ),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(42.dp).minimumInteractiveComponentSize().testTag("${tagPrefix}_craft_btn"),
            ) {
              Text("CRAFT!", style = ScoreboardDisplayStyle.copy(fontSize = 13.sp))
            }

            Row(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color.Black.copy(alpha = 0.35f))
                  .clickable { onClearBench() }
                  .padding(horizontal = 8.dp, vertical = 4.dp)
                  .testTag("${tagPrefix}_clear_btn"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(Icons.Filled.DeleteOutline, contentDescription = "Clear Grid", tint = Color(0xFFCBD5E1), modifier = Modifier.size(14.dp))
              Text("CLEAR", style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = Color(0xFFCBD5E1))
            }
          } else {
            Text(
              "CPU CRAFTING",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = accent,
            )
          }
        }
      }

      // 3. Drag-and-Drop Ingredient Tray
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(pal.benchTrim)
            .border(1.dp, pal.slotBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 6.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        bench.trayMaterials.forEach { mat ->
          val isSelected = selectedTrayMaterial == mat
          var itemCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

          Column(
            modifier =
              Modifier
                .weight(1f)
                .onGloballyPositioned { itemCoords = it }
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) pal.goldAccent.copy(alpha = 0.32f) else pal.slotBg)
                .border(
                  width = if (isSelected) 2.dp else 1.2.dp,
                  color = if (isSelected) pal.goldAccent else pal.slotBorder,
                  shape = RoundedCornerShape(8.dp),
                )
                .then(
                  if (isInteractive) {
                    Modifier
                      .clickable {
                        selectedTrayMaterial = if (selectedTrayMaterial == mat) null else mat
                      }
                      .pointerInput(mat) {
                        detectDragGestures(
                          onDragStart = { localOffset ->
                            val root = benchRootCoords
                            val ic = itemCoords
                            if (root != null && ic != null && root.isAttached && ic.isAttached) {
                              val posInBench = root.localPositionOf(ic, localOffset)
                              activeDrag = ActiveDrag(mat, fromSlot = null, pointerInBench = posInBench)
                            }
                          },
                          onDrag = { change, _ ->
                            change.consume()
                            val root = benchRootCoords
                            val ic = itemCoords
                            if (root != null && ic != null && root.isAttached && ic.isAttached) {
                              val posInBench = root.localPositionOf(ic, change.position)
                              activeDrag = activeDrag?.copy(pointerInBench = posInBench)
                            }
                          },
                          onDragEnd = {
                            val drag = activeDrag
                            activeDrag = null
                            if (drag != null) {
                              val targetSlot = findHoveredSlot(drag.pointerInBench)
                              if (targetSlot != null) {
                                onPlaceMaterial(targetSlot, drag.material)
                              }
                            }
                          },
                          onDragCancel = { activeDrag = null },
                        )
                      }
                  } else {
                    Modifier
                  },
                )
                .padding(vertical = 4.dp, horizontal = 2.dp)
                .testTag("${tagPrefix}_tray_${mat.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            CraftMaterialIcon(mat, Modifier.size(28.dp))
            Text(
              text = mat.shortLabel,
              style = MonoTabularStyle.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
              color = Color.White,
              maxLines = 1,
            )
          }
        }
      }
    }

    // 4. Floating Dragged Material Ghost tracking finger inside this bench!
    val drag = activeDrag
    if (drag != null) {
      Box(
        modifier =
          Modifier
            .zIndex(20f)
            .offset {
              IntOffset(
                x = (drag.pointerInBench.x - 56f).roundToInt(),
                y = (drag.pointerInBench.y - 56f).roundToInt(),
              )
            }
            .size(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(pal.slotBg.copy(alpha = 0.92f))
            .border(2.5.dp, pal.goldAccent, RoundedCornerShape(10.dp))
            .padding(6.dp),
      ) {
        CraftMaterialIcon(drag.material, Modifier.fillMaxSize())
      }
    }
  }
}
