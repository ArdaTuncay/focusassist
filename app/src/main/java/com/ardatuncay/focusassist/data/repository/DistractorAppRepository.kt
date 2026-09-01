package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.DistractorAppDao
import com.ardatuncay.focusassist.data.local.entity.DistractorAppEntity
import kotlinx.coroutines.flow.Flow

class DistractorAppRepository(private val dao: DistractorAppDao) {

    fun observeAll(): Flow<List<DistractorAppEntity>> = dao.observeAll()

    suspend fun getPackageNames(): Set<String> = dao.getPackageNames().toSet()

    suspend fun getLabel(packageName: String): String? = dao.getLabel(packageName)

    suspend fun setSelected(packageName: String, label: String, selected: Boolean) {
        if (selected) {
            dao.insert(DistractorAppEntity(packageName = packageName, label = label))
        } else {
            dao.deleteByPackageName(packageName)
        }
    }
}
