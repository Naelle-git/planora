/*
 * Fichier : SoundPlayer.kt
 * Couche : services Android (sons, multimédia).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.media

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.planora.app.R

/**
 * Joue les sons courts de l'application avec [SoundPool].
 *
 * SoundPool charge les sons en mémoire à l'avance (le chargement est asynchrone)
 * pour pouvoir les jouer instantanément, contrairement à MediaPlayer qui convient aux longs fichiers.
 * Sons inclus (res/raw) : carillon de fin de séance et petit son de tâche terminée.
 */
class SoundPlayer(context: Context) {

    /** Les sons disponibles. */
    enum class Sound { FOCUS_DONE, BREAK_DONE, TASK_DONE }

    // Au plus 2 sons simultanés, classés comme sons de notification.
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    // load() retourne immédiatement un identifiant ; le décodage se fait sur un autre fil.
    private val soundIds: Map<Sound, Int> = mapOf(
        Sound.FOCUS_DONE to soundPool.load(context, R.raw.focus_complete, 1),
        Sound.BREAK_DONE to soundPool.load(context, R.raw.break_complete, 1),
        Sound.TASK_DONE to soundPool.load(context, R.raw.task_done, 1)
    )

    /** Joue [sound] immédiatement (volume gauche et droit 100 %, sans répétition, vitesse normale). */
    fun play(sound: Sound) {
        val id = soundIds[sound] ?: return
        soundPool.play(id, 1f, 1f, 1, 0, 1f)
    }

    /** Libère la mémoire occupée par les sons. */
    fun release() = soundPool.release()
}
