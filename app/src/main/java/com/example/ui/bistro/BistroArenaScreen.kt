package com.example.ui.bistro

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bistro.BistroSnapshot
import com.example.bistro.KitchenItem
import com.example.bistro.OrderTicketSnapshot
import com.example.model.BistroPaletteId
import com.example.model.BistroSettings
import com.example.model.BistroVariant
import com.example.model.GameMode
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import java.util.Locale

@Composable
fun BistroArenaScreen(
  settings: BistroSettings,
  snapshot: BistroSnapshot,
  onP1Grab: (KitchenItem) -> Unit,
  onP1Grill: () -> Unit,
  onP2Grab: (KitchenItem) -> Unit,
  onP2Grill: () -> Unit,
  onP1Chop: (KitchenItem) -> Unit,
  onInteractPass: (isP1: Boolean, slotIndex: Int) -> Unit,
  onAddToPlate: (isP1: Boolean) -> Unit,
  onClearHeldOnly: (isP1: Boolean) -> Unit,
  onClearPlateOnly: () -> Unit,
  onServePlate: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = snapshot.gameMode == GameMode.TWO_PLAYER_LOCAL

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.kitchenFloor, pal.stainless)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    if (isTwoPlayer) {
      TwoPlayerBistroLayout(
        pal = pal,
        snapshot = snapshot,
        onP2Grab = onP2Grab,
        onP2Grill = onP2Grill,
        onP1Chop = onP1Chop,
        onInteractPass = onInteractPass,
        onAddToPlate = onAddToPlate,
        onClearHeldOnly = onClearHeldOnly,
        onClearPlateOnly = onClearPlateOnly,
        onServePlate = onServePlate,
        onPauseClick = onPauseClick,
      )
    } else {
      SinglePlayerBistroLayout(
        pal = pal,
        snapshot = snapshot,
        onP1Grab = onP1Grab,
        onP1Grill = onP1Grill,
        onP1Chop = onP1Chop,
        onAddToPlate = onAddToPlate,
        onClearHeldOnly = onClearHeldOnly,
        onClearPlateOnly = onClearPlateOnly,
        onServePlate = onServePlate,
        onPauseClick = onPauseClick,
      )
    }
  }
}

@Composable
private fun SinglePlayerBistroLayout(
  pal: BistroPaletteId,
  snapshot: BistroSnapshot,
  onP1Grab: (KitchenItem) -> Unit,
  onP1Grill: () -> Unit,
  onP1Chop: (KitchenItem) -> Unit,
  onAddToPlate: (isP1: Boolean) -> Unit,
  onClearHeldOnly: (isP1: Boolean) -> Unit,
  onClearPlateOnly: () -> Unit,
  onServePlate: () -> Unit,
  onPauseClick: () -> Unit,
) {
  val topOrderNeeded =
    snapshot.orders.firstOrNull()?.recipe?.ingredients?.filter { !snapshot.plateItems.contains(it) }?.toSet()
      ?: emptySet()

  Column(
    modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    // 1. TOP SCORE / TIMER HUD BAR (always upright)
    BistroCenterHud(snapshot = snapshot, palette = pal, onPauseClick = onPauseClick)

    // 2. CUSTOMER ORDER TICKETS AT THE TOP (upright, clear ingredient chips + plate checkmarks)
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.Black.copy(alpha = 0.44f))
          .border(1.5.dp, pal.orderGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
          .padding(9.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("CUSTOMER ORDERS (TOP TO SERVE)", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black), color = pal.orderGold)
        if (snapshot.streak > 1) {
          Text("${snapshot.streak}x STREAK!", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black), color = Color(0xFF4ADE80))
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        snapshot.orders.forEach { order ->
          OrderTicketCard(
            ticket = order,
            plateItems = snapshot.plateItems,
            isMatched = snapshot.matchingOrderId == order.id,
            gold = pal.orderGold,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // 3. COMPACT SOUS-CHEF AI STATUS STRIP (upright, no fake disabled buttons!)
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(Color(0xFF0F172A).copy(alpha = 0.78f))
          .border(1.dp, pal.p2Apron.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
          .padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
        Icon(Icons.Filled.SmartToy, contentDescription = null, tint = pal.p2Apron, modifier = Modifier.size(16.dp))
        Text("SOUS-CHEF:", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black), color = pal.p2Apron)
        Text(snapshot.sousChefStatus, style = MonoTabularStyle.copy(fontSize = 11.sp), color = Color.White, maxLines = 1)
      }
      if (snapshot.p2Held != null) {
        Text("Holding ${snapshot.p2Held.chipLabel}", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = pal.orderGold)
      }
    }

    // 4. SHARED ASSEMBLY PLATE (middle, clickable to add held item!)
    AssemblyPlateCard(
      plateItems = snapshot.plateItems,
      canTapToAdd = snapshot.p1Held != null,
      heldItem = snapshot.p1Held,
      plateReady = snapshot.matchingOrderId != null,
      gold = pal.orderGold,
      accent = pal.p1Apron,
      onTapPlate = { onAddToPlate(true) },
      onClearPlate = onClearPlateOnly,
      modifier = Modifier.weight(1f).fillMaxWidth(),
    )

    // 5. YOUR HEAD CHEF STATION (Bottom, upright, full kitchen access in 1P!)
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Color.Black.copy(alpha = 0.54f))
          .border(1.5.dp, pal.p1Apron.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
          .padding(9.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("YOUR KITCHEN DECK", style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = pal.p1Apron)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            "HAND: ${snapshot.p1Held?.chipLabel?.uppercase() ?: "EMPTY"}",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
            color = if (snapshot.p1Held != null) pal.orderGold else Color(0xFF94A3B8),
          )
          if (snapshot.p1Held != null) {
            Box(
              modifier =
                Modifier
                  .minimumInteractiveComponentSize()
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(0xFF334155))
                  .clickable { onClearHeldOnly(true) }
                  .padding(horizontal = 8.dp, vertical = 4.dp)
                  .testTag("bistro_p1_drop_btn"),
              contentAlignment = Alignment.Center,
            ) {
              Text("DROP", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Color.White)
            }
          }
        }
      }

      // Row A: Pantry & Grill (Bun, Grill Patty, Cheese)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        KitchenActionTile(
          title = "BUN",
          sub = if (KitchenItem.BUN in topOrderNeeded) "NEEDED" else "GRAB",
          accent = if (KitchenItem.BUN in topOrderNeeded) pal.orderGold else pal.p2Apron,
          enabled = true,
          testTag = "bistro_p1_bun",
          onClick = { onP1Grab(KitchenItem.BUN) },
          modifier = Modifier.weight(1f),
        )
        KitchenActionTile(
          title =
            when {
              snapshot.grill.ready -> "GRAB PATTY"
              snapshot.grill.activeItem != null -> "GRILLING..."
              else -> "GRILL PATTY"
            },
          sub =
            when {
              snapshot.grill.activeItem != null -> "${(snapshot.grill.progress * 100).toInt()}%"
              KitchenItem.COOKED_PATTY in topOrderNeeded -> "NEEDED"
              else -> "2.0s COOK"
            },
          accent =
            when {
              snapshot.grill.ready -> Color(0xFF4ADE80)
              KitchenItem.COOKED_PATTY in topOrderNeeded -> pal.orderGold
              else -> pal.p2Apron
            },
          enabled = true,
          progress = snapshot.grill.progress,
          testTag = "bistro_p1_grill",
          onClick = onP1Grill,
          modifier = Modifier.weight(1.35f),
        )
        KitchenActionTile(
          title = "CHEESE",
          sub = if (KitchenItem.CHEESE in topOrderNeeded) "NEEDED" else "GRAB",
          accent = if (KitchenItem.CHEESE in topOrderNeeded) pal.orderGold else pal.p2Apron,
          enabled = true,
          testTag = "bistro_p1_cheese",
          onClick = { onP1Grab(KitchenItem.CHEESE) },
          modifier = Modifier.weight(1f),
        )
      }

      // Row B: Chopping Station (Lettuce, Tomato)
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val letActive = snapshot.chopBoard.activeItem == KitchenItem.LETTUCE || snapshot.chopBoard.activeItem == KitchenItem.CHOPPED_LETTUCE
        val tomActive = snapshot.chopBoard.activeItem == KitchenItem.TOMATO || snapshot.chopBoard.activeItem == KitchenItem.CHOPPED_TOMATO
        KitchenActionTile(
          title =
            when {
              letActive && snapshot.chopBoard.ready -> "GRAB LETTUCE"
              letActive -> "CHOPPING..."
              else -> "CHOP LETTUCE"
            },
          sub =
            when {
              letActive -> "${(snapshot.chopBoard.progress * 100).toInt()}%"
              KitchenItem.CHOPPED_LETTUCE in topOrderNeeded -> "NEEDED"
              else -> "PREP"
            },
          accent =
            when {
              letActive && snapshot.chopBoard.ready -> Color(0xFF4ADE80)
              KitchenItem.CHOPPED_LETTUCE in topOrderNeeded -> pal.orderGold
              else -> pal.p1Apron
            },
          enabled = true,
          progress = if (letActive) snapshot.chopBoard.progress else 0f,
          testTag = "bistro_p1_lettuce",
          onClick = { onP1Chop(KitchenItem.LETTUCE) },
          modifier = Modifier.weight(1f),
        )
        KitchenActionTile(
          title =
            when {
              tomActive && snapshot.chopBoard.ready -> "GRAB TOMATO"
              tomActive -> "CHOPPING..."
              else -> "CHOP TOMATO"
            },
          sub =
            when {
              tomActive -> "${(snapshot.chopBoard.progress * 100).toInt()}%"
              KitchenItem.CHOPPED_TOMATO in topOrderNeeded -> "NEEDED"
              else -> "PREP"
            },
          accent =
            when {
              tomActive && snapshot.chopBoard.ready -> Color(0xFF4ADE80)
              KitchenItem.CHOPPED_TOMATO in topOrderNeeded -> pal.orderGold
              else -> pal.p1Apron
            },
          enabled = true,
          progress = if (tomActive) snapshot.chopBoard.progress else 0f,
          testTag = "bistro_p1_tomato",
          onClick = { onP1Chop(KitchenItem.TOMATO) },
          modifier = Modifier.weight(1f),
        )
      }

      // Row C: Add To Plate & Serve Bell
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = { onAddToPlate(true) },
          enabled = snapshot.p1Held != null,
          colors = ButtonDefaults.buttonColors(containerColor = pal.p1Apron, contentColor = Color.Black),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(50.dp).minimumInteractiveComponentSize().testTag("bistro_p1_plate_btn"),
        ) {
          Text(
            if (snapshot.p1Held != null) "ADD ${snapshot.p1Held.chipLabel.uppercase()}" else "ADD TO PLATE",
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            maxLines = 1,
          )
        }
        Button(
          onClick = onServePlate,
          enabled = snapshot.matchingOrderId != null,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (snapshot.matchingOrderId != null) Color(0xFF4ADE80) else pal.orderGold,
              contentColor = Color.Black,
            ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1.25f).height(50.dp).minimumInteractiveComponentSize().testTag("bistro_serve_btn"),
        ) {
          Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
          Text("SERVE!", fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
      }
    }
  }
}

@Composable
private fun TwoPlayerBistroLayout(
  pal: BistroPaletteId,
  snapshot: BistroSnapshot,
  onP2Grab: (KitchenItem) -> Unit,
  onP2Grill: () -> Unit,
  onP1Chop: (KitchenItem) -> Unit,
  onInteractPass: (isP1: Boolean, slotIndex: Int) -> Unit,
  onAddToPlate: (isP1: Boolean) -> Unit,
  onClearHeldOnly: (isP1: Boolean) -> Unit,
  onClearPlateOnly: () -> Unit,
  onServePlate: () -> Unit,
  onPauseClick: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    // TOP STATION: P2 Grill & Bun Chef (rotated 180° for P2 sitting at opposite edge)
    // Includes a compact P2 ticket strip so P2 can read orders right-side-up from P2's side!
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .graphicsLayer { rotationZ = 180f }
          .clip(RoundedCornerShape(14.dp))
          .background(Color.Black.copy(alpha = 0.48f))
          .border(1.5.dp, pal.p2Apron.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
          .padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("CHEF P2 (GRILL & PANTRY)", style = ScoreboardDisplayStyle.copy(fontSize = 12.sp), color = pal.p2Apron)
        Text(
          "HAND: ${snapshot.p2Held?.chipLabel?.uppercase() ?: "EMPTY"}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = pal.orderGold,
        )
      }
      // P2-oriented quick order summary so P2 never has to read upside-down tickets
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        snapshot.orders.take(2).forEach { ord ->
          val missing = ord.recipe.ingredients.filter { !snapshot.plateItems.contains(it) }
          Text(
            "${ord.recipe.title}: ${if (missing.isEmpty()) "READY!" else missing.joinToString("+") { it.chipLabel }}",
            style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = if (missing.isEmpty()) Color(0xFF4ADE80) else Color(0xFFE2E8F0),
            maxLines = 1,
            modifier =
              Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF0F172A))
                .padding(horizontal = 6.dp, vertical = 3.dp),
          )
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        KitchenActionTile(
          title = "BUN",
          sub = "GRAB",
          accent = pal.p2Apron,
          enabled = true,
          testTag = "bistro_p2_bun",
          onClick = { onP2Grab(KitchenItem.BUN) },
          modifier = Modifier.weight(1f),
        )
        KitchenActionTile(
          title =
            when {
              snapshot.grill.ready -> "GRAB PATTY"
              snapshot.grill.activeItem != null -> "SIZZLING..."
              else -> "GRILL PATTY"
            },
          sub = if (snapshot.grill.activeItem != null) "${(snapshot.grill.progress * 100).toInt()}%" else "2.0s COOK",
          accent = if (snapshot.grill.ready) Color(0xFF4ADE80) else pal.orderGold,
          enabled = true,
          progress = snapshot.grill.progress,
          testTag = "bistro_p2_grill",
          onClick = onP2Grill,
          modifier = Modifier.weight(1.3f),
        )
        KitchenActionTile(
          title = "CHEESE",
          sub = "GRAB",
          accent = pal.p2Apron,
          enabled = true,
          testTag = "bistro_p2_cheese",
          onClick = { onP2Grab(KitchenItem.CHEESE) },
          modifier = Modifier.weight(1f),
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(
          onClick = { onAddToPlate(false) },
          enabled = snapshot.p2Held != null,
          colors = ButtonDefaults.buttonColors(containerColor = pal.p2Apron, contentColor = Color.Black),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1.3f).height(48.dp).minimumInteractiveComponentSize().testTag("bistro_p2_plate_btn"),
        ) {
          Text("TO PLATE", fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
        Button(
          onClick = { onInteractPass(false, 0) },
          colors = ButtonDefaults.buttonColors(containerColor = pal.counterWood, contentColor = Color.White),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(48.dp).minimumInteractiveComponentSize(),
        ) {
          Text("PASS A", fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
        Button(
          onClick = { onClearHeldOnly(false) },
          enabled = snapshot.p2Held != null,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = Color.White),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(0.8f).height(48.dp).minimumInteractiveComponentSize(),
        ) {
          Text("DROP", fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
      }
    }

    // CENTER HUD & SHARED ORDER TICKETS / PASS COUNTER / PLATE
    BistroCenterHud(snapshot = snapshot, palette = pal, onPauseClick = onPauseClick)

    Column(
      modifier =
        Modifier
          .weight(1f)
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.Black.copy(alpha = 0.40f))
          .border(2.dp, pal.orderGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
          .padding(8.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        snapshot.orders.forEach { order ->
          OrderTicketCard(
            ticket = order,
            plateItems = snapshot.plateItems,
            isMatched = snapshot.matchingOrderId == order.id,
            gold = pal.orderGold,
            modifier = Modifier.weight(1f),
          )
        }
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        snapshot.passSlots.forEachIndexed { idx, slotItem ->
          Box(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .background(pal.counterWood.copy(alpha = 0.72f))
                .border(1.dp, pal.orderGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .clickable { onInteractPass(true, idx) }
                .padding(vertical = 6.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              "PASS ${if (idx == 0) "A" else "B"}: ${slotItem?.chipLabel?.uppercase() ?: "EMPTY"}",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = Color.White,
            )
          }
        }
      }

      AssemblyPlateCard(
        plateItems = snapshot.plateItems,
        canTapToAdd = snapshot.p1Held != null,
        heldItem = snapshot.p1Held,
        plateReady = snapshot.matchingOrderId != null,
        gold = pal.orderGold,
        accent = pal.p1Apron,
        onTapPlate = { onAddToPlate(true) },
        onClearPlate = onClearPlateOnly,
        modifier = Modifier.fillMaxWidth(),
      )
    }

    // BOTTOM STATION: P1 Chopping Board, Plating & Serve Bell
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.Black.copy(alpha = 0.50f))
          .border(1.5.dp, pal.p1Apron.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
          .padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("CHEF P1 (VEGGIES & SERVE)", style = ScoreboardDisplayStyle.copy(fontSize = 12.sp), color = pal.p1Apron)
        Text(
          "HAND: ${snapshot.p1Held?.chipLabel?.uppercase() ?: "EMPTY"}",
          style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
          color = pal.orderGold,
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val letActive = snapshot.chopBoard.activeItem == KitchenItem.LETTUCE || snapshot.chopBoard.activeItem == KitchenItem.CHOPPED_LETTUCE
        val tomActive = snapshot.chopBoard.activeItem == KitchenItem.TOMATO || snapshot.chopBoard.activeItem == KitchenItem.CHOPPED_TOMATO
        KitchenActionTile(
          title =
            when {
              letActive && snapshot.chopBoard.ready -> "GRAB LETTUCE"
              letActive -> "CHOPPING..."
              else -> "CHOP LETTUCE"
            },
          sub = if (letActive) "${(snapshot.chopBoard.progress * 100).toInt()}%" else "PREP",
          accent = if (letActive && snapshot.chopBoard.ready) Color(0xFF4ADE80) else pal.p1Apron,
          enabled = true,
          progress = if (letActive) snapshot.chopBoard.progress else 0f,
          testTag = "bistro_p1_lettuce",
          onClick = { onP1Chop(KitchenItem.LETTUCE) },
          modifier = Modifier.weight(1f),
        )
        KitchenActionTile(
          title =
            when {
              tomActive && snapshot.chopBoard.ready -> "GRAB TOMATO"
              tomActive -> "CHOPPING..."
              else -> "CHOP TOMATO"
            },
          sub = if (tomActive) "${(snapshot.chopBoard.progress * 100).toInt()}%" else "PREP",
          accent = if (tomActive && snapshot.chopBoard.ready) Color(0xFF4ADE80) else pal.p1Apron,
          enabled = true,
          progress = if (tomActive) snapshot.chopBoard.progress else 0f,
          testTag = "bistro_p1_tomato",
          onClick = { onP1Chop(KitchenItem.TOMATO) },
          modifier = Modifier.weight(1f),
        )
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Button(
          onClick = { onAddToPlate(true) },
          enabled = snapshot.p1Held != null,
          colors = ButtonDefaults.buttonColors(containerColor = pal.p1Apron, contentColor = Color.Black),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).height(48.dp).minimumInteractiveComponentSize().testTag("bistro_p1_plate_btn"),
        ) {
          Text("TO PLATE", fontWeight = FontWeight.Black, fontSize = 12.sp)
        }
        Button(
          onClick = onServePlate,
          enabled = snapshot.matchingOrderId != null,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = if (snapshot.matchingOrderId != null) Color(0xFF4ADE80) else pal.orderGold,
              contentColor = Color.Black,
            ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1.35f).height(48.dp).minimumInteractiveComponentSize().testTag("bistro_serve_btn"),
        ) {
          Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
          Text("SERVE!", fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        Button(
          onClick = { onClearHeldOnly(true) },
          enabled = snapshot.p1Held != null,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = Color.White),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(0.75f).height(48.dp).minimumInteractiveComponentSize(),
        ) {
          Text("DROP", fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
      }
    }
  }
}

@Composable
private fun BistroCenterHud(
  snapshot: BistroSnapshot,
  palette: BistroPaletteId,
  onPauseClick: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color.Black.copy(alpha = 0.62f))
        .border(1.dp, palette.orderGold.copy(alpha = 0.50f), RoundedCornerShape(12.dp))
        .padding(horizontal = 10.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    val badge =
      if (snapshot.variant == BistroVariant.DINNER_RUSH) {
        "${String.format(Locale.US, "%.0fs", snapshot.timeLeftSec)} · ${snapshot.score} PTS"
      } else {
        "${snapshot.ordersServed}/${snapshot.targetOrders} · ${snapshot.score} PTS"
      }
    Text(badge, style = ScoreboardDisplayStyle.copy(fontSize = 14.sp), color = palette.orderGold)
    Text(
      snapshot.statusBanner,
      style = MonoTabularStyle.copy(fontSize = 10.sp),
      color = Color(0xFFE2E8F0),
      maxLines = 1,
      modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = onPauseClick,
      modifier = Modifier.minimumInteractiveComponentSize().testTag("bistro_pause_btn"),
    ) {
      Icon(Icons.Filled.Pause, contentDescription = "Pause Bistro Crew", tint = Color.White)
    }
  }
}

@Composable
private fun OrderTicketCard(
  ticket: OrderTicketSnapshot,
  plateItems: List<KitchenItem>,
  isMatched: Boolean,
  gold: Color,
  modifier: Modifier = Modifier,
) {
  val frac = (ticket.timeLeftSec / ticket.maxTimeSec).coerceIn(0f, 1f)
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .background(if (isMatched) Color(0xFF14532D) else Color(0xFF0F172A))
        .border(1.5.dp, if (isMatched) Color(0xFF4ADE80) else gold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
        .padding(7.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(ticket.recipe.title, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Black), color = gold, maxLines = 1)
    LinearProgressIndicator(
      progress = { frac },
      color = if (frac < 0.3f) Color(0xFFF87171) else Color(0xFF4ADE80),
      trackColor = Color(0xFF334155),
      modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
    )
    ticket.recipe.ingredients.forEach { ing ->
      val onPlate = plateItems.contains(ing)
      val dotColor = ingredientColor(ing)
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(if (onPlate) Color(0xFF14532D).copy(alpha = 0.75f) else Color(0xFF1E293B))
            .padding(horizontal = 5.dp, vertical = 2.dp),
      ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(dotColor))
        Text(
          ing.chipLabel,
          style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = if (onPlate) FontWeight.Black else FontWeight.SemiBold),
          color = if (onPlate) Color(0xFF4ADE80) else Color.White,
          maxLines = 1,
          modifier = Modifier.weight(1f),
        )
        if (onPlate) {
          Icon(Icons.Filled.Check, contentDescription = "On plate", tint = Color(0xFF4ADE80), modifier = Modifier.size(10.dp))
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssemblyPlateCard(
  plateItems: List<KitchenItem>,
  canTapToAdd: Boolean,
  heldItem: KitchenItem?,
  plateReady: Boolean,
  gold: Color,
  accent: Color,
  onTapPlate: () -> Unit,
  onClearPlate: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(14.dp))
        .background(if (plateReady) Color(0xFF14532D) else Color(0xFF1E293B).copy(alpha = 0.92f))
        .border(
          width = 2.dp,
          color =
            when {
              plateReady -> Color(0xFF4ADE80)
              canTapToAdd -> accent
              else -> Color.White.copy(alpha = 0.35f)
            },
          shape = RoundedCornerShape(14.dp),
        )
        .clickable(enabled = canTapToAdd, onClick = onTapPlate)
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text(
        when {
          plateReady -> "DISH READY — TAP SERVE!"
          canTapToAdd && heldItem != null -> "PLATE (TAP TO ADD ${heldItem.chipLabel.uppercase()})"
          else -> "SHARED ASSEMBLY PLATE"
        },
        style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
        color = if (plateReady) Color(0xFF4ADE80) else gold,
      )
      if (plateItems.isNotEmpty()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier =
            Modifier
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .background(Color.Black.copy(alpha = 0.4f))
              .clickable(onClick = onClearPlate)
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("bistro_clear_plate_btn"),
        ) {
          Icon(Icons.Filled.DeleteOutline, contentDescription = "Clear plate", tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(3.dp))
          Text("CLEAR", style = MonoTabularStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold), color = Color(0xFFFCA5A5))
        }
      }
    }

    if (plateItems.isEmpty()) {
      Text(
        "Plate is empty — tap an ingredient below, then tap ADD TO PLATE (or tap here).",
        style = MonoTabularStyle.copy(fontSize = 11.sp),
        color = Color(0xFF94A3B8),
      )
    } else {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        plateItems.forEach { item ->
          val col = ingredientColor(item)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier =
              Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(Color(0xFF0F172A))
                .border(1.dp, col.copy(alpha = 0.8f), RoundedCornerShape(9.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp),
          ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(col))
            Text(item.chipLabel, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color.White)
          }
        }
      }
    }
  }
}

@Composable
private fun KitchenActionTile(
  title: String,
  sub: String,
  accent: Color,
  enabled: Boolean,
  progress: Float = 0f,
  testTag: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .background(Color(0xFF1E293B))
        .border(1.5.dp, accent.copy(alpha = if (enabled) 0.85f else 0.35f), RoundedCornerShape(10.dp))
        .clickable(enabled = enabled, onClick = onClick)
        .padding(horizontal = 8.dp, vertical = 7.dp)
        .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Text(title, style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black), color = accent, maxLines = 1)
    if (progress > 0f) {
      LinearProgressIndicator(
        progress = { progress },
        color = accent,
        trackColor = Color(0xFF0F172A),
        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
      )
    } else {
      Text(sub, style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFFCBD5E1))
    }
  }
}

private fun ingredientColor(item: KitchenItem): Color =
  when (item) {
    KitchenItem.BUN -> Color(0xFFF59E0B)
    KitchenItem.RAW_PATTY, KitchenItem.COOKED_PATTY -> Color(0xFFB45309)
    KitchenItem.CHEESE -> Color(0xFFFDE047)
    KitchenItem.LETTUCE, KitchenItem.CHOPPED_LETTUCE -> Color(0xFF4ADE80)
    KitchenItem.TOMATO, KitchenItem.CHOPPED_TOMATO -> Color(0xFFEF4444)
  }
