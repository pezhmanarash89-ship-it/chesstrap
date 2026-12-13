package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.FavoriteEntity
import com.example.data.model.LearningHistoryEntity
import com.example.data.model.OpeningEntity
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.TrapEntity
import com.example.data.model.UserProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OpeningDao {
    @Query("SELECT * FROM openings ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<OpeningEntity>>

    @Query("SELECT * FROM openings WHERE id = :id")
    fun observeById(id: String): Flow<OpeningEntity?>

    @Query("SELECT * FROM openings WHERE id = :id")
    suspend fun getById(id: String): OpeningEntity?

    @Query("SELECT COUNT(*) FROM openings")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<OpeningEntity>)
}

@Dao
interface TrapDao {
    @Query("SELECT * FROM traps ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<TrapEntity>>

    @Query("SELECT * FROM traps WHERE id = :id")
    fun observeById(id: String): Flow<TrapEntity?>

    @Query("SELECT * FROM traps WHERE id = :id")
    suspend fun getById(id: String): TrapEntity?

    @Query("SELECT COUNT(*) FROM traps")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<TrapEntity>)
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_questions ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<QuizQuestionEntity>)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE itemId = :itemId AND itemType = :itemType")
    suspend fun delete(itemId: String, itemType: String)

    @Query("DELETE FROM favorites")
    suspend fun clearAll()
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress ORDER BY updatedAt DESC")
    fun observeAllProgress(): Flow<List<UserProgressEntity>>

    @Query("SELECT * FROM user_progress WHERE itemId = :itemId AND itemType = :itemType")
    suspend fun getProgress(itemId: String, itemType: String): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: UserProgressEntity)

    @Query("DELETE FROM user_progress")
    suspend fun clearProgress()

    @Query("SELECT * FROM learning_history ORDER BY timestamp DESC LIMIT 40")
    fun observeRecentHistory(): Flow<List<LearningHistoryEntity>>

    @Query("SELECT DISTINCT dayKey FROM learning_history ORDER BY dayKey DESC")
    fun observeActiveDays(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: LearningHistoryEntity)

    @Query("DELETE FROM learning_history")
    suspend fun clearHistory()
}
