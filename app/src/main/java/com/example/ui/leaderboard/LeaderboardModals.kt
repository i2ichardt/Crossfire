package com.example.ui.leaderboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.LeaderboardStore
import com.example.model.ArcadeGame
import com.example.model.LeaderboardBannerEvent
import com.example.model.LeaderboardCatalog
import com.example.model.LeaderboardEntry
import com.example.ui.hub.HubCatalog
import com.example.ui.theme.AppStoreGlassIconButton
import com.example.ui.theme.AppStoreGlossyButton
import com.example.ui.theme.AppStoreStudioBackdrop
import com.example.ui.theme.MonoTabularStyle
import com.example.ui.theme.studioBackdropDrawableFor
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class GameCareerSummary(
  val matches: Int,
  val p1Wins: Int,
  val p2Wins: Int,
  val cpuWins: Int,
  val highlightLabel: String,
  val highlightValue: String,
)

private val GoldMedal = Color(0xFFFACC15)
private val SilverMedal = Color(0xFFE2E8F0)
private val BronzeMedal = Color(0xFFFB923C)
private val BoardBgTop = Color(0xFF0B1120)
private val BoardBgBot = Color(0xFF172038)
private val BoardCard = Color(0xFF1E293B)
private val BoardAccent = Color(0xFF38BDF8)

@Composable
fun GameLeaderboardDialog(
  game: ArcadeGame,
  career: GameCareerSummary? = null,
  onPlayGame: (() -> Unit)? = null,
  onDismiss: () -> Unit,
) {
  val entries = LeaderboardStore.entriesFor(game)
  val spec = remember(game) { LeaderboardCatalog.specFor(game) }
  val title = remember(game) { HubCatalog.titleOf(game) }
  val category = remember(game) { HubCatalog.entries[game]?.category?.label ?: "Arcade" }

  var editingNames by remember { mutableStateOf(false) }
  var p1Input by remember { mutableStateOf(LeaderboardStore.p1Name) }
  var p2Input by remember { mutableStateOf(LeaderboardStore.p2Name) }
  var confirmClear by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(0.94f).widthIn(max = 540.dp).fillMaxHeight(0.86f),
      shape = RoundedCornerShape(26.dp),
      color = BoardBgTop,
      border = BorderStroke(1.6.dp, GoldMedal.copy(alpha = 0.72f)),
      shadowElevation = 18.dp,
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        AppStoreStudioBackdrop(
          drawableRes = studioBackdropDrawableFor(game),
          topTint = BoardBgTop,
          bottomTint = BoardBgBot,
          accentGlow = GoldMedal,
          secondaryGlow = BoardAccent,
          imageAlpha = 0.34f,
          animateLights = false,
        )
        Column(
          modifier = Modifier.fillMaxSize().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Box(
                modifier =
                  Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(GoldMedal.copy(alpha = 0.18f))
                    .border(1.5.dp, GoldMedal, CircleShape),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldMedal, modifier = Modifier.size(24.dp))
              }
              Spacer(Modifier.width(12.dp))
              Column {
                Text(
                  title,
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  "$category · ${spec.primaryLabel} LEADERBOARD",
                  style = MonoTabularStyle.copy(fontSize = 10.sp),
                  color = GoldMedal,
                )
              }
            }
            AppStoreGlassIconButton(
              onClick = onDismiss,
              surfaceColor = BoardCard,
              borderColor = GoldMedal,
              modifier = Modifier.testTag("leaderboard_close_button"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Close leaderboard", tint = Color.White)
            }
          }

        // Player Name / Initials Editor Strip
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = BoardCard.copy(alpha = 0.85f),
          border = BorderStroke(1.dp, BoardAccent.copy(alpha = 0.35f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          if (editingNames) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("ARCADE PLAYER TAGS", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = BoardAccent)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                  value = p1Input,
                  onValueChange = { p1Input = it.take(14) },
                  label = { Text("P1 Name") },
                  singleLine = true,
                  modifier = Modifier.weight(1f).testTag("leaderboard_p1_name_input"),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = BoardAccent,
                      unfocusedBorderColor = Color(0xFF475569),
                      focusedTextColor = Color.White,
                      unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                  value = p2Input,
                  onValueChange = { p2Input = it.take(14) },
                  label = { Text("P2 Name") },
                  singleLine = true,
                  modifier = Modifier.weight(1f).testTag("leaderboard_p2_name_input"),
                  colors =
                    OutlinedTextFieldDefaults.colors(
                      focusedBorderColor = Color(0xFFFB7185),
                      unfocusedBorderColor = Color(0xFF475569),
                      focusedTextColor = Color.White,
                      unfocusedTextColor = Color.White,
                    ),
                )
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { editingNames = false }) { Text("Cancel", color = Color(0xFF94A3B8)) }
                Button(
                  onClick = {
                    LeaderboardStore.updatePlayerNames(p1Input, p2Input)
                    editingNames = false
                  },
                  colors = ButtonDefaults.buttonColors(containerColor = GoldMedal, contentColor = Color.Black),
                  modifier = Modifier.testTag("leaderboard_save_names_button"),
                ) {
                  Text("SAVE TAGS", fontWeight = FontWeight.Black)
                }
              }
            }
          } else {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clickable {
                    p1Input = LeaderboardStore.p1Name
                    p2Input = LeaderboardStore.p2Name
                    editingNames = true
                  }
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("P1: ${LeaderboardStore.p1Name}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = BoardAccent)
                Text("·", color = Color(0xFF64748B))
                Text("P2: ${LeaderboardStore.p2Name}", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Color(0xFFFB7185))
              }
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit player tags", tint = GoldMedal, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("EDIT", style = MonoTabularStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = GoldMedal)
              }
            }
          }
        }

        // Career Summary Strip (when available)
        if (career != null && (career.matches > 0 || career.p1Wins > 0 || career.p2Wins > 0 || career.cpuWins > 0)) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(1.dp, Color(0xFF334155)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
              CareerMiniStat("PLAYED", "${career.matches}", Color.White)
              CareerMiniStat("P1 WINS", "${career.p1Wins}", BoardAccent)
              CareerMiniStat("P2 / CPU", "${career.p2Wins}/${career.cpuWins}", Color(0xFFFB7185))
              CareerMiniStat(career.highlightLabel, career.highlightValue, GoldMedal)
            }
          }
        }

        // Top 10 List
        if (entries.isEmpty()) {
          Box(
            modifier =
              Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(BoardCard.copy(alpha = 0.5f))
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(18.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldMedal.copy(alpha = 0.45f), modifier = Modifier.size(54.dp))
              Text(
                "NO HIGH SCORES YET",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = Color.White,
              )
              Text(
                "Finish a match in $title to lock your score onto the Top 10 Leaderboard!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center,
              )
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp),
          ) {
            itemsIndexed(entries, key = { _, e -> e.id }) { idx, entry ->
              LeaderboardRankRow(rank = idx + 1, game = game, entry = entry)
            }
          }
        }

        // Footer Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (entries.isNotEmpty()) {
            if (confirmClear) {
              OutlinedButton(
                onClick = {
                  LeaderboardStore.clearGame(game)
                  confirmClear = false
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFF87171)),
                border = BorderStroke(1.dp, Color(0xFFF87171)),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("leaderboard_confirm_clear"),
              ) {
                Text("CONFIRM RESET", style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold))
              }
            } else {
              IconButton(
                onClick = { confirmClear = true },
                modifier = Modifier.minimumInteractiveComponentSize().testTag("leaderboard_clear_button"),
              ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Reset leaderboard", tint = Color(0xFF94A3B8))
              }
            }
          }
          Spacer(Modifier.weight(1f))
          if (onPlayGame != null) {
            AppStoreGlossyButton(
              onClick = {
                onDismiss()
                onPlayGame()
              },
              accentColor = GoldMedal,
              height = 48.dp,
              cornerRadius = 14.dp,
              modifier = Modifier.testTag("leaderboard_play_button"),
            ) {
              Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black)
              Spacer(Modifier.width(4.dp))
              Text("PLAY", color = Color.Black, fontWeight = FontWeight.Black)
            }
          } else {
            AppStoreGlossyButton(
              onClick = onDismiss,
              accentColor = BoardAccent,
              height = 48.dp,
              cornerRadius = 14.dp,
            ) {
              Text("DONE", color = Color.Black, fontWeight = FontWeight.Black)
            }
          }
        }
      }
      }
    }
  }
}

@Composable
private fun LeaderboardRankRow(rank: Int, game: ArcadeGame, entry: LeaderboardEntry) {
  val rankColor =
    when (rank) {
      1 -> GoldMedal
      2 -> SilverMedal
      3 -> BronzeMedal
      else -> Color(0xFF94A3B8)
    }
  val bg =
    when (rank) {
      1 -> GoldMedal.copy(alpha = 0.14f)
      2 -> SilverMedal.copy(alpha = 0.09f)
      3 -> BronzeMedal.copy(alpha = 0.10f)
      else -> BoardCard.copy(alpha = 0.72f)
    }
  val dateStr =
    remember(entry.timestampMs) {
      if (entry.timestampMs <= 0L) ""
      else SimpleDateFormat("MMM d", Locale.US).format(Date(entry.timestampMs))
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = bg,
    border = BorderStroke(if (rank <= 3) 1.3.dp else 1.dp, rankColor.copy(alpha = if (rank <= 3) 0.75f else 0.22f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(rankColor.copy(alpha = if (rank <= 3) 0.24f else 0.12f))
            .border(1.dp, rankColor, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          "#$rank",
          style = MonoTabularStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
          color = rankColor,
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          entry.playerName,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
          color = Color.White,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        val sub =
          listOf(entry.modeTag, entry.detail, dateStr).filter { it.isNotBlank() }.joinToString(" · ")
        Text(
          sub,
          style = MonoTabularStyle.copy(fontSize = 10.sp),
          color = Color(0xFF94A3B8),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(8.dp))
      Text(
        LeaderboardCatalog.formatScore(game, entry.score),
        style = MonoTabularStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Black),
        color = if (rank == 1) GoldMedal else Color.White,
      )
    }
  }
}

@Composable
private fun CareerMiniStat(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MonoTabularStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Black), color = color)
    Text(label, style = MonoTabularStyle.copy(fontSize = 9.sp), color = Color(0xFF94A3B8))
  }
}

@Composable
fun AllGamesLeaderboardDialog(
  careerProvider: (ArcadeGame) -> GameCareerSummary?,
  onOpenGameBoard: (ArcadeGame) -> Unit,
  onPlayGame: (ArcadeGame) -> Unit,
  onDismiss: () -> Unit,
) {
  var search by remember { mutableStateOf("") }
  var claimedOnly by remember { mutableStateOf(false) }

  @Suppress("UNUSED_VARIABLE")
  val rev = LeaderboardStore.revision
  val allGames = remember { HubCatalog.entries.keys.toList() }
  val filtered =
    remember(search, claimedOnly, rev) {
      val q = search.trim().lowercase()
      allGames.filter { g ->
        val title = HubCatalog.titleOf(g).lowercase()
        val cat = HubCatalog.entries[g]?.category?.label?.lowercase().orEmpty()
        val hasTop = LeaderboardStore.topEntry(g) != null
        (!claimedOnly || hasTop) && (q.isEmpty() || title.contains(q) || cat.contains(q))
      }
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(0.95f).widthIn(max = 600.dp).fillMaxHeight(0.90f),
      shape = RoundedCornerShape(26.dp),
      color = BoardBgTop,
      border = BorderStroke(1.6.dp, GoldMedal.copy(alpha = 0.75f)),
      shadowElevation = 18.dp,
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        AppStoreStudioBackdrop(
          drawableRes = R.drawable.img_studio_arcade_neon_1797419594813,
          topTint = BoardBgTop,
          bottomTint = BoardBgBot,
          accentGlow = GoldMedal,
          secondaryGlow = BoardAccent,
          imageAlpha = 0.34f,
          animateLights = false,
        )
        Column(
          modifier = Modifier.fillMaxSize().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldMedal, modifier = Modifier.size(30.dp))
              Spacer(Modifier.width(10.dp))
              Column {
                Text(
                  "ARCADE HALL OF FAME",
                  style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                  color = Color.White,
                )
                Text(
                  "${LeaderboardStore.totalRecordedGames()}/${allGames.size} BOARDS CLAIMED · ${LeaderboardStore.totalRecordedScores()} SCORES",
                  style = MonoTabularStyle.copy(fontSize = 10.sp),
                  color = GoldMedal,
                )
              }
            }
            AppStoreGlassIconButton(
              onClick = onDismiss,
              surfaceColor = BoardCard,
              borderColor = GoldMedal,
              modifier = Modifier.testTag("hall_of_fame_close"),
            ) {
              Icon(Icons.Filled.Close, contentDescription = "Close Hall of Fame", tint = Color.White)
            }
          }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Filter all ${allGames.size} games") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).testTag("hall_of_fame_search"),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldMedal,
                unfocusedBorderColor = Color(0xFF334155),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedContainerColor = BoardCard.copy(alpha = 0.7f),
                unfocusedContainerColor = BoardCard.copy(alpha = 0.5f),
              ),
          )
          FilterChip(
            selected = claimedOnly,
            onClick = { claimedOnly = !claimedOnly },
            label = { Text("Claimed") },
            leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(16.dp)) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = GoldMedal,
                selectedLabelColor = Color.Black,
                selectedLeadingIconColor = Color.Black,
              ),
          )
        }

        HorizontalDivider(color = Color(0xFF334155))

        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(filtered, key = { it.name }) { game ->
            val top = LeaderboardStore.topEntry(game)
            val career = careerProvider(game)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (top != null) BoardCard else BoardCard.copy(alpha = 0.45f),
              border = BorderStroke(1.dp, if (top != null) GoldMedal.copy(alpha = 0.45f) else Color(0xFF334155)),
              modifier = Modifier.fillMaxWidth().clickable { onOpenGameBoard(game) },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    HubCatalog.titleOf(game),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (top != null) {
                    Text(
                      "#1 ${top.playerName} · ${LeaderboardCatalog.formatScore(game, top.score)}",
                      style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                      color = GoldMedal,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  } else {
                    val hint =
                      if (career != null && career.matches > 0) "Career: ${career.highlightLabel} ${career.highlightValue}"
                      else "Unclaimed · Tap to view"
                    Text(
                      hint,
                      style = MonoTabularStyle.copy(fontSize = 10.sp),
                      color = Color(0xFF94A3B8),
                      maxLines = 1,
                    )
                  }
                }
                IconButton(
                  onClick = { onOpenGameBoard(game) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.EmojiEvents, contentDescription = "Open ${HubCatalog.titleOf(game)} leaderboard", tint = if (top != null) GoldMedal else Color(0xFF64748B))
                }
                IconButton(
                  onClick = {
                    onDismiss()
                    onPlayGame(game)
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${HubCatalog.titleOf(game)}", tint = BoardAccent)
                }
              }
            }
          }
        }
      }
      }
    }
  }
}

@Composable
fun NewHighScoreToastBanner(
  event: LeaderboardBannerEvent?,
  onViewLeaderboard: (ArcadeGame) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(event?.eventId) {
    if (event != null) {
      delay(4800L)
      onDismiss()
    }
  }

  AnimatedVisibility(
    visible = event != null,
    enter = slideInVertically { -it } + fadeIn(),
    exit = slideOutVertically { -it } + fadeOut(),
    modifier = modifier,
  ) {
    event?.let { ev ->
      val accent = if (ev.isNewRecord) GoldMedal else BoardAccent
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0F172A).copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, accent),
        shadowElevation = 12.dp,
        modifier =
          Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .clickable { onViewLeaderboard(ev.game) }
            .testTag("highscore_toast_banner"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              if (ev.isNewRecord) "NEW #1 HIGH SCORE!" else "TOP 10 LEADERBOARD · RANK #${ev.rank}",
              style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
              color = accent,
            )
            Text(
              "${ev.playerName} · ${LeaderboardCatalog.formatScore(ev.game, ev.score)} (${HubCatalog.titleOf(ev.game)})",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Spacer(Modifier.width(8.dp))
          Text(
            "BOARD",
            style = MonoTabularStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Black),
            color = Color.Black,
            modifier =
              Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(accent)
                .padding(horizontal = 8.dp, vertical = 5.dp),
          )
        }
      }
    }
  }
}
