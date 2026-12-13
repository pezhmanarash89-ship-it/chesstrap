package com.example.data.seed

import com.example.chess.engine.ChessRules
import com.example.data.model.DifficultyLevel
import com.example.data.model.OpeningCategory
import com.example.data.model.OpeningDetail
import com.example.data.model.OpeningEntity
import com.example.data.model.OpeningMoveExplanation
import com.example.data.model.OpeningVariation
import com.example.data.model.TacticalTheme
import com.example.data.model.TrapDetail
import com.example.data.model.TrapEntity
import com.example.chess.engine.PieceColor

object SeedCodec {
    private const val REC_SEP = "\u001E"
    private const val FIELD_SEP = "\u001F"
    private const val SUB_SEP = ","

    fun encodeMoveExplanations(list: List<OpeningMoveExplanation>): String =
        list.joinToString(REC_SEP) { "${it.san}$FIELD_SEP${it.explanationEn}$FIELD_SEP${it.explanationFa}" }

    fun decodeMoveExplanations(raw: String): List<OpeningMoveExplanation> {
        if (raw.isBlank()) return emptyList()
        return raw.split(REC_SEP).mapNotNull { rec ->
            val parts = rec.split(FIELD_SEP)
            if (parts.size >= 3) OpeningMoveExplanation(parts[0], parts[1], parts[2]) else null
        }
    }

    fun encodeVariations(list: List<OpeningVariation>): String =
        list.joinToString(REC_SEP) {
            "${it.nameEn}$FIELD_SEP${it.nameFa}$FIELD_SEP${it.movesSan.joinToString(SUB_SEP)}$FIELD_SEP${it.ideaEn}$FIELD_SEP${it.ideaFa}"
        }

    fun decodeVariations(raw: String): List<OpeningVariation> {
        if (raw.isBlank()) return emptyList()
        return raw.split(REC_SEP).mapNotNull { rec ->
            val parts = rec.split(FIELD_SEP)
            if (parts.size >= 5) {
                OpeningVariation(
                    nameEn = parts[0],
                    nameFa = parts[1],
                    movesSan = parts[2].split(SUB_SEP).filter { it.isNotBlank() },
                    ideaEn = parts[3],
                    ideaFa = parts[4]
                )
            } else null
        }
    }

    fun openingEntity(
        id: String,
        eco: String,
        category: OpeningCategory,
        difficulty: DifficultyLevel,
        nameEn: String,
        nameFa: String,
        moves: List<OpeningMoveExplanation>,
        ideasEn: String,
        ideasFa: String,
        whitePlansEn: String,
        whitePlansFa: String,
        blackPlansEn: String,
        blackPlansFa: String,
        variations: List<OpeningVariation>,
        mistakesEn: String,
        mistakesFa: String,
        relatedTraps: List<String>,
        featured: Boolean = false,
        sortOrder: Int
    ): OpeningEntity = OpeningEntity(
        id = id,
        eco = eco,
        category = category.name,
        difficulty = difficulty.name,
        nameEn = nameEn,
        nameFa = nameFa,
        startFen = ChessRules.STARTING_FEN,
        mainLineMovesPipe = moves.joinToString("|") { it.san },
        moveExplanationsSerialized = encodeMoveExplanations(moves),
        strategicIdeasEn = ideasEn,
        strategicIdeasFa = ideasFa,
        whitePlansEn = whitePlansEn,
        whitePlansFa = whitePlansFa,
        blackPlansEn = blackPlansEn,
        blackPlansFa = blackPlansFa,
        variationsSerialized = encodeVariations(variations),
        commonMistakesEn = mistakesEn,
        commonMistakesFa = mistakesFa,
        relatedTrapIdsCsv = relatedTraps.joinToString(","),
        isFeatured = featured,
        sortOrder = sortOrder
    )

    fun trapEntity(
        id: String,
        nameEn: String,
        nameFa: String,
        openingId: String,
        relatedOpeningEn: String,
        relatedOpeningFa: String,
        side: PieceColor,
        difficulty: DifficultyLevel,
        theme: TacticalTheme,
        isClassical: Boolean,
        setupMoves: List<String>,
        mistakeMoveSan: String,
        winningLine: List<String>,
        defensiveLine: List<String>,
        mistakeExplanationEn: String,
        mistakeExplanationFa: String,
        tacticalIdeaEn: String,
        tacticalIdeaFa: String,
        defensiveExplanationEn: String,
        defensiveExplanationFa: String,
        sortOrder: Int,
        startFen: String = ChessRules.STARTING_FEN
    ): TrapEntity = TrapEntity(
        id = id,
        nameEn = nameEn,
        nameFa = nameFa,
        openingId = openingId,
        relatedOpeningEn = relatedOpeningEn,
        relatedOpeningFa = relatedOpeningFa,
        attackingSide = side.name,
        difficulty = difficulty.name,
        theme = theme.name,
        isClassical = isClassical,
        startFen = startFen,
        setupMovesPipe = setupMoves.joinToString("|"),
        mistakeMoveSan = mistakeMoveSan,
        winningLinePipe = winningLine.joinToString("|"),
        defensiveLinePipe = defensiveLine.joinToString("|"),
        mistakeExplanationEn = mistakeExplanationEn,
        mistakeExplanationFa = mistakeExplanationFa,
        tacticalIdeaEn = tacticalIdeaEn,
        tacticalIdeaFa = tacticalIdeaFa,
        defensiveExplanationEn = defensiveExplanationEn,
        defensiveExplanationFa = defensiveExplanationFa,
        sortOrder = sortOrder
    )
}

fun OpeningEntity.toDetail(): OpeningDetail = OpeningDetail(
    entity = this,
    categoryEnum = OpeningCategory.valueOf(category),
    difficultyEnum = DifficultyLevel.valueOf(difficulty),
    mainLineMoves = mainLineMovesPipe.split("|").filter { it.isNotBlank() },
    moveExplanations = SeedCodec.decodeMoveExplanations(moveExplanationsSerialized),
    variations = SeedCodec.decodeVariations(variationsSerialized),
    relatedTrapIds = relatedTrapIdsCsv.split(",").filter { it.isNotBlank() }
)

fun TrapEntity.toDetail(): TrapDetail = TrapDetail(
    entity = this,
    attackingColor = PieceColor.valueOf(attackingSide),
    difficultyEnum = DifficultyLevel.valueOf(difficulty),
    themeEnum = TacticalTheme.valueOf(theme),
    setupMoves = setupMovesPipe.split("|").filter { it.isNotBlank() },
    winningLine = winningLinePipe.split("|").filter { it.isNotBlank() },
    defensiveLine = defensiveLinePipe.split("|").filter { it.isNotBlank() }
)
