/*
 * Fichier : InputValidatorTest.kt
 * Type : test unitaire JVM (sans émulateur). Exécution : ./gradlew testDebugUnitTest
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import com.planora.app.domain.TestData.t
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tests de la validation des saisies (programmation sécurisée). */
class InputValidatorTest {
    @Test fun `champ vide refusé`() = assertEquals(InputValidator.Error.REQUIRED, InputValidator.validateRequired("   "))
    @Test fun `champ trop long refusé`() = assertEquals(InputValidator.Error.TOO_LONG, InputValidator.validateRequired("a".repeat(81)))
    @Test fun `champ valide accepté`() = assertNull(InputValidator.validateRequired("TP3"))

    @Test
    fun `nettoyage des caractères de contrôle et des espaces`() {
        assertEquals("Devoir\nà remettre", InputValidator.sanitize("  Devoir\u0000\n\u0007à remettre  "))
        assertEquals("abc", InputValidator.sanitize("abcdef", maxLength = 3))
    }

    @Test fun `fin avant début refusée`() = assertEquals(InputValidator.Error.END_BEFORE_START, InputValidator.validateTimeRange(t(12), t(9)))
    @Test fun `fin égale au début refusée`() = assertEquals(InputValidator.Error.END_BEFORE_START, InputValidator.validateTimeRange(t(9), t(9)))
    @Test fun `plage horaire valide`() = assertNull(InputValidator.validateTimeRange(t(9), t(12)))

    @Test
    fun `durée hors limites refusée`() {
        assertEquals(InputValidator.Error.INVALID_DURATION, InputValidator.validateDuration(null))
        assertEquals(InputValidator.Error.INVALID_DURATION, InputValidator.validateDuration(2))
        assertEquals(InputValidator.Error.INVALID_DURATION, InputValidator.validateDuration(1000))
        assertNull(InputValidator.validateDuration(90))
    }
}
