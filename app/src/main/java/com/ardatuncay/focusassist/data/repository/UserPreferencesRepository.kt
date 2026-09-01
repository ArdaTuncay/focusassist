package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.UserPreferencesDao
import com.ardatuncay.focusassist.data.local.entity.UserPreferencesEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class UserPreferencesRepository(private val dao: UserPreferencesDao) {

    fun observe(): Flow<UserPreferencesEntity> = dao.observe().map { it ?: UserPreferencesEntity() }

    suspend fun getCurrentOrDefault(): UserPreferencesEntity = dao.observe().first() ?: UserPreferencesEntity()

    suspend fun update(transform: (UserPreferencesEntity) -> UserPreferencesEntity) {
        dao.upsert(transform(getCurrentOrDefault()))
    }
}
