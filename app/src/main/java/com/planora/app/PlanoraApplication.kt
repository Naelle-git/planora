/*
 * Fichier : PlanoraApplication.kt
 * Couche : application (initialisation globale).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app

import android.app.Application
import com.planora.app.di.AppContainer
import com.planora.app.reminders.NotificationHelper
import com.planora.app.ui.theme.applyThemeMode
import kotlinx.coroutines.runBlocking

/**
 * Classe Application : créée une seule fois, avant tout écran.
 * Elle prépare le conteneur de dépendances, le canal de notifications et le mode clair/sombre.
 */
class PlanoraApplication : Application() {
    /** Conteneur de dépendances partagé par tous les écrans ; lisible partout, modifiable seulement ici. */
    lateinit var container: AppContainer
        private set

    /** Appelée par Android au démarrage du processus, avant toute activité. */
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        // Le mode clair/sombre doit être connu AVANT le premier écran, sinon on verrait un « flash »
        // de l'autre thème. La lecture de ce petit fichier de préférences est quasi instantanée.
        val mode = runBlocking { container.settingsRepository.current().themeMode }
        applyThemeMode(mode)
    }
}
