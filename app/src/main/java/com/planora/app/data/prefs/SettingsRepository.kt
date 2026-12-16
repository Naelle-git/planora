/*
 * Fichier : SettingsRepository.kt
 * Couche : données (préférences de l'utilisateur, Jetpack DataStore).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Apparence choisie : suivre le téléphone, ou forcer le mode clair ou sombre. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Préférences de l'utilisateur, avec des valeurs par défaut raisonnables. */
data class UserSettings(
    /** Combien d'heures avant l'échéance le rappel est envoyé. */
    val reminderLeadHours: Int = 24,
    /** Jouer les sons (fin du minuteur, tâche terminée). */
    val soundEnabled: Boolean = true,
    /** Durée d'une séance de concentration, en minutes. */
    val focusMinutes: Int = 25,
    /** Durée d'une pause, en minutes. */
    val breakMinutes: Int = 5,
    /** Au-delà de ce nombre d'heures occupées (cours + travail + examens), la journée est jugée surchargée. */
    val dailyLoadLimitHours: Int = 10,
    /** Mode clair, sombre ou automatique (selon le réglage du téléphone). */
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

// Une seule instance de DataStore par fichier, rattachée au Context de l'application.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "planora_settings")

/**
 * Lit et écrit les préférences avec Jetpack DataStore.
 * Contrairement à SharedPreferences, DataStore travaille de façon asynchrone (coroutines)
 * et ne bloque jamais le fil principal de l'interface.
 */
class SettingsRepository(private val context: Context) {

    /** Clés des préférences enregistrées dans le fichier « planora_settings ». */
    private object Keys {
        val REMINDER_LEAD = intPreferencesKey("reminder_lead_hours")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val FOCUS = intPreferencesKey("focus_minutes")
        val BREAK = intPreferencesKey("break_minutes")
        val LOAD_LIMIT = intPreferencesKey("daily_load_limit_hours")
        val THEME = stringPreferencesKey("theme_mode")
    }

    /**
     * Flux des préférences : émet une nouvelle valeur [UserSettings] à chaque modification.
     * Une clé absente prend la valeur par défaut.
     */
    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val defaults = UserSettings()
        UserSettings(
            reminderLeadHours = prefs[Keys.REMINDER_LEAD] ?: defaults.reminderLeadHours,
            soundEnabled = prefs[Keys.SOUND] ?: defaults.soundEnabled,
            focusMinutes = prefs[Keys.FOCUS] ?: defaults.focusMinutes,
            breakMinutes = prefs[Keys.BREAK] ?: defaults.breakMinutes,
            dailyLoadLimitHours = prefs[Keys.LOAD_LIMIT] ?: defaults.dailyLoadLimitHours,
            // runCatching : une valeur inconnue (ancienne version, fichier abîmé) revient au mode par défaut.
            themeMode = prefs[Keys.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: defaults.themeMode
        )
    }

    /** Lecture ponctuelle (utile hors de l'interface, par exemple pour planifier un rappel). */
    suspend fun current(): UserSettings = settings.first()

    /** Délai du rappel avant l'échéance ; borné entre 1 et 72 heures. */
    suspend fun setReminderLeadHours(hours: Int) =
        context.dataStore.edit { it[Keys.REMINDER_LEAD] = hours.coerceIn(1, 72) }

    /** Active ou coupe les sons de l'application. */
    suspend fun setSoundEnabled(enabled: Boolean) =
        context.dataStore.edit { it[Keys.SOUND] = enabled }

    /** Durée d'une séance Focus ; bornée entre 5 et 120 minutes. */
    suspend fun setFocusMinutes(minutes: Int) =
        context.dataStore.edit { it[Keys.FOCUS] = minutes.coerceIn(5, 120) }

    /** Durée d'une pause ; bornée entre 1 et 60 minutes. */
    suspend fun setBreakMinutes(minutes: Int) =
        context.dataStore.edit { it[Keys.BREAK] = minutes.coerceIn(1, 60) }

    /** Limite de charge quotidienne ; bornée entre 4 et 16 heures. */
    suspend fun setDailyLoadLimitHours(hours: Int) =
        context.dataStore.edit { it[Keys.LOAD_LIMIT] = hours.coerceIn(4, 16) }

    /** Enregistre le mode d'apparence (clair, sombre ou automatique) par son nom. */
    suspend fun setThemeMode(mode: ThemeMode) =
        context.dataStore.edit { it[Keys.THEME] = mode.name }
}
