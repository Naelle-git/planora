package com.planora.app.domain

import com.planora.app.data.local.entity.CourseEntity
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskEntity
import com.planora.app.data.local.entity.TaskType
import com.planora.app.data.local.entity.WorkShiftEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** Données de test partagées : une semaine fixe (lundi 7 décembre 2026) pour des résultats reproductibles. */
object TestData {
    val MONDAY: LocalDate = LocalDate.of(2026, 12, 7)
    val WEDNESDAY: LocalDate = MONDAY.plusDays(2)

    fun t(h: Int, m: Int = 0): LocalTime = LocalTime.of(h, m)

    fun course(id: Long, day: DayOfWeek, start: LocalTime, end: LocalTime, name: String = "Cours $id") =
        CourseEntity(id = id, name = name, colorArgb = 0xFF5B4BDB, dayOfWeek = day, startTime = start, endTime = end)

    fun shift(id: Long, date: LocalDate, start: LocalTime, end: LocalTime, weekly: Boolean = false) =
        WorkShiftEntity(id = id, employer = "Emploi $id", date = date, startTime = start, endTime = end, repeatsWeekly = weekly)

    fun task(
        id: Long,
        due: LocalDate,
        type: TaskType = TaskType.HOMEWORK,
        priority: Priority = Priority.MEDIUM,
        time: LocalTime = t(23, 59),
        duration: Int = 60,
        done: Boolean = false,
        courseId: Long? = null
    ) = TaskEntity(
        id = id, title = "Tâche $id", type = type, priority = priority, dueDate = due, dueTime = time,
        durationMinutes = duration, isCompleted = done, courseId = courseId
    )
}
