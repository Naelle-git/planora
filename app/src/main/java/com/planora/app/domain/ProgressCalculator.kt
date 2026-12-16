/*
 * Fichier : ProgressCalculator.kt
 * Couche : domaine (logique métier pure, sans Android).
 * Algorithme clé n° 3 : calcul des statistiques de progression.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.data.local.entity.FocusSessionEntity
import com.planora.app.data.local.entity.TaskEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Résumé chiffré de la progression de l'étudiant.
 * @property totalTasks nombre total de tâches
 * @property completedTasks tâches terminées
 * @property overdueTasks tâches non terminées dont l'échéance est passée
 * @property completedThisWeek tâches terminées pendant la semaine courante
 * @property dueThisWeek tâches dont l'échéance tombe dans la semaine courante
 * @property focusMinutesThisWeek minutes étudiées avec le minuteur cette semaine
 */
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

    /**
     * Calcule toutes les statistiques en un seul passage sur les données.
     * @param tasks toutes les tâches
     * @param sessions toutes les séances Focus
     * @param today date de référence (passée en paramètre pour faciliter les tests)
     * @param zone fuseau horaire servant à convertir les millisecondes en dates
     */
    fun summarize(
        tasks: List<TaskEntity>,
        sessions: List<FocusSessionEntity>,
        today: LocalDate,
        zone: ZoneId = ZoneId.systemDefault()
    ): ProgressSummary {
        // Bornes de la semaine courante (lundi à dimanche inclus).
        val monday = WeeklyPlanner.weekStart(today)
        val sunday = monday.plusDays(6)
        // Fonctions d'extension locales : « est dans la semaine » et « millisecondes vers date ».
        fun LocalDate.inWeek() = !isBefore(monday) && !isAfter(sunday)
        fun Long.toDate(): LocalDate = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()

        // Cumul des minutes d'étude par jour : case 0 = lundi, case 6 = dimanche.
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
        // Point de départ : aujourd'hui si on a étudié, sinon hier.
        var day = if (today in studyDays) today else today.minusDays(1)
        var count = 0
        // On recule d'un jour tant que le jour précédent contient aussi de l'étude.
        while (day in studyDays) {
            count++
            day = day.minusDays(1)
        }
        return count
    }
}
