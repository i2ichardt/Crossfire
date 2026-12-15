package com.example.ui.kingguard

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kingguard.KingEnemyKind
import com.example.kingguard.KingGuardEngine
import com.example.kingguard.KingGuardSnapshot
import com.example.kingguard.KingUpgradeType
import com.example.model.GameMode
import com.example.model.KingGuardSettings
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import com.example.ui.hub.HubPreferences
import com.example.ui.retro.RetroArtToggleChip
import com.example.ui.retro.SpriteArtStyle
import com.example.ui.retro.drawAnimatedRunnerSprite
import com.example.ui.retro.drawCrispSpriteCentered
import com.example.ui.retro.rememberRetroSpriteAtlas
import com.example.ui.textures.PbrMaterialKind
import com.example.ui.textures.drawPbrBeveledBlock
import com.example.ui.textures.drawPbrSphere
import com.example.ui.textures.drawPbrTiledSurface
import com.example.ui.textures.rememberPbrMaterials
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.ScoreboardDisplayStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun KingGuardArenaScreen(
  settings: KingGuardSettings,
  snapshot: KingGuardSnapshot,
  onKnightInput: (isP1: Boolean, dx: Float, dy: Float) -> Unit,
  onPickUpgrade: (Int) -> Unit,
  onPauseClick: () -> Unit,
) {
  val pal = settings.paletteId
  val isTwoPlayer = settings.gameMode == GameMode.TWO_PLAYER_LOCAL
  val pbr = rememberPbrMaterials()
  val artStyle = HubPreferences.spriteArtStyle
  val sprites = rememberRetroSpriteAtlas()

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Brush.verticalGradient(listOf(pal.courtyardBg, pal.wallStone)))
        .windowInsetsPadding(WindowInsets.safeDrawing),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().widthIn(max = 580.dp).padding(horizontal = 10.dp, vertical = 6.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // TOP DECK: P2 Co-Op Joystick (rotated 180 deg) OR AI Partner + King HP Banner
      if (isTwoPlayer) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .graphicsLayer { rotationZ = 180f }
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.50f))
              .border(1.5.dp, pal.p2Hero.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("PLAYER 2 KNIGHT (AUTO-ATTACK)", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = pal.p2Hero)
            Text("WAVE ${snapshot.waveNumber} · KILLS ${snapshot.killsTotal} · SCORE ${snapshot.score}", style = ScoreboardDisplayStyle.copy(fontSize = 13.sp), color = Color.White)
          }
          KnightThumbStick(
            accent = pal.p2Hero,
            onMove = { dx, dy -> onKnightInput(false, -dx, -dy) },
            testTag = "king_p2_stick",
          )
        }
      } else {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.52f))
              .border(1.5.dp, pal.kingGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("CO-OP ALLY AI · ${settings.cpuDifficulty.displayName.uppercase()}", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = pal.p2Hero)
            Text(
              "WAVE ${snapshot.waveNumber}${if (snapshot.targetWaves < 100) "/${snapshot.targetWaves}" else ""} · SCORE ${snapshot.score}",
              style = ScoreboardDisplayStyle.copy(fontSize = 14.sp),
              color = Color.White,
            )
          }
          IconButton(
            onClick = onPauseClick,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("king_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause King's Vanguard", tint = Color.White)
          }
        }
      }

      // KING HP & UPGRADE KILL METER BAR
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
            Text("KING HP ${snapshot.kingHp}/${snapshot.kingMaxHp}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color.White)
            if (snapshot.kingShield > 0) {
              Icon(Icons.Filled.Shield, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(13.dp))
              Text("+${snapshot.kingShield}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color(0xFF38BDF8))
            }
          }
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              "LV ${snapshot.upgradeLevel} · ${snapshot.killsTowardUpgrade}/${snapshot.killsNeededForUpgrade}",
              style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
              color = pal.kingGold,
            )
            RetroArtToggleChip(accent = pal.kingGold)
          }
        }
        LinearProgressIndicator(
          progress = { (snapshot.kingHp.toFloat() / snapshot.kingMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
          color = if (snapshot.kingHp > 35) Color(0xFF22C55E) else Color(0xFFEF4444),
          trackColor = Color(0xFF334155),
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
        )
        LinearProgressIndicator(
          progress = { (snapshot.killsTowardUpgrade.toFloat() / snapshot.killsNeededForUpgrade.coerceAtLeast(1)).coerceIn(0f, 1f) },
          color = pal.kingGold,
          trackColor = Color(0xFF1E293B),
          modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
        )
      }

      // CASTLE COURTYARD ARENA CANVAS
      Box(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(
          modifier =
            Modifier
              .aspectRatio(KingGuardEngine.ARENA_W / KingGuardEngine.ARENA_H)
              .fillMaxSize()
              .clip(RoundedCornerShape(18.dp))
              .border(2.5.dp, pal.wallStone, RoundedCornerShape(18.dp))
              .testTag("king_arena_canvas"),
        ) {
          val w = size.width
          val h = size.height
          val sx = w / KingGuardEngine.ARENA_W
          val sy = h / KingGuardEngine.ARENA_H

          // 1. PBR Medieval Cobblestone Courtyard Floor
          drawPbrTiledSurface(
            materials = pbr,
            kind = PbrMaterialKind.STONE,
            tintColor = pal.courtyardBg,
            tintAlpha = 0.44f,
            keyLightStrength = 0.20f,
            aoVignetteStrength = 0.42f,
          )
          val tileCols = 8
          val tileRows = 9
          val tw = w / tileCols
          val th = h / tileRows
          for (r in 0 until tileRows) {
            for (c in 0 until tileCols) {
              if ((r + c) % 2 == 0) {
                drawRect(pal.turfAlt.copy(alpha = 0.25f), Offset(c * tw, r * th), Size(tw, th))
              }
            }
          }

          // Castle outer rampart rim + 4 siege breach gates
          drawRect(pal.wallStone, Offset.Zero, size, style = Stroke(width = 16f))
          drawRect(Color.White.copy(alpha = 0.18f), Offset(8f, 8f), Size(w - 16f, h - 16f), style = Stroke(width = 2.5f))
          drawRect(Color.Black.copy(alpha = 0.65f), Offset(w * 0.42f, 0f), Size(w * 0.16f, 14f))
          drawRect(Color.Black.copy(alpha = 0.65f), Offset(w * 0.42f, h - 14f), Size(w * 0.16f, 14f))
          drawRect(Color.Black.copy(alpha = 0.65f), Offset(0f, h * 0.43f), Size(14f, h * 0.14f))
          drawRect(Color.Black.copy(alpha = 0.65f), Offset(w - 14f, h * 0.43f), Size(14f, h * 0.14f))

          // 2. Central PBR Castle Keep & The King on Throne
          val kc = Offset(KingGuardEngine.KING_X * sx, KingGuardEngine.KING_Y * sy)
          val kr = KingGuardEngine.THRONE_RADIUS * sx
          drawPbrSphere(
            center = kc,
            radius = kr,
            baseColor = if (snapshot.kingHitFlash > 0f) Color(0xFFEF4444) else pal.keepColor,
            metallic = false,
            rimColor = pal.kingGold,
          )
          drawCircle(pal.kingGold, kr, kc, style = Stroke(width = 5f))
          // Castle battlements (4 3D stone turrets around Keep)
          for (i in 0 until 4) {
            val ang = (PI / 4.0 + i * PI / 2.0)
            val bx = kc.x + cos(ang).toFloat() * kr * 0.88f
            val by = kc.y + sin(ang).toFloat() * kr * 0.88f
            drawPbrSphere(
              center = Offset(bx, by),
              radius = kr * 0.25f,
              baseColor = pal.wallStone,
              metallic = true,
              rimColor = pal.kingGold,
            )
          }
          // King Robes + Gleaming Gold Crown icon
          drawPbrSphere(center = kc, radius = kr * 0.42f, baseColor = Color(0xFF7C3AED), metallic = false, showShadow = false)
          val crown = Path().apply {
            val cr = kr * 0.36f
            moveTo(kc.x - cr, kc.y + cr * 0.35f)
            lineTo(kc.x - cr * 1.1f, kc.y - cr * 0.55f)
            lineTo(kc.x - cr * 0.45f, kc.y - cr * 0.05f)
            lineTo(kc.x, kc.y - cr * 0.75f)
            lineTo(kc.x + cr * 0.45f, kc.y - cr * 0.05f)
            lineTo(kc.x + cr * 1.1f, kc.y - cr * 0.55f)
            lineTo(kc.x + cr, kc.y + cr * 0.35f)
            close()
          }
          drawPath(crown, pal.kingGold)

          // 3. Auto Sword Slashes
          for (sl in snapshot.slashes) {
            val sc = Offset(sl.x * sx, sl.y * sy)
            val sr = sl.radius * sx
            val col = (if (sl.isP1) pal.p1Hero else pal.p2Hero).copy(alpha = sl.alpha * 0.58f)
            val startDeg = Math.toDegrees(sl.angleRad.toDouble()).toFloat() - 55f
            drawArc(
              color = col,
              startAngle = startDeg,
              sweepAngle = 110f,
              useCenter = false,
              topLeft = Offset(sc.x - sr * 0.75f, sc.y - sr * 0.75f),
              size = Size(sr * 1.5f, sr * 1.5f),
              style = Stroke(width = 14f, cap = StrokeCap.Round),
            )
          }

          // 4. Chain Lightning Arcs
          for (lt in snapshot.lightnings) {
            val p1 = Offset(lt.x1 * sx, lt.y1 * sy)
            val p2 = Offset(lt.x2 * sx, lt.y2 * sy)
            val mid = Offset((p1.x + p2.x) * 0.5f + 10f, (p1.y + p2.y) * 0.5f - 8f)
            val zapColor = Color(0xFFC084FC).copy(alpha = lt.alpha)
            drawLine(zapColor, p1, mid, strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(zapColor, mid, p2, strokeWidth = 5f, cap = StrokeCap.Round)
          }

          // 5. Crossbow & Ballista Bolts
          for (b in snapshot.bolts) {
            val bc = Offset(b.x * sx, b.y * sy)
            drawCircle(if (b.isGold) pal.kingGold else Color(0xFFE0F2FE), 7.5f, bc)
          }

          // 6. Marching Enemies (Animated 8-bit/16-bit sprites or 3D PBR Spheres) + HP mini-bars
          for (e in snapshot.enemies) {
            val ec = Offset(e.x * sx, e.y * sy)
            val er = e.kind.radius * sx
            val eCol =
              if (e.hitFlash > 0f) Color.White
              else when (e.kind) {
                KingEnemyKind.GOBLIN -> Color(0xFF4ADE80)
                KingEnemyKind.SKELETON -> Color(0xFFE2E8F0)
                KingEnemyKind.ORC_BRUTE -> pal.enemyRed
                KingEnemyKind.WARLORD -> Color(0xFFC026D3)
              }
            if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
              val bmp =
                when (e.kind) {
                  KingEnemyKind.GOBLIN, KingEnemyKind.ORC_BRUTE -> sprites.mushroom(artStyle)
                  KingEnemyKind.SKELETON, KingEnemyKind.WARLORD -> sprites.alien(artStyle)
                }
              val stepPhase = (e.x + e.y) * 26f
              val flipX = if (((stepPhase.toInt() % 2) + 2) % 2 == 0) 1f else -1f
              val bob = -abs(sin(stepPhase)) * er * 0.28f
              val tintFilter =
                if (e.hitFlash > 0f) ColorFilter.tint(Color.White, BlendMode.SrcAtop)
                else ColorFilter.tint(eCol.copy(alpha = 0.55f), BlendMode.SrcAtop)
              drawCrispSpriteCentered(
                bitmap = bmp,
                center = Offset(ec.x, ec.y + bob),
                widthPx = er * 2.55f,
                scaleX = flipX,
                colorFilter = tintFilter,
              )
            } else {
              drawPbrSphere(
                center = ec,
                radius = er,
                baseColor = eCol,
                metallic = e.kind == KingEnemyKind.WARLORD,
                rimColor = if (e.kind == KingEnemyKind.WARLORD) pal.kingGold else Color(0xFF0F172A),
              )
            }
            // Enemy mini HP bar
            if (e.hp < e.maxHp) {
              val bw = er * 2.2f
              val pct = (e.hp / e.maxHp).coerceIn(0f, 1f)
              drawRect(Color.Black.copy(alpha = 0.7f), Offset(ec.x - bw * 0.5f, ec.y - er - 9f), Size(bw, 4.5f))
              drawRect(Color(0xFFEF4444), Offset(ec.x - bw * 0.5f, ec.y - er - 9f), Size(bw * pct, 4.5f))
            }
          }

          // 7. Co-Op Vanguard Knights + Orbiting Paladin Shields
          for (hero in snapshot.heroes) {
            val hc = Offset(hero.x * sx, hero.y * sy)
            val hr = KingGuardEngine.HERO_RADIUS * sx
            val hCol = if (hero.isP1) pal.p1Hero else pal.p2Hero

            // Auto-attack aura ring
            drawCircle(hCol.copy(alpha = 0.18f), hr * 2.2f, hc, style = Stroke(2f))
            if (artStyle != SpriteArtStyle.VECTOR_CLASSIC) {
              drawAnimatedRunnerSprite(
                animSet = sprites.runner(artStyle, hero.isP1),
                centerX = hc.x,
                feetY = hc.y + hr * 1.15f,
                spriteSize = hr * 3.05f,
                walkPhase = (hero.x + hero.y) * 24f,
                isMoving = true,
                isAirborne = false,
                facingLeft = cos(hero.facingAngleRad) < 0f,
              )
            } else {
              drawPbrSphere(center = hc, radius = hr, baseColor = hCol, metallic = true, rimColor = Color.White)
            }
            val swordTip = Offset(hc.x + cos(hero.facingAngleRad) * hr * 1.65f, hc.y + sin(hero.facingAngleRad) * hr * 1.65f)
            drawLine(Color(0xFF0F172A), hc + Offset(1.5f, 2f), swordTip + Offset(1.5f, 2f), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(Color(0xFFF8FAFC), hc, swordTip, strokeWidth = 4.5f, cap = StrokeCap.Round)

            // Orbiting PBR Paladin Shields
            val sc = snapshot.shieldCountPerHero
            if (sc > 0) {
              val orbitR = 0.095f * sx
              for (i in 0 until sc) {
                val a = hero.shieldOrbAngleRad + i * (2f * PI.toFloat() / sc)
                val ox = hc.x + cos(a.toDouble()).toFloat() * orbitR
                val oy = hc.y + sin(a.toDouble()).toFloat() * orbitR
                drawPbrSphere(center = Offset(ox, oy), radius = 9f, baseColor = Color(0xFF34D399), metallic = true)
              }
            }
          }
        }

        // Pause button floating cleanly at right rim when 2P Co-Op uses top bar
        if (isTwoPlayer) {
          IconButton(
            onClick = onPauseClick,
            modifier =
              Modifier
                .align(Alignment.CenterEnd)
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.65f))
                .border(1.5.dp, pal.kingGold, CircleShape)
                .testTag("king_pause_btn"),
          ) {
            Icon(Icons.Filled.Pause, contentDescription = "Pause King's Vanguard", tint = Color.White)
          }
        }

        // Wave Banner Flash
        if (snapshot.waveBannerSec > 0.02f && !snapshot.upgradeDraftActive) {
          Box(
            modifier =
              Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.85f))
                .border(1.5.dp, pal.kingGold, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 7.dp),
          ) {
            Text(snapshot.statusBanner, style = ScoreboardDisplayStyle.copy(fontSize = 15.sp), color = pal.kingGold)
          }
        }

        // PICK 1 OF 3 UPGRADES OVERLAY!
        if (snapshot.upgradeDraftActive && snapshot.draftOptions.isNotEmpty()) {
          UpgradeDraftOverlay(
            pickerLabel = if (!isTwoPlayer || snapshot.draftPickerIsP1) "TEAM UPGRADE" else "P2 KNIGHT PICK",
            options = snapshot.draftOptions,
            goldColor = pal.kingGold,
            bgColor = pal.courtyardBg,
            onPickUpgrade = onPickUpgrade,
          )
        }
      }

      // BOTTOM DECK: P1 Co-Op Knight Joystick
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.5.dp, pal.p1Hero.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("PLAYER 1 KNIGHT (AUTO-ATTACK)", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = pal.p1Hero)
          Text(
            "STEER TO ENGAGE — BLADES FIRE AUTOMATICALLY!",
            style = MonoTabularStyle.copy(fontSize = 10.sp),
            color = Color(0xFFCBD5E1),
            maxLines = 1,
          )
        }
        KnightThumbStick(
          accent = pal.p1Hero,
          onMove = { dx, dy -> onKnightInput(true, dx, dy) },
          testTag = "king_p1_stick",
        )
      }
    }
  }
}

@Composable
private fun UpgradeDraftOverlay(
  pickerLabel: String,
  options: List<KingUpgradeType>,
  goldColor: Color,
  bgColor: Color,
  onPickUpgrade: (Int) -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.78f))
        .padding(12.dp)
        .testTag("king_upgrade_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .widthIn(max = 420.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(bgColor)
          .border(2.dp, goldColor, RoundedCornerShape(20.dp))
          .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = goldColor, modifier = Modifier.size(20.dp))
        Text("$pickerLabel · PICK 1 OF 3", style = ScoreboardDisplayStyle.copy(fontSize = 16.sp), color = goldColor)
      }
      options.forEachIndexed { idx, opt ->
        val accent = Color(opt.accentHex)
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.Black.copy(alpha = 0.45f))
              .border(1.5.dp, accent, RoundedCornerShape(14.dp))
              .clickable { onPickUpgrade(idx) }
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("king_upgrade_opt_$idx"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(opt.title.uppercase(), style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(opt.description, style = MaterialTheme.typography.bodySmall, color = Color(0xFFE2E8F0))
          }
          Spacer(Modifier.size(8.dp))
          Box(
            modifier =
              Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent.copy(alpha = 0.22f))
                .border(1.dp, accent, RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
          ) {
            Text(opt.badge, style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = accent)
          }
        }
      }
    }
  }
}

@Composable
private fun KnightThumbStick(
  accent: Color,
  onMove: (Float, Float) -> Unit,
  testTag: String,
) {
  var knobOffset by remember { mutableStateOf(Offset.Zero) }
  val latestMove by rememberUpdatedState(onMove)

  Box(
    modifier =
      Modifier
        .size(64.dp)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.08f))
        .border(1.5.dp, accent.copy(alpha = 0.75f), CircleShape)
        .testTag(testTag)
        .pointerInput(Unit) {
          val maxR = size.width * 0.36f
          detectDragGestures(
            onDragStart = { offset ->
              val c = Offset(size.width / 2f, size.height / 2f)
              val d = offset - c
              val len = hypot(d.x, d.y).coerceAtLeast(1f)
              val clamped = if (len > maxR) d * (maxR / len) else d
              knobOffset = clamped
              latestMove(clamped.x / maxR, clamped.y / maxR)
            },
            onDrag = { change, _ ->
              change.consume()
              val c = Offset(size.width / 2f, size.height / 2f)
              val d = change.position - c
              val len = hypot(d.x, d.y).coerceAtLeast(1f)
              val clamped = if (len > maxR) d * (maxR / len) else d
              knobOffset = clamped
              latestMove(clamped.x / maxR, clamped.y / maxR)
            },
            onDragEnd = {
              knobOffset = Offset.Zero
              latestMove(0f, 0f)
            },
            onDragCancel = {
              knobOffset = Offset.Zero
              latestMove(0f, 0f)
            },
          )
        },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(accent, radius = 14.dp.toPx(), center = center + knobOffset)
    }
  }
}
