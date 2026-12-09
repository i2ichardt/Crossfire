package com.example.ui.solitaire

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.GameMode
import com.example.model.SolitairePaletteId
import com.example.model.SolitaireSettings
import com.example.solitaire.CardSelection
import com.example.solitaire.CardSuit
import com.example.solitaire.PlayingCard
import com.example.solitaire.SolitaireBoardSnapshot
import com.example.solitaire.SolitaireRaceSnapshot
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.roundToInt

private data class ActiveCardDrag(
  val source: CardSelection,
  val cards: List<PlayingCard>,
  val topLeftInBoard: Offset,
  val cardWidthPx: Float,
  val cardHeightPx: Float,
)

@Composable
fun SolitaireArenaScreen(
  settings: SolitaireSettings,
  snapshot: SolitaireRaceSnapshot,
  onTapStock: (Boolean) -> Unit,
  onTapWaste: (Boolean) -> Unit,
  onTapFoundation: (Boolean, Int) -> Unit,
  onTapTableau: (Boolean, Int, Int?) -> Unit,
  onDropToFoundation: (Boolean, CardSelection, Int) -> Boolean,
  onDropToTableau: (Boolean, CardSelection, Int) -> Boolean,
  onAutoFinish: (Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.feltBg)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    if (isTwoPlayer) {
      // TOP HALF: Player 2 (rotated 180°)
      SolitaireBoardView(
        label = "PLAYER 2",
        board = snapshot.p2Board,
        accent = palette.p2Color,
        palette = palette,
        isInteractive = true,
        compact = true,
        onTapStock = { onTapStock(false) },
        onTapWaste = { onTapWaste(false) },
        onTapFoundation = { suit -> onTapFoundation(false, suit) },
        onTapTableau = { col, idx -> onTapTableau(false, col, idx) },
        onDropToFoundation = { src, suit -> onDropToFoundation(false, src, suit) },
        onDropToTableau = { src, destCol -> onDropToTableau(false, src, destCol) },
        onAutoFinish = { onAutoFinish(false) },
        modifier =
          Modifier
            .weight(1f)
            .fillMaxWidth()
            .graphicsLayer { rotationZ = 180f },
      )
    } else {
      // 1P vs CPU: Compact CPU Live Progress Header + Mini Foundations
      CpuSolitaireStrip(
        cpuDiffName = settings.cpuDifficulty.displayName.uppercase(),
        board = snapshot.p2Board,
        palette = palette,
      )
    }

    // CENTER SCORE & PAUSE BAR
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.72f))
          .border(1.dp, palette.accentGold.copy(alpha = 0.65f))
          .padding(horizontal = 12.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "P1 ${snapshot.p1Board.clearedCount}/52",
        style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
        color = palette.p1Color,
      )

      Text(
        text = "%.1fs".format(snapshot.elapsedSec),
        style = ScoreboardDisplayStyle.copy(fontSize = 18.sp),
        color = Color.White,
      )

      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val oppLabel = if (isTwoPlayer) "P2" else "CPU"
        Text(
          text = "$oppLabel ${snapshot.p2Board.clearedCount}/52",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
          color = palette.p2Color,
        )
        Box(
          modifier =
            Modifier
              .testTag("solitaire_pause_button")
              .minimumInteractiveComponentSize()
              .size(40.dp)
              .clip(CircleShape)
              .background(palette.feltBg)
              .border(1.5.dp, palette.accentGold, CircleShape)
              .clickable(onClick = onPauseClick),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.Pause,
            contentDescription = stringResource(R.string.cd_pause_match),
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    // BOTTOM BOARD: Player 1
    SolitaireBoardView(
      label = "PLAYER 1",
      board = snapshot.p1Board,
      accent = palette.p1Color,
      palette = palette,
      isInteractive = true,
      compact = isTwoPlayer,
      onTapStock = { onTapStock(true) },
      onTapWaste = { onTapWaste(true) },
      onTapFoundation = { suit -> onTapFoundation(true, suit) },
      onTapTableau = { col, idx -> onTapTableau(true, col, idx) },
      onDropToFoundation = { src, suit -> onDropToFoundation(true, src, suit) },
      onDropToTableau = { src, destCol -> onDropToTableau(true, src, destCol) },
      onAutoFinish = { onAutoFinish(true) },
      modifier = Modifier.weight(if (isTwoPlayer) 1f else 1.6f).fillMaxWidth(),
    )
  }
}

@Composable
private fun CpuSolitaireStrip(
  cpuDiffName: String,
  board: SolitaireBoardSnapshot,
  palette: SolitairePaletteId,
) {
  Column(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(palette.boardSurface.copy(alpha = 0.85f))
        .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "CPU ($cpuDiffName) · ${board.clearedCount}/52 CLEARED",
        style = MaterialTheme.typography.labelLarge,
        color = palette.p2Color,
      )
      Text(
        text = "MOVES ${board.movesCount}",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color(0xFFD6DEE8),
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      CardSuit.entries.forEachIndexed { idx, suit ->
        val top = board.foundations[idx]
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(32.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(if (top != null) Color.White else Color.Black.copy(alpha = 0.35f))
              .border(1.dp, palette.p2Color.copy(alpha = 0.6f), RoundedCornerShape(6.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (top != null) "${top.rankLabel}${suit.symbol}" else suit.symbol,
            style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
            color =
              when {
                top == null -> Color.White.copy(alpha = 0.45f)
                suit.isRed -> Color(0xFFDC2626)
                else -> Color(0xFF111827)
              },
          )
        }
      }
    }
  }
}

@Composable
private fun SolitaireBoardView(
  label: String,
  board: SolitaireBoardSnapshot,
  accent: Color,
  palette: SolitairePaletteId,
  isInteractive: Boolean,
  compact: Boolean,
  onTapStock: () -> Unit,
  onTapWaste: () -> Unit,
  onTapFoundation: (Int) -> Unit,
  onTapTableau: (Int, Int?) -> Unit,
  onDropToFoundation: (CardSelection, Int) -> Boolean,
  onDropToTableau: (CardSelection, Int) -> Boolean,
  onAutoFinish: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var boardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
  val foundationRects = remember { mutableStateMapOf<Int, Rect>() }
  val tableauRects = remember { mutableStateMapOf<Int, Rect>() }
  var activeDrag by remember { mutableStateOf<ActiveCardDrag?>(null) }

  val latestBoard by rememberUpdatedState(board)
  val latestOnDropFoundation by rememberUpdatedState(onDropToFoundation)
  val latestOnDropTableau by rememberUpdatedState(onDropToTableau)

  BoxWithConstraints(
    modifier =
      modifier
        .background(palette.boardSurface)
        .onGloballyPositioned { boardCoords = it }
        .padding(horizontal = 6.dp, vertical = 6.dp),
  ) {
    val containerMaxH = maxHeight
    val cardWidth = ((maxWidth - 24.dp) / 7f).coerceIn(36.dp, 68.dp)
    // Authentic portrait card proportions (~1 : 1.44 in 1P, ~1 : 1.32 in 2P)
    val topCardHeight =
      if (compact) (cardWidth * 1.30f).coerceIn(50.dp, containerMaxH * 0.21f)
      else (cardWidth * 1.44f).coerceIn(60.dp, containerMaxH * 0.16f)
    val tabCardHeight =
      if (compact) (cardWidth * 1.34f).coerceIn(54.dp, containerMaxH * 0.23f)
      else (cardWidth * 1.48f).coerceIn(66.dp, containerMaxH * 0.18f)
    val faceDownStep = if (compact) 7.dp else 10.dp
    val faceUpStep = if (compact) 16.dp else 23.dp

    val draggedHighlightTarget =
      activeDrag?.let { drag ->
        findBestDropTarget(drag, foundationRects, tableauRects, latestBoard)
      }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      // Top Row: Stock, Waste, Auto-Finish badge or Spacer, and 4 Foundations
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Stock Pile
        Box(
          modifier =
            Modifier
              .size(width = cardWidth, height = topCardHeight)
              .clip(RoundedCornerShape(7.dp))
              .background(if (board.stockCount > 0) accent.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.30f))
              .border(1.5.dp, accent, RoundedCornerShape(7.dp))
              .clickable(enabled = isInteractive, onClick = onTapStock),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (board.stockCount > 0) "${board.stockCount}" else "↻",
            style = MonoTabularStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }

        // Waste Pile (supports BOTH tap and drag!)
        val wasteTop = board.wasteVisible.lastOrNull()
        val wasteSelected = board.selection == CardSelection.WasteSelected
        val isDraggingWaste = activeDrag?.source == CardSelection.WasteSelected
        var wasteCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

        MiniCardSlot(
          card = if (isDraggingWaste) null else wasteTop,
          placeholder = "",
          selected = wasteSelected,
          highlighted = false,
          accent = accent,
          width = cardWidth,
          height = topCardHeight,
          modifier =
            Modifier
              .onGloballyPositioned { wasteCoords = it }
              .then(
                if (isInteractive && wasteTop != null) {
                  Modifier.cardDragOrTapModifier(
                    key = Pair(wasteTop.id, board.movesCount),
                    source = CardSelection.WasteSelected,
                    cardsProvider = { listOf(wasteTop) },
                    getBoardCoords = { boardCoords },
                    getCardCoords = { wasteCoords },
                    onTap = onTapWaste,
                    onDragStart = { drag -> activeDrag = drag },
                    onDragUpdate = { topLeft -> activeDrag = activeDrag?.copy(topLeftInBoard = topLeft) },
                    onDragEnd = { drag ->
                      finishCardDrop(
                        drag = drag,
                        foundationRects = foundationRects,
                        tableauRects = tableauRects,
                        onDropFoundation = latestOnDropFoundation,
                        onDropTableau = latestOnDropTableau,
                      )
                      activeDrag = null
                    },
                  )
                } else {
                  Modifier
                }
              ),
        )

        // Optional Auto Finish badge or Player tag
        Box(
          modifier = Modifier.width(cardWidth * 0.85f).height(topCardHeight),
          contentAlignment = Alignment.Center,
        ) {
          if (board.canAutoFinish) {
            Box(
              modifier =
                Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(palette.accentGold)
                  .clickable(enabled = isInteractive, onClick = onAutoFinish)
                  .padding(horizontal = 4.dp, vertical = 6.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = "Auto finish", tint = Color.Black, modifier = Modifier.size(14.dp))
                Text("AUTO", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = Color.Black)
              }
            }
          } else {
            Text(
              text = if (label == "PLAYER 1") "P1" else "P2",
              style = MaterialTheme.typography.labelSmall,
              color = accent.copy(alpha = 0.8f),
            )
          }
        }

        // 4 Foundations
        CardSuit.entries.forEachIndexed { idx, suit ->
          val isTargetHover = draggedHighlightTarget == DropTarget.Foundation(idx)
          MiniCardSlot(
            card = board.foundations[idx],
            placeholder = suit.symbol,
            selected = false,
            highlighted = isTargetHover,
            accent = palette.accentGold,
            width = cardWidth,
            height = topCardHeight,
            modifier =
              Modifier
                .onGloballyPositioned { coords ->
                  boardCoords?.let { bc ->
                    val pos = bc.localPositionOf(coords, Offset.Zero)
                    foundationRects[idx] =
                      Rect(pos.x, pos.y, pos.x + coords.size.width, pos.y + coords.size.height)
                  }
                }
                .clickable(enabled = isInteractive) { onTapFoundation(idx) },
          )
        }
      }

      // 7 Tableau Columns
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        for (col in 0 until 7) {
          val cards = board.tableau[col]
          val maxAvailableH = containerMaxH - topCardHeight - 18.dp
          val totalNominalH =
            if (cards.isEmpty()) tabCardHeight
            else {
              var sum = tabCardHeight
              for (i in 0 until cards.lastIndex) {
                sum += if (cards[i].faceUp) faceUpStep else faceDownStep
              }
              sum
            }
          val scale =
            if (totalNominalH > maxAvailableH && totalNominalH > 1.dp) {
              ((maxAvailableH - tabCardHeight) / (totalNominalH - tabCardHeight).coerceAtLeast(1.dp)).coerceIn(0.42f, 1f)
            } else {
              1f
            }

          val isColDropHover = draggedHighlightTarget == DropTarget.Tableau(col)

          Box(
            modifier =
              Modifier
                .width(cardWidth)
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                  boardCoords?.let { bc ->
                    val pos = bc.localPositionOf(coords, Offset.Zero)
                    tableauRects[col] =
                      Rect(pos.x, pos.y, pos.x + coords.size.width, pos.y + coords.size.height)
                  }
                }
                .then(
                  if (isColDropHover) {
                    Modifier.border(2.dp, palette.accentGold.copy(alpha = 0.75f), RoundedCornerShape(7.dp))
                  } else {
                    Modifier
                  }
                )
                .clickable(enabled = isInteractive && cards.isEmpty()) {
                  onTapTableau(col, null)
                },
          ) {
            if (cards.isEmpty()) {
              Box(
                modifier =
                  Modifier
                    .size(width = cardWidth, height = tabCardHeight)
                    .clip(RoundedCornerShape(6.dp))
                    .border(
                      width = if (isColDropHover) 2.dp else 1.dp,
                      color = if (isColDropHover) palette.accentGold else Color.White.copy(alpha = 0.24f),
                      shape = RoundedCornerShape(6.dp),
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Text("K", style = MonoTabularStyle.copy(fontSize = 12.sp), color = Color.White.copy(alpha = 0.28f))
              }
            } else {
              var yOff = 0.dp
              cards.forEachIndexed { idx, card ->
                val sel = board.selection
                val isSelected = sel is CardSelection.TableauSelected && sel.col == col && idx >= sel.cardIndex
                val activeSel = activeDrag?.source
                val isBeingDragged =
                  activeSel is CardSelection.TableauSelected && activeSel.col == col && idx >= activeSel.cardIndex
                var cardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

                TableauCardView(
                  card = card,
                  selected = isSelected,
                  accent = accent,
                  width = cardWidth,
                  height = tabCardHeight,
                  yOffset = yOff,
                  modifier =
                    Modifier
                      .alpha(if (isBeingDragged) 0f else 1f)
                      .onGloballyPositioned { cardCoords = it }
                      .then(
                        if (isInteractive && card.faceUp) {
                          Modifier.cardDragOrTapModifier(
                            key = Triple(card.id, col, idx),
                            source = CardSelection.TableauSelected(col, idx),
                            cardsProvider = {
                              val latestCol = latestBoard.tableau.getOrNull(col).orEmpty()
                              if (idx in latestCol.indices) latestCol.subList(idx, latestCol.size) else listOf(card)
                            },
                            getBoardCoords = { boardCoords },
                            getCardCoords = { cardCoords },
                            onTap = { onTapTableau(col, idx) },
                            onDragStart = { drag -> activeDrag = drag },
                            onDragUpdate = { topLeft -> activeDrag = activeDrag?.copy(topLeftInBoard = topLeft) },
                            onDragEnd = { drag ->
                              finishCardDrop(
                                drag = drag,
                                foundationRects = foundationRects,
                                tableauRects = tableauRects,
                                onDropFoundation = latestOnDropFoundation,
                                onDropTableau = latestOnDropTableau,
                              )
                              activeDrag = null
                            },
                          )
                        } else {
                          Modifier
                        }
                      ),
                )
                yOff += (if (card.faceUp) faceUpStep else faceDownStep) * scale
              }
            }
          }
        }
      }
    }

    // Floating Dragged Card Stack Overlay
    val drag = activeDrag
    if (drag != null && drag.cards.isNotEmpty()) {
      Box(
        modifier =
          Modifier
            .zIndex(50f)
            .offset { IntOffset(drag.topLeftInBoard.x.roundToInt(), drag.topLeftInBoard.y.roundToInt()) },
      ) {
        drag.cards.forEachIndexed { i, card ->
          TableauCardView(
            card = card,
            selected = true,
            accent = palette.accentGold,
            width = cardWidth,
            height = tabCardHeight,
            yOffset = faceUpStep * i,
            modifier = Modifier.shadow(8.dp, RoundedCornerShape(6.dp)),
          )
        }
      }
    }
  }
}

private sealed interface DropTarget {
  data class Foundation(val suitIdx: Int) : DropTarget

  data class Tableau(val col: Int) : DropTarget
}

private fun findBestDropTarget(
  drag: ActiveCardDrag,
  foundationRects: Map<Int, Rect>,
  tableauRects: Map<Int, Rect>,
  board: SolitaireBoardSnapshot,
): DropTarget? {
  val dragRect =
    Rect(
      drag.topLeftInBoard.x,
      drag.topLeftInBoard.y,
      drag.topLeftInBoard.x + drag.cardWidthPx,
      drag.topLeftInBoard.y + drag.cardHeightPx,
    )
  val dragCenter = dragRect.center

  // Check Foundation targets if dragging single card
  if (drag.cards.size == 1) {
    val card = drag.cards.first()
    val fIdx = card.suit.ordinal
    val fRect = foundationRects[fIdx]
    if (fRect != null && rectIntersectsExpanded(dragRect, fRect, pad = drag.cardWidthPx * 0.45f)) {
      val top = board.foundations[fIdx]
      val valid = if (top == null) card.rank == 1 else card.rank == top.rank + 1
      if (valid) return DropTarget.Foundation(fIdx)
    }
  }

  // Check Tableau targets by horizontal overlap inside tableau area
  val srcCol = (drag.source as? CardSelection.TableauSelected)?.col
  val lead = drag.cards.first()
  var bestCol: Int? = null
  var bestOverlap = 0f
  for ((col, tRect) in tableauRects) {
    if (col == srcCol) continue
    val top = board.tableau[col].lastOrNull()
    val valid =
      if (top == null) lead.rank == 13
      else top.faceUp && top.suit.isRed != lead.suit.isRed && lead.rank == top.rank - 1
    if (!valid) continue

    val expanded = Rect(tRect.left - drag.cardWidthPx * 0.25f, tRect.top - drag.cardHeightPx * 0.4f, tRect.right + drag.cardWidthPx * 0.25f, tRect.bottom)
    if (expanded.contains(dragCenter) || dragRect.overlaps(expanded)) {
      val overlapX = (minOf(dragRect.right, tRect.right) - maxOf(dragRect.left, tRect.left)).coerceAtLeast(1f)
      if (overlapX > bestOverlap) {
        bestOverlap = overlapX
        bestCol = col
      }
    }
  }
  return bestCol?.let { DropTarget.Tableau(it) }
}

private fun finishCardDrop(
  drag: ActiveCardDrag,
  foundationRects: Map<Int, Rect>,
  tableauRects: Map<Int, Rect>,
  onDropFoundation: (CardSelection, Int) -> Boolean,
  onDropTableau: (CardSelection, Int) -> Boolean,
) {
  val dragRect =
    Rect(
      drag.topLeftInBoard.x,
      drag.topLeftInBoard.y,
      drag.topLeftInBoard.x + drag.cardWidthPx,
      drag.topLeftInBoard.y + drag.cardHeightPx,
    )
  val dragCenter = dragRect.center

  // 1. Try overlapping Foundation slots first (for single cards)
  if (drag.cards.size == 1) {
    val cardSuitIdx = drag.cards.first().suit.ordinal
    // Try closest/overlapping foundation slot, plus lenient match on card's own suit pile if over foundation row
    val foundationRowTop = foundationRects.values.minOfOrNull { it.top } ?: Float.MAX_VALUE
    val foundationRowBottom = foundationRects.values.maxOfOrNull { it.bottom } ?: -Float.MAX_VALUE
    if (dragCenter.y <= foundationRowBottom + drag.cardHeightPx * 0.35f && dragCenter.y >= foundationRowTop - drag.cardHeightPx * 0.35f) {
      val matchingRect = foundationRects[cardSuitIdx]
      if (matchingRect != null && rectIntersectsExpanded(dragRect, matchingRect, pad = drag.cardWidthPx * 0.65f)) {
        if (onDropFoundation(drag.source, cardSuitIdx)) return
      }
      val nearest =
        foundationRects.entries
          .filter { rectIntersectsExpanded(dragRect, it.value, pad = drag.cardWidthPx * 0.3f) }
          .minByOrNull { (it.value.center - dragCenter).getDistanceSquared() }
      if (nearest != null && onDropFoundation(drag.source, nearest.key)) return
    }
  }

  // 2. Try overlapping Tableau columns ranked by closest center X / overlap
  val srcCol = (drag.source as? CardSelection.TableauSelected)?.col
  val candidates =
    tableauRects.entries
      .filter { (col, rect) ->
        col != srcCol &&
          dragCenter.y >= rect.top - drag.cardHeightPx * 0.45f &&
          kotlin.math.abs(dragCenter.x - rect.center.x) <= rect.width * 0.95f
      }
      .sortedBy { kotlin.math.abs(dragCenter.x - it.value.center.x) }

  for ((col, _) in candidates) {
    if (onDropTableau(drag.source, col)) return
  }
}

private fun rectIntersectsExpanded(a: Rect, b: Rect, pad: Float): Boolean {
  val eb = Rect(b.left - pad, b.top - pad, b.right + pad, b.bottom + pad)
  return a.overlaps(eb)
}

private fun Modifier.cardDragOrTapModifier(
  key: Any,
  source: CardSelection,
  cardsProvider: () -> List<PlayingCard>,
  getBoardCoords: () -> LayoutCoordinates?,
  getCardCoords: () -> LayoutCoordinates?,
  onTap: () -> Unit,
  onDragStart: (ActiveCardDrag) -> Unit,
  onDragUpdate: (Offset) -> Unit,
  onDragEnd: (ActiveCardDrag) -> Unit,
): Modifier =
  pointerInput(key) {
    awaitEachGesture {
      val down = awaitFirstDown(requireUnconsumed = false)
      val boardCoords = getBoardCoords() ?: return@awaitEachGesture
      val cardCoords = getCardCoords() ?: return@awaitEachGesture
      val startTopLeft = boardCoords.localPositionOf(cardCoords, Offset.Zero)
      val touchSlop = viewConfiguration.touchSlop

      var totalDelta = Offset.Zero
      var dragging = false
      var currentDrag: ActiveCardDrag? = null

      while (true) {
        val event = awaitPointerEvent()
        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
        if (!change.pressed) {
          change.consume()
          break
        }
        val stepDelta = change.position - change.previousPosition
        totalDelta += stepDelta
        if (!dragging && totalDelta.getDistance() > touchSlop) {
          val draggedCards = cardsProvider()
          if (draggedCards.isNotEmpty()) {
            dragging = true
            val initialDrag =
              ActiveCardDrag(
                source = source,
                cards = draggedCards,
                topLeftInBoard = startTopLeft + totalDelta,
                cardWidthPx = cardCoords.size.width.toFloat(),
                cardHeightPx = cardCoords.size.height.toFloat(),
              )
            currentDrag = initialDrag
            onDragStart(initialDrag)
          }
        } else if (dragging) {
          val updated = startTopLeft + totalDelta
          currentDrag = currentDrag?.copy(topLeftInBoard = updated)
          onDragUpdate(updated)
        }
        if (dragging) change.consume()
      }

      if (dragging && currentDrag != null) {
        onDragEnd(currentDrag!!)
      } else {
        onTap()
      }
    }
  }

@Composable
private fun MiniCardSlot(
  card: PlayingCard?,
  placeholder: String,
  selected: Boolean,
  highlighted: Boolean,
  accent: Color,
  width: Dp,
  height: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .size(width = width, height = height)
        .clip(RoundedCornerShape(7.dp))
        .background(
          if (card != null) Color(0xFFFDFCFB)
          else if (highlighted) accent.copy(alpha = 0.25f)
          else Color.Black.copy(alpha = 0.28f),
        )
        .border(
          width = if (selected || highlighted) 2.5.dp else 1.2.dp,
          color = if (selected || highlighted) accent else Color.White.copy(alpha = 0.36f),
          shape = RoundedCornerShape(7.dp),
        )
        .padding(3.dp),
  ) {
    if (card != null) {
      val ink = if (card.suit.isRed) Color(0xFFDC2626) else Color(0xFF0F172A)
      Text(
        text = "${card.rankLabel}${card.suit.symbol}",
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.ExtraBold),
        color = ink,
        modifier = Modifier.align(Alignment.TopStart),
      )
      Text(
        text = card.suit.symbol,
        style = MonoTabularStyle.copy(fontSize = 20.sp),
        color = ink.copy(alpha = 0.85f),
        modifier = Modifier.align(Alignment.Center),
      )
    } else if (placeholder.isNotEmpty()) {
      Text(
        text = placeholder,
        style = MonoTabularStyle.copy(fontSize = 18.sp),
        color = Color.White.copy(alpha = 0.40f),
        modifier = Modifier.align(Alignment.Center),
      )
    }
  }
}

@Composable
private fun TableauCardView(
  card: PlayingCard,
  selected: Boolean,
  accent: Color,
  width: Dp,
  height: Dp,
  yOffset: Dp,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .offset(y = yOffset)
        .size(width = width, height = height)
        .clip(RoundedCornerShape(6.dp))
        .background(
          brush =
            if (card.faceUp) {
              Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF1F5F9)))
            } else {
              Brush.linearGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0F2557)))
            },
        )
        .border(
          width = if (selected) 2.5.dp else 1.dp,
          color =
            when {
              selected -> accent
              card.faceUp -> Color(0xFF94A3B8)
              else -> Color(0xFF60A5FA).copy(alpha = 0.55f)
            },
          shape = RoundedCornerShape(6.dp),
        )
        .padding(horizontal = 4.dp, vertical = 3.dp),
  ) {
    if (card.faceUp) {
      val ink = if (card.suit.isRed) Color(0xFFDC2626) else Color(0xFF0F172A)
      Row(
        modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = card.rankLabel,
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.ExtraBold),
          color = ink,
        )
        Text(
          text = card.suit.symbol,
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = ink,
        )
      }
      Text(
        text = card.suit.symbol,
        style = MonoTabularStyle.copy(fontSize = 22.sp),
        color = ink.copy(alpha = 0.80f),
        modifier = Modifier.align(Alignment.Center).padding(top = 8.dp),
      )
    } else {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(2.dp)
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(4.dp)),
      )
    }
  }
}
