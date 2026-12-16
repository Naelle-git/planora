/*
 * Fichier : TaskRepository.kt
 * Couche : données (dépôt / Repository).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.repository

import com.planora.app.data.local.dao.TaskDao
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.media.ImageStorage
import com.planora.app.reminders.ReminderScheduler
import kotlinx.coroutines.flow.Flow

/**
 * Dépôt des tâches (devoirs, examens, projets).
 *
 * En plus d'enregistrer les données, il garde les rappels et les images à jour :
 * - enregistrer une tâche (re)planifie son rappel ;
 * - terminer ou supprimer une tâche annule son rappel ;
 * - supprimer une tâche efface aussi sa photo jointe.
 */
class TaskRepository(
    private val taskDao: TaskDao,
    private val reminderScheduler: ReminderScheduler,
    private val imageStorage: ImageStorage
) {
    /** Flux de toutes les tâches, triées par échéance. */
    val tasks: Flow<List<TaskEntity>> = taskDao.observeAll()

    /** Lit une tâche par son id (écran de modification). */
    suspend fun getTask(id: Long): TaskEntity? = taskDao.getById(id)

    /** Enregistre la tâche puis planifie son rappel. Retourne l'id de la tâche. */
    suspend fun saveTask(task: TaskEntity): Long {
        val returnedId = taskDao.upsert(task)
        // @Upsert retourne -1 lors d'une mise à jour : on garde alors l'id existant.
        val id = if (task.id != 0L) task.id else returnedId
        reminderScheduler.schedule(task.copy(id = id))
        return id
    }

    /** Coche ou décoche une tâche. */
    suspend fun setCompleted(task: TaskEntity, completed: Boolean) {
        taskDao.setCompleted(task.id, completed, if (completed) System.currentTimeMillis() else null)
        if (completed) {
            reminderScheduler.cancel(task.id)
        } else {
            reminderScheduler.schedule(task.copy(isCompleted = false))
        }
    }

    /** Supprime la tâche : annule d'abord son rappel, efface sa photo, puis retire la ligne de la base. */
    suspend fun deleteTask(task: TaskEntity) {
        reminderScheduler.cancel(task.id)
        task.imagePath?.let { imageStorage.delete(it) }
        taskDao.delete(task)
    }

    /** Replanifie tous les rappels (ex. après un changement du délai de rappel dans les paramètres). */
    suspend fun rescheduleAllReminders() {
        taskDao.getPendingWithReminder().forEach { reminderScheduler.schedule(it) }
    }
}
