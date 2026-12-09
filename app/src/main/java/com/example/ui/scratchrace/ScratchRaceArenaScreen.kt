package com.example.ui.scratchrace

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameMode
import com.example.model.ScratchDeckTheme
import com.example.model.ScratchPaletteId
import com.example.model.ScratchRaceSettings
import com.example.scratchrace.ScratchRaceEngine
import com.example.scratchrace.ScratchRaceSnapshot
import com.example.scratchrace.ScratchTicketSnapshot
import com.example.ui.theme.MonoTabularStyle
import kotlin.math.ceil

private val SYMBOL_COLORS =
  listOf(
    Color(0xFF38BDF8), // Diamond / Blue
    Color(0xFFFACC15), // Star / Gold
    Color(0xFFF43F5E), // Crown/Trophy / Rose
    Color(0xFF34D399), // Clover / Emerald
    Color(0xFFA78BFA), // Rocket / Violet
    Color(0xFFFB923C), // Bolt / Orange
    Color(0xFFE2E8F0), // Shield / Silver
  )

private fun symbolIcon(theme: ScratchDeckTheme, idx: Int): ImageVector =
  when (theme) {
    ScratchDeckTheme.GEM_VAULT ->
      when (idx % 7) {
        0 -> Icons.Filled.Diamond
        1 -> Icons.Filled.Star
        2 -> Icons.Filled.EmojiEvents
        3 -> Icons.Filled.FilterVintage
        4 -> Icons.Filled.Bolt
        5 -> Icons.Filled.AutoAwesome
        else -> Icons.Filled.Shield
      }
    ScratchDeckTheme.COSMIC_STARS ->
      when (idx % 7) {
        0 -> Icons.Filled.RocketLaunch
        1 -> Icons.Filled.Star
        2 -> Icons.Filled.AutoAwesome
        3 -> Icons.Filled.Bolt
        4 -> Icons.Filled.Diamond
        5 -> Icons.Filled.Shield
        else -> Icons.Filled.EmojiEvents
      }
    ScratchDeckTheme.RETRO_BADGE ->
      when (idx % 7) {
        0 -> Icons.Filled.Shield
        1 -> Icons.Filled.Bolt
        2 -> Icons.Filled.EmojiEvents
        3 -> Icons.Filled.Star
        4 -> Icons.Filled.Diamond
        5 -> Icons.Filled.RocketLaunch
        else -> Icons.Filled.FilterVintage
      }
  }

@Composable
fun ScratchRaceArenaScreen(
  settings: ScratchRaceSettings,
  snapshot: ScratchRaceSnapshot,
  onScratchPoint: (Boolean, Int, Float, Float) -> Unit,
  onNextTicket: (Boolean) -> Unit,
  onPauseClick: () -> Unit,
) {
  val palette = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val p2Title = if (isTwoPlayer) "PLAYER 2" else "CPU (${settings.cpuDifficulty.displayName.uppercase()})"

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .background(palette.bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    // TOP HALF: P2 (rotated 180° in 2P) or CPU live card
    Box(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .let { if (isTwoPlayer) it.graphicsLayer { rotationZ = 180f } else it },
    ) {
      ScratchTicketPane(
        playerLabel = p2Title,
        ticket = snapshot.p2Ticket,
        targetWinners = snapshot.targetWinners,
        deckTheme = settings.deckTheme,
        palette = palette,
        accent = palette.p2Color,
        interactive = isTwoPlayer,
        testTagPrefix = "scratch_p2",
        onScratchPoint = { idx, lx, ly -> onScratchPoint(false, idx, lx, ly) },
        onNextTicket = { onNextTicket(false) },
      )
    }

    // CENTER HUD BAR
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .background(Color.Black.copy(alpha = 0.78f))
          .border(1.dp, palette.accentGold.copy(alpha = 0.6f))
          .padding(horizontal = 14.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = "P1 ★ ${snapshot.p1Ticket.winningTicketsFound}/${snapshot.targetWinners}",
        style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        color = palette.p1Color,
      )
      IconButton(
        onClick = onPauseClick,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("scratch_pause_btn"),
      ) {
        Icon(Icons.Filled.Pause, contentDescription = "Pause Match", tint = Color.White)
      }
      Text(
        text = "${if (isTwoPlayer) "P2" else "CPU"} ★ ${snapshot.p2Ticket.winningTicketsFound}/${snapshot.targetWinners}",
        style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
        color = palette.p2Color,
      )
    }

    // BOTTOM HALF: Player 1
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      ScratchTicketPane(
        playerLabel = "PLAYER 1",
        ticket = snapshot.p1Ticket,
        targetWinners = snapshot.targetWinners,
        deckTheme = settings.deckTheme,
        palette = palette,
        accent = palette.p1Color,
        interactive = true,
        testTagPrefix = "scratch_p1",
        onScratchPoint = { idx, lx, ly -> onScratchPoint(true, idx, lx, ly) },
        onNextTicket = { onNextTicket(true) },
      )
    }
  }
}

@Composable
private fun ScratchTicketPane(
  playerLabel: String,
  ticket: ScratchTicketSnapshot,
  targetWinners: Int,
  deckTheme: ScratchDeckTheme,
  palette: ScratchPaletteId,
  accent: Color,
  interactive: Boolean,
  testTagPrefix: String,
  onScratchPoint: (Int, Float, Float) -> Unit,
  onNextTicket: () -> Unit,
) {
  // Per-cell normalized [0..1] erase stroke polylines for true BlendMode.Clear foil scraping
  val cellStrokes = remember(ticket.ticketNumber) { List(9) { mutableStateListOf<List<Offset>>() } }
  val progressSum = ticket.scratchProgress.sum()
  LaunchedEffect(ticket.ticketNumber, progressSum == 0f) {
    if (progressSum == 0f) {
      for (strokes in cellStrokes) strokes.clear()
    }
  }

  // Coin indicator ring while player finger scrubs across card
  var activeCoinPos by remember(ticket.ticketNumber) { mutableStateOf<Offset?>(null) }

  Column(
    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "$playerLabel · CARD #${ticket.ticketNumber}",
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
        color = accent,
      )
      Text(
        text = ticket.statusBanner,
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
        color = if (ticket.isCardWon) palette.accentGold else Color(0xFFE2E8F0),
      )
    }

    // 3x3 Scratch Ticket Card
    BoxWithConstraints(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      contentAlignment = Alignment.Center,
    ) {
      val cardSize = minOf(maxWidth, maxHeight)
      Box(
        modifier =
          Modifier
            .size(cardSize)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.cardColor)
            .border(
              width = if (ticket.isCardWon) 3.dp else 2.dp,
              color = if (ticket.isCardWon) palette.accentGold else accent.copy(alpha = 0.65f),
              shape = RoundedCornerShape(18.dp),
            )
            .padding(10.dp)
            .testTag("${testTagPrefix}_card"),
      ) {
        // Inner 3x3 Grid with real continuous erase pointer tracking
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .pointerInput(interactive, ticket.ticketNumber) {
                if (!interactive) return@pointerInput
                awaitEachGesture {
                  val down = awaitFirstDown(requireUnconsumed = false)
                  val w = size.width.toFloat().coerceAtLeast(1f)
                  val h = size.height.toFloat().coerceAtLeast(1f)
                  val activeByCell = HashMap<Int, MutableList<Offset>>()

                  fun stampPoint(pt: Offset) {
                    val nx = (pt.x / w).coerceIn(0f, 0.9999f)
                    val ny = (pt.y / h).coerceIn(0f, 0.9999f)
                    val col = (nx * 3f).toInt().coerceIn(0, 2)
                    val row = (ny * 3f).toInt().coerceIn(0, 2)
                    val cellIdx = row * 3 + col
                    val lx = (nx * 3f - col).coerceIn(0f, 1f)
                    val ly = (ny * 3f - row).coerceIn(0f, 1f)
                    val localPt = Offset(lx, ly)

                    val list = activeByCell[cellIdx]
                    if (list == null) {
                      val newStroke = mutableStateListOf(localPt)
                      cellStrokes[cellIdx].add(newStroke)
                      activeByCell[cellIdx] = newStroke
                    } else {
                      val prevPt = list.lastOrNull()
                      if (prevPt == null || (prevPt - localPt).getDistanceSquared() > 0.0004f) {
                        list.add(localPt)
                      }
                    }
                    onScratchPoint(cellIdx, lx, ly)
                  }

                  var prevPos = down.position
                  activeCoinPos = prevPos
                  stampPoint(prevPos)
                  down.consume()

                  while (true) {
                    val ev = awaitPointerEvent()
                    val change = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull() ?: break
                    if (!change.pressed) {
                      change.consume()
                      break
                    }
                    val currPos = change.position
                    activeCoinPos = currPos
                    val dist = (currPos - prevPos).getDistance()
                    val steps = ceil(dist / 12f).toInt().coerceIn(1, 14)
                    for (s in 1..steps) {
                      val t = s.toFloat() / steps
                      stampPoint(Offset(prevPos.x + (currPos.x - prevPos.x) * t, prevPos.y + (currPos.y - prevPos.y) * t))
                    }
                    prevPos = currPos
                    change.consume()
                  }
                  activeCoinPos = null
                }
              },
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            for (r in 0 until 3) {
              Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                for (c in 0 until 3) {
                  val idx = r * 3 + c
                  val sym = ticket.symbols[idx]
                  val progress = ticket.scratchProgress[idx]
                  val isRevealed = progress >= ScratchRaceEngine.REVEAL_THRESHOLD
                  val isWinCell = idx in ticket.revealedWinningLine
                  val symColor = SYMBOL_COLORS[sym % SYMBOL_COLORS.size]
                  val strokes = cellStrokes[idx]

                  Box(
                    modifier =
                      Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                          if (isWinCell) palette.accentGold.copy(alpha = 0.24f)
                          else palette.bgColor.copy(alpha = 0.92f),
                        )
                        .border(
                          width = if (isWinCell) 2.5.dp else 1.dp,
                          color = if (isWinCell) palette.accentGold else Color.White.copy(alpha = 0.22f),
                          shape = RoundedCornerShape(12.dp),
                        ),
                    contentAlignment = Alignment.Center,
                  ) {
                    // Underlying printed prize symbol (100% visible wherever foil is erased!)
                    Icon(
                      imageVector = symbolIcon(deckTheme, sym),
                      contentDescription = null,
                      tint = symColor,
                      modifier = Modifier.fillMaxSize(0.58f),
                    )

                    // Real Metallic Foil Layer erased by BlendMode.Clear strokes
                    if (!isRevealed) {
                      Canvas(
                        modifier =
                          Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen),
                      ) {
                        // Draw metallic foil coating
                        drawRect(
                          brush =
                            Brush.linearGradient(
                              colors = listOf(palette.foilLight, palette.foilDark, palette.foilLight),
                              start = Offset.Zero,
                              end = Offset(size.width, size.height),
                            ),
                        )

                        // Subtle brushed foil hatch texture & corner star sheen
                        val step = size.minDimension * 0.22f
                        var d = -size.height
                        while (d < size.width + size.height) {
                          drawLine(
                            color = Color.White.copy(alpha = 0.14f),
                            start = Offset(d, 0f),
                            end = Offset(d + size.height * 0.6f, size.height),
                            strokeWidth = 2.5f,
                          )
                          d += step
                        }
                        drawCircle(
                          color = Color.Black.copy(alpha = 0.14f),
                          radius = size.minDimension * 0.18f,
                          center = Offset(size.width * 0.5f, size.height * 0.5f),
                          style = Stroke(width = 2.2f),
                        )

                        val brushRadius = size.minDimension * 0.22f
                        if (interactive) {
                          // Erase pixels cleanly along player's finger scratch paths
                          for (stroke in strokes) {
                            if (stroke.size == 1) {
                              val p = stroke[0]
                              drawCircle(
                                color = Color.Transparent,
                                radius = brushRadius,
                                center = Offset(p.x * size.width, p.y * size.height),
                                blendMode = BlendMode.Clear,
                              )
                            } else if (stroke.size >= 2) {
                              val path =
                                Path().apply {
                                  moveTo(stroke[0].x * size.width, stroke[0].y * size.height)
                                  for (i in 1 until stroke.size) {
                                    lineTo(stroke[i].x * size.width, stroke[i].y * size.height)
                                  }
                                }
                              drawPath(
                                path = path,
                                color = Color.Transparent,
                                style =
                                  Stroke(
                                    width = brushRadius * 2f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                  ),
                                blendMode = BlendMode.Clear,
                              )
                            }
                          }
                        } else if (progress > 0f) {
                          // CPU zig-zag coin scratch animation proportional to CPU progress
                          val t = (progress / ScratchRaceEngine.REVEAL_THRESHOLD).coerceIn(0f, 1f)
                          val cpuPts =
                            listOf(
                              Offset(0.22f, 0.26f),
                              Offset(0.76f, 0.28f),
                              Offset(0.25f, 0.52f),
                              Offset(0.78f, 0.54f),
                              Offset(0.26f, 0.76f),
                              Offset(0.76f, 0.78f),
                            )
                          val segs = cpuPts.size - 1
                          val exactPos = t * segs
                          val fullSegs = exactPos.toInt().coerceAtMost(segs)
                          val path =
                            Path().apply {
                              moveTo(cpuPts[0].x * size.width, cpuPts[0].y * size.height)
                              for (i in 1..fullSegs) {
                                lineTo(cpuPts[i].x * size.width, cpuPts[i].y * size.height)
                              }
                              if (fullSegs < segs) {
                                val frac = exactPos - fullSegs
                                val a = cpuPts[fullSegs]
                                val b = cpuPts[fullSegs + 1]
                                val px = (a.x + (b.x - a.x) * frac) * size.width
                                val py = (a.y + (b.y - a.y) * frac) * size.height
                                lineTo(px, py)
                              }
                            }
                          drawPath(
                            path = path,
                            color = Color.Transparent,
                            style =
                              Stroke(
                                width = brushRadius * 1.9f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                              ),
                            blendMode = BlendMode.Clear,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          // Active coin edge ring following finger while scratching
          val coinPos = activeCoinPos
          if (coinPos != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawCircle(
                color = palette.accentGold.copy(alpha = 0.85f),
                radius = 22f,
                center = coinPos,
                style = Stroke(width = 3f),
              )
              drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = 19f,
                center = coinPos,
              )
            }
          }
        }
      }
    }

    if (interactive) {
      val canAdvance = ticket.isCardBusted && !ticket.isCardWon
      Button(
        onClick = onNextTicket,
        enabled = canAdvance,
        modifier =
          Modifier
            .fillMaxWidth()
            .height(48.dp)
            .minimumInteractiveComponentSize()
            .testTag("${testTagPrefix}_next_btn"),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = if (canAdvance) palette.accentGold else Color.White.copy(alpha = 0.12f),
            contentColor = if (canAdvance) palette.bgColor else Color(0xFF94A3B8),
            disabledContainerColor = Color.White.copy(alpha = 0.08f),
            disabledContentColor = Color(0xFF64748B),
          ),
        shape = RoundedCornerShape(12.dp),
      ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
          text =
            when {
              ticket.isCardWon -> "WINNER! ($targetWinners NEEDED)"
              canAdvance -> "NO MATCH · GRAB NEXT CARD"
              else -> "SCRATCH FOIL TO CHECK FOR 3 MATCH"
            },
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
        )
      }
    }
  }
}
