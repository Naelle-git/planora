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

    val settings: StateFlow<UserSettings> =
        settingsRepository.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSettings())

    fun setReminderLead(hours: Int) = viewModelScope.launch {
        settingsRepository.setReminderLeadHours(hours)
        // Les rappels déjà planifiés doivent suivre le nouveau délai.
        taskRepository.rescheduleAllReminders()
    }

    fun setSound(enabled: Boolean) = viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    fun setFocusMinutes(minutes: Int) = viewModelScope.launch { settingsRepository.setFocusMinutes(minutes) }
    fun setBreakMinutes(minutes: Int) = viewModelScope.launch { settingsRepository.setBreakMinutes(minutes) }
    fun setLoadLimit(hours: Int) = viewModelScope.launch { settingsRepository.setDailyLoadLimitHours(hours) }

    /** Enregistre le choix d'apparence puis l'applique tout de suite à l'application. */
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        settingsRepository.setThemeMode(mode)
        applyThemeMode(mode)
    }

    fun loadDemo() = viewModelScope.launch { container.loadDemoDataIfEmpty() }
    fun resetAll() = viewModelScope.launch { container.resetAllData() }
}
