/*
 * Fichier : ReminderScheduler.kt
 * Couche : services Android (fils d'exécution en arrière-plan avec WorkManager).
 * Algorithme clé n° 7 : calcul du délai des rappels.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.reminders

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.prefs.SettingsRepository
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit

/**
 * Planifie les rappels de tâches avec WorkManager.
 *
 * WorkManager exécute le travail en arrière-plan même si l'application est fermée
 * ou si le téléphone redémarre. Chaque tâche a au plus un rappel, identifié par un nom unique :
 * replanifier remplace l'ancien rappel (ExistingWorkPolicy.REPLACE).
 */
class ReminderScheduler(
    private val context: Context,
    private val settingsRepository: SettingsRepository
) {
    /** Accès paresseux à WorkManager (évalué à chaque utilisation). */
    private val workManager get() = WorkManager.getInstance(context)

    /** Planifie (ou annule) le rappel de [task] selon son état et le délai choisi dans les paramètres. */
    suspend fun schedule(task: TaskEntity) {
        // Une tâche pas encore enregistrée (id 0) ne peut pas avoir de rappel.
        if (task.id == 0L) return
        // Rappel désactivé ou tâche terminée : on retire tout rappel existant.
        if (!task.reminderEnabled || task.isCompleted) {
            cancel(task.id)
            return
        }
        // Délai choisi dans les paramètres (24 h par défaut).
        val leadHours = settingsRepository.current().reminderLeadHours
        val delay = computeDelay(task.dueDateTime, leadHours, LocalDateTime.now())
        // Échéance déjà passée : aucun rappel.
        if (delay == null) {
            cancel(task.id)
            return
        }
        // Requête unique avec délai initial ; l'id de la tâche est passé au Worker en données d'entrée.
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_TASK_ID to task.id))
            .addTag(TAG)
            .build()
        // REPLACE : un seul rappel par tâche, le nouveau remplace l'ancien.
        workManager.enqueueUniqueWork(uniqueName(task.id), ExistingWorkPolicy.REPLACE, request)
    }

    /** Annule le rappel de la tâche [taskId] (sans effet s'il n'y en a pas). */
    fun cancel(taskId: Long) {
        workManager.cancelUniqueWork(uniqueName(taskId))
    }

    companion object {
        /** Étiquette commune à tous les rappels, pour pouvoir tous les annuler d'un coup. */
        const val TAG = "planora-reminder"
        /** Nom unique du travail WorkManager associé à une tâche. */
        private fun uniqueName(taskId: Long) = "task-reminder-$taskId"

        /**
         * Calcule dans combien de temps envoyer le rappel.
         * - Normalement : [leadHours] heures avant l'échéance.
         * - Si ce moment est déjà passé mais que l'échéance est encore à venir : dans une minute.
         * - Si l'échéance est passée : aucun rappel (`null`).
         * Fonction pure (sans Android) : elle est testée par des tests unitaires.
         */
        fun computeDelay(due: LocalDateTime, leadHours: Int, now: LocalDateTime): Duration? {
            if (!due.isAfter(now)) return null
            val trigger = due.minusHours(leadHours.toLong())
            val delay = Duration.between(now.atZone(ZoneId.systemDefault()), trigger.atZone(ZoneId.systemDefault()))
            return if (delay.isNegative) Duration.ofMinutes(1) else delay
        }
    }
}
