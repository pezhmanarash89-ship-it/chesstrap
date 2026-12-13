package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.chess.engine.PieceColor

enum class AppLanguage(val code: String, val displayName: String) {
    PERSIAN("fa", "فارسی"),
    ENGLISH("en", "English");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: PERSIAN
    }
}

enum class OpeningCategory(val titleEn: String, val titleFa: String) {
    OPEN_GAMES("Open Games (1.e4 e5)", "بازی‌های باز (1.e4 e5)"),
    SEMI_OPEN("Semi-Open Games", "بازی‌های نیمه‌باز (1.e4 ...)"),
    CLOSED_GAMES("Closed Games (1.d4 d5)", "بازی‌های بسته (1.d4 d5)"),
    INDIAN_DEFENSES("Indian Defenses", "دفاع‌های هندی"),
    FLANK_OPENINGS("Flank Openings", "گشایش‌های جناحی"),
    OTHER_SYSTEMS("Other Systems", "سایر سیستم‌ها و دفاع‌ها")
}

enum class DifficultyLevel(val titleEn: String, val titleFa: String) {
    BEGINNER("Beginner", "مبتدی"),
    INTERMEDIATE("Intermediate", "متوسط"),
    ADVANCED("Advanced", "پیشرفته")
}

enum class TacticalTheme(val titleEn: String, val titleFa: String) {
    MATING_NET("Mating Net", "تور مات"),
    FORK("Fork", "چنگال"),
    PIN("Pin", "آچمز"),
    SKEWER("Skewer", "سیخ‌کشی"),
    DISCOVERED_ATTACK("Discovered Attack", "حمله برملا"),
    DEFLECTION("Deflection", "منحرف کردن"),
    OVERLOAD("Overloading", "بارگذاری بیش از حد"),
    TRAPPED_PIECE("Trapped Piece", "به دام انداختن مهره"),
    SMOTHERED_MATE("Smothered Mate", "مات خفه"),
    SACRIFICE("Tactical Sacrifice", "قربانی تاکتیکی"),
    BACK_RANK("Back Rank", "عرض آخر")
}

enum class QuizType(val titleEn: String, val titleFa: String) {
    BEST_MOVE("Find Best Move", "یافتن بهترین حرکت"),
    TACTICAL_IDEA("Identify Tactical Idea", "تشخیص ایده تاکتیکی"),
    OPENING_COMPLETION("Complete Opening Line", "تکمیل واریانت گشایش"),
    OPPONENT_MISTAKE("Spot Opponent's Mistake", "یافتن اشتباه حریف"),
    DEFEND_TRAP("Defend Against Trap", "دفاع در برابر تله"),
    MULTIPLE_CHOICE("Chess Concept Quiz", "پرسش چهارگزینه‌ای")
}

data class OpeningMoveExplanation(
    val san: String,
    val explanationEn: String,
    val explanationFa: String
)

data class OpeningVariation(
    val nameEn: String,
    val nameFa: String,
    val movesSan: List<String>,
    val ideaEn: String,
    val ideaFa: String
)

@Entity(tableName = "openings")
data class OpeningEntity(
    @PrimaryKey val id: String,
    val eco: String,
    val category: String,
    val difficulty: String,
    val nameEn: String,
    val nameFa: String,
    val startFen: String,
    val mainLineMovesPipe: String, // e.g., "e4|e5|Nf3|Nc6|Bc4"
    val moveExplanationsSerialized: String,
    val strategicIdeasEn: String,
    val strategicIdeasFa: String,
    val whitePlansEn: String,
    val whitePlansFa: String,
    val blackPlansEn: String,
    val blackPlansFa: String,
    val variationsSerialized: String,
    val commonMistakesEn: String,
    val commonMistakesFa: String,
    val relatedTrapIdsCsv: String,
    val isFeatured: Boolean = false,
    val sortOrder: Int = 0
)

@Entity(tableName = "traps")
data class TrapEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameFa: String,
    val openingId: String,
    val relatedOpeningEn: String,
    val relatedOpeningFa: String,
    val attackingSide: String, // "WHITE" or "BLACK"
    val difficulty: String,
    val theme: String,
    val isClassical: Boolean,
    val startFen: String,
    val setupMovesPipe: String, // moves leading into the trap trigger/mistake
    val mistakeMoveSan: String, // the opponent's blunder move inside or right after setup
    val winningLinePipe: String, // winning continuation after mistake
    val defensiveLinePipe: String, // sound alternative avoiding the trap (diverging from mistakeMoveSan)
    val mistakeExplanationEn: String,
    val mistakeExplanationFa: String,
    val tacticalIdeaEn: String,
    val tacticalIdeaFa: String,
    val defensiveExplanationEn: String,
    val defensiveExplanationFa: String,
    val sortOrder: Int = 0
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val quizType: String,
    val difficulty: String,
    val fen: String,
    val questionEn: String,
    val questionFa: String,
    val expectedMoveSan: String?, // non-null for board-move quizzes
    val optionsEnPipe: String?,   // non-null for multiple choice quizzes
    val optionsFaPipe: String?,
    val correctOptionIndex: Int?,
    val explanationEn: String,
    val explanationFa: String,
    val relatedId: String? = null,
    val sortOrder: Int = 0
)

@Entity(tableName = "favorites", primaryKeys = ["itemId", "itemType"])
data class FavoriteEntity(
    val itemId: String,
    val itemType: String, // "OPENING" or "TRAP"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_progress", primaryKeys = ["itemId", "itemType"])
data class UserProgressEntity(
    val itemId: String,
    val itemType: String, // "OPENING", "TRAP", "QUIZ"
    val completed: Boolean = false,
    val lastStepIndex: Int = 0,
    val attempts: Int = 0,
    val correctAttempts: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_history")
data class LearningHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: String,
    val itemType: String,
    val titleEn: String,
    val titleFa: String,
    val dayKey: Long, // epoch day
    val timestamp: Long = System.currentTimeMillis()
)

data class OpeningDetail(
    val entity: OpeningEntity,
    val categoryEnum: OpeningCategory,
    val difficultyEnum: DifficultyLevel,
    val mainLineMoves: List<String>,
    val moveExplanations: List<OpeningMoveExplanation>,
    val variations: List<OpeningVariation>,
    val relatedTrapIds: List<String>
)

data class TrapDetail(
    val entity: TrapEntity,
    val attackingColor: PieceColor,
    val difficultyEnum: DifficultyLevel,
    val themeEnum: TacticalTheme,
    val setupMoves: List<String>,
    val winningLine: List<String>,
    val defensiveLine: List<String>
)
