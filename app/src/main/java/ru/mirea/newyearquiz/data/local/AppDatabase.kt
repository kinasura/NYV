package ru.mirea.newyearquiz.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Локальная база данных приложения.
 * Реализация — singleton с двойной проверкой блокировки (без Hilt).
 */
@Database(entities = [PackEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun packDao(): PackDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "newyear_quiz.db"
                ).build().also { INSTANCE = it }
            }
    }
}
