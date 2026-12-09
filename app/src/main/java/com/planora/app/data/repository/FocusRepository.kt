package com.planora.app.data.repository

import com.planora.app.data.local.dao.FocusSessionDao
import com.planora.app.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

/** Dépôt des séances d'étude enregistrées par le minuteur Focus. */
class FocusRepository(private val dao: FocusSessionDao) {
    val sessions: Flow<List<FocusSessionEntity>> = dao.observeAll()

    suspend fun record(taskId: Long?, startedAtMillis: Long, durationMinutes: Int) {
        if (durationMinutes <= 0) return
        dao.insert(
            FocusSessionEntity(
                taskId = taskId,
                startedAtMillis = startedAtMillis,
                durationMinutes = durationMinutes
            )
        )
    }
}
