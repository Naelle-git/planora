/*
 * Fichier : MainActivity.kt
 * Couche : présentation (point d'entrée de l'interface).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.planora.app.reminders.NotificationHelper
import com.planora.app.ui.navigation.PlanoraApp
import com.planora.app.ui.theme.PlanoraTheme

/**
 * Activité unique de l'application : toute l'interface est dessinée en Jetpack Compose.
 * Elle hérite d'AppCompatActivity pour que le choix de langue (FR/EN) fonctionne sur tous les Android.
 */
class MainActivity : AppCompatActivity() {
    /** Appelée à la création de l'activité : installe le thème Planora puis l'application Compose. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // l'interface s'étend sous les barres système (look moderne)
        setContent {
            PlanoraTheme {
                RequestNotificationPermission()
                PlanoraApp()
            }
        }
    }
}

/**
 * Demande, au premier lancement, la permission d'afficher des notifications (obligatoire dès Android 13).
 * Si l'utilisateur refuse, l'application fonctionne normalement, sans rappels.
 */
@androidx.compose.runtime.Composable
private fun RequestNotificationPermission() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val context = LocalContext.current
    // Le résultat (accepté ou refusé) n'a pas besoin d'être traité : Planora fonctionne dans les deux cas.
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    // LaunchedEffect(Unit) : exécuté une seule fois, à l'affichage du premier écran.
    LaunchedEffect(Unit) {
        if (!NotificationHelper.canNotify(context)) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
