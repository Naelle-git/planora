/*
 * Fichier : ThemeMode.kt
 * Couche : présentation (thème).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.theme

import androidx.appcompat.app.AppCompatDelegate
import com.planora.app.data.prefs.ThemeMode

/**
 * Applique le mode clair/sombre à toute l'application avec AppCompat.
 * AppCompat met à jour la configuration Android : Compose (`isSystemInDarkTheme()`),
 * les ressources `values-night` (fond de fenêtre, illustrations) et les barres système suivent.
 * Si le mode change, l'écran ouvert est recréé automatiquement.
 */
fun applyThemeMode(mode: ThemeMode) {
    AppCompatDelegate.setDefaultNightMode(
        when (mode) {
            ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
        }
    )
}
