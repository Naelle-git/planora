/*
 * Fichier : ConflictDetector.kt
 * Couche : domaine (logique métier pure, sans Android).
 * Algorithme clé n° 1 : détection des conflits d'horaire et des journées surchargées.
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.domain

import java.time.LocalDate

/** Gravité d'un conflit d'horaire. */
enum class ConflictSeverity {
    /** Un examen chevauche un quart de travail : il faut absolument réagir. */
    CRITICAL,

    /** Un cours chevauche un quart de travail (ou deux éléments d'horaire se chevauchent). */
    WARNING
}

/**
 * Deux événements d'une même journée qui se chevauchent.
 * @property date jour du conflit
 * @property first premier événement (le plus tôt)
 * @property second second événement
 * @property overlapMinutes durée commune aux deux événements
 * @property severity gravité calculée par [ConflictDetector.severityOf]
 */
data class Conflict(
    val date: LocalDate,
    val first: ScheduleEvent,
    val second: ScheduleEvent,
    val overlapMinutes: Int,
    val severity: ConflictSeverity
)

/**
 * Journée trop chargée : le total des heures occupées dépasse la limite choisie.
 * @property busyMinutes minutes occupées ce jour-là
 */
data class OverloadDay(val date: LocalDate, val busyMinutes: Int)

/**
 * Détecte les conflits d'horaire entre études et travail — la fonctionnalité centrale de Planora.
 *
 * Algorithme, pour chaque journée :
 * 1. garder les événements qui occupent une plage horaire (cours, travail, examens) ;
 * 2. comparer chaque paire (i, j) avec le test de chevauchement d'intervalles
 *    `débutA < finB ET débutB < finA` ;
 * 3. ignorer un examen qui a lieu pendant le cours de la même matière (examen passé en classe) ;
 * 4. classer la gravité : examen + travail → CRITIQUE ; autre chevauchement → AVERTISSEMENT.
 * Complexité : O(n²) par jour, avec n petit (rarement plus de 10 événements), donc instantané.
 */
object ConflictDetector {

    /**
     * Retourne les conflits d'une seule journée.
     * @param date jour analysé
     * @param events événements de ce jour (cours, quarts, examens, remises)
     * @return liste des paires qui se chevauchent (vide s'il n'y a aucun conflit)
     */
    fun detectForDay(date: LocalDate, events: List<ScheduleEvent>): List<Conflict> {
        // Étape 1 : les remises de devoirs (instants) ne peuvent pas entrer en conflit.
        val timed = events.filter { it.occupiesTime }
        val conflicts = mutableListOf<Conflict>()
        // Étape 2 : double boucle sur les paires (i, j) avec j > i, pour ne comparer chaque paire qu'une fois.
        for (i in timed.indices) {
            for (j in i + 1 until timed.size) {
                val a = timed[i]
                val b = timed[j]
                if (!TimeMath.overlaps(a.start, a.end, b.start, b.end)) continue  // étape 2 : test de chevauchement
                if (isExamDuringOwnClass(a, b)) continue  // étape 3 : examen passé en classe
                // Deux cours qui se chevauchent sont souvent une erreur de saisie : on les signale aussi.
                conflicts += Conflict(
                    date = date,
                    first = a,
                    second = b,
                    overlapMinutes = TimeMath.overlapMinutes(a.start, a.end, b.start, b.end),
                    severity = severityOf(a.kind, b.kind)
                )
            }
        }
        return conflicts
    }

    /**
     * Conflits de toute la semaine, triés : critiques d'abord, puis par date et par heure.
     * @param week planning produit par [WeeklyPlanner.eventsForWeek]
     */
    fun detectForWeek(week: Map<LocalDate, List<ScheduleEvent>>): List<Conflict> =
        week.flatMap { (date, events) -> detectForDay(date, events) }
            .sortedWith(compareBy({ it.severity }, { it.date }, { it.first.start }))

    /** Journées dont le temps occupé dépasse [limitHours]. */
    fun overloadedDays(week: Map<LocalDate, List<ScheduleEvent>>, limitHours: Int): List<OverloadDay> =
        // Le temps occupé est la somme des durées des cours, quarts et examens du jour.
        week.mapNotNull { (date, events) ->
            val busy = WeeklyPlanner.busyMinutes(events)
            if (busy > limitHours * 60) OverloadDay(date, busy) else null
        }

    /** Un examen d'anglais pendant le cours d'anglais est normal : ce n'est pas un conflit. */
    internal fun isExamDuringOwnClass(a: ScheduleEvent, b: ScheduleEvent): Boolean {
        val kinds = setOf(a.kind, b.kind)
        return kinds == setOf(EventKind.EXAM, EventKind.COURSE) &&
            a.courseName != null && a.courseName == b.courseName
    }

    /**
     * Étape 4 : gravité d'un chevauchement.
     * Examen + travail donne CRITICAL (l'étudiante doit s'absenter de l'un des deux) ;
     * toute autre combinaison donne WARNING.
     */
    internal fun severityOf(a: EventKind, b: EventKind): ConflictSeverity {
        val kinds = setOf(a, b)
        return if (EventKind.EXAM in kinds && EventKind.WORK in kinds) {
            ConflictSeverity.CRITICAL
        } else {
            ConflictSeverity.WARNING
        }
    }
}
