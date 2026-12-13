package com.example

import com.example.chess.engine.ChessGame
import com.example.chess.engine.ChessRules
import com.example.chess.engine.GameStatus
import com.example.chess.engine.PieceColor
import com.example.chess.engine.PieceType
import com.example.chess.engine.Square
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChessEngineTest {

    @Test
    fun startingPositionHas20LegalMovesAndCorrectOrientation() {
        val state = ChessRules.startingState()
        assertEquals(20, ChessRules.legalMoves(state).size)
        // White queen on d1 (file 3, rank 0)
        assertEquals(PieceType.QUEEN, state.pieceAt(Square.fromAlgebraic("d1")!!)?.type)
        assertEquals(PieceColor.WHITE, state.pieceAt(Square.fromAlgebraic("d1")!!)?.color)
        // Black queen on d8 (file 3, rank 7)
        assertEquals(PieceType.QUEEN, state.pieceAt(Square.fromAlgebraic("d8")!!)?.type)
        assertEquals(PieceColor.BLACK, state.pieceAt(Square.fromAlgebraic("d8")!!)?.color)
        // h1 is light, a1 is dark
        assertTrue(Square.fromAlgebraic("h1")!!.isLight)
        assertFalse(Square.fromAlgebraic("a1")!!.isLight)
    }

    @Test
    fun illegalMoveIsRejected() {
        val game = ChessGame()
        assertNull(game.makeSanMove("e5")) // White pawn cannot move 3 squares
        assertNull(game.makeSanMove("Ke2")) // Blocked by e2 pawn
        assertEquals(0, game.history.size)
    }

    @Test
    fun castlingKingsideAndQueensideWork() {
        val game = ChessGame("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1")
        assertNotNull(game.makeSanMove("O-O"))
        assertEquals(PieceType.ROOK, game.state.pieceAt(Square.fromAlgebraic("f1")!!)?.type)
        assertEquals(PieceType.KING, game.state.pieceAt(Square.fromAlgebraic("g1")!!)?.type)
        assertNotNull(game.makeSanMove("O-O-O"))
        assertEquals(PieceType.ROOK, game.state.pieceAt(Square.fromAlgebraic("d8")!!)?.type)
        assertEquals(PieceType.KING, game.state.pieceAt(Square.fromAlgebraic("c8")!!)?.type)
    }

    @Test
    fun cannotCastleThroughCheck() {
        val game = ChessGame("4r3/8/8/8/8/8/8/4K2R w K - 0 1")
        // f1 is attacked by e8? No, f1 is not attacked by e8, let's put rook on f8
        val game2 = ChessGame("5r2/8/8/8/8/8/8/4K2R w K - 0 1")
        assertNull(game2.makeSanMove("O-O"))
    }

    @Test
    fun enPassantCaptureWorks() {
        val game = ChessGame()
        assertNotNull(game.makeSanMove("e4"))
        assertNotNull(game.makeSanMove("a6"))
        assertNotNull(game.makeSanMove("e5"))
        assertNotNull(game.makeSanMove("d5"))
        val played = game.makeSanMove("exd6")
        assertNotNull(played)
        assertTrue(played!!.move.isEnPassant)
        assertNull(game.state.pieceAt(Square.fromAlgebraic("d5")!!))
        assertEquals(PieceType.PAWN, game.state.pieceAt(Square.fromAlgebraic("d6")!!)?.type)
    }

    @Test
    fun pawnPromotionSelectionWorks() {
        val game = ChessGame("4k3/P7/8/8/8/8/8/4K3 w - - 0 1")
        val played = game.makeSanMove("a8=N")
        assertNotNull(played)
        assertEquals(PieceType.KNIGHT, game.state.pieceAt(Square.fromAlgebraic("a8")!!)?.type)
    }

    @Test
    fun foolsMateDetectedAsCheckmate() {
        val game = ChessGame()
        assertNotNull(game.makeSanMove("f3"))
        assertNotNull(game.makeSanMove("e5"))
        assertNotNull(game.makeSanMove("g4"))
        assertNotNull(game.makeSanMove("Qh4#"))
        assertEquals(GameStatus.CHECKMATE, game.status)
    }

    @Test
    fun stalemateAndInsufficientMaterialDetected() {
        val stale = ChessGame("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertEquals(GameStatus.STALEMATE, stale.status)

        val insuff = ChessGame("4k3/8/8/8/8/8/8/4K2N w - - 0 1")
        assertEquals(GameStatus.DRAW_INSUFFICIENT_MATERIAL, insuff.status)
    }

    @Test
    fun threefoldRepetitionAndFiftyMoveDetected() {
        val game = ChessGame()
        repeat(2) {
            game.makeSanMove("Nf3")
            game.makeSanMove("Nf6")
            game.makeSanMove("Ng1")
            game.makeSanMove("Ng8")
        }
        assertEquals(GameStatus.DRAW_THREEFOLD_REPETITION, game.status)

        val fifty = ChessGame("4k3/8/8/8/8/8/8/4K2R w - - 100 60")
        assertEquals(GameStatus.DRAW_FIFTY_MOVE_RULE, fifty.status)
    }

    @Test
    fun undoRedoRestartAndPgnFenRoundTrip() {
        val game = ChessGame()
        game.makeSanMove("e4")
        game.makeSanMove("c5")
        val fenAfterC5 = game.exportFen()
        assertTrue(game.undo())
        assertEquals(1, game.history.size)
        assertTrue(game.redo())
        assertEquals(fenAfterC5, game.exportFen())

        val pgn = game.exportPgn(white = "Player", black = "Student")
        val imported = ChessGame()
        assertTrue(imported.importPgn(pgn).isSuccess)
        assertEquals(fenAfterC5, imported.exportFen())

        imported.restart()
        assertEquals(ChessRules.STARTING_FEN, imported.exportFen())
    }
}
