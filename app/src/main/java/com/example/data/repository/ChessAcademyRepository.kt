package com.example.data.repository

import com.example.data.local.ChessAcademyDatabase
import com.example.data.model.FavoriteEntity
import com.example.data.model.LearningHistoryEntity
import com.example.data.model.OpeningDetail
import com.example.data.model.OpeningEntity
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.TrapDetail
import com.example.data.model.TrapEntity
import com.example.data.model.UserProgressEntity
import com.example.data.seed.OpeningsCatalogPart1
import com.example.data.seed.OpeningsCatalogPart2
import com.example.data.seed.QuizzesCatalog
import com.example.data.seed.TrapsCatalogPart1
import com.example.data.seed.TrapsCatalogPart2
import com.example.data.seed.TrapsCatalogPart3
import com.example.data.seed.TrapsCatalogPart4
import com.example.data.seed.toDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate

class ChessAcademyRepository(private val db: ChessAcademyDatabase) {

    private val openingDao = db.openingDao()
    private val trapDao = db.trapDao()
    private val quizDao = db.quizDao()
    private val favoriteDao = db.favoriteDao()
    private val progressDao = db.progressDao()

    val openings: Flow<List<OpeningDetail>> =
        openingDao.observeAll().map { list -> list.map { it.toDetail() } }

    val traps: Flow<List<TrapDetail>> =
        trapDao.observeAll().map { list -> list.map { it.toDetail() } }

    val quizzes: Flow<List<QuizQuestionEntity>> = quizDao.observeAll()

    val favorites: Flow<List<FavoriteEntity>> = favoriteDao.observeAll()

    val progress: Flow<List<UserProgressEntity>> = progressDao.observeAllProgress()

    val recentHistory: Flow<List<LearningHistoryEntity>> = progressDao.observeRecentHistory()

    val activeDays: Flow<List<Long>> = progressDao.observeActiveDays()

    fun observeOpening(id: String): Flow<OpeningDetail?> =
        openingDao.observeById(id).map { it?.toDetail() }

    fun observeTrap(id: String): Flow<TrapDetail?> =
        trapDao.observeById(id).map { it?.toDetail() }

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        val allOpenings: List<OpeningEntity> = OpeningsCatalogPart1.list + OpeningsCatalogPart2.list
        val allTraps: List<TrapEntity> =
            TrapsCatalogPart1.list + TrapsCatalogPart2.list + TrapsCatalogPart3.list + TrapsCatalogPart4.list
        val allQuizzes: List<QuizQuestionEntity> = QuizzesCatalog.buildList()

        if (openingDao.count() != allOpenings.size) {
            openingDao.insertAll(allOpenings)
        }
        if (trapDao.count() != allTraps.size) {
            trapDao.insertAll(allTraps)
        }
        if (quizDao.count() != allQuizzes.size) {
            quizDao.insertAll(allQuizzes)
        }
    }

    suspend fun toggleFavorite(itemId: String, itemType: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            favoriteDao.delete(itemId, itemType)
        } else {
            favoriteDao.insert(FavoriteEntity(itemId = itemId, itemType = itemType))
        }
    }

    suspend fun recordOpeningStep(
        opening: OpeningDetail,
        stepIndex: Int,
        completed: Boolean
    ) {
        val existing = progressDao.getProgress(opening.entity.id, "OPENING")
        val updated = UserProgressEntity(
            itemId = opening.entity.id,
            itemType = "OPENING",
            completed = (existing?.completed == true) || completed,
            lastStepIndex = stepIndex,
            attempts = (existing?.attempts ?: 0) + 1,
            correctAttempts = (existing?.correctAttempts ?: 0) + if (completed) 1 else 0,
            updatedAt = System.currentTimeMillis()
        )
        progressDao.upsertProgress(updated)
        recordActivity(opening.entity.id, "OPENING", opening.entity.nameEn, opening.entity.nameFa)
    }

    suspend fun recordTrapTraining(
        trap: TrapDetail,
        solved: Boolean,
        stepIndex: Int
    ) {
        val existing = progressDao.getProgress(trap.entity.id, "TRAP")
        val updated = UserProgressEntity(
            itemId = trap.entity.id,
            itemType = "TRAP",
            completed = (existing?.completed == true) || solved,
            lastStepIndex = stepIndex,
            attempts = (existing?.attempts ?: 0) + 1,
            correctAttempts = (existing?.correctAttempts ?: 0) + if (solved) 1 else 0,
            updatedAt = System.currentTimeMillis()
        )
        progressDao.upsertProgress(updated)
        recordActivity(trap.entity.id, "TRAP", trap.entity.nameEn, trap.entity.nameFa)
    }

    suspend fun recordQuizAnswer(
        quizId: String,
        titleEn: String,
        titleFa: String,
        correct: Boolean
    ) {
        val existing = progressDao.getProgress(quizId, "QUIZ")
        val updated = UserProgressEntity(
            itemId = quizId,
            itemType = "QUIZ",
            completed = (existing?.completed == true) || correct,
            lastStepIndex = 0,
            attempts = (existing?.attempts ?: 0) + 1,
            correctAttempts = (existing?.correctAttempts ?: 0) + if (correct) 1 else 0,
            updatedAt = System.currentTimeMillis()
        )
        progressDao.upsertProgress(updated)
        recordActivity(quizId, "QUIZ", titleEn, titleFa)
    }

    private suspend fun recordActivity(
        itemId: String,
        itemType: String,
        titleEn: String,
        titleFa: String
    ) {
        progressDao.insertHistory(
            LearningHistoryEntity(
                itemId = itemId,
                itemType = itemType,
                titleEn = titleEn,
                titleFa = titleFa,
                dayKey = LocalDate.now().toEpochDay()
            )
        )
    }

    suspend fun resetAllProgress() {
        progressDao.clearProgress()
        progressDao.clearHistory()
        favoriteDao.clearAll()
    }
}
