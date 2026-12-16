/*
 * Fichier : SettingsViewModel.kt
 * Couche : présentation (ViewModel des paramètres).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.planora.app.data.prefs.SettingsRepository
import com.planora.app.data.prefs.ThemeMode
import com.planora.app.ui.theme.applyThemeMode
import com.planora.app.data.prefs.UserSettings
import com.planora.app.data.repository.TaskRepository
import com.planora.app.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel des paramètres : préférences, données de démonstration et réinitialisation. */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val taskRepository: TaskRepository,
    private val container: AppContainer
) : ViewModel() {

    /** Préférences actuelles, observées par l'écran. */
    val settings: StateFlow<UserSettings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    /** Change le délai des rappels puis replanifie tous les rappels existants. */
    fun setReminderLead(hours: Int) = viewModelScope.launch {
        settingsRepository.setReminderLeadHours(hours)
        // Les rappels déjà planifiés doivent suivre le nouveau délai.
        taskRepository.rescheduleAllReminders()
    }

    /** Active ou coupe les sons. */
    fun setSound(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    /** Change la durée d'une séance Focus. */
    fun setFocusMinutes(minutes: Int) = viewModelScope.launch { settingsRepository.setFocusMinutes(minutes) }
    /** Change la durée d'une pause. */
    fun setBreakMinutes(minutes: Int) = viewModelScope.launch { settingsRepository.setBreakMinutes(minutes) }
    /** Change la limite d'heures occupées par jour. */
    fun setLoadLimit(hours: Int) = viewModelScope.launch { settingsRepository.setDailyLoadLimitHours(hours) }

    /** Enregistre le choix d'apparence puis l'applique tout de suite à l'application. */
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.setThemeMode(mode)
        applyThemeMode(mode)
    }

    /** Charge l'horaire d'exemple (seulement si aucun cours n'existe). */
    fun loadDemo() = viewModelScope.launch { container.loadDemoDataIfEmpty() }
    /** Efface toutes les données de l'utilisateur. */
    fun resetAll() = viewModelScope.launch { container.resetAllData() }
}
