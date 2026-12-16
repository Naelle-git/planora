/*
 * Fichier : ReminderWorker.kt
 * Couche : services Android (travail en arrière-plan).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.planora.app.PlanoraApplication
import com.planora.app.R
import com.planora.app.data.local.entity.TaskType
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/**
 * Travail en arrière-plan exécuté par WorkManager au moment du rappel.
 * C'est un [CoroutineWorker] : son code tourne dans une coroutine, hors du fil principal.
 * Il relit la tâche dans la base de données (elle a pu être modifiée ou terminée entre-temps).
 */
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    /**
     * Exécuté par WorkManager à l'heure prévue.
     * @return success même si la tâche n'existe plus (rien à réessayer) ; failure si l'id reçu est invalide.
     */
    override suspend fun doWork(): Result {
        // Lecture de l'id de la tâche transmis par ReminderScheduler.
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        if (taskId <= 0L) return Result.failure()

        // Le Worker n'a pas d'accès direct aux dépôts : on passe par le conteneur de l'application.
        val container = (applicationContext as PlanoraApplication).container
        val task = container.taskRepository.getTask(taskId) ?: return Result.success()
        if (task.isCompleted || !task.reminderEnabled) return Result.success()

        // Date et heure formatées selon la langue du téléphone (ex. « 15 déc. 2026, 23 h 59 »).
        val time = task.dueDateTime.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
        // Titre différent pour un examen et pour une autre tâche.
        val titleRes = if (task.type == TaskType.EXAM) R.string.notif_exam_title else R.string.notif_task_title
        NotificationHelper.showReminder(
            context = applicationContext,
            id = taskId.toInt(),
            title = applicationContext.getString(titleRes, task.title),
            text = applicationContext.getString(R.string.notif_due_text, time)
        )
        return Result.success()
    }

    companion object {
        /** Clé des données d'entrée qui contient l'id de la tâche. */
        const val KEY_TASK_ID = "task_id"
    }
}
