package com.example

import com.example.chess.engine.ChessGame
import com.example.data.seed.OpeningsCatalogPart1
import com.example.data.seed.OpeningsCatalogPart2
import com.example.data.seed.QuizzesCatalog
import com.example.data.seed.TrapsCatalogPart1
import com.example.data.seed.TrapsCatalogPart2
import com.example.data.seed.TrapsCatalogPart3
import com.example.data.seed.TrapsCatalogPart4
import com.example.data.seed.toDetail
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentIntegrityTest {

    @Test
    fun verifyAllOpeningsAreCount50PlusAndLegal() {
        val allOpenings = OpeningsCatalogPart1.list + OpeningsCatalogPart2.list
        assertTrue("Expected >= 50 openings, got ${allOpenings.size}", allOpenings.size >= 50)

        val seenIds = mutableSetOf<String>()
        val seenNames = mutableSetOf<String>()

        for (entity in allOpenings) {
            assertTrue("Duplicate opening id: ${entity.id}", seenIds.add(entity.id))
            assertTrue("Duplicate opening name: ${entity.nameEn}", seenNames.add(entity.nameEn))

            val detail = entity.toDetail()
            assertTrue("Opening ${entity.id} has empty main line", detail.mainLineMoves.isNotEmpty())
            ChessGame.replaySanLine(detail.mainLineMoves, entity.startFen)

            for (variation in detail.variations) {
                assertTrue("Variation in ${entity.id} is empty", variation.movesSan.isNotEmpty())
                ChessGame.replaySanLine(variation.movesSan, entity.startFen)
            }
        }
    }

    @Test
    fun verifyAllTrapsAreCount100PlusAndBothContinuationsLegal() {
        val allTraps = TrapsCatalogPart1.list + TrapsCatalogPart2.list +
            TrapsCatalogPart3.list + TrapsCatalogPart4.list
        assertTrue("Expected >= 100 traps, got ${allTraps.size}", allTraps.size >= 100)

        val seenIds = mutableSetOf<String>()
        val seenNames = mutableSetOf<String>()

        val allOpenings = OpeningsCatalogPart1.list + OpeningsCatalogPart2.list
        val openingIds = allOpenings.map { it.id }.toSet()

        val errors = mutableListOf<String>()
        for (entity in allTraps) {
            if (!seenIds.add(entity.id)) errors.add("Duplicate trap id: ${entity.id}")
            if (!seenNames.add(entity.nameEn)) errors.add("Duplicate trap name: ${entity.nameEn}")
            if (entity.openingId !in openingIds) {
                errors.add("Trap ${entity.id} references unknown openingId: ${entity.openingId}")
            }

            val detail = entity.toDetail()
            if (detail.winningLine.isEmpty()) errors.add("Trap ${entity.id} empty winning line")
            if (detail.defensiveLine.isEmpty()) errors.add("Trap ${entity.id} empty defensive line")

            runCatching {
                val g = ChessGame(entity.startFen)
                (detail.setupMoves + entity.mistakeMoveSan).forEach { san ->
                    check(g.makeSanMove(san) != null) { "Illegal setup/mistake move '$san'" }
                }
                if (g.state.sideToMove != detail.attackingColor) {
                    errors.add(
                        "SIDE ${entity.id}: sideToMove after mistake is ${g.state.sideToMove}, expected ${detail.attackingColor}"
                    )
                }
                val attackSequence = detail.setupMoves + entity.mistakeMoveSan + detail.winningLine
                ChessGame.replaySanLine(attackSequence, entity.startFen)
            }.onFailure { errors.add("ATK ${entity.id}: ${it.message}") }

            runCatching {
                val defenseSequence = detail.setupMoves + detail.defensiveLine
                ChessGame.replaySanLine(defenseSequence, entity.startFen)
            }.onFailure { errors.add("DEF ${entity.id}: ${it.message}") }
        }
        val trapIds = allTraps.map { it.id }.toSet()
        for (op in allOpenings) {
            for (tid in op.toDetail().relatedTrapIds) {
                if (tid !in trapIds) errors.add("Opening ${op.id} references unknown trapId: $tid")
            }
        }
        assertTrue("Trap errors (${errors.size}):\n${errors.joinToString("\n")}", errors.isEmpty())
    }

    @Test
    fun verifyAllQuizzesAreLegalAndValid() {
        val quizzes = QuizzesCatalog.buildList()
        assertTrue(quizzes.size >= 20)
        for (q in quizzes) {
            val game = ChessGame(q.fen)
            val expected = q.expectedMoveSan
            if (expected != null) {
                val played = game.makeSanMove(expected)
                assertTrue("Quiz ${q.id} expected move $expected is illegal in ${q.fen}", played != null)
            }
        }
    }
}
