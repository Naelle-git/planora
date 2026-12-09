package com.planora.app.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.planora.app.MainActivity
import com.planora.app.PlanoraApplication
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Test d'interface de bout en bout, exécuté sur la JVM avec Robolectric (sans émulateur).
 * Il charge les données de démonstration, parcourt les 5 onglets et vérifie le contenu affiché.
 * Roborazzi enregistre une capture de chaque écran (dossier app/build/outputs/roborazzi).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class AppScreenshotTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun loadDemo() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<PlanoraApplication>()
        app.container.resetAllData()
        app.container.loadDemoDataIfEmpty()
    }

    private fun snap(name: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    private fun androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>.onRoot() =
        onNode(androidx.compose.ui.test.isRoot())

    @Test
    fun parcoursDesEcransAvecDonneesDeDemo() {
        loadDemo()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Prochaines échéances").fetchSemanticsNodes().isNotEmpty() }
        snap("01_accueil")

        // Le tableau de bord doit signaler le conflit voulu (oral d'anglais pendant un quart de travail)
        // si on est avant ou pendant le mercredi de la semaine courante.
        compose.onNodeWithText("Planning").performClick()
        compose.waitForIdle()
        snap("02_planning")

        compose.onNodeWithText("Tâches").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("TP3 : écran de connexion Compose").fetchSemanticsNodes().isNotEmpty() }
        snap("03_taches")

        compose.onNodeWithText("Focus").performClick()
        compose.waitForIdle()
        snap("04_focus")

        compose.onNodeWithText("Progrès").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Taux de réussite").fetchSemanticsNodes().isNotEmpty() }
        snap("05_progres")
        assertTrue(compose.onAllNodesWithText("Programmation mobile").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun ecranAccueilVideProposeLaDemo() {
        runBlocking { ApplicationProvider.getApplicationContext<PlanoraApplication>().container.resetAllData() }
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Bienvenue dans Planora").fetchSemanticsNodes().isNotEmpty() }
        snap("00_bienvenue")
    }
}
