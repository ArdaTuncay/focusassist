package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.FocusSessionDao
import com.ardatuncay.focusassist.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

class FocusSessionRepository(private val dao: FocusSessionDao) {

    fun observeAll(): Flow<List<FocusSessionEntity>> = dao.observeAll()

    suspend fun getActiveSession(): FocusSessionEntity? = dao.findActiveSession()

    suspend fun startSession(
        taskTitle: String?,
        plannedDurationMinutes: Int = DEFAULT_PLANNED_DURATION_MINUTES
    ): FocusSessionEntity {
        val session = FocusSessionEntity(
            startedAtMillis = System.currentTimeMillis(),
            plannedDurationMinutes = plannedDurationMinutes,
            taskTitle = taskTitle
        )
        val id = dao.insert(session)
        return session.copy(id = id)
    }

    suspend fun endActiveSession() {
        val active = dao.findActiveSession() ?: return
        val now = System.currentTimeMillis()
        val elapsedMinutes = (now - active.startedAtMillis) / 60_000
        dao.update(
            active.copy(
                endedAtMillis = now,
                wasCompleted = elapsedMinutes >= active.plannedDurationMinutes
            )
        )
    }

    suspend fun recordDistraction(session: FocusSessionEntity) {
        dao.update(session.copy(distractionCount = session.distractionCount + 1))
    }

    companion object {
        // Faz 4: FocusScreen artık UserPreferences.focusDurationMinutes'ı geçiyor; bu sadece
        // parametre atlanırsa (ör. testlerde) kullanılan bir varsayılan.
        const val DEFAULT_PLANNED_DURATION_MINUTES = 25
    }
}
