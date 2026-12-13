package com.example.chess.engine

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType {
    PAWN,
    KNIGHT,
    BISHOP,
    ROOK,
    QUEEN,
    KING;

    fun sanLetter(): String = when (this) {
        PAWN -> ""
        KNIGHT -> "N"
        BISHOP -> "B"
        ROOK -> "R"
        QUEEN -> "Q"
        KING -> "K"
    }

    fun fenChar(color: PieceColor): Char {
        val c = when (this) {
            PAWN -> 'p'
            KNIGHT -> 'n'
            BISHOP -> 'b'
            ROOK -> 'r'
            QUEEN -> 'q'
            KING -> 'k'
        }
        return if (color == PieceColor.WHITE) c.uppercaseChar() else c
    }

    companion object {
        fun fromFenChar(c: Char): Pair<PieceColor, PieceType>? {
            val color = if (c.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
            val type = when (c.lowercaseChar()) {
                'p' -> PAWN
                'n' -> KNIGHT
                'b' -> BISHOP
                'r' -> ROOK
                'q' -> QUEEN
                'k' -> KING
                else -> return null
            }
            return color to type
        }

        fun fromSanLetter(c: Char): PieceType? = when (c.uppercaseChar()) {
            'N' -> KNIGHT
            'B' -> BISHOP
            'R' -> ROOK
            'Q' -> QUEEN
            'K' -> KING
            else -> null
        }
    }
}

data class ChessPiece(
    val color: PieceColor,
    val type: PieceType
)

data class Square(
    val file: Int, // 0..7 -> a..h
    val rank: Int  // 0..7 -> 1..8
) {
    init {
        require(file in 0..7 && rank in 0..7) { "Invalid square ($file, $rank)" }
    }

    val index: Int get() = rank * 8 + file

    val algebraic: String get() = "${'a' + file}${'1' + rank}"

    val isLight: Boolean get() = (file + rank) % 2 != 0

    companion object {
        fun fromIndex(index: Int): Square = Square(index % 8, index / 8)

        fun fromAlgebraic(sq: String): Square? {
            if (sq.length != 2) return null
            val f = sq[0].lowercaseChar() - 'a'
            val r = sq[1] - '1'
            if (f !in 0..7 || r !in 0..7) return null
            return Square(f, r)
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFen(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }

    companion object {
        val NONE = CastlingRights(false, false, false, false)

        fun fromFen(str: String): CastlingRights {
            if (str == "-") return NONE
            return CastlingRights(
                whiteKingSide = 'K' in str,
                whiteQueenSide = 'Q' in str,
                blackKingSide = 'k' in str,
                blackQueenSide = 'q' in str
            )
        }
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isEnPassant: Boolean = false,
    val isCastling: Boolean = false,
    val capturedPiece: ChessPiece? = null
) {
    val uci: String
        get() = buildString {
            append(from.algebraic)
            append(to.algebraic)
            if (promotion != null) {
                append(promotion.fenChar(PieceColor.BLACK))
            }
        }
}

data class PlayedMove(
    val move: ChessMove,
    val san: String,
    val fenAfter: String,
    val piece: ChessPiece,
    val isCheck: Boolean = false,
    val isCheckmate: Boolean = false
)

enum class GameStatus {
    IN_PROGRESS,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_THREEFOLD_REPETITION,
    DRAW_FIFTY_MOVE_RULE;

    val isGameOver: Boolean
        get() = this != IN_PROGRESS && this != CHECK

    val isDraw: Boolean
        get() = this == STALEMATE ||
            this == DRAW_INSUFFICIENT_MATERIAL ||
            this == DRAW_THREEFOLD_REPETITION ||
            this == DRAW_FIFTY_MOVE_RULE
}

data class BoardState(
    val board: List<ChessPiece?>, // 64 squares: index = rank * 8 + file (0 = a1, 7 = h1, 63 = h8)
    val sideToMove: PieceColor,
    val castlingRights: CastlingRights,
    val enPassantTarget: Square?,
    val halfmoveClock: Int,
    val fullmoveNumber: Int
) {
    init {
        require(board.size == 64) { "Board must have exactly 64 squares" }
    }

    fun pieceAt(square: Square): ChessPiece? = board[square.index]

    fun pieceAt(file: Int, rank: Int): ChessPiece? {
        if (file !in 0..7 || rank !in 0..7) return null
        return board[rank * 8 + file]
    }
}
