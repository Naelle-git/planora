/*
 * Fichier : TimeMathTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.domain.TestData.t
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests du calcul de chevauchement d'intervalles, base de la détection de conflits. */
class TimeMathTest {
    @Test fun `intervalles qui se chevauchent`() = assertTrue(TimeMath.overlaps(t(9), t(12), t(11), t(14)))
    @Test fun `intervalle contenu dans un autre`() = assertTrue(TimeMath.overlaps(t(8), t(18), t(10), t(11)))
    @Test fun `intervalles qui se touchent ne se chevauchent pas`() = assertFalse(TimeMath.overlaps(t(9), t(12), t(12), t(14)))
    @Test fun `intervalles séparés`() = assertFalse(TimeMath.overlaps(t(9), t(10), t(15), t(16)))
    @Test fun `durée du chevauchement`() = assertEquals(60, TimeMath.overlapMinutes(t(9), t(12), t(11), t(14)))
    @Test fun `durée nulle sans chevauchement`() = assertEquals(0, TimeMath.overlapMinutes(t(9), t(10), t(15), t(16)))
    @Test fun `minutes entre deux heures`() = assertEquals(150, TimeMath.minutesBetween(t(8, 30), t(11)))
}
