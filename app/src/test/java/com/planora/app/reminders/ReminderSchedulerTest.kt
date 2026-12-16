/*
 * Fichier : ReminderSchedulerTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.reminders

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime

/** Tests du calcul du moment d'envoi d'un rappel. */
class ReminderSchedulerTest {
    private val now = LocalDateTime.of(2026, 12, 7, 10, 0)

    @Test
    fun `rappel 24 h avant l'échéance`() {
        val delay = ReminderScheduler.computeDelay(now.plusDays(3), 24, now)
        assertEquals(Duration.ofDays(2), delay)
    }

    @Test
    fun `échéance trop proche donne un rappel dans une minute`() {
        val delay = ReminderScheduler.computeDelay(now.plusHours(2), 24, now)
        assertEquals(Duration.ofMinutes(1), delay)
    }

    @Test
    fun `échéance passée donne aucun rappel`() {
        assertNull(ReminderScheduler.computeDelay(now.minusHours(1), 24, now))
    }
}
