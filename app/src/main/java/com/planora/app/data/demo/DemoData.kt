package com.planora.app.data.demo

import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.TaskType
import com.planora.app.data.local.entity.WorkShiftEntity
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.domain.WeeklyPlanner
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Données de démonstration : un horaire réaliste d'étudiante qui travaille,
 * calculé à partir de la semaine courante. Pratique pour la présentation orale
 * et pour découvrir l'application sans tout saisir.
 *
 * Un examen est volontairement placé pendant un quart de travail
 * pour montrer la détection de conflits.
 */
object DemoData {

    suspend fun load(
        scheduleRepository: ScheduleRepository,
        taskRepository: TaskRepository,
        today: LocalDate = LocalDate.now()
    ) {
        val monday = WeeklyPlanner.weekStart(today)
        fun day(d: DayOfWeek) = monday.plusDays((d.value - 1).toLong())
        fun t(h: Int, m: Int = 0) = LocalTime.of(h, m)

        val mobile = scheduleRepository.saveCourse(
            CourseEntity(name = "Programmation mobile", code = "420-DA4", teacher = "M. Tremblay",
                room = "B-204", colorArgb = 0xFF4B3FD1, dayOfWeek = DayOfWeek.MONDAY,
                startTime = t(8, 30), endTime = t(11, 30))
        )
        scheduleRepository.saveCourse(
            CourseEntity(name = "Programmation mobile", code = "420-DA4", teacher = "M. Tremblay",
                room = "Labo C-110", colorArgb = 0xFF4B3FD1, dayOfWeek = DayOfWeek.THURSDAY,
                startTime = t(13), endTime = t(16))
        )
        val bd = scheduleRepository.saveCourse(
            CourseEntity(name = "Bases de données", code = "420-BD3", teacher = "Mme Nguyen",
                room = "A-315", colorArgb = 0xFF0E9E8C, dayOfWeek = DayOfWeek.TUESDAY,
                startTime = t(9), endTime = t(12))
        )
        val anglais = scheduleRepository.saveCourse(
            CourseEntity(name = "Anglais", code = "604-101", teacher = "Ms. Smith",
                room = "D-102", colorArgb = 0xFFE8803F, dayOfWeek = DayOfWeek.WEDNESDAY,
                startTime = t(14), endTime = t(16))
        )
        val web = scheduleRepository.saveCourse(
            CourseEntity(name = "Développement Web", code = "420-WB2", teacher = "M. Roy",
                room = "B-210", colorArgb = 0xFFD9467A, dayOfWeek = DayOfWeek.FRIDAY,
                startTime = t(8, 30), endTime = t(11, 30))
        )

        // Quarts de travail : un quart hebdomadaire et des quarts ponctuels.
        scheduleRepository.saveShift(
            WorkShiftEntity(employer = "Café Central", position = "Barista",
                date = day(DayOfWeek.TUESDAY), startTime = t(16), endTime = t(21), repeatsWeekly = true)
        )
        scheduleRepository.saveShift(
            WorkShiftEntity(employer = "Café Central", position = "Barista",
                date = day(DayOfWeek.WEDNESDAY), startTime = t(12), endTime = t(17))
        )
        scheduleRepository.saveShift(
            WorkShiftEntity(employer = "Librairie Mots", position = "Caissière",
                date = day(DayOfWeek.SATURDAY), startTime = t(9), endTime = t(17), repeatsWeekly = true)
        )

        val tasks = listOf(
            TaskEntity(title = "TP3 : écran de connexion Compose", type = TaskType.HOMEWORK,
                priority = Priority.HIGH, courseId = mobile, dueDate = today.plusDays(1), dueTime = t(23, 59),
                durationMinutes = 180, description = "Remettre sur LEA avec le dépôt GitHub."),
            TaskEntity(title = "Examen intra : requêtes SQL", type = TaskType.EXAM,
                priority = Priority.HIGH, courseId = bd, dueDate = day(DayOfWeek.SATURDAY).plusDays(7),
                dueTime = t(10), durationMinutes = 120),
            // Conflit voulu : oral d'anglais pendant le quart du mercredi au Café Central.
            TaskEntity(title = "Oral d'anglais", type = TaskType.EXAM, priority = Priority.MEDIUM,
                courseId = anglais, dueDate = day(DayOfWeek.WEDNESDAY), dueTime = t(15), durationMinutes = 60),
            TaskEntity(title = "Projet final : maquettes", type = TaskType.PROJECT, priority = Priority.MEDIUM,
                courseId = web, dueDate = today.plusDays(6), dueTime = t(17), durationMinutes = 240),
            TaskEntity(title = "Lire le chapitre 5", type = TaskType.OTHER, priority = Priority.LOW,
                courseId = bd, dueDate = today.plusDays(3), dueTime = t(9), durationMinutes = 45),
            TaskEntity(title = "Exercices Kotlin : coroutines", type = TaskType.HOMEWORK,
                priority = Priority.MEDIUM, courseId = mobile, dueDate = today.minusDays(2),
                dueTime = t(23, 59), durationMinutes = 90, isCompleted = true,
                completedAtMillis = System.currentTimeMillis())
        )
        tasks.forEach { taskRepository.saveTask(it) }
    }
}
