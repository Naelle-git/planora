/*
 * Fichier : DayLayoutTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.domain.TestData.WEDNESDAY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

/** Tests de la mise en colonnes du planning (grille horaire). */
class DayLayoutTest {

    private fun ev(id: Long, start: Int, end: Int, kind: EventKind = EventKind.COURSE) = ScheduleEvent(
        kind = kind, refId = id, title = "E$id", subtitle = "", date = WEDNESDAY,
        start = LocalTime.of(start, 0), end = LocalTime.of(end, 0)
    )

    private fun List<DayLayout.Placed>.of(id: Long) = first { it.event.refId == id }

    @Test
    fun `evenements sans chevauchement = une seule colonne chacun`() {
        val placed = DayLayout.layout(listOf(ev(1, 9, 10), ev(2, 10, 11), ev(3, 13, 14)))
        assertEquals(3, placed.size)
        assertTrue(placed.all { it.column == 0 && it.columnCount == 1 })
    }

    @Test
    fun `le cas du mercredi = trois colonnes cote a cote`() {
        // Café Central 12 h–17 h, Anglais 14 h–16 h, Oral d'anglais 15 h–16 h.
        val placed = DayLayout.layout(listOf(ev(3, 15, 16, EventKind.EXAM), ev(1, 12, 17, EventKind.WORK), ev(2, 14, 16)))
        assertEquals(0, placed.of(1).column)
        assertEquals(1, placed.of(2).column)
        assertEquals(2, placed.of(3).column)
        assertTrue(placed.all { it.columnCount == 3 })
    }

    @Test
    fun `une colonne liberee est reutilisee`() {
        // A 9–12 occupe la colonne 0 ; B 9–10 la colonne 1 ; C 10–11 reprend la colonne 1.
        val placed = DayLayout.layout(listOf(ev(1, 9, 12), ev(2, 9, 10), ev(3, 10, 11)))
        assertEquals(1, placed.of(3).column)
        assertTrue(placed.all { it.columnCount == 2 })
    }

    @Test
    fun `deux grappes independantes ont chacune leur largeur`() {
        val placed = DayLayout.layout(listOf(ev(1, 8, 10), ev(2, 9, 10), ev(3, 13, 14)))
        assertEquals(2, placed.of(1).columnCount)
        assertEquals(1, placed.of(3).columnCount)
    }

    @Test
    fun `les remises sans duree ne sont pas placees`() {
        val deadline = ScheduleEvent(EventKind.DEADLINE, 9, "TP", "", WEDNESDAY, LocalTime.of(23, 59), LocalTime.of(23, 59))
        assertEquals(1, DayLayout.layout(listOf(ev(1, 9, 10), deadline)).size)
    }

    @Test
    fun `plage horaire arrondie a l heure et d au moins quatre heures`() {
        assertEquals(12..17, DayLayout.hourRange(listOf(ev(1, 12, 17))))
        assertEquals(9..13, DayLayout.hourRange(listOf(ev(1, 9, 10))))
        val halfPast = ScheduleEvent(EventKind.COURSE, 1, "", "", WEDNESDAY, LocalTime.of(8, 30), LocalTime.of(13, 15))
        assertEquals(8..14, DayLayout.hourRange(listOf(halfPast)))
    }
}
