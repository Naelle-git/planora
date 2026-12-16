/*
 * Fichier : WeeklyPlanner.kt
 * Couche : domaine (logique métier pure, sans Android).
 * Algorithme clé n° 6 : construction du planning hebdomadaire.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.TaskType
import com.planora.app.data.local.entity.WorkShiftEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/**
 * Construit le planning d'une semaine à partir des cours, quarts de travail et tâches.
 *
 * Algorithme (pour chacun des 7 jours de la semaine) :
 * 1. ajouter les cours dont le jour de semaine correspond ;
 * 2. ajouter les quarts de travail qui ont lieu ce jour-là (ponctuels ou hebdomadaires) ;
 * 3. ajouter les examens (plage horaire) et les remises de devoirs non terminés (instant) ;
 * 4. trier les événements par heure de début.
 * Complexité : O(7 × (C + S + T)) où C, S et T sont les nombres de cours, quarts et tâches.
 */
object WeeklyPlanner {

    /** Lundi de la semaine qui contient [date]. */
    fun weekStart(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Les 7 dates de la semaine qui commence à [monday]. */
    fun weekDays(monday: LocalDate): List<LocalDate> = (0L..6L).map { monday.plusDays(it) }

    /**
     * Événements d'une seule journée, triés par heure.
     * @param day date de la journée
     * @param courses tous les cours
     * @param shifts tous les quarts de travail
     * @param tasks toutes les tâches
     */
    fun eventsForDay(
        day: LocalDate,
        courses: List<CourseEntity>,
        shifts: List<WorkShiftEntity>,
        tasks: List<TaskEntity>
    ): List<ScheduleEvent> {
        // Table id vers cours, pour retrouver en O(1) le cours rattaché à une tâche.
        val courseById = courses.associateBy { it.id }
        val events = mutableListOf<ScheduleEvent>()

        // Étape 1 : cours dont le jour de semaine correspond.
        courses.filter { it.dayOfWeek == day.dayOfWeek }.forEach { course ->
            events += ScheduleEvent(
                kind = EventKind.COURSE,
                refId = course.id,
                title = course.name,
                subtitle = listOf(course.code, course.room).filter { it.isNotBlank() }.joinToString(" · "),
                date = day,
                start = course.startTime,
                end = course.endTime,
                colorArgb = course.colorArgb,
                courseName = course.name
            )
        }

        // Étape 2 : quarts ponctuels ou hebdomadaires qui ont lieu ce jour-là.
        shifts.filter { it.occursOn(day) }.forEach { shift ->
            events += ScheduleEvent(
                kind = EventKind.WORK,
                refId = shift.id,
                title = shift.employer,
                subtitle = shift.position,
                date = day,
                start = shift.startTime,
                end = shift.endTime
            )
        }

        // Étape 3 : tâches non terminées dues ce jour-là (examen = plage horaire, autre = instant).
        tasks.filter { it.dueDate == day && !it.isCompleted }.forEach { task ->
            val course = task.courseId?.let(courseById::get)
            val isExam = task.type == TaskType.EXAM
            events += ScheduleEvent(
                kind = if (isExam) EventKind.EXAM else EventKind.DEADLINE,
                refId = task.id,
                title = task.title,
                subtitle = course?.name.orEmpty(),
                date = day,
                start = task.dueTime,
                end = if (isExam) task.endTime else task.dueTime,
                colorArgb = course?.colorArgb,
                courseName = course?.name
            )
        }

        // Étape 4 : tri par heure de début, puis par heure de fin.
        return events.sortedWith(compareBy({ it.start }, { it.end }))
    }

    /** Planning complet d'une semaine : date → événements du jour. */
    fun eventsForWeek(
        monday: LocalDate,
        courses: List<CourseEntity>,
        shifts: List<WorkShiftEntity>,
        tasks: List<TaskEntity>
    ): Map<LocalDate, List<ScheduleEvent>> =
        weekDays(monday).associateWith { eventsForDay(it, courses, shifts, tasks) }

    /** Minutes occupées dans une journée (cours, travail et examens ; les remises ne comptent pas). */
    fun busyMinutes(events: List<ScheduleEvent>): Int =
        events.filter { it.occupiesTime }.sumOf { it.durationMinutes }
}
