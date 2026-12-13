package com.example.chess.engine

object ChessRules {

    const val STARTING_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun startingState(): BoardState = fromFen(STARTING_FEN)

    fun fromFen(fen: String): BoardState {
        val parts = fen.trim().split(Regex("\\s+"))
        require(parts.size >= 4) { "Invalid FEN (expected at least 4 fields): $fen" }

        val rows = parts[0].split('/')
        require(rows.size == 8) { "Invalid FEN board rows: ${parts[0]}" }

        val squares = MutableList<ChessPiece?>(64) { null }
        for ((rowIdx, rowStr) in rows.withIndex()) {
            val rank = 7 - rowIdx
            var file = 0
            for (ch in rowStr) {
                if (ch.isDigit()) {
                    file += ch.digitToInt()
                } else {
                    require(file in 0..7) { "FEN row overflow in $rowStr" }
                    val parsed = PieceType.fromFenChar(ch)
                        ?: throw IllegalArgumentException("Invalid FEN piece char: $ch")
                    squares[rank * 8 + file] = ChessPiece(parsed.first, parsed.second)
                    file++
                }
            }
            require(file == 8) { "FEN row width != 8 in $rowStr" }
        }

        val sideToMove = when (parts[1]) {
            "w" -> PieceColor.WHITE
            "b" -> PieceColor.BLACK
            else -> throw IllegalArgumentException("Invalid FEN side to move: ${parts[1]}")
        }

        val castling = CastlingRights.fromFen(parts[2])
        val ep = if (parts[3] == "-") null else {
            Square.fromAlgebraic(parts[3])
                ?: throw IllegalArgumentException("Invalid FEN en passant square: ${parts[3]}")
        }

        val halfmove = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val fullmove = parts.getOrNull(5)?.toIntOrNull()?.coerceAtLeast(1) ?: 1

        return BoardState(
            board = squares,
            sideToMove = sideToMove,
            castlingRights = castling,
            enPassantTarget = ep,
            halfmoveClock = halfmove,
            fullmoveNumber = fullmove
        )
    }

    fun toFen(state: BoardState): String {
        val placement = buildString {
            for (rank in 7 downTo 0) {
                var empty = 0
                for (file in 0..7) {
                    val piece = state.pieceAt(file, rank)
                    if (piece == null) {
                        empty++
                    } else {
                        if (empty > 0) {
                            append(empty)
                            empty = 0
                        }
                        append(piece.type.fenChar(piece.color))
                    }
                }
                if (empty > 0) append(empty)
                if (rank > 0) append('/')
            }
        }
        val side = if (state.sideToMove == PieceColor.WHITE) "w" else "b"
        val castling = state.castlingRights.toFen()
        val ep = state.enPassantTarget?.algebraic ?: "-"
        return "$placement $side $castling $ep ${state.halfmoveClock} ${state.fullmoveNumber}"
    }

    fun positionKey(state: BoardState): String {
        val fenParts = toFen(state).split(' ')
        // FIDE repetition checks piece placement, active color, castling, and actual legal ep target
        val hasLegalEp = if (state.enPassantTarget == null) {
            false
        } else {
            legalMoves(state).any { it.isEnPassant }
        }
        val epField = if (hasLegalEp) fenParts[3] else "-"
        return "${fenParts[0]} ${fenParts[1]} ${fenParts[2]} $epField"
    }

    fun findKing(state: BoardState, color: PieceColor): Square? {
        for (i in 0 until 64) {
            val p = state.board[i]
            if (p != null && p.color == color && p.type == PieceType.KING) {
                return Square.fromIndex(i)
            }
        }
        return null
    }

    fun isInCheck(state: BoardState, color: PieceColor = state.sideToMove): Boolean {
        val kingSq = findKing(state, color) ?: return false
        return isSquareAttacked(state, kingSq, color.opposite())
    }

    fun isSquareAttacked(state: BoardState, target: Square, byColor: PieceColor): Boolean {
        // 1. Pawn attacks
        val pawnAttackRank = if (byColor == PieceColor.WHITE) target.rank - 1 else target.rank + 1
        if (pawnAttackRank in 0..7) {
            for (df in intArrayOf(-1, 1)) {
                val f = target.file + df
                if (f in 0..7) {
                    val p = state.pieceAt(f, pawnAttackRank)
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // 2. Knight attacks
        val knightOffsets = arrayOf(
            intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
            intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
        )
        for (o in knightOffsets) {
            val f = target.file + o[0]
            val r = target.rank + o[1]
            if (f in 0..7 && r in 0..7) {
                val p = state.pieceAt(f, r)
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // 3. King attacks
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val f = target.file + df
                val r = target.rank + dr
                if (f in 0..7 && r in 0..7) {
                    val p = state.pieceAt(f, r)
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // 4. Orthogonal rays (Rook / Queen)
        val orthoDirs = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1)
        )
        for (d in orthoDirs) {
            var f = target.file + d[0]
            var r = target.rank + d[1]
            while (f in 0..7 && r in 0..7) {
                val p = state.pieceAt(f, r)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                f += d[0]
                r += d[1]
            }
        }

        // 5. Diagonal rays (Bishop / Queen)
        val diagDirs = arrayOf(
            intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1)
        )
        for (d in diagDirs) {
            var f = target.file + d[0]
            var r = target.rank + d[1]
            while (f in 0..7 && r in 0..7) {
                val p = state.pieceAt(f, r)
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                f += d[0]
                r += d[1]
            }
        }

        return false
    }

    fun legalMoves(state: BoardState, fromSquare: Square? = null): List<ChessMove> {
        val result = mutableListOf<ChessMove>()
        val color = state.sideToMove
        val startIdx = fromSquare?.index ?: 0
        val endIdx = fromSquare?.index ?: 63

        for (idx in startIdx..endIdx) {
            val piece = state.board[idx] ?: continue
            if (piece.color != color) continue
            val from = Square.fromIndex(idx)
            val candidates = generatePieceCandidates(state, from, piece)
            for (move in candidates) {
                val next = applyMoveUnchecked(state, move)
                if (!isInCheck(next, color)) {
                    result.add(move)
                }
            }
        }
        return result
    }

    private fun generatePieceCandidates(
        state: BoardState,
        from: Square,
        piece: ChessPiece
    ): List<ChessMove> {
        val moves = mutableListOf<ChessMove>()
        val color = piece.color

        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (color == PieceColor.WHITE) 1 else -1
                val startRank = if (color == PieceColor.WHITE) 1 else 6
                val promoRank = if (color == PieceColor.WHITE) 7 else 0

                val oneAhead = from.rank + dir
                if (oneAhead in 0..7 && state.pieceAt(from.file, oneAhead) == null) {
                    val to = Square(from.file, oneAhead)
                    if (oneAhead == promoRank) {
                        addPromotions(moves, from, to, null)
                    } else {
                        moves.add(ChessMove(from, to))
                        val twoAhead = from.rank + dir * 2
                        if (from.rank == startRank && state.pieceAt(from.file, twoAhead) == null) {
                            moves.add(ChessMove(from, Square(from.file, twoAhead)))
                        }
                    }
                }

                // Captures & En Passant
                if (oneAhead in 0..7) {
                    for (df in intArrayOf(-1, 1)) {
                        val f = from.file + df
                        if (f !in 0..7) continue
                        val target = Square(f, oneAhead)
                        val occupant = state.pieceAt(target)
                        if (occupant != null && occupant.color != color) {
                            if (oneAhead == promoRank) {
                                addPromotions(moves, from, target, occupant)
                            } else {
                                moves.add(ChessMove(from, target, capturedPiece = occupant))
                            }
                        } else if (state.enPassantTarget == target) {
                            val epCapturedSquare = Square(f, from.rank)
                            val epPiece = state.pieceAt(epCapturedSquare)
                            if (epPiece != null && epPiece.color != color && epPiece.type == PieceType.PAWN) {
                                moves.add(
                                    ChessMove(
                                        from = from,
                                        to = target,
                                        isEnPassant = true,
                                        capturedPiece = epPiece
                                    )
                                )
                            }
                        }
                    }
                }
            }

            PieceType.KNIGHT -> {
                val offsets = arrayOf(
                    intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
                    intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
                )
                for (o in offsets) {
                    val f = from.file + o[0]
                    val r = from.rank + o[1]
                    if (f !in 0..7 || r !in 0..7) continue
                    val target = Square(f, r)
                    val occupant = state.pieceAt(target)
                    if (occupant == null || occupant.color != color) {
                        moves.add(ChessMove(from, target, capturedPiece = occupant))
                    }
                }
            }

            PieceType.BISHOP -> {
                addSlidingMoves(
                    state, from, color, moves,
                    arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1))
                )
            }

            PieceType.ROOK -> {
                addSlidingMoves(
                    state, from, color, moves,
                    arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1))
                )
            }

            PieceType.QUEEN -> {
                addSlidingMoves(
                    state, from, color, moves,
                    arrayOf(
                        intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1),
                        intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1)
                    )
                )
            }

            PieceType.KING -> {
                for (df in -1..1) {
                    for (dr in -1..1) {
                        if (df == 0 && dr == 0) continue
                        val f = from.file + df
                        val r = from.rank + dr
                        if (f !in 0..7 || r !in 0..7) continue
                        val target = Square(f, r)
                        val occupant = state.pieceAt(target)
                        if (occupant == null || occupant.color != color) {
                            moves.add(ChessMove(from, target, capturedPiece = occupant))
                        }
                    }
                }

                // Castling
                val homeRank = if (color == PieceColor.WHITE) 0 else 7
                if (from.file == 4 && from.rank == homeRank && !isInCheck(state, color)) {
                    val opp = color.opposite()
                    // Kingside
                    val canKingSide = if (color == PieceColor.WHITE) {
                        state.castlingRights.whiteKingSide
                    } else {
                        state.castlingRights.blackKingSide
                    }
                    if (canKingSide &&
                        state.pieceAt(5, homeRank) == null &&
                        state.pieceAt(6, homeRank) == null &&
                        state.pieceAt(7, homeRank)?.let { it.color == color && it.type == PieceType.ROOK } == true &&
                        !isSquareAttacked(state, Square(5, homeRank), opp) &&
                        !isSquareAttacked(state, Square(6, homeRank), opp)
                    ) {
                        moves.add(ChessMove(from, Square(6, homeRank), isCastling = true))
                    }

                    // Queenside
                    val canQueenSide = if (color == PieceColor.WHITE) {
                        state.castlingRights.whiteQueenSide
                    } else {
                        state.castlingRights.blackQueenSide
                    }
                    if (canQueenSide &&
                        state.pieceAt(3, homeRank) == null &&
                        state.pieceAt(2, homeRank) == null &&
                        state.pieceAt(1, homeRank) == null &&
                        state.pieceAt(0, homeRank)?.let { it.color == color && it.type == PieceType.ROOK } == true &&
                        !isSquareAttacked(state, Square(3, homeRank), opp) &&
                        !isSquareAttacked(state, Square(2, homeRank), opp)
                    ) {
                        moves.add(ChessMove(from, Square(2, homeRank), isCastling = true))
                    }
                }
            }
        }
        return moves
    }

    private fun addPromotions(
        moves: MutableList<ChessMove>,
        from: Square,
        to: Square,
        captured: ChessPiece?
    ) {
        for (promo in arrayOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
            moves.add(ChessMove(from, to, promotion = promo, capturedPiece = captured))
        }
    }

    private fun addSlidingMoves(
        state: BoardState,
        from: Square,
        color: PieceColor,
        moves: MutableList<ChessMove>,
        dirs: Array<IntArray>
    ) {
        for (d in dirs) {
            var f = from.file + d[0]
            var r = from.rank + d[1]
            while (f in 0..7 && r in 0..7) {
                val target = Square(f, r)
                val occupant = state.pieceAt(target)
                if (occupant == null) {
                    moves.add(ChessMove(from, target))
                } else {
                    if (occupant.color != color) {
                        moves.add(ChessMove(from, target, capturedPiece = occupant))
                    }
                    break
                }
                f += d[0]
                r += d[1]
            }
        }
    }

    fun applyMove(state: BoardState, move: ChessMove): BoardState {
        val legal = legalMoves(state, move.from).firstOrNull {
            it.from == move.from && it.to == move.to && it.promotion == move.promotion
        } ?: throw IllegalArgumentException("Illegal move: ${move.uci} in FEN ${toFen(state)}")
        return applyMoveUnchecked(state, legal)
    }

    private fun applyMoveUnchecked(state: BoardState, move: ChessMove): BoardState {
        val newBoard = state.board.toMutableList()
        val movingPiece = newBoard[move.from.index]
            ?: throw IllegalStateException("No piece on ${move.from.algebraic}")

        newBoard[move.from.index] = null

        if (move.isEnPassant) {
            val capturedPawnSq = Square(move.to.file, move.from.rank)
            newBoard[capturedPawnSq.index] = null
        }

        if (move.isCastling) {
            val rank = move.from.rank
            if (move.to.file == 6) {
                // Kingside rook h -> f
                newBoard[Square(5, rank).index] = newBoard[Square(7, rank).index]
                newBoard[Square(7, rank).index] = null
            } else if (move.to.file == 2) {
                // Queenside rook a -> d
                newBoard[Square(3, rank).index] = newBoard[Square(0, rank).index]
                newBoard[Square(0, rank).index] = null
            }
        }

        val placedPiece = if (move.promotion != null) {
            ChessPiece(movingPiece.color, move.promotion)
        } else {
            movingPiece
        }
        newBoard[move.to.index] = placedPiece

        // Update castling rights
        var wk = state.castlingRights.whiteKingSide
        var wq = state.castlingRights.whiteQueenSide
        var bk = state.castlingRights.blackKingSide
        var bq = state.castlingRights.blackQueenSide

        if (movingPiece.type == PieceType.KING) {
            if (movingPiece.color == PieceColor.WHITE) {
                wk = false; wq = false
            } else {
                bk = false; bq = false
            }
        }
        if (move.from == Square(0, 0) || move.to == Square(0, 0)) wq = false
        if (move.from == Square(7, 0) || move.to == Square(7, 0)) wk = false
        if (move.from == Square(0, 7) || move.to == Square(0, 7)) bq = false
        if (move.from == Square(7, 7) || move.to == Square(7, 7)) bk = false

        // En passant square
        val newEp = if (movingPiece.type == PieceType.PAWN && kotlin.math.abs(move.to.rank - move.from.rank) == 2) {
            Square(move.from.file, (move.from.rank + move.to.rank) / 2)
        } else {
            null
        }

        val isCapture = move.capturedPiece != null || move.isEnPassant
        val newHalfmove = if (movingPiece.type == PieceType.PAWN || isCapture) 0 else state.halfmoveClock + 1
        val newFullmove = if (state.sideToMove == PieceColor.BLACK) state.fullmoveNumber + 1 else state.fullmoveNumber

        return BoardState(
            board = newBoard,
            sideToMove = state.sideToMove.opposite(),
            castlingRights = CastlingRights(wk, wq, bk, bq),
            enPassantTarget = newEp,
            halfmoveClock = newHalfmove,
            fullmoveNumber = newFullmove
        )
    }

    fun toSan(
        state: BoardState,
        move: ChessMove,
        allLegalMoves: List<ChessMove> = legalMoves(state)
    ): String {
        val piece = state.pieceAt(move.from)
            ?: throw IllegalArgumentException("No piece at ${move.from.algebraic}")

        val baseSan = if (move.isCastling) {
            if (move.to.file == 6) "O-O" else "O-O-O"
        } else if (piece.type == PieceType.PAWN) {
            val isCapture = move.capturedPiece != null || move.isEnPassant
            buildString {
                if (isCapture) {
                    append('a' + move.from.file)
                    append('x')
                }
                append(move.to.algebraic)
                if (move.promotion != null) {
                    append('=')
                    append(move.promotion.sanLetter())
                }
            }
        } else {
            val sameTypeMoves = allLegalMoves.filter {
                it.to == move.to &&
                    it.from != move.from &&
                    state.pieceAt(it.from)?.type == piece.type
            }
            val disambiguation = if (sameTypeMoves.isEmpty()) {
                ""
            } else {
                val shareFile = sameTypeMoves.any { it.from.file == move.from.file }
                val shareRank = sameTypeMoves.any { it.from.rank == move.from.rank }
                when {
                    !shareFile -> "${'a' + move.from.file}"
                    !shareRank -> "${'1' + move.from.rank}"
                    else -> move.from.algebraic
                }
            }
            val captureMark = if (move.capturedPiece != null) "x" else ""
            "${piece.type.sanLetter()}$disambiguation$captureMark${move.to.algebraic}"
        }

        val nextState = applyMoveUnchecked(state, move)
        val inCheck = isInCheck(nextState, nextState.sideToMove)
        val suffix = if (inCheck) {
            if (legalMoves(nextState).isEmpty()) "#" else "+"
        } else {
            ""
        }
        return "$baseSan$suffix"
    }

    fun parseSan(state: BoardState, rawSan: String): ChessMove? {
        val normalized = rawSan.trim()
            .replace("0-0-0", "O-O-O")
            .replace("0-0", "O-O")
            .trimEnd('+', '#', '!', '?')

        if (normalized.isEmpty()) return null
        val legal = legalMoves(state)
        for (move in legal) {
            val san = toSan(state, move, legal).trimEnd('+', '#')
            if (san == normalized) return move
        }
        return null
    }

    fun parseUci(state: BoardState, uci: String): ChessMove? {
        val clean = uci.trim().lowercase()
        if (clean.length < 4) return null
        val from = Square.fromAlgebraic(clean.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(clean.substring(2, 4)) ?: return null
        val promo = if (clean.length >= 5) PieceType.fromSanLetter(clean[4]) else null
        return legalMoves(state, from).firstOrNull {
            it.to == to && it.promotion == promo
        }
    }

    fun isInsufficientMaterial(state: BoardState): Boolean {
        val whitePieces = mutableListOf<Pair<PieceType, Square>>()
        val blackPieces = mutableListOf<Pair<PieceType, Square>>()
        for (i in 0 until 64) {
            val p = state.board[i] ?: continue
            if (p.type == PieceType.KING) continue
            val sq = Square.fromIndex(i)
            if (p.color == PieceColor.WHITE) whitePieces.add(p.type to sq)
            else blackPieces.add(p.type to sq)
        }
        if (whitePieces.isEmpty() && blackPieces.isEmpty()) return true
        if (whitePieces.size == 1 && blackPieces.isEmpty()) {
            val t = whitePieces[0].first
            return t == PieceType.KNIGHT || t == PieceType.BISHOP
        }
        if (blackPieces.size == 1 && whitePieces.isEmpty()) {
            val t = blackPieces[0].first
            return t == PieceType.KNIGHT || t == PieceType.BISHOP
        }
        if (whitePieces.size == 1 && blackPieces.size == 1 &&
            whitePieces[0].first == PieceType.BISHOP &&
            blackPieces[0].first == PieceType.BISHOP
        ) {
            return whitePieces[0].second.isLight == blackPieces[0].second.isLight
        }
        return false
    }

    fun evaluateStatus(state: BoardState, positionCounts: Map<String, Int>): GameStatus {
        val hasMoves = legalMoves(state).isNotEmpty()
        val inCheck = isInCheck(state, state.sideToMove)
        if (!hasMoves) {
            return if (inCheck) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (isInsufficientMaterial(state)) return GameStatus.DRAW_INSUFFICIENT_MATERIAL
        val key = positionKey(state)
        if ((positionCounts[key] ?: 0) >= 3) return GameStatus.DRAW_THREEFOLD_REPETITION
        if (state.halfmoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE_RULE
        return if (inCheck) GameStatus.CHECK else GameStatus.IN_PROGRESS
    }
}
