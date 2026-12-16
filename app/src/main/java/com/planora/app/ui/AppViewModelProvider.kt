/*
 * Fichier : AppViewModelProvider.kt
 * Couche : présentation (fabrique des ViewModels, patron Factory).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.planora.app.PlanoraApplication
import com.planora.app.ui.dashboard.DashboardViewModel
import com.planora.app.ui.focus.FocusViewModel
import com.planora.app.ui.planning.PlanningViewModel
import com.planora.app.ui.progress.ProgressViewModel
import com.planora.app.ui.schedule.CourseEditViewModel
import com.planora.app.ui.schedule.ScheduleViewModel
import com.planora.app.ui.schedule.ShiftEditViewModel
import com.planora.app.ui.settings.SettingsViewModel
import com.planora.app.ui.tasks.TaskEditViewModel
import com.planora.app.ui.tasks.TasksViewModel

/**
 * Fabrique de tous les ViewModels de l'application.
 * Chaque ViewModel reçoit ses dépendances depuis le [com.planora.app.di.AppContainer].
 * Les écrans de modification reçoivent aussi un SavedStateHandle qui contient les arguments
 * de navigation (ex. l'id de la tâche à modifier).
 */
object AppViewModelProvider {
    /**
     * Fabrique passée à viewModel(factory = ...) dans chaque écran.
     * Un bloc initializer par ViewModel : Compose choisit celui dont le type correspond.
     */
    val Factory = viewModelFactory {
        initializer {
            val c = planora().container
            DashboardViewModel(c.scheduleRepository, c.taskRepository, c.focusRepository, c.settingsRepository, c.soundPlayer)
        }
        initializer {
            val c = planora().container
            PlanningViewModel(c.scheduleRepository, c.taskRepository, c.settingsRepository)
        }
        initializer {
            val c = planora().container
            TasksViewModel(c.scheduleRepository, c.taskRepository, c.settingsRepository, c.soundPlayer)
        }
        initializer {
            val c = planora().container
            TaskEditViewModel(createSavedStateHandle(), c.scheduleRepository, c.taskRepository, c.imageStorage)
        }
        initializer {
            val c = planora().container
            ScheduleViewModel(c.scheduleRepository)
        }
        initializer {
            CourseEditViewModel(createSavedStateHandle(), planora().container.scheduleRepository)
        }
        initializer {
            val c = planora().container
            ShiftEditViewModel(createSavedStateHandle(), c.scheduleRepository, c.taskRepository)
        }
        initializer {
            val c = planora().container
            FocusViewModel(c.taskRepository, c.focusRepository, c.settingsRepository, c.soundPlayer)
        }
        initializer {
            val c = planora().container
            ProgressViewModel(c.scheduleRepository, c.taskRepository, c.focusRepository)
        }
        initializer {
            val c = planora().container
            SettingsViewModel(c.settingsRepository, c.taskRepository, c)
        }
    }
}

/** Récupère l'objet Application de Planora depuis les CreationExtras. */
fun CreationExtras.planora(): PlanoraApplication = this[APPLICATION_KEY] as PlanoraApplication
