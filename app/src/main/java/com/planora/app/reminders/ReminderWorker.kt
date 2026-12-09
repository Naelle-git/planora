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

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        if (taskId <= 0L) return Result.failure()

        val container = (applicationContext as PlanoraApplication).container
        val task = container.taskRepository.getTask(taskId) ?: return Result.success()
        if (task.isCompleted || !task.reminderEnabled) return Result.success()

        val time = task.dueDateTime.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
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
        const val KEY_TASK_ID = "task_id"
    }
}
