package com.ardatuncay.focusassist.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.ardatuncay.focusassist.data.local.entity.TimerStateEntity

@Dao
interface TimerStateDao {
    @Query("SELECT * FROM timer_state WHERE id = :id LIMIT 1")
    suspend fun get(id: Int = TimerStateEntity.SINGLETON_ID): TimerStateEntity?

    @Upsert
    suspend fun upsert(state: TimerStateEntity)

    @Query("DELETE FROM timer_state")
    suspend fun clear()
}
