/*
 * Fichier : ConvertersTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data

import com.planora.app.data.local.Converters
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/** Les convertisseurs Room doivent faire l'aller-retour sans perte. */
class ConvertersTest {
    private val c = Converters()

    @Test
    fun `aller-retour des dates, heures et énumérations`() {
        val date = LocalDate.of(2026, 12, 15)
        assertEquals(date, c.epochDayToLocalDate(c.localDateToEpochDay(date)))
        val time = LocalTime.of(23, 59)
        assertEquals(1439, c.localTimeToMinutes(time))
        assertEquals(time, c.minutesToLocalTime(c.localTimeToMinutes(time)))
        assertEquals(DayOfWeek.SUNDAY, c.intToDayOfWeek(c.dayOfWeekToInt(DayOfWeek.SUNDAY)))
        assertEquals(TaskType.EXAM, c.stringToTaskType(c.taskTypeToString(TaskType.EXAM)))
        assertEquals(Priority.HIGH, c.stringToPriority(c.priorityToString(Priority.HIGH)))
    }

    @Test
    fun `une valeur inconnue en base ne fait pas planter l'application`() {
        assertEquals(TaskType.OTHER, c.stringToTaskType("INCONNU"))
        assertEquals(Priority.MEDIUM, c.stringToPriority("???"))
    }
}
