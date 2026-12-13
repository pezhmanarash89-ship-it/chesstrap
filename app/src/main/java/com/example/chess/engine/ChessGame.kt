package com.example.chess.engine

class ChessGame(initialFen: String = ChessRules.STARTING_FEN) {

    var initialFen: String = initialFen
        private set

    var state: BoardState = ChessRules.fromFen(initialFen)
        private set

    private val _history = mutableListOf<PlayedMove>()
    val history: List<PlayedMove> get() = _history.toList()

    private val _redoStack = mutableListOf<PlayedMove>()
    val redoStack: List<PlayedMove> get() = _redoStack.toList()

    private val _positionCounts = mutableMapOf<String, Int>()

    var status: GameStatus = GameStatus.IN_PROGRESS
        private set

    init {
        resetCountsAndEvaluate()
    }

    val canUndo: Boolean get() = _history.isNotEmpty()
    val canRedo: Boolean get() = _redoStack.isNotEmpty()

    val lastMove: ChessMove? get() = _history.lastOrNull()?.move

    fun legalMovesFrom(square: Square): List<ChessMove> = ChessRules.legalMoves(state, square)

    fun allLegalMoves(): List<ChessMove> = ChessRules.legalMoves(state)

    fun makeMove(move: ChessMove): PlayedMove? {
        val allLegal = ChessRules.legalMoves(state)
        val matched = allLegal.firstOrNull {
            it.from == move.from && it.to == move.to && it.promotion == move.promotion
        } ?: return null

        val piece = state.pieceAt(matched.from) ?: return null
        val san = ChessRules.toSan(state, matched, allLegal)
        val nextState = ChessRules.applyMove(state, matched)
        val fenAfter = ChessRules.toFen(nextState)
        val inCheck = ChessRules.isInCheck(nextState, nextState.sideToMove)
        val isMate = inCheck && ChessRules.legalMoves(nextState).isEmpty()

        val played = PlayedMove(
            move = matched,
            san = san,
            fenAfter = fenAfter,
            piece = piece,
            isCheck = inCheck,
            isCheckmate = isMate
        )

        state = nextState
        _history.add(played)
        _redoStack.clear()
        val key = ChessRules.positionKey(state)
        _positionCounts[key] = (_positionCounts[key] ?: 0) + 1
        status = ChessRules.evaluateStatus(state, _positionCounts)
        return played
    }

    fun makeSanMove(san: String): PlayedMove? {
        val move = ChessRules.parseSan(state, san) ?: return null
        return makeMove(move)
    }

    fun undo(): Boolean {
        if (_history.isEmpty()) return false
        val removed = _history.removeAt(_history.lastIndex)
        _redoStack.add(removed)
        rebuildFromHistory()
        return true
    }

    fun redo(): Boolean {
        if (_redoStack.isEmpty()) return false
        val toReplay = _redoStack.removeAt(_redoStack.lastIndex)
        val allLegal = ChessRules.legalMoves(state)
        val matched = allLegal.firstOrNull {
            it.from == toReplay.move.from &&
                it.to == toReplay.move.to &&
                it.promotion == toReplay.move.promotion
        } ?: return false
        state = ChessRules.applyMove(state, matched)
        _history.add(toReplay)
        val key = ChessRules.positionKey(state)
        _positionCounts[key] = (_positionCounts[key] ?: 0) + 1
        status = ChessRules.evaluateStatus(state, _positionCounts)
        return true
    }

    fun restart() {
        _history.clear()
        _redoStack.clear()
        state = ChessRules.fromFen(initialFen)
        resetCountsAndEvaluate()
    }

    fun loadFen(fen: String): Result<Unit> = runCatching {
        val parsed = ChessRules.fromFen(fen)
        initialFen = ChessRules.toFen(parsed)
        state = parsed
        _history.clear()
        _redoStack.clear()
        resetCountsAndEvaluate()
    }

    fun exportFen(): String = ChessRules.toFen(state)

    fun exportPgn(
        event: String = "Chess Academy Practice",
        white: String = "White",
        black: String = "Black"
    ): String = buildString {
        appendLine("""[Event "$event"]""")
        appendLine("""[White "$white"]""")
        appendLine("""[Black "$black"]""")
        if (initialFen != ChessRules.STARTING_FEN) {
            appendLine("""[SetUp "1"]""")
            appendLine("""[FEN "$initialFen"]""")
        }
        val resultTag = when (status) {
            GameStatus.CHECKMATE -> if (state.sideToMove == PieceColor.BLACK) "1-0" else "0-1"
            GameStatus.STALEMATE,
            GameStatus.DRAW_INSUFFICIENT_MATERIAL,
            GameStatus.DRAW_THREEFOLD_REPETITION,
            GameStatus.DRAW_FIFTY_MOVE_RULE -> "1/2-1/2"
            else -> "*"
        }
        appendLine("""[Result "$resultTag"]""")
        appendLine()

        var moveNum = ChessRules.fromFen(initialFen).fullmoveNumber
        var turn = ChessRules.fromFen(initialFen).sideToMove
        _history.forEachIndexed { idx, played ->
            if (turn == PieceColor.WHITE) {
                append("$moveNum. ${played.san}")
            } else {
                if (idx == 0) append("$moveNum... ${played.san}")
                else append(" ${played.san}")
                moveNum++
            }
            if (idx < _history.lastIndex && turn == PieceColor.BLACK) append(' ')
            turn = turn.opposite()
        }
        if (_history.isNotEmpty()) append(' ')
        append(resultTag)
    }.trim()

    fun importPgn(pgnText: String): Result<Unit> = runCatching {
        val headers = mutableMapOf<String, String>()
        val headerRegex = Regex("""\[(\w+)\s+"([^"]*)"\]""")
        for (match in headerRegex.findAll(pgnText)) {
            headers[match.groupValues[1]] = match.groupValues[2]
        }

        val startFen = headers["FEN"] ?: ChessRules.STARTING_FEN
        var body = pgnText
            .replace(headerRegex, " ")
            .replace(Regex("""\{[^}]*}"""), " ") // strip comments
            .replace(Regex(""";[^\n]*"""), " ")   // strip line comments

        // Strip nested variations (...) iteratively
        while (body.contains('(')) {
            val next = body.replace(Regex("""\([^()]*\)"""), " ")
            if (next == body) break
            body = next
        }

        val tokens = body.trim().split(Regex("\\s+")).filter { token ->
            token.isNotBlank() &&
                !token.matches(Regex("""\d+\.+""")) &&
                !token.matches(Regex("""\$\d+""")) &&
                token !in setOf("1-0", "0-1", "1/2-1/2", "*")
        }

        loadFen(startFen).getOrThrow()
        for (rawToken in tokens) {
            val clean = rawToken.replace(Regex("""^\d+\.+"""), "")
            if (clean.isBlank()) continue
            makeSanMove(clean) ?: throw IllegalArgumentException("Illegal PGN move token: $rawToken")
        }
    }

    private fun rebuildFromHistory() {
        var cur = ChessRules.fromFen(initialFen)
        _positionCounts.clear()
        val initKey = ChessRules.positionKey(cur)
        _positionCounts[initKey] = 1
        for (item in _history) {
            cur = ChessRules.applyMove(cur, item.move)
            val key = ChessRules.positionKey(cur)
            _positionCounts[key] = (_positionCounts[key] ?: 0) + 1
        }
        state = cur
        status = ChessRules.evaluateStatus(state, _positionCounts)
    }

    private fun resetCountsAndEvaluate() {
        _positionCounts.clear()
        val key = ChessRules.positionKey(state)
        _positionCounts[key] = 1
        status = ChessRules.evaluateStatus(state, _positionCounts)
    }

    companion object {
        fun replaySanLine(
            movesSan: List<String>,
            startFen: String = ChessRules.STARTING_FEN
        ): List<PlayedMove> {
            val game = ChessGame(startFen)
            for (san in movesSan) {
                game.makeSanMove(san)
                    ?: throw IllegalArgumentException("Illegal move '$san' in line $movesSan (FEN: ${game.exportFen()})")
            }
            return game.history
        }
    }
}
