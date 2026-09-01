package com.ardatuncay.focusassist.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ardatuncay.focusassist.data.local.entity.DistractorAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DistractorAppDao {
    @Query("SELECT * FROM distractor_apps ORDER BY label ASC")
    fun observeAll(): Flow<List<DistractorAppEntity>>

    @Query("SELECT packageName FROM distractor_apps")
    suspend fun getPackageNames(): List<String>

    @Query("SELECT label FROM distractor_apps WHERE packageName = :packageName LIMIT 1")
    suspend fun getLabel(packageName: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(app: DistractorAppEntity)

    @Query("DELETE FROM distractor_apps WHERE packageName = :packageName")
    suspend fun deleteByPackageName(packageName: String)
}
