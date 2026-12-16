/*
 * Fichier : ScheduleEvent.kt
 * Couche : domaine (modèle commun du planning et calculs sur les heures).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import java.time.LocalDate
import java.time.LocalTime

/** Nature d'un événement affiché dans le planning : cours, travail, examen ou remise de devoir. */
enum class EventKind { COURSE, WORK, EXAM, DEADLINE }

/**
 * Un bloc du planning, quelle que soit son origine (cours, quart de travail, examen, remise).
 * Le planificateur hebdomadaire transforme les données de la base en liste d'événements datés.
 *
 * @property refId id de l'élément d'origine (pour ouvrir l'écran de modification).
 * @property colorArgb couleur d'affichage, ou `null` pour la couleur par défaut du type.
 */
data class ScheduleEvent(
    val kind: EventKind,
    val refId: Long,
    val title: String,
    val subtitle: String,
    val date: LocalDate,
    val start: LocalTime,
    val end: LocalTime,
    val colorArgb: Long? = null,
    /** Nom du cours lié (cours lui-même, ou cours de l'examen), pour reconnaître un examen passé en classe. */
    val courseName: String? = null
) {
    /** Durée en minutes (0 pour une remise ponctuelle). */
    val durationMinutes: Int get() = TimeMath.minutesBetween(start, end)

    /** Une remise de devoir est un instant, pas une plage : elle n'entre pas en conflit. */
    val occupiesTime: Boolean get() = kind != EventKind.DEADLINE && durationMinutes > 0
}

/** Petites fonctions de calcul sur les heures, réutilisées par les algorithmes. */
object TimeMath {
    /** Convertit une heure en minutes depuis minuit (ex. 9 h 15 donne 555). */
    fun minutesOfDay(time: LocalTime): Int = time.hour * 60 + time.minute

    /** Minutes entre [start] et [end] ; jamais négatif (0 si la fin précède le début). */
    fun minutesBetween(start: LocalTime, end: LocalTime): Int =
        (minutesOfDay(end) - minutesOfDay(start)).coerceAtLeast(0)

    /**
     * Deux intervalles [aStart, aEnd) et [bStart, bEnd) se chevauchent
     * si et seulement si chacun commence avant la fin de l'autre.
     * Un quart qui finit à 13 h et un cours qui commence à 13 h ne se chevauchent pas.
     */
    fun overlaps(aStart: LocalTime, aEnd: LocalTime, bStart: LocalTime, bEnd: LocalTime): Boolean =
        aStart < bEnd && bStart < aEnd

    /** Durée (en minutes) de la partie commune de deux intervalles. */
    fun overlapMinutes(aStart: LocalTime, aEnd: LocalTime, bStart: LocalTime, bEnd: LocalTime): Int {
        val start = maxOf(aStart, bStart)
        val end = minOf(aEnd, bEnd)
        return minutesBetween(start, end)
    }
}
