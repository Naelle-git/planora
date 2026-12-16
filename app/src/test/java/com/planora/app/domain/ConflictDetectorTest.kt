/*
 * Fichier : ConflictDetectorTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.data.local.entity.TaskType
import com.planora.app.domain.TestData.MONDAY
import com.planora.app.domain.TestData.WEDNESDAY
import com.planora.app.domain.TestData.course
import com.planora.app.domain.TestData.shift
import com.planora.app.domain.TestData.t
import com.planora.app.domain.TestData.task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek

/** Tests de l'algorithme central : la détection de conflits études/travail. */
class ConflictDetectorTest {

    private fun week(
        courses: List<com.planora.app.data.local.entity.CourseEntity> = emptyList(),
        shifts: List<com.planora.app.data.local.entity.WorkShiftEntity> = emptyList(),
        tasks: List<com.planora.app.data.local.entity.TaskEntity> = emptyList()
    ) = WeeklyPlanner.eventsForWeek(MONDAY, courses, shifts, tasks)

    @Test
    fun `examen pendant un quart de travail = conflit critique`() {
        val conflicts = ConflictDetector.detectForWeek(
            week(
                shifts = listOf(shift(1, WEDNESDAY, t(12), t(17))),
                tasks = listOf(task(1, WEDNESDAY, type = TaskType.EXAM, time = t(15), duration = 60))
            )
        )
        assertEquals(1, conflicts.size)
        assertEquals(ConflictSeverity.CRITICAL, conflicts.first().severity)
        assertEquals(60, conflicts.first().overlapMinutes)
    }

    @Test
    fun `cours pendant un quart de travail = avertissement`() {
        val conflicts = ConflictDetector.detectForWeek(
            week(
                courses = listOf(course(1, DayOfWeek.WEDNESDAY, t(14), t(16))),
                shifts = listOf(shift(1, WEDNESDAY, t(12), t(17)))
            )
        )
        assertEquals(1, conflicts.size)
        assertEquals(ConflictSeverity.WARNING, conflicts.first().severity)
    }

    @Test
    fun `quart juste après un cours = aucun conflit`() {
        val conflicts = ConflictDetector.detectForWeek(
            week(
                courses = listOf(course(1, DayOfWeek.TUESDAY, t(9), t(12))),
                shifts = listOf(shift(1, MONDAY.plusDays(1), t(12), t(17)))
            )
        )
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `un examen pendant le cours de la même matière n'est pas un conflit`() {
        val conflicts = ConflictDetector.detectForWeek(
            week(
                courses = listOf(course(1, DayOfWeek.WEDNESDAY, t(14), t(16), name = "Anglais")),
                tasks = listOf(task(1, WEDNESDAY, type = TaskType.EXAM, time = t(15), duration = 60, courseId = 1))
            )
        )
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `une remise de devoir n'entre jamais en conflit`() {
        val conflicts = ConflictDetector.detectForWeek(
            week(
                shifts = listOf(shift(1, WEDNESDAY, t(12), t(17))),
                tasks = listOf(task(1, WEDNESDAY, type = TaskType.HOMEWORK, time = t(13)))
            )
        )
        assertTrue(conflicts.isEmpty())
    }

    @Test
    fun `les conflits critiques sont listés en premier`() {
        val conflicts = ConflictDetector.detectForWeek(
            week(
                courses = listOf(course(1, DayOfWeek.MONDAY, t(9), t(12))),
                shifts = listOf(shift(1, MONDAY, t(11), t(13)), shift(2, WEDNESDAY, t(12), t(17))),
                tasks = listOf(task(1, WEDNESDAY, type = TaskType.EXAM, time = t(13), duration = 90))
            )
        )
        assertEquals(2, conflicts.size)
        assertEquals(ConflictSeverity.CRITICAL, conflicts.first().severity)
    }

    @Test
    fun `journée surchargée au-delà de la limite`() {
        val w = week(
            courses = listOf(course(1, DayOfWeek.MONDAY, t(8), t(12))),
            shifts = listOf(shift(1, MONDAY, t(13), t(21)))
        )
        val overloaded = ConflictDetector.overloadedDays(w, limitHours = 10)
        assertEquals(listOf(MONDAY), overloaded.map { it.date })
        assertEquals(12 * 60, overloaded.first().busyMinutes)
        assertTrue(ConflictDetector.overloadedDays(w, limitHours = 12).isEmpty())
    }
}
