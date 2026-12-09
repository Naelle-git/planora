package com.planora.app.di

import android.content.Context
import com.planora.app.data.local.PlanoraDatabase
import com.planora.app.data.prefs.SettingsRepository
import com.planora.app.data.repository.FocusRepository
import com.planora.app.data.repository.ScheduleRepository
import com.planora.app.data.repository.TaskRepository
import com.planora.app.media.ImageStorage
import com.planora.app.media.SoundPlayer
import com.planora.app.reminders.ReminderScheduler
import androidx.work.WorkManager
import com.planora.app.data.demo.DemoData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Conteneur d'injection de dépendances « manuel ».
 *
 * Il crée une seule fois les objets partagés (base de données, dépôts, lecteur de sons)
 * et les fournit aux écrans. C'est une alternative légère à Hilt/Dagger, suffisante
 * pour une application de cette taille et plus facile à lire.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = PlanoraDatabase.getInstance(appContext)

    val settingsRepository = SettingsRepository(appContext)
    val imageStorage = ImageStorage(appContext)
    private val reminderScheduler = ReminderScheduler(appContext, settingsRepository)

    val scheduleRepository = ScheduleRepository(database.courseDao(), database.workShiftDao())
    val taskRepository = TaskRepository(database.taskDao(), reminderScheduler, imageStorage)
    val focusRepository = FocusRepository(database.focusSessionDao())

    /** Créé à la première utilisation seulement (`lazy`). */
    val soundPlayer: SoundPlayer by lazy { SoundPlayer(appContext) }

    /** Charge les données de démonstration si l'application ne contient encore aucun cours. */
    suspend fun loadDemoDataIfEmpty() {
        if (scheduleRepository.courseCount() == 0) DemoData.load(scheduleRepository, taskRepository)
    }

    /**
     * Efface TOUTES les données de l'utilisateur : rappels planifiés, tables de la base et photos.
     * Exécuté sur Dispatchers.IO car `clearAllTables()` est interdit sur le fil principal.
     */
    suspend fun resetAllData() = withContext(Dispatchers.IO) {
        WorkManager.getInstance(appContext).cancelAllWorkByTag(ReminderScheduler.TAG)
        database.clearAllTables()
        File(appContext.filesDir, "images").deleteRecursively()
        Unit
    }
}
