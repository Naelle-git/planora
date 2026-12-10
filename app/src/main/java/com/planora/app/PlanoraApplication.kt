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
    lateinit var container: AppContainer
        private set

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
