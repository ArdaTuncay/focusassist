package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.FocusSessionDao
import com.ardatuncay.focusassist.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

class FocusSessionRepository(private val dao: FocusSessionDao) {

    fun observeAll(): Flow<List<FocusSessionEntity>> = dao.observeAll()

    suspend fun getActiveSession(): FocusSessionEntity? = dao.findActiveSession()

    suspend fun startSession(taskTitle: String?): FocusSessionEntity {
        val session = FocusSessionEntity(
            startedAtMillis = System.currentTimeMillis(),
            plannedDurationMinutes = DEFAULT_PLANNED_DURATION_MINUTES,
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
        // Faz 4'te gerçek bir zamanlayıcı UI'ı (dairesel/timeline widget) kullanıcıya süre seçtirecek;
        // Faz 3 kapsamında sabit bir varsayılan yeterli, henüz kullanıcıya gösterilmiyor.
        const val DEFAULT_PLANNED_DURATION_MINUTES = 25
    }
}
