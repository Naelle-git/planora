/*
 * Fichier : ProgressCalculatorTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.data.local.entity.FocusSessionEntity
import com.planora.app.domain.TestData.MONDAY
import com.planora.app.domain.TestData.task
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset

/** Tests des statistiques de progression (taux de réussite, minutes par jour, série de jours). */
class ProgressCalculatorTest {
    private val zone = ZoneOffset.UTC
    private fun millis(date: java.time.LocalDate, hour: Int = 10) =
        date.atTime(hour, 0).toInstant(zone).toEpochMilli()

    @Test
    fun `taux de réussite et tâches en retard`() {
        val today = MONDAY.plusDays(2)
        val tasks = listOf(
            task(1, MONDAY, done = true).copy(completedAtMillis = millis(MONDAY)),
            task(2, MONDAY),               // en retard
            task(3, today.plusDays(1)),    // à venir
            task(4, MONDAY.minusDays(7), done = true).copy(completedAtMillis = millis(MONDAY.minusDays(7)))
        )
        val s = ProgressCalculator.summarize(tasks, emptyList(), today, zone)
        assertEquals(0.5f, s.completionRate)
        assertEquals(1, s.overdueTasks)
        assertEquals(1, s.completedThisWeek)
        assertEquals(3, s.dueThisWeek)
    }

    @Test
    fun `minutes d'étude réparties par jour de la semaine`() {
        val sessions = listOf(
            FocusSessionEntity(startedAtMillis = millis(MONDAY), durationMinutes = 25),
            FocusSessionEntity(startedAtMillis = millis(MONDAY, 14), durationMinutes = 25),
            FocusSessionEntity(startedAtMillis = millis(MONDAY.plusDays(2)), durationMinutes = 50),
            FocusSessionEntity(startedAtMillis = millis(MONDAY.minusDays(1)), durationMinutes = 99) // semaine précédente
        )
        val s = ProgressCalculator.summarize(emptyList(), sessions, MONDAY.plusDays(2), zone)
        assertEquals(listOf(50, 0, 50, 0, 0, 0, 0), s.focusMinutesByDay)
        assertEquals(100, s.focusMinutesThisWeek)
    }

    @Test
    fun `série de jours d'étude consécutifs`() {
        val today = MONDAY.plusDays(4)
        val days = setOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(4))
        assertEquals(3, ProgressCalculator.streak(days, today))
        // Rien aujourd'hui : la série d'hier compte encore.
        assertEquals(2, ProgressCalculator.streak(days - today, today))
        assertEquals(0, ProgressCalculator.streak(emptySet(), today))
    }
}
