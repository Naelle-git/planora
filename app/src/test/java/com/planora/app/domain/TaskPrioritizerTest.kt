/*
 * Fichier : TaskPrioritizerTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskType
import com.planora.app.domain.TestData.MONDAY
import com.planora.app.domain.TestData.task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tests du score de priorité et du tri intelligent des tâches. */
class TaskPrioritizerTest {

    @Test
    fun `calcul du score`() {
        // Demain (30) + priorité haute (30) + examen (10) = 70
        assertEquals(70, TaskPrioritizer.score(task(1, MONDAY.plusDays(1), TaskType.EXAM, Priority.HIGH), MONDAY))
        // En retard (50) + basse (10) = 60
        assertEquals(60, TaskPrioritizer.score(task(2, MONDAY.minusDays(3), priority = Priority.LOW), MONDAY))
        // Dans 10 jours (0) + moyenne (20) = 20
        assertEquals(20, TaskPrioritizer.score(task(3, MONDAY.plusDays(10)), MONDAY))
    }

    @Test
    fun `une tâche urgente passe avant une tâche importante mais lointaine`() {
        val urgent = task(1, MONDAY, priority = Priority.LOW)              // 40 + 10 = 50
        val lointaine = task(2, MONDAY.plusDays(14), priority = Priority.HIGH) // 0 + 30 = 30
        assertEquals(listOf(1L, 2L), TaskPrioritizer.rank(listOf(lointaine, urgent), MONDAY).map { it.id })
    }

    @Test
    fun `à score égal, l'échéance la plus proche passe en premier`() {
        val a = task(1, MONDAY.plusDays(3))
        val b = task(2, MONDAY.plusDays(2))
        assertEquals(listOf(2L, 1L), TaskPrioritizer.rank(listOf(a, b), MONDAY).map { it.id })
    }

    @Test
    fun `les tâches terminées sont ignorées`() {
        assertNull(TaskPrioritizer.nextBest(listOf(task(1, MONDAY, done = true)), MONDAY))
    }
}
