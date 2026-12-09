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
    private val workManager get() = WorkManager.getInstance(context)

    /** Planifie (ou annule) le rappel de [task] selon son état et le délai choisi dans les paramètres. */
    suspend fun schedule(task: TaskEntity) {
        if (task.id == 0L) return
        if (!task.reminderEnabled || task.isCompleted) {
            cancel(task.id)
            return
        }
        val leadHours = settingsRepository.current().reminderLeadHours
        val delay = computeDelay(task.dueDateTime, leadHours, LocalDateTime.now())
        if (delay == null) {
            cancel(task.id)
            return
        }
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_TASK_ID to task.id))
            .addTag(TAG)
            .build()
        workManager.enqueueUniqueWork(uniqueName(task.id), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(taskId: Long) {
        workManager.cancelUniqueWork(uniqueName(taskId))
    }

    companion object {
        const val TAG = "planora-reminder"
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
