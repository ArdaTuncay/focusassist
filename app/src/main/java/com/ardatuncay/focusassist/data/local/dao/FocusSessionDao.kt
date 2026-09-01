package com.ardatuncay.focusassist.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.ardatuncay.focusassist.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    // endedAtMillis IS NULL = hâlâ devam ediyor. Aynı anda en fazla bir aktif oturum olması bekleniyor
    // (FocusScreen zaten "başlat" düğmesini tek bir aktif oturumla sınırlıyor).
    @Query("SELECT * FROM focus_sessions WHERE endedAtMillis IS NULL ORDER BY startedAtMillis DESC LIMIT 1")
    suspend fun findActiveSession(): FocusSessionEntity?

    @Insert
    suspend fun insert(session: FocusSessionEntity): Long

    @Update
    suspend fun update(session: FocusSessionEntity)
}
