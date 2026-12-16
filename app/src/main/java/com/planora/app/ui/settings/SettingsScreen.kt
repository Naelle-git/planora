/*
 * Fichier : SettingsScreen.kt
 * Couche : présentation (écran Compose « Paramètres »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.planora.app.BuildConfig
import com.planora.app.R
import com.planora.app.data.prefs.ThemeMode
import com.planora.app.reminders.NotificationHelper
import com.planora.app.ui.AppViewModelProvider
import com.planora.app.ui.components.ConfirmDeleteDialog
import com.planora.app.ui.components.PlanoraCard
import com.planora.app.ui.components.SectionHeader
import com.planora.app.ui.components.formatDuration
import kotlin.math.roundToInt

/** Paramètres : langue, rappels, sons, minuteur, charge maximale, données. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    /** Vrai pendant l'affichage de la confirmation « Tout effacer ». */
    var confirmReset by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back)) } }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Apparence : automatique (suit le téléphone), clair ou sombre.
            SectionHeader(stringResource(R.string.settings_appearance))
            PlanoraCard {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                    listOf(ThemeMode.SYSTEM to R.string.theme_system, ThemeMode.LIGHT to R.string.theme_light, ThemeMode.DARK to R.string.theme_dark)
                        .forEach { (mode, label) ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { viewModel.setThemeMode(mode) },
                                label = { Text(stringResource(label)) }
                            )
                        }
                }
            }

            // Langue : AppCompat applique la langue à toute l'application et s'en souvient.
            SectionHeader(stringResource(R.string.settings_language))
            PlanoraCard {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Language, null, tint = MaterialTheme.colorScheme.primary)
                    // Langue actuelle (« fr », « en » ou vide = langue du téléphone).
                    val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                    listOf("" to R.string.language_system, "fr" to R.string.language_french, "en" to R.string.language_english)
                        .forEach { (tag, label) ->
                            FilterChip(
                                selected = current.startsWith(tag) && (tag.isNotEmpty() || current.isEmpty()),
                                onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) },
                                label = { Text(stringResource(label)) }
                            )
                        }
                }
            }

            // Rappels : délai avant l'échéance (1 h à 48 h).
            SectionHeader(stringResource(R.string.settings_reminders))
            PlanoraCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.settings_reminder_lead), style = MaterialTheme.typography.bodyLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 3, 12, 24, 48).forEach { h ->
                            FilterChip(
                                selected = settings.reminderLeadHours == h,
                                onClick = { viewModel.setReminderLead(h) },
                                label = { Text(stringResource(R.string.hours_short, h)) }
                            )
                        }
                    }
                    // Notifications refusées : bouton qui ouvre directement les réglages de notification de Planora.
                    if (!NotificationHelper.canNotify(context)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Notifications, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(R.string.settings_notifications_off), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                context.startActivity(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                )
                            }) { Text(stringResource(R.string.action_enable)) }
                        }
                    }
                }
            }

            // Minuteur Focus : durée des séances et des pauses, sons.
            SectionHeader(stringResource(R.string.settings_focus))
            PlanoraCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SliderSetting(stringResource(R.string.settings_focus_length), settings.focusMinutes, 5f..90f, 16, viewModel::setFocusMinutes) { formatDuration(it) }
                    SliderSetting(stringResource(R.string.settings_break_length), settings.breakMinutes, 1f..30f, 28, viewModel::setBreakMinutes) { formatDuration(it) }
                    SwitchRow(Icons.AutoMirrored.Outlined.VolumeUp, stringResource(R.string.settings_sound), settings.soundEnabled, viewModel::setSound)
                }
            }

            // Planning : limite d'heures occupées avant l'alerte de journée surchargée.
            SectionHeader(stringResource(R.string.settings_planning))
            PlanoraCard {
                Column(Modifier.padding(16.dp)) {
                    SliderSetting(stringResource(R.string.settings_load_limit), settings.dailyLoadLimitHours, 4f..16f, 11, viewModel::setLoadLimit) {
                        stringResource(R.string.duration_hours, it)
                    }
                    Text(stringResource(R.string.settings_load_limit_hint), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Données : charger l'exemple ou tout effacer (avec confirmation).
            SectionHeader(stringResource(R.string.settings_data))
            PlanoraCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.settings_offline_note), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = viewModel::loadDemo, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.Science, null); Spacer(Modifier.size(8.dp)); Text(stringResource(R.string.action_load_demo))
                    }
                    OutlinedButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.DeleteForever, null, tint = MaterialTheme.colorScheme.error); Spacer(Modifier.size(8.dp))
                        Text(stringResource(R.string.action_reset_all), color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Numéro de version, lu dans BuildConfig (généré par Gradle).
            Text(
                stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    if (confirmReset) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.reset_title),
            message = stringResource(R.string.reset_message),
            onConfirm = { confirmReset = false; viewModel.resetAll() },
            onDismiss = { confirmReset = false }
        )
    }
}

/** Curseur pour une valeur entière ; la valeur n'est enregistrée qu'au relâchement du doigt. */
@Composable
private fun SliderSetting(
    label: String,
    value: Int,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Int) -> Unit,
    format: @Composable (Int) -> String
) {
    // Valeur affichée pendant le glissement ; remember(value) la remet à jour si la préférence change.
    var current by remember(value) { mutableFloatStateOf(value.toFloat()) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(format(current.roundToInt()), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
    Slider(
        value = current,
        onValueChange = { current = it },
        onValueChangeFinished = { onChange(current.roundToInt()) },
        valueRange = range,
        steps = steps
    )
}

/** Ligne avec une icône, un libellé et un interrupteur. */
@Composable
private fun SwitchRow(icon: ImageVector, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
