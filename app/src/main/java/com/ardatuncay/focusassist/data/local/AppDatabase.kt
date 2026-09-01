package com.ardatuncay.focusassist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ardatuncay.focusassist.data.local.dao.DistractorAppDao
import com.ardatuncay.focusassist.data.local.dao.FocusSessionDao
import com.ardatuncay.focusassist.data.local.dao.TaskBreakdownCacheDao
import com.ardatuncay.focusassist.data.local.dao.TaskDao
import com.ardatuncay.focusassist.data.local.dao.TimerStateDao
import com.ardatuncay.focusassist.data.local.dao.UserPreferencesDao
import com.ardatuncay.focusassist.data.local.entity.DistractorAppEntity
import com.ardatuncay.focusassist.data.local.entity.FocusSessionEntity
import com.ardatuncay.focusassist.data.local.entity.TaskBreakdownCacheEntity
import com.ardatuncay.focusassist.data.local.entity.TaskEntity
import com.ardatuncay.focusassist.data.local.entity.TimerStateEntity
import com.ardatuncay.focusassist.data.local.entity.UserPreferencesEntity

@Database(
    entities = [
        TaskEntity::class,
        FocusSessionEntity::class,
        UserPreferencesEntity::class,
        TaskBreakdownCacheEntity::class,
        DistractorAppEntity::class,
        TimerStateEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun userPreferencesDao(): UserPreferencesDao
    abstract fun taskBreakdownCacheDao(): TaskBreakdownCacheDao
    abstract fun distractorAppDao(): DistractorAppDao
    abstract fun timerStateDao(): TimerStateDao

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
                )
                    // v1 henüz yayınlanmadı, gerçek kullanıcı verisi yok — Migration nesneleri yazmak
                    // yerine yıkıcı migration kabul edildi. İlk Play Store yayınından sonra bu KALDIRILMALI
                    // ve gerçek Migration sınıfları eklenmeli.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
