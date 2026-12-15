package com.example.chess

import com.example.model.ChessSettings
import com.example.model.ChessTimeControl
import com.example.model.CpuDifficulty
import com.example.model.GameMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class ChessPieceType(val value: Int, val symbol: String) {
  PAWN(100, "P"),
  KNIGHT(320, "N"),
  BISHOP(330, "B"),
  ROOK(500, "R"),
  QUEEN(900, "Q"),
  KING(20000, "K"),
}

data class ChessPiece(
  val type: ChessPieceType,
  val isWhite: Boolean,
)

data class ChessMove(
  val from: Int,
  val to: Int,
  val promotion: ChessPieceType? = null,
  val isEnPassant: Boolean = false,
  val isCastleKingSide: Boolean = false,
  val isCastleQueenSide: Boolean = false,
)

data class PendingPromotion(
  val from: Int,
  val to: Int,
  val isWhite: Boolean,
)

enum class ChessEndReason(val label: String) {
  NONE(""),
  CHECKMATE("Checkmate"),
  STALEMATE("Stalemate — Draw"),
  INSUFFICIENT_MATERIAL("Insufficient Material — Draw"),
  FIFTY_MOVE_DRAW("50-Move Rule — Draw"),
  TIMEOUT("Time Expired"),
  RESIGNATION("Resignation"),
}

enum class ChessSoundEvent {
  MOVE,
  CAPTURE,
  CHECK,
  CASTLE,
  PROMOTION,
}

data class ChessSnapshot(
  val board: List<ChessPiece?> = List(64) { null },
  val isWhiteTurn: Boolean = true,
  val selectedSquare: Int? = null,
  val legalTargets: Set<Int> = emptySet(),
  val lastMoveFrom: Int? = null,
  val lastMoveTo: Int? = null,
  val inCheckSquare: Int? = null,
  val pendingPromotion: PendingPromotion? = null,
  val capturedByWhite: List<ChessPieceType> = emptyList(),
  val capturedByBlack: List<ChessPieceType> = emptyList(),
  val whiteMaterialLead: Int = 0,
  val whiteTimeSec: Float = 300f,
  val blackTimeSec: Float = 300f,
  val isTimed: Boolean = true,
  val moveCount: Int = 0,
  val canUndo: Boolean = false,
  val lastMoveNotation: String = "",
  val statusBanner: String = "White to move",
  val winnerIsWhite: Boolean? = null,
  val isDraw: Boolean = false,
  val endReason: ChessEndReason = ChessEndReason.NONE,
  val isCpuThinking: Boolean = false,
  val gameMode: GameMode = GameMode.TWO_PLAYER_LOCAL,
)

internal class InternalBoard(
  val cells: Array<ChessPiece?> = arrayOfNulls(64),
  var whiteTurn: Boolean = true,
  var wCastleK: Boolean = true,
  var wCastleQ: Boolean = true,
  var bCastleK: Boolean = true,
  var bCastleQ: Boolean = true,
  var enPassantSq: Int = -1,
  var halfMoveClock: Int = 0,
  var fullMoveNumber: Int = 1,
) {
  fun copy(): InternalBoard =
    InternalBoard(
      cells = cells.copyOf(),
      whiteTurn = whiteTurn,
      wCastleK = wCastleK,
      wCastleQ = wCastleQ,
      bCastleK = bCastleK,
      bCastleQ = bCastleQ,
      enPassantSq = enPassantSq,
      halfMoveClock = halfMoveClock,
      fullMoveNumber = fullMoveNumber,
    )
}

private data class HistoryEntry(
  val board: InternalBoard,
  val capturedByWhite: List<ChessPieceType>,
  val capturedByBlack: List<ChessPieceType>,
  val lastFrom: Int?,
  val lastTo: Int?,
  val lastNotation: String,
)

class ChessEngine {
  private var settings: ChessSettings = ChessSettings()
  private var state: InternalBoard = createInitialBoard()
  private val history = ArrayList<HistoryEntry>(64)

  private var selectedSquare: Int? = null
  private var cachedLegalMoves: List<ChessMove> = emptyList()
  private var pendingPromotion: PendingPromotion? = null
  private var lastMoveFrom: Int? = null
  private var lastMoveTo: Int? = null
  private var lastMoveNotation: String = ""
  private var capturedByWhite = mutableListOf<ChessPieceType>()
  private var capturedByBlack = mutableListOf<ChessPieceType>()
  private var whiteTimeSec: Float = 300f
  private var blackTimeSec: Float = 300f
  private var winnerIsWhite: Boolean? = null
  private var isDraw: Boolean = false
  private var endReason: ChessEndReason = ChessEndReason.NONE
  private var isCpuThinking: Boolean = false
  private var statusBanner: String = "White to move"

  var snapshot: ChessSnapshot = buildSnapshot()
    private set

  fun resetMatch(newSettings: ChessSettings) {
    settings = newSettings
    state = createInitialBoard()
    history.clear()
    selectedSquare = null
    pendingPromotion = null
    lastMoveFrom = null
    lastMoveTo = null
    lastMoveNotation = ""
    capturedByWhite.clear()
    capturedByBlack.clear()
    val initSec = settings.timeControl.initialSeconds.toFloat()
    whiteTimeSec = initSec
    blackTimeSec = initSec
    winnerIsWhite = null
    isDraw = false
    endReason = ChessEndReason.NONE
    isCpuThinking = false
    cachedLegalMoves = generateLegalMoves(state)
    statusBanner = "White to move"
    snapshot = buildSnapshot()
  }

  fun updateLiveSettings(newSettings: ChessSettings) {
    settings = newSettings
    snapshot = buildSnapshot()
  }

  fun isGameOver(): Boolean = winnerIsWhite != null || isDraw

  fun isCpuTurnNow(): Boolean =
    !isGameOver() &&
      pendingPromotion == null &&
      settings.gameMode == GameMode.ONE_PLAYER_CPU &&
      !state.whiteTurn

  fun setCpuThinking(thinking: Boolean) {
    if (isCpuThinking != thinking) {
      isCpuThinking = thinking
      if (thinking) {
        statusBanner = "CPU thinking..."
      }
      snapshot = buildSnapshot()
    }
  }

  fun tickClock(deltaSec: Float): Boolean {
    if (isGameOver() || pendingPromotion != null) return false
    if (settings.timeControl == ChessTimeControl.UNLIMITED) return false
    if (history.isEmpty() && state.whiteTurn) {
      // Clock starts once White makes first move or immediately after launch — start immediately for responsive feel
    }
    if (state.whiteTurn) {
      whiteTimeSec = max(0f, whiteTimeSec - deltaSec)
      if (whiteTimeSec <= 0f) {
        winnerIsWhite = false
        endReason = ChessEndReason.TIMEOUT
        statusBanner = "White flagged — Black wins!"
        isCpuThinking = false
        snapshot = buildSnapshot()
        return true
      }
    } else {
      blackTimeSec = max(0f, blackTimeSec - deltaSec)
      if (blackTimeSec <= 0f) {
        winnerIsWhite = true
        endReason = ChessEndReason.TIMEOUT
        statusBanner = "Black flagged — White wins!"
        isCpuThinking = false
        snapshot = buildSnapshot()
        return true
      }
    }
    snapshot = buildSnapshot()
    return false
  }

  fun tapSquare(square: Int, events: MutableList<ChessSoundEvent>): Boolean {
    if (isGameOver() || pendingPromotion != null || isCpuThinking) return false
    if (settings.gameMode == GameMode.ONE_PLAYER_CPU && !state.whiteTurn) return false
    if (square !in 0..63) return false

    val sel = selectedSquare
    val tappedPiece = state.cells[square]

    // If a square is already selected, try moving there first
    if (sel != null) {
      val matching = cachedLegalMoves.filter { it.from == sel && it.to == square }
      if (matching.isNotEmpty()) {
        if (matching.any { it.promotion != null }) {
          pendingPromotion = PendingPromotion(from = sel, to = square, isWhite = state.whiteTurn)
          selectedSquare = null
          statusBanner = "Choose promotion piece"
          snapshot = buildSnapshot()
          return false
        }
        return executeMoveInternal(matching.first(), events)
      }
    }

    // Select own piece (or deselect)
    if (tappedPiece != null && tappedPiece.isWhite == state.whiteTurn) {
      selectedSquare = if (sel == square) null else square
    } else {
      selectedSquare = null
    }
    snapshot = buildSnapshot()
    return false
  }

  fun choosePromotion(pieceType: ChessPieceType, events: MutableList<ChessSoundEvent>): Boolean {
    val pending = pendingPromotion ?: return false
    val move =
      cachedLegalMoves.firstOrNull {
        it.from == pending.from && it.to == pending.to && it.promotion == pieceType
      } ?: return false
    pendingPromotion = null
    return executeMoveInternal(move, events)
  }

  fun cancelPromotion() {
    if (pendingPromotion != null) {
      pendingPromotion = null
      statusBanner = if (state.whiteTurn) "White to move" else "Black to move"
      snapshot = buildSnapshot()
    }
  }

  fun resignCurrentPlayer() {
    if (isGameOver()) return
    winnerIsWhite = !state.whiteTurn
    endReason = ChessEndReason.RESIGNATION
    statusBanner = if (winnerIsWhite == true) "Black resigned — White wins!" else "White resigned — Black wins!"
    pendingPromotion = null
    selectedSquare = null
    isCpuThinking = false
    snapshot = buildSnapshot()
  }

  fun undoLastMove(): Boolean {
    if (history.isEmpty() || isCpuThinking) return false
    val pops = if (settings.gameMode == GameMode.ONE_PLAYER_CPU && state.whiteTurn && history.size >= 2) 2 else 1
    var entry: HistoryEntry? = null
    repeat(pops) {
      if (history.isNotEmpty()) entry = history.removeAt(history.lastIndex)
    }
    val restored = entry ?: return false
    state = restored.board.copy()
    capturedByWhite = restored.capturedByWhite.toMutableList()
    capturedByBlack = restored.capturedByBlack.toMutableList()
    lastMoveFrom = restored.lastFrom
    lastMoveTo = restored.lastTo
    lastMoveNotation = restored.lastNotation
    selectedSquare = null
    pendingPromotion = null
    winnerIsWhite = null
    isDraw = false
    endReason = ChessEndReason.NONE
    cachedLegalMoves = generateLegalMoves(state)
    statusBanner = if (state.whiteTurn) "White to move" else "Black to move"
    snapshot = buildSnapshot()
    return true
  }

  internal fun createAiSearchTask(): Pair<InternalBoard, CpuDifficulty>? {
    if (!isCpuTurnNow()) return null
    return state.copy() to settings.cpuDifficulty
  }

  fun applyCpuMove(move: ChessMove, events: MutableList<ChessSoundEvent>): Boolean {
    isCpuThinking = false
    if (isGameOver() || state.whiteTurn) {
      snapshot = buildSnapshot()
      return false
    }
    val verified =
      cachedLegalMoves.firstOrNull {
        it.from == move.from && it.to == move.to && it.promotion == move.promotion
      } ?: cachedLegalMoves.firstOrNull()
    if (verified == null) {
      snapshot = buildSnapshot()
      return false
    }
    return executeMoveInternal(verified, events)
  }

  private fun executeMoveInternal(move: ChessMove, events: MutableList<ChessSoundEvent>): Boolean {
    history.add(
      HistoryEntry(
        board = state.copy(),
        capturedByWhite = capturedByWhite.toList(),
        capturedByBlack = capturedByBlack.toList(),
        lastFrom = lastMoveFrom,
        lastTo = lastMoveTo,
        lastNotation = lastMoveNotation,
      ),
    )

    val moving = state.cells[move.from] ?: return false
    val captured =
      if (move.isEnPassant) {
        val capRow = move.from / 8
        val capCol = move.to % 8
        state.cells[capRow * 8 + capCol]
      } else {
        state.cells[move.to]
      }

    if (captured != null) {
      if (moving.isWhite) capturedByWhite.add(captured.type) else capturedByBlack.add(captured.type)
    }

    val notation = formatNotation(moving, move, captured != null)
    applyMoveOnBoard(state, move)

    lastMoveFrom = move.from
    lastMoveTo = move.to
    selectedSquare = null
    cachedLegalMoves = generateLegalMoves(state)

    val oppInCheck = isKingInCheck(state, state.whiteTurn)
    lastMoveNotation = if (oppInCheck) "$notation+" else notation

    // Sound event priority
    when {
      oppInCheck -> events.add(ChessSoundEvent.CHECK)
      move.promotion != null -> events.add(ChessSoundEvent.PROMOTION)
      move.isCastleKingSide || move.isCastleQueenSide -> events.add(ChessSoundEvent.CASTLE)
      captured != null -> events.add(ChessSoundEvent.CAPTURE)
      else -> events.add(ChessSoundEvent.MOVE)
    }

    // Check terminal game states
    if (cachedLegalMoves.isEmpty()) {
      if (oppInCheck) {
        winnerIsWhite = !state.whiteTurn
        endReason = ChessEndReason.CHECKMATE
        lastMoveNotation = "$notation#"
        statusBanner = if (winnerIsWhite == true) "Checkmate! White wins!" else "Checkmate! Black wins!"
      } else {
        isDraw = true
        endReason = ChessEndReason.STALEMATE
        statusBanner = "Stalemate — Draw!"
      }
      snapshot = buildSnapshot()
      return true
    }

    if (isInsufficientMaterial(state)) {
      isDraw = true
      endReason = ChessEndReason.INSUFFICIENT_MATERIAL
      statusBanner = "Draw — Insufficient material"
      snapshot = buildSnapshot()
      return true
    }

    if (state.halfMoveClock >= 100) {
      isDraw = true
      endReason = ChessEndReason.FIFTY_MOVE_DRAW
      statusBanner = "Draw — 50-move rule"
      snapshot = buildSnapshot()
      return true
    }

    statusBanner =
      when {
        oppInCheck -> if (state.whiteTurn) "CHECK! White to move" else "CHECK! Black to move"
        state.whiteTurn -> "White to move"
        else -> if (settings.gameMode == GameMode.ONE_PLAYER_CPU) "CPU to move" else "Black to move"
      }

    snapshot = buildSnapshot()
    return false
  }

  private fun buildSnapshot(): ChessSnapshot {
    val sel = selectedSquare
    val targets =
      if (sel != null && settings.showLegalHints) {
        cachedLegalMoves.asSequence().filter { it.from == sel }.map { it.to }.toSet()
      } else {
        emptySet()
      }

    val kingSq = findKingSquare(state, state.whiteTurn)
    val inCheckSq = if (kingSq >= 0 && isKingInCheck(state, state.whiteTurn)) kingSq else null

    var whiteMat = 0
    var blackMat = 0
    for (p in state.cells) {
      if (p != null && p.type != ChessPieceType.KING) {
        val pts = p.type.value / 100
        if (p.isWhite) whiteMat += pts else blackMat += pts
      }
    }

    return ChessSnapshot(
      board = state.cells.toList(),
      isWhiteTurn = state.whiteTurn,
      selectedSquare = sel,
      legalTargets = targets,
      lastMoveFrom = lastMoveFrom,
      lastMoveTo = lastMoveTo,
      inCheckSquare = inCheckSq,
      pendingPromotion = pendingPromotion,
      capturedByWhite = capturedByWhite.sortedByDescending { it.value },
      capturedByBlack = capturedByBlack.sortedByDescending { it.value },
      whiteMaterialLead = whiteMat - blackMat,
      whiteTimeSec = whiteTimeSec,
      blackTimeSec = blackTimeSec,
      isTimed = settings.timeControl != ChessTimeControl.UNLIMITED,
      moveCount = history.size,
      canUndo = history.isNotEmpty() && !isCpuThinking && !isGameOver(),
      lastMoveNotation = lastMoveNotation,
      statusBanner = statusBanner,
      winnerIsWhite = winnerIsWhite,
      isDraw = isDraw,
      endReason = endReason,
      isCpuThinking = isCpuThinking,
      gameMode = settings.gameMode,
    )
  }

  companion object {
    private val FILES = charArrayOf('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h')

    private fun sqName(sq: Int): String = "${FILES[sq % 8]}${8 - (sq / 8)}"

    private fun formatNotation(piece: ChessPiece, move: ChessMove, isCapture: Boolean): String {
      if (move.isCastleKingSide) return "O-O"
      if (move.isCastleQueenSide) return "O-O-O"
      val prefix =
        when (piece.type) {
          ChessPieceType.PAWN -> if (isCapture) "${FILES[move.from % 8]}" else ""
          else -> piece.type.symbol
        }
      val cap = if (isCapture) "x" else ""
      val promo = if (move.promotion != null) "=${move.promotion.symbol}" else ""
      return "$prefix$cap${sqName(move.to)}$promo"
    }

    internal fun createInitialBoard(): InternalBoard {
      val b = InternalBoard()
      val backRank =
        arrayOf(
          ChessPieceType.ROOK,
          ChessPieceType.KNIGHT,
          ChessPieceType.BISHOP,
          ChessPieceType.QUEEN,
          ChessPieceType.KING,
          ChessPieceType.BISHOP,
          ChessPieceType.KNIGHT,
          ChessPieceType.ROOK,
        )
      for (c in 0..7) {
        b.cells[c] = ChessPiece(backRank[c], isWhite = false)
        b.cells[8 + c] = ChessPiece(ChessPieceType.PAWN, isWhite = false)
        b.cells[48 + c] = ChessPiece(ChessPieceType.PAWN, isWhite = true)
        b.cells[56 + c] = ChessPiece(backRank[c], isWhite = true)
      }
      return b
    }

    internal fun applyMoveOnBoard(b: InternalBoard, move: ChessMove) {
      val moving = b.cells[move.from] ?: return
      val target = b.cells[move.to]
      val isCapture = target != null || move.isEnPassant

      b.cells[move.from] = null
      if (move.isEnPassant) {
        val capRow = move.from / 8
        val capCol = move.to % 8
        b.cells[capRow * 8 + capCol] = null
      }

      val placedType = move.promotion ?: moving.type
      b.cells[move.to] = ChessPiece(placedType, moving.isWhite)

      // Castling rook shift
      if (move.isCastleKingSide) {
        val row = if (moving.isWhite) 7 else 0
        b.cells[row * 8 + 5] = b.cells[row * 8 + 7]
        b.cells[row * 8 + 7] = null
      } else if (move.isCastleQueenSide) {
        val row = if (moving.isWhite) 7 else 0
        b.cells[row * 8 + 3] = b.cells[row * 8 + 0]
        b.cells[row * 8 + 0] = null
      }

      // Update castling rights on king/rook moves or rook captures
      if (moving.type == ChessPieceType.KING) {
        if (moving.isWhite) {
          b.wCastleK = false
          b.wCastleQ = false
        } else {
          b.bCastleK = false
          b.bCastleQ = false
        }
      }
      if (move.from == 63 || move.to == 63) b.wCastleK = false
      if (move.from == 56 || move.to == 56) b.wCastleQ = false
      if (move.from == 7 || move.to == 7) b.bCastleK = false
      if (move.from == 0 || move.to == 0) b.bCastleQ = false

      // En passant target square
      b.enPassantSq =
        if (moving.type == ChessPieceType.PAWN && abs(move.to / 8 - move.from / 8) == 2) {
          ((move.from / 8 + move.to / 8) / 2) * 8 + (move.from % 8)
        } else {
          -1
        }

      if (moving.type == ChessPieceType.PAWN || isCapture) {
        b.halfMoveClock = 0
      } else {
        b.halfMoveClock++
      }
      if (!moving.isWhite) b.fullMoveNumber++
      b.whiteTurn = !b.whiteTurn
    }

    internal fun findKingSquare(b: InternalBoard, isWhite: Boolean): Int {
      for (i in 0..63) {
        val p = b.cells[i]
        if (p != null && p.isWhite == isWhite && p.type == ChessPieceType.KING) return i
      }
      return -1
    }

    internal fun isSquareAttackedBy(b: InternalBoard, sq: Int, byWhite: Boolean): Boolean {
      val r = sq / 8
      val c = sq % 8

      // Pawn attacks
      val pawnRow = if (byWhite) r + 1 else r - 1
      if (pawnRow in 0..7) {
        if (c > 0) {
          val p = b.cells[pawnRow * 8 + (c - 1)]
          if (p != null && p.isWhite == byWhite && p.type == ChessPieceType.PAWN) return true
        }
        if (c < 7) {
          val p = b.cells[pawnRow * 8 + (c + 1)]
          if (p != null && p.isWhite == byWhite && p.type == ChessPieceType.PAWN) return true
        }
      }

      // Knight attacks
      val knDr = intArrayOf(-2, -2, -1, -1, 1, 1, 2, 2)
      val knDc = intArrayOf(-1, 1, -2, 2, -2, 2, -1, 1)
      for (k in 0..7) {
        val nr = r + knDr[k]
        val nc = c + knDc[k]
        if (nr in 0..7 && nc in 0..7) {
          val p = b.cells[nr * 8 + nc]
          if (p != null && p.isWhite == byWhite && p.type == ChessPieceType.KNIGHT) return true
        }
      }

      // King attacks
      for (dr in -1..1) {
        for (dc in -1..1) {
          if (dr == 0 && dc == 0) continue
          val nr = r + dr
          val nc = c + dc
          if (nr in 0..7 && nc in 0..7) {
            val p = b.cells[nr * 8 + nc]
            if (p != null && p.isWhite == byWhite && p.type == ChessPieceType.KING) return true
          }
        }
      }

      // Orthogonal rays (Rook / Queen)
      val orthoDr = intArrayOf(-1, 1, 0, 0)
      val orthoDc = intArrayOf(0, 0, -1, 1)
      for (d in 0..3) {
        var nr = r + orthoDr[d]
        var nc = c + orthoDc[d]
        while (nr in 0..7 && nc in 0..7) {
          val p = b.cells[nr * 8 + nc]
          if (p != null) {
            if (p.isWhite == byWhite && (p.type == ChessPieceType.ROOK || p.type == ChessPieceType.QUEEN)) {
              return true
            }
            break
          }
          nr += orthoDr[d]
          nc += orthoDc[d]
        }
      }

      // Diagonal rays (Bishop / Queen)
      val diagDr = intArrayOf(-1, -1, 1, 1)
      val diagDc = intArrayOf(-1, 1, -1, 1)
      for (d in 0..3) {
        var nr = r + diagDr[d]
        var nc = c + diagDc[d]
        while (nr in 0..7 && nc in 0..7) {
          val p = b.cells[nr * 8 + nc]
          if (p != null) {
            if (p.isWhite == byWhite && (p.type == ChessPieceType.BISHOP || p.type == ChessPieceType.QUEEN)) {
              return true
            }
            break
          }
          nr += diagDr[d]
          nc += diagDc[d]
        }
      }

      return false
    }

    internal fun isKingInCheck(b: InternalBoard, isWhite: Boolean): Boolean {
      val ksq = findKingSquare(b, isWhite)
      if (ksq < 0) return false
      return isSquareAttackedBy(b, ksq, !isWhite)
    }

    internal fun generateLegalMoves(b: InternalBoard): List<ChessMove> {
      val pseudo = ArrayList<ChessMove>(48)
      val side = b.whiteTurn
      val promoTypes = arrayOf(ChessPieceType.QUEEN, ChessPieceType.ROOK, ChessPieceType.BISHOP, ChessPieceType.KNIGHT)

      for (sq in 0..63) {
        val p = b.cells[sq] ?: continue
        if (p.isWhite != side) continue
        val r = sq / 8
        val c = sq % 8

        when (p.type) {
          ChessPieceType.PAWN -> {
            val dir = if (side) -1 else 1
            val startRow = if (side) 6 else 1
            val promoRow = if (side) 0 else 7
            val nr = r + dir
            if (nr in 0..7) {
              val fwd = nr * 8 + c
              if (b.cells[fwd] == null) {
                if (nr == promoRow) {
                  for (pt in promoTypes) pseudo.add(ChessMove(sq, fwd, promotion = pt))
                } else {
                  pseudo.add(ChessMove(sq, fwd))
                  if (r == startRow) {
                    val fwd2 = (r + dir * 2) * 8 + c
                    if (b.cells[fwd2] == null) {
                      pseudo.add(ChessMove(sq, fwd2))
                    }
                  }
                }
              }
              for (dc in intArrayOf(-1, 1)) {
                val nc = c + dc
                if (nc !in 0..7) continue
                val capSq = nr * 8 + nc
                val target = b.cells[capSq]
                if (target != null && target.isWhite != side) {
                  if (nr == promoRow) {
                    for (pt in promoTypes) pseudo.add(ChessMove(sq, capSq, promotion = pt))
                  } else {
                    pseudo.add(ChessMove(sq, capSq))
                  }
                } else if (capSq == b.enPassantSq) {
                  pseudo.add(ChessMove(sq, capSq, isEnPassant = true))
                }
              }
            }
          }

          ChessPieceType.KNIGHT -> {
            val knDr = intArrayOf(-2, -2, -1, -1, 1, 1, 2, 2)
            val knDc = intArrayOf(-1, 1, -2, 2, -2, 2, -1, 1)
            for (k in 0..7) {
              val nr = r + knDr[k]
              val nc = c + knDc[k]
              if (nr in 0..7 && nc in 0..7) {
                val dest = nr * 8 + nc
                val t = b.cells[dest]
                if (t == null || t.isWhite != side) pseudo.add(ChessMove(sq, dest))
              }
            }
          }

          ChessPieceType.BISHOP -> addSlidingMoves(b, sq, side, intArrayOf(-1, -1, 1, 1), intArrayOf(-1, 1, -1, 1), pseudo)
          ChessPieceType.ROOK -> addSlidingMoves(b, sq, side, intArrayOf(-1, 1, 0, 0), intArrayOf(0, 0, -1, 1), pseudo)
          ChessPieceType.QUEEN -> addSlidingMoves(
            b,
            sq,
            side,
            intArrayOf(-1, 1, 0, 0, -1, -1, 1, 1),
            intArrayOf(0, 0, -1, 1, -1, 1, -1, 1),
            pseudo,
          )

          ChessPieceType.KING -> {
            for (dr in -1..1) {
              for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr in 0..7 && nc in 0..7) {
                  val dest = nr * 8 + nc
                  val t = b.cells[dest]
                  if (t == null || t.isWhite != side) pseudo.add(ChessMove(sq, dest))
                }
              }
            }
            // Castling
            val homeRow = if (side) 7 else 0
            val kingStart = homeRow * 8 + 4
            if (sq == kingStart && !isSquareAttackedBy(b, kingStart, !side)) {
              val canK = if (side) b.wCastleK else b.bCastleK
              val canQ = if (side) b.wCastleQ else b.bCastleQ
              if (canK &&
                b.cells[homeRow * 8 + 5] == null &&
                b.cells[homeRow * 8 + 6] == null &&
                !isSquareAttackedBy(b, homeRow * 8 + 5, !side) &&
                !isSquareAttackedBy(b, homeRow * 8 + 6, !side)
              ) {
                val rook = b.cells[homeRow * 8 + 7]
                if (rook != null && rook.isWhite == side && rook.type == ChessPieceType.ROOK) {
                  pseudo.add(ChessMove(kingStart, homeRow * 8 + 6, isCastleKingSide = true))
                }
              }
              if (canQ &&
                b.cells[homeRow * 8 + 3] == null &&
                b.cells[homeRow * 8 + 2] == null &&
                b.cells[homeRow * 8 + 1] == null &&
                !isSquareAttackedBy(b, homeRow * 8 + 3, !side) &&
                !isSquareAttackedBy(b, homeRow * 8 + 2, !side)
              ) {
                val rook = b.cells[homeRow * 8 + 0]
                if (rook != null && rook.isWhite == side && rook.type == ChessPieceType.ROOK) {
                  pseudo.add(ChessMove(kingStart, homeRow * 8 + 2, isCastleQueenSide = true))
                }
              }
            }
          }
        }
      }

      // Filter out moves that leave own king in check
      val legal = ArrayList<ChessMove>(pseudo.size)
      for (m in pseudo) {
        val next = b.copy()
        applyMoveOnBoard(next, m)
        if (!isKingInCheck(next, side)) {
          legal.add(m)
        }
      }
      return legal
    }

    private fun addSlidingMoves(
      b: InternalBoard,
      sq: Int,
      side: Boolean,
      drs: IntArray,
      dcs: IntArray,
      out: MutableList<ChessMove>,
    ) {
      val r = sq / 8
      val c = sq % 8
      for (d in drs.indices) {
        var nr = r + drs[d]
        var nc = c + dcs[d]
        while (nr in 0..7 && nc in 0..7) {
          val dest = nr * 8 + nc
          val t = b.cells[dest]
          if (t == null) {
            out.add(ChessMove(sq, dest))
          } else {
            if (t.isWhite != side) out.add(ChessMove(sq, dest))
            break
          }
          nr += drs[d]
          nc += dcs[d]
        }
      }
    }

    internal fun isInsufficientMaterial(b: InternalBoard): Boolean {
      var whiteBishops = 0
      var blackBishops = 0
      var whiteKnights = 0
      var blackKnights = 0
      var bishopSquareColorSum = -1
      for (i in 0..63) {
        val p = b.cells[i] ?: continue
        when (p.type) {
          ChessPieceType.PAWN, ChessPieceType.ROOK, ChessPieceType.QUEEN -> return false
          ChessPieceType.KING -> Unit
          ChessPieceType.BISHOP -> {
            if (p.isWhite) whiteBishops++ else blackBishops++
            val sqColor = (i / 8 + i % 8) % 2
            if (bishopSquareColorSum == -1) bishopSquareColorSum = sqColor
            else if (bishopSquareColorSum != sqColor) bishopSquareColorSum = -2
          }
          ChessPieceType.KNIGHT -> if (p.isWhite) whiteKnights++ else blackKnights++
        }
      }
      val totalMinor = whiteBishops + blackBishops + whiteKnights + blackKnights
      if (totalMinor <= 1) return true
      if (totalMinor == 2 && whiteBishops == 1 && blackBishops == 1 && bishopSquareColorSum >= 0) return true
      return false
    }

    // --- Fast Negamax + Alpha-Beta AI (safe to run on Dispatchers.Default) ---

    private val PAWN_PST = intArrayOf(
      0, 0, 0, 0, 0, 0, 0, 0,
      50, 50, 50, 50, 50, 50, 50, 50,
      10, 10, 20, 30, 30, 20, 10, 10,
      5, 5, 10, 25, 25, 10, 5, 5,
      0, 0, 0, 22, 22, 0, 0, 0,
      5, -5, -10, 0, 0, -10, -5, 5,
      5, 10, 10, -20, -20, 10, 10, 5,
      0, 0, 0, 0, 0, 0, 0, 0,
    )

    private val KNIGHT_PST = intArrayOf(
      -50, -40, -30, -30, -30, -30, -40, -50,
      -40, -20, 0, 0, 0, 0, -20, -40,
      -30, 0, 10, 15, 15, 10, 0, -30,
      -30, 5, 15, 20, 20, 15, 5, -30,
      -30, 0, 15, 20, 20, 15, 0, -30,
      -30, 5, 10, 15, 15, 10, 5, -30,
      -40, -20, 0, 5, 5, 0, -20, -40,
      -50, -40, -30, -30, -30, -30, -40, -50,
    )

    private val BISHOP_PST = intArrayOf(
      -20, -10, -10, -10, -10, -10, -10, -20,
      -10, 0, 0, 0, 0, 0, 0, -10,
      -10, 0, 5, 10, 10, 5, 0, -10,
      -10, 5, 5, 10, 10, 5, 5, -10,
      -10, 0, 10, 10, 10, 10, 0, -10,
      -10, 10, 10, 10, 10, 10, 10, -10,
      -10, 5, 0, 0, 0, 0, 5, -10,
      -20, -10, -10, -10, -10, -10, -10, -20,
    )

    private val ROOK_PST = intArrayOf(
      0, 0, 0, 0, 0, 0, 0, 0,
      5, 10, 10, 10, 10, 10, 10, 5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      -5, 0, 0, 0, 0, 0, 0, -5,
      0, 0, 0, 5, 5, 0, 0, 0,
    )

    private val QUEEN_PST = intArrayOf(
      -20, -10, -10, -5, -5, -10, -10, -20,
      -10, 0, 0, 0, 0, 0, 0, -10,
      -10, 0, 5, 5, 5, 5, 0, -10,
      -5, 0, 5, 5, 5, 5, 0, -5,
      0, 0, 5, 5, 5, 5, 0, -5,
      -10, 5, 5, 5, 5, 5, 0, -10,
      -10, 0, 5, 0, 0, 0, 0, -10,
      -20, -10, -10, -5, -5, -10, -10, -20,
    )

    private val KING_PST = intArrayOf(
      -30, -40, -40, -50, -50, -40, -40, -30,
      -30, -40, -40, -50, -50, -40, -40, -30,
      -30, -40, -40, -50, -50, -40, -40, -30,
      -30, -40, -40, -50, -50, -40, -40, -30,
      -20, -30, -30, -40, -40, -30, -30, -20,
      -10, -20, -20, -20, -20, -20, -20, -10,
      20, 20, 0, 0, 0, 0, 20, 20,
      20, 30, 10, 0, 0, 10, 30, 20,
    )

    internal fun computeBestMove(board: InternalBoard, difficulty: CpuDifficulty): ChessMove? {
      val legal = generateLegalMoves(board).filter { it.promotion == null || it.promotion == ChessPieceType.QUEEN }
      if (legal.isEmpty()) return null
      if (legal.size == 1) return legal.first()

      val lvl = difficulty.ordinal + 1 // 1..10
      val depth =
        when {
          lvl <= 2 -> 1
          lvl <= 6 -> 2
          else -> 3
        }
      val randomnessNoise =
        when {
          lvl <= 1 -> 180
          lvl <= 3 -> 95
          lvl <= 5 -> 45
          lvl <= 7 -> 18
          lvl <= 8 -> 8
          else -> 0
        }

      val ordered = orderMoves(board, legal)
      var bestMove = ordered.first()
      var bestScore = Int.MIN_VALUE + 1

      for (move in ordered) {
        val next = board.copy()
        applyMoveOnBoard(next, move)
        val raw = -negamax(next, depth - 1, -1_000_000, 1_000_000)
        val score = if (randomnessNoise > 0) raw + Random.nextInt(-randomnessNoise, randomnessNoise + 1) else raw
        if (score > bestScore) {
          bestScore = score
          bestMove = move
        }
      }
      return bestMove
    }

    private fun negamax(board: InternalBoard, depth: Int, alphaInit: Int, beta: Int): Int {
      val legal = generateLegalMoves(board)
      if (legal.isEmpty()) {
        return if (isKingInCheck(board, board.whiteTurn)) -500_000 - depth * 100 else 0
      }
      if (depth <= 0) {
        return evaluateBoard(board)
      }

      var alpha = alphaInit
      var best = Int.MIN_VALUE + 1
      val ordered = orderMoves(board, legal)

      for (m in ordered) {
        if (m.promotion != null && m.promotion != ChessPieceType.QUEEN) continue
        val next = board.copy()
        applyMoveOnBoard(next, m)
        val score = -negamax(next, depth - 1, -beta, -alpha)
        if (score > best) best = score
        if (best > alpha) alpha = best
        if (alpha >= beta) break
      }
      return best
    }

    private fun orderMoves(board: InternalBoard, moves: List<ChessMove>): List<ChessMove> =
      moves.sortedByDescending { m ->
        val victim = board.cells[m.to]
        val attacker = board.cells[m.from]
        var s = 0
        if (victim != null) s += victim.type.value * 10 - (attacker?.type?.value ?: 0)
        if (m.promotion != null) s += 800
        if (m.isCastleKingSide || m.isCastleQueenSide) s += 60
        s
      }

    private fun evaluateBoard(board: InternalBoard): Int {
      var whiteScore = 0
      for (sq in 0..63) {
        val p = board.cells[sq] ?: continue
        val pstSq = if (p.isWhite) sq else (7 - sq / 8) * 8 + (sq % 8)
        val pst =
          when (p.type) {
            ChessPieceType.PAWN -> PAWN_PST[pstSq]
            ChessPieceType.KNIGHT -> KNIGHT_PST[pstSq]
            ChessPieceType.BISHOP -> BISHOP_PST[pstSq]
            ChessPieceType.ROOK -> ROOK_PST[pstSq]
            ChessPieceType.QUEEN -> QUEEN_PST[pstSq]
            ChessPieceType.KING -> KING_PST[pstSq]
          }
        val v = p.type.value + pst
        if (p.isWhite) whiteScore += v else whiteScore -= v
      }
      return if (board.whiteTurn) whiteScore else -whiteScore
    }
  }
}
