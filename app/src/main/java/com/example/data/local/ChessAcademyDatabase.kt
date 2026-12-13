package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.FavoriteEntity
import com.example.data.model.LearningHistoryEntity
import com.example.data.model.OpeningEntity
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.TrapEntity
import com.example.data.model.UserProgressEntity

@Database(
    entities = [
        OpeningEntity::class,
        TrapEntity::class,
        QuizQuestionEntity::class,
        FavoriteEntity::class,
        UserProgressEntity::class,
        LearningHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ChessAcademyDatabase : RoomDatabase() {
    abstract fun openingDao(): OpeningDao
    abstract fun trapDao(): TrapDao
    abstract fun quizDao(): QuizDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: ChessAcademyDatabase? = null

        fun getInstance(context: Context): ChessAcademyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChessAcademyDatabase::class.java,
                    "chess_academy.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
