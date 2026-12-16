/*
 * Fichier : Converters.kt
 * Couche : données (conversion des types Kotlin vers SQLite).
 * Auteure : Naelle Mbapte, projet final Planora (420-DA4-AS).
 */
package com.planora.app.data.local

import androidx.room.TypeConverter
import com.planora.app.data.local.entity.Priority
import com.planora.app.data.local.entity.TaskType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

/**
 * Convertisseurs Room : SQLite ne connaît que les nombres et le texte.
 * Ces fonctions traduisent les types Kotlin (dates, heures, énumérations) en colonnes simples.
 *
 * - [LocalDate] est stocké en nombre de jours depuis le 1er janvier 1970 (facile à trier et comparer).
 * - [LocalTime] est stocké en minutes depuis minuit (0 à 1439).
 * - [DayOfWeek] est stocké de 1 (lundi) à 7 (dimanche).
 * - Les énumérations sont stockées par leur nom (lisible dans la base de données).
 */
class Converters {
    /** Date vers nombre de jours depuis le 1er janvier 1970. */
    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    /** Nombre de jours depuis 1970 vers date. */
    @TypeConverter
    fun epochDayToLocalDate(epochDay: Long?): LocalDate? = epochDay?.let(LocalDate::ofEpochDay)

    /** Heure vers minutes depuis minuit (ex. 13 h 30 donne 810). */
    @TypeConverter
    fun localTimeToMinutes(time: LocalTime?): Int? = time?.let { it.hour * 60 + it.minute }

    /** Minutes depuis minuit vers heure. */
    @TypeConverter
    fun minutesToLocalTime(minutes: Int?): LocalTime? = minutes?.let { LocalTime.of(it / 60, it % 60) }

    /** Jour de la semaine vers entier (1 = lundi ... 7 = dimanche). */
    @TypeConverter
    fun dayOfWeekToInt(day: DayOfWeek?): Int? = day?.value

    /** Entier (1 à 7) vers jour de la semaine. */
    @TypeConverter
    fun intToDayOfWeek(value: Int?): DayOfWeek? = value?.let(DayOfWeek::of)

    /** Type de tâche vers son nom texte (ex. « EXAM »). */
    @TypeConverter
    fun taskTypeToString(type: TaskType?): String? = type?.name

    /** Texte vers type de tâche. Un nom inconnu (base abîmée ou ancienne version) donne OTHER au lieu de planter. */
    @TypeConverter
    fun stringToTaskType(value: String?): TaskType? =
        value?.let { runCatching { TaskType.valueOf(it) }.getOrDefault(TaskType.OTHER) }

    /** Priorité vers son nom texte (ex. « HIGH »). */
    @TypeConverter
    fun priorityToString(priority: Priority?): String? = priority?.name

    /** Texte vers priorité. Un nom inconnu donne MEDIUM au lieu de planter. */
    @TypeConverter
    fun stringToPriority(value: String?): Priority? =
        value?.let { runCatching { Priority.valueOf(it) }.getOrDefault(Priority.MEDIUM) }
}
