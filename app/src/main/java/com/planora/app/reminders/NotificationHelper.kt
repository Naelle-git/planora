/*
 * Fichier : NotificationHelper.kt
 * Couche : services Android (notifications).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.planora.app.MainActivity
import com.planora.app.R

/**
 * Crée le canal de notifications et affiche les rappels.
 * Depuis Android 8, chaque notification doit appartenir à un canal que l'utilisateur peut régler.
 */
object NotificationHelper {
    /** Identifiant du canal « Rappels » visible dans les réglages Android de l'application. */
    const val CHANNEL_REMINDERS = "planora_reminders"

    /** Crée le canal des rappels (sans effet s'il existe déjà). Appelé au démarrage de l'application. */
    fun createChannels(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_REMINDERS,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = context.getString(R.string.notif_channel_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** Vrai si l'application a le droit d'afficher des notifications (permission requise dès Android 13). */
    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Affiche un rappel. Toucher la notification ouvre l'application.
     * @param id identifiant de la notification (on utilise l'id de la tâche pour éviter les doublons).
     */
    fun showReminder(context: Context, id: Int, title: String, text: String) {
        if (!canNotify(context)) return
        // Intention qui rouvre l'écran principal ; CLEAR_TOP évite d'empiler plusieurs copies de l'activité.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        // FLAG_IMMUTABLE : l'intention ne peut pas être modifiée par une autre application (sécurité).
        val pendingIntent = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        // Construction de la notification : petite icône, titre, texte long dépliable, priorité haute.
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // La permission a été retirée entre la vérification et l'affichage : on ignore.
        }
    }
}
