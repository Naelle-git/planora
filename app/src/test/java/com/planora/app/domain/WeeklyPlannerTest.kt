/*
 * Fichier : WeeklyPlannerTest.kt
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

/** Tests de la construction du planning hebdomadaire. */
class WeeklyPlannerTest {

    @Test
    fun `le début de semaine est le lundi`() {
        assertEquals(MONDAY, WeeklyPlanner.weekStart(LocalDate.of(2026, 12, 10))) // jeudi
        assertEquals(MONDAY, WeeklyPlanner.weekStart(LocalDate.of(2026, 12, 13))) // dimanche
        assertEquals(MONDAY, WeeklyPlanner.weekStart(MONDAY))
    }

    @Test
    fun `une semaine contient 7 jours consécutifs`() {
        val days = WeeklyPlanner.weekDays(MONDAY)
        assertEquals(7, days.size)
        assertEquals(MONDAY.plusDays(6), days.last())
    }

    @Test
    fun `les événements du jour sont triés par heure de début`() {
        val events = WeeklyPlanner.eventsForDay(
            WEDNESDAY,
            courses = listOf(course(1, DayOfWeek.WEDNESDAY, t(14), t(16))),
            shifts = listOf(shift(1, WEDNESDAY, t(8), t(12))),
            tasks = listOf(task(1, WEDNESDAY, time = t(10)))
        )
        assertEquals(listOf(EventKind.WORK, EventKind.DEADLINE, EventKind.COURSE), events.map { it.kind })
    }

    @Test
    fun `un quart hebdomadaire apparaît chaque semaine mais pas avant sa première date`() {
        val weekly = shift(1, WEDNESDAY, t(16), t(21), weekly = true)
        assertTrue(weekly.occursOn(WEDNESDAY.plusWeeks(3)))
        assertFalse(weekly.occursOn(WEDNESDAY.minusWeeks(1)))
        assertFalse(weekly.occursOn(WEDNESDAY.plusDays(1)))
    }

    @Test
    fun `les tâches terminées ne sont pas affichées dans le planning`() {
        val events = WeeklyPlanner.eventsForDay(WEDNESDAY, emptyList(), emptyList(), listOf(task(1, WEDNESDAY, done = true)))
        assertTrue(events.isEmpty())
    }

    @Test
    fun `un examen occupe une plage, une remise ne compte pas dans la charge`() {
        val events = WeeklyPlanner.eventsForDay(
            WEDNESDAY, emptyList(), emptyList(),
            listOf(
                task(1, WEDNESDAY, type = TaskType.EXAM, time = t(9), duration = 120),
                task(2, WEDNESDAY, type = TaskType.HOMEWORK, time = t(23, 59))
            )
        )
        assertEquals(120, WeeklyPlanner.busyMinutes(events))
    }
}
