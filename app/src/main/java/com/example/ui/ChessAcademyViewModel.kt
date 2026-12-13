package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ChessAcademyDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.FavoriteEntity
import com.example.data.model.LearningHistoryEntity
import com.example.data.model.OpeningDetail
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.TrapDetail
import com.example.data.model.UserProgressEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.data.repository.ChessAcademyRepository
import com.example.ui.board.BoardColorTheme
import com.example.ui.board.PieceStyle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ProgressStats(
    val totalOpenings: Int = 54,
    val completedOpenings: Int = 0,
    val totalTraps: Int = 104,
    val studiedTraps: Int = 0,
    val completedExercises: Int = 0,
    val quizAttempts: Int = 0,
    val quizCorrect: Int = 0,
    val quizAccuracyPercent: Int = 0,
    val streakDays: Int = 0,
    val overallProgressPercent: Int = 0
)

data class AcademyUiState(
    val isReady: Boolean = false,
    val settings: UserSettings = UserSettings(),
    val openings: List<OpeningDetail> = emptyList(),
    val traps: List<TrapDetail> = emptyList(),
    val quizzes: List<QuizQuestionEntity> = emptyList(),
    val favoriteOpeningIds: Set<String> = emptySet(),
    val favoriteTrapIds: Set<String> = emptySet(),
    val progressMap: Map<String, UserProgressEntity> = emptyMap(),
    val recentHistory: List<LearningHistoryEntity> = emptyList(),
    val stats: ProgressStats = ProgressStats()
)

class ChessAcademyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ChessAcademyDatabase.getInstance(application)
    private val repository = ChessAcademyRepository(db)
    private val prefsRepo = UserPreferencesRepository(application)

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    private val coreDataFlow = combine(
        repository.openings,
        repository.traps,
        repository.quizzes,
        repository.favorites
    ) { openings, traps, quizzes, favs ->
        Quad(openings, traps, quizzes, favs)
    }

    private val userProgressFlow = combine(
        repository.progress,
        repository.recentHistory,
        repository.activeDays
    ) { prog, hist, days ->
        Triple(prog, hist, days)
    }

    val uiState: StateFlow<AcademyUiState> = combine(
        prefsRepo.settingsFlow,
        coreDataFlow,
        userProgressFlow
    ) { settings, core, progTriple ->
        val (openings, traps, quizzes, favs) = core
        val (progressList, history, activeDays) = progTriple

        val favOpenings = favs.filter { it.itemType == "OPENING" }.map { it.itemId }.toSet()
        val favTraps = favs.filter { it.itemType == "TRAP" }.map { it.itemId }.toSet()
        val progressMap = progressList.associateBy { "${it.itemType}:${it.itemId}" }

        val completedOpenings = progressList.count { it.itemType == "OPENING" && it.completed }
        val studiedTraps = progressList.count { it.itemType == "TRAP" && it.completed }
        val quizEntries = progressList.filter { it.itemType == "QUIZ" }
        val completedQuizzes = quizEntries.count { it.completed }
        val quizAttempts = quizEntries.sumOf { it.attempts }
        val quizCorrect = quizEntries.sumOf { it.correctAttempts }
        val accuracy = if (quizAttempts > 0) ((quizCorrect * 100f) / quizAttempts).toInt().coerceIn(0, 100) else 0

        val totalItems = maxOf(1, openings.size + traps.size + quizzes.size)
        val completedTotal = completedOpenings + studiedTraps + completedQuizzes
        val overallPct = ((completedTotal * 100f) / totalItems).toInt().coerceIn(0, 100)

        AcademyUiState(
            isReady = openings.isNotEmpty() && traps.isNotEmpty(),
            settings = settings,
            openings = openings,
            traps = traps,
            quizzes = quizzes,
            favoriteOpeningIds = favOpenings,
            favoriteTrapIds = favTraps,
            progressMap = progressMap,
            recentHistory = history,
            stats = ProgressStats(
                totalOpenings = openings.size,
                completedOpenings = completedOpenings,
                totalTraps = traps.size,
                studiedTraps = studiedTraps,
                completedExercises = completedQuizzes + studiedTraps,
                quizAttempts = quizAttempts,
                quizCorrect = quizCorrect,
                quizAccuracyPercent = accuracy,
                streakDays = computeStreak(activeDays),
                overallProgressPercent = overallPct
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AcademyUiState()
    )

    private fun computeStreak(daysDesc: List<Long>): Int {
        if (daysDesc.isEmpty()) return 0
        val today = LocalDate.now().toEpochDay()
        val set = daysDesc.toSet()
        var cursor = if (today in set) today else if ((today - 1) in set) today - 1 else return 0
        var streak = 0
        while (cursor in set) {
            streak++
            cursor--
        }
        return streak
    }

    fun toggleFavoriteOpening(openingId: String) {
        val current = openingId in uiState.value.favoriteOpeningIds
        viewModelScope.launch {
            repository.toggleFavorite(openingId, "OPENING", current)
        }
    }

    fun toggleFavoriteTrap(trapId: String) {
        val current = trapId in uiState.value.favoriteTrapIds
        viewModelScope.launch {
            repository.toggleFavorite(trapId, "TRAP", current)
        }
    }

    fun recordOpeningStep(opening: OpeningDetail, stepIndex: Int, completed: Boolean) {
        viewModelScope.launch {
            repository.recordOpeningStep(opening, stepIndex, completed)
        }
    }

    fun recordTrapSolved(trap: TrapDetail, solved: Boolean, stepIndex: Int) {
        viewModelScope.launch {
            repository.recordTrapTraining(trap, solved, stepIndex)
        }
    }

    fun recordQuizAnswer(quiz: QuizQuestionEntity, correct: Boolean) {
        viewModelScope.launch {
            repository.recordQuizAnswer(quiz.id, quiz.questionEn, quiz.questionFa, correct)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setBoardTheme(theme: BoardColorTheme) {
        viewModelScope.launch { prefsRepo.setBoardTheme(theme) }
    }

    fun setPieceStyle(style: PieceStyle) {
        viewModelScope.launch { prefsRepo.setPieceStyle(style) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundEnabled(enabled) }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAnimationsEnabled(enabled) }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun resetProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
