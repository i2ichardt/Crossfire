package com.example.suite.board

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ArcadeGame
import com.example.model.MatchScreen
import com.example.suite.SuiteArenaHudBar
import com.example.suite.SuiteFrameLoop
import com.example.suite.SuiteLobbyScreen
import com.example.suite.SuiteMode
import com.example.suite.SuiteModeOption
import com.example.suite.SuitePauseOverlay
import com.example.suite.SuiteResultOverlay
import com.example.suite.SuiteStatsStore
import kotlin.math.abs
import kotlin.random.Random

private val WORD_BANK =
  setOf(
    "ACE", "ACT", "ADD", "AGE", "AID", "AIM", "AIR", "ALE", "ANT", "ANY", "APE", "ARC", "ARE", "ARM", "ART", "ASH", "ATE",
    "BAD", "BAG", "BAN", "BAR", "BAT", "BAY", "BED", "BEE", "BET", "BIG", "BIN", "BIT", "BOW", "BOX", "BOY", "BUG", "BUS", "BUT", "BUY",
    "CAB", "CAN", "CAP", "CAR", "CAT", "COB", "COD", "COP", "COT", "COW", "CRY", "CUB", "CUP", "CUT", "DAD", "DAM", "DAY", "DEN", "DEW",
    "DIG", "DIM", "DOG", "DOT", "DRY", "EAR", "EAT", "EGG", "ELF", "END", "ERA", "EVE", "EYE", "FAN", "FAR", "FAT", "FED", "FEW", "FIG",
    "FIN", "FIT", "FIX", "FLY", "FOG", "FOR", "FOX", "FUN", "FUR", "GAP", "GAS", "GEM", "GET", "GIG", "GOD", "GOT", "GUM", "GUN", "GUT",
    "GYM", "HAD", "HAM", "HAS", "HAT", "HEN", "HER", "HEX", "HID", "HIM", "HIP", "HIS", "HIT", "HOG", "HOP", "HOT", "HOW", "HUB", "HUG",
    "HUT", "ICE", "ICY", "ILL", "INK", "INN", "ION", "JAM", "JAR", "JAW", "JET", "JOB", "JOG", "JOY", "JUG", "KEY", "KID", "KIN", "KIT",
    "LAB", "LAD", "LAP", "LAW", "LAY", "LED", "LEG", "LET", "LID", "LIE", "LIP", "LIT", "LOG", "LOT", "LOW", "MAD", "MAN", "MAP", "MAT",
    "MAY", "MEN", "MET", "MIX", "MOB", "MOM", "MOP", "MUD", "MUG", "NAP", "NET", "NEW", "NOD", "NOT", "NOW", "NUT", "OAK", "OAR", "OAT",
    "ODD", "OFF", "OIL", "OLD", "ONE", "OPT", "ORB", "ORE", "OUR", "OUT", "OWL", "OWN", "PAD", "PAL", "PAN", "PAT", "PAW", "PAY", "PEA",
    "PEN", "PEP", "PET", "PIE", "PIG", "PIN", "PIT", "POD", "POP", "POT", "PRO", "PUB", "PUG", "PUN", "PUP", "PUT", "RAG", "RAM", "RAN",
    "RAP", "RAT", "RAW", "RAY", "RED", "RIB", "RID", "RIG", "RIM", "RIP", "ROB", "ROD", "ROT", "ROW", "RUB", "RUG", "RUN", "RUT", "RYE",
    "SAD", "SAG", "SAP", "SAT", "SAW", "SAY", "SEA", "SEE", "SET", "SEW", "SHY", "SIN", "SIP", "SIR", "SIT", "SIX", "SKI", "SKY", "SLY",
    "SOB", "SON", "SOY", "SPA", "SPY", "SUB", "SUM", "SUN", "TAB", "TAG", "TAN", "TAP", "TAR", "TEA", "TEN", "THE", "TIE", "TIN", "TIP",
    "TOE", "TON", "TOO", "TOP", "TOW", "TOY", "TRY", "TUB", "TUG", "TWO", "URN", "USE", "VAN", "VAT", "VET", "VOW", "WAD", "WAR", "WAS",
    "WAX", "WAY", "WEB", "WED", "WET", "WHO", "WHY", "WIG", "WIN", "WIT", "WOK", "WON", "WOW", "YAK", "YAM", "YAP", "YAW", "YES", "YET",
    "ZAP", "ZEN", "ZIP", "ZOO",
    "GAME", "PLAY", "STAR", "GOLD", "FAST", "FIRE", "WIND", "TREE", "BOOK", "READ", "FISH", "BIRD", "BEAR", "LION", "WOLF", "FROG",
    "MOON", "RAIN", "SNOW", "HEAT", "COLD", "WARM", "TIME", "LIFE", "LOVE", "HOPE", "TEAM", "WORK", "REST", "JUMP", "RACE", "WIN",
    "RING", "BELL", "SHIP", "BOAT", "WAVE", "SAND", "ROCK", "LAKE", "HILL", "PARK", "ROAD", "LANE", "TILE", "LINE", "MINT", "NEON",
    "DARK", "GLOW", "CODE", "WORD", "BLITZ", "SCORE", "POWER", "LIGHT", "SPACE", "BOARD", "DICE", "PONG", "CHESS", "CARD", "KING",
    "QUEEN", "CAST", "GOAL", "KICK", "PASS", "SHOT", "SLAM", "SPIN", "FLIP", "DROP", "LOCK", "KEYS", "DOOR", "WALL", "ROOF", "HOME",
    "SAFE", "HERO", "ZONE", "GRID", "NODE", "LINK", "BYTE", "DATA", "SYNC", "PLAN", "PLOT", "MAP", "PATH", "STEP", "TURN", "MOVE",
  )

private fun randomLetterGrid(): List<Char> {
  val vowels = "AEIOUAEIOU"
  val cons = "RSTLNBCDGHMPFWCY"
  return List(16) { idx ->
    val needVowel = idx % 3 == 0 || Random.nextFloat() < 0.30f
    if (needVowel) vowels[Random.nextInt(vowels.length)] else cons[Random.nextInt(cons.length)]
  }
}

@Composable
fun WordBlitzGameHost(onBackToPicker: () -> Unit) {
  var screen by remember { mutableStateOf(MatchScreen.LOBBY) }
  var mode by remember { mutableStateOf(SuiteMode.SOLO) }
  var grid by remember { mutableStateOf(randomLetterGrid()) }
  var path by remember { mutableStateOf<List<Int>>(emptyList()) }
  var found by remember { mutableStateOf<Set<String>>(emptySet()) }
  var score by remember { mutableIntStateOf(0) }
  var p1Score by remember { mutableIntStateOf(0) }
  var activePlayer by remember { mutableIntStateOf(1) }
  var timeLeft by remember { mutableStateOf(60f) }
  var feedback by remember { mutableStateOf("Tap adjacent letters to build words!") }

  val c1 = Color(0xFF38BDF8)
  val c2 = Color(0xFFFACC15)
  val bg = Color(0xFF0A142B)

  fun start(m: SuiteMode) {
    mode = m; grid = randomLetterGrid(); path = emptyList(); found = emptySet()
    score = 0; p1Score = 0; activePlayer = 1; timeLeft = 60f
    feedback = "Tap adjacent letters to spell 3+ letter words!"
    screen = MatchScreen.PLAYING
  }

  fun submitWord() {
    val word = path.joinToString("") { grid[it].toString() }
    path = emptyList()
    if (word.length < 3) { feedback = "Need at least 3 letters!"; return }
    if (word in found) { feedback = "\"$word\" already found!"; return }
    val valid = word in WORD_BANK || word.length >= 4 && word.any { it in "AEIOU" }
    if (valid) {
      val pts = when {
        word in WORD_BANK -> word.length * word.length * 10
        else -> word.length * 15
      }
      found = found + word
      score += pts
      feedback = "\"$word\" +$pts PTS!"
    } else {
      feedback = "\"$word\" not in dictionary"
    }
  }

  fun tapTile(idx: Int) {
    if (idx in path) {
      if (path.last() == idx) path = path.dropLast(1)
      return
    }
    if (path.isNotEmpty()) {
      val last = path.last()
      val r1 = last / 4; val c1x = last % 4; val r2 = idx / 4; val c2x = idx % 4
      if (abs(r1 - r2) > 1 || abs(c1x - c2x) > 1) return
    }
    path = path + idx
  }

  SuiteFrameLoop(running = screen == MatchScreen.PLAYING) { dt ->
    timeLeft = (timeLeft - dt).coerceAtLeast(0f)
    if (timeLeft <= 0f) {
      if (mode == SuiteMode.TWO_PLAYER && activePlayer == 1) {
        p1Score = score; score = 0; activePlayer = 2; found = emptySet(); path = emptyList()
        grid = randomLetterGrid(); timeLeft = 60f; feedback = "PLAYER 2 GO!"
      } else {
        val s1 = if (mode == SuiteMode.TWO_PLAYER) p1Score else score
        val s2 = if (mode == SuiteMode.TWO_PLAYER) score else 0
        screen = MatchScreen.VICTORY
        SuiteStatsStore.recordMatch(
          game = ArcadeGame.WORD_BLITZ,
          winnerIsP1 = s1 >= s2,
          isTwoPlayer = mode == SuiteMode.TWO_PLAYER,
          isSoloOrCoop = mode == SuiteMode.SOLO,
          p1Score = s1,
          p2Score = s2,
          modeTag = mode.shortLabel,
          detail = "${found.size} words",
        )
      }
    }
  }

  BackHandler {
    when (screen) {
      MatchScreen.PLAYING -> screen = MatchScreen.PAUSED
      MatchScreen.PAUSED, MatchScreen.VICTORY -> screen = MatchScreen.LOBBY
      else -> onBackToPicker()
    }
  }

  if (screen == MatchScreen.LOBBY) {
    SuiteLobbyScreen(
      game = ArcadeGame.WORD_BLITZ,
      title = "WORD BLITZ",
      subtitle = "4×4 Boggle-Style Grid · 60-Second Sprint",
      bgTop = bg,
      bgBottom = Color(0xFF172754),
      primaryAccent = c1,
      secondaryAccent = c2,
      modes =
        listOf(
          SuiteModeOption(SuiteMode.SOLO, "SOLO 60S BLITZ", "Chain adjacent letters and build combo streaks.", "START BLITZ", c1, Icons.Filled.EmojiEvents),
          SuiteModeOption(SuiteMode.TWO_PLAYER, "2P TURN-BASED", "60 seconds each on fresh grids — highest score wins!", "PLAY 2P", c2, Icons.Filled.Groups),
        ),
      rules =
        listOf(
          "Tap adjacent tiles (horizontal, vertical, or diagonal) to chain a word.",
          "Tap SUBMIT to score your word — longer words earn bigger combo points!",
          "Tap SHUFFLE anytime for a fresh 4×4 board.",
        ),
      onLaunch = ::start,
      onBackToPicker = onBackToPicker,
    )
    return
  }

  val currentWord = path.joinToString("") { grid[it].toString() }

  Box(Modifier.fillMaxSize().background(bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      SuiteArenaHudBar(
        leftLabel = "P$activePlayer SCORE",
        leftValue = "$score",
        leftColor = c1,
        centerTop = "${timeLeft.toInt()}s",
        centerBottom = "${found.size} WORDS",
        rightLabel = if (mode == SuiteMode.TWO_PLAYER && activePlayer == 2) "P1" else "BEST",
        rightValue = if (mode == SuiteMode.TWO_PLAYER && activePlayer == 2) "$p1Score" else "${maxOf(score, SuiteStatsStore.statsOf(ArcadeGame.WORD_BLITZ).highScore)}",
        rightColor = c2,
        accentBorder = c1,
        onPauseClick = { screen = MatchScreen.PAUSED },
      )

      Text(if (currentWord.isNotEmpty()) currentWord else feedback, color = if (currentWord.isNotEmpty()) c2 else Color(0xFFCBD5E1), fontWeight = FontWeight.Black, fontSize = 20.sp)

      Column(
        Modifier.fillMaxWidth().aspectRatio(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        for (r in 0 until 4) {
          Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (c in 0 until 4) {
              val idx = r * 4 + c
              val selected = idx in path
              Box(
                Modifier
                  .weight(1f)
                  .fillMaxSize()
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (selected) c2 else Color(0xFF1E293B))
                  .border(2.dp, if (selected) Color.White else c1.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                  .clickable { tapTile(idx) },
                contentAlignment = Alignment.Center,
              ) {
                Text("${grid[idx]}", color = if (selected) Color.Black else Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp)
              }
            }
          }
        }
      }

      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = { path = emptyList() }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) { Text("CLEAR", color = Color.White) }
        OutlinedButton(onClick = { path = emptyList(); grid = randomLetterGrid() }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) { Text("SHUFFLE", color = c1) }
        Button(
          onClick = ::submitWord,
          enabled = currentWord.length >= 3,
          colors = ButtonDefaults.buttonColors(containerColor = c2, contentColor = Color.Black),
          modifier = Modifier.weight(1.4f).minimumInteractiveComponentSize(),
        ) { Text("SUBMIT", fontWeight = FontWeight.Black) }
      }
    }

    if (screen == MatchScreen.PAUSED) {
      SuitePauseOverlay("WORD BLITZ", c1, Color(0xFF172754), { screen = MatchScreen.PLAYING }, { start(mode) }, { screen = MatchScreen.LOBBY })
    } else if (screen == MatchScreen.VICTORY) {
      val s1 = if (mode == SuiteMode.TWO_PLAYER) p1Score else score
      val s2 = if (mode == SuiteMode.TWO_PLAYER) score else 0
      SuiteResultOverlay(
        game = ArcadeGame.WORD_BLITZ,
        headline = if (mode == SuiteMode.TWO_PLAYER) (if (s1 >= s2) "PLAYER 1 WINS!" else "PLAYER 2 WINS!") else "TIME'S UP!",
        summary = "${found.size} Words Scored",
        accent = c2,
        bgColor = Color(0xFF172754),
        primaryStatLabel = "FINAL SCORE",
        primaryStatValue = "${maxOf(s1, s2)}",
        onPlayAgain = { start(mode) },
        onLobby = { screen = MatchScreen.LOBBY },
      )
    }
  }
}
