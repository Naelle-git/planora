package com.planora.app.domain

import com.planora.app.data.local.entity.FocusSessionEntity
import com.planora.app.data.local.entity.TaskEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** Résumé chiffré de la progression de l'étudiant. */
data class ProgressSummary(
    val totalTasks: Int,
    val completedTasks: Int,
    val overdueTasks: Int,
    val completedThisWeek: Int,
    val dueThisWeek: Int,
    val focusMinutesThisWeek: Int,
    /** Minutes d'étude pour chaque jour de la semaine (index 0 = lundi). */
    val focusMinutesByDay: List<Int>,
    /** Nombre de jours consécutifs (jusqu'à aujourd'hui) avec au moins une séance d'étude. */
    val focusStreakDays: Int
) {
    /** Taux de réussite global entre 0 et 1. */
    val completionRate: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
}

/**
 * Calcule les statistiques du suivi de progression.
 * Fonctions pures : mêmes données en entrée = même résultat, ce qui les rend faciles à tester.
 */
object ProgressCalculator {

    fun summarize(
        tasks: List<TaskEntity>,
        sessions: List<FocusSessionEntity>,
        today: LocalDate,
        zone: ZoneId = ZoneId.systemDefault()
    ): ProgressSummary {
        val monday = WeeklyPlanner.weekStart(today)
        val sunday = monday.plusDays(6)
        fun LocalDate.inWeek() = !isBefore(monday) && !isAfter(sunday)
        fun Long.toDate(): LocalDate = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()

        val byDay = IntArray(7)
        sessions.forEach { session ->
            val date = session.startedAtMillis.toDate()
            if (date.inWeek()) byDay[date.dayOfWeek.value - 1] += session.durationMinutes
        }

        return ProgressSummary(
            totalTasks = tasks.size,
            completedTasks = tasks.count { it.isCompleted },
            overdueTasks = tasks.count { !it.isCompleted && it.dueDate.isBefore(today) },
            completedThisWeek = tasks.count { t -> t.isCompleted && t.completedAtMillis?.toDate()?.inWeek() == true },
            dueThisWeek = tasks.count { it.dueDate.inWeek() },
            focusMinutesThisWeek = byDay.sum(),
            focusMinutesByDay = byDay.toList(),
            focusStreakDays = streak(sessions.map { it.startedAtMillis.toDate() }.toSet(), today)
        )
    }

    /**
     * Série de jours consécutifs avec étude. Si rien aujourd'hui, la série d'hier compte encore
     * (la journée n'est pas terminée).
     */
    fun streak(studyDays: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in studyDays) today else today.minusDays(1)
        var count = 0
        while (day in studyDays) {
            count++
            day = day.minusDays(1)
        }
        return count
    }
}
