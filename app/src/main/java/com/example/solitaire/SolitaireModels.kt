package com.example.solitaire

enum class CardSuit(val symbol: String, val isRed: Boolean) {
  SPADES("♠", false),
  HEARTS("♥", true),
  CLUBS("♣", false),
  DIAMONDS("♦", true),
}

data class PlayingCard(
  val id: Int,
  val suit: CardSuit,
  val rank: Int, // 1 = Ace .. 13 = King
  val faceUp: Boolean = false,
) {
  val rankLabel: String
    get() =
      when (rank) {
        1 -> "A"
        11 -> "J"
        12 -> "Q"
        13 -> "K"
        else -> rank.toString()
      }
}

sealed interface CardSelection {
  data object WasteSelected : CardSelection

  data class TableauSelected(val col: Int, val cardIndex: Int) : CardSelection
}

data class SolitaireBoardSnapshot(
  val stockCount: Int = 24,
  val wasteVisible: List<PlayingCard> = emptyList(),
  val foundations: List<PlayingCard?> = listOf(null, null, null, null),
  val foundationCounts: List<Int> = listOf(0, 0, 0, 0),
  val tableau: List<List<PlayingCard>> = List(7) { emptyList() },
  val selection: CardSelection? = null,
  val clearedCount: Int = 0,
  val movesCount: Int = 0,
  val canAutoFinish: Boolean = false,
)

sealed interface SolitaireSoundEvent {
  data object CardFlip : SolitaireSoundEvent

  data object CardPlace : SolitaireSoundEvent

  data object FoundationUp : SolitaireSoundEvent
}

data class SolitaireRaceSnapshot(
  val p1Board: SolitaireBoardSnapshot = SolitaireBoardSnapshot(),
  val p2Board: SolitaireBoardSnapshot = SolitaireBoardSnapshot(),
  val elapsedSec: Float = 0f,
  val winnerIsP1: Boolean? = null,
  val dealSeed: Long = 0L,
)
