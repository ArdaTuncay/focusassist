package com.ardatuncay.focusassist.data.local.dao

import androidx.room.Dao
import androidx.room.OnConflictStrategy
import androidx.room.Insert
import androidx.room.Query
import com.ardatuncay.focusassist.data.local.entity.TaskBreakdownCacheEntity

@Dao
interface TaskBreakdownCacheDao {
    @Query("SELECT * FROM task_breakdown_cache WHERE normalizedTaskTitle = :key LIMIT 1")
    suspend fun find(key: String): TaskBreakdownCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TaskBreakdownCacheEntity)
}
