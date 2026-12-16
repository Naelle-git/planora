/*
 * Fichier : FocusRepository.kt
 * Couche : données (dépôt / Repository).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.repository

import com.planora.app.data.local.dao.FocusSessionDao
import com.planora.app.data.local.entity.FocusSessionEntity
import kotlinx.coroutines.flow.Flow

/** Dépôt des séances d'étude enregistrées par le minuteur Focus. */
class FocusRepository(private val dao: FocusSessionDao) {
    /** Flux de toutes les séances enregistrées, utilisé par l'écran Progrès. */
    val sessions: Flow<List<FocusSessionEntity>> = dao.observeAll()

    /**
     * Enregistre une séance d'étude.
     * @param taskId tâche associée (null si aucune)
     * @param startedAtMillis début de la séance (millisecondes depuis 1970)
     * @param durationMinutes durée réelle ; une durée nulle ou négative est ignorée.
     */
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
