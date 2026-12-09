package com.planora.app

import android.app.Application
import com.planora.app.di.AppContainer
import com.planora.app.reminders.NotificationHelper

/**
 * Classe Application : créée une seule fois, avant tout écran.
 * Elle prépare le conteneur de dépendances et le canal de notifications.
 */
class PlanoraApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
    }
}
