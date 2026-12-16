/*
 * Fichier : WorkShiftEntity.kt
 * Couche : données (entité Room = une ligne de la table « work_shifts »).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

/**
 * Un quart de travail de l'étudiant.
 *
 * Table SQLite : `work_shifts`.
 * Un quart peut être ponctuel (une seule date) ou hebdomadaire : dans ce cas il se répète
 * chaque semaine, le même jour, à partir de [date].
 *
 * @property employer nom de l'employeur (ex. « Café Central »).
 * @property position poste occupé, facultatif.
 * @property date date du quart (ou première occurrence s'il est hebdomadaire).
 * @property startTime heure de début.
 * @property endTime heure de fin (les quarts de nuit qui passent minuit ne sont pas gérés).
 * @property repeatsWeekly vrai si le quart revient chaque semaine.
 * @property notes remarques libres.
 */
@Entity(tableName = "work_shifts")
data class WorkShiftEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employer: String,
    val position: String = "",
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val repeatsWeekly: Boolean = false,
    val notes: String = ""
) {
    /**
     * Indique si ce quart a lieu à la date [day].
     * - Quart ponctuel : seulement à sa date.
     * - Quart hebdomadaire : le même jour de semaine, à partir de sa première date.
     */
    fun occursOn(day: LocalDate): Boolean =
        if (repeatsWeekly) {
            // Pas avant la première date, et même jour de la semaine.
            !day.isBefore(date) && day.dayOfWeek == date.dayOfWeek
        } else {
            day == date
        }
}
