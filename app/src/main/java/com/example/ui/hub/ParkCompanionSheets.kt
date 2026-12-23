package com.example.ui.hub

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ArcadeGame
import com.example.suite.ParkSticker
import com.example.suite.SuiteJuiceAudio
import com.example.suite.SuiteParkPrefs
import com.example.suite.SuiteStatsStore
import com.example.suite.parkImpact
import com.example.suite.parkTick
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Line-friendly amusement park quick bar placed directly beneath the hub header:
 * Spin-the-Wheel picker, 3-Game Queue Challenge, Park Sticker Book, Kid Crew & Sun Mode,
 * plus a one-tap spotlight shelf for the new Blind Tilt & Haptic Co-op games.
 */
@Composable
fun ParkQuickBar(
  onOpenSpinWheel: () -> Unit,
  onOpenQueue: () -> Unit,
  onOpenStickers: () -> Unit,
  onOpenCrew: () -> Unit,
  onLaunchGame: (ArcadeGame) -> Unit,
  modifier: Modifier = Modifier,
) {
  val sunny = SuiteParkPrefs.sunnyMode
  val stickers = SuiteParkPrefs.computeStickers()
  val unlockedCount = stickers.count { it.unlocked }
  val qc = SuiteParkPrefs.queueChallenge

  val cardBg = if (sunny) Color(0xFF0B1324) else Color(0xFF0F172A).copy(alpha = 0.88f)
  val borderCol = if (sunny) Color(0xFFFDE047) else Color(0xFF38BDF8).copy(alpha = 0.42f)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(cardBg)
        .border(if (sunny) 2.2.dp else 1.4.dp, borderCol, RoundedCornerShape(22.dp))
        .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(SuiteParkPrefs.kid1Color))
        Box(Modifier.size(10.dp).clip(CircleShape).background(SuiteParkPrefs.kid2Color))
        Text(
          text = "${SuiteParkPrefs.kid1Name} & ${SuiteParkPrefs.kid2Name}",
          color = Color.White,
          fontWeight = FontWeight.Black,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = "🎟 ${SuiteParkPrefs.totalTicketsEarned} TIX",
        color = Color(0xFFFACC15),
        fontWeight = FontWeight.Black,
        fontSize = 12.sp,
      )
    }

    if (qc.active && qc.currentGame != null) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFFACC15))))
            .clickable { qc.currentGame?.let(onLaunchGame) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text("QUEUE ${qc.currentIndex + 1}/3 · ${qc.combinedTickets} TIX", color = Color(0xFF451A03), fontWeight = FontWeight.Black, fontSize = 10.sp)
          Text(HubCatalog.titleOf(qc.currentGame!!), color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text("RESUME", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 12.sp)
          Icon(Icons.Filled.PlayArrow, contentDescription = "Resume queue challenge", tint = Color(0xFF0F172A))
        }
      }
    }

    // 4 big thumb-friendly park companion buttons
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ParkActionPill(Icons.Filled.Casino, "SPIN WHEEL", Color(0xFFF472B6), Modifier.weight(1f).testTag("park_spin_wheel_button"), onOpenSpinWheel)
      ParkActionPill(Icons.Filled.ConfirmationNumber, "3-GAME", Color(0xFFFACC15), Modifier.weight(1f).testTag("park_queue_button"), onOpenQueue)
      ParkActionPill(Icons.Filled.EmojiEvents, "$unlockedCount/${stickers.size}", Color(0xFF4ADE80), Modifier.weight(1f).testTag("park_stickers_button"), onOpenStickers)
      ParkActionPill(if (sunny) Icons.Filled.WbSunny else Icons.Filled.Group, if (sunny) "SUN ON" else "CREW", Color(0xFF38BDF8), Modifier.weight(1f).testTag("park_crew_button"), onOpenCrew)
    }

    // One-tap launcher row for the new Blind Tilt & Haptic Co-op games!
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "NEW · PARTY BLITZ & NO-PEEK TILT",
        color = Color(0xFFFDE047),
        fontSize = 10.sp,
        fontWeight = FontWeight.Black,
      )
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val spotlight = listOf(
          Triple(ArcadeGame.MICRO_BLITZ, Color(0xFFFACC15), Color(0xFFF43F5E)),
          Triple(ArcadeGame.BOOK_SQUIRM, Color(0xFFFACC15), Color(0xFFF472B6)),
          Triple(ArcadeGame.HEX_HEAT, Color(0xFFF97316), Color(0xFFEF4444)),
          Triple(ArcadeGame.FLAG_FAKEOUT, Color(0xFF38BDF8), Color(0xFFEF4444)),
          Triple(ArcadeGame.SPRINT_MASH, Color(0xFFF43F5E), Color(0xFFFACC15)),
          Triple(ArcadeGame.CRITTER_COUNT, Color(0xFF4ADE80), Color(0xFFFACC15)),
          Triple(ArcadeGame.FACE_MIRROR, Color(0xFFF472B6), Color(0xFFFACC15)),
          Triple(ArcadeGame.BLIND_MAZE_GUIDE, Color(0xFF4ADE80), Color(0xFFFACC15)),
          Triple(ArcadeGame.SAFE_CRACKER, Color(0xFFFACC15), Color(0xFF38BDF8)),
          Triple(ArcadeGame.BUBBLE_CARRIER, Color(0xFF38BDF8), Color(0xFFF472B6)),
          Triple(ArcadeGame.METAL_DETECTOR, Color(0xFFF59E0B), Color(0xFF38BDF8)),
        )
        spotlight.forEach { (g, c1, c2) ->
          Row(
            modifier =
              Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(14.dp))
                .background(c1.copy(alpha = if (sunny) 0.28f else 0.16f))
                .border(1.4.dp, c1.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                .clickable { onLaunchGame(g) }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SuiteBadgeTile(g, c1, c2, Modifier.size(34.dp))
            Text(
              HubCatalog.titleOf(g).replace(" GUIDE", ""),
              color = Color.White,
              fontWeight = FontWeight.Black,
              fontSize = 11.sp,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ParkActionPill(
  icon: ImageVector,
  label: String,
  color: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier =
      modifier
        .height(58.dp)
        .clip(RoundedCornerShape(15.dp))
        .background(color.copy(alpha = 0.16f))
        .border(1.5.dp, color.copy(alpha = 0.78f), RoundedCornerShape(15.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 4.dp),
  ) {
    Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(21.dp))
    Spacer(Modifier.height(2.dp))
    Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
  }
}

@Composable
fun SpinWheelDialog(
  onDismiss: () -> Unit,
  onLaunchGame: (ArcadeGame) -> Unit,
) {
  val scope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  var poolMode by remember { mutableIntStateOf(0) } // 0 = Co-op, 1 = Tilt, 2 = All Suite
  val pool =
    remember(poolMode) {
      when (poolMode) {
        0 -> SuiteParkPrefs.coopGames.take(12)
        1 -> SuiteParkPrefs.tiltGames
        else -> SuiteStatsStore.games.shuffled().take(12)
      }
    }
  val wheelAngle = remember { Animatable(0f) }
  var spinning by remember { mutableStateOf(false) }
  var winner by remember { mutableStateOf<ArcadeGame?>(null) }

  val slicePalette = remember {
    listOf(Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFFACC15), Color(0xFF4ADE80), Color(0xFFA855F7), Color(0xFFFB7185))
  }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp)
          .clip(RoundedCornerShape(26.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))))
          .border(2.dp, Color(0xFFF472B6), RoundedCornerShape(26.dp))
          .padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("SPIN THE WHEEL", color = Color.White, fontWeight = FontWeight.Black, fontSize = 20.sp)
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White) }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("CO-OP", "TILT", "ALL SUITE").forEachIndexed { idx, txt ->
          val sel = poolMode == idx
          Box(
            Modifier
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(if (sel) Color(0xFFFACC15) else Color.White.copy(alpha = 0.1f))
              .clickable(enabled = !spinning) {
                poolMode = idx
                winner = null
              }
              .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(txt, color = if (sel) Color(0xFF0F172A) else Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
          }
        }
      }

      Box(Modifier.size(230.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(220.dp)) {
          val sweep = 360f / pool.size
          rotate(wheelAngle.value, Offset(size.width / 2f, size.height / 2f)) {
            pool.forEachIndexed { idx, _ ->
              drawArc(
                color = slicePalette[idx % slicePalette.size],
                startAngle = idx * sweep - 90f,
                sweepAngle = sweep,
                useCenter = true,
                size = Size(size.width, size.height),
              )
              drawArc(
                color = Color(0xFF0F172A),
                startAngle = idx * sweep - 90f,
                sweepAngle = sweep,
                useCenter = true,
                size = Size(size.width, size.height),
                style = Stroke(3f),
              )
            }
          }
          // Center hub button glow
          drawCircle(Color(0xFF0F172A), 34f, Offset(size.width / 2f, size.height / 2f))
          drawCircle(Color(0xFFFACC15), 26f, Offset(size.width / 2f, size.height / 2f))
          // Top pointer triangle
          val p = Path().apply {
            moveTo(size.width / 2f, 22f)
            lineTo(size.width / 2f - 18f, -10f)
            lineTo(size.width / 2f + 18f, -10f)
            close()
          }
          drawPath(p, Color.White)
        }
      }

      if (winner != null) {
        Row(
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF4ADE80).copy(alpha = 0.2f))
            .border(1.5.dp, Color(0xFF4ADE80), RoundedCornerShape(16.dp))
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SuiteBadgeTile(winner!!, Color(0xFF4ADE80), Color(0xFFFACC15), Modifier.size(48.dp))
          Column(Modifier.weight(1f)) {
            Text("YOU LANDED ON:", color = Color(0xFF86EFAC), fontSize = 10.sp, fontWeight = FontWeight.Black)
            Text(HubCatalog.titleOf(winner!!), color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
          Modifier
            .weight(1f)
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (spinning) Color(0xFF475569) else Color(0xFFF472B6))
            .clickable(enabled = !spinning) {
              spinning = true
              winner = null
              haptic.parkTick()
              SuiteJuiceAudio.playTick()
              scope.launch {
                val chosen = Random.nextInt(pool.size)
                val sweep = 360f / pool.size
                val targetAngle = wheelAngle.value + 1440f + (360f - (chosen * sweep + sweep / 2f) - (wheelAngle.value % 360f) + 360f) % 360f
                wheelAngle.animateTo(targetAngle, tween(2100, easing = FastOutSlowInEasing))
                winner = pool[chosen]
                SuiteParkPrefs.recordWheelSpin()
                SuiteJuiceAudio.playWin()
                haptic.parkImpact()
                spinning = false
              }
            }
            .testTag("spin_wheel_go_button"),
          contentAlignment = Alignment.Center,
        ) {
          Text(if (spinning) "SPINNING..." else if (winner == null) "SPIN!" else "SPIN AGAIN", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
        if (winner != null) {
          Box(
            Modifier
              .weight(1f)
              .height(52.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFF4ADE80))
              .clickable {
                onDismiss()
                onLaunchGame(winner!!)
              },
            contentAlignment = Alignment.Center,
          ) {
            Text("PLAY NOW ▶", color = Color(0xFF052E16), fontWeight = FontWeight.Black, fontSize = 15.sp)
          }
        }
      }
    }
  }
}

@Composable
fun QueueChallengeDialog(
  onDismiss: () -> Unit,
  onLaunchGame: (ArcadeGame) -> Unit,
) {
  val qc = SuiteParkPrefs.queueChallenge
  var previewGames by remember { mutableStateOf(SuiteParkPrefs.coopGames.shuffled().take(3)) }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp)
          .clip(RoundedCornerShape(26.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF3B1A4F), Color(0xFF0F172A))))
          .border(2.dp, Color(0xFFFACC15), RoundedCornerShape(26.dp))
          .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("3-GAME QUEUE CHALLENGE", color = Color(0xFFFDE047), fontWeight = FontWeight.Black, fontSize = 18.sp)
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White) }
      }

      Text(
        "Chain 3 random co-op games back-to-back and combine your team ticket total while you wait in line!",
        color = Color(0xFFCBD5E1),
        fontSize = 13.sp,
      )

      if (qc.completed && !qc.active) {
        Box(
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFACC15).copy(alpha = 0.22f))
            .border(1.5.dp, Color(0xFFFACC15), RoundedCornerShape(16.dp))
            .padding(12.dp),
        ) {
          Text(
            "🏆 LAST RUN COMPLETE! Combined Team Score: ${qc.combinedTickets} TIX",
            color = Color(0xFFFEF08A),
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
          )
        }
      }

      val listToShow = if (qc.active) qc.games else previewGames
      listToShow.forEachIndexed { idx, g ->
        val isCurrent = qc.active && idx == qc.currentIndex
        val isDone = qc.active && idx < qc.currentIndex
        Row(
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isCurrent) Color(0xFFFACC15).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f))
            .border(1.5.dp, if (isCurrent) Color(0xFFFACC15) else Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SuiteBadgeTile(g, Color(0xFFFACC15), Color(0xFF38BDF8), Modifier.size(46.dp))
          Column(Modifier.weight(1f)) {
            Text(
              "GAME ${idx + 1}" + if (isDone) " · DONE ✓" else if (isCurrent) " · UP NEXT!" else "",
              color = if (isDone) Color(0xFF4ADE80) else Color(0xFFFDE047),
              fontSize = 10.sp,
              fontWeight = FontWeight.Black,
            )
            Text(HubCatalog.titleOf(g), color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (qc.active) {
          Box(
            Modifier
              .weight(1f)
              .height(52.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFFEF4444).copy(alpha = 0.28f))
              .border(1.5.dp, Color(0xFFEF4444), RoundedCornerShape(16.dp))
              .clickable { SuiteParkPrefs.cancelQueueChallenge() },
            contentAlignment = Alignment.Center,
          ) {
            Text("QUIT QUEUE", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
          }
          Box(
            Modifier
              .weight(1.4f)
              .height(52.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFFFACC15))
              .clickable {
                val target = qc.currentGame ?: return@clickable
                onDismiss()
                onLaunchGame(target)
              },
            contentAlignment = Alignment.Center,
          ) {
            Text("RESUME ▶", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 14.sp)
          }
        } else {
          Box(
            Modifier
              .size(52.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color.White.copy(alpha = 0.12f))
              .clickable { previewGames = SuiteParkPrefs.coopGames.shuffled().take(3) },
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Filled.Refresh, contentDescription = "Reshuffle games", tint = Color.White)
          }
          Box(
            Modifier
              .weight(1f)
              .height(52.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFFFACC15))
              .clickable {
                SuiteParkPrefs.startQueueChallenge(previewGames)
                val first = previewGames.firstOrNull() ?: return@clickable
                onDismiss()
                onLaunchGame(first)
              },
            contentAlignment = Alignment.Center,
          ) {
            Text("START 3-GAME QUEUE ▶", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 14.sp)
          }
        }
      }
    }
  }
}

@Composable
fun StickerBookDialog(onDismiss: () -> Unit) {
  val stickers = SuiteParkPrefs.computeStickers()
  val unlocked = stickers.count { it.unlocked }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp)
          .clip(RoundedCornerShape(26.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF0F172A))))
          .border(2.dp, Color(0xFF4ADE80), RoundedCornerShape(26.dp))
          .padding(18.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
          Text("PARK STICKER BOOK", color = Color.White, fontWeight = FontWeight.Black, fontSize = 19.sp)
          Text("$unlocked / ${stickers.size} Collected · Real Play Progress", color = Color(0xFF86EFAC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White) }
      }

      stickers.chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          row.forEach { st -> StickerCell(st, Modifier.weight(1f)) }
        }
      }
    }
  }
}

@Composable
private fun StickerCell(st: ParkSticker, modifier: Modifier = Modifier) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .background(if (st.unlocked) st.color.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f))
        .border(1.5.dp, if (st.unlocked) st.color else Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
        .padding(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Canvas(Modifier.size(44.dp)) {
      val c = Offset(size.width / 2f, size.height / 2f)
      val col = if (st.unlocked) st.color else Color(0xFF475569)
      drawCircle(col.copy(alpha = if (st.unlocked) 0.35f else 0.18f), size.minDimension * 0.48f, c)
      drawCircle(col, size.minDimension * 0.34f, c)
      if (st.unlocked) {
        // Simple crisp star sparkle emblem
        val pts = List(10) { i ->
          val r = if (i % 2 == 0) size.minDimension * 0.22f else size.minDimension * 0.10f
          val a = (-90 + i * 36) * PI / 180.0
          Offset(c.x + (cos(a) * r).toFloat(), c.y + (sin(a) * r).toFloat())
        }
        val p = Path().apply {
          moveTo(pts[0].x, pts[0].y)
          for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
          close()
        }
        drawPath(p, Color.White)
      }
    }
    Text(st.title, color = if (st.unlocked) Color.White else Color(0xFF94A3B8), fontWeight = FontWeight.Black, fontSize = 9.sp, textAlign = TextAlign.Center, maxLines = 1)
    Text(st.progressText, color = if (st.unlocked) Color(0xFF86EFAC) else Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 9.sp)
  }
}

@Composable
fun CrewSettingsDialog(onDismiss: () -> Unit) {
  var name1 by remember { mutableStateOf(SuiteParkPrefs.kid1Name) }
  var name2 by remember { mutableStateOf(SuiteParkPrefs.kid2Name) }
  var col1 by remember { mutableLongStateOf(SuiteParkPrefs.kid1ColorHex) }
  var col2 by remember { mutableLongStateOf(SuiteParkPrefs.kid2ColorHex) }

  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 18.dp)
          .clip(RoundedCornerShape(26.dp))
          .background(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
          .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(26.dp))
          .padding(18.dp)
          .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text("CREW & PARK SETTINGS", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
        IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White) }
      }

      OutlinedTextField(
        value = name1,
        onValueChange = { name1 = it.take(12) },
        label = { Text("Player 1 Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(col1), unfocusedBorderColor = Color.White.copy(alpha = 0.35f)),
      )
      ColorChipRow(col1) { col1 = it }

      OutlinedTextField(
        value = name2,
        onValueChange = { name2 = it.take(12) },
        label = { Text("Player 2 Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(col2), unfocusedBorderColor = Color.White.copy(alpha = 0.35f)),
      )
      ColorChipRow(col2) { col2 = it }

      ParkToggleRow(Icons.Filled.VolumeUp, "Sound Effects", SuiteParkPrefs.soundEnabled) { SuiteParkPrefs.toggleSound() }
      ParkToggleRow(Icons.Filled.Vibration, "Haptics & Blind-Tilt Vibrations", SuiteParkPrefs.hapticsEnabled) { SuiteParkPrefs.toggleHaptics() }
      ParkToggleRow(Icons.Filled.WbSunny, "Sunny Line High-Contrast", SuiteParkPrefs.sunnyMode) { SuiteParkPrefs.toggleSunnyMode() }

      Box(
        Modifier
          .fillMaxWidth()
          .height(52.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Color(0xFF38BDF8))
          .clickable {
            SuiteParkPrefs.updateKidCrew(name1, name2, col1, col2)
            SuiteJuiceAudio.playScore()
            onDismiss()
          }
          .testTag("crew_save_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text("SAVE CREW", color = Color(0xFF0F172A), fontWeight = FontWeight.Black, fontSize = 15.sp)
      }
    }
  }
}

@Composable
private fun ColorChipRow(selectedHex: Long, onSelect: (Long) -> Unit) {
  Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    SuiteParkPrefs.jerseyColors.forEach { (label, hex) ->
      val sel = selectedHex == hex
      Box(
        Modifier
          .minimumInteractiveComponentSize()
          .size(34.dp)
          .clip(CircleShape)
          .background(Color(hex))
          .border(if (sel) 3.dp else 1.dp, if (sel) Color.White else Color.Black.copy(alpha = 0.4f), CircleShape)
          .clickable { onSelect(hex) },
      )
    }
  }
}

@Composable
private fun ParkToggleRow(icon: ImageVector, title: String, checked: Boolean, onToggle: () -> Unit) {
  Row(
    Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(Color.White.copy(alpha = 0.06f))
      .clickable { onToggle() }
      .padding(horizontal = 12.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      Icon(icon, contentDescription = title, tint = if (checked) Color(0xFFFACC15) else Color(0xFF94A3B8))
      Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
    Switch(
      checked = checked,
      onCheckedChange = { onToggle() },
      colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0F172A), checkedTrackColor = Color(0xFF4ADE80)),
    )
  }
}
