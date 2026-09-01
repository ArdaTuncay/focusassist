package com.ardatuncay.focusassist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ardatuncay.focusassist.data.local.dao.FocusSessionDao
import com.ardatuncay.focusassist.data.local.dao.TaskDao
import com.ardatuncay.focusassist.data.local.dao.UserPreferencesDao
import com.ardatuncay.focusassist.data.local.entity.FocusSessionEntity
import com.ardatuncay.focusassist.data.local.entity.TaskEntity
import com.ardatuncay.focusassist.data.local.entity.UserPreferencesEntity

@Database(
    entities = [TaskEntity::class, FocusSessionEntity::class, UserPreferencesEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun userPreferencesDao(): UserPreferencesDao

    companion object {
        private const val DATABASE_NAME = "focusassist.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
    }
}
